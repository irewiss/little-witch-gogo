// Touch first: drag a critter (or the ball) and let go to throw it; tap a critter to pet it and see its card;
// tap the cannon to fire; drag the ground to look around; pinch (or the mouse wheel) to zoom.
import { E, CAM, RIGHT, AWAY, screenToFloor, toScreen, ppm, clampCam } from './engine.js';
import { AU, buzz } from './audio.js';
import { CR } from './critters.js';
import { BALL, fireCannon, HOOK } from './pen.js';
import { CANNON, RING, groundAt } from './world.js';
import { M, pickTap, canStart } from './ring.js';
import { TOYS, logHit } from './toys.js';
import { UI } from './ui.js';
import { WISH } from './wish.js';
import { FX } from './fx.js';
import { clamp, pick, CLOCK, damp } from './util.js';

const P = new Map(); let g = null, pinch = null;
export function pickAt(sx, sy) {
  let best = null, bd = 9; const k = ppm();
  for (const c of CR.list) { if (!c.root.visible) continue; const d = c.screenHit(sx, sy, toScreen, k); if (d !== null) { const score = d - (c.x + c.z + c.y) * .02; if (score < bd) { bd = score; best = c; } } }
  return best;
}
function ballHit(sx, sy) { const [x, y] = toScreen(BALL.x, BALL.y, BALL.z); return Math.hypot(sx - x, sy - y) < Math.max(26, BALL.r * ppm() * 1.4); }
function cannonHit(sx, sy) { const [x, y] = toScreen(CANNON.x, .6, CANNON.z); return Math.hypot(sx - x, sy - y) < Math.max(34, ppm() * .9); }
function ringHit(sx, sy) { const p = screenToFloor(sx, sy, RING.top); return Math.abs(p.x - RING.x) < RING.h && Math.abs(p.z - RING.z) < RING.h; }
const LIFT = 1.5;
function holdPoint(sx, sy, c) {
  const p = screenToFloor(sx, sy, LIFT); let y = Math.max(LIFT - (c ? c.size * .5 : 0), groundAt(p.x, p.z)[0] + .1);
  if (c) { // held over another critter: float just above its head, so letting go stacks them
    let o = null, bd = .75; for (const q of CR.list) { if (q === c || !q.root.visible || q.mode === 'fly' || q.mode === 'held' || q.busy) continue; const d = Math.hypot(q.x - p.x, q.z - p.z); if (d < bd) { bd = d; o = q; } }
    if (o) { while (o.carry && o.carry !== c) o = o.carry; y = Math.max(y, o.y + o.size * .9 + .35); return { x: damp(p.x, o.x, 1, .5), z: damp(p.z, o.z, 1, .5), y }; }
  }
  return { x: p.x, z: p.z, y };
}

export function initInput(canvas) {
  canvas.addEventListener('pointerdown', e => {
    e.preventDefault(); AU.start(); canvas.setPointerCapture(e.pointerId); P.set(e.pointerId, { x: e.clientX, y: e.clientY });
    if (P.size === 2) { if (g && g.c && g.held) drop(); g = null; const [a, b] = [...P.values()]; pinch = { d: Math.hypot(a.x - b.x, a.y - b.y), mx: (a.x + b.x) / 2, my: (a.y + b.y) / 2 }; return; }
    if (P.size > 2) return;
    if (UI.mashTap()) return; // tap tap tap during a pin, anywhere
    if (UI.tapTiming()) return; // a timing tap during a match, anywhere
    const sx = e.clientX, sy = e.clientY, c = pickAt(sx, sy);
    g = { x0: sx, y0: sy, t0: performance.now(), moved: false, c: null, ball: false, hist: [] };
    if (WISH.boxHit(sx, sy)) { WISH.open(); g = null; return; }
    if (logHit(sx, sy, toScreen, ppm())) { TOYS.logTap(); g = null; return; }
    if (c) g.c = c; else if (ballHit(sx, sy)) g.ball = true; else if (cannonHit(sx, sy)) g.cannon = true; else if (canStart() && ringHit(sx, sy)) g.ring = true;
  });
  canvas.addEventListener('pointermove', e => {
    if (!P.has(e.pointerId)) return; const prev = P.get(e.pointerId); P.set(e.pointerId, { x: e.clientX, y: e.clientY });
    if (pinch && P.size >= 2) { const [a, b] = [...P.values()]; const d = Math.hypot(a.x - b.x, a.y - b.y), mx = (a.x + b.x) / 2, my = (a.y + b.y) / 2; CAM.h = clamp(CAM.h * pinch.d / Math.max(d, 1), CAM.minH, CAM.maxH); pan(mx - pinch.mx, my - pinch.my); pinch.d = d; pinch.mx = mx; pinch.my = my; return; }
    if (!g) return; const sx = e.clientX, sy = e.clientY;
    if (!g.moved && Math.hypot(sx - g.x0, sy - g.y0) > 9) { g.moved = true; if (g.c) grab(g.c); else if (g.ball) { BALL.held = true; BALL.hold = holdPoint(sx, sy); } }
    if (!g.moved) return;
    if (g.held) { g.c.hold = holdPoint(sx, sy, g.c); g.hist.push({ t: e.timeStamp, x: sx, y: sy }); if (g.hist.length > 8) g.hist.shift(); }
    else if (g.ball) { BALL.hold = holdPoint(sx, sy); g.hist.push({ t: e.timeStamp, x: sx, y: sy }); if (g.hist.length > 8) g.hist.shift(); }
    else if (!g.c) pan(sx - prev.x, sy - prev.y);
  });
  const up = e => {
    if (!P.has(e.pointerId)) return; P.delete(e.pointerId);
    if (pinch) { if (P.size < 2) pinch = null; return; }
    if (!g) return; const G0 = g; g = null;
    G0.now = e.timeStamp; if (G0.held) return release(G0, e);
    if (G0.ball && G0.moved) return releaseBall(G0);
    if (G0.moved) return;
    // a tap
    if (CANNON.load && cannonHit(e.clientX, e.clientY)) { fireCannon(); UI.done('cannon'); return; } // a loaded cannon goes first, whoever stands in front of it
    if (G0.c) return tapCritter(G0.c);
    if (G0.ball) { BALL.vy = 6; BALL.vx = (Math.random() - .5) * 3; BALL.vz = (Math.random() - .5) * 3; BALL.rest = false; AU.thud(.3); return; }
    if (G0.cannon) { if (CANNON.load) { fireCannon(); UI.done('cannon'); } else FX.text('Throw a critter into the cannon!', CANNON.x, 2, CANNON.z, 'small', 1.6); return; }
    if (G0.ring) { UI.openRoster(true); }
  };
  canvas.addEventListener('pointerup', up); canvas.addEventListener('pointercancel', up);
  canvas.addEventListener('wheel', e => { e.preventDefault(); CAM.h = clamp(CAM.h * Math.exp(e.deltaY * .0012), CAM.minH, CAM.maxH); }, { passive: false });
  HOOK.pickAt = pickAt;
}
function pan(dx, dy) { const k = 1 / ppm(); CAM.x -= (RIGHT.x * dx - AWAY.x * dy * 2) * k; CAM.z -= (RIGHT.z * dx - AWAY.z * dy * 2) * k; CAM.goal = null; clampCam(); }
function grab(c) {
  // fighters are busy; the crowd and everyone else can be picked up
  if (c.busy && c.mode !== 'cheer' && c.plan !== 'crowd') { if (M.f.some(f => f.c === c)) { if (!pickTap(c)) c.say('I\'m busy!'); } else c.say('Not now!'); g.c = null; g.moved = true; return; }
  if (c.seat) { c.seat.c = null; c.seat = null; c.pomOn(false); }
  if (M.ringers.includes(c)) M.ringers = M.ringers.filter(r => r !== c);
  TOYS.release(c);
  c.busy = false; c.plan = null; c.orbOn(false); c.food = null; c.balloon = 0; c.set('held'); c.hold = holdPoint(g.x0, g.y0, c); g.held = true; c.chain = 0; c.strikeRoot = null;
  AU.play('pro_sfx_paper_grab', .35, 1.5, 0, .1, 0, .3); c.squash(-3); buzz(8);
}
function velFrom(G0) {
  const h = G0.hist, now = G0.now ?? performance.now(); if (h.length < 2) return [0, 0, 0];
  const b = h[h.length - 1]; let i = h.length - 2; while (i > 0 && b.t - h[i].t < 70) i--; const a = h[i], span = b.t - a.t;
  if (span < 8 || now - b.t > Math.max(140, span * 1.6)) return [0, 0, 0]; // held still before letting go: just drop it
  const dt = span / 1000, vsx = (b.x - a.x) / dt, vsy = (b.y - a.y) / dt, k = 1 / ppm();
  let vx = (RIGHT.x * vsx - AWAY.x * vsy) * k, vz = (RIGHT.z * vsx - AWAY.z * vsy) * k; const up = Math.max(0, -vsy) * k * .5, sp = Math.hypot(vx, vz);
  const s = Math.min(1, 19 / Math.max(sp, .01)); vx *= s; vz *= s; return [vx, clamp(3 + up + sp * .12, 2, 15), vz];
}
function release(G0, e) {
  const c = G0.c, [vx, vy, vz] = velFrom(G0), sp = Math.hypot(vx, vz); c.thrown = 1; c.launch(vx, sp < .5 ? 0 : vy, vz, -(vx * RIGHT.x + vz * RIGHT.z) * (.6 + Math.random() * .6));
  if (sp > 4) { AU.whoosh(clamp(sp / 20, .2, .6)); if (Math.random() < .6) c.say(pick(['Wheee!', 'WAAAH!', 'Yahoo!', pick(c.word) + '!']), 'say', 1); }
  UI.done('throw');
}
function releaseBall(G0) { const [vx, vy, vz] = velFrom(G0); BALL.held = false; BALL.vx = vx; BALL.vy = vy; BALL.vz = vz; BALL.rest = false; }
function drop() { if (g && g.c) release({ c: g.c, hist: [] }); }
function tapCritter(c) {
  if (M.f.some(f => f.c === c)) { if (pickTap(c)) return; }
  UI.info(c); if (c.wish === 'pet') { WISH.did(c, 'pet'); c.launch(0, 5, 0, 0); return; }
  if (c.busy && c.mode !== 'cheer') { c.say(); return; }
  // a pet: a happy hop and its own word
  c.say(); c.hearts(2); c.squash(-5); AU.play('pro_sfx_glow_tap', .45, 1.1 + Math.random() * .3, 0, .1);
  if (c.mode === 'sleep') { c.set('idle', 1); c.say('*yawn*'); }
  else if (c.mode === 'idle' || c.mode === 'walk' || c.mode === 'cheer') { if (c.mode !== 'cheer') { c.launch(0, 5, 0, 0); } else c.excite = 1.5; }
}
