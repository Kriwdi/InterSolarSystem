"""Data of the dead Earth's creatures: item models, entity loot tables, cooking and crafting recipes, and the biome
spawn lists (written into the Earth biomes' natural_mob_spawns; make_worldgen.py uses SPAWNS too, so regenerating the
biomes keeps them).

    python3 tools/creatures/make_creature_data.py
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data/intersolarsystem"
NS = "intersolarsystem:"

CREATURES = ["rustback_boar", "ash_ram", "acid_toad", "sentry_drone", "survivor", "rot_hound", "scrap_crawler",
             "dust_moth"]
ITEMS = ["raw_boar_meat", "cooked_boar_meat", "raw_ram_meat", "cooked_ram_meat", "acid_gland", "acid_glob"]

# biome: {category: [(creature, weight, min, max)]}
SPAWNS = {
    "ash_desert": {"creature": [("rustback_boar", 8, 2, 4), ("survivor", 1, 1, 1)],
                   "monster": [("rot_hound", 40, 2, 4), ("scrap_crawler", 10, 1, 2), ("sentry_drone", 6, 1, 1)]},
    "dried_seabed": {"creature": [("survivor", 1, 1, 1)],
                     "monster": [("rot_hound", 30, 2, 3), ("scrap_crawler", 15, 1, 2)]},
    "petrified_forest": {"creature": [("rustback_boar", 10, 2, 4), ("survivor", 1, 1, 1)],
                         "monster": [("rot_hound", 50, 2, 4), ("scrap_crawler", 5, 1, 1)],
                         "ambient": [("dust_moth", 10, 2, 4)]},
    "irradiated_crater": {"monster": [("scrap_crawler", 30, 1, 2), ("rot_hound", 30, 2, 4),
                                      ("sentry_drone", 10, 1, 1)]},
    "frozen_megalopolis": {"creature": [("ash_ram", 6, 2, 4), ("survivor", 2, 1, 1)],
                           "monster": [("sentry_drone", 20, 1, 2), ("rot_hound", 40, 2, 4),
                                       ("scrap_crawler", 15, 1, 2)]},
    "acid_swamp": {"monster": [("acid_toad", 60, 1, 3), ("rot_hound", 15, 2, 3)],
                   "ambient": [("dust_moth", 8, 2, 3)]},
    "junk_mountains": {"creature": [("ash_ram", 10, 3, 5)],
                       "monster": [("scrap_crawler", 50, 1, 3), ("sentry_drone", 10, 1, 1)]},
    "salt_flats": {"creature": [("ash_ram", 6, 2, 4), ("survivor", 1, 1, 1)],
                   "monster": [("sentry_drone", 15, 1, 1), ("rot_hound", 20, 2, 3)]},
    "deep_canyons": {"creature": [("ash_ram", 10, 2, 4), ("rustback_boar", 4, 2, 3)],
                     "monster": [("rot_hound", 40, 2, 4), ("scrap_crawler", 20, 1, 2)]},
    "oasis": {"creature": [("rustback_boar", 6, 2, 3), ("ash_ram", 4, 2, 3), ("survivor", 4, 1, 2)],
              "monster": [("acid_toad", 10, 1, 2)],
              "ambient": [("dust_moth", 20, 3, 5)]},
    "abandoned_farmland": {"creature": [("rustback_boar", 12, 2, 4), ("survivor", 2, 1, 1)],
                           "monster": [("rot_hound", 50, 2, 4), ("sentry_drone", 5, 1, 1)],
                           "ambient": [("dust_moth", 10, 2, 3)]},
    "oil_field": {"creature": [("survivor", 1, 1, 1)],
                  "monster": [("scrap_crawler", 30, 1, 2), ("acid_toad", 15, 1, 2), ("sentry_drone", 10, 1, 1)]},
}

CATEGORIES = ("ambient", "axolotls", "creature", "misc", "monster", "underground_water_creature", "water_ambient",
              "water_creature")


def spawns(biome):
    """The natural_mob_spawns attribute of an Earth biome."""
    table = SPAWNS.get(biome, {})
    by_cat = {}
    for c in CATEGORIES:
        entries = []
        for name, weight, lo, hi in table.get(c, []):
            count = lo if lo == hi else {"type": "minecraft:uniform", "max_inclusive": hi, "min_inclusive": lo}
            entries.append({"type": NS + name, "count": count, "weight": weight})
        by_cat[c] = entries
    return {"argument": {"spawn_costs": {}, "spawns_by_category": by_cat}, "modifier": "overlay"}


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def item_models():
    for name in ITEMS + [c + "_spawn_egg" for c in CREATURES]:
        write(ASSETS / f"models/item/{name}.json", {"parent": "minecraft:item/generated",
                                                    "textures": {"layer0": NS + "item/" + name}})
        write(ASSETS / f"items/{name}.json", {"model": {"type": "minecraft:model", "model": NS + "item/" + name}})


def looting(lo, hi):
    return [{"type": "minecraft:set_count", "count": {"type": "minecraft:uniform", "max": hi, "min": lo}},
            {"type": "minecraft:enchanted_count_increase", "count": {"type": "minecraft:uniform", "max": 1.0,
                                                                      "min": 0.0},
             "enchantment": "minecraft:looting"}]


ON_FIRE = {"type": "minecraft:entity_properties", "entity": "this",
           "predicate": {"minecraft:flags": {"is_on_fire": True}}}


def pool(item, lo, hi, smelt=None, chance=None):
    entry = {"type": "minecraft:item", "name": item, "modifier": looting(lo, hi)}
    if smelt:
        entry["modifier"].insert(1, {"type": "minecraft:furnace_smelt", "condition": ON_FIRE})
    p = {"entries": [entry], "rolls": 1}
    if chance is not None:
        p["condition"] = {"type": "minecraft:all_of", "terms": [
            {"type": "minecraft:killed_by_player"},
            {"type": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting",
             "unenchanted_chance": chance,
             "enchanted_chance": {"type": "minecraft:linear", "base": chance + 0.05, "per_level_above_first": 0.05}}]}
    return p


def loot():
    tables = {
        "rustback_boar": [pool(NS + "raw_boar_meat", 1, 3, smelt=True), pool("minecraft:leather", 0, 2)],
        "ash_ram": [pool(NS + "raw_ram_meat", 1, 2, smelt=True), pool("minecraft:gray_wool", 0, 1),
                    pool("minecraft:bone", 0, 1)],
        "acid_toad": [pool(NS + "acid_gland", 0, 1), pool("minecraft:slime_ball", 0, 2)],
        "sentry_drone": [pool(NS + "scrap_metal", 1, 3), pool(NS + "salvaged_wiring", 0, 2),
                         pool(NS + "salvaged_circuit", 1, 1, chance=0.35)],
        "survivor": [pool(NS + "scrap_metal", 0, 1), pool("minecraft:string", 0, 2)],
        "rot_hound": [pool("minecraft:bone", 0, 2), pool("minecraft:rotten_flesh", 0, 1)],
        "scrap_crawler": [pool(NS + "scrap_metal", 1, 3), pool(NS + "salvaged_wiring", 0, 2),
                          pool(NS + "salvaged_circuit", 1, 1, chance=0.25), pool(NS + "battery_cell", 1, 1, chance=0.05)],
        "dust_moth": [],
    }
    for name, pools in tables.items():
        write(DATA / f"loot_table/entities/{name}.json",
              {"type": "minecraft:entity", "pools": pools, "random_sequence": NS + "entities/" + name})


def recipes():
    for meat in ("boar", "ram"):
        raw, cooked = NS + f"raw_{meat}_meat", NS + f"cooked_{meat}_meat"
        write(DATA / f"recipe/cooked_{meat}_meat.json", {"type": "minecraft:smelting", "category": "food",
              "cookingtime": 200, "experience": 0.35, "ingredient": raw, "result": {"id": cooked}})
        write(DATA / f"recipe/cooked_{meat}_meat_from_smoking.json", {"type": "minecraft:smoking", "category": "food",
              "cookingtime": 100, "experience": 0.35, "ingredient": raw, "result": {"id": cooked}})
        write(DATA / f"recipe/cooked_{meat}_meat_from_campfire_cooking.json", {"type": "minecraft:campfire_cooking",
              "category": "food", "cookingtime": 600, "experience": 0.35, "ingredient": raw,
              "result": {"id": cooked}})
    # The toad's acid: a second way to sealant, and a crude early battery cell.
    write(DATA / "recipe/sealant_from_acid_gland.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [NS + "acid_gland", "minecraft:slime_ball", "minecraft:glass_bottle"],
          "result": {"id": NS + "sealant", "count": 2}})
    write(DATA / "recipe/battery_cell_from_acid_gland.json", {"type": "minecraft:crafting_shaped", "category": "misc",
          "key": {"C": "minecraft:copper_ingot", "S": NS + "scrap_metal", "A": NS + "acid_gland"},
          "pattern": [" C ", "SAS", "SAS"], "result": {"id": NS + "battery_cell", "count": 1}})


def biomes():
    for biome in SPAWNS:
        path = DATA / f"worldgen/biome/{biome}.json"
        data = json.loads(path.read_text(encoding="utf-8"))
        data["attributes"]["minecraft:gameplay/natural_mob_spawns"] = spawns(biome)
        write(path, data)


if __name__ == "__main__":
    item_models()
    loot()
    recipes()
    biomes()
    print("creature data written")
