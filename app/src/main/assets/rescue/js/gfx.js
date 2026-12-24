'use strict';
/**
 * Pictures: loading, trimming the critter paintings to their opaque box, the "frightened" grey-blue copy of each
 * critter, Gogo's animation frames, and small soft-dot sprites for every particle (no gradients made per frame).
 */
const GFX = (() => {
  const cache = {};
  function img(url) {
    if (cache[url]) return cache[url];
    cache[url] = new Promise((ok) => {
      const i = new Image();
      i.onload = () => ok(i);
      i.onerror = () => ok(null);
      i.src = url;
    });
    return cache[url];
  }

  function canvas(w, h) { const c = document.createElement('canvas'); c.width = Math.max(1, Math.round(w)); c.height = Math.max(1, Math.round(h)); return c; }

  /** The opaque box of an image, and a canvas holding just that box. */
  function trim(im) {
    const c = canvas(im.width, im.height); const x = c.getContext('2d');
    x.drawImage(im, 0, 0);
    const d = x.getImageData(0, 0, c.width, c.height).data;
    let x0 = c.width, y0 = c.height, x1 = -1, y1 = -1;
    for (let y = 0; y < c.height; y++) for (let xx = 0; xx < c.width; xx++) {
      if (d[(y * c.width + xx) * 4 + 3] > 24) { if (xx < x0) x0 = xx; if (xx > x1) x1 = xx; if (y < y0) y0 = y; if (y > y1) y1 = y; }
    }
    if (x1 < 0) { x0 = 0; y0 = 0; x1 = c.width - 1; y1 = c.height - 1; }
    const w = x1 - x0 + 1, h = y1 - y0 + 1;
    const out = canvas(w, h); out.getContext('2d').drawImage(c, x0, y0, w, h, 0, 0, w, h);
    return { c: out, w, h, box: [x0, y0, w, h] };
  }

  /** A recoloured copy: frightened (grey-blue, darker), dusty (red), frosted, or a flat silhouette. */
  function recolour(src, kind) {
    const c = canvas(src.width, src.height); const x = c.getContext('2d');
    x.drawImage(src, 0, 0);
    const im = x.getImageData(0, 0, c.width, c.height); const d = im.data;
    for (let i = 0; i < d.length; i += 4) {
      const r = d[i], g = d[i + 1], b = d[i + 2];
      const l = 0.3 * r + 0.59 * g + 0.11 * b;
      if (kind === 'fear') { d[i] = l * 0.62 + r * 0.16; d[i + 1] = l * 0.64 + g * 0.16; d[i + 2] = Math.min(255, l * 0.78 + b * 0.16 + 26); }
      else if (kind === 'dust') { d[i] = Math.min(255, r * 0.55 + l * 0.35 + 70); d[i + 1] = g * 0.45 + l * 0.12; d[i + 2] = b * 0.45 + l * 0.15; }
      else if (kind === 'white') { d[i] = 255; d[i + 1] = 255; d[i + 2] = 255; }
      else if (kind === 'shadow') { d[i] = 20; d[i + 1] = 12; d[i + 2] = 34; }
    }
    x.putImageData(im, 0, 0);
    return c;
  }

  /** A soft round dot (bright core, fading edge) to stamp particles and glows with. */
  function dot(rgb, size = 64) {
    const c = canvas(size, size); const x = c.getContext('2d');
    const g = x.createRadialGradient(size / 2, size / 2, 0, size / 2, size / 2, size / 2);
    g.addColorStop(0, `rgba(255,255,255,1)`);
    g.addColorStop(0.18, `rgba(${rgb},0.95)`);
    g.addColorStop(0.45, `rgba(${rgb},0.35)`);
    g.addColorStop(1, `rgba(${rgb},0)`);
    x.fillStyle = g; x.fillRect(0, 0, size, size);
    return c;
  }
  /** A soft glow with no white core (light pools, halos). */
  function glow(rgb, size = 128, a = 1) {
    const c = canvas(size, size); const x = c.getContext('2d');
    const g = x.createRadialGradient(size / 2, size / 2, 0, size / 2, size / 2, size / 2);
    g.addColorStop(0, `rgba(${rgb},${a})`);
    g.addColorStop(0.5, `rgba(${rgb},${a * 0.35})`);
    g.addColorStop(1, `rgba(${rgb},0)`);
    x.fillStyle = g; x.fillRect(0, 0, size, size);
    return c;
  }

  const DOTS = {};
  function dots() {
    if (DOTS.green) return DOTS;
    DOTS.green = dot('57,255,106'); DOTS.mint = dot('150,255,200'); DOTS.gold = dot('255,214,110');
    DOTS.white = dot('235,240,255'); DOTS.pink = dot('255,140,190'); DOTS.red = dot('255,70,80');
    DOTS.blue = dot('140,200,255'); DOTS.leaf = dot('120,200,80');
    DOTS.haloGreen = glow('57,255,106'); DOTS.haloGold = glow('255,214,110'); DOTS.haloRed = glow('255,60,70');
    DOTS.haloWhite = glow('255,250,235'); DOTS.haloBlue = glow('150,210,255');
    DOTS.lightCut = glow('0,0,0', 128, 1); // used with destination-out to cut light into the dark
    return DOTS;
  }

  return { img, canvas, trim, recolour, dots };
})();
