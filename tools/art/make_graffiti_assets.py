"""Graffiti: the spray can (item texture, model, recipe) and the graffiti block's (invisible) model.

    python3 tools/art/make_graffiti_assets.py
"""
import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data/intersolarsystem"


def can():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    body = [(178, 48, 44), (214, 70, 60), (236, 104, 88), (198, 58, 52), (150, 36, 34)]
    for y in range(5, 15):
        for i, x in enumerate(range(5, 10)):
            px[x, y] = body[i] + (255,)
    # The label band, the rim, the shoulder, the nozzle and a puff of spray.
    for x in range(5, 10):
        px[x, 9] = (240, 236, 220, 255)
        px[x, 10] = (60, 64, 70, 255) if x in (6, 8) else (240, 236, 220, 255)
        px[x, 14] = (90, 94, 100, 255)
        px[x, 4] = (170, 176, 184, 255)
    for x in range(6, 9):
        px[x, 3] = (140, 146, 154, 255)
    px[7, 2] = (40, 42, 46, 255)
    px[8, 2] = (40, 42, 46, 255)
    for (x, y, c) in ((10, 1, (236, 104, 88, 200)), (11, 0, (236, 104, 88, 140)), (12, 2, (236, 104, 88, 120)),
                      (11, 2, (236, 104, 88, 170)), (13, 0, (236, 104, 88, 90))):
        px[x, y] = c
    img.save(ASSETS / "textures/item/spray_can.png")
    (ASSETS / "models/item/spray_can.json").write_text(json.dumps(
        {"parent": "minecraft:item/generated", "textures": {"layer0": "intersolarsystem:item/spray_can"}}, indent=2) + "\n")
    (ASSETS / "items/spray_can.json").write_text(json.dumps(
        {"model": {"type": "minecraft:model", "model": "intersolarsystem:item/spray_can"}}, indent=2) + "\n")
    (DATA / "recipe/spray_can.json").write_text(json.dumps({
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": ["minecraft:iron_ingot", "minecraft:iron_nugget", "minecraft:red_dye", "minecraft:blue_dye",
                        "minecraft:yellow_dye", "intersolarsystem:plastic"],
        "result": {"id": "intersolarsystem:spray_can", "count": 1}}, indent=2) + "\n")


def block():
    # The picture is drawn by GraffitiRenderer: the block model is empty (a particle for the breaking dust).
    (ASSETS / "models/block/graffiti.json").write_text(json.dumps(
        {"textures": {"particle": "intersolarsystem:block/deck_sign"}, "elements": []}, indent=2) + "\n")
    variants = {f"facing={d}": {"model": "intersolarsystem:block/graffiti"}
                for d in ("north", "south", "east", "west", "up", "down")}
    (ASSETS / "blockstates/graffiti.json").write_text(json.dumps({"variants": variants}, indent=2) + "\n")
    (ASSETS / "items/graffiti.json").write_text(json.dumps(
        {"model": {"type": "minecraft:model", "model": "intersolarsystem:item/spray_can"}}, indent=2) + "\n")


if __name__ == "__main__":
    can()
    block()
    print("graffiti assets written")
