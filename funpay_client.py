"""Обёртка над FunPay API (funpay-api-python).

Если ключей нет или библиотека не установлена — работает в DEMO-режиме
с тестовыми данными, чтобы можно было проверить Telegram-панель локально.
"""
from __future__ import annotations

import logging
import time
from typing import Any

log = logging.getLogger(__name__)


class FunPayService:
    def __init__(self, golden_key: str, user_agent: str, safe_mode: bool = True):
        self.golden_key = golden_key
        self.user_agent = user_agent
        self.safe_mode = safe_mode
        self.demo_mode = not bool(golden_key)
        self._client = None
        self._account = None
        if not self.demo_mode:
            try:
                from funpay_api_python import FunPayAccount, FunPayClient

                self._client = FunPayClient(golden_key=golden_key, user_agent=user_agent)
                self._account = FunPayAccount(self._client)
                log.info("FunPay client инициализирован")
            except Exception as e:  # noqa: BLE001
                log.warning("Не удалось инициализировать FunPay API (%s) — DEMO-режим", e)
                self.demo_mode = True

    async def __aenter__(self):
        if self._client is not None:
            await self._client.__aenter__()
        return self

    async def __aexit__(self, *exc):
        if self._client is not None:
            await self._client.__aexit__(*exc)

    # ---------- read-only ----------
    async def get_me(self) -> dict[str, Any]:
        if self.demo_mode or self._account is None:
            return {"id": 0, "username": "DEMO-продавец"}
        me = await self._account.get_me()
        return {"id": getattr(me, "id", 0), "username": getattr(me, "username", "?")}

    async def get_balance(self) -> dict[str, Any]:
        if self.demo_mode or self._account is None:
            return {"rub": 0.0, "usd": 0.0, "eur": 0.0}
        b = await self._account.get_balance()
        return {
            "rub": float(getattr(b, "total_rub", 0) or 0),
            "usd": float(getattr(b, "total_usd", 0) or 0),
            "eur": float(getattr(b, "total_eur", 0) or 0),
        }

    async def get_sales(self, limit: int = 20) -> list[dict[str, Any]]:
        if self.demo_mode or self._account is None:
            now = time.time()
            return [
                {"id": 1001, "buyer": "demo_buyer1", "price": 15.0, "currency": "RUB",
                 "status": "paid", "description": "FunTime валюта 10кк (DEMO)", "created_at": now - 3600},
                {"id": 1002, "buyer": "demo_buyer2", "price": 30.0, "currency": "RUB",
                 "status": "paid", "description": "FunTime валюта 20кк (DEMO)", "created_at": now - 7200},
            ][:limit]
        sales = await self._account.get_sales(include_closed=False, limit=limit)
        out = []
        for s in sales:
            out.append({
                "id": getattr(s, "id", 0),
                "buyer": getattr(getattr(s, "buyer", None), "username", "") or "",
                "price": float(getattr(s, "price", 0) or 0),
                "currency": getattr(getattr(s, "currency", None), "value", "RUB"),
                "status": getattr(getattr(s, "status", None), "value", ""),
                "description": getattr(s, "description", "") or "",
                "created_at": time.time(),
            })
        return out

    async def get_chats(self) -> list[dict[str, Any]]:
        if self.demo_mode or self._account is None:
            return [
                {"id": 5001, "username": "demo_buyer1", "last_message": "Привет, есть валюта на FunTime?", "unread": True},
            ]
        chats = await self._account.get_chats()
        out = []
        for c in chats:
            out.append({
                "id": getattr(c, "id", 0),
                "username": getattr(getattr(c, "interlocutor", None), "username", "") or "",
                "last_message": getattr(c, "last_message", "") or "",
                "unread": bool(getattr(c, "unread", False)),
            })
        return out

    async def get_my_lots(self, subcategory_id: int | None = None) -> list[dict[str, Any]]:
        if self.demo_mode or self._account is None:
            return [
                {"id": 2001, "title": "💎 FunTime валюта 1.21 — цена за 1кк (DEMO)", "price": 1.5, "currency": "RUB"},
                {"id": 2002, "title": "💎 FunTime валюта — от 10кк, быстрая выдача (DEMO)", "price": 15.0, "currency": "RUB"},
            ]
        lots = await self._account.get_my_lots(subcategory_id=subcategory_id)
        out = []
        for lot in lots:
            out.append({
                "id": getattr(lot, "id", 0),
                "title": getattr(lot, "title", "") or "",
                "price": float(getattr(lot, "price", 0) or 0),
                "currency": getattr(getattr(lot, "price_currency", None), "value", "RUB"),
            })
        return out

    # ---------- mutating (respect SAFE_MODE) ----------
    async def raise_lots(self, lot_ids: list[int]) -> dict[str, Any]:
        if self.safe_mode:
            log.info("[SAFE] raise_lots пропущен: %s", lot_ids)
            return {"ok": True, "safe": True, "count": len(lot_ids)}
        if self.demo_mode or self._account is None:
            return {"ok": True, "demo": True, "count": len(lot_ids)}
        await self._account.raise_lots(lot_ids)
        return {"ok": True, "count": len(lot_ids)}

    async def send_message(self, chat_id: int, text: str) -> dict[str, Any]:
        if self.safe_mode:
            log.info("[SAFE] send_message в чат %s пропущен: %s", chat_id, text[:80])
            return {"ok": True, "safe": True}
        if self.demo_mode or self._account is None:
            return {"ok": True, "demo": True}
        await self._account.send_message(chat_id, text)
        return {"ok": True}

    async def check_connection(self) -> tuple[bool, str]:
        try:
            me = await self.get_me()
            return True, f"OK: {me.get('username')} (id={me.get('id')})"
        except Exception as e:  # noqa: BLE001
            return False, f"Ошибка: {e}"
