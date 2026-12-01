#!/usr/bin/env python3
"""Генерирует минималистичную оверлей-карточку правил TikTok-эфира.
Рисуется кодом (не диффузионной моделью), чтобы текст был 100% точным,
а стиль — чистым и плоским (flat design), без "нейрослопа".
"""
import math
from PIL import Image, ImageDraw, ImageFont, ImageFilter

W, H = 1080, 1600
FONT_DIR = "/usr/share/fonts/truetype/dejavu"

def font(path, size):
    return ImageFont.truetype(path, size)

F_BOLD = f"{FONT_DIR}/DejaVuSans-Bold.ttf"
F_REG = f"{FONT_DIR}/DejaVuSans.ttf"

# ---------- palette ----------
BG_TOP = (14, 12, 18)
BG_BOTTOM = (22, 14, 16)
CARD_BG = (28, 26, 32)
CARD_BORDER = (46, 43, 52)
ACCENT = (255, 76, 48)       # красно-оранжевый (TNT)
ACCENT_GOLD = (255, 196, 48) # для "мега" уровня
WHITE = (247, 246, 248)
GRAY = (160, 158, 168)
GREEN_LIVE = (255, 59, 59)

img = Image.new("RGB", (W, H), BG_TOP)
draw = ImageDraw.Draw(img)

# vertical gradient background
for y in range(H):
    t = y / H
    r = int(BG_TOP[0] + (BG_BOTTOM[0] - BG_TOP[0]) * t)
    g = int(BG_TOP[1] + (BG_BOTTOM[1] - BG_TOP[1]) * t)
    b = int(BG_TOP[2] + (BG_BOTTOM[2] - BG_TOP[2]) * t)
    draw.line([(0, y), (W, y)], fill=(r, g, b))

def text_w(d, txt, f):
    bbox = d.textbbox((0, 0), txt, font=f)
    return bbox[2] - bbox[0], bbox[3] - bbox[1]

def draw_tracked_text(d, pos, txt, f, fill, tracking=0):
    x, y = pos
    for ch in txt:
        d.text((x, y), ch, font=f, fill=fill)
        w = d.textlength(ch, font=f)
        x += w + tracking
    return x

# ---------- LIVE badge top-left ----------
badge_x, badge_y = 64, 56
draw.ellipse([badge_x, badge_y + 6, badge_x + 16, badge_y + 22], fill=GREEN_LIVE)
f_small = font(F_BOLD, 26)
draw.text((badge_x + 26, badge_y), "LIVE", font=f_small, fill=WHITE)

f_tiny = font(F_REG, 24)
tt = "TIKTOK \u00d7 MINECRAFT"
tw, th = text_w(draw, tt, f_tiny)
draw.text((W - 64 - tw, badge_y + 2), tt, font=f_tiny, fill=GRAY)

# ---------- Title ----------
f_title = font(F_BOLD, 74)
lines = ["ПИШИ.", "ЛАЙКАЙ.", "ВЗРЫВАЙ."]
colors = [WHITE, WHITE, ACCENT]
y = 120
title_h = 0
for ln, col in zip(lines, colors):
    tw, th = text_w(draw, ln, f_title)
    draw.text(((W - tw) // 2, y), ln, font=f_title, fill=col)
    y += th + 18
title_bottom = y + 10

f_sub = font(F_REG, 30)
sub = "правила этого эфира"
tw, th = text_w(draw, sub, f_sub)
draw.text(((W - tw) // 2, title_bottom), sub, font=f_sub, fill=GRAY)
title_bottom += th + 48

# ---------- Icon drawing helpers (flat, hand-drawn) ----------

def circle_bg(cx, cy, r, color):
    draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=color)

def icon_chat(cx, cy, r, color):
    circle_bg(cx, cy, r, color)
    bw, bh = r * 1.15, r * 0.8
    bx, by = cx - bw / 2, cy - bh / 2 - r * 0.08
    draw.rounded_rectangle([bx, by, bx + bw, by + bh], radius=10, fill=WHITE)
    tail = [(cx - r * 0.15, by + bh), (cx + r * 0.05, by + bh), (cx - r * 0.1, by + bh + r * 0.3)]
    draw.polygon(tail, fill=WHITE)
    dot_r = r * 0.07
    for i, dx in enumerate([-0.28, 0, 0.28]):
        dcx = cx + dx * r
        dcy = by + bh / 2
        draw.ellipse([dcx - dot_r, dcy - dot_r, dcx + dot_r, dcy + dot_r], fill=color)

def icon_heart(cx, cy, r, color, scale=1.0):
    circle_bg(cx, cy, r, color)
    s = r * 0.62 * scale
    lr = s * 0.55
    draw.ellipse([cx - s, cy - s * 0.5 - lr * 0.1, cx - s + lr * 2, cy - s * 0.5 + lr * 1.8], fill=WHITE)
    draw.ellipse([cx, cy - s * 0.5 - lr * 0.1, cx + lr * 2, cy - s * 0.5 + lr * 1.8], fill=WHITE)
    draw.polygon([
        (cx - s, cy - s * 0.1),
        (cx + s, cy - s * 0.1),
        (cx, cy + s * 1.15),
    ], fill=WHITE)

def icon_flower(cx, cy, r, color):
    circle_bg(cx, cy, r, color)
    petal_r = r * 0.26
    dist = r * 0.34
    for i in range(5):
        ang = math.radians(90 + i * 72)
        px = cx + dist * math.cos(ang)
        py = cy - dist * math.sin(ang)
        draw.ellipse([px - petal_r, py - petal_r, px + petal_r, py + petal_r], fill=WHITE)
    cr = r * 0.22
    draw.ellipse([cx - cr, cy - cr, cx + cr, cy + cr], fill=color)
    draw.ellipse([cx - cr * 0.6, cy - cr * 0.6, cx + cr * 0.6, cy + cr * 0.6], fill=WHITE)

def icon_gift(cx, cy, r, color):
    circle_bg(cx, cy, r, color)
    bw, bh = r * 1.05, r * 0.78
    bx, by = cx - bw / 2, cy - bh / 2 + r * 0.12
    draw.rounded_rectangle([bx, by, bx + bw, by + bh], radius=6, fill=WHITE)
    lw = bw * 0.16
    draw.rectangle([cx - lw / 2, by, cx + lw / 2, by + bh], fill=color)
    lh = bh * 0.16
    draw.rectangle([bx, by + bh * 0.5 - lh / 2, bx + bw, by + bh * 0.5 + lh / 2], fill=color)
    lid_y0 = by - r * 0.16
    draw.rounded_rectangle([bx - r * 0.04, lid_y0, bx + bw + r * 0.04, by + 4], radius=5, fill=WHITE)
    bow_r = r * 0.14
    draw.ellipse([cx - bow_r * 2.1, lid_y0 - bow_r * 1.1, cx - bow_r * 0.3, lid_y0 + bow_r * 0.6], fill=WHITE)
    draw.ellipse([cx + bow_r * 0.3, lid_y0 - bow_r * 1.1, cx + bow_r * 2.1, lid_y0 + bow_r * 0.6], fill=WHITE)

def icon_burst(cx, cy, r, color):
    circle_bg(cx, cy, r, color)
    points = []
    n = 8
    for i in range(n * 2):
        ang = math.pi * i / n
        rad = r * (0.82 if i % 2 == 0 else 0.38)
        points.append((cx + rad * math.sin(ang), cy - rad * math.cos(ang)))
    draw.polygon(points, fill=WHITE)
    cr = r * 0.2
    draw.ellipse([cx - cr, cy - cr, cx + cr, cy + cr], fill=color)

# ---------- Rows ----------
rows = [
    dict(icon=icon_chat, trigger="СООБЩЕНИЕ \u00abТНТ\u00bb В ЧАТЕ", result="МИНИ-ВЗРЫВ", accent=ACCENT, scale=1.0),
    dict(icon=icon_heart, trigger="100 ЛАЙКОВ", result="ВЗРЫВ", accent=ACCENT, scale=1.0),
    dict(icon=icon_flower, trigger="1 ПОДАРОК \u00abРОЗА\u00bb", result="3 ТНТ", accent=ACCENT, scale=1.0),
    dict(icon=icon_gift, trigger="ЛЮБОЙ ПОДАРОК ОТ 10 МОНЕТ", result="31 ТНТ", accent=ACCENT, scale=1.0),
    dict(icon=icon_burst, trigger="10 000 ЛАЙКОВ", result="МЕГА-ВЗРЫВ", accent=ACCENT_GOLD, scale=1.15),
]

card_x0, card_x1 = 56, W - 56
card_h = 194
gap = 22
y = title_bottom + 6

f_trigger = font(F_REG, 30)
f_result = font(F_BOLD, 52)

for row in rows:
    is_mega = row["accent"] == ACCENT_GOLD
    border_col = ACCENT_GOLD if is_mega else CARD_BORDER
    border_w = 3 if is_mega else 2
    draw.rounded_rectangle([card_x0, y, card_x1, y + card_h], radius=28, fill=CARD_BG,
                            outline=border_col, width=border_w)

    r_icon = 56 * row["scale"]
    icon_cx = card_x0 + 48 + r_icon
    icon_cy = y + card_h / 2
    if row["icon"] is icon_heart:
        row["icon"](icon_cx, icon_cy, r_icon, row["accent"], row["scale"])
    else:
        row["icon"](icon_cx, icon_cy, r_icon, row["accent"])

    text_x = icon_cx + r_icon + 40
    tw_t, th_t = text_w(draw, row["trigger"], f_trigger)
    tw_r, th_r = text_w(draw, row["result"], f_result)
    block_h = th_t + 10 + th_r
    ty = y + (card_h - block_h) / 2
    draw.text((text_x, ty), row["trigger"], font=f_trigger, fill=GRAY)
    draw.text((text_x, ty + th_t + 10), row["result"], font=f_result, fill=row["accent"])

    y += card_h + gap

# ---------- Footer CTA ----------
footer_y = y + 10
f_cta = font(F_BOLD, 36)
cta = "ЖМИ \u2764 ИЛИ ПИШИ \u00abТНТ\u00bb ПРЯМО СЕЙЧАС"
tw, th = text_w(draw, cta, f_cta)
# pill background
pad_x, pad_y = 36, 20
pill_box = [ (W - tw) / 2 - pad_x, footer_y - pad_y, (W + tw) / 2 + pad_x, footer_y + th + pad_y ]
draw.rounded_rectangle(pill_box, radius=(pill_box[3]-pill_box[1])/2, fill=ACCENT)
draw.text(((W - tw) / 2, footer_y), cta, font=f_cta, fill=WHITE)

img.save("/home/user/werw4ehw4h/tiktok-minecraft/overlay/rules-overlay.png")
print("saved", img.size)
