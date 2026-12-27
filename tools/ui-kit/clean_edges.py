"""Removes the leftover magenta on the outer edge of the UI kit pieces (Raphael 2026-12-27: a thin pink line above and under the
answer bars). The kit was painted on magenta; where a piece was cut, its outermost one or two pixels kept some of it.
Those pixels take the colour of the kit's own dark outline; nothing deeper than two pixels is touched.
Usage: python3 clean_edges.py FILE.webp ...  (run once per file, on the original cut)"""
import sys
import numpy as np
from PIL import Image

OUTLINE = (38, 14, 46)

def grow(m):
    n = m.copy(); n[1:] |= m[:-1]; n[:-1] |= m[1:]; n[:, 1:] |= m[:, :-1]; n[:, :-1] |= m[:, 1:]
    return n

for f in sys.argv[1:]:
    im = np.pad(np.asarray(Image.open(f).convert("RGBA")).astype(int), ((1, 1), (1, 1), (0, 0)))
    name = f.rsplit("/", 1)[-1]
    if name in ("kit_bar_dark2.webp", "answer_bar.webp"):
        im[1, :, 3] = 0  # its first row is only broken dashes of magenta
        row = im[2]; row[(row[:, 3] > 0) & (row[:, :3].max(1) < 200), :3] = OUTLINE  # the second one, a mauve haze over the gold
        row = im[3]; row[:, 2] = np.minimum(row[:, 2], row[:, 1] + 6)
    r, g, b, a = (im[..., k] for k in range(4))
    rim = grow(grow(a <= 40)) & (a > 0)
    pink = rim & (np.minimum(r, b) - g > 28) & (np.maximum(r, b) > 75)
    im[pink, :3] = OUTLINE
    Image.fromarray(im[1:-1, 1:-1].astype("uint8"), "RGBA").save(f, lossless=True, exact=True)
    print(name, int(pink.sum()), "pixels")
