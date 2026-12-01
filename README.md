# FunPay Auto-Sale Bot (FunTime)

Личный бот для автоматизации продаж валюты FunTime на FunPay с управлением через Telegram.

## Что умеет сейчас (Этап 1 — FunPay + Telegram)
- **Уведомления о новых заказах и сообщениях** в Telegram.
- **Автоподнятие лотов** с антибан-джиттером (±20% к интервалу).
- **Автоответы в чаты** по ключевым словам (шаблоны под FunTime уже в базе).
- **Telegram-панель** (`/start` или `/panel`): баланс, лоты, заказы, статистика, кнопка «Поднять сейчас», переключатели режимов.
- **SAFE_MODE** (`true` по умолчанию): ничего не меняет и не отправляет на FunPay, только логирует. Удобно для безопасного первого запуска.
- **DEMO-режим**: если не задан `FUNPAY_GOLDEN_KEY`, работает с тестовыми данными, чтобы проверить Telegram-панель.

## Быстрый старт (локально)

1. Установи зависимости (Python 3.11+):
   ```bash
   python -m venv .venv
   # Windows: .venv\Scripts\activate
   # Linux/macOS: source .venv/bin/activate
   pip install -r requirements.txt
   ```

2. Создай `.env` из шаблона:
   ```bash
   cp .env.example .env
   ```
   Заполни в `.env`:
   - `TELEGRAM_BOT_TOKEN` — от `@BotFather`
   - `TELEGRAM_CHAT_ID` — свой ID (можно узнать у `@userinfobot`)
   - `FUNPAY_GOLDEN_KEY` и `FUNPAY_USER_AGENT` — из cookies браузера на `funpay.com`

3. Запусти:
   ```bash
   python main.py
   ```
   Напиши своему боту в Telegram `/start`.

4. Когда убедишься, что всё работает, поставь `SAFE_MODE=false` в `.env` (или переключи кнопкой в Telegram).

## Структура
- `main.py` — точка входа
- `config.py` — загрузка настроек из `.env`
- `database.py` — SQLite (`data/bot.db`)
- `funpay_client.py` — обёртка над `funpay-api-python`
- `modules/autobump.py` — автоподнятие лотов
- `modules/autoreply.py` — опрос заказов/чатов и автоответы
- `tg_panel.py` — Telegram-панель (`aiogram` 3)

## Этап 2 (дальше)
Подключение автовыдачи на сервере FunTime (`mc.funtime.su`) после того, как выберем способ доставки.
