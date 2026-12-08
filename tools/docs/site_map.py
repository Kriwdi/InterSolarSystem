"""The TUTORIAL's map of the worlds ("what is where, how far"), from a smoke test's log: the smoke test places every
site and logs where it ended up ([SITEMAP] lines) and each world's size, gravity and landing ([SITEMAP-WORLD]).

    ./gradlew runServer -Psmoketest > server.log
    python3 tools/docs/site_map.py server.log

Rewrites the part of TUTORIAL.md between the site-map markers.
"""
import math
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
START, END = "<!-- site-map:start -->", "<!-- site-map:end -->"

NAMES = {
    "venus": "Vénusz", "mercury": "Merkúr", "ceres": "Ceres", "asteroid_belt": "Aszteroidaöv", "jupiter": "Jupiter",
    "io": "Ió", "europa": "Európa", "ganymede": "Ganümédész", "callisto": "Kallisztó", "saturn": "Szaturnusz",
    "saturn_rings": "Szaturnusz gyűrűi", "titan": "Titán", "enceladus": "Enceladus", "uranus": "Uránusz",
    "miranda": "Miranda", "titania": "Titánia", "neptune": "Neptunusz", "triton": "Triton", "nameless": "Névtelen hold",
    "pluto": "Plútó", "charon": "Kharón", "kuiper_belt": "Kuiper-öv", "oort_cloud": "Oort-felhő",
    "proxima_b": "Proxima b", "proxima_c": "Proxima c", "proxima_d": "Proxima d", "moon": "Hold", "mars": "Mars",
}
# Site template folders that differ from the world's id.
FOLDER = {"belt": "asteroid_belt", "rings": "saturn_rings", "kuiper": "kuiper_belt", "oort": "oort_cloud"}
COMPASS = ["É", "ÉK", "K", "DK", "D", "DNy", "Ny", "ÉNy"]


def direction(dx, dz):
    if dx == 0 and dz == 0:
        return "–"
    a = (math.degrees(math.atan2(dx, -dz)) + 360) % 360
    return COMPASS[int((a + 22.5) // 45) % 8]


def main(log):
    import json
    hu = json.loads((ROOT / "src/main/generated/assets/intersolarsystem/lang/hu_hu.json").read_text())
    sites, worlds = {}, {}
    for line in Path(log).read_text(errors="replace").splitlines():
        m = re.search(r"\[SITEMAP\] (\S+) (-?\d+) (-?\d+) (-?\d+)", line)
        if m:
            sites[m.group(1)] = tuple(int(m.group(i)) for i in (2, 3, 4))
        m = re.search(r"\[SITEMAP-WORLD\] (\S+) (\d+) (-?[\d.]+) (-?\d+) (-?\d+) (\w+)", line)
        if m:
            worlds[m.group(1)] = (int(m.group(2)), float(m.group(3)), int(m.group(4)), int(m.group(5)),
                                  m.group(6) == "true")
    out = [START, "",
           "A helyszínek pontos helye, ahogy a játék lerakja őket (a füstteszt naplójából generálva: "
           "`tools/docs/site_map.py`). Irány: É = -Z, K = +X. A távolság blokkban (1 blokk = 1 méter) értendő, a "
           "leszállóhelytől. A Hold és a Mars helyszínei a világ közepétől (0, 0) mérve. A Proxima b leszállóhelye "
           "a világ magjától függ: a táblázat egy példavilágot mutat, a város mindig a leszállóhelyen áll.", ""]
    out += ["| Világ | Méret (határ) | Gravitáció | Leszállóhely |", "|---|---|---|---|"]
    for body, (size, g, lx, lz, zero) in worlds.items():
        grav = "súlytalanság" if zero else f"{1 + g:.2f} g"
        out.append(f"| {NAMES.get(body, body)} | {size} blokk | {grav} | {lx}, {lz} |")
    out += ["", "| Világ | Helyszín | Koordináta (X, Y, Z) | Irány | Távolság |", "|---|---|---|---|---|"]
    for name in sorted(sites, key=lambda n: (list(NAMES).index(FOLDER.get(n.split("/")[0], n.split("/")[0]))
                                             if FOLDER.get(n.split("/")[0], n.split("/")[0]) in NAMES else 99, n)):
        folder = name.split("/")[0]
        body = FOLDER.get(folder, folder)
        if body == "orbit":
            continue
        x, y, z = sites[name]
        lx, lz = (worlds[body][2], worlds[body][3]) if body in worlds else (0, 0)
        dx, dz = x - lx, z - lz
        label = hu.get("site.intersolarsystem." + name.replace("/", "."), name.split("/")[1].replace("_", " "))
        out.append(f"| {NAMES.get(body, body)} | {label} | {x}, {y}, {z} | {direction(dx, dz)} | "
                   f"{round(math.hypot(dx, dz))} |")
    out += ["", END]
    path = ROOT / "TUTORIAL.md"
    text = path.read_text()
    block = "\n".join(out)
    if START in text:
        text = text[:text.index(START)] + block + text[text.index(END) + len(END):]
    else:
        text = text.rstrip() + "\n\n## Függelék: a világok térképe\n\n" + block + "\n"
    path.write_text(text)
    print(len(worlds), "worlds,", len(sites), "sites")


if __name__ == "__main__":
    main(sys.argv[1])
