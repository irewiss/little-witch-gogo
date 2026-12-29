// What is where in the Kamon painting (3200 x 1600). Outlines were measured on the clean painting.
// Everything place-specific lives in this file (plus img/ash.webp and img/clean.webp): to reuse the cleaning in another
// town, swap the two paintings and this file. game.js only holds the rules and Kamon's story lines.
// The statue's wheel: where the final wave starts.
const STATUE = { x: 1054, y: 1306, tone: 'big' };
// Where Gogo walks while she follows the beam: spots lower than 'low' pull her down (clamped to top..bottom); the
// street (x from..to, spots below y) has its own floor line at 'street[3]'; everywhere else she stands on 'front'.
const WALKF = { low: 1380, top: 1220, bottom: 1575, street: [1380, 2200, 1200, 1330], front: 1530 };
const P = s => s.trim().split(/\s+/).map(q => { const [x, y] = q.split(','); return { x: +x, y: +y }; });
// Later places cover earlier ones where they overlap.
const PLACES = [
  { id: 'street', name: 'The street to the gate', poly: P('1160,1195 1700,1190 1720,1250 1930,1300 2150,1310 2150,1385 1345,1385 1160,1385'), kind: 'ground' },
  { id: 'left', name: 'The side of the house', poly: P('330,1400 520,1290 700,1260 830,1245 830,1400 660,1420 680,1475 1000,1500 1000,1600 180,1600 330,1480'), kind: 'ground' },
  { id: 'square', name: 'The square', poly: P('1000,1498 1340,1468 1345,1385 2130,1385 2130,1600 1000,1600'), kind: 'ground' },
  { id: 'corner', name: 'The foot of the stairs', poly: P('2130,1370 2330,1410 2850,1440 3000,1560 3000,1600 2130,1600'), kind: 'ground' },
  { id: 'roof', name: 'The old roof', poly: P('100,690 560,790 835,955 835,985 100,900'), kind: 'roof' },
  { id: 'house', name: 'The long house', poly: P('100,895 835,985 790,1040 780,1240 660,1265 500,1300 430,1345 330,1400 190,1400 120,1260 60,1200'), kind: 'house', wins: [[130, 945, 225, 1185], [225, 960, 316, 1185], [470, 1000, 560, 1188], [560, 1010, 640, 1188], [652, 1030, 702, 1184]] },
  { id: 'maple', name: 'The red maple', poly: P('0,640 200,600 300,680 300,750 170,880 140,1010 100,1200 0,1230'), kind: 'maple' },
  { id: 'garden', name: 'The left garden', poly: P('0,1225 150,1195 200,1290 330,1310 335,1400 335,1465 200,1560 0,1600'), kind: 'flowers' },
  { id: 'gate', name: 'The castle gate', poly: P('1330,740 1420,690 1545,640 1712,745 1665,800 1662,1195 1395,1195 1420,1000 1405,820'), kind: 'gate' },
  { id: 'mid', name: 'The little shop', poly: P('1085,900 1275,885 1440,985 1405,1060 1405,1195 1110,1195 1085,1060'), kind: 'house', wins: [[1252, 1062, 1298, 1138], [1300, 1062, 1348, 1138]] },
  { id: 'inn', name: 'The inn', poly: P('1600,1040 1880,850 2260,740 2430,640 2660,890 2560,1000 2360,1170 2340,1300 1910,1300 1610,1245'), kind: 'house', wins: [[1750, 1082, 1826, 1168], [1934, 1050, 2036, 1184], [2048, 1040, 2136, 1184], [2300, 1024, 2362, 1148], [2364, 1028, 2428, 1144]] },
  { id: 'stairs', name: 'The 212 steps', poly: P('2390,1395 2400,1290 2560,1000 2740,800 2740,740 2900,740 2960,830 3050,900 2960,1000 2900,1240 2860,1330 2850,1442'), kind: 'stairs' },
  { id: 'bush', name: 'The lavender', poly: P('2130,1375 2170,1260 2230,1180 2330,1195 2340,1395'), kind: 'flowers' },
  { id: 'right', name: 'The right garden', poly: P('2850,1445 2860,1250 2900,1100 3010,1000 3080,850 3200,800 3200,1600 3000,1600'), kind: 'flowers' },
  { id: 'statue', name: 'The statue', poly: P('770,740 830,765 930,825 950,752 1010,745 1030,800 1085,835 1185,770 1205,800 1100,890 1080,980 1135,1070 1115,1140 1100,1205 860,1205 790,1130 762,1040 800,980 885,975 925,900 890,865 815,800'), kind: 'statue' },
  { id: 'base', name: 'The foot of the statue', poly: P('640,1400 700,1300 830,1300 830,1205 1165,1205 1165,1290 1310,1310 1350,1400 1335,1462 1000,1498 680,1470'), kind: 'base' },
  { id: 'lampA', name: 'The house lantern', poly: P('695,1025 785,1025 775,1240 715,1250'), kind: 'lamp', lamp: [738, 1095], glass: [708, 1062, 772, 1130] },
  { id: 'lampB', name: 'The inn lantern', poly: P('2150,970 2285,970 2262,1090 2240,1260 2195,1260 2180,1090'), kind: 'lamp', lamp: [2213, 1045], glass: [2172, 1006, 2256, 1086] },
  { id: 'lampC', name: 'The street lantern', poly: P('1640,1055 1712,1055 1700,1235 1660,1235'), kind: 'lamp', lamp: [1677, 1098], glass: [1650, 1072, 1702, 1130] },
  { id: 'lampD', name: 'The great lantern', poly: P('2965,1030 3200,1030 3200,1130 3190,1250 3140,1260 3140,1390 3055,1390 3055,1250 3010,1240'), kind: 'lamp', lamp: [3103, 1175], glass: [3015, 1115, 3190, 1232] }
];
const Zones = [null]; // filled by buildZones: { ...place, left, total, cells, done }
const SWAY = [ // things that move once they are alive: outline, strength
  ['0,470 420,470 300,760 170,900 130,1010 100,1210 0,1230', 1], ['0,1210 150,1195 200,1290 330,1310 335,1470 180,1560 0,1600', .9], ['700,1270 830,1270 940,1330 940,1395 700,1395', .9], ['1165,1270 1300,1290 1310,1395 1165,1395', .9], ['560,690 800,690 800,900 640,800', .6], ['1130,660 1440,650 1400,1000 1240,860', .8], ['1350,1130 1540,1140 1540,1195 1350,1195', .7],
  ['2090,480 2460,440 2460,700 2150,780 2060,760', .7], ['2130,1370 2230,1180 2340,1200 2330,1395', .9], ['2850,1440 2880,1220 3040,1200 3060,1390 3200,1200 3200,1600 3000,1560', .9], ['0,0 1240,0 1240,160 650,210 400,290 180,320 0,300', 1], ['1780,0 3200,0 3200,300 2980,260 2560,180 2300,300 2160,300 1860,200', 1], ['2880,360 3120,360 3120,580 2900,560', 1],
  ['345,950 432,955 430,1195 350,1195', 1.3], ['1722,590 1802,590 1802,765 1722,765', 1.2], ['1868,1058 1914,1058 1914,1190 1868,1190', 1.2]
];
const GLASS = ['800,330 1000,360 1300,330 1640,150 1880,330 1980,560 2110,600 2080,760 1700,740 1000,730 850,730', '2380,470 2960,440 2980,640 2400,680', '335,630 570,680 570,790 335,730', '2938,655 3018,655 3018,735 2938,735', '1345,1062 1392,1062 1392,1112 1345,1112', '770,1075 802,1080 802,1165 770,1165'];
const WATER = ['705,450 762,450 772,640 700,640', '2112,460 2172,460 2190,640 2100,640'];

// ground she can walk on
const FLOOR = P('60,1585 60,1500 330,1480 560,1462 640,1500 1000,1520 1345,1492 1405,1400 1405,1262 1470,1222 1600,1215 1700,1258 1930,1312 2120,1335 2330,1430 2800,1465 2960,1585');
const depth = y => clamp((30 + (y / 3.5556 - 320) * 27 / 130) / 53.5, .4, 1.1);

// the ley line and what blocks it. It runs from the outer edge of one circle to the outer edge of the next, on the sides that face each
// other (Raphael, 2026-12-27), so it never crosses the drawing inside a circle.
const RIM = { x: 132, y: 53 }; // the outer ring of the circles on the floor (G.drawPoint draws them 128 wide, the ring adds 3%)
const rim = (cx, cy, tx, ty) => { const dx = (tx - cx) / RIM.x, dy = (ty - cy) / RIM.y, l = Math.hypot(dx, dy); return { x: cx + dx / l * RIM.x, y: cy + dy / l * RIM.y }; };
// between two circles: nearly straight, with a slight sag so that it lies on the ground
const between = (ax, ay, bx, by, sag) => { const a = rim(ax, ay, bx, by), b = rim(bx, by, ax, ay), at = t => ({ x: lerp(a.x, b.x, t), y: lerp(a.y, b.y, t) + sag * 4 * t * (1 - t) }); return [a, at(.25), at(.5), at(.75), b]; };
const LEY = {
  a: { pts: P('1054,1380 1056,1425 1060,1475'), to: 'k0' },
  b: { pts: between(1064, 1528, 418, 1508, 16), from: 'k0', to: 'k1' },
  c: { pts: between(1064, 1528, 1862, 1420, 22), from: 'k0', to: 'k2' },
  d: { pts: between(1862, 1420, 1562, 1254, 6), from: 'k2', to: 'k3' },
  e: { pts: [rim(1862, 1420, 2300, 1470), ...P('2130,1454 2300,1470 2480,1430 2600,1350 2640,1240 2690,1100 2760,960 2820,860 2800,780 2700,730 2640,690')], from: 'k2', to: null }
};
// Every one of them comes out by drawing circles around it (G.turn). tone: which bowl the beam rings with on this thing ('big' = the deep C bowl; anything else = the E flat bowl).
const KNOTS = [
  { id: 'k0', x: 1064, y: 1532, s: 118, roots: 2, look: 0 },
  { id: 'k1', x: 418, y: 1512, s: 132, roots: 3, look: 1 },
  { id: 'k2', x: 1862, y: 1424, s: 128, roots: 3, look: 2 },
  { id: 'k3', x: 1562, y: 1258, s: 190, roots: 4, look: 3, armor: 2, tone: 'big' }
];
const FINDS = [
  { kind: 'mint', x: 640, y: 1432 }, { kind: 'mint', x: 1652, y: 1392 }, { kind: 'mint', x: 2520, y: 1512 },
  { kind: 'bunny', x: 2090, y: 1540 }, { kind: 'bunny', baby: 1, x: 212, y: 1535 }, { kind: 'bunny', baby: 1, x: 1236, y: 1440 }, { kind: 'bunny', baby: 1, x: 2905, y: 1520 }
];
// What Gogo says when a place is saved (placeholders until Raphael writes his own). A place without a line stays quiet.
const SAY = {
  house: 'The lights are on again!', roof: 'Look at all that ash coming down!', maple: 'The maple still has its red leaves!', garden: 'The flowers were still alive under there!',
  gate: 'I can see the castle gate again!', mid: 'The little shop looks like new!', inn: 'The whole inn is lit up!', stairs: 'All 212 steps are clean!', bush: 'I can smell the lavender from here!',
  right: 'Look at all these flowers!', statue: 'There you are! You had ash all over your face.', square: 'I can see the ground again!', lampA: 'That lantern still works!', lampD: 'The great lantern still works!'
};

function buildVillage(noise) {
  const W = Ash.W, H = Ash.H, cv = () => { const c = document.createElement('canvas'); c.width = W; c.height = H; const x = c.getContext('2d', { willReadFrequently: true }); x.scale(W / WW, H / WH); return [c, x]; }, path = (x, p) => { x.beginPath(); p.forEach((q, i) => i ? x.lineTo(q.x, q.y) : x.moveTo(q.x, q.y)); x.closePath(); };
  // which place each cell belongs to
  Zones.length = 1; const [, zx] = cv(); PLACES.forEach((p, i) => { path(zx, p.poly); zx.fillStyle = `rgb(${(i + 1) * 8},0,0)`; zx.fill(); Zones.push({ ...p, total: 0, left: 0, done: false, list: [] }); });
  const zd = zx.getImageData(0, 0, W, H).data; for (let i = 0; i < W * H; i++) { const v = zd[i * 4]; if (zd[i * 4 + 3] > 250 && v % 8 === 0 && v > 0) { const z = v / 8; Ash.zone[i] = z; Zones[z].total++; Zones[z].list.push(i); } } Zones.forEach(z => { if (z) { z.left = z.total; let sx = 0, sy = 0; for (const k of z.list) { sx += k % W; sy += k / W | 0; } z.cx = sx / z.total * 4; z.cy = sy / z.total * 4; } });
  // static map: r = sways, g = lamps and windows, b = water
  const info = new Uint8Array(W * H * 4), layer = (ch, L, blur) => { const [c, x] = cv(); x.fillStyle = '#fff'; for (const [s, v] of L) { x.globalAlpha = Math.min(1, v / 1.3); path(x, typeof s === 'string' ? P(s) : s); x.fill(); } const [c2, x2] = cv(); x2.setTransform(1, 0, 0, 1, 0, 0); if (blur && 'filter' in x2) x2.filter = `blur(${blur}px)`; x2.drawImage(c, 0, 0); const d = x2.getImageData(0, 0, W, H).data; for (let i = 0; i < W * H; i++) info[i * 4 + ch] = d[i * 4 + 3]; };
  const box = ([a, b, c, d]) => [{ x: a, y: b }, { x: c, y: b }, { x: c, y: d }, { x: a, y: d }], gl = GLASS.map(s => [s, 1.3]); for (const p of PLACES) { p.wins?.forEach(w => gl.push([box(w), 1.3])); if (p.glass) gl.push([box(p.glass), 1.3]); } layer(0, SWAY, 5); layer(1, gl, 0); layer(2, WATER.map(s => [s, 1.3]), 2); for (let i = 0; i < W * H; i++) info[i * 4 + 3] = 255;
  // how deep the ash lies
  const N = (x, y) => noise.f[((y | 0) & 255) * 256 + ((x | 0) & 255)]; const bumps = [...KNOTS.map(k => [k.x, k.y - 6, 120 * (k.s / 125), 58 * (k.s / 125), 1.5]), ...FINDS.map(f => [f.x, f.y - 6, 92, 46, 1.5]), [900, 1420, 260, 40, .6], [1230, 1430, 150, 40, .7], [250, 1540, 190, 50, .8], [2280, 1430, 150, 40, .7], [2700, 1450, 260, 40, .6], [560, 1330, 160, 40, .7], [1990, 1330, 190, 36, .6], [1200, 1330, 80, 60, .5]];
  const gz = new Set(['street', 'left', 'square', 'corner', 'base']), si = PLACES.findIndex(p => p.id === 'stairs') + 1, bi = PLACES.findIndex(p => p.id === 'base') + 1; Ash.leftAll = W * H;
  for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) { const k = y * W + x, X = x * 4, Y = y * 4, z = Ash.zone[k]; let a = 1; if (z && gz.has(Zones[z].id) || Y > 1500) { let d = smooth(.42, .85, N(x * .9, y * 1.7)) * .75; if (z === bi) d = Y > 1360 ? d * .8 : 0; for (const b of bumps) { const u = (X - b[0]) / b[2], v = (Y - b[1]) / b[3], r = u * u + v * v; if (r < 1) d = Math.max(d, b[4] * (1 - r) * (1 - r * .3)); } d *= .82 + .36 * N(x * 3, y * 4); a += Math.min(1, d); } else if (z === si) a += smooth(.5, .8, N(x, y * 2)) * .35; Ash.amt[k] = Math.min(2, a); }
  for (let pass = 0; pass < 8; pass++) { const s = Ash.amt.slice(), d = pass % 2 ? W : 1; for (let y = 290; y < H; y++) for (let x = 4; x < W - 4; x++) { const k = y * W + x; let t = 0, n = 0; for (let j = -4; j <= 4; j++) { const q = k + j * d; if (q < s.length) { t += s[q]; n++; } } Ash.amt[k] = Math.max(1, t / n); } }
  Ash.y0 = 0; Ash.y1 = H - 1; return { data: info, w: W, h: H };
}
function inFloor(p) { let r = false; for (let i = 0, j = FLOOR.length - 1; i < FLOOR.length; j = i++) { const a = FLOOR[i], b = FLOOR[j]; if ((a.y > p.y) !== (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) r = !r; } return r; }
function onFloor(p) { if (inFloor(p)) return p; let bd = 1e9, B = p; for (let i = 0, j = FLOOR.length - 1; i < FLOOR.length; j = i++) { const a = FLOOR[j], b = FLOOR[i], dx = b.x - a.x, dy = b.y - a.y, t = clamp(((p.x - a.x) * dx + (p.y - a.y) * dy) / (dx * dx + dy * dy)), q = { x: a.x + dx * t, y: a.y + dy * t }, d = dist(p, q); if (d < bd) { bd = d; B = q; } } return B; }
