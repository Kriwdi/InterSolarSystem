"""The worlds of the outer system as data, on top of make_planets.py's builder: Ganymede (grooved terrain, polar
frost), Callisto (craters on craters, sublimation spires, the rings of Valhalla), Saturn (its decks and the polar
hexagon), Saturn's rings (a weightless sheet of ice), Titan (orange haze, seas of liquid methane, tholin dunes),
Enceladus (tiger stripes with geysers, a living sea under the ice), Uranus (cyan decks, diamond hail, a sun that
never moves), Miranda (the Verona Rupes cliff, patchwork coronae), Titania (the Messina rifts), Neptune (blue decks,
the Great Dark Spot), Triton (cantaloupe terrain, nitrogen geysers) and the moon nobody names.

Sizes follow the real ones at the Moon's scale (5500 blocks for 3474 km), at least 2000 blocks; the world borders,
gravity and landing sites are in space/Worlds.java.

    python3 tools/worldgen/make_outer_planets.py
"""
import json

from make_planets import DATA, NS, b, hills, world, write

# Landform features (worldgen/MoonTerrainFeature.java): world -> [(name, config)]
TERRAIN = {
    "ganymede": [("ganymede_grooves", dict(style="grooves", primary="ganymede_dark_ice", secondary="grooved_ice",
                                           accent="ganymede_frost"))],
    "callisto": [("callisto_pinnacles", dict(style="pinnacles", primary="callisto_regolith", secondary="callisto_ice",
                                             accent="pinnacle_frost")),
                 ("valhalla_rings", dict(style="basin_rings", primary="callisto_regolith", secondary="callisto_ice",
                                         accent="pinnacle_frost", centre_x=-1600, centre_z=300, size=1100))],
    "titan": [("titan_dunes", dict(style="dunes", primary="titan_bedrock_ice", secondary="tholin_sand",
                                   accent="hydrocarbon_sludge", height=70))],
    "enceladus": [("tiger_stripes", dict(style="tiger_stripes", primary="enceladus_ice", secondary="enceladus_snow",
                                         accent="fissure_ice", special="geyser_vent", centre_x=0, centre_z=-180,
                                         size=520))],
    "miranda": [("miranda_coronae", dict(style="coronae", primary="miranda_ice", secondary="corona_ice",
                                         accent="scarp_ice")),
                ("verona_rupes", dict(style="escarpment", primary="miranda_ice", secondary="miranda_ice",
                                      accent="scarp_ice", centre_x=100, size=500, height=140))],
    "titania": [("messina_chasmata", dict(style="canyons", primary="titania_ice", secondary="titania_frost",
                                          accent="titania_ice", centre_z=80, height=30))],
    "pluto": [("sputnik_planitia", dict(style="glacier_plain", primary="convection_ice", secondary="nitrogen_ice",
                                         accent="methane_frost", centre_x=300, centre_z=200, size=650, height=70)),
              ("tenzing_montes", dict(style="ice_mountains", primary="pluto_water_ice", secondary="pluto_water_ice",
                                      accent="methane_frost", centre_x=-520, centre_z=420, size=380, height=70)),
              ("tartarus_dorsa", dict(style="blades", primary="blade_ice", secondary="blade_ice",
                                      accent="methane_frost", centre_x=1050, centre_z=-950, size=600, height=14))],
    "charon": [("serenity_chasma", dict(style="canyons", primary="charon_ice", secondary="charon_ice",
                                        accent="charon_ice", centre_z=60, height=26))],
    "triton": [("triton_cantaloupe", dict(style="cantaloupe", primary="cantaloupe_ice", secondary="nitrogen_ice",
                                          accent="geyser_soot", special="nitrogen_geyser"))],
}

GAS = {
    # Jupiter moved here from make_planets.py's plain cloud_decks: the Great Red Spot is the storm oval.
    "jupiter": dict(high="ammonia_cloud", middle="sulfide_cloud", low="water_cloud", storm_block="storm_cloud",
                    underside="metallic_hydrogen", underside_rarity=260, storm_x=2400, storm_z=800, storm_rx=380,
                    storm_rz=180, bands=90.0,
                    weather=dict(belts=["jupiter_zone_cloud", "jupiter_belt_cloud", "jupiter_zone_cloud",
                                        "jupiter_orange_cloud", "sulfide_cloud", "jupiter_belt_cloud"],
                                 high_alt="white_oval_cloud", vortex="white_oval_cloud",
                                 vortex_rim="brown_barge_cloud", vortex_chance=0.35, tower="thunderhead_cloud",
                                 lightning="lightning_cloud", tower_chance=0.22, haze="haze_wisp")),
    "saturn": dict(high="saturn_haze", middle="saturn_belt_cloud", low="water_cloud", storm_block="hexagon_storm_cloud",
                   underside="metallic_hydrogen", underside_rarity=520, storm_x=0, storm_z=-2500, storm_rx=600,
                   storm_rz=600, hexagon=True, bands=120.0,
                   weather=dict(belts=["saturn_belt_cloud", "saturn_gold_cloud", "saturn_pale_cloud",
                                       "saturn_gold_cloud"],
                                high_alt="saturn_pale_cloud", vortex="saturn_pale_cloud", vortex_rim="saturn_haze",
                                vortex_chance=0.12, tower="thunderhead_cloud", lightning="lightning_cloud",
                                tower_chance=0.08, haze="haze_wisp")),
    "uranus": dict(high="uranus_methane_cloud", middle="deep_sulfide_cloud", low="water_cloud",
                   storm_block="uranus_methane_cloud", underside="diamond_hail", underside_rarity=300, storm_x=9000,
                   storm_z=9000, storm_rx=1, storm_rz=1, bands=70.0,
                   weather=dict(belts=["uranus_methane_cloud", "uranus_teal_cloud", "deep_sulfide_cloud",
                                       "uranus_teal_cloud"],
                                high_alt="uranus_bright_cloud", vortex="uranus_bright_cloud",
                                vortex_rim="uranus_teal_cloud", vortex_chance=0.08, haze="cirrus_cloud")),
    "neptune": dict(high="neptune_methane_cloud", middle="deep_sulfide_cloud", low="water_cloud",
                    storm_block="dark_spot_cloud", underside="diamond_hail", underside_rarity=300, storm_x=1800,
                    storm_z=1200, storm_rx=420, storm_rz=220, bands=150.0,
                    weather=dict(belts=["neptune_methane_cloud", "neptune_deep_cloud", "neptune_methane_cloud",
                                        "deep_sulfide_cloud"],
                                 high_alt="cirrus_cloud", vortex="dark_spot_cloud", vortex_rim="cirrus_cloud",
                                 vortex_chance=0.2, tower="cirrus_cloud", lightning="lightning_cloud",
                                 tower_chance=0.06, haze="cirrus_cloud")),
}

BLACK = dict(sky="#000000", fog="#000000", light="#0a0a0c", ambient=0.03, timelines="#intersolarsystem:on_moon")

WORLDS = {
    "ganymede": dict(BLACK, terrain=hills(80, 0.4, 0.5), block="ganymede_dark_ice",
                     surface=dict(patch="grooved_ice", patch_scale=70, patch_cut=0.66, base="ganymede_dark_ice", top="ganymede_dark_ice", alt="grooved_ice", alt_chance=0.03,
                                  under="ganymede_dark_ice", depth=3, ore="europa_salt", ore_chance=60,
                                  cap="ganymede_frost", cap_from=2800),
                     craters=[("ganymede_crater_large", 7, 9, 7), ("ganymede_crater_small", 3, 6, 3)]),
    "callisto": dict(BLACK, terrain=hills(78, 0.3), block="callisto_ice",
                     surface=dict(patch="callisto_ice", patch_scale=60, patch_cut=0.68, base="callisto_ice", top="callisto_regolith", alt="callisto_ice", alt_chance=0.05,
                                  under="callisto_regolith", depth=3, ore="nickel_iron_ore", ore_chance=80),
                     craters=[("callisto_crater_large", 6, 9, 3), ("callisto_crater_small", 3, 5, 1)]),
    "saturn": dict(sky="#d8c48e", fog="#e8d6a8", light="#1a1610", ambient=0.06,
                   timelines="#intersolarsystem:on_jupiter", terrain=-1.0, block="saturn_haze",
                   particle=("minecraft:white_ash", 0.004), height=320),
    "saturn_rings": dict(sky="#000000", fog="#000000", light="#0a0a0c", ambient=0.05,
                         timelines="#intersolarsystem:in_orbit", terrain=-1.0, block="ring_ice"),
    "titan": dict(sky="#b88a3c", fog="#a8762c", light="#2a1a08", ambient=0.07, timelines="#intersolarsystem:on_moon",
                  terrain=hills(86, 0.45, 0.9), block="titan_bedrock_ice", sea=70,
                  surface=dict(patch="titan_organic_plain", patch_scale=80, patch_cut=0.6, base="titan_bedrock_ice", top="titan_bedrock_ice", alt="hydrocarbon_sludge",
                               alt_chance=0.05, under="titan_bedrock_ice", depth=3, ore="cryolava_ice", ore_chance=90),
                  craters=[], particle=("minecraft:falling_water", 0.012), water="#4a3416"),
    "enceladus": dict(BLACK, terrain=hills(84, 0.15), block="enceladus_ice",
                      surface=dict(patch="enceladus_blue_ice", patch_scale=40, patch_cut=0.64, base="enceladus_ice", top="enceladus_snow", alt="enceladus_ice", alt_chance=0.08,
                                   under="enceladus_snow", depth=3),
                      craters=[("enceladus_crater", 3, 6, 6)], particle=("minecraft:snowflake", 0.004)),
    "uranus": dict(sky="#8fd8dc", fog="#b8eef0", light="#10181a", ambient=0.06, timelines="#intersolarsystem:on_venus",
                   terrain=-1.0, block="uranus_methane_cloud", particle=("minecraft:white_ash", 0.006), height=320),
    "miranda": dict(BLACK, terrain=hills(80, 0.35), block="miranda_ice",
                    surface=dict(patch="miranda_grey_regolith", patch_scale=55, patch_cut=0.6, base="miranda_ice", top="miranda_ice", alt="corona_ice", alt_chance=0.05,
                                 under="miranda_ice", depth=3),
                    craters=[("miranda_crater", 4, 7, 5)]),
    "titania": dict(BLACK, terrain=hills(80, 0.35, 0.5), block="titania_ice",
                    surface=dict(patch="titania_dark_regolith", patch_scale=50, patch_cut=0.6, base="titania_ice", top="titania_ice", alt="titania_frost", alt_chance=0.06,
                                 under="titania_ice", depth=3),
                    craters=[("titania_crater_large", 6, 9, 6), ("titania_crater_small", 3, 5, 2)]),
    "neptune": dict(sky="#3a5ac0", fog="#5a7ad8", light="#0a1020", ambient=0.05,
                    timelines="#intersolarsystem:on_jupiter", terrain=-1.0, block="neptune_methane_cloud",
                    particle=("minecraft:snowflake", 0.004), height=320),
    "triton": dict(BLACK, terrain=hills(82, 0.2), block="cantaloupe_ice",
                   surface=dict(patch="triton_pink_frost", patch_scale=70, patch_cut=0.63, base="cantaloupe_ice", top="cantaloupe_ice", alt="nitrogen_ice", alt_chance=0.08,
                                under="cantaloupe_ice", depth=3, cap="nitrogen_ice", cap_from=1500),
                   craters=[]),
    "pluto": dict(BLACK, terrain=hills(80, 0.45, 0.7), block="pluto_water_ice",
                  surface=dict(base="pluto_water_ice", top="tholin_regolith", alt="methane_frost", alt_chance=0.05,
                               under="tholin_regolith", depth=2, ore="nitrogen_ice", ore_chance=40,
                               cap="methane_frost", cap_from=1350),
                  craters=[("pluto_crater", 4, 8, 7)], particle=("minecraft:snowflake", 0.002)),
    "charon": dict(BLACK, terrain=hills(78, 0.4), block="charon_ice",
                   surface=dict(base="charon_ice", top="charon_ice", alt="amorphous_ice", alt_chance=0.03,
                                under="charon_ice", depth=3, cap="mordor_tholin", cap_from=700),
                   craters=[("charon_crater_large", 6, 9, 5), ("charon_crater_small", 3, 5, 2)]),
    "kuiper_belt": dict(sky="#000000", fog="#000000", light="#08080a", ambient=0.03,
                        timelines="#intersolarsystem:in_orbit", terrain=-1.0, block="kbo_ice"),
    "oort_cloud": dict(sky="#000000", fog="#000000", light="#050507", ambient=0.02,
                       timelines="#intersolarsystem:in_orbit", terrain=-1.0, block="comet_crust"),
    "nameless": dict(BLACK, terrain=hills(78, 0.7, 0.6), block="nameless_rock",
                   surface=dict(base="nameless_rock", top="nameless_rock", alt="callisto_regolith", alt_chance=0.1,
                                under="nameless_rock", depth=2),
                   craters=[("nameless_crater", 4, 8, 4)]),
}


def blocks_of(v):
    if isinstance(v, str):
        return b(v)
    if isinstance(v, list):
        return [blocks_of(i) for i in v]
    if isinstance(v, dict):
        return {k: blocks_of(i) for k, i in v.items()}
    return v


def feature(name, cfg):
    out = {"type": NS + cfg.pop("type")}
    for k, v in cfg.items():
        out[k] = v if k == "style" else blocks_of(v)
    write(f"intersolarsystem/worldgen/feature/{name}.json", out)
    write(f"intersolarsystem/worldgen/placed_feature/{name}.json", {"feature": NS + name, "placement": []})


def add_to_biome(wid, step, names):
    path = DATA / f"intersolarsystem/worldgen/biome/{wid}_surface.json"
    biome = json.loads(path.read_text())
    for n in names:
        if NS + n not in biome["features"][step]:
            biome["features"][step].append(NS + n)
    path.write_text(json.dumps(biome, indent=2) + "\n")
    return biome


def main():
    for wid, w in WORLDS.items():
        world(wid, w)
        if "sea" in w:
            path = DATA / f"intersolarsystem/worldgen/noise_settings/{wid}.json"
            n = json.loads(path.read_text())
            n["default_fluid"] = "minecraft:water"
            n["sea_level"] = w["sea"]
            path.write_text(json.dumps(n, indent=2) + "\n")
        if "water" in w:
            path = DATA / f"intersolarsystem/worldgen/biome/{wid}_surface.json"
            biome = json.loads(path.read_text())
            biome["effects"]["water_color"] = w["water"]
            path.write_text(json.dumps(biome, indent=2) + "\n")
    # The gas giants' weather as it now stands in the feature files (Jupiter's tuned by hand, then Saturn, Uranus and
    # Neptune brought up to it: six bands each, cumulus between the decks and a deep murk below), so a re-run keeps it.
    for wid in GAS:
        stored = json.loads((DATA / f"intersolarsystem/worldgen/feature/{wid}_decks.json").read_text())
        GAS[wid]["weather"] = {k: (v.replace(NS, "") if isinstance(v, str) else [x.replace(NS, "") for x in v]
                                   if isinstance(v, list) else v) for k, v in stored["weather"].items()}
    for wid, cfg in GAS.items():
        feature(wid + "_decks", dict(cfg, type="gas_decks"))
        biome = add_to_biome(wid, 0, [wid + "_decks"])
        if NS + "cloud_decks" in biome["features"][0]:
            biome["features"][0].remove(NS + "cloud_decks")
            path = DATA / f"intersolarsystem/worldgen/biome/{wid}_surface.json"
            path.write_text(json.dumps(biome, indent=2) + "\n")
    feature("ring_field", dict(type="ring_field", ice="ring_ice", dusty="dusty_ring_ice", heavy="deuterium_ice",
                               plane=120, half_thickness=14))
    add_to_biome("saturn_rings", 0, ["ring_field"])
    for wid, features in TERRAIN.items():
        for (name, cfg) in features:
            feature(name, dict(cfg, type="moon_terrain"))
        add_to_biome(wid, 2, [n for (n, _c) in features])
    feature("enceladus_ocean", dict(type="subsurface_ocean", floor="minecraft:tuff", life="microbial_mat",
                                    colony="vent_colony", vent="minecraft:magma_block", floor_y=12, shell=26))
    add_to_biome("enceladus", 1, ["enceladus_ocean"])
    feature("kuiper_field", dict(type="icy_field", crust="kbo_ice", body="kbo_ice", core="amorphous_ice",
                                 frost="methane_frost", rarity=3, min_radius=3, max_radius=7, binary_chance=0.25))
    add_to_biome("kuiper_belt", 0, ["kuiper_field"])
    feature("oort_field", dict(type="icy_field", crust="comet_crust", body="amorphous_ice", core="primordial_ice",
                               frost="amorphous_ice", rarity=14, min_radius=2, max_radius=6))
    add_to_biome("oort_cloud", 0, ["oort_field"])
    print("outer worlds written:", ", ".join(WORLDS))


if __name__ == "__main__":
    main()
