// The replay at the end (second review, 2026-12-26): the whole clean-up again in about ten seconds, the way the player did it.
// While the scene is played, a small copy of the ash (200 x 100) and what was awake are kept about once a second.
const Replay = {
  W: 200, H: 100, MAX: 170, F: [], gap: 1, t: 0, left: 0, on: false,
  reset() { this.F = []; this.gap = 1; this.t = 0; this.left = -1; this.on = false; $('film').hidden = true; },
  // called every frame while the scene is played; keeps a picture only when some ash went away since the last one
  rec(dt) { if (G.finale || this.on) return; this.t += dt; if (this.t < this.gap) return; this.t = 0; if (this.left >= 0 && this.left - Ash.leftAll < 200) return; this.left = Ash.leftAll; this.keep(); },
  keep() {
    const m = new Uint8Array(this.W * this.H), A = Ash.amt; for (let y = 0; y < this.H; y++) for (let x = 0; x < this.W; x++) { const k = (y * 4 + 1) * Ash.W + x * 4 + 1, k2 = k + Ash.W * 2; m[y * this.W + x] = Math.min(255, (A[k] + A[k + 2] + A[k2] + A[k2 + 2]) * 31.8); }
    const g = G.g; this.F.push({ m, x: g.x, y: g.y, tip: G.ray && G.tip ? { ...G.tip } : null, lv: G.level, mood: G.mood, done: Zones.map(z => !!z && z.done), knots: G.K.map(k => k.state === 'in' ? k.rev : -1), ley: Object.keys(G.ley).filter(k => G.ley[k].on), lamps: G.lamps.filter(l => !l.fade) });
    if (this.F.length >= this.MAX) { this.F = this.F.filter((_, i) => i % 2 === 0); this.gap *= 2; }
  },
  async play() {
    if (this.F.length < 6) return; const F = this.F, last = F.length - 1, film = $('film'); if (!this.tex) { this.px = new Uint8Array(this.W * this.H * 4); this.tex = E.texture({ data: this.px, w: this.W, h: this.H }, { raw: 1 }); this.zone = new Uint8Array(this.W * this.H); for (let y = 0; y < this.H; y++) for (let x = 0; x < this.W; x++) this.zone[y * this.W + x] = Ash.zone[(y * 4 + 2) * Ash.W + x * 4 + 2]; }
    let skip = false; const fade = (a, b, d) => G.tween(d, t => E.black = lerp(a, b, t)); $('hud').classList.add('away'); await fade(0, 1, .3); this.f = 0; this.r = 0; this.on = true; this.walk = 0; this.compose(); film.hidden = false; film.onclick = () => { skip = true; }; Alive.lastPlace = -99; fade(1, 0, .4);
    let t = 0, n = 0, rung = 0; const D = clamp(F.length * .13, 6, 10), gen = G.gen;
    await new Promise((ok, no) => G.tweens.push(dt => {
      if (gen !== G.gen) { this.on = false; no('left'); return true; } t += dt; const old = this.f; this.f = Math.min(last, t / D * last); this.vx = F[Math.min(last, Math.ceil(this.f))].x - F[Math.floor(this.f)].x; this.walk += dt; this.compose();
      const c = F[Math.floor(this.f)].done.filter(Boolean).length; if (c > n && G.rt - rung > .09) { n = c; rung = G.rt; Alive.chime(.4); buzz(8); }
      if (t > D) this.r = 40 + 3400 * Math.pow(clamp((t - D) / 1.5), 1.25); if (t > D && old < last) { Snd.file('sfx_wake', .5, .9); buzz([30, 30, 60]); }
      if (skip || t > D + 1.6) { ok(); return true; } return false;
    }));
    film.hidden = true; if (skip) await fade(0, 1, .2); this.on = false; if (skip) fade(1, 0, .4); $('hud').classList.remove('away');
  },
  compose() { // the ash between two kept pictures
    const F = this.F, i = Math.floor(this.f), a = F[i], b = F[Math.min(F.length - 1, i + 1)], u = this.f - i, P = this.px; for (let k = 0; k < a.m.length; k++) { const q = k * 4, v = a.m[k] + (b.m[k] - a.m[k]) * u, d = a.m[k] - b.m[k]; P[q] = v; P[q + 1] = d > 24 ? Math.min(255, d * 1.6) : 0; P[q + 2] = a.done[this.zone[k]] ? 255 : 0; P[q + 3] = 255; }
    const g = E.g; g.activeTexture(g.TEXTURE2); g.bindTexture(g.TEXTURE_2D, this.tex.t); g.pixelStorei(g.UNPACK_PREMULTIPLY_ALPHA_WEBGL, false); g.texSubImage2D(g.TEXTURE_2D, 0, 0, 0, this.W, this.H, g.RGBA, g.UNSIGNED_BYTE, P);
  },
  draw() { // borrows the scene's own drawing with the kept state, then gives everything back
    const F = this.F, i = Math.floor(this.f), a = F[i], b = F[Math.min(F.length - 1, i + 1)], u = this.f - i, end = clamp(this.r / 3000), keep = { mask: E.tex.mask, wave: E.wave, mood: E.mood, cam: { ...E.cam }, g: G.g, lv: G.level, tip: G.tip, beam: G.beam, rad: G.rad, ley: {} };
    E.tex.mask = this.tex; E.wave = this.r ? [STATUE.x, STATUE.y, this.r] : [0, 0, 0]; E.mood = lerp(lerp(a.mood, b.mood, u), 1, end); E.cam.h = Math.min(1600, 3200 / E.asp); E.cam.x = 1600; E.cam.y = clamp(900, E.cam.h / 2, WH - E.cam.h / 2);
    for (const k in G.ley) { const L = G.ley[k]; keep.ley[k] = [L.on, L.lit]; L.on = a.ley.includes(k) || end > 0; L.lit = 1; }
    const run = Math.abs(this.vx) > 6 && !end, tip = !end && a.tip; G.g = { ...G.g, x: lerp(a.x, b.x, u), y: lerp(a.y, b.y, u), a: end ? 'cheer' : run ? (this.vx < 0 ? 'walkl' : 'walkr') : 'cast', fix: run || end ? null : 3, t: this.walk * 1.4, lift: 0, eye: .3, H: 250 }; G.g.k = depth(G.g.y); G.level = a.lv; G.beam = 1; G.rad = RAY[a.lv].r;
    const L = a.lamps.slice(-8).map(l => ({ ...l, i: l.i * .8 })); if (tip) L.unshift({ ...tip, r: 380, i: .5, c: C.green }); E.lights = L; E.begin(); G.drawLey(); G.K.forEach((k, j) => { const rev = a.knots[j]; if (rev >= 0 && !end) { E.glow(k.x, k.y - k.s * .4, k.s * 1.5, C.red, .3); G.sunk(E.tex.atlas, E.uv['cry' + k.look], k.x, k.y + 4, k.s * 1.66, k.s * 1.45, .3 + .7 * rev, 0); G.heap(k.x, k.y, k.s * 1.33, 1 - rev); } });
    G.drawGogo(); if (tip) { G.tip = tip; G.drawBeam(G.hand(), tip); } E.end();
    for (const k in G.ley) [G.ley[k].on, G.ley[k].lit] = keep.ley[k]; Object.assign(E.cam, keep.cam); E.tex.mask = keep.mask; E.wave = keep.wave; E.mood = keep.mood; G.g = keep.g; G.level = keep.lv; G.tip = keep.tip; G.beam = keep.beam; G.rad = keep.rad;
  }
};
