"""Survivor camp assets: the notice board block, the scout tags and the field radio. Textures, models, blockstate,
item definitions, block loot and the axe tag. Run from the repository root: python3 tools/art/make_camp_assets.py
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data"
NS = "intersolarsystem"
rng = random.Random(9077)


def c(h, a=255):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def shade(col, f):
    return tuple(max(0, min(255, int(v * f))) for v in col[:3]) + (col[3],)


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


# Weathered grey planks.
wood = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        f = 0.85 + rng.random() * 0.2
        if y % 4 == 3:
            f *= 0.7
        if (x * 7 + y * 3) % 11 == 0:
            f *= 0.85
        wood.putpixel((x, y), shade(c("#7d7466"), f))
wood.save(ASSETS / "textures/block/camp_board_wood.png")

# The front: planks with notes pinned on (paper, a photo, a hand-drawn map, red string).
front = wood.copy()
notes = [((1, 1, 6, 6), "#e8e2cf"), ((8, 2, 14, 7), "#d9d2b8"), ((2, 8, 7, 14), "#cfc7aa"), ((9, 9, 15, 15), "#e0dac3")]
for (x0, y0, x1, y1), col in notes:
    for y in range(y0, y1):
        for x in range(x0, x1):
            front.putpixel((x, y), shade(c(col), 0.92 + rng.random() * 0.1))
    for y in range(y0 + 1, y1 - 1, 2):
        for x in range(x0 + 1, x1 - 1):
            if rng.random() < 0.6:
                front.putpixel((x, y), shade(c("#4a4a52"), 1.0))
    front.putpixel((x0 + (x1 - x0) // 2, y0), c("#c0392b"))
# The map note: a green-brown sketch instead of lines.
for y in range(10, 14):
    for x in range(10, 14):
        front.putpixel((x, y), c("#7a8a5a") if (x + y) % 3 else c("#8a6a4a"))
front.putpixel((12, 11), c("#c0392b"))
# Red string from the photo to the map.
for i in range(6):
    front.putpixel((5 + i, 6 + i), c("#b03020"))
front.save(ASSETS / "textures/block/camp_board_front.png")

W, F = f"{NS}:block/camp_board_wood", f"{NS}:block/camp_board_front"


def box(frm, to, faces):
    return {"from": frm, "to": to, "faces": {k: {"texture": v} for k, v in faces.items()}}


allw = {k: "#wood" for k in ("north", "south", "east", "west", "up", "down")}
board = dict(allw)
board["north"] = "#front"
board["south"] = "#front"
elements = [
    box([1, 0, 7], [3, 16, 9], allw),
    box([13, 0, 7], [15, 16, 9], allw),
    box([0, 5, 7.5], [16, 14, 8.5], board),
    box([-0.5, 14, 6.5], [16.5, 15, 9.5], allw),
]
write(ASSETS / "models/block/camp_board.json",
      {"parent": "minecraft:block/block", "textures": {"particle": W, "wood": W, "front": F}, "elements": elements})
write(ASSETS / "blockstates/camp_board.json", {"variants": {
    f"facing={f}": {"model": f"{NS}:block/camp_board", **({"y": y} if y else {})}
    for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
write(ASSETS / "items/camp_board.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/camp_board"}})
write(DATA / NS / "loot_table/blocks/camp_board.json",
      {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item",
                                                                       "name": f"{NS}:camp_board"}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
tag = DATA / "minecraft/tags/block/mineable/axe.json"
t = json.loads(tag.read_text()) if tag.exists() else {"replace": False, "values": []}
if f"{NS}:camp_board" not in t["values"]:
    t["values"].append(f"{NS}:camp_board")
    tag.write_text(json.dumps(t, indent=2) + "\n")


def icon(name, art, palette):
    rows = art.strip("\n").split("\n")
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (name, y, len(row))
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), c(palette[ch]))
    img.save(ASSETS / "textures/item" / f"{name}.png")
    write(ASSETS / "items" / f"{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})
    write(ASSETS / "models/item" / f"{name}.json",
          {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}})


icon("scout_tags", """
.....c..........
....c.c.........
...c...c........
..c.....c.......
..c......c......
.c.......c......
.c....kkkkkk....
.c...kssssssk...
.c..kslsssssk...
..c.ksssddssk...
..c.ksdsssssk...
...ckssssdssk.k.
....kssssssk.ksk
.....kkkkkkkslsk
...........ksssk
............kkk.
""", {"c": "#8a8f96", "k": "#2c2f33", "s": "#a7adb5", "l": "#e4e8ec", "d": "#5c6168"})

icon("field_radio", """
.............k..
............k...
...........k....
..........k.....
...kkkkkkkkkkk..
..kgggggggggggk.
..kgkkkkkgggggk.
..kgkaaakgdgdgk.
..kgkaaakgggggk.
..kgkkkkkgdgdgk.
..kgggggggggggk.
..kgoogoogrrggk.
..kgggggggggggk.
...kkkkkkkkkkk..
................
................
""", {"k": "#1f2124", "g": "#4d5a47", "a": "#9fd27a", "d": "#2f352d", "o": "#c8c8c8", "r": "#c0392b"})
print("camp assets written")
