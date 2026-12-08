"""The sites of Proxima b, placed by code (space/Worlds.java), the city at the landing found in the world's plains
(space/ProximaLanding.java):

* SOWERHOLD (Magvetővár): the city the Seed Sower's people built round their grounded ark. A walled circle 200 blocks
  across: the Landing Square kept clear for the tenders in the middle, the Sower's hull (now the Library, the main
  avenue running through its nave) to the north, a market with a fountain and the bell, the arboretum under glass,
  the Spire, fields, pens with hedges, and over a hundred houses in four styles, each with a bed and a trade's workstation
  (the villagers, spawned by space/ProximaCity.java, take their professions from them).
* THE FIRST POD: the lander that came down first, forty blocks east of the walls, overgrown, ringed by the first
  flowers grown from the library.

Logs 45-47 (tools/lore/proxima_logs.py): the library, the pod, the top of the Spire.

    python3 tools/worldgen/proxima_sites.py
"""
import json
import math
from pathlib import Path

from make_structures import AIR, S, Build
from overhaul import disc, gable_roof
from far_sites import landing_pad
from space_sites import sign

ROOT = Path(__file__).resolve().parents[2]

R_WALL = 100         # the city wall
R_GROUND = 106       # the levelled ground round it
CLEAR = 18           # air over the ground (cuts the city out of low hills)
HULL_Z = -36         # the Sower's hull lies along x, centred on this z
HULL_R = 9
HULL_X = (-30, 30)


def leaves(kind="oak"):
    return S(kind + "_leaves", persistent="true", distance="7", waterlogged="false")


def stairs(name, facing, half="bottom"):
    return S(name, facing=facing, half=half, shape="straight", waterlogged="false")


def slab(name, kind="bottom"):
    return S(name, type=kind, waterlogged="false")


def log(name, axis="y"):
    return S(name, axis=axis)


def lantern():
    return S("lantern", hanging="false", waterlogged="false")


# ---------------------------------------------------------------- the ground
def ground(b):
    """Grass over dirt over stone, levelled within R_GROUND, air above."""
    for x in range(-R_GROUND, R_GROUND + 1):
        for z in range(-R_GROUND, R_GROUND + 1):
            if math.hypot(x, z) <= R_GROUND:
                b.set(x, 0, z, S("grass_block", snowy="false"))
                for y in range(1, 4):
                    b.set(x, -y, z, S("dirt"))
                for y in range(4, 7):
                    b.set(x, -y, z, S("stone"))


def clear_sky(b):
    for x in range(-R_GROUND, R_GROUND + 1):
        for z in range(-R_GROUND, R_GROUND + 1):
            if math.hypot(x, z) <= R_GROUND:
                for y in range(1, CLEAR + 1):
                    if (x, y, z) not in b.blocks:
                        b.set(x, y, z, AIR)


def reserved_rects():
    """Areas houses keep out of: (x0, z0, x1, z1)."""
    return [(-16, -16, 16, 16),                                     # the Landing Square
            (HULL_X[0] - 8, HULL_Z - HULL_R - 5, HULL_X[1] + 10, HULL_Z + HULL_R + 4),  # the hull and its plaza
            (-4, -R_GROUND, 4, R_GROUND), (-R_GROUND, -4, R_GROUND, 4),                     # the two avenues
            (18, 10, 44, 32),                                        # the market
            (-62, 16, -20, 58),                                      # the fields
            (36, -50, 60, -22),                                      # the arboretum
            (-56, -50, -36, -30),                                    # the Spire
            (22, 38, 46, 58)]                                        # the pens


def free(x0, z0, x1, z1):
    for (a0, b0, a1, b1) in reserved_rects():
        if x0 <= a1 and x1 >= a0 and z0 <= b1 and z1 >= b0:
            return False
    return all(math.hypot(x, z) <= R_WALL - 4 for x in (x0, x1) for z in (z0, z1))


# ---------------------------------------------------------------- the wall
def city_wall(b):
    for x in range(-R_WALL - 3, R_WALL + 4):
        for z in range(-R_WALL - 3, R_WALL + 4):
            d = math.hypot(x, z)
            if R_WALL - 1.5 <= d <= R_WALL + 1.5:
                gate = (abs(x) <= 3 and abs(z) > R_WALL - 12) or (abs(z) <= 3 and abs(x) > R_WALL - 12)
                for y in range(1, 8):
                    if gate and y <= 5:
                        b.set(x, y, z, AIR)
                    else:
                        b.set(x, y, z, S("mossy_stone_bricks") if b.rnd.random() < 0.12 else S("stone_bricks"))
                if d >= R_WALL + 0.5 and (x + z) % 2 == 0:
                    b.set(x, 8, z, S("stone_bricks"))
                if gate:
                    b.set(x, 0, z, S("stone_bricks"))
    # Towers at the gates and between them.
    for k in range(8):
        a = k * math.pi / 4
        tx, tz = round(math.cos(a) * R_WALL), round(math.sin(a) * R_WALL)
        gate = k % 2 == 0
        for (ox, oz) in ([(-5, 0), (5, 0)] if gate and k in (2, 6) else [(0, -5), (0, 5)] if gate else [(0, 0)]):
            tower(b, tx + ox, tz + oz, 12 if gate else 10)


def tower(b, cx, cz, h):
    for y in range(0, h + 1):
        disc(b, cx, cz, y, 3, S("stone_bricks"), hollow=True)
    disc(b, cx, cz, h, 3, S("spruce_planks"))
    for x in range(cx - 4, cx + 5):
        for z in range(cz - 4, cz + 5):
            if math.hypot(x - cx, z - cz) <= 4.3 and (x + z) % 2 == 0:
                b.set(x, h + 1, z, S("stone_bricks"))
    b.set(cx, h + 1, cz, lantern())


# ---------------------------------------------------------------- the avenues and the square
def avenues(b):
    for t in range(-R_WALL - 2, R_WALL + 3):
        for w in range(-2, 3):
            st = S("stone_bricks") if abs(w) < 2 else S("polished_andesite")
            for (x, z) in ((t, w), (w, t)):
                if math.hypot(x, z) <= R_WALL + 2:
                    b.set(x, 0, z, st)
        if t % 9 == 0 and abs(t) > 16 and abs(t) < R_WALL - 4:
            for (x, z) in ((t, 3), (t, -3), (3, t), (-3, t)):
                if not (HULL_Z - HULL_R - 2 <= z <= HULL_Z + HULL_R + 2 and HULL_X[0] - 1 <= x <= HULL_X[1] + 1):
                    lamp_post(b, x, z)
    # Beyond the gates the roads run on into the fields.
    for t in range(R_WALL, R_GROUND + 1):
        for w in range(-1, 2):
            for (x, z) in ((t, w), (-t, w), (w, t), (w, -t)):
                b.set(x, 0, z, S("dirt_path"))


def lamp_post(b, x, z):
    for y in range(1, 4):
        b.set(x, y, z, log("spruce_log"))
    b.set(x, 4, z, lantern())


def landing_square(b):
    for x in range(-14, 15):
        for z in range(-14, 15):
            edge = max(abs(x), abs(z)) >= 13
            b.set(x, 0, z, S("polished_andesite") if edge else S("smooth_stone"))
    landing_pad(b, 0, 9)
    for (x, z) in ((-13, -13), (13, -13), (-13, 13), (13, 13)):
        lamp_post(b, x, z)
    sign(b, 6, 1, 13, ["SOWERHOLD", "Landing Square", "kept clear for", "the tenders"], facing="south")


# ---------------------------------------------------------------- the Sower's hull: the Library
def hull(b):
    """The Seed Sower, grounded: a hull 60 blocks long lying east to west, half sunk, moss on its back. The main avenue
    runs through its nave, which is the city's library: shelves along both sides, the seed vaults, the archive."""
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
    # A plaza round the hull.
    for x in range(x0 - 5, x1 + 8):
        for z in range(HULL_Z - HULL_R - 4, HULL_Z + HULL_R + 4):
            if b.get(x, 0, z) in (None, S("grass_block", snowy="false")):
                b.set(x, 0, z, S("stone_bricks") if (x + z) % 7 else S("mossy_stone_bricks"))
    sign(b, 4, 1, HULL_Z + HULL_R + 2, ["THE LIBRARY", "the Seed Sower", "landed here", "year 1"], facing="south")


# ---------------------------------------------------------------- the market
def market(b):
    x0, z0, x1, z1 = 18, 10, 44, 32
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            b.set(x, 0, z, S("cobblestone") if b.rnd.random() < 0.2 else S("stone_bricks"))
    cx, cz = (x0 + x1) // 2, (z0 + z1) // 2
    # The fountain and the bell.
    for x in range(cx - 3, cx + 4):
        for z in range(cz - 3, cz + 4):
            edge = max(abs(x - cx), abs(z - cz)) == 3
            b.set(x, 1, z, S("stone_bricks") if edge else S("water", level="0"))
            b.set(x, 0, z, S("stone_bricks"))
    for y in range(1, 4):
        b.set(cx, y, cz, S("stone_bricks"))
    b.set(cx, 4, cz, S("water", level="0"))
    for (x, z) in ((cx - 4, cz - 4), (cx + 4, cz + 4)):
        for y in range(1, 4):
            b.set(x, y, z, log("oak_log"))
        b.set(x, 4, z, S("oak_planks"))
        b.set(x, 3, z + 1 if x < cx else z - 1, S("bell", attachment="single_wall",
                                                   facing="south" if x < cx else "north", powered="false"))
    # Stalls: posts, a wool awning, goods on the counter.
    colours = ["red", "yellow", "lime", "light_blue", "orange", "magenta"]
    goods = [S("hay_block", axis="y"), S("pumpkin"), S("melon"), S("barrel", facing="up", open="false"),
             S("composter", level="0"), S("cartography_table")]
    i = 0
    for sx in (x0 + 2, x1 - 5):
        for sz in (z0 + 2, z0 + 9, z1 - 5):
            for (px, pz) in ((sx, sz), (sx + 3, sz), (sx, sz + 3), (sx + 3, sz + 3)):
                for y in (1, 2):
                    b.set(px, y, pz, S("oak_fence", east="false", west="false", north="false", south="false",
                                       waterlogged="false"))
            for x in range(sx, sx + 4):
                for z in range(sz, sz + 4):
                    b.set(x, 3, z, S(colours[i % len(colours)] + "_wool"))
            b.set(sx + 1, 1, sz + 1, goods[i % len(goods)])
            b.set(sx + 2, 1, sz + 1, goods[(i + 3) % len(goods)])
            i += 1


# ---------------------------------------------------------------- fields, pens, the arboretum, the Spire
def fields(b):
    x0, z0, x1, z1 = -62, 16, -20, 58
    crops = [("wheat", 7), ("carrots", 7), ("potatoes", 7), ("beetroots", 3)]
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if math.hypot(x, z) > R_WALL - 3:
                continue
            if (x - x0) % 9 == 4:
                b.set(x, 0, z, S("water", level="0"))
            elif (z - z0) % 14 == 0:
                b.set(x, 0, z, S("dirt_path"))
            else:
                name, age = crops[((x - x0) // 9 + (z - z0) // 14) % len(crops)]
                b.set(x, 0, z, S("farmland", moisture="7"))
                b.set(x, 1, z, S(name, age=str(b.rnd.randint(age // 2, age))))
    for x in range(-24, -19):
        b.set(x, 1, 60, S("hay_block", axis="x"))


def pens(b):
    x0, z0, x1, z1 = 22, 38, 46, 58
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if math.hypot(x, z) > R_WALL - 3:
                continue
            if x in (x0, x1) or z in (z0, z1) or x == (x0 + x1) // 2:
                if not (z == z0 and x in ((x0 + x1) // 2 - 4, (x0 + x1) // 2 + 4)):
                    b.set(x, 1, z, leaves())
                    b.set(x, 2, z, leaves())
    b.set(x0 + 2, 1, z0 + 2, S("hay_block", axis="y"))
    b.set(x1 - 2, 1, z0 + 2, S("water_cauldron", level="3"))


def arboretum(b):
    """A glass hall of trees from the library: oak, birch, cherry, a lemon of a flowering azalea, flowers."""
    x0, z0, x1, z1 = 38, -48, 58, -24
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if math.hypot(x, z) > R_WALL - 2:
                continue
            b.set(x, 0, z, S("grass_block", snowy="false"))
            edge = x in (x0, x1) or z in (z0, z1)
            for y in range(1, 9):
                if edge:
                    b.set(x, y, z, S("glass") if y > 1 else S("stone_bricks"))
            b.set(x, 9, z, S("glass") if (x + z) % 4 else S("spruce_planks"))
    for x in range(x0 + 1, x1):
        b.set(x, 1, z1, AIR)
    for (x, z) in ((x0 + 9, z1), (x0 + 10, z1)):
        b.set(x, 1, z, AIR)
        b.set(x, 2, z, AIR)
    for (tx, tz, kind) in ((x0 + 5, z0 + 6, "oak"), (x0 + 13, z0 + 7, "cherry"), (x0 + 6, z0 + 16, "birch"),
                           (x0 + 14, z0 + 17, "flowering_azalea")):
        tree(b, tx, tz, kind)
    flowers = ["poppy", "dandelion", "oxeye_daisy", "cornflower", "allium", "azure_bluet", "lily_of_the_valley"]
    for x in range(x0 + 1, x1):
        for z in range(z0 + 1, z1):
            if b.get(x, 1, z) is None and b.rnd.random() < 0.25 and math.hypot(x, z) <= R_WALL - 3:
                b.set(x, 1, z, S(b.rnd.choice(flowers)))


def tree(b, x, z, kind):
    trunk = "oak_log" if kind == "flowering_azalea" else kind + "_log"
    leaf = leaves("flowering_azalea" if kind == "flowering_azalea" else kind)
    h = 4 if kind == "flowering_azalea" else 6
    for y in range(1, h + 1):
        b.set(x, y, z, log(trunk))
    for y in range(h - 2, h + 2):
        r = 3 if y < h + 1 else 1
        for dx in range(-r, r + 1):
            for dz in range(-r, r + 1):
                if (dx or dz or y > h) and dx * dx + dz * dz <= r * r + 1 and b.get(x + dx, y, z + dz) is None:
                    b.set(x + dx, y, z + dz, leaf)


def spire(b):
    """The Spire: a stone tower 30 blocks high where the Sower's beacon light was hung; a ladder up, the bell of the
    founders at the top, and the captain's last log."""
    cx, cz = -46, -40
    h = 30
    for y in range(0, h + 1):
        for x in range(cx - 3, cx + 4):
            for z in range(cz - 3, cz + 4):
                wall = max(abs(x - cx), abs(z - cz)) == 3
                if y == 0 or wall:
                    st = S("stone_bricks")
                    if wall and y % 6 == 3 and (x == cx or z == cz):
                        st = S("glass")
                    b.set(x, y, z, st)
                else:
                    b.set(x, y, z, AIR)
    for y in range(1, h + 1):
        b.set(cx, y, cz + 2, S("ladder", facing="north", waterlogged="false"))
    b.set(cx, 1, cz - 3, AIR)
    b.set(cx, 2, cz - 3, AIR)
    for x in range(cx - 4, cx + 5):
        for z in range(cz - 4, cz + 5):
            b.set(x, h + 1, z, S("stone_bricks") if max(abs(x - cx), abs(z - cz)) == 4 else S("spruce_planks"))
    b.set(cx, h + 1, cz + 2, S("ladder", facing="north", waterlogged="false"))
    for (x, z) in ((cx - 4, cz - 4), (cx + 4, cz - 4), (cx - 4, cz + 4), (cx + 4, cz + 4)):
        for y in range(h + 2, h + 5):
            b.set(x, y, z, S("stone_bricks"))
    for x in range(cx - 4, cx + 5):
        for z in range(cz - 4, cz + 5):
            b.set(x, h + 5, z, S("spruce_planks"))
    b.set(cx, h + 4, cz, S("bell", attachment="ceiling", facing="north", powered="false"))
    b.set(cx - 2, h + 2, cz - 2, S("data_terminal", facing="south", log=47))
    b.set(cx + 2, h + 2, cz - 2, lantern())
    b.set(cx, h + 6, cz, S("glowstone"))
    # Its door faces north, onto a path to the avenue.
    for z in range(cz - 12, cz - 3):
        b.set(cx, 0, z, S("dirt_path"))


# ---------------------------------------------------------------- houses
STYLES = [
    # walls, corners, roof stairs, floor, base
    dict(wall="oak_planks", corner="oak_log", roof="spruce_stairs", floor="spruce_planks", base="cobblestone"),
    dict(wall="white_terracotta", corner="acacia_log", roof="acacia_stairs", floor="acacia_planks",
         base="smooth_sandstone"),
    dict(wall="birch_planks", corner="stripped_dark_oak_log", roof="dark_oak_stairs", floor="oak_planks",
         base="stone_bricks"),
    dict(wall="stone_bricks", corner="spruce_log", roof="brick_stairs", floor="spruce_planks", base="stone_bricks"),
]
BEDS = ["white", "red", "light_blue", "yellow", "lime", "orange", "cyan", "pink"]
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
OPPOSITE = {"north": "south", "south": "north", "east": "west", "west": "east"}


def house(b, x0, z0, w, d, style, door_side, n):
    """A house on the plot (x0, z0) w x d: a stone base, walls with log corners, glass windows, a door towards the
    nearest avenue, a pitched roof; inside a bed or two, a workstation, a table, a light."""
    st = STYLES[style]
    x1, z1 = x0 + w - 1, z0 + d - 1
    tall = style == 3 and n % 2 == 0
    h = 7 if tall else 4
    for x in range(x0 - 1, x1 + 2):
        for z in range(z0 - 1, z1 + 2):
            b.set(x, 0, z, S("dirt_path") if x in (x0 - 1, x1 + 1) or z in (z0 - 1, z1 + 1) else S(st["floor"]))
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            corner = x in (x0, x1) and z in (z0, z1)
            for y in range(1, h + 1):
                if corner:
                    b.set(x, y, z, log(st["corner"]))
                elif edge:
                    window = y in (2, 3, 6) and ((x - x0) % 3 == 1 if z in (z0, z1) else (z - z0) % 3 == 1)
                    b.set(x, y, z, S("glass") if window else S(st["base"]) if y == 1 else S(st["wall"]))
                else:
                    b.set(x, y, z, AIR)
            if tall and not edge:
                b.set(x, 4, z, S(st["floor"]))
    ridge = "x" if w >= d else "z"
    gable_roof(b, x0, z0, x1, z1, h + 1, st["roof"], ridge=ridge, gable=S(st["wall"]))
    # The door.
    mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
    dx, dz = {"north": (mx, z0), "south": (mx, z1), "west": (x0, mz), "east": (x1, mz)}[door_side]
    facing = OPPOSITE[door_side]
    door = st["corner"].replace("stripped_", "").replace("_log", "") + "_door"
    if door.startswith("spruce") is False and door not in ("oak_door", "acacia_door", "dark_oak_door", "spruce_door"):
        door = "oak_door"
    b.set(dx, 1, dz, S(door, facing=facing, half="lower", hinge="left", open="false", powered="false"))
    b.set(dx, 2, dz, S(door, facing=facing, half="upper", hinge="left", open="false", powered="false"))
    # Inside, against the wall opposite the door: beds; the workstation and the rest along the sides.
    back = OPPOSITE[door_side]
    colour = BEDS[n % len(BEDS)]
    inner = [(x, z) for x in range(x0 + 1, x1) for z in range(z0 + 1, z1)]
    if back in ("north", "south"):
        bz_head = z0 + 1 if back == "north" else z1 - 1
        bz_foot = bz_head + (1 if back == "north" else -1)
        beds = [x0 + 1, x1 - 1] if w >= 7 else [x0 + 1]
        for bx in beds:
            b.set(bx, 1, bz_foot, S(colour + "_bed", facing=back, occupied="false", part="foot"))
            b.set(bx, 1, bz_head, S(colour + "_bed", facing=back, occupied="false", part="head"))
        free_spots = [(x, z) for (x, z) in inner if z == mz and x not in beds]
    else:
        bx_head = x0 + 1 if back == "west" else x1 - 1
        bx_foot = bx_head + (1 if back == "west" else -1)
        beds = [z0 + 1, z1 - 1] if d >= 7 else [z0 + 1]
        for bz in beds:
            b.set(bx_foot, 1, bz, S(colour + "_bed", facing=back, occupied="false", part="foot"))
            b.set(bx_head, 1, bz, S(colour + "_bed", facing=back, occupied="false", part="head"))
        free_spots = [(x, z) for (x, z) in inner if x == mx and z not in beds]
    station = STATIONS[n % len(STATIONS)](door_side)
    spots = [p for p in inner if p not in ((dx, dz),) and b.get(p[0], 1, p[1]) == AIR
             and abs(p[0] - dx) + abs(p[1] - dz) > 1]
    if spots:
        sx, sz = spots[len(spots) // 2]
        b.set(sx, 1, sz, station)
        rest = [p for p in spots if p != (sx, sz)]
        if rest:
            b.set(rest[0][0], 1, rest[0][1], S("crafting_table"))
        if len(rest) > 2:
            b.set(rest[-1][0], 1, rest[-1][1], lantern())
        if len(rest) > 4 and n % 3 == 0:
            b.chest(rest[2][0], 1, rest[2][1], "sowerhold_house", door_side)
    # Flowers by the door.
    for (fx, fz) in ((dx - 1, dz), (dx + 1, dz)) if door_side in ("north", "south") else ((dx, dz - 1), (dx, dz + 1)):
        ox = {"north": 0, "south": 0, "west": -1, "east": 1}[door_side]
        oz = {"north": -1, "south": 1, "west": 0, "east": 0}[door_side]
        b.set(fx + ox, 1, fz + oz, S(b.rnd.choice(["poppy", "dandelion", "cornflower", "oxeye_daisy"])))


def houses(b):
    n = 0
    plots = []
    # A lattice of plots 12 blocks apart, mirrored about the two avenues so none straddles them.
    starts = list(range(6, 96, 12))
    for sx in (1, -1):
        for sz in (1, -1):
            for ax in starts:
                for az in starts:
                    w = 7 + b.rnd.randint(0, 2)
                    d = 7 + b.rnd.randint(0, 2)
                    px = ax if sx > 0 else -ax - w + 1
                    pz = az if sz > 0 else -az - d + 1
                    if free(px - 1, pz - 1, px + w, pz + d):
                        plots.append((px, pz, w, d))
    for (px, pz, w, d) in plots:
        cx, cz = px + w / 2, pz + d / 2
        # Door towards the nearer avenue.
        if abs(cx) < abs(cz):
            side = "west" if cx > 0 else "east"
        else:
            side = "north" if cz > 0 else "south"
        style = (n * 7 + int(abs(px) + abs(pz))) % len(STYLES)
        house(b, px, pz, w, d, style, side, n)
        n += 1
    return n


def sowerhold():
    b = Build("proxima_b/sowerhold", 4240)
    ground(b)
    avenues(b)
    landing_square(b)
    city_wall(b)
    hull(b)
    market(b)
    fields(b)
    pens(b)
    arboretum(b)
    spire(b)
    count = houses(b)
    # Trees and flowers on the open grass between.
    flowers = ["poppy", "dandelion", "oxeye_daisy", "short_grass", "short_grass", "short_grass"]
    for x in range(-R_WALL + 2, R_WALL - 1):
        for z in range(-R_WALL + 2, R_WALL - 1):
            if b.get(x, 0, z) == S("grass_block", snowy="false") and b.get(x, 1, z) is None \
                    and math.hypot(x, z) < R_WALL - 3:
                r = b.rnd.random()
                if r < 0.004:
                    tree(b, x, z, b.rnd.choice(["oak", "birch"]))
                elif r < 0.12:
                    b.set(x, 1, z, S(b.rnd.choice(flowers)))
    clear_sky(b)
    print("  houses:", count)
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


ALL = [sowerhold, first_pod]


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
        "sowerhold_house": [pool((2, 5), [("minecraft:bread", 6, 1, 4), ("minecraft:apple", 4, 1, 3),
                                          ("minecraft:emerald", 3, 1, 3), ("minecraft:wheat", 4, 2, 8),
                                          ("minecraft:torch", 3, 2, 6), ("minecraft:wooden_hoe", 1, 1, 1),
                                          ("minecraft:white_wool", 2, 1, 3), ("minecraft:carrot", 3, 1, 5)])],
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
