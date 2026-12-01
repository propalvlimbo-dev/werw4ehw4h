#!/usr/bin/env python3
"""Генерирует JSON-модели двух ракет из простых "кубических" элементов
(носовой конус собран из сужающихся кверху сегментов, корпус-цилиндр,
декоративное кольцо-полоса и 4 стабилизатора-плавника снизу, плюс сопло).

  - assets/minecraft/models/block/tnt.json       -> ОБЫЧНАЯ мини-ракета
    (этот путь — стандартная модель, которой ванильный клиент рисует
    падающую зажжённую сущность TNTPrimed, поэтому именно её мы
    переопределяем для мини-ракеты, летящей при каждом сообщении чата/
    лайке/подарке).

  - assets/minecraft/models/block/dragon_egg.json -> МЕГА-ракета
    (крупнее и ярче; плагин временно превращает её в "блок" dragon_egg
    через FallingBlock -> эта модель и рисуется -> при касании земли
    FallingBlock удаляется и вместо нормальной установки блока происходит
    взрыв, см. ActionQueue.onFallingBlockLand в плагине).
"""
import json
import os

OUT_DIR = os.path.join(os.path.dirname(__file__), "assets", "minecraft", "models", "block")
os.makedirs(OUT_DIR, exist_ok=True)

FULL_UV = [0, 0, 16, 16]


def box(comment, frm, to, tex, faces=("north", "south", "east", "west", "up", "down"), uv=None):
    uv = uv or FULL_UV
    element = {"__comment": comment, "from": frm, "to": to, "faces": {}}
    for f in faces:
        element["faces"][f] = {"uv": uv, "texture": tex}
    return element


def build_rocket(prefix, nozzle, body, ring, shoulder, nose_lo, nose_tip, apex, fin_span, fin_h, fin_out, fin_in):
    """Собирает список elements для одной ракеты. Все координаты заданы
    явно вызывающей стороной (разные для мини- и мега-ракеты), чтобы форма
    была полностью предсказуемой и её было легко поправить руками.

    fin_in/fin_out — это РАССТОЯНИЕ ОТ ЦЕНТРА корпуса (не абсолютные
    координаты): fin_in обычно равен половине ширины корпуса (чтобы плавник
    начинался вровень с его "кожей"), а fin_out — немного больше (чтобы
    плавник торчал наружу)."""
    elements = []

    elements.append(box("сопло двигателя (снизу)", nozzle[0], nozzle[1], "#nozzle"))

    elements.append(box("основной цилиндрический корпус", body[0], body[1], "#body"))

    elements.append(box(
        "декоративное кольцо-полоса (слегка шире корпуса, даёт объём)",
        ring[0], ring[1], "#ring",
    ))

    elements.append(box("плечи — переход от корпуса к носовому конусу", shoulder[0], shoulder[1], "#body"))

    elements.append(box("нижний сегмент носового конуса (сужается)", nose_lo[0], nose_lo[1], "#nose"))

    elements.append(box("верхний сегмент носового конуса (ещё уже)", nose_tip[0], nose_tip[1], "#nose"))

    elements.append(box("остриё на самом верху носа", apex[0], apex[1], "#nose"))

    # центр ракеты по X/Z берём из корпуса
    body_cx = (body[0][0] + body[1][0]) / 2
    body_cz = (body[0][2] + body[1][2]) / 2
    half = fin_span / 2

    elements.append(box(
        "стабилизатор +X",
        [body_cx + fin_in, 0, body_cz - half], [body_cx + fin_out, fin_h, body_cz + half],
        "#fin",
    ))
    elements.append(box(
        "стабилизатор -X",
        [body_cx - fin_out, 0, body_cz - half], [body_cx - fin_in, fin_h, body_cz + half],
        "#fin",
    ))
    elements.append(box(
        "стабилизатор +Z",
        [body_cx - half, 0, body_cz + fin_in], [body_cx + half, fin_h, body_cz + fin_out],
        "#fin",
    ))
    elements.append(box(
        "стабилизатор -Z",
        [body_cx - half, 0, body_cz - fin_out], [body_cx + half, fin_h, body_cz - fin_in],
        "#fin",
    ))

    return elements


def write_model(path, comment, textures, elements):
    data = {
        "__comment": comment,
        "ambientocclusion": True,
        "textures": textures,
        "elements": elements,
    }
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")


# ==================== 1) ОБЫЧНАЯ МИНИ-РАКЕТА (block/tnt.json) ====================
mini_elements = build_rocket(
    "rocket",
    nozzle=([6, 0, 6], [10, 1.5, 10]),
    body=([4, 1.5, 4], [12, 11, 12]),
    ring=([3.3, 8, 3.3], [12.7, 9.2, 12.7]),
    shoulder=([4, 11, 4], [12, 13, 12]),
    nose_lo=([5, 13, 5], [11, 17, 11]),
    nose_tip=([6.5, 17, 6.5], [9.5, 20, 9.5]),
    apex=([7.5, 20, 7.5], [8.5, 22, 8.5]),
    fin_span=5.0,
    fin_h=6,
    fin_out=7,
    fin_in=4,
)

write_model(
    os.path.join(OUT_DIR, "tnt.json"),
    "Полноценная 3D-модель 'настоящей ракеты' TikTokBridge (мини-версия): "
    "сопло -> цилиндрический корпус с полосой -> плечи -> конический нос с "
    "остриём + 4 стабилизатора снизу. Эта же модель используется движком для "
    "падающей зажжённой TNTPrimed-сущности (ванильный рендерер летящей "
    "'бомбы' всегда рисует модель 'block/tnt') — спавнится при КАЖДОМ "
    "сообщении в чате, лайк-порогах и подарках (ActionQueue.spawnFallingTnt).",
    {
        "particle": "minecraft:block/rocket_body",
        "body": "minecraft:block/rocket_body",
        "nose": "minecraft:block/rocket_nose",
        "fin": "minecraft:block/rocket_fin",
        "nozzle": "minecraft:block/rocket_nozzle",
        "ring": "minecraft:block/rocket_ring",
    },
    mini_elements,
)


# ==================== 2) МЕГА-РАКЕТА (block/dragon_egg.json) ====================
mega_elements = build_rocket(
    "mega_rocket",
    nozzle=([5, 0, 5], [11, 2, 11]),
    body=([3, 2, 3], [13, 16, 13]),
    ring=([2.2, 11, 2.2], [13.8, 12.8, 13.8]),
    shoulder=([3, 16, 3], [13, 19, 13]),
    nose_lo=([4.5, 19, 4.5], [11.5, 25, 11.5]),
    nose_tip=([6, 25, 6], [10, 29, 10]),
    apex=([7, 29, 7], [9, 32, 9]),
    fin_span=7.0,
    fin_h=9,
    fin_out=9,
    fin_in=5,
)

write_model(
    os.path.join(OUT_DIR, "dragon_egg.json"),
    "Отдельная КРУПНАЯ 3D-модель 'мега-ракеты' TikTokBridge — заметно больше "
    "и ярче обычной мини-ракеты, золотисто-огненная расцветка. Выдаётся "
    "ОДИН РАЗ за 10 000 суммарных лайков за эфир (RuleEngine.onLike -> "
    "likes.megaMilestone в config.yml). Технически рисуется поверх блока "
    "'dragon_egg', потому что плагин временно превращает её в FallingBlock "
    "этого типа (ActionQueue.spawnMegaRocket) — сама модель блока дракона "
    "дракона никогда не используется по назначению, FallingBlock удаляется "
    "и заменяется взрывом в момент касания земли (onFallingBlockLand), "
    "поэтому переопределение этой модели ни на что в ванильной игре не "
    "влияет, кроме как на внешний вид мега-ракеты.",
    {
        "particle": "minecraft:block/mega_rocket_body",
        "body": "minecraft:block/mega_rocket_body",
        "nose": "minecraft:block/mega_rocket_nose",
        "fin": "minecraft:block/mega_rocket_fin",
        "nozzle": "minecraft:block/mega_rocket_nozzle",
        "ring": "minecraft:block/mega_rocket_ring",
    },
    mega_elements,
)

print("Saved rocket models to", OUT_DIR)
