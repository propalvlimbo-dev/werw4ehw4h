#!/usr/bin/env python3
"""Рисует текстуры для ДВУХ ракет кодом (не нейросетью, чтобы пиксель-арт
был чистым и без артефактов):

  1. "Мини-ракета" (обычная) — падает при каждом сообщении в чате / лайках /
     подарках. Бело-красная классическая ракета. Используется моделью
     assets/minecraft/models/block/tnt.json (так рендерится падающий
     TNTPrimed — это ванильный путь модели для летящей зажжённой "бомбы").

  2. "Мега-ракета" — отдельная, более крупная и заметная золотисто-огненная
     ракета. Выдаётся один раз за 10 000 суммарных лайков за эфир.
     Используется моделью assets/minecraft/models/block/dragon_egg.json
     (это блок, которым притворяется специальный FallingBlock мега-награды).

Обе модели собраны из конуса-носа, цилиндрического корпуса, кольца-полосы
и четырёх стабилизаторов (плавников) снизу — геометрия в
make_rocket_models.py.
"""
import math
import os
from PIL import Image, ImageDraw

SIZE = 64
OUT_DIR = os.path.join(os.path.dirname(__file__), "assets", "minecraft", "textures", "block")
os.makedirs(OUT_DIR, exist_ok=True)


def lerp(c1, c2, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3))


def vertical_gradient(top, bottom, hilite_frac=0.28, hilite_width=0.22, hilite_strength=0.5):
    """Текстура цилиндрического корпуса: вертикальный градиент между двумя
    цветами + мягкая вертикальная световая полоса-блик (имитация глянца)."""
    img = Image.new("RGB", (SIZE, SIZE))
    draw = ImageDraw.Draw(img)
    for y in range(SIZE):
        t = y / (SIZE - 1)
        base = lerp(top, bottom, t)
        for x in range(SIZE):
            fx = x / (SIZE - 1)
            dist = abs(fx - hilite_frac)
            glow = max(0.0, 1.0 - dist / hilite_width)
            glow = glow ** 1.6
            color = lerp(base, (255, 255, 255), glow * hilite_strength)
            draw.point((x, y), fill=color)
    return img


def add_window(img, color_outer, color_inner, cy_frac=0.42, r=7):
    cx, cy = SIZE // 2, int(SIZE * cy_frac)
    draw = ImageDraw.Draw(img)
    draw.ellipse([cx - r - 2, cy - r - 2, cx + r + 2, cy + r + 2], fill=color_outer)
    draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=color_inner)
    draw.ellipse([cx - r + 3, cy - r + 3, cx - 1, cy - 1], fill=lerp(color_inner, (255, 255, 255), 0.6))
    return img


def add_stripe(img, color, y0, y1):
    draw = ImageDraw.Draw(img)
    draw.rectangle([0, y0, SIZE - 1, y1], fill=color)
    return img


def make_nose(tip_color, base_color):
    """Коническая текстура носа: яркое пятно-блик у 'вершины', затемнение к краю."""
    img = Image.new("RGB", (SIZE, SIZE), base_color)
    draw = ImageDraw.Draw(img)
    cx, cy = int(SIZE * 0.40), int(SIZE * 0.30)
    for r, t in [(40, 0.0), (30, 0.25), (20, 0.55), (10, 0.85)]:
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=lerp(base_color, tip_color, t))
    return img


def make_fin(color_light, color_dark):
    img = Image.new("RGB", (SIZE, SIZE), color_dark)
    draw = ImageDraw.Draw(img)
    draw.polygon([(0, SIZE), (SIZE, SIZE), (SIZE * 0.35, 0)], fill=color_light)
    draw.polygon([(0, SIZE), (SIZE * 0.5, SIZE), (SIZE * 0.35, 0)], fill=lerp(color_light, (255, 255, 255), 0.25))
    return img


def make_nozzle(outer, inner, spark_outer, spark_inner):
    img = Image.new("RGB", (SIZE, SIZE), outer)
    draw = ImageDraw.Draw(img)
    cx, cy = SIZE // 2, SIZE // 2
    draw.ellipse([cx - 26, cy - 26, cx + 26, cy + 26], fill=inner)
    draw.ellipse([cx - 16, cy - 16, cx + 16, cy + 16], fill=spark_outer)
    draw.ellipse([cx - 8, cy - 8, cx + 8, cy + 8], fill=spark_inner)
    for ang in range(0, 360, 20):
        dx = round(30 * math.cos(math.radians(ang)))
        dy = round(30 * math.sin(math.radians(ang)))
        draw.line([(cx, cy), (cx + dx, cy + dy)], fill=spark_outer, width=1)
    return img


# ==================== 1) ОБЫЧНАЯ МИНИ-РАКЕТА (бело-красная) ====================
ROCKET_WHITE = (235, 238, 242)
ROCKET_WHITE_DK = (170, 175, 182)
ROCKET_RED = (196, 30, 30)
ROCKET_RED_DK = (120, 14, 14)
ROCKET_GREY = (90, 92, 98)
ROCKET_GREY_DK = (46, 47, 52)

body = vertical_gradient(ROCKET_WHITE, ROCKET_WHITE_DK, hilite_strength=0.45)
body = add_stripe(body, ROCKET_RED, int(SIZE * 0.56), int(SIZE * 0.70))
body = add_window(body, ROCKET_GREY_DK, (120, 190, 220))
body.save(os.path.join(OUT_DIR, "rocket_body.png"))

nose = make_nose(ROCKET_WHITE, ROCKET_RED_DK)
nose.save(os.path.join(OUT_DIR, "rocket_nose.png"))

fin = make_fin(ROCKET_RED, ROCKET_RED_DK)
fin.save(os.path.join(OUT_DIR, "rocket_fin.png"))

nozzle = make_nozzle(ROCKET_GREY_DK, ROCKET_GREY, (255, 150, 30), (255, 230, 140))
nozzle.save(os.path.join(OUT_DIR, "rocket_nozzle.png"))

ring = Image.new("RGB", (SIZE, SIZE), ROCKET_RED)
ring.save(os.path.join(OUT_DIR, "rocket_ring.png"))


# ==================== 2) МЕГА-РАКЕТА (золотисто-огненная, крупнее) ====================
MEGA_GOLD = (255, 205, 60)
MEGA_GOLD_DK = (184, 128, 10)
MEGA_FLAME = (255, 90, 10)
MEGA_FLAME_DK = (140, 30, 0)
MEGA_DARK = (60, 44, 18)
MEGA_DARK2 = (30, 22, 9)

mega_body = vertical_gradient(MEGA_GOLD, MEGA_GOLD_DK, hilite_strength=0.55)
mega_body = add_stripe(mega_body, MEGA_FLAME, int(SIZE * 0.52), int(SIZE * 0.68))
mega_body = add_window(mega_body, MEGA_DARK2, (255, 240, 180), r=9)
mega_body.save(os.path.join(OUT_DIR, "mega_rocket_body.png"))

mega_nose = make_nose(MEGA_GOLD, MEGA_FLAME_DK)
mega_nose.save(os.path.join(OUT_DIR, "mega_rocket_nose.png"))

mega_fin = make_fin(MEGA_FLAME, MEGA_FLAME_DK)
mega_fin.save(os.path.join(OUT_DIR, "mega_rocket_fin.png"))

mega_nozzle = make_nozzle(MEGA_DARK2, MEGA_DARK, (255, 170, 20), (255, 245, 180))
mega_nozzle.save(os.path.join(OUT_DIR, "mega_rocket_nozzle.png"))

mega_ring = Image.new("RGB", (SIZE, SIZE), MEGA_FLAME)
mega_ring.save(os.path.join(OUT_DIR, "mega_rocket_ring.png"))

print("Saved rocket textures to", OUT_DIR)
