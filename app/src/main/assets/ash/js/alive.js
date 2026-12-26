// What makes Kamon answer (second review, 2026-12-26): roofs drop their ash, clean things react when they are touched
// again, Gogo says something about the place she has just saved, and the dust bunny has a family that follows in a line.
// Loaded before game.js: everything here is called by G once the scene runs.
const Alive = {
  ladder: [0, 2, 4, 7, 9, 12],
  reset() { this.said = new Set(); this.sayAt = -99; this.tick = 0; this.streak = -1; this.lastPlace = -99; this.trail = []; this.found = 0; this.line = undefined; },

  /* ---------- a place is saved ---------- */
  // Raphael's glow tap, tuned to E flat (0.9395) and climbing one step for each place saved within 9 s of the one before:
  // the same ladder as the beam in Kamon's other places (GogoBeam.kt). At the top it goes back and forth between the last two notes.
  chime(v = .55) { const n = this.streak = G.rt - this.lastPlace < 9 ? this.streak + 1 : 0, top = this.ladder.length; this.lastPlace = G.rt; Snd.file('c_glow_tap', v, .9395 * Math.pow(2, this.ladder[n < top ? n : top - 2 + n % 2] / 12)); return n; },
  // Gogo's line for the place (SAY in village.js): each one once, never on top of a hint, a pull or another line, and not more often than every 12 s.
  cheer(z) {
    const line = SAY[z.id]; if (!line || this.said.has(z.id)) return;
    G.wait(.9).then(() => { if (G.rt - this.sayAt < 12 || G.barkT > 0 || G.busy || G.finale || G.pull || G.lesson || !$('prompt').hidden) return; this.said.add(z.id); this.sayAt = G.rt; G.bark(line, 2.6); }, () => { });
  },
  // The ash on a roof lets go and comes down in front of the wall, then lands.
  slide(z) {
    let x0 = 1e9, x1 = -1e9, y1 = -1e9; for (const q of z.poly) { x0 = Math.min(x0, q.x); x1 = Math.max(x1, q.x); y1 = Math.max(y1, q.y); }
    const top = x => { let m = 1e9; z.poly.forEach((a, i) => { const b = z.poly[(i + 1) % z.poly.length]; if ((a.x > x) !== (b.x > x)) m = Math.min(m, a.y + (b.y - a.y) * (x - a.x) / (b.x - a.x)); }); return m; };
    const land = z.kind === 'roof' ? y1 + 260 : y1, n = clamp(Math.round((x1 - x0) / 13), 16, 58), g = 1500; let first = 9;
    for (let i = 0; i < n; i++) {
      const x = lerp(x0, x1, (i + rnd()) / n), y = top(x); if (y > land - 60) continue; const h = land - y - 30, vy = rnd(20, 90), life = (-vy + Math.sqrt(vy * vy + 2 * g * h)) / g, wait = rnd(.02, .34); first = Math.min(first, wait + life);
      G.wait(wait).then(() => { G.p({ k: 'puff' + (i & 1), x, y: y + 24, vx: rnd(-26, 26), vy, g, life, r: rnd(22, 46), c: C.ash, a: .85, add: 0, vr: rnd(-2, 2), hold: 1 }); if (i % 2) G.p({ k: 'flake' + (i % 3), x: x + rnd(-14, 14), y: y + 20, vx: rnd(-60, 60), vy, g, life, r: rnd(6, 13), c: C.dark, add: 0, vr: rnd(-9, 9) }); return G.wait(life); }).then(() => { if (i % 3 === 0) G.dust(x, land, 2, 190, 48); }, () => { });
    }
    if (first < 9) { Snd.nz('lowpass', 420, 150, .6, .3, .22, .75, .3); G.wait(first + .12).then(() => { Snd.thump(.4); G.shake(9); buzz(24); }, () => { }); }
  },

  /* ---------- touching what is already clean ---------- */
  // The beam used to do nothing there. Now flowers throw petals, the maple drops leaves, lanterns and windows flare.
  touch(T, dt) {
    this.tick -= dt; if (this.tick > 0) return; const k = clamp(T.y / 4 | 0, 0, Ash.H - 1) * Ash.W + clamp(T.x / 4 | 0, 0, Ash.W - 1), z = Zones[Ash.zone[k]]; if (!z || !z.done || Ash.amt[k] > 0) return; this.tick = .16;
    if (z.kind === 'flowers') { G.petals(T.x + rnd(-60, 60), T.y + rnd(-30, 30), 3, 260, [C.pink, [1, 1, 1], [.75, .62, 1]]); buzz(4); }
    else if (z.kind === 'maple') { G.petals(T.x + rnd(-60, 60), T.y + rnd(-40, 40), 3, 220, [[1, .3, .16], [1, .45, .2], [.9, .2, .14]], 'leaf'); buzz(4); }
    else if (z.kind === 'lamp' || z.kind === 'house') { let best = null, bd = 260; for (const l of G.lamps) if (!l.fade) { const d = Math.hypot(l.x - T.x, l.y - T.y); if (d < bd) { bd = d; best = l; } } if (best) { if (!(best.kick > .5)) { buzz(5); G.burst(best.x, best.y - 50, 5, [C.gold, C.warm], 150, 8); } best.kick = 1; } }
    else G.p({ x: T.x + rnd(-70, 70), y: T.y + rnd(-24, 24), vy: -rnd(30, 80), life: rnd(.7, 1.3), r: rnd(3, 6), c: pick([C.gold, C.green]), sway: 16 });
  },

  /* ---------- the dust bunny and its family ---------- */
  walked() { const g = G.g, T = this.trail, q = T[T.length - 1]; if (!q || Math.hypot(q.x - g.x, q.y - g.y) > 18) { T.push({ x: g.x, y: g.y }); if (T.length > 60) T.shift(); } },
  behind(d) { // the point d units behind Gogo on the way she came
    let p = G.g; for (let i = this.trail.length - 1; i >= 0; i--) { const q = this.trail[i], l = Math.hypot(q.x - p.x, q.y - p.y); if (l >= d) { const k = d / l; return { x: lerp(p.x, q.x, k), y: lerp(p.y, q.y, k) }; } d -= l; p = q; } return onFloor({ x: p.x - d, y: p.y });
  },
  bunny(b, dt) {
    if (b.state === 'in' && b.rev > .7) {
      b.state = 'gone'; b.hop = 1; b.px = b.x; b.py = b.y; b.z = 0; b.vz = 420; Snd.chord([14, 17, 19], .14, .06); Snd.file('sfx_found', .5, b.baby ? 1.5 : 1.2); G.dust(b.x, b.y, 14, 260); G.flakes(b.x, b.y - 30, 16, 300); b.i = this.line = (this.line ?? -1) + 1;
      if (!G.finale) { b.found = 1; this.found++; G.showFinds('bun', this.found); G.bark(['Oh! Hello there!', 'There’s another one!', 'And another one!', 'That’s the whole family!'][Math.min(3, this.found - 1)], 2.2); buzz([10, 40, 10]); }
    }
    if (!b.hop) return; b.vz -= 1500 * dt; b.z += b.vz * dt; b.joy = Math.max(0, (b.joy || 0) - dt);
    if (b.z <= 0) {
      b.z = 0; b.vz = 0; b.cool = (b.cool ?? .3) - dt; const w = this.behind(118 + 66 * b.i), d = Math.hypot(w.x - b.px, w.y + 10 - b.py);
      if (b.cool <= 0) { if (d > 44) { b.vz = 330; b.sp = Math.max(430, d * 1.7); b.tx = w.x; b.ty = Math.min(1582, w.y + 10); b.cool = .02; } else { b.vz = b.joy > 0 ? 380 : Math.random() < .3 ? 200 : 0; b.cool = b.joy > 0 ? .02 : rnd(.6, 1.8); b.tx = b.px; b.ty = b.py; } }
    } else if (b.tx !== undefined) { const dx = b.tx - b.px, dy = b.ty - b.py, l = Math.hypot(dx, dy) || 1, s = Math.min(l, (b.sp || 430) * dt); b.px += dx / l * s; b.py += dy / l * s; if (Math.abs(dx) > 2) b.f = dx < 0 ? -1 : 1; }
  },
  // A tap on a bunny makes the whole line hop.
  pet(w) { const hit = G.F.find(b => b.hop && Math.hypot(w.x - b.px, w.y - (b.py - 40)) < (b.baby ? 62 : 80)); if (!hit) return false; for (const b of G.F) if (b.hop) { b.joy = 1.1 + b.i * .12; b.cool = b.i * .09; } hit.vz = 460; Snd.file('sfx_found', .3, hit.baby ? 1.7 : 1.4); buzz([8, 30, 8]); G.burst(hit.px, hit.py - 60, 8, [C.pink, C.gold], 180, 6); return true; }
};
