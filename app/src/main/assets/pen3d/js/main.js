// Boot and the main loop.
import * as THREE from 'three';
import { E, CAM, initEngine, applyCam, toScreen } from './engine.js';
import { VIEWER } from './camera.js';
import { initTextures, TX } from './tex.js';
import { FX } from './fx.js';
import { AU } from './audio.js';
import { buildWorld, updateWorld, freeSpot, xz, PU, PV, W } from './world.js';
import { Critter, CR, IDS } from './critters.js';
import { CTX, HOOK, updatePen, buildBall, updateBall, buildCannonMark } from './pen.js';
import { FOOD, buildTray } from './food.js';
import * as RINGM from './ring.js';
import { UI } from './ui.js';
import { TOYS, buildToys, updateToys } from './toys.js';
import { BED } from './bed.js';
import { WISH } from './wish.js';
import { initInput, updateInput } from './input.js';
import { S, loadState, saveNow } from './state.js';
import { CLOCK, tickWaits, tickTweens, rnd, $ } from './util.js';

async function boot() {
  const bar = $('loadbar'), setP = k => bar.style.width = Math.round(k * 100) + '%';
  loadState();
  const hot = window.claude?.hot; if (hot && hot.data && hot.data.S) Object.assign(S, hot.data.S);
  try { await document.fonts.load('700 40px Corm'); } catch (e) { }
  initEngine($('c')); CAM.onFit = was => { VIEWER.resized(was); if (RINGM.M.f.length) VIEWER.reframe(RINGM.matchZoom()); }; initTextures(); FX.init(); buildWorld(); RINGM.buildRing(); buildBall(); buildCannonMark(); buildToys(); WISH.photos();
  HOOK.ring = RINGM; HOOK.food = FOOD; HOOK.ui = UI; HOOK.toys = TOYS; HOOK.ctx = CTX; HOOK.wish = WISH; HOOK.bed = BED;
  const ids = (S.owned && S.owned.length ? IDS.filter(i => S.owned.includes(i)) : IDS);
  for (const id of ids) { const [x, z] = freeSpot(); new Critter(id, x, z); }
  for (const c of CR.list) c.beltOn(c.id === S.champ);
  BED.done = k => { for (const h of k === 'bed' ? ['bed'] : ['bedlist', 'bed']) if (!S.hints[h]) UI.done(h); }; BED.build({ ring: RINGM, toys: TOYS, wish: WISH });
  // wait for every picture (critters, toys, snacks) and every sound
  let pics = 0, sounds = 0; const upd = () => setP(pics * .55 + sounds * .45);
  THREE.DefaultLoadingManager.onProgress = (u, a, b) => { pics = a / b; upd(); };
  const picsDone = new Promise(r => { THREE.DefaultLoadingManager.onLoad = r; setTimeout(r, 15000); });
  const soundsDone = AU.preload(k => { sounds = k; upd(); });
  UI.init(); buildTray(); initInput($('c')); WISH.init();
  await Promise.all([picsDone, soundsDone]); setP(1);
  AU.mute = S.mute;
  $('load').classList.add('ready'); $('loadtxt').textContent = 'Tap to open the chest';
  window.claude?.hot?.snapshot?.(() => ({ S: { crit: S.crit, champ: S.champ, matches: S.matches, hints: S.hints, mute: S.mute, wishes: S.wishes, present: S.present, hats: S.hats, bed: S.bed } }));
  addEventListener('pagehide', saveNow); document.addEventListener('visibilitychange', () => { if (document.hidden) saveNow(); AU.pause(document.hidden); });
  requestAnimationFrame(loop);
  $('load').addEventListener('pointerdown', async () => {
    await AU.start(); AU.play('sfx_creak', .6); AU.play('kds_shield_cast', .35, .9);
    $('load').classList.add('gone'); FX.flash('#ffd98a', .9, 1.1); setTimeout(() => $('load').remove(), 900);
    VIEWER.open();
    setTimeout(() => UI.hint('throw'), 1800);
    setTimeout(() => UI.hint('bed'), 45000); setTimeout(() => UI.hint('tower'), 90000);
  }, { once: true });
}

let last = performance.now(), fpsT = 0, frames = 0, fireT = 0;
const TURBO = +(new URLSearchParams(location.search).get('turbo') || 1); // tests only: several game steps per drawn frame
function step(real) {
  const dt = real * CLOCK.scale; CLOCK.t += dt;
  tickWaits(); tickTweens();
  for (const c of CR.list) c.update(dt, CTX);
  updatePen(dt); FOOD.update(dt); updateBall(dt); RINGM.updateRing(dt); updateToys(dt); BED.update(dt); WISH.update(dt); updateWorld(dt, CLOCK.t, CR.list.reduce((n, c) => n + (c.mode === 'dance'), 0));
  // a few fireflies along the far fence
  if ((fireT -= dt) <= 0) { fireT = .7; const f = xz(rnd(-PU, PU), rnd(-PV - .6, -PV + 1.6)); FX.p({ x: f.x, y: rnd(.8, 2.6), z: f.z, add: 1, color: '#e6ffa8', size: rnd(.1, .16), life: rnd(4, 7), hold: .7, fadeIn: 1, wob: 1.4, vy: rnd(-.05, .1) }); }
  FX.update(dt);
}
function loop(now) {
  requestAnimationFrame(loop);
  const real = Math.min(.05, (now - last) / 1000); last = now;
  for (let i = 0; i < TURBO; i++) step(real);
  updateInput(real); VIEWER.update(real, RINGM.M.f.map(f => f.c)); applyCam(real); UI.update(real);
  E.r.render(E.scene, E.cam);
  // a slower phone gets fewer pixels
  fpsT += real; frames++; if (fpsT > 2.5) { const fps = frames / fpsT; fpsT = 0; frames = 0; if (fps < 38 && E.q > .6) { E.q = Math.max(.6, E.q - .2); E.r.setPixelRatio(Math.min(devicePixelRatio || 1, 2) * E.q); E.r.setSize(E.W, E.H, false); } }
}
window.PEN = { E, CAM, CR, CLOCK, S, RINGM, FOOD, W, UI, TOYS, WISH, BED, CTX, VIEWER, toScreen };
boot().catch(e => { console.error(e); const t = $('loadtxt'); if (t) t.textContent = 'Something went wrong: ' + e.message; });
