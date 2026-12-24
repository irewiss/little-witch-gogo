'use strict';
/**
 * Everything drawn with the page's own text: the HUD (town plate, round gems, the critters of the round, Hint and
 * close), Gogo's speech bubble, the guide line, her visual-novel lines, the round card and the results.
 * Text style (Raphael): **key words** bold amber; a line that starts with "→" is the call to action, in turquoise.
 */
const UI = (() => {
  const $ = (id) => document.getElementById(id);
  const esc = (s) => String(s).replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
  function rich(line) {
    const cta = line.startsWith('→');
    const html = esc(line).split('**').map((p, i) => (i % 2 ? `<b class="key">${p}</b>` : p)).join('');
    return cta ? `<span class="cta">${html}</span>` : html;
  }
  let onHint = null, onClose = null;
  // Typing, the speech bubble and the cards run on the game's clock (UI.tick), like the rest of the scene.
  let barkLeft = 0;
  let typer = null;
  let armLeft = 0;

  let residents = [];
  let cfgSpeed = 1;
  const nameOf = (sp) => (residents.find((r) => r.id === sp) || {}).name || sp.replace(/_/g, ' ');

  function init(cfg, h) {
    onHint = h.hint; onClose = h.close;
    residents = cfg.residents || [];
    cfgSpeed = cfg.speed ?? 1;
    $('town').textContent = cfg.name || '';
    $('hintBtn').querySelector('span.label').textContent = TEXT.hud.hint;
    $('hintBtn').addEventListener('click', (e) => { e.stopPropagation(); A.play('tap', 0.4); if (onHint) onHint(); });
    $('closeBtn').addEventListener('click', (e) => { e.stopPropagation(); A.play('tap', 0.4); leave(); });
    $('leaveStay').textContent = TEXT.leave.stay; $('leaveGo').textContent = TEXT.leave.go;
    $('leaveTitle').textContent = TEXT.leave.title; $('leaveBody').textContent = TEXT.leave.body;
    $('leaveStay').addEventListener('click', () => { A.play('tap', 0.4); $('leave').classList.add('hidden'); });
    $('leaveGo').addEventListener('click', () => { A.play('tap', 0.4); if (onClose) onClose(); });
  }

  function leave() {
    const l = $('leave');
    if (!l.classList.contains('hidden')) { if (onClose) onClose(); return; }
    l.classList.remove('hidden');
  }

  function round(i, n, list) {
    const g = $('gems'); g.innerHTML = '';
    for (let k = 0; k < n; k++) {
      const im = document.createElement('img'); im.src = 'drawable/kit_gem_green.webp';
      im.className = k < i ? 'lit' : k === i ? 'now' : '';
      g.appendChild(im);
    }
    const t = $('tokens'); t.innerHTML = '';
    list.forEach((c) => {
      const d = document.createElement('div');
      d.className = 'tok' + (c.big ? ' big' : c.baby ? ' baby' : '');
      d.innerHTML = `<img src="critters/${c.sp}/idle_01.webp">`;
      t.appendChild(d);
    });
  }
  function token(i) {
    const d = $('tokens').children[i];
    if (d) { d.classList.add('on'); d.classList.remove('pop'); void d.offsetWidth; d.classList.add('pop'); }
  }
  function gem(i) {
    const im = $('gems').children[i];
    if (im) { im.className = 'lit pop'; }
  }

  function bark(text) {
    const b = $('bark');
    const a = G.anchor();
    b.innerHTML = rich(text);
    b.style.left = a.x + 'px'; b.style.bottom = (window.innerHeight - a.y) + 'px';
    b.classList.remove('show'); void b.offsetWidth; b.classList.add('show');
    barkLeft = 1.5 + text.length * 0.035;
  }

  function tick(dt) {
    if (barkLeft > 0) { barkLeft -= dt; if (barkLeft <= 0) $('bark').classList.remove('show'); }
    if (typer) typer(dt);
    if (armLeft > 0) armLeft -= dt;
  }

  function prompt(text) {
    const p = $('prompt');
    if (!text) { p.classList.remove('show'); return; }
    p.innerHTML = rich(text);
    p.classList.add('show');
  }

  // ---- Gogo's lines, visual-novel style (the game's dialogue box, name plate and portraits).
  function talk(lines, done) {
    const el = $('talk'), txt = $('talkText'), img = $('talkFace');
    let i = -1, shown = 0, full = '', typing = false, blip = null;
    // The player's text speed from the game's settings (ms per letter, as in the prologue).
    const msPer = [48, 28, 12][Math.max(0, Math.min(2, cfgSpeed))];
    const endTyping = () => { typing = false; A.stopLoop(blip); blip = null; $('talkNext').classList.add('show'); };
    el.classList.remove('hidden');
    requestAnimationFrame(() => el.classList.add('show'));
    const next = () => {
      i++;
      if (i >= lines.length) {
        A.stopLoop(blip); blip = null;
        el.classList.remove('show');
        setTimeout(() => el.classList.add('hidden'), 260);
        el.onclick = null; typer = null;
        done();
        return;
      }
      const [face, text] = lines[i];
      const src = `prologue/${FACE[face] || FACE.calm}.webp`;
      if (!img.src.endsWith(src)) { img.classList.remove('in'); img.src = src; void img.offsetWidth; img.classList.add('in'); }
      full = text; shown = 0; typing = true;
      $('talkNext').classList.remove('show');
      A.stopLoop(blip); blip = A.loop('blip', 0.21);
      let acc = 0;
      typer = (dt) => {
        if (!typing) return;
        acc += dt * 1000 / msPer;
        const n = Math.floor(acc); if (!n) return;
        acc -= n; shown += n;
        if (shown >= full.length) { shown = full.length; endTyping(); }
        txt.innerHTML = typed(full, shown);
      };
      txt.innerHTML = typed(full, 0);
    };
    // The whole line is laid out from the start (the rest invisible), so words never jump mid-line.
    const typed = (s, n) => `${rich(s.slice(0, n))}<span class="rest">${esc(s.slice(n)).replace(/\*\*/g, '')}</span>`;
    el.onclick = () => {
      if (typing) { shown = full.length; txt.innerHTML = typed(full, shown); endTyping(); return; }
      A.play('page', 0.3);
      next();
    };
    next();
  }

  // ---- The card after each round: who joined the chest.
  function roundCard(i, n, res, sps, onNext) {
    const el = $('card');
    const items = (res && res.items) || [];
    const rows = [];
    const seenSp = new Set();
    for (const it of items) {
      if (it.kind === 'new') rows.push(`<div class="row"><img src="critters/${it.id}/idle_01.webp"><span>${rich(TEXT.round.newCritter(it.name))}</span><b class="tag">New!</b></div>`);
      else if (it.kind === 'heart') rows.push(`<div class="row"><img src="critters/${it.id}/idle_01.webp"><span>${rich(TEXT.round.heart(it.name, it.hearts, it.need))}</span></div>`);
      else if (it.kind === 'gift') rows.push(`<div class="row gift"><span>${rich(it.text)}</span></div>`);
      else if (it.kind === 'safe' && !seenSp.has(it.id)) rows.push(`<div class="row"><img src="critters/${it.id}/idle_01.webp"><span>${rich(TEXT.round.safe(it.name))}</span></div>`);
      seenSp.add(it.id);
    }
    if (!rows.length) for (const sp of sps) if (!seenSp.has(sp)) { seenSp.add(sp); rows.push(`<div class="row"><img src="critters/${sp}/idle_01.webp"><span>${rich(TEXT.round.safe(nameOf(sp)))}</span></div>`); }
    if (res && res.found && res.found.length) rows.push(`<div class="row gift"><span>${rich('Found: ' + res.found.map((f) => `**${f.name}** ×${f.n}`).join(', '))}</span></div>`);
    $('cardTitle').innerHTML = rich(TEXT.round.title(i, n));
    $('cardRows').innerHTML = rows.join('');
    $('cardCta').innerHTML = rich(TEXT.round.tap);
    el.classList.remove('hidden');
    requestAnimationFrame(() => el.classList.add('show'));
    armLeft = 0.7;
    el.onclick = () => {
      if (armLeft > 0) return;
      el.onclick = null;
      A.play('page', 0.3);
      el.classList.remove('show');
      setTimeout(() => el.classList.add('hidden'), 260);
      onNext();
    };
  }

  // ---- The end of the town.
  function results(cfg, res, back, again) {
    const el = $('results');
    const r = res || {};
    $('resTitle').innerHTML = rich(cfg.replay ? TEXT.results.replayTitle(cfg.name) : TEXT.results.title(cfg.name));
    const crit = (r.critters || []).map((c) => `<div class="tok on"><img src="critters/${c}/idle_01.webp"></div>`).join('');
    $('resCritters').innerHTML = crit;
    const lines = [];
    if (r.xp) lines.push(`<div class="row">${rich(`**${TEXT.results.xp(r.xp)}**`)}</div>`);
    const stuff = [...(r.snacks || []), ...(r.mats || [])];
    if (cfg.replay) lines.push(`<div class="row small">${rich(stuff.length ? TEXT.results.daily : TEXT.results.dailyDone)}</div>`);
    if (stuff.length) lines.push(`<div class="row items">${stuff.map((s) => `<span class="item"><img src="drawable/${s.icon}.webp"><b>×${s.n}</b><small>${esc(s.name)}</small></span>`).join('')}</div>`);
    $('resRows').innerHTML = lines.join('');
    $('resBack').textContent = TEXT.results.back;
    $('resAgain').textContent = TEXT.results.again;
    $('resBack').onclick = () => { A.play('tap', 0.4); back(); };
    $('resAgain').onclick = () => { A.play('tap', 0.4); again(); };
    el.classList.remove('hidden');
    requestAnimationFrame(() => el.classList.add('show'));
  }

  function fadeIn() { $('fade').classList.add('gone'); }

  return { init, round, token, gem, bark, prompt, talk, roundCard, results, leave, fadeIn, rich, tick };
})();
