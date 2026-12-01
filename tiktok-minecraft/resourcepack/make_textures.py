#!/usr/bin/env python3
"""Рисует красивую текстуру "тротиловой шашки" для TNT-блока кодом
(не нейросетью), чтобы пиксель-арт был чистым и без артефактов:
3 связанные верёвкой шашки динамита с биркой и фитилём со искрой.
"""
import math
import os
from PIL import Image, ImageDraw

SIZE = 64
OUT_DIR = os.path.join(os.path.dirname(__file__), "assets", "minecraft", "textures", "block")
os.makedirs(OUT_DIR, exist_ok=True)

STICK_RED = (178, 28, 24)
STICK_RED_LIGHT = (231, 96, 70)
STICK_RED_DARK = (98, 14, 14)
ROPE = (150, 108, 58)
ROPE_DARK = (96, 66, 32)
CAP_BROWN = (58, 40, 26)
CAP_BROWN_DARK = (38, 26, 17)
LABEL_BG = (235, 219, 180)
LABEL_TEXT = (40, 20, 12)
FUSE_GREY = (90, 88, 86)
SPARK_OUTER = (255, 140, 30)
SPARK_INNER = (255, 235, 140)

STICK_X = [6, 24, 42]   # левый край каждой шашки
STICK_W = 16


def stick_shade(local_x, width):
    """Профиль яркости поперёк шашки: тёмный край -> светлая середина -> тёмный край."""
    t = local_x / max(1, width - 1)
    # параболический профиль с обводкой по краям
    edge = min(t, 1 - t) * 2  # 0 на краях, 1 в центре
    edge = max(0.0, min(1.0, edge))
    if edge < 0.18:
        return STICK_RED_DARK
    if edge < 0.55:
        return lerp(STICK_RED_DARK, STICK_RED, (edge - 0.18) / 0.37)
    return lerp(STICK_RED, STICK_RED_LIGHT, (edge - 0.55) / 0.45)


def lerp(c1, c2, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3))


def draw_rope_band(draw, y0, y1):
    for y in range(y0, y1):
        for x in range(0, SIZE):
            shade = ROPE if (x + y) % 4 < 2 else ROPE_DARK
            draw.point((x, y), fill=shade)


def draw_letter_T(draw, x0, y0, color, scale=1):
    draw.rectangle([x0, y0, x0 + 6 * scale, y0 + scale], fill=color)
    draw.rectangle([x0 + 2 * scale + 1, y0, x0 + 3 * scale + 1, y0 + 7 * scale], fill=color)


def draw_letter_N(draw, x0, y0, color, scale=1):
    draw.rectangle([x0, y0, x0 + scale, y0 + 7 * scale], fill=color)
    draw.rectangle([x0 + 5 * scale, y0, x0 + 6 * scale, y0 + 7 * scale], fill=color)
    for i in range(7 * scale + 1):
        px = x0 + scale + i * (4 * scale) // (7 * scale)
        draw.point((px, y0 + i), fill=color)
        draw.point((px + 1, y0 + i), fill=color)


def make_side_texture():
    img = Image.new("RGB", (SIZE, SIZE), CAP_BROWN_DARK)
    draw = ImageDraw.Draw(img)

    top_cap_h = 10
    bottom_cap_h = 6
    stick_top = top_cap_h
    stick_bottom = SIZE - bottom_cap_h

    # верхняя и нижняя "шапки" держателя
    draw.rectangle([0, 0, SIZE - 1, top_cap_h - 1], fill=CAP_BROWN)
    draw.rectangle([0, SIZE - bottom_cap_h, SIZE - 1, SIZE - 1], fill=CAP_BROWN_DARK)

    # сами шашки (вертикальные "цилиндры")
    for sx in STICK_X:
        for lx in range(STICK_W):
            color = stick_shade(lx, STICK_W)
            draw.line([(sx + lx, stick_top), (sx + lx, stick_bottom)], fill=color)

    # верёвочные обвязки
    draw_rope_band(draw, 16, 20)
    draw_rope_band(draw, 46, 50)

    # бумажная бирка с "TNT" поверх средней шашки
    label_x0, label_y0, label_x1, label_y1 = 14, 26, 50, 40
    draw.rectangle([label_x0, label_y0, label_x1, label_y1], fill=LABEL_BG)
    draw.rectangle([label_x0, label_y0, label_x1, label_y1], outline=STICK_RED_DARK)
    draw_letter_T(draw, label_x0 + 3, label_y0 + 3, LABEL_TEXT, scale=1)
    draw_letter_N(draw, label_x0 + 12, label_y0 + 3, LABEL_TEXT, scale=1)
    draw_letter_T(draw, label_x0 + 21, label_y0 + 3, LABEL_TEXT, scale=1)

    # фитиль, торчащий из верхней шапки, зигзагом вверх к искре
    fuse_points = [(32, top_cap_h), (29, 6), (34, 3), (31, 0)]
    for i in range(len(fuse_points) - 1):
        draw.line([fuse_points[i], fuse_points[i + 1]], fill=FUSE_GREY, width=2)

    # искра на конце фитиля
    spark_x, spark_y = 31, 0
    draw.ellipse([spark_x - 3, spark_y - 2, spark_x + 3, spark_y + 3], fill=SPARK_OUTER)
    draw.ellipse([spark_x - 1, spark_y - 1, spark_x + 2, spark_y + 2], fill=SPARK_INNER)
    for ang in range(0, 360, 45):
        dx = round(4 * math.cos(math.radians(ang)))
        dy = round(4 * math.sin(math.radians(ang)))
        draw.point((spark_x + dx, spark_y + dy), fill=SPARK_OUTER)

    return img


def make_top_texture(with_fuse=True):
    img = Image.new("RGB", (SIZE, SIZE), CAP_BROWN)
    draw = ImageDraw.Draw(img)

    centers = [(14, 32), (32, 32), (50, 32)]
    radius = 13
    for cx, cy in centers:
        for r, col in [
            (radius, STICK_RED_DARK),
            (radius - 3, STICK_RED),
            (radius - 7, STICK_RED_LIGHT),
        ]:
            draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col)

    # верёвка-кольцо поверх всех трёх срезов
    draw.line([(0, 18), (SIZE, 18)], fill=ROPE, width=4)
    draw.line([(0, 46), (SIZE, 46)], fill=ROPE, width=4)

    if with_fuse:
        draw.ellipse([27, 27, 37, 37], fill=FUSE_GREY)
        draw.ellipse([30, 30, 34, 34], fill=SPARK_INNER)

    return img


def make_bottom_texture():
    img = Image.new("RGB", (SIZE, SIZE), CAP_BROWN_DARK)
    draw = ImageDraw.Draw(img)

    centers = [(14, 32), (32, 32), (50, 32)]
    radius = 13
    for cx, cy in centers:
        for r, col in [
            (radius, STICK_RED_DARK),
            (radius - 4, lerp(STICK_RED_DARK, STICK_RED, 0.5)),
        ]:
            draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col)

    draw.line([(0, 18), (SIZE, 18)], fill=ROPE_DARK, width=4)
    draw.line([(0, 46), (SIZE, 46)], fill=ROPE_DARK, width=4)
    return img


def make_rope_texture():
    """Сплошная текстура для объёмных верёвочных обвязок (выступают над кубом)."""
    img = Image.new("RGB", (SIZE, SIZE), ROPE)
    draw = ImageDraw.Draw(img)
    for y in range(SIZE):
        for x in range(SIZE):
            shade = ROPE if (x + y) % 5 < 3 else ROPE_DARK
            draw.point((x, y), fill=shade)
    draw.rectangle([0, 0, SIZE - 1, SIZE - 1], outline=ROPE_DARK)
    return img


def make_fuse_texture():
    """Текстура для торчащего объёмного фитиля: верхняя половина — яркая искра
    (используется для верхней грани), нижняя половина — серый шнур (для боковых
    граней). UV 0-16 всегда соответствует всему файлу, поэтому верх/низ можно
    адресовать отдельными UV-прямоугольниками одной текстуры."""
    img = Image.new("RGB", (SIZE, SIZE), FUSE_GREY)
    draw = ImageDraw.Draw(img)

    # нижняя половина — серый перекрученный шнур
    cord_top = SIZE // 2
    for y in range(cord_top, SIZE):
        for x in range(SIZE):
            shade = FUSE_GREY if (x + y) % 6 < 3 else lerp(FUSE_GREY, (60, 58, 56), 1.0)
            draw.point((x, y), fill=shade)

    # верхняя половина — яркая искра/пламя
    draw.rectangle([0, 0, SIZE - 1, cord_top - 1], fill=lerp(SPARK_OUTER, (120, 40, 0), 0.6))
    cx, cy = SIZE // 2, cord_top // 2
    draw.ellipse([cx - 14, cy - 12, cx + 14, cy + 12], fill=SPARK_OUTER)
    draw.ellipse([cx - 8, cy - 7, cx + 8, cy + 7], fill=SPARK_INNER)
    for ang in range(0, 360, 30):
        dx = round(16 * math.cos(math.radians(ang)))
        dy = round(13 * math.sin(math.radians(ang)))
        draw.line([(cx, cy), (cx + dx, cy + dy)], fill=SPARK_OUTER, width=1)

    return img


side = make_side_texture()
side.save(os.path.join(OUT_DIR, "tnt_side.png"))

top = make_top_texture(with_fuse=True)
top.save(os.path.join(OUT_DIR, "tnt_top.png"))

bottom = make_bottom_texture()
bottom.save(os.path.join(OUT_DIR, "tnt_bottom.png"))

rope = make_rope_texture()
rope.save(os.path.join(OUT_DIR, "tnt_rope.png"))

fuse = make_fuse_texture()
fuse.save(os.path.join(OUT_DIR, "tnt_fuse.png"))

print("Saved textures to", OUT_DIR)
