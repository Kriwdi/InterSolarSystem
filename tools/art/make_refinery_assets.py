"""Oil refining (salvage.Machines#refine): the refined fuel canister and plastic sheets, their models, item
definitions and the recipes that use plastic. Deterministic.

    python3 tools/art/make_refinery_assets.py
"""
import colorsys
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2] / "src/main/resources"
ASSETS = ROOT / "assets/intersolarsystem"
DATA = ROOT / "data/intersolarsystem"
TEX = ASSETS / "textures/item"


def fuel():
    """The water canister, repainted red with an amber cap: a jerry can of fuel."""
    im = Image.open(TEX / "clean_water_canister.png").convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
            if s > 0.2:
                h, s = 0.12, 0.9  # the band: amber
            elif 0.25 < l < 0.97:
                h, s, l = 0.0, 0.75, l * 0.62  # the body: red paint
            else:
                continue
            r2, g2, b2 = colorsys.hls_to_rgb(h, l, s)
            px[x, y] = (round(r2 * 255), round(g2 * 255), round(b2 * 255), a)
    return im


def plastic():
    """Three stacked translucent sheets, the top one curling at a corner."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    edge = (70, 110, 140, 255)
    sheets = [((2, 9), (226, 236, 244)), ((3, 6), (206, 224, 238)), ((4, 3), (232, 242, 250))]
    for (x0, y0), base in sheets:
        for y in range(y0, y0 + 6):
            for x in range(x0, x0 + 10):
                border = x in (x0, x0 + 9) or y in (y0, y0 + 5)
                if border:
                    px[x, y] = edge
                else:
                    shine = (x - x0) == (y - y0) + 2
                    c = tuple(min(255, v + 18) for v in base) if shine else base
                    px[x, y] = c + (255,)
    # The curl at the top sheet's corner.
    px[13, 3] = (0, 0, 0, 0)
    px[12, 3] = edge
    px[13, 4] = edge
    px[12, 4] = (250, 252, 255, 255)
    return im


def item(name):
    (ASSETS / f"models/item/{name}.json").write_text(json.dumps(
        {"parent": "minecraft:item/generated", "textures": {"layer0": f"intersolarsystem:item/{name}"}}, indent=2) + "\n")
    (ASSETS / f"items/{name}.json").write_text(json.dumps(
        {"model": {"type": "minecraft:model", "model": f"intersolarsystem:item/{name}"}}, indent=2) + "\n")


def shaped(name, pattern, key, result, count=1):
    (DATA / f"recipe/{name}.json").write_text(json.dumps({
        "type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern,
        "result": {"id": result, "count": count}}, indent=2) + "\n")


def main():
    fuel().save(TEX / "refined_fuel.png")
    plastic().save(TEX / "plastic.png")
    item("refined_fuel")
    item("plastic")
    shaped("water_canister_from_plastic", ["PGP", "P P", "PPP"],
           {"P": "intersolarsystem:plastic", "G": "minecraft:glass_pane"}, "intersolarsystem:water_canister", 2)
    shaped("backpack_from_plastic", ["SPS", "PCP", "PPP"],
           {"S": "minecraft:string", "P": "intersolarsystem:plastic", "C": "minecraft:chest"},
           "intersolarsystem:backpack")
    shaped("air_filter_from_plastic", ["PCP"],
           {"P": "intersolarsystem:plastic", "C": "minecraft:charcoal"}, "intersolarsystem:air_filter", 2)
    shaped("refinery_module", ["ITI", "BFB", "ISI"],
           {"I": "minecraft:iron_ingot", "T": "intersolarsystem:titanium_plate", "B": "minecraft:bucket",
            "F": "minecraft:blast_furnace", "S": "intersolarsystem:salvaged_circuit"},
           "intersolarsystem:refinery_module")


if __name__ == "__main__":
    main()
