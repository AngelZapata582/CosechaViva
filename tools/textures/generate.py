"""Genera las texturas de Cosecha Viva: pixel art 16x16 estilo vanilla (contorno oscuro, 3-4 tonos por color, sin
antialiasing).

Ejecutar desde la raíz del repo (en este PC, con el Python que ya tiene uv):
  uv run --no-project --python ~/AppData/Roaming/uv/python/cpython-3.14.8-windows-x86_64-none/python.exe \
      --with pillow python tools/textures/generate.py

Es determinista (semillas fijas por textura): volver a ejecutarlo pisa las PNG con el mismo resultado. Si Angel
reemplaza una PNG a mano y no quiere que se pise, que la añada a KEEP.

Cultivos: una textura por etapa, block/<cultivo>_stage<n>.png (modelo `crop`; el arbusto de fresas usa `cross`).
Ítems: item/<ítem>.png. Además assets/cosechaviva/icon.png (128x128) para la lista de mods.
"""
from __future__ import annotations

import math
import random
from pathlib import Path
from typing import Callable

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/cosechaviva"
BLOCK = ASSETS / "textures/block"
ITEM = ASSETS / "textures/item"

# PNG retocadas a mano que el script no debe pisar (ruta relativa a ASSETS/textures, p. ej. "item/tomato.png").
KEEP: set[str] = set()

Color = tuple[int, int, int, int]
CLEAR: Color = (0, 0, 0, 0)


def hexc(s: str) -> Color:
    s = s.lstrip("#")
    return (int(s[0:2], 16), int(s[2:4], 16), int(s[4:6], 16), 255)


def tones(*hexes: str) -> list[Color]:
    """Rampa de un color, de oscuro (contorno) a claro (brillo)."""
    return [hexc(h) for h in hexes]


# ---- Paletas (contorno, oscuro, medio, claro, brillo) ----
LEAF = tones("#1d3f10", "#2d6118", "#46892a", "#68ad3c", "#8fcf57")
STEM = tones("#22420f", "#355e1a", "#4f7d27", "#6a9a35")
ONION_LEAF = tones("#1c3d22", "#2c5d33", "#447f47", "#64a35f", "#8cc47c")
LETTUCE = tones("#2a5418", "#447f27", "#69a83b", "#94cf5e", "#c2ea8e")
TOMATO_RED = tones("#4f0d0d", "#8c1a17", "#c42c22", "#e8503c", "#ff8a6e")
UNRIPE = tones("#2c4f14", "#4f7f22", "#76a834", "#a2cc55")
FLOWER_YELLOW = tones("#9a7a12", "#e0bb2a", "#f7e061")
FLOWER_WHITE = tones("#a8a39a", "#e6e2d8", "#ffffff")
STRAWBERRY_RED = tones("#4c0a14", "#8a1626", "#c8263a", "#ec4d5c", "#ff8d93")
SEED_YELLOW = hexc("#f2d36b")
ONION_SKIN = tones("#3f1730", "#6e2f52", "#9c5079", "#c57fa3", "#e5b6cd")
ROOT_BEIGE = tones("#7a6646", "#c2aa7c")
TOMATO_SEED = tones("#6b5a2e", "#ad9150", "#dcc386", "#f4e6b6")
LETTUCE_SEED = tones("#2a221b", "#4b3f34", "#776755", "#a49079")


class Canvas:
    def __init__(self, size: int = 16):
        self.size = size
        self.img = Image.new("RGBA", (size, size), CLEAR)

    def inside(self, x: int, y: int) -> bool:
        return 0 <= x < self.size and 0 <= y < self.size

    def put(self, x: int, y: int, c: Color) -> None:
        if self.inside(x, y):
            self.img.putpixel((x, y), c)

    def get(self, x: int, y: int) -> Color:
        return self.img.getpixel((x, y)) if self.inside(x, y) else CLEAR

    def put_if_empty(self, x: int, y: int, c: Color) -> None:
        if self.inside(x, y) and self.get(x, y)[3] == 0:
            self.put(x, y, c)

    def save(self, path: Path) -> None:
        rel = path.relative_to(ASSETS / "textures").as_posix() if (ASSETS / "textures") in path.parents else path.name
        if rel in KEEP and path.exists():
            return
        path.parent.mkdir(parents=True, exist_ok=True)
        self.img.save(path)


Mask = set[tuple[int, int]]


def mask_of(fn: Callable[[float, float], bool], size: int = 16) -> Mask:
    """Píxeles cuyo centro cumple fn(x, y)."""
    return {(x, y) for x in range(size) for y in range(size) if fn(x + 0.5, y + 0.5)}


def ellipse(cx: float, cy: float, rx: float, ry: float) -> Callable[[float, float], bool]:
    return lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0


def edge(mask: Mask, p: tuple[int, int]) -> bool:
    x, y = p
    return any((x + dx, y + dy) not in mask for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))


def shade(cv: Canvas, mask: Mask, ramp: list[Color], cx: float, cy: float, rx: float, ry: float,
          highlight: bool = True) -> None:
    """Rellena una forma redondeada: contorno con el tono más oscuro y luz desde arriba a la izquierda."""
    lx, ly = -0.6, -0.8
    for p in mask:
        x, y = p
        if edge(mask, p):
            cv.put(x, y, ramp[0])
            continue
        nx, ny = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
        d = -(nx * lx + ny * ly)
        if d > 0.45:
            c = ramp[3]
        elif d > -0.15:
            c = ramp[2]
        else:
            c = ramp[1]
        cv.put(x, y, c)
    if highlight and len(ramp) > 4:
        # Un brillo de 1-2 píxeles en la zona más iluminada que no sea borde.
        best = sorted((p for p in mask if not edge(mask, p)),
                      key=lambda p: (p[0] + 0.5 - cx) / rx * lx + (p[1] + 0.5 - cy) / ry * ly, reverse=True)
        for p in best[:2]:
            cv.put(p[0], p[1], ramp[4])


# ---------------------------------------------------------------- cultivos

def stalk(cv: Canvas, rng: random.Random, x0: int, height: int, stem: list[Color], leaf: list[Color],
          leaf_every: int = 2, sway: float = 0.25, leaf_len: int = 2) -> list[tuple[int, int]]:
    """Un tallo desde abajo (y=15) con hojas alternas. Devuelve sus puntos de abajo arriba."""
    x = x0
    pts = []
    for i in range(height):
        y = 15 - i
        if i > 1 and rng.random() < sway:
            x = max(1, min(14, x + rng.choice((-1, 1))))
        cv.put(x, y, stem[1] if i < height - 1 else stem[2])
        pts.append((x, y))
        if i >= 1 and i % leaf_every == 0 and i < height - 1:
            side = 1 if (i // leaf_every + x0) % 2 else -1
            for k in range(1, leaf_len + 1):
                lx, ly = x + side * k, y - (k - 1)
                cv.put_if_empty(lx, ly, leaf[2] if k < leaf_len else leaf[3])
            cv.put_if_empty(x + side, y + 1, leaf[1])
    return pts


def fruit(cv: Canvas, x: int, y: int, ramp: list[Color], big: bool = True) -> None:
    """Un fruto colgando de (x, y): 2x2 (o 2x3) con brillo arriba a la izquierda."""
    cv.put(x, y, ramp[2])
    cv.put(x + 1, y, ramp[1])
    cv.put(x, y + 1, ramp[1])
    cv.put(x + 1, y + 1, ramp[0])
    if big:
        cv.put(x, y, ramp[3])
        cv.put(x + 1, y, ramp[2])


def tomato_stage(stage: int) -> Canvas:
    cv = Canvas()
    rng = random.Random(1000 + stage)
    heights = [3, 5, 7, 9, 11, 13, 14, 15]
    h = heights[stage]
    columns = [3, 8, 12]
    stalks = []
    for i, x in enumerate(columns):
        hh = max(2, h - (i % 2) * 2)
        stalks.append(stalk(cv, rng, x, hh, STEM, LEAF, leaf_every=2, leaf_len=2 if stage < 3 else 3))
    if stage == 5:
        for pts in stalks:
            for (x, y) in pts[4::4]:
                cv.put(x + 1, y, FLOWER_YELLOW[2])
                cv.put(x + 1, y + 1, FLOWER_YELLOW[1])
    elif stage >= 6:
        ramp = UNRIPE if stage == 6 else TOMATO_RED
        for pts in stalks:
            for j, (x, y) in enumerate(pts[3::3]):
                side = 1 if j % 2 == 0 else -2
                fruit(cv, x + side, y, ramp, big=stage == 7)
    return cv


def onion_stage(stage: int) -> Canvas:
    cv = Canvas()
    rng = random.Random(2000 + stage)
    heights = [3, 6, 9, 12]
    for i, x in enumerate((2, 6, 10, 13)):
        h = max(2, heights[stage] - (i % 2) * 2 - rng.randint(0, 1))
        # Hojas tubulares: rectas, con la punta clara y algo inclinadas.
        lean = rng.choice((-1, 0, 1))
        for k in range(h):
            xx = x + (lean if k > h * 2 // 3 else 0)
            cv.put(xx, 15 - k, ONION_LEAF[2] if k % 3 else ONION_LEAF[1])
        cv.put(x + (lean if h > 3 else 0), 15 - h, ONION_LEAF[4])
        if stage >= 2:
            # Bulbo asomando en la base.
            w = 1 if stage == 2 else 2
            for dx in range(-w + 1, w + 1):
                cv.put(x + dx, 15, ONION_SKIN[2] if dx <= 0 else ONION_SKIN[1])
            if stage == 3:
                cv.put(x, 14, ONION_SKIN[3])
                cv.put(x + 1, 14, ONION_SKIN[2])
                cv.put(x - 1, 15, ONION_SKIN[0])
                cv.put(x + 2, 15, ONION_SKIN[0])
    return cv


def lettuce_stage(stage: int) -> Canvas:
    cv = Canvas()
    if stage == 0:
        rng = random.Random(3000)
        for x in (4, 11):
            cv.put(x, 15, LETTUCE[2])
            cv.put(x - 1, 14, LETTUCE[3])
            cv.put(x + 1, 14, LETTUCE[2])
            if rng.random() < 0.5:
                cv.put(x, 13, LETTUCE[3])
        return cv
    sizes = {1: (3.0, 2.6), 2: (4.6, 4.2), 3: (6.6, 6.0)}
    rx, ry = sizes[stage]
    cx, cy = 8.0, 16.0 - ry
    m = mask_of(ellipse(cx, cy, rx, ry + 0.4))
    m = {p for p in m if p[1] <= 15}
    shade(cv, m, LETTUCE, cx, cy, rx, ry)
    # Capas de hojas: arcos más oscuros y bordes rizados.
    for r in (rx * 0.55, rx * 0.85):
        for p in m:
            x, y = p
            if edge(m, p):
                continue
            dist = math.hypot((x + 0.5 - cx) / 1.0, (y + 0.5 - 15.5) * rx / max(ry, 0.1) / 1.0)
            if abs(dist - r * 1.4) < 0.5 and y > cy - 1:
                cv.put(x, y, LETTUCE[1])
    for (x, y) in sorted(m):
        if edge(m, (x, y)) and y < 15 and (x + y) % 3 == 0:
            cv.put_if_empty(x, y - 1, LETTUCE[3])
    # Hojitas sueltas a los lados en la base.
    for x in (int(cx - rx) - 1, int(cx + rx) + 1):
        cv.put_if_empty(x, 15, LETTUCE[2])
    return cv


def bush(cv: Canvas, rng: random.Random, height: int, width: float) -> Mask:
    """Mata redondeada de hojas; devuelve la forma."""
    m: Mask = set()
    blobs = max(2, int(width))
    for _ in range(blobs + 2):
        bx = 8 + rng.uniform(-width / 2, width / 2)
        by = 16 - rng.uniform(height * 0.35, height * 0.8)
        r = rng.uniform(2.2, 3.4) * (height / 12 + 0.4)
        m |= mask_of(ellipse(bx, by, r, r * 0.9))
    m = {p for p in m if p[1] <= 15 and p[1] >= 16 - height}
    shade(cv, m, LEAF, 8, 16 - height / 2, width / 2 + 2, height / 2 + 1)
    # Textura de hojas: motas oscuras y claras.
    for p in m:
        if not edge(m, p):
            r = rng.random()
            if r < 0.12:
                cv.put(p[0], p[1], LEAF[1])
            elif r < 0.18:
                cv.put(p[0], p[1], LEAF[3])
    return m


def strawberry_stage(stage: int) -> Canvas:
    cv = Canvas()
    rng = random.Random(4000 + stage)
    if stage == 0:
        # Brote: dos hojitas trilobuladas.
        for x, y in ((6, 15), (6, 14), (9, 15), (9, 13)):
            cv.put(x, y, STEM[1])
        for x, y in ((5, 13), (6, 12), (7, 13), (8, 12), (9, 11), (10, 12)):
            cv.put(x, y, LEAF[3])
        for x, y in ((5, 12), (10, 11)):
            cv.put(x, y, LEAF[2])
        return cv
    height = {1: 8, 2: 11, 3: 12}[stage]
    m = bush(cv, rng, height, {1: 6, 2: 9, 3: 10}[stage])
    inner = [p for p in sorted(m) if not edge(m, p)]
    if stage == 2:
        for p in rng.sample(inner, min(4, len(inner))):
            cv.put(p[0], p[1], FLOWER_WHITE[2])
            cv.put(p[0] + 1, p[1], FLOWER_WHITE[1])
            cv.put(p[0], p[1] + 1, FLOWER_YELLOW[1])
    elif stage == 3:
        spots = [p for p in inner if p[1] >= 16 - height + 3 and 2 <= p[0] <= 12]
        rng.shuffle(spots)
        placed: list[tuple[int, int]] = []
        for p in spots:
            if len(placed) >= 5:
                break
            if all(abs(p[0] - q[0]) > 2 or abs(p[1] - q[1]) > 2 for q in placed):
                placed.append(p)
        for (x, y) in placed:
            # Fresa colgante: 2 de ancho, 3 de alto, punta abajo.
            cv.put(x, y, STRAWBERRY_RED[3])
            cv.put(x + 1, y, STRAWBERRY_RED[2])
            cv.put(x, y + 1, STRAWBERRY_RED[2])
            cv.put(x + 1, y + 1, STRAWBERRY_RED[1])
            cv.put(x, y + 2, STRAWBERRY_RED[0])
            cv.put(x, y - 1, LEAF[4])
    return cv


# ---------------------------------------------------------------- ítems

def item_tomato() -> Canvas:
    cv = Canvas()
    cx, cy, rx, ry = 8.0, 9.5, 6.2, 5.4
    shade(cv, mask_of(ellipse(cx, cy, rx, ry)), TOMATO_RED, cx, cy, rx, ry)
    # Cáliz verde en estrella y rabito.
    for x, y in ((8, 2), (8, 3)):
        cv.put(x, y, STEM[2])
    for x, y, c in ((6, 4, LEAF[2]), (7, 4, LEAF[3]), (9, 4, LEAF[2]), (10, 4, LEAF[1]), (5, 5, LEAF[1]),
                    (8, 4, LEAF[3]), (8, 5, LEAF[2]), (11, 5, LEAF[0]), (7, 5, LEAF[1]), (9, 5, LEAF[1])):
        cv.put(x, y, c)
    return cv


def item_strawberry() -> Canvas:
    cv = Canvas()

    def shape(x: float, y: float) -> bool:
        if y < 4.5 or y > 15.0:
            return False
        if y < 7.5:
            # Hombros redondeados.
            return ((x - 8) / 5.6) ** 2 + ((y - 7.5) / 3.0) ** 2 <= 1.0
        half = 5.6 * (1 - (y - 7.5) / 8.0) ** 0.8
        return abs(x - 8) <= half

    m = mask_of(shape)
    shade(cv, m, STRAWBERRY_RED, 7.0, 8.0, 5.6, 6.0)
    for (x, y) in m:
        if not edge(m, (x, y)) and (x * 2 + y * 3) % 5 == 0 and y > 5:
            cv.put(x, y, SEED_YELLOW)
    # Hojas arriba.
    for x, y, c in ((8, 1, STEM[2]), (8, 2, STEM[1]), (5, 4, LEAF[1]), (6, 3, LEAF[3]), (7, 4, LEAF[2]),
                    (8, 3, LEAF[3]), (9, 4, LEAF[2]), (10, 3, LEAF[2]), (11, 4, LEAF[0]), (4, 5, LEAF[0]),
                    (12, 5, LEAF[0]), (7, 3, LEAF[4])):
        cv.put(x, y, c)
    return cv


def item_onion() -> Canvas:
    cv = Canvas()
    cx, cy, rx, ry = 8.0, 10.0, 5.6, 4.9

    def shape(x: float, y: float) -> bool:
        if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0:
            return True
        # Cuello en punta.
        return 2.5 <= y <= 6.5 and abs(x - 8) <= (y - 2.5) * 0.7 + 0.5

    m = mask_of(shape)
    shade(cv, m, ONION_SKIN, cx, cy - 1, rx, ry + 1)
    # Vetas verticales.
    for (x, y) in m:
        if not edge(m, (x, y)) and x in (6, 10) and 6 <= y <= 13:
            cv.put(x, y, ONION_SKIN[1])
    # Punta seca y raíces.
    cv.put(8, 1, ROOT_BEIGE[0])
    cv.put(8, 2, ROOT_BEIGE[1])
    for x, y in ((6, 15), (8, 15), (10, 15), (7, 15), (9, 15)):
        cv.put(x, y, ROOT_BEIGE[1] if x % 2 == 0 else ROOT_BEIGE[0])
    return cv


def item_lettuce() -> Canvas:
    cv = Canvas()
    cx, cy, rx, ry = 8.0, 9.0, 6.6, 6.0
    m = mask_of(ellipse(cx, cy, rx, ry))
    shade(cv, m, LETTUCE, cx, cy, rx, ry)
    # Hojas por capas (arcos desde abajo) y nervio central.
    for (x, y) in m:
        if edge(m, (x, y)):
            continue
        d = math.hypot(x + 0.5 - cx, (y + 0.5 - 16.5) * 0.9)
        if any(abs(d - r) < 0.45 for r in (6.5, 9.5)):
            cv.put(x, y, LETTUCE[1])
    for y in range(8, 15):
        if (8, y) in m and not edge(m, (8, y)):
            cv.put(8, y, LETTUCE[4] if y > 9 else LETTUCE[3])
    # Borde rizado arriba.
    for x in range(3, 14, 2):
        top = min((y for (xx, y) in m if xx == x), default=None)
        if top is not None:
            cv.put_if_empty(x, top - 1, LETTUCE[0])
    return cv


def seeds(positions: list[tuple[int, int]], ramp: list[Color], rx: float, ry: float, seed: int) -> Canvas:
    cv = Canvas()
    rng = random.Random(seed)
    for (x, y) in positions:
        cx, cy = x + rng.uniform(-0.2, 0.2), y + rng.uniform(-0.2, 0.2)
        m = mask_of(ellipse(cx, cy, rx, ry))
        for p in m:
            if edge(m, p):
                cv.put(p[0], p[1], ramp[0])
            elif p[0] + 0.5 < cx and p[1] + 0.5 < cy:
                cv.put(p[0], p[1], ramp[3])
            else:
                cv.put(p[0], p[1], ramp[2] if p[1] + 0.5 < cy + 0.3 else ramp[1])
    return cv


def item_tomato_seeds() -> Canvas:
    return seeds([(5, 4), (10.5, 3.5), (12, 9), (5.5, 10), (9, 12.5), (8.5, 7.5)], TOMATO_SEED, 1.8, 1.4, 50)


def item_lettuce_seeds() -> Canvas:
    return seeds([(5, 4.5), (10, 3.5), (12.5, 9), (4.5, 11), (9, 12), (8, 7.5)], LETTUCE_SEED, 1.1, 2.0, 51)


# ---------------------------------------------------------------- principal

def main() -> None:
    for s in range(8):
        tomato_stage(s).save(BLOCK / f"tomato_crop_stage{s}.png")
    for s in range(4):
        onion_stage(s).save(BLOCK / f"onion_crop_stage{s}.png")
        lettuce_stage(s).save(BLOCK / f"lettuce_crop_stage{s}.png")
        strawberry_stage(s).save(BLOCK / f"strawberry_bush_stage{s}.png")

    items = {
        "tomato": item_tomato,
        "tomato_seeds": item_tomato_seeds,
        "onion": item_onion,
        "lettuce": item_lettuce,
        "lettuce_seeds": item_lettuce_seeds,
        "strawberry": item_strawberry,
    }
    for name, fn in items.items():
        fn().save(ITEM / f"{name}.png")

    # Ícono del mod: el tomate a 128x128, sin suavizado.
    icon = item_tomato().img.resize((128, 128), Image.NEAREST)
    (ASSETS / "icon.png").parent.mkdir(parents=True, exist_ok=True)
    icon.save(ASSETS / "icon.png")
    print("Texturas generadas en", ASSETS)


if __name__ == "__main__":
    main()
