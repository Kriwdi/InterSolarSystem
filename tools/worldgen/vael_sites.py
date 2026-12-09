"""The Vael's places (placed by code, space/Worlds.java; their people by vael/UmbraStation.java):

* PROXIMA D, THE FLARE HARVESTER: a landing deck, and beside it a spire forty blocks high with collector petals open
  to the star, catching its flares; the crystal stores, the control pavilion with log 48. An artificer keeps it.
* PROXIMA C, THE LISTENING ARRAY: three great dishes on the frozen plain pointing out of the system, the relay hut
  with log 49 (it gives the course to Umbra), the pearl stores.
* UMBRA, THE HALO STATION: the Vael's home, a disc 150 blocks across in the void round the black hole: the dock in the
  middle, the promenade, the market of kiosks, sixteen suites with habitat consoles, the garden dome (lumen soil,
  glow fronds, a pond, farm plots), the observatory facing the black hole (log 50), railings of glass round the edge.

    python3 tools/worldgen/vael_sites.py
"""
import json
import math
from pathlib import Path

from make_structures import AIR, S, Build
from far_sites import landing_pad
from overhaul import disc
from space_sites import sign

ROOT = Path(__file__).resolve().parents[2]

HULL = S("vael_hull")
PANEL = S("vael_panel")
TRIM = S("vael_trim")
LIGHT = S("vael_light")
FLOOR = S("vael_floor")
GLASS = S("vael_glass")


def pillar(axis="y"):
    return S("vael_pillar", axis=axis)


def door(b, x, z, facing, y=1, name="iron_door"):
    b.set(x, y, z, S(name, facing=facing, half="lower", hinge="left", open="false", powered="false"))
    b.set(x, y + 1, z, S(name, facing=facing, half="upper", hinge="left", open="false", powered="false"))


def air_above(b, r, h, cx=0, cz=0):
    for x in range(int(cx - r), int(cx + r) + 1):
        for z in range(int(cz - r), int(cz + r) + 1):
            if math.hypot(x - cx, z - cz) <= r:
                for y in range(1, h + 1):
                    if (x, y, z) not in b.blocks:
                        b.set(x, y, z, AIR)


def ground_disc(b, r, top, under, depth=4):
    for x in range(-r, r + 1):
        for z in range(-r, r + 1):
            if math.hypot(x, z) <= r:
                b.set(x, 0, z, top)
                for y in range(1, depth + 1):
                    b.set(x, -y, z, under)


def deck(b, cx, cz, r, h=0):
    """An octagonal Vael deck with a glowing rim."""
    for x in range(int(cx - r), int(cx + r) + 1):
        for z in range(int(cz - r), int(cz + r) + 1):
            dx, dz = abs(x - cx), abs(z - cz)
            if max(dx, dz) <= r and dx + dz <= r * 1.4:
                edge = max(dx, dz) >= r - 0.5 or dx + dz >= r * 1.4 - 1
                b.set(x, h, z, TRIM if edge else FLOOR)
                b.set(x, h - 1, z, HULL)


# ---------------------------------------------------------------- Proxima d
def harvester():
    b = Build("proxima_d/vael_harvester", 4801)
    ground_disc(b, 34, S("scorched_regolith"), S("red_basalt"))
    deck(b, 0, 0, 12)
    landing_pad(b, 0, 8)
    # The spire, east of the deck: a ribbed column with glowing rings and petals open at the top.
    sx, sz = 24, 0
    deck(b, sx, sz, 7)
    h = 40
    for y in range(1, h + 1):
        r = 2.2 if y < h - 6 else 1.4
        disc(b, sx, sz, y, r, TRIM if y % 6 == 0 else pillar())
    for k in range(6):
        a = k * math.pi / 3
        for t in range(1, 11):
            x = round(sx + math.cos(a) * t)
            z = round(sz + math.sin(a) * t)
            y = h - 2 + round(t * 0.7)
            b.set(x, y, z, GLASS if t > 2 else PANEL)
            if t % 3 == 0:
                b.set(x, y - 1, z, TRIM)
            # The petal's width.
            for w in (-1, 1):
                px = round(sx + math.cos(a) * t - math.sin(a) * w * (t / 5))
                pz = round(sz + math.sin(a) * t + math.cos(a) * w * (t / 5))
                if (px, y, pz) not in b.blocks:
                    b.set(px, y, pz, GLASS)
    b.set(sx, h + 1, sz, LIGHT)
    # Struts from the deck to the spire.
    for k in range(4):
        a = k * math.pi / 2 + math.pi / 4
        for t in range(3, 8):
            b.set(round(sx + math.cos(a) * t), 1 + (8 - t) * 2 // 2, round(sz + math.sin(a) * t), pillar())
    # The crystal stores: racks of flare crystal.
    for (x, z) in ((18, -10), (20, -10), (22, -10), (18, 10), (20, 10), (22, 10)):
        for y in (1, 2):
            b.set(x, y, z, S("flare_crystal"))
    # The control pavilion west of the deck: glass walls, a terminal, a chest.
    px0, pz0, px1, pz1 = -24, -6, -14, 6
    for x in range(px0, px1 + 1):
        for z in range(pz0, pz1 + 1):
            b.set(x, 0, z, FLOOR)
            edge = x in (px0, px1) or z in (pz0, pz1)
            for y in range(1, 6):
                if edge:
                    corner = x in (px0, px1) and z in (pz0, pz1)
                    b.set(x, y, z, pillar() if corner else GLASS if 1 < y < 5 else HULL)
                else:
                    b.set(x, y, z, AIR)
            b.set(x, 6, z, TRIM if edge else PANEL)
    for y in (1, 2, 3):
        b.set(px1, y, 0, AIR)
    b.set(px0 + 2, 1, 0, S("data_terminal", facing="east", log=48))
    b.chest(px0 + 2, 1, -4, "vael_harvester", "east")
    b.set(px0 + 2, 1, 4, S("flare_crystal"))
    b.set((px0 + px1) // 2, 5, 0, LIGHT)
    sign(b, px1 + 2, 1, 3, ["FLARE HARVESTER", "the Vael catch", "the star's", "flares here"], facing="east")
    air_above(b, 34, 52)
    return b


# ---------------------------------------------------------------- Proxima c
def array():
    b = Build("proxima_c/vael_array", 4802)
    ground_disc(b, 40, S("ochre_sand"), S("rust_permafrost"))
    deck(b, 0, 0, 12)
    landing_pad(b, 0, 8)
    # Three dishes in a row north of the deck, each on a pillar, tilted up towards the north (out of the system).
    for (cx, cz) in ((-22, -24), (0, -28), (22, -24)):
        for y in range(1, 9):
            b.set(cx, y, cz, pillar())
        b.set(cx, 9, cz, TRIM)
        r = 8
        tilt = 0.55
        for dx in range(-r, r + 1):
            for dz in range(-r, r + 1):
                d = math.hypot(dx, dz)
                if d > r + 0.3:
                    continue
                # A bowl tilted about x: the rim rises to the north.
                y = 10 + round(d * d / 18 - dz * tilt)
                b.set(cx + dx, y, cz + dz, PANEL if d > r - 1.2 else HULL)
        for y in range(10, 20):
            b.set(cx, y, cz + round((y - 10) * 0.6) - 3, pillar())
        b.set(cx, 20, cz - 9, LIGHT)
    # The relay hut south of the deck.
    hx0, hz0, hx1, hz1 = -5, 16, 5, 24
    for x in range(hx0, hx1 + 1):
        for z in range(hz0, hz1 + 1):
            b.set(x, 0, z, FLOOR)
            edge = x in (hx0, hx1) or z in (hz0, hz1)
            for y in range(1, 5):
                b.set(x, y, z, (GLASS if y in (2, 3) and x % 3 == 0 else HULL) if edge else AIR)
            b.set(x, 5, z, TRIM if edge else PANEL)
    for y in (1, 2, 3):
        b.set(0, y, hz0, AIR)
    b.set(0, 1, hz1 - 1, S("data_terminal", facing="north", log=49))
    b.chest(-3, 1, hz1 - 1, "vael_array", "north")
    for x in (2, 3):
        b.set(x, 1, hz1 - 1, S("cryo_pearl_ice"))
    b.set(0, 4, (hz0 + hz1) // 2, LIGHT)
    sign(b, 3, 1, hz0 - 2, ["LISTENING ARRAY", "it points out", "of the system", "to the dark"], facing="north")
    air_above(b, 40, 30)
    return b


# ---------------------------------------------------------------- Umbra: the Halo station
R = 118         # the deck's radius
R_DOCK = 15
R_PROM = (20, 25)
SUITES_R = (44, 58)
OBS_Z = -66     # the observatory at the north edge (the black hole is in the northern sky)


def halo_station():
    b = Build("umbra/halo_station", 4803)
    # The deck: a disc, the hull under it tapering to a keel, a glass railing round the edge.
    for x in range(-R - 1, R + 2):
        for z in range(-R - 1, R + 2):
            d = math.hypot(x, z)
            if d > R + 0.5:
                continue
            b.set(x, 0, z, FLOOR)
            depth = 2 + int(max(0, (R - d)) / 9)
            for y in range(1, depth + 1):
                b.set(x, -y, z, HULL if (y < depth or (x + z) % 7) else TRIM)
            if d > R - 1.2:
                # The rim opens onto the city's streets (UmbraCityFeature); railings only over the Reach, the open
                # wedge north towards the black hole.
                b.set(x, 0, z, TRIM)
                if z < 0 and abs(x) < -z * 0.26 + 30:
                    b.set(x, 1, z, GLASS)
                    b.set(x, 2, z, GLASS)
    # Light lines in the floor: spokes and rings.
    for a in range(0, 360, 30):
        for t in range(R_DOCK + 1, R - 2):
            x, z = round(math.cos(math.radians(a)) * t), round(math.sin(math.radians(a)) * t)
            if t % 6 == 0:
                b.set(x, 0, z, LIGHT)
    for rr in (R_DOCK, R_PROM[0], R_PROM[1], SUITES_R[0] - 4, 74, R - 6):
        for a in range(0, 720):
            x, z = round(math.cos(math.radians(a / 2)) * rr), round(math.sin(math.radians(a / 2)) * rr)
            b.set(x, 0, z, TRIM)
    # The dock: the pad, four pylons with lights.
    landing_pad(b, 0, 9)
    for (x, z) in ((12, 12), (-12, 12), (12, -12), (-12, -12)):
        for y in range(1, 7):
            b.set(x, y, z, pillar() if y < 6 else LIGHT)
    sign(b, 4, 1, R_DOCK + 2, ["HALO STATION", "Umbra", "the Vael", "welcome you"], facing="south")
    market(b)
    suites(b)
    garden(b)
    observatory(b)
    towers(b)
    collector(b)
    # Benches and planters round the promenade.
    for a in range(15, 360, 30):
        x, z = round(math.cos(math.radians(a)) * 22.5), round(math.sin(math.radians(a)) * 22.5)
        if b.get(x, 1, z) is None:
            b.set(x, 1, z, S("lumen_moss"))
            b.set(x, 2, z, S("glow_frond"))
    # Clear air over the whole deck, so placing this over the old, smaller station sweeps its railing away.
    air_above(b, R + 1, 8)
    return b


TOWER_R = 96
COLLECTOR_Z = -R - 96    # the collector ring's centre, out over the void towards the black hole
COLLECTOR_Y = 34
COLLECTOR_RING = 38


def tower_spots():
    """The residential towers round the outer deck, none in the north where the collector's boom leaves."""
    spots = []
    for i in range(12):
        a = math.radians(i * 30 + 15)
        x, z = round(math.cos(a) * TOWER_R), round(math.sin(a) * TOWER_R)
        if z < -60 and abs(x) < 40:
            continue
        spots.append((i, x, z))
    return spots


def towers(b):
    """The outer ring of the deck: Vael towers, octagonal, glass bands every floor, lit crowns, a lobby door facing
    the centre; between them lumen-moss parks."""
    for (i, cx, cz) in tower_spots():
        r = 6
        h = 30 + (i * 7) % 4 * 8
        for x in range(cx - r, cx + r + 1):
            for z in range(cz - r, cz + r + 1):
                dx, dz = abs(x - cx), abs(z - cz)
                if dx + dz > r * 1.45:
                    continue
                edge = max(dx, dz) == r or dx + dz > r * 1.45 - 1
                b.set(x, 0, z, FLOOR)
                for y in range(1, h + 1):
                    floor = y % 5 == 0
                    if edge:
                        b.set(x, y, z, GLASS if y % 5 in (2, 3) else TRIM if floor else PANEL)
                    else:
                        b.set(x, y, z, FLOOR if floor else AIR)
                b.set(x, h + 1, z, TRIM if edge else HULL)
            # The crown: a lit rim and a spire.
        for y in range(h + 2, h + 10):
            b.set(cx, y, cz, pillar() if y < h + 9 else LIGHT)
        for (dx, dz) in ((r, 0), (-r, 0), (0, r), (0, -r)):
            b.set(cx + dx, h + 2, cz + dz, LIGHT)
        # Each floor: a light, a ladder shaft in the middle.
        for y in range(1, h + 1):
            b.set(cx, y, cz, S("ladder", facing="north", waterlogged="false") if y % 5 else AIR)
            b.set(cx, y, cz + 1, HULL)
        for y in range(4, h, 5):
            b.set(cx + 3, y, cz - 2, LIGHT)
        # The lobby door, towards the station's centre.
        d = math.hypot(cx, cz)
        ux, uz = -cx / d, -cz / d
        if abs(ux) > abs(uz):
            dxs, dzs, f = (-r if ux < 0 else r), 0, "west" if ux < 0 else "east"
        else:
            dxs, dzs, f = 0, (-r if uz < 0 else r), "north" if uz < 0 else "south"
        for y in (1, 2, 3):
            for w in (-1, 0, 1):
                b.set(cx + dxs + (w if dzs else 0), y, cz + dzs + (w if dxs else 0), AIR)
        # A park beside it: moss and fronds round a light.
        px, pz = round(cx * 0.82), round(cz * 0.82)
        for x in range(px - 4, px + 5):
            for z in range(pz - 4, pz + 5):
                if math.hypot(x - px, z - pz) <= 4.2 and b.get(x, 1, z) is None:
                    b.set(x, 0, z, S("lumen_moss"))
                    if (x + z) % 3 == 0:
                        b.set(x, 1, z, S("glow_frond"))
        b.set(px, 1, pz, pillar())
        b.set(px, 2, pz, LIGHT)


def collector(b):
    """What the Vael live on: a boom ninety blocks long from the north edge out towards the black hole, carrying
    glowing conduits back to the power hall, and at its end the collector, a ring as tall as the towers standing
    facing Umbra with a lens of glass in its heart, catching what the accretion disc throws off."""
    zr = COLLECTOR_Z
    # The power hall at the north edge, where the conduits come aboard.
    x0, x1, z0, z1 = -9, 9, -R + 3, -R + 17
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            b.set(x, 0, z, FLOOR)
            for y in range(1, 9):
                b.set(x, y, z, (GLASS if y in (3, 4, 5) and (x + z) % 3 else PANEL) if edge else AIR)
            b.set(x, 9, z, TRIM if edge else GLASS)
    for x in (-5, 0, 5):
        for y in range(1, 8):
            b.set(x, y, (z0 + z1) // 2, S("flare_crystal") if y % 2 else LIGHT)
    for x in (-1, 0, 1):
        for y in (1, 2, 3):
            b.set(x, y, z1, AIR)
            b.set(x, y, z0, AIR)
    sign(b, 3, 1, z1 + 2, ["POWER HALL", "the collector", "feeds the station"], facing="south")
    # The boom: a bridge five wide with glass rails and a conduit down its middle, trusses underneath.
    z_end = zr + COLLECTOR_RING - 2
    for z in range(z_end, -R + 3):
        for x in range(-3, 4):
            b.set(x, 0, z, TRIM if abs(x) == 3 else (LIGHT if x == 0 and z % 4 == 0 else FLOOR))
            b.set(x, -1, z, HULL)
        for x in (-3, 3):
            b.set(x, 1, z, GLASS)
        if z % 8 == 0:
            for t in range(1, 6):
                b.set(-3 + t // 3, -1 - t, z, TRIM)
                b.set(3 - t // 3, -1 - t, z, TRIM)
            b.set(0, -6, z, HULL)
            for x in (-2, -1, 0, 1, 2):
                b.set(x, -6, z, HULL)
    # The ring, standing in the x-y plane, its face to the black hole in the north.
    ring = COLLECTOR_RING
    for x in range(-ring - 3, ring + 4):
        for y in range(COLLECTOR_Y - ring - 3, COLLECTOR_Y + ring + 4):
            d = math.hypot(x, y - COLLECTOR_Y)
            if abs(d - ring) <= 2.6:
                for dz in range(-3, 4):
                    outer = abs(d - ring) > 1.6 or abs(dz) == 3
                    a = math.atan2(y - COLLECTOR_Y, x)
                    stud = outer and abs(dz) == 3 and int(math.degrees(a) + 360) % 15 < 3
                    b.set(x, y, zr + dz, LIGHT if stud else TRIM if outer else HULL)
            elif d < ring - 2.6:
                # Four diagonal spokes to the lens (the view straight through the ring stays clear).
                a = math.degrees(math.atan2(y - COLLECTOR_Y, x)) % 90
                if abs(a - 45) < 4 and d > 7:
                    b.set(x, y, zr, S("flare_crystal"))
                elif d <= 7:
                    b.set(x, y, zr, GLASS if d > 5.5 else LIGHT if d < 2.5 else S("flare_crystal"))
    # Where the boom meets the ring's foot: a platform to stand on and look at Umbra.
    fy = COLLECTOR_Y - ring - 3
    for x in range(-6, 7):
        for z in range(zr - 4, zr + 5):
            b.set(x, 0, z, FLOOR if abs(x) < 6 and abs(z - zr) < 4 else TRIM)
    for y in range(fy, 0):
        b.set(0, y, zr + 4, pillar())
    sign(b, 4, 1, zr + 5, ["THE COLLECTOR", "it drinks the light", "falling into Umbra"], facing="south")


def kiosk(b, cx, cz, facing, goods):
    """A market kiosk: a counter of panels, four pillars, a glass canopy, a light, goods on the counter."""
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            b.set(cx + dx, 0, cz + dz, PANEL)
            b.set(cx + dx, 5, cz + dz, GLASS if max(abs(dx), abs(dz)) < 2 else TRIM)
    for (dx, dz) in ((-2, -2), (2, -2), (-2, 2), (2, 2)):
        for y in range(1, 5):
            b.set(cx + dx, y, cz + dz, pillar())
    ox, oz = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}[facing]
    for w in (-1, 0, 1):
        b.set(cx + ox * 2 + (w if oz else 0), 1, cz + oz * 2 + (w if ox else 0), PANEL)
    for i, g in enumerate(goods[:2]):
        w = -1 + 2 * i
        x = cx + ox * 2 + (w if oz else 0)
        z = cz + oz * 2 + (w if ox else 0)
        b.set(x, 2, z, g)
    b.set(cx, 4, cz, LIGHT)


def market(b):
    """East of the dock: two rows of kiosks facing a walk, between the promenade and the suites."""
    goods = [[S("glow_frond"), S("lumen_moss")], [S("flare_crystal"), S("cryo_pearl_ice")],
             [S("bookshelf"), S("lectern", facing="west", has_book="false", powered="false")],
             [S("vael_light"), S("vael_trim")], [S("habitat_console", facing="west", claimed="false"), PANEL]]
    i = 0
    for x in range(30, 66, 8):
        for (z, f) in ((-8, "south"), (8, "north")):
            if math.hypot(x, z) < R - 8:
                kiosk(b, x, z, f, goods[i % len(goods)])
                i += 1
    sign(b, 28, 1, 0, ["MARKET", "trade in", "graviton chips"], facing="west")


def suite(b, x0, z0, door_side, n):
    """A suite 7 x 9: hull walls, a glass window at the back, an iron door with the habitat console beside it, a bed,
    a chest, a barrel, a crafting table, a planter, lights."""
    x1, z1 = x0 + 6, z0 + 8
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            b.set(x, 0, z, FLOOR)
            for y in range(1, 5):
                b.set(x, y, z, (HULL if y in (1, 4) else PANEL) if edge else AIR)
            b.set(x, 5, z, TRIM if edge else HULL)
    mx = (x0 + x1) // 2
    front_z, back_z = (z0, z1) if door_side == "north" else (z1, z0)
    inward = 1 if door_side == "north" else -1
    facing_out = door_side
    door(b, mx, front_z, "south" if door_side == "north" else "north")
    # A button inside, by the door, to let yourself out.
    b.set(mx + 1, 2, front_z + inward, S("stone_button", face="wall", facing="south" if inward > 0 else "north",
                                         powered="false"))
    # The console beside the door, outside, facing out.
    b.set(mx + 2, 2, front_z - inward, S("habitat_console", facing=facing_out, claimed="false"))
    for x in range(x0 + 2, x1 - 1):
        b.set(x, 2, back_z, GLASS)
        b.set(x, 3, back_z, GLASS)
    bed_c = ["light_blue", "cyan", "purple", "white", "magenta", "blue"][n % 6]
    head_z = back_z - inward
    b.set(x0 + 1, 1, head_z, S(bed_c + "_bed", facing="south" if inward < 0 else "north", occupied="false",
                               part="head"))
    b.set(x0 + 1, 1, head_z - inward, S(bed_c + "_bed", facing="south" if inward < 0 else "north",
                                        occupied="false", part="foot"))
    b.chest(x1 - 1, 1, head_z, "vael_suite", "west")
    b.set(x1 - 1, 1, head_z - inward, S("barrel", facing="up", open="false"))
    b.set(x1 - 1, 1, front_z + inward * 2, S("crafting_table"))
    b.set(x0 + 1, 1, front_z + inward * 2, S("lumen_soil"))
    b.set(x0 + 1, 2, front_z + inward * 2, S("glow_frond"))
    b.set(mx, 4, (z0 + z1) // 2, LIGHT)


def suites(b):
    """Sixteen suites in two arcs, north-west and south-west... laid on a grid of the arc's bounding rows."""
    n = 0
    for (row_z, door_side) in ((-50, "south"), (42, "north")):
        for x in range(-40, 33, 10):
            z0 = row_z
            corners = [(x, z0), (x + 6, z0), (x, z0 + 8), (x + 6, z0 + 8)]
            if all(math.hypot(cx, cz) < R - 5 for (cx, cz) in corners) and not (-4 <= x <= 4 and row_z < 0):
                suite(b, x, z0, door_side, n)
                n += 1
    sign(b, -2, 1, -38, ["SUITES", "a habitat key", "from the concierge", "makes one yours"], facing="south")
    sign(b, -2, 1, 38, ["SUITES", "a habitat key", "from the concierge", "makes one yours"], facing="north")
    return n


def garden(b):
    """West of the dock: a glass dome over lumen soil and moss, glow fronds, a pond, lumen-lit farm plots."""
    cx, cz, r = -46, 0, 15
    for x in range(cx - r, cx + r + 1):
        for z in range(cz - r, cz + r + 1):
            d = math.hypot(x - cx, z - cz)
            if d > r + 0.3:
                continue
            b.set(x, 0, z, S("lumen_moss") if d < r - 1 else TRIM)
            b.set(x, -1, z, S("lumen_soil"))
            for y in range(1, r + 1):
                sphere = math.sqrt(max(0, r * r - d * d))
                if abs(y - sphere) < 0.8 and y >= 1:
                    b.set(x, y, z, GLASS if (x + z + y) % 9 else TRIM)
                elif y < sphere:
                    b.set(x, y, z, AIR)
    # Doors in the dome east and west.
    for (dx, dz) in ((r, 0), (-r, 0)):
        for y in (1, 2, 3):
            for w in (-1, 0, 1):
                b.set(cx + dx, y, cz + dz + w, AIR)
                b.set(cx + dx - (1 if dx > 0 else -1), y, cz + dz + w, AIR)
    # The pond.
    for x in range(cx - 4, cx + 5):
        for z in range(cz - 3, cz + 4):
            if ((x - cx) / 4.5) ** 2 + ((z - cz) / 3.5) ** 2 <= 1:
                b.set(x, 0, z, S("water", level="0"))
                b.set(x, -1, z, S("lumen_soil"))
    # Farm plots with water channels, north and south in the dome, lit from above.
    for (zz0, zz1) in ((-11, -6), (6, 11)):
        for x in range(cx - 7, cx + 8):
            for z in range(zz0, zz1 + 1):
                b.set(x, 0, z, S("water", level="0") if x == cx else S("farmland", moisture="7"))
                if x != cx:
                    b.set(x, 1, z, S(["wheat", "carrots", "potatoes"][(x + z) % 3], age="7"))
    for (x, z) in ((cx - 6, -8), (cx + 6, 8), (cx - 6, 8), (cx + 6, -8)):
        b.set(x, 7, z, LIGHT)
    # Glow fronds and flowering azalea bushes on the moss.
    for x in range(cx - r + 2, cx + r - 1):
        for z in range(cz - r + 2, cz + r - 1):
            if b.get(x, 0, z) == S("lumen_moss") and b.get(x, 1, z) in (None, AIR) and (x * 7 + z * 3) % 5 == 0:
                b.set(x, 1, z, S("glow_frond") if (x + z) % 4 else S("flowering_azalea_leaves", persistent="true",
                                                                       distance="7", waterlogged="false"))
    sign(b, cx + r + 2, 1, 2, ["GARDEN DOME", "lumen fruit", "and glow fronds"], facing="east")


def observatory(b):
    """At the north edge, facing the black hole: a glass hall with benches, a telescope, and the Vael's own story
    (log 50)."""
    x0, x1, z0, z1 = -12, 12, OBS_Z - 4, OBS_Z + 8
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if math.hypot(x, z) > R - 1:
                continue
            edge = x in (x0, x1) or z in (z0, z1)
            b.set(x, 0, z, FLOOR)
            for y in range(1, 8):
                if edge:
                    b.set(x, y, z, GLASS if z == z0 or y > 1 else HULL)
                else:
                    b.set(x, y, z, AIR)
            b.set(x, 8, z, GLASS if not edge else TRIM)
    for x in (-1, 0, 1):
        for y in (1, 2, 3):
            b.set(x, y, z1, AIR)
    for x in range(-8, 9, 2):
        b.set(x, 1, OBS_Z + 2, S("quartz_stairs", facing="south", half="bottom", shape="straight",
                                 waterlogged="false"))
    # The telescope: a pillar and a tilted tube of panels.
    b.set(9, 1, OBS_Z, pillar())
    for t in range(4):
        b.set(9, 2 + t, OBS_Z - t, PANEL)
    b.set(-9, 1, OBS_Z + 5, S("data_terminal", facing="east", log=50))
    b.chest(-9, 1, OBS_Z + 3, "vael_observatory", "east")
    b.set(0, 7, OBS_Z + 3, LIGHT)
    sign(b, 3, 1, z1 + 2, ["OBSERVATORY", "look at Umbra"], facing="south")


ALL = [harvester, array, halo_station]


def pool(rolls, entries):
    return {"rolls": {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]},
            "entries": [{"type": "minecraft:item", "name": (i if ":" in i else "intersolarsystem:" + i), "weight": w,
                         "functions": [{"function": "minecraft:set_count",
                                        "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
                        for (i, w, lo, hi) in entries]}


def loot_tables():
    tables = {
        "vael_harvester": [pool((3, 6), [("flare_shard", 6, 2, 8), ("graviton_chip", 4, 1, 3),
                                         ("flare_crystal", 2, 1, 2), ("lumen_fruit", 3, 1, 3)])],
        "vael_array": [pool((3, 6), [("cryo_pearl", 6, 1, 4), ("graviton_chip", 4, 1, 3),
                                     ("cryo_pearl_ice", 2, 1, 2), ("lumen_fruit", 3, 1, 3)])],
        "vael_suite": [pool((1, 3), [("lumen_fruit", 5, 1, 4), ("graviton_chip", 2, 1, 2),
                                     ("glow_frond", 3, 1, 2), ("minecraft:book", 2, 1, 1)])],
        "vael_observatory": [pool((3, 5), [("graviton_chip", 5, 2, 5), ("singularity_lens", 1, 1, 1),
                                           ("lumen_fruit", 3, 1, 3), ("minecraft:spyglass", 2, 1, 1)])],
        # The city (worldgen/UmbraCityFeature.java): every room has something in it.
        "umbra_apartment": [pool((2, 5), [("lumen_fruit", 6, 1, 4), ("glow_frond", 3, 1, 3),
                                          ("graviton_chip", 2, 1, 2), ("minecraft:book", 3, 1, 2),
                                          ("clean_water_canister", 3, 1, 2), ("minecraft:white_wool", 2, 1, 3),
                                          ("minecraft:candle", 2, 1, 3), ("minecraft:paper", 2, 2, 6)])],
        "umbra_office": [pool((2, 5), [("minecraft:paper", 6, 2, 8), ("minecraft:book", 4, 1, 3),
                                       ("minecraft:writable_book", 2, 1, 1), ("data_tape", 3, 1, 2),
                                       ("salvaged_circuit", 3, 1, 2), ("graviton_chip", 3, 1, 3),
                                       ("minecraft:map", 1, 1, 1), ("battery_cell", 1, 1, 1)])],
        "umbra_lab": [pool((2, 5), [("minecraft:glass_bottle", 5, 1, 4), ("biosample", 3, 1, 2),
                                    ("flare_shard", 4, 1, 4), ("cryo_pearl", 3, 1, 2),
                                    ("minecraft:redstone", 3, 2, 6), ("minecraft:glowstone_dust", 3, 2, 6),
                                    ("sealant", 2, 1, 1), ("air_filter", 2, 1, 1), ("singularity_lens", 1, 1, 1)])],
        "umbra_storage": [pool((3, 6), [("lumen_fruit", 5, 2, 8), ("titanium_plate", 3, 1, 3),
                                        ("aluminium_ingot", 3, 1, 4), ("minecraft:iron_ingot", 4, 2, 6),
                                        ("oxygen_canister", 3, 1, 2), ("clean_water_canister", 3, 1, 3),
                                        ("scrap_metal", 4, 2, 6), ("salvaged_wiring", 3, 1, 4),
                                        ("iridium_ingot", 1, 1, 2)])],
        "umbra_datacentre": [pool((2, 5), [("salvaged_circuit", 6, 1, 4), ("salvaged_wiring", 5, 2, 6),
                                           ("data_tape", 4, 1, 3), ("battery_cell", 3, 1, 2),
                                           ("graviton_chip", 3, 1, 3), ("rare_earth_magnet", 2, 1, 2),
                                           ("multitool", 1, 1, 1)])],
        "umbra_market": [pool((3, 6), [("lumen_fruit", 6, 2, 8), ("glow_frond", 4, 1, 4),
                                       ("flare_shard", 4, 1, 5), ("cryo_pearl", 3, 1, 3),
                                       ("graviton_chip", 4, 1, 4), ("minecraft:emerald", 2, 1, 3),
                                       ("minecraft:amethyst_shard", 2, 1, 4), ("minecraft:honey_bottle", 2, 1, 2)])],
        "umbra_hangar": [pool((3, 6), [("refined_fuel", 5, 1, 4), ("oxygen_canister", 4, 1, 3),
                                       ("repair_kit", 2, 1, 1), ("sealant", 3, 1, 2), ("titanium_plate", 3, 1, 3),
                                       ("safety_tether", 1, 1, 1), ("scrap_metal", 4, 2, 6),
                                       ("fire_extinguisher", 2, 1, 1)])],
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
