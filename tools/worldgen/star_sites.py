"""Templates round the stars, placed by code once per world (space/Worlds.java lists where):

* Helios (the Sun): HELIOS OBSERVATORY, abandoned since the Fall. A sunshield disc the size of a field, scorched on its
  sunward face, with the station behind it in its shadow: the control ring, the coronagraph telescope (the telescope
  minigame's sunspot survey), the lab, the crew's cabins, heliostat mirrors on booms. Its last log read the planets of
  Alpha Centauri off the coronagraph (log 51).
* Rime (Toliman's ice moon): ICE WELL, the Vael's borehole station. A dome on the crust over a shaft melted down
  through the shell to the dark sea, a ladder, and a glass bell at the water where the Vael listened to the songs of
  something that lives down there (log 52).
* Hollow (Alpha Centauri B's cave world): WORM WATCH, a Vael post at the mouth of a cave, walled and buttressed,
  with seismographs that count the burrowers' passing (log 53).

    python3 tools/worldgen/star_sites.py
"""
import json
import math
from pathlib import Path

from make_structures import AIR, S, Build
from overhaul import cylinder, disc
from space_sites import HULL, FOIL, sign
from far_sites import door_x, ground_pad, landing_pad, module_x, pool

ROOT = Path(__file__).resolve().parents[2]


def helios_observatory():
    """Floats at the landing height; y = 0 is the station's main deck, the pad 30 blocks west. The sun is east (+x)."""
    b = Build("sun/helios_observatory", 1361)
    shield, burnt = S("sunshield_tile"), S("scorched_sunshield")
    # The sunshield: a disc in the y-z plane at x = 22, facing the Sun, scorched in a ring where it took the worst.
    for y in range(-20, 21):
        for z in range(-20, 21):
            d = math.hypot(y, z)
            if d <= 20:
                b.set(22, y, z, burnt if (d < 7 or b.rnd.random() < 0.35 - d / 80) else shield)
                if d > 18.5:
                    b.set(21, y, z, shield)
    for (y, z) in ((0, 0), (8, 8), (-8, 8), (8, -8), (-8, -8)):
        for x in range(10, 22):
            b.set(x, y, z, S("truss"))
    # The main deck: a ring of station hull round a central hub, in the shield's shadow.
    disc(b, 0, 0, 0, 12, HULL)
    disc(b, 0, 0, 0, 10.5, S("metal_grating"))
    cylinder(b, 0, 0, 1, 6, 12, HULL, cap=HULL)
    for y in range(1, 6):
        for x in range(-12, 13):
            for z in range(-12, 13):
                d = math.hypot(x, z)
                if d < 11.2:
                    b.set(x, y, z, AIR)
                elif d < 12.4 and y in (3, 4) and (x * 7 + z * 3) % 5 == 0:
                    b.set(x, y, z, S("station_window"))
    for (x, z) in ((0, 9), (0, -9), (9, 0), (-9, 0), (6, 6), (-6, -6), (6, -6), (-6, 6)):
        b.set(x, 5, z, S("station_light"))
    # The control ring: consoles facing in, the terminal with the last log.
    b.set(0, 1, -10, S("data_terminal", facing="south", log=51))
    b.set(-3, 1, -10, S("navigation_console", facing="south"))
    b.set(3, 1, -10, S("radio_set", facing="south"))
    sign(b, 0, 3, -10, ["HELIOS", "solar observatory", "0.12 AU", "crew of 6 / 2081"], facing="south")
    # The coronagraph: a telescope at the hub's dome, looking past the shield's rim.
    b.set(0, 1, 0, S("observatory_telescope", facing="east"))
    b.set(1, 1, 0, S("observatory_telescope", facing="east"))
    for (x, z) in ((-1, -1), (-1, 1), (2, -1), (2, 1)):
        b.set(x, 1, z, S("truss"))
    # The lab (west) and the cabins (south).
    b.set(-9, 1, 4, S("lab_bench", facing="east"))
    b.set(-9, 1, -4, S("lab_bench", facing="east"))
    b.chest(-8, 1, -6, "helios_lab", "east")
    for x in (-5, -2, 2, 5):
        b.set(x, 1, 10, S("bunk_bed", facing="north"))
    b.set(7, 1, 8, S("skeleton_sitting", facing="north"))
    b.chest(8, 1, -7, "helios_stores", "west")
    b.set(-7, 1, 7, S("cryo_pod", facing="north"))
    # The docking pad to the west (the landing zone's centre), a walkway to the station's airlock.
    disc(b, -30, 0, 0, 9, HULL)
    for x in range(-39, -20):
        for z in range(-9, 10):
            if math.hypot(x + 30, z) <= 9:
                for y in range(1, 20):
                    b.set(x, y, z, AIR)
    for x in range(-21, -11):
        for z in (-1, 0, 1):
            b.set(x, 0, z, S("metal_grating"))
        for z in (-2, 2):
            b.set(x, 1, z, S("iron_bars"))
    door_x(b, -12, 1, 0)
    door_x(b, -11, 1, 0)
    tmp = Build("pad", 0)
    landing_pad(tmp, 0, 8)
    for (x, y, z), st in tmp.blocks.items():
        b.set(x - 30, y, z, st)
    # Heliostat mirrors on two booms, north and south, aimed at the shield's edge.
    for side in (-1, 1):
        for k in range(13, 30):
            b.set(0, 2, side * k, S("truss"))
        for x in range(-3, 4):
            for y in range(0, 5):
                b.set(x, y, side * 30, S("heliostat_mirror"))
        b.set(0, 2, side * 31, S("station_radiator"))
    return b


def ice_well():
    """On the ground; the shaft goes down to y = -27, below the shell, into the sea."""
    b = Build("rime/ice_well", 1702)
    ground_pad(b, 18, "rime_frost", "rime_ice", alt="rime_ice", alt_chance=0.2)
    landing_pad(b, 0, 7)
    # The dome over the well head, west of the pad.
    cx, cz = -12, 0
    for x in range(-8, 9):
        for z in range(-8, 9):
            for y in range(0, 9):
                d = math.sqrt(x * x + z * z + (y * 1.1) ** 2)
                if d <= 8:
                    shell = d > 7.1
                    b.set(cx + x, y + 1, cz + z,
                          (S("vael_glass") if shell and y >= 4 else S("vael_hull")) if shell else AIR)
            if math.hypot(x, z) <= 7.5:
                b.set(cx + x, 0, cz + z, S("vael_floor"))
    door_x(b, cx + 7, 1, cz)
    b.set(cx + 7, 1, cz, AIR)
    b.set(cx + 8, 1, cz, AIR)
    b.set(cx + 8, 2, cz, AIR)
    for (x, z) in ((-5, -5), (5, -5), (-5, 5), (5, 5)):
        b.set(cx + x, 1, cz + z, S("vael_light"))
    b.set(cx, 1, cz - 6, S("data_terminal", facing="south", log=52))
    b.set(cx + 3, 1, cz - 6, S("lab_bench", facing="south"))
    b.chest(cx - 3, 1, cz - 6, "ice_well", "south")
    b.set(cx - 6, 1, cz + 2, S("bunk_bed", facing="east"))
    # The shaft: three wide, lined with vael hull, a ladder on its north wall.
    for y in range(-27, 1):
        for x in range(-2, 3):
            for z in range(-2, 3):
                edge = abs(x) == 2 or abs(z) == 2
                b.set(cx + x, y, cz + z, S("vael_hull") if edge else AIR)
        b.set(cx, y, cz - 1, S("ladder", facing="south"))
        if y % 6 == 0:
            b.set(cx + 1, y, cz + 2, S("vael_light"))
    # The listening bell at the sea: a glass hemisphere hanging into the water, dry inside.
    for x in range(-5, 6):
        for z in range(-5, 6):
            for y in range(-34, -27):
                d = math.sqrt(x * x + z * z + ((y + 28) * 1.2) ** 2)
                if d <= 5.5:
                    b.set(cx + x, y, cz + z, S("vael_glass") if d > 4.6 else AIR)
    disc(b, cx, cz, -32, 3.6, S("vael_floor"))
    b.set(cx + 2, -31, cz, S("radio_set", facing="west"))
    sign(b, cx, -30, cz + 3, ["LISTENING BELL", "it sings at", "the low tide", "do not open"], facing="north")
    return b


def worm_watch():
    """On the ground, at the mouth of a cave it digs into the hillside to the north."""
    b = Build("hollow/worm_watch", 1803)
    ground_pad(b, 16, "burrow_silt", "hollow_basalt", alt="cave_moss", alt_chance=0.25)
    landing_pad(b, 0, 7)
    # A low walled post, buttressed against the quakes.
    x0, x1, z0, z1 = 9, 21, -6, 6
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            b.set(x, 0, z, S("vael_floor"))
            for y in range(1, 6):
                wall = x in (x0, x1) or z in (z0, z1)
                roof = y == 5
                b.set(x, y, z, S("vael_hull") if wall or roof else AIR)
                if wall and y == 3 and (x + z) % 3 == 0:
                    b.set(x, y, z, S("vael_glass"))
    for x in range(x0, x1 + 1, 4):
        for (z, dz) in ((z0 - 1, -1), (z1 + 1, 1)):
            for y in range(1, 4):
                b.set(x, y, z, S("vael_pillar"))
            b.set(x, 1, z + dz, S("vael_pillar"))
    door_x(b, x0, 1, 0)
    b.set(x0 + 2, 4, 0, S("vael_light"))
    b.set(x1 - 2, 4, 0, S("vael_light"))
    b.set(x1 - 1, 1, -3, S("data_terminal", facing="west", log=53))
    b.set(x1 - 1, 1, 0, S("lab_bench", facing="west"))
    b.set(x1 - 1, 1, 3, S("radio_set", facing="west"))
    b.chest(x0 + 2, 1, z1 - 1, "worm_watch", "north")
    b.set(x0 + 5, 1, z1 - 1, S("bunk_bed", facing="north"))
    sign(b, x0 - 1, 2, 2, ["WORM WATCH", "the ground is", "hollow here", "listen before you dig"], facing="west")
    # The cave mouth to the north: a burrow, round and silt-floored, going down.
    for k in range(0, 26):
        cz = -12 - k
        cy = 2 - k // 2
        for x in range(-4, 5):
            for y in range(-4, 5):
                d = math.hypot(x, y)
                if d <= 4.4:
                    b.set(x, cy + y, cz, S("burrow_silt") if y == -4 or (d > 3.6 and y < -2) else AIR)
                elif d <= 5.4:
                    b.set(x, cy + y, cz, S("hollow_basalt"))
        if k % 5 == 2:
            b.set(-3, cy + 2, cz, S("glowcap"))
            b.set(3, cy - 2, cz, S("singing_crystal"))
    return b


ALL = [helios_observatory, ice_well, worm_watch]


def loot_tables():
    tables = {
        "helios_lab": [pool((2, 4), [("radiation_shielding", 4, 1, 2), ("salvaged_circuit", 6, 1, 3),
                                     ("corona_sampler", 2, 1, 1), ("battery_cell", 4, 1, 2),
                                     ("titanium_plate", 4, 1, 3), ("repair_kit", 3, 1, 1)])],
        "helios_stores": [pool((3, 5), [("oxygen_canister", 8, 1, 3), ("clean_water_canister", 6, 1, 2),
                                        ("air_filter", 6, 1, 3), ("life_support_unit", 3, 1, 1),
                                        ("recycler_membrane", 3, 1, 2), ("medkit", 3, 1, 1)])],
        "ice_well": [pool((2, 4), [("reef_polyp", 6, 1, 3), ("graviton_chip", 3, 1, 2), ("oxygen_canister", 6, 1, 2),
                                   ("biosample", 3, 1, 2), ("vael_light", 3, 1, 4)])],
        "worm_watch": [pool((2, 4), [("singing_crystal_shard", 6, 1, 3), ("graviton_chip", 3, 1, 2),
                                     ("oxygen_canister", 6, 1, 2), ("repair_kit", 3, 1, 1),
                                     ("biosample", 2, 1, 1)])],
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
