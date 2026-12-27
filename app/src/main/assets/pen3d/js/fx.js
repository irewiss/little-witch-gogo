// Effects: one particle system per blend mode (soft dots, hearts, confetti, bubbles, leaves, drops, puffs),
// expanding rings on the floor, pillars of light, flares, and text that pops up over the world.
import * as THREE from 'three';
import { E, CAM, toScreen, ppm } from './engine.js';
import { TX } from './tex.js';
import { rnd, clamp, pick, TAU, CLOCK } from './util.js';

const N = 3000;
const VS = `attribute vec3 color; attribute float alpha; attribute float size; attribute float shape; attribute float rot;
uniform float uScale; varying vec3 vC; varying float vA; varying float vS; varying float vR;
void main(){ vC=color; vA=alpha; vS=shape; vR=rot; vec4 mv=modelViewMatrix*vec4(position,1.); gl_Position=projectionMatrix*mv; gl_PointSize=size*uScale; }`;
const FS = `uniform sampler2D map; varying vec3 vC; varying float vA; varying float vS; varying float vR;
void main(){ vec2 p=gl_PointCoord-.5; float c=cos(vR), s=sin(vR); p=vec2(c*p.x-s*p.y, s*p.x+c*p.y)+.5; if(p.x<0.||p.x>1.||p.y<0.||p.y>1.) discard;
 float cx=mod(vS,4.), cy=floor(vS/4.); vec4 t=texture2D(map, vec2((cx+p.x)/4., 1.-(cy+p.y)/2.)); float a=t.a*vA; if(a<.01) discard; gl_FragColor=vec4(t.rgb*vC, a); }`;
class Pool {
  constructor(add) {
    const g = this.g = new THREE.BufferGeometry();
    this.pos = new Float32Array(N * 3); this.col = new Float32Array(N * 3); this.al = new Float32Array(N); this.sz = new Float32Array(N); this.sh = new Float32Array(N); this.ro = new Float32Array(N);
    for (const [k, a, n] of [['position', this.pos, 3], ['color', this.col, 3], ['alpha', this.al, 1], ['size', this.sz, 1], ['shape', this.sh, 1], ['rot', this.ro, 1]]) g.setAttribute(k, new THREE.BufferAttribute(a, n).setUsage(THREE.DynamicDrawUsage));
    this.m = new THREE.ShaderMaterial({ vertexShader: VS, fragmentShader: FS, uniforms: { map: { value: TX.atlas }, uScale: { value: 1 } }, transparent: true, depthWrite: false, blending: add ? THREE.AdditiveBlending : THREE.NormalBlending });
    this.pts = new THREE.Points(g, this.m); this.pts.frustumCulled = false; this.pts.renderOrder = add ? 20 : 10; this.list = [];
  }
  update(dt) {
    const L = this.list; let n = 0;
    for (let i = L.length - 1; i >= 0; i--) {
      const p = L[i]; p.age += dt; if (p.age >= p.life) { L[i] = L[L.length - 1]; L.pop(); continue; }
      const k = p.age / p.life; p.vy -= p.grav * dt; const d = Math.exp(-p.drag * dt); p.vx *= d; p.vy *= d; p.vz *= d;
      p.x += p.vx * dt; p.y += p.vy * dt; p.z += p.vz * dt; if (p.floor !== undefined && p.y < p.floor) { p.y = p.floor; p.vy *= -.35; p.vx *= .6; p.vz *= .6; }
      p.rot += p.vr * dt; if (p.wob) { p.x += Math.sin(p.age * 7 + p.ph) * p.wob * dt; p.z += Math.cos(p.age * 6 + p.ph) * p.wob * dt; }
    }
    for (const p of L) {
      if (n >= N) break; const k = p.age / p.life;
      this.pos[n * 3] = p.x; this.pos[n * 3 + 1] = p.y; this.pos[n * 3 + 2] = p.z;
      this.col[n * 3] = p.r; this.col[n * 3 + 1] = p.gg; this.col[n * 3 + 2] = p.b;
      const fi = p.fadeIn ? clamp(p.age / p.fadeIn) : 1; this.al[n] = p.a * fi * (p.age > p.life * p.hold ? 1 - (k - p.hold) / (1 - p.hold) : 1);
      this.sz[n] = p.size * (p.grow ? 1 + p.grow * k : 1) * (p.pop ? Math.min(1, p.age / .08) : 1); this.sh[n] = p.shape; this.ro[n] = p.rot; n++;
    }
    this.g.setDrawRange(0, n); for (const k in this.g.attributes) this.g.attributes[k].needsUpdate = true;
    this.m.uniforms.uScale.value = ppm() * E.dpr;
  }
}
const C = new THREE.Color();
export const FX = {
  init() {
    this.norm = new Pool(false); this.add = new Pool(true); E.scene.add(this.norm.pts, this.add.pts);
    this.rings = []; this.flares = []; this.pops = []; this.layer = document.getElementById('pops');
    this.ringGeo = new THREE.RingGeometry(.86, 1, 64); this.ringGeo.rotateX(-Math.PI / 2);
    this.pillarGeo = new THREE.CylinderGeometry(1, 1, 1, 32, 1, true); this.pillarGeo.translate(0, .5, 0);
    this.pillarTex = (() => { const c = document.createElement('canvas'); c.width = 4; c.height = 128; const g = c.getContext('2d'); const gr = g.createLinearGradient(0, 0, 0, 128); gr.addColorStop(0, 'rgba(255,255,255,0)'); gr.addColorStop(.6, 'rgba(255,255,255,.5)'); gr.addColorStop(1, 'rgba(255,255,255,1)'); g.fillStyle = gr; g.fillRect(0, 0, 4, 128); return new THREE.CanvasTexture(c); })();
    this.flareGeo = new THREE.PlaneGeometry(1, 1);
  },
  // one particle; o holds what differs from the defaults
  p(o) {
    const pool = o.add ? this.add : this.norm; C.set(o.color || '#ffffff');
    pool.list.push({ x: o.x, y: o.y, z: o.z, vx: o.vx || 0, vy: o.vy || 0, vz: o.vz || 0, life: o.life || 1, age: 0, size: o.size || .2, r: C.r, gg: C.g, b: C.b, a: o.a ?? 1, shape: o.shape || 0, rot: o.rot ?? rnd(TAU), vr: o.vr ?? 0,
      grav: o.grav ?? 0, drag: o.drag ?? 0, hold: o.hold ?? .5, grow: o.grow || 0, pop: o.pop, floor: o.floor, wob: o.wob, ph: rnd(TAU), fadeIn: o.fadeIn });
  },
  // a burst of n particles flying out from a point
  burst(x, y, z, n, o = {}) {
    const cols = Array.isArray(o.color) ? o.color : [o.color || '#ffffff'];
    for (let i = 0; i < n; i++) {
      const a = rnd(TAU), sp = rnd(o.speed?.[0] ?? 1, o.speed?.[1] ?? 3), up = rnd(o.up?.[0] ?? .5, o.up?.[1] ?? 2), fl = o.flat ? 0 : 1;
      this.p({ ...o, x: x + rnd(-1, 1) * (o.spread || 0), y: y + rnd(0, o.spreadY || 0), z: z + rnd(-1, 1) * (o.spread || 0), vx: Math.cos(a) * sp + (o.vx || 0), vy: up * fl + (o.vy || 0), vz: Math.sin(a) * sp + (o.vz || 0),
        color: pick(cols), size: rnd(o.size?.[0] ?? .15, o.size?.[1] ?? .3), life: rnd(o.life?.[0] ?? .6, o.life?.[1] ?? 1.2), vr: rnd(-1, 1) * (o.spin ?? 4) });
    }
  },
  dust(x, z, n = 8, y = .05, s = 1) { this.burst(x, y + .1, z, n, { shape: 7, color: ['#ffffff', '#fff3dc'], size: [.22 * s, .46 * s], speed: [1 * s, 2.6 * s], up: [.2, .9], grav: -.4, drag: 3, life: [.5, .9], a: .75, grow: 1.2, spin: 1 }); },
  hearts(x, y, z, n = 3) { for (let i = 0; i < n; i++) this.p({ x: x + rnd(-.3, .3), y: y + rnd(0, .3), z: z + rnd(-.3, .3), vx: rnd(-.4, .4), vy: rnd(1.2, 2), vz: rnd(-.4, .4), shape: 1, color: pick(['#ff5f9e', '#ff8fbf', '#ff3f7f']), size: rnd(.28, .42), life: rnd(1, 1.5), drag: 1.2, rot: 0, wob: 1.2, pop: 1 }); },
  confetti(x, y, z, n = 60, power = 1) { this.burst(x, y, z, n, { shape: 2, color: ['#ff6fa8', '#ffd34a', '#5ee0c0', '#a98bff', '#ff9a4a', '#ffffff'], size: [.12, .22], speed: [1.5 * power, 5 * power], up: [4 * power, 9 * power], grav: 9, drag: 1.6, life: [1.6, 2.8], spin: 12, hold: .7 }); },
  splash(x, y, z, n = 26) { this.burst(x, y, z, n, { shape: 6, color: ['#bff0ff', '#7fd6f2', '#ffffff'], size: [.12, .26], speed: [1, 3.2], up: [3, 7], grav: 16, life: [.6, 1.1], spin: 0, rot: 0 }); this.ring(x, y + .02, z, 1.6, '#bff0ff', .7, .5); },
  smoke(x, y, z, n = 6, col = '#8a8296') { this.burst(x, y, z, n, { shape: 7, color: col, size: [.4, .8], speed: [.3, 1], up: [.8, 1.6], drag: 1.5, life: [.9, 1.6], a: .7, grow: 1.6, spin: .6 }); },
  // a flat ring that grows on the floor
  ring(x, y, z, r = 2, color = '#ffffff', dur = .6, a = 1, add = true) {
    const m = new THREE.Mesh(this.ringGeo, new THREE.MeshBasicMaterial({ color, transparent: true, opacity: a, depthWrite: false, blending: add ? THREE.AdditiveBlending : THREE.NormalBlending, toneMapped: false, side: THREE.DoubleSide }));
    m.position.set(x, y, z); m.renderOrder = 15; E.scene.add(m); this.rings.push({ m, r, dur, t: 0, a });
  },
  pillar(x, y, z, r, h, color, dur = 1.2) {
    const m = new THREE.Mesh(this.pillarGeo, new THREE.MeshBasicMaterial({ color, map: this.pillarTex, transparent: true, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false, side: THREE.DoubleSide }));
    m.position.set(x, y, z); m.scale.set(r, h, r); m.renderOrder = 16; E.scene.add(m); this.rings.push({ m, pillar: 1, r, dur, t: 0, a: 1 });
  },
  // a camera-facing glow that swells and fades
  flare(x, y, z, size, color, dur = .5, a = 1) {
    const m = new THREE.Mesh(this.flareGeo, new THREE.MeshBasicMaterial({ map: TX.glow, color, transparent: true, depthWrite: false, depthTest: false, blending: THREE.AdditiveBlending, toneMapped: false }));
    m.position.set(x, y, z); m.quaternion.copy(E.cam.quaternion); m.renderOrder = 30; E.scene.add(m); this.flares.push({ m, size, dur, t: 0, a });
  },
  // text that pops up at a world point (or follows obj.x/y/z); cls picks a style
  text(str, x, y, z, cls = '', dur = 1.1, obj = null) {
    // Small talk waits its turn: while a bubble is up (or just went), a new small line is skipped. On a phone one bubble at a
    // time, two on a small tablet, three on a big screen. Big lines (a shout, a challenge) push the oldest bubble away.
    const say = /\b(say|cheer)\b/.test(cls) && !!obj;
    if (say) {
      const m = Math.min(innerWidth, innerHeight), max = m < 430 ? 1 : m < 640 ? 2 : 3, now = performance.now() / 1000;
      const chat = this.pops.filter(p => p.say && p.t < p.dur), mine = chat.find(p => p.obj === obj), big = /\bbig\b/.test(cls);
      if (!big && obj.wish) return;                        // its wish bubble is already up there
      if (!big && !mine && (chat.length >= max || now - (this.lastSay || 0) < (m < 430 ? 2.2 : 1))) return;
      if (mine) mine.t = mine.dur; else if (chat.length >= max) chat.sort((a, b) => b.t - a.t)[0].t = 1e9;
      this.lastSay = now;
    }
    // Action words (BONK!, BOING!) are capped the same way on small screens; big ones and the match's grades always show.
    else if (Math.min(innerWidth, innerHeight) < 640 && !/\b(big|grade|move|hype)\b/.test(cls)) {
      const m = Math.min(innerWidth, innerHeight), act = this.pops.filter(p => !p.say && p.t < p.dur && !p.vip).length;
      if (act >= (m < 430 ? 2 : 4)) return;
    }
    const el = document.createElement('div'); el.className = 'pop ' + cls; el.textContent = str; el.style.setProperty('--d', dur + 's'); this.layer.appendChild(el);
    this.pops.push({ el, x, y, z, obj, t: 0, dur, dx: rnd(-.25, .25), say, vip: /\b(big|grade|move|hype)\b/.test(cls) });
  },
  banner(html, cls = '', dur = 1.6) {
    // one title at a time: a new one takes the old one's place
    for (const o of document.querySelectorAll('.banner')) o.remove();
    const el = document.createElement('div'); el.className = 'banner ' + cls; el.innerHTML = html; document.getElementById('banners').appendChild(el);
    setTimeout(() => el.classList.add('out'), dur * 1000); setTimeout(() => el.remove(), dur * 1000 + 600); return el;
  },
  flash(color = '#ffffff', a = .85, dur = .35) {
    const el = document.getElementById('flash'); el.style.transition = 'none'; el.style.background = color; el.style.opacity = a;
    requestAnimationFrame(() => { el.style.transition = `opacity ${dur}s ease-out`; el.style.opacity = 0; });
  },
  shake(v) { CAM.shake = Math.max(CAM.shake, v); },
  update(dt) {
    this.norm.update(dt); this.add.update(dt);
    for (let i = this.rings.length - 1; i >= 0; i--) {
      const r = this.rings[i]; r.t += dt; const k = clamp(r.t / r.dur);
      if (r.pillar) { const s = r.r * (1 + k * .4); r.m.scale.x = r.m.scale.z = s * (k < .15 ? k / .15 : 1); r.m.material.opacity = (1 - k) * r.a; }
      else { const s = .15 + r.r * (1 - Math.pow(1 - k, 2.4)); r.m.scale.set(s, 1, s); r.m.material.opacity = (1 - k) * r.a; }
      if (k >= 1) { E.scene.remove(r.m); r.m.material.dispose(); this.rings.splice(i, 1); }
    }
    for (let i = this.flares.length - 1; i >= 0; i--) {
      const f = this.flares[i]; f.t += dt; const k = clamp(f.t / f.dur); const s = f.size * (.4 + .6 * Math.sin(Math.min(1, k * 2.2) * Math.PI / 2)); f.m.scale.set(s, s, 1); f.m.material.opacity = f.a * (1 - k * k);
      if (k >= 1) { E.scene.remove(f.m); f.m.material.dispose(); this.flares.splice(i, 1); }
    }
    const top = document.body.classList.contains('cine') ? innerHeight * .09 + 34 : 34; // a bubble never slides out of the top while its owner is in sight
    for (let i = this.pops.length - 1; i >= 0; i--) {
      const p = this.pops[i]; p.t += dt; const o = p.obj;
      const [sx, sy0] = toScreen(o ? o.x + p.dx : p.x, (o ? o.y + (o.top || 1.2) : p.y) + p.t * .6, o ? o.z - p.dx : p.z), sy = o && p.say && sy0 > -40 ? Math.max(sy0, top) : sy0;
      p.el.style.transform = `translate(${(sx / E.pk).toFixed(1)}px,${(sy / E.pk).toFixed(1)}px) translate(-50%,-100%)`; // the layer is zoomed by --pk
      if (p.t > p.dur) { p.el.remove(); this.pops.splice(i, 1); }
    }
  },
  clearPops() { for (const p of this.pops) p.el.remove(); this.pops = []; },
};
