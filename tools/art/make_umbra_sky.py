"""Umbra in the sky of the Vael station: a black hole with a tilted accretion disc, the far side of the disc bent up
over the top and under the bottom by its gravity (a lensed arc), a thin bright photon ring, and nothing at all in the
middle (the sprite is drawn additively: black is nothing).

    python3 tools/art/make_umbra_sky.py
"""
import math

from PIL import Image

from make_textures import hexc, mix, save, shade


def disc_colour(t):
    """Hot inner edge white-yellow, cooler outer edge deep orange."""
    return mix(hexc("fff2d0"), hexc("c8400a"), max(0.0, min(1.0, t)))


def black_hole(n=256):
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    c = n / 2
    rs = n * 0.12            # the shadow's radius
    r_in, r_out = rs * 1.5, rs * 3.6
    tilt = 0.22              # the disc seen nearly edge on: y squashed
    acc = [[0.0, 0.0, 0.0] for _ in range(n * n)]

    def add(x, y, col, k):
        if 0 <= x < n and 0 <= y < n and k > 0:
            a = acc[y * n + x]
            a[0] += col[0] * k
            a[1] += col[1] * k
            a[2] += col[2] * k

    for y in range(n):
        for x in range(n):
            dx, dy = (x + 0.5 - c), (y + 0.5 - c)
            r = math.hypot(dx, dy)
            # The disc in front: an ellipse band, brighter on the approaching (left) side (Doppler beaming).
            er = math.hypot(dx, dy / tilt)
            if r_in <= er <= r_out and not (r < rs * 1.02 and dy < 0):
                t = (er - r_in) / (r_out - r_in)
                beam = 1.0 + 0.55 * (-dx / r_out)
                k = (1 - t) ** 0.8 * beam * (0.85 + 0.15 * math.sin(er * 0.9))
                add(x, y, disc_colour(t), k)
            # The far side lensed into an arc over the top and a thinner one below.
            for (sign, strength) in ((-1, 1.0), (1, 0.45)):
                ar = r
                if sign * dy > 0 and rs * 1.1 <= ar <= rs * (1.1 + 1.6 * strength):
                    t = (ar - rs * 1.1) / (rs * 1.6 * strength)
                    k = (1 - t) ** 1.2 * strength * (0.6 + 0.4 * abs(dy) / max(r, 1))
                    add(x, y, disc_colour(t * 0.8), k * 0.9)
            # The photon ring.
            ring = math.exp(-((r - rs * 1.05) / (n * 0.006)) ** 2)
            add(x, y, hexc("ffe8c0"), ring * 0.9)
            # A faint halo of scattered light.
            if r > rs:
                add(x, y, hexc("ff7a30"), 0.08 * math.exp(-(r - rs) / (n * 0.18)))
    for y in range(n):
        for x in range(n):
            a = acc[y * n + x]
            if math.hypot(x + 0.5 - c, y + 0.5 - c) < rs:
                a = [0, 0, 0]
            px[x, y] = (min(255, int(a[0])), min(255, int(a[1])), min(255, int(a[2])), 255)
    save(img, "environment/celestial/far/black_hole")


def red_dwarf_far(n=16):
    """Proxima from the system's edge: a small red point."""
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    for y in range(n):
        for x in range(n):
            d = math.hypot(x + 0.5 - n / 2, y + 0.5 - n / 2)
            v = max(0.0, 1 - d / (n * 0.35)) ** 1.6
            px[x, y] = shade(hexc("ff7040"), v)
    save(img, "environment/celestial/far/red_dwarf_far")


def dyson_ring(name, k, phi, scale, n=384, seed=0):
    """One of the Vael rings round Umbra, seen tilted: an ellipse of habitat segments with lit windows, structural
    gaps every few segments, the far half dimmer and hidden where it passes behind the shadow (drawn at the same
    place as the black hole sprite, which is at scale 130: the shadow's radius is 0.12 of that)."""
    import random
    rnd = random.Random(seed)
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
    px = img.load()
    c = n / 2
    a = n * 0.46
    b = a * k
    shadow = 0.12 * 130.0 / scale * n * 1.04
    cos_p, sin_p = math.cos(math.radians(phi)), math.sin(math.radians(phi))
    segments = 72
    lit = [rnd.random() for _ in range(segments * 8)]
    width = n * 0.016
    for y in range(n):
        for x in range(n):
            dx, dy = x + 0.5 - c, y + 0.5 - c
            # Into the ring's own frame.
            u = dx * cos_p + dy * sin_p
            v = -dx * sin_p + dy * cos_p
            e = math.hypot(u / a, v / b)
            # Distance from the ellipse, roughly, in pixels (scaled by the local radius).
            theta = math.atan2(v / b, u / a)
            dist = (e - 1.0) * math.hypot(u, v) / max(e, 1e-6)
            band = abs(dist)
            near = v > 0
            if band > width * 1.6:
                continue
            if not near and math.hypot(dx, dy) < shadow:
                continue
            t = (theta / (2 * math.pi)) % 1.0
            seg = int(t * segments)
            frac = (t * segments) % 1.0
            gap = seg % 6 == 0 and frac < 0.35
            if band > width:
                # The faint glow of the band.
                g = 0.18 * (1 - (band - width) / (width * 0.6))
                col = shade(hexc("6a8aa8"), g)
            elif gap:
                col = shade(hexc("3a4a5a"), 0.45)
            else:
                # The hull, with windows: rows across the band, lit at random.
                row = int((dist / width + 1) * 2)
                window = lit[(seg * 8 + int(frac * 8)) % len(lit)] < 0.55 and row in (1, 2)
                col = hexc("ffd890") if window else shade(hexc("8aa0b8"), 0.55)
                if seg % 12 == 6 and frac > 0.4 and frac < 0.6:
                    col = hexc("9ff0ff")
            if not near:
                col = shade(col, 0.5)
            px[x, y] = col
    save(img, "environment/celestial/far/" + name)


if __name__ == "__main__":
    black_hole()
    dyson_ring("dyson_ring_0", 0.20, -10, 230, seed=1)
    dyson_ring("dyson_ring_1", 0.42, 27, 285, seed=2)
    dyson_ring("dyson_ring_2", 0.66, -58, 340, seed=3)
    red_dwarf_far()
    print("umbra sky written")
