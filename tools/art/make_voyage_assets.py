"""Textures and models of the long-voyage content: the water recycler, the power panel and their items (later
sections add the rest of the voyage gear).

    python3 tools/art/make_voyage_assets.py
"""
import math
import random

from PIL import Image

from make_textures import OUTLINE, bevel, grid, hexc, metal_base, mix, rivet, save, shade
from make_models import ASSETS, NS, box, facing_blockstate, item_from_block, model, write

FACINGS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def item(name, rows, palette, handheld=False):
    save(grid(rows, palette), "item/" + name)
    parent = "minecraft:item/handheld" if handheld else "minecraft:item/generated"
    write(ASSETS / f"models/item/{name}.json", {"parent": parent, "textures": {"layer0": NS + "item/" + name}})
    write(ASSETS / f"items/{name}.json", {"model": {"type": "minecraft:model", "model": NS + "item/" + name}})


def level_blockstate(name):
    variants = {}
    for level in range(9):
        for f, y in FACINGS:
            v = {"model": NS + f"block/{name}"}
            if y:
                v["y"] = y
            variants[f"facing={f},level={level}"] = v
    write(ASSETS / f"blockstates/{name}.json", {"variants": variants})
    item_from_block(name, f"block/{name}")


def water_recycler():
    # Front: a pale casing with two sight tubes (clean blue, grey brine) and a membrane cassette slot.
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = shade(hexc("c8ccc9"), 0.94 + 0.06 * ((x * 3 + y) % 4) / 3)
    for y in range(2, 12):
        for x in (3, 4):
            px[x, y] = mix(hexc("2f7fd0"), hexc("9fe0ff"), (y - 2) / 10)
        for x in (7, 8):
            px[x, y] = mix(hexc("6b6f5e"), hexc("a5a88f"), (y - 2) / 10)
    for x in range(2, 6):
        px[x, 1] = px[x, 12] = hexc("3a3f44")
    for x in range(6, 10):
        px[x, 1] = px[x, 12] = hexc("3a3f44")
    for y in range(3, 11):
        for x in range(11, 14):
            px[x, y] = hexc("e9e4d4") if (y % 2) else hexc("b9b4a4")
    px[12, 13] = hexc("5dfa98")
    px[11, 13] = hexc("1e1f21")
    bevel(img, 0, 0, 15, 15)
    save(img, "block/water_recycler")
    side = metal_base(741, light=3)
    p = side.load()
    for y in range(16):
        for x in range(16):
            p[x, y] = mix(p[x, y], hexc("dfe3e0"), 0.45)
    for y in (5, 10):
        for x in range(16):
            p[x, y] = hexc("5c7a8c")
    bevel(side, 0, 0, 15, 15)
    save(side, "block/water_recycler_side")
    t = {"particle": "block/water_recycler_side", "front": "block/water_recycler", "side": "block/water_recycler_side",
         "top": "block/reactor_side"}
    model("block/water_recycler", t, [
        box((1, 0, 2), (15, 15, 14), {"north": "front", "south": "side", "east": "side", "west": "side",
                                      "up": "top", "down": "top"}),
        box((5, 15, 6), (11, 16, 10), "top"),
    ])
    level_blockstate("water_recycler")


def power_panel():
    # A tall rack: four slider channels with coloured caps (engine orange, shield blue, life green, lab violet).
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = shade(hexc("2b2f33"), 0.9 + 0.1 * ((x + 2 * y) % 3) / 2)
    caps = [hexc("ff9a3c"), hexc("5aa8ff"), hexc("5dfa98"), hexc("c08aff")]
    for i, cap in enumerate(caps):
        x = 2 + i * 3
        for y in range(3, 14):
            px[x, y] = hexc("101214")
            px[x + 1, y] = hexc("1a1d20")
        level = [6, 9, 6, 11][i]
        px[x, level] = px[x + 1, level] = cap
        px[x, level + 1] = px[x + 1, level + 1] = shade(cap, 0.7)
        px[x, 1] = px[x + 1, 1] = shade(cap, 0.85)
    for x in range(1, 15):
        px[x, 15] = hexc("d9a521") if x % 4 < 2 else hexc("1e1f21")
    bevel(img, 0, 0, 15, 15, hi=1.3, lo=0.6)
    save(img, "block/power_panel")
    t = {"particle": "block/reactor_side", "front": "block/power_panel", "side": "block/reactor_side"}
    model("block/power_panel", t, [
        box((1, 0, 4), (15, 16, 16), {"north": "front", "south": "side", "east": "side", "west": "side",
                                      "up": "side", "down": "side"}),
    ])
    facing_blockstate("power_panel", "block/power_panel")
    item_from_block("power_panel", "block/power_panel")


def items():
    o = OUTLINE
    item("recycler_membrane", [
        "................",
        "....oooooooo....",
        "...oBBBBBBBBo...",
        "..oBwwwwwwwwBo..",
        "..oBwWwWwWwwBo..",
        "..oBwwwwwwwwBo..",
        "..oBwWwWwWwwBo..",
        "..oBwwwwwwwwBo..",
        "..oBwWwWwWwwBo..",
        "..oBwwwwwwwwBo..",
        "..oBwWwWwWwwBo..",
        "..oBwwwwwwwwBo..",
        "...oBBBBBBBBo...",
        "....oooooooo....",
        "................",
        "................",
    ], {"o": o, "B": hexc("3f76a8"), "w": hexc("e7eef2"), "W": hexc("9fc4d8")})


def flyby_items():
    o = OUTLINE
    item("corona_sampler", [
        "................",
        "......oooo......",
        ".....oGGGGo.....",
        "....oGgggggo....",
        "....oGgYYggo....",
        "....oGgggggo....",
        ".....oGGGGo.....",
        "......oMMo......",
        "......oMMo......",
        ".....oMWWMo.....",
        "....oMWWWWMo....",
        "....oMWDDWMo....",
        "....oMWWWWMo....",
        ".....oMMMMo.....",
        "......oooo......",
        "................",
    ], {"o": o, "G": hexc("d9a521"), "g": hexc("3a2a10"), "Y": hexc("ffe08a"), "M": hexc("8d959c"),
        "W": hexc("e9ecea"), "D": hexc("c5382a")})
    item("solar_plasma_crystal", [
        "................",
        ".......oo.......",
        "......oYYo......",
        ".....oYWYYo.....",
        ".....oYWOYo.....",
        "....oYYOOOYo....",
        "....oYWOROYo....",
        "...oYYOORROYo...",
        "...oYOORRROYo...",
        "....oYORROYo....",
        "....oYOOROYo....",
        ".....oYOOYo.....",
        ".....oYYOYo.....",
        "......oYYo......",
        ".......oo.......",
        "................",
    ], {"o": hexc("5a2a08"), "Y": hexc("ffd34a"), "W": hexc("fffbe0"), "O": hexc("ff9a2c"), "R": hexc("e8461e")})


def vent_drone():
    o = OUTLINE
    item("vent_drone", [
        "................",
        "................",
        "..oo........oo..",
        ".oPPo......oPPo.",
        "..ooo.oooo.ooo..",
        "....ooMMMMoo....",
        "...oMMMMMMMMo...",
        "..oMMLLMMRRMMo..",
        "..oMMLLMMRRMMo..",
        "...oMMMMMMMMo...",
        "....oGGGGGGo....",
        "...oGo.oo.oGo...",
        "..oPPo....oPPo..",
        "...oo......oo...",
        "................",
        "................",
    ], {"o": o, "P": hexc("4a5056"), "M": hexc("c8cdd0"), "L": hexc("5dfa98"), "R": hexc("ff5a3c"),
        "G": hexc("6a7076")})


def return_collar():
    """A docking collar seen from inside: a hull plate with a round hatch, a green lamp ring and a handle."""
    img = metal_base(7171)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 5.2:
                px[x, y] = shade(hexc("5c646b"), 0.9 + 0.1 * math.sin(x + y))
            elif d < 6.4:
                px[x, y] = hexc("3a4046")
            elif d < 7.2 and (x * 3 + y) % 4 == 0:
                px[x, y] = hexc("5dfa98")
    for x in range(5, 11):
        px[x, 7] = hexc("e6e2d6")
        px[x, 8] = hexc("a8a49a")
    save(img, "block/return_collar")
    write(ASSETS / "models/block/return_collar.json", {"parent": "minecraft:block/cube_all",
                                                       "textures": {"all": NS + "block/return_collar"}})
    write(ASSETS / "blockstates/return_collar.json", {"variants": {"": {"model": NS + "block/return_collar"}}})
    item_from_block("return_collar", "block/return_collar")


def exercise_machines():
    """The treadmill (belt, side rails, harness posts and a console) and the resistance rig (frame, weight stack,
    cables, a padded seat)."""
    belt = Image.new("RGBA", (16, 16))
    px = belt.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = shade(hexc("26282b"), 0.85 + 0.15 * ((y % 3) == 0))
    for y in range(16):
        px[0, y] = px[15, y] = hexc("8d959c")
        px[1, y] = px[14, y] = hexc("5c646b")
    save(belt, "block/treadmill_belt")
    frame = metal_base(9191, light=2)
    f = frame.load()
    for x in range(16):
        f[x, 0] = hexc("d9a521") if x % 4 < 2 else hexc("1e1f21")
    bevel(frame, 0, 0, 15, 15)
    save(frame, "block/exercise_frame")
    console = Image.new("RGBA", (16, 16))
    c = console.load()
    for y in range(16):
        for x in range(16):
            c[x, y] = shade(hexc("2b2f33"), 0.92 + 0.08 * ((x + y) % 2))
    for y in range(3, 9):
        for x in range(3, 13):
            c[x, y] = mix(hexc("0e2a22"), hexc("1f5a44"), (y - 3) / 6)
    for x in range(4, 12):
        c[x, 7 - (x * 7 % 4) // 2] = hexc("5dfa98")
    for i, col in enumerate(("ff5a3c", "f2b233", "5dfa98")):
        c[4 + i * 3, 11] = c[5 + i * 3, 11] = hexc(col)
    bevel(console, 0, 0, 15, 15, hi=1.3, lo=0.6)
    save(console, "block/treadmill_console")
    t = {"particle": "block/exercise_frame", "belt": "block/treadmill_belt", "frame": "block/exercise_frame",
         "console": "block/treadmill_console"}
    model("block/treadmill", t, [
        box((1, 0, 0), (15, 3, 16), "frame"),
        box((2, 3, 1), (14, 4, 15), {"up": "belt", "north": "frame", "south": "frame", "east": "frame",
                                     "west": "frame", "down": "frame"}),
        box((1, 3, 0), (2, 13, 2), "frame"),
        box((14, 3, 0), (15, 13, 2), "frame"),
        box((1, 12, 2), (2, 13, 10), "frame"),
        box((14, 12, 2), (15, 13, 10), "frame"),
        box((2, 11, 0), (14, 16, 2), {"south": "console", "north": "frame", "east": "frame", "west": "frame",
                                      "up": "frame", "down": "frame"}),
    ])
    facing_blockstate("treadmill", "block/treadmill")
    item_from_block("treadmill", "block/treadmill")

    stack = Image.new("RGBA", (16, 16))
    st = stack.load()
    for y in range(16):
        for x in range(16):
            st[x, y] = shade(hexc("3a3f44"), 1.0 if y % 3 else 0.6)
            if x in (7, 8):
                st[x, y] = hexc("c8cdd0")
    for y in range(16):
        st[0, y] = st[15, y] = hexc("1e1f21")
    save(stack, "block/exercise_weights")
    pad = Image.new("RGBA", (16, 16))
    pd = pad.load()
    for y in range(16):
        for x in range(16):
            pd[x, y] = shade(hexc("2a4a6a"), 0.85 + 0.15 * ((x // 4 + y // 4) % 2))
    save(pad, "block/exercise_pad")
    t = {"particle": "block/exercise_frame", "frame": "block/exercise_frame", "weights": "block/exercise_weights",
         "pad": "block/exercise_pad"}
    model("block/exercise_rig", t, [
        box((1, 0, 2), (15, 1, 14), "frame"),
        box((1, 1, 11), (3, 16, 14), "frame"),
        box((13, 1, 11), (15, 16, 14), "frame"),
        box((1, 15, 11), (15, 16, 14), "frame"),
        box((4, 1, 12), (12, 9, 14), "weights"),
        box((7.5, 9, 12.5), (8.5, 15, 13.5), "frame"),
        box((4, 4, 3), (12, 6, 10), "pad"),
        box((5, 6, 9), (11, 14, 10), "pad"),
        box((2, 10, 3), (14, 11, 4), "frame"),
    ])
    facing_blockstate("exercise_rig", "block/exercise_rig")
    item_from_block("exercise_rig", "block/exercise_rig")


if __name__ == "__main__":
    exercise_machines()
    water_recycler()
    power_panel()
    items()
    flyby_items()
    return_collar()
    vent_drone()
    print("voyage assets written")
