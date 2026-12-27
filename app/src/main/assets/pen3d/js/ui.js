// The HUD: top buttons, the fight bars, the timing circles, the finisher button, first-time lessons
// with a pulsing pointer, the roster (pick two fighters), a card when a critter is tapped.
import { VIEWER } from './camera.js';
import { E, toScreen, ppm } from './engine.js';
import { AU } from './audio.js';
import { CR, DATA, IDS } from './critters.js';
import { S, rec, xpNeed, saveSoon, resetState } from './state.js';
import { M, MOVES, startMatch, canStart, requestFinisher, tierOf } from './ring.js';
import { CANNON, RING, LOG, HOUSE } from './world.js';
import { FX } from './fx.js';
import { HOOK } from './pen.js';
import { HATS, hatPic } from './hats.js';
import { clamp, $, esc, CLOCK, pick, shuffle } from './util.js';

const portrait = c => `img/critters/${c.id}/idle_01.webp`;
let lessonEl, ptrEl, cur = null, timingCur = null, charge = null, rosterSel = [], infoT = 0, mashCur = null;
const LESSONS = {
  throw: { text: 'Drag a critter, then let go to <b>throw</b> it!', cta: 'Throw one at the others!', at: () => nearestCritter() },
  feed: { text: 'Snacks refill by magic.', cta: 'Drag a <b>snack</b> into the pen!', at: () => elAt('#tray .food') },
  match: { text: 'The ring is open!', cta: 'Tap the <b>bell</b> to start a match!', at: () => elAt('#bellbtn') },
  cannon: { text: 'A critter is in the cannon!', cta: 'Tap the <b>cannon</b> to fire it!', at: () => worldAt(CANNON.x, 1, CANNON.z) },
  'ring-one': { text: 'It wants a fight.', cta: 'Throw a <b>second critter</b> into the ring!', at: () => worldAt(RING.x, 1.2, RING.z) },
  log: { text: 'Someone is stuck in the log!', cta: 'Tap the <b>log</b> to pop it out!', at: () => worldAt(LOG.x, .6, LOG.z), auto: 7 },
  wish: { text: 'It is dreaming of something.', cta: 'Give it <b>what the bubble shows</b>!', at: () => HOOK.wish.cur ? toScreen(HOOK.wish.cur.c.x, HOOK.wish.cur.c.y + HOOK.wish.cur.c.size * .5, HOOK.wish.cur.c.z) : null },
  gift: { text: 'Three wishes came true!', cta: 'Tap the <b>present</b>!', at: () => HOOK.wish.box ? worldAt(HOOK.wish.box.x, .4, HOOK.wish.box.z) : null },
  tower: { text: 'Critters can stand on each other.', cta: 'Hold a critter over another, then <b>let go</b>!', at: () => nearestCritter() },
  bed: { text: 'Too many critters around?', cta: 'Drop one on the <b>mushroom house</b> to put it to bed!', at: () => worldAt(HOUSE.x, 1, HOUSE.z), auto: 12 },
  bedlist: { text: 'It sleeps in there now.', cta: 'Tap the <b>mushroom house</b> to choose how many stay out!', at: () => worldAt(HOUSE.x, 1, HOUSE.z), auto: 12 },
  'after-match': { text: 'Fed critters hit harder in the ring.', cta: 'Feed your fighter before the next match!', at: () => elAt('#tray .food'), auto: 6 },
};
function nearestCritter() { let b = null, bd = 1e9; for (const c of CR.list) { if (c.busy || !c.root.visible) continue; const [x, y] = toScreen(c.x, c.y + c.size * .5, c.z); const d = Math.hypot(x - innerWidth / 2, y - innerHeight * .45); if (d < bd) { bd = d; b = [x, y]; } } return b; }
function elAt(sel) { const e = document.querySelector(sel); if (!e) return null; const r = e.getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }
function worldAt(x, y, z) { return toScreen(x, y, z); }

export const UI = {
  init() {
    lessonEl = $('lesson'); ptrEl = $('pointer');
    $('bellbtn').onclick = () => { AU.start(); AU.play('sfx_click', .6); this.done('match'); if (canStart()) this.openRoster(true); else this.openRoster(false); };
    $('rosterbtn').onclick = () => { AU.play('sfx_click', .6); this.openRoster(false); };
    $('mutebtn').onclick = () => { S.mute = !S.mute; AU.setMute(S.mute); $('mutebtn').classList.toggle('off', S.mute); saveSoon(); };
    $('mutebtn').classList.toggle('off', S.mute);
    $('viewbtn').onclick = () => { AU.play('sfx_click', .6); VIEWER.whole(); };
    $('helpbtn').onclick = () => { AU.play('sfx_click', .6); $('help').hidden = false; };
    $('helpclose').onclick = () => { $('help').hidden = true; };
    $('rclose').onclick = () => { $('roster').hidden = true; };
    $('rgo').onclick = () => { if (rosterSel.length === 2 && canStart()) { $('roster').hidden = true; const [a, b] = rosterSel.map(id => CR.byId[id]); rosterSel = []; startMatch(a, b); } };
    $('rrand').onclick = () => { const pool = shuffle(CR.list.filter(c => c.mode === 'bed' || c.root.visible && !c.busy)); if (pool.length >= 2 && canStart()) { $('roster').hidden = true; rosterSel = []; startMatch(pool[0], pool[1]); } };
    $('reset').onclick = () => { if ($('reset').dataset.sure) { resetState(); location.reload(); } else { $('reset').dataset.sure = 1; $('reset').textContent = 'Tap again to forget every level and the belt'; } };
    const fb = $('finbtn');
    fb.addEventListener('pointerdown', e => { e.preventDefault(); e.stopPropagation(); if (fb.hidden) return; charge = { k: 0 }; fb.classList.add('hold'); AU.vol('kds_charge_loop', .35, .15); this.done('finisher-hold'); });
    const rel = e => { if (!charge) return; e && e.preventDefault(); const k = charge.k; charge = null; fb.classList.remove('hold'); fb.style.setProperty('--k', 0); AU.vol('kds_charge_loop', 0, .08); requestFinisher(k); };
    fb.addEventListener('pointerup', rel); fb.addEventListener('pointercancel', rel); fb.addEventListener('pointerleave', rel);
  },
  // ---------- first-time lessons ----------
  hint(key) {
    if (S.hints[key] || !LESSONS[key]) return;
    if (document.body.classList.contains('match') && key !== 'ring-one') { (this.queue = this.queue || []).includes(key) || this.queue.push(key); return; } if (cur && cur.key !== key) { (this.queue = this.queue || []).includes(key) || this.queue.push(key); return; }
    const L = LESSONS[key]; cur = { key, L, t: 0 }; lessonEl.innerHTML = `<p>${L.text}</p><p class="cta">${L.cta}</p>`; lessonEl.hidden = false; ptrEl.hidden = false;
  },
  done(key) {
    if (!S.hints[key]) { S.hints[key] = 1; saveSoon(); }
    if (cur && cur.key === key) { cur = null; lessonEl.hidden = true; ptrEl.hidden = true; const n = this.queue && this.queue.shift(); if (n) setTimeout(() => this.hint(n), 600); }
    if (key === 'bed') setTimeout(() => this.hint('bedlist'), 2200);
    if (key === 'throw') setTimeout(() => this.hint('feed'), 1600);
  },
  fedOnce() { if (!S.hints.feed) { this.done('feed'); setTimeout(() => this.hint('match'), 2500); } },
  lessonOn() { return !!cur; },
  busy() { return !$('roster').hidden || !$('bed').hidden || !!timingCur || !!mashCur; },
  // ---------- tap tap tap: kick out of a pin, or hold one ----------
  mash(kind, per) {
    mashCur = { kind, per, v: 0 }; const el = $('mash'); el.className = kind; el.hidden = false;
    el.querySelector('b').textContent = 'TAP TAP TAP!'; el.querySelector('small').textContent = kind === 'out' ? 'Kick out before 3!' : 'Hold them down!'; el.querySelector('i').style.width = '0%';
  },
  mashTap() { if (!mashCur) return false; mashCur.v = Math.min(100, mashCur.v + mashCur.per); AU.play('sfx_tap', .45, .9 + mashCur.v / 160, 0, .03); const el = $('mash'); el.classList.remove('hit'); void el.offsetWidth; el.classList.add('hit'); return true; },
  mashValue() { return mashCur ? mashCur.v : 0; },
  mashEnd() { mashCur = null; $('mash').hidden = true; },
  // ---------- match HUD ----------
  matchOn(on) { document.body.classList.toggle('match', on); if (on && cur && cur.key !== 'pick') { (this.queue = this.queue || []).unshift(cur.key); cur = null; lessonEl.hidden = true; ptrEl.hidden = true; } if (!on) { this.finisherReady(false); const n = this.queue && this.queue.shift(); if (n) setTimeout(() => this.hint(n), 1500); } },
  fightHud(m) {
    const el = $('fight'); if (!m || !m.f.length) { el.hidden = true; return; } el.hidden = false;
    m.f.forEach((f, i) => {
      const side = el.children[i * 2]; if (side.dataset.id !== f.c.id) { side.dataset.id = f.c.id; side.querySelector('img').src = portrait(f.c); side.querySelector('b').textContent = f.c.name; side.querySelector('small').textContent = `Lv ${rec(f.c.id).lvl}`; }
      side.querySelector('.hp i').style.width = f.hp + '%'; side.querySelector('.hype i').style.width = f.hype + '%'; side.classList.toggle('full', f.hype >= 100); side.classList.toggle('fav', m.pick === f);
      side.classList.toggle('champ', S.champ === f.c.id);
    });
    el.querySelector('.vs').textContent = m.title ? 'TITLE' : 'VS';
  },
  pickPrompt(on, cs) {
    if (on) { lessonEl.innerHTML = `<p>Pick a favourite. Tap in time to help it.</p><p class="cta">Tap the critter you cheer for!</p>`; lessonEl.hidden = false; ptrEl.hidden = false; cur = { key: 'pick', L: { at: () => { const c = cs[Math.floor(CLOCK.t * .7) % 2]; return toScreen(c.x, c.y + c.size * .5, c.z); } }, t: 0 }; }
    else if (cur && cur.key === 'pick') { cur = null; lessonEl.hidden = true; ptrEl.hidden = true; }
  },
  finisherReady(on) {
    const fb = $('finbtn'); fb.hidden = !on; if (on) { $('finname').textContent = M.pick ? M.pick.c.d.fin : ''; if (!S.hints['finisher-hold']) { lessonEl.innerHTML = `<p>The hype bar is full!</p><p class="cta">Hold <b>FINISHER</b>, let go when it glows!</p>`; lessonEl.hidden = false; } }
    else { charge = null; fb.classList.remove('hold'); AU.vol('kds_charge_loop', 0, .08); if (!cur) lessonEl.hidden = true; }
  },
  // the timing circles: resolves with perfect / good / miss / early
  timing(c, s, kind) {
    return new Promise(res => {
      const el = document.createElement('div'); el.className = 'timing ' + kind; el.innerHTML = `<i class="tgt"></i><i class="shr"></i><span>${kind === 'hit' ? 'TAP!' : 'DODGE!'}</span>`; $('pops').appendChild(el);
      timingCur = { c, el, t0: CLOCK.t, s, res, kind, done: false };
      if (!S.hints.timing) { lessonEl.innerHTML = `<p>${kind === 'hit' ? 'Your favourite is winding up!' : 'Incoming!'}</p><p class="cta">Tap anywhere when the circles meet!</p>`; lessonEl.hidden = false; }
    });
  },
  timingNow() { return timingCur; },
  tapTiming() {
    const T = timingCur; if (!T || T.done) return false; const e = CLOCK.t - (T.t0 + T.s); let g = e < -.22 ? 'early' : Math.abs(e) <= .09 ? 'perfect' : Math.abs(e) <= .21 ? 'good' : 'miss';
    this.endTiming(g); return true;
  },
  endTiming(g) {
    const T = timingCur; if (!T || T.done) return; T.done = true; timingCur = null; T.el.classList.add('g-' + g); setTimeout(() => T.el.remove(), 380);
    if (!S.hints.timing) { S.hints.timing = 1; saveSoon(); if (!cur) lessonEl.hidden = true; } T.res(g);
  },
  // ---------- the roster ----------
  openRoster(pickMode) {
    rosterSel = []; $('roster').hidden = false; $('roster').classList.toggle('pick', pickMode && canStart()); this.refreshRoster();
  },
  refreshRoster() {
    if ($('roster').hidden) return; const can = canStart() && $('roster').classList.contains('pick');
    $('rtitle').textContent = can ? 'Pick two fighters' : 'The roster';
    const list = CR.list.slice().sort((a, b) => (rec(b.id).lvl - rec(a.id).lvl) || (rec(b.id).w - rec(a.id).w));
    $('rlist').innerHTML = list.map(c => { const r = rec(c.id), i = rosterSel.indexOf(c.id), moves = MOVES.filter(m => m.lvl <= r.lvl).length;
      return `<button class="rc${i >= 0 ? ' sel s' + i : ''}${S.champ === c.id ? ' champ' : ''}" data-id="${c.id}"><img alt="" src="${portrait(c)}"><b>${esc(c.name)}</b><small>${esc(c.d.ring)}</small>
        <em>Lv ${r.lvl}</em><span class="xp"><i style="width:${Math.round(r.xp / xpNeed(r.lvl) * 100)}%"></i></span><span class="wl">${r.w}–${r.l} · ${moves} moves</span><span class="fin">${esc(c.d.fin)}</span>${S.champ === c.id ? '<span class="belt">Champion</span>' : ''}${(S.hats || {})[c.id] ? `<img class="hat" alt="${HATS[S.hats[c.id]].name}" src="${hatPic(S.hats[c.id]).url}">` : ''}</button>`; }).join('');
    $('rlist').querySelectorAll('.rc').forEach(b => b.onclick = () => { if (!can) return; const id = b.dataset.id, i = rosterSel.indexOf(id); if (i >= 0) rosterSel.splice(i, 1); else { if (rosterSel.length >= 2) rosterSel.shift(); rosterSel.push(id); } AU.play('sfx_tap', .6); this.refreshRoster(); });
    $('rgo').disabled = !(can && rosterSel.length === 2); $('rrand').disabled = !canStart(); $('rgo').hidden = $('rrand').hidden = !can;
    $('rsel').innerHTML = can ? [0, 1].map(i => { const c = CR.byId[rosterSel[i]]; return `<span class="slot s${i}">${c ? `<img alt="" src="${portrait(c)}">${esc(c.name)}` : (i ? 'Blue corner' : 'Red corner')}</span>`; }).join('<b>VS</b>') : '';
  },
  // ---------- tapping a critter shows its card ----------
  info(c) {
    const r = rec(c.id), el = $('info'); el.innerHTML = `<img alt="" src="${portrait(c)}"><div><b>${esc(c.name)}</b><small>"${esc(c.d.ring)}"</small><span>Lv ${r.lvl} · ${r.w} wins · ${r.l} losses${S.champ === c.id ? ' · <em>Champion</em>' : ''}</span><span class="xp"><i style="width:${Math.round(r.xp / xpNeed(r.lvl) * 100)}%"></i></span><span>Finisher: ${esc(c.d.fin)}${c.pep > 0 ? ' · <em>fed, hits harder</em>' : ''}</span></div>`;
    el.hidden = false; infoT = 3.5;
  },
  update(dt) {
    const vb = $('viewbtn'), off = !VIEWER.close || document.body.classList.contains('match'); if (vb.hidden !== off) vb.hidden = off; // only when a part of the pen is out of sight
    if (cur) { const p = cur.L.at && cur.L.at(); if (p) { ptrEl.hidden = false; ptrEl.style.transform = `translate(${clamp(p[0], 20, innerWidth - 20)}px,${clamp(p[1], 20, innerHeight - 20)}px)`; } else ptrEl.hidden = true; if (cur.L.auto && (cur.t += dt) > cur.L.auto) this.done(cur.key); }
    if (timingCur) { const T = timingCur, k = clamp((CLOCK.t - T.t0) / T.s); const [x, y] = toScreen(T.c.x, T.c.y + T.c.size * .5, T.c.z); T.el.style.transform = `translate(${(x / E.pk).toFixed(1)}px,${(y / E.pk).toFixed(1)}px)`; // on the fighter, whatever the zoom of the words layer
      T.el.querySelector('.shr').style.transform = `translate(-50%,-50%) scale(${1 + 2.3 * (1 - k)})`; T.el.classList.toggle('now', k > .93);
      if (CLOCK.t > T.t0 + T.s + .22) this.endTiming(T.kind === 'dodge' ? 'miss' : 'miss'); }
    if (charge) { charge.k = Math.min(1, charge.k + dt / 1.25); $('finbtn').style.setProperty('--k', charge.k); $('finbtn').classList.toggle('max', charge.k >= 1); if (charge.k >= 1 && !charge.full) { charge.full = 1; AU.play('pro_sfx_glow_tap', .8, 1.6); } }
    if (infoT > 0 && (infoT -= dt) <= 0) $('info').hidden = true;
    if (mashCur) { if (mashCur.v < 100) mashCur.v = Math.max(0, mashCur.v - dt * 24); $('mash').querySelector('i').style.width = mashCur.v + '%'; $('mash').classList.toggle('full', mashCur.v >= 100); }
  },
};
