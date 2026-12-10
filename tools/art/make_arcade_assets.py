"""The arcade cabinet (a facing block with a screen and a lit marquee), its parts and the three cartridges.

    python3 tools/art/make_arcade_assets.py
"""
from PIL import Image

from make_textures import OUTLINE, bevel, hexc, metal_base, mix, save, shade
from make_models import box, facing_blockstate, item_from_block, model
from make_voyage_assets import item


def cartridge(name, label, accent, art):
    """A grey cartridge with a coloured label; art: (x, y) pixels drawn on the label in white."""
    o = OUTLINE
    rows = [
        "................",
        "...oooooooooo...",
        "..oggggggggggo..",
        "..ogLLLLLLLLgo..",
        "..ogLLLLLLLLgo..",
        "..ogLLLLLLLLgo..",
        "..ogLLLLLLLLgo..",
        "..ogLLLLLLLLgo..",
        "..ogLLLLLLLLgo..",
        "..oggggggggggo..",
        "..ogddddddddgo..",
        "..oggggggggggo..",
        "..ogkgkgkgkggo..",
        "...oooooooooo...",
        "................",
        "................",
    ]
    grid_rows = [list(r) for r in rows]
    for x, y in art:
        grid_rows[3 + y][4 + x] = "w"
    item(name, ["".join(r) for r in grid_rows], {"o": o, "g": hexc("8d959c"), "d": hexc("5c646b"),
                                                 "k": hexc("d9a521"), "L": hexc(accent), "w": hexc("f4f1e8")})


def cabinet():
    side = metal_base(4242, light=1)
    p = side.load()
    for y in range(16):
        for x in range(16):
            p[x, y] = mix(p[x, y], hexc("1c2a4a"), 0.7)
    for y in range(16):
        p[0, y] = p[15, y] = hexc("d9a521") if y % 3 else hexc("ff5a3c")
    bevel(side, 0, 0, 15, 15)
    save(side, "block/arcade_side")
    front = Image.new("RGBA", (16, 16))
    f = front.load()
    for y in range(16):
        for x in range(16):
            f[x, y] = shade(hexc("1c2a4a"), 0.9 + 0.1 * ((x + y) % 2))
    # Marquee.
    for x in range(1, 15):
        for y in range(1, 4):
            f[x, y] = mix(hexc("ff5a3c"), hexc("f2b233"), x / 14)
    for x in (3, 5, 7, 9, 11):
        f[x, 2] = hexc("fff4d0")
    # Screen with a starfield and a little ship.
    for y in range(5, 12):
        for x in range(2, 14):
            f[x, y] = hexc("05070c")
    for x, y in ((3, 6), (8, 7), (12, 6), (5, 10), (11, 10), (10, 8)):
        f[x, y] = hexc("9fc4d8")
    f[6, 8] = f[7, 8] = hexc("5dfa98")
    f[7, 9] = hexc("5dfa98")
    # Control deck: stick and buttons.
    for x in range(1, 15):
        f[x, 13] = hexc("2b2f33")
        f[x, 14] = hexc("3a3f44")
    f[4, 12] = hexc("e6e2d6")
    f[4, 13] = hexc("ff5a3c")
    f[9, 13] = hexc("5dfa98")
    f[11, 13] = hexc("5db8fa")
    bevel(front, 0, 0, 15, 15, hi=1.2, lo=0.7)
    save(front, "block/arcade_front")
    t = {"particle": "block/arcade_side", "front": "block/arcade_front", "side": "block/arcade_side"}
    model("block/arcade_cabinet", t, [
        box((2, 0, 3), (14, 16, 15), {"north": "front", "south": "side", "east": "side", "west": "side",
                                      "up": "side", "down": "side"}),
        box((2, 6, 1), (14, 7, 3), "side"),
    ])
    facing_blockstate("arcade_cabinet", "block/arcade_cabinet")
    item_from_block("arcade_cabinet", "block/arcade_cabinet")


def parts():
    o = OUTLINE
    item("arcade_joystick", [
        "................",
        "......ooo.......",
        ".....oRRRo......",
        ".....oRrRo......",
        ".....oRRRo......",
        "......oso.......",
        "......oso.......",
        "......oso.......",
        "......oso.......",
        "...ooooooooo....",
        "..oBBBBBBBBBo...",
        "..oBbbbbbbbBo...",
        "..oBBBBBBBBBo...",
        "...ooooooooo....",
        "................",
        "................",
    ], {"o": o, "R": hexc("ff5a3c"), "r": hexc("ffb0a0"), "s": hexc("c8cdd0"), "B": hexc("2b2f33"),
        "b": hexc("1a1d20")})
    item("crt_screen", [
        "................",
        ".oooooooooooooo.",
        ".oggggggggggggo.",
        ".ogSSSSSSSSSSgo.",
        ".ogSsSSSSSSsSgo.",
        ".ogSSSSSSSSSSgo.",
        ".ogSSSSsSSSSSgo.",
        ".ogSSSSSSSSSSgo.",
        ".ogSSsSSSSSSSgo.",
        ".ogSSSSSSSsSSgo.",
        ".oggggggggggggo.",
        ".oggggggggdkggo.",
        ".oooooooooooooo.",
        "................",
        "................",
        "................",
    ], {"o": o, "g": hexc("6a6f74"), "S": hexc("1f3a2e"), "s": hexc("5dfa98"), "d": hexc("ff5a3c"),
        "k": hexc("5dfa98")})


if __name__ == "__main__":
    cabinet()
    parts()
    # Pályafutár: an orbit and a ship. Roncsfutó: girders and a runner. Burokfoltozó: a patched crack.
    cartridge("cartridge_orbit_courier", "orbit", "3f76a8",
              [(1, 1), (2, 0), (3, 0), (4, 0), (5, 1), (6, 2), (5, 3), (4, 4), (3, 4), (2, 4), (1, 3), (0, 2),
               (3, 2), (6, 0)])
    cartridge("cartridge_wreck_runner", "wreck", "b0601c",
              [(0, 0), (0, 1), (0, 2), (7, 3), (7, 4), (7, 5), (6, 3), (3, 2), (3, 3), (4, 3), (2, 4), (4, 4),
               (1, 5), (5, 5)])
    cartridge("cartridge_hull_patcher", "hull", "6a2a8a",
              [(1, 0), (2, 1), (3, 1), (3, 2), (4, 3), (5, 3), (6, 4), (2, 3), (3, 3), (4, 2), (2, 2), (4, 4),
               (3, 4), (6, 5)])
    print("arcade assets written")
