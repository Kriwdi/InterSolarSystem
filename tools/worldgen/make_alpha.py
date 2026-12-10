"""The worlds round the stars: the Sun's own and the Alpha Centauri pair's, on top of make_planets.py's builder and
make_outer_planets.py's feature helpers (run those first).

* Helios ("sun"): no ground, only the abandoned solar observatory hanging in the Sun's glare, weightless, built of
  sunshield tiles (sites: star_sites.py);
* Rime: the ice moon of Toliman, the giant of Alpha Centauri A. A smooth bright crust cut by brine-veined rifts over a
  dark sea, its floor ooze and glowing reef round warm vents; something very large lives in it;
* Hollow: the cave world round Alpha Centauri B. Rolling basalt plains on top, and under them caverns, glowcaps,
  singing crystal and the round burrows of the giant worms (worldgen/HollowCavernsFeature.java).

    python3 tools/worldgen/make_alpha.py
"""
import copy
import json

from make_planets import DATA, hills, world
from make_outer_planets import add_to_biome, feature

WORLDS = {
    "sun": dict(sky="#000000", fog="#000000", light="#2a1a08", ambient=0.2, timelines="#intersolarsystem:in_orbit",
                terrain=-1.0, block="sunshield_tile"),
    "rime": dict(sky="#000000", fog="#000000", light="#0a0c10", ambient=0.04, timelines="#intersolarsystem:on_moon",
                 terrain=hills(86, 0.2, 0.3), block="rime_ice",
                 surface=dict(base="rime_ice", top="rime_frost", alt="rime_ice", alt_chance=0.12, under="rime_ice",
                              depth=2, patch="brine_vein_ice", patch_scale=60, patch_cut=0.7),
                 craters=[("rime_crater", 3, 7, 5)], particle=("minecraft:snowflake", 0.003)),
    "hollow": dict(sky="#2a1c26", fog="#3a2a30", light="#100a0c", ambient=0.05,
                   timelines="#intersolarsystem:on_mars", terrain=hills(104, 0.55, 0.7), block="hollow_basalt",
                   surface=dict(base="hollow_basalt", top="burrow_silt", alt="cave_moss", alt_chance=0.05,
                                under="burrow_silt", depth=2, ore="minecraft:deepslate_iron_ore", ore_chance=50,
                                patch="cave_moss", patch_scale=40, patch_cut=0.74),
                   craters=[], particle=("minecraft:spore_blossom_air", 0.002)),
}

TERRAIN = {
    "rime": [("rime_rifts", dict(style="canyons", primary="rime_ice", secondary="brine_vein_ice",
                                 accent="rime_frost", height=22))],
}


def main():
    for wid, w in WORLDS.items():
        world(wid, copy.deepcopy(w))
    for wid, features in TERRAIN.items():
        for (name, cfg) in features:
            feature(name, dict(cfg, type="moon_terrain"))
        add_to_biome(wid, 2, [n for (n, _c) in features])
    feature("rime_ocean", dict(type="subsurface_ocean", floor="abyssal_ooze", life="glow_reef", colony="glow_reef",
                               vent="minecraft:magma_block", floor_y=8, shell=24))
    add_to_biome("rime", 1, ["rime_ocean"])
    feature("hollow_caverns", dict(type="hollow_caverns", moss="cave_moss", glow="glowcap",
                                   crystal="singing_crystal", silt="burrow_silt", floor_y=6, roof=12))
    add_to_biome("hollow", 1, ["hollow_caverns"])
    # Helios is the Sun's: beds work in the observatory's cabins, as in any station.
    path = DATA / "intersolarsystem/dimension_type/sun.json"
    t = json.loads(path.read_text())
    rule = {"can_set_spawn": "always", "can_sleep": "always", "destroy_on_use": False}
    t["attributes"]["minecraft:gameplay/bed_rule"] = dict(rule)
    path.write_text(json.dumps(t, indent=2) + "\n")
    print("star worlds written:", ", ".join(WORLDS))


if __name__ == "__main__":
    main()
