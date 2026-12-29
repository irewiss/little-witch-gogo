'use strict';
// THE LIGHT BURST, made obvious (Raphael, 2026-12-27: "the hint to encourage the player to charge up and to cast the spell by
// tapping on the big red crystal should be more obvious"). Two moments, each with its own cue on its own target:
//   1 CHARGING: a gauge round the finger fills together with the ring at her feet, and lights run from the ash into that ring.
//   2 READY: her light flies to the big crystal, a ball of light waits over her head, dots of light travel from it to the crystal,
//     and a gold target closes on the crystal in time with the sound of full energy. Pressing the crystal casts, tap or hold.
const Charge = {
  BEAT: 1.1, // seconds: the target, her ring, the ball of light and the sound all breathe together
  reset() { this.k = 0; this.since = 0; this.acc = 0; this.orb = null; this.fly = null; this.ash = null; Snd.full(0); },
  // the big crystal, while it is still too hard to pull out
  hard() { const k = G.K && G.K[3]; return k && G.k3told && k.state === 'in' && k.crack < k.armor ? k : null; },
  loose() { const k = G.K && G.K[3]; return k && G.k3told && k.state === 'in' && k.crack >= k.armor ? k : null; },
  ready() { return G.on && G.canBurst && G.charge >= 1 && !G.finale && !G.busy; },
  // the ball of light waits over her head, clear of her face, and is what she throws
  ball() { const g = G.g; return { x: g.x + 8 * g.k, y: g.y - g.lift - g.H * g.k * 1.16 + Math.sin(G.rt * 2.4) * 6 }; },
  // the moment to tap: the words about it stay on the screen, or come back fast
  now() { return !!this.hard() && this.ready(); },
  mid(k) { return { x: k.x, y: k.y - k.s * .62 }; },
  beat() { return (G.rt / this.BEAT) % 1; },
  hit(w) { const k = this.hard(); if (!k || !this.ready()) return null; const m = this.mid(k); return Math.hypot(w.x - m.x, w.y - m.y) < k.s * .95 ? { x: k.x, y: k.y - k.s * .5 } : null; },
  // the ring has just filled up: at the gate, her light shows where it wants to go
  full() { this.since = 0; const k = this.hard(); if (!k) return; const a = { x: G.g.x, y: G.g.y - 30 }, b = this.mid(k), m = { x: (a.x + b.x) / 2, y: Math.min(a.y, b.y) - 170 }; G.tween(.55, t => { const e = easeInOut(t), u = 1 - e; this.fly = { x: u * u * a.x + 2 * u * e * m.x + e * e * b.x, y: u * u * a.y + 2 * u * e * m.y + e * e * b.y }; G.burst(this.fly.x, this.fly.y, 2, [C.gold, C.green], 80, 7); }).then(() => { this.fly = null; if (this.hard() !== k) return; k.wob = 1; buzz([12, 30, 20]); E.wave2(b.x, b.y, 300, .5, .4); G.burst(b.x, b.y, 22, [C.gold], 380, 8); }); },
  step(dt) {
    const r = this.ready(), k = this.hard(); this.k = clamp(this.k + (r ? dt / 1.1 : -dt / .12)); this.since = r ? this.since + dt : 0;
    // the sound of full energy: clear at first, then it steps back, and further back under the beam, so it never tires the ear
    const back = lerp(1, k ? .85 : .5, clamp((this.since - 4) / 3)) * (G.ray ? .7 : 1); Snd.full(this.k * back, .5 + .5 * Math.cos(this.beat() * TAU));
    if (G.canBurst && G.charge < 1 && G.ray && G.tip && G.contact > .05 && Math.random() < dt * (k ? 34 : 14)) G.p({ x: G.tip.x + rnd(-60, 60), y: G.tip.y + rnd(-40, 40), vx: rnd(-90, 90), vy: -rnd(60, 200), life: rnd(.7, 1), r: rnd(6, 11), c: pick([C.green, C.green, C.gold]), feet: 1 });
    this.orbit(dt);
  },
  // the guide shows a circle AROUND the crystal, so a finger that starts on that circle has to work too: after a quarter turn round
  // a crystal, the pull begins by itself
  orbit(dt) {
    // (a second after the crystal shows, so that rubbing the last ash off it never starts the pull before the hint can be read)
    const w = G.world(), o = w && G.ray && !G.demo && !G.pull && G.K.find(k => k.seen && k.state === 'in' && !(k.armor > k.crack) && G.rt - k.seenAt > 1.1 && Math.hypot(w.x - k.x, w.y - k.y + k.s * .5) < G.goldR(k) * 2.1); if (!o) { this.orb = null; this.acc = 0; return; }
    const c = G.path(o), x = w.x - c.x, y = (w.y - c.y) / c.sq, a = Math.atan2(y, x), d = this.orb === o ? Math.atan2(Math.sin(a - this.ang), Math.cos(a - this.ang)) : 0; this.acc = this.orb === o && Math.hypot(x, y) > c.r * .25 ? this.acc * Math.exp(-.5 * dt) + d : 0; this.orb = o; this.ang = a;
    if (Math.abs(this.acc) > TAU * .25) { this.acc = 0; this.orb = null; G.pull = { o, v: 0, from: w, t: .2, sum: TAU * .25 }; G.tapAt = undefined; G.tapGoal = null; G.ray = false; Snd.hit(); buzz(12); }
  },
  // where there is ash to clean near her, for the pointer. Looked up again once that ash is gone.
  spot() { if (this.ash && Ash.at(this.ash.x, this.ash.y) > .3 && Math.abs(this.ash.x - E.cam.x) < E.vw * .42) return this.ash; let best = null, bs = 2.5; for (let i = 0; i < 40; i++) { const x = E.cam.x + rnd(-.34, .34) * E.vw, y = E.cam.y + rnd(-.12, .34) * E.vh; let s = 0; for (let j = 0; j < 9; j++) s += Math.min(1, Ash.at(x + (j % 3 - 1) * 80, y + ((j / 3 | 0) - 1) * 40)); s -= Math.hypot(x - G.g.x, y - G.g.y) / 500; if (s > bs) { bs = s; best = { x, y }; } } return this.ash = best; },
  arc(x, y, r, f, sq = 1) { const P = [], n = Math.max(2, Math.ceil(56 * f)); for (let i = 0; i <= n; i++) { const a = -Math.PI / 2 + i / n * f * TAU; P.push({ x: x + Math.cos(a) * r, y: y + Math.sin(a) * r * sq }); } return P; },
  draw() {
    if (!G.on || G.finale || G.busy || !G.canBurst) return; const z = E.cam.h / 800, k = this.hard();
    if (G.charge < 1 && G.ray && G.aim && G.sput <= 0) { // the gauge round the finger
      const r = Math.max(RAY[G.level].r * 1.12, 104 * z), al = k ? 1 : .6, w = (k ? 15 : 10) * z, A = G.aim; E.ribbon(E.tex.core, this.arc(A.x, A.y, r, 1), w * 2.6, [.04, .06, .07], .6 * al, 0); E.ribbon(E.tex.core, this.arc(A.x, A.y, r, 1), w * .5, C.teal, .4 * al, 1); if (G.charge > .02) { const P = this.arc(A.x, A.y, r, G.charge), e = P[P.length - 1]; E.ribbon(E.tex.core, P, w * 2.4, C.green, .55 * al, 1); E.ribbon(E.tex.core, P, w, C.white, .9 * al, .6); E.glow(e.x, e.y, 34 * z, C.green, .9 * al); }
    }
    if (this.fly) { E.glow(this.fly.x, this.fly.y, 62, C.gold, .6); E.glow(this.fly.x, this.fly.y, 24, C.white, .9); }
    const s = this.k; if (s <= 0 || !this.ready()) return; const b = this.beat(), pu = .5 + .5 * Math.cos(b * TAU), h = this.ball(); E.glow(h.x, h.y, (58 + 20 * pu) * G.g.k, C.green, .5 * s); E.glow(h.x, h.y, (30 + 8 * pu) * G.g.k, C.gold, .8 * s); E.at('dot', h.x, h.y, (30 + 6 * pu) * G.g.k, (30 + 6 * pu) * G.g.k, 0, [1, 1, .9], s, .3);
    if (!k || this.fly || G.comet) return; const m = this.mid(k), R = k.s * .8, u = { x: (h.x + m.x) / 2, y: Math.min(h.y, m.y) - 120 }, in3 = easeOut(clamp(this.since / .9 - .5)); if (in3 <= 0) return;
    for (let i = 0; i < 12; i++) { const t = (i / 12 + G.rt * .55) % 1, v = 1 - t, x = v * v * h.x + 2 * v * t * u.x + t * t * m.x, y = v * v * h.y + 2 * v * t * u.y + t * t * m.y, a = Math.sin(Math.min(1, t * 1.15) * Math.PI) * in3; E.at('dot', x, y, 26 * z, 26 * z, 0, C.gold, a, .3); E.glow(x, y, 30 * z, C.gold, .5 * a); }
    const c = 1 - easeOut(b), rc = R * (1 + 1.1 * c); // the target closes on the crystal, lands, and starts again
    E.ribbon(E.tex.core, this.arc(m.x, m.y, R, 1), 40 * z, [.06, .03, .1], .7 * in3, 0); E.ribbon(E.tex.core, this.arc(m.x, m.y, R, 1), (20 + 16 * (1 - b)) * z, C.gold, in3, .5); E.ribbon(E.tex.core, this.arc(m.x, m.y, rc, 1), 22 * z, C.gold, in3 * Math.min(1, b * 5) * .9, .7);
    for (let i = 0; i < 4; i++) { const a = Math.PI / 4 + i * Math.PI / 2, d = R + (30 + 40 * c) * z; const cx = Math.cos(a), cy = Math.sin(a), q = 32 * z, V = [-1, 0, 1].map(j => ({ x: m.x + cx * (d + Math.abs(j) * q) - cy * j * q * 1.25, y: m.y + cy * (d + Math.abs(j) * q) + cx * j * q * 1.25 })); E.ribbon(E.tex.core, V, 60 * z, [.06, .03, .1], .85 * in3, 0); E.ribbon(E.tex.core, V, 34 * z, C.gold, in3, .4); E.ribbon(E.tex.core, V, 14 * z, [1, .95, .8], in3, .3); }
    const p = b < .55 ? 1 - .42 * easeOut(b / .55) : .58 + .42 * easeOut((b - .55) / .45); E.glow(m.x, m.y, 100 * z, C.gold, .4 * in3); E.at('ring', m.x, m.y, 118 * z * p, 118 * z * p, 0, C.gold, in3, .3); E.at('dot', m.x, m.y, 84 * z * p, 84 * z * p, 0, [1, .95, .8], .85 * in3, .25);
  }
};
