"""The Elders' vaults (ruins/ElderVaults.java): two locked halls far out among the comets, older than the Vael.

The Elders came through the Sun's system when it was young, and left two vaults on the comets of its edge: one in the
Kuiper belt, one in the Oort cloud. Each hangs on a rock of its own, three locks round a sealed core:

* the light lock (west wall): a three-by-three grid of lamps; touching one flips it and its neighbours; all lit opens it;
* the sound lock (east wall): four chimes and a bell; the bell sings a tune on the chimes, the visitor plays it back;
* the weight lock (centre): a lodestone balance; the masses go on either arm until the beam is level.

When all three are open, the core door (crying obsidian, north) falls away. The layout below is mirrored by the
constants in ElderVaults.java: change both together.

    python3 tools/worldgen/elder_vaults.py
"""
import json
import math
from pathlib import Path

from make_structures import AIR, S, Build
from space_sites import sign
from far_sites import pool

ROOT = Path(__file__).resolve().parents[2]

WALL = S("tuff_bricks")
FLOOR = S("polished_tuff")
CEIL = S("chiseled_tuff")
GLYPH = S("chiseled_tuff_bricks")
TRIM = S("polished_blackstone_bricks")
LIGHT = S("sea_lantern")


def rock(b, ice):
    """The comet under the vault: a flattened lump, dirty ice in the Oort cloud, dark rock in the Kuiper belt."""
    mats = ([S("packed_ice"), S("blue_ice"), S("tuff"), S("snow_block")] if ice
            else [S("tuff"), S("blackstone"), S("deepslate"), S("packed_ice")])
    for x in range(-26, 27):
        for z in range(-26, 27):
            for y in range(-14, 1):
                d = math.sqrt((x / 25.0) ** 2 + (z / 25.0) ** 2 + ((y + 1) / 13.0) ** 2)
                d += 0.08 * math.sin(x * 0.7) * math.cos(z * 0.6)
                if d <= 1.0:
                    r = b.rnd.random()
                    b.set(x, y, z, mats[0] if r < 0.55 else mats[1] if r < 0.75 else mats[2] if r < 0.95 else mats[3])


def vault(name, seed, ice, label):
    b = Build(name, seed)
    rock(b, ice)
    # The hall.
    b.room(-16, 0, -16, 16, 10, 16, WALL, floor=FLOOR, ceiling=CEIL)
    for x in range(-16, 17):
        for z in range(-16, 17):
            if (x in (-16, 16) or z in (-16, 16)) and (x + z) % 4 == 0:
                b.set(x, 5, z, GLYPH)
            if x in (-16, 16) or z in (-16, 16):
                b.set(x, 0, z, TRIM)
                b.set(x, 10, z, TRIM)
    # Lights in the ceiling: a ring and a cross.
    for a in range(0, 360, 30):
        b.set(round(10 * math.cos(math.radians(a))), 10, round(10 * math.sin(math.radians(a))), LIGHT)
    for i in range(-14, 15, 4):
        b.set(i, 10, 0, LIGHT)
        b.set(0, 10, i, LIGHT)
    # The entrance, south: a gate three wide, a short porch on the rock.
    b.fill(-1, 1, 16, 1, 3, 16, AIR)
    b.fill(-3, 0, 17, 3, 0, 21, FLOOR)
    for x in (-3, 3):
        b.column(x, 17, 1, 4, TRIM)
        b.column(x, 21, 1, 2, TRIM)
    sign(b, 4, 1, 19, ["ELDER VAULT", label, "three locks:", "light, sound, weight"])
    # Partition walls: the light room west (x <= -7), the sound room east (x >= 7), the core north (z <= -8).
    for z in range(-15, 8):
        for y in range(1, 10):
            b.set(-7, y, z, WALL)
            b.set(7, y, z, WALL)
    b.fill(-7, 1, -1, -7, 3, 1, AIR)
    b.fill(7, 1, -1, 7, 3, 1, AIR)
    for x in range(-15, 16):
        for y in range(1, 10):
            b.set(x, y, -8, WALL)
    # The core door: crying obsidian, three by three; three lamps above it, one for each lock.
    b.fill(-1, 1, -8, 1, 3, -8, S("crying_obsidian"))
    for i, x in enumerate((-2, 0, 2)):
        b.set(x, 5, -8, S("waxed_copper_bulb", lit="false", powered="false"))
    # The light lock: nine lamps in the west wall.
    for y in (2, 3, 4):
        for z in (-1, 0, 1):
            b.set(-16, y, z, S("waxed_copper_bulb", lit="false", powered="false"))
    b.fill(-16, 1, -2, -16, 5, -2, TRIM)
    b.fill(-16, 1, 2, -16, 5, 2, TRIM)
    # The sound lock: four chimes in the east wall, the bell before them.
    for z, st in zip((-3, -1, 1, 3), ("amethyst_block", "packed_ice", "raw_gold_block", "raw_copper_block")):
        b.set(16, 2, z, S(st))
        b.set(16, 1, z, TRIM)
        b.set(16, 3, z, TRIM)
    b.set(13, 1, 0, S("bell", attachment="floor", facing="east", powered="false"))
    # The weight lock: a lodestone on a plinth in the middle, two arms of chain either side.
    b.set(0, 1, 3, TRIM)
    b.set(0, 2, 3, S("lodestone"))
    for x in (-3, -2, -1, 1, 2, 3):
        b.set(x, 3, 3, S("iron_chain", axis="x"))
    b.set(-4, 3, 3, S("heavy_core", waterlogged="false"))
    b.set(4, 3, 3, S("heavy_core", waterlogged="false"))
    # The core: the Elders' cache, under a crown of end rods.
    b.fill(-6, 0, -15, 6, 0, -9, S("polished_blackstone"))
    b.set(0, 1, -13, TRIM)
    b.chest(0, 2, -13, name.replace("/", "_"), "south")
    for (dx, dz) in ((-2, -13), (2, -13), (0, -15), (0, -11)):
        b.set(dx, 1, dz, S("end_rod", facing="up"))
        b.set(dx, 2, dz, S("end_rod", facing="up"))
    for x in (-5, 5):
        for z in (-14, -10):
            b.set(x, 1, z, S("amethyst_cluster", facing="up", waterlogged="false"))
    # Murals of the three locks above each room's doorway.
    for z in (-1, 0, 1):
        b.set(-7, 5, z, S("waxed_copper_bulb", lit="true", powered="false") if z == 0 else GLYPH)
        b.set(7, 5, z, S("amethyst_block") if z == 0 else GLYPH)
    # Age: a few fallen ceiling tiles (never the locks).
    for _ in range(30):
        x, z = b.rnd.randint(-15, 15), b.rnd.randint(-15, 15)
        if b.get(x, 1, z) in (None, AIR) and abs(x) not in (7, 13) and z not in (-8, 3):
            b.set(x, 1, z, S("tuff_slab", type="bottom", waterlogged="false"))
    return b


VAULTS = [
    ("kuiper/elder_vault", 6101, False, "kuiper belt"),
    ("oort/elder_vault", 6102, True, "oort cloud"),
]


def loot_tables():
    common = [("singularity_cell", 3, 1, 1), ("data_core", 4, 1, 2), ("iridium_ingot", 4, 2, 5),
              ("rare_earth_magnet", 4, 1, 3), ("minecraft:amethyst_shard", 6, 4, 12), ("radiation_shielding", 3, 1, 2),
              ("salvaged_circuit", 5, 2, 5), ("minecraft:echo_shard", 3, 1, 3)]
    extra = {
        "kuiper/elder_vault": [("minecraft:heavy_core", 2, 1, 1), ("graviton_chip", 4, 2, 6)],
        "oort/elder_vault": [("minecraft:nether_star", 1, 1, 1), ("graviton_chip", 4, 4, 10),
                             ("minecraft:totem_of_undying", 1, 1, 1)],
    }
    for (name, _s, _i, _l) in VAULTS:
        path = ROOT / f"src/main/resources/data/intersolarsystem/loot_table/chests/{name.replace('/', '_')}.json"
        path.write_text(json.dumps({"type": "minecraft:chest", "pools": [pool((5, 8), common + extra[name])]},
                                   indent=2) + "\n")


def main():
    loot_tables()
    out = ROOT / "src/main/resources/intersolarsystem/space_sites.json"
    index = json.loads(out.read_text())
    for (name, seed, ice, label) in VAULTS:
        b = vault(name, seed, ice, label)
        size = b.save(b.name)
        index[b.name] = [min(p[i] for p in b.blocks) for i in range(3)]
        print(f"{b.name:32s} {size}")
    out.write_text(json.dumps(index, indent=1) + "\n")


if __name__ == "__main__":
    main()
