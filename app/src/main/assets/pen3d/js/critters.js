// The critters: painted cards standing in the 3D pen (they turn to face the camera), with squash and stretch,
// hops, throws, tumbles, naps, swims, dances, and everything they do on their own.
import * as THREE from 'three';
import { E, VIEW, RIGHT } from './engine.js';
import { TX } from './tex.js';
import { HEAD, hatMesh } from './hats.js';
import { FX } from './fx.js';
import { AU, buzz } from './audio.js';
import { rec } from './state.js';
import { W, groundAt, blocked, freeSpot, RING, POND, TRAMP, CANNON, DISCO, BEDS, STOOLS, wallBounce, clampPen, tex } from './world.js';
import { clamp, lerp, damp, rnd, pick, chance, TAU, CLOCK } from './util.js';

// size = body height in metres; word = what it says; el = the colour of its finisher
export const DATA = {
  dust_bunny: { name: 'Dust bunny', size: 1.2, word: ['Puff!', 'Pfff', 'Puff puff?'], ring: 'The Dust Devil', fin: 'Dust Storm', el: 'earth' },
  ink_blob: { name: 'Ink blob', size: 1.1, word: ['Blorp!', 'Blorp?', 'Bloooorp'], ring: 'Inkredible', fin: 'Ink Tsunami', el: 'star' },
  teacup_mole: { name: 'Teacup mole', size: 1.1, word: ['Sip!', 'Sip sip', 'Siiip?'], ring: 'Earl Grey', fin: 'Tea Time Drop', el: 'sweet' },
  candle_moth: { name: 'Candle moth', size: 1.25, word: ['Flutter!', 'Flit flit', 'Fwoosh?'], ring: 'Wick Fury', fin: 'Moth to the Flame', el: 'fire' },
  moss_puff: { name: 'Moss puff', size: 1.1, word: ['Mosss', 'Moss!', 'Mosssy?'], ring: 'Mossive', fin: 'Overgrowth', el: 'plant' },
  acorn_imp: { name: 'Acorn imp', size: 1.2, word: ['Nut!', 'Nut nut!', 'Nuuut?'], ring: 'The Nutcracker', fin: 'Acorn Avalanche', el: 'plant' },
  lantern_newt: { name: 'Lantern newt', size: .9, word: ['Glow!', 'Glo glo', 'Glooow?'], ring: 'Glowzilla', fin: 'Lantern Nova', el: 'fire', swim: 1 },
  pebble_crab: { name: 'Pebble crab', size: .95, word: ['Clack!', 'Clack clack', 'Clak?'], ring: 'Rock Bottom', fin: 'Landslide', el: 'earth', swim: 1 },
  twig_sprite: { name: 'Twig sprite', size: 1.45, word: ['Snap!', 'Snap snap', 'Snaaap?'], ring: 'Snap', fin: 'Timber!', el: 'plant' },
  shell_snail: { name: 'Shell snail', size: .95, word: ['Sloooow', 'Slow!', 'Slo-o-o?'], ring: 'Turbo', fin: 'Shell Shock', el: 'earth', swim: 1 },
  foam_pup: { name: 'Foam pup', size: 1.05, word: ['Splish!', 'Splash!', 'Splish?'], ring: 'Big Splash', fin: 'Tidal Wave', el: 'water', swim: 1 },
  kite_ray: { name: 'Kite ray', size: 1.15, word: ['Whoosh!', 'Whee!', 'Fwoo?'], ring: 'High Flyer', fin: 'Sky Dive', el: 'water', swim: 1 },
  cloud_lamb: { name: 'Cloud lamb', size: 1.25, word: ['Baaa!', 'Baa baa', 'Baaa?'], ring: 'Thunder Fluff', fin: 'Thunder Fluff Bomb', el: 'water' },
  bell_beetle: { name: 'Bell crab', size: 1.0, word: ['Ding!', 'Ding ding!', 'Dong?'], ring: 'Ding Dong', fin: 'The Final Ding', el: 'earth', swim: 1 },
  mint_hopper: { name: 'Mint hopper', size: 1.2, word: ['Hop!', 'Hop hop!', 'Hop?'], ring: 'Mint Condition', fin: 'Mint Meteor', el: 'plant' },
  cookie_hog: { name: 'Cookie hog', size: 1.0, word: ['Oink!', 'Oink oink', 'Oiiink?'], ring: 'The Crumb Crusher', fin: 'Crumble Bomb', el: 'sweet' },
  star_mouse: { name: 'Star mouse', size: 1.05, word: ['Squeak!', 'Squeak squeak', 'Squee?'], ring: 'Superstar', fin: 'Supernova', el: 'star' },
  button_owl: { name: 'Button owl', size: 1.35, word: ['Hoo!', 'Hoo hoo', 'Hoo?'], ring: 'Professor Hoot', fin: 'Button Buster', el: 'star' },
  puddle_frog: { name: 'Puddle frog', size: 1.3, word: ['Ribbit!', 'Ribbit ribbit', 'Rib?'], ring: 'Puddle Jumper', fin: 'Puddle Splash', el: 'water', swim: 1 },
  sun_chick: { name: 'Sun chick', size: 1.05, word: ['Peep!', 'Peep peep!', 'Peep?'], ring: 'Sunny Side Up', fin: 'Solar Flare', el: 'fire' },
  shiba_pup: { name: 'Boop', size: 1.3, word: ['Boop', 'Boop!', 'Boop boop?', 'Booooop'], ring: 'The Boop Machine', fin: 'Boop of Doom', el: 'fire' },
  pink_bunny: { name: 'Mouhstique', size: 1.3, word: ['Stique', 'Stique!', "Stiqu'stique stiiiique", 'Stique stique?'], ring: 'Pink Panic', fin: 'Pink Hurricane', el: 'sweet' },
  black_bunny: { name: 'Mouhstache', size: 1.3, word: ['Stache', 'Stache!', 'Stachestache staaache', 'Stache?'], ring: 'Gentleman Stache', fin: 'Cache-Stache', el: 'star', style: 'stache' },
  avocado: { name: 'Stitchy', size: 1.3, word: ['Stitchy', 'Stitchy!', 'Stitchy stitchy', 'Stiiitchy'], ring: 'The Guaca-Mauler', fin: 'Pit Drop', el: 'plant' },
  lime_blob: { name: 'Chien-vert', size: .62, word: ['flap flap', 'flap flap... flap!', 'flap flap flap', 'flaaap'], ring: 'Flap Attack', fin: 'Flap Flap Flap', el: 'plant' },
};
export const IDS = Object.keys(DATA);
// canvas w, h, body top, body bottom, left, right (pixels, measured on the frames), idle frames, happy frames
const META = { acorn_imp: [327, 320, 0, 320, 0, 327, 1, 0], avocado: [242, 310, 48, 309, 15, 240, 1, 1], bell_beetle: [318, 270, 0, 270, 0, 318, 3, 0], black_bunny: [253, 310, 17, 309, 13, 251, 1, 1], button_owl: [319, 285, 0, 285, 0, 319, 3, 0], candle_moth: [316, 320, 0, 320, 0, 315, 1, 0], cloud_lamb: [289, 280, 0, 280, 0, 289, 3, 0], cookie_hog: [297, 238, 0, 238, 0, 297, 3, 0], dust_bunny: [327, 320, 0, 320, 0, 327, 1, 0], foam_pup: [343, 289, 0, 289, 0, 343, 3, 0], ink_blob: [267, 310, 0, 309, 0, 267, 1, 0], kite_ray: [296, 288, 0, 288, 0, 296, 3, 0], lantern_newt: [334, 256, 0, 255, 0, 334, 1, 0], lime_blob: [193, 310, 224, 309, 2, 183, 1, 1], mint_hopper: [283, 316, 0, 316, 0, 283, 3, 0], moss_puff: [286, 307, 1, 306, 0, 286, 1, 0], pebble_crab: [323, 239, 1, 238, 0, 323, 1, 0], pink_bunny: [252, 310, 18, 309, 11, 250, 1, 1], puddle_frog: [276, 308, 0, 308, 0, 276, 3, 0], shell_snail: [304, 244, 1, 244, 0, 304, 1, 0], shiba_pup: [307, 310, 30, 309, 6, 305, 1, 1], star_mouse: [290, 257, 0, 257, 0, 290, 3, 0], sun_chick: [286, 301, 0, 301, 0, 286, 3, 0], teacup_mole: [307, 274, 0, 273, 0, 306, 1, 0], twig_sprite: [201, 320, 0, 320, 0, 201, 1, 0] };
export const EL = { // finisher colours and the shape their particles take (atlas index)
  fire: { c: ['#ff5a2a', '#ffb03a', '#ffe27a'], shape: 0, name: 'fire' },
  water: { c: ['#4fc8ff', '#bff0ff', '#2a7fff'], shape: 6, name: 'water' },
  plant: { c: ['#5ee07a', '#c8ff6a', '#2fae5a'], shape: 5, name: 'leaves' },
  star: { c: ['#a98bff', '#ffd34a', '#ff8fd8'], shape: 3, name: 'stardust' },
  sweet: { c: ['#ff6fa8', '#ffd0e6', '#ffd34a'], shape: 1, name: 'hearts' },
  earth: { c: ['#e6b64a', '#c88a4a', '#fff2c8'], shape: 3, name: 'gold' },
};
export const SIZE = 1.16; // every critter a little bigger than its number above, so it reads on a phone
export const CR = { list: [], byId: {}, strike: null };
const G = 22; // gravity
const PLANE = new THREE.PlaneGeometry(1, 1);
const _c = new THREE.Color();
// how lit a point is: moonlight plus the warm lanterns, plus the ring and disco lights
export function tintAt(x, y, z, out) {
  out.setRGB(1, 1, 1); // painted colours, as they are
  if (W.ringLight > 0 && Math.abs(x - RING.x) < RING.h + .2 && Math.abs(z - RING.z) < RING.h + .2) out.setScalar(1 + .06 * W.ringLight);
  else if (W.ringLight > 0) out.multiplyScalar(1 - W.ringLight * .14);
  if (DISCO.on > .02 && Math.abs(x - DISCO.x) < DISCO.s / 2 + .3 && Math.abs(z - DISCO.z) < DISCO.s / 2 + .3) out.lerp(DISCO.light.color, .16 * DISCO.on);
  if (W.dim) out.multiplyScalar(1 - W.dim * .55);
  out.r = Math.min(out.r, 1.08); out.g = Math.min(out.g, 1.06); out.b = Math.min(out.b, 1.06); return out;
}

// Each critter is a paper cut-out: a cream edge around the painting keeps it readable on any background.
// The card is drawn a little larger than the picture, so the edge has room where the art touches its frame.
const PAD = 1.12;
function paperMat(map, w, h) {
  const m = new THREE.MeshBasicMaterial({ map, transparent: true, alphaTest: .4, toneMapped: false, side: THREE.DoubleSide });
  m.userData.edge = { value: new THREE.Color('#fff6e2') }; const px = { value: new THREE.Vector2(EDGE_W / w, EDGE_W / h) };
  m.onBeforeCompile = s => { s.uniforms.uEdge = m.userData.edge; s.uniforms.uPx = px;
    s.fragmentShader = s.fragmentShader.replace('#include <map_pars_fragment>', `#include <map_pars_fragment>
uniform vec3 uEdge; uniform vec2 uPx; vec4 pic(vec2 p){ if(p.x<0.||p.y<0.||p.x>1.||p.y>1.) return vec4(0.); return texture2D(map,p); }`)
      .replace('#include <map_fragment>', `vec2 q=(vMapUv-.5)*${PAD.toFixed(2)}+.5; vec4 t=pic(q); float e=0.; for(int i=0;i<10;i++){ float a=float(i)*.62832; e=max(e,pic(q+vec2(cos(a),sin(a))*uPx).a); }
        float inside=smoothstep(.35,.65,t.a); diffuseColor.rgb=mix(uEdge*diffuse,t.rgb/max(t.a,.001)*step(.001,t.a)*diffuse,inside); diffuseColor.a=max(t.a,smoothstep(.3,.6,e));`); };
  m.customProgramCacheKey = () => 'paper'; return m;
}
const EDGE_W = .045; // metres

export class Critter {
  constructor(id, x, z) {
    const d = this.d = DATA[id], m = META[id]; this.id = id; this.name = d.name; this.size = d.size * SIZE; this.word = d.word;
    const [w, h, top, bot, l, r, ni, ns] = m; const bodyFrac = (bot - top) / h;
    this.cardH = this.size / bodyFrac; this.cardW = this.cardH * w / h; this.bodyW = this.cardW * (r - l) / w; this.r = Math.max(.32, Math.min(this.bodyW, this.size) * .42);
    this.mass = d.size * d.size;
    this.frames = []; for (let i = 1; i <= ni; i++) this.frames.push(tex(`img/critters/${id}/idle_0${i}.webp`));
    this.silly = ns ? tex(`img/critters/${id}/silly_01.webp`) : null;
    this.mat = paperMat(this.frames[0], this.cardW, this.cardH);
    // root (feet) > bb (faces the camera) > sq (squash from the feet) > spin (turns around the body's centre) > card
    this.root = new THREE.Group(); this.bb = new THREE.Group(); this.bb.quaternion.copy(E.cam.quaternion); this.sq = new THREE.Group(); this.spin = new THREE.Group(); this.spin.position.y = this.size / 2;
    const cy = (top + bot) / 2 / h; this.card = new THREE.Mesh(PLANE, this.mat); this.card.scale.set(this.cardW * PAD, this.cardH * PAD, 1); this.card.position.y = -this.cardH * (.5 - cy);
    // the card leans back with the camera, so lift the feet a little to stand on the floor
    this.deco = new THREE.Group(); this.deco.position.y = -this.size / 2; // what it wears: turns and tumbles with it
    this.root.add(this.bb); this.bb.add(this.sq); this.sq.add(this.spin); this.spin.add(this.card, this.deco); E.scene.add(this.root);
    this.shadow = new THREE.Mesh(PLANE, new THREE.MeshBasicMaterial({ map: TX.blob, transparent: true, depthWrite: false, opacity: .8 })); this.shadow.rotation.x = -Math.PI / 2; this.shadow.renderOrder = 1; E.scene.add(this.shadow);
    this.x = x; this.z = z; this.y = 0; this.vx = this.vy = this.vz = 0; this.face = chance(.5) ? 1 : -1; this.mode = 'idle'; this.mt = rnd(.5, 3); this.t = rnd(10);
    this.sqv = 1; this.sqvv = 0; this.spinA = 0; this.spinV = 0; this.lean = 0; this.hop = 0; this.happy = 0; this.frameT = rnd(2); this.fi = 0; this.top = this.size + .2;
    this.buff = 0; this.spicy = 0; this.pep = 0; this.dizzy = 0; this.hatT = 0; this.busy = false; this.speed = rnd(1.4, 2.1); this.chain = 0;
    CR.list.push(this); CR.byId[id] = this;
  }
  get rec() { return rec(this.id); }
  say(s, cls = 'say', dur = 1.5) { FX.text(s || pick(this.word), 0, 0, 0, cls, dur, this); }
  hearts(n = 3) { FX.hearts(this.x, this.y + this.size * .9, this.z, n); this.happy = Math.max(this.happy, 1.4); }
  squash(v) { this.sqvv -= v; }
  set(mode, t = 0) { this.mode = mode; this.mt = t; this.sub = 0; }
  // walk to a point, then call done
  goTo(x, z, done, fast = 1) { this.tx = x; this.tz = z; this.done = done || null; this.fast = fast; this.way = 0; this.set('walk'); }
  launch(vx, vy, vz, spin = rnd(-1, 1) * 10) {
    if (this.mode === 'sleep') this.say('!?', 'say big');
    if (this.on) { this.on.carry = null; this.on = null; }
    if (this.carry) { const r = this.carry; this.carry = null; r.on = null; r.topple(vx * RIGHT.x + vz * RIGHT.z > 0 ? 1 : -1); }
    this.vx = vx; this.vy = vy; this.vz = vz; this.spinV = spin; this.set('fly'); this.airT = 0; this.bounces = 0; this.y = Math.max(this.y, groundAt(this.x, this.z)[0] + .02);
  }
  // body centre in the world (for hits)
  cy() { return this.y + this.size * .5; }
  update(dt, ctx) {
    this.t += dt; this.mt -= dt; this.happy = Math.max(0, this.happy - dt); this.buff = Math.max(0, this.buff - dt); this.spicy = Math.max(0, this.spicy - dt); this.pep = Math.max(0, this.pep - dt); this.hatT = Math.max(0, this.hatT - dt);
    const fn = this['m_' + this.mode]; if (fn) fn.call(this, dt, ctx);
    if (this.carry && !this.on) this.towerTick(dt, ctx);
    // squash spring
    this.sqvv += ((1 - this.sqv) * 260 - this.sqvv * 14) * dt; this.sqv += this.sqvv * dt; this.sqv = clamp(this.sqv, .45, 1.7);
    if (this.mode !== 'fly' && this.mode !== 'held') { this.spinA = damp(this.spinA, this.restA || 0, 10, dt); this.spinV = 0; }
    this.draw(dt);
  }
  draw(dt) {
    const s = this.sqv, buff = this.buff > 0 ? 1.22 + Math.sin(this.t * 9) * .03 : 1, bal = this.balloon ? 1 + this.balloon * .55 : 1;
    this.sq.scale.set((1 / Math.sqrt(s)) * buff * bal, s * (this.balloon ? 1 + this.balloon * .35 : 1), 1);
    if (this.flat) this.sq.scale.set(1.9, .2, 1); // flat as a pancake
    this.spin.rotation.z = this.spinA + this.lean; 
    // turning round is a flip of the paper, not a sudden mirror image
    this.turn = this.turn === undefined ? this.face : damp(this.turn, this.face, 20, dt); const tn = Math.abs(this.turn) < .25 ? .25 * this.face : this.turn; this.card.scale.x = this.cardW * PAD * tn; this.deco.scale.x = tn;
    this.root.position.set(this.x, this.y, this.z);
    const [gy] = groundAt(this.x, this.z), hgt = Math.max(0, this.y - gy), k = clamp(1 - hgt / 6);
    this.shadow.position.set(this.x, Math.max(gy, -.05) + .015, this.z); const sw = this.bodyW * .95 * (.5 + .5 * k) * this.root.scale.x; this.shadow.scale.set(sw, sw * .55, 1); this.shadow.material.opacity = .75 * k;
    this.shadow.visible = this.root.visible && !(this.mode === 'swim');
    // which picture: happy face when it is happy, else its idle loop (3 frames, holding the first)
    this.frameT += dt; let map = this.frames[0];
    if ((this.happy > 0 || this.mode === 'cheer' || this.mode === 'giggle' || this.mode === 'dance') && this.silly) map = Math.sin(this.t * 6) > -.6 ? this.silly : this.frames[0];
    else if (this.frames.length > 1) { const seq = [0, 0, 1, 2, 1], f = Math.floor(this.frameT * 5) % seq.length; map = this.frames[seq[f]]; }
    if (this.mat.map !== map) this.mat.map = map;
    tintAt(this.x, this.y, this.z, this.mat.color); if (this.spicy > 0) this.mat.color.lerp(_c.set('#ff5a4a'), .35 + .25 * Math.sin(this.t * 14));
    if (this.flash > 0) { this.flash -= dt; this.mat.color.setRGB(1.4, 1.4, 1.4); }
    if (this.pom) this.drawPoms(); if (this.orb) this.drawOrbs(dt); if (this.hat) this.hat.visible = this.hatT > 0; if (this.worn) { this.worn.visible = !(this.hatT > 0); this.worn.material.color.copy(this.mat.color); }
    if (this.cream) { this.creamT -= dt; this.cream.visible = this.creamT > 0; this.cream.material.opacity = clamp(this.creamT / .5); }
  }
  // ---------- on its own ----------
  m_idle(dt, ctx) {
    this.y = damp(this.y, groundAt(this.x, this.z)[0], 18, dt); this.lean = Math.sin(this.t * 1.6) * .03;
    if (Math.random() < dt * .25) this.squash(.6); // a little breath
    if (this.mt <= 0 && !this.busy) ctx.decide(this);
  }
  m_walk(dt, ctx) {
    const dx = this.tx - this.x, dz = this.tz - this.z, d = Math.hypot(dx, dz), sp = this.speed * (this.fast || 1) * (this.spicy > 0 ? 2.4 : 1);
    if (d < .12) { this.y = groundAt(this.x, this.z)[0]; const f = this.done; this.done = null; this.set('idle', rnd(1, 3.5)); this.squash(2); if (f) f(this); return; }
    const st = Math.min(d, sp * dt), nx = this.x + dx / d * st, nz = this.z + dz / d * st;
    if (!this.through && blocked(nx, nz, .1) && !blocked(this.x, this.z, .1)) { // go around: slide sideways
      const side = w => [this.x - dz / d * st * w, this.z + dx / d * st * w]; // it keeps to the side it chose, so it never dithers in front of a rock
      if (!this.way) this.way = chance(.5) ? 1 : -1; let [sx, sz] = side(this.way); if (blocked(sx, sz, .1)) [sx, sz] = side(this.way *= -1);
      if (!blocked(sx, sz, .1)) { this.x = sx; this.z = sz; } else { this.set('idle', .4); this.done = null; } }
    else { this.x = nx; this.z = nz; }
    if (Math.abs(dx - dz) > .05) this.face = dx - dz > 0 ? 1 : -1;
    // hops: a small arc each step, squash on each landing
    const per = .34 / Math.sqrt(this.fast || 1), ph = (this.hop += dt / per) % 1; const hh = this.size * (this.d.el === 'water' && this.id === 'shell_snail' ? .03 : .16);
    if (Math.floor(this.hop) !== this.lastHop) { this.lastHop = Math.floor(this.hop); this.squash(3.2); }
    this.y = groundAt(this.x, this.z)[0] + Math.sin(ph * Math.PI) * hh; this.lean = Math.sin(this.hop * Math.PI) * .07 * this.face;
  }
  m_held(dt) {
    const P = this.hold; this.vx = (P.x - this.x) / Math.max(dt, .001); this.vz = (P.z - this.z) / Math.max(dt, .001);
    this.x = damp(this.x, P.x, 22, dt); this.z = damp(this.z, P.z, 22, dt); this.y = damp(this.y, P.y, 22, dt);
    // it swings under the finger, its legs kicking
    const sv = clamp((this.vx * RIGHT.x + this.vz * RIGHT.z) * .05, -.9, .9); this.spinA = damp(this.spinA, -sv, 8, dt); if (Math.random() < dt * 6) this.squash(rnd(1, 3));
    if (Math.random() < dt * .4) this.say(pick(['Wheee!', 'Put me down!', pick(this.word), 'Higher!']));
  }
  m_fly(dt, ctx) {
    this.airT += dt; this.vy -= G * dt * (this.balloon ? .15 : 1);
    const ox = this.x, oz = this.z; this.x += this.vx * dt; this.y += this.vy * dt; this.z += this.vz * dt; this.spinA += this.spinV * dt;
    // the magic wall around the terrace
    if (wallBounce(this)) ctx.wallHit(this);
    ctx.ropes(this, ox, oz);
    if (this.vy < 0 && this.airT > .08) { const o = ctx.headBelow(this); if (o) { this.stackOn(o, ctx); return; } }
    if (this.y < 3 && this.vy < 0) ctx.hitOthers(this);
    ctx.pinataHit(this);
    const [gy, kind] = groundAt(this.x, this.z);
    if (kind === 'cannon' && this.y < 1.2 && this.vy < 0 && !CANNON.load && ctx.cannonLoad(this)) return;
    if (this.y <= gy) {
      if (kind === 'house') { this.y = Math.max(this.y, gy - .6); ctx.roof(this); return; }
      this.y = gy; const iv = -this.vy;
      if (kind === 'tramp') { if (this.thrown) ctx.did(this, 'tramp'); this.vy = Math.max(10, iv * .92); TRAMP.sv -= 6; FX.ring(TRAMP.x, TRAMP.y + .02, TRAMP.z, 1.4, '#ffd34a', .4, .7); AU.play('kds_shield_cast', .2, 1.5, 0, .2, 0, .6); this.squash(5); this.spinV = rnd(-1, 1) * 9; if (chance(.4)) FX.text(pick(['BOING!', 'Boiing!', 'Wheee!']), this.x, this.y + 1.4, this.z, 'boing', .9); return; }
      if (kind === 'water') { ctx.splash(this, iv); return; }
      if (kind === 'seesaw') { ctx.seesaw(this, iv); return; }
      if (iv > 3) { this.squash(Math.min(9, iv * .55)); FX.dust(this.x, this.z, Math.min(14, 3 + iv), gy); AU.thud(clamp(iv / 14, .15, .7)); if (iv > 9) buzz(15); }
      this.bounces++;
      if (iv > 4.5 && this.bounces < 4) { this.vy = iv * .38; this.vx *= .6; this.vz *= .6; this.spinV *= .5; return; }
      this.vx = this.vy = this.vz = 0; this.restA = 0; const big = this.airT > .9 || iv > 11;
      ctx.landed(this, kind, big);
    }
  }
  m_dizzy(dt) {
    this.y = damp(this.y, groundAt(this.x, this.z)[0], 18, dt); this.sqv = Math.min(this.sqv, .9 + Math.sin(this.t * 3) * .05); this.lean = Math.sin(this.t * 4) * .18;
    this.orbOn(true); if (this.mt <= 0) { this.orbOn(false); this.squash(-3); this.lean = 0; this.set('idle', rnd(.4, 1)); if (chance(.5)) this.say(pick(['Again!', 'Whoa...', pick(this.word), 'Again again!'])); }
  }
  m_sleep(dt) {
    this.sqv = Math.min(this.sqv, .82 + Math.sin(this.t * 1.5) * .04); this.lean = .5 * this.face; this.restA = 0;
    if (Math.random() < dt * .7) FX.text('z', this.x + .2, this.y + this.size * .8, this.z, 'zz', 1.8);
    if (this.mt <= 0) { this.lean = 0; this.set('idle', 1); this.squash(-4); this.say(pick(['*yawn*', pick(this.word)])); }
  }
  m_swim(dt) {
    const P = POND; this.sa = (this.sa ?? rnd(TAU)) + dt * .5 * this.sdir; const r = P.r * .55;
    this.x = damp(this.x, P.x + Math.cos(this.sa) * r, 3, dt); this.z = damp(this.z, P.z + Math.sin(this.sa) * r, 3, dt); this.y = -.38 + Math.sin(this.t * 3) * .05;
    this.face = Math.cos(this.sa) * this.sdir > 0 ? -1 : 1; this.lean = Math.sin(this.t * 2) * .1;
    if (Math.random() < dt * .8) FX.ring(this.x, .05, this.z, .8, '#bfeaff', .9, .35);
    if (this.mt <= 0) { const a = rnd(TAU); this.launch(Math.cos(a) * 2.6, 7, Math.sin(a) * 2.6, 0); this.vx = (this.x - P.x) * 1.6; this.vz = (this.z - P.z) * 1.6; }
  }
  m_bounce(dt) { // on the trampoline: up and down, sometimes a flip
    this.x = damp(this.x, TRAMP.x, 4, dt); this.z = damp(this.z, TRAMP.z, 4, dt);
    this.vy -= G * dt; this.y += this.vy * dt; this.spinA += this.spinV * dt;
    if (this.y <= TRAMP.y - TRAMP.sag) { this.y = TRAMP.y - TRAMP.sag; this.squash(4); TRAMP.sv -= 4.5; this.spinA = 0; this.n = (this.n || 0) + 1;
      if (this.mt <= 0) { const a = rnd(TAU); this.launch(Math.cos(a) * 3.2, 7, Math.sin(a) * 3.2); this.vx = (this.x - TRAMP.x + Math.cos(a)) * 2.5; this.vz = (this.z - TRAMP.z + Math.sin(a)) * 2.5; return; }
      this.vy = rnd(7, 10); this.spinV = chance(.35) ? TAU * 1.6 * (chance(.5) ? 1 : -1) : 0; if (chance(.25)) AU.play('kds_shield_cast', .12, 1.6, 0, .25, 0, .5); }
  }
  m_dance(dt, ctx) {
    const beat = W.t * 112 / 60, ph = beat % 1; this.y = .08 + Math.abs(Math.sin(beat * Math.PI)) * .22; this.lean = Math.sin(beat * Math.PI) * .22;
    if (Math.floor(beat) !== this.lb) { this.lb = Math.floor(beat); this.squash(2.5); if (this.lb % 4 === 0) this.face *= -1; if (this.lb % 8 === 0 && chance(.4)) { this.spinV = 0; this.spinTo = TAU; } }
    if (this.spinTo) { this.spinA += dt * 14; if (this.spinA >= TAU) { this.spinA = 0; this.spinTo = 0; } this.restA = this.spinA; } else this.restA = 0;
    if (this.mt <= 0) { this.restA = 0; this.set('idle', .5); }
  }
  m_sit(dt) { this.y = .92; this.lean = Math.sin(this.t) * .04; if (this.mt <= 0) { this.launch(rnd(-1.5, 1.5), 5, rnd(-1.5, 1.5), 0); } }
  m_eat(dt, ctx) {
    this.y = damp(this.y, groundAt(this.x, this.z)[0], 18, dt);
    if (Math.floor(this.t * 6) !== this.chomp) { this.chomp = Math.floor(this.t * 6); this.squash(this.chomp % 2 ? 2.5 : -1.5); }
    if (this.mt <= 0) { const f = this.food; this.food = null; this.set('idle', .5); ctx.ate(this, f); }
  }
  m_zoom(dt) { // spicy zoomies
    if (!this.tx || Math.hypot(this.tx - this.x, this.tz - this.z) < .3) { const [x, z] = freeSpot(); this.tx = x; this.tz = z; }
    const dx = this.tx - this.x, dz = this.tz - this.z, d = Math.hypot(dx, dz), st = Math.min(d, 7.5 * dt); this.x += dx / d * st; this.z += dz / d * st;
    if (Math.abs(dx - dz) > .05) this.face = dx - dz > 0 ? 1 : -1; this.y = Math.abs(Math.sin(this.t * 22)) * .18; this.lean = this.face * .35;
    if (Math.random() < dt * 14) FX.p({ x: this.x, y: this.y + this.size * .95, z: this.z, vy: 1.6, vx: rnd(-.3, .3), vz: rnd(-.3, .3), shape: 7, color: '#ffffff', size: .3, life: .7, a: .6, grow: 1.5, drag: 1 });
    if (this.mt <= 0) { // and a puff of fire to finish
      this.set('idle', 1.2); this.lean = 0; const f = this.face; AU.play('pro_amb_fire', .7, 1.2, 0, .3, 2, 1.2); AU.play('kds_elem', .25, 1.3);
      for (let i = 0; i < 40; i++) FX.p({ x: this.x + RIGHT.x * f * .4, y: this.y + this.size * .55, z: this.z + RIGHT.z * f * .4, vx: RIGHT.x * f * rnd(4, 8) + rnd(-1, 1), vy: rnd(-.3, 1.2), vz: RIGHT.z * f * rnd(4, 8) + rnd(-1, 1), add: 1, color: pick(['#ff5a2a', '#ffb03a', '#ffe27a']), size: rnd(.2, .45), life: rnd(.35, .6), drag: 2.5, grow: 1.2 });
      this.say('HAAAH!', 'say big');
    }
  }
  m_float(dt) { // a puffed-up balloon drifting about
    this.balloon = damp(this.balloon || 0, 1, 3, dt); this.y = damp(this.y, 3.6 + Math.sin(this.t * 1.5) * .3, 1.2, dt);
    this.x += Math.sin(this.t * .7) * dt * .8; this.z += Math.cos(this.t * .6) * dt * .8; this.lean = Math.sin(this.t * 1.2) * .2;
    if (this.mt <= 0) { // pffffft
      this.set('deflate', 1.6); AU.play('pro_sfx_hiss', .55, 1.4, 0, .2, 0, 1.6); this.say('pffffffft', 'say big', 1.6);
    }
  }
  m_deflate(dt, ctx) {
    this.balloon = Math.max(0, (this.balloon || 0) - dt * .62); this.spinA += dt * 18; const a = this.t * 9;
    this.x += Math.cos(a) * dt * 7; this.z += Math.sin(a * 1.3) * dt * 7; this.y += Math.sin(a * .7) * dt * 3 - dt * 1.2;
    [this.x, this.z] = clampPen(this.x, this.z, .5);
    if (Math.random() < dt * 20) FX.p({ x: this.x, y: this.y + this.size * .3, z: this.z, shape: 7, color: '#f0eaff', size: .25, life: .5, a: .55, grow: 1.4 });
    if (this.mt <= 0) { this.balloon = 0; this.launch(0, -1, 0, 4); }
  }
  m_giggle(dt) {
    this.y = damp(this.y, groundAt(this.x, this.z)[0], 18, dt); this.restA = Math.sin(this.t * 7) * 1.1; this.lean = 0;
    if (Math.random() < dt * 3) { this.squash(2); FX.text(pick(['hehe', 'hihi', 'haha', 'hee!']), this.x, this.y + this.size, this.z, 'giggle', .9); }
    if (this.mt <= 0) { this.restA = 0; this.set('idle', .6); }
  }
  m_flex(dt) {
    this.y = damp(this.y, groundAt(this.x, this.z)[0], 18, dt);
    if (Math.floor(this.t * 1.6) !== this.fl) { this.fl = Math.floor(this.t * 1.6); this.squash(-5); this.face *= -1; FX.flare(this.x, this.y + this.size * .6, this.z, 2.2, '#ffb03a', .5, .6); }
    if (this.mt <= 0) this.set('idle', .5);
  }
  m_bed() { } // in the mushroom house (bed.js)
  m_wait() { } // stands still while the ring or the cannon has it
  m_cheer(dt) { // in the crowd: hops, pom-poms up and down
    const [gy] = groundAt(this.x, this.z), ex = this.excite || 0; this.excite = Math.max(0, ex - dt);
    const sp = 2.2 + ex * 6; this.cph = (this.cph || rnd(TAU)) + dt * sp;
    this.y = gy + Math.max(0, Math.sin(this.cph)) * (.12 + ex * .5); if (Math.sin(this.cph) < 0 && !this.cdown) { this.cdown = 1; this.squash(1.8 + ex * 2); } if (Math.sin(this.cph) > 0) this.cdown = 0;
    if (this.waveAt && CLOCK.t >= this.waveAt) { this.waveAt = 0; this.waveK = 1; this.squash(-4); }
    if (this.waveK > 0) { this.waveK = Math.max(0, this.waveK - dt * 1.9); this.y += Math.sin(this.waveK * Math.PI) * .95; this.excite = Math.max(this.excite, 1.2); }
    this.face = (RING.x - this.x) - (RING.z - this.z) > 0 ? 1 : -1;
    if (Math.random() < dt * (.04 + ex * .22)) this.say(pick(['GO!', 'Yaaay!', pick(this.word), 'Wooo!', 'Get him!', '♥']), 'cheer', 1.1);
  }
  // ---------- towers: drop a critter on another's head and it stays up there ----------
  base() { let b = this; while (b.on) b = b.on; return b; }
  height() { let n = 1, c = this.base(); while (c.carry) { n++; c = c.carry; } return n; }
  stackOn(o, ctx) {
    this.thrown = 0; this.on = o; o.carry = this; this.set('ride'); this.vx = this.vy = this.vz = 0; this.spinV = 0; this.spinA = 0; this.restA = 0; this.trail = 0;
    const b = this.base(); b.wobV = (b.wobV || 0) + rnd(-1, 1) * .6; b.towerT = Math.max(b.towerT || 0, rnd(16, 24)); this.squash(4); o.squash(5);
    ctx.stacked(this, b, this.height());
  }
  unstack() { if (this.on) { this.on.carry = null; this.on = null; } if (this.carry) { const r = this.carry; this.carry = null; r.on = null; r.topple(); } }
  topple(d = chance(.5) ? 1 : -1) { // fall off the tower, and everyone above too
    const up = this.carry; this.carry = null; if (this.on) { this.on.carry = null; this.on = null; }
    this.launch(RIGHT.x * d * rnd(1.5, 3.5) + rnd(-.8, .8), rnd(2.5, 5.5), RIGHT.z * d * rnd(1.5, 3.5) + rnd(-.8, .8), d * rnd(5, 11));
    if (up) { up.on = null; setTimeout(() => { if (up.mode === 'ride') up.topple(d); }, 70); }
  }
  m_ride(dt) {
    const o = this.on; if (!o || !o.root.visible || o.mode === 'fly' || o.mode === 'held' || o.mode === 'scuffle') { if (o) o.carry = null; this.on = null; return this.topple(); }
    const b = this.base(), w = b.wob || 0; this.y = o.y + o.size * .9 * Math.min(1, o.sqv);
    this.x = o.x + RIGHT.x * w * o.size; this.z = o.z + RIGHT.z * w * o.size; this.lean = w * .9 + Math.sin(this.t * 2.5) * .03;
    if (Math.random() < dt * .1) this.say(pick(['Wheee!', 'I can see the castle!', 'Steady...', pick(this.word), 'Higher!']));
  }
  towerTick(dt, ctx) {
    const n = this.height() - 1; this.wob = this.wob || 0; this.wobV = this.wobV || 0;
    this.wobV += (-this.wob * Math.max(6, 16 - n * 2) - this.wobV * 2.4) * dt; this.wob += this.wobV * dt;
    if (this.mode === 'walk' && Math.floor(this.hop) !== this.lastHopW) { this.lastHopW = Math.floor(this.hop); this.wobV += rnd(-1, 1) * .22 * n; }
    this.lean = this.wob * .5; this.towerT = (this.towerT || 20) - dt;
    if (Math.abs(this.wob) > .45 || this.towerT <= 0) { const d = this.wob > 0 ? 1 : -1, r = this.carry; this.wob = this.wobV = 0; this.carry = null; r.on = null; r.topple(d); ctx.towerFell(this, n + 1); }
  }
  // ---------- pom-poms, dizzy dots, party hat, belt ----------
  pomOn(on) {
    if (on && !this.pom) { this.pom = [0, 1].map(i => { const m = new THREE.Mesh(PLANE, new THREE.MeshBasicMaterial({ map: TX.pom[(IDS.indexOf(this.id) + i) % 5], transparent: true, alphaTest: .3, toneMapped: false })); m.scale.setScalar(this.size * .42); m.position.z = .03; this.sq.add(m); return m; }); }
    if (this.pom) this.pom.forEach(p => p.visible = on);
  }
  drawPoms() {
    if (!this.pom[0].visible) return; const ex = this.excite || 0, s = this.size;
    this.pom.forEach((p, i) => { const sd = i ? 1 : -1, ph = this.t * (6 + ex * 10) + i * Math.PI; p.position.x = sd * (this.bodyW * .52 + .05); p.position.y = s * (.45 + .25 * Math.max(0, Math.sin(ph)) + ex * .3); p.rotation.z = Math.sin(ph) * .5; });
  }
  orbOn(on) {
    if (on && !this.orb) { this.orb = []; for (let i = 0; i < 3; i++) { const m = new THREE.Mesh(PLANE, new THREE.MeshBasicMaterial({ map: TX.glow, color: ['#ffe27a', '#ff9ad0', '#9fe8ff'][i], transparent: true, depthWrite: false, blending: THREE.AdditiveBlending, toneMapped: false })); m.scale.setScalar(.32); this.sq.add(m); this.orb.push(m); } }
    if (this.orb) this.orb.forEach(o => o.visible = on);
  }
  drawOrbs() { if (!this.orb[0].visible) return; this.orb.forEach((o, i) => { const a = this.t * 5 + i * TAU / 3; o.position.set(Math.cos(a) * this.bodyW * .45, this.size * 1.02 + Math.sin(a) * .08, Math.sin(a) * .3); }); }
  hatOn(t = 30) {
    if (!this.hat) { const g = new THREE.ConeGeometry(.17, .42, 14); g.translate(0, .21, 0); this.hat = new THREE.Mesh(g, new THREE.MeshBasicMaterial({ map: TX.hat, toneMapped: false })); const [hx, hy] = HEAD[this.id]; this.hat.position.set((hx - .5) * this.bodyW, this.size * (1 - hy) - .04, .04); this.hat.rotation.z = -.15; this.deco.add(this.hat); }
    this.hatT = t;
  }
  // a hat won from a present: it stays on
  wear(id) {
    if (this.worn) { this.deco.remove(this.worn); this.worn = null; } if (!id) return; const [hx, hy, hw, tilt] = HEAD[this.id]; const m = this.worn = hatMesh(id, Math.max(.52, this.bodyW * hw * 1.3));
    m.position.set((hx - .5) * this.bodyW, this.size * (1 - hy) - .05, .045); m.rotation.z = -tilt; this.deco.add(m);
  }
  creamOn(t = 5) {
    if (!this.cream) { const w = Math.max(this.bodyW * .7, .5); this.cream = new THREE.Mesh(PLANE, new THREE.MeshBasicMaterial({ map: TX.cream, transparent: true, alphaTest: .05, toneMapped: false, depthWrite: false })); this.cream.scale.set(w, w * .85, 1); this.cream.position.set(0, this.size * .6, .06); this.cream.renderOrder = 2; this.deco.add(this.cream); }
    this.creamT = t;
  }
  refOn(on) {
    if (on && !this.refBand) { const w = Math.min(this.bodyW * .8, .9); this.refBand = new THREE.Mesh(PLANE, new THREE.MeshBasicMaterial({ map: TX.ref, transparent: true, alphaTest: .3, toneMapped: false })); this.refBand.scale.set(w, w * .3, 1); this.refBand.position.set(0, this.size * .28, .05); this.deco.add(this.refBand); }
    if (this.refBand) this.refBand.visible = on;
  }
  beltOn(on) {
    if (on && !this.belt) { const w = Math.max(this.bodyW * .95, .7); this.belt = new THREE.Mesh(PLANE, new THREE.MeshBasicMaterial({ map: TX.belt, transparent: true, alphaTest: .3, toneMapped: false })); this.belt.scale.set(w, w * .25, 1); this.belt.position.set(0, this.size * .36, .05); this.deco.add(this.belt); }
    if (this.belt) this.belt.visible = on;
  }
  // screen-space test: is this point on the critter?
  screenHit(sx, sy, toScreen, ppm) {
    const [cx, cy] = toScreen(this.x, this.y + this.size * .5, this.z), hw = Math.max(this.bodyW, .7) * .55 * ppm, hh = Math.max(this.size, .7) * .6 * ppm;
    const dx = (sx - cx) / hw, dy = (sy - cy) / hh, d = dx * dx + dy * dy; return d < 1.15 ? d : null;
  }
}
