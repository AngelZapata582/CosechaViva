"""Ítems de Cosecha Viva (sprites v2). Ver sprites.py para el formato."""
from sprites import M, P, item, mats, render

HI = lambda r: M(P[r], 4)       # brillo fijo
LT = lambda r: M(P[r], 3)       # claro fijo
MD = lambda r: M(P[r], 2)       # medio fijo
DK = lambda r: M(P[r], 1)       # oscuro fijo
OL = lambda r: M(P[r], 0)       # contorno fijo


# ------------------------------------------------------------------ cosechas

@item("tomato")
def tomato():
    return render([
        "................",
        "........s.......",
        ".......s........",
        "....lllslll.....",
        "..rrrlllllrrr...",
        ".rrrrrlllrrrrr..",
        ".rrRrrrlrrrrrr..",
        "rrRrrrrrrrrrrrr.",
        "rrRrrrrrrrrrrrr.",
        "rrrrrrrrrrrrrrr.",
        "rrrrrrrrrrrrrrr.",
        ".rrrrrrrrrrrrr..",
        ".rrrrrrrrrrrrr..",
        "..rrrrrrrrrrr...",
        "....rrrrrrr.....",
        "................",
    ], mats(r="tomato", R=HI("tomato"), l=M(P["leaf"], outline=False, grad=False), s=DK("stem")))


@item("roasted_tomato")
def roasted_tomato():
    return render([
        "................",
        "................",
        ".......s........",
        "....lllslll.....",
        "..rrrlllllrrr...",
        ".rrrrrlllrrkrr..",
        ".rrRrrrrrrkrrr..",
        "rrRrrrrrrrrrrrr.",
        "rrrrkrrrrrrrrrr.",
        "rrrkrrrrrrkkrrr.",
        "rrrrrrrrrrrrrrr.",
        ".rrrrrrrkrrrrr..",
        ".rrrrrrkrrrrrr..",
        "..rrrrrrrrrrr...",
        "....rrrrrrr.....",
        "................",
    ], mats(r="tomato_roast", R=HI("tomato_roast"), k=M(P["char"], 1),
            l=M(P["leaf_dark"], outline=False, grad=False), s=DK("leaf_dark")))


@item("chili")
def chili():
    return render([
        "...........ss...",
        "..........s..s..",
        ".........lls....",
        "........cccl....",
        ".......cCccc....",
        "......cCcccc....",
        ".....cCcccc.....",
        "....cCcccc......",
        "...ccCccc.......",
        "...cccccc.......",
        "..ccccc.........",
        "..cccc..........",
        ".cccc...........",
        ".ccc............",
        "cc..............",
        "................",
    ], mats(c="chili", C=LT("chili"), l=M(P["chili_green"], outline=False), s=DK("chili_green")))


@item("corn")
def corn():
    return render([
        "................",
        "............tt..",
        "...........tt...",
        "..........kkk...",
        ".........kKkkk..",
        "........kKkkkk..",
        ".......kKkkkk...",
        "......kKkkkk....",
        ".....kKkkkkh....",
        "....hkkkkkhh....",
        "...hhkkkhhh.....",
        "..hhhhhhhh......",
        ".hhhHhhhh.......",
        ".hhHhhhh........",
        "hhhhhh..........",
        "hh..............",
    ], mats(k="corn", K=HI("corn"), h="husk", H=LT("husk"), t=MD("straw")))


@item("roasted_corn")
def roasted_corn():
    return render([
        "................",
        "................",
        "............ss..",
        "...........kkk..",
        "..........kKkzk.",
        ".........kKkkkk.",
        "........kzkkkk..",
        ".......kKkkzk...",
        "......kKkkkk....",
        ".....kkkzkk.....",
        "....kKkkkk......",
        "...kzkkkk.......",
        "..kkkkkk........",
        "..ssss..........",
        ".ss.............",
        "s...............",
    ], mats(k="corn_roast", K=HI("corn"), z=M(P["char"], 1), s=MD("toast")))


@item("onion")
def onion():
    return render([
        "........g.......",
        ".......gg.......",
        ".......g........",
        "......ooo.......",
        ".....oOooo......",
        "....oOoooob.....",
        "...oOooobooo....",
        "..oOoooboooob...",
        "..oOoooboooob...",
        "..ooooobooooo...",
        "..ooooboooooo...",
        "...ooooooooo....",
        "....ooooooo.....",
        ".....ooooo......",
        "......r.r.......",
        ".....r...r......",
    ], mats(o="onion", O=LT("onion"), b=M(P["onion"], 1), g=MD("onion_in"), r=MD("straw")))


@item("lettuce")
def lettuce():
    return render([
        "................",
        "................",
        ".....llllll.....",
        "...llLLlllll....",
        "..llLliiiilll...",
        ".llLliiIiiiill..",
        ".lLliiIiiivill..",
        ".llliiiivviill..",
        "lllliivviiilll..",
        "llllliiiiillll..",
        "lllllllllllllll.",
        ".lllllllvllllll.",
        ".llllllvlllllll.",
        "..lllllvllllll..",
        "....lllllllll...",
        "................",
    ], mats(l="lettuce", L=LT("lettuce"), i=M(P["lettuce_in"]), I=HI("lettuce_in"), v=MD("lettuce_in")))


@item("strawberry")
def strawberry():
    return render([
        "................",
        ".......s........",
        ".....lllsl......",
        "...lllllllll....",
        "..rrllrrrllrr...",
        ".rrRrrrrrrrrrr..",
        ".rRryrrrryrrrr..",
        ".rrrrrryrrrryr..",
        "..ryrrrrrrrrr...",
        "..rrrryrrryrr...",
        "...rrrrrrrrr....",
        "...ryrrryrrr....",
        "....rrrrrrr.....",
        ".....ryrrr......",
        "......rrr.......",
        "................",
    ], mats(r="strawberry", R=HI("strawberry"), y=M(P["seed_y"], 3), l=M(P["leaf"], outline=False),
            s=DK("stem")))


@item("rice")
def rice():
    return render([
        "................",
        "................",
        "................",
        "................",
        "................",
        ".......gg.......",
        ".....gGggg......",
        "....gGgggvgg....",
        "...gGggvggggg...",
        "..gGgggggvgggg..",
        "..ggvgggggggvg..",
        ".gggggggvgggggg.",
        ".ggggvggggggvgg.",
        "..gggggggggggg..",
        "....g.g..g.g....",
        "................",
    ], mats(g="rice", G=HI("rice"), v=M(P["rice"], 1)))


@item("beans")
def beans():
    return render([
        "................",
        "................",
        "...bbb..........",
        "..bBbbb...bbb...",
        "..bbbbb..bBbbb..",
        "...bbb...bbbbb..",
        "..........bbb...",
        ".....bbb........",
        "....bBbbb.......",
        "....bbbbb..bbb..",
        ".....bbb..bBbbb.",
        "..bbb.....bbbbb.",
        ".bBbbb.....bbb..",
        ".bbbbb..........",
        "..bbb...........",
        "................",
    ], mats(b="bean", B=HI("bean")))


# ------------------------------------------------------------------ cocina mexicana

def taco(fill_rows: list[str], m: dict) -> object:
    """Taco de lado: tortilla doblada en U con relleno arriba."""
    grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        fill_rows[0],
        fill_rows[1],
        fill_rows[2],
        ".tTffffffffffft.",
        "tTtffffffffffftt",
        "tTttffffffffttt.",
        "ttTttttttttttt..",
        ".tttttttttttt...",
        "..ttttttttttt...",
        "....ttttttt.....",
        "................",
    ]
    base = mats(t="tortilla", T=LT("tortilla"))
    base.update(m)
    return render(grid, base)


@item("taco_asada")
def taco_asada():
    return taco([
        "....o.g...o.....",
        "..ognggsonggs...",
        ".gmmsmmmgmmmsg..",
    ], {"f": M(P["steak"]), "m": M(P["steak"], outline=False), "o": MD("onion_in"), "n": LT("onion_in"),
        "g": M(P["leaf"], 3), "s": M(P["salsa"], 2)})


@item("chicken_taco")
def chicken_taco():
    return taco([
        "....l.r..l......",
        "..lllrrlllrll...",
        ".lccrcclccrccl..",
    ], {"f": M(P["chicken"]), "c": M(P["chicken"], outline=False), "l": M(P["lettuce"], 3),
        "r": M(P["tomato"], 2)})


@item("tortilla")
def tortilla():
    return render([
        "................",
        "................",
        "................",
        "................",
        "....tttttttt....",
        "..ttTTttttttt...",
        ".tTTtttzttttttt.",
        ".tTttttttttzttt.",
        "ttttzttttttttttt",
        ".ttttttttzttttt.",
        ".tttttttttttttt.",
        "..ttttttttttt...",
        "....tttttttt....",
        "................",
        "................",
        "................",
    ], mats(t="tortilla", T=LT("tortilla"), z=M(P["toast"], 2)))


@item("raw_quesadilla")
def raw_quesadilla():
    return render([
        "................",
        "................",
        "................",
        "................",
        "................",
        "......tttt......",
        "....ttTTtttt....",
        "...tTTtttttttt..",
        "..tTtttttttttt..",
        ".tTtttttttttttt.",
        ".ttttttttttttt..",
        "tccccccccccccc..",
        "ccCcccccccccc...",
        ".cc..cc..ccc....",
        "................",
        "................",
    ], mats(t="dough", T=LT("dough"), c="cheese", C=HI("cheese")))


@item("quesadilla")
def quesadilla():
    return render([
        "................",
        "................",
        "................",
        "................",
        "................",
        "......tttt......",
        "....ttTTtztt....",
        "...tTTttttttzt..",
        "..tTtttztttttt..",
        ".tTttttttttzttt.",
        ".tttzttttttttt..",
        "tccccccccccccc..",
        "ccCcccccccccc...",
        ".cc.c..cc.c.....",
        "..c......c......",
        "................",
    ], mats(t="tortilla", T=LT("tortilla"), z=M(P["toast"], 1), c="cheese", C=HI("cheese")))


@item("raw_tamale")
def raw_tamale():
    return render([
        "................",
        "..........hh....",
        ".........hHhh...",
        "........hHhhh...",
        ".......hHhmmh...",
        "......hHhmmmh...",
        ".....hHhmmmh....",
        "....hHhmmmh.....",
        "...hHhmmmh......",
        "...hhmmmh.......",
        "..hhhhhh........",
        "..hhhhh.........",
        ".hhhh...........",
        ".hh.............",
        "h...............",
        "................",
    ], mats(h="husk", H=LT("husk"), m=M(P["dough"], 3)))


@item("tamale")
def tamale():
    return render([
        "................",
        "..........hh....",
        ".........hHhh...",
        "........hHhhh...",
        ".......hHhddh...",
        "......hHhdDdh...",
        ".....hHhdDdh....",
        "....hHhdDdh.....",
        "...hHhdddh......",
        "...hhdddh.......",
        "..hhhhhh........",
        "..hhhhh.........",
        ".hhhh...........",
        ".hh.............",
        "h...............",
        "................",
    ], mats(h="husk_dry", H=LT("husk_dry"), d=M(P["dough"], 2), D=M(P["steak"], 2)))


@item("corn_husk")
def corn_husk():
    return render([
        "................",
        "...........h....",
        "..........hh....",
        ".........hHh....",
        "........hHhh....",
        ".......hHhvh....",
        "......hHhvh.....",
        ".....hHhvhh.....",
        "....hHhvhh......",
        "...hHhvhh.......",
        "...hhvhh........",
        "..hhhhh.........",
        "..hhhh..........",
        ".hhh............",
        ".h..............",
        "................",
    ], mats(h="husk", H=LT("husk"), v=DK("husk")))


@item("corn_kernels")
def corn_kernels():
    return render([
        "................",
        "................",
        "...kk.....kk....",
        "..kKkk...kKkk...",
        "..kkkk...kkkk...",
        "...kk.....kk....",
        "......kk........",
        ".....kKkk...kk..",
        ".....kkkk..kKkk.",
        "......kk...kkkk.",
        "..kk........kk..",
        ".kKkk...kk......",
        ".kkkk..kKkk.....",
        "..kk...kkkk.....",
        "........kk......",
        "................",
    ], mats(k="corn", K=HI("corn")))


@item("corn_dough")
def corn_dough():
    return render([
        "................",
        "................",
        "................",
        "................",
        "......dddd......",
        "....ddDDdddd....",
        "...dDDdddddddd..",
        "..dDdddddddddd..",
        "..ddddddddddddd.",
        ".dddddddkddddddd",
        ".ddkdddddddddddd",
        ".dddddddddddkdd.",
        "..ddddddddddddd.",
        "...ddddddddddd..",
        ".....ddddddd....",
        "................",
    ], mats(d="dough", D=HI("dough"), k=M(P["corn"], 2)))


@item("flour_dough")
def flour_dough():
    return render([
        "................",
        "................",
        "................",
        "................",
        "......dddd......",
        "....ddDDdddd....",
        "...dDDdddddddd..",
        "..dDdddddddddd..",
        "..ddddddddddddd.",
        ".ddddddddddddddd",
        ".ddddddddddddddd",
        ".dddddddddddddd.",
        "..ddddddddddddd.",
        "...ddddddddddd..",
        ".....ddddddd....",
        "................",
    ], mats(d="dough_white", D=HI("dough_white")))


@item("cheese")
def cheese():
    return render([
        "................",
        "................",
        "................",
        "...........cc...",
        ".........cCCcc..",
        ".......cCCcccc..",
        ".....cCCcccocc..",
        "...cCCcccccccc..",
        ".cCCccocccccccc.",
        ".cccccccccccocc.",
        ".ddddcccccccccc.",
        ".dddddddddcccc..",
        ".dddddoddddddc..",
        ".ddddddddddddd..",
        "..ddddddddddd...",
        "................",
    ], mats(c="cheese", C=HI("cheese"), d=M(P["cheese"]), o=M(P["cheese"], 1)))


@item("chopped_steak")
def chopped_steak():
    return render([
        "................",
        "................",
        "..TTTT...TTTT...",
        "..mmmm...mmmm...",
        "..mmfm...mmmm...",
        "..mmmm...mfmm...",
        "......TTTT......",
        "......mmmm......",
        "..TTTTmfmm.TTTT.",
        "..mmmmmmmm.mmmm.",
        "..mfmm.....mmmf.",
        "..mmmm.....mmmm.",
        "....TTTT........",
        "....mmmm........",
        "....mmfm........",
        "....mmmm........",
    ], mats(m="steak", T=M(P["steak"], 3), f=M(P["pork"], 3)))


# ------------------------------------------------------------------ semillas

def seed_scatter(m: dict, shape: str = "o") -> object:
    """Puñado de semillas al centro, como las semillas vanilla."""
    if shape == "o":
        grid = [
            "................",
            "................",
            "................",
            "......aa........",
            ".....aAaa..aa...",
            ".....aaaa.aAaa..",
            "......aa..aaaa..",
            "...aa......aa...",
            "..aAaa..aa......",
            "..aaaa.aAaa.....",
            "...aa..aaaa.....",
            "........aa..aa..",
            "....aa.....aAaa.",
            "...aAaa....aaaa.",
            "...aaaa.....aa..",
            "....aa..........",
        ]
    else:
        grid = [
            "................",
            "................",
            "................",
            ".......aa.......",
            "......aAa...aa..",
            "......aa...aAa..",
            ".....aa....aa...",
            "..aa......aa....",
            ".aAa...aa.......",
            ".aa...aAa.......",
            "aa....aa....aa..",
            "......a....aAa..",
            "...aa......aa...",
            "..aAa.....aa....",
            "..aa............",
            ".aa.............",
        ]
    return render(grid, m)


@item("tomato_seeds")
def tomato_seeds():
    return seed_scatter(mats(a="tomato_seed", A=HI("tomato_seed")), "o")


@item("chili_seeds")
def chili_seeds():
    return seed_scatter(mats(a="chili_seed", A=HI("chili_seed")), "o")


@item("lettuce_seeds")
def lettuce_seeds():
    return seed_scatter(mats(a="lettuce_seed", A=HI("lettuce_seed")), "l")


@item("rice_seeds")
def rice_seeds():
    return seed_scatter(mats(a="rice_seed", A=HI("rice_seed")), "l")


# ------------------------------------------------------------------ tazones

BOWL_BODY = [
    "bbbbbbbbbbbbbbbb",
    ".bbbbbbbbbbbbbb.",
    ".bbbbbbbbbbbbbb.",
    "..bbbbbbbbbbbb..",
    "...bbbbbbbbbb...",
    ".....bbbbbb.....",
]


def bowl(top: list[str], m: dict) -> object:
    """top: 9 filas (0-8). La fila 8 es la superficie dentro del borde (columnas 1-14)."""
    assert len(top) == 9
    rows = top[:8] + ["b" + top[8][1:15] + "b"] + BOWL_BODY + ["................"]
    rows = rows[:16]
    base = mats(b="bowl")
    base.update(m)
    return render(rows, base)


@item("cooked_rice")
def cooked_rice():
    return bowl([
        "................",
        "................",
        "................",
        "................",
        "......rrrr......",
        "....rRrrrvrr....",
        "...rRrrvrrrrr...",
        "..rrrrrrrrrvrr..",
        ".rrrvrrrrrrrrrr.",
    ], {"r": M(P["rice"]), "R": HI("rice"), "v": M(P["rice"], 1)})


@item("cooked_beans")
def cooked_beans():
    return bowl([
        "................",
        "................",
        "................",
        "................",
        "................",
        "......jjjj......",
        "....jJjjkjjj....",
        "..jjJjkjjjkjjj..",
        ".jjkjjjjjkjjjjj.",
    ], {"j": M(P["beans_cooked"]), "J": LT("beans_cooked"), "k": HI("beans_cooked")})


@item("rice_and_beans")
def rice_and_beans():
    return bowl([
        "................",
        "................",
        "................",
        "................",
        "......rrjj......",
        "....rRrrjjJj....",
        "...rRrrvjJjjj...",
        "..rrrrrrjjjkjj..",
        ".rrrvrrrjjjjjjj.",
    ], {"r": M(P["rice"]), "R": HI("rice"), "v": M(P["rice"], 1),
        "j": M(P["beans_cooked"]), "J": LT("beans_cooked"), "k": HI("beans_cooked")})


@item("chicken_rice")
def chicken_rice():
    return bowl([
        "................",
        "................",
        "................",
        "................",
        "......yyyy......",
        "....yYcCyypy....",
        "...yYyccyyyCcy..",
        "..yyyyyypyyccy..",
        ".yyCcyyyyyyyyyy.",
    ], {"y": M(P["corn"], 3), "Y": HI("corn"), "p": M(P["chili_green"], 3), "c": M(P["chicken"], 2),
        "C": M(P["chicken"], 3)})


@item("red_salsa")
def red_salsa():
    return bowl([
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".sSSssgsssosss..",
        ".ssgsssssgssssg.",
    ], {"s": M(P["salsa"], 2), "S": M(P["salsa"], 3), "g": M(P["chili_green"], 3), "o": MD("onion_in")})


@item("tomato_soup")
def tomato_soup():
    return bowl([
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".sSSsssssssssss.",
        ".ssssswsssgssss.",
    ], {"s": M(P["soup_tomato"], 2), "S": M(P["soup_tomato"], 3), "w": LT("cream"), "g": M(P["leaf"], 3)})


@item("pozole")
def pozole():
    return bowl([
        "................",
        "................",
        "................",
        "................",
        "................",
        "......g...g.....",
        "....gg.l.ggr....",
        ".sSShsssmhsshss.",
        ".shsssmhssshsss.",
    ], {"s": M(P["pozole"], 2), "S": M(P["pozole"], 3), "h": LT("popcorn"), "m": M(P["pork"], 3),
        "g": M(P["lettuce"], 3), "l": M(P["lettuce"], 2), "r": M(P["tomato"], 3)})


@item("salad")
def salad():
    return bowl([
        "................",
        "................",
        "................",
        ".....l...L......",
        "...lLl.llLl.l...",
        "..lLlrRlLllLl...",
        "..lllrrloolLll..",
        ".lLllllllolrRll.",
        ".llooolllllrrll.",
    ], {"l": M(P["lettuce"], 2), "L": M(P["lettuce"], 3), "r": M(P["tomato"], 2), "R": M(P["tomato"], 3),
        "o": MD("onion")})


@item("raw_popcorn")
def raw_popcorn():
    return bowl([
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "......k.k.......",
        "...kK.kKk.kk....",
        ".kkKkkkkkkKkkkk.",
    ], {"k": M(P["corn"], 2), "K": HI("corn")})


@item("popcorn")
def popcorn():
    return bowl([
        "................",
        "......pp........",
        ".....pPpp.pp....",
        "...pp.ppppPpp...",
        "..pPppp.pkpppp..",
        "..pppkppppppp...",
        ".ppPpppppppppkp.",
        ".pppppkpPpppppp.",
        ".ppppppppppkppp.",
    ], {"p": M(P["popcorn"], outline=False), "P": HI("popcorn"), "k": M(P["corn"], 3)})


# ------------------------------------------------------------------ chiles rellenos

@item("raw_stuffed_chili")
def raw_stuffed_chili():
    return render([
        "................",
        "................",
        "................",
        "...........ss...",
        "..........sl....",
        "...ggggggglll...",
        "..gGGGgggggggg..",
        ".gGgccccccccggg.",
        ".ggcCcccccccccg.",
        ".gggcccccccccg..",
        "..gggggggggggg..",
        "...gggggggggg...",
        ".....gggggg.....",
        "................",
        "................",
        "................",
    ], mats(g="chili_green", G=LT("chili_green"), c=M(P["cheese"], 3), C=HI("cheese"),
            l=M(P["leaf_dark"], outline=False), s=DK("leaf_dark")))


@item("stuffed_chili")
def stuffed_chili():
    return render([
        "................",
        "................",
        "................",
        "...........ss...",
        "..........sl....",
        "...eeeeeeelll...",
        "..eEEEeeeeeeee..",
        ".eEeeeeekeeeeee.",
        ".eeeekeeeeeekee.",
        ".eeeeeeeekeeeee.",
        "rreeeeeeeeeeeerr",
        "rrRreeeeeeeerrrr",
        ".rrrrrrrrrrrrrr.",
        "..rrrrrrrrrrrr..",
        "................",
        "................",
    ], mats(e="egg", E=HI("egg"), k=M(P["toast"], 3), l=M(P["leaf_dark"], outline=False), s=DK("leaf_dark"),
            r="salsa", R=HI("salsa")))


# ------------------------------------------------------------------ pizza# ------------------------------------------------------------------ pizza y panes

@item("raw_pizza")
def raw_pizza():
    return render([
        "................",
        "................",
        "................",
        ".....dddddd.....",
        "...ddsssssddd...",
        "..dsssccsssssd..",
        ".dssccsssmsccsd.",
        ".dsscsssssscssd.",
        ".dssssmssccsssd.",
        ".dsccsssscssmsd.",
        ".dssssccsssssd..",
        "..dssssssccsd...",
        "...ddsssssddd...",
        ".....dddddd.....",
        "................",
        "................",
    ], mats(d="dough_white", s=M(P["soup_tomato"], 2), c=M(P["cheese"], 4), m=M(P["onion"], 3)))


@item("pizza")
def pizza():
    return render([
        "................",
        "................",
        "................",
        ".....dddddd.....",
        "...dDDcccccddd..",
        "..dDcccsccccccd.",
        ".dDccpcccccpcccd",
        ".dccccccpcccscd.",
        ".dcscccccccccccd",
        ".dccccpccsccpccd",
        ".dcccccccccccd..",
        "..dccsccpccccd..",
        "...ddcccccddd...",
        ".....dddddd.....",
        "................",
        "................",
    ], mats(d="bread", D=LT("bread"), c=M(P["cheese"], 3), s=M(P["soup_tomato"], 3), p=M(P["salsa"], 2)))


@item("burger")
def burger():
    return render([
        "................",
        "................",
        "....bbbbbbbb....",
        "..bbBBbwbbbbbb..",
        ".bBBbbbbbbwbbbb.",
        ".bbbwbbbbbbbbbb.",
        ".llllllllllllll.",
        "llcclcclllcccllc",
        ".tttttttttttttt.",
        ".mmmmmmmmmmmmmm.",
        ".mmmmmmmmmmmmmm.",
        ".mmmmmmmmmmmmmm.",
        ".uuuuuuuuuuuuuu.",
        ".uuuuuuuuuuuuuu.",
        "..uuuuuuuuuuuu..",
        "................",
    ], mats(b="bun", B=LT("bun"), w=HI("cream"), l=M(P["lettuce"], 3), c=M(P["cheese"], 3),
            t=M(P["tomato"], 3), m="steak", u="bun"))


@item("chicken_sandwich")
def chicken_sandwich():
    return render([
        "................",
        "................",
        "................",
        "...bbbbbbbbbb...",
        "..bBBBbbbbbbbb..",
        "..bbbbbbbbbbbb..",
        "..bbbbbbbbbbbb..",
        ".llllllllllllll.",
        "..cccccccccccc..",
        "..cccccccccccc..",
        ".llllllllllllll.",
        "..bbbbbbbbbbbb..",
        "..bbbbbbbbbbbb..",
        "..bbbbbbbbbbbb..",
        "...bbbbbbbbbb...",
        "................",
    ], mats(b="bread", B=LT("bread"), l=M(P["lettuce"], 3), c="chicken"))


@item("strawberry_jam")
def strawberry_jam():
    return render([
        "................",
        "......kkkk......",
        "......kKkk......",
        ".......gg.......",
        ".......gg.......",
        "......gggg......",
        ".....gjjjjg.....",
        "....gJjjjjjg....",
        "...gJjjjjjjjg...",
        "...gjjjjjjjjg...",
        "...gjjjjjjjjg...",
        "...gjjjjjjjjg...",
        "...gjjjjjjjjg...",
        "....gjjjjjjg....",
        ".....gggggg.....",
        "................",
    ], mats(g=M(P["glass"], 3), k="cork", K=LT("cork"), j="jam", J=HI("jam")))


@item("strawberry_water")
def strawberry_water():
    return render([
        "................",
        "......kkkk......",
        "......kKkk......",
        ".......gg.......",
        ".......gg.......",
        "......gggg......",
        ".....gwwwwg.....",
        "....gWwwwwwg....",
        "...gWwwrwwwwg...",
        "...gwwwwwwrwg...",
        "...gwrwwwwwwg...",
        "...gwwwwwrwwg...",
        "...gwwwwwwwwg...",
        "....gwwwwwwg....",
        ".....gggggg.....",
        "................",
    ], mats(g=M(P["glass"], 3), k="cork", K=LT("cork"), w="pink_drink", W=HI("pink_drink"),
            r=M(P["strawberry"], 2)))


@item("jam_bread")
def jam_bread():
    return render([
        "................",
        "................",
        "...tttt..tttt...",
        "..ttttttttttttt.",
        ".tttttttttttttt.",
        ".ttjjjjjjjjjjtt.",
        ".ttjJJjjjjjjjtt.",
        ".ttjJjjjjjjjjtt.",
        "..tjjjjjjjjjjt..",
        "..tjjjjjjjjjjt..",
        "..tjjjjjjjjjjt..",
        "..tjjjjjjjjjjt..",
        "..tttttttttttt..",
        "..tttttttttttt..",
        "...tttttttttt...",
        "................",
    ], mats(t="toast", j=M(P["jam"], outline=False), J=HI("jam")))


@item("strawberry_cake")
def strawberry_cake():
    return render([
        "................",
        "................",
        "....s.....s.....",
        "...sSs...sSs....",
        "...ccccccccccc..",
        "..cCCcccccccccc.",
        "..cccccccccccc..",
        "..ckckcckcckck..",
        "..dddddddddddd..",
        "..dDdddddddddd..",
        "..pppppppppppp..",
        "..dddddddddddd..",
        "..dddddddddddd..",
        "..dddddddddddd..",
        "................",
        "................",
    ], mats(c="cream", C=HI("cream"), k=M(P["strawberry"], 2), s="strawberry", S=HI("strawberry"),
            d="cake", D=LT("cake"), p=M(P["pink"], 2)))


# ------------------------------------------------------------------ japonesa

@item("onigiri")
def onigiri():
    return render([
        "................",
        "................",
        ".......rr.......",
        "......rRrr......",
        ".....rRrrrr.....",
        ".....rRrvrr.....",
        "....rRrrrrrr....",
        "....rrrrrvrr....",
        "...rrvrrrrrrr...",
        "...rrrrrrrrrr...",
        "..rrrrnnnnrrrr..",
        "..rrrnnnnnnrrr..",
        ".rrrrnnnnnnrrrr.",
        ".rrrrnnnnnnrrrr.",
        "..rrrnnnnnnrrr..",
        "................",
    ], mats(r="rice", R=HI("rice"), v=M(P["rice"], 1), n=M(P["nori"], outline=False)))


@item("sushi")
def sushi():
    return render([
        "................",
        "................",
        "................",
        "................",
        "...nnnnnnnnnn...",
        "..nnrrrrrrrrnn..",
        ".nnrrvrrrrrvrnn.",
        ".nrrrsssssrrrrn.",
        ".nrrsSssssssrrn.",
        ".nrrsssssssrvrn.",
        ".nnrrssssrrrrnn.",
        "..nnrrrrrvrrnn..",
        "...nnnnnnnnnn...",
        "....nnnnnnnn....",
        "................",
        "................",
    ], mats(n="nori", r=M(P["rice"], 3), v=M(P["rice"], 1), s=M(P["salmon"], 2), S=HI("salmon")))
