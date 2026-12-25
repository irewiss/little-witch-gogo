// More toys and silly things to do: the seesaw catapult, the piñata full of snacks, the log tunnel,
// conga lines that start on the disco floor, sneezes, and sneaking up behind a friend to say BOO.
// (Critter towers live in critters.js and pen.js.)
import * as THREE from 'three';
import { toonMat, ink } from './look.js';
import { E, RIGHT } from './engine.js';
import { TX } from './tex.js';
import { FX } from './fx.js';
import { AU, buzz } from './audio.js';
import { CR, Critter } from './critters.js';
import { HOOK } from './pen.js';
import { W, SEESAW, PINATA, LOG, DISCO, seeY, groundAt, freeSpot, blocked } from './world.js';
import { clamp, lerp, damp, rnd, pick, chance, TAU, CLOCK, wait, tween, ease } from './util.js';

const free = c => !c.busy && (c.mode === 'idle' || c.mode === 'walk') && c.root.visible && !c.carry && !c.on && !c.wish; // one that waits for its wish is left alone
const toon = (color, o = {}) => toonMat({ color, roughness: .8, ...o });
const SEAT_U = 1.25; // where a critter sits on the seesaw, metres from the middle
const atU = u => [SEESAW.x + RIGHT.x * u, SEESAW.z + RIGHT.z * u];
const uOf = c => (c.x - SEESAW.x) * RIGHT.x + (c.z - SEESAW.z) * RIGHT.z;

export function buildToys() {
  // ---------- the seesaw ----------
  const S = SEESAW, g = new THREE.Group(); g.position.set(S.x, 0, S.z); g.rotation.y = Math.PI / 4; E.scene.add(g);
  const wood = toon('#d59a5c'), pink = toon('#ff6fa8', { roughness: .5 }), teal = toon('#3fd0b0', { roughness: .5 }), dark = toon('#8a6aa0');
  const ful = new THREE.Mesh(new THREE.CylinderGeometry(.07, .32, .37, 4), dark); ful.rotation.y = Math.PI / 4; ful.position.y = .185; ful.castShadow = true; g.add(ful);
  const P = S.pivot = new THREE.Group(); P.position.y = .37; g.add(P);
  const plank = new THREE.Mesh(new THREE.BoxGeometry(2.9, .13, .52), wood); plank.position.y = .02; plank.castShadow = plank.receiveShadow = true; P.add(plank);
  for (const [sd, m] of [[-1, pink], [1, teal]]) {
    const pad = new THREE.Mesh(new THREE.BoxGeometry(.56, .06, .54), m); pad.position.set(sd * 1.2, .1, 0); P.add(pad);
    const h = new THREE.Mesh(new THREE.CylinderGeometry(.035, .035, .34), dark); h.position.set(sd * .82, .25, 0); P.add(h);
    const bar = new THREE.Mesh(new THREE.CylinderGeometry(.03, .03, .34), m); bar.rotation.x = Math.PI / 2; bar.position.set(sd * .82, .42, 0); P.add(bar);
  }
  // ---------- the piñata, hanging from a post ----------
  const Pn = PINATA, px = Pn.x - .75, pz = Pn.z - .75; // the post stands behind it
  const post = new THREE.Mesh(new THREE.CylinderGeometry(.07, .09, Pn.hy + .25, 8).translate(0, (Pn.hy + .25) / 2, 0), toon('#b97f4c')); post.position.set(px, 0, pz); post.castShadow = true; E.scene.add(post);
  const arm = new THREE.Mesh(new THREE.BoxGeometry(.08, .08, 1.06 * 1.414), toon('#b97f4c')); arm.position.set((px + Pn.x) / 2, Pn.hy + .1, (pz + Pn.z) / 2); arm.rotation.y = Math.PI / 4; arm.castShadow = true; E.scene.add(arm);
  Pn.rope = new THREE.Mesh(new THREE.CylinderGeometry(.015, .015, 1).translate(0, -.5, 0), toon('#e9d3a8')); Pn.rope.position.set(Pn.x, Pn.hy + .06, Pn.z); E.scene.add(Pn.rope);
  const body = Pn.body = new THREE.Group(); E.scene.add(body);
  const pm = toonMat({ map: TX.paper, roughness: .9, emissive: '#ffffff', emissiveMap: TX.paper, emissiveIntensity: .45 });
  const ball = new THREE.Mesh(new THREE.SphereGeometry(.36, 20, 14), pm); ball.castShadow = true; body.add(ball);
  const cols = ['#ff6fa8', '#ffd34a', '#5ee0c0', '#a98bff', '#ff9a4a', '#ff6fa8'];
  [[1, 0, 0], [-1, 0, 0], [0, 0, 1], [0, 0, -1], [0, -1, 0], [0, 1, 0]].forEach(([x, y, z], i) => { // six paper cones
    const c = new THREE.Mesh(new THREE.ConeGeometry(.16, .4, 12).translate(0, .45, 0), toonMat({ color: cols[i], roughness: .9, emissive: cols[i], emissiveIntensity: .45 })); c.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), new THREE.Vector3(x, y, z)); c.castShadow = true; body.add(c);
    const tas = new THREE.Mesh(new THREE.CylinderGeometry(.012, .03, .22, 6).translate(0, -.11, 0), toon(cols[(i + 2) % 6])); tas.position.set(x * .86, y * .86 - .02, z * .86); body.add(tas);
  });
  // ---------- tap the log when someone is stuck in it ----------
  Pn.shadow = new THREE.Mesh(new THREE.PlaneGeometry(.8, .5), new THREE.MeshBasicMaterial({ map: TX.blob, transparent: true, depthWrite: false, opacity: .5 })); Pn.shadow.rotation.x = -Math.PI / 2; Pn.shadow.position.set(Pn.x, .016, Pn.z); Pn.shadow.renderOrder = 1; E.scene.add(Pn.shadow);
  placePinata(); ink(g); for (const o of [post, arm, body]) ink(o, .03);
}
function placePinata() { const P = PINATA; P.by = P.hy - P.L; P.bx = P.x + P.dx; P.bz = P.z + P.dz; }

// ================= the seesaw =================
export const TOYS = {
  seesawFree() { return !SEESAW.seat[0] || !SEESAW.seat[1]; },
  goSeesaw(c) {
    const S = SEESAW; if (S.res != null && CLOCK.t - S.resT > 10) S.res = null; const sides = [0, 1].filter(i => !S.seat[i] && S.res !== i); if (!sides.length) return HOOK.ctx.do_wander(c);
    const side = pick(sides), u = (side ? 1 : -1) * (SEAT_U + .75), [x, z] = atU(u); S.res = side; S.resT = CLOCK.t; c.through = true;
    c.goTo(x, z, c2 => { c2.through = false; if (S.res === side) S.res = null; if (S.seat[side]) return c2.set('idle', .5); const [tx, tz] = atU((side ? 1 : -1) * SEAT_U), tt = .45; c2.launch((tx - c2.x) / tt, (seeY((side ? 1 : -1) * SEAT_U) + .5 * 22 * tt * tt) / tt, (tz - c2.z) / tt, 0); c2.seeSoft = 1; });
  },
  // something lands on the plank: it sits there; slammed down hard, it catapults whoever sits on the other end
  seesawLand(c, iv) {
    const S = SEESAW, u = uOf(c), side = u > 0 ? 1 : 0, other = S.seat[1 - side], soft = c.seeSoft; c.seeSoft = 0;
    c.vx = c.vy = c.vz = 0; c.spinA = 0; c.restA = 0; c.spinV = 0; c.thrown = 0;
    const here = S.seat[side]; if (here && here !== c) { S.seat[side] = null; here.launch(RIGHT.x * (side ? 1 : -1) * 3, 6, RIGHT.z * (side ? 1 : -1) * 3, 10); here.say(pick(['Hey!', 'My seat!'])); }
    S.seat[side] = c; c.seeSide = side; c.set('see', soft ? rnd(8, 13) : rnd(2.5, 4)); c.squash(Math.min(8, 2 + iv * .4)); AU.thud(clamp(.2 + iv / 20, .2, .6));
    const sgn = side ? 1 : -1; S.av += sgn * (1.5 + iv * .5);
    if (other && iv > 5.5) { // CATAPULT
      S.seat[1 - side] = null; const pow = clamp(5 + iv * 1.05, 10, 21), d = -sgn;
      other.launch(RIGHT.x * d * pow * .3 + rnd(-1.2, 1.2), pow, RIGHT.z * d * pow * .3 + rnd(-1.2, 1.2), d * rnd(10, 18)); other.trail = 1; other.thrown = 1; other.strikeRoot = null; other.chain = 0;
      FX.text(pow > 16 ? 'YEEEET!' : 'YEET!', other.x, other.y + other.size + .4, other.z, 'bonk big', 1); other.say(pick(['WAAAAH!', 'Wheeeee!', pick(other.word) + '!!!']), 'say big', 1.4);
      AU.play('kds_whoosh_hit', .5, 1.1); AU.whoosh(.6); buzz(25); FX.dust(c.x, c.z, 8, .1, .9);
      if (pow > 17) { FX.banner('<b>CATAPULT!</b>', 'strike', 1.1); AU.clap(5); }
      HOOK.ui && HOOK.ui.done('seesaw');
    } else if (!other && iv > 4) FX.text(pick(['Clack!', 'Bonk!']), c.x, c.y + c.size + .3, c.z, 'small', .7);
  },
  pinataUp() { return PINATA.alive && (!PINATA.claim || CLOCK.t - PINATA.claim > 10); },
  logFree() { return !LOG.busy; },
};
Critter.prototype.m_see = function (dt) {
  const S = SEESAW, side = this.seeSide, u = (side ? 1 : -1) * SEAT_U, [x, z] = atU(u);
  if (S.seat[side] !== this) { this.set('idle', .3); return; }
  this.x = x; this.z = z; this.y = seeY(u); this.face = side ? -1 : 1; this.lean = Math.sin(this.t * 2) * .04;
  const both = S.seat[0] && S.seat[1]; if (both && Math.random() < dt * .25) this.say(pick(['Wheee!', 'Up!', 'Down!', pick(this.word)]));
  if (this.mt <= 0) { S.seat[side] = null; const sd = side ? 1 : -1; this.launch(RIGHT.x * sd * 2.2 + rnd(-.5, .5), 5, RIGHT.z * sd * 2.2 + rnd(-.5, .5), 0); }
};
function updateSeesaw(dt) {
  const S = SEESAW, [A, B] = S.seat; let target = 0;
  if (A && B) { S.play = (S.play || 0) + dt; target = Math.sin(S.play * 2.1) * S.MAX * 1.2; } else if (A) target = -S.MAX; else if (B) target = S.MAX;
  S.av += ((target - S.a) * 38 - S.av * 6) * dt; S.a += S.av * dt;
  if (Math.abs(S.a) > S.MAX) { S.a = Math.sign(S.a) * S.MAX; if (Math.abs(S.av) > 1.2) { AU.thud(clamp(Math.abs(S.av) / 8, .1, .4)); const [x, z] = atU(Math.sign(S.a) * 1.4); FX.dust(x, z, 3, 0, .5); } S.av *= -.25; }
  S.pivot.rotation.z = -S.a;
}

// ================= the piñata =================
TOYS.goPinata = function (c) {
  const P = PINATA; P.claim = CLOCK.t; const a = rnd(TAU), x = P.x + Math.cos(a) * 1.3, z = P.z + Math.sin(a) * 1.3; if (blocked(x, z, .2)) { P.claim = null; return HOOK.ctx.do_wander(c); }
  c.goTo(x, z, c2 => {
    P.claim = null; if (!P.alive) return c2.set('idle', .5); c2.say(pick(['Hyaa!', 'Candy!', 'Take that!', pick(c2.word) + '!']), 'say big');
    const tt = .5, ty = P.by - c2.size * .5; c2.launch((P.bx - c2.x) / tt * 1.05, (ty + .5 * 22 * tt * tt) / tt, (P.bz - c2.z) / tt * 1.05, 0);
  });
};
TOYS.pinataHit = function (o) {
  const P = PINATA; if (!P.alive || (o.pinT && CLOCK.t - o.pinT < .4)) return;
  const oy = o.cy ? o.cy() : o.y, d = Math.hypot(o.x - P.bx, oy - P.by, o.z - P.bz), r = (o.r || .3) * .8 + .45; if (d > r) return;
  const sp = Math.hypot(o.vx, o.vy, o.vz); if (sp < 2.5) return; o.pinT = CLOCK.t;
  P.vx += o.vx * .55; P.vz += o.vz * .55; P.spin = (P.spin || 0) + rnd(-1, 1) * 8; P.hits++;
  o.vx *= -.35; o.vz *= -.35; o.vy = Math.max(o.vy * .3, 2); if (o.squash) o.squash(4);
  const n = P.need || (P.need = 3 + (Math.random() < .4 ? 1 : 0));
  FX.text(P.hits >= n ? 'CRACK!' : pick(['WHACK!', 'THWAP!', 'BOP!']), P.bx, P.by + .8, P.bz, 'bonk big', .9);
  FX.burst(P.bx, P.by, P.bz, 10, { shape: 2, color: ['#ff6fa8', '#ffd34a', '#5ee0c0', '#a98bff'], size: [.08, .16], speed: [1, 3], up: [0, 2], grav: 8, drag: 1.5, life: [.8, 1.4], spin: 10 });
  AU.crunch(); AU.play('kds_blow', .3, 1.3, 0, .1); buzz(10);
  if (P.hits >= n) burstPinata();
};
async function burstPinata() {
  const P = PINATA; P.alive = false; P.body.visible = false; P.rope.scale.y = .45; P.hits = 0; P.need = 0;
  FX.flash('#ffe9b0', .25, .4); FX.flare(P.bx, P.by, P.bz, 5, '#ffd34a', .5, 1); FX.confetti(P.bx, P.by, P.bz, 120, 1.1);
  FX.burst(P.bx, P.by, P.bz, 30, { shape: 2, color: ['#ff6fa8', '#ffd34a', '#5ee0c0', '#a98bff', '#ff9a4a'], size: [.2, .34], speed: [2, 5], up: [1, 4], grav: 10, drag: 1, life: [1, 1.8], spin: 8 });
  AU.play('pro_sfx_paper_grab', .9, .9); AU.play('kds_blow', .6, 1.1); AU.play('sfx_wake', .6, 1.05); AU.clap(6); buzz(40);
  FX.banner('<small>PIÑATA!</small><b>SNACKS!</b>', 'party', 1.5);
  const ids = ['acorn', 'acorn', 'star_anise', 'gigglecap', 'cloud_wool', 'moonmint', 'acorn', 'gigglecap'];
  for (const id of ids) { const a = rnd(TAU), s = rnd(1.5, 4); HOOK.food.spawn(id, P.bx, P.by, P.bz, Math.cos(a) * s, rnd(3, 6), Math.sin(a) * s); }
  // everyone nearby goes "CANDY!"
  for (const c of CR.list) if (free(c) && Math.hypot(c.x - P.x, c.z - P.z) < 9 && chance(.7)) c.say(pick(['CANDY!', 'Snacks!', 'Mine!', '!!!']), 'say big', 1);
  HOOK.ui && HOOK.ui.done('pinata');
  await wait(40); // a new one comes down
  P.dx = P.dz = P.vx = P.vz = 0; P.body.visible = true; const y0 = P.hy + 4;
  await tween(1.6, k => { P.L = lerp(.1, 1.2, ease(k)); P.rope.scale.y = P.L; placePinata(); });
  P.L = 1.2; P.alive = true; FX.text('A new piñata!', P.x, P.hy + .6, P.z, 'small', 1.4);
}
function updatePinata(dt) {
  const P = PINATA; P.t += dt;
  // a pendulum: a spring that pulls it back under the post
  P.vx += (-P.dx * 9 - P.vx * .9) * dt; P.vz += (-P.dz * 9 - P.vz * .9) * dt; P.dx += P.vx * dt; P.dz += P.vz * dt;
  const d = Math.hypot(P.dx, P.dz); if (d > 1) { P.dx /= d; P.dz /= d; }
  P.spin = (P.spin || 0) * Math.exp(-1.2 * dt); placePinata(); const dd = Math.hypot(P.dx, P.dz); P.by = P.hy - Math.sqrt(Math.max(.01, P.L * P.L - dd * dd * P.L * P.L));
  P.bx = P.x + P.dx * P.L; P.bz = P.z + P.dz * P.L;
  P.body.position.set(P.bx, P.by, P.bz); P.body.rotation.y += P.spin * dt + dt * .3; P.body.rotation.z = Math.sin(P.t * 1.3) * .08 + P.dx * .5; P.body.rotation.x = -P.dz * .5;
  // the rope from the arm down to the piñata
  const dx = P.bx - P.x, dy = P.by + .36 - (P.hy + .06), dz = P.bz - P.z, len = Math.hypot(dx, dy, dz); if (P.alive) { P.rope.scale.y = len; P.rope.quaternion.setFromUnitVectors(new THREE.Vector3(0, -1, 0), new THREE.Vector3(dx / len, dy / len, dz / len)); }
  P.shadow.visible = P.alive; P.shadow.position.set(P.bx, .016, P.bz);
}

// ================= the log tunnel =================
TOYS.goLog = function (c) {
  const fromLeft = chance(.5), off = .95, s = fromLeft ? -1 : 1, sx = LOG.x + RIGHT.x * off * s, sz = LOG.z + RIGHT.z * off * s;
  LOG.busy = c; c.through = true;
  c.goTo(sx, sz, async c2 => {
    c2.through = false; if (LOG.busy !== c2) return; c2.busy = true; c2.set('wait'); c2.face = -s; c2.say(pick(['Tunnel!', 'Zoom zoom!', 'Through the log!']));
    const ex = LOG.x - RIGHT.x * off * s, ez = LOG.z - RIGHT.z * off * s, stuck = chance(.3);
    await tween(.45, k => { c2.x = lerp(sx, LOG.x - RIGHT.x * s * .1, k); c2.z = lerp(sz, LOG.z - RIGHT.z * s * .1, k); c2.y = Math.abs(Math.sin(k * 9)) * .06; c2.root.visible = k < .55; });
    c2.root.visible = false; c2.shadow.visible = false;
    if (stuck) { // stuck in the middle: the log wiggles until someone taps it, or it pops out by itself
      LOG.stuck = c2; FX.text(pick(['Stuck!', 'Mmmph!', 'Help!']), LOG.x, 1.6, LOG.z, 'say big', 1.4); HOOK.ui && HOOK.ui.hint('log');
      const t0 = CLOCK.t; while (LOG.stuck && CLOCK.t - t0 < 7) { if (Math.random() < .05) FX.text(pick(['mmph', 'Help!', '...stuck', pick(c2.word)]), LOG.x + rnd(-.3, .3), 1.4, LOG.z, 'small', .8); await wait(.05); }
      const tapped = !LOG.stuck; LOG.stuck = null; LOG.m.scale.set(1, 1, 1);
      c2.root.visible = true; c2.x = ex; c2.z = ez; c2.busy = false; LOG.busy = null; c2.launch(-RIGHT.x * s * 4.5, 6, -RIGHT.z * s * 4.5, -s * 10);
      FX.text('POP!', ex, 1.2, ez, 'bonk big', 1); AU.play('kds_suck', .3, 1.6, 0, .2, 6.5, .5); FX.dust(ex, ez, 8); c2.say(tapped ? pick(['Thank you!', 'Free!']) : pick(['I\'m free!', 'Phew!']), 'say', 1.2);
      HOOK.ui && HOOK.ui.done('log'); return;
    }
    await wait(.35); FX.p({ x: LOG.x, y: .9, z: LOG.z, vy: .6, shape: 7, color: '#ffffff', size: .4, life: .5, a: .5, grow: 1 });
    await tween(.4, k => { c2.x = lerp(LOG.x - RIGHT.x * s * .1, ex, k); c2.z = lerp(LOG.z - RIGHT.z * s * .1, ez, k); c2.root.visible = k > .4; });
    c2.root.visible = true; c2.busy = false; LOG.busy = null; c2.squash(-4); c2.set('idle', rnd(.5, 1.5)); if (chance(.5)) c2.say(pick(['Again!', 'Ta-da!', pick(c2.word)]));
  }, 1.4);
  setTimeout(() => { if (LOG.busy === c && c.mode !== 'wait') LOG.busy = null; }, 9000);
};
TOYS.logTap = function () { if (!LOG.stuck) return false; LOG.stuck = null; AU.play('pro_sfx_glow_tap', .6, 1.3); return true; };
function updateLog(dt) { if (LOG.stuck) { const k = Math.sin(CLOCK.t * 30) * .04; LOG.m.scale.set(1 + k, 1 - k, 1); } }

// ================= sneezes and BOO =================
TOYS.sneeze = async function (c) {
  c.set('wait'); c.busy = true; c.say('ah...', 'say', .7); c.squash(-1.5); await wait(.6);
  c.say('AAAH...', 'say', .7); c.squash(-3); c.lean = -.22 * c.face; await wait(.65);
  if (c.mode !== 'wait') { c.busy = false; return; }
  c.busy = false; c.lean = 0; const f = c.face, fx = c.x + RIGHT.x * f * .5, fz = c.z + RIGHT.z * f * .5;
  FX.text('ACHOO!', fx, c.y + c.size + .2, fz, 'bonk big', 1); FX.smoke(fx, c.y + c.size * .5, fz, 6, '#f2ecf6'); AU.play('kds_whoosh_hit', .25, 1.4, 0, .2, 0, .4);
  c.launch(-RIGHT.x * f * 3.2, 4, -RIGHT.z * f * 3.2, -f * 9);
  for (const o of CR.list) { if (o === c || !free(o)) continue; const dx = o.x - c.x, dz = o.z - c.z; if (Math.hypot(dx, dz) < 1.8 && (dx * RIGHT.x + dz * RIGHT.z) * f > 0) { o.launch(RIGHT.x * f * 2.5, 3.5, RIGHT.z * f * 2.5, f * 6); setTimeout(() => o.say(pick(['Ew!', 'Bless you!', 'Gross!'])), 500); } }
};
TOYS.boo = function (c) {
  const o = pick(CR.list.filter(o => o !== c && free(o) && Math.hypot(o.x - c.x, o.z - c.z) < 8)); if (!o) return HOOK.ctx.do_wander(c);
  o.set('wait'); o.busy = true; o.waitFor = c; const behind = -o.face, x = o.x + RIGHT.x * behind * (o.r + c.r + .2), z = o.z + RIGHT.z * behind * (o.r + c.r + .2);
  const rel = setTimeout(() => { if (o.mode === 'wait' && o.booBy === c) { o.busy = false; o.booBy = null; o.set('idle', .5); } }, 9000); o.booBy = c;
  c.sneak = 1; if (chance(.5)) c.say('shhh...', 'small', 1);
  c.goTo(x, z, async c2 => {
    c2.sneak = 0; clearTimeout(rel); if (o.booBy !== c2 || o.mode !== 'wait') { o.booBy = null; return; } o.booBy = null; o.waitFor = null;
    c2.face = -behind; c2.set('wait'); c2.busy = true; await wait(.4);
    const reverse = chance(.22), [s, t] = reverse ? [o, c2] : [c2, o];
    if (reverse) { o.face = behind; await wait(.25); }
    FX.text('BOO!', s.x, s.y + s.size + .3, s.z, 'bonk big', 1); s.squash(-6); AU.play('kds_whoosh_hit', .35, 1.2); buzz(15);
    c2.busy = false; o.busy = false;
    t.launch(rnd(-.5, .5), 10.5, rnd(-.5, .5), rnd(-1, 1) * 16); setTimeout(() => FX.text('!!!', t.x, t.y + t.size + .4, t.z, 'say big', .8), 60);
    s.set('giggle', 2.6); if (reverse) setTimeout(() => o.say(pick(['Got you back!', 'Hehe!'])), 700); else setTimeout(() => c2.say(pick(['Hehehe!', 'Got you!'])), 700);
  }, .6);
};

// ================= the conga line =================
const CONGA = { L: null };
function startConga(leader) {
  const L = CONGA.L = { m: [], trail: [], t: 0, wp: null, last: null };
  const add = c => { if (L.m.length >= 11 || c.conga) return; c.conga = L; c.set('conga'); c.balloon = 0; L.m.push(c); };
  add(leader); for (const c of CR.list) if (c.mode === 'dance' && c !== leader) add(c);
  for (let i = 0; i < 30; i++) L.trail.push({ x: leader.x, z: leader.z }); L.last = { x: leader.x, z: leader.z };
  FX.text('CONGA!', leader.x, leader.y + leader.size + .5, leader.z, 'hype', 1.3); leader.say('Conga line!', 'say big', 1.4); AU.clap(4);
  HOOK.ui && HOOK.ui.done('conga');
}
export function endConga(pose = true) {
  const L = CONGA.L; if (!L) return; CONGA.L = null;
  for (const c of L.m) { c.conga = null; if (c.mode === 'conga') { c.set('idle', rnd(.5, 1.5)); if (pose) { c.squash(-5); c.hearts(1); } } }
  if (pose && L.m[0]) L.m[0].say('HEY!', 'say big');
}
function leaveConga(c) { const L = c.conga; if (!L) return; c.conga = null; L.m = L.m.filter(o => o !== c); if (L.m.length < 2) endConga(false); }
Critter.prototype.m_conga = function (dt) {
  const L = this.conga; if (!L) { this.set('idle', .3); return; }
  const i = L.m.indexOf(this), beat = W.t * 112 / 60;
  if (i === 0) { // the leader picks a path around the pen
    if (!L.wp || Math.hypot(L.wp.x - this.x, L.wp.z - this.z) < .3) { for (let k = 0; k < 25; k++) { const [x, z] = freeSpot(5, (x, z) => Math.hypot(x - this.x, z - this.z) > 3 && Math.hypot(x - this.x, z - this.z) < 7); let ok = true; for (let s = 1; s < 10; s++) if (blocked(lerp(this.x, x, s / 10), lerp(this.z, z, s / 10), .2)) { ok = false; break; } if (ok) { L.wp = { x, z }; break; } } if (!L.wp) L.wp = { x: 9.6, z: 9.6 }; }
    const dx = L.wp.x - this.x, dz = L.wp.z - this.z, d = Math.hypot(dx, dz) || 1, st = Math.min(d, 1.35 * dt); this.x += dx / d * st; this.z += dz / d * st; if (Math.abs(dx - dz) > .05) this.face = dx - dz > 0 ? 1 : -1;
    if (Math.hypot(this.x - L.last.x, this.z - L.last.z) > .08) { L.trail.push({ x: this.x, z: this.z }); L.last = { x: this.x, z: this.z }; if (L.trail.length > 400) L.trail.shift(); }
    L.t += dt; if (L.t > 24) return endConga(true);
    // passers-by join the end of the line
    if (L.m.length < 11 && Math.random() < dt * 2) for (const o of CR.list) if (free(o) && Math.hypot(o.x - this.x, o.z - this.z) < 1.8 && chance(.5)) { o.conga = L; o.set('conga'); L.m.push(o); o.say(pick(['Me too!', 'Wait for me!', 'Conga!'])); break; }
    if (Math.floor(beat / 4) !== L.bar) { L.bar = Math.floor(beat / 4); if (chance(.35)) this.say(pick(['Conga!', 'Da da da da...', 'HEY!', pick(this.word)])); }
  } else { // the others follow the leader's path, a step behind each other
    const k = Math.max(0, L.trail.length - 1 - i * 9), p = L.trail[k];
    const dx = p.x - this.x, dz = p.z - this.z; this.x = damp(this.x, p.x, 7, dt); this.z = damp(this.z, p.z, 7, dt); if (Math.abs(dx - dz) > .03) this.face = dx - dz > 0 ? 1 : -1;
  }
  // everyone hops on the beat and kicks out on the fourth
  const ph = beat % 1; this.y = groundAt(this.x, this.z)[0] + Math.abs(Math.sin(beat * Math.PI)) * .14; const kick = Math.floor(beat) % 4 === 3;
  this.lean = kick ? -this.face * .35 * Math.sin(ph * Math.PI) : Math.sin(beat * Math.PI) * .08; if (Math.floor(beat) !== this.lb) { this.lb = Math.floor(beat); this.squash(1.8); }
};

// ================= every frame =================
export function updateToys(dt) {
  updateSeesaw(dt); updatePinata(dt); updateLog(dt);
  if (!CONGA.L && HOOK.ring.idle() && CR.list.filter(c => c.mode === 'dance').length >= 3 && Math.random() < dt * .1) { const ds = CR.list.filter(c => c.mode === 'dance'); startConga(pick(ds)); }
  // a sneaking critter tiptoes: lower, leaning forward
  for (const c of CR.list) if (c.sneak && c.mode === 'walk') { c.y *= .3; c.lean = c.face * .25; }
}
// let go of every toy (a match needs this critter)
TOYS.release = function (c) { c.unstack(); if (c.conga) leaveConga(c); const S = SEESAW; if (S.seat[0] === c) S.seat[0] = null; if (S.seat[1] === c) S.seat[1] = null; if (LOG.busy === c && c.root.visible) LOG.busy = null; c.sneak = 0; };
TOYS.holds = c => LOG.busy === c;
TOYS.leaveConga = leaveConga; TOYS.endConga = endConga; TOYS.seesaw = () => SEESAW;
// tap the log while a critter is stuck in it
export function logHit(sx, sy, toScreen, ppm) { if (!LOG.stuck) return false; const [x, y] = toScreen(LOG.x, .5, LOG.z); return Math.hypot(sx - x, sy - y) < Math.max(40, ppm * .9); }
