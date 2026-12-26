// Engine for the ash sketch: WebGL painting, ash layer, sprites, ribbons, glow and shockwaves.
// World units: the Kamon painting is 3200 x 1600.
const TAU = Math.PI * 2, WW = 3200, WH = 1600;
const clamp = (v, a = 0, b = 1) => v < a ? a : v > b ? b : v;
const lerp = (a, b, t) => a + (b - a) * t;
const dist = (a, b) => Math.hypot(a.x - b.x, a.y - b.y);
const rnd = (a = 1, b) => b === undefined ? Math.random() * a : a + Math.random() * (b - a);
const pick = a => a[Math.floor(Math.random() * a.length)];
const easeOut = t => 1 - Math.pow(1 - clamp(t), 3);
const easeInOut = t => { t = clamp(t); return t < .5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2; };
const smooth = (a, b, v) => { v = clamp((v - a) / (b - a)); return v * v * (3 - 2 * v); };
const spring = t => t <= 0 ? 0 : t >= 1 ? 1 : 1 - Math.pow(2, -9 * t) * Math.cos(t * 17);
const C = { // light colours, 0..1
  green: [.36, 1, .74], teal: [.3, .95, .85], gold: [1, .8, .42], warm: [1, .62, .26], red: [1, .2, .28], white: [1, 1, 1], pink: [1, .66, .82], ash: [.56, .53, .55], dark: [.3, .28, .31]
};

const VS = `attribute vec2 aP;varying vec2 vU;void main(){vU=aP*.5+.5;gl_Position=vec4(aP,0.,1.);}`;
const PAINT_VS = `attribute vec2 aP;uniform vec4 uCam;varying vec2 vW;void main(){vW=vec2(uCam.x+aP.x*uCam.z*.5,uCam.y-aP.y*uCam.w*.5);gl_Position=vec4(aP,0.,1.);}`;
const PAINT_FS = `
precision highp float;varying vec2 vW;
uniform sampler2D uClean,uAsh,uMask,uInfo,uNoise;uniform float uT,uMood;uniform vec3 uWave;uniform vec4 uL[10];uniform vec3 uLC[10];
float N(vec2 p){return texture2D(uNoise,p).r;}
float A(vec2 p){vec2 o=vec2(.9/800.,.9/400.);return (texture2D(uMask,p+o).r+texture2D(uMask,p-o).r+texture2D(uMask,p+vec2(o.x,-o.y)).r+texture2D(uMask,p-vec2(o.x,-o.y)).r)*.25;}
void main(){
  vec2 uv=clamp(vW/vec2(3200.,1600.),.0005,.9995);vec2 wq=uv+(vec2(N(vW/83.),N(vW/83.+.47))-.5)*vec2(17./3200.,15./1600.)+(vec2(N(vW/29.),N(vW/29.+.31))-.5)*vec2(6./3200.,6./1600.);vec4 m=texture2D(uMask,wq);m.r=A(wq);vec4 inf=texture2D(uInfo,uv);
  float n=N(vW/520.)*.6+N(vW/147.+.31)*.4;float fine=N(vW/61.);
  float wd=distance(vW,uWave.xy)+(n-.5)*300.;float cl=uWave.z>0.?1.-smoothstep(uWave.z-150.,uWave.z,wd):0.;float front=uWave.z>0.?smoothstep(uWave.z-420.,uWave.z-60.,wd)*(1.-smoothstep(uWave.z-30.,uWave.z+50.,wd)):0.;
  float a=m.r*2.*(1.-cl);float life=max(m.b,cl);float heat=max(m.g,front);
  float s=inf.r*life;vec2 suv=uv+s*vec2(sin(uT*1.25+vW.x*.011+vW.y*.017)*3.4+sin(uT*2.9+vW.y*.05)*1.2,sin(uT*1.7+vW.x*.02)*1.7)/vec2(3200.,1600.);
  vec3 c=texture2D(uClean,suv).rgb,g=texture2D(uAsh,uv).rgb;
  // lamps and paper windows stay dark until their place is woken
  float E=smoothstep(.55,.8,c.r)*smoothstep(.12,.34,c.r-c.b)*inf.g;
  c=mix(c,vec3(dot(c,vec3(.3,.45,.25)))*vec3(.50,.52,.62),E*(1.-life)*.92);
  c+=E*life*vec3(.34,.20,.05)*(1.+.12*sin(uT*7.+vW.x*.05)+.08*sin(uT*13.+vW.y*.04));
  float w=inf.b*life;c+=w*vec3(.35,.5,.6)*smoothstep(.52,.75,N(vec2(vW.x/60.,vW.y/210.-uT*.55)));
  float f=smoothstep(.02,.22,a-n*.62*(1.-step(1.,a)));
  // ash film
  vec3 ash=g*mix(vec3(.93,.92,1.),vec3(1.04),uMood*.6);
  // deep ash: lit like real drifts
  float d=clamp(a-1.,0.,1.);
  if(a>.9){
    vec2 e=vec2(1.5/800.,1.5/400.);float mx=A(wq+vec2(e.x,0.))-A(wq-vec2(e.x,0.)),my=A(wq+vec2(0.,e.y))-A(wq-vec2(0.,e.y));
    vec2 q=vW/vec2(190.,120.);float nx=N(q+vec2(.02,0.))-N(q-vec2(.02,0.)),ny=N(q+vec2(0.,.02))-N(q-vec2(0.,.02));
    vec2 q2=vW/vec2(52.,38.);nx+=(N(q2+vec2(.03,0.))-N(q2-vec2(.03,0.)))*.35;ny+=(N(q2+vec2(0.,.03))-N(q2-vec2(0.,.03)))*.35;
    float lit=clamp(.86-(mx*2.2+nx*.34)*.8-(my*2.4+ny*.42)*1.15,.34,1.5);
    vec3 dr=vec3(.475,.445,.47)*lit*mix(.92,1.1,uMood)+(fine-.5)*.035;float rip=sin(vW.y*.34+vW.x*.05+n*17.)*.5+.5;dr*=.93+.12*rip*smoothstep(.1,.5,d);dr+=(N(vW/118.+.7)-.5)*.10;dr=mix(dr,ash,.18);
    ash=mix(ash,dr,smoothstep(.02,.42,d+(n-.5)*.24*step(.01,d))*.9);
  }
  // the edge of the ash throws a small shadow on what is already clean
  float up=texture2D(uMask,wq+vec2(-2.6/800.,-3.2/400.)).r*2.*(1.-cl);float sh=clamp(up-a,0.,1.)*(1.-f)*.42;
  vec3 col=mix(c*(1.-sh),ash,f);
  float edge=f*(1.-f)*4.;col+=heat*(edge*vec3(1.25,.95,.45)+(1.-f)*vec3(.02,.16,.10)+f*vec3(.1,.22,.16)*fine);
  vec3 L=vec3(0.);for(int i=0;i<10;i++){float r=uL[i].z;if(r>0.){float dd=length((vW-uL[i].xy)*vec2(1.,1.25))/r;float at=max(0.,1.-dd);L+=uLC[i]*uL[i].w*at*at;}}
  col=col*(1.+L*1.5*(1.-.5*smoothstep(.4,.9,max(col.r,col.g))))+L*.07; // bright stone keeps its detail next to a lantern
  vec3 hi=max(col-.78,0.);col=min(col,.78)+hi/(1.+hi*2.6);
  // far ash haze, gone when the place is alive
  float haze=(1.-uMood)*(1.-cl)*smoothstep(1500.,500.,vW.y)*.34*(.6+.8*N(vW/900.+vec2(uT*.012,uT*.004)));col=mix(col,vec3(.34,.325,.36),haze*mix(1.,.45,1.-f));
  gl_FragColor=vec4(col,1.);
}`;
const SPR_VS = `attribute vec2 aP;attribute vec2 aU;attribute vec4 aC;uniform vec4 uCam;varying vec2 vU;varying vec4 vC;void main(){vU=aU;vC=aC;gl_Position=vec4((aP.x-uCam.x)/uCam.z*2.,-(aP.y-uCam.y)/uCam.w*2.,0.,1.);}`;
const SPR_FS = `precision mediump float;varying vec2 vU;varying vec4 vC;uniform sampler2D uX;void main(){gl_FragColor=texture2D(uX,vU)*vC*vec4(2.,2.,2.,1.);}`;
const BRIGHT_FS = `precision mediump float;varying vec2 vU;uniform sampler2D uX;void main(){vec3 c=texture2D(uX,vU).rgb;float l=max(c.r,max(c.g,c.b));gl_FragColor=vec4(c*smoothstep(.74,1.05,l),1.);}`;
const BLUR_FS = `precision mediump float;varying vec2 vU;uniform sampler2D uX;uniform vec2 uD;void main(){vec3 c=texture2D(uX,vU).rgb*.227;c+=(texture2D(uX,vU+uD*1.385).rgb+texture2D(uX,vU-uD*1.385).rgb)*.316;c+=(texture2D(uX,vU+uD*3.23).rgb+texture2D(uX,vU-uD*3.23).rgb)*.0703;gl_FragColor=vec4(c,1.);}`;
const POST_FS = `precision highp float;varying vec2 vU;uniform sampler2D uX,uB,uB2;uniform vec4 uS[4];uniform float uAsp,uMood,uBlack;uniform vec4 uFlash;
void main(){vec2 u=vU;vec2 off=vec2(0.);float ca=0.;for(int i=0;i<4;i++){if(uS[i].w>0.){vec2 d=(u-uS[i].xy)*vec2(uAsp,1.);float l=length(d);float k=1.-smoothstep(0.,.09,abs(l-uS[i].z));off+=normalize(d+1e-5)/vec2(uAsp,1.)*k*uS[i].w*.045;ca+=k*uS[i].w;}}
  u-=off;vec3 c=texture2D(uX,u).rgb;if(ca>.02){c.r=texture2D(uX,u+off*.14).r;c.b=texture2D(uX,u-off*.14).b;}
  c+=texture2D(uB,u).rgb*.62+texture2D(uB2,u).rgb*.55;
  float g=dot(c,vec3(.3,.55,.15));c=mix(vec3(g),c,mix(.94,1.08,uMood));c=c*mix(.93,1.03,uMood);
  vec2 q=(vU-.5)*vec2(1.05,1.);c*=1.-dot(q,q)*mix(.85,.36,uMood);
  c=c*(1.+uFlash.a*.8)+uFlash.rgb*uFlash.a*.2;c*=1.-uBlack;gl_FragColor=vec4(c,1.);}`;

const E = {
  cam: { x: 900, y: 1300, h: 760 }, q: 1, shakeA: 0, waves: [], flash: [1, 1, 1, 0], black: 1, mood: 0, lights: [], wave: [0, 0, 0], t: 0, tex: {},
  init(cv) {
    this.cv = cv; const g = this.g = cv.getContext('webgl', { alpha: false, antialias: false, powerPreference: 'high-performance' }); if (!g) return false;
    const mk = (v, f) => { const p = g.createProgram(); for (const [t, s] of [[g.VERTEX_SHADER, v], [g.FRAGMENT_SHADER, f]]) { const o = g.createShader(t); g.shaderSource(o, s); g.compileShader(o); if (!g.getShaderParameter(o, g.COMPILE_STATUS)) console.error(g.getShaderInfoLog(o)); g.attachShader(p, o); } g.bindAttribLocation(p, 0, 'aP'); g.bindAttribLocation(p, 1, 'aU'); g.bindAttribLocation(p, 2, 'aC'); g.linkProgram(p); if (!g.getProgramParameter(p, g.LINK_STATUS)) console.error(g.getProgramInfoLog(p)); const u = {}, n = g.getProgramParameter(p, g.ACTIVE_UNIFORMS); for (let i = 0; i < n; i++) { const a = g.getActiveUniform(p, i).name.replace('[0]', ''); u[a] = g.getUniformLocation(p, a); } return { p, u }; };
    this.P = { paint: mk(PAINT_VS, PAINT_FS), spr: mk(SPR_VS, SPR_FS), bright: mk(VS, BRIGHT_FS), blur: mk(VS, BLUR_FS), post: mk(VS, POST_FS) };
    this.quad = g.createBuffer(); g.bindBuffer(g.ARRAY_BUFFER, this.quad); g.bufferData(g.ARRAY_BUFFER, new Float32Array([-1, -1, 1, -1, -1, 1, 1, 1]), g.STATIC_DRAW);
    this.MAX = 4000; this.ab = new ArrayBuffer(this.MAX * 4 * 20); this.vf = new Float32Array(this.ab); this.vb = new Uint8Array(this.ab); this.vbo = g.createBuffer(); g.bindBuffer(g.ARRAY_BUFFER, this.vbo); g.bufferData(g.ARRAY_BUFFER, this.ab.byteLength, g.DYNAMIC_DRAW);
    const ix = new Uint16Array(this.MAX * 6); for (let i = 0; i < this.MAX; i++) ix.set([0, 1, 2, 2, 1, 3].map(k => k + i * 4), i * 6); this.ibo = g.createBuffer(); g.bindBuffer(g.ELEMENT_ARRAY_BUFFER, this.ibo); g.bufferData(g.ELEMENT_ARRAY_BUFFER, ix, g.STATIC_DRAW);
    this.n = 0; this.cur = null; return true;
  },
  texture(src, o = {}) { const g = this.g, t = g.createTexture(); g.bindTexture(g.TEXTURE_2D, t); g.pixelStorei(g.UNPACK_PREMULTIPLY_ALPHA_WEBGL, o.raw ? false : true); if (src.data && src.w) g.texImage2D(g.TEXTURE_2D, 0, g.RGBA, src.w, src.h, 0, g.RGBA, g.UNSIGNED_BYTE, src.data); else g.texImage2D(g.TEXTURE_2D, 0, g.RGBA, g.RGBA, g.UNSIGNED_BYTE, src); const w = o.repeat ? g.REPEAT : g.CLAMP_TO_EDGE; g.texParameteri(g.TEXTURE_2D, g.TEXTURE_WRAP_S, w); g.texParameteri(g.TEXTURE_2D, g.TEXTURE_WRAP_T, o.repeat ? w : g.CLAMP_TO_EDGE); g.texParameteri(g.TEXTURE_2D, g.TEXTURE_MAG_FILTER, g.LINEAR); g.texParameteri(g.TEXTURE_2D, g.TEXTURE_MIN_FILTER, g.LINEAR); return { t, w: src.width || src.w, h: src.height || src.h }; },
  fbo(w, h) { const g = this.g, t = g.createTexture(); g.bindTexture(g.TEXTURE_2D, t); g.texImage2D(g.TEXTURE_2D, 0, g.RGBA, w, h, 0, g.RGBA, g.UNSIGNED_BYTE, null); for (const k of [g.TEXTURE_WRAP_S, g.TEXTURE_WRAP_T]) g.texParameteri(g.TEXTURE_2D, k, g.CLAMP_TO_EDGE); g.texParameteri(g.TEXTURE_2D, g.TEXTURE_MIN_FILTER, g.LINEAR); g.texParameteri(g.TEXTURE_2D, g.TEXTURE_MAG_FILTER, g.LINEAR); const f = g.createFramebuffer(); g.bindFramebuffer(g.FRAMEBUFFER, f); g.framebufferTexture2D(g.FRAMEBUFFER, g.COLOR_ATTACHMENT0, g.TEXTURE_2D, t, 0); return { f, t, w, h }; },
  size() {
    const W = innerWidth, H = innerHeight, d = Math.min(devicePixelRatio || 1, 1700 / Math.max(W, 1)) * this.q, w = Math.max(16, Math.round(W * d)), h = Math.max(16, Math.round(H * d)); this.asp = W / H; if (this.cv.width === w && this.cv.height === h && this.S) return; this.cv.width = w; this.cv.height = h; const g = this.g;
    for (const b of [this.S, this.A, this.B, this.A2, this.B2]) if (b) { g.deleteTexture(b.t); g.deleteFramebuffer(b.f); }
    const q = 4, r = 10; this.S = this.fbo(w, h); this.A = this.fbo(w / q | 0, h / q | 0); this.B = this.fbo(w / q | 0, h / q | 0); this.A2 = this.fbo(w / r | 0, h / r | 0); this.B2 = this.fbo(w / r | 0, h / r | 0);
  },
  get vh() { return this.cam.h; }, get vw() { return this.cam.h * this.asp; },
  toWorld(sx, sy) { return { x: this.cam.x + (sx / innerWidth - .5) * this.vw, y: this.cam.y + (sy / innerHeight - .5) * this.vh }; },
  toScreen(x, y) { return { x: ((x - this.cam.x) / this.vw + .5) * innerWidth, y: ((y - this.cam.y) / this.vh + .5) * innerHeight }; },
  bind(p) { this.g.useProgram(p.p); return p.u; }, unit(i, t, u) { const g = this.g; g.activeTexture(g.TEXTURE0 + i); g.bindTexture(g.TEXTURE_2D, t); if (u) g.uniform1i(u, i); },
  full(u) { const g = this.g; g.bindBuffer(g.ARRAY_BUFFER, this.quad); g.enableVertexAttribArray(0); g.disableVertexAttribArray(1); g.disableVertexAttribArray(2); g.vertexAttribPointer(0, 2, g.FLOAT, false, 0, 0); g.drawArrays(g.TRIANGLE_STRIP, 0, 4); },
  begin() {
    const g = this.g; this.size(); const sx = (Math.random() * 2 - 1) * this.shakeA, sy = (Math.random() * 2 - 1) * this.shakeA; this.cu = [this.cam.x + sx, this.cam.y + sy, this.vw, this.vh]; g.bindFramebuffer(g.FRAMEBUFFER, this.S.f); g.viewport(0, 0, this.S.w, this.S.h); g.disable(g.BLEND);
    const u = this.bind(this.P.paint), T = this.tex; this.unit(0, T.clean.t, u.uClean); this.unit(1, T.ash.t, u.uAsh); this.unit(2, T.mask.t, u.uMask); this.unit(3, T.info.t, u.uInfo); this.unit(4, T.noise.t, u.uNoise); g.uniform4fv(u.uCam, this.cu); g.uniform1f(u.uT, this.t); g.uniform1f(u.uMood, this.mood); g.uniform3fv(u.uWave, this.wave);
    const L = new Float32Array(40), LC = new Float32Array(30); this.lights.slice(0, 10).forEach((l, i) => { L.set([l.x, l.y, l.r, l.i], i * 4); LC.set(l.c, i * 3); }); g.uniform4fv(u.uL, L); g.uniform3fv(u.uLC, LC); this.full();
    g.enable(g.BLEND); g.blendFunc(g.ONE, g.ONE_MINUS_SRC_ALPHA); this.n = 0; this.cur = null;
  },
  flush() { if (!this.n) return; const g = this.g, u = this.bind(this.P.spr); this.unit(0, this.cur.t, u.uX); g.uniform4fv(u.uCam, this.cu); g.bindBuffer(g.ARRAY_BUFFER, this.vbo); g.bufferSubData(g.ARRAY_BUFFER, 0, this.vf.subarray(0, this.n * 20)); g.bindBuffer(g.ELEMENT_ARRAY_BUFFER, this.ibo); for (let i = 0; i < 3; i++) g.enableVertexAttribArray(i); g.vertexAttribPointer(0, 2, g.FLOAT, false, 20, 0); g.vertexAttribPointer(1, 2, g.FLOAT, false, 20, 8); g.vertexAttribPointer(2, 4, g.UNSIGNED_BYTE, true, 20, 16); g.drawElements(g.TRIANGLES, this.n * 6, g.UNSIGNED_SHORT, 0); this.n = 0; },
  // corners in the order top left, top right, bottom left, bottom right. add = 1 glows, add = 0 covers. Colour 1 = the texture's own colour, 2 = twice as bright.
  quad4(tex, X, U, c, a, add) { if (this.cur !== tex || this.n >= this.MAX) { this.flush(); this.cur = tex; } const o = this.n * 20, f = this.vf, b = this.vb, r = clamp(c[0] * a * 127.5, 0, 255), g = clamp(c[1] * a * 127.5, 0, 255), bl = clamp(c[2] * a * 127.5, 0, 255), al = clamp(a * (1 - add) * 255, 0, 255); for (let i = 0; i < 4; i++) { const p = o + i * 5; f[p] = X[i * 2]; f[p + 1] = X[i * 2 + 1]; f[p + 2] = U[i * 2]; f[p + 3] = U[i * 2 + 1]; const k = p * 4 + 16; b[k] = r; b[k + 1] = g; b[k + 2] = bl; b[k + 3] = al; } this.n++; },
  spr(tex, uv, x, y, w, h, rot = 0, c = C.white, a = 1, add = 0) { if (a <= .003) return; const hw = w / 2, hh = h / 2, cs = Math.cos(rot), sn = Math.sin(rot), ax = hw * cs, ay = hw * sn, bx = -hh * sn, by = hh * cs; this.quad4(tex, [x - ax - bx, y - ay - by, x + ax - bx, y + ay - by, x - ax + bx, y - ay + by, x + ax + bx, y + ay + by], [uv[0], uv[1], uv[2], uv[1], uv[0], uv[3], uv[2], uv[3]], c, a, add); },
  at(name, x, y, w, h, rot, c, a, add) { this.spr(this.tex.atlas, this.uv[name], x, y, w, h ?? w, rot, c, a, add); },
  glow(x, y, r, c, a = 1) { this.at('glow', x, y, r * 2, r * 2, 0, c, a, 1); },
  // a ribbon through points. w(k) = width, scroll moves the energy along it.
  ribbon(tex, pts, w, c, a, add = 1, rep = 1 / 220, scroll = 0, v0 = 0, v1 = 1) { let u = scroll, L = null; for (let i = 0; i < pts.length; i++) { const p = pts[i], q = pts[Math.min(i + 1, pts.length - 1)], o = pts[Math.max(i - 1, 0)], dx = q.x - o.x, dy = q.y - o.y, d = Math.hypot(dx, dy) || 1, k = i / (pts.length - 1), W = (typeof w === 'function' ? w(k) : w) / 2, nx = -dy / d * W, ny = dx / d * W, A = typeof a === 'function' ? a(k) : a; if (i) u += Math.hypot(p.x - o.x, p.y - o.y) * rep; const R = [p.x + nx, p.y + ny, p.x - nx, p.y - ny, u, A]; if (L) this.quad4(tex, [L[0], L[1], R[0], R[1], L[2], L[3], R[2], R[3]], [L[4], v0, R[4], v0, L[4], v1, R[4], v1], c, (L[5] + A) / 2, add); L = R; } },
  wave2(x, y, r1, d, s) { this.waves.push({ x, y, r1, d, s, t: 0 }); if (this.waves.length > 4) this.waves.shift(); },
  end() {
    this.flush(); const g = this.g; g.disable(g.BLEND); const pass = (P, src, dst, dx, dy) => { const u = this.bind(P); g.bindFramebuffer(g.FRAMEBUFFER, dst.f); g.viewport(0, 0, dst.w, dst.h); this.unit(0, src.t, u.uX); if (dx !== undefined) g.uniform2f(u.uD, dx, dy); this.full(); };
    pass(this.P.bright, this.S, this.A); pass(this.P.blur, this.A, this.B, 1 / this.A.w, 0); pass(this.P.blur, this.B, this.A, 0, 1 / this.A.h); pass(this.P.blur, this.A, this.A2, 1 / this.A.w, 0); pass(this.P.blur, this.A2, this.B2, 1.3 / this.A2.w, 0); pass(this.P.blur, this.B2, this.A2, 0, 1.3 / this.A2.h); pass(this.P.blur, this.A2, this.B2, 2.6 / this.A2.w, 0); pass(this.P.blur, this.B2, this.A2, 0, 2.6 / this.A2.h);
    const u = this.bind(this.P.post); g.bindFramebuffer(g.FRAMEBUFFER, null); g.viewport(0, 0, this.cv.width, this.cv.height); this.unit(0, this.S.t, u.uX); this.unit(1, this.A.t, u.uB); this.unit(2, this.A2.t, u.uB2); g.uniform1f(u.uAsp, this.asp); g.uniform1f(u.uMood, this.mood); g.uniform1f(u.uBlack, this.black); g.uniform4fv(u.uFlash, this.flash);
    const S = new Float32Array(16); this.waves.forEach((w, i) => { const p = this.toScreen(w.x, w.y); S.set([p.x / innerWidth, 1 - p.y / innerHeight, easeOut(w.t) * w.r1 / this.vh, w.s * (1 - w.t) * Math.min(1, w.t / .09)], i * 4); }); g.uniform4fv(u.uS, S); this.full();
  }
};

/* ---------- textures drawn in code ---------- */
function makeNoise() { // tileable value noise, several sizes
  const S = 256, d = new Uint8Array(S * S * 4), f = new Float32Array(S * S); let amp = 1, sum = 0; for (const n of [4, 8, 16, 32, 64]) { const G = Array.from({ length: n * n }, () => Math.random()); for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) { const gx = x / S * n, gy = y / S * n, x0 = gx | 0, y0 = gy | 0, u = gx - x0, v = gy - y0, a = u * u * (3 - 2 * u), b = v * v * (3 - 2 * v), i = (X, Y) => G[(Y % n) * n + X % n]; f[y * S + x] += amp * lerp(lerp(i(x0, y0), i(x0 + 1, y0), a), lerp(i(x0, y0 + 1), i(x0 + 1, y0 + 1), a), b); } sum += amp; amp *= .55; }
  let lo = 9, hi = -9; for (const v of f) { lo = Math.min(lo, v); hi = Math.max(hi, v); } for (let i = 0; i < f.length; i++) { f[i] = clamp(((f[i] - lo) / (hi - lo) - .5) * 1.25 + .5); d[i * 4] = d[i * 4 + 1] = d[i * 4 + 2] = f[i] * 255; d[i * 4 + 3] = 255; } return { data: d, w: S, h: S, f };
}
function paintCrystal(x, cx, base, s, seed, dark) { // one cluster of red crystal, painted with facets
  const R = i => { const v = Math.sin(seed * 12.9898 + i * 78.233) * 43758.5; return v - Math.floor(v); }; const order = [0, 4, 1, 3, 2]; x.save(); x.translate(cx, base);
  for (const i of order) { const a = (i - 2) * .34 + (R(i) - .5) * .22, h = s * (i === 2 ? 1.02 : .55 + R(i + 9) * .32), w = s * (i === 2 ? .17 : .11 + R(i + 5) * .05); x.save(); x.translate((i - 2) * s * .14, 0); x.rotate(a); const sh = h * .74;
    let g = x.createLinearGradient(-w, 0, 0, -h); g.addColorStop(0, dark ? '#2a0610' : '#4a0616'); g.addColorStop(.5, dark ? '#5a1020' : '#a00f2a'); g.addColorStop(1, dark ? '#7d2a38' : '#ff5a68'); x.fillStyle = g; x.beginPath(); x.moveTo(-w * .8, s * .06); x.lineTo(-w, -sh); x.lineTo(-w * .1, -h); x.lineTo(-w * .18, s * .06); x.fill();
    g = x.createLinearGradient(0, 0, w, -h); g.addColorStop(0, dark ? '#3a0a16' : '#7a0a20'); g.addColorStop(.45, dark ? '#74192c' : '#e3253f'); g.addColorStop(1, dark ? '#96505a' : '#ffb1b0'); x.fillStyle = g; x.beginPath(); x.moveTo(-w * .18, s * .06); x.lineTo(-w * .1, -h); x.lineTo(w, -sh * .92); x.lineTo(w * .8, s * .06); x.fill();
    x.fillStyle = dark ? 'rgba(255,190,190,.14)' : 'rgba(255,225,220,.55)'; x.beginPath(); x.moveTo(-w * .1, -h); x.lineTo(w * .28, -sh * .86); x.lineTo(w * .1, -sh * .2); x.lineTo(-w * .16, -sh * .5); x.fill(); x.strokeStyle = dark ? 'rgba(30,4,10,.9)' : 'rgba(60,2,14,.9)'; x.lineWidth = s * .018; x.lineJoin = 'round'; x.beginPath(); x.moveTo(-w * .8, s * .06); x.lineTo(-w, -sh); x.lineTo(-w * .1, -h); x.lineTo(w, -sh * .92); x.lineTo(w * .8, s * .06); x.stroke(); x.restore(); }
  for (let i = 0; i < 15; i++) { const u = (i / 14 - .5) * 2, r = s * (.05 + R(i + 30) * .06), px = u * s * .5, py = s * (.02 + .07 * (1 - u * u)) - (i % 2) * s * .025; x.fillStyle = ['#3d383c', '#565054', '#6d666a'][i % 3]; x.beginPath(); for (let j = 0; j < 7; j++) { const q = j / 7 * TAU, l = r * (.75 + R(i * 7 + j) * .5); x.lineTo(px + Math.cos(q) * l * 1.3, py + Math.sin(q) * l); } x.fill(); x.fillStyle = 'rgba(255,240,235,.14)'; x.beginPath(); x.ellipse(px, py - r * .4, r * .8, r * .3, 0, 0, TAU); x.fill(); }
  x.restore();
}
function makeAtlas() {
  const c = document.createElement('canvas'); c.width = c.height = 1024; const x = c.getContext('2d'), uv = {}, put = (n, X, Y, W, H, fn, pad = 1) => { x.save(); x.beginPath(); x.rect(X, Y, W, H); x.clip(); x.translate(X, Y); fn(W, H); x.restore(); uv[n] = [(X + pad) / 1024, (Y + pad) / 1024, (X + W - pad) / 1024, (Y + H - pad) / 1024]; };
  const rad = (W, st) => { const g = x.createRadialGradient(W / 2, W / 2, 0, W / 2, W / 2, W / 2); st.forEach(([k, a]) => g.addColorStop(k, `rgba(255,255,255,${a})`)); x.fillStyle = g; x.fillRect(0, 0, W, W); };
  put('glow', 0, 0, 128, 128, W => rad(W, [[0, 1], [.08, .82], [.2, .42], [.42, .14], [.7, .035], [1, 0]]));
  put('dot', 128, 0, 64, 64, W => rad(W, [[0, 1], [.35, .95], [.55, .35], [1, 0]]));
  put('soft', 192, 0, 128, 128, W => rad(W, [[0, .85], [.4, .55], [.75, .15], [1, 0]]));
  for (let k = 0; k < 2; k++) put('puff' + k, 320 + k * 128, 0, 128, 128, W => { for (let i = 0; i < 26; i++) { const a = rnd(TAU), r = rnd(0, 34), s = rnd(12, 26), px = 64 + Math.cos(a) * r, py = 64 + Math.sin(a) * r, g = x.createRadialGradient(px, py - s * .2, 0, px, py, s), v = Math.round(205 + rnd(50)); g.addColorStop(0, `rgba(${v},${v},${v},.34)`); g.addColorStop(1, `rgba(${v},${v},${v},0)`); x.fillStyle = g; x.fillRect(0, 0, W, W); } });
  for (let k = 0; k < 3; k++) put('flake' + k, 128 + k * 32, 64 + 64, 32, 32, W => { x.translate(16, 16); x.fillStyle = '#fff'; x.beginPath(); for (let i = 0; i < 9; i++) { const a = i / 9 * TAU, r = 6 + rnd(8); i ? x.lineTo(Math.cos(a) * r, Math.sin(a) * r * .8) : x.moveTo(Math.cos(a) * r, Math.sin(a) * r * .8); } x.fill(); });
  put('petal', 224, 128, 32, 32, W => { const g = x.createLinearGradient(0, 4, 0, 28); g.addColorStop(0, '#fff'); g.addColorStop(1, '#d8c4cf'); x.fillStyle = g; x.beginPath(); x.moveTo(16, 29); x.bezierCurveTo(0, 20, 4, 4, 13, 4); x.lineTo(16, 8); x.lineTo(19, 4); x.bezierCurveTo(28, 4, 32, 20, 16, 29); x.fill(); });
  put('leaf', 256, 128, 64, 64, W => { x.translate(32, 34); x.fillStyle = '#fff'; x.beginPath(); for (let i = 0; i < 5; i++) { const a = -Math.PI / 2 + (i - 2) * .85, r = 27 - Math.abs(i - 2) * 4; x.lineTo(Math.cos(a - .3) * r * .42, Math.sin(a - .3) * r * .42); x.lineTo(Math.cos(a) * r, Math.sin(a) * r); x.lineTo(Math.cos(a + .3) * r * .42, Math.sin(a + .3) * r * .42); } x.lineTo(1.5, 28); x.lineTo(-1.5, 28); x.fill(); });
  put('shard', 320, 128, 64, 64, W => { x.translate(32, 32); let g = x.createLinearGradient(0, -20, 0, 20); g.addColorStop(0, '#fff'); g.addColorStop(1, '#aaa'); x.fillStyle = g; x.beginPath(); x.moveTo(-28, 2); x.lineTo(-4, -11); x.lineTo(28, -2); x.lineTo(2, 10); x.fill(); x.fillStyle = '#777'; x.beginPath(); x.moveTo(-28, 2); x.lineTo(28, -2); x.lineTo(2, 10); x.fill(); });
  put('ring', 384, 128, 128, 128, W => { x.strokeStyle = '#fff'; x.lineWidth = 5; x.shadowColor = '#fff'; x.shadowBlur = 9; x.beginPath(); x.arc(64, 64, 52, 0, TAU); x.stroke(); });
  put('knot', 512, 128, 128, 128, W => { x.translate(64, 64); x.strokeStyle = '#fff'; x.shadowColor = '#fff'; x.shadowBlur = 8; x.lineWidth = 6; for (let i = 0; i < 3; i++) { x.beginPath(); x.arc(0, 0, 48, i * TAU / 3 + .2, i * TAU / 3 + 1.6); x.stroke(); } x.lineWidth = 5; x.beginPath(); x.arc(0, 0, 25, 0, TAU); x.stroke(); });
  put('shaft', 640, 128, 64, 128, (W, H) => { const g = x.createLinearGradient(0, 0, W, 0); g.addColorStop(0, 'rgba(255,255,255,0)'); g.addColorStop(.5, 'rgba(255,255,255,1)'); g.addColorStop(1, 'rgba(255,255,255,0)'); x.fillStyle = g; x.fillRect(0, 0, W, H); });
  for (let k = 0; k < 4; k++) { put('cry' + k, k * 256, 256, 256, 224, (W, H) => paintCrystal(x, 128, 200, 162, k * 3.7 + 1.3)); put('dry' + k, k * 256, 480, 256, 224, (W, H) => paintCrystal(x, 128, 200, 162, k * 3.7 + 1.3, true)); }
  put('sigil', 0, 704, 320, 320, W => { x.translate(160, 160); x.strokeStyle = '#fff'; x.fillStyle = '#fff'; x.shadowColor = '#fff'; x.shadowBlur = 6; x.lineWidth = 4; for (const r of [150, 134, 88]) { x.beginPath(); x.arc(0, 0, r, 0, TAU); x.stroke(); x.lineWidth = 2.5; } for (let i = 0; i < 24; i++) { const a = i / 24 * TAU, l = i % 3 ? 5 : 12; x.beginPath(); x.moveTo(Math.cos(a) * 128, Math.sin(a) * 128); x.lineTo(Math.cos(a) * (128 - l), Math.sin(a) * (128 - l)); x.stroke(); } x.lineWidth = 2.5; for (let k = 0; k < 2; k++) { x.beginPath(); for (let i = 0; i <= 3; i++) { const a = i / 3 * TAU + k * Math.PI / 3 - Math.PI / 2; x.lineTo(Math.cos(a) * 88, Math.sin(a) * 88); } x.stroke(); } for (let i = 0; i < 6; i++) { const a = i / 6 * TAU - Math.PI / 2; x.beginPath(); x.arc(Math.cos(a) * 108, Math.sin(a) * 108, 8, 0, TAU); x.fill(); } x.beginPath(); x.arc(-3, 0, 22, .7, TAU - .7); x.stroke(); });
  put('shadow', 320, 704, 128, 64, (W, H) => { x.scale(1, .5); rad(128, [[0, 1], [.5, .75], [1, 0]]); });
  put('wood', 320, 768, 64, 32, (W, H) => { x.fillStyle = '#8a5f44'; x.fillRect(2, 9, 60, 14); x.fillStyle = '#5d3c2a'; x.fillRect(2, 17, 60, 6); x.fillStyle = '#b98a68'; x.fillRect(2, 9, 60, 3); });
  put('paper', 384, 768, 32, 32, W => { x.fillStyle = '#f3e4c2'; x.beginPath(); x.moveTo(4, 7); x.lineTo(27, 3); x.lineTo(29, 25); x.lineTo(9, 29); x.fill(); });
  put('white', 448, 768, 16, 16, W => { x.fillStyle = '#fff'; x.fillRect(0, 0, W, W); }, 4);
  return { c, uv };
}
function makeBeam(kind) { // energy that flows along the ray (tiles sideways)
  const c = document.createElement('canvas'); c.width = 256; c.height = 64; const x = c.getContext('2d'); if (kind === 'core') { const g = x.createLinearGradient(0, 0, 0, 64); g.addColorStop(0, 'rgba(255,255,255,0)'); g.addColorStop(.32, 'rgba(255,255,255,.25)'); g.addColorStop(.5, 'rgba(255,255,255,1)'); g.addColorStop(.68, 'rgba(255,255,255,.25)'); g.addColorStop(1, 'rgba(255,255,255,0)'); x.fillStyle = g; x.fillRect(0, 0, 256, 64); return c; }
  x.lineCap = 'round'; for (let k = 0; k < 7; k++) { const ph = rnd(TAU), a = rnd(6, 22), f = 1 + (k % 3); x.strokeStyle = `rgba(255,255,255,${rnd(.25, .75)})`; x.lineWidth = rnd(1.5, 5); x.shadowColor = '#fff'; x.shadowBlur = 6; x.beginPath(); for (let i = -10; i <= 266; i += 4) { const y = 32 + Math.sin(i / 256 * TAU * f + ph) * a; i > -10 ? x.lineTo(i, y) : x.moveTo(i, y); } x.stroke(); } x.globalCompositeOperation = 'destination-in'; const g = x.createLinearGradient(0, 0, 0, 64); g.addColorStop(0, 'rgba(0,0,0,0)'); g.addColorStop(.3, 'rgba(0,0,0,1)'); g.addColorStop(.7, 'rgba(0,0,0,1)'); g.addColorStop(1, 'rgba(0,0,0,0)'); x.fillStyle = g; x.fillRect(0, 0, 256, 64); return c;
}

/* ---------- the ash: 800 x 400 cells of 4 units ---------- */
const Ash = {
  W: 800, H: 400, y0: 400, y1: -1,
  init(noise) { const n = this.W * this.H; this.amt = new Float32Array(n); this.heat = new Float32Array(n); this.life = new Float32Array(n); this.zone = new Uint8Array(n); this.lifeTo = new Float32Array(n); this.nz = new Float32Array(n); this.px = new Uint8Array(n * 4); this.hot = []; this.isHot = new Uint8Array(n); this.fire = []; const N = noise.f; for (let y = 0; y < this.H; y++) for (let x = 0; x < this.W; x++) this.nz[y * this.W + x] = N[((y * 2) & 255) * 256 + ((x * 2) & 255)]; },
  dirty(y) { if (y < this.y0) this.y0 = y; if (y > this.y1) this.y1 = y; },
  warm(i, h) { if (this.heat[i] < h) this.heat[i] = h; if (!this.isHot[i]) { this.isHot[i] = 1; this.hot.push(i); } },
  at(x, y) { const i = (clamp(y / 4 | 0, 0, this.H - 1)) * this.W + clamp(x / 4 | 0, 0, this.W - 1); return this.amt[i]; },
  // melts ash in a soft disc. Returns how much went. cb(x,y,deep) is called for a few of the cells that changed.
  melt(x, y, r, pw, o = {}) {
    const W = this.W, H = this.H, R = r / 4, cx = x / 4, cy = y / 4, x0 = Math.max(0, cx - R | 0), x1 = Math.min(W - 1, cx + R + 1 | 0), y0 = Math.max(0, cy - R | 0), y1 = Math.min(H - 1, cy + R + 1 | 0); let gone = 0, contact = 0; if (y1 < y0 || x1 < x0) return { gone, contact }; this.dirty(y0); this.dirty(y1);
    for (let j = y0; j <= y1; j++) for (let i = x0; i <= x1; i++) { const dx = (i + .5 - cx) / R, dy = (j + .5 - cy) / R, d = dx * dx + dy * dy; if (d >= 1) continue; const k = j * W + i; let a = this.amt[k]; if (a <= 0) continue; const f = (1 - d); let c = pw * f * (.55 + .9 * this.nz[k]); contact += f; if (a > 1) { c *= 1.15; if (o.push && Math.random() < .5) { const px = i + Math.round(dx * R * .5 + o.push.x * R * .5), py = j + Math.round(dy * R * .5 + o.push.y * R * .5); if (px > 0 && px < W && py > 0 && py < H) { const q = py * W + px; if (this.amt[q] > .6 && this.amt[q] < 1.8) { this.amt[q] += c * .5; this.dirty(py); } } } }
      const b = a; a -= c; if (a < .04) a = 0; this.amt[k] = a; gone += b - a; this.warm(k, a > 0 ? .5 : 1); if (o.cb && Math.random() < (b - a) * o.rate) o.cb((i + .5) * 4, (j + .5) * 4, b > 1); if (a === 0) { this.count(k); if (o.spread) this.fire.push(k, o.spread); } }
    return { gone, contact };
  },
  count(k) { const z = this.zone[k]; if (z) { const q = Zones[z]; q.left--; } this.leftAll--; },
  clear(k, h = 1) { if (this.amt[k] > 0) { this.amt[k] = 0; this.count(k); } this.warm(k, h); this.dirty(k / this.W | 0); },
  step(dt) {
    // glowing edges that keep eating the ash by themselves
    if (this.fire.length) { const F = this.fire; this.fire = []; let n = 0, ate = 0; for (let i = 0; i < F.length; i += 2) { const k = F[i], e = F[i + 1]; if (Math.random() > dt * 26) { this.fire.push(k, e); continue; } if (e <= .02 || n > 1500) continue; for (const q of [k - 1, k + 1, k - this.W, k + this.W]) if (q >= 0 && q < this.amt.length && this.amt[q] > 0) { n++; this.amt[q] -= .75 + this.nz[q] * .4; this.warm(q, 1); this.dirty(q / this.W | 0); if (this.amt[q] <= 0) { ate++; this.amt[q] = 0; this.count(q); this.fire.push(q, e - .05 - this.nz[q] * .09); if (Math.random() < .03) flakeAt((q % this.W) * 4, (q / this.W | 0) * 4, false); } else this.fire.push(k, e - .06); } } if (this.fire.length > 9000) this.fire.length = 9000; if (ate) burnt(ate); }
    const H = this.hot, e = Math.exp(-2.5 * dt); let m = 0; for (let i = 0; i < H.length; i++) { const k = H[i]; let h = this.heat[k] * e; const l = this.lifeTo[k]; if (this.life[k] < l) this.life[k] = Math.min(l, this.life[k] + dt * 2.2); if (h < .015) h = 0; this.heat[k] = h; if (h > 0 || this.life[k] < l) H[m++] = k; else this.isHot[k] = 0; this.dirty(k / this.W | 0); } H.length = m;
    this.upload();
  },
  wake(k, v = 1) { this.lifeTo[k] = v; if (!this.isHot[k]) { this.isHot[k] = 1; this.hot.push(k); } },
  upload() { if (this.y1 < this.y0) return; const W = this.W, a = this.y0 * W, b = (this.y1 + 1) * W, P = this.px; for (let i = a; i < b; i++) { const q = i * 4; P[q] = Math.min(255, this.amt[i] * 127.5); P[q + 1] = this.heat[i] * 255; P[q + 2] = this.life[i] * 255; P[q + 3] = 255; } const g = E.g; g.activeTexture(g.TEXTURE2); g.bindTexture(g.TEXTURE_2D, E.tex.mask.t); g.pixelStorei(g.UNPACK_PREMULTIPLY_ALPHA_WEBGL, false); g.texSubImage2D(g.TEXTURE_2D, 0, 0, this.y0, W, this.y1 - this.y0 + 1, g.RGBA, g.UNSIGNED_BYTE, P.subarray(a * 4, b * 4)); this.y0 = 400; this.y1 = -1; }
};
