"""Furnishing for structures that were built as shells: bases, stations, labs and depots where people lived and
worked, whose rooms have no reason to stand empty.

Build.save() calls furnish() for every structure named in FURNISH. Rooms are found from the template itself: a floor
block with air set explicitly above it (rooms are cleared, the outdoors is left unset), a roof over it within eight
blocks, and a wall beside it. Furniture goes only against walls, facing into the room, and only where the room is at
least three blocks deep there, never within two blocks of a door, ladder or hatch, so corridors and doorways stay
clear. Each structure has a theme (what stands in its rooms) and a loot table for its chests; nearly half the wall cells
get something, and there is a chest for every thirty.
"""
import random

from make_structures import AIR, S

# structure: (theme, loot table)
FURNISH = {
    "callisto/hope_base": ("base", "hope_depot"),
    "callisto/fuel_depot": ("depot", "hope_depot"),
    "ceres/occator_station": ("base", "far_station"),
    "charon/relay_station": ("base", "far_station"),
    "enceladus/baghdad_lab": ("lab", "bio_lab"),
    "enceladus/ocean_borehole": ("lab", "bio_lab"),
    "europa/drill_station": ("base", "far_station"),
    "ganymede/uruk_camp": ("base", "far_station"),
    "io/volcano_observatory": ("lab", "research_station"),
    "jupiter/aerostat": ("base", "far_station"),
    "kuiper/arrokoth_watch": ("base", "kuiper_depot"),
    "mars/ark2_colony": ("base", "colony"),
    "mercury/sunshade_base": ("base", "far_station"),
    "miranda/rupes_camp": ("base", "far_station"),
    "moon/ark1_colony": ("base", "lunar_base"),
    "nameless/survey_rig": ("base", "far_station"),
    "neptune/le_verrier_aerostat": ("base", "far_station"),
    "saturn/kronos_aerostat": ("base", "far_station"),
    "uranus/meridian_aerostat": ("base", "far_station"),
    "oort/seedship_beacon": ("lab", "seedship_cache"),
    "pluto/tombaugh_depot": ("depot", "kuiper_depot"),
    "rings/daphnis_depot": ("depot", "deuterium_cache"),
    "titania/messina_station": ("base", "far_station"),
    "triton/hili_outpost": ("base", "far_station"),
    "triton/geyser_field_camp": ("base", "far_station"),
    "venus/cloud_city": ("base", "aphrodite"),
    "belt/mining_outpost": ("depot", "ore_mill"),
    "titan/selk_habitat": ("base", "far_station"),
    "titan/kraken_harbour": ("depot", "far_station"),
    "titan/sotra_vent": ("lab", "bio_lab"),
    "dam": ("depot", "industrial"),
    "terraformer": ("lab", "industrial"),
    "proxima_c/vael_array": ("vael", "vael_array"),
    "proxima_d/vael_harvester": ("vael", "vael_harvester"),
}

THEMES = {
    "base": ["locker", "locker", "bunk_bed", "filing_cabinet", "radio_set", "crafting_table", "furnace", "barrel",
             "shipping_crate", "potted", "office_desk", "medical_cabinet", "vending_machine", "lab_bench"],
    "lab": ["lab_bench", "lab_bench", "fume_hood", "specimen_tank", "filing_cabinet", "server_rack", "barrel",
            "brewing_stand", "cauldron", "locker", "potted"],
    "depot": ["shipping_crate", "shipping_crate", "barrel", "barrel", "locker", "battery_bank", "power_cabinet",
              "filing_cabinet", "crafting_table"],
    "vael": ["vael_bench", "barrel", "bookshelf", "potted", "lectern", "flare_crystal", "glow_frond"],
}
FACING_BLOCKS = {"locker", "bunk_bed", "filing_cabinet", "radio_set", "office_desk", "medical_cabinet",
                 "vending_machine", "lab_bench", "fume_hood", "specimen_tank", "server_rack", "battery_bank",
                 "power_cabinet", "furnace", "lectern"}
POTS = ["potted_fern", "potted_cactus", "potted_azalea_bush", "potted_flowering_azalea_bush", "potted_bamboo"]
STEP = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
OPP = {"north": "south", "south": "north", "west": "east", "east": "west"}
PASSAGE = ("door", "ladder", "trapdoor", "hatch", "airlock", "gate", "lift", "scaffolding")


def _solid(st):
    """Something that closes a room (glass and panes count: domes and windows are walls and roofs too)."""
    if st is None or st == AIR:
        return False
    n = st[0]
    return not any(k in n for k in ("torch", "lantern", "carpet", "button", "sign", "rail", "chain", "plate",
                                     "flower", "potted", "water", "lava", "air", "skeleton", "light", "frond"))


def _block(name, facing):
    if name == "potted":
        return None
    if name == "vael_bench":
        return S("vael_panel")
    if name in ("barrel",):
        return S("barrel", facing="up", open="false")
    if name == "brewing_stand":
        return S("brewing_stand", has_bottle_0="false", has_bottle_1="false", has_bottle_2="false")
    if name == "cauldron":
        return S("cauldron")
    if name == "lectern":
        return S("lectern", facing=facing, has_book="false", powered="false")
    if name == "furnace":
        return S("furnace", facing=facing, lit="false")
    if name == "glow_frond":
        return S("glow_frond")
    if name in FACING_BLOCKS:
        return S(name, facing=facing)
    return S(name)


def furnish(b, name):
    theme, loot = FURNISH[name]
    rnd = random.Random("furnish:" + name)
    blocks = b.blocks
    near_passage = set()
    for (x, y, z), st in blocks.items():
        if st and any(k in st[0] for k in PASSAGE):
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    for dy in (-1, 0, 1):
                        near_passage.add((x + dx, y + dy, z + dz))
    spots = []
    for (x, y, z), st in list(blocks.items()):
        if not _solid(st):
            continue
        p1 = (x, y + 1, z)
        if blocks.get(p1) != AIR or blocks.get((x, y + 2, z)) != AIR or p1 in near_passage:
            continue
        if not any(_solid(blocks.get((x, y + k, z))) for k in range(3, 24)):
            continue
        for side, (dx, dz) in STEP.items():
            wall = blocks.get((x + dx, y + 1, z + dz))
            if not _solid(wall):
                continue
            # Room depth: two more open cells away from the wall.
            ox, oz = -dx, -dz
            if all(blocks.get((x + ox * k, y + 1, z + oz * k)) == AIR
                   and _solid(blocks.get((x + ox * k, y, z + oz * k))) for k in (1, 2)):
                spots.append((x, y + 1, z, OPP[side]))
            break
    rnd.shuffle(spots)
    taken = set()
    chests = max(2, len(spots) // 30)
    placed = 0
    want = int(len(spots) * 0.45)
    for (x, y, z, facing) in spots:
        if placed >= want:
            break
        if (x, y, z) in taken or sum((x + dx, y, z + dz) in taken for dx in (-1, 0, 1) for dz in (-1, 0, 1)) >= 2:
            continue
        if chests > 0:
            b.chest(x, y, z, loot, facing)
            chests -= 1
        else:
            kind = rnd.choice(THEMES[theme])
            st = _block(kind, facing)
            if st is None:
                st = S(rnd.choice(POTS))
            b.set(x, y, z, st)
        taken.add((x, y, z))
        placed += 1
    return placed
