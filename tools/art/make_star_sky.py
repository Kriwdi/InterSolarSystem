"""Sky sprites of the star systems' new worlds (drawn additively, on black):

* the Sun from Helios: a disc with granulation, limb darkening and sunspot groups, a faint corona round it;
* Toliman, Alpha Centauri A's giant, from its moon Rime: pale blue-green and ochre bands, lit from one side;
* Alpha Centauri A (yellow-white) and B (orange) as close suns, with a small glow.

    python3 tools/art/make_star_sky.py
"""
import math
import random

from PIL import Image

from make_textures import hexc, mix, save, shade

FAR = "environment/celestial/far/"


def sun_disc(n=128):
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    rnd = random.Random(1361)
    spots = [(-0.3, 0.2, 0.07), (-0.22, 0.25, 0.04), (0.35, -0.15, 0.06), (0.1, 0.45, 0.035), (0.42, -0.1, 0.03)]
    for y in range(n):
        for x in range(n):
            dx, dy = (x - n / 2 + 0.5) / (n / 2), (y - n / 2 + 0.5) / (n / 2)
            r = math.hypot(dx, dy)
            if r > 1:
                continue
            if r > 0.8:
                # The corona, streaked.
                a = math.atan2(dy, dx)
                ray = 0.5 + 0.5 * math.sin(a * 9) * math.sin(a * 4 + 0.7)
                t = (r - 0.8) / 0.2
                px[x, y] = mix(hexc("ffd8a0"), (0, 0, 0, 255), min(1.0, t ** (0.6 + 0.6 * ray)))
                continue
            rr = r / 0.8
            mu = math.sqrt(max(0.0, 1 - rr * rr))
            c = mix(hexc("ff9a3a"), hexc("fff4d8"), 0.35 + 0.65 * mu)
            # Granulation: fine cells.
            c = shade(c, 1 + 0.06 * math.sin(dx * 90 + rnd.random()) * math.sin(dy * 87))
            for (sx, sy, sr) in spots:
                d = math.hypot(dx - sx, dy - sy) / sr
                if d < 0.55:
                    c = hexc("2a1408")
                elif d < 1:
                    c = mix(hexc("8a4a1a"), c, (d - 0.55) / 0.45)
            px[x, y] = c
    save(img, FAR + "sun_disc")


def toliman(n=96):
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    bands = ["a8c8c8", "c8b48a", "9ab8c0", "d8d0b0", "88a8b8", "c0a478", "b0ccd0", "d2c8a8"]
    for y in range(n):
        for x in range(n):
            dx, dy = (x - n / 2 + 0.5) / (n / 2), (y - n / 2 + 0.5) / (n / 2 * 0.95)
            r2 = dx * dx + dy * dy
            if r2 > 1:
                continue
            lat = dy + 0.02 * math.sin(dx * 15 + dy * 5) + 0.01 * math.sin(dx * 37)
            i = int((lat + 1) * 4) % len(bands)
            c = mix(hexc(bands[i]), hexc(bands[(i + 1) % len(bands)]), ((lat + 1) * 4) % 1 * 0.3)
            # A dark storm in the southern bands.
            s = ((dx + 0.25) / 0.16) ** 2 + ((dy - 0.3) / 0.07) ** 2
            if s < 1:
                c = mix(hexc("3a5a6a"), c, s)
            mu = math.sqrt(max(0.0, 1 - r2))
            light = max(0.05, min(1.0, 0.8 + dx * 0.7)) * (0.5 + 0.5 * mu)
            px[x, y] = shade(c, light)
    save(img, FAR + "toliman")


def star(name, core, glow, n=48):
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    for y in range(n):
        for x in range(n):
            d = math.hypot(x - n / 2 + 0.5, y - n / 2 + 0.5) / (n / 2)
            if d < 0.28:
                px[x, y] = hexc(core)
            elif d < 1:
                a = math.atan2(y - n / 2, x - n / 2)
                spike = 0.5 + 0.5 * abs(math.cos(a * 2)) ** 12
                px[x, y] = mix(hexc(glow), (0, 0, 0, 255), min(1.0, ((d - 0.28) / 0.72) ** (0.5 * spike + 0.3)))
    save(img, FAR + name)


if __name__ == "__main__":
    sun_disc()
    toliman()
    star("alpha_a", "fffbe8", "ffe8a8")
    star("alpha_b", "fff0d8", "ffb070")
    print("star sky sprites written")
