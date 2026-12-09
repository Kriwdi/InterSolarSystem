"""Weathering for the structures: worn variants of the materials they are built of, and the processors that mix them in.

Two ways to break the monotony of a wall of one texture:

1. The mod's own building blocks (floor tiles, wall tiles, asphalt, office carpet, terminal floor, cracked and sooty
   concrete) get random texture variants in their blockstates: a cracked tile, a missing one, a tar patch, an oil
   stain, a water-stained carpet... Derived from the block's own texture so they match.
2. New worn blocks for the vanilla materials the structures use most (light grey, grey and white concrete, bricks,
   spruce planks, glass) and for the station hull; processor lists mix them in when a structure is placed:
   earth_weathering for every dead-Earth structure (its template pools), space_wear for the sites on other worlds
   (space/SiteTemplates).

Writes textures, models, blockstates, item models, loot tables, the processor lists, the pools' processors, and
prints the translation rows (key|en|de|hu) for tools/add_lang_rows.py. The blocks are registered in
content/WeatheredBlocks.java.

    python3 tools/art/make_weathering_assets.py > /tmp/rows.txt
"""
import json
import random
from pathlib import Path

from PIL import Image

from make_textures import TEX, hexc, mix, save, shade
from make_models import ASSETS, NS, write

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "src/main/resources/data/intersolarsystem"


# ---------------------------------------------------------------- damage helpers

def noise(seed, a, b, amount=0.5):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = mix(hexc(a), hexc(b), rnd.random() * amount)
    return img, px, rnd


def load(name):
    img = Image.open(TEX / "block" / (name + ".png")).convert("RGBA")
    return img, img.load()


def crack(px, rnd, x, y, steps, colour, down=0.7):
    for _ in range(steps):
        if 0 <= x < 16 and 0 <= y < 16:
            px[x, y] = colour
            # A lighter lip on one side of the crack.
            if x + 1 < 16 and rnd.random() < 0.4:
                px[x + 1, y] = shade(px[x + 1, y], 1.08)
        x += rnd.choice((-1, 0, 1))
        y += 1 if rnd.random() < down else 0


def stain(px, cx, cy, r, colour, strength, rnd, ring=False):
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5 + rnd.uniform(-0.6, 0.6)
            if d < r:
                f = strength * (1 - d / r) if not ring else strength * max(0.0, 1 - abs(d - r * 0.8) * 1.4)
                px[x, y] = mix(px[x, y], hexc(colour), max(0.0, min(1.0, f)))


def streaks(px, rnd, colour, count, top=0, strength=0.45, length=(5, 14)):
    """Water or rust running down from the top edge (or from a line)."""
    for _ in range(count):
        x = rnd.randrange(16)
        ln = rnd.randint(*length)
        for i in range(ln):
            y = top + i
            if y >= 16:
                break
            f = strength * (1 - i / ln)
            px[x, y] = mix(px[x, y], hexc(colour), f)
            if rnd.random() < 0.15 and x + 1 < 16:
                x += 1


def specks(px, rnd, colours, n):
    for _ in range(n):
        px[rnd.randrange(16), rnd.randrange(16)] = hexc(rnd.choice(colours))


def dust(px, rnd, colour, amount):
    for y in range(16):
        for x in range(16):
            px[x, y] = mix(px[x, y], hexc(colour), amount * rnd.random())


# ---------------------------------------------------------------- 1. variants of the mod's own blocks

def variants():
    out = {}

    img, px = load("floor_tiles")
    rnd = random.Random(101)
    crack(px, rnd, 5, 4, 7, hexc("6d6d66"), 0.6)
    stain(px, 11, 11, 3.5, "a79f86", 0.35, rnd)
    save(img, "block/floor_tiles_2")
    img, px = load("floor_tiles")
    rnd = random.Random(102)
    for y in range(5, 8):
        for x in range(9, 12):
            px[x, y] = mix(hexc("6b6a64"), hexc("57564f"), rnd.random())  # a missing tile, the screed under it
    specks(px, rnd, ["8c8a80", "7b7970"], 5)
    dust(px, rnd, "b3ad99", 0.18)
    save(img, "block/floor_tiles_3")
    out["floor_tiles"] = (["floor_tiles", "floor_tiles_2", "floor_tiles_3"], [5, 2, 1], False)

    img, px = load("wall_tiles")
    rnd = random.Random(103)
    for y in range(1, 5):
        for x in range(1, 5):
            px[x, y] = mix(hexc("8c8b84"), hexc("74736c"), rnd.random())
    streaks(px, rnd, "6b5b3f", 3, top=5, strength=0.35)
    save(img, "block/wall_tiles_2")
    out["wall_tiles"] = (["wall_tiles", "wall_tiles_2"], [4, 1], False)

    img, px = load("asphalt")
    rnd = random.Random(104)
    for y in range(3, 12):
        for x in range(4, 13):
            px[x, y] = mix(hexc("1d1d1e"), hexc("2a2a2b"), rnd.random() * 0.6)  # a tar patch
    for x in range(4, 13):
        px[x, 3] = mix(px[x, 3], hexc("141414"), 0.5)
        px[x, 11] = mix(px[x, 11], hexc("141414"), 0.5)
    for y in range(3, 12):
        px[4, y] = mix(px[4, y], hexc("141414"), 0.5)
        px[12, y] = mix(px[12, y], hexc("141414"), 0.5)
    save(img, "block/asphalt_2")
    img, px = load("asphalt")
    rnd = random.Random(105)
    stain(px, 8, 9, 5, "0f0f12", 0.6, rnd)
    for (x, y, c) in ((6, 8, "3b3550"), (9, 10, "2e3f3c"), (8, 7, "40394a")):
        px[x, y] = hexc(c)  # the sheen of oil
    save(img, "block/asphalt_3")
    out["asphalt"] = (["asphalt", "asphalt_2", "asphalt_3"], [5, 1, 1], True)

    img, px = load("office_carpet")
    rnd = random.Random(106)
    stain(px, 7, 8, 6.5, "5e5440", 0.55, rnd, ring=True)
    save(img, "block/office_carpet_2")
    img, px = load("office_carpet")
    rnd = random.Random(107)
    for y in range(16):
        for x in range(5, 11):
            px[x, y] = shade(px[x, y], 1.0 + 0.18 * rnd.random())  # worn along the walkway
    specks(px, rnd, ["7a7a72", "2b2b2b", "8b8a7e"], 6)
    save(img, "block/office_carpet_3")
    out["office_carpet"] = (["office_carpet", "office_carpet_2", "office_carpet_3"], [4, 1, 2], True)

    img, px = load("terminal_floor")
    rnd = random.Random(108)
    for _ in range(4):
        x, y = rnd.randrange(2, 14), rnd.randrange(2, 14)
        for i in range(rnd.randint(2, 4)):
            if x + i < 16:
                px[x + i, y] = shade(px[x + i, y], 0.82)  # scuff marks
    stain(px, 4, 12, 2.5, "6e6650", 0.4, rnd)
    save(img, "block/terminal_floor_2")
    out["terminal_floor"] = (["terminal_floor", "terminal_floor_2"], [3, 1], False)

    img, px = load("cracked_concrete")
    img2, px2, rnd = noise(109, "9a9a96", "7c7c78")
    crack(px2, rnd, 1, 3, 12, hexc("4f4f4c"), 0.5)
    crack(px2, rnd, 9, 0, 16, hexc("4f4f4c"), 0.85)
    stain(px2, 12, 12, 3, "6e5a3e", 0.3, rnd)
    save(img2, "block/cracked_concrete_2")
    out["cracked_concrete"] = (["cracked_concrete", "cracked_concrete_2"], [1, 1], True)

    img, px, rnd = noise(110, "8e8d89", "6c6b67")
    for x in range(16):
        top = 10 - abs(x - 8) // 2 + rnd.randint(-1, 1)
        for y in range(top, 16):
            px[x, y] = mix(px[x, y], hexc("1b1a18"), min(0.8, 0.25 + 0.6 * (y - top) / 16 + rnd.random() * 0.15))
    save(img, "block/sooty_concrete_2")
    out["sooty_concrete"] = (["sooty_concrete", "sooty_concrete_2"], [1, 1], False)

    for block, (models, weights, rotate) in out.items():
        entries = []
        for m, w in zip(models, weights):
            if m != block:
                write(ASSETS / "models/block" / (m + ".json"),
                      {"parent": "minecraft:block/cube_all", "textures": {"all": NS + "block/" + m}})
            if rotate:
                for y in (0, 90, 180, 270):
                    e = {"model": NS + "block/" + m, "weight": w}
                    if y:
                        e["y"] = y
                    entries.append(e)
            else:
                entries.append({"model": NS + "block/" + m, "weight": w})
        write(ASSETS / "blockstates" / (block + ".json"), {"variants": {"": entries}})
    return out


# ---------------------------------------------------------------- 2. new worn blocks

def tex_weathered_concrete():
    # Light grey concrete with the skin weathered off: pits, exposed aggregate, a hairline.
    for i, seed in enumerate((201, 202)):
        img, px, rnd = noise(seed, "7f7f76", "6f6f66", 0.6)
        for _ in range(14):
            x, y = rnd.randrange(16), rnd.randrange(16)
            px[x, y] = hexc(rnd.choice(["5b5b54", "93928a", "a29f94", "66655d"]))  # pits and pebbles
        if i == 1:
            crack(px, rnd, rnd.randrange(3, 13), 0, 10, hexc("4e4e48"), 0.8)
        save(img, "block/weathered_concrete" + ("" if i == 0 else "_2"))


def tex_streaked_concrete():
    img, px, rnd = noise(203, "7f7f76", "727269", 0.45)
    streaks(px, rnd, "55554e", 6, strength=0.5)
    streaks(px, rnd, "7a5630", 2, strength=0.45, length=(4, 9))  # rust from a bolt above
    for x in range(16):
        px[x, 0] = shade(px[x, 0], 0.85)
    save(img, "block/streaked_concrete")


def tex_worn_gray_concrete():
    img, px, rnd = noise(204, "383b3f", "2c2e31", 0.6)
    for _ in range(10):
        x, y = rnd.randrange(16), rnd.randrange(16)
        px[x, y] = hexc(rnd.choice(["4a4d51", "54575a", "24262a"]))
    streaks(px, rnd, "6a6a64", 3, strength=0.25)  # salt and ash run down it
    crack(px, rnd, 11, 5, 8, hexc("1c1d1f"), 0.7)
    save(img, "block/worn_gray_concrete")


def tex_stained_white_concrete():
    img, px, rnd = noise(205, "cdd2d2", "bfc4c3", 0.5)
    for y in range(16):
        for x in range(16):
            px[x, y] = mix(px[x, y], hexc("b6ad8c"), 0.25 * y / 15 + 0.05 * rnd.random())  # yellowed, worst low
    streaks(px, rnd, "8f8770", 4, strength=0.4)
    stain(px, 3, 13, 3, "7c7566", 0.3, rnd)
    save(img, "block/stained_white_concrete")


def tex_weathered_bricks():
    img, px, rnd = noise(206, "8f5a48", "7b4a3a", 0.5)
    mortar = hexc("a8a196")
    for y in range(16):
        for x in range(16):
            row = y // 4
            if y % 4 == 3 or (x + (4 if row % 2 else 0)) % 8 == 7:
                px[x, y] = mix(mortar, hexc("8c8578"), rnd.random() * 0.5)
    # Spalled faces, a brick gone, soot from below.
    for (bx, by) in ((1, 0), (9, 8)):
        for y in range(by, by + 3):
            for x in range(bx, bx + 5):
                px[x, y] = mix(hexc("a77561"), hexc("6e4434"), rnd.random())
    for y in range(4, 7):
        for x in range(4, 11):
            px[x, y] = mix(hexc("3d2b24"), hexc("2a1e1a"), rnd.random())  # the hole
    for x in range(16):
        top = rnd.randint(9, 14)
        for y in range(top, 16):
            px[x, y] = mix(px[x, y], hexc("1e1a18"), 0.35 * (y - top + 1) / (16 - top + 1))
    save(img, "block/weathered_bricks")


def tex_rotten_planks():
    img, px, rnd = noise(207, "6a5a48", "5a4b3b", 0.5)
    for y in range(16):
        for x in range(16):
            if y % 4 == 0:
                px[x, y] = hexc("3a3127")  # board gaps
            elif (x * 3 + y * 7 + rnd.randrange(3)) % 11 == 0:
                px[x, y] = shade(px[x, y], 0.82)  # grain
    for (x, y) in ((3, 2), (12, 9)):
        stain(px, x, y, 2.2, "2b241c", 0.7, rnd)  # rot
    for y in range(5, 8):
        px[9, y] = hexc("2c241b")  # a split board
    dust(px, rnd, "7c786c", 0.25)
    save(img, "block/rotten_planks")


def tex_dusty_glass():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rnd = random.Random(208)
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = hexc("a7ada9", 255)
            else:
                d = 0.25 + 0.45 * (y / 15) ** 1.4 + rnd.random() * 0.12  # dust settles low
                px[x, y] = hexc("bfb8a3", int(40 + 150 * d))
    for (x, y) in ((3, 4), (4, 5), (5, 6), (10, 3), (11, 4)):
        px[x, y] = hexc("e4eef0", 120)  # wiped streaks
    save(img, "block/dusty_glass")


def tex_scorched_hull():
    img, px = load("station_hull")
    rnd = random.Random(209)
    stain(px, 10, 5, 7, "1a1714", 0.55, rnd)
    stain(px, 4, 12, 3, "2a221a", 0.35, rnd)
    for (x, y) in ((6, 9), (7, 9), (6, 10)):
        px[x, y] = shade(px[x, y], 0.6)  # a micrometeorite pit
    px[7, 10] = shade(px[7, 10], 1.25)
    save(img, "block/scorched_hull")


NEW = [
    # id, textures (variants), EN, DE, HU, translucent
    ("weathered_concrete", ["weathered_concrete", "weathered_concrete_2"], "Weathered Concrete", "Verwitterter Beton",
     "Mállott beton", False),
    ("streaked_concrete", ["streaked_concrete"], "Streaked Concrete", "Verschmierter Beton", "Csíkos beton", False),
    ("worn_gray_concrete", ["worn_gray_concrete"], "Worn Grey Concrete", "Abgenutzter grauer Beton",
     "Kopott szürke beton", False),
    ("stained_white_concrete", ["stained_white_concrete"], "Stained White Concrete", "Fleckiger weißer Beton",
     "Foltos fehér beton", False),
    ("weathered_bricks", ["weathered_bricks"], "Weathered Bricks", "Verwitterte Ziegel", "Mállott tégla", False),
    ("rotten_planks", ["rotten_planks"], "Rotten Planks", "Morsche Bretter", "Korhadt deszka", False),
    ("dusty_glass", ["dusty_glass"], "Dusty Glass", "Staubiges Glas", "Poros üveg", True),
    ("scorched_hull", ["scorched_hull"], "Scorched Hull Plating", "Versengte Hüllenplatte", "Megperzselt hajótest",
     False),
]


def new_blocks():
    tex_weathered_concrete()
    tex_streaked_concrete()
    tex_worn_gray_concrete()
    tex_stained_white_concrete()
    tex_weathered_bricks()
    tex_rotten_planks()
    tex_dusty_glass()
    tex_scorched_hull()
    rows = []
    for block, texs, en, de, hu, translucent in NEW:
        entries = []
        for t in texs:
            m = {"parent": "minecraft:block/cube_all", "textures": {"all": NS + "block/" + t}}
            if translucent:
                m["render_type"] = "minecraft:translucent"
            write(ASSETS / "models/block" / (t + ".json"), m)
            entries.append({"model": NS + "block/" + t})
        if len(entries) == 1 and not translucent and block != "scorched_hull":
            entries = [dict(entries[0], **({"y": y} if y else {})) for y in (0, 90, 180, 270)] \
                if block in ("weathered_concrete", "worn_gray_concrete") else entries
        write(ASSETS / "blockstates" / (block + ".json"), {"variants": {"": entries if len(entries) > 1 else entries[0]}})
        write(ASSETS / "items" / (block + ".json"), {"model": {"type": "minecraft:model", "model": NS + "block/" + texs[0]}})
        loot = {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": NS + block}],
                                                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
                "random_sequence": NS + "blocks/" + block}
        if translucent:
            loot["pools"][0]["conditions"] = [{"condition": "minecraft:match_tool", "predicate": {
                "predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch",
                                                            "levels": {"min": 1}}]}}}]
        write(DATA / "loot_table/blocks" / (block + ".json"), loot)
        rows.append(f"block.intersolarsystem.{block}|{en}|{de}|{hu}")
    return rows


# ---------------------------------------------------------------- 3. processors

def rule(block, probability, output, props=None):
    # 26.x: a block state is its id as a string (or {"id": ..., "properties": ...}).
    out = output if not props else {"id": output, "properties": props}
    return {"input_predicate": {"predicate_type": "minecraft:random_block_match", "block": block,
                                "probability": probability},
            "location_predicate": {"predicate_type": "minecraft:always_true"}, "output_state": out}


EARTH_RULES = [
    rule("minecraft:light_gray_concrete", 0.13, NS + "streaked_concrete"),
    rule("minecraft:light_gray_concrete", 0.16, NS + "weathered_concrete"),
    rule("minecraft:light_gray_concrete", 0.05, NS + "cracked_concrete"),
    rule("minecraft:gray_concrete", 0.22, NS + "worn_gray_concrete"),
    rule("minecraft:white_concrete", 0.3, NS + "stained_white_concrete"),
    rule("minecraft:bricks", 0.3, NS + "weathered_bricks"),
    rule("minecraft:spruce_planks", 0.28, NS + "rotten_planks"),
    rule("minecraft:glass", 0.08, "minecraft:air"),
    rule("minecraft:glass", 0.45, NS + "dusty_glass"),
    rule("minecraft:glass_pane", 0.15, "minecraft:air"),
    rule("minecraft:stone_bricks", 0.25, "minecraft:cracked_stone_bricks"),
    rule("minecraft:polished_andesite", 0.15, "minecraft:andesite"),
    rule("minecraft:smooth_stone", 0.12, "minecraft:stone"),
    rule(NS + "station_hull", 0.12, NS + "scorched_hull"),
]
SPACE_RULES = [
    rule(NS + "station_hull", 0.12, NS + "scorched_hull"),
    rule("minecraft:light_gray_concrete", 0.12, NS + "weathered_concrete"),
    rule("minecraft:white_concrete", 0.2, NS + "stained_white_concrete"),
    rule("minecraft:gray_concrete", 0.15, NS + "worn_gray_concrete"),
    rule("minecraft:glass", 0.35, NS + "dusty_glass"),
]


def processors():
    for name, rules in (("earth_weathering", EARTH_RULES), ("space_wear", SPACE_RULES)):
        write(DATA / "worldgen/processor_list" / (name + ".json"),
              {"processors": [{"processor_type": "minecraft:rule", "rules": rules}]})
    # Every dead-Earth template pool (its own, the city's, the bunker network's, the metro's) uses the weathering.
    n = 0
    for p in sorted((DATA / "worldgen/template_pool").rglob("*.json")):
        d = json.loads(p.read_text())
        changed = False
        for el in d.get("elements", []):
            e = el.get("element", {})
            if e.get("element_type") in ("minecraft:single_pool_element", "minecraft:legacy_single_pool_element"):
                if e.get("processors") in ({"processors": []}, "minecraft:empty", None):
                    e["processors"] = NS + "earth_weathering"
                    changed = True
        if changed:
            p.write_text(json.dumps(d, indent=2) + "\n")
            n += 1
    return n


def main():
    variants()
    rows = new_blocks()
    pools = processors()
    print("\n".join(rows))
    import sys
    print(f"weathering: {len(NEW)} blocks, {pools} pools", file=sys.stderr)


if __name__ == "__main__":
    main()
