"""Clearer item icons for the sprites that were hard to tell apart in the inventory.

The section and module kits were all the same crate with a letter; now each crate carries a coloured stripe and a
pictogram of what it builds (a keel beam, a hull plate, a nozzle, an atom...). A few loose items (rare earth dust,
iridium ingot, plastic sheets, scrap, scout tags, boots, data tape, crew tag) get sharper silhouettes.

    python3 tools/art/make_clear_icons.py
"""
import random

from PIL import Image

from make_textures import hexc, mix, save, shade

OUT = hexc("1a1714")

# name: (stripe colour, ink colour, pictogram rows: 10 wide, 8 tall)
KITS = {
    "keel_kit": ("6f757b", "e6e8ea", [
        "##########",
        "##########",
        "....##....",
        "....##....",
        "....##....",
        "....##....",
        "##########",
        "##########"]),
    "hull_kit": ("c8ccd0", "e6e8ea", [
        ".########.",
        "#o......o#",
        "#........#",
        "#...##...#",
        "#...##...#",
        "#........#",
        "#o......o#",
        ".########."]),
    "engine_kit": ("d9822b", "ffb259", [
        "...####...",
        "...####...",
        "..######..",
        ".########.",
        "##########",
        "..f.ff.f..",
        "...ffff...",
        "....ff...."]),
    "reactor_kit": ("5dfa98", "8dffb8", [
        "....##....",
        ".##.##.##.",
        "..######..",
        "###.oo.###",
        "###.oo.###",
        "..######..",
        ".##.##.##.",
        "....##...."]),
    "life_support_kit": ("4fc3f7", "a8e4ff", [
        "..o....o..",
        ".ooo..ooo.",
        "..o....o..",
        "..........",
        "...####...",
        "..##..##..",
        "..##..##..",
        "...####..."]),
    "hydroponics_kit": ("6ce07a", "9cf0a4", [
        "......###.",
        "....#####.",
        "...####...",
        "..##.#....",
        "..#..#....",
        "...###....",
        ".########.",
        "..######.."]),
    "laboratory_kit": ("b07ae0", "dcb8ff", [
        "...####...",
        "....##....",
        "....##....",
        "...#..#...",
        "..#....#..",
        ".#.oooo.#.",
        "#.oooooo.#",
        "##########"]),
    "quarters_kit": ("e3a22a", "ffd27a", [
        "#.........",
        "#.........",
        "#oo.......",
        "#oo######.",
        "##########",
        "#........#",
        "#........#",
        ".........."]),
    "hangar_kit": ("a8302a", "ff8a80", [
        "....##....",
        "...####...",
        "...####...",
        "..######..",
        ".###..###.",
        "##......##",
        "..........",
        "##########"]),
    "bridge_kit": ("1f4f86", "8cc4ff", [
        "##########",
        "#oooooooo#",
        "#o.o..o.o#",
        "#oooooooo#",
        "##########",
        "....##....",
        "..######..",
        "##########"]),
    "research_ship_kit": ("e9e4d4", "fff8e6", [
        ".....#....",
        "....###...",
        "....#o#...",
        "....###...",
        "...#####..",
        "..##.#.##.",
        "..#..#..#.",
        ".....f...."]),
    "airlock_kit": ("d9a521", "ffe08a", [
        "##########",
        "#........#",
        "#.######.#",
        "#.#oooo#.#",
        "#.#o##o#.#",
        "#.#oooo#.#",
        "#.######.#",
        "##########"]),
    "cargo_bay_kit": ("8f6a3a", "e8c690", [
        "..........",
        ".####.####",
        ".#..#.#..#",
        ".####.####",
        "...####...",
        "...#..#...",
        "...####...",
        ".........."]),
    "greenhouse_kit": ("4caf50", "b6f2a0", [
        "....##....",
        "...#..#...",
        "..#.##.#..",
        ".#.####.#.",
        "#...##...#",
        "#...##...#",
        "#.######.#",
        "##########"]),
    "habitat_kit": ("90a4ae", "e0f0f8", [
        "....##....",
        "...####...",
        "..##..##..",
        ".##.oo.##.",
        "##..oo..##",
        "#........#",
        "#..####..#",
        "##########"]),
    "lab_module_kit": ("7e57c2", "d1b8ff", [
        "..#....#..",
        "...#..#...",
        "....##....",
        ".########.",
        ".#.o.o..#.",
        ".#o.o.o.#.",
        ".#......#.",
        ".########."]),
    "observation_deck_kit": ("26a69a", "a0f0e8", [
        "..........",
        "...####...",
        ".##oooo##.",
        "#oo#oo#oo#",
        "#oooooooo#",
        ".##oooo##.",
        "...####...",
        ".........."]),
}


def crate(name, stripe, ink, rows):
    rnd = random.Random(name)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    wood = (hexc("7a6a4a"), hexc("564832"))
    for y in range(1, 16):
        for x in range(0, 16):
            edge = x in (0, 15) or y in (1, 15)
            if edge:
                px[x, y] = OUT
            elif y in (2, 3):
                px[x, y] = shade(hexc(stripe), 0.9 + rnd.random() * 0.2)
            elif x in (1, 14) or y == 14:
                px[x, y] = mix(*wood, 0.3 + rnd.random() * 0.3)
            else:
                # The pictogram panel: a dark, slightly glossy plate.
                px[x, y] = mix(hexc("2c3136"), hexc("20252a"), rnd.random() * 0.5)
    # Corner bolts on the stripe.
    for x in (1, 14):
        px[x, 2] = hexc("c3c9ce")
    ink_c = hexc(ink)
    for gy, row in enumerate(rows):
        for gx, ch in enumerate(row):
            if ch == "#":
                px[3 + gx, 5 + gy] = ink_c
            elif ch == "o":
                px[3 + gx, 5 + gy] = shade(ink_c, 0.62)
            elif ch == "f":
                px[3 + gx, 5 + gy] = hexc("ffef9a")
    save(img, "item/" + name)


def draw(name, rows, pal):
    img = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                img.putpixel((x, y), pal[ch])
    save(img, "item/" + name)


def loose_items():
    draw("rare_earth_dust", [
        "................",
        "................",
        "......o.........",
        ".....oyo...o....",
        "......o...oyo...",
        "...........o....",
        "......oooo......",
        "....ooppppoo....",
        "...opPpppPppo...",
        "..oppppPpppppo..",
        "..opPppppppPpo..",
        ".oppppppPppppPo.",
        ".opPpppppppppppo",
        "oooooooooooooooo",
        "................",
        "................"],
        {"o": OUT, "p": hexc("b48ad0"), "P": hexc("e8c8ff"), "y": hexc("fff2a8")})
    draw("iridium_ingot", [
        "................",
        "................",
        "................",
        "................",
        "......ooooooooo.",
        ".....oWWWWWWWWo.",
        "....oWhhhhhhhWo.",
        "...oWhhhhhhhWso.",
        "..oooooooooooso.",
        "..oSSSSSSSSSoso.",
        "..oSssssssssoso.",
        "..oSssssssssoo..",
        "..oSssssssssso..",
        "..ooooooooooooo.",
        "................",
        "................"],
        {"o": OUT, "W": hexc("ffffff"), "h": hexc("dfe6ef"), "S": hexc("c4ccd8"), "s": hexc("97a2b2")})
    draw("plastic", [
        "................",
        "................",
        "................",
        "....oooooooooo..",
        "...oBBBBBBBBBo..",
        "..oBbbbbbbbbo...",
        ".oooooooooooo...",
        ".oWWWWWWWWWWoo..",
        ".oWwwwwwwwwwobo.",
        ".oWwwwwwwwwwobo.",
        ".oWwwwwwwwwwoo..",
        ".oWwwwwwwwwwo...",
        ".oooooooooooo...",
        "................",
        "................",
        "................"],
        {"o": OUT, "B": hexc("7fc4f0"), "b": hexc("4f98c8"), "W": hexc("ffffff"), "w": hexc("e4e8ea")})
    draw("plastic_scrap", [
        "................",
        "................",
        "........oo......",
        ".......oWwo.....",
        "..oo..oWwwbo....",
        ".oRro.oWwbbo....",
        ".oRrro.oobo.....",
        "..orrro..o..oo..",
        "...ooo.....oGgo.",
        "....ooo...oGggo.",
        "...oWwwo..oGgo..",
        "..oWwwwwo..oo...",
        "..oWwwwbbo......",
        "...ooooooo......",
        "................",
        "................"],
        {"o": OUT, "W": hexc("ffffff"), "w": hexc("dcdcd6"), "b": hexc("a8aaa6"), "R": hexc("ff6a5a"),
         "r": hexc("c23a2e"), "G": hexc("8ce07a"), "g": hexc("4aa040")})
    draw("scout_tags", [
        "................",
        ".....cccc.......",
        "....c....c......",
        "...c......c.....",
        "...c......c.....",
        "..oooooo..c.....",
        "..oMMMMMo.c.....",
        "..oMkkkMo.c.....",
        "..oMMMMMoooooo..",
        "..oMkkkMoMMMMMo.",
        "..oMMMMMoMkkkMo.",
        "..oMkkMMoMMMMMo.",
        "...ooooooMkkkMo.",
        ".........MMMMMo.",
        ".........oooooo.",
        "................"],
        {"o": OUT, "M": hexc("c3c9ce"), "k": hexc("5d646b"), "c": hexc("8d959c")})
    draw("crew_tag", [
        "................",
        "......cccc......",
        ".....c....c.....",
        ".....c....c.....",
        "....oooooooo....",
        "...oBBBBBBBBo...",
        "...oWWWWWWWWo...",
        "...oWffWWkkWo...",
        "...oWffWWWWWo...",
        "...oWffWWkkWo...",
        "...oWWWWWWWWo...",
        "...oWkkkkkkWo...",
        "...oWWWWWWWWo...",
        "....oooooooo....",
        "................",
        "................"],
        {"o": OUT, "B": hexc("d9822b"), "W": hexc("eceae2"), "f": hexc("c7a07a"), "k": hexc("5d646b"),
         "c": hexc("8d959c")})
    draw("space_boots", [
        "................",
        "................",
        "..ooooo.........",
        "..oWWWo.........",
        "..oWwwo..ooooo..",
        "..oOOOo..oWWWo..",
        "..oWwwo..oWwwo..",
        "..oWwwo..oOOOo..",
        "..oWwwoo.oWwwo..",
        "..oWwwwWooWwwo..",
        "..oWwwwwWoWwwoo.",
        "..okkkkkkoWwwwWo",
        "...ooooooo.Wwwwo",
        "..........okkkko",
        "...........ooooo",
        "................"],
        {"o": OUT, "W": hexc("f2f2ee"), "w": hexc("c8ccce"), "O": hexc("e8742a"), "k": hexc("3a3f44")})
    draw("data_tape", [
        "................",
        "................",
        "..oooooooooooo..",
        "..oGGGGGGGGGGo..",
        "..oGllllllllGo..",
        "..oGllllllllGo..",
        "..oGGGGGGGGGGo..",
        "..oGoooGGoooGo..",
        "..oGoWoGGoWoGo..",
        "..oGoooGGoooGo..",
        "..oGGGkkkkGGGo..",
        "..oGGkbbbbkGGo..",
        "..oooooooooooo..",
        "................",
        "................",
        "................"],
        {"o": OUT, "G": hexc("4a5056"), "l": hexc("e8d8a0"), "W": hexc("c3c9ce"), "k": hexc("2b2f33"),
         "b": hexc("6e3519")})


if __name__ == "__main__":
    for name, (stripe, ink, rows) in KITS.items():
        assert len(rows) == 8 and all(len(r) == 10 for r in rows), name
        crate(name, stripe, ink, rows)
    loose_items()
    print("clear icons:", len(KITS), "kits and 8 loose items")
