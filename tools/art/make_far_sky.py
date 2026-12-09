"""Sky sprites of the worlds beyond Mars: Jupiter as seen from Io and Europa (banded, with the Great Red Spot,
lit from one side) and the swollen sun of Mercury with its corona.

    python3 tools/art/make_far_sky.py
"""
import math
import random

from PIL import Image

from make_textures import hexc, mix, save, shade

BANDS = [(-1.0, "c9b79a"), (-0.78, "a07a5a"), (-0.6, "e2d6bf"), (-0.42, "b88a64"), (-0.22, "efe6d4"),
         (-0.05, "c49a72"), (0.08, "e8dcc6"), (0.26, "9c7456"), (0.42, "ddd0b6"), (0.62, "b39272"),
         (0.8, "d9cdb6"), (1.01, "c9b79a")]


def band_colour(lat):
    """Colour at a latitude, blended smoothly across a thin edge between neighbouring bands."""
    for i in range(len(BANDS) - 1):
        e0, c0 = BANDS[i]
        e1, c1 = BANDS[i + 1]
        if e0 <= lat < e1:
            t = (lat - e0) / (e1 - e0)
            # Mostly the band's own colour, mixing into the next one over its last tenth.
            return mix(hexc(c0), hexc(c1), max(0.0, (t - 0.88) / 0.12) ** 1.5)
    return hexc(BANDS[-1][1])


def jupiter(n=96):
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    rnd = random.Random(911)
    # White ovals and dark barges strung along the belts: (x, y, rx, ry, colour).
    storms = [(-0.45, 0.47, 0.06, 0.03, "f4efe4"), (-0.1, 0.5, 0.05, 0.025, "f4efe4"), (0.5, -0.33, 0.07, 0.025, "7a5038"),
              (-0.55, -0.15, 0.05, 0.02, "f6f1e6"), (0.1, -0.52, 0.06, 0.02, "f2ece0"), (-0.3, 0.17, 0.04, 0.02, "8a5e40")]
    for y in range(n):
        for x in range(n):
            dx, dy = (x - n / 2 + 0.5) / (n / 2), (y - n / 2 + 0.5) / (n / 2 * 0.935)
            r2 = dx * dx + dy * dy
            if r2 > 1:
                continue
            # Band colour by latitude; the edges churn: a few octaves of waves, stronger near the equator.
            churn = (0.018 * math.sin(dx * 13 + dy * 7) + 0.010 * math.sin(dx * 29 - dy * 17 + 1.3)
                     + 0.006 * math.sin(dx * 53 + dy * 41)) * (1.4 - abs(dy))
            lat = dy + churn
            c = band_colour(lat)
            # Festoons: blue-grey plumes trailing off the equatorial belt's northern edge.
            if 0.0 < lat < 0.07 and math.sin(dx * 18 + lat * 40) > 0.6:
                c = mix(c, hexc("8a95a0"), 0.45)
            c = shade(c, 1 + rnd.uniform(-0.035, 0.035) + 0.03 * math.sin(dx * 40 + dy * 90))
            for (ox, oy, rx, ry, col) in storms:
                sx, sy = (dx - ox) / rx, (dy - oy) / ry
                d = sx * sx + sy * sy
                if d < 1:
                    c = mix(hexc(col), c, d ** 2)
            # The Great Red Spot, south of the equator, with a pale collar around it.
            sx, sy = (dx - 0.28) / 0.22, (dy - 0.36) / 0.11
            s = sx * sx + sy * sy
            if s < 1:
                c = mix(hexc("b03a22"), hexc("d98060"), s * s)
            elif s < 1.5:
                c = mix(hexc("efe4cf"), c, (s - 1) / 0.5)
            # Lit from the left: a soft terminator; limb darkening.
            mu = math.sqrt(max(0.0, 1 - r2))
            light = max(0.08, min(1.0, 0.85 - dx * 0.6)) * (0.55 + 0.45 * mu)
            px[x, y] = shade(c, light)
    save(img, "environment/celestial/far/jupiter")


def corona(n=64):
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    for y in range(n):
        for x in range(n):
            a = math.atan2(y - n / 2 + 0.5, x - n / 2 + 0.5)
            d = math.hypot(x - n / 2 + 0.5, y - n / 2 + 0.5) / (n / 2)
            ray = 1 + 0.25 * math.sin(a * 7) * math.sin(a * 3 + 1)
            if d < 0.3:
                px[x, y] = hexc("fffaf0")
            elif d < 1:
                t = min(1.0, (d - 0.3) / (0.7 * ray))
                px[x, y] = mix(hexc("ffe2b0"), (0, 0, 0, 255), t ** 0.7)
    save(img, "environment/celestial/far/sun_corona")


if __name__ == "__main__":
    jupiter()
    corona()
    print("far sky sprites written")
