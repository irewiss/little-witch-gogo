'use strict';
/**
 * Start-up and the link to the app. In the app, window.GogoApp is RescueActivity's bridge: it hands over the town's
 * settings and saves each round (critters into the Pen, hearts, gifts). Opened in a plain browser (tests, previews),
 * a stand-in plays the same rounds and saves nothing.
 */
const TEST = /[?&]test\b/.test(location.search);

const Bridge = (() => {
  const app = window.GogoApp;
  const parse = (s) => { try { return JSON.parse(s); } catch (e) { return null; } };
  // ---- The browser stand-in.
  const owned = new Set();
  const hearts = {};
  const mock = {
    round(i, rescued) {
      const items = [];
      for (const sp of rescued) {
        const name = (window.__cfg.residents.find((r) => r.id === sp) || {}).name || sp;
        if (!owned.has(sp) && !(window.__cfg.owned || []).includes(sp)) { owned.add(sp); items.push({ kind: 'new', id: sp, name }); }
        else { hearts[sp] = (hearts[sp] || 0) + 1; items.push({ kind: 'heart', id: sp, name, hearts: hearts[sp] % 3, need: 3 }); }
      }
      return { items, xp: 60 };
    },
    finish() {
      const c = window.__cfg;
      return {
        xp: c.replay ? 0 : 150,
        critters: [...owned],
        snacks: c.replay ? [] : [{ id: 'moonmint_tea', name: 'Moonmint tea', n: 1, icon: 'item_moonmint' }, { id: 'acorn_cookie', name: 'Acorn cookie', n: 1, icon: 'item_acorn' }],
        mats: (c.materials || []).slice(0, 2).map((m) => ({ id: m.id, name: m.name, n: m.id === (c.materials[0] || {}).id ? 2 : 1, icon: m.icon })),
      };
    },
  };
  return {
    config() { return app ? parse(app.config()) : window.__testConfig; },
    round(i, rescued, found) {
      const sps = rescued.map((r) => r.sp);
      if (app) return parse(app.round(JSON.stringify({ round: i, rescued: sps, found })));
      return mock.round(i, sps);
    },
    finish() { return app ? parse(app.finish('{}')) : mock.finish(); },
    seen(t) { if (app) app.seen(t); },
    haptic(k) { if (app) app.haptic(k); },
    close() { if (app) app.close(); else console.log('[rescue] close'); },
    again() { if (app) app.again(); else location.reload(); },
  };
})();

(function boot() {
  const SOUNDS = {
    tap: 'sfx_tap', page: 'sfx_page2', found: 'sfx_found', wake: 'sfx_wake', spell: 'sfx_spell', glass: 'pro_sfx_glass',
    whoosh: 'sfx_whoosh', creak: 'sfx_creak', make: 'sfx_make', blip: 'pro_blip_gogo',
  };
  async function go() {
    const cfg = Bridge.config();
    if (!cfg) { console.log('[rescue] no config'); return; }
    window.__cfg = cfg;
    A.init(cfg);
    UI.init(cfg, { hint: () => G.hint(), close: () => Bridge.close() });
    for (const k in SOUNDS) A.load(k, `raw/${SOUNDS[k]}.ogg`);
    await G.start(cfg, document.getElementById('game'));
    A.music('raw/music_witch_lullaby.ogg', 0.42);
    if (cfg.place.amb) A.ambience(`raw/${cfg.place.amb}.ogg`, 0.45);
    setTimeout(() => UI.fadeIn(), 50);
    window.__ready = true;
    if (TEST) return;
    let last = performance.now();
    const frame = (now) => {
      const dt = Math.min(0.05, Math.max(0, (now - last) / 1000));
      last = now;
      G.step(dt);
      requestAnimationFrame(frame);
    };
    requestAnimationFrame(frame);
  }
  // Android's Back: the "leave?" card first, Back again leaves.
  window.rescueBack = () => UI.leave();
  document.addEventListener('visibilitychange', () => { if (document.hidden) A.pauseAll(); else A.resumeAll(); });
  // Tests drive the clock and the finger themselves.
  window.__R = {
    step(ms, n = 1) { for (let i = 0; i < n; i++) G.step(ms / 1000); },
    pointer: (t, x, y) => G.pointer(t, x, y),
    debug: () => G.debug(),
    plan: () => G.plan(),
  };
  if (document.readyState === 'complete') go(); else window.addEventListener('load', go);
})();
