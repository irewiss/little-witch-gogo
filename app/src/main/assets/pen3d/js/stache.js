// The props of Mouhstache's finisher, "Cache-Stache": one enormous moustache and one waving paw, painted like the critters
// (ink line, cream paper edge). Both can sit on a critter's face or float on their own.
import * as THREE from 'three';
import { HEAD } from './hats.js';
import { E } from './engine.js';


const INK = '#3a1a2a', EDGE = '#fff6e2';
function paint(w, h, draw) { const c = document.createElement('canvas'); c.width = w; c.height = h; const g = c.getContext('2d'); g.lineJoin = g.lineCap = 'round'; draw(g); const t = new THREE.CanvasTexture(c); t.colorSpace = THREE.SRGBColorSpace; t.anisotropy = 4; return t; }
const outlined = (g, path, fill, ink = 9) => { for (const [c, w] of [[EDGE, ink * 3.2], [INK, ink * 1.7]]) { g.lineWidth = w; g.strokeStyle = c; path(); g.stroke(); } g.fillStyle = fill; path(); g.fill(); };
const half = (g, s) => { // one side of the moustache: fat in the middle, curled up at the tip
  g.moveTo(0, -24); g.bezierCurveTo(s * 30, -62, s * 92, -56, s * 126, -12); g.bezierCurveTo(s * 148, 14, s * 186, 14, s * 192, -16); g.bezierCurveTo(s * 195, -38, s * 180, -48, s * 166, -42);
  g.bezierCurveTo(s * 182, -76, s * 232, -52, s * 222, -6); g.bezierCurveTo(s * 212, 42, s * 150, 64, s * 94, 48); g.bezierCurveTo(s * 50, 38, s * 20, 28, 0, 8);
};
let tex = null;
function art() {
  if (tex) return tex;
  const stache = paint(540, 240, g => {
    g.translate(270, 122); const path = () => { g.beginPath(); half(g, 1); g.closePath(); half(g, -1); g.closePath(); }, gr = g.createLinearGradient(0, -60, 0, 60); gr.addColorStop(0, '#9a4a2a'); gr.addColorStop(1, '#5e2416');
    outlined(g, path, gr, 11); g.strokeStyle = '#3f1510'; g.lineWidth = 5; for (const s of [-1, 1]) for (const [a, b] of [[-22, 0], [-4, 16], [14, 30]]) { g.beginPath(); g.moveTo(s * 26, a); g.bezierCurveTo(s * 64, a - 12, s * 100, b, s * 134, b + 8); g.stroke(); }
    g.strokeStyle = '#d98a5c'; g.lineWidth = 6; for (const s of [-1, 1]) { g.beginPath(); g.moveTo(s * 34, -40); g.bezierCurveTo(s * 60, -46, s * 84, -36, s * 104, -16); g.stroke(); }
  });
  const paw = paint(224, 288, g => {
    const path = () => { g.beginPath(); g.moveTo(66, 268); g.lineTo(66, 170); g.bezierCurveTo(20, 150, 20, 74, 58, 66); g.bezierCurveTo(62, 26, 98, 20, 112, 46); g.bezierCurveTo(128, 20, 164, 28, 166, 68); g.bezierCurveTo(204, 78, 202, 152, 158, 172); g.lineTo(158, 268); g.closePath(); };
    outlined(g, path, '#7d6b73', 11); g.strokeStyle = INK; g.lineWidth = 7; for (const x of [86, 138]) { g.beginPath(); g.moveTo(x, 62); g.lineTo(x + (x < 112 ? 3 : -3), 94); g.stroke(); }
    g.strokeStyle = '#a8959d'; g.lineWidth = 7; g.beginPath(); g.moveTo(48, 100); g.bezierCurveTo(44, 120, 50, 138, 62, 148); g.stroke();
  });
  return tex = { stache, paw };
}
const card = (map, w, h) => { const m = new THREE.Mesh(new THREE.PlaneGeometry(w, h), new THREE.MeshBasicMaterial({ map, transparent: true, alphaTest: .3, toneMapped: false, side: THREE.DoubleSide })); m.userData.noInk = 1; return m; };
export const stacheMesh = w => card(art().stache, w, w * 240 / 540);
export const pawMesh = w => card(art().paw, w, w * 288 / 224);
// where the middle of the face is on each picture; Mouhstache's own is measured, the others follow from where a hat sits
export function facePos(c) { const [hx, hy] = HEAD[c.id], [x, y] = c.id === 'black_bunny' ? [.74, .53] : [hx, Math.min(.62, hy + .2)]; return [(x - .5) * c.bodyW, c.size * (1 - y)]; }
export function putOn(m, c, z = .08) { const [x, y] = facePos(c); c.deco.add(m); m.position.set(x, y, z); m.quaternion.identity(); m.scale.setScalar(1); return m; }
// off the face and into the air, exactly where it was
export function letGo(m) { const p = m.getWorldPosition(new THREE.Vector3()); E.scene.add(m); m.position.copy(p); m.quaternion.copy(E.cam.quaternion); m.scale.setScalar(1); return m; }
export function drop(m) { m.removeFromParent(); m.geometry.dispose(); m.material.dispose(); }
