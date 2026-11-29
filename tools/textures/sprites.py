"""Sprites dibujados a mano (v2) de Cosecha Viva.

Cada sprite es una cuadrícula de 16x16 caracteres. Cada carácter apunta a un *material* (una rampa de 5 tonos:
contorno, oscuro, medio, claro, brillo) y opcionalmente a un tono fijo. Los materiales automáticos se sombrean
solos con luz desde arriba a la izquierda, como las texturas vanilla:
  - píxeles del borde de la silueta -> tono de contorno (si el material lo usa),
  - píxeles junto a otro material o al borde por arriba/izquierda -> claro; por abajo/derecha -> oscuro,
  - en formas grandes, además, un degradado según la posición dentro de la forma.

'.' o ' ' = transparente. Este módulo pisa las PNG que antes generaban generate.py y phase3.py para ítems y
cultivos; generate.py lo llama al final (se ejecuta con el mismo comando de siempre).
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
TEX = ROOT / "src/main/resources/assets/cosechaviva/textures"


def h(s: str) -> tuple[int, int, int, int]:
    s = s.lstrip("#")
    return (int(s[0:2], 16), int(s[2:4], 16), int(s[4:6], 16), 255)


def ramp(*hexes: str) -> list:
    return [h(x) for x in hexes]


# ---- Rampas: contorno, oscuro, medio, claro, brillo ----
P = {
    "tomato": ramp("#4a0b0b", "#8f1a16", "#c42b22", "#e9533c", "#ff9b84"),
    "tomato_roast": ramp("#2e0a06", "#6b1c10", "#9c3018", "#c4532c", "#e88a56"),
    "unripe": ramp("#24420f", "#46751f", "#6c9e30", "#97c64f", "#c4e57e"),
    "leaf": ramp("#173a0c", "#2a5f17", "#418a26", "#62ae37", "#93d057"),
    "leaf_dark": ramp("#10290a", "#1f4812", "#316b1d", "#46872a", "#62a53a"),
    "stem": ramp("#1d3a0d", "#2f5a17", "#467c23", "#5f9a30", "#7fb843"),
    "stalk": ramp("#3a4d12", "#5a7020", "#7c9430", "#9db446", "#c0d468"),
    "straw": ramp("#5c4316", "#8a6a28", "#b89443", "#d8b862", "#f0d888"),
    "corn": ramp("#6e4a06", "#b07d10", "#e0ae1c", "#f7d23c", "#fff08a"),
    "corn_roast": ramp("#4a2a06", "#8a5512", "#bb8422", "#dcab3a", "#f2d070"),
    "husk": ramp("#3b5512", "#5b7d1c", "#7fa62a", "#a5c648", "#cfe57a"),
    "husk_dry": ramp("#6b5a2a", "#998246", "#c2a964", "#dcc786", "#efe0aa"),
    "chili": ramp("#3e0606", "#7d100c", "#b81c14", "#e2392a", "#ff8068"),
    "chili_green": ramp("#1e3b0c", "#355f15", "#4f8a20", "#6fae31", "#a5d65a"),
    "onion": ramp("#3a1029", "#682a4e", "#934676", "#bb6f9c", "#e3abc8"),
    "onion_in": ramp("#8a6a7c", "#c9aebb", "#e8d6dd", "#f6ecef", "#ffffff"),
    "lettuce": ramp("#1f4a10", "#3d7a1e", "#5fa030", "#8ac84f", "#bfe88a"),
    "lettuce_in": ramp("#4f7d22", "#8cbd48", "#b6dc6e", "#d6ee9a", "#f0fbc8"),
    "strawberry": ramp("#470714", "#871526", "#c4243a", "#ea4b5c", "#ff97a0"),
    "seed_y": ramp("#7a5a14", "#c09020", "#f0cc48", "#fae27c", "#fff4b8"),
    "rice": ramp("#8a8270", "#c8c0aa", "#e8e2d0", "#f6f2e6", "#ffffff"),
    "rice_seed": ramp("#6a5524", "#a68a44", "#ccb068", "#e4cc8a", "#f6e6b4"),
    "bean": ramp("#2a0c08", "#521a10", "#7a2a1a", "#a0442a", "#c87454"),
    "bean_pod": ramp("#24420f", "#3f6b1b", "#5e9428", "#82b83c", "#b2da6a"),
    "lettuce_seed": ramp("#1c1610", "#3a2e22", "#5a4a38", "#7c6a54", "#a08c74"),
    "tomato_seed": ramp("#5a4418", "#8e7036", "#b89858", "#d8bc7c", "#f0dcaa"),
    "chili_seed": ramp("#a08858", "#d8c490", "#f2e6c0", "#fbf4dc", "#ffffff"),
    "bowl": ramp("#2e1d0b", "#5a3a18", "#7a5225", "#996a33", "#b78548"),
    "dough": ramp("#7a6a3a", "#bba868", "#dccb8c", "#efe2ae", "#fbf4d6"),
    "dough_white": ramp("#8a7e66", "#c9bc9c", "#e6dcc2", "#f4eedc", "#fffcf2"),
    "tortilla": ramp("#6e5124", "#b08a46", "#d8b46a", "#ecd08e", "#f8e8bc"),
    "toast": ramp("#4a2a0e", "#7e4a1a", "#a86a2a", "#c98c42", "#e6b268"),
    "char": ramp("#2a1a0c", "#4a2e14", "#5e3a1a", "#6e4622", "#7e522a"),
    "cheese": ramp("#8a5a06", "#d49a10", "#f6c628", "#fde060", "#fff4a8"),
    "steak": ramp("#2a1208", "#5a2a14", "#7e3e20", "#9e5630", "#c07a50"),
    "chicken": ramp("#6a3a14", "#a8642a", "#d08e48", "#e8b072", "#f8d4a0"),
    "pork": ramp("#6a3a24", "#a8664a", "#cc8a68", "#e4aa8a", "#f6ceb4"),
    "salmon": ramp("#7a2a1a", "#c4503a", "#e87a5a", "#f6a07e", "#ffc6aa"),
    "nori": ramp("#0c1a10", "#16301c", "#22442a", "#2e5a38", "#3e7048"),
    "bread": ramp("#5a3410", "#94581c", "#c0822e", "#dca44a", "#f2c878"),
    "bun": ramp("#6a3c12", "#a8662a", "#d08c3e", "#e8ac5a", "#f8d08a"),
    "salsa": ramp("#3e0a06", "#7a1810", "#a82a18", "#cc4226", "#ea6e48"),
    "pozole": ramp("#4a1206", "#86260e", "#b03a16", "#cc5a26", "#e88a4a"),
    "soup_tomato": ramp("#561206", "#962814", "#c8401e", "#e2622e", "#f6905a"),
    "beans_cooked": ramp("#1e0a06", "#3e160c", "#5a2414", "#74361e", "#94502e"),
    "jam": ramp("#3a0410", "#700a1e", "#a01430", "#c42a46", "#e8607a"),
    "pink_drink": ramp("#7a2a46", "#c45478", "#e87ea0", "#f6a8c0", "#ffd2e0"),
    "glass": ramp("#3a4a5a", "#7a96aa", "#a8c4d4", "#cfe4ee", "#f4fcff"),
    "cork": ramp("#3e2410", "#6a4220", "#8c5a2e", "#a87442", "#c8965e"),
    "cream": ramp("#9a8a84", "#d8ccc6", "#f2eae6", "#fbf7f4", "#ffffff"),
    "cake": ramp("#7a4a1a", "#b8783a", "#dca45e", "#efc486", "#fbe2b4"),
    "pink": ramp("#8a3a4a", "#d46a80", "#f093a4", "#fbb8c4", "#ffdce4"),
    "popcorn": ramp("#a89060", "#e0cc98", "#f6ecc6", "#fdf8e4", "#ffffff"),
    "egg": ramp("#a08848", "#e0c878", "#f4e0a0", "#fbf0c8", "#ffffff"),
}


class M:
    """Material: rampa + tono fijo (None = automático) + si dibuja contorno en el borde de la silueta."""

    def __init__(self, r: list, tone: int | None = None, outline: bool = True, grad: bool = True):
        self.r, self.tone, self.outline, self.grad = r, tone, outline, grad


def mats(**kw) -> dict:
    """mats(r=M(...), ...). Atajo: valor str = nombre de rampa (auto, con contorno)."""
    out = {}
    for k, v in kw.items():
        out[k] = M(P[v]) if isinstance(v, str) else v
    return out


def render(grid: list[str], m: dict) -> Image.Image:
    assert len(grid) == 16, f"{len(grid)} filas"
    g = [row.ljust(16, ".")[:16] for row in grid]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

    def ch(x, y):
        if 0 <= x < 16 and 0 <= y < 16:
            c = g[y][x]
            return None if c in ". " else c
        return None

    def mat(x, y):
        c = ch(x, y)
        return m[c] if c else None

    # Componente (ramp identity) para el degradado: agrupar por rampa.
    groups: dict[int, list] = {}
    for y in range(16):
        for x in range(16):
            mm = mat(x, y)
            if mm is not None:
                groups.setdefault(id(mm.r), []).append((x, y))
    bbox = {}
    for k, pts in groups.items():
        xs = [p[0] for p in pts]
        ys = [p[1] for p in pts]
        bbox[k] = (min(xs), min(ys), max(xs), max(ys))

    for y in range(16):
        for x in range(16):
            mm = mat(x, y)
            if mm is None:
                continue
            r = mm.r
            if mm.tone is not None:
                img.putpixel((x, y), r[mm.tone])
                continue
            same = lambda xx, yy: (mat(xx, yy) is not None and mat(xx, yy).r is r)
            empty = lambda xx, yy: mat(xx, yy) is None
            sil = any(empty(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if sil and mm.outline:
                img.putpixel((x, y), r[0])
                continue

            def out(xx, yy):
                if mm.outline:
                    return not same(xx, yy) or any(
                        empty(xx + dx, yy + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                return not same(xx, yy)

            lit = out(x, y - 1) or out(x - 1, y)
            shd = out(x, y + 1) or out(x + 1, y)
            t = 2
            if mm.grad:
                x0, y0, x1, y1 = bbox[id(r)]
                w, hh = max(1, x1 - x0), max(1, y1 - y0)
                if w >= 4 and hh >= 4:
                    nx = (x - x0) / w - 0.5
                    ny = (y - y0) / hh - 0.5
                    d = -(nx * 0.7 + ny * 0.9)
                    if d > 0.32:
                        t = 3
                    elif d < -0.34:
                        t = 1
            if lit and not shd:
                t = min(3, t + 1)
            elif shd and not lit:
                t = max(1, t - 1)
            img.putpixel((x, y), r[t])
    return img


def save(img: Image.Image, rel: str, keep: set[str] = frozenset()) -> None:
    p = TEX / rel
    if rel in keep and p.exists():
        return
    p.parent.mkdir(parents=True, exist_ok=True)
    img.save(p)


ITEMS: dict = {}
BLOCKS: dict = {}


def item(name):
    def deco(fn):
        ITEMS[name] = fn
        return fn
    return deco


def block(name):
    def deco(fn):
        BLOCKS[name] = fn
        return fn
    return deco


def main(keep: set[str] = frozenset()) -> None:
    import sprites_items  # noqa: F401  (registra con @item)
    import sprites_crops  # noqa: F401
    for name, fn in ITEMS.items():
        save(fn(), f"item/{name}.png", keep)
    for name, fn in BLOCKS.items():
        save(fn(), f"block/{name}.png", keep)
    print(f"sprites v2: {len(ITEMS)} ítems, {len(BLOCKS)} texturas de bloque")


if __name__ == "__main__":
    import sys
    sys.path.insert(0, str(Path(__file__).parent))
    main()
