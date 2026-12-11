"""The deep field: four uncharted worlds past Alpha Centauri, one per dimension slot (deep_1..deep_4). Each slot has its
own kind of ground and sky; what the star is called, its class, the world's name, its hazard and how far it is are
drawn from the world seed in game (space/DeepSystems.java), so every save charts a different deep field.

* deep_1, an ember world: red sand and terracotta mesas, black glass spires, ash on the wind;
* deep_2, a tide world: low sand islands in a warm shallow sea of light;
* deep_3, a rust world: dark tuff and iron scree under a dim sky, cratered;
* deep_4, a garden world: moss and nylium under a violet sky, spores in the air.

Built on make_planets.py's builder and make_outer_planets.py's feature helpers.

    python3 tools/worldgen/make_deep.py
"""
import copy
import json

from make_planets import DATA, hills, world
from make_outer_planets import add_to_biome, feature

WORLDS = {
    "deep_1": dict(sky="#c8683a", fog="#b05a30", light="#2a1408", ambient=0.08, timelines="#intersolarsystem:on_mars",
                   terrain=hills(80, 0.5, 0.8), block="minecraft:terracotta",
                   surface=dict(base="minecraft:red_sandstone", top="minecraft:red_sand", alt="minecraft:magma_block",
                                alt_chance=0.015, under="minecraft:red_sandstone", depth=3,
                                patch="minecraft:orange_terracotta", patch_scale=60, patch_cut=0.62,
                                ore="minecraft:gold_ore", ore_chance=60),
                   craters=[], particle=("minecraft:white_ash", 0.004)),
    "deep_2": dict(sky="#5ab8d0", fog="#7ac8d8", light="#0a1c24", ambient=0.1, timelines="#intersolarsystem:on_mars",
                   terrain=hills(64, 0.35, 0.5), block="minecraft:prismarine",
                   surface=dict(base="minecraft:sandstone", top="minecraft:sand", alt="minecraft:sea_lantern",
                                alt_chance=0.004, under="minecraft:sandstone", depth=3,
                                patch="minecraft:dark_prismarine", patch_scale=50, patch_cut=0.66,
                                ore="minecraft:lapis_ore", ore_chance=50),
                   craters=[]),
    "deep_3": dict(sky="#2a1c1c", fog="#3a2424", light="#120808", ambient=0.04, timelines="#intersolarsystem:on_moon",
                   terrain=hills(90, 0.6, 1.0), block="minecraft:deepslate",
                   surface=dict(base="minecraft:tuff", top="minecraft:coarse_dirt", alt="minecraft:raw_iron_block",
                                alt_chance=0.01, under="minecraft:tuff", depth=2, patch="minecraft:brown_terracotta",
                                patch_scale=45, patch_cut=0.64, ore="minecraft:deepslate_iron_ore", ore_chance=30),
                   craters=[("deep_3_crater", 4, 12, 6)]),
    "deep_4": dict(sky="#8a6ad0", fog="#a88ad8", light="#140c20", ambient=0.12, timelines="#intersolarsystem:on_mars",
                   terrain=hills(78, 0.5, 0.7), block="minecraft:stone",
                   surface=dict(base="minecraft:dirt", top="minecraft:moss_block", alt="minecraft:warped_nylium",
                                alt_chance=0.08, under="minecraft:dirt", depth=3, patch="minecraft:crimson_nylium",
                                patch_scale=70, patch_cut=0.7, ore="minecraft:emerald_ore", ore_chance=80),
                   craters=[], particle=("minecraft:spore_blossom_air", 0.003)),
}

TERRAIN = {
    "deep_1": [("deep_1_spires", dict(style="pinnacles", primary="minecraft:red_terracotta",
                                      secondary="minecraft:obsidian", accent="minecraft:crying_obsidian"))],
    "deep_3": [("deep_3_scree", dict(style="dunes", primary="minecraft:tuff", secondary="minecraft:gravel",
                                     accent="minecraft:raw_iron_block", height=88))],
    "deep_4": [("deep_4_ridges", dict(style="canyons", primary="minecraft:stone", secondary="minecraft:moss_block",
                                      accent="minecraft:glow_lichen", height=24))],
}


def main():
    for wid, w in WORLDS.items():
        world(wid, copy.deepcopy(w))
    for wid, features in TERRAIN.items():
        for (name, cfg) in features:
            feature(name, dict(cfg, type="moon_terrain"))
        add_to_biome(wid, 2, [n for (n, _c) in features])
    # The tide world: a warm shallow sea over the low ground.
    path = DATA / "intersolarsystem/worldgen/noise_settings/deep_2.json"
    n = json.loads(path.read_text())
    n["default_fluid"] = "minecraft:water"
    n["sea_level"] = 66
    path.write_text(json.dumps(n, indent=2) + "\n")
    path = DATA / "intersolarsystem/worldgen/biome/deep_2_surface.json"
    biome = json.loads(path.read_text())
    biome["effects"]["water_color"] = "#2ab8c8"
    path.write_text(json.dumps(biome, indent=2) + "\n")
    print("deep worlds written:", ", ".join(WORLDS))


if __name__ == "__main__":
    main()
