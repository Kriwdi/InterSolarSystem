"""Light survey of the mothership blueprints: where a player standing on a deck would be in the dark.

    python3 tools/worldgen/ship_light_survey.py [--max 6]

Loads every blueprint (the ten sections and the four modules, as the summoned ship has them), spreads block light
from every lamp the way the game does (15 at the lamp, one less per step through anything that lets light pass),
and lists the standing spots inside the ship whose light is at most --max, grouped by area and deck.
"""
import gzip
import math
import re
import sys
from collections import defaultdict, deque
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BP = ROOT / "src/main/resources/intersolarsystem/blueprints"
sys.path.insert(0, str(Path(__file__).parent))
import wheel_ship as W  # noqa: E402

VANILLA_LIGHT = {"minecraft:end_rod": 14, "minecraft:beacon": 15, "minecraft:glowstone": 15,
                 "minecraft:sea_lantern": 15, "minecraft:lantern": 15, "minecraft:soul_lantern": 10,
                 "minecraft:redstone_lamp": 0, "minecraft:furnace": 0, "minecraft:enchanting_table": 7,
                 "minecraft:brewing_stand": 1, "minecraft:shroomlight": 15, "minecraft:ochre_froglight": 15,
                 "minecraft:pearlescent_froglight": 15, "minecraft:verdant_froglight": 15}
PASS = ("air", "glass", "ladder", "carpet", "end_rod", "potted", "wheat", "carrots", "potatoes", "beetroots",
        "chair", "seat", "bench", "iv_stand", "sign", "slab", "stairs", "cauldron", "brewing", "grating", "crane_hook",
        "cable", "pipe", "lantern", "rod", "fence", "bars", "truss", "water", "farmland", "light", "board",
        "radiator", "composter", "telescope", "lift", "hood", "rack", "terminal", "console", "panel", "set",
        "station", "desk", "bed", "cabinet", "locker", "tank", "barrel", "crate", "machine", "pod", "rtg", "bench")
SOLID_FLOOR = ("plating", "grating", "carpet", "hull", "hazard", "concrete", "farmland", "slab", "stone", "iron")


def mod_lights():
    out = {}
    src = ROOT / "src/main/java/hu/kriwdi/intersolarsystem"
    pat = re.compile(r'register\("([a-z0-9_]+)"(.{0,600}?)\);', re.S)
    for f in src.rglob("*.java"):
        text = f.read_text()
        for m in pat.finditer(text):
            lm = re.search(r"lightLevel\(\s*\w+\s*->\s*(?:[^?;]*\?\s*)?(\d+)", m.group(2))
            if lm:
                out["intersolarsystem:" + m.group(1)] = int(lm.group(1))
    return out


def load():
    blocks = {}
    for f in sorted(BP.glob("*.txt.gz")):
        with gzip.open(f, "rt") as fh:
            for line in fh:
                if not line.strip() or line.startswith("#"):
                    continue
                x, y, z, s = line.split(" ", 3)
                blocks[(int(x), int(y), int(z))] = s.strip()
    return blocks


def name(state):
    return state.split("[")[0]


def passes(state):
    if state is None:
        return True
    n = name(state)
    if n in ("intersolarsystem:station_glass", "intersolarsystem:station_window"):
        return True
    return any(p in n for p in PASS) and "hull" not in n and "plating" not in n


def main():
    limit = 6
    if "--max" in sys.argv:
        limit = int(sys.argv[sys.argv.index("--max") + 1])
    lights = dict(VANILLA_LIGHT)
    lights.update(mod_lights())
    blocks = load()
    level = {}
    queue = deque()
    for pos, s in blocks.items():
        lv = lights.get(name(s), 0)
        if lv > 0:
            level[pos] = lv
            queue.append(pos)
    while queue:
        p = queue.popleft()
        lv = level[p] - 1
        if lv <= 0:
            continue
        for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            q = (p[0] + d[0], p[1] + d[1], p[2] + d[2])
            s = blocks.get(q)
            if s is not None and not passes(s):
                continue
            if level.get(q, 0) < lv:
                level[q] = lv
                queue.append(q)
    # Standing spots: air (or passable) with a floor below and a roof somewhere above (inside the ship).
    cx, cy, cz = W.CONSOLE
    dark = defaultdict(list)
    total = defaultdict(int)
    for (x, y, z), s in blocks.items():
        if not any(k in name(s) for k in SOLID_FLOOR):
            continue
        a = (x, y + 1, z)
        b = (x, y + 2, z)
        sa, sb = blocks.get(a), blocks.get(b)
        if (sa is not None and name(sa) != "minecraft:air") or (sb is not None and name(sb) != "minecraft:air"):
            continue
        if not any((x, y + k, z) in blocks and name(blocks[(x, y + k, z)]) != "minecraft:air" for k in range(3, 20)):
            continue
        wx, wz = x + cx, z + cz
        wy = y + cy
        r = math.hypot(wx - W.CX, wz - W.CZ)
        if r <= W.HUB_R:
            area = "hub"
        elif W.R_IN - 0.5 <= r < W.R_OUT + 0.5:
            area = W.SECTORS[W.sector_of(wx, wz)]
        elif r < W.R_IN:
            area = "spoke"
        else:
            continue
        key = (area, wy + 1)
        total[key] += 1
        if level.get(a, 0) <= limit:
            dark[key].append((wx, wy + 1, wz, level.get(a, 0)))
    bad = 0
    for key in sorted(total):
        n = len(dark.get(key, []))
        if n:
            bad += n
            sample = dark[key][:4]
            print(f"{key[0]:18s} y{key[1]:3d}: {n:4d}/{total[key]:4d} dark  e.g. {sample}")
    print(f"total dark spots: {bad} of {sum(total.values())}")


if __name__ == "__main__":
    main()
