"""Настройки бота. Читаются из .env / переменных окружения."""
from __future__ import annotations

import os
from dataclasses import dataclass

from dotenv import load_dotenv

load_dotenv()


def _bool(v: str | None, default: bool = False) -> bool:
    if v is None:
        return default
    return v.strip().lower() in ("1", "true", "yes", "on")


def _int(v: str | None, default: int) -> int:
    try:
        return int(v) if v is not None else default
    except ValueError:
        return default


@dataclass
class Settings:
    funpay_golden_key: str = ""
    funpay_user_agent: str = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    telegram_bot_token: str = ""
    telegram_chat_id: int = 0
    safe_mode: bool = True
    autobump_enabled: bool = True
    autoreply_enabled: bool = False
    poll_interval: int = 20
    bump_interval: int = 600
    db_path: str = "data/bot.db"

    @classmethod
    def from_env(cls) -> "Settings":
        return cls(
            funpay_golden_key=os.getenv("FUNPAY_GOLDEN_KEY", "").strip(),
            funpay_user_agent=os.getenv("FUNPAY_USER_AGENT", cls.funpay_user_agent).strip() or cls.funpay_user_agent,
            telegram_bot_token=os.getenv("TELEGRAM_BOT_TOKEN", "").strip(),
            telegram_chat_id=_int(os.getenv("TELEGRAM_CHAT_ID"), 0),
            safe_mode=_bool(os.getenv("SAFE_MODE"), True),
            autobump_enabled=_bool(os.getenv("AUTOBUMP_ENABLED"), True),
            autoreply_enabled=_bool(os.getenv("AUTOREPLY_ENABLED"), False),
            poll_interval=_int(os.getenv("POLL_INTERVAL"), 20),
            bump_interval=_int(os.getenv("BUMP_INTERVAL"), 600),
            db_path=os.getenv("DB_PATH", "data/bot.db"),
        )

    @property
    def funpay_configured(self) -> bool:
        return bool(self.funpay_golden_key and self.funpay_golden_key != "сюда_вставь_golden_key")

    @property
    def telegram_configured(self) -> bool:
        return bool(self.telegram_bot_token and self.telegram_bot_token != "сюда_вставь_токен_бота" and self.telegram_chat_id != 0)

    def validate(self) -> list[str]:
        """Возвращает список проблем с конфигурацией (пусто = всё ок)."""
        problems = []
        if not self.telegram_configured:
            problems.append("TELEGRAM_BOT_TOKEN / TELEGRAM_CHAT_ID не заданы (см. .env.example)")
        if not self.funpay_configured:
            problems.append("FUNPAY_GOLDEN_KEY не задан — бот будет работать в DEMO-режиме без FunPay")
        return problems
