"""The bunk and the hospital bed as two-block beds (foot and head), like a vanilla bed.

    python3 tools/art/make_beds.py

Writes models/block/<bed>_head.json and <bed>_foot.json, and the blockstate: the two halves by facing (the direction
from foot to head: in the models the head lies towards north, -z), and the old one-block model for beds that
structures placed before (single=true).
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from make_models import ASSETS, NS, model, write  # noqa: E402
from make_urban_assets import PROP_TEX, e  # noqa: E402

ROT = {"north": 0, "east": 90, "south": 180, "west": 270}


def bunk(head):
    els = []
    end = 0 if head else 15
    for x in (0, 15):
        els.append(e((x, 0, end), (x + 1, 30, end + 1), "metal_grey"))
    for y in (3, 17):
        els += [e((0, y, 0), (1, y + 1, 16), "metal_grey"), e((15, y, 0), (16, y + 1, 16), "metal_grey"),
                e((1, y, 0), (15, y + 0.5, 16), "metal_dark"),
                e((1, y + 0.5, 0 if not head else 1), (15, y + 2.5, 16 if head else 15), "fabric_green")]
        if head:
            els += [e((1, y, 0), (15, y + 5, 1), "metal_grey"),
                    e((2.5, y + 2.5, 1.5), (13.5, y + 4, 5), "metal_white")]
        else:
            els += [e((1, y, 15), (15, y + 4, 16), "metal_grey"),
                    e((1, y + 2.5, 9), (15, y + 3, 15), "fabric_blue")]
    # The guard rail of the top bunk, and the ladder at the foot.
    els.append(e((0, 21, 0), (1, 22, 16), "chrome"))
    if not head:
        els.append(e((15.2, 4, 12), (16.2, 28, 12.8), "chrome"))
        els.append(e((15.2, 4, 15.2), (16.2, 28, 16), "chrome"))
        for y in range(6, 28, 4):
            els.append(e((15.4, y, 12.8), (16, y + 0.8, 15.2), "chrome"))
    return els


def hospital(head):
    els = [e((1, 6, 0), (15, 9, 16), "metal_white"), e((2, 9, 0 if not head else 1), (14, 11, 16 if head else 15),
                                                         "fabric_green"),
           e((0.5, 10, 2), (1.5, 13, 14), "chrome"), e((14.5, 10, 2), (15.5, 13, 14), "chrome")]
    if head:
        els += [e((1, 6, 0), (15, 17, 1), "metal_white"), e((3, 11, 1.5), (13, 13, 5.5), "metal_white"),
                e((4, 14, -0.2), (12, 16, 0), "screen"), e((2, 9, 1), (14, 12, 6), "fabric_green",
                                                           rot={"origin": [8, 9, 6], "axis": "x", "angle": 22.5})]
        legs = ((2, 2), (13, 2))
    else:
        els += [e((1, 6, 15), (15, 13, 16), "metal_white"), e((5, 10, 15.5), (11, 12, 16.2), "plastic_black")]
        legs = ((2, 13), (13, 13))
    for (x, z) in legs:
        els += [e((x, 1, z), (x + 1, 6, z + 1), "chrome"), e((x - 0.5, 0, z - 0.5), (x + 1.5, 1, z + 1.5), "rubber")]
    return els


def write_bed(name, fn):
    for part in ("head", "foot"):
        els = fn(part == "head")
        used = sorted({f["texture"][1:] for el in els for f in el["faces"].values()})
        tex = {k: "block/" + PROP_TEX.get(k, k) for k in used}
        tex["particle"] = tex[used[0]]
        model(f"block/{name}_{part}", tex, els)
    variants = {}
    for facing, y in ROT.items():
        for part in ("head", "foot"):
            v = {"model": f"{NS}block/{name}_{part}"}
            if y:
                v["y"] = y
            variants[f"facing={facing},part={part},single=false"] = v
        v = {"model": f"{NS}block/{name}"}
        if y:
            v["y"] = y
        variants[f"facing={facing},single=true"] = v
    write(ASSETS / f"blockstates/{name}.json", {"variants": variants})
    print("bed", name)


if __name__ == "__main__":
    write_bed("bunk_bed", bunk)
    write_bed("hospital_bed", hospital)
