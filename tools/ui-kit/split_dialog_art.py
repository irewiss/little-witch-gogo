"""Splits the dialogue box art (2026-12-29): the box and its frame stretch with the screen, the circle and the leaves must not.

  git show da4235c:app/src/main/res/drawable-nodpi/kit_dialog_box.webp > box.webp      (and the same for kit_dialog_frame)
  python3 split_dialog_art.py box.webp frame.webp OUT_DIR

Writes kit_dialog_box (plain purple), kit_dialog_frame (no bits of circle), kit_dialog_circle and kit_dialog_leaves
(see-through, drawn by Modifier.kitDialogBox with their proportions locked).
The right edge of the big circle was painted under the gold border: it is rebuilt from the same circle's top (turned a quarter, or mirrored).
"""
import sys
import cv2
import numpy as np
from PIL import Image

box = np.array(Image.open(sys.argv[1]).convert("RGBA")).astype(np.float32)
frame = np.array(Image.open(sys.argv[2]).convert("RGBA")).astype(np.float32)
out = sys.argv[3]
H, W = box.shape[:2]
R, G, B = box[..., 0], box[..., 1], box[..., 2]
yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
k3 = np.ones((3, 3), np.uint8)

gold = ((G > 115) & (R > 150)).astype(np.uint8)
gold = cv2.morphologyEx(gold, cv2.MORPH_CLOSE, k3)
# The circle's brightest strokes are not gold: only the border and the side star are.
rc = np.hypot(xx - 1350, yy - 170)
gold[(rc < 128) & (yy < 285) & ~((xx > 1455) & (abs(yy - 157) < 17))] = 0
gold[(xx > 1095) & (xx < 1380) & (yy > 25) & (yy < 285)] = 0
near_gold = cv2.dilate(gold, k3, iterations=3) > 0
# Drawn art: redder than the purple. The outer band (dark outline, gold) is never touched.
solid = (box[..., 3] > 250).astype(np.uint8)
solid[[0, -1]] = 0; solid[:, [0, -1]] = 0
inside = cv2.erode(solid, cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (27, 27))) > 0
circle_zone = (xx > 1095) & inside
leaf_zone = (xx > 34) & (xx < 380) & (yy > 21) & (yy < 291)

# The purple under the art: a wide average of the purple that has nothing drawn on it.
def smooth(mask, s):
    w = cv2.GaussianBlur(mask.astype(np.float32), (0, 0), s) + 1e-6
    return np.dstack([cv2.GaussianBlur(box[..., c] * mask, (0, 0), s) / w for c in range(3)])

plain = inside & ~near_gold & ((R - B) < -18) & (R < 64) & (yy > 24) & (yy < 288)
plain &= ~((xx > 34) & (xx < 400))
near, far = smooth(plain, 22), smooth(plain, 160)       # far: under the leaves, where no plain purple is close
t = np.clip((xx - 380) / 80, 0, 1)[..., None]
bg = near * t + far * (1 - t)

def unmix(zone, colour, lo, hi):
    a = (R - bg[..., 0]) / (colour[0] - bg[..., 0])
    a = np.clip((a - lo) / (hi - lo), 0, 1) * (zone & inside)
    return a

# --- circle
CX, CY = 1350.0, 170.0
line = np.array([158, 86, 92], np.float32)
a = unmix(circle_zone, line, 0.12, 0.95)
a[near_gold] = 0
r = np.hypot(xx - CX, yy - CY)
ang = np.degrees(np.arctan2(CY - yy, xx - CX))
quarter = cv2.warpAffine(a, cv2.getRotationMatrix2D((CX, CY), -90, 1), (W, H), flags=cv2.INTER_CUBIC)
flip = cv2.warpAffine(a, np.float32([[1, 0, 0], [0, -1, 2 * CY]]), (W, H), flags=cv2.INTER_CUBIC)
rim = (r > 84) & (r < 136)                                   # inside r = 84 nothing is hidden
a_c = np.where(rim & (ang > -22) & (ang < 46), quarter, a)
a_c = np.where(rim & (ang <= -22) & (ang > -88), flip, a_c)
a_c = np.clip(a_c, 0, 1) * ((xx < 1370) | (r < 136))
x0, x1, y0, y1 = 1106, 1490, 26, 283
art = np.dstack([np.broadcast_to(line, (H, W, 3)), a_c * 255])[y0:y1, x0:x1]
Image.fromarray(art.clip(0, 255).astype(np.uint8)).save(f"{out}/kit_dialog_circle.webp", lossless=True, exact=False)

# --- leaves
leaf = np.array([112, 52, 112], np.float32)
al = unmix(leaf_zone, leaf, 0.06, 1.0)
al[near_gold] = 0
al = al * np.clip((380 - xx) / 60, 0, 1) * np.clip((yy - 24) / 26, 0, 1)   # soft top: in a tall box it ends in the open
lv = np.dstack([np.broadcast_to(leaf, (H, W, 3)), al * 255])[26:283, 34:380]
Image.fromarray(lv.clip(0, 255).astype(np.uint8)).save(f"{out}/kit_dialog_leaves.webp", lossless=True)

# --- box and frame without them
def clean(img, soft):
    wipe = inside & (((xx > 34) & (xx < 420)) | (xx > 1050)) & ~near_gold
    m = wipe.astype(np.float32)[..., None]
    res = img.copy()
    res[..., :3] = img[..., :3] * (1 - m) + bg * m
    # Bits of circle and leaf caught between the two gold lines: that strip is the same all along, so take it from the middle.
    for y0, y1, x0, x1 in ((14, 25, 140, 420), (14, 25, 1170, 1340), (286, 300, 140, 420), (286, 300, 1100, 1400)):
        res[y0:y1, x0:x1] = img[y0:y1, 700:1000].mean(axis=1, keepdims=True)
    return res

for name, img in (("box", box), ("frame", frame)):
    Image.fromarray(clean(img, 0).clip(0, 255).astype(np.uint8)).save(f"{out}/kit_dialog_{name}.webp", lossless=True)
