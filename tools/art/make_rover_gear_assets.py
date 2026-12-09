"""The rover charging station and the roller garage door: textures, block models, blockstates, item models,
block loot and the pickaxe tag. Run from the repository root: python3 tools/art/make_rover_gear_assets.py
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data"
NS = "intersolarsystem"


def c(h, a=255):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def shade(col, f):
    return tuple(max(0, min(255, int(v * f))) for v in col[:3]) + (col[3],)


def save(img, name):
    img.save(ASSETS / "textures/block" / f"{name}.png")


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


rng = random.Random(7310)

# --- Garage door: painted steel slats, 4 px each (bright lip, face, face, dark groove), worn paint and rust. ---
door = Image.new("RGBA", (16, 16))
paint = c("#6f8597")
for y in range(16):
    row = y % 4
    f = [1.18, 1.0, 0.92, 0.55][row]
    for x in range(16):
        col = shade(paint, f * (0.95 + rng.random() * 0.1))
        if row != 3 and rng.random() < 0.06:
            col = shade(c("#8a5a32"), 0.9 + rng.random() * 0.2)  # rust spots
        door.putpixel((x, y), col)
# A rust streak running down from a slat's edge.
for y in range(6, 14):
    if y % 4 != 3:
        door.putpixel((11, y), shade(c("#7d4f2a"), 1.0 - (y - 6) * 0.04))
save(door, "garage_door")

drum = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        f = 0.75 + 0.35 * (1 - abs(y - 6) / 9)
        col = shade(c("#4c5560"), f * (0.95 + rng.random() * 0.08))
        if y in (0, 15):
            col = shade(c("#2a2f35"), 1.0)
        if x in (0, 15) and 3 <= y <= 12:
            col = shade(c("#c8a020"), 0.9)  # hazard paint on the end caps
        drum.putpixel((x, y), col)
save(drum, "garage_door_drum")

# --- Charging station: white-grey housing, a dark screen with a green charge bar, a yellow band, a plug. ---
side = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        col = shade(c("#d9dde2"), 0.92 + rng.random() * 0.08)
        if x in (0, 15):
            col = shade(c("#9aa2ab"), 1.0)
        if 11 <= y <= 12:
            col = shade(c("#e3b51e"), 0.95 + rng.random() * 0.05)
        if y == 15:
            col = shade(c("#5a6068"), 1.0)
        side.putpixel((x, y), col)
save(side, "rover_charger_side")

front = side.copy()
for y in range(2, 8):
    for x in range(3, 13):
        front.putpixel((x, y), c("#1b2228"))
for x in range(4, 10):
    front.putpixel((x, 4), c("#56e06a"))
    front.putpixel((x, 5), c("#3cb24e"))
for x in range(10, 12):
    front.putpixel((x, 4), c("#2c3a30"))
    front.putpixel((x, 5), c("#2c3a30"))
front.putpixel((11, 2), c("#56e06a"))
# The plug in its holster.
for y in range(13, 16):
    for x in range(6, 10):
        front.putpixel((x, y), c("#2b2b2b"))
front.putpixel((7, 14), c("#e3b51e"))
front.putpixel((8, 14), c("#e3b51e"))
save(front, "rover_charger_front")

top = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        col = shade(c("#c8ccd2"), 0.9 + rng.random() * 0.08)
        if x in (0, 15) or y in (0, 15):
            col = shade(c("#8d949c"), 1.0)
        top.putpixel((x, y), col)
for x in range(6, 10):
    top.putpixel((x, 7), c("#3a3f45"))
    top.putpixel((x, 8), c("#3a3f45"))
save(top, "rover_charger_top")

cable = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        cable.putpixel((x, y), shade(c("#262626"), 0.85 + rng.random() * 0.25))
save(cable, "rover_charger_cable")

# --- Models. ---
B = ASSETS / "models/block"


def face(tex, uv=None, cull=None):
    f = {"texture": tex}
    if uv:
        f["uv"] = uv
    if cull:
        f["cullface"] = cull
    return f


write(B / "garage_door.json", {
    "parent": "minecraft:block/block",
    "textures": {"door": f"{NS}:block/garage_door", "drum": f"{NS}:block/garage_door_drum",
                 "particle": f"{NS}:block/garage_door"},
    "elements": [{"from": [0, 0, 6.5], "to": [16, 16, 9.5], "faces": {
        "north": face("#door"), "south": face("#door"),
        "east": face("#drum", [6, 0, 9, 16]), "west": face("#drum", [6, 0, 9, 16]),
        "up": face("#drum", [0, 6, 16, 9]), "down": face("#drum", [0, 6, 16, 9])}}]})
write(B / "garage_door_drum.json", {
    "parent": "minecraft:block/block",
    "textures": {"drum": f"{NS}:block/garage_door_drum", "particle": f"{NS}:block/garage_door_drum"},
    "elements": [{"from": [0, 12, 5], "to": [16, 16, 11], "faces": {
        "north": face("#drum", [0, 4, 16, 12]), "south": face("#drum", [0, 4, 16, 12]),
        "east": face("#drum", [0, 3, 6, 13]), "west": face("#drum", [0, 3, 6, 13]),
        "up": face("#drum"), "down": face("#drum")}}]})
write(B / "garage_door_rolled.json", {
    "textures": {"particle": f"{NS}:block/garage_door"}, "elements": []})

write(B / "rover_charger.json", {
    "parent": "minecraft:block/block",
    "textures": {"side": f"{NS}:block/rover_charger_side", "front": f"{NS}:block/rover_charger_front",
                 "top": f"{NS}:block/rover_charger_top", "cable": f"{NS}:block/rover_charger_cable",
                 "particle": f"{NS}:block/rover_charger_side"},
    "elements": [
        {"from": [3, 0, 3], "to": [13, 1, 13], "faces": {d: face("#top" if d in ("up", "down") else "#side", [0, 15, 16, 16] if d not in ("up", "down") else None) for d in ("north", "south", "east", "west", "up", "down")}},
        {"from": [5, 1, 5], "to": [11, 16, 11], "faces": {
            "north": face("#front", [5, 0, 11, 15]), "south": face("#side", [5, 0, 11, 15]),
            "east": face("#side", [5, 0, 11, 15]), "west": face("#side", [5, 0, 11, 15]),
            "up": face("#top", [5, 5, 11, 11]), "down": face("#top")}},
        {"from": [4, 9, 4], "to": [12, 15, 5], "faces": {
            "north": face("#front", [3, 1, 13, 8]), "south": face("#side"), "east": face("#side", [0, 0, 1, 6]),
            "west": face("#side", [0, 0, 1, 6]), "up": face("#top", [4, 0, 12, 1]), "down": face("#top", [4, 0, 12, 1])}},
        {"from": [6, 3, 4], "to": [10, 6, 5], "faces": {
            "north": face("#front", [6, 13, 10, 16]), "east": face("#cable"), "west": face("#cable"),
            "up": face("#cable"), "down": face("#cable")}},
        {"from": [11, 4, 7], "to": [12, 14, 8], "faces": {d: face("#cable") for d in ("north", "south", "east", "west", "up", "down")}},
    ]})

# --- Blockstates. ---
BS = ASSETS / "blockstates"
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}
variants = {}
for f, r in ROT.items():
    for top in ("true", "false"):
        variants[f"facing={f},open=false,top={top}"] = {"model": f"{NS}:block/garage_door", **({"y": r} if r else {})}
        variants[f"facing={f},open=true,top={top}"] = {
            "model": f"{NS}:block/garage_door_drum" if top == "true" else f"{NS}:block/garage_door_rolled",
            **({"y": r} if r else {})}
write(BS / "garage_door.json", {"variants": variants})
write(BS / "rover_charger.json", {"variants": {f"facing={f}": {"model": f"{NS}:block/rover_charger", **({"y": r} if r else {})} for f, r in ROT.items()}})

# --- Items, loot, tag. ---
for name in ("garage_door", "rover_charger"):
    write(ASSETS / "items" / f"{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{name}"}})
    write(DATA / NS / "loot_table/blocks" / f"{name}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{name}"}],
                   "condition": {"type": "minecraft:survives_explosion"}}],
        "random_sequence": f"{NS}:blocks/{name}"})
tag = DATA / "minecraft/tags/block/mineable/pickaxe.json"
t = json.loads(tag.read_text())
for name in ("garage_door", "rover_charger"):
    if f"{NS}:{name}" not in t["values"]:
        t["values"].append(f"{NS}:{name}")
tag.write_text(json.dumps(t, indent=2) + "\n")
print("rover gear assets written")


# --- Attachment icons (16x16 character maps). ---
def icon(name, art, palette):
    rows = art.strip("\n").split("\n")
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (name, y)
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), c(palette[ch]))
    img.save(ASSETS / "textures/item" / f"{name}.png")
    write(ASSETS / "items" / f"{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})
    write(ASSETS / "models/item" / f"{name}.json",
          {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}})


icon("rover_drill", """
................
.........kk.....
........kssk....
.......kslsk....
......kslssk....
.....kslsssk....
....kslsssk.....
...kkksssk......
..kyyykkk.......
.kyYyyyk........
.kyyyyyk........
.kyyyyyk........
.kgggggk........
.kgGGGgk........
..kkkkk.........
................
""", {"k": "#1e1e22", "s": "#9aa3ad", "l": "#e6ebf0", "y": "#d9a21b", "Y": "#f3cf57", "g": "#4b5058",
      "G": "#767c86"})

icon("rover_winch", """
................
....kkkkkkkk....
...kgGGGGGGgk...
..kgGkkkkkkGgk..
..kgkrrrrrrkgk..
..kgkrRrrRrkgk..
..kgkrrrrrrkgk..
..kgkrRrrRrkgk..
..kgGkkkkkkGgk..
...kgGGGGGGgk...
....kkkkkkkk....
.......kk.......
.......kk.......
......kssk......
......kk.kk.....
................
""", {"k": "#1e1e22", "g": "#c89a1a", "G": "#e8c04a", "r": "#3a3a3a", "R": "#6a6a6a", "s": "#9aa3ad"})
print("attachment icons written")
