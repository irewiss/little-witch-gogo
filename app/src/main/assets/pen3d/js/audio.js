// Sound: only recorded files that are already in the game (no sound is made in code).
// Each one-shot is levelled to about the same loudness (measured LUFS below), then scaled by the caller.
import { clamp } from './util.js';

const LUFS = {
  sfx_click: -16, sfx_tap: -16, sfx_whoosh: -17.9, sfx_found: -18.4, sfx_make: -17.7, sfx_wake: -20.6, sfx_spell: -19.2, sfx_creak: -22.4, sfx_page1: -24.7,
  kds_clap: -19.3, kds_elem: -11.1, kds_charge_loop: -11.5, kds_charge_fast: -16.2, kds_shield_cast: -10.4, kds_ice: -14.9, kds_shatter: -12.4, kds_cast: -12.8,
  kds_dissipate: -27.1, kds_roof_collapse: -16.9, kds_blow: -11.5, kds_whoosh_hit: -11.4, kds_lightning: -11.1, kds_suck: -7.3,
  pro_sfx_flap: -28.8, pro_sfx_stairs: -25.3, pro_sfx_breath: -40, pro_sfx_hiss: -16.6, pro_sfx_shutter: -30.7, pro_sfx_door: -16, pro_sfx_glass: -10.6,
  pro_sfx_eruption: -14.9, pro_sfx_paper_grab: -28, pro_sfx_glow_swell: -22.3, pro_sfx_glow_tap: -25.2, beam_bowl_c: -39.6,
  pro_amb_fire: -30, music_witch_lullaby: -14.9, kds_mus_battle: -13.5, amb_sky: -26.8, wind: -18.6,
  crowd_loop: -14.4, crowd_cheer: -10.8, // Raphael's stadium recording (2026-12-26), its first 21 s
};
const LOOPS = ['music_witch_lullaby', 'kds_mus_battle', 'amb_sky', 'wind', 'kds_charge_loop', 'pro_amb_fire', 'crowd_loop'];
// The .mp3 of this loop carries .25 s of itself at both ends, so the silence an mp3 adds is never heard (the app's .ogg is exact).
const PAD = { crowd_loop: 18.9 };
export const FILES = Object.keys(LUFS);
// Inside the app (index.html?app) the page reads the game's own sound files: .ogg from the APK, served under the same names.
const APP = /[?&]app\b/.test(location.search), MP3_IN_APP = ['beam_bowl_c', 'wind'];
const src = k => 'snd/' + k + (APP && !MP3_IN_APP.includes(k) ? '.ogg' : '.mp3');
const norm = k => clamp(Math.pow(10, (-16 - (LUFS[k] ?? -16)) / 20), .2, 5);

export const AU = {
  ctx: null, raw: {}, buf: {}, loops: {}, last: {}, mute: false,
  want: {},
  // small sounds first (the page waits for them); the long music files keep loading in the background
  async preload(onp) {
    let n = 0; const small = FILES.filter(k => !LOOPS.includes(k));
    this.bigP = Promise.all(LOOPS.map(async k => { try { const r = await fetch(src(k)); this.raw[k] = await r.arrayBuffer(); if (this.ctx) await this.decode(k); } catch (e) { } }));
    await Promise.all(small.map(async k => { try { const r = await fetch(src(k)); this.raw[k] = await r.arrayBuffer(); } catch (e) { } onp && onp(++n / small.length); }));
  },
  async decode(k) {
    const ab = this.raw[k]; if (!ab || this.buf[k]) return; delete this.raw[k];
    try { this.buf[k] = await this.ctx.decodeAudioData(ab); } catch (e) { return; }
    if (LOOPS.includes(k) && !this.loops[k]) { this.loop(k, 0); if (this.want[k]) this.vol(k, this.want[k], 1.5); }
  },
  async start() {
    if (this.ctx) { if (this.ctx.state !== 'running') this.ctx.resume(); return; }
    try {
      const c = this.ctx = new (window.AudioContext || window.webkitAudioContext)();
      this.out = c.createGain(); this.out.gain.value = this.mute ? 0 : .9;
      const comp = c.createDynamicsCompressor(); comp.threshold.value = -12; comp.ratio.value = 5; this.out.connect(comp); comp.connect(c.destination);
      await Promise.all(Object.keys(this.raw).map(k => this.decode(k)));
      this.vol('music_witch_lullaby', .26, 2); this.vol('amb_sky', .5, 2); this.vol('wind', .12, 2);
    } catch (e) { console.warn(e); this.ctx = null; }
  },
  loop(k, v) {
    const b = this.buf[k]; if (!b) return;
    const s = this.ctx.createBufferSource(), g = this.ctx.createGain(); s.buffer = b; s.loop = true; g.gain.value = v * norm(k); if (PAD[k] && !APP) { s.loopStart = .25; s.loopEnd = .25 + PAD[k]; }
    s.connect(g); g.connect(this.out); s.start(0, PAD[k] && !APP ? .25 : 0); this.loops[k] = { g, s };
  },
  vol(k, v, tc = .6) { this.want[k] = v; const l = this.loops[k]; if (l && this.ctx) l.g.gain.setTargetAtTime(v * norm(k), this.ctx.currentTime, tc); },
  // restart a loop from its beginning (the battle song starts from bar one at every bell)
  restart(k, v, tc = .3) {
    const l = this.loops[k]; if (!l || !this.ctx) { this.want[k] = v; return; } try { l.s.stop(); } catch (e) { }
    const s = this.ctx.createBufferSource(); s.buffer = this.buf[k]; s.loop = true; s.connect(l.g); l.g.gain.cancelScheduledValues(this.ctx.currentTime);
    l.g.gain.setValueAtTime(0, this.ctx.currentTime); s.start(); l.s = s; this.vol(k, v, tc);
  },
  // a one-shot. gap = minimum time between two of the same, so a pile-up of hits doesn't stack ten copies.
  play(k, v = .6, rate = 1, delay = 0, gap = .05, from = 0, len) {
    const b = this.buf[k]; if (!this.ctx || !b) return null;
    const now = this.ctx.currentTime; if (gap && this.last[k] && now + delay - this.last[k] < gap) return null; this.last[k] = now + delay;
    const s = this.ctx.createBufferSource(), g = this.ctx.createGain(); s.buffer = b; s.playbackRate.value = rate; g.gain.value = v * norm(k);
    s.connect(g); g.connect(this.out);
    if (len) { const end = now + delay + len / rate; g.gain.setValueAtTime(v * norm(k), end - .12); g.gain.linearRampToValueAtTime(0, end); s.start(now + delay, from, len + .05); }
    else s.start(now + delay, from);
    return { s, g };
  },
  // a sound that fades in (never start a sound hard after silence)
  swell(k, v, s = .4, rate = 1) { const h = this.play(k, 0, rate, 0, .05); if (h) { h.g.gain.setValueAtTime(0, this.ctx.currentTime); h.g.gain.linearRampToValueAtTime(v * norm(k), this.ctx.currentTime + s); } return h; },
  stop(h, s = .2) { if (!h || !this.ctx) return; try { h.g.gain.setTargetAtTime(0, this.ctx.currentTime, s / 3); h.s.stop(this.ctx.currentTime + s + .1); } catch (e) { } },
  // the app pauses the page when it goes to the background: the sound stops with it
  pause(on) { if (!this.ctx) return; try { on ? this.ctx.suspend() : this.ctx.resume(); } catch (e) { } },
  setMute(m) { this.mute = m; if (this.out) this.out.gain.setTargetAtTime(m ? 0 : .9, this.ctx.currentTime, .05); },
  // the ring bell: the struck singing bowl from Gogo's beam
  bell(n = 1) { for (let i = 0; i < n; i++) this.play('beam_bowl_c', .9, 1.5, i * .22, 0, 0, 1.3); },
  hit(big = 0) { // a body landing on a body
    const r = .92 + Math.random() * .16;
    this.play('kds_blow', .5 + big * .3, r, 0, .06);
    if (big > .4) this.play('kds_whoosh_hit', .35 * big, r, 0, .1);
  },
  thud(v = .35) { this.play('pro_sfx_shutter', v * 1.6, .9 + Math.random() * .25, 0, .07, 0, .5); },
  whoosh(v = .4) { this.play('sfx_whoosh', v, .9 + Math.random() * .3, 0, .08); },
  clap(n = 3) { for (let i = 0; i < n; i++) this.play('kds_clap', .16 + Math.random() * .12, .85 + Math.random() * .35, Math.random() * .6, 0); },
  // the stadium roars: its swell, from just before the peak, faded in so it never starts hard
  cheer(v = .3) { const h = this.play('crowd_cheer', 0, 1, 0, 2.5, .7); if (h) { const t = this.ctx.currentTime; h.g.gain.setValueAtTime(0, t); h.g.gain.linearRampToValueAtTime(v * norm('crowd_cheer'), t + .22); } },
  crunch() { this.play('pro_sfx_paper_grab', .5, 1.2 + Math.random() * .3, 0, .09, 0, .5); },
};
// The app's WebView has no navigator.vibrate: it lends a small bridge instead.
export function buzz(ms) { try { if (window.GogoHaptic) GogoHaptic.buzz(String(ms)); else if (navigator.vibrate) navigator.vibrate(ms); } catch (e) { } }
