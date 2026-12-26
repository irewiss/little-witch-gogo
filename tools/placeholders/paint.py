# Placeholder paintings for the 20 new towns (until Raphael's art): one 1672x941 scene per town, by region.
import sys, math, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

W, H = 1672, 941
FEET_Y = 745; CIRCLE = (836, 690); RX, RY = 400, 100
# The two small circles of a town, on their own stone slabs behind the plaza (SmallCircles.kt has the same numbers).
# High enough that the Pen's chest, bottom left on the screen, covers none of them on a 16:9 to 20:9 phone.
SMALL = ((268, 580), (1404, 580)); SRX, SRY = 105, 26
# Towns with one small circle instead of two (left for an even id, right for an odd one), as in SmallCircles.TWO.
ONE_SMALL = {1, 6, 7, 10, 12, 15, 17, 21, 23}
def small_slabs(town): return SMALL if town not in ONE_SMALL else (SMALL[town % 2],)
GROUND = 0.55   # where the ground starts, as a share of the height: above the slabs

def noise1(n, seed, octaves=5, base=0.006):
    rnd = np.random.RandomState(seed)
    x = np.arange(n, dtype=np.float32)
    out = np.zeros(n, np.float32); amp = 1.0; tot = 0
    for o in range(octaves):
        f = base * (2 ** o); ph = rnd.rand() * 1000
        k = np.floor(x * f + ph); fr = x * f + ph - k
        a = np.sin(k * 12.9898 + seed) * 43758.5453; a = a - np.floor(a)
        b = np.sin((k + 1) * 12.9898 + seed) * 43758.5453; b = b - np.floor(b)
        t = fr * fr * (3 - 2 * fr)
        out += amp * (a + (b - a) * t); tot += amp; amp *= 0.5
    return out / tot

def lerp(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

def grad(img, top, mid, bot, y0=0, y1=H):
    d = ImageDraw.Draw(img)
    for y in range(y0, y1):
        t = (y - y0) / max(1, (y1 - y0 - 1))
        c = lerp(top, mid, t * 2) if t < 0.5 else lerp(mid, bot, (t - 0.5) * 2)
        d.line([(0, y), (W, y)], fill=c)

def ridge(img, seed, ybase, amp, col, base=0.004, octaves=5, blur=0):
    lay = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    n = noise1(W, seed, octaves, base)
    pts = [(x, ybase - amp * n[x]) for x in range(W)] + [(W, H), (0, H)]
    d.polygon(pts, fill=col + (255,))
    if blur: lay = lay.filter(ImageFilter.GaussianBlur(blur))
    img.alpha_composite(lay)
    return n

def tree_round(d, x, y, r, cols, rnd):
    for k in range(7):
        ox = rnd.uniform(-r * 0.6, r * 0.6); oy = rnd.uniform(-r * 0.5, r * 0.3); rr = r * rnd.uniform(0.45, 0.8)
        c = cols[rnd.randrange(len(cols))]
        d.ellipse([x + ox - rr, y + oy - rr, x + ox + rr, y + oy + rr], fill=c)

def conifer(d, x, y, h, col, snow=None):
    w = h * 0.38
    for k in range(4):
        top = y - h + k * h * 0.2; bw = w * (0.45 + k * 0.2)
        d.polygon([(x, top), (x - bw, top + h * 0.38), (x + bw, top + h * 0.38)], fill=col)
        if snow: d.polygon([(x, top), (x - bw * 0.55, top + h * 0.16), (x + bw * 0.55, top + h * 0.16)], fill=snow)
    d.rectangle([x - w * 0.07, y - h * 0.15, x + w * 0.07, y], fill=(40, 30, 28))

def house(d, x, y, w, h, wall, roof, lit=(255, 214, 140), snow=None):
    d.rectangle([x - w / 2, y - h, x + w / 2, y], fill=wall)
    d.polygon([(x - w * 0.62, y - h), (x, y - h - h * 0.55), (x + w * 0.62, y - h)], fill=roof)
    if snow: d.polygon([(x - w * 0.62, y - h), (x, y - h - h * 0.55), (x + w * 0.62, y - h), (x + w * 0.5, y - h + h * 0.08), (x - w * 0.5, y - h + h * 0.08)], fill=snow)
    ww = w * 0.16
    for k in (-1, 1):
        d.rectangle([x + k * w * 0.22 - ww / 2, y - h * 0.65, x + k * w * 0.22 + ww / 2, y - h * 0.65 + ww * 1.2], fill=lit)

def torii(d, x, y, h, col):
    w = h * 0.9
    d.rectangle([x - w * 0.36, y - h, x - w * 0.28, y], fill=col); d.rectangle([x + w * 0.28, y - h, x + w * 0.36, y], fill=col)
    d.polygon([(x - w * 0.6, y - h * 0.98), (x + w * 0.6, y - h * 0.98), (x + w * 0.52, y - h * 0.9), (x - w * 0.52, y - h * 0.9)], fill=col)
    d.rectangle([x - w * 0.45, y - h * 0.78, x + w * 0.45, y - h * 0.72], fill=col)

def pagoda(d, x, y, h, col, roof):
    for k in range(4):
        lh = h / 4.6; yy = y - k * lh * 1.1; w = h * (0.32 - k * 0.05)
        d.rectangle([x - w * 0.6, yy - lh * 0.75, x + w * 0.6, yy], fill=col)
        d.polygon([(x - w, yy - lh * 0.7), (x + w, yy - lh * 0.7), (x + w * 0.6, yy - lh * 1.05), (x - w * 0.6, yy - lh * 1.05)], fill=roof)
    d.line([(x, y - h * 0.98), (x, y - h * 1.15)], fill=roof, width=4)

def plaza(img, stone_a, stone_b, rnd, town):
    lay = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    cx, cy = CIRCLE
    d.ellipse([cx - RX * 1.18, cy - RY * 1.3, cx + RX * 1.18, cy + RY * 1.4], fill=stone_a + (255,))
    d.ellipse([cx - RX * 1.06, cy - RY * 1.12, cx + RX * 1.06, cy + RY * 1.16], fill=stone_b + (255,))
    # flagstones
    for k in range(22):
        a = rnd.uniform(0, 2 * math.pi); r = rnd.uniform(0.3, 1.0)
        x = cx + math.cos(a) * RX * 1.1 * r; y = cy + math.sin(a) * RY * 1.15 * r
        s = rnd.uniform(20, 46)
        c = lerp(stone_a, stone_b, rnd.random())
        d.ellipse([x - s, y - s * 0.26, x + s, y + s * 0.26], fill=lerp(c, (60, 54, 50), 0.12))
    lay = lay.filter(ImageFilter.GaussianBlur(1.2))
    img.alpha_composite(lay)
    # the small slabs, with no ring: the game draws their circles, since not every town has both
    lay = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    for sx, sy in small_slabs(town):
        d.ellipse([sx - SRX * 1.25, sy - SRY * 1.3, sx + SRX * 1.25, sy + SRY * 1.5], fill=stone_a + (255,))
        d.ellipse([sx - SRX * 1.13, sy - SRY * 1.15, sx + SRX * 1.13, sy + SRY * 1.2], fill=stone_b + (255,))
        for k in range(9):
            a = k * 0.7 + sx; q = 0.35 + 0.6 * ((k * 37) % 10) / 10
            x = sx + math.cos(a) * SRX * q; y = sy + math.sin(a) * SRY * q; w = 9 + (k * 13) % 12
            d.ellipse([x - w, y - w * 0.26, x + w, y + w * 0.26], fill=lerp(lerp(stone_a, stone_b, 0.5), (60, 54, 50), 0.12))
    img.alpha_composite(lay.filter(ImageFilter.GaussianBlur(1.0)))
    # the circle: a ring of runes, faint (the game lights it)
    lay = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    for rr, wd in ((1.0, 5), (0.86, 3), (0.42, 3)):
        d.ellipse([cx - RX * rr, cy - RY * rr, cx + RX * rr, cy + RY * rr], outline=(255, 236, 200, 110), width=wd)
    for k in range(24):
        a = k * 2 * math.pi / 24
        x = cx + math.cos(a) * RX * 0.93; y = cy + math.sin(a) * RY * 0.93
        d.line([(x - 6, y), (x + 6, y)], fill=(255, 236, 200, 120), width=3)
        d.line([(x, y - 3), (x, y + 3)], fill=(255, 236, 200, 120), width=2)
    img.alpha_composite(lay.filter(ImageFilter.GaussianBlur(0.8)))

PAL = {
    'FOREST': dict(sky=((126, 170, 196), (196, 214, 200), (236, 222, 186)), far=(118, 146, 150), mid=(70, 104, 84), near=(42, 70, 50), ground=(86, 104, 66), stone=((150, 140, 120), (176, 166, 144))),
    'COAST': dict(sky=((92, 160, 214), (170, 212, 230), (246, 230, 200)), far=(126, 160, 176), mid=(90, 128, 120), near=(196, 176, 130), ground=(214, 194, 150), stone=((170, 160, 140), (198, 188, 166))),
    'SNOW': dict(sky=((118, 146, 196), (186, 202, 228), (232, 228, 236)), far=(178, 192, 216), mid=(120, 140, 170), near=(226, 234, 244), ground=(232, 238, 246), stone=((150, 156, 170), (182, 188, 200))),
    'BLOSSOM': dict(sky=((150, 170, 214), (230, 206, 222), (250, 226, 206)), far=(170, 160, 186), mid=(108, 130, 96), near=(74, 104, 70), ground=(112, 132, 84), stone=((166, 150, 138), (192, 176, 164))),
}

def paint(town, region, seed, out):
    rnd = random.Random(seed)
    P = PAL[region]
    img = Image.new('RGBA', (W, H))
    s = P['sky']
    # time of day varies a little per town
    warm = rnd.uniform(-0.15, 0.25)
    sky = tuple(lerp(c, (255, 190, 150), max(0, warm) * (i / 2)) for i, c in enumerate(s))
    grad(img, sky[0], sky[1], sky[2], 0, H)
    # sun glow
    sx = rnd.uniform(0.2, 0.8) * W; sy = rnd.uniform(0.12, 0.3) * H
    glow = Image.new('RGBA', (W, H), (0, 0, 0, 0)); gd = ImageDraw.Draw(glow)
    gd.ellipse([sx - 160, sy - 160, sx + 160, sy + 160], fill=(255, 246, 220, 120))
    img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(70)))
    # far mountains
    if region == 'SNOW':
        n = ridge(img, seed + 1, 0.48 * H, 0.36 * H, P['far'], base=0.0025, blur=1.5)
        # snow caps: lighter overlay on the top band of the ridge
        lay = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
        pts = [(x, 0.48 * H - 0.36 * H * n[x]) for x in range(W)]
        pts2 = [(x, 0.48 * H - 0.36 * H * n[x] + 26 + 18 * math.sin(x * 0.03)) for x in range(W - 1, -1, -1)]
        d.polygon(pts + pts2, fill=(250, 252, 255, 230)); img.alpha_composite(lay.filter(ImageFilter.GaussianBlur(2)))
    else:
        ridge(img, seed + 1, 0.46 * H, 0.18 * H, P['far'], base=0.003, blur=2)
    ridge(img, seed + 2, 0.53 * H, 0.10 * H, P['mid'] if region != 'COAST' else (110, 150, 150), base=0.005, blur=1)
    d = ImageDraw.Draw(img)
    if region == 'COAST':
        # the sea
        hy = int(0.43 * H)
        sea = Image.new('RGBA', (W, H), (0, 0, 0, 0)); sd = ImageDraw.Draw(sea)
        for y in range(hy, int(0.63 * H)):
            t = (y - hy) / (0.22 * H)
            sd.line([(0, y), (W, y)], fill=lerp((70, 150, 190), (40, 190, 186), t) + (255,))
        for k in range(160):
            y = rnd.uniform(hy + 4, 0.73 * H); x = rnd.uniform(0, W); l = rnd.uniform(10, 60) * (0.4 + (y - hy) / (0.22 * H))
            sd.line([(x, y), (x + l, y)], fill=(230, 250, 255, 150), width=2)
        img.alpha_composite(sea)
        d = ImageDraw.Draw(img)
        # a lighthouse and boats
        lx = rnd.choice([0.12, 0.85]) * W
        d.polygon([(lx - 22, hy + 10), (lx + 22, hy + 10), (lx + 14, hy - 150), (lx - 14, hy - 150)], fill=(236, 230, 220))
        for k in range(3): d.rectangle([lx - 20 + k * 2, hy - 120 + k * 45, lx + 20 - k * 2, hy - 104 + k * 45], fill=(200, 70, 70))
        d.rectangle([lx - 18, hy - 178, lx + 18, hy - 150], fill=(255, 226, 150))
        for k in range(rnd.randint(2, 4)):
            bx = rnd.uniform(0.25, 0.75) * W; by = hy + rnd.uniform(14, 60)
            d.polygon([(bx - 34, by), (bx + 34, by), (bx + 24, by + 12), (bx - 24, by + 12)], fill=(120, 80, 60))
            d.polygon([(bx, by - 46), (bx, by - 2), (bx + 28, by - 6)], fill=(240, 236, 226))
        # the beach
        ridge(img, seed + 3, 0.59 * H, 0.05 * H, P['near'], base=0.004)
        d = ImageDraw.Draw(img)
    # village houses on the middle ground
    hy0 = 0.53 * H if region != 'COAST' else 0.565 * H
    nh = rnd.randint(5, 9)
    for k in range(nh):
        x = rnd.uniform(0.05, 0.95) * W
        if abs(x - CIRCLE[0]) < 280: continue
        hh = rnd.uniform(40, 70)
        wall = (220, 204, 180) if region != 'SNOW' else (196, 170, 140)
        roof = rnd.choice([(120, 60, 50), (70, 80, 110), (90, 70, 60)])
        house(d, x, hy0 + rnd.uniform(-8, 10), hh * 1.3, hh, wall, roof, snow=(250, 252, 255) if region == 'SNOW' else None)
    # landmark
    if region == 'FOREST': torii(d, rnd.choice([0.2, 0.78]) * W, 0.63 * H, 170, (196, 62, 48))
    if region == 'BLOSSOM': pagoda(d, rnd.choice([0.18, 0.8]) * W, 0.59 * H, 240, (150, 70, 60), (60, 50, 60))
    if region == 'SNOW':
        hx = rnd.choice([0.18, 0.82]) * W
        house(d, hx, 0.56 * H, 150, 100, (150, 110, 80), (90, 60, 50), lit=(255, 200, 120), snow=(252, 252, 255))
    # trees
    if region in ('FOREST', 'BLOSSOM', 'SNOW'):
        lay = Image.new('RGBA', (W, H), (0, 0, 0, 0)); ld = ImageDraw.Draw(lay)
        for k in range(46 if region == 'FOREST' else 26):
            x = rnd.uniform(-0.02, 1.02) * W
            if abs(x - CIRCLE[0]) < 330 and rnd.random() < 0.85: continue
            y = rnd.uniform(0.53, 0.63) * H
            if region == 'FOREST':
                if rnd.random() < 0.5: conifer(ld, x, y, rnd.uniform(150, 300), lerp(P['near'], (20, 40, 30), rnd.random() * 0.5))
                else:
                    ld.rectangle([x - 6, y - 90, x + 6, y], fill=(60, 44, 36)); tree_round(ld, x, y - 120, rnd.uniform(50, 90), [(52, 92, 58), (66, 112, 64), (40, 74, 48)], rnd)
            elif region == 'SNOW':
                conifer(ld, x, y, rnd.uniform(130, 260), (40, 62, 64), snow=(246, 250, 255))
            else:
                ld.line([(x, y), (x + rnd.uniform(-10, 10), y - 110)], fill=(70, 50, 50), width=10)
                tree_round(ld, x, y - 140, rnd.uniform(60, 100), [(246, 180, 206), (236, 156, 190), (252, 206, 222), (226, 140, 176)], rnd)
        img.alpha_composite(lay)
        d = ImageDraw.Draw(img)
    # ground
    g = P['ground']
    ground = Image.new('RGBA', (W, H), (0, 0, 0, 0)); gd = ImageDraw.Draw(ground)
    for y in range(int(GROUND * H), H):
        t = (y - GROUND * H) / ((1 - GROUND) * H)
        gd.line([(0, y), (W, y)], fill=lerp(g, lerp(g, (30, 30, 30), 0.35), t) + (255,))
    img.alpha_composite(ground)
    plaza(img, P['stone'][0], P['stone'][1], rnd, town)
    d = ImageDraw.Draw(img)
    # foreground tufts / rocks
    for k in range(40):
        x = rnd.uniform(0, W); y = rnd.uniform(0.86, 1.0) * H
        if abs(x - CIRCLE[0]) < RX * 1.3 and y < CIRCLE[1] + RY * 1.6: continue
        c = lerp(g, (20, 30, 20), rnd.uniform(0.2, 0.5)) if region != 'SNOW' else (210, 220, 236)
        r = rnd.uniform(10, 30)
        d.ellipse([x - r, y - r * 0.5, x + r, y + r * 0.5], fill=c)
    if region == 'BLOSSOM':
        for k in range(160):
            x = rnd.uniform(0, W); y = rnd.uniform(0.3, 1.0) * H; r = rnd.uniform(2, 5)
            d.ellipse([x - r, y - r * 0.6, x + r, y + r * 0.6], fill=(250, 196, 214))
    # soft grain and vignette
    arr = np.asarray(img.convert('RGB')).astype(np.int16)
    noise = np.random.RandomState(seed).randint(-6, 7, (H, W, 1)).astype(np.int16)
    arr = np.clip(arr + noise, 0, 255).astype(np.uint8)
    out_img = Image.fromarray(arr)
    yy, xx = np.mgrid[0:H, 0:W]
    v = 1 - 0.28 * (((xx - W / 2) / (W / 2)) ** 2 * 0.6 + ((yy - H * 0.55) / (H * 0.6)) ** 2 * 0.4)
    arr = (np.asarray(out_img).astype(np.float32) * np.clip(v, 0.6, 1)[..., None]).astype(np.uint8)
    out_img = Image.fromarray(arr).filter(ImageFilter.SMOOTH)
    out_img.save(out, 'WEBP', quality=80, method=4)

if __name__ == '__main__':
    import json
    towns = json.loads(sys.argv[1])
    for tid, region in towns:
        paint(tid, region, 1000 + tid * 7, f"{sys.argv[2]}/town_{tid}.webp")
        print('ok', tid, region)
