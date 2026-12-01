"""Автоподнятие лотов с антибан-задержками."""
from __future__ import annotations

import asyncio
import logging
import random
import time

log = logging.getLogger(__name__)


class AutobumpTask:
    def __init__(self, funpay, db, interval: int = 600):
        self.funpay = funpay
        self.db = db
        self.interval = interval
        self._stop = asyncio.Event()
        self.last_result: str = "ещё не запускался"

    async def run(self) -> None:
        log.info("Autobump запущен (интервал %sс)", self.interval)
        while not self._stop.is_set():
            try:
                await self.bump_once()
            except Exception as e:  # noqa: BLE001
                log.exception("Autobump ошибка: %s", e)
                self.last_result = f"ошибка: {e}"
                self.db.log_event("autobump_error", str(e))
            # джиттер ±20% чтобы не палиться как робот
            delay = self.interval * random.uniform(0.8, 1.2)
            try:
                await asyncio.wait_for(self._stop.wait(), timeout=delay)
            except asyncio.TimeoutError:
                pass

    async def bump_once(self) -> str:
        if not self.db.get_bool("autobump_enabled", True):
            self.last_result = "выключен в настройках"
            return self.last_result
        lots = await self.funpay.get_my_lots()
        for lot in lots:
            self.db.save_lot(lot)
        enabled = [l for l in self.db.list_lots() if l.get("enabled", 1)]
        ids = [int(l["funpay_lot_id"]) for l in enabled]
        if not ids:
            self.last_result = "нет активных лотов"
            return self.last_result
        res = await self.funpay.raise_lots(ids)
        for lid in ids:
            self.db.mark_bumped(lid)
        safe_tag = " [SAFE]" if res.get("safe") else (" [DEMO]" if res.get("demo") else "")
        self.last_result = f"поднято лотов: {len(ids)}{safe_tag}"
        self.db.log_event("autobump", self.last_result)
        log.info("Autobump: %s", self.last_result)
        return self.last_result

    def stop(self) -> None:
        self._stop.set()
