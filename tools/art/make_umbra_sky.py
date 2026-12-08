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


if __name__ == "__main__":
    black_hole()
    red_dwarf_far()
    print("umbra sky written")
