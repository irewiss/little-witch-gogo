// MOUH-MANIA: the wrestling ring. Two critters wrestle for fun (nobody gets hurt, the loser laughs it off),
// the rest gather round with pom-poms. Timing taps make moves stronger, the crowd fills the hype bar,
// a full bar unlocks the critter's finisher, with far too many lights. Critters level up and learn moves;
// the winner takes the belt and wears it around the pen.
import * as THREE from 'three';
import { toonMat, ink } from './look.js';
import { E, CAM, VIEW, RIGHT, AWAY, toScreen } from './engine.js';
import { VIEWER } from './camera.js';
import { TX } from './tex.js';
import { FX } from './fx.js';
import { AU, buzz } from './audio.js';
import { CR, Critter, DATA, EL, tintAt } from './critters.js';
import { CTX, HOOK } from './pen.js';
import { W, RING, PEDESTAL, groundAt, inPen, clampPen, xz, uv } from './world.js';
import { S, rec, xpNeed, saveSoon } from './state.js';
import { clamp, lerp, damp, rnd, pick, chance, TAU, CLOCK, wait, tween, ease, easeIO, back, shuffle, $ } from './util.js';
import { model as foodModel } from './food.js';
import { stacheMesh, pawMesh, facePos, putOn, letGo, drop } from './stache.js';

export const MOVES = [
  { id: 'tackle', name: 'Tackle', lvl: 1, dmg: 11 }, { id: 'bump', name: 'Belly Bump', lvl: 1, dmg: 9 }, { id: 'tickle', name: 'Tickle Attack', lvl: 1, dmg: 6 }, { id: 'pie', name: 'Cream Pie', lvl: 1, dmg: 7 }, { id: 'taunt', name: 'Taunt', lvl: 1, dmg: 0 },
  { id: 'slam', name: 'Body Slam', lvl: 2, dmg: 16 }, { id: 'chair', name: 'Folding Chair', lvl: 3, dmg: 16 }, { id: 'rebound', name: 'Rope Rebound', lvl: 4, dmg: 18 }, { id: 'spin', name: 'Airplane Spin', lvl: 5, dmg: 20 },
  { id: 'splash', name: 'Top-Rope Splash', lvl: 6, dmg: 23 }, { id: 'suplex', name: 'Suplex', lvl: 7, dmg: 24 },
];
// how each element's finisher is delivered
const STYLE = { fire: 'meteor', plant: 'meteor', earth: 'giant', star: 'beam', water: 'beam', sweet: 'cake' };
export const tierOf = lvl => lvl >= 8 ? 3 : lvl >= 6 ? 2 : lvl >= 3 ? 1 : 0;
const RX = RING.x, RZ = RING.z, H = RING.h, TOP = RING.top;
const CORNERS = [[RX - H, RZ - H], [RX + H, RZ - H], [RX + H, RZ + H], [RX - H, RZ + H]];
// sides: from corner i to corner i+1, with the outward direction
const SIDES = [{ a: 0, b: 1, n: [0, -1] }, { a: 1, b: 2, n: [1, 0] }, { a: 2, b: 3, n: [0, 1] }, { a: 3, b: 0, n: [-1, 0] }];
const RED = 3, BLUE = 1; // the two corners the fighters start in (left and right on screen)
export const M = { state: 'idle', f: [], pick: null, req: null, t: 0, ringers: [], next: 240, seats: [], ref: null, refDown: 0, waveT: 12 };

// ---------------- the ring itself ----------------
export function buildRing() {
  const g = new THREE.Group(); E.scene.add(g);
  const box = new THREE.Mesh(new THREE.BoxGeometry(H * 2 + .7, TOP, H * 2 + .7), [0, 1, 2, 3, 4, 5].map(i => i === 2 ? toonMat({ map: TX.mat, roughness: .8 }) : i === 3 ? toonMat({ color: '#22102f' }) : toonMat({ map: TX.apron, roughness: .7 })));
  box.position.set(RX, TOP / 2, RZ); box.castShadow = box.receiveShadow = true; g.add(box);
  const postCol = ['#ff6f94', '#fff4e2', '#6f9cf2', '#fff4e2'];
  M.posts = CORNERS.map(([x, z], i) => {
    const p = new THREE.Mesh(new THREE.CylinderGeometry(.09, .11, RING.post, 12).translate(0, RING.post / 2, 0), toonMat({ color: '#e6dcf2', metalness: .7, roughness: .3 })); p.position.set(x, TOP, z); p.castShadow = true; g.add(p);
    for (const y of RING.rope) { const pad = new THREE.Mesh(new THREE.BoxGeometry(.25, .22, .25), toonMat({ color: postCol[i], roughness: .5 })); pad.position.set(x, y, z); pad.rotation.y = Math.PI / 4; g.add(pad); }
    return p;
  });
  // steps at the front corner
  for (let k = 0; k < 3; k++) { const s = new THREE.Mesh(new THREE.BoxGeometry(.3, .2 * (k + 1), .9), toonMat({ color: '#c99ae0' })); s.position.set(RX + H + .35 + .2 + (2 - k) * .3, .1 * (k + 1), RZ + H + .35 - .5); s.castShadow = true; g.add(s); }
  // ropes: 3 per side, rebuilt when they wobble
  M.ropeMat = [toonMat({ color: '#ff7fa6', transparent: true }), toonMat({ color: '#ffffff', transparent: true }), toonMat({ color: '#7fb0ff', transparent: true })];
  M.ropeFront = M.ropeMat.map(m => { const f = m.clone(); f.opacity = .5; f.depthWrite = false; return f; }); // the near ropes are see-through, so they never cross out a fighter
  M.ropes = SIDES.map((s, i) => ({ s, w: 0, wv: 0, at: .5, meshes: RING.rope.map((y, k) => { const m = new THREE.Mesh(ropeGeo(i, k, 0, .5), (i === 1 || i === 2 ? M.ropeFront : M.ropeMat)[k]); m.castShadow = true; g.add(m); return m; }) }));
  // two spotlights high above, with visible cones
  M.spots = [0, 1].map(i => {
    const L = new THREE.SpotLight(i ? '#9fc4ff' : '#ffd6e6', 0, 22, .32, .55, 1.2); L.position.set(RX + (i ? 4 : -4) + 2, 10, RZ + (i ? -4 : 4) + 2); L.target.position.set(RX, TOP, RZ); // only its place and colour are used: the cone below is what you see
    const cg = new THREE.CylinderGeometry(.08, 1.3, 1, 32, 1, true); cg.translate(0, -.5, 0);
    const cm = new THREE.MeshBasicMaterial({ color: i ? '#9fc4ff' : '#ffd6e6', map: coneTex(), transparent: true, opacity: 0, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false, side: THREE.DoubleSide });
    const cone = new THREE.Mesh(cg, cm); cone.renderOrder = 19; E.scene.add(cone); return { L, cone, tx: RX, tz: RZ, k: 0 };
  });
  W.ringLight = 0; ink(g);
  // the belt on its pedestal while nobody holds it
  M.beltShow = new THREE.Mesh(new THREE.PlaneGeometry(.9, .23), new THREE.MeshBasicMaterial({ map: TX.belt, transparent: true, alphaTest: .3, toneMapped: false })); M.beltShow.quaternion.copy(E.cam.quaternion); M.beltShow.position.set(PEDESTAL.x, 1.15, PEDESTAL.z); E.scene.add(M.beltShow);
  // seats for the crowd: two rows along the near sides, and a few at each end. Nobody sits behind the ring, out of sight.
  const seat = (u, v) => { const [cu, cv] = uv(RX, RZ), p = xz(cu + u, cv + v); if (inPen(p.x, p.z, .5)) M.seats.push({ x: p.x, z: p.z, c: null }); };
  const d = (H + .35) * Math.SQRT2;
  for (const s of [-1, 1]) { for (let k = 0; k < 5; k++) { const t = .06 + k * .2; seat(s * (d * (1 - t) + .55 + t * .5), d * t + .35 + t * .55); } for (let k = 0; k < 4; k++) { const t = .1 + k * .24; seat(s * (d * (1 - t) + 1.45 + t * .2), d * t + 1.15 + t * .5); } seat(s * (d + 1.2), -.55); seat(s * (d + 1.9), .3); }
}
// close enough to see the fighters' faces, wide enough for the crowd in front
export const matchZoom = () => clamp(9.6 / (E.W / E.H), 5.3, 11);
function coneTex() { if (M._ct) return M._ct; const c = document.createElement('canvas'); c.width = 4; c.height = 128; const g = c.getContext('2d'); const gr = g.createLinearGradient(0, 0, 0, 128); gr.addColorStop(0, 'rgba(255,255,255,.55)'); gr.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = gr; g.fillRect(0, 0, 4, 128); return M._ct = new THREE.CanvasTexture(c); }
function ropeGeo(side, k, w, at) {
  const s = SIDES[side], [ax, az] = CORNERS[s.a], [bx, bz] = CORNERS[s.b], y = RING.rope[k];
  const mid = new THREE.Vector3(lerp(ax, bx, at) + s.n[0] * w, y - Math.abs(w) * .2, lerp(az, bz, at) + s.n[1] * w);
  const curve = new THREE.CatmullRomCurve3([new THREE.Vector3(ax, y, az), new THREE.Vector3(lerp(ax, mid.x, .5), y, lerp(az, mid.z, .5)).lerp(mid, .3), mid, new THREE.Vector3(lerp(bx, mid.x, .5), y, lerp(bz, mid.z, .5)).lerp(mid, .3), new THREE.Vector3(bx, y, bz)]);
  return new THREE.TubeGeometry(curve, 14, .04, 6, false);
}
export function wobble(side, at, amount) { const r = M.ropes[side]; r.wv += amount; r.at = clamp(at, .15, .85); }
// keep things inside the ropes (and outside, when they come at them low)
export function ropes(o, ox, oz) {
  const y = o.y, low = y > TOP - .2 && y < TOP + 1.3; if (!low) return;
  const insideOld = Math.abs(ox - RX) < H && Math.abs(oz - RZ) < H, insideNew = Math.abs(o.x - RX) < H && Math.abs(o.z - RZ) < H;
  if (insideOld === insideNew) return;
  // which side was crossed
  let side; const dx = (insideOld ? o.x : ox) - RX, dz = (insideOld ? o.z : oz) - RZ;
  if (Math.abs(dx) - H > Math.abs(dz) - H) side = dx > 0 ? 1 : 3; else side = dz > 0 ? 2 : 0;
  const n = SIDES[side].n, vn = o.vx * n[0] + o.vz * n[1], bounce = o.bouncy || 1.0;
  o.x = ox; o.z = oz; o.vx -= (1 + .85 * bounce) * vn * n[0]; o.vz -= (1 + .85 * bounce) * vn * n[1];
  const s = SIDES[side], [ax, az] = CORNERS[s.a], [bx, bz] = CORNERS[s.b], at = Math.abs(bx - ax) > .1 ? (o.x - ax) / (bx - ax) : (o.z - az) / (bz - az);
  wobble(side, at, (insideOld ? 1 : -1) * clamp(Math.abs(vn) * .6, .3, 5)); if (Math.abs(vn) > 3) AU.play('kds_whoosh_hit', .12, 1.5, 0, .15, 0, .4);
}

// ---------------- crowd ----------------
export function wantsCrowd() { return M.state !== 'idle' && M.state !== 'outro'; }
export function idle() { return M.state === 'idle'; }
export function joinCrowd(c) {
  if (M.f.some(f => f.c === c) || c.busy) return;
  let best = null, bd = 1e9; for (const s of M.seats) { if (s.c && s.c !== c) continue; const d = Math.hypot(s.x - c.x, s.z - c.z); if (d < bd) { bd = d; best = s; } }
  if (!best) { c.set('idle', 3); return; }
  best.c = c; c.seat = best; c.busy = true; c.through = true; c.plan = 'crowd';
  c.goTo(best.x, best.z, c2 => { c2.through = false; c2.set('cheer'); c2.pomOn(true); }, 1.7);
}
function crowd() { return CR.list.filter(c => c.mode === 'cheer'); }
function excite(v = 1) { M.roar = Math.min(1, (M.roar || 0) + v * .28); for (const c of crowd()) c.excite = Math.min(2, (c.excite || 0) + v * rnd(.6, 1)); }
function releaseCrowd() { for (const s of M.seats) { if (s.c) { const c = s.c; s.c = null; c.seat = null; c.pomOn(false); if (c.plan === 'crowd' || c.mode === 'cheer') { c.busy = false; c.plan = null; c.set('idle', rnd(.2, 2)); } } } }

// ---------------- fighters ----------------
Critter.prototype.m_fight = function (dt) {
  const o = this.opp; this.y = damp(this.y, TOP, 16, dt);
  if (o) { const dx = o.x - this.x, dz = o.z - this.z; if (Math.abs(dx - dz) > .05) this.face = dx - dz > 0 ? 1 : -1; }
  this.lean = Math.sin(this.t * 5) * .06 + .08 * this.face; if (Math.floor(this.t * 3.2) !== this.fb) { this.fb = Math.floor(this.t * 3.2); this.squash(1.2); }
};
const F = c => M.f.find(f => f.c === c);
function power(f) { const c = f.c; return 1 + (rec(c.id).lvl - 1) * .07 + (c.pep > 0 ? .12 : 0) + (c.buff > 0 ? .4 : 0) + (c.spicy > 0 ? .2 : 0); }
async function landed(c, max = 5) { const t0 = CLOCK.t; while (c.mode === 'fly' && CLOCK.t - t0 < max) await wait(.03); if (c.mode !== 'fight') { c.vx = c.vy = c.vz = 0; c.set('fight'); } c.y = TOP; clampIn(c); }
function clampIn(c) { c.x = clamp(c.x, RX - H + .35, RX + H - .35); c.z = clamp(c.z, RZ - H + .35, RZ + H - .35); }
const dirTo = (a, b) => { const dx = b.x - a.x, dz = b.z - a.z, d = Math.hypot(dx, dz) || 1; return [dx / d, dz / d, d]; };
async function moveTo(c, x, z, s, arc = 0) { const x0 = c.x, z0 = c.z; await tween(s, k => { const e = easeIO(k); c.x = lerp(x0, x, e); c.z = lerp(z0, z, e); c.y = TOP + Math.sin(k * Math.PI) * arc; }); }
function hp(f, d) { f.hp = Math.max(0, f.hp - d); HUD(); }
function addHype(f, v) { const was = f.hype; f.hype = Math.min(100, f.hype + v); if (was < 100 && f.hype >= 100) { FX.text('HYPE!', f.c.x, f.c.y + f.c.size + .6, f.c.z, 'hype', 1.2); if (f === M.pick) { HOOK.ui.finisherReady(true); AU.play('sfx_wake', .5, 1.2); } } HUD(); }
function HUD() { HOOK.ui && HOOK.ui.fightHud(M); }

// the timing tap: the player's favourite winds up a move, or has to dodge one
async function timing(att, def, s) {
  if (!M.pick || (M.pick !== att && M.pick !== def)) { await wait(s); return 'none'; }
  const kind = M.pick === att ? 'hit' : 'dodge'; const g = await HOOK.ui.timing(M.pick.c, s, kind); return g;
}
function gradeFx(g, c) {
  const txt = { perfect: 'PERFECT!', good: 'GOOD!', miss: 'Miss...', early: 'Too soon!' }[g]; if (!txt) return;
  FX.text(txt, c.x, c.y + c.size + .9, c.z, 'grade ' + g, 1); if (g === 'perfect') { AU.play('pro_sfx_glow_tap', .8, 1.4); excite(.6); buzz(15); }
}
// a hit lands: damage, knockback, sparks, noise, the crowd reacts
function impact(att, def, dmg, kb, g, opts = {}) {
  const dg = opts.dodge || 'none'; if (dg === 'perfect') { return false; }
  let m = { perfect: 1.55, good: 1.2, miss: .85, early: .85, none: 1 }[g]; if (dg === 'good') m *= .5;
  const d = Math.round(dmg * m * power(att) / (1 + (rec(def.c.id).lvl - 1) * .04)); hp(def, d); addHype(att, d * 1.6 + (g === 'perfect' ? 14 : 0)); addHype(def, d * .55);
  const c = def.c, a = att.c, x = (c.x + a.x) / 2, z = (c.z + a.z) / 2, y = TOP + c.size * .6;
  FX.text(pick(opts.words || ['POW!', 'WHAM!', 'BAM!', 'KAPOW!', 'BONK!']), x, y + .5, z, 'bonk big', .9);
  FX.burst(x, y, z, 16 + d, { add: 1, color: ['#ffe27a', '#ffffff', '#ff9ad0'], size: [.12, .26], speed: [2, 5], up: [0, 3], drag: 3, life: [.25, .5] }); FX.flare(x, y, z, 1.8 + d * .05, '#fff2c8', .25, .9);
  AU.hit(clamp(d / 22)); buzz(10 + d); c.flash = .1; c.squash(5); excite(.4 + d * .03);
  if (kb) c.launch(kb[0], kb[1], kb[2], kb[3] ?? rnd(-1, 1) * 8);
  if (dg === 'good') FX.text('Blocked!', c.x, c.y + c.size + .9, c.z, 'grade good', .9);
  return true;
}
async function whiff(att, def) { // the favourite dodged: the attacker flops past
  const a = att.c; FX.text('DODGED!', def.c.x, def.c.y + def.c.size + .9, def.c.z, 'grade perfect', 1); addHype(def, 22); excite(.8);
  def.c.launch(-RIGHT.x * 2, 5, -RIGHT.z * 2, 0); a.squash(-3); const [dx, dz] = dirTo(a, def.c); a.launch(dx * 6, 2.5, dz * 6, a.face * 6); await landed(a); a.say(pick(['Oops.', 'Hey!', 'Where did you go?'])); await landed(def.c);
}

// ---------------- the moves ----------------
const MOVE = {
  async tackle(A, D, mv) {
    const a = A.c, d = D.c; a.squash(3); const g = await timing(A, D, .7), dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a);
    const [dx, dz, dd] = dirTo(a, d); if (dg === 'perfect') return whiff(A, D);
    AU.whoosh(.4); await moveTo(a, d.x - dx * (a.r + d.r), d.z - dz * (a.r + d.r), .18); a.squash(-3);
    impact(A, D, mv.dmg, [dx * 7, 3.5, dz * 7], ag, { dodge: dg }); await landed(d);
  },
  async bump(A, D, mv) {
    const a = A.c, d = D.c, [dx, dz] = dirTo(a, d); await moveTo(a, d.x - dx * (a.r + d.r + .3), d.z - dz * (a.r + d.r + .3), .3, .3);
    const g = await timing(A, D, .55), dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a); if (dg === 'perfect') return whiff(A, D);
    a.squash(-6); a.lean = a.face * -.4; AU.play('kds_shield_cast', .15, 1.8, 0, .2, 0, .4);
    impact(A, D, mv.dmg, [dx * 5, 6, dz * 5], ag, { dodge: dg, words: ['BOING!', 'BOINK!', 'BLOOP!'] }); await landed(d);
  },
  async tickle(A, D, mv) {
    const a = A.c, d = D.c, [dx, dz] = dirTo(a, d); await moveTo(a, d.x - dx * (a.r + d.r), d.z - dz * (a.r + d.r), .35, .25);
    a.say('Tickle tickle!', 'say big', 1.2); const g = await timing(A, D, .5), dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a); if (dg === 'perfect') return whiff(A, D);
    if (dg !== 'perfect') { d.set('giggle', 1.4); for (let i = 0; i < 5; i++) { FX.text(pick(['hehe', 'HAHA', 'hihi', 'stop!']), d.x, TOP + d.size, d.z, 'giggle', .8); await wait(.25); } }
    impact(A, D, mv.dmg, null, ag, { dodge: dg, words: ['TICKLE!'] }); d.set('fight');
  },
  async slam(A, D, mv) {
    const a = A.c, d = D.c, [dx, dz] = dirTo(a, d); const g = await timing(A, D, .8), dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a); if (dg === 'perfect') return whiff(A, D);
    await moveTo(a, d.x - dx * (a.r + d.r) * .7, d.z - dz * (a.r + d.r) * .7, .2);
    // lift the other one up overhead
    d.set('wait'); d.restA = 0; await tween(.35, k => { d.x = lerp(d.x, a.x, k); d.z = lerp(d.z, a.z, k); d.y = TOP + a.size * .95 * ease(k); d.spinA = Math.PI / 2 * ease(k) * a.face; }); a.squash(3); AU.play('pro_sfx_breath', .9, 1.4, 0, .3, 0, 1);
    await tween(.3, k => { a.y = TOP + Math.sin(k * Math.PI / 2) * .9; d.y = a.y + a.size * .95; });
    const x2 = a.x + dx * .9, z2 = a.z + dz * .9;
    await tween(.16, k => { a.y = lerp(TOP + .9, TOP, k); d.x = lerp(a.x, x2, k); d.z = lerp(a.z, z2, k); d.y = lerp(a.y + a.size * .95, TOP, k); d.spinA = a.face * lerp(Math.PI / 2, Math.PI / 2 + .2, k); });
    d.set('fight'); d.restA = a.face * 1.4; d.sqv = .5; FX.ring(d.x, TOP + .03, d.z, 2.4, '#ffffff', .4, .8); FX.dust(d.x, d.z, 12, TOP, 1.2); AU.play('kds_roof_collapse', .3, 1.4, 0, .2, 0, .8);
    impact(A, D, mv.dmg, null, ag, { dodge: dg, words: ['SLAM!', 'KA-THUD!'] }); await wait(.5); d.restA = 0;
  },
  async rebound(A, D, mv) {
    const a = A.c, d = D.c, [dx, dz] = dirTo(d, a); // run away from the other one, to the ropes behind
    const tx = clamp(a.x + dx * 6, RX - H + .25, RX + H - .25), tz = clamp(a.z + dz * 6, RZ - H + .25, RZ + H - .25); AU.whoosh(.3);
    await moveTo(a, tx, tz, .35); let side = Math.abs(tx - RX) > Math.abs(tz - RZ) ? (tx > RX ? 1 : 3) : (tz > RZ ? 2 : 0); wobble(side, .5, 4.5); a.squash(-4); FX.text('BOING', a.x, TOP + a.size + .4, a.z, 'boing', .7);
    const g = await timing(A, D, .55), dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a); if (dg === 'perfect') return whiff(A, D);
    const [ex, ez] = dirTo(a, d); await moveTo(a, d.x - ex * (a.r + d.r) * .8, d.z - ez * (a.r + d.r) * .8, .2); a.squash(-5);
    impact(A, D, mv.dmg, [ex * 6, 9, ez * 6, a.face * -TAU * 2.2], ag, { dodge: dg, words: ['CLOTHESLINE!', 'WHAM!'] }); await landed(d);
  },
  async spin(A, D, mv) {
    const a = A.c, d = D.c, [dx, dz] = dirTo(a, d); await moveTo(a, d.x - dx * (a.r + d.r) * .7, d.z - dz * (a.r + d.r) * .7, .25);
    d.set('wait'); await tween(.35, k => { d.x = lerp(d.x, a.x, k); d.z = lerp(d.z, a.z, k); d.y = TOP + a.size * .9 * ease(k); d.spinA = Math.PI / 2 * ease(k); });
    a.say('AIRPLANE SPIN!', 'say big', 1.4); AU.play('kds_charge_fast', .25, 1.4, 0, .3, 0, 1.6);
    const g = await (async () => { let ang = 0, sp = 0; const gp = timing(A, D, 1.5); let res; gp.then(r => res = r); while (res === undefined) { sp = Math.min(20, sp + .5); ang += sp * .016; d.x = a.x + Math.cos(ang) * .55; d.z = a.z + Math.sin(ang) * .55; d.y = TOP + a.size * .9; a.face = Math.sin(ang) > 0 ? 1 : -1; if (Math.random() < .4) FX.p({ x: d.x, y: d.y + .3, z: d.z, shape: 7, color: '#ffffff', size: .3, life: .4, a: .5, grow: 1 }); await wait(.016); } return res; })();
    const dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a);
    if (dg === 'perfect') { d.set('fight'); FX.text('Wriggled free!', d.x, TOP + d.size + .9, d.z, 'grade perfect', 1); addHype(D, 22); a.set('dizzy', 1.2); await wait(1.2); a.set('fight'); return; }
    const [ex, ez] = dirTo({ x: RX, z: RZ }, a); d.set('wait');
    impact(A, D, mv.dmg, [-ex * 9 + rnd(-2, 2), 6, -ez * 9 + rnd(-2, 2), 14], ag, { dodge: dg, words: ['WHEEEE!', 'SPIN!'] }); d.bouncy = 1.3; await landed(d); d.bouncy = 0; a.set('dizzy', .9); await wait(.9); a.orbOn(false); a.set('fight');
  },
  async splash(A, D, mv) {
    const a = A.c, d = D.c; // up onto the nearest corner post
    let ci = 0, bd = 1e9; CORNERS.forEach(([x, z], i) => { const dd = Math.hypot(x - a.x, z - a.z); if (dd < bd) { bd = dd; ci = i; } }); const [px, pz] = CORNERS[ci];
    const sx = px + (RX - px) * .08, sz = pz + (RZ - pz) * .08; await moveTo(a, sx, sz, .3); a.set('wait');
    await tween(.45, k => { a.y = TOP + Math.sin(k * Math.PI / 2) * RING.post; }); a.squash(-4); FX.flare(a.x, a.y + a.size * .5, a.z, 3, '#ffd34a', .6, .8); a.say(pick(['FROM THE TOP ROPE!', 'Look at me!', 'Bombs away!']), 'say big', 1.4); excite(1.2); AU.clap(5);
    const g = await timing(A, D, .9), dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a);
    const x0 = a.x, z0 = a.z, y0 = a.y, tx = dg === 'perfect' ? d.x + rnd(-1.2, 1.2) : d.x, tz = dg === 'perfect' ? d.z + rnd(-1.2, 1.2) : d.z; if (dg === 'perfect') d.launch(-RIGHT.x * 3, 5, -RIGHT.z * 3, 0);
    AU.whoosh(.5); await tween(.55, k => { a.x = lerp(x0, tx, k); a.z = lerp(z0, tz, k); a.y = lerp(y0, TOP, k) + Math.sin(k * Math.PI) * 1.6; a.spinA = a.face * k * Math.PI * .5; });
    a.spinA = 0; a.set('fight'); a.sqv = .5; FX.ring(a.x, TOP + .03, a.z, 3.2, '#9fe8ff', .5, .9); FX.splash(a.x, TOP + .05, a.z, 20); FX.dust(a.x, a.z, 14, TOP, 1.4);
    if (dg === 'perfect') { FX.text('SPLAT!', a.x, TOP + 1.2, a.z, 'bonk big', 1); a.set('dizzy', 1.4); hp(A, 6); addHype(D, 25); await wait(1.4); a.orbOn(false); a.set('fight'); await landed(d); return; }
    d.sqv = .45; impact(A, D, mv.dmg, null, ag, { dodge: dg, words: ['SPLASH!', 'KER-SPLAT!'] }); await wait(.4);
  },
  async pie(A, D, mv) {
    const a = A.c, d = D.c, [dx, dz] = dirTo(a, d); await moveTo(a, d.x - dx * (a.r + d.r + .6), d.z - dz * (a.r + d.r + .6), .3);
    const pie = pieModel(); E.scene.add(pie); const hold = () => pie.position.set(a.x, TOP + a.size + .25, a.z); hold(); a.say(pick(['Pie time!', 'Special delivery!', 'Cream pie!']), 'say big', 1.1); AU.play('pro_sfx_paper_grab', .4, 1.4);
    const t0 = CLOCK.t; const gp = timing(A, D, .7); let g; gp.then(r => g = r); while (g === undefined) { hold(); pie.rotation.y += .1; await wait(.02); }
    const dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a);
    // dodged: the pie sails into the crowd instead
    const tgt = dg === 'perfect' ? (pick(crowd()) || d) : d; if (dg === 'perfect') { d.launch(-RIGHT.x * 2, 5, -RIGHT.z * 2, 0); FX.text('DODGED!', d.x, d.y + d.size + .9, d.z, 'grade perfect', 1); addHype(D, 22); }
    const x0 = pie.position.x, y0 = pie.position.y, z0 = pie.position.z; AU.whoosh(.4);
    await tween(.3, k => { pie.position.set(lerp(x0, tgt.x, k), lerp(y0, tgt.y + tgt.size * .6, k) + Math.sin(k * Math.PI) * .6, lerp(z0, tgt.z, k)); pie.rotation.z = k * 6; });
    E.scene.remove(pie); tgt.creamOn(5); tgt.squash(4); FX.burst(tgt.x, tgt.y + tgt.size * .6, tgt.z, 22, { color: ['#fffaf2', '#ffd0e0', '#ffffff'], size: [.1, .22], speed: [1.5, 3.5], up: [1, 3], grav: 12, life: [.5, .9], spin: 4 }); AU.play('kds_blow', .35, 1.5); AU.crunch();
    FX.text('SPLAT!', tgt.x, tgt.y + tgt.size + .5, tgt.z, 'bonk big', 1);
    if (tgt !== d) { tgt.say(pick(['HEY!', 'My face!', 'Why me?!']), 'say big'); excite(1.2); AU.clap(4); await landed(d); return; }
    impact(A, D, mv.dmg, null, ag, { dodge: dg, words: ['SPLAT!'] }); d.say(pick(['I can\'t see!', 'Mmmf!', 'Delicious... ow.']), 'say big', 1.3);
    // it stumbles about, blind
    for (let i = 0; i < 2; i++) { const tx = clamp(d.x + rnd(-1, 1), RX - H + .4, RX + H - .4), tz = clamp(d.z + rnd(-1, 1), RZ - H + .4, RZ + H - .4); await moveTo(d, tx, tz, .35, .15); }
  },
  async taunt(A, D, mv) {
    const a = A.c; a.say(pick(['Boooring!', 'Too easy!', 'Is that all?', 'Look at me!', pick(a.word) + '!!']), 'say big', 1.4); excite(1);
    if (M.pick === D) { // your favourite gets a cheap shot in while it poses
      await wait(.5); const g = await timing(D, A, .6); gradeFx(g, D.c); if (g === 'perfect' || g === 'good') { const [dx, dz] = dirTo(D.c, a); await moveTo(D.c, a.x - dx * (a.r + D.c.r), a.z - dz * (a.r + D.c.r), .16); impact(D, A, g === 'perfect' ? 10 : 6, [dx * 5, 4, dz * 5], g, { words: ['CHEAP SHOT!', 'BONK!'] }); await landed(a); return; }
    }
    const g = M.pick === A ? await timing(A, D, .8) : 'none'; gradeFx(g, a);
    for (let i = 0; i < 3; i++) { a.squash(-5); a.face *= -1; FX.flare(a.x, a.y + a.size * .6, a.z, 2.2, '#ffd34a', .4, .6); if (i === 1) AU.clap(4); await wait(.28); }
    const h = g === 'perfect' ? 45 : g === 'good' ? 32 : 22; addHype(A, h); if (g === 'perfect') { FX.text('THE CROWD LOVES IT!', a.x, a.y + a.size + 1.1, a.z, 'hype', 1.3); excite(2); AU.clap(10); }
    for (const c of crowd()) if (chance(.25)) c.say(pick(['Boo!', 'Yeah!', 'Show-off!', '♥']), 'cheer', 1);
  },
  async chair(A, D, mv) {
    const a = A.c, d = D.c; // ducks under the ring... and comes back up with a folding chair
    const sx = clamp(a.x, RX - H + .35, RX + H - .35), sz = RZ - H + .35; await moveTo(a, a.x + (sx - a.x) * .4, sz, .35); a.say(pick(['One second...', 'Hold on...', 'Wait there!']));
    await tween(.25, k => { a.sqv = 1 - k * .45; }); a.root.visible = false; a.shadow.visible = false; AU.whoosh(.3); await wait(.45);
    const ch = chairModel(); E.scene.add(ch); a.root.visible = true; a.sqv = 1.4; a.squash(-6); FX.text('!', a.x, TOP + a.size + .5, a.z, 'say big', .6);
    const hold = () => { ch.position.set(a.x, TOP + a.size + .3, a.z); ch.rotation.set(.4, Math.PI / 4, Math.sin(CLOCK.t * 5) * .2); }; hold();
    if (M.ref) { M.ref.lookAway = true; M.ref.say(pick(['Hm? What?', 'La la la...', '*looks away*']), 'say', 1.4); }
    excite(1.4); for (const c of crowd()) if (chance(.3)) c.say(pick(['A CHAIR!', 'Ooooh!', 'No way!']), 'cheer', 1);
    const [dx, dz] = dirTo(a, d); const mx = d.x - dx * (a.r + d.r + .2), mz = d.z - dz * (a.r + d.r + .2), x0 = a.x, z0 = a.z;
    await tween(.4, k => { a.x = lerp(x0, mx, easeIO(k)); a.z = lerp(z0, mz, easeIO(k)); hold(); });
    const gp = timing(A, D, .6); let g; gp.then(r => g = r); while (g === undefined) { hold(); await wait(.02); }
    const dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a);
    const cx = ch.position.x, cy = ch.position.y, cz = ch.position.z;
    await tween(.14, k => { ch.position.set(lerp(cx, d.x, k), lerp(cy, TOP + d.size * .9, k), lerp(cz, d.z, k)); ch.rotation.x = .4 + k * 1.4; });
    if (dg === 'perfect') { d.launch(-RIGHT.x * 2.5, 5, -RIGHT.z * 2.5, 0); FX.text('DODGED!', d.x, d.y + d.size + .9, d.z, 'grade perfect', 1); addHype(D, 22); FX.text('CLANG!', ch.position.x, TOP + .6, ch.position.z, 'bonk big', .9); AU.play('kds_blow', .5, 1.3); }
    else { impact(A, D, mv.dmg, [dx * 4, 5, dz * 4], ag, { dodge: dg, words: ['CLANG!', 'KLONK!'] }); AU.thud(.6); }
    // the chair folds flat and flies off
    const vx = dx * 3 + rnd(-1, 1), vz = dz * 3 + rnd(-1, 1); let vy = 6; const p = ch.position;
    tween(1.2, k => { vy -= 22 * .016; p.x += vx * .016; p.z += vz * .016; p.y = Math.max(TOP + .05, p.y + vy * .016); ch.rotation.z += .2; ch.scale.y = Math.max(.35, 1 - k * 2); }).then(() => E.scene.remove(ch));
    await landed(d); if (M.ref) { M.ref.lookAway = false; if (chance(.6)) M.ref.say(pick(['I saw nothing!', 'Was that a chair?', 'Carry on!'])); }
  },
  async suplex(A, D, mv) {
    const a = A.c, d = D.c, [dx, dz] = dirTo(a, d); await moveTo(a, d.x - dx * (a.r + d.r) * .6, d.z - dz * (a.r + d.r) * .6, .25);
    a.say('SUPLEX!', 'say big', 1.1); const g = await timing(A, D, .7), dg = M.pick === D ? g : 'none', ag = M.pick === A ? g : 'none'; gradeFx(g, M.pick ? M.pick.c : a);
    // reversed: the other one suplexes it instead
    const [P, Q] = dg === 'perfect' ? [D, A] : [A, D], p = P.c, q = Q.c; if (dg === 'perfect') { FX.text('REVERSAL!', p.x, TOP + p.size + 1, p.z, 'grade perfect', 1.1); excite(1.5); addHype(D, 25); }
    const [ex, ez] = dirTo(q, p), bx = p.x + ex * (p.r + q.r + .3), bz = p.z + ez * (p.r + q.r + .3), x0 = q.x, z0 = q.z, f = (bx - x0) - (bz - z0) > 0 ? 1 : -1;
    q.set('wait'); p.set('wait'); AU.play('pro_sfx_breath', .9, 1.3, 0, .3, 0, 1); AU.whoosh(.5);
    await tween(.6, k => { const e = easeIO(k); q.x = lerp(x0, bx, e); q.z = lerp(z0, bz, e); q.y = TOP + Math.sin(e * Math.PI) * (p.size * 1.5 + .4); q.spinA = -f * Math.PI * e; p.lean = -f * .5 * Math.sin(e * Math.PI); });
    q.spinA = 0; q.restA = -f * 1.5; q.sqv = .45; p.lean = 0; p.set('fight'); q.set('fight');
    FX.ring(q.x, TOP + .03, q.z, 3, '#ffffff', .5, .8); FX.dust(q.x, q.z, 14, TOP, 1.3); AU.play('kds_roof_collapse', .4, 1.3, 0, .2, 0, .8); for (const r of M.ropes) r.wv += rnd(1, 2.5) * (chance(.5) ? 1 : -1);
    impact(P, Q, dg === 'perfect' ? 16 : mv.dmg, null, dg === 'perfect' ? g : ag, { words: ['SUPLEX!', 'KA-BOOM!'] }); await wait(.6); q.restA = 0;
  },
};
function pieModel() {
  const g = new THREE.Group(), tin = new THREE.Mesh(new THREE.CylinderGeometry(.24, .2, .08, 20), toonMat({ color: '#c8c0d8', metalness: .7, roughness: .3 }));
  const top = new THREE.Mesh(new THREE.SphereGeometry(.23, 18, 8, 0, TAU, 0, Math.PI / 2.4), toonMat({ color: '#fffaf2', roughness: .5 })); top.position.y = .02;
  const ch = new THREE.Mesh(new THREE.SphereGeometry(.05, 10, 8), toonMat({ color: '#e8243c', roughness: .3 })); ch.position.y = .18; g.add(tin, top, ch); return ink(g, .025);
}
function chairModel() {
  const g = new THREE.Group(), m = toonMat({ color: '#a8a8b8', metalness: .8, roughness: .35 }), seat = toonMat({ color: '#5a5a6a', metalness: .5, roughness: .5 });
  const s = new THREE.Mesh(new THREE.BoxGeometry(.5, .05, .44), seat); const back = new THREE.Mesh(new THREE.BoxGeometry(.5, .32, .04), seat); back.position.set(0, .3, -.22); back.rotation.x = -.15;
  for (const x of [-.22, .22]) for (const z of [-.2, .2]) { const l = new THREE.Mesh(new THREE.CylinderGeometry(.02, .02, .5), m); l.position.set(x, -.25, z); l.rotation.x = z > 0 ? .25 : -.25; g.add(l); }
  for (const x of [-.22, .22]) { const r = new THREE.Mesh(new THREE.CylinderGeometry(.02, .02, .5), m); r.position.set(x, .25, -.23); g.add(r); }
  g.add(s, back); return ink(g, .025);
}

// ---------------- finishers ----------------
async function finisher(A, D, mega) {
  const a = A.c, d = D.c, lvl = rec(a.id).lvl, tier = Math.min(3, tierOf(lvl) + (mega ? 1 : 0)), el = EL[a.d.el], col = el.c, fin = a.d.fin, style = a.d.style || STYLE[a.d.el] || 'meteor';
  A.hype = 0; HUD(); HOOK.ui.finisherReady(false); M.finishing = true;
  document.body.classList.add('cine'); CLOCK.scale = .45; AU.vol('kds_mus_battle', .12, .3);
  await tween(.4, k => { W.dim = lerp(0, .85, k); }); M.spots.forEach(s => { s.L.color.set(col[0]); s.cone.material.color.set(col[0]); });
  FX.banner(`<small>${mega ? 'MEGA ' : ''}FINISHER</small><b>${fin.toUpperCase()}</b>`, 'fin', 2.1);
  AU.play('pro_sfx_eruption', .7, 1); AU.play('kds_charge_fast', .3, 1.1);
  // charge: it rises, light pours into it
  a.set('wait'); const y0 = a.y; let spirit = null;
  if (tier >= 2) { spirit = new THREE.Mesh(new THREE.PlaneGeometry(1, 1), new THREE.MeshBasicMaterial({ map: a.mat.map, color: col[0], transparent: true, opacity: 0, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false })); spirit.quaternion.copy(E.cam.quaternion); spirit.scale.set(a.cardW * 6 * a.face, a.cardH * 6, 1); spirit.position.set(RX - VIEW.x * 6, TOP + 5, RZ - VIEW.z * 6); spirit.renderOrder = -1; E.scene.add(spirit); }
  await tween(1.1, k => {
    a.y = y0 + ease(k) * 1.6; a.spinA += .02 + k * .4; a.flash = Math.random() < .3 ? .05 : 0;
    for (let i = 0; i < 2; i++) { const an = rnd(TAU), r = rnd(1.5, 3.5); FX.p({ x: a.x + Math.cos(an) * r, y: a.y + a.size * .5 + rnd(-1, 1.5), z: a.z + Math.sin(an) * r, vx: -Math.cos(an) * r * 2.4, vy: 0, vz: -Math.sin(an) * r * 2.4, add: 1, color: pick(col), size: rnd(.12, .25), life: .42, drag: .5, shape: el.shape === 1 ? 1 : 0 }); }
    if (spirit) spirit.material.opacity = k * .3;
    if (Math.random() < .15) FX.flare(a.x, a.y + a.size * .5, a.z, 2 + k * 3, pick(col), .2, .7);
  });
  CLOCK.scale = 1; a.spinA = 0; a.restA = 0;
  await DELIVER[style](a, d, col, el, tier);
  boom(a, d, col, el, tier);
  hp(D, mega ? 62 : 48); if (spirit) tween(1.4, k => { spirit.material.opacity = .3 * (1 - k); spirit.scale.y = a.cardH * 6 * (1 + k * .3); }).then(() => { E.scene.remove(spirit); spirit.material.dispose(); });
  await AFTER[style](a, d, col);
  await tween(.6, k => { W.dim = lerp(.85, 0, k); }); document.body.classList.remove('cine');
  M.spots.forEach((s, i) => { s.L.color.set(i ? '#9fc4ff' : '#ffd6e6'); s.cone.material.color.set(i ? '#9fc4ff' : '#ffd6e6'); });
  M.finishing = false; d.restA = 0;
}
// the moment it lands: one big flash, light, rings, the crowd lifted off its feet
function boom(a, d, col, el, tier) {
  a.set('fight'); a.y = TOP; d.sqv = .4; d.restA = 1.45 * d.face;
  FX.flash('#ffffff', .4, .4); FX.shake(.9); CAM.punch = 1; buzz(80); AU.play('kds_roof_collapse', .8, 1); AU.play('kds_lightning', .55, 1.1); AU.play('kds_blow', 1, .7); AU.vol('kds_mus_battle', .38, .6);
  FX.pillar(d.x, TOP, d.z, .8 + tier * .2, 30, col[0], 1.2 + tier * .2); FX.flare(d.x, TOP + 1, d.z, 4.5 + tier, col[1], .6, .8);
  for (let i = 0; i < 2 + tier; i++) setTimeout(() => FX.ring(d.x, TOP + .05, d.z, 3 + i * 2.2, col[i % 3], .8 + i * .15, .8), i * 130);
  FX.burst(d.x, TOP + .5, d.z, 50 + tier * 20, { add: 1, shape: el.shape, color: col, size: [.15, .38], speed: [3, 9], up: [2, 10], grav: 9, drag: 1.2, life: [.8, 1.6], spin: 6 });
  FX.confetti(d.x, TOP + 1, d.z, 50 + tier * 25, 1.2);
  for (const r of M.ropes) r.wv += rnd(3, 6) * (chance(.5) ? 1 : -1);
  for (const c of crowd()) { const [ex] = dirTo({ x: d.x, z: d.z }, c); c.mode = 'cheer'; c.excite = 2; c.spinA = 0; const yy = c.y; tween(.9, k => { c.y = yy + Math.sin(k * Math.PI) * (1.2 + tier * .3); c.spinA = Math.sin(k * Math.PI) * ex * .6; }); }
  if (tier >= 3) beams(col, 3.2);
  AU.cheer(.3 + tier * .04); M.roar = 1; if (tier >= 1) AU.clap(10);
}
const DELIVER = {
  // up and away... then down like a meteor
  async meteor(a, d, col, el) {
    AU.whoosh(.6); const ax = a.x, az = a.z, y1 = a.y; await tween(.32, k => { a.y = y1 + easeIO(k) * 26; });
    M.spots.forEach(s => s.k = 0); await wait(.45); M.spots.forEach(s => { s.k = 1; s.tx = d.x; s.tz = d.z; });
    await tween(.42, k => { a.x = lerp(ax, d.x, k); a.z = lerp(az, d.z, k); a.y = lerp(28, TOP, k * k); a.spinA += .5;
      for (let i = 0; i < 3; i++) FX.p({ x: a.x + rnd(-.3, .3), y: a.y + a.size * .5, z: a.z + rnd(-.3, .3), vy: 3, add: 1, color: pick(col), size: rnd(.3, .6), life: .5, drag: 1, grow: .6, shape: el.shape === 5 ? 5 : 0 }); });
    a.spinA = 0;
  },
  // it grows HUGE, stomps over and sits on the other one
  async giant(a, d, col) {
    const y1 = a.y; await tween(.25, k => { a.y = lerp(y1, TOP, k); }); a.set('wait');
    a.say(pick(['BIG MODE!', 'Here I come!', pick(a.word).toUpperCase() + '!']), 'say big', 1.2); AU.play('pro_sfx_glow_swell', .8, .8, 0, .3, 0, 1.4);
    await tween(.9, k => { const s = 1 + ease(k) * 2.4; a.root.scale.setScalar(s); a.shadow.scale.multiplyScalar(1); if (Math.random() < .25) FX.flare(a.x, TOP + a.size * s * .5, a.z, 3 * s, col[0], .3, .5); });
    for (const c of crowd()) if (chance(.4)) c.say(pick(['WHOA!', 'So big!', 'Run!']), 'cheer', 1);
    const [dx, dz, dd] = dirTo(a, d), x0 = a.x, z0 = a.z, tx = d.x - dx * .3, tz = d.z - dz * .3;
    for (let i = 1; i <= 2; i++) { await tween(.28, k => { a.x = lerp(x0, tx, (i - 1 + k) / 2 * .6); a.z = lerp(z0, tz, (i - 1 + k) / 2 * .6); a.y = TOP + Math.sin(k * Math.PI) * .5; }); a.squash(4); FX.dust(a.x, a.z, 12, TOP, 1.6); AU.thud(.8); AU.play('kds_blow', .5, .7); FX.text('BOOM', a.x, TOP + 3.6, a.z, 'bonk big', .6); }
    const x1 = a.x, z1 = a.z; d.say('Uh oh.', 'say big', 1); await wait(.3); AU.whoosh(.6);
    await tween(.55, k => { a.x = lerp(x1, d.x, k); a.z = lerp(z1, d.z, k); a.y = TOP + Math.sin(k * Math.PI) * 3.5; a.spinA = a.face * -.3 * Math.sin(k * Math.PI); });
    a.spinA = 0; FX.text('BUTT DROP!', d.x, TOP + 4.5, d.z, 'hype', 1.2);
  },
  // a beam of light that blasts the other one into the sky
  async beam(a, d, col) {
    const [dx, dz] = dirTo(a, d); a.y = TOP + 1.2; AU.play('kds_charge_fast', .35, 1.3);
    const orb = { x: a.x + dx * .6, y: TOP + 1.2 + a.size * .5, z: a.z + dz * .6 };
    await tween(.6, k => { FX.flare(orb.x, orb.y, orb.z, .8 + k * 2.6, pick(col), .15, .9); for (let i = 0; i < 2; i++) { const an = rnd(TAU); FX.p({ x: orb.x + Math.cos(an) * 1.4, y: orb.y + rnd(-1, 1), z: orb.z + Math.sin(an) * 1.4, vx: -Math.cos(an) * 3, vz: -Math.sin(an) * 3, vy: 0, add: 1, color: pick(col), size: .14, life: .4, drag: .5 }); } });
    const ty = TOP + d.size * .5, len = Math.hypot(d.x - orb.x, ty - orb.y, d.z - orb.z), g = new THREE.CylinderGeometry(1, 1, 1, 24, 1, true); g.translate(0, .5, 0);
    const mk = (c, r) => { const m = new THREE.Mesh(g, new THREE.MeshBasicMaterial({ color: c, transparent: true, opacity: 0, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false, side: THREE.DoubleSide })); m.position.set(orb.x, orb.y, orb.z); m.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), new THREE.Vector3((d.x - orb.x) / len, (ty - orb.y) / len, (d.z - orb.z) / len)); m.renderOrder = 21; m.userData.r = r; E.scene.add(m); return m; };
    const core = mk('#ffffff', .18), glow = mk(col[0], .5); AU.play('kds_lightning', .5, 1.2); AU.play('pro_sfx_eruption', .4, 1.4);
    await tween(.7, k => { for (const m of [core, glow]) { const r = m.userData.r * (k < .15 ? k / .15 : 1) * (1 + Math.sin(k * 60) * .08); m.scale.set(r, len, r); m.material.opacity = (m === core ? 1 : .6) * (k > .8 ? (1 - k) / .2 : 1); }
      FX.p({ x: lerp(orb.x, d.x, Math.random()), y: lerp(orb.y, ty, Math.random()), z: lerp(orb.z, d.z, Math.random()), vx: rnd(-1, 1), vy: rnd(0, 1.5), vz: rnd(-1, 1), add: 1, color: pick(col), size: rnd(.15, .3), life: .4, drag: 1 }); });
    for (const m of [core, glow]) { E.scene.remove(m); m.material.dispose(); } g.dispose(); a.y = TOP;
  },
  // a giant cake falls out of the sky
  async cake(a, d, col) {
    const y1 = a.y; await tween(.25, k => { a.y = lerp(y1, TOP, k); }); a.set('wait'); a.say(pick(['CAKE TIME!', 'Order up!', 'Dessert!']), 'say big', 1.2);
    const cake = M.cake = foodModel('cake'); cake.scale.setScalar(3.2); E.scene.add(cake); FX.text('?', d.x, TOP + d.size + .6, d.z, 'say big', .8); d.say('Huh?', 'say', 1);
    M.spots.forEach(s => { s.tx = d.x; s.tz = d.z; }); AU.whoosh(.7);
    await tween(.6, k => { cake.position.set(d.x, lerp(22, TOP, k * k), d.z); cake.rotation.y = k * 2; });
    d.root.visible = false; d.shadow.visible = false; cake.scale.set(3.6, 2.4, 3.6); FX.burst(d.x, TOP + .6, d.z, 50, { color: ['#fffaf2', '#ffd0e6', '#ff8fbf'], size: [.15, .35], speed: [3, 7], up: [2, 6], grav: 12, life: [.7, 1.2], spin: 4 });
    AU.play('kds_blow', .7, 1.2); AU.crunch();
  },
  // Mouhstache only, the Cache-Stache: a paw waved in front of the face, and only the moustache is left. It sneaks round the
  // other one, jumps on its eyes... and then somebody drops from the top of the post.
  async stache(a, d, col) {
    const y1 = a.y, sideOf = c => (c.x - d.x) * RIGHT.x + (c.z - d.z) * RIGHT.z; await tween(.25, k => { a.y = lerp(y1, TOP, k); });
    // side by side in the middle of the ring, so everybody sees it
    const s = sideOf(a) >= 0 ? 1 : -1, ax = RX + RIGHT.x * s * .95, az = RZ + RIGHT.z * s * .95; d.set('fight'); moveTo(d, RX - RIGHT.x * s * .95, RZ - RIGHT.z * s * .95, .4, .2); await moveTo(a, ax, az, .4, .5); a.set('wait'); a.face = -s; d.face = s;
    M.spots.forEach((q, i) => { const c = i ? d : a; q.follow = null; q.tx = c.x; q.tz = c.z; });
    const st = putOn(stacheMesh(a.bodyW * 1.25), a), paw = putOn(pawMesh(a.size * .46), a, .14), [fx, fy] = facePos(a); paw.scale.setScalar(.01); AU.play('pro_sfx_paper_grab', .5, 1.4); a.squash(-5);
    await tween(.4, k => { st.scale.setScalar(Math.max(.01, back(k))); st.rotation.z = Math.sin(k * 14) * .22 * (1 - k); });
    // the wave
    a.say("You can't see mouh!", 'say big shout', 2); AU.cheer(.2); buzz(20); excite(1.2);
    await tween(1.5, k => { const w = Math.sin(k * TAU * 3); paw.scale.setScalar(clamp(k * 9, .01, 1)); paw.position.set(fx + w * a.bodyW * .3, fy - a.size * .06 + Math.abs(w) * .05, .14); paw.rotation.z = -w * .35; a.lean = w * .04; if (Math.random() < .12) AU.whoosh(.12); });
    // poof
    letGo(st); drop(paw); a.root.visible = false; a.shadow.visible = false; FX.smoke(a.x, TOP + a.size * .5, a.z, 12, '#efe6f6'); FX.ring(a.x, TOP + .05, a.z, 2, col[1], .5, .8); AU.play('kds_suck', .35, 1.3, 0, .2, 1.1, 1); AU.play('kds_dissipate', .4, 1.2);
    d.set('wait'); d.squash(-4); await wait(.35); d.say('Huh?', 'say big', .9); if (M.ref) M.ref.say('Where...?', 'say', 1);
    // on tiptoe round the back; the other one always looks the wrong way
    const p0 = st.position.clone(), rr = Math.hypot(p0.x - d.x, p0.z - d.z), a0 = Math.atan2(p0.z - d.z, p0.x - d.x), y0 = p0.y; let step = 0;
    await tween(1.5, k => {
      const an = a0 - s * Math.PI * easeIO(k), r = lerp(rr, 1.25, k), hop = Math.abs(Math.sin(k * Math.PI * 6)); st.position.set(d.x + Math.cos(an) * r, y0 + hop * .16, d.z + Math.sin(an) * r); st.rotation.setFromQuaternion(E.cam.quaternion); st.rotateZ(Math.sin(k * Math.PI * 6) * .16);
      const side = (st.position.x - d.x) * RIGHT.x + (st.position.z - d.z) * RIGHT.z; d.face = side > 0 ? -1 : 1; if (k < .5 && Math.floor(k * 12) % 4 === 1) d.face *= -1;
      if (Math.floor(k * 6) > step) { step = Math.floor(k * 6); FX.dust(st.position.x, st.position.z, 2, TOP, .3); AU.play('sfx_tap', .5, 1.1 + step * .06); }
    });
    FX.text('tap tap', st.position.x, st.position.y + .3, st.position.z, 'small', .7); AU.play('sfx_tap', .8, 1.3); await wait(.28); d.face = -s; d.squash(-5); FX.text('!', d.x, TOP + d.size + .3, d.z, 'bonk big', .5); await wait(.24);
    // hop, onto its eyes
    const q0 = st.position.clone(), [ex, ey] = facePos(d); await tween(.16, k => { st.position.lerpVectors(q0, new THREE.Vector3(d.x, TOP + ey, d.z).addScaledVector(RIGHT, ex * d.face).addScaledVector(VIEW, .3), k); });
    putOn(st, d, .1); st.scale.setScalar(clamp(d.bodyW * 1.05 / (a.bodyW * 1.25), .7, 1.1)); d.stache = st; d.squash(5); AU.hit(.4); d.say('Who turned off the light?', 'say big', 1.3);
    const x0 = d.x, z0 = d.z; await tween(.95, k => { const w = Math.sin(k * TAU * 1.5) * .4 * (1 - k * .5); d.x = x0 + RIGHT.x * w; d.z = z0 + RIGHT.z * w; d.lean = w * .5; if (Math.random() < .06) d.face *= -1; });
    d.lean = 0; d.face = s;
    // there it is
    const [cx, cz] = CORNERS[s > 0 ? BLUE : RED]; a.x = cx; a.z = cz; a.y = TOP + RING.post; a.root.visible = true; a.happy = 3; a.face = -s; a.squash(-6); FX.smoke(cx, a.y + .1, cz, 3, '#efe6f6'); FX.flare(cx, a.y + a.size * .5, cz, 3, col[0], .4, .8); AU.play('sfx_wake', .5, 1.3); AU.cheer(.28); M.spots.forEach(q => { q.tx = cx; q.tz = cz; }); await wait(.5);
    FX.text('CACHE-STACHE!', d.x, TOP + 2.2, d.z, 'hype', 1.3); AU.whoosh(.7); M.spots.forEach(q => { q.tx = d.x; q.tz = d.z; });
    await tween(.5, k => { a.x = lerp(cx, d.x, k); a.z = lerp(cz, d.z, k); a.y = lerp(TOP + RING.post, TOP + d.size * .4, k * k) + Math.sin(k * Math.PI) * 1.1; a.spinA = -k * TAU; for (let i = 0; i < 2; i++) FX.p({ x: a.x + rnd(-.3, .3), y: a.y + a.size * .5, z: a.z + rnd(-.3, .3), vy: 1, add: 1, color: pick(col), size: rnd(.2, .45), life: .45, drag: 1 }); });
    a.spinA = 0;
  },
};
const AFTER = {
  async stache(a, d) { // a gentleman's bow; the other one keeps the moustache for a while
    const s = a.face; await wait(.25); await moveTo(a, clamp(d.x + RIGHT.x * 1.35, RX - H + .4, RX + H - .4), clamp(d.z + RIGHT.z * 1.35, RZ - H + .4, RZ + H - .4), .35, .7); a.face = -s; a.set('fight'); a.happy = 2; a.squash(4); d.say(pick(['Does it suit me?', 'It tickles!', 'Is it still dark?']), 'say', 1.5); await wait(.8);
    const st = d.stache; wait(12).then(() => { if (d.stache !== st) return; FX.smoke(d.x, d.y + d.size * .6, d.z, 3, '#efe6f6'); d.stache = null; drop(st); });
  },
  async meteor() { await wait(.9); },
  async giant(a, d) { // the other one is flat as a pancake; the giant shrinks back
    d.flat = 1; d.sqv = .2; await wait(.6); a.say(pick(['Oops.', 'Comfy!', 'Sorry!']), 'say', 1.2);
    await tween(.5, k => { a.root.scale.setScalar(lerp(3.4, 1, ease(k))); }); a.root.scale.setScalar(1); const [dx, dz] = dirTo(d, a); await moveTo(a, a.x + dx * .9, a.z + dz * .9, .25, .3); a.set('fight');
    FX.text('pancake', d.x, TOP + .8, d.z, 'small', 1.2); await wait(.4); d.flat = 0;
  },
  async beam(a, d) { // off it flies... a twinkle in the sky... and back down it comes
    const x0 = d.x, z0 = d.z, [dx, dz] = dirTo(a, d); d.set('wait'); AU.whoosh(.7);
    await tween(.7, k => { d.x = x0 + dx * k * 5; d.z = z0 + dz * k * 5; d.y = TOP + k * 22; d.spinA += .4; });
    d.root.visible = false; d.shadow.visible = false; const sx = d.x, sz = d.z; await wait(.15);
    FX.flare(sx, TOP + 22, sz, 3, '#ffffff', .6, 1); AU.play('pro_sfx_glow_tap', .8, 1.6); FX.text('*ting*', sx, TOP + 22.6, sz, 'small', 1); await wait(1.1);
    d.root.visible = true; AU.whoosh(.5); d.say('...ow.', 'say', 1.4);
    await tween(.6, k => { d.x = lerp(x0 + dx * 2, x0, k); d.z = lerp(z0 + dz * 2, z0, k); d.y = lerp(TOP + 16, TOP, k * k); d.spinA += .5; });
    d.x = clamp(d.x, RX - H + .4, RX + H - .4); d.z = clamp(d.z, RZ - H + .4, RZ + H - .4); d.y = TOP; d.spinA = 0; d.set('fight'); d.sqv = .4; d.restA = 1.45 * d.face; FX.dust(d.x, d.z, 14, TOP, 1.3); AU.thud(.8); AU.play('kds_blow', .6, 1);
  },
  async cake(a, d) { // it eats its way out, wearing a party hat
    await wait(.7); const cake = M.cake; M.cake = null;
    await tween(.45, k => { cake.scale.set(3.6 * (1 - k), 2.4 * (1 - k), 3.6 * (1 - k)); });
    E.scene.remove(cake); d.root.visible = true; d.hatOn(20); d.creamOn(6); d.set('fight'); d.sqv = .5; d.restA = 1.45 * d.face; FX.hearts(d.x, TOP + d.size, d.z, 6); d.say(pick(['Delicious...', 'Worth it.', 'Mmmf!']), 'say', 1.4); await wait(.4);
  },
};
// big sweeping beams of coloured light from the corner posts
function beams(col, dur) {
  const list = CORNERS.map(([x, z], i) => { const g = new THREE.CylinderGeometry(.05, .9, 14, 20, 1, true); g.translate(0, 7, 0); const m = new THREE.Mesh(g, new THREE.MeshBasicMaterial({ color: col[i % 3], map: coneTex(), transparent: true, opacity: .0, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false, side: THREE.DoubleSide })); m.position.set(x, TOP + RING.post, z); m.renderOrder = 19; E.scene.add(m); return m; });
  tween(dur, k => list.forEach((m, i) => { m.material.opacity = Math.sin(k * Math.PI) * .7; m.rotation.x = Math.sin(k * 9 + i) * .6; m.rotation.z = Math.cos(k * 7 + i * 2) * .6; })).then(() => list.forEach(m => { E.scene.remove(m); m.material.dispose(); m.geometry.dispose(); }));
}

// a landing place outside the ring, on the near side where everyone can see it
function outSpot() { const p = xz(rnd(-4.6, 4.6), rnd(1, 2.2)); return clampPen(p.x, p.z, 1); }

// ---------------- a whole match ----------------
export function canStart() { return M.state === 'idle'; }
export async function startMatch(a, b) {
  if (M.state !== 'idle' || !a || !b || a === b) return; M.state = 'intro'; M.t = 0; M.pick = null; M.req = null; M.next = rnd(80, 140);
  for (const r of M.ringers) if (r !== a && r !== b) { r.busy = false; const tt = .7, an = rnd(TAU), [tx, tz] = outSpot(an); r.launch((tx - r.x) / tt, (0 - r.y + .5 * 22 * tt * tt) / tt, (tz - r.z) / tt, 0); }
  M.ringers = [];
  HOOK.bed.callOut(); HOOK.toys && HOOK.toys.endConga(false);
  for (const c of [a, b]) { HOOK.toys && HOOK.toys.release(c); if (c.seat) { c.seat.c = null; c.seat = null; } c.pomOn(false); c.food = null; c.busy = true; c.plan = 'fight'; if (c.mode !== 'fly') { c.set('wait'); c.y = groundAt(c.x, c.z)[0]; } c.balloon = 0; c.root.visible = true; c.orbOn(false); }
  M.f = [{ c: a, hp: 100, hype: 0, corner: RED, name: 'Red' }, { c: b, hp: 100, hype: 0, corner: BLUE, name: 'Blue' }]; a.opp = b; b.opp = a;
  const title = S.champ && (S.champ === a.id || S.champ === b.id); M.title = title; HUD();
  const ref = M.ref = chooseRef(a, b); M.refDown = 0; M.waveT = rnd(10, 16);
  if (ref) { HOOK.toys && HOOK.toys.release(ref); if (ref.seat) { ref.seat.c = null; ref.seat = null; } ref.pomOn(false); ref.busy = true; ref.plan = 'ref'; ref.refOn(true); ref.food = null; ref.balloon = 0; ref.orbOn(false); ref.lookAway = false; ref.refGoal = null; ref.refHi = 0;
    refEnter(ref); }
  for (const c of CR.list) if (!c.busy && c.root.visible) joinCrowd(c);
  AU.vol('music_witch_lullaby', 0, 1); AU.restart('kds_mus_battle', .32, .8); AU.clap(6); M.roar = .3;
  FX.banner(title ? '<small>TITLE MATCH</small><b>MOUH-MANIA</b>' : '<small>IT\'S</small><b>MATCH TIME!</b>', 'big', 1.8); HOOK.ui.matchOn(true);
  tween(.8, k => { W.ringLight = k; M.spots.forEach(s => s.k = k); }); VIEWER.play(RX + .1, RZ + .1, 1.15, matchZoom(), .55);
  await wait(.3);
  // both walk to the outside of their corners at once, then jump in one after the other
  await Promise.all(M.f.map(f => { const c = f.c, [cx, cz] = CORNERS[f.corner], ox = cx + (cx - RX) * .5, oz = cz + (cz - RZ) * .5; if (c.mode === 'fly') return landed(c, 3);
    return new Promise(res => { c.busy = false; c.through = true; c.goTo(ox, oz, () => res(), 2.6); c.busy = true; setTimeout(res, 3200); }).then(() => { c.through = false; c.set('wait'); c.y = groundAt(c.x, c.z)[0]; }); }));
  for (const f of M.f) {
    const c = f.c, [cx, cz] = CORNERS[f.corner], inX = cx + (RX - cx) * .36, inZ = cz + (RZ - cz) * .36, r = rec(c.id);
    M.spots.forEach(s => { s.tx = c.x; s.tz = c.z; s.follow = c; });
    FX.banner(`<small>${f.corner === RED ? 'In the red corner' : 'And in the blue corner'}</small><b>${c.d.ring}</b><i>${c.name} · Lv ${r.lvl} · ${r.w} wins${S.champ === c.id ? ' · CHAMPION' : ''}</i>`, f.corner === RED ? 'intro red' : 'intro blue', 1.7);
    AU.play('kds_shield_cast', .35, 1); AU.clap(4); excite(.8);
    const tt = .7; c.launch((inX - c.x) / tt, (TOP + .3 - c.y + .5 * 22 * tt * tt) / tt, (inZ - c.z) / tt, 0); await landed(c, 3); c.x = inX; c.z = inZ; c.set('fight');
    // pyro on the post
    for (let i = 0; i < 6; i++) setTimeout(() => FX.burst(cx, TOP + RING.post, cz, 14, { add: 1, color: ['#ffd34a', '#ff9a4a', '#ffffff'], size: [.1, .22], speed: [.3, 1.2], up: [5, 9], grav: 12, life: [.6, 1] }), i * 110);
    AU.play('kds_elem', .25, 1.3); FX.flare(c.x, TOP + c.size * .5, c.z, 3, '#ffd34a', .5, .8); c.squash(-5); c.say(pick([pick(c.word) + '!', 'Let\'s go!', 'Ready!', 'Bring it!']), 'say big');
    if (S.champ === c.id) { FX.text('The champion!', c.x, TOP + c.size + 1, c.z, 'hype', 1.3); }
    await wait(.9);
  }
  M.spots.forEach(s => s.follow = null);
  // who do you cheer for?
  M.state = 'pick'; HOOK.ui.pickPrompt(true, M.f.map(f => f.c));
  const t0 = CLOCK.t; while (!M.pick && CLOCK.t - t0 < 6) await wait(.05); HOOK.ui.pickPrompt(false);
  if (M.pick) { M.pick.c.hearts(4); M.pick.c.say(pick(['Thank you!', 'For you!', 'I\'ll win this!']), 'say big'); }
  await wait(.5); M.state = 'fight'; AU.bell(1); FX.banner('<b>FIGHT!</b>', 'big', 1.1); excite(1.5); AU.clap(8); await wait(.9);
  // the fight
  let last = null, turns = 0;
  while (M.f[0].hp > 0 && M.f[1].hp > 0 && turns < 40) {
    while (M.hold) await wait(.1); // tests can pause the fight here
    turns++; const [p, q] = M.f; let A = Math.random() < .5 + (rec(p.c.id).lvl - rec(q.c.id).lvl) * .04 ? p : q; if (A === last && chance(.55)) A = A === p ? q : p; last = A; const D = A === p ? q : p;
    // a finisher, if the bar is full
    if (A.hype >= 100) {
      if (A === M.pick) { if (M.req) { const mega = M.req.power >= .95; M.req = null; await finisher(A, D, mega); await pin(A, D, true); continue; } }
      else if (D.hp < 72 || chance(.4)) { await finisher(A, D, rec(A.c.id).lvl >= 6 && chance(.4)); await pin(A, D, true); continue; }
    }
    if (M.req && M.pick && M.pick.hype >= 100) { A = M.pick; const D2 = A === p ? q : p; const mega = M.req.power >= .95; M.req = null; await finisher(A, D2, mega); await pin(A, D2, true); continue; }
    const lvl = rec(A.c.id).lvl, opts = MOVES.filter(m => m.lvl <= lvl && (m.id !== 'tickle' || chance(.35)) && (m.id !== 'taunt' || (chance(.3) && A.hype < 85)) && (m.id !== 'pie' || chance(.55))); let mv = pick(opts); if (lvl >= 3 && chance(.45)) mv = pick(opts.slice(-2));
    if (chance(.3)) FX.text(mv.name + '!', A.c.x, TOP + A.c.size + 1.2, A.c.z, 'move', 1.1);
    await MOVE[mv.id](A, D, mv); D.c.orbOn(false);
    if (D.hp <= 0) { await pin(A, D, false); break; }
    if (D.hp < 30 && chance(.35)) { if (await pin(A, D, false)) break; }
    // circle each other for a moment
    await circle(rnd(.5, 1.1));
  }
  const W1 = M.f[0].hp <= 0 ? M.f[1] : M.f[1].hp <= 0 ? M.f[0] : (M.f[0].hp >= M.f[1].hp ? M.f[0] : M.f[1]);
  await victory(W1, W1 === M.f[0] ? M.f[1] : M.f[0]);
}
async function circle(s) {
  const [p, q] = M.f; const t0 = CLOCK.t, a0 = Math.atan2(p.c.z - q.c.z, p.c.x - q.c.x), mx = (p.c.x + q.c.x) / 2, mz = (p.c.z + q.c.z) / 2, r = clamp(Math.hypot(p.c.x - q.c.x, p.c.z - q.c.z) / 2, .9, 1.5);
  const cx = clamp(mx, RX - H + r + .3, RX + H - r - .3), cz = clamp(mz, RZ - H + r + .3, RZ + H - r - .3), dir = chance(.5) ? 1 : -1;
  await tween(s, k => { const a = a0 + dir * k * 1.2; for (const [f, o] of [[p, 0], [q, Math.PI]]) { if (f.c.mode !== 'fight') continue; f.c.x = damp(f.c.x, cx + Math.cos(a + o) * r, 6, .016); f.c.z = damp(f.c.z, cz + Math.sin(a + o) * r, 6, .016); f.c.y = TOP + Math.abs(Math.sin(k * 10)) * .12; } });
}
// the count: 1... 2... 3! The ref slides in and slaps the mat. If your favourite is pinned, tap tap tap to kick out;
// if your favourite is pinning, tap to hold the other one down.
async function pin(A, D, big) {
  const a = A.c, d = D.c; await landed(d); d.sqv = .42; d.restA = 1.5 * d.face; d.set('wait'); FX.text(big ? 'COVER!' : 'PIN!', d.x, TOP + 1.5, d.z, 'move', 1);
  await moveTo(a, d.x, d.z, .35, .9); a.set('wait'); a.y = TOP + .25; a.x = d.x - RIGHT.x * .05; a.z = d.z - RIGHT.z * .05;
  await refTo(d.x + AWAY.x * (d.r + .55), d.z + AWAY.z * (d.r + .55));
  const mash = M.pick === D && D.hp > 0 ? 'out' : M.pick === A && D.hp > 0 ? 'hold' : null;
  if (mash) HOOK.ui.mash(mash, mash === 'out' ? 8 + D.hp * .16 : 12);
  let kick = false; const chanceKick = D.hp > 0 && chance(D.hp / 38);
  const watch = async s => { const t0 = CLOCK.t; while (CLOCK.t - t0 < s) { if (mash === 'out' && HOOK.ui.mashValue() >= 100) return true; await wait(.03); } return false; };
  for (let i = 1; i <= 3; i++) {
    if (await watch(.42)) { kick = true; break; }
    if (i === 3 && !mash && chanceKick) { kick = true; break; }
    if (i === 3 && mash === 'hold' && chanceKick && Math.random() > HOOK.ui.mashValue() / 100) { kick = true; break; }
    AU.play('kds_blow', .55, 1.1); FX.dust(d.x, d.z, 5, TOP, .7); FX.banner(`<b>${i}</b>`, 'count', .55); excite(.5); if (i < 3) AU.clap(3);
    if (M.ref) { M.ref.squash(-6); M.ref.lean = M.ref.face * .4; setTimeout(() => M.ref && (M.ref.lean = 0), 150); }
    if (i < 3 && await watch(.38)) { kick = true; break; }
  }
  const mv = HOOK.ui.mashValue(); if (mash) HOOK.ui.mashEnd();
  if (M.ref) M.ref.refGoal = null;
  if (kick) { // kicks out!
    FX.banner('<b>KICK OUT!</b>', 'big', 1); AU.play('kds_whoosh_hit', .5, 1); AU.cheer(.22); d.sqv = 1.3; d.restA = 0; d.set('fight'); a.launch(RIGHT.x * 3, 7, RIGHT.z * 3, 10); excite(1.6); addHype(D, 30); await landed(a); return false;
  }
  if (mash === 'out' && mv > 55) FX.text('So close!', d.x, TOP + 1.6, d.z, 'move', 1.2);
  AU.bell(3); a.y = TOP; return true;
}
// ---------------- the referee: the smallest critter, in a striped shirt ----------------
// the ref walks to the ring and hops over the ropes to its spot
async function refEnter(r) {
  const sx = clamp(r.x, RX - H - 1, RX + H + 1), sz = clamp(r.z, RZ - H - 1, RZ + H + 1);
  await new Promise(res => { r.busy = false; r.through = true; r.goTo(sx, sz, () => res(), 2); r.busy = true; setTimeout(res, 3000); }); r.through = false;
  if (M.ref !== r) return; r.set('wait'); const tx = RX + AWAY.x * 1.4, tz = RZ + AWAY.z * 1.4, x0 = r.x, z0 = r.z, y0 = r.y; AU.whoosh(.3);
  await tween(.6, k => { r.x = lerp(x0, tx, k); r.z = lerp(z0, tz, k); r.y = lerp(y0, TOP, k) + Math.sin(k * Math.PI) * 2.4; });
  if (M.ref !== r) return; r.set('ref'); r.squash(3); if (!r.refHi) { r.refHi = 1; r.say(pick(['I\'m the ref!', 'Play fair!', pick(r.word)])); }
}
function chooseRef(a, b) {
  const pool = CR.list.filter(c => c !== a && c !== b && c.root.visible && c.mode !== 'held' && c.mode !== 'fly' && c.mode !== 'scuffle' && (!c.busy || c.plan === 'crowd'));
  if (!pool.length) return null; const cv = CR.byId.lime_blob; return cv && pool.includes(cv) ? cv : pool.sort((x, y) => x.size - y.size)[0];
}
async function refTo(x, z) { const r = M.ref; if (!r) return; r.refGoal = { x: clamp(x, RX - H + .35, RX + H - .35), z: clamp(z, RZ - H + .35, RZ + H - .35) }; const t0 = CLOCK.t;
  while (CLOCK.t - t0 < 3.5) { if (r.mode === 'ref' && CLOCK.t > M.refDown && Math.hypot(r.x - r.refGoal.x, r.z - r.refGoal.z) < .25) return; if (CLOCK.t - t0 > .4 && CLOCK.t < M.refDown && !r.saidDown) { r.saidDown = 1; FX.text('The ref is down!', RX, TOP + 2, RZ, 'move', 1.2); } await wait(.05); } r.saidDown = 0; }
Critter.prototype.m_ref = function (dt) {
  this.y = damp(this.y, TOP, 16, dt); const [p, q] = M.f;
  if (CLOCK.t < M.refDown) { this.orbOn(true); this.lean = Math.sin(this.t * 4) * .2; return; } else if (this.orb && this.orb[0].visible) { this.orbOn(false); this.lean = 0; this.saidDown = 0; }
  let tx = RX + AWAY.x * 1.4, tz = RZ + AWAY.z * 1.4, mx = RX, mz = RZ;
  if (p && q) { mx = (p.c.x + q.c.x) / 2; mz = (p.c.z + q.c.z) / 2; const dx = q.c.x - p.c.x, dz = q.c.z - p.c.z, d = Math.hypot(dx, dz) || 1; let nx = -dz / d, nz = dx / d; if (nx * AWAY.x + nz * AWAY.z < 0) { nx = -nx; nz = -nz; } tx = mx + nx * 1.5; tz = mz + nz * 1.5; }
  if (this.refGoal) { tx = this.refGoal.x; tz = this.refGoal.z; }
  tx = clamp(tx, RX - H + .35, RX + H - .35); tz = clamp(tz, RZ - H + .35, RZ + H - .35);
  const ox = this.x, oz = this.z; this.x = damp(this.x, tx, this.refGoal ? 6 : 2.5, dt); this.z = damp(this.z, tz, this.refGoal ? 6 : 2.5, dt);
  const sp = Math.hypot(this.x - ox, this.z - oz) / Math.max(dt, 1e-4); if (sp > .4) this.y = TOP + Math.abs(Math.sin(this.t * 12)) * .08;
  const f = (mx - this.x) - (mz - this.z) > 0 ? 1 : -1; this.face = this.lookAway ? -f : f;
};
async function victory(Wf, Lf) {
  const w = Wf.c, l = Lf.c; M.state = 'win'; HOOK.ui.finisherReady(false);
  w.set('fight'); w.restA = 0; l.restA = 1.5 * l.face; l.sqv = .5; l.set('wait');
  FX.banner(`<small>THE WINNER</small><b>${w.d.ring}</b><i>${w.name}</i>`, 'win', 2.4); AU.play('sfx_wake', .8); AU.cheer(.36); AU.clap(14); excite(2);
  if (M.ref) { M.ref.refGoal = { x: w.x + RIGHT.x * (w.r + .6), z: w.z + RIGHT.z * (w.r + .6) }; setTimeout(() => { if (M.ref) { M.ref.say('WINNER!', 'say big', 1.4); M.ref.squash(-6); } }, 700); }
  // confetti from every post, and soft round fireworks over the ring
  CORNERS.forEach(([x, z], i) => setTimeout(() => FX.confetti(x, TOP + 2, z, 50, 1), i * 160));
  for (let i = 0; i < 5; i++) setTimeout(() => { const x = RX + rnd(-3, 3), z = RZ + rnd(-3, 3), y = rnd(5, 8); FX.burst(x, y, z, 60, { add: 1, color: pick([['#ff6fa8', '#ffd0e6'], ['#ffd34a', '#fff2c8'], ['#5ee0c0', '#bfffe6'], ['#a98bff', '#e6dcff']]), size: [.12, .22], speed: [3, 5], up: [-1, 1], grav: 2.5, drag: 1.8, life: [1, 1.6] }); FX.flare(x, y, z, 4, '#ffffff', .4, .6); AU.play('kds_blow', .25, 1.7, 0, .05); }, 500 + i * 380);
  // the winner climbs a post and poses, with its happy face
  const [px, pz] = CORNERS[Wf.corner]; await moveTo(w, px + (RX - px) * .1, pz + (RZ - pz) * .1, .4); w.set('wait'); await tween(.4, k => { w.y = TOP + Math.sin(k * Math.PI / 2) * RING.post; });
  w.happy = 4; for (let i = 0; i < 3; i++) { w.squash(-6); FX.flare(w.x, w.y + w.size * .5, w.z, 3, '#ffd34a', .5, .7); await wait(.5); }
  // xp and levels
  const rw = rec(w.id), rl = rec(l.id); rw.w++; rl.l++; S.matches++;
  const gain = (r, xp) => { r.xp += xp; const ups = []; while (r.lvl < 10 && r.xp >= xpNeed(r.lvl)) { r.xp -= xpNeed(r.lvl); r.lvl++; ups.push(r.lvl); } return ups; };
  const upW = gain(rw, 42 + (M.pick === Wf ? 8 : 0)), upL = gain(rl, 22);
  // the belt changes hands
  const newChamp = !S.champ || S.champ === l.id; if (newChamp) { const from = S.champ === l.id ? l : null; S.champ = w.id; await beltTo(w, from); }
  saveSoon(); HOOK.ui.refreshRoster();
  await tween(.4, k => { w.y = TOP + RING.post * (1 - k); }); w.set('fight');
  for (const [c, ups] of [[w, upW], [l, upL]]) for (const lv of ups) await levelUp(c, lv);
  // good sports: the loser gets up, laughs it off, they hug
  l.restA = 0; l.sqv = 1.3; l.set('fight'); l.say(pick(['I let you win.', 'Rematch!', 'That was fun!', 'Ow... again!', 'Next time!']), 'say big', 1.8); await wait(.7);
  w.opp = null; l.opp = null; await moveTo(l, w.x + RIGHT.x * (w.r + l.r) * .9, w.z + RIGHT.z * (w.r + l.r) * .9, .4, .3); w.face = 1; l.face = -1; w.set('wait'); l.set('wait');
  FX.hearts((w.x + l.x) / 2, TOP + 1.1, (w.z + l.z) / 2, 6); w.squash(-4); l.squash(-4); AU.play('pro_sfx_glow_tap', .6, 1.2); await wait(1.2);
  // everyone goes back to what they were doing
  M.state = 'outro'; tween(1, k => { W.ringLight = 1 - k; M.spots.forEach(s => s.k = 1 - k); }); AU.vol('kds_mus_battle', 0, 1.2); AU.vol('music_witch_lullaby', .26, 2);
  releaseCrowd(); VIEWER.stop(.6); // back to the view the player had
  const ref = M.ref; M.ref = null; if (ref) { ref.refOn(false); ref.refGoal = null; ref.lookAway = false; ref.orbOn(false); }
  for (const c of ref ? [w, l, ref] : [w, l]) { const a = rnd(TAU), tt = .7, [tx, tz] = outSpot(a); c.launch((tx - c.x) / tt, (0 - c.y + .5 * 22 * tt * tt) / tt, (tz - c.z) / tt, 0); c.busy = false; c.plan = null; c.opp = null; }
  await wait(1.4); M.f = []; M.state = 'idle'; HOOK.ui.fightHud(null); HOOK.ui.matchOn(false); HOOK.ui.hint('after-match');
}
async function beltTo(w, from) {
  const b = new THREE.Mesh(new THREE.PlaneGeometry(1, .25), new THREE.MeshBasicMaterial({ map: TX.belt, transparent: true, alphaTest: .3, toneMapped: false })); b.quaternion.copy(E.cam.quaternion); E.scene.add(b);
  if (from) from.beltOn(false); M.beltShow.visible = false; const sx = from ? from.x : PEDESTAL.x, sz = from ? from.z : PEDESTAL.z, sy = from ? TOP + .4 : 1.15;
  FX.banner('<small>NEW</small><b>CHAMPION!</b>', 'champ', 2); AU.play('kds_shield_cast', .5, .9); AU.play('pro_sfx_glow_swell', .6, 1, 0, .3, 0, 2);
  await tween(1.1, k => { const e = easeIO(k); b.position.set(lerp(sx, w.x, e), lerp(sy, w.y + w.size * .36, e) + Math.sin(k * Math.PI) * 3, lerp(sz, w.z, e)); b.scale.setScalar(1 + Math.sin(k * Math.PI) * .8); b.rotation.z = 0; b.quaternion.copy(E.cam.quaternion); b.rotateZ(Math.sin(k * 12) * .3); if (Math.random() < .5) FX.p({ x: b.position.x, y: b.position.y, z: b.position.z, add: 1, color: '#ffd34a', size: .2, life: .5 }); });
  E.scene.remove(b); b.material.dispose(); for (const c of CR.list) c.beltOn(c.id === S.champ); FX.flare(w.x, w.y + w.size * .4, w.z, 5, '#ffd34a', .7, 1); FX.burst(w.x, w.y + w.size * .4, w.z, 50, { add: 1, color: ['#ffd34a', '#fff2c8'], size: [.1, .22], speed: [2, 5], up: [1, 4], drag: 2, life: [.5, 1] }); AU.clap(10);
}
async function levelUp(c, lv) {
  const mv = MOVES.filter(m => m.lvl === lv), tierUp = tierOf(lv) > tierOf(lv - 1);
  const extra = [mv.length ? `New move: ${mv.map(m => m.name).join(', ')}` : '', tierUp ? `Bigger finisher: ${c.d.fin}` : ''].filter(Boolean).join(' · ') || 'Stronger in the ring';
  FX.banner(`<small>LEVEL UP!</small><b>${c.name} · Lv ${lv}</b><i>${extra}</i>`, 'lvl', 2.2); AU.play('sfx_wake', .6, 1.1); FX.pillar(c.x, c.y, c.z, .6, 6, '#ffd34a', 1.2); FX.ring(c.x, c.y + .05, c.z, 2.2, '#ffd34a', .6, .9); c.squash(-5); c.happy = 2;
  await wait(1.7);
}

// ---------------- what the pen asks the ring ----------------
export function onLand(c, kind, big) {
  if (c === M.ref && M.state !== 'idle') {
    if (kind === 'ring' || kind === 'apron') { clampIn(c); c.set('ref'); return true; }
    c.set('wait'); setTimeout(() => { if (M.ref === c) refEnter(c); }, 400); return true;
  }
  const f = F(c);
  if (f) { // a fighter
    if (kind === 'ring' || kind === 'apron') { if (kind === 'apron') clampIn(c); c.set('fight'); if (big) { c.orbOn(true); setTimeout(() => c.orbOn(false), 700); } return true; }
    // thrown out of the ring: it climbs back in
    FX.text('Out of the ring!', c.x, c.y + 1.6, c.z, 'move', 1); setTimeout(() => { const tt = .7, tx = clamp(c.x, RX - H + .6, RX + H - .6), tz = clamp(c.z, RZ - H + .6, RZ + H - .6); c.launch((tx - c.x) / tt, (TOP + .2 - c.y + .5 * 22 * tt * tt) / tt, (tz - c.z) / tt, 0); }, 400); c.set('wait'); return true;
  }
  if (M.state !== 'idle' && M.state !== 'outro' && (kind === 'ring' || kind === 'apron')) { interference(c); return true; }
  if (!S.bed[c.id] && M.state === 'idle' && kind === 'ring') { // two critters in the ring start a match
    M.ringers = M.ringers.filter(r => r !== c && r.mode !== 'fly' && Math.abs(r.x - RX) < H && Math.abs(r.z - RZ) < H);
    M.ringers.push(c); c.set('wait'); c.busy = true; c.squash(-4);
    if (M.ringers.length >= 2) { const [a, b] = M.ringers; M.ringers = []; a.busy = b.busy = false; FX.text('A challenger!', b.x, TOP + b.size + 1, b.z, 'hype', 1.2); startMatch(a, b); }
    else { c.say(pick(['Who wants to fight?', 'Come at me!', 'Anyone?']), 'say big', 1.6); HOOK.ui.hint('ring-one');
      setTimeout(() => { if (M.ringers.includes(c) && M.state === 'idle') { M.ringers = M.ringers.filter(r => r !== c); c.busy = false; c.say(pick(['Nobody? Fine.', 'Scared, huh?'])); const tt = .7, a = rnd(TAU), [tx, tz] = outSpot(a); c.launch((tx - c.x) / tt, (0 - c.y + .5 * 22 * tt * tt) / tt, (tz - c.z) / tt, 0); } }, 11000); }
    return true;
  }
  return false;
}
async function interference(c) {
  c.set('wait'); c.busy = true; FX.banner('<b>INTERFERENCE!</b>', 'small', 1); c.say(pick(['Hi!', 'Can I play?', 'Tag me in!']), 'say big'); excite(1);
  await wait(.9); for (const f of M.f) if (f.c.mode === 'fight') f.c.say(pick(['Get out!', 'Hey!', 'Not now!']), 'say', 1);
  const [ex, ez] = dirTo({ x: RX, z: RZ }, c); c.busy = false; c.launch(ex * 6 + RIGHT.x, 11, ez * 6 + RIGHT.z, 12); AU.hit(.7); FX.text('YEET!', c.x, c.y + 1.5, c.z, 'bonk big', 1);
}
export function holds(c) { return M.f.some(f => f.c === c) || M.ref === c || (M.state === 'idle' && M.ringers.includes(c)); }
export function pickTap(c) { if (M.state === 'idle' || M.state === 'outro' || M.state === 'win') return false; const f = F(c); if (!f) return false; if (M.pick === f) return true; M.pick = f; HUD(); FX.hearts(c.x, c.y + c.size, c.z, 4); AU.play('pro_sfx_glow_tap', .7, 1.2); if (f.hype >= 100) HOOK.ui.finisherReady(true); return true; }
export function requestFinisher(power) { if (M.pick && M.pick.hype >= 100 && M.state === 'fight' && !M.finishing) { M.req = { power }; HOOK.ui.finisherReady(false); } }

// The stadium around the ring: a quiet crowd for the whole match that swells with every hit and holds its breath before a finisher.
const CROWD = .19;
function crowdSound(dt) {
  M.roar = Math.max(0, (M.roar || 0) - dt * .3); const on = M.state !== 'idle' && M.state !== 'outro', v = !on ? 0 : M.finishing && M.roar < .5 ? CROWD * .4 : CROWD * (1 + 1.3 * M.roar);
  if (Math.abs(v - (M.crowdV || 0)) < .006 && (v > 0) === (M.crowdV > 0)) return; AU.vol('crowd_loop', v, !on ? .8 : v > (M.crowdV || 0) ? .12 : .5); M.crowdV = v;
}

export function updateRing(dt) {
  crowdSound(dt);
  // ropes spring back
  M.ropes.forEach((r, i) => { r.wv += (-r.w * 90 - r.wv * 7) * dt; r.w += r.wv * dt; if (Math.abs(r.w) > .004 || Math.abs(r.wv) > .01) { r.meshes.forEach((m, k) => { m.geometry.dispose(); m.geometry = ropeGeo(i, k, r.w * (1 - k * .15), r.at); }); r.dirty = 1; } else if (r.dirty) { r.w = 0; r.dirty = 0; r.meshes.forEach((m, k) => { m.geometry.dispose(); m.geometry = ropeGeo(i, k, 0, .5); }); } });
  // spotlights follow the fighters
  const [p, q] = M.f; M.spots.forEach((s, i) => {
    const f = s.follow || (M.f[i] ? M.f[i].c : null); if (f) { s.tx = damp(s.tx, f.x, 6, dt); s.tz = damp(s.tz, f.z, 6, dt); }
    s.cur = damp(s.cur || 0, s.k, 4, dt); s.L.intensity = s.cur * 260; s.L.target.position.set(s.tx, TOP, s.tz);
    const from = s.L.position, dx = s.tx - from.x, dy = TOP - from.y, dz = s.tz - from.z, len = Math.hypot(dx, dy, dz);
    s.cone.position.copy(from); s.cone.scale.set(1, len, 1); s.cone.quaternion.setFromUnitVectors(new THREE.Vector3(0, -1, 0), new THREE.Vector3(dx / len, dy / len, dz / len)); s.cone.material.opacity = s.cur * .32;
  });
  if (M.state === 'fight' && M.ref && M.ref.mode === 'ref' && CLOCK.t > M.refDown) for (const f of M.f) { const c = f.c, r = M.ref; if (c.mode !== 'fly' || Math.hypot(c.vx, c.vz) < 4) continue;
    if (Math.hypot(c.x - r.x, c.z - r.z) < c.r + r.r) { r.launch(c.vx * .7, 7, c.vz * .7, 14); M.refDown = CLOCK.t + 2.6; FX.text('REF BUMP!', r.x, TOP + 1.6, r.z, 'bonk big', 1.1); AU.hit(.5); excite(1); } }
  if (M.state === 'fight' && !M.finishing && (M.waveT -= dt) <= 0) { M.waveT = rnd(16, 26); const cs = crowd().sort((p, q) => Math.atan2(p.z - RZ, p.x - RX) - Math.atan2(q.z - RZ, q.x - RX));
    if (cs.length >= 5) { const s0 = Math.floor(rnd(cs.length)); cs.forEach((c, i) => { c.waveAt = CLOCK.t + ((i - s0 + cs.length) % cs.length) * .13; }); const c0 = cs[s0]; c0.say('WAVE!', 'cheer', 1.2); } }
  M.beltShow.visible = !S.champ; if (M.beltShow.visible) { M.beltShow.position.y = 1.15 + Math.sin(CLOCK.t * 2) * .05; tintAt(PEDESTAL.x, 1, PEDESTAL.z, M.beltShow.material.color); }
  // a critter waiting alone in the ring may get an answer
  if (M.state === 'idle' && M.ringers.length === 1 && chance(dt * .25)) { const c = M.ringers[0], pool = CR.list.filter(o => o !== c && !S.bed[o.id] && !o.busy && o.root.visible && (o.mode === 'idle' || o.mode === 'walk')); const o = pool.sort((a, b) => Math.hypot(a.x - RX, a.z - RZ) - Math.hypot(b.x - RX, b.z - RZ))[0]; if (o) { o.say(pick(['I accept!', 'You\'re on!', 'Me! Me!']), 'say big'); CTX.do_ring(o); } }
  // a challenger turns up on its own now and then
  if (M.state === 'idle') { M.next -= dt; if (M.next <= 0) { M.next = rnd(90, 160); const pool = CR.list.filter(c => !c.busy && c.root.visible && (c.mode === 'idle' || c.mode === 'walk')); if (pool.length >= 4 && HOOK.bed.lively() && !HOOK.ui.busy()) { const [a, b] = shuffle(pool); FX.banner('<small>A CHALLENGER APPEARS</small><b>' + a.name + ' vs ' + b.name + '</b>', 'small', 1.8); startMatch(a, b); } } }
}

export const TEST = { MOVE, finisher, pin, DELIVER };
