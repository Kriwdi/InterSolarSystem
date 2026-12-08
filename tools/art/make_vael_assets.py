"""The Vael: the old people who live round Umbra, the black hole at the edge of the Proxima system. Their building
blocks (hull plating, panels, glowing seams and light tiles, hex floors, tinted glass, ribbed pillars, the lumen soil
and moss of their gardens, the glow fronds that grow on them, the habitat console of their suites), the resources of
Proxima c and d they buy (flare crystal and its shards, cryo pearls in the glacier ice), their currency (graviton
chips), the habitat key, lumen fruit, and the Vael themselves (five roles, a glowing layer for their eyes and seams).

Textures, block and item models, blockstates, loot tables, mining tags and language rows; the Java is hand-written
(content/VaelBlocks.java, content/VaelItems.java, creature/Vael.java).

    python3 tools/art/make_vael_assets.py
"""
import json
import math
import random
from pathlib import Path

from PIL import Image

from make_textures import OUTLINE, TEX, hexc, mix, save, shade, value_noise
from make_models import ASSETS, NS, item_from_block, write
from make_creature_textures import Box, new, outline_edges, paint, save_entity

ROOT = Path(__file__).resolve().parents[2]
LOOT = ROOT / "src/main/resources/data/intersolarsystem/loot_table/blocks"
TAGS = ROOT / "src/main/resources/data/minecraft/tags/block/mineable"

HULL = [hexc("15131d"), hexc("1d1a28"), hexc("262234"), hexc("302b40")]
PANEL = [hexc("4a4660"), hexc("57526e"), hexc("635e7c"), hexc("716b8a")]
CYAN = hexc("5ef2ff")
CYAN_DEEP = hexc("1aa8c8")
VIOLET = hexc("b07aff")


def noise_tile(seed, pal, amount=1.0):
    n = value_noise(seed, 16, 4)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.5 + (n[y][x] - 0.5) * amount
            i = min(len(pal) - 2, int(t * (len(pal) - 1)))
            px[x, y] = mix(pal[i], pal[i + 1], t * (len(pal) - 1) - i)
    return img


def bevel(img, hi=1.25, lo=0.7, inset=0):
    px = img.load()
    for i in range(inset, 16 - inset):
        px[i, inset] = shade(px[i, inset], hi)
        px[inset, i] = shade(px[inset, i], hi)
        px[i, 15 - inset] = shade(px[i, 15 - inset], lo)
        px[15 - inset, i] = shade(px[15 - inset, i], lo)


def sheen(img, strength=0.12):
    """An iridescent diagonal sheen: violet to teal across the tile."""
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = (x + y) / 30
            tint = mix(hexc("6a3aa8"), hexc("2a8a9a"), t)
            px[x, y] = mix(px[x, y], tint, strength * (0.5 + 0.5 * math.sin((x - y) * 0.4)))


# ---------------------------------------------------------------- block textures
def vael_hull():
    img = noise_tile(9101, HULL, 0.6)
    sheen(img, 0.14)
    px = img.load()
    for x in range(16):
        px[x, 7] = shade(px[x, 7], 0.75)
    bevel(img)
    return img


def vael_panel():
    img = noise_tile(9102, PANEL, 0.5)
    sheen(img, 0.1)
    px = img.load()
    for (a, b) in ((0, 7), (8, 15)):
        for x in range(16):
            px[x, a] = shade(px[x, a], 1.2)
            px[x, b] = shade(px[x, b], 0.72)
    for y in range(16):
        px[7, y] = shade(px[7, y], 0.8)
    return img


def vael_trim():
    img = vael_hull()
    px = img.load()
    for x in range(16):
        px[x, 7] = CYAN
        px[x, 8] = mix(CYAN, CYAN_DEEP, 0.6)
        px[x, 6] = mix(px[x, 6], CYAN_DEEP, 0.5)
        px[x, 9] = mix(px[x, 9], CYAN_DEEP, 0.4)
    return img


def vael_light():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 7.5
            px[x, y] = mix(hexc("f2feff"), CYAN, d ** 2)
    for i in range(16):
        for (x, y) in ((i, 0), (0, i), (i, 15), (15, i)):
            px[x, y] = HULL[2]
    return img


def vael_floor():
    """Dark hexagons with thin glowing joints."""
    img = noise_tile(9104, [hexc("1a1822"), hexc("221f2c"), hexc("2a2636"), hexc("332e42")], 0.5)
    px = img.load()
    for y in range(16):
        for x in range(16):
            # Hex lattice in 8-pixel cells.
            cx, cy = x % 8, y % 16
            row = (y // 8) % 2
            hx = (x + row * 4) % 8
            hy = y % 8
            edge = hy == 0 or (hx in (0,) and hy < 8)
            if edge:
                px[x, y] = mix(px[x, y], CYAN_DEEP, 0.45)
    return img


def vael_glass():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            if edge:
                px[x, y] = HULL[3]
            else:
                c = mix(hexc("6a4aa8"), hexc("3a9ab0"), (x + y) / 30)
                streak = 1 if (x - y) % 9 == 0 else 0
                px[x, y] = (c[0], c[1], c[2], 150 if streak else 90)
    return img


def vael_pillar():
    img = noise_tile(9106, PANEL, 0.4)
    px = img.load()
    for y in range(16):
        for x in range(16):
            rib = x % 4
            px[x, y] = shade(px[x, y], (1.2, 1.05, 0.9, 0.7)[rib])
        px[7, y] = mix(px[7, y], CYAN, 0.25) if y % 4 == 0 else px[7, y]
    return img


def vael_pillar_top():
    img = noise_tile(9107, PANEL, 0.4)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 5.5 < d < 6.6:
                px[x, y] = shade(px[x, y], 0.7)
            elif d < 1.6:
                px[x, y] = CYAN
    return img


def lumen_soil():
    img = noise_tile(9108, [hexc("10221e"), hexc("16302a"), hexc("1d3c34"), hexc("264a40")], 0.9)
    px = img.load()
    rnd = random.Random(9108)
    for _ in range(9):
        x, y = rnd.randrange(16), rnd.randrange(16)
        px[x, y] = mix(hexc("7affd8"), hexc("3ad0b0"), rnd.random())
    return img


def lumen_moss():
    img = noise_tile(9109, [hexc("0f3a3a"), hexc("15504c"), hexc("1d6660"), hexc("2a7e74")], 1.0)
    px = img.load()
    rnd = random.Random(9109)
    for _ in range(14):
        x, y = rnd.randrange(16), rnd.randrange(16)
        px[x, y] = mix(hexc("b0fff0"), hexc("5af0d0"), rnd.random())
    for x in range(16):
        if rnd.random() < 0.5:
            px[x, 0] = shade(px[x, 0], 1.2)
    return img


def glow_frond():
    """A cross plant: three curling fronds with glowing tips."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    stems = [(4, -0.35), (8, 0.0), (11, 0.4)]
    for (bx, lean) in stems:
        for y in range(15, 2, -1):
            t = (15 - y) / 13
            x = int(round(bx + lean * (15 - y) + 1.2 * math.sin(t * 3.2)))
            if 0 <= x < 16:
                px[x, y] = mix(hexc("1d6a5e"), hexc("3ac8a8"), t)
                if y % 3 == 0 and 0 <= x + 1 < 16:
                    px[x + 1, y] = mix(hexc("2a8a78"), hexc("5af0d0"), t)
        tx = int(round(bx + lean * 12 + 1.2 * math.sin(3.2)))
        for (dx, dy) in ((0, 0), (1, 0), (0, 1), (-1, 0)):
            if 0 <= tx + dx < 16:
                px[tx + dx, 2 + dy] = hexc("c8fff4") if (dx, dy) == (0, 0) else hexc("6affe0")
    return img


def flare_crystal():
    img = noise_tile(9111, [hexc("4a1208"), hexc("7a200c"), hexc("b03a10"), hexc("e8641a")], 1.0)
    px = img.load()
    rnd = random.Random(9111)
    for _ in range(5):
        x, y = rnd.randrange(2, 14), rnd.randrange(4, 16)
        for k in range(rnd.randint(4, 8)):
            if 0 <= y - k < 16:
                c = mix(hexc("ffd080"), hexc("ff7a2a"), k / 8)
                px[x, y - k] = c
                if x + 1 < 16:
                    px[x + 1, y - k] = shade(c, 0.75)
    return img


def cryo_pearl_ice():
    img = noise_tile(9112, [hexc("6aa0c0"), hexc("8ab8d4"), hexc("a8cee4"), hexc("c8e2f2")], 0.8)
    px = img.load()
    rnd = random.Random(9112)
    for _ in range(4):
        cx, cy = rnd.randrange(3, 13), rnd.randrange(3, 13)
        for (dx, dy) in ((0, 0), (1, 0), (0, 1), (1, 1)):
            px[cx + dx, cy + dy] = hexc("f6fbff") if (dx, dy) == (0, 0) else hexc("d8f0ff")
        px[cx - 1, cy] = shade(px[cx - 1, cy], 0.8)
    return img


def console_front():
    img = vael_panel()
    px = img.load()
    for y in range(3, 12):
        for x in range(3, 13):
            px[x, y] = hexc("0a1a22")
    for x in range(4, 12):
        px[x, 5] = CYAN if x < 9 else CYAN_DEEP
        px[x, 7] = CYAN_DEEP
    for (x, y) in ((5, 9), (7, 9), (9, 9)):
        px[x, y] = VIOLET
    for x in range(5, 11):
        px[x, 13] = CYAN
    return img


BLOCKS = {
    # name: (texture fn, tool, light, en, de, hu)
    "vael_hull": (vael_hull, "pickaxe", 0, "Vael Hull Plating", "Vael-Rumpfpanzerung", "Vael hajótestburkolat"),
    "vael_panel": (vael_panel, "pickaxe", 0, "Vael Panel", "Vael-Paneel", "Vael panel"),
    "vael_trim": (vael_trim, "pickaxe", 7, "Vael Glow Seam", "Vael-Leuchtnaht", "Vael fényvarrat"),
    "vael_light": (vael_light, "pickaxe", 15, "Vael Light Tile", "Vael-Leuchtfliese", "Vael fénylap"),
    "vael_floor": (vael_floor, "pickaxe", 0, "Vael Hex Floor", "Vael-Sechseckboden", "Vael hatszögpadló"),
    "vael_glass": (vael_glass, "pickaxe", 0, "Vael Tinted Glass", "Vael-Tönungsglas", "Vael színezett üveg"),
    "vael_pillar": (vael_pillar, "pickaxe", 0, "Vael Pillar", "Vael-Säule", "Vael oszlop"),
    "lumen_soil": (lumen_soil, "shovel", 4, "Lumen Soil", "Lumenerde", "Lumenföld"),
    "lumen_moss": (lumen_moss, "hoe", 6, "Lumen Moss", "Lumenmoos", "Lumenmoha"),
    "flare_crystal": (flare_crystal, "pickaxe", 8, "Flare Crystal", "Flare-Kristall", "Flerkristály"),
    "cryo_pearl_ice": (cryo_pearl_ice, "pickaxe", 0, "Cryo Pearl Ice", "Kryoperlen-Eis", "Kriogyöngyös jég"),
}
DROPS = {"flare_crystal": ("flare_shard", 2, 4), "cryo_pearl_ice": ("cryo_pearl", 1, 2)}
ITEMS = {
    "graviton_chip": ("Graviton Chip", "Gravitonchip", "Gravitonzseton"),
    "flare_shard": ("Flare Shard", "Flare-Splitter", "Flerszilánk"),
    "cryo_pearl": ("Cryo Pearl", "Kryoperle", "Kriogyöngy"),
    "habitat_key": ("Habitat Key", "Habitatschlüssel", "Lakosztálykulcs"),
    "lumen_fruit": ("Lumen Fruit", "Lumenfrucht", "Lumengyümölcs"),
    "singularity_lens": ("Singularity Lens", "Singularitätslinse", "Szingularitáslencse"),
}
ROLES = {
    # role: robe, trim (sash) colour
    "provisioner": ("2a3a2e", "7ae0a0"),
    "artificer": ("2a2440", "5ef2ff"),
    "archivist": ("3a2a20", "f0c070"),
    "builder": ("30303a", "c8c8d8"),
    "concierge": ("3a1a3a", "e07ad8"),
}


def block_assets():
    tags = {"pickaxe": [], "shovel": [], "hoe": []}
    for name, (fn, tool, light, *_names) in BLOCKS.items():
        save(fn(), "block/" + name)
        if name == "vael_pillar":
            save(vael_pillar_top(), "block/vael_pillar_top")
            write(ASSETS / "models/block/vael_pillar.json", {"parent": "minecraft:block/cube_column", "textures": {
                "end": NS + "block/vael_pillar_top", "side": NS + "block/vael_pillar"}})
            write(ASSETS / "blockstates/vael_pillar.json", {"variants": {
                "axis=y": {"model": NS + "block/vael_pillar"},
                "axis=x": {"model": NS + "block/vael_pillar", "x": 90, "y": 90},
                "axis=z": {"model": NS + "block/vael_pillar", "x": 90}}})
        else:
            write(ASSETS / "models/block" / (name + ".json"),
                  {"parent": "minecraft:block/cube_all", "textures": {"all": NS + "block/" + name}})
            write(ASSETS / "blockstates" / (name + ".json"), {"variants": {"": {"model": NS + "block/" + name}}})
        item_from_block(name, "block/" + name)
        tags[tool].append(NS + name)
        loot(name, DROPS.get(name))
    # The glow frond: a cross plant.
    save(glow_frond(), "block/glow_frond")
    write(ASSETS / "models/block/glow_frond.json", {"parent": "minecraft:block/cross",
                                                    "textures": {"cross": NS + "block/glow_frond"}})
    write(ASSETS / "blockstates/glow_frond.json", {"variants": {"": {"model": NS + "block/glow_frond"}}})
    write(ASSETS / "models/item/glow_frond.json", {"parent": "minecraft:item/generated",
                                                   "textures": {"layer0": NS + "block/glow_frond"}})
    write(ASSETS / "items/glow_frond.json", {"model": {"type": "minecraft:model", "model": NS + "item/glow_frond"}})
    loot("glow_frond")
    # The habitat console: a panel block with a screen on its front.
    save(console_front(), "block/habitat_console_front")
    write(ASSETS / "models/block/habitat_console.json", {"parent": "minecraft:block/orientable", "textures": {
        "top": NS + "block/vael_panel", "front": NS + "block/habitat_console_front", "side": NS + "block/vael_panel"}})
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for claimed in ("false", "true"):
            v = {"model": NS + "block/habitat_console"}
            if y:
                v["y"] = y
            variants[f"claimed={claimed},facing={facing}"] = v
    write(ASSETS / "blockstates/habitat_console.json", {"variants": variants})
    item_from_block("habitat_console", "block/habitat_console")
    loot("habitat_console")
    tags["pickaxe"].append(NS + "habitat_console")
    for tool, names in tags.items():
        path = TAGS / (tool + ".json")
        data = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
        for n in names:
            if n not in data["values"]:
                data["values"].append(n)
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(data, indent=2) + "\n")


def loot(name, drop=None):
    if drop:
        item, lo, hi = drop
        entry = {"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": NS + name, "conditions": [{"condition": "minecraft:match_tool",
                                                                          "predicate": {"predicates": {
                                                                              "minecraft:enchantments": [{
                                                                                  "enchantments": "minecraft:silk_touch",
                                                                                  "levels": {"min": 1}}]}}}]},
            {"type": "minecraft:item", "name": NS + item, "functions": [
                {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
                {"function": "minecraft:explosion_decay"}]}]}
    else:
        entry = {"type": "minecraft:item", "name": NS + name}
    data = {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [entry],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": NS + "blocks/" + name}
    if drop:
        data["pools"][0].pop("conditions")
    LOOT.mkdir(parents=True, exist_ok=True)
    (LOOT / (name + ".json")).write_text(json.dumps(data, indent=2) + "\n")


# ---------------------------------------------------------------- items
def outline(img):
    px = img.load()
    pts = [(x, y) for y in range(16) for x in range(16) if px[x, y][3]]
    for (x, y) in pts:
        for (dx, dy) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if 0 <= x + dx < 16 and 0 <= y + dy < 16 and px[x + dx, y + dy][3] == 0:
                px[x + dx, y + dy] = OUTLINE


def item_icon(name):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    if name == "graviton_chip":
        # A hexagonal chip with a ring of light round a dark centre.
        for y in range(16):
            for x in range(16):
                dx, dy = abs(x - 7.5), abs(y - 7.5)
                if dx * 0.6 + dy * 1.0 <= 6.2 and dx <= 6.5:
                    d = math.hypot(x - 7.5, y - 7.5)
                    px[x, y] = HULL[0] if d < 2.0 else CYAN if d < 3.2 else mix(PANEL[3], PANEL[0], d / 7)
    elif name == "flare_shard":
        for k in range(10):
            for w in range(-1, 2):
                x, y = 4 + k // 2 + w + k % 2, 13 - k
                if 0 <= x < 16 and abs(w) <= (1 if k < 7 else 0):
                    px[x, y] = mix(hexc("ffd890"), hexc("d04a12"), (w + 1) / 2 + k / 20)
        px[8, 5] = hexc("ffffff")
    elif name == "cryo_pearl":
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 8)
                if d <= 4.6:
                    px[x, y] = mix(hexc("ffffff"), hexc("7ab4d8"), (d / 4.6) ** 1.5)
        px[6, 6] = px[6, 7] = hexc("ffffff")
    elif name == "habitat_key":
        # A slim key card with a glowing strip.
        for y in range(3, 14):
            for x in range(4, 12):
                px[x, y] = PANEL[1] if x not in (4, 11) and y not in (3, 13) else HULL[2]
        for y in range(5, 12):
            px[6, y] = CYAN
        for (x, y) in ((8, 6), (9, 6), (8, 8), (9, 8), (8, 10)):
            px[x, y] = VIOLET
    elif name == "lumen_fruit":
        for y in range(16):
            for x in range(16):
                d = ((x - 7.5) / 4.8) ** 2 + ((y - 9) / 5.2) ** 2
                if d <= 1:
                    px[x, y] = mix(hexc("b8ffe8"), hexc("2a9a8a"), d)
        for y in (2, 3):
            px[8, y] = hexc("2a5a3a")
        px[9, 3] = hexc("3a8a4a")
        px[6, 7] = hexc("ffffff")
    elif name == "singularity_lens":
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5)
                if d <= 6.5:
                    ring = abs(d - 4.2) < 1.0
                    px[x, y] = hexc("ffd8a0") if ring and (x + y) % 2 else hexc("ff9a4a") if ring \
                        else hexc("05040a") if d < 3.2 else mix(PANEL[2], HULL[1], d / 6.5)
    outline(img)
    save(img, "item/" + name)
    write(ASSETS / "models/item" / (name + ".json"),
          {"parent": "minecraft:item/generated", "textures": {"layer0": NS + "item/" + name}})
    write(ASSETS / "items" / (name + ".json"), {"model": {"type": "minecraft:model", "model": NS + "item/" + name}})


def spawn_egg():
    base, spot = hexc("8c86a8"), CYAN
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random("vael")
    for y in range(16):
        for x in range(16):
            rx = 5.6 if y > 8.8 else 5.6 - (8.8 - y) * 0.18
            if ((x - 7.5) / rx) ** 2 + ((y - 8.8) / 6.8) ** 2 <= 1:
                px[x, y] = shade(base, 1.25 - 0.35 * math.hypot(x - 4, y - 5) / 8)
    for _ in range(8):
        x, y = rnd.randrange(3, 13), rnd.randrange(3, 15)
        if px[x, y][3]:
            px[x, y] = spot
    outline(img)
    save(img, "item/vael_spawn_egg")
    write(ASSETS / "models/item/vael_spawn_egg.json",
          {"parent": "minecraft:item/generated", "textures": {"layer0": NS + "item/vael_spawn_egg"}})
    write(ASSETS / "items/vael_spawn_egg.json",
          {"model": {"type": "minecraft:model", "model": NS + "item/vael_spawn_egg"}})


# ---------------------------------------------------------------- the Vael
def vael(role):
    """Standard 64x64 humanoid layout (the renderer draws them tall and slender): lilac-grey skin with darker
    markings, a high crest, large dark eyes with a cyan glint, a long robe in the role's colour with a sash and
    glowing seams, a mantle over the shoulders."""
    robe_c, sash_c = (hexc(c) for c in ROLES[role])
    skin = hexc("8c86a8")
    mark = hexc("5e5878")
    img = new()
    px = img.load()
    n = value_noise(707, 64, 16)

    def cloth(base, gx=0, gy=0):
        def fn(f, x, y, w, h):
            v = n[(y + gy) % 64][(x + gx) % 64]
            c = shade(base, 0.92 + 0.16 * v)
            if f == "top":
                c = shade(c, 1.08)
            return c
        return fn

    head = Box(0, 0, 8, 8, 8)
    paint(img, head, lambda f, x, y, w, h: shade(skin, 0.95 + 0.1 * n[y][x]) if f != "top"
          else shade(mark, 1.0 + 0.1 * ((x + y) % 2)))
    fx, fy, fw, fh = head.faces()["front"]
    for (ex, ey) in ((1, 3), (2, 3), (1, 4), (2, 4), (5, 3), (6, 3), (5, 4), (6, 4)):
        px[fx + ex, fy + ey] = hexc("0a0a14")
    px[fx + 2, fy + 3] = CYAN
    px[fx + 5, fy + 3] = CYAN
    for (mx, my) in ((3, 1), (4, 1), (3, 6), (4, 6)):
        px[fx + mx, fy + my] = mark
    for x in range(fw):
        px[fx + x, fy] = shade(mark, 0.9)
    for face in ("left", "right"):
        ox, oy, ow, oh = head.faces()[face]
        for y in range(2, 6):
            px[ox + (ow // 2), oy + y] = mark
    outline_edges(img, head, OUTLINE, 0.15)
    # The hat layer: a high crest along the top and back.
    crest = Box(32, 0, 8, 8, 8)
    paint(img, crest, lambda f, x, y, w, h: shade(mark, 0.9 + 0.05 * (y % 2))
          if (f == "top" and 3 <= x <= 4) or (f == "back" and 3 <= x <= 4 and y < 5) else None)
    body = Box(16, 16, 8, 12, 4)
    paint(img, body, cloth(robe_c, 3, 5))
    fx, fy, fw, fh = body.faces()["front"]
    for y in range(fh):
        px[fx + 1 + y // 2 if y < 12 else fx, fy + y] = sash_c  # a diagonal sash
    for y in range(fh):
        px[fx + 7, fy + y] = shade(robe_c, 0.7)
    for x in range(fw):
        px[fx + x, fy + 11] = sash_c
    arms = Box(40, 16, 4, 12, 4)
    paint(img, arms, lambda f, x, y, w, h: shade(skin, 0.95) if y >= h - 2 and f != "top"
          else (sash_c if y == h - 3 else cloth(robe_c, 9, 2)(f, x, y, w, h)))
    legs = Box(0, 16, 4, 12, 4)
    paint(img, legs, lambda f, x, y, w, h: shade(hexc("1a1822"), 1.0) if y >= h - 2
          else cloth(shade(robe_c, 0.85), 2, 8)(f, x, y, w, h))
    # The second layer: the mantle over the shoulders and the robe's skirt.
    jacket = Box(16, 32, 8, 12, 4)
    paint(img, jacket, lambda f, x, y, w, h: shade(robe_c, 1.15) if y < 3 or (f in ("front", "back") and
                                                                              y > 8 and x in (0, 7)) else None)
    paint(img, Box(40, 32, 4, 12, 4), lambda f, x, y, w, h: shade(robe_c, 1.15) if y < 3 else None)
    paint(img, Box(0, 32, 4, 12, 4), lambda f, x, y, w, h: shade(robe_c, 0.95) if y < 9 else None)
    # Left limbs.
    paint(img, Box(32, 48, 4, 12, 4), lambda f, x, y, w, h: shade(skin, 0.95) if y >= h - 2 and f != "top"
          else (sash_c if y == h - 3 else cloth(robe_c, 11, 4)(f, x, y, w, h)))
    paint(img, Box(16, 48, 4, 12, 4), lambda f, x, y, w, h: shade(hexc("1a1822"), 1.0) if y >= h - 2
          else cloth(shade(robe_c, 0.85), 4, 6)(f, x, y, w, h))
    paint(img, Box(48, 48, 4, 12, 4), lambda f, x, y, w, h: shade(robe_c, 1.15) if y < 3 else None)
    paint(img, Box(0, 48, 4, 12, 4), lambda f, x, y, w, h: shade(robe_c, 0.95) if y < 9 else None)
    save_entity(img, "vael_" + role)


def vael_glow():
    """Emissive: the eyes' glint and the sash seams."""
    img = new()
    px = img.load()
    fx, fy, _fw, _fh = Box(0, 0, 8, 8, 8).faces()["front"]
    for (ex, ey) in ((2, 3), (5, 3)):
        px[fx + ex, fy + ey] = CYAN
    bx, by, _bw, bh = Box(16, 16, 8, 12, 4).faces()["front"]
    for y in range(bh):
        if y % 3 == 0:
            px[bx + 1 + y // 2, by + y] = hexc("ffffff", 200)
    save_entity(img, "vael_glow")


def lang_rows():
    rows = []
    for name, (_fn, _tool, _light, en, de, hu) in BLOCKS.items():
        rows.append(f"block.intersolarsystem.{name}|{en}|{de}|{hu}")
    rows.append("block.intersolarsystem.glow_frond|Glow Frond|Leuchtwedel|Fénypáfrány")
    rows.append("block.intersolarsystem.habitat_console|Habitat Console|Habitatkonsole|Lakosztálykonzol")
    for name, (en, de, hu) in ITEMS.items():
        rows.append(f"item.intersolarsystem.{name}|{en}|{de}|{hu}")
    rows.append("item.intersolarsystem.vael_spawn_egg|Vael Spawn Egg|Vael-Spawn-Ei|Vael idézőtojás")
    rows.append("entity.intersolarsystem.vael|Vael|Vael|Vael")
    (Path(__file__).parent / "vael_lang_rows.txt").write_text("\n".join(rows) + "\n")


def main():
    block_assets()
    for name in ITEMS:
        item_icon(name)
    spawn_egg()
    for role in ROLES:
        vael(role)
    vael_glow()
    lang_rows()
    print("vael assets written:", len(BLOCKS) + 2, "blocks,", len(ITEMS) + 1, "items,", len(ROLES), "vael textures")


if __name__ == "__main__":
    main()
