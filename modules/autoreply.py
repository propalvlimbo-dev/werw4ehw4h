"""Автоответы в чаты FunPay + опрос новых заказов/сообщений."""
from __future__ import annotations

import asyncio
import logging
import time

log = logging.getLogger(__name__)


class PollerTask:
    """Опрашивает FunPay: новые заказы -> уведомление в TG, новые сообщения -> автоответ."""

    def __init__(self, funpay, db, notifier, interval: int = 20):
        self.funpay = funpay
        self.db = db
        self.notifier = notifier  # callable async (text) -> None
        self.interval = interval
        self._stop = asyncio.Event()
        self._seen_chats: dict[int, str] = {}

    async def run(self) -> None:
        log.info("Poller запущен (интервал %sс)", self.interval)
        while not self._stop.is_set():
            try:
                await self.poll_once()
            except Exception as e:  # noqa: BLE001
                log.exception("Poller ошибка: %s", e)
                self.db.log_event("poller_error", str(e))
            try:
                await asyncio.wait_for(self._stop.wait(), timeout=self.interval)
            except asyncio.TimeoutError:
                pass

    async def poll_once(self) -> None:
        # --- заказы ---
        sales = await self.funpay.get_sales(limit=20)
        for s in sales:
            is_new = self.db.upsert_order(s)
            if is_new and not s.get("notified"):
                await self.notifier(
                    f"🛒 <b>Новый заказ #{s['id']}</b>\n"
                    f"👤 {s.get('buyer', '?')}\n"
                    f"💰 {s.get('price')} {s.get('currency')}\n"
                    f"📦 {s.get('description', '')[:120]}"
                )
                self.db.mark_notified(int(s["id"]))
                self.db.log_event("new_order", s)

        # --- чаты / автоответы ---
        chats = await self.funpay.get_chats()
        for c in chats:
            cid = int(c.get("id") or 0)
            last = str(c.get("last_message") or "")
            prev = self._seen_chats.get(cid)
            self._seen_chats[cid] = last
            if prev is None or last == prev:
                continue
            # новое сообщение от покупателя
            await self.notifier(f"💬 <b>Чат {c.get('username', '?')}</b>:\n{last[:300]}")
            if self.db.get_bool("autoreply_enabled", False):
                reply = self._match_reply(last)
                if reply:
                    await self.funpay.send_message(cid, reply)
                    self.db.log_event("autoreply", {"chat": cid, "reply": reply[:100]})
                    log.info("Автоответ в чат %s: %s", cid, reply[:60])

    def _match_reply(self, text: str) -> str | None:
        low = text.lower()
        for tpl in self.db.list_autoreplies():
            trig = str(tpl.get("trigger", "")).lower().strip()
            if trig and trig in low:
                return str(tpl.get("reply", ""))
        return None

    def stop(self) -> None:
        self._stop.set()
