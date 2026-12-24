'use strict';
/**
 * Sound. Short effects are decoded once and played through WebAudio; the music and the place's ambience stream from
 * <audio> elements (decoding a whole song would take tens of MB). The chimes of the loops, the critters' squeaks and
 * the hum of the line are made on the fly, so each circle can ring one note higher than the last.
 */
const A = (() => {
  let ac = null, master = null, sfxBus = null;
  const buf = {};
  let vol = { music: 1, sound: 1 };
  let music = null, amb = null;
  let hum = null;
  // A pentatonic scale (C D E G A), two octaves and a bit: the chimes climb it as circles chain.
  const SCALE = [0, 2, 4, 7, 9, 12, 14, 16, 19, 21, 24, 26, 28];

  function ctx() {
    if (ac) return ac;
    try {
      ac = new (window.AudioContext || window.webkitAudioContext)();
      master = ac.createGain(); master.gain.value = 1; master.connect(ac.destination);
      sfxBus = ac.createGain(); sfxBus.gain.value = vol.sound; sfxBus.connect(master);
    } catch (e) { ac = null; }
    return ac;
  }

  async function load(name, url) {
    const c = ctx(); if (!c) return;
    try {
      const r = await fetch(url);
      if (!r.ok) return;
      const data = await r.arrayBuffer();
      buf[name] = await new Promise((ok, no) => c.decodeAudioData(data, ok, no));
    } catch (e) { /* a missing sound never stops the game */ }
  }

  function play(name, v = 1, rate = 1, delay = 0) {
    const c = ctx(); const b = buf[name]; if (!c || !b) return;
    const s = c.createBufferSource(); s.buffer = b; s.playbackRate.value = rate;
    const g = c.createGain(); g.gain.value = v;
    s.connect(g); g.connect(sfxBus); s.start(c.currentTime + delay);
  }

  /** A looping sound (the pencil scratch while a line types itself, as in the prologue): starts at a random point. */
  function loop(name, v = 0.21, fade = 0.06) {
    const c = ctx(); const b = buf[name]; if (!c || !b) return null;
    const s = c.createBufferSource(); s.buffer = b; s.loop = true;
    const g = c.createGain();
    g.gain.setValueAtTime(0.0001, c.currentTime); g.gain.linearRampToValueAtTime(v, c.currentTime + fade);
    s.connect(g); g.connect(sfxBus); s.start(c.currentTime, Math.random() * b.duration);
    return { s, g };
  }
  function stopLoop(h, fade = 0.09) {
    if (!h || !ac) return;
    const now = ac.currentTime;
    h.g.gain.cancelScheduledValues(now); h.g.gain.setValueAtTime(h.g.gain.value, now); h.g.gain.linearRampToValueAtTime(0.0001, now + fade);
    try { h.s.stop(now + fade + 0.02); } catch (e) { /* already stopped */ }
  }

  /** A soft bell: a sine with a quiet overtone and a long tail. */
  function bell(freq, v, t0 = 0, len = 1.4) {
    const c = ctx(); if (!c) return;
    const now = c.currentTime + t0;
    const g = c.createGain();
    g.gain.setValueAtTime(0.0001, now);
    g.gain.exponentialRampToValueAtTime(v, now + 0.008);
    g.gain.exponentialRampToValueAtTime(0.0001, now + len);
    g.connect(sfxBus);
    const o1 = c.createOscillator(); o1.type = 'sine'; o1.frequency.value = freq; o1.connect(g);
    const g2 = c.createGain(); g2.gain.value = 0.22; g2.connect(g);
    const o2 = c.createOscillator(); o2.type = 'sine'; o2.frequency.value = freq * 2.01; o2.connect(g2);
    const g3 = c.createGain(); g3.gain.value = 0.08; g3.connect(g);
    const o3 = c.createOscillator(); o3.type = 'triangle'; o3.frequency.value = freq * 3.98; o3.connect(g3);
    for (const o of [o1, o2, o3]) { o.start(now); o.stop(now + len + 0.05); }
  }
  const note = (step) => 523.25 * Math.pow(2, SCALE[Math.max(0, Math.min(SCALE.length - 1, step))] / 12);

  function noise(len) {
    const c = ctx(); if (!c) return null;
    const b = c.createBuffer(1, Math.floor(c.sampleRate * len), c.sampleRate);
    const d = b.getChannelData(0);
    for (let i = 0; i < d.length; i++) d[i] = Math.random() * 2 - 1;
    return b;
  }
  let noiseBuf = null;

  function burst(kind, v) {
    const c = ctx(); if (!c) return;
    noiseBuf = noiseBuf || noise(1.0);
    const s = c.createBufferSource(); s.buffer = noiseBuf;
    const f = c.createBiquadFilter();
    const g = c.createGain();
    const now = c.currentTime;
    if (kind === 'rustle') {
      f.type = 'bandpass'; f.frequency.value = 2600; f.Q.value = 0.8;
      g.gain.setValueAtTime(0.0001, now);
      for (let i = 0; i < 5; i++) { g.gain.linearRampToValueAtTime(v * (1 - i * 0.15), now + i * 0.07 + 0.02); g.gain.linearRampToValueAtTime(v * 0.15, now + i * 0.07 + 0.06); }
      g.gain.linearRampToValueAtTime(0.0001, now + 0.45);
      s.start(now, Math.random() * 0.4, 0.5);
    } else { // fizz: the line breaking
      f.type = 'highpass'; f.frequency.setValueAtTime(5200, now); f.frequency.exponentialRampToValueAtTime(900, now + 0.3);
      g.gain.setValueAtTime(v, now); g.gain.exponentialRampToValueAtTime(0.0001, now + 0.32);
      s.start(now, Math.random() * 0.5, 0.34);
    }
    s.connect(f); f.connect(g); g.connect(sfxBus);
  }

  /** A little critter "eep": a quick rising chirp. */
  function squeak(v = 0.18, pitch = 1) {
    const c = ctx(); if (!c) return;
    const now = c.currentTime;
    const o = c.createOscillator(); o.type = 'sine';
    o.frequency.setValueAtTime(820 * pitch, now);
    o.frequency.exponentialRampToValueAtTime(1750 * pitch, now + 0.07);
    o.frequency.exponentialRampToValueAtTime(1300 * pitch, now + 0.13);
    const g = c.createGain();
    g.gain.setValueAtTime(0.0001, now); g.gain.exponentialRampToValueAtTime(v, now + 0.012);
    g.gain.exponentialRampToValueAtTime(0.0001, now + 0.16);
    o.connect(g); g.connect(sfxBus); o.start(now); o.stop(now + 0.18);
  }

  /** A soft "pop" (a pip filling). */
  function pop(v = 0.2, pitch = 1) {
    const c = ctx(); if (!c) return;
    const now = c.currentTime;
    const o = c.createOscillator(); o.type = 'sine';
    o.frequency.setValueAtTime(380 * pitch, now); o.frequency.exponentialRampToValueAtTime(980 * pitch, now + 0.05);
    const g = c.createGain(); g.gain.setValueAtTime(v, now); g.gain.exponentialRampToValueAtTime(0.0001, now + 0.12);
    o.connect(g); g.connect(sfxBus); o.start(now); o.stop(now + 0.14);
  }

  /** The line's hum while it is drawn: two soft detuned tones, louder when the finger moves faster. */
  function humStart() {
    const c = ctx(); if (!c || hum) return;
    const g = c.createGain(); g.gain.value = 0.0001; g.connect(sfxBus);
    const f = c.createBiquadFilter(); f.type = 'lowpass'; f.frequency.value = 900; f.connect(g);
    const o1 = c.createOscillator(); o1.type = 'triangle'; o1.frequency.value = 196; o1.connect(f);
    const o2 = c.createOscillator(); o2.type = 'sine'; o2.frequency.value = 293.7; o2.detune.value = 7; o2.connect(f);
    o1.start(); o2.start();
    hum = { g, f, o1, o2 };
  }
  /** near (0 to 1): how close the loop is to closing. The hum rises a little as it gets there. */
  function humSet(speed, charged, near = 0) {
    if (!hum || !ac) return;
    const k = Math.min(1, speed), up = 1 + 0.12 * Math.min(1, near);
    hum.g.gain.setTargetAtTime(0.012 + 0.05 * k + 0.02 * near, ac.currentTime, 0.06);
    hum.f.frequency.setTargetAtTime(600 + 1500 * k + (charged ? 900 : 0) + 500 * near, ac.currentTime, 0.08);
    hum.o1.frequency.setTargetAtTime(196 * up, ac.currentTime, 0.1);
    hum.o2.frequency.setTargetAtTime((charged ? 392 : 293.7) * up, ac.currentTime, 0.1);
  }
  function humStop() {
    if (!hum || !ac) return;
    const h = hum; hum = null;
    h.g.gain.setTargetAtTime(0.0001, ac.currentTime, 0.05);
    setTimeout(() => { try { h.o1.stop(); h.o2.stop(); } catch (e) { } }, 300);
  }

  /**
   * Music and ambience stream from an <audio> element. If the element can't play (an error, or nothing after 4 s), the
   * file is decoded and looped through WebAudio instead, so the town is never silent.
   */
  function stream(url, loop, v) {
    const el = {
      target: v, cur: 0, a: null, g: null, src: null, paused: false,
      set(x) { if (this.a) this.a.volume = x; if (this.g) this.g.gain.value = x; },
    };
    const a = new Audio(); a.loop = loop; a.volume = 0; a.preload = 'auto';
    let ok = false;
    a.addEventListener('playing', () => { ok = true; }, { once: true });
    const fallback = () => {
      if (ok || el.g || el.a !== a) return;
      try { a.pause(); a.removeAttribute('src'); a.load(); } catch (e) { /* gone already */ }
      el.a = null;
      decodeLoop(url, loop, el);
    };
    a.addEventListener('error', fallback, { once: true });
    setTimeout(fallback, 4000);
    a.src = url;
    a.play().catch(() => { });
    el.a = a;
    return el;
  }
  async function decodeLoop(url, loop, el) {
    const c = ctx(); if (!c) return;
    try {
      const r = await fetch(url);
      if (!r.ok) return;
      const data = await r.arrayBuffer();
      const b = await new Promise((ok, no) => c.decodeAudioData(data, ok, no));
      const s = c.createBufferSource(); s.buffer = b; s.loop = loop;
      const g = c.createGain(); g.gain.value = el.cur;
      s.connect(g); g.connect(master); s.start();
      el.g = g; el.src = s;
    } catch (e) { /* a missing sound never stops the game */ }
  }

  return {
    init(c) { vol.music = c.music ?? 1; vol.sound = c.sound ?? 1; },
    load,
    resume() { const c = ctx(); if (c && c.state === 'suspended') c.resume(); for (const s of [music, amb]) if (s && s.a && s.a.paused) s.a.play().catch(() => { }); },
    play, loop, stopLoop,
    chime(step, v = 0.16) { bell(note(step), v * 1.0, 0, 1.5); },
    chord(base = 0, v = 0.14) { [0, 2, 4, 5].forEach((k, i) => bell(note(base + k), v, i * 0.075, 1.8)); },
    sparkle(v = 0.06) { for (let i = 0; i < 3; i++) bell(note(8 + i * 2) * 2, v, i * 0.05, 0.6); },
    squeak, pop,
    rustle: (v = 0.22) => burst('rustle', v),
    fizz: (v = 0.2) => burst('fizz', v),
    humStart, humSet, humStop,
    music(url, v) { if (!music) { music = stream(url, true, v * vol.music); music.base = v * vol.music; } },
    ambience(url, v) { if (!amb) amb = stream(url, true, v * vol.sound); },
    /** Volumes glide toward their targets; the page calls this every frame. */
    tick(dt) {
      for (const s of [music, amb]) {
        if (!s) continue;
        s.cur += (s.target - s.cur) * Math.min(1, dt * 1.5);
        s.set(Math.max(0, Math.min(1, s.cur)));
      }
    },
    duck(on) { if (music) music.target = (on ? 0.4 : 1) * music.base; },
    fadeAll() { for (const s of [music, amb]) if (s) s.target = 0; },
    pauseAll() { for (const s of [music, amb]) if (s && s.a) s.a.pause(); if (ac) ac.suspend(); },
    resumeAll() { for (const s of [music, amb]) if (s && s.a) s.a.play().catch(() => { }); if (ac) ac.resume(); },
  };
})();
