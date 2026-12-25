// What the critters decide to do, and what happens when they hit things: bonks, strikes, splashes,
// the magic wall, the cannon, the ball, little scuffles in a cloud of dust.
import * as THREE from 'three';
import { E, VIEW, RIGHT, toScreen } from './engine.js';
import { TX } from './tex.js';
import { FX } from './fx.js';
import { AU, buzz } from './audio.js';
import { CR, IDS } from './critters.js';
import { W, groundAt, blocked, freeSpot, RING, POND, TRAMP, CANNON, DISCO, BEDS, STOOLS, PEN, EDGE, LO, PEDESTAL, tex } from './world.js';
import { clamp, lerp, damp, rnd, pick, chance, TAU, CLOCK, wait } from './util.js';
import { S } from './state.js';

export const HOOK = { ring: null, food: null, ui: null, toys: null }; // filled in by main.js (avoids import loops)
const G = 22;
const free = c => !c.busy && (c.mode === 'idle' || c.mode === 'walk') && c.root.visible && !c.carry && !c.on;
const near = (c, x, z) => Math.hypot(c.x - x, c.z - z);
const count = m => CR.list.filter(c => c.mode === m || c.plan === m).length;

export const CTX = {
  decide(c) {
    if (c.after) { const f = c.after; c.after = null; f(); return; }
    c.plan = null; c.through = false;
    if (c.carry) { this.do_tower(c); return; }
    if (HOOK.ring && HOOK.ring.wantsCrowd() && !c.busy) { HOOK.ring.joinCrowd(c); return; }
    const T = HOOK.toys;
    const opts = [['wander', 4], ['ball', BALL.rest ? 1.1 : .4], ['tramp', count('bounce') < 2 ? .9 : 0], ['pond', c.d.swim ? 1.4 : .2], ['disco', count('dance') < 6 ? 1.3 : 0],
      ['bed', .5], ['stool', .35], ['boop', .9], ['scuffle', .28], ['strut', S.champ === c.id ? 1.6 : 0], ['cannon', !CANNON.load && !CANNON.claim ? .18 : 0], ['ring', HOOK.ring && HOOK.ring.idle() ? .15 : 0],
      ['seesaw', T && T.seesawFree() ? .7 : 0], ['pinata', T && T.pinataUp() ? .45 : 0], ['log', T && T.logFree() ? .4 : 0], ['sneeze', .13], ['boo', .24]];
    let tot = 0; for (const o of opts) tot += o[1]; let r = rnd(tot), what = 'wander'; for (const [k, w] of opts) { if ((r -= w) <= 0) { what = k; break; } }
    c.plan = what; this['do_' + what](c);
  },
  do_wander(c) { const [x, z] = freeSpot(20, (x, z) => near(c, x, z) < 6); c.goTo(x, z); },
  do_ball(c) { c.goTo(BALL.x + rnd(-.3, .3), BALL.z + rnd(-.3, .3), c2 => kickBall(c2), 1.3); },
  do_tramp(c) { const a = rnd(TAU); c.through = false; c.goTo(TRAMP.x + Math.cos(a) * (TRAMP.r + .45), TRAMP.z + Math.sin(a) * (TRAMP.r + .45), c2 => { c2.launch((TRAMP.x - c2.x) * 1.6, 7, (TRAMP.z - c2.z) * 1.6, 0); c2.onLandTramp = 1; }); },
  do_pond(c) { const a = rnd(TAU), x = POND.x + Math.cos(a) * (POND.r + .5), z = POND.z + Math.sin(a) * (POND.r + .5); if (blocked(x, z, 0) && !(x > 0 && z > 0 && x < PEN && z < PEN)) return this.do_wander(c);
    c.goTo(x, z, c2 => { if (c2.d.swim) { c2.launch((POND.x - c2.x) * 1.2, 6, (POND.z - c2.z) * 1.2, 0); } else { c2.face = (POND.x - c2.x) - (POND.z - c2.z) > 0 ? 1 : -1; c2.say(pick(['Too cold!', 'Brrr...', 'No thank you.'])); c2.set('idle', 2); } }); },
  do_disco(c) { const x = DISCO.x + rnd(-1.2, 1.2), z = DISCO.z + rnd(-1.2, 1.2); c.goTo(x, z, c2 => { c2.set('dance', rnd(6, 12)); if (chance(.4)) c2.say(pick(['Dance!', '♪', pick(c2.word)])); }); },
  do_bed(c) { const b = pick(BEDS); if (CR.list.some(o => o !== c && o.mode === 'sleep' && near(o, b.x, b.z) < .5)) return this.do_wander(c);
    c.goTo(b.x + .12, b.z + .12, c2 => { c2.x = b.x + .15; c2.z = b.z + .15; c2.y = .18; c2.set('sleep', rnd(7, 14)); }); },
  do_stool(c) { const s = pick(STOOLS); if (CR.list.some(o => o !== c && o.mode === 'sit' && near(o, s.x, s.z) < .5)) return this.do_wander(c);
    c.goTo(s.x + .5, s.z + .5, c2 => { c2.launch((s.x + .08 - c2.x) * 2, 7.2, (s.z + .08 - c2.z) * 2, 0); c2.toStool = s; }); },
  do_boop(c) { const o = pick(CR.list.filter(o => o !== c && free(o) && near(o, c.x, c.z) < 7)); if (!o) return this.do_wander(c);
    o.set('wait', 4); o.busy = true; const dx = c.x - o.x, dz = c.z - o.z, d = Math.hypot(dx, dz) || 1;
    c.goTo(o.x + dx / d * (o.r + c.r + .1), o.z + dz / d * (o.r + c.r + .1), c2 => { o.busy = false; o.face = c2.x - o.x - (c2.z - o.z) > 0 ? 1 : -1; c2.face = -o.face; c2.squash(-3); o.squash(-3); FX.hearts((c2.x + o.x) / 2, Math.max(c2.size, o.size) * .9, (c2.z + o.z) / 2, 2); c2.say(); setTimeout(() => o.say(), 500); o.set('idle', 1.5); c2.set('idle', 1.5); }); },
  do_scuffle(c) { const o = pick(CR.list.filter(o => o !== c && free(o) && near(o, c.x, c.z) < 6)); if (!o) return this.do_wander(c); scuffle(c, o); },
  do_strut(c) { const [x, z] = freeSpot(); c.goTo(x, z, c2 => { c2.say(pick(['Champion!', 'Who wants the belt?', 'Undefeated!']), 'say big'); FX.flare(c2.x, c2.y + c2.size * .5, c2.z, 2.6, '#ffd34a', .7, .7); c2.squash(-4); }); },
  do_cannon(c) { CANNON.claim = c; c.goTo(CANNON.x - .9, CANNON.z - .4, c2 => { CANNON.claim = null; if (CANNON.load) return c2.set('idle', 1); c2.say(pick(['Fire me!', 'My turn!', 'Daredevil time!'])); c2.launch((CANNON.x - c2.x) * 1.7, 7, (CANNON.z - c2.z) * 1.7, 0); }); },
  do_ring(c) { const s = pick([0, 1, 2, 3]), a = [[-1, -1], [1, -1], [1, 1], [-1, 1]][s]; const x = RING.x + a[0] * (RING.h + .8), z = RING.z + a[1] * (RING.h + .8); if (blocked(x, z, 0) && (x < .4 || z < .4)) return this.do_wander(c);
    c.through = true; c.goTo(x, z, c2 => { c2.through = false; c2.launch((RING.x - c2.x) * .9, 8.5, (RING.z - c2.z) * .9, 0); c2.say(pick(['Who wants to fight?', 'Come at me!', 'Ring time!']), 'say big'); }); },

  do_tower(c) { const [x, z] = freeSpot(20, (x, z) => near(c, x, z) < 3.5); c.goTo(x, z, null, .55); if (chance(.4)) c.say(pick(['Heavy...!', 'Look at us!', 'Don\'t wiggle!', 'Whoa whoa whoa'])); },
  do_seesaw(c) { HOOK.toys.goSeesaw(c); }, do_pinata(c) { HOOK.toys.goPinata(c); }, do_log(c) { HOOK.toys.goLog(c); }, do_sneeze(c) { HOOK.toys.sneeze(c); }, do_boo(c) { HOOK.toys.boo(c); },
  // towers
  headBelow(c) {
    if (!c.thrown || Math.hypot(c.vx, c.vz) > 8 || c.busy) return null; // only critters you throw (or fire) build towers
    for (const o of CR.list) {
      if (o === c || o.carry || !o.root.visible || o.busy || !(o.mode === 'idle' || o.mode === 'walk' || o.mode === 'ride' || o.mode === 'dizzy')) continue;
      if (o.base() === c) continue; const top = o.y + o.size * .9;
      if (c.y <= top + .12 && c.y > top - .55 && Math.hypot(c.x - o.x, c.z - o.z) < Math.max(.38, Math.min(o.r, c.r) * 1.3)) return o;
    }
    return null;
  },
  stacked(c, base, n) {
    AU.thud(.35); FX.dust(c.x, c.z, 4, c.y, .5); if (base.mode === 'dizzy') { base.orbOn(false); base.set('idle', 1); }
    if (n === 2) { FX.text('TOWER!', c.x, c.y + c.size + .3, c.z, 'boing', 1); c.say(pick(['Hello down there!', 'Comfy!', pick(c.word)])); }
    else { FX.text(n >= 5 ? 'MEGA TOWER!' : 'TOWER x' + n + '!', c.x, c.y + c.size + .3, c.z, 'hype', 1.2); AU.play('pro_sfx_glow_tap', .6, 1 + n * .08); }
    if (n === 3) { FX.banner('<b>TOWER x3!</b>', 'strike', 1.2); AU.play('sfx_wake', .5); }
    if (n >= 5) { FX.banner('<small>WOW</small><b>MEGA TOWER!</b>', 'champ', 1.6); FX.confetti(c.x, c.y + 1, c.z, 60); AU.play('sfx_wake', .7); AU.clap(8); }
    base.say(pick(['Oof!', 'Hey!', 'Heavy!', 'Who\'s up there?']));
    HOOK.ui && HOOK.ui.done('tower');
  },
  towerFell(base, n) { FX.text(n >= 3 ? 'TIMBER!' : 'Whoops!', base.x, base.y + base.size + n * .7, base.z, 'bonk big', 1); AU.play('kds_whoosh_hit', .25, 1.2); base.squash(-4); if (chance(.6)) setTimeout(() => base.say(pick(['Phew!', 'Never again.', 'Again!'])), 900); },
  pinataHit(c) { if (HOOK.toys) HOOK.toys.pinataHit(c); },
  seesaw(c, iv) { HOOK.toys.seesawLand(c, iv); },
  landed(c, kind, big) {
    if (c.trail) c.trail = 0; c.thrown = 0;
    if (HOOK.ring && HOOK.ring.onLand(c, kind, big)) return;
    if (c.onLandTramp) { c.onLandTramp = 0; }
    if (c.toStool) { const s = c.toStool; c.toStool = null; if (near(c, s.x, s.z) < .7) { c.x = s.x + .08; c.z = s.z + .08; c.y = .92; c.set('sit', rnd(5, 10)); return; } }
    const out = c.x < 0 || c.z < 0 || c.x > PEN || c.z > PEN;
    if (big) { c.set('dizzy', rnd(1.2, 1.9)); if (chance(.5)) c.say(pick(['Whoa!', 'Ow ow ow', 'Again!', '@_@', pick(c.word)])); }
    else c.set('idle', rnd(.3, 1));
    if (out) { // hop back over the fence
      c.after = () => { const tx = clamp(c.x, 1.4, PEN - 1.4), tz = clamp(c.z, 1.4, PEN - 1.4); const tt = .75; c.launch((tx - c.x) / tt, (1.8 + .5 * G * tt * tt) / tt, (tz - c.z) / tt, 0); c.say(pick(['Hup!', 'Coming back!', 'Hop!'])); };
      if (!big) c.mt = .5;
    }
    if (kind === 'ring' && !big) c.mt = Math.min(c.mt, .6);
  },
  hitOthers(c) {
    const sp = Math.hypot(c.vx, c.vy, c.vz); if (sp < 4) return; const cy = c.cy();
    for (const o of CR.list) {
      if (o === c || o.mode === 'held' || !o.root.visible || o.busy || o.mode === 'fly' || o.mode === 'scuffle') continue;
      const d = Math.hypot(o.x - c.x, o.cy() - cy, o.z - c.z); if (d > o.r + c.r + .15) continue;
      const k = c.mass / (c.mass + o.mass), dx = (o.x - c.x) / (d || 1), dz = (o.z - c.z) / (d || 1);
      o.launch(c.vx * k * 1.25 + dx * 2.5, 4.5 + sp * .22, c.vz * k * 1.25 + dz * 2.5, rnd(-1, 1) * 12);
      c.vx *= .45; c.vz *= .45; c.vy = Math.max(c.vy, 2.5); c.squash(4); o.squash(5); o.flash = .08;
      FX.text(pick(['BONK!', 'BOINK!', 'BONK!', 'POW!']), (o.x + c.x) / 2, cy + .4, (o.z + c.z) / 2, 'bonk', .8);
      FX.burst((o.x + c.x) / 2, cy, (o.z + c.z) / 2, 10, { add: 1, color: ['#ffe27a', '#ffffff'], size: [.12, .22], speed: [2, 4], up: [0, 2], drag: 3, life: [.25, .45] });
      AU.hit(clamp(sp / 18)); buzz(12);
      // a strike: one throw knocks three or more
      const root = c.strikeRoot || c; o.strikeRoot = root; root.chain = (root.chain || 0) + 1; root.chainT = CLOCK.t;
      if (root.chain === 3) { FX.banner('STRIKE!', 'strike', 1.3); AU.play('sfx_wake', .6); FX.confetti(o.x, o.y + 1, o.z, 50); }
      if (o.mode === 'sleep') o.say('!?', 'say big');
      if (chance(.18) && !c.strikeRoot) o.grudge = c; // it will want a word with the thrower later
    }
  },
  ropes(c, ox, oz) { if (HOOK.ring) HOOK.ring.ropes(c, ox, oz); },
  wallHit(c) { if (c.wallT > CLOCK.t - .3) return; c.wallT = CLOCK.t; FX.flare(c.x, c.y + .5, c.z, 2.2, '#5ef2b0', .5, .8); FX.burst(c.x, c.y + .5, c.z, 14, { add: 1, color: ['#5ef2b0', '#bfffe6'], size: [.1, .2], speed: [1, 3], up: [0, 2], drag: 2, life: [.4, .7] }); AU.play('kds_shield_cast', .3, 1.2, 0, .3, 0, .9); FX.text('The magic wall!', c.x, c.y + 1.5, c.z, 'small', 1); },
  splash(c, iv) {
    FX.splash(c.x, .05, c.z, Math.min(40, 14 + iv * 2)); AU.play('kds_ice', .25, 1.4, 0, .15, 0, .6); AU.play('kds_blow', .2, 1.6); W.mats.water.uniforms.rip.value.set(c.x - POND.x, -(c.z - POND.z), W.t, 0);
    c.vx = c.vy = c.vz = 0; c.spinA = 0; c.restA = 0; c.thrown = 0;
    if (c.d.swim) { c.set('swim', rnd(6, 12)); c.sdir = chance(.5) ? 1 : -1; c.sa = Math.atan2(c.z - POND.z, c.x - POND.x); c.say(pick(['Splish!', 'Ahh, nice.', pick(c.word)])); }
    else { c.y = -.3; c.say(pick(['COLD COLD COLD', 'BRRRR!', 'Get me out!']), 'say big'); const dx = c.x - POND.x, dz = c.z - POND.z, d = Math.hypot(dx, dz) || 1;
      setTimeout(() => { c.launch(dx / d * 3.2, 8, dz / d * 3.2, 0); c.shiver = 2.2; for (let i = 0; i < 3; i++) setTimeout(() => FX.burst(c.x, c.y + c.size * .5, c.z, 8, { shape: 6, color: '#bff0ff', size: [.08, .16], speed: [1, 2.5], up: [1, 3], grav: 14, life: [.4, .7] }), 300 + i * 220); }, 450); }
  },
  cannonLoad(c) {
    if (c.busy) return false; CANNON.load = c; c.root.visible = false; c.shadow.visible = false; c.set('wait'); c.busy = true; c.vx = c.vy = c.vz = 0;
    AU.play('kds_suck', .35, 1.2, 0, .2, 1.2, 1); FX.smoke(CANNON.x, 1, CANNON.z, 4); FX.text('Loaded!', CANNON.x, 2, CANNON.z, 'boing', 1.1); CANNON.recoil = .4;
    HOOK.ui && HOOK.ui.hint('cannon'); return true;
  },
  ate(c, f) { HOOK.food && HOOK.food.effect(c, f); },
};

// ---------------- the cannon ----------------
export function cannonDir() { const y = CANNON.yaw; return [-Math.sin(y), -Math.cos(y)]; }
export function cannonLanding() { // where a critter fired now would land
  const [dx, dz] = cannonDir(), v = 13.5, vy = 11, x0 = CANNON.x + dx * 1.2, z0 = CANNON.z + dz * 1.2, y0 = 1.3; const t = (vy + Math.sqrt(vy * vy + 2 * G * y0)) / G;
  return [x0 + dx * v * t, z0 + dz * v * t];
}
export async function fireCannon() {
  const c = CANNON.load; if (!c || CANNON.lit) return; CANNON.lit = 1; AU.play('pro_sfx_hiss', .45, 1.8, 0, .2, 0, .8);
  for (let i = 0; i < 8; i++) setTimeout(() => FX.p({ x: CANNON.x + rnd(-.1, .1), y: 1.1, z: CANNON.z + .2, vy: 1.5, vx: rnd(-.5, .5), vz: rnd(-.5, .5), add: 1, color: '#ffb04a', size: .12, life: .3 }), i * 90);
  await wait(.8); CANNON.lit = 0; CANNON.load = null;
  const [dx, dz] = cannonDir(), mx = CANNON.x + dx * 1.2, mz = CANNON.z + dz * 1.2;
  c.root.visible = true; c.busy = false; c.x = mx; c.z = mz; c.y = 1.3; c.launch(dx * 13.5, 11, dz * 13.5, rnd(-1, 1) * 16); c.trail = 1; c.thrown = 1; c.strikeRoot = null; c.chain = 0;
  AU.play('kds_blow', 1, .8); AU.play('kds_whoosh_hit', .6, .9); AU.play('kds_roof_collapse', .35, 1.3, 0, .3, 0, .9); CANNON.recoil = 1; FX.shake(.55); buzz(40);
  FX.flare(mx, 1.4, mz, 3.5, '#ffd08a', .35, 1); FX.smoke(mx, 1.2, mz, 14, '#c8c0d0'); FX.burst(mx, 1.3, mz, 24, { add: 1, color: ['#ffb04a', '#ffe27a'], size: [.12, .26], speed: [2, 6], up: [0, 3], drag: 2.5, life: [.3, .6] });
  c.say(pick(['WHEEEEE!', 'AAAAAH!', 'YIPPEEE!', pick(c.word) + '!!!']), 'say big', 1.6);
}

// ---------------- the ball ----------------
export const BALL = { x: 9.5, y: .3, z: 9.2, vx: 0, vy: 0, vz: 0, r: .3, rot: 0, rest: true };
export function buildBall() {
  const g = new THREE.PlaneGeometry(.64, .64); const m = new THREE.Mesh(g, new THREE.MeshBasicMaterial({ map: tex('img/pen/ball.webp'), transparent: true, alphaTest: .4, toneMapped: false, color: '#d8daf0' }));
  m.quaternion.copy(E.cam.quaternion); E.scene.add(m); BALL.m = m;
  BALL.sh = new THREE.Mesh(new THREE.PlaneGeometry(.6, .34), new THREE.MeshBasicMaterial({ map: TX.blob, transparent: true, depthWrite: false })); BALL.sh.rotation.x = -Math.PI / 2; BALL.sh.renderOrder = 1; E.scene.add(BALL.sh);
}
export function kickBall(c, power = 1) {
  if (Math.hypot(BALL.x - c.x, BALL.z - c.z) > 1.4) { c.set('idle', .5); return; }
  const a = Math.atan2(BALL.z - c.z, BALL.x - c.x) + rnd(-.5, .5), sp = rnd(4, 7) * power; BALL.vx = Math.cos(a) * sp; BALL.vz = Math.sin(a) * sp; BALL.vy = rnd(3, 6); BALL.rest = false;
  c.squash(-4); c.face = Math.cos(a) * RIGHT.x + Math.sin(a) * RIGHT.z > 0 ? 1 : -1; AU.thud(.4); FX.dust(BALL.x, BALL.z, 4);
  if (chance(.3)) c.say(pick(['Goal!', 'Kick!', pick(c.word)])); c.set('idle', .4);
  // others may chase it
  for (const o of CR.list) if (o !== c && free(o) && chance(.25) && Math.hypot(o.x - BALL.x, o.z - BALL.z) < 5) setTimeout(() => { if (free(o)) CTX.do_ball(o); }, rnd(300, 900));
}
export function updateBall(dt) {
  const B = BALL; if (B.held) { B.x = damp(B.x, B.hold.x, 20, dt); B.z = damp(B.z, B.hold.z, 20, dt); B.y = damp(B.y, B.hold.y, 20, dt); B.vx = B.vz = B.vy = 0; }
  else {
    B.vy -= G * dt; const ox = B.x, oz = B.z; B.x += B.vx * dt; B.y += B.vy * dt; B.z += B.vz * dt;
    for (const ax of ['x', 'z']) { if (B[ax] < LO) { B[ax] = LO; B['v' + ax] *= -.7; } if (B[ax] > EDGE) { B[ax] = EDGE; B['v' + ax] *= -.7; } }
    // fence: bounce off when low (the gate stays open)
    const inside = (x, z) => x > 0 && z > 0 && x < PEN && z < PEN;
    if (B.y < .75 && inside(ox, oz) !== inside(B.x, B.z) && !(B.z > PEN - .5 && B.x > 7 && B.x < 9)) { if ((ox > 0) !== (B.x > 0) || (ox < PEN) !== (B.x < PEN)) B.vx *= -.6; else B.vz *= -.6; B.x = ox; B.z = oz; AU.thud(.15); }
    if (HOOK.ring) HOOK.ring.ropes(B, ox, oz); if (HOOK.toys) HOOK.toys.pinataHit(B);
    const [gy, kind] = groundAt(B.x, B.z);
    if (kind === 'water' && B.y < .1) { if (B.vy < -2) FX.splash(B.x, .05, B.z, 10); B.y = .05; B.vy = 0; B.vx *= .96; B.vz *= .96; }
    else if (B.y - B.r < gy) { B.y = gy + B.r; if (B.vy < -1.5) { B.vy = -B.vy * (kind === 'tramp' ? 1.0 : .55); if (kind === 'tramp') { B.vy = Math.max(B.vy, 8); TRAMP.sv -= 3; } if (Math.abs(B.vy) > 2.5) AU.thud(.12); } else B.vy = 0; const f = Math.exp(-1.6 * dt); B.vx *= f; B.vz *= f; }
    const sp = Math.hypot(B.vx, B.vz); B.rest = sp < .2 && Math.abs(B.vy) < .1; B.rot -= (B.vx * RIGHT.x + B.vz * RIGHT.z) / B.r * dt;
    // a fast ball bonks critters
    if (sp > 4 || Math.abs(B.vy) > 4) for (const o of CR.list) { if (o.busy || !o.root.visible || o.mode === 'fly' || o.mode === 'held') continue; if (Math.hypot(o.x - B.x, o.cy() - B.y, o.z - B.z) < o.r + B.r) { o.launch(B.vx * .5, 4, B.vz * .5); B.vx *= -.4; B.vz *= -.4; FX.text('bonk', o.x, o.y + o.size + .2, o.z, 'bonk', .7); AU.hit(.2); } }
  }
  B.m.position.set(B.x, B.y - B.r, B.z); B.m.rotation.z = 0; B.m.quaternion.copy(E.cam.quaternion); B.m.rotateZ(B.rot); B.m.position.y = B.y;
  B.m.geometry.boundingSphere = null; const [gy] = groundAt(B.x, B.z), k = clamp(1 - (B.y - gy) / 5); B.sh.position.set(B.x, Math.max(gy, 0) + .016, B.z); B.sh.scale.setScalar(.5 + .5 * k); B.sh.material.opacity = .7 * k;
}

// ---------------- a scuffle: two critters vanish into a cartoon dust cloud ----------------
export async function scuffle(a, b) {
  for (const c of [a, b]) { c.busy = true; c.plan = 'scuffle'; }
  const mx = (a.x + b.x) / 2, mz = (a.z + b.z) / 2;
  a.say(pick(['Hey!', 'Oi!', 'That was mine!']), 'say big'); await wait(.5);
  b.say(pick(['Fight me!', 'Oh yeah?', pick(b.word) + '!']), 'say big');
  await Promise.all([a, b].map(c => new Promise(r => { c.busy = false; c.goTo(mx + (c === a ? -.2 : .2), mz, () => r(), 2.2); c.busy = true; })));
  for (const c of [a, b]) { c.set('scuffle'); c.root.visible = false; c.shadow.visible = false; }
  AU.play('pro_sfx_flap', .8, 1.6, 0, .3, rnd(0, 5), 2.4); const t0 = CLOCK.t;
  while (CLOCK.t - t0 < 2.4) {
    FX.p({ x: mx + rnd(-.6, .6), y: rnd(.2, 1.2), z: mz + rnd(-.6, .6), vx: rnd(-1, 1), vy: rnd(0, 1), vz: rnd(-1, 1), shape: 7, color: pick(['#f2ecf6', '#d6cde0', '#ffffff']), size: rnd(.6, 1.1), life: rnd(.35, .6), a: .95, grow: .5, drag: 3 });
    if (Math.random() < .12) { FX.text(pick(['POW!', 'BAM!', 'BIFF!', 'BONK!', '!#@?', 'SMACK!']), mx + rnd(-.8, .8), rnd(1, 1.8), mz + rnd(-.8, .8), 'bonk', .6); AU.play('kds_blow', .18, rnd(1.2, 1.6), 0, .08); }
    // a paw or a head pops out of the cloud now and then
    for (const c of [a, b]) { const show = Math.random() < .22; c.root.visible = show; if (show) { c.x = mx + rnd(-.7, .7); c.z = mz + rnd(-.7, .7); c.y = rnd(.1, .7); c.spinA = rnd(-2, 2); c.face = chance(.5) ? 1 : -1; } }
    await wait(.06);
  }
  FX.dust(mx, mz, 16, .2, 1.4); AU.hit(.6);
  const dx = RIGHT.x, dz = RIGHT.z;
  for (const [c, s] of [[a, -1], [b, 1]]) { c.root.visible = true; c.busy = false; c.x = mx; c.z = mz; c.y = .4; c.launch(dx * s * 4.5, 7, dz * s * 4.5, s * 10); c.makeUp = s === 1 ? a : b; }
  await wait(2.6);
  // friends again
  if (a.mode === 'idle' || a.mode === 'dizzy') { a.set('wait', 3); a.busy = true; }
  if (b.mode === 'idle' || b.mode === 'dizzy') { b.orbOn(false); b.goTo(a.x + RIGHT.x * (a.r + b.r), a.z + RIGHT.z * (a.r + b.r), () => { a.busy = false; a.orbOn(false); a.face = 1; b.face = -1; FX.hearts((a.x + b.x) / 2, 1.2, (a.z + b.z) / 2, 4); a.say(pick(['Sorry!', 'Friends?', pick(a.word)])); setTimeout(() => b.say(pick(['Friends!', 'Hehe', pick(b.word)])), 600); a.set('idle', 2); b.set('idle', 2); }); }
  else a.busy = false;
}

export function updatePen(dt) {
  // a trail behind critters fired from the cannon or flung hard
  for (const c of CR.list) {
    if (c.mode === 'fly' && (c.trail || Math.hypot(c.vx, c.vz) > 11)) { if (Math.random() < dt * 40) FX.p({ x: c.x, y: c.cy(), z: c.z, add: 1, color: pick(['#ffe27a', '#ff9ad0', '#9fe8ff']), size: rnd(.15, .3), life: .45, drag: 1 }); }
    if (c.shiver > 0) { c.shiver -= dt; c.lean = Math.sin(c.t * 60) * .06; }
    if (c.chain && CLOCK.t - c.chainT > 2) { c.chain = 0; }
    if (c.strikeRoot && c.mode !== 'fly') c.strikeRoot = null;
    if (c.grudge && c.mode === 'idle' && !c.busy && free(c.grudge) && chance(dt * .5)) { const g = c.grudge; c.grudge = null; scuffle(c, g); }
    // safety net: nobody stands frozen for long (a walk that failed, a partner that never came)
    if (c.busy && (c.mode === 'wait' || c.mode === 'idle')) { c.waitT = (c.waitT || 0) + dt; if (c.waitT > 20 && !(HOOK.ring && HOOK.ring.holds(c)) && CANNON.load !== c && !(HOOK.toys && HOOK.toys.holds(c))) { c.busy = false; c.plan = null; c.root.visible = true; c.set('idle', .5); c.waitT = 0; } } else c.waitT = 0;
  }
  // separation: critters on the ground push each other apart softly
  const L = CR.list;
  for (let i = 0; i < L.length; i++) { const a = L[i]; if (a.mode !== 'idle' && a.mode !== 'walk' && a.mode !== 'cheer') continue;
    for (let j = i + 1; j < L.length; j++) { const b = L[j]; if (b.mode !== 'idle' && b.mode !== 'walk' && b.mode !== 'cheer') continue; const dx = b.x - a.x, dz = b.z - a.z, d = Math.hypot(dx, dz), m = (a.r + b.r) * .85;
      if (d < m && d > .001) { const p = (m - d) * .5 * Math.min(1, dt * 8); a.x -= dx / d * p; a.z -= dz / d * p; b.x += dx / d * p; b.z += dz / d * p; } } }
  // the cannon sways while it waits for a tap
  CANNON.yaw = Math.PI / 4 + Math.sin(CLOCK.t * .55) * .62;
  if (CANNON.mark) { const show = !!CANNON.load; CANNON.mark.visible = show; if (show) { const [x, z] = cannonLanding(); CANNON.mark.position.set(x, groundAt(x, z)[0] + .03, z); CANNON.mark.scale.setScalar(1 + Math.sin(CLOCK.t * 6) * .08); } }
}
export function buildCannonMark() {
  const m = new THREE.Mesh(new THREE.RingGeometry(.45, .6, 32).rotateX(-Math.PI / 2), new THREE.MeshBasicMaterial({ color: '#ff6f6f', transparent: true, opacity: .85, depthWrite: false, toneMapped: false }));
  const dot = new THREE.Mesh(new THREE.CircleGeometry(.14, 16).rotateX(-Math.PI / 2), m.material); m.add(dot); m.renderOrder = 4; E.scene.add(m); CANNON.mark = m; m.visible = false;
}
