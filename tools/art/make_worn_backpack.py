"""The worn backpack's entity texture (64x64, the lower half unused), matching the backpack item: olive canvas, dark leather, brass buckles.

Box layout (see BackpackLayer.createLayer): bag 8x10x4 at (0,0), flap 8x2x5 at (24,0), roll 10x3x3 at (24,8),
pocket 6x4x2 at (0,16), straps 1x12x5 at (50,0).
"""
import random
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/intersolarsystem/textures/entity/worn_backpack.png"
rng = random.Random(7)
img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
px = img.load()

CANVAS = (96, 127, 75)
CANVAS_DARK = (74, 100, 58)
LEATHER = (58, 36, 26)
LEATHER_DARK = (40, 24, 20)
BRASS = (196, 160, 74)
ROLL = (128, 96, 64)


def shade(c, n=8):
    d = rng.randint(-n, n)
    return tuple(max(0, min(255, v + d)) for v in c) + (255,)


def faces(u, v, w, h, d):
    """The six faces of a box's UV unwrap: name -> (x, y, width, height)."""
    return {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
    }


def fill(rect, base, edge=None, n=8):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            c = base
            if edge and (x in (x0, x0 + w - 1) or y in (y0, y0 + h - 1)):
                c = edge
            px[x, y] = shade(c, n)


def canvas_box(u, v, w, h, d):
    f = faces(u, v, w, h, d)
    for r in f.values():
        fill(r, CANVAS, CANVAS_DARK)
        x0, y0, fw, fh = r
        # Weave: faint diagonal stitching.
        for x in range(x0 + 1, x0 + fw - 1):
            for y in range(y0 + 1, y0 + fh - 1):
                if (x + y) % 4 == 0:
                    px[x, y] = shade(CANVAS_DARK, 4)
    return f


bag = canvas_box(0, 0, 8, 10, 4)
# The back of the bag (the side people see): two leather straps with brass buckles, and a seam.
bx, by, bw, bh = bag["back"]
for sx in (bx + 1, bx + bw - 2):
    for y in range(by, by + bh):
        px[sx, y] = shade(LEATHER, 4)
    px[sx, by + 3] = shade(BRASS, 6)
for x in range(bx + 1, bx + bw - 1):
    px[x, by + bh - 2] = shade(CANVAS_DARK, 3)

flap = faces(24, 0, 8, 2, 5)
for r in flap.values():
    fill(r, LEATHER, LEATHER_DARK, 5)
fx, fy, fw, fh = flap["top"]
for x in range(fx + 1, fx + fw - 1):
    px[x, fy + fh - 1] = shade(BRASS, 6) if x in (fx + 2, fx + fw - 3) else px[x, fy + fh - 1]

roll = faces(24, 8, 10, 3, 3)
for name, r in roll.items():
    fill(r, ROLL, (96, 70, 46), 10)
    x0, y0, w, h = r
    if name in ("left", "right"):
        # The rolled end: a spiral.
        px[x0 + 1, y0 + 1] = shade((80, 58, 40), 3)
    else:
        for y in range(y0, y0 + h):
            for sx in (x0 + 2, x0 + w - 3):
                if sx < x0 + w:
                    px[sx, y] = shade(LEATHER_DARK, 3)

pocket = canvas_box(0, 16, 6, 4, 2)
qx, qy, qw, qh = pocket["back"]
for x in range(qx, qx + qw):
    px[x, qy] = shade(LEATHER, 3)
px[qx + qw // 2, qy + 1] = shade(BRASS, 5)

for r in faces(50, 0, 1, 12, 5).values():
    fill(r, LEATHER, LEATHER_DARK, 4)

OUT.parent.mkdir(parents=True, exist_ok=True)
img.save(OUT)
print("wrote", OUT)
