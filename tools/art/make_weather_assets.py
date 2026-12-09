"""Weather station block and respirator item: textures, models, blockstate, item definitions, loot and the
pickaxe tag. Run from the repository root: python3 tools/art/make_weather_assets.py
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data"
NS = "intersolarsystem"
rng = random.Random(4471)


def c(h, a=255):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def shade(col, f):
    return tuple(max(0, min(255, int(v * f))) for v in col[:3]) + (col[3],)


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


# Louvered instrument screen: white slats, slanted shadow lines, grime at the bottom.
screen = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        f = [1.0, 0.93, 0.78][y % 3] * (0.95 + rng.random() * 0.07)
        col = shade(c("#e9e6dc"), f)
        if y > 11 and rng.random() < 0.25 + (y - 11) * 0.1:
            col = shade(c("#a89b84"), 0.9 + rng.random() * 0.15)
        if x in (0, 15) or y in (0, 15):
            col = shade(c("#bdb8ab"), 0.85)
        screen.putpixel((x, y), col)
screen.save(ASSETS / "textures/block/weather_station_screen.png")

# Galvanised metal with a red stripe (mast, base, cups).
metal = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        col = shade(c("#9aa3ab"), 0.85 + rng.random() * 0.25)
        if 6 <= y <= 8:
            col = shade(c("#b8392e"), 0.9 + rng.random() * 0.15)
        metal.putpixel((x, y), col)
metal.save(ASSETS / "textures/block/weather_station_metal.png")

S, M = f"{NS}:block/weather_station_screen", f"{NS}:block/weather_station_metal"


def box(frm, to, tex, top=None):
    faces = {}
    for f in ("north", "south", "east", "west", "up", "down"):
        faces[f] = {"texture": "#" + (top if top and f in ("up", "down") else tex)}
    return {"from": frm, "to": to, "faces": faces}


elements = [
    box([3, 0, 3], [13, 1, 13], "metal"),
    box([4, 1, 4], [12, 8, 12], "screen", "metal"),
    box([7.5, 8, 7.5], [8.5, 15, 8.5], "metal"),
    box([3, 14, 7.5], [13, 14.6, 8.5], "metal"),
    box([7.5, 14, 3], [8.5, 14.6, 13], "metal"),
    box([2, 13.5, 7], [3.5, 15, 8.5], "metal"),
    box([12.5, 13.5, 7.5], [14, 15, 9], "metal"),
    box([7, 13.5, 2], [8.5, 15, 3.5], "metal"),
    box([7.5, 13.5, 12.5], [9, 15, 14], "metal"),
    box([8.5, 10, 7.8], [12, 10.4, 8.2], "metal"),
    box([11.5, 9.5, 7.6], [12.5, 11, 8.4], "metal"),
]
write(ASSETS / "models/block/weather_station.json",
      {"parent": "minecraft:block/block", "textures": {"particle": M, "metal": M, "screen": S},
       "elements": elements})
write(ASSETS / "blockstates/weather_station.json", {"variants": {"": {"model": f"{NS}:block/weather_station"}}})
write(ASSETS / "items/weather_station.json",
      {"model": {"type": "minecraft:model", "model": f"{NS}:block/weather_station"}})
write(DATA / NS / "loot_table/blocks/weather_station.json",
      {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item",
                                                                       "name": f"{NS}:weather_station"}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
tag = DATA / "minecraft/tags/block/mineable/pickaxe.json"
t = json.loads(tag.read_text())
if f"{NS}:weather_station" not in t["values"]:
    t["values"].append(f"{NS}:weather_station")
    tag.write_text(json.dumps(t, indent=2) + "\n")

art = """
................
................
....kkkkkkkk....
...kwwwwwwwwk...
..kwWWWWWWWWwk..
.kkwWkkkkkkWwkk.
skgwkfgfgfgkwgks
skgwkgfgfgfkwgks
.kkwkfgfgfgkwkk.
..kwWkkkkkkWwk..
...kwwwwwwwwk...
....kkkkkkkk....
................
................
................
................
"""
pal = {"k": "#25272b", "w": "#d9dcd6", "W": "#f4f5f0", "g": "#4e7a4a", "f": "#6aa35f", "s": "#7a5a3a"}
rows = art.strip("\n").split("\n")
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for y, row in enumerate(rows):
    for x, ch in enumerate(row):
        if ch != ".":
            img.putpixel((x, y + 2), c(pal[ch]))
img.save(ASSETS / "textures/item/respirator.png")
write(ASSETS / "items/respirator.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/respirator"}})
write(ASSETS / "models/item/respirator.json",
      {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/respirator"}})
print("weather assets written")
