"""The giants (section 55): the redrawn Deep Choir of Rime's sea, and the Solar System's five: the sky whale of the gas
giants' cloud decks, Io's sulphur colossus, Europa's ice-light medusa swarm, Titan's dune trap and Venus's acid mist
swarm. Entity textures and their glow layers, spawn eggs and drops.

The boxes mirror the models in src/client/.../client/creature (same texOffs and sizes).

    python3 tools/art/make_giants.py
"""
import math
import random

from PIL import Image

from make_creature_textures import Box, outline_edges, paint, save_entity
from make_textures import hexc, mix, shade, value_noise
from make_alien_creatures import hide

CLEAR = (0, 0, 0, 0)


def canvas(w, h):
    return Image.new("RGBA", (w, h), CLEAR)


# ---------------------------------------------------------------- Deep Choir
CHOIR = {"head": Box(0, 0, 12, 9, 18), "brow": Box(64, 0, 8, 3, 12), "teeth": Box(108, 0, 10, 2, 14),
         "jaw": Box(160, 0, 11, 3, 16),
         "seg0": Box(0, 30, 15, 12, 14), "seg1": Box(60, 30, 15, 12, 14), "seg2": Box(120, 30, 14, 11, 14),
         "seg3": Box(180, 30, 12, 10, 13), "seg4": Box(0, 60, 10, 8, 12), "seg5": Box(48, 60, 7, 6, 10),
         "spike": Box(84, 60, 2, 5, 6), "pfin": Box(104, 60, 16, 1, 9), "vfin": Box(156, 60, 9, 1, 6),
         "fluke": Box(190, 60, 14, 1, 9), "stalk": Box(0, 84, 1, 10, 1), "bulb": Box(8, 84, 3, 3, 3),
         "barbel": Box(24, 84, 1, 1, 10), "flukec": Box(50, 84, 4, 2, 6)}
SEGS = ("head", "seg0", "seg1", "seg2", "seg3", "seg4", "seg5")


def choir():
    img, glow, song, hunt = canvas(256, 128), canvas(256, 128), canvas(256, 128), canvas(256, 128)
    px, gp, sp, hp = img.load(), glow.load(), song.load(), hunt.load()
    top, flank, belly = hexc("3a4856"), hexc("7d8e9a"), hexc("d2dad6")
    lamp, lamp_dim, song_c = hexc("c8fff4"), hexc("2a7a70"), hexc("e0fffa")
    rnd = random.Random(55)
    n = value_noise(551, 128, 16)
    for name in SEGS + ("brow",):
        b = CHOIR[name]
        paint(img, b, hide(sum(map(ord, name)), top, flank, belly, plates=5, noise=0.16))
        # Pale mottling and old scars over the back and flanks.
        for face, (fx, fy, fw, fh) in b.faces().items():
            if face == "bottom":
                continue
            for y in range(fh):
                for x in range(fw):
                    v = n[(fy + y) % 128][(fx + x) % 128]
                    if v > 0.74:
                        px[fx + x, fy + y] = mix(px[fx + x, fy + y], hexc("b4c2c4"), 0.45)
            for _ in range(fw * fh // 90):
                sx, sy, ln = rnd.randrange(fw), rnd.randrange(fh), rnd.randint(2, 5)
                for k in range(ln):
                    if 0 <= sx + k < fw and 0 <= sy + k // 2 < fh:
                        px[fx + sx + k, fy + sy + k // 2] = hexc("e4ece8")
        outline_edges(img, b, hexc("141a20"), 0.35)
    # Ridge spikes: dark horn, lighter tips.
    paint(img, CHOIR["spike"], lambda f, x, y, w, h: mix(hexc("e8e4d4"), hexc("2a323a"), y / max(1, h - 1))
          if f not in ("top", "bottom") else hexc("2a323a"))
    # Fins and fluke: translucent-looking membrane with darker rays.
    for name in ("pfin", "vfin", "fluke"):
        paint(img, CHOIR[name], lambda f, x, y, w, h: shade(mix(flank, top, 0.55), 0.85 + 0.3 * ((x // 2) % 2))
              if f in ("top", "bottom") else shade(top, 0.75))
        fx, fy, fw, fh = CHOIR[name].faces()["top"]
        for x in range(fw):
            gp[fx + x, fy + fh - 1] = lamp_dim if x % 3 == 0 else CLEAR
    paint(img, CHOIR["flukec"], hide(9, top, flank, belly, noise=0.1))
    # Teeth: a row of needles along the front and sides with gaps between them; nothing on top or under.
    def teeth(face, x, y, w, h):
        if face in ("top", "bottom", "back"):
            return None
        if x % 2 == 1 and y < h:
            return mix(hexc("f4f0e0"), hexc("b8b098"), y / max(1, h))
        return None
    paint(img, CHOIR["teeth"], teeth)
    # Jaw: the mouth inside is dark red, with lower teeth along the rim; outside pale like the belly.
    def jaw(face, x, y, w, h):
        if face == "top":
            if x in (0, w - 1) or y == 0:
                return hexc("f0ecdc") if (x + y) % 2 == 0 else hexc("5a1c24")
            return mix(hexc("6a2430"), hexc("2a0c12"), abs(x - w / 2) / (w / 2))
        return shade(belly, 0.92 if face == "bottom" else 0.82)
    paint(img, CHOIR["jaw"], jaw)
    # Lure: a thin fleshy stalk and a bulb of light.
    paint(img, CHOIR["stalk"], lambda f, x, y, w, h: shade(flank, 0.8 + 0.1 * (y % 2)))
    paint(img, CHOIR["bulb"], lambda f, x, y, w, h: hexc("dffff8") if (x + y) % 3 else hexc("8ff6e8"))
    paint(glow, CHOIR["bulb"], lambda f, x, y, w, h: hexc("bffff4"))
    paint(song, CHOIR["bulb"], lambda f, x, y, w, h: hexc("ffffff"))
    paint(img, CHOIR["barbel"], lambda f, x, y, w, h: mix(flank, top, y / 10 if f in ("left", "right") else 0.4))
    fx, fy, fw, fh = CHOIR["barbel"].faces()["right"]
    for x in range(fw - 3, fw):
        gp[fx + x, fy] = lamp_dim
    # Lamps: a lateral line along each flank of every segment, a second, sparser row lower down, photophores under.
    for name in SEGS:
        b = CHOIR[name]
        for face in ("left", "right"):
            fx, fy, fw, fh = b.faces()[face]
            for row, step, off in ((int(fh * 0.45), 3, 1), (int(fh * 0.75), 5, 3)):
                for x in range(off, fw - 1, step):
                    px[fx + x, fy + row] = lamp
                    gp[fx + x, fy + row] = hexc("7ff0e0")
                    sp[fx + x, fy + row] = song_c
                    if row + 1 < fh:
                        gp[fx + x, fy + row + 1] = lamp_dim
                        sp[fx + x, fy + row + 1] = hexc("9ff8ee")
        bx, by, bw, bh = b.faces()["bottom"]
        for y in range(1, bh - 1, 3):
            for x in (1, bw - 2):
                px[bx + x, by + y] = lamp
                gp[bx + x, by + y] = hexc("5fd8c8")
                sp[bx + x, by + y] = song_c
    # Eyes: three small deep-set ones each side of the face, cyan in the dark, red when it hunts.
    fx, fy, fw, fh = CHOIR["head"].faces()["front"]
    for ex in (1, 3, fw - 4, fw - 2):
        for ey in (2,):
            px[fx + ex, fy + ey] = hexc("05070a")
            gp[fx + ex, fy + ey] = hexc("9ff8ee")
            hp[fx + ex, fy + ey] = hexc("ff3020")
    for face in ("left", "right"):
        sx, sy, sw, sh = CHOIR["head"].faces()[face]
        ex = 1 if face == "right" else sw - 2
        px[sx + ex, sy + 2] = hexc("05070a")
        gp[sx + ex, sy + 2] = hexc("9ff8ee")
        hp[sx + ex, sy + 2] = hexc("ff4a30")
    # Throat: glows cyan as it sings, red as it charges.
    tx, ty, tw, th = CHOIR["jaw"].faces()["top"]
    for y in range(1, th - 1):
        for x in range(2, tw - 2):
            d = abs(x - tw / 2) / (tw / 2)
            sp[tx + x, ty + y] = mix(hexc("7ff0e0"), hexc("204a60"), max(d, y / th))
            hp[tx + x, ty + y] = mix(hexc("ff5a30"), hexc("5a0a08"), max(d, y / th))
    paint(hunt, CHOIR["bulb"], lambda f, x, y, w, h: hexc("ff8060"))
    save_entity(img, "deep_choir")
    save_entity(glow, "deep_choir_glow")
    save_entity(song, "deep_choir_song")
    save_entity(hunt, "deep_choir_hunt")




# ---------------------------------------------------------------- sky whale
WHALE = {"bag": Box(0, 0, 26, 18, 44), "crest": Box(144, 0, 16, 4, 36), "head": Box(0, 64, 20, 14, 10),
         "keel": Box(64, 64, 14, 4, 30), "sac": Box(156, 64, 4, 4, 5), "fin": Box(156, 76, 14, 1, 10),
         "tail": Box(156, 90, 22, 1, 10), "tendril": Box(0, 90, 1, 16, 1)}


def sky_whale():
    img, glow, charge = canvas(256, 128), canvas(256, 128), canvas(256, 128)
    px, gp, cp = img.load(), glow.load(), charge.load()
    top, flank, belly = hexc("b89a7a"), hexc("d8c0a0"), hexc("f0e4d0")
    n = value_noise(77, 128, 10)
    rnd = random.Random(7)
    for name in ("bag", "crest", "head", "keel"):
        b = WHALE[name]

        def skin(face, x, y, w, h, b=b):
            base = {"top": top, "bottom": belly}.get(face, flank)
            if face in ("left", "right", "front", "back"):
                base = mix(top, belly, y / max(1, h - 1))
            v = n[(b.v + y) % 128][(b.u + x * 2) % 128]
            c = shade(base, 0.9 + v * 0.22)
            # Banded like the clouds it lives in: soft stripes along the length.
            if face in ("left", "right", "top") and (x // 3 + int(v * 3)) % 7 == 0:
                c = mix(c, hexc("a07850"), 0.35)
            return c
        paint(img, b, skin)
        outline_edges(img, b, hexc("6a5038"), 0.25)
    # Head: two eyes on the sides of the lobe, a wide soft mouth line at the front.
    fx, fy, fw, fh = WHALE["head"].faces()["front"]
    for x in range(2, fw - 2):
        px[fx + x, fy + fh - 4] = hexc("5a3a28")
    for face in ("left", "right"):
        sx, sy, sw, sh = WHALE["head"].faces()[face]
        ex = 2 if face == "right" else sw - 3
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            px[sx + ex + dx, sy + 5 + dy] = hexc("1a1410")
        px[sx + ex, sy + 5] = hexc("f0f8ff")
        gp[sx + ex + 1, sy + 6] = hexc("9ad8ff")
    # Lightning sacs: pale blue-violet bladders with veins; they glow faintly always, hard when charged.
    def sac(face, x, y, w, h):
        v = (x * 7 + y * 3) % 5
        return mix(hexc("b8c4ff"), hexc("7a68d8"), v / 5)
    paint(img, WHALE["sac"], sac)
    paint(glow, WHALE["sac"], lambda f, x, y, w, h: hexc("6a70c8") if (x + y) % 2 else None)
    paint(charge, WHALE["sac"], lambda f, x, y, w, h: mix(hexc("ffffff"), hexc("a8b8ff"), ((x * 5 + y * 3) % 4) / 4))
    for name in ("fin", "tail"):
        paint(img, WHALE[name], lambda f, x, y, w, h: shade(mix(flank, top, 0.6), 0.85 + 0.25 * ((x // 2) % 2))
              if f in ("top", "bottom") else shade(top, 0.75))
    paint(img, WHALE["tendril"], lambda f, x, y, w, h: mix(belly, hexc("c87a9a"), y / max(1, h - 1)))
    paint(glow, WHALE["tendril"], lambda f, x, y, w, h: hexc("ff9ad0") if y > h - 4 else None)
    # Barnacle-like pale patches and old lightning scars on the bag.
    for face in ("top", "left", "right"):
        fx, fy, fw, fh = WHALE["bag"].faces()[face]
        for _ in range(14):
            x, y = rnd.randrange(fw), rnd.randrange(fh)
            for k in range(rnd.randint(2, 6)):
                xx, yy = x + k, y + (k * rnd.choice((0, 1))) // 2
                if 0 <= xx < fw and 0 <= yy < fh:
                    px[fx + xx, fy + yy] = hexc("f8f0e4")
    save_entity(img, "sky_whale")
    save_entity(glow, "sky_whale_glow")
    save_entity(charge, "sky_whale_charge")


# ---------------------------------------------------------------- sulphur colossus
COLOSSUS = {"body": Box(0, 0, 26, 16, 30), "mound": Box(0, 46, 20, 10, 22), "vent": Box(84, 46, 10, 8, 10),
            "rim": Box(84, 64, 6, 3, 6), "head": Box(0, 78, 12, 9, 10), "leg": Box(48, 78, 8, 14, 8),
            "spike": Box(84, 74, 3, 6, 3)}


def colossus():
    img, glow, hot = canvas(128, 128), canvas(128, 128), canvas(128, 128)
    px, gp, hp = img.load(), glow.load(), hot.load()
    n = value_noise(91, 128, 14)
    yellow, ochre, dark = hexc("e8d040"), hexc("b8902a"), hexc("4a3a22")
    for name in ("body", "mound", "head", "leg", "vent"):
        b = COLOSSUS[name]

        def crust(face, x, y, w, h, b=b):
            v = n[(b.v + y) % 128][(b.u + x) % 128]
            if v > 0.62:
                c = mix(yellow, hexc("fff0a0"), (v - 0.62) * 2)
            elif v > 0.4:
                c = mix(ochre, yellow, (v - 0.4) / 0.22)
            else:
                c = mix(dark, ochre, v / 0.4)
            if face == "bottom":
                c = shade(c, 0.6)
            return c
        paint(img, b, crust)
        outline_edges(img, b, hexc("2a1e10"), 0.35)
        # Cracks of red heat between the plates: dim always, bright when it holds heat.
        for face, (fx, fy, fw, fh) in b.faces().items():
            if face == "bottom":
                continue
            for y in range(fh):
                for x in range(fw):
                    v = n[(b.v + y + 40) % 128][(b.u + x + 17) % 128]
                    if 0.48 < v < 0.51:
                        px[fx + x, fy + y] = hexc("6a1a08")
                        gp[fx + x, fy + y] = hexc("c83a10")
                        hp[fx + x, fy + y] = hexc("ffb040")
    paint(img, COLOSSUS["spike"], lambda f, x, y, w, h: mix(hexc("fff4b0"), ochre, y / max(1, h - 1)))
    # The vent's mouth: molten inside.
    paint(img, COLOSSUS["rim"], lambda f, x, y, w, h: hexc("ff6a10") if f == "top" else shade(dark, 1.1))
    paint(glow, COLOSSUS["rim"], lambda f, x, y, w, h: hexc("ff7a20") if f == "top" else None)
    paint(hot, COLOSSUS["rim"], lambda f, x, y, w, h: hexc("ffe080") if f == "top" else hexc("ff8a30"))
    vx, vy, vw, vh = COLOSSUS["vent"].faces()["top"]
    for y in range(2, vh - 2):
        for x in range(2, vw - 2):
            hp[vx + x, vy + y] = hexc("ffc060")
    # Face: three glowing slits.
    fx, fy, fw, fh = COLOSSUS["head"].faces()["front"]
    for sx in (2, 5, 9):
        for y in range(3, 6):
            px[fx + sx, fy + y] = hexc("3a0a04")
            gp[fx + sx, fy + y] = hexc("ff6a10")
            hp[fx + sx, fy + y] = hexc("fff0a0")
    for y in range(fh - 2, fh):
        for x in range(1, fw - 1):
            if x % 2:
                gp[fx + x, fy + y] = hexc("a02a08")
    save_entity(img, "sulfur_colossus")
    save_entity(glow, "sulfur_colossus_glow")
    save_entity(hot, "sulfur_colossus_hot")


# ---------------------------------------------------------------- ice medusa
MEDUSA = {"bell": Box(0, 0, 12, 8, 12), "inner": Box(0, 20, 8, 4, 8), "tentacle": Box(32, 20, 1, 20, 1),
          "arm": Box(40, 20, 2, 12, 2)}


def medusa():
    img, glow = canvas(64, 64), canvas(64, 64)
    gp = glow.load()

    def bell(face, x, y, w, h):
        edge = face in ("left", "right", "front", "back") and y >= h - 2
        rib = face == "top" and (x == w // 2 or y == h // 2 or x == y or x == w - 1 - y)
        a = 150 if edge else 110
        c = hexc("e8f8ff", a) if rib or edge else hexc("8ac8f0", a)
        if face == "bottom":
            c = hexc("5a90c0", 90)
        return c
    paint(img, MEDUSA["bell"], bell)
    paint(img, MEDUSA["inner"], lambda f, x, y, w, h: hexc("c0f0ff", 200) if (x + y) % 3 else hexc("ffffff", 220))
    paint(img, MEDUSA["tentacle"], lambda f, x, y, w, h: hexc("b8e8ff", 170 - y * 4))
    paint(img, MEDUSA["arm"], lambda f, x, y, w, h: hexc("d0f4ff", 190) if y % 3 else hexc("ffffff", 210))
    # The glow: rim lights round the bell's edge, the inner bell, beads down the tentacles.
    for face in ("left", "right", "front", "back"):
        fx, fy, fw, fh = MEDUSA["bell"].faces()[face]
        for x in range(0, fw, 2):
            gp[fx + x, fy + fh - 1] = hexc("9ff0ff")
    paint(glow, MEDUSA["inner"], lambda f, x, y, w, h: hexc("6ad8ff"))
    paint(glow, MEDUSA["tentacle"], lambda f, x, y, w, h: hexc("7ae8ff") if y % 4 == 0 else None)
    save_entity(img, "ice_medusa")
    save_entity(glow, "ice_medusa_glow")


# ---------------------------------------------------------------- dune trap
TRAP = {"head": Box(0, 0, 16, 6, 14), "thorax": Box(0, 20, 20, 8, 18), "jaw": Box(64, 0, 3, 3, 12),
        "tip": Box(64, 16, 2, 2, 8), "bristle": Box(96, 0, 1, 4, 1), "leg": Box(64, 28, 10, 2, 2)}


def dune_trap():
    img, glow = canvas(128, 64), canvas(128, 64)
    px, gp = img.load(), glow.load()
    n = value_noise(33, 128, 12)
    sand, rust, dark = hexc("c87a3a"), hexc("8a4a22"), hexc("3a2214")
    for name in ("head", "thorax", "leg"):
        b = TRAP[name]

        def shell(face, x, y, w, h, b=b):
            v = n[(b.v + y) % 128][(b.u + x) % 128]
            c = mix(rust, sand, v) if face != "bottom" else shade(dark, 1.2)
            if face == "top" and (x % 5 == 0 or y % 4 == 0):
                c = shade(c, 0.75)
            return c
        paint(img, b, shell)
        outline_edges(img, b, dark, 0.35)
    paint(img, TRAP["jaw"], lambda f, x, y, w, h: mix(hexc("3a2a1a"), hexc("6a4a2a"), ((x + y) % 4) / 4))
    paint(img, TRAP["tip"], lambda f, x, y, w, h: mix(hexc("e8d8b0"), hexc("2a1a10"), x / max(1, w - 1))
          if f in ("top", "bottom") else hexc("d8c8a0"))
    paint(img, TRAP["bristle"], lambda f, x, y, w, h: hexc("e0b070") if y == 0 else hexc("6a3a1a"))
    # A cluster of eyes at the front of the head: dull red, glowing when the pit opens.
    fx, fy, fw, fh = TRAP["head"].faces()["front"]
    for ex, ey in ((5, 1), (7, 2), (9, 2), (11, 1), (6, 3), (10, 3)):
        px[fx + ex - 1, fy + ey] = hexc("5a0a0a")
        gp[fx + ex - 1, fy + ey] = hexc("ff3a20")
    tx, ty, tw, th = TRAP["head"].faces()["top"]
    for ex, ey in ((6, 1), (9, 1)):
        px[tx + ex, ty + ey] = hexc("5a0a0a")
        gp[tx + ex, ty + ey] = hexc("ff5a30")
    save_entity(img, "dune_trap")
    save_entity(glow, "dune_trap_glow")


def acid_mote():
    img = canvas(16, 16)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) / 7.5
            if d < 1:
                a = int(255 * (1 - d) ** 1.6)
                px[x, y] = mix(hexc("ffffff", a), hexc("d8f040", a), min(1, d * 1.6))
    save_entity(img, "acid_mote")


# ---------------------------------------------------------------- items
def items():
    from make_textures import OUTLINE
    from make_voyage_assets import item
    o = OUTLINE
    item("lightning_gland", [
        "................",
        "................",
        ".....oooo.......",
        "....oVVVVoo.....",
        "...oVbbbbVVo....",
        "..oVbwbbbbbVo...",
        "..oVbbbWbbbVo...",
        "..oVbbbbWbbVo...",
        "..oVbbbWbbbVo...",
        "..oVbbWbbbbVo...",
        "...oVbbbbbVo....",
        "....oVVVVVo.....",
        ".....oPPPo......",
        "......oPo.......",
        ".......o........",
        "................",
    ], {"o": o, "V": hexc("7a68d8"), "b": hexc("b8c4ff"), "w": hexc("ffffff"), "W": hexc("f0f4ff"),
        "P": hexc("c87a9a")})
    item("bottled_lightning", [
        "................",
        "......oooo......",
        "......oCCo......",
        "......oCCo......",
        ".....oGGGGo.....",
        "....oGbbbbGo....",
        "...oGbbbWbbGo...",
        "...oGbbWbbbGo...",
        "...oGbWWWWbGo...",
        "...oGbbbWbbGo...",
        "...oGbbWbbbGo...",
        "...oGbWbbbbGo...",
        "....oGbbbbGo....",
        ".....oGGGGo.....",
        "......oooo......",
        "................",
    ], {"o": o, "C": hexc("8a6a4a"), "G": hexc("d8e8f0"), "b": hexc("6a70c8"), "W": hexc("ffffff")})
    item("sulfur_heart", [
        "................",
        "................",
        "......oooo......",
        "....ooYYYYoo....",
        "...oYyyyyyyYo...",
        "..oYyyRRRyyyYo..",
        "..oYyRrrrRyyYo..",
        "..oYyRrWrRyyYo..",
        "..oYyRrrrRyyYo..",
        "..oYyyRRRyyyYo..",
        "...oYyyyyyyYo...",
        "....ooYYYYoo....",
        "......oooo......",
        "................",
        "................",
        "................",
    ], {"o": o, "Y": hexc("b8902a"), "y": hexc("e8d040"), "R": hexc("c83a10"), "r": hexc("ff8a30"),
        "W": hexc("fff0a0")})
    item("medusa_gel", [
        "................",
        "................",
        "................",
        ".....oooooo.....",
        "....oBBBBBBo....",
        "...oBbbwbbbBo...",
        "..oBbbbbbbwbBo..",
        "..oBbwbbbbbbBo..",
        "..oBbbbbwbbbBo..",
        "...oBbbbbbbBo...",
        "....ooBBBBoo....",
        "......oooo......",
        "................",
        "................",
        "................",
        "................",
    ], {"o": o, "B": hexc("5a90c0"), "b": hexc("8ac8f0"), "w": hexc("e8f8ff")})
    item("dune_mandible", [
        "................",
        "..........oo....",
        ".........oTTo...",
        "........oTto....",
        ".......oTto.....",
        "......oJto......",
        ".....oJJo.......",
        "....oJJo........",
        "...oJJjo........",
        "..oJJjo.........",
        "..oJjo..........",
        "..oJjo..........",
        "...oJo..........",
        "...oJJo.........",
        "....ooo.........",
        "................",
    ], {"o": o, "J": hexc("6a4a2a"), "j": hexc("3a2a1a"), "T": hexc("e8d8b0"), "t": hexc("b8a880")})


if __name__ == "__main__":
    from make_alien_creatures import spawn_eggs
    choir()
    sky_whale()
    colossus()
    medusa()
    dune_trap()
    acid_mote()
    items()
    spawn_eggs({"sky_whale": ("d8c0a0", "7a68d8"), "sulfur_colossus": ("e8d040", "c83a10"),
                "ice_medusa": ("8ac8f0", "e8f8ff"), "dune_trap": ("c87a3a", "3a2214"),
                "acid_swarm": ("c8d850", "6a7a20")})
    print("giant assets written")
