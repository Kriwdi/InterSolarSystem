"""The mothership's add-on modules, built in orbit by the space crane on the hull's mount points.

    python3 tools/worldgen/mothership_modules.py

writes src/main/resources/intersolarsystem/blueprints/module_<name>.txt.gz, in the same frame as the sections
(relative to the assembly crane console, facing north; the mothership dimension lays them out around
Mothership.ORIGIN). The hull is a tube of radius 22 along x (template x 58..402), centred on y 42, z 80; the decks
walk at y 32, 42 and 52.

    shielding   radiation shielding: a second skin (radius 24) over the crew sections, x 160..330, with gaps for
                the window bands, the dome and the wings
    tanks       two propellant tanks on the back (x 80..140) and a cargo hold under the belly (x 128..156) with a
                ladder shaft up into the lower deck
    dome        the observation dome on the back (x 186), a glass hemisphere with the telescope and a small lab,
                a ladder shaft down into the upper deck
    wing        the solar wings to port and starboard (x 248..272) on truss spars, with RTG pods at the tips
"""
import gzip
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BLUEPRINTS = ROOT / "src/main/resources/intersolarsystem/blueprints"
CONSOLE = (235, 1, 132)
SHIP_Y, SHIP_Z = 42, 80
R = 22

DOME_X, DOME_R, DOME_FLOOR = 186, 10, 65
WING_X0, WING_X1, WING_SPAN = 248, 272, 70
CARGO = (128, 156, 11, 19, 70, 90)          # x0, x1, y0, y1, z0, z1 (walls included)
CARGO_SHAFT = (152, 85)
DOME_SHAFT = (186, 80)


def st(name, **props):
    full = name if ":" in name else "intersolarsystem:" + name
    if props:
        full += "[" + ",".join(f"{k}={v}" for k, v in sorted(props.items())) + "]"
    return full


AIR = "minecraft:air"


class Module:
    def __init__(self, name):
        self.name = name
        self.blocks = {}

    def put(self, x, y, z, state):
        self.blocks[(x, y, z)] = state

    def write(self):
        cx, cy, cz = CONSOLE
        rows = sorted(self.blocks.items(), key=lambda kv: (kv[0][1], kv[0][0], kv[0][2]))
        lines = ["# module %s: %d blocks, relative to the crane console (facing north)" % (self.name, len(rows))]
        for (x, y, z), s in rows:
            lines.append(f"{x - cx} {y - cy} {z - cz} {s}")
        BLUEPRINTS.mkdir(parents=True, exist_ok=True)
        with gzip.GzipFile(BLUEPRINTS / ("module_" + self.name + ".txt.gz"), "wb", mtime=0) as f:
            f.write(("\n".join(lines) + "\n").encode())
        print(f"blueprint module_{self.name:10s} {len(rows)}")


def ring(r, step=2):
    """(dy, dz) around a circle of radius r, each cell once."""
    seen = []
    for a10 in range(0, 3600, step):
        a = math.radians(a10 / 10)
        p = (round(r * math.sin(a)), round(r * math.cos(a)))
        if p not in seen:
            seen.append(p)
    return seen


def shielding():
    m = Module("shielding")
    cells = ring(R + 2)
    for x in range(160, 331):
        for (dy, dz) in cells:
            y, z = SHIP_Y + dy, SHIP_Z + dz
            if abs(dy) <= 2:
                continue  # the window band stays clear
            if abs(x - DOME_X) <= DOME_R + 1 and dy > 0 and abs(dz) <= DOME_R + 1:
                continue  # the dome's footing
            if WING_X0 - 1 <= x <= WING_X1 + 1 and abs(dy) <= 4:
                continue  # the wing roots
            edge = x in (160, 330)
            state = st("hazard_concrete") if edge else st("radiation_shielding")
            m.put(x, y, z, state)
        # Stand-offs every 10 blocks between the hull and the shielding.
        if x % 10 == 0:
            for (dy, dz) in ring(R + 1, 30):
                if abs(dy) > 2 and not (WING_X0 - 1 <= x <= WING_X1 + 1 and abs(dy) <= 4):
                    if not (abs(x - DOME_X) <= DOME_R + 1 and dy > 0 and abs(dz) <= DOME_R + 1):
                        m.put(x, SHIP_Y + dy, SHIP_Z + dz, st("truss"))
    return m


def tanks():
    m = Module("tanks")
    # Two propellant tanks lying along the back, on saddles.
    for side in (-7, 7):
        zc = SHIP_Z + side
        yc = SHIP_Y + int(math.sqrt(R * R - side * side)) + 6
        for x in range(80, 141):
            end = x in (80, 140)
            for (dy, dz) in ring(5, 30) if not end else [(dy, dz) for dy in range(-5, 6) for dz in range(-5, 6)
                                                         if dy * dy + dz * dz <= 25]:
                band = x % 12 == 0
                m.put(x, yc + dy, zc + dz, st("station_foil") if band else st("station_hull") if end
                      else st("minecraft:white_concrete"))
            if x % 12 == 6:
                for y in range(SHIP_Y + int(math.sqrt(R * R - side * side)) - 1, yc - 4):
                    for dz in (-2, 2):
                        m.put(x, y, zc + dz, st("truss"))
        # The feed line down into the hull at the stern.
        for y in range(SHIP_Y + 18, yc - 4):
            m.put(84, y, zc, st("pipe", up="true", down="true", north="false", south="false", east="false", west="false"))
        m.put(84, yc - 4, zc, st("coolant_tank"))
    # The cargo hold under the belly.
    x0, x1, y0, y1, z0, z1 = CARGO
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                wall = x in (x0, x1) or y in (y0, y1) or z in (z0, z1)
                if wall:
                    corner = (x in (x0, x1)) + (y in (y0, y1)) + (z in (z0, z1)) >= 2
                    m.put(x, y, z, st("ship_plating") if y == y0 else st("station_foil") if corner
                          else st("station_hull") if (x + y) % 9 else st("station_window"))
                else:
                    m.put(x, y, z, AIR)
    # Racks of chests along both long walls, lamps, a crate stack in the middle.
    for x in range(x0 + 2, x1 - 3):
        for (z, facing) in ((z0 + 1, "south"), (z1 - 1, "north")):
            m.put(x, y0 + 1, z, st("minecraft:chest", facing=facing, type="single", waterlogged="false"))
            m.put(x, y0 + 2, z, st("minecraft:barrel", facing="up", open="false") if x % 3 else
                  st("minecraft:chest", facing=facing, type="single", waterlogged="false"))
    for x in range(x0 + 4, x1 - 4, 6):
        m.put(x, y1 - 1, (z0 + z1) // 2, st("station_light"))
        m.put(x, y0 + 1, (z0 + z1) // 2, st("shipping_crate"))
    # The ladder shaft from the hold up through the belly into the lower deck.
    sx, sz = CARGO_SHAFT
    for y in range(y0 + 1, 32):
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if y >= y1 and (dx, dz) != (0, 0):
                    m.put(sx + dx, y, sz + dz, st("ship_plating"))
        m.put(sx, y, sz, st("minecraft:ladder", facing="north", waterlogged="false"))
        m.put(sx, y, sz + 1, st("ship_plating"))
    return m


def dome():
    m = Module("dome")
    cx, cz = DOME_X, SHIP_Z
    # The footing: a plated ring from the hull up to the floor, and the floor.
    for x in range(cx - DOME_R, cx + DOME_R + 1):
        for z in range(cz - DOME_R, cz + DOME_R + 1):
            d = math.hypot(x - cx, z - cz)
            if d > DOME_R + 0.5:
                continue
            hull_top = SHIP_Y + int(math.sqrt(max(0, R * R - (z - SHIP_Z) ** 2)))
            if d > DOME_R - 1.5:
                for y in range(hull_top, DOME_FLOOR):
                    m.put(x, y, z, st("station_hull") if y % 3 else st("station_foil"))
            m.put(x, DOME_FLOOR, z, st("metal_grating") if d < 3 else st("ship_plating"))
    # The glass hemisphere with a ribbed frame.
    for x in range(cx - DOME_R, cx + DOME_R + 1):
        for z in range(cz - DOME_R, cz + DOME_R + 1):
            for y in range(DOME_FLOOR + 1, DOME_FLOOR + DOME_R + 2):
                d = math.sqrt((x - cx) ** 2 + (z - cz) ** 2 + (y - DOME_FLOOR) ** 2)
                if DOME_R - 0.5 <= d < DOME_R + 0.5:
                    rib = (x - cx) == 0 or (z - cz) == 0 or y == DOME_FLOOR + 1
                    m.put(x, y, z, st("station_hull") if rib and y == DOME_FLOOR + 1 else st("truss") if rib
                          else st("station_glass"))
                elif d < DOME_R - 0.5:
                    m.put(x, y, z, AIR)
    f = DOME_FLOOR + 1
    # The telescope on its pier, the lab around the rim, lights.
    m.put(cx, f, cz - 5, st("observatory_telescope", facing="south"))
    for (x, z, s) in ((cx - 6, cz - 3, st("lab_bench", facing="east")), (cx - 6, cz - 2, st("lab_bench", facing="east")),
                      (cx - 6, cz + 2, st("specimen_tank")), (cx - 6, cz + 3, st("fume_hood", facing="east")),
                      (cx + 6, cz - 3, st("data_terminal", facing="west", log=0)),
                      (cx + 6, cz - 2, st("diagnostic_console", facing="west")),
                      (cx + 6, cz + 2, st("lab_bench", facing="west")), (cx + 6, cz + 3, st("specimen_tank")),
                      (cx - 2, cz + 6, st("server_rack", facing="north")), (cx + 2, cz + 6, st("filing_cabinet", facing="north")),
                      (cx, cz + 6, st("office_desk", facing="north")), (cx, cz + 5, st("office_chair", facing="south")),
                      (cx + 5, cz - 3, st("office_chair", facing="east")), (cx - 3, cz - 6, st("astronaut_seat", facing="south")),
                      (cx + 3, cz - 6, st("astronaut_seat", facing="south"))):
        m.put(x, f, z, s)
    for (dx, dz) in ((-7, 0), (7, 0), (0, 7), (0, -7)):
        m.put(cx + dx, f, cz + dz, st("station_light"))
    # The ladder shaft down into the upper deck (its ceiling is the hull).
    sx, sz = DOME_SHAFT
    for y in range(52, DOME_FLOOR + 1):
        m.put(sx, y, sz, st("minecraft:ladder", facing="north", waterlogged="false"))
        m.put(sx, y, sz + 1, st("ship_plating") if y < DOME_FLOOR else st("metal_grating"))
        if y > 58:
            for (dx, dz) in ((-1, 0), (1, 0), (0, -1), (-1, -1), (1, -1), (-1, 1), (1, 1)):
                m.put(sx + dx, y, sz + dz, st("ship_plating") if y < DOME_FLOOR else m.blocks.get(
                    (sx + dx, y, sz + dz), st("metal_grating")))
    return m


def wing():
    m = Module("wing")
    for side in (-1, 1):
        root = SHIP_Z + side * (R + 1)
        tip = SHIP_Z + side * WING_SPAN
        zs = range(root, tip + side, side)
        # The spar along the wing and its root fitting.
        for z in zs:
            for x in (WING_X0 + 11, WING_X0 + 13):
                m.put(x, SHIP_Y - 1, z, st("truss"))
            m.put(WING_X0 + 12, SHIP_Y - 1, z, st("cable", north="true", south="true", east="false", west="false",
                                                     up="false", down="false"))
        for x in range(WING_X0 + 9, WING_X0 + 16):
            for y in range(SHIP_Y - 3, SHIP_Y + 2):
                m.put(x, y, root, st("station_hull"))
        # Panels in four blankets with a gap at every rib.
        for z in zs:
            if abs(z - SHIP_Z) < R + 4 or abs(z - tip) < 7:
                continue
            for x in range(WING_X0, WING_X1 + 1):
                if x in (WING_X0 + 11, WING_X0 + 12, WING_X0 + 13):
                    continue
                if (abs(z - SHIP_Z) - R) % 12 == 0:
                    m.put(x, SHIP_Y - 1, z, st("truss"))
                else:
                    m.put(x, SHIP_Y - 1, z, st("solar_panel"))
        # The RTG pod at the tip: a radiator-finned stack on a plated deck.
        for x in range(WING_X0 + 6, WING_X0 + 19):
            for z in range(tip - 6 * side, tip + side, side):
                m.put(x, SHIP_Y - 2, z, st("ship_plating"))
        for (dx, dz) in ((0, 0), (0, -3), (0, 3)):
            x, z = WING_X0 + 12 + dx, tip - 3 * side + dz
            m.put(x, SHIP_Y - 1, z, st("rtg"))
            m.put(x, SHIP_Y, z, st("rtg"))
            for fx in (-1, 1):
                m.put(x + fx, SHIP_Y - 1, z, st("station_radiator"))
        m.put(WING_X0 + 7, SHIP_Y - 1, tip - side, st("warning_sign", facing="north" if side > 0 else "south"))
        m.put(WING_X0 + 18, SHIP_Y - 1, tip - side, st("ship_light_red" if side < 0 else "ship_light_green"))
    return m


def main():
    for build in (shielding, tanks, dome, wing):
        build().write()


if __name__ == "__main__":
    main()
