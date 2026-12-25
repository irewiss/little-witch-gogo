// Snacks: drag one from the basket into the pen (or tap it). Critters race for it, catch it in the air,
// and each snack does something silly. The food in the chest refills itself, so there is no counting.
import * as THREE from 'three';
import { toonMat, ink } from './look.js';
import { E, VIEW, RIGHT, screenToFloor, toScreen, ppm } from './engine.js';
import { TX } from './tex.js';
import { FX } from './fx.js';
import { AU, buzz } from './audio.js';
import { CR } from './critters.js';
import { HOOK } from './pen.js';
import { groundAt, freeSpot, clampPen, tex, W } from './world.js';
import { rec, saveSoon } from './state.js';
import { clamp, rnd, pick, chance, TAU, $, CLOCK } from './util.js';

export const FOODS = [
  { id: 'acorn', name: 'Acorn', img: 'img/food/acorn.webp', what: 'Crunchy. Hearts!' },
  { id: 'moonmint', name: 'Moonmint', img: 'img/food/moonmint.webp', what: 'Calm. Time for a nap.' },
  { id: 'star_anise', name: 'Star anise', img: 'img/food/star_anise.webp', what: 'SPICY! Zoomies, then fire.' },
  { id: 'gigglecap', name: 'Gigglecap', img: 'img/food/gigglecap.webp', what: 'Giggles. They spread!' },
  { id: 'cloud_wool', name: 'Cloud fluff', img: 'img/food/cloud_wool.webp', what: 'Puffs up like a balloon.' },
  { id: 'cake', name: 'Big cake', what: 'A party for everyone.' },
  { id: 'shake', name: 'Power shake', what: 'Muscles! Stronger in the ring.' },
];
const G = 22, LIVE = [];
const loaded = {};
export function model(id) {
  if (id === 'cake') {
    const g = new THREE.Group(), cream = toonMat({ color: '#fff3e6', roughness: .6 }), pink = toonMat({ color: '#ff8fbf', roughness: .5 }), choc = toonMat({ color: '#7a4a2a', roughness: .7 });
    const a = new THREE.Mesh(new THREE.CylinderGeometry(.62, .66, .34, 28), choc); a.position.y = .17; const b = new THREE.Mesh(new THREE.CylinderGeometry(.64, .64, .08, 28), cream); b.position.y = .37;
    const c = new THREE.Mesh(new THREE.CylinderGeometry(.44, .48, .3, 28), pink); c.position.y = .56; const d = new THREE.Mesh(new THREE.CylinderGeometry(.46, .46, .06, 28), cream); d.position.y = .73;
    for (let i = 0; i < 8; i++) { const ch = new THREE.Mesh(new THREE.SphereGeometry(.07, 10, 8), toonMat({ color: '#e8243c', roughness: .3 })); const an = i / 8 * TAU; ch.position.set(Math.cos(an) * .36, .8, Math.sin(an) * .36); g.add(ch); }
    const cd = new THREE.Mesh(new THREE.CylinderGeometry(.035, .035, .26), toonMat({ color: '#7fd6f2' })); cd.position.y = .9; const fl = new THREE.Mesh(new THREE.SphereGeometry(.06, 8, 8).scale(1, 1.6, 1), new THREE.MeshBasicMaterial({ color: '#ffd46a', toneMapped: false })); fl.position.y = 1.08; g.add(a, b, c, d, cd, fl);
    return ink(g, .03);
  }
  if (id === 'shake') {
    const g = new THREE.Group(), glass = toonMat({ color: '#d8f0ff', transparent: true, opacity: .55, roughness: .1 }), milk = toonMat({ color: '#ff9a4a', roughness: .4, emissive: '#5a2000' });
    const cup = new THREE.Mesh(new THREE.CylinderGeometry(.22, .17, .55, 20, 1, true), glass); cup.position.y = .28; const m = new THREE.Mesh(new THREE.CylinderGeometry(.2, .16, .46, 20), milk); m.position.y = .24;
    const top = new THREE.Mesh(new THREE.SphereGeometry(.21, 16, 10, 0, TAU, 0, Math.PI / 2), toonMat({ color: '#fff6ea' })); top.position.y = .55;
    const straw = new THREE.Mesh(new THREE.CylinderGeometry(.025, .025, .5), toonMat({ color: '#ff4f9a' })); straw.position.set(.07, .75, 0); straw.rotation.z = -.3;
    const band = new THREE.Mesh(new THREE.TorusGeometry(.2, .03, 6, 20), toonMat({ color: '#ffd34a', metalness: .7, roughness: .3 })); band.rotation.x = Math.PI / 2; band.position.y = .3; g.add(cup, m, top, straw, band); return ink(g, .03);
  }
  const f = FOODS.find(f => f.id === id), t = loaded[id] || (loaded[id] = tex(f.img)); const geo = new THREE.PlaneGeometry(.62, .62); geo.translate(0, .31, 0);
  const m = new THREE.Mesh(geo, new THREE.MeshBasicMaterial({ map: t, transparent: true, alphaTest: .35, toneMapped: false })); m.quaternion.copy(E.cam.quaternion); return m;
}
// pictures for the basket buttons of the two foods drawn in 3D
const icons = {};
export function iconFor(id) { return icons[id] || (icons[id] = makeIcon(id)); }
function makeIcon(id) {
  const f = FOODS.find(f => f.id === id); if (f.img) return f.img;
  const S = 160, sc = new THREE.Scene(), cam = new THREE.OrthographicCamera(-.85, .85, .85, -.85, .1, 20); cam.position.copy(VIEW).multiplyScalar(8); cam.lookAt(0, .5, 0);
  sc.add(new THREE.HemisphereLight('#ffffff', '#c8b8e0', 1.5)); const dl = new THREE.DirectionalLight('#ffffff', 1.75); dl.position.set(3, 6, 2); sc.add(dl); const m = model(id); if (id === 'shake') m.scale.setScalar(1.3); sc.add(m);
  const rt = new THREE.WebGLRenderTarget(S, S, { colorSpace: THREE.SRGBColorSpace }); const R = E.r, old = R.getClearAlpha(); R.setClearColor(0x000000, 0); R.setRenderTarget(rt); R.clear(); R.render(sc, cam); R.setRenderTarget(null); R.setClearAlpha(old);
  const px = new Uint8Array(S * S * 4); R.readRenderTargetPixels(rt, 0, 0, S, S, px); const c = document.createElement('canvas'); c.width = c.height = S; const g = c.getContext('2d'), im = g.createImageData(S, S);
  for (let y = 0; y < S; y++) im.data.set(px.subarray((S - 1 - y) * S * 4, (S - y) * S * 4), y * S * 4); for (let i = 0; i < im.data.length; i += 4) for (let k = 0; k < 3; k++) im.data[i + k] = 255 * Math.pow(im.data[i + k] / 255, 1 / 2.2); g.putImageData(im, 0, 0); rt.dispose(); return c.toDataURL();
}

export const FOOD = {
  live: LIVE, held: null,
  // toss a snack from the front of the view to a floor point (x, z); onto = a critter that will catch it
  toss(id, x, z, onto = null) {
    const m = model(id); E.scene.add(m); const tt = .6, sx = x + VIEW.x * 5, sz = z + VIEW.z * 5, sy = 4.5;
    const f = { id, m, x: sx, y: sy, z: sz, vx: (x - sx) / tt, vz: (z - sz) / tt, vy: (0 - sy + .5 * G * tt * tt) / tt, st: 'fly', bites: id === 'cake' ? 6 : 1, eaters: [], t: 0, onto, big: id === 'cake' };
    // a critter that wished for this snack gets it: its neighbours keep their paws off
    const w = HOOK.wish && HOOK.wish.cur; if (w && w.what === id && Math.hypot(w.c.x - x, w.c.z - z) < 3.2) f.onto = f.own = w.c;
    LIVE.push(f); AU.whoosh(.35); return f;
  },
  // a snack that flies out of something (the piñata) and lands where it lands
  spawn(id, x, y, z, vx, vy, vz) { const m = model(id); E.scene.add(m); const f = { id, m, x, y, z, vx, vy, vz, st: 'fly', bites: 1, eaters: [], t: 0, onto: null, big: false }; LIVE.push(f); return f; },
  update(dt) {
    for (let i = LIVE.length - 1; i >= 0; i--) {
      const f = LIVE[i]; f.t += dt;
      if (f.st === 'fly') {
        f.vy -= G * dt; f.x += f.vx * dt; f.y += f.vy * dt; f.z += f.vz * dt; f.m.rotation.z = f.big || f.id === 'shake' ? 0 : f.t * 8;
        if (f.id !== 'cake' && f.id !== 'shake') { f.m.quaternion.copy(E.cam.quaternion); f.m.rotateZ(f.t * 9); }
        // a critter under it jumps and catches it
        if (!f.big && f.vy < 0) for (const c of CR.list) { if ((f.own && c !== f.own) || c.busy || !c.root.visible || c.mode === 'held' || c.mode === 'fly' || c.mode === 'sleep') continue;
          if (((f.onto === c && !f.own) || Math.hypot(c.x - f.x, c.z - f.z) < .75) && f.y < c.y + c.size + 1.1 && f.y > c.y + c.size * .3) { this.caught(f, c); break; } }
        if (f.st === 'fly') { const [gy] = groundAt(f.x, f.z); if (f.y <= gy) { f.y = gy; f.st = 'ground'; AU.thud(.25); FX.dust(f.x, f.z, 4, gy, .6); f.m.quaternion.copy(E.cam.quaternion); if (f.id === 'cake' || f.id === 'shake') f.m.rotation.set(0, 0, 0); this.call(f); } }
      } else if (f.st === 'ground') { if (f.t > 25 && !f.eaters.length) { f.st = 'gone'; } }
      if (f.st === 'gone') { E.scene.remove(f.m); LIVE.splice(i, 1); continue; }
      f.m.position.set(f.x, f.y, f.z); const s = f.big ? .55 + .45 * f.bites / 6 : 1; f.m.scale.setScalar(s);
    }
  },
  // critters nearby notice it and race over
  call(f) {
    const max = f.big ? 7 : 3, own = f.own && f.own.wish === f.id && !f.own.busy && f.own.mode !== 'held' && f.own.mode !== 'fly' ? f.own : null;
    if (!own && f.own && f.own.wish === f.id && (f.tries = (f.tries || 0) + 1) < 9) { setTimeout(() => f.st === 'ground' && this.call(f), 700); return; } // the one that wished for it has its paws full: keep it warm
    if (own && (f.tries = (f.tries || 0) + 1) < 9) setTimeout(() => f.st === 'ground' && !f.eaters.length && this.call(f), 3000); // called again if something got in its way
    const cand = own ? [own] : CR.list.filter(c => !c.busy && c.root.visible && (c.mode === 'idle' || c.mode === 'walk' || c.mode === 'dance' || c.mode === 'sit') && Math.hypot(c.x - f.x, c.z - f.z) < (f.big ? 14 : 8))
      .sort((a, b) => Math.hypot(a.x - f.x, a.z - f.z) - Math.hypot(b.x - f.x, b.z - f.z)).slice(0, max);
    cand.forEach((c, i) => setTimeout(() => {
      if (f.st === 'gone' || c.busy) return; c.say(f.big ? pick(['CAKE!', 'Cake cake cake!', 'Party!']) : '!', 'say big', .9); c.squash(-4);
      const a = f.big ? i / max * TAU : Math.atan2(c.z - f.z, c.x - f.x), r = f.big ? .95 : .45;
      c.goTo(f.x + Math.cos(a) * r, f.z + Math.sin(a) * r, c2 => this.arrive(f, c2), 1.9);
    }, 120 + i * 160));
  },
  arrive(f, c) {
    if (f.st === 'gone' || (!f.big && f.eaters.length)) { c.say(pick(['Aww...', 'Too slow!', 'Hmph.']), 'say', 1.2); c.set('idle', 1); return; }
    f.eaters.push(c); c.face = (f.x - c.x) - (f.z - c.z) > 0 ? 1 : -1; c.food = f; c.set('eat', f.big ? 1.6 : 1.1); AU.crunch();
  },
  caught(f, c) {
    f.st = 'gone'; c.vy = 0; c.launch(0, 5.5, 0, 0); c.spinV = 0; c.food = { id: f.id, caught: 1 };
    FX.text(pick(['Nice catch!', 'Gulp!', 'Caught it!']), c.x, c.y + c.size + .6, c.z, 'boing', 1); AU.play('pro_sfx_glow_tap', .6, 1.3); buzz(10);
    setTimeout(() => { c.food = c.food || { id: f.id }; this.effect(c, { id: f.id, caught: 1 }); }, 450);
  },
  // what each snack does
  effect(c, f) {
    if (!f) return; const id = f.id;
    if (f.m && !f.big) { f.st = 'gone'; }
    if (f.big) { f.bites--; f.eaters = f.eaters.filter(e => e !== c); if (f.bites <= 0) f.st = 'gone'; }
    HOOK.wish && HOOK.wish.did(c, id);
    const r = rec(c.id); r.hearts = (r.hearts || 0) + 1; r.fed = Date.now(); saveSoon(); c.pep = 90; HOOK.ui && HOOK.ui.fedOnce();
    const head = () => [c.x, c.y + c.size + .3, c.z];
    if (id === 'acorn') { c.hearts(4); c.say(pick(['Crunchy!', 'Yum!', pick(c.word)])); AU.play('pro_sfx_glow_tap', .5, 1.1); c.squash(-5); }
    if (id === 'moonmint') { c.hearts(2); c.say('*yawn*'); setTimeout(() => { if (c.mode === 'idle') c.set('sleep', 8); }, 700); AU.play('pro_sfx_glow_swell', .4, 1.2, 0, .3, 0, 2); }
    if (id === 'star_anise') { c.spicy = 6; c.pep = 150; c.say('SPICY!!!', 'say big', 1.4); FX.flash('#ff5a2a', .25, .4); AU.play('kds_elem', .3, 1.5); c.set('zoom', 4.2); c.tx = null; FX.smoke(...head(), 5, '#ffffff'); }
    if (id === 'gigglecap') { c.set('giggle', 4.5); AU.play('pro_sfx_glow_tap', .5, 1.5);
      for (const o of CR.list) if (o !== c && !o.busy && (o.mode === 'idle' || o.mode === 'walk') && Math.hypot(o.x - c.x, o.z - c.z) < 3) setTimeout(() => { if (o.mode === 'idle' || o.mode === 'walk') o.set('giggle', rnd(2, 3.5)); }, rnd(400, 1400)); }
    if (id === 'cloud_wool') { c.set('float', 5); c.balloon = 0; AU.play('kds_suck', .3, .8, 0, .3, 0, 1.4); c.say(pick(['Whoaaa!', 'I can fly!', pick(c.word) + '?!']), 'say big'); }
    if (id === 'cake') { c.hearts(3); c.hatOn(45); FX.confetti(c.x, c.y + c.size, c.z, 18, .6); c.say(pick(['Party!', 'Yum yum!', pick(c.word)])); if (f.bites === 0) { FX.banner('Party!', 'party', 1.3); AU.play('sfx_wake', .5); } }
    if (id === 'shake') { c.buff = 25; c.pep = 150; c.set('flex', 2.6); c.say('POWER!', 'say big', 1.4); AU.play('kds_cast', .3, 1.2); FX.flare(c.x, c.y + c.size * .5, c.z, 3, '#ffb03a', .6, .9); FX.ring(c.x, .05, c.z, 1.5, '#ffb03a', .5, .8); }
  },
};

// ---------- the basket (DOM): drag a snack out, or tap one ----------
export function buildTray() {
  const el = $('tray');
  el.innerHTML = FOODS.map(f => `<button class="food" data-id="${f.id}" aria-label="${f.name}"><img alt="" src="${iconFor(f.id)}"><span>${f.name}</span></button>`).join('');
  let drag = null; const ghost = $('ghost');
  el.addEventListener('pointerdown', e => {
    const b = e.target.closest('.food'); if (!b) return; e.preventDefault(); e.stopPropagation(); AU.start();
    drag = { id: b.dataset.id, x0: e.clientX, y0: e.clientY, moved: false, pid: e.pointerId, b }; b.classList.add('on'); ghost.src = b.querySelector('img').src; b.setPointerCapture(e.pointerId);
    $('foodtip').textContent = FOODS.find(f => f.id === drag.id).what; $('foodtip').classList.add('show');
  });
  el.addEventListener('pointermove', e => {
    if (!drag || e.pointerId !== drag.pid) return; const d = Math.hypot(e.clientX - drag.x0, e.clientY - drag.y0); if (d > 12) drag.moved = true;
    if (drag.moved) { FOOD.held = FOOD.held || {}; FOOD.held.sx = e.clientX; FOOD.held.sy = e.clientY; ghost.hidden = false; ghost.style.transform = `translate(${e.clientX}px,${e.clientY}px) translate(-50%,-70%) scale(1.25)`; }
  });
  const end = e => {
    if (!drag || e.pointerId !== drag.pid) return; const d = drag; drag = null; FOOD.held = null; d.b.classList.remove('on'); ghost.hidden = true; $('foodtip').classList.remove('show');
    const R = el.getBoundingClientRect(), overTray = d.moved && e.clientY > R.top - 6 && e.clientX > R.left - 6 && e.clientX < R.right + 6; // back in the basket: changed your mind
    if (e.type === 'pointercancel' || overTray) return;
    let x, z, onto = null;
    if (d.moved) { const p = screenToFloor(e.clientX, e.clientY, 0); [x, z] = clampPen(p.x, p.z, .6); onto = HOOK.pickAt ? HOOK.pickAt(e.clientX, e.clientY) : null; if (onto) { x = onto.x; z = onto.z; } }
    else { // a tap: toss it near the middle of the view, where critters are
      const p = screenToFloor(innerWidth / 2, innerHeight * .48, 0); const cs = CR.list.filter(c => !c.busy && c.root.visible && Math.hypot(c.x - p.x, c.z - p.z) < 6);
      const c = cs.length ? pick(cs) : null; [x, z] = clampPen((c ? c.x : p.x) + rnd(-1.5, 1.5), (c ? c.z : p.z) + rnd(-1.5, 1.5), .9); }
    FOOD.toss(d.id, x, z, onto);
  };
  el.addEventListener('pointerup', end); el.addEventListener('pointercancel', end);
}
