"""The codex (the book every player carries in a slot of its own) and the backpack: item textures, models, the
inventory's slot frame and the empty backpack slot's icon, and the backpack's recipe.

    python3 tools/art/make_gear_assets.py
"""
import json
from pathlib import Path

from PIL import Image

from make_textures import TEX, hexc, mix, save, shade
from make_models import ASSETS, NS, write

ROOT = Path(__file__).resolve().parents[2]
OUT = (40, 24, 20, 255)


def codex():
    """A thick leather-bound book: brass corners, a glowing teal orbit on the cover, page edges on the right."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    leather = [hexc("3b2417"), hexc("4f3020"), hexc("633d27"), hexc("774a2f")]
    for y in range(2, 15):
        for x in range(2, 13):
            t = ((x * 7 + y * 13) % 5) / 4
            c = mix(leather[1], leather[2], t * 0.6)
            if x == 2:
                c = leather[0]
            if y == 2 or x == 3:
                c = shade(c, 1.2)
            if y == 14:
                c = shade(c, 0.7)
            px[x, y] = c
    # Pages along the fore-edge.
    for y in range(3, 14):
        px[13, y] = hexc("efe6cf") if y % 2 else hexc("d8cdb2")
        px[14, y] = hexc("bfb294")
    px[13, 2] = leather[1]
    px[13, 14] = leather[0]
    # Spine bands.
    for y in (4, 8, 12):
        px[2, y] = hexc("c79a4a")
    # Brass corners.
    for (x, y) in ((3, 3), (12, 3), (3, 13), (12, 13), (4, 3), (12, 4), (3, 12), (11, 13)):
        px[x, y] = hexc("e2b55a")
    # The orbit emblem: a planet and its ring.
    cx, cy = 8, 8
    for y in range(5, 12):
        for x in range(5, 12):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= 1.6:
                px[x, y] = hexc("bff6ff") if x + y < 16 else hexc("5ef2ff")
            elif abs(d - 3.0) < 0.5 and (y - cy) * 2 + (x - cx) != 0:
                px[x, y] = hexc("2ec4d8")
    px[11, 6] = hexc("ffffff")
    # Outline.
    for y in range(16):
        for x in range(16):
            if px[x, y][3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and px[nx, ny][3] and px[nx, ny] != OUT:
                        px[x, y] = OUT
                        break
    return img


def backpack():
    """A canvas pack: rolled top, a flap with a buckle, a front pocket, side straps."""
    rows = [
        "................",
        "....oooooooo....",
        "...oRRRRRRRRo...",
        "...orrrrrrrro...",
        "..oCCCCCCCCCCo..",
        "..oFFFFFFFFFFo..",
        "..sFFFFBBFFFFs..",
        "..sffffbbffffs..",
        "..oCCCCCCCCCCo..",
        "..oCcPPPPPPcCo..",
        "..sCcPppppPcCs..",
        "..sCcPppppPcCo..",
        "..oCcPPPPPPcCo..",
        "..oddddddddddo..",
        "...oooooooooo...",
        "................",
    ]
    pal = {
        "o": OUT, "R": hexc("8a7a5a"), "r": hexc("6e6046"),
        "C": hexc("5c7a48"), "c": hexc("4b663a"), "F": hexc("6e8e56"), "f": hexc("587444"),
        "B": hexc("e2b55a"), "b": hexc("a8823a"), "s": hexc("3a2a1c"),
        "P": hexc("4f6a3d"), "p": hexc("445b34"), "d": hexc("3a4f2c"),
    }
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                c = pal[ch]
                # A little canvas weave.
                if ch in "CFPc" and (x + y) % 3 == 0:
                    c = shade(c, 1.08)
                px[x, y] = c
    return img


def slot_frame():
    """An 18x18 slot frame in the inventory's own style: dark top-left, light bottom-right."""
    img = Image.new("RGBA", (18, 18), (139, 139, 139, 255))
    px = img.load()
    for i in range(18):
        px[i, 0] = (55, 55, 55, 255)
        px[0, i] = (55, 55, 55, 255)
        px[i, 17] = (255, 255, 255, 255)
        px[17, i] = (255, 255, 255, 255)
    px[0, 17] = px[17, 0] = (139, 139, 139, 255)
    return img


def backpack_icon():
    """The empty backpack slot: a pale outline of the pack."""
    src = backpack()
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    s, d = src.load(), img.load()
    for y in range(16):
        for x in range(16):
            if s[x, y][3] and s[x, y] == OUT:
                d[x, y] = (255, 255, 255, 90)
            elif s[x, y][3]:
                d[x, y] = (255, 255, 255, 30)
    return img


def main():
    save(codex(), "item/codex")
    save(backpack(), "item/backpack")
    save(slot_frame(), "gui/sprites/container/gear_slot")
    save(backpack_icon(), "gui/sprites/container/slot/backpack")
    for name in ("codex", "backpack"):
        write(ASSETS / "models/item" / f"{name}.json",
              {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}item/{name}"}})
        write(ASSETS / "items" / f"{name}.json",
              {"model": {"type": "minecraft:model", "model": f"{NS}item/{name}"}})
    write(ROOT / "src/main/resources/data/intersolarsystem/recipe/backpack.json", {
        "type": "minecraft:crafting_shaped",
        "category": "equipment",
        "key": {"L": "minecraft:leather", "S": "minecraft:string", "C": "minecraft:chest"},
        "pattern": ["SLS", "LCL", "LLL"],
        "result": {"id": "intersolarsystem:backpack", "count": 1},
    })


if __name__ == "__main__":
    main()
