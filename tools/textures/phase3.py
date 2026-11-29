"""Texturas de la fase 3 (ingredientes, comidas, pizza y pastel). Las importa generate.py.

Se construyen con primitivas reutilizables (tazón, botella, tortilla, pan...) y las paletas de generate.py.
"""
from __future__ import annotations

import math
import random

from generate import (Canvas, Mask, BLOCK, ITEM, LEAF, STEM, TOMATO_RED, CHILI_RED, CHILI_GREEN, CORN_YELLOW, HUSK,
                      STRAWBERRY_RED, LETTUCE, ONION_SKIN, RICE_WHITE, BEAN_SEED, edge, ellipse, mask_of, rotated, shade,
                      tones)

# ---- Paletas ----
WOOD = tones("#2e1f0e", "#56391b", "#7a5530", "#9c7445")
GLASS = tones("#6f8a9a", "#a9c4d1", "#d9eef5", "#ffffff")
CORK = tones("#5a3c1e", "#8a6438")
DOUGH = tones("#7d6a3c", "#c4a964", "#e2cc8e", "#f3e4b8", "#fff6dc")
MASA = tones("#7a6a2a", "#c2a84a", "#dcc66e", "#efe09a", "#fbf2c8")
TORTILLA_C = tones("#7a5a24", "#c99a4a", "#e2bd6c", "#f2d897", "#fbecc2")
TOAST = tones("#5a3410", "#9a5f22", "#c98a3c", "#e2b064")
CHEESE_C = tones("#8a6410", "#d9a521", "#f2c94a", "#ffe37e", "#fff3b8")
STEAK = tones("#2e140c", "#5c2a18", "#8a4426", "#b0663c", "#cf8c5e")
CHICKEN = tones("#6a4018", "#a8692c", "#d09a52", "#e9c287")
SALSA = tones("#4a0d08", "#8c1c12", "#c2341f", "#e05a3a", "#f78a66")
SOUP = tones("#5a140a", "#a42a18", "#d6482a", "#ef7350", "#ffa286")
POZOLE_C = tones("#5a1a10", "#9a3420", "#c4542e", "#df7c4c")
RICE_C = RICE_WHITE
BEANS_C = BEAN_SEED
NORI = tones("#0e1a10", "#1d3320", "#2d4a2c", "#3e6238")
SALMON = tones("#7a2e1e", "#d8604a", "#f08a6a", "#ffb398")
PINK = tones("#7a1f3a", "#d24a6c", "#f07d98", "#ffb3c4", "#ffe0e8")
JAM = tones("#3a0610", "#6e0e1e", "#a3182c", "#cf3346", "#ef6a78")
FROSTING = tones("#9c8c88", "#e8dcd6", "#f7f0ec", "#ffffff")
SPONGE = tones("#7a5420", "#c48c3c", "#e3b265", "#f2d08e")
CRUST = tones("#5a3410", "#a0662a", "#cf9548", "#e8b96e")
PEPPERONI = tones("#4a0c08", "#8e1e14", "#b8342a")
MUSHROOM = tones("#5a4636", "#a08a72", "#cdb89c")
WHITE = tones("#8a8478", "#cfc8b8", "#ece6d6", "#ffffff")
GREEN_ONION = tones("#24481a", "#3e7a2a", "#62a640")


# ---- Primitivas ----

def bowl(cv: Canvas, contents: list, mound: float = 2.6, top_y: float = 8.6) -> Mask:
    """Tazón de madera vanilla con un montículo de comida encima. Devuelve la forma del contenido."""
    def body(x: float, y: float) -> bool:
        if y < 9.0 or y > 15.0:
            return False
        return ((x - 8) / 7.2) ** 2 + ((y - 9.0) / 6.0) ** 2 <= 1.0
    m = mask_of(body)
    for (x, y) in m:
        if edge(m, (x, y)):
            cv.put(x, y, WOOD[0])
        elif y == 9:
            cv.put(x, y, WOOD[3])
        else:
            cv.put(x, y, WOOD[2] if x < 8 else WOOD[1])
    c = mask_of(lambda x, y: ((x - 8) / 6.0) ** 2 + ((y - top_y - 0.6) / mound) ** 2 <= 1 and y < 10.0)
    shade(cv, c, contents, 8, top_y, 6, mound)
    return c


def bottle(cv: Canvas, liquid: list, level: float = 6.5) -> None:
    """Botella de vidrio vanilla (como la de miel) con líquido hasta {level}."""
    body = mask_of(ellipse(8, 10.5, 4.6, 4.4))
    neck = {(x, y) for x in (7, 8) for y in range(3, 7)}
    for (x, y) in body | neck:
        cv.put(x, y, GLASS[1])
    for (x, y) in body:
        if (x, y + 0.0) and y + 0.5 >= level:
            cv.put(x, y, liquid[2] if x < 8 else liquid[1])
    for (x, y) in body | neck:
        if edge(body | neck, (x, y)):
            cv.put(x, y, GLASS[0])
    # Brillo y corcho.
    cv.put(6, 8, GLASS[3])
    cv.put(5, 9, GLASS[2])
    for x in (7, 8):
        cv.put(x, 2, CORK[1])
        cv.put(x, 1, CORK[0])
    for (x, y) in body:
        if not edge(body, (x, y)) and y + 0.5 >= level and (x + y) % 5 == 0:
            cv.put(x, y, liquid[3])


def disc(cv: Canvas, ramp: list, cx: float = 8, cy: float = 8.5, rx: float = 6.6, ry: float = 5.2) -> Mask:
    m = mask_of(ellipse(cx, cy, rx, ry))
    shade(cv, m, ramp, cx, cy, rx, ry)
    return m


def speckle(cv: Canvas, m: Mask, color, chance: float, seed: int, inner: bool = True) -> None:
    rng = random.Random(seed)
    for p in sorted(m):
        if (not inner or not edge(m, p)) and rng.random() < chance:
            cv.put(p[0], p[1], color)


def half_moon(cv: Canvas, ramp: list, filling: list | None = None) -> Mask:
    """Tortilla doblada (quesadilla) vista de lado: media luna con el borde recto abajo."""
    m = mask_of(lambda x, y: ((x - 8) / 7.0) ** 2 + ((y - 13) / 8.0) ** 2 <= 1 and y < 13.5)
    shade(cv, m, ramp, 8, 10, 7, 6)
    if filling:
        for x in range(3, 13):
            cv.put(x, 13, filling[2] if x % 3 else filling[1])
    return m


def taco(cv: Canvas, shell: list, fillings: list[list]) -> None:
    """Taco: tortilla en U vista de frente con relleno de colores arriba."""
    m = mask_of(lambda x, y: ((x - 8) / 7.0) ** 2 + ((y - 7) / 7.5) ** 2 <= 1 and y > 7.0)
    inner = mask_of(lambda x, y: ((x - 8) / 5.2) ** 2 + ((y - 7) / 5.8) ** 2 <= 1 and y > 7.0)
    rng = random.Random(len(fillings))
    # Relleno asomando por arriba.
    for x in range(2, 14):
        f = fillings[x % len(fillings)]
        top = 5 + rng.randint(0, 2)
        for y in range(top, 9):
            cv.put(x, y, f[2] if y == top else f[1])
    for (x, y) in m - inner:
        cv.put(x, y, shell[2] if x < 8 else shell[1])
    for p in m:
        if edge(m, p) and p not in inner:
            cv.put(p[0], p[1], shell[0])
    for x in range(3, 13):
        cv.put(x, 8, shell[3] if x in (3, 12) else cv.get(x, 8))


def stack(cv: Canvas, layers: list[tuple[list, int, float]]) -> None:
    """Capas apiladas (hamburguesa, sándwich): (paleta, alto, medio ancho), de arriba abajo."""
    y = 3
    for ramp, h, half in layers:
        m = mask_of(lambda x, yy, y=y, h=h, half=half: y <= yy < y + h and abs(x - 8) <= half - (0.8 if yy in (y + 0.5,) else 0))
        shade(cv, m, ramp, 8, y + h / 2, half, h / 2 + 1, highlight=False)
        y += h


# ---- Ingredientes ----

def item_corn_dough() -> Canvas:
    cv = Canvas()
    m = disc(cv, MASA, 8, 10, 6.2, 4.6)
    speckle(cv, m, MASA[1], 0.08, 1)
    return cv


def item_tortilla() -> Canvas:
    cv = Canvas()
    m = disc(cv, TORTILLA_C, 8, 8.5, 7.0, 6.0)
    speckle(cv, m, TOAST[2], 0.1, 2)
    speckle(cv, m, TOAST[1], 0.04, 3)
    return cv


def item_corn_husk() -> Canvas:
    cv = Canvas()
    m = mask_of(rotated(8, 8, 1, -1, 7.2, lambda t: 2.8 * (1 - abs(t) ** 1.6)))
    shade(cv, m, [HUSK[0], HUSK[1], HUSK[2], HUSK[3], tones("#e2efb0")[0]], 8, 8, 5, 5)
    for t in range(-5, 6):
        cv.put(8 + t, 8 - t, HUSK[1])
    return cv


def item_cheese() -> Canvas:
    """Cuña de queso con agujeros."""
    cv = Canvas()
    m = mask_of(lambda x, y: 5 <= y <= 13.5 and 2 <= x <= 14 and (y - 5) >= (14 - x) * 0.55 - 0.5)
    shade(cv, m, CHEESE_C, 8, 9, 6, 5)
    for x, y in ((9, 10), (11, 8), (12, 12), (6, 12)):
        if (x, y) in m and not edge(m, (x, y)):
            cv.put(x, y, CHEESE_C[1])
    return cv


def item_flour_dough() -> Canvas:
    cv = Canvas()
    m = disc(cv, DOUGH, 8, 10, 6.0, 4.6)
    speckle(cv, m, DOUGH[4], 0.06, 4)
    return cv


def item_red_salsa() -> Canvas:
    cv = Canvas()
    c = bowl(cv, SALSA)
    speckle(cv, c, GREEN_ONION[2], 0.15, 5)
    speckle(cv, c, ONION_SKIN[4], 0.08, 6)
    return cv


def item_cooked_rice() -> Canvas:
    cv = Canvas()
    c = bowl(cv, RICE_C, mound=3.4, top_y=8.2)
    speckle(cv, c, RICE_C[1], 0.2, 7)
    return cv


def item_cooked_beans() -> Canvas:
    cv = Canvas()
    c = bowl(cv, BEANS_C, mound=3.0)
    speckle(cv, c, BEANS_C[4], 0.12, 8)
    return cv


def item_chopped_steak() -> Canvas:
    cv = Canvas()
    for (x, y) in ((3, 4), (8, 3), (11, 7), (5, 9), (9, 11), (3, 12), (12, 12)):
        for dx in range(3):
            for dy in range(3):
                c = STEAK[3] if dx == 0 and dy == 0 else STEAK[2]
                if dx == 2 or dy == 2:
                    c = STEAK[1]
                if dx == 2 and dy == 2:
                    c = STEAK[0]
                cv.put(x + dx, y + dy, c)
    return cv


def item_raw_popcorn() -> Canvas:
    cv = Canvas()
    c = bowl(cv, CORN_YELLOW, mound=2.4)
    speckle(cv, c, CORN_YELLOW[1], 0.3, 9)
    return cv


def item_raw_quesadilla() -> Canvas:
    cv = Canvas()
    half_moon(cv, TORTILLA_C, CHEESE_C)
    return cv


def item_raw_tamale() -> Canvas:
    cv = Canvas()
    item_tamale_into(cv, raw=True)
    return cv


def item_raw_stuffed_chili() -> Canvas:
    cv = Canvas()
    stuffed_chili_into(cv, CHILI_GREEN)
    return cv


def item_raw_pizza() -> Canvas:
    cv = Canvas()
    pizza_into(cv, DOUGH, cooked=False)
    return cv


# ---- Comidas ----

def item_roasted_corn() -> Canvas:
    from generate import item_corn
    cv = item_corn()
    for (x, y) in [(x, y) for x in range(16) for y in range(16)]:
        c = cv.get(x, y)
        if c[3] and c in (CORN_YELLOW[3], CORN_YELLOW[4]) and (x * 3 + y) % 4 == 0:
            cv.put(x, y, TOAST[1])
        elif c[3] and c == CORN_YELLOW[2] and (x + y * 2) % 5 == 0:
            cv.put(x, y, TOAST[2])
    return cv


def item_popcorn() -> Canvas:
    cv = Canvas()
    c = bowl(cv, WHITE, mound=3.6, top_y=8.0)
    rng = random.Random(10)
    for p in sorted(c):
        if rng.random() < 0.18:
            cv.put(p[0], p[1], CORN_YELLOW[3])
    for x, y in ((4, 4), (8, 3), (11, 5), (6, 5)):
        cv.put(x, y, WHITE[3])
        cv.put(x + 1, y, WHITE[2])
        cv.put(x, y + 1, WHITE[1])
    return cv


def item_roasted_tomato() -> Canvas:
    from generate import item_tomato
    cv = item_tomato()
    rng = random.Random(11)
    for x in range(16):
        for y in range(5, 16):
            c = cv.get(x, y)
            if c[3] and c in TOMATO_RED[1:4] and rng.random() < 0.22:
                cv.put(x, y, TOAST[1] if rng.random() < 0.5 else TOMATO_RED[0])
    return cv


def item_taco_asada() -> Canvas:
    cv = Canvas()
    taco(cv, TORTILLA_C, [STEAK, GREEN_ONION, SALSA, STEAK])
    return cv


def item_chicken_taco() -> Canvas:
    cv = Canvas()
    taco(cv, TORTILLA_C, [CHICKEN, LETTUCE, TOMATO_RED, CHICKEN])
    return cv


def item_quesadilla() -> Canvas:
    cv = Canvas()
    m = half_moon(cv, TORTILLA_C, CHEESE_C)
    speckle(cv, m, TOAST[1], 0.16, 12)
    return cv


def item_tamale_into(cv: Canvas, raw: bool) -> None:
    """Tamal envuelto en hoja de maíz, en diagonal, con la masa asomando."""
    m = mask_of(rotated(8, 8, 1, -1, 6.8, lambda t: 2.9 * (1 - abs(t) ** 3)))
    shade(cv, m, HUSK if raw else [HUSK[0], TOAST[2], TOAST[3], HUSK[3], tones("#efe4b0")[0]], 8, 8, 5, 5)
    inner = mask_of(rotated(8.4, 7.6, 1, -1, 3.0, lambda t: 1.4))
    for (x, y) in inner:
        cv.put(x, y, MASA[3] if (x + y) % 3 else MASA[2])
    # Amarres.
    for (x, y) in ((3, 12), (12, 3)):
        cv.put(x, y, HUSK[0])


def item_tamale() -> Canvas:
    cv = Canvas()
    item_tamale_into(cv, raw=False)
    return cv


def item_pozole() -> Canvas:
    cv = Canvas()
    c = bowl(cv, POZOLE_C, mound=2.0, top_y=9.0)
    speckle(cv, c, WHITE[2], 0.25, 13)
    speckle(cv, c, LETTUCE[3], 0.1, 14)
    return cv


def stuffed_chili_into(cv: Canvas, ramp: list) -> None:
    from generate import item_chili
    base = item_chili()
    for x in range(16):
        for y in range(16):
            c = base.get(x, y)
            if c[3]:
                if c in CHILI_RED:
                    c = ramp[min(len(ramp) - 1, CHILI_RED.index(c))]
                cv.put(x, y, c)
    # Queso asomando por la raja.
    for (x, y) in ((9, 6), (8, 7), (7, 8), (6, 9), (5, 10)):
        cv.put(x, y, CHEESE_C[3])


def item_stuffed_chili() -> Canvas:
    cv = Canvas()
    stuffed_chili_into(cv, [CHILI_RED[0], TOAST[1], CHILI_RED[2], CHILI_RED[3], CHILI_RED[4]])
    return cv


def item_rice_and_beans() -> Canvas:
    cv = Canvas()
    c = bowl(cv, RICE_C, mound=3.2, top_y=8.3)
    for p in c:
        if p[0] >= 8 and not edge(c, p):
            cv.put(p[0], p[1], BEANS_C[2] if (p[0] + p[1]) % 2 else BEANS_C[3])
    return cv


def item_strawberry_water() -> Canvas:
    cv = Canvas()
    bottle(cv, PINK, level=8.0)
    return cv


def item_salad() -> Canvas:
    cv = Canvas()
    c = bowl(cv, LETTUCE, mound=3.4, top_y=8.0)
    speckle(cv, c, TOMATO_RED[2], 0.12, 15)
    speckle(cv, c, ONION_SKIN[3], 0.08, 16)
    return cv


def item_tomato_soup() -> Canvas:
    cv = Canvas()
    c = bowl(cv, SOUP, mound=1.4, top_y=9.2)
    speckle(cv, c, SOUP[4], 0.1, 17)
    return cv


def item_burger() -> Canvas:
    cv = Canvas()
    stack(cv, [(SPONGE, 4, 6.6), (LETTUCE, 1, 7.2), (TOMATO_RED, 1, 6.6), (CHEESE_C, 1, 7.0), (STEAK, 3, 6.8), (SPONGE, 3, 6.4)])
    for x, y in ((5, 4), (9, 3), (11, 5), (7, 5)):
        cv.put(x, y, tones("#f5ecc8")[0])
    return cv


def item_chicken_sandwich() -> Canvas:
    cv = Canvas()
    stack(cv, [(TOAST, 3, 7.0), (LETTUCE, 1, 7.4), (CHICKEN, 3, 7.0), (TOAST, 3, 7.0)])
    return cv


def item_onigiri() -> Canvas:
    cv = Canvas()
    m = mask_of(lambda x, y: 2.5 <= y <= 14 and abs(x - 8) <= (y - 2.5) * 0.62 + 0.6)
    shade(cv, m, RICE_C, 8, 7, 6, 6)
    for (x, y) in m:
        if y >= 10.5 and 5 <= x <= 10:
            cv.put(x, y, NORI[2] if x < 8 else NORI[1])
    return cv


def item_sushi() -> Canvas:
    cv = Canvas()
    m = disc(cv, NORI, 8, 8.5, 6.0, 5.6)
    rice = mask_of(ellipse(8, 8.3, 4.6, 4.2))
    for p in rice:
        cv.put(p[0], p[1], RICE_C[2] if (p[0] * 7 + p[1]) % 4 else RICE_C[1])
    fish = mask_of(ellipse(8, 8.3, 2.2, 2.0))
    shade(cv, fish, [SALMON[0], SALMON[1], SALMON[2], SALMON[3]], 8, 8.3, 2.2, 2, highlight=False)
    _ = m
    return cv


def item_chicken_rice() -> Canvas:
    cv = Canvas()
    c = bowl(cv, tones("#7a5a1c", "#c99a3c", "#e6c06a", "#f5dc9a", "#fff2c8"), mound=3.0)
    speckle(cv, c, CHICKEN[1], 0.18, 18)
    speckle(cv, c, GREEN_ONION[2], 0.08, 19)
    return cv


def item_strawberry_jam() -> Canvas:
    cv = Canvas()
    bottle(cv, JAM, level=6.0)
    return cv


def item_jam_bread() -> Canvas:
    """Rebanada de pan (como el ícono del pan vanilla) con mermelada encima."""
    cv = Canvas()
    m = mask_of(lambda x, y: 3 <= y <= 14 and 2 <= x <= 13 and not (y < 6 and (x < 3 or x > 12)))
    top = mask_of(lambda x, y: ((x - 8) / 6.6) ** 2 + ((y - 6) / 3.6) ** 2 <= 1)
    full = m | top
    shade(cv, full, CRUST, 8, 8, 6, 6, highlight=False)
    inner = {p for p in full if not edge(full, p) and all(q in full for q in ((p[0] + 1, p[1]), (p[0] - 1, p[1]), (p[0], p[1] + 1), (p[0], p[1] - 1)))}
    for p in inner:
        cv.put(p[0], p[1], SPONGE[3])
    jam = {p for p in inner if 5 <= p[1] <= 11}
    shade(cv, jam, JAM, 8, 7, 5, 4)
    return cv


def pizza_into(cv: Canvas, base: list, cooked: bool) -> None:
    m = disc(cv, CRUST if cooked else base, 8, 8, 7.0, 7.0)
    inner = mask_of(ellipse(8, 8, 5.4, 5.4))
    for p in inner:
        cv.put(p[0], p[1], SALSA[2] if (p[0] + p[1]) % 3 else SALSA[3])
    cheese = [p for p in sorted(inner) if (p[0] * 5 + p[1] * 3) % 7 < 4]
    for p in cheese:
        cv.put(p[0], p[1], CHEESE_C[3] if cooked else CHEESE_C[4])
    for (x, y) in ((5, 6), (10, 5), (7, 10), (11, 10)):
        cv.put(x, y, MUSHROOM[2])
        cv.put(x + 1, y, MUSHROOM[1])
    if cooked:
        speckle(cv, inner, CHEESE_C[1], 0.06, 20)
    _ = m


def item_pizza() -> Canvas:
    cv = Canvas()
    pizza_into(cv, CRUST, cooked=True)
    return cv


def item_strawberry_cake() -> Canvas:
    """Como el ícono del pastel vanilla: pastel de lado con fresas arriba."""
    cv = Canvas()
    body = mask_of(lambda x, y: 6 <= y <= 14 and 1 <= x <= 14)
    shade(cv, body, PINK, 7.5, 9, 7, 5, highlight=False)
    for x in range(1, 15):
        for y in range(9, 15):
            cv.put(x, y, SPONGE[2] if y not in (11,) else PINK[2])
        cv.put(x, 15 - 1, SPONGE[1])
    top = mask_of(lambda x, y: 4 <= y <= 8 and 1 <= x <= 14)
    for (x, y) in top:
        cv.put(x, y, FROSTING[2] if y < 7 else FROSTING[1])
    for x in range(1, 15):
        if x % 3 == 1:
            cv.put(x, 8, FROSTING[2])
            cv.put(x, 9, FROSTING[1])
    for x in (3, 7, 11):
        cv.put(x, 3, STRAWBERRY_RED[2])
        cv.put(x + 1, 3, STRAWBERRY_RED[1])
        cv.put(x, 4, STRAWBERRY_RED[2])
        cv.put(x + 1, 4, STRAWBERRY_RED[0])
        cv.put(x, 2, LEAF[3])
    for (x, y) in body | top:
        if x in (1, 14) or y == 14:
            cv.put(x, y, WOOD[0] if y == 14 else cv.get(x, y))
    return cv


# ---- Bloques ----

def pizza_block() -> dict[str, Canvas]:
    top = Canvas()
    for x in range(16):
        for y in range(16):
            top.put(x, y, CRUST[2])
    inner = mask_of(ellipse(8, 8, 6.6, 6.6))
    for p in inner:
        top.put(p[0], p[1], SALSA[2] if (p[0] + p[1]) % 3 else SALSA[3])
    for p in sorted(inner):
        if (p[0] * 5 + p[1] * 3) % 7 < 4:
            top.put(p[0], p[1], CHEESE_C[3])
    for (x, y) in ((4, 5), (10, 4), (6, 10), (11, 10), (8, 7)):
        top.put(x, y, MUSHROOM[2])
        top.put(x + 1, y, MUSHROOM[1])
    for x in range(16):
        for y in (0, 15):
            top.put(x, y, CRUST[1])
            top.put(y, x, CRUST[1])
    side = Canvas()
    inner_c = Canvas()
    bottom = Canvas()
    for x in range(16):
        for y in range(16):
            side.put(x, y, CRUST[2] if y >= 13 else CRUST[1])
            bottom.put(x, y, CRUST[1] if (x + y) % 4 else CRUST[0])
            if y == 13:
                inner_c.put(x, y, CHEESE_C[3] if x % 3 else SALSA[2])
            elif y == 14:
                inner_c.put(x, y, SALSA[2])
            else:
                inner_c.put(x, y, DOUGH[3] if y == 15 else CRUST[2])
        side.put(x, 13, CRUST[3])
    return {"top": top, "side": side, "bottom": bottom, "inner": inner_c}


def strawberry_cake_block() -> dict[str, Canvas]:
    """Mismo layout que las texturas del pastel vanilla (cara de 14x14 arriba; lados de 8 de alto en las filas 8–15)."""
    top = Canvas()
    for x in range(16):
        for y in range(16):
            top.put(x, y, FROSTING[2] if (x * 7 + y * 3) % 11 else FROSTING[1])
    for (x, y) in ((3, 3), (8, 2), (12, 4), (5, 8), (10, 8), (3, 12), (8, 12), (12, 12)):
        top.put(x, y, STRAWBERRY_RED[3])
        top.put(x + 1, y, STRAWBERRY_RED[2])
        top.put(x, y + 1, STRAWBERRY_RED[2])
        top.put(x + 1, y + 1, STRAWBERRY_RED[1])
    for i in range(16):
        top.put(i, 0, FROSTING[0])
        top.put(i, 15, FROSTING[0])
        top.put(0, i, FROSTING[0])
        top.put(15, i, FROSTING[0])
    side = Canvas()
    inner = Canvas()
    for x in range(16):
        for y in range(16):
            if y < 8:
                continue
            if y <= 9:
                side.put(x, y, FROSTING[2] if y == 8 or x % 3 else FROSTING[1])
            elif y == 12:
                side.put(x, y, PINK[2])
            else:
                side.put(x, y, SPONGE[2] if (x + y) % 5 else SPONGE[1])
            if y == 8:
                inner.put(x, y, FROSTING[2])
            elif y in (11, 12):
                inner.put(x, y, JAM[3] if x % 4 else STRAWBERRY_RED[2])
            else:
                inner.put(x, y, SPONGE[3] if (x * 3 + y) % 7 else SPONGE[2])
    bottom = Canvas()
    for x in range(16):
        for y in range(16):
            bottom.put(x, y, SPONGE[1] if (x + y) % 3 else SPONGE[0])
    return {"top": top, "side": side, "bottom": bottom, "inner": inner}


ITEMS = {
    "corn_dough": item_corn_dough,
    "tortilla": item_tortilla,
    "corn_husk": item_corn_husk,
    "cheese": item_cheese,
    "flour_dough": item_flour_dough,
    "red_salsa": item_red_salsa,
    "cooked_rice": item_cooked_rice,
    "cooked_beans": item_cooked_beans,
    "chopped_steak": item_chopped_steak,
    "raw_popcorn": item_raw_popcorn,
    "raw_quesadilla": item_raw_quesadilla,
    "raw_tamale": item_raw_tamale,
    "raw_stuffed_chili": item_raw_stuffed_chili,
    "raw_pizza": item_raw_pizza,
    "roasted_corn": item_roasted_corn,
    "popcorn": item_popcorn,
    "roasted_tomato": item_roasted_tomato,
    "taco_asada": item_taco_asada,
    "chicken_taco": item_chicken_taco,
    "quesadilla": item_quesadilla,
    "tamale": item_tamale,
    "pozole": item_pozole,
    "stuffed_chili": item_stuffed_chili,
    "rice_and_beans": item_rice_and_beans,
    "strawberry_water": item_strawberry_water,
    "salad": item_salad,
    "tomato_soup": item_tomato_soup,
    "burger": item_burger,
    "chicken_sandwich": item_chicken_sandwich,
    "onigiri": item_onigiri,
    "sushi": item_sushi,
    "chicken_rice": item_chicken_rice,
    "strawberry_jam": item_strawberry_jam,
    "jam_bread": item_jam_bread,
    "pizza": item_pizza,
    "strawberry_cake": item_strawberry_cake,
}


def generate_all() -> None:
    for name, fn in ITEMS.items():
        fn().save(ITEM / f"{name}.png")
    for name, faces in (("pizza", pizza_block()), ("strawberry_cake", strawberry_cake_block())):
        for face, cv in faces.items():
            cv.save(BLOCK / f"{name}_{face}.png")
    _ = (math, STEM, CHILI_RED)
