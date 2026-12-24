'use strict';
// Small helpers shared by the whole page: maths, easing, a seeded random, and the geometry the loops need.
const U = {
  clamp: (v, a, b) => (v < a ? a : v > b ? b : v),
  lerp: (a, b, t) => a + (b - a) * t,
  inv: (a, b, v) => (b === a ? 0 : (v - a) / (b - a)),
  smooth: (t) => t * t * (3 - 2 * t),
  outCubic: (t) => 1 - Math.pow(1 - t, 3),
  inCubic: (t) => t * t * t,
  outQuad: (t) => 1 - (1 - t) * (1 - t),
  inOut: (t) => (t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2),
  outBack: (t, s = 1.70158) => 1 + (s + 1) * Math.pow(t - 1, 3) + s * Math.pow(t - 1, 2),
  outElastic: (t) => (t <= 0 ? 0 : t >= 1 ? 1 : Math.pow(2, -10 * t) * Math.sin((t * 10 - 0.75) * ((2 * Math.PI) / 3)) + 1),
  dist: (ax, ay, bx, by) => Math.hypot(bx - ax, by - ay),
  // 0 -> 1 -> 0 over t in [0, 1].
  hump: (t) => Math.sin(Math.PI * U.clamp(t, 0, 1)),

  /** A seeded random (mulberry32): the same town and round always lay out the same way. */
  rng(seed) {
    let a = (seed >>> 0) || 1;
    const f = () => {
      a |= 0; a = (a + 0x6d2b79f5) | 0;
      let t = Math.imul(a ^ (a >>> 15), 1 | a);
      t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
    f.range = (lo, hi) => lo + (hi - lo) * f();
    f.int = (lo, hi) => Math.floor(lo + (hi - lo + 1) * f());
    f.pick = (arr) => arr[Math.floor(f() * arr.length)];
    f.chance = (p) => f() < p;
    f.shuffle = (arr) => { for (let i = arr.length - 1; i > 0; i--) { const j = Math.floor(f() * (i + 1)); const t = arr[i]; arr[i] = arr[j]; arr[j] = t; } return arr; };
    f.weighted = (items, w) => { let s = 0; for (const it of items) s += w(it); let r = f() * s; for (const it of items) { r -= w(it); if (r <= 0) return it; } return items[items.length - 1]; };
    return f;
  },

  /** Where segment AB crosses segment CD (t along AB), or null. */
  segX(ax, ay, bx, by, cx, cy, dx, dy) {
    const rx = bx - ax, ry = by - ay, sx = dx - cx, sy = dy - cy;
    const den = rx * sy - ry * sx;
    if (Math.abs(den) < 1e-9) return null;
    const qx = cx - ax, qy = cy - ay;
    const t = (qx * sy - qy * sx) / den, u = (qx * ry - qy * rx) / den;
    if (t < 0 || t > 1 || u < 0 || u > 1) return null;
    return { t, u, x: ax + rx * t, y: ay + ry * t };
  },

  /** Point in polygon (flat array x0, y0, x1, y1...), even-odd rule. */
  inPoly(x, y, p) {
    let inside = false;
    for (let i = 0, j = p.length - 2; i < p.length; j = i, i += 2) {
      const xi = p[i], yi = p[i + 1], xj = p[j], yj = p[j + 1];
      if ((yi > y) !== (yj > y) && x < ((xj - xi) * (y - yi)) / (yj - yi) + xi) inside = !inside;
    }
    return inside;
  },

  polyArea(p) {
    let a = 0;
    for (let i = 0, j = p.length - 2; i < p.length; j = i, i += 2) a += (p[j] + p[i]) * (p[j + 1] - p[i + 1]);
    return Math.abs(a / 2);
  },

  polyCentre(p) {
    let x = 0, y = 0;
    const n = p.length / 2;
    for (let i = 0; i < p.length; i += 2) { x += p[i]; y += p[i + 1]; }
    return { x: x / n, y: y / n };
  },

  /** Distance from P to segment AB. */
  distSeg(px, py, ax, ay, bx, by) {
    const dx = bx - ax, dy = by - ay;
    const l2 = dx * dx + dy * dy;
    let t = l2 ? ((px - ax) * dx + (py - ay) * dy) / l2 : 0;
    t = t < 0 ? 0 : t > 1 ? 1 : t;
    return Math.hypot(ax + dx * t - px, ay + dy * t - py);
  },

  /** Inside the ellipse (cx, cy, rx, ry)? Returns the normalised radius (< 1 inside). */
  ell(x, y, e) { const dx = (x - e.cx) / e.rx, dy = (y - e.cy) / e.ry; return Math.sqrt(dx * dx + dy * dy); },

  /** A soft round heart path centred on (x, y), size s (height). */
  heartPath(ctx, x, y, s) {
    const w = s * 0.55;
    ctx.beginPath();
    ctx.moveTo(x, y + s * 0.42);
    ctx.bezierCurveTo(x - w * 1.25, y - s * 0.05, x - w * 0.7, y - s * 0.62, x, y - s * 0.22);
    ctx.bezierCurveTo(x + w * 0.7, y - s * 0.62, x + w * 1.25, y - s * 0.05, x, y + s * 0.42);
    ctx.closePath();
  },
};
