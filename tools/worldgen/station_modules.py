"""The deep-space stations (spaceport/Stations.java): a hub and ten modules round it, each on its own spoke.

    python3 tools/worldgen/station_modules.py

writes src/main/resources/intersolarsystem/blueprints/station_<part>.txt.gz, relative to the hub's floor centre
(the station console stands at 0, 1, -3, facing south; arrivals come in at 0, 1, 2). The station's crane builds a
part block by block, bottom up. Every station has the same plan, so a part's slot is fixed:

    core        the hub: a drum (radius 8) with a glass band, the console, the arrival pad, ten doorways
    living      slot 0: bunks, lockers, a mess table
    factory     slot 1: fabricators, a smelter line, an anvil
    storage     slot 2: crates and chests in racks
    greenhouse  slot 3: hydroponic trays under a glass roof
    solar       slot 4: battery banks inside, two long solar wings outside
    reactor     slot 5: the reactor with its coolant tanks, a blast door
    lab         slot 6: benches, specimen tanks, the diagnostic console
    dock        slot 7: the trade dock: a docking collar outside, a cargo bay with a crane bay
    defence     slot 8: the point-defence mast and its control room
    medbay      slot 9: hospital beds, an oxygen plant

A module is a box (13 x 13, 7 high) at radius 30 along its spoke (angle 36 k, 0 = +x), joined to the hub by a
three-wide tube. Its doorway faces the hub.
"""
import gzip
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BLUEPRINTS = ROOT / "src/main/resources/intersolarsystem/blueprints"

HUB_R = 8
HUB_H = 7
MOD_R = 30
HALF = 6
MOD_H = 7
SLOTS = ["living", "factory", "storage", "greenhouse", "solar", "reactor", "lab", "dock", "defence", "medbay"]


def st(name, **props):
    full = name if ":" in name else "intersolarsystem:" + name
    if props:
        full += "[" + ",".join(f"{k}={v}" for k, v in sorted(props.items())) + "]"
    return full


AIR = "minecraft:air"
HULL = st("station_hull")
PLATING = st("ship_plating")
WINDOW = st("station_window")
GLASS = st("station_glass")
LIGHT = st("station_light")
GRATING = st("metal_grating")
TRUSS = st("truss")


class Part:
    def __init__(self, name):
        self.name = name
        self.blocks = {}

    def put(self, x, y, z, s):
        self.blocks[(x, y, z)] = s

    def get(self, x, y, z):
        return self.blocks.get((x, y, z))

    def write(self):
        rows = sorted(self.blocks.items(), key=lambda kv: (kv[0][1], kv[0][0], kv[0][2]))
        lines = [f"# station {self.name}: {len(rows)} blocks, relative to the hub's floor centre"]
        lines += [f"{x} {y} {z} {s}" for (x, y, z), s in rows]
        BLUEPRINTS.mkdir(parents=True, exist_ok=True)
        with gzip.GzipFile(BLUEPRINTS / f"station_{self.name}.txt.gz", "wb", mtime=0) as f:
            f.write(("\n".join(lines) + "\n").encode())
        print(f"station_{self.name:12s} {len(rows)}")


def facing_to(dx, dz):
    if abs(dx) >= abs(dz):
        return "east" if dx > 0 else "west"
    return "south" if dz > 0 else "north"


def centre(slot):
    a = math.radians(36 * slot)
    return round(MOD_R * math.cos(a)), round(MOD_R * math.sin(a))


# ---------------------------------------------------------------- the hub
def core():
    p = Part("core")
    for x in range(-HUB_R - 1, HUB_R + 2):
        for z in range(-HUB_R - 1, HUB_R + 2):
            d = math.hypot(x, z)
            if d > HUB_R + 0.5:
                continue
            p.put(x, 0, z, PLATING if d < HUB_R - 0.5 else HULL)
            p.put(x, HUB_H, z, GLASS if d < 3 else HULL)
            for y in range(1, HUB_H):
                if d >= HUB_R - 0.5:
                    p.put(x, y, z, GLASS if y in (3, 4) else HULL)
                else:
                    p.put(x, y, z, AIR)
    # Under the floor: a truss keel and the hub's lights.
    for x in range(-HUB_R, HUB_R + 1, 4):
        for z in range(-HUB_R, HUB_R + 1, 4):
            if math.hypot(x, z) < HUB_R - 1:
                p.put(x, HUB_H - 1, z, LIGHT)
    for y in range(-6, 0):
        p.put(0, y, 0, TRUSS)
    p.put(0, -7, 0, st("ship_light_red"))
    # The console and the arrival pad.
    p.put(0, 1, -3, st("space_crane_console", facing="south"))
    p.put(-1, 1, -3, st("radio_set", facing="south"))
    p.put(1, 1, -3, st("locker", facing="south"))
    for (x, z) in ((-1, 2), (0, 2), (1, 2), (-1, 3), (0, 3), (1, 3)):
        p.put(x, 0, z, st("hazard_concrete") if (x, z) != (0, 2) else st("minecraft:yellow_concrete"))
    p.put(0, HUB_H + 1, 0, st("antenna_dish"))
    p.put(0, HUB_H + 2, 0, st("ship_light_green"))
    # The hub wall stays whole where no module is built yet: a module's tube opens its own doorway.
    return p


# ---------------------------------------------------------------- a module's shell
def shell(slot, roof=None, window_band=True):
    p = Part(SLOTS[slot])
    cx, cz = centre(slot)
    for x in range(cx - HALF, cx + HALF + 1):
        for z in range(cz - HALF, cz + HALF + 1):
            edge = x in (cx - HALF, cx + HALF) or z in (cz - HALF, cz + HALF)
            p.put(x, 0, z, HULL if edge else PLATING)
            p.put(x, MOD_H, z, HULL if edge else (roof or HULL))
            for y in range(1, MOD_H):
                if edge:
                    corner = x in (cx - HALF, cx + HALF) and z in (cz - HALF, cz + HALF)
                    p.put(x, y, z, HULL if corner or not window_band or y not in (3, 4) else WINDOW)
                else:
                    p.put(x, y, z, AIR)
    for (dx, dz) in ((-3, -3), (3, -3), (-3, 3), (3, 3)):
        p.put(cx + dx, MOD_H - 1, cz + dz, LIGHT)
    # The tube from the hub: three wide, two high inside, along the spoke.
    a = math.radians(36 * slot)
    ux, uz = math.cos(a), math.sin(a)
    r = HUB_R - 1.0
    while r < MOD_R:
        bx, bz = ux * r, uz * r
        inside_box = abs(round(bx) - cx) < HALF and abs(round(bz) - cz) < HALF
        if inside_box:
            break
        for w in (-2, -1, 0, 1, 2):
            x, z = round(bx - uz * w), round(bz + ux * w)
            if math.hypot(x, z) < HUB_R - 0.6:
                continue
            for y in range(0, 5):
                wall = abs(w) == 2 or y in (0, 4)
                old = p.get(x, y, z)
                if old == AIR:
                    continue
                p.put(x, y, z, (GRATING if y == 0 and not abs(w) == 2 else HULL) if wall else AIR)
        r += 0.5
    # Open the doorways: the hub wall at the spoke and the module's wall facing the hub.
    for w in (-1, 0, 1):
        for rr in (HUB_R - 0.5, HUB_R, HUB_R + 0.5):
            x, z = round(ux * rr - uz * w), round(uz * rr + ux * w)
            for y in (1, 2, 3):
                p.put(x, y, z, AIR)
    for k in range(MOD_R - HALF - 2, MOD_R - HALF + 2):
        for w in (-1, 0, 1):
            x, z = round(ux * k - uz * w), round(uz * k + ux * w)
            if abs(x - cx) <= HALF and abs(z - cz) <= HALF:
                for y in (1, 2, 3):
                    p.put(x, y, z, AIR)
    return p, cx, cz


STEP = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}
OPPOSITE = {"north": "south", "south": "north", "east": "west", "west": "east"}


def bed(p, x, z, inward, name="bunk_bed"):
    """A two-block bed: the head against the wall at (x, z), the foot one step inward."""
    dx, dz = STEP[inward]
    facing = OPPOSITE[inward]
    p.put(x, 1, z, st(name, facing=facing, occupied="false", part="head", single="false"))
    p.put(x + dx, 1, z + dz, st(name, facing=facing, occupied="false", part="foot", single="false"))


def inner(cx, cz):
    """The free floor cells of a module, away from its walls and doorway (for furniture)."""
    return [(x, z) for x in range(cx - HALF + 1, cx + HALF) for z in range(cz - HALF + 1, cz + HALF)]


def far_wall(slot, cx, cz):
    """Furniture along the wall away from the hub: (x, z, facing back to the hub)."""
    a = math.radians(36 * slot)
    ux, uz = math.cos(a), math.sin(a)
    if abs(ux) >= abs(uz):
        x = cx + (HALF - 1) * (1 if ux > 0 else -1)
        return [(x, z, "west" if ux > 0 else "east") for z in range(cz - HALF + 2, cz + HALF - 1)]
    z = cz + (HALF - 1) * (1 if uz > 0 else -1)
    return [(x, z, "north" if uz > 0 else "south") for x in range(cx - HALF + 2, cx + HALF - 1)]


def side_walls(slot, cx, cz):
    """The two walls beside the doorway's axis: lists of (x, z, facing inwards)."""
    a = math.radians(36 * slot)
    ux, uz = math.cos(a), math.sin(a)
    if abs(ux) >= abs(uz):
        return ([(x, cz - HALF + 1, "south") for x in range(cx - HALF + 2, cx + HALF - 1)],
                [(x, cz + HALF - 1, "north") for x in range(cx - HALF + 2, cx + HALF - 1)])
    return ([(cx - HALF + 1, z, "east") for z in range(cz - HALF + 2, cz + HALF - 1)],
            [(cx + HALF - 1, z, "west") for z in range(cz - HALF + 2, cz + HALF - 1)])


# ---------------------------------------------------------------- the modules
def living():
    p, cx, cz = shell(0)
    a, b = side_walls(0, cx, cz)
    for (x, z, f) in a[::3] + b[::3]:
        bed(p, x, z, f)
    for (x, z, f) in far_wall(0, cx, cz)[1:-1]:
        p.put(x, 1, z, st("locker", facing=f))
    for dx in (-1, 0, 1):
        p.put(cx + dx, 1, cz, st("minecraft:spruce_slab", type="top"))
    p.put(cx, 1, cz - 1, st("office_chair", facing="south"))
    p.put(cx, 1, cz + 1, st("office_chair", facing="north"))
    return p


def factory():
    p, cx, cz = shell(1)
    a, b = side_walls(1, cx, cz)
    line = ["fabricator", "fabrication_cabinet", "minecraft:crafting_table", "minecraft:smithing_table"]
    for i, (x, z, f) in enumerate(a[:len(line)]):
        n = line[i]
        p.put(x, 1, z, st(n, facing=f) if ":" not in n else n)
    smelt = ["minecraft:furnace", "minecraft:blast_furnace", "minecraft:furnace", "minecraft:anvil"]
    for i, (x, z, f) in enumerate(b[:len(smelt)]):
        n = smelt[i]
        p.put(x, 1, z, st(n, facing=f) if n != "minecraft:anvil" else st(n, facing="north"))
    for (x, z, f) in far_wall(1, cx, cz)[::2]:
        p.put(x, 1, z, st("pipe"))
        p.put(x, 2, z, st("pipe"))
    return p


def storage():
    p, cx, cz = shell(2, window_band=False)
    a, b = side_walls(2, cx, cz)
    for (x, z, f) in a + b:
        p.put(x, 1, z, st("minecraft:chest", facing=f, type="single", waterlogged="false"))
        p.put(x, 2, z, st("shipping_crate"))
        p.put(x, 3, z, st("minecraft:barrel", facing="up", open="false"))
    for (x, z, f) in far_wall(2, cx, cz):
        p.put(x, 1, z, st("shipping_crate"))
        p.put(x, 2, z, st("shipping_crate"))
    return p


def greenhouse():
    p, cx, cz = shell(3, roof=GLASS)
    for x in range(cx - HALF + 2, cx + HALF - 1):
        for z in range(cz - HALF + 2, cz + HALF - 1):
            if (x - cx) % 3 != 0 and (z - cz) % 3 != 0:
                p.put(x, 1, z, st("hydroponic_tray"))
    p.put(cx, 1, cz, st("minecraft:composter", level="0"))
    for (x, z, f) in far_wall(3, cx, cz)[::3]:
        p.put(x, 2, z, st("minecraft:potted_azalea_bush"))
    return p


def solar():
    p, cx, cz = shell(4)
    a, b = side_walls(4, cx, cz)
    for (x, z, f) in a + b:
        p.put(x, 1, z, st("battery_bank"))
    for (x, z, f) in far_wall(4, cx, cz)[::2]:
        p.put(x, 1, z, st("cable"))
    # Two long wings out of the roof, across the spoke.
    a_ = math.radians(36 * 4)
    ux, uz = math.cos(a_), math.sin(a_)
    # Above the roof (clear of the neighbours), on a mast: the wings reach out across the spoke.
    for y in range(MOD_H + 1, MOD_H + 4):
        p.put(cx, y, cz, TRUSS)
    for s in (-1, 1):
        for k in range(1, HALF + 10):
            x, z = round(cx - uz * k * s), round(cz + ux * k * s)
            p.put(x, MOD_H + 4, z, TRUSS)
            for w in (-2, -1, 1, 2):
                xx, zz = round(x + ux * w), round(z + uz * w)
                p.put(xx, MOD_H + 4, zz, st("solar_panel"))
    return p


def reactor():
    p, cx, cz = shell(5, window_band=False)
    p.put(cx, 1, cz, st("reactor"))
    for (dx, dz) in ((-2, -2), (2, -2), (-2, 2), (2, 2)):
        p.put(cx + dx, 1, cz + dz, st("coolant_tank"))
        p.put(cx + dx, 2, cz + dz, st("coolant_tank"))
    for (x, z, f) in far_wall(5, cx, cz)[::2]:
        p.put(x, 1, z, st("rtg"))
        p.put(x, 3, z, st("pipe"))
    a, b = side_walls(5, cx, cz)
    for (x, z, f) in a[1:2] + b[1:2]:
        p.put(x, 1, z, st("diagnostic_console", facing=f))
    return p


def lab():
    p, cx, cz = shell(6)
    a, b = side_walls(6, cx, cz)
    for (x, z, f) in a[::2]:
        p.put(x, 1, z, st("lab_bench", facing=f))
    for (x, z, f) in b[::2]:
        p.put(x, 1, z, st("specimen_tank"))
    w = far_wall(6, cx, cz)
    p.put(w[len(w) // 2][0], 1, w[len(w) // 2][1], st("diagnostic_console", facing=w[0][2]))
    p.put(w[1][0], 1, w[1][1], st("minecraft:bookshelf"))
    p.put(w[-2][0], 1, w[-2][1], st("minecraft:bookshelf"))
    return p


def dock():
    p, cx, cz = shell(7)
    a, b = side_walls(7, cx, cz)
    for (x, z, f) in a:
        p.put(x, 1, z, st("shipping_crate"))
    for (x, z, f) in b[::2]:
        p.put(x, 1, z, st("minecraft:chest", facing=f, type="single", waterlogged="false"))
    # The docking collar outside the far wall: a ring with lights, an airlock hatch in the wall.
    a_ = math.radians(36 * 7)
    ux, uz = math.cos(a_), math.sin(a_)
    w = far_wall(7, cx, cz)
    mx, mz, f = w[len(w) // 2]
    ox, oz = round(cx + ux * (HALF + 1)), round(cz + uz * (HALF + 1))
    for k in range(0, 4):
        x, z = round(ox + ux * k), round(oz + uz * k)
        for (dy, dw) in ((1, -2), (1, 2), (4, -2), (4, 2), (5, -1), (5, 0), (5, 1), (0, -1), (0, 0), (0, 1)):
            p.put(round(x - uz * dw), dy, round(z + ux * dw), HULL if k < 3 else st("ship_light_green"))
    p.put(mx, 1, mz, st("navigation_console", facing=f))
    return p


def defence():
    p, cx, cz = shell(8)
    a, b = side_walls(8, cx, cz)
    for (x, z, f) in a[1:3] + b[1:3]:
        p.put(x, 1, z, st("diagnostic_console", facing=f))
    # The mast: up through the roof, a dish and two turret heads.
    for y in range(MOD_H, MOD_H + 10):
        p.put(cx, y, cz, TRUSS)
    for (dx, dz) in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        p.put(cx + dx, MOD_H + 9, cz + dz, st("minecraft:lightning_rod", facing="up"))
    p.put(cx, MOD_H + 10, cz, st("antenna_dish"))
    p.put(cx, MOD_H + 11, cz, st("ship_light_red"))
    for (dx, dz) in ((-4, -4), (4, 4)):
        p.put(cx + dx, MOD_H + 1, cz + dz, st("minecraft:dispenser", facing="up", triggered="false"))
        p.put(cx + dx, MOD_H + 2, cz + dz, st("minecraft:end_rod", facing="up"))
    return p


def medbay():
    p, cx, cz = shell(9)
    a, b = side_walls(9, cx, cz)
    for (x, z, f) in a[::3]:
        bed(p, x, z, f, "hospital_bed")
    for (x, z, f) in b[:2]:
        p.put(x, 1, z, st("oxygen_generator"))
    w = far_wall(9, cx, cz)
    for (x, z, f) in w[::2]:
        p.put(x, 1, z, st("locker", facing=f))
    return p


def horizon_deck():
    """The Vael horizon ship's deck, as it hangs in each zone round Umbra: a disc under a glass dome, the helm
    console (north), the arrival spot (south), lights in a ring, a keel of pillars below."""
    p = Part("horizon_deck")
    R = 10
    for x in range(-R - 1, R + 2):
        for z in range(-R - 1, R + 2):
            d = math.hypot(x, z)
            if d > R + 0.5:
                continue
            p.put(x, 0, z, st("vael_floor") if d < R - 0.5 else st("vael_hull"))
            for y in range(1, 8):
                # The dome: a sphere cap of glass, ribbed every eighth of a turn.
                r_at = math.sqrt(max(0.0, (R + 0.5) ** 2 - (y * 1.35) ** 2))
                if abs(d - r_at) < 0.75 or (y == 7 and d < r_at):
                    rib = round(math.degrees(math.atan2(z, x))) % 45 < 6
                    p.put(x, y, z, st("vael_hull") if rib else st("vael_glass"))
                elif d < r_at:
                    p.put(x, y, z, AIR)
    for a in range(0, 360, 45):
        x, z = round((R - 1.5) * math.cos(math.radians(a))), round((R - 1.5) * math.sin(math.radians(a)))
        p.put(x, 1, z, st("vael_light"))
    for (x, z) in ((-4, -4), (4, -4), (-4, 4), (4, 4), (0, 0)):
        for y in range(-6, 0):
            p.put(x, y, z, st("vael_pillar"))
    p.put(0, 1, -5, st("navigation_console", facing="south"))
    p.put(-2, 1, -5, st("vael_light"))
    p.put(2, 1, -5, st("vael_light"))
    for (x, z) in ((-1, 3), (0, 3), (1, 3)):
        p.put(x, 0, z, st("vael_hull"))
    return p


def main():
    horizon_deck().write()
    core().write()
    for make in (living, factory, storage, greenhouse, solar, reactor, lab, dock, defence, medbay):
        make().write()


if __name__ == "__main__":
    main()
