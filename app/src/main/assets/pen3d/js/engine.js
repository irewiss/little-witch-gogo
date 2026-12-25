// Renderer and the fixed isometric camera (2:1, 45 degrees, 30 degrees down, orthographic), like the Atelier.
import * as THREE from 'three';
import { clamp, damp } from './util.js';

export const E = { r: null, scene: null, cam: null, W: 1, H: 1, dpr: 1, q: 1 };
// camera target on the floor, view height in metres (smaller = closer)
export const CAM = { x: 7.4, y: 0, z: 7.4, h: 10, goal: null, shake: 0, punch: 0, minH: 4.2, maxH: 16, fit: 10 };
const EL = Math.PI / 6;
export const VIEW = new THREE.Vector3(Math.SQRT1_2 * Math.cos(EL), Math.sin(EL), Math.SQRT1_2 * Math.cos(EL));
export const RIGHT = new THREE.Vector3(Math.SQRT1_2, 0, -Math.SQRT1_2); // screen right, on the floor
export const AWAY = new THREE.Vector3(-Math.SQRT1_2, 0, -Math.SQRT1_2); // screen up, on the floor

export function initEngine(canvas) {
  const r = E.r = new THREE.WebGLRenderer({ canvas, antialias: true, powerPreference: 'high-performance', preserveDrawingBuffer: /shot/.test(location.search) });
  r.shadowMap.enabled = true; r.shadowMap.type = THREE.PCFSoftShadowMap;
  r.toneMapping = THREE.ACESFilmicToneMapping; r.toneMappingExposure = 1.12; r.outputColorSpace = THREE.SRGBColorSpace;
  E.scene = new THREE.Scene();
  E.cam = new THREE.OrthographicCamera(-1, 1, 1, -1, .1, 400);
  E.cam.position.copy(VIEW).multiplyScalar(120); E.cam.lookAt(0, 0, 0); E.cam.updateMatrixWorld();
  E.scene.add(E.cam);
  resize(); addEventListener('resize', resize);
  return E;
}
export function resize() {
  E.W = innerWidth; E.H = innerHeight; E.dpr = Math.min(window.devicePixelRatio || 1, 2) * E.q;
  E.r.setPixelRatio(E.dpr); E.r.setSize(E.W, E.H, false);
  E.r.domElement.style.width = E.W + 'px'; E.r.domElement.style.height = E.H + 'px';
  // the whole pen fits the screen at the start, whatever its shape
  // (a phone or the Claude app can open the page at one size, then settle at another: the zoom follows, as a share of the fit)
  const a = E.W / E.H, was = CAM.fit; CAM.fit = clamp(Math.max(10.4, 23.5 / a), 8, 30); CAM.maxH = Math.max(16, CAM.fit * 1.25);
  if (!CAM.init) { CAM.h = CAM.fit; CAM.init = 1; } else CAM.h = clamp(CAM.h * CAM.fit / was, CAM.minH, CAM.maxH);
  if (CAM.goal && CAM.goal.h) CAM.goal.h *= CAM.fit / was;
  // buttons and windows shrink on short screens (the Claude app shows the page about 280 px tall on a phone);
  // on wide screens the pen is a diamond in the middle, so the snacks and lessons move into the free corners
  E.k = clamp(Math.min(E.H / 540, E.W / 960), .6, 1);
  document.documentElement.style.setProperty('--k', E.k.toFixed(3));
  document.body.classList.toggle('wide', a >= 1.7);
}
const T = new THREE.Vector3();
export function applyCam(dt) {
  const c = CAM;
  if (c.goal) { const g = c.goal, k = g.k || 3; c.x = damp(c.x, g.x, k, dt); c.z = damp(c.z, g.z, k, dt); c.y = damp(c.y, g.y ?? 0, k, dt); if (g.h) c.h = damp(c.h, g.h, k * .8, dt); }
  c.shake = Math.max(0, c.shake - dt * 4.5); c.punch = damp(c.punch, 0, 6, dt);
  const a = E.W / E.H, h = c.h * (1 - c.punch * .12), hh = h / 2, hw = hh * a;
  E.cam.left = -hw; E.cam.right = hw; E.cam.top = hh; E.cam.bottom = -hh; E.cam.updateProjectionMatrix();
  const s = c.shake * c.shake * .35, sx = (Math.random() - .5) * s, sy = (Math.random() - .5) * s;
  T.set(c.x + sx * RIGHT.x, c.y + sy, c.z + sx * RIGHT.z);
  E.cam.position.copy(T).addScaledVector(VIEW, 120); E.cam.updateMatrixWorld();
}
export const ppm = () => E.H / CAM.h; // CSS pixels per metre
export function screenRay(sx, sy, ray) { ray.setFromCamera(new THREE.Vector2(sx / E.W * 2 - 1, -(sy / E.H) * 2 + 1), E.cam); return ray; }
const P = new THREE.Vector3();
export function toScreen(x, y, z) { P.set(x, y, z).project(E.cam); return [(P.x + 1) / 2 * E.W, (1 - P.y) / 2 * E.H]; }
const RC = new THREE.Raycaster();
export function screenToFloor(sx, sy, h = 0) { const ray = screenRay(sx, sy, RC).ray; const t = (h - ray.origin.y) / ray.direction.y; return ray.origin.clone().addScaledVector(ray.direction, t); }
export function clampCam() {
  const c = CAM, m = 4 + (c.h - c.fit) * .3;
  c.x = clamp(c.x, -m + 2, 14 + m); c.z = clamp(c.z, -m + 2, 14 + m);
}
