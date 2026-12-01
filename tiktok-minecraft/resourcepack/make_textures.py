#!/usr/bin/env python3
"""Рисует текстуры "круглой бомбочки" для TNT-блока кодом (не нейросетью,
чтобы пиксель-арт был чистым и без артефактов): классическая мультяшная
чёрная круглая бомба с глянцевым бликом и фитилём со искрой на конце.

Сама "округлость" достигается не только текстурой, но и геометрией модели
(assets/minecraft/models/block/tnt.json) — туда ступенчато собран силуэт
шара из нескольких кубов разной ширины (широкий "экватор" + узкие "полюса").
Эта текстура красит силуэт так, чтобы он читался как гладкая глянцевая сфера:
один непрерывный вертикальный градиент с бликом, который модель нарезает по
высоте на нужные полоски для каждого слоя.
"""
import math
import os
from PIL import Image, ImageDraw

SIZE = 64
OUT_DIR = os.path.join(os.path.dirname(__file__), "assets", "minecraft", "textures", "block")
os.makedirs(OUT_DIR, exist_ok=True)

BOMB_BASE = (20, 20, 27)
BOMB_DARK = (6, 6, 9)
BOMB_HILITE = (220, 225, 235)
SOCKET_BROWN = (58, 40, 26)
SOCKET_BROWN_DARK = (38, 26, 17)
FUSE_GREY = (95, 92, 90)
FUSE_GREY_DARK = (62, 60, 58)
SPARK_OUTER = (255, 140, 30)
SPARK_INNER = (255, 235, 140)


def lerp(c1, c2, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3))


def make_bomb_side():
    """Непрерывный вертикальный градиент глянцевой чёрной сферы с мягким
    бликом в верхней трети (там, где по модели находится 'экватор'/верх
    шара) и затемнением к самому верху (фитильный колпачок) и низу (тень
    контакта с землёй)."""
    img = Image.new("RGB", (SIZE, SIZE))
    draw = ImageDraw.Draw(img)

    hx, hy = SIZE * 0.36, SIZE * 0.30
    radius = SIZE * 0.62

    for y in range(SIZE):
        for x in range(SIZE):
            dist = math.hypot(x - hx, y - hy)
            t = max(0.0, 1.0 - dist / radius)
            t = t ** 2.2
            color = lerp(BOMB_BASE, BOMB_HILITE, t * 0.85)

            # виньетка у самых краёв (верхний колпачок/нижняя тень)
            edge = 0.0
            if y < 8:
                edge = (8 - y) / 8
            elif y > SIZE - 10:
                edge = (y - (SIZE - 10)) / 10
            color = lerp(color, BOMB_DARK, edge * 0.8)

            draw.point((x, y), fill=color)

    # тонкий тёмный шов-экватор для фактуры металла/литья
    for seam_y in (int(SIZE * 0.34), int(SIZE * 0.62)):
        for x in range(SIZE):
            base = img.getpixel((x, seam_y))
            img.putpixel((x, seam_y), lerp(base, BOMB_DARK, 0.35))

    return img


def make_bomb_top():
    """Вид сверху: тёмная сфера-колпачок с гнездом для фитиля в центре."""
    img = Image.new("RGB", (SIZE, SIZE), BOMB_DARK)
    draw = ImageDraw.Draw(img)
    cx, cy = SIZE // 2, SIZE // 2
    for r, col in [
        (28, BOMB_DARK),
        (24, BOMB_BASE),
        (16, lerp(BOMB_BASE, BOMB_HILITE, 0.35)),
    ]:
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col)

    draw.ellipse([cx - 7, cy - 7, cx + 7, cy + 7], fill=SOCKET_BROWN_DARK)
    draw.ellipse([cx - 5, cy - 5, cx + 5, cy + 5], fill=SOCKET_BROWN)
    return img


def make_bomb_bottom():
    """Вид снизу: самая тёмная часть сферы, с лёгким контактным ободком."""
    img = Image.new("RGB", (SIZE, SIZE), BOMB_DARK)
    draw = ImageDraw.Draw(img)
    cx, cy = SIZE // 2, SIZE // 2
    for r, col in [
        (28, BOMB_DARK),
        (25, lerp(BOMB_DARK, BOMB_BASE, 0.5)),
        (14, BOMB_DARK),
    ]:
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col)
    draw.ellipse([cx - 28, cy - 28, cx + 28, cy + 28], outline=lerp(BOMB_BASE, BOMB_HILITE, 0.2), width=1)
    return img


def make_bomb_fuse():
    """Верхняя половина текстуры — яркая искра (для верхней грани фитиля),
    нижняя половина — серый перекрученный шнур (для боковых граней)."""
    img = Image.new("RGB", (SIZE, SIZE), FUSE_GREY)
    draw = ImageDraw.Draw(img)

    cord_top = SIZE // 2
    for y in range(cord_top, SIZE):
        for x in range(SIZE):
            shade = FUSE_GREY if (x + y) % 6 < 3 else FUSE_GREY_DARK
            draw.point((x, y), fill=shade)

    draw.rectangle([0, 0, SIZE - 1, cord_top - 1], fill=lerp(SPARK_OUTER, (110, 35, 0), 0.65))
    cx, cy = SIZE // 2, cord_top // 2
    draw.ellipse([cx - 14, cy - 12, cx + 14, cy + 12], fill=SPARK_OUTER)
    draw.ellipse([cx - 8, cy - 7, cx + 8, cy + 7], fill=SPARK_INNER)
    for ang in range(0, 360, 30):
        dx = round(16 * math.cos(math.radians(ang)))
        dy = round(13 * math.sin(math.radians(ang)))
        draw.line([(cx, cy), (cx + dx, cy + dy)], fill=SPARK_OUTER, width=1)

    return img


side = make_bomb_side()
side.save(os.path.join(OUT_DIR, "tnt_side.png"))

top = make_bomb_top()
top.save(os.path.join(OUT_DIR, "tnt_top.png"))

bottom = make_bomb_bottom()
bottom.save(os.path.join(OUT_DIR, "tnt_bottom.png"))

fuse = make_bomb_fuse()
fuse.save(os.path.join(OUT_DIR, "tnt_fuse.png"))

print("Saved textures to", OUT_DIR)
