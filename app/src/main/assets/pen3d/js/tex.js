// Textures painted in code on 2D canvases: grass, stones, wood, the ring mat and apron, particles, the belt, pom-poms.
import * as THREE from 'three';
import { rnd, TAU } from './util.js';

function cv(w, h = w) { const c = document.createElement('canvas'); c.width = w; c.height = h; return [c, c.getContext('2d')]; }
function tex(c, rep, srgb = true) {
  const t = new THREE.CanvasTexture(c); if (srgb) t.colorSpace = THREE.SRGBColorSpace; t.anisotropy = 4;
  if (rep) { t.wrapS = t.wrapT = THREE.RepeatWrapping; t.repeat.set(rep, rep); } return t;
}
export const TX = {};
const FONT = '"Corm", Georgia, serif';

function grass() {
  const [c, g] = cv(512); g.fillStyle = '#5e9a4c'; g.fillRect(0, 0, 512, 512);
  for (let i = 0; i < 90; i++) { const x = rnd(512), y = rnd(512), r = rnd(20, 70); const gr = g.createRadialGradient(x, y, 0, x, y, r); const col = Math.random() < .5 ? '74,126,58' : '120,170,84'; gr.addColorStop(0, `rgba(${col},.35)`); gr.addColorStop(1, `rgba(${col},0)`); g.fillStyle = gr; for (const dx of [-512, 0, 512]) for (const dy of [-512, 0, 512]) { g.save(); g.translate(dx, dy); g.fillRect(x - r, y - r, r * 2, r * 2); g.restore(); } }
  g.lineCap = 'round';
  for (let i = 0; i < 2600; i++) { const x = rnd(512), y = rnd(512), l = rnd(3, 8), a = -Math.PI / 2 + rnd(-.6, .6); g.strokeStyle = Math.random() < .5 ? 'rgba(150,200,100,.55)' : 'rgba(50,95,45,.5)'; g.lineWidth = rnd(1, 2); g.beginPath(); g.moveTo(x, y); g.lineTo(x + Math.cos(a) * l, y + Math.sin(a) * l); g.stroke(); }
  for (let i = 0; i < 22; i++) { const x = rnd(512), y = rnd(512); g.fillStyle = ['#fff6e0', '#ffd0e6', '#ffe27a', '#d7c6ff'][i % 4]; for (let k = 0; k < 5; k++) { const a = k / 5 * TAU; g.beginPath(); g.arc(x + Math.cos(a) * 2, y + Math.sin(a) * 2, 1.5, 0, TAU); g.fill(); } g.fillStyle = '#f5b13a'; g.beginPath(); g.arc(x, y, 1.2, 0, TAU); g.fill(); }
  return tex(c, 4);
}
function cobble() {
  const [c, g] = cv(512); g.fillStyle = '#3a3346'; g.fillRect(0, 0, 512, 512);
  const n = 8, s = 512 / n;
  for (let j = 0; j < n; j++) for (let i = 0; i < n; i++) {
    const off = j % 2 ? s / 2 : 0, x = i * s + off + rnd(-3, 3), y = j * s + rnd(-3, 3), w = s - 7, h = s - 7, v = rnd(-14, 14);
    g.fillStyle = `rgb(${110 + v},${100 + v},${118 + v})`;
    for (const dx of [0, -512]) { g.beginPath(); g.roundRect(x + 3 + dx, y + 3, w, h, 14); g.fill(); }
    g.fillStyle = 'rgba(255,255,255,.07)'; g.beginPath(); g.roundRect(x + 8, y + 6, w - 14, h * .35, 10); g.fill();
  }
  return tex(c, 1);
}
function wood() {
  const [c, g] = cv(256, 64); g.fillStyle = '#9a6a3e'; g.fillRect(0, 0, 256, 64);
  for (let i = 0; i < 26; i++) { g.strokeStyle = `rgba(${Math.random() < .5 ? '70,40,20' : '190,140,90'},${rnd(.15, .4)})`; g.lineWidth = rnd(1, 3); g.beginPath(); const y = rnd(64); g.moveTo(0, y); for (let x = 0; x <= 256; x += 32) g.lineTo(x, y + rnd(-3, 3)); g.stroke(); }
  return tex(c);
}
function mat() {
  const [c, g] = cv(1024); g.fillStyle = '#efe2c4'; g.fillRect(0, 0, 1024, 1024);
  g.strokeStyle = '#7a2b4a'; g.lineWidth = 34; g.strokeRect(17, 17, 990, 990);
  g.strokeStyle = '#e6b64a'; g.lineWidth = 10; g.strokeRect(46, 46, 932, 932);
  for (let i = 0; i < 900; i++) { g.fillStyle = `rgba(120,90,60,${rnd(.02, .06)})`; g.fillRect(rnd(1024), rnd(1024), rnd(2, 6), rnd(2, 6)); }
  // the logo: a witch hat inside a gold ring, the show's name around it
  g.save(); g.translate(512, 512);
  g.fillStyle = 'rgba(122,43,74,.16)'; g.beginPath(); g.arc(0, 0, 300, 0, TAU); g.fill();
  g.strokeStyle = '#d8a440'; g.lineWidth = 16; g.beginPath(); g.arc(0, 0, 300, 0, TAU); g.stroke();
  g.lineWidth = 5; g.beginPath(); g.arc(0, 0, 268, 0, TAU); g.stroke();
  g.fillStyle = '#4a2a66'; g.beginPath(); g.moveTo(-150, 70); g.quadraticCurveTo(-10, 40, 150, 70); g.lineTo(150, 95); g.quadraticCurveTo(0, 70, -150, 95); g.fill();
  g.beginPath(); g.moveTo(-85, 62); g.quadraticCurveTo(-40, -60, 10, -170); g.quadraticCurveTo(70, -190, 100, -150); g.quadraticCurveTo(40, -150, 35, -100); g.quadraticCurveTo(60, -20, 85, 62); g.fill();
  g.fillStyle = '#3fd9a8'; g.fillRect(-80, 32, 165, 24);
  g.fillStyle = '#7a2b4a'; g.font = `700 92px ${FONT}`; g.textAlign = 'center'; g.textBaseline = 'middle'; g.fillText('MOUH-MANIA', 0, 185);
  g.restore();
  return tex(c);
}
function apron() {
  const [c, g] = cv(1024, 128); const gr = g.createLinearGradient(0, 0, 0, 128); gr.addColorStop(0, '#3b1d52'); gr.addColorStop(1, '#22102f'); g.fillStyle = gr; g.fillRect(0, 0, 1024, 128);
  g.fillStyle = '#e6b64a'; g.fillRect(0, 0, 1024, 8); g.fillRect(0, 118, 1024, 4);
  g.font = `700 70px ${FONT}`; g.textAlign = 'center'; g.textBaseline = 'middle'; g.fillStyle = '#f3cd6b'; g.shadowColor = '#ff9ad0'; g.shadowBlur = 14; g.fillText('MOUH-MANIA', 512, 68);
  g.shadowBlur = 0; g.fillStyle = '#ff7fb5'; for (const x of [150, 874]) { g.beginPath(); g.arc(x, 66, 12, 0, TAU); g.fill(); }
  return tex(c);
}
function glow() {
  const [c, g] = cv(128); const gr = g.createRadialGradient(64, 64, 0, 64, 64, 64); gr.addColorStop(0, 'rgba(255,255,255,1)'); gr.addColorStop(.25, 'rgba(255,255,255,.55)'); gr.addColorStop(.6, 'rgba(255,255,255,.12)'); gr.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = gr; g.fillRect(0, 0, 128, 128); return tex(c, 0, false);
}
function blob() {
  const [c, g] = cv(64); const gr = g.createRadialGradient(32, 32, 0, 32, 32, 32); gr.addColorStop(0, 'rgba(0,0,0,.6)'); gr.addColorStop(.55, 'rgba(0,0,0,.35)'); gr.addColorStop(1, 'rgba(0,0,0,0)'); g.fillStyle = gr; g.fillRect(0, 0, 64, 64); return tex(c, 0, false);
}
// particle shapes in a 4 x 2 grid: 0 soft dot, 1 heart, 2 confetti, 3 hard dot, 4 bubble, 5 leaf, 6 drop, 7 puff
function atlas() {
  const S = 128, [c, g] = cv(S * 4, S * 2); const cell = (i, f) => { g.save(); g.translate((i % 4) * S + S / 2, Math.floor(i / 4) * S + S / 2); f(); g.restore(); };
  g.fillStyle = '#fff'; g.strokeStyle = '#fff';
  cell(0, () => { const gr = g.createRadialGradient(0, 0, 0, 0, 0, 60); gr.addColorStop(0, 'rgba(255,255,255,1)'); gr.addColorStop(.4, 'rgba(255,255,255,.6)'); gr.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = gr; g.fillRect(-64, -64, 128, 128); });
  cell(1, () => { g.beginPath(); g.moveTo(0, 44); g.bezierCurveTo(-70, -4, -36, -62, 0, -24); g.bezierCurveTo(36, -62, 70, -4, 0, 44); g.fill(); });
  cell(2, () => { g.fillRect(-34, -20, 68, 40); });
  cell(3, () => { g.beginPath(); g.arc(0, 0, 50, 0, TAU); g.fill(); });
  cell(4, () => { g.lineWidth = 9; g.beginPath(); g.arc(0, 0, 46, 0, TAU); g.stroke(); g.globalAlpha = .25; g.fill(); g.globalAlpha = 1; g.beginPath(); g.arc(-16, -18, 10, 0, TAU); g.fill(); });
  cell(5, () => { g.beginPath(); g.moveTo(0, -54); g.quadraticCurveTo(44, 0, 0, 54); g.quadraticCurveTo(-44, 0, 0, -54); g.fill(); });
  cell(6, () => { g.beginPath(); g.moveTo(0, -56); g.quadraticCurveTo(40, 10, 30, 28); g.arc(0, 26, 32, 0, Math.PI); g.quadraticCurveTo(-40, 10, 0, -56); g.fill(); });
  cell(7, () => { for (const [x, y, r] of [[-22, 8, 32], [20, 10, 30], [0, -16, 34], [-4, 18, 30]]) { const gr = g.createRadialGradient(x - r * .3, y - r * .3, 0, x, y, r); gr.addColorStop(0, 'rgba(255,255,255,1)'); gr.addColorStop(.8, 'rgba(225,225,235,.95)'); gr.addColorStop(1, 'rgba(210,210,225,0)'); g.fillStyle = gr; g.beginPath(); g.arc(x, y, r, 0, TAU); g.fill(); } });
  const t = tex(c, 0, false); t.generateMipmaps = true; return t;
}
function belt() {
  const [c, g] = cv(512, 128);
  g.fillStyle = '#5a2412'; g.beginPath(); g.roundRect(0, 34, 512, 60, 18); g.fill();
  g.strokeStyle = '#e6b64a'; g.setLineDash([10, 8]); g.lineWidth = 4; g.beginPath(); g.moveTo(10, 42); g.lineTo(502, 42); g.moveTo(10, 86); g.lineTo(502, 86); g.stroke(); g.setLineDash([]);
  const gold = (x, y, w, h, r) => { const gr = g.createLinearGradient(0, y, 0, y + h); gr.addColorStop(0, '#fff2a8'); gr.addColorStop(.45, '#f2c03c'); gr.addColorStop(1, '#a86a14'); g.fillStyle = gr; g.beginPath(); g.roundRect(x, y, w, h, r); g.fill(); g.strokeStyle = '#7a4a0c'; g.lineWidth = 4; g.stroke(); };
  gold(70, 30, 70, 68, 14); gold(372, 30, 70, 68, 14); gold(166, 6, 180, 116, 40);
  const gr = g.createRadialGradient(248, 56, 4, 256, 64, 32); gr.addColorStop(0, '#d8fff2'); gr.addColorStop(.4, '#3fe0b0'); gr.addColorStop(1, '#0c7a5a'); g.fillStyle = gr; g.beginPath(); g.ellipse(256, 64, 30, 34, 0, 0, TAU); g.fill(); g.strokeStyle = '#7a4a0c'; g.lineWidth = 4; g.stroke();
  for (const x of [105, 407]) { g.fillStyle = '#ff6fa8'; g.beginPath(); g.arc(x, 64, 12, 0, TAU); g.fill(); }
  return tex(c);
}
function pompom(col) {
  const [c, g] = cv(128); g.lineCap = 'round';
  for (let i = 0; i < 70; i++) { const a = rnd(TAU), l = rnd(30, 58); g.strokeStyle = i % 3 ? col : '#ffffff'; g.globalAlpha = i % 3 ? 1 : .7; g.lineWidth = rnd(4, 7); g.beginPath(); g.moveTo(64, 64); g.lineTo(64 + Math.cos(a) * l, 64 + Math.sin(a) * l); g.stroke(); }
  g.globalAlpha = 1; return tex(c);
}
function hat() {
  const [c, g] = cv(128); for (let i = 0; i < 8; i++) { g.fillStyle = i % 2 ? '#ff6fa8' : '#ffe27a'; g.fillRect(i * 16, 0, 16, 128); } g.fillStyle = '#5ee0c0'; for (let i = 0; i < 10; i++) { g.beginPath(); g.arc(rnd(128), rnd(128), 6, 0, TAU); g.fill(); } return tex(c);
}
function water() {
  const [c, g] = cv(256); const gr = g.createRadialGradient(128, 128, 10, 128, 128, 128); gr.addColorStop(0, '#5fc8e6'); gr.addColorStop(1, '#2a6fa8'); g.fillStyle = gr; g.fillRect(0, 0, 256, 256); return tex(c);
}
function refShirt() { // the referee's striped band
  const [c, g] = cv(256, 96); g.fillStyle = '#ffffff'; g.beginPath(); g.roundRect(0, 18, 256, 60, 16); g.fill(); g.save(); g.clip();
  g.fillStyle = '#1a1420'; for (let x = 0; x < 256; x += 32) g.fillRect(x, 0, 16, 96); g.restore();
  g.strokeStyle = '#1a1420'; g.lineWidth = 4; g.beginPath(); g.roundRect(2, 20, 252, 56, 15); g.stroke();
  g.fillStyle = '#ffd34a'; g.beginPath(); g.arc(128, 48, 13, 0, TAU); g.fill(); g.strokeStyle = '#7a4a0c'; g.lineWidth = 3; g.stroke(); return tex(c);
}
function paper() { // crepe-paper stripes for the piñata
  const [c, g] = cv(256); const cols = ['#ff6fa8', '#ffd34a', '#5ee0c0', '#a98bff', '#ff9a4a'];
  for (let i = 0; i < 16; i++) { g.fillStyle = cols[i % 5]; g.fillRect(0, i * 16, 256, 16); g.strokeStyle = '#ffffff55'; g.lineWidth = 2; for (let x = 0; x < 256; x += 8) { g.beginPath(); g.moveTo(x, i * 16 + 16); g.lineTo(x + 4, i * 16 + 10); g.stroke(); } }
  return tex(c);
}
function cream() { // a pie in the face
  const [c, g] = cv(128); g.fillStyle = '#fffaf2';
  for (let i = 0; i < 14; i++) { const a = rnd(TAU), r = rnd(18, 40); g.beginPath(); g.arc(64 + Math.cos(a) * r * .7, 64 + Math.sin(a) * r * .6, rnd(14, 24), 0, TAU); g.fill(); }
  g.beginPath(); g.arc(64, 64, 36, 0, TAU); g.fill(); g.fillStyle = '#ffd0e0'; for (let i = 0; i < 6; i++) { g.beginPath(); g.arc(rnd(36, 92), rnd(36, 92), rnd(3, 6), 0, TAU); g.fill(); }
  g.fillStyle = '#e8243c'; g.beginPath(); g.arc(70, 48, 8, 0, TAU); g.fill(); return tex(c);
}
export function signTex(text, bg = '#fff4d6', fg = '#7a2b4a') {
  const [c, g] = cv(256, 128); g.fillStyle = bg; g.beginPath(); g.roundRect(6, 6, 244, 116, 18); g.fill(); g.strokeStyle = fg; g.lineWidth = 6; g.stroke();
  g.fillStyle = fg; g.font = `700 ${text.length > 7 ? 48 : 62}px ${FONT}`; g.textAlign = 'center'; g.textBaseline = 'middle'; g.fillText(text, 128, 68); return tex(c);
}
export function initTextures() {
  Object.assign(TX, { grass: grass(), cobble: cobble(), wood: wood(), mat: mat(), apron: apron(), glow: glow(), blob: blob(), atlas: atlas(), belt: belt(), hat: hat(), water: water(), ref: refShirt(), paper: paper(), cream: cream(),
    pom: ['#ff6fa8', '#ffd34a', '#5ee0c0', '#a98bff', '#ff9a4a'].map(pompom) });
}
