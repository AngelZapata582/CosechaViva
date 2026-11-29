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


def grains(positions: list[tuple[int, int]], ramp: list[Color], w: int, h: int) -> Canvas:
    """Semillas pequeñas de w x h píxeles: brillo arriba a la izquierda, sombra y borde oscuro abajo a la derecha."""
    cv = Canvas()
    for (x, y) in positions:
        for dx in range(w):
            for dy in range(h):
                last_x, last_y = dx == w - 1, dy == h - 1
                if last_x and last_y:
                    c = ramp[0]
                elif dx == 0 and dy == 0:
                    c = ramp[3]
                elif last_x or last_y:
                    c = ramp[1]
                else:
                    c = ramp[2]
                cv.put(x + dx, y + dy, c)
    return cv


def rotated(cx: float, cy: float, ax: float, ay: float, length: float,
            width: Callable[[float], float]) -> Callable[[float, float], bool]:
    """Forma alargada a lo largo del eje (ax, ay) normalizado; width(t) es el medio ancho para t en [-1, 1]."""
    n = math.hypot(ax, ay)
    ax, ay = ax / n, ay / n

    def fn(x: float, y: float) -> bool:
        dx, dy = x - cx, y - cy
        u = dx * ax + dy * ay
        v = -dx * ay + dy * ax
        t = u / length
        return -1 <= t <= 1 and abs(v) <= width(t)

    return fn


def item_tomato_seeds() -> Canvas:
    return seeds([(5, 4), (10.5, 3.5), (12, 9), (5.5, 10), (9, 12.5), (8.5, 7.5)], TOMATO_SEED, 1.8, 1.4, 50)


def item_lettuce_seeds() -> Canvas:
    return seeds([(5, 4.5), (10, 3.5), (12.5, 9), (4.5, 11), (9, 12), (8, 7.5)], LETTUCE_SEED, 1.1, 2.0, 51)


# ---------------------------------------------------------------- fase 2: paletas

CORN_LEAF = tones("#24451a", "#386b23", "#55902f", "#79b443", "#a3d465")
CORN_YELLOW = tones("#7a5410", "#c08a1c", "#e9bd34", "#f8de69", "#fff3a8")
HUSK = tones("#3d5a1c", "#668c2c", "#93b84a", "#bfd877")
TASSEL = tones("#8a6a2a", "#c9a24f", "#ead18a")
CHILI_RED = tones("#4a0a08", "#8e170f", "#cf2a17", "#f0553a", "#ff9278")
CHILI_GREEN = tones("#24420f", "#3f6d1a", "#62982b", "#8ec24a")
CHILI_SEED = tones("#8a7646", "#d2bd82", "#efe2b4", "#fff6d8")
RICE_LEAF = tones("#2a4d1c", "#3e6e28", "#5c9438", "#82b850")
RICE_GRAIN = tones("#7d6230", "#b8954e", "#dcc07a", "#f2e0a6")
RICE_WHITE = tones("#8f8a7e", "#d8d3c6", "#efebe1", "#ffffff")
BEAN_LEAF = tones("#1f4314", "#2f6420", "#4a8a30", "#6cad44", "#95cf68")
BEAN_POD = tones("#33521a", "#5a8030", "#82aa4a", "#a9cc6e")
BEAN_DRY = tones("#5a3f1c", "#8d6a34", "#b8935a")
BEAN_SEED = tones("#2e0f0c", "#5c1f17", "#8a3324", "#b8573f", "#d98a6e")
FLOWER_PURPLE = tones("#5b2a78", "#9a5cc0", "#d0a8ea")


# ---------------------------------------------------------------- fase 2: cultivos

def corn_leaf(cv: Canvas, x: int, y: int, side: int, length: int) -> None:
    """Hoja larga de maíz que sale del tallo en diagonal y se curva hacia abajo."""
    for k in range(1, length + 1):
        # Sube la primera mitad y baja la segunda.
        yy = y + (-k // 2 if k <= length // 2 else -(length // 4) + (k - length // 2) // 2)
        cv.put_if_empty(x + side * k, yy, CORN_LEAF[2] if k < length else CORN_LEAF[3])
        if k <= 2:
            cv.put_if_empty(x + side * k, yy + 1, CORN_LEAF[1])


def corn_stalk(cv: Canvas, x: int, y_bottom: int, height: int, leaves: bool = True, leaf_len: int = 4) -> None:
    for i in range(height):
        y = y_bottom - i
        cv.put(x, y, CORN_LEAF[1] if i % 4 else CORN_LEAF[0])
        cv.put(x + 1, y, CORN_LEAF[2])
        if leaves and i % 4 == 2 and i < height - 1:
            side = 1 if (i // 4) % 2 == 0 else -1
            corn_leaf(cv, x if side < 0 else x + 1, y, side, leaf_len)


def corn_cob(cv: Canvas, x: int, y: int, ripe: bool) -> None:
    """Mazorca pegada al tallo: 2x4 con hojas (totomoxtle) y, madura, granos amarillos asomando."""
    for dy in range(4):
        cv.put(x, y + dy, HUSK[2] if dy < 3 else HUSK[1])
        cv.put(x + 1, y + dy, HUSK[1] if dy < 3 else HUSK[0])
    if ripe:
        cv.put(x, y, CORN_YELLOW[3])
        cv.put(x + 1, y, CORN_YELLOW[2])
        cv.put(x, y + 1, CORN_YELLOW[2])
        cv.put(x, y - 1, TASSEL[1])
    else:
        cv.put(x, y - 1, TASSEL[2])


def corn_bottom(stage: int) -> Canvas:
    cv = Canvas()
    if stage < 4:
        h = [3, 6, 10, 14][stage]
        for x in (3, 10):
            corn_stalk(cv, x, 15, h, leaves=stage > 0, leaf_len=2 + stage)
        return cv
    for x in (3, 10):
        corn_stalk(cv, x, 15, 16, leaf_len=4)
    if stage >= 6:
        corn_cob(cv, 5, 5, stage == 7)
        corn_cob(cv, 8, 7, stage == 7)
    return cv


def corn_top(stage: int) -> Canvas:
    cv = Canvas()
    h = {4: 5, 5: 9, 6: 12, 7: 13}[stage]
    for x in (3, 10):
        corn_stalk(cv, x, 15, h, leaf_len=3 if stage < 6 else 4)
        if stage >= 6:
            # Espiga (flor masculina) arriba.
            top = 15 - h
            for dx, dy in ((0, 0), (1, 0), (-1, 1), (2, 1), (0, -1), (1, -1), (-2, 2), (3, 2)):
                cv.put(x + dx, top + dy, TASSEL[2] if dy <= 0 else TASSEL[1])
    if stage == 7:
        corn_cob(cv, 5, 11, True)
    return cv


def chili_stage(stage: int) -> Canvas:
    cv = Canvas()
    rng = random.Random(5000 + stage)
    heights = [2, 4, 5, 7, 8, 10, 11, 11]
    stalks = []
    for i, x in enumerate((4, 11)):
        hh = max(2, heights[stage] - i)
        stalks.append(stalk(cv, rng, x, hh, STEM, LEAF, leaf_every=2, leaf_len=2 if stage < 4 else 3, sway=0.15))
    if stage == 5:
        for pts in stalks:
            for (x, y) in pts[3::3]:
                cv.put(x + 1, y, FLOWER_WHITE[2])
                cv.put(x - 1, y + 1, FLOWER_WHITE[1])
    elif stage >= 6:
        ramp = CHILI_GREEN if stage == 6 else CHILI_RED
        for pts in stalks:
            for j, (x, y) in enumerate(pts[3::2]):
                side = 1 if j % 2 == 0 else -1
                fx = x + side
                # Chile colgando: 1 de ancho, 3 de alto, con la punta curva.
                cv.put(fx, y, STEM[2])
                cv.put(fx, y + 1, ramp[2])
                cv.put(fx, y + 2, ramp[1])
                cv.put(fx + side, y + 3, ramp[0])
    return cv


def rice_stage(stage: int) -> Canvas:
    cv = Canvas()
    rng = random.Random(6000 + stage)
    heights = [2, 4, 6, 8, 10, 12, 13, 13]
    for x in (1, 3, 5, 7, 9, 11, 13, 14):
        h = max(1, heights[stage] - rng.randint(0, 2))
        lean = rng.choice((-1, 1))
        for k in range(h):
            xx = x + (lean if k > h - 3 and h > 5 else 0)
            cv.put(xx, 15 - k, RICE_LEAF[1] if k % 3 == 0 else RICE_LEAF[2])
        cv.put(x + (lean if h > 5 else 0), 15 - h, RICE_LEAF[3])
        if stage >= 5:
            # Panoja que cuelga hacia un lado.
            ramp = {5: [RICE_LEAF[2], RICE_LEAF[3]], 6: [HUSK[2], HUSK[3]], 7: [RICE_GRAIN[2], RICE_GRAIN[3]]}[stage]
            tx, ty = x + lean, 15 - h
            for d in range(1, 4):
                cv.put(tx + lean * (d // 2), ty + d, ramp[d % 2])
    return cv


def bean_stage(stage: int) -> Canvas:
    cv = Canvas()
    rng = random.Random(7000 + stage)
    heights = [2, 4, 6, 8, 10, 12, 13, 13]
    stalks = []
    for i, x in enumerate((3, 8, 12)):
        hh = max(2, heights[stage] - (i % 2) * 2)
        pts = stalk(cv, rng, x, hh, STEM, BEAN_LEAF, leaf_every=2, leaf_len=2, sway=0.35)
        stalks.append(pts)
        # Hojas en forma de corazón (bloques de 2x2) en algunos nudos.
        for j, (px, py) in enumerate(pts[2::3]):
            side = 1 if (j + i) % 2 == 0 else -2
            for dx, dy, c in ((0, 0, BEAN_LEAF[3]), (1, 0, BEAN_LEAF[2]), (0, 1, BEAN_LEAF[2]), (1, 1, BEAN_LEAF[1])):
                cv.put_if_empty(px + side + dx, py + dy, c)
    if stage == 5:
        for pts in stalks:
            for (x, y) in pts[4::4]:
                cv.put(x + 1, y, FLOWER_PURPLE[2])
                cv.put(x + 1, y + 1, FLOWER_PURPLE[1])
    elif stage >= 6:
        ramp = BEAN_POD if stage == 6 else BEAN_DRY
        for pts in stalks:
            for j, (x, y) in enumerate(pts[3::3]):
                fx = x + (1 if j % 2 == 0 else -1)
                for d in range(3):
                    cv.put(fx, y + d, ramp[2] if d == 0 else ramp[1])
                cv.put(fx, y + 3, ramp[0])
    return cv


# ---------------------------------------------------------------- fase 2: ítems

def item_corn() -> Canvas:
    """Mazorca en diagonal (abajo-izquierda a arriba-derecha) con las hojas abiertas en la base."""
    cv = Canvas()
    shape = rotated(8.6, 7.4, 1, -1, 6.6, lambda t: 2.7 * (1 - max(0.0, t) ** 2 * 0.55))
    body = mask_of(shape)
    for (x, y) in body:
        if edge(body, (x, y)):
            cv.put(x, y, CORN_YELLOW[0])
            continue
        # Granos en hileras diagonales: claro / medio, con sombra hacia abajo a la derecha.
        v = (x - 8.6) + (y - 7.4)
        base = 3 if v < -0.5 else (2 if v < 1.5 else 1)
        cv.put(x, y, CORN_YELLOW[base + 1] if (x + y) % 2 == 0 and base < 3 else CORN_YELLOW[base])
    # Hojas (totomoxtle) abiertas abajo a la izquierda, por encima del cuerpo.
    husk = [(1, 15, 0), (2, 14, 1), (3, 13, 2), (4, 12, 2), (1, 13, 1), (2, 12, 2), (1, 11, 2), (0, 12, 0),
            (3, 15, 1), (4, 14, 2), (5, 13, 3), (6, 14, 1), (5, 15, 0), (2, 15, 1), (3, 14, 2), (0, 14, 0),
            (2, 10, 3), (6, 12, 2)]
    for x, y, i in husk:
        cv.put(x, y, HUSK[i])
    cv.put(14, 1, TASSEL[2])
    cv.put(13, 2, TASSEL[1])
    return cv


def item_corn_kernels() -> Canvas:
    return grains([(3, 4), (9, 2), (12, 7), (6, 8), (3, 12), (9, 12), (12, 13)], CORN_YELLOW, 2, 2)


def item_chili() -> Canvas:
    """Chile alargado y algo curvo: tallo arriba a la derecha, punta abajo a la izquierda."""
    cv = Canvas()
    shape = rotated(7.0, 9.0, 1, -1.25, 6.4, lambda t: 2.3 * ((1 + t) / 2) ** 0.6 + 0.15)
    body = mask_of(shape)
    shade(cv, body, CHILI_RED, 7.0, 8.0, 4.5, 4.5)
    for x, y, c in ((12, 1, STEM[1]), (12, 2, STEM[2]), (13, 1, STEM[2]), (10, 3, LEAF[3]), (11, 3, LEAF[2]),
                    (12, 3, LEAF[1]), (11, 4, LEAF[1]), (13, 4, LEAF[0]), (9, 3, LEAF[2])):
        cv.put(x, y, c)
    return cv


def item_chili_seeds() -> Canvas:
    return grains([(3, 4), (9, 3), (12, 8), (6, 8), (3, 12), (9, 12), (12, 13)], CHILI_SEED, 2, 2)


def item_rice() -> Canvas:
    """Montoncito de granos de arroz blancos."""
    cv = Canvas()
    rng = random.Random(54)
    m = mask_of(lambda x, y: y > 6 and ((x - 8) / 6.5) ** 2 + ((y - 13.5) / 7) ** 2 <= 1 and y < 15)
    shade(cv, m, RICE_WHITE, 8, 10, 6, 5, highlight=False)
    for (x, y) in m:
        if not edge(m, (x, y)) and rng.random() < 0.25:
            cv.put(x, y, RICE_WHITE[1])
    # Granos sueltos.
    for x, y in ((2, 14), (13, 14), (3, 12)):
        cv.put(x, y, RICE_WHITE[2])
    return cv


def item_rice_seeds() -> Canvas:
    return grains([(3, 3), (9, 2), (12, 7), (6, 7), (3, 11), (9, 11), (13, 12)], RICE_GRAIN, 2, 3)


def item_beans() -> Canvas:
    """Tres frijoles rojizos en forma de riñón."""
    cv = Canvas()
    for cx, cy in ((5.5, 5.5), (10.5, 7.5), (6.5, 11.5)):
        m = mask_of(ellipse(cx, cy, 3.2, 2.2))
        # Muesca del riñón.
        m.discard((int(cx), int(cy + 1.6)))
        shade(cv, m, BEAN_SEED, cx, cy, 3.2, 2.2)
    return cv


# ---------------------------------------------------------------- principal

def main() -> None:
    for s in range(8):
        tomato_stage(s).save(BLOCK / f"tomato_crop_stage{s}.png")
    for s in range(4):
        onion_stage(s).save(BLOCK / f"onion_crop_stage{s}.png")
        lettuce_stage(s).save(BLOCK / f"lettuce_crop_stage{s}.png")
        strawberry_stage(s).save(BLOCK / f"strawberry_bush_stage{s}.png")
    for s in range(8):
        corn_bottom(s).save(BLOCK / f"corn_crop_stage{s}_bottom.png")
        if s >= 4:
            corn_top(s).save(BLOCK / f"corn_crop_stage{s}_top.png")
        chili_stage(s).save(BLOCK / f"chili_crop_stage{s}.png")
        rice_stage(s).save(BLOCK / f"rice_crop_stage{s}.png")
        bean_stage(s).save(BLOCK / f"bean_crop_stage{s}.png")

    items = {
        "corn": item_corn,
        "corn_kernels": item_corn_kernels,
        "chili": item_chili,
        "chili_seeds": item_chili_seeds,
        "rice": item_rice,
        "rice_seeds": item_rice_seeds,
        "beans": item_beans,
        "tomato": item_tomato,
        "tomato_seeds": item_tomato_seeds,
        "onion": item_onion,
        "lettuce": item_lettuce,
        "lettuce_seeds": item_lettuce_seeds,
        "strawberry": item_strawberry,
    }
    for name, fn in items.items():
        fn().save(ITEM / f"{name}.png")

    # Fase 3: ingredientes, comidas, pizza y pastel (tools/textures/phase3.py).
    import phase3
    phase3.generate_all()

    # Sprites v2 dibujados a mano (sprites*.py): pisan los ítems y cultivos de arriba, respetando KEEP.
    import sprites
    sprites.main(KEEP)

    # Ícono del mod: el tomate v2 a 128x128, sin suavizado.
    import sprites_items
    icon = sprites_items.tomato().resize((128, 128), Image.NEAREST)
    (ASSETS / "icon.png").parent.mkdir(parents=True, exist_ok=True)
    icon.save(ASSETS / "icon.png")
    print("Texturas generadas en", ASSETS)


if __name__ == "__main__":
    main()
