"""Rover textures: the material sheet of the scout (2 seats) and the hauler (4 seats), and their item icons.

The sheet is split into areas, one per material, matching RoverModel.java: every cube of a material takes its faces from
the top-left of that material's area, so the areas only need to be big enough for the largest cube, and the paint is a
pattern that looks right on any face (seams, rivets, tread, stitching, solar cells). Seeded random, stable output.

    python3 tools/art/make_rover_textures.py
"""
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"

AREAS = {  # name: (u, v, w, h)
    "panel": (0, 0, 224, 80), "frame": (0, 80, 224, 80), "tyre": (0, 160, 64, 48), "seat": (64, 160, 64, 48),
    "lamp": (128, 160, 32, 16), "tail": (128, 176, 32, 16), "hub": (128, 192, 32, 16), "tube": (192, 160, 64, 96),
    "solar": (0, 208, 160, 48),
}

SCHEMES = {
    "scout": dict(panel=(226, 224, 216), stripe=(226, 112, 38), frame=(74, 78, 84), seat=(214, 108, 40),
                  tube=(196, 198, 200)),
    "hauler": dict(panel=(176, 168, 132), stripe=(232, 182, 40), frame=(62, 66, 60), seat=(70, 84, 104),
                   tube=(160, 162, 158)),
}


def clamp(c):
    return tuple(max(0, min(255, int(round(v)))) for v in c)


def shade(c, f):
    return clamp(tuple(v * f for v in c))


def sheet(name):
    s = SCHEMES[name]
    rnd = random.Random(name)
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    px = img.load()

    def area(key, fn):
        u, v, w, h = AREAS[key]
        for y in range(h):
            for x in range(w):
                px[u + x, v + y] = fn(x, y) + (255,)

    def noisy(c, amount=0.05):
        return shade(c, 1.0 + rnd.uniform(-amount, amount))

    def panel(x, y):
        c = s["panel"]
        if x % 24 == 23 or y % 14 == 13:
            return shade(c, 0.78)  # seam
        if (x % 24 in (2, 21)) and (y % 14 in (2, 11)):
            return shade(c, 0.62)  # rivet
        if 6 <= y % 14 <= 7 and (x // 24) % 3 == 1:
            return noisy(s["stripe"], 0.04)  # paint stripe
        if rnd.random() < 0.01:
            return shade(c, 0.7)  # scratch, dust
        return noisy(c, 0.035)

    def frame(x, y):
        c = s["frame"]
        if x % 8 == 4 and y % 8 == 4:
            return shade(c, 1.4)
        return noisy(shade(c, 1.0 + 0.06 * ((x + y) % 3 - 1)), 0.05)

    def tyre(x, y):
        base = (34, 33, 32)
        if (x + (y // 3) * 2) % 6 < 2 or y % 3 == 0:
            return noisy(shade(base, 1.6), 0.08)  # tread blocks
        return noisy(base, 0.1)

    def seat(x, y):
        c = s["seat"]
        if x % 6 == 0 or y % 6 == 0:
            return shade(c, 0.72)  # quilting
        return noisy(c, 0.06)

    def lamp(x, y):
        return clamp((255, 246, 196)) if 1 <= y <= 3 and x % 13 not in (0, 12) else (210, 200, 150)

    def tail(x, y):
        return (220, 40, 34) if y % 4 not in (0, 3) else (140, 24, 20)

    def hub(x, y):
        return shade((188, 192, 196), 0.7 if (x % 6 == 0 or y % 6 == 0) else 1.0 + rnd.uniform(-0.05, 0.05))

    def tube(x, y):
        c = s["tube"]
        return noisy(shade(c, 1.15 if x % 2 == 0 else 0.92), 0.03)

    def solar(x, y):
        if x % 7 == 6 or y % 7 == 6:
            return (176, 182, 190)
        return noisy((30, 48, 92) if (x // 7 + y // 7) % 2 else (36, 56, 104), 0.06)

    for key, fn in (("panel", panel), ("frame", frame), ("tyre", tyre), ("seat", seat), ("lamp", lamp),
                    ("tail", tail), ("hub", hub), ("tube", tube), ("solar", solar)):
        area(key, fn)
    out = ASSETS / "textures/entity/rover" / f"{name}.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def icon(name):
    """A side view: the body in the scheme's colours over two (scout) or three (hauler) wheels."""
    s = SCHEMES[name]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    outline = (28, 28, 30, 255)
    body_top, body_bottom = (7, 10)
    for x in range(1, 15):
        for y in range(body_top, body_bottom + 1):
            c = s["panel"] if y < body_bottom else s["frame"]
            if y == body_top + 1 and 4 <= x <= 11:
                c = s["stripe"]
            px[x, y] = shade(c, 1.1 - 0.05 * (y - body_top)) + (255,)
        px[x, body_top - 1] = outline
    # Roll cage / roof and seats.
    for y in range(2 if name == "hauler" else 3, body_top - 1):
        for x in (4, 11) if name == "scout" else (3, 8, 12):
            px[x, y] = shade(s["tube"], 1.0) + (255,)
    roof = 2 if name == "hauler" else 3
    for x in range(3 if name == "hauler" else 4, 13 if name == "hauler" else 12):
        px[x, roof] = ((40, 60, 110) if name == "hauler" else shade(s["tube"], 0.9)) + (255,)
    for x in range(6, 9):
        px[x, 5] = s["seat"] + (255,)
        px[x, 6] = shade(s["seat"], 0.8) + (255,)
    px[14, 8] = (255, 240, 190, 255)
    px[1, 8] = (210, 40, 34, 255)
    centres = (3, 12) if name == "scout" else (3, 8, 13)
    for cx in centres:
        for dy in range(-2, 3):
            for dx in range(-2, 3):
                if dx * dx + dy * dy <= 5:
                    x, y = cx + dx, 12 + dy
                    if 0 <= x < 16 and 0 <= y < 16:
                        px[x, y] = (150, 152, 156, 255) if dx == 0 and dy == 0 else (36, 35, 34, 255)
    img.save(ASSETS / "textures/item" / f"{name}_rover.png")


if __name__ == "__main__":
    for n in SCHEMES:
        sheet(n)
        icon(n)
