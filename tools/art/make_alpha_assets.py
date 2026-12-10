"""The ground of the star systems' new worlds, and what goes with it: textures, models, blockstates, loot tables,
mining tags, the generated Java (StarBlocks.java) and language rows (star_lang_rows.txt). It reuses
make_outer_assets.py's noise surfaces, so the blocks read like the rest of the far worlds.

* Helios, the Sun's abandoned observatory: its heat shield tiles and heliostat mirrors (the site's own blocks);
* Rime, the ice moon of Toliman (Alpha Centauri A's giant): a thick crust over a dark sea, brine veins, a living sea
  floor of ooze and glowing reef;
* Hollow, the cave world round Alpha Centauri B: basalt honeycombed by caverns, glowcaps, cave moss, singing crystal
  and the silt the burrowers leave.

    python3 tools/art/make_alpha_assets.py
"""
import json
from pathlib import Path

import make_outer_assets as outer
from make_models import ASSETS, NS
from PIL import Image

from make_textures import hexc, mix, save

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java/hu/kriwdi/intersolarsystem/content/StarBlocks.java"

# name: (palette, style, tool, strength, sound, light, en, de, hu)
B = {
    # Helios
    "sunshield_tile": (("d8d2c4", "e8e2d4", "f2eee4", "fbf8f0"), "dimples", "pickaxe", 3.0, "STONE", 0,
                       "Sunshield Tile", "Sonnenschild-Kachel", "Napvédő csempe"),
    "scorched_sunshield": (("2a2420", "4a3c30", "6a5440", "8a6c4c"), "cracks", "pickaxe", 3.0, "STONE", 0,
                           "Scorched Sunshield Tile", "Versengte Sonnenschild-Kachel", "Megperzselt napvédő csempe"),
    "heliostat_mirror": (("8a9cb0", "b4c6d8", "dce8f2", "ffffff"), "sparkle", "pickaxe", 1.5, "GLASS", 4,
                         "Heliostat Mirror", "Heliostat-Spiegel", "Heliosztát-tükör"),
    # Rime
    "rime_ice": (("7c98a8", "98b4c2", "b4ccd8", "d4e4ec"), "striations", "pickaxe", 1.6, "GLASS", 0,
                 "Rime Ice", "Raureif-Eis", "Zúzmarajég"),
    "rime_frost": (("d4e0ea", "e4ecf2", "f2f6fa", "ffffff"), "sparkle", "shovel", 0.5, "SNOW", 0,
                   "Rime Frost", "Raureif", "Zúzmara"),
    "brine_vein_ice": (("5a7484", "7896a8", "a07a5a", "c89a6a"), "veins", "pickaxe", 1.6, "GLASS", 0,
                       "Brine-Veined Ice", "Soleadriges Eis", "Sóeres jég"),
    "abyssal_ooze": (("10201c", "18302a", "22403a", "2e5248"), "wet", "shovel", 0.7, "MUD", 0,
                     "Abyssal Ooze", "Tiefseeschlamm", "Mélytengeri iszap"),
    "glow_reef": (("1a4a5a", "2a7a8a", "4ab8c0", "9af0f0"), "colony", "pickaxe", 1.0, "CORAL_BLOCK", 11,
                  "Glow Reef", "Leuchtriff", "Világító zátony"),
    # Hollow
    "hollow_basalt": (("1c1820", "2a2430", "3a3242", "4c4256"), "cliff", "pickaxe", 2.0, "BASALT", 0,
                      "Hollow Basalt", "Höhlenbasalt", "Üregbazalt"),
    "cave_moss": (("1e3a1c", "2c5228", "3e6c34", "5a8a44"), "wet", "shovel", 0.5, "MOSS", 0,
                  "Cave Moss", "Höhlenmoos", "Barlangi moha"),
    "glowcap": (("3a2a5a", "6a4aa0", "a07ad8", "e0c8ff"), "colony", "shovel", 0.4, "FUNGUS", 13,
                "Glowcap", "Leuchtkappe", "Fénykalap"),
    "singing_crystal": (("4a3a6a", "7a6aaa", "b0a0e0", "f0e8ff"), "crystal", "pickaxe", 1.2, "AMETHYST", 7,
                        "Singing Crystal", "Singender Kristall", "Éneklő kristály"),
    "burrow_silt": (("4a3e34", "5a4c40", "6c5c4e", "806e5c"), "dunes", "shovel", 0.6, "SAND", 0,
                    "Burrow Silt", "Grabschlick", "Járatiszap"),
}

# What a block drops, if not itself: (item, min, max).
DROPS = {"singing_crystal": ("singing_crystal_shard", 1, 3), "glow_reef": ("reef_polyp", 1, 2)}
# name: (en, de, hu)
ITEMS = {
    "singing_crystal_shard": ("Singing Crystal Shard", "Splitter des singenden Kristalls", "Éneklő kristályszilánk"),
    "reef_polyp": ("Glow Reef Polyp", "Leuchtriff-Polyp", "Világító zátonypolip"),
    "resonator_crystal": ("Resonator Crystal", "Resonatorkristall", "Rezonátorkristály"),
}


def icon(name):
    """The shard: a slim violet crystal with a bright core; the polyp: a cyan glowing bulb on a stalk."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    if name == "singing_crystal_shard":
        for y in range(2, 15):
            half = max(0, 3 - abs(y - 8) // 2)
            for x in range(8 - half, 8 + half + 1):
                if 0 <= x - (y - 8) // 3 < 16:
                    px[x - (y - 8) // 3, y] = mix(hexc("f0e8ff"), hexc("5a4a8a"), abs(x - 8) / 3 + (y - 2) / 30)
    elif name == "resonator_crystal":
        # A clear hexagonal prism, violet at the core, with the growth bands of the cell.
        for y in range(1, 15):
            half = 3 if 3 <= y <= 12 else 2 if y in (2, 13) else 1
            for x in range(8 - half, 8 + half):
                c = mix(hexc("f4eeff"), hexc("8a6ad0"), abs(x - 7.5) / 3.5)
                px[x, y] = mix(c, hexc("c8b0ff"), 0.5) if y % 3 == 0 else c
    else:
        for y in range(9, 15):
            px[7, y] = px[8, y] = hexc("2a5a5a")
        for y in range(2, 11):
            for x in range(3, 13):
                d = ((x - 7.5) ** 2 + (y - 6) ** 2) ** 0.5
                if d < 4.6:
                    px[x, y] = mix(hexc("c8ffff"), hexc("2a8a9a"), d / 4.6)
    out = hexc("1e1a16")
    for (x, y) in [(x, y) for y in range(16) for x in range(16) if px[x, y][3]]:
        for (dx, dy) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if 0 <= x + dx < 16 and 0 <= y + dy < 16 and px[x + dx, y + dy][3] == 0:
                px[x + dx, y + dy] = out
    save(img, "item/" + name)


def java():
    lines = ["package hu.kriwdi.intersolarsystem.content;", "",
             "import net.minecraft.world.level.block.Block;",
             "import net.minecraft.world.level.block.SoundType;",
             "import net.minecraft.world.level.block.state.BlockBehaviour;", "",
             "/**",
             " * The ground of the Sun's observatory, Rime and Hollow. Generated by tools/art/make_alpha_assets.py: do not",
             " * edit.",
             " */",
             "public final class StarBlocks {"]
    for name, (_pal, _style, tool, strength, sound, light, *_n) in B.items():
        props = f"BlockBehaviour.Properties.of().strength({strength}F, {max(strength, 3.0)}F).sound(SoundType.{sound})"
        if tool == "pickaxe":
            props += ".requiresCorrectToolForDrops()"
        if light:
            props += f".lightLevel(s -> {light})"
        lines.append(f"\tpublic static final Block {name.upper()} = ModBlocks.registerExternal(\"{name}\", Block::new,")
        lines.append(f"\t\t\t{props});")
    lines += ["", "\tprivate StarBlocks() {", "\t}", "", "\tpublic static void initialize() {", "\t}", "}", ""]
    JAVA.write_text("\n".join(lines))


def main():
    for name, (pal, style, *_r) in B.items():
        save(outer.texture(name, (pal, style)), "block/" + name)
        outer.simple_block(name)
        outer.loot(name, DROPS.get(name))
    for tool in ("pickaxe", "shovel"):
        path = outer.TAGS / (tool + ".json")
        data = json.loads(path.read_text())
        for name, v in B.items():
            if v[2] == tool and NS + name not in data["values"]:
                data["values"].append(NS + name)
        path.write_text(json.dumps(data, indent=2) + "\n")
    for name in ITEMS:
        icon(name)
        outer.write(ASSETS / f"models/item/{name}.json", {"parent": "minecraft:item/generated",
                                                          "textures": {"layer0": NS + "item/" + name}})
        outer.write(ASSETS / f"items/{name}.json", {"model": {"type": "minecraft:model",
                                                              "model": NS + "item/" + name}})
    java()
    rows = [f"block.intersolarsystem.{n}|{v[-3]}|{v[-2]}|{v[-1]}" for n, v in B.items()]
    rows += [f"item.intersolarsystem.{n}|{v[0]}|{v[1]}|{v[2]}" for n, v in ITEMS.items()]
    (Path(__file__).resolve().parent / "star_lang_rows.txt").write_text("\n".join(rows) + "\n")
    print("star assets:", len(B), "blocks,", len(ITEMS), "items")


if __name__ == "__main__":
    main()
