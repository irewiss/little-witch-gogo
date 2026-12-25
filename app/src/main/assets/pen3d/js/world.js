// The world inside the magic chest: a grassy pen on a terrace at the foot of the castle, in a miniature city
// that is always at night. Fence, lanterns, fairy lights, the pond, the trampoline, the cannon, the disco floor.
import * as THREE from 'three';
import { E, RIGHT } from './engine.js';
import { TX } from './tex.js';
import { rnd, TAU, clamp, lerp } from './util.js';

export const PEN = 16, EDGE = 18.6, LO = -2.6; // pen size, magic wall around the terrace
export const RING = { x: 5.2, z: 5.2, h: 2.4, top: .72, rope: [1.02, 1.36, 1.7] };
export const POND = { x: 12.9, z: 3.5, r: 1.65 };
export const TRAMP = { x: 11.9, z: 10.7, r: 1.0, y: .46, sag: 0, sv: 0 };
export const CANNON = { x: 14.5, z: 14.5, yaw: 0, load: null, t: 0, recoil: 0 };
export const DISCO = { x: 3.4, z: 12.6, s: 3.2 };
export const BEDS = [{ x: 8.9, z: 14.7 }, { x: 10.8, z: 15.0 }];
export const STOOLS = [{ x: 1.4, z: 9.2 }, { x: 6.2, z: 15.0 }];
export const PEDESTAL = { x: 9.3, z: 2.0 };
export const LOG = { x: 15.0, z: 8.6 };
export const SEESAW = { x: 9.0, z: 12.0, a: 0, av: 0, MAX: .24, seat: [null, null] }; // plank along screen-right
export const PINATA = { x: 11.2, z: 6.5, hy: 3.0, L: 1.2, dx: 0, dz: 0, vx: 0, vz: 0, hits: 0, alive: true, t: 0 };
export const W = { lights: [], spots: [], disco: null, mats: {}, t: 0, nightK: 1 };

const toon = (color, o = {}) => new THREE.MeshStandardMaterial({ color, roughness: .85, metalness: 0, ...o });
function add(m, x = 0, y = 0, z = 0, cast = true, recv = true) { m.position.set(x, y, z); m.castShadow = cast; m.receiveShadow = recv; E.scene.add(m); return m; }

// a painted picture standing up in the world, facing the camera like the critters
const loader = new THREE.TextureLoader();
export function tex(url) { const t = loader.load(url); t.colorSpace = THREE.SRGBColorSpace; t.anisotropy = 4; return t; }
export function billboard(url, h, x, z, aspect, y = 0) {
  const g = new THREE.PlaneGeometry(h * aspect, h); g.translate(0, h / 2, 0);
  const m = new THREE.Mesh(g, new THREE.MeshBasicMaterial({ map: tex(url), transparent: true, alphaTest: .35, toneMapped: false, color: '#cdd0e8' }));
  m.quaternion.copy(E.cam.quaternion); m.position.set(x, y, z); E.scene.add(m); W.lit = W.lit || []; W.lit.push(m); return m;
}

export function buildWorld() {
  const S = E.scene;
  S.background = (() => { const c = document.createElement('canvas'); c.width = 4; c.height = 256; const g = c.getContext('2d'); const gr = g.createLinearGradient(0, 0, 0, 256); gr.addColorStop(0, '#070414'); gr.addColorStop(.6, '#1a0f33'); gr.addColorStop(1, '#2c1840'); g.fillStyle = gr; g.fillRect(0, 0, 4, 256); const t = new THREE.CanvasTexture(c); t.colorSpace = THREE.SRGBColorSpace; return t; })();
  // light: a cool moon, a violet sky, warm lanterns
  W.hemi = new THREE.HemisphereLight('#8d9cff', '#3a2440', 1.25); S.add(W.hemi);
  const moon = W.moon = new THREE.DirectionalLight('#c4d0ff', 1.6); moon.position.set(-14, 26, 6); moon.target.position.set(8, 0, 8); S.add(moon, moon.target);
  moon.castShadow = true; moon.shadow.mapSize.set(2048, 2048); const sc = moon.shadow.camera; sc.left = -16; sc.right = 16; sc.top = 16; sc.bottom = -16; sc.near = 1; sc.far = 70; moon.shadow.bias = -.0006; moon.shadow.normalBias = .03;
  // ground
  TX.grass.repeat.set(4, 4);
  add(new THREE.Mesh(new THREE.PlaneGeometry(PEN, PEN).rotateX(-Math.PI / 2), toon('#ffffff', { map: TX.grass })), 8, 0, 8, false, true);
  const cob = TX.cobble.clone(); cob.needsUpdate = true; cob.repeat.set(5, 5); cob.wrapS = cob.wrapT = THREE.RepeatWrapping;
  add(new THREE.Mesh(new THREE.PlaneGeometry(22.4, 22.4).rotateX(-Math.PI / 2), toon('#b9b0cc', { map: cob })), 8, -.012, 8, false, true);
  const wall = new THREE.Mesh(new THREE.BoxGeometry(22.4, 3.2, 22.4), toon('#5a4c6a', { map: cob })); add(wall, 8, -1.62, 8, false, true);
  const st = TX.cobble.clone(); st.needsUpdate = true; st.repeat.set(14, 14); st.wrapS = st.wrapT = THREE.RepeatWrapping;
  add(new THREE.Mesh(new THREE.PlaneGeometry(110, 110).rotateX(-Math.PI / 2), toon('#5c5470', { map: st })), 8, -3.2, 8, false, true);
  buildFence(); buildLanterns(); buildCity(); buildPond(); buildTramp(); buildCannon(); buildDisco(); buildDecor(); buildSky();
}

function buildFence() {
  const post = new THREE.BoxGeometry(.14, .78, .14); post.translate(0, .39, 0);
  const cap = new THREE.ConeGeometry(.12, .16, 4); cap.rotateY(Math.PI / 4); cap.translate(0, .86, 0);
  const pts = []; for (let i = 0; i <= PEN; i++) { pts.push([i, 0], [i, PEN]); if (i > 0 && i < PEN) pts.push([0, i], [PEN, i]); }
  const gate = (x, z) => z === PEN && x > 7 && x < 9;
  const keep = pts.filter(([x, z]) => !gate(x, z));
  const wm = toon('#b07a48', { map: TX.wood }), im = new THREE.InstancedMesh(post, wm, keep.length), ic = new THREE.InstancedMesh(cap, toon('#e9d3a8'), keep.length), M = new THREE.Matrix4();
  keep.forEach(([x, z], i) => { M.makeTranslation(x, 0, z); im.setMatrixAt(i, M); ic.setMatrixAt(i, M); });
  im.castShadow = im.receiveShadow = true; ic.castShadow = true; E.scene.add(im, ic);
  const rail = (x0, z0, x1, z1) => { const l = Math.hypot(x1 - x0, z1 - z0); for (const y of [.3, .6]) { const m = new THREE.Mesh(new THREE.BoxGeometry(l, .08, .06), wm); m.position.set((x0 + x1) / 2, y, (z0 + z1) / 2); m.rotation.y = -Math.atan2(z1 - z0, x1 - x0); m.castShadow = true; E.scene.add(m); } };
  rail(0, 0, PEN, 0); rail(0, 0, 0, PEN); rail(PEN, 0, PEN, PEN); rail(0, PEN, 7, PEN); rail(9, PEN, PEN, PEN);
  // the gate stands open
  const g = new THREE.Group(); for (const y of [.3, .6]) { const m = new THREE.Mesh(new THREE.BoxGeometry(1.9, .08, .06), wm); m.position.set(.95, y, 0); m.castShadow = true; g.add(m); }
  for (const x of [.5, 1.4]) { const m = new THREE.Mesh(new THREE.BoxGeometry(.08, .5, .05), wm); m.position.set(x, .45, 0); g.add(m); }
  g.position.set(9, 0, PEN); g.rotation.y = -1.2; E.scene.add(g);
}
function lanternAt(x, z, light) {
  const pm = toon('#3a2b3e', { roughness: .6, metalness: .3 });
  add(new THREE.Mesh(new THREE.CylinderGeometry(.06, .09, 2.3, 8).translate(0, 1.15, 0), pm), x, 0, z);
  add(new THREE.Mesh(new THREE.BoxGeometry(.5, .06, .06), pm), x, 2.25, z);
  const lamp = add(new THREE.Mesh(new THREE.SphereGeometry(.24, 16, 12).scale(1, 1.25, 1), new THREE.MeshStandardMaterial({ color: '#ffd9a0', emissive: '#ffa24a', emissiveIntensity: 2.2 })), x, 1.98, z, false, false);
  const gl = new THREE.Mesh(new THREE.PlaneGeometry(1, 1), new THREE.MeshBasicMaterial({ map: TX.glow, color: '#ffb35a', transparent: true, opacity: .75, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false }));
  gl.quaternion.copy(E.cam.quaternion); gl.scale.setScalar(2.4); gl.position.set(x, 1.98, z); gl.renderOrder = 18; E.scene.add(gl);
  if (light) { const L = new THREE.PointLight('#ffae5c', 9, 10, 1.4); L.position.set(x, 2.1, z); E.scene.add(L); W.lights.push(L); }
  return [x, 1.98, z];
}
function buildLanterns() {
  const P = [[-.6, -.6, 1], [PEN + .6, -.6, 1], [-.6, PEN + .6, 1], [PEN + .6, PEN + .6, 1], [-.6, 8, 0], [PEN + .6, 8, 0], [8, -.6, 0]].map(([x, z, l]) => lanternAt(x, z, l));
  // strings of fairy lights between the lanterns
  const order = [0, 6, 1, 5, 3, 2, 4, 0], bulbs = [];
  for (let i = 0; i < order.length - 1; i++) { const a = P[order[i]], b = P[order[i + 1]]; const n = Math.round(Math.hypot(b[0] - a[0], b[2] - a[2]) / .7); for (let k = 1; k < n; k++) { const t = k / n; bulbs.push([lerp(a[0], b[0], t), lerp(a[1], b[1], t) - Math.sin(t * Math.PI) * .9 + .12, lerp(a[2], b[2], t)]); } }
  const g = new THREE.SphereGeometry(.07, 8, 6), m = new THREE.MeshBasicMaterial({ toneMapped: false }), im = new THREE.InstancedMesh(g, m, bulbs.length), M = new THREE.Matrix4(), C = new THREE.Color();
  const cols = ['#ffd46a', '#ff8fc6', '#7ff0d0', '#b9a2ff'];
  bulbs.forEach((p, i) => { M.makeTranslation(...p); im.setMatrixAt(i, M); im.setColorAt(i, C.set(cols[i % 4]).multiplyScalar(1.6)); }); E.scene.add(im); W.bulbs = { im, n: bulbs.length, cols };
}
function buildCity() {
  // houses around the terrace, lower down; their windows are lit
  const spots = []; for (let x = -26; x <= 42; x += 3.4) for (let z = -26; z <= 42; z += 3.4) { if (x > -6 && x < 22 && z > -6 && z < 22) continue; if (x < -6 && z < -6 && x > -22 && z > -22) continue; if (Math.random() < .2) continue; spots.push([x + rnd(-.5, .5), z + rnd(-.5, .5)]); }
  const n = spots.length, body = new THREE.InstancedMesh(new THREE.BoxGeometry(1, 1, 1).translate(0, .5, 0), toon('#ffffff'), n), roof = new THREE.InstancedMesh(new THREE.ConeGeometry(.78, 1, 4).rotateY(Math.PI / 4).translate(0, .5, 0), toon('#ffffff'), n);
  const winG = new THREE.PlaneGeometry(.28, .4), win = new THREE.InstancedMesh(winG, new THREE.MeshBasicMaterial({ color: '#ffcf7a', toneMapped: false }), n * 4);
  const M = new THREE.Matrix4(), Q = new THREE.Quaternion(), V = new THREE.Vector3(), Sc = new THREE.Vector3(), C = new THREE.Color(); let wi = 0;
  const walls = ['#d9c3a8', '#c9b6d6', '#e2d2bc', '#b8c7d6', '#d6b6b0'], roofs = ['#7a2b4a', '#3e4f7a', '#8a4a2a', '#4a6a4a', '#5a3a6a'];
  spots.forEach(([x, z], i) => {
    const w = rnd(1.8, 2.8), d = rnd(1.8, 2.8), h = rnd(1.6, 3.4), y = -3.2;
    M.compose(V.set(x, y, z), Q.identity(), Sc.set(w, h, d)); body.setMatrixAt(i, M); body.setColorAt(i, C.set(walls[i % 5]).multiplyScalar(.75));
    M.compose(V.set(x, y + h, z), Q.identity(), Sc.set(w * 1.15, rnd(1, 1.8), d * 1.15)); roof.setMatrixAt(i, M); roof.setColorAt(i, C.set(roofs[(i * 3) % 5]));
    for (let k = 0; k < 2; k++) { if (Math.random() < .3) continue; // two lit windows on each side that faces the camera
      M.compose(V.set(x + w / 2 + .01, y + h * rnd(.35, .7), z + rnd(-d / 3, d / 3)), Q.setFromAxisAngle(new THREE.Vector3(0, 1, 0), Math.PI / 2), Sc.set(1, 1, 1)); win.setMatrixAt(wi++, M);
      M.compose(V.set(x + rnd(-w / 3, w / 3), y + h * rnd(.35, .7), z + d / 2 + .01), Q.identity(), Sc.set(1, 1, 1)); win.setMatrixAt(wi++, M); }
  });
  win.count = wi; body.receiveShadow = true; E.scene.add(body, roof, win);
  // the castle at the far corner
  const cm = toon('#8e86a6'), rm = toon('#5a3a6a'), wm = new THREE.MeshBasicMaterial({ color: '#ffcf7a', toneMapped: false });
  const cx = -11, cz = -11, cy = -3.2;
  add(new THREE.Mesh(new THREE.BoxGeometry(9, 10, 9).translate(0, 5, 0), cm), cx, cy, cz, false, true);
  for (const [dx, dz, h] of [[4.5, 4.5, 14], [-4.5, 4.5, 12], [4.5, -4.5, 12], [-4.5, -4.5, 13], [0, 0, 19]]) {
    const r = dx || dz ? 1.6 : 2.2; add(new THREE.Mesh(new THREE.CylinderGeometry(r, r * 1.05, h, 16).translate(0, h / 2, 0), cm), cx + dx, cy, cz + dz, false, true);
    add(new THREE.Mesh(new THREE.ConeGeometry(r * 1.3, r * 2.6, 16).translate(0, r * 1.3, 0), rm), cx + dx, cy + h, cz + dz, false, false);
    for (let k = 0; k < 3; k++) { const a = Math.PI / 4 + rnd(-.4, .4), wy = cy + h * (.4 + k * .17); const m = new THREE.Mesh(new THREE.PlaneGeometry(.45, .8), wm); m.position.set(cx + dx + Math.cos(a) * (r + .02), wy, cz + dz + Math.sin(a) * (r + .02)); m.rotation.y = Math.PI / 2 - a; E.scene.add(m); }
    const flag = new THREE.Mesh(new THREE.PlaneGeometry(1.2, .6).translate(.6, 0, 0), new THREE.MeshStandardMaterial({ color: '#d83a6a', side: THREE.DoubleSide })); flag.position.set(cx + dx, cy + h + r * 2.6 + .1, cz + dz); E.scene.add(flag); (W.flags = W.flags || []).push(flag);
  }
}
function buildSky() {
  // stars stay still on screen; they twinkle. Soft round dots only.
  const n = 260, pos = new Float32Array(n * 3), ph = new Float32Array(n), sz = new Float32Array(n);
  for (let i = 0; i < n; i++) { pos[i * 3] = rnd(-1, 1); pos[i * 3 + 1] = rnd(-1, 1); pos[i * 3 + 2] = -380; ph[i] = rnd(TAU); sz[i] = rnd(1.5, 4.5) * (Math.random() < .08 ? 2 : 1); }
  const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.BufferAttribute(pos, 3)); g.setAttribute('ph', new THREE.BufferAttribute(ph, 1)); g.setAttribute('sz', new THREE.BufferAttribute(sz, 1));
  const m = W.starM = new THREE.ShaderMaterial({ uniforms: { t: { value: 0 }, sx: { value: 1 }, sy: { value: 1 }, dpr: { value: 1 } }, transparent: true, depthWrite: false, blending: THREE.AdditiveBlending,
    vertexShader: `attribute float ph; attribute float sz; uniform float t, sx, sy, dpr; varying float vA; void main(){ vA=.45+.55*sin(t*1.7+ph*3.); gl_Position=projectionMatrix*vec4(position.x*sx, position.y*sy, position.z, 1.); gl_PointSize=sz*dpr; }`,
    fragmentShader: `varying float vA; void main(){ float d=length(gl_PointCoord-.5); float a=smoothstep(.5,.0,d); gl_FragColor=vec4(vec3(1.,.95,.85)*a*vA,1.); }` });
  const p = new THREE.Points(g, m); p.frustumCulled = false; p.renderOrder = -10; E.cam.add(p); W.stars = p;
}
function buildPond() {
  const P = POND;
  const wm = W.mats.water = new THREE.ShaderMaterial({ uniforms: { t: { value: 0 }, rip: { value: new THREE.Vector4(0, 0, -9, 0) } }, transparent: true,
    vertexShader: `varying vec2 vU; void main(){ vU=position.xy; gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.); }`,
    fragmentShader: `uniform float t; uniform vec4 rip; varying vec2 vU; void main(){ float r=length(vU); float w=sin(r*9.-t*2.2)*.5+.5; float w2=sin(vU.x*5.+t*1.3)*sin(vU.y*6.-t*1.1);
      float hit=rip.z>-1.? sin(length(vU-rip.xy)*14.-(t-rip.z)*10.)*exp(-(t-rip.z)*1.8)*smoothstep(3.,0.,length(vU-rip.xy)) : 0.;
      vec3 c=mix(vec3(.08,.22,.42), vec3(.2,.55,.75), smoothstep(1.6,.2,r)); c+=vec3(.25,.35,.5)*pow(w*.5+w2*.25+.25,4.)+vec3(.5,.7,.9)*max(hit,0.)*.6;
      float moon=smoothstep(.55,.0,length(vU-vec2(-.4,.3)))*(.7+.3*w2); c+=vec3(.9,.92,1.)*moon*.45; gl_FragColor=vec4(c, .93); }` });
  const water = new THREE.Mesh(new THREE.CircleGeometry(P.r, 48), wm); water.rotation.x = -Math.PI / 2; water.position.set(P.x, .03, P.z); water.renderOrder = 2; E.scene.add(water); W.water = water;
  const rock = new THREE.DodecahedronGeometry(.28, 0), rm = toon('#8a8498'), n = 22, im = new THREE.InstancedMesh(rock, rm, n), M = new THREE.Matrix4(), Q = new THREE.Quaternion(), V = new THREE.Vector3(), Sc = new THREE.Vector3();
  for (let i = 0; i < n; i++) { const a = i / n * TAU; M.compose(V.set(P.x + Math.cos(a) * (P.r + .1), .05, P.z + Math.sin(a) * (P.r + .1)), Q.setFromEuler(new THREE.Euler(rnd(3), rnd(3), rnd(3))), Sc.set(rnd(.8, 1.3), rnd(.6, .9), rnd(.8, 1.3))); im.setMatrixAt(i, M); }
  im.castShadow = im.receiveShadow = true; E.scene.add(im);
  for (const [dx, dz, s] of [[-.6, .4, .32], [.5, -.5, .26], [.2, .8, .22]]) { const pad = new THREE.Mesh(new THREE.CircleGeometry(s, 16, .4, TAU - .5), toon('#4f9a52')); pad.rotation.x = -Math.PI / 2; pad.position.set(P.x + dx, .05, P.z + dz); E.scene.add(pad); }
}
function buildTramp() {
  const T = TRAMP, g = new THREE.Group(); g.position.set(T.x, 0, T.z); E.scene.add(g);
  const frame = new THREE.Mesh(new THREE.TorusGeometry(T.r, .1, 10, 40), toon('#ff6fa8', { roughness: .5 })); frame.rotation.x = Math.PI / 2; frame.position.y = T.y; frame.castShadow = true; g.add(frame);
  for (let i = 0; i < 6; i++) { const a = i / 6 * TAU; const leg = new THREE.Mesh(new THREE.CylinderGeometry(.05, .05, T.y).translate(0, T.y / 2, 0), toon('#5a4c6a')); leg.position.set(Math.cos(a) * T.r * .92, 0, Math.sin(a) * T.r * .92); leg.castShadow = true; g.add(leg); }
  const mc = document.createElement('canvas'); mc.width = mc.height = 128; const x = mc.getContext('2d'); x.fillStyle = '#2a2140'; x.fillRect(0, 0, 128, 128); x.strokeStyle = '#ffd34a'; x.lineWidth = 6; x.beginPath(); x.arc(64, 64, 30, 0, TAU); x.stroke(); x.beginPath(); x.arc(64, 64, 52, 0, TAU); x.stroke();
  const mt = new THREE.CanvasTexture(mc); mt.colorSpace = THREE.SRGBColorSpace;
  const mat = new THREE.Mesh(new THREE.CircleGeometry(T.r * .95, 40), toon('#ffffff', { map: mt })); mat.rotation.x = -Math.PI / 2; mat.position.y = T.y; mat.receiveShadow = true; g.add(mat); T.mat = mat;
}
function buildCannon() {
  const C = CANNON, g = C.g = new THREE.Group(); g.position.set(C.x, 0, C.z); E.scene.add(g);
  const wood = toon('#8a5a32', { map: TX.wood }), bronze = new THREE.MeshStandardMaterial({ color: '#c8913c', roughness: .35, metalness: .85 });
  const car = new THREE.Mesh(new THREE.BoxGeometry(.7, .35, 1.1), wood); car.position.y = .42; car.castShadow = true; g.add(car);
  for (const s of [-1, 1]) { const w = new THREE.Mesh(new THREE.CylinderGeometry(.34, .34, .1, 18), wood); w.rotation.z = Math.PI / 2; w.position.set(s * .42, .34, .1); w.castShadow = true; g.add(w); const hub = new THREE.Mesh(new THREE.CylinderGeometry(.1, .1, .12, 10), bronze); hub.rotation.z = Math.PI / 2; hub.position.copy(w.position); g.add(hub); }
  const bar = C.barrel = new THREE.Group(); bar.position.set(0, .7, .05); g.add(bar);
  const tube = new THREE.Mesh(new THREE.CylinderGeometry(.24, .32, 1.5, 20, 1, true), bronze); tube.rotation.x = Math.PI / 2; tube.position.z = -.45; tube.castShadow = true; bar.add(tube);
  const back = new THREE.Mesh(new THREE.SphereGeometry(.32, 16, 10), bronze); back.position.z = .3; bar.add(back);
  const lip = new THREE.Mesh(new THREE.TorusGeometry(.25, .06, 8, 20), bronze); lip.position.z = -1.2; bar.add(lip);
  const hole = new THREE.Mesh(new THREE.CircleGeometry(.22, 16), new THREE.MeshBasicMaterial({ color: '#120a10' })); hole.position.z = -1.19; hole.rotation.y = Math.PI; bar.add(hole);
  bar.rotation.x = .62; // tilted up
  C.fuse = new THREE.Mesh(new THREE.SphereGeometry(.05, 6, 6), new THREE.MeshBasicMaterial({ color: '#ffb04a', toneMapped: false })); C.fuse.position.set(0, .32, .3); bar.add(C.fuse);
}
function buildDisco() {
  const D = DISCO, n = 4, s = D.s / n, g = new THREE.BoxGeometry(s * .94, .08, s * .94), m = new THREE.MeshBasicMaterial({ color: '#ffffff', toneMapped: false });
  const im = new THREE.InstancedMesh(g, m, n * n), M = new THREE.Matrix4(); let i = 0;
  for (let a = 0; a < n; a++) for (let b = 0; b < n; b++) { M.makeTranslation(D.x - D.s / 2 + s * (a + .5), .04, D.z - D.s / 2 + s * (b + .5)); im.setMatrixAt(i++, M); }
  E.scene.add(im); D.tiles = im; for (let k = 0; k < n * n; k++) im.setColorAt(k, new THREE.Color('#ff4f9a'));
  const pm = toon('#3a2b3e', { metalness: .4, roughness: .5 });
  add(new THREE.Mesh(new THREE.CylinderGeometry(.05, .07, 3.6).translate(0, 1.8, 0), pm), D.x - D.s / 2 - .3, 0, D.z - D.s / 2 - .3);
  const arm = new THREE.Mesh(new THREE.CylinderGeometry(.035, .035, 2.6), pm); arm.rotation.z = Math.PI / 2; arm.rotation.y = -Math.PI / 4; add(arm, D.x - D.s / 2 - .3 + .92, 3.55, D.z - D.s / 2 - .3 + .92);
  const ball = D.ball = new THREE.Mesh(new THREE.IcosahedronGeometry(.42, 2), new THREE.MeshStandardMaterial({ color: '#e8e8ff', metalness: 1, roughness: .15, flatShading: true, emissive: '#30305a' }));
  add(ball, D.x, 3.05, D.z, true, false);
  D.light = new THREE.PointLight('#ff6fa8', 0, 7, 1.5); D.light.position.set(D.x, 2.2, D.z); E.scene.add(D.light);
  // spots of light from the mirror ball, turning on the floor
  D.dots = []; const dg = new THREE.CircleGeometry(.13, 12); dg.rotateX(-Math.PI / 2);
  for (let k = 0; k < 26; k++) { const dm = new THREE.Mesh(dg, new THREE.MeshBasicMaterial({ color: '#ffffff', transparent: true, opacity: .8, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false })); dm.renderOrder = 3; E.scene.add(dm); D.dots.push({ m: dm, a: rnd(TAU), r: rnd(.4, D.s * .75), y: .1 }); }
}
function buildDecor() {
  BEDS.forEach(b => b.m = billboard('img/pen/hay_bed.webp', .9, b.x, b.z, 441 / 311));
  STOOLS.forEach(s => s.m = billboard('img/pen/mushroom_stool.webp', 1.1, s.x, s.z, 347 / 332));
  LOG.m = billboard('img/pen/log_tunnel.webp', 1.05, LOG.x, LOG.z, 459 / 300);
  for (const [x, z] of [[7.8, 8.6], [1.5, 3.4], [15.1, 12.4], [9.6, 6.6], [1.2, 15.2]]) billboard('img/pen/flower_patch.webp', .7, x, z, 394 / 257);
  billboard('img/pen/water_bowl.webp', .62, 13.2, 15.3, 369 / 248);
  // the belt's pedestal
  const pm = new THREE.MeshStandardMaterial({ color: '#4a2a66', roughness: .5 }), gm = new THREE.MeshStandardMaterial({ color: '#e6b64a', metalness: .8, roughness: .3 });
  add(new THREE.Mesh(new THREE.CylinderGeometry(.34, .42, .9, 16).translate(0, .45, 0), pm), PEDESTAL.x, 0, PEDESTAL.z);
  add(new THREE.Mesh(new THREE.CylinderGeometry(.42, .42, .07, 16), gm), PEDESTAL.x, .92, PEDESTAL.z);
}

// What is under a point: the floor height and what kind of floor it is.
export function groundAt(x, z) {
  if (Math.abs(x - RING.x) < RING.h && Math.abs(z - RING.z) < RING.h) return [RING.top, 'ring'];
  if (Math.abs(x - RING.x) < RING.h + .35 && Math.abs(z - RING.z) < RING.h + .35) return [RING.top, 'apron'];
  const dt = Math.hypot(x - TRAMP.x, z - TRAMP.z); if (dt < TRAMP.r * .95) return [TRAMP.y - TRAMP.sag, 'tramp'];
  if (Math.hypot(x - POND.x, z - POND.z) < POND.r - .1) return [-.38, 'water'];
  if (Math.hypot(x - CANNON.x, z - CANNON.z) < .55) return [.62, 'cannon'];
  if (Math.hypot(x - PEDESTAL.x, z - PEDESTAL.z) < .4) return [.95, 'pedestal'];
  if (Math.abs(x - DISCO.x) < DISCO.s / 2 && Math.abs(z - DISCO.z) < DISCO.s / 2) return [.08, 'disco'];
  const su = (x - SEESAW.x) * RIGHT.x + (z - SEESAW.z) * RIGHT.z, sv = -(x - SEESAW.x) * RIGHT.z + (z - SEESAW.z) * RIGHT.x;
  if (Math.abs(su) < 1.45 && Math.abs(sv) < .3) return [seeY(su), 'seesaw'];
  return [0, x < 0 || z < 0 || x > PEN || z > PEN ? 'path' : 'grass'];
}
export const seeY = u => .45 - u * Math.sin(SEESAW.a); // top of the seesaw plank at u metres along it
// places a walking critter must go around (circles: x, z, r)
export const BLOCKS = [[POND.x, POND.z, POND.r + .25], [TRAMP.x, TRAMP.z, TRAMP.r + .3], [CANNON.x, CANNON.z, .9], [PEDESTAL.x, PEDESTAL.z, .6], [LOG.x, LOG.z, .7],
  ...[-1, 0, 1].map(k => [SEESAW.x + RIGHT.x * k, SEESAW.z + RIGHT.z * k, .45]), [PINATA.x - .75, PINATA.z - .75, .3]];
export function blocked(x, z, r = .3) {
  if (x < .35 || z < .35 || x > PEN - .35 || z > PEN - .35) return true;
  if (Math.abs(x - RING.x) < RING.h + .45 + r && Math.abs(z - RING.z) < RING.h + .45 + r) return true;
  for (const [bx, bz, br] of BLOCKS) if (Math.hypot(x - bx, z - bz) < br + r) return true;
  return false;
}
export function freeSpot(tries = 30, fn) { for (let i = 0; i < tries; i++) { const x = rnd(.8, PEN - .8), z = rnd(.8, PEN - .8); if (!blocked(x, z, .4) && (!fn || fn(x, z))) return [x, z]; } return [8.5, 10.5]; }

export function updateWorld(dt, t, music) {
  W.t = t; if (W.mats.water) W.mats.water.uniforms.t.value = t;
  if (W.starM) { const c = E.cam; W.starM.uniforms.t.value = t; W.starM.uniforms.sx.value = c.right; W.starM.uniforms.sy.value = c.top; W.starM.uniforms.dpr.value = E.dpr; }
  if (W.flags) W.flags.forEach((f, i) => { f.rotation.y = Math.sin(t * 1.3 + i) * .4; });
  // trampoline mat springs back
  TRAMP.sv += (-TRAMP.sag * 120 - TRAMP.sv * 9) * dt; TRAMP.sag += TRAMP.sv * dt; TRAMP.mat.position.y = TRAMP.y - TRAMP.sag; TRAMP.mat.scale.setScalar(1 - TRAMP.sag * .1);
  // disco tiles on the beat (112 bpm)
  const D = DISCO, beat = t * 112 / 60, C = W._c || (W._c = new THREE.Color()), cols = ['#ff4f9a', '#ffd34a', '#3fe0c0', '#8f6bff', '#ff8a3a'];
  if (Math.floor(beat) !== D.lastBeat) { D.lastBeat = Math.floor(beat); for (let i = 0; i < 16; i++) D.tiles.setColorAt(i, C.set(cols[(i * 7 + D.lastBeat * 3 + (i % 3)) % 5]).multiplyScalar(Math.random() < .3 ? .25 : 1)); D.tiles.instanceColor.needsUpdate = true; D.light.color.set(cols[D.lastBeat % 5]); }
  const pulse = 1 - (beat % 1); D.tiles.material.color.setScalar(.45 + pulse * .45); D.light.intensity = 3 + pulse * 5;
  D.ball.rotation.y = t * .8; for (const d of D.dots) { const a = d.a + t * .55; d.m.position.set(D.x + Math.cos(a) * d.r, .1, D.z + Math.sin(a) * d.r); d.m.material.opacity = .35 + .45 * Math.abs(Math.sin(t * 3 + d.a * 5)); }
  // fairy lights breathe
  if (W.bulbs && Math.floor(t * 4) !== W.bulbs.lt) { W.bulbs.lt = Math.floor(t * 4); const b = W.bulbs; for (let i = 0; i < b.n; i++) b.im.setColorAt(i, C.set(b.cols[i % 4]).multiplyScalar(1 + .9 * Math.max(0, Math.sin(t * 2 + i * .7)))); b.im.instanceColor.needsUpdate = true; }
  // the cannon
  const Cn = CANNON; Cn.recoil = Math.max(0, Cn.recoil - dt * 3); Cn.g.rotation.y = Cn.yaw; Cn.barrel.position.z = .05 + Cn.recoil * .35; Cn.fuse.visible = !!Cn.load && (Cn.lit ? Math.sin(t * 40) > 0 : true);
}
