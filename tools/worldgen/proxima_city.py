"""Redwell (Vöröskút), the city of Proxima b: built by the descendants of the Seed Sower's crew, two centuries on, in
stone and timber like a great village. Placed at the landing found in the world's plains (space/ProximaLanding.java),
its people spawned by space/ProximaCity.java.

A walled circle 256 blocks across:
* the Sky Circle in the middle, the round square the founders asked to keep clear for the tenders, four wells round it;
* the temple to the north, on the main street: a nave with aisles and pillars, transepts, an apse, stained glass, pews,
  the altar, a side chapel with the founders' relics, and a bell tower 44 blocks high (log 47 at the top, where the
  captain hung the Sower's landing light);
* the market to the east round the red-stoned great well the city is named after, stalls, the covered market hall;
* the town hall, the smithy, the inn, the granary and the windmill, the orchard with its hives, the fields, the
  stables and paddocks;
* a ring street and four lanes crossing the quarters, wells where they meet, lamp posts;
* nearly two hundred houses in five styles and three sizes (cottages, two-storey town houses with timber-framed upper
  floors, big houses), each furnished, with beds and a trade's workstation; gardens, flower boxes, chimneys.

    python3 tools/worldgen/proxima_sites.py
"""
import math

from make_structures import AIR, S, Build
from overhaul import disc, gable_roof
from far_sites import landing_pad
from space_sites import sign

R_WALL = 128          # the city wall
R_GROUND = 136        # the levelled ground round it
R_RING = 74           # the ring street
R_INNER = 46          # the inner lane
R_OUTER = 102         # the outer lane
CLEAR = 20            # air over the ground (cuts the city out of low hills)
SQUARE = 25           # the Sky Circle's radius

GRASS = S("grass_block", snowy="false")


# ---------------------------------------------------------------- block helpers
def leaves(kind="oak"):
    return S(kind + "_leaves", persistent="true", distance="7", waterlogged="false")


def stairs(name, facing, half="bottom"):
    return S(name, facing=facing, half=half, shape="straight", waterlogged="false")


def slab(name, kind="bottom"):
    return S(name, type=kind, waterlogged="false")


def log(name, axis="y"):
    return S(name, axis=axis)


def lantern(hanging=False):
    return S("lantern", hanging="true" if hanging else "false", waterlogged="false")


def fence(name="oak_fence"):
    return S(name, east="false", west="false", north="false", south="false", waterlogged="false")


def pane(name="glass_pane"):
    return S(name, east="false", west="false", north="false", south="false", waterlogged="false")


def chain():
    return S("iron_chain", axis="y", waterlogged="false")


def hang(b, x, y, z, top=40):
    """A lantern hanging at y on a chain up to the first solid block above (none placed if there is none)."""
    for yy in range(y + 1, y + top):
        above = b.get(x, yy, z)
        if above is not None and above != AIR:
            for c in range(y + 1, yy):
                b.set(x, c, z, chain())
            b.set(x, y, z, lantern(True))
            return


def trapdoor(name, facing, open_=True, half="bottom"):
    return S(name, facing=facing, half=half, open="true" if open_ else "false", powered="false", waterlogged="false")


def door(b, x, z, name, facing, hinge="left"):
    b.set(x, 1, z, S(name, facing=facing, half="lower", hinge=hinge, open="false", powered="false"))
    b.set(x, 2, z, S(name, facing=facing, half="upper", hinge=hinge, open="false", powered="false"))


def candle(n=3, colour=""):
    return S((colour + "_" if colour else "") + "candle", candles=str(n), lit="true", waterlogged="false")


OPPOSITE = {"north": "south", "south": "north", "east": "west", "west": "east"}
STEP = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
FLOWERS = ["poppy", "dandelion", "cornflower", "oxeye_daisy", "allium", "azure_bluet", "red_tulip",
           "orange_tulip", "white_tulip", "pink_tulip", "lily_of_the_valley"]
POTS = ["potted_red_tulip", "potted_poppy", "potted_dandelion", "potted_fern", "potted_cornflower",
        "potted_azure_bluet", "potted_oak_sapling", "potted_allium"]


# ---------------------------------------------------------------- the plan
class Plan:
    """What is where: street cells (for doors and paths) and the rectangles that houses must keep out of."""

    def __init__(self):
        self.streets = set()
        self.taken = []          # (x0, z0, x1, z1), inclusive

    def take(self, x0, z0, x1, z1):
        self.taken.append((min(x0, x1), min(z0, z1), max(x0, x1), max(z0, z1)))

    def free(self, x0, z0, x1, z1, wall_margin=6, street_inset=0):
        """Nothing taken in the rectangle, and no street in it (or in it shrunk by street_inset)."""
        for (a0, b0, a1, b1) in self.taken:
            if x0 <= a1 and x1 >= a0 and z0 <= b1 and z1 >= b0:
                return False
        if any(math.hypot(x, z) > R_WALL - wall_margin for x in (x0, x1) for z in (z0, z1)):
            return False
        for x in range(x0 + street_inset, x1 - street_inset + 1):
            for z in range(z0 + street_inset, z1 - street_inset + 1):
                if (x, z) in self.streets:
                    return False
        return True


def street(b, plan, x, z, st):
    if math.hypot(x, z) <= R_WALL + 3:
        b.set(x, 0, z, st)
        plan.streets.add((x, z))


def cobble(b):
    r = b.rnd.random()
    return S("mossy_cobblestone") if r < 0.12 else S("andesite") if r < 0.22 else S("cobblestone")


def lane_block(b):
    r = b.rnd.random()
    return S("cobblestone") if r < 0.15 else S("packed_mud") if r < 0.3 else S("dirt_path")


# ---------------------------------------------------------------- the ground
def ground(b):
    """Grass over dirt over stone, levelled within R_GROUND."""
    for x in range(-R_GROUND, R_GROUND + 1):
        for z in range(-R_GROUND, R_GROUND + 1):
            if math.hypot(x, z) <= R_GROUND:
                b.set(x, 0, z, GRASS)
                for y in range(1, 4):
                    b.set(x, -y, z, S("dirt"))
                for y in range(4, 8):
                    b.set(x, -y, z, S("stone"))


def clear_sky(b):
    for x in range(-R_GROUND, R_GROUND + 1):
        for z in range(-R_GROUND, R_GROUND + 1):
            if math.hypot(x, z) <= R_GROUND:
                for y in range(1, CLEAR + 1):
                    if (x, y, z) not in b.blocks:
                        b.set(x, y, z, AIR)


# ---------------------------------------------------------------- streets
def streets(b, plan):
    # The four main streets, five wide: cobbles with stone brick kerbs.
    for t in range(-R_WALL - 2, R_WALL + 3):
        for w in range(-2, 3):
            st = S("stone_bricks") if abs(w) == 2 else cobble(b)
            street(b, plan, t, w, st)
            street(b, plan, w, t, st)
    # The ring street, three wide.
    for a in range(0, 3600):
        ang = math.radians(a / 10)
        for r in (R_RING - 1, R_RING, R_RING + 1):
            x, z = round(math.cos(ang) * r), round(math.sin(ang) * r)
            if (x, z) not in plan.streets:
                street(b, plan, x, z, lane_block(b))
    # Beyond the gates the roads run on into the country.
    for t in range(R_WALL, R_GROUND + 1):
        for w in range(-2, 3):
            for (x, z) in ((t, w), (-t, w), (w, t), (w, -t)):
                b.set(x, 0, z, S("dirt_path") if abs(w) < 2 else S("coarse_dirt"))
    # Lamp posts along the main streets and the ring.
    for t in range(SQUARE + 6, R_WALL - 6, 11):
        for (x, z) in ((t, 3), (-t, -3), (3, -t), (-3, t)):
            lamp_post(b, plan, x, z)
    for a in range(5, 360, 15):
        ang = math.radians(a)
        x, z = round(math.cos(ang) * (R_RING + 2)), round(math.sin(ang) * (R_RING + 2))
        lamp_post(b, plan, x, z)


LANES = (30, 56, 82, 108)


def side_streets(b, plan):
    """Lanes three wide parallel to the main streets, round the big buildings (which are placed first)."""
    def blocked(x, z):
        return any(a0 - 1 <= x <= a1 + 1 and b0 - 1 <= z <= b1 + 1 for (a0, b0, a1, b1) in plan.taken
                   if (a1 - a0) > 3)
    for c in LANES:
        for sgn in (1, -1):
            for t in range(-R_WALL, R_WALL + 1):
                for w in (-1, 0, 1):
                    for (x, z) in ((sgn * c + w, t), (t, sgn * c + w)):
                        if math.hypot(x, z) > R_WALL - 4 or (x, z) in plan.streets or blocked(x, z):
                            continue
                        street(b, plan, x, z, lane_block(b))


def lamp_post(b, plan, x, z):
    if not plan.free(x, z, x, z, wall_margin=3) and (x, z) not in plan.streets:
        return
    if b.get(x, 1, z) not in (None, AIR):
        return
    for y in range(1, 4):
        b.set(x, y, z, fence("dark_oak_fence"))
    b.set(x, 4, z, S("dark_oak_planks"))
    b.set(x, 5, z, lantern())
    plan.take(x, z, x, z)


# ---------------------------------------------------------------- the wall and its gates
def city_wall(b, plan):
    for x in range(-R_WALL - 4, R_WALL + 5):
        for z in range(-R_WALL - 4, R_WALL + 5):
            d = math.hypot(x, z)
            if not R_WALL - 2 <= d <= R_WALL + 2:
                continue
            gate = (abs(x) <= 2 and abs(z) > R_WALL - 12) or (abs(z) <= 2 and abs(x) > R_WALL - 12)
            for y in range(1, 9):
                if gate and y <= 6:
                    continue
                r = b.rnd.random()
                st = S("mossy_cobblestone") if r < 0.1 else S("cobblestone") if r < 0.35 or y <= 2 \
                    else S("stone_bricks")
                b.set(x, y, z, st)
            # The wall walk on top and the battlements on the outer edge.
            b.set(x, 8, z, S("spruce_planks") if d < R_WALL + 1 else S("stone_bricks"))
            if d >= R_WALL + 1 and (round(math.atan2(z, x) * R_WALL)) % 2 == 0:
                b.set(x, 9, z, S("stone_bricks"))
    # Stairs up to the wall walk inside each quarter.
    for k in range(4):
        a = math.radians(45 + 90 * k + 8)
        for step in range(8):
            r = R_WALL - 3 - step
            x, z = round(math.cos(a) * r), round(math.sin(a) * r)
            for y in range(1, 8 - step):
                b.set(x, y, z, S("cobblestone"))
            plan.take(x - 1, z - 1, x + 1, z + 1)
    # Gatehouses at the four gates, towers on the diagonals.
    for k in range(4):
        gatehouse(b, plan, k)
        a = math.radians(45 + 90 * k)
        tower(b, plan, round(math.cos(a) * R_WALL), round(math.sin(a) * R_WALL), 14)


def tower(b, plan, cx, cz, h, r=4):
    for y in range(-2, h + 1):
        disc(b, cx, cz, y, r, S("stone_bricks") if y % 5 else S("cobblestone"), hollow=y > 0)
    for y in range(1, h):
        disc(b, cx, cz, y, r - 1.2, AIR)
    for y in range(1, h, 4):
        for (dx, dz) in ((r, 0), (-r, 0), (0, r), (0, -r)):
            b.set(cx + dx, y + 2, cz + dz, S("iron_bars", east="false", west="false", north="false", south="false",
                                            waterlogged="false"))
    disc(b, cx, cz, h, r, S("spruce_planks"))
    # A pointed roof.
    for k in range(r + 3):
        disc(b, cx, cz, h + 1 + k, r + 0.5 - k, S("dark_oak_planks") if k < r + 2 else S("dark_oak_slab", type="bottom",
                                                                                          waterlogged="false"),
             hollow=True)
    b.set(cx, h + 1, cz, lantern())
    plan.take(cx - r - 1, cz - r - 1, cx + r + 1, cz + r + 1)


def gatehouse(b, plan, k):
    """Two towers either side of the gate, a room over it with arrow slits, the gate itself an arch of logs."""
    ux, uz = [(0, -1), (1, 0), (0, 1), (-1, 0)][k]        # outwards
    px, pz = -uz, ux                                         # along the wall
    cx, cz = ux * R_WALL, uz * R_WALL
    for side in (-1, 1):
        tower(b, plan, cx + px * 7 * side, cz + pz * 7 * side, 16, 4)
    # The room over the gate.
    for a in range(-4, 5):
        for t in range(-3, 4):
            x, z = cx + px * a + ux * t, cz + pz * a + uz * t
            for y in range(7, 13):
                edge = abs(a) == 4 or abs(t) == 3
                if y in (7, 12):
                    b.set(x, y, z, S("spruce_planks"))
                elif edge:
                    slit = y == 9 and a % 2 == 0 and abs(t) == 3
                    b.set(x, y, z, AIR if slit else S("stone_bricks"))
                else:
                    b.set(x, y, z, AIR)
            if (a + t) % 2 == 0 and (abs(a) == 4 or abs(t) == 3):
                b.set(x, 13, z, S("stone_bricks"))
    # The arch: logs over the opening, a raised portcullis of spruce fences.
    for a in range(-3, 4):
        for t in (-3, 3):
            x, z = cx + px * a + ux * t, cz + pz * a + uz * t
            b.set(x, 6, z, log("stripped_spruce_log", "x" if px else "z"))
        x, z = cx + px * a, cz + pz * a
        b.set(x, 6, z, fence("spruce_fence"))
    for t in (-3, 3):
        x, z = cx + ux * t, cz + uz * t
        b.set(x + px * 2, 5, z + pz * 2, lantern(True))
        b.set(x - px * 2, 5, z - pz * 2, lantern(True))
    plan.take(cx - 12, cz - 12, cx + 12, cz + 12)


# ---------------------------------------------------------------- the Sky Circle and the wells
def sky_circle(b, plan):
    for x in range(-SQUARE, SQUARE + 1):
        for z in range(-SQUARE, SQUARE + 1):
            d = math.hypot(x, z)
            if d <= SQUARE:
                ring = SQUARE - 1.5 <= d
                b.set(x, 0, z, S("stone_bricks") if ring else S("chiseled_stone_bricks") if abs(d - 12) < 0.5
                      else S("smooth_stone") if d < 11 else cobble(b))
                plan.streets.add((x, z))
    landing_pad(b, 0, 9)
    # Four wells round the circle, on the diagonals.
    for (sx, sz) in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
        well(b, plan, sx * 14, sz * 14)
    # Benches facing the circle.
    for t in range(-6, 7, 3):
        for (x, z, f) in ((t, SQUARE - 3, "north"), (t, -SQUARE + 3, "south"), (SQUARE - 3, t, "west"),
                          (-SQUARE + 3, t, "east")):
            if abs(t) > 3:
                b.set(x, 1, z, stairs("spruce_stairs", OPPOSITE[f]))
    sign(b, 5, 1, SQUARE - 1, ["REDWELL", "the Sky Circle", "kept clear for", "the tenders"], facing="south")
    plan.take(-SQUARE, -SQUARE, SQUARE, SQUARE)


def well(b, plan, cx, cz, big=False):
    """A village well: a stone ring round water, four posts, a little roof, a bucket on a chain."""
    r = 2 if not big else 3
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            b.set(x, 0, z, cobble(b))
    for x in range(cx - r, cx + r + 1):
        for z in range(cz - r, cz + r + 1):
            edge = max(abs(x - cx), abs(z - cz)) == r
            if edge:
                b.set(x, 1, z, S("cut_red_sandstone") if big else S("cobblestone"))
                if big:
                    b.set(x, 2, z, slab("red_sandstone_slab"))
                for y in range(-4, 1):
                    b.set(x, y, z, S("cobblestone"))
            else:
                for y in range(-4, 1):
                    b.set(x, y, z, S("water", level="0"))
                b.set(x, -5, z, S("gravel"))
    posts = [(cx - r, cz - r), (cx + r, cz - r), (cx - r, cz + r), (cx + r, cz + r)]
    top = 4 if not big else 6
    for (x, z) in posts:
        for y in range(2 if big else 2, top):
            b.set(x, y, z, fence("dark_oak_fence") if not big else log("stripped_dark_oak_log"))
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            edge = max(abs(x - cx), abs(z - cz)) == r + 1
            b.set(x, top, z, stairs("mangrove_stairs" if big else "spruce_stairs",
                                    "south" if z == cz - r - 1 else "north" if z == cz + r + 1
                                    else "east" if x == cx - r - 1 else "west") if edge
                  else S("mangrove_planks" if big else "spruce_planks"))
    if big:
        for x in range(cx - r + 1, cx + r):
            for z in range(cz - r + 1, cz + r):
                b.set(x, top + 1, z, S("mangrove_planks"))
        b.set(cx, top + 2, cz, S("mangrove_planks"))
        b.set(cx, top + 3, cz, lantern())
    b.set(cx, top - 1, cz, chain())
    b.set(cx, top - 2, cz, lantern(True))
    plan.take(cx - r - 1, cz - r - 1, cx + r + 1, cz + r + 1)


# ---------------------------------------------------------------- the temple
TEMPLE_Z0, TEMPLE_Z1 = -98, -42       # the nave, north to south
NAVE_W = 9                             # half width of the walls (x -9..9)
NAVE_H = 15
TOWER_Z = (-41, -33)                   # the bell tower in front, on the main street
TOWER_H = 44


def temple(b, plan):
    """The great temple: a nave with two aisles of pillars, transepts, a round apse, stained glass, the bell tower in
    front of it with the founders' terminal (log 47) at the top, and the founders' chapel in the east transept."""
    z0, z1, w = TEMPLE_Z0, TEMPLE_Z1, NAVE_W
    tz0, tz1 = -80, -68                    # the transept
    tw = 21
    glass = ["red_stained_glass", "orange_stained_glass", "yellow_stained_glass", "purple_stained_glass",
             "magenta_stained_glass"]
    # The precinct: paving, a low wall, cypress-like trees.
    for x in range(-26, 27):
        for z in range(-110, -30):
            b.set(x, 0, z, S("stone_bricks") if (x + z) % 5 else S("polished_andesite"))
            plan.streets.add((x, z))
    for x in range(-26, 27):
        for z in (-110,):
            b.set(x, 1, z, S("stone_brick_wall", east="low", west="low", north="none", south="none", up="true",
                              waterlogged="false"))
    for z in range(-110, -30):
        for x in (-26, 26):
            if z < -34:
                b.set(x, 1, z, S("stone_brick_wall", north="low", south="low", east="none", west="none", up="true",
                                  waterlogged="false"))
    for z in range(-100, -36, 8):
        for x in (-23, 23):
            for y in range(1, 7):
                b.set(x, y, z, leaves("spruce") if y > 1 else log("spruce_log"))
            b.set(x, 7, z, leaves("spruce"))

    def hall(xa, xb, za, zb, h, ridge):
        for x in range(xa, xb + 1):
            for z in range(za, zb + 1):
                edge = x in (xa, xb) or z in (za, zb)
                b.set(x, 0, z, S("polished_andesite") if (x + z) % 2 else S("polished_diorite"))
                for y in range(1, h + 1):
                    if edge:
                        corner = x in (xa, xb) and z in (za, zb)
                        b.set(x, y, z, S("chiseled_stone_bricks") if corner and y % 4 == 0
                              else S("cobblestone") if y == 1 else S("stone_bricks"))
                    elif (x, y, z) not in b.blocks or b.get(x, y, z) != AIR:
                        b.set(x, y, z, AIR)
        gable_roof(b, xa, za, xb, zb, h + 1, "dark_oak_stairs", ridge=ridge, gable=S("stone_bricks"))

    # The nave and the transept.
    hall(-w, w, z0, z1, NAVE_H, "z")
    hall(-tw, tw, tz0, tz1, NAVE_H - 2, "x")
    # Open the crossing.
    for x in range(-w + 1, w):
        for z in (tz0, tz1):
            for y in range(1, NAVE_H - 1):
                b.set(x, y, z, AIR)
    for z in range(tz0 + 1, tz1):
        for x in (-w, w):
            for y in range(1, NAVE_H - 2):
                b.set(x, y, z, AIR)
    # The ceiling: dark oak beams across the nave.
    for z in range(z0 + 2, z1 - 1, 4):
        for x in range(-w + 1, w):
            b.set(x, NAVE_H, z, log("dark_oak_log", "x"))
    for x in range(-tw + 1, tw):
        if abs(x) >= w:
            for z in (tz0 + 3, tz1 - 3):
                b.set(x, NAVE_H - 2, z, log("dark_oak_log", "x"))
    # The apse: a half round at the north end.
    for x in range(-w, w + 1):
        for z in range(z0 - w, z0 + 1):
            d = math.hypot(x, z - z0)
            if d > w + 0.3:
                continue
            b.set(x, 0, z, S("polished_andesite"))
            for y in range(1, NAVE_H - 1):
                b.set(x, y, z, S("stone_bricks") if d >= w - 0.8 else AIR)
            if d >= w - 0.8 and 4 <= (NAVE_H - 4) and x % 3 == 0:
                for y in range(4, NAVE_H - 4):
                    b.set(x, y, z, S(glass[abs(x) % len(glass)]))
    for k in range(w + 1):
        disc_half(b, 0, z0, NAVE_H - 1 + k, w - k, S("dark_oak_planks"))
    for x in range(-w + 1, w):
        b.set(x, 1, z0, AIR)
        for y in range(2, NAVE_H - 2):
            b.set(x, y, z0, AIR)
    # Pillars between the nave and the aisles.
    for z in range(z0 + 3, z1 - 1, 4):
        if tz0 <= z <= tz1:
            continue
        for x in (-5, 5):
            for y in range(1, NAVE_H):
                b.set(x, y, z, S("chiseled_stone_bricks") if y in (1, NAVE_H - 1) else S("stone_bricks"))
        for x in (-5, 5):
            hang(b, x, NAVE_H - 4, z - 1)
    # Tall windows in the side walls between the pillars, a rose window over the door.
    for z in range(z0 + 5, z1 - 1, 4):
        if tz0 - 1 <= z <= tz1 + 1:
            continue
        g = glass[(z // 4) % len(glass)]
        for x in (-w, w):
            for y in range(4, NAVE_H - 3):
                b.set(x, y, z, S(g))
    for x in (-tw, tw):
        for z in range(tz0 + 2, tz1 - 1, 3):
            for y in range(4, NAVE_H - 4):
                b.set(x, y, z, S(glass[(z + x) % len(glass)]))
    # Pews facing north, with the aisle down the middle.
    for z in range(tz1 + 2, z1 - 2, 2):
        for x in list(range(-4, -1)) + list(range(2, 5)):
            b.set(x, 1, z, stairs("spruce_stairs", "south"))
    for z in range(z0 + 10, tz0 - 1, 2):
        for x in list(range(-4, -1)) + list(range(2, 5)):
            b.set(x, 1, z, stairs("spruce_stairs", "south"))
    # The altar under the apse: steps, a table with candles, a lectern.
    for x in range(-6, 7):
        for z in range(z0 - 4, z0 + 4):
            if math.hypot(x, z - z0) <= w - 1:
                b.set(x, 1, z, S("polished_andesite") if z < z0 + 3 else slab("polished_andesite_slab"))
    for x in range(-2, 3):
        b.set(x, 2, z0 - 1, S("chiseled_stone_bricks"))
        b.set(x, 3, z0 - 1, candle(3, ["white", "red", "yellow", "red", "white"][x + 2]))
    b.set(0, 2, z0 + 1, S("lectern", facing="south", has_book="false", powered="false"))
    for (x, f) in ((-4, "east"), (4, "west")):
        b.set(x, 2, z0 - 3, S("candle", candles="4", lit="true", waterlogged="false"))
    for y in range(4, NAVE_H - 2):
        b.set(0, y, z0 - w, S("red_stained_glass") if y % 3 else S("gold_block"))
    # Chandeliers over the crossing.
    for (x, z) in ((0, (tz0 + tz1) // 2), (0, z1 - 6), (0, z0 + 8)):
        hang(b, x, NAVE_H - 4, z)
    # The founders' chapel in the east transept: relics of the Sower and its seed vault.
    for z in range(tz0 + 1, tz1):
        b.set(tw - 1, 1, z, S("bookshelf"))
        b.set(tw - 1, 2, z, S("bookshelf"))
    b.set(tw - 3, 1, (tz0 + tz1) // 2, S("white_concrete"))
    b.set(tw - 3, 2, (tz0 + tz1) // 2, S("specimen_tank", facing="west"))
    b.chest(tw - 3, 1, tz0 + 2, "sower_library", "west")
    b.set(tw - 3, 1, tz1 - 2, S("barrel", facing="up", open="false"))
    for z in (tz0 + 1, tz1 - 1):
        b.set(tw - 6, 1, z, S("candle", candles="2", lit="true", waterlogged="false"))
    # The west transept: the priests' room.
    b.set(-tw + 2, 1, tz0 + 2, S("brewing_stand", has_bottle_0="false", has_bottle_1="false", has_bottle_2="false"))
    b.set(-tw + 2, 1, tz1 - 2, S("red_bed", facing="west", occupied="false", part="head"))
    b.set(-tw + 3, 1, tz1 - 2, S("red_bed", facing="west", occupied="false", part="foot"))
    b.set(-tw + 2, 1, tz0 + 4, S("cauldron"))
    # Side doors into the transepts.
    for x in (-tw, tw):
        door(b, x, (tz0 + tz1) // 2, "dark_oak_door", "east" if x < 0 else "west")
    bell_tower(b)
    plan.take(-26, -110, 26, -31)


def disc_half(b, cx, cz, y, r, st):
    """The northern half disc (z <= cz) of radius r: the apse's roof."""
    for x in range(int(cx - r - 1), int(cx + r + 2)):
        for z in range(int(cz - r - 1), cz + 1):
            if math.hypot(x - cx, z - cz) <= r + 0.3:
                b.set(x, y, z, st)


def bell_tower(b):
    z0, z1 = TOWER_Z
    x0, x1 = -4, 4
    h = TOWER_H
    for y in range(0, h + 1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                corner = x in (x0, x1) and z in (z0, z1)
                if y == 0:
                    b.set(x, y, z, S("polished_andesite"))
                elif corner:
                    b.set(x, y, z, S("chiseled_stone_bricks") if y % 8 == 0 else S("stone_bricks"))
                elif edge:
                    window = (y % 8 in (4, 5, 6)) and (x == 0 or z == (z0 + z1) // 2) and y > 8
                    belfry = y >= h - 7 and y < h - 1 and (abs(x) <= 2 or abs(z - (z0 + z1) // 2) <= 2)
                    b.set(x, y, z, AIR if belfry else S("purple_stained_glass") if window
                          else S("cobblestone") if y <= 2 else S("stone_bricks"))
                else:
                    b.set(x, y, z, AIR)
        # Floors every eight blocks, with a hole for the ladder.
        if y % 8 == 0 and 0 < y <= h:
            for x in range(x0 + 1, x1):
                for z in range(z0 + 1, z1):
                    b.set(x, y, z, S("spruce_planks"))
            b.set(x1 - 1, y, z1 - 1, AIR)
    for y in range(1, h):
        b.set(x1 - 1, y, z1 - 1, S("ladder", facing="west", waterlogged="false"))
    # The main door on the south side (the main street runs up to it), and into the nave on the north.
    for x in (-1, 0, 1):
        for y in (1, 2, 3):
            b.set(x, y, z1, AIR)
            b.set(x, y, z0, AIR)
            b.set(x, y, TEMPLE_Z1, AIR)
    for x in (-1, 0, 1):
        b.set(x, 4, z1, stairs("stone_brick_stairs", "north", "top"))
    for y in range(z0 + 1, z1):
        pass
    # The bell, and the spire.
    b.set(0, h - 2, (z0 + z1) // 2, S("bell", attachment="ceiling", facing="north", powered="false"))
    for y in range(h - 1, h):
        for x in range(x0 + 1, x1):
            for z in range(z0 + 1, z1):
                b.set(x, y, z, S("spruce_planks"))
    b.set(x1 - 1, h - 1, z1 - 1, S("ladder", facing="west", waterlogged="false"))
    for k in range(7):
        r = 4 - k * 0.6
        for x in range(-5, 6):
            for z in range(z0 - 1, z1 + 2):
                if max(abs(x), abs(z - (z0 + z1) // 2)) <= r + 0.5 and \
                        max(abs(x), abs(z - (z0 + z1) // 2)) > r - 0.6:
                    b.set(x, h + 1 + k * 2, z, S("dark_oak_planks"))
                    b.set(x, h + 2 + k * 2, z, S("dark_oak_planks"))
    b.set(0, h + 15, (z0 + z1) // 2, S("lightning_rod", facing="up", powered="false", waterlogged="false"))
    # The founders' terminal where the captain hung the landing light, on the belfry floor.
    b.set(x0 + 1, h - 7, z0 + 1, S("data_terminal", facing="south", log=47))
    b.set(x1 - 2, h - 7, z0 + 1, lantern())
    for x in range(x0 + 1, x1):
        for z in range(z0 + 1, z1):
            if b.get(x, h - 8, z) == AIR:
                b.set(x, h - 8, z, S("spruce_planks"))
    b.set(x1 - 1, h - 8, z1 - 1, S("ladder", facing="west", waterlogged="false"))
    sign(b, 3, 1, z1 + 2, ["THE TEMPLE", "of the Sky Seed", "ring the bell", "at the top"], facing="south")


# ---------------------------------------------------------------- the market and its great well
MARKET = (34, -26, 86, 26)


def market(b, plan):
    x0, z0, x1, z1 = MARKET
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if math.hypot(x, z) <= R_WALL - 6:
                b.set(x, 0, z, S("stone_bricks") if (x * 3 + z) % 11 == 0 else cobble(b))
                plan.streets.add((x, z))
    cx, cz = (x0 + x1) // 2, 0
    well(b, plan, cx, cz, big=True)
    # Stalls round the well: posts, a striped awning, goods on the counter.
    colours = ["red", "yellow", "lime", "light_blue", "orange", "magenta", "white", "cyan"]
    goods = [S("hay_block", axis="y"), S("pumpkin"), S("melon"), S("barrel", facing="up", open="false"),
             S("composter", level="0"), S("bee_nest", facing="south", honey_level="0"), S("carved_pumpkin",
                                                                                         facing="south"),
             S("cake", bites="0"), S("flower_pot"), S("potted_red_tulip")]
    i = 0
    for sx in (cx - 20, cx - 12, cx + 8, cx + 16):
        for sz in (z0 + 14, z1 - 18):
            if abs(sz) < 6:
                continue
            for (px, pz) in ((sx, sz), (sx + 4, sz), (sx, sz + 3), (sx + 4, sz + 3)):
                for y in (1, 2, 3):
                    b.set(px, y, pz, fence("spruce_fence"))
            for x in range(sx, sx + 5):
                for z in range(sz, sz + 4):
                    c = colours[i % len(colours)] if x % 2 == 0 else "white"
                    b.set(x, 4, z, S(c + "_wool"))
            for x in range(sx + 1, sx + 4):
                b.set(x, 1, sz, slab("spruce_slab", "top"))
            b.set(sx + 1, 2, sz, goods[i % len(goods)])
            b.set(sx + 3, 2, sz, goods[(i + 4) % len(goods)])
            b.set(sx + 2, 1, sz + 2, S("barrel", facing="up", open="false"))
            i += 1
    # The covered market hall along the north side.
    hx0, hx1, hz0, hz1 = x0 + 4, x1 - 8, z0 + 1, z0 + 9
    for x in range(hx0, hx1 + 1):
        for z in range(hz0, hz1 + 1):
            post = (x - hx0) % 4 == 0 and z in (hz0, hz1)
            if post:
                for y in range(1, 6):
                    b.set(x, y, z, log("spruce_log"))
            b.set(x, 6, z, S("spruce_planks") if (x - hx0) % 4 else log("spruce_log", "z"))
    gable_roof(b, hx0, hz0, hx1, hz1, 7, "spruce_stairs", ridge="x", gable=S("oak_planks"))
    for x in range(hx0 + 2, hx1 - 1, 4):
        b.set(x, 5, (hz0 + hz1) // 2, lantern(True))
        b.set(x, 1, hz0 + 2, S("barrel", facing="up", open="false"))
        b.set(x + 1, 1, hz0 + 2, S("hay_block", axis="y"))
        b.set(x, 1, hz1 - 2, S("smoker", facing="south", lit="true"))
        b.set(x + 1, 1, hz1 - 2, slab("spruce_slab", "top"))
    sign(b, cx, 1, z1 - 3, ["THE RED WELL", "market every", "day the bell", "rings"], facing="south")
    plan.take(x0, z0, x1, z1)


# ---------------------------------------------------------------- the quarters' big buildings
def town_hall(b, plan):
    """West of the circle: a broad two-storey hall with a stone ground floor, a timber upper floor, the council table
    and the city bell on a turret."""
    x0, z0, x1, z1 = -58, -24, -32, -8
    building(b, x0, z0, x1, z1, floors=2, ground_wall="stone_bricks", upper_wall="calcite",
             beam="dark_oak_log", roof="dark_oak_stairs", floor="dark_oak_planks", door_side="south")
    for x in range(x0 + 4, x1 - 3):
        b.set(x, 1, (z0 + z1) // 2, slab("dark_oak_slab", "top"))
        b.set(x, 1, (z0 + z1) // 2 - 1, stairs("dark_oak_stairs", "south"))
        b.set(x, 1, (z0 + z1) // 2 + 1, stairs("dark_oak_stairs", "north"))
    for x in (x0 + 2, x1 - 2):
        b.set(x, 1, z0 + 2, S("lectern", facing="south", has_book="false", powered="false"))
    b.set(x0 + 2, 1, z1 - 2, S("cartography_table"))
    for x in range(x0 + 1, x1):
        b.set(x, 6, z0 + 1, S("bookshelf"))
    furnish_upper(b, x0, z0, x1, z1, 5, 0)
    # The turret with the city bell.
    tx, tz = x1 - 3, z1 - 3
    for y in range(11, 16):
        for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
            b.set(tx + dx, y, tz + dz, log("dark_oak_log"))
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            b.set(tx + dx, 16, tz + dz, S("dark_oak_planks"))
    b.set(tx, 15, tz, S("bell", attachment="ceiling", facing="south", powered="false"))
    sign(b, (x0 + x1) // 2, 1, z1 + 2, ["TOWN HALL", "the council", "of Redwell"], facing="south")
    plan.take(x0 - 2, z0 - 2, x1 + 2, z1 + 3)


def smithy(b, plan):
    x0, z0, x1, z1 = -104, -40, -86, -28
    building(b, x0, z0, x1, z1, floors=1, ground_wall="cobblestone", upper_wall="cobblestone", beam="spruce_log",
             roof="cobblestone_stairs", floor="stone", door_side="east")
    # Its east side is open to the lane: a forge under the roof.
    for z in range(z0 + 2, z1 - 1):
        for y in (1, 2, 3):
            b.set(x1, y, z, AIR)
    b.set(x0 + 2, 1, z0 + 2, S("blast_furnace", facing="east", lit="true"))
    b.set(x0 + 2, 1, z0 + 4, S("lava_cauldron"))
    b.set(x0 + 4, 1, z0 + 2, S("anvil", facing="east"))
    b.set(x0 + 6, 1, z0 + 2, S("smithing_table"))
    b.set(x0 + 2, 1, z1 - 2, S("grindstone", face="floor", facing="east"))
    b.set(x0 + 4, 1, z1 - 2, S("furnace", facing="east", lit="true"))
    b.chest(x0 + 6, 1, z1 - 1, "redwell_smithy", "north")
    for x in range(x0 + 1, x0 + 4):
        b.set(x, 1, (z0 + z1) // 2, S("iron_block") if x == x0 + 1 else S("coal_block"))
    chimney(b, x0 + 1, z0 + 1, 1, 12)
    sign(b, x1 + 2, 1, z1, ["SMITHY", "iron worked", "here"], facing="east")
    plan.take(x0 - 1, z0 - 1, x1 + 2, z1 + 1)


def inn(b, plan):
    """The Lantern inn by the market: a bar of barrels, tables, a hearth, rooms upstairs."""
    x0, z0, x1, z1 = 8, 34, 24, 58
    building(b, x0, z0, x1, z1, floors=2, ground_wall="cobblestone", upper_wall="oak_planks", beam="spruce_log",
             roof="spruce_stairs", floor="spruce_planks", door_side="west")
    # The bar along the east side, the casks behind it.
    for z in range(z0 + 3, z0 + 11):
        b.set(x1 - 3, 1, z, S("barrel", facing="west", open="false"))
        b.set(x1 - 1, 1, z, S("barrel", facing="up", open="false"))
        b.set(x1 - 1, 2, z, S("barrel", facing="up", open="false"))
    for (tx, tz) in ((x0 + 4, z0 + 15), (x0 + 4, z0 + 20), (x0 + 10, z0 + 15), (x0 + 10, z0 + 20)):
        table(b, tx, tz)
    b.set((x0 + x1) // 2, 1, z1 - 1, S("campfire", facing="north", lit="true", signal_fire="false",
                                       waterlogged="false"))
    chimney(b, (x0 + x1) // 2, z1 + 1, 1, 17)
    for z in range(z0 + 4, z1 - 3, 6):
        hang(b, (x0 + x1) // 2, 4, z)
    furnish_upper(b, x0, z0, x1, z1, 5, 3, beds=6)
    sign(b, x0 - 2, 1, (z0 + z1) // 2 + 2, ["THE LANTERN", "food, drink", "and a bed"], facing="west")
    plan.take(x0 - 3, z0 - 2, x1 + 2, z1 + 2)


def granary_and_mill(b, plan):
    # The granary: a long barn of hay and barrels.
    x0, z0, x1, z1 = -62, 20, -42, 32
    building(b, x0, z0, x1, z1, floors=1, ground_wall="spruce_planks", upper_wall="spruce_planks",
             beam="stripped_spruce_log", roof="dark_oak_stairs", floor="spruce_planks", door_side="north", tall=6)
    for x in range(x0 + 1, x1):
        for z in (z0 + 1, z1 - 1):
            for y in range(1, 4 if x % 3 else 2):
                b.set(x, y, z, S("hay_block", axis="x"))
        if x % 4 == 0:
            b.set(x, 1, (z0 + z1) // 2, S("barrel", facing="up", open="false"))
    b.set(x0 + 2, 1, (z0 + z1) // 2 + 1, S("composter", level="0"))
    plan.take(x0 - 1, z0 - 2, x1 + 1, z1 + 1)
    # The windmill: a round stone foot, a timber cap and four sails facing south.
    cx, cz = -46, 100
    h = 16
    for y in range(0, h + 1):
        r = 4.5 - y * 0.08
        disc(b, cx, cz, y, r, S("cobblestone") if y < 4 else S("stone_bricks") if y < 10 else S("spruce_planks"),
             hollow=0 < y < h)
    for y in range(1, h):
        disc(b, cx, cz, y, 3.2 - y * 0.08, AIR)
    for y in range(1, 3):
        b.set(cx, y, cz + 4, AIR)
    for y in range(1, h):
        b.set(cx - 2, y, cz - 2, S("ladder", facing="south", waterlogged="false"))
    b.set(cx + 1, 1, cz, S("stonecutter", facing="south"))
    b.set(cx - 1, 1, cz + 1, S("barrel", facing="up", open="false"))
    for k in range(4):
        disc(b, cx, cz, h + 1 + k, 4.5 - k * 1.2, S("dark_oak_planks"))
    hub = (cx, h - 1, cz + 5)
    b.set(cx, h - 1, cz + 4, log("dark_oak_log", "z"))
    b.set(*hub, log("dark_oak_log", "z"))
    for (ax, ay) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        for t in range(1, 10):
            x, y = cx + ax * t, h - 1 + ay * t
            if y < 1:
                break
            b.set(x, y, cz + 5, fence("spruce_fence"))
            # The sail cloth, on one side of each arm.
            if t > 2:
                for k in (1, 2):
                    px, py = x + (-ay) * k, y + ax * k
                    if py >= 1:
                        b.set(px, py, cz + 5, S("white_wool"))
    plan.take(cx - 11, cz - 6, cx + 11, cz + 7)


def stables_and_pens(b, plan):
    """The stables and three paddocks, hedged, for the cows, sheep, pigs and chickens (space/ProximaCity.java)."""
    x0, z0, x1, z1 = 80, 28, 98, 38
    building(b, x0, z0, x1, z1, floors=1, ground_wall="oak_planks", upper_wall="oak_planks", beam="oak_log",
             roof="spruce_stairs", floor="coarse_dirt", door_side="west")
    for x in range(x0 + 2, x1 - 1, 3):
        b.set(x, 1, z1 - 1, S("hay_block", axis="y"))
        b.set(x, 1, z0 + 1, S("water_cauldron", level="3"))
        for z in range(z0 + 2, z1 - 1):
            if (x - x0) % 3 == 1 and z < z1 - 2:
                b.set(x + 1, 1, z, fence("oak_fence"))
    plan.take(x0 - 2, z0 - 1, x1 + 1, z1 + 1)
    # The paddocks: south of the stables.
    for (px0, pz0, px1, pz1) in PADDOCKS:
        for x in range(px0, px1 + 1):
            for z in range(pz0, pz1 + 1):
                if math.hypot(x, z) > R_WALL - 4:
                    continue
                b.set(x, 0, z, GRASS)
                if x in (px0, px1) or z in (pz0, pz1):
                    if not (z == pz0 and abs(x - (px0 + px1) // 2) <= 1):
                        b.set(x, 1, z, fence("oak_fence"))
        b.set(px0 + 2, 1, pz0 + 2, S("hay_block", axis="y"))
        b.set(px1 - 2, 1, pz0 + 2, S("water_cauldron", level="3"))
        plan.take(px0 - 1, pz0 - 2, px1 + 1, pz1 + 1)


PADDOCKS = [(30, 82, 46, 98), (50, 82, 64, 98), (82, 44, 96, 58)]


def orchard(b, plan):
    """North-east: rows of fruit trees, beehives, flowers, a fence round it."""
    x0, z0, x1, z1 = 32, -108, 56, -80
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if math.hypot(x, z) > R_WALL - 7 or (x, z) in plan.streets:
                continue
            b.set(x, 0, z, GRASS if (x + z) % 9 else S("moss_block"))
            if x in (x0, x1) or z in (z0, z1):
                if not (z == z1 and (x - x0) % 13 in (6, 7)):
                    b.set(x, 1, z, fence("birch_fence"))
    for x in range(x0 + 4, x1 - 2, 7):
        for z in range(z0 + 4, z1 - 2, 7):
            if math.hypot(x, z) > R_WALL - 12 or any((x + dx, z + dz) in plan.streets for dx in (-3, 0, 3)
                                                     for dz in (-3, 0, 3)):
                continue
            kind = ["oak", "cherry", "birch", "flowering_azalea"][((x - x0) // 7 + (z - z0) // 7) % 4]
            tree(b, x, z, kind)
            if (x + z) % 3 == 0:
                b.set(x + 1, 1, z + 2, S("beehive", facing="south", honey_level="3"))
    for x in range(x0 + 1, x1):
        for z in range(z0 + 1, z1):
            if b.get(x, 1, z) is None and b.get(x, 0, z) == GRASS and b.rnd.random() < 0.2:
                b.set(x, 1, z, S(b.rnd.choice(FLOWERS)))
    plan.take(x0, z0, x1, z1)


def fields(b, plan):
    """South-west, between the lanes: strips of crops with water channels, scarecrows."""
    crops = [("wheat", 7), ("carrots", 7), ("potatoes", 7), ("beetroots", 3), ("wheat", 7)]
    for x in range(-122, -60):
        for z in range(52, 124):
            if math.hypot(x, z) > R_WALL - 6 or (x, z) in plan.streets:
                continue
            near_lane = any((x + dx, z + dz) in plan.streets for dx in (-2, 0, 2) for dz in (-2, 0, 2))
            if near_lane:
                continue
            if (x + 122) % 9 == 4:
                b.set(x, 0, z, S("water", level="0"))
            elif (z - 52) % 15 == 0:
                b.set(x, 0, z, S("dirt_path"))
            else:
                name, age = crops[((x + 122) // 9 + (z - 52) // 15) % len(crops)]
                b.set(x, 0, z, S("farmland", moisture="7"))
                b.set(x, 1, z, S(name, age=str(b.rnd.randint(age // 2, age))))
    for (x, z) in ((-92, 70), (-80, 95), (-104, 86)):
        if b.get(x, 0, z) and b.get(x, 0, z)[0].endswith("farmland"):
            b.set(x, 1, z, fence("spruce_fence"))
            b.set(x, 2, z, fence("spruce_fence"))
            b.set(x, 3, z, S("carved_pumpkin", facing="south"))
    plan.take(-124, 50, -58, 126)


def tree(b, x, z, kind, h=None):
    trunk = "oak_log" if kind == "flowering_azalea" else kind + "_log"
    leaf = leaves("flowering_azalea" if kind == "flowering_azalea" else kind)
    h = h or (4 if kind == "flowering_azalea" else 5)
    for y in range(1, h + 1):
        b.set(x, y, z, log(trunk))
    for y in range(h - 2, h + 2):
        r = 2 if y < h + 1 else 1
        for dx in range(-r, r + 1):
            for dz in range(-r, r + 1):
                if (dx or dz or y > h) and dx * dx + dz * dz <= r * r + 1 and b.get(x + dx, y, z + dz) is None:
                    b.set(x + dx, y, z + dz, leaf)


# ---------------------------------------------------------------- buildings and furniture
WEATHERED = {"cobblestone": "mossy_cobblestone", "stone_bricks": "mossy_stone_bricks", "mud_bricks": "packed_mud",
             "smooth_sandstone": "sandstone", "bricks": "granite"}
ROOF_WEAR = {"dark_oak_stairs": "spruce_stairs", "spruce_stairs": "dark_oak_stairs", "brick_stairs": "granite_stairs",
             "cobblestone_stairs": "mossy_cobblestone_stairs", "acacia_stairs": "jungle_stairs",
             "oak_stairs": "spruce_stairs"}


def wall_block(b, name):
    """A wall block, now and then a weathered one of its kind (moss in the cobbles, a crumbling brick)."""
    if name in WEATHERED and b.rnd.random() < 0.18:
        return S(WEATHERED[name])
    return S(name)


def building(b, x0, z0, x1, z1, floors, ground_wall, upper_wall, beam, roof, floor, door_side, tall=None,
             door_name="spruce_door"):
    """A box with log corners and beams, a stone footing, windows; floors of 5 (ground) and 5 (upper) blocks; a gable
    roof along the longer side; the door in the middle of door_side. Town houses (two floors) are jettied: the upper
    storey sticks out a block over the street side on a row of upside-down stairs. Windows get open shutters, the
    gables a frame of beams and a small window, the door a canopy and a lantern. Returns the roof's base height."""
    h1 = tall or 5
    h = h1 + (5 if floors == 2 else 0)
    for x in range(x0 - 1, x1 + 2):
        for z in range(z0 - 1, z1 + 2):
            outside = x in (x0 - 1, x1 + 1) or z in (z0 - 1, z1 + 1)
            b.set(x, 0, z, wall_block(b, "cobblestone") if outside else S(floor))
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            corner = x in (x0, x1) and z in (z0, z1)
            for y in range(1, h + 1):
                upper = y > h1
                if corner:
                    b.set(x, y, z, log(beam))
                elif edge:
                    along = (x - x0) if z in (z0, z1) else (z - z0)
                    post = along % 4 == 0
                    win = y in (2, 3) or (upper and y in (h1 + 2, h1 + 3))
                    if (y == h1 and floors == 2) or (upper and y == h):
                        b.set(x, y, z, log(beam, "x" if z in (z0, z1) else "z"))
                    elif post:
                        b.set(x, y, z, log(beam))
                    elif win and along % 4 == 2:
                        b.set(x, y, z, pane())
                    else:
                        b.set(x, y, z, wall_block(b, upper_wall if upper else ground_wall) if y > 1 or upper
                              else wall_block(b, "cobblestone") if ground_wall.endswith("planks")
                              or ground_wall in ("calcite",) else wall_block(b, ground_wall))
                else:
                    b.set(x, y, z, AIR)
            if floors == 2 and not edge:
                b.set(x, h1, z, S(floor if floor.endswith("planks") else "spruce_planks"))
    ridge = "x" if (x1 - x0) >= (z1 - z0) else "z"
    roof_y = h + 1
    if floors == 2:
        # The jetty: the upper walls' outer face hangs a block over the door side on a corbel of upside-down stairs.
        ox, oz = STEP[door_side]
        line = [(x, z1 if door_side == "south" else z0) for x in range(x0, x1 + 1)] if door_side in ("north", "south") \
            else [(x1 if door_side == "east" else x0, z) for z in range(z0, z1 + 1)]
        stair_name = roof if roof.endswith("_stairs") else "spruce_stairs"
        corbel = beam.replace("stripped_", "").replace("_log", "_stairs") if beam.endswith("_log") else stair_name
        for (x, z) in line:
            b.set(x + ox, h1, z + oz, stairs(corbel, OPPOSITE[door_side], half="top"))
            for y in range(h1 + 1, h + 1):
                wall = b.get(x, y, z)
                b.set(x + ox, y, z + oz, wall if wall is not None else S(upper_wall))
                b.set(x, y, z, AIR if wall is not None and wall[0].endswith("_pane") else S(upper_wall))
        # The floor reaches out over the corbel, and the inner line of the old wall is now room.
        for (x, z) in line:
            if b.get(x, h1, z) is not None and not b.get(x, h1, z)[0].endswith("_log"):
                b.set(x, h1, z, S(floor if floor.endswith("planks") else "spruce_planks"))
            for y in range(h1 + 1, h + 1):
                if not (x in (x0, x1) and z in (z0, z1)):
                    b.set(x, y, z, AIR)
        if door_side == "north":
            z0j, z1j = z0 - 1, z1
        elif door_side == "south":
            z0j, z1j = z0, z1 + 1
        else:
            z0j, z1j = z0, z1
        x0j, x1j = (x0 - 1, x1) if door_side == "west" else (x0, x1 + 1) if door_side == "east" else (x0, x1)
        ridge = "x" if (x1j - x0j) >= (z1j - z0j) else "z"
        gable_roof(b, x0j, z0j, x1j, z1j, roof_y, roof, ridge=ridge, gable=S(upper_wall))
        gx0, gz0, gx1, gz1 = x0j, z0j, x1j, z1j
    else:
        gable_roof(b, x0, z0, x1, z1, roof_y, roof, ridge=ridge, gable=S(upper_wall))
        gx0, gz0, gx1, gz1 = x0, z0, x1, z1
    shutters = "dark_oak_trapdoor" if "dark" in beam else "spruce_trapdoor"
    add_shutters(b, x0, z0, x1, z1, 1, h1, shutters)
    if floors == 2:
        add_shutters(b, gx0, gz0, gx1, gz1, h1 + 1, h, shutters)
    weather_roof(b, gx0, gz0, gx1, gz1, roof_y, roof)
    gable_frame(b, gx0, gz0, gx1, gz1, roof_y, ridge, beam)
    cap_gables(b, gx0, gz0, gx1, gz1, roof_y, roof)
    mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
    dx, dz = {"north": (mx, z0), "south": (mx, z1), "west": (x0, mz), "east": (x1, mz)}[door_side]
    door(b, dx, dz, door_name, OPPOSITE[door_side])
    if floors == 2:
        # A ladder up in the corner left of the door, through a hole in the floor.
        lx, lz, f = inner_corner(x0, z0, x1, z1, door_side)
        for y in range(1, h1 + 1):
            b.set(lx, y, lz, S("ladder", facing=f, waterlogged="false"))
    b.set(dx, 3, dz, S(ground_wall if ground_wall != "calcite" else upper_wall))
    # A canopy of slabs over the door, a lantern beside it (single-storey houses; the jetty shelters the others).
    ox, oz = STEP[door_side]
    if floors == 1:
        slab_name = roof.replace("_stairs", "_slab")
        for k in (-1, 0, 1):
            cx, cz = (dx + k, dz + oz) if door_side in ("north", "south") else (dx + ox, dz + k)
            if b.get(cx, 4, cz) in (None, AIR):
                b.set(cx, 4, cz, slab(slab_name, "top"))
    lx, lz = (dx + 2, dz + oz) if door_side in ("north", "south") else (dx + ox, dz + 2)
    if b.get(lx, 3, lz) in (None, AIR):
        b.set(lx, 3, lz, S("lantern", hanging="false", waterlogged="false"))
        if b.get(lx, 2, lz) in (None, AIR):
            b.set(lx, 2, lz, fence("spruce_fence"))
            b.set(lx, 1, lz, fence("spruce_fence"))
    return h + 1


def add_shutters(b, x0, z0, x1, z1, ya, yb, name):
    """Open shutters flat against the outside wall on both sides of every window in the rectangle's walls."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if not (x in (x0, x1) or z in (z0, z1)) or (x in (x0, x1) and z in (z0, z1)):
                continue
            out = "north" if z == z0 else "south" if z == z1 else "west" if x == x0 else "east"
            ox, oz = STEP[out]
            for y in range(ya, yb + 1):
                if b.get(x, y, z) != pane():
                    continue
                for k in (-1, 1):
                    sx, sz = (x + k, z) if z in (z0, z1) else (x, z + k)
                    if b.get(sx, y, sz) == pane():
                        continue
                    if b.get(sx + ox, y, sz + oz) in (None, AIR):
                        b.set(sx + ox, y, sz + oz, trapdoor(name, out, open_=True))


def cap_gables(b, x0, z0, x1, z1, y, roof):
    """Where a gable's top block pokes out of the roof (odd spans), a roof slab on it."""
    top = y + max(x1 - x0, z1 - z0) // 2 + 2
    for x in range(x0 - 1, x1 + 2):
        for z in range(z0 - 1, z1 + 2):
            for yy in range(top, y - 1, -1):
                st = b.get(x, yy, z)
                if st is None or st == AIR:
                    continue
                if not st[0].endswith(("_stairs", "_slab", "campfire", "bricks", "cobblestone", "_log")) and b.get(x, yy + 1, z) in (None, AIR):
                    b.set(x, yy + 1, z, slab(roof.replace("_stairs", "_slab")))
                break


def weather_roof(b, x0, z0, x1, z1, y, roof):
    """Swap a few of the roof's stairs for a weathered kind, same facing, so the roof is not one flat colour."""
    worn = ROOF_WEAR.get(roof)
    if not worn:
        return
    for x in range(x0 - 1, x1 + 2):
        for z in range(z0 - 1, z1 + 2):
            for yy in range(y, y + max(x1 - x0, z1 - z0) // 2 + 2):
                st = b.get(x, yy, z)
                if st is not None and st[0].endswith(roof) and b.rnd.random() < 0.14:
                    b.set(x, yy, z, (st[0].replace(roof, worn), st[1]))


def gable_frame(b, x0, z0, x1, z1, y, ridge, beam):
    """Timber in each gable: a king post up the middle and a small window in it, half-way up."""
    if ridge == "x":
        mid = (z0 + z1) // 2
        for x in (x0, x1):
            for yy in range(y, y + (z1 - z0) // 2 + 1):
                if b.get(x, yy, mid) is not None and not b.get(x, yy, mid)[0].endswith("_stairs"):
                    b.set(x, yy, mid, log(beam))
            if (z1 - z0) >= 6:
                for zz in (mid - 1, mid + 1):
                    if b.get(x, y + 1, zz) is not None and not b.get(x, y + 1, zz)[0].endswith("_stairs"):
                        b.set(x, y + 1, zz, pane())
    else:
        mid = (x0 + x1) // 2
        for z in (z0, z1):
            for yy in range(y, y + (x1 - x0) // 2 + 1):
                if b.get(mid, yy, z) is not None and not b.get(mid, yy, z)[0].endswith("_stairs"):
                    b.set(mid, yy, z, log(beam))
            if (x1 - x0) >= 6:
                for xx in (mid - 1, mid + 1):
                    if b.get(xx, y + 1, z) is not None and not b.get(xx, y + 1, z)[0].endswith("_stairs"):
                        b.set(xx, y + 1, z, pane())


def inner_corner(x0, z0, x1, z1, door_side):
    """The inside corner for a ladder, away from the door wall, and the ladder's facing (off the wall it hangs on)."""
    if door_side in ("north", "south"):
        z = z1 - 1 if door_side == "north" else z0 + 1
        return x0 + 1, z, "north" if door_side == "north" else "south"
    x = x1 - 1 if door_side == "west" else x0 + 1
    return x, z0 + 1, "west" if door_side == "west" else "east"


def table(b, x, z):
    b.set(x, 1, z, fence("spruce_fence"))
    b.set(x, 2, z, S("spruce_pressure_plate", powered="false"))
    for (dx, dz, f) in ((1, 0, "east"), (-1, 0, "west"), (0, 1, "south"), (0, -1, "north")):
        if b.get(x + dx, 1, z + dz) == AIR:
            b.set(x + dx, 1, z + dz, stairs("oak_stairs", f))


def hearth(b, x, z, facing):
    b.set(x, 1, z, S("campfire", facing=facing, lit="true", signal_fire="false", waterlogged="false"))
    for y in range(2, 12):
        b.set(x, y, z, S("bricks"))


def chimney(b, x, z, y0, y1):
    for y in range(y0, y1 + 1):
        b.set(x, y, z, S("bricks") if y > 2 else S("cobblestone"))
    b.set(x, y1 + 1, z, S("campfire", facing="north", lit="true", signal_fire="false", waterlogged="false"))


def furnish_upper(b, x0, z0, x1, z1, y, n, beds=2):
    """Beds along the long walls of an upper floor, a chest, lanterns."""
    colours = ["red", "white", "light_blue", "yellow", "lime", "orange", "cyan", "pink", "brown", "green"]
    placed = 0
    if (x1 - x0) >= (z1 - z0):
        for x in range(x0 + 2, x1 - 1, 3):
            for (zh, f) in ((z0 + 1, "north"), (z1 - 1, "south")):
                if placed >= beds:
                    break
                zf = zh + (1 if f == "north" else -1)
                if b.get(x, y + 1, zh) == AIR and b.get(x, y + 1, zf) == AIR:
                    c = colours[(n + placed) % len(colours)]
                    b.set(x, y + 1, zh, S(c + "_bed", facing=f, occupied="false", part="head"))
                    b.set(x, y + 1, zf, S(c + "_bed", facing=f, occupied="false", part="foot"))
                    placed += 1
    else:
        for z in range(z0 + 2, z1 - 1, 3):
            for (xh, f) in ((x0 + 1, "west"), (x1 - 1, "east")):
                if placed >= beds:
                    break
                xf = xh + (1 if f == "west" else -1)
                if b.get(xh, y + 1, z) == AIR and b.get(xf, y + 1, z) == AIR:
                    c = colours[(n + placed) % len(colours)]
                    b.set(xh, y + 1, z, S(c + "_bed", facing=f, occupied="false", part="head"))
                    b.set(xf, y + 1, z, S(c + "_bed", facing=f, occupied="false", part="foot"))
                    placed += 1
    cx, cz = (x0 + x1) // 2, (z0 + z1) // 2
    if b.get(cx, y + 1, cz) == AIR:
        b.set(cx, y + 1, cz, S(["red", "brown", "light_gray", "green"][n % 4] + "_carpet"))
    hang(b, cx, y + 4, cz)


# ---------------------------------------------------------------- houses
STYLES = [
    # ground floor, upper floor (timber framing), beams, roof, floor, door
    dict(ground="cobblestone", upper="calcite", beam="dark_oak_log", roof="dark_oak_stairs",
         floor="spruce_planks", door="dark_oak_door"),
    dict(ground="stone_bricks", upper="oak_planks", beam="spruce_log", roof="spruce_stairs", floor="oak_planks",
         door="spruce_door"),
    dict(ground="mud_bricks", upper="birch_planks", beam="stripped_dark_oak_log", roof="brick_stairs",
         floor="birch_planks", door="birch_door"),
    dict(ground="cobblestone", upper="spruce_planks", beam="spruce_log", roof="cobblestone_stairs",
         floor="spruce_planks", door="spruce_door"),
    dict(ground="smooth_sandstone", upper="calcite", beam="acacia_log", roof="acacia_stairs",
         floor="acacia_planks", door="acacia_door"),
]
STATIONS = [
    lambda f: S("composter", level="0"),
    lambda f: S("lectern", facing=f, has_book="false", powered="false"),
    lambda f: S("barrel", facing="up", open="false"),
    lambda f: S("blast_furnace", facing=f, lit="false"),
    lambda f: S("smoker", facing=f, lit="false"),
    lambda f: S("cartography_table"),
    lambda f: S("fletching_table"),
    lambda f: S("smithing_table"),
    lambda f: S("stonecutter", facing=f),
    lambda f: S("loom", facing=f),
    lambda f: S("brewing_stand", has_bottle_0="false", has_bottle_1="false", has_bottle_2="false"),
    lambda f: S("cauldron"),
    lambda f: S("grindstone", face="floor", facing=f),
]


def house(b, x0, z0, w, d, style, door_side, n):
    """A house on the plot (x0, z0) w x d: cottages under 9 blocks, two-storey town houses above, with timber-framed
    upper floors; inside beds, a workstation, a table and chairs, shelves, pots; flower boxes under the windows, a
    chimney, a garden fence and a path to the street."""
    st = STYLES[style]
    x1, z1 = x0 + w - 1, z0 + d - 1
    floors = 2 if min(w, d) >= 9 else 1
    building(b, x0, z0, x1, z1, floors, st["ground"] if floors == 2 else st["upper"], st["upper"], st["beam"],
             st["roof"], st["floor"], door_side, door_name=st["door"])
    mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
    dx, dz = {"north": (mx, z0), "south": (mx, z1), "west": (x0, mz), "east": (x1, mz)}[door_side]
    back = OPPOSITE[door_side]
    inner = [(x, z) for x in range(x0 + 1, x1) for z in range(z0 + 1, z1)]

    def empty(x, y, z):
        return b.get(x, y, z) == AIR

    # Beds: upstairs in town houses, against the back wall in cottages.
    colour = ["white", "red", "light_blue", "yellow", "lime", "orange", "cyan", "pink"][n % 8]
    if floors == 2:
        furnish_upper(b, x0, z0, x1, z1, 5, n, beds=2 if max(w, d) < 12 else 3)
    else:
        bx, bz = (mx - 1, z0 + 1) if back == "north" else (mx - 1, z1 - 1) if back == "south" else \
            (x0 + 1, mz - 1) if back == "west" else (x1 - 1, mz - 1)
        fx, fz = STEP[door_side]
        for k in ((0, 0), (2, 2)) if max(w, d) >= 8 else ((0, 0),):
            hx, hz = (bx + k[0], bz) if back in ("north", "south") else (bx, bz + k[1])
            if empty(hx, 1, hz) and empty(hx + fx, 1, hz + fz):
                b.set(hx, 1, hz, S(colour + "_bed", facing=back, occupied="false", part="head"))
                b.set(hx + fx, 1, hz + fz, S(colour + "_bed", facing=back, occupied="false", part="foot"))
    # The workstation and the furniture along the side walls.
    spots = [p for p in inner if empty(p[0], 1, p[1]) and abs(p[0] - dx) + abs(p[1] - dz) > 1
             and (p[0] in (x0 + 1, x1 - 1) or p[1] in (z0 + 1, z1 - 1))]
    b.rnd.shuffle(spots)
    items = [STATIONS[n % len(STATIONS)](door_side), S("crafting_table"), S("bookshelf"),
             S("barrel", facing="up", open="false"), S(b.rnd.choice(POTS)), S("furnace", facing=door_side, lit="false")]
    for item, (sx, sz) in zip(items, spots):
        if empty(sx, 1, sz):
            b.set(sx, 1, sz, item)
    if len(spots) > len(items) and n % 3 == 0:
        sx, sz = spots[len(items)]
        if empty(sx, 1, sz):
            b.chest(sx, 1, sz, "redwell_house", door_side)
    # A table with chairs in the middle of the room, a carpet, a lantern from the ceiling.
    tx, tz = mx + (1 if back in ("west",) else -1 if back == "east" else 0), mz
    if all(empty(tx + a, 1, tz + c) for a in (-1, 0, 1) for c in (-1, 0, 1)) and (tx, tz) != (dx, dz):
        table(b, tx, tz)
    hang(b, mx, 4, mz)
    # Flower boxes under the ground-floor windows outside, potted flowers on the sills inside.
    for (x, z) in [(x, z) for x in range(x0, x1 + 1) for z in (z0, z1)] + \
            [(x, z) for z in range(z0 + 1, z1) for x in (x0, x1)]:
        if b.get(x, 2, z) == pane():
            out = "north" if z == z0 else "south" if z == z1 else "west" if x == x0 else "east"
            ox, oz = STEP[out]
            if b.get(x + ox, 1, z + oz) in (None, GRASS, AIR):
                b.set(x + ox, 1, z + oz, trapdoor("spruce_trapdoor", out, open_=False, half="top"))
                b.set(x + ox, 2, z + oz, S(b.rnd.choice(POTS)))
    # A chimney on the back wall.
    if n % 2 == 0:
        cxz = {"north": (x0 + 2, z0 - 1), "south": (x1 - 2, z1 + 1), "west": (x0 - 1, z1 - 2),
               "east": (x1 + 1, z0 + 2)}[back]
        top = (5 if floors == 1 else 10) + (min(w, d) // 2) + 2
        chimney(b, cxz[0], cxz[1], 1, top)
    # A little garden behind: a fence round a patch of flowers or vegetables.
    return dx, dz


def garden(b, plan, x0, z0, x1, z1, n):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                b.set(x, 1, z, fence("oak_fence"))
            elif n % 2:
                b.set(x, 0, z, S("farmland", moisture="7"))
                b.set(x, 1, z, S(["carrots", "potatoes", "beetroots"][n % 3], age="3" if n % 3 == 2 else "7"))
            else:
                b.set(x, 1, z, S(b.rnd.choice(FLOWERS)))
    plan.take(x0, z0, x1, z1)


def path_to_street(b, plan, x, z, side):
    """From the door step out until a street is reached (at most 14 blocks)."""
    ox, oz = STEP[side]
    cells = []
    for t in range(1, 15):
        px, pz = x + ox * t, z + oz * t
        if (px, pz) in plan.streets:
            for (cx, cz) in cells:
                b.set(cx, 0, cz, S("dirt_path"))
            return True
        if b.get(px, 1, pz) not in (None, AIR) and not (b.get(px, 1, pz)[0].endswith("_trapdoor")
                                                       or b.get(px, 1, pz)[0].endswith("fence")):
            return False
        cells.append((px, pz))
    return False


def street_side(plan, x0, z0, x1, z1):
    """The side of the plot nearest a street, and how far it is."""
    best = None
    mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
    for side, (ox, oz) in STEP.items():
        sx, sz = {"north": (mx, z0), "south": (mx, z1), "west": (x0, mz), "east": (x1, mz)}[side]
        for t in range(1, 16):
            if (sx + ox * t, sz + oz * t) in plan.streets:
                if best is None or t < best[1]:
                    best = (side, t)
                break
    return best


def houses(b, plan):
    """Lines the streets with houses: from street cells in a shuffled order, a house is tried on each side, its door
    wall two blocks off the street and facing it, the biggest that fits first; a garden goes behind some."""
    n = 0
    cells = sorted(plan.streets)
    b.rnd.shuffle(cells)
    cells.sort(key=lambda p: math.hypot(*p) // 25)       # the inner quarters first
    sizes = [(13, 11), (11, 13), (11, 9), (9, 11), (9, 9), (9, 8), (8, 9), (8, 7), (7, 8), (7, 7)]
    for (sx, sz) in cells:
        if math.hypot(sx, sz) < SQUARE + 2:
            continue
        for side in b.rnd.sample(list(STEP), 4):
            # side: the house's door wall faces this way (towards the street); the house lies the other way.
            ox, oz = STEP[side]
            if (sx - ox, sz - oz) in plan.streets:
                continue
            for (w, d) in sizes[b.rnd.randint(0, 2):]:
                # Along the street the house is w wide (x for north/south doors), d deep.
                if side in ("north", "south"):
                    x0 = sx - w // 2
                    z0 = sz + 2 if side == "north" else sz - 2 - d + 1
                    ww, dd = w, d
                else:
                    z0 = sz - w // 2
                    x0 = sx + 2 if side == "west" else sx - 2 - d + 1
                    ww, dd = d, w
                x1, z1 = x0 + ww - 1, z0 + dd - 1
                if not plan.free(x0 - 1, z0 - 1, x1 + 1, z1 + 1, street_inset=1):
                    continue
                style = (n * 3 + (sx // 24 + sz // 24) % 7) % len(STYLES)
                dx, dz = house(b, x0, z0, ww, dd, style, side, n)
                plan.take(x0 - 1, z0 - 1, x1 + 1, z1 + 1)
                path_to_street(b, plan, dx, dz, side)
                back = OPPOSITE[side]
                if back in ("north", "south"):
                    gz0 = z0 - 7 if back == "north" else z1 + 2
                    g = (x0, gz0, x1, gz0 + 5)
                else:
                    gx0 = x0 - 7 if back == "west" else x1 + 2
                    g = (gx0, z0, gx0 + 5, z1)
                if n % 3 == 0 and plan.free(g[0] - 1, g[1] - 1, g[2] + 1, g[3] + 1):
                    garden(b, plan, *g, n)
                n += 1
                break
    return n


def greenery(b):
    """Trees, bushes and flowers on the grass left between."""
    for x in range(-R_WALL + 3, R_WALL - 2):
        for z in range(-R_WALL + 3, R_WALL - 2):
            if b.get(x, 0, z) == GRASS and b.get(x, 1, z) is None and math.hypot(x, z) < R_WALL - 4:
                r = b.rnd.random()
                if r < 0.006 and all(b.get(x + dx, y, z + dz) is None for dx in (-2, 0, 2) for dz in (-2, 0, 2)
                                     for y in (1, 4, 6)):
                    tree(b, x, z, b.rnd.choice(["oak", "birch", "oak", "cherry"]))
                elif r < 0.02:
                    b.set(x, 1, z, leaves("oak"))
                elif r < 0.16:
                    b.set(x, 1, z, S(b.rnd.choice(FLOWERS + ["short_grass"] * 6)))


def outskirts(b):
    """Between the wall and the edge of the levelled ground: grass, a few haystacks and carts by the roads."""
    for (x, z) in ((R_WALL + 5, 8), (-R_WALL - 5, -8), (8, R_WALL + 5), (-8, -R_WALL - 5)):
        b.set(x, 1, z, S("hay_block", axis="y"))
        b.set(x, 2, z, S("hay_block", axis="x"))


def redwell():
    b = Build("proxima_b/redwell", 4250)
    plan = Plan()
    ground(b)
    sky_circle(b, plan)
    streets(b, plan)
    city_wall(b, plan)
    temple(b, plan)
    market(b, plan)
    town_hall(b, plan)
    smithy(b, plan)
    inn(b, plan)
    granary_and_mill(b, plan)
    stables_and_pens(b, plan)
    orchard(b, plan)
    fields(b, plan)
    side_streets(b, plan)
    # Wells where the lanes cross the ring street.
    for cx in LANES:
        for cz in LANES:
            for (sx, sz) in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
                x, z = sx * (cx + 5), sz * (cz + 5)
                if (cx + cz) % 52 == 34 and plan.free(x - 3, z - 3, x + 3, z + 3, wall_margin=8):
                    well(b, plan, x, z)
    count = houses(b, plan)
    greenery(b)
    outskirts(b)
    clear_sky(b)
    print("  houses:", count)
    return b


def preview_houses(b):
    """For tools/art/preview_build.py: one house of each style in a row, town houses and cottages."""
    for i in range(len(STYLES)):
        house(b, i * 18, 0, 11 if i % 2 == 0 else 8, 9 if i % 2 == 0 else 7, i, "south", i * 2)
