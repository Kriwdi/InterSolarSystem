"""The mothership as a wheel: a hub on an axle, and a ring of twelve sectors, each joined to the hub by its own spoke.

    python3 tools/worldgen/wheel_ship.py

writes src/main/resources/intersolarsystem/blueprints/<section>.txt.gz (the ten sections the crane builds in the
assembly hall) and module_<name>.txt.gz (the four modules the space crane adds in orbit), relative to the crane
console (template (235, 1, 132), facing north). Mothership.java, ResearchShip.java and SpaceCrane.java use the same
numbers (HUB, ring radii, deck heights, the berth).

    keel        the hub: a drum (radius 13) on a truss axle, four decks, the ladder up the axle
    engines     the drive under the hub: seven nozzles pointing down, the engine room on the hub's lowest deck
    hull        sector 3 (south): the gateway, the airlock where the small ship docks, the infirmary above
    bridge      sector 0 (east): the command deck with the helm, the captain's briefing room above
    quarters    sector 1: the mess and galley, cabins above
    hydroponics sector 4: two decks of farm beds
    life_support sector 6: scrubbers and oxygen plant, water recycling above
    reactor     sector 7: the reactor ring in a double-height hall
    hangar      sector 9 (north): the research ship's berth in a double-height bay, the hangar lift
    laboratory  sector 10: the labs, the library and survey room above
    modules     the gaps of the base wheel (sectors 2, 5, 8, 11): with all four the ring is whole
        dome        sector 2: the observation dome, the telescope
        wing        sector 5: the power sector, a solar wing reaching out of the ring, RTG pods
        shielding   sector 8: the storm shelter with radiation shielding, the deflector mast
        tanks       sector 11: the cargo hold below, the propellant tanks on the roof

The sector k spans the angles 30k - 15 .. 30k + 15 (angle 0 is +x, 90 is +z); its spoke runs along 30k.
"""
import gzip
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BLUEPRINTS = ROOT / "src/main/resources/intersolarsystem/blueprints"
CONSOLE = (235, 1, 132)
CX, CZ = 235, 64              # the wheel's centre (the axle)
HUB_R = 13
HUB_Y0, HUB_Y1 = 26, 62       # the hub's bottom and roof
HUB_FLOORS = (35, 44, 53)
R_IN, R_OUT = 46, 60          # the ring's walls
FLOOR, UPPER, ROOF = 35, 44, 53
CORRIDOR = (51.5, 54.5)       # the walk round the ring, kept clear
SPOKE_W = 2                   # the spoke's half-width (outside)

AIR = "minecraft:air"

SECTORS = {0: "bridge", 1: "quarters", 2: "module_dome", 3: "hull", 4: "hydroponics", 5: "module_wing",
           6: "life_support", 7: "reactor", 8: "module_shielding", 9: "hangar", 10: "laboratory",
           11: "module_tanks"}
DOUBLE = {"reactor", "hangar", "module_dome"}   # no upper deck
# The research ship's berth (its anchor: the stern at x - 1, the floor at y, the beam z - 3 .. z + 3).
BERTH = (226, 36, 11)


def st(name, **props):
    full = name if ":" in name else "intersolarsystem:" + name
    if props:
        full += "[" + ",".join(f"{k}={v}" for k, v in sorted(props.items())) + "]"
    return full


PLATING = st("ship_plating")
HULL = st("station_hull")
WINDOW = st("station_window")
GLASS = st("station_glass")
LIGHT = st("station_light")
GRATING = st("metal_grating")
TRUSS = st("truss")


# The name on the signs of each sector (DeckSignBlock.Label).
SECTOR_LABEL = {0: "bridge", 1: "quarters", 2: "observatory", 3: "gateway", 4: "hydroponics", 5: "power",
                6: "life_support", 7: "reactor", 8: "shelter", 9: "hangar", 10: "laboratory", 11: "cargo"}


def sign(label, facing, arrow="none"):
    """A lit wayfinding plate on a wall (the text is drawn in the player's language)."""
    return st("deck_sign", arrow=arrow, facing=facing, label=label)


def ladder(facing):
    return st("minecraft:ladder", facing=facing, waterlogged="false")


def cardinal(dx, dz):
    """The nearest of the four directions to a vector in x/z."""
    if abs(dx) >= abs(dz):
        return "east" if dx > 0 else "west"
    return "south" if dz > 0 else "north"


def angle(x, z):
    return math.degrees(math.atan2(z - CZ, x - CX)) % 360


def sector_of(x, z):
    return int(((angle(x, z) + 15) % 360) // 30)


def in_ring(x, z):
    return R_IN - 0.5 <= math.hypot(x - CX, z - CZ) < R_OUT + 0.5


class Piece:
    def __init__(self, name):
        self.name = name
        self.blocks = {}

    def put(self, x, y, z, state):
        self.blocks[(x, y, z)] = state

    def get(self, x, y, z):
        return self.blocks.get((x, y, z))

    def write(self):
        cx, cy, cz = CONSOLE
        rows = sorted(self.blocks.items(), key=lambda kv: (kv[0][1], kv[0][0], kv[0][2]))
        lines = ["# %s: %d blocks, relative to the crane console (facing north)" % (self.name, len(rows))]
        for (x, y, z), s in rows:
            lines.append(f"{x - cx} {y - cy} {z - cz} {s}")
        BLUEPRINTS.mkdir(parents=True, exist_ok=True)
        with gzip.GzipFile(BLUEPRINTS / (self.name + ".txt.gz"), "wb", mtime=0) as f:
            f.write(("\n".join(lines) + "\n").encode())
        old = BLUEPRINTS / (self.name + ".txt")
        if old.exists():
            old.unlink()
        print(f"blueprint {self.name:18s} {len(rows)}")


# ---------------------------------------------------------------- the hub
def keel():
    p = Piece("keel")
    for x in range(CX - HUB_R - 1, CX + HUB_R + 2):
        for z in range(CZ - HUB_R - 1, CZ + HUB_R + 2):
            d = math.hypot(x - CX, z - CZ)
            if d > HUB_R + 0.5:
                continue
            wall = d > HUB_R - 0.5
            for y in range(HUB_Y0, HUB_Y1 + 1):
                if y in (HUB_Y0, HUB_Y1):
                    roof_glass = y == HUB_Y1 and d < HUB_R - 2 and (x - CX) % 4 and (z - CZ) % 4
                    lamp = (y == HUB_Y0 or not roof_glass) and (3.5 <= d < 4.5 or 8.5 <= d < 9.5) \
                        and (x * 2 + z) % 3 == 0
                    p.put(x, y, z, GLASS if roof_glass else LIGHT if lamp else HULL)
                elif wall:
                    window = y in (38, 47, 56, 57) and (x + z) % 3
                    # Wall lamps at shoulder height on every deck (the ceiling lights alone left the floors dark).
                    lamp = y in (30, 41, 50, 59) and (x + z) % 3 == 1
                    p.put(x, y, z, LIGHT if lamp else WINDOW if window else st("ship_stripe") if y == 40 else HULL)
                elif y in HUB_FLOORS:
                    lamp = (4.5 <= d < 5.5 or 9.5 <= d < 10.5) and (x * 2 + z) % 3 == 0
                    p.put(x, y, z, GRATING if d < 2.5 else LIGHT if lamp else PLATING)
            # Ceiling lights on every deck.
            if not wall and (x - CX) % 4 == 2 and (z - CZ) % 4 == 2:
                for y in (34, 43, 52):
                    p.put(x, y, z, LIGHT)
    # The axle: a truss column through the hub, out above and below; the ladder up it.
    for y in range(HUB_Y0 - 14, HUB_Y1 + 10):
        p.put(CX, y, CZ - 1, TRUSS)
    for y in range(HUB_Y0 + 1, HUB_Y1):
        p.put(CX, y, CZ, ladder("south"))
    for y in range(HUB_Y1 + 1, HUB_Y1 + 10):
        for (dx, dz) in ((1, -1), (-1, -1), (0, -2)):
            if y % 3 == 0:
                p.put(CX + dx, y, CZ + dz, TRUSS)
    p.put(CX, HUB_Y1 + 10, CZ - 1, st("antenna_dish"))
    # Truss rings round the drum.
    for y in (HUB_Y0 + 1, HUB_Y1 - 1):
        for a in range(0, 360, 4):
            p.put(round(CX + (HUB_R + 1) * math.cos(math.radians(a))), y,
                  round(CZ + (HUB_R + 1) * math.sin(math.radians(a))), TRUSS)
    # The main deck (the spokes' level): a junction with a ring bench, plants and a map table.
    for a in range(0, 360, 30):
        x, z = round(CX + 7 * math.cos(math.radians(a + 15))), round(CZ + 7 * math.sin(math.radians(a + 15)))
        p.put(x, 36, z, st("minecraft:potted_azalea_bush"))
    for (dx, dz) in ((3, 2), (3, 3), (4, 2), (4, 3)):
        p.put(CX + dx, 36, CZ + dz, st("minecraft:light_blue_stained_glass"))
    p.put(CX + 3, 37, CZ + 2, st("minecraft:end_rod", facing="up"))
    # The way to the bridge: lights in the floor from where the crew comes aboard to the bridge's spoke.
    for x in range(CX + 3, CX + HUB_R, 2):
        p.put(x, 35, CZ, LIGHT)
    # The deck directory (right click: where everything is) by the boarding point, facing the junction.
    p.put(CX + 7, 36, CZ - 3, st("departure_board"))
    p.put(CX + 7, 36, CZ + 3, st("departure_board"))
    # The workshop on the upper deck, round the axle: the benches, the furnaces, the recycler with its refinery.
    tools = [st("minecraft:crafting_table"), st("minecraft:furnace", facing="north", lit="false"),
             st("minecraft:blast_furnace", facing="north", lit="false"), st("minecraft:smithing_table"),
             st("minecraft:anvil", facing="north"), st("minecraft:stonecutter", facing="north"),
             st("minecraft:grindstone", face="floor", facing="north"), st("minecraft:loom", facing="north"),
             st("recycler"), st("refinery_module"), st("minecraft:cartography_table"),
             st("minecraft:smoker", facing="north", lit="false")]
    for i, state in enumerate(tools):
        a = math.radians(i * 30 + 15)
        x, z = round(CX + 6 * math.cos(a)), round(CZ + 6 * math.sin(a))
        if "facing=north" in state:
            state = state.replace("facing=north", "facing=" + cardinal(x - CX, z - CZ))
        p.put(x, 45, z, state)
    # Upper deck: the stores (chests and crates round the axle). Top deck: the lounge under the glass roof.
    for a in range(0, 360, 20):
        x, z = round(CX + 10 * math.cos(math.radians(a))), round(CZ + 10 * math.sin(math.radians(a)))
        p.put(x, 45, z, st("shipping_crate") if a % 40 else st("minecraft:barrel", facing="up", open="false"))
        if a % 60 == 0:
            p.put(x, 54, z, st("park_bench", facing=cardinal(CX - x, CZ - z)))
        elif a % 60 == 20:
            p.put(x, 54, z, st("minecraft:potted_fern"))
    return p


def engines():
    p = Piece("engines")
    nozzles = [(0, 0)] + [(round(7 * math.cos(math.radians(a))), round(7 * math.sin(math.radians(a))))
                          for a in range(0, 360, 60)]
    for (dx, dz) in nozzles:
        for y in range(HUB_Y0 - 12, HUB_Y0):
            rr = 1.5 + (HUB_Y0 - y) * 0.22
            for x in range(-4, 5):
                for z in range(-4, 5):
                    d = math.hypot(x, z)
                    if rr - 1 <= d <= rr:
                        p.put(CX + dx + x, y, CZ + dz + z, st("ship_thruster") if y < HUB_Y0 - 8 else st("rusted_panel"))
        # The engine core on the lowest deck and the feed line.
        if (dx, dz) != (0, 0):
            p.put(CX + dx, HUB_Y0 + 1, CZ + dz, st("lander_engine"))
            p.put(CX + dx, HUB_Y0 + 2, CZ + dz, st("pipe", up="true", down="true", north="false", south="false",
                                                     east="false", west="false"))
            p.put(CX + dx, HUB_Y0 + 3, CZ + dz, st("coolant_tank"))
    # The thrust frame under the drum.
    for a in range(0, 360, 3):
        for r in (5, 10):
            p.put(round(CX + r * math.cos(math.radians(a))), HUB_Y0 - 1, round(CZ + r * math.sin(math.radians(a))),
                  TRUSS)
    for (dx, dz, f) in ((-3, 9, "north"), (3, 9, "north"), (0, -9, "south")):
        p.put(CX + dx, HUB_Y0 + 1, CZ + dz, st("control_cabinet", facing=f))
    p.put(CX - 9, HUB_Y0 + 1, CZ, st("diagnostic_console", facing="east"))
    p.put(CX - 9, HUB_Y0 + 2, CZ + 2, st("warning_sign", facing="east"))
    return p


# ---------------------------------------------------------------- the ring's sectors
class Sector(Piece):
    """A sector of the ring: its floor, walls, roof, decks, bulkheads with doorways, its spoke, its ladder, lights.
    Furniture is placed in the sector's own frame: u along the ring (+ towards the next sector), v the radius."""

    def __init__(self, name, k):
        super().__init__(name)
        self.k = k
        self.theta = math.radians(30 * k)
        self.double = name in DOUBLE
        self.module = name.startswith("module_")
        self.shell()

    def at(self, u, v):
        c, s = math.cos(self.theta), math.sin(self.theta)
        return round(CX + v * c - u * s), round(CZ + v * s + u * c)

    def face(self, du, dv):
        """The direction (east/south/...) of a local direction (du along the ring, dv outwards)."""
        c, s = math.cos(self.theta), math.sin(self.theta)
        return cardinal(dv * c - du * s, dv * s + du * c)

    def cells(self):
        for x in range(CX - R_OUT - 1, CX + R_OUT + 2):
            for z in range(CZ - R_OUT - 1, CZ + R_OUT + 2):
                if in_ring(x, z) and sector_of(x, z) == self.k:
                    yield x, z

    def shell(self):
        k = self.k
        self.bulkhead = set()
        self.interior = set()
        neighbours = {}
        for x, z in self.cells():
            r = math.hypot(x - CX, z - CZ)
            wall = r < R_IN + 0.5 or r >= R_OUT - 0.5
            other = [sector_of(x + dx, z + dz) for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1))
                     if in_ring(x + dx, z + dz) and sector_of(x + dx, z + dz) != k]
            if not wall and other:
                self.bulkhead.add((x, z))
                neighbours[(x, z)] = other[0]
            elif not wall:
                self.interior.add((x, z))
            # Floor lamps along the corridor and in the middle of each room half, every third cell.
            floor_lamp = ((52.5 <= r < 53.5) or (49.5 <= r < 50.5) or (56.5 <= r < 57.5)) and (x * 2 + z) % 3 == 0
            for y in range(FLOOR, ROOF + 1):
                if y == FLOOR:
                    self.put(x, y, z, LIGHT if floor_lamp and not wall else PLATING)
                elif y == UPPER and not self.double and floor_lamp and not wall:
                    self.put(x, y, z, LIGHT)
                elif y == ROOF:
                    stripe = 52.5 <= r < 53.5
                    self.put(x, y, z, st("ship_stripe") if stripe else HULL)
                elif wall:
                    outer = r >= R_OUT - 0.5
                    band = y in ((37, 38, 46, 47) if outer else (38, 47)) and (x + z) % 4
                    if self.double and outer and y in (41, 42, 43):
                        band = (x + z) % 4
                    # Wall lamps at shoulder height on both decks (in the tall halls at two heights too).
                    lamp = y in (40, 49) and (x + z) % 3 == 1
                    self.put(x, y, z, LIGHT if lamp else WINDOW if band else HULL)
                elif (x, z) in self.bulkhead:
                    self.put(x, y, z, PLATING)
                elif y == UPPER and not self.double:
                    self.put(x, y, z, PLATING)
            if (x, z) in self.interior and x % 3 == 0 and z % 3 == 0:
                for y in ((UPPER - 1, ROOF - 1) if not self.double else (ROOF - 1,)):
                    self.put(x, y, z, LIGHT)
        # Doorways in the bulkheads, on the corridor; to a module's gap the base wheel puts glass until it is built.
        door_signs = {}
        for (x, z), other in neighbours.items():
            r = math.hypot(x - CX, z - CZ)
            if not CORRIDOR[0] <= r <= CORRIDOR[1]:
                continue
            gap = SECTORS[other].startswith("module_") and not self.module
            decks = [36]
            if not self.double and SECTORS[other] not in DOUBLE:
                decks.append(45)
            # The sign over the door names the sector it leads to (from the doorway cell nearest the corridor's
            # middle).
            best = door_signs.get(other)
            if best is None or abs(r - 53) < abs(best[0] - 53):
                door_signs[other] = (r, x, z, decks)
            for y0 in decks:
                for y in range(y0, y0 + 3):
                    self.put(x, y, z, GLASS if gap else AIR)
            if self.module:
                # Open the neighbour's glass too (its doorway cells next to ours).
                for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, nz = x + dx, z + dz
                    if in_ring(nx, nz) and sector_of(nx, nz) == other:
                        for y0 in decks:
                            for y in range(y0, y0 + 3):
                                self.put(nx, y, nz, AIR)
        for other, (_, x, z, decks) in door_signs.items():
            for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if (x + dx, z + dz) in self.interior:
                    for y0 in decks:
                        self.put(x + dx, y0 + 3, z + dz, sign(SECTOR_LABEL[other], cardinal(dx, dz)))
                    break
        self.spoke()
        if not self.double:
            self.ladder_shaft()
        self.signs()

    def spoke(self):
        """The spoke from the hub's wall to the ring's inner wall, at the main deck: a plated tube, 3 wide inside."""
        c, s = math.cos(self.theta), math.sin(self.theta)
        for x in range(CX - R_IN - 3, CX + R_IN + 4):
            for z in range(CZ - R_IN - 3, CZ + R_IN + 4):
                t = (x - CX) * c + (z - CZ) * s
                w = abs(-(x - CX) * s + (z - CZ) * c)
                if not (HUB_R - 1.5 <= t <= R_IN + 1.5) or w > SPOKE_W + 0.5:
                    continue
                inner = w <= SPOKE_W - 0.5
                for y in range(FLOOR, FLOOR + 5):
                    if inner and FLOOR < y < FLOOR + 4:
                        self.put(x, y, z, AIR)
                    elif HUB_R + 0.5 <= t <= R_IN - 0.5:
                        window = y == FLOOR + 2 and not inner and int(t) % 4 == 0
                        self.put(x, y, z, WINDOW if window else GRATING if (y == FLOOR and inner) else PLATING)
                if inner and HUB_R + 2 <= t <= R_IN - 2 and int(round(t)) % 3 == 0:
                    self.put(x, FLOOR + 4, z, LIGHT)
            # A truss over the spoke.
        for t in range(HUB_R + 1, R_IN):
            x, z = round(CX + t * c), round(CZ + t * s)
            self.put(x, FLOOR + 5, z, TRUSS)

    def signs(self):
        """This sector's name: over its spoke's mouth in the hub, and on the outer wall facing the spoke (both decks)."""
        label = SECTOR_LABEL[self.k]
        c, s = math.cos(self.theta), math.sin(self.theta)
        x, z = round(CX + (HUB_R - 1) * c), round(CZ + (HUB_R - 1) * s)
        self.put(x, FLOOR + 4, z, sign(label, cardinal(-c, -s)))
        x, z = self.at(0, R_OUT - 1)
        decks = (FLOOR + 4,) if self.double else (FLOOR + 4, UPPER + 4)
        for y in decks:
            self.put(x, y, z, sign(label, self.face(0, -1)))

    def ladder_shaft(self):
        """A ladder from the main deck up through the upper deck, on the corridor's inner side."""
        u, v = 5, 50
        x, z = self.at(u, v)
        f = self.face(0, 1)
        back = {"east": (-1, 0), "west": (1, 0), "south": (0, -1), "north": (0, 1)}[f]
        for y in range(FLOOR + 1, UPPER + 1):
            self.put(x, y, z, ladder(f))
            self.put(x + back[0], y, z + back[1], PLATING)
        self.ladder_cell = (x, z)

    def free(self, x, z, corridor_ok=False):
        if (x, z) not in self.interior:
            return False
        if getattr(self, "ladder_cell", None) and abs(x - self.ladder_cell[0]) + abs(z - self.ladder_cell[1]) <= 1:
            return False
        r = math.hypot(x - CX, z - CZ)
        if not corridor_ok and CORRIDOR[0] - 0.5 <= r <= CORRIDOR[1] + 0.5:
            return False
        # The spoke's entrance.
        c, s = math.cos(self.theta), math.sin(self.theta)
        w = abs(-(x - CX) * s + (z - CZ) * c)
        if w <= SPOKE_W + 0.5 and r < CORRIDOR[0]:
            return False
        return True

    def place(self, u, v, y, state, corridor_ok=False):
        x, z = self.at(u, v)
        if self.free(x, z, corridor_ok):
            self.put(x, y, z, state)
            return True
        return False

    def bed(self, u, v, y, name, inward):
        """A two-block bed: the head at (u, v) against the wall, the foot the next cell inward. The sectors sit at
        30 degree steps, so the foot is taken one block along the (cardinal) facing, not from (u, v + inward)."""
        step = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}
        inwards = self.face(0, inward)
        dx, dz = step[inwards]
        x, z = self.at(u, v)
        if not (self.free(x, z) and self.free(x + dx, z + dz)):
            return
        if self.blocks.get((x + dx, y, z + dz), AIR) not in (AIR,) and "carpet" not in self.blocks[(x + dx, y, z + dz)]:
            return
        facing = self.face(0, -inward)
        self.put(x, y, z, st(name, facing=facing, occupied="false", part="head", single="false"))
        self.put(x + dx, y, z + dz, st(name, facing=facing, occupied="false", part="foot", single="false"))

    def rows(self, y, inner, outer, step=2, umax=11):
        """Calls inner(u) / outer(u) for spots along the inner (v 48) and outer (v 58) walls."""
        for u in range(-umax, umax + 1, step):
            if inner:
                inner(u)
            if outer:
                outer(u)


def deck_y(upper):
    return UPPER + 1 if upper else FLOOR + 1


def bridge():
    s = Sector("bridge", 0)
    y = deck_y(False)
    # The command deck: carpet, the helm facing out of the ring, the captain's seat, two arcs of stations.
    for u in range(-11, 12):
        for v in range(47, 60):
            x, z = s.at(u, v)
            if (x, z) in s.interior:
                s.put(x, FLOOR, z, st("office_carpet"))
    # A block's "facing" is its front (screen, keyboard): every console faces its seat, the seats face the consoles.
    s.place(0, 57, y, st("mothership_helm", facing=s.face(0, -1)))
    s.place(0, 55, y, st("astronaut_seat", facing=s.face(0, 1)))
    # The status wall over the helm, in the captain's eyeline (three blocks wide, two high: this is its middle).
    s.place(0, 59, y + 1, st("status_display", facing=s.face(0, -1)))
    for u in (-9, -7, -5, 5, 7, 9):
        s.place(u, 58, y, st("navigation_console" if abs(u) == 7 else "flight_panel", facing=s.face(0, -1)))
        s.place(u, 57, y, st("astronaut_seat", facing=s.face(0, 1)))
    for u in (-8, -4, 4, 8):
        s.place(u, 48, y, st("diagnostic_console" if abs(u) == 4 else "radio_set", facing=s.face(0, 1)))
        s.place(u, 49, y, st("office_chair", facing=s.face(0, -1)))
    s.place(-6, 48, y, st("data_terminal", facing=s.face(0, 1), log=0))
    for (du, dv) in ((-1, 0), (0, 0), (-1, 1), (0, 1)):
        s.place(-6 + du, 56 + dv, y, st("minecraft:light_blue_stained_glass"))
    s.place(-6, 56, y + 1, st("minecraft:end_rod", facing="up"))
    # Above: the briefing room and the captain's cabin.
    y = deck_y(True)
    for u in range(-3, 4):
        s.place(u, 57, y, st("office_desk", facing=s.face(0, -1)))
        s.place(u, 56, y, st("office_chair", facing=s.face(0, 1)))
    s.bed(-9, 57, y, "bunk_bed", -1)
    s.place(-9, 49, y, st("locker", facing=s.face(0, 1)))
    s.place(9, 49, y, st("minecraft:bookshelf"))
    s.place(8, 49, y, st("minecraft:bookshelf"))
    s.place(9, 57, y, st("filing_cabinet", facing=s.face(0, -1)))
    return s


def quarters():
    s = Sector("quarters", 1)
    y = deck_y(False)
    # The mess: long tables, the galley along the outer wall.
    for v in (48, 49):
        for u in range(-10, 11):
            if abs(u) > 1:
                s.place(u, v, y, st("minecraft:smooth_stone_slab", type="top", waterlogged="false") if v == 49 else
                        st("minecraft:spruce_stairs", facing=s.face(0, 1), half="bottom", shape="straight",
                           waterlogged="false"))
    for u in range(-10, 11, 2):
        s.place(u, 58, y, st("minecraft:smoker", facing=s.face(0, -1), lit="false") if u % 4 == 0
                else st("minecraft:cauldron"))
        s.place(u + 1, 58, y, st("minecraft:barrel", facing="up", open="false"))
    for u in (-6, 0, 6):
        s.place(u, 56, y, st("vending_machine", facing=s.face(0, -1)))
    # Cabins above: a bunk, a locker, a desk each, partitions between them.
    y = deck_y(True)
    for u in range(-10, 11, 4):
        for (v0, f) in ((48, 1), (58, -1)):
            for dv in range(0, 3):
                for dy in range(0, 3):
                    s.place(u - 1, v0 + dv * f, y + dy, PLATING)
            s.place(u + 1, v0 + f, y, st("minecraft:" + ("blue" if u % 8 else "brown") + "_carpet"))
            s.place(u + 1, v0, y, st("locker", facing=s.face(0, f)))
            s.place(u + 2, v0, y, st("office_desk", facing=s.face(0, f)))
            s.bed(u, v0, y, "bunk_bed", f)
    return s


def hull():
    """The gateway (sector 3, south): the airlock in the outer wall where the small ship docks, suit lockers, the
    decontamination showers; the infirmary and a lounge above."""
    s = Sector("hull", 3)
    y = deck_y(False)
    # The airlock: hazard frame round the hatch's gangway (Mothership.dockShip cuts the passage).
    for u in (-2, 2):
        for v in (57, 58, 59):
            s.place(u, v, y, st("hazard_concrete"))
            s.place(u, v, y + 1, st("hazard_concrete"))
            s.place(u, v, y + 2, st("hazard_concrete"))
    for u in range(-1, 2):
        s.place(u, 56, y + 3, st("warning_sign", facing=s.face(0, -1)) if u == 0 else PLATING)
    for u in range(-10, -3, 2):
        s.place(u, 58, y, st("locker", facing=s.face(0, -1)))
        s.place(u, 48, y, st("medical_cabinet", facing=s.face(0, 1)) if u == -10 else st("park_bench",
                                                                                          facing=s.face(0, -1)))
    for u in range(4, 11, 3):
        s.place(u, 58, y, st("repair_station", facing=s.face(0, -1)) if u == 7 else st("shipping_crate"))
        s.place(u, 48, y, st("minecraft:potted_azalea_bush"))
    y = deck_y(True)
    for u in range(-10, 0, 3):
        s.bed(u, 58, y, "hospital_bed", -1)
        s.place(u + 1, 58, y, st("iv_stand"))
    s.place(-10, 48, y, st("medical_cabinet", facing=s.face(0, 1)))
    s.place(-8, 48, y, st("cryo_pod", facing=s.face(0, 1)))
    for u in range(3, 11, 3):
        s.place(u, 58, y, st("park_bench", facing=s.face(0, -1)))
        s.place(u + 1, 58, y, st("minecraft:potted_fern"))
    return s


def hydroponics():
    s = Sector("hydroponics", 4)
    crops = [st("minecraft:wheat", age=7), st("minecraft:carrots", age=7), st("minecraft:potatoes", age=7),
             st("minecraft:beetroots", age=3)]
    for upper in (False, True):
        y = deck_y(upper)
        for x, z in sorted(s.interior):
            if not s.free(x, z):
                continue
            r = math.hypot(x - CX, z - CZ)
            band = int(r)
            if band in (48, 49, 56, 57):
                # Living soil, tilled and watered: the crops stand on farmland (wheat pops off anything else).
                s.put(x, y - 1, z, st("minecraft:farmland", moisture=7))
                s.put(x, y, z, crops[(x + z + band) % 4])
            elif band in (50, 58):
                if (x + z) % 3 == 0:
                    s.put(x, y, z, st("minecraft:composter", level=0))
                else:
                    # The irrigation channel, sunk into the deck.
                    s.put(x, y - 1, z, st("minecraft:water", level=0))
            if band in (48, 57) and (x + z) % 4 == 0:
                s.put(x, y + 6 if not upper else y + 6, z, st("ceiling_light"))
        s.place(-10, 50, y, st("specimen_tank"))
        s.place(10, 50, y, st("minecraft:barrel", facing="up", open="false"))
    return s


def life_support():
    s = Sector("life_support", 6)
    y = deck_y(False)
    for u in range(-10, 11, 3):
        if abs(u) <= 1:
            continue
        s.place(u, 48, y, st("life_support_unit"))
        s.place(u, 58, y, st("life_support_unit"))
        s.place(u, 49, y + 1, st("station_radiator"))
        s.place(u, 57, y + 1, st("station_radiator"))
    for u in (-2, 2):
        s.place(u, 58, y, st("control_cabinet", facing=s.face(0, -1)))
    s.place(0, 58, y, st("diagnostic_console", facing=s.face(0, -1)))
    s.place(0, 57, y, st("office_chair", facing=s.face(0, 1)))
    s.place(-11, 56, y + 2, st("warning_sign", facing=s.face(1, 0)))
    # Above: the water recycling tanks (glass-banded iron) and the coolant store.
    y = deck_y(True)
    for u in (-8, -3, 3, 8):
        for v in (49, 57):
            for dy in range(0, 5):
                s.place(u, v, y + dy, st("minecraft:light_blue_stained_glass") if 0 < dy < 4 and dy % 2
                        else st("minecraft:iron_block"))
    for u in (-6, 0, 6):
        s.place(u, 57, y, st("coolant_tank", facing="north", level=0))
    return s


def reactor():
    """A double-height hall: the reactor ring standing in the middle, coolant tanks, cable runs, the control desk."""
    s = Sector("reactor", 7)
    c, sn = math.cos(s.theta), math.sin(s.theta)
    # The ring stands across the sector (its axis along the ring), centred mid-deck.
    vc, yc = 54, 44
    for a in range(0, 360, 4):
        for du in (-1, 0, 1):
            v = vc + 6 * math.cos(math.radians(a))
            y = yc + round(6 * math.sin(math.radians(a)))
            x, z = s.at(du, v)
            s.put(x, y, z, st("reactor") if du == 0 else PLATING)
    x, z = s.at(0, vc)
    s.put(x, yc, z, st("minecraft:beacon"))
    for v in range(vc - 5, vc + 6):
        if v != vc:
            x, z = s.at(0, v)
            s.put(x, yc, z, st("cable", east="true", west="true", north="false", south="false", up="false",
                               down="false"))
    # Plinth under the ring.
    for du in (-2, -1, 0, 1, 2):
        for v in (vc - 1, vc, vc + 1):
            x, z = s.at(du, v)
            for y in range(FLOOR + 1, yc - 5):
                s.put(x, y, z, PLATING)
    y = deck_y(False)
    for u in (-9, -6, 6, 9):
        for v in (48, 58):
            s.place(u, v, y, st("coolant_tank"))
            s.place(u, v, y + 1, st("coolant_tank"))
    for u in (-3, 3):
        s.place(u, 48, y, st("control_cabinet", facing=s.face(0, 1)))
    s.place(0, 48, y, st("warning_sign", facing=s.face(0, 1)), corridor_ok=True)
    return s


def hangar():
    """The bay (sector 9, north): double height, the research ship's berth with hazard stripes and clamps, the hangar
    lift down to the body below, the repair station, suit lockers, fuel drums, crane hooks under the roof."""
    s = Sector("hangar", 9)
    bx, by, bz = BERTH
    for x, z in s.interior:
        # Grating over the deck, but the floor lamps stay outside the berth (the ship sits on the rest).
        on_berth = bx - 3 <= x <= bx + 21 and bz - 5 <= z <= bz + 5
        if s.get(x, FLOOR, z) != LIGHT or on_berth:
            s.put(x, FLOOR, z, GRATING)
    # Flood lamps round the berth, in the floor just outside its hazard frame.
    for x in range(bx - 3, bx + 22, 3):
        for z in (bz - 6, bz + 6):
            if (x, z) in s.interior:
                s.put(x, FLOOR, z, LIGHT)
    for x in range(bx - 3, bx + 22):
        for z in (bz - 5, bz + 5):
            if (x, z) in s.interior:
                s.put(x, FLOOR, z, st("hazard_concrete"))
    for z in range(bz - 5, bz + 6):
        for x in (bx - 3, bx + 21):
            if (x, z) in s.interior:
                s.put(x, FLOOR, z, st("hazard_concrete"))
    # Clamps either side of the hull (clear of its door at bx + 11 on the inner side), crane hooks under the roof.
    for x in range(bx + 2, bx + 20, 5):
        for z in (bz - 4, bz + 4):
            s.put(x, by, z, st("minecraft:iron_block"))
    for x in range(bx, bx + 20, 4):
        s.put(x, ROOF - 1, bz, st("crane_hook", facing="north"))
    # The service row against the inner wall (the hangar and crane consoles are set there by the game, at x 240 and
    # 242: ResearchShip.CONSOLE, SpaceCrane.CONSOLE).
    y = FLOOR + 1
    row = bz + 6
    for x, state in ((bx + 3, st("hangar_lift", facing="north")), (bx + 19, st("repair_station", facing="north")),
                     (bx, st("locker", facing="north")), (bx + 1, st("locker", facing="north")),
                     (bx + 21, st("toxic_barrel")), (bx + 22, st("toxic_barrel"))):
        if (x, row) in s.interior:
            s.put(x, y, row, state)
    # The bay door: hazard-framed panels in the outer wall.
    for x, z in s.cells():
        r = math.hypot(x - CX, z - CZ)
        if r >= R_OUT - 0.5 and abs(x - (bx + 9)) <= 9:
            for y in range(FLOOR + 1, ROOF):
                s.put(x, y, z, st("hazard_concrete") if abs(x - (bx + 9)) == 9 or y == ROOF - 1
                      else st("rusted_panel") if y % 4 == 0 else PLATING)
    return s


def laboratory():
    s = Sector("laboratory", 10)
    y = deck_y(False)
    for u in range(-10, 11, 2):
        if abs(u) <= 2:
            continue
        s.place(u, 58, y, st("fume_hood", facing=s.face(0, -1)) if u < 0 else st("server_rack", facing=s.face(0, -1)))
        s.place(u, 57, y, st("lab_bench", facing=s.face(0, -1)))
        s.place(u, 48, y, st("specimen_tank") if u < 0 else st("lab_bench", facing=s.face(0, 1)))
    s.place(-11, 56, y, st("cryo_pod", facing=s.face(1, 0)))
    for u in (-10, -8, -6):
        s.place(u, 50, y, st("minecraft:brewing_stand", has_bottle_0="false", has_bottle_1="false",
                             has_bottle_2="false"))
    s.place(-4, 50, y, st("minecraft:water_cauldron", level=3))
    s.place(0, 58, y, st("diagnostic_console", facing=s.face(0, -1)))
    s.place(1, 58, y, st("data_terminal", facing=s.face(0, -1), log=4))
    y = deck_y(True)
    for u in range(-9, 0, 3):
        s.place(u, 58, y, st("navigation_console", facing=s.face(0, -1)))
        s.place(u, 57, y, st("office_chair", facing=s.face(0, 1)))
    s.place(-2, 48, y + 2, st("antenna_dish"))
    for u in range(2, 11):
        s.place(u, 58, y, st("minecraft:bookshelf"))
        s.place(u, 58, y + 1, st("minecraft:bookshelf"))
    s.place(6, 56, y, st("minecraft:enchanting_table"))
    s.place(6, 49, y, st("office_desk", facing=s.face(0, 1)))
    s.place(6, 50, y, st("office_chair", facing=s.face(0, -1)))
    s.place(9, 48, y, st("filing_cabinet", facing=s.face(0, 1)))
    return s


# ---------------------------------------------------------------- the modules
def dome():
    """Sector 2: a double-height hall under a glass vault, and on the roof a glass hemisphere over the telescope."""
    s = Sector("module_dome", 2)
    # The roof becomes glass between ribs.
    for x, z in s.interior:
        s.put(x, ROOF, z, TRUSS if (x + z) % 5 == 0 else GLASS)
    cx, cz = s.at(0, 53)
    rr = 7
    for x in range(cx - rr - 1, cx + rr + 2):
        for z in range(cz - rr - 1, cz + rr + 2):
            for y in range(ROOF, ROOF + rr + 1):
                d = math.sqrt((x - cx) ** 2 + (z - cz) ** 2 + (y - ROOF) ** 2)
                if rr - 0.5 <= d < rr + 0.5:
                    s.put(x, y, z, TRUSS if (x - cx) == 0 or (z - cz) == 0 else GLASS)
                elif d < rr - 0.5 and (x, z) in s.interior:
                    s.put(x, y, z, AIR)
    # The telescope on a raised pier in the middle, the lab round it.
    for du in (-1, 0, 1):
        for dv in (-1, 0, 1):
            x, z = s.at(du, 53 + dv)
            for y in range(FLOOR + 1, FLOOR + 4):
                s.put(x, y, z, PLATING if y < FLOOR + 3 else GRATING)
    x, z = s.at(0, 53)
    s.put(x, FLOOR + 4, z, st("observatory_telescope", facing=s.face(0, 1)))
    lx, lz = s.at(-2, 53)
    for y in range(FLOOR + 1, FLOOR + 4):
        s.put(lx, y, lz, ladder(s.face(-1, 0)))
    y = deck_y(False)
    for u in range(-10, 11, 3):
        if abs(u) <= 3:
            continue
        s.place(u, 58, y, st("lab_bench", facing=s.face(0, -1)))
        s.place(u, 48, y, st("astronaut_seat", facing=s.face(0, 1)))
    s.place(-9, 57, y, st("data_terminal", facing=s.face(0, -1), log=0))
    s.place(9, 57, y, st("specimen_tank"))
    return s


def wing():
    """Sector 5: the power room (RTGs, radiators, batteries) and, outside, a solar wing reaching out of the ring."""
    s = Sector("module_wing", 5)
    y = deck_y(False)
    for u in range(-9, 10, 3):
        if abs(u) <= 2:
            continue
        s.place(u, 58, y, st("rtg"))
        s.place(u, 57, y, st("station_radiator"))
        s.place(u, 48, y, st("control_cabinet", facing=s.face(0, 1)))
    y = deck_y(True)
    for u in range(-9, 10, 3):
        s.place(u, 58, y, st("cable", north="true", south="true", east="true", west="true", up="false",
                             down="false"))
        s.place(u, 48, y, st("diagnostic_console", facing=s.face(0, 1)) if u == 0 else st("shipping_crate"))
    # The wing: a spar from the outer wall to 100, panel blankets either side between ribs, the RTG pod at the tip.
    wy = UPPER
    c, sn = math.cos(s.theta), math.sin(s.theta)
    for x in range(CX - 110, CX + 111):
        for z in range(CZ - 110, CZ + 111):
            u = -(x - CX) * sn + (z - CZ) * c
            v = (x - CX) * c + (z - CZ) * sn
            if not (R_OUT + 0.5 <= v <= 100.5) or abs(u) > 12.5:
                continue
            if abs(u) <= 0.5:
                s.put(x, wy, z, st("cable", north="true", south="true", east="true", west="true", up="false",
                                   down="false"))
            elif abs(u) <= 1.5:
                s.put(x, wy, z, TRUSS)
            elif 64 <= v <= 94:
                s.put(x, wy, z, TRUSS if abs((v - 64) % 10) < 0.7 else st("solar_panel"))
    for v in range(95, 101):
        for u in range(-4, 5):
            x, z = s.at(u, v)
            s.put(x, wy - 1, z, PLATING)
    for u in (-2, 0, 2):
        x, z = s.at(u, 98)
        s.put(x, wy, z, st("rtg"))
        s.put(x, wy + 1, z, st("rtg"))
    x, z = s.at(-4, 100)
    s.put(x, wy, z, st("ship_light_red"))
    x, z = s.at(4, 100)
    s.put(x, wy, z, st("ship_light_green"))
    return s


def shielding():
    """Sector 8: the storm shelter. Radiation shielding in its walls and roof, bunks and stores inside, and the
    deflector mast on the roof."""
    s = Sector("module_shielding", 8)
    for (x, y, z), state in list(s.blocks.items()):
        if state in (HULL, WINDOW) or (y == ROOF and state != AIR):
            s.put(x, y, z, st("radiation_shielding"))
    y = deck_y(False)
    for u in range(-10, 11, 3):
        if abs(u) <= 1:
            continue
        s.bed(u, 58, y, "bunk_bed", -1)
        s.place(u, 48, y, st("locker", facing=s.face(0, 1)))
    s.place(0, 58, y, st("medical_cabinet", facing=s.face(0, -1)))
    y = deck_y(True)
    for u in range(-10, 11, 2):
        s.place(u, 58, y, st("minecraft:barrel", facing="up", open="false"))
        s.place(u, 48, y, st("shipping_crate"))
    s.place(0, 49, y, st("warning_sign", facing=s.face(0, 1)))
    # The deflector mast.
    x, z = s.at(0, 53)
    for y in range(ROOF + 1, ROOF + 14):
        s.put(x, y, z, TRUSS if y % 4 else st("radiation_shielding"))
    for a in range(0, 360, 10):
        s.put(round(x + 4 * math.cos(math.radians(a))), ROOF + 14, round(z + 4 * math.sin(math.radians(a))),
              st("radiation_shielding"))
    s.put(x, ROOF + 14, z, st("minecraft:beacon"))
    return s


def tanks():
    """Sector 11: the cargo hold (racks of chests and barrels on both decks) and two propellant tanks on the roof."""
    s = Sector("module_tanks", 11)
    for upper in (False, True):
        y = deck_y(upper)
        for u in range(-11, 12):
            for (v, f) in ((48, 1), (58, -1)):
                if s.place(u, v, y, st("minecraft:chest", facing=s.face(0, f), type="single", waterlogged="false")):
                    s.place(u, v, y + 1, st("minecraft:barrel", facing="up", open="false") if u % 3
                            else st("minecraft:chest", facing=s.face(0, f), type="single", waterlogged="false"))
        for u in (-6, 6):
            s.place(u, 56, y, st("shipping_crate"))
    # The tanks lie along the ring on saddles.
    for v in (50, 56):
        for u in range(-10, 11):
            ax, az = s.at(u, v)
            for dy in range(-2, 3):
                for dw in range(-2, 3):
                    if dy * dy + dw * dw > 6:
                        continue
                    shell = dy * dy + dw * dw >= 3 or abs(u) == 10
                    if not shell:
                        continue
                    x, z = s.at(u, v + dw)
                    s.put(x, ROOF + 4 + dy, z, st("station_foil") if u % 6 == 0 else st("minecraft:white_concrete"))
            if u % 5 == 0:
                s.put(ax, ROOF + 1, az, TRUSS)
    return s


SECTIONS = [keel, engines, hull, reactor, life_support, hydroponics, laboratory, quarters, hangar, bridge]
MODULES = [shielding, tanks, dome, wing]


def main():
    for make in SECTIONS + MODULES:
        make().write()


if __name__ == "__main__":
    main()
