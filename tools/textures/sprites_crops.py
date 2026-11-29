"""Cultivos de Cosecha Viva (sprites v2), estilo de las plantas vanilla: sin contorno, tonos a mano.

Letras comunes: d/l/L/H = hoja oscura/media/clara/brillo; s = tallo; k = tutor (palo).
Las etapas intermedias se derivan de la planta adulta recortando por arriba, como si aún no hubiera crecido.
"""
from sprites import M, P, block, render

LEAF = {"d": M(P["leaf"], 1), "l": M(P["leaf"], 2), "L": M(P["leaf"], 3), "H": M(P["leaf"], 4),
        "s": M(P["stem"], 1), "S": M(P["stem"], 2), "k": M(P["straw"], 2), "K": M(P["straw"], 1)}


def m(**extra):
    out = dict(LEAF)
    out.update(extra)
    return out


def cut(grid: list[str], keep_from: int) -> list[str]:
    """Borra las filas por encima de keep_from (la planta aún es más baja)."""
    return ["." * 16] * keep_from + grid[keep_from:]


def overlay(grid: list[str], marks: dict[tuple[int, int], str]) -> list[str]:
    g = [list(r) for r in grid]
    for (x, y), c in marks.items():
        g[y][x] = c
    return ["".join(r) for r in g]


def blob(points, fruit="frR", size=2):
    """Frutos de 2x2 (o 1x2) con tono claro arriba a la izquierda y oscuro abajo a la derecha."""
    f, mid, light = fruit[0], fruit[1], fruit[2]
    out = {}
    for x, y in points:
        if size == 2:
            out.update({(x, y): light, (x + 1, y): mid, (x, y + 1): mid, (x + 1, y + 1): f})
        else:
            out.update({(x, y): light, (x, y + 1): mid, (x, y + 2): f})
    return out


def stages(name: str, grids: list[list[str]], mats: dict):
    for i, g in enumerate(grids):
        BLOCK_DEFS[f"{name}_stage{i}"] = (g, mats)


BLOCK_DEFS: dict = {}

# ------------------------------------------------------------------ tomate (con tutores)
TOMATO_FULL = [
    "....k......k....",
    "...LkL....LkL...",
    "..LlkdL..LlkllL.",
    ".LlldsL.Lldkdl..",
    ".ldlLkdlLlLkdlL.",
    "..LlkslLldsklld.",
    ".Llldkldlllkdl..",
    ".ldlLkllLldkLll.",
    "..ldlsdlldlksdl.",
    ".LlldklLlLlkldl.",
    "..dl.kldldlk.d..",
    "...LlsdlldLs....",
    "...ld.k.ld.k....",
    ".....sk...sk....",
    ".....sk...sk....",
    ".....sk...sk....",
]
TOMATO_SPROUT = [
    *["." * 16] * 11,
    "................",
    "....L......L....",
    "...lLl....lLl...",
    ".....s.....s....",
    ".....s.....s....",
]
TOMATO_YOUNG = [
    *["." * 16] * 7,
    "................",
    ".....L.....L....",
    "...LlLl...LlLl..",
    "..lLdsdL.lLdsl..",
    "...ldsl...dsl...",
    "....Lsl..Llsd...",
    "....dsd...ds....",
    ".....s.....s....",
    ".....s.....s....",
]
_tm = m(r=M(P["tomato"], 2), R=M(P["tomato"], 3), f=M(P["tomato"], 1),
        g=M(P["unripe"], 2), G=M(P["unripe"], 3), q=M(P["unripe"], 1), y=M(P["seed_y"], 3))
_flowers = {(3, 4): "y", (13, 2): "y", (8, 6): "y", (2, 9): "y", (13, 8): "y", (9, 10): "y"}
stages("tomato_crop", [
    TOMATO_SPROUT, TOMATO_SPROUT, TOMATO_YOUNG, TOMATO_YOUNG,
    cut(TOMATO_FULL, 5), TOMATO_FULL, overlay(TOMATO_FULL, _flowers),
    overlay(TOMATO_FULL, {**blob([(2, 3), (9, 5), (13, 4), (3, 8), (12, 9)], "frR"),
                          **blob([(7, 10)], "qgG"), (13, 1): "y"}),
], _tm)

# ------------------------------------------------------------------ chile (arbusto bajo)
CHILI_FULL = [
    *["." * 16] * 3,
    "......L...L.....",
    "...LlLlL.LlLL...",
    "..LlldlLLldllL..",
    ".LldlLsdlLsdlll.",
    ".ldLllsLldslLdl.",
    "..lldlsdlLsldl..",
    ".Llddls.dlsdlLl.",
    ".ldl.lsLlds.ldl.",
    "..d.Llslldsl.d..",
    "....ldsdlls.....",
    "......s..s......",
    "......s..s......",
    "......s..s......",
]
CHILI_SPROUT = [
    *["." * 16] * 12,
    "....L.....L.....",
    "...lHl...lHl....",
    "....s.....s.....",
    "....s.....s.....",
]
CHILI_YOUNG = [
    *["." * 16] * 8,
    "......L..L......",
    "....LlLllLlL....",
    "...lldlsLldl....",
    "...dlLsdlsLl....",
    ".....lsdlsd.....",
    "......s..s......",
    "......s..s......",
    "......s..s......",
]
_cm = m(r=M(P["chili"], 2), R=M(P["chili"], 3), f=M(P["chili"], 1),
        g=M(P["chili_green"], 3), G=M(P["chili_green"], 4), q=M(P["chili_green"], 1),
        w=M(P["cream"], 3))
_cflowers = {(4, 5): "w", (11, 5): "w", (7, 7): "w", (2, 9): "w", (13, 10): "w"}
stages("chili_crop", [
    CHILI_SPROUT, CHILI_SPROUT, CHILI_YOUNG, CHILI_YOUNG,
    cut(CHILI_FULL, 6), CHILI_FULL, overlay(CHILI_FULL, _cflowers),
    overlay(CHILI_FULL, {**blob([(3, 6), (8, 8), (12, 6), (2, 10)], "frR", 1),
                         **blob([(10, 10), (5, 9)], "qgG", 1)}),
], _cm)

# ------------------------------------------------------------------ frijol (enredadera en varas)
BEAN_FULL = [
    "...K.......K....",
    "..LKl.....LKl...",
    "..lKLl...lLKd...",
    "...KdlL..ldKl...",
    "..lKLld.LlLKL...",
    ".LdKl....ldKdl..",
    "..lKLl..LlLKl...",
    "...KdlL..ldKLl..",
    "..LKld..lLlKd...",
    ".LlKl.....dKlL..",
    "..dKLl...LlKl...",
    "...KlL...ldKd...",
    "..lKd.....LKl...",
    "...Ks......Ks...",
    "...Ks......Ks...",
    "...Ks......Ks...",
]
BEAN_SPROUT = [
    *["." * 16] * 12,
    "...L.......L....",
    "..lHl.....lHl...",
    "...s.......s....",
    "...s.......s....",
]
BEAN_YOUNG = [
    *["." * 16] * 6,
    "...K.......K....",
    "...KL......KL...",
    "..lKLl....lKLl..",
    "...Kdl.....Kdl..",
    "..LKl.....LKl...",
    "..lKd.....lKd...",
    "...KL......KL...",
    "...Ks......Ks...",
    "...Ks......Ks...",
    "...Ks......Ks...",
]
_bm = m(p=M(P["bean_pod"], 2), P=M(P["bean_pod"], 3), o=M(P["bean_pod"], 1),
        v=M(P["onion"], 3), V=M(P["onion"], 4), b=M(P["husk_dry"], 2), B=M(P["husk_dry"], 3))
_bflowers = {(5, 3): "v", (10, 5): "v", (2, 8): "V", (13, 9): "v", (6, 10): "v", (4, 6): "V"}
stages("bean_crop", [
    BEAN_SPROUT, BEAN_SPROUT, BEAN_YOUNG, BEAN_YOUNG,
    cut(BEAN_FULL, 3), overlay(BEAN_FULL, _bflowers),
    overlay(BEAN_FULL, {**blob([(5, 3), (9, 5), (1, 8), (13, 8), (6, 10)], "opP", 1)}),
    overlay(BEAN_FULL, {**blob([(5, 3), (9, 5), (1, 8), (13, 8), (6, 10)], "BbB", 1), (14, 2): "b"}),
], _bm)

# ------------------------------------------------------------------ arroz (hierba en macollos)
def rice_grid(h: int, panicle: str | None) -> list[str]:
    cols = [1, 3, 5, 7, 9, 11, 13, 14]
    offs = [0, 2, 1, 0, 2, 1, 0, 3]
    g = [["."] * 16 for _ in range(16)]
    for i, (x, o) in enumerate(zip(cols, offs)):
        top = 16 - max(1, h - o)
        for y in range(top, 16):
            g[y][x] = "L" if y == top else ("l" if (y + i) % 3 else "d")
        if i % 2 == 0 and top + 2 < 16 and x + 1 < 16:
            g[top + 2][x + 1] = "L"  # hoja que se abre
        if panicle and top > 0:
            g[top - 1][x] = panicle[0]
            if top - 2 >= 0:
                g[top - 2][x + (1 if x < 15 else 0)] = panicle[1]
            g[top][x] = panicle[0]
            if top + 1 < 16 and x - 1 >= 0:
                g[top + 1][x - 1] = panicle[1]
    return ["".join(r) for r in g]


_rm = m(g=M(P["unripe"], 3), G=M(P["unripe"], 4), y=M(P["straw"], 3), Y=M(P["straw"], 4))
stages("rice_crop", [rice_grid(2, None), rice_grid(4, None), rice_grid(6, None), rice_grid(8, None),
                     rice_grid(10, None), rice_grid(12, None), rice_grid(12, "gG"), rice_grid(12, "yY")], _rm)

# ------------------------------------------------------------------ lechuga (roseta)
LETTUCE = [
    [*["." * 16] * 12,
     "................",
     "...L.l....l.L...",
     "..lHl.l..l.lHl..",
     "...l..l..l..l...", ],
    [*["." * 16] * 10,
     "................",
     "....L.....L.....",
     "...LHl.L.lHL....",
     "..lLlldHdllLl...",
     "..ldlLlllLldl...",
     "...dlldldlld....", ],
    [*["." * 16] * 8,
     "................",
     "......LLLL......",
     "....LHiiiHlL....",
     "...LiiIiiiill...",
     "..lLiIiiivill...",
     "..lliiivviiil...",
     "..ldlliiiilldl..",
     "...dlldldlld....", ],
    [*["." * 16] * 6,
     "................",
     ".....LLLLL......",
     "...LLHiiiHLLl...",
     "..LliiIiiiiill..",
     ".lLiiIiivviiill.",
     ".lliiiivviiiill.",
     ".lLiiiiiiiiivll.",
     "..llivviiiiill..",
     "..ldlliiiilldl..",
     "...dlldldlld....", ],
]
_lm = {"d": M(P["lettuce"], 1), "l": M(P["lettuce"], 2), "L": M(P["lettuce"], 3), "H": M(P["lettuce"], 4),
       "i": M(P["lettuce"], 3), "I": M(P["lettuce_in"], 2), "v": M(P["lettuce"], 2)}
stages("lettuce_crop", LETTUCE, _lm)

# ------------------------------------------------------------------ cebolla (hojas tubulares + bulbo)
ONION = [
    [*["." * 16] * 12,
     "................",
     "..L....L....L...",
     "..l....l....l...",
     "..d....d....d...", ],
    [*["." * 16] * 9,
     "................",
     "..L.....L.......",
     "..lL...Ll...L...",
     "..lL...ld..Ll...",
     "..dl...ld..ld...",
     "..dl...dl..dl...",
     "..dd...dd..dd...", ],
    [*["." * 16] * 6,
     "................",
     ".L......L.......",
     ".lL....Ll...L...",
     ".lL....ld..Ll...",
     "..lL...ld..ld.L.",
     "..dl...dl..dlLl.",
     "..dl...dl..dlld.",
     "..dl...dl..dl.d.",
     "..dd..Odd..dd...",
     "..oo..ooo..oo...", ],
    [*["." * 16] * 3,
     "................",
     ".L.......L......",
     ".lL.....Ll...L..",
     ".lL.....ld..Ll..",
     "..lL....ld..ld.L",
     "..dl....dl..dlLl",
     "..dl....dl..dll.",
     "..dl....dl..dl..",
     "..dl...Odl..dl..",
     ".Odd..OOddo.dd..",
     "OOooo.OOoooOOoo.",
     "Ooooo.Ooooo.ooo.",
     ".ooo...ooo..oo..", ],
]
_om = m(o=M(P["onion"], 2), O=M(P["onion"], 3))
stages("onion_crop", ONION, _om)

# ------------------------------------------------------------------ arbusto de fresas (modelo cross)
STRAW_BUSH = [
    *["." * 16] * 5,
    "......LL..L.....",
    "...LLlLHlLlL....",
    "..LlldlLLldlLL..",
    ".LldlLldlLldlll.",
    ".ldLllddlldlLdl.",
    "LlldllLdlLldlldl",
    "ldlLldlldllLldll",
    ".lddlldLlddldld.",
    "..ldlddlddlldl..",
    "...dd.sd.ds.d...",
    "......s...s.....",
]
STRAW_SMALL = [
    *["." * 16] * 10,
    ".....L...L......",
    "...LlHlLlHl.....",
    "..lldlLldlll....",
    "...dlldlldl.....",
    ".....ds.sd......",
    "......s.s.......",
]
_sm = m(r=M(P["strawberry"], 2), R=M(P["strawberry"], 3), f=M(P["strawberry"], 1),
        w=M(P["cream"], 3), y=M(P["seed_y"], 2), g=M(P["unripe"], 3), G=M(P["unripe"], 4), q=M(P["unripe"], 2))
stages("strawberry_bush", [
    STRAW_SMALL,
    STRAW_BUSH,
    overlay(STRAW_BUSH, {(4, 7): "w", (5, 7): "y", (11, 6): "w", (8, 9): "w", (13, 9): "w", (2, 11): "w",
                         **blob([(9, 11)], "qgG")}),
    overlay(STRAW_BUSH, {**blob([(3, 7), (11, 7), (7, 10), (13, 10), (1, 11), (9, 12)], "frR"),
                         (6, 6): "w"}),
], _sm)

# ------------------------------------------------------------------ maíz (2 bloques)
def corn_column(height: int, leaf_rows: list[int], tassel: bool = False, cobs: list = (), x0: int = 4,
                x1: int = 11) -> list[str]:
    g = [["."] * 16 for _ in range(16)]
    for x in (x0, x1):
        for y in range(16 - height, 16):
            g[y][x] = "S" if y % 4 else "s"
            g[y][x + 1] = "s"
        for i, y in enumerate(leaf_rows):
            if y < 16 - height or y > 15:
                continue
            right = x == x1
            y = y + (2 if right else 0)
            if i % 2:
                right = not right  # hojas cortas hacia dentro, alternadas
            shape = [(1, -1, "L"), (2, -2, "L"), (3, -2, "l"), (4, -1, "l"), (5, 0, "d")]
            if i % 2:
                shape = shape[:3]
            for dx, dy, c in shape:
                xx = x + 1 + dx if right else x - dx
                yy = y + dy
                if 0 <= xx < 16 and 0 <= yy < 16 and g[yy][xx] == ".":
                    g[yy][xx] = c
        if tassel and height == 16:
            pass
    for x, y, ripe in cobs:
        for dy in range(4):
            if 0 <= y + dy < 16:
                g[y + dy][x] = ("Y" if dy == 0 else "y") if ripe else ("G" if dy == 0 else "g")
                g[y + dy][x + 1] = "h" if dy > 0 else "H"
    return ["".join(r) for r in g]


def tassel(grid: list[str], top: int) -> list[str]:
    marks = {}
    for x in (4, 11):
        marks.update({(x, top): "t", (x + 1, top): "T", (x - 1, top + 1): "t", (x + 2, top + 1): "t",
                      (x, top + 1): "s", (x + 1, top + 1): "s"})
    return overlay(grid, marks)


_km = m(y=M(P["corn"], 2), Y=M(P["corn"], 4), g=M(P["husk"], 3), G=M(P["husk"], 4), h=M(P["husk"], 2),
        H=M(P["husk"], 3), t=M(P["straw"], 3), T=M(P["straw"], 4))
_leaves = [13, 10, 7, 4, 1]
for i, hgt in enumerate([3, 6, 9, 12]):
    BLOCK_DEFS[f"corn_crop_stage{i}_bottom"] = (corn_column(hgt, _leaves), _km)
BLOCK_DEFS["corn_crop_stage4_bottom"] = (corn_column(16, _leaves), _km)
BLOCK_DEFS["corn_crop_stage4_top"] = (corn_column(4, [13]), _km)
BLOCK_DEFS["corn_crop_stage5_bottom"] = (corn_column(16, _leaves), _km)
BLOCK_DEFS["corn_crop_stage5_top"] = (corn_column(8, [13, 10]), _km)
BLOCK_DEFS["corn_crop_stage6_bottom"] = (corn_column(16, _leaves, cobs=[(6, 3, False), (9, 6, False)]), _km)
BLOCK_DEFS["corn_crop_stage6_top"] = (tassel(corn_column(11, [13, 10, 7]), 5), _km)
BLOCK_DEFS["corn_crop_stage7_bottom"] = (corn_column(16, _leaves, cobs=[(6, 3, True), (9, 6, True)]), _km)
BLOCK_DEFS["corn_crop_stage7_top"] = (tassel(corn_column(11, [13, 10, 7]), 5), _km)


def _register(name, grid, mats):
    block(name)(lambda: render(grid, mats))


for _n, (_g, _m) in BLOCK_DEFS.items():
    _register(_n, _g, _m)
