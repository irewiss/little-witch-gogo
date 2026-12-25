// How everything built in code is drawn, so it sits next to the painted critters: flat storybook shading in
// three steps and a dark ink line around every shape (the critters are painted with the same kind of line).
import * as THREE from 'three';

const ramp = (() => { const d = new Uint8Array([150, 205, 255, 255]); const t = new THREE.DataTexture(d, 4, 1, THREE.RedFormat); t.minFilter = t.magFilter = THREE.NearestFilter; t.needsUpdate = true; return t; })();
// a drop-in for MeshStandardMaterial: same colour, map, emissive; roughness and metalness don't matter here
export function toonMat(o = {}) { const { roughness, metalness, ...k } = o; if (k.flatShading !== undefined) delete k.flatShading; return new THREE.MeshToonMaterial({ gradientMap: ramp, ...k }); }

export const INK = '#2b1426';
// the ink line: the same shape a little bigger, seen from the inside
const inkMat = w => {
  const m = new THREE.MeshBasicMaterial({ color: INK, side: THREE.BackSide, toneMapped: false });
  m.onBeforeCompile = s => { s.uniforms.uW = { value: w }; s.vertexShader = s.vertexShader.replace('#include <common>', '#include <common>\nuniform float uW; attribute vec3 smoothN;')
    // width in metres on screen, whatever the size of the object
    .replace('#include <project_vertex>', `vec4 mvPosition = vec4(transformed, 1.); vec3 nn = smoothN;
      #ifdef USE_INSTANCING
        mvPosition = instanceMatrix * mvPosition; nn = mat3(instanceMatrix) * (nn / vec3(dot(instanceMatrix[0].xyz, instanceMatrix[0].xyz), dot(instanceMatrix[1].xyz, instanceMatrix[1].xyz), dot(instanceMatrix[2].xyz, instanceMatrix[2].xyz)));
      #endif
      mvPosition = modelViewMatrix * mvPosition; vec3 vn = normalize(normalMatrix * nn); mvPosition.xy += normalize(vn.xy + vec2(1e-5)) * min(1., length(vn.xy) * 1.6) * uW; mvPosition.z -= uW * .6; gl_Position = projectionMatrix * mvPosition;`); };
  m.customProgramCacheKey = () => 'ink'; return m;
};
const MATS = {};
function smoothNormals(g) { // corners of a box share one normal, so the line has no gaps
  if (g.attributes.smoothN) return; if (!g.attributes.normal) g.computeVertexNormals();
  const p = g.attributes.position, n = g.attributes.normal, map = new Map(), key = i => Math.round(p.getX(i) * 500) + ',' + Math.round(p.getY(i) * 500) + ',' + Math.round(p.getZ(i) * 500);
  for (let i = 0; i < p.count; i++) { const k = key(i), v = map.get(k) || [0, 0, 0, new Set()]; const nk = n.getX(i).toFixed(2) + n.getY(i).toFixed(2) + n.getZ(i).toFixed(2); if (!v[3].has(nk)) { v[3].add(nk); v[0] += n.getX(i); v[1] += n.getY(i); v[2] += n.getZ(i); } map.set(k, v); }
  const a = new Float32Array(p.count * 3); for (let i = 0; i < p.count; i++) { const v = map.get(key(i)), l = Math.hypot(v[0], v[1], v[2]) || 1; a[i * 3] = v[0] / l; a[i * 3 + 1] = v[1] / l; a[i * 3 + 2] = v[2] / l; }
  g.setAttribute('smoothN', new THREE.BufferAttribute(a, 3));
}
// draw the ink line around a mesh, or around everything in a group
export function ink(root, w = .035) {
  const list = []; root.traverse(o => { if (o.isMesh && !o.userData.ink && !o.userData.noInk) { const m = Array.isArray(o.material) ? o.material[0] : o.material; if (m.isMeshToonMaterial && !m.transparent) list.push(o); } });
  const mat = MATS[w] || (MATS[w] = inkMat(w));
  for (const o of list) {
    if (o.userData.inked) continue; o.userData.inked = 1; smoothNormals(o.geometry); let l;
    if (o.isInstancedMesh) { l = new THREE.InstancedMesh(o.geometry, mat, o.count); l.instanceMatrix = o.instanceMatrix; l.frustumCulled = false; } else l = new THREE.Mesh(o.geometry, mat);
    l.userData.ink = 1; o.add(l);
  }
  return root;
}
