// Small shared helpers.
export const TAU = Math.PI * 2;
export const clamp = (v, a = 0, b = 1) => v < a ? a : v > b ? b : v;
export const lerp = (a, b, t) => a + (b - a) * t;
export const smooth = t => { t = clamp(t); return t * t * (3 - 2 * t); };
export const ease = t => 1 - Math.pow(1 - clamp(t), 3);
export const easeIn = t => { t = clamp(t); return t * t * t; };
export const easeIO = t => { t = clamp(t); return t < .5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2; };
export const back = t => { t = clamp(t); const c = 2.2; return 1 + (c + 1) * Math.pow(t - 1, 3) + c * Math.pow(t - 1, 2); };
export const spring = t => t <= 0 ? 0 : t >= 1 ? 1 : 1 - Math.pow(2, -9 * t) * Math.cos(t * 17);
export const damp = (a, b, k, dt) => lerp(a, b, 1 - Math.exp(-k * dt));
export const rnd = (a = 1, b) => b === undefined ? Math.random() * a : a + Math.random() * (b - a);
export const irnd = (a, b) => Math.floor(rnd(a, b + 1));
export const pick = arr => arr[Math.floor(Math.random() * arr.length)];
export const chance = p => Math.random() < p;
export const shuffle = a => { for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
export const dist2 = (ax, az, bx, bz) => Math.hypot(ax - bx, az - bz);
export const $ = id => document.getElementById(id);
export const angDiff = (a, b) => { let d = (b - a) % TAU; if (d > Math.PI) d -= TAU; if (d < -Math.PI) d += TAU; return d; };
// Tiny timeline: wait(s) inside async scripts that follow the game clock (so slow motion slows them too).
export const CLOCK = { t: 0, scale: 1, waits: [] };
export function wait(s) { return new Promise(r => CLOCK.waits.push({ at: CLOCK.t + s, r })); }
export function tickWaits() { const now = CLOCK.t, w = CLOCK.waits; for (let i = w.length - 1; i >= 0; i--) if (w[i].at <= now) { const r = w[i].r; w.splice(i, 1); r(); } }
// run fn(k) every frame for s seconds (k goes 0..1), resolves when done
export const TWEENS = [];
export function tween(s, fn) { return new Promise(r => TWEENS.push({ t0: CLOCK.t, s, fn, r })); }
export function tickTweens() { for (let i = TWEENS.length - 1; i >= 0; i--) { const w = TWEENS[i], k = clamp((CLOCK.t - w.t0) / w.s); w.fn(k); if (k >= 1) { TWEENS.splice(i, 1); w.r(); } } }
export const esc = s => String(s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
