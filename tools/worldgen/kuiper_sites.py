"""Templates beyond Neptune, placed by code once per world (space/Worlds.java lists where):

* Pluto: TOMBAUGH DEPOT on the ice of Sputnik Planitia, the Seed Sower's (Magvető) refuelling stop, and the wreck of
  one of its scout probes among the blades of Tartarus Dorsa;
* Charon: the relay station, its dish array turned away from the Sun, listening for the Seed Sower;
* the Kuiper belt: ARROKOTH WATCH, an outpost on the larger lobe of the snowman-shaped world, with New Horizons
  (launched 2006, flew past Arrokoth in 2019) brought back and mounted in a cradle;
* the Oort cloud: the Seed Sower's last beacon on a comet nucleus, aimed at Proxima Centauri.

Logs 40-44 are on their terminals (tools/lore/kuiper_logs.py).

    python3 tools/worldgen/kuiper_sites.py
"""
import json
import math
from pathlib import Path

from make_structures import AIR, S, Build
from overhaul import cylinder, disc
from space_sites import HULL, FOIL, sign
from far_sites import door_x, ground_pad, landing_pad, module_x, rock
from outer_sites import mast, solar_wing

ROOT = Path(__file__).resolve().parents[2]


def tank(b, cx, cz, r, base=1, shell=None):
    """A spherical tank on four legs."""
    shell = shell or S("white_concrete")
    cy = base + r + 2
    for x in range(-r, r + 1):
        for y in range(-r, r + 1):
            for z in range(-r, r + 1):
                d = math.sqrt(x * x + y * y + z * z)
                if r - 1 < d <= r:
                    b.set(cx + x, cy + y, cz + z, FOIL if y == 0 else shell)
    for (dx, dz) in ((-r + 1, -r + 1), (r - 1, -r + 1), (-r + 1, r - 1), (r - 1, r - 1)):
        for y in range(base, cy - r + 2):
            b.set(cx + dx, y, cz + dz, S("truss"))


# ---------------------------------------------------------------- Pluto
def tombaugh_depot():
    """TOMBAUGH DEPOT: on the bright nitrogen ice of Sputnik Planitia, the heart of Pluto. Four fuel spheres the Seed Sower
    drew from in 2391, a long hab, a heated garage with a crawler, and a sign for whoever comes next."""
    b = Build("pluto/tombaugh_depot", 9300)
    ground_pad(b, 26, "convection_ice", "convection_ice", alt="nitrogen_ice", alt_chance=0.15)
    landing_pad(b, 0, 9)
    for (cx, cz) in ((16, -14), (24, -14), (16, -22), (24, -22)):
        tank(b, cx, cz, 4)
    for x in range(13, 28):
        b.set(x, 1, -10, S("pipe", east="true", west="true", north="false", south="false", up="false", down="false"))
    # The hab: two modules side by side, joined, with the terminal and the bunks.
    module_x(b, -26, -10, 4, -14, 3.6)
    module_x(b, -26, -10, 4, -6, 3.6, windows=False)
    for x in range(-20, -16):
        for z in range(-13, -6):
            for y in range(2, 6):
                b.set(x, y, z, AIR if y < 5 else HULL)
    door_x(b, -10, 2, -6)
    b.set(-9, 1, -6, S("metal_grating"))
    b.set(-24, 2, -15, S("data_terminal", facing="south", log=40))
    b.set(-22, 2, -15, S("navigation_console", facing="south"))
    b.set(-15, 2, -15, S("radio_set", facing="south"))
    for x in (-24, -21, -18):
        b.set(x, 2, -4, S("bunk_bed", facing="north"))
    b.chest(-13, 2, -4, "kuiper_depot", "north")
    b.set(-12, 2, -14, S("skeleton_sitting", facing="west"))
    # The garage with a crawler (a rover body on wheels) and the hangar lift.
    for x in range(-24, -11):
        for z in range(10, 22):
            for y in range(1, 7):
                wall = x in (-24, -12) or z == 21 or y == 6
                b.set(x, y, z, FOIL if wall else AIR)
            b.set(x, 0, z, S("metal_grating"))
    for x in range(-21, -15):
        for z in range(13, 17):
            b.set(x, 2, z, S("white_concrete") if z in (13, 16) else S("ship_plating"))
    for (x, z) in ((-21, 12), (-16, 12), (-21, 17), (-16, 17)):
        b.set(x, 1, z, S("rover_wheel"))
    b.set(-18, 3, 14, S("antenna_dish"))
    b.set(-14, 1, 19, S("hangar_lift", facing="north"))
    mast(b, 8, 16, 12)
    sign(b, 0, 1, 11, ["TOMBAUGH DEPOT", "Sputnik Planitia", "-230 C", "Sower stop 2"])
    return b


def scout_wreck():
    """One of the Seed Sower's scout probes, sent ahead to map the Kuiper belt, that came down among the blades of
    Tartarus Dorsa: a crumpled cone, a snapped boom, its black box still blinking."""
    b = Build("pluto/scout_wreck", 9310)
    ground_pad(b, 12, "tholin_regolith", "pluto_water_ice", clear=14, alt="methane_frost", alt_chance=0.2)
    for x in range(-6, 7):
        for z in range(-3, 4):
            for y in range(0, 4):
                d = math.hypot(z, y - 1.5) - (6 - x) * 0.35
                if d < 1.4 and b.rnd.random() < 0.9:
                    b.set(x, y, z, FOIL if (x + y) % 3 else S("rusted_panel"))
    for k in range(10):
        b.set(7 + k, 1 + k // 4, 2, S("truss"))
    b.set(18, 3, 2, S("antenna_dish"))
    b.set(-1, 1, -4, S("data_terminal", facing="north", log=44))
    for (x, z) in ((3, 6), (-4, -7), (9, -5), (-8, 4)):
        b.set(x, 1, z, S("rubble"))
    b.set(0, 1, 5, S("ship_light_red"))
    sign(b, -3, 1, 7, ["SOWER SCOUT 3", "lost 2392", "Tartarus Dorsa"])
    return b


# ---------------------------------------------------------------- Charon
def charon_relay():
    """CHARON RELAY: three dishes on lattice towers, aimed outward, and a squat hut whose receiver still counts the
    Seed Sower's beacon pings, each year fainter."""
    b = Build("charon/relay_station", 9320)
    ground_pad(b, 22, "charon_ice", "charon_ice", alt="amorphous_ice", alt_chance=0.05)
    landing_pad(b, 0, 8)
    for (cx, cz, h) in ((14, -12, 14), (-14, -14, 12), (0, -20, 16)):
        for y in range(1, h):
            for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
                b.set(cx + dx, y, cz + dz, S("truss") if y % 4 else S("iron_block"))
        disc(b, cx, cz, h, 4, S("light_gray_concrete"))
        b.set(cx, h + 1, cz, S("antenna_dish"))
        b.set(cx, h - 1, cz + 2, S("ship_light_red"))
    for x in range(-22, -10):
        for z in range(4, 14):
            for y in range(1, 5):
                wall = x in (-22, -11) or z in (4, 13) or y == 4
                b.set(x, y, z, HULL if wall else AIR)
    door_x(b, -11, 1, 9)
    b.set(-20, 1, 6, S("data_terminal", facing="south", log=41))
    b.set(-18, 1, 6, S("radio_set", facing="south"))
    b.set(-16, 1, 6, S("server_rack", facing="south"))
    b.chest(-20, 1, 11, "far_station", "east")
    b.set(-14, 1, 11, S("hangar_lift", facing="north"))
    sign(b, 0, 1, 10, ["CHARON RELAY", "Mordor Macula north", "listening: 4.24 ly", "do not repoint"])
    return b


# ---------------------------------------------------------------- the Kuiper belt
def arrokoth_watch():
    """ARROKOTH WATCH: on the larger lobe of Arrokoth, the red snowman world New Horizons flew past in 2019. A deck with
    the pad, a hab, a gantry where the probe itself hangs (brought back from 70 AU by a tug), tether rails between the
    lobes."""
    b = Build("kuiper/arrokoth_watch", 9330)

    def red(x, y, z):
        r = b.rnd.random()
        return S("amorphous_ice") if r < 0.04 else S("methane_frost") if y > 6 and r < 0.2 else S("kbo_ice")
    rock(b, 0, -14, 0, 17, red, rng_scale=0.15)
    rock(b, 0, -12, 30, 12, red, rng_scale=0.15)
    for x in range(-20, 21):
        for z in range(-20, 21):
            for y in range(1, 24):
                b.set(x, y, z, AIR)
            if math.hypot(x, z) <= 18:
                b.set(x, 0, z, HULL if math.hypot(x, z) > 9 else b.get(x, 0, z) or HULL)
    landing_pad(b, 0, 9)
    module_x(b, -18, -8, 4, -10, 3.4)
    door_x(b, -8, 2, -10)
    b.set(-16, 2, -12, S("data_terminal", facing="south", log=42))
    b.set(-13, 2, -12, S("survey_scanner"))
    b.set(-11, 2, -8, S("bunk_bed", facing="north"))
    b.chest(-15, 2, -8, "kuiper_depot", "north")
    # New Horizons in its cradle: a triangular gold body, the big dish, the RTG on its boom.
    for y in range(1, 12):
        b.set(12, y, -12, S("truss"))
        b.set(18, y, -12, S("truss"))
    for x in range(12, 19):
        b.set(x, 12, -12, S("truss"))
    for (x, y, z) in ((14, 7, -12), (15, 7, -12), (16, 7, -12), (15, 8, -12), (14, 6, -12), (16, 6, -12),
                      (15, 6, -12), (15, 6, -13), (15, 7, -13)):
        b.set(x, y, z, FOIL)
    disc(b, 15, -11, 9, 2, S("white_concrete"))
    b.set(15, 9, -10, S("antenna_dish"))
    for k in range(1, 4):
        b.set(16 + k, 6, -12, S("truss"))
    b.set(20, 6, -12, S("rtg"))
    b.set(15, 11, -12, S("chain", axis="y", waterlogged="false"))
    sign(b, 12, 1, -9, ["NEW HORIZONS", "launched 2006", "Pluto 2015", "Arrokoth 2019"])
    # Tether rail over to the smaller lobe.
    for i in range(19, 31):
        b.set(0, 0, i, S("truss"))
    sign(b, 0, 1, 10, ["ARROKOTH WATCH", "486958 Arrokoth", "44 AU", "two worlds touching"])
    return b


# ---------------------------------------------------------------- the Oort cloud
def seedship_beacon():
    """THE SEED SOWER BEACON: the last thing the Seed Sower left behind, anchored in a comet nucleus a thousand times
    farther out than the Earth. A dish the size of a house aimed at Proxima Centauri, an RTG stack, a shelter with one
    bunk, and a terminal that knows the course."""
    b = Build("oort/seedship_beacon", 9340)

    def nucleus(x, y, z):
        r = b.rnd.random()
        if y < -8 and r < 0.05:
            return S("primordial_ice")
        return S("comet_crust") if r < 0.7 else S("amorphous_ice")
    rock(b, 0, -14, 0, 16, nucleus, rng_scale=0.25)
    for x in range(-20, 21):
        for z in range(-20, 21):
            for y in range(1, 30):
                b.set(x, y, z, AIR)
            if math.hypot(x, z) <= 17:
                b.set(x, 0, z, HULL if math.hypot(x, z) > 9 else b.get(x, 0, z) or HULL)
    landing_pad(b, 0, 8)
    # The great dish on its pylon (north), aimed out of the plane.
    for y in range(1, 16):
        for (dx, dz) in ((-1, 0), (1, 0), (0, -1), (0, 1)):
            b.set(dx, y, -14 + dz, S("truss"))
    for x in range(-7, 8):
        for z in range(-7, 8):
            d = math.hypot(x, z)
            if d <= 7:
                b.set(x, 16 + int(d * d / 14), -14 + z, S("white_concrete") if d < 6.3 else S("light_gray_concrete"))
    b.set(0, 22, -14, S("antenna_dish"))
    b.set(0, 23, -14, S("ship_light_red"))
    # The RTG stack and the shelter.
    for (x, z) in ((12, 4), (12, 7), (15, 4), (15, 7)):
        b.set(x, 1, z, S("rtg"))
        b.set(x, 2, z, S("rtg"))
    for x in range(-16, -6):
        for z in range(4, 12):
            for y in range(1, 5):
                wall = x in (-16, -7) or z in (4, 11) or y == 4
                b.set(x, y, z, FOIL if wall else AIR)
    door_x(b, -7, 1, 8)
    b.set(-14, 1, 6, S("data_terminal", facing="south", log=43))
    b.set(-12, 1, 6, S("navigation_console", facing="south"))
    b.set(-14, 1, 10, S("bunk_bed", facing="north"))
    b.chest(-9, 1, 10, "seedship_cache", "north")
    sign(b, 0, 1, 9, ["SOWER BEACON", "waypoint 3 of 3", "next: Proxima Centauri", "4.24 ly"])
    return b


ALL = [tombaugh_depot, scout_wreck, charon_relay, arrokoth_watch, seedship_beacon]


def pool(rolls, entries):
    return {"rolls": {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]},
            "entries": [{"type": "minecraft:item", "name": (i if ":" in i else "intersolarsystem:" + i), "weight": w,
                         "functions": [{"function": "minecraft:set_count",
                                        "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
                        for (i, w, lo, hi) in entries]}


def loot_tables():
    tables = {
        "kuiper_depot": [pool((3, 5), [("oxygen_canister", 8, 1, 3), ("uranium_fuel_rod", 4, 1, 2),
                                       ("battery_cell", 5, 1, 3), ("repair_kit", 4, 1, 2), ("nitrogen_tank", 4, 1, 2),
                                       ("amorphous_ice", 5, 2, 6), ("clean_water_canister", 3, 1, 2)])],
        "seedship_cache": [pool((2, 4), [("primordial_ice", 5, 1, 3), ("oxygen_canister", 6, 1, 3),
                                         ("living_soil", 4, 2, 6), ("repair_kit", 3, 1, 2), ("biosample", 2, 1, 2)])],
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
        print(f"{b.name:32s} {size}")
    out.write_text(json.dumps(index, indent=1) + "\n")


if __name__ == "__main__":
    main()
