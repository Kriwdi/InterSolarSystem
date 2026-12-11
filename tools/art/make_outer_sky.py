"""Sky sprites of the outer system: Saturn with its rings (seen from its moons and from inside the rings), Uranus on
its side (faint rings standing upright), Neptune (deep blue, the Great Dark Spot, a bright companion cloud) and
Ganymede's aurora (green curtains with red tops, from its own magnetic field).

    python3 tools/art/make_outer_sky.py
"""
import math
import random

from PIL import Image

from make_textures import hexc, mix, save, shade

SATURN_BANDS = [(-1.0, "c9b38a"), (-0.7, "d9c49a"), (-0.45, "b89c70"), (-0.2, "e8d8b0"), (0.0, "dcc69a"),
                (0.18, "c8ae80"), (0.4, "e4d2a8"), (0.65, "b49a72"), (0.85, "a89070"), (1.01, "8a7a68")]


def planet(n, rx, ry, colour_at, light_dir=(-0.6, -0.2)):
    """A lit globe: colour_at(dx, dy) gives the surface colour, limb darkening and a soft terminator on top."""
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    for y in range(n):
        for x in range(n):
            dx, dy = (x - n / 2 + 0.5) / rx, (y - n / 2 + 0.5) / ry
            r2 = dx * dx + dy * dy
            if r2 > 1:
                continue
            c = colour_at(dx, dy)
            mu = math.sqrt(max(0.0, 1 - r2))
            light = max(0.07, min(1.0, 0.85 + dx * light_dir[0] + dy * light_dir[1])) * (0.5 + 0.5 * mu)
            px[x, y] = shade(c, light)
    return img


def saturn(n=128):
    rnd = random.Random(611)

    def body(dx, dy):
        lat = dy + 0.01 * math.sin(dx * 9)
        c = hexc(SATURN_BANDS[0][1])
        for (edge, col) in SATURN_BANDS:
            if lat >= edge:
                c = hexc(col)
        # The polar hexagon's dark blue-grey cap, just visible at the top.
        if dy < -0.82:
            c = mix(c, hexc("5a7088"), 0.6)
        return shade(c, 1 + rnd.uniform(-0.03, 0.03))

    img = planet(n, n * 0.24, n * 0.22, body)
    px = img.load()
    # The rings: an ellipse tilted 26 degrees, the Cassini division dark, the planet's shadow across the back.
    tilt = 0.30
    for y in range(n):
        for x in range(n):
            dx, dy = (x - n / 2 + 0.5) / (n / 2), (y - n / 2 + 0.5) / (n / 2)
            r = math.hypot(dx, dy / tilt)
            if not 0.56 < r < 0.98:
                continue
            behind = dy < 0 and math.hypot(dx / 0.48, dy / 0.44) < 1
            if behind:
                continue
            if 0.80 < r < 0.83:
                continue
            band = 0.6 + 0.25 * math.sin(r * 90) + 0.15 * math.sin(r * 37)
            c = mix(hexc("8a7a62"), hexc("f0e2c0"), max(0.0, min(1.0, band)))
            if 0.56 < r < 0.64:
                c = shade(c, 0.55)
            if dy > 0 and abs(dx) < 0.46 and dy < 0.2:
                c = shade(c, 0.35)
            px[x, y] = c
    save(img, "environment/celestial/far/saturn")


def uranus(n=96):
    rnd = random.Random(781)

    def body(dx, dy):
        c = mix(hexc("9fdfe4"), hexc("c8f2f2"), 0.5 + 0.5 * dx)
        return shade(c, 1 + rnd.uniform(-0.015, 0.015))

    img = planet(n, n * 0.34, n * 0.34, body, light_dir=(0.0, -0.7))
    px = img.load()
    # Uranus lies on its side: its thin rings stand nearly upright.
    for y in range(n):
        for x in range(n):
            dx, dy = (x - n / 2 + 0.5) / (n / 2), (y - n / 2 + 0.5) / (n / 2)
            r = math.hypot(dx / 0.22, dy)
            if 0.86 < r < 0.9 or 0.93 < r < 0.95:
                if not (abs(dx) < 0.68 and abs(dy) < 0.68 and dx < 0):
                    px[x, y] = mix(px[x, y], hexc("8aa0a8"), 0.7)
    save(img, "environment/celestial/far/uranus")


def neptune(n=96):
    rnd = random.Random(846)

    def body(dx, dy):
        c = mix(hexc("2a4496"), hexc("5a7ad8"), 0.5 + 0.35 * math.sin(dy * 7) + rnd.uniform(-0.05, 0.05))
        spot = ((dx + 0.2) / 0.2) ** 2 + ((dy - 0.25) / 0.11) ** 2
        if spot < 1:
            c = mix(hexc("10183a"), c, spot)
        comp = ((dx + 0.18) / 0.14) ** 2 + ((dy - 0.12) / 0.04) ** 2
        if comp < 1:
            c = mix(hexc("f4f8ff"), c, comp)
        return c

    save(planet(n, n * 0.34, n * 0.34, body), "environment/celestial/far/neptune")


def pluto(n=96):
    """Pluto as Charon sees it: tan and cream, the white heart of Tombaugh Regio, the dark red whale of Cthulhu."""
    rnd = random.Random(1930)

    def body(dx, dy):
        c = mix(hexc("c9a27a"), hexc("e6d2b4"), 0.5 + 0.3 * math.sin(dx * 5 + dy * 3) + rnd.uniform(-0.06, 0.06))
        heart = min(((dx - 0.12) / 0.26) ** 2 + ((dy - 0.05) / 0.3) ** 2,
                    ((dx - 0.38) / 0.2) ** 2 + ((dy - 0.12) / 0.24) ** 2)
        if heart < 1:
            c = mix(hexc("f6f2ea"), c, heart ** 2)
        whale = ((dx + 0.38) / 0.42) ** 2 + ((dy - 0.3) / 0.16) ** 2
        if whale < 1:
            c = mix(hexc("5a2a1c"), c, whale)
        if dy < -0.75:
            c = mix(c, hexc("d8c8b0"), 0.5)
        return c

    save(planet(n, n * 0.34, n * 0.34, body), "environment/celestial/far/pluto")


def charon(n=96):
    """Charon as Pluto sees it: grey water ice, the dark red cap of Mordor Macula over its pole, a canyon belt."""
    rnd = random.Random(1978)

    def body(dx, dy):
        c = mix(hexc("7a7470"), hexc("b0aaa4"), 0.5 + rnd.uniform(-0.12, 0.12))
        if dy < -0.55:
            c = mix(hexc("6a2e22"), c, min(1.0, (dy + 1.0) / 0.45) ** 1.5)
        if abs(dy - 0.05 - 0.08 * math.sin(dx * 4)) < 0.03:
            c = shade(c, 0.6)
        return c

    save(planet(n, n * 0.34, n * 0.34, body), "environment/celestial/far/charon")


def red_dwarf(n=96):
    """Proxima Centauri as its planets see it: a coal-red disc three times the Sun's width, darker at the limb,
    mottled with granulation, a few ragged starspot groups strung along the active latitudes (dark cores in grey
    penumbrae, never neat round dots) with bright faculae beside them, and a soft glow round it (drawn additively, so
    black is nothing)."""
    rnd = random.Random(4243)
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    # Spot groups: each a chain of blobs, elongated east-west, all in one hemisphere's active band and the other's.
    blobs = []
    for (lat, lon, count) in ((-0.30, 0.12, 6), (0.22, -0.72, 2)):
        x, y = lon, lat
        for i in range(count):
            r = rnd.uniform(0.025, 0.075) * (1.4 if i == 0 else 1.0)
            blobs.append((x, y, r * 1.6, r))
            x += rnd.uniform(0.05, 0.11)
            y += rnd.uniform(-0.035, 0.035)

    # Granulation: random cells, blurred a little, so the disc is mottled rather than flat.
    cells = [[rnd.uniform(-1, 1) for _ in range(n + 2)] for _ in range(n + 2)]

    def grain(x, y):
        x, y = int(x) % n, int(y) % n
        return sum(cells[y + j][x + i] for i in range(3) for j in range(3)) / 4.5

    specks = [(rnd.uniform(-0.75, 0.75), rnd.uniform(-0.6, 0.6)) for _ in range(5)]

    for y in range(n):
        for x in range(n):
            dx, dy = (x - n / 2 + 0.5) / (n * 0.3), (y - n / 2 + 0.5) / (n * 0.3)
            r = math.sqrt(dx * dx + dy * dy)
            if r <= 1:
                mu = math.sqrt(1 - r * r)
                c = mix(hexc("8a1a08"), hexc("ffb070"), mu ** 0.7)
                c = shade(c, 1.0 + 0.06 * grain(x, y))
                spot = 0.0
                for (sx, sy, ax, ay) in blobs:
                    d = ((dx - sx) / ax) ** 2 + ((dy - sy) / ay) ** 2
                    spot = max(spot, 1.0 - d)
                for (sx, sy) in specks:
                    if abs(dx - sx) < 0.03 and abs(dy - sy) < 0.03:
                        spot = max(spot, 0.3)
                if spot > 0.55:
                    c = shade(c, 0.42)
                elif spot > 0.0:
                    c = shade(c, 0.78)
                elif spot > -1.6 and grain(x + 7, y + 3) > 0.45:
                    c = shade(c, 1.12)
                px[x, y] = c
            else:
                glow = max(0.0, 1 - (r - 1) / 0.65) ** 2
                px[x, y] = shade(hexc("ff5a20"), glow * 0.55)
    save(img, "environment/celestial/far/red_dwarf")


def alpha_centauri(n=32):
    """Alpha Centauri A and B from Proxima: a pair of brilliant stars, yellow-white and orange, close together."""
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    for (cx, cy, col, size) in ((n * 0.4, n * 0.48, "fff4d8", 2.6), (n * 0.62, n * 0.54, "ffc890", 1.9)):
        for y in range(n):
            for x in range(n):
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                v = max(0.0, 1 - d / (size * 2.2)) ** 1.5
                if v > 0:
                    old = px[x, y]
                    new = shade(hexc(col), v)
                    px[x, y] = tuple(min(255, a + b) for a, b in zip(old[:3], new[:3])) + (255,)
    save(img, "environment/celestial/far/alpha_centauri")


def proxima_b_dot(n=16):
    """Proxima b seen from its neighbours: a small blue-green point."""
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    for y in range(n):
        for x in range(n):
            d = math.hypot(x + 0.5 - n / 2, y + 0.5 - n / 2)
            v = max(0.0, 1 - d / (n * 0.3)) ** 1.3
            px[x, y] = shade(hexc("a8e8d0"), v)
    save(img, "environment/celestial/far/proxima_b")


def aurora(n=96):
    """Curtains of light: additively drawn, so black is nothing."""
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    for x in range(n):
        base = int(n * 0.62 + 6 * math.sin(x * 0.11) + 3 * math.sin(x * 0.37))
        height = 20 + 10 * math.sin(x * 0.07 + 1) + 6 * math.sin(x * 0.23)
        bright = 0.45 + 0.55 * abs(math.sin(x * 0.09))
        for y in range(max(0, int(base - height)), min(n, base)):
            t = min(1.0, max(0.0, (base - y) / height))
            c = mix(hexc("3cff8a"), hexc("ff4a6a"), max(0.0, t - 0.55) * 2.2) if t > 0.55 else hexc("3cff8a")
            fade = (1 - t) ** 0.6 * bright * (0.3 if t < 0.08 else 1.0)
            px[x, y] = shade(c, fade)
    save(img, "environment/celestial/far/aurora")


def saturn_close(n=256):
    """Saturn from inside its rings: no ring drawn on the globe (we sit in their plane), the planet rising half over
    the horizon with the thin dark shadow of the rings across its face just above the equator, the hexagon at the pole,
    and a soft terminator."""
    rnd = random.Random(613)

    def body(dx, dy):
        lat = dy + 0.008 * math.sin(dx * 14) + 0.004 * math.sin(dx * 41)
        c = hexc(SATURN_BANDS[0][1])
        for (edge, col) in SATURN_BANDS:
            if lat >= edge:
                c = hexc(col)
        # Fine banding inside each band, and festoons where bands meet.
        c = shade(c, 1 + 0.05 * math.sin(lat * 60) + rnd.uniform(-0.02, 0.02))
        if dy < -0.84:
            c = mix(c, hexc("5a7088"), 0.65)
        # The rings' shadow: a band just north of the equator, with the Cassini division as a lighter line inside it.
        if -0.24 < dy < -0.06:
            depth = 0.28 if not -0.16 < dy < -0.145 else 0.7
            c = shade(c, depth)
        # A white storm, Saturn's "great white spot", in the northern belt.
        if math.hypot((dx - 0.25) / 0.12, (dy + 0.42) / 0.05) < 1:
            c = mix(c, hexc("fbf6e8"), 0.7)
        return c

    img = planet(n, n * 0.48, n * 0.44, body, light_dir=(-0.5, -0.1))
    save(img, "environment/celestial/far/saturn_close")


def ring_line(n=128):
    """The ring plane seen edge-on: a hair-thin bright line with a soft glow, the Cassini gap a dark notch, fading
    towards the ends of the sprite so several quads join along the horizon."""
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    mid = n // 2
    for x in range(n):
        along = x / (n - 1)
        fade = 0.55 + 0.45 * math.sin(along * math.pi)
        gap = 0.25 if 0.44 < along < 0.47 else 1.0
        for y in range(mid - 4, mid + 5):
            d = abs(y - mid + 0.5)
            glow = max(0.0, 1 - d / 4.5) ** 2.2
            px[x, y] = shade(hexc("fff2d0"), glow * fade * gap)
    save(img, "environment/celestial/far/ring_line")


if __name__ == "__main__":
    saturn()
    saturn_close()
    ring_line()
    uranus()
    neptune()
    aurora()
    pluto()
    charon()
    red_dwarf()
    alpha_centauri()
    proxima_b_dot()
    print("outer sky sprites written")
