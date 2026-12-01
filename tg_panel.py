"""Telegram-панель управления ботом (aiogram 3)."""
from __future__ import annotations

import logging
from aiogram import F, Router
from aiogram.filters import Command
from aiogram.types import CallbackQuery, InlineKeyboardButton, InlineKeyboardMarkup, Message

log = logging.getLogger(__name__)


def build_router(db, funpay, autobump, allowed_chat_id: int) -> Router:
    router = Router()

    def _allowed(user_or_chat_id: int | None) -> bool:
        return allowed_chat_id == 0 or user_or_chat_id == allowed_chat_id

    def main_kb() -> InlineKeyboardMarkup:
        bump_on = db.get_bool("autobump_enabled", True)
        reply_on = db.get_bool("autoreply_enabled", False)
        safe_on = funpay.safe_mode
        return InlineKeyboardMarkup(inline_keyboard=[
            [
                InlineKeyboardButton(text="📦 Лоты", callback_data="lots"),
                InlineKeyboardButton(text="🛒 Заказы", callback_data="orders"),
            ],
            [
                InlineKeyboardButton(text="📊 Статистика", callback_data="stats"),
                InlineKeyboardButton(text="⬆️ Поднять сейчас", callback_data="bump_now"),
            ],
            [
                InlineKeyboardButton(
                    text=f"Автоподнятие: {'✅ ВКЛ' if bump_on else '❌ ВЫКЛ'}",
                    callback_data="toggle_bump",
                ),
                InlineKeyboardButton(
                    text=f"Автоответ: {'✅ ВКЛ' if reply_on else '❌ ВЫКЛ'}",
                    callback_data="toggle_reply",
                ),
            ],
            [
                InlineKeyboardButton(
                    text=f"SAFE_MODE: {'🛡 ВКЛ' if safe_on else '⚡ ВЫКЛ'}",
                    callback_data="toggle_safe",
                ),
                InlineKeyboardButton(text="🔄 Обновить", callback_data="refresh"),
            ],
        ])

    async def status_text() -> str:
        me = await funpay.get_me()
        bal = await funpay.get_balance()
        mode = "DEMO (нет ключа)" if funpay.demo_mode else ("SAFE (без реальных действий)" if funpay.safe_mode else "LIVE")
        return (
            f"🤖 <b>FunPay Bot — FunTime</b>\n"
            f"👤 Аккаунт: <b>{me.get('username')}</b>\n"
            f"💰 Баланс: <b>{bal.get('rub', 0):.2f} ₽</b>\n"
            f"⚙️ Режим: <b>{mode}</b>\n"
            f"⬆️ Последний bump: {autobump.last_result}"
        )

    @router.message(Command("start", "panel"))
    async def cmd_start(msg: Message) -> None:
        if not _allowed(msg.chat.id):
            await msg.answer("⛔ Нет доступа.")
            return
        await msg.answer(await status_text(), reply_markup=main_kb(), parse_mode="HTML")

    @router.callback_query(F.data == "refresh")
    async def cb_refresh(cb: CallbackQuery) -> None:
        if not _allowed(cb.message.chat.id):
            return
        await cb.message.edit_text(await status_text(), reply_markup=main_kb(), parse_mode="HTML")
        await cb.answer("Обновлено")

    @router.callback_query(F.data == "toggle_bump")
    async def cb_toggle_bump(cb: CallbackQuery) -> None:
        if not _allowed(cb.message.chat.id):
            return
        cur = db.get_bool("autobump_enabled", True)
        db.set_bool("autobump_enabled", not cur)
        await cb.message.edit_text(await status_text(), reply_markup=main_kb(), parse_mode="HTML")
        await cb.answer(f"Автоподнятие {'включено' if not cur else 'выключено'}")

    @router.callback_query(F.data == "toggle_reply")
    async def cb_toggle_reply(cb: CallbackQuery) -> None:
        if not _allowed(cb.message.chat.id):
            return
        cur = db.get_bool("autoreply_enabled", False)
        db.set_bool("autoreply_enabled", not cur)
        await cb.message.edit_text(await status_text(), reply_markup=main_kb(), parse_mode="HTML")
        await cb.answer(f"Автоответы {'включены' if not cur else 'выключены'}")

    @router.callback_query(F.data == "toggle_safe")
    async def cb_toggle_safe(cb: CallbackQuery) -> None:
        if not _allowed(cb.message.chat.id):
            return
        funpay.safe_mode = not funpay.safe_mode
        db.set_bool("safe_mode", funpay.safe_mode)
        await cb.message.edit_text(await status_text(), reply_markup=main_kb(), parse_mode="HTML")
        await cb.answer(f"SAFE_MODE {'включён' if funpay.safe_mode else 'выключен'}")

    @router.callback_query(F.data == "bump_now")
    async def cb_bump_now(cb: CallbackQuery) -> None:
        if not _allowed(cb.message.chat.id):
            return
        res = await autobump.bump_once()
        await cb.answer(res, show_alert=True)

    @router.callback_query(F.data == "lots")
    async def cb_lots(cb: CallbackQuery) -> None:
        if not _allowed(cb.message.chat.id):
            return
        lots = await funpay.get_my_lots()
        for l in lots:
            db.save_lot(l)
        rows = db.list_lots()
        if not rows:
            await cb.answer("Лотов не найдено", show_alert=True)
            return
        lines = ["📦 <b>Твои лоты:</b>\n"]
        for r in rows[:15]:
            st = "✅" if r.get("enabled", 1) else "⏸"
            lines.append(f"{st} <code>#{r['funpay_lot_id']}</code> {r['title'][:60]} — <b>{r['price']} {r['currency']}</b>")
        await cb.message.answer("\n".join(lines), parse_mode="HTML")
        await cb.answer()

    @router.callback_query(F.data == "orders")
    async def cb_orders(cb: CallbackQuery) -> None:
        if not _allowed(cb.message.chat.id):
            return
        rows = db.recent_orders(10)
        if not rows:
            await cb.answer("Заказов пока нет", show_alert=True)
            return
        lines = ["🛒 <b>Последние заказы:</b>\n"]
        for r in rows:
            lines.append(
                f"• <code>#{r['funpay_order_id']}</code> {r['buyer']} — "
                f"<b>{r['price']} {r['currency']}</b> [{r['status']}]"
            )
        await cb.message.answer("\n".join(lines), parse_mode="HTML")
        await cb.answer()

    @router.callback_query(F.data == "stats")
    async def cb_stats(cb: CallbackQuery) -> None:
        if not _allowed(cb.message.chat.id):
            return
        st = db.stats()
        await cb.message.answer(
            f"📊 <b>Статистика (в базе):</b>\n"
            f"Всего заказов: <b>{st['orders']}</b>\n"
            f"Сумма: <b>{st['revenue']:.2f} ₽</b>",
            parse_mode="HTML",
        )
        await cb.answer()

    return router
