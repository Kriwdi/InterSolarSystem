"""Ship expansion kits (ship.ShipWing): item textures, models, item definitions and recipes.

A titanium case with a coloured band and the wing's sign: a crate (cargo bay), a flask (lab module), a window
(observation deck). Deterministic: run it again after a change.
"""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2] / "src/main/resources"
ASSETS = ROOT / "assets/intersolarsystem"
DATA = ROOT / "data/intersolarsystem"

OUTLINE = (28, 30, 36)
CASE = [(120, 130, 142), (140, 150, 162), (104, 112, 124)]
RIVET = (196, 204, 214)
HANDLE = (60, 64, 72)

KITS = {
    "cargo_bay_kit": ((214, 138, 52), (240, 172, 80), (170, 100, 36), [
        "........",
        ".######.",
        ".#.##.#.",
        ".##..##.",
        ".##..##.",
        ".#.##.#.",
        ".######.",
        "........"]),
    "lab_module_kit": ((84, 176, 92), (120, 210, 120), (56, 128, 64), [
        "...##...",
        "...##...",
        "...##...",
        "..#..#..",
        ".#....#.",
        ".#.oo.#.",
        "..####..",
        "........"]),
    "observation_deck_kit": ((70, 170, 200), (120, 214, 236), (40, 120, 150), [
        "........",
        ".######.",
        ".#oo.o#.",
        ".#o...#.",
        ".#....#.",
        ".#....#.",
        ".######.",
        "........"]),
}

RECIPES = {
    "cargo_bay_kit": (["PCP", "TBT", "PAP"], {
        "P": "intersolarsystem:titanium_plate", "C": "minecraft:chest", "T": "intersolarsystem:aluminium_ingot",
        "B": "minecraft:barrel", "A": "intersolarsystem:repair_kit"}),
    "lab_module_kit": (["PGP", "SBF", "PAP"], {
        "P": "intersolarsystem:titanium_plate", "G": "minecraft:glass", "S": "intersolarsystem:salvaged_circuit",
        "B": "minecraft:brewing_stand", "F": "minecraft:wheat_seeds", "A": "intersolarsystem:repair_kit"}),
    "observation_deck_kit": (["GGG", "PSP", "PAP"], {
        "G": "minecraft:glass", "P": "intersolarsystem:titanium_plate", "S": "intersolarsystem:salvaged_circuit",
        "A": "intersolarsystem:repair_kit"}),
}


def texture(band, light, dark, sign):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y in range(2, 15):
        for x in range(1, 15):
            edge = x in (1, 14) or y in (2, 14)
            if edge:
                px[x, y] = OUTLINE + (255,)
            else:
                shade = CASE[0] if (x + y) % 5 else CASE[1]
                if y == 13 or x == 13:
                    shade = CASE[2]
                px[x, y] = shade + (255,)
    for x in range(6, 10):
        px[x, 1] = HANDLE + (255,)
    px[5, 1] = px[10, 1] = OUTLINE + (255,)
    for x, y in ((3, 4), (12, 4), (3, 12), (12, 12)):
        px[x, y] = RIVET + (255,)
    # The band behind the sign.
    for y in range(4, 12):
        for x in range(4, 12):
            px[x, y] = (light if y == 4 else dark if y == 11 else band) + (255,)
    for row, line in enumerate(sign):
        for col, ch in enumerate(line):
            if ch == "#":
                px[4 + col, 4 + row] = OUTLINE + (255,)
            elif ch == "o":
                px[4 + col, 4 + row] = light + (255,)
    return im


def main():
    for name, (band, light, dark, sign) in KITS.items():
        texture(band, light, dark, sign).save(ASSETS / f"textures/item/{name}.png")
        (ASSETS / f"models/item/{name}.json").write_text(json.dumps(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"intersolarsystem:item/{name}"}},
            indent=2) + "\n")
        (ASSETS / f"items/{name}.json").write_text(json.dumps(
            {"model": {"type": "minecraft:model", "model": f"intersolarsystem:item/{name}"}}, indent=2) + "\n")
        pattern, key = RECIPES[name]
        (DATA / f"recipe/{name}.json").write_text(json.dumps({
            "type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern,
            "result": {"id": f"intersolarsystem:{name}", "count": 1}}, indent=2) + "\n")


if __name__ == "__main__":
    main()
