"""Лёгкая SQLite-база: заказы, лоты, настройки, шаблоны автоответов, журнал."""
from __future__ import annotations

import json
import os
import sqlite3
import time
from typing import Any

SCHEMA = """
CREATE TABLE IF NOT EXISTS orders (
    funpay_order_id INTEGER PRIMARY KEY,
    buyer TEXT DEFAULT '',
    price REAL DEFAULT 0,
    currency TEXT DEFAULT 'RUB',
    status TEXT DEFAULT '',
    description TEXT DEFAULT '',
    created_at REAL DEFAULT 0,
    updated_at REAL DEFAULT 0,
    notified INTEGER DEFAULT 0
);
CREATE TABLE IF NOT EXISTS lots (
    funpay_lot_id INTEGER PRIMARY KEY,
    title TEXT DEFAULT '',
    price REAL DEFAULT 0,
    currency TEXT DEFAULT 'RUB',
    enabled INTEGER DEFAULT 1,
    last_bump REAL DEFAULT 0,
    updated_at REAL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS settings (
    key TEXT PRIMARY KEY,
    value TEXT DEFAULT ''
);
CREATE TABLE IF NOT EXISTS autoreplies (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    trigger TEXT DEFAULT '',
    reply TEXT DEFAULT '',
    enabled INTEGER DEFAULT 1
);
CREATE TABLE IF NOT EXISTS events (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    type TEXT DEFAULT '',
    payload TEXT DEFAULT '',
    created_at REAL DEFAULT 0
);
"""


class Database:
    def __init__(self, path: str = "data/bot.db"):
        self.path = path
        os.makedirs(os.path.dirname(path) or ".", exist_ok=True)
        self.conn = sqlite3.connect(path, check_same_thread=False)
        self.conn.row_factory = sqlite3.Row
        self.conn.executescript(SCHEMA)
        self.conn.commit()
        self._seed_defaults()

    def _seed_defaults(self) -> None:
        defaults = [
            ("autobump_enabled", "true"),
            ("autoreply_enabled", "false"),
            ("safe_mode", "true"),
        ]
        for k, v in defaults:
            self.conn.execute("INSERT OR IGNORE INTO settings(key, value) VALUES(?, ?)", (k, v))
        # Шаблоны по умолчанию для FunTime (валюта)
        templates = [
            ("привет", "Привет! 👋 Продаю валюту на FunTime (mc.funtime.su). Цена за 1кк — в описании лота. Пиши, сколько нужно, выдам быстро!"),
            ("цена", "Цена за 1кк указана в лоте. Напиши, какой объём нужен — посчитаю точную сумму."),
            ("как получить", "После оплаты напиши свой ник в Minecraft и сумму. Переведу через /pay в течение пары минут. IP: mc.funtime.su"),
            ("funtime", "Да, продаю валюту на FunTime 1.21 (анархия). Выдача после оплаты, пиши ник и объём."),
        ]
        for trig, reply in templates:
            cur = self.conn.execute("SELECT id FROM autoreplies WHERE trigger=?", (trig,))
            if cur.fetchone() is None:
                self.conn.execute("INSERT INTO autoreplies(trigger, reply, enabled) VALUES(?,?,1)", (trig, reply))
        self.conn.commit()

    # --- settings ---
    def get_setting(self, key: str, default: str = "") -> str:
        row = self.conn.execute("SELECT value FROM settings WHERE key=?", (key,)).fetchone()
        return row["value"] if row else default

    def set_setting(self, key: str, value: str) -> None:
        self.conn.execute("INSERT OR REPLACE INTO settings(key, value) VALUES(?, ?)", (key, value))
        self.conn.commit()

    def get_bool(self, key: str, default: bool = False) -> bool:
        v = self.get_setting(key, "true" if default else "false")
        return v.lower() in ("1", "true", "yes", "on")

    def set_bool(self, key: str, value: bool) -> None:
        self.set_setting(key, "true" if value else "false")

    # --- orders ---
    def upsert_order(self, order: dict[str, Any]) -> bool:
        """Возвращает True если заказ новый (не было в базе)."""
        oid = int(order.get("id") or order.get("order_id") or 0)
        if oid == 0:
            return False
        row = self.conn.execute("SELECT notified FROM orders WHERE funpay_order_id=?", (oid,)).fetchone()
        is_new = row is None
        self.conn.execute(
            """INSERT INTO orders(funpay_order_id, buyer, price, currency, status, description, created_at, updated_at, notified)
               VALUES(?,?,?,?,?,?,?,?,?)
               ON CONFLICT(funpay_order_id) DO UPDATE SET
                 buyer=excluded.buyer, price=excluded.price, currency=excluded.currency,
                 status=excluded.status, description=excluded.description, updated_at=excluded.updated_at""",
            (
                oid,
                str(order.get("buyer", "")),
                float(order.get("price", 0) or 0),
                str(order.get("currency", "RUB")),
                str(order.get("status", "")),
                str(order.get("description", ""))[:500],
                float(order.get("created_at", time.time()) or time.time()),
                time.time(),
                1 if (row and row["notified"]) else 0,
            ),
        )
        self.conn.commit()
        return is_new

    def mark_notified(self, order_id: int) -> None:
        self.conn.execute("UPDATE orders SET notified=1 WHERE funpay_order_id=?", (order_id,))
        self.conn.commit()

    def recent_orders(self, limit: int = 10) -> list[dict]:
        rows = self.conn.execute("SELECT * FROM orders ORDER BY updated_at DESC LIMIT ?", (limit,)).fetchall()
        return [dict(r) for r in rows]

    def stats(self) -> dict:
        total = self.conn.execute("SELECT COUNT(*) c, COALESCE(SUM(price),0) s FROM orders").fetchone()
        return {"orders": total["c"], "revenue": float(total["s"])}

    # --- lots ---
    def save_lot(self, lot: dict[str, Any]) -> None:
        lid = int(lot.get("id") or lot.get("lot_id") or 0)
        if lid == 0:
            return
        self.conn.execute(
            """INSERT INTO lots(funpay_lot_id, title, price, currency, enabled, last_bump, updated_at)
               VALUES(?,?,?,?,1,0,?)
               ON CONFLICT(funpay_lot_id) DO UPDATE SET
                 title=excluded.title, price=excluded.price, currency=excluded.currency, updated_at=excluded.updated_at""",
            (lid, str(lot.get("title", ""))[:200], float(lot.get("price", 0) or 0), str(lot.get("currency", "RUB")), time.time()),
        )
        self.conn.commit()

    def mark_bumped(self, lot_id: int) -> None:
        self.conn.execute("UPDATE lots SET last_bump=? WHERE funpay_lot_id=?", (time.time(), lot_id))
        self.conn.commit()

    def list_lots(self) -> list[dict]:
        rows = self.conn.execute("SELECT * FROM lots ORDER BY funpay_lot_id").fetchall()
        return [dict(r) for r in rows]

    def set_lot_enabled(self, lot_id: int, enabled: bool) -> None:
        self.conn.execute("UPDATE lots SET enabled=? WHERE funpay_lot_id=?", (1 if enabled else 0, lot_id))
        self.conn.commit()

    # --- autoreplies ---
    def list_autoreplies(self) -> list[dict]:
        rows = self.conn.execute("SELECT * FROM autoreplies WHERE enabled=1 ORDER BY id").fetchall()
        return [dict(r) for r in rows]

    # --- events ---
    def log_event(self, etype: str, payload: Any = "") -> None:
        if not isinstance(payload, str):
            payload = json.dumps(payload, ensure_ascii=False, default=str)
        self.conn.execute("INSERT INTO events(type, payload, created_at) VALUES(?,?,?)", (etype, payload[:2000], time.time()))
        self.conn.commit()

    def recent_events(self, limit: int = 10) -> list[dict]:
        rows = self.conn.execute("SELECT * FROM events ORDER BY id DESC LIMIT ?", (limit,)).fetchall()
        return [dict(r) for r in rows]

    def close(self) -> None:
        self.conn.close()
