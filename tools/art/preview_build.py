"""A rough isometric preview of a structure built with tools/worldgen's Build, for judging silhouettes and colours
without starting the game: every block a cube in its texture's average colour (stairs, slabs, panes and fences
drawn smaller), lit from the upper left.

    python3 tools/art/preview_build.py <textures/block dir> <out.png> [module:function ...]

Each module:function is called with a fresh Build and must place blocks in it (see proxima_city.preview_house).
"""
import importlib
import os
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "worldgen"))

from make_structures import Build  # noqa: E402

TEX = None
CACHE = {}
ALIAS = {"bricks": "bricks", "brick": "bricks", "stone_brick": "stone_bricks", "mud_brick": "mud_bricks",
         "cobblestone": "cobblestone", "smooth_sandstone": "sandstone_top", "dirt_path": "dirt_path_top",
         "grass_block": "grass_block_top", "farmland": "farmland_moist", "deepslate_tile": "deepslate_tiles",
         "smooth_stone": "smooth_stone", "nether_brick": "nether_bricks"}


def colour(name):
    if name in CACHE:
        return CACHE[name]
    base = name.split(":")[-1]
    cands = [base, ALIAS.get(base, base)]
    for suffix in ("_stairs", "_slab", "_wall", "_fence_gate", "_fence", "_pressure_plate", "_trapdoor", "_door",
                   "_button"):
        if base.endswith(suffix):
            stem = base[: -len(suffix)]
            cands += [ALIAS.get(stem, stem), stem + "_planks", stem + "s", stem + "_block"]
    if base.endswith("_log") or base.endswith("_wood"):
        cands.insert(0, base.replace("_wood", "_log"))
    if base.endswith("_pane"):
        cands.append(base[:-5])
    if base.endswith("_carpet"):
        cands.append(base.replace("_carpet", "_wool"))
    if base.endswith("_bed"):
        cands.append(base.replace("_bed", "_wool"))
    c = None
    for cand in cands:
        for s in ("", "_top", "_side", "_front"):
            p = os.path.join(TEX, cand + s + ".png")
            if os.path.exists(p):
                im = Image.open(p).convert("RGBA")
                im = im.crop((0, 0, im.width, im.width))
                px = [q for q in im.getdata() if q[3] > 100]
                if px:
                    c = tuple(sum(q[i] for q in px) // len(px) for i in range(3))
                break
        if c:
            break
    CACHE[name] = c or (255, 0, 255)
    return CACHE[name]


def shape(name):
    base = name.split(":")[-1]
    if base.endswith("_pane") or base.endswith("_fence") or base.endswith("_wall") or base in ("chain", "lantern"):
        return "thin"
    if base.endswith("_slab") or base.endswith("_carpet") or base.endswith("_pressure_plate") \
            or base.endswith("_trapdoor"):
        return "slab"
    if base.endswith("_stairs"):
        return "stairs"
    if base in ("air", "cave_air", "structure_void", "light"):
        return None
    return "cube"


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def render(blocks, scale=8):
    pts = [p for p, st in blocks.items() if shape(st[0])]
    if not pts:
        return Image.new("RGB", (64, 64))
    xs = [p[0] for p in pts]
    ys = [p[1] for p in pts]
    zs = [p[2] for p in pts]

    def proj(x, y, z):
        return ((x - z) * scale, (x + z) * scale / 2 - y * scale)

    corners = [proj(x, y, z) for x in (min(xs), max(xs) + 1) for y in (min(ys), max(ys) + 1)
               for z in (min(zs), max(zs) + 1)]
    ox = -min(c[0] for c in corners) + 10
    oy = -min(c[1] for c in corners) + 10
    w = int(max(c[0] for c in corners) + ox + 10)
    h = int(max(c[1] for c in corners) + oy + 10)
    img = Image.new("RGB", (w, h), (24, 26, 32))
    d = ImageDraw.Draw(img)
    # Painter's order: far (small x+z) first, low first.
    for (x, y, z) in sorted(pts, key=lambda p: (p[0] + p[2], p[1], p[0])):
        st = blocks[(x, y, z)]
        kind = shape(st[0])
        c = colour(st[0])
        y0, y1, inset = 0.0, 1.0, 0.0
        if kind == "slab":
            props = dict(st[1])
            if props.get("type") == "top" or props.get("half") == "top":
                y0 = 0.5
            else:
                y1 = 0.5 if kind == "slab" and not st[0].endswith(("carpet", "plate")) else 0.1
        elif kind == "thin":
            inset = 0.38
        elif kind == "stairs":
            y1 = 0.75
        x0, x1, z0, z1 = x + inset, x + 1 - inset, z + inset, z + 1 - inset

        def P(a, b, cc):
            q = proj(a, b, cc)
            return (q[0] + ox, q[1] + oy)

        top = [P(x0, y + y1, z0), P(x1, y + y1, z0), P(x1, y + y1, z1), P(x0, y + y1, z1)]
        left = [P(x0, y + y0, z1), P(x1, y + y0, z1), P(x1, y + y1, z1), P(x0, y + y1, z1)]
        right = [P(x1, y + y0, z0), P(x1, y + y0, z1), P(x1, y + y1, z1), P(x1, y + y1, z0)]
        alpha = st[0].endswith("glass") or st[0].endswith("_pane")
        if alpha:
            c = (170, 200, 220)
        d.polygon(left, fill=shade(c, 0.78), outline=shade(c, 0.6))
        d.polygon(right, fill=shade(c, 0.6), outline=shade(c, 0.45))
        d.polygon(top, fill=shade(c, 1.0), outline=shade(c, 0.8))
    return img


def main():
    global TEX
    TEX = sys.argv[1]
    out = sys.argv[2]
    images = []
    for spec in sys.argv[3:]:
        mod, fn = spec.split(":")
        b = Build("preview", 1)
        getattr(importlib.import_module(mod), fn)(b)
        images.append(render(b.blocks))
    w = sum(i.width for i in images)
    h = max(i.height for i in images)
    sheet = Image.new("RGB", (w, h), (24, 26, 32))
    x = 0
    for i in images:
        sheet.paste(i, (x, h - i.height))
        x += i.width
    sheet.save(out)


if __name__ == "__main__":
    main()
