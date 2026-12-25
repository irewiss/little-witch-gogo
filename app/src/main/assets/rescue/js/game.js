'use strict';
/**
 * CRITTER RESCUE (2026-12-24): frightened critters hide in every town after Kamon. The player draws loops of Gogo's
 * green ley light around them; each closed loop calms the critters inside by one step (two steps each when two or more
 * are inside). A calm critter hops into Gogo's magic chest. No timer, no losing, a free hint.
 *
 * Coordinates are CSS pixels of the screen; sizes are fractions of the screen height H, so the game looks the same on
 * every phone. The simulation runs on its own clock (T, seconds), stepped by the page's frame loop or by a test.
 */
const G = (() => {
  // ------------------------------------------------------------------ state
  let cv, x, W = 0, H = 0, DPR = 1;
  let cfg = null, rounds = [], ri = 0, spec = null;
  let T = 0;
  let mode = 'load'; // load | enter | talk | play | cleared | card | results
  let modeT = 0;
  const art = { critter: {}, gogo: {}, chest: {}, props: [], item: {} };
  let bg = null, dark = null, dk = null, D = null;
  let floor = null;
  const zones = [];
  let critters = [], bushes = [], shards = [], springs = [];
  let fx = [], flashes = [], floats = [], ambient = [];
  const line = { pts: [], len: 0, charged: false, max: 0, stun: 0, fade: [], alive: false };
  // A loop that is about to close: where it will close (it glows) and how close the finger is (0 to 1).
  const near = { k: 0, x: 0, y: 0 };
  const ptr = { down: false, id: null, x: 0, y: 0, sx: 0, sy: 0, t0: 0, moved: false, speed: 0, lx: 0, ly: 0, lt: 0 };
  const gogo = { clip: null, i: 0, ft: 0, x: 0, y: 0, h: 0, casting: false, glow: 0 };
  const chest = { x: 0, y: 0, w: 0, h: 0, state: 'open', t: 0, glow: 0, bump: 0 };
  const wind = { x: 0, dir: 1 };
  let progressT = 0, combo = 0, comboT = -9, shake = 0, lastBarkT = -9;
  let rescued = [], found = {}, guideOn = false, guideT = 0, firstPipDone = false, firstCalmDone = false;
  let hint = null, autoHints = 0, promptShownFor = null;
  let seen = new Set();
  // Delays run on the game's own clock, so a test that steps the clock sees the same sequence as a player.
  let timers = [];
  const later = (sec, f) => timers.push({ t: T + sec, f });
  // What happened lately (for tests).
  const events = [];
  const ev = (s) => { events.push(`${T.toFixed(2)} ${s}`); if (events.length > 40) events.shift(); };
  const S = () => H; // the size unit

  // ------------------------------------------------------------------ helpers
  const rnd = Math.random;
  const pick = (a) => a[Math.floor(rnd() * a.length)];
  const nameOf = (sp) => (cfg.residents.find((r) => r.id === sp) || {}).name || sp.replace(/_/g, ' ');
  const resident = (sp) => cfg.residents.find((r) => r.id === sp) || { id: sp, frames: ['idle_01'] };

  function bark(text, pri = 1) {
    if (!text) return;
    if (pri < 2 && T - lastBarkT < 1.1) return;
    lastBarkT = T;
    UI.bark(text);
  }

  // ------------------------------------------------------------------ boot
  async function start(config, canvasEl) {
    cfg = config;
    seen = new Set(cfg.seen || []);
    cv = canvasEl; x = cv.getContext('2d');
    rounds = LV.build(cfg);
    ri = U.clamp(cfg.round | 0, 0, rounds.length - 1);
    measure();
    D = GFX.dots();
    await loadArt();
    layout(true);
    window.addEventListener('resize', () => layout(false));
    bindInput();
    beginRound(ri, true);
  }

  function measure() {
    W = window.innerWidth; H = window.innerHeight;
    DPR = Math.min(window.devicePixelRatio || 1, 2);
    cv.width = Math.round(W * DPR); cv.height = Math.round(H * DPR);
    cv.style.width = W + 'px'; cv.style.height = H + 'px';
  }

  async function loadArt() {
    const P = cfg.place;
    const tiles = await Promise.all(P.tiles.map((t) => GFX.img(t)));
    art.tiles = tiles.filter(Boolean);
    // Every species of every round.
    const sps = new Set();
    rounds.forEach((r) => r.critters.forEach((c) => sps.add(c.sp)));
    await Promise.all([...sps].map(async (sp) => {
      const res = resident(sp);
      const base = await GFX.img(`critters/${sp}/idle_01.webp`);
      if (!base) return;
      const t = GFX.trim(base);
      const happyNames = (res.frames || []).filter((f) => f !== 'idle_01');
      const happy = [];
      for (const f of happyNames) {
        const im = await GFX.img(`critters/${sp}/${f}.webp`);
        if (im) {
          // Each frame keeps its own opaque box (a happy pose can reach past idle_01's box: cropping it to that box cut
          // ears, tails and feet off). The frames share one canvas, so the box's offset from idle_01's box lines them up.
          const f2 = GFX.trim(im);
          happy.push({ c: f2.c, dx: f2.box[0] - t.box[0], dy: f2.box[1] - t.box[1], w: f2.w, h: f2.h });
        }
      }
      art.critter[sp] = {
        c: t.c, w: t.w, h: t.h, happy, fear: GFX.recolour(t.c, 'fear'), dust: GFX.recolour(t.c, 'dust'),
        white: GFX.recolour(t.c, 'white'), info: species(sp),
      };
    }));
    const clip = async (name, folder, n) => {
      const frames = await Promise.all(Array.from({ length: n }, (_, i) => GFX.img(`gogo/${folder}/${String(i + 1).padStart(2, '0')}.webp`)));
      art.gogo[name] = frames;
    };
    await Promise.all([
      clip('idle', 'idle', 8), clip('cast', 'cast_spell', 7), clip('cheer', 'cheer', 7), clip('wave', 'wave', 8),
      clip('tap', 'tap', 8), clip('magnify', 'magnify', 7), clip('look', 'look_around', 7),
    ]);
    for (const k of ['open', 'half', 'closed']) art.chest[k] = await GFX.img(`chest/chest_${k}.webp`);
    art.chest.glow = await GFX.img('chest/chest_glow.webp');
    art.props = (await Promise.all(['flower_patch', 'log_tunnel', 'mushroom_stool'].map((p) => GFX.img(`pen/${p}.webp`)))).filter(Boolean);
    art.shard = await GFX.img('drawable/item_dull_shard.webp');
    for (const m of cfg.materials || []) art.item[m.id] = await GFX.img(`drawable/${m.icon}.webp`);
  }

  // ------------------------------------------------------------------ layout
  function layout(first) {
    const oW = W, oH = H;
    measure();
    const P = cfg.place;
    const pw = P.w, ph = P.h;
    const s = Math.max(W / pw, H / ph);
    let ox = W * 0.5 - P.cx * s, oy = H * 0.64 - P.cy * s;
    ox = U.clamp(ox, W - pw * s, 0); oy = U.clamp(oy, H - ph * s, 0);
    // The painting, drawn once at screen size, a little darker at the top and the bottom for the text.
    bg = GFX.canvas(W * DPR, H * DPR);
    const b = bg.getContext('2d');
    b.setTransform(DPR, 0, 0, DPR, 0, 0);
    b.imageSmoothingQuality = 'high';
    if (art.tiles.length) {
      const tw = pw / art.tiles.length;
      art.tiles.forEach((im, i) => b.drawImage(im, ox + i * tw * s, oy, tw * s + 1, ph * s));
    } else { b.fillStyle = '#2a1638'; b.fillRect(0, 0, W, H); }
    let g = b.createLinearGradient(0, 0, 0, H * 0.3);
    g.addColorStop(0, 'rgba(14,7,24,0.5)'); g.addColorStop(1, 'rgba(14,7,24,0)');
    b.fillStyle = g; b.fillRect(0, 0, W, H * 0.3);
    g = b.createRadialGradient(W / 2, H * 0.62, H * 0.3, W / 2, H * 0.62, W * 0.75);
    g.addColorStop(0, 'rgba(0,0,0,0)'); g.addColorStop(1, 'rgba(10,4,20,0.42)');
    b.fillStyle = g; b.fillRect(0, 0, W, H);
    if (cfg.region === 'snow') { b.fillStyle = 'rgba(200,225,255,0.16)'; b.fillRect(0, 0, W, H); }

    const fcx = ox + P.cx * s, fcy = oy + P.cy * s;
    const rx = Math.max(P.rx * s * 1.45, W * 0.32), ry = Math.max(P.ry * s * 1.9, H * 0.2);
    floor = {
      cx: fcx, cy: fcy, rx, ry,
      top: Math.max(fcy - ry * 0.9, H * 0.42), bottom: Math.min(fcy + ry, H * 0.93),
      left: Math.max(fcx - rx, W * 0.05), right: Math.min(fcx + rx, W * 0.95),
    };
    gogo.h = H * 0.47; gogo.x = W * 0.075 + H * 0.07; gogo.y = H * 0.985;
    chest.w = H * 0.44; chest.h = chest.w * 956 / 1310;
    chest.x = W - W * 0.03 - chest.w / 2; chest.y = H * 0.985;
    chest.mx = chest.x - chest.w * 0.02; chest.my = chest.y - chest.h * 0.5;
    zones.length = 0;
    zones.push({ x0: gogo.x - H * 0.22, x1: gogo.x + H * 0.2, y0: gogo.y - gogo.h * 0.92, y1: H });
    zones.push({ x0: chest.x - chest.w * 0.62, x1: W, y0: chest.y - chest.h * 1.15, y1: H });
    line.max = H * 2.6;
    dark = GFX.canvas(W * DPR * 0.5, H * DPR * 0.5); dk = dark.getContext('2d');
    if (!first && oW && oH && (oW !== W || oH !== H)) {
      const kx = W / oW, ky = H / oH;
      for (const o of [...critters, ...bushes, ...shards, ...springs]) {
        o.x *= kx; o.y *= ky;
        if (o.tx !== undefined) { o.tx *= kx; o.ty *= ky; }
      }
    }
    makeAmbient();
  }

  /** Is a critter's foot point allowed here? */
  function free(px, py, pad = 0) {
    if (px < floor.left + pad || px > floor.right - pad || py < floor.top || py > floor.bottom) return false;
    if (U.ell(px, py, floor) > 1) return false;
    for (const z of zones) if (px > z.x0 - pad && px < z.x1 + pad && py > z.y0 - pad && py < z.y1) return false;
    return true;
  }
  /** Pulls a point back onto the floor. */
  function clampFloor(o) {
    for (let k = 0; k < 6 && !free(o.x, o.y, 4); k++) {
      o.x += (floor.cx - o.x) * 0.12; o.y += (floor.cy + floor.ry * 0.15 - o.y) * 0.12;
    }
  }

  // ------------------------------------------------------------------ critters
  function persp(y) { return U.lerp(0.84, 1.12, U.clamp(U.inv(floor.top, floor.bottom, y), 0, 1)); }

  function metrics(c) {
    const a = art.critter[c.sp];
    const base = H * 0.17 * c.scale * persp(c.y);
    const k = base / Math.sqrt(a.w * a.h);
    c.w = a.w * k; c.h = a.h * k;
    c.lift = c.state === 'air' ? c.air : c.state === 'jump' ? c.air : 0;
    c.bx = c.x; c.by = c.y - c.h * 0.48 - c.lift;
    c.r = 0.36 * Math.sqrt(c.w * c.h);
  }

  function newCritter(d, px, py) {
    const c = {
      sp: d.sp, need: d.need || 2, calm: 0, x: px, y: py, vx: 0, vy: 0, tx: px, ty: py, wait: 1 + rnd() * 2,
      scale: d.big ? 1.7 : d.baby ? 0.62 : 1, big: !!d.big, baby: !!d.baby,
      wander: (d.big ? 0.4 : d.baby ? 0.6 : 1) * (spec.wander || 0),
      shy: !!d.shy, hop: !!d.hop, dust: !!d.dust, pair: d.pair, hidden: !!d.hidden,
      state: 'idle', st: T, face: (species(d.sp).face || 1) * (rnd() < 0.5 ? -1 : 1), fear: 1,
      alarm: 0, mark: null, squash: 0, pipT: [], lineInside: false, air: 0, hopT: T + 1.5 + rnd() * 2,
      flash: 0, voice: resident(d.sp).say || null, glow: 0, phase: rnd() * 10,
    };
    c.home = { x: px, y: py };
    return c;
  }

  // ------------------------------------------------------------------ placing a round
  function place(rng) {
    const sep = (px, py, list, w = 1) => list.reduce((m, o) => Math.min(m, U.dist(px, py, o.x, o.y) / w), 1e9);
    const sample = (score, tries = 70, pad = H * 0.03) => {
      let best = null, bs = -1e9;
      for (let i = 0; i < tries; i++) {
        const px = U.lerp(floor.left, floor.right, rng()), py = U.lerp(floor.top + H * 0.04, floor.bottom, rng());
        if (!free(px, py, pad)) continue;
        const s = score(px, py) + rng() * 0.01;
        if (s > bs) { bs = s; best = { x: px, y: py }; }
      }
      return best || { x: floor.cx, y: floor.cy };
    };
    const placed = [];
    // Hiding spots first, spread out.
    for (let i = 0; i < spec.bushes; i++) {
      const p = sample((px, py) => sep(px, py, placed));
      const im = art.props[i % Math.max(1, art.props.length)];
      const bh = H * 0.15 * persp(p.y);
      const bw = im ? bh * im.width / im.height : bh * 1.3;
      bushes.push({ x: p.x, y: p.y, w: bw, h: bh, img: im, critter: null, shakeT: -9, eyeT: T + 1 + rng() * 2, item: null, flip: rng() < 0.5 });
      placed.push(bushes[bushes.length - 1]);
    }
    const ds = spec.critters;
    const visible = ds.filter((d) => !d.hidden);
    const hidden = ds.filter((d) => d.hidden);
    // Hidden critters go into random hiding spots; the empty ones may hold a little something.
    const spots = rng.shuffle(bushes.slice());
    hidden.forEach((d, i) => {
      const bsh = spots[i % spots.length];
      const c = newCritter(d, bsh.x, bsh.y + 2);
      c.state = 'hidden'; c.bush = bsh; bsh.critter = c;
      critters.push(c);
    });
    const mats = (cfg.materials || []).map((m) => m.id);
    let items = 0;
    for (const bsh of spots) if (!bsh.critter && mats.length && items < 2 && rng() < 0.7) { bsh.item = rng.pick(mats); items++; }

    const layout = spec.layout;
    const minSep = H * 0.2;
    if (layout === 'family') {
      const mom = visible.find((d) => d.big);
      const p = sample((px, py) => -U.dist(px, py, floor.cx, floor.cy + floor.ry * 0.1) / H + sep(px, py, placed) / H * 0.3, 90, H * 0.12);
      const m = newCritter(mom, p.x, p.y); critters.push(m); placed.push(m);
      visible.filter((d) => d.baby).forEach((d, i, arr) => {
        const a = Math.PI * (0.15 + 0.7 * (i + 0.5) / arr.length) * (i % 2 ? -1 : 1) + (i % 2 ? Math.PI : 0);
        let bx = p.x + Math.cos(a) * H * 0.21, by = p.y + Math.sin(a) * H * 0.07 + H * 0.02;
        const o = { x: bx, y: by }; clampFloor(o);
        const c = newCritter(d, o.x, o.y); c.mom = m; critters.push(c); placed.push(c);
      });
      visible.filter((d) => !d.big && !d.baby).forEach((d) => {
        const q = sample((px, py) => Math.min(sep(px, py, placed), minSep * 1.5));
        const c = newCritter(d, q.x, q.y); critters.push(c); placed.push(c);
      });
    } else if (layout === 'clusters') {
      // Two little groups, far apart: each pair side by side, close enough to share one circle.
      const centres = [];
      for (let k = 0; k < 2; k++) centres.push(sample((px, py) => Math.min(sep(px, py, [...placed, ...centres]), H * 0.55) / H - 0.35 * U.ell(px, py, floor), 90, H * 0.16));
      const byGroup = [[], []];
      visible.forEach((d, i) => byGroup[i % 2].push(d));
      byGroup.forEach((g, gi) => {
        const cc = centres[gi];
        const a = (rng() - 0.5) * 0.7;
        g.forEach((d, k) => {
          const side = g.length === 1 ? 0 : k === 0 ? -1 : 1;
          const o = { x: cc.x + side * Math.cos(a) * H * 0.085, y: cc.y + side * Math.sin(a) * H * 0.05 };
          clampFloor(o);
          const c = newCritter(d, o.x, o.y); critters.push(c); placed.push(c);
        });
      });
    } else {
      // Pairs sit side by side; everyone else spreads out.
      const done = new Set();
      visible.forEach((d) => {
        if (done.has(d)) return;
        if (d.pair !== undefined) {
          const mate = visible.find((e) => e !== d && e.pair === d.pair);
          const p = sample((px, py) => Math.min(sep(px, py, placed), minSep * 1.6) / H - 0.18 * U.ell(px, py, floor), 90, H * 0.12);
          const a = (rng() - 0.5) * 0.8;
          const dx = Math.cos(a) * H * 0.075, dy = Math.sin(a) * H * 0.04;
          const c1 = newCritter(d, p.x - dx, p.y - dy); critters.push(c1); placed.push(c1); done.add(d);
          if (mate) { const c2 = newCritter(mate, p.x + dx, p.y + dy); c2.lead = c1; c1.mate = c2; c2.mate = c1; critters.push(c2); placed.push(c2); done.add(mate); }
        } else {
          // Spread out, but not pushed into the far corners of the floor.
          const p = sample((px, py) => Math.min(sep(px, py, placed), minSep * 1.5) / H - 0.18 * U.ell(px, py, floor));
          const c = newCritter(d, p.x, p.y); critters.push(c); placed.push(c); done.add(d);
        }
      });
    }
    critters.forEach(metrics);
    // Red crystal shards: between the critters, never so close that a circle can't go round one.
    for (let i = 0; i < spec.shards; i++) {
      const p = sample((px, py) => {
        let s = 0;
        for (const c of critters) {
          if (c.state === 'hidden') continue;
          const d = U.dist(px, py, c.x, c.y - c.h * 0.4);
          if (d < c.r + H * 0.13) return -9;
          s += Math.exp(-Math.pow((d - H * 0.2) / (H * 0.1), 2));
        }
        for (const o of shards) if (U.dist(px, py, o.x, o.y) < H * 0.13) return -9;
        for (const o of bushes) if (U.dist(px, py, o.x, o.y) < H * 0.1) return -9;
        return s;
      }, 120, H * 0.06);
      shards.push({ x: p.x, y: p.y, h: H * 0.11 * persp(p.y), r: H * 0.034 * persp(p.y), flash: 0, tilt: (rng() - 0.5) * 0.5, phase: rng() * 6 });
    }
    // Green springs: near the dusty critters, a short walk away from them.
    for (let i = 0; i < spec.springs; i++) {
      const target = critters.find((c) => c.dust) || critters[0];
      const p = sample((px, py) => {
        const d = U.dist(px, py, target.x, target.y);
        for (const c of critters) if (U.dist(px, py, c.x, c.y) < H * 0.15) return -9;
        for (const o of shards) if (U.dist(px, py, o.x, o.y) < H * 0.1) return -9;
        // Keep it clear of the edges so a line can start well before it.
        if (py > floor.bottom - H * 0.07 || py < floor.top + H * 0.05) return -9;
        return -Math.abs(d - H * 0.26);
      }, 120, H * 0.06);
      springs.push({ x: p.x, y: p.y, r: H * 0.055, phase: rng() * 6 });
    }
  }

  // ------------------------------------------------------------------ rounds
  function beginRound(i, firstOfVisit) {
    ri = i; spec = rounds[i];
    critters = []; bushes = []; shards = []; springs = []; flashes = []; floats = []; hint = null;
    line.pts = []; line.len = 0; line.charged = false; line.alive = false;
    rescued = []; found = {}; combo = 0; autoHints = 0;
    const rng = U.rng((cfg.seed | 0) * 31 + i * 977 + 7);
    wind.dir = rng() < 0.5 ? -1 : 1;
    place(rng);
    UI.round(ri, rounds.length, critters.map((c) => ({ sp: c.sp, big: c.big, baby: c.baby })));
    // Round 1 of a visit: they are already here, shaking. Later rounds: they run in from the sides.
    if (!firstOfVisit) {
      for (const c of critters) {
        if (c.state === 'hidden') continue;
        c.state = 'enter'; c.st = T + rnd() * 0.35;
        c.ex = c.x < W / 2 ? -H * 0.15 : W + H * 0.15; c.ey = c.y + (rnd() - 0.5) * H * 0.1;
        c.face = c.ex < c.x ? 1 : -1;
      }
      if (chest.state === 'closed') { chest.state = 'opening'; chest.t = T; }
    }
    setMode('enter');
    // What Gogo says before this round.
    const lines = [];
    if (firstOfVisit) {
      if (cfg.firstEver && i === 0) lines.push(...TEXT.firstEver);
      else if (cfg.replay) lines.push(...TEXT.replay);
      else if (i === 0) lines.push(TEXT.arrive[(cfg.town | 0) % TEXT.arrive.length]);
    }
    const teach = spec.teach;
    let taught = false;
    if (teach && !seen.has(teach)) {
      lines.push(...(TWISTS[teach].intro || []));
      seen.add(teach); Bridge.seen(teach); taught = true;
    }
    promptShownFor = null;
    // The guide line: the very first rescue, and each twist the first time it is taught.
    if (cfg.firstEver && i === 0 && !firstPipDone) { guideOn = true; promptShownFor = 'loop'; }
    else if (taught && TWISTS[teach].prompt) promptShownFor = teach;
    G._pendingLines = lines;
    if (!firstOfVisit && !lines.length) later(0.25, () => bark(pick(TEXT.more), 2));
    if (spec.bushes && spec.critters.some((d) => d.hidden)) playClip('look');
  }

  function setMode(m) { mode = m; modeT = T; }

  function afterEnter() {
    const lines = G._pendingLines || [];
    G._pendingLines = null;
    if (lines.length) {
      setMode('talk');
      A.duck(true);
      UI.talk(lines, () => { A.duck(false); startPlay(); });
    } else startPlay();
  }

  function startPlay() {
    setMode('play');
    progressT = T;
    if (promptShownFor) UI.prompt(TWISTS[promptShownFor].prompt);
    guideT = T + 0.6;
  }

  function roundCleared() {
    setMode('cleared');
    bark(pick(TEXT.bark.roundDone), 2);
    playClip('cheer');
    UI.prompt(null);
    later(1.1, () => {
      chest.state = 'closing'; chest.t = T;
      A.play('creak', 0.35);
      later(0.9, () => {
        A.play('wake', 0.55); A.chord(5, 0.12); Bridge.haptic('success');
        burst(chest.x, chest.y - chest.h * 0.45, 26, 'gold', H * 0.5);
        const res = Bridge.round(ri, rescued, found);
        UI.gem(ri);
        setMode('card');
        UI.roundCard(ri + 1, rounds.length, res, rescued.map((r) => r.sp), () => {
          if (ri + 1 < rounds.length) beginRound(ri + 1, false);
          else finish();
        });
      });
    });
  }

  function finish() {
    setMode('results');
    const res = Bridge.finish();
    playClip('wave');
    A.play('make', 0.5);
    UI.results(cfg, res, () => Bridge.close(), () => { Bridge.again(); });
  }

  // ------------------------------------------------------------------ Gogo's animations
  // Frame times follow the game's rule (sheet timing x 27/16) with the same holds as Sprites.kt.
  const F = 180 * 27 / 16;
  const CLIPS = {
    idle: { a: 'idle', f: [0, 1, 2, 3, 4, 5, 6, 7], ms: [13, 11, 2, 12, 11, 2, 12, 11.5].map((h) => h * F), loop: true },
    castIn: { a: 'cast', f: [0, 1, 2, 3], ms: [70, 70, 80, 110], next: 'castHold' },
    castHold: { a: 'cast', f: [3, 4], ms: [220, 220], loop: true },
    castOut: { a: 'cast', f: [5, 6], ms: [170, 360], next: 'idle' },
    cheer: { a: 'cheer', f: [0, 1, 2, 3, 4, 5, 6], ms: [2, 0.8, 1, 1.5, 1, 1.5, 2.5].map((h) => h * 170 * 27 / 16 * 0.7), next: 'idle' },
    oops: { a: 'tap', f: [1, 2], ms: [620, 260], next: 'idle' },
    huff: { a: 'tap', f: [4, 5], ms: [380, 620], next: 'idle' },
    wave: { a: 'wave', f: [0, 1, 2, 3, 4, 5, 6, 7], ms: [2, 1, 1, 1.5, 1.5, 1.3, 1.2, 4].map((h) => h * F * 0.8), next: 'idle' },
    magnify: { a: 'magnify', f: [0, 1, 2, 3, 4, 5, 6], ms: [300, 300, 300, 300, 300, 300, 600], next: 'idle' },
    look: { a: 'look', f: [0, 1, 2, 3, 4, 5, 6], ms: [300, 300, 450, 300, 600, 300, 400], next: 'idle' },
  };
  function playClip(name) {
    if (gogo.casting && name !== 'castOut' && name !== 'castIn' && name !== 'castHold') return;
    gogo.clip = name; gogo.i = 0; gogo.ft = 0;
  }
  function updGogo(dt) {
    if (!gogo.clip) gogo.clip = 'idle';
    const c = CLIPS[gogo.clip];
    gogo.ft += dt * 1000;
    while (gogo.ft >= c.ms[gogo.i]) {
      gogo.ft -= c.ms[gogo.i]; gogo.i++;
      if (gogo.i >= c.f.length) {
        if (c.loop) gogo.i = 0;
        else { gogo.clip = c.next || 'idle'; gogo.i = 0; return; }
      }
    }
    gogo.glow += ((gogo.casting ? 1 : 0) - gogo.glow) * Math.min(1, dt * 6);
  }
  function gogoFrame() {
    const c = CLIPS[gogo.clip || 'idle'];
    const frames = art.gogo[c.a];
    return frames && frames[c.f[Math.min(gogo.i, c.f.length - 1)]];
  }
  // Where her hand glows while she channels (frame 4/5 of cast_spell: the light ball in front of her).
  const handX = () => gogo.x + gogo.h * 0.1;
  const handY = () => gogo.y - gogo.h * 0.37;

  // ------------------------------------------------------------------ input
  function bindInput() {
    cv.addEventListener('pointerdown', (e) => { e.preventDefault(); onDown(e.pointerId, e.clientX, e.clientY); });
    cv.addEventListener('pointermove', (e) => { e.preventDefault(); onMove(e.pointerId, e.clientX, e.clientY); });
    const up = (e) => { e.preventDefault(); onUp(e.pointerId, e.clientX, e.clientY); };
    cv.addEventListener('pointerup', up); cv.addEventListener('pointercancel', up);
  }

  function onDown(id, px, py) {
    A.resume();
    if (ptr.down) return;
    ptr.down = true; ptr.id = id; ptr.x = ptr.sx = ptr.lx = px; ptr.y = ptr.sy = ptr.ly = py; ptr.t0 = ptr.lt = T; ptr.moved = false; ptr.speed = 0;
    if (mode !== 'play') return;
  }

  function onMove(id, px, py) {
    if (!ptr.down || id !== ptr.id) return;
    const dt = Math.max(1e-3, T - ptr.lt);
    const v = U.dist(ptr.lx, ptr.ly, px, py) / dt / H;
    ptr.speed += (v - ptr.speed) * Math.min(1, dt * 12);
    ptr.x = px; ptr.y = py;
    ptr.lx = px; ptr.ly = py; ptr.lt = T;
    if (mode !== 'play') return;
    if (!ptr.moved && U.dist(ptr.sx, ptr.sy, px, py) > H * 0.025) {
      ptr.moved = true;
      beginLine(ptr.sx, ptr.sy);
    }
    if (ptr.moved) extendLine(px, py);
  }

  function onUp(id, px, py) {
    if (!ptr.down || id !== ptr.id) return;
    ptr.down = false;
    if (mode !== 'play') return;
    if (!ptr.moved && T - ptr.t0 < 0.45) tap(px, py);
    endLine();
  }

  function tap(px, py) {
    // A hiding spot under the finger?
    let hit = null, best = 1e9;
    for (const b of bushes) {
      const cx0 = b.x, cy0 = b.y - b.h * 0.45;
      const d = Math.hypot((px - cx0) / (b.w * 0.62), (py - cy0) / (b.h * 0.7));
      if (d < 1 && d < best) { best = d; hit = b; }
    }
    if (hit) { shakeBush(hit); return; }
    // A critter: it flinches, and Gogo says what to do.
    for (const c of critters) {
      if (!eligible(c)) continue;
      if (U.dist(px, py, c.bx, c.by) < c.r * 1.3) {
        c.squash = 1; A.squeak(0.12, 1.2);
        bark(TWISTS.loop.hint);
        return;
      }
    }
    // Elsewhere: a little puff of light where the finger touched.
    burst(px, py, 6, 'green', H * 0.12);
  }

  // ------------------------------------------------------------------ the line
  function beginLine(px, py) {
    line.pts = []; line.len = 0; line.charged = false; line.alive = true; line.stun = 0;
    for (const c of critters) c.lineInside = eligible(c) && U.dist(px, py, c.bx, c.by) < c.r;
    pushPoint(px, py);
    gogo.casting = true; playClipForce('castIn');
    A.humStart();
  }
  function playClipForce(name) { gogo.clip = name; gogo.i = 0; gogo.ft = 0; }

  function endLine() {
    if (line.pts.length > 1) line.fade.push({ pts: line.pts.slice(), t0: T, charged: line.charged });
    line.pts = []; line.len = 0; line.alive = false; line.charged = false;
    if (gogo.casting) { gogo.casting = false; playClipForce('castOut'); }
    A.humStop();
  }

  function extendLine(px, py) {
    if (!line.alive) return;
    if (line.stun > 0) return;
    const p = line.pts;
    if (!p.length) { restartAt(px, py); return; }
    const q = p[p.length - 1];
    const d = U.dist(q.x, q.y, px, py);
    const step = H * 0.012;
    if (d < step) return;
    const n = Math.min(40, Math.ceil(d / (step * 2)));
    for (let k = 1; k <= n; k++) {
      if (!line.alive || line.stun > 0 || !line.pts.length) return;
      pushPoint(q.x + (px - q.x) * k / n, q.y + (py - q.y) * k / n);
    }
  }

  function restartAt(px, py) {
    for (const s of shards) if (U.dist(px, py, s.x, s.y - s.h * 0.3) < s.r * 1.6) return;
    for (const c of critters) c.lineInside = eligible(c) && U.dist(px, py, c.bx, c.by) < c.r;
    line.len = 0; line.charged = false;
    pushPoint(px, py);
  }

  function pushPoint(px, py) {
    const p = line.pts;
    const a = p[p.length - 1];
    const np = { x: px, y: py, t: T, s: a ? a.s + U.dist(a.x, a.y, px, py) : 0, c: line.charged };
    p.push(np);
    if (!a) return;
    line.len += U.dist(a.x, a.y, px, py);
    // 1. Things the light must not touch.
    if (checkTouch(a, np)) return;
    // 2. A spring charges the line.
    for (const s of springs) {
      if (U.segX && U.distSeg(s.x, s.y, a.x, a.y, px, py) < s.r) {
        if (!line.charged) {
          line.charged = true; np.c = true;
          // The long spell sound once in a while; quick repeats only get the sparkle, so it never piles up.
          if (T - (G._spellT || -9) > 2.2) { G._spellT = T; A.play('spell', 0.26); }
          A.sparkle(0.06); Bridge.haptic('tick');
          burst(s.x, s.y, 14, 'gold', H * 0.35);
          if (!G._chargedOnce) { G._chargedOnce = true; bark(TEXT.bark.charged, 2); }
        }
      }
    }
    // 3. A closed loop?
    if (checkLoop()) return;
    // 4. The tail fades away past the line's length.
    while (line.len > line.max && p.length > 2) {
      const r = p.shift();
      line.len -= U.dist(r.x, r.y, p[0].x, p[0].y);
    }
  }

  function checkTouch(a, b) {
    for (const s of shards) {
      const sy = s.y - s.h * 0.32;
      if (U.distSeg(s.x, sy, a.x, a.y, b.x, b.y) < s.r) { s.flash = 1; breakLine('shard', s.x, sy, null); return true; }
    }
    for (const c of critters) {
      if (!touchable(c)) continue;
      const d = U.distSeg(c.bx, c.by, a.x, a.y, b.x, b.y);
      if (c.lineInside) { if (U.dist(b.x, b.y, c.bx, c.by) > c.r * 1.1) c.lineInside = false; continue; }
      if (d < c.r) {
        if (spec.touch) { breakLine('touch', b.x, b.y, c); return true; }
        // Before the rule is taught: the critter only flinches.
        if (c.squash < 0.3) { c.squash = 0.8; A.squeak(0.08, 1.3); }
      }
    }
    return false;
  }

  function checkLoop() {
    const p = line.pts;
    const n = p.length - 1;
    if (n < 4) return false;
    const a = p[n - 1], b = p[n];
    const minArea = Math.PI * Math.pow(H * 0.045, 2);
    for (let i = n - 3; i >= 0; i--) {
      const q0 = p[i], q1 = p[i + 1];
      const hit = U.segX(a.x, a.y, b.x, b.y, q0.x, q0.y, q1.x, q1.y);
      if (!hit) continue;
      const poly = [hit.x, hit.y];
      let charged = false;
      for (let k = i + 1; k <= n - 1; k++) { poly.push(p[k].x, p[k].y); if (p[k].c) charged = true; }
      if (poly.length < 8) continue;
      if (U.polyArea(poly) < minArea) continue;
      closeLoop(poly, charged || line.charged, hit.x, hit.y);
      return true;
    }
    // Nearly closed: the finger came back close to where the loop started.
    const close = H * 0.04, minPerim = H * 0.55;
    let bj = -1, bd = close;
    for (let j = 0; j < n - 6; j++) {
      if (b.s - p[j].s < minPerim) break;
      const d = U.dist(b.x, b.y, p[j].x, p[j].y);
      if (d < bd) { bd = d; bj = j; }
    }
    if (bj >= 0) {
      const poly = [];
      let charged = false;
      for (let k = bj; k <= n; k++) { poly.push(p[k].x, p[k].y); if (p[k].c) charged = true; }
      if (U.polyArea(poly) >= minArea) { closeLoop(poly, charged || line.charged, b.x, b.y); return true; }
    }
    return false;
  }

  const eligible = (c) => (c.state === 'idle' || c.state === 'flee') && c.calm < c.need;

  // When the finger comes back near the line, the point where the loop will close glows, and the critters inside
  // look up: the player sees the circle is about to work before it does.
  function updNear(dt) {
    let target = 0;
    const p = line.pts, n = p.length - 1;
    if (line.alive && line.stun <= 0 && mode === 'play' && n > 8) {
      const b = p[n], reach = H * 0.16, minPerim = H * 0.55;
      let bj = -1, bd = reach;
      for (let j = 0; j < n - 6; j++) {
        if (b.s - p[j].s < minPerim) break;
        const d = U.dist(b.x, b.y, p[j].x, p[j].y);
        if (d < bd) { bd = d; bj = j; }
      }
      if (bj >= 0) {
        const poly = [];
        for (let k = bj; k <= n; k++) poly.push(p[k].x, p[k].y);
        if (U.polyArea(poly) >= Math.PI * Math.pow(H * 0.045, 2)) {
          const inside = critters.filter((c) => eligible(c) && U.inPoly(c.bx, c.by, poly));
          if (inside.length) {
            target = 1 - bd / reach;
            near.x = p[bj].x; near.y = p[bj].y;
            for (const c of inside) c.hopeT = T;
          }
        }
      }
    }
    near.k += (target - near.k) * Math.min(1, dt * (target > near.k ? 14 : 8));
  }
  // A critter that is running away runs under the line (no double punishment).
  const touchable = (c) => (c.state === 'idle' || c.state === 'enter') && c.calm < c.need;

  function closeLoop(poly, charged, hx, hy) {
    const inside = critters.filter((c) => eligible(c) && U.inPoly(c.bx, c.by, poly));
    ev(`loop in=${inside.map((c) => c.sp).join('+')} charged=${charged}`);
    const ok = [], blocked = [];
    for (const c of inside) {
      if (c.baby && c.mom && c.mom.calm < c.mom.need) { blocked.push([c, 'baby']); continue; }
      if (c.mate && !inside.includes(c.mate) && eligible(c.mate)) { blocked.push([c, 'pair']); continue; }
      if (c.dust && !charged) { blocked.push([c, 'dust']); continue; }
      ok.push(c);
    }
    // A circle round a hiding spot shakes it too.
    for (const b of bushes) if (U.inPoly(b.x, b.y - b.h * 0.4, poly)) shakeBush(b, true);
    const together = spec.together && ok.length >= 2;
    const gain = together ? 2 : 1;
    flashes.push({ poly, t0: T, charged, ok: ok.length > 0 });
    if (T - comboT > 2.6) combo = 0;
    comboT = T;
    if (ok.length) {
      progressT = T;
      if (hint && !hint.guide) hint = null;
      if (hint && hint.guide) hint = null;
      for (const c of ok) {
        if (c.dust) { c.dust = false; burst(c.bx, c.by, 18, 'red', H * 0.4); burst(c.bx, c.by, 12, 'gold', H * 0.3); A.play('glass', 0.18, 1.4); }
        addCalm(c, gain);
      }
      if (together) {
        A.chord(Math.min(8, combo), 0.11);
        const cc = U.polyCentre(poly);
        floats.push({ x: cc.x, y: cc.y - H * 0.06, t0: T, text: '×2', col: '#FFD66E' });
        bark(pick(TEXT.bark.together));
      } else A.chime(Math.min(12, combo + 2), 0.15);
      combo++;
      Bridge.haptic('tick');
      if (!firstPipDone) { firstPipDone = true; guideOn = false; bark(TEXT.bark.firstPip, 2); if (promptShownFor === 'loop') UI.prompt(null); }
      else if (rnd() < 0.22) bark(pick(TEXT.bark.pip));
    } else if (blocked.length) {
      const [c, why] = blocked[0];
      for (const [bc] of blocked) { bc.mark = { k: '?', t: T }; bc.squash = 0.5; }
      A.pop(0.12, 0.7);
      bark(pick(why === 'baby' ? TEXT.bark.baby : why === 'pair' ? TEXT.bark.pairOne : TEXT.bark.dust));
      if (why === 'dust') burst(c.bx, c.by, 8, 'red', H * 0.2);
    } else {
      A.pop(0.08, 0.6);
    }
    // The light was used up: the line starts again from the finger.
    line.pts = [{ x: hx, y: hy, t: T, s: 0, c: false }];
    line.len = 0; line.charged = false;
    for (const c of critters) c.lineInside = eligible(c) && U.dist(hx, hy, c.bx, c.by) < c.r;
  }

  function breakLine(kind, px, py, who) {
    ev(`break ${kind} ${who ? who.sp : ''} speed=${ptr.speed.toFixed(2)}`);
    const p = line.pts;
    for (let i = 0; i < p.length; i += 2) {
      fx.push({ x: p[i].x, y: p[i].y, vx: (rnd() - 0.5) * H * 0.15, vy: -rnd() * H * 0.1, ay: H * 0.9, drag: 1.5, t0: T, life: 0.45 + rnd() * 0.35, size: H * 0.02, img: p[i].c ? D.gold : D.green });
    }
    line.pts = []; line.len = 0; line.charged = false; line.stun = 0.4;
    shake = 0.22;
    Bridge.haptic('tap');
    if (kind === 'shard') { A.play('glass', 0.22); A.fizz(0.12); bark(pick(TEXT.bark.shard)); playClipForce('huff'); burst(px, py, 10, 'red', H * 0.3); }
    else { A.fizz(0.16); bark(kind === 'landed' ? TEXT.bark.landed : pick(TEXT.bark.touch)); playClipForce('oops'); }
    gogo.casting = false;
    if (who) startle(who, px, py);
  }

  function startle(c, px, py) {
    c.mark = { k: '!', t: T }; c.squash = 1;
    A.squeak(0.16, c.baby ? 1.4 : c.big ? 0.7 : 1);
    if (c.state === 'idle' && !c.mom) {
      const a = Math.atan2(c.y - py, c.x - px);
      const o = { x: c.x + Math.cos(a) * H * 0.12, y: c.y + Math.sin(a) * H * 0.06 };
      clampFloor(o);
      flee(c, o.x, o.y, 0.7);
    }
  }

  function flee(c, tx, ty, speed) {
    c.state = 'flee'; c.st = T; c.fx = tx; c.fy = ty; c.fs = speed;
    c.face = tx < c.x ? -1 : 1;
    if (c.lead === undefined && c.mate) { /* the mate follows by itself */ }
  }

  // ------------------------------------------------------------------ calm
  function addCalm(c, n) {
    const before = c.calm;
    c.calm = Math.min(c.need, c.calm + n);
    for (let k = before; k < c.calm; k++) c.pipT[k] = T + (k - before) * 0.08;
    c.squash = 0.8; c.glow = 1;
    burst(c.bx, c.by, 6 + 3 * n, 'green', H * 0.25);
    A.pop(0.14, 1 + c.calm * 0.12);
    if (c.calm >= c.need) calmDone(c);
  }

  function calmDone(c) {
    c.state = 'happy'; c.st = T; c.mark = null; c.alarm = 0;
    if (c.bush) c.bush = null;
    A.chord(3, 0.12); A.sparkle(0.05);
    Bridge.haptic('success');
    for (let i = 0; i < 5; i++) fx.push({ kind: 'heart', x: c.bx + (rnd() - 0.5) * c.w * 0.5, y: c.by - c.h * 0.2, vx: (rnd() - 0.5) * H * 0.08, vy: -H * (0.18 + rnd() * 0.12), ay: 0, drag: 0.6, t0: T + i * 0.06, life: 1.1 + rnd() * 0.4, size: H * (0.028 + rnd() * 0.012) });
    burst(c.bx, c.by, 16, 'mint', H * 0.35);
    playClip('cheer');
    const owned = (cfg.owned || []).includes(c.sp) || rescued.some((r) => r.sp === c.sp) || (G._newThisVisit || new Set()).has(c.sp);
    if (!owned) (G._newThisVisit = G._newThisVisit || new Set()).add(c.sp);
    if (!firstCalmDone && cfg.firstEver) bark(TEXT.bark.firstCalm, 2);
    else if (!owned) bark(TEXT.bark.newOne, 2);
    else bark(pick(TEXT.bark.calm));
    firstCalmDone = true;
    if (c.voice && c.voice.length) floats.push({ x: c.bx, y: c.by - c.h * 0.7, t0: T + 0.2, text: pick(c.voice), col: '#F6EAD0', big: true });
    progressT = T;
  }

  function toChest(c) {
    c.state = 'jump'; c.st = T; c.jx = c.x; c.jy = c.y;
    c.face = chest.mx > c.x ? 1 : -1;
    const d = U.dist(c.x, c.y, chest.mx, chest.y - chest.h * 0.2);
    c.hops = Math.max(1, Math.min(4, Math.round(d / (H * 0.22))));
    c.jdur = 0.36 * c.hops + 0.2;
    A.play('whoosh', 0.18, 1.2);
  }

  function intoChest(c) {
    c.state = 'in';
    chest.glow = 1; chest.bump = 1;
    A.play('found', 0.5, c.baby ? 1.15 : 1);
    A.chime(9 + Math.floor(rnd() * 3), 0.1);
    Bridge.haptic('tick');
    burst(chest.mx, chest.my, 14, 'gold', H * 0.3);
    rescued.push({ sp: c.sp });
    UI.token(critters.indexOf(c));
    if (rnd() < 0.5) bark(pick(TEXT.bark.chest));
    if (critters.every((k) => k.state === 'in')) roundCleared();
  }

  // ------------------------------------------------------------------ hiding spots
  function shakeBush(b, byLoop) {
    if (T - b.shakeT < 0.35) return;
    b.shakeT = T;
    A.rustle(0.2);
    Bridge.haptic('tick');
    for (let i = 0; i < 7; i++) fx.push({ x: b.x + (rnd() - 0.5) * b.w * 0.6, y: b.y - b.h * (0.3 + rnd() * 0.5), vx: (rnd() - 0.5) * H * 0.3, vy: -H * (0.1 + rnd() * 0.2), ay: H * 0.5, drag: 1.2, t0: T, life: 0.6 + rnd() * 0.4, size: H * 0.022, img: D.leaf });
    if (b.critter) {
      const c = b.critter; b.critter = null;
      c.bush = null;
      // It pops out to the side and keeps shaking.
      const side = rnd() < 0.5 ? -1 : 1;
      const o = { x: b.x + side * H * 0.16, y: b.y + H * 0.03 };
      clampFloor(o);
      c.x = b.x; c.y = b.y + 1;
      c.state = 'idle'; flee(c, o.x, o.y, 0.9);
      c.mark = { k: '!', t: T }; c.squash = 1;
      A.squeak(0.15, 1.1);
      bark(pick(TEXT.bark.found), 2);
      progressT = T;
      metrics(c);
    } else if (b.item) {
      const id = b.item; b.item = null;
      found[id] = (found[id] || 0) + 1;
      floats.push({ x: b.x, y: b.y - b.h, t0: T, img: art.item[id], text: '+1', col: '#FFC46B' });
      A.play('found', 0.35, 1.3);
      bark(TEXT.bark.bushFind);
    } else if (!byLoop) bark(pick(TEXT.bark.bushEmpty));
  }

  // ------------------------------------------------------------------ update
  function update(dt) {
    T += dt;
    if (timers.length) {
      const due = timers.filter((k) => k.t <= T);
      if (due.length) { timers = timers.filter((k) => k.t > T); due.forEach((k) => k.f()); }
    }
    A.tick(dt);
    UI.tick(dt);
    updGogo(dt);
    if (line.stun > 0) { line.stun -= dt; if (line.stun <= 0 && ptr.down && ptr.moved && mode === 'play') { line.stun = 0; restartAt(ptr.x, ptr.y); if (!gogo.casting) { gogo.casting = true; playClipForce('castIn'); } } }
    A.humSet(line.alive && ptr.down ? ptr.speed / 2.5 : 0, line.charged, near.k);
    // Wind pushes the line, the older points the most.
    if (spec && spec.wind) {
      wind.x = wind.dir * H * 0.12 * spec.wind * (0.65 + 0.35 * Math.sin(T * 0.8) + 0.25 * Math.sin(T * 2.3 + 1.3));
      let len = 0;
      for (let i = 0; i < line.pts.length; i++) {
        const q = line.pts[i];
        const age = Math.min(1, (T - q.t) / 1.0);
        q.x += wind.x * dt * age; q.y += Math.sin(T * 3 + q.s * 0.02) * H * 0.012 * dt * age;
        if (i) len += U.dist(line.pts[i - 1].x, line.pts[i - 1].y, q.x, q.y);
      }
      line.len = len;
    }
    if (mode === 'enter') {
      const busy = critters.some((c) => c.state === 'enter');
      if (!busy && T - modeT > 0.4) afterEnter();
    }
    updNear(dt);
    for (const c of critters) updCritter(c, dt);
    separate(dt);
    for (const b of bushes) {
      if (b.critter && T > b.eyeT) { b.eyeT = T + 2.6 + rnd() * 2.2; b.eyes = T; if (rnd() < 0.6) b.rustle = T; }
    }
    for (const s of shards) s.flash = Math.max(0, s.flash - dt * 2.5);
    // Chest.
    chest.glow = Math.max(0, chest.glow - dt * 1.4); chest.bump = Math.max(0, chest.bump - dt * 3);
    if (chest.state === 'closing' && T - chest.t > 0.5) chest.state = 'closed';
    if (chest.state === 'opening' && T - chest.t > 0.5) chest.state = 'open';
    // Guide and hints.
    if (mode === 'play') {
      if (guideOn && T > guideT && !line.alive) { showHint(true); guideT = T + 3.6; }
      if (!guideOn && T - progressT > 20 && !line.alive && !hint) { autoHints++; showHint(false); if (autoHints === 1) bark(TEXT.bark.stuck, 2); progressT = T; }
    }
    if (hint && T - hint.t0 > hint.dur) hint = null;
    // Effects.
    shake = Math.max(0, shake - dt);
    fx = fx.filter((p) => T - p.t0 < p.life);
    for (const p of fx) {
      if (T < p.t0) continue;
      p.vx *= Math.exp(-p.drag * dt); p.vy *= Math.exp(-p.drag * dt);
      p.vy += p.ay * dt; p.x += p.vx * dt; p.y += p.vy * dt;
    }
    flashes = flashes.filter((f) => T - f.t0 < 0.9);
    floats = floats.filter((f) => T - f.t0 < 1.4);
    line.fade = line.fade.filter((f) => T - f.t0 < 0.4);
    updAmbient(dt);
  }

  function updCritter(c, dt) {
    metrics(c);
    const calmFrac = c.calm / c.need;
    const target = c.state === 'happy' || c.state === 'wait' || c.state === 'jump' || c.state === 'in' ? 0 : 1 - calmFrac * 0.75;
    c.fear += (target - c.fear) * Math.min(1, dt * 3);
    c.squash = Math.max(0, c.squash - dt * 3.2);
    c.glow = Math.max(0, c.glow - dt * 1.5);
    c.hope = (c.hope || 0) + ((T - (c.hopeT || -9) < 0.1 && eligible(c) ? 1 : 0) - (c.hope || 0)) * Math.min(1, dt * 10);
    if (c.mark && T - c.mark.t > 1.1) c.mark = null;
    const sp = H * 0.075;
    switch (c.state) {
      case 'enter': {
        if (T < c.st) { c.x = c.ex; c.y = c.ey; break; }
        const k = U.clamp((T - c.st) / 1.1, 0, 1);
        const e = U.outCubic(k);
        c.x = U.lerp(c.ex, c.home.x, e); c.y = U.lerp(c.ey, c.home.y, e);
        c.air = Math.abs(Math.sin(k * Math.PI * 4)) * H * 0.03 * (1 - k);
        if (k >= 1) { c.state = 'idle'; c.st = T; c.air = 0; c.squash = 0.6; c.face = (species(c.sp).face || 1) * (c.x < W / 2 ? 1 : -1); }
        break;
      }
      case 'idle': {
        if (spec.ice) slide(c, dt);
        else if (c.lead) follow(c, dt);
        else if (c.mom && c.mom.calm < c.mom.need) huddle(c, dt);
        else if (c.wander > 0) wander(c, dt, sp * c.wander);
        if (c.hop && T > c.hopT) startHop(c);
        if (c.shy) shyness(c, dt);
        break;
      }
      case 'flee': {
        const d = U.dist(c.x, c.y, c.fx, c.fy);
        const v = H * c.fs;
        if (d < v * dt + 1) { c.x = c.fx; c.y = c.fy; c.state = 'idle'; c.st = T; c.tx = c.x; c.ty = c.y; c.wait = 1 + rnd() * 1.5; }
        else { c.x += (c.fx - c.x) / d * v * dt; c.y += (c.fy - c.y) / d * v * dt; }
        c.air = Math.abs(Math.sin((T - c.st) * 14)) * H * 0.018;
        break;
      }
      case 'air': {
        const k = U.clamp((T - c.st) / c.hdur, 0, 1);
        c.x = U.lerp(c.hx0, c.hx1, k); c.y = U.lerp(c.hy0, c.hy1, k);
        c.air = Math.sin(k * Math.PI) * H * 0.13;
        if (k >= 1) land(c);
        break;
      }
      case 'happy': {
        c.air = Math.abs(Math.sin((T - c.st) * 7)) * H * 0.035 * Math.max(0, 1 - (T - c.st) / 1.2);
        if (T - c.st > 1.05) {
          const babies = critters.filter((k) => k.mom === c);
          if (c.big && babies.some((k) => k.state !== 'happy' && k.state !== 'wait' && k.state !== 'jump' && k.state !== 'in')) { c.state = 'wait'; c.st = T; }
          else if (c.baby && c.mom && c.mom.state === 'wait') { c.state = 'wait'; c.st = T; maybeFamilyGo(c.mom); }
          else toChest(c);
        }
        break;
      }
      case 'wait': {
        c.air = 0;
        if (c.big) maybeFamilyGo(c);
        break;
      }
      case 'jump': {
        const k = U.clamp((T - c.st) / c.jdur, 0, 1);
        const e = U.inOut(k);
        const tx = chest.mx, ty = chest.my + chest.h * 0.05;
        c.x = U.lerp(c.jx, tx, e); c.y = U.lerp(c.jy, ty, e);
        const hk = (k * c.hops) % 1;
        c.air = Math.sin(hk * Math.PI) * H * (0.06 + 0.04 * (k > 0.8 ? 1 : 0));
        c.shrink = k > 0.82 ? U.inv(0.82, 1, k) : 0;
        if (k >= 1) intoChest(c);
        break;
      }
      default: break;
    }
    if (c.state === 'idle' && c.air > 0) c.air = Math.max(0, c.air - dt * H * 0.3);
  }

  function maybeFamilyGo(mom) {
    const fam = [mom, ...critters.filter((k) => k.mom === mom)];
    const ready = (k) => k.state === 'wait' || k.state === 'jump' || k.state === 'in' || (k.state === 'happy' && T - k.st > 0.9);
    if (fam.every(ready) && !mom.going) {
      mom.going = true;
      fam.forEach((k, i) => later(i * 0.22, () => { if (k.state !== 'jump' && k.state !== 'in') toChest(k); }));
    }
  }

  function wander(c, dt, v) {
    if (c.wait > 0) { c.wait -= dt; return; }
    const d = U.dist(c.x, c.y, c.tx, c.ty);
    if (d < 2) {
      c.wait = 0.8 + rnd() * 2.2;
      // Somewhere near home, away from the red crystal and from the others.
      for (let k = 0; k < 14; k++) {
        const a = rnd() * Math.PI * 2, r = H * (0.06 + rnd() * 0.2);
        const nx = c.home.x + Math.cos(a) * r * 1.4, ny = c.home.y + Math.sin(a) * r * 0.6;
        if (!free(nx, ny, H * 0.03) || shards.some((s) => U.dist(nx, ny, s.x, s.y) < H * 0.12)) continue;
        if (critters.some((o) => o !== c && o.state !== 'in' && o.state !== 'hidden' && U.dist(nx, ny, o.x, o.y) < H * 0.16)) continue;
        c.tx = nx; c.ty = ny; break;
      }
      return;
    }
    c.x += (c.tx - c.x) / d * Math.min(d, v * dt);
    c.y += (c.ty - c.y) / d * Math.min(d, v * dt);
    c.face = c.tx < c.x ? -(species(c.sp).face || 1) : (species(c.sp).face || 1);
    c.air = Math.abs(Math.sin(T * 9 + c.phase)) * H * 0.008;
  }

  function follow(c, dt) {
    const l = c.lead;
    if (l.state === 'jump' || l.state === 'in' || l.state === 'happy') return;
    const ox = l.x + H * 0.13 * (l.face >= 0 ? -1 : 1) * (species(l.sp).face || 1), oy = l.y + H * 0.02;
    const d = U.dist(c.x, c.y, ox, oy);
    if (d > 3) {
      const v = Math.min(d, H * 0.12 * dt + d * dt * 2);
      c.x += (ox - c.x) / d * v; c.y += (oy - c.y) / d * v;
      c.face = ox < c.x ? -(species(c.sp).face || 1) : (species(c.sp).face || 1);
    }
  }

  function huddle(c, dt) {
    const m = c.mom;
    if (!c.ang) c.ang = Math.atan2(c.y - m.y, c.x - m.x);
    c.ang += dt * 0.25 * (c.phase > 5 ? 1 : -1);
    const ox = m.x + Math.cos(c.ang) * H * 0.22, oy = m.y + Math.sin(c.ang) * H * 0.075 + H * 0.015;
    const d = U.dist(c.x, c.y, ox, oy);
    if (d > 2 && free(ox, oy, 0)) { const v = Math.min(d, H * 0.08 * dt); c.x += (ox - c.x) / d * v; c.y += (oy - c.y) / d * v; c.face = ox < c.x ? -1 : 1; }
    c.air = Math.abs(Math.sin(T * 6 + c.phase)) * H * 0.012;
  }

  function slide(c, dt) {
    // On ice: a scramble now and then, then a long glide that bounces off the edges.
    if (!c.kick || T > c.kick) {
      c.kick = T + 1.6 + rnd() * 2.2;
      const a = rnd() * Math.PI * 2;
      const v = H * (0.16 + rnd() * 0.12) * (c.big ? 0.6 : 1);
      c.vx += Math.cos(a) * v; c.vy += Math.sin(a) * v * 0.45;
      c.squash = 0.4;
    }
    const f = Math.exp(-0.45 * dt);
    c.vx *= f; c.vy *= f;
    let nx = c.x + c.vx * dt, ny = c.y + c.vy * dt;
    if (!free(nx, ny, H * 0.02)) {
      // Bounce back toward the middle of the floor.
      const ax = floor.cx - c.x, ay = floor.cy - c.y; const al = Math.hypot(ax, ay) || 1;
      const sp2 = Math.hypot(c.vx, c.vy) * 0.8;
      c.vx = ax / al * sp2; c.vy = ay / al * sp2 * 0.6;
      nx = c.x + c.vx * dt; ny = c.y + c.vy * dt;
    }
    c.x = nx; c.y = ny;
    if (Math.abs(c.vx) > H * 0.02) c.face = c.vx < 0 ? -(species(c.sp).face || 1) : (species(c.sp).face || 1);
  }

  function startHop(c) {
    // A crouch first (anticipation), then the jump.
    if (!c.crouch) { c.crouch = T; return; }
    if (T - c.crouch < 0.28) return;
    c.crouch = 0;
    let tx = c.x, ty = c.y;
    for (let k = 0; k < 10; k++) {
      const a = rnd() * Math.PI * 2, r = H * (0.1 + rnd() * 0.12);
      const nx = c.x + Math.cos(a) * r * 1.4, ny = c.y + Math.sin(a) * r * 0.55;
      if (free(nx, ny, H * 0.03) && !shards.some((s) => U.dist(nx, ny, s.x, s.y) < H * 0.1)) { tx = nx; ty = ny; break; }
    }
    c.state = 'air'; c.st = T; c.hx0 = c.x; c.hy0 = c.y; c.hx1 = tx; c.hy1 = ty; c.hdur = 0.62;
    c.face = tx < c.x ? -(species(c.sp).face || 1) : (species(c.sp).face || 1);
    A.squeak(0.05, 1.6);
  }

  function land(c) {
    c.state = 'idle'; c.st = T; c.air = 0; c.squash = 0.9; c.hopT = T + 1.7 + rnd() * 1.1;
    c.tx = c.x; c.ty = c.y;
    burst(c.x, c.y, 5, 'white', H * 0.08);
    metrics(c);
    // Landing on the line breaks it.
    const p = line.pts;
    if (line.alive && p.length > 1) {
      for (let i = 1; i < p.length; i++) {
        if (U.distSeg(c.bx, c.by, p[i - 1].x, p[i - 1].y, p[i].x, p[i].y) < c.r * 0.9) { breakLine('landed', c.bx, c.by, c); break; }
      }
    }
  }

  // Faster than this (screen heights a second) near a shy critter scares it away.
  const SHY_SPEED = 1.3;
  function shyness(c, dt) {
    if (!ptr.down || !line.alive) { c.alarm = Math.max(0, c.alarm - dt * 1.2); return; }
    const d = U.dist(ptr.x, ptr.y, c.bx, c.by);
    if (d < H * 0.24 && ptr.speed > SHY_SPEED) c.alarm += dt * 3.2 * (ptr.speed / SHY_SPEED);
    else c.alarm = Math.max(0, c.alarm - dt * 1.4);
    if (c.alarm > 0.42) {
      c.alarm = 0;
      const a = Math.atan2(c.y - ptr.y, c.x - ptr.x);
      const o = { x: c.x + Math.cos(a) * H * 0.26, y: c.y + Math.sin(a) * H * 0.1 };
      clampFloor(o);
      c.mark = { k: '!', t: T }; c.squash = 1;
      ev(`flee ${c.sp} speed=${ptr.speed.toFixed(2)}`);
      A.squeak(0.14, 1.25); A.play('whoosh', 0.12, 1.4);
      flee(c, o.x, o.y, 0.95);
      bark(pick(TEXT.bark.flee));
    }
  }

  /** Critters on the ground push each other apart a little (nobody stands inside anybody). */
  function separate(dt) {
    const list = critters.filter((c) => c.state === 'idle' || c.state === 'flee');
    for (let i = 0; i < list.length; i++) for (let j = i + 1; j < list.length; j++) {
      const a = list[i], b = list[j];
      if (a.mate === b || a.mom === b || b.mom === a) continue;
      const dx = b.x - a.x, dy = (b.y - a.y) * 2.0;
      const d = Math.hypot(dx, dy) || 1;
      const min = (a.r + b.r) * 1.45;
      if (d < min) {
        const push = (min - d) * 0.5 * Math.min(1, dt * 6);
        a.x -= dx / d * push; b.x += dx / d * push;
        a.y -= dy / d * push * 0.4; b.y += dy / d * push * 0.4;
        if (spec.ice) { const t = a.vx; a.vx = b.vx; b.vx = t; const u = a.vy; a.vy = b.vy; b.vy = u; }
      }
    }
  }

  // ------------------------------------------------------------------ hints
  function showHint(guide) {
    const vis = critters.filter((c) => eligible(c));
    hint = null;
    if (!guide) playClip('magnify');
    const { path, tapAt } = planHint();
    if (!guide) {
      const tw = spec.twists.find((t) => t !== 'loop' && t !== 'together' && t !== 'wander') || 'loop';
      bark(vis.length || !tapAt ? TWISTS[tw].hint : TWISTS.hiding.hint, 2);
      A.sparkle(0.04);
    }
    hint = { path, tapAt, t0: T, dur: path ? 3.4 : 2.4, guide };
  }

  /** The best next move: a loop to draw (path) or a hiding spot to tap. */
  function planHint() {
    const vis = critters.filter((c) => eligible(c));
    let path = null, ring = null, tapAt = null;
    const big = vis.find((c) => c.big);
    const dusty = vis.find((c) => c.dust);
    const pair = vis.find((c) => c.mate && eligible(c.mate));
    if (big) path = circleAround([big]);
    else if (dusty && springs.length) {
      // Through the spring, then round the dusty critter, starting on the spring's side.
      const s = springs.slice().sort((a, b) => U.dist(a.x, a.y, dusty.x, dusty.y) - U.dist(b.x, b.y, dusty.x, dusty.y))[0];
      const circ = circleAround([dusty], s);
      path = [{ x: s.x, y: s.y }];
      const first = circ[0];
      const n = Math.max(4, Math.round(U.dist(s.x, s.y, first.x, first.y) / (H * 0.015)));
      for (let k = 1; k <= n; k++) path.push({ x: U.lerp(s.x, first.x, k / n), y: U.lerp(s.y, first.y, k / n) });
      path.push(...circ);
    } else if (pair) path = circleAround([pair, pair.mate]);
    else if (vis.length) {
      const sorted = vis.slice().sort((a, b) => U.dist(a.x, a.y, floor.cx, floor.cy) - U.dist(b.x, b.y, floor.cx, floor.cy));
      let group = [sorted[0]];
      if (spec.together) {
        const near = sorted.find((c) => c !== sorted[0] && !c.mom && U.dist(c.x, c.y, sorted[0].x, sorted[0].y) < H * 0.28);
        if (near) group.push(near);
      }
      path = circleAround(group);
    } else {
      const b = bushes.find((k) => k.critter);
      if (b) { tapAt = { x: b.x, y: b.y - b.h * 0.45 }; ring = tapAt; }
    }
    return { path, tapAt };
  }

  /** A loop of points around these critters, clear of the red crystal and of the other critters. */
  function circleAround(list, from) {
    const cx0 = list.reduce((s, c) => s + c.bx, 0) / list.length;
    const cy0 = list.reduce((s, c) => s + c.by, 0) / list.length;
    const spread = list.length > 1 ? U.dist(list[0].bx, list[0].by, list[1].bx, list[1].by) / 2 : 0;
    const ang = list.length > 1 ? Math.atan2(list[1].by - list[0].by, list[1].bx - list[0].bx) : 0;
    const r0 = Math.max(...list.map((c) => c.r)) * 1.65 + H * 0.02;
    let best = null, bestBad = 1e9;
    // Start on the side facing [from] (a spring), else at the top left.
    const a0 = from ? Math.atan2(from.y - cy0, from.x - cx0) - ang : -Math.PI * 0.75;
    for (const k of [1, 1.3, 0.85, 1.6]) {
      const rx = spread + r0 * k, ry = r0 * k * 0.9;
      const pts = [];
      for (let i = 0; i <= 40; i++) {
        const a = a0 + (i / 40) * Math.PI * 2 * 1.06;
        const ux = Math.cos(a) * rx, uy = Math.sin(a) * ry;
        pts.push({ x: cx0 + ux * Math.cos(ang) - uy * Math.sin(ang), y: cy0 + ux * Math.sin(ang) + uy * Math.cos(ang) });
      }
      let bad = 0;
      for (const p of pts) {
        for (const s of shards) if (U.dist(p.x, p.y, s.x, s.y - s.h * 0.32) < s.r * 1.6) bad++;
        for (const c of critters) if (!list.includes(c) && touchable(c) && U.dist(p.x, p.y, c.bx, c.by) < c.r * 1.2) bad++;
      }
      if (bad < bestBad) { bestBad = bad; best = pts; }
      if (!bad) break;
    }
    return best;
  }

  // ------------------------------------------------------------------ particles
  function burst(px, py, n, col, sp) {
    const img = D[col] || D.green;
    for (let i = 0; i < n; i++) {
      const a = rnd() * Math.PI * 2, v = sp * (0.3 + rnd() * 0.7);
      fx.push({ x: px, y: py, vx: Math.cos(a) * v, vy: Math.sin(a) * v - sp * 0.2, ay: sp * 0.4, drag: 2.2, t0: T, life: 0.5 + rnd() * 0.5, size: H * (0.014 + rnd() * 0.016), img });
    }
  }

  function makeAmbient() {
    ambient = [];
    const n = 22;
    for (let i = 0; i < n; i++) ambient.push(newMote(true));
  }
  function newMote(anyY) {
    const r = cfg.region;
    const m = { x: rnd() * W, y: anyY ? rnd() * H : -10, ph: rnd() * 6, s: H * (0.006 + rnd() * 0.008) };
    if (r === 'snow') { m.vx = H * 0.01; m.vy = H * (0.04 + rnd() * 0.05); m.img = D.white; }
    else if (r === 'meadows') { m.vx = H * 0.03; m.vy = H * (0.03 + rnd() * 0.03); m.img = D.pink; }
    else if (r === 'coast') { m.vx = H * (0.05 + rnd() * 0.05); m.vy = H * 0.005; m.img = D.white; m.s *= 0.8; if (!anyY) { m.x = -10; m.y = rnd() * H * 0.8; } }
    else { m.vx = H * 0.01; m.vy = -H * 0.01; m.img = D.gold; m.firefly = true; if (!anyY) m.y = rnd() * H; }
    return m;
  }
  function updAmbient(dt) {
    for (let i = 0; i < ambient.length; i++) {
      const m = ambient[i];
      m.ph += dt;
      m.x += (m.vx + Math.sin(m.ph * 0.9) * H * 0.02) * dt + (spec && spec.wind ? wind.x * dt * 0.6 : 0);
      m.y += (m.vy + (m.firefly ? Math.sin(m.ph * 1.3) * H * 0.02 : 0)) * dt;
      if (m.y > H + 12 || m.x > W + 12 || m.x < -14 || m.y < -14) ambient[i] = newMote(false);
    }
  }

  // ------------------------------------------------------------------ drawing
  function render() {
    if (!bg) return;
    x.setTransform(DPR, 0, 0, DPR, 0, 0);
    x.globalCompositeOperation = 'source-over'; x.globalAlpha = 1;
    const sh = shake > 0 ? (rnd() - 0.5) * H * 0.012 * (shake / 0.22) : 0;
    x.save(); x.translate(sh, sh * 0.5);
    x.drawImage(bg, 0, 0, W, H);
    if (spec && spec.ice) drawIce();
    for (const s of springs) drawSpring(s);
    // Shadows, then everything sorted by its feet.
    const objs = [];
    for (const c of critters) if (c.state !== 'hidden' && c.state !== 'in' && c.state !== 'jump') objs.push({ y: c.y, f: () => drawCritter(c) });
    for (const b of bushes) objs.push({ y: b.y, f: () => drawBush(b) });
    for (const s of shards) objs.push({ y: s.y, f: () => drawShard(s) });
    objs.push({ y: gogo.y - 2, f: drawGogo });
    objs.push({ y: chest.y, f: drawChest });
    for (const c of critters) if (c.state !== 'hidden' && c.state !== 'in' && c.state !== 'jump') shadow(c.x, c.y, c.w * 0.42 * (1 - Math.min(0.5, c.air / (H * 0.3))), c.h * 0.08);
    objs.sort((a, b) => a.y - b.y);
    for (const o of objs) o.f();
    drawRibbons();
    for (const c of critters) if (c.state === 'jump') drawCritter(c);
    drawAmbient();
    if (spec && spec.dark) drawDark();
    for (const c of critters) drawCritterUi(c);
    for (const b of bushes) drawBushEyes(b);
    drawHint();
    drawFlashes();
    drawLine();
    drawFx();
    drawFloats();
    x.restore();
  }

  function shadow(px, py, rx, ry) {
    x.save(); x.globalAlpha = 0.35; x.fillStyle = '#12081c';
    x.beginPath(); x.ellipse(px, py, Math.max(1, rx), Math.max(1, ry), 0, 0, Math.PI * 2); x.fill(); x.restore();
  }

  function drawCritter(c) {
    const a = art.critter[c.sp]; if (!a) return;
    const happy = c.state === 'happy' || c.state === 'wait' || c.state === 'jump';
    let img = a.c, hf = null;
    if (happy && a.happy.length) { hf = a.happy[Math.floor((T - c.st) * 3) % a.happy.length]; img = hf.c; }
    // Trembling: fast and small, less as the critter calms down.
    const hope = c.hope || 0;
    const tr = c.state === 'idle' || c.state === 'flee' ? c.fear * H * 0.004 * (1 + c.alarm * 3) * (1 - 0.6 * hope) : 0;
    const jx = Math.sin(T * 47 + c.phase) * tr, jy = Math.cos(T * 39 + c.phase) * tr * 0.5;
    const sq = c.squash > 0 ? Math.sin(c.squash * Math.PI) * 0.16 : 0;
    const crouch = c.crouch ? 0.14 : 0;
    const breathe = Math.sin(T * 2.4 + c.phase) * 0.02;
    // Looking up at a loop about to close: a little taller, on tiptoes.
    const sx = 1 + sq * 0.6 + crouch * 0.6 - breathe * 0.3 - hope * 0.05, sy = 1 - sq - crouch + breathe + hope * 0.1;
    const k = c.shrink ? 1 - c.shrink * 0.75 : 1;
    const w = c.w * sx * k, h = c.h * sy * k;
    const px = c.x + jx, py = c.y - c.lift + jy - hope * c.h * 0.06;
    x.save();
    if (c.shrink) x.globalAlpha = 1 - c.shrink;
    if (spec && spec.ice && c.state === 'idle') { x.translate(px, py); x.rotate(U.clamp(c.vx / (H * 2), -0.18, 0.18)); x.translate(-px, -py); }
    // A soft light behind a critter that was just calmed a step.
    if (c.glow > 0 || happy || hope > 0.02) {
      x.globalCompositeOperation = 'lighter';
      x.globalAlpha = (happy ? 0.55 : Math.max(c.glow * 0.5, hope * 0.3)) * (c.shrink ? 1 - c.shrink : 1);
      const gs = c.h * 1.8;
      x.drawImage(D.haloGreen, c.bx - gs / 2, c.by + jy - gs / 2, gs, gs);
      x.globalCompositeOperation = 'source-over'; x.globalAlpha = c.shrink ? 1 - c.shrink : 1;
    }
    x.translate(px, py);
    x.scale(c.face < 0 ? -1 : 1, 1);
    if (hf) { const fx = w / a.w, fy = h / a.h; x.drawImage(img, -w / 2 + hf.dx * fx, -h + hf.dy * fy, hf.w * fx, hf.h * fy); }
    else x.drawImage(img, -w / 2, -h, w, h);
    if (!happy && c.fear > 0.02) { x.globalAlpha *= c.fear; x.drawImage(a.fear, -w / 2, -h, w, h); x.globalAlpha = c.shrink ? 1 - c.shrink : 1; }
    if (c.dust && !happy) { x.globalAlpha = 0.55; x.drawImage(a.dust, -w / 2, -h, w, h); x.globalAlpha = 1; }
    if (c.squash > 0.7 && c.calm > 0) { x.globalAlpha = (c.squash - 0.7) * 2; x.drawImage(a.white, -w / 2, -h, w, h); x.globalAlpha = 1; }
    x.restore();
    if (c.dust && !happy) drawDustShards(c);
  }

  function drawDustShards(c) {
    if (!art.shard) return;
    const s = c.h * 0.32;
    x.save();
    for (let i = 0; i < 2; i++) {
      const ox = c.x + (i ? 0.18 : -0.22) * c.w * (c.face < 0 ? -1 : 1), oy = c.y - c.lift - c.h * (i ? 0.72 : 0.62);
      x.translate(ox, oy); x.rotate((i ? 0.5 : -0.4) + Math.sin(T * 2 + i) * 0.05);
      x.globalCompositeOperation = 'lighter'; x.globalAlpha = 0.5 + 0.2 * Math.sin(T * 4 + i);
      x.drawImage(D.haloRed, -s, -s, s * 2, s * 2);
      x.globalCompositeOperation = 'source-over'; x.globalAlpha = 1;
      x.drawImage(art.shard, -s * 0.4, -s * 0.5, s * 0.8, s * 0.8);
      x.setTransform(DPR, 0, 0, DPR, 0, 0);
    }
    x.restore();
  }

  function drawCritterUi(c) {
    if (c.state === 'hidden' || c.state === 'in' || c.state === 'enter') return;
    const top = c.y - c.lift - c.h * 1.02;
    // Calm pips: soft round lights that fill one by one.
    if (c.state === 'idle' || c.state === 'flee' || c.state === 'air') {
      const n = c.need, r = H * 0.0135 * (c.big ? 1.2 : c.baby ? 0.85 : 1), gap = r * 2.6;
      const x0 = c.x - (n - 1) * gap / 2;
      for (let i = 0; i < n; i++) {
        const px = x0 + i * gap, py = top - r;
        const on = i < c.calm;
        const pt = c.pipT[i] !== undefined ? T - c.pipT[i] : 9;
        const pop = on && pt < 0.35 ? 1 + U.hump(pt / 0.35) * 0.9 : 1;
        x.save();
        if (on) {
          x.globalCompositeOperation = 'lighter';
          x.drawImage(D.haloGreen, px - r * 3 * pop, py - r * 3 * pop, r * 6 * pop, r * 6 * pop);
          x.globalCompositeOperation = 'source-over';
          x.fillStyle = '#E2FFEE'; x.beginPath(); x.arc(px, py, r * 0.75 * pop, 0, Math.PI * 2); x.fill();
        } else {
          x.fillStyle = 'rgba(20,10,34,0.55)'; x.strokeStyle = 'rgba(226,255,238,0.75)'; x.lineWidth = Math.max(1, r * 0.22);
          x.beginPath(); x.arc(px, py, r * 0.8, 0, Math.PI * 2); x.fill(); x.stroke();
        }
        x.restore();
      }
    }
    if (c.mark) {
      const k = U.clamp((T - c.mark.t) / 0.25, 0, 1);
      const s = H * 0.05 * U.outBack(k);
      const px = c.x + c.w * 0.3 * (c.face < 0 ? -1 : 1), py = top - H * 0.04;
      x.save();
      x.fillStyle = c.mark.k === '!' ? 'rgba(255,214,110,0.95)' : 'rgba(246,234,208,0.95)';
      x.beginPath(); x.arc(px, py, s * 0.5, 0, Math.PI * 2); x.fill();
      x.fillStyle = '#2A1638'; x.font = `bold ${Math.round(s * 0.7)}px Cormorant, serif`; x.textAlign = 'center'; x.textBaseline = 'middle';
      x.fillText(c.mark.k, px, py + s * 0.04);
      x.restore();
    }
    // A shy critter getting nervous: a drop of sweat, before it runs.
    if (c.shy && c.alarm > 0.08 && c.state === 'idle') {
      const k = U.clamp(c.alarm / 0.42, 0, 1);
      const px = c.x - c.w * 0.32 * (c.face < 0 ? -1 : 1), py = c.y - c.lift - c.h * 0.95 + k * H * 0.01;
      x.save(); x.globalAlpha = 0.5 + 0.5 * k; x.fillStyle = '#9FD8FF'; x.strokeStyle = 'rgba(255,255,255,0.9)'; x.lineWidth = 1.2;
      const s = H * (0.016 + 0.012 * k);
      x.beginPath(); x.moveTo(px, py - s * 1.3); x.quadraticCurveTo(px + s, py, px, py + s * 0.6); x.quadraticCurveTo(px - s, py, px, py - s * 1.3); x.fill(); x.stroke();
      x.restore();
    }
    // In the dark, their eyes shine.
    if (spec && spec.dark && (c.state === 'idle' || c.state === 'flee' || c.state === 'air')) drawEyes(c.x, c.y - c.lift, c.w, c.h, c.sp, c.face, c.phase);
  }

  function drawEyes(fx0, fy0, w, h, sp, face, phase) {
    const blink = (T + phase) % 4.2 < 0.13;
    if (blink) return;
    const info = species(sp);
    x.save(); x.globalCompositeOperation = 'lighter';
    for (const [ex, ey] of info.eyes) {
      const ux = (face < 0 ? 1 - ex : ex) - 0.5;
      const px = fx0 + ux * w, py = fy0 - h + ey * h;
      const s = H * 0.035;
      x.globalAlpha = 0.8; x.drawImage(D.haloWhite, px - s, py - s, s * 2, s * 2);
      x.globalAlpha = 1; x.drawImage(D.white, px - s * 0.3, py - s * 0.3, s * 0.6, s * 0.6);
    }
    x.restore();
  }

  function drawBush(b) {
    const t = T - b.shakeT;
    const wob = t < 0.6 ? Math.sin(t * 40) * (1 - t / 0.6) * 0.06 : b.rustle && T - b.rustle < 0.5 ? Math.sin((T - b.rustle) * 30) * 0.02 : 0;
    x.save();
    x.translate(b.x, b.y);
    x.rotate(wob);
    if (b.flip) x.scale(-1, 1);
    shadowLocal(b.w * 0.42, b.h * 0.08);
    if (b.img) x.drawImage(b.img, -b.w / 2, -b.h, b.w, b.h);
    else { x.fillStyle = '#4a7a3a'; x.beginPath(); x.ellipse(0, -b.h * 0.4, b.w / 2, b.h * 0.45, 0, 0, Math.PI * 2); x.fill(); }
    if (cfg.region === 'snow' && b.img) { x.globalAlpha = 0.25; x.globalCompositeOperation = 'lighter'; x.drawImage(b.img, -b.w / 2, -b.h, b.w, b.h); }
    x.restore();
  }
  function shadowLocal(rx, ry) { x.save(); x.globalAlpha = 0.3; x.fillStyle = '#12081c'; x.beginPath(); x.ellipse(0, 0, rx, ry, 0, 0, Math.PI * 2); x.fill(); x.restore(); }

  function drawBushEyes(b) {
    if (!b.critter || !b.eyes || T - b.eyes > 0.7) return;
    const k = U.hump((T - b.eyes) / 0.7);
    x.save(); x.globalCompositeOperation = 'lighter'; x.globalAlpha = k;
    const py = b.y - b.h * 0.42, s = H * 0.03;
    for (const dx of [-0.07, 0.07]) {
      const px = b.x + dx * b.w;
      x.drawImage(D.haloWhite, px - s, py - s, s * 2, s * 2);
      x.drawImage(D.white, px - s * 0.3, py - s * 0.3, s * 0.6, s * 0.6);
    }
    x.restore();
  }

  function drawShard(s) {
    if (!art.shard) return;
    const h = s.h;
    x.save();
    x.translate(s.x, s.y);
    shadowLocal(h * 0.32, h * 0.07);
    x.globalCompositeOperation = 'lighter';
    x.globalAlpha = 0.35 + 0.15 * Math.sin(T * 2.2 + s.phase) + s.flash * 0.6;
    x.drawImage(D.haloRed, -h * 0.75, -h * 1.05, h * 1.5, h * 1.5);
    x.globalCompositeOperation = 'source-over'; x.globalAlpha = 1;
    x.rotate(s.tilt);
    x.drawImage(art.shard, -h * 0.5, -h * 0.98, h, h);
    if (s.flash > 0) { x.globalCompositeOperation = 'lighter'; x.globalAlpha = s.flash; x.drawImage(art.shard, -h * 0.5, -h * 0.98, h, h); }
    x.restore();
  }

  function drawSpring(s) {
    const pulse = 0.5 + 0.5 * Math.sin(T * 2.6 + s.phase);
    const rx = s.r * 1.25, ry = s.r * 0.45;
    x.save();
    // A small pool of green light set in the floor.
    x.fillStyle = 'rgba(16, 70, 44, 0.42)';
    x.beginPath(); x.ellipse(s.x, s.y, rx, ry, 0, 0, Math.PI * 2); x.fill();
    x.globalCompositeOperation = 'lighter';
    const r = s.r * (2.1 + pulse * 0.3);
    x.globalAlpha = 0.75; x.drawImage(D.haloGreen, s.x - r * 1.4, s.y - r * 0.55, r * 2.8, r * 1.1);
    x.globalAlpha = 0.95; x.drawImage(D.mint, s.x - rx, s.y - ry, rx * 2, ry * 2);
    x.strokeStyle = 'rgba(140, 255, 185, 0.9)'; x.lineWidth = Math.max(1.5, H * 0.006);
    x.globalAlpha = 0.6 + pulse * 0.4;
    x.beginPath(); x.ellipse(s.x, s.y, rx, ry, 0, 0, Math.PI * 2); x.stroke();
    // Ripples going out.
    for (let i = 0; i < 2; i++) {
      const k = (T * 0.55 + i * 0.5 + s.phase) % 1;
      x.globalAlpha = (1 - k) * 0.55;
      x.lineWidth = Math.max(1, H * 0.004 * (1 - k * 0.5));
      x.beginPath(); x.ellipse(s.x, s.y, rx * (1 + k * 0.9), ry * (1 + k * 0.9), 0, 0, Math.PI * 2); x.stroke();
    }
    // Little lights rising from it.
    for (let i = 0; i < 7; i++) {
      const k = ((T * 0.45 + i / 7 + s.phase) % 1);
      const px = s.x + Math.sin(i * 2.1 + T * 0.8) * rx * 0.6, py = s.y - k * H * 0.16;
      x.globalAlpha = Math.min(1, (1 - k) * 1.4) * 0.95;
      const ds = H * (0.018 + 0.006 * Math.sin(i * 1.7));
      x.drawImage(D.green, px - ds, py - ds, ds * 2, ds * 2);
    }
    x.restore();
  }

  function drawIce() {
    x.save();
    x.globalAlpha = 0.28;
    const g = x.createRadialGradient(floor.cx, floor.cy + floor.ry * 0.1, 0, floor.cx, floor.cy + floor.ry * 0.1, floor.rx);
    g.addColorStop(0, 'rgba(220,240,255,0.9)'); g.addColorStop(0.7, 'rgba(170,210,255,0.5)'); g.addColorStop(1, 'rgba(170,210,255,0)');
    x.fillStyle = g;
    x.beginPath(); x.ellipse(floor.cx, floor.cy + floor.ry * 0.1, floor.rx, floor.ry * 0.95, 0, 0, Math.PI * 2); x.fill();
    x.globalAlpha = 0.5; x.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 9; i++) {
      const px = floor.cx + Math.cos(i * 2.39) * floor.rx * 0.7 * ((i * 37) % 10) / 10;
      const py = floor.cy + floor.ry * 0.1 + Math.sin(i * 2.39) * floor.ry * 0.7 * ((i * 53) % 10) / 10;
      const k = 0.5 + 0.5 * Math.sin(T * 1.7 + i);
      const s = H * 0.02 * k;
      x.drawImage(D.white, px - s, py - s, s * 2, s * 2);
    }
    x.restore();
  }

  function drawGogo() {
    const f = gogoFrame(); if (!f) return;
    const k = gogo.h / 512;
    const bob = gogo.clip === 'idle' ? Math.sin(T * 1.5) * H * 0.0025 : 0;
    shadow(gogo.x, gogo.y - 2, gogo.h * 0.16, gogo.h * 0.03);
    x.drawImage(f, gogo.x - (f.width * k) / 2, gogo.y - 483 * k + bob, f.width * k, f.height * k);
    if (gogo.glow > 0.02) {
      const s = H * (0.12 + 0.02 * Math.sin(T * 9));
      x.save(); x.globalCompositeOperation = 'lighter'; x.globalAlpha = gogo.glow * (line.charged ? 1 : 0.85);
      x.drawImage(line.charged ? D.haloGold : D.haloGreen, handX() - s, handY() - s, s * 2, s * 2);
      x.restore();
    }
  }

  function drawChest() {
    const st = chest.state, t = T - chest.t;
    let im = art.chest.open;
    if (st === 'closing') im = t < 0.14 ? art.chest.open : t < 0.34 ? art.chest.half : art.chest.closed;
    else if (st === 'closed') im = art.chest.closed;
    else if (st === 'opening') im = t < 0.16 ? art.chest.closed : t < 0.34 ? art.chest.half : art.chest.open;
    if (!im) return;
    const bump = chest.bump > 0 ? Math.sin(chest.bump * Math.PI) * 0.05 : 0;
    const w = chest.w * (1 + bump), h = chest.h * (1 - bump * 0.6);
    shadow(chest.x, chest.y - 3, chest.w * 0.46, chest.h * 0.06);
    x.drawImage(im, chest.x - w / 2, chest.y - h, w, h);
    const glow = Math.max(chest.glow, st === 'open' ? 0.18 + 0.1 * Math.sin(T * 2) : 0);
    if (art.chest.glow && st === 'open' && glow > 0.01) {
      x.save(); x.globalCompositeOperation = 'lighter'; x.globalAlpha = Math.min(1, glow);
      x.drawImage(art.chest.glow, chest.x - w / 2, chest.y - h, w, h);
      x.restore();
    }
  }

  function drawRibbons() {
    for (const c of critters) {
      if (!c.mate || c.lead || c.state === 'in' || c.state === 'hidden') continue;
      const m = c.mate; if (m.state === 'in') continue;
      const ax = c.bx, ay = c.by + c.h * 0.15, bx = m.bx, by = m.by + m.h * 0.15;
      const calm = (c.calm + m.calm) / (c.need + m.need);
      x.save();
      x.lineCap = 'round';
      x.globalCompositeOperation = 'lighter';
      x.strokeStyle = `rgba(255,${Math.round(150 + 100 * calm)},${Math.round(190 - 80 * calm)},0.35)`; x.lineWidth = H * 0.018;
      x.beginPath(); x.moveTo(ax, ay); x.quadraticCurveTo((ax + bx) / 2, Math.max(ay, by) + H * 0.04 + Math.sin(T * 2) * H * 0.006, bx, by); x.stroke();
      x.globalCompositeOperation = 'source-over';
      x.strokeStyle = calm > 0.99 ? '#B6FFD0' : '#FFB3CF'; x.lineWidth = H * 0.006;
      x.stroke();
      x.restore();
    }
  }

  function drawAmbient() {
    x.save(); x.globalCompositeOperation = 'lighter';
    for (const m of ambient) {
      x.globalAlpha = m.firefly ? 0.35 + 0.45 * (0.5 + 0.5 * Math.sin(m.ph * 2.3)) : 0.55;
      const s = m.s * (m.firefly ? 2.4 : 1.6);
      x.drawImage(m.img, m.x - s, m.y - s, s * 2, s * 2);
    }
    x.restore();
  }

  function drawDark() {
    const k = 0.5;
    dk.setTransform(DPR * k, 0, 0, DPR * k, 0, 0);
    dk.globalCompositeOperation = 'source-over';
    dk.clearRect(0, 0, W, H);
    dk.fillStyle = 'rgba(6,4,20,0.9)'; dk.fillRect(0, 0, W, H);
    dk.globalCompositeOperation = 'destination-out';
    const cut = (px, py, r, a = 1) => { dk.globalAlpha = a; dk.drawImage(D.lightCut, px - r, py - r, r * 2, r * 2); };
    cut(gogo.x, gogo.y - gogo.h * 0.4, H * 0.32, 0.9);
    cut(chest.x, chest.y - chest.h * 0.5, H * 0.3, 0.75 + chest.glow * 0.25);
    if (gogo.glow > 0.05) cut(handX(), handY(), H * 0.2, gogo.glow);
    for (const s of springs) cut(s.x, s.y, H * 0.2, 0.9);
    const p = line.pts;
    for (let i = 0; i < p.length; i += 3) cut(p[i].x, p[i].y, H * 0.15, 0.85);
    if (ptr.down && mode === 'play') cut(ptr.x, ptr.y, H * 0.2, 0.9);
    for (const f of flashes) { const c = U.polyCentre(f.poly); const kk = 1 - (T - f.t0) / 0.9; cut(c.x, c.y, H * 0.35 * kk + H * 0.1, kk); }
    for (const c of critters) if (c.state === 'happy' || c.state === 'wait' || c.state === 'jump') cut(c.bx, c.by, H * 0.2, 0.9);
    for (const f of line.fade) { const kk = 1 - (T - f.t0) / 0.4; for (let i = 0; i < f.pts.length; i += 5) cut(f.pts[i].x, f.pts[i].y, H * 0.12, kk * 0.7); }
    dk.globalAlpha = 1;
    x.drawImage(dark, 0, 0, W, H);
  }

  function strokeLine(pts, alpha, charged, widthK = 1) {
    if (pts.length < 2) return;
    const n = pts.length;
    const total = pts[n - 1].s - pts[0].s;
    const fadeLen = Math.min(H * 0.25, total * 0.35);
    const passes = [
      { w: H * 0.05 * widthK, col: charged ? 'rgba(255,214,110,0.16)' : 'rgba(57,255,106,0.14)', add: true },
      { w: H * 0.022 * widthK, col: charged ? 'rgba(255,232,150,0.5)' : 'rgba(57,255,106,0.5)', add: true },
      { w: H * 0.008 * widthK, col: charged ? '#FFFBEA' : '#E2FFEE', add: false },
    ];
    x.save(); x.lineCap = 'round'; x.lineJoin = 'round';
    const CH = 6;
    for (const ps of passes) {
      x.globalCompositeOperation = ps.add ? 'lighter' : 'source-over';
      x.strokeStyle = ps.col; x.lineWidth = ps.w;
      for (let i = 0; i < n - 1; i += CH) {
        const j = Math.min(n - 1, i + CH);
        const s = pts[i].s - pts[0].s;
        const a = fadeLen > 1 ? U.clamp(s / fadeLen, 0.05, 1) : 1;
        x.globalAlpha = a * alpha;
        x.beginPath(); x.moveTo(pts[i].x, pts[i].y);
        for (let k = i + 1; k <= j; k++) x.lineTo(pts[k].x, pts[k].y);
        x.stroke();
      }
    }
    x.restore();
  }

  function drawLine() {
    for (const f of line.fade) strokeLine(f.pts, 1 - (T - f.t0) / 0.4, f.charged);
    const p = line.pts;
    if (p.length > 1) {
      strokeLine(p, 1, line.charged);
      // Where the loop is about to close: a soft light that grows as the finger comes closer.
      if (near.k > 0.02) {
        x.save(); x.globalCompositeOperation = 'lighter';
        const s = H * (0.05 + 0.09 * near.k) * (1 + 0.12 * Math.sin(T * 10));
        x.globalAlpha = Math.min(1, 0.25 + near.k * 1.2);
        x.drawImage(line.charged ? D.haloGold : D.haloGreen, near.x - s, near.y - s, s * 2, s * 2);
        x.drawImage(line.charged ? D.haloGold : D.haloGreen, near.x - s * 0.6, near.y - s * 0.6, s * 1.2, s * 1.2);
        const w = s * 0.26;
        x.drawImage(D.white, near.x - w, near.y - w, w * 2, w * 2);
        x.restore();
      }
      // A bright head and a few motes where the finger is.
      const h = p[p.length - 1];
      x.save(); x.globalCompositeOperation = 'lighter';
      const s = H * (0.05 + 0.01 * Math.sin(T * 14));
      x.drawImage(line.charged ? D.haloGold : D.haloGreen, h.x - s, h.y - s, s * 2, s * 2);
      x.drawImage(D.white, h.x - s * 0.3, h.y - s * 0.3, s * 0.6, s * 0.6);
      x.restore();
      if (rnd() < 0.5) fx.push({ x: h.x, y: h.y, vx: (rnd() - 0.5) * H * 0.1, vy: -H * (0.04 + rnd() * 0.08), ay: 0, drag: 1, t0: T, life: 0.5 + rnd() * 0.4, size: H * 0.012, img: line.charged ? D.gold : D.green });
    }
  }

  function drawFlashes() {
    for (const f of flashes) {
      const k = (T - f.t0) / 0.9;
      const p = f.poly;
      x.save();
      x.beginPath(); x.moveTo(p[0], p[1]);
      for (let i = 2; i < p.length; i += 2) x.lineTo(p[i], p[i + 1]);
      x.closePath();
      x.globalCompositeOperation = 'lighter';
      x.globalAlpha = (1 - k) * (f.ok ? 0.38 : 0.12);
      x.fillStyle = f.charged ? '#FFD66E' : '#39FF6A';
      x.fill();
      x.globalAlpha = (1 - k) * (f.ok ? 1 : 0.5);
      x.lineJoin = 'round'; x.strokeStyle = f.charged ? '#FFF4C8' : '#E2FFEE'; x.lineWidth = H * 0.012 * (1 - k * 0.7);
      x.stroke();
      x.restore();
    }
  }

  function drawFx() {
    x.save(); x.globalCompositeOperation = 'lighter';
    for (const p of fx) {
      if (T < p.t0) continue;
      const k = (T - p.t0) / p.life;
      if (p.kind === 'heart') {
        x.globalCompositeOperation = 'source-over';
        x.globalAlpha = 1 - k * k;
        x.fillStyle = '#FF8FBF';
        U.heartPath(x, p.x, p.y, p.size * (0.8 + 0.4 * U.hump(Math.min(1, k * 3))));
        x.fill();
        x.strokeStyle = 'rgba(255,255,255,0.7)'; x.lineWidth = 1; x.stroke();
        x.globalCompositeOperation = 'lighter';
        continue;
      }
      x.globalAlpha = 1 - k;
      const s = p.size * (1 - k * 0.5);
      x.drawImage(p.img, p.x - s, p.y - s, s * 2, s * 2);
    }
    x.restore();
  }

  function drawFloats() {
    for (const f of floats) {
      if (T < f.t0) continue;
      const k = (T - f.t0) / 1.4;
      const py = f.y - U.outCubic(k) * H * 0.08;
      x.save();
      x.globalAlpha = k < 0.75 ? 1 : 1 - (k - 0.75) / 0.25;
      if (f.img) { const s = H * 0.09 * U.outBack(Math.min(1, k * 4)); x.drawImage(f.img, f.x - s / 2, py - s, s, s); }
      if (f.text) {
        const fs = Math.round(H * (f.big ? 0.06 : 0.055));
        x.font = `bold ${fs}px Cormorant, serif`; x.textAlign = 'center'; x.textBaseline = 'middle';
        x.lineWidth = fs * 0.16; x.strokeStyle = 'rgba(30,14,44,0.85)'; x.lineJoin = 'round';
        const tx = f.img ? f.x + H * 0.07 : f.x;
        x.strokeText(f.text, tx, py - (f.img ? H * 0.05 : 0)); x.fillStyle = f.col; x.fillText(f.text, tx, py - (f.img ? H * 0.05 : 0));
      }
      x.restore();
    }
  }

  function drawHint() {
    if (!hint) return;
    const t = T - hint.t0;
    const fade = Math.min(1, t * 3) * Math.min(1, (hint.dur - t) * 2);
    if (hint.path) {
      const pts = hint.path;
      const pass = 1.7;
      const k = Math.min(1, (t % pass) / (pass * 0.85));
      const upto = Math.max(2, Math.floor(k * pts.length));
      x.save();
      x.globalAlpha = 0.85 * fade;
      x.setLineDash([H * 0.018, H * 0.016]); x.lineDashOffset = -T * H * 0.2;
      x.lineCap = 'round'; x.lineJoin = 'round';
      x.strokeStyle = 'rgba(226,255,238,0.9)'; x.lineWidth = H * 0.007;
      x.beginPath(); x.moveTo(pts[0].x, pts[0].y);
      for (let i = 1; i < upto; i++) x.lineTo(pts[i].x, pts[i].y);
      x.stroke();
      x.setLineDash([]);
      // The ghost finger at the head of the path.
      const h = pts[upto - 1];
      x.globalCompositeOperation = 'lighter';
      const s = H * 0.06;
      x.drawImage(D.haloWhite, h.x - s, h.y - s, s * 2, s * 2);
      x.globalCompositeOperation = 'source-over';
      x.strokeStyle = 'rgba(255,255,255,0.95)'; x.lineWidth = H * 0.006;
      x.beginPath(); x.arc(h.x, h.y, H * 0.03, 0, Math.PI * 2); x.stroke();
      x.restore();
    }
    if (hint.tapAt) {
      const p = hint.tapAt;
      const k = (t % 1) / 1;
      x.save(); x.globalAlpha = fade;
      x.strokeStyle = 'rgba(255,255,255,0.9)'; x.lineWidth = H * 0.006;
      x.beginPath(); x.arc(p.x, p.y, H * (0.03 + 0.08 * k), 0, Math.PI * 2); x.globalAlpha = fade * (1 - k); x.stroke();
      x.globalAlpha = fade; x.beginPath(); x.arc(p.x, p.y, H * 0.028 * (1 - 0.3 * U.hump(k)), 0, Math.PI * 2); x.stroke();
      x.restore();
    }
  }

  // ------------------------------------------------------------------ public
  return {
    start,
    step(dt) { if (mode === 'load') return; update(Math.min(dt, 0.05)); render(); },
    /** Where Gogo's speech bubble goes (above her hat). */
    anchor() { return { x: gogo.x + H * 0.02, y: gogo.y - gogo.h * 0.9 }; },
    hint() { if (mode === 'play') { showHint(false); progressT = T; } },
    pointer(type, px, py, id = 1) { if (type === 'down') onDown(id, px, py); else if (type === 'move') onMove(id, px, py); else onUp(id, px, py); },
    get mode() { return mode; },
    get T() { return T; },
    debug() {
      return {
        mode, ri, W, H, floor, twists: spec && spec.twists, chest: { x: chest.x, y: chest.y, w: chest.w, h: chest.h },
        critters: critters.map((c) => ({ sp: c.sp, x: c.x, y: c.y, bx: c.bx, by: c.by, r: c.r, state: c.state, calm: c.calm, need: c.need, dust: c.dust, big: c.big, baby: c.baby, mate: c.mate ? critters.indexOf(c.mate) : -1, bush: c.bush ? bushes.indexOf(c.bush) : -1, hop: c.hop, shy: c.shy })),
        bushes: bushes.map((b) => ({ x: b.x, y: b.y, h: b.h, w: b.w, has: !!b.critter })),
        shards: shards.map((s) => ({ x: s.x, y: s.y - s.h * 0.32, r: s.r })),
        springs: springs.map((s) => ({ x: s.x, y: s.y, r: s.r })),
        line: line.pts.length, near: { k: near.k, x: near.x, y: near.y }, hope: critters.map((c) => c.hope || 0),
        events: events.slice(),
      };
    },
    plan: () => planHint(),
    _pendingLines: null,
  };
})();
