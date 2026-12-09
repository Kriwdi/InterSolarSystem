"""The deck sign: a lit wayfinding plate, two blocks wide, on a wall (the text is drawn by DeckSignRenderer).

    python3 tools/art/make_deck_sign_assets.py
"""
import json
import random
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data/intersolarsystem"
rng = random.Random(11)


def texture():
    """32x32: the plate's face (32x10 at the top), its edge and the bracket below."""
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    px = img.load()
    for x in range(32):
        for y in range(10):
            edge = x in (0, 31) or y in (0, 9)
            inner = x in (1, 30) or y in (1, 8)
            if edge:
                c = (120, 128, 138)
            elif inner:
                c = (52, 60, 70)
            else:
                d = rng.randint(-3, 3)
                c = (24 + d, 30 + d, 40 + d)
            px[x, y] = c + (255,)
    # Rivets in the frame's corners, a reflective strip along the bottom.
    for (x, y) in ((1, 1), (30, 1), (1, 8), (30, 8)):
        px[x, y] = (170, 176, 184, 255)
    for x in range(3, 29):
        px[x, 7] = (40, 70, 92, 255) if x % 2 else (34, 58, 78, 255)
    # The edge (sides and top of the plate): brushed metal.
    for x in range(32):
        for y in range(10, 12):
            d = rng.randint(-6, 6)
            px[x, y] = (110 + d, 116 + d, 124 + d, 255)
    # The bracket.
    for x in range(0, 8):
        for y in range(12, 20):
            d = rng.randint(-5, 5)
            px[x, y] = (70 + d, 74 + d, 80 + d, 255)
    out = ASSETS / "textures/block/deck_sign.png"
    img.save(out)


def model():
    t = "intersolarsystem:block/deck_sign"
    face = {"uv": [0, 0, 16, 5], "texture": "#plate"}
    edge = {"uv": [0, 5, 16, 6], "texture": "#plate"}
    side = {"uv": [0, 5, 0.5, 6], "texture": "#plate"}
    bracket = {"uv": [0, 6, 4, 10], "texture": "#plate"}
    m = {
        "parent": "minecraft:block/block",
        "textures": {"plate": t, "particle": t},
        "elements": [
            {"from": [-8, 3, 15], "to": [24, 13, 15.6],
             "faces": {"north": face, "south": edge, "up": edge, "down": edge, "east": side, "west": side}},
            {"from": [-6, 5, 15.6], "to": [-5, 11, 16],
             "faces": {d: bracket for d in ("north", "south", "east", "west", "up", "down")}},
            {"from": [21, 5, 15.6], "to": [22, 11, 16],
             "faces": {d: bracket for d in ("north", "south", "east", "west", "up", "down")}},
        ],
        "display": {
            "gui": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.45, 0.45, 0.45]},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.3, 0.3, 0.3]},
            "fixed": {"rotation": [0, 180, 0], "scale": [0.5, 0.5, 0.5]},
            "firstperson_righthand": {"rotation": [0, 135, 0], "scale": [0.3, 0.3, 0.3]},
            "thirdperson_righthand": {"rotation": [75, 135, 0], "translation": [0, 2.5, 0], "scale": [0.3, 0.3, 0.3]},
        },
    }
    (ASSETS / "models/block/deck_sign.json").write_text(json.dumps(m, indent=2) + "\n")
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        v = {"model": "intersolarsystem:block/deck_sign"}
        if y:
            v["y"] = y
        variants["facing=" + facing] = v
    (ASSETS / "blockstates/deck_sign.json").write_text(json.dumps({"variants": variants}, indent=2) + "\n")
    (ASSETS / "items/deck_sign.json").write_text(json.dumps(
        {"model": {"type": "minecraft:model", "model": "intersolarsystem:block/deck_sign"}}, indent=2) + "\n")
    (DATA / "loot_table/blocks/deck_sign.json").write_text(json.dumps({
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "intersolarsystem:deck_sign"}],
                   "condition": {"type": "minecraft:survives_explosion"}}],
        "random_sequence": "intersolarsystem:blocks/deck_sign"}, indent=2) + "\n")


if __name__ == "__main__":
    texture()
    model()
    print("deck sign assets written")
