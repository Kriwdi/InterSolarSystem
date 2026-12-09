"""Vael standing assets: the memory socket, the penthouse lift and the singularity cell (blocks); data core, flight
recorder, primer, gravity soles, gravity lifter and the Vael weave (items); the warden's skin (from the artificer's,
recoloured to the wardens' deep red and black). Textures, models, blockstates, item definitions, loot and tags.
Run from the repository root: python3 tools/art/make_vael_standing_assets.py
"""
import colorsys
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data"
NS = "intersolarsystem"
rng = random.Random(4343)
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


HULL = "#4f4a66"
TRIM = "#8c84b8"
GLOW = "#c9a7ff"


def frame(img):
    for i in range(16):
        for (x, y) in ((i, 0), (0, i)):
            img.putpixel((x, y), shade(c(HULL), 1.25))
        for (x, y) in ((i, 15), (15, i)):
            img.putpixel((x, y), shade(c(HULL), 0.7))


# ---- memory socket: a dark plinth, a ring of light round a glowing slot.
side = Image.new("RGBA", (16, 16))
noise(side, HULL)
frame(side)
for x in range(3, 13):
    side.putpixel((x, 3), c(TRIM))
    side.putpixel((x, 12), c(TRIM))
for y in range(5, 11):
    for x in range(6, 10):
        side.putpixel((x, y), c(GLOW) if (x + y) % 2 else c("#9b7fe0"))
side.save(TEX / "memory_socket_side.png")
top = Image.new("RGBA", (16, 16))
noise(top, HULL)
frame(top)
for y in range(16):
    for x in range(16):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if 4.2 < d < 5.6:
            top.putpixel((x, y), c(GLOW))
        elif d < 2.6:
            top.putpixel((x, y), c("#f3e9ff") if d < 1.3 else c("#b38cff"))
top.save(TEX / "memory_socket_top.png")
write(ASSETS / "models/block/memory_socket.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "top": f"{NS}:block/memory_socket_top", "bottom": f"{NS}:block/vael_hull", "side": f"{NS}:block/memory_socket_side"}})
write(ASSETS / "blockstates/memory_socket.json", {"variants": {"": {"model": f"{NS}:block/memory_socket"}}})

# ---- lift: a pale pad with a chevron of light (top); trim sides with a light seam.
lift_top = Image.new("RGBA", (16, 16))
noise(lift_top, "#d8d2ec", 0.04)
frame(lift_top)
for i in range(5):
    for x in (7 - i, 8 + i):
        lift_top.putpixel((x, 4 + i), c(GLOW))
        lift_top.putpixel((x, 8 + i), shade(c(GLOW), 0.85))
lift_top.save(TEX / "vael_lift_top.png")
lift_side = Image.new("RGBA", (16, 16))
noise(lift_side, TRIM, 0.05)
frame(lift_side)
for x in range(1, 15):
    lift_side.putpixel((x, 7), c(GLOW))
    lift_side.putpixel((x, 8), shade(c(GLOW), 0.8))
lift_side.save(TEX / "vael_lift_side.png")
write(ASSETS / "models/block/vael_lift.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "top": f"{NS}:block/vael_lift_top", "bottom": f"{NS}:block/vael_hull", "side": f"{NS}:block/vael_lift_side"}})
write(ASSETS / "blockstates/vael_lift.json", {"variants": {"": {"model": f"{NS}:block/vael_lift"}}})

# ---- singularity cell: a black sphere in a lilac cage, a ring of light bent round it.
cell = Image.new("RGBA", (16, 16))
noise(cell, "#2b2738", 0.05)
frame(cell)
for y in range(16):
    for x in range(16):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if d < 3.2:
            cell.putpixel((x, y), c("#050407"))
        elif d < 4.3:
            k = 1.0 - (d - 3.2) / 1.1
            cell.putpixel((x, y), shade(c("#ffd9a0"), 0.6 + 0.4 * k))
        elif d < 5.0:
            cell.putpixel((x, y), c("#7d5fc9"))
for i in range(16):
    if i in (2, 13):
        for k in range(16):
            cell.putpixel((i, k), c(TRIM))
            cell.putpixel((k, i), c(TRIM))
cell.save(TEX / "singularity_cell.png")
write(ASSETS / "models/block/singularity_cell.json",
      {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/singularity_cell"}})
write(ASSETS / "blockstates/singularity_cell.json", {"variants": {"": {"model": f"{NS}:block/singularity_cell"}}})

for b in ("memory_socket", "vael_lift", "singularity_cell"):
    write(ASSETS / f"items/{b}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{b}"}})
write(DATA / NS / "loot_table/blocks/singularity_cell.json",
      {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item",
                                                                       "name": f"{NS}:singularity_cell"}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def add_tag(path, values):
    t = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
    for v in values:
        if v not in t["values"]:
            t["values"].append(v)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(t, indent=2) + "\n")


add_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [f"{NS}:singularity_cell"])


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


PAL = {"k": "#15131d", "h": HULL, "t": TRIM, "g": GLOW, "w": "#f3e9ff", "p": "#9b7fe0", "d": "#2b2738",
       "o": "#ffd9a0", "r": "#d14b4b", "y": "#e2b31f", "s": "#bfb8d6", "b": "#3a3352", "c": "#6f66a0"}

icon("data_core", """
................
......kkkk......
.....kwggwk.....
....kgwggpgk....
....kggwgggk....
...kpggggwgpk...
...kgpgwgggpk...
...kggggpgggk...
...kgwgggggpk...
...kpgggwgggk...
....kggggpgk....
....kpgwgggk....
.....kgpggk.....
......kkkk......
................
................
""", PAL)
icon("flight_recorder", """
................
...kkkkkkkkkk...
..krrrrrrrrrrk..
..krkkkkkkkkrk..
..krkoooooykrk..
..krkoyoooykrk..
..krkkkkkkkkrk..
..krrrrrrrrrrk..
..krkkkkkkkkrk..
..krkggggggkrk..
..krkkkkkkkkrk..
..krrrrrrrrrrk..
...kkkkkkkkkk...
....k......k....
................
................
""", PAL)
icon("vael_primer", """
................
..kkkkkkkkkkk...
..kbbbbbbbbbtk..
..kbcccccccbtk..
..kbcgcgcgcbtk..
..kbcccccccbtk..
..kbcgcggcbbtk..
..kbcccccccbtk..
..kbcggcgccbtk..
..kbcccccccbtk..
..kbbbbbbbbbtk..
..kbbbbgbbbbtk..
..kssssssssstk..
..kkkkkkkkkkkk..
................
................
""", PAL)
icon("gravity_soles", """
................
................
................
....kkkk........
....khhk........
....khhk........
....khhkkkkk....
...khhhhhhhhk...
...khhhhhhhhhk..
...kttttttttttk.
...kgggggggggg..
....p.p.p.p.p...
...p.p.p.p.p....
................
................
................
""", PAL)
icon("gravity_lifter", """
................
.........kkk....
........kgwgk...
.......kgpgpgk..
.......kpgwgpk..
........kgpgk...
.......kkkkk....
......kttk......
.....kttk.......
....khhk........
...khhk.........
..khhk..........
..kbk...........
..kk............
................
................
""", PAL)
icon("vael_weave", """
................
..kkkkkkkkkkkk..
..kpgpgpgpgpgk..
..kgtgtgtgtgtk..
..kpgpgpgpgpgk..
..kgtgoootgtgk..
..kpgpoyopgpgk..
..kgtgoootgtgk..
..kpgpgpgpgpgk..
..kgtgtgtgtgtk..
..kpgpgpgpgpgk..
..kkkkkkkkkkkk..
....k......k....
................
................
................
""", PAL)

# ---- the warden: the artificer's skin turned to deep red and black, the eyes left as they are.
src = Image.open(ASSETS / "textures/entity/vael_artificer.png").convert("RGBA")
out = Image.new("RGBA", src.size)
for y in range(src.height):
    for x in range(src.width):
        r, g, b, a = src.getpixel((x, y))
        if a == 0:
            out.putpixel((x, y), (0, 0, 0, 0))
            continue
        h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
        # Robes (saturated) to a dark crimson; skin and greys darker and colder.
        if s > 0.25:
            h, s, l = 0.98, min(1.0, s * 1.1), l * 0.6
        else:
            l *= 0.75
        nr, ng, nb = colorsys.hls_to_rgb(h, l, s)
        out.putpixel((x, y), (int(nr * 255), int(ng * 255), int(nb * 255), a))
out.save(ASSETS / "textures/entity/vael_warden.png")
print("vael assets written")
