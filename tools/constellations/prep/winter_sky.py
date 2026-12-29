"""The sky the player looks at when they find Orion at the Observatory (FindOrion.kt).

Run from tools/constellations: python3 prep/winter_sky.py
Reads data/raw.json (real star places), writes app/src/main/assets/stars/winter_sky.txt:
  O x y mag    a star of Orion       L a b    a line of his figure (indices of the O lines)
  S x y mag    any other star
x (right) and y (down) are degrees on a flat chart centred on his belt, seen from the northern half of the Earth.
"""
import json, math

RA0, DEC0 = 83.6, 1.5
raw = [c for c in json.load(open("data/raw.json")) if c["kind"] == "con"]

def place(ra, dec):
    a, d, d0 = math.radians(ra - RA0), math.radians(dec), math.radians(DEC0)
    k = 2 / (1 + math.sin(d0) * math.sin(d) + math.cos(d0) * math.cos(d) * math.cos(a))
    x = k * math.cos(d) * math.sin(a)
    y = k * (math.cos(d0) * math.sin(d) - math.sin(d0) * math.cos(d) * math.cos(a))
    return -math.degrees(x), -math.degrees(y)

ori = next(c for c in raw if c["id"] == "Ori")
stars = [(s["hip"], s["ra"], s["dec"], s["mag"]) for s in ori["stars"]]
# His sword, hanging from the belt (the figure's file leaves it out): Theta and Iota Orionis.
stars += [(1, 83.82, -5.39, 4.0), (2, 83.86, -5.91, 2.75)]
idx = {h: i for i, (h, *_) in enumerate(stars)}
edges = [(idx[a], idx[b]) for a, b in ori["edges"]] + [(idx[26311], idx[1]), (idx[1], idx[2])]

out = ["# The winter sky around Orion. Made by tools/constellations/prep/winter_sky.py (do not edit by hand)."]
out += ["O %.2f %.2f %.2f" % (*place(r, d), m) for _, r, d, m in stars]
out += ["L %d %d" % e for e in edges]
seen = {h for h, *_ in stars}
for c in raw:
    for s in c["stars"]:
        if s["hip"] in seen: continue
        seen.add(s["hip"])
        x, y = place(s["ra"], s["dec"])
        if abs(x) < 105 and abs(y) < 60 and s["mag"] < 5: out.append("S %.2f %.2f %.2f" % (x, y, s["mag"]))
open("../../app/src/main/assets/stars/winter_sky.txt", "w").write("\n".join(out) + "\n")
print(len(out), "lines")
