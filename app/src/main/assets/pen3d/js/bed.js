// Bedtime: the mushroom house on the left. A critter dropped on it (or thrown into it) goes to bed and stays there, so the
// player decides how many are out. A tap on the house opens the list. S.bed keeps who is in bed, between visits too.
// Everybody comes out for a match; afterwards the sleepers walk home by themselves.
import * as THREE from 'three';
import { E, VIEW, RIGHT, toScreen, ppm } from './engine.js';
import { FX } from './fx.js';
import { AU, buzz } from './audio.js';
import { CR } from './critters.js';
import { HOUSE, billboard, freeSpot, blocked, inPen, xz } from './world.js';
import { S, saveSoon } from './state.js';
import { tween, wait, clamp, damp, rnd, pick, shuffle, chance, CLOCK, $, esc } from './util.js';

const HH = 2.35, ASPECT = 347 / 332, INK = '#3a1a2a';
const door = { ...xz(HOUSE.u + .1, HOUSE.v + .75) }; // where they go in and out
let mesh, maps, over = 0, bump = 0, bumpV = 0, zT = 1, waking = 0;
let ring, toys, wish; // handed over by main.js

// the painted mushroom, with a door and two round windows; the windows glow while somebody sleeps inside
function paint(img, lit) {
  const c = document.createElement('canvas'); c.width = 694; c.height = 664; const g = c.getContext('2d'); g.drawImage(img, 0, 0, 694, 664); g.lineJoin = g.lineCap = 'round';
  const glass = (x, y, r) => {
    if (lit) { const h = g.createRadialGradient(x, y, r * .6, x, y, r * 2.1); h.addColorStop(0, '#ffd97acc'); h.addColorStop(1, '#ffd97a00'); g.fillStyle = h; g.beginPath(); g.arc(x, y, r * 2.1, 0, 7); g.fill(); }
    const f = g.createRadialGradient(x, y + r * .3, 2, x, y, r); if (lit) { f.addColorStop(0, '#fff6c4'); f.addColorStop(1, '#ffb84a'); } else { f.addColorStop(0, '#6f6aa8'); f.addColorStop(1, '#4b4684'); }
    g.beginPath(); g.arc(x, y, r, 0, 7); g.fillStyle = f; g.fill(); g.lineWidth = 24; g.strokeStyle = INK; g.stroke(); g.lineWidth = 12; g.strokeStyle = '#c98a4a'; g.stroke();
    g.lineWidth = 9; g.strokeStyle = '#8a5428'; g.beginPath(); g.moveTo(x - r + 5, y); g.lineTo(x + r - 5, y); g.moveTo(x, y - r + 5); g.lineTo(x, y + r - 5); g.stroke();
  };
  glass(400, 178, 52); glass(134, 160, 44);
  const arch = p => { g.beginPath(); g.moveTo(272 - p, 640); g.lineTo(272 - p, 490); g.arc(345, 490, 73 + p, Math.PI, 0); g.lineTo(418 + p, 640); g.closePath(); };
  arch(16); g.fillStyle = '#c98a4a'; g.fill(); g.lineWidth = 11; g.strokeStyle = INK; g.stroke(); arch(0); g.fillStyle = '#7a4fa8'; g.fill(); g.lineWidth = 8; g.stroke();
  g.strokeStyle = '#5e3a86'; g.lineWidth = 6; for (const x of [308, 345, 382]) { g.beginPath(); g.moveTo(x, x === 345 ? 426 : 438); g.lineTo(x, 632); g.stroke(); }
  g.fillStyle = '#ffd873'; g.beginPath(); g.arc(345, 500, 30, 0, 7); g.fill(); g.fillStyle = '#7a4fa8'; g.beginPath(); g.arc(358, 492, 25, 0, 7); g.fill(); // a moon on the door
  g.beginPath(); g.arc(398, 566, 9, 0, 7); g.fillStyle = '#ffd873'; g.fill(); g.lineWidth = 5; g.strokeStyle = INK; g.stroke();
  const t = new THREE.CanvasTexture(c); t.colorSpace = THREE.SRGBColorSpace; t.anisotropy = 4; return t;
}

const inside = c => c.mode === 'bed';
const calm = () => ring.idle();
export const BED = {
  inside, isBed: id => !!S.bed[id],
  out: () => CR.list.filter(c => !S.bed[c.id]).length,
  lively() { return this.out() > CR.list.length / 2; }, // critters only start matches by themselves while most of them are up
  build(hooks) {
    ({ ring, toys, wish } = hooks); mesh = billboard('img/pen/mushroom_stool.webp', HH, HOUSE.x, HOUSE.z, ASPECT);
    new THREE.ImageLoader().load('img/pen/mushroom_stool.webp', img => { maps = [paint(img, 0), paint(img, 1)]; });
    for (const c of CR.list) if (S.bed[c.id]) tuck(c);
    this.initPanel();
  },
  // is this point of the screen on the house?
  hit(sx, sy, pad = 0) { const [x, y] = toScreen(HOUSE.x, 0, HOUSE.z), k = ppm(); return Math.abs(sx - x) < HH * ASPECT * .5 * k + pad && sy < y + 6 + pad && sy > y - HH * k - pad; },
  // the player drops or throws a critter in; false when the house stays shut (during a match)
  drop(c) {
    if (!calm()) { S.bed[c.id] = 1; saveSoon(); c.say('After the match!', 'say big'); return false; }
    S.bed[c.id] = 1; saveSoon(); if (c.wish) wish.drop(); enter(c); FX.text('Good night!', HOUSE.x, HH + .2, HOUSE.z, 'boing', 1.2); buzz(15); this.done && this.done('bed'); return true;
  },
  // from the list: off to bed on foot, as soon as it has finished what it is doing
  send(c) { if (S.bed[c.id]) return; S.bed[c.id] = 1; saveSoon(); c.homeT = 0; if (c.wish) wish.drop(); if (!calm() || c.busy) return; if (c.mode === 'conga' || c.on || c.carry) toys.release(c); if (c.mode === 'walk') c.set('idle'); c.mt = Math.min(c.mt, rnd(.1, 1.6)); if (chance(.3)) c.say(pick(['*yawn*', 'Bedtime!', 'So sleepy...'])); },
  wake(c, after = 0) {
    if (!S.bed[c.id]) return; delete S.bed[c.id]; saveSoon(); if (!inside(c)) { if (c.goingHome) { c.goingHome = 0; c.set('idle', .3); } return; }
    waking++; wait(after).then(() => { waking--; if (!inside(c) || S.bed[c.id]) return; const [x, z] = freeSpot(30, (x, z) => { const d = Math.hypot(x - door.x, z - door.z); return d > 1.5 && d < 6; }), tt = .8; out(c, door.x, door.z); c.launch((x - c.x) / tt, 8.8, (z - c.z) / tt, 0); c.say(pick(['Good morning!', '*yawn*', 'Is it morning?', pick(c.word)])); AU.whoosh(.15); bumpV += 2; });
  },
  // how many stay out: whoever is already where it should be doesn't move, and the champion is the last to go to bed
  keep(n) {
    const up = shuffle(CR.list.filter(c => !S.bed[c.id])).sort((a, b) => (S.champ === a.id) - (S.champ === b.id)), down = shuffle(CR.list.filter(c => S.bed[c.id]));
    if (up.length > n) up.slice(0, up.length - n).forEach(c => this.send(c)); else down.slice(0, n - up.length).forEach((c, i) => this.wake(c, i * .12));
  },
  // a match starts: they all tumble out in front of the door
  callOut() {
    const L = CR.list.filter(inside); if (!L.length) return; bumpV += 5; FX.smoke(door.x, .8, door.z, 8, '#efe6f6'); AU.whoosh(.4);
    L.forEach((c, i) => { let x = door.x, z = door.z; for (let k = 0; k < 12; k++) { const p = xz(HOUSE.u + rnd(.2, 2.6), HOUSE.v + rnd(.4, 2.4)); if (inPen(p.x, p.z, .6) && !blocked(p.x, p.z, .2)) { x = p.x; z = p.z; break; } } out(c, x, z); c.squash(-5); if (i < 2) c.say(i ? 'I\'m awake!' : 'A match?!', 'say big'); });
  },
  // asked by a critter that wonders what to do next
  wantsHome(c) { return !!S.bed[c.id] && calm(); },
  goHome(c) { c.goingHome = 1; c.through = c.homeT > 5; /* stuck behind the ring: straight across it */ c.goTo(door.x, door.z, c2 => { if (S.bed[c2.id] && calm()) enter(c2); }, 1.7); },
  // the roof: a critter thrown at it goes to bed, any other bounces off
  roof(c) { if (c.thrown && this.drop(c)) return; const a = rnd(-1, 1); c.vy = 6; c.vx = RIGHT.x * 3 + VIEW.x * (2 + a); c.vz = RIGHT.z * 3 + VIEW.z * (2 + a); c.squash(5); bumpV -= 3; AU.thud(.3); },
  hover(on) { over = on ? 1 : 0; },
  update(dt) {
    if (!mesh) return; const n = CR.list.filter(inside).length; if (maps) mesh.material.map = maps[n ? 1 : 0];
    bumpV += (-bump * 180 - bumpV * 11) * dt; bump += bumpV * dt; this.big = damp(this.big || 0, over, 14, dt); const br = n ? Math.sin(CLOCK.t * 1.5) * .018 : 0, k = 1 + this.big * .1;
    mesh.scale.set(k * (1 - bump * .35 - br * .5), k * (1 + bump * .35 + br), 1);
    if (n && (zT -= dt) <= 0) { zT = 2.6; FX.text(pick(['z', 'z', 'Zz']), HOUSE.x + RIGHT.x * rnd(-.5, .7), 1.9, HOUSE.z + RIGHT.z * rnd(-.5, .7), 'zz', 1.8); }
    if (!calm()) return; // the ones who can't find the way home are fetched after a while
    for (const c of CR.list) { if (!S.bed[c.id] || inside(c)) { c.homeT = 0; continue; } if (c.busy || c.mode === 'held' || c.mode === 'fly') continue; if ((c.homeT = (c.homeT || 0) + dt) > 16) { FX.smoke(c.x, c.y + c.size * .5, c.z, 5, '#efe6f6'); toys.release(c); tuck(c); } }
  },
  // ---------- the list ----------
  initPanel() {
    $('bedclose').onclick = () => { $('bed').hidden = true; };
    $('bedchips').querySelectorAll('button').forEach(b => b.onclick = () => { AU.play('sfx_click', .6); this.keep(b.dataset.n === 'all' ? CR.list.length : +b.dataset.n); this.refresh(); });
  },
  open() { $('bed').hidden = false; AU.play('sfx_creak', .35, 1.2); this.done && this.done('bedlist'); this.refresh(true); },
  refresh(build) {
    const el = $('bedlist'); if (build) { el.innerHTML = CR.list.map(c => `<button data-id="${c.id}"><img alt="" src="img/critters/${c.id}/idle_01.webp"><b>${esc(c.name)}</b></button>`).join('');
      el.querySelectorAll('button').forEach(b => b.onclick = () => { const c = CR.byId[b.dataset.id]; if (S.bed[c.id]) { this.wake(c); AU.play('pro_sfx_glow_tap', .45, 1.3); } else { this.send(c); AU.play('sfx_tap', .6, .8); } this.refresh(); }); }
    el.querySelectorAll('button').forEach(b => { const z = !!S.bed[b.dataset.id]; b.classList.toggle('zz', z); b.setAttribute('aria-pressed', z); });
    const n = this.out(), all = CR.list.length; $('bedcount').textContent = n === all ? 'Everyone is out' : n ? `${n} out, ${all - n} in bed` : 'Everyone is in bed';
    $('bedchips').querySelectorAll('button').forEach(b => b.classList.toggle('on', n === (b.dataset.n === 'all' ? all : +b.dataset.n)));
  },
};
function out(c, x, z) { c.x = x; c.z = z; c.y = 0; c.busy = false; c.plan = null; c.goingHome = 0; c.homeT = 0; c.root.visible = true; c.set('idle', rnd(.3, 1)); c.sqv = .6; }
function tuck(c) { c.goingHome = 0; c.busy = true; c.plan = null; c.done = null; c.through = false; c.thrown = 0; c.trail = 0; c.vx = c.vy = c.vz = 0; c.spinA = c.restA = c.lean = 0; c.balloon = 0; c.orbOn(false); c.pomOn(false); c.x = door.x; c.z = door.z; c.y = 0; c.root.scale.setScalar(1); c.root.visible = c.shadow.visible = false; c.set('bed'); }
// through the door, getting smaller
function enter(c) {
  toys.release(c); c.goingHome = 0; c.busy = true; c.vx = c.vy = c.vz = 0; c.set('wait'); const x = c.x, y = c.y, z = c.z;
  tween(.28, k => { c.x = x + (HOUSE.x - x) * k; c.z = z + (HOUSE.z - z) * k; c.y = y * (1 - k) + .3 * k + Math.sin(k * Math.PI) * .4; c.root.scale.setScalar(1 - .75 * k); }).then(() => { tuck(c); bumpV += 4; AU.play('sfx_tap', .45, .7); FX.hearts(HOUSE.x, HH * .8, HOUSE.z, 1); });
}
