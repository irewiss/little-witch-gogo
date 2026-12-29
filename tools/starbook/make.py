"""Makes a star book page's assets (app/src/main/assets/stars/book). The page itself is drawn by StarBook.kt.

  python3 tools/starbook/make.py FIGURE.png        the painted hero (pale gold on black, 1024x1536) and the star places
  python3 tools/starbook/make.py --paper PAPER.png the empty blue paper every page shares, kept as it is (its
                                                    corners and fold: PAPER_* in StarBook.kt)

The words are in Ori.txt and are kept when this runs again: only its star, line, cloud and figure rows are rewritten.
The figure is not retouched: its own brightness becomes its transparency, so the black goes and the blue paper shows.
Star places: tools/constellations/data/raw.json, the sky as it is seen from the ground (the puzzle's is turned)."""
import json, math, os, sys
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'app/src/main/assets/stars/book')
W, H, K = 1024, 1536, 38 * 180 / math.pi          # the plate, and its scale: 38 px a degree
RA0, DEC0 = 82.8, 2.5                              # the middle of the plate
MOVE = (6, 44)                                     # the whole figure moved so its body meets the real stars


def place(ra, dec):
    a, d, a0, d0 = map(math.radians, (ra, dec, RA0, DEC0))
    c = math.sin(d0) * math.sin(d) + math.cos(d0) * math.cos(d) * math.cos(a - a0)
    return (W / 2 - K * math.cos(d) * math.sin(a - a0) / c,
            H / 2 - K * (math.cos(d0) * math.sin(d) - math.sin(d0) * math.cos(d) * math.cos(a - a0)) / c)


if sys.argv[1] == '--paper':
    im = Image.open(sys.argv[2]).convert('RGB')
    im.save(os.path.join(OUT, 'paper.webp'), quality=92, method=6)
    sys.exit()

im = Image.open(sys.argv[1]).convert('RGB')
alpha = im.convert('L').point(lambda v: max(0, min(255, round((v - 6) * 1.27))))
im = im.point(lambda v: min(255, round(v * 1.15)))
im.putalpha(alpha)
im.resize((800, 1200), Image.LANCZOS).save(os.path.join(OUT, 'Ori.webp'), quality=84, method=6)

con = next(c for c in json.load(open(os.path.join(ROOT, 'tools/constellations/data/raw.json'))) if c['id'] == 'Ori')
at = {s['hip']: i for i, s in enumerate(con['stars'])}
rows = [f'figure|{MOVE[0]}|{MOVE[1]}']
for s in con['stars']:
    x, y = place(s['ra'], s['dec'])
    col = {'Betelgeuse': 'FF9B6B', 'Rigel': 'A9D2FF'}.get(s['name'], 'FFF3CF')
    rows.append(f"star|{x:.0f}|{y:.0f}|{max(4, 15 - 2.3 * s['mag']):.1f}|{col}")
for ra, dec in ((83.85, -4.84), (83.86, -5.91)):   # the two ends of the sword, not in the puzzle's figure
    x, y = place(ra, dec)
    rows.append(f'star|{x:.0f}|{y:.0f}|5.5|FFF3CF')
x, y = place(83.82, -5.39)                         # the Orion Nebula
rows.append(f'cloud|{x:.0f}|{y:.0f}')
rows.append('lines|' + ' '.join(f'{at[a]}.{at[b]}' for a, b in con['edges']))
f = os.path.join(OUT, 'Ori.txt')
keep = [l for l in open(f).read().split('\n') if l and l.split('|')[0] not in ('figure', 'star', 'cloud', 'lines')] if os.path.exists(f) else []
open(f, 'w').write('\n'.join(keep + rows) + '\n')
