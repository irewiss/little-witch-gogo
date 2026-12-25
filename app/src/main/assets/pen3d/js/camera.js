// What the camera does: the player's own view (slide, pinch, wheel, double tap), the match shot, and small moves that
// keep a thrown critter in sight. Everything eases in and out, and the view always comes back inside the pen.
// The view is (u, v) = metres from the resting place, screen right and towards the viewer; h = how many metres fit the height.
import { E, CAM, HOME } from './engine.js';
import { clamp } from './util.js';

const R2 = Math.SQRT1_2, UP = Math.cos(Math.PI / 6);
const uvOf = (x, z) => [(x - HOME.x - z + HOME.z) * R2, (x - HOME.x + z - HOME.z) * R2];
const now = { u: 0, v: 0, y: 0, l: Math.log(9) }, vel = { u: 0, v: 0, y: 0, l: 0 }; // l = log of h, so a zoom feels even all the way
const aim = { u: 0, v: 0, y: 0, l: Math.log(9) }, slide = { u: 0, y: 0 }, slideV = { u: 0, y: 0 };
let time = .3, shot = null, back = null, touch = null, watch = null, watchT = 0, quiet = 0;

// eases towards a goal and keeps its speed when the goal changes (a critically damped spring)
function ease(o, v, k, goal, T, dt) {
  const w = 2 / T, x = w * dt, e = 1 / (1 + x + .48 * x * x + .235 * x * x * x), d = o[k] - goal, t = (v[k] + w * d) * dt;
  v[k] = (v[k] - w * t) * e; o[k] = goal + (d + t) * e;
}
// how far the view may slide at zoom h: not at all when the whole pen shows, a little past the fence when close (the buttons cover the corners)
function room(h) {
  const a = E.W / E.H, hh = h / 2, hw = hh * a, F = CAM.fit / 2, close = clamp((CAM.fit - h) / (CAM.fit * .35));
  const pw = F * a >= 10.3 ? F * a : 11.6, ph = Math.min(F, 5.4);
  return [Math.max(0, pw - hw) + close * hw * .16, Math.max(0, ph - hh) * 2 + close * hh * .5];
}
const soft = (x, lim, give) => { const o = Math.abs(x) - lim; return o <= 0 ? x : Math.sign(x) * (lim + give * (1 - 1 / (o * .6 / give + 1))); }; // past the end it pulls like a rubber band
const loH = () => Math.log(CAM.minH), hiH = () => Math.log(CAM.fit);
const softL = l => { const c = (loH() + hiH()) / 2, r = (hiH() - loH()) / 2; return c + soft(l - c, r, .16); };
function settle(T = .26) { // a free view comes to rest inside the pen
  aim.l = clamp(aim.l, loH(), hiH()); const [mu, mv] = room(Math.exp(aim.l)); aim.u = clamp(aim.u, -mu, mu); aim.v = clamp(aim.v, -mv, mv); aim.y = 0; time = T;
}
const px = () => E.H / Math.exp(now.l);
const still = () => { vel.u = vel.v = vel.y = vel.l = 0; };
// a touch takes the camera over: whatever it was doing stops where it is
function take() {
  if (shot && shot.lock) return false; shot = back = null; watch = null;
  now.u += slide.u; now.v -= slide.y * 2 + now.y * UP * 2; now.y = 0; slide.u = slide.y = slideV.u = slideV.y = 0; return true;
}

export const VIEWER = {
  get locked() { return !!(shot && shot.lock); },
  get close() { return !shot && Math.exp(aim.l) < CAM.fit * .93; },
  get moving() { return !!touch; },
  // ---------- one finger on the ground ----------
  panStart() { if (!take()) return false; still(); touch = { u: now.u, v: now.v, hist: [] }; return true; },
  pan(dx, dy) {
    if (!touch) return; const k = 1 / px(), [mu, mv] = room(Math.exp(now.l)); touch.u -= dx * k; touch.v -= dy * 2 * k;
    now.u = soft(touch.u, mu, .9); now.v = soft(touch.v, mv, 1.2); touch.hist.push([performance.now(), now.u, now.v]); if (touch.hist.length > 8) touch.hist.shift();
  },
  // let go: it glides on a little, then rests
  end() {
    if (!touch) return; const h = touch.hist, t = performance.now(); touch = null; aim.l = now.l; aim.u = now.u; aim.v = now.v; still();
    const a = h && h.find(q => t - q[0] < 110), b = h && h[h.length - 1]; if (a && b && b[0] - a[0] > 12) { const d = (b[0] - a[0]) / 1000, m = CAM.h * 5, vu = clamp((b[1] - a[1]) / d, -m, m), vv = clamp((b[2] - a[2]) / d, -m * 2, m * 2); vel.u = vu; vel.v = vv; aim.u += vu * .2; aim.v += vv * .2; }
    settle(.3);
  },
  // ---------- two fingers: the spot between them stays under them ----------
  pinchStart(x, y, d) { if (!take()) return false; still(); const k = 1 / px(); touch = { d: Math.max(d, 1), l: now.l, au: now.u + (x - E.W / 2) * k, av: now.v + (y - E.H / 2) * 2 * k }; return true; },
  pinch(x, y, d) {
    if (!touch || !touch.d) return; now.l = softL(touch.l + Math.log(touch.d / Math.max(d, 1))); const k = 1 / px(), [mu, mv] = room(Math.min(CAM.fit, Math.exp(now.l)));
    now.u = soft(touch.au - (x - E.W / 2) * k, mu, .5); now.v = soft(touch.av - (y - E.H / 2) * 2 * k, mv, .7);
  },
  // the mouse wheel and the double tap zoom around a point, with an ease
  zoomAt(x, y, f, T = .16) {
    if (touch || !take()) return; const l0 = aim.l, l1 = clamp(l0 + Math.log(f), loH(), hiH()), k0 = Math.exp(l0) / E.H, k1 = Math.exp(l1) / E.H;
    aim.u += (x - E.W / 2) * (k0 - k1); aim.v += (y - E.H / 2) * 2 * (k0 - k1); aim.l = l1; settle(T);
  },
  toggle(x, y) { if (this.close) this.whole(); else { aim.u = now.u; aim.v = now.v; this.zoomAt(x, y, .52, .24); } },
  whole(T = .3) { if (!take()) return; aim.u = aim.v = 0; aim.l = hiH(); settle(T); },
  // something held near the edge of a close view slides the view along (sx, sy in pixels)
  edge(sx, sy, dt, ramp) {
    if (shot || touch || CAM.h > CAM.fit * .93) return false; const m = Math.min(70, E.H * .2), q = (p, L) => p < m ? -(1 - Math.max(0, p) / m) : p > L - m ? 1 - Math.max(0, L - p) / m : 0;
    const x = q(sx, E.W), y = q(sy, E.H); if (!x && !y) return false; const s = CAM.h * .95 * ramp * dt; aim.u = now.u + x * s; aim.v = now.v + y * s * 1.6; settle(.1); now.u = aim.u; now.v = aim.v; still(); return true;
  },
  // ---------- the pen's own moves ----------
  // a match: the view goes there, the player's own view waits until it is over
  play(x, z, y, h, T = .5) { if (!back) back = { u: aim.u, v: aim.v, l: aim.l }; touch = null; const [u, v] = uvOf(x, z); shot = { u, v, y, h, lock: true }; time = T; },
  stop(T = .5) { if (!shot) return; shot = null; if (back) { aim.u = back.u; aim.v = back.v; aim.l = back.l; } back = null; settle(T); },
  reframe(h) { if (shot) shot.h = h; },
  // a critter in the air: a close view goes along with it
  follow(c) { watch = c; watchT = 0; },
  // something worth seeing happens at x, z: a close view slides over if it is out of sight
  show(x, z) {
    if (shot || touch || !this.close) return; const [u, v] = uvOf(x, z), h = Math.exp(aim.l), hw = h / 2 * E.W / E.H; if (Math.abs(u - aim.u) < hw * .75 && Math.abs(v - aim.v) < h * .7) return;
    aim.u = u; aim.v = v; settle(.45);
  },
  open() { now.u = now.v = now.y = 0; now.l = Math.log(CAM.fit * .62); still(); aim.u = aim.v = 0; aim.l = hiH(); settle(.75); },
  resized(was) { // the zoom keeps its share of the whole view
    const d = Math.log(CAM.fit / was); for (const o of [now, aim, back]) if (o) o.l += d; if (!shot) { settle(time); now.l = aim.l; now.u = aim.u; now.v = aim.v; still(); }
  },
  // keep = the critters of a match that must stay in sight
  update(dt, keep) {
    if (!touch) {
      const g = shot ? { u: shot.u, v: shot.v, y: shot.y, l: Math.log(shot.h) } : aim;
      for (const k of ['u', 'v', 'y', 'l']) ease(now, vel, k, g[k], time, dt);
    }
    // the small extra slide that keeps somebody in the picture
    let gu = 0, gy = 0; const h = Math.exp(now.l), hh = h / 2, hw = hh * E.W / E.H; const list = shot ? keep || [] : watch && (h < CAM.fit * .93) ? [watch] : [];
    if (list.length) {
      let l = 0, r = 0, t = 0, b = 0; const mx = hw * .72, top = hh * (shot ? .8 : .72), bot = hh * .7;
      for (const c of list) { const [u, v] = uvOf(c.x, c.z), x = u - now.u, lo = -(v - now.v) * .5 + (c.y - now.y) * UP, hi = lo + c.size * UP; r = Math.max(r, x - mx); l = Math.min(l, x + mx); t = Math.max(t, hi - top); b = Math.min(b, lo + bot); }
      gu = Math.abs(l) > r ? l : r; if (l && r) gu = (l + r) / 2; gy = t || b; if (shot) { gu = clamp(gu, -hw * .5, hw * .5); gy = clamp(gy, -hh * .3, hh * .5); }
    }
    const T = shot ? .28 : .12; ease(slide, slideV, 'u', gu, T, dt); ease(slide, slideV, 'y', gy, T, dt);
    if (watch && watch.mode !== 'fly' && watch.mode !== 'held' && (watchT += dt) > .45) { // it landed: the view stays with it
      if (!shot && !touch && h < CAM.fit * .93) { now.u += slide.u; now.v -= slide.y * 2; aim.u = now.u; aim.v = now.v; slide.u = slide.y = slideV.u = slideV.y = 0; settle(.3); } watch = null;
    }
    const u = now.u + slide.u, v = now.v; CAM.x = HOME.x + (u + v) * R2; CAM.z = HOME.z + (v - u) * R2; CAM.y = now.y + slide.y / UP; CAM.h = Math.exp(now.l);
  },
  debug: () => ({ now, aim, shot, slide, watch: watch && watch.id }),
};
