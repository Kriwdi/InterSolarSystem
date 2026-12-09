"""Habitat assets: hull panel, window, light panel, power port, airlock hatch (shut and open), oxygen generator,
hydroponic tray and the three kits (the RTG is the salvage one). Textures, models, blockstates, item definitions, block loot and tags.
Run from the repository root: python3 tools/art/make_habitat_assets.py
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data"
NS = "intersolarsystem"
rng = random.Random(4242)
TEX = ASSETS / "textures/block"


def c(h, a=255):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def shade(col, f):
    return tuple(max(0, min(255, int(v * f))) for v in col[:3]) + (col[3],)


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def noise(img, base, amount=0.06):
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), shade(c(base), 1 - amount + rng.random() * amount * 2))


def save(img, name):
    img.save(TEX / f"{name}.png")


# ---- hull panel: off-white, a seam cross, rivets in the corners, a faint stencil stripe.
panel = Image.new("RGBA", (16, 16))
noise(panel, "#d9dcd8")
for i in range(16):
    panel.putpixel((i, 0), shade(c("#d9dcd8"), 1.08))
    panel.putpixel((0, i), shade(c("#d9dcd8"), 1.08))
    panel.putpixel((i, 15), shade(c("#d9dcd8"), 0.72))
    panel.putpixel((15, i), shade(c("#d9dcd8"), 0.72))
    panel.putpixel((i, 7), shade(c("#d9dcd8"), 0.8))
    panel.putpixel((i, 8), shade(c("#d9dcd8"), 1.06))
for x, y in ((2, 2), (13, 2), (2, 5), (13, 5), (2, 10), (13, 10), (2, 13), (13, 13)):
    panel.putpixel((x, y), c("#9a9f9b"))
    panel.putpixel((x + 1, y + 1), c("#f2f4f1"))
for x in range(5, 11):
    panel.putpixel((x, 11), c("#c9a227"))
    panel.putpixel((x, 12), c("#2b2b2b") if x % 2 else c("#c9a227"))
save(panel, "habitat_panel")

# ---- window: a white frame, pale blue glass, a highlight streak.
win = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for y in range(16):
    for x in range(16):
        if x in (0, 15) or y in (0, 15):
            win.putpixel((x, y), shade(c("#d9dcd8"), 0.85 + rng.random() * 0.15))
        elif x in (1, 14) or y in (1, 14):
            win.putpixel((x, y), c("#8d9490"))
        else:
            win.putpixel((x, y), c("#9cc7dc", 70))
for i in range(4, 10):
    win.putpixel((i, 13 - i), c("#eaf6ff", 150))
    win.putpixel((i + 1, 13 - i), c("#eaf6ff", 110))
save(win, "habitat_window")

# ---- light panel: frame and a glowing diffuser.
light = Image.new("RGBA", (16, 16))
noise(light, "#d9dcd8")
for y in range(2, 14):
    for x in range(2, 14):
        light.putpixel((x, y), shade(c("#fff6dc"), 0.97 + rng.random() * 0.03))
for x in range(2, 14):
    for y in (5, 10):
        light.putpixel((x, y), c("#f1e4bf"))
save(light, "habitat_light")

# ---- power port: a panel with a socket and a cable gland.
port = panel.copy()
for y in range(4, 12):
    for x in range(4, 12):
        port.putpixel((x, y), c("#3a3d40"))
for y in range(5, 11):
    for x in range(5, 11):
        port.putpixel((x, y), c("#55595d") if (x + y) % 2 else c("#4b4f53"))
for x, y in ((6, 7), (9, 7), (7, 9), (8, 9)):
    port.putpixel((x, y), c("#121314"))
port.putpixel((7, 5), c("#e0b020"))
port.putpixel((8, 5), c("#e0b020"))
save(port, "power_port")

# ---- airlock hatch: a heavy grey door, hazard stripes top and bottom, a round porthole and a wheel.
hatch = Image.new("RGBA", (16, 16))
noise(hatch, "#8f9599")
for x in range(16):
    for y in (0, 1, 14, 15):
        hatch.putpixel((x, y), c("#e2b31f") if (x + y) % 4 < 2 else c("#262626"))
for y in range(2, 14):
    hatch.putpixel((0, y), c("#5d6266"))
    hatch.putpixel((15, y), c("#5d6266"))
for y in range(16):
    for x in range(16):
        d = (x - 7.5) ** 2 + (y - 6.5) ** 2
        if d < 7:
            hatch.putpixel((x, y), c("#7fb4cf", 200))
        elif d < 11:
            hatch.putpixel((x, y), c("#4a4f53"))
for x in range(5, 11):
    hatch.putpixel((x, 11), c("#bfc3c6"))
hatch.putpixel((7, 10), c("#bfc3c6"))
hatch.putpixel((8, 12), c("#bfc3c6"))
save(hatch, "airlock_hatch")
frame = Image.new("RGBA", (16, 16))
noise(frame, "#6d7276")
for y in range(16):
    frame.putpixel((7, y), c("#4a4e52"))
    frame.putpixel((8, y), c("#82878b"))
save(frame, "airlock_hatch_frame")

# ---- oxygen generator: a white cabinet; the front with an electrolysis column, gauges, a status lamp.
side = Image.new("RGBA", (16, 16))
noise(side, "#cfd3d0")
for y in range(3, 13, 2):
    for x in range(3, 13):
        side.putpixel((x, y), c("#9fa4a1"))
save(side, "oxygen_generator_side")
top = Image.new("RGBA", (16, 16))
noise(top, "#c3c7c4")
for y in range(16):
    for x in range(16):
        if (x - 5) ** 2 + (y - 5) ** 2 < 6:
            top.putpixel((x, y), c("#3c4a56"))
        if (x - 11) ** 2 + (y - 10) ** 2 < 4:
            top.putpixel((x, y), c("#4a6a8a"))
save(top, "oxygen_generator_top")
front = side.copy()
noise(front, "#d6dad7", 0.03)
for y in range(2, 14):
    for x in range(2, 7):
        front.putpixel((x, y), c("#7fb4cf", 230) if x in (3, 4, 5) else c("#5d6266"))
for i, y in enumerate((12, 10, 8, 6, 4)):
    front.putpixel((3 + i % 3, y), c("#eaf6ff"))
for cx, cy in ((10, 4), (13, 4)):
    for y in range(cy - 1, cy + 2):
        for x in range(cx - 1, cx + 2):
            front.putpixel((x, y), c("#f4f4ec"))
    front.putpixel((cx, cy), c("#202020"))
    front.putpixel((cx + 1, cy - 1), c("#c0392b"))
for x in range(9, 15):
    front.putpixel((x, 8), c("#3a3d40"))
    front.putpixel((x, 9), c("#56d364") if x < 13 else c("#3a3d40"))
front.putpixel((12, 12), c("#56d364"))
front.putpixel((13, 12), c("#56d364"))
save(front, "oxygen_generator_front")

# ---- hydroponic tray: a metal trough with a dark nutrient mat and channels of water.
tray_top = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        if x in (0, 15) or y in (0, 15):
            tray_top.putpixel((x, y), shade(c("#b7bcb9"), 0.9 + rng.random() * 0.15))
        elif y in (4, 8, 12):
            tray_top.putpixel((x, y), c("#5fa3c9"))
        else:
            tray_top.putpixel((x, y), shade(c("#3b4a2c"), 0.8 + rng.random() * 0.4))
save(tray_top, "hydroponic_tray_top")
tray_side = Image.new("RGBA", (16, 16))
noise(tray_side, "#b7bcb9")
for x in range(16):
    tray_side.putpixel((x, 3), c("#8d9490"))
    tray_side.putpixel((x, 14), c("#8d9490"))
for x in range(2, 14, 3):
    tray_side.putpixel((x, 9), c("#5fa3c9"))
save(tray_side, "hydroponic_tray_side")

def box(frm, to, faces, rot=None):
    e = {"from": frm, "to": to, "faces": {k: v if isinstance(v, dict) else {"texture": v} for k, v in faces.items()}}
    if rot:
        e["rotation"] = rot
    return e


ALL = ("north", "south", "east", "west", "up", "down")


def cube(name, tex=None):
    write(ASSETS / f"models/block/{name}.json",
          {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{tex or name}"}})
    write(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"{NS}:block/{name}"}}})


for name in ("habitat_panel", "habitat_light", "power_port"):
    cube(name)
write(ASSETS / "models/block/habitat_window.json",
      {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/habitat_window"}})
write(ASSETS / "blockstates/habitat_window.json", {"variants": {"": {"model": f"{NS}:block/habitat_window"}}})

H, FR = f"{NS}:block/airlock_hatch", f"{NS}:block/airlock_hatch_frame"
write(ASSETS / "models/block/airlock_hatch.json", {
    "parent": "minecraft:block/block", "textures": {"particle": H, "door": H, "frame": FR},
    "elements": [box([0, 0, 0], [16, 16, 16], {"north": "#door", "south": "#door", "east": "#frame",
                                                "west": "#frame", "up": "#frame", "down": "#frame"})]})
write(ASSETS / "models/block/airlock_hatch_open.json", {
    "parent": "minecraft:block/block", "textures": {"particle": H, "door": H, "frame": FR},
    "elements": [box([0, 0, 6], [2, 16, 10], {k: "#frame" for k in ALL}),
                 box([14, 0, 6], [16, 16, 10], {k: "#frame" for k in ALL}),
                 # The door slid into the frame: its edge shows.
                 box([0, 0, 7], [1, 16, 9], {"east": "#door", "west": "#door"})]})
ROT = (("north", 0), ("east", 90), ("south", 180), ("west", 270))
write(ASSETS / "blockstates/airlock_hatch.json", {"variants": {
    f"facing={f},open={o}": {"model": f"{NS}:block/airlock_hatch" + ("_open" if o == "true" else ""),
                             **({"y": y} if y else {})}
    for f, y in ROT for o in ("false", "true")}})

S, T, F = (f"{NS}:block/oxygen_generator_{k}" for k in ("side", "top", "front"))
write(ASSETS / "models/block/oxygen_generator.json", {
    "parent": "minecraft:block/block", "textures": {"particle": S, "side": S, "top": T, "front": F},
    "elements": [box([1, 0, 1], [15, 15, 15], {"north": "#front", "south": "#side", "east": "#side",
                                                "west": "#side", "up": "#top", "down": "#side"}),
                 box([3, 15, 3], [7, 16, 7], {k: "#top" for k in ALL}),
                 box([9, 15, 8], [13, 16, 12], {k: "#top" for k in ALL})]})
write(ASSETS / "blockstates/oxygen_generator.json", {"variants": {
    f"facing={f}": {"model": f"{NS}:block/oxygen_generator", **({"y": y} if y else {})} for f, y in ROT}})

TT, TS = f"{NS}:block/hydroponic_tray_top", f"{NS}:block/hydroponic_tray_side"
write(ASSETS / "models/block/hydroponic_tray.json", {
    "parent": "minecraft:block/block", "textures": {"particle": TS, "top": TT, "side": TS},
    "elements": [box([0, 0, 0], [16, 15, 16], {"north": "#side", "south": "#side", "east": "#side",
                                                "west": "#side", "up": "#top", "down": "#side"})]})
write(ASSETS / "blockstates/hydroponic_tray.json", {"variants": {"": {"model": f"{NS}:block/hydroponic_tray"}}})

BLOCKS = ("habitat_panel", "habitat_window", "habitat_light", "power_port", "airlock_hatch", "oxygen_generator",
          "hydroponic_tray")
for b in BLOCKS:
    write(ASSETS / f"items/{b}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{b}"}})
    write(DATA / NS / f"loot_table/blocks/{b}.json",
          {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item",
                                                                           "name": f"{NS}:{b}"}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def add_tag(path, values):
    t = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
    for v in values:
        if v not in t["values"]:
            t["values"].append(v)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(t, indent=2) + "\n")


add_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [f"{NS}:{b}" for b in BLOCKS])
add_tag(DATA / "minecraft/tags/block/supports_crops.json", [f"{NS}:hydroponic_tray"])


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


CRATE = """
................
..kkkkkkkkkkkk..
.kwwwwwwwwwwwwk.
.kwssssssssssyk.
.kwsAAAAAAAAsyk.
.kwsAAAAAAAAsyk.
.kwsAAAAAAAAsyk.
.kwsAAAAAAAAsyk.
.kwsAAAAAAAAsyk.
.kwsAAAAAAAAsyk.
.kwssssssssssyk.
.kwbybybybybyyk.
.kwwwwwwwwwwwwk.
..kkkkkkkkkkkk..
..k..........k..
................
"""


def kit(name, emblem, extra):
    rows = CRATE.strip("\n").split("\n")
    for (x, y), ch in emblem.items():
        rows[y] = rows[y][:x] + ch + rows[y][x + 1:]
    pal = {"k": "#26292c", "w": "#d9dcd8", "s": "#aeb3b0", "y": "#e2b31f", "b": "#262626", "A": "#c6cbc8"}
    pal.update(extra)
    icon(name, "\n".join(rows), pal)


# Habitat: a dome with a door; greenhouse: green leaves under glass; airlock: a hatch with stripes.
kit("habitat_kit", {(6, 5): "o", (7, 5): "o", (8, 5): "o", (9, 5): "o", (5, 6): "o", (10, 6): "o",
                    (5, 7): "o", (10, 7): "o", (5, 8): "o", (7, 8): "d", (8, 8): "d", (10, 8): "o",
                    (5, 9): "o", (7, 9): "d", (8, 9): "d", (10, 9): "o"}, {"o": "#5d6266", "d": "#7fb4cf"})
kit("greenhouse_kit", {(6, 5): "g", (8, 5): "g", (7, 6): "g", (9, 6): "g", (6, 7): "G", (7, 7): "g",
                       (8, 7): "G", (7, 8): "t", (8, 8): "t", (6, 9): "t", (7, 9): "t", (8, 9): "t",
                       (9, 9): "t"}, {"g": "#4caf50", "G": "#2e7d32", "t": "#8d9490"})
kit("airlock_kit", {(6, 4): "y", (7, 4): "b", (8, 4): "y", (9, 4): "b", (6, 5): "h", (7, 5): "h", (8, 5): "h",
                    (9, 5): "h", (6, 6): "h", (7, 6): "d", (8, 6): "d", (9, 6): "h", (6, 7): "h", (7, 7): "h",
                    (8, 7): "h", (9, 7): "h", (6, 8): "h", (7, 8): "h", (8, 8): "h", (9, 8): "h",
                    (6, 9): "b", (7, 9): "y", (8, 9): "b", (9, 9): "y"}, {"h": "#8f9599", "d": "#7fb4cf"})
print("habitat assets written")
