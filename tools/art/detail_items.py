"""A detail pass for flat item icons: light from the top left, a bevel (the inner edge lit on the upper left, shaded on
the lower right) and a faint grain on large flat areas, so an icon drawn in four or five flat colours reads with
depth like the vanilla ones. The outline (the darkest pixels at the edge) is kept as it is.

Run after the texture generators (they redraw the icons flat):

    python3 tools/art/detail_items.py            # every item icon with few colours
    python3 tools/art/detail_items.py name ...   # just these
"""
import random
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ITEMS = ROOT / "src/main/resources/assets/intersolarsystem/textures/item"
MARK = b"intersolarsystem-detailed"
MAX_COLOURS = 8
SKIP = {"codex", "backpack"}


def lum(c):
    return 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]


def scale(c, f):
    return tuple(max(0, min(255, int(round(v * f)))) for v in c[:3]) + (c[3],)


def detail(img, seed):
    w, h = img.size
    src = img.load()
    out = img.copy()
    px = out.load()
    rnd = random.Random(seed)

    def solid(x, y):
        return 0 <= x < w and 0 <= y < h and src[x, y][3] > 0

    # The outline: opaque pixels next to transparency that are darker than their inner neighbours.
    outline = set()
    for y in range(h):
        for x in range(w):
            if not solid(x, y):
                continue
            edge = any(not solid(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if edge:
                inner = [src[x + dx, y + dy] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
                         if solid(x + dx, y + dy)]
                if not inner or lum(src[x, y]) <= min(lum(c) for c in inner) + 6:
                    outline.add((x, y))

    def body(x, y):
        return solid(x, y) and (x, y) not in outline

    xs = [x for y in range(h) for x in range(w) if body(x, y)]
    ys = [y for y in range(h) for x in range(w) if body(x, y)]
    if not xs:
        return out
    x0, x1, y0, y1 = min(xs), max(xs), min(ys), max(ys)
    span = max(1, (x1 - x0) + (y1 - y0))
    for y in range(h):
        for x in range(w):
            if not body(x, y):
                continue
            c = src[x, y]
            # Light from the top left across the whole shape.
            t = ((x - x0) + (y - y0)) / span
            f = 1.12 - 0.24 * t
            # Bevel: lit where the shape begins above or to the left, shaded where it ends below or to the right.
            if not body(x - 1, y) or not body(x, y - 1):
                f *= 1.14
            if not body(x + 1, y) or not body(x, y + 1):
                f *= 0.84
            # Grain on flat areas: only where the four neighbours have the same colour.
            if all(solid(x + dx, y + dy) and src[x + dx, y + dy] == c for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                f *= 1 + (rnd.random() - 0.5) * 0.08
            px[x, y] = scale(c, f)
    # A specular glint on the brightest corner of shiny-looking shapes (light, low-saturation bodies).
    return out


def main(names):
    files = [ITEMS / (n + ".png") for n in names] if names else sorted(ITEMS.glob("*.png"))
    done = 0
    for f in files:
        if f.stem in SKIP or f.stem.endswith("_spawn_egg"):
            continue
        img = Image.open(f)
        if img.info.get("Comment", "").encode() == MARK or (img.text or {}).get("Comment") == MARK.decode():
            continue
        rgba = img.convert("RGBA")
        colours = {p for p in rgba.get_flattened_data() if p[3] > 0}
        if not names and len(colours) > MAX_COLOURS:
            continue
        out = detail(rgba, f.stem)
        from PIL import PngImagePlugin
        meta = PngImagePlugin.PngInfo()
        meta.add_text("Comment", MARK.decode())
        out.save(f, pnginfo=meta)
        done += 1
    print(f"detailed {done} icons")


if __name__ == "__main__":
    main(sys.argv[1:])
