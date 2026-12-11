"""The creatures round Alpha Centauri (section 48): the Deep Choir and the brine eel under Rime's ice, the Burrower
and the cave glider in Hollow; their drops, spawn eggs, the hand resonator, the sonic deterrent and scale plating.

The boxes mirror ChoirModel, BurrowerModel, EelModel and GliderModel (same texOffs and sizes).

    python3 tools/art/make_alien_creatures.py
"""
import math
import random

from PIL import Image

from make_creature_textures import Box, outline_edges, paint, save_entity
from make_textures import OUTLINE, TEX, bevel, hexc, metal_base, mix, save, shade, value_noise
from make_models import ASSETS, NS, box, item_from_block, model, write
from make_voyage_assets import item

FACINGS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def canvas(size):
    return Image.new("RGBA", (size, size), (0, 0, 0, 0))


def hide(seed, top, flank, belly, plates=0, noise=0.12):
    """Armoured skin: noise, plate seams every `plates` pixels, lighter belly, darker top."""
    n = value_noise(seed, 128, 12)
    rnd = random.Random(seed)

    def fn(face, x, y, w, h):
        base = {"top": top, "bottom": belly}.get(face, flank)
        if face in ("left", "right") and y > h * 0.6:
            base = mix(flank, belly, (y - h * 0.6) / (h * 0.4))
        f = 1 + (n[y % 128][(x * 3 + y) % 128] - 0.5) * 2 * noise
        if plates and (x % plates == 0 or y % plates == 0):
            f *= 0.78
        if plates and (x % plates == 1 and y % plates == 1):
            f *= 1.15
        return shade(base, f * rnd.uniform(0.97, 1.03))
    return fn


# ---------------------------------------------------------------- Deep Choir
CHOIR_BOXES = {"head": Box(0, 0, 14, 10, 16), "seg0": Box(60, 0, 16, 12, 16), "seg1": Box(0, 28, 14, 11, 16),
               "seg2": Box(60, 28, 12, 9, 14), "seg3": Box(0, 56, 9, 7, 12), "jaw": Box(42, 56, 12, 3, 12),
               "ridge": Box(90, 56, 2, 4, 10), "tail": Box(0, 76, 20, 1, 10), "fin": Box(60, 76, 14, 1, 8)}


def choir():
    img = canvas(128)
    glow = canvas(128)
    song = canvas(128)
    gp, sp = glow.load(), song.load()
    top, flank, belly = hexc("4a5a68"), hexc("8a9aa4"), hexc("d4dcd8")
    for name, b in CHOIR_BOXES.items():
        if name == "ridge":
            paint(img, b, lambda f, x, y, w, h: shade(hexc("2e3842"), 1.0 + 0.15 * (y % 2)))
        elif name in ("tail", "fin"):
            paint(img, b, lambda f, x, y, w, h: shade(mix(flank, top, 0.5), 0.9 + 0.2 * ((x // 2) % 2))
                  if f in ("top", "bottom") else shade(top, 0.8))
        elif name == "jaw":
            paint(img, b, lambda f, x, y, w, h: hexc("3a1c24") if f == "top" else shade(belly, 0.9))
        else:
            paint(img, b, hide(sum(map(ord, name)), top, flank, belly, plates=4))
            outline_edges(img, b, hexc("1a2028"), 0.3)
    px = img.load()
    # Flank lights: a row of round lamps along both sides of each body segment, two of them on the head.
    for name in ("head", "seg0", "seg1", "seg2", "seg3"):
        b = CHOIR_BOXES[name]
        for face in ("left", "right"):
            fx, fy, fw, fh = b.faces()[face]
            row = fy + int(fh * 0.55)
            for x in range(1, fw - 1, 3):
                px[fx + x, row] = hexc("c8fff4")
                gp[fx + x, row] = hexc("7ff0e0")
                sp[fx + x, row] = hexc("e0fffa")
                if row + 1 < fy + fh:
                    gp[fx + x, row + 1] = hexc("2a7a70")
                    sp[fx + x, row + 1] = hexc("9ff8ee")
    # Eyes: small and deep-set, at the front corners.
    fx, fy, fw, fh = CHOIR_BOXES["head"].faces()["front"]
    for ex in (2, fw - 3):
        px[fx + ex, fy + 3] = hexc("0a0c10")
        gp[fx + ex, fy + 3] = hexc("9ff8ee")
    # Throat: glows while it sings.
    tx, ty, tw, th = CHOIR_BOXES["jaw"].faces()["top"]
    for y in range(th):
        for x in range(tw):
            if 2 <= x < tw - 2 and 2 <= y < th - 1:
                sp[tx + x, ty + y] = mix(hexc("7ff0e0"), hexc("204a60"), y / th)
    save_entity(img, "deep_choir")
    save_entity(glow, "deep_choir_glow")
    save_entity(song, "deep_choir_song")


# ---------------------------------------------------------------- Burrower
BURROWER_BOXES = {"head": Box(0, 0, 16, 16, 10), "seg0": Box(52, 0, 15, 15, 12), "seg1": Box(0, 27, 14, 14, 12),
                  "seg2": Box(52, 27, 13, 13, 12), "seg3": Box(0, 54, 12, 12, 12), "seg4": Box(48, 54, 11, 11, 12),
                  "mandible": Box(0, 80, 4, 4, 10), "tail": Box(28, 80, 8, 8, 10)}


def burrower():
    img = canvas(128)
    glow = canvas(128)
    gp = glow.load()
    top, flank, belly = hexc("5a4030"), hexc("7a5a40"), hexc("a88a68")
    for name, b in BURROWER_BOXES.items():
        if name == "mandible":
            paint(img, b, lambda f, x, y, w, h: shade(hexc("e8dcc0"), 1.1 - 0.4 * (x / max(1, w)) if f != "front"
                                                      else 0.7))
            continue
        n = value_noise(sum(map(ord, name)) * 7, 64, 6)

        def ring(f, x, y, w, h, n=n):
            # Ring segments: a dark groove every four pixels along the body, bristles between.
            c = {"top": top, "bottom": belly}.get(f, flank)
            along = y if f in ("left", "right", "front", "back") else x
            k = 1 + (n[y % 64][x % 64] - 0.5) * 0.35
            if f not in ("front", "back") and along % 4 == 0:
                k *= 0.62
            if (x * 7 + y * 3) % 11 == 0:
                k *= 1.25
            return shade(c, k)
        paint(img, b, ring)
        outline_edges(img, b, hexc("20140c"), 0.35)
    px = img.load()
    # Head front: the mouth, a ring of teeth round a glowing throat.
    fx, fy, fw, fh = BURROWER_BOXES["head"].faces()["front"]
    cx, cy = fw / 2 - 0.5, fh / 2 - 0.5
    for y in range(fh):
        for x in range(fw):
            r = math.hypot(x - cx, y - cy)
            if r < 3.2:
                px[fx + x, fy + y] = mix(hexc("ff9a3a"), hexc("6a1a0a"), r / 3.2)
                gp[fx + x, fy + y] = mix(hexc("ffb060"), hexc("802a10"), r / 3.2)
            elif r < 5.2:
                a = math.atan2(y - cy, x - cx)
                tooth = math.cos(a * 10) > 0.2
                px[fx + x, fy + y] = hexc("f0e6cc") if tooth else hexc("2a1008")
            elif r < 6.4:
                px[fx + x, fy + y] = hexc("4a1a14")
    # Glowing pores along the flanks (heat from the deep).
    rnd = random.Random(5)
    for name in ("seg0", "seg1", "seg2", "seg3", "seg4"):
        for face in ("left", "right", "top"):
            bx, by, bw, bh = BURROWER_BOXES[name].faces()[face]
            for _ in range(4):
                x, y = bx + rnd.randrange(1, bw - 1), by + rnd.randrange(1, bh - 1)
                px[x, y] = hexc("ff8a2a")
                gp[x, y] = hexc("ff7a20")
    save_entity(img, "burrower")
    save_entity(glow, "burrower_glow")


# ---------------------------------------------------------------- brine eel and cave glider
def eel():
    img = canvas(64)
    glow = canvas(64)
    gp = glow.load()
    pale, dark = hexc("b8c8cc"), hexc("4a6a78")
    for b in (Box(0, 0, 3, 3, 4), Box(0, 8, 3, 3, 6), Box(20, 8, 2, 2, 6)):
        paint(img, b, lambda f, x, y, w, h: shade(dark if f == "top" else pale if f == "bottom" else
                                                  mix(dark, pale, y / max(1, h)), 0.95 + 0.1 * ((x + y) % 2)))
    px = img.load()
    fx, fy, fw, fh = Box(0, 0, 3, 3, 4).faces()["front"]
    px[fx, fy] = px[fx + 2, fy] = hexc("101418")
    gp[fx, fy] = gp[fx + 2, fy] = hexc("8ff8ff")
    for b in (Box(0, 18, 0, 4, 5), Box(20, 18, 0, 2, 12)):
        for face in ("left", "right"):
            bx, by, bw, bh = b.faces()[face]
            for y in range(bh):
                for x in range(bw):
                    px[bx + x, by + y] = hexc("6ab8c8", 200)
                    if y == 0 or x % 3 == 0:
                        gp[bx + x, by + y] = hexc("4ff0ff")
    save_entity(img, "brine_eel")
    save_entity(glow, "brine_eel_glow")


def glider():
    img = canvas(64)
    glow = canvas(64)
    gp = glow.load()
    skin, under = hexc("3a3048"), hexc("8a7a90")
    paint(img, Box(0, 0, 6, 2, 8), lambda f, x, y, w, h: shade(under if f == "bottom" else skin,
                                                               0.9 + 0.2 * ((x * 3 + y) % 4) / 3))
    paint(img, Box(0, 30, 4, 2, 3), lambda f, x, y, w, h: shade(skin, 1.05))
    paint(img, Box(32, 0, 1, 1, 10), lambda f, x, y, w, h: shade(skin, 0.8))
    px = img.load()
    fx, fy, fw, fh = Box(0, 30, 4, 2, 3).faces()["front"]
    for x in range(4):
        px[fx + x, fy] = hexc("ffd25a")
        gp[fx + x, fy] = hexc("ffe08a")
    for b, span in ((Box(0, 12, 7, 0, 9), 0), (Box(0, 22, 7, 0, 7), 7)):
        for face in ("top", "bottom"):
            bx, by, bw, bh = b.faces()[face]
            for y in range(bh):
                for x in range(bw):
                    u = (x + span) / 14
                    edge = (bh / 2) * (1 - 0.5 * u * u)
                    if abs(y + 0.5 - bh / 2) > edge:
                        continue
                    c = mix(skin, hexc("6a4a7a"), u)
                    if (x + span) % 3 == 0:
                        c = shade(c, 0.7)  # finger bones
                    if face == "bottom":
                        c = shade(mix(c, under, 0.4), 1.0)
                    px[bx + x, by + y] = c
                    if face == "bottom" and (x + span) % 3 == 0 and y % 2 == 0:
                        gp[bx + x, by + y] = hexc("8a5aff")
    save_entity(img, "cave_glider")
    save_entity(glow, "cave_glider_glow")


# ---------------------------------------------------------------- items
def items():
    o = OUTLINE
    item("leviathan_scale", [
        "................",
        "................",
        ".....oooooo.....",
        "....oHHHHHHo....",
        "...oHsssssSSo...",
        "..oHsssssssSSo..",
        "..oHssLsssssSo..",
        "..oHssLLssssSo..",
        "..oHsssLLsssSo..",
        "...oHsssLssSo...",
        "...oHssssssSo...",
        "....oHsssSSo....",
        ".....oHsSSo.....",
        "......oSSo......",
        ".......oo.......",
        "................",
    ], {"o": o, "H": hexc("d4dcd8"), "s": hexc("8a9aa4"), "S": hexc("4a5a68"), "L": hexc("c8fff4")})
    item("choir_pearl", [
        "................",
        "................",
        "................",
        "......oooo......",
        "....ooWWccoo....",
        "...oWWwccccco...",
        "...oWwccccccbo..",
        "..oWcccccccccbo.",
        "..ocwcccccccbbo.",
        "..occcccccccbbo.",
        "...occcccccbbo..",
        "...oocccccbboo..",
        ".....oobbboo....",
        ".......ooo......",
        "................",
        "................",
    ], {"o": o, "W": hexc("ffffff"), "w": hexc("e0fffa"), "c": hexc("9ff8ee"), "b": hexc("4aa8a0")})
    item("burrower_tooth", [
        "................",
        "..........oo....",
        ".........oWWo...",
        "........oWwwo...",
        ".......oWwwbo...",
        "......oWwwbo....",
        ".....oWwwbo.....",
        "....oWwwbbo.....",
        "...oWwwbbo......",
        "..oWwwbbo.......",
        "..oWwbbo........",
        ".orrrrbo........",
        ".orRRro.........",
        "..oooo..........",
        "................",
        "................",
    ], {"o": o, "W": hexc("fffaf0"), "w": hexc("e8dcc0"), "b": hexc("b0a080"), "r": hexc("7a3020"),
        "R": hexc("a84a30")})
    item("worm_hide", [
        "................",
        "................",
        "...oooooooooo...",
        "..oHHhHHHhHHHo..",
        "..oddddddddddo..",
        "..oHHHhHHHHhHo..",
        "..oddddddddddo..",
        "..oHhHHHHhHHHo..",
        "..oddddddddddo..",
        "..oHHHHhHHHHho..",
        "..oddddddddddo..",
        "...oHHHhHHHHo...",
        "....oooooooo....",
        "................",
        "................",
        "................",
    ], {"o": o, "H": hexc("8a6a4a"), "h": hexc("ff8a2a"), "d": hexc("5a4030")})
    item("glider_membrane", [
        "................",
        "................",
        ".oo.........oo..",
        ".oMoo.....ooMo..",
        ".oMmMoo.ooMmMo..",
        "..oMmmMoMmmMo...",
        "..oMmmmMmmmMo...",
        "...oMmmMmmMo....",
        "...oMmmMmmMo....",
        "....oMmMmMo.....",
        "....oMmMmMo.....",
        ".....oMMMo......",
        "......ooo.......",
        "................",
        "................",
        "................",
    ], {"o": o, "M": hexc("3a3048"), "m": hexc("8a6aa0")})
    eel_rows = [
        "................",
        "................",
        "................",
        "..........oo....",
        ".........oSSo...",
        "........oSssoo..",
        "..oo...oSsso.eo.",
        ".oSSo.oSsso..oo.",
        ".oSssoSsso......",
        "..oSsssso.......",
        "...oSsso........",
        "....ooo.........",
        "................",
        "................",
        "................",
        "................",
    ]
    item("raw_brine_eel", eel_rows, {"o": o, "S": hexc("4a6a78"), "s": hexc("b8c8cc"), "e": hexc("8ff8ff")})
    item("cooked_brine_eel", eel_rows, {"o": o, "S": hexc("6a4020"), "s": hexc("c8905a"), "e": hexc("2a1a10")})
    item("hand_resonator", [
        "................",
        "...........oo...",
        "..........oCco..",
        ".........oCccco.",
        "........oCccco..",
        ".......oCccco...",
        "......ommmo.....",
        ".....omMmo......",
        "....omMmo.......",
        "...ogggo........",
        "..ogGgo.........",
        ".ogGgo..........",
        ".oggo...........",
        "..oo............",
        "................",
        "................",
    ], {"o": o, "C": hexc("e0fffa"), "c": hexc("9ff8ee"), "m": hexc("8d959c"), "M": hexc("c8cdd0"),
        "g": hexc("3a2a24"), "G": hexc("6a4a3a")}, handheld=True)
    item("tooth_blade", [
        "................",
        "............ooo.",
        "...........oWwo.",
        "..........oWwbo.",
        ".........oWwbo..",
        "........oWwbo...",
        ".......oWwbo....",
        "......oWwbo.....",
        "..oo.oWwbo......",
        "..oroWwbo.......",
        "...oroboo.......",
        "...ogroo........",
        "..ogGo.ro.......",
        ".ogGo...oo......",
        ".ooo............",
        "................",
    ], {"o": o, "W": hexc("fffaf0"), "w": hexc("e8dcc0"), "b": hexc("b0a080"), "r": hexc("8d959c"),
        "g": hexc("3a2a24"), "G": hexc("6a4a3a")}, handheld=True)


def spawn_eggs(eggs=None):
    eggs = eggs or {"deep_choir": ("8a9aa4", "7ff0e0"), "burrower": ("7a5a40", "ff8a2a"),
                    "brine_eel": ("b8c8cc", "4a6a78"), "cave_glider": ("3a3048", "ffd25a")}
    for name, (a, b) in eggs.items():
        base, spot = hexc(a), hexc(b)
        rnd = random.Random(name)
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        px = img.load()
        for y in range(16):
            for x in range(16):
                cx, cy = 7.5, 8.8
                rx = 5.6 if y > cy else 5.6 - (cy - y) * 0.18
                d = ((x - cx) / rx) ** 2 + ((y - cy) / 6.8) ** 2
                if d <= 1.0:
                    px[x, y] = shade(base, 1.25 - 0.35 * ((x - 4) ** 2 + (y - 5) ** 2) ** 0.5 / 8)
        for _ in range(9):
            x, y = rnd.randrange(3, 13), rnd.randrange(3, 15)
            if px[x, y][3]:
                px[x, y] = spot
        out = img.copy()
        op = out.load()
        for y in range(16):
            for x in range(16):
                if not px[x, y][3] and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and px[x + dx, y + dy][3]
                                           for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    op[x, y] = OUTLINE
        save(out, "item/" + name + "_spawn_egg")
        egg = name + "_spawn_egg"
        write(ASSETS / f"models/item/{egg}.json", {"parent": "minecraft:item/generated",
                                                   "textures": {"layer0": NS + "item/" + egg}})
        write(ASSETS / f"items/{egg}.json", {"model": {"type": "minecraft:model", "model": NS + "item/" + egg}})


# ---------------------------------------------------------------- blocks
def deterrent():
    side = metal_base(4848, light=2)
    p = side.load()
    for y in range(16):
        for x in range(16):
            p[x, y] = mix(p[x, y], hexc("3a4450"), 0.5)
    for y in (4, 11):
        for x in range(16):
            p[x, y] = shade(p[x, y], 0.7)
    bevel(side, 0, 0, 15, 15)
    save(side, "block/sonic_deterrent_side")
    for lit in (False, True):
        horn = Image.new("RGBA", (16, 16))
        h = horn.load()
        for y in range(16):
            for x in range(16):
                r = math.hypot(x - 7.5, y - 7.5)
                c = shade(hexc("5a6470"), 1.1 - r / 14)
                if r < 7.5 and int(r) % 2 == 0:
                    c = shade(c, 0.75)  # concentric ribs of the horn
                if r < 2.6:
                    c = mix(hexc("9ff8ee") if lit else hexc("3a5a58"), hexc("e0fffa") if lit else hexc("2a3a3a"),
                            1 - r / 2.6)
                h[x, y] = c
        bevel(horn, 0, 0, 15, 15, hi=1.2, lo=0.7)
        save(horn, "block/sonic_deterrent_horn" + ("_on" if lit else ""))
    top = metal_base(4849, light=2)
    bevel(top, 0, 0, 15, 15)
    save(top, "block/sonic_deterrent_top")
    for lit in (False, True):
        suffix = "_on" if lit else ""
        t = {"particle": "block/sonic_deterrent_side", "side": "block/sonic_deterrent_side",
             "top": "block/sonic_deterrent_top", "horn": "block/sonic_deterrent_horn" + suffix}
        model("block/sonic_deterrent" + suffix, t, [
            box((3, 0, 3), (13, 3, 13), {"north": "side", "south": "side", "east": "side", "west": "side",
                                         "up": "top", "down": "top"}),
            box((5, 3, 5), (11, 9, 11), "side"),
            box((3, 9, 2), (13, 14, 13), {"north": "horn", "south": "side", "east": "side", "west": "side",
                                          "up": "top", "down": "side"}),
        ])
    variants = {}
    for charge in range(13):
        for f, y in FACINGS:
            v = {"model": NS + "block/sonic_deterrent" + ("_on" if charge else "")}
            if y:
                v["y"] = y
            variants[f"charge={charge},facing={f}"] = v
    write(ASSETS / "blockstates/sonic_deterrent.json", {"variants": variants})
    item_from_block("sonic_deterrent", "block/sonic_deterrent_on")


def scale_plating():
    img = Image.new("RGBA", (16, 16))
    p = img.load()
    rnd = random.Random(77)
    for y in range(16):
        for x in range(16):
            # Overlapping scales: rows of arcs, each scale lighter at its free edge.
            row = y // 4
            xx = (x + (2 if row % 2 else 0)) % 4
            yy = y % 4
            d = math.hypot(xx - 1.5, yy - 0.0)
            c = mix(hexc("4a5a68"), hexc("d4dcd8"), min(1.0, yy / 3.5))
            if d > 2.2 and yy > 1:
                c = shade(c, 0.7)
            p[x, y] = shade(c, rnd.uniform(0.94, 1.06))
    save(img, "block/scale_plating")
    write(ASSETS / "models/block/scale_plating.json", {"parent": "minecraft:block/cube_all",
                                                       "textures": {"all": NS + "block/scale_plating"}})
    write(ASSETS / "blockstates/scale_plating.json", {"variants": {"": {"model": NS + "block/scale_plating"}}})
    item_from_block("scale_plating", "block/scale_plating")


if __name__ == "__main__":
    # choir(): redrawn in make_giants.py
    burrower()
    eel()
    glider()
    items()
    spawn_eggs()
    deterrent()
    scale_plating()
    print("alien creature assets written")
