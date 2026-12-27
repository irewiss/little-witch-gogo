// Sound: synthesised in A flat major pentatonic (the key of the Kamon music) plus Raphael's own files.
// The music and the birds start muffled under the ash and open up as the village gets clean.
const Snd = {
  on: true, ctx: null, buf: {}, scale: [51.91, 58.27, 65.41, 77.78, 87.31], at: 0,
  start() {
    if (this.ctx) { this.ctx.resume(); return; }
    try {
      const c = this.ctx = new (window.AudioContext || window.webkitAudioContext)(); this.out = c.createGain(); this.out.gain.value = this.on ? .85 : 0; const comp = c.createDynamicsCompressor(); comp.threshold.value = -16; comp.ratio.value = 5; this.out.connect(comp); comp.connect(c.destination);
      const len = c.sampleRate * 2.4, ir = c.createBuffer(2, len, c.sampleRate); for (let ch = 0; ch < 2; ch++) { const d = ir.getChannelData(ch); for (let i = 0; i < len; i++) d[i] = (Math.random() * 2 - 1) * Math.pow(1 - i / len, 2.7); }
      this.rev = c.createConvolver(); this.rev.buffer = ir; const rg = c.createGain(); rg.gain.value = .5; this.rev.connect(rg); rg.connect(this.out);
      const nl = c.sampleRate * 2, nb = this.noise = c.createBuffer(1, nl, c.sampleRate), nd = nb.getChannelData(0); for (let i = 0; i < nl; i++) nd[i] = Math.random() * 2 - 1;
      // the ray: a soft hum (silent since 2026-12-25; the sizzle of the ash is a recording, see sizzle())
      const G = v => { const g = c.createGain(); g.gain.value = v; return g; }, F = (t, f, q) => { const b = c.createBiquadFilter(); b.type = t; b.frequency.value = f; b.Q.value = q; return b; }, O = (t, f) => { const o = c.createOscillator(); o.type = t; o.frequency.value = f; o.start(); return o; };
      this.rayG = G(0); this.o1 = O('triangle', 207.6); this.o2 = O('sine', 311.1); this.o3 = O('triangle', 415.3); const m = G(.35); this.o3.connect(m); for (const o of [this.o1, this.o2, m]) o.connect(this.rayG); this.trem = O('sine', 7); const tg = G(.02); this.tremG = tg; this.trem.connect(tg); tg.connect(this.rayG.gain); this.rayG.connect(this.out); this.rayG.connect(this.rev);
      this.humF = F('lowpass', 300, 4); this.humG = G(0); this.h1 = O('sawtooth', 100); this.h2 = O('triangle', 150); this.h1.connect(this.humF); this.h2.connect(this.humF); this.humF.connect(this.humG); this.humG.connect(this.out); this.humG.connect(this.rev);
      this.musF = F('lowpass', 260, .4); this.musG = G(0); this.musF.connect(this.musG); this.musG.connect(this.out); this.windG = G(0); this.windG.connect(this.out); this.birdG = G(0); this.birdG.connect(this.out);
      for (const [k, to] of [['kamon', this.musF], ['wind', this.windG], ['birds', this.birdG]]) this.load(k).then(b => { if (!b) return; const s = c.createBufferSource(); s.buffer = b; s.loop = true; s.connect(to); s.start(); }); this.beamG = G(0); this.beamG.connect(this.out); const bv = G(.25); this.beamG.connect(bv); bv.connect(this.rev); this.wobG = G(1); this.wobG.connect(this.beamG); this.bowlG = {}; for (const [k, v] of [['small', 1], ['big', 0]]) { const g = this.bowlG[k] = G(v); g.connect(this.wobG); this.load(k === 'big' ? 'beam_bowl_c' : 'beam_bowl_eb').then(b => { if (!b) return; const s = c.createBufferSource(); s.buffer = b; s.loop = true; s.connect(g); s.start(); }); }
      for (const k of ['sfx_wake', 'sfx_make', 'sfx_found', 'sfx_spell', 'c_ice', 'c_shatter', 'c_dissipate', 'c_charge', 'c_cast', 'c_elem', 'c_shield_cast', 'c_glow_tap', 'press_short', 'press_tail', 'stone_short', 'stone_deep_1', 'stone_deep_2', 'tmp_el_sizzle_hit', 'tmp_el_ash_slide', 'tmp_el_lantern']) this.load(k);
      this.loops = {}; for (const k in this.LOOP) this.load(k).then(b => { if (!b) return; const s = c.createBufferSource(), g = G(0); s.buffer = b; s.loop = true; s.loopStart = .25; s.loopEnd = .25 + this.LOOP[k]; s.connect(g); g.connect(this.out); s.start(0, .25); this.loops[k] = { s, g }; });
      this.mood(0);
    } catch (e) { console.warn(e); this.ctx = null; }
  },
  async load(k) { try { const r = await fetch('snd/' + k + '.mp3'), a = await r.arrayBuffer(); return this.buf[k] = await this.ctx.decodeAudioData(a); } catch (e) { return null; } },
  file(k, v = .5, rate = 1) { const b = this.buf[k]; if (!this.ctx || !b) return; const s = this.ctx.createBufferSource(), g = this.ctx.createGain(); s.buffer = b; s.playbackRate.value = rate; g.gain.value = v; s.connect(g); g.connect(this.out); s.start(); },
  mood(p) { if (!this.ctx) return; const t = this.ctx.currentTime, k = clamp(p); this.musF.frequency.setTargetAtTime(240 * Math.pow(60, k), t, 1.2); this.musG.gain.setTargetAtTime(.16 + .2 * k, t, 1.2); this.windG.gain.setTargetAtTime(.34 * (1 - k * .92), t, 1.5); this.birdG.gain.setTargetAtTime(.32 * smooth(.25, .9, k), t, 1.5); },
  // v = how strong the ray is, c = how much ash it touches, deep = 0..1 deep ash
  ray(v, c, deep, pw) { if (!this.ctx) return; const t = this.ctx.currentTime, T = (p, x, k = .05) => p.setTargetAtTime(x, t, k); T(this.rayG.gain, 0); T(this.tremG.gain, 0); /* no coded tone under the beam (Raphael, 2026-12-25): his flute plays there */ const f = 1 + c * .12 + pw * .0; T(this.o1.frequency, 207.6 * f, .1); T(this.o2.frequency, 311.1 * f, .1); T(this.o3.frequency, 415.3 * f, .1); T(this.trem.frequency, 6 + c * 9); this.sizzle(v, c, deep); },
  // Raphael's Tibetan bowl (2026-12-25; 15-30 s of his recording, slowed so it lands on notes of the music, seamless loops):
  // E flat for small things (ash, small crystals, plants, creatures), C for big ones (the gate crystal, the statue), his rule.
  // bowl() crossfades them in about 0.4 s; wob() is the wobble, sped up from the game.
  beam(v) { if (!this.ctx || !this.beamG) return; this.beamG.gain.setTargetAtTime(v * this.BOWL, this.ctx.currentTime, v ? .12 : .25); },
  bowl(big) { if (!this.ctx || !this.bowlG) return; const t = this.ctx.currentTime; this.bowlG.big.gain.setTargetAtTime(big ? 1 : 0, t, .13); this.bowlG.small.gain.setTargetAtTime(big ? 0 : 1, t, .13); },
  wob(v) { if (this.wobG) this.wobG.gain.setTargetAtTime(v, this.ctx.currentTime, .012); },
  // Raphael's stone and compressed air (2026-12-26). Seconds of each loop; the files carry .25 s of themselves at both ends, so the
  // silence an mp3 adds is never heard.
  LOOP: { stone_loop: 2.42, press_loop: 1.3, tmp_el_sizzle_loop: 3.85, c_full_loop: 12.5 }, STONE: .42,
  // The three layers of the beam, balanced against each other: the bowl leads, the air and the sizzle sit under it.
  BOWL: 2.8, PRESS: .065, SIZZLE: .13,
  // The air, a quiet layer under the bowl. v: 1 on, 0 off; c = how much ash the beam touches; urg = how close a crystal is to
  // coming loose (the air runs faster). It opens with a short push and lets go with the end of the recorded burst.
  press(v, c = 0, urg = 0) {
    const L = this.loops?.press_loop; if (!L) return; const t = this.ctx.currentTime, on = !!v;
    if (on && !this.prOn) { this.prAt = t; L.g.gain.setTargetAtTime(this.PRESS * 1.7, t, .03); } else if (on && t - this.prAt > .16) L.g.gain.setTargetAtTime(this.PRESS * (1 + .5 * Math.max(c, urg)), t, .1);
    if (on) L.s.playbackRate.setTargetAtTime(.82 + .28 * urg, t, .1); else if (this.prOn) { L.g.gain.setTargetAtTime(0, t, .025); this.file('press_tail', this.PRESS * 1.3, .85); } this.prOn = on;
  },
  // ---- tmp_el_*: ElevenLabs sounds, FOR THE DEMO ONLY (their free plan allows no commercial use): replace them before the game is published ----
  // The steady part of the sizzle: a breath of it while the beam is on, more with more ash under it, lower in deep ash
  sizzle(v, c = 0, deep = 0) { const L = this.loops?.tmp_el_sizzle_loop; if (!L || (!v && !this.szOn)) return; this.szOn = !!v; const t = this.ctx.currentTime; L.g.gain.setTargetAtTime(v ? this.SIZZLE * (.2 + .8 * c) : 0, t, v ? .07 : .05); if (v) L.s.playbackRate.setTargetAtTime(1 - .2 * deep, t, .15); },
  // one of them once, from second `at` of the file; `gap` keeps many at once from piling up
  once(k, v, rate = 1, at = 0, gap = .3) { const b = this.buf[k], c = this.ctx; if (!c || !b) return; const t = c.currentTime; this.lastAt ||= {}; if (t - (this.lastAt[k] ?? -9) < gap) return; this.lastAt[k] = t; const s = c.createBufferSource(), g = c.createGain(); s.buffer = b; s.playbackRate.value = rate; g.gain.setValueAtTime(at ? 0 : v, t); if (at) g.gain.linearRampToValueAtTime(v, t + .15); s.connect(g); g.connect(this.out); s.start(t, at); },
  // The spike in the sizzle: the beam meets something special
  hit(k = 1) { this.once('tmp_el_sizzle_hit', .6 * k, rnd(.94, 1.06)); },
  // Ash sliding off a roof, set so that the loudest moment of the recording falls when the ash lands, `land` seconds from now
  ashSlide(land) { this.once('tmp_el_ash_slide', .5, 1, Math.max(0, 1.45 - land), .5); },
  // A lantern catches; a window is the same flame, smaller and higher
  lantern(win) { this.once('tmp_el_lantern', win ? .3 : .7, win ? rnd(1.18, 1.36) : rnd(.96, 1.04), 0, win ? .1 : .2); },
  // FULL ENERGY (Raphael, 2026-12-27: "a sound that loops and triggers when Gogo is at full energy"): his magic glow recording, the same
  // note as the music. v: 0 off .. 1; breath: 0..1, in time with the gold target. It fades in after the power charge and stops on the cast (charge.js).
  FULL: 1.05,
  full(v, breath = 0) { const L = this.loops?.c_full_loop; if (!L || (!v && !this.fuOn)) return; this.fuOn = v > 0; L.g.gain.setTargetAtTime(this.FULL * v * v * (.72 + .28 * breath), this.ctx.currentTime, .04); },
  // The crystal that turns: stone sliding on stone. v = how fast it turns, 0..1; up = 0..1, how far out it is (a little higher)
  // big = the crystal at the gate: slower, heavier stone.
  grind(v, up = 0, big = false) { const L = this.loops?.stone_loop; if (!L || (!v && !this.grOn)) return; this.grOn = v > 0; const t = this.ctx.currentTime; L.g.gain.setTargetAtTime(v ? this.STONE * (.4 + .6 * Math.sqrt(v)) : 0, t, .06); if (v) L.s.playbackRate.setTargetAtTime((.8 + .25 * v + .2 * up) * (big ? .78 : 1), t, .1); },
  f(i) { return this.scale[((i % 5) + 5) % 5] * Math.pow(2, Math.floor(i / 5) + 1); },
  env(vol, a, d, rev = .4) { const c = this.ctx, g = c.createGain(), t = c.currentTime + this.at; g.gain.setValueAtTime(.0001, t); g.gain.exponentialRampToValueAtTime(Math.max(vol, .0002), t + a); g.gain.exponentialRampToValueAtTime(.0001, t + a + d); g.connect(this.out); if (rev) { const r = c.createGain(); r.gain.value = rev; g.connect(r); r.connect(this.rev); } return g; },
  osc(type, f, to, vol, a, d, rev) { if (!this.ctx) return; const c = this.ctx, o = c.createOscillator(), t = c.currentTime + this.at; o.type = type; o.frequency.setValueAtTime(f, t); if (to) o.frequency.exponentialRampToValueAtTime(to, t + a + d); o.connect(this.env(vol, a, d, rev)); o.start(t); o.stop(t + a + d + .05); },
  nz(type, f, to, q, vol, a, d, rev) { if (!this.ctx) return; const c = this.ctx, s = c.createBufferSource(), b = c.createBiquadFilter(), t = c.currentTime + this.at; s.buffer = this.noise; b.type = type; b.Q.value = q; b.frequency.setValueAtTime(f, t); if (to) b.frequency.exponentialRampToValueAtTime(to, t + a + d); s.connect(b); b.connect(this.env(vol, a, d, rev)); s.start(t, Math.random()); s.stop(t + a + d + .05); },
  later(s, fn) { if (!this.ctx) return; this.at = s; fn(); this.at = 0; },
  pluck(i, v = .3) { const f = this.f(i); this.osc('triangle', f, 0, v, .004, .7, .5); this.osc('sine', f * 2, 0, v * .5, .003, .35, .5); this.osc('sine', f * 3.01, 0, v * .14, .002, .12, .2); },
  bell(i, v = .2) { const f = this.f(i); this.osc('sine', f, 0, v, .004, 1.6, .8); this.osc('sine', f * 2.76, 0, v * .35, .003, .8, .8); this.osc('sine', f * 5.4, 0, v * .12, .002, .3, .5); },
  chord(a, v = .16, gap = .06) { a.forEach((n, k) => this.later(k * gap, () => this.bell(n, v))); },
  thump(v = .7) { this.osc('sine', 150, 42, v, .003, .28, .1); this.nz('lowpass', 900, 120, .6, v * .5, .002, .12, .1); },
  boom(v = 1) { this.osc('sine', 110, 24, v, .004, 1.3, .3); this.nz('lowpass', 1800, 60, .5, v * .8, .004, 1.1, .5); this.osc('triangle', 60, 30, v * .5, .01, 1.6, .2); },
  snap(v = .5) { this.nz('highpass', 2500, 5000, .7, v, .001, .07, .4); this.osc('square', 900, 180, v * .22, .001, .06, .2); },
  whoosh(v = .3, d = .35) { this.nz('bandpass', 400, 2600, 1.2, v, d * .45, d * .6, .3); },
  puff(v = .3) { this.nz('lowpass', 1400, 200, .4, v, .01, .3, .2); },
  glass(v = .3) { this.nz('highpass', 5000, 7000, 1, v * .6, .001, .16, .5); for (let k = 0; k < 5; k++) this.later(k * .035, () => this.osc('sine', rnd(2200, 5200), 0, v * .2, .001, .22, .6)); },
  fizzle(v = .25) { this.osc('sawtooth', 420, 90, v * .4, .01, .35, .2); this.nz('bandpass', 1800, 300, 2, v, .01, .4, .2); },
  tension(v, base = 0) { return; if (!this.ctx) return; const t = this.ctx.currentTime, f = this.f(5 + base) * (1 + v * .5); this.h1.frequency.setTargetAtTime(f, t, .04); this.h2.frequency.setTargetAtTime(f * 1.5, t, .04); this.humF.frequency.setTargetAtTime(240 + v * v * 2600, t, .05); this.humG.gain.setTargetAtTime(v <= 0 ? 0 : .03 + v * .08, t, v <= 0 ? .03 : .06); },
  toggle() { this.on = !this.on; if (this.out) this.out.gain.value = this.on ? .85 : 0; return this.on; }
};
// In the app, Android's WebView has no vibration: AshActivity gives the page its own (window.GogoHaptic).
const buzz = ms => { try { if (!G.touched || G.still) return; if (window.GogoHaptic) GogoHaptic.buzz(String([].concat(ms))); else if (navigator.vibrate) navigator.vibrate(ms); } catch (e) { } };
