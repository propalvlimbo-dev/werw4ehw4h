"""Точка входа: запуск FunPay-поллера, автоподнятия и Telegram-панели."""
from __future__ import annotations

import asyncio
import logging
import sys

from aiogram import Bot, Dispatcher

from config import Settings
from database import Database
from funpay_client import FunPayService
from modules.autobump import AutobumpTask
from modules.autoreply import PollerTask
from tg_panel import build_router

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
)
log = logging.getLogger("main")


async def run_bot() -> None:
    settings = Settings.from_env()
    for w in settings.validate():
        log.warning(w)

    if not settings.telegram_configured:
        log.error("Заполни TELEGRAM_BOT_TOKEN и TELEGRAM_CHAT_ID в файле .env (скопируй из .env.example)")
        sys.exit(1)

    db = Database(settings.db_path)
    db.set_bool("autobump_enabled", settings.autobump_enabled)
    db.set_bool("autoreply_enabled", settings.autoreply_enabled)
    db.set_bool("safe_mode", settings.safe_mode)

    bot = Bot(token=settings.telegram_bot_token)
    dp = Dispatcher()

    async def notify(text: str) -> None:
        try:
            await bot.send_message(settings.telegram_chat_id, text, parse_mode="HTML")
        except Exception as e:  # noqa: BLE001
            log.warning("Не удалось отправить уведомление в TG: %s", e)

    async with FunPayService(
        golden_key=settings.funpay_golden_key,
        user_agent=settings.funpay_user_agent,
        safe_mode=settings.safe_mode,
    ) as funpay:
        ok, info = await funpay.check_connection()
        log.info("FunPay статус: %s (%s)", ok, info)

        autobump = AutobumpTask(funpay, db, interval=settings.bump_interval)
        poller = PollerTask(funpay, db, notify, interval=settings.poll_interval)

        dp.include_router(build_router(db, funpay, autobump, settings.telegram_chat_id))

        bump_task = asyncio.create_task(autobump.run())
        poll_task = asyncio.create_task(poller.run())
        await notify(f"🚀 Бот запущен. FunPay: {info}")

        try:
            await dp.start_polling(bot)
        finally:
            autobump.stop()
            poller.stop()
            bump_task.cancel()
            poll_task.cancel()
            await bot.session.close()
            db.close()


if __name__ == "__main__":
    try:
        asyncio.run(run_bot())
    except KeyboardInterrupt:
        log.info("Остановлен пользователем")
