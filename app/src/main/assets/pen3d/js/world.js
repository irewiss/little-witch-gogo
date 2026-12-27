// The world inside the magic chest: a wide oval pen on a stone terrace above a miniature city where it is
// always night. The ground is one painted picture (light, paths and soft shadows are painted in), the objects
// have storybook shading and ink lines (look.js), and the city behind stays pale and misty so the critters stand out.
import * as THREE from 'three';
import { E, RIGHT } from './engine.js';
import { TX } from './tex.js';
import { toonMat, ink, INK } from './look.js';
import { rnd, TAU, clamp, lerp, damp } from './util.js';

// Places are given as (u, v): u metres to the right on screen, v metres towards the viewer, from the middle of the pen.
const R2 = Math.SQRT1_2, CX = 8, CZ = 8;
export const xz = (u, v) => ({ x: CX + (u + v) * R2, z: CZ + (v - u) * R2 });
export const uv = (x, z) => [(x - CX - z + CZ) * R2, (x - CX + z - CZ) * R2];
export const PU = 10, PV = 6, WALL = 1.15; // half width and half depth of the pen; the magic wall stands a little outside the fence
const rad = (x, z) => { const [u, v] = uv(x, z); return Math.pow(Math.pow(Math.abs(u) / PU, 2.3) + Math.pow(Math.abs(v) / PV, 2.3), 1 / 2.3); }; // 1 on the fence
const rim = (a, k = 1) => { const c = Math.cos(a), s = Math.sin(a), r = k / Math.pow(Math.pow(Math.abs(c) / PU, 2.3) + Math.pow(Math.abs(s) / PV, 2.3), 1 / 2.3); return [c * r, s * r]; };
export const inPen = (x, z, m = 0) => rad(x, z) < 1 - m / PV;
export function clampPen(x, z, m = .6) { const r = rad(x, z), k = 1 - m / PV; if (r <= k) return [x, z]; return [CX + (x - CX) * k / r, CZ + (z - CZ) * k / r]; }
// bounce a flying thing off an oval wall; returns true when it hit
export function wallBounce(o, k = WALL, keep = .6) {
  const r = rad(o.x, o.z); if (r < k) return false; const [u, v] = uv(o.x, o.z); let nu = u / (PU * PU), nv = v / (PV * PV); const l = Math.hypot(nu, nv) || 1; nu /= l; nv /= l;
  const nx = (nu + nv) * R2, nz = (nv - nu) * R2, vn = o.vx * nx + o.vz * nz; if (vn > 0) { o.vx -= (1 + keep) * vn * nx; o.vz -= (1 + keep) * vn * nz; }
  const s = (k - .002) / r; o.x = CX + (o.x - CX) * s; o.z = CZ + (o.z - CZ) * s; return true;
}

export const HOME = { ...xz(0, -1.55), y: 0 }; // where the camera rests
export const RING = { ...xz(0, -3.05), h: 2.1, top: .6, post: 1.45, rope: [.94, 1.24, 1.54] };
export const POND = { ...xz(6.5, -1.9), r: 1.6 };
export const TRAMP = { ...xz(3.5, 3.0), r: 1.0, y: .46, sag: 0, sv: 0 };
export const CANNON = { ...xz(.2, 4.75), yaw: 0, load: null, t: 0, recoil: 0 };
export const DISCO = { ...xz(-6.2, -1.6), s: 2.9, on: 0 };
export const BEDS = [xz(-5.6, 3.1), xz(-3.9, 4.3)];
export const HOUSE = { ...xz(-8.55, .1), u: -8.55, v: .1 }; // the mushroom house where critters go to bed (bed.js)
export const STOOLS = [xz(-7.3, 1.35), xz(4.7, -4.3)];
export const PEDESTAL = xz(-4.1, -4.4);
export const LOG = xz(6.4, 3.1);
export const SEESAW = { ...xz(-2.2, 2.2), a: 0, av: 0, MAX: .24, seat: [null, null] }; // plank along screen-right
export const PINATA = { ...xz(8.9, .9), hy: 2.7, L: 1.05, dx: 0, dz: 0, vx: 0, vz: 0, hits: 0, alive: true, t: 0 };
export const W = { disco: null, mats: {}, t: 0, dim: 0, ringLight: 0, bills: [] };

const toon = (color, o = {}) => toonMat({ color, ...o });
function add(m, x = 0, y = 0, z = 0) { m.position.set(x, y, z); E.scene.add(m); return m; }

// a painted picture standing up in the world, facing the camera like the critters
const loader = new THREE.TextureLoader();
export function tex(url) { const t = loader.load(url); t.colorSpace = THREE.SRGBColorSpace; t.anisotropy = 4; return t; }
export function billboard(url, h, x, z, aspect, y = 0) {
  const g = new THREE.PlaneGeometry(h * aspect, h); g.translate(0, h / 2, 0);
  const m = new THREE.Mesh(g, new THREE.MeshBasicMaterial({ map: tex(url), transparent: true, alphaTest: .35, toneMapped: false }));
  m.quaternion.copy(E.cam.quaternion); m.position.set(x, y, z); E.scene.add(m); W.bills.push(m); return m;
}

const MIST = '#40397a', LANT = [[-2.62, 1], [-2.0, 1], [-1.14, 1], [-.52, 1], [2.98, 0], [.16, 0]]; // lantern angles around the fence (negative = far side)
export function buildWorld() {
  const S = E.scene; S.background = new THREE.Color(MIST);
  W.hemi = new THREE.HemisphereLight('#efe8ff', '#b7a6e0', 1.5); S.add(W.hemi);
  const sun = W.moon = new THREE.DirectionalLight('#fff3dc', 1.75); sun.position.set(-6, 14, 7); S.add(sun, sun.target);
  buildCity(); buildGround(); buildFence(); buildLanterns(); buildPond(); buildTramp(); buildCannon(); buildDisco(); buildDecor(); buildSky();
}

// ---------------- the painted ground ----------------
const GW = 25, GH = 16, SX = 2048 / GW, SY = 1024 / GH; // metres and pixels
function buildGround() {
  const c = document.createElement('canvas'); c.width = 2048; c.height = 1024; const g = c.getContext('2d');
  const X = u => (u + GW / 2) * SX, Y = v => (v + GH / 2) * SY;
  const oval = k => { g.beginPath(); for (let i = 0; i <= 120; i++) { const [u, v] = rim(i / 120 * TAU, k); g.lineTo(X(u), Y(v)); } g.closePath(); };
  const soft = (u, v, ru, rv, col, a) => { g.save(); g.translate(X(u), Y(v)); g.scale(ru * SX, rv * SY); const gr = g.createRadialGradient(0, 0, 0, 0, 0, 1); gr.addColorStop(0, `rgba(${col},${a})`); gr.addColorStop(.55, `rgba(${col},${a * .55})`); gr.addColorStop(1, `rgba(${col},0)`); g.fillStyle = gr; g.beginPath(); g.arc(0, 0, 1, 0, TAU); g.fill(); g.restore(); };
  // the terrace: big quiet flagstones, low contrast
  g.save(); oval(1.16); g.clip(); g.fillStyle = '#7d73a6'; g.fillRect(0, 0, 2048, 1024);
  for (let ring = 0; ring < 3; ring++) { const k0 = 1.0 + ring * .058, n = 74 + ring * 4; for (let i = 0; i < n; i++) { const a0 = (i + (ring % 2) * .5) / n * TAU, a1 = a0 + TAU / n; const q = [rim(a0 + .006, k0 + .004), rim(a1 - .006, k0 + .004), rim(a1 - .006, k0 + .052), rim(a0 + .006, k0 + .052)]; const l = rnd(-6, 6); g.fillStyle = `rgb(${146 + l},${136 + l},${184 + l})`; g.beginPath(); q.forEach(([u, v]) => g.lineTo(X(u), Y(v))); g.closePath(); g.fill(); } }
  g.restore();
  // the meadow
  g.save(); oval(1); g.clip(); g.fillStyle = '#7fbf63'; g.fillRect(0, 0, 2048, 1024);
  for (let i = 0; i < 110; i++) { const [u, v] = [rnd(-PU, PU), rnd(-PV, PV)]; soft(u, v, rnd(.8, 2.4), rnd(.6, 1.6), Math.random() < .5 ? '110,176,88' : '158,214,116', .5); }
  soft(0, 1.2, 8.5, 5, '214,238,140', .42); // a pool of warm light in the middle
  for (const [a] of LANT) { const [u, v] = rim(a, .93); soft(u, v, 3, 2.2, '255,214,120', .6); }
  // worn earth: around the ring, and little paths to the toys
  g.lineCap = g.lineJoin = 'round'; const path = (pts, w, col) => { g.strokeStyle = col; g.lineWidth = w * SY; g.beginPath(); g.moveTo(X(pts[0][0]), Y(pts[0][1])); for (let i = 1; i < pts.length - 1; i++) { const m = [(pts[i][0] + pts[i + 1][0]) / 2, (pts[i][1] + pts[i + 1][1]) / 2]; g.quadraticCurveTo(X(pts[i][0]), Y(pts[i][1]), X(m[0]), Y(m[1])); } const e = pts[pts.length - 1]; g.lineTo(X(e[0]), Y(e[1])); g.stroke(); };
  const trails = [[[-4.6, -3.2], [-3, -.4], [0, 1.15], [3, -.4], [4.4, -2.6]], [[0, 1.2], [.6, 2.4], [.2, 4.2]], [[-4.4, -.8], [-3, .2], [-1, .9]], [[1.6, .6], [3.6, .6], [7.6, .7]]];
  for (const [w, col] of [[1.25, 'rgba(196,190,112,.5)'], [.85, 'rgba(226,198,134,.85)']]) for (const t of trails) path(t, w, col);
  for (let i = 0; i < 140; i++) { const t = trails[i % 4], j = Math.floor(rnd(t.length - 1)), k = Math.random(), u = lerp(t[j][0], t[j + 1][0], k) + rnd(-.35, .35), v = lerp(t[j][1], t[j + 1][1], k) + rnd(-.3, .3); g.fillStyle = Math.random() < .5 ? 'rgba(190,156,98,.45)' : 'rgba(246,226,172,.6)'; g.beginPath(); g.ellipse(X(u), Y(v), rnd(2, 5), rnd(2, 4), 0, 0, TAU); g.fill(); }
  // tufts of grass, in small groups, two tones: enough to read as grass, quiet enough to see the critters
  for (let i = 0; i < 150; i++) { const u0 = rnd(-PU, PU), v0 = rnd(-PV, PV); const dark = Math.random() < .55; for (let k = 0; k < 4; k++) { const x = X(u0) + (k - 1.5) * 6 + rnd(-1, 1), y = Y(v0) + rnd(-2, 2), h = rnd(12, 20); g.strokeStyle = dark ? 'rgba(74,140,70,.75)' : 'rgba(196,236,140,.8)'; g.lineWidth = 3; g.beginPath(); g.moveTo(x, y); g.quadraticCurveTo(x + (k - 1.5) * 1.5, y - h * .6, x + (k - 1.5) * 4, y - h); g.stroke(); } }
  for (let i = 0; i < 46; i++) { const a = rnd(TAU), [u, v] = rim(a, rnd(.8, .96)), col = ['#fff6e0', '#ffc6e0', '#ffe27a', '#dccbff'][i % 4], x = X(u), y = Y(v); g.fillStyle = col; for (let k = 0; k < 5; k++) { const b = k / 5 * TAU; g.beginPath(); g.ellipse(x + Math.cos(b) * 5, y + Math.sin(b) * 6, 4, 5, 0, 0, TAU); g.fill(); } g.fillStyle = '#f0a63a'; g.beginPath(); g.ellipse(x, y, 3, 4, 0, 0, TAU); g.fill(); }
  oval(1); g.lineWidth = 60; g.strokeStyle = 'rgba(52,110,74,.28)'; g.stroke(); g.lineWidth = 26; g.strokeStyle = 'rgba(52,100,74,.35)'; g.stroke(); // darker grass at the foot of the fence
  g.restore();
  // soft shadows under everything that stands still
  const sh = (o, ru, rv, a = .5, du = .12, dv = .12) => { const [u, v] = uv(o.x, o.z); soft(u + du, v + dv, ru, rv, '38,34,84', a); };
  { const [u, v] = uv(RING.x, RING.z), d = (RING.h + .35) * Math.SQRT2; g.save(); g.filter = 'blur(12px)'; g.fillStyle = 'rgba(38,34,84,.55)'; g.beginPath(); for (const [a, b] of [[-d - .3, .1], [0, -d], [d + .35, .1], [.1, d + .55]]) g.lineTo(X(u + a), Y(v + b)); g.closePath(); g.fill(); g.restore(); }
  sh(TRAMP, 1.5, 1.3, .6); sh(CANNON, 1.3, 1.1, .6); sh(PEDESTAL, .8, .7, .6); sh(LOG, 1.2, .7, .6, .1, 0); sh(HOUSE, 1.25, .8, .6); for (const s of STOOLS) sh(s, .7, .5, .6, 0, 0); for (const b of BEDS) sh(b, .95, .7, .5, 0, -.1); sh(SEESAW, 1.9, .55, .5, 0, .1);
  { const [u, v] = uv(DISCO.x, DISCO.z), d = DISCO.s * .5 * Math.SQRT2 + .35; g.save(); g.filter = 'blur(9px)'; g.fillStyle = 'rgba(38,34,84,.5)'; g.beginPath(); for (const [a, b] of [[-d, .1], [0, -d], [d, .1], [0, d + .15]]) g.lineTo(X(u + a), Y(v + b)); g.closePath(); g.fill(); g.restore(); }
  for (const [a] of LANT) { const [u, v] = rim(a, 1.03); soft(u, v, .5, .4, '38,34,84', .6); }
  const t = new THREE.CanvasTexture(c); t.colorSpace = THREE.SRGBColorSpace; t.anisotropy = 8;
  const geo = new THREE.PlaneGeometry(GW, GH).rotateX(-Math.PI / 2).rotateY(Math.PI / 4);
  W.ground = add(new THREE.Mesh(geo, new THREE.MeshBasicMaterial({ map: t, transparent: true, alphaTest: .5, toneMapped: false })), CX, 0, CZ); W.ground.renderOrder = -5;
  // the terrace's stone edge, fading into the mist below
  const pos = [], col = [], idx = [], n = 120, top = new THREE.Color('#6a5f96'), low = new THREE.Color(MIST); for (let i = 0; i <= n; i++) { const [u, v] = rim(i / n * TAU, 1.158), p = xz(u, v); pos.push(p.x, 0, p.z, p.x, -3.4, p.z); col.push(top.r, top.g, top.b, low.r, low.g, low.b); if (i < n) { const a = i * 2; idx.push(a, a + 1, a + 2, a + 1, a + 3, a + 2); } }
  const wg = new THREE.BufferGeometry(); wg.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); wg.setAttribute('color', new THREE.Float32BufferAttribute(col, 3)); wg.setIndex(idx); W.edge = add(new THREE.Mesh(wg, new THREE.MeshBasicMaterial({ vertexColors: true, side: THREE.DoubleSide, toneMapped: false })));
}

function buildFence() {
  // pickets all along the oval: knee-high in front (nobody hides behind it), taller at the back
  const post = new THREE.BoxGeometry(.17, 1, .1).translate(0, .5, 0), cap = new THREE.SphereGeometry(.1, 10, 8), n = 104, M = new THREE.Matrix4(), Q = new THREE.Quaternion(), V = new THREE.Vector3(), Sc = new THREE.Vector3(), UP = new THREE.Vector3(0, 1, 0);
  const pts = []; let len = 0; const dense = []; for (let i = 0; i <= 720; i++) { const p = rim(i / 720 * TAU); if (i) len += Math.hypot(p[0] - dense[i - 1][0], p[1] - dense[i - 1][1]); dense.push([p[0], p[1], len]); }
  for (let i = 0, j = 0; i < n; i++) { const d = len * i / n; while (dense[j][2] < d) j++; pts.push(dense[j]); }
  const hgt = v => lerp(.42, .78, clamp((2 - v) / 5));
  const wm = toon('#d9a066'), im = new THREE.InstancedMesh(post, wm, n), ic = new THREE.InstancedMesh(cap, toon('#f3d9a0'), n), rails = new THREE.InstancedMesh(new THREE.BoxGeometry(1, .09, .06), toon('#b97f4c'), n * 2);
  pts.forEach(([u, v], i) => { const p = xz(u, v), b = pts[(i + 1) % n], q = xz(b[0], b[1]), h = hgt(v), h2 = hgt(b[1]), l = Math.hypot(q.x - p.x, q.z - p.z); Q.setFromAxisAngle(UP, -Math.atan2(q.z - p.z, q.x - p.x));
    M.compose(V.set(p.x, 0, p.z), Q, Sc.set(1, h, 1)); im.setMatrixAt(i, M); M.compose(V.set(p.x, h + .03, p.z), Q, Sc.set(1, 1, 1)); ic.setMatrixAt(i, M);
    for (const k of [0, 1]) { M.compose(V.set((p.x + q.x) / 2, (h + h2) / 2 * (k ? .72 : .34), (p.z + q.z) / 2), Q, Sc.set(l, 1, 1)); rails.setMatrixAt(i * 2 + k, M); } });
  for (const m of [rails, im, ic]) { m.frustumCulled = false; E.scene.add(ink(m, .03)); }
}
function lanternAt(x, z) {
  const g = new THREE.Group(), pm = toon('#6b4a78'); g.position.set(x, 0, z); E.scene.add(g);
  g.add(new THREE.Mesh(new THREE.CylinderGeometry(.06, .1, 1.75, 10).translate(0, .87, 0), pm));
  const top = new THREE.Mesh(new THREE.ConeGeometry(.26, .2, 10).translate(0, 2.36, 0), pm), bot = new THREE.Mesh(new THREE.CylinderGeometry(.15, .1, .1, 10).translate(0, 1.76, 0), pm); g.add(top, bot);
  g.add(new THREE.Mesh(new THREE.SphereGeometry(.23, 16, 12).scale(1, 1.2, 1).translate(0, 2.03, 0), toon('#ffdf8e', { emissive: '#ffb84a', emissiveIntensity: .55 }))); ink(g);
  const gl = new THREE.Mesh(new THREE.PlaneGeometry(1, 1), new THREE.MeshBasicMaterial({ map: TX.glow, color: '#ffc46a', transparent: true, opacity: .5, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false }));
  gl.quaternion.copy(E.cam.quaternion); gl.scale.setScalar(2); gl.position.set(x, 2.03, z); gl.renderOrder = 18; E.scene.add(gl); return [x, 2.3, z];
}
function buildLanterns() {
  const P = LANT.map(([a, back]) => { const [u, v] = rim(a, 1.03), p = xz(u, v); return { p: lanternAt(p.x, p.z), a, back }; }), at = i => P[i].p;
  // fairy lights only along the far side, hung on a string, so nothing dangles in front of the critters
  const order = [4, 0, 1, 2, 3, 5], bulbs = [], line = toon('#5a4270');
  for (let i = 0; i < order.length - 1; i++) { const a = new THREE.Vector3(...at(order[i])), b = new THREE.Vector3(...at(order[i + 1])), n = Math.max(3, Math.round(a.distanceTo(b) / .8)), pts = []; for (let k = 0; k <= 16; k++) { const t = k / 16; pts.push(new THREE.Vector3().lerpVectors(a, b, t).add(new THREE.Vector3(0, -Math.sin(t * Math.PI) * .55, 0))); }
    const cv = new THREE.CatmullRomCurve3(pts); add(new THREE.Mesh(new THREE.TubeGeometry(cv, 24, .018, 5), line)); for (let k = 1; k < n; k++) { const p = cv.getPoint(k / n); bulbs.push([p.x, p.y - .1, p.z]); } }
  const im = new THREE.InstancedMesh(new THREE.SphereGeometry(.095, 10, 8), new THREE.MeshBasicMaterial({ toneMapped: false }), bulbs.length), M = new THREE.Matrix4(), C = new THREE.Color(), cols = ['#ffe08a', '#ffb3d6', '#a5f2de', '#d3c4ff'];
  bulbs.forEach((p, i) => { M.makeTranslation(...p); im.setMatrixAt(i, M); im.setColorAt(i, C.set(cols[i % 4])); }); E.scene.add(im); W.bulbs = { im, n: bulbs.length, cols };
}
function buildCity() {
  // rooftops below the terrace, the farther the paler: a backdrop, never brighter than the pen
  const spots = []; for (let u = -26; u <= 26; u += 2.7) for (let v = -26; v <= 20; v += 2.9) { const uu = u + rnd(-.6, .6), vv = v + rnd(-.6, .6), p = xz(uu, vv), r = rad(p.x, p.z); if (r < 1.38 || Math.random() < .12) continue; spots.push([p.x, p.z, clamp((r - 1.3) / 2.6)]); }
  const n = spots.length, mk = (g, m) => { const o = new THREE.InstancedMesh(g, m, n); o.frustumCulled = false; return o; };
  const body = mk(new THREE.BoxGeometry(1, 1, 1).translate(0, .5, 0), toon('#ffffff')), roof = mk(new THREE.ConeGeometry(.8, 1, 4).rotateY(Math.PI / 4).translate(0, .5, 0), toon('#ffffff')), win = new THREE.InstancedMesh(new THREE.PlaneGeometry(.26, .38), new THREE.MeshBasicMaterial({ color: '#ffffff', toneMapped: false }), n * 2);
  const M = new THREE.Matrix4(), Q = new THREE.Quaternion(), V = new THREE.Vector3(), Sc = new THREE.Vector3(), C = new THREE.Color(), mist = new THREE.Color(MIST), Y = new THREE.Vector3(0, 1, 0); let wi = 0;
  const walls = ['#8d80b8', '#7f78b4', '#9a86b4'], roofs = ['#8a4f86', '#5b5a9e', '#6a6aa8', '#7c5a94'];
  spots.forEach(([x, z, far], i) => {
    const w = rnd(1.7, 2.4), d = rnd(1.7, 2.4), h = rnd(1.4, 2.8), y = -5, k = .32 + far * .5;
    M.compose(V.set(x, y, z), Q.identity(), Sc.set(w, h, d)); body.setMatrixAt(i, M); body.setColorAt(i, C.set(walls[i % 3]).lerp(mist, k));
    M.compose(V.set(x, y + h, z), Q.identity(), Sc.set(w * 1.1, rnd(1, 1.7), d * 1.1)); roof.setMatrixAt(i, M); roof.setColorAt(i, C.set(roofs[(i * 3) % 4]).lerp(mist, k));
    if (Math.random() < .75) { C.set('#ffd68a').lerp(mist, .2 + far * .55); M.compose(V.set(x + w / 2 + .01, y + h * rnd(.4, .7), z + rnd(-.4, .4)), Q.setFromAxisAngle(Y, Math.PI / 2), Sc.set(1, 1, 1)); win.setMatrixAt(wi, M); win.setColorAt(wi++, C); }
    if (Math.random() < .75) { C.set('#ffd68a').lerp(mist, .2 + far * .55); M.compose(V.set(x + rnd(-.4, .4), y + h * rnd(.4, .7), z + d / 2 + .01), Q.identity(), Sc.set(1, 1, 1)); win.setMatrixAt(wi, M); win.setColorAt(wi++, C); }
  });
  win.count = wi; win.frustumCulled = false; E.scene.add(body, roof, win); W.city = [body, roof, win];
  // the castle, a pale shape far behind on the left
  const cm = toon(new THREE.Color('#8d84c0').lerp(mist, .45)), rm = toon(new THREE.Color('#7a4f8e').lerp(mist, .4)), wm = new THREE.MeshBasicMaterial({ color: new THREE.Color('#ffd68a').lerp(mist, .3), toneMapped: false }), o = xz(-8.2, -15);
  add(new THREE.Mesh(new THREE.BoxGeometry(5, 7, 5).translate(0, 3.5, 0), cm), o.x, -5, o.z);
  for (const [dx, dz, h] of [[2.5, 2.5, 9], [-2.5, 2.5, 8.4], [2.5, -2.5, 8.8], [0, 0, 12]]) { const r = dx ? 1 : 1.4; add(new THREE.Mesh(new THREE.CylinderGeometry(r, r * 1.05, h, 14).translate(0, h / 2, 0), cm), o.x + dx, -5, o.z + dz); add(new THREE.Mesh(new THREE.ConeGeometry(r * 1.35, r * 2.4, 14).translate(0, r * 1.2, 0), rm), o.x + dx, -5 + h, o.z + dz);
    for (let k = 0; k < 2; k++) { const a = Math.PI / 4 + rnd(-.4, .4), m = new THREE.Mesh(new THREE.PlaneGeometry(.35, .6), wm); m.position.set(o.x + dx + Math.cos(a) * (r + .05), -5 + h * (.62 + k * .18), o.z + dz + Math.sin(a) * (r + .05)); m.rotation.y = Math.PI / 2 - a; E.scene.add(m); } }
}
function buildSky() { // slow bands of mist between the terrace and the city: they lift the pen off the background
  const c = document.createElement('canvas'); c.width = 256; c.height = 64; const g = c.getContext('2d'); for (let i = 0; i < 16; i++) { const x = rnd(40, 216), y = rnd(22, 42), r = rnd(14, 30); g.save(); g.translate(x, y); g.scale(1.6, .6); const gr = g.createRadialGradient(0, 0, 0, 0, 0, r); gr.addColorStop(0, 'rgba(255,255,255,.35)'); gr.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = gr; g.beginPath(); g.arc(0, 0, r, 0, TAU); g.fill(); g.restore(); }
  const t = new THREE.CanvasTexture(c); W.mist = [];
  for (let i = 0; i < 9; i++) { const a = i / 9 * TAU + .3, [u, v] = rim(a, rnd(1.35, 1.6)), p = xz(u, v), m = new THREE.Mesh(new THREE.PlaneGeometry(9, 2.6), new THREE.MeshBasicMaterial({ map: t, color: '#8f86d0', transparent: true, opacity: .5, depthWrite: false, toneMapped: false })); m.quaternion.copy(E.cam.quaternion); m.position.set(p.x, -2.6, p.z); m.renderOrder = -8; E.scene.add(m); W.mist.push({ m, x: p.x, z: p.z, p: rnd(TAU) }); }
}
function buildPond() {
  const P = POND;
  const wm = W.mats.water = new THREE.ShaderMaterial({ uniforms: { t: { value: 0 }, dim: { value: 1 }, rip: { value: new THREE.Vector4(0, 0, -9, 0) } }, transparent: true,
    vertexShader: `varying vec2 vU; void main(){ vU=position.xy; gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.); }`,
    // flat painted water: two blues, a pale line of foam at the edge, a few slow curved highlights
    fragmentShader: `uniform float t,dim; uniform vec4 rip; varying vec2 vU; void main(){ float r=length(vU)/1.6; float a=atan(vU.y,vU.x); float wob=sin(a*5.+t*.8)*.012+sin(a*9.-t*1.1)*.008;
      vec3 c=mix(vec3(.36,.78,.88),vec3(.22,.55,.80),smoothstep(.86,.60,r+wob*2.)); c=mix(c,vec3(.17,.44,.72),smoothstep(.56,.50,r+wob*3.));
      float w=sin(length(vU-vec2(.3,-.5))*7.-t*1.2+sin(vU.x*3.+t*.5)); float seg=sin(a*3.+t*.25+r*5.); c+=vec3(.16,.2,.2)*smoothstep(.93,.97,w)*smoothstep(.2,.5,seg)*step(r,.84);
      c=mix(c,vec3(.93,1.,1.),smoothstep(.905,.93,r+wob));
      float d=length(vU-rip.xy), age=t-rip.z; float hit=age<2.5? smoothstep(.09,.03,abs(d-age*1.1))+smoothstep(.07,.02,abs(d-age*.7)):0.; c=mix(c,vec3(.95,1.,1.),clamp(hit,0.,1.)*max(0.,1.-age/2.)*.9);
      gl_FragColor=vec4(pow(c,vec3(1.))*dim,1.); }` });
  const water = new THREE.Mesh(new THREE.CircleGeometry(P.r, 56), wm); water.rotation.x = -Math.PI / 2; water.position.set(P.x, .03, P.z); water.renderOrder = -4; E.scene.add(water); W.water = water;
  const n = 20, im = new THREE.InstancedMesh(new THREE.SphereGeometry(.27, 10, 8), toon('#ffffff'), n), M = new THREE.Matrix4(), Q = new THREE.Quaternion(), V = new THREE.Vector3(), Sc = new THREE.Vector3(), C = new THREE.Color();
  for (let i = 0; i < n; i++) { const a = i / n * TAU; M.compose(V.set(P.x + Math.cos(a) * (P.r + .08), .04, P.z + Math.sin(a) * (P.r + .08)), Q.setFromEuler(new THREE.Euler(0, rnd(3), 0)), Sc.set(rnd(.95, 1.25), rnd(.6, .85), rnd(.95, 1.25))); im.setMatrixAt(i, M); im.setColorAt(i, C.set(['#c3b9dc', '#b0a6cf', '#d2c8e4'][i % 3])); }
  E.scene.add(ink(im, .03));
  for (const [du, dv, s] of [[-.7, .5, .34], [.65, -.6, .28], [.35, .85, .24]]) { const p = xz(du, dv), pad = new THREE.Mesh(new THREE.CylinderGeometry(s, s, .03, 18, 1, false, .4, TAU - .5), toon('#6fc06a')); pad.position.set(P.x + p.x - CX, .06, P.z + p.z - CZ); E.scene.add(ink(pad, .025)); }
}
function buildTramp() {
  const T = TRAMP, g = new THREE.Group(); g.position.set(T.x, 0, T.z); E.scene.add(g);
  const frame = new THREE.Mesh(new THREE.TorusGeometry(T.r, .12, 10, 40), toon('#ff7fb2')); frame.rotation.x = Math.PI / 2; frame.position.y = T.y; g.add(frame);
  for (let i = 0; i < 6; i++) { const a = i / 6 * TAU; const leg = new THREE.Mesh(new THREE.CylinderGeometry(.06, .06, T.y).translate(0, T.y / 2, 0), toon('#8a6aa0')); leg.position.set(Math.cos(a) * T.r * .92, 0, Math.sin(a) * T.r * .92); g.add(leg); }
  const mc = document.createElement('canvas'); mc.width = mc.height = 256; const x = mc.getContext('2d'); x.fillStyle = '#5a63c8'; x.fillRect(0, 0, 256, 256); x.fillStyle = '#6f7ade'; x.beginPath(); x.arc(128, 128, 92, 0, TAU); x.fill(); x.fillStyle = '#ffd96a'; x.beginPath(); x.arc(128, 128, 44, 0, TAU); x.fill(); x.fillStyle = '#6f7ade'; x.beginPath(); x.arc(128, 128, 24, 0, TAU); x.fill();
  const mt = new THREE.CanvasTexture(mc); mt.colorSpace = THREE.SRGBColorSpace;
  const mat = new THREE.Mesh(new THREE.CircleGeometry(T.r * .95, 40), toon('#ffffff', { map: mt })); mat.rotation.x = -Math.PI / 2; mat.position.y = T.y; mat.userData.noInk = 1; g.add(mat); T.mat = mat; ink(g);
}
function buildCannon() {
  const C = CANNON, g = C.g = new THREE.Group(); g.position.set(C.x, 0, C.z); g.scale.setScalar(1.15); E.scene.add(g);
  const wood = toon('#c98a50'), red = toon('#e8587a'), bronze = toon('#f0b84a');
  const car = new THREE.Mesh(new THREE.BoxGeometry(.62, .3, 1.0), wood); car.position.y = .42; g.add(car);
  for (const s of [-1, 1]) { const w = new THREE.Mesh(new THREE.CylinderGeometry(.34, .34, .13, 18), red); w.rotation.z = Math.PI / 2; w.position.set(s * .42, .34, .1); g.add(w); const hub = new THREE.Mesh(new THREE.CylinderGeometry(.12, .12, .17, 10), bronze); hub.rotation.z = Math.PI / 2; hub.position.copy(w.position); g.add(hub); }
  const bar = C.barrel = new THREE.Group(); bar.position.set(0, .7, .05); g.add(bar);
  const tube = new THREE.Mesh(new THREE.CylinderGeometry(.3, .36, 1.25, 22), bronze); tube.rotation.x = Math.PI / 2; tube.position.z = -.35; bar.add(tube);
  const back = new THREE.Mesh(new THREE.SphereGeometry(.36, 18, 12), bronze); back.position.z = .28; bar.add(back);
  for (const [z, r] of [[-.98, .32], [.1, .355]]) { const lip = new THREE.Mesh(new THREE.TorusGeometry(r, .06, 8, 22), red); lip.position.z = z; bar.add(lip); }
  const hole = new THREE.Mesh(new THREE.CircleGeometry(.27, 18), new THREE.MeshBasicMaterial({ color: '#33142c', toneMapped: false })); hole.position.z = -1.0; hole.rotation.y = Math.PI; bar.add(hole);
  bar.rotation.x = .85; // tilted up
  C.fuse = new THREE.Mesh(new THREE.SphereGeometry(.07, 8, 8), new THREE.MeshBasicMaterial({ color: '#ffe27a', toneMapped: false })); C.fuse.position.set(0, .36, .3); bar.add(C.fuse); ink(g);
}
const DCOL = ['#f48fc0', '#ffd873', '#7fe0cc', '#b8a2f5', '#ffb27a'];
function buildDisco() {
  const D = DISCO, n = 4, s = D.s / n, g = new THREE.BoxGeometry(s * .93, .08, s * .93), m = new THREE.MeshBasicMaterial({ color: '#ffffff', toneMapped: false });
  E.scene.add(ink(add(new THREE.Mesh(new THREE.BoxGeometry(D.s + .2, .06, D.s + .2), toon('#7a5a9a')), D.x, .03, D.z)));
  const im = new THREE.InstancedMesh(g, m, n * n), M = new THREE.Matrix4(); let i = 0;
  for (let a = 0; a < n; a++) for (let b = 0; b < n; b++) { M.makeTranslation(D.x - D.s / 2 + s * (a + .5), .045, D.z - D.s / 2 + s * (b + .5)); im.setMatrixAt(i++, M); }
  E.scene.add(im); D.tiles = im; for (let k = 0; k < n * n; k++) im.setColorAt(k, new THREE.Color(DCOL[(k * 7) % 5]));
  // the mirror ball hangs from a hooked pole at the far corner
  const q = new THREE.Group(), p = xz(0, -D.s * .5 * Math.SQRT2 - .35), px = D.x + p.x - CX, pz = D.z + p.z - CZ, pm = toon('#8a6aa0'); E.scene.add(q);
  const pole = new THREE.Mesh(new THREE.CylinderGeometry(.05, .08, 2.7, 10).translate(0, 1.35, 0), pm); pole.position.set(px, 0, pz); q.add(pole);
  const bx = px + .62, bz = pz + .62; const arm = new THREE.Mesh(new THREE.CylinderGeometry(.04, .04, .95, 8), pm); arm.position.set((px + bx) / 2, 2.68, (pz + bz) / 2); arm.rotation.set(Math.PI / 2, 0, 0); arm.rotation.order = 'YXZ'; arm.rotation.y = Math.PI / 4; q.add(arm);
  const mc = document.createElement('canvas'); mc.width = 128; mc.height = 64; const x = mc.getContext('2d'); for (let a = 0; a < 16; a++) for (let b = 0; b < 8; b++) { x.fillStyle = ['#f4f0ff', '#cfd4ff', '#b7b0ec', '#ffffff', '#e4c8f4'][(a * 3 + b * 5) % 5]; x.fillRect(a * 8, b * 8, 7.4, 7.4); } const bt = new THREE.CanvasTexture(mc); bt.colorSpace = THREE.SRGBColorSpace;
  const ball = D.ball = new THREE.Mesh(new THREE.SphereGeometry(.36, 20, 14), toon('#ffffff', { map: bt })); ball.position.set(bx, 2.25, bz); q.add(ball); ink(q);
  D.light = { color: new THREE.Color('#ff6fa8') };
  // coloured spots of light from the ball, only while someone dances
  D.dots = []; const dg = new THREE.CircleGeometry(.12, 14); dg.rotateX(-Math.PI / 2);
  for (let k = 0; k < 14; k++) { const dm = new THREE.Mesh(dg, new THREE.MeshBasicMaterial({ color: '#fff4c8', transparent: true, opacity: 0, depthWrite: false, toneMapped: false })); dm.renderOrder = -3; E.scene.add(dm); D.dots.push({ m: dm, a: rnd(TAU), r: rnd(.4, D.s * .8), y: .1 }); }
}
function buildDecor() {
  BEDS.forEach(b => b.m = billboard('img/pen/hay_bed.webp', .95, b.x, b.z, 441 / 311));
  STOOLS.forEach(s => s.m = billboard('img/pen/mushroom_stool.webp', 1.1, s.x, s.z, 347 / 332));
  LOG.m = billboard('img/pen/log_tunnel.webp', 1.2, LOG.x, LOG.z, 459 / 300);
  for (const [u, v] of [[-9.0, -1.6], [-7.2, 3.1], [8.6, -2.9], [8.4, 2.7], [-1.9, 5.25], [2.4, 5.1]]) { const p = xz(u, v); billboard('img/pen/flower_patch.webp', .66, p.x, p.z, 394 / 257); }
  { const p = xz(-6.9, 2.0); billboard('img/pen/water_bowl.webp', .55, p.x, p.z, 369 / 248); }
  // the belt's pedestal
  const q = new THREE.Group(); q.position.set(PEDESTAL.x, 0, PEDESTAL.z); E.scene.add(q);
  q.add(new THREE.Mesh(new THREE.CylinderGeometry(.34, .44, .86, 18).translate(0, .43, 0), toon('#a883c9')), new THREE.Mesh(new THREE.CylinderGeometry(.45, .45, .1, 18).translate(0, .9, 0), toon('#f3c65a'))); ink(q);
}

// What is under a point: the floor height and what kind of floor it is.
export function groundAt(x, z) {
  if (Math.abs(x - RING.x) < RING.h && Math.abs(z - RING.z) < RING.h) return [RING.top, 'ring'];
  if (Math.abs(x - RING.x) < RING.h + .35 && Math.abs(z - RING.z) < RING.h + .35) return [RING.top, 'apron'];
  const dt = Math.hypot(x - TRAMP.x, z - TRAMP.z); if (dt < TRAMP.r * .95) return [TRAMP.y - TRAMP.sag, 'tramp'];
  if (Math.hypot(x - POND.x, z - POND.z) < POND.r - .1) return [-.38, 'water'];
  if (Math.hypot(x - CANNON.x, z - CANNON.z) < .6) return [.62, 'cannon'];
  if (Math.hypot(x - HOUSE.x, z - HOUSE.z) < .8) return [1.5, 'house'];
  if (Math.hypot(x - PEDESTAL.x, z - PEDESTAL.z) < .4) return [.95, 'pedestal'];
  if (Math.abs(x - DISCO.x) < DISCO.s / 2 && Math.abs(z - DISCO.z) < DISCO.s / 2) return [.085, 'disco'];
  const su = (x - SEESAW.x) * RIGHT.x + (z - SEESAW.z) * RIGHT.z, sv = -(x - SEESAW.x) * RIGHT.z + (z - SEESAW.z) * RIGHT.x;
  if (Math.abs(su) < 1.45 && Math.abs(sv) < .3) return [seeY(su), 'seesaw'];
  return [0, inPen(x, z) ? 'grass' : 'path'];
}
export const seeY = u => .45 - u * Math.sin(SEESAW.a); // top of the seesaw plank at u metres along it
// places a walking critter must go around (circles: x, z, r)
export const BLOCKS = [[POND.x, POND.z, POND.r + .25], [TRAMP.x, TRAMP.z, TRAMP.r + .3], [CANNON.x, CANNON.z, .8], [PEDESTAL.x, PEDESTAL.z, .6], [LOG.x, LOG.z, .7], [HOUSE.x, HOUSE.z, .6],
  ...[-1, 0, 1].map(k => [SEESAW.x + RIGHT.x * k, SEESAW.z + RIGHT.z * k, .45]), [PINATA.x - .75, PINATA.z - .75, .3], [RING.x + RING.h + .8, RING.z + RING.h - .15, .6]];
export function blocked(x, z, r = .3) {
  if (!inPen(x, z, .35)) return true;
  if (Math.abs(x - RING.x) < RING.h + .45 + r && Math.abs(z - RING.z) < RING.h + .45 + r) return true;
  for (const [bx, bz, br] of BLOCKS) if (Math.hypot(x - bx, z - bz) < br + r) return true;
  return false;
}
// a free place to walk to; never in the strip behind the ring, where nobody could see it
export function freeSpot(tries = 30, fn) { for (let i = 0; i < tries; i++) { const u = rnd(-PU, PU), v = rnd(-PV, PV); if (Math.abs(u) < 3.6 && v < -2 || u < -6 && v > 1.7) continue; /* nor under the snack basket */ const { x, z } = xz(u, v); if (inPen(x, z, .8) && !blocked(x, z, .4) && (!fn || fn(x, z))) return [x, z]; } const p = xz(rnd(-1, 1), 3.4); return [p.x, p.z]; }

export function updateWorld(dt, t, dancers = 0) {
  W.t = t; const lit = (1 - W.dim * .62) * (1 - W.ringLight * .28); // the pen dims a little during a match, a lot during a finisher
  W.mats.water.uniforms.t.value = t; W.mats.water.uniforms.dim.value = lit; W.ground.material.color.setScalar(lit); W.edge.material.color.setScalar(lit); for (const b of W.bills) b.material.color.setScalar(lit);
  W.hemi.intensity = 1.5 * (1 - W.dim * .6) * (1 - W.ringLight * .12); W.moon.intensity = 1.75 * (1 - W.dim * .6) * (1 - W.ringLight * .1);
  for (const f of W.mist) { f.m.position.x = f.x + Math.sin(t * .05 + f.p) * 1.2; f.m.position.z = f.z - Math.sin(t * .05 + f.p) * 1.2; }
  // trampoline mat springs back
  TRAMP.sv += (-TRAMP.sag * 120 - TRAMP.sv * 9) * dt; TRAMP.sag += TRAMP.sv * dt; TRAMP.mat.position.y = TRAMP.y - TRAMP.sag; TRAMP.mat.scale.setScalar(1 - TRAMP.sag * .1);
  // the disco floor plays only while someone dances on it (112 bpm); otherwise it rests
  const D = DISCO, beat = t * 112 / 60, C = W._c || (W._c = new THREE.Color()); D.on = damp(D.on, dancers ? 1 : 0, 3, dt);
  if (Math.floor(beat) !== D.lastBeat) { D.lastBeat = Math.floor(beat); if (dancers) { for (let i = 0; i < 16; i++) D.tiles.setColorAt(i, C.set(DCOL[(i * 7 + D.lastBeat * 3 + (i % 3)) % 5])); D.tiles.instanceColor.needsUpdate = true; } D.light.color.set(DCOL[D.lastBeat % 5]); }
  const pulse = 1 - (beat % 1); D.tiles.material.color.setScalar((.74 + D.on * .28 * pulse) * lit);
  D.ball.rotation.y = t * (.2 + D.on * .8); for (const d of D.dots) { const a = d.a + t * .55; d.m.visible = D.on > .02; d.m.position.set(D.x + Math.cos(a) * d.r, .1, D.z + Math.sin(a) * d.r); d.m.material.opacity = .75 * D.on; }
  // fairy lights breathe
  if (Math.floor(t * 4) !== W.bulbs.lt) { W.bulbs.lt = Math.floor(t * 4); const b = W.bulbs; for (let i = 0; i < b.n; i++) b.im.setColorAt(i, C.set(b.cols[i % 4]).multiplyScalar(.72 + .28 * Math.sin(t * 1.4 + i * .9))); b.im.instanceColor.needsUpdate = true; }
  // the cannon
  const Cn = CANNON; Cn.recoil = Math.max(0, Cn.recoil - dt * 3); Cn.g.rotation.y = Cn.yaw; Cn.barrel.position.z = .05 + Cn.recoil * .35; Cn.fuse.visible = !!Cn.load && (Cn.lit ? Math.sin(t * 40) > 0 : true);
}
