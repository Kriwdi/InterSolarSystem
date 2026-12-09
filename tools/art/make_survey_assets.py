"""Survey assets: the holomap, the resource and survey scanners, the crew tag and the mission patch (items); the
expedition transponder (block); the scanner's target tag and the recipes.
Run from the repository root: python3 tools/art/make_survey_assets.py
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data/intersolarsystem"
NS = "intersolarsystem"
rng = random.Random(4444)


def c(h, a=255):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def shade(col, f):
    return tuple(max(0, min(255, int(v * f))) for v in col[:3]) + (col[3],)


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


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
          {"parent": "minecraft:item/handheld" if "scanner" in name else "minecraft:item/generated",
           "textures": {"layer0": f"{NS}:item/{name}"}})


PAL = {"k": "#101418", "d": "#2a3138", "g": "#4d5862", "l": "#8b98a3", "w": "#e8eef2",
       "c": "#38d8ff", "b": "#1b6f8f", "n": "#0c3a4c", "t": "#7ff0c8",
       "y": "#e2b31f", "o": "#a8740f", "r": "#e0413a", "p": "#ff8a7a",
       "s": "#c9ced2", "m": "#7a8288", "u": "#2f5fb3", "v": "#1d3d78", "a": "#f2e6a8"}

icon("holomap", """
................
.kkkkkkkkkkkkkk.
.kgggggggggggggk
.kgnnnnnnnnnnngk
.kgnbbcnnnbnnngk
.kgnbcccnbbbnngk
.kgnnbcnnnbcbngk
.kgnnnnnntnnnngk
.kgnbnnnnnnbbngk
.kgnbbnnrnnbcngk
.kgnnbbnnnnnnngk
.kgnnnnnnnbcnngk
.kgnnnnnnnnnnngk
.kgggggggllgggdk
..kkkkkkkkkkkkk.
................
""".replace("\n.k", "\n.k"), PAL)

icon("resource_scanner", """
................
..........kkk...
.........kyyyk..
........kyokyk..
.......kyycnyk..
......kyycccyk..
.....kyyyncyk...
....kyyyyyyk....
...kdyyyyok.....
..kddyyyok......
.kgdkoook.......
.kgdk.kk........
.kddk...........
..kk............
................
................
""", PAL)

icon("deep_scanner", """
.............l..
............lw..
...........kkl..
..........kuuuk.
.........kuvcuk.
........kuuccuk.
.......kuuuncuk.
......kuuuuuuk..
.....kduuuuuk...
....kddduuvk....
...kgddkvvk.....
..kgdk.kkk......
..kddk..........
...kk...........
................
................
""", PAL)

icon("crew_tag", """
....m...........
...m.m..........
..m...m.........
..m....m........
...m....m.......
....m...m.......
.....m.kkkkk....
......kssssskk..
......kslllssk..
......kssssssk..
......kslllssk..
......ksllsssk..
......kssssssk..
.......kssssk...
........kkkk....
................
""", PAL)

icon("mission_patch", """
................
.....kkkkkk.....
...kkyyyyyykk...
..kyyuuuuuuyyk..
..kyuuuuwuuuyk..
.kyuuuuuuuuuuyk.
.kyuuuwuuuuuuyk.
.kyuuuuuaauuuyk.
.kyuuuuaaaauuyk.
.kyuuuuuaauuuyk.
..kyuwuuuuuuyk..
..kyyuuuuuuyyk..
...kkyyyyyykk...
.....kkkkkk.....
................
................
""", PAL)

# ---- the transponder: a scuffed grey case, a red lamp on top, a grille and a status strip on the sides.
TEX = ASSETS / "textures/block"
side = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        side.putpixel((x, y), shade(c("#5c656d"), 0.9 + rng.random() * 0.2))
for i in range(16):
    side.putpixel((i, 0), c("#8b98a3"))
    side.putpixel((0, i), c("#8b98a3"))
    side.putpixel((i, 15), c("#2a3138"))
    side.putpixel((15, i), c("#2a3138"))
for y in range(4, 10):
    for x in range(3, 13):
        side.putpixel((x, y), c("#1b2026") if y % 2 == 0 else c("#3b444c"))
for x in range(3, 13):
    side.putpixel((x, 12), c("#e0413a") if x < 6 else c("#38d8ff") if x < 9 else c("#2a3138"))
side.save(TEX / "expedition_transponder_side.png")
top = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        col = c("#5c656d")
        if d < 2.2:
            col = c("#ffd0c8") if d < 1.0 else c("#ff5a4a")
        elif d < 3.4:
            col = c("#8a1f1a")
        elif d < 4.4:
            col = c("#8b98a3")
        top.putpixel((x, y), shade(col, 0.92 + rng.random() * 0.12))
top.save(TEX / "expedition_transponder_top.png")
write(ASSETS / "models/block/expedition_transponder.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "top": f"{NS}:block/expedition_transponder_top", "bottom": f"{NS}:block/expedition_transponder_side",
    "side": f"{NS}:block/expedition_transponder_side"}})
write(ASSETS / "blockstates/expedition_transponder.json",
      {"variants": {"": {"model": f"{NS}:block/expedition_transponder"}}})
write(ASSETS / "items/expedition_transponder.json",
      {"model": {"type": "minecraft:model", "model": f"{NS}:block/expedition_transponder"}})

# ---- what the scanner looks for besides ores.
write(DATA / "tags/block/scanner_targets.json", {"replace": False, "values": [
    f"{NS}:mars_ice", f"{NS}:deuterium_ice", f"{NS}:flare_crystal", f"{NS}:silent_crystal",
    f"{NS}:cryo_pearl_ice", "minecraft:ancient_debris", "minecraft:budding_amethyst"]})


# ---- recipes
def shaped(name, pattern, key, result=None, count=1):
    write(DATA / "recipe" / f"{name}.json", {"type": "minecraft:crafting_shaped", "category": "equipment",
                                             "key": key, "pattern": pattern,
                                             "result": {"id": f"{NS}:{result or name}", "count": count}})


def shapeless(name, items, result):
    write(DATA / "recipe" / f"{name}.json", {"type": "minecraft:crafting_shapeless", "category": "equipment",
                                             "ingredients": items, "result": {"id": f"{NS}:{result}", "count": 1}})


shaped("holomap", ["TGT", "CRC", "TBT"], {"T": f"{NS}:titanium_plate", "G": "minecraft:glass_pane",
                                         "C": f"{NS}:salvaged_circuit", "R": "minecraft:redstone",
                                         "B": f"{NS}:battery_cell"})
shaped("resource_scanner", [" A ", "TCT", "TBT"], {"A": "minecraft:amethyst_shard", "T": f"{NS}:titanium_plate",
                                                  "C": f"{NS}:salvaged_circuit", "B": f"{NS}:battery_cell"})
shaped("deep_scanner", ["RMR", "CSC", " B "], {"R": "minecraft:lightning_rod", "M": f"{NS}:rare_earth_magnet",
                                                "C": f"{NS}:salvaged_circuit", "S": f"{NS}:resource_scanner",
                                                "B": f"{NS}:battery_cell"})
shapeless("resource_scanner_recharge", [f"{NS}:resource_scanner", f"{NS}:battery_cell"], "resource_scanner")
shapeless("deep_scanner_recharge", [f"{NS}:deep_scanner", f"{NS}:battery_cell"], "deep_scanner")
print("survey assets written")
