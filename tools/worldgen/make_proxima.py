"""The worlds of the Proxima Centauri system, on top of make_planets.py's builder (worlds) and make_outer_planets.py's
feature helpers:

* Proxima b (the Seed Sower's world): the full Minecraft overworld generator with its own biomes, villages and
  animals, under a red dwarf; written here by hand (vanilla noise settings and biome source, an overworld-like type);
* Proxima d: small and close to the star, airless and flare-scorched: rust dust and red basalt, rifts, dune fields,
  black-red glass where flares melted the ground;
* Proxima c: a frozen super-Earth far out, heavy, under a thin dusky sky: rust permafrost, ochre dunes, a great
  escarpment, glaciers with carbon dioxide frost.

No people of Earth ever stood on c or d; the Vael keep an outpost on each (proxima_sites.py). Flare crystal
crops out on d, cryo pearl ice on c: the Vael buy both. Sizes: b and c are larger than any world so far (the world border), d smaller.

    python3 tools/worldgen/make_proxima.py
"""
import copy
import json

from make_planets import DATA, NS, hills, world, write
from make_outer_planets import add_to_biome, feature

TERRAIN = {
    "proxima_d": [("proxima_d_rifts", dict(style="canyons", primary="red_basalt", secondary="flare_glass",
                                           accent="red_basalt", centre_z=-90, height=34)),
                  ("proxima_d_dunes", dict(style="dunes", primary="scorched_regolith", secondary="iron_oxide_dust",
                                           accent="iron_oxide_dust", height=60))],
    "proxima_c": [("proxima_c_dunes", dict(style="dunes", primary="rust_permafrost", secondary="ochre_sand",
                                           accent="ochre_sand", height=60)),
                  ("proxima_c_scarp", dict(style="escarpment", primary="rust_permafrost", secondary="rust_permafrost",
                                           accent="red_basalt", centre_x=260, size=900, height=60)),
                  ("proxima_c_glaciers", dict(style="ice_mountains", primary="deep_glacier_ice",
                                              secondary="deep_glacier_ice", accent="carbon_dioxide_frost",
                                              centre_x=-700, centre_z=-500, size=520, height=90))],
}

WORLDS = {
    "proxima_d": dict(sky="#000000", fog="#000000", light="#140806", ambient=0.04, timelines="#intersolarsystem:on_moon",
                      terrain=hills(76, 0.55, 0.6), block="red_basalt",
                      surface=dict(base="red_basalt", top="scorched_regolith", alt="flare_glass", alt_chance=0.02,
                                   under="scorched_regolith", depth=3, ore="nickel_iron_ore", ore_chance=70,
                                   patch="flare_crystal", patch_scale=20, patch_cut=0.86),
                      craters=[("proxima_d_crater", 4, 8, 4)]),
    "proxima_c": dict(sky="#4a2c30", fog="#5a3a3a", light="#120a0a", ambient=0.05,
                      timelines="#intersolarsystem:on_mars", terrain=hills(80, 0.65, 0.7), block="rust_permafrost",
                      surface=dict(base="rust_permafrost", top="ochre_sand", alt="rust_permafrost", alt_chance=0.1,
                                   under="rust_permafrost", depth=3, ore="deep_glacier_ice", ore_chance=40,
                                   cap="carbon_dioxide_frost", cap_from=2600,
                                   patch="cryo_pearl_ice", patch_scale=22, patch_cut=0.87),
                      craters=[("proxima_c_crater", 3, 6, 2)], particle=("minecraft:white_ash", 0.002)),
}


def proxima_b():
    """The living world: the vanilla overworld generator (terrain, biomes, villages, animals) under a red dwarf, its
    light warmer, its day as on Earth (the Seed Sower's people keep Earth's clock)."""
    t = json.loads((DATA / "intersolarsystem/dimension_type/mars.json").read_text())
    t.update({"height": 384, "logical_height": 384, "min_y": -64, "ambient_light": 0.0,
              "timelines": "#minecraft:in_overworld",
              "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0}})
    t["attributes"] = {
        "minecraft:audio/background_music": {"default": {"max_delay": 24000, "min_delay": 12000,
                                                         "sound": "minecraft:music.game"}},
        "minecraft:gameplay/bed_rule": {"can_set_spawn": "always", "can_sleep": "when_dark",
                                        "error_message": {"translate": "block.minecraft.bed.no_sleep"}},
        "minecraft:gameplay/respawn_anchor_works": False,
        "minecraft:visual/ambient_light_color": "#0c0806",
        "minecraft:visual/cloud_color": "#ccffe8e0",
        "minecraft:visual/cloud_height": 192.33,
        "minecraft:visual/fog_color": "#e0c8c0",
        "minecraft:visual/sky_color": "#a08cc8",
        "minecraft:visual/sky_light_color": "#ffd8c0",
    }
    write("intersolarsystem/dimension_type/proxima_b.json", t)
    write("intersolarsystem/dimension/proxima_b.json", {"type": NS + "proxima_b", "generator": {
        "type": "minecraft:noise", "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:overworld"},
        "settings": "minecraft:overworld"}})


def umbra():
    """Umbra, the black hole at the edge of the system: an empty void round the Vael station (no ground, no air
    outside the station's field), where beds work, as in the Vael's suites."""
    world("umbra", dict(sky="#000000", fog="#000000", light="#0c0a16", ambient=0.12,
                        timelines="#intersolarsystem:in_orbit", terrain=-1.0, block="vael_hull"))
    path = DATA / "intersolarsystem/dimension_type/umbra.json"
    t = json.loads(path.read_text())
    rule = {"can_set_spawn": "always", "can_sleep": "always", "destroy_on_use": False}
    t["attributes"]["minecraft:gameplay/bed_rule"] = dict(rule)
    t["attributes"]["minecraft:gameplay/straw_bed_rule"] = dict(rule)
    write("intersolarsystem/dimension_type/umbra.json", t)
    # The Vael city round the station, generated chunk by chunk (worldgen/UmbraCityFeature.java).
    feature("umbra_city", {"type": "umbra_city"})
    add_to_biome("umbra", 2, ["umbra_city"])


def main():
    for wid, w in WORLDS.items():
        world(wid, copy.deepcopy(w))
    for wid, features in TERRAIN.items():
        for (name, cfg) in features:
            feature(name, dict(cfg, type="moon_terrain"))
        add_to_biome(wid, 2, [n for (n, _c) in features])
    proxima_b()
    umbra()
    print("proxima worlds written:", ", ".join(list(WORLDS) + ["proxima_b"]))


if __name__ == "__main__":
    main()
