// Wishes: now and then one critter dreams of something and shows it in a bubble, as a picture: a snack, the
// trampoline, the pond, a pat... Grant three wishes and a present drops into the pen, with a hat inside.
// Only one wish at a time, no countdown, nothing lost when it goes unanswered.
import { VIEWER } from './camera.js';
import * as THREE from 'three';
import { toonMat, ink } from './look.js';
import { E, VIEW, toScreen, ppm } from './engine.js';
import { FX } from './fx.js';
import { AU, buzz } from './audio.js';
import { CR } from './critters.js';
import { FOODS, iconFor } from './food.js';
import { HATS, hatPic, hatMesh } from './hats.js';
import { HOOK } from './pen.js';
import { TRAMP, POND, CANNON, SEESAW, DISCO, RING, BLOCKS, xz } from './world.js';
import { S, saveSoon } from './state.js';
import { rnd, pick, clamp, chance, CLOCK, tween, wait, back, easeIO, lerp, shuffle, $ } from './util.js';

const HEART = 'data:image/svg+xml,' + encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><path d="M32 55C6 38 6 13 20 11c7-1 10 4 12 8 2-4 5-9 12-8 14 2 14 27-12 44z" fill="#ff6f9f" stroke="#5a1a3a" stroke-width="4" stroke-linejoin="round"/><path d="M17 21c2-4 5-5 8-4" fill="none" stroke="#fff" stroke-width="4" stroke-linecap="round"/></svg>');
const ICON = { pet: HEART };
export const WISH = {
  cur: null, next: 14, box: null, NEED: 3,
  // small pictures of the real toys, photographed in the pen before the critters move in
  photos() {
    const shot = (id, o, h, y) => {
      const N = 128, cam = new THREE.OrthographicCamera(-h / 2, h / 2, h / 2, -h / 2, .1, 400); cam.position.set(o.x, y, o.z).addScaledVector(VIEW, 120); cam.quaternion.copy(E.cam.quaternion);
      const rt = new THREE.WebGLRenderTarget(N, N, { samples: 4 }); E.r.setRenderTarget(rt); E.r.clear(); E.r.render(E.scene, cam); E.r.setRenderTarget(null);
      const px = new Uint8Array(N * N * 4); E.r.readRenderTargetPixels(rt, 0, 0, N, N, px); rt.dispose(); const c = document.createElement('canvas'); c.width = c.height = N; const g = c.getContext('2d'), im = g.createImageData(N, N);
      for (let r = 0; r < N; r++) im.data.set(px.subarray((N - 1 - r) * N * 4, (N - r) * N * 4), r * N * 4); const d = im.data; // the picture comes back in linear light
      for (let i = 0; i < d.length; i += 4) { for (let k = 0; k < 3; k++) { const v = d[i + k] / 255; d[i + k] = 255 * (v <= .0031308 ? v * 12.92 : 1.055 * Math.pow(v, 1 / 2.4) - .055); } d[i + 3] = 255; } g.putImageData(im, 0, 0); ICON[id] = c.toDataURL();
    };
    shot('tramp', TRAMP, 2.7, .3); shot('water', POND, 3.9, .1); shot('cannon', CANNON, 2.7, .8); shot('seesaw', SEESAW, 3.3, .4); shot('disco', DISCO, 4.4, .1); shot('ring', RING, 5.2, .7);
  },
  init() { for (const f of FOODS) ICON[f.id] = iconFor(f.id); this.hud(); if (S.present) setTimeout(() => this.dropBox(), 2500); for (const id in S.hats) if (CR.byId[id] && HATS[S.hats[id]]) CR.byId[id].wear(S.hats[id]); },
  hud(pop) { const el = $('wishes'), n = S.wishes || 0; el.innerHTML = [0, 1, 2].map(i => `<i class="${i < n ? 'on' : ''}${pop === i ? ' pop' : ''}"></i>`).join('') + `<b class="${S.present ? 'full' : ''}"></b>`; },
  // may this critter make a wish now?
  start() {
    const T = $('tray').getBoundingClientRect(), seen = c => { const [x, y] = toScreen(c.x, c.y + c.size * .5, c.z); return x > 20 && x < innerWidth - 20 && y > 20 && y < innerHeight - 14 && !(x > T.left - 24 && x < T.right + 24 && y > T.top - 24); }; // only one you can see and reach
    const pool = CR.list.filter(c => !(S.bed || {})[c.id] && seen(c) && !c.busy && c.root.visible && !c.carry && !c.on && (c.mode === 'idle' || c.mode === 'walk')); if (!pool.length) return false; const last = this.last || {};
    const c = pick(pool.filter(c => c.id !== last.c).length ? pool.filter(c => c.id !== last.c) : pool), first = !S.hints.wish;
    const opts = [...FOODS.map(f => f.id).filter(i => i !== 'cake'), ...(first ? [] : ['pet', 'tramp', 'cannon', 'seesaw', 'disco', 'ring', 'pet', 'tramp', 'cannon', ...(c.d.swim ? ['water', 'water', 'water'] : [])])].filter(o => o !== last.what);
    const what = first ? 'acorn' : pick(opts); const el = document.createElement('div'); el.className = 'wish'; el.innerHTML = `<img alt="" src="${ICON[what]}" class="${ICON[what].startsWith('img') || what === 'pet' || what === 'shake' ? 'cut' : ''}">`; $('pops').appendChild(el);
    this.cur = { c, what, el, t: 0 }; this.last = { c: c.id, what }; c.wish = what; c.plan = null; c.set('idle', 1.5); c.squash(-5); AU.play('pro_sfx_glow_tap', .45, 1.5); HOOK.ui.hint('wish'); return true;
  },
  drop() { const w = this.cur; if (!w) return; this.cur = null; w.c.wish = null; w.el.classList.add('out'); setTimeout(() => w.el.remove(), 350); this.next = rnd(12, 22); },
  // something happened to a critter; was it what it wished for?
  did(c, what) {
    const w = this.cur; if (!w || w.c !== c || w.what !== what) return; const [x, y] = toScreen(c.x, c.y + c.size, c.z); this.drop(); HOOK.ui.done('wish');
    c.hearts(7); c.happy = 3; FX.ring(c.x, c.y + .06, c.z, 1.8, '#ffd873', .6, .9); FX.text(pick(['Just what I wanted!', 'Yes! Thank you!', 'Best day ever!']), 0, 0, 0, 'say big', 1.6, c); AU.play('sfx_found', .6); buzz(20);
    this.lastC = c; if (S.present) return; const slot = (S.wishes || 0); S.wishes = Math.min(this.NEED, slot + 1); saveSoon();
    // a heart flies up to the counter
    const f = document.createElement('img'); f.src = HEART; f.className = 'flyheart'; document.body.appendChild(f); const r = $('wishes').children[Math.min(slot, 2)].getBoundingClientRect(); f.animate([{ transform: `translate(${x}px,${y}px) scale(.6)` }, { transform: `translate(${x}px,${y - 46}px) scale(1.5)`, offset: .35 }, { transform: `translate(${r.x + r.width / 2}px,${r.y + r.height / 2}px) scale(.8)` }], { duration: 900, easing: 'cubic-bezier(.5,0,.4,1)' }).onfinish = () => { f.remove(); this.hud(slot); AU.play('pro_sfx_glow_tap', .6, 1 + slot * .2); if (S.wishes >= this.NEED) { S.wishes = 0; S.present = 1; saveSoon(); setTimeout(() => { this.hud(); this.dropBox(); }, 700); } };
  },
  // ---------- the present ----------
  dropBox() {
    if (this.box) return; const p = xz(1.6, 1.9), g = new THREE.Group(), body = new THREE.Mesh(new THREE.BoxGeometry(.9, .7, .9).translate(0, .35, 0), toonMat({ color: '#8f7ff0' })), lid = new THREE.Group(); g.position.set(p.x, 9, p.z);
    lid.add(new THREE.Mesh(new THREE.BoxGeometry(1.02, .2, 1.02), toonMat({ color: '#a597ff' }))); for (const s of [-1, 1]) { const b = new THREE.Mesh(new THREE.TorusGeometry(.17, .065, 8, 18), toonMat({ color: '#ffd873' })); b.position.set(s * .15, .24, -s * .15); b.rotation.y = Math.PI / 4; lid.add(b); } lid.position.y = .76;
    for (const [w, d] of [[.2, .93], [.93, .2]]) g.add(new THREE.Mesh(new THREE.BoxGeometry(w, .7, d).translate(0, .355, 0), toonMat({ color: '#ffd873' }))); for (const [w, d] of [[.2, 1.05], [1.05, .2]]) { const m = new THREE.Mesh(new THREE.BoxGeometry(w, .22, d), toonMat({ color: '#ffd873' })); lid.add(m); }
    g.add(body, lid); ink(g); E.scene.add(g); VIEWER.show(p.x, p.z); const B = this.box = { g, lid, x: p.x, z: p.z, t: 0, ready: false }; AU.whoosh(.4);
    tween(.75, k => { g.position.y = 9 * (1 - k * k); }).then(async () => { FX.dust(p.x, p.z, 12, 0, 1.2); AU.thud(.6); buzz(20); for (const c of CR.list) { const dx = c.x - p.x, dz = c.z - p.z, d = Math.hypot(dx, dz) || 1; if (c.busy || (c.mode !== 'idle' && c.mode !== 'walk')) continue; if (d < 2) c.launch(dx / d * 4.5, 5.5, dz / d * 4.5); else if (d < 5) { c.squash(-5); c.happy = 1.5; } } await tween(.35, k => g.scale.set(1 + .18 * Math.sin(k * Math.PI), 1 - .28 * Math.sin(k * Math.PI), 1 + .18 * Math.sin(k * Math.PI))); B.ready = true; BLOCKS.push(B.block = [p.x, p.z, 1.1]); HOOK.ui.hint('gift'); });
  },
  boxHit(sx, sy) { const B = this.box; if (!B || !B.ready) return false; const [x, y] = toScreen(B.x, .45, B.z); return Math.hypot(sx - x, sy - y) < Math.max(34, ppm() * .8); },
  async open() {
    const B = this.box; if (!B || !B.ready) return; B.ready = false; HOOK.ui.done('gift'); AU.play('pro_sfx_paper_grab', .7, 1.1); buzz(15);
    await tween(.55, k => { B.g.rotation.z = Math.sin(k * 26) * .09 * k; B.g.scale.set(1 + k * .12, 1 - k * .16, 1 + k * .12); });
    B.g.rotation.z = 0; B.g.scale.setScalar(1); const lid = B.lid; tween(.8, k => { lid.position.set(k * 1.6, .76 + Math.sin(k * 2.6) * 2.6, k * 1.2); lid.rotation.z = -k * 5; lid.scale.setScalar(1 - k * k); });
    FX.flare(B.x, .9, B.z, 5, '#ffe9a0', .6, 1); FX.confetti(B.x, 1, B.z, 80, 1); AU.play('sfx_wake', .7, 1.05); AU.clap(6); buzz(40);
    // a hat nobody wears yet, for the last critter whose wish came true (or for a friend without one)
    const worn = Object.values(S.hats || {}), left = Object.keys(HATS).filter(h => !worn.includes(h)), id = pick(left.length ? left : Object.keys(HATS)); const free = c => c && c.root.visible && !(S.hats || {})[c.id], c = free(this.lastC) ? this.lastC : pick(CR.list.filter(free).length ? CR.list.filter(free) : CR.list);
    const h = hatMesh(id, 1.1); h.quaternion.copy(E.cam.quaternion); E.scene.add(h); await tween(.7, k => { h.position.set(B.x, .8 + back(k) * 1.5, B.z); h.scale.setScalar(.3 + .7 * back(k)); });
    FX.banner(`<small>NEW HAT</small><b>${HATS[id].name}</b><i>for ${c.name}</i>`, 'small hat', 2.4); await wait(1); const x0 = h.position.x, y0 = h.position.y, z0 = h.position.z; AU.whoosh(.3);
    await tween(.6, k => { const e = easeIO(k); h.position.set(lerp(x0, c.x, e), lerp(y0, c.y + c.size * .9, e) + Math.sin(k * Math.PI) * 1.2, lerp(z0, c.z, e)); h.scale.setScalar(1 - k * .4); });
    E.scene.remove(h); c.wear(id); (S.hats = S.hats || {})[c.id] = id; S.present = 0; saveSoon(); c.squash(-6); c.hearts(5); c.say(pick(['How do I look?', 'So fancy!', 'It fits!']), 'say big', 1.6); AU.play('sfx_make', .5); this.hud(); HOOK.ui.refreshRoster();
    await tween(.4, k => B.g.scale.setScalar(1 - k)); E.scene.remove(B.g); BLOCKS.splice(BLOCKS.indexOf(B.block), 1); this.box = null; this.next = rnd(10, 16);
  },
  update(dt) {
    const w = this.cur, match = HOOK.ring && !HOOK.ring.idle();
    if (!w) { if (!match && !this.box && S.hints.feed && !HOOK.ui.lessonOn() && (this.next -= dt) <= 0) { if (!this.start()) this.next = 2; } }
    else {
      w.t += dt; const c = w.c, show = !match && c.root.visible; w.el.classList.toggle('hide', !show); if (show) { const [x0, y] = toScreen(c.x, c.y + c.size + .12, c.z), x = clamp(x0, 34, innerWidth - 34); /* out of sight, it waits at the edge */ w.el.style.transform = `translate(${(x / E.pk).toFixed(1)}px,${(clamp(y, 62, innerHeight - 16) / E.pk).toFixed(1)}px)`; }
      if (w.t > 75 && c.mode !== 'held') this.drop();
    }
    const B = this.box; if (B && B.ready) { B.t += dt; const k = (B.t % 2.2) / 2.2; B.g.rotation.z = k < .25 ? Math.sin(k * 75) * .06 : 0; if (k < .25 && !B.hopped) { B.hopped = 1; } }
  },
};
