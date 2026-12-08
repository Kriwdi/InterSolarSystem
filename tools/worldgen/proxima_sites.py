"""The sites of Proxima b, placed by code (space/Worlds.java), the city at the landing found in the world's plains
(space/ProximaLanding.java):

* REDWELL (Vöröskút): the city of the Seed Sower's people, two centuries on, built like a great village in stone and
  timber round the Sky Circle where the tenders land (tools/worldgen/proxima_city.py).
* THE SEED SOWER: the grounded ark itself, out in the meadows west of the city, overgrown; the founders' library inside
  (log 45).
* THE FIRST POD: the lander that came down first, east of the city, overgrown, ringed by the first flowers.

Logs 45-47 (tools/lore/proxima_logs.py): the ark's archive, the pod, the top of the temple's bell tower.

    python3 tools/worldgen/proxima_sites.py
"""
import json
import math
from pathlib import Path

from make_structures import AIR, S, Build
from space_sites import sign
import proxima_city

ROOT = Path(__file__).resolve().parents[2]

HULL_Z = 0           # the Sower's hull lies along x, centred on this z
HULL_R = 9
HULL_X = (-30, 30)


def lantern():
    return S("lantern", hanging="false", waterlogged="false")


def redwell():
    return proxima_city.redwell()


def sower_hull():
    """The Seed Sower, grounded where it came down, out in the meadows west of Redwell: a hull 60 blocks long lying
    east to west, half sunk, moss on its back, doors cut through its middle. Inside, the founders' library: shelves
    along both sides, the seed vaults, the archive with log 45. The townsfolk leave flowers at its doors."""
    b = Build("proxima_b/sower_hull", 4242)
    for x in range(-44, 45):
        for z in range(-22, 23):
            if (x / 44) ** 2 + (z / 22) ** 2 <= 1:
                b.set(x, 0, z, S("grass_block", snowy="false"))
                for y in range(1, 4):
                    b.set(x, -y, z, S("dirt"))
    x0, x1 = HULL_X
    cy = HULL_R - 1
    for x in range(x0, x1 + 1):
        for y in range(-1, cy + HULL_R + 1):
            for z in range(HULL_Z - HULL_R - 1, HULL_Z + HULL_R + 2):
                d = math.hypot(y - cy, z - HULL_Z)
                if d > HULL_R + 0.3:
                    continue
                if d >= HULL_R - 0.9 or x in (x0, x1):
                    top = y > cy + 4
                    r = b.rnd.random()
                    st = (S("moss_block") if top and r < 0.45 else S("rusted_panel") if r < 0.12
                          else S("light_gray_concrete") if r < 0.3 else S("white_concrete"))
                    if abs(y - cy) <= 1 and x % 6 == 0 and x not in (x0, x1):
                        st = S("glass")
                    b.set(x, y, z, st)
                elif y >= 1:
                    b.set(x, y, z, AIR)
                elif y == 0:
                    b.set(x, y, z, S("spruce_planks") if abs(z - HULL_Z) > 2 else S("stone_bricks"))
    # The nave: the avenue goes in and out through doors cut in both sides.
    for x in range(-2, 3):
        for y in range(1, 6):
            for z in (HULL_Z - HULL_R, HULL_Z - HULL_R + 1, HULL_Z + HULL_R - 1, HULL_Z + HULL_R):
                b.set(x, y, z, AIR)
    # Shelves along both walls, with reading tables between them.
    for x in range(x0 + 2, x1 - 1):
        if -4 <= x <= 4:
            continue
        for side in (-1, 1):
            zw = HULL_Z + side * (HULL_R - 3)
            for y in range(1, 5):
                b.set(x, y, zw, S("bookshelf"))
            if x % 5 == 0:
                b.set(x, 1, HULL_Z + side * 3, S("lectern", facing="north" if side > 0 else "south",
                                                    has_book="false", powered="false"))
            elif x % 5 == 2:
                b.set(x, 1, HULL_Z + side * 3, S("spruce_planks"))
        if x % 8 == 0:
            b.set(x, 1, HULL_Z, lantern())
    # The seed vaults (west end) and the archive with the founders' log (east end).
    for z in range(HULL_Z - 3, HULL_Z + 4):
        for y in (1, 2):
            b.set(x0 + 2, y, z, S("barrel", facing="east", open="false"))
    b.chest(x0 + 3, 1, HULL_Z, "sower_library", "east")
    b.set(x1 - 2, 1, HULL_Z, S("data_terminal", facing="west", log=45))
    for z in (HULL_Z - 3, HULL_Z + 3):
        b.set(x1 - 2, 1, z, S("specimen_tank", facing="west"))
    # The engines at the east end, cold for a century, overgrown.
    for k, r in enumerate((7, 6, 5, 4)):
        x = x1 + 1 + k
        for y in range(cy - r, cy + r + 1):
            for z in range(HULL_Z - r, HULL_Z + r + 1):
                d = math.hypot(y - cy, z - HULL_Z)
                if r - 1 < d <= r and y >= 0:
                    b.set(x, y, z, S("moss_block") if b.rnd.random() < 0.3 else S("iron_block"))
    # Flowers left at the doors, a path worn to the south.
    for x in range(-6, 7):
        for z in (HULL_Z - HULL_R - 2, HULL_Z + HULL_R + 2):
            if abs(x) > 2 and b.rnd.random() < 0.6:
                b.set(x, 1, z, S(b.rnd.choice(["poppy", "dandelion", "cornflower", "oxeye_daisy", "allium"])))
    for z in range(HULL_Z + HULL_R + 1, 23):
        for x in (-1, 0, 1):
            b.set(x, 0, z, S("dirt_path"))
    sign(b, 4, 1, HULL_Z + HULL_R + 2, ["THE SEED SOWER", "came down here", "year 1", "her library"],
         facing="south")
    for (x, z) in [(x, z) for x in range(-44, 45) for z in range(-22, 23)]:
        if (x / 44) ** 2 + (z / 22) ** 2 <= 1 and b.get(x, 0, z) == S("grass_block", snowy="false"):
            for y in range(1, 20):
                if (x, y, z) not in b.blocks:
                    b.set(x, y, z, AIR)
    return b



def first_pod():
    """The first lander down: a cone of white plating half in the ground, moss over it, the hatch open, the seed
    vault inside, and round it a ring of the first flowers grown on this world."""
    b = Build("proxima_b/first_pod", 4241)
    for x in range(-12, 13):
        for z in range(-12, 13):
            if math.hypot(x, z) <= 12:
                b.set(x, 0, z, S("grass_block", snowy="false"))
                for y in range(1, 4):
                    b.set(x, -y, z, S("dirt"))
                for y in range(1, 14):
                    b.set(x, y, z, AIR)
    for y in range(-2, 9):
        r = 5.5 - y * 0.45
        for x in range(-6, 7):
            for z in range(-6, 7):
                d = math.hypot(x, z)
                if r - 1 < d <= r:
                    st = S("moss_block") if b.rnd.random() < 0.35 else S("white_concrete") \
                        if b.rnd.random() < 0.7 else S("rusted_panel")
                    b.set(x, y, z, st)
                elif d <= r - 1 and y >= 1:
                    b.set(x, y, z, AIR)
                elif d <= r - 1 and y == 0:
                    b.set(x, y, z, S("metal_grating"))
    for y in (1, 2):
        for x in (-1, 0, 1):
            b.set(x, y, 5, AIR)
            b.set(x, y, 4, AIR)
    b.set(0, 1, -3, S("data_terminal", facing="south", log=46))
    b.set(-2, 1, -2, S("barrel", facing="up", open="false"))
    b.chest(2, 1, -2, "sower_library", "south")
    for a in range(0, 360, 12):
        rr = 9 + (a % 3)
        x, z = round(math.cos(math.radians(a)) * rr), round(math.sin(math.radians(a)) * rr)
        b.set(x, 1, z, S(["poppy", "dandelion", "cornflower", "oxeye_daisy", "allium"][a // 12 % 5]))
    sign(b, 0, 1, 7, ["FIRST POD", "came down here", "the first seeds", "grew here"], facing="south")
    return b


ALL = [redwell, sower_hull, first_pod]


def pool(rolls, entries):
    return {"rolls": {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]},
            "entries": [{"type": "minecraft:item", "name": (i if ":" in i else "intersolarsystem:" + i), "weight": w,
                         "functions": [{"function": "minecraft:set_count",
                                        "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
                        for (i, w, lo, hi) in entries]}


def loot_tables():
    tables = {
        "sower_library": [pool((4, 7), [("minecraft:wheat_seeds", 6, 4, 12), ("minecraft:melon_seeds", 3, 2, 6),
                                        ("minecraft:pumpkin_seeds", 3, 2, 6), ("minecraft:beetroot_seeds", 3, 2, 8),
                                        ("minecraft:oak_sapling", 3, 1, 4), ("minecraft:cherry_sapling", 2, 1, 2),
                                        ("minecraft:book", 5, 1, 4), ("minecraft:writable_book", 2, 1, 1),
                                        ("living_soil", 3, 2, 6), ("biosample", 2, 1, 2),
                                        ("minecraft:emerald", 3, 1, 5)])],
        "redwell_house": [pool((2, 5), [("minecraft:bread", 6, 1, 4), ("minecraft:apple", 4, 1, 3),
                                        ("minecraft:emerald", 3, 1, 3), ("minecraft:wheat", 4, 2, 8),
                                        ("minecraft:torch", 3, 2, 6), ("minecraft:wooden_hoe", 1, 1, 1),
                                        ("minecraft:white_wool", 2, 1, 3), ("minecraft:carrot", 3, 1, 5),
                                        ("minecraft:honey_bottle", 2, 1, 2), ("minecraft:candle", 2, 1, 3)])],
        "redwell_smithy": [pool((3, 6), [("minecraft:iron_ingot", 6, 2, 6), ("minecraft:coal", 6, 3, 10),
                                         ("minecraft:iron_pickaxe", 1, 1, 1), ("minecraft:iron_axe", 1, 1, 1),
                                         ("minecraft:shears", 2, 1, 1), ("minecraft:bucket", 2, 1, 1),
                                         ("minecraft:iron_nugget", 4, 4, 12), ("minecraft:emerald", 2, 1, 3)])],
    }
    for name, pools in tables.items():
        path = ROOT / f"src/main/resources/data/intersolarsystem/loot_table/chests/{name}.json"
        path.write_text(json.dumps({"type": "minecraft:chest", "pools": pools}, indent=2) + "\n")


def main():
    loot_tables()
    out = ROOT / "src/main/resources/intersolarsystem/space_sites.json"
    index = json.loads(out.read_text())
    for make in ALL:
        b = make()
        size = b.save(b.name)
        index[b.name] = [min(p[i] for p in b.blocks) for i in range(3)]
        print(f"{b.name:32s} {size} {len(b.blocks)} blocks")
    out.write_text(json.dumps(index, indent=1) + "\n")


if __name__ == "__main__":
    main()
