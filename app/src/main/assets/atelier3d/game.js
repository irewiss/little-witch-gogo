(()=>{var Lh="170";var Rp=0,Iu=1,Cp=2;var ja=1,Dh=2,Wi=3,ps=0,ln=1,qe=2,hs=0,us=1,bn=2,Pu=3,Lu=4,Ip=5,zs=100,Pp=101,Lp=102,Dp=103,Up=104,Np=200,zp=201,kp=202,Fp=203,rc=204,oc=205,Op=206,Bp=207,Hp=208,Vp=209,Gp=210,Wp=211,Xp=212,qp=213,Yp=214,ac=0,lc=1,cc=2,Rr=3,hc=4,uc=5,dc=6,fc=7,Wd=0,$p=1,Zp=2,ds=0,Jp=1,Kp=2,jp=3,Uh=4,Qp=5,tm=6,em=7;var Xd=300,Cr=301,Ir=302,pc=303,mc=304,Qa=306,Bs=1e3,Fs=1001,gc=1002,kn=1003,nm=1004;var Zo=1005;var oi=1006,wl=1007;var Os=1008;var Zi=1009,qd=1010,Yd=1011,xo=1012,Nh=1013,Hs=1014,Ci=1015,Do=1016,zh=1017,kh=1018,Pr=1020,$d=35902,Zd=1021,Jd=1022,ti=1023,Kd=1024,jd=1025,Er=1026,Lr=1027,Uo=1028,Fh=1029,Qd=1030,Oh=1031;var Bh=1033,Ta=33776,Aa=33777,Ra=33778,Ca=33779,xc=35840,yc=35841,_c=35842,vc=35843,bc=36196,Mc=37492,wc=37496,Sc=37808,Ec=37809,Tc=37810,Ac=37811,Rc=37812,Cc=37813,Ic=37814,Pc=37815,Lc=37816,Dc=37817,Uc=37818,Nc=37819,zc=37820,kc=37821,Ia=36492,Fc=36494,Oc=36495,tf=36283,Bc=36284,Hc=36285,Vc=36286;var Pa=2300,Gc=2301,Sl=2302,Du=2400,Uu=2401,Nu=2402;var im=3200,sm=3201;var Hh=0,rm=1,ls="",tn="srgb",Vr="srgb-linear",tl="linear",ke="srgb";var sr=7680;var zu=519,om=512,am=513,lm=514,ef=515,cm=516,hm=517,um=518,dm=519,Wc=35044;var ku="300 es",qi=2e3,La=2001,ms=class{addEventListener(t,e){this._listeners===void 0&&(this._listeners={});let n=this._listeners;n[t]===void 0&&(n[t]=[]),n[t].indexOf(e)===-1&&n[t].push(e)}hasEventListener(t,e){if(this._listeners===void 0)return!1;let n=this._listeners;return n[t]!==void 0&&n[t].indexOf(e)!==-1}removeEventListener(t,e){if(this._listeners===void 0)return;let s=this._listeners[t];if(s!==void 0){let r=s.indexOf(e);r!==-1&&s.splice(r,1)}}dispatchEvent(t){if(this._listeners===void 0)return;let n=this._listeners[t.type];if(n!==void 0){t.target=this;let s=n.slice(0);for(let r=0,o=s.length;r<o;r++)s[r].call(this,t);t.target=null}}},In=["00","01","02","03","04","05","06","07","08","09","0a","0b","0c","0d","0e","0f","10","11","12","13","14","15","16","17","18","19","1a","1b","1c","1d","1e","1f","20","21","22","23","24","25","26","27","28","29","2a","2b","2c","2d","2e","2f","30","31","32","33","34","35","36","37","38","39","3a","3b","3c","3d","3e","3f","40","41","42","43","44","45","46","47","48","49","4a","4b","4c","4d","4e","4f","50","51","52","53","54","55","56","57","58","59","5a","5b","5c","5d","5e","5f","60","61","62","63","64","65","66","67","68","69","6a","6b","6c","6d","6e","6f","70","71","72","73","74","75","76","77","78","79","7a","7b","7c","7d","7e","7f","80","81","82","83","84","85","86","87","88","89","8a","8b","8c","8d","8e","8f","90","91","92","93","94","95","96","97","98","99","9a","9b","9c","9d","9e","9f","a0","a1","a2","a3","a4","a5","a6","a7","a8","a9","aa","ab","ac","ad","ae","af","b0","b1","b2","b3","b4","b5","b6","b7","b8","b9","ba","bb","bc","bd","be","bf","c0","c1","c2","c3","c4","c5","c6","c7","c8","c9","ca","cb","cc","cd","ce","cf","d0","d1","d2","d3","d4","d5","d6","d7","d8","d9","da","db","dc","dd","de","df","e0","e1","e2","e3","e4","e5","e6","e7","e8","e9","ea","eb","ec","ed","ee","ef","f0","f1","f2","f3","f4","f5","f6","f7","f8","f9","fa","fb","fc","fd","fe","ff"];var El=Math.PI/180,Xc=180/Math.PI;function Yi(){let i=Math.random()*4294967295|0,t=Math.random()*4294967295|0,e=Math.random()*4294967295|0,n=Math.random()*4294967295|0;return(In[i&255]+In[i>>8&255]+In[i>>16&255]+In[i>>24&255]+"-"+In[t&255]+In[t>>8&255]+"-"+In[t>>16&15|64]+In[t>>24&255]+"-"+In[e&63|128]+In[e>>8&255]+"-"+In[e>>16&255]+In[e>>24&255]+In[n&255]+In[n>>8&255]+In[n>>16&255]+In[n>>24&255]).toLowerCase()}function vn(i,t,e){return Math.max(t,Math.min(e,i))}function fm(i,t){return(i%t+t)%t}function Tl(i,t,e){return(1-e)*i+e*t}function Ri(i,t){switch(t.constructor){case Float32Array:return i;case Uint32Array:return i/4294967295;case Uint16Array:return i/65535;case Uint8Array:return i/255;case Int32Array:return Math.max(i/2147483647,-1);case Int16Array:return Math.max(i/32767,-1);case Int8Array:return Math.max(i/127,-1);default:throw new Error("Invalid component type.")}}function Fe(i,t){switch(t.constructor){case Float32Array:return i;case Uint32Array:return Math.round(i*4294967295);case Uint16Array:return Math.round(i*65535);case Uint8Array:return Math.round(i*255);case Int32Array:return Math.round(i*2147483647);case Int16Array:return Math.round(i*32767);case Int8Array:return Math.round(i*127);default:throw new Error("Invalid component type.")}}var Q=class i{constructor(t=0,e=0){i.prototype.isVector2=!0,this.x=t,this.y=e}get width(){return this.x}set width(t){this.x=t}get height(){return this.y}set height(t){this.y=t}set(t,e){return this.x=t,this.y=e,this}setScalar(t){return this.x=t,this.y=t,this}setX(t){return this.x=t,this}setY(t){return this.y=t,this}setComponent(t,e){switch(t){case 0:this.x=e;break;case 1:this.y=e;break;default:throw new Error("index is out of range: "+t)}return this}getComponent(t){switch(t){case 0:return this.x;case 1:return this.y;default:throw new Error("index is out of range: "+t)}}clone(){return new this.constructor(this.x,this.y)}copy(t){return this.x=t.x,this.y=t.y,this}add(t){return this.x+=t.x,this.y+=t.y,this}addScalar(t){return this.x+=t,this.y+=t,this}addVectors(t,e){return this.x=t.x+e.x,this.y=t.y+e.y,this}addScaledVector(t,e){return this.x+=t.x*e,this.y+=t.y*e,this}sub(t){return this.x-=t.x,this.y-=t.y,this}subScalar(t){return this.x-=t,this.y-=t,this}subVectors(t,e){return this.x=t.x-e.x,this.y=t.y-e.y,this}multiply(t){return this.x*=t.x,this.y*=t.y,this}multiplyScalar(t){return this.x*=t,this.y*=t,this}divide(t){return this.x/=t.x,this.y/=t.y,this}divideScalar(t){return this.multiplyScalar(1/t)}applyMatrix3(t){let e=this.x,n=this.y,s=t.elements;return this.x=s[0]*e+s[3]*n+s[6],this.y=s[1]*e+s[4]*n+s[7],this}min(t){return this.x=Math.min(this.x,t.x),this.y=Math.min(this.y,t.y),this}max(t){return this.x=Math.max(this.x,t.x),this.y=Math.max(this.y,t.y),this}clamp(t,e){return this.x=Math.max(t.x,Math.min(e.x,this.x)),this.y=Math.max(t.y,Math.min(e.y,this.y)),this}clampScalar(t,e){return this.x=Math.max(t,Math.min(e,this.x)),this.y=Math.max(t,Math.min(e,this.y)),this}clampLength(t,e){let n=this.length();return this.divideScalar(n||1).multiplyScalar(Math.max(t,Math.min(e,n)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this}negate(){return this.x=-this.x,this.y=-this.y,this}dot(t){return this.x*t.x+this.y*t.y}cross(t){return this.x*t.y-this.y*t.x}lengthSq(){return this.x*this.x+this.y*this.y}length(){return Math.sqrt(this.x*this.x+this.y*this.y)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)}normalize(){return this.divideScalar(this.length()||1)}angle(){return Math.atan2(-this.y,-this.x)+Math.PI}angleTo(t){let e=Math.sqrt(this.lengthSq()*t.lengthSq());if(e===0)return Math.PI/2;let n=this.dot(t)/e;return Math.acos(vn(n,-1,1))}distanceTo(t){return Math.sqrt(this.distanceToSquared(t))}distanceToSquared(t){let e=this.x-t.x,n=this.y-t.y;return e*e+n*n}manhattanDistanceTo(t){return Math.abs(this.x-t.x)+Math.abs(this.y-t.y)}setLength(t){return this.normalize().multiplyScalar(t)}lerp(t,e){return this.x+=(t.x-this.x)*e,this.y+=(t.y-this.y)*e,this}lerpVectors(t,e,n){return this.x=t.x+(e.x-t.x)*n,this.y=t.y+(e.y-t.y)*n,this}equals(t){return t.x===this.x&&t.y===this.y}fromArray(t,e=0){return this.x=t[e],this.y=t[e+1],this}toArray(t=[],e=0){return t[e]=this.x,t[e+1]=this.y,t}fromBufferAttribute(t,e){return this.x=t.getX(e),this.y=t.getY(e),this}rotateAround(t,e){let n=Math.cos(e),s=Math.sin(e),r=this.x-t.x,o=this.y-t.y;return this.x=r*n-o*s+t.x,this.y=r*s+o*n+t.y,this}random(){return this.x=Math.random(),this.y=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y}},ue=class i{constructor(t,e,n,s,r,o,a,l,c){i.prototype.isMatrix3=!0,this.elements=[1,0,0,0,1,0,0,0,1],t!==void 0&&this.set(t,e,n,s,r,o,a,l,c)}set(t,e,n,s,r,o,a,l,c){let h=this.elements;return h[0]=t,h[1]=s,h[2]=a,h[3]=e,h[4]=r,h[5]=l,h[6]=n,h[7]=o,h[8]=c,this}identity(){return this.set(1,0,0,0,1,0,0,0,1),this}copy(t){let e=this.elements,n=t.elements;return e[0]=n[0],e[1]=n[1],e[2]=n[2],e[3]=n[3],e[4]=n[4],e[5]=n[5],e[6]=n[6],e[7]=n[7],e[8]=n[8],this}extractBasis(t,e,n){return t.setFromMatrix3Column(this,0),e.setFromMatrix3Column(this,1),n.setFromMatrix3Column(this,2),this}setFromMatrix4(t){let e=t.elements;return this.set(e[0],e[4],e[8],e[1],e[5],e[9],e[2],e[6],e[10]),this}multiply(t){return this.multiplyMatrices(this,t)}premultiply(t){return this.multiplyMatrices(t,this)}multiplyMatrices(t,e){let n=t.elements,s=e.elements,r=this.elements,o=n[0],a=n[3],l=n[6],c=n[1],h=n[4],u=n[7],d=n[2],f=n[5],g=n[8],x=s[0],m=s[3],p=s[6],v=s[1],b=s[4],_=s[7],N=s[2],T=s[5],C=s[8];return r[0]=o*x+a*v+l*N,r[3]=o*m+a*b+l*T,r[6]=o*p+a*_+l*C,r[1]=c*x+h*v+u*N,r[4]=c*m+h*b+u*T,r[7]=c*p+h*_+u*C,r[2]=d*x+f*v+g*N,r[5]=d*m+f*b+g*T,r[8]=d*p+f*_+g*C,this}multiplyScalar(t){let e=this.elements;return e[0]*=t,e[3]*=t,e[6]*=t,e[1]*=t,e[4]*=t,e[7]*=t,e[2]*=t,e[5]*=t,e[8]*=t,this}determinant(){let t=this.elements,e=t[0],n=t[1],s=t[2],r=t[3],o=t[4],a=t[5],l=t[6],c=t[7],h=t[8];return e*o*h-e*a*c-n*r*h+n*a*l+s*r*c-s*o*l}invert(){let t=this.elements,e=t[0],n=t[1],s=t[2],r=t[3],o=t[4],a=t[5],l=t[6],c=t[7],h=t[8],u=h*o-a*c,d=a*l-h*r,f=c*r-o*l,g=e*u+n*d+s*f;if(g===0)return this.set(0,0,0,0,0,0,0,0,0);let x=1/g;return t[0]=u*x,t[1]=(s*c-h*n)*x,t[2]=(a*n-s*o)*x,t[3]=d*x,t[4]=(h*e-s*l)*x,t[5]=(s*r-a*e)*x,t[6]=f*x,t[7]=(n*l-c*e)*x,t[8]=(o*e-n*r)*x,this}transpose(){let t,e=this.elements;return t=e[1],e[1]=e[3],e[3]=t,t=e[2],e[2]=e[6],e[6]=t,t=e[5],e[5]=e[7],e[7]=t,this}getNormalMatrix(t){return this.setFromMatrix4(t).invert().transpose()}transposeIntoArray(t){let e=this.elements;return t[0]=e[0],t[1]=e[3],t[2]=e[6],t[3]=e[1],t[4]=e[4],t[5]=e[7],t[6]=e[2],t[7]=e[5],t[8]=e[8],this}setUvTransform(t,e,n,s,r,o,a){let l=Math.cos(r),c=Math.sin(r);return this.set(n*l,n*c,-n*(l*o+c*a)+o+t,-s*c,s*l,-s*(-c*o+l*a)+a+e,0,0,1),this}scale(t,e){return this.premultiply(Al.makeScale(t,e)),this}rotate(t){return this.premultiply(Al.makeRotation(-t)),this}translate(t,e){return this.premultiply(Al.makeTranslation(t,e)),this}makeTranslation(t,e){return t.isVector2?this.set(1,0,t.x,0,1,t.y,0,0,1):this.set(1,0,t,0,1,e,0,0,1),this}makeRotation(t){let e=Math.cos(t),n=Math.sin(t);return this.set(e,-n,0,n,e,0,0,0,1),this}makeScale(t,e){return this.set(t,0,0,0,e,0,0,0,1),this}equals(t){let e=this.elements,n=t.elements;for(let s=0;s<9;s++)if(e[s]!==n[s])return!1;return!0}fromArray(t,e=0){for(let n=0;n<9;n++)this.elements[n]=t[n+e];return this}toArray(t=[],e=0){let n=this.elements;return t[e]=n[0],t[e+1]=n[1],t[e+2]=n[2],t[e+3]=n[3],t[e+4]=n[4],t[e+5]=n[5],t[e+6]=n[6],t[e+7]=n[7],t[e+8]=n[8],t}clone(){return new this.constructor().fromArray(this.elements)}},Al=new ue;function nf(i){for(let t=i.length-1;t>=0;--t)if(i[t]>=65535)return!0;return!1}function yo(i){return document.createElementNS("http://www.w3.org/1999/xhtml",i)}function pm(){let i=yo("canvas");return i.style.display="block",i}var Fu={};function uo(i){i in Fu||(Fu[i]=!0,console.warn(i))}function mm(i,t,e){return new Promise(function(n,s){function r(){switch(i.clientWaitSync(t,i.SYNC_FLUSH_COMMANDS_BIT,0)){case i.WAIT_FAILED:s();break;case i.TIMEOUT_EXPIRED:setTimeout(r,e);break;default:n()}}setTimeout(r,e)})}function gm(i){let t=i.elements;t[2]=.5*t[2]+.5*t[3],t[6]=.5*t[6]+.5*t[7],t[10]=.5*t[10]+.5*t[11],t[14]=.5*t[14]+.5*t[15]}function xm(i){let t=i.elements;t[11]===-1?(t[10]=-t[10]-1,t[14]=-t[14]):(t[10]=-t[10],t[14]=-t[14]+1)}var be={enabled:!0,workingColorSpace:Vr,spaces:{},convert:function(i,t,e){return this.enabled===!1||t===e||!t||!e||(this.spaces[t].transfer===ke&&(i.r=$i(i.r),i.g=$i(i.g),i.b=$i(i.b)),this.spaces[t].primaries!==this.spaces[e].primaries&&(i.applyMatrix3(this.spaces[t].toXYZ),i.applyMatrix3(this.spaces[e].fromXYZ)),this.spaces[e].transfer===ke&&(i.r=Tr(i.r),i.g=Tr(i.g),i.b=Tr(i.b))),i},fromWorkingColorSpace:function(i,t){return this.convert(i,this.workingColorSpace,t)},toWorkingColorSpace:function(i,t){return this.convert(i,t,this.workingColorSpace)},getPrimaries:function(i){return this.spaces[i].primaries},getTransfer:function(i){return i===ls?tl:this.spaces[i].transfer},getLuminanceCoefficients:function(i,t=this.workingColorSpace){return i.fromArray(this.spaces[t].luminanceCoefficients)},define:function(i){Object.assign(this.spaces,i)},_getMatrix:function(i,t,e){return i.copy(this.spaces[t].toXYZ).multiply(this.spaces[e].fromXYZ)},_getDrawingBufferColorSpace:function(i){return this.spaces[i].outputColorSpaceConfig.drawingBufferColorSpace},_getUnpackColorSpace:function(i=this.workingColorSpace){return this.spaces[i].workingColorSpaceConfig.unpackColorSpace}};function $i(i){return i<.04045?i*.0773993808:Math.pow(i*.9478672986+.0521327014,2.4)}function Tr(i){return i<.0031308?i*12.92:1.055*Math.pow(i,.41666)-.055}var Ou=[.64,.33,.3,.6,.15,.06],Bu=[.2126,.7152,.0722],Hu=[.3127,.329],Vu=new ue().set(.4123908,.3575843,.1804808,.212639,.7151687,.0721923,.0193308,.1191948,.9505322),Gu=new ue().set(3.2409699,-1.5373832,-.4986108,-.9692436,1.8759675,.0415551,.0556301,-.203977,1.0569715);be.define({[Vr]:{primaries:Ou,whitePoint:Hu,transfer:tl,toXYZ:Vu,fromXYZ:Gu,luminanceCoefficients:Bu,workingColorSpaceConfig:{unpackColorSpace:tn},outputColorSpaceConfig:{drawingBufferColorSpace:tn}},[tn]:{primaries:Ou,whitePoint:Hu,transfer:ke,toXYZ:Vu,fromXYZ:Gu,luminanceCoefficients:Bu,outputColorSpaceConfig:{drawingBufferColorSpace:tn}}});var rr,qc=class{static getDataURL(t){if(/^data:/i.test(t.src)||typeof HTMLCanvasElement>"u")return t.src;let e;if(t instanceof HTMLCanvasElement)e=t;else{rr===void 0&&(rr=yo("canvas")),rr.width=t.width,rr.height=t.height;let n=rr.getContext("2d");t instanceof ImageData?n.putImageData(t,0,0):n.drawImage(t,0,0,t.width,t.height),e=rr}return e.width>2048||e.height>2048?(console.warn("THREE.ImageUtils.getDataURL: Image converted to jpg for performance reasons",t),e.toDataURL("image/jpeg",.6)):e.toDataURL("image/png")}static sRGBToLinear(t){if(typeof HTMLImageElement<"u"&&t instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&t instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&t instanceof ImageBitmap){let e=yo("canvas");e.width=t.width,e.height=t.height;let n=e.getContext("2d");n.drawImage(t,0,0,t.width,t.height);let s=n.getImageData(0,0,t.width,t.height),r=s.data;for(let o=0;o<r.length;o++)r[o]=$i(r[o]/255)*255;return n.putImageData(s,0,0),e}else if(t.data){let e=t.data.slice(0);for(let n=0;n<e.length;n++)e instanceof Uint8Array||e instanceof Uint8ClampedArray?e[n]=Math.floor($i(e[n]/255)*255):e[n]=$i(e[n]);return{data:e,width:t.width,height:t.height}}else return console.warn("THREE.ImageUtils.sRGBToLinear(): Unsupported image type. No color space conversion applied."),t}},ym=0,Da=class{constructor(t=null){this.isSource=!0,Object.defineProperty(this,"id",{value:ym++}),this.uuid=Yi(),this.data=t,this.dataReady=!0,this.version=0}set needsUpdate(t){t===!0&&this.version++}toJSON(t){let e=t===void 0||typeof t=="string";if(!e&&t.images[this.uuid]!==void 0)return t.images[this.uuid];let n={uuid:this.uuid,url:""},s=this.data;if(s!==null){let r;if(Array.isArray(s)){r=[];for(let o=0,a=s.length;o<a;o++)s[o].isDataTexture?r.push(Rl(s[o].image)):r.push(Rl(s[o]))}else r=Rl(s);n.url=r}return e||(t.images[this.uuid]=n),n}};function Rl(i){return typeof HTMLImageElement<"u"&&i instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&i instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&i instanceof ImageBitmap?qc.getDataURL(i):i.data?{data:Array.from(i.data),width:i.width,height:i.height,type:i.data.constructor.name}:(console.warn("THREE.Texture: Unable to serialize Texture."),{})}var _m=0,Fn=class i extends ms{constructor(t=i.DEFAULT_IMAGE,e=i.DEFAULT_MAPPING,n=Fs,s=Fs,r=oi,o=Os,a=ti,l=Zi,c=i.DEFAULT_ANISOTROPY,h=ls){super(),this.isTexture=!0,Object.defineProperty(this,"id",{value:_m++}),this.uuid=Yi(),this.name="",this.source=new Da(t),this.mipmaps=[],this.mapping=e,this.channel=0,this.wrapS=n,this.wrapT=s,this.magFilter=r,this.minFilter=o,this.anisotropy=c,this.format=a,this.internalFormat=null,this.type=l,this.offset=new Q(0,0),this.repeat=new Q(1,1),this.center=new Q(0,0),this.rotation=0,this.matrixAutoUpdate=!0,this.matrix=new ue,this.generateMipmaps=!0,this.premultiplyAlpha=!1,this.flipY=!0,this.unpackAlignment=4,this.colorSpace=h,this.userData={},this.version=0,this.onUpdate=null,this.isRenderTargetTexture=!1,this.pmremVersion=0}get image(){return this.source.data}set image(t=null){this.source.data=t}updateMatrix(){this.matrix.setUvTransform(this.offset.x,this.offset.y,this.repeat.x,this.repeat.y,this.rotation,this.center.x,this.center.y)}clone(){return new this.constructor().copy(this)}copy(t){return this.name=t.name,this.source=t.source,this.mipmaps=t.mipmaps.slice(0),this.mapping=t.mapping,this.channel=t.channel,this.wrapS=t.wrapS,this.wrapT=t.wrapT,this.magFilter=t.magFilter,this.minFilter=t.minFilter,this.anisotropy=t.anisotropy,this.format=t.format,this.internalFormat=t.internalFormat,this.type=t.type,this.offset.copy(t.offset),this.repeat.copy(t.repeat),this.center.copy(t.center),this.rotation=t.rotation,this.matrixAutoUpdate=t.matrixAutoUpdate,this.matrix.copy(t.matrix),this.generateMipmaps=t.generateMipmaps,this.premultiplyAlpha=t.premultiplyAlpha,this.flipY=t.flipY,this.unpackAlignment=t.unpackAlignment,this.colorSpace=t.colorSpace,this.userData=JSON.parse(JSON.stringify(t.userData)),this.needsUpdate=!0,this}toJSON(t){let e=t===void 0||typeof t=="string";if(!e&&t.textures[this.uuid]!==void 0)return t.textures[this.uuid];let n={metadata:{version:4.6,type:"Texture",generator:"Texture.toJSON"},uuid:this.uuid,name:this.name,image:this.source.toJSON(t).uuid,mapping:this.mapping,channel:this.channel,repeat:[this.repeat.x,this.repeat.y],offset:[this.offset.x,this.offset.y],center:[this.center.x,this.center.y],rotation:this.rotation,wrap:[this.wrapS,this.wrapT],format:this.format,internalFormat:this.internalFormat,type:this.type,colorSpace:this.colorSpace,minFilter:this.minFilter,magFilter:this.magFilter,anisotropy:this.anisotropy,flipY:this.flipY,generateMipmaps:this.generateMipmaps,premultiplyAlpha:this.premultiplyAlpha,unpackAlignment:this.unpackAlignment};return Object.keys(this.userData).length>0&&(n.userData=this.userData),e||(t.textures[this.uuid]=n),n}dispose(){this.dispatchEvent({type:"dispose"})}transformUv(t){if(this.mapping!==Xd)return t;if(t.applyMatrix3(this.matrix),t.x<0||t.x>1)switch(this.wrapS){case Bs:t.x=t.x-Math.floor(t.x);break;case Fs:t.x=t.x<0?0:1;break;case gc:Math.abs(Math.floor(t.x)%2)===1?t.x=Math.ceil(t.x)-t.x:t.x=t.x-Math.floor(t.x);break}if(t.y<0||t.y>1)switch(this.wrapT){case Bs:t.y=t.y-Math.floor(t.y);break;case Fs:t.y=t.y<0?0:1;break;case gc:Math.abs(Math.floor(t.y)%2)===1?t.y=Math.ceil(t.y)-t.y:t.y=t.y-Math.floor(t.y);break}return this.flipY&&(t.y=1-t.y),t}set needsUpdate(t){t===!0&&(this.version++,this.source.needsUpdate=!0)}set needsPMREMUpdate(t){t===!0&&this.pmremVersion++}};Fn.DEFAULT_IMAGE=null;Fn.DEFAULT_MAPPING=Xd;Fn.DEFAULT_ANISOTROPY=1;var Le=class i{constructor(t=0,e=0,n=0,s=1){i.prototype.isVector4=!0,this.x=t,this.y=e,this.z=n,this.w=s}get width(){return this.z}set width(t){this.z=t}get height(){return this.w}set height(t){this.w=t}set(t,e,n,s){return this.x=t,this.y=e,this.z=n,this.w=s,this}setScalar(t){return this.x=t,this.y=t,this.z=t,this.w=t,this}setX(t){return this.x=t,this}setY(t){return this.y=t,this}setZ(t){return this.z=t,this}setW(t){return this.w=t,this}setComponent(t,e){switch(t){case 0:this.x=e;break;case 1:this.y=e;break;case 2:this.z=e;break;case 3:this.w=e;break;default:throw new Error("index is out of range: "+t)}return this}getComponent(t){switch(t){case 0:return this.x;case 1:return this.y;case 2:return this.z;case 3:return this.w;default:throw new Error("index is out of range: "+t)}}clone(){return new this.constructor(this.x,this.y,this.z,this.w)}copy(t){return this.x=t.x,this.y=t.y,this.z=t.z,this.w=t.w!==void 0?t.w:1,this}add(t){return this.x+=t.x,this.y+=t.y,this.z+=t.z,this.w+=t.w,this}addScalar(t){return this.x+=t,this.y+=t,this.z+=t,this.w+=t,this}addVectors(t,e){return this.x=t.x+e.x,this.y=t.y+e.y,this.z=t.z+e.z,this.w=t.w+e.w,this}addScaledVector(t,e){return this.x+=t.x*e,this.y+=t.y*e,this.z+=t.z*e,this.w+=t.w*e,this}sub(t){return this.x-=t.x,this.y-=t.y,this.z-=t.z,this.w-=t.w,this}subScalar(t){return this.x-=t,this.y-=t,this.z-=t,this.w-=t,this}subVectors(t,e){return this.x=t.x-e.x,this.y=t.y-e.y,this.z=t.z-e.z,this.w=t.w-e.w,this}multiply(t){return this.x*=t.x,this.y*=t.y,this.z*=t.z,this.w*=t.w,this}multiplyScalar(t){return this.x*=t,this.y*=t,this.z*=t,this.w*=t,this}applyMatrix4(t){let e=this.x,n=this.y,s=this.z,r=this.w,o=t.elements;return this.x=o[0]*e+o[4]*n+o[8]*s+o[12]*r,this.y=o[1]*e+o[5]*n+o[9]*s+o[13]*r,this.z=o[2]*e+o[6]*n+o[10]*s+o[14]*r,this.w=o[3]*e+o[7]*n+o[11]*s+o[15]*r,this}divide(t){return this.x/=t.x,this.y/=t.y,this.z/=t.z,this.w/=t.w,this}divideScalar(t){return this.multiplyScalar(1/t)}setAxisAngleFromQuaternion(t){this.w=2*Math.acos(t.w);let e=Math.sqrt(1-t.w*t.w);return e<1e-4?(this.x=1,this.y=0,this.z=0):(this.x=t.x/e,this.y=t.y/e,this.z=t.z/e),this}setAxisAngleFromRotationMatrix(t){let e,n,s,r,l=t.elements,c=l[0],h=l[4],u=l[8],d=l[1],f=l[5],g=l[9],x=l[2],m=l[6],p=l[10];if(Math.abs(h-d)<.01&&Math.abs(u-x)<.01&&Math.abs(g-m)<.01){if(Math.abs(h+d)<.1&&Math.abs(u+x)<.1&&Math.abs(g+m)<.1&&Math.abs(c+f+p-3)<.1)return this.set(1,0,0,0),this;e=Math.PI;let b=(c+1)/2,_=(f+1)/2,N=(p+1)/2,T=(h+d)/4,C=(u+x)/4,P=(g+m)/4;return b>_&&b>N?b<.01?(n=0,s=.707106781,r=.707106781):(n=Math.sqrt(b),s=T/n,r=C/n):_>N?_<.01?(n=.707106781,s=0,r=.707106781):(s=Math.sqrt(_),n=T/s,r=P/s):N<.01?(n=.707106781,s=.707106781,r=0):(r=Math.sqrt(N),n=C/r,s=P/r),this.set(n,s,r,e),this}let v=Math.sqrt((m-g)*(m-g)+(u-x)*(u-x)+(d-h)*(d-h));return Math.abs(v)<.001&&(v=1),this.x=(m-g)/v,this.y=(u-x)/v,this.z=(d-h)/v,this.w=Math.acos((c+f+p-1)/2),this}setFromMatrixPosition(t){let e=t.elements;return this.x=e[12],this.y=e[13],this.z=e[14],this.w=e[15],this}min(t){return this.x=Math.min(this.x,t.x),this.y=Math.min(this.y,t.y),this.z=Math.min(this.z,t.z),this.w=Math.min(this.w,t.w),this}max(t){return this.x=Math.max(this.x,t.x),this.y=Math.max(this.y,t.y),this.z=Math.max(this.z,t.z),this.w=Math.max(this.w,t.w),this}clamp(t,e){return this.x=Math.max(t.x,Math.min(e.x,this.x)),this.y=Math.max(t.y,Math.min(e.y,this.y)),this.z=Math.max(t.z,Math.min(e.z,this.z)),this.w=Math.max(t.w,Math.min(e.w,this.w)),this}clampScalar(t,e){return this.x=Math.max(t,Math.min(e,this.x)),this.y=Math.max(t,Math.min(e,this.y)),this.z=Math.max(t,Math.min(e,this.z)),this.w=Math.max(t,Math.min(e,this.w)),this}clampLength(t,e){let n=this.length();return this.divideScalar(n||1).multiplyScalar(Math.max(t,Math.min(e,n)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this.w=Math.floor(this.w),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this.w=Math.ceil(this.w),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this.w=Math.round(this.w),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this.w=Math.trunc(this.w),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this.w=-this.w,this}dot(t){return this.x*t.x+this.y*t.y+this.z*t.z+this.w*t.w}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)+Math.abs(this.w)}normalize(){return this.divideScalar(this.length()||1)}setLength(t){return this.normalize().multiplyScalar(t)}lerp(t,e){return this.x+=(t.x-this.x)*e,this.y+=(t.y-this.y)*e,this.z+=(t.z-this.z)*e,this.w+=(t.w-this.w)*e,this}lerpVectors(t,e,n){return this.x=t.x+(e.x-t.x)*n,this.y=t.y+(e.y-t.y)*n,this.z=t.z+(e.z-t.z)*n,this.w=t.w+(e.w-t.w)*n,this}equals(t){return t.x===this.x&&t.y===this.y&&t.z===this.z&&t.w===this.w}fromArray(t,e=0){return this.x=t[e],this.y=t[e+1],this.z=t[e+2],this.w=t[e+3],this}toArray(t=[],e=0){return t[e]=this.x,t[e+1]=this.y,t[e+2]=this.z,t[e+3]=this.w,t}fromBufferAttribute(t,e){return this.x=t.getX(e),this.y=t.getY(e),this.z=t.getZ(e),this.w=t.getW(e),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this.w=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z,yield this.w}},Yc=class extends ms{constructor(t=1,e=1,n={}){super(),this.isRenderTarget=!0,this.width=t,this.height=e,this.depth=1,this.scissor=new Le(0,0,t,e),this.scissorTest=!1,this.viewport=new Le(0,0,t,e);let s={width:t,height:e,depth:1};n=Object.assign({generateMipmaps:!1,internalFormat:null,minFilter:oi,depthBuffer:!0,stencilBuffer:!1,resolveDepthBuffer:!0,resolveStencilBuffer:!0,depthTexture:null,samples:0,count:1},n);let r=new Fn(s,n.mapping,n.wrapS,n.wrapT,n.magFilter,n.minFilter,n.format,n.type,n.anisotropy,n.colorSpace);r.flipY=!1,r.generateMipmaps=n.generateMipmaps,r.internalFormat=n.internalFormat,this.textures=[];let o=n.count;for(let a=0;a<o;a++)this.textures[a]=r.clone(),this.textures[a].isRenderTargetTexture=!0;this.depthBuffer=n.depthBuffer,this.stencilBuffer=n.stencilBuffer,this.resolveDepthBuffer=n.resolveDepthBuffer,this.resolveStencilBuffer=n.resolveStencilBuffer,this.depthTexture=n.depthTexture,this.samples=n.samples}get texture(){return this.textures[0]}set texture(t){this.textures[0]=t}setSize(t,e,n=1){if(this.width!==t||this.height!==e||this.depth!==n){this.width=t,this.height=e,this.depth=n;for(let s=0,r=this.textures.length;s<r;s++)this.textures[s].image.width=t,this.textures[s].image.height=e,this.textures[s].image.depth=n;this.dispose()}this.viewport.set(0,0,t,e),this.scissor.set(0,0,t,e)}clone(){return new this.constructor().copy(this)}copy(t){this.width=t.width,this.height=t.height,this.depth=t.depth,this.scissor.copy(t.scissor),this.scissorTest=t.scissorTest,this.viewport.copy(t.viewport),this.textures.length=0;for(let n=0,s=t.textures.length;n<s;n++)this.textures[n]=t.textures[n].clone(),this.textures[n].isRenderTargetTexture=!0;let e=Object.assign({},t.texture.image);return this.texture.source=new Da(e),this.depthBuffer=t.depthBuffer,this.stencilBuffer=t.stencilBuffer,this.resolveDepthBuffer=t.resolveDepthBuffer,this.resolveStencilBuffer=t.resolveStencilBuffer,t.depthTexture!==null&&(this.depthTexture=t.depthTexture.clone()),this.samples=t.samples,this}dispose(){this.dispatchEvent({type:"dispose"})}},Ji=class extends Yc{constructor(t=1,e=1,n={}){super(t,e,n),this.isWebGLRenderTarget=!0}},Ua=class extends Fn{constructor(t=null,e=1,n=1,s=1){super(null),this.isDataArrayTexture=!0,this.image={data:t,width:e,height:n,depth:s},this.magFilter=kn,this.minFilter=kn,this.wrapR=Fs,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1,this.layerUpdates=new Set}addLayerUpdate(t){this.layerUpdates.add(t)}clearLayerUpdates(){this.layerUpdates.clear()}};var $c=class extends Fn{constructor(t=null,e=1,n=1,s=1){super(null),this.isData3DTexture=!0,this.image={data:t,width:e,height:n,depth:s},this.magFilter=kn,this.minFilter=kn,this.wrapR=Fs,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}};var Mn=class{constructor(t=0,e=0,n=0,s=1){this.isQuaternion=!0,this._x=t,this._y=e,this._z=n,this._w=s}static slerpFlat(t,e,n,s,r,o,a){let l=n[s+0],c=n[s+1],h=n[s+2],u=n[s+3],d=r[o+0],f=r[o+1],g=r[o+2],x=r[o+3];if(a===0){t[e+0]=l,t[e+1]=c,t[e+2]=h,t[e+3]=u;return}if(a===1){t[e+0]=d,t[e+1]=f,t[e+2]=g,t[e+3]=x;return}if(u!==x||l!==d||c!==f||h!==g){let m=1-a,p=l*d+c*f+h*g+u*x,v=p>=0?1:-1,b=1-p*p;if(b>Number.EPSILON){let N=Math.sqrt(b),T=Math.atan2(N,p*v);m=Math.sin(m*T)/N,a=Math.sin(a*T)/N}let _=a*v;if(l=l*m+d*_,c=c*m+f*_,h=h*m+g*_,u=u*m+x*_,m===1-a){let N=1/Math.sqrt(l*l+c*c+h*h+u*u);l*=N,c*=N,h*=N,u*=N}}t[e]=l,t[e+1]=c,t[e+2]=h,t[e+3]=u}static multiplyQuaternionsFlat(t,e,n,s,r,o){let a=n[s],l=n[s+1],c=n[s+2],h=n[s+3],u=r[o],d=r[o+1],f=r[o+2],g=r[o+3];return t[e]=a*g+h*u+l*f-c*d,t[e+1]=l*g+h*d+c*u-a*f,t[e+2]=c*g+h*f+a*d-l*u,t[e+3]=h*g-a*u-l*d-c*f,t}get x(){return this._x}set x(t){this._x=t,this._onChangeCallback()}get y(){return this._y}set y(t){this._y=t,this._onChangeCallback()}get z(){return this._z}set z(t){this._z=t,this._onChangeCallback()}get w(){return this._w}set w(t){this._w=t,this._onChangeCallback()}set(t,e,n,s){return this._x=t,this._y=e,this._z=n,this._w=s,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._w)}copy(t){return this._x=t.x,this._y=t.y,this._z=t.z,this._w=t.w,this._onChangeCallback(),this}setFromEuler(t,e=!0){let n=t._x,s=t._y,r=t._z,o=t._order,a=Math.cos,l=Math.sin,c=a(n/2),h=a(s/2),u=a(r/2),d=l(n/2),f=l(s/2),g=l(r/2);switch(o){case"XYZ":this._x=d*h*u+c*f*g,this._y=c*f*u-d*h*g,this._z=c*h*g+d*f*u,this._w=c*h*u-d*f*g;break;case"YXZ":this._x=d*h*u+c*f*g,this._y=c*f*u-d*h*g,this._z=c*h*g-d*f*u,this._w=c*h*u+d*f*g;break;case"ZXY":this._x=d*h*u-c*f*g,this._y=c*f*u+d*h*g,this._z=c*h*g+d*f*u,this._w=c*h*u-d*f*g;break;case"ZYX":this._x=d*h*u-c*f*g,this._y=c*f*u+d*h*g,this._z=c*h*g-d*f*u,this._w=c*h*u+d*f*g;break;case"YZX":this._x=d*h*u+c*f*g,this._y=c*f*u+d*h*g,this._z=c*h*g-d*f*u,this._w=c*h*u-d*f*g;break;case"XZY":this._x=d*h*u-c*f*g,this._y=c*f*u-d*h*g,this._z=c*h*g+d*f*u,this._w=c*h*u+d*f*g;break;default:console.warn("THREE.Quaternion: .setFromEuler() encountered an unknown order: "+o)}return e===!0&&this._onChangeCallback(),this}setFromAxisAngle(t,e){let n=e/2,s=Math.sin(n);return this._x=t.x*s,this._y=t.y*s,this._z=t.z*s,this._w=Math.cos(n),this._onChangeCallback(),this}setFromRotationMatrix(t){let e=t.elements,n=e[0],s=e[4],r=e[8],o=e[1],a=e[5],l=e[9],c=e[2],h=e[6],u=e[10],d=n+a+u;if(d>0){let f=.5/Math.sqrt(d+1);this._w=.25/f,this._x=(h-l)*f,this._y=(r-c)*f,this._z=(o-s)*f}else if(n>a&&n>u){let f=2*Math.sqrt(1+n-a-u);this._w=(h-l)/f,this._x=.25*f,this._y=(s+o)/f,this._z=(r+c)/f}else if(a>u){let f=2*Math.sqrt(1+a-n-u);this._w=(r-c)/f,this._x=(s+o)/f,this._y=.25*f,this._z=(l+h)/f}else{let f=2*Math.sqrt(1+u-n-a);this._w=(o-s)/f,this._x=(r+c)/f,this._y=(l+h)/f,this._z=.25*f}return this._onChangeCallback(),this}setFromUnitVectors(t,e){let n=t.dot(e)+1;return n<Number.EPSILON?(n=0,Math.abs(t.x)>Math.abs(t.z)?(this._x=-t.y,this._y=t.x,this._z=0,this._w=n):(this._x=0,this._y=-t.z,this._z=t.y,this._w=n)):(this._x=t.y*e.z-t.z*e.y,this._y=t.z*e.x-t.x*e.z,this._z=t.x*e.y-t.y*e.x,this._w=n),this.normalize()}angleTo(t){return 2*Math.acos(Math.abs(vn(this.dot(t),-1,1)))}rotateTowards(t,e){let n=this.angleTo(t);if(n===0)return this;let s=Math.min(1,e/n);return this.slerp(t,s),this}identity(){return this.set(0,0,0,1)}invert(){return this.conjugate()}conjugate(){return this._x*=-1,this._y*=-1,this._z*=-1,this._onChangeCallback(),this}dot(t){return this._x*t._x+this._y*t._y+this._z*t._z+this._w*t._w}lengthSq(){return this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w}length(){return Math.sqrt(this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w)}normalize(){let t=this.length();return t===0?(this._x=0,this._y=0,this._z=0,this._w=1):(t=1/t,this._x=this._x*t,this._y=this._y*t,this._z=this._z*t,this._w=this._w*t),this._onChangeCallback(),this}multiply(t){return this.multiplyQuaternions(this,t)}premultiply(t){return this.multiplyQuaternions(t,this)}multiplyQuaternions(t,e){let n=t._x,s=t._y,r=t._z,o=t._w,a=e._x,l=e._y,c=e._z,h=e._w;return this._x=n*h+o*a+s*c-r*l,this._y=s*h+o*l+r*a-n*c,this._z=r*h+o*c+n*l-s*a,this._w=o*h-n*a-s*l-r*c,this._onChangeCallback(),this}slerp(t,e){if(e===0)return this;if(e===1)return this.copy(t);let n=this._x,s=this._y,r=this._z,o=this._w,a=o*t._w+n*t._x+s*t._y+r*t._z;if(a<0?(this._w=-t._w,this._x=-t._x,this._y=-t._y,this._z=-t._z,a=-a):this.copy(t),a>=1)return this._w=o,this._x=n,this._y=s,this._z=r,this;let l=1-a*a;if(l<=Number.EPSILON){let f=1-e;return this._w=f*o+e*this._w,this._x=f*n+e*this._x,this._y=f*s+e*this._y,this._z=f*r+e*this._z,this.normalize(),this}let c=Math.sqrt(l),h=Math.atan2(c,a),u=Math.sin((1-e)*h)/c,d=Math.sin(e*h)/c;return this._w=o*u+this._w*d,this._x=n*u+this._x*d,this._y=s*u+this._y*d,this._z=r*u+this._z*d,this._onChangeCallback(),this}slerpQuaternions(t,e,n){return this.copy(t).slerp(e,n)}random(){let t=2*Math.PI*Math.random(),e=2*Math.PI*Math.random(),n=Math.random(),s=Math.sqrt(1-n),r=Math.sqrt(n);return this.set(s*Math.sin(t),s*Math.cos(t),r*Math.sin(e),r*Math.cos(e))}equals(t){return t._x===this._x&&t._y===this._y&&t._z===this._z&&t._w===this._w}fromArray(t,e=0){return this._x=t[e],this._y=t[e+1],this._z=t[e+2],this._w=t[e+3],this._onChangeCallback(),this}toArray(t=[],e=0){return t[e]=this._x,t[e+1]=this._y,t[e+2]=this._z,t[e+3]=this._w,t}fromBufferAttribute(t,e){return this._x=t.getX(e),this._y=t.getY(e),this._z=t.getZ(e),this._w=t.getW(e),this._onChangeCallback(),this}toJSON(){return this.toArray()}_onChange(t){return this._onChangeCallback=t,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._w}},L=class i{constructor(t=0,e=0,n=0){i.prototype.isVector3=!0,this.x=t,this.y=e,this.z=n}set(t,e,n){return n===void 0&&(n=this.z),this.x=t,this.y=e,this.z=n,this}setScalar(t){return this.x=t,this.y=t,this.z=t,this}setX(t){return this.x=t,this}setY(t){return this.y=t,this}setZ(t){return this.z=t,this}setComponent(t,e){switch(t){case 0:this.x=e;break;case 1:this.y=e;break;case 2:this.z=e;break;default:throw new Error("index is out of range: "+t)}return this}getComponent(t){switch(t){case 0:return this.x;case 1:return this.y;case 2:return this.z;default:throw new Error("index is out of range: "+t)}}clone(){return new this.constructor(this.x,this.y,this.z)}copy(t){return this.x=t.x,this.y=t.y,this.z=t.z,this}add(t){return this.x+=t.x,this.y+=t.y,this.z+=t.z,this}addScalar(t){return this.x+=t,this.y+=t,this.z+=t,this}addVectors(t,e){return this.x=t.x+e.x,this.y=t.y+e.y,this.z=t.z+e.z,this}addScaledVector(t,e){return this.x+=t.x*e,this.y+=t.y*e,this.z+=t.z*e,this}sub(t){return this.x-=t.x,this.y-=t.y,this.z-=t.z,this}subScalar(t){return this.x-=t,this.y-=t,this.z-=t,this}subVectors(t,e){return this.x=t.x-e.x,this.y=t.y-e.y,this.z=t.z-e.z,this}multiply(t){return this.x*=t.x,this.y*=t.y,this.z*=t.z,this}multiplyScalar(t){return this.x*=t,this.y*=t,this.z*=t,this}multiplyVectors(t,e){return this.x=t.x*e.x,this.y=t.y*e.y,this.z=t.z*e.z,this}applyEuler(t){return this.applyQuaternion(Wu.setFromEuler(t))}applyAxisAngle(t,e){return this.applyQuaternion(Wu.setFromAxisAngle(t,e))}applyMatrix3(t){let e=this.x,n=this.y,s=this.z,r=t.elements;return this.x=r[0]*e+r[3]*n+r[6]*s,this.y=r[1]*e+r[4]*n+r[7]*s,this.z=r[2]*e+r[5]*n+r[8]*s,this}applyNormalMatrix(t){return this.applyMatrix3(t).normalize()}applyMatrix4(t){let e=this.x,n=this.y,s=this.z,r=t.elements,o=1/(r[3]*e+r[7]*n+r[11]*s+r[15]);return this.x=(r[0]*e+r[4]*n+r[8]*s+r[12])*o,this.y=(r[1]*e+r[5]*n+r[9]*s+r[13])*o,this.z=(r[2]*e+r[6]*n+r[10]*s+r[14])*o,this}applyQuaternion(t){let e=this.x,n=this.y,s=this.z,r=t.x,o=t.y,a=t.z,l=t.w,c=2*(o*s-a*n),h=2*(a*e-r*s),u=2*(r*n-o*e);return this.x=e+l*c+o*u-a*h,this.y=n+l*h+a*c-r*u,this.z=s+l*u+r*h-o*c,this}project(t){return this.applyMatrix4(t.matrixWorldInverse).applyMatrix4(t.projectionMatrix)}unproject(t){return this.applyMatrix4(t.projectionMatrixInverse).applyMatrix4(t.matrixWorld)}transformDirection(t){let e=this.x,n=this.y,s=this.z,r=t.elements;return this.x=r[0]*e+r[4]*n+r[8]*s,this.y=r[1]*e+r[5]*n+r[9]*s,this.z=r[2]*e+r[6]*n+r[10]*s,this.normalize()}divide(t){return this.x/=t.x,this.y/=t.y,this.z/=t.z,this}divideScalar(t){return this.multiplyScalar(1/t)}min(t){return this.x=Math.min(this.x,t.x),this.y=Math.min(this.y,t.y),this.z=Math.min(this.z,t.z),this}max(t){return this.x=Math.max(this.x,t.x),this.y=Math.max(this.y,t.y),this.z=Math.max(this.z,t.z),this}clamp(t,e){return this.x=Math.max(t.x,Math.min(e.x,this.x)),this.y=Math.max(t.y,Math.min(e.y,this.y)),this.z=Math.max(t.z,Math.min(e.z,this.z)),this}clampScalar(t,e){return this.x=Math.max(t,Math.min(e,this.x)),this.y=Math.max(t,Math.min(e,this.y)),this.z=Math.max(t,Math.min(e,this.z)),this}clampLength(t,e){let n=this.length();return this.divideScalar(n||1).multiplyScalar(Math.max(t,Math.min(e,n)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this}dot(t){return this.x*t.x+this.y*t.y+this.z*t.z}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)}normalize(){return this.divideScalar(this.length()||1)}setLength(t){return this.normalize().multiplyScalar(t)}lerp(t,e){return this.x+=(t.x-this.x)*e,this.y+=(t.y-this.y)*e,this.z+=(t.z-this.z)*e,this}lerpVectors(t,e,n){return this.x=t.x+(e.x-t.x)*n,this.y=t.y+(e.y-t.y)*n,this.z=t.z+(e.z-t.z)*n,this}cross(t){return this.crossVectors(this,t)}crossVectors(t,e){let n=t.x,s=t.y,r=t.z,o=e.x,a=e.y,l=e.z;return this.x=s*l-r*a,this.y=r*o-n*l,this.z=n*a-s*o,this}projectOnVector(t){let e=t.lengthSq();if(e===0)return this.set(0,0,0);let n=t.dot(this)/e;return this.copy(t).multiplyScalar(n)}projectOnPlane(t){return Cl.copy(this).projectOnVector(t),this.sub(Cl)}reflect(t){return this.sub(Cl.copy(t).multiplyScalar(2*this.dot(t)))}angleTo(t){let e=Math.sqrt(this.lengthSq()*t.lengthSq());if(e===0)return Math.PI/2;let n=this.dot(t)/e;return Math.acos(vn(n,-1,1))}distanceTo(t){return Math.sqrt(this.distanceToSquared(t))}distanceToSquared(t){let e=this.x-t.x,n=this.y-t.y,s=this.z-t.z;return e*e+n*n+s*s}manhattanDistanceTo(t){return Math.abs(this.x-t.x)+Math.abs(this.y-t.y)+Math.abs(this.z-t.z)}setFromSpherical(t){return this.setFromSphericalCoords(t.radius,t.phi,t.theta)}setFromSphericalCoords(t,e,n){let s=Math.sin(e)*t;return this.x=s*Math.sin(n),this.y=Math.cos(e)*t,this.z=s*Math.cos(n),this}setFromCylindrical(t){return this.setFromCylindricalCoords(t.radius,t.theta,t.y)}setFromCylindricalCoords(t,e,n){return this.x=t*Math.sin(e),this.y=n,this.z=t*Math.cos(e),this}setFromMatrixPosition(t){let e=t.elements;return this.x=e[12],this.y=e[13],this.z=e[14],this}setFromMatrixScale(t){let e=this.setFromMatrixColumn(t,0).length(),n=this.setFromMatrixColumn(t,1).length(),s=this.setFromMatrixColumn(t,2).length();return this.x=e,this.y=n,this.z=s,this}setFromMatrixColumn(t,e){return this.fromArray(t.elements,e*4)}setFromMatrix3Column(t,e){return this.fromArray(t.elements,e*3)}setFromEuler(t){return this.x=t._x,this.y=t._y,this.z=t._z,this}setFromColor(t){return this.x=t.r,this.y=t.g,this.z=t.b,this}equals(t){return t.x===this.x&&t.y===this.y&&t.z===this.z}fromArray(t,e=0){return this.x=t[e],this.y=t[e+1],this.z=t[e+2],this}toArray(t=[],e=0){return t[e]=this.x,t[e+1]=this.y,t[e+2]=this.z,t}fromBufferAttribute(t,e){return this.x=t.getX(e),this.y=t.getY(e),this.z=t.getZ(e),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this}randomDirection(){let t=Math.random()*Math.PI*2,e=Math.random()*2-1,n=Math.sqrt(1-e*e);return this.x=n*Math.cos(t),this.y=e,this.z=n*Math.sin(t),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z}},Cl=new L,Wu=new Mn,xi=class{constructor(t=new L(1/0,1/0,1/0),e=new L(-1/0,-1/0,-1/0)){this.isBox3=!0,this.min=t,this.max=e}set(t,e){return this.min.copy(t),this.max.copy(e),this}setFromArray(t){this.makeEmpty();for(let e=0,n=t.length;e<n;e+=3)this.expandByPoint(pi.fromArray(t,e));return this}setFromBufferAttribute(t){this.makeEmpty();for(let e=0,n=t.count;e<n;e++)this.expandByPoint(pi.fromBufferAttribute(t,e));return this}setFromPoints(t){this.makeEmpty();for(let e=0,n=t.length;e<n;e++)this.expandByPoint(t[e]);return this}setFromCenterAndSize(t,e){let n=pi.copy(e).multiplyScalar(.5);return this.min.copy(t).sub(n),this.max.copy(t).add(n),this}setFromObject(t,e=!1){return this.makeEmpty(),this.expandByObject(t,e)}clone(){return new this.constructor().copy(this)}copy(t){return this.min.copy(t.min),this.max.copy(t.max),this}makeEmpty(){return this.min.x=this.min.y=this.min.z=1/0,this.max.x=this.max.y=this.max.z=-1/0,this}isEmpty(){return this.max.x<this.min.x||this.max.y<this.min.y||this.max.z<this.min.z}getCenter(t){return this.isEmpty()?t.set(0,0,0):t.addVectors(this.min,this.max).multiplyScalar(.5)}getSize(t){return this.isEmpty()?t.set(0,0,0):t.subVectors(this.max,this.min)}expandByPoint(t){return this.min.min(t),this.max.max(t),this}expandByVector(t){return this.min.sub(t),this.max.add(t),this}expandByScalar(t){return this.min.addScalar(-t),this.max.addScalar(t),this}expandByObject(t,e=!1){t.updateWorldMatrix(!1,!1);let n=t.geometry;if(n!==void 0){let r=n.getAttribute("position");if(e===!0&&r!==void 0&&t.isInstancedMesh!==!0)for(let o=0,a=r.count;o<a;o++)t.isMesh===!0?t.getVertexPosition(o,pi):pi.fromBufferAttribute(r,o),pi.applyMatrix4(t.matrixWorld),this.expandByPoint(pi);else t.boundingBox!==void 0?(t.boundingBox===null&&t.computeBoundingBox(),Jo.copy(t.boundingBox)):(n.boundingBox===null&&n.computeBoundingBox(),Jo.copy(n.boundingBox)),Jo.applyMatrix4(t.matrixWorld),this.union(Jo)}let s=t.children;for(let r=0,o=s.length;r<o;r++)this.expandByObject(s[r],e);return this}containsPoint(t){return t.x>=this.min.x&&t.x<=this.max.x&&t.y>=this.min.y&&t.y<=this.max.y&&t.z>=this.min.z&&t.z<=this.max.z}containsBox(t){return this.min.x<=t.min.x&&t.max.x<=this.max.x&&this.min.y<=t.min.y&&t.max.y<=this.max.y&&this.min.z<=t.min.z&&t.max.z<=this.max.z}getParameter(t,e){return e.set((t.x-this.min.x)/(this.max.x-this.min.x),(t.y-this.min.y)/(this.max.y-this.min.y),(t.z-this.min.z)/(this.max.z-this.min.z))}intersectsBox(t){return t.max.x>=this.min.x&&t.min.x<=this.max.x&&t.max.y>=this.min.y&&t.min.y<=this.max.y&&t.max.z>=this.min.z&&t.min.z<=this.max.z}intersectsSphere(t){return this.clampPoint(t.center,pi),pi.distanceToSquared(t.center)<=t.radius*t.radius}intersectsPlane(t){let e,n;return t.normal.x>0?(e=t.normal.x*this.min.x,n=t.normal.x*this.max.x):(e=t.normal.x*this.max.x,n=t.normal.x*this.min.x),t.normal.y>0?(e+=t.normal.y*this.min.y,n+=t.normal.y*this.max.y):(e+=t.normal.y*this.max.y,n+=t.normal.y*this.min.y),t.normal.z>0?(e+=t.normal.z*this.min.z,n+=t.normal.z*this.max.z):(e+=t.normal.z*this.max.z,n+=t.normal.z*this.min.z),e<=-t.constant&&n>=-t.constant}intersectsTriangle(t){if(this.isEmpty())return!1;this.getCenter(eo),Ko.subVectors(this.max,eo),or.subVectors(t.a,eo),ar.subVectors(t.b,eo),lr.subVectors(t.c,eo),ns.subVectors(ar,or),is.subVectors(lr,ar),Cs.subVectors(or,lr);let e=[0,-ns.z,ns.y,0,-is.z,is.y,0,-Cs.z,Cs.y,ns.z,0,-ns.x,is.z,0,-is.x,Cs.z,0,-Cs.x,-ns.y,ns.x,0,-is.y,is.x,0,-Cs.y,Cs.x,0];return!Il(e,or,ar,lr,Ko)||(e=[1,0,0,0,1,0,0,0,1],!Il(e,or,ar,lr,Ko))?!1:(jo.crossVectors(ns,is),e=[jo.x,jo.y,jo.z],Il(e,or,ar,lr,Ko))}clampPoint(t,e){return e.copy(t).clamp(this.min,this.max)}distanceToPoint(t){return this.clampPoint(t,pi).distanceTo(t)}getBoundingSphere(t){return this.isEmpty()?t.makeEmpty():(this.getCenter(t.center),t.radius=this.getSize(pi).length()*.5),t}intersect(t){return this.min.max(t.min),this.max.min(t.max),this.isEmpty()&&this.makeEmpty(),this}union(t){return this.min.min(t.min),this.max.max(t.max),this}applyMatrix4(t){return this.isEmpty()?this:(Oi[0].set(this.min.x,this.min.y,this.min.z).applyMatrix4(t),Oi[1].set(this.min.x,this.min.y,this.max.z).applyMatrix4(t),Oi[2].set(this.min.x,this.max.y,this.min.z).applyMatrix4(t),Oi[3].set(this.min.x,this.max.y,this.max.z).applyMatrix4(t),Oi[4].set(this.max.x,this.min.y,this.min.z).applyMatrix4(t),Oi[5].set(this.max.x,this.min.y,this.max.z).applyMatrix4(t),Oi[6].set(this.max.x,this.max.y,this.min.z).applyMatrix4(t),Oi[7].set(this.max.x,this.max.y,this.max.z).applyMatrix4(t),this.setFromPoints(Oi),this)}translate(t){return this.min.add(t),this.max.add(t),this}equals(t){return t.min.equals(this.min)&&t.max.equals(this.max)}},Oi=[new L,new L,new L,new L,new L,new L,new L,new L],pi=new L,Jo=new xi,or=new L,ar=new L,lr=new L,ns=new L,is=new L,Cs=new L,eo=new L,Ko=new L,jo=new L,Is=new L;function Il(i,t,e,n,s){for(let r=0,o=i.length-3;r<=o;r+=3){Is.fromArray(i,r);let a=s.x*Math.abs(Is.x)+s.y*Math.abs(Is.y)+s.z*Math.abs(Is.z),l=t.dot(Is),c=e.dot(Is),h=n.dot(Is);if(Math.max(-Math.max(l,c,h),Math.min(l,c,h))>a)return!1}return!0}var vm=new xi,no=new L,Pl=new L,gs=class{constructor(t=new L,e=-1){this.isSphere=!0,this.center=t,this.radius=e}set(t,e){return this.center.copy(t),this.radius=e,this}setFromPoints(t,e){let n=this.center;e!==void 0?n.copy(e):vm.setFromPoints(t).getCenter(n);let s=0;for(let r=0,o=t.length;r<o;r++)s=Math.max(s,n.distanceToSquared(t[r]));return this.radius=Math.sqrt(s),this}copy(t){return this.center.copy(t.center),this.radius=t.radius,this}isEmpty(){return this.radius<0}makeEmpty(){return this.center.set(0,0,0),this.radius=-1,this}containsPoint(t){return t.distanceToSquared(this.center)<=this.radius*this.radius}distanceToPoint(t){return t.distanceTo(this.center)-this.radius}intersectsSphere(t){let e=this.radius+t.radius;return t.center.distanceToSquared(this.center)<=e*e}intersectsBox(t){return t.intersectsSphere(this)}intersectsPlane(t){return Math.abs(t.distanceToPoint(this.center))<=this.radius}clampPoint(t,e){let n=this.center.distanceToSquared(t);return e.copy(t),n>this.radius*this.radius&&(e.sub(this.center).normalize(),e.multiplyScalar(this.radius).add(this.center)),e}getBoundingBox(t){return this.isEmpty()?(t.makeEmpty(),t):(t.set(this.center,this.center),t.expandByScalar(this.radius),t)}applyMatrix4(t){return this.center.applyMatrix4(t),this.radius=this.radius*t.getMaxScaleOnAxis(),this}translate(t){return this.center.add(t),this}expandByPoint(t){if(this.isEmpty())return this.center.copy(t),this.radius=0,this;no.subVectors(t,this.center);let e=no.lengthSq();if(e>this.radius*this.radius){let n=Math.sqrt(e),s=(n-this.radius)*.5;this.center.addScaledVector(no,s/n),this.radius+=s}return this}union(t){return t.isEmpty()?this:this.isEmpty()?(this.copy(t),this):(this.center.equals(t.center)===!0?this.radius=Math.max(this.radius,t.radius):(Pl.subVectors(t.center,this.center).setLength(t.radius),this.expandByPoint(no.copy(t.center).add(Pl)),this.expandByPoint(no.copy(t.center).sub(Pl))),this)}equals(t){return t.center.equals(this.center)&&t.radius===this.radius}clone(){return new this.constructor().copy(this)}},Bi=new L,Ll=new L,Qo=new L,ss=new L,Dl=new L,ta=new L,Ul=new L,_o=class{constructor(t=new L,e=new L(0,0,-1)){this.origin=t,this.direction=e}set(t,e){return this.origin.copy(t),this.direction.copy(e),this}copy(t){return this.origin.copy(t.origin),this.direction.copy(t.direction),this}at(t,e){return e.copy(this.origin).addScaledVector(this.direction,t)}lookAt(t){return this.direction.copy(t).sub(this.origin).normalize(),this}recast(t){return this.origin.copy(this.at(t,Bi)),this}closestPointToPoint(t,e){e.subVectors(t,this.origin);let n=e.dot(this.direction);return n<0?e.copy(this.origin):e.copy(this.origin).addScaledVector(this.direction,n)}distanceToPoint(t){return Math.sqrt(this.distanceSqToPoint(t))}distanceSqToPoint(t){let e=Bi.subVectors(t,this.origin).dot(this.direction);return e<0?this.origin.distanceToSquared(t):(Bi.copy(this.origin).addScaledVector(this.direction,e),Bi.distanceToSquared(t))}distanceSqToSegment(t,e,n,s){Ll.copy(t).add(e).multiplyScalar(.5),Qo.copy(e).sub(t).normalize(),ss.copy(this.origin).sub(Ll);let r=t.distanceTo(e)*.5,o=-this.direction.dot(Qo),a=ss.dot(this.direction),l=-ss.dot(Qo),c=ss.lengthSq(),h=Math.abs(1-o*o),u,d,f,g;if(h>0)if(u=o*l-a,d=o*a-l,g=r*h,u>=0)if(d>=-g)if(d<=g){let x=1/h;u*=x,d*=x,f=u*(u+o*d+2*a)+d*(o*u+d+2*l)+c}else d=r,u=Math.max(0,-(o*d+a)),f=-u*u+d*(d+2*l)+c;else d=-r,u=Math.max(0,-(o*d+a)),f=-u*u+d*(d+2*l)+c;else d<=-g?(u=Math.max(0,-(-o*r+a)),d=u>0?-r:Math.min(Math.max(-r,-l),r),f=-u*u+d*(d+2*l)+c):d<=g?(u=0,d=Math.min(Math.max(-r,-l),r),f=d*(d+2*l)+c):(u=Math.max(0,-(o*r+a)),d=u>0?r:Math.min(Math.max(-r,-l),r),f=-u*u+d*(d+2*l)+c);else d=o>0?-r:r,u=Math.max(0,-(o*d+a)),f=-u*u+d*(d+2*l)+c;return n&&n.copy(this.origin).addScaledVector(this.direction,u),s&&s.copy(Ll).addScaledVector(Qo,d),f}intersectSphere(t,e){Bi.subVectors(t.center,this.origin);let n=Bi.dot(this.direction),s=Bi.dot(Bi)-n*n,r=t.radius*t.radius;if(s>r)return null;let o=Math.sqrt(r-s),a=n-o,l=n+o;return l<0?null:a<0?this.at(l,e):this.at(a,e)}intersectsSphere(t){return this.distanceSqToPoint(t.center)<=t.radius*t.radius}distanceToPlane(t){let e=t.normal.dot(this.direction);if(e===0)return t.distanceToPoint(this.origin)===0?0:null;let n=-(this.origin.dot(t.normal)+t.constant)/e;return n>=0?n:null}intersectPlane(t,e){let n=this.distanceToPlane(t);return n===null?null:this.at(n,e)}intersectsPlane(t){let e=t.distanceToPoint(this.origin);return e===0||t.normal.dot(this.direction)*e<0}intersectBox(t,e){let n,s,r,o,a,l,c=1/this.direction.x,h=1/this.direction.y,u=1/this.direction.z,d=this.origin;return c>=0?(n=(t.min.x-d.x)*c,s=(t.max.x-d.x)*c):(n=(t.max.x-d.x)*c,s=(t.min.x-d.x)*c),h>=0?(r=(t.min.y-d.y)*h,o=(t.max.y-d.y)*h):(r=(t.max.y-d.y)*h,o=(t.min.y-d.y)*h),n>o||r>s||((r>n||isNaN(n))&&(n=r),(o<s||isNaN(s))&&(s=o),u>=0?(a=(t.min.z-d.z)*u,l=(t.max.z-d.z)*u):(a=(t.max.z-d.z)*u,l=(t.min.z-d.z)*u),n>l||a>s)||((a>n||n!==n)&&(n=a),(l<s||s!==s)&&(s=l),s<0)?null:this.at(n>=0?n:s,e)}intersectsBox(t){return this.intersectBox(t,Bi)!==null}intersectTriangle(t,e,n,s,r){Dl.subVectors(e,t),ta.subVectors(n,t),Ul.crossVectors(Dl,ta);let o=this.direction.dot(Ul),a;if(o>0){if(s)return null;a=1}else if(o<0)a=-1,o=-o;else return null;ss.subVectors(this.origin,t);let l=a*this.direction.dot(ta.crossVectors(ss,ta));if(l<0)return null;let c=a*this.direction.dot(Dl.cross(ss));if(c<0||l+c>o)return null;let h=-a*ss.dot(Ul);return h<0?null:this.at(h/o,r)}applyMatrix4(t){return this.origin.applyMatrix4(t),this.direction.transformDirection(t),this}equals(t){return t.origin.equals(this.origin)&&t.direction.equals(this.direction)}clone(){return new this.constructor().copy(this)}},ne=class i{constructor(t,e,n,s,r,o,a,l,c,h,u,d,f,g,x,m){i.prototype.isMatrix4=!0,this.elements=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1],t!==void 0&&this.set(t,e,n,s,r,o,a,l,c,h,u,d,f,g,x,m)}set(t,e,n,s,r,o,a,l,c,h,u,d,f,g,x,m){let p=this.elements;return p[0]=t,p[4]=e,p[8]=n,p[12]=s,p[1]=r,p[5]=o,p[9]=a,p[13]=l,p[2]=c,p[6]=h,p[10]=u,p[14]=d,p[3]=f,p[7]=g,p[11]=x,p[15]=m,this}identity(){return this.set(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1),this}clone(){return new i().fromArray(this.elements)}copy(t){let e=this.elements,n=t.elements;return e[0]=n[0],e[1]=n[1],e[2]=n[2],e[3]=n[3],e[4]=n[4],e[5]=n[5],e[6]=n[6],e[7]=n[7],e[8]=n[8],e[9]=n[9],e[10]=n[10],e[11]=n[11],e[12]=n[12],e[13]=n[13],e[14]=n[14],e[15]=n[15],this}copyPosition(t){let e=this.elements,n=t.elements;return e[12]=n[12],e[13]=n[13],e[14]=n[14],this}setFromMatrix3(t){let e=t.elements;return this.set(e[0],e[3],e[6],0,e[1],e[4],e[7],0,e[2],e[5],e[8],0,0,0,0,1),this}extractBasis(t,e,n){return t.setFromMatrixColumn(this,0),e.setFromMatrixColumn(this,1),n.setFromMatrixColumn(this,2),this}makeBasis(t,e,n){return this.set(t.x,e.x,n.x,0,t.y,e.y,n.y,0,t.z,e.z,n.z,0,0,0,0,1),this}extractRotation(t){let e=this.elements,n=t.elements,s=1/cr.setFromMatrixColumn(t,0).length(),r=1/cr.setFromMatrixColumn(t,1).length(),o=1/cr.setFromMatrixColumn(t,2).length();return e[0]=n[0]*s,e[1]=n[1]*s,e[2]=n[2]*s,e[3]=0,e[4]=n[4]*r,e[5]=n[5]*r,e[6]=n[6]*r,e[7]=0,e[8]=n[8]*o,e[9]=n[9]*o,e[10]=n[10]*o,e[11]=0,e[12]=0,e[13]=0,e[14]=0,e[15]=1,this}makeRotationFromEuler(t){let e=this.elements,n=t.x,s=t.y,r=t.z,o=Math.cos(n),a=Math.sin(n),l=Math.cos(s),c=Math.sin(s),h=Math.cos(r),u=Math.sin(r);if(t.order==="XYZ"){let d=o*h,f=o*u,g=a*h,x=a*u;e[0]=l*h,e[4]=-l*u,e[8]=c,e[1]=f+g*c,e[5]=d-x*c,e[9]=-a*l,e[2]=x-d*c,e[6]=g+f*c,e[10]=o*l}else if(t.order==="YXZ"){let d=l*h,f=l*u,g=c*h,x=c*u;e[0]=d+x*a,e[4]=g*a-f,e[8]=o*c,e[1]=o*u,e[5]=o*h,e[9]=-a,e[2]=f*a-g,e[6]=x+d*a,e[10]=o*l}else if(t.order==="ZXY"){let d=l*h,f=l*u,g=c*h,x=c*u;e[0]=d-x*a,e[4]=-o*u,e[8]=g+f*a,e[1]=f+g*a,e[5]=o*h,e[9]=x-d*a,e[2]=-o*c,e[6]=a,e[10]=o*l}else if(t.order==="ZYX"){let d=o*h,f=o*u,g=a*h,x=a*u;e[0]=l*h,e[4]=g*c-f,e[8]=d*c+x,e[1]=l*u,e[5]=x*c+d,e[9]=f*c-g,e[2]=-c,e[6]=a*l,e[10]=o*l}else if(t.order==="YZX"){let d=o*l,f=o*c,g=a*l,x=a*c;e[0]=l*h,e[4]=x-d*u,e[8]=g*u+f,e[1]=u,e[5]=o*h,e[9]=-a*h,e[2]=-c*h,e[6]=f*u+g,e[10]=d-x*u}else if(t.order==="XZY"){let d=o*l,f=o*c,g=a*l,x=a*c;e[0]=l*h,e[4]=-u,e[8]=c*h,e[1]=d*u+x,e[5]=o*h,e[9]=f*u-g,e[2]=g*u-f,e[6]=a*h,e[10]=x*u+d}return e[3]=0,e[7]=0,e[11]=0,e[12]=0,e[13]=0,e[14]=0,e[15]=1,this}makeRotationFromQuaternion(t){return this.compose(bm,t,Mm)}lookAt(t,e,n){let s=this.elements;return jn.subVectors(t,e),jn.lengthSq()===0&&(jn.z=1),jn.normalize(),rs.crossVectors(n,jn),rs.lengthSq()===0&&(Math.abs(n.z)===1?jn.x+=1e-4:jn.z+=1e-4,jn.normalize(),rs.crossVectors(n,jn)),rs.normalize(),ea.crossVectors(jn,rs),s[0]=rs.x,s[4]=ea.x,s[8]=jn.x,s[1]=rs.y,s[5]=ea.y,s[9]=jn.y,s[2]=rs.z,s[6]=ea.z,s[10]=jn.z,this}multiply(t){return this.multiplyMatrices(this,t)}premultiply(t){return this.multiplyMatrices(t,this)}multiplyMatrices(t,e){let n=t.elements,s=e.elements,r=this.elements,o=n[0],a=n[4],l=n[8],c=n[12],h=n[1],u=n[5],d=n[9],f=n[13],g=n[2],x=n[6],m=n[10],p=n[14],v=n[3],b=n[7],_=n[11],N=n[15],T=s[0],C=s[4],P=s[8],M=s[12],y=s[1],E=s[5],k=s[9],F=s[13],H=s[2],$=s[6],X=s[10],lt=s[14],Y=s[3],yt=s[7],Rt=s[11],kt=s[15];return r[0]=o*T+a*y+l*H+c*Y,r[4]=o*C+a*E+l*$+c*yt,r[8]=o*P+a*k+l*X+c*Rt,r[12]=o*M+a*F+l*lt+c*kt,r[1]=h*T+u*y+d*H+f*Y,r[5]=h*C+u*E+d*$+f*yt,r[9]=h*P+u*k+d*X+f*Rt,r[13]=h*M+u*F+d*lt+f*kt,r[2]=g*T+x*y+m*H+p*Y,r[6]=g*C+x*E+m*$+p*yt,r[10]=g*P+x*k+m*X+p*Rt,r[14]=g*M+x*F+m*lt+p*kt,r[3]=v*T+b*y+_*H+N*Y,r[7]=v*C+b*E+_*$+N*yt,r[11]=v*P+b*k+_*X+N*Rt,r[15]=v*M+b*F+_*lt+N*kt,this}multiplyScalar(t){let e=this.elements;return e[0]*=t,e[4]*=t,e[8]*=t,e[12]*=t,e[1]*=t,e[5]*=t,e[9]*=t,e[13]*=t,e[2]*=t,e[6]*=t,e[10]*=t,e[14]*=t,e[3]*=t,e[7]*=t,e[11]*=t,e[15]*=t,this}determinant(){let t=this.elements,e=t[0],n=t[4],s=t[8],r=t[12],o=t[1],a=t[5],l=t[9],c=t[13],h=t[2],u=t[6],d=t[10],f=t[14],g=t[3],x=t[7],m=t[11],p=t[15];return g*(+r*l*u-s*c*u-r*a*d+n*c*d+s*a*f-n*l*f)+x*(+e*l*f-e*c*d+r*o*d-s*o*f+s*c*h-r*l*h)+m*(+e*c*u-e*a*f-r*o*u+n*o*f+r*a*h-n*c*h)+p*(-s*a*h-e*l*u+e*a*d+s*o*u-n*o*d+n*l*h)}transpose(){let t=this.elements,e;return e=t[1],t[1]=t[4],t[4]=e,e=t[2],t[2]=t[8],t[8]=e,e=t[6],t[6]=t[9],t[9]=e,e=t[3],t[3]=t[12],t[12]=e,e=t[7],t[7]=t[13],t[13]=e,e=t[11],t[11]=t[14],t[14]=e,this}setPosition(t,e,n){let s=this.elements;return t.isVector3?(s[12]=t.x,s[13]=t.y,s[14]=t.z):(s[12]=t,s[13]=e,s[14]=n),this}invert(){let t=this.elements,e=t[0],n=t[1],s=t[2],r=t[3],o=t[4],a=t[5],l=t[6],c=t[7],h=t[8],u=t[9],d=t[10],f=t[11],g=t[12],x=t[13],m=t[14],p=t[15],v=u*m*c-x*d*c+x*l*f-a*m*f-u*l*p+a*d*p,b=g*d*c-h*m*c-g*l*f+o*m*f+h*l*p-o*d*p,_=h*x*c-g*u*c+g*a*f-o*x*f-h*a*p+o*u*p,N=g*u*l-h*x*l-g*a*d+o*x*d+h*a*m-o*u*m,T=e*v+n*b+s*_+r*N;if(T===0)return this.set(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0);let C=1/T;return t[0]=v*C,t[1]=(x*d*r-u*m*r-x*s*f+n*m*f+u*s*p-n*d*p)*C,t[2]=(a*m*r-x*l*r+x*s*c-n*m*c-a*s*p+n*l*p)*C,t[3]=(u*l*r-a*d*r-u*s*c+n*d*c+a*s*f-n*l*f)*C,t[4]=b*C,t[5]=(h*m*r-g*d*r+g*s*f-e*m*f-h*s*p+e*d*p)*C,t[6]=(g*l*r-o*m*r-g*s*c+e*m*c+o*s*p-e*l*p)*C,t[7]=(o*d*r-h*l*r+h*s*c-e*d*c-o*s*f+e*l*f)*C,t[8]=_*C,t[9]=(g*u*r-h*x*r-g*n*f+e*x*f+h*n*p-e*u*p)*C,t[10]=(o*x*r-g*a*r+g*n*c-e*x*c-o*n*p+e*a*p)*C,t[11]=(h*a*r-o*u*r-h*n*c+e*u*c+o*n*f-e*a*f)*C,t[12]=N*C,t[13]=(h*x*s-g*u*s+g*n*d-e*x*d-h*n*m+e*u*m)*C,t[14]=(g*a*s-o*x*s-g*n*l+e*x*l+o*n*m-e*a*m)*C,t[15]=(o*u*s-h*a*s+h*n*l-e*u*l-o*n*d+e*a*d)*C,this}scale(t){let e=this.elements,n=t.x,s=t.y,r=t.z;return e[0]*=n,e[4]*=s,e[8]*=r,e[1]*=n,e[5]*=s,e[9]*=r,e[2]*=n,e[6]*=s,e[10]*=r,e[3]*=n,e[7]*=s,e[11]*=r,this}getMaxScaleOnAxis(){let t=this.elements,e=t[0]*t[0]+t[1]*t[1]+t[2]*t[2],n=t[4]*t[4]+t[5]*t[5]+t[6]*t[6],s=t[8]*t[8]+t[9]*t[9]+t[10]*t[10];return Math.sqrt(Math.max(e,n,s))}makeTranslation(t,e,n){return t.isVector3?this.set(1,0,0,t.x,0,1,0,t.y,0,0,1,t.z,0,0,0,1):this.set(1,0,0,t,0,1,0,e,0,0,1,n,0,0,0,1),this}makeRotationX(t){let e=Math.cos(t),n=Math.sin(t);return this.set(1,0,0,0,0,e,-n,0,0,n,e,0,0,0,0,1),this}makeRotationY(t){let e=Math.cos(t),n=Math.sin(t);return this.set(e,0,n,0,0,1,0,0,-n,0,e,0,0,0,0,1),this}makeRotationZ(t){let e=Math.cos(t),n=Math.sin(t);return this.set(e,-n,0,0,n,e,0,0,0,0,1,0,0,0,0,1),this}makeRotationAxis(t,e){let n=Math.cos(e),s=Math.sin(e),r=1-n,o=t.x,a=t.y,l=t.z,c=r*o,h=r*a;return this.set(c*o+n,c*a-s*l,c*l+s*a,0,c*a+s*l,h*a+n,h*l-s*o,0,c*l-s*a,h*l+s*o,r*l*l+n,0,0,0,0,1),this}makeScale(t,e,n){return this.set(t,0,0,0,0,e,0,0,0,0,n,0,0,0,0,1),this}makeShear(t,e,n,s,r,o){return this.set(1,n,r,0,t,1,o,0,e,s,1,0,0,0,0,1),this}compose(t,e,n){let s=this.elements,r=e._x,o=e._y,a=e._z,l=e._w,c=r+r,h=o+o,u=a+a,d=r*c,f=r*h,g=r*u,x=o*h,m=o*u,p=a*u,v=l*c,b=l*h,_=l*u,N=n.x,T=n.y,C=n.z;return s[0]=(1-(x+p))*N,s[1]=(f+_)*N,s[2]=(g-b)*N,s[3]=0,s[4]=(f-_)*T,s[5]=(1-(d+p))*T,s[6]=(m+v)*T,s[7]=0,s[8]=(g+b)*C,s[9]=(m-v)*C,s[10]=(1-(d+x))*C,s[11]=0,s[12]=t.x,s[13]=t.y,s[14]=t.z,s[15]=1,this}decompose(t,e,n){let s=this.elements,r=cr.set(s[0],s[1],s[2]).length(),o=cr.set(s[4],s[5],s[6]).length(),a=cr.set(s[8],s[9],s[10]).length();this.determinant()<0&&(r=-r),t.x=s[12],t.y=s[13],t.z=s[14],mi.copy(this);let c=1/r,h=1/o,u=1/a;return mi.elements[0]*=c,mi.elements[1]*=c,mi.elements[2]*=c,mi.elements[4]*=h,mi.elements[5]*=h,mi.elements[6]*=h,mi.elements[8]*=u,mi.elements[9]*=u,mi.elements[10]*=u,e.setFromRotationMatrix(mi),n.x=r,n.y=o,n.z=a,this}makePerspective(t,e,n,s,r,o,a=qi){let l=this.elements,c=2*r/(e-t),h=2*r/(n-s),u=(e+t)/(e-t),d=(n+s)/(n-s),f,g;if(a===qi)f=-(o+r)/(o-r),g=-2*o*r/(o-r);else if(a===La)f=-o/(o-r),g=-o*r/(o-r);else throw new Error("THREE.Matrix4.makePerspective(): Invalid coordinate system: "+a);return l[0]=c,l[4]=0,l[8]=u,l[12]=0,l[1]=0,l[5]=h,l[9]=d,l[13]=0,l[2]=0,l[6]=0,l[10]=f,l[14]=g,l[3]=0,l[7]=0,l[11]=-1,l[15]=0,this}makeOrthographic(t,e,n,s,r,o,a=qi){let l=this.elements,c=1/(e-t),h=1/(n-s),u=1/(o-r),d=(e+t)*c,f=(n+s)*h,g,x;if(a===qi)g=(o+r)*u,x=-2*u;else if(a===La)g=r*u,x=-1*u;else throw new Error("THREE.Matrix4.makeOrthographic(): Invalid coordinate system: "+a);return l[0]=2*c,l[4]=0,l[8]=0,l[12]=-d,l[1]=0,l[5]=2*h,l[9]=0,l[13]=-f,l[2]=0,l[6]=0,l[10]=x,l[14]=-g,l[3]=0,l[7]=0,l[11]=0,l[15]=1,this}equals(t){let e=this.elements,n=t.elements;for(let s=0;s<16;s++)if(e[s]!==n[s])return!1;return!0}fromArray(t,e=0){for(let n=0;n<16;n++)this.elements[n]=t[n+e];return this}toArray(t=[],e=0){let n=this.elements;return t[e]=n[0],t[e+1]=n[1],t[e+2]=n[2],t[e+3]=n[3],t[e+4]=n[4],t[e+5]=n[5],t[e+6]=n[6],t[e+7]=n[7],t[e+8]=n[8],t[e+9]=n[9],t[e+10]=n[10],t[e+11]=n[11],t[e+12]=n[12],t[e+13]=n[13],t[e+14]=n[14],t[e+15]=n[15],t}},cr=new L,mi=new ne,bm=new L(0,0,0),Mm=new L(1,1,1),rs=new L,ea=new L,jn=new L,Xu=new ne,qu=new Mn,xn=class i{constructor(t=0,e=0,n=0,s=i.DEFAULT_ORDER){this.isEuler=!0,this._x=t,this._y=e,this._z=n,this._order=s}get x(){return this._x}set x(t){this._x=t,this._onChangeCallback()}get y(){return this._y}set y(t){this._y=t,this._onChangeCallback()}get z(){return this._z}set z(t){this._z=t,this._onChangeCallback()}get order(){return this._order}set order(t){this._order=t,this._onChangeCallback()}set(t,e,n,s=this._order){return this._x=t,this._y=e,this._z=n,this._order=s,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._order)}copy(t){return this._x=t._x,this._y=t._y,this._z=t._z,this._order=t._order,this._onChangeCallback(),this}setFromRotationMatrix(t,e=this._order,n=!0){let s=t.elements,r=s[0],o=s[4],a=s[8],l=s[1],c=s[5],h=s[9],u=s[2],d=s[6],f=s[10];switch(e){case"XYZ":this._y=Math.asin(vn(a,-1,1)),Math.abs(a)<.9999999?(this._x=Math.atan2(-h,f),this._z=Math.atan2(-o,r)):(this._x=Math.atan2(d,c),this._z=0);break;case"YXZ":this._x=Math.asin(-vn(h,-1,1)),Math.abs(h)<.9999999?(this._y=Math.atan2(a,f),this._z=Math.atan2(l,c)):(this._y=Math.atan2(-u,r),this._z=0);break;case"ZXY":this._x=Math.asin(vn(d,-1,1)),Math.abs(d)<.9999999?(this._y=Math.atan2(-u,f),this._z=Math.atan2(-o,c)):(this._y=0,this._z=Math.atan2(l,r));break;case"ZYX":this._y=Math.asin(-vn(u,-1,1)),Math.abs(u)<.9999999?(this._x=Math.atan2(d,f),this._z=Math.atan2(l,r)):(this._x=0,this._z=Math.atan2(-o,c));break;case"YZX":this._z=Math.asin(vn(l,-1,1)),Math.abs(l)<.9999999?(this._x=Math.atan2(-h,c),this._y=Math.atan2(-u,r)):(this._x=0,this._y=Math.atan2(a,f));break;case"XZY":this._z=Math.asin(-vn(o,-1,1)),Math.abs(o)<.9999999?(this._x=Math.atan2(d,c),this._y=Math.atan2(a,r)):(this._x=Math.atan2(-h,f),this._y=0);break;default:console.warn("THREE.Euler: .setFromRotationMatrix() encountered an unknown order: "+e)}return this._order=e,n===!0&&this._onChangeCallback(),this}setFromQuaternion(t,e,n){return Xu.makeRotationFromQuaternion(t),this.setFromRotationMatrix(Xu,e,n)}setFromVector3(t,e=this._order){return this.set(t.x,t.y,t.z,e)}reorder(t){return qu.setFromEuler(this),this.setFromQuaternion(qu,t)}equals(t){return t._x===this._x&&t._y===this._y&&t._z===this._z&&t._order===this._order}fromArray(t){return this._x=t[0],this._y=t[1],this._z=t[2],t[3]!==void 0&&(this._order=t[3]),this._onChangeCallback(),this}toArray(t=[],e=0){return t[e]=this._x,t[e+1]=this._y,t[e+2]=this._z,t[e+3]=this._order,t}_onChange(t){return this._onChangeCallback=t,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._order}};xn.DEFAULT_ORDER="XYZ";var vo=class{constructor(){this.mask=1}set(t){this.mask=(1<<t|0)>>>0}enable(t){this.mask|=1<<t|0}enableAll(){this.mask=-1}toggle(t){this.mask^=1<<t|0}disable(t){this.mask&=~(1<<t|0)}disableAll(){this.mask=0}test(t){return(this.mask&t.mask)!==0}isEnabled(t){return(this.mask&(1<<t|0))!==0}},wm=0,Yu=new L,hr=new Mn,Hi=new ne,na=new L,io=new L,Sm=new L,Em=new Mn,$u=new L(1,0,0),Zu=new L(0,1,0),Ju=new L(0,0,1),Ku={type:"added"},Tm={type:"removed"},ur={type:"childadded",child:null},Nl={type:"childremoved",child:null},cn=class i extends ms{constructor(){super(),this.isObject3D=!0,Object.defineProperty(this,"id",{value:wm++}),this.uuid=Yi(),this.name="",this.type="Object3D",this.parent=null,this.children=[],this.up=i.DEFAULT_UP.clone();let t=new L,e=new xn,n=new Mn,s=new L(1,1,1);function r(){n.setFromEuler(e,!1)}function o(){e.setFromQuaternion(n,void 0,!1)}e._onChange(r),n._onChange(o),Object.defineProperties(this,{position:{configurable:!0,enumerable:!0,value:t},rotation:{configurable:!0,enumerable:!0,value:e},quaternion:{configurable:!0,enumerable:!0,value:n},scale:{configurable:!0,enumerable:!0,value:s},modelViewMatrix:{value:new ne},normalMatrix:{value:new ue}}),this.matrix=new ne,this.matrixWorld=new ne,this.matrixAutoUpdate=i.DEFAULT_MATRIX_AUTO_UPDATE,this.matrixWorldAutoUpdate=i.DEFAULT_MATRIX_WORLD_AUTO_UPDATE,this.matrixWorldNeedsUpdate=!1,this.layers=new vo,this.visible=!0,this.castShadow=!1,this.receiveShadow=!1,this.frustumCulled=!0,this.renderOrder=0,this.animations=[],this.userData={}}onBeforeShadow(){}onAfterShadow(){}onBeforeRender(){}onAfterRender(){}applyMatrix4(t){this.matrixAutoUpdate&&this.updateMatrix(),this.matrix.premultiply(t),this.matrix.decompose(this.position,this.quaternion,this.scale)}applyQuaternion(t){return this.quaternion.premultiply(t),this}setRotationFromAxisAngle(t,e){this.quaternion.setFromAxisAngle(t,e)}setRotationFromEuler(t){this.quaternion.setFromEuler(t,!0)}setRotationFromMatrix(t){this.quaternion.setFromRotationMatrix(t)}setRotationFromQuaternion(t){this.quaternion.copy(t)}rotateOnAxis(t,e){return hr.setFromAxisAngle(t,e),this.quaternion.multiply(hr),this}rotateOnWorldAxis(t,e){return hr.setFromAxisAngle(t,e),this.quaternion.premultiply(hr),this}rotateX(t){return this.rotateOnAxis($u,t)}rotateY(t){return this.rotateOnAxis(Zu,t)}rotateZ(t){return this.rotateOnAxis(Ju,t)}translateOnAxis(t,e){return Yu.copy(t).applyQuaternion(this.quaternion),this.position.add(Yu.multiplyScalar(e)),this}translateX(t){return this.translateOnAxis($u,t)}translateY(t){return this.translateOnAxis(Zu,t)}translateZ(t){return this.translateOnAxis(Ju,t)}localToWorld(t){return this.updateWorldMatrix(!0,!1),t.applyMatrix4(this.matrixWorld)}worldToLocal(t){return this.updateWorldMatrix(!0,!1),t.applyMatrix4(Hi.copy(this.matrixWorld).invert())}lookAt(t,e,n){t.isVector3?na.copy(t):na.set(t,e,n);let s=this.parent;this.updateWorldMatrix(!0,!1),io.setFromMatrixPosition(this.matrixWorld),this.isCamera||this.isLight?Hi.lookAt(io,na,this.up):Hi.lookAt(na,io,this.up),this.quaternion.setFromRotationMatrix(Hi),s&&(Hi.extractRotation(s.matrixWorld),hr.setFromRotationMatrix(Hi),this.quaternion.premultiply(hr.invert()))}add(t){if(arguments.length>1){for(let e=0;e<arguments.length;e++)this.add(arguments[e]);return this}return t===this?(console.error("THREE.Object3D.add: object can't be added as a child of itself.",t),this):(t&&t.isObject3D?(t.removeFromParent(),t.parent=this,this.children.push(t),t.dispatchEvent(Ku),ur.child=t,this.dispatchEvent(ur),ur.child=null):console.error("THREE.Object3D.add: object not an instance of THREE.Object3D.",t),this)}remove(t){if(arguments.length>1){for(let n=0;n<arguments.length;n++)this.remove(arguments[n]);return this}let e=this.children.indexOf(t);return e!==-1&&(t.parent=null,this.children.splice(e,1),t.dispatchEvent(Tm),Nl.child=t,this.dispatchEvent(Nl),Nl.child=null),this}removeFromParent(){let t=this.parent;return t!==null&&t.remove(this),this}clear(){return this.remove(...this.children)}attach(t){return this.updateWorldMatrix(!0,!1),Hi.copy(this.matrixWorld).invert(),t.parent!==null&&(t.parent.updateWorldMatrix(!0,!1),Hi.multiply(t.parent.matrixWorld)),t.applyMatrix4(Hi),t.removeFromParent(),t.parent=this,this.children.push(t),t.updateWorldMatrix(!1,!0),t.dispatchEvent(Ku),ur.child=t,this.dispatchEvent(ur),ur.child=null,this}getObjectById(t){return this.getObjectByProperty("id",t)}getObjectByName(t){return this.getObjectByProperty("name",t)}getObjectByProperty(t,e){if(this[t]===e)return this;for(let n=0,s=this.children.length;n<s;n++){let o=this.children[n].getObjectByProperty(t,e);if(o!==void 0)return o}}getObjectsByProperty(t,e,n=[]){this[t]===e&&n.push(this);let s=this.children;for(let r=0,o=s.length;r<o;r++)s[r].getObjectsByProperty(t,e,n);return n}getWorldPosition(t){return this.updateWorldMatrix(!0,!1),t.setFromMatrixPosition(this.matrixWorld)}getWorldQuaternion(t){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(io,t,Sm),t}getWorldScale(t){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(io,Em,t),t}getWorldDirection(t){this.updateWorldMatrix(!0,!1);let e=this.matrixWorld.elements;return t.set(e[8],e[9],e[10]).normalize()}raycast(){}traverse(t){t(this);let e=this.children;for(let n=0,s=e.length;n<s;n++)e[n].traverse(t)}traverseVisible(t){if(this.visible===!1)return;t(this);let e=this.children;for(let n=0,s=e.length;n<s;n++)e[n].traverseVisible(t)}traverseAncestors(t){let e=this.parent;e!==null&&(t(e),e.traverseAncestors(t))}updateMatrix(){this.matrix.compose(this.position,this.quaternion,this.scale),this.matrixWorldNeedsUpdate=!0}updateMatrixWorld(t){this.matrixAutoUpdate&&this.updateMatrix(),(this.matrixWorldNeedsUpdate||t)&&(this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),this.matrixWorldNeedsUpdate=!1,t=!0);let e=this.children;for(let n=0,s=e.length;n<s;n++)e[n].updateMatrixWorld(t)}updateWorldMatrix(t,e){let n=this.parent;if(t===!0&&n!==null&&n.updateWorldMatrix(!0,!1),this.matrixAutoUpdate&&this.updateMatrix(),this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),e===!0){let s=this.children;for(let r=0,o=s.length;r<o;r++)s[r].updateWorldMatrix(!1,!0)}}toJSON(t){let e=t===void 0||typeof t=="string",n={};e&&(t={geometries:{},materials:{},textures:{},images:{},shapes:{},skeletons:{},animations:{},nodes:{}},n.metadata={version:4.6,type:"Object",generator:"Object3D.toJSON"});let s={};s.uuid=this.uuid,s.type=this.type,this.name!==""&&(s.name=this.name),this.castShadow===!0&&(s.castShadow=!0),this.receiveShadow===!0&&(s.receiveShadow=!0),this.visible===!1&&(s.visible=!1),this.frustumCulled===!1&&(s.frustumCulled=!1),this.renderOrder!==0&&(s.renderOrder=this.renderOrder),Object.keys(this.userData).length>0&&(s.userData=this.userData),s.layers=this.layers.mask,s.matrix=this.matrix.toArray(),s.up=this.up.toArray(),this.matrixAutoUpdate===!1&&(s.matrixAutoUpdate=!1),this.isInstancedMesh&&(s.type="InstancedMesh",s.count=this.count,s.instanceMatrix=this.instanceMatrix.toJSON(),this.instanceColor!==null&&(s.instanceColor=this.instanceColor.toJSON())),this.isBatchedMesh&&(s.type="BatchedMesh",s.perObjectFrustumCulled=this.perObjectFrustumCulled,s.sortObjects=this.sortObjects,s.drawRanges=this._drawRanges,s.reservedRanges=this._reservedRanges,s.visibility=this._visibility,s.active=this._active,s.bounds=this._bounds.map(a=>({boxInitialized:a.boxInitialized,boxMin:a.box.min.toArray(),boxMax:a.box.max.toArray(),sphereInitialized:a.sphereInitialized,sphereRadius:a.sphere.radius,sphereCenter:a.sphere.center.toArray()})),s.maxInstanceCount=this._maxInstanceCount,s.maxVertexCount=this._maxVertexCount,s.maxIndexCount=this._maxIndexCount,s.geometryInitialized=this._geometryInitialized,s.geometryCount=this._geometryCount,s.matricesTexture=this._matricesTexture.toJSON(t),this._colorsTexture!==null&&(s.colorsTexture=this._colorsTexture.toJSON(t)),this.boundingSphere!==null&&(s.boundingSphere={center:s.boundingSphere.center.toArray(),radius:s.boundingSphere.radius}),this.boundingBox!==null&&(s.boundingBox={min:s.boundingBox.min.toArray(),max:s.boundingBox.max.toArray()}));function r(a,l){return a[l.uuid]===void 0&&(a[l.uuid]=l.toJSON(t)),l.uuid}if(this.isScene)this.background&&(this.background.isColor?s.background=this.background.toJSON():this.background.isTexture&&(s.background=this.background.toJSON(t).uuid)),this.environment&&this.environment.isTexture&&this.environment.isRenderTargetTexture!==!0&&(s.environment=this.environment.toJSON(t).uuid);else if(this.isMesh||this.isLine||this.isPoints){s.geometry=r(t.geometries,this.geometry);let a=this.geometry.parameters;if(a!==void 0&&a.shapes!==void 0){let l=a.shapes;if(Array.isArray(l))for(let c=0,h=l.length;c<h;c++){let u=l[c];r(t.shapes,u)}else r(t.shapes,l)}}if(this.isSkinnedMesh&&(s.bindMode=this.bindMode,s.bindMatrix=this.bindMatrix.toArray(),this.skeleton!==void 0&&(r(t.skeletons,this.skeleton),s.skeleton=this.skeleton.uuid)),this.material!==void 0)if(Array.isArray(this.material)){let a=[];for(let l=0,c=this.material.length;l<c;l++)a.push(r(t.materials,this.material[l]));s.material=a}else s.material=r(t.materials,this.material);if(this.children.length>0){s.children=[];for(let a=0;a<this.children.length;a++)s.children.push(this.children[a].toJSON(t).object)}if(this.animations.length>0){s.animations=[];for(let a=0;a<this.animations.length;a++){let l=this.animations[a];s.animations.push(r(t.animations,l))}}if(e){let a=o(t.geometries),l=o(t.materials),c=o(t.textures),h=o(t.images),u=o(t.shapes),d=o(t.skeletons),f=o(t.animations),g=o(t.nodes);a.length>0&&(n.geometries=a),l.length>0&&(n.materials=l),c.length>0&&(n.textures=c),h.length>0&&(n.images=h),u.length>0&&(n.shapes=u),d.length>0&&(n.skeletons=d),f.length>0&&(n.animations=f),g.length>0&&(n.nodes=g)}return n.object=s,n;function o(a){let l=[];for(let c in a){let h=a[c];delete h.metadata,l.push(h)}return l}}clone(t){return new this.constructor().copy(this,t)}copy(t,e=!0){if(this.name=t.name,this.up.copy(t.up),this.position.copy(t.position),this.rotation.order=t.rotation.order,this.quaternion.copy(t.quaternion),this.scale.copy(t.scale),this.matrix.copy(t.matrix),this.matrixWorld.copy(t.matrixWorld),this.matrixAutoUpdate=t.matrixAutoUpdate,this.matrixWorldAutoUpdate=t.matrixWorldAutoUpdate,this.matrixWorldNeedsUpdate=t.matrixWorldNeedsUpdate,this.layers.mask=t.layers.mask,this.visible=t.visible,this.castShadow=t.castShadow,this.receiveShadow=t.receiveShadow,this.frustumCulled=t.frustumCulled,this.renderOrder=t.renderOrder,this.animations=t.animations.slice(),this.userData=JSON.parse(JSON.stringify(t.userData)),e===!0)for(let n=0;n<t.children.length;n++){let s=t.children[n];this.add(s.clone())}return this}};cn.DEFAULT_UP=new L(0,1,0);cn.DEFAULT_MATRIX_AUTO_UPDATE=!0;cn.DEFAULT_MATRIX_WORLD_AUTO_UPDATE=!0;var gi=new L,Vi=new L,zl=new L,Gi=new L,dr=new L,fr=new L,ju=new L,kl=new L,Fl=new L,Ol=new L,Bl=new Le,Hl=new Le,Vl=new Le,cs=class i{constructor(t=new L,e=new L,n=new L){this.a=t,this.b=e,this.c=n}static getNormal(t,e,n,s){s.subVectors(n,e),gi.subVectors(t,e),s.cross(gi);let r=s.lengthSq();return r>0?s.multiplyScalar(1/Math.sqrt(r)):s.set(0,0,0)}static getBarycoord(t,e,n,s,r){gi.subVectors(s,e),Vi.subVectors(n,e),zl.subVectors(t,e);let o=gi.dot(gi),a=gi.dot(Vi),l=gi.dot(zl),c=Vi.dot(Vi),h=Vi.dot(zl),u=o*c-a*a;if(u===0)return r.set(0,0,0),null;let d=1/u,f=(c*l-a*h)*d,g=(o*h-a*l)*d;return r.set(1-f-g,g,f)}static containsPoint(t,e,n,s){return this.getBarycoord(t,e,n,s,Gi)===null?!1:Gi.x>=0&&Gi.y>=0&&Gi.x+Gi.y<=1}static getInterpolation(t,e,n,s,r,o,a,l){return this.getBarycoord(t,e,n,s,Gi)===null?(l.x=0,l.y=0,"z"in l&&(l.z=0),"w"in l&&(l.w=0),null):(l.setScalar(0),l.addScaledVector(r,Gi.x),l.addScaledVector(o,Gi.y),l.addScaledVector(a,Gi.z),l)}static getInterpolatedAttribute(t,e,n,s,r,o){return Bl.setScalar(0),Hl.setScalar(0),Vl.setScalar(0),Bl.fromBufferAttribute(t,e),Hl.fromBufferAttribute(t,n),Vl.fromBufferAttribute(t,s),o.setScalar(0),o.addScaledVector(Bl,r.x),o.addScaledVector(Hl,r.y),o.addScaledVector(Vl,r.z),o}static isFrontFacing(t,e,n,s){return gi.subVectors(n,e),Vi.subVectors(t,e),gi.cross(Vi).dot(s)<0}set(t,e,n){return this.a.copy(t),this.b.copy(e),this.c.copy(n),this}setFromPointsAndIndices(t,e,n,s){return this.a.copy(t[e]),this.b.copy(t[n]),this.c.copy(t[s]),this}setFromAttributeAndIndices(t,e,n,s){return this.a.fromBufferAttribute(t,e),this.b.fromBufferAttribute(t,n),this.c.fromBufferAttribute(t,s),this}clone(){return new this.constructor().copy(this)}copy(t){return this.a.copy(t.a),this.b.copy(t.b),this.c.copy(t.c),this}getArea(){return gi.subVectors(this.c,this.b),Vi.subVectors(this.a,this.b),gi.cross(Vi).length()*.5}getMidpoint(t){return t.addVectors(this.a,this.b).add(this.c).multiplyScalar(1/3)}getNormal(t){return i.getNormal(this.a,this.b,this.c,t)}getPlane(t){return t.setFromCoplanarPoints(this.a,this.b,this.c)}getBarycoord(t,e){return i.getBarycoord(t,this.a,this.b,this.c,e)}getInterpolation(t,e,n,s,r){return i.getInterpolation(t,this.a,this.b,this.c,e,n,s,r)}containsPoint(t){return i.containsPoint(t,this.a,this.b,this.c)}isFrontFacing(t){return i.isFrontFacing(this.a,this.b,this.c,t)}intersectsBox(t){return t.intersectsTriangle(this)}closestPointToPoint(t,e){let n=this.a,s=this.b,r=this.c,o,a;dr.subVectors(s,n),fr.subVectors(r,n),kl.subVectors(t,n);let l=dr.dot(kl),c=fr.dot(kl);if(l<=0&&c<=0)return e.copy(n);Fl.subVectors(t,s);let h=dr.dot(Fl),u=fr.dot(Fl);if(h>=0&&u<=h)return e.copy(s);let d=l*u-h*c;if(d<=0&&l>=0&&h<=0)return o=l/(l-h),e.copy(n).addScaledVector(dr,o);Ol.subVectors(t,r);let f=dr.dot(Ol),g=fr.dot(Ol);if(g>=0&&f<=g)return e.copy(r);let x=f*c-l*g;if(x<=0&&c>=0&&g<=0)return a=c/(c-g),e.copy(n).addScaledVector(fr,a);let m=h*g-f*u;if(m<=0&&u-h>=0&&f-g>=0)return ju.subVectors(r,s),a=(u-h)/(u-h+(f-g)),e.copy(s).addScaledVector(ju,a);let p=1/(m+x+d);return o=x*p,a=d*p,e.copy(n).addScaledVector(dr,o).addScaledVector(fr,a)}equals(t){return t.a.equals(this.a)&&t.b.equals(this.b)&&t.c.equals(this.c)}},sf={aliceblue:15792383,antiquewhite:16444375,aqua:65535,aquamarine:8388564,azure:15794175,beige:16119260,bisque:16770244,black:0,blanchedalmond:16772045,blue:255,blueviolet:9055202,brown:10824234,burlywood:14596231,cadetblue:6266528,chartreuse:8388352,chocolate:13789470,coral:16744272,cornflowerblue:6591981,cornsilk:16775388,crimson:14423100,cyan:65535,darkblue:139,darkcyan:35723,darkgoldenrod:12092939,darkgray:11119017,darkgreen:25600,darkgrey:11119017,darkkhaki:12433259,darkmagenta:9109643,darkolivegreen:5597999,darkorange:16747520,darkorchid:10040012,darkred:9109504,darksalmon:15308410,darkseagreen:9419919,darkslateblue:4734347,darkslategray:3100495,darkslategrey:3100495,darkturquoise:52945,darkviolet:9699539,deeppink:16716947,deepskyblue:49151,dimgray:6908265,dimgrey:6908265,dodgerblue:2003199,firebrick:11674146,floralwhite:16775920,forestgreen:2263842,fuchsia:16711935,gainsboro:14474460,ghostwhite:16316671,gold:16766720,goldenrod:14329120,gray:8421504,green:32768,greenyellow:11403055,grey:8421504,honeydew:15794160,hotpink:16738740,indianred:13458524,indigo:4915330,ivory:16777200,khaki:15787660,lavender:15132410,lavenderblush:16773365,lawngreen:8190976,lemonchiffon:16775885,lightblue:11393254,lightcoral:15761536,lightcyan:14745599,lightgoldenrodyellow:16448210,lightgray:13882323,lightgreen:9498256,lightgrey:13882323,lightpink:16758465,lightsalmon:16752762,lightseagreen:2142890,lightskyblue:8900346,lightslategray:7833753,lightslategrey:7833753,lightsteelblue:11584734,lightyellow:16777184,lime:65280,limegreen:3329330,linen:16445670,magenta:16711935,maroon:8388608,mediumaquamarine:6737322,mediumblue:205,mediumorchid:12211667,mediumpurple:9662683,mediumseagreen:3978097,mediumslateblue:8087790,mediumspringgreen:64154,mediumturquoise:4772300,mediumvioletred:13047173,midnightblue:1644912,mintcream:16121850,mistyrose:16770273,moccasin:16770229,navajowhite:16768685,navy:128,oldlace:16643558,olive:8421376,olivedrab:7048739,orange:16753920,orangered:16729344,orchid:14315734,palegoldenrod:15657130,palegreen:10025880,paleturquoise:11529966,palevioletred:14381203,papayawhip:16773077,peachpuff:16767673,peru:13468991,pink:16761035,plum:14524637,powderblue:11591910,purple:8388736,rebeccapurple:6697881,red:16711680,rosybrown:12357519,royalblue:4286945,saddlebrown:9127187,salmon:16416882,sandybrown:16032864,seagreen:3050327,seashell:16774638,sienna:10506797,silver:12632256,skyblue:8900331,slateblue:6970061,slategray:7372944,slategrey:7372944,snow:16775930,springgreen:65407,steelblue:4620980,tan:13808780,teal:32896,thistle:14204888,tomato:16737095,turquoise:4251856,violet:15631086,wheat:16113331,white:16777215,whitesmoke:16119285,yellow:16776960,yellowgreen:10145074},os={h:0,s:0,l:0},ia={h:0,s:0,l:0};function Gl(i,t,e){return e<0&&(e+=1),e>1&&(e-=1),e<1/6?i+(t-i)*6*e:e<1/2?t:e<2/3?i+(t-i)*6*(2/3-e):i}var $t=class{constructor(t,e,n){return this.isColor=!0,this.r=1,this.g=1,this.b=1,this.set(t,e,n)}set(t,e,n){if(e===void 0&&n===void 0){let s=t;s&&s.isColor?this.copy(s):typeof s=="number"?this.setHex(s):typeof s=="string"&&this.setStyle(s)}else this.setRGB(t,e,n);return this}setScalar(t){return this.r=t,this.g=t,this.b=t,this}setHex(t,e=tn){return t=Math.floor(t),this.r=(t>>16&255)/255,this.g=(t>>8&255)/255,this.b=(t&255)/255,be.toWorkingColorSpace(this,e),this}setRGB(t,e,n,s=be.workingColorSpace){return this.r=t,this.g=e,this.b=n,be.toWorkingColorSpace(this,s),this}setHSL(t,e,n,s=be.workingColorSpace){if(t=fm(t,1),e=vn(e,0,1),n=vn(n,0,1),e===0)this.r=this.g=this.b=n;else{let r=n<=.5?n*(1+e):n+e-n*e,o=2*n-r;this.r=Gl(o,r,t+1/3),this.g=Gl(o,r,t),this.b=Gl(o,r,t-1/3)}return be.toWorkingColorSpace(this,s),this}setStyle(t,e=tn){function n(r){r!==void 0&&parseFloat(r)<1&&console.warn("THREE.Color: Alpha component of "+t+" will be ignored.")}let s;if(s=/^(\w+)\(([^\)]*)\)/.exec(t)){let r,o=s[1],a=s[2];switch(o){case"rgb":case"rgba":if(r=/^\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return n(r[4]),this.setRGB(Math.min(255,parseInt(r[1],10))/255,Math.min(255,parseInt(r[2],10))/255,Math.min(255,parseInt(r[3],10))/255,e);if(r=/^\s*(\d+)\%\s*,\s*(\d+)\%\s*,\s*(\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return n(r[4]),this.setRGB(Math.min(100,parseInt(r[1],10))/100,Math.min(100,parseInt(r[2],10))/100,Math.min(100,parseInt(r[3],10))/100,e);break;case"hsl":case"hsla":if(r=/^\s*(\d*\.?\d+)\s*,\s*(\d*\.?\d+)\%\s*,\s*(\d*\.?\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return n(r[4]),this.setHSL(parseFloat(r[1])/360,parseFloat(r[2])/100,parseFloat(r[3])/100,e);break;default:console.warn("THREE.Color: Unknown color model "+t)}}else if(s=/^\#([A-Fa-f\d]+)$/.exec(t)){let r=s[1],o=r.length;if(o===3)return this.setRGB(parseInt(r.charAt(0),16)/15,parseInt(r.charAt(1),16)/15,parseInt(r.charAt(2),16)/15,e);if(o===6)return this.setHex(parseInt(r,16),e);console.warn("THREE.Color: Invalid hex color "+t)}else if(t&&t.length>0)return this.setColorName(t,e);return this}setColorName(t,e=tn){let n=sf[t.toLowerCase()];return n!==void 0?this.setHex(n,e):console.warn("THREE.Color: Unknown color "+t),this}clone(){return new this.constructor(this.r,this.g,this.b)}copy(t){return this.r=t.r,this.g=t.g,this.b=t.b,this}copySRGBToLinear(t){return this.r=$i(t.r),this.g=$i(t.g),this.b=$i(t.b),this}copyLinearToSRGB(t){return this.r=Tr(t.r),this.g=Tr(t.g),this.b=Tr(t.b),this}convertSRGBToLinear(){return this.copySRGBToLinear(this),this}convertLinearToSRGB(){return this.copyLinearToSRGB(this),this}getHex(t=tn){return be.fromWorkingColorSpace(Pn.copy(this),t),Math.round(vn(Pn.r*255,0,255))*65536+Math.round(vn(Pn.g*255,0,255))*256+Math.round(vn(Pn.b*255,0,255))}getHexString(t=tn){return("000000"+this.getHex(t).toString(16)).slice(-6)}getHSL(t,e=be.workingColorSpace){be.fromWorkingColorSpace(Pn.copy(this),e);let n=Pn.r,s=Pn.g,r=Pn.b,o=Math.max(n,s,r),a=Math.min(n,s,r),l,c,h=(a+o)/2;if(a===o)l=0,c=0;else{let u=o-a;switch(c=h<=.5?u/(o+a):u/(2-o-a),o){case n:l=(s-r)/u+(s<r?6:0);break;case s:l=(r-n)/u+2;break;case r:l=(n-s)/u+4;break}l/=6}return t.h=l,t.s=c,t.l=h,t}getRGB(t,e=be.workingColorSpace){return be.fromWorkingColorSpace(Pn.copy(this),e),t.r=Pn.r,t.g=Pn.g,t.b=Pn.b,t}getStyle(t=tn){be.fromWorkingColorSpace(Pn.copy(this),t);let e=Pn.r,n=Pn.g,s=Pn.b;return t!==tn?`color(${t} ${e.toFixed(3)} ${n.toFixed(3)} ${s.toFixed(3)})`:`rgb(${Math.round(e*255)},${Math.round(n*255)},${Math.round(s*255)})`}offsetHSL(t,e,n){return this.getHSL(os),this.setHSL(os.h+t,os.s+e,os.l+n)}add(t){return this.r+=t.r,this.g+=t.g,this.b+=t.b,this}addColors(t,e){return this.r=t.r+e.r,this.g=t.g+e.g,this.b=t.b+e.b,this}addScalar(t){return this.r+=t,this.g+=t,this.b+=t,this}sub(t){return this.r=Math.max(0,this.r-t.r),this.g=Math.max(0,this.g-t.g),this.b=Math.max(0,this.b-t.b),this}multiply(t){return this.r*=t.r,this.g*=t.g,this.b*=t.b,this}multiplyScalar(t){return this.r*=t,this.g*=t,this.b*=t,this}lerp(t,e){return this.r+=(t.r-this.r)*e,this.g+=(t.g-this.g)*e,this.b+=(t.b-this.b)*e,this}lerpColors(t,e,n){return this.r=t.r+(e.r-t.r)*n,this.g=t.g+(e.g-t.g)*n,this.b=t.b+(e.b-t.b)*n,this}lerpHSL(t,e){this.getHSL(os),t.getHSL(ia);let n=Tl(os.h,ia.h,e),s=Tl(os.s,ia.s,e),r=Tl(os.l,ia.l,e);return this.setHSL(n,s,r),this}setFromVector3(t){return this.r=t.x,this.g=t.y,this.b=t.z,this}applyMatrix3(t){let e=this.r,n=this.g,s=this.b,r=t.elements;return this.r=r[0]*e+r[3]*n+r[6]*s,this.g=r[1]*e+r[4]*n+r[7]*s,this.b=r[2]*e+r[5]*n+r[8]*s,this}equals(t){return t.r===this.r&&t.g===this.g&&t.b===this.b}fromArray(t,e=0){return this.r=t[e],this.g=t[e+1],this.b=t[e+2],this}toArray(t=[],e=0){return t[e]=this.r,t[e+1]=this.g,t[e+2]=this.b,t}fromBufferAttribute(t,e){return this.r=t.getX(e),this.g=t.getY(e),this.b=t.getZ(e),this}toJSON(){return this.getHex()}*[Symbol.iterator](){yield this.r,yield this.g,yield this.b}},Pn=new $t;$t.NAMES=sf;var Am=0,Ii=class extends ms{static get type(){return"Material"}get type(){return this.constructor.type}set type(t){}constructor(){super(),this.isMaterial=!0,Object.defineProperty(this,"id",{value:Am++}),this.uuid=Yi(),this.name="",this.blending=us,this.side=ps,this.vertexColors=!1,this.opacity=1,this.transparent=!1,this.alphaHash=!1,this.blendSrc=rc,this.blendDst=oc,this.blendEquation=zs,this.blendSrcAlpha=null,this.blendDstAlpha=null,this.blendEquationAlpha=null,this.blendColor=new $t(0,0,0),this.blendAlpha=0,this.depthFunc=Rr,this.depthTest=!0,this.depthWrite=!0,this.stencilWriteMask=255,this.stencilFunc=zu,this.stencilRef=0,this.stencilFuncMask=255,this.stencilFail=sr,this.stencilZFail=sr,this.stencilZPass=sr,this.stencilWrite=!1,this.clippingPlanes=null,this.clipIntersection=!1,this.clipShadows=!1,this.shadowSide=null,this.colorWrite=!0,this.precision=null,this.polygonOffset=!1,this.polygonOffsetFactor=0,this.polygonOffsetUnits=0,this.dithering=!1,this.alphaToCoverage=!1,this.premultipliedAlpha=!1,this.forceSinglePass=!1,this.visible=!0,this.toneMapped=!0,this.userData={},this.version=0,this._alphaTest=0}get alphaTest(){return this._alphaTest}set alphaTest(t){this._alphaTest>0!=t>0&&this.version++,this._alphaTest=t}onBeforeRender(){}onBeforeCompile(){}customProgramCacheKey(){return this.onBeforeCompile.toString()}setValues(t){if(t!==void 0)for(let e in t){let n=t[e];if(n===void 0){console.warn(`THREE.Material: parameter '${e}' has value of undefined.`);continue}let s=this[e];if(s===void 0){console.warn(`THREE.Material: '${e}' is not a property of THREE.${this.type}.`);continue}s&&s.isColor?s.set(n):s&&s.isVector3&&n&&n.isVector3?s.copy(n):this[e]=n}}toJSON(t){let e=t===void 0||typeof t=="string";e&&(t={textures:{},images:{}});let n={metadata:{version:4.6,type:"Material",generator:"Material.toJSON"}};n.uuid=this.uuid,n.type=this.type,this.name!==""&&(n.name=this.name),this.color&&this.color.isColor&&(n.color=this.color.getHex()),this.roughness!==void 0&&(n.roughness=this.roughness),this.metalness!==void 0&&(n.metalness=this.metalness),this.sheen!==void 0&&(n.sheen=this.sheen),this.sheenColor&&this.sheenColor.isColor&&(n.sheenColor=this.sheenColor.getHex()),this.sheenRoughness!==void 0&&(n.sheenRoughness=this.sheenRoughness),this.emissive&&this.emissive.isColor&&(n.emissive=this.emissive.getHex()),this.emissiveIntensity!==void 0&&this.emissiveIntensity!==1&&(n.emissiveIntensity=this.emissiveIntensity),this.specular&&this.specular.isColor&&(n.specular=this.specular.getHex()),this.specularIntensity!==void 0&&(n.specularIntensity=this.specularIntensity),this.specularColor&&this.specularColor.isColor&&(n.specularColor=this.specularColor.getHex()),this.shininess!==void 0&&(n.shininess=this.shininess),this.clearcoat!==void 0&&(n.clearcoat=this.clearcoat),this.clearcoatRoughness!==void 0&&(n.clearcoatRoughness=this.clearcoatRoughness),this.clearcoatMap&&this.clearcoatMap.isTexture&&(n.clearcoatMap=this.clearcoatMap.toJSON(t).uuid),this.clearcoatRoughnessMap&&this.clearcoatRoughnessMap.isTexture&&(n.clearcoatRoughnessMap=this.clearcoatRoughnessMap.toJSON(t).uuid),this.clearcoatNormalMap&&this.clearcoatNormalMap.isTexture&&(n.clearcoatNormalMap=this.clearcoatNormalMap.toJSON(t).uuid,n.clearcoatNormalScale=this.clearcoatNormalScale.toArray()),this.dispersion!==void 0&&(n.dispersion=this.dispersion),this.iridescence!==void 0&&(n.iridescence=this.iridescence),this.iridescenceIOR!==void 0&&(n.iridescenceIOR=this.iridescenceIOR),this.iridescenceThicknessRange!==void 0&&(n.iridescenceThicknessRange=this.iridescenceThicknessRange),this.iridescenceMap&&this.iridescenceMap.isTexture&&(n.iridescenceMap=this.iridescenceMap.toJSON(t).uuid),this.iridescenceThicknessMap&&this.iridescenceThicknessMap.isTexture&&(n.iridescenceThicknessMap=this.iridescenceThicknessMap.toJSON(t).uuid),this.anisotropy!==void 0&&(n.anisotropy=this.anisotropy),this.anisotropyRotation!==void 0&&(n.anisotropyRotation=this.anisotropyRotation),this.anisotropyMap&&this.anisotropyMap.isTexture&&(n.anisotropyMap=this.anisotropyMap.toJSON(t).uuid),this.map&&this.map.isTexture&&(n.map=this.map.toJSON(t).uuid),this.matcap&&this.matcap.isTexture&&(n.matcap=this.matcap.toJSON(t).uuid),this.alphaMap&&this.alphaMap.isTexture&&(n.alphaMap=this.alphaMap.toJSON(t).uuid),this.lightMap&&this.lightMap.isTexture&&(n.lightMap=this.lightMap.toJSON(t).uuid,n.lightMapIntensity=this.lightMapIntensity),this.aoMap&&this.aoMap.isTexture&&(n.aoMap=this.aoMap.toJSON(t).uuid,n.aoMapIntensity=this.aoMapIntensity),this.bumpMap&&this.bumpMap.isTexture&&(n.bumpMap=this.bumpMap.toJSON(t).uuid,n.bumpScale=this.bumpScale),this.normalMap&&this.normalMap.isTexture&&(n.normalMap=this.normalMap.toJSON(t).uuid,n.normalMapType=this.normalMapType,n.normalScale=this.normalScale.toArray()),this.displacementMap&&this.displacementMap.isTexture&&(n.displacementMap=this.displacementMap.toJSON(t).uuid,n.displacementScale=this.displacementScale,n.displacementBias=this.displacementBias),this.roughnessMap&&this.roughnessMap.isTexture&&(n.roughnessMap=this.roughnessMap.toJSON(t).uuid),this.metalnessMap&&this.metalnessMap.isTexture&&(n.metalnessMap=this.metalnessMap.toJSON(t).uuid),this.emissiveMap&&this.emissiveMap.isTexture&&(n.emissiveMap=this.emissiveMap.toJSON(t).uuid),this.specularMap&&this.specularMap.isTexture&&(n.specularMap=this.specularMap.toJSON(t).uuid),this.specularIntensityMap&&this.specularIntensityMap.isTexture&&(n.specularIntensityMap=this.specularIntensityMap.toJSON(t).uuid),this.specularColorMap&&this.specularColorMap.isTexture&&(n.specularColorMap=this.specularColorMap.toJSON(t).uuid),this.envMap&&this.envMap.isTexture&&(n.envMap=this.envMap.toJSON(t).uuid,this.combine!==void 0&&(n.combine=this.combine)),this.envMapRotation!==void 0&&(n.envMapRotation=this.envMapRotation.toArray()),this.envMapIntensity!==void 0&&(n.envMapIntensity=this.envMapIntensity),this.reflectivity!==void 0&&(n.reflectivity=this.reflectivity),this.refractionRatio!==void 0&&(n.refractionRatio=this.refractionRatio),this.gradientMap&&this.gradientMap.isTexture&&(n.gradientMap=this.gradientMap.toJSON(t).uuid),this.transmission!==void 0&&(n.transmission=this.transmission),this.transmissionMap&&this.transmissionMap.isTexture&&(n.transmissionMap=this.transmissionMap.toJSON(t).uuid),this.thickness!==void 0&&(n.thickness=this.thickness),this.thicknessMap&&this.thicknessMap.isTexture&&(n.thicknessMap=this.thicknessMap.toJSON(t).uuid),this.attenuationDistance!==void 0&&this.attenuationDistance!==1/0&&(n.attenuationDistance=this.attenuationDistance),this.attenuationColor!==void 0&&(n.attenuationColor=this.attenuationColor.getHex()),this.size!==void 0&&(n.size=this.size),this.shadowSide!==null&&(n.shadowSide=this.shadowSide),this.sizeAttenuation!==void 0&&(n.sizeAttenuation=this.sizeAttenuation),this.blending!==us&&(n.blending=this.blending),this.side!==ps&&(n.side=this.side),this.vertexColors===!0&&(n.vertexColors=!0),this.opacity<1&&(n.opacity=this.opacity),this.transparent===!0&&(n.transparent=!0),this.blendSrc!==rc&&(n.blendSrc=this.blendSrc),this.blendDst!==oc&&(n.blendDst=this.blendDst),this.blendEquation!==zs&&(n.blendEquation=this.blendEquation),this.blendSrcAlpha!==null&&(n.blendSrcAlpha=this.blendSrcAlpha),this.blendDstAlpha!==null&&(n.blendDstAlpha=this.blendDstAlpha),this.blendEquationAlpha!==null&&(n.blendEquationAlpha=this.blendEquationAlpha),this.blendColor&&this.blendColor.isColor&&(n.blendColor=this.blendColor.getHex()),this.blendAlpha!==0&&(n.blendAlpha=this.blendAlpha),this.depthFunc!==Rr&&(n.depthFunc=this.depthFunc),this.depthTest===!1&&(n.depthTest=this.depthTest),this.depthWrite===!1&&(n.depthWrite=this.depthWrite),this.colorWrite===!1&&(n.colorWrite=this.colorWrite),this.stencilWriteMask!==255&&(n.stencilWriteMask=this.stencilWriteMask),this.stencilFunc!==zu&&(n.stencilFunc=this.stencilFunc),this.stencilRef!==0&&(n.stencilRef=this.stencilRef),this.stencilFuncMask!==255&&(n.stencilFuncMask=this.stencilFuncMask),this.stencilFail!==sr&&(n.stencilFail=this.stencilFail),this.stencilZFail!==sr&&(n.stencilZFail=this.stencilZFail),this.stencilZPass!==sr&&(n.stencilZPass=this.stencilZPass),this.stencilWrite===!0&&(n.stencilWrite=this.stencilWrite),this.rotation!==void 0&&this.rotation!==0&&(n.rotation=this.rotation),this.polygonOffset===!0&&(n.polygonOffset=!0),this.polygonOffsetFactor!==0&&(n.polygonOffsetFactor=this.polygonOffsetFactor),this.polygonOffsetUnits!==0&&(n.polygonOffsetUnits=this.polygonOffsetUnits),this.linewidth!==void 0&&this.linewidth!==1&&(n.linewidth=this.linewidth),this.dashSize!==void 0&&(n.dashSize=this.dashSize),this.gapSize!==void 0&&(n.gapSize=this.gapSize),this.scale!==void 0&&(n.scale=this.scale),this.dithering===!0&&(n.dithering=!0),this.alphaTest>0&&(n.alphaTest=this.alphaTest),this.alphaHash===!0&&(n.alphaHash=!0),this.alphaToCoverage===!0&&(n.alphaToCoverage=!0),this.premultipliedAlpha===!0&&(n.premultipliedAlpha=!0),this.forceSinglePass===!0&&(n.forceSinglePass=!0),this.wireframe===!0&&(n.wireframe=!0),this.wireframeLinewidth>1&&(n.wireframeLinewidth=this.wireframeLinewidth),this.wireframeLinecap!=="round"&&(n.wireframeLinecap=this.wireframeLinecap),this.wireframeLinejoin!=="round"&&(n.wireframeLinejoin=this.wireframeLinejoin),this.flatShading===!0&&(n.flatShading=!0),this.visible===!1&&(n.visible=!1),this.toneMapped===!1&&(n.toneMapped=!1),this.fog===!1&&(n.fog=!1),Object.keys(this.userData).length>0&&(n.userData=this.userData);function s(r){let o=[];for(let a in r){let l=r[a];delete l.metadata,o.push(l)}return o}if(e){let r=s(t.textures),o=s(t.images);r.length>0&&(n.textures=r),o.length>0&&(n.images=o)}return n}clone(){return new this.constructor().copy(this)}copy(t){this.name=t.name,this.blending=t.blending,this.side=t.side,this.vertexColors=t.vertexColors,this.opacity=t.opacity,this.transparent=t.transparent,this.blendSrc=t.blendSrc,this.blendDst=t.blendDst,this.blendEquation=t.blendEquation,this.blendSrcAlpha=t.blendSrcAlpha,this.blendDstAlpha=t.blendDstAlpha,this.blendEquationAlpha=t.blendEquationAlpha,this.blendColor.copy(t.blendColor),this.blendAlpha=t.blendAlpha,this.depthFunc=t.depthFunc,this.depthTest=t.depthTest,this.depthWrite=t.depthWrite,this.stencilWriteMask=t.stencilWriteMask,this.stencilFunc=t.stencilFunc,this.stencilRef=t.stencilRef,this.stencilFuncMask=t.stencilFuncMask,this.stencilFail=t.stencilFail,this.stencilZFail=t.stencilZFail,this.stencilZPass=t.stencilZPass,this.stencilWrite=t.stencilWrite;let e=t.clippingPlanes,n=null;if(e!==null){let s=e.length;n=new Array(s);for(let r=0;r!==s;++r)n[r]=e[r].clone()}return this.clippingPlanes=n,this.clipIntersection=t.clipIntersection,this.clipShadows=t.clipShadows,this.shadowSide=t.shadowSide,this.colorWrite=t.colorWrite,this.precision=t.precision,this.polygonOffset=t.polygonOffset,this.polygonOffsetFactor=t.polygonOffsetFactor,this.polygonOffsetUnits=t.polygonOffsetUnits,this.dithering=t.dithering,this.alphaTest=t.alphaTest,this.alphaHash=t.alphaHash,this.alphaToCoverage=t.alphaToCoverage,this.premultipliedAlpha=t.premultipliedAlpha,this.forceSinglePass=t.forceSinglePass,this.visible=t.visible,this.toneMapped=t.toneMapped,this.userData=JSON.parse(JSON.stringify(t.userData)),this}dispose(){this.dispatchEvent({type:"dispose"})}set needsUpdate(t){t===!0&&this.version++}onBuild(){console.warn("Material: onBuild() has been removed.")}},Ae=class extends Ii{static get type(){return"MeshBasicMaterial"}constructor(t){super(),this.isMeshBasicMaterial=!0,this.color=new $t(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new xn,this.combine=Wd,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.fog=!0,this.setValues(t)}copy(t){return super.copy(t),this.color.copy(t.color),this.map=t.map,this.lightMap=t.lightMap,this.lightMapIntensity=t.lightMapIntensity,this.aoMap=t.aoMap,this.aoMapIntensity=t.aoMapIntensity,this.specularMap=t.specularMap,this.alphaMap=t.alphaMap,this.envMap=t.envMap,this.envMapRotation.copy(t.envMapRotation),this.combine=t.combine,this.reflectivity=t.reflectivity,this.refractionRatio=t.refractionRatio,this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this.wireframeLinecap=t.wireframeLinecap,this.wireframeLinejoin=t.wireframeLinejoin,this.fog=t.fog,this}};var on=new L,sa=new Q,we=class{constructor(t,e,n=!1){if(Array.isArray(t))throw new TypeError("THREE.BufferAttribute: array should be a Typed Array.");this.isBufferAttribute=!0,this.name="",this.array=t,this.itemSize=e,this.count=t!==void 0?t.length/e:0,this.normalized=n,this.usage=Wc,this.updateRanges=[],this.gpuType=Ci,this.version=0}onUploadCallback(){}set needsUpdate(t){t===!0&&this.version++}setUsage(t){return this.usage=t,this}addUpdateRange(t,e){this.updateRanges.push({start:t,count:e})}clearUpdateRanges(){this.updateRanges.length=0}copy(t){return this.name=t.name,this.array=new t.array.constructor(t.array),this.itemSize=t.itemSize,this.count=t.count,this.normalized=t.normalized,this.usage=t.usage,this.gpuType=t.gpuType,this}copyAt(t,e,n){t*=this.itemSize,n*=e.itemSize;for(let s=0,r=this.itemSize;s<r;s++)this.array[t+s]=e.array[n+s];return this}copyArray(t){return this.array.set(t),this}applyMatrix3(t){if(this.itemSize===2)for(let e=0,n=this.count;e<n;e++)sa.fromBufferAttribute(this,e),sa.applyMatrix3(t),this.setXY(e,sa.x,sa.y);else if(this.itemSize===3)for(let e=0,n=this.count;e<n;e++)on.fromBufferAttribute(this,e),on.applyMatrix3(t),this.setXYZ(e,on.x,on.y,on.z);return this}applyMatrix4(t){for(let e=0,n=this.count;e<n;e++)on.fromBufferAttribute(this,e),on.applyMatrix4(t),this.setXYZ(e,on.x,on.y,on.z);return this}applyNormalMatrix(t){for(let e=0,n=this.count;e<n;e++)on.fromBufferAttribute(this,e),on.applyNormalMatrix(t),this.setXYZ(e,on.x,on.y,on.z);return this}transformDirection(t){for(let e=0,n=this.count;e<n;e++)on.fromBufferAttribute(this,e),on.transformDirection(t),this.setXYZ(e,on.x,on.y,on.z);return this}set(t,e=0){return this.array.set(t,e),this}getComponent(t,e){let n=this.array[t*this.itemSize+e];return this.normalized&&(n=Ri(n,this.array)),n}setComponent(t,e,n){return this.normalized&&(n=Fe(n,this.array)),this.array[t*this.itemSize+e]=n,this}getX(t){let e=this.array[t*this.itemSize];return this.normalized&&(e=Ri(e,this.array)),e}setX(t,e){return this.normalized&&(e=Fe(e,this.array)),this.array[t*this.itemSize]=e,this}getY(t){let e=this.array[t*this.itemSize+1];return this.normalized&&(e=Ri(e,this.array)),e}setY(t,e){return this.normalized&&(e=Fe(e,this.array)),this.array[t*this.itemSize+1]=e,this}getZ(t){let e=this.array[t*this.itemSize+2];return this.normalized&&(e=Ri(e,this.array)),e}setZ(t,e){return this.normalized&&(e=Fe(e,this.array)),this.array[t*this.itemSize+2]=e,this}getW(t){let e=this.array[t*this.itemSize+3];return this.normalized&&(e=Ri(e,this.array)),e}setW(t,e){return this.normalized&&(e=Fe(e,this.array)),this.array[t*this.itemSize+3]=e,this}setXY(t,e,n){return t*=this.itemSize,this.normalized&&(e=Fe(e,this.array),n=Fe(n,this.array)),this.array[t+0]=e,this.array[t+1]=n,this}setXYZ(t,e,n,s){return t*=this.itemSize,this.normalized&&(e=Fe(e,this.array),n=Fe(n,this.array),s=Fe(s,this.array)),this.array[t+0]=e,this.array[t+1]=n,this.array[t+2]=s,this}setXYZW(t,e,n,s,r){return t*=this.itemSize,this.normalized&&(e=Fe(e,this.array),n=Fe(n,this.array),s=Fe(s,this.array),r=Fe(r,this.array)),this.array[t+0]=e,this.array[t+1]=n,this.array[t+2]=s,this.array[t+3]=r,this}onUpload(t){return this.onUploadCallback=t,this}clone(){return new this.constructor(this.array,this.itemSize).copy(this)}toJSON(){let t={itemSize:this.itemSize,type:this.array.constructor.name,array:Array.from(this.array),normalized:this.normalized};return this.name!==""&&(t.name=this.name),this.usage!==Wc&&(t.usage=this.usage),t}};var Na=class extends we{constructor(t,e,n){super(new Uint16Array(t),e,n)}};var za=class extends we{constructor(t,e,n){super(new Uint32Array(t),e,n)}};var ae=class extends we{constructor(t,e,n){super(new Float32Array(t),e,n)}},Rm=0,ri=new ne,Wl=new cn,pr=new L,Qn=new xi,so=new xi,gn=new L,Oe=class i extends ms{constructor(){super(),this.isBufferGeometry=!0,Object.defineProperty(this,"id",{value:Rm++}),this.uuid=Yi(),this.name="",this.type="BufferGeometry",this.index=null,this.indirect=null,this.attributes={},this.morphAttributes={},this.morphTargetsRelative=!1,this.groups=[],this.boundingBox=null,this.boundingSphere=null,this.drawRange={start:0,count:1/0},this.userData={}}getIndex(){return this.index}setIndex(t){return Array.isArray(t)?this.index=new(nf(t)?za:Na)(t,1):this.index=t,this}setIndirect(t){return this.indirect=t,this}getIndirect(){return this.indirect}getAttribute(t){return this.attributes[t]}setAttribute(t,e){return this.attributes[t]=e,this}deleteAttribute(t){return delete this.attributes[t],this}hasAttribute(t){return this.attributes[t]!==void 0}addGroup(t,e,n=0){this.groups.push({start:t,count:e,materialIndex:n})}clearGroups(){this.groups=[]}setDrawRange(t,e){this.drawRange.start=t,this.drawRange.count=e}applyMatrix4(t){let e=this.attributes.position;e!==void 0&&(e.applyMatrix4(t),e.needsUpdate=!0);let n=this.attributes.normal;if(n!==void 0){let r=new ue().getNormalMatrix(t);n.applyNormalMatrix(r),n.needsUpdate=!0}let s=this.attributes.tangent;return s!==void 0&&(s.transformDirection(t),s.needsUpdate=!0),this.boundingBox!==null&&this.computeBoundingBox(),this.boundingSphere!==null&&this.computeBoundingSphere(),this}applyQuaternion(t){return ri.makeRotationFromQuaternion(t),this.applyMatrix4(ri),this}rotateX(t){return ri.makeRotationX(t),this.applyMatrix4(ri),this}rotateY(t){return ri.makeRotationY(t),this.applyMatrix4(ri),this}rotateZ(t){return ri.makeRotationZ(t),this.applyMatrix4(ri),this}translate(t,e,n){return ri.makeTranslation(t,e,n),this.applyMatrix4(ri),this}scale(t,e,n){return ri.makeScale(t,e,n),this.applyMatrix4(ri),this}lookAt(t){return Wl.lookAt(t),Wl.updateMatrix(),this.applyMatrix4(Wl.matrix),this}center(){return this.computeBoundingBox(),this.boundingBox.getCenter(pr).negate(),this.translate(pr.x,pr.y,pr.z),this}setFromPoints(t){let e=this.getAttribute("position");if(e===void 0){let n=[];for(let s=0,r=t.length;s<r;s++){let o=t[s];n.push(o.x,o.y,o.z||0)}this.setAttribute("position",new ae(n,3))}else{for(let n=0,s=e.count;n<s;n++){let r=t[n];e.setXYZ(n,r.x,r.y,r.z||0)}t.length>e.count&&console.warn("THREE.BufferGeometry: Buffer size too small for points data. Use .dispose() and create a new geometry."),e.needsUpdate=!0}return this}computeBoundingBox(){this.boundingBox===null&&(this.boundingBox=new xi);let t=this.attributes.position,e=this.morphAttributes.position;if(t&&t.isGLBufferAttribute){console.error("THREE.BufferGeometry.computeBoundingBox(): GLBufferAttribute requires a manual bounding box.",this),this.boundingBox.set(new L(-1/0,-1/0,-1/0),new L(1/0,1/0,1/0));return}if(t!==void 0){if(this.boundingBox.setFromBufferAttribute(t),e)for(let n=0,s=e.length;n<s;n++){let r=e[n];Qn.setFromBufferAttribute(r),this.morphTargetsRelative?(gn.addVectors(this.boundingBox.min,Qn.min),this.boundingBox.expandByPoint(gn),gn.addVectors(this.boundingBox.max,Qn.max),this.boundingBox.expandByPoint(gn)):(this.boundingBox.expandByPoint(Qn.min),this.boundingBox.expandByPoint(Qn.max))}}else this.boundingBox.makeEmpty();(isNaN(this.boundingBox.min.x)||isNaN(this.boundingBox.min.y)||isNaN(this.boundingBox.min.z))&&console.error('THREE.BufferGeometry.computeBoundingBox(): Computed min/max have NaN values. The "position" attribute is likely to have NaN values.',this)}computeBoundingSphere(){this.boundingSphere===null&&(this.boundingSphere=new gs);let t=this.attributes.position,e=this.morphAttributes.position;if(t&&t.isGLBufferAttribute){console.error("THREE.BufferGeometry.computeBoundingSphere(): GLBufferAttribute requires a manual bounding sphere.",this),this.boundingSphere.set(new L,1/0);return}if(t){let n=this.boundingSphere.center;if(Qn.setFromBufferAttribute(t),e)for(let r=0,o=e.length;r<o;r++){let a=e[r];so.setFromBufferAttribute(a),this.morphTargetsRelative?(gn.addVectors(Qn.min,so.min),Qn.expandByPoint(gn),gn.addVectors(Qn.max,so.max),Qn.expandByPoint(gn)):(Qn.expandByPoint(so.min),Qn.expandByPoint(so.max))}Qn.getCenter(n);let s=0;for(let r=0,o=t.count;r<o;r++)gn.fromBufferAttribute(t,r),s=Math.max(s,n.distanceToSquared(gn));if(e)for(let r=0,o=e.length;r<o;r++){let a=e[r],l=this.morphTargetsRelative;for(let c=0,h=a.count;c<h;c++)gn.fromBufferAttribute(a,c),l&&(pr.fromBufferAttribute(t,c),gn.add(pr)),s=Math.max(s,n.distanceToSquared(gn))}this.boundingSphere.radius=Math.sqrt(s),isNaN(this.boundingSphere.radius)&&console.error('THREE.BufferGeometry.computeBoundingSphere(): Computed radius is NaN. The "position" attribute is likely to have NaN values.',this)}}computeTangents(){let t=this.index,e=this.attributes;if(t===null||e.position===void 0||e.normal===void 0||e.uv===void 0){console.error("THREE.BufferGeometry: .computeTangents() failed. Missing required attributes (index, position, normal or uv)");return}let n=e.position,s=e.normal,r=e.uv;this.hasAttribute("tangent")===!1&&this.setAttribute("tangent",new we(new Float32Array(4*n.count),4));let o=this.getAttribute("tangent"),a=[],l=[];for(let P=0;P<n.count;P++)a[P]=new L,l[P]=new L;let c=new L,h=new L,u=new L,d=new Q,f=new Q,g=new Q,x=new L,m=new L;function p(P,M,y){c.fromBufferAttribute(n,P),h.fromBufferAttribute(n,M),u.fromBufferAttribute(n,y),d.fromBufferAttribute(r,P),f.fromBufferAttribute(r,M),g.fromBufferAttribute(r,y),h.sub(c),u.sub(c),f.sub(d),g.sub(d);let E=1/(f.x*g.y-g.x*f.y);isFinite(E)&&(x.copy(h).multiplyScalar(g.y).addScaledVector(u,-f.y).multiplyScalar(E),m.copy(u).multiplyScalar(f.x).addScaledVector(h,-g.x).multiplyScalar(E),a[P].add(x),a[M].add(x),a[y].add(x),l[P].add(m),l[M].add(m),l[y].add(m))}let v=this.groups;v.length===0&&(v=[{start:0,count:t.count}]);for(let P=0,M=v.length;P<M;++P){let y=v[P],E=y.start,k=y.count;for(let F=E,H=E+k;F<H;F+=3)p(t.getX(F+0),t.getX(F+1),t.getX(F+2))}let b=new L,_=new L,N=new L,T=new L;function C(P){N.fromBufferAttribute(s,P),T.copy(N);let M=a[P];b.copy(M),b.sub(N.multiplyScalar(N.dot(M))).normalize(),_.crossVectors(T,M);let E=_.dot(l[P])<0?-1:1;o.setXYZW(P,b.x,b.y,b.z,E)}for(let P=0,M=v.length;P<M;++P){let y=v[P],E=y.start,k=y.count;for(let F=E,H=E+k;F<H;F+=3)C(t.getX(F+0)),C(t.getX(F+1)),C(t.getX(F+2))}}computeVertexNormals(){let t=this.index,e=this.getAttribute("position");if(e!==void 0){let n=this.getAttribute("normal");if(n===void 0)n=new we(new Float32Array(e.count*3),3),this.setAttribute("normal",n);else for(let d=0,f=n.count;d<f;d++)n.setXYZ(d,0,0,0);let s=new L,r=new L,o=new L,a=new L,l=new L,c=new L,h=new L,u=new L;if(t)for(let d=0,f=t.count;d<f;d+=3){let g=t.getX(d+0),x=t.getX(d+1),m=t.getX(d+2);s.fromBufferAttribute(e,g),r.fromBufferAttribute(e,x),o.fromBufferAttribute(e,m),h.subVectors(o,r),u.subVectors(s,r),h.cross(u),a.fromBufferAttribute(n,g),l.fromBufferAttribute(n,x),c.fromBufferAttribute(n,m),a.add(h),l.add(h),c.add(h),n.setXYZ(g,a.x,a.y,a.z),n.setXYZ(x,l.x,l.y,l.z),n.setXYZ(m,c.x,c.y,c.z)}else for(let d=0,f=e.count;d<f;d+=3)s.fromBufferAttribute(e,d+0),r.fromBufferAttribute(e,d+1),o.fromBufferAttribute(e,d+2),h.subVectors(o,r),u.subVectors(s,r),h.cross(u),n.setXYZ(d+0,h.x,h.y,h.z),n.setXYZ(d+1,h.x,h.y,h.z),n.setXYZ(d+2,h.x,h.y,h.z);this.normalizeNormals(),n.needsUpdate=!0}}normalizeNormals(){let t=this.attributes.normal;for(let e=0,n=t.count;e<n;e++)gn.fromBufferAttribute(t,e),gn.normalize(),t.setXYZ(e,gn.x,gn.y,gn.z)}toNonIndexed(){function t(a,l){let c=a.array,h=a.itemSize,u=a.normalized,d=new c.constructor(l.length*h),f=0,g=0;for(let x=0,m=l.length;x<m;x++){a.isInterleavedBufferAttribute?f=l[x]*a.data.stride+a.offset:f=l[x]*h;for(let p=0;p<h;p++)d[g++]=c[f++]}return new we(d,h,u)}if(this.index===null)return console.warn("THREE.BufferGeometry.toNonIndexed(): BufferGeometry is already non-indexed."),this;let e=new i,n=this.index.array,s=this.attributes;for(let a in s){let l=s[a],c=t(l,n);e.setAttribute(a,c)}let r=this.morphAttributes;for(let a in r){let l=[],c=r[a];for(let h=0,u=c.length;h<u;h++){let d=c[h],f=t(d,n);l.push(f)}e.morphAttributes[a]=l}e.morphTargetsRelative=this.morphTargetsRelative;let o=this.groups;for(let a=0,l=o.length;a<l;a++){let c=o[a];e.addGroup(c.start,c.count,c.materialIndex)}return e}toJSON(){let t={metadata:{version:4.6,type:"BufferGeometry",generator:"BufferGeometry.toJSON"}};if(t.uuid=this.uuid,t.type=this.type,this.name!==""&&(t.name=this.name),Object.keys(this.userData).length>0&&(t.userData=this.userData),this.parameters!==void 0){let l=this.parameters;for(let c in l)l[c]!==void 0&&(t[c]=l[c]);return t}t.data={attributes:{}};let e=this.index;e!==null&&(t.data.index={type:e.array.constructor.name,array:Array.prototype.slice.call(e.array)});let n=this.attributes;for(let l in n){let c=n[l];t.data.attributes[l]=c.toJSON(t.data)}let s={},r=!1;for(let l in this.morphAttributes){let c=this.morphAttributes[l],h=[];for(let u=0,d=c.length;u<d;u++){let f=c[u];h.push(f.toJSON(t.data))}h.length>0&&(s[l]=h,r=!0)}r&&(t.data.morphAttributes=s,t.data.morphTargetsRelative=this.morphTargetsRelative);let o=this.groups;o.length>0&&(t.data.groups=JSON.parse(JSON.stringify(o)));let a=this.boundingSphere;return a!==null&&(t.data.boundingSphere={center:a.center.toArray(),radius:a.radius}),t}clone(){return new this.constructor().copy(this)}copy(t){this.index=null,this.attributes={},this.morphAttributes={},this.groups=[],this.boundingBox=null,this.boundingSphere=null;let e={};this.name=t.name;let n=t.index;n!==null&&this.setIndex(n.clone(e));let s=t.attributes;for(let c in s){let h=s[c];this.setAttribute(c,h.clone(e))}let r=t.morphAttributes;for(let c in r){let h=[],u=r[c];for(let d=0,f=u.length;d<f;d++)h.push(u[d].clone(e));this.morphAttributes[c]=h}this.morphTargetsRelative=t.morphTargetsRelative;let o=t.groups;for(let c=0,h=o.length;c<h;c++){let u=o[c];this.addGroup(u.start,u.count,u.materialIndex)}let a=t.boundingBox;a!==null&&(this.boundingBox=a.clone());let l=t.boundingSphere;return l!==null&&(this.boundingSphere=l.clone()),this.drawRange.start=t.drawRange.start,this.drawRange.count=t.drawRange.count,this.userData=t.userData,this}dispose(){this.dispatchEvent({type:"dispose"})}},Qu=new ne,Ps=new _o,ra=new gs,td=new L,oa=new L,aa=new L,la=new L,Xl=new L,ca=new L,ed=new L,ha=new L,_t=class extends cn{constructor(t=new Oe,e=new Ae){super(),this.isMesh=!0,this.type="Mesh",this.geometry=t,this.material=e,this.updateMorphTargets()}copy(t,e){return super.copy(t,e),t.morphTargetInfluences!==void 0&&(this.morphTargetInfluences=t.morphTargetInfluences.slice()),t.morphTargetDictionary!==void 0&&(this.morphTargetDictionary=Object.assign({},t.morphTargetDictionary)),this.material=Array.isArray(t.material)?t.material.slice():t.material,this.geometry=t.geometry,this}updateMorphTargets(){let e=this.geometry.morphAttributes,n=Object.keys(e);if(n.length>0){let s=e[n[0]];if(s!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let r=0,o=s.length;r<o;r++){let a=s[r].name||String(r);this.morphTargetInfluences.push(0),this.morphTargetDictionary[a]=r}}}}getVertexPosition(t,e){let n=this.geometry,s=n.attributes.position,r=n.morphAttributes.position,o=n.morphTargetsRelative;e.fromBufferAttribute(s,t);let a=this.morphTargetInfluences;if(r&&a){ca.set(0,0,0);for(let l=0,c=r.length;l<c;l++){let h=a[l],u=r[l];h!==0&&(Xl.fromBufferAttribute(u,t),o?ca.addScaledVector(Xl,h):ca.addScaledVector(Xl.sub(e),h))}e.add(ca)}return e}raycast(t,e){let n=this.geometry,s=this.material,r=this.matrixWorld;s!==void 0&&(n.boundingSphere===null&&n.computeBoundingSphere(),ra.copy(n.boundingSphere),ra.applyMatrix4(r),Ps.copy(t.ray).recast(t.near),!(ra.containsPoint(Ps.origin)===!1&&(Ps.intersectSphere(ra,td)===null||Ps.origin.distanceToSquared(td)>(t.far-t.near)**2))&&(Qu.copy(r).invert(),Ps.copy(t.ray).applyMatrix4(Qu),!(n.boundingBox!==null&&Ps.intersectsBox(n.boundingBox)===!1)&&this._computeIntersections(t,e,Ps)))}_computeIntersections(t,e,n){let s,r=this.geometry,o=this.material,a=r.index,l=r.attributes.position,c=r.attributes.uv,h=r.attributes.uv1,u=r.attributes.normal,d=r.groups,f=r.drawRange;if(a!==null)if(Array.isArray(o))for(let g=0,x=d.length;g<x;g++){let m=d[g],p=o[m.materialIndex],v=Math.max(m.start,f.start),b=Math.min(a.count,Math.min(m.start+m.count,f.start+f.count));for(let _=v,N=b;_<N;_+=3){let T=a.getX(_),C=a.getX(_+1),P=a.getX(_+2);s=ua(this,p,t,n,c,h,u,T,C,P),s&&(s.faceIndex=Math.floor(_/3),s.face.materialIndex=m.materialIndex,e.push(s))}}else{let g=Math.max(0,f.start),x=Math.min(a.count,f.start+f.count);for(let m=g,p=x;m<p;m+=3){let v=a.getX(m),b=a.getX(m+1),_=a.getX(m+2);s=ua(this,o,t,n,c,h,u,v,b,_),s&&(s.faceIndex=Math.floor(m/3),e.push(s))}}else if(l!==void 0)if(Array.isArray(o))for(let g=0,x=d.length;g<x;g++){let m=d[g],p=o[m.materialIndex],v=Math.max(m.start,f.start),b=Math.min(l.count,Math.min(m.start+m.count,f.start+f.count));for(let _=v,N=b;_<N;_+=3){let T=_,C=_+1,P=_+2;s=ua(this,p,t,n,c,h,u,T,C,P),s&&(s.faceIndex=Math.floor(_/3),s.face.materialIndex=m.materialIndex,e.push(s))}}else{let g=Math.max(0,f.start),x=Math.min(l.count,f.start+f.count);for(let m=g,p=x;m<p;m+=3){let v=m,b=m+1,_=m+2;s=ua(this,o,t,n,c,h,u,v,b,_),s&&(s.faceIndex=Math.floor(m/3),e.push(s))}}}};function Cm(i,t,e,n,s,r,o,a){let l;if(t.side===ln?l=n.intersectTriangle(o,r,s,!0,a):l=n.intersectTriangle(s,r,o,t.side===ps,a),l===null)return null;ha.copy(a),ha.applyMatrix4(i.matrixWorld);let c=e.ray.origin.distanceTo(ha);return c<e.near||c>e.far?null:{distance:c,point:ha.clone(),object:i}}function ua(i,t,e,n,s,r,o,a,l,c){i.getVertexPosition(a,oa),i.getVertexPosition(l,aa),i.getVertexPosition(c,la);let h=Cm(i,t,e,n,oa,aa,la,ed);if(h){let u=new L;cs.getBarycoord(ed,oa,aa,la,u),s&&(h.uv=cs.getInterpolatedAttribute(s,a,l,c,u,new Q)),r&&(h.uv1=cs.getInterpolatedAttribute(r,a,l,c,u,new Q)),o&&(h.normal=cs.getInterpolatedAttribute(o,a,l,c,u,new L),h.normal.dot(n.direction)>0&&h.normal.multiplyScalar(-1));let d={a,b:l,c,normal:new L,materialIndex:0};cs.getNormal(oa,aa,la,d.normal),h.face=d,h.barycoord=u}return h}var Ze=class i extends Oe{constructor(t=1,e=1,n=1,s=1,r=1,o=1){super(),this.type="BoxGeometry",this.parameters={width:t,height:e,depth:n,widthSegments:s,heightSegments:r,depthSegments:o};let a=this;s=Math.floor(s),r=Math.floor(r),o=Math.floor(o);let l=[],c=[],h=[],u=[],d=0,f=0;g("z","y","x",-1,-1,n,e,t,o,r,0),g("z","y","x",1,-1,n,e,-t,o,r,1),g("x","z","y",1,1,t,n,e,s,o,2),g("x","z","y",1,-1,t,n,-e,s,o,3),g("x","y","z",1,-1,t,e,n,s,r,4),g("x","y","z",-1,-1,t,e,-n,s,r,5),this.setIndex(l),this.setAttribute("position",new ae(c,3)),this.setAttribute("normal",new ae(h,3)),this.setAttribute("uv",new ae(u,2));function g(x,m,p,v,b,_,N,T,C,P,M){let y=_/C,E=N/P,k=_/2,F=N/2,H=T/2,$=C+1,X=P+1,lt=0,Y=0,yt=new L;for(let Rt=0;Rt<X;Rt++){let kt=Rt*E-F;for(let le=0;le<$;le++){let Ce=le*y-k;yt[x]=Ce*v,yt[m]=kt*b,yt[p]=H,c.push(yt.x,yt.y,yt.z),yt[x]=0,yt[m]=0,yt[p]=T>0?1:-1,h.push(yt.x,yt.y,yt.z),u.push(le/C),u.push(1-Rt/P),lt+=1}}for(let Rt=0;Rt<P;Rt++)for(let kt=0;kt<C;kt++){let le=d+kt+$*Rt,Ce=d+kt+$*(Rt+1),j=d+(kt+1)+$*(Rt+1),ut=d+(kt+1)+$*Rt;l.push(le,Ce,ut),l.push(Ce,j,ut),Y+=6}a.addGroup(f,Y,M),f+=Y,d+=lt}}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.width,t.height,t.depth,t.widthSegments,t.heightSegments,t.depthSegments)}};function Dr(i){let t={};for(let e in i){t[e]={};for(let n in i[e]){let s=i[e][n];s&&(s.isColor||s.isMatrix3||s.isMatrix4||s.isVector2||s.isVector3||s.isVector4||s.isTexture||s.isQuaternion)?s.isRenderTargetTexture?(console.warn("UniformsUtils: Textures of render targets cannot be cloned via cloneUniforms() or mergeUniforms()."),t[e][n]=null):t[e][n]=s.clone():Array.isArray(s)?t[e][n]=s.slice():t[e][n]=s}}return t}function zn(i){let t={};for(let e=0;e<i.length;e++){let n=Dr(i[e]);for(let s in n)t[s]=n[s]}return t}function Im(i){let t=[];for(let e=0;e<i.length;e++)t.push(i[e].clone());return t}function rf(i){let t=i.getRenderTarget();return t===null?i.outputColorSpace:t.isXRRenderTarget===!0?t.texture.colorSpace:be.workingColorSpace}var Pm={clone:Dr,merge:zn},Lm=`void main() {
	gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
}`,Dm=`void main() {
	gl_FragColor = vec4( 1.0, 0.0, 0.0, 1.0 );
}`,Yn=class extends Ii{static get type(){return"ShaderMaterial"}constructor(t){super(),this.isShaderMaterial=!0,this.defines={},this.uniforms={},this.uniformsGroups=[],this.vertexShader=Lm,this.fragmentShader=Dm,this.linewidth=1,this.wireframe=!1,this.wireframeLinewidth=1,this.fog=!1,this.lights=!1,this.clipping=!1,this.forceSinglePass=!0,this.extensions={clipCullDistance:!1,multiDraw:!1},this.defaultAttributeValues={color:[1,1,1],uv:[0,0],uv1:[0,0]},this.index0AttributeName=void 0,this.uniformsNeedUpdate=!1,this.glslVersion=null,t!==void 0&&this.setValues(t)}copy(t){return super.copy(t),this.fragmentShader=t.fragmentShader,this.vertexShader=t.vertexShader,this.uniforms=Dr(t.uniforms),this.uniformsGroups=Im(t.uniformsGroups),this.defines=Object.assign({},t.defines),this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this.fog=t.fog,this.lights=t.lights,this.clipping=t.clipping,this.extensions=Object.assign({},t.extensions),this.glslVersion=t.glslVersion,this}toJSON(t){let e=super.toJSON(t);e.glslVersion=this.glslVersion,e.uniforms={};for(let s in this.uniforms){let o=this.uniforms[s].value;o&&o.isTexture?e.uniforms[s]={type:"t",value:o.toJSON(t).uuid}:o&&o.isColor?e.uniforms[s]={type:"c",value:o.getHex()}:o&&o.isVector2?e.uniforms[s]={type:"v2",value:o.toArray()}:o&&o.isVector3?e.uniforms[s]={type:"v3",value:o.toArray()}:o&&o.isVector4?e.uniforms[s]={type:"v4",value:o.toArray()}:o&&o.isMatrix3?e.uniforms[s]={type:"m3",value:o.toArray()}:o&&o.isMatrix4?e.uniforms[s]={type:"m4",value:o.toArray()}:e.uniforms[s]={value:o}}Object.keys(this.defines).length>0&&(e.defines=this.defines),e.vertexShader=this.vertexShader,e.fragmentShader=this.fragmentShader,e.lights=this.lights,e.clipping=this.clipping;let n={};for(let s in this.extensions)this.extensions[s]===!0&&(n[s]=!0);return Object.keys(n).length>0&&(e.extensions=n),e}},ka=class extends cn{constructor(){super(),this.isCamera=!0,this.type="Camera",this.matrixWorldInverse=new ne,this.projectionMatrix=new ne,this.projectionMatrixInverse=new ne,this.coordinateSystem=qi}copy(t,e){return super.copy(t,e),this.matrixWorldInverse.copy(t.matrixWorldInverse),this.projectionMatrix.copy(t.projectionMatrix),this.projectionMatrixInverse.copy(t.projectionMatrixInverse),this.coordinateSystem=t.coordinateSystem,this}getWorldDirection(t){return super.getWorldDirection(t).negate()}updateMatrixWorld(t){super.updateMatrixWorld(t),this.matrixWorldInverse.copy(this.matrixWorld).invert()}updateWorldMatrix(t,e){super.updateWorldMatrix(t,e),this.matrixWorldInverse.copy(this.matrixWorld).invert()}clone(){return new this.constructor().copy(this)}},as=new L,nd=new Q,id=new Q,qn=class extends ka{constructor(t=50,e=1,n=.1,s=2e3){super(),this.isPerspectiveCamera=!0,this.type="PerspectiveCamera",this.fov=t,this.zoom=1,this.near=n,this.far=s,this.focus=10,this.aspect=e,this.view=null,this.filmGauge=35,this.filmOffset=0,this.updateProjectionMatrix()}copy(t,e){return super.copy(t,e),this.fov=t.fov,this.zoom=t.zoom,this.near=t.near,this.far=t.far,this.focus=t.focus,this.aspect=t.aspect,this.view=t.view===null?null:Object.assign({},t.view),this.filmGauge=t.filmGauge,this.filmOffset=t.filmOffset,this}setFocalLength(t){let e=.5*this.getFilmHeight()/t;this.fov=Xc*2*Math.atan(e),this.updateProjectionMatrix()}getFocalLength(){let t=Math.tan(El*.5*this.fov);return .5*this.getFilmHeight()/t}getEffectiveFOV(){return Xc*2*Math.atan(Math.tan(El*.5*this.fov)/this.zoom)}getFilmWidth(){return this.filmGauge*Math.min(this.aspect,1)}getFilmHeight(){return this.filmGauge/Math.max(this.aspect,1)}getViewBounds(t,e,n){as.set(-1,-1,.5).applyMatrix4(this.projectionMatrixInverse),e.set(as.x,as.y).multiplyScalar(-t/as.z),as.set(1,1,.5).applyMatrix4(this.projectionMatrixInverse),n.set(as.x,as.y).multiplyScalar(-t/as.z)}getViewSize(t,e){return this.getViewBounds(t,nd,id),e.subVectors(id,nd)}setViewOffset(t,e,n,s,r,o){this.aspect=t/e,this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=t,this.view.fullHeight=e,this.view.offsetX=n,this.view.offsetY=s,this.view.width=r,this.view.height=o,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let t=this.near,e=t*Math.tan(El*.5*this.fov)/this.zoom,n=2*e,s=this.aspect*n,r=-.5*s,o=this.view;if(this.view!==null&&this.view.enabled){let l=o.fullWidth,c=o.fullHeight;r+=o.offsetX*s/l,e-=o.offsetY*n/c,s*=o.width/l,n*=o.height/c}let a=this.filmOffset;a!==0&&(r+=t*a/this.getFilmWidth()),this.projectionMatrix.makePerspective(r,r+s,e,e-n,t,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(t){let e=super.toJSON(t);return e.object.fov=this.fov,e.object.zoom=this.zoom,e.object.near=this.near,e.object.far=this.far,e.object.focus=this.focus,e.object.aspect=this.aspect,this.view!==null&&(e.object.view=Object.assign({},this.view)),e.object.filmGauge=this.filmGauge,e.object.filmOffset=this.filmOffset,e}},mr=-90,gr=1,Zc=class extends cn{constructor(t,e,n){super(),this.type="CubeCamera",this.renderTarget=n,this.coordinateSystem=null,this.activeMipmapLevel=0;let s=new qn(mr,gr,t,e);s.layers=this.layers,this.add(s);let r=new qn(mr,gr,t,e);r.layers=this.layers,this.add(r);let o=new qn(mr,gr,t,e);o.layers=this.layers,this.add(o);let a=new qn(mr,gr,t,e);a.layers=this.layers,this.add(a);let l=new qn(mr,gr,t,e);l.layers=this.layers,this.add(l);let c=new qn(mr,gr,t,e);c.layers=this.layers,this.add(c)}updateCoordinateSystem(){let t=this.coordinateSystem,e=this.children.concat(),[n,s,r,o,a,l]=e;for(let c of e)this.remove(c);if(t===qi)n.up.set(0,1,0),n.lookAt(1,0,0),s.up.set(0,1,0),s.lookAt(-1,0,0),r.up.set(0,0,-1),r.lookAt(0,1,0),o.up.set(0,0,1),o.lookAt(0,-1,0),a.up.set(0,1,0),a.lookAt(0,0,1),l.up.set(0,1,0),l.lookAt(0,0,-1);else if(t===La)n.up.set(0,-1,0),n.lookAt(-1,0,0),s.up.set(0,-1,0),s.lookAt(1,0,0),r.up.set(0,0,1),r.lookAt(0,1,0),o.up.set(0,0,-1),o.lookAt(0,-1,0),a.up.set(0,-1,0),a.lookAt(0,0,1),l.up.set(0,-1,0),l.lookAt(0,0,-1);else throw new Error("THREE.CubeCamera.updateCoordinateSystem(): Invalid coordinate system: "+t);for(let c of e)this.add(c),c.updateMatrixWorld()}update(t,e){this.parent===null&&this.updateMatrixWorld();let{renderTarget:n,activeMipmapLevel:s}=this;this.coordinateSystem!==t.coordinateSystem&&(this.coordinateSystem=t.coordinateSystem,this.updateCoordinateSystem());let[r,o,a,l,c,h]=this.children,u=t.getRenderTarget(),d=t.getActiveCubeFace(),f=t.getActiveMipmapLevel(),g=t.xr.enabled;t.xr.enabled=!1;let x=n.texture.generateMipmaps;n.texture.generateMipmaps=!1,t.setRenderTarget(n,0,s),t.render(e,r),t.setRenderTarget(n,1,s),t.render(e,o),t.setRenderTarget(n,2,s),t.render(e,a),t.setRenderTarget(n,3,s),t.render(e,l),t.setRenderTarget(n,4,s),t.render(e,c),n.texture.generateMipmaps=x,t.setRenderTarget(n,5,s),t.render(e,h),t.setRenderTarget(u,d,f),t.xr.enabled=g,n.texture.needsPMREMUpdate=!0}},Fa=class extends Fn{constructor(t,e,n,s,r,o,a,l,c,h){t=t!==void 0?t:[],e=e!==void 0?e:Cr,super(t,e,n,s,r,o,a,l,c,h),this.isCubeTexture=!0,this.flipY=!1}get images(){return this.image}set images(t){this.image=t}},Jc=class extends Ji{constructor(t=1,e={}){super(t,t,e),this.isWebGLCubeRenderTarget=!0;let n={width:t,height:t,depth:1},s=[n,n,n,n,n,n];this.texture=new Fa(s,e.mapping,e.wrapS,e.wrapT,e.magFilter,e.minFilter,e.format,e.type,e.anisotropy,e.colorSpace),this.texture.isRenderTargetTexture=!0,this.texture.generateMipmaps=e.generateMipmaps!==void 0?e.generateMipmaps:!1,this.texture.minFilter=e.minFilter!==void 0?e.minFilter:oi}fromEquirectangularTexture(t,e){this.texture.type=e.type,this.texture.colorSpace=e.colorSpace,this.texture.generateMipmaps=e.generateMipmaps,this.texture.minFilter=e.minFilter,this.texture.magFilter=e.magFilter;let n={uniforms:{tEquirect:{value:null}},vertexShader:`

				varying vec3 vWorldDirection;

				vec3 transformDirection( in vec3 dir, in mat4 matrix ) {

					return normalize( ( matrix * vec4( dir, 0.0 ) ).xyz );

				}

				void main() {

					vWorldDirection = transformDirection( position, modelMatrix );

					#include <begin_vertex>
					#include <project_vertex>

				}
			`,fragmentShader:`

				uniform sampler2D tEquirect;

				varying vec3 vWorldDirection;

				#include <common>

				void main() {

					vec3 direction = normalize( vWorldDirection );

					vec2 sampleUV = equirectUv( direction );

					gl_FragColor = texture2D( tEquirect, sampleUV );

				}
			`},s=new Ze(5,5,5),r=new Yn({name:"CubemapFromEquirect",uniforms:Dr(n.uniforms),vertexShader:n.vertexShader,fragmentShader:n.fragmentShader,side:ln,blending:hs});r.uniforms.tEquirect.value=e;let o=new _t(s,r),a=e.minFilter;return e.minFilter===Os&&(e.minFilter=oi),new Zc(1,10,this).update(t,o),e.minFilter=a,o.geometry.dispose(),o.material.dispose(),this}clear(t,e,n,s){let r=t.getRenderTarget();for(let o=0;o<6;o++)t.setRenderTarget(this,o),t.clear(e,n,s);t.setRenderTarget(r)}},ql=new L,Um=new L,Nm=new ue,Xi=class{constructor(t=new L(1,0,0),e=0){this.isPlane=!0,this.normal=t,this.constant=e}set(t,e){return this.normal.copy(t),this.constant=e,this}setComponents(t,e,n,s){return this.normal.set(t,e,n),this.constant=s,this}setFromNormalAndCoplanarPoint(t,e){return this.normal.copy(t),this.constant=-e.dot(this.normal),this}setFromCoplanarPoints(t,e,n){let s=ql.subVectors(n,e).cross(Um.subVectors(t,e)).normalize();return this.setFromNormalAndCoplanarPoint(s,t),this}copy(t){return this.normal.copy(t.normal),this.constant=t.constant,this}normalize(){let t=1/this.normal.length();return this.normal.multiplyScalar(t),this.constant*=t,this}negate(){return this.constant*=-1,this.normal.negate(),this}distanceToPoint(t){return this.normal.dot(t)+this.constant}distanceToSphere(t){return this.distanceToPoint(t.center)-t.radius}projectPoint(t,e){return e.copy(t).addScaledVector(this.normal,-this.distanceToPoint(t))}intersectLine(t,e){let n=t.delta(ql),s=this.normal.dot(n);if(s===0)return this.distanceToPoint(t.start)===0?e.copy(t.start):null;let r=-(t.start.dot(this.normal)+this.constant)/s;return r<0||r>1?null:e.copy(t.start).addScaledVector(n,r)}intersectsLine(t){let e=this.distanceToPoint(t.start),n=this.distanceToPoint(t.end);return e<0&&n>0||n<0&&e>0}intersectsBox(t){return t.intersectsPlane(this)}intersectsSphere(t){return t.intersectsPlane(this)}coplanarPoint(t){return t.copy(this.normal).multiplyScalar(-this.constant)}applyMatrix4(t,e){let n=e||Nm.getNormalMatrix(t),s=this.coplanarPoint(ql).applyMatrix4(t),r=this.normal.applyMatrix3(n).normalize();return this.constant=-s.dot(r),this}translate(t){return this.constant-=t.dot(this.normal),this}equals(t){return t.normal.equals(this.normal)&&t.constant===this.constant}clone(){return new this.constructor().copy(this)}},Ls=new gs,da=new L,bo=class{constructor(t=new Xi,e=new Xi,n=new Xi,s=new Xi,r=new Xi,o=new Xi){this.planes=[t,e,n,s,r,o]}set(t,e,n,s,r,o){let a=this.planes;return a[0].copy(t),a[1].copy(e),a[2].copy(n),a[3].copy(s),a[4].copy(r),a[5].copy(o),this}copy(t){let e=this.planes;for(let n=0;n<6;n++)e[n].copy(t.planes[n]);return this}setFromProjectionMatrix(t,e=qi){let n=this.planes,s=t.elements,r=s[0],o=s[1],a=s[2],l=s[3],c=s[4],h=s[5],u=s[6],d=s[7],f=s[8],g=s[9],x=s[10],m=s[11],p=s[12],v=s[13],b=s[14],_=s[15];if(n[0].setComponents(l-r,d-c,m-f,_-p).normalize(),n[1].setComponents(l+r,d+c,m+f,_+p).normalize(),n[2].setComponents(l+o,d+h,m+g,_+v).normalize(),n[3].setComponents(l-o,d-h,m-g,_-v).normalize(),n[4].setComponents(l-a,d-u,m-x,_-b).normalize(),e===qi)n[5].setComponents(l+a,d+u,m+x,_+b).normalize();else if(e===La)n[5].setComponents(a,u,x,b).normalize();else throw new Error("THREE.Frustum.setFromProjectionMatrix(): Invalid coordinate system: "+e);return this}intersectsObject(t){if(t.boundingSphere!==void 0)t.boundingSphere===null&&t.computeBoundingSphere(),Ls.copy(t.boundingSphere).applyMatrix4(t.matrixWorld);else{let e=t.geometry;e.boundingSphere===null&&e.computeBoundingSphere(),Ls.copy(e.boundingSphere).applyMatrix4(t.matrixWorld)}return this.intersectsSphere(Ls)}intersectsSprite(t){return Ls.center.set(0,0,0),Ls.radius=.7071067811865476,Ls.applyMatrix4(t.matrixWorld),this.intersectsSphere(Ls)}intersectsSphere(t){let e=this.planes,n=t.center,s=-t.radius;for(let r=0;r<6;r++)if(e[r].distanceToPoint(n)<s)return!1;return!0}intersectsBox(t){let e=this.planes;for(let n=0;n<6;n++){let s=e[n];if(da.x=s.normal.x>0?t.max.x:t.min.x,da.y=s.normal.y>0?t.max.y:t.min.y,da.z=s.normal.z>0?t.max.z:t.min.z,s.distanceToPoint(da)<0)return!1}return!0}containsPoint(t){let e=this.planes;for(let n=0;n<6;n++)if(e[n].distanceToPoint(t)<0)return!1;return!0}clone(){return new this.constructor().copy(this)}};function of(){let i=null,t=!1,e=null,n=null;function s(r,o){e(r,o),n=i.requestAnimationFrame(s)}return{start:function(){t!==!0&&e!==null&&(n=i.requestAnimationFrame(s),t=!0)},stop:function(){i.cancelAnimationFrame(n),t=!1},setAnimationLoop:function(r){e=r},setContext:function(r){i=r}}}function zm(i){let t=new WeakMap;function e(a,l){let c=a.array,h=a.usage,u=c.byteLength,d=i.createBuffer();i.bindBuffer(l,d),i.bufferData(l,c,h),a.onUploadCallback();let f;if(c instanceof Float32Array)f=i.FLOAT;else if(c instanceof Uint16Array)a.isFloat16BufferAttribute?f=i.HALF_FLOAT:f=i.UNSIGNED_SHORT;else if(c instanceof Int16Array)f=i.SHORT;else if(c instanceof Uint32Array)f=i.UNSIGNED_INT;else if(c instanceof Int32Array)f=i.INT;else if(c instanceof Int8Array)f=i.BYTE;else if(c instanceof Uint8Array)f=i.UNSIGNED_BYTE;else if(c instanceof Uint8ClampedArray)f=i.UNSIGNED_BYTE;else throw new Error("THREE.WebGLAttributes: Unsupported buffer data format: "+c);return{buffer:d,type:f,bytesPerElement:c.BYTES_PER_ELEMENT,version:a.version,size:u}}function n(a,l,c){let h=l.array,u=l.updateRanges;if(i.bindBuffer(c,a),u.length===0)i.bufferSubData(c,0,h);else{u.sort((f,g)=>f.start-g.start);let d=0;for(let f=1;f<u.length;f++){let g=u[d],x=u[f];x.start<=g.start+g.count+1?g.count=Math.max(g.count,x.start+x.count-g.start):(++d,u[d]=x)}u.length=d+1;for(let f=0,g=u.length;f<g;f++){let x=u[f];i.bufferSubData(c,x.start*h.BYTES_PER_ELEMENT,h,x.start,x.count)}l.clearUpdateRanges()}l.onUploadCallback()}function s(a){return a.isInterleavedBufferAttribute&&(a=a.data),t.get(a)}function r(a){a.isInterleavedBufferAttribute&&(a=a.data);let l=t.get(a);l&&(i.deleteBuffer(l.buffer),t.delete(a))}function o(a,l){if(a.isInterleavedBufferAttribute&&(a=a.data),a.isGLBufferAttribute){let h=t.get(a);(!h||h.version<a.version)&&t.set(a,{buffer:a.buffer,type:a.type,bytesPerElement:a.elementSize,version:a.version});return}let c=t.get(a);if(c===void 0)t.set(a,e(a,l));else if(c.version<a.version){if(c.size!==a.array.byteLength)throw new Error("THREE.WebGLAttributes: The size of the buffer attribute's array buffer does not match the original size. Resizing buffer attributes is not supported.");n(c.buffer,a,l),c.version=a.version}}return{get:s,remove:r,update:o}}var Je=class i extends Oe{constructor(t=1,e=1,n=1,s=1){super(),this.type="PlaneGeometry",this.parameters={width:t,height:e,widthSegments:n,heightSegments:s};let r=t/2,o=e/2,a=Math.floor(n),l=Math.floor(s),c=a+1,h=l+1,u=t/a,d=e/l,f=[],g=[],x=[],m=[];for(let p=0;p<h;p++){let v=p*d-o;for(let b=0;b<c;b++){let _=b*u-r;g.push(_,-v,0),x.push(0,0,1),m.push(b/a),m.push(1-p/l)}}for(let p=0;p<l;p++)for(let v=0;v<a;v++){let b=v+c*p,_=v+c*(p+1),N=v+1+c*(p+1),T=v+1+c*p;f.push(b,_,T),f.push(_,N,T)}this.setIndex(f),this.setAttribute("position",new ae(g,3)),this.setAttribute("normal",new ae(x,3)),this.setAttribute("uv",new ae(m,2))}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.width,t.height,t.widthSegments,t.heightSegments)}},km=`#ifdef USE_ALPHAHASH
	if ( diffuseColor.a < getAlphaHashThreshold( vPosition ) ) discard;
#endif`,Fm=`#ifdef USE_ALPHAHASH
	const float ALPHA_HASH_SCALE = 0.05;
	float hash2D( vec2 value ) {
		return fract( 1.0e4 * sin( 17.0 * value.x + 0.1 * value.y ) * ( 0.1 + abs( sin( 13.0 * value.y + value.x ) ) ) );
	}
	float hash3D( vec3 value ) {
		return hash2D( vec2( hash2D( value.xy ), value.z ) );
	}
	float getAlphaHashThreshold( vec3 position ) {
		float maxDeriv = max(
			length( dFdx( position.xyz ) ),
			length( dFdy( position.xyz ) )
		);
		float pixScale = 1.0 / ( ALPHA_HASH_SCALE * maxDeriv );
		vec2 pixScales = vec2(
			exp2( floor( log2( pixScale ) ) ),
			exp2( ceil( log2( pixScale ) ) )
		);
		vec2 alpha = vec2(
			hash3D( floor( pixScales.x * position.xyz ) ),
			hash3D( floor( pixScales.y * position.xyz ) )
		);
		float lerpFactor = fract( log2( pixScale ) );
		float x = ( 1.0 - lerpFactor ) * alpha.x + lerpFactor * alpha.y;
		float a = min( lerpFactor, 1.0 - lerpFactor );
		vec3 cases = vec3(
			x * x / ( 2.0 * a * ( 1.0 - a ) ),
			( x - 0.5 * a ) / ( 1.0 - a ),
			1.0 - ( ( 1.0 - x ) * ( 1.0 - x ) / ( 2.0 * a * ( 1.0 - a ) ) )
		);
		float threshold = ( x < ( 1.0 - a ) )
			? ( ( x < a ) ? cases.x : cases.y )
			: cases.z;
		return clamp( threshold , 1.0e-6, 1.0 );
	}
#endif`,Om=`#ifdef USE_ALPHAMAP
	diffuseColor.a *= texture2D( alphaMap, vAlphaMapUv ).g;
#endif`,Bm=`#ifdef USE_ALPHAMAP
	uniform sampler2D alphaMap;
#endif`,Hm=`#ifdef USE_ALPHATEST
	#ifdef ALPHA_TO_COVERAGE
	diffuseColor.a = smoothstep( alphaTest, alphaTest + fwidth( diffuseColor.a ), diffuseColor.a );
	if ( diffuseColor.a == 0.0 ) discard;
	#else
	if ( diffuseColor.a < alphaTest ) discard;
	#endif
#endif`,Vm=`#ifdef USE_ALPHATEST
	uniform float alphaTest;
#endif`,Gm=`#ifdef USE_AOMAP
	float ambientOcclusion = ( texture2D( aoMap, vAoMapUv ).r - 1.0 ) * aoMapIntensity + 1.0;
	reflectedLight.indirectDiffuse *= ambientOcclusion;
	#if defined( USE_CLEARCOAT ) 
		clearcoatSpecularIndirect *= ambientOcclusion;
	#endif
	#if defined( USE_SHEEN ) 
		sheenSpecularIndirect *= ambientOcclusion;
	#endif
	#if defined( USE_ENVMAP ) && defined( STANDARD )
		float dotNV = saturate( dot( geometryNormal, geometryViewDir ) );
		reflectedLight.indirectSpecular *= computeSpecularOcclusion( dotNV, ambientOcclusion, material.roughness );
	#endif
#endif`,Wm=`#ifdef USE_AOMAP
	uniform sampler2D aoMap;
	uniform float aoMapIntensity;
#endif`,Xm=`#ifdef USE_BATCHING
	#if ! defined( GL_ANGLE_multi_draw )
	#define gl_DrawID _gl_DrawID
	uniform int _gl_DrawID;
	#endif
	uniform highp sampler2D batchingTexture;
	uniform highp usampler2D batchingIdTexture;
	mat4 getBatchingMatrix( const in float i ) {
		int size = textureSize( batchingTexture, 0 ).x;
		int j = int( i ) * 4;
		int x = j % size;
		int y = j / size;
		vec4 v1 = texelFetch( batchingTexture, ivec2( x, y ), 0 );
		vec4 v2 = texelFetch( batchingTexture, ivec2( x + 1, y ), 0 );
		vec4 v3 = texelFetch( batchingTexture, ivec2( x + 2, y ), 0 );
		vec4 v4 = texelFetch( batchingTexture, ivec2( x + 3, y ), 0 );
		return mat4( v1, v2, v3, v4 );
	}
	float getIndirectIndex( const in int i ) {
		int size = textureSize( batchingIdTexture, 0 ).x;
		int x = i % size;
		int y = i / size;
		return float( texelFetch( batchingIdTexture, ivec2( x, y ), 0 ).r );
	}
#endif
#ifdef USE_BATCHING_COLOR
	uniform sampler2D batchingColorTexture;
	vec3 getBatchingColor( const in float i ) {
		int size = textureSize( batchingColorTexture, 0 ).x;
		int j = int( i );
		int x = j % size;
		int y = j / size;
		return texelFetch( batchingColorTexture, ivec2( x, y ), 0 ).rgb;
	}
#endif`,qm=`#ifdef USE_BATCHING
	mat4 batchingMatrix = getBatchingMatrix( getIndirectIndex( gl_DrawID ) );
#endif`,Ym=`vec3 transformed = vec3( position );
#ifdef USE_ALPHAHASH
	vPosition = vec3( position );
#endif`,$m=`vec3 objectNormal = vec3( normal );
#ifdef USE_TANGENT
	vec3 objectTangent = vec3( tangent.xyz );
#endif`,Zm=`float G_BlinnPhong_Implicit( ) {
	return 0.25;
}
float D_BlinnPhong( const in float shininess, const in float dotNH ) {
	return RECIPROCAL_PI * ( shininess * 0.5 + 1.0 ) * pow( dotNH, shininess );
}
vec3 BRDF_BlinnPhong( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in vec3 specularColor, const in float shininess ) {
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNH = saturate( dot( normal, halfDir ) );
	float dotVH = saturate( dot( viewDir, halfDir ) );
	vec3 F = F_Schlick( specularColor, 1.0, dotVH );
	float G = G_BlinnPhong_Implicit( );
	float D = D_BlinnPhong( shininess, dotNH );
	return F * ( G * D );
} // validated`,Jm=`#ifdef USE_IRIDESCENCE
	const mat3 XYZ_TO_REC709 = mat3(
		 3.2404542, -0.9692660,  0.0556434,
		-1.5371385,  1.8760108, -0.2040259,
		-0.4985314,  0.0415560,  1.0572252
	);
	vec3 Fresnel0ToIor( vec3 fresnel0 ) {
		vec3 sqrtF0 = sqrt( fresnel0 );
		return ( vec3( 1.0 ) + sqrtF0 ) / ( vec3( 1.0 ) - sqrtF0 );
	}
	vec3 IorToFresnel0( vec3 transmittedIor, float incidentIor ) {
		return pow2( ( transmittedIor - vec3( incidentIor ) ) / ( transmittedIor + vec3( incidentIor ) ) );
	}
	float IorToFresnel0( float transmittedIor, float incidentIor ) {
		return pow2( ( transmittedIor - incidentIor ) / ( transmittedIor + incidentIor ));
	}
	vec3 evalSensitivity( float OPD, vec3 shift ) {
		float phase = 2.0 * PI * OPD * 1.0e-9;
		vec3 val = vec3( 5.4856e-13, 4.4201e-13, 5.2481e-13 );
		vec3 pos = vec3( 1.6810e+06, 1.7953e+06, 2.2084e+06 );
		vec3 var = vec3( 4.3278e+09, 9.3046e+09, 6.6121e+09 );
		vec3 xyz = val * sqrt( 2.0 * PI * var ) * cos( pos * phase + shift ) * exp( - pow2( phase ) * var );
		xyz.x += 9.7470e-14 * sqrt( 2.0 * PI * 4.5282e+09 ) * cos( 2.2399e+06 * phase + shift[ 0 ] ) * exp( - 4.5282e+09 * pow2( phase ) );
		xyz /= 1.0685e-7;
		vec3 rgb = XYZ_TO_REC709 * xyz;
		return rgb;
	}
	vec3 evalIridescence( float outsideIOR, float eta2, float cosTheta1, float thinFilmThickness, vec3 baseF0 ) {
		vec3 I;
		float iridescenceIOR = mix( outsideIOR, eta2, smoothstep( 0.0, 0.03, thinFilmThickness ) );
		float sinTheta2Sq = pow2( outsideIOR / iridescenceIOR ) * ( 1.0 - pow2( cosTheta1 ) );
		float cosTheta2Sq = 1.0 - sinTheta2Sq;
		if ( cosTheta2Sq < 0.0 ) {
			return vec3( 1.0 );
		}
		float cosTheta2 = sqrt( cosTheta2Sq );
		float R0 = IorToFresnel0( iridescenceIOR, outsideIOR );
		float R12 = F_Schlick( R0, 1.0, cosTheta1 );
		float T121 = 1.0 - R12;
		float phi12 = 0.0;
		if ( iridescenceIOR < outsideIOR ) phi12 = PI;
		float phi21 = PI - phi12;
		vec3 baseIOR = Fresnel0ToIor( clamp( baseF0, 0.0, 0.9999 ) );		vec3 R1 = IorToFresnel0( baseIOR, iridescenceIOR );
		vec3 R23 = F_Schlick( R1, 1.0, cosTheta2 );
		vec3 phi23 = vec3( 0.0 );
		if ( baseIOR[ 0 ] < iridescenceIOR ) phi23[ 0 ] = PI;
		if ( baseIOR[ 1 ] < iridescenceIOR ) phi23[ 1 ] = PI;
		if ( baseIOR[ 2 ] < iridescenceIOR ) phi23[ 2 ] = PI;
		float OPD = 2.0 * iridescenceIOR * thinFilmThickness * cosTheta2;
		vec3 phi = vec3( phi21 ) + phi23;
		vec3 R123 = clamp( R12 * R23, 1e-5, 0.9999 );
		vec3 r123 = sqrt( R123 );
		vec3 Rs = pow2( T121 ) * R23 / ( vec3( 1.0 ) - R123 );
		vec3 C0 = R12 + Rs;
		I = C0;
		vec3 Cm = Rs - T121;
		for ( int m = 1; m <= 2; ++ m ) {
			Cm *= r123;
			vec3 Sm = 2.0 * evalSensitivity( float( m ) * OPD, float( m ) * phi );
			I += Cm * Sm;
		}
		return max( I, vec3( 0.0 ) );
	}
#endif`,Km=`#ifdef USE_BUMPMAP
	uniform sampler2D bumpMap;
	uniform float bumpScale;
	vec2 dHdxy_fwd() {
		vec2 dSTdx = dFdx( vBumpMapUv );
		vec2 dSTdy = dFdy( vBumpMapUv );
		float Hll = bumpScale * texture2D( bumpMap, vBumpMapUv ).x;
		float dBx = bumpScale * texture2D( bumpMap, vBumpMapUv + dSTdx ).x - Hll;
		float dBy = bumpScale * texture2D( bumpMap, vBumpMapUv + dSTdy ).x - Hll;
		return vec2( dBx, dBy );
	}
	vec3 perturbNormalArb( vec3 surf_pos, vec3 surf_norm, vec2 dHdxy, float faceDirection ) {
		vec3 vSigmaX = normalize( dFdx( surf_pos.xyz ) );
		vec3 vSigmaY = normalize( dFdy( surf_pos.xyz ) );
		vec3 vN = surf_norm;
		vec3 R1 = cross( vSigmaY, vN );
		vec3 R2 = cross( vN, vSigmaX );
		float fDet = dot( vSigmaX, R1 ) * faceDirection;
		vec3 vGrad = sign( fDet ) * ( dHdxy.x * R1 + dHdxy.y * R2 );
		return normalize( abs( fDet ) * surf_norm - vGrad );
	}
#endif`,jm=`#if NUM_CLIPPING_PLANES > 0
	vec4 plane;
	#ifdef ALPHA_TO_COVERAGE
		float distanceToPlane, distanceGradient;
		float clipOpacity = 1.0;
		#pragma unroll_loop_start
		for ( int i = 0; i < UNION_CLIPPING_PLANES; i ++ ) {
			plane = clippingPlanes[ i ];
			distanceToPlane = - dot( vClipPosition, plane.xyz ) + plane.w;
			distanceGradient = fwidth( distanceToPlane ) / 2.0;
			clipOpacity *= smoothstep( - distanceGradient, distanceGradient, distanceToPlane );
			if ( clipOpacity == 0.0 ) discard;
		}
		#pragma unroll_loop_end
		#if UNION_CLIPPING_PLANES < NUM_CLIPPING_PLANES
			float unionClipOpacity = 1.0;
			#pragma unroll_loop_start
			for ( int i = UNION_CLIPPING_PLANES; i < NUM_CLIPPING_PLANES; i ++ ) {
				plane = clippingPlanes[ i ];
				distanceToPlane = - dot( vClipPosition, plane.xyz ) + plane.w;
				distanceGradient = fwidth( distanceToPlane ) / 2.0;
				unionClipOpacity *= 1.0 - smoothstep( - distanceGradient, distanceGradient, distanceToPlane );
			}
			#pragma unroll_loop_end
			clipOpacity *= 1.0 - unionClipOpacity;
		#endif
		diffuseColor.a *= clipOpacity;
		if ( diffuseColor.a == 0.0 ) discard;
	#else
		#pragma unroll_loop_start
		for ( int i = 0; i < UNION_CLIPPING_PLANES; i ++ ) {
			plane = clippingPlanes[ i ];
			if ( dot( vClipPosition, plane.xyz ) > plane.w ) discard;
		}
		#pragma unroll_loop_end
		#if UNION_CLIPPING_PLANES < NUM_CLIPPING_PLANES
			bool clipped = true;
			#pragma unroll_loop_start
			for ( int i = UNION_CLIPPING_PLANES; i < NUM_CLIPPING_PLANES; i ++ ) {
				plane = clippingPlanes[ i ];
				clipped = ( dot( vClipPosition, plane.xyz ) > plane.w ) && clipped;
			}
			#pragma unroll_loop_end
			if ( clipped ) discard;
		#endif
	#endif
#endif`,Qm=`#if NUM_CLIPPING_PLANES > 0
	varying vec3 vClipPosition;
	uniform vec4 clippingPlanes[ NUM_CLIPPING_PLANES ];
#endif`,t0=`#if NUM_CLIPPING_PLANES > 0
	varying vec3 vClipPosition;
#endif`,e0=`#if NUM_CLIPPING_PLANES > 0
	vClipPosition = - mvPosition.xyz;
#endif`,n0=`#if defined( USE_COLOR_ALPHA )
	diffuseColor *= vColor;
#elif defined( USE_COLOR )
	diffuseColor.rgb *= vColor;
#endif`,i0=`#if defined( USE_COLOR_ALPHA )
	varying vec4 vColor;
#elif defined( USE_COLOR )
	varying vec3 vColor;
#endif`,s0=`#if defined( USE_COLOR_ALPHA )
	varying vec4 vColor;
#elif defined( USE_COLOR ) || defined( USE_INSTANCING_COLOR ) || defined( USE_BATCHING_COLOR )
	varying vec3 vColor;
#endif`,r0=`#if defined( USE_COLOR_ALPHA )
	vColor = vec4( 1.0 );
#elif defined( USE_COLOR ) || defined( USE_INSTANCING_COLOR ) || defined( USE_BATCHING_COLOR )
	vColor = vec3( 1.0 );
#endif
#ifdef USE_COLOR
	vColor *= color;
#endif
#ifdef USE_INSTANCING_COLOR
	vColor.xyz *= instanceColor.xyz;
#endif
#ifdef USE_BATCHING_COLOR
	vec3 batchingColor = getBatchingColor( getIndirectIndex( gl_DrawID ) );
	vColor.xyz *= batchingColor.xyz;
#endif`,o0=`#define PI 3.141592653589793
#define PI2 6.283185307179586
#define PI_HALF 1.5707963267948966
#define RECIPROCAL_PI 0.3183098861837907
#define RECIPROCAL_PI2 0.15915494309189535
#define EPSILON 1e-6
#ifndef saturate
#define saturate( a ) clamp( a, 0.0, 1.0 )
#endif
#define whiteComplement( a ) ( 1.0 - saturate( a ) )
float pow2( const in float x ) { return x*x; }
vec3 pow2( const in vec3 x ) { return x*x; }
float pow3( const in float x ) { return x*x*x; }
float pow4( const in float x ) { float x2 = x*x; return x2*x2; }
float max3( const in vec3 v ) { return max( max( v.x, v.y ), v.z ); }
float average( const in vec3 v ) { return dot( v, vec3( 0.3333333 ) ); }
highp float rand( const in vec2 uv ) {
	const highp float a = 12.9898, b = 78.233, c = 43758.5453;
	highp float dt = dot( uv.xy, vec2( a,b ) ), sn = mod( dt, PI );
	return fract( sin( sn ) * c );
}
#ifdef HIGH_PRECISION
	float precisionSafeLength( vec3 v ) { return length( v ); }
#else
	float precisionSafeLength( vec3 v ) {
		float maxComponent = max3( abs( v ) );
		return length( v / maxComponent ) * maxComponent;
	}
#endif
struct IncidentLight {
	vec3 color;
	vec3 direction;
	bool visible;
};
struct ReflectedLight {
	vec3 directDiffuse;
	vec3 directSpecular;
	vec3 indirectDiffuse;
	vec3 indirectSpecular;
};
#ifdef USE_ALPHAHASH
	varying vec3 vPosition;
#endif
vec3 transformDirection( in vec3 dir, in mat4 matrix ) {
	return normalize( ( matrix * vec4( dir, 0.0 ) ).xyz );
}
vec3 inverseTransformDirection( in vec3 dir, in mat4 matrix ) {
	return normalize( ( vec4( dir, 0.0 ) * matrix ).xyz );
}
mat3 transposeMat3( const in mat3 m ) {
	mat3 tmp;
	tmp[ 0 ] = vec3( m[ 0 ].x, m[ 1 ].x, m[ 2 ].x );
	tmp[ 1 ] = vec3( m[ 0 ].y, m[ 1 ].y, m[ 2 ].y );
	tmp[ 2 ] = vec3( m[ 0 ].z, m[ 1 ].z, m[ 2 ].z );
	return tmp;
}
bool isPerspectiveMatrix( mat4 m ) {
	return m[ 2 ][ 3 ] == - 1.0;
}
vec2 equirectUv( in vec3 dir ) {
	float u = atan( dir.z, dir.x ) * RECIPROCAL_PI2 + 0.5;
	float v = asin( clamp( dir.y, - 1.0, 1.0 ) ) * RECIPROCAL_PI + 0.5;
	return vec2( u, v );
}
vec3 BRDF_Lambert( const in vec3 diffuseColor ) {
	return RECIPROCAL_PI * diffuseColor;
}
vec3 F_Schlick( const in vec3 f0, const in float f90, const in float dotVH ) {
	float fresnel = exp2( ( - 5.55473 * dotVH - 6.98316 ) * dotVH );
	return f0 * ( 1.0 - fresnel ) + ( f90 * fresnel );
}
float F_Schlick( const in float f0, const in float f90, const in float dotVH ) {
	float fresnel = exp2( ( - 5.55473 * dotVH - 6.98316 ) * dotVH );
	return f0 * ( 1.0 - fresnel ) + ( f90 * fresnel );
} // validated`,a0=`#ifdef ENVMAP_TYPE_CUBE_UV
	#define cubeUV_minMipLevel 4.0
	#define cubeUV_minTileSize 16.0
	float getFace( vec3 direction ) {
		vec3 absDirection = abs( direction );
		float face = - 1.0;
		if ( absDirection.x > absDirection.z ) {
			if ( absDirection.x > absDirection.y )
				face = direction.x > 0.0 ? 0.0 : 3.0;
			else
				face = direction.y > 0.0 ? 1.0 : 4.0;
		} else {
			if ( absDirection.z > absDirection.y )
				face = direction.z > 0.0 ? 2.0 : 5.0;
			else
				face = direction.y > 0.0 ? 1.0 : 4.0;
		}
		return face;
	}
	vec2 getUV( vec3 direction, float face ) {
		vec2 uv;
		if ( face == 0.0 ) {
			uv = vec2( direction.z, direction.y ) / abs( direction.x );
		} else if ( face == 1.0 ) {
			uv = vec2( - direction.x, - direction.z ) / abs( direction.y );
		} else if ( face == 2.0 ) {
			uv = vec2( - direction.x, direction.y ) / abs( direction.z );
		} else if ( face == 3.0 ) {
			uv = vec2( - direction.z, direction.y ) / abs( direction.x );
		} else if ( face == 4.0 ) {
			uv = vec2( - direction.x, direction.z ) / abs( direction.y );
		} else {
			uv = vec2( direction.x, direction.y ) / abs( direction.z );
		}
		return 0.5 * ( uv + 1.0 );
	}
	vec3 bilinearCubeUV( sampler2D envMap, vec3 direction, float mipInt ) {
		float face = getFace( direction );
		float filterInt = max( cubeUV_minMipLevel - mipInt, 0.0 );
		mipInt = max( mipInt, cubeUV_minMipLevel );
		float faceSize = exp2( mipInt );
		highp vec2 uv = getUV( direction, face ) * ( faceSize - 2.0 ) + 1.0;
		if ( face > 2.0 ) {
			uv.y += faceSize;
			face -= 3.0;
		}
		uv.x += face * faceSize;
		uv.x += filterInt * 3.0 * cubeUV_minTileSize;
		uv.y += 4.0 * ( exp2( CUBEUV_MAX_MIP ) - faceSize );
		uv.x *= CUBEUV_TEXEL_WIDTH;
		uv.y *= CUBEUV_TEXEL_HEIGHT;
		#ifdef texture2DGradEXT
			return texture2DGradEXT( envMap, uv, vec2( 0.0 ), vec2( 0.0 ) ).rgb;
		#else
			return texture2D( envMap, uv ).rgb;
		#endif
	}
	#define cubeUV_r0 1.0
	#define cubeUV_m0 - 2.0
	#define cubeUV_r1 0.8
	#define cubeUV_m1 - 1.0
	#define cubeUV_r4 0.4
	#define cubeUV_m4 2.0
	#define cubeUV_r5 0.305
	#define cubeUV_m5 3.0
	#define cubeUV_r6 0.21
	#define cubeUV_m6 4.0
	float roughnessToMip( float roughness ) {
		float mip = 0.0;
		if ( roughness >= cubeUV_r1 ) {
			mip = ( cubeUV_r0 - roughness ) * ( cubeUV_m1 - cubeUV_m0 ) / ( cubeUV_r0 - cubeUV_r1 ) + cubeUV_m0;
		} else if ( roughness >= cubeUV_r4 ) {
			mip = ( cubeUV_r1 - roughness ) * ( cubeUV_m4 - cubeUV_m1 ) / ( cubeUV_r1 - cubeUV_r4 ) + cubeUV_m1;
		} else if ( roughness >= cubeUV_r5 ) {
			mip = ( cubeUV_r4 - roughness ) * ( cubeUV_m5 - cubeUV_m4 ) / ( cubeUV_r4 - cubeUV_r5 ) + cubeUV_m4;
		} else if ( roughness >= cubeUV_r6 ) {
			mip = ( cubeUV_r5 - roughness ) * ( cubeUV_m6 - cubeUV_m5 ) / ( cubeUV_r5 - cubeUV_r6 ) + cubeUV_m5;
		} else {
			mip = - 2.0 * log2( 1.16 * roughness );		}
		return mip;
	}
	vec4 textureCubeUV( sampler2D envMap, vec3 sampleDir, float roughness ) {
		float mip = clamp( roughnessToMip( roughness ), cubeUV_m0, CUBEUV_MAX_MIP );
		float mipF = fract( mip );
		float mipInt = floor( mip );
		vec3 color0 = bilinearCubeUV( envMap, sampleDir, mipInt );
		if ( mipF == 0.0 ) {
			return vec4( color0, 1.0 );
		} else {
			vec3 color1 = bilinearCubeUV( envMap, sampleDir, mipInt + 1.0 );
			return vec4( mix( color0, color1, mipF ), 1.0 );
		}
	}
#endif`,l0=`vec3 transformedNormal = objectNormal;
#ifdef USE_TANGENT
	vec3 transformedTangent = objectTangent;
#endif
#ifdef USE_BATCHING
	mat3 bm = mat3( batchingMatrix );
	transformedNormal /= vec3( dot( bm[ 0 ], bm[ 0 ] ), dot( bm[ 1 ], bm[ 1 ] ), dot( bm[ 2 ], bm[ 2 ] ) );
	transformedNormal = bm * transformedNormal;
	#ifdef USE_TANGENT
		transformedTangent = bm * transformedTangent;
	#endif
#endif
#ifdef USE_INSTANCING
	mat3 im = mat3( instanceMatrix );
	transformedNormal /= vec3( dot( im[ 0 ], im[ 0 ] ), dot( im[ 1 ], im[ 1 ] ), dot( im[ 2 ], im[ 2 ] ) );
	transformedNormal = im * transformedNormal;
	#ifdef USE_TANGENT
		transformedTangent = im * transformedTangent;
	#endif
#endif
transformedNormal = normalMatrix * transformedNormal;
#ifdef FLIP_SIDED
	transformedNormal = - transformedNormal;
#endif
#ifdef USE_TANGENT
	transformedTangent = ( modelViewMatrix * vec4( transformedTangent, 0.0 ) ).xyz;
	#ifdef FLIP_SIDED
		transformedTangent = - transformedTangent;
	#endif
#endif`,c0=`#ifdef USE_DISPLACEMENTMAP
	uniform sampler2D displacementMap;
	uniform float displacementScale;
	uniform float displacementBias;
#endif`,h0=`#ifdef USE_DISPLACEMENTMAP
	transformed += normalize( objectNormal ) * ( texture2D( displacementMap, vDisplacementMapUv ).x * displacementScale + displacementBias );
#endif`,u0=`#ifdef USE_EMISSIVEMAP
	vec4 emissiveColor = texture2D( emissiveMap, vEmissiveMapUv );
	#ifdef DECODE_VIDEO_TEXTURE_EMISSIVE
		emissiveColor = sRGBTransferEOTF( emissiveColor );
	#endif
	totalEmissiveRadiance *= emissiveColor.rgb;
#endif`,d0=`#ifdef USE_EMISSIVEMAP
	uniform sampler2D emissiveMap;
#endif`,f0="gl_FragColor = linearToOutputTexel( gl_FragColor );",p0=`vec4 LinearTransferOETF( in vec4 value ) {
	return value;
}
vec4 sRGBTransferEOTF( in vec4 value ) {
	return vec4( mix( pow( value.rgb * 0.9478672986 + vec3( 0.0521327014 ), vec3( 2.4 ) ), value.rgb * 0.0773993808, vec3( lessThanEqual( value.rgb, vec3( 0.04045 ) ) ) ), value.a );
}
vec4 sRGBTransferOETF( in vec4 value ) {
	return vec4( mix( pow( value.rgb, vec3( 0.41666 ) ) * 1.055 - vec3( 0.055 ), value.rgb * 12.92, vec3( lessThanEqual( value.rgb, vec3( 0.0031308 ) ) ) ), value.a );
}`,m0=`#ifdef USE_ENVMAP
	#ifdef ENV_WORLDPOS
		vec3 cameraToFrag;
		if ( isOrthographic ) {
			cameraToFrag = normalize( vec3( - viewMatrix[ 0 ][ 2 ], - viewMatrix[ 1 ][ 2 ], - viewMatrix[ 2 ][ 2 ] ) );
		} else {
			cameraToFrag = normalize( vWorldPosition - cameraPosition );
		}
		vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
		#ifdef ENVMAP_MODE_REFLECTION
			vec3 reflectVec = reflect( cameraToFrag, worldNormal );
		#else
			vec3 reflectVec = refract( cameraToFrag, worldNormal, refractionRatio );
		#endif
	#else
		vec3 reflectVec = vReflect;
	#endif
	#ifdef ENVMAP_TYPE_CUBE
		vec4 envColor = textureCube( envMap, envMapRotation * vec3( flipEnvMap * reflectVec.x, reflectVec.yz ) );
	#else
		vec4 envColor = vec4( 0.0 );
	#endif
	#ifdef ENVMAP_BLENDING_MULTIPLY
		outgoingLight = mix( outgoingLight, outgoingLight * envColor.xyz, specularStrength * reflectivity );
	#elif defined( ENVMAP_BLENDING_MIX )
		outgoingLight = mix( outgoingLight, envColor.xyz, specularStrength * reflectivity );
	#elif defined( ENVMAP_BLENDING_ADD )
		outgoingLight += envColor.xyz * specularStrength * reflectivity;
	#endif
#endif`,g0=`#ifdef USE_ENVMAP
	uniform float envMapIntensity;
	uniform float flipEnvMap;
	uniform mat3 envMapRotation;
	#ifdef ENVMAP_TYPE_CUBE
		uniform samplerCube envMap;
	#else
		uniform sampler2D envMap;
	#endif
	
#endif`,x0=`#ifdef USE_ENVMAP
	uniform float reflectivity;
	#if defined( USE_BUMPMAP ) || defined( USE_NORMALMAP ) || defined( PHONG ) || defined( LAMBERT )
		#define ENV_WORLDPOS
	#endif
	#ifdef ENV_WORLDPOS
		varying vec3 vWorldPosition;
		uniform float refractionRatio;
	#else
		varying vec3 vReflect;
	#endif
#endif`,y0=`#ifdef USE_ENVMAP
	#if defined( USE_BUMPMAP ) || defined( USE_NORMALMAP ) || defined( PHONG ) || defined( LAMBERT )
		#define ENV_WORLDPOS
	#endif
	#ifdef ENV_WORLDPOS
		
		varying vec3 vWorldPosition;
	#else
		varying vec3 vReflect;
		uniform float refractionRatio;
	#endif
#endif`,_0=`#ifdef USE_ENVMAP
	#ifdef ENV_WORLDPOS
		vWorldPosition = worldPosition.xyz;
	#else
		vec3 cameraToVertex;
		if ( isOrthographic ) {
			cameraToVertex = normalize( vec3( - viewMatrix[ 0 ][ 2 ], - viewMatrix[ 1 ][ 2 ], - viewMatrix[ 2 ][ 2 ] ) );
		} else {
			cameraToVertex = normalize( worldPosition.xyz - cameraPosition );
		}
		vec3 worldNormal = inverseTransformDirection( transformedNormal, viewMatrix );
		#ifdef ENVMAP_MODE_REFLECTION
			vReflect = reflect( cameraToVertex, worldNormal );
		#else
			vReflect = refract( cameraToVertex, worldNormal, refractionRatio );
		#endif
	#endif
#endif`,v0=`#ifdef USE_FOG
	vFogDepth = - mvPosition.z;
#endif`,b0=`#ifdef USE_FOG
	varying float vFogDepth;
#endif`,M0=`#ifdef USE_FOG
	#ifdef FOG_EXP2
		float fogFactor = 1.0 - exp( - fogDensity * fogDensity * vFogDepth * vFogDepth );
	#else
		float fogFactor = smoothstep( fogNear, fogFar, vFogDepth );
	#endif
	gl_FragColor.rgb = mix( gl_FragColor.rgb, fogColor, fogFactor );
#endif`,w0=`#ifdef USE_FOG
	uniform vec3 fogColor;
	varying float vFogDepth;
	#ifdef FOG_EXP2
		uniform float fogDensity;
	#else
		uniform float fogNear;
		uniform float fogFar;
	#endif
#endif`,S0=`#ifdef USE_GRADIENTMAP
	uniform sampler2D gradientMap;
#endif
vec3 getGradientIrradiance( vec3 normal, vec3 lightDirection ) {
	float dotNL = dot( normal, lightDirection );
	vec2 coord = vec2( dotNL * 0.5 + 0.5, 0.0 );
	#ifdef USE_GRADIENTMAP
		return vec3( texture2D( gradientMap, coord ).r );
	#else
		vec2 fw = fwidth( coord ) * 0.5;
		return mix( vec3( 0.7 ), vec3( 1.0 ), smoothstep( 0.7 - fw.x, 0.7 + fw.x, coord.x ) );
	#endif
}`,E0=`#ifdef USE_LIGHTMAP
	uniform sampler2D lightMap;
	uniform float lightMapIntensity;
#endif`,T0=`LambertMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.specularStrength = specularStrength;`,A0=`varying vec3 vViewPosition;
struct LambertMaterial {
	vec3 diffuseColor;
	float specularStrength;
};
void RE_Direct_Lambert( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in LambertMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Lambert( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in LambertMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_Lambert
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Lambert`,R0=`uniform bool receiveShadow;
uniform vec3 ambientLightColor;
#if defined( USE_LIGHT_PROBES )
	uniform vec3 lightProbe[ 9 ];
#endif
vec3 shGetIrradianceAt( in vec3 normal, in vec3 shCoefficients[ 9 ] ) {
	float x = normal.x, y = normal.y, z = normal.z;
	vec3 result = shCoefficients[ 0 ] * 0.886227;
	result += shCoefficients[ 1 ] * 2.0 * 0.511664 * y;
	result += shCoefficients[ 2 ] * 2.0 * 0.511664 * z;
	result += shCoefficients[ 3 ] * 2.0 * 0.511664 * x;
	result += shCoefficients[ 4 ] * 2.0 * 0.429043 * x * y;
	result += shCoefficients[ 5 ] * 2.0 * 0.429043 * y * z;
	result += shCoefficients[ 6 ] * ( 0.743125 * z * z - 0.247708 );
	result += shCoefficients[ 7 ] * 2.0 * 0.429043 * x * z;
	result += shCoefficients[ 8 ] * 0.429043 * ( x * x - y * y );
	return result;
}
vec3 getLightProbeIrradiance( const in vec3 lightProbe[ 9 ], const in vec3 normal ) {
	vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
	vec3 irradiance = shGetIrradianceAt( worldNormal, lightProbe );
	return irradiance;
}
vec3 getAmbientLightIrradiance( const in vec3 ambientLightColor ) {
	vec3 irradiance = ambientLightColor;
	return irradiance;
}
float getDistanceAttenuation( const in float lightDistance, const in float cutoffDistance, const in float decayExponent ) {
	float distanceFalloff = 1.0 / max( pow( lightDistance, decayExponent ), 0.01 );
	if ( cutoffDistance > 0.0 ) {
		distanceFalloff *= pow2( saturate( 1.0 - pow4( lightDistance / cutoffDistance ) ) );
	}
	return distanceFalloff;
}
float getSpotAttenuation( const in float coneCosine, const in float penumbraCosine, const in float angleCosine ) {
	return smoothstep( coneCosine, penumbraCosine, angleCosine );
}
#if NUM_DIR_LIGHTS > 0
	struct DirectionalLight {
		vec3 direction;
		vec3 color;
	};
	uniform DirectionalLight directionalLights[ NUM_DIR_LIGHTS ];
	void getDirectionalLightInfo( const in DirectionalLight directionalLight, out IncidentLight light ) {
		light.color = directionalLight.color;
		light.direction = directionalLight.direction;
		light.visible = true;
	}
#endif
#if NUM_POINT_LIGHTS > 0
	struct PointLight {
		vec3 position;
		vec3 color;
		float distance;
		float decay;
	};
	uniform PointLight pointLights[ NUM_POINT_LIGHTS ];
	void getPointLightInfo( const in PointLight pointLight, const in vec3 geometryPosition, out IncidentLight light ) {
		vec3 lVector = pointLight.position - geometryPosition;
		light.direction = normalize( lVector );
		float lightDistance = length( lVector );
		light.color = pointLight.color;
		light.color *= getDistanceAttenuation( lightDistance, pointLight.distance, pointLight.decay );
		light.visible = ( light.color != vec3( 0.0 ) );
	}
#endif
#if NUM_SPOT_LIGHTS > 0
	struct SpotLight {
		vec3 position;
		vec3 direction;
		vec3 color;
		float distance;
		float decay;
		float coneCos;
		float penumbraCos;
	};
	uniform SpotLight spotLights[ NUM_SPOT_LIGHTS ];
	void getSpotLightInfo( const in SpotLight spotLight, const in vec3 geometryPosition, out IncidentLight light ) {
		vec3 lVector = spotLight.position - geometryPosition;
		light.direction = normalize( lVector );
		float angleCos = dot( light.direction, spotLight.direction );
		float spotAttenuation = getSpotAttenuation( spotLight.coneCos, spotLight.penumbraCos, angleCos );
		if ( spotAttenuation > 0.0 ) {
			float lightDistance = length( lVector );
			light.color = spotLight.color * spotAttenuation;
			light.color *= getDistanceAttenuation( lightDistance, spotLight.distance, spotLight.decay );
			light.visible = ( light.color != vec3( 0.0 ) );
		} else {
			light.color = vec3( 0.0 );
			light.visible = false;
		}
	}
#endif
#if NUM_RECT_AREA_LIGHTS > 0
	struct RectAreaLight {
		vec3 color;
		vec3 position;
		vec3 halfWidth;
		vec3 halfHeight;
	};
	uniform sampler2D ltc_1;	uniform sampler2D ltc_2;
	uniform RectAreaLight rectAreaLights[ NUM_RECT_AREA_LIGHTS ];
#endif
#if NUM_HEMI_LIGHTS > 0
	struct HemisphereLight {
		vec3 direction;
		vec3 skyColor;
		vec3 groundColor;
	};
	uniform HemisphereLight hemisphereLights[ NUM_HEMI_LIGHTS ];
	vec3 getHemisphereLightIrradiance( const in HemisphereLight hemiLight, const in vec3 normal ) {
		float dotNL = dot( normal, hemiLight.direction );
		float hemiDiffuseWeight = 0.5 * dotNL + 0.5;
		vec3 irradiance = mix( hemiLight.groundColor, hemiLight.skyColor, hemiDiffuseWeight );
		return irradiance;
	}
#endif`,C0=`#ifdef USE_ENVMAP
	vec3 getIBLIrradiance( const in vec3 normal ) {
		#ifdef ENVMAP_TYPE_CUBE_UV
			vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
			vec4 envMapColor = textureCubeUV( envMap, envMapRotation * worldNormal, 1.0 );
			return PI * envMapColor.rgb * envMapIntensity;
		#else
			return vec3( 0.0 );
		#endif
	}
	vec3 getIBLRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness ) {
		#ifdef ENVMAP_TYPE_CUBE_UV
			vec3 reflectVec = reflect( - viewDir, normal );
			reflectVec = normalize( mix( reflectVec, normal, roughness * roughness) );
			reflectVec = inverseTransformDirection( reflectVec, viewMatrix );
			vec4 envMapColor = textureCubeUV( envMap, envMapRotation * reflectVec, roughness );
			return envMapColor.rgb * envMapIntensity;
		#else
			return vec3( 0.0 );
		#endif
	}
	#ifdef USE_ANISOTROPY
		vec3 getIBLAnisotropyRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness, const in vec3 bitangent, const in float anisotropy ) {
			#ifdef ENVMAP_TYPE_CUBE_UV
				vec3 bentNormal = cross( bitangent, viewDir );
				bentNormal = normalize( cross( bentNormal, bitangent ) );
				bentNormal = normalize( mix( bentNormal, normal, pow2( pow2( 1.0 - anisotropy * ( 1.0 - roughness ) ) ) ) );
				return getIBLRadiance( viewDir, bentNormal, roughness );
			#else
				return vec3( 0.0 );
			#endif
		}
	#endif
#endif`,I0=`ToonMaterial material;
material.diffuseColor = diffuseColor.rgb;`,P0=`varying vec3 vViewPosition;
struct ToonMaterial {
	vec3 diffuseColor;
};
void RE_Direct_Toon( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in ToonMaterial material, inout ReflectedLight reflectedLight ) {
	vec3 irradiance = getGradientIrradiance( geometryNormal, directLight.direction ) * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Toon( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in ToonMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_Toon
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Toon`,L0=`BlinnPhongMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.specularColor = specular;
material.specularShininess = shininess;
material.specularStrength = specularStrength;`,D0=`varying vec3 vViewPosition;
struct BlinnPhongMaterial {
	vec3 diffuseColor;
	vec3 specularColor;
	float specularShininess;
	float specularStrength;
};
void RE_Direct_BlinnPhong( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in BlinnPhongMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
	reflectedLight.directSpecular += irradiance * BRDF_BlinnPhong( directLight.direction, geometryViewDir, geometryNormal, material.specularColor, material.specularShininess ) * material.specularStrength;
}
void RE_IndirectDiffuse_BlinnPhong( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in BlinnPhongMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_BlinnPhong
#define RE_IndirectDiffuse		RE_IndirectDiffuse_BlinnPhong`,U0=`PhysicalMaterial material;
material.diffuseColor = diffuseColor.rgb * ( 1.0 - metalnessFactor );
vec3 dxy = max( abs( dFdx( nonPerturbedNormal ) ), abs( dFdy( nonPerturbedNormal ) ) );
float geometryRoughness = max( max( dxy.x, dxy.y ), dxy.z );
material.roughness = max( roughnessFactor, 0.0525 );material.roughness += geometryRoughness;
material.roughness = min( material.roughness, 1.0 );
#ifdef IOR
	material.ior = ior;
	#ifdef USE_SPECULAR
		float specularIntensityFactor = specularIntensity;
		vec3 specularColorFactor = specularColor;
		#ifdef USE_SPECULAR_COLORMAP
			specularColorFactor *= texture2D( specularColorMap, vSpecularColorMapUv ).rgb;
		#endif
		#ifdef USE_SPECULAR_INTENSITYMAP
			specularIntensityFactor *= texture2D( specularIntensityMap, vSpecularIntensityMapUv ).a;
		#endif
		material.specularF90 = mix( specularIntensityFactor, 1.0, metalnessFactor );
	#else
		float specularIntensityFactor = 1.0;
		vec3 specularColorFactor = vec3( 1.0 );
		material.specularF90 = 1.0;
	#endif
	material.specularColor = mix( min( pow2( ( material.ior - 1.0 ) / ( material.ior + 1.0 ) ) * specularColorFactor, vec3( 1.0 ) ) * specularIntensityFactor, diffuseColor.rgb, metalnessFactor );
#else
	material.specularColor = mix( vec3( 0.04 ), diffuseColor.rgb, metalnessFactor );
	material.specularF90 = 1.0;
#endif
#ifdef USE_CLEARCOAT
	material.clearcoat = clearcoat;
	material.clearcoatRoughness = clearcoatRoughness;
	material.clearcoatF0 = vec3( 0.04 );
	material.clearcoatF90 = 1.0;
	#ifdef USE_CLEARCOATMAP
		material.clearcoat *= texture2D( clearcoatMap, vClearcoatMapUv ).x;
	#endif
	#ifdef USE_CLEARCOAT_ROUGHNESSMAP
		material.clearcoatRoughness *= texture2D( clearcoatRoughnessMap, vClearcoatRoughnessMapUv ).y;
	#endif
	material.clearcoat = saturate( material.clearcoat );	material.clearcoatRoughness = max( material.clearcoatRoughness, 0.0525 );
	material.clearcoatRoughness += geometryRoughness;
	material.clearcoatRoughness = min( material.clearcoatRoughness, 1.0 );
#endif
#ifdef USE_DISPERSION
	material.dispersion = dispersion;
#endif
#ifdef USE_IRIDESCENCE
	material.iridescence = iridescence;
	material.iridescenceIOR = iridescenceIOR;
	#ifdef USE_IRIDESCENCEMAP
		material.iridescence *= texture2D( iridescenceMap, vIridescenceMapUv ).r;
	#endif
	#ifdef USE_IRIDESCENCE_THICKNESSMAP
		material.iridescenceThickness = (iridescenceThicknessMaximum - iridescenceThicknessMinimum) * texture2D( iridescenceThicknessMap, vIridescenceThicknessMapUv ).g + iridescenceThicknessMinimum;
	#else
		material.iridescenceThickness = iridescenceThicknessMaximum;
	#endif
#endif
#ifdef USE_SHEEN
	material.sheenColor = sheenColor;
	#ifdef USE_SHEEN_COLORMAP
		material.sheenColor *= texture2D( sheenColorMap, vSheenColorMapUv ).rgb;
	#endif
	material.sheenRoughness = clamp( sheenRoughness, 0.07, 1.0 );
	#ifdef USE_SHEEN_ROUGHNESSMAP
		material.sheenRoughness *= texture2D( sheenRoughnessMap, vSheenRoughnessMapUv ).a;
	#endif
#endif
#ifdef USE_ANISOTROPY
	#ifdef USE_ANISOTROPYMAP
		mat2 anisotropyMat = mat2( anisotropyVector.x, anisotropyVector.y, - anisotropyVector.y, anisotropyVector.x );
		vec3 anisotropyPolar = texture2D( anisotropyMap, vAnisotropyMapUv ).rgb;
		vec2 anisotropyV = anisotropyMat * normalize( 2.0 * anisotropyPolar.rg - vec2( 1.0 ) ) * anisotropyPolar.b;
	#else
		vec2 anisotropyV = anisotropyVector;
	#endif
	material.anisotropy = length( anisotropyV );
	if( material.anisotropy == 0.0 ) {
		anisotropyV = vec2( 1.0, 0.0 );
	} else {
		anisotropyV /= material.anisotropy;
		material.anisotropy = saturate( material.anisotropy );
	}
	material.alphaT = mix( pow2( material.roughness ), 1.0, pow2( material.anisotropy ) );
	material.anisotropyT = tbn[ 0 ] * anisotropyV.x + tbn[ 1 ] * anisotropyV.y;
	material.anisotropyB = tbn[ 1 ] * anisotropyV.x - tbn[ 0 ] * anisotropyV.y;
#endif`,N0=`struct PhysicalMaterial {
	vec3 diffuseColor;
	float roughness;
	vec3 specularColor;
	float specularF90;
	float dispersion;
	#ifdef USE_CLEARCOAT
		float clearcoat;
		float clearcoatRoughness;
		vec3 clearcoatF0;
		float clearcoatF90;
	#endif
	#ifdef USE_IRIDESCENCE
		float iridescence;
		float iridescenceIOR;
		float iridescenceThickness;
		vec3 iridescenceFresnel;
		vec3 iridescenceF0;
	#endif
	#ifdef USE_SHEEN
		vec3 sheenColor;
		float sheenRoughness;
	#endif
	#ifdef IOR
		float ior;
	#endif
	#ifdef USE_TRANSMISSION
		float transmission;
		float transmissionAlpha;
		float thickness;
		float attenuationDistance;
		vec3 attenuationColor;
	#endif
	#ifdef USE_ANISOTROPY
		float anisotropy;
		float alphaT;
		vec3 anisotropyT;
		vec3 anisotropyB;
	#endif
};
vec3 clearcoatSpecularDirect = vec3( 0.0 );
vec3 clearcoatSpecularIndirect = vec3( 0.0 );
vec3 sheenSpecularDirect = vec3( 0.0 );
vec3 sheenSpecularIndirect = vec3(0.0 );
vec3 Schlick_to_F0( const in vec3 f, const in float f90, const in float dotVH ) {
    float x = clamp( 1.0 - dotVH, 0.0, 1.0 );
    float x2 = x * x;
    float x5 = clamp( x * x2 * x2, 0.0, 0.9999 );
    return ( f - vec3( f90 ) * x5 ) / ( 1.0 - x5 );
}
float V_GGX_SmithCorrelated( const in float alpha, const in float dotNL, const in float dotNV ) {
	float a2 = pow2( alpha );
	float gv = dotNL * sqrt( a2 + ( 1.0 - a2 ) * pow2( dotNV ) );
	float gl = dotNV * sqrt( a2 + ( 1.0 - a2 ) * pow2( dotNL ) );
	return 0.5 / max( gv + gl, EPSILON );
}
float D_GGX( const in float alpha, const in float dotNH ) {
	float a2 = pow2( alpha );
	float denom = pow2( dotNH ) * ( a2 - 1.0 ) + 1.0;
	return RECIPROCAL_PI * a2 / pow2( denom );
}
#ifdef USE_ANISOTROPY
	float V_GGX_SmithCorrelated_Anisotropic( const in float alphaT, const in float alphaB, const in float dotTV, const in float dotBV, const in float dotTL, const in float dotBL, const in float dotNV, const in float dotNL ) {
		float gv = dotNL * length( vec3( alphaT * dotTV, alphaB * dotBV, dotNV ) );
		float gl = dotNV * length( vec3( alphaT * dotTL, alphaB * dotBL, dotNL ) );
		float v = 0.5 / ( gv + gl );
		return saturate(v);
	}
	float D_GGX_Anisotropic( const in float alphaT, const in float alphaB, const in float dotNH, const in float dotTH, const in float dotBH ) {
		float a2 = alphaT * alphaB;
		highp vec3 v = vec3( alphaB * dotTH, alphaT * dotBH, a2 * dotNH );
		highp float v2 = dot( v, v );
		float w2 = a2 / v2;
		return RECIPROCAL_PI * a2 * pow2 ( w2 );
	}
#endif
#ifdef USE_CLEARCOAT
	vec3 BRDF_GGX_Clearcoat( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in PhysicalMaterial material) {
		vec3 f0 = material.clearcoatF0;
		float f90 = material.clearcoatF90;
		float roughness = material.clearcoatRoughness;
		float alpha = pow2( roughness );
		vec3 halfDir = normalize( lightDir + viewDir );
		float dotNL = saturate( dot( normal, lightDir ) );
		float dotNV = saturate( dot( normal, viewDir ) );
		float dotNH = saturate( dot( normal, halfDir ) );
		float dotVH = saturate( dot( viewDir, halfDir ) );
		vec3 F = F_Schlick( f0, f90, dotVH );
		float V = V_GGX_SmithCorrelated( alpha, dotNL, dotNV );
		float D = D_GGX( alpha, dotNH );
		return F * ( V * D );
	}
#endif
vec3 BRDF_GGX( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in PhysicalMaterial material ) {
	vec3 f0 = material.specularColor;
	float f90 = material.specularF90;
	float roughness = material.roughness;
	float alpha = pow2( roughness );
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNL = saturate( dot( normal, lightDir ) );
	float dotNV = saturate( dot( normal, viewDir ) );
	float dotNH = saturate( dot( normal, halfDir ) );
	float dotVH = saturate( dot( viewDir, halfDir ) );
	vec3 F = F_Schlick( f0, f90, dotVH );
	#ifdef USE_IRIDESCENCE
		F = mix( F, material.iridescenceFresnel, material.iridescence );
	#endif
	#ifdef USE_ANISOTROPY
		float dotTL = dot( material.anisotropyT, lightDir );
		float dotTV = dot( material.anisotropyT, viewDir );
		float dotTH = dot( material.anisotropyT, halfDir );
		float dotBL = dot( material.anisotropyB, lightDir );
		float dotBV = dot( material.anisotropyB, viewDir );
		float dotBH = dot( material.anisotropyB, halfDir );
		float V = V_GGX_SmithCorrelated_Anisotropic( material.alphaT, alpha, dotTV, dotBV, dotTL, dotBL, dotNV, dotNL );
		float D = D_GGX_Anisotropic( material.alphaT, alpha, dotNH, dotTH, dotBH );
	#else
		float V = V_GGX_SmithCorrelated( alpha, dotNL, dotNV );
		float D = D_GGX( alpha, dotNH );
	#endif
	return F * ( V * D );
}
vec2 LTC_Uv( const in vec3 N, const in vec3 V, const in float roughness ) {
	const float LUT_SIZE = 64.0;
	const float LUT_SCALE = ( LUT_SIZE - 1.0 ) / LUT_SIZE;
	const float LUT_BIAS = 0.5 / LUT_SIZE;
	float dotNV = saturate( dot( N, V ) );
	vec2 uv = vec2( roughness, sqrt( 1.0 - dotNV ) );
	uv = uv * LUT_SCALE + LUT_BIAS;
	return uv;
}
float LTC_ClippedSphereFormFactor( const in vec3 f ) {
	float l = length( f );
	return max( ( l * l + f.z ) / ( l + 1.0 ), 0.0 );
}
vec3 LTC_EdgeVectorFormFactor( const in vec3 v1, const in vec3 v2 ) {
	float x = dot( v1, v2 );
	float y = abs( x );
	float a = 0.8543985 + ( 0.4965155 + 0.0145206 * y ) * y;
	float b = 3.4175940 + ( 4.1616724 + y ) * y;
	float v = a / b;
	float theta_sintheta = ( x > 0.0 ) ? v : 0.5 * inversesqrt( max( 1.0 - x * x, 1e-7 ) ) - v;
	return cross( v1, v2 ) * theta_sintheta;
}
vec3 LTC_Evaluate( const in vec3 N, const in vec3 V, const in vec3 P, const in mat3 mInv, const in vec3 rectCoords[ 4 ] ) {
	vec3 v1 = rectCoords[ 1 ] - rectCoords[ 0 ];
	vec3 v2 = rectCoords[ 3 ] - rectCoords[ 0 ];
	vec3 lightNormal = cross( v1, v2 );
	if( dot( lightNormal, P - rectCoords[ 0 ] ) < 0.0 ) return vec3( 0.0 );
	vec3 T1, T2;
	T1 = normalize( V - N * dot( V, N ) );
	T2 = - cross( N, T1 );
	mat3 mat = mInv * transposeMat3( mat3( T1, T2, N ) );
	vec3 coords[ 4 ];
	coords[ 0 ] = mat * ( rectCoords[ 0 ] - P );
	coords[ 1 ] = mat * ( rectCoords[ 1 ] - P );
	coords[ 2 ] = mat * ( rectCoords[ 2 ] - P );
	coords[ 3 ] = mat * ( rectCoords[ 3 ] - P );
	coords[ 0 ] = normalize( coords[ 0 ] );
	coords[ 1 ] = normalize( coords[ 1 ] );
	coords[ 2 ] = normalize( coords[ 2 ] );
	coords[ 3 ] = normalize( coords[ 3 ] );
	vec3 vectorFormFactor = vec3( 0.0 );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 0 ], coords[ 1 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 1 ], coords[ 2 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 2 ], coords[ 3 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 3 ], coords[ 0 ] );
	float result = LTC_ClippedSphereFormFactor( vectorFormFactor );
	return vec3( result );
}
#if defined( USE_SHEEN )
float D_Charlie( float roughness, float dotNH ) {
	float alpha = pow2( roughness );
	float invAlpha = 1.0 / alpha;
	float cos2h = dotNH * dotNH;
	float sin2h = max( 1.0 - cos2h, 0.0078125 );
	return ( 2.0 + invAlpha ) * pow( sin2h, invAlpha * 0.5 ) / ( 2.0 * PI );
}
float V_Neubelt( float dotNV, float dotNL ) {
	return saturate( 1.0 / ( 4.0 * ( dotNL + dotNV - dotNL * dotNV ) ) );
}
vec3 BRDF_Sheen( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, vec3 sheenColor, const in float sheenRoughness ) {
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNL = saturate( dot( normal, lightDir ) );
	float dotNV = saturate( dot( normal, viewDir ) );
	float dotNH = saturate( dot( normal, halfDir ) );
	float D = D_Charlie( sheenRoughness, dotNH );
	float V = V_Neubelt( dotNV, dotNL );
	return sheenColor * ( D * V );
}
#endif
float IBLSheenBRDF( const in vec3 normal, const in vec3 viewDir, const in float roughness ) {
	float dotNV = saturate( dot( normal, viewDir ) );
	float r2 = roughness * roughness;
	float a = roughness < 0.25 ? -339.2 * r2 + 161.4 * roughness - 25.9 : -8.48 * r2 + 14.3 * roughness - 9.95;
	float b = roughness < 0.25 ? 44.0 * r2 - 23.7 * roughness + 3.26 : 1.97 * r2 - 3.27 * roughness + 0.72;
	float DG = exp( a * dotNV + b ) + ( roughness < 0.25 ? 0.0 : 0.1 * ( roughness - 0.25 ) );
	return saturate( DG * RECIPROCAL_PI );
}
vec2 DFGApprox( const in vec3 normal, const in vec3 viewDir, const in float roughness ) {
	float dotNV = saturate( dot( normal, viewDir ) );
	const vec4 c0 = vec4( - 1, - 0.0275, - 0.572, 0.022 );
	const vec4 c1 = vec4( 1, 0.0425, 1.04, - 0.04 );
	vec4 r = roughness * c0 + c1;
	float a004 = min( r.x * r.x, exp2( - 9.28 * dotNV ) ) * r.x + r.y;
	vec2 fab = vec2( - 1.04, 1.04 ) * a004 + r.zw;
	return fab;
}
vec3 EnvironmentBRDF( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float roughness ) {
	vec2 fab = DFGApprox( normal, viewDir, roughness );
	return specularColor * fab.x + specularF90 * fab.y;
}
#ifdef USE_IRIDESCENCE
void computeMultiscatteringIridescence( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float iridescence, const in vec3 iridescenceF0, const in float roughness, inout vec3 singleScatter, inout vec3 multiScatter ) {
#else
void computeMultiscattering( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float roughness, inout vec3 singleScatter, inout vec3 multiScatter ) {
#endif
	vec2 fab = DFGApprox( normal, viewDir, roughness );
	#ifdef USE_IRIDESCENCE
		vec3 Fr = mix( specularColor, iridescenceF0, iridescence );
	#else
		vec3 Fr = specularColor;
	#endif
	vec3 FssEss = Fr * fab.x + specularF90 * fab.y;
	float Ess = fab.x + fab.y;
	float Ems = 1.0 - Ess;
	vec3 Favg = Fr + ( 1.0 - Fr ) * 0.047619;	vec3 Fms = FssEss * Favg / ( 1.0 - Ems * Favg );
	singleScatter += FssEss;
	multiScatter += Fms * Ems;
}
#if NUM_RECT_AREA_LIGHTS > 0
	void RE_Direct_RectArea_Physical( const in RectAreaLight rectAreaLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
		vec3 normal = geometryNormal;
		vec3 viewDir = geometryViewDir;
		vec3 position = geometryPosition;
		vec3 lightPos = rectAreaLight.position;
		vec3 halfWidth = rectAreaLight.halfWidth;
		vec3 halfHeight = rectAreaLight.halfHeight;
		vec3 lightColor = rectAreaLight.color;
		float roughness = material.roughness;
		vec3 rectCoords[ 4 ];
		rectCoords[ 0 ] = lightPos + halfWidth - halfHeight;		rectCoords[ 1 ] = lightPos - halfWidth - halfHeight;
		rectCoords[ 2 ] = lightPos - halfWidth + halfHeight;
		rectCoords[ 3 ] = lightPos + halfWidth + halfHeight;
		vec2 uv = LTC_Uv( normal, viewDir, roughness );
		vec4 t1 = texture2D( ltc_1, uv );
		vec4 t2 = texture2D( ltc_2, uv );
		mat3 mInv = mat3(
			vec3( t1.x, 0, t1.y ),
			vec3(    0, 1,    0 ),
			vec3( t1.z, 0, t1.w )
		);
		vec3 fresnel = ( material.specularColor * t2.x + ( vec3( 1.0 ) - material.specularColor ) * t2.y );
		reflectedLight.directSpecular += lightColor * fresnel * LTC_Evaluate( normal, viewDir, position, mInv, rectCoords );
		reflectedLight.directDiffuse += lightColor * material.diffuseColor * LTC_Evaluate( normal, viewDir, position, mat3( 1.0 ), rectCoords );
	}
#endif
void RE_Direct_Physical( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	#ifdef USE_CLEARCOAT
		float dotNLcc = saturate( dot( geometryClearcoatNormal, directLight.direction ) );
		vec3 ccIrradiance = dotNLcc * directLight.color;
		clearcoatSpecularDirect += ccIrradiance * BRDF_GGX_Clearcoat( directLight.direction, geometryViewDir, geometryClearcoatNormal, material );
	#endif
	#ifdef USE_SHEEN
		sheenSpecularDirect += irradiance * BRDF_Sheen( directLight.direction, geometryViewDir, geometryNormal, material.sheenColor, material.sheenRoughness );
	#endif
	reflectedLight.directSpecular += irradiance * BRDF_GGX( directLight.direction, geometryViewDir, geometryNormal, material );
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Physical( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectSpecular_Physical( const in vec3 radiance, const in vec3 irradiance, const in vec3 clearcoatRadiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight) {
	#ifdef USE_CLEARCOAT
		clearcoatSpecularIndirect += clearcoatRadiance * EnvironmentBRDF( geometryClearcoatNormal, geometryViewDir, material.clearcoatF0, material.clearcoatF90, material.clearcoatRoughness );
	#endif
	#ifdef USE_SHEEN
		sheenSpecularIndirect += irradiance * material.sheenColor * IBLSheenBRDF( geometryNormal, geometryViewDir, material.sheenRoughness );
	#endif
	vec3 singleScattering = vec3( 0.0 );
	vec3 multiScattering = vec3( 0.0 );
	vec3 cosineWeightedIrradiance = irradiance * RECIPROCAL_PI;
	#ifdef USE_IRIDESCENCE
		computeMultiscatteringIridescence( geometryNormal, geometryViewDir, material.specularColor, material.specularF90, material.iridescence, material.iridescenceFresnel, material.roughness, singleScattering, multiScattering );
	#else
		computeMultiscattering( geometryNormal, geometryViewDir, material.specularColor, material.specularF90, material.roughness, singleScattering, multiScattering );
	#endif
	vec3 totalScattering = singleScattering + multiScattering;
	vec3 diffuse = material.diffuseColor * ( 1.0 - max( max( totalScattering.r, totalScattering.g ), totalScattering.b ) );
	reflectedLight.indirectSpecular += radiance * singleScattering;
	reflectedLight.indirectSpecular += multiScattering * cosineWeightedIrradiance;
	reflectedLight.indirectDiffuse += diffuse * cosineWeightedIrradiance;
}
#define RE_Direct				RE_Direct_Physical
#define RE_Direct_RectArea		RE_Direct_RectArea_Physical
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Physical
#define RE_IndirectSpecular		RE_IndirectSpecular_Physical
float computeSpecularOcclusion( const in float dotNV, const in float ambientOcclusion, const in float roughness ) {
	return saturate( pow( dotNV + ambientOcclusion, exp2( - 16.0 * roughness - 1.0 ) ) - 1.0 + ambientOcclusion );
}`,z0=`
vec3 geometryPosition = - vViewPosition;
vec3 geometryNormal = normal;
vec3 geometryViewDir = ( isOrthographic ) ? vec3( 0, 0, 1 ) : normalize( vViewPosition );
vec3 geometryClearcoatNormal = vec3( 0.0 );
#ifdef USE_CLEARCOAT
	geometryClearcoatNormal = clearcoatNormal;
#endif
#ifdef USE_IRIDESCENCE
	float dotNVi = saturate( dot( normal, geometryViewDir ) );
	if ( material.iridescenceThickness == 0.0 ) {
		material.iridescence = 0.0;
	} else {
		material.iridescence = saturate( material.iridescence );
	}
	if ( material.iridescence > 0.0 ) {
		material.iridescenceFresnel = evalIridescence( 1.0, material.iridescenceIOR, dotNVi, material.iridescenceThickness, material.specularColor );
		material.iridescenceF0 = Schlick_to_F0( material.iridescenceFresnel, 1.0, dotNVi );
	}
#endif
IncidentLight directLight;
#if ( NUM_POINT_LIGHTS > 0 ) && defined( RE_Direct )
	PointLight pointLight;
	#if defined( USE_SHADOWMAP ) && NUM_POINT_LIGHT_SHADOWS > 0
	PointLightShadow pointLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_POINT_LIGHTS; i ++ ) {
		pointLight = pointLights[ i ];
		getPointLightInfo( pointLight, geometryPosition, directLight );
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_POINT_LIGHT_SHADOWS )
		pointLightShadow = pointLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getPointShadow( pointShadowMap[ i ], pointLightShadow.shadowMapSize, pointLightShadow.shadowIntensity, pointLightShadow.shadowBias, pointLightShadow.shadowRadius, vPointShadowCoord[ i ], pointLightShadow.shadowCameraNear, pointLightShadow.shadowCameraFar ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_SPOT_LIGHTS > 0 ) && defined( RE_Direct )
	SpotLight spotLight;
	vec4 spotColor;
	vec3 spotLightCoord;
	bool inSpotLightMap;
	#if defined( USE_SHADOWMAP ) && NUM_SPOT_LIGHT_SHADOWS > 0
	SpotLightShadow spotLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHTS; i ++ ) {
		spotLight = spotLights[ i ];
		getSpotLightInfo( spotLight, geometryPosition, directLight );
		#if ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS )
		#define SPOT_LIGHT_MAP_INDEX UNROLLED_LOOP_INDEX
		#elif ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
		#define SPOT_LIGHT_MAP_INDEX NUM_SPOT_LIGHT_MAPS
		#else
		#define SPOT_LIGHT_MAP_INDEX ( UNROLLED_LOOP_INDEX - NUM_SPOT_LIGHT_SHADOWS + NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS )
		#endif
		#if ( SPOT_LIGHT_MAP_INDEX < NUM_SPOT_LIGHT_MAPS )
			spotLightCoord = vSpotLightCoord[ i ].xyz / vSpotLightCoord[ i ].w;
			inSpotLightMap = all( lessThan( abs( spotLightCoord * 2. - 1. ), vec3( 1.0 ) ) );
			spotColor = texture2D( spotLightMap[ SPOT_LIGHT_MAP_INDEX ], spotLightCoord.xy );
			directLight.color = inSpotLightMap ? directLight.color * spotColor.rgb : directLight.color;
		#endif
		#undef SPOT_LIGHT_MAP_INDEX
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
		spotLightShadow = spotLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getShadow( spotShadowMap[ i ], spotLightShadow.shadowMapSize, spotLightShadow.shadowIntensity, spotLightShadow.shadowBias, spotLightShadow.shadowRadius, vSpotLightCoord[ i ] ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_DIR_LIGHTS > 0 ) && defined( RE_Direct )
	DirectionalLight directionalLight;
	#if defined( USE_SHADOWMAP ) && NUM_DIR_LIGHT_SHADOWS > 0
	DirectionalLightShadow directionalLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_DIR_LIGHTS; i ++ ) {
		directionalLight = directionalLights[ i ];
		getDirectionalLightInfo( directionalLight, directLight );
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_DIR_LIGHT_SHADOWS )
		directionalLightShadow = directionalLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getShadow( directionalShadowMap[ i ], directionalLightShadow.shadowMapSize, directionalLightShadow.shadowIntensity, directionalLightShadow.shadowBias, directionalLightShadow.shadowRadius, vDirectionalShadowCoord[ i ] ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_RECT_AREA_LIGHTS > 0 ) && defined( RE_Direct_RectArea )
	RectAreaLight rectAreaLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_RECT_AREA_LIGHTS; i ++ ) {
		rectAreaLight = rectAreaLights[ i ];
		RE_Direct_RectArea( rectAreaLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if defined( RE_IndirectDiffuse )
	vec3 iblIrradiance = vec3( 0.0 );
	vec3 irradiance = getAmbientLightIrradiance( ambientLightColor );
	#if defined( USE_LIGHT_PROBES )
		irradiance += getLightProbeIrradiance( lightProbe, geometryNormal );
	#endif
	#if ( NUM_HEMI_LIGHTS > 0 )
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_HEMI_LIGHTS; i ++ ) {
			irradiance += getHemisphereLightIrradiance( hemisphereLights[ i ], geometryNormal );
		}
		#pragma unroll_loop_end
	#endif
#endif
#if defined( RE_IndirectSpecular )
	vec3 radiance = vec3( 0.0 );
	vec3 clearcoatRadiance = vec3( 0.0 );
#endif`,k0=`#if defined( RE_IndirectDiffuse )
	#ifdef USE_LIGHTMAP
		vec4 lightMapTexel = texture2D( lightMap, vLightMapUv );
		vec3 lightMapIrradiance = lightMapTexel.rgb * lightMapIntensity;
		irradiance += lightMapIrradiance;
	#endif
	#if defined( USE_ENVMAP ) && defined( STANDARD ) && defined( ENVMAP_TYPE_CUBE_UV )
		iblIrradiance += getIBLIrradiance( geometryNormal );
	#endif
#endif
#if defined( USE_ENVMAP ) && defined( RE_IndirectSpecular )
	#ifdef USE_ANISOTROPY
		radiance += getIBLAnisotropyRadiance( geometryViewDir, geometryNormal, material.roughness, material.anisotropyB, material.anisotropy );
	#else
		radiance += getIBLRadiance( geometryViewDir, geometryNormal, material.roughness );
	#endif
	#ifdef USE_CLEARCOAT
		clearcoatRadiance += getIBLRadiance( geometryViewDir, geometryClearcoatNormal, material.clearcoatRoughness );
	#endif
#endif`,F0=`#if defined( RE_IndirectDiffuse )
	RE_IndirectDiffuse( irradiance, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
#endif
#if defined( RE_IndirectSpecular )
	RE_IndirectSpecular( radiance, iblIrradiance, clearcoatRadiance, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
#endif`,O0=`#if defined( USE_LOGDEPTHBUF )
	gl_FragDepth = vIsPerspective == 0.0 ? gl_FragCoord.z : log2( vFragDepth ) * logDepthBufFC * 0.5;
#endif`,B0=`#if defined( USE_LOGDEPTHBUF )
	uniform float logDepthBufFC;
	varying float vFragDepth;
	varying float vIsPerspective;
#endif`,H0=`#ifdef USE_LOGDEPTHBUF
	varying float vFragDepth;
	varying float vIsPerspective;
#endif`,V0=`#ifdef USE_LOGDEPTHBUF
	vFragDepth = 1.0 + gl_Position.w;
	vIsPerspective = float( isPerspectiveMatrix( projectionMatrix ) );
#endif`,G0=`#ifdef USE_MAP
	vec4 sampledDiffuseColor = texture2D( map, vMapUv );
	#ifdef DECODE_VIDEO_TEXTURE
		sampledDiffuseColor = sRGBTransferEOTF( sampledDiffuseColor );
	#endif
	diffuseColor *= sampledDiffuseColor;
#endif`,W0=`#ifdef USE_MAP
	uniform sampler2D map;
#endif`,X0=`#if defined( USE_MAP ) || defined( USE_ALPHAMAP )
	#if defined( USE_POINTS_UV )
		vec2 uv = vUv;
	#else
		vec2 uv = ( uvTransform * vec3( gl_PointCoord.x, 1.0 - gl_PointCoord.y, 1 ) ).xy;
	#endif
#endif
#ifdef USE_MAP
	diffuseColor *= texture2D( map, uv );
#endif
#ifdef USE_ALPHAMAP
	diffuseColor.a *= texture2D( alphaMap, uv ).g;
#endif`,q0=`#if defined( USE_POINTS_UV )
	varying vec2 vUv;
#else
	#if defined( USE_MAP ) || defined( USE_ALPHAMAP )
		uniform mat3 uvTransform;
	#endif
#endif
#ifdef USE_MAP
	uniform sampler2D map;
#endif
#ifdef USE_ALPHAMAP
	uniform sampler2D alphaMap;
#endif`,Y0=`float metalnessFactor = metalness;
#ifdef USE_METALNESSMAP
	vec4 texelMetalness = texture2D( metalnessMap, vMetalnessMapUv );
	metalnessFactor *= texelMetalness.b;
#endif`,$0=`#ifdef USE_METALNESSMAP
	uniform sampler2D metalnessMap;
#endif`,Z0=`#ifdef USE_INSTANCING_MORPH
	float morphTargetInfluences[ MORPHTARGETS_COUNT ];
	float morphTargetBaseInfluence = texelFetch( morphTexture, ivec2( 0, gl_InstanceID ), 0 ).r;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		morphTargetInfluences[i] =  texelFetch( morphTexture, ivec2( i + 1, gl_InstanceID ), 0 ).r;
	}
#endif`,J0=`#if defined( USE_MORPHCOLORS )
	vColor *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		#if defined( USE_COLOR_ALPHA )
			if ( morphTargetInfluences[ i ] != 0.0 ) vColor += getMorph( gl_VertexID, i, 2 ) * morphTargetInfluences[ i ];
		#elif defined( USE_COLOR )
			if ( morphTargetInfluences[ i ] != 0.0 ) vColor += getMorph( gl_VertexID, i, 2 ).rgb * morphTargetInfluences[ i ];
		#endif
	}
#endif`,K0=`#ifdef USE_MORPHNORMALS
	objectNormal *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		if ( morphTargetInfluences[ i ] != 0.0 ) objectNormal += getMorph( gl_VertexID, i, 1 ).xyz * morphTargetInfluences[ i ];
	}
#endif`,j0=`#ifdef USE_MORPHTARGETS
	#ifndef USE_INSTANCING_MORPH
		uniform float morphTargetBaseInfluence;
		uniform float morphTargetInfluences[ MORPHTARGETS_COUNT ];
	#endif
	uniform sampler2DArray morphTargetsTexture;
	uniform ivec2 morphTargetsTextureSize;
	vec4 getMorph( const in int vertexIndex, const in int morphTargetIndex, const in int offset ) {
		int texelIndex = vertexIndex * MORPHTARGETS_TEXTURE_STRIDE + offset;
		int y = texelIndex / morphTargetsTextureSize.x;
		int x = texelIndex - y * morphTargetsTextureSize.x;
		ivec3 morphUV = ivec3( x, y, morphTargetIndex );
		return texelFetch( morphTargetsTexture, morphUV, 0 );
	}
#endif`,Q0=`#ifdef USE_MORPHTARGETS
	transformed *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		if ( morphTargetInfluences[ i ] != 0.0 ) transformed += getMorph( gl_VertexID, i, 0 ).xyz * morphTargetInfluences[ i ];
	}
#endif`,tg=`float faceDirection = gl_FrontFacing ? 1.0 : - 1.0;
#ifdef FLAT_SHADED
	vec3 fdx = dFdx( vViewPosition );
	vec3 fdy = dFdy( vViewPosition );
	vec3 normal = normalize( cross( fdx, fdy ) );
#else
	vec3 normal = normalize( vNormal );
	#ifdef DOUBLE_SIDED
		normal *= faceDirection;
	#endif
#endif
#if defined( USE_NORMALMAP_TANGENTSPACE ) || defined( USE_CLEARCOAT_NORMALMAP ) || defined( USE_ANISOTROPY )
	#ifdef USE_TANGENT
		mat3 tbn = mat3( normalize( vTangent ), normalize( vBitangent ), normal );
	#else
		mat3 tbn = getTangentFrame( - vViewPosition, normal,
		#if defined( USE_NORMALMAP )
			vNormalMapUv
		#elif defined( USE_CLEARCOAT_NORMALMAP )
			vClearcoatNormalMapUv
		#else
			vUv
		#endif
		);
	#endif
	#if defined( DOUBLE_SIDED ) && ! defined( FLAT_SHADED )
		tbn[0] *= faceDirection;
		tbn[1] *= faceDirection;
	#endif
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	#ifdef USE_TANGENT
		mat3 tbn2 = mat3( normalize( vTangent ), normalize( vBitangent ), normal );
	#else
		mat3 tbn2 = getTangentFrame( - vViewPosition, normal, vClearcoatNormalMapUv );
	#endif
	#if defined( DOUBLE_SIDED ) && ! defined( FLAT_SHADED )
		tbn2[0] *= faceDirection;
		tbn2[1] *= faceDirection;
	#endif
#endif
vec3 nonPerturbedNormal = normal;`,eg=`#ifdef USE_NORMALMAP_OBJECTSPACE
	normal = texture2D( normalMap, vNormalMapUv ).xyz * 2.0 - 1.0;
	#ifdef FLIP_SIDED
		normal = - normal;
	#endif
	#ifdef DOUBLE_SIDED
		normal = normal * faceDirection;
	#endif
	normal = normalize( normalMatrix * normal );
#elif defined( USE_NORMALMAP_TANGENTSPACE )
	vec3 mapN = texture2D( normalMap, vNormalMapUv ).xyz * 2.0 - 1.0;
	mapN.xy *= normalScale;
	normal = normalize( tbn * mapN );
#elif defined( USE_BUMPMAP )
	normal = perturbNormalArb( - vViewPosition, normal, dHdxy_fwd(), faceDirection );
#endif`,ng=`#ifndef FLAT_SHADED
	varying vec3 vNormal;
	#ifdef USE_TANGENT
		varying vec3 vTangent;
		varying vec3 vBitangent;
	#endif
#endif`,ig=`#ifndef FLAT_SHADED
	varying vec3 vNormal;
	#ifdef USE_TANGENT
		varying vec3 vTangent;
		varying vec3 vBitangent;
	#endif
#endif`,sg=`#ifndef FLAT_SHADED
	vNormal = normalize( transformedNormal );
	#ifdef USE_TANGENT
		vTangent = normalize( transformedTangent );
		vBitangent = normalize( cross( vNormal, vTangent ) * tangent.w );
	#endif
#endif`,rg=`#ifdef USE_NORMALMAP
	uniform sampler2D normalMap;
	uniform vec2 normalScale;
#endif
#ifdef USE_NORMALMAP_OBJECTSPACE
	uniform mat3 normalMatrix;
#endif
#if ! defined ( USE_TANGENT ) && ( defined ( USE_NORMALMAP_TANGENTSPACE ) || defined ( USE_CLEARCOAT_NORMALMAP ) || defined( USE_ANISOTROPY ) )
	mat3 getTangentFrame( vec3 eye_pos, vec3 surf_norm, vec2 uv ) {
		vec3 q0 = dFdx( eye_pos.xyz );
		vec3 q1 = dFdy( eye_pos.xyz );
		vec2 st0 = dFdx( uv.st );
		vec2 st1 = dFdy( uv.st );
		vec3 N = surf_norm;
		vec3 q1perp = cross( q1, N );
		vec3 q0perp = cross( N, q0 );
		vec3 T = q1perp * st0.x + q0perp * st1.x;
		vec3 B = q1perp * st0.y + q0perp * st1.y;
		float det = max( dot( T, T ), dot( B, B ) );
		float scale = ( det == 0.0 ) ? 0.0 : inversesqrt( det );
		return mat3( T * scale, B * scale, N );
	}
#endif`,og=`#ifdef USE_CLEARCOAT
	vec3 clearcoatNormal = nonPerturbedNormal;
#endif`,ag=`#ifdef USE_CLEARCOAT_NORMALMAP
	vec3 clearcoatMapN = texture2D( clearcoatNormalMap, vClearcoatNormalMapUv ).xyz * 2.0 - 1.0;
	clearcoatMapN.xy *= clearcoatNormalScale;
	clearcoatNormal = normalize( tbn2 * clearcoatMapN );
#endif`,lg=`#ifdef USE_CLEARCOATMAP
	uniform sampler2D clearcoatMap;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	uniform sampler2D clearcoatNormalMap;
	uniform vec2 clearcoatNormalScale;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	uniform sampler2D clearcoatRoughnessMap;
#endif`,cg=`#ifdef USE_IRIDESCENCEMAP
	uniform sampler2D iridescenceMap;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	uniform sampler2D iridescenceThicknessMap;
#endif`,hg=`#ifdef OPAQUE
diffuseColor.a = 1.0;
#endif
#ifdef USE_TRANSMISSION
diffuseColor.a *= material.transmissionAlpha;
#endif
gl_FragColor = vec4( outgoingLight, diffuseColor.a );`,ug=`vec3 packNormalToRGB( const in vec3 normal ) {
	return normalize( normal ) * 0.5 + 0.5;
}
vec3 unpackRGBToNormal( const in vec3 rgb ) {
	return 2.0 * rgb.xyz - 1.0;
}
const float PackUpscale = 256. / 255.;const float UnpackDownscale = 255. / 256.;const float ShiftRight8 = 1. / 256.;
const float Inv255 = 1. / 255.;
const vec4 PackFactors = vec4( 1.0, 256.0, 256.0 * 256.0, 256.0 * 256.0 * 256.0 );
const vec2 UnpackFactors2 = vec2( UnpackDownscale, 1.0 / PackFactors.g );
const vec3 UnpackFactors3 = vec3( UnpackDownscale / PackFactors.rg, 1.0 / PackFactors.b );
const vec4 UnpackFactors4 = vec4( UnpackDownscale / PackFactors.rgb, 1.0 / PackFactors.a );
vec4 packDepthToRGBA( const in float v ) {
	if( v <= 0.0 )
		return vec4( 0., 0., 0., 0. );
	if( v >= 1.0 )
		return vec4( 1., 1., 1., 1. );
	float vuf;
	float af = modf( v * PackFactors.a, vuf );
	float bf = modf( vuf * ShiftRight8, vuf );
	float gf = modf( vuf * ShiftRight8, vuf );
	return vec4( vuf * Inv255, gf * PackUpscale, bf * PackUpscale, af );
}
vec3 packDepthToRGB( const in float v ) {
	if( v <= 0.0 )
		return vec3( 0., 0., 0. );
	if( v >= 1.0 )
		return vec3( 1., 1., 1. );
	float vuf;
	float bf = modf( v * PackFactors.b, vuf );
	float gf = modf( vuf * ShiftRight8, vuf );
	return vec3( vuf * Inv255, gf * PackUpscale, bf );
}
vec2 packDepthToRG( const in float v ) {
	if( v <= 0.0 )
		return vec2( 0., 0. );
	if( v >= 1.0 )
		return vec2( 1., 1. );
	float vuf;
	float gf = modf( v * 256., vuf );
	return vec2( vuf * Inv255, gf );
}
float unpackRGBAToDepth( const in vec4 v ) {
	return dot( v, UnpackFactors4 );
}
float unpackRGBToDepth( const in vec3 v ) {
	return dot( v, UnpackFactors3 );
}
float unpackRGToDepth( const in vec2 v ) {
	return v.r * UnpackFactors2.r + v.g * UnpackFactors2.g;
}
vec4 pack2HalfToRGBA( const in vec2 v ) {
	vec4 r = vec4( v.x, fract( v.x * 255.0 ), v.y, fract( v.y * 255.0 ) );
	return vec4( r.x - r.y / 255.0, r.y, r.z - r.w / 255.0, r.w );
}
vec2 unpackRGBATo2Half( const in vec4 v ) {
	return vec2( v.x + ( v.y / 255.0 ), v.z + ( v.w / 255.0 ) );
}
float viewZToOrthographicDepth( const in float viewZ, const in float near, const in float far ) {
	return ( viewZ + near ) / ( near - far );
}
float orthographicDepthToViewZ( const in float depth, const in float near, const in float far ) {
	return depth * ( near - far ) - near;
}
float viewZToPerspectiveDepth( const in float viewZ, const in float near, const in float far ) {
	return ( ( near + viewZ ) * far ) / ( ( far - near ) * viewZ );
}
float perspectiveDepthToViewZ( const in float depth, const in float near, const in float far ) {
	return ( near * far ) / ( ( far - near ) * depth - far );
}`,dg=`#ifdef PREMULTIPLIED_ALPHA
	gl_FragColor.rgb *= gl_FragColor.a;
#endif`,fg=`vec4 mvPosition = vec4( transformed, 1.0 );
#ifdef USE_BATCHING
	mvPosition = batchingMatrix * mvPosition;
#endif
#ifdef USE_INSTANCING
	mvPosition = instanceMatrix * mvPosition;
#endif
mvPosition = modelViewMatrix * mvPosition;
gl_Position = projectionMatrix * mvPosition;`,pg=`#ifdef DITHERING
	gl_FragColor.rgb = dithering( gl_FragColor.rgb );
#endif`,mg=`#ifdef DITHERING
	vec3 dithering( vec3 color ) {
		float grid_position = rand( gl_FragCoord.xy );
		vec3 dither_shift_RGB = vec3( 0.25 / 255.0, -0.25 / 255.0, 0.25 / 255.0 );
		dither_shift_RGB = mix( 2.0 * dither_shift_RGB, -2.0 * dither_shift_RGB, grid_position );
		return color + dither_shift_RGB;
	}
#endif`,gg=`float roughnessFactor = roughness;
#ifdef USE_ROUGHNESSMAP
	vec4 texelRoughness = texture2D( roughnessMap, vRoughnessMapUv );
	roughnessFactor *= texelRoughness.g;
#endif`,xg=`#ifdef USE_ROUGHNESSMAP
	uniform sampler2D roughnessMap;
#endif`,yg=`#if NUM_SPOT_LIGHT_COORDS > 0
	varying vec4 vSpotLightCoord[ NUM_SPOT_LIGHT_COORDS ];
#endif
#if NUM_SPOT_LIGHT_MAPS > 0
	uniform sampler2D spotLightMap[ NUM_SPOT_LIGHT_MAPS ];
#endif
#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
		uniform sampler2D directionalShadowMap[ NUM_DIR_LIGHT_SHADOWS ];
		varying vec4 vDirectionalShadowCoord[ NUM_DIR_LIGHT_SHADOWS ];
		struct DirectionalLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform DirectionalLightShadow directionalLightShadows[ NUM_DIR_LIGHT_SHADOWS ];
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
		uniform sampler2D spotShadowMap[ NUM_SPOT_LIGHT_SHADOWS ];
		struct SpotLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform SpotLightShadow spotLightShadows[ NUM_SPOT_LIGHT_SHADOWS ];
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		uniform sampler2D pointShadowMap[ NUM_POINT_LIGHT_SHADOWS ];
		varying vec4 vPointShadowCoord[ NUM_POINT_LIGHT_SHADOWS ];
		struct PointLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
			float shadowCameraNear;
			float shadowCameraFar;
		};
		uniform PointLightShadow pointLightShadows[ NUM_POINT_LIGHT_SHADOWS ];
	#endif
	float texture2DCompare( sampler2D depths, vec2 uv, float compare ) {
		return step( compare, unpackRGBAToDepth( texture2D( depths, uv ) ) );
	}
	vec2 texture2DDistribution( sampler2D shadow, vec2 uv ) {
		return unpackRGBATo2Half( texture2D( shadow, uv ) );
	}
	float VSMShadow (sampler2D shadow, vec2 uv, float compare ){
		float occlusion = 1.0;
		vec2 distribution = texture2DDistribution( shadow, uv );
		float hard_shadow = step( compare , distribution.x );
		if (hard_shadow != 1.0 ) {
			float distance = compare - distribution.x ;
			float variance = max( 0.00000, distribution.y * distribution.y );
			float softness_probability = variance / (variance + distance * distance );			softness_probability = clamp( ( softness_probability - 0.3 ) / ( 0.95 - 0.3 ), 0.0, 1.0 );			occlusion = clamp( max( hard_shadow, softness_probability ), 0.0, 1.0 );
		}
		return occlusion;
	}
	float getShadow( sampler2D shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord ) {
		float shadow = 1.0;
		shadowCoord.xyz /= shadowCoord.w;
		shadowCoord.z += shadowBias;
		bool inFrustum = shadowCoord.x >= 0.0 && shadowCoord.x <= 1.0 && shadowCoord.y >= 0.0 && shadowCoord.y <= 1.0;
		bool frustumTest = inFrustum && shadowCoord.z <= 1.0;
		if ( frustumTest ) {
		#if defined( SHADOWMAP_TYPE_PCF )
			vec2 texelSize = vec2( 1.0 ) / shadowMapSize;
			float dx0 = - texelSize.x * shadowRadius;
			float dy0 = - texelSize.y * shadowRadius;
			float dx1 = + texelSize.x * shadowRadius;
			float dy1 = + texelSize.y * shadowRadius;
			float dx2 = dx0 / 2.0;
			float dy2 = dy0 / 2.0;
			float dx3 = dx1 / 2.0;
			float dy3 = dy1 / 2.0;
			shadow = (
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy, shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, dy1 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy1 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, dy1 ), shadowCoord.z )
			) * ( 1.0 / 17.0 );
		#elif defined( SHADOWMAP_TYPE_PCF_SOFT )
			vec2 texelSize = vec2( 1.0 ) / shadowMapSize;
			float dx = texelSize.x;
			float dy = texelSize.y;
			vec2 uv = shadowCoord.xy;
			vec2 f = fract( uv * shadowMapSize + 0.5 );
			uv -= f * texelSize;
			shadow = (
				texture2DCompare( shadowMap, uv, shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + vec2( dx, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + vec2( 0.0, dy ), shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + texelSize, shadowCoord.z ) +
				mix( texture2DCompare( shadowMap, uv + vec2( -dx, 0.0 ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, 0.0 ), shadowCoord.z ),
					 f.x ) +
				mix( texture2DCompare( shadowMap, uv + vec2( -dx, dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, dy ), shadowCoord.z ),
					 f.x ) +
				mix( texture2DCompare( shadowMap, uv + vec2( 0.0, -dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 0.0, 2.0 * dy ), shadowCoord.z ),
					 f.y ) +
				mix( texture2DCompare( shadowMap, uv + vec2( dx, -dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( dx, 2.0 * dy ), shadowCoord.z ),
					 f.y ) +
				mix( mix( texture2DCompare( shadowMap, uv + vec2( -dx, -dy ), shadowCoord.z ),
						  texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, -dy ), shadowCoord.z ),
						  f.x ),
					 mix( texture2DCompare( shadowMap, uv + vec2( -dx, 2.0 * dy ), shadowCoord.z ),
						  texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, 2.0 * dy ), shadowCoord.z ),
						  f.x ),
					 f.y )
			) * ( 1.0 / 9.0 );
		#elif defined( SHADOWMAP_TYPE_VSM )
			shadow = VSMShadow( shadowMap, shadowCoord.xy, shadowCoord.z );
		#else
			shadow = texture2DCompare( shadowMap, shadowCoord.xy, shadowCoord.z );
		#endif
		}
		return mix( 1.0, shadow, shadowIntensity );
	}
	vec2 cubeToUV( vec3 v, float texelSizeY ) {
		vec3 absV = abs( v );
		float scaleToCube = 1.0 / max( absV.x, max( absV.y, absV.z ) );
		absV *= scaleToCube;
		v *= scaleToCube * ( 1.0 - 2.0 * texelSizeY );
		vec2 planar = v.xy;
		float almostATexel = 1.5 * texelSizeY;
		float almostOne = 1.0 - almostATexel;
		if ( absV.z >= almostOne ) {
			if ( v.z > 0.0 )
				planar.x = 4.0 - v.x;
		} else if ( absV.x >= almostOne ) {
			float signX = sign( v.x );
			planar.x = v.z * signX + 2.0 * signX;
		} else if ( absV.y >= almostOne ) {
			float signY = sign( v.y );
			planar.x = v.x + 2.0 * signY + 2.0;
			planar.y = v.z * signY - 2.0;
		}
		return vec2( 0.125, 0.25 ) * planar + vec2( 0.375, 0.75 );
	}
	float getPointShadow( sampler2D shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord, float shadowCameraNear, float shadowCameraFar ) {
		float shadow = 1.0;
		vec3 lightToPosition = shadowCoord.xyz;
		
		float lightToPositionLength = length( lightToPosition );
		if ( lightToPositionLength - shadowCameraFar <= 0.0 && lightToPositionLength - shadowCameraNear >= 0.0 ) {
			float dp = ( lightToPositionLength - shadowCameraNear ) / ( shadowCameraFar - shadowCameraNear );			dp += shadowBias;
			vec3 bd3D = normalize( lightToPosition );
			vec2 texelSize = vec2( 1.0 ) / ( shadowMapSize * vec2( 4.0, 2.0 ) );
			#if defined( SHADOWMAP_TYPE_PCF ) || defined( SHADOWMAP_TYPE_PCF_SOFT ) || defined( SHADOWMAP_TYPE_VSM )
				vec2 offset = vec2( - 1, 1 ) * shadowRadius * texelSize.y;
				shadow = (
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xyy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yyy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xyx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yyx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xxy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yxy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xxx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yxx, texelSize.y ), dp )
				) * ( 1.0 / 9.0 );
			#else
				shadow = texture2DCompare( shadowMap, cubeToUV( bd3D, texelSize.y ), dp );
			#endif
		}
		return mix( 1.0, shadow, shadowIntensity );
	}
#endif`,_g=`#if NUM_SPOT_LIGHT_COORDS > 0
	uniform mat4 spotLightMatrix[ NUM_SPOT_LIGHT_COORDS ];
	varying vec4 vSpotLightCoord[ NUM_SPOT_LIGHT_COORDS ];
#endif
#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
		uniform mat4 directionalShadowMatrix[ NUM_DIR_LIGHT_SHADOWS ];
		varying vec4 vDirectionalShadowCoord[ NUM_DIR_LIGHT_SHADOWS ];
		struct DirectionalLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform DirectionalLightShadow directionalLightShadows[ NUM_DIR_LIGHT_SHADOWS ];
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
		struct SpotLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform SpotLightShadow spotLightShadows[ NUM_SPOT_LIGHT_SHADOWS ];
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		uniform mat4 pointShadowMatrix[ NUM_POINT_LIGHT_SHADOWS ];
		varying vec4 vPointShadowCoord[ NUM_POINT_LIGHT_SHADOWS ];
		struct PointLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
			float shadowCameraNear;
			float shadowCameraFar;
		};
		uniform PointLightShadow pointLightShadows[ NUM_POINT_LIGHT_SHADOWS ];
	#endif
#endif`,vg=`#if ( defined( USE_SHADOWMAP ) && ( NUM_DIR_LIGHT_SHADOWS > 0 || NUM_POINT_LIGHT_SHADOWS > 0 ) ) || ( NUM_SPOT_LIGHT_COORDS > 0 )
	vec3 shadowWorldNormal = inverseTransformDirection( transformedNormal, viewMatrix );
	vec4 shadowWorldPosition;
#endif
#if defined( USE_SHADOWMAP )
	#if NUM_DIR_LIGHT_SHADOWS > 0
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_DIR_LIGHT_SHADOWS; i ++ ) {
			shadowWorldPosition = worldPosition + vec4( shadowWorldNormal * directionalLightShadows[ i ].shadowNormalBias, 0 );
			vDirectionalShadowCoord[ i ] = directionalShadowMatrix[ i ] * shadowWorldPosition;
		}
		#pragma unroll_loop_end
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_POINT_LIGHT_SHADOWS; i ++ ) {
			shadowWorldPosition = worldPosition + vec4( shadowWorldNormal * pointLightShadows[ i ].shadowNormalBias, 0 );
			vPointShadowCoord[ i ] = pointShadowMatrix[ i ] * shadowWorldPosition;
		}
		#pragma unroll_loop_end
	#endif
#endif
#if NUM_SPOT_LIGHT_COORDS > 0
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHT_COORDS; i ++ ) {
		shadowWorldPosition = worldPosition;
		#if ( defined( USE_SHADOWMAP ) && UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
			shadowWorldPosition.xyz += shadowWorldNormal * spotLightShadows[ i ].shadowNormalBias;
		#endif
		vSpotLightCoord[ i ] = spotLightMatrix[ i ] * shadowWorldPosition;
	}
	#pragma unroll_loop_end
#endif`,bg=`float getShadowMask() {
	float shadow = 1.0;
	#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
	DirectionalLightShadow directionalLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_DIR_LIGHT_SHADOWS; i ++ ) {
		directionalLight = directionalLightShadows[ i ];
		shadow *= receiveShadow ? getShadow( directionalShadowMap[ i ], directionalLight.shadowMapSize, directionalLight.shadowIntensity, directionalLight.shadowBias, directionalLight.shadowRadius, vDirectionalShadowCoord[ i ] ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
	SpotLightShadow spotLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHT_SHADOWS; i ++ ) {
		spotLight = spotLightShadows[ i ];
		shadow *= receiveShadow ? getShadow( spotShadowMap[ i ], spotLight.shadowMapSize, spotLight.shadowIntensity, spotLight.shadowBias, spotLight.shadowRadius, vSpotLightCoord[ i ] ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
	PointLightShadow pointLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_POINT_LIGHT_SHADOWS; i ++ ) {
		pointLight = pointLightShadows[ i ];
		shadow *= receiveShadow ? getPointShadow( pointShadowMap[ i ], pointLight.shadowMapSize, pointLight.shadowIntensity, pointLight.shadowBias, pointLight.shadowRadius, vPointShadowCoord[ i ], pointLight.shadowCameraNear, pointLight.shadowCameraFar ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#endif
	return shadow;
}`,Mg=`#ifdef USE_SKINNING
	mat4 boneMatX = getBoneMatrix( skinIndex.x );
	mat4 boneMatY = getBoneMatrix( skinIndex.y );
	mat4 boneMatZ = getBoneMatrix( skinIndex.z );
	mat4 boneMatW = getBoneMatrix( skinIndex.w );
#endif`,wg=`#ifdef USE_SKINNING
	uniform mat4 bindMatrix;
	uniform mat4 bindMatrixInverse;
	uniform highp sampler2D boneTexture;
	mat4 getBoneMatrix( const in float i ) {
		int size = textureSize( boneTexture, 0 ).x;
		int j = int( i ) * 4;
		int x = j % size;
		int y = j / size;
		vec4 v1 = texelFetch( boneTexture, ivec2( x, y ), 0 );
		vec4 v2 = texelFetch( boneTexture, ivec2( x + 1, y ), 0 );
		vec4 v3 = texelFetch( boneTexture, ivec2( x + 2, y ), 0 );
		vec4 v4 = texelFetch( boneTexture, ivec2( x + 3, y ), 0 );
		return mat4( v1, v2, v3, v4 );
	}
#endif`,Sg=`#ifdef USE_SKINNING
	vec4 skinVertex = bindMatrix * vec4( transformed, 1.0 );
	vec4 skinned = vec4( 0.0 );
	skinned += boneMatX * skinVertex * skinWeight.x;
	skinned += boneMatY * skinVertex * skinWeight.y;
	skinned += boneMatZ * skinVertex * skinWeight.z;
	skinned += boneMatW * skinVertex * skinWeight.w;
	transformed = ( bindMatrixInverse * skinned ).xyz;
#endif`,Eg=`#ifdef USE_SKINNING
	mat4 skinMatrix = mat4( 0.0 );
	skinMatrix += skinWeight.x * boneMatX;
	skinMatrix += skinWeight.y * boneMatY;
	skinMatrix += skinWeight.z * boneMatZ;
	skinMatrix += skinWeight.w * boneMatW;
	skinMatrix = bindMatrixInverse * skinMatrix * bindMatrix;
	objectNormal = vec4( skinMatrix * vec4( objectNormal, 0.0 ) ).xyz;
	#ifdef USE_TANGENT
		objectTangent = vec4( skinMatrix * vec4( objectTangent, 0.0 ) ).xyz;
	#endif
#endif`,Tg=`float specularStrength;
#ifdef USE_SPECULARMAP
	vec4 texelSpecular = texture2D( specularMap, vSpecularMapUv );
	specularStrength = texelSpecular.r;
#else
	specularStrength = 1.0;
#endif`,Ag=`#ifdef USE_SPECULARMAP
	uniform sampler2D specularMap;
#endif`,Rg=`#if defined( TONE_MAPPING )
	gl_FragColor.rgb = toneMapping( gl_FragColor.rgb );
#endif`,Cg=`#ifndef saturate
#define saturate( a ) clamp( a, 0.0, 1.0 )
#endif
uniform float toneMappingExposure;
vec3 LinearToneMapping( vec3 color ) {
	return saturate( toneMappingExposure * color );
}
vec3 ReinhardToneMapping( vec3 color ) {
	color *= toneMappingExposure;
	return saturate( color / ( vec3( 1.0 ) + color ) );
}
vec3 CineonToneMapping( vec3 color ) {
	color *= toneMappingExposure;
	color = max( vec3( 0.0 ), color - 0.004 );
	return pow( ( color * ( 6.2 * color + 0.5 ) ) / ( color * ( 6.2 * color + 1.7 ) + 0.06 ), vec3( 2.2 ) );
}
vec3 RRTAndODTFit( vec3 v ) {
	vec3 a = v * ( v + 0.0245786 ) - 0.000090537;
	vec3 b = v * ( 0.983729 * v + 0.4329510 ) + 0.238081;
	return a / b;
}
vec3 ACESFilmicToneMapping( vec3 color ) {
	const mat3 ACESInputMat = mat3(
		vec3( 0.59719, 0.07600, 0.02840 ),		vec3( 0.35458, 0.90834, 0.13383 ),
		vec3( 0.04823, 0.01566, 0.83777 )
	);
	const mat3 ACESOutputMat = mat3(
		vec3(  1.60475, -0.10208, -0.00327 ),		vec3( -0.53108,  1.10813, -0.07276 ),
		vec3( -0.07367, -0.00605,  1.07602 )
	);
	color *= toneMappingExposure / 0.6;
	color = ACESInputMat * color;
	color = RRTAndODTFit( color );
	color = ACESOutputMat * color;
	return saturate( color );
}
const mat3 LINEAR_REC2020_TO_LINEAR_SRGB = mat3(
	vec3( 1.6605, - 0.1246, - 0.0182 ),
	vec3( - 0.5876, 1.1329, - 0.1006 ),
	vec3( - 0.0728, - 0.0083, 1.1187 )
);
const mat3 LINEAR_SRGB_TO_LINEAR_REC2020 = mat3(
	vec3( 0.6274, 0.0691, 0.0164 ),
	vec3( 0.3293, 0.9195, 0.0880 ),
	vec3( 0.0433, 0.0113, 0.8956 )
);
vec3 agxDefaultContrastApprox( vec3 x ) {
	vec3 x2 = x * x;
	vec3 x4 = x2 * x2;
	return + 15.5 * x4 * x2
		- 40.14 * x4 * x
		+ 31.96 * x4
		- 6.868 * x2 * x
		+ 0.4298 * x2
		+ 0.1191 * x
		- 0.00232;
}
vec3 AgXToneMapping( vec3 color ) {
	const mat3 AgXInsetMatrix = mat3(
		vec3( 0.856627153315983, 0.137318972929847, 0.11189821299995 ),
		vec3( 0.0951212405381588, 0.761241990602591, 0.0767994186031903 ),
		vec3( 0.0482516061458583, 0.101439036467562, 0.811302368396859 )
	);
	const mat3 AgXOutsetMatrix = mat3(
		vec3( 1.1271005818144368, - 0.1413297634984383, - 0.14132976349843826 ),
		vec3( - 0.11060664309660323, 1.157823702216272, - 0.11060664309660294 ),
		vec3( - 0.016493938717834573, - 0.016493938717834257, 1.2519364065950405 )
	);
	const float AgxMinEv = - 12.47393;	const float AgxMaxEv = 4.026069;
	color *= toneMappingExposure;
	color = LINEAR_SRGB_TO_LINEAR_REC2020 * color;
	color = AgXInsetMatrix * color;
	color = max( color, 1e-10 );	color = log2( color );
	color = ( color - AgxMinEv ) / ( AgxMaxEv - AgxMinEv );
	color = clamp( color, 0.0, 1.0 );
	color = agxDefaultContrastApprox( color );
	color = AgXOutsetMatrix * color;
	color = pow( max( vec3( 0.0 ), color ), vec3( 2.2 ) );
	color = LINEAR_REC2020_TO_LINEAR_SRGB * color;
	color = clamp( color, 0.0, 1.0 );
	return color;
}
vec3 NeutralToneMapping( vec3 color ) {
	const float StartCompression = 0.8 - 0.04;
	const float Desaturation = 0.15;
	color *= toneMappingExposure;
	float x = min( color.r, min( color.g, color.b ) );
	float offset = x < 0.08 ? x - 6.25 * x * x : 0.04;
	color -= offset;
	float peak = max( color.r, max( color.g, color.b ) );
	if ( peak < StartCompression ) return color;
	float d = 1. - StartCompression;
	float newPeak = 1. - d * d / ( peak + d - StartCompression );
	color *= newPeak / peak;
	float g = 1. - 1. / ( Desaturation * ( peak - newPeak ) + 1. );
	return mix( color, vec3( newPeak ), g );
}
vec3 CustomToneMapping( vec3 color ) { return color; }`,Ig=`#ifdef USE_TRANSMISSION
	material.transmission = transmission;
	material.transmissionAlpha = 1.0;
	material.thickness = thickness;
	material.attenuationDistance = attenuationDistance;
	material.attenuationColor = attenuationColor;
	#ifdef USE_TRANSMISSIONMAP
		material.transmission *= texture2D( transmissionMap, vTransmissionMapUv ).r;
	#endif
	#ifdef USE_THICKNESSMAP
		material.thickness *= texture2D( thicknessMap, vThicknessMapUv ).g;
	#endif
	vec3 pos = vWorldPosition;
	vec3 v = normalize( cameraPosition - pos );
	vec3 n = inverseTransformDirection( normal, viewMatrix );
	vec4 transmitted = getIBLVolumeRefraction(
		n, v, material.roughness, material.diffuseColor, material.specularColor, material.specularF90,
		pos, modelMatrix, viewMatrix, projectionMatrix, material.dispersion, material.ior, material.thickness,
		material.attenuationColor, material.attenuationDistance );
	material.transmissionAlpha = mix( material.transmissionAlpha, transmitted.a, material.transmission );
	totalDiffuse = mix( totalDiffuse, transmitted.rgb, material.transmission );
#endif`,Pg=`#ifdef USE_TRANSMISSION
	uniform float transmission;
	uniform float thickness;
	uniform float attenuationDistance;
	uniform vec3 attenuationColor;
	#ifdef USE_TRANSMISSIONMAP
		uniform sampler2D transmissionMap;
	#endif
	#ifdef USE_THICKNESSMAP
		uniform sampler2D thicknessMap;
	#endif
	uniform vec2 transmissionSamplerSize;
	uniform sampler2D transmissionSamplerMap;
	uniform mat4 modelMatrix;
	uniform mat4 projectionMatrix;
	varying vec3 vWorldPosition;
	float w0( float a ) {
		return ( 1.0 / 6.0 ) * ( a * ( a * ( - a + 3.0 ) - 3.0 ) + 1.0 );
	}
	float w1( float a ) {
		return ( 1.0 / 6.0 ) * ( a *  a * ( 3.0 * a - 6.0 ) + 4.0 );
	}
	float w2( float a ){
		return ( 1.0 / 6.0 ) * ( a * ( a * ( - 3.0 * a + 3.0 ) + 3.0 ) + 1.0 );
	}
	float w3( float a ) {
		return ( 1.0 / 6.0 ) * ( a * a * a );
	}
	float g0( float a ) {
		return w0( a ) + w1( a );
	}
	float g1( float a ) {
		return w2( a ) + w3( a );
	}
	float h0( float a ) {
		return - 1.0 + w1( a ) / ( w0( a ) + w1( a ) );
	}
	float h1( float a ) {
		return 1.0 + w3( a ) / ( w2( a ) + w3( a ) );
	}
	vec4 bicubic( sampler2D tex, vec2 uv, vec4 texelSize, float lod ) {
		uv = uv * texelSize.zw + 0.5;
		vec2 iuv = floor( uv );
		vec2 fuv = fract( uv );
		float g0x = g0( fuv.x );
		float g1x = g1( fuv.x );
		float h0x = h0( fuv.x );
		float h1x = h1( fuv.x );
		float h0y = h0( fuv.y );
		float h1y = h1( fuv.y );
		vec2 p0 = ( vec2( iuv.x + h0x, iuv.y + h0y ) - 0.5 ) * texelSize.xy;
		vec2 p1 = ( vec2( iuv.x + h1x, iuv.y + h0y ) - 0.5 ) * texelSize.xy;
		vec2 p2 = ( vec2( iuv.x + h0x, iuv.y + h1y ) - 0.5 ) * texelSize.xy;
		vec2 p3 = ( vec2( iuv.x + h1x, iuv.y + h1y ) - 0.5 ) * texelSize.xy;
		return g0( fuv.y ) * ( g0x * textureLod( tex, p0, lod ) + g1x * textureLod( tex, p1, lod ) ) +
			g1( fuv.y ) * ( g0x * textureLod( tex, p2, lod ) + g1x * textureLod( tex, p3, lod ) );
	}
	vec4 textureBicubic( sampler2D sampler, vec2 uv, float lod ) {
		vec2 fLodSize = vec2( textureSize( sampler, int( lod ) ) );
		vec2 cLodSize = vec2( textureSize( sampler, int( lod + 1.0 ) ) );
		vec2 fLodSizeInv = 1.0 / fLodSize;
		vec2 cLodSizeInv = 1.0 / cLodSize;
		vec4 fSample = bicubic( sampler, uv, vec4( fLodSizeInv, fLodSize ), floor( lod ) );
		vec4 cSample = bicubic( sampler, uv, vec4( cLodSizeInv, cLodSize ), ceil( lod ) );
		return mix( fSample, cSample, fract( lod ) );
	}
	vec3 getVolumeTransmissionRay( const in vec3 n, const in vec3 v, const in float thickness, const in float ior, const in mat4 modelMatrix ) {
		vec3 refractionVector = refract( - v, normalize( n ), 1.0 / ior );
		vec3 modelScale;
		modelScale.x = length( vec3( modelMatrix[ 0 ].xyz ) );
		modelScale.y = length( vec3( modelMatrix[ 1 ].xyz ) );
		modelScale.z = length( vec3( modelMatrix[ 2 ].xyz ) );
		return normalize( refractionVector ) * thickness * modelScale;
	}
	float applyIorToRoughness( const in float roughness, const in float ior ) {
		return roughness * clamp( ior * 2.0 - 2.0, 0.0, 1.0 );
	}
	vec4 getTransmissionSample( const in vec2 fragCoord, const in float roughness, const in float ior ) {
		float lod = log2( transmissionSamplerSize.x ) * applyIorToRoughness( roughness, ior );
		return textureBicubic( transmissionSamplerMap, fragCoord.xy, lod );
	}
	vec3 volumeAttenuation( const in float transmissionDistance, const in vec3 attenuationColor, const in float attenuationDistance ) {
		if ( isinf( attenuationDistance ) ) {
			return vec3( 1.0 );
		} else {
			vec3 attenuationCoefficient = -log( attenuationColor ) / attenuationDistance;
			vec3 transmittance = exp( - attenuationCoefficient * transmissionDistance );			return transmittance;
		}
	}
	vec4 getIBLVolumeRefraction( const in vec3 n, const in vec3 v, const in float roughness, const in vec3 diffuseColor,
		const in vec3 specularColor, const in float specularF90, const in vec3 position, const in mat4 modelMatrix,
		const in mat4 viewMatrix, const in mat4 projMatrix, const in float dispersion, const in float ior, const in float thickness,
		const in vec3 attenuationColor, const in float attenuationDistance ) {
		vec4 transmittedLight;
		vec3 transmittance;
		#ifdef USE_DISPERSION
			float halfSpread = ( ior - 1.0 ) * 0.025 * dispersion;
			vec3 iors = vec3( ior - halfSpread, ior, ior + halfSpread );
			for ( int i = 0; i < 3; i ++ ) {
				vec3 transmissionRay = getVolumeTransmissionRay( n, v, thickness, iors[ i ], modelMatrix );
				vec3 refractedRayExit = position + transmissionRay;
		
				vec4 ndcPos = projMatrix * viewMatrix * vec4( refractedRayExit, 1.0 );
				vec2 refractionCoords = ndcPos.xy / ndcPos.w;
				refractionCoords += 1.0;
				refractionCoords /= 2.0;
		
				vec4 transmissionSample = getTransmissionSample( refractionCoords, roughness, iors[ i ] );
				transmittedLight[ i ] = transmissionSample[ i ];
				transmittedLight.a += transmissionSample.a;
				transmittance[ i ] = diffuseColor[ i ] * volumeAttenuation( length( transmissionRay ), attenuationColor, attenuationDistance )[ i ];
			}
			transmittedLight.a /= 3.0;
		
		#else
		
			vec3 transmissionRay = getVolumeTransmissionRay( n, v, thickness, ior, modelMatrix );
			vec3 refractedRayExit = position + transmissionRay;
			vec4 ndcPos = projMatrix * viewMatrix * vec4( refractedRayExit, 1.0 );
			vec2 refractionCoords = ndcPos.xy / ndcPos.w;
			refractionCoords += 1.0;
			refractionCoords /= 2.0;
			transmittedLight = getTransmissionSample( refractionCoords, roughness, ior );
			transmittance = diffuseColor * volumeAttenuation( length( transmissionRay ), attenuationColor, attenuationDistance );
		
		#endif
		vec3 attenuatedColor = transmittance * transmittedLight.rgb;
		vec3 F = EnvironmentBRDF( n, v, specularColor, specularF90, roughness );
		float transmittanceFactor = ( transmittance.r + transmittance.g + transmittance.b ) / 3.0;
		return vec4( ( 1.0 - F ) * attenuatedColor, 1.0 - ( 1.0 - transmittedLight.a ) * transmittanceFactor );
	}
#endif`,Lg=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	varying vec2 vUv;
#endif
#ifdef USE_MAP
	varying vec2 vMapUv;
#endif
#ifdef USE_ALPHAMAP
	varying vec2 vAlphaMapUv;
#endif
#ifdef USE_LIGHTMAP
	varying vec2 vLightMapUv;
#endif
#ifdef USE_AOMAP
	varying vec2 vAoMapUv;
#endif
#ifdef USE_BUMPMAP
	varying vec2 vBumpMapUv;
#endif
#ifdef USE_NORMALMAP
	varying vec2 vNormalMapUv;
#endif
#ifdef USE_EMISSIVEMAP
	varying vec2 vEmissiveMapUv;
#endif
#ifdef USE_METALNESSMAP
	varying vec2 vMetalnessMapUv;
#endif
#ifdef USE_ROUGHNESSMAP
	varying vec2 vRoughnessMapUv;
#endif
#ifdef USE_ANISOTROPYMAP
	varying vec2 vAnisotropyMapUv;
#endif
#ifdef USE_CLEARCOATMAP
	varying vec2 vClearcoatMapUv;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	varying vec2 vClearcoatNormalMapUv;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	varying vec2 vClearcoatRoughnessMapUv;
#endif
#ifdef USE_IRIDESCENCEMAP
	varying vec2 vIridescenceMapUv;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	varying vec2 vIridescenceThicknessMapUv;
#endif
#ifdef USE_SHEEN_COLORMAP
	varying vec2 vSheenColorMapUv;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	varying vec2 vSheenRoughnessMapUv;
#endif
#ifdef USE_SPECULARMAP
	varying vec2 vSpecularMapUv;
#endif
#ifdef USE_SPECULAR_COLORMAP
	varying vec2 vSpecularColorMapUv;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	varying vec2 vSpecularIntensityMapUv;
#endif
#ifdef USE_TRANSMISSIONMAP
	uniform mat3 transmissionMapTransform;
	varying vec2 vTransmissionMapUv;
#endif
#ifdef USE_THICKNESSMAP
	uniform mat3 thicknessMapTransform;
	varying vec2 vThicknessMapUv;
#endif`,Dg=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	varying vec2 vUv;
#endif
#ifdef USE_MAP
	uniform mat3 mapTransform;
	varying vec2 vMapUv;
#endif
#ifdef USE_ALPHAMAP
	uniform mat3 alphaMapTransform;
	varying vec2 vAlphaMapUv;
#endif
#ifdef USE_LIGHTMAP
	uniform mat3 lightMapTransform;
	varying vec2 vLightMapUv;
#endif
#ifdef USE_AOMAP
	uniform mat3 aoMapTransform;
	varying vec2 vAoMapUv;
#endif
#ifdef USE_BUMPMAP
	uniform mat3 bumpMapTransform;
	varying vec2 vBumpMapUv;
#endif
#ifdef USE_NORMALMAP
	uniform mat3 normalMapTransform;
	varying vec2 vNormalMapUv;
#endif
#ifdef USE_DISPLACEMENTMAP
	uniform mat3 displacementMapTransform;
	varying vec2 vDisplacementMapUv;
#endif
#ifdef USE_EMISSIVEMAP
	uniform mat3 emissiveMapTransform;
	varying vec2 vEmissiveMapUv;
#endif
#ifdef USE_METALNESSMAP
	uniform mat3 metalnessMapTransform;
	varying vec2 vMetalnessMapUv;
#endif
#ifdef USE_ROUGHNESSMAP
	uniform mat3 roughnessMapTransform;
	varying vec2 vRoughnessMapUv;
#endif
#ifdef USE_ANISOTROPYMAP
	uniform mat3 anisotropyMapTransform;
	varying vec2 vAnisotropyMapUv;
#endif
#ifdef USE_CLEARCOATMAP
	uniform mat3 clearcoatMapTransform;
	varying vec2 vClearcoatMapUv;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	uniform mat3 clearcoatNormalMapTransform;
	varying vec2 vClearcoatNormalMapUv;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	uniform mat3 clearcoatRoughnessMapTransform;
	varying vec2 vClearcoatRoughnessMapUv;
#endif
#ifdef USE_SHEEN_COLORMAP
	uniform mat3 sheenColorMapTransform;
	varying vec2 vSheenColorMapUv;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	uniform mat3 sheenRoughnessMapTransform;
	varying vec2 vSheenRoughnessMapUv;
#endif
#ifdef USE_IRIDESCENCEMAP
	uniform mat3 iridescenceMapTransform;
	varying vec2 vIridescenceMapUv;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	uniform mat3 iridescenceThicknessMapTransform;
	varying vec2 vIridescenceThicknessMapUv;
#endif
#ifdef USE_SPECULARMAP
	uniform mat3 specularMapTransform;
	varying vec2 vSpecularMapUv;
#endif
#ifdef USE_SPECULAR_COLORMAP
	uniform mat3 specularColorMapTransform;
	varying vec2 vSpecularColorMapUv;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	uniform mat3 specularIntensityMapTransform;
	varying vec2 vSpecularIntensityMapUv;
#endif
#ifdef USE_TRANSMISSIONMAP
	uniform mat3 transmissionMapTransform;
	varying vec2 vTransmissionMapUv;
#endif
#ifdef USE_THICKNESSMAP
	uniform mat3 thicknessMapTransform;
	varying vec2 vThicknessMapUv;
#endif`,Ug=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	vUv = vec3( uv, 1 ).xy;
#endif
#ifdef USE_MAP
	vMapUv = ( mapTransform * vec3( MAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ALPHAMAP
	vAlphaMapUv = ( alphaMapTransform * vec3( ALPHAMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_LIGHTMAP
	vLightMapUv = ( lightMapTransform * vec3( LIGHTMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_AOMAP
	vAoMapUv = ( aoMapTransform * vec3( AOMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_BUMPMAP
	vBumpMapUv = ( bumpMapTransform * vec3( BUMPMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_NORMALMAP
	vNormalMapUv = ( normalMapTransform * vec3( NORMALMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_DISPLACEMENTMAP
	vDisplacementMapUv = ( displacementMapTransform * vec3( DISPLACEMENTMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_EMISSIVEMAP
	vEmissiveMapUv = ( emissiveMapTransform * vec3( EMISSIVEMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_METALNESSMAP
	vMetalnessMapUv = ( metalnessMapTransform * vec3( METALNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ROUGHNESSMAP
	vRoughnessMapUv = ( roughnessMapTransform * vec3( ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ANISOTROPYMAP
	vAnisotropyMapUv = ( anisotropyMapTransform * vec3( ANISOTROPYMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOATMAP
	vClearcoatMapUv = ( clearcoatMapTransform * vec3( CLEARCOATMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	vClearcoatNormalMapUv = ( clearcoatNormalMapTransform * vec3( CLEARCOAT_NORMALMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	vClearcoatRoughnessMapUv = ( clearcoatRoughnessMapTransform * vec3( CLEARCOAT_ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_IRIDESCENCEMAP
	vIridescenceMapUv = ( iridescenceMapTransform * vec3( IRIDESCENCEMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	vIridescenceThicknessMapUv = ( iridescenceThicknessMapTransform * vec3( IRIDESCENCE_THICKNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SHEEN_COLORMAP
	vSheenColorMapUv = ( sheenColorMapTransform * vec3( SHEEN_COLORMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	vSheenRoughnessMapUv = ( sheenRoughnessMapTransform * vec3( SHEEN_ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULARMAP
	vSpecularMapUv = ( specularMapTransform * vec3( SPECULARMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULAR_COLORMAP
	vSpecularColorMapUv = ( specularColorMapTransform * vec3( SPECULAR_COLORMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	vSpecularIntensityMapUv = ( specularIntensityMapTransform * vec3( SPECULAR_INTENSITYMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_TRANSMISSIONMAP
	vTransmissionMapUv = ( transmissionMapTransform * vec3( TRANSMISSIONMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_THICKNESSMAP
	vThicknessMapUv = ( thicknessMapTransform * vec3( THICKNESSMAP_UV, 1 ) ).xy;
#endif`,Ng=`#if defined( USE_ENVMAP ) || defined( DISTANCE ) || defined ( USE_SHADOWMAP ) || defined ( USE_TRANSMISSION ) || NUM_SPOT_LIGHT_COORDS > 0
	vec4 worldPosition = vec4( transformed, 1.0 );
	#ifdef USE_BATCHING
		worldPosition = batchingMatrix * worldPosition;
	#endif
	#ifdef USE_INSTANCING
		worldPosition = instanceMatrix * worldPosition;
	#endif
	worldPosition = modelMatrix * worldPosition;
#endif`,zg=`varying vec2 vUv;
uniform mat3 uvTransform;
void main() {
	vUv = ( uvTransform * vec3( uv, 1 ) ).xy;
	gl_Position = vec4( position.xy, 1.0, 1.0 );
}`,kg=`uniform sampler2D t2D;
uniform float backgroundIntensity;
varying vec2 vUv;
void main() {
	vec4 texColor = texture2D( t2D, vUv );
	#ifdef DECODE_VIDEO_TEXTURE
		texColor = vec4( mix( pow( texColor.rgb * 0.9478672986 + vec3( 0.0521327014 ), vec3( 2.4 ) ), texColor.rgb * 0.0773993808, vec3( lessThanEqual( texColor.rgb, vec3( 0.04045 ) ) ) ), texColor.w );
	#endif
	texColor.rgb *= backgroundIntensity;
	gl_FragColor = texColor;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,Fg=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
	gl_Position.z = gl_Position.w;
}`,Og=`#ifdef ENVMAP_TYPE_CUBE
	uniform samplerCube envMap;
#elif defined( ENVMAP_TYPE_CUBE_UV )
	uniform sampler2D envMap;
#endif
uniform float flipEnvMap;
uniform float backgroundBlurriness;
uniform float backgroundIntensity;
uniform mat3 backgroundRotation;
varying vec3 vWorldDirection;
#include <cube_uv_reflection_fragment>
void main() {
	#ifdef ENVMAP_TYPE_CUBE
		vec4 texColor = textureCube( envMap, backgroundRotation * vec3( flipEnvMap * vWorldDirection.x, vWorldDirection.yz ) );
	#elif defined( ENVMAP_TYPE_CUBE_UV )
		vec4 texColor = textureCubeUV( envMap, backgroundRotation * vWorldDirection, backgroundBlurriness );
	#else
		vec4 texColor = vec4( 0.0, 0.0, 0.0, 1.0 );
	#endif
	texColor.rgb *= backgroundIntensity;
	gl_FragColor = texColor;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,Bg=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
	gl_Position.z = gl_Position.w;
}`,Hg=`uniform samplerCube tCube;
uniform float tFlip;
uniform float opacity;
varying vec3 vWorldDirection;
void main() {
	vec4 texColor = textureCube( tCube, vec3( tFlip * vWorldDirection.x, vWorldDirection.yz ) );
	gl_FragColor = texColor;
	gl_FragColor.a *= opacity;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,Vg=`#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
varying vec2 vHighPrecisionZW;
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <skinbase_vertex>
	#include <morphinstance_vertex>
	#ifdef USE_DISPLACEMENTMAP
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vHighPrecisionZW = gl_Position.zw;
}`,Gg=`#if DEPTH_PACKING == 3200
	uniform float opacity;
#endif
#include <common>
#include <packing>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
varying vec2 vHighPrecisionZW;
void main() {
	vec4 diffuseColor = vec4( 1.0 );
	#include <clipping_planes_fragment>
	#if DEPTH_PACKING == 3200
		diffuseColor.a = opacity;
	#endif
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <logdepthbuf_fragment>
	float fragCoordZ = 0.5 * vHighPrecisionZW[0] / vHighPrecisionZW[1] + 0.5;
	#if DEPTH_PACKING == 3200
		gl_FragColor = vec4( vec3( 1.0 - fragCoordZ ), opacity );
	#elif DEPTH_PACKING == 3201
		gl_FragColor = packDepthToRGBA( fragCoordZ );
	#elif DEPTH_PACKING == 3202
		gl_FragColor = vec4( packDepthToRGB( fragCoordZ ), 1.0 );
	#elif DEPTH_PACKING == 3203
		gl_FragColor = vec4( packDepthToRG( fragCoordZ ), 0.0, 1.0 );
	#endif
}`,Wg=`#define DISTANCE
varying vec3 vWorldPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <skinbase_vertex>
	#include <morphinstance_vertex>
	#ifdef USE_DISPLACEMENTMAP
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <worldpos_vertex>
	#include <clipping_planes_vertex>
	vWorldPosition = worldPosition.xyz;
}`,Xg=`#define DISTANCE
uniform vec3 referencePosition;
uniform float nearDistance;
uniform float farDistance;
varying vec3 vWorldPosition;
#include <common>
#include <packing>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <clipping_planes_pars_fragment>
void main () {
	vec4 diffuseColor = vec4( 1.0 );
	#include <clipping_planes_fragment>
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	float dist = length( vWorldPosition - referencePosition );
	dist = ( dist - nearDistance ) / ( farDistance - nearDistance );
	dist = saturate( dist );
	gl_FragColor = packDepthToRGBA( dist );
}`,qg=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
}`,Yg=`uniform sampler2D tEquirect;
varying vec3 vWorldDirection;
#include <common>
void main() {
	vec3 direction = normalize( vWorldDirection );
	vec2 sampleUV = equirectUv( direction );
	gl_FragColor = texture2D( tEquirect, sampleUV );
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,$g=`uniform float scale;
attribute float lineDistance;
varying float vLineDistance;
#include <common>
#include <uv_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	vLineDistance = scale * lineDistance;
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
}`,Zg=`uniform vec3 diffuse;
uniform float opacity;
uniform float dashSize;
uniform float totalSize;
varying float vLineDistance;
#include <common>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	if ( mod( vLineDistance, totalSize ) > dashSize ) {
		discard;
	}
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
}`,Jg=`#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#if defined ( USE_ENVMAP ) || defined ( USE_SKINNING )
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinbase_vertex>
		#include <skinnormal_vertex>
		#include <defaultnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <fog_vertex>
}`,Kg=`uniform vec3 diffuse;
uniform float opacity;
#ifndef FLAT_SHADED
	varying vec3 vNormal;
#endif
#include <common>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	#ifdef USE_LIGHTMAP
		vec4 lightMapTexel = texture2D( lightMap, vLightMapUv );
		reflectedLight.indirectDiffuse += lightMapTexel.rgb * lightMapIntensity * RECIPROCAL_PI;
	#else
		reflectedLight.indirectDiffuse += vec3( 1.0 );
	#endif
	#include <aomap_fragment>
	reflectedLight.indirectDiffuse *= diffuseColor.rgb;
	vec3 outgoingLight = reflectedLight.indirectDiffuse;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,jg=`#define LAMBERT
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,Qg=`#define LAMBERT
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_lambert_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_lambert_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + totalEmissiveRadiance;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,tx=`#define MATCAP
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <color_pars_vertex>
#include <displacementmap_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
	vViewPosition = - mvPosition.xyz;
}`,ex=`#define MATCAP
uniform vec3 diffuse;
uniform float opacity;
uniform sampler2D matcap;
varying vec3 vViewPosition;
#include <common>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <normal_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	vec3 viewDir = normalize( vViewPosition );
	vec3 x = normalize( vec3( viewDir.z, 0.0, - viewDir.x ) );
	vec3 y = cross( viewDir, x );
	vec2 uv = vec2( dot( x, normal ), dot( y, normal ) ) * 0.495 + 0.5;
	#ifdef USE_MATCAP
		vec4 matcapColor = texture2D( matcap, uv );
	#else
		vec4 matcapColor = vec4( vec3( mix( 0.2, 0.8, uv.y ) ), 1.0 );
	#endif
	vec3 outgoingLight = diffuseColor.rgb * matcapColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,nx=`#define NORMAL
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	varying vec3 vViewPosition;
#endif
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	vViewPosition = - mvPosition.xyz;
#endif
}`,ix=`#define NORMAL
uniform float opacity;
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	varying vec3 vViewPosition;
#endif
#include <packing>
#include <uv_pars_fragment>
#include <normal_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( 0.0, 0.0, 0.0, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	gl_FragColor = vec4( packNormalToRGB( normal ), diffuseColor.a );
	#ifdef OPAQUE
		gl_FragColor.a = 1.0;
	#endif
}`,sx=`#define PHONG
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,rx=`#define PHONG
uniform vec3 diffuse;
uniform vec3 emissive;
uniform vec3 specular;
uniform float shininess;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_phong_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_phong_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + reflectedLight.directSpecular + reflectedLight.indirectSpecular + totalEmissiveRadiance;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,ox=`#define STANDARD
varying vec3 vViewPosition;
#ifdef USE_TRANSMISSION
	varying vec3 vWorldPosition;
#endif
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
#ifdef USE_TRANSMISSION
	vWorldPosition = worldPosition.xyz;
#endif
}`,ax=`#define STANDARD
#ifdef PHYSICAL
	#define IOR
	#define USE_SPECULAR
#endif
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float roughness;
uniform float metalness;
uniform float opacity;
#ifdef IOR
	uniform float ior;
#endif
#ifdef USE_SPECULAR
	uniform float specularIntensity;
	uniform vec3 specularColor;
	#ifdef USE_SPECULAR_COLORMAP
		uniform sampler2D specularColorMap;
	#endif
	#ifdef USE_SPECULAR_INTENSITYMAP
		uniform sampler2D specularIntensityMap;
	#endif
#endif
#ifdef USE_CLEARCOAT
	uniform float clearcoat;
	uniform float clearcoatRoughness;
#endif
#ifdef USE_DISPERSION
	uniform float dispersion;
#endif
#ifdef USE_IRIDESCENCE
	uniform float iridescence;
	uniform float iridescenceIOR;
	uniform float iridescenceThicknessMinimum;
	uniform float iridescenceThicknessMaximum;
#endif
#ifdef USE_SHEEN
	uniform vec3 sheenColor;
	uniform float sheenRoughness;
	#ifdef USE_SHEEN_COLORMAP
		uniform sampler2D sheenColorMap;
	#endif
	#ifdef USE_SHEEN_ROUGHNESSMAP
		uniform sampler2D sheenRoughnessMap;
	#endif
#endif
#ifdef USE_ANISOTROPY
	uniform vec2 anisotropyVector;
	#ifdef USE_ANISOTROPYMAP
		uniform sampler2D anisotropyMap;
	#endif
#endif
varying vec3 vViewPosition;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <iridescence_fragment>
#include <cube_uv_reflection_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_physical_pars_fragment>
#include <fog_pars_fragment>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_physical_pars_fragment>
#include <transmission_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <clearcoat_pars_fragment>
#include <iridescence_pars_fragment>
#include <roughnessmap_pars_fragment>
#include <metalnessmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <roughnessmap_fragment>
	#include <metalnessmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <clearcoat_normal_fragment_begin>
	#include <clearcoat_normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_physical_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 totalDiffuse = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse;
	vec3 totalSpecular = reflectedLight.directSpecular + reflectedLight.indirectSpecular;
	#include <transmission_fragment>
	vec3 outgoingLight = totalDiffuse + totalSpecular + totalEmissiveRadiance;
	#ifdef USE_SHEEN
		float sheenEnergyComp = 1.0 - 0.157 * max3( material.sheenColor );
		outgoingLight = outgoingLight * sheenEnergyComp + sheenSpecularDirect + sheenSpecularIndirect;
	#endif
	#ifdef USE_CLEARCOAT
		float dotNVcc = saturate( dot( geometryClearcoatNormal, geometryViewDir ) );
		vec3 Fcc = F_Schlick( material.clearcoatF0, material.clearcoatF90, dotNVcc );
		outgoingLight = outgoingLight * ( 1.0 - material.clearcoat * Fcc ) + ( clearcoatSpecularDirect + clearcoatSpecularIndirect ) * material.clearcoat;
	#endif
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,lx=`#define TOON
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,cx=`#define TOON
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <gradientmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_toon_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_toon_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + totalEmissiveRadiance;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,hx=`uniform float size;
uniform float scale;
#include <common>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
#ifdef USE_POINTS_UV
	varying vec2 vUv;
	uniform mat3 uvTransform;
#endif
void main() {
	#ifdef USE_POINTS_UV
		vUv = ( uvTransform * vec3( uv, 1 ) ).xy;
	#endif
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <project_vertex>
	gl_PointSize = size;
	#ifdef USE_SIZEATTENUATION
		bool isPerspective = isPerspectiveMatrix( projectionMatrix );
		if ( isPerspective ) gl_PointSize *= ( scale / - mvPosition.z );
	#endif
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <worldpos_vertex>
	#include <fog_vertex>
}`,ux=`uniform vec3 diffuse;
uniform float opacity;
#include <common>
#include <color_pars_fragment>
#include <map_particle_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_particle_fragment>
	#include <color_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
}`,dx=`#include <common>
#include <batching_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <shadowmap_pars_vertex>
void main() {
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,fx=`uniform vec3 color;
uniform float opacity;
#include <common>
#include <packing>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <logdepthbuf_pars_fragment>
#include <shadowmap_pars_fragment>
#include <shadowmask_pars_fragment>
void main() {
	#include <logdepthbuf_fragment>
	gl_FragColor = vec4( color, opacity * ( 1.0 - getShadowMask() ) );
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
}`,px=`uniform float rotation;
uniform vec2 center;
#include <common>
#include <uv_pars_vertex>
#include <fog_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	vec4 mvPosition = modelViewMatrix[ 3 ];
	vec2 scale = vec2( length( modelMatrix[ 0 ].xyz ), length( modelMatrix[ 1 ].xyz ) );
	#ifndef USE_SIZEATTENUATION
		bool isPerspective = isPerspectiveMatrix( projectionMatrix );
		if ( isPerspective ) scale *= - mvPosition.z;
	#endif
	vec2 alignedPosition = ( position.xy - ( center - vec2( 0.5 ) ) ) * scale;
	vec2 rotatedPosition;
	rotatedPosition.x = cos( rotation ) * alignedPosition.x - sin( rotation ) * alignedPosition.y;
	rotatedPosition.y = sin( rotation ) * alignedPosition.x + cos( rotation ) * alignedPosition.y;
	mvPosition.xy += rotatedPosition;
	gl_Position = projectionMatrix * mvPosition;
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
}`,mx=`uniform vec3 diffuse;
uniform float opacity;
#include <common>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
}`,fe={alphahash_fragment:km,alphahash_pars_fragment:Fm,alphamap_fragment:Om,alphamap_pars_fragment:Bm,alphatest_fragment:Hm,alphatest_pars_fragment:Vm,aomap_fragment:Gm,aomap_pars_fragment:Wm,batching_pars_vertex:Xm,batching_vertex:qm,begin_vertex:Ym,beginnormal_vertex:$m,bsdfs:Zm,iridescence_fragment:Jm,bumpmap_pars_fragment:Km,clipping_planes_fragment:jm,clipping_planes_pars_fragment:Qm,clipping_planes_pars_vertex:t0,clipping_planes_vertex:e0,color_fragment:n0,color_pars_fragment:i0,color_pars_vertex:s0,color_vertex:r0,common:o0,cube_uv_reflection_fragment:a0,defaultnormal_vertex:l0,displacementmap_pars_vertex:c0,displacementmap_vertex:h0,emissivemap_fragment:u0,emissivemap_pars_fragment:d0,colorspace_fragment:f0,colorspace_pars_fragment:p0,envmap_fragment:m0,envmap_common_pars_fragment:g0,envmap_pars_fragment:x0,envmap_pars_vertex:y0,envmap_physical_pars_fragment:C0,envmap_vertex:_0,fog_vertex:v0,fog_pars_vertex:b0,fog_fragment:M0,fog_pars_fragment:w0,gradientmap_pars_fragment:S0,lightmap_pars_fragment:E0,lights_lambert_fragment:T0,lights_lambert_pars_fragment:A0,lights_pars_begin:R0,lights_toon_fragment:I0,lights_toon_pars_fragment:P0,lights_phong_fragment:L0,lights_phong_pars_fragment:D0,lights_physical_fragment:U0,lights_physical_pars_fragment:N0,lights_fragment_begin:z0,lights_fragment_maps:k0,lights_fragment_end:F0,logdepthbuf_fragment:O0,logdepthbuf_pars_fragment:B0,logdepthbuf_pars_vertex:H0,logdepthbuf_vertex:V0,map_fragment:G0,map_pars_fragment:W0,map_particle_fragment:X0,map_particle_pars_fragment:q0,metalnessmap_fragment:Y0,metalnessmap_pars_fragment:$0,morphinstance_vertex:Z0,morphcolor_vertex:J0,morphnormal_vertex:K0,morphtarget_pars_vertex:j0,morphtarget_vertex:Q0,normal_fragment_begin:tg,normal_fragment_maps:eg,normal_pars_fragment:ng,normal_pars_vertex:ig,normal_vertex:sg,normalmap_pars_fragment:rg,clearcoat_normal_fragment_begin:og,clearcoat_normal_fragment_maps:ag,clearcoat_pars_fragment:lg,iridescence_pars_fragment:cg,opaque_fragment:hg,packing:ug,premultiplied_alpha_fragment:dg,project_vertex:fg,dithering_fragment:pg,dithering_pars_fragment:mg,roughnessmap_fragment:gg,roughnessmap_pars_fragment:xg,shadowmap_pars_fragment:yg,shadowmap_pars_vertex:_g,shadowmap_vertex:vg,shadowmask_pars_fragment:bg,skinbase_vertex:Mg,skinning_pars_vertex:wg,skinning_vertex:Sg,skinnormal_vertex:Eg,specularmap_fragment:Tg,specularmap_pars_fragment:Ag,tonemapping_fragment:Rg,tonemapping_pars_fragment:Cg,transmission_fragment:Ig,transmission_pars_fragment:Pg,uv_pars_fragment:Lg,uv_pars_vertex:Dg,uv_vertex:Ug,worldpos_vertex:Ng,background_vert:zg,background_frag:kg,backgroundCube_vert:Fg,backgroundCube_frag:Og,cube_vert:Bg,cube_frag:Hg,depth_vert:Vg,depth_frag:Gg,distanceRGBA_vert:Wg,distanceRGBA_frag:Xg,equirect_vert:qg,equirect_frag:Yg,linedashed_vert:$g,linedashed_frag:Zg,meshbasic_vert:Jg,meshbasic_frag:Kg,meshlambert_vert:jg,meshlambert_frag:Qg,meshmatcap_vert:tx,meshmatcap_frag:ex,meshnormal_vert:nx,meshnormal_frag:ix,meshphong_vert:sx,meshphong_frag:rx,meshphysical_vert:ox,meshphysical_frag:ax,meshtoon_vert:lx,meshtoon_frag:cx,points_vert:hx,points_frag:ux,shadow_vert:dx,shadow_frag:fx,sprite_vert:px,sprite_frag:mx},vt={common:{diffuse:{value:new $t(16777215)},opacity:{value:1},map:{value:null},mapTransform:{value:new ue},alphaMap:{value:null},alphaMapTransform:{value:new ue},alphaTest:{value:0}},specularmap:{specularMap:{value:null},specularMapTransform:{value:new ue}},envmap:{envMap:{value:null},envMapRotation:{value:new ue},flipEnvMap:{value:-1},reflectivity:{value:1},ior:{value:1.5},refractionRatio:{value:.98}},aomap:{aoMap:{value:null},aoMapIntensity:{value:1},aoMapTransform:{value:new ue}},lightmap:{lightMap:{value:null},lightMapIntensity:{value:1},lightMapTransform:{value:new ue}},bumpmap:{bumpMap:{value:null},bumpMapTransform:{value:new ue},bumpScale:{value:1}},normalmap:{normalMap:{value:null},normalMapTransform:{value:new ue},normalScale:{value:new Q(1,1)}},displacementmap:{displacementMap:{value:null},displacementMapTransform:{value:new ue},displacementScale:{value:1},displacementBias:{value:0}},emissivemap:{emissiveMap:{value:null},emissiveMapTransform:{value:new ue}},metalnessmap:{metalnessMap:{value:null},metalnessMapTransform:{value:new ue}},roughnessmap:{roughnessMap:{value:null},roughnessMapTransform:{value:new ue}},gradientmap:{gradientMap:{value:null}},fog:{fogDensity:{value:25e-5},fogNear:{value:1},fogFar:{value:2e3},fogColor:{value:new $t(16777215)}},lights:{ambientLightColor:{value:[]},lightProbe:{value:[]},directionalLights:{value:[],properties:{direction:{},color:{}}},directionalLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},directionalShadowMap:{value:[]},directionalShadowMatrix:{value:[]},spotLights:{value:[],properties:{color:{},position:{},direction:{},distance:{},coneCos:{},penumbraCos:{},decay:{}}},spotLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},spotLightMap:{value:[]},spotShadowMap:{value:[]},spotLightMatrix:{value:[]},pointLights:{value:[],properties:{color:{},position:{},decay:{},distance:{}}},pointLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{},shadowCameraNear:{},shadowCameraFar:{}}},pointShadowMap:{value:[]},pointShadowMatrix:{value:[]},hemisphereLights:{value:[],properties:{direction:{},skyColor:{},groundColor:{}}},rectAreaLights:{value:[],properties:{color:{},position:{},width:{},height:{}}},ltc_1:{value:null},ltc_2:{value:null}},points:{diffuse:{value:new $t(16777215)},opacity:{value:1},size:{value:1},scale:{value:1},map:{value:null},alphaMap:{value:null},alphaMapTransform:{value:new ue},alphaTest:{value:0},uvTransform:{value:new ue}},sprite:{diffuse:{value:new $t(16777215)},opacity:{value:1},center:{value:new Q(.5,.5)},rotation:{value:0},map:{value:null},mapTransform:{value:new ue},alphaMap:{value:null},alphaMapTransform:{value:new ue},alphaTest:{value:0}}},Ai={basic:{uniforms:zn([vt.common,vt.specularmap,vt.envmap,vt.aomap,vt.lightmap,vt.fog]),vertexShader:fe.meshbasic_vert,fragmentShader:fe.meshbasic_frag},lambert:{uniforms:zn([vt.common,vt.specularmap,vt.envmap,vt.aomap,vt.lightmap,vt.emissivemap,vt.bumpmap,vt.normalmap,vt.displacementmap,vt.fog,vt.lights,{emissive:{value:new $t(0)}}]),vertexShader:fe.meshlambert_vert,fragmentShader:fe.meshlambert_frag},phong:{uniforms:zn([vt.common,vt.specularmap,vt.envmap,vt.aomap,vt.lightmap,vt.emissivemap,vt.bumpmap,vt.normalmap,vt.displacementmap,vt.fog,vt.lights,{emissive:{value:new $t(0)},specular:{value:new $t(1118481)},shininess:{value:30}}]),vertexShader:fe.meshphong_vert,fragmentShader:fe.meshphong_frag},standard:{uniforms:zn([vt.common,vt.envmap,vt.aomap,vt.lightmap,vt.emissivemap,vt.bumpmap,vt.normalmap,vt.displacementmap,vt.roughnessmap,vt.metalnessmap,vt.fog,vt.lights,{emissive:{value:new $t(0)},roughness:{value:1},metalness:{value:0},envMapIntensity:{value:1}}]),vertexShader:fe.meshphysical_vert,fragmentShader:fe.meshphysical_frag},toon:{uniforms:zn([vt.common,vt.aomap,vt.lightmap,vt.emissivemap,vt.bumpmap,vt.normalmap,vt.displacementmap,vt.gradientmap,vt.fog,vt.lights,{emissive:{value:new $t(0)}}]),vertexShader:fe.meshtoon_vert,fragmentShader:fe.meshtoon_frag},matcap:{uniforms:zn([vt.common,vt.bumpmap,vt.normalmap,vt.displacementmap,vt.fog,{matcap:{value:null}}]),vertexShader:fe.meshmatcap_vert,fragmentShader:fe.meshmatcap_frag},points:{uniforms:zn([vt.points,vt.fog]),vertexShader:fe.points_vert,fragmentShader:fe.points_frag},dashed:{uniforms:zn([vt.common,vt.fog,{scale:{value:1},dashSize:{value:1},totalSize:{value:2}}]),vertexShader:fe.linedashed_vert,fragmentShader:fe.linedashed_frag},depth:{uniforms:zn([vt.common,vt.displacementmap]),vertexShader:fe.depth_vert,fragmentShader:fe.depth_frag},normal:{uniforms:zn([vt.common,vt.bumpmap,vt.normalmap,vt.displacementmap,{opacity:{value:1}}]),vertexShader:fe.meshnormal_vert,fragmentShader:fe.meshnormal_frag},sprite:{uniforms:zn([vt.sprite,vt.fog]),vertexShader:fe.sprite_vert,fragmentShader:fe.sprite_frag},background:{uniforms:{uvTransform:{value:new ue},t2D:{value:null},backgroundIntensity:{value:1}},vertexShader:fe.background_vert,fragmentShader:fe.background_frag},backgroundCube:{uniforms:{envMap:{value:null},flipEnvMap:{value:-1},backgroundBlurriness:{value:0},backgroundIntensity:{value:1},backgroundRotation:{value:new ue}},vertexShader:fe.backgroundCube_vert,fragmentShader:fe.backgroundCube_frag},cube:{uniforms:{tCube:{value:null},tFlip:{value:-1},opacity:{value:1}},vertexShader:fe.cube_vert,fragmentShader:fe.cube_frag},equirect:{uniforms:{tEquirect:{value:null}},vertexShader:fe.equirect_vert,fragmentShader:fe.equirect_frag},distanceRGBA:{uniforms:zn([vt.common,vt.displacementmap,{referencePosition:{value:new L},nearDistance:{value:1},farDistance:{value:1e3}}]),vertexShader:fe.distanceRGBA_vert,fragmentShader:fe.distanceRGBA_frag},shadow:{uniforms:zn([vt.lights,vt.fog,{color:{value:new $t(0)},opacity:{value:1}}]),vertexShader:fe.shadow_vert,fragmentShader:fe.shadow_frag}};Ai.physical={uniforms:zn([Ai.standard.uniforms,{clearcoat:{value:0},clearcoatMap:{value:null},clearcoatMapTransform:{value:new ue},clearcoatNormalMap:{value:null},clearcoatNormalMapTransform:{value:new ue},clearcoatNormalScale:{value:new Q(1,1)},clearcoatRoughness:{value:0},clearcoatRoughnessMap:{value:null},clearcoatRoughnessMapTransform:{value:new ue},dispersion:{value:0},iridescence:{value:0},iridescenceMap:{value:null},iridescenceMapTransform:{value:new ue},iridescenceIOR:{value:1.3},iridescenceThicknessMinimum:{value:100},iridescenceThicknessMaximum:{value:400},iridescenceThicknessMap:{value:null},iridescenceThicknessMapTransform:{value:new ue},sheen:{value:0},sheenColor:{value:new $t(0)},sheenColorMap:{value:null},sheenColorMapTransform:{value:new ue},sheenRoughness:{value:1},sheenRoughnessMap:{value:null},sheenRoughnessMapTransform:{value:new ue},transmission:{value:0},transmissionMap:{value:null},transmissionMapTransform:{value:new ue},transmissionSamplerSize:{value:new Q},transmissionSamplerMap:{value:null},thickness:{value:0},thicknessMap:{value:null},thicknessMapTransform:{value:new ue},attenuationDistance:{value:0},attenuationColor:{value:new $t(0)},specularColor:{value:new $t(1,1,1)},specularColorMap:{value:null},specularColorMapTransform:{value:new ue},specularIntensity:{value:1},specularIntensityMap:{value:null},specularIntensityMapTransform:{value:new ue},anisotropyVector:{value:new Q},anisotropyMap:{value:null},anisotropyMapTransform:{value:new ue}}]),vertexShader:fe.meshphysical_vert,fragmentShader:fe.meshphysical_frag};var fa={r:0,b:0,g:0},Ds=new xn,gx=new ne;function xx(i,t,e,n,s,r,o){let a=new $t(0),l=r===!0?0:1,c,h,u=null,d=0,f=null;function g(v){let b=v.isScene===!0?v.background:null;return b&&b.isTexture&&(b=(v.backgroundBlurriness>0?e:t).get(b)),b}function x(v){let b=!1,_=g(v);_===null?p(a,l):_&&_.isColor&&(p(_,1),b=!0);let N=i.xr.getEnvironmentBlendMode();N==="additive"?n.buffers.color.setClear(0,0,0,1,o):N==="alpha-blend"&&n.buffers.color.setClear(0,0,0,0,o),(i.autoClear||b)&&(n.buffers.depth.setTest(!0),n.buffers.depth.setMask(!0),n.buffers.color.setMask(!0),i.clear(i.autoClearColor,i.autoClearDepth,i.autoClearStencil))}function m(v,b){let _=g(b);_&&(_.isCubeTexture||_.mapping===Qa)?(h===void 0&&(h=new _t(new Ze(1,1,1),new Yn({name:"BackgroundCubeMaterial",uniforms:Dr(Ai.backgroundCube.uniforms),vertexShader:Ai.backgroundCube.vertexShader,fragmentShader:Ai.backgroundCube.fragmentShader,side:ln,depthTest:!1,depthWrite:!1,fog:!1})),h.geometry.deleteAttribute("normal"),h.geometry.deleteAttribute("uv"),h.onBeforeRender=function(N,T,C){this.matrixWorld.copyPosition(C.matrixWorld)},Object.defineProperty(h.material,"envMap",{get:function(){return this.uniforms.envMap.value}}),s.update(h)),Ds.copy(b.backgroundRotation),Ds.x*=-1,Ds.y*=-1,Ds.z*=-1,_.isCubeTexture&&_.isRenderTargetTexture===!1&&(Ds.y*=-1,Ds.z*=-1),h.material.uniforms.envMap.value=_,h.material.uniforms.flipEnvMap.value=_.isCubeTexture&&_.isRenderTargetTexture===!1?-1:1,h.material.uniforms.backgroundBlurriness.value=b.backgroundBlurriness,h.material.uniforms.backgroundIntensity.value=b.backgroundIntensity,h.material.uniforms.backgroundRotation.value.setFromMatrix4(gx.makeRotationFromEuler(Ds)),h.material.toneMapped=be.getTransfer(_.colorSpace)!==ke,(u!==_||d!==_.version||f!==i.toneMapping)&&(h.material.needsUpdate=!0,u=_,d=_.version,f=i.toneMapping),h.layers.enableAll(),v.unshift(h,h.geometry,h.material,0,0,null)):_&&_.isTexture&&(c===void 0&&(c=new _t(new Je(2,2),new Yn({name:"BackgroundMaterial",uniforms:Dr(Ai.background.uniforms),vertexShader:Ai.background.vertexShader,fragmentShader:Ai.background.fragmentShader,side:ps,depthTest:!1,depthWrite:!1,fog:!1})),c.geometry.deleteAttribute("normal"),Object.defineProperty(c.material,"map",{get:function(){return this.uniforms.t2D.value}}),s.update(c)),c.material.uniforms.t2D.value=_,c.material.uniforms.backgroundIntensity.value=b.backgroundIntensity,c.material.toneMapped=be.getTransfer(_.colorSpace)!==ke,_.matrixAutoUpdate===!0&&_.updateMatrix(),c.material.uniforms.uvTransform.value.copy(_.matrix),(u!==_||d!==_.version||f!==i.toneMapping)&&(c.material.needsUpdate=!0,u=_,d=_.version,f=i.toneMapping),c.layers.enableAll(),v.unshift(c,c.geometry,c.material,0,0,null))}function p(v,b){v.getRGB(fa,rf(i)),n.buffers.color.setClear(fa.r,fa.g,fa.b,b,o)}return{getClearColor:function(){return a},setClearColor:function(v,b=1){a.set(v),l=b,p(a,l)},getClearAlpha:function(){return l},setClearAlpha:function(v){l=v,p(a,l)},render:x,addToRenderList:m}}function yx(i,t){let e=i.getParameter(i.MAX_VERTEX_ATTRIBS),n={},s=d(null),r=s,o=!1;function a(y,E,k,F,H){let $=!1,X=u(F,k,E);r!==X&&(r=X,c(r.object)),$=f(y,F,k,H),$&&g(y,F,k,H),H!==null&&t.update(H,i.ELEMENT_ARRAY_BUFFER),($||o)&&(o=!1,_(y,E,k,F),H!==null&&i.bindBuffer(i.ELEMENT_ARRAY_BUFFER,t.get(H).buffer))}function l(){return i.createVertexArray()}function c(y){return i.bindVertexArray(y)}function h(y){return i.deleteVertexArray(y)}function u(y,E,k){let F=k.wireframe===!0,H=n[y.id];H===void 0&&(H={},n[y.id]=H);let $=H[E.id];$===void 0&&($={},H[E.id]=$);let X=$[F];return X===void 0&&(X=d(l()),$[F]=X),X}function d(y){let E=[],k=[],F=[];for(let H=0;H<e;H++)E[H]=0,k[H]=0,F[H]=0;return{geometry:null,program:null,wireframe:!1,newAttributes:E,enabledAttributes:k,attributeDivisors:F,object:y,attributes:{},index:null}}function f(y,E,k,F){let H=r.attributes,$=E.attributes,X=0,lt=k.getAttributes();for(let Y in lt)if(lt[Y].location>=0){let Rt=H[Y],kt=$[Y];if(kt===void 0&&(Y==="instanceMatrix"&&y.instanceMatrix&&(kt=y.instanceMatrix),Y==="instanceColor"&&y.instanceColor&&(kt=y.instanceColor)),Rt===void 0||Rt.attribute!==kt||kt&&Rt.data!==kt.data)return!0;X++}return r.attributesNum!==X||r.index!==F}function g(y,E,k,F){let H={},$=E.attributes,X=0,lt=k.getAttributes();for(let Y in lt)if(lt[Y].location>=0){let Rt=$[Y];Rt===void 0&&(Y==="instanceMatrix"&&y.instanceMatrix&&(Rt=y.instanceMatrix),Y==="instanceColor"&&y.instanceColor&&(Rt=y.instanceColor));let kt={};kt.attribute=Rt,Rt&&Rt.data&&(kt.data=Rt.data),H[Y]=kt,X++}r.attributes=H,r.attributesNum=X,r.index=F}function x(){let y=r.newAttributes;for(let E=0,k=y.length;E<k;E++)y[E]=0}function m(y){p(y,0)}function p(y,E){let k=r.newAttributes,F=r.enabledAttributes,H=r.attributeDivisors;k[y]=1,F[y]===0&&(i.enableVertexAttribArray(y),F[y]=1),H[y]!==E&&(i.vertexAttribDivisor(y,E),H[y]=E)}function v(){let y=r.newAttributes,E=r.enabledAttributes;for(let k=0,F=E.length;k<F;k++)E[k]!==y[k]&&(i.disableVertexAttribArray(k),E[k]=0)}function b(y,E,k,F,H,$,X){X===!0?i.vertexAttribIPointer(y,E,k,H,$):i.vertexAttribPointer(y,E,k,F,H,$)}function _(y,E,k,F){x();let H=F.attributes,$=k.getAttributes(),X=E.defaultAttributeValues;for(let lt in $){let Y=$[lt];if(Y.location>=0){let yt=H[lt];if(yt===void 0&&(lt==="instanceMatrix"&&y.instanceMatrix&&(yt=y.instanceMatrix),lt==="instanceColor"&&y.instanceColor&&(yt=y.instanceColor)),yt!==void 0){let Rt=yt.normalized,kt=yt.itemSize,le=t.get(yt);if(le===void 0)continue;let Ce=le.buffer,j=le.type,ut=le.bytesPerElement,Ot=j===i.INT||j===i.UNSIGNED_INT||yt.gpuType===Nh;if(yt.isInterleavedBufferAttribute){let pt=yt.data,Zt=pt.stride,re=yt.offset;if(pt.isInstancedInterleavedBuffer){for(let te=0;te<Y.locationSize;te++)p(Y.location+te,pt.meshPerAttribute);y.isInstancedMesh!==!0&&F._maxInstanceCount===void 0&&(F._maxInstanceCount=pt.meshPerAttribute*pt.count)}else for(let te=0;te<Y.locationSize;te++)m(Y.location+te);i.bindBuffer(i.ARRAY_BUFFER,Ce);for(let te=0;te<Y.locationSize;te++)b(Y.location+te,kt/Y.locationSize,j,Rt,Zt*ut,(re+kt/Y.locationSize*te)*ut,Ot)}else{if(yt.isInstancedBufferAttribute){for(let pt=0;pt<Y.locationSize;pt++)p(Y.location+pt,yt.meshPerAttribute);y.isInstancedMesh!==!0&&F._maxInstanceCount===void 0&&(F._maxInstanceCount=yt.meshPerAttribute*yt.count)}else for(let pt=0;pt<Y.locationSize;pt++)m(Y.location+pt);i.bindBuffer(i.ARRAY_BUFFER,Ce);for(let pt=0;pt<Y.locationSize;pt++)b(Y.location+pt,kt/Y.locationSize,j,Rt,kt*ut,kt/Y.locationSize*pt*ut,Ot)}}else if(X!==void 0){let Rt=X[lt];if(Rt!==void 0)switch(Rt.length){case 2:i.vertexAttrib2fv(Y.location,Rt);break;case 3:i.vertexAttrib3fv(Y.location,Rt);break;case 4:i.vertexAttrib4fv(Y.location,Rt);break;default:i.vertexAttrib1fv(Y.location,Rt)}}}}v()}function N(){P();for(let y in n){let E=n[y];for(let k in E){let F=E[k];for(let H in F)h(F[H].object),delete F[H];delete E[k]}delete n[y]}}function T(y){if(n[y.id]===void 0)return;let E=n[y.id];for(let k in E){let F=E[k];for(let H in F)h(F[H].object),delete F[H];delete E[k]}delete n[y.id]}function C(y){for(let E in n){let k=n[E];if(k[y.id]===void 0)continue;let F=k[y.id];for(let H in F)h(F[H].object),delete F[H];delete k[y.id]}}function P(){M(),o=!0,r!==s&&(r=s,c(r.object))}function M(){s.geometry=null,s.program=null,s.wireframe=!1}return{setup:a,reset:P,resetDefaultState:M,dispose:N,releaseStatesOfGeometry:T,releaseStatesOfProgram:C,initAttributes:x,enableAttribute:m,disableUnusedAttributes:v}}function _x(i,t,e){let n;function s(c){n=c}function r(c,h){i.drawArrays(n,c,h),e.update(h,n,1)}function o(c,h,u){u!==0&&(i.drawArraysInstanced(n,c,h,u),e.update(h,n,u))}function a(c,h,u){if(u===0)return;t.get("WEBGL_multi_draw").multiDrawArraysWEBGL(n,c,0,h,0,u);let f=0;for(let g=0;g<u;g++)f+=h[g];e.update(f,n,1)}function l(c,h,u,d){if(u===0)return;let f=t.get("WEBGL_multi_draw");if(f===null)for(let g=0;g<c.length;g++)o(c[g],h[g],d[g]);else{f.multiDrawArraysInstancedWEBGL(n,c,0,h,0,d,0,u);let g=0;for(let x=0;x<u;x++)g+=h[x]*d[x];e.update(g,n,1)}}this.setMode=s,this.render=r,this.renderInstances=o,this.renderMultiDraw=a,this.renderMultiDrawInstances=l}function vx(i,t,e,n){let s;function r(){if(s!==void 0)return s;if(t.has("EXT_texture_filter_anisotropic")===!0){let C=t.get("EXT_texture_filter_anisotropic");s=i.getParameter(C.MAX_TEXTURE_MAX_ANISOTROPY_EXT)}else s=0;return s}function o(C){return!(C!==ti&&n.convert(C)!==i.getParameter(i.IMPLEMENTATION_COLOR_READ_FORMAT))}function a(C){let P=C===Do&&(t.has("EXT_color_buffer_half_float")||t.has("EXT_color_buffer_float"));return!(C!==Zi&&n.convert(C)!==i.getParameter(i.IMPLEMENTATION_COLOR_READ_TYPE)&&C!==Ci&&!P)}function l(C){if(C==="highp"){if(i.getShaderPrecisionFormat(i.VERTEX_SHADER,i.HIGH_FLOAT).precision>0&&i.getShaderPrecisionFormat(i.FRAGMENT_SHADER,i.HIGH_FLOAT).precision>0)return"highp";C="mediump"}return C==="mediump"&&i.getShaderPrecisionFormat(i.VERTEX_SHADER,i.MEDIUM_FLOAT).precision>0&&i.getShaderPrecisionFormat(i.FRAGMENT_SHADER,i.MEDIUM_FLOAT).precision>0?"mediump":"lowp"}let c=e.precision!==void 0?e.precision:"highp",h=l(c);h!==c&&(console.warn("THREE.WebGLRenderer:",c,"not supported, using",h,"instead."),c=h);let u=e.logarithmicDepthBuffer===!0,d=e.reverseDepthBuffer===!0&&t.has("EXT_clip_control"),f=i.getParameter(i.MAX_TEXTURE_IMAGE_UNITS),g=i.getParameter(i.MAX_VERTEX_TEXTURE_IMAGE_UNITS),x=i.getParameter(i.MAX_TEXTURE_SIZE),m=i.getParameter(i.MAX_CUBE_MAP_TEXTURE_SIZE),p=i.getParameter(i.MAX_VERTEX_ATTRIBS),v=i.getParameter(i.MAX_VERTEX_UNIFORM_VECTORS),b=i.getParameter(i.MAX_VARYING_VECTORS),_=i.getParameter(i.MAX_FRAGMENT_UNIFORM_VECTORS),N=g>0,T=i.getParameter(i.MAX_SAMPLES);return{isWebGL2:!0,getMaxAnisotropy:r,getMaxPrecision:l,textureFormatReadable:o,textureTypeReadable:a,precision:c,logarithmicDepthBuffer:u,reverseDepthBuffer:d,maxTextures:f,maxVertexTextures:g,maxTextureSize:x,maxCubemapSize:m,maxAttributes:p,maxVertexUniforms:v,maxVaryings:b,maxFragmentUniforms:_,vertexTextures:N,maxSamples:T}}function bx(i){let t=this,e=null,n=0,s=!1,r=!1,o=new Xi,a=new ue,l={value:null,needsUpdate:!1};this.uniform=l,this.numPlanes=0,this.numIntersection=0,this.init=function(u,d){let f=u.length!==0||d||n!==0||s;return s=d,n=u.length,f},this.beginShadows=function(){r=!0,h(null)},this.endShadows=function(){r=!1},this.setGlobalState=function(u,d){e=h(u,d,0)},this.setState=function(u,d,f){let g=u.clippingPlanes,x=u.clipIntersection,m=u.clipShadows,p=i.get(u);if(!s||g===null||g.length===0||r&&!m)r?h(null):c();else{let v=r?0:n,b=v*4,_=p.clippingState||null;l.value=_,_=h(g,d,b,f);for(let N=0;N!==b;++N)_[N]=e[N];p.clippingState=_,this.numIntersection=x?this.numPlanes:0,this.numPlanes+=v}};function c(){l.value!==e&&(l.value=e,l.needsUpdate=n>0),t.numPlanes=n,t.numIntersection=0}function h(u,d,f,g){let x=u!==null?u.length:0,m=null;if(x!==0){if(m=l.value,g!==!0||m===null){let p=f+x*4,v=d.matrixWorldInverse;a.getNormalMatrix(v),(m===null||m.length<p)&&(m=new Float32Array(p));for(let b=0,_=f;b!==x;++b,_+=4)o.copy(u[b]).applyMatrix4(v,a),o.normal.toArray(m,_),m[_+3]=o.constant}l.value=m,l.needsUpdate=!0}return t.numPlanes=x,t.numIntersection=0,m}}function Mx(i){let t=new WeakMap;function e(o,a){return a===pc?o.mapping=Cr:a===mc&&(o.mapping=Ir),o}function n(o){if(o&&o.isTexture){let a=o.mapping;if(a===pc||a===mc)if(t.has(o)){let l=t.get(o).texture;return e(l,o.mapping)}else{let l=o.image;if(l&&l.height>0){let c=new Jc(l.height);return c.fromEquirectangularTexture(i,o),t.set(o,c),o.addEventListener("dispose",s),e(c.texture,o.mapping)}else return null}}return o}function s(o){let a=o.target;a.removeEventListener("dispose",s);let l=t.get(a);l!==void 0&&(t.delete(a),l.dispose())}function r(){t=new WeakMap}return{get:n,dispose:r}}var Ur=class extends ka{constructor(t=-1,e=1,n=1,s=-1,r=.1,o=2e3){super(),this.isOrthographicCamera=!0,this.type="OrthographicCamera",this.zoom=1,this.view=null,this.left=t,this.right=e,this.top=n,this.bottom=s,this.near=r,this.far=o,this.updateProjectionMatrix()}copy(t,e){return super.copy(t,e),this.left=t.left,this.right=t.right,this.top=t.top,this.bottom=t.bottom,this.near=t.near,this.far=t.far,this.zoom=t.zoom,this.view=t.view===null?null:Object.assign({},t.view),this}setViewOffset(t,e,n,s,r,o){this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=t,this.view.fullHeight=e,this.view.offsetX=n,this.view.offsetY=s,this.view.width=r,this.view.height=o,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let t=(this.right-this.left)/(2*this.zoom),e=(this.top-this.bottom)/(2*this.zoom),n=(this.right+this.left)/2,s=(this.top+this.bottom)/2,r=n-t,o=n+t,a=s+e,l=s-e;if(this.view!==null&&this.view.enabled){let c=(this.right-this.left)/this.view.fullWidth/this.zoom,h=(this.top-this.bottom)/this.view.fullHeight/this.zoom;r+=c*this.view.offsetX,o=r+c*this.view.width,a-=h*this.view.offsetY,l=a-h*this.view.height}this.projectionMatrix.makeOrthographic(r,o,a,l,this.near,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(t){let e=super.toJSON(t);return e.object.zoom=this.zoom,e.object.left=this.left,e.object.right=this.right,e.object.top=this.top,e.object.bottom=this.bottom,e.object.near=this.near,e.object.far=this.far,this.view!==null&&(e.object.view=Object.assign({},this.view)),e}},wr=4,sd=[.125,.215,.35,.446,.526,.582],ks=20,Yl=new Ur,rd=new $t,$l=null,Zl=0,Jl=0,Kl=!1,Ns=(1+Math.sqrt(5))/2,xr=1/Ns,od=[new L(-Ns,xr,0),new L(Ns,xr,0),new L(-xr,0,Ns),new L(xr,0,Ns),new L(0,Ns,-xr),new L(0,Ns,xr),new L(-1,1,-1),new L(1,1,-1),new L(-1,1,1),new L(1,1,1)],Nr=class{constructor(t){this._renderer=t,this._pingPongRenderTarget=null,this._lodMax=0,this._cubeSize=0,this._lodPlanes=[],this._sizeLods=[],this._sigmas=[],this._blurMaterial=null,this._cubemapMaterial=null,this._equirectMaterial=null,this._compileMaterial(this._blurMaterial)}fromScene(t,e=0,n=.1,s=100){$l=this._renderer.getRenderTarget(),Zl=this._renderer.getActiveCubeFace(),Jl=this._renderer.getActiveMipmapLevel(),Kl=this._renderer.xr.enabled,this._renderer.xr.enabled=!1,this._setSize(256);let r=this._allocateTargets();return r.depthBuffer=!0,this._sceneToCubeUV(t,n,s,r),e>0&&this._blur(r,0,0,e),this._applyPMREM(r),this._cleanup(r),r}fromEquirectangular(t,e=null){return this._fromTexture(t,e)}fromCubemap(t,e=null){return this._fromTexture(t,e)}compileCubemapShader(){this._cubemapMaterial===null&&(this._cubemapMaterial=cd(),this._compileMaterial(this._cubemapMaterial))}compileEquirectangularShader(){this._equirectMaterial===null&&(this._equirectMaterial=ld(),this._compileMaterial(this._equirectMaterial))}dispose(){this._dispose(),this._cubemapMaterial!==null&&this._cubemapMaterial.dispose(),this._equirectMaterial!==null&&this._equirectMaterial.dispose()}_setSize(t){this._lodMax=Math.floor(Math.log2(t)),this._cubeSize=Math.pow(2,this._lodMax)}_dispose(){this._blurMaterial!==null&&this._blurMaterial.dispose(),this._pingPongRenderTarget!==null&&this._pingPongRenderTarget.dispose();for(let t=0;t<this._lodPlanes.length;t++)this._lodPlanes[t].dispose()}_cleanup(t){this._renderer.setRenderTarget($l,Zl,Jl),this._renderer.xr.enabled=Kl,t.scissorTest=!1,pa(t,0,0,t.width,t.height)}_fromTexture(t,e){t.mapping===Cr||t.mapping===Ir?this._setSize(t.image.length===0?16:t.image[0].width||t.image[0].image.width):this._setSize(t.image.width/4),$l=this._renderer.getRenderTarget(),Zl=this._renderer.getActiveCubeFace(),Jl=this._renderer.getActiveMipmapLevel(),Kl=this._renderer.xr.enabled,this._renderer.xr.enabled=!1;let n=e||this._allocateTargets();return this._textureToCubeUV(t,n),this._applyPMREM(n),this._cleanup(n),n}_allocateTargets(){let t=3*Math.max(this._cubeSize,112),e=4*this._cubeSize,n={magFilter:oi,minFilter:oi,generateMipmaps:!1,type:Do,format:ti,colorSpace:Vr,depthBuffer:!1},s=ad(t,e,n);if(this._pingPongRenderTarget===null||this._pingPongRenderTarget.width!==t||this._pingPongRenderTarget.height!==e){this._pingPongRenderTarget!==null&&this._dispose(),this._pingPongRenderTarget=ad(t,e,n);let{_lodMax:r}=this;({sizeLods:this._sizeLods,lodPlanes:this._lodPlanes,sigmas:this._sigmas}=wx(r)),this._blurMaterial=Sx(r,t,e)}return s}_compileMaterial(t){let e=new _t(this._lodPlanes[0],t);this._renderer.compile(e,Yl)}_sceneToCubeUV(t,e,n,s){let a=new qn(90,1,e,n),l=[1,-1,1,1,1,1],c=[1,1,1,-1,-1,-1],h=this._renderer,u=h.autoClear,d=h.toneMapping;h.getClearColor(rd),h.toneMapping=ds,h.autoClear=!1;let f=new Ae({name:"PMREM.Background",side:ln,depthWrite:!1,depthTest:!1}),g=new _t(new Ze,f),x=!1,m=t.background;m?m.isColor&&(f.color.copy(m),t.background=null,x=!0):(f.color.copy(rd),x=!0);for(let p=0;p<6;p++){let v=p%3;v===0?(a.up.set(0,l[p],0),a.lookAt(c[p],0,0)):v===1?(a.up.set(0,0,l[p]),a.lookAt(0,c[p],0)):(a.up.set(0,l[p],0),a.lookAt(0,0,c[p]));let b=this._cubeSize;pa(s,v*b,p>2?b:0,b,b),h.setRenderTarget(s),x&&h.render(g,a),h.render(t,a)}g.geometry.dispose(),g.material.dispose(),h.toneMapping=d,h.autoClear=u,t.background=m}_textureToCubeUV(t,e){let n=this._renderer,s=t.mapping===Cr||t.mapping===Ir;s?(this._cubemapMaterial===null&&(this._cubemapMaterial=cd()),this._cubemapMaterial.uniforms.flipEnvMap.value=t.isRenderTargetTexture===!1?-1:1):this._equirectMaterial===null&&(this._equirectMaterial=ld());let r=s?this._cubemapMaterial:this._equirectMaterial,o=new _t(this._lodPlanes[0],r),a=r.uniforms;a.envMap.value=t;let l=this._cubeSize;pa(e,0,0,3*l,2*l),n.setRenderTarget(e),n.render(o,Yl)}_applyPMREM(t){let e=this._renderer,n=e.autoClear;e.autoClear=!1;let s=this._lodPlanes.length;for(let r=1;r<s;r++){let o=Math.sqrt(this._sigmas[r]*this._sigmas[r]-this._sigmas[r-1]*this._sigmas[r-1]),a=od[(s-r-1)%od.length];this._blur(t,r-1,r,o,a)}e.autoClear=n}_blur(t,e,n,s,r){let o=this._pingPongRenderTarget;this._halfBlur(t,o,e,n,s,"latitudinal",r),this._halfBlur(o,t,n,n,s,"longitudinal",r)}_halfBlur(t,e,n,s,r,o,a){let l=this._renderer,c=this._blurMaterial;o!=="latitudinal"&&o!=="longitudinal"&&console.error("blur direction must be either latitudinal or longitudinal!");let h=3,u=new _t(this._lodPlanes[s],c),d=c.uniforms,f=this._sizeLods[n]-1,g=isFinite(r)?Math.PI/(2*f):2*Math.PI/(2*ks-1),x=r/g,m=isFinite(r)?1+Math.floor(h*x):ks;m>ks&&console.warn(`sigmaRadians, ${r}, is too large and will clip, as it requested ${m} samples when the maximum is set to ${ks}`);let p=[],v=0;for(let C=0;C<ks;++C){let P=C/x,M=Math.exp(-P*P/2);p.push(M),C===0?v+=M:C<m&&(v+=2*M)}for(let C=0;C<p.length;C++)p[C]=p[C]/v;d.envMap.value=t.texture,d.samples.value=m,d.weights.value=p,d.latitudinal.value=o==="latitudinal",a&&(d.poleAxis.value=a);let{_lodMax:b}=this;d.dTheta.value=g,d.mipInt.value=b-n;let _=this._sizeLods[s],N=3*_*(s>b-wr?s-b+wr:0),T=4*(this._cubeSize-_);pa(e,N,T,3*_,2*_),l.setRenderTarget(e),l.render(u,Yl)}};function wx(i){let t=[],e=[],n=[],s=i,r=i-wr+1+sd.length;for(let o=0;o<r;o++){let a=Math.pow(2,s);e.push(a);let l=1/a;o>i-wr?l=sd[o-i+wr-1]:o===0&&(l=0),n.push(l);let c=1/(a-2),h=-c,u=1+c,d=[h,h,u,h,u,u,h,h,u,u,h,u],f=6,g=6,x=3,m=2,p=1,v=new Float32Array(x*g*f),b=new Float32Array(m*g*f),_=new Float32Array(p*g*f);for(let T=0;T<f;T++){let C=T%3*2/3-1,P=T>2?0:-1,M=[C,P,0,C+2/3,P,0,C+2/3,P+1,0,C,P,0,C+2/3,P+1,0,C,P+1,0];v.set(M,x*g*T),b.set(d,m*g*T);let y=[T,T,T,T,T,T];_.set(y,p*g*T)}let N=new Oe;N.setAttribute("position",new we(v,x)),N.setAttribute("uv",new we(b,m)),N.setAttribute("faceIndex",new we(_,p)),t.push(N),s>wr&&s--}return{lodPlanes:t,sizeLods:e,sigmas:n}}function ad(i,t,e){let n=new Ji(i,t,e);return n.texture.mapping=Qa,n.texture.name="PMREM.cubeUv",n.scissorTest=!0,n}function pa(i,t,e,n,s){i.viewport.set(t,e,n,s),i.scissor.set(t,e,n,s)}function Sx(i,t,e){let n=new Float32Array(ks),s=new L(0,1,0);return new Yn({name:"SphericalGaussianBlur",defines:{n:ks,CUBEUV_TEXEL_WIDTH:1/t,CUBEUV_TEXEL_HEIGHT:1/e,CUBEUV_MAX_MIP:`${i}.0`},uniforms:{envMap:{value:null},samples:{value:1},weights:{value:n},latitudinal:{value:!1},dTheta:{value:0},mipInt:{value:0},poleAxis:{value:s}},vertexShader:Vh(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			varying vec3 vOutputDirection;

			uniform sampler2D envMap;
			uniform int samples;
			uniform float weights[ n ];
			uniform bool latitudinal;
			uniform float dTheta;
			uniform float mipInt;
			uniform vec3 poleAxis;

			#define ENVMAP_TYPE_CUBE_UV
			#include <cube_uv_reflection_fragment>

			vec3 getSample( float theta, vec3 axis ) {

				float cosTheta = cos( theta );
				// Rodrigues' axis-angle rotation
				vec3 sampleDirection = vOutputDirection * cosTheta
					+ cross( axis, vOutputDirection ) * sin( theta )
					+ axis * dot( axis, vOutputDirection ) * ( 1.0 - cosTheta );

				return bilinearCubeUV( envMap, sampleDirection, mipInt );

			}

			void main() {

				vec3 axis = latitudinal ? poleAxis : cross( poleAxis, vOutputDirection );

				if ( all( equal( axis, vec3( 0.0 ) ) ) ) {

					axis = vec3( vOutputDirection.z, 0.0, - vOutputDirection.x );

				}

				axis = normalize( axis );

				gl_FragColor = vec4( 0.0, 0.0, 0.0, 1.0 );
				gl_FragColor.rgb += weights[ 0 ] * getSample( 0.0, axis );

				for ( int i = 1; i < n; i++ ) {

					if ( i >= samples ) {

						break;

					}

					float theta = dTheta * float( i );
					gl_FragColor.rgb += weights[ i ] * getSample( -1.0 * theta, axis );
					gl_FragColor.rgb += weights[ i ] * getSample( theta, axis );

				}

			}
		`,blending:hs,depthTest:!1,depthWrite:!1})}function ld(){return new Yn({name:"EquirectangularToCubeUV",uniforms:{envMap:{value:null}},vertexShader:Vh(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			varying vec3 vOutputDirection;

			uniform sampler2D envMap;

			#include <common>

			void main() {

				vec3 outputDirection = normalize( vOutputDirection );
				vec2 uv = equirectUv( outputDirection );

				gl_FragColor = vec4( texture2D ( envMap, uv ).rgb, 1.0 );

			}
		`,blending:hs,depthTest:!1,depthWrite:!1})}function cd(){return new Yn({name:"CubemapToCubeUV",uniforms:{envMap:{value:null},flipEnvMap:{value:-1}},vertexShader:Vh(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			uniform float flipEnvMap;

			varying vec3 vOutputDirection;

			uniform samplerCube envMap;

			void main() {

				gl_FragColor = textureCube( envMap, vec3( flipEnvMap * vOutputDirection.x, vOutputDirection.yz ) );

			}
		`,blending:hs,depthTest:!1,depthWrite:!1})}function Vh(){return`

		precision mediump float;
		precision mediump int;

		attribute float faceIndex;

		varying vec3 vOutputDirection;

		// RH coordinate system; PMREM face-indexing convention
		vec3 getDirection( vec2 uv, float face ) {

			uv = 2.0 * uv - 1.0;

			vec3 direction = vec3( uv, 1.0 );

			if ( face == 0.0 ) {

				direction = direction.zyx; // ( 1, v, u ) pos x

			} else if ( face == 1.0 ) {

				direction = direction.xzy;
				direction.xz *= -1.0; // ( -u, 1, -v ) pos y

			} else if ( face == 2.0 ) {

				direction.x *= -1.0; // ( -u, v, 1 ) pos z

			} else if ( face == 3.0 ) {

				direction = direction.zyx;
				direction.xz *= -1.0; // ( -1, v, -u ) neg x

			} else if ( face == 4.0 ) {

				direction = direction.xzy;
				direction.xy *= -1.0; // ( -u, -1, v ) neg y

			} else if ( face == 5.0 ) {

				direction.z *= -1.0; // ( u, v, -1 ) neg z

			}

			return direction;

		}

		void main() {

			vOutputDirection = getDirection( uv, faceIndex );
			gl_Position = vec4( position, 1.0 );

		}
	`}function Ex(i){let t=new WeakMap,e=null;function n(a){if(a&&a.isTexture){let l=a.mapping,c=l===pc||l===mc,h=l===Cr||l===Ir;if(c||h){let u=t.get(a),d=u!==void 0?u.texture.pmremVersion:0;if(a.isRenderTargetTexture&&a.pmremVersion!==d)return e===null&&(e=new Nr(i)),u=c?e.fromEquirectangular(a,u):e.fromCubemap(a,u),u.texture.pmremVersion=a.pmremVersion,t.set(a,u),u.texture;if(u!==void 0)return u.texture;{let f=a.image;return c&&f&&f.height>0||h&&f&&s(f)?(e===null&&(e=new Nr(i)),u=c?e.fromEquirectangular(a):e.fromCubemap(a),u.texture.pmremVersion=a.pmremVersion,t.set(a,u),a.addEventListener("dispose",r),u.texture):null}}}return a}function s(a){let l=0,c=6;for(let h=0;h<c;h++)a[h]!==void 0&&l++;return l===c}function r(a){let l=a.target;l.removeEventListener("dispose",r);let c=t.get(l);c!==void 0&&(t.delete(l),c.dispose())}function o(){t=new WeakMap,e!==null&&(e.dispose(),e=null)}return{get:n,dispose:o}}function Tx(i){let t={};function e(n){if(t[n]!==void 0)return t[n];let s;switch(n){case"WEBGL_depth_texture":s=i.getExtension("WEBGL_depth_texture")||i.getExtension("MOZ_WEBGL_depth_texture")||i.getExtension("WEBKIT_WEBGL_depth_texture");break;case"EXT_texture_filter_anisotropic":s=i.getExtension("EXT_texture_filter_anisotropic")||i.getExtension("MOZ_EXT_texture_filter_anisotropic")||i.getExtension("WEBKIT_EXT_texture_filter_anisotropic");break;case"WEBGL_compressed_texture_s3tc":s=i.getExtension("WEBGL_compressed_texture_s3tc")||i.getExtension("MOZ_WEBGL_compressed_texture_s3tc")||i.getExtension("WEBKIT_WEBGL_compressed_texture_s3tc");break;case"WEBGL_compressed_texture_pvrtc":s=i.getExtension("WEBGL_compressed_texture_pvrtc")||i.getExtension("WEBKIT_WEBGL_compressed_texture_pvrtc");break;default:s=i.getExtension(n)}return t[n]=s,s}return{has:function(n){return e(n)!==null},init:function(){e("EXT_color_buffer_float"),e("WEBGL_clip_cull_distance"),e("OES_texture_float_linear"),e("EXT_color_buffer_half_float"),e("WEBGL_multisampled_render_to_texture"),e("WEBGL_render_shared_exponent")},get:function(n){let s=e(n);return s===null&&uo("THREE.WebGLRenderer: "+n+" extension not supported."),s}}}function Ax(i,t,e,n){let s={},r=new WeakMap;function o(u){let d=u.target;d.index!==null&&t.remove(d.index);for(let g in d.attributes)t.remove(d.attributes[g]);for(let g in d.morphAttributes){let x=d.morphAttributes[g];for(let m=0,p=x.length;m<p;m++)t.remove(x[m])}d.removeEventListener("dispose",o),delete s[d.id];let f=r.get(d);f&&(t.remove(f),r.delete(d)),n.releaseStatesOfGeometry(d),d.isInstancedBufferGeometry===!0&&delete d._maxInstanceCount,e.memory.geometries--}function a(u,d){return s[d.id]===!0||(d.addEventListener("dispose",o),s[d.id]=!0,e.memory.geometries++),d}function l(u){let d=u.attributes;for(let g in d)t.update(d[g],i.ARRAY_BUFFER);let f=u.morphAttributes;for(let g in f){let x=f[g];for(let m=0,p=x.length;m<p;m++)t.update(x[m],i.ARRAY_BUFFER)}}function c(u){let d=[],f=u.index,g=u.attributes.position,x=0;if(f!==null){let v=f.array;x=f.version;for(let b=0,_=v.length;b<_;b+=3){let N=v[b+0],T=v[b+1],C=v[b+2];d.push(N,T,T,C,C,N)}}else if(g!==void 0){let v=g.array;x=g.version;for(let b=0,_=v.length/3-1;b<_;b+=3){let N=b+0,T=b+1,C=b+2;d.push(N,T,T,C,C,N)}}else return;let m=new(nf(d)?za:Na)(d,1);m.version=x;let p=r.get(u);p&&t.remove(p),r.set(u,m)}function h(u){let d=r.get(u);if(d){let f=u.index;f!==null&&d.version<f.version&&c(u)}else c(u);return r.get(u)}return{get:a,update:l,getWireframeAttribute:h}}function Rx(i,t,e){let n;function s(d){n=d}let r,o;function a(d){r=d.type,o=d.bytesPerElement}function l(d,f){i.drawElements(n,f,r,d*o),e.update(f,n,1)}function c(d,f,g){g!==0&&(i.drawElementsInstanced(n,f,r,d*o,g),e.update(f,n,g))}function h(d,f,g){if(g===0)return;t.get("WEBGL_multi_draw").multiDrawElementsWEBGL(n,f,0,r,d,0,g);let m=0;for(let p=0;p<g;p++)m+=f[p];e.update(m,n,1)}function u(d,f,g,x){if(g===0)return;let m=t.get("WEBGL_multi_draw");if(m===null)for(let p=0;p<d.length;p++)c(d[p]/o,f[p],x[p]);else{m.multiDrawElementsInstancedWEBGL(n,f,0,r,d,0,x,0,g);let p=0;for(let v=0;v<g;v++)p+=f[v]*x[v];e.update(p,n,1)}}this.setMode=s,this.setIndex=a,this.render=l,this.renderInstances=c,this.renderMultiDraw=h,this.renderMultiDrawInstances=u}function Cx(i){let t={geometries:0,textures:0},e={frame:0,calls:0,triangles:0,points:0,lines:0};function n(r,o,a){switch(e.calls++,o){case i.TRIANGLES:e.triangles+=a*(r/3);break;case i.LINES:e.lines+=a*(r/2);break;case i.LINE_STRIP:e.lines+=a*(r-1);break;case i.LINE_LOOP:e.lines+=a*r;break;case i.POINTS:e.points+=a*r;break;default:console.error("THREE.WebGLInfo: Unknown draw mode:",o);break}}function s(){e.calls=0,e.triangles=0,e.points=0,e.lines=0}return{memory:t,render:e,programs:null,autoReset:!0,reset:s,update:n}}function Ix(i,t,e){let n=new WeakMap,s=new Le;function r(o,a,l){let c=o.morphTargetInfluences,h=a.morphAttributes.position||a.morphAttributes.normal||a.morphAttributes.color,u=h!==void 0?h.length:0,d=n.get(a);if(d===void 0||d.count!==u){let M=function(){C.dispose(),n.delete(a),a.removeEventListener("dispose",M)};d!==void 0&&d.texture.dispose();let f=a.morphAttributes.position!==void 0,g=a.morphAttributes.normal!==void 0,x=a.morphAttributes.color!==void 0,m=a.morphAttributes.position||[],p=a.morphAttributes.normal||[],v=a.morphAttributes.color||[],b=0;f===!0&&(b=1),g===!0&&(b=2),x===!0&&(b=3);let _=a.attributes.position.count*b,N=1;_>t.maxTextureSize&&(N=Math.ceil(_/t.maxTextureSize),_=t.maxTextureSize);let T=new Float32Array(_*N*4*u),C=new Ua(T,_,N,u);C.type=Ci,C.needsUpdate=!0;let P=b*4;for(let y=0;y<u;y++){let E=m[y],k=p[y],F=v[y],H=_*N*4*y;for(let $=0;$<E.count;$++){let X=$*P;f===!0&&(s.fromBufferAttribute(E,$),T[H+X+0]=s.x,T[H+X+1]=s.y,T[H+X+2]=s.z,T[H+X+3]=0),g===!0&&(s.fromBufferAttribute(k,$),T[H+X+4]=s.x,T[H+X+5]=s.y,T[H+X+6]=s.z,T[H+X+7]=0),x===!0&&(s.fromBufferAttribute(F,$),T[H+X+8]=s.x,T[H+X+9]=s.y,T[H+X+10]=s.z,T[H+X+11]=F.itemSize===4?s.w:1)}}d={count:u,texture:C,size:new Q(_,N)},n.set(a,d),a.addEventListener("dispose",M)}if(o.isInstancedMesh===!0&&o.morphTexture!==null)l.getUniforms().setValue(i,"morphTexture",o.morphTexture,e);else{let f=0;for(let x=0;x<c.length;x++)f+=c[x];let g=a.morphTargetsRelative?1:1-f;l.getUniforms().setValue(i,"morphTargetBaseInfluence",g),l.getUniforms().setValue(i,"morphTargetInfluences",c)}l.getUniforms().setValue(i,"morphTargetsTexture",d.texture,e),l.getUniforms().setValue(i,"morphTargetsTextureSize",d.size)}return{update:r}}function Px(i,t,e,n){let s=new WeakMap;function r(l){let c=n.render.frame,h=l.geometry,u=t.get(l,h);if(s.get(u)!==c&&(t.update(u),s.set(u,c)),l.isInstancedMesh&&(l.hasEventListener("dispose",a)===!1&&l.addEventListener("dispose",a),s.get(l)!==c&&(e.update(l.instanceMatrix,i.ARRAY_BUFFER),l.instanceColor!==null&&e.update(l.instanceColor,i.ARRAY_BUFFER),s.set(l,c))),l.isSkinnedMesh){let d=l.skeleton;s.get(d)!==c&&(d.update(),s.set(d,c))}return u}function o(){s=new WeakMap}function a(l){let c=l.target;c.removeEventListener("dispose",a),e.remove(c.instanceMatrix),c.instanceColor!==null&&e.remove(c.instanceColor)}return{update:r,dispose:o}}var Oa=class extends Fn{constructor(t,e,n,s,r,o,a,l,c,h=Er){if(h!==Er&&h!==Lr)throw new Error("DepthTexture format must be either THREE.DepthFormat or THREE.DepthStencilFormat");n===void 0&&h===Er&&(n=Hs),n===void 0&&h===Lr&&(n=Pr),super(null,s,r,o,a,l,h,n,c),this.isDepthTexture=!0,this.image={width:t,height:e},this.magFilter=a!==void 0?a:kn,this.minFilter=l!==void 0?l:kn,this.flipY=!1,this.generateMipmaps=!1,this.compareFunction=null}copy(t){return super.copy(t),this.compareFunction=t.compareFunction,this}toJSON(t){let e=super.toJSON(t);return this.compareFunction!==null&&(e.compareFunction=this.compareFunction),e}},af=new Fn,hd=new Oa(1,1),lf=new Ua,cf=new $c,hf=new Fa,ud=[],dd=[],fd=new Float32Array(16),pd=new Float32Array(9),md=new Float32Array(4);function Gr(i,t,e){let n=i[0];if(n<=0||n>0)return i;let s=t*e,r=ud[s];if(r===void 0&&(r=new Float32Array(s),ud[s]=r),t!==0){n.toArray(r,0);for(let o=1,a=0;o!==t;++o)a+=e,i[o].toArray(r,a)}return r}function hn(i,t){if(i.length!==t.length)return!1;for(let e=0,n=i.length;e<n;e++)if(i[e]!==t[e])return!1;return!0}function un(i,t){for(let e=0,n=t.length;e<n;e++)i[e]=t[e]}function el(i,t){let e=dd[t];e===void 0&&(e=new Int32Array(t),dd[t]=e);for(let n=0;n!==t;++n)e[n]=i.allocateTextureUnit();return e}function Lx(i,t){let e=this.cache;e[0]!==t&&(i.uniform1f(this.addr,t),e[0]=t)}function Dx(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y)&&(i.uniform2f(this.addr,t.x,t.y),e[0]=t.x,e[1]=t.y);else{if(hn(e,t))return;i.uniform2fv(this.addr,t),un(e,t)}}function Ux(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y||e[2]!==t.z)&&(i.uniform3f(this.addr,t.x,t.y,t.z),e[0]=t.x,e[1]=t.y,e[2]=t.z);else if(t.r!==void 0)(e[0]!==t.r||e[1]!==t.g||e[2]!==t.b)&&(i.uniform3f(this.addr,t.r,t.g,t.b),e[0]=t.r,e[1]=t.g,e[2]=t.b);else{if(hn(e,t))return;i.uniform3fv(this.addr,t),un(e,t)}}function Nx(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y||e[2]!==t.z||e[3]!==t.w)&&(i.uniform4f(this.addr,t.x,t.y,t.z,t.w),e[0]=t.x,e[1]=t.y,e[2]=t.z,e[3]=t.w);else{if(hn(e,t))return;i.uniform4fv(this.addr,t),un(e,t)}}function zx(i,t){let e=this.cache,n=t.elements;if(n===void 0){if(hn(e,t))return;i.uniformMatrix2fv(this.addr,!1,t),un(e,t)}else{if(hn(e,n))return;md.set(n),i.uniformMatrix2fv(this.addr,!1,md),un(e,n)}}function kx(i,t){let e=this.cache,n=t.elements;if(n===void 0){if(hn(e,t))return;i.uniformMatrix3fv(this.addr,!1,t),un(e,t)}else{if(hn(e,n))return;pd.set(n),i.uniformMatrix3fv(this.addr,!1,pd),un(e,n)}}function Fx(i,t){let e=this.cache,n=t.elements;if(n===void 0){if(hn(e,t))return;i.uniformMatrix4fv(this.addr,!1,t),un(e,t)}else{if(hn(e,n))return;fd.set(n),i.uniformMatrix4fv(this.addr,!1,fd),un(e,n)}}function Ox(i,t){let e=this.cache;e[0]!==t&&(i.uniform1i(this.addr,t),e[0]=t)}function Bx(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y)&&(i.uniform2i(this.addr,t.x,t.y),e[0]=t.x,e[1]=t.y);else{if(hn(e,t))return;i.uniform2iv(this.addr,t),un(e,t)}}function Hx(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y||e[2]!==t.z)&&(i.uniform3i(this.addr,t.x,t.y,t.z),e[0]=t.x,e[1]=t.y,e[2]=t.z);else{if(hn(e,t))return;i.uniform3iv(this.addr,t),un(e,t)}}function Vx(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y||e[2]!==t.z||e[3]!==t.w)&&(i.uniform4i(this.addr,t.x,t.y,t.z,t.w),e[0]=t.x,e[1]=t.y,e[2]=t.z,e[3]=t.w);else{if(hn(e,t))return;i.uniform4iv(this.addr,t),un(e,t)}}function Gx(i,t){let e=this.cache;e[0]!==t&&(i.uniform1ui(this.addr,t),e[0]=t)}function Wx(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y)&&(i.uniform2ui(this.addr,t.x,t.y),e[0]=t.x,e[1]=t.y);else{if(hn(e,t))return;i.uniform2uiv(this.addr,t),un(e,t)}}function Xx(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y||e[2]!==t.z)&&(i.uniform3ui(this.addr,t.x,t.y,t.z),e[0]=t.x,e[1]=t.y,e[2]=t.z);else{if(hn(e,t))return;i.uniform3uiv(this.addr,t),un(e,t)}}function qx(i,t){let e=this.cache;if(t.x!==void 0)(e[0]!==t.x||e[1]!==t.y||e[2]!==t.z||e[3]!==t.w)&&(i.uniform4ui(this.addr,t.x,t.y,t.z,t.w),e[0]=t.x,e[1]=t.y,e[2]=t.z,e[3]=t.w);else{if(hn(e,t))return;i.uniform4uiv(this.addr,t),un(e,t)}}function Yx(i,t,e){let n=this.cache,s=e.allocateTextureUnit();n[0]!==s&&(i.uniform1i(this.addr,s),n[0]=s);let r;this.type===i.SAMPLER_2D_SHADOW?(hd.compareFunction=ef,r=hd):r=af,e.setTexture2D(t||r,s)}function $x(i,t,e){let n=this.cache,s=e.allocateTextureUnit();n[0]!==s&&(i.uniform1i(this.addr,s),n[0]=s),e.setTexture3D(t||cf,s)}function Zx(i,t,e){let n=this.cache,s=e.allocateTextureUnit();n[0]!==s&&(i.uniform1i(this.addr,s),n[0]=s),e.setTextureCube(t||hf,s)}function Jx(i,t,e){let n=this.cache,s=e.allocateTextureUnit();n[0]!==s&&(i.uniform1i(this.addr,s),n[0]=s),e.setTexture2DArray(t||lf,s)}function Kx(i){switch(i){case 5126:return Lx;case 35664:return Dx;case 35665:return Ux;case 35666:return Nx;case 35674:return zx;case 35675:return kx;case 35676:return Fx;case 5124:case 35670:return Ox;case 35667:case 35671:return Bx;case 35668:case 35672:return Hx;case 35669:case 35673:return Vx;case 5125:return Gx;case 36294:return Wx;case 36295:return Xx;case 36296:return qx;case 35678:case 36198:case 36298:case 36306:case 35682:return Yx;case 35679:case 36299:case 36307:return $x;case 35680:case 36300:case 36308:case 36293:return Zx;case 36289:case 36303:case 36311:case 36292:return Jx}}function jx(i,t){i.uniform1fv(this.addr,t)}function Qx(i,t){let e=Gr(t,this.size,2);i.uniform2fv(this.addr,e)}function ty(i,t){let e=Gr(t,this.size,3);i.uniform3fv(this.addr,e)}function ey(i,t){let e=Gr(t,this.size,4);i.uniform4fv(this.addr,e)}function ny(i,t){let e=Gr(t,this.size,4);i.uniformMatrix2fv(this.addr,!1,e)}function iy(i,t){let e=Gr(t,this.size,9);i.uniformMatrix3fv(this.addr,!1,e)}function sy(i,t){let e=Gr(t,this.size,16);i.uniformMatrix4fv(this.addr,!1,e)}function ry(i,t){i.uniform1iv(this.addr,t)}function oy(i,t){i.uniform2iv(this.addr,t)}function ay(i,t){i.uniform3iv(this.addr,t)}function ly(i,t){i.uniform4iv(this.addr,t)}function cy(i,t){i.uniform1uiv(this.addr,t)}function hy(i,t){i.uniform2uiv(this.addr,t)}function uy(i,t){i.uniform3uiv(this.addr,t)}function dy(i,t){i.uniform4uiv(this.addr,t)}function fy(i,t,e){let n=this.cache,s=t.length,r=el(e,s);hn(n,r)||(i.uniform1iv(this.addr,r),un(n,r));for(let o=0;o!==s;++o)e.setTexture2D(t[o]||af,r[o])}function py(i,t,e){let n=this.cache,s=t.length,r=el(e,s);hn(n,r)||(i.uniform1iv(this.addr,r),un(n,r));for(let o=0;o!==s;++o)e.setTexture3D(t[o]||cf,r[o])}function my(i,t,e){let n=this.cache,s=t.length,r=el(e,s);hn(n,r)||(i.uniform1iv(this.addr,r),un(n,r));for(let o=0;o!==s;++o)e.setTextureCube(t[o]||hf,r[o])}function gy(i,t,e){let n=this.cache,s=t.length,r=el(e,s);hn(n,r)||(i.uniform1iv(this.addr,r),un(n,r));for(let o=0;o!==s;++o)e.setTexture2DArray(t[o]||lf,r[o])}function xy(i){switch(i){case 5126:return jx;case 35664:return Qx;case 35665:return ty;case 35666:return ey;case 35674:return ny;case 35675:return iy;case 35676:return sy;case 5124:case 35670:return ry;case 35667:case 35671:return oy;case 35668:case 35672:return ay;case 35669:case 35673:return ly;case 5125:return cy;case 36294:return hy;case 36295:return uy;case 36296:return dy;case 35678:case 36198:case 36298:case 36306:case 35682:return fy;case 35679:case 36299:case 36307:return py;case 35680:case 36300:case 36308:case 36293:return my;case 36289:case 36303:case 36311:case 36292:return gy}}var Kc=class{constructor(t,e,n){this.id=t,this.addr=n,this.cache=[],this.type=e.type,this.setValue=Kx(e.type)}},jc=class{constructor(t,e,n){this.id=t,this.addr=n,this.cache=[],this.type=e.type,this.size=e.size,this.setValue=xy(e.type)}},Qc=class{constructor(t){this.id=t,this.seq=[],this.map={}}setValue(t,e,n){let s=this.seq;for(let r=0,o=s.length;r!==o;++r){let a=s[r];a.setValue(t,e[a.id],n)}}},jl=/(\w+)(\])?(\[|\.)?/g;function gd(i,t){i.seq.push(t),i.map[t.id]=t}function yy(i,t,e){let n=i.name,s=n.length;for(jl.lastIndex=0;;){let r=jl.exec(n),o=jl.lastIndex,a=r[1],l=r[2]==="]",c=r[3];if(l&&(a=a|0),c===void 0||c==="["&&o+2===s){gd(e,c===void 0?new Kc(a,i,t):new jc(a,i,t));break}else{let u=e.map[a];u===void 0&&(u=new Qc(a),gd(e,u)),e=u}}}var Ar=class{constructor(t,e){this.seq=[],this.map={};let n=t.getProgramParameter(e,t.ACTIVE_UNIFORMS);for(let s=0;s<n;++s){let r=t.getActiveUniform(e,s),o=t.getUniformLocation(e,r.name);yy(r,o,this)}}setValue(t,e,n,s){let r=this.map[e];r!==void 0&&r.setValue(t,n,s)}setOptional(t,e,n){let s=e[n];s!==void 0&&this.setValue(t,n,s)}static upload(t,e,n,s){for(let r=0,o=e.length;r!==o;++r){let a=e[r],l=n[a.id];l.needsUpdate!==!1&&a.setValue(t,l.value,s)}}static seqWithValue(t,e){let n=[];for(let s=0,r=t.length;s!==r;++s){let o=t[s];o.id in e&&n.push(o)}return n}};function xd(i,t,e){let n=i.createShader(t);return i.shaderSource(n,e),i.compileShader(n),n}var _y=37297,vy=0;function by(i,t){let e=i.split(`
`),n=[],s=Math.max(t-6,0),r=Math.min(t+6,e.length);for(let o=s;o<r;o++){let a=o+1;n.push(`${a===t?">":" "} ${a}: ${e[o]}`)}return n.join(`
`)}var yd=new ue;function My(i){be._getMatrix(yd,be.workingColorSpace,i);let t=`mat3( ${yd.elements.map(e=>e.toFixed(4))} )`;switch(be.getTransfer(i)){case tl:return[t,"LinearTransferOETF"];case ke:return[t,"sRGBTransferOETF"];default:return console.warn("THREE.WebGLProgram: Unsupported color space: ",i),[t,"LinearTransferOETF"]}}function _d(i,t,e){let n=i.getShaderParameter(t,i.COMPILE_STATUS),s=i.getShaderInfoLog(t).trim();if(n&&s==="")return"";let r=/ERROR: 0:(\d+)/.exec(s);if(r){let o=parseInt(r[1]);return e.toUpperCase()+`

`+s+`

`+by(i.getShaderSource(t),o)}else return s}function wy(i,t){let e=My(t);return[`vec4 ${i}( vec4 value ) {`,`	return ${e[1]}( vec4( value.rgb * ${e[0]}, value.a ) );`,"}"].join(`
`)}function Sy(i,t){let e;switch(t){case Jp:e="Linear";break;case Kp:e="Reinhard";break;case jp:e="Cineon";break;case Uh:e="ACESFilmic";break;case tm:e="AgX";break;case em:e="Neutral";break;case Qp:e="Custom";break;default:console.warn("THREE.WebGLProgram: Unsupported toneMapping:",t),e="Linear"}return"vec3 "+i+"( vec3 color ) { return "+e+"ToneMapping( color ); }"}var ma=new L;function Ey(){be.getLuminanceCoefficients(ma);let i=ma.x.toFixed(4),t=ma.y.toFixed(4),e=ma.z.toFixed(4);return["float luminance( const in vec3 rgb ) {",`	const vec3 weights = vec3( ${i}, ${t}, ${e} );`,"	return dot( weights, rgb );","}"].join(`
`)}function Ty(i){return[i.extensionClipCullDistance?"#extension GL_ANGLE_clip_cull_distance : require":"",i.extensionMultiDraw?"#extension GL_ANGLE_multi_draw : require":""].filter(fo).join(`
`)}function Ay(i){let t=[];for(let e in i){let n=i[e];n!==!1&&t.push("#define "+e+" "+n)}return t.join(`
`)}function Ry(i,t){let e={},n=i.getProgramParameter(t,i.ACTIVE_ATTRIBUTES);for(let s=0;s<n;s++){let r=i.getActiveAttrib(t,s),o=r.name,a=1;r.type===i.FLOAT_MAT2&&(a=2),r.type===i.FLOAT_MAT3&&(a=3),r.type===i.FLOAT_MAT4&&(a=4),e[o]={type:r.type,location:i.getAttribLocation(t,o),locationSize:a}}return e}function fo(i){return i!==""}function vd(i,t){let e=t.numSpotLightShadows+t.numSpotLightMaps-t.numSpotLightShadowsWithMaps;return i.replace(/NUM_DIR_LIGHTS/g,t.numDirLights).replace(/NUM_SPOT_LIGHTS/g,t.numSpotLights).replace(/NUM_SPOT_LIGHT_MAPS/g,t.numSpotLightMaps).replace(/NUM_SPOT_LIGHT_COORDS/g,e).replace(/NUM_RECT_AREA_LIGHTS/g,t.numRectAreaLights).replace(/NUM_POINT_LIGHTS/g,t.numPointLights).replace(/NUM_HEMI_LIGHTS/g,t.numHemiLights).replace(/NUM_DIR_LIGHT_SHADOWS/g,t.numDirLightShadows).replace(/NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS/g,t.numSpotLightShadowsWithMaps).replace(/NUM_SPOT_LIGHT_SHADOWS/g,t.numSpotLightShadows).replace(/NUM_POINT_LIGHT_SHADOWS/g,t.numPointLightShadows)}function bd(i,t){return i.replace(/NUM_CLIPPING_PLANES/g,t.numClippingPlanes).replace(/UNION_CLIPPING_PLANES/g,t.numClippingPlanes-t.numClipIntersection)}var Cy=/^[ \t]*#include +<([\w\d./]+)>/gm;function th(i){return i.replace(Cy,Py)}var Iy=new Map;function Py(i,t){let e=fe[t];if(e===void 0){let n=Iy.get(t);if(n!==void 0)e=fe[n],console.warn('THREE.WebGLRenderer: Shader chunk "%s" has been deprecated. Use "%s" instead.',t,n);else throw new Error("Can not resolve #include <"+t+">")}return th(e)}var Ly=/#pragma unroll_loop_start\s+for\s*\(\s*int\s+i\s*=\s*(\d+)\s*;\s*i\s*<\s*(\d+)\s*;\s*i\s*\+\+\s*\)\s*{([\s\S]+?)}\s+#pragma unroll_loop_end/g;function Md(i){return i.replace(Ly,Dy)}function Dy(i,t,e,n){let s="";for(let r=parseInt(t);r<parseInt(e);r++)s+=n.replace(/\[\s*i\s*\]/g,"[ "+r+" ]").replace(/UNROLLED_LOOP_INDEX/g,r);return s}function wd(i){let t=`precision ${i.precision} float;
	precision ${i.precision} int;
	precision ${i.precision} sampler2D;
	precision ${i.precision} samplerCube;
	precision ${i.precision} sampler3D;
	precision ${i.precision} sampler2DArray;
	precision ${i.precision} sampler2DShadow;
	precision ${i.precision} samplerCubeShadow;
	precision ${i.precision} sampler2DArrayShadow;
	precision ${i.precision} isampler2D;
	precision ${i.precision} isampler3D;
	precision ${i.precision} isamplerCube;
	precision ${i.precision} isampler2DArray;
	precision ${i.precision} usampler2D;
	precision ${i.precision} usampler3D;
	precision ${i.precision} usamplerCube;
	precision ${i.precision} usampler2DArray;
	`;return i.precision==="highp"?t+=`
#define HIGH_PRECISION`:i.precision==="mediump"?t+=`
#define MEDIUM_PRECISION`:i.precision==="lowp"&&(t+=`
#define LOW_PRECISION`),t}function Uy(i){let t="SHADOWMAP_TYPE_BASIC";return i.shadowMapType===ja?t="SHADOWMAP_TYPE_PCF":i.shadowMapType===Dh?t="SHADOWMAP_TYPE_PCF_SOFT":i.shadowMapType===Wi&&(t="SHADOWMAP_TYPE_VSM"),t}function Ny(i){let t="ENVMAP_TYPE_CUBE";if(i.envMap)switch(i.envMapMode){case Cr:case Ir:t="ENVMAP_TYPE_CUBE";break;case Qa:t="ENVMAP_TYPE_CUBE_UV";break}return t}function zy(i){let t="ENVMAP_MODE_REFLECTION";if(i.envMap)switch(i.envMapMode){case Ir:t="ENVMAP_MODE_REFRACTION";break}return t}function ky(i){let t="ENVMAP_BLENDING_NONE";if(i.envMap)switch(i.combine){case Wd:t="ENVMAP_BLENDING_MULTIPLY";break;case $p:t="ENVMAP_BLENDING_MIX";break;case Zp:t="ENVMAP_BLENDING_ADD";break}return t}function Fy(i){let t=i.envMapCubeUVHeight;if(t===null)return null;let e=Math.log2(t)-2,n=1/t;return{texelWidth:1/(3*Math.max(Math.pow(2,e),7*16)),texelHeight:n,maxMip:e}}function Oy(i,t,e,n){let s=i.getContext(),r=e.defines,o=e.vertexShader,a=e.fragmentShader,l=Uy(e),c=Ny(e),h=zy(e),u=ky(e),d=Fy(e),f=Ty(e),g=Ay(r),x=s.createProgram(),m,p,v=e.glslVersion?"#version "+e.glslVersion+`
`:"";e.isRawShaderMaterial?(m=["#define SHADER_TYPE "+e.shaderType,"#define SHADER_NAME "+e.shaderName,g].filter(fo).join(`
`),m.length>0&&(m+=`
`),p=["#define SHADER_TYPE "+e.shaderType,"#define SHADER_NAME "+e.shaderName,g].filter(fo).join(`
`),p.length>0&&(p+=`
`)):(m=[wd(e),"#define SHADER_TYPE "+e.shaderType,"#define SHADER_NAME "+e.shaderName,g,e.extensionClipCullDistance?"#define USE_CLIP_DISTANCE":"",e.batching?"#define USE_BATCHING":"",e.batchingColor?"#define USE_BATCHING_COLOR":"",e.instancing?"#define USE_INSTANCING":"",e.instancingColor?"#define USE_INSTANCING_COLOR":"",e.instancingMorph?"#define USE_INSTANCING_MORPH":"",e.useFog&&e.fog?"#define USE_FOG":"",e.useFog&&e.fogExp2?"#define FOG_EXP2":"",e.map?"#define USE_MAP":"",e.envMap?"#define USE_ENVMAP":"",e.envMap?"#define "+h:"",e.lightMap?"#define USE_LIGHTMAP":"",e.aoMap?"#define USE_AOMAP":"",e.bumpMap?"#define USE_BUMPMAP":"",e.normalMap?"#define USE_NORMALMAP":"",e.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",e.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",e.displacementMap?"#define USE_DISPLACEMENTMAP":"",e.emissiveMap?"#define USE_EMISSIVEMAP":"",e.anisotropy?"#define USE_ANISOTROPY":"",e.anisotropyMap?"#define USE_ANISOTROPYMAP":"",e.clearcoatMap?"#define USE_CLEARCOATMAP":"",e.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",e.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",e.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",e.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",e.specularMap?"#define USE_SPECULARMAP":"",e.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",e.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",e.roughnessMap?"#define USE_ROUGHNESSMAP":"",e.metalnessMap?"#define USE_METALNESSMAP":"",e.alphaMap?"#define USE_ALPHAMAP":"",e.alphaHash?"#define USE_ALPHAHASH":"",e.transmission?"#define USE_TRANSMISSION":"",e.transmissionMap?"#define USE_TRANSMISSIONMAP":"",e.thicknessMap?"#define USE_THICKNESSMAP":"",e.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",e.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",e.mapUv?"#define MAP_UV "+e.mapUv:"",e.alphaMapUv?"#define ALPHAMAP_UV "+e.alphaMapUv:"",e.lightMapUv?"#define LIGHTMAP_UV "+e.lightMapUv:"",e.aoMapUv?"#define AOMAP_UV "+e.aoMapUv:"",e.emissiveMapUv?"#define EMISSIVEMAP_UV "+e.emissiveMapUv:"",e.bumpMapUv?"#define BUMPMAP_UV "+e.bumpMapUv:"",e.normalMapUv?"#define NORMALMAP_UV "+e.normalMapUv:"",e.displacementMapUv?"#define DISPLACEMENTMAP_UV "+e.displacementMapUv:"",e.metalnessMapUv?"#define METALNESSMAP_UV "+e.metalnessMapUv:"",e.roughnessMapUv?"#define ROUGHNESSMAP_UV "+e.roughnessMapUv:"",e.anisotropyMapUv?"#define ANISOTROPYMAP_UV "+e.anisotropyMapUv:"",e.clearcoatMapUv?"#define CLEARCOATMAP_UV "+e.clearcoatMapUv:"",e.clearcoatNormalMapUv?"#define CLEARCOAT_NORMALMAP_UV "+e.clearcoatNormalMapUv:"",e.clearcoatRoughnessMapUv?"#define CLEARCOAT_ROUGHNESSMAP_UV "+e.clearcoatRoughnessMapUv:"",e.iridescenceMapUv?"#define IRIDESCENCEMAP_UV "+e.iridescenceMapUv:"",e.iridescenceThicknessMapUv?"#define IRIDESCENCE_THICKNESSMAP_UV "+e.iridescenceThicknessMapUv:"",e.sheenColorMapUv?"#define SHEEN_COLORMAP_UV "+e.sheenColorMapUv:"",e.sheenRoughnessMapUv?"#define SHEEN_ROUGHNESSMAP_UV "+e.sheenRoughnessMapUv:"",e.specularMapUv?"#define SPECULARMAP_UV "+e.specularMapUv:"",e.specularColorMapUv?"#define SPECULAR_COLORMAP_UV "+e.specularColorMapUv:"",e.specularIntensityMapUv?"#define SPECULAR_INTENSITYMAP_UV "+e.specularIntensityMapUv:"",e.transmissionMapUv?"#define TRANSMISSIONMAP_UV "+e.transmissionMapUv:"",e.thicknessMapUv?"#define THICKNESSMAP_UV "+e.thicknessMapUv:"",e.vertexTangents&&e.flatShading===!1?"#define USE_TANGENT":"",e.vertexColors?"#define USE_COLOR":"",e.vertexAlphas?"#define USE_COLOR_ALPHA":"",e.vertexUv1s?"#define USE_UV1":"",e.vertexUv2s?"#define USE_UV2":"",e.vertexUv3s?"#define USE_UV3":"",e.pointsUvs?"#define USE_POINTS_UV":"",e.flatShading?"#define FLAT_SHADED":"",e.skinning?"#define USE_SKINNING":"",e.morphTargets?"#define USE_MORPHTARGETS":"",e.morphNormals&&e.flatShading===!1?"#define USE_MORPHNORMALS":"",e.morphColors?"#define USE_MORPHCOLORS":"",e.morphTargetsCount>0?"#define MORPHTARGETS_TEXTURE_STRIDE "+e.morphTextureStride:"",e.morphTargetsCount>0?"#define MORPHTARGETS_COUNT "+e.morphTargetsCount:"",e.doubleSided?"#define DOUBLE_SIDED":"",e.flipSided?"#define FLIP_SIDED":"",e.shadowMapEnabled?"#define USE_SHADOWMAP":"",e.shadowMapEnabled?"#define "+l:"",e.sizeAttenuation?"#define USE_SIZEATTENUATION":"",e.numLightProbes>0?"#define USE_LIGHT_PROBES":"",e.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",e.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 modelMatrix;","uniform mat4 modelViewMatrix;","uniform mat4 projectionMatrix;","uniform mat4 viewMatrix;","uniform mat3 normalMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;","#ifdef USE_INSTANCING","	attribute mat4 instanceMatrix;","#endif","#ifdef USE_INSTANCING_COLOR","	attribute vec3 instanceColor;","#endif","#ifdef USE_INSTANCING_MORPH","	uniform sampler2D morphTexture;","#endif","attribute vec3 position;","attribute vec3 normal;","attribute vec2 uv;","#ifdef USE_UV1","	attribute vec2 uv1;","#endif","#ifdef USE_UV2","	attribute vec2 uv2;","#endif","#ifdef USE_UV3","	attribute vec2 uv3;","#endif","#ifdef USE_TANGENT","	attribute vec4 tangent;","#endif","#if defined( USE_COLOR_ALPHA )","	attribute vec4 color;","#elif defined( USE_COLOR )","	attribute vec3 color;","#endif","#ifdef USE_SKINNING","	attribute vec4 skinIndex;","	attribute vec4 skinWeight;","#endif",`
`].filter(fo).join(`
`),p=[wd(e),"#define SHADER_TYPE "+e.shaderType,"#define SHADER_NAME "+e.shaderName,g,e.useFog&&e.fog?"#define USE_FOG":"",e.useFog&&e.fogExp2?"#define FOG_EXP2":"",e.alphaToCoverage?"#define ALPHA_TO_COVERAGE":"",e.map?"#define USE_MAP":"",e.matcap?"#define USE_MATCAP":"",e.envMap?"#define USE_ENVMAP":"",e.envMap?"#define "+c:"",e.envMap?"#define "+h:"",e.envMap?"#define "+u:"",d?"#define CUBEUV_TEXEL_WIDTH "+d.texelWidth:"",d?"#define CUBEUV_TEXEL_HEIGHT "+d.texelHeight:"",d?"#define CUBEUV_MAX_MIP "+d.maxMip+".0":"",e.lightMap?"#define USE_LIGHTMAP":"",e.aoMap?"#define USE_AOMAP":"",e.bumpMap?"#define USE_BUMPMAP":"",e.normalMap?"#define USE_NORMALMAP":"",e.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",e.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",e.emissiveMap?"#define USE_EMISSIVEMAP":"",e.anisotropy?"#define USE_ANISOTROPY":"",e.anisotropyMap?"#define USE_ANISOTROPYMAP":"",e.clearcoat?"#define USE_CLEARCOAT":"",e.clearcoatMap?"#define USE_CLEARCOATMAP":"",e.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",e.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",e.dispersion?"#define USE_DISPERSION":"",e.iridescence?"#define USE_IRIDESCENCE":"",e.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",e.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",e.specularMap?"#define USE_SPECULARMAP":"",e.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",e.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",e.roughnessMap?"#define USE_ROUGHNESSMAP":"",e.metalnessMap?"#define USE_METALNESSMAP":"",e.alphaMap?"#define USE_ALPHAMAP":"",e.alphaTest?"#define USE_ALPHATEST":"",e.alphaHash?"#define USE_ALPHAHASH":"",e.sheen?"#define USE_SHEEN":"",e.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",e.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",e.transmission?"#define USE_TRANSMISSION":"",e.transmissionMap?"#define USE_TRANSMISSIONMAP":"",e.thicknessMap?"#define USE_THICKNESSMAP":"",e.vertexTangents&&e.flatShading===!1?"#define USE_TANGENT":"",e.vertexColors||e.instancingColor||e.batchingColor?"#define USE_COLOR":"",e.vertexAlphas?"#define USE_COLOR_ALPHA":"",e.vertexUv1s?"#define USE_UV1":"",e.vertexUv2s?"#define USE_UV2":"",e.vertexUv3s?"#define USE_UV3":"",e.pointsUvs?"#define USE_POINTS_UV":"",e.gradientMap?"#define USE_GRADIENTMAP":"",e.flatShading?"#define FLAT_SHADED":"",e.doubleSided?"#define DOUBLE_SIDED":"",e.flipSided?"#define FLIP_SIDED":"",e.shadowMapEnabled?"#define USE_SHADOWMAP":"",e.shadowMapEnabled?"#define "+l:"",e.premultipliedAlpha?"#define PREMULTIPLIED_ALPHA":"",e.numLightProbes>0?"#define USE_LIGHT_PROBES":"",e.decodeVideoTexture?"#define DECODE_VIDEO_TEXTURE":"",e.decodeVideoTextureEmissive?"#define DECODE_VIDEO_TEXTURE_EMISSIVE":"",e.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",e.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 viewMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;",e.toneMapping!==ds?"#define TONE_MAPPING":"",e.toneMapping!==ds?fe.tonemapping_pars_fragment:"",e.toneMapping!==ds?Sy("toneMapping",e.toneMapping):"",e.dithering?"#define DITHERING":"",e.opaque?"#define OPAQUE":"",fe.colorspace_pars_fragment,wy("linearToOutputTexel",e.outputColorSpace),Ey(),e.useDepthPacking?"#define DEPTH_PACKING "+e.depthPacking:"",`
`].filter(fo).join(`
`)),o=th(o),o=vd(o,e),o=bd(o,e),a=th(a),a=vd(a,e),a=bd(a,e),o=Md(o),a=Md(a),e.isRawShaderMaterial!==!0&&(v=`#version 300 es
`,m=[f,"#define attribute in","#define varying out","#define texture2D texture"].join(`
`)+`
`+m,p=["#define varying in",e.glslVersion===ku?"":"layout(location = 0) out highp vec4 pc_fragColor;",e.glslVersion===ku?"":"#define gl_FragColor pc_fragColor","#define gl_FragDepthEXT gl_FragDepth","#define texture2D texture","#define textureCube texture","#define texture2DProj textureProj","#define texture2DLodEXT textureLod","#define texture2DProjLodEXT textureProjLod","#define textureCubeLodEXT textureLod","#define texture2DGradEXT textureGrad","#define texture2DProjGradEXT textureProjGrad","#define textureCubeGradEXT textureGrad"].join(`
`)+`
`+p);let b=v+m+o,_=v+p+a,N=xd(s,s.VERTEX_SHADER,b),T=xd(s,s.FRAGMENT_SHADER,_);s.attachShader(x,N),s.attachShader(x,T),e.index0AttributeName!==void 0?s.bindAttribLocation(x,0,e.index0AttributeName):e.morphTargets===!0&&s.bindAttribLocation(x,0,"position"),s.linkProgram(x);function C(E){if(i.debug.checkShaderErrors){let k=s.getProgramInfoLog(x).trim(),F=s.getShaderInfoLog(N).trim(),H=s.getShaderInfoLog(T).trim(),$=!0,X=!0;if(s.getProgramParameter(x,s.LINK_STATUS)===!1)if($=!1,typeof i.debug.onShaderError=="function")i.debug.onShaderError(s,x,N,T);else{let lt=_d(s,N,"vertex"),Y=_d(s,T,"fragment");console.error("THREE.WebGLProgram: Shader Error "+s.getError()+" - VALIDATE_STATUS "+s.getProgramParameter(x,s.VALIDATE_STATUS)+`

Material Name: `+E.name+`
Material Type: `+E.type+`

Program Info Log: `+k+`
`+lt+`
`+Y)}else k!==""?console.warn("THREE.WebGLProgram: Program Info Log:",k):(F===""||H==="")&&(X=!1);X&&(E.diagnostics={runnable:$,programLog:k,vertexShader:{log:F,prefix:m},fragmentShader:{log:H,prefix:p}})}s.deleteShader(N),s.deleteShader(T),P=new Ar(s,x),M=Ry(s,x)}let P;this.getUniforms=function(){return P===void 0&&C(this),P};let M;this.getAttributes=function(){return M===void 0&&C(this),M};let y=e.rendererExtensionParallelShaderCompile===!1;return this.isReady=function(){return y===!1&&(y=s.getProgramParameter(x,_y)),y},this.destroy=function(){n.releaseStatesOfProgram(this),s.deleteProgram(x),this.program=void 0},this.type=e.shaderType,this.name=e.shaderName,this.id=vy++,this.cacheKey=t,this.usedTimes=1,this.program=x,this.vertexShader=N,this.fragmentShader=T,this}var By=0,eh=class{constructor(){this.shaderCache=new Map,this.materialCache=new Map}update(t){let e=t.vertexShader,n=t.fragmentShader,s=this._getShaderStage(e),r=this._getShaderStage(n),o=this._getShaderCacheForMaterial(t);return o.has(s)===!1&&(o.add(s),s.usedTimes++),o.has(r)===!1&&(o.add(r),r.usedTimes++),this}remove(t){let e=this.materialCache.get(t);for(let n of e)n.usedTimes--,n.usedTimes===0&&this.shaderCache.delete(n.code);return this.materialCache.delete(t),this}getVertexShaderID(t){return this._getShaderStage(t.vertexShader).id}getFragmentShaderID(t){return this._getShaderStage(t.fragmentShader).id}dispose(){this.shaderCache.clear(),this.materialCache.clear()}_getShaderCacheForMaterial(t){let e=this.materialCache,n=e.get(t);return n===void 0&&(n=new Set,e.set(t,n)),n}_getShaderStage(t){let e=this.shaderCache,n=e.get(t);return n===void 0&&(n=new nh(t),e.set(t,n)),n}},nh=class{constructor(t){this.id=By++,this.code=t,this.usedTimes=0}};function Hy(i,t,e,n,s,r,o){let a=new vo,l=new eh,c=new Set,h=[],u=s.logarithmicDepthBuffer,d=s.vertexTextures,f=s.precision,g={MeshDepthMaterial:"depth",MeshDistanceMaterial:"distanceRGBA",MeshNormalMaterial:"normal",MeshBasicMaterial:"basic",MeshLambertMaterial:"lambert",MeshPhongMaterial:"phong",MeshToonMaterial:"toon",MeshStandardMaterial:"physical",MeshPhysicalMaterial:"physical",MeshMatcapMaterial:"matcap",LineBasicMaterial:"basic",LineDashedMaterial:"dashed",PointsMaterial:"points",ShadowMaterial:"shadow",SpriteMaterial:"sprite"};function x(M){return c.add(M),M===0?"uv":`uv${M}`}function m(M,y,E,k,F){let H=k.fog,$=F.geometry,X=M.isMeshStandardMaterial?k.environment:null,lt=(M.isMeshStandardMaterial?e:t).get(M.envMap||X),Y=lt&&lt.mapping===Qa?lt.image.height:null,yt=g[M.type];M.precision!==null&&(f=s.getMaxPrecision(M.precision),f!==M.precision&&console.warn("THREE.WebGLProgram.getParameters:",M.precision,"not supported, using",f,"instead."));let Rt=$.morphAttributes.position||$.morphAttributes.normal||$.morphAttributes.color,kt=Rt!==void 0?Rt.length:0,le=0;$.morphAttributes.position!==void 0&&(le=1),$.morphAttributes.normal!==void 0&&(le=2),$.morphAttributes.color!==void 0&&(le=3);let Ce,j,ut,Ot;if(yt){let Ne=Ai[yt];Ce=Ne.vertexShader,j=Ne.fragmentShader}else Ce=M.vertexShader,j=M.fragmentShader,l.update(M),ut=l.getVertexShaderID(M),Ot=l.getFragmentShaderID(M);let pt=i.getRenderTarget(),Zt=i.state.buffers.depth.getReversed(),re=F.isInstancedMesh===!0,te=F.isBatchedMesh===!0,ve=!!M.map,et=!!M.matcap,ht=!!lt,D=!!M.aoMap,qt=!!M.lightMap,ot=!!M.bumpMap,Lt=!!M.normalMap,xt=!!M.displacementMap,Kt=!!M.emissiveMap,It=!!M.metalnessMap,R=!!M.roughnessMap,w=M.anisotropy>0,V=M.clearcoat>0,J=M.dispersion>0,st=M.iridescence>0,K=M.sheen>0,Bt=M.transmission>0,bt=w&&!!M.anisotropyMap,Pt=V&&!!M.clearcoatMap,ge=V&&!!M.clearcoatNormalMap,ct=V&&!!M.clearcoatRoughnessMap,Ut=st&&!!M.iridescenceMap,jt=st&&!!M.iridescenceThicknessMap,ie=K&&!!M.sheenColorMap,Nt=K&&!!M.sheenRoughnessMap,_e=!!M.specularMap,de=!!M.specularColorMap,He=!!M.specularIntensityMap,z=Bt&&!!M.transmissionMap,Mt=Bt&&!!M.thicknessMap,Z=!!M.gradientMap,tt=!!M.alphaMap,Tt=M.alphaTest>0,St=!!M.alphaHash,ce=!!M.extensions,Ke=ds;M.toneMapped&&(pt===null||pt.isXRRenderTarget===!0)&&(Ke=i.toneMapping);let Cn={shaderID:yt,shaderType:M.type,shaderName:M.name,vertexShader:Ce,fragmentShader:j,defines:M.defines,customVertexShaderID:ut,customFragmentShaderID:Ot,isRawShaderMaterial:M.isRawShaderMaterial===!0,glslVersion:M.glslVersion,precision:f,batching:te,batchingColor:te&&F._colorsTexture!==null,instancing:re,instancingColor:re&&F.instanceColor!==null,instancingMorph:re&&F.morphTexture!==null,supportsVertexTextures:d,outputColorSpace:pt===null?i.outputColorSpace:pt.isXRRenderTarget===!0?pt.texture.colorSpace:Vr,alphaToCoverage:!!M.alphaToCoverage,map:ve,matcap:et,envMap:ht,envMapMode:ht&&lt.mapping,envMapCubeUVHeight:Y,aoMap:D,lightMap:qt,bumpMap:ot,normalMap:Lt,displacementMap:d&&xt,emissiveMap:Kt,normalMapObjectSpace:Lt&&M.normalMapType===rm,normalMapTangentSpace:Lt&&M.normalMapType===Hh,metalnessMap:It,roughnessMap:R,anisotropy:w,anisotropyMap:bt,clearcoat:V,clearcoatMap:Pt,clearcoatNormalMap:ge,clearcoatRoughnessMap:ct,dispersion:J,iridescence:st,iridescenceMap:Ut,iridescenceThicknessMap:jt,sheen:K,sheenColorMap:ie,sheenRoughnessMap:Nt,specularMap:_e,specularColorMap:de,specularIntensityMap:He,transmission:Bt,transmissionMap:z,thicknessMap:Mt,gradientMap:Z,opaque:M.transparent===!1&&M.blending===us&&M.alphaToCoverage===!1,alphaMap:tt,alphaTest:Tt,alphaHash:St,combine:M.combine,mapUv:ve&&x(M.map.channel),aoMapUv:D&&x(M.aoMap.channel),lightMapUv:qt&&x(M.lightMap.channel),bumpMapUv:ot&&x(M.bumpMap.channel),normalMapUv:Lt&&x(M.normalMap.channel),displacementMapUv:xt&&x(M.displacementMap.channel),emissiveMapUv:Kt&&x(M.emissiveMap.channel),metalnessMapUv:It&&x(M.metalnessMap.channel),roughnessMapUv:R&&x(M.roughnessMap.channel),anisotropyMapUv:bt&&x(M.anisotropyMap.channel),clearcoatMapUv:Pt&&x(M.clearcoatMap.channel),clearcoatNormalMapUv:ge&&x(M.clearcoatNormalMap.channel),clearcoatRoughnessMapUv:ct&&x(M.clearcoatRoughnessMap.channel),iridescenceMapUv:Ut&&x(M.iridescenceMap.channel),iridescenceThicknessMapUv:jt&&x(M.iridescenceThicknessMap.channel),sheenColorMapUv:ie&&x(M.sheenColorMap.channel),sheenRoughnessMapUv:Nt&&x(M.sheenRoughnessMap.channel),specularMapUv:_e&&x(M.specularMap.channel),specularColorMapUv:de&&x(M.specularColorMap.channel),specularIntensityMapUv:He&&x(M.specularIntensityMap.channel),transmissionMapUv:z&&x(M.transmissionMap.channel),thicknessMapUv:Mt&&x(M.thicknessMap.channel),alphaMapUv:tt&&x(M.alphaMap.channel),vertexTangents:!!$.attributes.tangent&&(Lt||w),vertexColors:M.vertexColors,vertexAlphas:M.vertexColors===!0&&!!$.attributes.color&&$.attributes.color.itemSize===4,pointsUvs:F.isPoints===!0&&!!$.attributes.uv&&(ve||tt),fog:!!H,useFog:M.fog===!0,fogExp2:!!H&&H.isFogExp2,flatShading:M.flatShading===!0,sizeAttenuation:M.sizeAttenuation===!0,logarithmicDepthBuffer:u,reverseDepthBuffer:Zt,skinning:F.isSkinnedMesh===!0,morphTargets:$.morphAttributes.position!==void 0,morphNormals:$.morphAttributes.normal!==void 0,morphColors:$.morphAttributes.color!==void 0,morphTargetsCount:kt,morphTextureStride:le,numDirLights:y.directional.length,numPointLights:y.point.length,numSpotLights:y.spot.length,numSpotLightMaps:y.spotLightMap.length,numRectAreaLights:y.rectArea.length,numHemiLights:y.hemi.length,numDirLightShadows:y.directionalShadowMap.length,numPointLightShadows:y.pointShadowMap.length,numSpotLightShadows:y.spotShadowMap.length,numSpotLightShadowsWithMaps:y.numSpotLightShadowsWithMaps,numLightProbes:y.numLightProbes,numClippingPlanes:o.numPlanes,numClipIntersection:o.numIntersection,dithering:M.dithering,shadowMapEnabled:i.shadowMap.enabled&&E.length>0,shadowMapType:i.shadowMap.type,toneMapping:Ke,decodeVideoTexture:ve&&M.map.isVideoTexture===!0&&be.getTransfer(M.map.colorSpace)===ke,decodeVideoTextureEmissive:Kt&&M.emissiveMap.isVideoTexture===!0&&be.getTransfer(M.emissiveMap.colorSpace)===ke,premultipliedAlpha:M.premultipliedAlpha,doubleSided:M.side===qe,flipSided:M.side===ln,useDepthPacking:M.depthPacking>=0,depthPacking:M.depthPacking||0,index0AttributeName:M.index0AttributeName,extensionClipCullDistance:ce&&M.extensions.clipCullDistance===!0&&n.has("WEBGL_clip_cull_distance"),extensionMultiDraw:(ce&&M.extensions.multiDraw===!0||te)&&n.has("WEBGL_multi_draw"),rendererExtensionParallelShaderCompile:n.has("KHR_parallel_shader_compile"),customProgramCacheKey:M.customProgramCacheKey()};return Cn.vertexUv1s=c.has(1),Cn.vertexUv2s=c.has(2),Cn.vertexUv3s=c.has(3),c.clear(),Cn}function p(M){let y=[];if(M.shaderID?y.push(M.shaderID):(y.push(M.customVertexShaderID),y.push(M.customFragmentShaderID)),M.defines!==void 0)for(let E in M.defines)y.push(E),y.push(M.defines[E]);return M.isRawShaderMaterial===!1&&(v(y,M),b(y,M),y.push(i.outputColorSpace)),y.push(M.customProgramCacheKey),y.join()}function v(M,y){M.push(y.precision),M.push(y.outputColorSpace),M.push(y.envMapMode),M.push(y.envMapCubeUVHeight),M.push(y.mapUv),M.push(y.alphaMapUv),M.push(y.lightMapUv),M.push(y.aoMapUv),M.push(y.bumpMapUv),M.push(y.normalMapUv),M.push(y.displacementMapUv),M.push(y.emissiveMapUv),M.push(y.metalnessMapUv),M.push(y.roughnessMapUv),M.push(y.anisotropyMapUv),M.push(y.clearcoatMapUv),M.push(y.clearcoatNormalMapUv),M.push(y.clearcoatRoughnessMapUv),M.push(y.iridescenceMapUv),M.push(y.iridescenceThicknessMapUv),M.push(y.sheenColorMapUv),M.push(y.sheenRoughnessMapUv),M.push(y.specularMapUv),M.push(y.specularColorMapUv),M.push(y.specularIntensityMapUv),M.push(y.transmissionMapUv),M.push(y.thicknessMapUv),M.push(y.combine),M.push(y.fogExp2),M.push(y.sizeAttenuation),M.push(y.morphTargetsCount),M.push(y.morphAttributeCount),M.push(y.numDirLights),M.push(y.numPointLights),M.push(y.numSpotLights),M.push(y.numSpotLightMaps),M.push(y.numHemiLights),M.push(y.numRectAreaLights),M.push(y.numDirLightShadows),M.push(y.numPointLightShadows),M.push(y.numSpotLightShadows),M.push(y.numSpotLightShadowsWithMaps),M.push(y.numLightProbes),M.push(y.shadowMapType),M.push(y.toneMapping),M.push(y.numClippingPlanes),M.push(y.numClipIntersection),M.push(y.depthPacking)}function b(M,y){a.disableAll(),y.supportsVertexTextures&&a.enable(0),y.instancing&&a.enable(1),y.instancingColor&&a.enable(2),y.instancingMorph&&a.enable(3),y.matcap&&a.enable(4),y.envMap&&a.enable(5),y.normalMapObjectSpace&&a.enable(6),y.normalMapTangentSpace&&a.enable(7),y.clearcoat&&a.enable(8),y.iridescence&&a.enable(9),y.alphaTest&&a.enable(10),y.vertexColors&&a.enable(11),y.vertexAlphas&&a.enable(12),y.vertexUv1s&&a.enable(13),y.vertexUv2s&&a.enable(14),y.vertexUv3s&&a.enable(15),y.vertexTangents&&a.enable(16),y.anisotropy&&a.enable(17),y.alphaHash&&a.enable(18),y.batching&&a.enable(19),y.dispersion&&a.enable(20),y.batchingColor&&a.enable(21),M.push(a.mask),a.disableAll(),y.fog&&a.enable(0),y.useFog&&a.enable(1),y.flatShading&&a.enable(2),y.logarithmicDepthBuffer&&a.enable(3),y.reverseDepthBuffer&&a.enable(4),y.skinning&&a.enable(5),y.morphTargets&&a.enable(6),y.morphNormals&&a.enable(7),y.morphColors&&a.enable(8),y.premultipliedAlpha&&a.enable(9),y.shadowMapEnabled&&a.enable(10),y.doubleSided&&a.enable(11),y.flipSided&&a.enable(12),y.useDepthPacking&&a.enable(13),y.dithering&&a.enable(14),y.transmission&&a.enable(15),y.sheen&&a.enable(16),y.opaque&&a.enable(17),y.pointsUvs&&a.enable(18),y.decodeVideoTexture&&a.enable(19),y.decodeVideoTextureEmissive&&a.enable(20),y.alphaToCoverage&&a.enable(21),M.push(a.mask)}function _(M){let y=g[M.type],E;if(y){let k=Ai[y];E=Pm.clone(k.uniforms)}else E=M.uniforms;return E}function N(M,y){let E;for(let k=0,F=h.length;k<F;k++){let H=h[k];if(H.cacheKey===y){E=H,++E.usedTimes;break}}return E===void 0&&(E=new Oy(i,y,M,r),h.push(E)),E}function T(M){if(--M.usedTimes===0){let y=h.indexOf(M);h[y]=h[h.length-1],h.pop(),M.destroy()}}function C(M){l.remove(M)}function P(){l.dispose()}return{getParameters:m,getProgramCacheKey:p,getUniforms:_,acquireProgram:N,releaseProgram:T,releaseShaderCache:C,programs:h,dispose:P}}function Vy(){let i=new WeakMap;function t(o){return i.has(o)}function e(o){let a=i.get(o);return a===void 0&&(a={},i.set(o,a)),a}function n(o){i.delete(o)}function s(o,a,l){i.get(o)[a]=l}function r(){i=new WeakMap}return{has:t,get:e,remove:n,update:s,dispose:r}}function Gy(i,t){return i.groupOrder!==t.groupOrder?i.groupOrder-t.groupOrder:i.renderOrder!==t.renderOrder?i.renderOrder-t.renderOrder:i.material.id!==t.material.id?i.material.id-t.material.id:i.z!==t.z?i.z-t.z:i.id-t.id}function Sd(i,t){return i.groupOrder!==t.groupOrder?i.groupOrder-t.groupOrder:i.renderOrder!==t.renderOrder?i.renderOrder-t.renderOrder:i.z!==t.z?t.z-i.z:i.id-t.id}function Ed(){let i=[],t=0,e=[],n=[],s=[];function r(){t=0,e.length=0,n.length=0,s.length=0}function o(u,d,f,g,x,m){let p=i[t];return p===void 0?(p={id:u.id,object:u,geometry:d,material:f,groupOrder:g,renderOrder:u.renderOrder,z:x,group:m},i[t]=p):(p.id=u.id,p.object=u,p.geometry=d,p.material=f,p.groupOrder=g,p.renderOrder=u.renderOrder,p.z=x,p.group=m),t++,p}function a(u,d,f,g,x,m){let p=o(u,d,f,g,x,m);f.transmission>0?n.push(p):f.transparent===!0?s.push(p):e.push(p)}function l(u,d,f,g,x,m){let p=o(u,d,f,g,x,m);f.transmission>0?n.unshift(p):f.transparent===!0?s.unshift(p):e.unshift(p)}function c(u,d){e.length>1&&e.sort(u||Gy),n.length>1&&n.sort(d||Sd),s.length>1&&s.sort(d||Sd)}function h(){for(let u=t,d=i.length;u<d;u++){let f=i[u];if(f.id===null)break;f.id=null,f.object=null,f.geometry=null,f.material=null,f.group=null}}return{opaque:e,transmissive:n,transparent:s,init:r,push:a,unshift:l,finish:h,sort:c}}function Wy(){let i=new WeakMap;function t(n,s){let r=i.get(n),o;return r===void 0?(o=new Ed,i.set(n,[o])):s>=r.length?(o=new Ed,r.push(o)):o=r[s],o}function e(){i=new WeakMap}return{get:t,dispose:e}}function Xy(){let i={};return{get:function(t){if(i[t.id]!==void 0)return i[t.id];let e;switch(t.type){case"DirectionalLight":e={direction:new L,color:new $t};break;case"SpotLight":e={position:new L,direction:new L,color:new $t,distance:0,coneCos:0,penumbraCos:0,decay:0};break;case"PointLight":e={position:new L,color:new $t,distance:0,decay:0};break;case"HemisphereLight":e={direction:new L,skyColor:new $t,groundColor:new $t};break;case"RectAreaLight":e={color:new $t,position:new L,halfWidth:new L,halfHeight:new L};break}return i[t.id]=e,e}}}function qy(){let i={};return{get:function(t){if(i[t.id]!==void 0)return i[t.id];let e;switch(t.type){case"DirectionalLight":e={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new Q};break;case"SpotLight":e={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new Q};break;case"PointLight":e={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new Q,shadowCameraNear:1,shadowCameraFar:1e3};break}return i[t.id]=e,e}}}var Yy=0;function $y(i,t){return(t.castShadow?2:0)-(i.castShadow?2:0)+(t.map?1:0)-(i.map?1:0)}function Zy(i){let t=new Xy,e=qy(),n={version:0,hash:{directionalLength:-1,pointLength:-1,spotLength:-1,rectAreaLength:-1,hemiLength:-1,numDirectionalShadows:-1,numPointShadows:-1,numSpotShadows:-1,numSpotMaps:-1,numLightProbes:-1},ambient:[0,0,0],probe:[],directional:[],directionalShadow:[],directionalShadowMap:[],directionalShadowMatrix:[],spot:[],spotLightMap:[],spotShadow:[],spotShadowMap:[],spotLightMatrix:[],rectArea:[],rectAreaLTC1:null,rectAreaLTC2:null,point:[],pointShadow:[],pointShadowMap:[],pointShadowMatrix:[],hemi:[],numSpotLightShadowsWithMaps:0,numLightProbes:0};for(let c=0;c<9;c++)n.probe.push(new L);let s=new L,r=new ne,o=new ne;function a(c){let h=0,u=0,d=0;for(let M=0;M<9;M++)n.probe[M].set(0,0,0);let f=0,g=0,x=0,m=0,p=0,v=0,b=0,_=0,N=0,T=0,C=0;c.sort($y);for(let M=0,y=c.length;M<y;M++){let E=c[M],k=E.color,F=E.intensity,H=E.distance,$=E.shadow&&E.shadow.map?E.shadow.map.texture:null;if(E.isAmbientLight)h+=k.r*F,u+=k.g*F,d+=k.b*F;else if(E.isLightProbe){for(let X=0;X<9;X++)n.probe[X].addScaledVector(E.sh.coefficients[X],F);C++}else if(E.isDirectionalLight){let X=t.get(E);if(X.color.copy(E.color).multiplyScalar(E.intensity),E.castShadow){let lt=E.shadow,Y=e.get(E);Y.shadowIntensity=lt.intensity,Y.shadowBias=lt.bias,Y.shadowNormalBias=lt.normalBias,Y.shadowRadius=lt.radius,Y.shadowMapSize=lt.mapSize,n.directionalShadow[f]=Y,n.directionalShadowMap[f]=$,n.directionalShadowMatrix[f]=E.shadow.matrix,v++}n.directional[f]=X,f++}else if(E.isSpotLight){let X=t.get(E);X.position.setFromMatrixPosition(E.matrixWorld),X.color.copy(k).multiplyScalar(F),X.distance=H,X.coneCos=Math.cos(E.angle),X.penumbraCos=Math.cos(E.angle*(1-E.penumbra)),X.decay=E.decay,n.spot[x]=X;let lt=E.shadow;if(E.map&&(n.spotLightMap[N]=E.map,N++,lt.updateMatrices(E),E.castShadow&&T++),n.spotLightMatrix[x]=lt.matrix,E.castShadow){let Y=e.get(E);Y.shadowIntensity=lt.intensity,Y.shadowBias=lt.bias,Y.shadowNormalBias=lt.normalBias,Y.shadowRadius=lt.radius,Y.shadowMapSize=lt.mapSize,n.spotShadow[x]=Y,n.spotShadowMap[x]=$,_++}x++}else if(E.isRectAreaLight){let X=t.get(E);X.color.copy(k).multiplyScalar(F),X.halfWidth.set(E.width*.5,0,0),X.halfHeight.set(0,E.height*.5,0),n.rectArea[m]=X,m++}else if(E.isPointLight){let X=t.get(E);if(X.color.copy(E.color).multiplyScalar(E.intensity),X.distance=E.distance,X.decay=E.decay,E.castShadow){let lt=E.shadow,Y=e.get(E);Y.shadowIntensity=lt.intensity,Y.shadowBias=lt.bias,Y.shadowNormalBias=lt.normalBias,Y.shadowRadius=lt.radius,Y.shadowMapSize=lt.mapSize,Y.shadowCameraNear=lt.camera.near,Y.shadowCameraFar=lt.camera.far,n.pointShadow[g]=Y,n.pointShadowMap[g]=$,n.pointShadowMatrix[g]=E.shadow.matrix,b++}n.point[g]=X,g++}else if(E.isHemisphereLight){let X=t.get(E);X.skyColor.copy(E.color).multiplyScalar(F),X.groundColor.copy(E.groundColor).multiplyScalar(F),n.hemi[p]=X,p++}}m>0&&(i.has("OES_texture_float_linear")===!0?(n.rectAreaLTC1=vt.LTC_FLOAT_1,n.rectAreaLTC2=vt.LTC_FLOAT_2):(n.rectAreaLTC1=vt.LTC_HALF_1,n.rectAreaLTC2=vt.LTC_HALF_2)),n.ambient[0]=h,n.ambient[1]=u,n.ambient[2]=d;let P=n.hash;(P.directionalLength!==f||P.pointLength!==g||P.spotLength!==x||P.rectAreaLength!==m||P.hemiLength!==p||P.numDirectionalShadows!==v||P.numPointShadows!==b||P.numSpotShadows!==_||P.numSpotMaps!==N||P.numLightProbes!==C)&&(n.directional.length=f,n.spot.length=x,n.rectArea.length=m,n.point.length=g,n.hemi.length=p,n.directionalShadow.length=v,n.directionalShadowMap.length=v,n.pointShadow.length=b,n.pointShadowMap.length=b,n.spotShadow.length=_,n.spotShadowMap.length=_,n.directionalShadowMatrix.length=v,n.pointShadowMatrix.length=b,n.spotLightMatrix.length=_+N-T,n.spotLightMap.length=N,n.numSpotLightShadowsWithMaps=T,n.numLightProbes=C,P.directionalLength=f,P.pointLength=g,P.spotLength=x,P.rectAreaLength=m,P.hemiLength=p,P.numDirectionalShadows=v,P.numPointShadows=b,P.numSpotShadows=_,P.numSpotMaps=N,P.numLightProbes=C,n.version=Yy++)}function l(c,h){let u=0,d=0,f=0,g=0,x=0,m=h.matrixWorldInverse;for(let p=0,v=c.length;p<v;p++){let b=c[p];if(b.isDirectionalLight){let _=n.directional[u];_.direction.setFromMatrixPosition(b.matrixWorld),s.setFromMatrixPosition(b.target.matrixWorld),_.direction.sub(s),_.direction.transformDirection(m),u++}else if(b.isSpotLight){let _=n.spot[f];_.position.setFromMatrixPosition(b.matrixWorld),_.position.applyMatrix4(m),_.direction.setFromMatrixPosition(b.matrixWorld),s.setFromMatrixPosition(b.target.matrixWorld),_.direction.sub(s),_.direction.transformDirection(m),f++}else if(b.isRectAreaLight){let _=n.rectArea[g];_.position.setFromMatrixPosition(b.matrixWorld),_.position.applyMatrix4(m),o.identity(),r.copy(b.matrixWorld),r.premultiply(m),o.extractRotation(r),_.halfWidth.set(b.width*.5,0,0),_.halfHeight.set(0,b.height*.5,0),_.halfWidth.applyMatrix4(o),_.halfHeight.applyMatrix4(o),g++}else if(b.isPointLight){let _=n.point[d];_.position.setFromMatrixPosition(b.matrixWorld),_.position.applyMatrix4(m),d++}else if(b.isHemisphereLight){let _=n.hemi[x];_.direction.setFromMatrixPosition(b.matrixWorld),_.direction.transformDirection(m),x++}}}return{setup:a,setupView:l,state:n}}function Td(i){let t=new Zy(i),e=[],n=[];function s(h){c.camera=h,e.length=0,n.length=0}function r(h){e.push(h)}function o(h){n.push(h)}function a(){t.setup(e)}function l(h){t.setupView(e,h)}let c={lightsArray:e,shadowsArray:n,camera:null,lights:t,transmissionRenderTarget:{}};return{init:s,state:c,setupLights:a,setupLightsView:l,pushLight:r,pushShadow:o}}function Jy(i){let t=new WeakMap;function e(s,r=0){let o=t.get(s),a;return o===void 0?(a=new Td(i),t.set(s,[a])):r>=o.length?(a=new Td(i),o.push(a)):a=o[r],a}function n(){t=new WeakMap}return{get:e,dispose:n}}var ih=class extends Ii{static get type(){return"MeshDepthMaterial"}constructor(t){super(),this.isMeshDepthMaterial=!0,this.depthPacking=im,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.wireframe=!1,this.wireframeLinewidth=1,this.setValues(t)}copy(t){return super.copy(t),this.depthPacking=t.depthPacking,this.map=t.map,this.alphaMap=t.alphaMap,this.displacementMap=t.displacementMap,this.displacementScale=t.displacementScale,this.displacementBias=t.displacementBias,this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this}},sh=class extends Ii{static get type(){return"MeshDistanceMaterial"}constructor(t){super(),this.isMeshDistanceMaterial=!0,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.setValues(t)}copy(t){return super.copy(t),this.map=t.map,this.alphaMap=t.alphaMap,this.displacementMap=t.displacementMap,this.displacementScale=t.displacementScale,this.displacementBias=t.displacementBias,this}},Ky=`void main() {
	gl_Position = vec4( position, 1.0 );
}`,jy=`uniform sampler2D shadow_pass;
uniform vec2 resolution;
uniform float radius;
#include <packing>
void main() {
	const float samples = float( VSM_SAMPLES );
	float mean = 0.0;
	float squared_mean = 0.0;
	float uvStride = samples <= 1.0 ? 0.0 : 2.0 / ( samples - 1.0 );
	float uvStart = samples <= 1.0 ? 0.0 : - 1.0;
	for ( float i = 0.0; i < samples; i ++ ) {
		float uvOffset = uvStart + i * uvStride;
		#ifdef HORIZONTAL_PASS
			vec2 distribution = unpackRGBATo2Half( texture2D( shadow_pass, ( gl_FragCoord.xy + vec2( uvOffset, 0.0 ) * radius ) / resolution ) );
			mean += distribution.x;
			squared_mean += distribution.y * distribution.y + distribution.x * distribution.x;
		#else
			float depth = unpackRGBAToDepth( texture2D( shadow_pass, ( gl_FragCoord.xy + vec2( 0.0, uvOffset ) * radius ) / resolution ) );
			mean += depth;
			squared_mean += depth * depth;
		#endif
	}
	mean = mean / samples;
	squared_mean = squared_mean / samples;
	float std_dev = sqrt( squared_mean - mean * mean );
	gl_FragColor = pack2HalfToRGBA( vec2( mean, std_dev ) );
}`;function Qy(i,t,e){let n=new bo,s=new Q,r=new Q,o=new Le,a=new ih({depthPacking:sm}),l=new sh,c={},h=e.maxTextureSize,u={[ps]:ln,[ln]:ps,[qe]:qe},d=new Yn({defines:{VSM_SAMPLES:8},uniforms:{shadow_pass:{value:null},resolution:{value:new Q},radius:{value:4}},vertexShader:Ky,fragmentShader:jy}),f=d.clone();f.defines.HORIZONTAL_PASS=1;let g=new Oe;g.setAttribute("position",new we(new Float32Array([-1,-1,.5,3,-1,.5,-1,3,.5]),3));let x=new _t(g,d),m=this;this.enabled=!1,this.autoUpdate=!0,this.needsUpdate=!1,this.type=ja;let p=this.type;this.render=function(T,C,P){if(m.enabled===!1||m.autoUpdate===!1&&m.needsUpdate===!1||T.length===0)return;let M=i.getRenderTarget(),y=i.getActiveCubeFace(),E=i.getActiveMipmapLevel(),k=i.state;k.setBlending(hs),k.buffers.color.setClear(1,1,1,1),k.buffers.depth.setTest(!0),k.setScissorTest(!1);let F=p!==Wi&&this.type===Wi,H=p===Wi&&this.type!==Wi;for(let $=0,X=T.length;$<X;$++){let lt=T[$],Y=lt.shadow;if(Y===void 0){console.warn("THREE.WebGLShadowMap:",lt,"has no shadow.");continue}if(Y.autoUpdate===!1&&Y.needsUpdate===!1)continue;s.copy(Y.mapSize);let yt=Y.getFrameExtents();if(s.multiply(yt),r.copy(Y.mapSize),(s.x>h||s.y>h)&&(s.x>h&&(r.x=Math.floor(h/yt.x),s.x=r.x*yt.x,Y.mapSize.x=r.x),s.y>h&&(r.y=Math.floor(h/yt.y),s.y=r.y*yt.y,Y.mapSize.y=r.y)),Y.map===null||F===!0||H===!0){let kt=this.type!==Wi?{minFilter:kn,magFilter:kn}:{};Y.map!==null&&Y.map.dispose(),Y.map=new Ji(s.x,s.y,kt),Y.map.texture.name=lt.name+".shadowMap",Y.camera.updateProjectionMatrix()}i.setRenderTarget(Y.map),i.clear();let Rt=Y.getViewportCount();for(let kt=0;kt<Rt;kt++){let le=Y.getViewport(kt);o.set(r.x*le.x,r.y*le.y,r.x*le.z,r.y*le.w),k.viewport(o),Y.updateMatrices(lt,kt),n=Y.getFrustum(),_(C,P,Y.camera,lt,this.type)}Y.isPointLightShadow!==!0&&this.type===Wi&&v(Y,P),Y.needsUpdate=!1}p=this.type,m.needsUpdate=!1,i.setRenderTarget(M,y,E)};function v(T,C){let P=t.update(x);d.defines.VSM_SAMPLES!==T.blurSamples&&(d.defines.VSM_SAMPLES=T.blurSamples,f.defines.VSM_SAMPLES=T.blurSamples,d.needsUpdate=!0,f.needsUpdate=!0),T.mapPass===null&&(T.mapPass=new Ji(s.x,s.y)),d.uniforms.shadow_pass.value=T.map.texture,d.uniforms.resolution.value=T.mapSize,d.uniforms.radius.value=T.radius,i.setRenderTarget(T.mapPass),i.clear(),i.renderBufferDirect(C,null,P,d,x,null),f.uniforms.shadow_pass.value=T.mapPass.texture,f.uniforms.resolution.value=T.mapSize,f.uniforms.radius.value=T.radius,i.setRenderTarget(T.map),i.clear(),i.renderBufferDirect(C,null,P,f,x,null)}function b(T,C,P,M){let y=null,E=P.isPointLight===!0?T.customDistanceMaterial:T.customDepthMaterial;if(E!==void 0)y=E;else if(y=P.isPointLight===!0?l:a,i.localClippingEnabled&&C.clipShadows===!0&&Array.isArray(C.clippingPlanes)&&C.clippingPlanes.length!==0||C.displacementMap&&C.displacementScale!==0||C.alphaMap&&C.alphaTest>0||C.map&&C.alphaTest>0){let k=y.uuid,F=C.uuid,H=c[k];H===void 0&&(H={},c[k]=H);let $=H[F];$===void 0&&($=y.clone(),H[F]=$,C.addEventListener("dispose",N)),y=$}if(y.visible=C.visible,y.wireframe=C.wireframe,M===Wi?y.side=C.shadowSide!==null?C.shadowSide:C.side:y.side=C.shadowSide!==null?C.shadowSide:u[C.side],y.alphaMap=C.alphaMap,y.alphaTest=C.alphaTest,y.map=C.map,y.clipShadows=C.clipShadows,y.clippingPlanes=C.clippingPlanes,y.clipIntersection=C.clipIntersection,y.displacementMap=C.displacementMap,y.displacementScale=C.displacementScale,y.displacementBias=C.displacementBias,y.wireframeLinewidth=C.wireframeLinewidth,y.linewidth=C.linewidth,P.isPointLight===!0&&y.isMeshDistanceMaterial===!0){let k=i.properties.get(y);k.light=P}return y}function _(T,C,P,M,y){if(T.visible===!1)return;if(T.layers.test(C.layers)&&(T.isMesh||T.isLine||T.isPoints)&&(T.castShadow||T.receiveShadow&&y===Wi)&&(!T.frustumCulled||n.intersectsObject(T))){T.modelViewMatrix.multiplyMatrices(P.matrixWorldInverse,T.matrixWorld);let F=t.update(T),H=T.material;if(Array.isArray(H)){let $=F.groups;for(let X=0,lt=$.length;X<lt;X++){let Y=$[X],yt=H[Y.materialIndex];if(yt&&yt.visible){let Rt=b(T,yt,M,y);T.onBeforeShadow(i,T,C,P,F,Rt,Y),i.renderBufferDirect(P,null,F,Rt,T,Y),T.onAfterShadow(i,T,C,P,F,Rt,Y)}}}else if(H.visible){let $=b(T,H,M,y);T.onBeforeShadow(i,T,C,P,F,$,null),i.renderBufferDirect(P,null,F,$,T,null),T.onAfterShadow(i,T,C,P,F,$,null)}}let k=T.children;for(let F=0,H=k.length;F<H;F++)_(k[F],C,P,M,y)}function N(T){T.target.removeEventListener("dispose",N);for(let P in c){let M=c[P],y=T.target.uuid;y in M&&(M[y].dispose(),delete M[y])}}}var t_={[ac]:lc,[cc]:dc,[hc]:fc,[Rr]:uc,[lc]:ac,[dc]:cc,[fc]:hc,[uc]:Rr};function e_(i,t){function e(){let z=!1,Mt=new Le,Z=null,tt=new Le(0,0,0,0);return{setMask:function(Tt){Z!==Tt&&!z&&(i.colorMask(Tt,Tt,Tt,Tt),Z=Tt)},setLocked:function(Tt){z=Tt},setClear:function(Tt,St,ce,Ke,Cn){Cn===!0&&(Tt*=Ke,St*=Ke,ce*=Ke),Mt.set(Tt,St,ce,Ke),tt.equals(Mt)===!1&&(i.clearColor(Tt,St,ce,Ke),tt.copy(Mt))},reset:function(){z=!1,Z=null,tt.set(-1,0,0,0)}}}function n(){let z=!1,Mt=!1,Z=null,tt=null,Tt=null;return{setReversed:function(St){if(Mt!==St){let ce=t.get("EXT_clip_control");Mt?ce.clipControlEXT(ce.LOWER_LEFT_EXT,ce.ZERO_TO_ONE_EXT):ce.clipControlEXT(ce.LOWER_LEFT_EXT,ce.NEGATIVE_ONE_TO_ONE_EXT);let Ke=Tt;Tt=null,this.setClear(Ke)}Mt=St},getReversed:function(){return Mt},setTest:function(St){St?pt(i.DEPTH_TEST):Zt(i.DEPTH_TEST)},setMask:function(St){Z!==St&&!z&&(i.depthMask(St),Z=St)},setFunc:function(St){if(Mt&&(St=t_[St]),tt!==St){switch(St){case ac:i.depthFunc(i.NEVER);break;case lc:i.depthFunc(i.ALWAYS);break;case cc:i.depthFunc(i.LESS);break;case Rr:i.depthFunc(i.LEQUAL);break;case hc:i.depthFunc(i.EQUAL);break;case uc:i.depthFunc(i.GEQUAL);break;case dc:i.depthFunc(i.GREATER);break;case fc:i.depthFunc(i.NOTEQUAL);break;default:i.depthFunc(i.LEQUAL)}tt=St}},setLocked:function(St){z=St},setClear:function(St){Tt!==St&&(Mt&&(St=1-St),i.clearDepth(St),Tt=St)},reset:function(){z=!1,Z=null,tt=null,Tt=null,Mt=!1}}}function s(){let z=!1,Mt=null,Z=null,tt=null,Tt=null,St=null,ce=null,Ke=null,Cn=null;return{setTest:function(Ne){z||(Ne?pt(i.STENCIL_TEST):Zt(i.STENCIL_TEST))},setMask:function(Ne){Mt!==Ne&&!z&&(i.stencilMask(Ne),Mt=Ne)},setFunc:function(Ne,di,ki){(Z!==Ne||tt!==di||Tt!==ki)&&(i.stencilFunc(Ne,di,ki),Z=Ne,tt=di,Tt=ki)},setOp:function(Ne,di,ki){(St!==Ne||ce!==di||Ke!==ki)&&(i.stencilOp(Ne,di,ki),St=Ne,ce=di,Ke=ki)},setLocked:function(Ne){z=Ne},setClear:function(Ne){Cn!==Ne&&(i.clearStencil(Ne),Cn=Ne)},reset:function(){z=!1,Mt=null,Z=null,tt=null,Tt=null,St=null,ce=null,Ke=null,Cn=null}}}let r=new e,o=new n,a=new s,l=new WeakMap,c=new WeakMap,h={},u={},d=new WeakMap,f=[],g=null,x=!1,m=null,p=null,v=null,b=null,_=null,N=null,T=null,C=new $t(0,0,0),P=0,M=!1,y=null,E=null,k=null,F=null,H=null,$=i.getParameter(i.MAX_COMBINED_TEXTURE_IMAGE_UNITS),X=!1,lt=0,Y=i.getParameter(i.VERSION);Y.indexOf("WebGL")!==-1?(lt=parseFloat(/^WebGL (\d)/.exec(Y)[1]),X=lt>=1):Y.indexOf("OpenGL ES")!==-1&&(lt=parseFloat(/^OpenGL ES (\d)/.exec(Y)[1]),X=lt>=2);let yt=null,Rt={},kt=i.getParameter(i.SCISSOR_BOX),le=i.getParameter(i.VIEWPORT),Ce=new Le().fromArray(kt),j=new Le().fromArray(le);function ut(z,Mt,Z,tt){let Tt=new Uint8Array(4),St=i.createTexture();i.bindTexture(z,St),i.texParameteri(z,i.TEXTURE_MIN_FILTER,i.NEAREST),i.texParameteri(z,i.TEXTURE_MAG_FILTER,i.NEAREST);for(let ce=0;ce<Z;ce++)z===i.TEXTURE_3D||z===i.TEXTURE_2D_ARRAY?i.texImage3D(Mt,0,i.RGBA,1,1,tt,0,i.RGBA,i.UNSIGNED_BYTE,Tt):i.texImage2D(Mt+ce,0,i.RGBA,1,1,0,i.RGBA,i.UNSIGNED_BYTE,Tt);return St}let Ot={};Ot[i.TEXTURE_2D]=ut(i.TEXTURE_2D,i.TEXTURE_2D,1),Ot[i.TEXTURE_CUBE_MAP]=ut(i.TEXTURE_CUBE_MAP,i.TEXTURE_CUBE_MAP_POSITIVE_X,6),Ot[i.TEXTURE_2D_ARRAY]=ut(i.TEXTURE_2D_ARRAY,i.TEXTURE_2D_ARRAY,1,1),Ot[i.TEXTURE_3D]=ut(i.TEXTURE_3D,i.TEXTURE_3D,1,1),r.setClear(0,0,0,1),o.setClear(1),a.setClear(0),pt(i.DEPTH_TEST),o.setFunc(Rr),ot(!1),Lt(Iu),pt(i.CULL_FACE),D(hs);function pt(z){h[z]!==!0&&(i.enable(z),h[z]=!0)}function Zt(z){h[z]!==!1&&(i.disable(z),h[z]=!1)}function re(z,Mt){return u[z]!==Mt?(i.bindFramebuffer(z,Mt),u[z]=Mt,z===i.DRAW_FRAMEBUFFER&&(u[i.FRAMEBUFFER]=Mt),z===i.FRAMEBUFFER&&(u[i.DRAW_FRAMEBUFFER]=Mt),!0):!1}function te(z,Mt){let Z=f,tt=!1;if(z){Z=d.get(Mt),Z===void 0&&(Z=[],d.set(Mt,Z));let Tt=z.textures;if(Z.length!==Tt.length||Z[0]!==i.COLOR_ATTACHMENT0){for(let St=0,ce=Tt.length;St<ce;St++)Z[St]=i.COLOR_ATTACHMENT0+St;Z.length=Tt.length,tt=!0}}else Z[0]!==i.BACK&&(Z[0]=i.BACK,tt=!0);tt&&i.drawBuffers(Z)}function ve(z){return g!==z?(i.useProgram(z),g=z,!0):!1}let et={[zs]:i.FUNC_ADD,[Pp]:i.FUNC_SUBTRACT,[Lp]:i.FUNC_REVERSE_SUBTRACT};et[Dp]=i.MIN,et[Up]=i.MAX;let ht={[Np]:i.ZERO,[zp]:i.ONE,[kp]:i.SRC_COLOR,[rc]:i.SRC_ALPHA,[Gp]:i.SRC_ALPHA_SATURATE,[Hp]:i.DST_COLOR,[Op]:i.DST_ALPHA,[Fp]:i.ONE_MINUS_SRC_COLOR,[oc]:i.ONE_MINUS_SRC_ALPHA,[Vp]:i.ONE_MINUS_DST_COLOR,[Bp]:i.ONE_MINUS_DST_ALPHA,[Wp]:i.CONSTANT_COLOR,[Xp]:i.ONE_MINUS_CONSTANT_COLOR,[qp]:i.CONSTANT_ALPHA,[Yp]:i.ONE_MINUS_CONSTANT_ALPHA};function D(z,Mt,Z,tt,Tt,St,ce,Ke,Cn,Ne){if(z===hs){x===!0&&(Zt(i.BLEND),x=!1);return}if(x===!1&&(pt(i.BLEND),x=!0),z!==Ip){if(z!==m||Ne!==M){if((p!==zs||_!==zs)&&(i.blendEquation(i.FUNC_ADD),p=zs,_=zs),Ne)switch(z){case us:i.blendFuncSeparate(i.ONE,i.ONE_MINUS_SRC_ALPHA,i.ONE,i.ONE_MINUS_SRC_ALPHA);break;case bn:i.blendFunc(i.ONE,i.ONE);break;case Pu:i.blendFuncSeparate(i.ZERO,i.ONE_MINUS_SRC_COLOR,i.ZERO,i.ONE);break;case Lu:i.blendFuncSeparate(i.ZERO,i.SRC_COLOR,i.ZERO,i.SRC_ALPHA);break;default:console.error("THREE.WebGLState: Invalid blending: ",z);break}else switch(z){case us:i.blendFuncSeparate(i.SRC_ALPHA,i.ONE_MINUS_SRC_ALPHA,i.ONE,i.ONE_MINUS_SRC_ALPHA);break;case bn:i.blendFunc(i.SRC_ALPHA,i.ONE);break;case Pu:i.blendFuncSeparate(i.ZERO,i.ONE_MINUS_SRC_COLOR,i.ZERO,i.ONE);break;case Lu:i.blendFunc(i.ZERO,i.SRC_COLOR);break;default:console.error("THREE.WebGLState: Invalid blending: ",z);break}v=null,b=null,N=null,T=null,C.set(0,0,0),P=0,m=z,M=Ne}return}Tt=Tt||Mt,St=St||Z,ce=ce||tt,(Mt!==p||Tt!==_)&&(i.blendEquationSeparate(et[Mt],et[Tt]),p=Mt,_=Tt),(Z!==v||tt!==b||St!==N||ce!==T)&&(i.blendFuncSeparate(ht[Z],ht[tt],ht[St],ht[ce]),v=Z,b=tt,N=St,T=ce),(Ke.equals(C)===!1||Cn!==P)&&(i.blendColor(Ke.r,Ke.g,Ke.b,Cn),C.copy(Ke),P=Cn),m=z,M=!1}function qt(z,Mt){z.side===qe?Zt(i.CULL_FACE):pt(i.CULL_FACE);let Z=z.side===ln;Mt&&(Z=!Z),ot(Z),z.blending===us&&z.transparent===!1?D(hs):D(z.blending,z.blendEquation,z.blendSrc,z.blendDst,z.blendEquationAlpha,z.blendSrcAlpha,z.blendDstAlpha,z.blendColor,z.blendAlpha,z.premultipliedAlpha),o.setFunc(z.depthFunc),o.setTest(z.depthTest),o.setMask(z.depthWrite),r.setMask(z.colorWrite);let tt=z.stencilWrite;a.setTest(tt),tt&&(a.setMask(z.stencilWriteMask),a.setFunc(z.stencilFunc,z.stencilRef,z.stencilFuncMask),a.setOp(z.stencilFail,z.stencilZFail,z.stencilZPass)),Kt(z.polygonOffset,z.polygonOffsetFactor,z.polygonOffsetUnits),z.alphaToCoverage===!0?pt(i.SAMPLE_ALPHA_TO_COVERAGE):Zt(i.SAMPLE_ALPHA_TO_COVERAGE)}function ot(z){y!==z&&(z?i.frontFace(i.CW):i.frontFace(i.CCW),y=z)}function Lt(z){z!==Rp?(pt(i.CULL_FACE),z!==E&&(z===Iu?i.cullFace(i.BACK):z===Cp?i.cullFace(i.FRONT):i.cullFace(i.FRONT_AND_BACK))):Zt(i.CULL_FACE),E=z}function xt(z){z!==k&&(X&&i.lineWidth(z),k=z)}function Kt(z,Mt,Z){z?(pt(i.POLYGON_OFFSET_FILL),(F!==Mt||H!==Z)&&(i.polygonOffset(Mt,Z),F=Mt,H=Z)):Zt(i.POLYGON_OFFSET_FILL)}function It(z){z?pt(i.SCISSOR_TEST):Zt(i.SCISSOR_TEST)}function R(z){z===void 0&&(z=i.TEXTURE0+$-1),yt!==z&&(i.activeTexture(z),yt=z)}function w(z,Mt,Z){Z===void 0&&(yt===null?Z=i.TEXTURE0+$-1:Z=yt);let tt=Rt[Z];tt===void 0&&(tt={type:void 0,texture:void 0},Rt[Z]=tt),(tt.type!==z||tt.texture!==Mt)&&(yt!==Z&&(i.activeTexture(Z),yt=Z),i.bindTexture(z,Mt||Ot[z]),tt.type=z,tt.texture=Mt)}function V(){let z=Rt[yt];z!==void 0&&z.type!==void 0&&(i.bindTexture(z.type,null),z.type=void 0,z.texture=void 0)}function J(){try{i.compressedTexImage2D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function st(){try{i.compressedTexImage3D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function K(){try{i.texSubImage2D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function Bt(){try{i.texSubImage3D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function bt(){try{i.compressedTexSubImage2D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function Pt(){try{i.compressedTexSubImage3D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function ge(){try{i.texStorage2D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function ct(){try{i.texStorage3D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function Ut(){try{i.texImage2D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function jt(){try{i.texImage3D.apply(i,arguments)}catch(z){console.error("THREE.WebGLState:",z)}}function ie(z){Ce.equals(z)===!1&&(i.scissor(z.x,z.y,z.z,z.w),Ce.copy(z))}function Nt(z){j.equals(z)===!1&&(i.viewport(z.x,z.y,z.z,z.w),j.copy(z))}function _e(z,Mt){let Z=c.get(Mt);Z===void 0&&(Z=new WeakMap,c.set(Mt,Z));let tt=Z.get(z);tt===void 0&&(tt=i.getUniformBlockIndex(Mt,z.name),Z.set(z,tt))}function de(z,Mt){let tt=c.get(Mt).get(z);l.get(Mt)!==tt&&(i.uniformBlockBinding(Mt,tt,z.__bindingPointIndex),l.set(Mt,tt))}function He(){i.disable(i.BLEND),i.disable(i.CULL_FACE),i.disable(i.DEPTH_TEST),i.disable(i.POLYGON_OFFSET_FILL),i.disable(i.SCISSOR_TEST),i.disable(i.STENCIL_TEST),i.disable(i.SAMPLE_ALPHA_TO_COVERAGE),i.blendEquation(i.FUNC_ADD),i.blendFunc(i.ONE,i.ZERO),i.blendFuncSeparate(i.ONE,i.ZERO,i.ONE,i.ZERO),i.blendColor(0,0,0,0),i.colorMask(!0,!0,!0,!0),i.clearColor(0,0,0,0),i.depthMask(!0),i.depthFunc(i.LESS),o.setReversed(!1),i.clearDepth(1),i.stencilMask(4294967295),i.stencilFunc(i.ALWAYS,0,4294967295),i.stencilOp(i.KEEP,i.KEEP,i.KEEP),i.clearStencil(0),i.cullFace(i.BACK),i.frontFace(i.CCW),i.polygonOffset(0,0),i.activeTexture(i.TEXTURE0),i.bindFramebuffer(i.FRAMEBUFFER,null),i.bindFramebuffer(i.DRAW_FRAMEBUFFER,null),i.bindFramebuffer(i.READ_FRAMEBUFFER,null),i.useProgram(null),i.lineWidth(1),i.scissor(0,0,i.canvas.width,i.canvas.height),i.viewport(0,0,i.canvas.width,i.canvas.height),h={},yt=null,Rt={},u={},d=new WeakMap,f=[],g=null,x=!1,m=null,p=null,v=null,b=null,_=null,N=null,T=null,C=new $t(0,0,0),P=0,M=!1,y=null,E=null,k=null,F=null,H=null,Ce.set(0,0,i.canvas.width,i.canvas.height),j.set(0,0,i.canvas.width,i.canvas.height),r.reset(),o.reset(),a.reset()}return{buffers:{color:r,depth:o,stencil:a},enable:pt,disable:Zt,bindFramebuffer:re,drawBuffers:te,useProgram:ve,setBlending:D,setMaterial:qt,setFlipSided:ot,setCullFace:Lt,setLineWidth:xt,setPolygonOffset:Kt,setScissorTest:It,activeTexture:R,bindTexture:w,unbindTexture:V,compressedTexImage2D:J,compressedTexImage3D:st,texImage2D:Ut,texImage3D:jt,updateUBOMapping:_e,uniformBlockBinding:de,texStorage2D:ge,texStorage3D:ct,texSubImage2D:K,texSubImage3D:Bt,compressedTexSubImage2D:bt,compressedTexSubImage3D:Pt,scissor:ie,viewport:Nt,reset:He}}function Ad(i,t,e,n){let s=n_(n);switch(e){case Zd:return i*t;case Kd:return i*t;case jd:return i*t*2;case Uo:return i*t/s.components*s.byteLength;case Fh:return i*t/s.components*s.byteLength;case Qd:return i*t*2/s.components*s.byteLength;case Oh:return i*t*2/s.components*s.byteLength;case Jd:return i*t*3/s.components*s.byteLength;case ti:return i*t*4/s.components*s.byteLength;case Bh:return i*t*4/s.components*s.byteLength;case Ta:case Aa:return Math.floor((i+3)/4)*Math.floor((t+3)/4)*8;case Ra:case Ca:return Math.floor((i+3)/4)*Math.floor((t+3)/4)*16;case yc:case vc:return Math.max(i,16)*Math.max(t,8)/4;case xc:case _c:return Math.max(i,8)*Math.max(t,8)/2;case bc:case Mc:return Math.floor((i+3)/4)*Math.floor((t+3)/4)*8;case wc:return Math.floor((i+3)/4)*Math.floor((t+3)/4)*16;case Sc:return Math.floor((i+3)/4)*Math.floor((t+3)/4)*16;case Ec:return Math.floor((i+4)/5)*Math.floor((t+3)/4)*16;case Tc:return Math.floor((i+4)/5)*Math.floor((t+4)/5)*16;case Ac:return Math.floor((i+5)/6)*Math.floor((t+4)/5)*16;case Rc:return Math.floor((i+5)/6)*Math.floor((t+5)/6)*16;case Cc:return Math.floor((i+7)/8)*Math.floor((t+4)/5)*16;case Ic:return Math.floor((i+7)/8)*Math.floor((t+5)/6)*16;case Pc:return Math.floor((i+7)/8)*Math.floor((t+7)/8)*16;case Lc:return Math.floor((i+9)/10)*Math.floor((t+4)/5)*16;case Dc:return Math.floor((i+9)/10)*Math.floor((t+5)/6)*16;case Uc:return Math.floor((i+9)/10)*Math.floor((t+7)/8)*16;case Nc:return Math.floor((i+9)/10)*Math.floor((t+9)/10)*16;case zc:return Math.floor((i+11)/12)*Math.floor((t+9)/10)*16;case kc:return Math.floor((i+11)/12)*Math.floor((t+11)/12)*16;case Ia:case Fc:case Oc:return Math.ceil(i/4)*Math.ceil(t/4)*16;case tf:case Bc:return Math.ceil(i/4)*Math.ceil(t/4)*8;case Hc:case Vc:return Math.ceil(i/4)*Math.ceil(t/4)*16}throw new Error(`Unable to determine texture byte length for ${e} format.`)}function n_(i){switch(i){case Zi:case qd:return{byteLength:1,components:1};case xo:case Yd:case Do:return{byteLength:2,components:1};case zh:case kh:return{byteLength:2,components:4};case Hs:case Nh:case Ci:return{byteLength:4,components:1};case $d:return{byteLength:4,components:3}}throw new Error(`Unknown texture type ${i}.`)}function i_(i,t,e,n,s,r,o){let a=t.has("WEBGL_multisampled_render_to_texture")?t.get("WEBGL_multisampled_render_to_texture"):null,l=typeof navigator>"u"?!1:/OculusBrowser/g.test(navigator.userAgent),c=new Q,h=new WeakMap,u,d=new WeakMap,f=!1;try{f=typeof OffscreenCanvas<"u"&&new OffscreenCanvas(1,1).getContext("2d")!==null}catch{}function g(R,w){return f?new OffscreenCanvas(R,w):yo("canvas")}function x(R,w,V){let J=1,st=It(R);if((st.width>V||st.height>V)&&(J=V/Math.max(st.width,st.height)),J<1)if(typeof HTMLImageElement<"u"&&R instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&R instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&R instanceof ImageBitmap||typeof VideoFrame<"u"&&R instanceof VideoFrame){let K=Math.floor(J*st.width),Bt=Math.floor(J*st.height);u===void 0&&(u=g(K,Bt));let bt=w?g(K,Bt):u;return bt.width=K,bt.height=Bt,bt.getContext("2d").drawImage(R,0,0,K,Bt),console.warn("THREE.WebGLRenderer: Texture has been resized from ("+st.width+"x"+st.height+") to ("+K+"x"+Bt+")."),bt}else return"data"in R&&console.warn("THREE.WebGLRenderer: Image in DataTexture is too big ("+st.width+"x"+st.height+")."),R;return R}function m(R){return R.generateMipmaps}function p(R){i.generateMipmap(R)}function v(R){return R.isWebGLCubeRenderTarget?i.TEXTURE_CUBE_MAP:R.isWebGL3DRenderTarget?i.TEXTURE_3D:R.isWebGLArrayRenderTarget||R.isCompressedArrayTexture?i.TEXTURE_2D_ARRAY:i.TEXTURE_2D}function b(R,w,V,J,st=!1){if(R!==null){if(i[R]!==void 0)return i[R];console.warn("THREE.WebGLRenderer: Attempt to use non-existing WebGL internal format '"+R+"'")}let K=w;if(w===i.RED&&(V===i.FLOAT&&(K=i.R32F),V===i.HALF_FLOAT&&(K=i.R16F),V===i.UNSIGNED_BYTE&&(K=i.R8)),w===i.RED_INTEGER&&(V===i.UNSIGNED_BYTE&&(K=i.R8UI),V===i.UNSIGNED_SHORT&&(K=i.R16UI),V===i.UNSIGNED_INT&&(K=i.R32UI),V===i.BYTE&&(K=i.R8I),V===i.SHORT&&(K=i.R16I),V===i.INT&&(K=i.R32I)),w===i.RG&&(V===i.FLOAT&&(K=i.RG32F),V===i.HALF_FLOAT&&(K=i.RG16F),V===i.UNSIGNED_BYTE&&(K=i.RG8)),w===i.RG_INTEGER&&(V===i.UNSIGNED_BYTE&&(K=i.RG8UI),V===i.UNSIGNED_SHORT&&(K=i.RG16UI),V===i.UNSIGNED_INT&&(K=i.RG32UI),V===i.BYTE&&(K=i.RG8I),V===i.SHORT&&(K=i.RG16I),V===i.INT&&(K=i.RG32I)),w===i.RGB_INTEGER&&(V===i.UNSIGNED_BYTE&&(K=i.RGB8UI),V===i.UNSIGNED_SHORT&&(K=i.RGB16UI),V===i.UNSIGNED_INT&&(K=i.RGB32UI),V===i.BYTE&&(K=i.RGB8I),V===i.SHORT&&(K=i.RGB16I),V===i.INT&&(K=i.RGB32I)),w===i.RGBA_INTEGER&&(V===i.UNSIGNED_BYTE&&(K=i.RGBA8UI),V===i.UNSIGNED_SHORT&&(K=i.RGBA16UI),V===i.UNSIGNED_INT&&(K=i.RGBA32UI),V===i.BYTE&&(K=i.RGBA8I),V===i.SHORT&&(K=i.RGBA16I),V===i.INT&&(K=i.RGBA32I)),w===i.RGB&&V===i.UNSIGNED_INT_5_9_9_9_REV&&(K=i.RGB9_E5),w===i.RGBA){let Bt=st?tl:be.getTransfer(J);V===i.FLOAT&&(K=i.RGBA32F),V===i.HALF_FLOAT&&(K=i.RGBA16F),V===i.UNSIGNED_BYTE&&(K=Bt===ke?i.SRGB8_ALPHA8:i.RGBA8),V===i.UNSIGNED_SHORT_4_4_4_4&&(K=i.RGBA4),V===i.UNSIGNED_SHORT_5_5_5_1&&(K=i.RGB5_A1)}return(K===i.R16F||K===i.R32F||K===i.RG16F||K===i.RG32F||K===i.RGBA16F||K===i.RGBA32F)&&t.get("EXT_color_buffer_float"),K}function _(R,w){let V;return R?w===null||w===Hs||w===Pr?V=i.DEPTH24_STENCIL8:w===Ci?V=i.DEPTH32F_STENCIL8:w===xo&&(V=i.DEPTH24_STENCIL8,console.warn("DepthTexture: 16 bit depth attachment is not supported with stencil. Using 24-bit attachment.")):w===null||w===Hs||w===Pr?V=i.DEPTH_COMPONENT24:w===Ci?V=i.DEPTH_COMPONENT32F:w===xo&&(V=i.DEPTH_COMPONENT16),V}function N(R,w){return m(R)===!0||R.isFramebufferTexture&&R.minFilter!==kn&&R.minFilter!==oi?Math.log2(Math.max(w.width,w.height))+1:R.mipmaps!==void 0&&R.mipmaps.length>0?R.mipmaps.length:R.isCompressedTexture&&Array.isArray(R.image)?w.mipmaps.length:1}function T(R){let w=R.target;w.removeEventListener("dispose",T),P(w),w.isVideoTexture&&h.delete(w)}function C(R){let w=R.target;w.removeEventListener("dispose",C),y(w)}function P(R){let w=n.get(R);if(w.__webglInit===void 0)return;let V=R.source,J=d.get(V);if(J){let st=J[w.__cacheKey];st.usedTimes--,st.usedTimes===0&&M(R),Object.keys(J).length===0&&d.delete(V)}n.remove(R)}function M(R){let w=n.get(R);i.deleteTexture(w.__webglTexture);let V=R.source,J=d.get(V);delete J[w.__cacheKey],o.memory.textures--}function y(R){let w=n.get(R);if(R.depthTexture&&(R.depthTexture.dispose(),n.remove(R.depthTexture)),R.isWebGLCubeRenderTarget)for(let J=0;J<6;J++){if(Array.isArray(w.__webglFramebuffer[J]))for(let st=0;st<w.__webglFramebuffer[J].length;st++)i.deleteFramebuffer(w.__webglFramebuffer[J][st]);else i.deleteFramebuffer(w.__webglFramebuffer[J]);w.__webglDepthbuffer&&i.deleteRenderbuffer(w.__webglDepthbuffer[J])}else{if(Array.isArray(w.__webglFramebuffer))for(let J=0;J<w.__webglFramebuffer.length;J++)i.deleteFramebuffer(w.__webglFramebuffer[J]);else i.deleteFramebuffer(w.__webglFramebuffer);if(w.__webglDepthbuffer&&i.deleteRenderbuffer(w.__webglDepthbuffer),w.__webglMultisampledFramebuffer&&i.deleteFramebuffer(w.__webglMultisampledFramebuffer),w.__webglColorRenderbuffer)for(let J=0;J<w.__webglColorRenderbuffer.length;J++)w.__webglColorRenderbuffer[J]&&i.deleteRenderbuffer(w.__webglColorRenderbuffer[J]);w.__webglDepthRenderbuffer&&i.deleteRenderbuffer(w.__webglDepthRenderbuffer)}let V=R.textures;for(let J=0,st=V.length;J<st;J++){let K=n.get(V[J]);K.__webglTexture&&(i.deleteTexture(K.__webglTexture),o.memory.textures--),n.remove(V[J])}n.remove(R)}let E=0;function k(){E=0}function F(){let R=E;return R>=s.maxTextures&&console.warn("THREE.WebGLTextures: Trying to use "+R+" texture units while this GPU supports only "+s.maxTextures),E+=1,R}function H(R){let w=[];return w.push(R.wrapS),w.push(R.wrapT),w.push(R.wrapR||0),w.push(R.magFilter),w.push(R.minFilter),w.push(R.anisotropy),w.push(R.internalFormat),w.push(R.format),w.push(R.type),w.push(R.generateMipmaps),w.push(R.premultiplyAlpha),w.push(R.flipY),w.push(R.unpackAlignment),w.push(R.colorSpace),w.join()}function $(R,w){let V=n.get(R);if(R.isVideoTexture&&xt(R),R.isRenderTargetTexture===!1&&R.version>0&&V.__version!==R.version){let J=R.image;if(J===null)console.warn("THREE.WebGLRenderer: Texture marked for update but no image data found.");else if(J.complete===!1)console.warn("THREE.WebGLRenderer: Texture marked for update but image is incomplete");else{j(V,R,w);return}}e.bindTexture(i.TEXTURE_2D,V.__webglTexture,i.TEXTURE0+w)}function X(R,w){let V=n.get(R);if(R.version>0&&V.__version!==R.version){j(V,R,w);return}e.bindTexture(i.TEXTURE_2D_ARRAY,V.__webglTexture,i.TEXTURE0+w)}function lt(R,w){let V=n.get(R);if(R.version>0&&V.__version!==R.version){j(V,R,w);return}e.bindTexture(i.TEXTURE_3D,V.__webglTexture,i.TEXTURE0+w)}function Y(R,w){let V=n.get(R);if(R.version>0&&V.__version!==R.version){ut(V,R,w);return}e.bindTexture(i.TEXTURE_CUBE_MAP,V.__webglTexture,i.TEXTURE0+w)}let yt={[Bs]:i.REPEAT,[Fs]:i.CLAMP_TO_EDGE,[gc]:i.MIRRORED_REPEAT},Rt={[kn]:i.NEAREST,[nm]:i.NEAREST_MIPMAP_NEAREST,[Zo]:i.NEAREST_MIPMAP_LINEAR,[oi]:i.LINEAR,[wl]:i.LINEAR_MIPMAP_NEAREST,[Os]:i.LINEAR_MIPMAP_LINEAR},kt={[om]:i.NEVER,[dm]:i.ALWAYS,[am]:i.LESS,[ef]:i.LEQUAL,[lm]:i.EQUAL,[um]:i.GEQUAL,[cm]:i.GREATER,[hm]:i.NOTEQUAL};function le(R,w){if(w.type===Ci&&t.has("OES_texture_float_linear")===!1&&(w.magFilter===oi||w.magFilter===wl||w.magFilter===Zo||w.magFilter===Os||w.minFilter===oi||w.minFilter===wl||w.minFilter===Zo||w.minFilter===Os)&&console.warn("THREE.WebGLRenderer: Unable to use linear filtering with floating point textures. OES_texture_float_linear not supported on this device."),i.texParameteri(R,i.TEXTURE_WRAP_S,yt[w.wrapS]),i.texParameteri(R,i.TEXTURE_WRAP_T,yt[w.wrapT]),(R===i.TEXTURE_3D||R===i.TEXTURE_2D_ARRAY)&&i.texParameteri(R,i.TEXTURE_WRAP_R,yt[w.wrapR]),i.texParameteri(R,i.TEXTURE_MAG_FILTER,Rt[w.magFilter]),i.texParameteri(R,i.TEXTURE_MIN_FILTER,Rt[w.minFilter]),w.compareFunction&&(i.texParameteri(R,i.TEXTURE_COMPARE_MODE,i.COMPARE_REF_TO_TEXTURE),i.texParameteri(R,i.TEXTURE_COMPARE_FUNC,kt[w.compareFunction])),t.has("EXT_texture_filter_anisotropic")===!0){if(w.magFilter===kn||w.minFilter!==Zo&&w.minFilter!==Os||w.type===Ci&&t.has("OES_texture_float_linear")===!1)return;if(w.anisotropy>1||n.get(w).__currentAnisotropy){let V=t.get("EXT_texture_filter_anisotropic");i.texParameterf(R,V.TEXTURE_MAX_ANISOTROPY_EXT,Math.min(w.anisotropy,s.getMaxAnisotropy())),n.get(w).__currentAnisotropy=w.anisotropy}}}function Ce(R,w){let V=!1;R.__webglInit===void 0&&(R.__webglInit=!0,w.addEventListener("dispose",T));let J=w.source,st=d.get(J);st===void 0&&(st={},d.set(J,st));let K=H(w);if(K!==R.__cacheKey){st[K]===void 0&&(st[K]={texture:i.createTexture(),usedTimes:0},o.memory.textures++,V=!0),st[K].usedTimes++;let Bt=st[R.__cacheKey];Bt!==void 0&&(st[R.__cacheKey].usedTimes--,Bt.usedTimes===0&&M(w)),R.__cacheKey=K,R.__webglTexture=st[K].texture}return V}function j(R,w,V){let J=i.TEXTURE_2D;(w.isDataArrayTexture||w.isCompressedArrayTexture)&&(J=i.TEXTURE_2D_ARRAY),w.isData3DTexture&&(J=i.TEXTURE_3D);let st=Ce(R,w),K=w.source;e.bindTexture(J,R.__webglTexture,i.TEXTURE0+V);let Bt=n.get(K);if(K.version!==Bt.__version||st===!0){e.activeTexture(i.TEXTURE0+V);let bt=be.getPrimaries(be.workingColorSpace),Pt=w.colorSpace===ls?null:be.getPrimaries(w.colorSpace),ge=w.colorSpace===ls||bt===Pt?i.NONE:i.BROWSER_DEFAULT_WEBGL;i.pixelStorei(i.UNPACK_FLIP_Y_WEBGL,w.flipY),i.pixelStorei(i.UNPACK_PREMULTIPLY_ALPHA_WEBGL,w.premultiplyAlpha),i.pixelStorei(i.UNPACK_ALIGNMENT,w.unpackAlignment),i.pixelStorei(i.UNPACK_COLORSPACE_CONVERSION_WEBGL,ge);let ct=x(w.image,!1,s.maxTextureSize);ct=Kt(w,ct);let Ut=r.convert(w.format,w.colorSpace),jt=r.convert(w.type),ie=b(w.internalFormat,Ut,jt,w.colorSpace,w.isVideoTexture);le(J,w);let Nt,_e=w.mipmaps,de=w.isVideoTexture!==!0,He=Bt.__version===void 0||st===!0,z=K.dataReady,Mt=N(w,ct);if(w.isDepthTexture)ie=_(w.format===Lr,w.type),He&&(de?e.texStorage2D(i.TEXTURE_2D,1,ie,ct.width,ct.height):e.texImage2D(i.TEXTURE_2D,0,ie,ct.width,ct.height,0,Ut,jt,null));else if(w.isDataTexture)if(_e.length>0){de&&He&&e.texStorage2D(i.TEXTURE_2D,Mt,ie,_e[0].width,_e[0].height);for(let Z=0,tt=_e.length;Z<tt;Z++)Nt=_e[Z],de?z&&e.texSubImage2D(i.TEXTURE_2D,Z,0,0,Nt.width,Nt.height,Ut,jt,Nt.data):e.texImage2D(i.TEXTURE_2D,Z,ie,Nt.width,Nt.height,0,Ut,jt,Nt.data);w.generateMipmaps=!1}else de?(He&&e.texStorage2D(i.TEXTURE_2D,Mt,ie,ct.width,ct.height),z&&e.texSubImage2D(i.TEXTURE_2D,0,0,0,ct.width,ct.height,Ut,jt,ct.data)):e.texImage2D(i.TEXTURE_2D,0,ie,ct.width,ct.height,0,Ut,jt,ct.data);else if(w.isCompressedTexture)if(w.isCompressedArrayTexture){de&&He&&e.texStorage3D(i.TEXTURE_2D_ARRAY,Mt,ie,_e[0].width,_e[0].height,ct.depth);for(let Z=0,tt=_e.length;Z<tt;Z++)if(Nt=_e[Z],w.format!==ti)if(Ut!==null)if(de){if(z)if(w.layerUpdates.size>0){let Tt=Ad(Nt.width,Nt.height,w.format,w.type);for(let St of w.layerUpdates){let ce=Nt.data.subarray(St*Tt/Nt.data.BYTES_PER_ELEMENT,(St+1)*Tt/Nt.data.BYTES_PER_ELEMENT);e.compressedTexSubImage3D(i.TEXTURE_2D_ARRAY,Z,0,0,St,Nt.width,Nt.height,1,Ut,ce)}w.clearLayerUpdates()}else e.compressedTexSubImage3D(i.TEXTURE_2D_ARRAY,Z,0,0,0,Nt.width,Nt.height,ct.depth,Ut,Nt.data)}else e.compressedTexImage3D(i.TEXTURE_2D_ARRAY,Z,ie,Nt.width,Nt.height,ct.depth,0,Nt.data,0,0);else console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()");else de?z&&e.texSubImage3D(i.TEXTURE_2D_ARRAY,Z,0,0,0,Nt.width,Nt.height,ct.depth,Ut,jt,Nt.data):e.texImage3D(i.TEXTURE_2D_ARRAY,Z,ie,Nt.width,Nt.height,ct.depth,0,Ut,jt,Nt.data)}else{de&&He&&e.texStorage2D(i.TEXTURE_2D,Mt,ie,_e[0].width,_e[0].height);for(let Z=0,tt=_e.length;Z<tt;Z++)Nt=_e[Z],w.format!==ti?Ut!==null?de?z&&e.compressedTexSubImage2D(i.TEXTURE_2D,Z,0,0,Nt.width,Nt.height,Ut,Nt.data):e.compressedTexImage2D(i.TEXTURE_2D,Z,ie,Nt.width,Nt.height,0,Nt.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()"):de?z&&e.texSubImage2D(i.TEXTURE_2D,Z,0,0,Nt.width,Nt.height,Ut,jt,Nt.data):e.texImage2D(i.TEXTURE_2D,Z,ie,Nt.width,Nt.height,0,Ut,jt,Nt.data)}else if(w.isDataArrayTexture)if(de){if(He&&e.texStorage3D(i.TEXTURE_2D_ARRAY,Mt,ie,ct.width,ct.height,ct.depth),z)if(w.layerUpdates.size>0){let Z=Ad(ct.width,ct.height,w.format,w.type);for(let tt of w.layerUpdates){let Tt=ct.data.subarray(tt*Z/ct.data.BYTES_PER_ELEMENT,(tt+1)*Z/ct.data.BYTES_PER_ELEMENT);e.texSubImage3D(i.TEXTURE_2D_ARRAY,0,0,0,tt,ct.width,ct.height,1,Ut,jt,Tt)}w.clearLayerUpdates()}else e.texSubImage3D(i.TEXTURE_2D_ARRAY,0,0,0,0,ct.width,ct.height,ct.depth,Ut,jt,ct.data)}else e.texImage3D(i.TEXTURE_2D_ARRAY,0,ie,ct.width,ct.height,ct.depth,0,Ut,jt,ct.data);else if(w.isData3DTexture)de?(He&&e.texStorage3D(i.TEXTURE_3D,Mt,ie,ct.width,ct.height,ct.depth),z&&e.texSubImage3D(i.TEXTURE_3D,0,0,0,0,ct.width,ct.height,ct.depth,Ut,jt,ct.data)):e.texImage3D(i.TEXTURE_3D,0,ie,ct.width,ct.height,ct.depth,0,Ut,jt,ct.data);else if(w.isFramebufferTexture){if(He)if(de)e.texStorage2D(i.TEXTURE_2D,Mt,ie,ct.width,ct.height);else{let Z=ct.width,tt=ct.height;for(let Tt=0;Tt<Mt;Tt++)e.texImage2D(i.TEXTURE_2D,Tt,ie,Z,tt,0,Ut,jt,null),Z>>=1,tt>>=1}}else if(_e.length>0){if(de&&He){let Z=It(_e[0]);e.texStorage2D(i.TEXTURE_2D,Mt,ie,Z.width,Z.height)}for(let Z=0,tt=_e.length;Z<tt;Z++)Nt=_e[Z],de?z&&e.texSubImage2D(i.TEXTURE_2D,Z,0,0,Ut,jt,Nt):e.texImage2D(i.TEXTURE_2D,Z,ie,Ut,jt,Nt);w.generateMipmaps=!1}else if(de){if(He){let Z=It(ct);e.texStorage2D(i.TEXTURE_2D,Mt,ie,Z.width,Z.height)}z&&e.texSubImage2D(i.TEXTURE_2D,0,0,0,Ut,jt,ct)}else e.texImage2D(i.TEXTURE_2D,0,ie,Ut,jt,ct);m(w)&&p(J),Bt.__version=K.version,w.onUpdate&&w.onUpdate(w)}R.__version=w.version}function ut(R,w,V){if(w.image.length!==6)return;let J=Ce(R,w),st=w.source;e.bindTexture(i.TEXTURE_CUBE_MAP,R.__webglTexture,i.TEXTURE0+V);let K=n.get(st);if(st.version!==K.__version||J===!0){e.activeTexture(i.TEXTURE0+V);let Bt=be.getPrimaries(be.workingColorSpace),bt=w.colorSpace===ls?null:be.getPrimaries(w.colorSpace),Pt=w.colorSpace===ls||Bt===bt?i.NONE:i.BROWSER_DEFAULT_WEBGL;i.pixelStorei(i.UNPACK_FLIP_Y_WEBGL,w.flipY),i.pixelStorei(i.UNPACK_PREMULTIPLY_ALPHA_WEBGL,w.premultiplyAlpha),i.pixelStorei(i.UNPACK_ALIGNMENT,w.unpackAlignment),i.pixelStorei(i.UNPACK_COLORSPACE_CONVERSION_WEBGL,Pt);let ge=w.isCompressedTexture||w.image[0].isCompressedTexture,ct=w.image[0]&&w.image[0].isDataTexture,Ut=[];for(let tt=0;tt<6;tt++)!ge&&!ct?Ut[tt]=x(w.image[tt],!0,s.maxCubemapSize):Ut[tt]=ct?w.image[tt].image:w.image[tt],Ut[tt]=Kt(w,Ut[tt]);let jt=Ut[0],ie=r.convert(w.format,w.colorSpace),Nt=r.convert(w.type),_e=b(w.internalFormat,ie,Nt,w.colorSpace),de=w.isVideoTexture!==!0,He=K.__version===void 0||J===!0,z=st.dataReady,Mt=N(w,jt);le(i.TEXTURE_CUBE_MAP,w);let Z;if(ge){de&&He&&e.texStorage2D(i.TEXTURE_CUBE_MAP,Mt,_e,jt.width,jt.height);for(let tt=0;tt<6;tt++){Z=Ut[tt].mipmaps;for(let Tt=0;Tt<Z.length;Tt++){let St=Z[Tt];w.format!==ti?ie!==null?de?z&&e.compressedTexSubImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,Tt,0,0,St.width,St.height,ie,St.data):e.compressedTexImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,Tt,_e,St.width,St.height,0,St.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .setTextureCube()"):de?z&&e.texSubImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,Tt,0,0,St.width,St.height,ie,Nt,St.data):e.texImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,Tt,_e,St.width,St.height,0,ie,Nt,St.data)}}}else{if(Z=w.mipmaps,de&&He){Z.length>0&&Mt++;let tt=It(Ut[0]);e.texStorage2D(i.TEXTURE_CUBE_MAP,Mt,_e,tt.width,tt.height)}for(let tt=0;tt<6;tt++)if(ct){de?z&&e.texSubImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,0,0,0,Ut[tt].width,Ut[tt].height,ie,Nt,Ut[tt].data):e.texImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,0,_e,Ut[tt].width,Ut[tt].height,0,ie,Nt,Ut[tt].data);for(let Tt=0;Tt<Z.length;Tt++){let ce=Z[Tt].image[tt].image;de?z&&e.texSubImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,Tt+1,0,0,ce.width,ce.height,ie,Nt,ce.data):e.texImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,Tt+1,_e,ce.width,ce.height,0,ie,Nt,ce.data)}}else{de?z&&e.texSubImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,0,0,0,ie,Nt,Ut[tt]):e.texImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,0,_e,ie,Nt,Ut[tt]);for(let Tt=0;Tt<Z.length;Tt++){let St=Z[Tt];de?z&&e.texSubImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,Tt+1,0,0,ie,Nt,St.image[tt]):e.texImage2D(i.TEXTURE_CUBE_MAP_POSITIVE_X+tt,Tt+1,_e,ie,Nt,St.image[tt])}}}m(w)&&p(i.TEXTURE_CUBE_MAP),K.__version=st.version,w.onUpdate&&w.onUpdate(w)}R.__version=w.version}function Ot(R,w,V,J,st,K){let Bt=r.convert(V.format,V.colorSpace),bt=r.convert(V.type),Pt=b(V.internalFormat,Bt,bt,V.colorSpace),ge=n.get(w),ct=n.get(V);if(ct.__renderTarget=w,!ge.__hasExternalTextures){let Ut=Math.max(1,w.width>>K),jt=Math.max(1,w.height>>K);st===i.TEXTURE_3D||st===i.TEXTURE_2D_ARRAY?e.texImage3D(st,K,Pt,Ut,jt,w.depth,0,Bt,bt,null):e.texImage2D(st,K,Pt,Ut,jt,0,Bt,bt,null)}e.bindFramebuffer(i.FRAMEBUFFER,R),Lt(w)?a.framebufferTexture2DMultisampleEXT(i.FRAMEBUFFER,J,st,ct.__webglTexture,0,ot(w)):(st===i.TEXTURE_2D||st>=i.TEXTURE_CUBE_MAP_POSITIVE_X&&st<=i.TEXTURE_CUBE_MAP_NEGATIVE_Z)&&i.framebufferTexture2D(i.FRAMEBUFFER,J,st,ct.__webglTexture,K),e.bindFramebuffer(i.FRAMEBUFFER,null)}function pt(R,w,V){if(i.bindRenderbuffer(i.RENDERBUFFER,R),w.depthBuffer){let J=w.depthTexture,st=J&&J.isDepthTexture?J.type:null,K=_(w.stencilBuffer,st),Bt=w.stencilBuffer?i.DEPTH_STENCIL_ATTACHMENT:i.DEPTH_ATTACHMENT,bt=ot(w);Lt(w)?a.renderbufferStorageMultisampleEXT(i.RENDERBUFFER,bt,K,w.width,w.height):V?i.renderbufferStorageMultisample(i.RENDERBUFFER,bt,K,w.width,w.height):i.renderbufferStorage(i.RENDERBUFFER,K,w.width,w.height),i.framebufferRenderbuffer(i.FRAMEBUFFER,Bt,i.RENDERBUFFER,R)}else{let J=w.textures;for(let st=0;st<J.length;st++){let K=J[st],Bt=r.convert(K.format,K.colorSpace),bt=r.convert(K.type),Pt=b(K.internalFormat,Bt,bt,K.colorSpace),ge=ot(w);V&&Lt(w)===!1?i.renderbufferStorageMultisample(i.RENDERBUFFER,ge,Pt,w.width,w.height):Lt(w)?a.renderbufferStorageMultisampleEXT(i.RENDERBUFFER,ge,Pt,w.width,w.height):i.renderbufferStorage(i.RENDERBUFFER,Pt,w.width,w.height)}}i.bindRenderbuffer(i.RENDERBUFFER,null)}function Zt(R,w){if(w&&w.isWebGLCubeRenderTarget)throw new Error("Depth Texture with cube render targets is not supported");if(e.bindFramebuffer(i.FRAMEBUFFER,R),!(w.depthTexture&&w.depthTexture.isDepthTexture))throw new Error("renderTarget.depthTexture must be an instance of THREE.DepthTexture");let J=n.get(w.depthTexture);J.__renderTarget=w,(!J.__webglTexture||w.depthTexture.image.width!==w.width||w.depthTexture.image.height!==w.height)&&(w.depthTexture.image.width=w.width,w.depthTexture.image.height=w.height,w.depthTexture.needsUpdate=!0),$(w.depthTexture,0);let st=J.__webglTexture,K=ot(w);if(w.depthTexture.format===Er)Lt(w)?a.framebufferTexture2DMultisampleEXT(i.FRAMEBUFFER,i.DEPTH_ATTACHMENT,i.TEXTURE_2D,st,0,K):i.framebufferTexture2D(i.FRAMEBUFFER,i.DEPTH_ATTACHMENT,i.TEXTURE_2D,st,0);else if(w.depthTexture.format===Lr)Lt(w)?a.framebufferTexture2DMultisampleEXT(i.FRAMEBUFFER,i.DEPTH_STENCIL_ATTACHMENT,i.TEXTURE_2D,st,0,K):i.framebufferTexture2D(i.FRAMEBUFFER,i.DEPTH_STENCIL_ATTACHMENT,i.TEXTURE_2D,st,0);else throw new Error("Unknown depthTexture format")}function re(R){let w=n.get(R),V=R.isWebGLCubeRenderTarget===!0;if(w.__boundDepthTexture!==R.depthTexture){let J=R.depthTexture;if(w.__depthDisposeCallback&&w.__depthDisposeCallback(),J){let st=()=>{delete w.__boundDepthTexture,delete w.__depthDisposeCallback,J.removeEventListener("dispose",st)};J.addEventListener("dispose",st),w.__depthDisposeCallback=st}w.__boundDepthTexture=J}if(R.depthTexture&&!w.__autoAllocateDepthBuffer){if(V)throw new Error("target.depthTexture not supported in Cube render targets");Zt(w.__webglFramebuffer,R)}else if(V){w.__webglDepthbuffer=[];for(let J=0;J<6;J++)if(e.bindFramebuffer(i.FRAMEBUFFER,w.__webglFramebuffer[J]),w.__webglDepthbuffer[J]===void 0)w.__webglDepthbuffer[J]=i.createRenderbuffer(),pt(w.__webglDepthbuffer[J],R,!1);else{let st=R.stencilBuffer?i.DEPTH_STENCIL_ATTACHMENT:i.DEPTH_ATTACHMENT,K=w.__webglDepthbuffer[J];i.bindRenderbuffer(i.RENDERBUFFER,K),i.framebufferRenderbuffer(i.FRAMEBUFFER,st,i.RENDERBUFFER,K)}}else if(e.bindFramebuffer(i.FRAMEBUFFER,w.__webglFramebuffer),w.__webglDepthbuffer===void 0)w.__webglDepthbuffer=i.createRenderbuffer(),pt(w.__webglDepthbuffer,R,!1);else{let J=R.stencilBuffer?i.DEPTH_STENCIL_ATTACHMENT:i.DEPTH_ATTACHMENT,st=w.__webglDepthbuffer;i.bindRenderbuffer(i.RENDERBUFFER,st),i.framebufferRenderbuffer(i.FRAMEBUFFER,J,i.RENDERBUFFER,st)}e.bindFramebuffer(i.FRAMEBUFFER,null)}function te(R,w,V){let J=n.get(R);w!==void 0&&Ot(J.__webglFramebuffer,R,R.texture,i.COLOR_ATTACHMENT0,i.TEXTURE_2D,0),V!==void 0&&re(R)}function ve(R){let w=R.texture,V=n.get(R),J=n.get(w);R.addEventListener("dispose",C);let st=R.textures,K=R.isWebGLCubeRenderTarget===!0,Bt=st.length>1;if(Bt||(J.__webglTexture===void 0&&(J.__webglTexture=i.createTexture()),J.__version=w.version,o.memory.textures++),K){V.__webglFramebuffer=[];for(let bt=0;bt<6;bt++)if(w.mipmaps&&w.mipmaps.length>0){V.__webglFramebuffer[bt]=[];for(let Pt=0;Pt<w.mipmaps.length;Pt++)V.__webglFramebuffer[bt][Pt]=i.createFramebuffer()}else V.__webglFramebuffer[bt]=i.createFramebuffer()}else{if(w.mipmaps&&w.mipmaps.length>0){V.__webglFramebuffer=[];for(let bt=0;bt<w.mipmaps.length;bt++)V.__webglFramebuffer[bt]=i.createFramebuffer()}else V.__webglFramebuffer=i.createFramebuffer();if(Bt)for(let bt=0,Pt=st.length;bt<Pt;bt++){let ge=n.get(st[bt]);ge.__webglTexture===void 0&&(ge.__webglTexture=i.createTexture(),o.memory.textures++)}if(R.samples>0&&Lt(R)===!1){V.__webglMultisampledFramebuffer=i.createFramebuffer(),V.__webglColorRenderbuffer=[],e.bindFramebuffer(i.FRAMEBUFFER,V.__webglMultisampledFramebuffer);for(let bt=0;bt<st.length;bt++){let Pt=st[bt];V.__webglColorRenderbuffer[bt]=i.createRenderbuffer(),i.bindRenderbuffer(i.RENDERBUFFER,V.__webglColorRenderbuffer[bt]);let ge=r.convert(Pt.format,Pt.colorSpace),ct=r.convert(Pt.type),Ut=b(Pt.internalFormat,ge,ct,Pt.colorSpace,R.isXRRenderTarget===!0),jt=ot(R);i.renderbufferStorageMultisample(i.RENDERBUFFER,jt,Ut,R.width,R.height),i.framebufferRenderbuffer(i.FRAMEBUFFER,i.COLOR_ATTACHMENT0+bt,i.RENDERBUFFER,V.__webglColorRenderbuffer[bt])}i.bindRenderbuffer(i.RENDERBUFFER,null),R.depthBuffer&&(V.__webglDepthRenderbuffer=i.createRenderbuffer(),pt(V.__webglDepthRenderbuffer,R,!0)),e.bindFramebuffer(i.FRAMEBUFFER,null)}}if(K){e.bindTexture(i.TEXTURE_CUBE_MAP,J.__webglTexture),le(i.TEXTURE_CUBE_MAP,w);for(let bt=0;bt<6;bt++)if(w.mipmaps&&w.mipmaps.length>0)for(let Pt=0;Pt<w.mipmaps.length;Pt++)Ot(V.__webglFramebuffer[bt][Pt],R,w,i.COLOR_ATTACHMENT0,i.TEXTURE_CUBE_MAP_POSITIVE_X+bt,Pt);else Ot(V.__webglFramebuffer[bt],R,w,i.COLOR_ATTACHMENT0,i.TEXTURE_CUBE_MAP_POSITIVE_X+bt,0);m(w)&&p(i.TEXTURE_CUBE_MAP),e.unbindTexture()}else if(Bt){for(let bt=0,Pt=st.length;bt<Pt;bt++){let ge=st[bt],ct=n.get(ge);e.bindTexture(i.TEXTURE_2D,ct.__webglTexture),le(i.TEXTURE_2D,ge),Ot(V.__webglFramebuffer,R,ge,i.COLOR_ATTACHMENT0+bt,i.TEXTURE_2D,0),m(ge)&&p(i.TEXTURE_2D)}e.unbindTexture()}else{let bt=i.TEXTURE_2D;if((R.isWebGL3DRenderTarget||R.isWebGLArrayRenderTarget)&&(bt=R.isWebGL3DRenderTarget?i.TEXTURE_3D:i.TEXTURE_2D_ARRAY),e.bindTexture(bt,J.__webglTexture),le(bt,w),w.mipmaps&&w.mipmaps.length>0)for(let Pt=0;Pt<w.mipmaps.length;Pt++)Ot(V.__webglFramebuffer[Pt],R,w,i.COLOR_ATTACHMENT0,bt,Pt);else Ot(V.__webglFramebuffer,R,w,i.COLOR_ATTACHMENT0,bt,0);m(w)&&p(bt),e.unbindTexture()}R.depthBuffer&&re(R)}function et(R){let w=R.textures;for(let V=0,J=w.length;V<J;V++){let st=w[V];if(m(st)){let K=v(R),Bt=n.get(st).__webglTexture;e.bindTexture(K,Bt),p(K),e.unbindTexture()}}}let ht=[],D=[];function qt(R){if(R.samples>0){if(Lt(R)===!1){let w=R.textures,V=R.width,J=R.height,st=i.COLOR_BUFFER_BIT,K=R.stencilBuffer?i.DEPTH_STENCIL_ATTACHMENT:i.DEPTH_ATTACHMENT,Bt=n.get(R),bt=w.length>1;if(bt)for(let Pt=0;Pt<w.length;Pt++)e.bindFramebuffer(i.FRAMEBUFFER,Bt.__webglMultisampledFramebuffer),i.framebufferRenderbuffer(i.FRAMEBUFFER,i.COLOR_ATTACHMENT0+Pt,i.RENDERBUFFER,null),e.bindFramebuffer(i.FRAMEBUFFER,Bt.__webglFramebuffer),i.framebufferTexture2D(i.DRAW_FRAMEBUFFER,i.COLOR_ATTACHMENT0+Pt,i.TEXTURE_2D,null,0);e.bindFramebuffer(i.READ_FRAMEBUFFER,Bt.__webglMultisampledFramebuffer),e.bindFramebuffer(i.DRAW_FRAMEBUFFER,Bt.__webglFramebuffer);for(let Pt=0;Pt<w.length;Pt++){if(R.resolveDepthBuffer&&(R.depthBuffer&&(st|=i.DEPTH_BUFFER_BIT),R.stencilBuffer&&R.resolveStencilBuffer&&(st|=i.STENCIL_BUFFER_BIT)),bt){i.framebufferRenderbuffer(i.READ_FRAMEBUFFER,i.COLOR_ATTACHMENT0,i.RENDERBUFFER,Bt.__webglColorRenderbuffer[Pt]);let ge=n.get(w[Pt]).__webglTexture;i.framebufferTexture2D(i.DRAW_FRAMEBUFFER,i.COLOR_ATTACHMENT0,i.TEXTURE_2D,ge,0)}i.blitFramebuffer(0,0,V,J,0,0,V,J,st,i.NEAREST),l===!0&&(ht.length=0,D.length=0,ht.push(i.COLOR_ATTACHMENT0+Pt),R.depthBuffer&&R.resolveDepthBuffer===!1&&(ht.push(K),D.push(K),i.invalidateFramebuffer(i.DRAW_FRAMEBUFFER,D)),i.invalidateFramebuffer(i.READ_FRAMEBUFFER,ht))}if(e.bindFramebuffer(i.READ_FRAMEBUFFER,null),e.bindFramebuffer(i.DRAW_FRAMEBUFFER,null),bt)for(let Pt=0;Pt<w.length;Pt++){e.bindFramebuffer(i.FRAMEBUFFER,Bt.__webglMultisampledFramebuffer),i.framebufferRenderbuffer(i.FRAMEBUFFER,i.COLOR_ATTACHMENT0+Pt,i.RENDERBUFFER,Bt.__webglColorRenderbuffer[Pt]);let ge=n.get(w[Pt]).__webglTexture;e.bindFramebuffer(i.FRAMEBUFFER,Bt.__webglFramebuffer),i.framebufferTexture2D(i.DRAW_FRAMEBUFFER,i.COLOR_ATTACHMENT0+Pt,i.TEXTURE_2D,ge,0)}e.bindFramebuffer(i.DRAW_FRAMEBUFFER,Bt.__webglMultisampledFramebuffer)}else if(R.depthBuffer&&R.resolveDepthBuffer===!1&&l){let w=R.stencilBuffer?i.DEPTH_STENCIL_ATTACHMENT:i.DEPTH_ATTACHMENT;i.invalidateFramebuffer(i.DRAW_FRAMEBUFFER,[w])}}}function ot(R){return Math.min(s.maxSamples,R.samples)}function Lt(R){let w=n.get(R);return R.samples>0&&t.has("WEBGL_multisampled_render_to_texture")===!0&&w.__useRenderToTexture!==!1}function xt(R){let w=o.render.frame;h.get(R)!==w&&(h.set(R,w),R.update())}function Kt(R,w){let V=R.colorSpace,J=R.format,st=R.type;return R.isCompressedTexture===!0||R.isVideoTexture===!0||V!==Vr&&V!==ls&&(be.getTransfer(V)===ke?(J!==ti||st!==Zi)&&console.warn("THREE.WebGLTextures: sRGB encoded textures have to use RGBAFormat and UnsignedByteType."):console.error("THREE.WebGLTextures: Unsupported texture color space:",V)),w}function It(R){return typeof HTMLImageElement<"u"&&R instanceof HTMLImageElement?(c.width=R.naturalWidth||R.width,c.height=R.naturalHeight||R.height):typeof VideoFrame<"u"&&R instanceof VideoFrame?(c.width=R.displayWidth,c.height=R.displayHeight):(c.width=R.width,c.height=R.height),c}this.allocateTextureUnit=F,this.resetTextureUnits=k,this.setTexture2D=$,this.setTexture2DArray=X,this.setTexture3D=lt,this.setTextureCube=Y,this.rebindTextures=te,this.setupRenderTarget=ve,this.updateRenderTargetMipmap=et,this.updateMultisampleRenderTarget=qt,this.setupDepthRenderbuffer=re,this.setupFrameBufferTexture=Ot,this.useMultisampledRTT=Lt}function s_(i,t){function e(n,s=ls){let r,o=be.getTransfer(s);if(n===Zi)return i.UNSIGNED_BYTE;if(n===zh)return i.UNSIGNED_SHORT_4_4_4_4;if(n===kh)return i.UNSIGNED_SHORT_5_5_5_1;if(n===$d)return i.UNSIGNED_INT_5_9_9_9_REV;if(n===qd)return i.BYTE;if(n===Yd)return i.SHORT;if(n===xo)return i.UNSIGNED_SHORT;if(n===Nh)return i.INT;if(n===Hs)return i.UNSIGNED_INT;if(n===Ci)return i.FLOAT;if(n===Do)return i.HALF_FLOAT;if(n===Zd)return i.ALPHA;if(n===Jd)return i.RGB;if(n===ti)return i.RGBA;if(n===Kd)return i.LUMINANCE;if(n===jd)return i.LUMINANCE_ALPHA;if(n===Er)return i.DEPTH_COMPONENT;if(n===Lr)return i.DEPTH_STENCIL;if(n===Uo)return i.RED;if(n===Fh)return i.RED_INTEGER;if(n===Qd)return i.RG;if(n===Oh)return i.RG_INTEGER;if(n===Bh)return i.RGBA_INTEGER;if(n===Ta||n===Aa||n===Ra||n===Ca)if(o===ke)if(r=t.get("WEBGL_compressed_texture_s3tc_srgb"),r!==null){if(n===Ta)return r.COMPRESSED_SRGB_S3TC_DXT1_EXT;if(n===Aa)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT1_EXT;if(n===Ra)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT3_EXT;if(n===Ca)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT5_EXT}else return null;else if(r=t.get("WEBGL_compressed_texture_s3tc"),r!==null){if(n===Ta)return r.COMPRESSED_RGB_S3TC_DXT1_EXT;if(n===Aa)return r.COMPRESSED_RGBA_S3TC_DXT1_EXT;if(n===Ra)return r.COMPRESSED_RGBA_S3TC_DXT3_EXT;if(n===Ca)return r.COMPRESSED_RGBA_S3TC_DXT5_EXT}else return null;if(n===xc||n===yc||n===_c||n===vc)if(r=t.get("WEBGL_compressed_texture_pvrtc"),r!==null){if(n===xc)return r.COMPRESSED_RGB_PVRTC_4BPPV1_IMG;if(n===yc)return r.COMPRESSED_RGB_PVRTC_2BPPV1_IMG;if(n===_c)return r.COMPRESSED_RGBA_PVRTC_4BPPV1_IMG;if(n===vc)return r.COMPRESSED_RGBA_PVRTC_2BPPV1_IMG}else return null;if(n===bc||n===Mc||n===wc)if(r=t.get("WEBGL_compressed_texture_etc"),r!==null){if(n===bc||n===Mc)return o===ke?r.COMPRESSED_SRGB8_ETC2:r.COMPRESSED_RGB8_ETC2;if(n===wc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ETC2_EAC:r.COMPRESSED_RGBA8_ETC2_EAC}else return null;if(n===Sc||n===Ec||n===Tc||n===Ac||n===Rc||n===Cc||n===Ic||n===Pc||n===Lc||n===Dc||n===Uc||n===Nc||n===zc||n===kc)if(r=t.get("WEBGL_compressed_texture_astc"),r!==null){if(n===Sc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_4x4_KHR:r.COMPRESSED_RGBA_ASTC_4x4_KHR;if(n===Ec)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_5x4_KHR:r.COMPRESSED_RGBA_ASTC_5x4_KHR;if(n===Tc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_5x5_KHR:r.COMPRESSED_RGBA_ASTC_5x5_KHR;if(n===Ac)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_6x5_KHR:r.COMPRESSED_RGBA_ASTC_6x5_KHR;if(n===Rc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_6x6_KHR:r.COMPRESSED_RGBA_ASTC_6x6_KHR;if(n===Cc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x5_KHR:r.COMPRESSED_RGBA_ASTC_8x5_KHR;if(n===Ic)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x6_KHR:r.COMPRESSED_RGBA_ASTC_8x6_KHR;if(n===Pc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x8_KHR:r.COMPRESSED_RGBA_ASTC_8x8_KHR;if(n===Lc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x5_KHR:r.COMPRESSED_RGBA_ASTC_10x5_KHR;if(n===Dc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x6_KHR:r.COMPRESSED_RGBA_ASTC_10x6_KHR;if(n===Uc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x8_KHR:r.COMPRESSED_RGBA_ASTC_10x8_KHR;if(n===Nc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x10_KHR:r.COMPRESSED_RGBA_ASTC_10x10_KHR;if(n===zc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_12x10_KHR:r.COMPRESSED_RGBA_ASTC_12x10_KHR;if(n===kc)return o===ke?r.COMPRESSED_SRGB8_ALPHA8_ASTC_12x12_KHR:r.COMPRESSED_RGBA_ASTC_12x12_KHR}else return null;if(n===Ia||n===Fc||n===Oc)if(r=t.get("EXT_texture_compression_bptc"),r!==null){if(n===Ia)return o===ke?r.COMPRESSED_SRGB_ALPHA_BPTC_UNORM_EXT:r.COMPRESSED_RGBA_BPTC_UNORM_EXT;if(n===Fc)return r.COMPRESSED_RGB_BPTC_SIGNED_FLOAT_EXT;if(n===Oc)return r.COMPRESSED_RGB_BPTC_UNSIGNED_FLOAT_EXT}else return null;if(n===tf||n===Bc||n===Hc||n===Vc)if(r=t.get("EXT_texture_compression_rgtc"),r!==null){if(n===Ia)return r.COMPRESSED_RED_RGTC1_EXT;if(n===Bc)return r.COMPRESSED_SIGNED_RED_RGTC1_EXT;if(n===Hc)return r.COMPRESSED_RED_GREEN_RGTC2_EXT;if(n===Vc)return r.COMPRESSED_SIGNED_RED_GREEN_RGTC2_EXT}else return null;return n===Pr?i.UNSIGNED_INT_24_8:i[n]!==void 0?i[n]:null}return{convert:e}}var rh=class extends qn{constructor(t=[]){super(),this.isArrayCamera=!0,this.cameras=t}},At=class extends cn{constructor(){super(),this.isGroup=!0,this.type="Group"}},r_={type:"move"},po=class{constructor(){this._targetRay=null,this._grip=null,this._hand=null}getHandSpace(){return this._hand===null&&(this._hand=new At,this._hand.matrixAutoUpdate=!1,this._hand.visible=!1,this._hand.joints={},this._hand.inputState={pinching:!1}),this._hand}getTargetRaySpace(){return this._targetRay===null&&(this._targetRay=new At,this._targetRay.matrixAutoUpdate=!1,this._targetRay.visible=!1,this._targetRay.hasLinearVelocity=!1,this._targetRay.linearVelocity=new L,this._targetRay.hasAngularVelocity=!1,this._targetRay.angularVelocity=new L),this._targetRay}getGripSpace(){return this._grip===null&&(this._grip=new At,this._grip.matrixAutoUpdate=!1,this._grip.visible=!1,this._grip.hasLinearVelocity=!1,this._grip.linearVelocity=new L,this._grip.hasAngularVelocity=!1,this._grip.angularVelocity=new L),this._grip}dispatchEvent(t){return this._targetRay!==null&&this._targetRay.dispatchEvent(t),this._grip!==null&&this._grip.dispatchEvent(t),this._hand!==null&&this._hand.dispatchEvent(t),this}connect(t){if(t&&t.hand){let e=this._hand;if(e)for(let n of t.hand.values())this._getHandJoint(e,n)}return this.dispatchEvent({type:"connected",data:t}),this}disconnect(t){return this.dispatchEvent({type:"disconnected",data:t}),this._targetRay!==null&&(this._targetRay.visible=!1),this._grip!==null&&(this._grip.visible=!1),this._hand!==null&&(this._hand.visible=!1),this}update(t,e,n){let s=null,r=null,o=null,a=this._targetRay,l=this._grip,c=this._hand;if(t&&e.session.visibilityState!=="visible-blurred"){if(c&&t.hand){o=!0;for(let x of t.hand.values()){let m=e.getJointPose(x,n),p=this._getHandJoint(c,x);m!==null&&(p.matrix.fromArray(m.transform.matrix),p.matrix.decompose(p.position,p.rotation,p.scale),p.matrixWorldNeedsUpdate=!0,p.jointRadius=m.radius),p.visible=m!==null}let h=c.joints["index-finger-tip"],u=c.joints["thumb-tip"],d=h.position.distanceTo(u.position),f=.02,g=.005;c.inputState.pinching&&d>f+g?(c.inputState.pinching=!1,this.dispatchEvent({type:"pinchend",handedness:t.handedness,target:this})):!c.inputState.pinching&&d<=f-g&&(c.inputState.pinching=!0,this.dispatchEvent({type:"pinchstart",handedness:t.handedness,target:this}))}else l!==null&&t.gripSpace&&(r=e.getPose(t.gripSpace,n),r!==null&&(l.matrix.fromArray(r.transform.matrix),l.matrix.decompose(l.position,l.rotation,l.scale),l.matrixWorldNeedsUpdate=!0,r.linearVelocity?(l.hasLinearVelocity=!0,l.linearVelocity.copy(r.linearVelocity)):l.hasLinearVelocity=!1,r.angularVelocity?(l.hasAngularVelocity=!0,l.angularVelocity.copy(r.angularVelocity)):l.hasAngularVelocity=!1));a!==null&&(s=e.getPose(t.targetRaySpace,n),s===null&&r!==null&&(s=r),s!==null&&(a.matrix.fromArray(s.transform.matrix),a.matrix.decompose(a.position,a.rotation,a.scale),a.matrixWorldNeedsUpdate=!0,s.linearVelocity?(a.hasLinearVelocity=!0,a.linearVelocity.copy(s.linearVelocity)):a.hasLinearVelocity=!1,s.angularVelocity?(a.hasAngularVelocity=!0,a.angularVelocity.copy(s.angularVelocity)):a.hasAngularVelocity=!1,this.dispatchEvent(r_)))}return a!==null&&(a.visible=s!==null),l!==null&&(l.visible=r!==null),c!==null&&(c.visible=o!==null),this}_getHandJoint(t,e){if(t.joints[e.jointName]===void 0){let n=new At;n.matrixAutoUpdate=!1,n.visible=!1,t.joints[e.jointName]=n,t.add(n)}return t.joints[e.jointName]}},o_=`
void main() {

	gl_Position = vec4( position, 1.0 );

}`,a_=`
uniform sampler2DArray depthColor;
uniform float depthWidth;
uniform float depthHeight;

void main() {

	vec2 coord = vec2( gl_FragCoord.x / depthWidth, gl_FragCoord.y / depthHeight );

	if ( coord.x >= 1.0 ) {

		gl_FragDepth = texture( depthColor, vec3( coord.x - 1.0, coord.y, 1 ) ).r;

	} else {

		gl_FragDepth = texture( depthColor, vec3( coord.x, coord.y, 0 ) ).r;

	}

}`,oh=class{constructor(){this.texture=null,this.mesh=null,this.depthNear=0,this.depthFar=0}init(t,e,n){if(this.texture===null){let s=new Fn,r=t.properties.get(s);r.__webglTexture=e.texture,(e.depthNear!=n.depthNear||e.depthFar!=n.depthFar)&&(this.depthNear=e.depthNear,this.depthFar=e.depthFar),this.texture=s}}getMesh(t){if(this.texture!==null&&this.mesh===null){let e=t.cameras[0].viewport,n=new Yn({vertexShader:o_,fragmentShader:a_,uniforms:{depthColor:{value:this.texture},depthWidth:{value:e.z},depthHeight:{value:e.w}}});this.mesh=new _t(new Je(20,20),n)}return this.mesh}reset(){this.texture=null,this.mesh=null}getDepthTexture(){return this.texture}},ah=class extends ms{constructor(t,e){super();let n=this,s=null,r=1,o=null,a="local-floor",l=1,c=null,h=null,u=null,d=null,f=null,g=null,x=new oh,m=e.getContextAttributes(),p=null,v=null,b=[],_=[],N=new Q,T=null,C=new qn;C.viewport=new Le;let P=new qn;P.viewport=new Le;let M=[C,P],y=new rh,E=null,k=null;this.cameraAutoUpdate=!0,this.enabled=!1,this.isPresenting=!1,this.getController=function(j){let ut=b[j];return ut===void 0&&(ut=new po,b[j]=ut),ut.getTargetRaySpace()},this.getControllerGrip=function(j){let ut=b[j];return ut===void 0&&(ut=new po,b[j]=ut),ut.getGripSpace()},this.getHand=function(j){let ut=b[j];return ut===void 0&&(ut=new po,b[j]=ut),ut.getHandSpace()};function F(j){let ut=_.indexOf(j.inputSource);if(ut===-1)return;let Ot=b[ut];Ot!==void 0&&(Ot.update(j.inputSource,j.frame,c||o),Ot.dispatchEvent({type:j.type,data:j.inputSource}))}function H(){s.removeEventListener("select",F),s.removeEventListener("selectstart",F),s.removeEventListener("selectend",F),s.removeEventListener("squeeze",F),s.removeEventListener("squeezestart",F),s.removeEventListener("squeezeend",F),s.removeEventListener("end",H),s.removeEventListener("inputsourceschange",$);for(let j=0;j<b.length;j++){let ut=_[j];ut!==null&&(_[j]=null,b[j].disconnect(ut))}E=null,k=null,x.reset(),t.setRenderTarget(p),f=null,d=null,u=null,s=null,v=null,Ce.stop(),n.isPresenting=!1,t.setPixelRatio(T),t.setSize(N.width,N.height,!1),n.dispatchEvent({type:"sessionend"})}this.setFramebufferScaleFactor=function(j){r=j,n.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change framebuffer scale while presenting.")},this.setReferenceSpaceType=function(j){a=j,n.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change reference space type while presenting.")},this.getReferenceSpace=function(){return c||o},this.setReferenceSpace=function(j){c=j},this.getBaseLayer=function(){return d!==null?d:f},this.getBinding=function(){return u},this.getFrame=function(){return g},this.getSession=function(){return s},this.setSession=async function(j){if(s=j,s!==null){if(p=t.getRenderTarget(),s.addEventListener("select",F),s.addEventListener("selectstart",F),s.addEventListener("selectend",F),s.addEventListener("squeeze",F),s.addEventListener("squeezestart",F),s.addEventListener("squeezeend",F),s.addEventListener("end",H),s.addEventListener("inputsourceschange",$),m.xrCompatible!==!0&&await e.makeXRCompatible(),T=t.getPixelRatio(),t.getSize(N),s.renderState.layers===void 0){let ut={antialias:m.antialias,alpha:!0,depth:m.depth,stencil:m.stencil,framebufferScaleFactor:r};f=new XRWebGLLayer(s,e,ut),s.updateRenderState({baseLayer:f}),t.setPixelRatio(1),t.setSize(f.framebufferWidth,f.framebufferHeight,!1),v=new Ji(f.framebufferWidth,f.framebufferHeight,{format:ti,type:Zi,colorSpace:t.outputColorSpace,stencilBuffer:m.stencil})}else{let ut=null,Ot=null,pt=null;m.depth&&(pt=m.stencil?e.DEPTH24_STENCIL8:e.DEPTH_COMPONENT24,ut=m.stencil?Lr:Er,Ot=m.stencil?Pr:Hs);let Zt={colorFormat:e.RGBA8,depthFormat:pt,scaleFactor:r};u=new XRWebGLBinding(s,e),d=u.createProjectionLayer(Zt),s.updateRenderState({layers:[d]}),t.setPixelRatio(1),t.setSize(d.textureWidth,d.textureHeight,!1),v=new Ji(d.textureWidth,d.textureHeight,{format:ti,type:Zi,depthTexture:new Oa(d.textureWidth,d.textureHeight,Ot,void 0,void 0,void 0,void 0,void 0,void 0,ut),stencilBuffer:m.stencil,colorSpace:t.outputColorSpace,samples:m.antialias?4:0,resolveDepthBuffer:d.ignoreDepthValues===!1})}v.isXRRenderTarget=!0,this.setFoveation(l),c=null,o=await s.requestReferenceSpace(a),Ce.setContext(s),Ce.start(),n.isPresenting=!0,n.dispatchEvent({type:"sessionstart"})}},this.getEnvironmentBlendMode=function(){if(s!==null)return s.environmentBlendMode},this.getDepthTexture=function(){return x.getDepthTexture()};function $(j){for(let ut=0;ut<j.removed.length;ut++){let Ot=j.removed[ut],pt=_.indexOf(Ot);pt>=0&&(_[pt]=null,b[pt].disconnect(Ot))}for(let ut=0;ut<j.added.length;ut++){let Ot=j.added[ut],pt=_.indexOf(Ot);if(pt===-1){for(let re=0;re<b.length;re++)if(re>=_.length){_.push(Ot),pt=re;break}else if(_[re]===null){_[re]=Ot,pt=re;break}if(pt===-1)break}let Zt=b[pt];Zt&&Zt.connect(Ot)}}let X=new L,lt=new L;function Y(j,ut,Ot){X.setFromMatrixPosition(ut.matrixWorld),lt.setFromMatrixPosition(Ot.matrixWorld);let pt=X.distanceTo(lt),Zt=ut.projectionMatrix.elements,re=Ot.projectionMatrix.elements,te=Zt[14]/(Zt[10]-1),ve=Zt[14]/(Zt[10]+1),et=(Zt[9]+1)/Zt[5],ht=(Zt[9]-1)/Zt[5],D=(Zt[8]-1)/Zt[0],qt=(re[8]+1)/re[0],ot=te*D,Lt=te*qt,xt=pt/(-D+qt),Kt=xt*-D;if(ut.matrixWorld.decompose(j.position,j.quaternion,j.scale),j.translateX(Kt),j.translateZ(xt),j.matrixWorld.compose(j.position,j.quaternion,j.scale),j.matrixWorldInverse.copy(j.matrixWorld).invert(),Zt[10]===-1)j.projectionMatrix.copy(ut.projectionMatrix),j.projectionMatrixInverse.copy(ut.projectionMatrixInverse);else{let It=te+xt,R=ve+xt,w=ot-Kt,V=Lt+(pt-Kt),J=et*ve/R*It,st=ht*ve/R*It;j.projectionMatrix.makePerspective(w,V,J,st,It,R),j.projectionMatrixInverse.copy(j.projectionMatrix).invert()}}function yt(j,ut){ut===null?j.matrixWorld.copy(j.matrix):j.matrixWorld.multiplyMatrices(ut.matrixWorld,j.matrix),j.matrixWorldInverse.copy(j.matrixWorld).invert()}this.updateCamera=function(j){if(s===null)return;let ut=j.near,Ot=j.far;x.texture!==null&&(x.depthNear>0&&(ut=x.depthNear),x.depthFar>0&&(Ot=x.depthFar)),y.near=P.near=C.near=ut,y.far=P.far=C.far=Ot,(E!==y.near||k!==y.far)&&(s.updateRenderState({depthNear:y.near,depthFar:y.far}),E=y.near,k=y.far),C.layers.mask=j.layers.mask|2,P.layers.mask=j.layers.mask|4,y.layers.mask=C.layers.mask|P.layers.mask;let pt=j.parent,Zt=y.cameras;yt(y,pt);for(let re=0;re<Zt.length;re++)yt(Zt[re],pt);Zt.length===2?Y(y,C,P):y.projectionMatrix.copy(C.projectionMatrix),Rt(j,y,pt)};function Rt(j,ut,Ot){Ot===null?j.matrix.copy(ut.matrixWorld):(j.matrix.copy(Ot.matrixWorld),j.matrix.invert(),j.matrix.multiply(ut.matrixWorld)),j.matrix.decompose(j.position,j.quaternion,j.scale),j.updateMatrixWorld(!0),j.projectionMatrix.copy(ut.projectionMatrix),j.projectionMatrixInverse.copy(ut.projectionMatrixInverse),j.isPerspectiveCamera&&(j.fov=Xc*2*Math.atan(1/j.projectionMatrix.elements[5]),j.zoom=1)}this.getCamera=function(){return y},this.getFoveation=function(){if(!(d===null&&f===null))return l},this.setFoveation=function(j){l=j,d!==null&&(d.fixedFoveation=j),f!==null&&f.fixedFoveation!==void 0&&(f.fixedFoveation=j)},this.hasDepthSensing=function(){return x.texture!==null},this.getDepthSensingMesh=function(){return x.getMesh(y)};let kt=null;function le(j,ut){if(h=ut.getViewerPose(c||o),g=ut,h!==null){let Ot=h.views;f!==null&&(t.setRenderTargetFramebuffer(v,f.framebuffer),t.setRenderTarget(v));let pt=!1;Ot.length!==y.cameras.length&&(y.cameras.length=0,pt=!0);for(let re=0;re<Ot.length;re++){let te=Ot[re],ve=null;if(f!==null)ve=f.getViewport(te);else{let ht=u.getViewSubImage(d,te);ve=ht.viewport,re===0&&(t.setRenderTargetTextures(v,ht.colorTexture,d.ignoreDepthValues?void 0:ht.depthStencilTexture),t.setRenderTarget(v))}let et=M[re];et===void 0&&(et=new qn,et.layers.enable(re),et.viewport=new Le,M[re]=et),et.matrix.fromArray(te.transform.matrix),et.matrix.decompose(et.position,et.quaternion,et.scale),et.projectionMatrix.fromArray(te.projectionMatrix),et.projectionMatrixInverse.copy(et.projectionMatrix).invert(),et.viewport.set(ve.x,ve.y,ve.width,ve.height),re===0&&(y.matrix.copy(et.matrix),y.matrix.decompose(y.position,y.quaternion,y.scale)),pt===!0&&y.cameras.push(et)}let Zt=s.enabledFeatures;if(Zt&&Zt.includes("depth-sensing")){let re=u.getDepthInformation(Ot[0]);re&&re.isValid&&re.texture&&x.init(t,re,s.renderState)}}for(let Ot=0;Ot<b.length;Ot++){let pt=_[Ot],Zt=b[Ot];pt!==null&&Zt!==void 0&&Zt.update(pt,ut,c||o)}kt&&kt(j,ut),ut.detectedPlanes&&n.dispatchEvent({type:"planesdetected",data:ut}),g=null}let Ce=new of;Ce.setAnimationLoop(le),this.setAnimationLoop=function(j){kt=j},this.dispose=function(){}}},Us=new xn,l_=new ne;function c_(i,t){function e(m,p){m.matrixAutoUpdate===!0&&m.updateMatrix(),p.value.copy(m.matrix)}function n(m,p){p.color.getRGB(m.fogColor.value,rf(i)),p.isFog?(m.fogNear.value=p.near,m.fogFar.value=p.far):p.isFogExp2&&(m.fogDensity.value=p.density)}function s(m,p,v,b,_){p.isMeshBasicMaterial||p.isMeshLambertMaterial?r(m,p):p.isMeshToonMaterial?(r(m,p),u(m,p)):p.isMeshPhongMaterial?(r(m,p),h(m,p)):p.isMeshStandardMaterial?(r(m,p),d(m,p),p.isMeshPhysicalMaterial&&f(m,p,_)):p.isMeshMatcapMaterial?(r(m,p),g(m,p)):p.isMeshDepthMaterial?r(m,p):p.isMeshDistanceMaterial?(r(m,p),x(m,p)):p.isMeshNormalMaterial?r(m,p):p.isLineBasicMaterial?(o(m,p),p.isLineDashedMaterial&&a(m,p)):p.isPointsMaterial?l(m,p,v,b):p.isSpriteMaterial?c(m,p):p.isShadowMaterial?(m.color.value.copy(p.color),m.opacity.value=p.opacity):p.isShaderMaterial&&(p.uniformsNeedUpdate=!1)}function r(m,p){m.opacity.value=p.opacity,p.color&&m.diffuse.value.copy(p.color),p.emissive&&m.emissive.value.copy(p.emissive).multiplyScalar(p.emissiveIntensity),p.map&&(m.map.value=p.map,e(p.map,m.mapTransform)),p.alphaMap&&(m.alphaMap.value=p.alphaMap,e(p.alphaMap,m.alphaMapTransform)),p.bumpMap&&(m.bumpMap.value=p.bumpMap,e(p.bumpMap,m.bumpMapTransform),m.bumpScale.value=p.bumpScale,p.side===ln&&(m.bumpScale.value*=-1)),p.normalMap&&(m.normalMap.value=p.normalMap,e(p.normalMap,m.normalMapTransform),m.normalScale.value.copy(p.normalScale),p.side===ln&&m.normalScale.value.negate()),p.displacementMap&&(m.displacementMap.value=p.displacementMap,e(p.displacementMap,m.displacementMapTransform),m.displacementScale.value=p.displacementScale,m.displacementBias.value=p.displacementBias),p.emissiveMap&&(m.emissiveMap.value=p.emissiveMap,e(p.emissiveMap,m.emissiveMapTransform)),p.specularMap&&(m.specularMap.value=p.specularMap,e(p.specularMap,m.specularMapTransform)),p.alphaTest>0&&(m.alphaTest.value=p.alphaTest);let v=t.get(p),b=v.envMap,_=v.envMapRotation;b&&(m.envMap.value=b,Us.copy(_),Us.x*=-1,Us.y*=-1,Us.z*=-1,b.isCubeTexture&&b.isRenderTargetTexture===!1&&(Us.y*=-1,Us.z*=-1),m.envMapRotation.value.setFromMatrix4(l_.makeRotationFromEuler(Us)),m.flipEnvMap.value=b.isCubeTexture&&b.isRenderTargetTexture===!1?-1:1,m.reflectivity.value=p.reflectivity,m.ior.value=p.ior,m.refractionRatio.value=p.refractionRatio),p.lightMap&&(m.lightMap.value=p.lightMap,m.lightMapIntensity.value=p.lightMapIntensity,e(p.lightMap,m.lightMapTransform)),p.aoMap&&(m.aoMap.value=p.aoMap,m.aoMapIntensity.value=p.aoMapIntensity,e(p.aoMap,m.aoMapTransform))}function o(m,p){m.diffuse.value.copy(p.color),m.opacity.value=p.opacity,p.map&&(m.map.value=p.map,e(p.map,m.mapTransform))}function a(m,p){m.dashSize.value=p.dashSize,m.totalSize.value=p.dashSize+p.gapSize,m.scale.value=p.scale}function l(m,p,v,b){m.diffuse.value.copy(p.color),m.opacity.value=p.opacity,m.size.value=p.size*v,m.scale.value=b*.5,p.map&&(m.map.value=p.map,e(p.map,m.uvTransform)),p.alphaMap&&(m.alphaMap.value=p.alphaMap,e(p.alphaMap,m.alphaMapTransform)),p.alphaTest>0&&(m.alphaTest.value=p.alphaTest)}function c(m,p){m.diffuse.value.copy(p.color),m.opacity.value=p.opacity,m.rotation.value=p.rotation,p.map&&(m.map.value=p.map,e(p.map,m.mapTransform)),p.alphaMap&&(m.alphaMap.value=p.alphaMap,e(p.alphaMap,m.alphaMapTransform)),p.alphaTest>0&&(m.alphaTest.value=p.alphaTest)}function h(m,p){m.specular.value.copy(p.specular),m.shininess.value=Math.max(p.shininess,1e-4)}function u(m,p){p.gradientMap&&(m.gradientMap.value=p.gradientMap)}function d(m,p){m.metalness.value=p.metalness,p.metalnessMap&&(m.metalnessMap.value=p.metalnessMap,e(p.metalnessMap,m.metalnessMapTransform)),m.roughness.value=p.roughness,p.roughnessMap&&(m.roughnessMap.value=p.roughnessMap,e(p.roughnessMap,m.roughnessMapTransform)),p.envMap&&(m.envMapIntensity.value=p.envMapIntensity)}function f(m,p,v){m.ior.value=p.ior,p.sheen>0&&(m.sheenColor.value.copy(p.sheenColor).multiplyScalar(p.sheen),m.sheenRoughness.value=p.sheenRoughness,p.sheenColorMap&&(m.sheenColorMap.value=p.sheenColorMap,e(p.sheenColorMap,m.sheenColorMapTransform)),p.sheenRoughnessMap&&(m.sheenRoughnessMap.value=p.sheenRoughnessMap,e(p.sheenRoughnessMap,m.sheenRoughnessMapTransform))),p.clearcoat>0&&(m.clearcoat.value=p.clearcoat,m.clearcoatRoughness.value=p.clearcoatRoughness,p.clearcoatMap&&(m.clearcoatMap.value=p.clearcoatMap,e(p.clearcoatMap,m.clearcoatMapTransform)),p.clearcoatRoughnessMap&&(m.clearcoatRoughnessMap.value=p.clearcoatRoughnessMap,e(p.clearcoatRoughnessMap,m.clearcoatRoughnessMapTransform)),p.clearcoatNormalMap&&(m.clearcoatNormalMap.value=p.clearcoatNormalMap,e(p.clearcoatNormalMap,m.clearcoatNormalMapTransform),m.clearcoatNormalScale.value.copy(p.clearcoatNormalScale),p.side===ln&&m.clearcoatNormalScale.value.negate())),p.dispersion>0&&(m.dispersion.value=p.dispersion),p.iridescence>0&&(m.iridescence.value=p.iridescence,m.iridescenceIOR.value=p.iridescenceIOR,m.iridescenceThicknessMinimum.value=p.iridescenceThicknessRange[0],m.iridescenceThicknessMaximum.value=p.iridescenceThicknessRange[1],p.iridescenceMap&&(m.iridescenceMap.value=p.iridescenceMap,e(p.iridescenceMap,m.iridescenceMapTransform)),p.iridescenceThicknessMap&&(m.iridescenceThicknessMap.value=p.iridescenceThicknessMap,e(p.iridescenceThicknessMap,m.iridescenceThicknessMapTransform))),p.transmission>0&&(m.transmission.value=p.transmission,m.transmissionSamplerMap.value=v.texture,m.transmissionSamplerSize.value.set(v.width,v.height),p.transmissionMap&&(m.transmissionMap.value=p.transmissionMap,e(p.transmissionMap,m.transmissionMapTransform)),m.thickness.value=p.thickness,p.thicknessMap&&(m.thicknessMap.value=p.thicknessMap,e(p.thicknessMap,m.thicknessMapTransform)),m.attenuationDistance.value=p.attenuationDistance,m.attenuationColor.value.copy(p.attenuationColor)),p.anisotropy>0&&(m.anisotropyVector.value.set(p.anisotropy*Math.cos(p.anisotropyRotation),p.anisotropy*Math.sin(p.anisotropyRotation)),p.anisotropyMap&&(m.anisotropyMap.value=p.anisotropyMap,e(p.anisotropyMap,m.anisotropyMapTransform))),m.specularIntensity.value=p.specularIntensity,m.specularColor.value.copy(p.specularColor),p.specularColorMap&&(m.specularColorMap.value=p.specularColorMap,e(p.specularColorMap,m.specularColorMapTransform)),p.specularIntensityMap&&(m.specularIntensityMap.value=p.specularIntensityMap,e(p.specularIntensityMap,m.specularIntensityMapTransform))}function g(m,p){p.matcap&&(m.matcap.value=p.matcap)}function x(m,p){let v=t.get(p).light;m.referencePosition.value.setFromMatrixPosition(v.matrixWorld),m.nearDistance.value=v.shadow.camera.near,m.farDistance.value=v.shadow.camera.far}return{refreshFogUniforms:n,refreshMaterialUniforms:s}}function h_(i,t,e,n){let s={},r={},o=[],a=i.getParameter(i.MAX_UNIFORM_BUFFER_BINDINGS);function l(v,b){let _=b.program;n.uniformBlockBinding(v,_)}function c(v,b){let _=s[v.id];_===void 0&&(g(v),_=h(v),s[v.id]=_,v.addEventListener("dispose",m));let N=b.program;n.updateUBOMapping(v,N);let T=t.render.frame;r[v.id]!==T&&(d(v),r[v.id]=T)}function h(v){let b=u();v.__bindingPointIndex=b;let _=i.createBuffer(),N=v.__size,T=v.usage;return i.bindBuffer(i.UNIFORM_BUFFER,_),i.bufferData(i.UNIFORM_BUFFER,N,T),i.bindBuffer(i.UNIFORM_BUFFER,null),i.bindBufferBase(i.UNIFORM_BUFFER,b,_),_}function u(){for(let v=0;v<a;v++)if(o.indexOf(v)===-1)return o.push(v),v;return console.error("THREE.WebGLRenderer: Maximum number of simultaneously usable uniforms groups reached."),0}function d(v){let b=s[v.id],_=v.uniforms,N=v.__cache;i.bindBuffer(i.UNIFORM_BUFFER,b);for(let T=0,C=_.length;T<C;T++){let P=Array.isArray(_[T])?_[T]:[_[T]];for(let M=0,y=P.length;M<y;M++){let E=P[M];if(f(E,T,M,N)===!0){let k=E.__offset,F=Array.isArray(E.value)?E.value:[E.value],H=0;for(let $=0;$<F.length;$++){let X=F[$],lt=x(X);typeof X=="number"||typeof X=="boolean"?(E.__data[0]=X,i.bufferSubData(i.UNIFORM_BUFFER,k+H,E.__data)):X.isMatrix3?(E.__data[0]=X.elements[0],E.__data[1]=X.elements[1],E.__data[2]=X.elements[2],E.__data[3]=0,E.__data[4]=X.elements[3],E.__data[5]=X.elements[4],E.__data[6]=X.elements[5],E.__data[7]=0,E.__data[8]=X.elements[6],E.__data[9]=X.elements[7],E.__data[10]=X.elements[8],E.__data[11]=0):(X.toArray(E.__data,H),H+=lt.storage/Float32Array.BYTES_PER_ELEMENT)}i.bufferSubData(i.UNIFORM_BUFFER,k,E.__data)}}}i.bindBuffer(i.UNIFORM_BUFFER,null)}function f(v,b,_,N){let T=v.value,C=b+"_"+_;if(N[C]===void 0)return typeof T=="number"||typeof T=="boolean"?N[C]=T:N[C]=T.clone(),!0;{let P=N[C];if(typeof T=="number"||typeof T=="boolean"){if(P!==T)return N[C]=T,!0}else if(P.equals(T)===!1)return P.copy(T),!0}return!1}function g(v){let b=v.uniforms,_=0,N=16;for(let C=0,P=b.length;C<P;C++){let M=Array.isArray(b[C])?b[C]:[b[C]];for(let y=0,E=M.length;y<E;y++){let k=M[y],F=Array.isArray(k.value)?k.value:[k.value];for(let H=0,$=F.length;H<$;H++){let X=F[H],lt=x(X),Y=_%N,yt=Y%lt.boundary,Rt=Y+yt;_+=yt,Rt!==0&&N-Rt<lt.storage&&(_+=N-Rt),k.__data=new Float32Array(lt.storage/Float32Array.BYTES_PER_ELEMENT),k.__offset=_,_+=lt.storage}}}let T=_%N;return T>0&&(_+=N-T),v.__size=_,v.__cache={},this}function x(v){let b={boundary:0,storage:0};return typeof v=="number"||typeof v=="boolean"?(b.boundary=4,b.storage=4):v.isVector2?(b.boundary=8,b.storage=8):v.isVector3||v.isColor?(b.boundary=16,b.storage=12):v.isVector4?(b.boundary=16,b.storage=16):v.isMatrix3?(b.boundary=48,b.storage=48):v.isMatrix4?(b.boundary=64,b.storage=64):v.isTexture?console.warn("THREE.WebGLRenderer: Texture samplers can not be part of an uniforms group."):console.warn("THREE.WebGLRenderer: Unsupported uniform value type.",v),b}function m(v){let b=v.target;b.removeEventListener("dispose",m);let _=o.indexOf(b.__bindingPointIndex);o.splice(_,1),i.deleteBuffer(s[b.id]),delete s[b.id],delete r[b.id]}function p(){for(let v in s)i.deleteBuffer(s[v]);o=[],s={},r={}}return{bind:l,update:c,dispose:p}}var Ba=class{constructor(t={}){let{canvas:e=pm(),context:n=null,depth:s=!0,stencil:r=!1,alpha:o=!1,antialias:a=!1,premultipliedAlpha:l=!0,preserveDrawingBuffer:c=!1,powerPreference:h="default",failIfMajorPerformanceCaveat:u=!1,reverseDepthBuffer:d=!1}=t;this.isWebGLRenderer=!0;let f;if(n!==null){if(typeof WebGLRenderingContext<"u"&&n instanceof WebGLRenderingContext)throw new Error("THREE.WebGLRenderer: WebGL 1 is not supported since r163.");f=n.getContextAttributes().alpha}else f=o;let g=new Uint32Array(4),x=new Int32Array(4),m=null,p=null,v=[],b=[];this.domElement=e,this.debug={checkShaderErrors:!0,onShaderError:null},this.autoClear=!0,this.autoClearColor=!0,this.autoClearDepth=!0,this.autoClearStencil=!0,this.sortObjects=!0,this.clippingPlanes=[],this.localClippingEnabled=!1,this._outputColorSpace=tn,this.toneMapping=ds,this.toneMappingExposure=1;let _=this,N=!1,T=0,C=0,P=null,M=-1,y=null,E=new Le,k=new Le,F=null,H=new $t(0),$=0,X=e.width,lt=e.height,Y=1,yt=null,Rt=null,kt=new Le(0,0,X,lt),le=new Le(0,0,X,lt),Ce=!1,j=new bo,ut=!1,Ot=!1,pt=new ne,Zt=new ne,re=new L,te=new Le,ve={background:null,fog:null,environment:null,overrideMaterial:null,isScene:!0},et=!1;function ht(){return P===null?Y:1}let D=n;function qt(S,O){return e.getContext(S,O)}try{let S={alpha:!0,depth:s,stencil:r,antialias:a,premultipliedAlpha:l,preserveDrawingBuffer:c,powerPreference:h,failIfMajorPerformanceCaveat:u};if("setAttribute"in e&&e.setAttribute("data-engine",`three.js r${Lh}`),e.addEventListener("webglcontextlost",tt,!1),e.addEventListener("webglcontextrestored",Tt,!1),e.addEventListener("webglcontextcreationerror",St,!1),D===null){let O="webgl2";if(D=qt(O,S),D===null)throw qt(O)?new Error("Error creating WebGL context with your selected attributes."):new Error("Error creating WebGL context.")}}catch(S){throw console.error("THREE.WebGLRenderer: "+S.message),S}let ot,Lt,xt,Kt,It,R,w,V,J,st,K,Bt,bt,Pt,ge,ct,Ut,jt,ie,Nt,_e,de,He,z;function Mt(){ot=new Tx(D),ot.init(),de=new s_(D,ot),Lt=new vx(D,ot,t,de),xt=new e_(D,ot),Lt.reverseDepthBuffer&&d&&xt.buffers.depth.setReversed(!0),Kt=new Cx(D),It=new Vy,R=new i_(D,ot,xt,It,Lt,de,Kt),w=new Mx(_),V=new Ex(_),J=new zm(D),He=new yx(D,J),st=new Ax(D,J,Kt,He),K=new Px(D,st,J,Kt),ie=new Ix(D,Lt,R),ct=new bx(It),Bt=new Hy(_,w,V,ot,Lt,He,ct),bt=new c_(_,It),Pt=new Wy,ge=new Jy(ot),jt=new xx(_,w,V,xt,K,f,l),Ut=new Qy(_,K,Lt),z=new h_(D,Kt,Lt,xt),Nt=new _x(D,ot,Kt),_e=new Rx(D,ot,Kt),Kt.programs=Bt.programs,_.capabilities=Lt,_.extensions=ot,_.properties=It,_.renderLists=Pt,_.shadowMap=Ut,_.state=xt,_.info=Kt}Mt();let Z=new ah(_,D);this.xr=Z,this.getContext=function(){return D},this.getContextAttributes=function(){return D.getContextAttributes()},this.forceContextLoss=function(){let S=ot.get("WEBGL_lose_context");S&&S.loseContext()},this.forceContextRestore=function(){let S=ot.get("WEBGL_lose_context");S&&S.restoreContext()},this.getPixelRatio=function(){return Y},this.setPixelRatio=function(S){S!==void 0&&(Y=S,this.setSize(X,lt,!1))},this.getSize=function(S){return S.set(X,lt)},this.setSize=function(S,O,G=!0){if(Z.isPresenting){console.warn("THREE.WebGLRenderer: Can't change size while VR device is presenting.");return}X=S,lt=O,e.width=Math.floor(S*Y),e.height=Math.floor(O*Y),G===!0&&(e.style.width=S+"px",e.style.height=O+"px"),this.setViewport(0,0,S,O)},this.getDrawingBufferSize=function(S){return S.set(X*Y,lt*Y).floor()},this.setDrawingBufferSize=function(S,O,G){X=S,lt=O,Y=G,e.width=Math.floor(S*G),e.height=Math.floor(O*G),this.setViewport(0,0,S,O)},this.getCurrentViewport=function(S){return S.copy(E)},this.getViewport=function(S){return S.copy(kt)},this.setViewport=function(S,O,G,W){S.isVector4?kt.set(S.x,S.y,S.z,S.w):kt.set(S,O,G,W),xt.viewport(E.copy(kt).multiplyScalar(Y).round())},this.getScissor=function(S){return S.copy(le)},this.setScissor=function(S,O,G,W){S.isVector4?le.set(S.x,S.y,S.z,S.w):le.set(S,O,G,W),xt.scissor(k.copy(le).multiplyScalar(Y).round())},this.getScissorTest=function(){return Ce},this.setScissorTest=function(S){xt.setScissorTest(Ce=S)},this.setOpaqueSort=function(S){yt=S},this.setTransparentSort=function(S){Rt=S},this.getClearColor=function(S){return S.copy(jt.getClearColor())},this.setClearColor=function(){jt.setClearColor.apply(jt,arguments)},this.getClearAlpha=function(){return jt.getClearAlpha()},this.setClearAlpha=function(){jt.setClearAlpha.apply(jt,arguments)},this.clear=function(S=!0,O=!0,G=!0){let W=0;if(S){let B=!1;if(P!==null){let dt=P.texture.format;B=dt===Bh||dt===Oh||dt===Fh}if(B){let dt=P.texture.type,Et=dt===Zi||dt===Hs||dt===xo||dt===Pr||dt===zh||dt===kh,Ht=jt.getClearColor(),Vt=jt.getClearAlpha(),oe=Ht.r,he=Ht.g,Gt=Ht.b;Et?(g[0]=oe,g[1]=he,g[2]=Gt,g[3]=Vt,D.clearBufferuiv(D.COLOR,0,g)):(x[0]=oe,x[1]=he,x[2]=Gt,x[3]=Vt,D.clearBufferiv(D.COLOR,0,x))}else W|=D.COLOR_BUFFER_BIT}O&&(W|=D.DEPTH_BUFFER_BIT),G&&(W|=D.STENCIL_BUFFER_BIT,this.state.buffers.stencil.setMask(4294967295)),D.clear(W)},this.clearColor=function(){this.clear(!0,!1,!1)},this.clearDepth=function(){this.clear(!1,!0,!1)},this.clearStencil=function(){this.clear(!1,!1,!0)},this.dispose=function(){e.removeEventListener("webglcontextlost",tt,!1),e.removeEventListener("webglcontextrestored",Tt,!1),e.removeEventListener("webglcontextcreationerror",St,!1),Pt.dispose(),ge.dispose(),It.dispose(),w.dispose(),V.dispose(),K.dispose(),He.dispose(),z.dispose(),Bt.dispose(),Z.dispose(),Z.removeEventListener("sessionstart",Mu),Z.removeEventListener("sessionend",wu),Rs.stop()};function tt(S){S.preventDefault(),console.log("THREE.WebGLRenderer: Context Lost."),N=!0}function Tt(){console.log("THREE.WebGLRenderer: Context Restored."),N=!1;let S=Kt.autoReset,O=Ut.enabled,G=Ut.autoUpdate,W=Ut.needsUpdate,B=Ut.type;Mt(),Kt.autoReset=S,Ut.enabled=O,Ut.autoUpdate=G,Ut.needsUpdate=W,Ut.type=B}function St(S){console.error("THREE.WebGLRenderer: A WebGL context could not be created. Reason: ",S.statusMessage)}function ce(S){let O=S.target;O.removeEventListener("dispose",ce),Ke(O)}function Ke(S){Cn(S),It.remove(S)}function Cn(S){let O=It.get(S).programs;O!==void 0&&(O.forEach(function(G){Bt.releaseProgram(G)}),S.isShaderMaterial&&Bt.releaseShaderCache(S))}this.renderBufferDirect=function(S,O,G,W,B,dt){O===null&&(O=ve);let Et=B.isMesh&&B.matrixWorld.determinant()<0,Ht=Ep(S,O,G,W,B);xt.setMaterial(W,Et);let Vt=G.index,oe=1;if(W.wireframe===!0){if(Vt=st.getWireframeAttribute(G),Vt===void 0)return;oe=2}let he=G.drawRange,Gt=G.attributes.position,Me=he.start*oe,Ve=(he.start+he.count)*oe;dt!==null&&(Me=Math.max(Me,dt.start*oe),Ve=Math.min(Ve,(dt.start+dt.count)*oe)),Vt!==null?(Me=Math.max(Me,0),Ve=Math.min(Ve,Vt.count)):Gt!=null&&(Me=Math.max(Me,0),Ve=Math.min(Ve,Gt.count));let We=Ve-Me;if(We<0||We===1/0)return;He.setup(B,W,Ht,G,Vt);let Xn,Ie=Nt;if(Vt!==null&&(Xn=J.get(Vt),Ie=_e,Ie.setIndex(Xn)),B.isMesh)W.wireframe===!0?(xt.setLineWidth(W.wireframeLinewidth*ht()),Ie.setMode(D.LINES)):Ie.setMode(D.TRIANGLES);else if(B.isLine){let Yt=W.linewidth;Yt===void 0&&(Yt=1),xt.setLineWidth(Yt*ht()),B.isLineSegments?Ie.setMode(D.LINES):B.isLineLoop?Ie.setMode(D.LINE_LOOP):Ie.setMode(D.LINE_STRIP)}else B.isPoints?Ie.setMode(D.POINTS):B.isSprite&&Ie.setMode(D.TRIANGLES);if(B.isBatchedMesh)if(B._multiDrawInstances!==null)Ie.renderMultiDrawInstances(B._multiDrawStarts,B._multiDrawCounts,B._multiDrawCount,B._multiDrawInstances);else if(ot.get("WEBGL_multi_draw"))Ie.renderMultiDraw(B._multiDrawStarts,B._multiDrawCounts,B._multiDrawCount);else{let Yt=B._multiDrawStarts,Fi=B._multiDrawCounts,Pe=B._multiDrawCount,fi=Vt?J.get(Vt).bytesPerElement:1,ir=It.get(W).currentProgram.getUniforms();for(let Kn=0;Kn<Pe;Kn++)ir.setValue(D,"_gl_DrawID",Kn),Ie.render(Yt[Kn]/fi,Fi[Kn])}else if(B.isInstancedMesh)Ie.renderInstances(Me,We,B.count);else if(G.isInstancedBufferGeometry){let Yt=G._maxInstanceCount!==void 0?G._maxInstanceCount:1/0,Fi=Math.min(G.instanceCount,Yt);Ie.renderInstances(Me,We,Fi)}else Ie.render(Me,We)};function Ne(S,O,G){S.transparent===!0&&S.side===qe&&S.forceSinglePass===!1?(S.side=ln,S.needsUpdate=!0,$o(S,O,G),S.side=ps,S.needsUpdate=!0,$o(S,O,G),S.side=qe):$o(S,O,G)}this.compile=function(S,O,G=null){G===null&&(G=S),p=ge.get(G),p.init(O),b.push(p),G.traverseVisible(function(B){B.isLight&&B.layers.test(O.layers)&&(p.pushLight(B),B.castShadow&&p.pushShadow(B))}),S!==G&&S.traverseVisible(function(B){B.isLight&&B.layers.test(O.layers)&&(p.pushLight(B),B.castShadow&&p.pushShadow(B))}),p.setupLights();let W=new Set;return S.traverse(function(B){if(!(B.isMesh||B.isPoints||B.isLine||B.isSprite))return;let dt=B.material;if(dt)if(Array.isArray(dt))for(let Et=0;Et<dt.length;Et++){let Ht=dt[Et];Ne(Ht,G,B),W.add(Ht)}else Ne(dt,G,B),W.add(dt)}),b.pop(),p=null,W},this.compileAsync=function(S,O,G=null){let W=this.compile(S,O,G);return new Promise(B=>{function dt(){if(W.forEach(function(Et){It.get(Et).currentProgram.isReady()&&W.delete(Et)}),W.size===0){B(S);return}setTimeout(dt,10)}ot.get("KHR_parallel_shader_compile")!==null?dt():setTimeout(dt,10)})};let di=null;function ki(S){di&&di(S)}function Mu(){Rs.stop()}function wu(){Rs.start()}let Rs=new of;Rs.setAnimationLoop(ki),typeof self<"u"&&Rs.setContext(self),this.setAnimationLoop=function(S){di=S,Z.setAnimationLoop(S),S===null?Rs.stop():Rs.start()},Z.addEventListener("sessionstart",Mu),Z.addEventListener("sessionend",wu),this.render=function(S,O){if(O!==void 0&&O.isCamera!==!0){console.error("THREE.WebGLRenderer.render: camera is not an instance of THREE.Camera.");return}if(N===!0)return;if(S.matrixWorldAutoUpdate===!0&&S.updateMatrixWorld(),O.parent===null&&O.matrixWorldAutoUpdate===!0&&O.updateMatrixWorld(),Z.enabled===!0&&Z.isPresenting===!0&&(Z.cameraAutoUpdate===!0&&Z.updateCamera(O),O=Z.getCamera()),S.isScene===!0&&S.onBeforeRender(_,S,O,P),p=ge.get(S,b.length),p.init(O),b.push(p),Zt.multiplyMatrices(O.projectionMatrix,O.matrixWorldInverse),j.setFromProjectionMatrix(Zt),Ot=this.localClippingEnabled,ut=ct.init(this.clippingPlanes,Ot),m=Pt.get(S,v.length),m.init(),v.push(m),Z.enabled===!0&&Z.isPresenting===!0){let dt=_.xr.getDepthSensingMesh();dt!==null&&Ml(dt,O,-1/0,_.sortObjects)}Ml(S,O,0,_.sortObjects),m.finish(),_.sortObjects===!0&&m.sort(yt,Rt),et=Z.enabled===!1||Z.isPresenting===!1||Z.hasDepthSensing()===!1,et&&jt.addToRenderList(m,S),this.info.render.frame++,ut===!0&&ct.beginShadows();let G=p.state.shadowsArray;Ut.render(G,S,O),ut===!0&&ct.endShadows(),this.info.autoReset===!0&&this.info.reset();let W=m.opaque,B=m.transmissive;if(p.setupLights(),O.isArrayCamera){let dt=O.cameras;if(B.length>0)for(let Et=0,Ht=dt.length;Et<Ht;Et++){let Vt=dt[Et];Eu(W,B,S,Vt)}et&&jt.render(S);for(let Et=0,Ht=dt.length;Et<Ht;Et++){let Vt=dt[Et];Su(m,S,Vt,Vt.viewport)}}else B.length>0&&Eu(W,B,S,O),et&&jt.render(S),Su(m,S,O);P!==null&&(R.updateMultisampleRenderTarget(P),R.updateRenderTargetMipmap(P)),S.isScene===!0&&S.onAfterRender(_,S,O),He.resetDefaultState(),M=-1,y=null,b.pop(),b.length>0?(p=b[b.length-1],ut===!0&&ct.setGlobalState(_.clippingPlanes,p.state.camera)):p=null,v.pop(),v.length>0?m=v[v.length-1]:m=null};function Ml(S,O,G,W){if(S.visible===!1)return;if(S.layers.test(O.layers)){if(S.isGroup)G=S.renderOrder;else if(S.isLOD)S.autoUpdate===!0&&S.update(O);else if(S.isLight)p.pushLight(S),S.castShadow&&p.pushShadow(S);else if(S.isSprite){if(!S.frustumCulled||j.intersectsSprite(S)){W&&te.setFromMatrixPosition(S.matrixWorld).applyMatrix4(Zt);let Et=K.update(S),Ht=S.material;Ht.visible&&m.push(S,Et,Ht,G,te.z,null)}}else if((S.isMesh||S.isLine||S.isPoints)&&(!S.frustumCulled||j.intersectsObject(S))){let Et=K.update(S),Ht=S.material;if(W&&(S.boundingSphere!==void 0?(S.boundingSphere===null&&S.computeBoundingSphere(),te.copy(S.boundingSphere.center)):(Et.boundingSphere===null&&Et.computeBoundingSphere(),te.copy(Et.boundingSphere.center)),te.applyMatrix4(S.matrixWorld).applyMatrix4(Zt)),Array.isArray(Ht)){let Vt=Et.groups;for(let oe=0,he=Vt.length;oe<he;oe++){let Gt=Vt[oe],Me=Ht[Gt.materialIndex];Me&&Me.visible&&m.push(S,Et,Me,G,te.z,Gt)}}else Ht.visible&&m.push(S,Et,Ht,G,te.z,null)}}let dt=S.children;for(let Et=0,Ht=dt.length;Et<Ht;Et++)Ml(dt[Et],O,G,W)}function Su(S,O,G,W){let B=S.opaque,dt=S.transmissive,Et=S.transparent;p.setupLightsView(G),ut===!0&&ct.setGlobalState(_.clippingPlanes,G),W&&xt.viewport(E.copy(W)),B.length>0&&Yo(B,O,G),dt.length>0&&Yo(dt,O,G),Et.length>0&&Yo(Et,O,G),xt.buffers.depth.setTest(!0),xt.buffers.depth.setMask(!0),xt.buffers.color.setMask(!0),xt.setPolygonOffset(!1)}function Eu(S,O,G,W){if((G.isScene===!0?G.overrideMaterial:null)!==null)return;p.state.transmissionRenderTarget[W.id]===void 0&&(p.state.transmissionRenderTarget[W.id]=new Ji(1,1,{generateMipmaps:!0,type:ot.has("EXT_color_buffer_half_float")||ot.has("EXT_color_buffer_float")?Do:Zi,minFilter:Os,samples:4,stencilBuffer:r,resolveDepthBuffer:!1,resolveStencilBuffer:!1,colorSpace:be.workingColorSpace}));let dt=p.state.transmissionRenderTarget[W.id],Et=W.viewport||E;dt.setSize(Et.z,Et.w);let Ht=_.getRenderTarget();_.setRenderTarget(dt),_.getClearColor(H),$=_.getClearAlpha(),$<1&&_.setClearColor(16777215,.5),_.clear(),et&&jt.render(G);let Vt=_.toneMapping;_.toneMapping=ds;let oe=W.viewport;if(W.viewport!==void 0&&(W.viewport=void 0),p.setupLightsView(W),ut===!0&&ct.setGlobalState(_.clippingPlanes,W),Yo(S,G,W),R.updateMultisampleRenderTarget(dt),R.updateRenderTargetMipmap(dt),ot.has("WEBGL_multisampled_render_to_texture")===!1){let he=!1;for(let Gt=0,Me=O.length;Gt<Me;Gt++){let Ve=O[Gt],We=Ve.object,Xn=Ve.geometry,Ie=Ve.material,Yt=Ve.group;if(Ie.side===qe&&We.layers.test(W.layers)){let Fi=Ie.side;Ie.side=ln,Ie.needsUpdate=!0,Tu(We,G,W,Xn,Ie,Yt),Ie.side=Fi,Ie.needsUpdate=!0,he=!0}}he===!0&&(R.updateMultisampleRenderTarget(dt),R.updateRenderTargetMipmap(dt))}_.setRenderTarget(Ht),_.setClearColor(H,$),oe!==void 0&&(W.viewport=oe),_.toneMapping=Vt}function Yo(S,O,G){let W=O.isScene===!0?O.overrideMaterial:null;for(let B=0,dt=S.length;B<dt;B++){let Et=S[B],Ht=Et.object,Vt=Et.geometry,oe=W===null?Et.material:W,he=Et.group;Ht.layers.test(G.layers)&&Tu(Ht,O,G,Vt,oe,he)}}function Tu(S,O,G,W,B,dt){S.onBeforeRender(_,O,G,W,B,dt),S.modelViewMatrix.multiplyMatrices(G.matrixWorldInverse,S.matrixWorld),S.normalMatrix.getNormalMatrix(S.modelViewMatrix),B.onBeforeRender(_,O,G,W,S,dt),B.transparent===!0&&B.side===qe&&B.forceSinglePass===!1?(B.side=ln,B.needsUpdate=!0,_.renderBufferDirect(G,O,W,B,S,dt),B.side=ps,B.needsUpdate=!0,_.renderBufferDirect(G,O,W,B,S,dt),B.side=qe):_.renderBufferDirect(G,O,W,B,S,dt),S.onAfterRender(_,O,G,W,B,dt)}function $o(S,O,G){O.isScene!==!0&&(O=ve);let W=It.get(S),B=p.state.lights,dt=p.state.shadowsArray,Et=B.state.version,Ht=Bt.getParameters(S,B.state,dt,O,G),Vt=Bt.getProgramCacheKey(Ht),oe=W.programs;W.environment=S.isMeshStandardMaterial?O.environment:null,W.fog=O.fog,W.envMap=(S.isMeshStandardMaterial?V:w).get(S.envMap||W.environment),W.envMapRotation=W.environment!==null&&S.envMap===null?O.environmentRotation:S.envMapRotation,oe===void 0&&(S.addEventListener("dispose",ce),oe=new Map,W.programs=oe);let he=oe.get(Vt);if(he!==void 0){if(W.currentProgram===he&&W.lightsStateVersion===Et)return Ru(S,Ht),he}else Ht.uniforms=Bt.getUniforms(S),S.onBeforeCompile(Ht,_),he=Bt.acquireProgram(Ht,Vt),oe.set(Vt,he),W.uniforms=Ht.uniforms;let Gt=W.uniforms;return(!S.isShaderMaterial&&!S.isRawShaderMaterial||S.clipping===!0)&&(Gt.clippingPlanes=ct.uniform),Ru(S,Ht),W.needsLights=Ap(S),W.lightsStateVersion=Et,W.needsLights&&(Gt.ambientLightColor.value=B.state.ambient,Gt.lightProbe.value=B.state.probe,Gt.directionalLights.value=B.state.directional,Gt.directionalLightShadows.value=B.state.directionalShadow,Gt.spotLights.value=B.state.spot,Gt.spotLightShadows.value=B.state.spotShadow,Gt.rectAreaLights.value=B.state.rectArea,Gt.ltc_1.value=B.state.rectAreaLTC1,Gt.ltc_2.value=B.state.rectAreaLTC2,Gt.pointLights.value=B.state.point,Gt.pointLightShadows.value=B.state.pointShadow,Gt.hemisphereLights.value=B.state.hemi,Gt.directionalShadowMap.value=B.state.directionalShadowMap,Gt.directionalShadowMatrix.value=B.state.directionalShadowMatrix,Gt.spotShadowMap.value=B.state.spotShadowMap,Gt.spotLightMatrix.value=B.state.spotLightMatrix,Gt.spotLightMap.value=B.state.spotLightMap,Gt.pointShadowMap.value=B.state.pointShadowMap,Gt.pointShadowMatrix.value=B.state.pointShadowMatrix),W.currentProgram=he,W.uniformsList=null,he}function Au(S){if(S.uniformsList===null){let O=S.currentProgram.getUniforms();S.uniformsList=Ar.seqWithValue(O.seq,S.uniforms)}return S.uniformsList}function Ru(S,O){let G=It.get(S);G.outputColorSpace=O.outputColorSpace,G.batching=O.batching,G.batchingColor=O.batchingColor,G.instancing=O.instancing,G.instancingColor=O.instancingColor,G.instancingMorph=O.instancingMorph,G.skinning=O.skinning,G.morphTargets=O.morphTargets,G.morphNormals=O.morphNormals,G.morphColors=O.morphColors,G.morphTargetsCount=O.morphTargetsCount,G.numClippingPlanes=O.numClippingPlanes,G.numIntersection=O.numClipIntersection,G.vertexAlphas=O.vertexAlphas,G.vertexTangents=O.vertexTangents,G.toneMapping=O.toneMapping}function Ep(S,O,G,W,B){O.isScene!==!0&&(O=ve),R.resetTextureUnits();let dt=O.fog,Et=W.isMeshStandardMaterial?O.environment:null,Ht=P===null?_.outputColorSpace:P.isXRRenderTarget===!0?P.texture.colorSpace:Vr,Vt=(W.isMeshStandardMaterial?V:w).get(W.envMap||Et),oe=W.vertexColors===!0&&!!G.attributes.color&&G.attributes.color.itemSize===4,he=!!G.attributes.tangent&&(!!W.normalMap||W.anisotropy>0),Gt=!!G.morphAttributes.position,Me=!!G.morphAttributes.normal,Ve=!!G.morphAttributes.color,We=ds;W.toneMapped&&(P===null||P.isXRRenderTarget===!0)&&(We=_.toneMapping);let Xn=G.morphAttributes.position||G.morphAttributes.normal||G.morphAttributes.color,Ie=Xn!==void 0?Xn.length:0,Yt=It.get(W),Fi=p.state.lights;if(ut===!0&&(Ot===!0||S!==y)){let si=S===y&&W.id===M;ct.setState(W,S,si)}let Pe=!1;W.version===Yt.__version?(Yt.needsLights&&Yt.lightsStateVersion!==Fi.state.version||Yt.outputColorSpace!==Ht||B.isBatchedMesh&&Yt.batching===!1||!B.isBatchedMesh&&Yt.batching===!0||B.isBatchedMesh&&Yt.batchingColor===!0&&B.colorTexture===null||B.isBatchedMesh&&Yt.batchingColor===!1&&B.colorTexture!==null||B.isInstancedMesh&&Yt.instancing===!1||!B.isInstancedMesh&&Yt.instancing===!0||B.isSkinnedMesh&&Yt.skinning===!1||!B.isSkinnedMesh&&Yt.skinning===!0||B.isInstancedMesh&&Yt.instancingColor===!0&&B.instanceColor===null||B.isInstancedMesh&&Yt.instancingColor===!1&&B.instanceColor!==null||B.isInstancedMesh&&Yt.instancingMorph===!0&&B.morphTexture===null||B.isInstancedMesh&&Yt.instancingMorph===!1&&B.morphTexture!==null||Yt.envMap!==Vt||W.fog===!0&&Yt.fog!==dt||Yt.numClippingPlanes!==void 0&&(Yt.numClippingPlanes!==ct.numPlanes||Yt.numIntersection!==ct.numIntersection)||Yt.vertexAlphas!==oe||Yt.vertexTangents!==he||Yt.morphTargets!==Gt||Yt.morphNormals!==Me||Yt.morphColors!==Ve||Yt.toneMapping!==We||Yt.morphTargetsCount!==Ie)&&(Pe=!0):(Pe=!0,Yt.__version=W.version);let fi=Yt.currentProgram;Pe===!0&&(fi=$o(W,O,B));let ir=!1,Kn=!1,Qr=!1,Xe=fi.getUniforms(),Ti=Yt.uniforms;if(xt.useProgram(fi.program)&&(ir=!0,Kn=!0,Qr=!0),W.id!==M&&(M=W.id,Kn=!0),ir||y!==S){xt.buffers.depth.getReversed()?(pt.copy(S.projectionMatrix),gm(pt),xm(pt),Xe.setValue(D,"projectionMatrix",pt)):Xe.setValue(D,"projectionMatrix",S.projectionMatrix),Xe.setValue(D,"viewMatrix",S.matrixWorldInverse);let ts=Xe.map.cameraPosition;ts!==void 0&&ts.setValue(D,re.setFromMatrixPosition(S.matrixWorld)),Lt.logarithmicDepthBuffer&&Xe.setValue(D,"logDepthBufFC",2/(Math.log(S.far+1)/Math.LN2)),(W.isMeshPhongMaterial||W.isMeshToonMaterial||W.isMeshLambertMaterial||W.isMeshBasicMaterial||W.isMeshStandardMaterial||W.isShaderMaterial)&&Xe.setValue(D,"isOrthographic",S.isOrthographicCamera===!0),y!==S&&(y=S,Kn=!0,Qr=!0)}if(B.isSkinnedMesh){Xe.setOptional(D,B,"bindMatrix"),Xe.setOptional(D,B,"bindMatrixInverse");let si=B.skeleton;si&&(si.boneTexture===null&&si.computeBoneTexture(),Xe.setValue(D,"boneTexture",si.boneTexture,R))}B.isBatchedMesh&&(Xe.setOptional(D,B,"batchingTexture"),Xe.setValue(D,"batchingTexture",B._matricesTexture,R),Xe.setOptional(D,B,"batchingIdTexture"),Xe.setValue(D,"batchingIdTexture",B._indirectTexture,R),Xe.setOptional(D,B,"batchingColorTexture"),B._colorsTexture!==null&&Xe.setValue(D,"batchingColorTexture",B._colorsTexture,R));let to=G.morphAttributes;if((to.position!==void 0||to.normal!==void 0||to.color!==void 0)&&ie.update(B,G,fi),(Kn||Yt.receiveShadow!==B.receiveShadow)&&(Yt.receiveShadow=B.receiveShadow,Xe.setValue(D,"receiveShadow",B.receiveShadow)),W.isMeshGouraudMaterial&&W.envMap!==null&&(Ti.envMap.value=Vt,Ti.flipEnvMap.value=Vt.isCubeTexture&&Vt.isRenderTargetTexture===!1?-1:1),W.isMeshStandardMaterial&&W.envMap===null&&O.environment!==null&&(Ti.envMapIntensity.value=O.environmentIntensity),Kn&&(Xe.setValue(D,"toneMappingExposure",_.toneMappingExposure),Yt.needsLights&&Tp(Ti,Qr),dt&&W.fog===!0&&bt.refreshFogUniforms(Ti,dt),bt.refreshMaterialUniforms(Ti,W,Y,lt,p.state.transmissionRenderTarget[S.id]),Ar.upload(D,Au(Yt),Ti,R)),W.isShaderMaterial&&W.uniformsNeedUpdate===!0&&(Ar.upload(D,Au(Yt),Ti,R),W.uniformsNeedUpdate=!1),W.isSpriteMaterial&&Xe.setValue(D,"center",B.center),Xe.setValue(D,"modelViewMatrix",B.modelViewMatrix),Xe.setValue(D,"normalMatrix",B.normalMatrix),Xe.setValue(D,"modelMatrix",B.matrixWorld),W.isShaderMaterial||W.isRawShaderMaterial){let si=W.uniformsGroups;for(let ts=0,es=si.length;ts<es;ts++){let Cu=si[ts];z.update(Cu,fi),z.bind(Cu,fi)}}return fi}function Tp(S,O){S.ambientLightColor.needsUpdate=O,S.lightProbe.needsUpdate=O,S.directionalLights.needsUpdate=O,S.directionalLightShadows.needsUpdate=O,S.pointLights.needsUpdate=O,S.pointLightShadows.needsUpdate=O,S.spotLights.needsUpdate=O,S.spotLightShadows.needsUpdate=O,S.rectAreaLights.needsUpdate=O,S.hemisphereLights.needsUpdate=O}function Ap(S){return S.isMeshLambertMaterial||S.isMeshToonMaterial||S.isMeshPhongMaterial||S.isMeshStandardMaterial||S.isShadowMaterial||S.isShaderMaterial&&S.lights===!0}this.getActiveCubeFace=function(){return T},this.getActiveMipmapLevel=function(){return C},this.getRenderTarget=function(){return P},this.setRenderTargetTextures=function(S,O,G){It.get(S.texture).__webglTexture=O,It.get(S.depthTexture).__webglTexture=G;let W=It.get(S);W.__hasExternalTextures=!0,W.__autoAllocateDepthBuffer=G===void 0,W.__autoAllocateDepthBuffer||ot.has("WEBGL_multisampled_render_to_texture")===!0&&(console.warn("THREE.WebGLRenderer: Render-to-texture extension was disabled because an external texture was provided"),W.__useRenderToTexture=!1)},this.setRenderTargetFramebuffer=function(S,O){let G=It.get(S);G.__webglFramebuffer=O,G.__useDefaultFramebuffer=O===void 0},this.setRenderTarget=function(S,O=0,G=0){P=S,T=O,C=G;let W=!0,B=null,dt=!1,Et=!1;if(S){let Vt=It.get(S);if(Vt.__useDefaultFramebuffer!==void 0)xt.bindFramebuffer(D.FRAMEBUFFER,null),W=!1;else if(Vt.__webglFramebuffer===void 0)R.setupRenderTarget(S);else if(Vt.__hasExternalTextures)R.rebindTextures(S,It.get(S.texture).__webglTexture,It.get(S.depthTexture).__webglTexture);else if(S.depthBuffer){let Gt=S.depthTexture;if(Vt.__boundDepthTexture!==Gt){if(Gt!==null&&It.has(Gt)&&(S.width!==Gt.image.width||S.height!==Gt.image.height))throw new Error("WebGLRenderTarget: Attached DepthTexture is initialized to the incorrect size.");R.setupDepthRenderbuffer(S)}}let oe=S.texture;(oe.isData3DTexture||oe.isDataArrayTexture||oe.isCompressedArrayTexture)&&(Et=!0);let he=It.get(S).__webglFramebuffer;S.isWebGLCubeRenderTarget?(Array.isArray(he[O])?B=he[O][G]:B=he[O],dt=!0):S.samples>0&&R.useMultisampledRTT(S)===!1?B=It.get(S).__webglMultisampledFramebuffer:Array.isArray(he)?B=he[G]:B=he,E.copy(S.viewport),k.copy(S.scissor),F=S.scissorTest}else E.copy(kt).multiplyScalar(Y).floor(),k.copy(le).multiplyScalar(Y).floor(),F=Ce;if(xt.bindFramebuffer(D.FRAMEBUFFER,B)&&W&&xt.drawBuffers(S,B),xt.viewport(E),xt.scissor(k),xt.setScissorTest(F),dt){let Vt=It.get(S.texture);D.framebufferTexture2D(D.FRAMEBUFFER,D.COLOR_ATTACHMENT0,D.TEXTURE_CUBE_MAP_POSITIVE_X+O,Vt.__webglTexture,G)}else if(Et){let Vt=It.get(S.texture),oe=O||0;D.framebufferTextureLayer(D.FRAMEBUFFER,D.COLOR_ATTACHMENT0,Vt.__webglTexture,G||0,oe)}M=-1},this.readRenderTargetPixels=function(S,O,G,W,B,dt,Et){if(!(S&&S.isWebGLRenderTarget)){console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");return}let Ht=It.get(S).__webglFramebuffer;if(S.isWebGLCubeRenderTarget&&Et!==void 0&&(Ht=Ht[Et]),Ht){xt.bindFramebuffer(D.FRAMEBUFFER,Ht);try{let Vt=S.texture,oe=Vt.format,he=Vt.type;if(!Lt.textureFormatReadable(oe)){console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in RGBA or implementation defined format.");return}if(!Lt.textureTypeReadable(he)){console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in UnsignedByteType or implementation defined type.");return}O>=0&&O<=S.width-W&&G>=0&&G<=S.height-B&&D.readPixels(O,G,W,B,de.convert(oe),de.convert(he),dt)}finally{let Vt=P!==null?It.get(P).__webglFramebuffer:null;xt.bindFramebuffer(D.FRAMEBUFFER,Vt)}}},this.readRenderTargetPixelsAsync=async function(S,O,G,W,B,dt,Et){if(!(S&&S.isWebGLRenderTarget))throw new Error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let Ht=It.get(S).__webglFramebuffer;if(S.isWebGLCubeRenderTarget&&Et!==void 0&&(Ht=Ht[Et]),Ht){let Vt=S.texture,oe=Vt.format,he=Vt.type;if(!Lt.textureFormatReadable(oe))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in RGBA or implementation defined format.");if(!Lt.textureTypeReadable(he))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in UnsignedByteType or implementation defined type.");if(O>=0&&O<=S.width-W&&G>=0&&G<=S.height-B){xt.bindFramebuffer(D.FRAMEBUFFER,Ht);let Gt=D.createBuffer();D.bindBuffer(D.PIXEL_PACK_BUFFER,Gt),D.bufferData(D.PIXEL_PACK_BUFFER,dt.byteLength,D.STREAM_READ),D.readPixels(O,G,W,B,de.convert(oe),de.convert(he),0);let Me=P!==null?It.get(P).__webglFramebuffer:null;xt.bindFramebuffer(D.FRAMEBUFFER,Me);let Ve=D.fenceSync(D.SYNC_GPU_COMMANDS_COMPLETE,0);return D.flush(),await mm(D,Ve,4),D.bindBuffer(D.PIXEL_PACK_BUFFER,Gt),D.getBufferSubData(D.PIXEL_PACK_BUFFER,0,dt),D.deleteBuffer(Gt),D.deleteSync(Ve),dt}else throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: requested read bounds are out of range.")}},this.copyFramebufferToTexture=function(S,O=null,G=0){S.isTexture!==!0&&(uo("WebGLRenderer: copyFramebufferToTexture function signature has changed."),O=arguments[0]||null,S=arguments[1]);let W=Math.pow(2,-G),B=Math.floor(S.image.width*W),dt=Math.floor(S.image.height*W),Et=O!==null?O.x:0,Ht=O!==null?O.y:0;R.setTexture2D(S,0),D.copyTexSubImage2D(D.TEXTURE_2D,G,0,0,Et,Ht,B,dt),xt.unbindTexture()},this.copyTextureToTexture=function(S,O,G=null,W=null,B=0){S.isTexture!==!0&&(uo("WebGLRenderer: copyTextureToTexture function signature has changed."),W=arguments[0]||null,S=arguments[1],O=arguments[2],B=arguments[3]||0,G=null);let dt,Et,Ht,Vt,oe,he,Gt,Me,Ve,We=S.isCompressedTexture?S.mipmaps[B]:S.image;G!==null?(dt=G.max.x-G.min.x,Et=G.max.y-G.min.y,Ht=G.isBox3?G.max.z-G.min.z:1,Vt=G.min.x,oe=G.min.y,he=G.isBox3?G.min.z:0):(dt=We.width,Et=We.height,Ht=We.depth||1,Vt=0,oe=0,he=0),W!==null?(Gt=W.x,Me=W.y,Ve=W.z):(Gt=0,Me=0,Ve=0);let Xn=de.convert(O.format),Ie=de.convert(O.type),Yt;O.isData3DTexture?(R.setTexture3D(O,0),Yt=D.TEXTURE_3D):O.isDataArrayTexture||O.isCompressedArrayTexture?(R.setTexture2DArray(O,0),Yt=D.TEXTURE_2D_ARRAY):(R.setTexture2D(O,0),Yt=D.TEXTURE_2D),D.pixelStorei(D.UNPACK_FLIP_Y_WEBGL,O.flipY),D.pixelStorei(D.UNPACK_PREMULTIPLY_ALPHA_WEBGL,O.premultiplyAlpha),D.pixelStorei(D.UNPACK_ALIGNMENT,O.unpackAlignment);let Fi=D.getParameter(D.UNPACK_ROW_LENGTH),Pe=D.getParameter(D.UNPACK_IMAGE_HEIGHT),fi=D.getParameter(D.UNPACK_SKIP_PIXELS),ir=D.getParameter(D.UNPACK_SKIP_ROWS),Kn=D.getParameter(D.UNPACK_SKIP_IMAGES);D.pixelStorei(D.UNPACK_ROW_LENGTH,We.width),D.pixelStorei(D.UNPACK_IMAGE_HEIGHT,We.height),D.pixelStorei(D.UNPACK_SKIP_PIXELS,Vt),D.pixelStorei(D.UNPACK_SKIP_ROWS,oe),D.pixelStorei(D.UNPACK_SKIP_IMAGES,he);let Qr=S.isDataArrayTexture||S.isData3DTexture,Xe=O.isDataArrayTexture||O.isData3DTexture;if(S.isRenderTargetTexture||S.isDepthTexture){let Ti=It.get(S),to=It.get(O),si=It.get(Ti.__renderTarget),ts=It.get(to.__renderTarget);xt.bindFramebuffer(D.READ_FRAMEBUFFER,si.__webglFramebuffer),xt.bindFramebuffer(D.DRAW_FRAMEBUFFER,ts.__webglFramebuffer);for(let es=0;es<Ht;es++)Qr&&D.framebufferTextureLayer(D.READ_FRAMEBUFFER,D.COLOR_ATTACHMENT0,It.get(S).__webglTexture,B,he+es),S.isDepthTexture?(Xe&&D.framebufferTextureLayer(D.DRAW_FRAMEBUFFER,D.COLOR_ATTACHMENT0,It.get(O).__webglTexture,B,Ve+es),D.blitFramebuffer(Vt,oe,dt,Et,Gt,Me,dt,Et,D.DEPTH_BUFFER_BIT,D.NEAREST)):Xe?D.copyTexSubImage3D(Yt,B,Gt,Me,Ve+es,Vt,oe,dt,Et):D.copyTexSubImage2D(Yt,B,Gt,Me,Ve+es,Vt,oe,dt,Et);xt.bindFramebuffer(D.READ_FRAMEBUFFER,null),xt.bindFramebuffer(D.DRAW_FRAMEBUFFER,null)}else Xe?S.isDataTexture||S.isData3DTexture?D.texSubImage3D(Yt,B,Gt,Me,Ve,dt,Et,Ht,Xn,Ie,We.data):O.isCompressedArrayTexture?D.compressedTexSubImage3D(Yt,B,Gt,Me,Ve,dt,Et,Ht,Xn,We.data):D.texSubImage3D(Yt,B,Gt,Me,Ve,dt,Et,Ht,Xn,Ie,We):S.isDataTexture?D.texSubImage2D(D.TEXTURE_2D,B,Gt,Me,dt,Et,Xn,Ie,We.data):S.isCompressedTexture?D.compressedTexSubImage2D(D.TEXTURE_2D,B,Gt,Me,We.width,We.height,Xn,We.data):D.texSubImage2D(D.TEXTURE_2D,B,Gt,Me,dt,Et,Xn,Ie,We);D.pixelStorei(D.UNPACK_ROW_LENGTH,Fi),D.pixelStorei(D.UNPACK_IMAGE_HEIGHT,Pe),D.pixelStorei(D.UNPACK_SKIP_PIXELS,fi),D.pixelStorei(D.UNPACK_SKIP_ROWS,ir),D.pixelStorei(D.UNPACK_SKIP_IMAGES,Kn),B===0&&O.generateMipmaps&&D.generateMipmap(Yt),xt.unbindTexture()},this.copyTextureToTexture3D=function(S,O,G=null,W=null,B=0){return S.isTexture!==!0&&(uo("WebGLRenderer: copyTextureToTexture3D function signature has changed."),G=arguments[0]||null,W=arguments[1]||null,S=arguments[2],O=arguments[3],B=arguments[4]||0),uo('WebGLRenderer: copyTextureToTexture3D function has been deprecated. Use "copyTextureToTexture" instead.'),this.copyTextureToTexture(S,O,G,W,B)},this.initRenderTarget=function(S){It.get(S).__webglFramebuffer===void 0&&R.setupRenderTarget(S)},this.initTexture=function(S){S.isCubeTexture?R.setTextureCube(S,0):S.isData3DTexture?R.setTexture3D(S,0):S.isDataArrayTexture||S.isCompressedArrayTexture?R.setTexture2DArray(S,0):R.setTexture2D(S,0),xt.unbindTexture()},this.resetState=function(){T=0,C=0,P=null,xt.reset(),He.reset()},typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}get coordinateSystem(){return qi}get outputColorSpace(){return this._outputColorSpace}set outputColorSpace(t){this._outputColorSpace=t;let e=this.getContext();e.drawingBufferColorspace=be._getDrawingBufferColorSpace(t),e.unpackColorSpace=be._getUnpackColorSpace()}};var zr=class extends cn{constructor(){super(),this.isScene=!0,this.type="Scene",this.background=null,this.environment=null,this.fog=null,this.backgroundBlurriness=0,this.backgroundIntensity=1,this.backgroundRotation=new xn,this.environmentIntensity=1,this.environmentRotation=new xn,this.overrideMaterial=null,typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}copy(t,e){return super.copy(t,e),t.background!==null&&(this.background=t.background.clone()),t.environment!==null&&(this.environment=t.environment.clone()),t.fog!==null&&(this.fog=t.fog.clone()),this.backgroundBlurriness=t.backgroundBlurriness,this.backgroundIntensity=t.backgroundIntensity,this.backgroundRotation.copy(t.backgroundRotation),this.environmentIntensity=t.environmentIntensity,this.environmentRotation.copy(t.environmentRotation),t.overrideMaterial!==null&&(this.overrideMaterial=t.overrideMaterial.clone()),this.matrixAutoUpdate=t.matrixAutoUpdate,this}toJSON(t){let e=super.toJSON(t);return this.fog!==null&&(e.object.fog=this.fog.toJSON()),this.backgroundBlurriness>0&&(e.object.backgroundBlurriness=this.backgroundBlurriness),this.backgroundIntensity!==1&&(e.object.backgroundIntensity=this.backgroundIntensity),e.object.backgroundRotation=this.backgroundRotation.toArray(),this.environmentIntensity!==1&&(e.object.environmentIntensity=this.environmentIntensity),e.object.environmentRotation=this.environmentRotation.toArray(),e}},Ha=class{constructor(t,e){this.isInterleavedBuffer=!0,this.array=t,this.stride=e,this.count=t!==void 0?t.length/e:0,this.usage=Wc,this.updateRanges=[],this.version=0,this.uuid=Yi()}onUploadCallback(){}set needsUpdate(t){t===!0&&this.version++}setUsage(t){return this.usage=t,this}addUpdateRange(t,e){this.updateRanges.push({start:t,count:e})}clearUpdateRanges(){this.updateRanges.length=0}copy(t){return this.array=new t.array.constructor(t.array),this.count=t.count,this.stride=t.stride,this.usage=t.usage,this}copyAt(t,e,n){t*=this.stride,n*=e.stride;for(let s=0,r=this.stride;s<r;s++)this.array[t+s]=e.array[n+s];return this}set(t,e=0){return this.array.set(t,e),this}clone(t){t.arrayBuffers===void 0&&(t.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Yi()),t.arrayBuffers[this.array.buffer._uuid]===void 0&&(t.arrayBuffers[this.array.buffer._uuid]=this.array.slice(0).buffer);let e=new this.array.constructor(t.arrayBuffers[this.array.buffer._uuid]),n=new this.constructor(e,this.stride);return n.setUsage(this.usage),n}onUpload(t){return this.onUploadCallback=t,this}toJSON(t){return t.arrayBuffers===void 0&&(t.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Yi()),t.arrayBuffers[this.array.buffer._uuid]===void 0&&(t.arrayBuffers[this.array.buffer._uuid]=Array.from(new Uint32Array(this.array.buffer))),{uuid:this.uuid,buffer:this.array.buffer._uuid,type:this.array.constructor.name,stride:this.stride}}},Nn=new L,Mo=class i{constructor(t,e,n,s=!1){this.isInterleavedBufferAttribute=!0,this.name="",this.data=t,this.itemSize=e,this.offset=n,this.normalized=s}get count(){return this.data.count}get array(){return this.data.array}set needsUpdate(t){this.data.needsUpdate=t}applyMatrix4(t){for(let e=0,n=this.data.count;e<n;e++)Nn.fromBufferAttribute(this,e),Nn.applyMatrix4(t),this.setXYZ(e,Nn.x,Nn.y,Nn.z);return this}applyNormalMatrix(t){for(let e=0,n=this.count;e<n;e++)Nn.fromBufferAttribute(this,e),Nn.applyNormalMatrix(t),this.setXYZ(e,Nn.x,Nn.y,Nn.z);return this}transformDirection(t){for(let e=0,n=this.count;e<n;e++)Nn.fromBufferAttribute(this,e),Nn.transformDirection(t),this.setXYZ(e,Nn.x,Nn.y,Nn.z);return this}getComponent(t,e){let n=this.array[t*this.data.stride+this.offset+e];return this.normalized&&(n=Ri(n,this.array)),n}setComponent(t,e,n){return this.normalized&&(n=Fe(n,this.array)),this.data.array[t*this.data.stride+this.offset+e]=n,this}setX(t,e){return this.normalized&&(e=Fe(e,this.array)),this.data.array[t*this.data.stride+this.offset]=e,this}setY(t,e){return this.normalized&&(e=Fe(e,this.array)),this.data.array[t*this.data.stride+this.offset+1]=e,this}setZ(t,e){return this.normalized&&(e=Fe(e,this.array)),this.data.array[t*this.data.stride+this.offset+2]=e,this}setW(t,e){return this.normalized&&(e=Fe(e,this.array)),this.data.array[t*this.data.stride+this.offset+3]=e,this}getX(t){let e=this.data.array[t*this.data.stride+this.offset];return this.normalized&&(e=Ri(e,this.array)),e}getY(t){let e=this.data.array[t*this.data.stride+this.offset+1];return this.normalized&&(e=Ri(e,this.array)),e}getZ(t){let e=this.data.array[t*this.data.stride+this.offset+2];return this.normalized&&(e=Ri(e,this.array)),e}getW(t){let e=this.data.array[t*this.data.stride+this.offset+3];return this.normalized&&(e=Ri(e,this.array)),e}setXY(t,e,n){return t=t*this.data.stride+this.offset,this.normalized&&(e=Fe(e,this.array),n=Fe(n,this.array)),this.data.array[t+0]=e,this.data.array[t+1]=n,this}setXYZ(t,e,n,s){return t=t*this.data.stride+this.offset,this.normalized&&(e=Fe(e,this.array),n=Fe(n,this.array),s=Fe(s,this.array)),this.data.array[t+0]=e,this.data.array[t+1]=n,this.data.array[t+2]=s,this}setXYZW(t,e,n,s,r){return t=t*this.data.stride+this.offset,this.normalized&&(e=Fe(e,this.array),n=Fe(n,this.array),s=Fe(s,this.array),r=Fe(r,this.array)),this.data.array[t+0]=e,this.data.array[t+1]=n,this.data.array[t+2]=s,this.data.array[t+3]=r,this}clone(t){if(t===void 0){console.log("THREE.InterleavedBufferAttribute.clone(): Cloning an interleaved buffer attribute will de-interleave buffer data.");let e=[];for(let n=0;n<this.count;n++){let s=n*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)e.push(this.data.array[s+r])}return new we(new this.array.constructor(e),this.itemSize,this.normalized)}else return t.interleavedBuffers===void 0&&(t.interleavedBuffers={}),t.interleavedBuffers[this.data.uuid]===void 0&&(t.interleavedBuffers[this.data.uuid]=this.data.clone(t)),new i(t.interleavedBuffers[this.data.uuid],this.itemSize,this.offset,this.normalized)}toJSON(t){if(t===void 0){console.log("THREE.InterleavedBufferAttribute.toJSON(): Serializing an interleaved buffer attribute will de-interleave buffer data.");let e=[];for(let n=0;n<this.count;n++){let s=n*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)e.push(this.data.array[s+r])}return{itemSize:this.itemSize,type:this.array.constructor.name,array:e,normalized:this.normalized}}else return t.interleavedBuffers===void 0&&(t.interleavedBuffers={}),t.interleavedBuffers[this.data.uuid]===void 0&&(t.interleavedBuffers[this.data.uuid]=this.data.toJSON(t)),{isInterleavedBufferAttribute:!0,itemSize:this.itemSize,data:this.data.uuid,offset:this.offset,normalized:this.normalized}}},xs=class extends Ii{static get type(){return"SpriteMaterial"}constructor(t){super(),this.isSpriteMaterial=!0,this.color=new $t(16777215),this.map=null,this.alphaMap=null,this.rotation=0,this.sizeAttenuation=!0,this.transparent=!0,this.fog=!0,this.setValues(t)}copy(t){return super.copy(t),this.color.copy(t.color),this.map=t.map,this.alphaMap=t.alphaMap,this.rotation=t.rotation,this.sizeAttenuation=t.sizeAttenuation,this.fog=t.fog,this}},yr,ro=new L,_r=new L,vr=new L,br=new Q,oo=new Q,uf=new ne,ga=new L,ao=new L,xa=new L,Rd=new Q,Ql=new Q,Cd=new Q,Vs=class extends cn{constructor(t=new xs){if(super(),this.isSprite=!0,this.type="Sprite",yr===void 0){yr=new Oe;let e=new Float32Array([-.5,-.5,0,0,0,.5,-.5,0,1,0,.5,.5,0,1,1,-.5,.5,0,0,1]),n=new Ha(e,5);yr.setIndex([0,1,2,0,2,3]),yr.setAttribute("position",new Mo(n,3,0,!1)),yr.setAttribute("uv",new Mo(n,2,3,!1))}this.geometry=yr,this.material=t,this.center=new Q(.5,.5)}raycast(t,e){t.camera===null&&console.error('THREE.Sprite: "Raycaster.camera" needs to be set in order to raycast against sprites.'),_r.setFromMatrixScale(this.matrixWorld),uf.copy(t.camera.matrixWorld),this.modelViewMatrix.multiplyMatrices(t.camera.matrixWorldInverse,this.matrixWorld),vr.setFromMatrixPosition(this.modelViewMatrix),t.camera.isPerspectiveCamera&&this.material.sizeAttenuation===!1&&_r.multiplyScalar(-vr.z);let n=this.material.rotation,s,r;n!==0&&(r=Math.cos(n),s=Math.sin(n));let o=this.center;ya(ga.set(-.5,-.5,0),vr,o,_r,s,r),ya(ao.set(.5,-.5,0),vr,o,_r,s,r),ya(xa.set(.5,.5,0),vr,o,_r,s,r),Rd.set(0,0),Ql.set(1,0),Cd.set(1,1);let a=t.ray.intersectTriangle(ga,ao,xa,!1,ro);if(a===null&&(ya(ao.set(-.5,.5,0),vr,o,_r,s,r),Ql.set(0,1),a=t.ray.intersectTriangle(ga,xa,ao,!1,ro),a===null))return;let l=t.ray.origin.distanceTo(ro);l<t.near||l>t.far||e.push({distance:l,point:ro.clone(),uv:cs.getInterpolation(ro,ga,ao,xa,Rd,Ql,Cd,new Q),face:null,object:this})}copy(t,e){return super.copy(t,e),t.center!==void 0&&this.center.copy(t.center),this.material=t.material,this}};function ya(i,t,e,n,s,r){br.subVectors(i,e).addScalar(.5).multiply(n),s!==void 0?(oo.x=r*br.x-s*br.y,oo.y=s*br.x+r*br.y):oo.copy(br),i.copy(t),i.x+=oo.x,i.y+=oo.y,i.applyMatrix4(uf)}var Gs=class extends Fn{constructor(t=null,e=1,n=1,s,r,o,a,l,c=kn,h=kn,u,d){super(null,o,a,l,c,h,s,r,u,d),this.isDataTexture=!0,this.image={data:t,width:e,height:n},this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}};var Ws=class extends we{constructor(t,e,n,s=1){super(t,e,n),this.isInstancedBufferAttribute=!0,this.meshPerAttribute=s}copy(t){return super.copy(t),this.meshPerAttribute=t.meshPerAttribute,this}toJSON(){let t=super.toJSON();return t.meshPerAttribute=this.meshPerAttribute,t.isInstancedBufferAttribute=!0,t}},Mr=new ne,Id=new ne,_a=[],Pd=new xi,u_=new ne,lo=new _t,co=new gs,Va=class extends _t{constructor(t,e,n){super(t,e),this.isInstancedMesh=!0,this.instanceMatrix=new Ws(new Float32Array(n*16),16),this.instanceColor=null,this.morphTexture=null,this.count=n,this.boundingBox=null,this.boundingSphere=null;for(let s=0;s<n;s++)this.setMatrixAt(s,u_)}computeBoundingBox(){let t=this.geometry,e=this.count;this.boundingBox===null&&(this.boundingBox=new xi),t.boundingBox===null&&t.computeBoundingBox(),this.boundingBox.makeEmpty();for(let n=0;n<e;n++)this.getMatrixAt(n,Mr),Pd.copy(t.boundingBox).applyMatrix4(Mr),this.boundingBox.union(Pd)}computeBoundingSphere(){let t=this.geometry,e=this.count;this.boundingSphere===null&&(this.boundingSphere=new gs),t.boundingSphere===null&&t.computeBoundingSphere(),this.boundingSphere.makeEmpty();for(let n=0;n<e;n++)this.getMatrixAt(n,Mr),co.copy(t.boundingSphere).applyMatrix4(Mr),this.boundingSphere.union(co)}copy(t,e){return super.copy(t,e),this.instanceMatrix.copy(t.instanceMatrix),t.morphTexture!==null&&(this.morphTexture=t.morphTexture.clone()),t.instanceColor!==null&&(this.instanceColor=t.instanceColor.clone()),this.count=t.count,t.boundingBox!==null&&(this.boundingBox=t.boundingBox.clone()),t.boundingSphere!==null&&(this.boundingSphere=t.boundingSphere.clone()),this}getColorAt(t,e){e.fromArray(this.instanceColor.array,t*3)}getMatrixAt(t,e){e.fromArray(this.instanceMatrix.array,t*16)}getMorphAt(t,e){let n=e.morphTargetInfluences,s=this.morphTexture.source.data.data,r=n.length+1,o=t*r+1;for(let a=0;a<n.length;a++)n[a]=s[o+a]}raycast(t,e){let n=this.matrixWorld,s=this.count;if(lo.geometry=this.geometry,lo.material=this.material,lo.material!==void 0&&(this.boundingSphere===null&&this.computeBoundingSphere(),co.copy(this.boundingSphere),co.applyMatrix4(n),t.ray.intersectsSphere(co)!==!1))for(let r=0;r<s;r++){this.getMatrixAt(r,Mr),Id.multiplyMatrices(n,Mr),lo.matrixWorld=Id,lo.raycast(t,_a);for(let o=0,a=_a.length;o<a;o++){let l=_a[o];l.instanceId=r,l.object=this,e.push(l)}_a.length=0}}setColorAt(t,e){this.instanceColor===null&&(this.instanceColor=new Ws(new Float32Array(this.instanceMatrix.count*3).fill(1),3)),e.toArray(this.instanceColor.array,t*3)}setMatrixAt(t,e){e.toArray(this.instanceMatrix.array,t*16)}setMorphAt(t,e){let n=e.morphTargetInfluences,s=n.length+1;this.morphTexture===null&&(this.morphTexture=new Gs(new Float32Array(s*this.count),s,this.count,Uo,Ci));let r=this.morphTexture.source.data.data,o=0;for(let c=0;c<n.length;c++)o+=n[c];let a=this.geometry.morphTargetsRelative?1:1-o,l=s*t;r[l]=a,r.set(n,l+1)}updateMorphTargets(){}dispose(){return this.dispatchEvent({type:"dispose"}),this.morphTexture!==null&&(this.morphTexture.dispose(),this.morphTexture=null),this}};var lh=class extends Ii{static get type(){return"PointsMaterial"}constructor(t){super(),this.isPointsMaterial=!0,this.color=new $t(16777215),this.map=null,this.alphaMap=null,this.size=1,this.sizeAttenuation=!0,this.fog=!0,this.setValues(t)}copy(t){return super.copy(t),this.color.copy(t.color),this.map=t.map,this.alphaMap=t.alphaMap,this.size=t.size,this.sizeAttenuation=t.sizeAttenuation,this.fog=t.fog,this}},Ld=new ne,ch=new _o,va=new gs,ba=new L,Ga=class extends cn{constructor(t=new Oe,e=new lh){super(),this.isPoints=!0,this.type="Points",this.geometry=t,this.material=e,this.updateMorphTargets()}copy(t,e){return super.copy(t,e),this.material=Array.isArray(t.material)?t.material.slice():t.material,this.geometry=t.geometry,this}raycast(t,e){let n=this.geometry,s=this.matrixWorld,r=t.params.Points.threshold,o=n.drawRange;if(n.boundingSphere===null&&n.computeBoundingSphere(),va.copy(n.boundingSphere),va.applyMatrix4(s),va.radius+=r,t.ray.intersectsSphere(va)===!1)return;Ld.copy(s).invert(),ch.copy(t.ray).applyMatrix4(Ld);let a=r/((this.scale.x+this.scale.y+this.scale.z)/3),l=a*a,c=n.index,u=n.attributes.position;if(c!==null){let d=Math.max(0,o.start),f=Math.min(c.count,o.start+o.count);for(let g=d,x=f;g<x;g++){let m=c.getX(g);ba.fromBufferAttribute(u,m),Dd(ba,m,l,s,t,e,this)}}else{let d=Math.max(0,o.start),f=Math.min(u.count,o.start+o.count);for(let g=d,x=f;g<x;g++)ba.fromBufferAttribute(u,g),Dd(ba,g,l,s,t,e,this)}}updateMorphTargets(){let e=this.geometry.morphAttributes,n=Object.keys(e);if(n.length>0){let s=e[n[0]];if(s!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let r=0,o=s.length;r<o;r++){let a=s[r].name||String(r);this.morphTargetInfluences.push(0),this.morphTargetDictionary[a]=r}}}}};function Dd(i,t,e,n,s,r,o){let a=ch.distanceSqToPoint(i);if(a<e){let l=new L;ch.closestPointToPoint(i,l),l.applyMatrix4(n);let c=s.ray.origin.distanceTo(l);if(c<s.near||c>s.far)return;r.push({distance:c,distanceToRay:Math.sqrt(a),point:l,index:t,face:null,faceIndex:null,barycoord:null,object:o})}}var Xs=class extends Fn{constructor(t,e,n,s,r,o,a,l,c){super(t,e,n,s,r,o,a,l,c),this.isCanvasTexture=!0,this.needsUpdate=!0}},ai=class{constructor(){this.type="Curve",this.arcLengthDivisions=200}getPoint(){return console.warn("THREE.Curve: .getPoint() not implemented."),null}getPointAt(t,e){let n=this.getUtoTmapping(t);return this.getPoint(n,e)}getPoints(t=5){let e=[];for(let n=0;n<=t;n++)e.push(this.getPoint(n/t));return e}getSpacedPoints(t=5){let e=[];for(let n=0;n<=t;n++)e.push(this.getPointAt(n/t));return e}getLength(){let t=this.getLengths();return t[t.length-1]}getLengths(t=this.arcLengthDivisions){if(this.cacheArcLengths&&this.cacheArcLengths.length===t+1&&!this.needsUpdate)return this.cacheArcLengths;this.needsUpdate=!1;let e=[],n,s=this.getPoint(0),r=0;e.push(0);for(let o=1;o<=t;o++)n=this.getPoint(o/t),r+=n.distanceTo(s),e.push(r),s=n;return this.cacheArcLengths=e,e}updateArcLengths(){this.needsUpdate=!0,this.getLengths()}getUtoTmapping(t,e){let n=this.getLengths(),s=0,r=n.length,o;e?o=e:o=t*n[r-1];let a=0,l=r-1,c;for(;a<=l;)if(s=Math.floor(a+(l-a)/2),c=n[s]-o,c<0)a=s+1;else if(c>0)l=s-1;else{l=s;break}if(s=l,n[s]===o)return s/(r-1);let h=n[s],d=n[s+1]-h,f=(o-h)/d;return(s+f)/(r-1)}getTangent(t,e){let s=t-1e-4,r=t+1e-4;s<0&&(s=0),r>1&&(r=1);let o=this.getPoint(s),a=this.getPoint(r),l=e||(o.isVector2?new Q:new L);return l.copy(a).sub(o).normalize(),l}getTangentAt(t,e){let n=this.getUtoTmapping(t);return this.getTangent(n,e)}computeFrenetFrames(t,e){let n=new L,s=[],r=[],o=[],a=new L,l=new ne;for(let f=0;f<=t;f++){let g=f/t;s[f]=this.getTangentAt(g,new L)}r[0]=new L,o[0]=new L;let c=Number.MAX_VALUE,h=Math.abs(s[0].x),u=Math.abs(s[0].y),d=Math.abs(s[0].z);h<=c&&(c=h,n.set(1,0,0)),u<=c&&(c=u,n.set(0,1,0)),d<=c&&n.set(0,0,1),a.crossVectors(s[0],n).normalize(),r[0].crossVectors(s[0],a),o[0].crossVectors(s[0],r[0]);for(let f=1;f<=t;f++){if(r[f]=r[f-1].clone(),o[f]=o[f-1].clone(),a.crossVectors(s[f-1],s[f]),a.length()>Number.EPSILON){a.normalize();let g=Math.acos(vn(s[f-1].dot(s[f]),-1,1));r[f].applyMatrix4(l.makeRotationAxis(a,g))}o[f].crossVectors(s[f],r[f])}if(e===!0){let f=Math.acos(vn(r[0].dot(r[t]),-1,1));f/=t,s[0].dot(a.crossVectors(r[0],r[t]))>0&&(f=-f);for(let g=1;g<=t;g++)r[g].applyMatrix4(l.makeRotationAxis(s[g],f*g)),o[g].crossVectors(s[g],r[g])}return{tangents:s,normals:r,binormals:o}}clone(){return new this.constructor().copy(this)}copy(t){return this.arcLengthDivisions=t.arcLengthDivisions,this}toJSON(){let t={metadata:{version:4.6,type:"Curve",generator:"Curve.toJSON"}};return t.arcLengthDivisions=this.arcLengthDivisions,t.type=this.type,t}fromJSON(t){return this.arcLengthDivisions=t.arcLengthDivisions,this}},wo=class extends ai{constructor(t=0,e=0,n=1,s=1,r=0,o=Math.PI*2,a=!1,l=0){super(),this.isEllipseCurve=!0,this.type="EllipseCurve",this.aX=t,this.aY=e,this.xRadius=n,this.yRadius=s,this.aStartAngle=r,this.aEndAngle=o,this.aClockwise=a,this.aRotation=l}getPoint(t,e=new Q){let n=e,s=Math.PI*2,r=this.aEndAngle-this.aStartAngle,o=Math.abs(r)<Number.EPSILON;for(;r<0;)r+=s;for(;r>s;)r-=s;r<Number.EPSILON&&(o?r=0:r=s),this.aClockwise===!0&&!o&&(r===s?r=-s:r=r-s);let a=this.aStartAngle+t*r,l=this.aX+this.xRadius*Math.cos(a),c=this.aY+this.yRadius*Math.sin(a);if(this.aRotation!==0){let h=Math.cos(this.aRotation),u=Math.sin(this.aRotation),d=l-this.aX,f=c-this.aY;l=d*h-f*u+this.aX,c=d*u+f*h+this.aY}return n.set(l,c)}copy(t){return super.copy(t),this.aX=t.aX,this.aY=t.aY,this.xRadius=t.xRadius,this.yRadius=t.yRadius,this.aStartAngle=t.aStartAngle,this.aEndAngle=t.aEndAngle,this.aClockwise=t.aClockwise,this.aRotation=t.aRotation,this}toJSON(){let t=super.toJSON();return t.aX=this.aX,t.aY=this.aY,t.xRadius=this.xRadius,t.yRadius=this.yRadius,t.aStartAngle=this.aStartAngle,t.aEndAngle=this.aEndAngle,t.aClockwise=this.aClockwise,t.aRotation=this.aRotation,t}fromJSON(t){return super.fromJSON(t),this.aX=t.aX,this.aY=t.aY,this.xRadius=t.xRadius,this.yRadius=t.yRadius,this.aStartAngle=t.aStartAngle,this.aEndAngle=t.aEndAngle,this.aClockwise=t.aClockwise,this.aRotation=t.aRotation,this}},hh=class extends wo{constructor(t,e,n,s,r,o){super(t,e,n,n,s,r,o),this.isArcCurve=!0,this.type="ArcCurve"}};function Gh(){let i=0,t=0,e=0,n=0;function s(r,o,a,l){i=r,t=a,e=-3*r+3*o-2*a-l,n=2*r-2*o+a+l}return{initCatmullRom:function(r,o,a,l,c){s(o,a,c*(a-r),c*(l-o))},initNonuniformCatmullRom:function(r,o,a,l,c,h,u){let d=(o-r)/c-(a-r)/(c+h)+(a-o)/h,f=(a-o)/h-(l-o)/(h+u)+(l-a)/u;d*=h,f*=h,s(o,a,d,f)},calc:function(r){let o=r*r,a=o*r;return i+t*r+e*o+n*a}}}var Ma=new L,tc=new Gh,ec=new Gh,nc=new Gh,So=class extends ai{constructor(t=[],e=!1,n="centripetal",s=.5){super(),this.isCatmullRomCurve3=!0,this.type="CatmullRomCurve3",this.points=t,this.closed=e,this.curveType=n,this.tension=s}getPoint(t,e=new L){let n=e,s=this.points,r=s.length,o=(r-(this.closed?0:1))*t,a=Math.floor(o),l=o-a;this.closed?a+=a>0?0:(Math.floor(Math.abs(a)/r)+1)*r:l===0&&a===r-1&&(a=r-2,l=1);let c,h;this.closed||a>0?c=s[(a-1)%r]:(Ma.subVectors(s[0],s[1]).add(s[0]),c=Ma);let u=s[a%r],d=s[(a+1)%r];if(this.closed||a+2<r?h=s[(a+2)%r]:(Ma.subVectors(s[r-1],s[r-2]).add(s[r-1]),h=Ma),this.curveType==="centripetal"||this.curveType==="chordal"){let f=this.curveType==="chordal"?.5:.25,g=Math.pow(c.distanceToSquared(u),f),x=Math.pow(u.distanceToSquared(d),f),m=Math.pow(d.distanceToSquared(h),f);x<1e-4&&(x=1),g<1e-4&&(g=x),m<1e-4&&(m=x),tc.initNonuniformCatmullRom(c.x,u.x,d.x,h.x,g,x,m),ec.initNonuniformCatmullRom(c.y,u.y,d.y,h.y,g,x,m),nc.initNonuniformCatmullRom(c.z,u.z,d.z,h.z,g,x,m)}else this.curveType==="catmullrom"&&(tc.initCatmullRom(c.x,u.x,d.x,h.x,this.tension),ec.initCatmullRom(c.y,u.y,d.y,h.y,this.tension),nc.initCatmullRom(c.z,u.z,d.z,h.z,this.tension));return n.set(tc.calc(l),ec.calc(l),nc.calc(l)),n}copy(t){super.copy(t),this.points=[];for(let e=0,n=t.points.length;e<n;e++){let s=t.points[e];this.points.push(s.clone())}return this.closed=t.closed,this.curveType=t.curveType,this.tension=t.tension,this}toJSON(){let t=super.toJSON();t.points=[];for(let e=0,n=this.points.length;e<n;e++){let s=this.points[e];t.points.push(s.toArray())}return t.closed=this.closed,t.curveType=this.curveType,t.tension=this.tension,t}fromJSON(t){super.fromJSON(t),this.points=[];for(let e=0,n=t.points.length;e<n;e++){let s=t.points[e];this.points.push(new L().fromArray(s))}return this.closed=t.closed,this.curveType=t.curveType,this.tension=t.tension,this}};function Ud(i,t,e,n,s){let r=(n-t)*.5,o=(s-e)*.5,a=i*i,l=i*a;return(2*e-2*n+r+o)*l+(-3*e+3*n-2*r-o)*a+r*i+e}function d_(i,t){let e=1-i;return e*e*t}function f_(i,t){return 2*(1-i)*i*t}function p_(i,t){return i*i*t}function mo(i,t,e,n){return d_(i,t)+f_(i,e)+p_(i,n)}function m_(i,t){let e=1-i;return e*e*e*t}function g_(i,t){let e=1-i;return 3*e*e*i*t}function x_(i,t){return 3*(1-i)*i*i*t}function y_(i,t){return i*i*i*t}function go(i,t,e,n,s){return m_(i,t)+g_(i,e)+x_(i,n)+y_(i,s)}var Wa=class extends ai{constructor(t=new Q,e=new Q,n=new Q,s=new Q){super(),this.isCubicBezierCurve=!0,this.type="CubicBezierCurve",this.v0=t,this.v1=e,this.v2=n,this.v3=s}getPoint(t,e=new Q){let n=e,s=this.v0,r=this.v1,o=this.v2,a=this.v3;return n.set(go(t,s.x,r.x,o.x,a.x),go(t,s.y,r.y,o.y,a.y)),n}copy(t){return super.copy(t),this.v0.copy(t.v0),this.v1.copy(t.v1),this.v2.copy(t.v2),this.v3.copy(t.v3),this}toJSON(){let t=super.toJSON();return t.v0=this.v0.toArray(),t.v1=this.v1.toArray(),t.v2=this.v2.toArray(),t.v3=this.v3.toArray(),t}fromJSON(t){return super.fromJSON(t),this.v0.fromArray(t.v0),this.v1.fromArray(t.v1),this.v2.fromArray(t.v2),this.v3.fromArray(t.v3),this}},uh=class extends ai{constructor(t=new L,e=new L,n=new L,s=new L){super(),this.isCubicBezierCurve3=!0,this.type="CubicBezierCurve3",this.v0=t,this.v1=e,this.v2=n,this.v3=s}getPoint(t,e=new L){let n=e,s=this.v0,r=this.v1,o=this.v2,a=this.v3;return n.set(go(t,s.x,r.x,o.x,a.x),go(t,s.y,r.y,o.y,a.y),go(t,s.z,r.z,o.z,a.z)),n}copy(t){return super.copy(t),this.v0.copy(t.v0),this.v1.copy(t.v1),this.v2.copy(t.v2),this.v3.copy(t.v3),this}toJSON(){let t=super.toJSON();return t.v0=this.v0.toArray(),t.v1=this.v1.toArray(),t.v2=this.v2.toArray(),t.v3=this.v3.toArray(),t}fromJSON(t){return super.fromJSON(t),this.v0.fromArray(t.v0),this.v1.fromArray(t.v1),this.v2.fromArray(t.v2),this.v3.fromArray(t.v3),this}},Xa=class extends ai{constructor(t=new Q,e=new Q){super(),this.isLineCurve=!0,this.type="LineCurve",this.v1=t,this.v2=e}getPoint(t,e=new Q){let n=e;return t===1?n.copy(this.v2):(n.copy(this.v2).sub(this.v1),n.multiplyScalar(t).add(this.v1)),n}getPointAt(t,e){return this.getPoint(t,e)}getTangent(t,e=new Q){return e.subVectors(this.v2,this.v1).normalize()}getTangentAt(t,e){return this.getTangent(t,e)}copy(t){return super.copy(t),this.v1.copy(t.v1),this.v2.copy(t.v2),this}toJSON(){let t=super.toJSON();return t.v1=this.v1.toArray(),t.v2=this.v2.toArray(),t}fromJSON(t){return super.fromJSON(t),this.v1.fromArray(t.v1),this.v2.fromArray(t.v2),this}},dh=class extends ai{constructor(t=new L,e=new L){super(),this.isLineCurve3=!0,this.type="LineCurve3",this.v1=t,this.v2=e}getPoint(t,e=new L){let n=e;return t===1?n.copy(this.v2):(n.copy(this.v2).sub(this.v1),n.multiplyScalar(t).add(this.v1)),n}getPointAt(t,e){return this.getPoint(t,e)}getTangent(t,e=new L){return e.subVectors(this.v2,this.v1).normalize()}getTangentAt(t,e){return this.getTangent(t,e)}copy(t){return super.copy(t),this.v1.copy(t.v1),this.v2.copy(t.v2),this}toJSON(){let t=super.toJSON();return t.v1=this.v1.toArray(),t.v2=this.v2.toArray(),t}fromJSON(t){return super.fromJSON(t),this.v1.fromArray(t.v1),this.v2.fromArray(t.v2),this}},qa=class extends ai{constructor(t=new Q,e=new Q,n=new Q){super(),this.isQuadraticBezierCurve=!0,this.type="QuadraticBezierCurve",this.v0=t,this.v1=e,this.v2=n}getPoint(t,e=new Q){let n=e,s=this.v0,r=this.v1,o=this.v2;return n.set(mo(t,s.x,r.x,o.x),mo(t,s.y,r.y,o.y)),n}copy(t){return super.copy(t),this.v0.copy(t.v0),this.v1.copy(t.v1),this.v2.copy(t.v2),this}toJSON(){let t=super.toJSON();return t.v0=this.v0.toArray(),t.v1=this.v1.toArray(),t.v2=this.v2.toArray(),t}fromJSON(t){return super.fromJSON(t),this.v0.fromArray(t.v0),this.v1.fromArray(t.v1),this.v2.fromArray(t.v2),this}},fh=class extends ai{constructor(t=new L,e=new L,n=new L){super(),this.isQuadraticBezierCurve3=!0,this.type="QuadraticBezierCurve3",this.v0=t,this.v1=e,this.v2=n}getPoint(t,e=new L){let n=e,s=this.v0,r=this.v1,o=this.v2;return n.set(mo(t,s.x,r.x,o.x),mo(t,s.y,r.y,o.y),mo(t,s.z,r.z,o.z)),n}copy(t){return super.copy(t),this.v0.copy(t.v0),this.v1.copy(t.v1),this.v2.copy(t.v2),this}toJSON(){let t=super.toJSON();return t.v0=this.v0.toArray(),t.v1=this.v1.toArray(),t.v2=this.v2.toArray(),t}fromJSON(t){return super.fromJSON(t),this.v0.fromArray(t.v0),this.v1.fromArray(t.v1),this.v2.fromArray(t.v2),this}},Ya=class extends ai{constructor(t=[]){super(),this.isSplineCurve=!0,this.type="SplineCurve",this.points=t}getPoint(t,e=new Q){let n=e,s=this.points,r=(s.length-1)*t,o=Math.floor(r),a=r-o,l=s[o===0?o:o-1],c=s[o],h=s[o>s.length-2?s.length-1:o+1],u=s[o>s.length-3?s.length-1:o+2];return n.set(Ud(a,l.x,c.x,h.x,u.x),Ud(a,l.y,c.y,h.y,u.y)),n}copy(t){super.copy(t),this.points=[];for(let e=0,n=t.points.length;e<n;e++){let s=t.points[e];this.points.push(s.clone())}return this}toJSON(){let t=super.toJSON();t.points=[];for(let e=0,n=this.points.length;e<n;e++){let s=this.points[e];t.points.push(s.toArray())}return t}fromJSON(t){super.fromJSON(t),this.points=[];for(let e=0,n=t.points.length;e<n;e++){let s=t.points[e];this.points.push(new Q().fromArray(s))}return this}},ph=Object.freeze({__proto__:null,ArcCurve:hh,CatmullRomCurve3:So,CubicBezierCurve:Wa,CubicBezierCurve3:uh,EllipseCurve:wo,LineCurve:Xa,LineCurve3:dh,QuadraticBezierCurve:qa,QuadraticBezierCurve3:fh,SplineCurve:Ya}),mh=class extends ai{constructor(){super(),this.type="CurvePath",this.curves=[],this.autoClose=!1}add(t){this.curves.push(t)}closePath(){let t=this.curves[0].getPoint(0),e=this.curves[this.curves.length-1].getPoint(1);if(!t.equals(e)){let n=t.isVector2===!0?"LineCurve":"LineCurve3";this.curves.push(new ph[n](e,t))}return this}getPoint(t,e){let n=t*this.getLength(),s=this.getCurveLengths(),r=0;for(;r<s.length;){if(s[r]>=n){let o=s[r]-n,a=this.curves[r],l=a.getLength(),c=l===0?0:1-o/l;return a.getPointAt(c,e)}r++}return null}getLength(){let t=this.getCurveLengths();return t[t.length-1]}updateArcLengths(){this.needsUpdate=!0,this.cacheLengths=null,this.getCurveLengths()}getCurveLengths(){if(this.cacheLengths&&this.cacheLengths.length===this.curves.length)return this.cacheLengths;let t=[],e=0;for(let n=0,s=this.curves.length;n<s;n++)e+=this.curves[n].getLength(),t.push(e);return this.cacheLengths=t,t}getSpacedPoints(t=40){let e=[];for(let n=0;n<=t;n++)e.push(this.getPoint(n/t));return this.autoClose&&e.push(e[0]),e}getPoints(t=12){let e=[],n;for(let s=0,r=this.curves;s<r.length;s++){let o=r[s],a=o.isEllipseCurve?t*2:o.isLineCurve||o.isLineCurve3?1:o.isSplineCurve?t*o.points.length:t,l=o.getPoints(a);for(let c=0;c<l.length;c++){let h=l[c];n&&n.equals(h)||(e.push(h),n=h)}}return this.autoClose&&e.length>1&&!e[e.length-1].equals(e[0])&&e.push(e[0]),e}copy(t){super.copy(t),this.curves=[];for(let e=0,n=t.curves.length;e<n;e++){let s=t.curves[e];this.curves.push(s.clone())}return this.autoClose=t.autoClose,this}toJSON(){let t=super.toJSON();t.autoClose=this.autoClose,t.curves=[];for(let e=0,n=this.curves.length;e<n;e++){let s=this.curves[e];t.curves.push(s.toJSON())}return t}fromJSON(t){super.fromJSON(t),this.autoClose=t.autoClose,this.curves=[];for(let e=0,n=t.curves.length;e<n;e++){let s=t.curves[e];this.curves.push(new ph[s.type]().fromJSON(s))}return this}},kr=class extends mh{constructor(t){super(),this.type="Path",this.currentPoint=new Q,t&&this.setFromPoints(t)}setFromPoints(t){this.moveTo(t[0].x,t[0].y);for(let e=1,n=t.length;e<n;e++)this.lineTo(t[e].x,t[e].y);return this}moveTo(t,e){return this.currentPoint.set(t,e),this}lineTo(t,e){let n=new Xa(this.currentPoint.clone(),new Q(t,e));return this.curves.push(n),this.currentPoint.set(t,e),this}quadraticCurveTo(t,e,n,s){let r=new qa(this.currentPoint.clone(),new Q(t,e),new Q(n,s));return this.curves.push(r),this.currentPoint.set(n,s),this}bezierCurveTo(t,e,n,s,r,o){let a=new Wa(this.currentPoint.clone(),new Q(t,e),new Q(n,s),new Q(r,o));return this.curves.push(a),this.currentPoint.set(r,o),this}splineThru(t){let e=[this.currentPoint.clone()].concat(t),n=new Ya(e);return this.curves.push(n),this.currentPoint.copy(t[t.length-1]),this}arc(t,e,n,s,r,o){let a=this.currentPoint.x,l=this.currentPoint.y;return this.absarc(t+a,e+l,n,s,r,o),this}absarc(t,e,n,s,r,o){return this.absellipse(t,e,n,n,s,r,o),this}ellipse(t,e,n,s,r,o,a,l){let c=this.currentPoint.x,h=this.currentPoint.y;return this.absellipse(t+c,e+h,n,s,r,o,a,l),this}absellipse(t,e,n,s,r,o,a,l){let c=new wo(t,e,n,s,r,o,a,l);if(this.curves.length>0){let u=c.getPoint(0);u.equals(this.currentPoint)||this.lineTo(u.x,u.y)}this.curves.push(c);let h=c.getPoint(1);return this.currentPoint.copy(h),this}copy(t){return super.copy(t),this.currentPoint.copy(t.currentPoint),this}toJSON(){let t=super.toJSON();return t.currentPoint=this.currentPoint.toArray(),t}fromJSON(t){return super.fromJSON(t),this.currentPoint.fromArray(t.currentPoint),this}},Pi=class i extends Oe{constructor(t=[new Q(0,-.5),new Q(.5,0),new Q(0,.5)],e=12,n=0,s=Math.PI*2){super(),this.type="LatheGeometry",this.parameters={points:t,segments:e,phiStart:n,phiLength:s},e=Math.floor(e),s=vn(s,0,Math.PI*2);let r=[],o=[],a=[],l=[],c=[],h=1/e,u=new L,d=new Q,f=new L,g=new L,x=new L,m=0,p=0;for(let v=0;v<=t.length-1;v++)switch(v){case 0:m=t[v+1].x-t[v].x,p=t[v+1].y-t[v].y,f.x=p*1,f.y=-m,f.z=p*0,x.copy(f),f.normalize(),l.push(f.x,f.y,f.z);break;case t.length-1:l.push(x.x,x.y,x.z);break;default:m=t[v+1].x-t[v].x,p=t[v+1].y-t[v].y,f.x=p*1,f.y=-m,f.z=p*0,g.copy(f),f.x+=x.x,f.y+=x.y,f.z+=x.z,f.normalize(),l.push(f.x,f.y,f.z),x.copy(g)}for(let v=0;v<=e;v++){let b=n+v*h*s,_=Math.sin(b),N=Math.cos(b);for(let T=0;T<=t.length-1;T++){u.x=t[T].x*_,u.y=t[T].y,u.z=t[T].x*N,o.push(u.x,u.y,u.z),d.x=v/e,d.y=T/(t.length-1),a.push(d.x,d.y);let C=l[3*T+0]*_,P=l[3*T+1],M=l[3*T+0]*N;c.push(C,P,M)}}for(let v=0;v<e;v++)for(let b=0;b<t.length-1;b++){let _=b+v*t.length,N=_,T=_+t.length,C=_+t.length+1,P=_+1;r.push(N,T,P),r.push(C,P,T)}this.setIndex(r),this.setAttribute("position",new ae(o,3)),this.setAttribute("uv",new ae(a,2)),this.setAttribute("normal",new ae(c,3))}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.points,t.segments,t.phiStart,t.phiLength)}};var Fr=class i extends Oe{constructor(t=1,e=32,n=0,s=Math.PI*2){super(),this.type="CircleGeometry",this.parameters={radius:t,segments:e,thetaStart:n,thetaLength:s},e=Math.max(3,e);let r=[],o=[],a=[],l=[],c=new L,h=new Q;o.push(0,0,0),a.push(0,0,1),l.push(.5,.5);for(let u=0,d=3;u<=e;u++,d+=3){let f=n+u/e*s;c.x=t*Math.cos(f),c.y=t*Math.sin(f),o.push(c.x,c.y,c.z),a.push(0,0,1),h.x=(o[d]/t+1)/2,h.y=(o[d+1]/t+1)/2,l.push(h.x,h.y)}for(let u=1;u<=e;u++)r.push(u,u+1,0);this.setIndex(r),this.setAttribute("position",new ae(o,3)),this.setAttribute("normal",new ae(a,3)),this.setAttribute("uv",new ae(l,2))}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.radius,t.segments,t.thetaStart,t.thetaLength)}},On=class i extends Oe{constructor(t=1,e=1,n=1,s=32,r=1,o=!1,a=0,l=Math.PI*2){super(),this.type="CylinderGeometry",this.parameters={radiusTop:t,radiusBottom:e,height:n,radialSegments:s,heightSegments:r,openEnded:o,thetaStart:a,thetaLength:l};let c=this;s=Math.floor(s),r=Math.floor(r);let h=[],u=[],d=[],f=[],g=0,x=[],m=n/2,p=0;v(),o===!1&&(t>0&&b(!0),e>0&&b(!1)),this.setIndex(h),this.setAttribute("position",new ae(u,3)),this.setAttribute("normal",new ae(d,3)),this.setAttribute("uv",new ae(f,2));function v(){let _=new L,N=new L,T=0,C=(e-t)/n;for(let P=0;P<=r;P++){let M=[],y=P/r,E=y*(e-t)+t;for(let k=0;k<=s;k++){let F=k/s,H=F*l+a,$=Math.sin(H),X=Math.cos(H);N.x=E*$,N.y=-y*n+m,N.z=E*X,u.push(N.x,N.y,N.z),_.set($,C,X).normalize(),d.push(_.x,_.y,_.z),f.push(F,1-y),M.push(g++)}x.push(M)}for(let P=0;P<s;P++)for(let M=0;M<r;M++){let y=x[M][P],E=x[M+1][P],k=x[M+1][P+1],F=x[M][P+1];(t>0||M!==0)&&(h.push(y,E,F),T+=3),(e>0||M!==r-1)&&(h.push(E,k,F),T+=3)}c.addGroup(p,T,0),p+=T}function b(_){let N=g,T=new Q,C=new L,P=0,M=_===!0?t:e,y=_===!0?1:-1;for(let k=1;k<=s;k++)u.push(0,m*y,0),d.push(0,y,0),f.push(.5,.5),g++;let E=g;for(let k=0;k<=s;k++){let H=k/s*l+a,$=Math.cos(H),X=Math.sin(H);C.x=M*X,C.y=m*y,C.z=M*$,u.push(C.x,C.y,C.z),d.push(0,y,0),T.x=$*.5+.5,T.y=X*.5*y+.5,f.push(T.x,T.y),g++}for(let k=0;k<s;k++){let F=N+k,H=E+k;_===!0?h.push(H,H+1,F):h.push(H+1,H,F),P+=3}c.addGroup(p,P,_===!0?1:2),p+=P}}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.radiusTop,t.radiusBottom,t.height,t.radialSegments,t.heightSegments,t.openEnded,t.thetaStart,t.thetaLength)}},ys=class i extends On{constructor(t=1,e=1,n=32,s=1,r=!1,o=0,a=Math.PI*2){super(0,t,e,n,s,r,o,a),this.type="ConeGeometry",this.parameters={radius:t,height:e,radialSegments:n,heightSegments:s,openEnded:r,thetaStart:o,thetaLength:a}}static fromJSON(t){return new i(t.radius,t.height,t.radialSegments,t.heightSegments,t.openEnded,t.thetaStart,t.thetaLength)}},gh=class i extends Oe{constructor(t=[],e=[],n=1,s=0){super(),this.type="PolyhedronGeometry",this.parameters={vertices:t,indices:e,radius:n,detail:s};let r=[],o=[];a(s),c(n),h(),this.setAttribute("position",new ae(r,3)),this.setAttribute("normal",new ae(r.slice(),3)),this.setAttribute("uv",new ae(o,2)),s===0?this.computeVertexNormals():this.normalizeNormals();function a(v){let b=new L,_=new L,N=new L;for(let T=0;T<e.length;T+=3)f(e[T+0],b),f(e[T+1],_),f(e[T+2],N),l(b,_,N,v)}function l(v,b,_,N){let T=N+1,C=[];for(let P=0;P<=T;P++){C[P]=[];let M=v.clone().lerp(_,P/T),y=b.clone().lerp(_,P/T),E=T-P;for(let k=0;k<=E;k++)k===0&&P===T?C[P][k]=M:C[P][k]=M.clone().lerp(y,k/E)}for(let P=0;P<T;P++)for(let M=0;M<2*(T-P)-1;M++){let y=Math.floor(M/2);M%2===0?(d(C[P][y+1]),d(C[P+1][y]),d(C[P][y])):(d(C[P][y+1]),d(C[P+1][y+1]),d(C[P+1][y]))}}function c(v){let b=new L;for(let _=0;_<r.length;_+=3)b.x=r[_+0],b.y=r[_+1],b.z=r[_+2],b.normalize().multiplyScalar(v),r[_+0]=b.x,r[_+1]=b.y,r[_+2]=b.z}function h(){let v=new L;for(let b=0;b<r.length;b+=3){v.x=r[b+0],v.y=r[b+1],v.z=r[b+2];let _=m(v)/2/Math.PI+.5,N=p(v)/Math.PI+.5;o.push(_,1-N)}g(),u()}function u(){for(let v=0;v<o.length;v+=6){let b=o[v+0],_=o[v+2],N=o[v+4],T=Math.max(b,_,N),C=Math.min(b,_,N);T>.9&&C<.1&&(b<.2&&(o[v+0]+=1),_<.2&&(o[v+2]+=1),N<.2&&(o[v+4]+=1))}}function d(v){r.push(v.x,v.y,v.z)}function f(v,b){let _=v*3;b.x=t[_+0],b.y=t[_+1],b.z=t[_+2]}function g(){let v=new L,b=new L,_=new L,N=new L,T=new Q,C=new Q,P=new Q;for(let M=0,y=0;M<r.length;M+=9,y+=6){v.set(r[M+0],r[M+1],r[M+2]),b.set(r[M+3],r[M+4],r[M+5]),_.set(r[M+6],r[M+7],r[M+8]),T.set(o[y+0],o[y+1]),C.set(o[y+2],o[y+3]),P.set(o[y+4],o[y+5]),N.copy(v).add(b).add(_).divideScalar(3);let E=m(N);x(T,y+0,v,E),x(C,y+2,b,E),x(P,y+4,_,E)}}function x(v,b,_,N){N<0&&v.x===1&&(o[b]=v.x-1),_.x===0&&_.z===0&&(o[b]=N/2/Math.PI+.5)}function m(v){return Math.atan2(v.z,-v.x)}function p(v){return Math.atan2(-v.y,Math.sqrt(v.x*v.x+v.z*v.z))}}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.vertices,t.indices,t.radius,t.details)}};var ei=class extends kr{constructor(t){super(t),this.uuid=Yi(),this.type="Shape",this.holes=[]}getPointsHoles(t){let e=[];for(let n=0,s=this.holes.length;n<s;n++)e[n]=this.holes[n].getPoints(t);return e}extractPoints(t){return{shape:this.getPoints(t),holes:this.getPointsHoles(t)}}copy(t){super.copy(t),this.holes=[];for(let e=0,n=t.holes.length;e<n;e++){let s=t.holes[e];this.holes.push(s.clone())}return this}toJSON(){let t=super.toJSON();t.uuid=this.uuid,t.holes=[];for(let e=0,n=this.holes.length;e<n;e++){let s=this.holes[e];t.holes.push(s.toJSON())}return t}fromJSON(t){super.fromJSON(t),this.uuid=t.uuid,this.holes=[];for(let e=0,n=t.holes.length;e<n;e++){let s=t.holes[e];this.holes.push(new kr().fromJSON(s))}return this}},__={triangulate:function(i,t,e=2){let n=t&&t.length,s=n?t[0]*e:i.length,r=df(i,0,s,e,!0),o=[];if(!r||r.next===r.prev)return o;let a,l,c,h,u,d,f;if(n&&(r=S_(i,t,r,e)),i.length>80*e){a=c=i[0],l=h=i[1];for(let g=e;g<s;g+=e)u=i[g],d=i[g+1],u<a&&(a=u),d<l&&(l=d),u>c&&(c=u),d>h&&(h=d);f=Math.max(c-a,h-l),f=f!==0?32767/f:0}return Eo(r,o,e,a,l,f,0),o}};function df(i,t,e,n,s){let r,o;if(s===N_(i,t,e,n)>0)for(r=t;r<e;r+=n)o=Nd(r,i[r],i[r+1],o);else for(r=e-n;r>=t;r-=n)o=Nd(r,i[r],i[r+1],o);return o&&nl(o,o.next)&&(Ao(o),o=o.next),o}function qs(i,t){if(!i)return i;t||(t=i);let e=i,n;do if(n=!1,!e.steiner&&(nl(e,e.next)||$e(e.prev,e,e.next)===0)){if(Ao(e),e=t=e.prev,e===e.next)break;n=!0}else e=e.next;while(n||e!==t);return t}function Eo(i,t,e,n,s,r,o){if(!i)return;!o&&r&&C_(i,n,s,r);let a=i,l,c;for(;i.prev!==i.next;){if(l=i.prev,c=i.next,r?b_(i,n,s,r):v_(i)){t.push(l.i/e|0),t.push(i.i/e|0),t.push(c.i/e|0),Ao(i),i=c.next,a=c.next;continue}if(i=c,i===a){o?o===1?(i=M_(qs(i),t,e),Eo(i,t,e,n,s,r,2)):o===2&&w_(i,t,e,n,s,r):Eo(qs(i),t,e,n,s,r,1);break}}}function v_(i){let t=i.prev,e=i,n=i.next;if($e(t,e,n)>=0)return!1;let s=t.x,r=e.x,o=n.x,a=t.y,l=e.y,c=n.y,h=s<r?s<o?s:o:r<o?r:o,u=a<l?a<c?a:c:l<c?l:c,d=s>r?s>o?s:o:r>o?r:o,f=a>l?a>c?a:c:l>c?l:c,g=n.next;for(;g!==t;){if(g.x>=h&&g.x<=d&&g.y>=u&&g.y<=f&&Sr(s,a,r,l,o,c,g.x,g.y)&&$e(g.prev,g,g.next)>=0)return!1;g=g.next}return!0}function b_(i,t,e,n){let s=i.prev,r=i,o=i.next;if($e(s,r,o)>=0)return!1;let a=s.x,l=r.x,c=o.x,h=s.y,u=r.y,d=o.y,f=a<l?a<c?a:c:l<c?l:c,g=h<u?h<d?h:d:u<d?u:d,x=a>l?a>c?a:c:l>c?l:c,m=h>u?h>d?h:d:u>d?u:d,p=xh(f,g,t,e,n),v=xh(x,m,t,e,n),b=i.prevZ,_=i.nextZ;for(;b&&b.z>=p&&_&&_.z<=v;){if(b.x>=f&&b.x<=x&&b.y>=g&&b.y<=m&&b!==s&&b!==o&&Sr(a,h,l,u,c,d,b.x,b.y)&&$e(b.prev,b,b.next)>=0||(b=b.prevZ,_.x>=f&&_.x<=x&&_.y>=g&&_.y<=m&&_!==s&&_!==o&&Sr(a,h,l,u,c,d,_.x,_.y)&&$e(_.prev,_,_.next)>=0))return!1;_=_.nextZ}for(;b&&b.z>=p;){if(b.x>=f&&b.x<=x&&b.y>=g&&b.y<=m&&b!==s&&b!==o&&Sr(a,h,l,u,c,d,b.x,b.y)&&$e(b.prev,b,b.next)>=0)return!1;b=b.prevZ}for(;_&&_.z<=v;){if(_.x>=f&&_.x<=x&&_.y>=g&&_.y<=m&&_!==s&&_!==o&&Sr(a,h,l,u,c,d,_.x,_.y)&&$e(_.prev,_,_.next)>=0)return!1;_=_.nextZ}return!0}function M_(i,t,e){let n=i;do{let s=n.prev,r=n.next.next;!nl(s,r)&&ff(s,n,n.next,r)&&To(s,r)&&To(r,s)&&(t.push(s.i/e|0),t.push(n.i/e|0),t.push(r.i/e|0),Ao(n),Ao(n.next),n=i=r),n=n.next}while(n!==i);return qs(n)}function w_(i,t,e,n,s,r){let o=i;do{let a=o.next.next;for(;a!==o.prev;){if(o.i!==a.i&&L_(o,a)){let l=pf(o,a);o=qs(o,o.next),l=qs(l,l.next),Eo(o,t,e,n,s,r,0),Eo(l,t,e,n,s,r,0);return}a=a.next}o=o.next}while(o!==i)}function S_(i,t,e,n){let s=[],r,o,a,l,c;for(r=0,o=t.length;r<o;r++)a=t[r]*n,l=r<o-1?t[r+1]*n:i.length,c=df(i,a,l,n,!1),c===c.next&&(c.steiner=!0),s.push(P_(c));for(s.sort(E_),r=0;r<s.length;r++)e=T_(s[r],e);return e}function E_(i,t){return i.x-t.x}function T_(i,t){let e=A_(i,t);if(!e)return t;let n=pf(e,i);return qs(n,n.next),qs(e,e.next)}function A_(i,t){let e=t,n=-1/0,s,r=i.x,o=i.y;do{if(o<=e.y&&o>=e.next.y&&e.next.y!==e.y){let d=e.x+(o-e.y)*(e.next.x-e.x)/(e.next.y-e.y);if(d<=r&&d>n&&(n=d,s=e.x<e.next.x?e:e.next,d===r))return s}e=e.next}while(e!==t);if(!s)return null;let a=s,l=s.x,c=s.y,h=1/0,u;e=s;do r>=e.x&&e.x>=l&&r!==e.x&&Sr(o<c?r:n,o,l,c,o<c?n:r,o,e.x,e.y)&&(u=Math.abs(o-e.y)/(r-e.x),To(e,i)&&(u<h||u===h&&(e.x>s.x||e.x===s.x&&R_(s,e)))&&(s=e,h=u)),e=e.next;while(e!==a);return s}function R_(i,t){return $e(i.prev,i,t.prev)<0&&$e(t.next,i,i.next)<0}function C_(i,t,e,n){let s=i;do s.z===0&&(s.z=xh(s.x,s.y,t,e,n)),s.prevZ=s.prev,s.nextZ=s.next,s=s.next;while(s!==i);s.prevZ.nextZ=null,s.prevZ=null,I_(s)}function I_(i){let t,e,n,s,r,o,a,l,c=1;do{for(e=i,i=null,r=null,o=0;e;){for(o++,n=e,a=0,t=0;t<c&&(a++,n=n.nextZ,!!n);t++);for(l=c;a>0||l>0&&n;)a!==0&&(l===0||!n||e.z<=n.z)?(s=e,e=e.nextZ,a--):(s=n,n=n.nextZ,l--),r?r.nextZ=s:i=s,s.prevZ=r,r=s;e=n}r.nextZ=null,c*=2}while(o>1);return i}function xh(i,t,e,n,s){return i=(i-e)*s|0,t=(t-n)*s|0,i=(i|i<<8)&16711935,i=(i|i<<4)&252645135,i=(i|i<<2)&858993459,i=(i|i<<1)&1431655765,t=(t|t<<8)&16711935,t=(t|t<<4)&252645135,t=(t|t<<2)&858993459,t=(t|t<<1)&1431655765,i|t<<1}function P_(i){let t=i,e=i;do(t.x<e.x||t.x===e.x&&t.y<e.y)&&(e=t),t=t.next;while(t!==i);return e}function Sr(i,t,e,n,s,r,o,a){return(s-o)*(t-a)>=(i-o)*(r-a)&&(i-o)*(n-a)>=(e-o)*(t-a)&&(e-o)*(r-a)>=(s-o)*(n-a)}function L_(i,t){return i.next.i!==t.i&&i.prev.i!==t.i&&!D_(i,t)&&(To(i,t)&&To(t,i)&&U_(i,t)&&($e(i.prev,i,t.prev)||$e(i,t.prev,t))||nl(i,t)&&$e(i.prev,i,i.next)>0&&$e(t.prev,t,t.next)>0)}function $e(i,t,e){return(t.y-i.y)*(e.x-t.x)-(t.x-i.x)*(e.y-t.y)}function nl(i,t){return i.x===t.x&&i.y===t.y}function ff(i,t,e,n){let s=Sa($e(i,t,e)),r=Sa($e(i,t,n)),o=Sa($e(e,n,i)),a=Sa($e(e,n,t));return!!(s!==r&&o!==a||s===0&&wa(i,e,t)||r===0&&wa(i,n,t)||o===0&&wa(e,i,n)||a===0&&wa(e,t,n))}function wa(i,t,e){return t.x<=Math.max(i.x,e.x)&&t.x>=Math.min(i.x,e.x)&&t.y<=Math.max(i.y,e.y)&&t.y>=Math.min(i.y,e.y)}function Sa(i){return i>0?1:i<0?-1:0}function D_(i,t){let e=i;do{if(e.i!==i.i&&e.next.i!==i.i&&e.i!==t.i&&e.next.i!==t.i&&ff(e,e.next,i,t))return!0;e=e.next}while(e!==i);return!1}function To(i,t){return $e(i.prev,i,i.next)<0?$e(i,t,i.next)>=0&&$e(i,i.prev,t)>=0:$e(i,t,i.prev)<0||$e(i,i.next,t)<0}function U_(i,t){let e=i,n=!1,s=(i.x+t.x)/2,r=(i.y+t.y)/2;do e.y>r!=e.next.y>r&&e.next.y!==e.y&&s<(e.next.x-e.x)*(r-e.y)/(e.next.y-e.y)+e.x&&(n=!n),e=e.next;while(e!==i);return n}function pf(i,t){let e=new yh(i.i,i.x,i.y),n=new yh(t.i,t.x,t.y),s=i.next,r=t.prev;return i.next=t,t.prev=i,e.next=s,s.prev=e,n.next=e,e.prev=n,r.next=n,n.prev=r,n}function Nd(i,t,e,n){let s=new yh(i,t,e);return n?(s.next=n.next,s.prev=n,n.next.prev=s,n.next=s):(s.prev=s,s.next=s),s}function Ao(i){i.next.prev=i.prev,i.prev.next=i.next,i.prevZ&&(i.prevZ.nextZ=i.nextZ),i.nextZ&&(i.nextZ.prevZ=i.prevZ)}function yh(i,t,e){this.i=i,this.x=t,this.y=e,this.prev=null,this.next=null,this.z=0,this.prevZ=null,this.nextZ=null,this.steiner=!1}function N_(i,t,e,n){let s=0;for(let r=t,o=e-n;r<e;r+=n)s+=(i[o]-i[r])*(i[r+1]+i[o+1]),o=r;return s}var fs=class i{static area(t){let e=t.length,n=0;for(let s=e-1,r=0;r<e;s=r++)n+=t[s].x*t[r].y-t[r].x*t[s].y;return n*.5}static isClockWise(t){return i.area(t)<0}static triangulateShape(t,e){let n=[],s=[],r=[];zd(t),kd(n,t);let o=t.length;e.forEach(zd);for(let l=0;l<e.length;l++)s.push(o),o+=e[l].length,kd(n,e[l]);let a=__.triangulate(n,s);for(let l=0;l<a.length;l+=3)r.push(a.slice(l,l+3));return r}};function zd(i){let t=i.length;t>2&&i[t-1].equals(i[0])&&i.pop()}function kd(i,t){for(let e=0;e<t.length;e++)i.push(t[e].x),i.push(t[e].y)}var $a=class i extends Oe{constructor(t=new ei([new Q(.5,.5),new Q(-.5,.5),new Q(-.5,-.5),new Q(.5,-.5)]),e={}){super(),this.type="ExtrudeGeometry",this.parameters={shapes:t,options:e},t=Array.isArray(t)?t:[t];let n=this,s=[],r=[];for(let a=0,l=t.length;a<l;a++){let c=t[a];o(c)}this.setAttribute("position",new ae(s,3)),this.setAttribute("uv",new ae(r,2)),this.computeVertexNormals();function o(a){let l=[],c=e.curveSegments!==void 0?e.curveSegments:12,h=e.steps!==void 0?e.steps:1,u=e.depth!==void 0?e.depth:1,d=e.bevelEnabled!==void 0?e.bevelEnabled:!0,f=e.bevelThickness!==void 0?e.bevelThickness:.2,g=e.bevelSize!==void 0?e.bevelSize:f-.1,x=e.bevelOffset!==void 0?e.bevelOffset:0,m=e.bevelSegments!==void 0?e.bevelSegments:3,p=e.extrudePath,v=e.UVGenerator!==void 0?e.UVGenerator:z_,b,_=!1,N,T,C,P;p&&(b=p.getSpacedPoints(h),_=!0,d=!1,N=p.computeFrenetFrames(h,!1),T=new L,C=new L,P=new L),d||(m=0,f=0,g=0,x=0);let M=a.extractPoints(c),y=M.shape,E=M.holes;if(!fs.isClockWise(y)){y=y.reverse();for(let et=0,ht=E.length;et<ht;et++){let D=E[et];fs.isClockWise(D)&&(E[et]=D.reverse())}}let F=fs.triangulateShape(y,E),H=y;for(let et=0,ht=E.length;et<ht;et++){let D=E[et];y=y.concat(D)}function $(et,ht,D){return ht||console.error("THREE.ExtrudeGeometry: vec does not exist"),et.clone().addScaledVector(ht,D)}let X=y.length,lt=F.length;function Y(et,ht,D){let qt,ot,Lt,xt=et.x-ht.x,Kt=et.y-ht.y,It=D.x-et.x,R=D.y-et.y,w=xt*xt+Kt*Kt,V=xt*R-Kt*It;if(Math.abs(V)>Number.EPSILON){let J=Math.sqrt(w),st=Math.sqrt(It*It+R*R),K=ht.x-Kt/J,Bt=ht.y+xt/J,bt=D.x-R/st,Pt=D.y+It/st,ge=((bt-K)*R-(Pt-Bt)*It)/(xt*R-Kt*It);qt=K+xt*ge-et.x,ot=Bt+Kt*ge-et.y;let ct=qt*qt+ot*ot;if(ct<=2)return new Q(qt,ot);Lt=Math.sqrt(ct/2)}else{let J=!1;xt>Number.EPSILON?It>Number.EPSILON&&(J=!0):xt<-Number.EPSILON?It<-Number.EPSILON&&(J=!0):Math.sign(Kt)===Math.sign(R)&&(J=!0),J?(qt=-Kt,ot=xt,Lt=Math.sqrt(w)):(qt=xt,ot=Kt,Lt=Math.sqrt(w/2))}return new Q(qt/Lt,ot/Lt)}let yt=[];for(let et=0,ht=H.length,D=ht-1,qt=et+1;et<ht;et++,D++,qt++)D===ht&&(D=0),qt===ht&&(qt=0),yt[et]=Y(H[et],H[D],H[qt]);let Rt=[],kt,le=yt.concat();for(let et=0,ht=E.length;et<ht;et++){let D=E[et];kt=[];for(let qt=0,ot=D.length,Lt=ot-1,xt=qt+1;qt<ot;qt++,Lt++,xt++)Lt===ot&&(Lt=0),xt===ot&&(xt=0),kt[qt]=Y(D[qt],D[Lt],D[xt]);Rt.push(kt),le=le.concat(kt)}for(let et=0;et<m;et++){let ht=et/m,D=f*Math.cos(ht*Math.PI/2),qt=g*Math.sin(ht*Math.PI/2)+x;for(let ot=0,Lt=H.length;ot<Lt;ot++){let xt=$(H[ot],yt[ot],qt);pt(xt.x,xt.y,-D)}for(let ot=0,Lt=E.length;ot<Lt;ot++){let xt=E[ot];kt=Rt[ot];for(let Kt=0,It=xt.length;Kt<It;Kt++){let R=$(xt[Kt],kt[Kt],qt);pt(R.x,R.y,-D)}}}let Ce=g+x;for(let et=0;et<X;et++){let ht=d?$(y[et],le[et],Ce):y[et];_?(C.copy(N.normals[0]).multiplyScalar(ht.x),T.copy(N.binormals[0]).multiplyScalar(ht.y),P.copy(b[0]).add(C).add(T),pt(P.x,P.y,P.z)):pt(ht.x,ht.y,0)}for(let et=1;et<=h;et++)for(let ht=0;ht<X;ht++){let D=d?$(y[ht],le[ht],Ce):y[ht];_?(C.copy(N.normals[et]).multiplyScalar(D.x),T.copy(N.binormals[et]).multiplyScalar(D.y),P.copy(b[et]).add(C).add(T),pt(P.x,P.y,P.z)):pt(D.x,D.y,u/h*et)}for(let et=m-1;et>=0;et--){let ht=et/m,D=f*Math.cos(ht*Math.PI/2),qt=g*Math.sin(ht*Math.PI/2)+x;for(let ot=0,Lt=H.length;ot<Lt;ot++){let xt=$(H[ot],yt[ot],qt);pt(xt.x,xt.y,u+D)}for(let ot=0,Lt=E.length;ot<Lt;ot++){let xt=E[ot];kt=Rt[ot];for(let Kt=0,It=xt.length;Kt<It;Kt++){let R=$(xt[Kt],kt[Kt],qt);_?pt(R.x,R.y+b[h-1].y,b[h-1].x+D):pt(R.x,R.y,u+D)}}}j(),ut();function j(){let et=s.length/3;if(d){let ht=0,D=X*ht;for(let qt=0;qt<lt;qt++){let ot=F[qt];Zt(ot[2]+D,ot[1]+D,ot[0]+D)}ht=h+m*2,D=X*ht;for(let qt=0;qt<lt;qt++){let ot=F[qt];Zt(ot[0]+D,ot[1]+D,ot[2]+D)}}else{for(let ht=0;ht<lt;ht++){let D=F[ht];Zt(D[2],D[1],D[0])}for(let ht=0;ht<lt;ht++){let D=F[ht];Zt(D[0]+X*h,D[1]+X*h,D[2]+X*h)}}n.addGroup(et,s.length/3-et,0)}function ut(){let et=s.length/3,ht=0;Ot(H,ht),ht+=H.length;for(let D=0,qt=E.length;D<qt;D++){let ot=E[D];Ot(ot,ht),ht+=ot.length}n.addGroup(et,s.length/3-et,1)}function Ot(et,ht){let D=et.length;for(;--D>=0;){let qt=D,ot=D-1;ot<0&&(ot=et.length-1);for(let Lt=0,xt=h+m*2;Lt<xt;Lt++){let Kt=X*Lt,It=X*(Lt+1),R=ht+qt+Kt,w=ht+ot+Kt,V=ht+ot+It,J=ht+qt+It;re(R,w,V,J)}}}function pt(et,ht,D){l.push(et),l.push(ht),l.push(D)}function Zt(et,ht,D){te(et),te(ht),te(D);let qt=s.length/3,ot=v.generateTopUV(n,s,qt-3,qt-2,qt-1);ve(ot[0]),ve(ot[1]),ve(ot[2])}function re(et,ht,D,qt){te(et),te(ht),te(qt),te(ht),te(D),te(qt);let ot=s.length/3,Lt=v.generateSideWallUV(n,s,ot-6,ot-3,ot-2,ot-1);ve(Lt[0]),ve(Lt[1]),ve(Lt[3]),ve(Lt[1]),ve(Lt[2]),ve(Lt[3])}function te(et){s.push(l[et*3+0]),s.push(l[et*3+1]),s.push(l[et*3+2])}function ve(et){r.push(et.x),r.push(et.y)}}}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}toJSON(){let t=super.toJSON(),e=this.parameters.shapes,n=this.parameters.options;return k_(e,n,t)}static fromJSON(t,e){let n=[];for(let r=0,o=t.shapes.length;r<o;r++){let a=e[t.shapes[r]];n.push(a)}let s=t.options.extrudePath;return s!==void 0&&(t.options.extrudePath=new ph[s.type]().fromJSON(s)),new i(n,t.options)}},z_={generateTopUV:function(i,t,e,n,s){let r=t[e*3],o=t[e*3+1],a=t[n*3],l=t[n*3+1],c=t[s*3],h=t[s*3+1];return[new Q(r,o),new Q(a,l),new Q(c,h)]},generateSideWallUV:function(i,t,e,n,s,r){let o=t[e*3],a=t[e*3+1],l=t[e*3+2],c=t[n*3],h=t[n*3+1],u=t[n*3+2],d=t[s*3],f=t[s*3+1],g=t[s*3+2],x=t[r*3],m=t[r*3+1],p=t[r*3+2];return Math.abs(a-h)<Math.abs(o-c)?[new Q(o,1-l),new Q(c,1-u),new Q(d,1-g),new Q(x,1-p)]:[new Q(a,1-l),new Q(h,1-u),new Q(f,1-g),new Q(m,1-p)]}};function k_(i,t,e){if(e.shapes=[],Array.isArray(i))for(let n=0,s=i.length;n<s;n++){let r=i[n];e.shapes.push(r.uuid)}else e.shapes.push(i.uuid);return e.options=Object.assign({},t),t.extrudePath!==void 0&&(e.options.extrudePath=t.extrudePath.toJSON()),e}var yi=class i extends gh{constructor(t=1,e=0){let n=[1,0,0,-1,0,0,0,1,0,0,-1,0,0,0,1,0,0,-1],s=[0,2,4,0,4,3,0,3,5,0,5,2,1,2,5,1,5,3,1,3,4,1,4,2];super(n,s,t,e),this.type="OctahedronGeometry",this.parameters={radius:t,detail:e}}static fromJSON(t){return new i(t.radius,t.detail)}},Or=class i extends Oe{constructor(t=.5,e=1,n=32,s=1,r=0,o=Math.PI*2){super(),this.type="RingGeometry",this.parameters={innerRadius:t,outerRadius:e,thetaSegments:n,phiSegments:s,thetaStart:r,thetaLength:o},n=Math.max(3,n),s=Math.max(1,s);let a=[],l=[],c=[],h=[],u=t,d=(e-t)/s,f=new L,g=new Q;for(let x=0;x<=s;x++){for(let m=0;m<=n;m++){let p=r+m/n*o;f.x=u*Math.cos(p),f.y=u*Math.sin(p),l.push(f.x,f.y,f.z),c.push(0,0,1),g.x=(f.x/e+1)/2,g.y=(f.y/e+1)/2,h.push(g.x,g.y)}u+=d}for(let x=0;x<s;x++){let m=x*(n+1);for(let p=0;p<n;p++){let v=p+m,b=v,_=v+n+1,N=v+n+2,T=v+1;a.push(b,_,T),a.push(_,N,T)}}this.setIndex(a),this.setAttribute("position",new ae(l,3)),this.setAttribute("normal",new ae(c,3)),this.setAttribute("uv",new ae(h,2))}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.innerRadius,t.outerRadius,t.thetaSegments,t.phiSegments,t.thetaStart,t.thetaLength)}},_s=class i extends Oe{constructor(t=new ei([new Q(0,.5),new Q(-.5,-.5),new Q(.5,-.5)]),e=12){super(),this.type="ShapeGeometry",this.parameters={shapes:t,curveSegments:e};let n=[],s=[],r=[],o=[],a=0,l=0;if(Array.isArray(t)===!1)c(t);else for(let h=0;h<t.length;h++)c(t[h]),this.addGroup(a,l,h),a+=l,l=0;this.setIndex(n),this.setAttribute("position",new ae(s,3)),this.setAttribute("normal",new ae(r,3)),this.setAttribute("uv",new ae(o,2));function c(h){let u=s.length/3,d=h.extractPoints(e),f=d.shape,g=d.holes;fs.isClockWise(f)===!1&&(f=f.reverse());for(let m=0,p=g.length;m<p;m++){let v=g[m];fs.isClockWise(v)===!0&&(g[m]=v.reverse())}let x=fs.triangulateShape(f,g);for(let m=0,p=g.length;m<p;m++){let v=g[m];f=f.concat(v)}for(let m=0,p=f.length;m<p;m++){let v=f[m];s.push(v.x,v.y,0),r.push(0,0,1),o.push(v.x,v.y)}for(let m=0,p=x.length;m<p;m++){let v=x[m],b=v[0]+u,_=v[1]+u,N=v[2]+u;n.push(b,_,N),l+=3}}}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}toJSON(){let t=super.toJSON(),e=this.parameters.shapes;return F_(e,t)}static fromJSON(t,e){let n=[];for(let s=0,r=t.shapes.length;s<r;s++){let o=e[t.shapes[s]];n.push(o)}return new i(n,t.curveSegments)}};function F_(i,t){if(t.shapes=[],Array.isArray(i))for(let e=0,n=i.length;e<n;e++){let s=i[e];t.shapes.push(s.uuid)}else t.shapes.push(i.uuid);return t}var li=class i extends Oe{constructor(t=1,e=32,n=16,s=0,r=Math.PI*2,o=0,a=Math.PI){super(),this.type="SphereGeometry",this.parameters={radius:t,widthSegments:e,heightSegments:n,phiStart:s,phiLength:r,thetaStart:o,thetaLength:a},e=Math.max(3,Math.floor(e)),n=Math.max(2,Math.floor(n));let l=Math.min(o+a,Math.PI),c=0,h=[],u=new L,d=new L,f=[],g=[],x=[],m=[];for(let p=0;p<=n;p++){let v=[],b=p/n,_=0;p===0&&o===0?_=.5/e:p===n&&l===Math.PI&&(_=-.5/e);for(let N=0;N<=e;N++){let T=N/e;u.x=-t*Math.cos(s+T*r)*Math.sin(o+b*a),u.y=t*Math.cos(o+b*a),u.z=t*Math.sin(s+T*r)*Math.sin(o+b*a),g.push(u.x,u.y,u.z),d.copy(u).normalize(),x.push(d.x,d.y,d.z),m.push(T+_,1-b),v.push(c++)}h.push(v)}for(let p=0;p<n;p++)for(let v=0;v<e;v++){let b=h[p][v+1],_=h[p][v],N=h[p+1][v],T=h[p+1][v+1];(p!==0||o>0)&&f.push(b,_,T),(p!==n-1||l<Math.PI)&&f.push(_,N,T)}this.setIndex(f),this.setAttribute("position",new ae(g,3)),this.setAttribute("normal",new ae(x,3)),this.setAttribute("uv",new ae(m,2))}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.radius,t.widthSegments,t.heightSegments,t.phiStart,t.phiLength,t.thetaStart,t.thetaLength)}};var wn=class i extends Oe{constructor(t=1,e=.4,n=12,s=48,r=Math.PI*2){super(),this.type="TorusGeometry",this.parameters={radius:t,tube:e,radialSegments:n,tubularSegments:s,arc:r},n=Math.floor(n),s=Math.floor(s);let o=[],a=[],l=[],c=[],h=new L,u=new L,d=new L;for(let f=0;f<=n;f++)for(let g=0;g<=s;g++){let x=g/s*r,m=f/n*Math.PI*2;u.x=(t+e*Math.cos(m))*Math.cos(x),u.y=(t+e*Math.cos(m))*Math.sin(x),u.z=e*Math.sin(m),a.push(u.x,u.y,u.z),h.x=t*Math.cos(x),h.y=t*Math.sin(x),d.subVectors(u,h).normalize(),l.push(d.x,d.y,d.z),c.push(g/s),c.push(f/n)}for(let f=1;f<=n;f++)for(let g=1;g<=s;g++){let x=(s+1)*f+g-1,m=(s+1)*(f-1)+g-1,p=(s+1)*(f-1)+g,v=(s+1)*f+g;o.push(x,m,v),o.push(m,p,v)}this.setIndex(o),this.setAttribute("position",new ae(a,3)),this.setAttribute("normal",new ae(l,3)),this.setAttribute("uv",new ae(c,2))}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new i(t.radius,t.tube,t.radialSegments,t.tubularSegments,t.arc)}};var Bn=class extends Ii{static get type(){return"MeshStandardMaterial"}constructor(t){super(),this.isMeshStandardMaterial=!0,this.defines={STANDARD:""},this.color=new $t(16777215),this.roughness=1,this.metalness=0,this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new $t(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=Hh,this.normalScale=new Q(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.roughnessMap=null,this.metalnessMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new xn,this.envMapIntensity=1,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(t)}copy(t){return super.copy(t),this.defines={STANDARD:""},this.color.copy(t.color),this.roughness=t.roughness,this.metalness=t.metalness,this.map=t.map,this.lightMap=t.lightMap,this.lightMapIntensity=t.lightMapIntensity,this.aoMap=t.aoMap,this.aoMapIntensity=t.aoMapIntensity,this.emissive.copy(t.emissive),this.emissiveMap=t.emissiveMap,this.emissiveIntensity=t.emissiveIntensity,this.bumpMap=t.bumpMap,this.bumpScale=t.bumpScale,this.normalMap=t.normalMap,this.normalMapType=t.normalMapType,this.normalScale.copy(t.normalScale),this.displacementMap=t.displacementMap,this.displacementScale=t.displacementScale,this.displacementBias=t.displacementBias,this.roughnessMap=t.roughnessMap,this.metalnessMap=t.metalnessMap,this.alphaMap=t.alphaMap,this.envMap=t.envMap,this.envMapRotation.copy(t.envMapRotation),this.envMapIntensity=t.envMapIntensity,this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this.wireframeLinecap=t.wireframeLinecap,this.wireframeLinejoin=t.wireframeLinejoin,this.flatShading=t.flatShading,this.fog=t.fog,this}};var Ro=class extends Ii{static get type(){return"MeshToonMaterial"}constructor(t){super(),this.isMeshToonMaterial=!0,this.defines={TOON:""},this.color=new $t(16777215),this.map=null,this.gradientMap=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new $t(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=Hh,this.normalScale=new Q(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.alphaMap=null,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.fog=!0,this.setValues(t)}copy(t){return super.copy(t),this.color.copy(t.color),this.map=t.map,this.gradientMap=t.gradientMap,this.lightMap=t.lightMap,this.lightMapIntensity=t.lightMapIntensity,this.aoMap=t.aoMap,this.aoMapIntensity=t.aoMapIntensity,this.emissive.copy(t.emissive),this.emissiveMap=t.emissiveMap,this.emissiveIntensity=t.emissiveIntensity,this.bumpMap=t.bumpMap,this.bumpScale=t.bumpScale,this.normalMap=t.normalMap,this.normalMapType=t.normalMapType,this.normalScale.copy(t.normalScale),this.displacementMap=t.displacementMap,this.displacementScale=t.displacementScale,this.displacementBias=t.displacementBias,this.alphaMap=t.alphaMap,this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this.wireframeLinecap=t.wireframeLinecap,this.wireframeLinejoin=t.wireframeLinejoin,this.fog=t.fog,this}};function Ea(i,t,e){return!i||!e&&i.constructor===t?i:typeof t.BYTES_PER_ELEMENT=="number"?new t(i):Array.prototype.slice.call(i)}function O_(i){return ArrayBuffer.isView(i)&&!(i instanceof DataView)}var Br=class{constructor(t,e,n,s){this.parameterPositions=t,this._cachedIndex=0,this.resultBuffer=s!==void 0?s:new e.constructor(n),this.sampleValues=e,this.valueSize=n,this.settings=null,this.DefaultSettings_={}}evaluate(t){let e=this.parameterPositions,n=this._cachedIndex,s=e[n],r=e[n-1];n:{t:{let o;e:{i:if(!(t<s)){for(let a=n+2;;){if(s===void 0){if(t<r)break i;return n=e.length,this._cachedIndex=n,this.copySampleValue_(n-1)}if(n===a)break;if(r=s,s=e[++n],t<s)break t}o=e.length;break e}if(!(t>=r)){let a=e[1];t<a&&(n=2,r=a);for(let l=n-2;;){if(r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(n===l)break;if(s=r,r=e[--n-1],t>=r)break t}o=n,n=0;break e}break n}for(;n<o;){let a=n+o>>>1;t<e[a]?o=a:n=a+1}if(s=e[n],r=e[n-1],r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(s===void 0)return n=e.length,this._cachedIndex=n,this.copySampleValue_(n-1)}this._cachedIndex=n,this.intervalChanged_(n,r,s)}return this.interpolate_(n,r,t,s)}getSettings_(){return this.settings||this.DefaultSettings_}copySampleValue_(t){let e=this.resultBuffer,n=this.sampleValues,s=this.valueSize,r=t*s;for(let o=0;o!==s;++o)e[o]=n[r+o];return e}interpolate_(){throw new Error("call to abstract method")}intervalChanged_(){}},_h=class extends Br{constructor(t,e,n,s){super(t,e,n,s),this._weightPrev=-0,this._offsetPrev=-0,this._weightNext=-0,this._offsetNext=-0,this.DefaultSettings_={endingStart:Du,endingEnd:Du}}intervalChanged_(t,e,n){let s=this.parameterPositions,r=t-2,o=t+1,a=s[r],l=s[o];if(a===void 0)switch(this.getSettings_().endingStart){case Uu:r=t,a=2*e-n;break;case Nu:r=s.length-2,a=e+s[r]-s[r+1];break;default:r=t,a=n}if(l===void 0)switch(this.getSettings_().endingEnd){case Uu:o=t,l=2*n-e;break;case Nu:o=1,l=n+s[1]-s[0];break;default:o=t-1,l=e}let c=(n-e)*.5,h=this.valueSize;this._weightPrev=c/(e-a),this._weightNext=c/(l-n),this._offsetPrev=r*h,this._offsetNext=o*h}interpolate_(t,e,n,s){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,l=t*a,c=l-a,h=this._offsetPrev,u=this._offsetNext,d=this._weightPrev,f=this._weightNext,g=(n-e)/(s-e),x=g*g,m=x*g,p=-d*m+2*d*x-d*g,v=(1+d)*m+(-1.5-2*d)*x+(-.5+d)*g+1,b=(-1-f)*m+(1.5+f)*x+.5*g,_=f*m-f*x;for(let N=0;N!==a;++N)r[N]=p*o[h+N]+v*o[c+N]+b*o[l+N]+_*o[u+N];return r}},vh=class extends Br{constructor(t,e,n,s){super(t,e,n,s)}interpolate_(t,e,n,s){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,l=t*a,c=l-a,h=(n-e)/(s-e),u=1-h;for(let d=0;d!==a;++d)r[d]=o[c+d]*u+o[l+d]*h;return r}},bh=class extends Br{constructor(t,e,n,s){super(t,e,n,s)}interpolate_(t){return this.copySampleValue_(t-1)}},_i=class{constructor(t,e,n,s){if(t===void 0)throw new Error("THREE.KeyframeTrack: track name is undefined");if(e===void 0||e.length===0)throw new Error("THREE.KeyframeTrack: no keyframes in track named "+t);this.name=t,this.times=Ea(e,this.TimeBufferType),this.values=Ea(n,this.ValueBufferType),this.setInterpolation(s||this.DefaultInterpolation)}static toJSON(t){let e=t.constructor,n;if(e.toJSON!==this.toJSON)n=e.toJSON(t);else{n={name:t.name,times:Ea(t.times,Array),values:Ea(t.values,Array)};let s=t.getInterpolation();s!==t.DefaultInterpolation&&(n.interpolation=s)}return n.type=t.ValueTypeName,n}InterpolantFactoryMethodDiscrete(t){return new bh(this.times,this.values,this.getValueSize(),t)}InterpolantFactoryMethodLinear(t){return new vh(this.times,this.values,this.getValueSize(),t)}InterpolantFactoryMethodSmooth(t){return new _h(this.times,this.values,this.getValueSize(),t)}setInterpolation(t){let e;switch(t){case Pa:e=this.InterpolantFactoryMethodDiscrete;break;case Gc:e=this.InterpolantFactoryMethodLinear;break;case Sl:e=this.InterpolantFactoryMethodSmooth;break}if(e===void 0){let n="unsupported interpolation for "+this.ValueTypeName+" keyframe track named "+this.name;if(this.createInterpolant===void 0)if(t!==this.DefaultInterpolation)this.setInterpolation(this.DefaultInterpolation);else throw new Error(n);return console.warn("THREE.KeyframeTrack:",n),this}return this.createInterpolant=e,this}getInterpolation(){switch(this.createInterpolant){case this.InterpolantFactoryMethodDiscrete:return Pa;case this.InterpolantFactoryMethodLinear:return Gc;case this.InterpolantFactoryMethodSmooth:return Sl}}getValueSize(){return this.values.length/this.times.length}shift(t){if(t!==0){let e=this.times;for(let n=0,s=e.length;n!==s;++n)e[n]+=t}return this}scale(t){if(t!==1){let e=this.times;for(let n=0,s=e.length;n!==s;++n)e[n]*=t}return this}trim(t,e){let n=this.times,s=n.length,r=0,o=s-1;for(;r!==s&&n[r]<t;)++r;for(;o!==-1&&n[o]>e;)--o;if(++o,r!==0||o!==s){r>=o&&(o=Math.max(o,1),r=o-1);let a=this.getValueSize();this.times=n.slice(r,o),this.values=this.values.slice(r*a,o*a)}return this}validate(){let t=!0,e=this.getValueSize();e-Math.floor(e)!==0&&(console.error("THREE.KeyframeTrack: Invalid value size in track.",this),t=!1);let n=this.times,s=this.values,r=n.length;r===0&&(console.error("THREE.KeyframeTrack: Track is empty.",this),t=!1);let o=null;for(let a=0;a!==r;a++){let l=n[a];if(typeof l=="number"&&isNaN(l)){console.error("THREE.KeyframeTrack: Time is not a valid number.",this,a,l),t=!1;break}if(o!==null&&o>l){console.error("THREE.KeyframeTrack: Out of order keys.",this,a,l,o),t=!1;break}o=l}if(s!==void 0&&O_(s))for(let a=0,l=s.length;a!==l;++a){let c=s[a];if(isNaN(c)){console.error("THREE.KeyframeTrack: Value is not a valid number.",this,a,c),t=!1;break}}return t}optimize(){let t=this.times.slice(),e=this.values.slice(),n=this.getValueSize(),s=this.getInterpolation()===Sl,r=t.length-1,o=1;for(let a=1;a<r;++a){let l=!1,c=t[a],h=t[a+1];if(c!==h&&(a!==1||c!==t[0]))if(s)l=!0;else{let u=a*n,d=u-n,f=u+n;for(let g=0;g!==n;++g){let x=e[u+g];if(x!==e[d+g]||x!==e[f+g]){l=!0;break}}}if(l){if(a!==o){t[o]=t[a];let u=a*n,d=o*n;for(let f=0;f!==n;++f)e[d+f]=e[u+f]}++o}}if(r>0){t[o]=t[r];for(let a=r*n,l=o*n,c=0;c!==n;++c)e[l+c]=e[a+c];++o}return o!==t.length?(this.times=t.slice(0,o),this.values=e.slice(0,o*n)):(this.times=t,this.values=e),this}clone(){let t=this.times.slice(),e=this.values.slice(),n=this.constructor,s=new n(this.name,t,e);return s.createInterpolant=this.createInterpolant,s}};_i.prototype.TimeBufferType=Float32Array;_i.prototype.ValueBufferType=Float32Array;_i.prototype.DefaultInterpolation=Gc;var Ys=class extends _i{constructor(t,e,n){super(t,e,n)}};Ys.prototype.ValueTypeName="bool";Ys.prototype.ValueBufferType=Array;Ys.prototype.DefaultInterpolation=Pa;Ys.prototype.InterpolantFactoryMethodLinear=void 0;Ys.prototype.InterpolantFactoryMethodSmooth=void 0;var Mh=class extends _i{};Mh.prototype.ValueTypeName="color";var wh=class extends _i{};wh.prototype.ValueTypeName="number";var Sh=class extends Br{constructor(t,e,n,s){super(t,e,n,s)}interpolate_(t,e,n,s){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,l=(n-e)/(s-e),c=t*a;for(let h=c+a;c!==h;c+=4)Mn.slerpFlat(r,0,o,c-a,o,c,l);return r}},Za=class extends _i{InterpolantFactoryMethodLinear(t){return new Sh(this.times,this.values,this.getValueSize(),t)}};Za.prototype.ValueTypeName="quaternion";Za.prototype.InterpolantFactoryMethodSmooth=void 0;var $s=class extends _i{constructor(t,e,n){super(t,e,n)}};$s.prototype.ValueTypeName="string";$s.prototype.ValueBufferType=Array;$s.prototype.DefaultInterpolation=Pa;$s.prototype.InterpolantFactoryMethodLinear=void 0;$s.prototype.InterpolantFactoryMethodSmooth=void 0;var Eh=class extends _i{};Eh.prototype.ValueTypeName="vector";var Fd={enabled:!1,files:{},add:function(i,t){this.enabled!==!1&&(this.files[i]=t)},get:function(i){if(this.enabled!==!1)return this.files[i]},remove:function(i){delete this.files[i]},clear:function(){this.files={}}},Th=class{constructor(t,e,n){let s=this,r=!1,o=0,a=0,l,c=[];this.onStart=void 0,this.onLoad=t,this.onProgress=e,this.onError=n,this.itemStart=function(h){a++,r===!1&&s.onStart!==void 0&&s.onStart(h,o,a),r=!0},this.itemEnd=function(h){o++,s.onProgress!==void 0&&s.onProgress(h,o,a),o===a&&(r=!1,s.onLoad!==void 0&&s.onLoad())},this.itemError=function(h){s.onError!==void 0&&s.onError(h)},this.resolveURL=function(h){return l?l(h):h},this.setURLModifier=function(h){return l=h,this},this.addHandler=function(h,u){return c.push(h,u),this},this.removeHandler=function(h){let u=c.indexOf(h);return u!==-1&&c.splice(u,2),this},this.getHandler=function(h){for(let u=0,d=c.length;u<d;u+=2){let f=c[u],g=c[u+1];if(f.global&&(f.lastIndex=0),f.test(h))return g}return null}}},B_=new Th,Co=class{constructor(t){this.manager=t!==void 0?t:B_,this.crossOrigin="anonymous",this.withCredentials=!1,this.path="",this.resourcePath="",this.requestHeader={}}load(){}loadAsync(t,e){let n=this;return new Promise(function(s,r){n.load(t,s,e,r)})}parse(){}setCrossOrigin(t){return this.crossOrigin=t,this}setWithCredentials(t){return this.withCredentials=t,this}setPath(t){return this.path=t,this}setResourcePath(t){return this.resourcePath=t,this}setRequestHeader(t){return this.requestHeader=t,this}};Co.DEFAULT_MATERIAL_NAME="__DEFAULT";var Ah=class extends Co{constructor(t){super(t)}load(t,e,n,s){this.path!==void 0&&(t=this.path+t),t=this.manager.resolveURL(t);let r=this,o=Fd.get(t);if(o!==void 0)return r.manager.itemStart(t),setTimeout(function(){e&&e(o),r.manager.itemEnd(t)},0),o;let a=yo("img");function l(){h(),Fd.add(t,this),e&&e(this),r.manager.itemEnd(t)}function c(u){h(),s&&s(u),r.manager.itemError(t),r.manager.itemEnd(t)}function h(){a.removeEventListener("load",l,!1),a.removeEventListener("error",c,!1)}return a.addEventListener("load",l,!1),a.addEventListener("error",c,!1),t.slice(0,5)!=="data:"&&this.crossOrigin!==void 0&&(a.crossOrigin=this.crossOrigin),r.manager.itemStart(t),a.src=t,a}};var Hr=class extends Co{constructor(t){super(t)}load(t,e,n,s){let r=new Fn,o=new Ah(this.manager);return o.setCrossOrigin(this.crossOrigin),o.setPath(this.path),o.load(t,function(a){r.image=a,r.needsUpdate=!0,e!==void 0&&e(r)},n,s),r}},Io=class extends cn{constructor(t,e=1){super(),this.isLight=!0,this.type="Light",this.color=new $t(t),this.intensity=e}dispose(){}copy(t,e){return super.copy(t,e),this.color.copy(t.color),this.intensity=t.intensity,this}toJSON(t){let e=super.toJSON(t);return e.object.color=this.color.getHex(),e.object.intensity=this.intensity,this.groundColor!==void 0&&(e.object.groundColor=this.groundColor.getHex()),this.distance!==void 0&&(e.object.distance=this.distance),this.angle!==void 0&&(e.object.angle=this.angle),this.decay!==void 0&&(e.object.decay=this.decay),this.penumbra!==void 0&&(e.object.penumbra=this.penumbra),this.shadow!==void 0&&(e.object.shadow=this.shadow.toJSON()),this.target!==void 0&&(e.object.target=this.target.uuid),e}},Ja=class extends Io{constructor(t,e,n){super(t,n),this.isHemisphereLight=!0,this.type="HemisphereLight",this.position.copy(cn.DEFAULT_UP),this.updateMatrix(),this.groundColor=new $t(e)}copy(t,e){return super.copy(t,e),this.groundColor.copy(t.groundColor),this}},ic=new ne,Od=new L,Bd=new L,Ka=class{constructor(t){this.camera=t,this.intensity=1,this.bias=0,this.normalBias=0,this.radius=1,this.blurSamples=8,this.mapSize=new Q(512,512),this.map=null,this.mapPass=null,this.matrix=new ne,this.autoUpdate=!0,this.needsUpdate=!1,this._frustum=new bo,this._frameExtents=new Q(1,1),this._viewportCount=1,this._viewports=[new Le(0,0,1,1)]}getViewportCount(){return this._viewportCount}getFrustum(){return this._frustum}updateMatrices(t){let e=this.camera,n=this.matrix;Od.setFromMatrixPosition(t.matrixWorld),e.position.copy(Od),Bd.setFromMatrixPosition(t.target.matrixWorld),e.lookAt(Bd),e.updateMatrixWorld(),ic.multiplyMatrices(e.projectionMatrix,e.matrixWorldInverse),this._frustum.setFromProjectionMatrix(ic),n.set(.5,0,0,.5,0,.5,0,.5,0,0,.5,.5,0,0,0,1),n.multiply(ic)}getViewport(t){return this._viewports[t]}getFrameExtents(){return this._frameExtents}dispose(){this.map&&this.map.dispose(),this.mapPass&&this.mapPass.dispose()}copy(t){return this.camera=t.camera.clone(),this.intensity=t.intensity,this.bias=t.bias,this.radius=t.radius,this.mapSize.copy(t.mapSize),this}clone(){return new this.constructor().copy(this)}toJSON(){let t={};return this.intensity!==1&&(t.intensity=this.intensity),this.bias!==0&&(t.bias=this.bias),this.normalBias!==0&&(t.normalBias=this.normalBias),this.radius!==1&&(t.radius=this.radius),(this.mapSize.x!==512||this.mapSize.y!==512)&&(t.mapSize=this.mapSize.toArray()),t.camera=this.camera.toJSON(!1).object,delete t.camera.matrix,t}};var Hd=new ne,ho=new L,sc=new L,Rh=class extends Ka{constructor(){super(new qn(90,1,.5,500)),this.isPointLightShadow=!0,this._frameExtents=new Q(4,2),this._viewportCount=6,this._viewports=[new Le(2,1,1,1),new Le(0,1,1,1),new Le(3,1,1,1),new Le(1,1,1,1),new Le(3,0,1,1),new Le(1,0,1,1)],this._cubeDirections=[new L(1,0,0),new L(-1,0,0),new L(0,0,1),new L(0,0,-1),new L(0,1,0),new L(0,-1,0)],this._cubeUps=[new L(0,1,0),new L(0,1,0),new L(0,1,0),new L(0,1,0),new L(0,0,1),new L(0,0,-1)]}updateMatrices(t,e=0){let n=this.camera,s=this.matrix,r=t.distance||n.far;r!==n.far&&(n.far=r,n.updateProjectionMatrix()),ho.setFromMatrixPosition(t.matrixWorld),n.position.copy(ho),sc.copy(n.position),sc.add(this._cubeDirections[e]),n.up.copy(this._cubeUps[e]),n.lookAt(sc),n.updateMatrixWorld(),s.makeTranslation(-ho.x,-ho.y,-ho.z),Hd.multiplyMatrices(n.projectionMatrix,n.matrixWorldInverse),this._frustum.setFromProjectionMatrix(Hd)}},vs=class extends Io{constructor(t,e,n=0,s=2){super(t,e),this.isPointLight=!0,this.type="PointLight",this.distance=n,this.decay=s,this.shadow=new Rh}get power(){return this.intensity*4*Math.PI}set power(t){this.intensity=t/(4*Math.PI)}dispose(){this.shadow.dispose()}copy(t,e){return super.copy(t,e),this.distance=t.distance,this.decay=t.decay,this.shadow=t.shadow.clone(),this}},Ch=class extends Ka{constructor(){super(new Ur(-5,5,5,-5,.5,500)),this.isDirectionalLightShadow=!0}},Po=class extends Io{constructor(t,e){super(t,e),this.isDirectionalLight=!0,this.type="DirectionalLight",this.position.copy(cn.DEFAULT_UP),this.updateMatrix(),this.target=new cn,this.shadow=new Ch}dispose(){this.shadow.dispose()}copy(t){return super.copy(t),this.target=t.target.clone(),this.shadow=t.shadow.clone(),this}};var Wh="\\[\\]\\.:\\/",H_=new RegExp("["+Wh+"]","g"),Xh="[^"+Wh+"]",V_="[^"+Wh.replace("\\.","")+"]",G_=/((?:WC+[\/:])*)/.source.replace("WC",Xh),W_=/(WCOD+)?/.source.replace("WCOD",V_),X_=/(?:\.(WC+)(?:\[(.+)\])?)?/.source.replace("WC",Xh),q_=/\.(WC+)(?:\[(.+)\])?/.source.replace("WC",Xh),Y_=new RegExp("^"+G_+W_+X_+q_+"$"),$_=["material","materials","bones","map"],Ih=class{constructor(t,e,n){let s=n||Ye.parseTrackName(e);this._targetGroup=t,this._bindings=t.subscribe_(e,s)}getValue(t,e){this.bind();let n=this._targetGroup.nCachedObjects_,s=this._bindings[n];s!==void 0&&s.getValue(t,e)}setValue(t,e){let n=this._bindings;for(let s=this._targetGroup.nCachedObjects_,r=n.length;s!==r;++s)n[s].setValue(t,e)}bind(){let t=this._bindings;for(let e=this._targetGroup.nCachedObjects_,n=t.length;e!==n;++e)t[e].bind()}unbind(){let t=this._bindings;for(let e=this._targetGroup.nCachedObjects_,n=t.length;e!==n;++e)t[e].unbind()}},Ye=class i{constructor(t,e,n){this.path=e,this.parsedPath=n||i.parseTrackName(e),this.node=i.findNode(t,this.parsedPath.nodeName),this.rootNode=t,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}static create(t,e,n){return t&&t.isAnimationObjectGroup?new i.Composite(t,e,n):new i(t,e,n)}static sanitizeNodeName(t){return t.replace(/\s/g,"_").replace(H_,"")}static parseTrackName(t){let e=Y_.exec(t);if(e===null)throw new Error("PropertyBinding: Cannot parse trackName: "+t);let n={nodeName:e[2],objectName:e[3],objectIndex:e[4],propertyName:e[5],propertyIndex:e[6]},s=n.nodeName&&n.nodeName.lastIndexOf(".");if(s!==void 0&&s!==-1){let r=n.nodeName.substring(s+1);$_.indexOf(r)!==-1&&(n.nodeName=n.nodeName.substring(0,s),n.objectName=r)}if(n.propertyName===null||n.propertyName.length===0)throw new Error("PropertyBinding: can not parse propertyName from trackName: "+t);return n}static findNode(t,e){if(e===void 0||e===""||e==="."||e===-1||e===t.name||e===t.uuid)return t;if(t.skeleton){let n=t.skeleton.getBoneByName(e);if(n!==void 0)return n}if(t.children){let n=function(r){for(let o=0;o<r.length;o++){let a=r[o];if(a.name===e||a.uuid===e)return a;let l=n(a.children);if(l)return l}return null},s=n(t.children);if(s)return s}return null}_getValue_unavailable(){}_setValue_unavailable(){}_getValue_direct(t,e){t[e]=this.targetObject[this.propertyName]}_getValue_array(t,e){let n=this.resolvedProperty;for(let s=0,r=n.length;s!==r;++s)t[e++]=n[s]}_getValue_arrayElement(t,e){t[e]=this.resolvedProperty[this.propertyIndex]}_getValue_toArray(t,e){this.resolvedProperty.toArray(t,e)}_setValue_direct(t,e){this.targetObject[this.propertyName]=t[e]}_setValue_direct_setNeedsUpdate(t,e){this.targetObject[this.propertyName]=t[e],this.targetObject.needsUpdate=!0}_setValue_direct_setMatrixWorldNeedsUpdate(t,e){this.targetObject[this.propertyName]=t[e],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_array(t,e){let n=this.resolvedProperty;for(let s=0,r=n.length;s!==r;++s)n[s]=t[e++]}_setValue_array_setNeedsUpdate(t,e){let n=this.resolvedProperty;for(let s=0,r=n.length;s!==r;++s)n[s]=t[e++];this.targetObject.needsUpdate=!0}_setValue_array_setMatrixWorldNeedsUpdate(t,e){let n=this.resolvedProperty;for(let s=0,r=n.length;s!==r;++s)n[s]=t[e++];this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_arrayElement(t,e){this.resolvedProperty[this.propertyIndex]=t[e]}_setValue_arrayElement_setNeedsUpdate(t,e){this.resolvedProperty[this.propertyIndex]=t[e],this.targetObject.needsUpdate=!0}_setValue_arrayElement_setMatrixWorldNeedsUpdate(t,e){this.resolvedProperty[this.propertyIndex]=t[e],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_fromArray(t,e){this.resolvedProperty.fromArray(t,e)}_setValue_fromArray_setNeedsUpdate(t,e){this.resolvedProperty.fromArray(t,e),this.targetObject.needsUpdate=!0}_setValue_fromArray_setMatrixWorldNeedsUpdate(t,e){this.resolvedProperty.fromArray(t,e),this.targetObject.matrixWorldNeedsUpdate=!0}_getValue_unbound(t,e){this.bind(),this.getValue(t,e)}_setValue_unbound(t,e){this.bind(),this.setValue(t,e)}bind(){let t=this.node,e=this.parsedPath,n=e.objectName,s=e.propertyName,r=e.propertyIndex;if(t||(t=i.findNode(this.rootNode,e.nodeName),this.node=t),this.getValue=this._getValue_unavailable,this.setValue=this._setValue_unavailable,!t){console.warn("THREE.PropertyBinding: No target node found for track: "+this.path+".");return}if(n){let c=e.objectIndex;switch(n){case"materials":if(!t.material){console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);return}if(!t.material.materials){console.error("THREE.PropertyBinding: Can not bind to material.materials as node.material does not have a materials array.",this);return}t=t.material.materials;break;case"bones":if(!t.skeleton){console.error("THREE.PropertyBinding: Can not bind to bones as node does not have a skeleton.",this);return}t=t.skeleton.bones;for(let h=0;h<t.length;h++)if(t[h].name===c){c=h;break}break;case"map":if("map"in t){t=t.map;break}if(!t.material){console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);return}if(!t.material.map){console.error("THREE.PropertyBinding: Can not bind to material.map as node.material does not have a map.",this);return}t=t.material.map;break;default:if(t[n]===void 0){console.error("THREE.PropertyBinding: Can not bind to objectName of node undefined.",this);return}t=t[n]}if(c!==void 0){if(t[c]===void 0){console.error("THREE.PropertyBinding: Trying to bind to objectIndex of objectName, but is undefined.",this,t);return}t=t[c]}}let o=t[s];if(o===void 0){let c=e.nodeName;console.error("THREE.PropertyBinding: Trying to update property for track: "+c+"."+s+" but it wasn't found.",t);return}let a=this.Versioning.None;this.targetObject=t,t.needsUpdate!==void 0?a=this.Versioning.NeedsUpdate:t.matrixWorldNeedsUpdate!==void 0&&(a=this.Versioning.MatrixWorldNeedsUpdate);let l=this.BindingType.Direct;if(r!==void 0){if(s==="morphTargetInfluences"){if(!t.geometry){console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.",this);return}if(!t.geometry.morphAttributes){console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.morphAttributes.",this);return}t.morphTargetDictionary[r]!==void 0&&(r=t.morphTargetDictionary[r])}l=this.BindingType.ArrayElement,this.resolvedProperty=o,this.propertyIndex=r}else o.fromArray!==void 0&&o.toArray!==void 0?(l=this.BindingType.HasFromToArray,this.resolvedProperty=o):Array.isArray(o)?(l=this.BindingType.EntireArray,this.resolvedProperty=o):this.propertyName=s;this.getValue=this.GetterByBindingType[l],this.setValue=this.SetterByBindingTypeAndVersioning[l][a]}unbind(){this.node=null,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}};Ye.Composite=Ih;Ye.prototype.BindingType={Direct:0,EntireArray:1,ArrayElement:2,HasFromToArray:3};Ye.prototype.Versioning={None:0,NeedsUpdate:1,MatrixWorldNeedsUpdate:2};Ye.prototype.GetterByBindingType=[Ye.prototype._getValue_direct,Ye.prototype._getValue_array,Ye.prototype._getValue_arrayElement,Ye.prototype._getValue_toArray];Ye.prototype.SetterByBindingTypeAndVersioning=[[Ye.prototype._setValue_direct,Ye.prototype._setValue_direct_setNeedsUpdate,Ye.prototype._setValue_direct_setMatrixWorldNeedsUpdate],[Ye.prototype._setValue_array,Ye.prototype._setValue_array_setNeedsUpdate,Ye.prototype._setValue_array_setMatrixWorldNeedsUpdate],[Ye.prototype._setValue_arrayElement,Ye.prototype._setValue_arrayElement_setNeedsUpdate,Ye.prototype._setValue_arrayElement_setMatrixWorldNeedsUpdate],[Ye.prototype._setValue_fromArray,Ye.prototype._setValue_fromArray_setNeedsUpdate,Ye.prototype._setValue_fromArray_setMatrixWorldNeedsUpdate]];var D1=new Float32Array(1);var Vd=new ne,Lo=class{constructor(t,e,n=0,s=1/0){this.ray=new _o(t,e),this.near=n,this.far=s,this.camera=null,this.layers=new vo,this.params={Mesh:{},Line:{threshold:1},LOD:{},Points:{threshold:1},Sprite:{}}}set(t,e){this.ray.set(t,e)}setFromCamera(t,e){e.isPerspectiveCamera?(this.ray.origin.setFromMatrixPosition(e.matrixWorld),this.ray.direction.set(t.x,t.y,.5).unproject(e).sub(this.ray.origin).normalize(),this.camera=e):e.isOrthographicCamera?(this.ray.origin.set(t.x,t.y,(e.near+e.far)/(e.near-e.far)).unproject(e),this.ray.direction.set(0,0,-1).transformDirection(e.matrixWorld),this.camera=e):console.error("THREE.Raycaster: Unsupported camera type: "+e.type)}setFromXRController(t){return Vd.identity().extractRotation(t.matrixWorld),this.ray.origin.setFromMatrixPosition(t.matrixWorld),this.ray.direction.set(0,0,-1).applyMatrix4(Vd),this}intersectObject(t,e=!0,n=[]){return Ph(t,this,n,e),n.sort(Gd),n}intersectObjects(t,e=!0,n=[]){for(let s=0,r=t.length;s<r;s++)Ph(t[s],this,n,e);return n.sort(Gd),n}};function Gd(i,t){return i.distance-t.distance}function Ph(i,t,e,n){let s=!0;if(i.layers.test(t.layers)&&i.raycast(t,e)===!1&&(s=!1),s===!0&&n===!0){let r=i.children;for(let o=0,a=r.length;o<a;o++)Ph(r[o],t,e,!0)}}typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("register",{detail:{revision:Lh}}));typeof window<"u"&&(window.__THREE__?console.warn("WARNING: Multiple instances of Three.js being imported."):window.__THREE__=Lh);var il=class extends zr{constructor(){super();let t=new Ze;t.deleteAttribute("uv");let e=new Bn({side:ln}),n=new Bn,s=new vs(16777215,900,28,2);s.position.set(.418,16.199,.3),this.add(s);let r=new _t(t,e);r.position.set(-.757,13.219,.717),r.scale.set(31.713,28.305,28.591),this.add(r);let o=new _t(t,n);o.position.set(-10.906,2.009,1.846),o.rotation.set(0,-.195,0),o.scale.set(2.328,7.905,4.651),this.add(o);let a=new _t(t,n);a.position.set(-5.607,-.754,-.758),a.rotation.set(0,.994,0),a.scale.set(1.97,1.534,3.955),this.add(a);let l=new _t(t,n);l.position.set(6.167,.857,7.803),l.rotation.set(0,.561,0),l.scale.set(3.927,6.285,3.687),this.add(l);let c=new _t(t,n);c.position.set(-2.017,.018,6.124),c.rotation.set(0,.333,0),c.scale.set(2.002,4.566,2.064),this.add(c);let h=new _t(t,n);h.position.set(2.291,-.756,-2.621),h.rotation.set(0,-.286,0),h.scale.set(1.546,1.552,1.496),this.add(h);let u=new _t(t,n);u.position.set(-2.193,-.369,-5.547),u.rotation.set(0,.516,0),u.scale.set(3.875,3.487,2.986),this.add(u);let d=new _t(t,Wr(50));d.position.set(-16.116,14.37,8.208),d.scale.set(.1,2.428,2.739),this.add(d);let f=new _t(t,Wr(50));f.position.set(-16.109,18.021,-8.207),f.scale.set(.1,2.425,2.751),this.add(f);let g=new _t(t,Wr(17));g.position.set(14.904,12.198,-1.832),g.scale.set(.15,4.265,6.331),this.add(g);let x=new _t(t,Wr(43));x.position.set(-.462,8.89,14.52),x.scale.set(4.38,5.441,.088),this.add(x);let m=new _t(t,Wr(20));m.position.set(3.235,11.486,-12.541),m.scale.set(2.5,2,.1),this.add(m);let p=new _t(t,Wr(100));p.position.set(0,20,0),p.scale.set(1,.1,1),this.add(p)}dispose(){let t=new Set;this.traverse(e=>{e.isMesh&&(t.add(e.geometry),t.add(e.material))});for(let e of t)e.dispose()}};function Wr(i){let t=new Ae;return t.color.setScalar(i),t}var rt=Math.PI*2,pe=(i,t=0,e=1)=>i<t?t:i>e?e:i,De=(i,t,e)=>i+(t-i)*e,mf=i=>(i=pe(i),i*i*(3-2*i)),vi=i=>1-Math.pow(1-pe(i),3),Ms=i=>(i=pe(i),i<.5?4*i*i*i:1-Math.pow(-2*i+2,3)/2);var Be=(i,t,e,n)=>De(i,t,1-Math.exp(-e*n)),nt=(i=1,t)=>t===void 0?Math.random()*i:i+Math.random()*(t-i),bs=1234567;function gf(i){bs=i>>>0||1}function I(i=1,t){bs^=bs<<13,bs^=bs>>>17,bs^=bs<<5;let e=(bs>>>0)%1e9/1e9;return t===void 0?e*i:i+e*(t-i)}var Ft=i=>document.getElementById(i);function je(i,t){return t>4.4&&i<3.6?"library":i>4.4&&t<3.6?"alchemy":i>7.3&&t>7.3?"garden":"hall"}var Ki=["hall","library","alchemy","garden"],Zs=[[0,4],[4,0],[9,0],[9,-2.2],[12,-2.2],[12,12],[-2.2,12],[-2.2,9.5],[0,9.5]];function yn(i,t){let e=!1;for(let n=0,s=Zs.length-1;n<Zs.length;s=n++){let[r,o]=Zs[n],[a,l]=Zs[s];o>t!=l>t&&i<(a-r)*(t-o)/(l-o)+r&&(e=!e)}return e}var Hn=4,Vn=.32,Jt={x:5.4,z:5.4,r:1.55};var mt={renderer:null,scene:null,cam:null,W:1,H:1,dpr:1,q:1},zt={x:5.2,y:.7,z:5.6,h:4.6,goal:null,k:3,shakeT:0,shake:0,hold:!1,follow:!0,userT:0},qh=Math.asin(Math.tan(Math.atan(.5))),Z_=new L(Math.sin(Math.PI/4)*Math.cos(qh),Math.sin(qh),Math.cos(Math.PI/4)*Math.cos(qh)),sl=typeof matchMedia<"u"&&matchMedia("(pointer: coarse)").matches||/Android|iPhone|iPad/.test(navigator.userAgent);function xf(i){let t=mt.renderer=new Ba({canvas:i,antialias:!0,powerPreference:"high-performance",preserveDrawingBuffer:!1});t.shadowMap.enabled=!0,t.shadowMap.type=sl?ja:Dh,mt.tier=0,t.toneMapping=Uh,t.toneMappingExposure=1.12,t.outputColorSpace=tn,mt.scene=new zr,mt.scene.background=new $t("#120b19");let e=new Nr(t);return mt.scene.environment=e.fromScene(new il,.04).texture,mt.scene.environmentIntensity=.55,mt.cam=new Ur(-1,1,1,-1,.1,200),No(),addEventListener("resize",No),mt}function No(){mt.W=innerWidth,mt.H=innerHeight,mt.dpr=Math.min(window.devicePixelRatio||1,1.75)*mt.q,mt.renderer.setPixelRatio(mt.dpr),mt.renderer.setSize(mt.W,mt.H,!1),mt.renderer.domElement.style.width=mt.W+"px",mt.renderer.domElement.style.height=mt.H+"px"}function Yh(i){let t=zt;if(t.goal){let h=t.goal;t.x=Be(t.x,h.x,h.k,i),t.z=Be(t.z,h.z,h.k,i),t.y=Be(t.y,h.y??t.y,h.k,i),h.h&&(t.h=Be(t.h,h.h,h.k*.8,i))}t.shake=Math.max(0,t.shake-i*2.2);let e=mt.W/mt.H,n=t.h/2,s=n*e;mt.cam.left=-s,mt.cam.right=s,mt.cam.top=n,mt.cam.bottom=-n,mt.cam.updateProjectionMatrix();let r=performance.now()/1e3,o=Math.min(1,t.shake)**2,a=Math.sin(r*38)*o*.05,l=Math.sin(r*45+1.3)*o*.05,c=new L(t.x+a,t.y+l,t.z-a);mt.cam.position.copy(c).addScaledVector(Z_,60),mt.cam.up.set(0,1,0),mt.cam.lookAt(c),mt.cam.updateMatrixWorld()}var yf=()=>zt.h/mt.H;function $h(i,t,e){let n=new Q(i/mt.W*2-1,-(t/mt.H)*2+1);return e.setFromCamera(n,mt.cam),e}function ws(i){let t=i.clone().project(mt.cam);return[(t.x+1)/2*mt.W,(1-t.y)/2*mt.H]}var Wt={};function en(i,t){let e=document.createElement("canvas");return e.width=i,e.height=t,[e,e.getContext("2d")]}function nn(i,{rep:t=[1,1],srgb:e=!0,wrap:n=!0}={}){let s=new Xs(i);return n&&(s.wrapS=s.wrapT=Bs),s.repeat.set(t[0],t[1]),s.anisotropy=4,e&&(s.colorSpace=tn),s.needsUpdate=!0,s}function Li(i,t,e,n,s,r,o=1,a=3){for(let l=0;l<n;l++){i.fillStyle=r[Math.floor(I(r.length))],i.globalAlpha=I(s*.3,s);let c=I(o,a);i.fillRect(I(t),I(e),c,c)}i.globalAlpha=1}function J_(i,t,e,n,s,r,o,a){for(let l=0;l<n;l++){let c=I(t),h=I(e),u=I(s,r),d=i.createRadialGradient(c,h,0,c,h,u);d.addColorStop(0,o.replace("A",a)),d.addColorStop(1,o.replace("A",0)),i.fillStyle=d,i.fillRect(c-u,h-u,u*2,u*2)}}var zo=(i,t,e,n=1)=>`hsla(${i},${t}%,${e}%,${n})`;function _f(){{let[n,s]=en(1024,1024),[r,o]=en(1024,1024);s.fillStyle="#2a2233",s.fillRect(0,0,1024,1024),o.fillStyle="#000",o.fillRect(0,0,1024,1024);for(let a=0;a<4;a++)for(let l=0;l<4;l++){let c=l*256,h=a*256,u=I(25,36),d=I(262,285),f=s.createLinearGradient(c,h,c+256,h+256);f.addColorStop(0,zo(d,14,u+4)),f.addColorStop(1,zo(d,16,u-3)),s.fillStyle=f,s.fillRect(c+4,h+4,248,248),s.save(),s.beginPath(),s.rect(c+4,h+4,248,248),s.clip(),J_(s,1024,1024,0,0,0,"",0);for(let g=0;g<7;g++){let x=c+I(256),m=h+I(256),p=I(20,90),v=s.createRadialGradient(x,m,0,x,m,p);v.addColorStop(0,`rgba(${I()<.5?"255,235,255":"10,0,20"},${I(.03,.08)})`),v.addColorStop(1,"rgba(0,0,0,0)"),s.fillStyle=v,s.fillRect(x-p,m-p,p*2,p*2)}s.strokeStyle="rgba(220,200,235,.10)",s.lineWidth=1.4;for(let g=0;g<2;g++){s.beginPath();let x=c+I(256),m=h+I(256);s.moveTo(x,m);for(let p=0;p<14;p++)x+=I(-22,22),m+=I(-22,22),s.lineTo(x,m);s.stroke()}s.restore(),o.fillStyle="#fff",o.fillRect(c+6,h+6,244,244),o.fillStyle="#ccc",o.fillRect(c+4,h+4,248,2),o.fillRect(c+4,h+4,2,248)}Li(s,1024,1024,26e3,.14,["#120c18","#5d5068","#8a7a96"],1,2.2),s.fillStyle="#0d0912";for(let a=0;a<=4;a++)s.fillRect(a*256-3,0,6,1024),s.fillRect(0,a*256-3,1024,6);Wt.floor=nn(n),Wt.floorBump=nn(r,{srgb:!1})}{let e=426.6666666666667,[n,s]=en(1024,1024),[r,o]=en(1024,1024);s.fillStyle="#4b4152",s.fillRect(0,0,1024,1024),o.fillStyle="#202020",o.fillRect(0,0,1024,1024);let a=.3*e,l=0;for(let c=0;c<1024;c+=a,l++){let h=l%2*-.3*e;for(;h<1024;){let u=I(.48,.66)*e,d=I(52,63),f=I(270,295),g=I(8,15),x=s.createLinearGradient(0,c,0,c+a);x.addColorStop(0,zo(f,g,d+5)),x.addColorStop(1,zo(f,g,d-5)),s.fillStyle=x,s.beginPath(),s.roundRect(h+4,c+4,u-8,a-8,7),s.fill(),o.fillStyle="#fff",o.beginPath(),o.roundRect(h+6,c+6,u-12,a-12,9),o.fill(),s.save(),s.beginPath(),s.roundRect(h+4,c+4,u-8,a-8,7),s.clip();for(let m=0;m<4;m++){let p=h+I(u),v=c+I(a),b=I(8,40),_=s.createRadialGradient(p,v,0,p,v,b);_.addColorStop(0,`rgba(${I()<.5?"255,245,255":"40,20,50"},${I(.05,.12)})`),_.addColorStop(1,"rgba(0,0,0,0)"),s.fillStyle=_,s.fillRect(p-b,v-b,b*2,b*2)}s.fillStyle="rgba(255,245,255,.10)",s.fillRect(h+4,c+4,u-8,4),s.fillStyle="rgba(30,15,40,.16)",s.fillRect(h+4,c+a-10,u-8,6),s.restore(),h+=u}}Li(s,1024,1024,3e4,.12,["#2c2234","#c9bcd6","#776a82"],1,2.4),Wt.wall=nn(n),Wt.wallBump=nn(r,{srgb:!1})}let i=(t,e,n,s=512,r=8)=>{let[o,a]=en(s,s);a.fillStyle=t,a.fillRect(0,0,s,s);for(let l=0;l<60;l++){a.strokeStyle=I()<.6?e:n,a.globalAlpha=I(.08,.3),a.lineWidth=I(.6,2.4),a.beginPath();let c=I(s);a.moveTo(0,c);for(let h=0;h<=s;h+=16)a.lineTo(h,c+Math.sin(h*.012+l)*I(1,5));a.stroke()}a.globalAlpha=1;for(let l=0;l<6;l++){let c=I(s),h=I(s);a.fillStyle=e,a.globalAlpha=.3,a.beginPath(),a.ellipse(c,h,I(6,14),I(2,5),0,0,rt),a.fill()}return a.globalAlpha=1,Li(a,s,s,4e3,.12,[e,n]),nn(o)};Wt.wood=i("#6b4330","#2a160d","#a77852"),Wt.woodDark=i("#3e271d","#140904","#7a5240"),Wt.woodRed=i("#5a2a22","#1f0a07","#8d4a3a");{let e=85.33333333333333,[n,s]=en(1024,1024),[r,o]=en(1024,1024);o.fillStyle="#000",o.fillRect(0,0,1024,1024);for(let a=0;a<12;a++){let l=-I(300),c=a*e;for(;l<1024;){let h=I(300,700),u=I(30,40);s.fillStyle=zo(I(20,30),38,u),s.fillRect(l,c,h,e);for(let d=0;d<6;d++){s.strokeStyle="rgba(40,20,10,.25)",s.lineWidth=I(.5,1.6),s.beginPath();let f=c+I(e);s.moveTo(l,f),s.lineTo(l+h,f+I(-3,3)),s.stroke()}o.fillStyle="#fff",o.fillRect(l+3,c+3,h-6,e-6),s.fillStyle="#1c0f08",s.fillRect(l+h-2,c,3,e),l+=h}s.fillStyle="#160b06",s.fillRect(0,c,1024,3)}Li(s,1024,1024,8e3,.12,["#20120a","#c39a72"]),Wt.deck=nn(n),Wt.deckBump=nn(r,{srgb:!1})}for(let t of[0,1]){let[e,n]=en(1024,1024),s=n.createLinearGradient(0,0,0,1024);if(t?(s.addColorStop(0,"#0b0f30"),s.addColorStop(.6,"#29306a"),s.addColorStop(1,"#4a3d70")):(s.addColorStop(0,"#8fb9e8"),s.addColorStop(.55,"#cfe0f2"),s.addColorStop(1,"#f3dcc0")),n.fillStyle=s,n.fillRect(0,0,1024,1024),t){for(let o=0;o<260;o++){n.fillStyle=`rgba(255,255,255,${I(.25,1)})`;let a=I(1,3);n.fillRect(I(1024),I(640),a,a)}n.fillStyle="#f6f1d4",n.beginPath(),n.arc(760,200,54,0,rt),n.fill(),n.fillStyle="#29306a",n.beginPath(),n.arc(784,184,50,0,rt),n.fill()}else{n.fillStyle="rgba(255,255,255,.8)";for(let[o,a,l]of[[180,220,90],[260,200,70],[700,300,100],[790,280,70],[520,140,50]])n.beginPath(),n.ellipse(o,a,l,l*.42,0,0,rt),n.fill()}let r=(o,a,l,c)=>{n.fillStyle=l,n.beginPath(),n.moveTo(0,1024);for(let h=0;h<=1024;h+=8)n.lineTo(h,o+a*Math.sin(h*c)+a*.4*Math.sin(h*c*3.1+1));n.lineTo(1024,1024),n.fill()};r(600,50,t?"#2b2f5c":"#8aa3c4",.006),r(680,40,t?"#212650":"#6e8fa6",.009),n.fillStyle=t?"#1a1d40":"#7f8ca6",n.beginPath(),n.moveTo(380,1024),n.lineTo(410,640),n.lineTo(560,610),n.lineTo(600,1024),n.fill(),n.fillStyle=t?"#232650":"#cfd3e0",n.fillRect(430,520,140,110);for(let[o,a,l]of[[425,34,170],[470,30,230],[520,36,200],[560,26,150]])n.fillRect(o,640-l,a,l),n.beginPath(),n.moveTo(o-6,640-l),n.lineTo(o+a/2,640-l-60),n.lineTo(o+a+6,640-l),n.fill();if(t){n.fillStyle="#ffd77a";for(let o=0;o<9;o++)n.fillRect(I(432,580),I(450,620),5,8)}r(780,30,t?"#161a3a":"#4f7a5c",.012),r(870,25,t?"#10132c":"#3b6247",.02),Wt[t?"skyNight":"skyDay"]=nn(e,{wrap:!1})}{let[n,s]=en(2048,2048);s.translate(1024,1024),s.strokeStyle="#fff",s.fillStyle="#fff",s.lineCap="round";let r=(a,l)=>{s.lineWidth=l,s.beginPath(),s.arc(0,0,a,0,rt),s.stroke()};r(1e3,12),r(960,5),r(800,9),r(560,6),r(520,3),r(250,7),r(140,4);for(let a=0;a<12;a++){let l=a/12*rt;s.save(),s.rotate(l),s.translate(0,-880),s.lineWidth=8,s.beginPath(),s.arc(0,0,46,.6,rt-.6),s.stroke(),s.beginPath(),s.arc(18,0,38,2.2,4.1,!0),s.stroke(),s.restore()}s.font="bold 60px serif",s.textAlign="center";let o="\u16A0\u16A2\u16A6\u16A8\u16B1\u16B2\u16B7\u16B9\u16BA\u16BE\u16C1\u16C3\u16C7\u16C8\u16C9\u16CA\u16CF\u16D2\u16D6\u16D7\u16DA\u16DC\u16DE\u16DF";for(let a=0;a<40;a++)s.save(),s.rotate(a/40*rt),s.fillText(o[a%o.length],0,-660),s.restore();s.lineWidth=5;for(let a=0;a<8;a++){let l=a/8*rt;s.beginPath(),s.moveTo(Math.cos(l)*250,Math.sin(l)*250),s.lineTo(Math.cos(l+2.36)*520,Math.sin(l+2.36)*520),s.stroke()}for(let a=0;a<8;a++){let l=a/8*rt+.2;s.beginPath(),s.arc(Math.cos(l)*400,Math.sin(l)*400,18,0,rt),s.fill()}s.beginPath(),s.arc(0,0,50,0,rt),s.fill(),Wt.circle=nn(n,{srgb:!1,wrap:!1})}{let[t,e]=en(512,512);e.strokeStyle="#fff",e.lineCap="round",e.lineJoin="round";let n=(s,r,o,a,l,c)=>{if(c>5||l<.6)return;e.lineWidth=l,e.beginPath(),e.moveTo(s,r);let h=s,u=r,d=6;for(let f=0;f<d;f++)o+=I(-.5,.5),h+=Math.cos(o)*a/d,u+=Math.sin(o)*a/d,e.lineTo(h,u),I()<.3&&n(h,u,o+I(-1.2,1.2),a*.5,l*.6,c+1);e.stroke(),n(h,u,o+I(-.6,.6),a*.7,l*.7,c+1)};for(let s=0;s<4;s++)n(256,256,s/4*rt+I(-.4,.4),140,7,0);Wt.crack=nn(t,{srgb:!1,wrap:!1})}{let[t,e]=en(512,512);e.strokeStyle="rgba(240,236,248,.85)",e.lineWidth=2;let n=10;for(let s=0;s<=n;s++){let r=s/n*Math.PI/2;e.beginPath(),e.moveTo(0,0),e.lineTo(Math.cos(r)*512,Math.sin(r)*512),e.stroke()}for(let s=40;s<512;s+=I(36,60)){e.beginPath();for(let r=0;r<=n;r++){let o=r/n*Math.PI/2,a=s*(1-.08*Math.sin(r*3)),l=Math.cos(o)*a,c=Math.sin(o)*a;r?e.quadraticCurveTo(Math.cos(o-.08)*a*.92,Math.sin(o-.08)*a*.92,l,c):e.moveTo(l,c)}e.stroke()}Wt.web=nn(t,{wrap:!1})}{let[t,e]=en(256,512);e.fillStyle="#1e2a6a",e.fillRect(0,0,256,512),Li(e,256,512,3e3,.2,["#121a4a","#34428a"]),e.fillStyle="#d9a64a",e.fillRect(0,0,256,18),e.fillRect(14,0,8,512),e.fillRect(234,0,8,512),e.translate(128,230),e.fillStyle="#f0c35a",e.beginPath();for(let n=0;n<16;n++){let s=n%2?26:n%4?60:90,r=n/16*rt-Math.PI/2;e.lineTo(Math.cos(r)*s,Math.sin(r)*s)}e.fill(),e.setTransform(1,0,0,1,0,0),e.fillStyle="#d9a64a",e.beginPath(),e.moveTo(14,440),e.lineTo(128,512),e.lineTo(242,440),e.lineTo(242,452),e.lineTo(128,500),e.lineTo(14,452),e.fill(),Wt.banner=nn(t,{wrap:!1})}{let[t,e]=en(1024,1024);e.fillStyle="#4a2456",e.fillRect(0,0,1024,1024),Li(e,1024,1024,3e4,.25,["#32163d","#6a3a78"]),e.strokeStyle="#d9a64a",e.lineWidth=18,e.strokeRect(50,50,924,924),e.lineWidth=6,e.strokeRect(92,92,840,840),e.fillStyle="#6a2f62",e.fillRect(104,104,816,816),Li(e,1024,1024,9e3,.2,["#4a2456"]),e.strokeStyle="#d9a64a",e.lineWidth=5,e.beginPath(),e.arc(512,512,260,0,rt),e.stroke(),e.beginPath(),e.arc(512,512,150,0,rt),e.stroke();for(let n=0;n<8;n++){let s=n/8*rt;e.beginPath(),e.moveTo(512+Math.cos(s)*150,512+Math.sin(s)*150),e.lineTo(512+Math.cos(s)*330,512+Math.sin(s)*330),e.stroke()}for(let n=0;n<40;n++){let s=n/40;e.fillStyle="#d9a64a";for(let[r,o]of[[70+s*884,70],[70+s*884,954],[70,70+s*884],[954,70+s*884]])e.beginPath(),e.arc(r,o,7,0,rt),e.fill()}Wt.rug=nn(t,{wrap:!1})}{let[t,e]=en(64,256);e.fillStyle="#ddd",e.fillRect(0,0,64,256),Li(e,64,256,500,.2,["#999","#fff"]),e.fillStyle="#f3d28a",e.fillRect(6,30,52,6),e.fillRect(6,220,52,6),e.fillRect(6,120,52,3),e.fillStyle="rgba(0,0,0,.25)",e.fillRect(0,0,5,256),e.fillRect(59,0,5,256),Wt.spine=nn(t,{wrap:!1})}{let[t,e]=en(256,256);e.fillStyle="#efe2c2",e.fillRect(0,0,256,256),Li(e,256,256,800,.15,["#b8a27a"]),e.strokeStyle="rgba(70,40,30,.6)",e.lineWidth=2;for(let n=34;n<220;n+=18){e.beginPath(),e.moveTo(26,n);for(let s=26;s<I(150,230);s+=8)e.lineTo(s,n+I(-1.5,1.5));e.stroke()}e.beginPath(),e.arc(190,196,26,0,rt),e.stroke(),Wt.paper=nn(t,{wrap:!1})}{let[t,e]=en(512,512);e.fillStyle="#e9d9b4",e.fillRect(0,0,512,512),Li(e,512,512,3e3,.15,["#b49a6e"]),e.strokeStyle="rgba(80,50,30,.75)",e.lineWidth=3,e.beginPath(),e.arc(256,256,200,0,rt),e.stroke(),e.lineWidth=1.5,e.beginPath(),e.arc(256,256,120,0,rt),e.stroke();for(let s=0;s<12;s++){let r=s/12*rt;e.beginPath(),e.moveTo(256,256),e.lineTo(256+Math.cos(r)*200,256+Math.sin(r)*200),e.stroke()}e.fillStyle="rgba(80,50,30,.9)";let n=[];for(let s=0;s<26;s++){let r=I(rt),o=I(30,190);n.push([256+Math.cos(r)*o,256+Math.sin(r)*o]),e.beginPath(),e.arc(n[s][0],n[s][1],I(2,5),0,rt),e.fill()}e.lineWidth=1.2,e.beginPath();for(let s=0;s<8;s++)e.lineTo(...n[s]);e.stroke(),Wt.chart=nn(t,{wrap:!1})}{let[t,e]=en(128,128),n=e.createRadialGradient(64,64,0,64,64,64);n.addColorStop(0,"rgba(255,255,255,1)"),n.addColorStop(.22,"rgba(255,255,255,.55)"),n.addColorStop(.6,"rgba(255,255,255,.12)"),n.addColorStop(1,"rgba(255,255,255,0)"),e.fillStyle=n,e.fillRect(0,0,128,128),Wt.glow=nn(t,{srgb:!1,wrap:!1})}{let[t,e]=en(128,128),n=e.createRadialGradient(64,64,0,64,64,64);n.addColorStop(0,"rgba(255,255,255,.9)"),n.addColorStop(.5,"rgba(255,255,255,.35)"),n.addColorStop(1,"rgba(255,255,255,0)"),e.fillStyle=n,e.fillRect(0,0,128,128),Wt.puff=nn(t,{srgb:!1,wrap:!1})}{let[t,e]=en(128,128),n=e.createRadialGradient(64,64,0,64,64,64);n.addColorStop(0,"rgba(0,0,0,.75)"),n.addColorStop(.55,"rgba(0,0,0,.35)"),n.addColorStop(1,"rgba(0,0,0,0)"),e.fillStyle=n,e.fillRect(0,0,128,128),Wt.blob=nn(t,{srgb:!1,wrap:!1})}{let[t,e]=en(256,256),n=e.createRadialGradient(128,128,0,128,128,128);n.addColorStop(0,"#ffffff"),n.addColorStop(.6,"#c9c9c9"),n.addColorStop(1,"#7a7a7a"),e.fillStyle=n,e.fillRect(0,0,256,256),e.strokeStyle="rgba(255,255,255,.55)",e.lineCap="round";for(let s=0;s<5;s++){e.lineWidth=I(4,9),e.beginPath();let r=I(rt);for(let o=0;o<1;o+=.02){let a=r+o*4.2,l=18+o*92,c=128+Math.cos(a)*l,h=128+Math.sin(a)*l;o?e.lineTo(c,h):e.moveTo(c,h)}e.stroke()}for(let s=0;s<26;s++){let r=I(rt),o=I(10,105),a=128+Math.cos(r)*o,l=128+Math.sin(r)*o,c=I(3,9);e.fillStyle="rgba(255,255,255,.7)",e.beginPath(),e.arc(a,l,c,0,rt),e.fill(),e.fillStyle="rgba(120,120,120,.6)",e.beginPath(),e.arc(a+c*.3,l+c*.3,c*.55,0,rt),e.fill()}Wt.brew=nn(t,{wrap:!1})}{let[t,e]=en(128,128);e.fillStyle="#efe2c2",e.fillRect(0,0,128,128),e.strokeStyle="#7a4a2a",e.lineWidth=6,e.strokeRect(8,8,112,112),e.fillStyle="#7a4a2a",e.beginPath(),e.arc(64,64,22,0,rt),e.fill(),Wt.label=nn(t,{wrap:!1})}}var Js={uDust:{value:null},uDustMin:{value:new Q(-2.4,-2.4)},uDustSize:{value:new Q(14.8,14.8)},uDustOn:{value:1},uLock:{value:new Le(0,1,1,1)},uTime:{value:0},uNight:{value:0}},K_="varying vec3 vWP; varying vec3 vWN;",j_=`{ vec4 wp4 = vec4(transformed, 1.0); vec3 wn3 = objectNormal;
  #ifdef USE_INSTANCING
  wp4 = instanceMatrix * wp4; wn3 = mat3(instanceMatrix) * wn3;
  #endif
  vWP = (modelMatrix * wp4).xyz; vWN = normalize(mat3(modelMatrix) * wn3); }`,Q_=`varying vec3 vWP; varying vec3 vWN;
uniform sampler2D uDust; uniform vec2 uDustMin; uniform vec2 uDustSize; uniform float uDustOn; uniform vec4 uLock; uniform float uTime; uniform float uNight;
uniform float uCut; uniform float uCutOn; uniform float uDustK;
float h21(vec2 p){ return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }
float vn(vec2 p){ vec2 i = floor(p), f = fract(p); f = f * f * (3. - 2. * f); return mix(mix(h21(i), h21(i + vec2(1, 0)), f.x), mix(h21(i + vec2(0, 1)), h21(i + vec2(1, 1)), f.x), f.y); }
float zoneLock(vec2 p){
  if (p.y > 4.4 && p.x < 3.6) return uLock.y;
  if (p.x > 4.4 && p.y < 3.6) return uLock.z;
  if (p.x > 7.3 && p.y > 7.3) return uLock.w;
  return uLock.x; }`,tv=`
  #ifdef USE_CUT
  if (uCutOn > .5 && vWP.y > uCut) discard;
  #endif
  { float d = 0.;
    if (uDustOn > .001) { vec2 duv = (vWP.xz - uDustMin) / uDustSize; d = texture2D(uDust, duv).r * uDustOn * uDustK; }
    float lk = zoneLock(vWP.xz);
    if (d > .002) {
      float up = clamp(vWN.y, 0., 1.);
      vec2 q = vWP.xz * 2.3 + vWP.y * 1.7;
      float n = vn(q) * .55 + vn(q * 4.1) * .3 + vn(q * 13.) * .15;
      float cover = clamp(d * (.55 + .6 * up) * (.6 + .8 * n), 0., 1.);
      float l = dot(diffuseColor.rgb, vec3(.3, .55, .15));
      vec3 grey = mix(diffuseColor.rgb, vec3(l) * vec3(.95, .9, .88), .65) * .8;
      diffuseColor.rgb = mix(diffuseColor.rgb, grey, clamp(d * 1.2, 0., 1.));
      diffuseColor.rgb = mix(diffuseColor.rgb, vec3(.47, .43, .42), cover * .8);
    }
    if (lk > .002) { float l2 = dot(diffuseColor.rgb, vec3(.3, .55, .15)); float fogn = vn(vWP.xz * .9 + vec2(uTime * .05, uTime * .03)); diffuseColor.rgb = mix(diffuseColor.rgb, vec3(l2) * vec3(.5, .46, .66) + vec3(.05, .04, .09) * fogn, lk * .88) * (1. - lk * (.38 + .1 * fogn)); }
  }`,ev=`
  #ifdef USE_CUT
  if (uCutOn > .5) { float band = 1. - smoothstep(0., .07, abs(vWP.y - uCut)); totalEmissiveRadiance += vec3(.55, 1., .9) * band * 2.4; }
  #endif`;function Xr(i,{cut:t=!1,dustK:e=1}={}){let n={uCut:{value:99},uCutOn:{value:0},uDustK:{value:e}};return i.userData.u=n,t&&(i.defines=Object.assign(i.defines||{},{USE_CUT:""})),i.onBeforeCompile=s=>{Object.assign(s.uniforms,Js,n),s.vertexShader=s.vertexShader.replace("#include <common>",`#include <common>
`+K_).replace("#include <project_vertex>",`#include <project_vertex>
`+j_),s.fragmentShader=s.fragmentShader.replace("#include <common>",`#include <common>
`+Q_).replace("#include <map_fragment>",`#include <map_fragment>
`+tv).replace("#include <emissivemap_fragment>",`#include <emissivemap_fragment>
`+ev)},i.customProgramCacheKey=()=>"atelier"+(t?"c":""),i}var U={},ee=(i,t)=>Xr(new Bn(Object.assign({roughness:.85,metalness:0,envMapIntensity:.35},i)),t);function vf(){Object.assign(U,{floor:ee({map:Wt.floor,bumpMap:Wt.floorBump,bumpScale:1.2,roughness:.32,metalness:.05,envMapIntensity:.9}),deck:ee({map:Wt.deck,bumpMap:Wt.deckBump,bumpScale:1.4,roughness:.7}),wall:ee({map:Wt.wall,bumpMap:Wt.wallBump,bumpScale:2,roughness:.92}),stone:ee({map:Wt.wall,color:"#d8cde0",roughness:.9,bumpMap:Wt.wallBump,bumpScale:1}),stoneDark:ee({map:Wt.wall,color:"#8d8296",roughness:.9}),cap:ee({color:"#7d708a",roughness:.85}),wood:ee({map:Wt.wood,roughness:.62}),woodDark:ee({map:Wt.woodDark,roughness:.55}),woodRed:ee({map:Wt.woodRed,roughness:.5}),iron:ee({color:"#2b2731",roughness:.42,metalness:.65,envMapIntensity:.8}),brass:ee({color:"#c99543",roughness:.32,metalness:.9,envMapIntensity:1}),gold:ee({color:"#e7b54d",roughness:.25,metalness:1,emissive:"#3a2200",emissiveIntensity:.35,envMapIntensity:1.2}),copper:ee({color:"#c46a3c",roughness:.3,metalness:.95,envMapIntensity:1.1}),glass:Xr(new Bn({color:"#cfe6ff",roughness:.05,metalness:0,transparent:!0,opacity:.28,envMapIntensity:1.4,depthWrite:!1})),clothPurple:ee({color:"#6a2f74",roughness:1}),clothTeal:ee({color:"#2f6f73",roughness:1}),clothGold:ee({color:"#c99a45",roughness:.9}),clothRed:ee({color:"#8c2f3a",roughness:1}),clothBlue:ee({color:"#26346f",roughness:1}),paper:ee({map:Wt.paper,roughness:.9}),paperPlain:ee({color:"#efe2c2",roughness:.9}),chart:ee({map:Wt.chart,roughness:.9}),book:ee({map:Wt.spine,roughness:.75}),rug:ee({map:Wt.rug,roughness:1}),banner:ee({map:Wt.banner,roughness:.95,side:qe}),leaf:ee({color:"#4f8a46",roughness:.75}),leafDark:ee({color:"#2e5c37",roughness:.75}),leafDry:ee({color:"#8a7a45",roughness:.9}),lavender:ee({color:"#8a6bbd",roughness:.8}),flower:ee({color:"#ff9ac8",roughness:.7,emissive:"#5a1030",emissiveIntensity:.3}),soil:ee({color:"#3b2a1e",roughness:1}),flowerGold:ee({color:"#ffd04a",roughness:.7,emissive:"#5a3a00",emissiveIntensity:.25}),flowerWhite:ee({color:"#fff4ea",roughness:.7,emissive:"#3a3030",emissiveIntensity:.2}),flowerBlue:ee({color:"#7fa8ff",roughness:.7,emissive:"#102050",emissiveIntensity:.3}),water:Xr(new Bn({color:"#7fc4e8",roughness:.05,metalness:.1,transparent:!0,opacity:.8,envMapIntensity:1.6}),{dustK:0}),lanternPaper:ee({color:"#ffe0b0",emissive:"#ffa040",emissiveIntensity:1.1,roughness:.8}),terracotta:ee({color:"#b5643f",roughness:.85}),wax:ee({color:"#f3e7cf",roughness:.6}),crystal:ee({color:"#7fe8d8",emissive:"#19a08c",emissiveIntensity:1.1,roughness:.15,metalness:.1,envMapIntensity:1.5}),crystalPink:ee({color:"#ff9ad8",emissive:"#b02a7a",emissiveIntensity:1,roughness:.15,envMapIntensity:1.5}),crystalBlue:ee({color:"#8fb4ff",emissive:"#2a4ad0",emissiveIntensity:1.1,roughness:.15,envMapIntensity:1.5}),potion:ee({color:"#46e0c6",emissive:"#1fb59c",emissiveIntensity:.9,roughness:.2}),potionPink:ee({color:"#ff7ac8",emissive:"#d43b98",emissiveIntensity:.8,roughness:.2}),potionGold:ee({color:"#ffd36b",emissive:"#d99a1f",emissiveIntensity:.8,roughness:.2}),potionBlue:ee({color:"#6aa8ff",emissive:"#2a5ad8",emissiveIntensity:.8,roughness:.2}),potionInk:ee({color:"#4b2a7a",emissive:"#2a0f5a",emissiveIntensity:.8,roughness:.2}),cork:ee({color:"#8b6a4a",roughness:.9}),skin:ee({color:"#f3d3c2",roughness:.8}),brew:Xr(new Bn({color:"#3ff0b5",emissive:"#3ff0b5",emissiveIntensity:.7,roughness:.9,envMapIntensity:0,map:Wt.brew,emissiveMap:Wt.brew}),{dustK:0}),ironIn:ee({color:"#2b2731",roughness:.42,metalness:.65,envMapIntensity:.8,side:qe}),bottle:Xr(new Bn({color:"#ffffff",roughness:.08,metalness:0,transparent:!0,opacity:.62,envMapIntensity:1.5})),ember:new Ae({color:"#ff7a2a"}),flame:new Ae({color:"#ffb347",transparent:!0,opacity:.95,blending:bn,depthWrite:!1}),flameCore:new Ae({color:"#fff0b8",transparent:!0,blending:bn,depthWrite:!1}),sky:new Ae({map:Wt.skyDay}),dark:new Ae({color:"#0c0710"}),circle:new Ae({map:Wt.circle,transparent:!0,color:"#ffc964",opacity:.55,depthWrite:!1,blending:bn,polygonOffset:!0,polygonOffsetFactor:-2}),crack:new Ae({map:Wt.crack,transparent:!0,color:"#1b1020",opacity:.85,depthWrite:!1,polygonOffset:!0,polygonOffsetFactor:-3}),web:new Ae({map:Wt.web,transparent:!0,depthWrite:!1,side:qe,opacity:.75}),blob:new Ae({map:Wt.blob,transparent:!0,depthWrite:!1,opacity:.55,polygonOffset:!0,polygonOffsetFactor:-1})})}function bf(i){if(!i.isMeshStandardMaterial)return i;let t=i.clone();return Xr(t,{cut:!0}),t}var Mf=new Ae({color:"#5ef2d6",transparent:!0,opacity:.22,depthWrite:!1,blending:bn});var ko=new L;function ci(i,t,e,n,s,r){let o=2*Math.PI*s/4,a=Math.max(r-2*s,0),l=Math.PI/4;ko.copy(t),ko[n]=0,ko.normalize();let c=.5*o/(o+a),h=1-ko.angleTo(i)/l;return Math.sign(ko[e])===1?h*c:a/(o+a)+c+c*(1-h)}var rl=class extends Ze{constructor(t=1,e=1,n=1,s=2,r=.1){if(s=s*2+1,r=Math.min(t/2,e/2,n/2,r),super(1,1,1,s,s,s),s===1)return;let o=this.toNonIndexed();this.index=null,this.attributes.position=o.attributes.position,this.attributes.normal=o.attributes.normal,this.attributes.uv=o.attributes.uv;let a=new L,l=new L,c=new L(t,e,n).divideScalar(2).subScalar(r),h=this.attributes.position.array,u=this.attributes.normal.array,d=this.attributes.uv.array,f=h.length/6,g=new L,x=.5/s;for(let m=0,p=0;m<h.length;m+=3,p+=2)switch(a.fromArray(h,m),l.copy(a),l.x-=Math.sign(l.x)*x,l.y-=Math.sign(l.y)*x,l.z-=Math.sign(l.z)*x,l.normalize(),h[m+0]=c.x*Math.sign(a.x)+l.x*r,h[m+1]=c.y*Math.sign(a.y)+l.y*r,h[m+2]=c.z*Math.sign(a.z)+l.z*r,u[m+0]=l.x,u[m+1]=l.y,u[m+2]=l.z,Math.floor(m/f)){case 0:g.set(1,0,0),d[p+0]=ci(g,l,"z","y",r,n),d[p+1]=1-ci(g,l,"y","z",r,e);break;case 1:g.set(-1,0,0),d[p+0]=1-ci(g,l,"z","y",r,n),d[p+1]=1-ci(g,l,"y","z",r,e);break;case 2:g.set(0,1,0),d[p+0]=1-ci(g,l,"x","z",r,t),d[p+1]=ci(g,l,"z","x",r,n);break;case 3:g.set(0,-1,0),d[p+0]=1-ci(g,l,"x","z",r,t),d[p+1]=1-ci(g,l,"z","x",r,n);break;case 4:g.set(0,0,1),d[p+0]=1-ci(g,l,"x","y",r,t),d[p+1]=1-ci(g,l,"y","x",r,e);break;case 5:g.set(0,0,-1),d[p+0]=ci(g,l,"x","y",r,t),d[p+1]=1-ci(g,l,"y","x",r,e);break}}};function Ks(i,t=!1){let e=i[0].index!==null,n=new Set(Object.keys(i[0].attributes)),s=new Set(Object.keys(i[0].morphAttributes)),r={},o={},a=i[0].morphTargetsRelative,l=new Oe,c=0;for(let h=0;h<i.length;++h){let u=i[h],d=0;if(e!==(u.index!==null))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". All geometries must have compatible attributes; make sure index attribute exists among all geometries, or in none of them."),null;for(let f in u.attributes){if(!n.has(f))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+'. All geometries must have compatible attributes; make sure "'+f+'" attribute exists among all geometries, or in none of them.'),null;r[f]===void 0&&(r[f]=[]),r[f].push(u.attributes[f]),d++}if(d!==n.size)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". Make sure all geometries have the same number of attributes."),null;if(a!==u.morphTargetsRelative)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". .morphTargetsRelative must be consistent throughout all geometries."),null;for(let f in u.morphAttributes){if(!s.has(f))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+".  .morphAttributes must be consistent throughout all geometries."),null;o[f]===void 0&&(o[f]=[]),o[f].push(u.morphAttributes[f])}if(t){let f;if(e)f=u.index.count;else if(u.attributes.position!==void 0)f=u.attributes.position.count;else return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". The geometry must have either an index or a position attribute"),null;l.addGroup(c,f,h),c+=f}}if(e){let h=0,u=[];for(let d=0;d<i.length;++d){let f=i[d].index;for(let g=0;g<f.count;++g)u.push(f.getX(g)+h);h+=i[d].attributes.position.count}l.setIndex(u)}for(let h in r){let u=wf(r[h]);if(!u)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" attribute."),null;l.setAttribute(h,u)}for(let h in o){let u=o[h][0].length;if(u===0)break;l.morphAttributes=l.morphAttributes||{},l.morphAttributes[h]=[];for(let d=0;d<u;++d){let f=[];for(let x=0;x<o[h].length;++x)f.push(o[h][x][d]);let g=wf(f);if(!g)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" morphAttribute."),null;l.morphAttributes[h].push(g)}}return l}function wf(i){let t,e,n,s=-1,r=0;for(let c=0;c<i.length;++c){let h=i[c];if(t===void 0&&(t=h.array.constructor),t!==h.array.constructor)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.array must be of consistent array types across matching attributes."),null;if(e===void 0&&(e=h.itemSize),e!==h.itemSize)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.itemSize must be consistent across matching attributes."),null;if(n===void 0&&(n=h.normalized),n!==h.normalized)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.normalized must be consistent across matching attributes."),null;if(s===-1&&(s=h.gpuType),s!==h.gpuType)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.gpuType must be consistent across matching attributes."),null;r+=h.count*e}let o=new t(r),a=new we(o,e,n),l=0;for(let c=0;c<i.length;++c){let h=i[c];if(h.isInterleavedBufferAttribute){let u=l/e;for(let d=0,f=h.count;d<f;d++)for(let g=0;g<e;g++){let x=h.getComponent(d,g);a.setComponent(d+u,g,x)}}else o.set(h.array,l);l+=h.count*e}return s!==void 0&&(a.gpuType=s),a}var ji=L;function Ss(i,t,e=0,n=0,s=0,r=!0){let o=new _t(i,t);return o.position.set(e,n,s),o.castShadow=r,o.receiveShadow=!0,o}function nv(i,t=1){let e=i.attributes.position,n=i.attributes.normal,s=i.attributes.uv;for(let r=0;r<e.count;r++){let o=Math.abs(n.getX(r)),a=Math.abs(n.getY(r)),l,c;a>.5?(l=e.getX(r),c=e.getZ(r)):o>.5?(l=e.getZ(r),c=e.getY(r)):(l=e.getX(r),c=e.getY(r)),s.setXY(r,l*t,c*t)}return s.needsUpdate=!0,i}function gt(i,t,e,n,s,r,o,a=0,l=1){let c=a?new rl(i,t,e,2,Math.min(a,i/2.1,t/2.1,e/2.1)):new Ze(i,t,e);return l&&nv(c,l),Ss(c,n,s,r,o)}function Qt(i,t,e,n,s,r,o,a=20,l=!1){return Ss(new On(i,t,e,a,1,l),n,s,r,o)}function dn(i,t,e,n,s,r=16,o=12){return Ss(new li(i,r,o),t,e,n,s)}function $n(i,t,e,n,s,r=24){return Ss(new Pi(i.map(o=>new Q(o[0],o[1])),r),t,e,n,s)}function Sn(i,t,e,n,s,r,o=8,a=24,l=Math.PI*2){return Ss(new wn(i,t,o,a,l),e,n,s,r)}function Gn(...i){let t=new At;for(let e of i)e&&t.add(e);return t}function iv(i,t,e,n,s,r=20,o=1){let a=(e-t)/2,l=(t+e)/2;i.moveTo(t,n),i.lineTo(e,n),i.lineTo(e,s);for(let c=1;c<r;c++){let h=c/r*Math.PI;i.lineTo(l+Math.cos(h)*a,s+Math.sin(h)*a*o)}return i.lineTo(t,s),i.lineTo(t,n),i}function Di(i,t,e,n,s,r,o=[],a={}){let l=new ji(i[0],0,i[1]),c=new ji(t[0],0,t[1]),h=c.clone().sub(l).normalize(),u=new ji(0,1,0),d=new ji().crossVectors(h,u),f=new ji(r[0],0,r[1]).sub(l);d.dot(f)>0&&([l,c]=[c,l],h.negate(),d=new ji().crossVectors(h,u));let g=l.distanceTo(c),x=a.ext??0,m=a.y0||0,p=new ei;if(a.arch){p.moveTo(-x,e),p.lineTo(-x,m);for(let C=0;C<=24;C++){let P=C/24;p.lineTo(P*g,m+Math.sin(P*Math.PI)*a.arch)}p.lineTo(g+x,m),p.lineTo(g+x,e),p.lineTo(-x,e)}else p.moveTo(-x,m),p.lineTo(g+x,m),p.lineTo(g+x,e),p.lineTo(-x,e),p.lineTo(-x,m);let v=[];for(let T of o){let C=new ji(T.at[0],0,T.at[1]).sub(l).dot(h),P=new kr;iv(P,C-T.w/2,C+T.w/2,T.v0,T.vs,24),p.holes.push(P),v.push({u:C,...T})}let b=new $a(p,{depth:n,bevelEnabled:!1,curveSegments:24}),_=new _t(b,s),N=new ne().makeBasis(h,u,d);return N.setPosition(l),_.applyMatrix4(N),_.castShadow=_.receiveShadow=!0,_.userData.frame={A:l,U:h,W:d,len:g},_.userData.holes=v,_}function sn(i,t,e,n=0){return i.A.clone().addScaledVector(i.U,t).add(new ji(0,e,0)).addScaledVector(i.W,n)}function Zn(i,t){return i.quaternion.setFromRotationMatrix(new ne().makeBasis(t.U.clone().negate(),new ji(0,1,0),t.W.clone().negate())),i}function Sf(i,{cast:t=!0,keep:e=n=>n.userData.keep}={}){i.updateMatrixWorld(!0);let n=new Map,s=[];i.traverse(a=>{if(!a.isMesh||a.isInstancedMesh||e(a))return;let l=a.parent,c=!1;for(;l&&l!==i;){if(e(l)){c=!0;break}l=l.parent}if(c)return;let h=Array.isArray(a.material)?a.material:[a.material],u=a.geometry.index?a.geometry.toNonIndexed():a.geometry.clone();u.attributes.uv||u.setAttribute("uv",new we(new Float32Array(u.attributes.position.count*2),2));for(let f of Object.keys(u.attributes))["position","normal","uv"].includes(f)||u.deleteAttribute(f);let d=new ne().copy(i.matrixWorld).invert();if(u.applyMatrix4(new ne().multiplyMatrices(d,a.matrixWorld)),h.length===1)r(h[0],u,a.castShadow);else for(let f of a.geometry.groups.length?u.groups.length?u.groups:a.geometry.groups:[{start:0,count:u.attributes.position.count,materialIndex:0}]){let g=sv(u,f.start,f.count);r(h[f.materialIndex],g,a.castShadow)}s.push(a)});function r(a,l,c){let h=a.uuid+(c?"c":"");n.has(h)||n.set(h,{m:a,c,gs:[]}),n.get(h).gs.push(l)}for(let a of s)a.parent.remove(a);let o=[];for(let{m:a,c:l,gs:c}of n.values()){let h=Ks(c,!1);if(!h)continue;let u=new _t(h,a);u.castShadow=t&&l,u.receiveShadow=!0,u.userData.merged=!0,i.add(u),o.push(u)}return o}function sv(i,t,e){let n=new Oe;for(let s of["position","normal","uv"]){let r=i.attributes[s];r&&n.setAttribute(s,new we(r.array.slice(t*r.itemSize,(t+e)*r.itemSize),r.itemSize))}return n}function Re(i){i.updateMatrixWorld(!0);let t=new ne().copy(i.matrixWorld).invert(),e=new Map,n=[],s=r=>{for(let o of[...r.children])if(!o.userData.keep){if(o.isMesh&&!o.isInstancedMesh&&!Array.isArray(o.material)){let a=o.geometry.index?o.geometry.toNonIndexed():o.geometry.clone();a.attributes.uv||a.setAttribute("uv",new we(new Float32Array(a.attributes.position.count*2),2));for(let c of Object.keys(a.attributes))["position","normal","uv"].includes(c)||a.deleteAttribute(c);a.applyMatrix4(new ne().multiplyMatrices(t,o.matrixWorld));let l=o.material.uuid+(o.castShadow?"c":"")+"|"+o.renderOrder;e.has(l)||e.set(l,{m:o.material,cast:o.castShadow,ro:o.renderOrder,gs:[]}),e.get(l).gs.push(a),n.push(o)}s(o)}};s(i);for(let r of n)r.parent.remove(r);for(let{m:r,cast:o,ro:a,gs:l}of e.values()){let c=Ks(l,!1);if(!c)continue;let h=new _t(c,r);h.castShadow=o,h.receiveShadow=!0,h.renderOrder=a,i.add(h)}return i}var qr=L,Xt={slots:{},windows:[],aim:[],walls:{},fire:{},lights:{}};function Af(i){let t=new At;t.name="room",i.add(t);let e=new At;t.add(e);let n=new ei;Zs.forEach(([c,h],u)=>u?n.lineTo(c,-h):n.moveTo(c,-h));let s=new _s(n);s.rotateX(-Math.PI/2);{let c=s.attributes.uv,h=s.attributes.position;for(let u=0;u<c.count;u++)c.setXY(u,h.getX(u)/2.4,h.getZ(u)/2.4)}let r=Ss(s,U.floor,0,0,0,!1);r.name="floor",t.add(r),Xt.floor=r,Xt.aim.push(r);{let c=new Ze(4.7,.06,4.7),h=c.attributes.uv,u=c.attributes.position;for(let f=0;f<h.count;f++)h.setXY(f,(u.getX(f)+2.35)/2.16,(u.getZ(f)+2.35)/2.16);let d=Ss(c,U.deck,9.65,.03,9.65,!1);e.add(d),Xt.aim.push(d);for(let[f,g,x,m]of[[7.3,9.65,.1,4.7],[9.65,7.3,4.7,.1]])e.add(gt(x,.09,m,U.woodDark,f,.045,g))}let o=[U.wall,U.cap],a=Xt.walls;a.chamfer=Di([0,4],[4,0],Hn,Vn,o,[5,5],[{at:[2,2],w:2.8,v0:.55,vs:2.25}],{ext:.25}),a.right=Di([4,0],[9,0],Hn,Vn,o,[6,5],[{at:[6.9,0],w:1.2,v0:1.25,vs:2.45}],{ext:.2}),a.rJamb=Di([9,0],[9,-2.2],Hn,Vn,o,[10,-1],[],{ext:.15}),a.rBack=Di([9,-2.2],[12,-2.2],Hn,Vn,o,[10,-1],[{at:[10.5,-2.2],w:1.6,v0:.95,vs:2.35}],{ext:.2}),a.rLintel=Di([9,0],[12,0],Hn,Vn,o,[10,3],[],{y0:3,arch:.5}),a.left=Di([0,4],[0,9.5],Hn,Vn,o,[5,6],[],{ext:.2}),a.lJamb=Di([0,9.5],[-2.2,9.5],Hn,Vn,o,[-1,11],[],{ext:.15}),a.lBack=Di([-2.2,9.5],[-2.2,12],Hn,Vn,o,[-1,11],[{at:[-2.2,10.75],w:1.4,v0:.9,vs:2.2}],{ext:.2}),a.lLintel=Di([0,9.5],[0,12],Hn,Vn,o,[3,11],[],{y0:3,arch:.5});for(let c in a)t.add(a[c]),Xt.aim.push(a[c]);let l=[[a.chamfer,0,5.66],[a.right,0,5],[a.rJamb,0,2.2],[a.rBack,0,3],[a.left,0,5.5],[a.lJamb,0,2.2],[a.lBack,0,2.5]];Xt.cornice=[];for(let[c,h,u]of l){let d=c.userData.frame,f=gt(u-h,.14,.05,U.woodDark,0,0,0);f.position.copy(sn(d,(h+u)/2,.07,-.025)),Zn(f,d),e.add(f);for(let g=h+.3;g<u-.2;g+=.62)Xt.cornice.push({p:sn(d,g,Hn-.14,-.1),f:d,w:.58})}for(let c of[a.rLintel,a.lLintel]){let h=c.userData.frame;for(let u=.3;u<2.8;u+=.62)Xt.cornice.push({p:sn(h,u,Hn-.14,-.1),f:h,w:.58})}ol(t,e,a.chamfer,2.8,.55,2.25,"grand"),ol(t,e,a.right,1.2,1.25,2.45,"small"),ol(t,e,a.rBack,1.6,.95,2.35,"alcove"),ol(t,e,a.lBack,1.4,.9,2.2,"nook");{let c=a.chamfer.userData.frame,h=c.len/2,u=Gn(gt(2.9,.1,.52,U.woodDark,0,.48,.26,.02),gt(2.9,.42,.06,U.woodRed,0,.22,.5,.01),gt(2.9,.05,.5,U.woodDark,0,.03,.27));for(let d=0;d<4;d++)u.add(gt(.5,.26,.02,U.woodDark,-1.05+d*.7,.22,.535,.005));u.position.copy(sn(c,h,0,0)),Zn(u,c),e.add(u),Xt.seat=u}{let c=new _t(new Je(Jt.r*2,Jt.r*2),U.circle);c.rotation.x=-Math.PI/2,c.position.set(Jt.x,.006,Jt.z),c.renderOrder=2,t.add(c),Xt.circle=c;let h=new _t(new Or(Jt.r*.995,Jt.r*1.04,96),new Bn({color:"#c99543",metalness:.9,roughness:.3}));h.rotation.x=-Math.PI/2,h.position.set(Jt.x,.004,Jt.z),h.receiveShadow=!0,e.add(h)}Xt.arch=[];{let c=new qr(3.75,0,3.75),h=new qr(1,0,-1).normalize(),u=3.75*Math.SQRT2,d=1.75,f=21,g=2.95,x=m=>c.clone().addScaledVector(h,m*u).add(new qr(0,g+d*Math.sqrt(Math.max(0,1-m*m)),0));for(let m=0;m<f;m++){let p=-1+m/f*2,v=-1+(m+1)/f*2,b=x(p),_=x(v),N=b.clone().add(_).multiplyScalar(.5),T=_.clone().sub(b);Xt.arch.push({a:b,b:_,p:N,len:T.length(),U:h.clone()})}for(let[m,p]of[[0,7.5],[7.5,0]])e.add(gt(.7,.5,.7,U.stone,m===0?.2:7.5,g-.15,p===0?.2:7.5,.03)),e.add(gt(.5,.9,.5,U.stone,m===0?.12:7.5,g-.85,p===0?.12:7.5,.03))}rv(t,e,6.9),Xt.shelfSlots=[];for(let[c,h]of[[4.35,6],[7.8,9.4]])Ef(e,"x",0,c,h,.44,3.35,[.12,.56,1,1.44,1.88,2.32,2.76],Xt.shelfSlots);Xt.bottleSlots=[];for(let[c,h]of[[4.5,6.15],[7.65,8.9]])Ef(e,"z",0,c,h,.38,2.9,[.95,1.5,2.05,2.6],Xt.bottleSlots);e.add(Tf(8.75,1.15)),e.add(Tf(8.45,1.75,.85));{let c=Gn(gt(1.6,.08,.75,U.wood,0,.86,0,.02));for(let[h,u]of[[-.72,-.3],[.72,-.3],[-.72,.3],[.72,.3]])c.add(gt(.08,.82,.08,U.woodDark,h,.41,u));c.add(gt(1.5,.05,.65,U.woodDark,0,.2,0)),c.position.set(10.55,0,-1.35),e.add(c),Xt.worktable=c}return ov(i),Sf(e),Xt.root=t,Xt.stat=e,Xt}function ol(i,t,e,n,s,r,o){let a=e.userData.frame,l=e.userData.holes.find(y=>Math.abs(y.w-n)<.01).u,c=n/2,h=r+c,u=h+.04-(s-1.2),d=new _t(new Je(n+.5,u),U.sky);d.position.copy(sn(a,l,h+.04-u/2,Vn+.04)),Zn(d,a),i.add(d);let f=[],g=new At,x=Math.max(2,Math.round(n/.45)),m=n/x,p=r-s,v=Math.max(1,Math.round(p/.7)),b=p/v;for(let y=0;y<v;y++)for(let E=0;E<x;E++){let k=new ei,F=-c+E*m,H=s+y*b;k.moveTo(F,H),k.lineTo(F+m,H),k.lineTo(F+m,H+b),k.lineTo(F,H+b),f.push(N(k))}let _=o==="grand"?8:4;for(let y=0;y<_;y++){let E=new ei,k=y/_*Math.PI,F=(y+1)/_*Math.PI;E.moveTo(0,r);for(let H=0;H<=6;H++){let $=k+(F-k)*H/6;E.lineTo(Math.cos($)*c,r+Math.sin($)*c)}E.lineTo(0,r),f.push(N(E))}function N(y){let E=new _t(new _s(y),U.glass);return E.renderOrder=3,E.userData.pts=y.getPoints(),g.add(E),E}g.position.copy(sn(a,l,0,Vn*.5)),Zn(g,a),i.add(g);let T=new At,C=.045,P=U.iron;for(let y=1;y<x;y++)T.add(gt(C,r-s,C,P,-c+y*m,(s+r)/2,0));for(let y=1;y<=v;y++)T.add(gt(n,C,C,P,0,s+y*b,0));for(let y=1;y<_;y++){let E=y/_*Math.PI,k=gt(c,C,C,P,Math.cos(E)*c/2,r+Math.sin(E)*c/2,0);k.rotation.z=E,T.add(k)}T.add(Sn(c*.42,.026,P,0,r,0,6,32,Math.PI)),T.add(Sn(c-.03,.05,U.woodDark,0,r,0,6,40,Math.PI));for(let y of[-1,1])T.add(gt(.09,r-s,.09,U.woodDark,y*(c-.03),(s+r)/2,0));T.add(gt(n+.3,.08,Vn+.2,U.stone,0,s-.04,.05,.02));for(let y=0;y<=12;y++){let E=y/12*Math.PI,k=gt(.2,.14,.06,U.stone,Math.cos(E)*(c+.1),r+Math.sin(E)*(c+.1),Vn*.5+.02,.02);k.rotation.z=E-Math.PI/2,T.add(k)}T.position.copy(sn(a,l,0,Vn*.5)),Zn(T,a),t.add(T);let M={kind:o,f:a,u:l,w:n,v0:s,vs:r,top:h,panes:f,sky:d,g,cols:x,rows:v,center:sn(a,l,(s+h)/2,0)};return Xt.windows.push(M),M}function rv(i,t,e){let n=U.stone,s=new At;s.add(gt(1,.1,2.5,U.stoneDark,.5,.05,e,.02));for(let l of[-1,1])s.add(gt(.62,1.42,.36,n,.31,.71,e+l*.87,.03)),s.add(gt(.7,.12,.44,n,.35,.06,e+l*.87,.02));s.add(gt(.62,.3,2.1,n,.31,1.42,e,.03)),s.add(gt(.8,.12,2.5,U.stone,.4,1.63,e,.03));for(let l of[-1,1])s.add(gt(.3,.16,.16,n,.58,1.5,e+l*1,.02));s.add(gt(.48,Hn-1.69,1.8,n,.24,(Hn+1.69)/2,e,.02)),s.add(gt(.36,1.27,1.42,U.stoneDark,.17,.635,e));let r=gt(.05,1.2,1.36,U.dark,.36,.64,e);r.castShadow=!1,s.add(r);for(let l=0;l<3;l++){let c=Qt(.06,.06,.7,U.woodDark,.48+(l-1)*.06,.16+(l===1?.08:0),e+(l-1)*.12,8);c.rotation.x=Math.PI/2,c.rotation.y=(l-1)*.3,s.add(c)}s.add(gt(.05,.05,.9,U.iron,.62,.08,e));for(let l=0;l<5;l++)s.add(gt(.36,.03,.03,U.iron,.5,.05,e-.36+l*.18));t.add(s);let o=new At;o.userData.keep=!0,Xt.fire.flames=[];for(let l=0;l<7;l++){let c=new _t(new ys(I(.07,.13),I(.3,.5),8,1,!0),l<2?U.flameCore:U.flame);c.position.set(.5+I(-.06,.06),.38,e+I(-.3,.3)),c.userData.base=c.position.clone(),c.userData.ph=I(rt),o.add(c),Xt.fire.flames.push(c)}let a=new _t(new Ze(.3,.04,.7),U.ember);a.position.set(.5,.2,e),o.add(a),Xt.fire.ember=a,i.add(o),Xt.fire.group=o,Xt.fire.pos=new qr(.62,.45,e)}function Ef(i,t,e,n,s,r,o,a,l){let c=new At,h=s-n,u=U.woodDark,d=(g,x,m,p)=>(t==="x"?g.position.set(p,m,x):g.position.set(x,m,p),g),f=(g,x,m,p,v,b,_=u)=>d(t==="x"?gt(m,x,g,_,0,0,0,.006):gt(g,x,m,_,0,0,0,.006),p,v,b);c.add(f(h,o,.04,(n+s)/2,o/2,.02));for(let g of[n+.03,s-.03,(n+s)/2])c.add(f(.06,o,r,g,o/2,r/2));c.add(f(h+.12,.1,r+.08,(n+s)/2,o+.05,r/2+.02,U.woodDark));for(let g of a){c.add(f(h-.06,.035,r,(n+s)/2,g,r/2,U.wood));for(let[x,m]of[[n+.07,(n+s)/2-.04],[(n+s)/2+.04,s-.07]])l.push({axis:t,a0:x,a1:m,y:g+.018,depth:r,out:r*.5})}t==="z"&&c.add(f(h,.5,r,(n+s)/2,.25,r/2,U.woodRed)),i.add(c)}function Tf(i,t,e=1){let n=Gn($n([[0,0],[.27,0],[.31,.2],[.32,.4],[.31,.6],[.27,.8],[0,.8]].map(([s,r])=>[s*e,r*e]),U.wood,i,0,t,18));for(let s of[.12,.68])n.add(Sn(.31*e-.005,.012,U.iron,i,s*e,t,6,24));return n.children.slice(1).forEach(s=>s.rotation.x=Math.PI/2),n.add(Qt(.27*e,.27*e,.02,U.woodDark,i,.8*e,t,18)),n}function ov(i){let t=Xt.lights;t.hemi=new Ja("#d8cdf6","#6e4a3e",1.45),i.add(t.hemi),t.sun=new Po("#ffe0b4",2.9),t.sunDir=new qr(-.52,.66,-.54).normalize(),t.sun.target.position.set(5,0,5),t.sun.position.copy(t.sun.target.position).addScaledVector(t.sunDir,25),i.add(t.sun.target),t.sun.castShadow=!0,t.sun.shadow.mapSize.set(sl?1024:2048,sl?1024:2048);let e=t.sun.shadow.camera;e.left=-10.5,e.right=10.5,e.top=10.5,e.bottom=-10.5,e.near=5,e.far=50,t.sun.shadow.bias=-4e-4,t.sun.shadow.normalBias=.03,t.sun.shadow.radius=3,i.add(t.sun),t.fill=new Po("#ffcfa0",.95),t.fill.position.set(20,14,20),i.add(t.fill),t.fire=new vs("#ff8a3a",0,9,1.6),t.fire.position.copy(Xt.fire.pos).add(new qr(.35,.1,0)),i.add(t.fire),t.beam=new vs("#5ef2d6",0,3.2,1.6),i.add(t.beam),t.magic=new vs("#b9a2ff",0,7,1.5),t.magic.position.set(Jt.x,2.6,Jt.z),i.add(t.magic);let n=new Ae({colorWrite:!1,depthWrite:!1});n.side=qe;let s=new ei;Zs.forEach(([a,l],c)=>c?s.lineTo(a,-l):s.moveTo(a,-l));let r=new _s(s);r.rotateX(-Math.PI/2);let o=new _t(r,n);o.position.y=Hn-.06,o.castShadow=!0,i.add(o)}var bi=L,hl=Mn,me={list:[],byZone:{},fixed:0,total:0,insts:[],dirty:new Set,onFix:null,onTick:null},Rf=new bi(1,1,1),Cf=new ne,al=new bi,ll=new hl,cl=new bi,yb=new bi,Mi=class{constructor(t,e,n,{cast:s=!0,colors:r=!1}={}){this.m=new Va(t,e,n),this.m.count=0,this.m.castShadow=s,this.m.receiveShadow=!0,this.max=n,r&&(this.m.instanceColor=new Ws(new Float32Array(n*3).fill(1),3)),this.m.frustumCulled=!1,me.insts.push(this)}put(t,e,n=new bi(1,1,1),s){let r=this.m.count++;return this.set(r,t,e,n),s&&this.m.instanceColor&&this.m.setColorAt(r,s),r}set(t,e,n,s){Cf.compose(e,n,s),this.m.setMatrixAt(t,Cf),me.dirty.add(this)}},Ge=class{constructor(t){Object.assign(this,{zone:"hall",kind:"object",big:!1,dur:.55,p:0,held:!1,state:"broken",parts:[],reach:.8,label:"",count:1,delay:0},t);for(let e of this.parts)e.spin=e.spin??nt(.5,1.6),e.axis=e.axis||new bi(nt(-1,1),nt(-1,1),nt(-1,1)).normalize(),e.lift=e.lift??nt(.25,.7),this.apply(e,0);this.center=new bi;for(let e of this.parts)this.center.add(e.broken.p);this.center.divideScalar(this.parts.length),this.homeC=new bi;for(let e of this.parts)this.homeC.add(e.home.p);this.homeC.divideScalar(this.parts.length),me.list.push(this),(me.byZone[this.zone]||=[]).push(this),me.total+=this.count}apply(t,e){let n=1-e,s=t.home,r=t.broken,o=Ms(e),a=s.p.clone().lerp(r.p,.35);a.y=Math.max(s.p.y,r.p.y)+t.lift;let l=1-o;if(al.copy(s.p).multiplyScalar((1-l)*(1-l)).addScaledVector(a,2*l*(1-l)).addScaledVector(r.p,l*l),ll.copy(r.q).slerp(s.q,o),t.spin&&e>0&&e<1){let c=new hl().setFromAxisAngle(t.axis,Math.sin(e*Math.PI)*t.spin*Math.PI);ll.premultiply(c)}cl.copy(r.s||s.s||Rf).lerp(s.s||Rf,o),this.state==="fixed"&&this.punch>0&&cl.multiplyScalar(1+Math.sin(this.punch*Math.PI)*(this.punchK??.12)),t.inst?t.inst.set(t.i,al,ll,cl):(t.obj.position.copy(al),t.obj.quaternion.copy(ll),t.obj.scale.copy(cl)),(t.now||=new bi).copy(al)}where(){let t=this._w||=new bi;t.set(0,0,0);for(let e of this.parts)t.add(e.now);return t.divideScalar(this.parts.length)}};function If(i){let t=0,e=0;me.t=(me.t||0)+i;for(let n of me.list){if(n.state==="fixed"){if(n.baked)continue;if(n.punch>0){n.punch=Math.max(0,n.punch-i*3);for(let s of n.parts)n.apply(s,1)}continue}if(n.auto){if(n.delay>0){n.delay-=i;continue}n.held=!0}if(n.held?(e++,n.big&&(t=Math.max(t,n.p+.01)),n.state="rewinding",n.p=Math.min(1,n.p+i/n.dur*(n.auto?1.6:1))):n.p>0&&(n.state="falling",n.p=Math.max(0,n.p-i*2.4*(1+n.p)),n.p===0&&(n.state="broken",me.onDrop&&me.onDrop(n))),n.p>0||n.state!=="broken")for(let s of n.parts)n.apply(s,n.p);n.onTick&&n.onTick(n,i),n.p>=1&&(n.state="fixed",n.fixedAt=me.t,n.punch=1,me.fixed+=n.count,n.onFixed&&n.onFixed(n),me.onFix&&me.onFix(n)),n.held=!1}for(let n of me.dirty)n.m.instanceMatrix.needsUpdate=!0;return me.dirty.clear(),{biggest:t,holding:e}}function Pf(i,t=3.2){let e=(me.byZone[i]||[]).filter(n=>n.state!=="fixed");return e.sort((n,s)=>n.center.y-s.center.y),e.forEach((n,s)=>{n.auto=!0,n.delay=s/Math.max(1,e.length)*t}),e.length}var Lf=i=>{let t=me.byZone[i]||[],e=0,n=0;for(let s of t)n+=s.count,s.state==="fixed"&&(e+=s.count);return[e,n]};var En=i=>new hl().setFromAxisAngle(new bi(0,1,0),i),xe=(i,t,e)=>new hl().setFromEuler(new xn(i,t,e));function Zh(i,t=[],e=2.5,n=0){let s=new At;s.name="baked";let r=0;for(let o of me.list)if(!(o.state!=="fixed"||o.noBake||o.baked||n-(o.fixedAt??-1e9)<e)){for(let a of o.parts)a.obj&&(a.obj.updateMatrixWorld(!0),s.attach(a.obj),r++);o.baked=!0}for(let o of t)!o.shown||o.baked||o.group.userData.rings||(o.group.traverse(a=>{a.isMesh&&a.material.userData.base&&(a.material=a.material.userData.base)}),o.group.updateMatrixWorld(!0),s.attach(o.group),o.baked=!0,r++);if(!r)return 0;for(let o of i.children.filter(a=>a.name==="baked")){for(let a of[...o.children])s.add(a);i.remove(o)}return i.add(s),Re(s),s.traverse(o=>{o.geometry&&o.parent!==s&&o.geometry.dispose()}),r}var ze={x0:-2.4,z0:-2.4,cell:.1,n:148,grid:null,obst:[],locked:{library:1,alchemy:1,garden:1}};function an(i){return ze.obst.push(i),i}function av(i,t){if(!yn(i,t)||!yn(i+.24,t)||!yn(i-.24,t)||!yn(i,t+.24)||!yn(i,t-.24)||!yn(i+.24*.7,t+.24*.7)||!yn(i-.24*.7,t-.24*.7)||!yn(i+.24*.7,t-.24*.7)||!yn(i-.24*.7,t+.24*.7)||ze.locked[je(i,t)])return!0;for(let n of ze.obst){if(n.on&&!n.on())continue;let s=.16;if(n.kind==="rect"){if(i>n.x0-s&&i<n.x1+s&&t>n.z0-s&&t<n.z1+s)return!0}else if(Math.hypot(i-n.x,t-n.z)<n.r+s)return!0}return!1}function ul(){let i=ze.n;ze.grid=new Uint8Array(i*i);for(let t=0;t<i;t++)for(let e=0;e<i;e++)ze.grid[t*i+e]=av(ze.x0+(e+.5)*ze.cell,ze.z0+(t+.5)*ze.cell)?1:0}var Fo=(i,t)=>[pe(Math.floor((i-ze.x0)/ze.cell),0,ze.n-1),pe(Math.floor((t-ze.z0)/ze.cell),0,ze.n-1)],Uf=(i,t)=>[ze.x0+(i+.5)*ze.cell,ze.z0+(t+.5)*ze.cell],js=(i,t)=>i>=0&&t>=0&&i<ze.n&&t<ze.n&&!ze.grid[t*ze.n+i],Jh=(i,t)=>js(...Fo(i,t));function Oo(i,t){let[e,n]=Fo(i,t);if(js(e,n))return[i,t];for(let s=1;s<60;s++)for(let r=-s;r<=s;r++)for(let o=-s;o<=s;o++)if(Math.max(Math.abs(o),Math.abs(r))===s&&js(e+o,n+r))return Uf(e+o,n+r);return[i,t]}function Df(i,t){let e=Math.hypot(t[0]-i[0],t[1]-i[1]),n=Math.ceil(e/.05);for(let s=0;s<=n;s++){let r=s/n;if(!js(...Fo(De(i[0],t[0],r),De(i[1],t[1],r))))return!1}return!0}function Nf(i,t){t=Oo(t[0],t[1]);let e=Oo(i[0],i[1]);if(Df(e,t))return[t];let n=ze.n,s=n*n,[r,o]=Fo(...e),[a,l]=Fo(...t),c=new Float32Array(s).fill(1e9),h=new Int32Array(s).fill(-1),u=new Uint8Array(s),d=[],f=(C,P)=>{d.push([P,C]);let M=d.length-1;for(;M>0;){let y=M-1>>1;if(d[y][0]<=d[M][0])break;[d[y],d[M]]=[d[M],d[y]],M=y}},g=()=>{let C=d[0],P=d.pop();if(d.length){d[0]=P;let M=0;for(;;){let y=2*M+1,E=y+1,k=M;if(y<d.length&&d[y][0]<d[k][0]&&(k=y),E<d.length&&d[E][0]<d[k][0]&&(k=E),k===M)break;[d[k],d[M]]=[d[M],d[k]],M=k}}return C},x=o*n+r,m=l*n+a;c[x]=0,f(x,0);let p=0;for(;d.length&&p++<4e4;){let[,C]=g();if(u[C])continue;if(u[C]=1,C===m)break;let P=C%n,M=(C-P)/n;for(let y=-1;y<=1;y++)for(let E=-1;E<=1;E++){if(!E&&!y)continue;let k=P+E,F=M+y;if(!js(k,F)||E&&y&&(!js(P+E,M)||!js(P,M+y)))continue;let H=F*n+k,$=c[C]+(E&&y?1.4142:1);$<c[H]&&(c[H]=$,h[H]=C,f(H,$+Math.hypot(a-k,l-F)))}}if(h[m]<0)return[t];let v=[],b=m;for(;b>=0&&b!==x;)v.unshift(Uf(b%n,Math.floor(b/n))),b=h[b];v[v.length-1]=t;let _=[],N=e,T=0;for(;T<v.length;){let C=T;for(let P=v.length-1;P>T;P--)if(Df(N,v[P])){C=P;break}_.push(v[C]),N=v[C],T=C+1}return _}var it=L,rn=Mn,at={coins:[],shards:[],finds:[],chests:[],critters:[],lamps:[],pageRep:[],special:{},groups:{}},Ct=(i,t,e)=>({p:i.clone?i.clone():new it(...i),q:t?t.clone():new rn,s:e?e.clone():new it(1,1,1)}),kf=(i,t)=>new rn().setFromAxisAngle(i.clone().normalize(),t),lv=(i,t,e)=>new rn().setFromRotationMatrix(new ne().makeBasis(i,t,e));var Kh=(i,t=0)=>new rn().setFromEuler(new xn(Math.PI/2+t,i,0,"YXZ")),Bo=(i,t,e,n,s=()=>!0)=>{for(let r=0;r<60;r++){let o=I(i,t),a=I(e,n);if(yn(o,a)&&s(o,a))return new it(o,0,a)}return new it((i+t)/2,0,(e+n)/2)},Ff=(i,t)=>Math.hypot(i-Jt.x,t-Jt.z)<Jt.r+.2;function Of(i){gf(20261225);let t=new At;t.name="world",i.add(t),at.root=t,cv(),hv(t),dv(t),fv(t),mv(t),gv(t),yv(t),_v(t),vv(t),bv(t),Mv(t),wv(t),Sv(t),Ev(t),Tv(t),Rv(t),Cv(t),Iv(t),Lv(t),Dv(),Uv(),Nv();for(let e of me.insts)e.m.parent||t.add(e.m);return at}function cv(){U.shard=U.glass.clone(),U.shard.opacity=.55,U.shard.color.set("#e4f6ff"),U.shard.side=qe,U.shard.emissive=new $t("#203848"),U.shard.metalness=.3,U.shard.envMapIntensity=2.2,U.shard.onBeforeCompile=U.glass.onBeforeCompile,U.shard.customProgramCacheKey=U.glass.customProgramCacheKey,U.shard.userData.u=U.glass.userData.u}function hv(i){let t=Xt.arch,e=t.length,n=new Mi(new Ze(1,1,1),U.stone,e+e*3),s=new it(0,1,0),r=new it().crossVectors(t[0].U,s).normalize(),o=new Set([3,5,6,7,8,12,13,14,15,17]);t.forEach((a,l)=>{let c=a.b.clone().sub(a.a).normalize(),h=new it().crossVectors(r,c),u=lv(c,h,r),d=new it(a.len*1.03,.55,.62);l===10&&d.set(a.len*1.2,.7,.7);let f=Ct(a.p,u,d);if(!o.has(l)){n.put(f.p,f.q,f.s);return}let g=a.p.clone();g.y=0;let x=(I()<.2?-1:1)*I(.5,1.7),m=g.addScaledVector(r,x);m.x+=I(-.3,.3),m.z+=I(-.3,.3),m.y=.27;let p=[{inst:n,i:n.put(m,Kh(I(rt),I(-.25,.25)).multiply(xe(0,0,I(-.2,.2))),d),home:f,broken:Ct(m,n._lastQ||Kh(I(rt)),d),spin:I(.6,1.2),lift:I(.6,1.2)}];p[0].broken.q=uv(n,p[0].i);for(let v=0;v<3;v++){let b=m.clone().add(new it(I(-.6,.6),0,I(-.6,.6)));b.y=.05;let _=new it(I(.1,.18),I(.07,.12),I(.1,.16)),N=xe(I(rt),I(rt),I(rt));p.push({inst:n,i:n.put(b,N,_),home:Ct(a.p.clone().add(new it(I(-.1,.1),I(-.1,.1),I(-.1,.1))),N,new it(.01,.01,.01)),broken:Ct(b,N,_),spin:I(1,3),lift:I(.4,1)})}new Ge({zone:je(m.x,m.z),kind:"stone",big:!0,dur:1.5,reach:1.1,parts:p,label:"Arch stone",group:"arch"})}),at.archInst=n}function uv(i,t){let e=new ne;i.m.getMatrixAt(t,e);let n=new it,s=new rn,r=new it;return e.decompose(n,s,r),s}function dv(i){let t=Xt.cornice,e=new Mi(new Ze(1,1,1),U.stone,t.length*3);for(let n of t){let s=Zn(new cn,n.f),r=s.quaternion.clone(),o=new it(n.w-.04,.26,.36);if(I()>.42){e.put(n.p,r,o);continue}let a=n.f.U.clone(),l=n.f.W.clone().negate(),c=n.p.clone();c.y=.14,c.addScaledVector(l,I(.5,1.3)).addScaledVector(a,I(-.4,.4)),yn(c.x,c.z)||c.addScaledVector(l,.6);let h=En(I(rt)).multiply(xe(I(-.4,.4),0,I(-.5,.5))),u=[{inst:e,i:e.put(c,h,o),home:Ct(n.p,r,o),broken:Ct(c,h,o),spin:I(.5,1),lift:I(.5,.9)}];for(let d=0;d<2;d++){let f=c.clone().add(new it(I(-.5,.5),0,I(-.5,.5)));f.y=.04;let g=new it(I(.08,.14),I(.06,.1),I(.08,.12)),x=xe(I(rt),I(rt),I(rt));u.push({inst:e,i:e.put(f,x,g),home:Ct(n.p,x,new it(.01,.01,.01)),broken:Ct(f,x,g),spin:I(1,3),lift:I(.3,.8)})}new Ge({zone:je(c.x,c.z),kind:"stone",big:!0,dur:1.2,reach:.9,parts:u,label:"Wall stone",group:"cornice"})}}function fv(i){let t={grand:7,nook:3,small:2,alcove:3};for(let e of Xt.windows){e.g.updateWorldMatrix(!0,!0);let n=e.f,s=t[e.kind]||0,r=n.W.clone().negate(),o=e.panes.map((l,c)=>c).sort(()=>I()-.5).slice(0,s),a=r.clone();for(let l of o){let c=e.panes[l],h=pv(c.userData.pts);c.visible=!1;let u;if(h.length===4){let g=h[0].clone().add(h[1]).add(h[2]).add(h[3]).multiplyScalar(.25),x=h[0].distanceTo(h[2])*.12;g.x+=I(-x,x),g.y+=I(-x,x),u=I()<.5?[[h[0],h[1],h[2]],[h[2],h[3],h[0]]]:[[h[0],h[1],g,h[3]],[h[1],h[2],h[3],g]]}else u=[h];let d=[];for(let g of u){let x=new _s(new ei(g));x.applyMatrix4(e.g.matrixWorld),x.computeBoundingBox();let m=x.boundingBox.getCenter(new it);x.translate(-m.x,-m.y,-m.z);let p=new _t(x,U.shard);p.renderOrder=3,i.add(p);let v=new rn().setFromUnitVectors(a,new it(0,1,0)),b=En(I(rt)).multiply(v),_;e.kind==="grand"&&I()<.3?_=sn(n,e.u+I(-1.2,1.2),.545,-I(.12,.42)):_=sn(n,e.u+I(-e.w/2-.2,e.w/2+.2),.012,-I(.75,1.9)),d.push({obj:p,home:Ct(m,new rn),broken:Ct(_,b),spin:I(.8,2),lift:I(.3,.8)})}let f=je(d[0].broken.p.x,d[0].broken.p.z);new Ge({zone:f,kind:"glass",big:!1,dur:.9,reach:.8,parts:d,label:"Window pane",group:"pane",onFixed:g=>{for(let x of g.parts)x.obj.material=U.glass}})}}}function pv(i){let t=[];for(let e of i)t.some(n=>n.distanceTo(e)<1e-4)||t.push(e.clone());return t}function mv(i){let t=Xt.walls,e=[[t.chamfer,.9,2.9,1.3,1.7],[t.chamfer,4.9,1.4,1,1.4],[t.right,1.6,2.6,1.2,1.6],[t.right,4,1.2,.9,1.2],[t.left,.55,2.4,1,1.5],[t.left,3.1,3,1.1,1.2],[t.left,5.1,1.5,.8,1.1],[t.lBack,.6,2.9,.9,1.1],[t.rBack,2.4,3.2,.9,1],[t.rJamb,1.1,2,1,1.4],[t.lJamb,1,2.6,1,1.2]];for(let[n,s,r,o,a]of e){let l=n.userData.frame,c=new _t(new Je(1,1),U.crack);c.renderOrder=4;let h=sn(l,s,r,-.012);c.position.copy(h),Zn(c,l),c.rotateZ(I(-.5,.5)),i.add(c);let u=c.quaternion.clone(),d=je(h.x+l.W.x*-.6,h.z+l.W.z*-.6);new Ge({zone:d,kind:"crack",big:!0,dur:1.6,reach:1,parts:[{obj:c,home:Ct(h,u,new it(.02,.02,1)),broken:Ct(h,u,new it(o,a,1)),spin:0,lift:0}],label:"Crack",group:"crack",wallF:l})}}function gv(i){let t=Xt.arch[10].p.clone();t.y-=.35;let e=3.05,n=t.x,s=t.z,r=new Mi(new wn(.05,.012,6,12),U.gold,40),o=Math.round((t.y-e)/.085);for(let f=0;f<o;f++)r.put(new it(n,t.y-f*.085,s),En(f%2?Math.PI/2:0));let a=Gn(Qt(.09,.14,.1,U.gold,0,0,0,10),Sn(.15,.02,U.gold,0,-.05,0,6,20));a.children[1].rotation.x=Math.PI/2,Re(a),a.position.set(n,e-.06,s),i.add(a);let l=new yi(1,0),c=[[0,-.55,0,.26,.62],[.17,-.4,.05,.12,.3],[-.15,-.42,-.04,.11,.28],[.03,-.38,-.18,.1,.26],[-.04,-.36,.17,.1,.25],[0,-.95,0,.09,.2]],h=[],u=new it(n,e,s),d=[U.crystal,U.crystalBlue];c.forEach(([f,g,x,m,p],v)=>{let b=new _t(l,v===5?d[1]:d[0]);b.castShadow=!0,i.add(b);let _=u.clone().add(new it(f,g,x)),N=xe(0,v*.7,f?Math.sign(f)*.25:0),T=new it(m,p,m),C=v/c.length*rt+I(-.3,.3),P=I(.35,1),M=new it(n+1.2+Math.cos(C)*P,m*.7,s+1.2+Math.sin(C)*P),y=xe(I(-1.4,1.4),I(rt),Math.PI/2+I(-.4,.4));h.push({obj:b,home:Ct(_,N,T),broken:Ct(M,y,T),spin:I(.5,1.2),lift:I(1.2,2.2)})}),at.special.crystal={center:u,glowAt:new it(n,e-.6,s),parts:h,on:0},new Ge({zone:"hall",kind:"crystal",big:!0,dur:2.6,reach:1.3,parts:h,noBake:!0,label:"Hanging crystal",group:"crystal",punchK:.25,onFixed:()=>{at.special.crystal.on=1}})}function xv(){let i=new At,t=U.iron;i.add(Qt(.2,.24,.05,t,0,.025,0,16)),i.add(Qt(.035,.05,1.35,t,0,.7,0,8)),i.add(dn(.06,U.brass,0,.55,0,8,6)),i.add(gt(.62,.035,.035,t,0,1.34,0));for(let e of[-.3,0,.3])i.add(Qt(.05,.035,.05,U.brass,e,1.38+(e?0:.08),0,10)),e&&i.add(Qt(.012,.012,.1,t,e,1.33,0,4));return i.add(Qt(.012,.012,.12,t,0,1.4,0,4)),i}function yv(i){let t=Xt.walls.chamfer.userData.frame,e=t.W.clone().negate();for(let n of[-1,1]){let s=sn(t,t.len/2+n*1.95,0,-.42),r=Re(xv());Zn(r,t),r.position.copy(s),i.add(r);let o=r.quaternion.clone(),a=new it().crossVectors(new it(0,1,0),t.U.clone().multiplyScalar(n)).normalize(),l=kf(t.U.clone().multiplyScalar(-n).add(e.clone().multiplyScalar(.6)),1.47).multiply(o),c=s.clone().addScaledVector(e,.25).add(new it(0,.2,0)),h=[{obj:r,home:Ct(s,o),broken:Ct(c,l),spin:0,lift:.25}],u=[];for(let f of[-.3,0,.3]){let g=Qt(.028,.03,.22,U.wax,0,0,0,10);i.add(g);let x=s.clone().addScaledVector(t.U,-f).add(new it(0,1.51+(f?0:.08),0)),m=s.clone().addScaledVector(e,I(.6,1.4)).addScaledVector(t.U,I(-.7,.7)*n);m.y=.03,h.push({obj:g,home:Ct(x,new rn),broken:Ct(m,Kh(I(rt))),spin:I(1,2),lift:I(.5,1)}),u.push(x.clone().add(new it(0,.15,0)))}let d={flames:u,on:0,spr:[]};at.lamps.push(d),new Ge({zone:"hall",kind:"metal",big:!1,dur:1.3,reach:1.1,parts:h,label:"Candle stand",group:"candle",onFixed:()=>{d.on=1}}),an({kind:"circle",x:s.x,z:s.z,r:.2,on:()=>d.on})}}function _v(i){let t=new it(1.15,0,3.85),e=new At;for(let d=0;d<3;d++){let f=d/3*rt,g=Qt(.018,.022,1.15,U.woodDark,Math.cos(f)*.2,.55,Math.sin(f)*.2,6);g.rotation.z=Math.cos(f)*.32,g.rotation.x=-Math.sin(f)*.32,e.add(g)}e.add(Qt(.05,.05,.08,U.brass,0,1.1,0,10)),Re(e),e.position.copy(t),i.add(e);let n=Gn(Qt(.055,.075,.95,U.brass,0,0,0,14),Qt(.085,.085,.08,U.brass,0,.45,0,14),Qt(.03,.03,.18,U.iron,0,-.52,0,8),Sn(.08,.012,U.gold,0,.2,0,6,18));n.children[3].rotation.x=Math.PI/2,Re(n),i.add(n);let s=new it(-1,.45,-1).normalize(),r=new rn().setFromUnitVectors(new it(0,1,0),s),o=t.clone().add(new it(0,1.17,0)),a=new it(2.05,.08,4.15),l=xe(0,.4,Math.PI/2),c=t.clone().add(new it(.3,.18,.05)),h=kf(new it(1,0,-1),1.4),u=[{obj:e,home:Ct(t,new rn),broken:Ct(c,h),spin:0,lift:.3},{obj:n,home:Ct(o,r),broken:Ct(a,l),spin:.6,lift:.9}];at.special.telescope={pos:o},new Ge({zone:"hall",kind:"metal",big:!1,dur:1.4,reach:1.1,parts:u,label:"Telescope",group:"telescope",onFixed:()=>{at.special.telescope.fixed=1}}),an({kind:"circle",x:t.x,z:t.z,r:.3})}function vv(i){let t=new it(7.75,0,4.35),e=new At,n=Math.atan2(-1,-1)+Math.PI;e.add(gt(.5,.06,.4,U.woodDark,0,.03,0,.01)),e.add(gt(.12,1,.12,U.wood,0,.53,0,.01));let s=gt(.6,.05,.44,U.woodDark,0,1.05,0,.01);s.rotation.x=-.35,e.add(s);let r=new At;r.add(gt(.5,.03,.36,U.clothRed,0,0,0,.006));let o=gt(.23,.025,.33,U.paperPlain,-.12,.025,0,.004);o.rotation.z=.05;let a=gt(.23,.025,.33,U.paperPlain,.12,.025,0,.004);a.rotation.z=-.05,r.add(o,a),r.position.set(0,1.09,.01),r.rotation.x=-.35,e.add(r),e.position.copy(t),e.rotation.y=Math.atan2(Jt.x-t.x,Jt.z-t.z)+Math.PI,i.add(e),at.special.lectern={g:e,at:t,book:r},e.updateMatrixWorld(!0);let l=new Je(.2,.28);l.rotateX(-Math.PI/2);let c=new Mi(l,U.paper,12,{cast:!1}),h=new rn;r.getWorldQuaternion(h);for(let u=0;u<9;u++){let d=new it(u%2?.12:-.12,.045+u*.0015,I(-.01,.01));r.localToWorld(d);let f=Bo(2.2,9.5,2.2,9.6,(p,v)=>je(p,v)==="hall"&&!Ff(p,v)&&Math.hypot(p-t.x,v-t.z)>1.2);f.y=.008;let g=En(I(rt)).multiply(xe(I(-.1,.1),0,I(-.1,.1))),x=c.put(f,g),m=new Ge({zone:"hall",kind:"page",big:!1,dur:.85,reach:.7,parts:[{inst:c,i:x,home:Ct(d,h.clone().multiply(En(I(-.1,.1)))),broken:Ct(f,g),spin:I(2,3.5),lift:I(.9,1.6),axis:new it(I(-.3,.3),1,I(-.3,.3)).normalize()}],label:"Grimoire page",group:"page"});at.pageRep.push(m)}at.special.lectern.bookPos=r.getWorldPosition(new it),Re(e),an({kind:"circle",x:t.x,z:t.z,r:.3})}function bv(i){let t=Gn(gt(1.5,.07,.4,U.wood,0,.46,0,.015));for(let o of[-.62,.62])t.add(gt(.08,.44,.34,U.woodDark,o,.22,0,.01));t.add(gt(1.3,.05,.04,U.woodDark,0,.16,0));let e=new it(7,0,7.4);Re(t),i.add(t);let n=En(Math.PI/4),s=new it(7.15,.2,7.2),r=En(Math.PI/4+.35).multiply(xe(Math.PI/2-.1,0,0));new Ge({zone:"hall",kind:"wood",big:!0,dur:1.2,reach:1.1,parts:[{obj:t,home:Ct(e,n),broken:Ct(s,r),spin:0,lift:.5}],label:"Bench",group:"bench",onFixed:()=>{at.special.benchUp=1}}),an({kind:"circle",x:e.x,z:e.z,r:.55,on:()=>at.special.benchUp})}var zf=["#7a2f3a","#2f4f7a","#3f6a3a","#7a5a2a","#5a2f6a","#2a6a6a","#8a3a2a","#3a3a5a","#6a4a2a","#2a3a2a","#8a6a3a","#4a2a4a"];function Mv(i){let t=new Mi(new Ze(1,1,1),U.book,560,{colors:!0});for(let e of Xt.shelfSlots){let n=I()<.74,s=[],r=e.a0;for(;r<e.a1-.045;){let o=I(.035,.066),a=I(.2,.34),l=I(.17,.25),c=new $t(zf[Math.floor(I(zf.length))]).multiplyScalar(I(.8,1.15)),h=r+o/2,u=e.y+a/2,d=.05+l/2;r+=o+I(0,.007);let f=e.axis==="x"?new it(d,u,h):new it(h,u,d),g=e.axis==="x"?new it(l,a,o):new it(o,a,l),x=new rn;if(!n||I()<.12){t.put(f,x,g,c);continue}let m=e.axis==="x"?new it(I(.45,1.9),0,h+I(-.6,.6)):new it(h+I(-.6,.6),0,I(.45,1.6)),p=e.axis==="x"?En(I(rt)).multiply(xe(Math.PI/2,0,0)):En(I(rt)).multiply(xe(0,0,Math.PI/2));m.y=(e.axis==="x",o/2+(I()<.3?I(.03,.12):0)),s.push({inst:t,i:t.put(m,p,g,c),home:Ct(f,x,g),broken:Ct(m,p,g),spin:I(.6,1.6),lift:I(.3,.9)+u*.3})}s.length&&new Ge({zone:e.axis==="x"?"library":"alchemy",kind:"book",big:!1,dur:1+s.length*.02,reach:1,parts:s,label:"Row of books",group:"books"})}t.m.instanceColor&&(t.m.instanceColor.needsUpdate=!0)}function wv(i){let t=Gn(Qt(.38,.38,.05,U.woodRed,0,.7,0,20),Qt(.04,.05,.66,U.woodDark,0,.36,0,8),Qt(.22,.26,.04,U.woodDark,0,.02,0,14));Re(t),i.add(t);let e=new it(2.3,0,8.6),n=new it(2.6,.38,8.3),s=xe(Math.PI/2-.05,.7,0);new Ge({zone:"library",kind:"wood",big:!1,dur:1.1,reach:1,parts:[{obj:t,home:Ct(e,new rn),broken:Ct(n,s),spin:0,lift:.4}],label:"Round table",group:"table",onFixed:()=>{at.special.tableUp=1}}),an({kind:"circle",x:e.x,z:e.z,r:.4,on:()=>at.special.tableUp});let r=Gn(Qt(.05,.06,.08,U.glass,0,.04,0,10),Qt(.045,.045,.05,U.potionInk,0,.03,0,10));Re(r),i.add(r);let o=new it(2.3,.745,8.6),a=new it(2.95,.05,8.95);new Ge({zone:"library",kind:"glass",big:!1,dur:.8,reach:.7,parts:[{obj:r,home:Ct(o,new rn),broken:Ct(a,xe(Math.PI/2,0,0)),spin:1,lift:.6}],label:"Inkpot",group:"inkpot",onFixed:()=>{at.special.inkpot=1}});let l=new At;for(let m of[-.2,.2])l.add(gt(.05,2.6,.05,U.wood,m,1.3,0));for(let m=0;m<8;m++)l.add(gt(.4,.035,.035,U.woodDark,0,.25+m*.3,0));Re(l),i.add(l);let c=new it(.62,0,4.95),h=xe(0,Math.PI/2,-.22),u=new it(1.5,.04,5.9),d=En(.3).multiply(xe(-Math.PI/2,0,0));new Ge({zone:"library",kind:"wood",big:!0,dur:1.3,reach:1.2,parts:[{obj:l,home:Ct(c,h),broken:Ct(u,d),spin:0,lift:.6}],label:"Library ladder",group:"ladder"});let f=[];for(let m=0;m<3;m++){let p=Qt(.07,.07,.62,U.woodDark,0,0,0,8);i.add(p),f.push(p)}let g=Xt.fire.pos,x=f.map((m,p)=>({obj:m,home:Ct(new it(g.x+.45,.05+(p===2?.12:0),g.z+(p-.5)*.18*(p<2?1:0)),xe(Math.PI/2,0,0)),broken:Ct(new it(I(1.4,2.4),.07,g.z+I(-1.2,1.2)),xe(Math.PI/2,I(rt),0)),spin:I(.5,1),lift:I(.3,.6)}));new Ge({zone:"library",kind:"wood",big:!1,dur:1,reach:1,parts:x,label:"Firewood",group:"logs",onFixed:()=>{at.special.logs=1}})}var fn={rose:{name:"Rose potion",col:"#ff7ac8"},ink:{name:"Ink potion",col:"#6b3fc8"},leaf:{name:"Leaf potion",col:"#5fd85a"},sun:{name:"Sun potion",col:"#ffc94a"},sky:{name:"Sky potion",col:"#6aa8ff"}};function Sv(i){let t=new it(6.9,0,1.75),e=new At,n=U.iron;e.add($n([[0,.12],[.36,.14],[.52,.3],[.56,.5],[.5,.66],[.47,.7],[.5,.72],[.53,.74]],U.ironIn,0,0,0,24)),e.add(Sn(.51,.035,n,0,.73,0,8,28)),e.children[1].rotation.x=Math.PI/2;for(let d=0;d<3;d++){let f=d/3*rt+.3,g=Qt(.04,.03,.26,n,Math.cos(f)*.36,.08,Math.sin(f)*.36,6);g.rotation.z=Math.cos(f)*.25,g.rotation.x=-Math.sin(f)*.25,e.add(g)}for(let d of[-1,1]){let f=Sn(.07,.015,U.brass,d*.55,.62,0,6,12);f.rotation.y=Math.PI/2,e.add(f)}Re(e),i.add(e);{let d=new At;for(let f=0;f<9;f++){let g=f/9*rt,x=gt(.2,.12,.16,U.stoneDark,t.x+Math.cos(g)*.62,.06,t.z+Math.sin(g)*.62,.03);x.rotation.y=-g,d.add(x)}Re(d),i.add(d)}let s=new _t(new Fr(.47,28),U.brew);s.rotation.x=-Math.PI/2,i.add(s);let r=new rn,o=new it(7.55,.52,2.35),a=xe(0,.9,Math.PI/2-.1),l=[{obj:e,home:Ct(t,r),broken:Ct(o,a),spin:0,lift:.5}],c=xe(-Math.PI/2,0,0);l.push({obj:s,home:Ct(new it(t.x,.66,t.z),c,new it(1,1,1)),broken:Ct(new it(8.35,.012,2.75),c,new it(1.7,1.25,1)),spin:0,lift:.6});let h=[];for(let d=0;d<3;d++){let f=Qt(.06,.06,.55,U.woodDark,0,0,0,8);i.add(f);let g=d/3*rt;l.push({obj:f,home:Ct(new it(t.x+Math.cos(g)*.12,.07,t.z+Math.sin(g)*.12),xe(Math.PI/2,g,0)),broken:Ct(new it(t.x+I(-1.4,-.6),.06,t.z+I(.3,1.4)),xe(Math.PI/2,I(rt),0)),spin:I(.5,1),lift:I(.3,.6)})}let u=new At;for(let d=0;d<5;d++){let f=new _t(new ys(I(.05,.09),I(.22,.34),7,1,!0),d<2?U.flameCore:U.flame);f.position.set(t.x+I(-.15,.15),.2,t.z+I(-.15,.15)),f.userData.base=f.position.clone(),f.userData.ph=I(rt),u.add(f)}u.visible=!1,i.add(u),at.cauldron={home:t,g:e,brew:s,fl:u,col:new $t("#3ff0b5"),goal:new $t("#3ff0b5"),potion:null,lit:0,busy:!1,top:new it(t.x,.75,t.z)},new Ge({zone:"alchemy",kind:"metal",big:!0,dur:2,reach:1.3,parts:l,label:"Cauldron",group:"cauldron",punchK:.2,onFixed:()=>{at.cauldron.fixed=1}}),an({kind:"circle",x:t.x,z:t.z,r:.62,on:()=>at.cauldron.fixed})}function Ev(i){let t=new Pi([[0,0],[.045,0],[.05,.02],[.05,.12],[.02,.16],[.018,.2],[.024,.21],[0,.21]].map(s=>new Q(s[0],s[1])),10),e=new Mi(t,U.bottle,160,{cast:!1,colors:!0}),n=["#9ad8c8","#d0ad6a","#8fb2e6","#b7e3a0","#d8a6d6"].map(s=>new $t(s));for(let s of Xt.bottleSlots.filter(r=>r.y<1.2||r.y>2.4)){let r=[],o=s.a0+.06,a=I()<.85;for(;o<s.a1-.06;){let l=I(.8,1.25),c=new it(o,s.y,I(.1,.22)),h=new it(l,l*I(.8,1.2),l);o+=.1*l+I(.02,.05);let u=n[Math.floor(I(n.length))];if(!a||I()<.15){e.put(c,new rn,h,u);continue}let d=new it(o+I(-.5,.5),.05*l,I(.6,1.8)),f=En(I(rt)).multiply(xe(0,0,Math.PI/2));r.push({inst:e,i:e.put(d,f,h,u),home:Ct(c,new rn,h),broken:Ct(d,f,h),spin:I(.6,1.4),lift:I(.3,.8)+s.y*.3})}r.length&&new Ge({zone:"alchemy",kind:"glass",big:!1,dur:.9+r.length*.03,reach:.9,parts:r,label:"Row of bottles",group:"bottles",onFixed:l=>{at.special.bottleRows=(at.special.bottleRows||0)+1}})}}function Tv(i){let t=new At;t.add(gt(.56,.5,.5,U.wood,0,.25,0,.01));for(let u of[.06,.44])t.add(gt(.58,.06,.52,U.woodDark,0,u,0));t.add(gt(.06,.5,.52,U.woodDark,0,.25,0)),Re(t),i.add(t);let e=new it(9.9,0,3),n=new it(10.3,.26,2.6),s=xe(.15,.6,Math.PI/2);new Ge({zone:"alchemy",kind:"wood",big:!1,dur:1,reach:1,parts:[{obj:t,home:Ct(e,En(.3)),broken:Ct(n,s),spin:0,lift:.4}],label:"Crate",group:"crate",onFixed:()=>{at.special.crate=1}}),an({kind:"circle",x:e.x,z:e.z,r:.38,on:()=>at.special.crate});let r=.9,o=new it(10.55,0,-1.35),a=[],l=Gn($n([[0,0],[.08,0],[.1,.06],[.09,.1],[0,.1]],U.stone,0,0,0,12),Qt(.015,.02,.16,U.woodDark,.03,.1,0,6));l.children[1].rotation.z=.5,Re(l);let c=Gn(Qt(.06,.08,.02,U.brass,0,.01,0,10),Qt(.01,.01,.25,U.brass,0,.13,0,6),gt(.3,.01,.01,U.brass,0,.25,0),Qt(.05,.04,.015,U.brass,-.15,.19,0,10),Qt(.05,.04,.015,U.brass,.15,.19,0,10));Re(c);let h=Gn(gt(.24,.06,.18,U.clothRed,0,.03,0,.01),gt(.22,.05,.17,U.clothBlue,.01,.085,0,.01),gt(.2,.05,.16,U.clothTeal,-.01,.135,.01,.01));Re(h);for(let[u,d,f]of[[l,-.62,.2],[c,.6,0],[h,-.58,-.2]])i.add(u),a.push({obj:u,home:Ct(new it(o.x+d,r,o.z+f),En(I(-.4,.4))),broken:Ct(new it(o.x+d+I(-.6,.6),.05,o.z+I(.8,1.5)),xe(I(-1.4,1.4),I(rt),I(-1,1))),spin:I(.6,1.2),lift:I(.6,1)});new Ge({zone:"alchemy",kind:"metal",big:!1,dur:1.1,reach:1.1,parts:a,label:"Worktable tools",group:"tools"})}var Ln=.06;function Bf(i){let t=new At,e=new At,n=i==="fern"?7:5,s=i==="fern"?.34:.26;for(let o=0;o<n;o++){let a=o/n*rt+I(.4),l=I(.25,.55),c=Qt(0,.035,s*I(.8,1.2),U.leafDry,0,0,0,5);c.geometry.translate(0,s*.5,0),c.rotation.set(Math.sin(a)*l,0,-Math.cos(a)*l),c.scale.set(1,1,.45),t.add(c)}let r=0;if(i!=="fern"){let o=Qt(.01,.013,.42,U.leafDry,0,.21,0,5);t.add(o),r=.42;let a={tulip:U.flower,daisy:U.flowerWhite,sun:U.flowerGold,bell:U.flowerBlue,lav:U.lavender}[i];if(i==="tulip"||i==="bell")e.add($n([[0,0],[.05,.02],[.065,.08],[.055,.12],[.05,.1],[0,.06]],a,0,0,0,7));else if(i==="lav")for(let l=0;l<6;l++)e.add(dn(.022,a,0,l*.03,0,6,4));else{for(let l=0;l<7;l++){let c=l/7*rt,h=dn(.03,a,Math.cos(c)*.045,0,Math.sin(c)*.045,6,4);h.scale.set(1.5,.3,.8),h.rotation.y=-c,e.add(h)}e.add(dn(.025,U.flowerGold,0,.01,0,6,4))}}return Re(t),Re(e),{clump:t,head:e,top:r}}function Av(i,t,e,n="Wilted flowers"){let{clump:s,head:r,top:o}=Bf(e);i.add(s),i.add(r);let a=I(rt),l=En(a),c=[{obj:s,home:Ct(t,l),broken:Ct(t,l.clone().multiply(xe(I(1,1.35),0,I(-.3,.3))),new it(.85,.5,.85)),spin:0,lift:0}];o&&c.push({obj:r,home:Ct(t.clone().setY(t.y+o),l),broken:Ct(t.clone().setY(t.y+.05),l,new it(.01,.01,.01)),spin:0,lift:0}),new Ge({zone:"garden",kind:"leaf",big:!1,dur:.75,reach:.6,parts:c,label:n,group:"plant",onFixed:()=>{s.traverse(h=>{h.isMesh&&h.material===U.leafDry&&(h.material=U.leaf)})}})}function Rv(i){let t=["tulip","daisy","lav","sun","bell","fern"];for(let s of["x","z"]){let l=new At,c=(h,u,d,f,g,x,m)=>s==="x"?gt(h,u,d,f,g,x,m):gt(d,u,h,f,m,x,g);l.add(c(2.8,.36,.5,U.woodRed,9.4,Ln+.18,11.5,.02)),l.add(c(2.8-.08,.04,.42,U.soil,9.4,Ln+.34,11.5));for(let h of[-1,1])l.add(c(.06,.4,.54,U.woodDark,9.4+h*2.8/2,Ln+.2,11.5));Re(l),i.add(l);for(let h=0;h<6;h++){let u=8.3+h*2.1999999999999997/5+I(-.05,.05),d=11.5+I(-.08,.08);Av(i,s==="x"?new it(u,Ln+.36,d):new it(d,Ln+.36,u),t[(h+(s==="x"?0:3))%t.length])}for(let h=0;h<7;h++){let u=8.2+h*2.4/6;an(s==="x"?{kind:"circle",x:u,z:11.5,r:.26}:{kind:"circle",x:11.5,z:u,r:.26})}}let e=(s,r)=>[[0,0],[s*.7,0],[s*.92,r*.85],[s,r*.9],[s,r],[s*.9,r],[s*.84,r*.84]],n=[[7.9,11.35,.22,.36,"sun"],[11.35,7.9,.22,.36,"tulip"],[10.5,10.7,.18,.3,"bell"],[8.7,9.7,.2,.32,"fern"]];for(let[s,r,o,a,l]of n){let c=new At;c.add($n(e(o,a),U.terracotta,0,0,0,14)),c.add(Sn(o*.98,.02,U.terracotta,0,a,0,5,16)),c.children[1].rotation.x=Math.PI/2;{let p=Bf(l);p.clump.traverse(v=>{v.isMesh&&(v.material=U.leaf)}),p.clump.position.y=a*.86,p.head.position.y=a*.86+p.top,p.clump.scale.setScalar(.8),p.head.scale.setScalar(.8),c.add(p.clump),p.top&&c.add(p.head)}Re(c),i.add(c);let h=new _t(new Fr(o*.9,14),U.soil);i.add(h);let u=new it(s,Ln,r),d=I(rt),f=new it(Math.cos(d),0,Math.sin(d)),g=En(-d).multiply(xe(0,0,-Math.PI/2+.12)),x=xe(-Math.PI/2,0,0),m=[{obj:c,home:Ct(u,new rn),broken:Ct(u.clone().addScaledVector(f,.45).setY(Ln+o),g),spin:0,lift:.35},{obj:h,home:Ct(u.clone().setY(Ln+a*.86),x),broken:Ct(u.clone().addScaledVector(f,.95).setY(Ln+.006),x,new it(1.9,1.3,1)),spin:0,lift:.5}];new Ge({zone:"garden",kind:"stone",big:!1,dur:.9,reach:.8,parts:m,label:"Flower pot",group:"pot"}),an({kind:"circle",x:s,z:r,r:o+.05})}{let o=new At;o.add($n(e(.34,.56),U.terracotta,0,0,0,18)),o.add(Sn(.34*.98,.03,U.terracotta,0,.56,0,6,20)),o.children[1].rotation.x=Math.PI/2,o.add(Qt(.34*.88,.34*.88,.02,U.soil,0,.56*.85,0,16)),Re(o),i.add(o);let a=new it(11.3,Ln,11.3);at.bigPot={home:a,g:o},new Ge({zone:"garden",kind:"stone",big:!0,dur:1.5,reach:1,parts:[{obj:o,home:Ct(a,new rn),broken:Ct(new it(10.95,Ln+.56,10.9),xe(Math.PI,.4,0)),spin:0,lift:.7}],label:"Big pot",group:"bigpot"}),an({kind:"circle",x:a.x,z:a.z,r:.4})}{let s=new it(10.15,Ln,9.05);i.add($n([[0,0],[.24,0],[.22,.06],[.12,.1],[0,.1]],U.stone,s.x,s.y,s.z,14));let r=Qt(.07,.09,.6,U.stone,0,0,0,10);r.geometry.translate(0,.3,0),i.add(r);let o=$n([[0,0],[.1,0],[.3,.08],[.38,.14],[.36,.16],[.28,.1],[0,.08]],U.stone,0,0,0,20);i.add(o);let a=new _t(new Fr(.29,20),U.water);a.rotation.x=-Math.PI/2,a.position.set(s.x,s.y+.8,s.z),a.scale.setScalar(.01),a.visible=!1,i.add(a),at.birdbath={B:s,water:a},new Ge({zone:"garden",kind:"stone",big:!1,dur:1.2,reach:.9,parts:[{obj:r,home:Ct(s.clone().setY(s.y+.1),new rn),broken:Ct(new it(s.x-.55,Ln+.08,s.z+.2),xe(0,.7,Math.PI/2)),spin:0,lift:.4},{obj:o,home:Ct(s.clone().setY(s.y+.7),new rn),broken:Ct(new it(s.x+.4,Ln+.16,s.z+.55),xe(Math.PI,.3,.2)),spin:I(.5,1),lift:.8}],label:"Birdbath",group:"birdbath",onFixed:()=>{at.special.birdbath=1}}),an({kind:"circle",x:s.x,z:s.z,r:.3})}{let s=new it(8,Ln,8),r=new it(1,0,-1).normalize(),o=Math.atan2(-r.z,r.x),a=En(o),l=1.75,c=.62,h=[],u=()=>{let v=new At;v.add(gt(.08,l,.08,U.woodDark,0,l/2,0));for(let b=1;b<6;b++)v.add(gt(.02,.02,.3,U.wood,0,b*.3,0));for(let b of[-1,1])v.add(gt(.02,l-.1,.02,U.wood,0,l/2,b*.14));return Re(v),v};for(let v of[-1,1]){let b=u();i.add(b);let _=s.clone().addScaledVector(r,v*c),N=s.clone().addScaledVector(r,v*c*1.2).add(new it(.5,.05,.5));h.push({obj:b,home:Ct(_,a),broken:Ct(N,a.clone().multiply(xe(Math.PI/2-.05,0,0))),spin:0,lift:.4}),an({kind:"circle",x:_.x,z:_.z,r:.1,on:()=>at.special.trellis})}let d=new At,f=Sn(c,.04,U.woodDark,0,0,0,6,20,Math.PI);d.add(f);let g=Sn(c,.015,U.wood,0,0,.14,4,20,Math.PI);d.add(g);let x=Sn(c,.015,U.wood,0,0,-.14,4,20,Math.PI);d.add(x),Re(d),i.add(d),h.push({obj:d,home:Ct(s.clone().setY(Ln+l),a),broken:Ct(s.clone().add(new it(.9,.1,.9)),a.clone().multiply(xe(Math.PI/2,0,.4))),spin:0,lift:.8});let m=new At,p=(v,b,_,N)=>{let T=dn(.06,N,v,b,_,6,4);T.scale.set(1,.6,.5),T.rotation.set(I(rt),I(rt),0),m.add(T)};for(let v of[-1,1])for(let b=0;b<9;b++)p(v*c+I(-.05,.05),.15+b*.18,I(-.1,.1),b%3?U.leaf:U.leafDark);for(let v=0;v<12;v++){let b=v/11*Math.PI;if(p(Math.cos(b)*c,l+Math.sin(b)*c,I(-.1,.1),v%2?U.leaf:U.leafDark),v%3===1){let _=dn(.045,U.flower,Math.cos(b)*c,l+Math.sin(b)*c+.04,.08,6,4);m.add(_)}}Re(m),i.add(m),h.push({obj:m,home:Ct(s,a),broken:Ct(s.clone().add(new it(.5,0,.5)),a.clone().multiply(xe(Math.PI/2,0,0)),new it(.01,.01,.01)),spin:0,lift:.2}),new Ge({zone:"garden",kind:"wood",big:!0,dur:1.9,reach:1.1,parts:h,label:"Trellis arch",group:"trellis",onFixed:()=>{at.special.trellis=1}})}}function Cv(i){let t=new Mi(new On(.045,.045,.012,14),U.gold,140,{cast:!1});at.coinInst=t;let e=(n,s,r)=>{let o=new it(n,.007,s),a=xe(I(-.15,.15),I(rt),I(-.15,.15));at.coins.push({i:t.put(o,a),p:o,q:a,zone:r,st:"lie",t:0})};for(let n=0;n<12;n++){let s=I(rt),r=I(.1,.8);e(7.4+Math.cos(s)*r,6.8+Math.sin(s)*r,"hall")}for(let n=0;n<18;n++){let s=Bo(1,10,1,9.5,(r,o)=>je(r,o)==="hall"&&!Ff(r,o));e(s.x,s.z,"hall")}for(let n=0;n<16;n++){let s=Bo(.5,3.5,4.5,11.8,(r,o)=>je(r,o)==="library"&&r>.6);e(s.x,s.z,"library")}for(let n=0;n<14;n++){let s=Bo(4.5,11.8,-2,3.5,(r,o)=>je(r,o)==="alchemy");e(s.x,s.z,"alchemy")}for(let n=0;n<14;n++){let s=Bo(7.5,11.8,7.5,11.8,(r,o)=>je(r,o)==="garden");e(s.x,s.z,"garden")}}function Iv(i){let t=new Mi(new yi(1,0),U.crystal,60);at.shardInst=t;let e=[[2.6,2.9,"hall"],[6.3,3.3,"hall"],[9.6,5.6,"hall"],[4.4,9.9,"hall"],[1.3,6.6,"library"],[1.9,10.8,"library"],[-1.2,10.9,"library"],[6.9,1.4,"alchemy"],[10.9,-.6,"alchemy"],[9.8,2.6,"alchemy"],[8.6,10.6,"garden"],[10.9,8.4,"garden"]];for(let[n,s,r]of e){let o={zone:r,p:new it(n,0,s),parts:[],hold:0,st:"in"};for(let a=0;a<3;a++){let l=new it(n+(a?I(-.08,.08):0),0,s+(a?I(-.08,.08):0)),c=a?new it(.035,I(.08,.12),.035):new it(.05,.17,.05),h=xe(I(-.4,.4),I(rt),I(-.4,.4));l.y=c.y*.55,o.parts.push({i:t.put(l,h,c),p:l,q:h,s:c})}at.shards.push(o)}}function Pv(){let i=new At,t=new At;i.add(gt(.62,.3,.42,U.woodRed,0,.15,0,.02));for(let s of[-.27,.27])i.add(gt(.05,.31,.43,U.gold,s,.155,0,.01));i.add(gt(.08,.1,.02,U.gold,0,.26,.215));let e=gt(.62,.12,.42,U.woodRed,0,.06,.21,.03);t.add(e);for(let s of[-.27,.27])t.add(gt(.05,.13,.43,U.gold,s,.065,.21,.01));t.position.set(0,.3,-.21),i.add(t),i.userData.lid=t,t.userData.keep=!0;let n=gt(.56,.02,.36,U.dark,0,.29,0);return n.castShadow=!1,i.add(n),Re(i),Re(t),i}function Lv(i){let t=[[5.4,8.7,"hall","cloud_wool",2],[2.7,10.5,"library","cloud_wool",2],[10.2,1.5,"alchemy","sea_glass",3],[9.3,10.2,"garden","moonmint",2]];for(let[e,n,s,r,o]of t){let a=Pv();a.position.set(e,-.5,n),a.rotation.y=Math.PI/4,a.visible=!1,i.add(a);let l=new _t(new Je(1,.7),U.dark);l.rotation.x=-Math.PI/2,l.rotation.z=Math.PI/4,l.position.set(e,.002,n),l.visible=!1,i.add(l);let c=new _t(new Je(1.4,1),new Ae({map:Wt.glow,color:"#9ff7d8",transparent:!0,opacity:0,blending:bn,depthWrite:!1}));c.rotation.x=-Math.PI/2,c.rotation.z=Math.PI/4,c.position.set(e,.004,n),c.renderOrder=5,i.add(c);let h=[],u=new Je(.55,.55);u.rotateX(-Math.PI/2);for(let[f,g]of[[-.3,-.3],[.3,-.3],[-.3,.3],[.3,.3]]){let x=u.clone(),m=x.attributes.uv,p=x.attributes.position,v=Math.round((e+f-.3)/.6)*.6+.3,b=Math.round((n+g-.3)/.6)*.6+.3;for(let N=0;N<m.count;N++)m.setXY(N,(v+p.getX(N))/2.4,(b+p.getZ(N))/2.4);let _=new _t(x,U.floor);_.position.set(v,.006,b),_.receiveShadow=!0,_.castShadow=!0,i.add(_),h.push({m:_,home:_.position.clone()})}let d=h.reduce((f,g)=>f.add(g.home),new it).multiplyScalar(.25);c.position.set(d.x,.004,d.z),c.rotation.z=0,l.position.set(d.x,.002,d.z),l.rotation.z=0,l.scale.set(1.15,1.6,1),a.position.set(d.x,-.5,d.z),at.chests.push({zone:s,p:d.clone(),ch:a,pit:l,seam:c,tiles:h,item:r,n:o,hold:0,st:"closed",t:0})}}function Dv(){let i=[["cloud_wool",2,6.6,8.4,"hall"],["cloud_wool",2,8.8,4.3,"hall"],["ribbon",1,2,3.1,"hall"],["feather",2,6.2,9.6,"hall"],["twig",3,10.6,6.2,"hall"],["notes",2,4.3,3,"hall"],["twig",3,1.6,7.6,"library"],["notes",2,2.9,10.9,"library"],["cloud_wool",2,-1.2,11.3,"library"],["ribbon",1,1.4,5.3,"library"],["feather",2,3.1,5.1,"library"],["firefly_jar",1,-1.6,9.9,"library"],["moss",2,5.4,2.6,"alchemy"],["moonmint",2,11.4,-.5,"alchemy"],["leaf",2,8.1,.8,"alchemy"],["sea_glass",2,5.1,.9,"alchemy"],["p_rose",1,5.9,3.1,"alchemy"],["p_ink",1,9.6,-.4,"alchemy"],["p_leaf",1,10.9,2.2,"alchemy"],["p_sun",1,7.9,3.2,"alchemy"],["p_sky",1,11.2,1,"alchemy"],["p_rose",1,9.3,1.9,"alchemy"],["p_ink",1,6.3,.9,"alchemy"],["leaf",2,8.9,8.5,"garden"],["moss",2,10.4,11,"garden"],["moonmint",2,10,8,"garden"],["twig",2,9.6,9.6,"garden"]];for(let[t,e,n,s,r]of i)at.finds.push({id:t,n:e,p:new it(n,0,s),zone:r,st:"hid"})}function Uv(){at.critters=[{id:"dust_bunny",zone:"hall",how:"dust",at:[2.7,3.2]},{id:"star_mouse",zone:"hall",how:"telescope",at:[1.6,4.3]},{id:"button_owl",zone:"hall",how:"arch",at:[5,4.9]},{id:"ink_blob",zone:"library",how:"inkpot",at:[2.9,8.9]},{id:"candle_moth",zone:"library",how:"fire",at:[1.6,6.9]},{id:"teacup_mole",zone:"library",how:"chest",at:[2.7,10.5]},{id:"shell_snail",zone:"library",how:"dust",at:[-1,10.4]},{id:"lime_blob",zone:"alchemy",how:"cauldron",at:[7.6,2.6]},{id:"acorn_imp",zone:"alchemy",how:"crate",at:[10,3.2]},{id:"pebble_crab",zone:"alchemy",how:"dust",at:[11.2,2.9]},{id:"shiba_pup",zone:"garden",how:"pot",at:[11.3,11.3]}]}function Nv(){let i=Xt.walls.chamfer.userData.frame;for(let t=.5;t<i.len-.3;t+=.4){let e=sn(i,t,0,-.3);an({kind:"circle",x:e.x,z:e.z,r:.22})}an({kind:"rect",x0:0,x1:.95,z0:5.6,z1:8.2});for(let[t,e]of[[4.35,6],[7.8,9.4]])an({kind:"rect",x0:0,x1:.48,z0:t,z1:e});for(let[t,e]of[[4.5,6.15],[7.65,8.9]])an({kind:"rect",x0:t,x1:e,z0:0,z1:.42});an({kind:"circle",x:8.75,z:1.15,r:.34}),an({kind:"circle",x:8.45,z:1.75,r:.28}),an({kind:"rect",x0:9.75,x1:11.35,z0:-1.75,z1:-.95})}var wi=L,Es={twig:"Twig",notes:"Old notes",cloud_wool:"Cloud wool",ribbon:"Ribbon",feather:"Feather",moss:"Moss",leaf:"Leaf",moonmint:"Moonmint",sea_glass:"Sea glass",firefly_jar:"Firefly lantern",crystal:"Crystal shard",coins:"Gold coins"},Hf={twig:"Twigs! Good for building things.",notes:"Old notes... it's my handwriting. I don't remember writing this.",cloud_wool:"Cloud wool. Soft like a cat.",ribbon:"A ribbon. Who leaves a ribbon on the floor?",feather:"Feathers from the owl, I think.",moss:"Moss. It smells like rain.",leaf:"Fresh leaves.",moonmint:"Moonmint! Perfect for tea.",sea_glass:"Sea glass. It shines like a little moon.",firefly_jar:"A firefly lantern! It still glows!",crystal:"A crystal shard!"},pn={},Vf={2:{zone:"hall",name:"The Hall",opens:"library",openName:"The Library",items:["banners","cushions","orrery"],line:"The Hall is back! And look, the Library door is open now."},3:{zone:"library",name:"The Library",opens:"alchemy",openName:"The Alchemy corner",items:["rug","armchair","desk"],line:"A real reading corner. Now the alchemy corner is open!"},4:{zone:"alchemy",name:"The Alchemy corner",opens:"garden",openName:"The Garden",items:["potions","herbs","alembic"],line:"Potions, herbs and an alembic. The garden is open!"},5:{zone:"garden",name:"The Garden",opens:null,openName:"the whole Atelier",items:["heart","flowers","lanterns"],line:"The whole Atelier is back. Amasu would be so happy to see it."}};function hi(i,t){pn[i]=Object.assign({id:i,made:!1,shown:!1},t)}function Gf(i){let t=Xt.walls.chamfer.userData.frame;hi("banners",{name:"Star banners",lv:2,need:{cloud_wool:2,ribbon:1},snd:"cloth",icon:"i_ribbon",at:sn(t,t.len/2,2.6,-.2),line:"The old star banners. They were always here.",build:e=>{let n=new At;for(let s of[.68,t.len-.68]){let r=new At,o=new _t(new Je(.78,2.1,1,6),e(U.banner));o.position.y=-1.05,r.add(o),r.add(Qt(.025,.025,.95,e(U.brass),0,0,0,8)),r.children[1].rotation.z=Math.PI/2;for(let a of[-.47,.47])r.add(dn(.04,e(U.gold),a,0,0,8,6));for(let a of[-.3,0,.3])r.add(Qt(.02,.035,.16,e(U.clothGold),a,-2.17,0,6));r.position.copy(sn(t,s,3.75,-.05)),Zn(r,t),n.add(r)}return n}}),hi("cushions",{name:"Window cushions",lv:2,need:{cloud_wool:2,feather:2},snd:"cloth",icon:"i_cloud_wool",at:sn(t,t.len/2,.7,-.3),line:"Now the window seat is the best seat in the Atelier.",build:e=>{let n=new At,s=[U.clothPurple,U.clothTeal,U.clothGold,U.clothRed,U.clothPurple,U.clothTeal];for(let r=0;r<6;r++){let o=gt(.42,.13,.4,e(s[r]),0,0,0,.06);o.position.copy(sn(t,t.len/2-1.2+r*.48,.6,-.27)),Zn(o,t),o.rotateY(I(-.15,.15)),n.add(o)}for(let r=0;r<4;r++){let o=gt(.5,.4,.14,e(s[(r+2)%6]),0,0,0,.06);o.position.copy(sn(t,t.len/2-1.05+r*.7,.8,-.1)),Zn(o,t),o.rotateX(-.3),o.rotateZ(I(-.08,.08)),n.add(o)}return n}}),hi("orrery",{name:"Brass orrery",lv:2,need:{crystal:3,coins:20},snd:"metal",icon:"i_sea_glass",at:new wi(3.95,1,7),line:"It turns by itself. Amasu said it follows the real sky.",build:e=>{let n=new At;n.add(Qt(.32,.38,.12,e(U.woodDark),0,.06,0,18)),n.add(Qt(.04,.05,.8,e(U.brass),0,.5,0,8)),n.add(dn(.13,e(U.potionGold),0,1,0,16,12));let s=[];for(let[r,o,a]of[[.32,.2,U.crystalBlue],[.48,-.15,U.crystalPink],[.64,.1,U.crystal]]){let l=new At;l.position.y=1,l.rotation.x=o;let c=Sn(r,.008,e(U.brass),0,0,0,4,48);c.rotation.x=Math.PI/2,l.add(c),l.add(dn(.05,e(a),r,0,0,10,8)),l.userData.keep=!0,n.add(l),s.push(l)}return n.userData.rings=s,n.position.set(3.95,0,7),n}}),hi("rug",{name:"Star rug",lv:3,need:{cloud_wool:2,ribbon:1},snd:"cloth",icon:"i_ribbon",at:new wi(1.75,.1,6.9),line:"A warm rug in front of the fire. Pouic would love it.",build:e=>{let n=new _t(new Je(1.5,2.3),e(U.rug));return n.rotation.x=-Math.PI/2,n.position.set(1.75,.008,6.9),n.receiveShadow=!0,Gn(n)}}),hi("armchair",{name:"Reading armchair",lv:3,need:{cloud_wool:2,twig:3},snd:"wood",icon:"i_twig",at:new wi(1.5,.5,9.4),line:"My reading chair! I read Amasu\u2019s books here every night.",build:e=>{let n=new At,s=e(U.woodDark),r=e(U.clothPurple);n.add(gt(.78,.2,.72,r,0,.36,0,.05)),n.add(gt(.78,.7,.16,r,0,.78,-.3,.06));for(let o of[-1,1])n.add(gt(.14,.3,.7,r,o*.38,.56,0,.05));for(let[o,a]of[[-.33,-.3],[.33,-.3],[-.33,.3],[.33,.3]])n.add(gt(.06,.26,.06,s,o,.13,a));return n.add(gt(.6,.1,.55,e(U.clothGold),0,.5,.03,.05)),n.position.set(1.45,0,9.4),n.rotation.y=Math.atan2(2.3-1.45,8.6-9.4),n}}),hi("desk",{name:"Writing desk",lv:3,need:{twig:3,notes:2},snd:"wood",icon:"i_notes",at:new wi(-1.65,.9,10.75),line:"My notes finally have a home. Neatly. Most of the time.",build:e=>{let n=new At,s=e(U.wood),r=e(U.woodDark);n.add(gt(.62,.06,1.3,s,0,.78,0,.015));for(let[o,a]of[[-.26,-.58],[.26,-.58],[-.26,.58],[.26,.58]])n.add(gt(.06,.75,.06,r,o,.375,a));return n.add(gt(.5,.22,.4,r,0,.62,.4,.01)),n.add(gt(.02,.04,.1,e(U.brass),.26,.62,.4)),n.add(gt(.22,.01,.3,e(U.paper),.05,.815,-.2)),n.add(gt(.2,.01,.28,e(U.chart),.1,.818,.15)),n.add(Qt(.03,.035,.14,e(U.wax),-.15,.88,-.45,8)),n.add(gt(.18,.06,.26,e(U.clothRed),-.12,.84,.25,.01)),n.position.set(-1.72,0,10.75),n}}),hi("potions",{name:"Potion shelf",lv:4,need:{sea_glass:3},snd:"glass",icon:"i_sea_glass",at:new wi(6.5,1.8,.3),line:"They clink like little bells.",build:e=>{let n=new At,s=[U.potion,U.potionPink,U.potionGold,U.potionBlue,U.potionInk];for(let r of Xt.bottleSlots.filter(o=>o.y>1.2&&o.y<2.4)){let o=r.a0+.04;for(;o<r.a1-.06;){let a=I(.035,.055),l=I(.1,.2),c=e(s[Math.floor(I(s.length))]),h=$n([[0,0],[a,0],[a,l*.6],[a*.35,l*.8],[a*.3,l],[0,l]],c,o+a,r.y,I(.08,.25),10);n.add(h),n.add(Qt(a*.32,a*.32,.03,e(U.cork),o+a,r.y+l+.012,h.position.z,6)),o+=a*2+I(.01,.04)}}return n}}),hi("herbs",{name:"Drying herbs",lv:4,need:{moonmint:2,leaf:2},snd:"leaf",icon:"i_moonmint",at:new wi(10.5,2.6,-1.9),line:"Moonmint and lavender, drying for tea.",build:e=>{let n=new At,s=Qt(.02,.02,2.4,e(U.woodDark),10.5,2.95,-1.95,6);s.rotation.z=Math.PI/2,n.add(s);for(let r=0;r<7;r++){let o=9.5+r*.33,a=r%2?U.lavender:U.leaf,l=$n([[0,0],[.06,.05],[.08,.2],[.05,.35],[0,.4]],e(a),o,2.52,-1.95,8);n.add(l),n.add(Qt(.004,.004,.1,e(U.cork),o,2.9,-1.95,3))}return n}}),hi("alembic",{name:"Alembic",lv:4,need:{sea_glass:2,moss:2},snd:"glass",icon:"i_moss",at:new wi(10.55,1.2,-1.35),line:"It bubbles. It is supposed to bubble. I think.",build:e=>{let n=new At;n.add(dn(.16,e(U.glass),-.35,1.06,0,16,12)),n.add(dn(.12,e(U.potion),-.35,1.03,0,12,10)),n.add(Qt(.025,.04,.3,e(U.copper),-.35,1.3,0,8));let s=Qt(.015,.015,.6,e(U.copper),-.08,1.42,0,6);return s.rotation.z=-1.1,n.add(s),n.add($n([[0,0],[.1,0],[.1,.16],[.05,.22],[0,.22]],e(U.glass),.25,.9,0,12)),n.add(Qt(.12,.14,.04,e(U.iron),-.35,.91,0,12)),n.position.set(10.55,0,-1.35),n}}),hi("heart",{name:"Heart crystal",lv:5,need:{crystal:4,coins:40},snd:"crystal",icon:"i_sea_glass",at:new wi(Jt.x,2.05,Jt.z),line:"The heart of the Atelier. It keeps the whole place warm.",build:e=>{let n=new At,s=new _t(new yi(.3,0),e(U.crystalPink));s.scale.set(1,1.7,1),s.position.y=2.05,n.add(s);for(let o=0;o<3;o++){let a=o/3*rt,l=new _t(new yi(.1,0),e(o%2?U.crystalPink:U.crystalBlue));l.scale.set(1,1.6,1),l.position.set(Math.cos(a)*.62,1.9,Math.sin(a)*.62),n.add(l)}let r=[];for(let[o,a]of[[.62,.35],[.82,-.25],[1.02,.12]]){let l=new At;l.position.y=2.05,l.rotation.x=a;let c=Sn(o,.012,e(U.gold),0,0,0,4,56);c.rotation.x=Math.PI/2,l.add(c),l.add(dn(.035,e(U.gold),o,0,0,8,6)),l.userData.keep=!0,n.add(l),r.push(l)}return n.userData.rings=r,n.userData.main=s,n.position.set(Jt.x,0,Jt.z),n}}),hi("flowers",{name:"Flower beds",lv:5,need:{leaf:2,moonmint:2},snd:"leaf",icon:"i_leaf",at:new wi(9.4,.5,11.5),line:"Flowers everywhere! The critters are going to love it here.",build:e=>{let n=new At,s=[U.flower,U.flowerGold,U.flowerWhite,U.flowerBlue,U.lavender].map(e),r=e(U.leaf);for(let o of["x","z"])for(let a=0;a<46;a++){let l=8.1+I(2.6),c=11.5+I(-.17,.17),h=.42+I(.02,.12),[u,d]=o==="x"?[l,c]:[c,l];if(n.add(dn(I(.03,.05),s[Math.floor(I(s.length))],u,h+.06,d,6,4)),a%2){let f=dn(.05,r,u+I(-.05,.05),h,d+I(-.05,.05),5,3);f.scale.set(1,.4,1),n.add(f)}}for(let o=0;o<18;o++){let a=o/18*rt,l=I(.34,.48);n.add(dn(I(.03,.045),s[o%s.length],10.15+Math.cos(a)*l,.1,9.05+Math.sin(a)*l,6,4));let c=dn(.055,r,10.15+Math.cos(a)*l*.9,.08,9.05+Math.sin(a)*l*.9,5,3);c.scale.set(1,.4,1),n.add(c)}return n}}),hi("lanterns",{name:"Garden lanterns",lv:5,need:{firefly_jar:1,twig:2},snd:"wood",icon:"i_firefly_jar",at:new wi(9.6,1.2,9.6),line:"Fireflies in the lanterns. The garden will glow all night.",build:e=>{let n=new At,s=e(U.woodDark),r=e(U.lanternPaper),o=e(U.brass),a=[[7.55,11.7],[11.7,7.55],[9.4,11.88]];n.userData.lights=[];for(let[l,c]of a){let h=9.65-l,u=9.65-c,d=Math.hypot(h,u),f=h/d*.26,g=u/d*.26,x=l+f,m=c+g;n.add(gt(.07,1.55,.07,s,l,.06+.78,c));let p=gt(.36,.05,.05,s,l+f*.5,1.58,c+g*.5);p.rotation.y=-Math.atan2(g,f),n.add(p),n.add(Qt(.004,.004,.14,o,x,1.5,m,3));let v=dn(.13,r,x,1.34,m,12,10);v.scale.set(1,1.25,1),n.add(v),n.add(Qt(.06,.08,.03,o,x,1.5,m,8)),n.add(Qt(.07,.05,.03,o,x,1.18,m,8)),n.userData.lights.push(new wi(x,1.34,m))}return n}});for(let e in pn){let n=pn[e],s=[],r=c=>{let h=bf(c);return h!==c&&(h.userData.base=c),s.push(h),h};n.group=Re(n.build(r));for(let c of n.group.userData.rings||[])Re(c);n.group.traverse(c=>{c.isMesh&&(c.castShadow=!0,c.receiveShadow=!0)}),n.group.visible=!1,n.mats=s,i.add(n.group);let o=new xi().setFromObject(n.group);n.y0=o.min.y-.02,n.y1=o.max.y+.02;let a=n.group.clone(!0),l=Mf.clone();a.traverse(c=>{c.isMesh&&(c.material=l,c.castShadow=!1,c.receiveShadow=!1)}),a.visible=!1,n.ghost=a,n.ghostMat=l,i.add(a)}return pn}var Qe=384,jh=-2.4,Qh=-2.4,zv=14.8,Qs=zv/Qe,Se={data:new Uint8Array(Qe*Qe),tex:null,zone:new Uint8Array(Qe*Qe),floor:new Uint8Array(Qe*Qe),sum:{},total:{},dirty:!1,watchers:[]};function Wf(){let i=Se.data;i.fill(255);for(let e=0;e<Qe;e++)for(let n=0;n<Qe;n++){let s=jh+(n+.5)*Qs,r=Qh+(e+.5)*Qs,o=e*Qe+n,a=yn(s,r);Se.floor[o]=a?1:0,Se.zone[o]=Ki.indexOf(je(s,r));let l=.72+.28*Math.sin(s*1.7+Math.sin(r*.9)*2)*Math.cos(r*1.3);i[o]=a?pe(l*255,120,255):255}for(let e of Ki)Se.sum[e]=0,Se.total[e]=0;for(let e=0;e<Qe*Qe;e++)if(Se.floor[e]){let n=Ki[Se.zone[e]];Se.sum[n]+=i[e],Se.total[n]+=i[e]}let t=Se.tex=new Gs(i,Qe,Qe,Uo);t.magFilter=t.minFilter=oi,t.needsUpdate=!0,Js.uDust.value=t}var tu=(i,t)=>{let e=Math.floor((i-jh)/Qs),n=Math.floor((t-Qh)/Qs);return e<0||n<0||e>=Qe||n>=Qe?0:Se.data[n*Qe+e]/255};function Xf(i,t,e,n=.35,s=null){let r=Se.data,o=(i-jh)/Qs,a=(t-Qh)/Qs,l=e/Qs,c=0,h=Math.max(0,Math.floor(o-l)),u=Math.min(Qe-1,Math.ceil(o+l)),d=Math.max(0,Math.floor(a-l)),f=Math.min(Qe-1,Math.ceil(a+l));for(let g=d;g<=f;g++)for(let x=h;x<=u;x++){let m=Math.hypot(x-o,g-a)/l;if(m>=1)continue;let p=g*Qe+x;if(s!==null&&Se.zone[p]!==s)continue;let v=r[p];if(!v)continue;let b=(1-m*m)*n,_=Math.max(0,Math.floor(v-255*b-(v<40?40:0)));Se.floor[p]&&(Se.sum[Ki[Se.zone[p]]]-=v-_),c+=v-_,r[p]=_}return c&&(Se.dirty=!0),c/255}function qf(i){let t=Ki.indexOf(i),e=Se.data;for(let n=0;n<Qe*Qe;n++)Se.zone[n]===t&&(e[n]=0);Se.sum[i]=0,Se.dirty=!0}var Ho=i=>1-Se.sum[i]/Math.max(1,Se.total[i]);function Yf(){Se.dirty&&(Se.tex.needsUpdate=!0,Se.dirty=!1)}var Vo=L,se={},kv={gold:"#ffcf6e",teal:"#5ef2d6",white:"#ffffff",orange:"#ff8a3a",green:"#6dffbf",pink:"#ff8ad4",blue:"#8fb0ff",violet:"#b69bff",dust:"#b9aea6",ink:"#7a55c8",red:"#ff6a6a"},Go=i=>new $t(kv[i]||i),dl=class{constructor(t,e){this.max=t,this.n=0,this.p=[];let n=new Oe;this.pos=new Float32Array(t*3),this.col=new Float32Array(t*3),this.siz=new Float32Array(t),this.alp=new Float32Array(t),n.setAttribute("position",new we(this.pos,3)),n.setAttribute("color",new we(this.col,3)),n.setAttribute("size",new we(this.siz,1)),n.setAttribute("alpha",new we(this.alp,1)),this.mat=new Yn({uniforms:{uMap:{value:e?Wt.glow:Wt.puff},uScale:{value:100}},transparent:!0,depthWrite:!1,blending:e?bn:us,vertexColors:!0,vertexShader:"attribute float size; attribute float alpha; varying vec3 vC; varying float vA; uniform float uScale; void main(){ vC = color; vA = alpha; vec4 mv = modelViewMatrix * vec4(position, 1.); gl_Position = projectionMatrix * mv; gl_PointSize = size * uScale; }",fragmentShader:"uniform sampler2D uMap; varying vec3 vC; varying float vA; void main(){ vec4 t = texture2D(uMap, gl_PointCoord); gl_FragColor = vec4(vC, t.a * vA); }"}),this.pts=new Ga(n,this.mat),this.pts.frustumCulled=!1,this.pts.renderOrder=e?10:9}add(t){this.p.length>=this.max&&this.p.shift(),this.p.push(Object.assign({l:0,L:1,vx:0,vy:0,vz:0,g:0,drag:1.5,s:.1,s1:null,a:1,c:new $t("#fff")},t))}update(t){let e=this.p;for(let r=e.length-1;r>=0;r--){let o=e[r];if(o.l+=t,o.l>=o.L){e.splice(r,1);continue}let a=Math.exp(-o.drag*t);o.vx*=a,o.vy=o.vy*a-o.g*t,o.vz*=a,o.x+=o.vx*t,o.y+=o.vy*t,o.z+=o.vz*t,o.y<.01&&o.g>0&&(o.y=.01,o.vy*=-.3)}let n=Math.min(e.length,this.max);for(let r=0;r<n;r++){let o=e[r],a=o.l/o.L;this.pos[r*3]=o.x,this.pos[r*3+1]=o.y,this.pos[r*3+2]=o.z,this.col[r*3]=o.c.r,this.col[r*3+1]=o.c.g,this.col[r*3+2]=o.c.b,this.siz[r]=o.s1!=null?De(o.s,o.s1,a):o.s,this.alp[r]=o.a*(a<.15?a/.15:1-(a-.15)/.85)}let s=this.pts.geometry;s.setDrawRange(0,n);for(let r of["position","color","size","alpha"])s.attributes[r].needsUpdate=!0;this.mat.uniforms.uScale.value=mt.H*mt.dpr/zt.h}};function $f(i){se.spark=new dl(900,!0),se.dust=new dl(500,!1),i.add(se.spark.pts,se.dust.pts),se.glows=[],se.scene=i;let t=28,e=new Oe,n=new Float32Array((t+1)*2*3),s=new Float32Array((t+1)*2*2),r=[];for(let o=0;o<=t;o++)if(s.set([o/t,0,o/t,1],o*4),o<t){let a=o*2;r.push(a,a+1,a+2,a+1,a+3,a+2)}e.setAttribute("position",new we(n,3)),e.setAttribute("uv",new we(s,2)),e.setIndex(r),se.beamMat=new Yn({uniforms:{uT:{value:0},uA:{value:0},uC:{value:new $t("#5ef2d6")}},transparent:!0,depthWrite:!1,depthTest:!1,blending:bn,side:qe,vertexShader:"varying vec2 vUv; void main(){ vUv = uv; gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.); }",fragmentShader:"varying vec2 vUv; uniform float uT; uniform float uA; uniform vec3 uC; void main(){ float x = abs(vUv.y - .5) * 2.; float wob = .85 + .15 * sin(vUv.x * 40. - uT * 30.); float core = exp(-x * x * 26.) * wob; float halo = exp(-x * x * 3.) * .45; float fade = smoothstep(0., .06, vUv.x) * (.7 + .3 * smoothstep(1., .85, vUv.x)); vec3 c = uC * halo + vec3(.85, 1., .97) * core; gl_FragColor = vec4(c * uA * fade, 1.); }"}),se.beam=new _t(e,se.beamMat),se.beam.frustumCulled=!1,se.beam.renderOrder=20,se.beam.visible=!1,se.beamS=t,i.add(se.beam),se.orbs=[],se.rings=[]}function mn(i,t,e,n={}){se.spark.add(Object.assign({x:i,y:t,z:e,c:Go(n.col||"gold")},n))}function Dn(i,t,e="gold",n=1,s=.6,r=1,o=.12){for(let a=0;a<t;a++){let l=nt(rt),c=nt(.4,1.6)*n;mn(i.x,i.y,i.z,{col:e,vx:Math.cos(l)*c,vy:nt(.2,1)*s*2,vz:Math.sin(l)*c,g:.6,drag:2.2,L:nt(.6,1.2)*r,s:nt(.5,1)*o,s1:0})}}function Ui(i,t,e=1,n=1,s=.25,r="dust"){for(let o=0;o<t;o++){let a=nt(rt),l=nt(.2,1)*e;se.dust.add({x:i.x+nt(-.1,.1),y:i.y+nt(0,.1),z:i.z+nt(-.1,.1),vx:Math.cos(a)*l,vy:nt(.1,.6)*e,vz:Math.sin(a)*l,drag:2.5,L:nt(.7,1.4)*n,s:nt(.6,1.1)*s,s1:s*2.4,a:.55,c:Go(r)})}}function Qi(i="gold",t=1,e=1){let n=new xs({map:Wt.glow,color:Go(i),transparent:!0,opacity:e,blending:bn,depthWrite:!1,depthTest:!0}),s=new Vs(n);return s.scale.setScalar(t),s.renderOrder=11,se.scene.add(s),s}var Zf=[];function _n(i,t="white",e=1,n=.5,s=!0){let r=Zf.pop();return r||(r=Qi(t,e)),r.visible=!0,r.material.color.copy(Go(t)),r.material.depthTest=s,r.position.copy(i),r.userData={t:0,L:n,size:e},se.glows.push(r),r}function ui(i,t="gold",e=.3,n=2,s=1,r=.06){let o=new _t(new Or(.95,1,64),new Ae({color:Go(t),transparent:!0,blending:bn,depthWrite:!1,side:qe}));o.rotation.x=-Math.PI/2,o.position.copy(i),o.renderOrder=12,se.scene.add(o),se.rings.push({m:o,t:0,L:s,R0:e,R1:n,w:r})}function eu(i,t,{col:e="teal",dur:n=.7,arc:s=1.5,onDone:r}={}){let o=Qi(e,.9,1),a=Qi("white",.35,1);se.orbs.push({s:o,c:a,a:i.clone(),b:t.clone(),t:0,dur:n,arc:s,col:e,onDone:r})}function Jf(i,t){se.spark.update(i),se.dust.update(i);for(let e=se.glows.length-1;e>=0;e--){let n=se.glows[e],s=n.userData;s.t+=i;let r=s.t/s.L;if(r>=1){n.visible=!1,se.glows.splice(e,1),Zf.push(n);continue}n.material.opacity=(1-r)*(r<.15?r/.15:1),n.scale.setScalar(s.size*(1+r*.6))}for(let e=se.rings.length-1;e>=0;e--){let n=se.rings[e];n.t+=i;let s=n.t/n.L;if(s>=1){se.scene.remove(n.m),n.m.geometry.dispose(),se.rings.splice(e,1);continue}let r=De(n.R0,n.R1,vi(s));n.m.scale.setScalar(r),n.m.material.opacity=(1-s)*.9}for(let e=se.orbs.length-1;e>=0;e--){let n=se.orbs[e];n.t+=i;let s=pe(n.t/n.dur),r=Ms(s),o=n.a.clone().lerp(n.b,r);o.y+=Math.sin(r*Math.PI)*n.arc,n.s.position.copy(o),n.c.position.copy(o),Math.random()<.9&&mn(o.x,o.y,o.z,{col:n.col,s:nt(.08,.16),s1:0,L:nt(.3,.6),vx:nt(-.2,.2),vy:nt(-.2,.2),vz:nt(-.2,.2)}),s>=1&&(se.scene.remove(n.s,n.c),se.orbs.splice(e,1),n.onDone&&n.onDone(o))}se.beamMat.uniforms.uT.value=t}function fl(i,t,e,n=.16){if(se.beam.visible=e>.01,!se.beam.visible)return;se.beamMat.uniforms.uA.value=e;let s=se.beamS,r=se.beam.geometry.attributes.position,o=new Vo().subVectors(mt.cam.position,t).normalize(),a=i.clone().lerp(t,.5);a.y+=i.distanceTo(t)*.14;let l=performance.now()/1e3;for(let c=0;c<=s;c++){let h=c/s,u=new Vo().copy(i).multiplyScalar((1-h)*(1-h)).addScaledVector(a,2*h*(1-h)).addScaledVector(t,h*h),d=new Vo().copy(a).sub(i).multiplyScalar(2*(1-h)).addScaledVector(new Vo().subVectors(t,a),2*h).normalize(),f=new Vo().crossVectors(d,o).normalize(),g=n*(.55+.45*Math.sin(h*Math.PI))*(1+.12*Math.sin(l*31+h*9));u.addScaledVector(f,Math.sin(l*17+h*12)*.015),r.setXYZ(c*2,u.x+f.x*g,u.y+f.y*g,u.z+f.z*g),r.setXYZ(c*2+1,u.x-f.x*g,u.y-f.y*g,u.z-f.z*g)}r.needsUpdate=!0}function Kf(i,t,e=.16,n="#fff2d2"){let s=[],r=[],o=[],a=i.length;i.forEach((u,d)=>{let f=u.clone().addScaledVector(t,-u.y/t.y);s.push(u.x,u.y,u.z,f.x,f.y,f.z),r.push(0,1);let g=d*2,x=(d+1)%a*2;o.push(g,x,g+1,x,x+1,g+1)});let l=new Oe;l.setAttribute("position",new ae(s,3)),l.setAttribute("t",new ae(r,1)),l.setIndex(o);let c=new Yn({uniforms:{uA:{value:e},uC:{value:new $t(n)},uT:{value:0}},transparent:!0,depthWrite:!1,blending:bn,side:qe,vertexShader:"attribute float t; varying float vT; varying vec3 vP; void main(){ vT = t; vP = position; gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.); }",fragmentShader:"varying float vT; varying vec3 vP; uniform float uA; uniform vec3 uC; uniform float uT; void main(){ float a = pow(1. - vT, 1.4) * uA * (.85 + .15 * sin(vP.x * 3. + vP.z * 2. + uT * .6)); gl_FragColor = vec4(uC * a, 1.); }"}),h=new _t(l,c);return h.renderOrder=8,se.scene.add(h),h}var Jn=L,Tn={hat:"#6e2a78",hatDark:"#4a1a55",brimUnder:"#e8892e",gold:"#f0b442",goldDark:"#b5782a",hair:"#8c2c8e",hairDark:"#5e1a63",hairLight:"#b04aa8",robe:"#6a2470",robeDark:"#55205a",red:"#b8323a",skin:"#fde3d6",boot:"#7a4a2e",bootDark:"#4e2c1a",crystal:"#56e0a8",teal:"#3fd0b0",outline:"#2a0f26"},tr;function np(){if(tr)return tr;let i=new Uint8Array([150,150,150,255,205,205,205,255,255,255,255,255]);return tr=new Gs(i,3,1,ti),tr.minFilter=tr.magFilter=kn,tr.needsUpdate=!0,tr}function Un(i,t={}){let e=new Ro(Object.assign({color:i,gradientMap:np()},t));return t.emissive||(t.map?(e.emissive.set("#ffffff"),e.emissiveMap=t.map):e.emissive.set(i),e.emissiveIntensity=.2),e}var nu=new Ae({color:Tn.outline,side:ln});nu.onBeforeCompile=i=>{i.uniforms.uW={value:.0085},i.vertexShader=`uniform float uW;
`+i.vertexShader.replace("#include <begin_vertex>","vec3 transformed = position + normal * uW;")};function jf(i,t,e){let n=document.createElement("canvas");n.width=n.height=256;let s=n.getContext("2d");s.fillStyle=i,s.fillRect(0,0,256,256),s.strokeStyle=t,s.lineWidth=3,s.globalAlpha=.55;for(let o=0;o<4;o++)for(let a=0;a<4;a++){let l=a*64+o%2*32,c=o*64;s.beginPath(),s.arc(l,c+32,14,Math.PI*.2,Math.PI*1.8),s.stroke(),s.beginPath(),s.arc(l+9,c+32,6,0,rt),s.stroke()}s.globalAlpha=.7,s.fillStyle=e;for(let o=0;o<8;o++)for(let a=0;a<8;a++)(a+o)%2&&(s.beginPath(),s.arc(a*32+16,o*32+16,2.2,0,rt),s.fill());let r=new Xs(n);return r.wrapS=r.wrapT=Bs,r.colorSpace=tn,r}function Qf(i,t,e,n=8,s=18,r=1){let o=new So(i.map(f=>new Jn(...f))),a=o.computeFrenetFrames(s,!1),l=[],c=[],h=[],u=[];for(let f=0;f<=s;f++){let g=f/s,x=o.getPointAt(g),m=a.normals[f],p=a.binormals[f],v=De(t,e,Math.pow(g,.9))*(f===s?.2:1);for(let b=0;b<=n;b++){let _=b/n*rt,N=Math.cos(_),T=Math.sin(_)*r,C=new Jn().addScaledVector(m,N).addScaledVector(p,T).normalize();l.push(x.x+(m.x*N+p.x*T)*v,x.y+(m.y*N+p.y*T)*v,x.z+(m.z*N+p.z*T)*v),c.push(C.x,C.y,C.z),h.push(b/n,g)}}for(let f=0;f<s;f++)for(let g=0;g<n;g++){let x=f*(n+1)+g,m=x+n+1;u.push(x,x+1,m,m,x+1,m+1)}let d=new Oe;return d.setAttribute("position",new ae(l,3)),d.setAttribute("normal",new ae(c,3)),d.setAttribute("uv",new ae(h,2)),d.setIndex(u),d}function Ee(i,t,e=!0,n=!0){let s=new _t(i,t);if(s.castShadow=n,e){let r=new _t(i,nu);r.userData.outline=!0,s.add(r)}return s}var ye=(i,t,e,n)=>(i.position.set(t,e,n),i);function Fv(){let i=document.createElement("canvas");return i.width=1024,i.height=512,i}function tp(i,t="normal"){let e=i.getContext("2d"),n=i.width,s=i.height;e.fillStyle=Tn.skin,e.fillRect(0,0,n,s);let r=n*.25,o=n*.068,a=s*.55;for(let h of[-1,1]){let u=e.createRadialGradient(r+h*n*.085,s*.63,0,r+h*n*.085,s*.63,40);u.addColorStop(0,"rgba(255,120,140,.45)"),u.addColorStop(1,"rgba(255,120,140,0)"),e.fillStyle=u,e.fillRect(r+h*n*.085-40,s*.63-40,80,80)}let l=r-o;if(e.lineCap="round",e.lineJoin="round",t==="happy"||t==="blink")e.strokeStyle="#2a0f1e",e.lineWidth=9,e.beginPath(),t==="happy"?e.arc(l,a+14,26,Math.PI*1.15,Math.PI*1.85):(e.moveTo(l-28,a+6),e.quadraticCurveTo(l,a+16,l+28,a+6)),e.stroke();else{let h=t==="focus"?.72:t==="surprised"?1.12:1;e.save(),e.translate(l,a),e.scale(1.28,h*1.28),e.fillStyle="#fff",e.beginPath(),e.ellipse(0,4,27,36,0,0,rt),e.fill();let u=e.createLinearGradient(0,-34,0,38);u.addColorStop(0,"#5a0a14"),u.addColorStop(.55,"#c4202e"),u.addColorStop(1,"#ff6a5a"),e.fillStyle=u,e.beginPath(),e.ellipse(1,8,22,31,0,0,rt),e.fill(),e.fillStyle="#2a0408",e.beginPath(),e.ellipse(1,6,10,15,0,0,rt),e.fill(),e.fillStyle="#fff",e.beginPath(),e.ellipse(-8,-8,7,9,0,0,rt),e.fill(),e.beginPath(),e.arc(9,20,4,0,rt),e.fill(),e.restore(),e.strokeStyle="#2a0f1e",e.lineWidth=12,e.beginPath(),e.moveTo(l-40,a-26*h),e.quadraticCurveTo(l,a-56*h,l+38,a-32*h),e.lineTo(l+48,a-22*h),e.stroke(),e.lineWidth=3.5,e.beginPath(),e.moveTo(l-22,a+51*h),e.quadraticCurveTo(l,a+56*h,l+20,a+51*h),e.stroke()}e.strokeStyle="#2a0f1e",e.lineWidth=8,e.beginPath(),e.moveTo(r+o-30,a-20),e.quadraticCurveTo(r+o,a-40,r+o+32,a-24),e.stroke();let c=s*.705;e.strokeStyle="#7a2632",e.fillStyle="#c0485a",e.lineWidth=6,t==="happy"?(e.beginPath(),e.moveTo(r-18,c-4),e.quadraticCurveTo(r,c+24,r+18,c-4),e.closePath(),e.fill(),e.stroke()):t==="surprised"?(e.beginPath(),e.ellipse(r,c+4,9,12,0,0,rt),e.fill(),e.stroke()):t==="focus"?(e.beginPath(),e.moveTo(r-12,c+4),e.lineTo(r+12,c+2),e.stroke()):(e.beginPath(),e.moveTo(r-16,c),e.quadraticCurveTo(r,c+13,r+16,c),e.stroke())}var pl=class{constructor(){let t=this.root=new At;t.name="gogo3d";let e=jf(Tn.robe,"#c98a3a","#e0a548"),n=jf(Tn.hat,"#d99a3e","#e8b04c");e.repeat.set(2.5,2.5),n.repeat.set(2,2);let s=this.m={hat:Un("#fff",{map:n}),brimTop:Un("#fff",{map:n}),brimUnder:Un(Tn.brimUnder),gold:Un(Tn.gold),goldDark:Un(Tn.goldDark),hair:Un(Tn.hair),hairDark:Un(Tn.hairDark),robe:Un("#fff",{map:e}),robeDark:Un(Tn.robeDark),red:Un(Tn.red),skin:Un(Tn.skin),boot:Un(Tn.boot),bootDark:Un(Tn.bootDark),teal:Un(Tn.teal,{emissive:"#0f6a5a",emissiveIntensity:.6}),crystal:new Bn({color:Tn.crystal,emissive:"#1fae78",emissiveIntensity:.9,roughness:.15,metalness:.1,flatShading:!0})};this.face=Fv(),tp(this.face),this.faceTex=new Xs(this.face),this.faceTex.colorSpace=tn,s.face=Un("#fff",{map:this.faceTex});let r=this.hips=ye(new At,0,.34,0);t.add(r);let o=this.torso=ye(new At,0,.2,0);r.add(o);let a=this.head=ye(new At,0,.26,0);o.add(a),this.legs=[];for(let M of[-1,1]){let y=ye(new At,M*.062,0,0);r.add(y),y.add(ye(Ee(new On(.034,.03,.18,10),s.bootDark),0,-.09,0));let E=ye(Ee(new On(.046,.05,.17,12),s.boot),0,-.24,0);y.add(E),y.add(ye(Ee(new li(.052,12,8,0,rt,0,Math.PI/2),s.boot),0,-.33,.025)),y.children.at(-1).scale.set(1,.75,1.45),y.add(ye(Ee(new On(.056,.056,.022,14),s.bootDark,!1),0,-.33,.02)),y.children.at(-1).scale.set(1,1,1.35),y.add(ye(Ee(new wn(.047,.009,6,16),s.bootDark,!1),0,-.17,0)),y.children.at(-1).rotation.x=Math.PI/2,this.legs.push(y)}let l=Ee(new Pi([[0,.2],[.115,.2],[.15,.14],[.2,.02],[.245,-.12],[.26,-.15],[0,-.15]].reverse().map(M=>new Q(M[0],M[1])),28),s.robe);r.add(l),this.skirt=l,r.add(ye(Ee(new wn(.252,.018,6,32),s.gold,!1),0,-.135,0)),r.children.at(-1).rotation.x=Math.PI/2;let c=ye(Ee(new Ze(.1,.3,.02),s.red,!1),0,.02,.19);c.rotation.x=-.38,r.add(c);for(let M of[-1,1]){let y=ye(Ee(new Ze(.016,.32,.024),s.gold,!1),M*.055,.02,.195);y.rotation.x=-.38,r.add(y)}o.add(Ee(new Pi([[0,0],[.125,0],[.135,.06],[.125,.15],[.095,.22],[0,.23]].map(M=>new Q(M[0],M[1])),24),s.robe)),o.add(ye(Ee(new Ze(.07,.14,.02),s.red,!1),0,.1,.118)),o.add(ye(Ee(new wn(.131,.017,6,28),s.bootDark,!1),0,.012,0)),o.children.at(-1).rotation.x=Math.PI/2,o.add(ye(Ee(new Ze(.05,.04,.02),s.gold,!1),0,.012,.135));let h=Ee(new Pi([[.075,.3],[.08,.25],[.13,.2],[.205,.1],[.215,.07],[0,.07]].reverse().map(M=>new Q(M[0],M[1])),28),s.robe);o.add(h),o.add(ye(Ee(new wn(.212,.013,6,32),s.gold,!1),0,.072,0)),o.children.at(-1).rotation.x=Math.PI/2,o.add(ye(Ee(new wn(.079,.012,6,20),s.gold,!1),0,.29,0)),o.children.at(-1).rotation.x=Math.PI/2;let u=ye(Ee(new li(.026,12,8),s.teal),0,.2,.118);o.add(u),o.add(ye(Ee(new wn(.028,.007,6,16),s.gold,!1),0,.2,.118));let d=new Je(.36,.5,6,10);d.translate(0,-.25,0);let f=d.attributes.position;this.capeRest=Float32Array.from(f.array);for(let M=0;M<f.count;M++){let y=f.getX(M),E=f.getY(M);f.setZ(M,-Math.sqrt(Math.max(0,.036-y*y*.25))-.1- -E*.06),f.setX(M,y*(1+-E*.35))}this.capeRest=Float32Array.from(f.array),d.computeVertexNormals(),this.cape=ye(Ee(d,Un("#fff",{map:e,side:qe})),0,.2,-.02),o.add(this.cape),this.arms=[];for(let M of[-1,1]){let y=ye(new At,M*.15,.17,0);o.add(y),y.add(ye(Ee(new On(.045,.072,.24,12),s.robe),0,-.11,0)),y.add(ye(Ee(new wn(.068,.013,6,18),s.gold,!1),0,-.225,0)),y.children.at(-1).rotation.x=Math.PI/2;let E=ye(Ee(new li(.036,12,10),s.skin),0,-.265,0);y.add(E),y.rotation.z=M*.22,this.arms.push({arm:y,hand:E,s:M})}let g=ye(Ee(new li(.2,40,28),s.face),0,.18,0);g.rotation.y=0,a.add(g),this.skull=g,g.scale.set(1.04,.96,1);{let M=new Jn(Math.sin(.405),-Math.sin(.09),Math.cos(.405)).normalize(),y=new yi(.052,0),E=new _t(y,s.crystal);E.scale.set(.95,1.25,.42),E.position.copy(M.clone().multiplyScalar(.202)).add(new Jn(0,.18,0)),E.scale.multiplyScalar(1.15),E.lookAt(E.position.clone().add(M)),E.rotateZ(.62),E.castShadow=!0;let k=new _t(y,nu);k.scale.setScalar(1.08),E.add(k),a.add(E),this.crystal=E}let x=s.hair;this.locks=[],a.add(ye(Ee(new li(.215,28,10,0,rt,0,.7),x),0,.18,0)),a.add(ye(Ee(new li(.218,28,16,Math.PI/2+.9,rt-1.8,.3,1.9),x),0,.18,-.005)),a.children.at(-1).scale.set(1.06,1,1.04),a.children.at(-2).scale.set(1.06,1,1.04);let m=(M,y,E,k=x,F=a,H=1)=>{let $=ye(new At,...M[0]);F.add($);let X=M.map(Y=>[Y[0]-M[0][0],Y[1]-M[0][1],Y[2]-M[0][2]]),lt=Ee(Qf(X,y,E,8,16,.8),k);return $.add(lt),this.locks.push({piv:$,swing:H,ph:Math.random()*rt}),$};for(let M=0;M<9;M++){let y=(-.8+M/8*1.6)*1.15,E=Math.sin(y),k=-Math.cos(y),F=E*.16,H=k*.15-.02,$=.03+M%2*.015,X=.78+M%3*.05;m([[F,.22,H],[F*1.25,.05,H*1.3-.03],[F*1.35+$,-.2,H*1.35-.05],[F*1.3-$,-.42,H*1.3-.05],[F*1.4+$,-X+.22,H*1.3-.04]],.078,.02,M%3===1?s.hairDark:x,a,1)}for(let M of[-1,1])m([[M*.16,.2,.05],[M*.2,.05,.08],[M*.19,-.12,.1],[M*.21,-.3,.09]],.06,.015,x,a,.7),m([[M*.13,.24,.1],[M*.17,.1,.13],[M*.16,-.02,.14]],.045,.01,s.hairDark,a,.5);for(let M=0;M<7;M++){let y=-.62+M/6*1.24,E=Math.sin(y)*.15,k=Math.cos(y)*.15;m([[E*.8,.34,k*.75],[E*1.05,.3,k*1.12],[E*1.12+(M%2?.015:-.015),.22,k*1.2]],.05,.012,M%2?x:s.hairDark,a,.25)}Hv(this,a);let p=this.hat=ye(new At,0,.35,-.02);p.rotation.x=-.22,p.rotation.z=.07,a.add(p);let v=new At;p.add(v),v.add(ye(Ee(new On(.36,.37,.018,40),s.brimTop),0,0,0)),v.add(ye(Ee(new On(.37,.34,.014,40),s.brimUnder,!1),0,-.015,0)),v.add(ye(Ee(new wn(.366,.012,6,48),s.goldDark,!1),0,-.004,0)),v.children.at(-1).rotation.x=Math.PI/2;let b=this.crownTip=ye(new At,0,.005,0);p.add(b);let _=Ee(Qf([[0,0,0],[0,.12,-.01],[-.01,.25,-.04],[-.06,.36,-.08],[-.15,.4,-.1],[-.22,.34,-.08],[-.24,.27,-.05]],.2,.018,16,22),s.hat);b.add(_);{let M=new wn(.028,.012,6,14);for(let y=0;y<14;y++){let E=y/14*rt,k=new Jn(-Math.sin(E),0,Math.cos(E)),F=new Jn(Math.cos(E),0,Math.sin(E)),H=new Jn(0,1,0),$=new _t(M,s.gold);$.position.copy(F.clone().multiplyScalar(y%2?.206:.2)).setY(.045),$.quaternion.setFromRotationMatrix(y%2?new ne().makeBasis(k,H,F.clone().negate()):new ne().makeBasis(k,F,H)),$.scale.set(1.35,1,1),$.castShadow=!0,p.add($)}}let N=this.pendant=ye(new At,-.33,-.01,.1);p.add(N),N.add(ye(Ee(new wn(.022,.006,6,14),s.gold,!1),0,-.025,0));let T=ye(Ee(new yi(.032,0),s.crystal),0,-.075,0);T.scale.set(.8,1.5,.8),N.add(T),this.parts={skull:g},this.s={phase:0,speed:0,face:0,faceGoal:0,castK:0,aim:null,cheer:0,jump:0,sway:new Jn,vel:new Jn,last:new Jn,blinkT:2,mode:"normal",modeT:0,surpr:0,armUp:0};for(let M of this.arms)M.hand.userData.keep=!0;this.cape.userData.keep=!0,g.userData.keep=!0,this.crystal.userData.keep=!0,sp(t),t.traverse(M=>{M.isMesh&&(M.castShadow=!1)});let C=Ks([new On(.14,.2,.62,8).translate(0,.31,0),new li(.22,8,6).translate(0,.86,0),new ys(.3,.5,8).translate(0,1.2,0)].map(M=>M.toNonIndexed())),P=new _t(C,new Ae({colorWrite:!1,depthWrite:!1}));P.castShadow=!0,P.renderOrder=-1,t.add(P)}setFace(t){this.s.mode!==t&&(this.s.mode=t,tp(this.face,t),this.faceTex.needsUpdate=!0)}handWorld(t=1){return this.arms[t===1?0:1].hand.getWorldPosition(new Jn)}update(t,e){let n=this.s,s=this.root;s.position.set(e.x,e.y||0,e.z),e.cast?n.faceGoal=Math.atan2(e.cast.x-e.x,e.cast.z-e.z):e.moving&&Math.abs(e.dirX)+Math.abs(e.dirZ)>1e-4?n.faceGoal=Math.atan2(e.dirX,e.dirZ):e.faceCam&&(n.faceGoal=Math.PI/4);let r=n.faceGoal-n.face;r=Math.atan2(Math.sin(r),Math.cos(r)),n.face+=r*(1-Math.exp(-12*t)),s.rotation.y=n.face;let o=new Jn(e.x-n.last.x,0,e.z-n.last.z).divideScalar(Math.max(t,1e-4));n.last.set(e.x,0,e.z);let a=o.clone().sub(n.vel);n.vel.lerp(o,1-Math.exp(-10*t));let l=n.vel.clone().applyAxisAngle(new Jn(0,1,0),-n.face);n.sway.x=Be(n.sway.x,pe(-l.x*.25,-.5,.5),6,t),n.sway.z=Be(n.sway.z,pe(-l.z*.28,-.6,.5),6,t);let c=e.moving?e.speed:0;n.speed=Be(n.speed,c,10,t),n.phase+=t*(n.speed*6.2+(n.speed>.05?2:0));let h=pe(n.speed/1.6),u=performance.now()/1e3;n.castK=Be(n.castK,e.cast?1:0,10,t),n.cheer=Be(n.cheer,e.cheer?1:0,8,t),n.surpr=Be(n.surpr,e.surprised?1:0,12,t);let d=Math.sin(n.phase)*.75*h;this.legs[0].rotation.x=d,this.legs[1].rotation.x=-d;let f=Math.sin(u*2.2)*.006;n.jump=e.cheer?Math.max(0,Math.sin(u*7))*.12*n.cheer:Be(n.jump,0,10,t),this.hips.position.y=.34+Math.abs(Math.cos(n.phase))*.03*h+f+n.jump-n.surpr*.02,this.hips.rotation.y=Math.sin(n.phase)*.12*h,this.hips.rotation.z=Math.sin(n.phase)*.03*h,this.torso.rotation.x=.1*h+n.castK*-.06+n.surpr*-.12,this.torso.rotation.y=-Math.sin(n.phase)*.16*h,this.torso.scale.setScalar(1+f*1.2),this.head.rotation.x=-.08*h+Math.sin(u*1.3)*.03*(1-h)-n.cheer*.15+n.surpr*-.18,this.head.rotation.z=Math.sin(u*.9)*.04*(1-h)*(1-n.castK);let[g,x]=this.arms,m=-Math.sin(n.phase)*.6*h,p=Math.sin(n.phase)*.6*h,v=m,b=-.22-n.cheer*2.2,_=p,N=.22+n.cheer*2.2;if(n.castK>.01&&e.cast){this.torso.updateWorldMatrix(!0,!1);let C=this.torso.worldToLocal(e.cast.clone()),P=g.arm.position,M=C.sub(P).normalize(),y=new Mn().setFromUnitVectors(new Jn(0,-1,0),M),E=new xn().setFromQuaternion(y,"XZY");v=De(v,E.x,n.castK),b=De(b,E.z,n.castK),g.arm.rotation.y=De(0,E.y,n.castK),_=De(_,-.5,n.castK),N=De(N,.7,n.castK)}else g.arm.rotation.y=0;n.surpr>.01&&(_=De(_,-1.2,n.surpr),v=De(v,-1.2,n.surpr),N=De(N,.5,n.surpr),b=De(b,-.5,n.surpr)),g.arm.rotation.x=v,g.arm.rotation.z=b,x.arm.rotation.x=_,x.arm.rotation.z=N;for(let C of this.locks)C.piv.rotation.x=(-n.sway.z*.42+Math.sin(u*1.7+C.ph)*.03+Math.sin(n.phase*2)*.04*h)*C.swing+n.surpr*-.2*C.swing,C.piv.rotation.z=(n.sway.x*.4+Math.sin(u*1.3+C.ph)*.02)*C.swing;this.lockRot&&this.locks.forEach((C,P)=>this.lockRot[P].set(C.piv.rotation.x,C.piv.rotation.z)),this.crownTip.rotation.z=n.sway.x*.3+Math.sin(u*1.1)*.03,this.crownTip.rotation.x=-n.sway.z*.25+Math.sin(n.phase*2)*.04*h,this.pendant.rotation.x=-n.sway.z*1.2+Math.sin(u*2.4)*.08,this.pendant.rotation.z=n.sway.x*1.2;{let C=this.cape.geometry.attributes.position,P=this.capeRest,M=-n.sway.z*.9+.05+Math.sin(n.phase*2)*.05*h,y=n.sway.x*.5;for(let E=0;E<C.count;E++){let k=P[E*3+1],F=-k/.5;C.setZ(E,P[E*3+2]-M*F*F*.45-Math.sin(u*2+F*3)*.01*F),C.setX(E,P[E*3]+y*F*F*.15)}C.needsUpdate=!0,this.cape.geometry.computeVertexNormals()}n.blinkT-=t;let T=e.cheer?"happy":e.surprised?"surprised":e.cast?"focus":"normal";n.blinkT<0&&(T=T==="happy"?T:"blink",n.blinkT<-.12&&(n.blinkT=2+Math.random()*3)),this.setFace(T)}};function ip(i){i=i.index?i.toNonIndexed():i.clone(),i.attributes.uv||i.setAttribute("uv",new we(new Float32Array(i.attributes.position.count*2),2));for(let t of Object.keys(i.attributes))["position","normal","uv"].includes(t)||i.deleteAttribute(t);return i}function Ov(i){return location.search.includes("novc")?!1:i.isMeshToonMaterial&&!i.map&&!i.transparent&&i.emissive.equals(i.color)&&Math.abs(i.emissiveIntensity-.2)<1e-6}var Yr;function Bv(){return Yr||(Yr=new Ro({color:"#ffffff",gradientMap:np(),vertexColors:!0}),Yr.emissive.set("#000000"),Yr.onBeforeCompile=i=>{i.fragmentShader=i.fragmentShader.replace("#include <emissivemap_fragment>",`#include <emissivemap_fragment>
  totalEmissiveRadiance = vColor.rgb * .2;`)},Yr)}function sp(i){for(let e of[...i.children])sp(e);let t=new Map;for(let e of i.children){if(!e.isMesh||e.userData.keep||e.userData.outline||e.children.some(o=>!o.userData.outline))continue;let n=e.children.find(o=>o.userData.outline),s=Ov(e.material),r=(s?"VC":e.material.uuid)+(n?"o"+n.material.uuid:"")+"|"+e.renderOrder;t.has(r)||t.set(r,{m:s?Bv():e.material,vc:s,out:n&&n.material,ro:e.renderOrder,list:[]}),t.get(r).list.push(e)}for(let{m:e,vc:n,out:s,ro:r,list:o}of t.values()){if(o.length<2&&!n)continue;let a=o.map(h=>{h.updateMatrix();let u=ip(h.geometry).applyMatrix4(h.matrix);if(n){let d=u.attributes.position.count,f=new Float32Array(d*3),g=h.material.color;for(let x=0;x<d;x++)f.set([g.r,g.g,g.b],x*3);u.setAttribute("color",new we(f,3))}return u}),l=Ks(a,!1);if(!l)continue;for(let h of o)i.remove(h);let c=new _t(l,e);if(c.renderOrder=r,s){let h=new _t(l,s);h.userData.outline=!0,c.add(h)}i.add(c)}}var ep=`attribute float aLock; attribute vec3 aPiv; uniform vec2 uRot[24];
mat3 lockR(){ vec2 rr = uRot[int(aLock + .5)]; float cx = cos(rr.x), sx = sin(rr.x), cz = cos(rr.y), sz = sin(rr.y); return mat3(1., 0., 0., 0., cx, sx, 0., -sx, cx) * mat3(cz, sz, 0., -sz, cz, 0., 0., 0., 1.); }`;function Hv(i,t){let e=i.lockRot=Array.from({length:24},()=>new Q),n=new Map;i.locks.forEach((s,r)=>{let o=s.piv.children.find(h=>h.isMesh);if(!o)return;let a=ip(o.geometry);a.translate(s.piv.position.x,s.piv.position.y,s.piv.position.z);let l=a.attributes.position.count;a.setAttribute("aLock",new we(new Float32Array(l).fill(r),1));let c=new Float32Array(l*3);for(let h=0;h<l;h++)c.set([s.piv.position.x,s.piv.position.y,s.piv.position.z],h*3);a.setAttribute("aPiv",new we(c,3)),n.has(o.material)||n.set(o.material,[]),n.get(o.material).push(a),t.remove(s.piv)});for(let[s,r]of n){let o=Ks(r,!1),a=s.clone();a.onBeforeCompile=u=>{u.uniforms.uRot={value:e},u.vertexShader=ep+`
`+u.vertexShader.replace("#include <beginnormal_vertex>","mat3 LR = lockR(); vec3 objectNormal = LR * normal;").replace("#include <begin_vertex>","vec3 transformed = LR * (position - aPiv) + aPiv;")},a.customProgramCacheKey=()=>"hairlock";let l=new _t(o,a);l.frustumCulled=!1;let c=new Ae({color:Tn.outline,side:ln});c.onBeforeCompile=u=>{u.uniforms.uRot={value:e},u.vertexShader=ep+`
`+u.vertexShader.replace("#include <begin_vertex>","vec3 transformed = lockR() * (position + normal * .0085 - aPiv) + aPiv;")},c.customProgramCacheKey=()=>"hairlockout";let h=new _t(o,c);h.userData.outline=!0,h.frustumCulled=!1,l.add(h),l.userData.keep=!0,t.add(l)}}var rp=L,ru=Math.cos(Math.PI/6),Vv=new Hr,iu={};function gl(i){if(iu[i])return iu[i];let t=iu[i]=Vv.load(i);return t.colorSpace=tn,t.anisotropy=4,t}var op=i=>new Ae({map:i,transparent:!0,alphaTest:.3,side:qe,toneMapped:!1,depthWrite:!0});function ap(i,t,e){let n=new Je(i,t);n.translate(0,t/2,0);let s=new _t(n,e);return s.rotation.y=Math.PI/4,s.castShadow=!1,s}function lp(i){let t=new _t(new Je(i*2,i*1.2),U.blob);return t.rotation.x=-Math.PI/2,t.rotation.z=-Math.PI/4,t.position.y=.004,t.renderOrder=1,t}var su={idle:[8,4],walkr:[8,11],walkl:[8,11],cast:[7,9],cheer:[7,8]},ml=class{constructor(){this.root=new At,this.root.visible=!1,this.t=0,this.anim="idle",this.face=1;let t=1.42/.87;this.mats={};for(let e in su){let n=gl("img/g_"+e+".webp");n.repeat.set(1/su[e][0],1),this.mats[e]=op(n)}this.cardM=ap(t,t/ru,this.mats.idle),this.cardM.position.y=-.05*t/ru,this.root.add(this.cardM),this.root.add(lp(.36))}update(t,e){this.root.position.set(e.x,e.y||0,e.z),this.t+=t;let n="idle";if(e.cheer)n="cheer";else if(e.cast)n="cast";else if(e.moving){let c=e.dirX-e.dirZ;Math.abs(c)>.05&&(this.face=c>0?1:-1),n=this.face>0?"walkr":"walkl"}if(e.cast){let c=e.cast.x-e.x-(e.cast.z-e.z);Math.abs(c)>.05&&(this.face=c>0?1:-1)}n!==this.anim&&(this.anim=n,this.t=0);let[s,r]=su[n],o=Math.floor(this.t*r)%s,a=this.mats[n];a.map.offset.x=o/s,this.cardM.material=a;let l=(n==="cast"||n==="idle"||n==="cheer")&&this.face<0?-1:1;this.cardM.scale.x=l}handWorld(){let t=this.root.position,e=new rp(.707,0,-.707).multiplyScalar(this.face*.32);return new rp(t.x+e.x,.82,t.z+e.z)}},An={list:[],byId:{}},Si={dust_bunny:{name:"Dust bunny",h:.42,line:"A dust bunny! It was hiding in the dust all along."},star_mouse:{name:"Star mouse",h:.36,line:"A star mouse was sleeping in the telescope!"},button_owl:{name:"Button owl",h:.5,line:"An owl! It wants to live on the arch now."},ink_blob:{name:"Ink blob",h:.4,line:"The ink came alive. Hello, little blob!"},candle_moth:{name:"Candle moth",h:.4,line:"The fire brought a candle moth. It loves the warmth."},teacup_mole:{name:"Teacup mole",h:.38,line:"There was a mole in the chest! In a teacup!"},shell_snail:{name:"Shell snail",h:.34,line:"A shell snail. It is so slow, and so proud of it."},lime_blob:{name:"Lime blob",h:.42,line:"A lime blob! It smells like candy."},pebble_crab:{name:"Pebble crab",h:.32,line:"A pebble crab was under the rubble."},acorn_imp:{name:"Acorn imp",h:.42,line:"An acorn imp. It was hiding in the barrel!"},moss_puff:{name:"Moss puff",h:.38,line:"A moss puff! It grew out of the garden moss."},sun_chick:{name:"Sun chick",h:.36,line:"A sun chick came in through the window."},cloud_lamb:{name:"Cloud lamb",h:.44,line:"A cloud lamb! Soft as its name."},lantern_newt:{name:"Lantern newt",h:.3,line:"A lantern newt, glowing in the leaves."},shiba_pup:{name:"Shiba pup",h:.44,line:"A puppy! Where did you come from?"},pink_bunny:{name:"Rose bunny",h:.44,line:"The cauldron made a rose bunny!"},black_bunny:{name:"Night bunny",h:.44,line:"A night bunny came out of the cauldron!"},twig_sprite:{name:"Twig sprite",h:.46,line:"The acorn imp grew into a twig sprite!"},mint_hopper:{name:"Mint hopper",h:.42,line:"A mint hopper! The cauldron did that!"}},ou=Object.keys(Si),Wo=class{constructor(t,e,n){let s=Si[t],r=gl("img/critters/"+t+".webp");this.id=t,this.h=s.h,this.root=new At,this.mat=op(r),this.mat.color.set("#ffffff");let o={dust_bunny:1.02,star_mouse:1.13,button_owl:1.12,ink_blob:.86,candle_moth:.99,teacup_mole:1.12,shell_snail:1.25,lime_blob:.54,pebble_crab:1.35,acorn_imp:1.02,moss_puff:.93,sun_chick:.95,cloud_lamb:1.03,lantern_newt:1.3,shiba_pup:.96,pink_bunny:.75,black_bunny:.75,twig_sprite:.63,mint_hopper:.9}[t]||1;this.card=ap(s.h*o,s.h/ru,this.mat),this.root.add(this.card),this.sh=lp(s.h*.55),this.root.add(this.sh),this.x=e,this.z=n,this.y=0,this.tx=e,this.tz=n,this.hop=0,this.face=1,this.wait=nt(1,3),this.st="hid",this.root.visible=!1,this.t=0,this.happy=0,this.speed=nt(.9,1.4),An.list.push(this),An.byId[t]=this}popOut(t,e){this.st="pop",this.t=0,this.from=t.clone(),this.to=e.clone(),this.root.visible=!0}update(t,e){if(this.t+=t,this.happy=Math.max(0,this.happy-t),this.st==="hid"||this.st==="busy")return;if(this.st==="pop"){let s=pe(this.t/.8);this.x=De(this.from.x,this.to.x,s),this.z=De(this.from.z,this.to.z,s),this.y=De(this.from.y,0,s)+Math.sin(s*Math.PI)*1.1,s>=1&&(this.st="roam",this.y=0,this.wait=nt(.6,1.5),e.onLand&&e.onLand(this))}else if(this.st==="roam"){let s=this.tx-this.x,r=this.tz-this.z,o=Math.hypot(s,r);if(o>.05){let a=Math.min(o,this.speed*t);this.x+=s/o*a,this.z+=r/o*a,this.hop+=t*10,Math.abs(s-r)>.01&&(this.face=s-r>0?1:-1),this.y=Math.abs(Math.sin(this.hop))*.14}else if(this.hop=0,this.y=Be(this.y,0,20,t),this.wait-=t,this.wait<=0){this.wait=nt(1.5,4.5);let[a,l]=e.pick(this);this.tx=a,this.tz=l}}else this.st==="perch"&&(this.y=this.perchY+Math.sin(this.t*2)*.01);this.happy>0&&(this.y+=Math.abs(Math.sin(this.happy*12))*.18),this.root.position.set(this.x,this.y,this.z),this.sh.position.y=-this.y+.004,this.sh.material.opacity=.55;let n=1+(this.hop?Math.sin(this.hop*2)*.05:Math.sin(this.t*3)*.02);this.card.scale.set(this.face,n,1)}};var cp=["beam_bowl_c","beam_bowl_eb","amb_atelier","fire","birds","wind","music","sfx_found","sfx_make","sfx_spell","sfx_wake","sfx_click","sfx_tap","sfx_creak","sfx_whoosh","sfx_page1","sfx_page2","pro_sfx_page","pro_sfx_paper_grab","pro_sfx_glass","pro_sfx_glow_swell","pro_sfx_glow_tap","pro_sfx_door","pro_sfx_flap","pro_sfx_crackle_grow","pro_sfx_hiss","pro_loop_glow","kds_land","kds_cloth","kds_blow","kds_ring","kds_heal","kds_teleport","kds_roof","kds_scrape","kds_suck","kds_mat","kds_clap","kds_whip","kds_shatter","kds_ice","kds_charge_loop","c_cast","c_charge","c_dissipate","c_elem","c_ice","c_shatter"],ft={ctx:null,buf:{},raw:{},loops:{},mute:!1,last:{},async preload(i){let t=0;await Promise.all(cp.map(async e=>{try{let n=await fetch("snd/"+e+".mp3");this.raw[e]=await n.arrayBuffer()}catch{}i&&i(++t/cp.length)}))},async start(){if(this.ctx){this.ctx.resume();return}try{let i=this.ctx=new(window.AudioContext||window.webkitAudioContext);this.out=i.createGain(),this.out.gain.value=this.mute?0:.9;let t=i.createDynamicsCompressor();t.threshold.value=-14,t.ratio.value=4,this.out.connect(t),t.connect(i.destination);let e=i.sampleRate*2,n=i.createBuffer(2,e,i.sampleRate);for(let a=0;a<2;a++){let l=n.getChannelData(a);for(let c=0;c<e;c++)l[c]=(Math.random()*2-1)*Math.pow(1-c/e,3)}this.rev=i.createConvolver(),this.rev.buffer=n;let s=i.createGain();s.gain.value=.3,this.rev.connect(s),s.connect(this.out),await Promise.all(Object.entries(this.raw).map(async([a,l])=>{try{this.buf[a]=await i.decodeAudioData(l.slice(0))}catch{}}));for(let[a,l]of[["amb_atelier",.2],["fire",0],["birds",0],["wind",.16],["music",0],["kds_charge_loop",0],["pro_loop_glow",0]])this.loop(a,l);let r=a=>{let l=i.createGain();return l.gain.value=a,l};this.beamG=r(0),this.beamG.connect(this.out);let o=r(.25);this.beamG.connect(o),o.connect(this.rev),this.wobG=r(1),this.wobG.connect(this.beamG),this.bowlG={};for(let[a,l]of[["small",1],["big",0]]){let c=this.bowlG[a]=r(l);c.connect(this.wobG);let h=this.buf[a==="big"?"beam_bowl_c":"beam_bowl_eb"];if(h){let u=i.createBufferSource();u.buffer=h,u.loop=!0,u.connect(c),u.start()}}}catch(i){console.warn(i),this.ctx=null}},loop(i,t){let e=this.buf[i];if(!e)return;let n=this.ctx.createBufferSource(),s=this.ctx.createGain();n.buffer=e,n.loop=!0,s.gain.value=t,n.connect(s),s.connect(this.out),n.start(),this.loops[i]=s},vol(i,t,e=1){let n=this.loops[i];n&&this.ctx&&n.gain.setTargetAtTime(t,this.ctx.currentTime,e)},play(i,t=.6,e=1,n=0,s=.04){let r=this.buf[i];if(!this.ctx||!r)return;let o=this.ctx.currentTime;if(s&&this.last[i]&&o+n-this.last[i]<s)return;this.last[i]=o+n;let a=this.ctx.createBufferSource(),l=this.ctx.createGain();a.buffer=r,a.playbackRate.value=e,l.gain.value=t,a.connect(l),l.connect(this.out);let c=this.ctx.createGain();c.gain.value=.25,l.connect(c),c.connect(this.rev),a.start(o+n)},beam(i){!this.ctx||!this.beamG||this.beamG.gain.setTargetAtTime(i*.55,this.ctx.currentTime,i?.12:.25)},bowl(i){if(!this.ctx||!this.bowlG)return;let t=this.ctx.currentTime;this.bowlG.big.gain.setTargetAtTime(i?1:0,t,.13),this.bowlG.small.gain.setTargetAtTime(i?0:1,t,.13)},wob(i){this.wobG&&this.wobG.gain.setTargetAtTime(pe(i,0,1.4),this.ctx.currentTime,.012)},setMute(i){this.mute=i,this.out&&this.out.gain.setTargetAtTime(i?0:.9,this.ctx.currentTime,.05)},home(i,t){let e=.9+Math.random()*.2;i==="stone"?(this.play("kds_land",.5,.75*e),this.play("kds_roof",.22,1.1*e,0,.2)):i==="glass"?this.play("pro_sfx_glass",.4,1.1*e):i==="book"?(this.play("sfx_page2",.32,1.2*e),this.play("kds_land",.18,1.5*e)):i==="page"?this.play("sfx_page1",.3,1.1*e):i==="crack"?this.play("c_ice",.25,1.3*e):i==="wood"?(this.play("kds_land",.4,1*e),this.play("sfx_creak",.2,1.1*e)):i==="metal"?(this.play("kds_ring",.25,1.2*e),this.play("kds_land",.3,1.2*e)):i==="crystal"?(this.play("c_elem",.35,1),this.play("kds_heal",.3,1)):i==="cloth"?this.play("kds_cloth",.4,e):i==="leaf"?this.play("pro_sfx_crackle_grow",.35,e):this.play("kds_mat",.35,e)}};function $r(i){try{window.GogoHaptic?window.GogoHaptic.buzz(String(i)):navigator.vibrate&&navigator.vibrate(i)}catch{}}var Dt=L,Gv=new URLSearchParams(location.search),Wv=Gv.has("test"),q={lv:1,coins:0,bag:{},potions:{},variants:{},recipes:{},seen:{},critters:{},chests:0,made:{},open:{hall:1,library:0,alchemy:0,garden:0},zone:{hall:{wave:0,auto:0,done:0},library:{wave:0,auto:0,done:0},alchemy:{wave:0,auto:0,done:0},garden:{wave:0,auto:0,done:0}},tut:"start",drawn:!0,mute:!1},A={t:0,busy:!1,cine:!1,finger:null,mode:null,lock:new Set,bigOn:!1,urg:0,wobPh:0,lastHit:null,beamA:0,idleT:5,lines:[],sayT:0,fps:[],q:1};window.G=A;window.ST=q;var au=3,hp=1.9,Zr,Xo,wt;async function mp(){_f(),vf(),xf(Ft("cv")),Af(mt.scene),Of(mt.scene),Gf(mt.scene),Wf(),$f(mt.scene);for(let i of["library","alchemy","garden"])ze.locked[i]=1;ul(),Js.uLock.value.set(0,1,1,1),Zr=new pl,mt.scene.add(Zr.root),Xo=new ml,mt.scene.add(Xo.root),wt={x:Jt.x,z:Jt.z,path:[],speed:1.7,v:0,dirX:0,dirZ:1,moving:!1,cheer:0,surprised:0,onArrive:null,y:0,hidden:!0};for(let i of at.critters){let t=new Wo(i.id,i.at[0],i.at[1]);t.spot=i,mt.scene.add(t.root)}if(Xv(),qv(),Yv(),zt.x=Jt.x,zt.z=Jt.z,zt.y=.7,zt.h=5.2,Wv){window.__step=(i=1,t=1/30)=>{for(let e=0;e<i;e++)du(t);return xl(),lu()},window.__tick=(i=1,t=1/30)=>{for(let e=0;e<i;e++)du(t);return lu()},window.__render=()=>(xl(),lu()),window.__skip=()=>{A.busy=!1,wt.hidden=!1,Ft("title").hidden=!0,Ft("hud").hidden=!1,q.tut="dust",ii()},window.__aim=(i,t,e=0)=>{Yh(0);let[n,s]=ws(new Dt(i,e,t));return A.finger={x:n,y:s,id:1,t0:-1e6,moved:99},A.mode="beam",[n,s]},window.__lift=()=>hu(),window.__cam=(i,t,e)=>{zt.x=i,zt.z=t,e&&(zt.h=e),A.userT=1e9},window.__gogo=(i,t)=>{wt.x=i,wt.z=t,wt.path=[]},window.__ST=q,window.__REP=me,window.__WD=at,window.__CAMO=zt,window.__CRIT=An,window.__G=A,window.__open=i=>Sp(i),window.__lvup=()=>wp(),window.__make=i=>Mp(pn[i]),window.__cheat=i=>{for(let t of me.list)t.zone===i&&t.state!=="fixed"&&(t.auto=!0,t.delay=0);qf(i)},window.__snap=()=>(xl(),mt.renderer.domElement.toDataURL("image/jpeg",.85)),window.__scene=mt.scene,window.__GOGO=wt,window.__MAT=U,window.__E=mt,window.__ready=!0;return}requestAnimationFrame(gp)}function lu(){let i=mt.renderer.info.render;return{calls:i.calls,tris:i.triangles,lv:q.lv,coins:q.coins,fixed:me.fixed,total:me.total,hall:Ho("hall"),crit:Object.keys(q.critters).length,chests:q.chests,bag:q.bag,tut:q.tut}}var up=0;function gp(i){requestAnimationFrame(gp);let t=Math.min(.05,(i-(up||i))/1e3);if(up=i,du(t),xl(),A.fps.push(t),A.fps.length>90){let e=A.fps.reduce((n,s)=>n+s)/A.fps.length;A.fps.length=0,e>1/40&&mt.q>.6?(mt.q=Math.max(.6,mt.q-.15),No()):e>1/40&&!mt.tier?mt.tier=1:e<1/57&&mt.tier?mt.tier=0:e<1/57&&mt.q<1&&(mt.q=Math.min(1,mt.q+.1),No())}}function xl(){Yh(0);let i=mt.renderer.shadowMap;mt.tier?(i.autoUpdate=!1,(A.fn=(A.fn||0)+1)%2===0&&(i.needsUpdate=!0)):i.autoUpdate=!0,mt.renderer.render(mt.scene,mt.cam)}function Xv(){let i=Xt.lights.sunDir,t=Xt.windows.find(a=>a.kind==="grand");if(!t)return;let e=t.f,n=[],s=t.w/2-.05;for(let a=0;a<=10;a++){let l=a/10*Math.PI;n.push(o(e,t.u+Math.cos(l)*s,t.vs+Math.sin(l)*s))}n.push(o(e,t.u-s,t.v0),o(e,t.u+s,t.v0));let r=[n[0],...n.slice(1,11),n[12],n[11]];A.shaft=Kf(r.reverse(),i.clone().negate().multiplyScalar(-1),.13);function o(a,l,c){return a.A.clone().addScaledVector(a.U,l).add(new Dt(0,c,0)).addScaledVector(a.W,-.05)}}function qv(){for(let i of at.lamps)i.spr=i.flames.map(t=>{let e=Qi("orange",.01,.9);return e.position.copy(t),e})}var Ni=new Map,er=null;function Yv(){let i=Ft("cv");i.addEventListener("pointerdown",e=>{if(i.setPointerCapture(e.pointerId),Ni.set(e.pointerId,{x:e.clientX,y:e.clientY,x0:e.clientX,y0:e.clientY,t0:performance.now()}),ft.start(),Ni.size===2){hu(!0);let[n,s]=[...Ni.values()];er={d:Math.hypot(n.x-s.x,n.y-s.y),h:zt.h,mx:(n.x+s.x)/2,my:(n.y+s.y)/2},A.mode="pinch"}else Ni.size===1&&(A.finger={x:e.clientX,y:e.clientY,id:e.pointerId,t0:performance.now(),moved:0},A.mode="pending")}),i.addEventListener("pointermove",e=>{let n=Ni.get(e.pointerId);if(!n)return;let s=e.clientX-n.x,r=e.clientY-n.y;if(n.x=e.clientX,n.y=e.clientY,A.mode==="pinch"&&Ni.size>=2){let[a,l]=[...Ni.values()],c=Math.hypot(a.x-l.x,a.y-l.y),h=(a.x+l.x)/2,u=(a.y+l.y)/2;zt.h=pe(er.h*er.d/Math.max(20,c),2.6,11),dp(h-er.mx,u-er.my),er.mx=h,er.my=u;return}let o=A.finger;if(!(!o||o.id!==e.pointerId)){if(o.x=e.clientX,o.y=e.clientY,o.moved+=Math.hypot(s,r),A.mode==="pending"){let a=performance.now()-o.t0,l=Math.hypot(o.x-n.x0,o.y-n.y0);l>26&&a<160?A.mode="pan":l>10&&(A.mode="beam")}A.mode==="pan"&&dp(s,r)}});let t=e=>{let n=Ni.get(e.pointerId);if(Ni.delete(e.pointerId),A.mode==="pinch"){Ni.size===0&&(A.mode=null);return}let s=A.finger;if(!s||s.id!==e.pointerId)return;let r=performance.now()-s.t0;A.mode==="pending"&&r<260&&s.moved<14&&Jv(s.x,s.y),hu()};i.addEventListener("pointerup",t),i.addEventListener("pointercancel",t),i.addEventListener("wheel",e=>{e.preventDefault(),zt.h=pe(zt.h*Math.exp(e.deltaY*.0012),2.6,11),A.userT=3},{passive:!1}),addEventListener("keydown",e=>{e.key==="d"&&(q.zone.hall.dbg=1)}),C1()}function hu(i){(A.mode==="beam"||A.mode==="pending")&&A.lock.clear(),A.finger=null,i||(A.mode=null)}function dp(i,t){let e=yf();zt.x-=(i*.7071+t*.7071*2)*e,zt.z-=(-i*.7071+t*.7071*2)*e,A.userT=3.5,xp()}function xp(){zt.x=pe(zt.x,-1.5,11.5),zt.z=pe(zt.z,-1.5,11.5);let i=zt.x+zt.z;if(i<4.5){let t=(4.5-i)/2;zt.x+=t,zt.z+=t}}var Ei=new Lo;function $v(i,t){$h(i,t,Ei);let e=Ei.intersectObjects(Xt.aim,!0)[0];if(e)return e.point;let n=-Ei.ray.origin.y/Ei.ray.direction.y;return Ei.ray.origin.clone().addScaledVector(Ei.ray.direction,n)}function Zv(i,t){$h(i,t,Ei);let e=-Ei.ray.origin.y/Ei.ray.direction.y;return Ei.ray.origin.clone().addScaledVector(Ei.ray.direction,e)}function Jv(i,t){if(A.busy)return;for(let s of An.list){if(s.st==="hid"||!s.root.visible)continue;let[r,o]=ws(new Dt(s.x,s.y+s.h*.5,s.z));if(Math.hypot(i-r,t-o)<46){if(mu()&&at.cauldron.potion&&!at.cauldron.busy&&s.st==="roam"){gu(s),Te(`In you go, ${Si[s.id].name.toLowerCase()}!`,1.8,"cheeky");return}s.happy=.6,s.follow=45,ft.play("pro_sfx_glow_tap",.4,1.5+Math.random()*.3),mn(s.x,s.y+s.h,s.z,{col:"pink",s:.2,s1:0,L:.7,vy:.6}),Te(Jr(["It wants to come along!","Hehe. Come with me!","It\u2019s following me now!"]),1.6);return}}{let[s,r]=ws(new Dt(wt.x,.7,wt.z));if(Math.hypot(i-s,t-r)<50){wt.cheer=1,ft.play("kds_clap",.3,1.1),Te(Jr(["Hehe, that tickles!","Yes? I'm right here!","This place will shine again, you will see.","Did you see that? I almost tripped."]),2.2);return}}let e=Zv(i,t),n=je(e.x,e.z);if(!q.open[n]){Te(`${qo(n)} is still sealed. The Atelier has to grow first.`,2.6),_n(new Dt(e.x,.3,e.z),"violet",.8,.6);return}yn(e.x,e.z)&&(_l(e.x,e.z,null,2),ui(new Dt(e.x,.02,e.z),"teal",.1,.5,.5),ft.play("sfx_tap",.25,1.2),A.userT=0)}var Jr=i=>i[Math.floor(Math.random()*i.length)],qo=i=>({hall:"The Hall",library:"The Library",alchemy:"The Alchemy corner",garden:"The Garden"})[i];function _l(i,t,e,n=1.7){let[s,r]=Oo(i,t);wt.path=Nf([wt.x,wt.z],[s,r]),wt.onArrive=e||null,wt.speed=n,wt.goal=[s,r]}function Kv(i){let t=wt;if(t.cheer=Math.max(0,t.cheer-i),t.surprised=Math.max(0,t.surprised-i),t.moving=!1,t.path.length){let[s,r]=t.path[0],o=s-t.x,a=r-t.z,l=Math.hypot(o,a);t.v=Math.min(t.speed,t.v+i*6);let c=t.v*i;if(l<=c){if(t.x=s,t.z=r,t.path.shift(),!t.path.length){t.v=0;let h=t.onArrive;t.onArrive=null,h&&h()}}else t.x+=o/l*c,t.z+=a/l*c,t.dirX=o/l,t.dirZ=a/l,t.moving=!0}else t.v=0;for(let s of at.coins)s.st==="lie"&&q.open[s.zone]&&Math.abs(s.p.x-t.x)<.4&&Math.abs(s.p.z-t.z)<.4&&pu(s,.25);let e=A.beamOn?A.beamEnd:null,n={x:t.x,z:t.z,y:t.y,moving:t.moving,speed:t.v,dirX:t.dirX,dirZ:t.dirZ,cast:e,cheer:t.cheer>0,surprised:t.surprised>0,faceCam:!t.moving&&!e};if(Zr.root.visible=!q.drawn&&!t.hidden,Xo.root.visible=q.drawn&&!t.hidden,q.drawn?Xo.update(i,n):Zr.update(i,n),!A.busy&&!t.path.length&&!A.finger&&(A.idleT-=i,A.idleT<0&&(A.idleT=nt(8,14),Math.random()<.5))){let s=nt(rt),r=t.x+Math.cos(s)*1.2,o=t.z+Math.sin(s)*1.2;Jh(r,o)&&q.open[je(r,o)]&&_l(r,o,null,1.1)}}var fu=()=>q.drawn?Xo.handWorld():Zr.handWorld();function jv(i){let t=A.finger;if(A.beamOn=!1,t&&A.mode==="pending"&&performance.now()-t.t0>170&&(A.mode="beam"),t&&A.mode==="beam"&&!A.busy){let n=$v(t.x,t.y);A.lastHit=n;let s=je(n.x,n.z);if(!q.open[s])(!A.sealSaid||A.t-A.sealSaid>6)&&(A.sealSaid=A.t,Te(`${qo(s)} is still sealed. The Atelier has to grow first.`,2.4));else{let r=Math.hypot(n.x-wt.x,n.z-wt.z);if(r>au-.3){let o=n.x-(n.x-wt.x)/r*hp,a=n.z-(n.z-wt.z)/r*hp,l=wt.goal;(!wt.path.length||!l||Math.hypot(l[0]-o,l[1]-a)>.4)&&_l(o,a,null,pe(1.8+(r-au)*1.1,1.8,4.4))}A.beamOn=r<au+.4}Qv(i,t)}if(A.beamOn){let n=A.lastHit,s=new Dt(n.x,n.y,n.z);for(let a of[...A.lock]){if(a.state==="fixed"){A.lock.delete(a);continue}let l=a.where(),[c,h]=ws(l);Math.hypot(c-t.x,h-t.y)>140&&Math.hypot(n.x-a.center.x,n.z-a.center.z)>a.reach*1.8&&A.lock.delete(a)}if(A.lock.size<4){let a=[];for(let l of me.list){if(l.state==="fixed"||l.auto||A.lock.has(l)||!q.open[l.zone])continue;let c=l.where(),h=Math.hypot(c.x-s.x,(c.y-s.y)*.6,c.z-s.z);h<l.reach&&a.push([h,l])}a.sort((l,c)=>l[0]-c[0]);for(let[,l]of a.slice(0,4-A.lock.size))A.lock.add(l),l.state==="broken"&&ft.play("pro_sfx_glow_tap",.2,.8+Math.random()*.2,0,.08)}for(let a of A.lock)a.held=!0;let r=s;if(A.lock.size){r=new Dt;for(let a of A.lock)r.add(a.where());r.divideScalar(A.lock.size)}A.beamEnd=(A.beamEnd||r.clone()).lerp(r,1-Math.exp(-18*i));let o=Xf(s.x,s.z,.55,4.2*i);o>.002&&Math.random()<.6&&Ui(new Dt(s.x+nt(-.3,.3),.05,s.z+nt(-.3,.3)),1,.5,.8,.22),A.wiping=Be(A.wiping||0,o>.001?1:0,6,i);for(let a of at.coins)a.st==="lie"&&q.open[a.zone]&&Math.hypot(a.p.x-s.x,a.p.z-s.z)<.85&&pu(a,.45);for(let a of at.shards)a.st==="in"&&q.open[a.zone]&&Math.hypot(a.p.x-s.x,a.p.z-s.z)<.7&&(a.hold+=i,a.held=!0);for(let a of at.chests)if(a.st==="closed"&&q.open[a.zone]){let l=Math.hypot(a.p.x-s.x,a.p.z-s.z);l<.9?(a.hold+=i,a.held=!0):l<2.2&&(a.near=Math.max(a.near||0,1-l/2.2))}}else A.lock.clear(),A.wiping=Be(A.wiping||0,0,6,i);if(A.beamA=Be(A.beamA,A.beamOn?1:0,A.beamOn?14:7,i),A.beamA>.01&&A.beamEnd){let n=fu(),s=0;for(let o of A.lock)s=Math.max(s,o.p);fl(n,A.beamEnd,A.beamA,.12+s*.05);let r=Xt.lights.beam;r.position.copy(A.beamEnd).add(new Dt(0,.3,0)),r.intensity=A.beamA*(2.2+s*3),Math.random()<.8*A.beamA&&mn(A.beamEnd.x+nt(-.1,.1),A.beamEnd.y+.05,A.beamEnd.z+nt(-.1,.1),{col:Math.random()<.5?"teal":"green",vx:nt(-.6,.6),vy:nt(.3,1.3),vz:nt(-.6,.6),g:1.2,L:nt(.3,.7),s:nt(.05,.11),s1:0}),Math.random()<.35*A.beamA&&mn(n.x,n.y,n.z,{col:"white",s:.08,s1:0,L:.25})}else fl(new Dt,new Dt,0),Xt.lights.beam.intensity=0;t1(i)}function Qv(i,t){let e=t.x<mt.W*.09?-1:t.x>mt.W*.91?1:0,n=t.y<mt.H*.12?-1:t.y>mt.H*.9?1:0;if(!e&&!n)return;let s=2.6*zt.h/5*i,r=.7071,o=-.7071;zt.x+=(e*r+n*.7071*1.6)*s,zt.z+=(e*o+n*.7071*1.6)*s,xp()}function t1(i){let t=!1,e=0;for(let o of A.lock)o.big&&(t=!0),e=Math.max(e,o.p);for(let o of at.chests)o.held&&(t=!0,e=Math.max(e,o.hold/1.4));for(let o of at.shards)o.held&&(e=Math.max(e,o.hold/.9));if(!A.lock.size&&A.bigOn&&A.beamOn&&A.t-(A.bigT||0)<.5&&(t=!0),t&&(A.bigT=A.t),t!==A.bigOn&&(A.bigOn=t,ft.bowl(t)),ft.beam(A.beamA>.05?1:0),A.urg=e>A.urg?e:De(A.urg,e,Math.min(1,i*3)),A.beamA<.05){A.wobPh=0,ft.wob(1);return}let n=2+8*Math.pow(A.urg,1.5),s=.15+.55*A.urg,r=A.wobPh;A.wobPh+=n*i,ft.wob(1-s*(.5+.5*Math.sin(A.wobPh*rt))+.25*A.urg),A.urg>.2&&Math.floor(A.wobPh)>Math.floor(r)&&$r(Math.round(8+22*A.urg))}var bM=new ne;function pu(i,t){i.st="fly",i.t=0,i.dur=t+Math.random()*.2,i.from=i.p.clone()}function e1(i){let t=at.coinInst,e=!1,n=new Dt(wt.x,.75,wt.z);for(let s of at.coins){if(s.st!=="fly")continue;s.t+=i;let r=pe(s.t/s.dur),o=Ms(r),a=s.from.clone().lerp(n,o);a.y+=Math.sin(r*Math.PI)*.7;let l=new Mn().setFromEuler(new xn(s.t*14,s.t*9,0)),c=1-r*.5;t.set(s.i,a,l,new Dt(c,c,c)),e=!0,Math.random()<.5&&mn(a.x,a.y,a.z,{col:"gold",s:.07,s1:0,L:.35}),r>=1&&(s.st="got",t.set(s.i,a,l,new Dt(0,0,0)),q.coins++,A.coinCombo=A.t-(A.coinT||0)<.5?(A.coinCombo||0)+1:0,A.coinT=A.t,ft.play("pro_sfx_glow_tap",.32,1.2+Math.min(12,A.coinCombo)*.06,0,.03),As("coin"))}for(let s of at.shards)if(s.st==="in"){s.held||(s.hold=Math.max(0,s.hold-i*1.5));let r=s.hold/.9,o=r*.03;for(let a of s.parts)at.shardInst.set(a.i,a.p.clone().add(new Dt(nt(-o,o),r*.05,nt(-o,o))),a.q,a.s.clone().multiplyScalar(1+r*.25));e=!0,s.held&&Math.random()<.5&&mn(s.p.x,.15,s.p.z,{col:"teal",s:.08,s1:0,L:.4,vy:1}),s.hold>=.9&&(s.st="pop",s.t=0,ft.play("c_ice",.35,1.4),ft.play("kds_heal",.2,1.6),Dn(new Dt(s.p.x,.15,s.p.z),18,"teal",1.2,.8,.8,.1),_n(new Dt(s.p.x,.2,s.p.z),"teal",1.2,.4),$r(30)),s.held=!1}else if(s.st==="pop"){s.t+=i;let r=pe(s.t/.7),o=Ms(r);for(let a of s.parts){let l=a.p.clone().lerp(n,o);l.y+=Math.sin(r*Math.PI)*1+r*.3,at.shardInst.set(a.i,l,a.q,a.s.clone().multiplyScalar(1-r*.6))}if(e=!0,r>=1){s.st="got";for(let a of s.parts)at.shardInst.set(a.i,a.p,a.q,new Dt(0,0,0));Kr("crystal",1,new Dt(wt.x,1,wt.z),!0)}}e&&(t.m.instanceMatrix.needsUpdate=!0,at.shardInst.m.instanceMatrix.needsUpdate=!0);for(let s of at.chests)n1(s,i);for(let s of at.finds)s.st==="hid"&&q.open[s.zone]&&tu(s.p.x,s.p.z)<.3&&a1(s)}function n1(i,t){if(i.st==="closed"){i.held||(i.hold=Math.max(0,i.hold-t));let r=i.hold/1.4,o=Math.max(r,i.near||0)*(q.open[i.zone]?1:0);i.seam.material.opacity=o*.55+r*.5+(q.open[i.zone]?.04+.03*Math.sin(A.t*3):0);for(let a of i.tiles){let l=o*.012+r*.03;a.m.position.set(a.home.x+nt(-l,l)*.3,a.home.y+Math.abs(nt(-l,l)),a.home.z+nt(-l,l)*.3),a.m.rotation.set(nt(-l,l)*2,0,nt(-l,l)*2)}o>.15&&Math.random()<o*.1&&ft.play("kds_scrape",.08+r*.2,1.6+r*.5,0,.12),r>.1&&Math.random()<r*.6&&mn(i.p.x+nt(-.5,.5),.05,i.p.z+nt(-.5,.5),{col:"gold",vy:1.2,s:.07,s1:0,L:.5}),i.hold>=1.4&&i1(i),i.held=!1,i.near=0;return}if(i.st!=="open")return;i.t+=t;let e=i.t;i.tiles.forEach((r,o)=>{let a=pe((e-o*.05)/.6);if(!r.to){let c=Math.atan2(r.home.z-i.p.z,r.home.x-i.p.x);r.to=new Dt(i.p.x+Math.cos(c)*1.15,.03,i.p.z+Math.sin(c)*1.15),r.rot=nt(-1,1)}let l=r.home.clone().lerp(r.to,vi(a));l.y=.006+Math.sin(a*Math.PI)*.7,r.m.position.copy(l),r.m.rotation.set(a*Math.PI*(1+r.rot*.2),r.rot*a,0),a>=1&&r.m.rotation.set(Math.PI+.02,r.rot,0)}),i.pit.visible=e>.15,i.ch.visible=e>.3;let n=pe((e-.3)/.9);i.ch.position.y=De(-.5,-.02,vi(n)),i.ch.rotation.z=Math.sin(e*30)*.03*(1-n);let s=i.ch.userData.lid;if(s.rotation.x=-vi(pe((e-1.25)/.45))*1.9,i.seam.material.opacity=Math.max(0,1-e*.7),e>1.3&&!i.burst){i.burst=1;let r=i.p.clone();r.y=.45,_n(r,"gold",2.6,1.2),Dn(r,40,"gold",1.6,1.4,1.2,.14),ui(new Dt(i.p.x,.03,i.p.z),"gold",.3,2.4,.9),ft.play("sfx_found",.55,.95),ft.play("c_elem",.3,1.2),zt.shake=.6,$r(60);for(let a=0;a<12;a++){let l={i:at.coinInst.put(r.clone(),new Mn),p:r.clone().add(new Dt(nt(-.3,.3),0,nt(-.3,.3))),zone:i.zone,st:"lie",t:0};at.coins.push(l),Ue(.2+a*.06,()=>pu(l,.5))}Ue(.7,()=>{Kr(i.item,i.n,r,!1),q.chests++,As("chest"),Ts(`Chest ${q.chests} of ${at.chests.length}`)});let o=An.list.find(a=>a.spot.how==="chest"&&a.spot.zone===i.zone);o&&Ue(1.5,()=>zi(o,r,new Dt(i.p.x+1,0,i.p.z+.6))),wt.surprised=.8,Ue(.5,()=>{wt.cheer=1.4,Te("A treasure chest under the floor! Who hid this here?",2.6,"surprised")})}e>2&&(i.st="done")}function i1(i){i.st="open",i.t=0,ft.play("kds_roof",.35,1.3),ft.play("pro_sfx_door",.3,1.2);for(let t of i.tiles)Ui(t.home.clone().setY(.05),3,1,1,.3);s1(i)}function s1(i){ze.obst.push({kind:"circle",x:i.p.x,z:i.p.z,r:.42}),ul()}var r1={};function o1(i){return r1[i]||=gl(i==="crystal"||i==="coins"?"img/i_sea_glass.webp":"img/i_"+i+".webp")}function a1(i){if(i.st="got",i.id.startsWith("p_")){let e=new Dt(i.p.x,.1,i.p.z);ui(new Dt(i.p.x,.03,i.p.z),fn[i.id.slice(2)].col,.2,1.3,.8),Dn(e,16,fn[i.id.slice(2)].col,.8,1,.9,.1),Kr(i.id,i.n,e);return}let t=new Dt(i.p.x,.1,i.p.z);ui(new Dt(i.p.x,.03,i.p.z),"gold",.2,1.3,.8),_n(t,"gold",1.4,.7),Dn(t,16,"gold",.8,1,.9,.1),Kr(i.id,i.n,t,!1),wt.cheer=1.1,q.seen[i.id+"_l"]||(q.seen[i.id+"_l"]=1,Te(Hf[i.id]||"Something!",2.4,"cheeky"))}function Kr(i,t,e,n){if(i.startsWith("p_"))return p1(i.slice(2),t,e);q.bag[i]=(q.bag[i]||0)+t;let s=!q.seen[i];q.seen[i]=1;let r=new Vs(new xs({map:o1(i),transparent:!0,depthTest:!1,toneMapped:!1}));r.scale.setScalar(.01),r.position.copy(e),r.renderOrder=30,mt.scene.add(r);let o=Qi("gold",.01,.8);o.position.copy(e),o.material.depthTest=!1,o.renderOrder=29;let a=A.t;A.anims.push(l=>{let c=(A.t-a)/.9,h=e.clone();h.y+=vi(Math.min(1,c))*.9;let u=.55*vi(Math.min(1,c*1.6));if(r.position.copy(h),r.scale.setScalar(u),o.position.copy(h),o.scale.setScalar(u*2.2),o.material.opacity=.8*(1-c*.5),c>=1)return mt.scene.remove(r,o),l1(i,h),!0}),ft.play(n?"kds_mat":"sfx_found",n?.3:.45,1),nr(),s&&(As("item"),Ts(`New: ${Es[i]||i}`))}function l1(i,t){let[e,n]=ws(t),s=Ft("bagbtn").getBoundingClientRect(),r=document.createElement("img");r.src=i==="crystal"?"img/i_sea_glass.webp":"img/i_"+i+".webp",r.className="flyer",r.style.left=e+"px",r.style.top=n+"px",document.body.appendChild(r),requestAnimationFrame(()=>{r.style.left=s.left+s.width/2+"px",r.style.top=s.top+s.height/2+"px",r.style.transform="translate(-50%,-50%) scale(.35)"}),setTimeout(()=>{r.remove(),As("bag"),ft.play("sfx_click",.25,1.3),ii()},650)}me.onFix=i=>{let t=i.where?i.where().clone():i.homeC.clone(),e=i.big;if(ft.home(i.kind,e),Dn(t,e?26:12,i.kind==="glass"||i.kind==="crystal"?"teal":"gold",e?1.2:.7,.6,.9,e?.14:.09),_n(t,i.kind==="crystal"?"teal":"gold",e?2:1.1,.5),(i.kind==="stone"||i.kind==="wood")&&(Ui(t.clone().setY(Math.max(.1,t.y-.2)),e?6:3,.6,1,.3),e&&(zt.shake=Math.max(zt.shake,.3))),$r(e?45:25),As("repair"),A.firstFix||(A.firstFix=1,q.tut==="repair"&&(q.tut="free",Wn(null)),Ue(.4,()=>Te("It went back where it belongs! Everything here remembers its place.",3.2,"cheeky"))),i.group==="crystal"&&(Ue(.3,()=>{Te("The crystal! It is glowing again!",2.6,"cheeky"),wt.cheer=1.6}),ft.play("sfx_wake",.4,1),zt.shake=.6,ui(i.homeC.clone().setY(.03),"teal",.4,4,1.4)),i.group==="telescope"){let n=An.byId.star_mouse;n&&n.st==="hid"&&Ue(.5,()=>zi(n,at.special.telescope.pos,new Dt(1.8,0,4.5)))}if(i.group==="inkpot"){let n=An.byId.ink_blob;n&&n.st==="hid"&&Ue(.5,()=>zi(n,i.homeC,new Dt(2.9,0,9.1)))}if(i.group==="logs"&&v1(),i.group==="bigpot"){let n=An.byId.shiba_pup;n&&n.st==="hid"&&Ue(.3,()=>{zi(n,at.bigPot.home.clone().setY(.2),new Dt(10.5,0,10.4)),Te("Somebody was hiding under there!",2.4,"surprised")})}if(i.group==="birdbath"){let n=at.birdbath.water;n.visible=!0;let s=A.t;ft.play("pro_sfx_hiss",.2,1.8),A.anims.push(()=>{let r=pe((A.t-s)/1.2);return n.scale.setScalar(.01+vi(r)),Math.random()<.4&&mn(n.position.x+nt(-.25,.25),n.position.y,n.position.z+nt(-.25,.25),{col:"white",s:.05,s1:0,L:.6,vy:.4}),r>=1}),Ue(1.4,()=>Te("Water... cold water. I\u2019ll admire it from over here.",3,"surprised"))}if(i.group==="trellis"&&Ue(.4,()=>Te("The trellis is standing again, and the vines came back with it!",2.6,"cheeky")),i.group==="plant"&&!A.plantSaid&&(A.plantSaid=1,Ue(.5,()=>Te("They\u2019re coming back to life!",2.2,"cheeky"))),i.group==="crate"){let n=An.byId.acorn_imp;n&&n.st==="hid"&&Ue(.5,()=>zi(n,i.homeC.clone().setY(.5),new Dt(i.homeC.x-.8,0,i.homeC.z+.2)))}if(i.group==="bottles"){let n=["leaf","sun","sky","rose","leaf","ink","sun"],s=n[(A.rows=(A.rows||0)+1)%n.length];Ue(.4,()=>Kr("p_"+s,1,i.homeC.clone()))}if(i.group==="arch"&&me.list.filter(n=>n.group==="arch").every(n=>n.state==="fixed")){let n=An.byId.button_owl;n&&n.st==="hid"&&Ue(.8,()=>u1(n)),Ue(.3,()=>Te("The arch is whole again!",2.2))}if(i.group==="page"){let n=at.pageRep.filter(s=>s.state!=="fixed").length;n===0?Ue(.5,()=>{Te("All the pages are back in the grimoire!",2.6,"cheeky"),wt.cheer=1.3;let s=at.special.lectern.bookPos.clone();_n(s,"gold",2.2,1),Dn(s,30,"gold",1,1,1,.12),Kr("notes",2,s,!1)}):n%3===0&&Ts(`${9-n} of 9 grimoire pages`)}ii()};me.onDrop=i=>{ft.play("kds_land",i.big?.35:.18,i.big?.8:1.3,0,.15),i.big&&Ui(i.center.clone().setY(.1),3,.5,.8,.25),!A.dropSaid&&!A.firstFix&&(A.dropSaid=1,Te("It slipped! Keep the beam on it until it clicks into place.",3))};function c1(i){for(let t of me.list){if(t.state!=="rewinding")continue;let e=t.where();if(t.kind==="crack"&&Math.random()<.6){let n=t.wallF,s=e.clone().addScaledVector(n.W,-nt(.5,1.2));s.y=nt(.05,e.y),h1(s,e)}else Math.random()<(t.big?.5:.25)&&mn(e.x+nt(-.2,.2),e.y+nt(-.1,.2),e.z+nt(-.2,.2),{col:t.kind==="glass"?"white":"gold",s:.07,s1:0,L:.4,vy:.3})}}function h1(i,t){let e=A.t,n=nt(.4,.6),s={x:i.x,y:i.y,z:i.z};A.anims.push(()=>{let r=pe((A.t-e)/n),o=i.clone().lerp(t,Ms(r));return o.y+=Math.sin(r*Math.PI)*.3,mn(o.x,o.y,o.z,{col:"dust",s:.05,s1:.02,L:.12,a:.8}),r>=1})}function zi(i,t,e){let[n,s]=Oo(e.x,e.z);i.popOut(t,new Dt(n,0,s)),ft.play("pro_sfx_flap",.3,1.3),ft.play("kds_whip",.2,1.6)}function u1(i){let t=Xt.arch[10].p.clone();t.y+=.32,i.root.visible=!0,i.st="perch",i.x=t.x,i.z=t.z,i.perchY=t.y,i.y=t.y,yp(i),ft.play("pro_sfx_flap",.4,1),Dn(t,20,"gold",.8,.6,1,.1)}var d1={onLand:i=>{yp(i),Ui(new Dt(i.x,.05,i.z),4,.6,.8,.25)},pick:i=>{let t=i.spot.zone;for(let e=0;e<12;e++){let n,s;if(i.follow>0||Math.random()<.5){let r=nt(rt),o=nt(.8,1.6);n=wt.x+Math.cos(r)*o,s=wt.z+Math.sin(r)*o}else n=i.x+nt(-1.6,1.6),s=i.z+nt(-1.6,1.6);if(Jh(n,s)&&q.open[je(n,s)])return[n,s]}return[i.x,i.z]}};function yp(i){if(q.critters[i.id])return;q.critters[i.id]=1,i.happy=.8,wt.cheer=1.4,wt.surprised=.4,Te(Si[i.id].line,3,"surprised"),ft.play("sfx_found",.45,1.2),As("critter"),Ts(`New critter: ${Si[i.id].name}`);let t=new Dt(i.x,i.h,i.z);_n(t,"pink",1.3,.6),Dn(t,18,"pink",.8,.8,.9,.1),ii()}function f1(i){for(let t of An.list){if(t.st==="hid"){if(t.spot.how==="dust"&&q.open[t.spot.zone]&&tu(t.spot.at[0],t.spot.at[1])<.35){let e=new Dt(t.spot.at[0],0,t.spot.at[1]);zi(t,e,e.clone().add(new Dt(.6,0,.4))),Ui(e.clone().setY(.1),8,1,1,.35)}continue}t.follow>0&&(t.follow-=i,t.st==="roam"&&!t.pot&&Math.hypot(t.x-wt.x,t.z-wt.z)>2.2&&t.wait>.3&&(t.wait=.2),t.speed=t.follow>0?2.2:nt(.9,1.4)),t.update(i,d1)}}var _p=[{c:"dust_bunny",p:"rose",r:"pink_bunny"},{c:"dust_bunny",p:"ink",r:"black_bunny"},{c:"acorn_imp",p:"leaf",r:"twig_sprite"},{c:"pebble_crab",p:"leaf",r:"moss_puff"},{c:"moss_puff",p:"leaf",r:"mint_hopper"},{c:"shell_snail",p:"sun",r:"lantern_newt"},{c:"star_mouse",p:"sky",r:"cloud_lamb"},{c:"teacup_mole",p:"sun",r:"sun_chick"}],cu={};function jr(i){if(cu[i])return cu[i];let t=document.createElement("canvas");t.width=t.height=96;let e=t.getContext("2d"),n=fn[i].col;return e.fillStyle="#8b6a4a",e.fillRect(40,8,16,14),e.fillStyle="rgba(220,240,255,.55)",e.beginPath(),e.moveTo(38,22),e.lineTo(58,22),e.lineTo(58,36),e.quadraticCurveTo(84,48,80,70),e.quadraticCurveTo(76,90,48,90),e.quadraticCurveTo(20,90,16,70),e.quadraticCurveTo(12,48,38,36),e.closePath(),e.fill(),e.fillStyle=n,e.beginPath(),e.moveTo(19,62),e.quadraticCurveTo(48,56,77,62),e.quadraticCurveTo(76,86,48,86),e.quadraticCurveTo(20,86,19,62),e.fill(),e.fillStyle="rgba(255,255,255,.6)",e.beginPath(),e.ellipse(32,52,5,10,-.4,0,rt),e.fill(),e.strokeStyle="#3a2238",e.lineWidth=3,e.beginPath(),e.moveTo(38,22),e.lineTo(58,22),e.lineTo(58,36),e.quadraticCurveTo(84,48,80,70),e.quadraticCurveTo(76,90,48,90),e.quadraticCurveTo(20,90,16,70),e.quadraticCurveTo(12,48,38,36),e.closePath(),e.stroke(),cu[i]=t.toDataURL()}function p1(i,t,e){q.potions[i]=(q.potions[i]||0)+t;let n=!q.seen["p_"+i];q.seen["p_"+i]=1,ft.play("pro_sfx_glass",.35,1.3),ft.play("sfx_found",.35,1.15);let[s,r]=ws(e),o=document.createElement("img");o.src=jr(i),o.className="flyer",o.style.left=s+"px",o.style.top=r+"px",document.body.appendChild(o);let a=Ft("bagbtn").getBoundingClientRect();requestAnimationFrame(()=>{o.style.left=a.left+a.width/2+"px",o.style.top=a.top+a.height/2+"px",o.style.transform="translate(-50%,-50%) scale(.35)"}),setTimeout(()=>o.remove(),650),n&&(Ts(`New: ${fn[i].name}`),As("item"),A.potionSaid||(A.potionSaid=1,Te(at.cauldron.fixed?"A potion! Let\u2019s pour it in the cauldron and see what happens.":"A potion! If only the cauldron was standing up...",3,"cheeky"))),ii()}function m1(){let i=at.cauldron;i.lit||(i.lit=1,i.fl.visible=!0,ft.play("pro_sfx_hiss",.35,1),ft.play("c_cast",.25,1.2),_n(i.top,"teal",2.2,.9),Dn(i.top,30,"teal",1,1.2,1,.12),i.glow=Qi("teal",1.6,.6),i.glow.position.copy(i.top).add(new Dt(0,.25,0)),i.floor=new _t(new Je(3.2,3.2),new Ae({map:Wt.glow,color:i.col.clone(),transparent:!0,opacity:.45,blending:bn,depthWrite:!1})),i.floor.rotation.x=-Math.PI/2,i.floor.position.set(i.home.x,.01,i.home.z),i.floor.renderOrder=6,mt.scene.add(i.floor),Ue(.8,()=>{let t=An.byId.lime_blob;t&&t.st==="hid"&&zi(t,i.top.clone().add(new Dt(0,.2,0)),new Dt(i.home.x+1.1,0,i.home.z+.9))}),Ue(2.6,()=>Te(Object.values(q.potions).some(t=>t>0)?"The cauldron is bubbling! Let\u2019s pour a potion in.":"The cauldron is bubbling again! I need potions now.",3,"cheeky")))}function mu(){let i=at.cauldron;return i.lit&&!A.busy&&Math.hypot(wt.x-i.home.x,wt.z-i.home.z)<3.4}function yl(){let i=Ft("tray"),t=mu();if(i.hidden=!t,!t)return;let e=Object.entries(q.potions).map(([r,o])=>r+o).join()+at.cauldron.potion+at.cauldron.busy+fp().map(r=>r.id).join();if(i.dataset.k===e)return;i.dataset.k=e;let n=Object.keys(fn).filter(r=>q.seen["p_"+r]);i.querySelector(".pots").innerHTML=n.length?n.map(r=>`<button data-p="${r}" ${q.potions[r]>0&&!at.cauldron.busy?"":"disabled"}><img src="${jr(r)}" alt=""><em>${q.potions[r]||0}</em></button>`).join(""):"<span>No potions yet</span>";let s=fp().slice(0,7);i.querySelector(".crits").innerHTML=at.cauldron.potion&&!at.cauldron.busy?s.map(r=>`<button class="crit" data-c="${r.id}"><img src="img/critters/${r.id}.webp" alt=""></button>`).join(""):"",i.querySelector("p").textContent=at.cauldron.busy?"Something is bubbling...":at.cauldron.potion?s.length?`${fn[at.cauldron.potion].name} in. Send a critter in!`:`${fn[at.cauldron.potion].name} in. Bring a critter close.`:n.length?"Pour a potion in.":"Potions hide around the alchemy corner.",i.querySelectorAll("button[data-p]").forEach(r=>r.onclick=()=>g1(r.dataset.p)),i.querySelectorAll("button[data-c]").forEach(r=>r.onclick=()=>{let o=An.byId[r.dataset.c];o&&(gu(o),Te(`In you go, ${Si[o.id].name.toLowerCase()}!`,1.8,"cheeky"))})}function fp(){let i=at.cauldron;return An.list.filter(t=>t.st==="roam"&&!t.pot&&Math.hypot(t.x-i.home.x,t.z-i.home.z)<4.2)}function g1(i){let t=at.cauldron;if(!(q.potions[i]>0)||t.busy)return;q.potions[i]--,t.busy=!0,wt.dirX=t.home.x-wt.x,wt.dirZ=t.home.z-wt.z,wt.cheer=.4,ft.play("kds_whip",.3,1.2);let e=fu(),n=t.top.clone(),s=fn[i].col,r=new Vs(new xs({map:new Hr().load(jr(i)),transparent:!0,depthTest:!1}));r.scale.setScalar(.35),r.renderOrder=31,mt.scene.add(r);let o=A.t;A.anims.push(()=>{let a=pe((A.t-o)/.6),l=e.clone().lerp(n,a);if(l.y+=Math.sin(a*Math.PI)*1.1,r.position.copy(l),r.material.rotation=a*9,a>=1)return mt.scene.remove(r),vp(s),t.potion=i,t.goal.set(s),t.busy=!1,yl(),ft.play("pro_sfx_glass",.4,1.4),ft.play("kds_suck",.3,1.3),ft.play("pro_sfx_hiss",.25,1.2),q.seen["brew_"+i]||(q.seen["brew_"+i]=1,Ue(.6,()=>Te(Jr(["Ooh, it changed colour!","Look at that colour!","It smells like "+{rose:"roses",ink:"old books",leaf:"the forest",sun:"warm bread",sky:"rain"}[i]+"!"]),2.4,"cheeky"))),!0})}function vp(i){let t=at.cauldron;Dn(t.top.clone().add(new Dt(0,.1,0)),34,i,1.1,1.6,1,.13),_n(t.top,i,2,.6),ui(t.top.clone().setY(.74),i,.2,1.2,.6),zt.shake=.15,$r(30)}function gu(i){if(i.st!=="roam"||i.pot)return;i.pot="walk";let t=at.cauldron,e=Math.atan2(i.z-t.home.z,i.x-t.home.x);i.tx=t.home.x+Math.cos(e)*.95,i.tz=t.home.z+Math.sin(e)*.95,i.wait=99}function x1(i){let t=at.cauldron;t.busy=!0,i.pot="jump",i.st="busy";let e=new Dt(i.x,0,i.z),n=t.top.clone(),s=A.t;ft.play("pro_sfx_flap",.3,1.4),A.anims.push(()=>{let r=pe((A.t-s)/.7);if(i.x=De(e.x,n.x,r),i.z=De(e.z,n.z,r),i.y=De(0,n.y-.2,r)+Math.sin(r*Math.PI)*.9,i.root.position.set(i.x,i.y,i.z),i.card.scale.set(i.face*(1-r*.4),1-r*.4,1),r>=1)return i.root.visible=!1,vp(t.col.getStyle()),ft.play("kds_suck",.35,1),ft.play("c_charge",.35,1.3),y1(i),!0})}function y1(i){let t=at.cauldron;t.busy=!0,t.boil=1,yl();let e=t.potion,n=_p.find(s=>s.c===i.id&&s.p===e);Ue(1.9,()=>{t.boil=0,t.busy=!1;let s=t.top.clone().add(new Dt(0,.2,0)),r=()=>{let o=nt(rt);return new Dt(t.home.x+Math.cos(o)*1.3,0,t.home.z+Math.sin(o)*1.3)};if(_n(s,"white",2.4,.8),Dn(s,40,e?fn[e].col:"teal",1.5,1.6,1.2,.14),ft.play("c_elem",.4,1.1),ft.play("kds_heal",.3,1.3),zt.shake=.4,i.root.visible=!0,i.card.scale.set(i.face,1,1),i.st="hid",zi(i,s,r()),i.pot=null,n&&!q.critters[n.r]){q.recipes[n.c+"+"+n.p]=1;let o=new Wo(n.r,s.x,s.z);o.spot={zone:"alchemy",how:"made"},mt.scene.add(o.root),Ue(.35,()=>zi(o,s,r())),wt.surprised=1}else if(e){let o=i.id+"+"+e,a=!q.variants[o];q.variants[o]=1,n&&(q.recipes[o]=1),i.mat.color.set("#ffffff").lerp(new $t(fn[e].col),.55),i.tint=e,a&&(Ts(`New colour: ${fn[e].name.replace(" potion","")} ${Si[i.id].name.toLowerCase()}`),As("critter"),Ue(.9,()=>Te(Jr(["It came out a new colour! So pretty.","Look at you! A whole new colour.","It likes its new colour, I think."]),2.6,"cheeky")))}t.potion=null,t.goal.set("#3ff0b5"),yl(),ii()})}function _1(i){let t=at.cauldron;if(t){if(Wt.brew.center.set(.5,.5),Wt.brew.rotation+=i*(t.boil?1.6:t.lit?.3:0),!t.lit&&t.fixed&&m1(),t.col.lerp(t.goal,1-Math.exp(-3*i)),U.brew.color.copy(t.col).multiplyScalar(.35),U.brew.emissive.copy(t.col),U.brew.emissiveIntensity=t.lit?.75+(t.boil?.25:0):.45,t.glow&&(t.glow.material.color.copy(t.col),t.glow.material.opacity=.45+.15*Math.sin(A.t*3)+(t.boil?.35:0),t.floor.material.color.copy(t.col),t.floor.material.opacity=.32+.08*Math.sin(A.t*2.3)+(t.boil?.25:0)),t.lit){let e=A.t;for(let s of t.fl.children){let r=s.userData.base;s.scale.set(1,.8+.35*Math.sin(e*9+s.userData.ph),1),s.position.set(r.x,r.y+Math.sin(e*6+s.userData.ph)*.02,r.z)}let n=t.boil?14:3;if(Math.random()<n*i){let s=nt(rt),r=nt(.05,.38);mn(t.home.x+Math.cos(s)*r,.72,t.home.z+Math.sin(s)*r,{col:t.col.getStyle(),vy:nt(.3,.9)*(t.boil?2:1),s:nt(.06,.12),s1:.02,L:nt(.4,.9),g:0})}Math.random()<(t.boil?6:1.2)*i&&Ui(t.top.clone().add(new Dt(nt(-.2,.2),.1,nt(-.2,.2))),1,.3,1.6,.25,"#"+new $t("#eef4ff").lerp(t.col,.35).getHexString()),t.boil&&Math.random()<i*8&&ft.play("pro_sfx_glow_tap",.12,.6+Math.random()*.4,0,.08);for(let s of An.list)s.pot==="walk"&&Math.hypot(s.x-s.tx,s.z-s.tz)<.1?t.potion?t.busy||x1(s):(s.pot=null,s.wait=1):q.tutPot&&t.potion&&!t.busy&&s.st==="roam"&&!s.pot&&!s.tint&&Math.hypot(s.x-t.home.x,s.z-t.home.z)<1.6&&Math.random()<i*.025&&gu(s)}yl()}}function v1(){A.fireOn||(A.fireOn=1,ft.play("pro_sfx_hiss",.3,1),ft.play("c_cast",.25,1.4),ft.vol("fire",.45,1.5),_n(Xt.fire.pos,"orange",2.4,1),Dn(Xt.fire.pos,30,"orange",1,1.2,1,.12),Ue(.9,()=>{Te("A fire! The Atelier is warm again.",2.6,"cheeky");let i=An.byId.candle_moth;i&&i.st==="hid"&&zi(i,Xt.fire.pos.clone().setY(1.2),new Dt(1.8,0,6.4))}))}function b1(i){let t=A.t;A.fire=Be(A.fire||0,A.fireOn?1:0,1.2,i);let e=1+Math.sin(t*13)*.06+Math.sin(t*7.3)*.08+Math.sin(t*23)*.04;Xt.lights.fire.intensity=A.fire*7*e,Xt.fire.group.visible=A.fire>.02;for(let h of Xt.fire.flames){let u=h.userData.base;h.scale.set(A.fire,A.fire*(.8+.35*Math.sin(t*9+h.userData.ph)),A.fire),h.position.set(u.x,u.y+Math.sin(t*6+h.userData.ph)*.02,u.z)}Xt.fire.ember&&Xt.fire.ember.material.color.setRGB(1*A.fire+.15,.45*A.fire+.05,.15*A.fire+.04);let n=0,s=new Dt;for(let h of at.lamps)h.v=Be(h.v||0,h.on?1:0,3,i),h.spr.forEach((u,d)=>{u.scale.setScalar(h.v*(.32+.05*Math.sin(t*11+d)))}),h.v>.01&&(n+=h.v,s.add(h.flames[1]));let r=at.special.crystal;r.v=Be(r.v||0,r.on,1.5,i);let o=Xt.lights.magic;if(A.circleT>.01?(o.position.set(Jt.x,2.6,Jt.z),o.intensity=A.circleT*5,o.color.set("#b9a2ff")):(o.position.copy(r.glowAt),o.intensity=r.v*(3+Math.sin(t*2)*.6),o.color.set("#5ef2d6")),r.on)for(let h of r.parts)h.obj.rotation.y+=i*.3;U.crystal.emissiveIntensity=1.1+r.v*.8+Math.sin(t*2)*.1*r.v;let a=pn.orrery;a.shown&&a.group.userData.rings.forEach((h,u)=>h.rotation.y+=i*(.5-u*.12));let l=pn.heart;l&&l.shown&&(l.group.userData.rings.forEach((h,u)=>{h.rotation.y+=i*(.7-u*.2),h.rotation.z=Math.sin(A.t*.5+u)*.15}),l.group.position.y=Math.sin(A.t*1.3)*.06,A.heartGlow||(A.heartGlow=Qi("pink",2.2,.5),A.heartGlow.position.set(Jt.x,2.05,Jt.z)),A.heartGlow.position.y=2.05+l.group.position.y,A.heartGlow.material.opacity=.4+.12*Math.sin(A.t*2.1),Math.random()<i*4&&mn(Jt.x+nt(-.4,.4),1.8+nt(.6),Jt.z+nt(-.4,.4),{col:"pink",s:.07,s1:0,L:1.2,vy:.25,g:0}));let c=pn.lanterns;if(c&&c.shown&&(A.lanternGlows||(A.lanternGlows=c.group.userData.lights.map(h=>{let u=Qi("gold",.9,.7);return u.position.copy(h),u})),A.lanternGlows.forEach((h,u)=>h.material.opacity=.55+.12*Math.sin(A.t*3+u*2))),q.open.garden&&Math.random()<i*(c&&c.shown?5:1.5)){let h=vl("garden");h&&mn(h.x,nt(.3,1.6),h.z,{col:"gold",s:.05,s1:.05,L:nt(2,3.5),vy:nt(-.05,.12),vx:nt(-.15,.15),vz:nt(-.15,.15),g:0,a:.9,drag:.2})}A.shaft&&(A.shaft.material.uniforms.uT.value=t),_1(i),Js.uTime.value=t}function xu(i){let[t,e]=Lf(i),n=q.zone[i].wave?1:pe((Ho(i)-.02)/.68),s=e?t/e:1;return{dust:n,rep:s,all:n*.5+s*.5,f:t,tot:e}}function M1(i){for(let t of Ki){if(!q.open[t])continue;let e=q.zone[t],n=xu(t);if(!e.wave&&Ho(t)>.7&&(e.wave=1,w1(t)),!e.auto&&n.rep>=.7&&(e.auto=1,Pf(t,3.5)&&(Te("Look! Everything else is finding its way back by itself!",3,"surprised"),wt.surprised=1)),!e.done&&e.wave&&n.rep>=1&&!A.busy&&(e.done=1,S1(t)),e.wave&&e.waveT<1){e.waveT=Math.min(1,(e.waveT||0)+i/1.4);let s=Ki.indexOf(t),r=Se.data;for(let o=0;o<r.length;o++)if(Se.zone[o]===s&&r[o]){let a=Math.floor(r[o]*.86);Se.sum[t]-=Se.floor[o]?r[o]-a:0,r[o]=a}Se.dirty=!0}}}function w1(i){q.zone[i].waveT=0,ft.play("sfx_whoosh",.5,.9),ft.play("kds_blow",.3,1);for(let t=0;t<40;t++){let e=vl(i);Ui(e.setY(.1),1,1.4,1.4,.4),mn(e.x,.2,e.z,{col:"gold",vy:nt(.5,1.5),s:.1,s1:0,L:1})}Te(Jr(["Whoosh! The rest of the dust is going too!","Look at the floor shine!"]),2.4,"cheeky")}function vl(i){for(let t=0;t<50;t++){let e=nt(-2,12),n=nt(-2,12);if(yn(e,n)&&je(e,n)===i)return new Dt(e,0,n)}return new Dt(Jt.x,0,Jt.z)}function S1(i){Ue(4,()=>Zh(at.root,Object.values(pn),2.5,me.t)),ft.play("sfx_wake",.5,1),ft.play("kds_heal",.3,1),wt.cheer=2,vu(qo(i),"is restored","");for(let t=0;t<30;t++){let e=vl(i);mn(e.x,.1,e.z,{col:"gold",vy:nt(.6,1.8),s:.14,s1:0,L:1.6})}Ue(1.4,()=>Te(i==="hall"?"The Hall looks like it used to. Now let\u2019s make it ours again.":`${qo(i)} is beautiful again!`,3,"cheeky")),i==="hall"&&ft.vol("music",.22,3),nr(),ii()}function yu(i){if(i.made)return!1;for(let t in i.need)if(uu(t)<i.need[t])return!1;return!0}var uu=i=>i==="coins"?q.coins:q.bag[i]||0;function _u(){return Vf[q.lv+1]}function nr(){let i=_u(),t=Ft("lvbtn");if(!i){t.hidden=!0;return}let e=i.items.some(s=>yu(pn[s])),n=i.items.every(s=>pn[s].made)&&q.zone[i.zone].done;t.hidden=!(e||n||q.zone[i.zone].done||q.lv>1||i.items.some(s=>pn[s].made)),t.querySelector(".dot").hidden=!(e||n),t.classList.toggle("ready",n)}function bp(){let i=_u();if(!i)return;A.pointAt==="#lvbtn"&&Wn(null),ft.play("sfx_page1",.35,1);let t=Ft("rows");t.innerHTML="";let e=xu(i.zone);Ft("ptitle").textContent=`Atelier Lv ${q.lv+1}`,Ft("psub").textContent=i.opens?`${i.name}, then ${i.openName} opens`:`${i.name}, the last part of the Atelier`;let n=document.createElement("div");n.className="rowi";let s=Math.round((q.zone[i.zone].done?1:e.all)*100);n.innerHTML=`<div class="th ring" style="--p:${s}"><b>${s}%</b></div><div><b>Restore ${i.name.replace("The ","the ")}</b><div class="need"><span class="${e.dust>=1||q.zone[i.zone].wave?"ok":""}">Dust ${Math.round(Math.min(1,q.zone[i.zone].wave?1:e.dust)*100)}%</span><span class="${e.rep>=1?"ok":""}">Repairs ${e.f}/${e.tot}</span></div></div><span class="done">${q.zone[i.zone].done?"Done":""}</span>`,t.appendChild(n);for(let o of i.items){let a=pn[o],l=document.createElement("div");l.className="rowi";let c=Object.entries(a.need).map(([u,d])=>`<span class="${uu(u)>=d?"ok":""}">${u==="coins"?'<i class="coin"></i>':`<img src="img/i_${u==="crystal"?"sea_glass":u}.webp" alt="">`}${Math.min(uu(u),d)}/${d}</span>`).join("");l.innerHTML=`<img class="th" src="img/${a.icon}.webp" alt=""><div><b>${a.name}</b><div class="need">${c}</div></div>`+(a.made?'<span class="done">Made</span>':`<button class="mk" ${yu(a)?"":"disabled"}>Make</button>`);let h=l.querySelector(".mk");h&&(h.onclick=()=>{Mp(a),l.classList.add("flash"),bp()}),t.appendChild(l)}let r=i.items.every(o=>pn[o].made)&&q.zone[i.zone].done;Ft("goLv").disabled=!r,Ft("panel").hidden=!1}function Mp(i){if(!yu(i))return!1;for(let t in i.need)t==="coins"?q.coins-=i.need[t]:q.bag[t]-=i.need[t];i.made=!0,ft.play("sfx_make",.5,1),i.ghost.visible=!0,_n(i.at,"teal",1.8,.8),Dn(i.at,20,"teal",.8,.8,1,.1),Te(`${i.name}! It will appear when the Atelier levels up.`,2.4),nr(),ii()}async function wp(){let i=_u();if(!i||A.busy||!(i.items.every(s=>pn[s].made)&&q.zone[i.zone].done))return;Ft("panel").hidden=!0,A.busy=!0,A.lock.clear(),document.body.classList.add("cine"),Wn(null),await new Promise(s=>_l(Jt.x,Jt.z,s,2.6)),wt.dirX=1,wt.dirZ=1,zt.goal={x:Jt.x,z:Jt.z,y:.8,h:6.5,k:1.6},ft.play("c_charge",.45,1),ft.play("pro_sfx_glow_swell",.4,1);let t=new Dt(Jt.x,3.2,Jt.z);A.castAt=t,A.circleT=0,await Rn(1.5),ui(new Dt(Jt.x,.02,Jt.z),"gold",.5,4.2,1.3),ft.play("c_cast",.5,1),zt.shake=.5;let e=i.items;for(let s=0;s<e.length;s++){let r=pn[e[s]];await Rn(.3),eu(new Dt(Jt.x,1.2,Jt.z),r.at,{col:"teal",dur:.9,arc:1.8,onDone:()=>A1(r)}),ft.play("sfx_whoosh",.35,1.1)}await Rn(1.2);for(let s of e){let r=pn[s];zt.goal={x:r.at.x,z:r.at.z,y:.6,h:5.2,k:2},await Rn(1.4)}A.castAt=null,q.lv++,q.made[q.lv]=1;let n=i.opens;if(!n){await E1();return}zt.goal=T1(n),await Rn(.9),Sp(n),await Rn(2.2),vu(`Atelier Lv ${q.lv}`,`${i.openName} is open`,i.name),ft.play("sfx_wake",.55,1),wt.cheer=2.4,await Rn(2.6),Te(i.line,3,"cheeky"),zt.goal=null,document.body.classList.remove("cine"),A.busy=!1,A.userT=0,nr(),ii()}async function E1(){zt.goal={x:5.2,z:5.2,y:1.2,h:13,k:.9},await Rn(1.6);let i=new Dt(Jt.x,2.05,Jt.z),t=[new Dt(5.5,1.5,9.5),new Dt(1.2,1.5,8.6),new Dt(8.6,1.5,1),new Dt(9.8,1.2,9.8),new Dt(3,2.8,1.8)];ft.play("c_charge",.45,.9),ft.play("pro_sfx_glow_swell",.45,.9),await Rn(1.2);for(let e of t)eu(i,e,{col:"teal",dur:1.1,arc:2.2,onDone:()=>{ui(e.clone().setY(.03),"gold",.3,3.2,1.2),Dn(e,30,"gold",1.2,1.2,1.2,.12),_n(e,"gold",3,.8),ft.play("c_elem",.3,1+Math.random()*.3)}}),ft.play("sfx_whoosh",.3,1.2),await Rn(.35);await Rn(1.6),zt.shake=.4,ui(new Dt(Jt.x,.03,Jt.z),"teal",.5,9,2.2,.1),ft.play("sfx_wake",.6,.9),ft.play("c_cast",.5,.8);for(let e=0;e<60;e++)Ue(e*.05,()=>{let n=new Dt(nt(-1,11.5),nt(2,4.5),nt(-1,11.5));_n(n,Jr(["gold","teal","pink"]),nt(.8,1.6),1.2,!1)});await Rn(1.2),vu("The Atelier is whole again","Every room is restored",`Atelier Lv ${q.lv}`),wt.cheer=3.5,q.finished=1,Ue(4,()=>Zh(at.root,Object.values(pn),2.5,me.t)),await Rn(3.2),Te("We did it! Every room, every book, every pot.",3,"cheeky"),await Rn(3.3),Te("The cauldron is still bubbling. Let\u2019s see what else the critters can turn into!",3.4,"cheeky"),zt.goal=null,document.body.classList.remove("cine"),A.busy=!1,A.userT=0,nr(),ii()}function T1(i){return{hall:{x:5,z:5,y:.8,h:7,k:1.4},library:{x:1.4,z:8.4,y:.8,h:7.5,k:1.4},alchemy:{x:8.2,z:1.2,y:.8,h:7.5,k:1.4},garden:{x:9.6,z:9.6,y:.8,h:7,k:1.4}}[i]}function A1(i){i.ghost.visible=!1,i.group.visible=!0,i.shown=!0;for(let n of i.mats)n.userData.u.uCutOn.value=1,n.userData.u.uCut.value=i.y0;let t=A.t,e=1.6;ft.home(i.snd),ft.play("kds_heal",.3,1.2),A.anims.push(()=>{let n=pe((A.t-t)/e);for(let s of i.mats)s.userData.u.uCut.value=De(i.y0,i.y1,vi(n));if(Math.random()<.6){let s=De(i.y0,i.y1,vi(n));mn(i.at.x+nt(-.5,.5),s,i.at.z+nt(-.5,.5),{col:"teal",s:.08,s1:0,L:.5,vy:.3})}if(n>=1){for(let s of i.mats)s.userData.u.uCutOn.value=0;return _n(i.at,"gold",1.6,.6),ft.home(i.snd),!0}})}function Sp(i){q.open[i]=1,ze.locked[i]=0,ul();let t={hall:"x",library:"y",alchemy:"z",garden:"w"}[i],e=A.t;ft.play("pro_sfx_door",.4,.9),ft.play("sfx_whoosh",.5,.7),ft.play("pro_sfx_glow_swell",.35,.9);for(let n=0;n<60;n++){let s=vl(i);se.dust.add({x:s.x,y:nt(.1,2),z:s.z,vx:nt(-.2,.2),vy:nt(.4,1),vz:nt(-.2,.2),drag:.5,L:nt(1.5,2.8),s:nt(.5,1),s1:2,a:.4,c:new $t("#8a74c8")})}A.anims.push(()=>{let n=pe((A.t-e)/2.2);return Js.uLock.value[t]=1-mf(n),n>=1})}A.anims=[];A.timers=[];var Ue=(i,t)=>A.timers.push({at:A.t+i,fn:t}),Rn=i=>new Promise(t=>Ue(i,t));function Te(i,t=2.5,e="cheeky"){let n=Ft("say");Ft("line").textContent=i,Ft("face").src="img/"+(e==="surprised"?"surprised":"cheeky")+".webp",n.hidden=!1,n.classList.remove("pop"),n.offsetWidth,n.classList.add("pop"),A.sayT=t+i.length*.02}function Wn(i,t){let e=Ft("prompt");if(!i){e.hidden=!0,Ft("pointer").hidden=!0,A.pointAt=null;return}e.textContent=i,e.hidden=!1,A.pointAt=t||null,Ft("pointer").hidden=!t}function Ts(i){let t=Ft("toasts");for(;t.children.length>2;)t.firstChild.remove();let e=document.createElement("div");e.className="toast",e.textContent=i,t.appendChild(e),setTimeout(()=>e.remove(),2600)}function vu(i,t,e){Ft("bsmall").textContent=e||"The Atelier",Ft("btitle").textContent=i,Ft("bname").textContent=t;let n=Ft("banner");n.hidden=!1,n.classList.remove("show"),n.offsetWidth,n.classList.add("show"),Ue(3.6,()=>n.hidden=!0)}function As(i){let t={coin:Ft("c_coin"),item:Ft("c_item"),critter:Ft("c_crit"),repair:Ft("c_rep"),chest:Ft("c_chest"),bag:Ft("bagbtn")}[i];t&&(t.classList.remove("bump"),t.offsetWidth,t.classList.add("bump"),ii())}var R1=Object.keys(Es).filter(i=>i!=="coins").length+Object.keys(fn).length;function ii(){Ft("n_coin").textContent=q.coins,Ft("n_item").textContent=`${Object.keys(Es).filter(n=>q.seen[n]).length+Object.keys(fn).filter(n=>q.seen["p_"+n]).length}/${R1}`,Ft("n_crit").textContent=`${Object.keys(q.critters).length}/${ou.length}`,Ft("n_rep").textContent=`${me.fixed}/${me.total}`,Ft("n_chest").textContent=`${q.chests}/${at.chests.length}`,Ft("bagn").textContent=Object.values(q.bag).reduce((n,s)=>n+s,0),Ft("lvtxt").textContent=`Lv ${q.lv}`;let i=je(wt.x,wt.z),t=xu(i);Ft("zname").textContent=qo(i);let e=q.zone[i].done?100:Math.round(t.all*100);Ft("zpct").textContent=e+"%",Ft("zring").style.setProperty("--p",e),nr()}function C1(){Ft("lvbtn").onclick=()=>{ft.play("sfx_click",.3),bp()},Ft("goLv").onclick=()=>wp(),document.querySelectorAll("[data-close]").forEach(i=>i.onclick=()=>{Ft(i.dataset.close).hidden=!0,ft.play("sfx_click",.25,.9)}),Ft("bagbtn").onclick=()=>{let i=Ft("baglist");i.innerHTML=Object.entries(q.bag).filter(([,t])=>t>0).map(([t,e])=>`<div class="bi"><img src="img/i_${t==="crystal"?"sea_glass":t}.webp" alt=""><b>${e}</b><span>${Es[t]}</span></div>`).join("")+Object.entries(q.potions).filter(([,t])=>t>0).map(([t,e])=>`<div class="bi"><img src="${jr(t)}" alt=""><b>${e}</b><span>${fn[t].name}</span></div>`).join("")||"<p>Nothing yet. Clean and see what turns up.</p>",Ft("bag").hidden=!1,ft.play("sfx_click",.3)},document.body.classList.toggle("drawn",q.drawn),Ft("gogobtn").querySelector("small").textContent=q.drawn?"Art":"3D",Ft("gogobtn").onclick=()=>{q.drawn=!q.drawn,document.body.classList.toggle("drawn",q.drawn),ft.play("sfx_click",.3),Ts(q.drawn?"Drawn Gogo":"3D Gogo"),Ft("gogobtn").querySelector("small").textContent=q.drawn?"Art":"3D",_n(new Dt(wt.x,.7,wt.z),"teal",1.4,.5)},Ft("sndbtn").onclick=()=>{q.mute=!q.mute,ft.setMute(q.mute),document.body.classList.toggle("mute",q.mute)},Ft("counters").onclick=()=>pp(),Ft("bookx").onclick=()=>{Ft("book").hidden=!0},document.querySelectorAll("#book .tabs button").forEach(i=>i.onclick=()=>pp(i.dataset.tab))}function pp(i="critters"){ft.play("sfx_page2",.35,1),Ft("book").hidden=!1,document.querySelectorAll("#book .tabs button").forEach(n=>n.classList.toggle("on",n.dataset.tab===i));let t=Ft("grid"),e="";if(i==="critters"&&(e=ou.map(n=>{let s=q.critters[n];return`<div class="cell ${s?"":"sil"}"><img src="img/critters/${n}.webp" alt=""><span>${s?Si[n].name:"???"}</span></div>`}).join("")),i==="items"&&(e=Object.keys(Es).filter(n=>n!=="coins").map(n=>{let s=q.seen[n];return`<div class="cell ${s?"":"sil"}"><img src="img/i_${n==="crystal"?"sea_glass":n}.webp" alt=""><span>${s?Es[n]:"???"}</span></div>`}).join("")+Object.keys(fn).map(n=>{let s=q.seen["p_"+n];return`<div class="cell ${s?"":"sil"}"><img src="${jr(n)}" alt=""><span>${s?fn[n].name:"???"}</span></div>`}).join("")),i==="repairs"){let n={};for(let s of me.list){let r=s.label;n[r]||=[0,0,s.zone],n[r][1]+=s.count,s.state==="fixed"&&(n[r][0]+=s.count)}e=Object.entries(n).map(([s,[r,o,a]])=>`<div class="cell wide ${q.open[a]?"":"sil"}"><b>${r}/${o}</b><span>${q.open[a]?s:"???"}</span><i style="--p:${Math.round(r/o*100)}"></i></div>`).join("")}if(i==="chests"&&(e=at.chests.map((n,s)=>`<div class="cell ${n.st==="closed"?"sil":""}"><svg viewBox="0 0 24 24" class="chest"><path d="M3 10h18v10H3z"/><path d="M3 10a9 5 0 0 1 18 0"/><path d="M11 12h2v3h-2z"/></svg><span>${n.st==="closed"?q.open[n.zone]?"Hidden under the floor":"???":Es[n.item]}</span></div>`).join("")),i==="recipes"){e='<p class="soon">Pour a potion in the cauldron, then send a critter in. Some come out as a new critter.</p>'+_p.map(s=>{let r=q.critters[s.c],o=q.seen["p_"+s.p],a=q.recipes[s.c+"+"+s.p]||q.critters[s.r]&&q.recipes[s.c+"+"+s.p];return`<div class="cell wide recipe ${a?"":"sil"}"><img class="${r?"":"dark"}" src="img/critters/${s.c}.webp" alt=""><b>+</b>${o?`<img src="${jr(s.p)}" alt="">`:'<i class="q">?</i>'}<b>=</b><img class="${a?"":"dark"}" src="img/critters/${s.r}.webp" alt=""><span>${a?Si[s.r].name:"???"}</span></div>`}).join("");let n=Object.keys(q.variants);n.length&&(e+=`<p class="soon">New colours: ${n.length}</p>`+n.map(s=>{let[r,o]=s.split("+");return`<div class="cell"><img src="img/critters/${r}.webp" alt="" style="filter:drop-shadow(0 0 6px ${fn[o].col}) sepia(.4) hue-rotate(0deg)"><span>${fn[o].name.replace(" potion","")} ${Si[r].name.toLowerCase()}</span></div>`}).join(""))}t.innerHTML=e}async function bu(){Ft("title").hidden=!0,Ft("hud").hidden=!1,ft.start(),A.busy=!0,wt.hidden=!0,zt.h=6.4,await Rn(.5);let i=new Dt(Jt.x,.05,Jt.z);ui(i,"teal",.2,3,1.1),ui(i,"gold",.1,2,.9),_n(i.clone().setY(1),"teal",3,.9),Dn(i.clone().setY(.6),50,"teal",1.4,1.4,1.2,.14),ft.play("kds_teleport",.55,1),zt.shake=.5,A.circleT=0,A.arrive=1,wt.hidden=!1,wt.y=1.2;let t=A.t;A.anims.push(()=>{let e=pe((A.t-t)/.5);if(wt.y=1.2*(1-e*e),e>=1)return wt.y=0,ft.play("kds_land",.4,1.1),Ui(i.clone().setY(.05),10,1.2,1,.35),wt.surprised=1.2,!0}),await Rn(1.3),Te("Oh no... The Atelier. Everything fell down while I was gone.",3.2,"surprised"),await Rn(3.4),Te("The dust, the stones, the windows... I can fix this. With your help!",3,"cheeky"),zt.goal=null,A.busy=!1,q.tut="dust",A.arrive=0,nr(),ii()}function I1(){let i=at.cauldron;if(!i||!q.open.alchemy||A.busy||(!i.fixed&&!A.potFixSaid&&je(wt.x,wt.z)==="alchemy"&&(A.potFixSaid=1,A.potPrompt="fix",Wn("Hold the beam on the cauldron to stand it back up",new Dt(7.55,.5,2.35))),A.potPrompt==="fix"&&(i.fixed||A.lock.size&&[...A.lock].some(e=>e.group==="cauldron"))&&(A.potPrompt=null,Wn(null)),q.tutPot))return;let t=mu();t&&i.lit&&!i.potion&&!i.busy&&A.potPrompt!=="pour"&&document.querySelector("#tray button[data-p]:not([disabled])")&&(A.potPrompt="pour",Wn("Tap a potion to pour it in","#tray button[data-p]:not([disabled])")),A.potPrompt==="pour"&&i.potion&&(A.potPrompt=null,Wn(null)),t&&i.potion&&!i.busy&&A.potPrompt!=="send"&&document.querySelector("#tray button[data-c]")&&(A.potPrompt="send",Wn("Tap a critter to send it into the cauldron","#tray button[data-c]")),A.potPrompt==="send"&&(i.busy||!i.potion)&&(q.tutPot=1,A.potPrompt=null,Wn(null)),!t&&(A.potPrompt==="pour"||A.potPrompt==="send")&&(A.potPrompt=null,Wn(null))}function P1(){if(q.tut==="dust"){if(Ho("hall")>.06){q.tut="repair",Wn(null);return}let i=new Dt(wt.x+1.4,0,wt.z-.6);Wn("Hold a finger on the dust",i)}if(q.tut==="repair"&&me.fixed>0&&(q.tut="free",Wn(null)),q.tut==="repair"){let i=null,t=1e9;for(let e of me.list){if(e.state==="fixed"||e.zone!=="hall"||e.group==="crack"||e.group==="page")continue;let n=Math.hypot(e.center.x-wt.x,e.center.z-wt.z);n<t&&(t=n,i=e)}i&&Wn("Hold the beam on the fallen stone until it is back in place",i.center)}q.tut==="free"&&!A.tapSaid&&A.t>40&&(A.tapSaid=1,Ts("Tap the floor to walk, pinch to zoom, swipe fast to look around")),q.tut==="free"&&q.zone.hall.done&&!q.made[2]&&!A.lvSaid&&(A.lvSaid=1,Wn("Tap Level up","#lvbtn")),I1()}function du(i){zt.shake=Math.max(0,zt.shake-i*2.5),A.t+=i,!A.busy||A.arrive,jv(i),Kv(i);let t=If(i);c1(i),e1(i),f1(i),M1(i),b1(i);for(let n=A.anims.length-1;n>=0;n--)A.anims[n](i)&&A.anims.splice(n,1);for(let n=A.timers.length-1;n>=0;n--)if(A.t>=A.timers[n].at){let s=A.timers[n].fn;A.timers.splice(n,1),s()}A.castAt?(A.circleT=Math.min(1,(A.circleT||0)+i/1.2),fl(fu(),A.castAt,1,.2),Math.random()<.9&&mn(A.castAt.x+nt(-.4,.4),A.castAt.y+nt(-.3,.3),A.castAt.z+nt(-.4,.4),{col:"teal",s:.14,s1:0,L:.6}),Zr.update(0,{x:wt.x,z:wt.z,cast:A.castAt,moving:!1,speed:0,dirX:0,dirZ:1})):A.circleT=Math.max(0,(A.circleT||0)-i/1.5),U.circle.opacity=.5+A.circleT*.45+Math.sin(A.t*1.6)*.04,Yf(),Jf(i,A.t),A.userT=Math.max(0,(A.userT||0)-i),zt.goal?L1(i):!A.finger&&A.userT<=0&&A.mode!=="pinch"&&(zt.x=Be(zt.x,wt.x+.1,2.4,i),zt.z=Be(zt.z,wt.z+.1,2.4,i));let e=.7;if(A.lock.size){let n=0;for(let s of A.lock)n=Math.max(n,s.where().y);e=pe(n*.55,.7,2.8)}else A.castAt&&(e=1.2);if(zt.y=Be(zt.y,e,2.2,i),A.sayT>0&&(A.sayT-=i,A.sayT<=0&&(Ft("say").hidden=!0)),A.busy||P1(),A.pointAt){let n,s;if(typeof A.pointAt=="string"){let o=document.querySelector(A.pointAt);if(o&&o.offsetParent){let a=o.getBoundingClientRect();n=a.left+a.width/2,s=a.top+a.height/2}}else[n,s]=ws(A.pointAt);let r=Ft("pointer");r.hidden=n===void 0,n!==void 0&&(r.style.left=n+"px",r.style.top=s+"px")}Math.floor(A.t*4)!==Math.floor((A.t-i)*4)&&ii(),ft.vol("music",q.zone.hall.done?.22:0,3)}function L1(i){let t=zt.goal;zt.x=Be(zt.x,t.x,t.k,i),zt.z=Be(zt.z,t.z,t.k,i),t.h&&(zt.h=Be(zt.h,t.h,t.k*.8,i))}var bl=i=>document.getElementById(i);window.addEventListener("error",i=>{window.__err=String(i.message)+" "+(i.filename||"")+":"+i.lineno});(async()=>{try{await mp()}catch(t){throw window.__err=String(t&&t.stack||t),t}let i=bl("loadbar");await ft.preload(t=>{i.style.width=t*100+"%"}),bl("load").hidden=!0,bl("go").hidden=!1,window.__done=!0,bl("go").onclick=()=>{ft.start(),bu()},new URLSearchParams(location.search).has("autostart")&&bu()})();})();
/*! Bundled license information:

three/build/three.module.js:
  (**
   * @license
   * Copyright 2010-2024 Three.js Authors
   * SPDX-License-Identifier: MIT
   *)
*/
