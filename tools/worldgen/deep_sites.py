"""The deep field's landing sites (space/Worlds.java DEEP_1..DEEP_4): on each uncharted world, a SOWER PROBE.

The Seed Sower dropped one survey probe at every world its long-range telescope liked, decades before its crew woke
at Proxima. Each probe came down on a braking cone, unfolded its solar wings, dug a sample well and waited: a
lander on three legs, a cargo pod, a weather mast, a cache of what it gathered. Some came down well, some did not:
the ember world's lies on its side, the tide world's stands in the shallows, the rust world's sits at a crater's
lip, the garden world's has been grown over.

The star's and the world's names are drawn from the save's seed (space/DeepSystems.java), so the signs only give
the probe's number.

    python3 tools/worldgen/deep_sites.py
"""
import json
import math
from pathlib import Path

from make_structures import AIR, S, Build
from overhaul import disc
from space_sites import HULL, FOIL, sign
from far_sites import door_x, ground_pad, landing_pad, pool

ROOT = Path(__file__).resolve().parents[2]

GROUND = {
    "deep_1": ("red_sand", "red_sandstone", "orange_terracotta"),
    "deep_2": ("sand", "sandstone", "dark_prismarine"),
    "deep_3": ("coarse_dirt", "tuff", "gravel"),
    "deep_4": ("moss_block", "dirt", "warped_nylium"),
}


def lander(b, cx, cz, tilt=False):
    """The probe: a braking cone on three legs, a body ring, two solar wings, a beacon on top.
    With tilt, it lies on its side (the cone along x), one wing snapped off."""
    if tilt:
        for x in range(0, 9):
            r = 3.5 - x * 0.3
            for y in range(-4, 5):
                for z in range(-4, 5):
                    d = math.hypot(y, z)
                    if d <= r:
                        b.set(cx + x, 3 + y, cz + z, HULL if d > r - 1 else AIR)
        for z in range(1, 9):
            b.set(cx + 4, 3, cz + z, S("solar_panel") if z > 2 else S("truss"))
        b.set(cx + 4, 3, cz - 5, S("truss"))
        b.set(cx - 1, 2, cz, S("ship_light_red"))
        for (dx, dz) in ((-2, -3), (-3, 2), (6, -6)):
            b.set(cx + dx, 1, cz + dz, HULL if b.rnd.random() < 0.5 else S("truss"))
        return
    for (dx, dz) in ((0, -3), (-3, 2), (3, 2)):
        for y in range(1, 4):
            b.set(cx + dx, y, cz + dz, S("truss"))
    for y in range(4, 12):
        r = 3.6 - (y - 4) * 0.4
        for x in range(-4, 5):
            for z in range(-4, 5):
                d = math.hypot(x, z)
                if d <= r:
                    b.set(cx + x, y, cz + z, HULL if (d > r - 1 or y in (4, 11)) else AIR)
    for x in range(-11, 12):
        if abs(x) > 3:
            for z in (-1, 0, 1):
                b.set(cx + x, 7, cz + z, S("solar_panel") if abs(x) > 4 else S("truss"))
    b.set(cx, 12, cz, S("antenna_dish"))
    b.set(cx, 13, cz, S("ship_light_red"))
    b.set(cx + 3, 6, cz, S("ship_light_green"))


def probe(wid, seed, number, mood):
    b = Build(f"deep/{wid}_probe", seed)
    top, under, alt = GROUND[wid]
    ground_pad(b, 18, top, under, alt=alt, alt_chance=0.2)
    landing_pad(b, 0, 7)
    # The probe, north of the pad.
    lander(b, 0, -16, tilt=(mood == "fallen"))
    # Its cargo pod: a hut of foil on the ground, east, with a hatch to the west.
    x0, x1, z0, z1 = 11, 19, -5, 3
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            b.set(x, 0, z, S("station_hull"))
            for y in range(1, 5):
                wall = x in (x0, x1) or z in (z0, z1) or y == 4
                b.set(x, y, z, FOIL if wall else AIR)
    door_x(b, x0, 1, -1)
    b.set(x0 + 1, 3, -1, S("ship_light_green"))
    b.set(x1 - 1, 1, z0 + 1, S("lab_bench", facing="west"))
    b.set(x1 - 1, 1, z1 - 1, S("radio_set", facing="west"))
    b.chest(x1 - 1, 1, -1, f"{wid}_probe", "west")
    b.set(x0 + 2, 1, z1 - 1, S("barrel", facing="up"))
    b.set(x0 + 4, 1, z1 - 1, S("bunk_bed", facing="south", occupied="false", part="head", single="false"))
    b.set(x0 + 4, 1, z1 - 2, S("bunk_bed", facing="south", occupied="false", part="foot", single="false"))
    # The weather mast and the sample well, west.
    for y in range(1, 9):
        b.set(-14, y, 4, S("truss"))
    b.set(-14, 9, 4, S("lightning_rod"))
    b.set(-14, 10, 4, S("ship_light_red"))
    for y in range(0, -7, -1):
        for (dx, dz) in ((0, 0), (1, 0), (0, 1), (1, 1)):
            b.set(-10 + dx, y, -6 + dz, AIR)
    for (dx, dz) in ((-1, 0), (2, 0), (-1, 1), (2, 1), (0, -1), (1, -1), (0, 2), (1, 2)):
        b.set(-10 + dx, 0, -6 + dz, S("truss"))
    if mood == "drowned":
        # Standing in the shallows: a causeway of sandstone to the pad, the pod on stilts above the tide.
        for x in range(-2, 3):
            for z in range(-30, 0):
                if b.get(x, 0, z) in (None, AIR):
                    b.set(x, 0, z, S("cut_sandstone"))
    if mood == "overgrown":
        for _ in range(140):
            x, y, z = b.rnd.randint(-12, 12), b.rnd.randint(1, 12), b.rnd.randint(-22, -10)
            if b.get(x, y, z) == HULL:
                b.set(x, y, z, S("mossy_cobblestone") if b.rnd.random() < 0.5 else S("moss_block"))
        for _ in range(30):
            x, z = b.rnd.randint(-16, 16), b.rnd.randint(-16, 16)
            if math.hypot(x, z) > 9 and b.get(x, 1, z) in (None, AIR):
                b.set(x, 1, z, S("azalea") if b.rnd.random() < 0.4 else S("moss_carpet"))
    if mood == "rim":
        # A crater's lip to the south: a raised arc of tuff and iron scree.
        for a in range(0, 180, 3):
            r = 24
            x = int(r * math.cos(math.radians(a)))
            z = int(8 + r * math.sin(math.radians(a)) * 0.6)
            for y in range(1, 3 + b.rnd.randint(0, 2)):
                b.set(x, y, z, S("tuff") if b.rnd.random() < 0.7 else S("raw_iron_block"))
    sign(b, 6, 1, 6, [f"SOWER PROBE {number}", "survey lander", "samples in the pod", "go well, sower"])
    return b


SITES = [
    ("deep_1", 4401, 7, "fallen"),
    ("deep_2", 4402, 11, "drowned"),
    ("deep_3", 4403, 19, "rim"),
    ("deep_4", 4404, 23, "overgrown"),
]


def loot_tables():
    common = [("oxygen_canister", 6, 1, 3), ("clean_water_canister", 4, 1, 2), ("repair_kit", 3, 1, 1),
              ("battery_cell", 4, 1, 2), ("salvaged_circuit", 5, 1, 3), ("data_tape", 2, 1, 1)]
    extra = {
        "deep_1": [("minecraft:gold_ingot", 4, 2, 6), ("minecraft:blaze_powder", 3, 1, 4), ("thermal_module", 1, 1, 1)],
        "deep_2": [("minecraft:prismarine_crystals", 5, 2, 6), ("minecraft:heart_of_the_sea", 1, 1, 1),
                   ("biosample", 4, 1, 2)],
        "deep_3": [("minecraft:raw_iron", 6, 3, 9), ("radiation_shielding", 3, 1, 2), ("iridium_ingot", 2, 1, 2)],
        "deep_4": [("minecraft:emerald", 4, 1, 4), ("biosample", 6, 1, 3), ("minecraft:spore_blossom", 2, 1, 1),
                   ("medkit", 2, 1, 1)],
    }
    for (wid, _s, _n, _m) in SITES:
        path = ROOT / f"src/main/resources/data/intersolarsystem/loot_table/chests/{wid}_probe.json"
        path.write_text(json.dumps({"type": "minecraft:chest", "pools": [pool((3, 6), common + extra[wid])]},
                                   indent=2) + "\n")


def main():
    loot_tables()
    out = ROOT / "src/main/resources/intersolarsystem/space_sites.json"
    index = json.loads(out.read_text())
    for (wid, seed, number, mood) in SITES:
        b = probe(wid, seed, number, mood)
        size = b.save(b.name)
        index[b.name] = [min(p[i] for p in b.blocks) for i in range(3)]
        print(f"{b.name:32s} {size}")
    out.write_text(json.dumps(index, indent=1) + "\n")


if __name__ == "__main__":
    main()
