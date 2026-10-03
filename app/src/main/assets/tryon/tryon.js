(()=>{var Rs={LEFT:0,MIDDLE:1,RIGHT:2,ROTATE:0,DOLLY:1,PAN:2},Cs={ROTATE:0,PAN:1,DOLLY_PAN:2,DOLLY_ROTATE:3},hm=0,zu=1,um=2;var ca=1,dm=2,so=3,Is=0,Tn=1,ni=2,Ii=0,ro=1,Gu=2,Vu=3,Hu=4,fm=5;var sr=100,pm=101,mm=102,gm=103,_m=104,xm=200,ym=201,vm=202,Sm=203,Wu=204,Xu=205,Mm=206,bm=207,Em=208,Am=209,Tm=210,wm=211,Rm=212,Cm=213,Im=214,vc=0,Sc=1,Mc=2,Yr=3,bc=4,Ec=5,Ac=6,Tc=7,Yu=0,Pm=1,Lm=2,_i=0,$u=1,qu=2,Ku=3,la=4,Zu=5,ju=6,Ju=7;var Qu=300,Ps=301,rr=302,Qc=303,tl=304,ha=306,wc=1e3,Hn=1001,Rc=1002,cn=1003,Dm=1004;var ua=1005;var un=1006,el=1007;var Pi=1008;var Pn=1009,td=1010,ed=1011,oo=1012,nl=1013,xi=1014,yi=1015,vi=1016,il=1017,sl=1018,ao=1020,nd=35902,id=35899,sd=1021,rd=1022,ii=1023,Ci=1026,Ls=1027,od=1028,rl=1029,Ds=1030,ol=1031;var al=1033,da=33776,fa=33777,pa=33778,ma=33779,cl=35840,ll=35841,hl=35842,ul=35843,dl=36196,fl=37492,pl=37496,ml=37488,gl=37489,ga=37490,_l=37491,xl=37808,yl=37809,vl=37810,Sl=37811,Ml=37812,bl=37813,El=37814,Al=37815,Tl=37816,wl=37817,Rl=37818,Cl=37819,Il=37820,Pl=37821,Ll=36492,Dl=36494,Nl=36495,Ul=36283,Fl=36284,_a=36285,Ol=36286;var Yo=2300,Cc=2301,xc=2302,Du=2303,Nu=2400,Uu=2401,Fu=2402;var Nm=3200;var Bl=0,Um=1,Qi="",ln="srgb",$o="srgb-linear",qo="linear",me="srgb";var yc=7680;var Fm=519,Om=512,Bm=513,km=514,kl=515,zm=516,Gm=517,zl=518,Vm=519,Hm=35044;var ad="300 es",mi=2e3,$r=2001;function Qx(e){for(let t=e.length-1;t>=0;--t)if(e[t]>=65535)return!0;return!1}function ty(e){return ArrayBuffer.isView(e)&&!(e instanceof DataView)}function Ko(e){return document.createElementNS("http://www.w3.org/1999/xhtml",e)}function Wm(){let e=Ko("canvas");return e.style.display="block",e}var Vp={},qr=null;function cd(...e){let t="THREE."+e.shift();qr?qr("log",t,...e):console.log(t,...e)}function Xm(e){let t=e[0];if(typeof t=="string"&&t.startsWith("TSL:")){let n=e[1];n&&n.isStackTrace?e[0]+=" "+n.getLocation():e[1]='Stack trace not available. Enable "THREE.Node.captureStackTrace" to capture stack traces.'}return e}function Ot(...e){e=Xm(e);let t="THREE."+e.shift();if(qr)qr("warn",t,...e);else{let n=e[0];n&&n.isStackTrace?console.warn(n.getError(t)):console.warn(t,...e)}}function Bt(...e){e=Xm(e);let t="THREE."+e.shift();if(qr)qr("error",t,...e);else{let n=e[0];n&&n.isStackTrace?console.error(n.getError(t)):console.error(t,...e)}}function Js(...e){let t=e.join(" ");t in Vp||(Vp[t]=!0,Ot(...e))}function Ym(e,t,n){return new Promise(function(i,s){function r(){switch(e.clientWaitSync(t,e.SYNC_FLUSH_COMMANDS_BIT,0)){case e.WAIT_FAILED:s();break;case e.TIMEOUT_EXPIRED:setTimeout(r,n);break;default:i()}}setTimeout(r,n)})}var $m={[vc]:Sc,[Mc]:Ac,[bc]:Tc,[Yr]:Ec,[Sc]:vc,[Ac]:Mc,[Tc]:bc,[Ec]:Yr},gi=class{addEventListener(t,n){this._listeners===void 0&&(this._listeners={});let i=this._listeners;i[t]===void 0&&(i[t]=[]),i[t].indexOf(n)===-1&&i[t].push(n)}hasEventListener(t,n){let i=this._listeners;return i===void 0?!1:i[t]!==void 0&&i[t].indexOf(n)!==-1}removeEventListener(t,n){let i=this._listeners;if(i===void 0)return;let s=i[t];if(s!==void 0){let r=s.indexOf(n);r!==-1&&s.splice(r,1)}}dispatchEvent(t){let n=this._listeners;if(n===void 0)return;let i=n[t.type];if(i!==void 0){t.target=this;let s=i.slice(0);for(let r=0,o=s.length;r<o;r++)s[r].call(this,t);t.target=null}}},_n=["00","01","02","03","04","05","06","07","08","09","0a","0b","0c","0d","0e","0f","10","11","12","13","14","15","16","17","18","19","1a","1b","1c","1d","1e","1f","20","21","22","23","24","25","26","27","28","29","2a","2b","2c","2d","2e","2f","30","31","32","33","34","35","36","37","38","39","3a","3b","3c","3d","3e","3f","40","41","42","43","44","45","46","47","48","49","4a","4b","4c","4d","4e","4f","50","51","52","53","54","55","56","57","58","59","5a","5b","5c","5d","5e","5f","60","61","62","63","64","65","66","67","68","69","6a","6b","6c","6d","6e","6f","70","71","72","73","74","75","76","77","78","79","7a","7b","7c","7d","7e","7f","80","81","82","83","84","85","86","87","88","89","8a","8b","8c","8d","8e","8f","90","91","92","93","94","95","96","97","98","99","9a","9b","9c","9d","9e","9f","a0","a1","a2","a3","a4","a5","a6","a7","a8","a9","aa","ab","ac","ad","ae","af","b0","b1","b2","b3","b4","b5","b6","b7","b8","b9","ba","bb","bc","bd","be","bf","c0","c1","c2","c3","c4","c5","c6","c7","c8","c9","ca","cb","cc","cd","ce","cf","d0","d1","d2","d3","d4","d5","d6","d7","d8","d9","da","db","dc","dd","de","df","e0","e1","e2","e3","e4","e5","e6","e7","e8","e9","ea","eb","ec","ed","ee","ef","f0","f1","f2","f3","f4","f5","f6","f7","f8","f9","fa","fb","fc","fd","fe","ff"],Hp=1234567,Wo=Math.PI/180,Kr=180/Math.PI;function co(){let e=Math.random()*4294967295|0,t=Math.random()*4294967295|0,n=Math.random()*4294967295|0,i=Math.random()*4294967295|0;return(_n[e&255]+_n[e>>8&255]+_n[e>>16&255]+_n[e>>24&255]+"-"+_n[t&255]+_n[t>>8&255]+"-"+_n[t>>16&15|64]+_n[t>>24&255]+"-"+_n[n&63|128]+_n[n>>8&255]+"-"+_n[n>>16&255]+_n[n>>24&255]+_n[i&255]+_n[i>>8&255]+_n[i>>16&255]+_n[i>>24&255]).toLowerCase()}function $t(e,t,n){return Math.max(t,Math.min(n,e))}function ld(e,t){return(e%t+t)%t}function ey(e,t,n,i,s){return i+(e-t)*(s-i)/(n-t)}function ny(e,t,n){return e!==t?(n-e)/(t-e):0}function Xo(e,t,n){return(1-n)*e+n*t}function iy(e,t,n,i){return Xo(e,t,1-Math.exp(-n*i))}function sy(e,t=1){return t-Math.abs(ld(e,t*2)-t)}function ry(e,t,n){return e<=t?0:e>=n?1:(e=(e-t)/(n-t),e*e*(3-2*e))}function oy(e,t,n){return e<=t?0:e>=n?1:(e=(e-t)/(n-t),e*e*e*(e*(e*6-15)+10))}function ay(e,t){return e+Math.floor(Math.random()*(t-e+1))}function cy(e,t){return e+Math.random()*(t-e)}function ly(e){return e*(.5-Math.random())}function hy(e){e!==void 0&&(Hp=e);let t=Hp+=1831565813;return t=Math.imul(t^t>>>15,t|1),t^=t+Math.imul(t^t>>>7,t|61),((t^t>>>14)>>>0)/4294967296}function uy(e){return e*Wo}function dy(e){return e*Kr}function fy(e){return e>0&&Number.isInteger(e)&&2**Math.round(Math.log2(e))===e}function py(e){return Math.pow(2,Math.ceil(Math.log(e)/Math.LN2))}function my(e){return Math.pow(2,Math.floor(Math.log(e)/Math.LN2))}function gy(e,t,n,i,s){let r=Math.cos,o=Math.sin,a=r(n/2),c=o(n/2),l=r((t+i)/2),h=o((t+i)/2),d=r((t-i)/2),u=o((t-i)/2),f=r((i-t)/2),g=o((i-t)/2);switch(s){case"XYX":e.set(a*h,c*d,c*u,a*l);break;case"YZY":e.set(c*u,a*h,c*d,a*l);break;case"ZXZ":e.set(c*d,c*u,a*h,a*l);break;case"XZX":e.set(a*h,c*g,c*f,a*l);break;case"YXY":e.set(c*f,a*h,c*g,a*l);break;case"ZYZ":e.set(c*g,c*f,a*h,a*l);break;default:Ot("MathUtils: .setQuaternionFromProperEuler() encountered an unknown order: "+s)}}function Wr(e,t){switch(t.constructor){case Float32Array:return e;case Uint32Array:return e/4294967295;case Uint16Array:return e/65535;case Uint8Array:case Uint8ClampedArray:return e/255;case Int32Array:return Math.max(e/2147483647,-1);case Int16Array:return Math.max(e/32767,-1);case Int8Array:return Math.max(e/127,-1);default:throw new Error("THREE.MathUtils: Invalid component type.")}}function En(e,t){switch(t.constructor){case Float32Array:return e;case Uint32Array:return Math.round(e*4294967295);case Uint16Array:return Math.round(e*65535);case Uint8Array:case Uint8ClampedArray:return Math.round(e*255);case Int32Array:return Math.round(e*2147483647);case Int16Array:return Math.round(e*32767);case Int8Array:return Math.round(e*127);default:throw new Error("THREE.MathUtils: Invalid component type.")}}var Ns={DEG2RAD:Wo,RAD2DEG:Kr,generateUUID:co,clamp:$t,euclideanModulo:ld,mapLinear:ey,inverseLerp:ny,lerp:Xo,damp:iy,pingpong:sy,smoothstep:ry,smootherstep:oy,randInt:ay,randFloat:cy,randFloatSpread:ly,seededRandom:hy,degToRad:uy,radToDeg:dy,isPowerOfTwo:fy,ceilPowerOfTwo:py,floorPowerOfTwo:my,setQuaternionFromProperEuler:gy,normalize:En,denormalize:Wr},pd=class pd{constructor(t=0,n=0){this.x=t,this.y=n}get width(){return this.x}set width(t){this.x=t}get height(){return this.y}set height(t){this.y=t}set(t,n){return this.x=t,this.y=n,this}setScalar(t){return this.x=t,this.y=t,this}setX(t){return this.x=t,this}setY(t){return this.y=t,this}setComponent(t,n){switch(t){case 0:this.x=n;break;case 1:this.y=n;break;default:throw new Error("THREE.Vector2: index is out of range: "+t)}return this}getComponent(t){switch(t){case 0:return this.x;case 1:return this.y;default:throw new Error("THREE.Vector2: index is out of range: "+t)}}clone(){return new this.constructor(this.x,this.y)}copy(t){return this.x=t.x,this.y=t.y,this}add(t){return this.x+=t.x,this.y+=t.y,this}addScalar(t){return this.x+=t,this.y+=t,this}addVectors(t,n){return this.x=t.x+n.x,this.y=t.y+n.y,this}addScaledVector(t,n){return this.x+=t.x*n,this.y+=t.y*n,this}sub(t){return this.x-=t.x,this.y-=t.y,this}subScalar(t){return this.x-=t,this.y-=t,this}subVectors(t,n){return this.x=t.x-n.x,this.y=t.y-n.y,this}multiply(t){return this.x*=t.x,this.y*=t.y,this}multiplyScalar(t){return this.x*=t,this.y*=t,this}divide(t){return this.x/=t.x,this.y/=t.y,this}divideScalar(t){return this.multiplyScalar(1/t)}applyMatrix3(t){let n=this.x,i=this.y,s=t.elements;return this.x=s[0]*n+s[3]*i+s[6],this.y=s[1]*n+s[4]*i+s[7],this}min(t){return this.x=Math.min(this.x,t.x),this.y=Math.min(this.y,t.y),this}max(t){return this.x=Math.max(this.x,t.x),this.y=Math.max(this.y,t.y),this}clamp(t,n){return this.x=$t(this.x,t.x,n.x),this.y=$t(this.y,t.y,n.y),this}clampScalar(t,n){return this.x=$t(this.x,t,n),this.y=$t(this.y,t,n),this}clampLength(t,n){let i=this.length();return this.divideScalar(i||1).multiplyScalar($t(i,t,n))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this}negate(){return this.x=-this.x,this.y=-this.y,this}dot(t){return this.x*t.x+this.y*t.y}cross(t){return this.x*t.y-this.y*t.x}lengthSq(){return this.x*this.x+this.y*this.y}length(){return Math.sqrt(this.x*this.x+this.y*this.y)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)}normalize(){return this.divideScalar(this.length()||1)}angle(){return Math.atan2(-this.y,-this.x)+Math.PI}angleTo(t){let n=Math.sqrt(this.lengthSq()*t.lengthSq());if(n===0)return Math.PI/2;let i=this.dot(t)/n;return Math.acos($t(i,-1,1))}distanceTo(t){return Math.sqrt(this.distanceToSquared(t))}distanceToSquared(t){let n=this.x-t.x,i=this.y-t.y;return n*n+i*i}manhattanDistanceTo(t){return Math.abs(this.x-t.x)+Math.abs(this.y-t.y)}setLength(t){return this.normalize().multiplyScalar(t)}lerp(t,n){return this.x+=(t.x-this.x)*n,this.y+=(t.y-this.y)*n,this}lerpVectors(t,n,i){return this.x=t.x+(n.x-t.x)*i,this.y=t.y+(n.y-t.y)*i,this}equals(t){return t.x===this.x&&t.y===this.y}fromArray(t,n=0){return this.x=t[n],this.y=t[n+1],this}toArray(t=[],n=0){return t[n]=this.x,t[n+1]=this.y,t}fromBufferAttribute(t,n){return this.x=t.getX(n),this.y=t.getY(n),this}rotateAround(t,n){let i=Math.cos(n),s=Math.sin(n),r=this.x-t.x,o=this.y-t.y;return this.x=r*i-o*s+t.x,this.y=r*s+o*i+t.y,this}random(){return this.x=Math.random(),this.y=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y}};pd.prototype.isVector2=!0;var kt=pd,Wn=class{constructor(t=0,n=0,i=0,s=1){this.isQuaternion=!0,this._x=t,this._y=n,this._z=i,this._w=s}static slerpFlat(t,n,i,s,r,o,a){let c=i[s+0],l=i[s+1],h=i[s+2],d=i[s+3],u=r[o+0],f=r[o+1],g=r[o+2],_=r[o+3];if(d!==_||c!==u||l!==f||h!==g){let p=c*u+l*f+h*g+d*_;p<0&&(u=-u,f=-f,g=-g,_=-_,p=-p);let m=1-a;if(p<.9995){let M=Math.acos(p),A=Math.sin(M);m=Math.sin(m*M)/A,a=Math.sin(a*M)/A,c=c*m+u*a,l=l*m+f*a,h=h*m+g*a,d=d*m+_*a}else{c=c*m+u*a,l=l*m+f*a,h=h*m+g*a,d=d*m+_*a;let M=1/Math.sqrt(c*c+l*l+h*h+d*d);c*=M,l*=M,h*=M,d*=M}}t[n]=c,t[n+1]=l,t[n+2]=h,t[n+3]=d}static multiplyQuaternionsFlat(t,n,i,s,r,o){let a=i[s],c=i[s+1],l=i[s+2],h=i[s+3],d=r[o],u=r[o+1],f=r[o+2],g=r[o+3];return t[n]=a*g+h*d+c*f-l*u,t[n+1]=c*g+h*u+l*d-a*f,t[n+2]=l*g+h*f+a*u-c*d,t[n+3]=h*g-a*d-c*u-l*f,t}get x(){return this._x}set x(t){this._x=t,this._onChangeCallback()}get y(){return this._y}set y(t){this._y=t,this._onChangeCallback()}get z(){return this._z}set z(t){this._z=t,this._onChangeCallback()}get w(){return this._w}set w(t){this._w=t,this._onChangeCallback()}set(t,n,i,s){return this._x=t,this._y=n,this._z=i,this._w=s,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._w)}copy(t){return this._x=t.x,this._y=t.y,this._z=t.z,this._w=t.w,this._onChangeCallback(),this}setFromEuler(t,n=!0){let i=t._x,s=t._y,r=t._z,o=t._order,a=Math.cos,c=Math.sin,l=a(i/2),h=a(s/2),d=a(r/2),u=c(i/2),f=c(s/2),g=c(r/2);switch(o){case"XYZ":this._x=u*h*d+l*f*g,this._y=l*f*d-u*h*g,this._z=l*h*g+u*f*d,this._w=l*h*d-u*f*g;break;case"YXZ":this._x=u*h*d+l*f*g,this._y=l*f*d-u*h*g,this._z=l*h*g-u*f*d,this._w=l*h*d+u*f*g;break;case"ZXY":this._x=u*h*d-l*f*g,this._y=l*f*d+u*h*g,this._z=l*h*g+u*f*d,this._w=l*h*d-u*f*g;break;case"ZYX":this._x=u*h*d-l*f*g,this._y=l*f*d+u*h*g,this._z=l*h*g-u*f*d,this._w=l*h*d+u*f*g;break;case"YZX":this._x=u*h*d+l*f*g,this._y=l*f*d+u*h*g,this._z=l*h*g-u*f*d,this._w=l*h*d-u*f*g;break;case"XZY":this._x=u*h*d-l*f*g,this._y=l*f*d-u*h*g,this._z=l*h*g+u*f*d,this._w=l*h*d+u*f*g;break;default:Ot("Quaternion: .setFromEuler() encountered an unknown order: "+o)}return n===!0&&this._onChangeCallback(),this}setFromAxisAngle(t,n){let i=n/2,s=Math.sin(i);return this._x=t.x*s,this._y=t.y*s,this._z=t.z*s,this._w=Math.cos(i),this._onChangeCallback(),this}setFromRotationMatrix(t){let n=t.elements,i=n[0],s=n[4],r=n[8],o=n[1],a=n[5],c=n[9],l=n[2],h=n[6],d=n[10],u=i+a+d;if(u>0){let f=.5/Math.sqrt(u+1);this._w=.25/f,this._x=(h-c)*f,this._y=(r-l)*f,this._z=(o-s)*f}else if(i>a&&i>d){let f=2*Math.sqrt(1+i-a-d);this._w=(h-c)/f,this._x=.25*f,this._y=(s+o)/f,this._z=(r+l)/f}else if(a>d){let f=2*Math.sqrt(1+a-i-d);this._w=(r-l)/f,this._x=(s+o)/f,this._y=.25*f,this._z=(c+h)/f}else{let f=2*Math.sqrt(1+d-i-a);this._w=(o-s)/f,this._x=(r+l)/f,this._y=(c+h)/f,this._z=.25*f}return this._onChangeCallback(),this}setFromUnitVectors(t,n){let i=t.dot(n)+1;return i<1e-8?(i=0,Math.abs(t.x)>Math.abs(t.z)?(this._x=-t.y,this._y=t.x,this._z=0,this._w=i):(this._x=0,this._y=-t.z,this._z=t.y,this._w=i)):(this._x=t.y*n.z-t.z*n.y,this._y=t.z*n.x-t.x*n.z,this._z=t.x*n.y-t.y*n.x,this._w=i),this.normalize()}angleTo(t){return 2*Math.acos(Math.abs($t(this.dot(t),-1,1)))}rotateTowards(t,n){let i=this.angleTo(t);if(i===0)return this;let s=Math.min(1,n/i);return this.slerp(t,s),this}identity(){return this.set(0,0,0,1)}invert(){return this.conjugate()}conjugate(){return this._x*=-1,this._y*=-1,this._z*=-1,this._onChangeCallback(),this}dot(t){return this._x*t._x+this._y*t._y+this._z*t._z+this._w*t._w}lengthSq(){return this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w}length(){return Math.sqrt(this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w)}normalize(){let t=this.length();return t===0?(this._x=0,this._y=0,this._z=0,this._w=1):(t=1/t,this._x=this._x*t,this._y=this._y*t,this._z=this._z*t,this._w=this._w*t),this._onChangeCallback(),this}multiply(t){return this.multiplyQuaternions(this,t)}premultiply(t){return this.multiplyQuaternions(t,this)}multiplyQuaternions(t,n){let i=t._x,s=t._y,r=t._z,o=t._w,a=n._x,c=n._y,l=n._z,h=n._w;return this._x=i*h+o*a+s*l-r*c,this._y=s*h+o*c+r*a-i*l,this._z=r*h+o*l+i*c-s*a,this._w=o*h-i*a-s*c-r*l,this._onChangeCallback(),this}slerp(t,n){let i=t._x,s=t._y,r=t._z,o=t._w,a=this.dot(t);a<0&&(i=-i,s=-s,r=-r,o=-o,a=-a);let c=1-n;if(a<.9995){let l=Math.acos(a),h=Math.sin(l);c=Math.sin(c*l)/h,n=Math.sin(n*l)/h,this._x=this._x*c+i*n,this._y=this._y*c+s*n,this._z=this._z*c+r*n,this._w=this._w*c+o*n,this._onChangeCallback()}else this._x=this._x*c+i*n,this._y=this._y*c+s*n,this._z=this._z*c+r*n,this._w=this._w*c+o*n,this.normalize();return this}slerpQuaternions(t,n,i){return this.copy(t).slerp(n,i)}random(){let t=2*Math.PI*Math.random(),n=2*Math.PI*Math.random(),i=Math.random(),s=Math.sqrt(1-i),r=Math.sqrt(i);return this.set(s*Math.sin(t),s*Math.cos(t),r*Math.sin(n),r*Math.cos(n))}equals(t){return t._x===this._x&&t._y===this._y&&t._z===this._z&&t._w===this._w}fromArray(t,n=0){return this._x=t[n],this._y=t[n+1],this._z=t[n+2],this._w=t[n+3],this._onChangeCallback(),this}toArray(t=[],n=0){return t[n]=this._x,t[n+1]=this._y,t[n+2]=this._z,t[n+3]=this._w,t}fromBufferAttribute(t,n){return this._x=t.getX(n),this._y=t.getY(n),this._z=t.getZ(n),this._w=t.getW(n),this._onChangeCallback(),this}toJSON(){return this.toArray()}_onChange(t){return this._onChangeCallback=t,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._w}},md=class md{constructor(t=0,n=0,i=0){this.x=t,this.y=n,this.z=i}set(t,n,i){return i===void 0&&(i=this.z),this.x=t,this.y=n,this.z=i,this}setScalar(t){return this.x=t,this.y=t,this.z=t,this}setX(t){return this.x=t,this}setY(t){return this.y=t,this}setZ(t){return this.z=t,this}setComponent(t,n){switch(t){case 0:this.x=n;break;case 1:this.y=n;break;case 2:this.z=n;break;default:throw new Error("THREE.Vector3: index is out of range: "+t)}return this}getComponent(t){switch(t){case 0:return this.x;case 1:return this.y;case 2:return this.z;default:throw new Error("THREE.Vector3: index is out of range: "+t)}}clone(){return new this.constructor(this.x,this.y,this.z)}copy(t){return this.x=t.x,this.y=t.y,this.z=t.z,this}add(t){return this.x+=t.x,this.y+=t.y,this.z+=t.z,this}addScalar(t){return this.x+=t,this.y+=t,this.z+=t,this}addVectors(t,n){return this.x=t.x+n.x,this.y=t.y+n.y,this.z=t.z+n.z,this}addScaledVector(t,n){return this.x+=t.x*n,this.y+=t.y*n,this.z+=t.z*n,this}sub(t){return this.x-=t.x,this.y-=t.y,this.z-=t.z,this}subScalar(t){return this.x-=t,this.y-=t,this.z-=t,this}subVectors(t,n){return this.x=t.x-n.x,this.y=t.y-n.y,this.z=t.z-n.z,this}multiply(t){return this.x*=t.x,this.y*=t.y,this.z*=t.z,this}multiplyScalar(t){return this.x*=t,this.y*=t,this.z*=t,this}multiplyVectors(t,n){return this.x=t.x*n.x,this.y=t.y*n.y,this.z=t.z*n.z,this}applyEuler(t){return this.applyQuaternion(Wp.setFromEuler(t))}applyAxisAngle(t,n){return this.applyQuaternion(Wp.setFromAxisAngle(t,n))}applyMatrix3(t){let n=this.x,i=this.y,s=this.z,r=t.elements;return this.x=r[0]*n+r[3]*i+r[6]*s,this.y=r[1]*n+r[4]*i+r[7]*s,this.z=r[2]*n+r[5]*i+r[8]*s,this}applyNormalMatrix(t){return this.applyMatrix3(t).normalize()}applyMatrix4(t){let n=this.x,i=this.y,s=this.z,r=t.elements,o=1/(r[3]*n+r[7]*i+r[11]*s+r[15]);return this.x=(r[0]*n+r[4]*i+r[8]*s+r[12])*o,this.y=(r[1]*n+r[5]*i+r[9]*s+r[13])*o,this.z=(r[2]*n+r[6]*i+r[10]*s+r[14])*o,this}applyQuaternion(t){let n=this.x,i=this.y,s=this.z,r=t.x,o=t.y,a=t.z,c=t.w,l=2*(o*s-a*i),h=2*(a*n-r*s),d=2*(r*i-o*n);return this.x=n+c*l+o*d-a*h,this.y=i+c*h+a*l-r*d,this.z=s+c*d+r*h-o*l,this}project(t){return this.applyMatrix4(t.matrixWorldInverse).applyMatrix4(t.projectionMatrix)}unproject(t){return this.applyMatrix4(t.projectionMatrixInverse).applyMatrix4(t.matrixWorld)}transformDirection(t){let n=this.x,i=this.y,s=this.z,r=t.elements;return this.x=r[0]*n+r[4]*i+r[8]*s,this.y=r[1]*n+r[5]*i+r[9]*s,this.z=r[2]*n+r[6]*i+r[10]*s,this.normalize()}divide(t){return this.x/=t.x,this.y/=t.y,this.z/=t.z,this}divideScalar(t){return this.multiplyScalar(1/t)}min(t){return this.x=Math.min(this.x,t.x),this.y=Math.min(this.y,t.y),this.z=Math.min(this.z,t.z),this}max(t){return this.x=Math.max(this.x,t.x),this.y=Math.max(this.y,t.y),this.z=Math.max(this.z,t.z),this}clamp(t,n){return this.x=$t(this.x,t.x,n.x),this.y=$t(this.y,t.y,n.y),this.z=$t(this.z,t.z,n.z),this}clampScalar(t,n){return this.x=$t(this.x,t,n),this.y=$t(this.y,t,n),this.z=$t(this.z,t,n),this}clampLength(t,n){let i=this.length();return this.divideScalar(i||1).multiplyScalar($t(i,t,n))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this}dot(t){return this.x*t.x+this.y*t.y+this.z*t.z}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)}normalize(){return this.divideScalar(this.length()||1)}setLength(t){return this.normalize().multiplyScalar(t)}lerp(t,n){return this.x+=(t.x-this.x)*n,this.y+=(t.y-this.y)*n,this.z+=(t.z-this.z)*n,this}lerpVectors(t,n,i){return this.x=t.x+(n.x-t.x)*i,this.y=t.y+(n.y-t.y)*i,this.z=t.z+(n.z-t.z)*i,this}cross(t){return this.crossVectors(this,t)}crossVectors(t,n){let i=t.x,s=t.y,r=t.z,o=n.x,a=n.y,c=n.z;return this.x=s*c-r*a,this.y=r*o-i*c,this.z=i*a-s*o,this}projectOnVector(t){let n=t.lengthSq();if(n===0)return this.set(0,0,0);let i=t.dot(this)/n;return this.copy(t).multiplyScalar(i)}projectOnPlane(t){return du.copy(this).projectOnVector(t),this.sub(du)}reflect(t){return this.sub(du.copy(t).multiplyScalar(2*this.dot(t)))}angleTo(t){let n=Math.sqrt(this.lengthSq()*t.lengthSq());if(n===0)return Math.PI/2;let i=this.dot(t)/n;return Math.acos($t(i,-1,1))}distanceTo(t){return Math.sqrt(this.distanceToSquared(t))}distanceToSquared(t){let n=this.x-t.x,i=this.y-t.y,s=this.z-t.z;return n*n+i*i+s*s}manhattanDistanceTo(t){return Math.abs(this.x-t.x)+Math.abs(this.y-t.y)+Math.abs(this.z-t.z)}setFromSpherical(t){return this.setFromSphericalCoords(t.radius,t.phi,t.theta)}setFromSphericalCoords(t,n,i){let s=Math.sin(n)*t;return this.x=s*Math.sin(i),this.y=Math.cos(n)*t,this.z=s*Math.cos(i),this}setFromCylindrical(t){return this.setFromCylindricalCoords(t.radius,t.theta,t.y)}setFromCylindricalCoords(t,n,i){return this.x=t*Math.sin(n),this.y=i,this.z=t*Math.cos(n),this}setFromMatrixPosition(t){let n=t.elements;return this.x=n[12],this.y=n[13],this.z=n[14],this}setFromMatrixScale(t){let n=this.setFromMatrixColumn(t,0).length(),i=this.setFromMatrixColumn(t,1).length(),s=this.setFromMatrixColumn(t,2).length();return this.x=n,this.y=i,this.z=s,this}setFromMatrixColumn(t,n){return this.fromArray(t.elements,n*4)}setFromMatrix3Column(t,n){return this.fromArray(t.elements,n*3)}setFromEuler(t){return this.x=t._x,this.y=t._y,this.z=t._z,this}setFromColor(t){return this.x=t.r,this.y=t.g,this.z=t.b,this}equals(t){return t.x===this.x&&t.y===this.y&&t.z===this.z}fromArray(t,n=0){return this.x=t[n],this.y=t[n+1],this.z=t[n+2],this}toArray(t=[],n=0){return t[n]=this.x,t[n+1]=this.y,t[n+2]=this.z,t}fromBufferAttribute(t,n){return this.x=t.getX(n),this.y=t.getY(n),this.z=t.getZ(n),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this}randomDirection(){let t=Math.random()*Math.PI*2,n=Math.random()*2-1,i=Math.sqrt(1-n*n);return this.x=i*Math.cos(t),this.y=n,this.z=i*Math.sin(t),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z}};md.prototype.isVector3=!0;var k=md,du=new k,Wp=new Wn,gd=class gd{constructor(t,n,i,s,r,o,a,c,l){this.elements=[1,0,0,0,1,0,0,0,1],t!==void 0&&this.set(t,n,i,s,r,o,a,c,l)}set(t,n,i,s,r,o,a,c,l){let h=this.elements;return h[0]=t,h[1]=s,h[2]=a,h[3]=n,h[4]=r,h[5]=c,h[6]=i,h[7]=o,h[8]=l,this}identity(){return this.set(1,0,0,0,1,0,0,0,1),this}copy(t){let n=this.elements,i=t.elements;return n[0]=i[0],n[1]=i[1],n[2]=i[2],n[3]=i[3],n[4]=i[4],n[5]=i[5],n[6]=i[6],n[7]=i[7],n[8]=i[8],this}extractBasis(t,n,i){return t.setFromMatrix3Column(this,0),n.setFromMatrix3Column(this,1),i.setFromMatrix3Column(this,2),this}setFromMatrix4(t){let n=t.elements;return this.set(n[0],n[4],n[8],n[1],n[5],n[9],n[2],n[6],n[10]),this}multiply(t){return this.multiplyMatrices(this,t)}premultiply(t){return this.multiplyMatrices(t,this)}multiplyMatrices(t,n){let i=t.elements,s=n.elements,r=this.elements,o=i[0],a=i[3],c=i[6],l=i[1],h=i[4],d=i[7],u=i[2],f=i[5],g=i[8],_=s[0],p=s[3],m=s[6],M=s[1],A=s[4],v=s[7],E=s[2],b=s[5],w=s[8];return r[0]=o*_+a*M+c*E,r[3]=o*p+a*A+c*b,r[6]=o*m+a*v+c*w,r[1]=l*_+h*M+d*E,r[4]=l*p+h*A+d*b,r[7]=l*m+h*v+d*w,r[2]=u*_+f*M+g*E,r[5]=u*p+f*A+g*b,r[8]=u*m+f*v+g*w,this}multiplyScalar(t){let n=this.elements;return n[0]*=t,n[3]*=t,n[6]*=t,n[1]*=t,n[4]*=t,n[7]*=t,n[2]*=t,n[5]*=t,n[8]*=t,this}determinant(){let t=this.elements,n=t[0],i=t[1],s=t[2],r=t[3],o=t[4],a=t[5],c=t[6],l=t[7],h=t[8];return n*o*h-n*a*l-i*r*h+i*a*c+s*r*l-s*o*c}invert(){let t=this.elements,n=t[0],i=t[1],s=t[2],r=t[3],o=t[4],a=t[5],c=t[6],l=t[7],h=t[8],d=h*o-a*l,u=a*c-h*r,f=l*r-o*c,g=n*d+i*u+s*f;if(g===0)return this.set(0,0,0,0,0,0,0,0,0);let _=1/g;return t[0]=d*_,t[1]=(s*l-h*i)*_,t[2]=(a*i-s*o)*_,t[3]=u*_,t[4]=(h*n-s*c)*_,t[5]=(s*r-a*n)*_,t[6]=f*_,t[7]=(i*c-l*n)*_,t[8]=(o*n-i*r)*_,this}transpose(){let t,n=this.elements;return t=n[1],n[1]=n[3],n[3]=t,t=n[2],n[2]=n[6],n[6]=t,t=n[5],n[5]=n[7],n[7]=t,this}getNormalMatrix(t){return this.setFromMatrix4(t).invert().transpose()}transposeIntoArray(t){let n=this.elements;return t[0]=n[0],t[1]=n[3],t[2]=n[6],t[3]=n[1],t[4]=n[4],t[5]=n[7],t[6]=n[2],t[7]=n[5],t[8]=n[8],this}setUvTransform(t,n,i,s,r,o,a){let c=Math.cos(r),l=Math.sin(r);return this.set(i*c,i*l,-i*(c*o+l*a)+o+t,-s*l,s*c,-s*(-l*o+c*a)+a+n,0,0,1),this}scale(t,n){return Js("Matrix3: .scale() is deprecated. Use .makeScale() instead."),this.premultiply(fu.makeScale(t,n)),this}rotate(t){return Js("Matrix3: .rotate() is deprecated. Use .makeRotation() instead."),this.premultiply(fu.makeRotation(-t)),this}translate(t,n){return Js("Matrix3: .translate() is deprecated. Use .makeTranslation() instead."),this.premultiply(fu.makeTranslation(t,n)),this}makeTranslation(t,n){return t.isVector2?this.set(1,0,t.x,0,1,t.y,0,0,1):this.set(1,0,t,0,1,n,0,0,1),this}makeRotation(t){let n=Math.cos(t),i=Math.sin(t);return this.set(n,-i,0,i,n,0,0,0,1),this}makeScale(t,n){return this.set(t,0,0,0,n,0,0,0,1),this}equals(t){let n=this.elements,i=t.elements;for(let s=0;s<9;s++)if(n[s]!==i[s])return!1;return!0}fromArray(t,n=0){for(let i=0;i<9;i++)this.elements[i]=t[i+n];return this}toArray(t=[],n=0){let i=this.elements;return t[n]=i[0],t[n+1]=i[1],t[n+2]=i[2],t[n+3]=i[3],t[n+4]=i[4],t[n+5]=i[5],t[n+6]=i[6],t[n+7]=i[7],t[n+8]=i[8],t}clone(){return new this.constructor().fromArray(this.elements)}};gd.prototype.isMatrix3=!0;var zt=gd,fu=new zt,Xp=new zt().set(.4123908,.3575843,.1804808,.212639,.7151687,.0721923,.0193308,.1191948,.9505322),Yp=new zt().set(3.2409699,-1.5373832,-.4986108,-.9692436,1.8759675,.0415551,.0556301,-.203977,1.0569715);function _y(){let e={enabled:!0,workingColorSpace:$o,spaces:{},convert:function(s,r,o){return this.enabled===!1||r===o||!r||!o||(this.spaces[r].transfer===me&&(s.r=ji(s.r),s.g=ji(s.g),s.b=ji(s.b)),this.spaces[r].primaries!==this.spaces[o].primaries&&(s.applyMatrix3(this.spaces[r].toXYZ),s.applyMatrix3(this.spaces[o].fromXYZ)),this.spaces[o].transfer===me&&(s.r=Xr(s.r),s.g=Xr(s.g),s.b=Xr(s.b))),s},workingToColorSpace:function(s,r){return this.convert(s,this.workingColorSpace,r)},colorSpaceToWorking:function(s,r){return this.convert(s,r,this.workingColorSpace)},getPrimaries:function(s){return this.spaces[s].primaries},getTransfer:function(s){return s===Qi?qo:this.spaces[s].transfer},getToneMappingMode:function(s){return this.spaces[s].outputColorSpaceConfig.toneMappingMode||"standard"},getLuminanceCoefficients:function(s,r=this.workingColorSpace){return s.fromArray(this.spaces[r].luminanceCoefficients)},define:function(s){Object.assign(this.spaces,s)},_getMatrix:function(s,r,o){return s.copy(this.spaces[r].toXYZ).multiply(this.spaces[o].fromXYZ)},_getDrawingBufferColorSpace:function(s){return this.spaces[s].outputColorSpaceConfig.drawingBufferColorSpace},_getUnpackColorSpace:function(s=this.workingColorSpace){return this.spaces[s].workingColorSpaceConfig.unpackColorSpace},fromWorkingColorSpace:function(s,r){return Js("ColorManagement: .fromWorkingColorSpace() has been renamed to .workingToColorSpace()."),e.workingToColorSpace(s,r)},toWorkingColorSpace:function(s,r){return Js("ColorManagement: .toWorkingColorSpace() has been renamed to .colorSpaceToWorking()."),e.colorSpaceToWorking(s,r)}},t=[.64,.33,.3,.6,.15,.06],n=[.2126,.7152,.0722],i=[.3127,.329];return e.define({[$o]:{primaries:t,whitePoint:i,transfer:qo,toXYZ:Xp,fromXYZ:Yp,luminanceCoefficients:n,workingColorSpaceConfig:{unpackColorSpace:ln},outputColorSpaceConfig:{drawingBufferColorSpace:ln}},[ln]:{primaries:t,whitePoint:i,transfer:me,toXYZ:Xp,fromXYZ:Yp,luminanceCoefficients:n,outputColorSpaceConfig:{drawingBufferColorSpace:ln}}}),e}var Qt=_y();function ji(e){return e<.04045?e*.0773993808:Math.pow(e*.9478672986+.0521327014,2.4)}function Xr(e){return e<.0031308?e*12.92:1.055*Math.pow(e,.41666)-.055}var Pr,Ic=class{static getDataURL(t,n="image/png"){if(/^data:/i.test(t.src)||typeof HTMLCanvasElement>"u")return t.src;let i;if(t instanceof HTMLCanvasElement)i=t;else{Pr===void 0&&(Pr=Ko("canvas")),Pr.width=t.width,Pr.height=t.height;let s=Pr.getContext("2d");t instanceof ImageData?s.putImageData(t,0,0):s.drawImage(t,0,0,t.width,t.height),i=Pr}return i.toDataURL(n)}static sRGBToLinear(t){if(typeof HTMLImageElement<"u"&&t instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&t instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&t instanceof ImageBitmap){let n=Ko("canvas");n.width=t.width,n.height=t.height;let i=n.getContext("2d");i.drawImage(t,0,0,t.width,t.height);let s=i.getImageData(0,0,t.width,t.height),r=s.data;for(let o=0;o<r.length;o++)r[o]=ji(r[o]/255)*255;return i.putImageData(s,0,0),n}else if(t.data){let n=t.data.slice(0);for(let i=0;i<n.length;i++)n instanceof Uint8Array||n instanceof Uint8ClampedArray?n[i]=Math.floor(ji(n[i]/255)*255):n[i]=ji(n[i]);return{data:n,width:t.width,height:t.height}}else return Ot("ImageUtils.sRGBToLinear(): Unsupported image type. No color space conversion applied."),t}},xy=0,Zr=class{constructor(t=null){this.isTextureSource=!0,Object.defineProperty(this,"id",{value:xy++}),this.uuid=co(),this.data=t,this.dataReady=!0,this.version=0}getSize(t){let n=this.data;return typeof HTMLVideoElement<"u"&&n instanceof HTMLVideoElement?t.set(n.videoWidth,n.videoHeight,0):typeof VideoFrame<"u"&&n instanceof VideoFrame?t.set(n.displayWidth,n.displayHeight,0):n!==null?t.set(n.width,n.height,n.depth||0):t.set(0,0,0),t}set needsUpdate(t){t===!0&&this.version++}toJSON(t){let n=t===void 0||typeof t=="string";if(!n&&t.images[this.uuid]!==void 0)return t.images[this.uuid];let i={uuid:this.uuid,url:""},s=this.data;if(s!==null){let r;if(Array.isArray(s)){r=[];for(let o=0,a=s.length;o<a;o++)s[o].isDataTexture?r.push(pu(s[o].image)):r.push(pu(s[o]))}else r=pu(s);i.url=r}return n||(t.images[this.uuid]=i),i}};function pu(e){return typeof HTMLImageElement<"u"&&e instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&e instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&e instanceof ImageBitmap?Ic.getDataURL(e):e.data?{data:Array.from(e.data),width:e.width,height:e.height,type:e.data.constructor.name}:(Ot("Texture: Unable to serialize Texture."),{})}var yy=0,mu=new k,An=class e extends gi{constructor(t=e.DEFAULT_IMAGE,n=e.DEFAULT_MAPPING,i=Hn,s=Hn,r=un,o=Pi,a=ii,c=Pn,l=e.DEFAULT_ANISOTROPY,h=Qi){super(),this.isTexture=!0,Object.defineProperty(this,"id",{value:yy++}),this.uuid=co(),this.name="",this.source=new Zr(t),this.mipmaps=[],this.mapping=n,this.channel=0,this.wrapS=i,this.wrapT=s,this.magFilter=r,this.minFilter=o,this.anisotropy=l,this.format=a,this.internalFormat=null,this.type=c,this.offset=new kt(0,0),this.repeat=new kt(1,1),this.center=new kt(0,0),this.rotation=0,this.matrixAutoUpdate=!0,this.matrix=new zt,this.generateMipmaps=!0,this.premultiplyAlpha=!1,this.flipY=!0,this.unpackAlignment=4,this.colorSpace=h,this.userData={},this.updateRanges=[],this.version=0,this.onUpdate=null,this.renderTarget=null,this.isRenderTargetTexture=!1,this.isArrayTexture=!!(t&&t.depth&&t.depth>1),this.pmremVersion=0,this.normalized=!1}get width(){return this.source.getSize(mu).x}get height(){return this.source.getSize(mu).y}get depth(){return this.source.getSize(mu).z}get image(){return this.source.data}set image(t){this.source.data=t}updateMatrix(){this.matrix.setUvTransform(this.offset.x,this.offset.y,this.repeat.x,this.repeat.y,this.rotation,this.center.x,this.center.y)}addUpdateRange(t,n){this.updateRanges.push({start:t,count:n})}clearUpdateRanges(){this.updateRanges.length=0}clone(){return new this.constructor().copy(this)}copy(t){return this.name=t.name,this.source=t.source,this.mipmaps=t.mipmaps.slice(0),this.mapping=t.mapping,this.channel=t.channel,this.wrapS=t.wrapS,this.wrapT=t.wrapT,this.magFilter=t.magFilter,this.minFilter=t.minFilter,this.anisotropy=t.anisotropy,this.format=t.format,this.internalFormat=t.internalFormat,this.type=t.type,this.normalized=t.normalized,this.offset.copy(t.offset),this.repeat.copy(t.repeat),this.center.copy(t.center),this.rotation=t.rotation,this.matrixAutoUpdate=t.matrixAutoUpdate,this.matrix.copy(t.matrix),this.generateMipmaps=t.generateMipmaps,this.premultiplyAlpha=t.premultiplyAlpha,this.flipY=t.flipY,this.unpackAlignment=t.unpackAlignment,this.colorSpace=t.colorSpace,this.renderTarget=t.renderTarget,this.isRenderTargetTexture=t.isRenderTargetTexture,this.isArrayTexture=t.isArrayTexture,this.userData=JSON.parse(JSON.stringify(t.userData)),this.needsUpdate=!0,this}setValues(t){for(let n in t){let i=t[n];if(i===void 0){Ot(`Texture.setValues(): parameter '${n}' has value of undefined.`);continue}let s=this[n];if(s===void 0){Ot(`Texture.setValues(): property '${n}' does not exist.`);continue}s&&i&&s.isVector2&&i.isVector2||s&&i&&s.isVector3&&i.isVector3||s&&i&&s.isMatrix3&&i.isMatrix3?s.copy(i):this[n]=i}}toJSON(t){let n=t===void 0||typeof t=="string";if(!n&&t.textures[this.uuid]!==void 0)return t.textures[this.uuid];let i={metadata:{version:4.7,type:"Texture",generator:"Texture.toJSON"},uuid:this.uuid,name:this.name,image:this.source.toJSON(t).uuid,mapping:this.mapping,channel:this.channel,repeat:[this.repeat.x,this.repeat.y],offset:[this.offset.x,this.offset.y],center:[this.center.x,this.center.y],rotation:this.rotation,wrap:[this.wrapS,this.wrapT],format:this.format,internalFormat:this.internalFormat,type:this.type,normalized:this.normalized,colorSpace:this.colorSpace,minFilter:this.minFilter,magFilter:this.magFilter,anisotropy:this.anisotropy,flipY:this.flipY,generateMipmaps:this.generateMipmaps,premultiplyAlpha:this.premultiplyAlpha,unpackAlignment:this.unpackAlignment};return Object.keys(this.userData).length>0&&(i.userData=this.userData),n||(t.textures[this.uuid]=i),i}dispose(){this.dispatchEvent({type:"dispose"})}transformUv(t){if(this.mapping!==Qu)return t;if(t.applyMatrix3(this.matrix),t.x<0||t.x>1)switch(this.wrapS){case wc:t.x=t.x-Math.floor(t.x);break;case Hn:t.x=t.x<0?0:1;break;case Rc:Math.abs(Math.floor(t.x)%2)===1?t.x=Math.ceil(t.x)-t.x:t.x=t.x-Math.floor(t.x);break}if(t.y<0||t.y>1)switch(this.wrapT){case wc:t.y=t.y-Math.floor(t.y);break;case Hn:t.y=t.y<0?0:1;break;case Rc:Math.abs(Math.floor(t.y)%2)===1?t.y=Math.ceil(t.y)-t.y:t.y=t.y-Math.floor(t.y);break}return this.flipY&&(t.y=1-t.y),t}set needsUpdate(t){t===!0&&(this.version++,this.source.needsUpdate=!0)}set needsPMREMUpdate(t){t===!0&&this.pmremVersion++}};An.DEFAULT_IMAGE=null;An.DEFAULT_MAPPING=Qu;An.DEFAULT_ANISOTROPY=1;var _d=class _d{constructor(t=0,n=0,i=0,s=1){this.x=t,this.y=n,this.z=i,this.w=s}get width(){return this.z}set width(t){this.z=t}get height(){return this.w}set height(t){this.w=t}set(t,n,i,s){return this.x=t,this.y=n,this.z=i,this.w=s,this}setScalar(t){return this.x=t,this.y=t,this.z=t,this.w=t,this}setX(t){return this.x=t,this}setY(t){return this.y=t,this}setZ(t){return this.z=t,this}setW(t){return this.w=t,this}setComponent(t,n){switch(t){case 0:this.x=n;break;case 1:this.y=n;break;case 2:this.z=n;break;case 3:this.w=n;break;default:throw new Error("THREE.Vector4: index is out of range: "+t)}return this}getComponent(t){switch(t){case 0:return this.x;case 1:return this.y;case 2:return this.z;case 3:return this.w;default:throw new Error("THREE.Vector4: index is out of range: "+t)}}clone(){return new this.constructor(this.x,this.y,this.z,this.w)}copy(t){return this.x=t.x,this.y=t.y,this.z=t.z,this.w=t.w!==void 0?t.w:1,this}add(t){return this.x+=t.x,this.y+=t.y,this.z+=t.z,this.w+=t.w,this}addScalar(t){return this.x+=t,this.y+=t,this.z+=t,this.w+=t,this}addVectors(t,n){return this.x=t.x+n.x,this.y=t.y+n.y,this.z=t.z+n.z,this.w=t.w+n.w,this}addScaledVector(t,n){return this.x+=t.x*n,this.y+=t.y*n,this.z+=t.z*n,this.w+=t.w*n,this}sub(t){return this.x-=t.x,this.y-=t.y,this.z-=t.z,this.w-=t.w,this}subScalar(t){return this.x-=t,this.y-=t,this.z-=t,this.w-=t,this}subVectors(t,n){return this.x=t.x-n.x,this.y=t.y-n.y,this.z=t.z-n.z,this.w=t.w-n.w,this}multiply(t){return this.x*=t.x,this.y*=t.y,this.z*=t.z,this.w*=t.w,this}multiplyScalar(t){return this.x*=t,this.y*=t,this.z*=t,this.w*=t,this}applyMatrix4(t){let n=this.x,i=this.y,s=this.z,r=this.w,o=t.elements;return this.x=o[0]*n+o[4]*i+o[8]*s+o[12]*r,this.y=o[1]*n+o[5]*i+o[9]*s+o[13]*r,this.z=o[2]*n+o[6]*i+o[10]*s+o[14]*r,this.w=o[3]*n+o[7]*i+o[11]*s+o[15]*r,this}divide(t){return this.x/=t.x,this.y/=t.y,this.z/=t.z,this.w/=t.w,this}divideScalar(t){return this.multiplyScalar(1/t)}setAxisAngleFromQuaternion(t){this.w=2*Math.acos(t.w);let n=Math.sqrt(1-t.w*t.w);return n<1e-4?(this.x=1,this.y=0,this.z=0):(this.x=t.x/n,this.y=t.y/n,this.z=t.z/n),this}setAxisAngleFromRotationMatrix(t){let n,i,s,r,c=t.elements,l=c[0],h=c[4],d=c[8],u=c[1],f=c[5],g=c[9],_=c[2],p=c[6],m=c[10];if(Math.abs(h-u)<.01&&Math.abs(d-_)<.01&&Math.abs(g-p)<.01){if(Math.abs(h+u)<.1&&Math.abs(d+_)<.1&&Math.abs(g+p)<.1&&Math.abs(l+f+m-3)<.1)return this.set(1,0,0,0),this;n=Math.PI;let A=(l+1)/2,v=(f+1)/2,E=(m+1)/2,b=(h+u)/4,w=(d+_)/4,y=(g+p)/4;return A>v&&A>E?A<.01?(i=0,s=.707106781,r=.707106781):(i=Math.sqrt(A),s=b/i,r=w/i):v>E?v<.01?(i=.707106781,s=0,r=.707106781):(s=Math.sqrt(v),i=b/s,r=y/s):E<.01?(i=.707106781,s=.707106781,r=0):(r=Math.sqrt(E),i=w/r,s=y/r),this.set(i,s,r,n),this}let M=Math.sqrt((p-g)*(p-g)+(d-_)*(d-_)+(u-h)*(u-h));return Math.abs(M)<.001&&(M=1),this.x=(p-g)/M,this.y=(d-_)/M,this.z=(u-h)/M,this.w=Math.acos((l+f+m-1)/2),this}setFromMatrixPosition(t){let n=t.elements;return this.x=n[12],this.y=n[13],this.z=n[14],this.w=n[15],this}min(t){return this.x=Math.min(this.x,t.x),this.y=Math.min(this.y,t.y),this.z=Math.min(this.z,t.z),this.w=Math.min(this.w,t.w),this}max(t){return this.x=Math.max(this.x,t.x),this.y=Math.max(this.y,t.y),this.z=Math.max(this.z,t.z),this.w=Math.max(this.w,t.w),this}clamp(t,n){return this.x=$t(this.x,t.x,n.x),this.y=$t(this.y,t.y,n.y),this.z=$t(this.z,t.z,n.z),this.w=$t(this.w,t.w,n.w),this}clampScalar(t,n){return this.x=$t(this.x,t,n),this.y=$t(this.y,t,n),this.z=$t(this.z,t,n),this.w=$t(this.w,t,n),this}clampLength(t,n){let i=this.length();return this.divideScalar(i||1).multiplyScalar($t(i,t,n))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this.w=Math.floor(this.w),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this.w=Math.ceil(this.w),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this.w=Math.round(this.w),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this.w=Math.trunc(this.w),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this.w=-this.w,this}dot(t){return this.x*t.x+this.y*t.y+this.z*t.z+this.w*t.w}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)+Math.abs(this.w)}normalize(){return this.divideScalar(this.length()||1)}setLength(t){return this.normalize().multiplyScalar(t)}lerp(t,n){return this.x+=(t.x-this.x)*n,this.y+=(t.y-this.y)*n,this.z+=(t.z-this.z)*n,this.w+=(t.w-this.w)*n,this}lerpVectors(t,n,i){return this.x=t.x+(n.x-t.x)*i,this.y=t.y+(n.y-t.y)*i,this.z=t.z+(n.z-t.z)*i,this.w=t.w+(n.w-t.w)*i,this}equals(t){return t.x===this.x&&t.y===this.y&&t.z===this.z&&t.w===this.w}fromArray(t,n=0){return this.x=t[n],this.y=t[n+1],this.z=t[n+2],this.w=t[n+3],this}toArray(t=[],n=0){return t[n]=this.x,t[n+1]=this.y,t[n+2]=this.z,t[n+3]=this.w,t}fromBufferAttribute(t,n){return this.x=t.getX(n),this.y=t.getY(n),this.z=t.getZ(n),this.w=t.getW(n),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this.w=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z,yield this.w}};_d.prototype.isVector4=!0;var Pe=_d,Pc=class extends gi{constructor(t=1,n=1,i={}){super(),i=Object.assign({generateMipmaps:!1,internalFormat:null,minFilter:un,depthBuffer:!0,stencilBuffer:!1,resolveColorBuffer:!0,resolveDepthBuffer:!0,resolveStencilBuffer:!0,storeMultisampledColorBuffer:!0,storeMultisampledDepthBuffer:!0,storeMultisampledStencilBuffer:!0,depthTexture:null,samples:0,count:1,depth:1,multiview:!1,useArrayDepthTexture:!1},i),this.isRenderTarget=!0,this.width=t,this.height=n,this.depth=i.depth,this.scissor=new Pe(0,0,t,n),this.scissorTest=!1,this.viewport=new Pe(0,0,t,n),this.textures=[];let s={width:t,height:n,depth:i.depth},r=new An(s),o=i.count;for(let a=0;a<o;a++)this.textures[a]=r.clone(),this.textures[a].isRenderTargetTexture=!0,this.textures[a].renderTarget=this;this._setTextureOptions(i),this.depthBuffer=i.depthBuffer,this.stencilBuffer=i.stencilBuffer,this.resolveColorBuffer=i.resolveColorBuffer,this.resolveDepthBuffer=i.resolveDepthBuffer,this.resolveStencilBuffer=i.resolveStencilBuffer,this.storeMultisampledColorBuffer=i.storeMultisampledColorBuffer,this.storeMultisampledDepthBuffer=i.storeMultisampledDepthBuffer,this.storeMultisampledStencilBuffer=i.storeMultisampledStencilBuffer,this._depthTexture=null,this.depthTexture=i.depthTexture,this.samples=i.samples,this.multiview=i.multiview,this.useArrayDepthTexture=i.useArrayDepthTexture}_setTextureOptions(t={}){let n={minFilter:un,generateMipmaps:!1,flipY:!1,internalFormat:null};t.mapping!==void 0&&(n.mapping=t.mapping),t.wrapS!==void 0&&(n.wrapS=t.wrapS),t.wrapT!==void 0&&(n.wrapT=t.wrapT),t.wrapR!==void 0&&(n.wrapR=t.wrapR),t.magFilter!==void 0&&(n.magFilter=t.magFilter),t.minFilter!==void 0&&(n.minFilter=t.minFilter),t.format!==void 0&&(n.format=t.format),t.type!==void 0&&(n.type=t.type),t.anisotropy!==void 0&&(n.anisotropy=t.anisotropy),t.colorSpace!==void 0&&(n.colorSpace=t.colorSpace),t.flipY!==void 0&&(n.flipY=t.flipY),t.generateMipmaps!==void 0&&(n.generateMipmaps=t.generateMipmaps),t.internalFormat!==void 0&&(n.internalFormat=t.internalFormat);for(let i=0;i<this.textures.length;i++)this.textures[i].setValues(n)}get texture(){return this.textures[0]}set texture(t){this.textures[0]=t}set depthTexture(t){this._depthTexture!==null&&this._depthTexture.renderTarget===this&&(this._depthTexture.renderTarget=null),t!==null&&t.renderTarget===null&&(t.renderTarget=this),this._depthTexture=t}get depthTexture(){return this._depthTexture}setSize(t,n,i=1){if(this.width!==t||this.height!==n||this.depth!==i){this.width=t,this.height=n,this.depth=i;for(let s=0,r=this.textures.length;s<r;s++)this.textures[s].image.width=t,this.textures[s].image.height=n,this.textures[s].image.depth=i,this.textures[s].isData3DTexture!==!0&&(this.textures[s].isArrayTexture=this.textures[s].image.depth>1);this.dispose()}this.viewport.set(0,0,t,n),this.scissor.set(0,0,t,n)}clone(){return new this.constructor().copy(this)}copy(t){this.width=t.width,this.height=t.height,this.depth=t.depth,this.scissor.copy(t.scissor),this.scissorTest=t.scissorTest,this.viewport.copy(t.viewport),this.textures.length=0;for(let n=0,i=t.textures.length;n<i;n++){this.textures[n]=t.textures[n].clone(),this.textures[n].isRenderTargetTexture=!0,this.textures[n].renderTarget=this;let s=Object.assign({},t.textures[n].image);this.textures[n].source=new Zr(s)}if(this.depthBuffer=t.depthBuffer,this.stencilBuffer=t.stencilBuffer,this.resolveColorBuffer=t.resolveColorBuffer,this.resolveDepthBuffer=t.resolveDepthBuffer,this.resolveStencilBuffer=t.resolveStencilBuffer,this.storeMultisampledColorBuffer=t.storeMultisampledColorBuffer,this.storeMultisampledDepthBuffer=t.storeMultisampledDepthBuffer,this.storeMultisampledStencilBuffer=t.storeMultisampledStencilBuffer,t.depthTexture!==null)if(t.depthTexture.renderTarget===t){let n=t.depthTexture.clone();n.renderTarget=null,this.depthTexture=n}else this.depthTexture=t.depthTexture;return this.samples=t.samples,this.multiview=t.multiview,this.useArrayDepthTexture=t.useArrayDepthTexture,this}dispose(){this.dispatchEvent({type:"dispose"})}},In=class extends Pc{constructor(t=1,n=1,i={}){super(t,n,i),this.isWebGLRenderTarget=!0}},Zo=class extends An{constructor(t=null,n=1,i=1,s=1){super(null),this.isDataArrayTexture=!0,this.image={data:t,width:n,height:i,depth:s},this.magFilter=cn,this.minFilter=cn,this.wrapR=Hn,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1,this.layerUpdates=new Set}copy(t){return super.copy(t),this.wrapR=t.wrapR,this}addLayerUpdate(t){this.layerUpdates.add(t)}clearLayerUpdates(){this.layerUpdates.clear()}};var Lc=class extends An{constructor(t=null,n=1,i=1,s=1){super(null),this.isData3DTexture=!0,this.image={data:t,width:n,height:i,depth:s},this.magFilter=cn,this.minFilter=cn,this.wrapR=Hn,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}copy(t){return super.copy(t),this.wrapR=t.wrapR,this}};var Jc=class Jc{constructor(t,n,i,s,r,o,a,c,l,h,d,u,f,g,_,p){this.elements=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1],t!==void 0&&this.set(t,n,i,s,r,o,a,c,l,h,d,u,f,g,_,p)}set(t,n,i,s,r,o,a,c,l,h,d,u,f,g,_,p){let m=this.elements;return m[0]=t,m[4]=n,m[8]=i,m[12]=s,m[1]=r,m[5]=o,m[9]=a,m[13]=c,m[2]=l,m[6]=h,m[10]=d,m[14]=u,m[3]=f,m[7]=g,m[11]=_,m[15]=p,this}identity(){return this.set(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1),this}clone(){return new Jc().fromArray(this.elements)}copy(t){let n=this.elements,i=t.elements;return n[0]=i[0],n[1]=i[1],n[2]=i[2],n[3]=i[3],n[4]=i[4],n[5]=i[5],n[6]=i[6],n[7]=i[7],n[8]=i[8],n[9]=i[9],n[10]=i[10],n[11]=i[11],n[12]=i[12],n[13]=i[13],n[14]=i[14],n[15]=i[15],this}copyPosition(t){let n=this.elements,i=t.elements;return n[12]=i[12],n[13]=i[13],n[14]=i[14],this}setFromMatrix3(t){let n=t.elements;return this.set(n[0],n[3],n[6],0,n[1],n[4],n[7],0,n[2],n[5],n[8],0,0,0,0,1),this}extractBasis(t,n,i){return this.determinantAffine()===0?(t.set(1,0,0),n.set(0,1,0),i.set(0,0,1),this):(t.setFromMatrixColumn(this,0),n.setFromMatrixColumn(this,1),i.setFromMatrixColumn(this,2),this)}makeBasis(t,n,i){return this.set(t.x,n.x,i.x,0,t.y,n.y,i.y,0,t.z,n.z,i.z,0,0,0,0,1),this}extractRotation(t){if(t.determinantAffine()===0)return this.identity();let n=this.elements,i=t.elements,s=1/Lr.setFromMatrixColumn(t,0).length(),r=1/Lr.setFromMatrixColumn(t,1).length(),o=1/Lr.setFromMatrixColumn(t,2).length();return n[0]=i[0]*s,n[1]=i[1]*s,n[2]=i[2]*s,n[3]=0,n[4]=i[4]*r,n[5]=i[5]*r,n[6]=i[6]*r,n[7]=0,n[8]=i[8]*o,n[9]=i[9]*o,n[10]=i[10]*o,n[11]=0,n[12]=0,n[13]=0,n[14]=0,n[15]=1,this}makeRotationFromEuler(t){let n=this.elements,i=t.x,s=t.y,r=t.z,o=Math.cos(i),a=Math.sin(i),c=Math.cos(s),l=Math.sin(s),h=Math.cos(r),d=Math.sin(r);if(t.order==="XYZ"){let u=o*h,f=o*d,g=a*h,_=a*d;n[0]=c*h,n[4]=-c*d,n[8]=l,n[1]=f+g*l,n[5]=u-_*l,n[9]=-a*c,n[2]=_-u*l,n[6]=g+f*l,n[10]=o*c}else if(t.order==="YXZ"){let u=c*h,f=c*d,g=l*h,_=l*d;n[0]=u+_*a,n[4]=g*a-f,n[8]=o*l,n[1]=o*d,n[5]=o*h,n[9]=-a,n[2]=f*a-g,n[6]=_+u*a,n[10]=o*c}else if(t.order==="ZXY"){let u=c*h,f=c*d,g=l*h,_=l*d;n[0]=u-_*a,n[4]=-o*d,n[8]=g+f*a,n[1]=f+g*a,n[5]=o*h,n[9]=_-u*a,n[2]=-o*l,n[6]=a,n[10]=o*c}else if(t.order==="ZYX"){let u=o*h,f=o*d,g=a*h,_=a*d;n[0]=c*h,n[4]=g*l-f,n[8]=u*l+_,n[1]=c*d,n[5]=_*l+u,n[9]=f*l-g,n[2]=-l,n[6]=a*c,n[10]=o*c}else if(t.order==="YZX"){let u=o*c,f=o*l,g=a*c,_=a*l;n[0]=c*h,n[4]=_-u*d,n[8]=g*d+f,n[1]=d,n[5]=o*h,n[9]=-a*h,n[2]=-l*h,n[6]=f*d+g,n[10]=u-_*d}else if(t.order==="XZY"){let u=o*c,f=o*l,g=a*c,_=a*l;n[0]=c*h,n[4]=-d,n[8]=l*h,n[1]=u*d+_,n[5]=o*h,n[9]=f*d-g,n[2]=g*d-f,n[6]=a*h,n[10]=_*d+u}return n[3]=0,n[7]=0,n[11]=0,n[12]=0,n[13]=0,n[14]=0,n[15]=1,this}makeRotationFromQuaternion(t){return this.compose(vy,t,Sy)}lookAt(t,n,i){let s=this.elements;return zn.subVectors(t,n),zn.lengthSq()===0&&(zn.z=1),zn.normalize(),gs.crossVectors(i,zn),gs.lengthSq()===0&&(Math.abs(i.z)===1?zn.x+=1e-4:zn.z+=1e-4,zn.normalize(),gs.crossVectors(i,zn)),gs.normalize(),Qa.crossVectors(zn,gs),s[0]=gs.x,s[4]=Qa.x,s[8]=zn.x,s[1]=gs.y,s[5]=Qa.y,s[9]=zn.y,s[2]=gs.z,s[6]=Qa.z,s[10]=zn.z,this}multiply(t){return this.multiplyMatrices(this,t)}premultiply(t){return this.multiplyMatrices(t,this)}multiplyMatrices(t,n){let i=t.elements,s=n.elements,r=this.elements,o=i[0],a=i[4],c=i[8],l=i[12],h=i[1],d=i[5],u=i[9],f=i[13],g=i[2],_=i[6],p=i[10],m=i[14],M=i[3],A=i[7],v=i[11],E=i[15],b=s[0],w=s[4],y=s[8],T=s[12],C=s[1],P=s[5],U=s[9],O=s[13],I=s[2],F=s[6],W=s[10],$=s[14],tt=s[3],X=s[7],j=s[11],Y=s[15];return r[0]=o*b+a*C+c*I+l*tt,r[4]=o*w+a*P+c*F+l*X,r[8]=o*y+a*U+c*W+l*j,r[12]=o*T+a*O+c*$+l*Y,r[1]=h*b+d*C+u*I+f*tt,r[5]=h*w+d*P+u*F+f*X,r[9]=h*y+d*U+u*W+f*j,r[13]=h*T+d*O+u*$+f*Y,r[2]=g*b+_*C+p*I+m*tt,r[6]=g*w+_*P+p*F+m*X,r[10]=g*y+_*U+p*W+m*j,r[14]=g*T+_*O+p*$+m*Y,r[3]=M*b+A*C+v*I+E*tt,r[7]=M*w+A*P+v*F+E*X,r[11]=M*y+A*U+v*W+E*j,r[15]=M*T+A*O+v*$+E*Y,this}multiplyScalar(t){let n=this.elements;return n[0]*=t,n[4]*=t,n[8]*=t,n[12]*=t,n[1]*=t,n[5]*=t,n[9]*=t,n[13]*=t,n[2]*=t,n[6]*=t,n[10]*=t,n[14]*=t,n[3]*=t,n[7]*=t,n[11]*=t,n[15]*=t,this}determinant(){let t=this.elements,n=t[0],i=t[4],s=t[8],r=t[12],o=t[1],a=t[5],c=t[9],l=t[13],h=t[2],d=t[6],u=t[10],f=t[14],g=t[3],_=t[7],p=t[11],m=t[15],M=c*f-l*u,A=a*f-l*d,v=a*u-c*d,E=o*f-l*h,b=o*u-c*h,w=o*d-a*h;return n*(_*M-p*A+m*v)-i*(g*M-p*E+m*b)+s*(g*A-_*E+m*w)-r*(g*v-_*b+p*w)}determinantAffine(){let t=this.elements,n=t[0],i=t[4],s=t[8],r=t[1],o=t[5],a=t[9],c=t[2],l=t[6],h=t[10];return n*(o*h-a*l)-i*(r*h-a*c)+s*(r*l-o*c)}transpose(){let t=this.elements,n;return n=t[1],t[1]=t[4],t[4]=n,n=t[2],t[2]=t[8],t[8]=n,n=t[6],t[6]=t[9],t[9]=n,n=t[3],t[3]=t[12],t[12]=n,n=t[7],t[7]=t[13],t[13]=n,n=t[11],t[11]=t[14],t[14]=n,this}setPosition(t,n,i){let s=this.elements;return t.isVector3?(s[12]=t.x,s[13]=t.y,s[14]=t.z):(s[12]=t,s[13]=n,s[14]=i),this}invert(){let t=this.elements,n=t[0],i=t[1],s=t[2],r=t[3],o=t[4],a=t[5],c=t[6],l=t[7],h=t[8],d=t[9],u=t[10],f=t[11],g=t[12],_=t[13],p=t[14],m=t[15],M=n*a-i*o,A=n*c-s*o,v=n*l-r*o,E=i*c-s*a,b=i*l-r*a,w=s*l-r*c,y=h*_-d*g,T=h*p-u*g,C=h*m-f*g,P=d*p-u*_,U=d*m-f*_,O=u*m-f*p,I=M*O-A*U+v*P+E*C-b*T+w*y;if(I===0)return this.set(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0);let F=1/I;return t[0]=(a*O-c*U+l*P)*F,t[1]=(s*U-i*O-r*P)*F,t[2]=(_*w-p*b+m*E)*F,t[3]=(u*b-d*w-f*E)*F,t[4]=(c*C-o*O-l*T)*F,t[5]=(n*O-s*C+r*T)*F,t[6]=(p*v-g*w-m*A)*F,t[7]=(h*w-u*v+f*A)*F,t[8]=(o*U-a*C+l*y)*F,t[9]=(i*C-n*U-r*y)*F,t[10]=(g*b-_*v+m*M)*F,t[11]=(d*v-h*b-f*M)*F,t[12]=(a*T-o*P-c*y)*F,t[13]=(n*P-i*T+s*y)*F,t[14]=(_*A-g*E-p*M)*F,t[15]=(h*E-d*A+u*M)*F,this}scale(t){let n=this.elements,i=t.x,s=t.y,r=t.z;return n[0]*=i,n[4]*=s,n[8]*=r,n[1]*=i,n[5]*=s,n[9]*=r,n[2]*=i,n[6]*=s,n[10]*=r,n[3]*=i,n[7]*=s,n[11]*=r,this}getMaxScaleOnAxis(){let t=this.elements,n=t[0]*t[0]+t[1]*t[1]+t[2]*t[2],i=t[4]*t[4]+t[5]*t[5]+t[6]*t[6],s=t[8]*t[8]+t[9]*t[9]+t[10]*t[10];return Math.sqrt(Math.max(n,i,s))}makeTranslation(t,n,i){return t.isVector3?this.set(1,0,0,t.x,0,1,0,t.y,0,0,1,t.z,0,0,0,1):this.set(1,0,0,t,0,1,0,n,0,0,1,i,0,0,0,1),this}makeRotationX(t){let n=Math.cos(t),i=Math.sin(t);return this.set(1,0,0,0,0,n,-i,0,0,i,n,0,0,0,0,1),this}makeRotationY(t){let n=Math.cos(t),i=Math.sin(t);return this.set(n,0,i,0,0,1,0,0,-i,0,n,0,0,0,0,1),this}makeRotationZ(t){let n=Math.cos(t),i=Math.sin(t);return this.set(n,-i,0,0,i,n,0,0,0,0,1,0,0,0,0,1),this}makeRotationAxis(t,n){let i=Math.cos(n),s=Math.sin(n),r=1-i,o=t.x,a=t.y,c=t.z,l=r*o,h=r*a;return this.set(l*o+i,l*a-s*c,l*c+s*a,0,l*a+s*c,h*a+i,h*c-s*o,0,l*c-s*a,h*c+s*o,r*c*c+i,0,0,0,0,1),this}makeScale(t,n,i){return this.set(t,0,0,0,0,n,0,0,0,0,i,0,0,0,0,1),this}makeShear(t,n,i,s,r,o){return this.set(1,i,r,0,t,1,o,0,n,s,1,0,0,0,0,1),this}compose(t,n,i){let s=this.elements,r=n._x,o=n._y,a=n._z,c=n._w,l=r+r,h=o+o,d=a+a,u=r*l,f=r*h,g=r*d,_=o*h,p=o*d,m=a*d,M=c*l,A=c*h,v=c*d,E=i.x,b=i.y,w=i.z;return s[0]=(1-(_+m))*E,s[1]=(f+v)*E,s[2]=(g-A)*E,s[3]=0,s[4]=(f-v)*b,s[5]=(1-(u+m))*b,s[6]=(p+M)*b,s[7]=0,s[8]=(g+A)*w,s[9]=(p-M)*w,s[10]=(1-(u+_))*w,s[11]=0,s[12]=t.x,s[13]=t.y,s[14]=t.z,s[15]=1,this}decompose(t,n,i){let s=this.elements;t.x=s[12],t.y=s[13],t.z=s[14];let r=this.determinantAffine();if(r===0)return i.set(1,1,1),n.identity(),this;let o=Lr.set(s[0],s[1],s[2]).length(),a=Lr.set(s[4],s[5],s[6]).length(),c=Lr.set(s[8],s[9],s[10]).length();r<0&&(o=-o),di.copy(this);let l=1/o,h=1/a,d=1/c;return di.elements[0]*=l,di.elements[1]*=l,di.elements[2]*=l,di.elements[4]*=h,di.elements[5]*=h,di.elements[6]*=h,di.elements[8]*=d,di.elements[9]*=d,di.elements[10]*=d,n.setFromRotationMatrix(di),i.x=o,i.y=a,i.z=c,this}makePerspective(t,n,i,s,r,o,a=mi,c=!1){let l=this.elements,h=2*r/(n-t),d=2*r/(i-s),u=(n+t)/(n-t),f=(i+s)/(i-s),g,_;if(c)g=r/(o-r),_=o*r/(o-r);else if(a===mi)g=-(o+r)/(o-r),_=-2*o*r/(o-r);else if(a===$r)g=-o/(o-r),_=-o*r/(o-r);else throw new Error("THREE.Matrix4.makePerspective(): Invalid coordinate system: "+a);return l[0]=h,l[4]=0,l[8]=u,l[12]=0,l[1]=0,l[5]=d,l[9]=f,l[13]=0,l[2]=0,l[6]=0,l[10]=g,l[14]=_,l[3]=0,l[7]=0,l[11]=-1,l[15]=0,this}makeOrthographic(t,n,i,s,r,o,a=mi,c=!1){let l=this.elements,h=2/(n-t),d=2/(i-s),u=-(n+t)/(n-t),f=-(i+s)/(i-s),g,_;if(c)g=1/(o-r),_=o/(o-r);else if(a===mi)g=-2/(o-r),_=-(o+r)/(o-r);else if(a===$r)g=-1/(o-r),_=-r/(o-r);else throw new Error("THREE.Matrix4.makeOrthographic(): Invalid coordinate system: "+a);return l[0]=h,l[4]=0,l[8]=0,l[12]=u,l[1]=0,l[5]=d,l[9]=0,l[13]=f,l[2]=0,l[6]=0,l[10]=g,l[14]=_,l[3]=0,l[7]=0,l[11]=0,l[15]=1,this}equals(t){let n=this.elements,i=t.elements;for(let s=0;s<16;s++)if(n[s]!==i[s])return!1;return!0}fromArray(t,n=0){for(let i=0;i<16;i++)this.elements[i]=t[i+n];return this}toArray(t=[],n=0){let i=this.elements;return t[n]=i[0],t[n+1]=i[1],t[n+2]=i[2],t[n+3]=i[3],t[n+4]=i[4],t[n+5]=i[5],t[n+6]=i[6],t[n+7]=i[7],t[n+8]=i[8],t[n+9]=i[9],t[n+10]=i[10],t[n+11]=i[11],t[n+12]=i[12],t[n+13]=i[13],t[n+14]=i[14],t[n+15]=i[15],t}};Jc.prototype.isMatrix4=!0;var Ne=Jc,Lr=new k,di=new Ne,vy=new k(0,0,0),Sy=new k(1,1,1),gs=new k,Qa=new k,zn=new k,$p=new Ne,qp=new Wn,Ji=class e{constructor(t=0,n=0,i=0,s=e.DEFAULT_ORDER){this.isEuler=!0,this._x=t,this._y=n,this._z=i,this._order=s}get x(){return this._x}set x(t){this._x=t,this._onChangeCallback()}get y(){return this._y}set y(t){this._y=t,this._onChangeCallback()}get z(){return this._z}set z(t){this._z=t,this._onChangeCallback()}get order(){return this._order}set order(t){this._order=t,this._onChangeCallback()}set(t,n,i,s=this._order){return this._x=t,this._y=n,this._z=i,this._order=s,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._order)}copy(t){return this._x=t._x,this._y=t._y,this._z=t._z,this._order=t._order,this._onChangeCallback(),this}setFromRotationMatrix(t,n=this._order,i=!0){let s=t.elements,r=s[0],o=s[4],a=s[8],c=s[1],l=s[5],h=s[9],d=s[2],u=s[6],f=s[10];switch(n){case"XYZ":this._y=Math.asin($t(a,-1,1)),Math.abs(a)<.9999999?(this._x=Math.atan2(-h,f),this._z=Math.atan2(-o,r)):(this._x=Math.atan2(u,l),this._z=0);break;case"YXZ":this._x=Math.asin(-$t(h,-1,1)),Math.abs(h)<.9999999?(this._y=Math.atan2(a,f),this._z=Math.atan2(c,l)):(this._y=Math.atan2(-d,r),this._z=0);break;case"ZXY":this._x=Math.asin($t(u,-1,1)),Math.abs(u)<.9999999?(this._y=Math.atan2(-d,f),this._z=Math.atan2(-o,l)):(this._y=0,this._z=Math.atan2(c,r));break;case"ZYX":this._y=Math.asin(-$t(d,-1,1)),Math.abs(d)<.9999999?(this._x=Math.atan2(u,f),this._z=Math.atan2(c,r)):(this._x=0,this._z=Math.atan2(-o,l));break;case"YZX":this._z=Math.asin($t(c,-1,1)),Math.abs(c)<.9999999?(this._x=Math.atan2(-h,l),this._y=Math.atan2(-d,r)):(this._x=0,this._y=Math.atan2(a,f));break;case"XZY":this._z=Math.asin(-$t(o,-1,1)),Math.abs(o)<.9999999?(this._x=Math.atan2(u,l),this._y=Math.atan2(a,r)):(this._x=Math.atan2(-h,f),this._y=0);break;default:Ot("Euler: .setFromRotationMatrix() encountered an unknown order: "+n)}return this._order=n,i===!0&&this._onChangeCallback(),this}setFromQuaternion(t,n,i){return $p.makeRotationFromQuaternion(t),this.setFromRotationMatrix($p,n,i)}setFromVector3(t,n=this._order){return this.set(t.x,t.y,t.z,n)}reorder(t){return qp.setFromEuler(this),this.setFromQuaternion(qp,t)}equals(t){return t._x===this._x&&t._y===this._y&&t._z===this._z&&t._order===this._order}fromArray(t){return this._x=t[0],this._y=t[1],this._z=t[2],t[3]!==void 0&&(this._order=t[3]),this._onChangeCallback(),this}toArray(t=[],n=0){return t[n]=this._x,t[n+1]=this._y,t[n+2]=this._z,t[n+3]=this._order,t}_onChange(t){return this._onChangeCallback=t,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._order}};Ji.DEFAULT_ORDER="XYZ";var jo=class{constructor(){this.mask=1}set(t){this.mask=(1<<t|0)>>>0}enable(t){this.mask|=1<<t|0}enableAll(){this.mask=-1}toggle(t){this.mask^=1<<t|0}disable(t){this.mask&=~(1<<t|0)}disableAll(){this.mask=0}test(t){return(this.mask&t.mask)!==0}isEnabled(t){return(this.mask&(1<<t|0))!==0}},My=0,Kp=new k,Dr=new Wn,Yi=new Ne,tc=new k,zo=new k,by=new k,Ey=new Wn,Zp=new k(1,0,0),jp=new k(0,1,0),Jp=new k(0,0,1),Qp={type:"added"},Ay={type:"removed"},Nr={type:"childadded",child:null},gu={type:"childremoved",child:null},vn=class e extends gi{constructor(){super(),this.isObject3D=!0,Object.defineProperty(this,"id",{value:My++}),this.uuid=co(),this.name="",this.type="Object3D",this.parent=null,this.children=[],this.up=e.DEFAULT_UP.clone();let t=new k,n=new Ji,i=new Wn,s=new k(1,1,1);function r(){i.setFromEuler(n,!1)}function o(){n.setFromQuaternion(i,void 0,!1)}n._onChange(r),i._onChange(o),Object.defineProperties(this,{position:{configurable:!0,enumerable:!0,value:t},rotation:{configurable:!0,enumerable:!0,value:n},quaternion:{configurable:!0,enumerable:!0,value:i},scale:{configurable:!0,enumerable:!0,value:s},modelViewMatrix:{value:new Ne},normalMatrix:{value:new zt}}),this.matrix=new Ne,this.matrixWorld=new Ne,this.matrixAutoUpdate=e.DEFAULT_MATRIX_AUTO_UPDATE,this.matrixWorldAutoUpdate=e.DEFAULT_MATRIX_WORLD_AUTO_UPDATE,this.matrixWorldNeedsUpdate=!1,this.layers=new jo,this.visible=!0,this.castShadow=!1,this.receiveShadow=!1,this.frustumCulled=!0,this.renderOrder=0,this.animations=[],this.customDepthMaterial=void 0,this.customDistanceMaterial=void 0,this.static=!1,this.userData={},this.pivot=null}onBeforeShadow(){}onAfterShadow(){}onBeforeRender(){}onAfterRender(){}applyMatrix4(t){this.matrixAutoUpdate&&this.updateMatrix(),this.matrix.premultiply(t),this.matrix.decompose(this.position,this.quaternion,this.scale)}applyQuaternion(t){return this.quaternion.premultiply(t),this}setRotationFromAxisAngle(t,n){this.quaternion.setFromAxisAngle(t,n)}setRotationFromEuler(t){this.quaternion.setFromEuler(t,!0)}setRotationFromMatrix(t){this.quaternion.setFromRotationMatrix(t)}setRotationFromQuaternion(t){this.quaternion.copy(t)}rotateOnAxis(t,n){return Dr.setFromAxisAngle(t,n),this.quaternion.multiply(Dr),this}rotateOnWorldAxis(t,n){return Dr.setFromAxisAngle(t,n),this.quaternion.premultiply(Dr),this}rotateX(t){return this.rotateOnAxis(Zp,t)}rotateY(t){return this.rotateOnAxis(jp,t)}rotateZ(t){return this.rotateOnAxis(Jp,t)}translateOnAxis(t,n){return Kp.copy(t).applyQuaternion(this.quaternion),this.position.add(Kp.multiplyScalar(n)),this}translateX(t){return this.translateOnAxis(Zp,t)}translateY(t){return this.translateOnAxis(jp,t)}translateZ(t){return this.translateOnAxis(Jp,t)}localToWorld(t){return this.updateWorldMatrix(!0,!1),t.applyMatrix4(this.matrixWorld)}worldToLocal(t){return this.updateWorldMatrix(!0,!1),t.applyMatrix4(Yi.copy(this.matrixWorld).invert())}lookAt(t,n,i){t.isVector3?tc.copy(t):tc.set(t,n,i);let s=this.parent;this.updateWorldMatrix(!0,!1),zo.setFromMatrixPosition(this.matrixWorld),this.isCamera||this.isLight?Yi.lookAt(zo,tc,this.up):Yi.lookAt(tc,zo,this.up),this.quaternion.setFromRotationMatrix(Yi),s&&(Yi.extractRotation(s.matrixWorld),Dr.setFromRotationMatrix(Yi),this.quaternion.premultiply(Dr.invert()))}add(t){if(arguments.length>1){for(let n=0;n<arguments.length;n++)this.add(arguments[n]);return this}return t===this?(Bt("Object3D.add: object can't be added as a child of itself.",t),this):(t&&t.isObject3D?(t.removeFromParent(),t.parent=this,this.children.push(t),t.dispatchEvent(Qp),Nr.child=t,this.dispatchEvent(Nr),Nr.child=null):Bt("Object3D.add: object not an instance of THREE.Object3D.",t),this)}remove(t){if(arguments.length>1){for(let i=0;i<arguments.length;i++)this.remove(arguments[i]);return this}let n=this.children.indexOf(t);return n!==-1&&(t.parent=null,this.children.splice(n,1),t.dispatchEvent(Ay),gu.child=t,this.dispatchEvent(gu),gu.child=null),this}removeFromParent(){let t=this.parent;return t!==null&&t.remove(this),this}clear(){return this.remove(...this.children)}attach(t){return this.updateWorldMatrix(!0,!1),Yi.copy(this.matrixWorld).invert(),t.parent!==null&&(t.parent.updateWorldMatrix(!0,!1),Yi.multiply(t.parent.matrixWorld)),t.applyMatrix4(Yi),t.removeFromParent(),t.parent=this,this.children.push(t),t.updateWorldMatrix(!1,!0),t.dispatchEvent(Qp),Nr.child=t,this.dispatchEvent(Nr),Nr.child=null,this}getObjectById(t){return this.getObjectByProperty("id",t)}getObjectByName(t){return this.getObjectByProperty("name",t)}getObjectByProperty(t,n){if(this[t]===n)return this;for(let i=0,s=this.children.length;i<s;i++){let o=this.children[i].getObjectByProperty(t,n);if(o!==void 0)return o}}getObjectsByProperty(t,n,i=[]){this[t]===n&&i.push(this);let s=this.children;for(let r=0,o=s.length;r<o;r++)s[r].getObjectsByProperty(t,n,i);return i}getWorldPosition(t){return this.updateWorldMatrix(!0,!1),t.setFromMatrixPosition(this.matrixWorld)}getWorldQuaternion(t){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(zo,t,by),t}getWorldScale(t){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(zo,Ey,t),t}getWorldDirection(t){this.updateWorldMatrix(!0,!1);let n=this.matrixWorld.elements;return t.set(n[8],n[9],n[10]).normalize()}raycast(){}intersectsFrustum(){}traverse(t){t(this);let n=this.children;for(let i=0,s=n.length;i<s;i++)n[i].traverse(t)}traverseVisible(t){if(this.visible===!1)return;t(this);let n=this.children;for(let i=0,s=n.length;i<s;i++)n[i].traverseVisible(t)}traverseAncestors(t){let n=this.parent;n!==null&&(t(n),n.traverseAncestors(t))}updateMatrix(){this.matrix.compose(this.position,this.quaternion,this.scale);let t=this.pivot;if(t!==null){let n=t.x,i=t.y,s=t.z,r=this.matrix.elements;r[12]+=n-r[0]*n-r[4]*i-r[8]*s,r[13]+=i-r[1]*n-r[5]*i-r[9]*s,r[14]+=s-r[2]*n-r[6]*i-r[10]*s}this.matrixWorldNeedsUpdate=!0}updateMatrixWorld(t){this.matrixAutoUpdate&&this.updateMatrix(),(this.matrixWorldNeedsUpdate||t)&&(this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),this.matrixWorldNeedsUpdate=!1,t=!0);let n=this.children;for(let i=0,s=n.length;i<s;i++)n[i].updateMatrixWorld(t)}updateWorldMatrix(t,n,i=!1){let s=this.parent;if(t===!0&&s!==null&&s.updateWorldMatrix(!0,!1),this.matrixAutoUpdate&&this.updateMatrix(),(this.matrixWorldNeedsUpdate||i)&&(this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),this.matrixWorldNeedsUpdate=!1,i=!0),n===!0){let r=this.children;for(let o=0,a=r.length;o<a;o++)r[o].updateWorldMatrix(!1,!0,i)}}toJSON(t){let n=t===void 0||typeof t=="string",i={};n&&(t={geometries:{},materials:{},textures:{},images:{},shapes:{},skeletons:{},animations:{},nodes:{}},i.metadata={version:4.7,type:"Object",generator:"Object3D.toJSON"});let s={};s.uuid=this.uuid,s.type=this.type,s.name=this.name,s.castShadow=this.castShadow,s.receiveShadow=this.receiveShadow,s.visible=this.visible,s.frustumCulled=this.frustumCulled,s.renderOrder=this.renderOrder,s.static=this.static,s.matrixAutoUpdate=this.matrixAutoUpdate,Object.keys(this.userData).length>0&&(s.userData=this.userData),s.layers=this.layers.mask,s.matrix=this.matrix.toArray(),s.up=this.up.toArray(),this.pivot!==null&&(s.pivot=this.pivot.toArray()),this.morphTargetDictionary!==void 0&&(s.morphTargetDictionary=Object.assign({},this.morphTargetDictionary)),this.morphTargetInfluences!==void 0&&(s.morphTargetInfluences=this.morphTargetInfluences.slice()),this.isInstancedMesh&&(s.type="InstancedMesh",s.count=this.count,s.instanceMatrix=this.instanceMatrix.toJSON(),this.instanceColor!==null&&(s.instanceColor=this.instanceColor.toJSON())),this.isBatchedMesh&&(s.type="BatchedMesh",s.perObjectFrustumCulled=this.perObjectFrustumCulled,s.sortObjects=this.sortObjects,s.drawRanges=this._drawRanges,s.reservedRanges=this._reservedRanges,s.geometryInfo=this._geometryInfo.map(a=>({...a,boundingBox:a.boundingBox?a.boundingBox.toJSON():void 0,boundingSphere:a.boundingSphere?a.boundingSphere.toJSON():void 0})),s.instanceInfo=this._instanceInfo.map(a=>({...a})),s.availableInstanceIds=this._availableInstanceIds.slice(),s.availableGeometryIds=this._availableGeometryIds.slice(),s.nextIndexStart=this._nextIndexStart,s.nextVertexStart=this._nextVertexStart,s.geometryCount=this._geometryCount,s.maxInstanceCount=this._maxInstanceCount,s.maxVertexCount=this._maxVertexCount,s.maxIndexCount=this._maxIndexCount,s.geometryInitialized=this._geometryInitialized,s.matricesTexture=this._matricesTexture.toJSON(t),s.indirectTexture=this._indirectTexture.toJSON(t),this._colorsTexture!==null&&(s.colorsTexture=this._colorsTexture.toJSON(t)),this.boundingSphere!==null&&(s.boundingSphere=this.boundingSphere.toJSON()),this.boundingBox!==null&&(s.boundingBox=this.boundingBox.toJSON()));function r(a,c){return a[c.uuid]===void 0&&(a[c.uuid]=c.toJSON(t)),c.uuid}if(this.isScene)this.background&&(this.background.isColor?s.background=this.background.toJSON():this.background.isTexture&&(s.background=this.background.toJSON(t).uuid)),this.environment&&this.environment.isTexture&&this.environment.isRenderTargetTexture!==!0&&(s.environment=this.environment.toJSON(t).uuid);else if(this.isMesh||this.isLine||this.isPoints){s.geometry=r(t.geometries,this.geometry);let a=this.geometry.parameters;if(a!==void 0&&a.shapes!==void 0){let c=a.shapes;if(Array.isArray(c))for(let l=0,h=c.length;l<h;l++){let d=c[l];r(t.shapes,d)}else r(t.shapes,c)}}if(this.isSkinnedMesh&&(s.bindMode=this.bindMode,s.bindMatrix=this.bindMatrix.toArray(),this.skeleton!==void 0&&(r(t.skeletons,this.skeleton),s.skeleton=this.skeleton.uuid)),this.material!==void 0)if(Array.isArray(this.material)){let a=[];for(let c=0,l=this.material.length;c<l;c++)a.push(r(t.materials,this.material[c]));s.material=a}else s.material=r(t.materials,this.material);if(this.children.length>0){s.children=[];for(let a=0;a<this.children.length;a++)s.children.push(this.children[a].toJSON(t).object)}if(this.animations.length>0){s.animations=[];for(let a=0;a<this.animations.length;a++){let c=this.animations[a];s.animations.push(r(t.animations,c))}}if(n){let a=o(t.geometries),c=o(t.materials),l=o(t.textures),h=o(t.images),d=o(t.shapes),u=o(t.skeletons),f=o(t.animations),g=o(t.nodes);a.length>0&&(i.geometries=a),c.length>0&&(i.materials=c),l.length>0&&(i.textures=l),h.length>0&&(i.images=h),d.length>0&&(i.shapes=d),u.length>0&&(i.skeletons=u),f.length>0&&(i.animations=f),g.length>0&&(i.nodes=g)}return i.object=s,i;function o(a){let c=[];for(let l in a){let h=a[l];delete h.metadata,c.push(h)}return c}}clone(t){return new this.constructor().copy(this,t)}copy(t,n=!0){if(this.name=t.name,this.up.copy(t.up),this.position.copy(t.position),this.rotation.order=t.rotation.order,this.quaternion.copy(t.quaternion),this.scale.copy(t.scale),this.pivot=t.pivot!==null?t.pivot.clone():null,this.matrix.copy(t.matrix),this.matrixWorld.copy(t.matrixWorld),this.matrixAutoUpdate=t.matrixAutoUpdate,this.matrixWorldAutoUpdate=t.matrixWorldAutoUpdate,this.matrixWorldNeedsUpdate=t.matrixWorldNeedsUpdate,this.layers.mask=t.layers.mask,this.visible=t.visible,this.castShadow=t.castShadow,this.receiveShadow=t.receiveShadow,this.frustumCulled=t.frustumCulled,this.renderOrder=t.renderOrder,this.static=t.static,this.animations=t.animations.slice(),this.userData=JSON.parse(JSON.stringify(t.userData)),n===!0)for(let i=0;i<t.children.length;i++){let s=t.children[i];this.add(s.clone())}return this}dispose(){this.dispatchEvent({type:"dispose"})}};vn.DEFAULT_UP=new k(0,1,0);vn.DEFAULT_MATRIX_AUTO_UPDATE=!0;vn.DEFAULT_MATRIX_WORLD_AUTO_UPDATE=!0;var hn=class extends vn{constructor(){super(),this.isGroup=!0,this.type="Group"}},Ty={type:"move"},jr=class{constructor(){this._targetRay=null,this._grip=null,this._hand=null}getHandSpace(){return this._hand===null&&(this._hand=new hn,this._hand.matrixAutoUpdate=!1,this._hand.visible=!1,this._hand.joints={},this._hand.inputState={pinching:!1}),this._hand}getTargetRaySpace(){return this._targetRay===null&&(this._targetRay=new hn,this._targetRay.matrixAutoUpdate=!1,this._targetRay.visible=!1,this._targetRay.hasLinearVelocity=!1,this._targetRay.linearVelocity=new k,this._targetRay.hasAngularVelocity=!1,this._targetRay.angularVelocity=new k),this._targetRay}getGripSpace(){return this._grip===null&&(this._grip=new hn,this._grip.matrixAutoUpdate=!1,this._grip.visible=!1,this._grip.hasLinearVelocity=!1,this._grip.linearVelocity=new k,this._grip.hasAngularVelocity=!1,this._grip.angularVelocity=new k,this._grip.eventsEnabled=!1),this._grip}dispatchEvent(t){return this._targetRay!==null&&this._targetRay.dispatchEvent(t),this._grip!==null&&this._grip.dispatchEvent(t),this._hand!==null&&this._hand.dispatchEvent(t),this}connect(t){if(t&&t.hand){let n=this._hand;if(n)for(let i of t.hand.values())this._getHandJoint(n,i)}return this.dispatchEvent({type:"connected",data:t}),this}disconnect(t){return this.dispatchEvent({type:"disconnected",data:t}),this._targetRay!==null&&(this._targetRay.visible=!1),this._grip!==null&&(this._grip.visible=!1),this._hand!==null&&(this._hand.visible=!1),this}update(t,n,i){let s=null,r=null,o=null,a=this._targetRay,c=this._grip,l=this._hand;if(t&&n.session.visibilityState!=="visible-blurred"){if(l&&t.hand){o=!0;for(let _ of t.hand.values()){let p=n.getJointPose(_,i),m=this._getHandJoint(l,_);p!==null&&(m.matrix.fromArray(p.transform.matrix),m.matrix.decompose(m.position,m.rotation,m.scale),m.matrixWorldNeedsUpdate=!0,m.jointRadius=p.radius),m.visible=p!==null}let h=l.joints["index-finger-tip"],d=l.joints["thumb-tip"],u=h.position.distanceTo(d.position),f=.02,g=.005;l.inputState.pinching&&u>f+g?(l.inputState.pinching=!1,this.dispatchEvent({type:"pinchend",handedness:t.handedness,target:this})):!l.inputState.pinching&&u<=f-g&&(l.inputState.pinching=!0,this.dispatchEvent({type:"pinchstart",handedness:t.handedness,target:this}))}else c!==null&&t.gripSpace&&(r=n.getPose(t.gripSpace,i),r!==null&&(c.matrix.fromArray(r.transform.matrix),c.matrix.decompose(c.position,c.rotation,c.scale),c.matrixWorldNeedsUpdate=!0,r.linearVelocity?(c.hasLinearVelocity=!0,c.linearVelocity.copy(r.linearVelocity)):c.hasLinearVelocity=!1,r.angularVelocity?(c.hasAngularVelocity=!0,c.angularVelocity.copy(r.angularVelocity)):c.hasAngularVelocity=!1,c.eventsEnabled&&c.dispatchEvent({type:"gripUpdated",data:t,target:this})));a!==null&&(s=n.getPose(t.targetRaySpace,i),s===null&&r!==null&&(s=r),s!==null&&(a.matrix.fromArray(s.transform.matrix),a.matrix.decompose(a.position,a.rotation,a.scale),a.matrixWorldNeedsUpdate=!0,s.linearVelocity?(a.hasLinearVelocity=!0,a.linearVelocity.copy(s.linearVelocity)):a.hasLinearVelocity=!1,s.angularVelocity?(a.hasAngularVelocity=!0,a.angularVelocity.copy(s.angularVelocity)):a.hasAngularVelocity=!1,this.dispatchEvent(Ty)))}return a!==null&&(a.visible=s!==null),c!==null&&(c.visible=r!==null),l!==null&&(l.visible=o!==null),this}_getHandJoint(t,n){if(t.joints[n.jointName]===void 0){let i=new hn;i.matrixAutoUpdate=!1,i.visible=!1,t.joints[n.jointName]=i,t.add(i)}return t.joints[n.jointName]}},qm={aliceblue:15792383,antiquewhite:16444375,aqua:65535,aquamarine:8388564,azure:15794175,beige:16119260,bisque:16770244,black:0,blanchedalmond:16772045,blue:255,blueviolet:9055202,brown:10824234,burlywood:14596231,cadetblue:6266528,chartreuse:8388352,chocolate:13789470,coral:16744272,cornflowerblue:6591981,cornsilk:16775388,crimson:14423100,cyan:65535,darkblue:139,darkcyan:35723,darkgoldenrod:12092939,darkgray:11119017,darkgreen:25600,darkgrey:11119017,darkkhaki:12433259,darkmagenta:9109643,darkolivegreen:5597999,darkorange:16747520,darkorchid:10040012,darkred:9109504,darksalmon:15308410,darkseagreen:9419919,darkslateblue:4734347,darkslategray:3100495,darkslategrey:3100495,darkturquoise:52945,darkviolet:9699539,deeppink:16716947,deepskyblue:49151,dimgray:6908265,dimgrey:6908265,dodgerblue:2003199,firebrick:11674146,floralwhite:16775920,forestgreen:2263842,fuchsia:16711935,gainsboro:14474460,ghostwhite:16316671,gold:16766720,goldenrod:14329120,gray:8421504,green:32768,greenyellow:11403055,grey:8421504,honeydew:15794160,hotpink:16738740,indianred:13458524,indigo:4915330,ivory:16777200,khaki:15787660,lavender:15132410,lavenderblush:16773365,lawngreen:8190976,lemonchiffon:16775885,lightblue:11393254,lightcoral:15761536,lightcyan:14745599,lightgoldenrodyellow:16448210,lightgray:13882323,lightgreen:9498256,lightgrey:13882323,lightpink:16758465,lightsalmon:16752762,lightseagreen:2142890,lightskyblue:8900346,lightslategray:7833753,lightslategrey:7833753,lightsteelblue:11584734,lightyellow:16777184,lime:65280,limegreen:3329330,linen:16445670,magenta:16711935,maroon:8388608,mediumaquamarine:6737322,mediumblue:205,mediumorchid:12211667,mediumpurple:9662683,mediumseagreen:3978097,mediumslateblue:8087790,mediumspringgreen:64154,mediumturquoise:4772300,mediumvioletred:13047173,midnightblue:1644912,mintcream:16121850,mistyrose:16770273,moccasin:16770229,navajowhite:16768685,navy:128,oldlace:16643558,olive:8421376,olivedrab:7048739,orange:16753920,orangered:16729344,orchid:14315734,palegoldenrod:15657130,palegreen:10025880,paleturquoise:11529966,palevioletred:14381203,papayawhip:16773077,peachpuff:16767673,peru:13468991,pink:16761035,plum:14524637,powderblue:11591910,purple:8388736,rebeccapurple:6697881,red:16711680,rosybrown:12357519,royalblue:4286945,saddlebrown:9127187,salmon:16416882,sandybrown:16032864,seagreen:3050327,seashell:16774638,sienna:10506797,silver:12632256,skyblue:8900331,slateblue:6970061,slategray:7372944,slategrey:7372944,snow:16775930,springgreen:65407,steelblue:4620980,tan:13808780,teal:32896,thistle:14204888,tomato:16737095,turquoise:4251856,violet:15631086,wheat:16113331,white:16777215,whitesmoke:16119285,yellow:16776960,yellowgreen:10145074},_s={h:0,s:0,l:0},ec={h:0,s:0,l:0};function _u(e,t,n){return n<0&&(n+=1),n>1&&(n-=1),n<1/6?e+(t-e)*6*n:n<1/2?t:n<2/3?e+(t-e)*6*(2/3-n):e}var Ft=class{constructor(t,n,i){return this.isColor=!0,this.r=1,this.g=1,this.b=1,this.set(t,n,i)}set(t,n,i){if(n===void 0&&i===void 0){let s=t;s&&s.isColor?this.copy(s):typeof s=="number"?this.setHex(s):typeof s=="string"&&this.setStyle(s)}else this.setRGB(t,n,i);return this}setScalar(t){return this.r=t,this.g=t,this.b=t,this}setHex(t,n=ln){return t=Math.floor(t),this.r=(t>>16&255)/255,this.g=(t>>8&255)/255,this.b=(t&255)/255,Qt.colorSpaceToWorking(this,n),this}setRGB(t,n,i,s=Qt.workingColorSpace){return this.r=t,this.g=n,this.b=i,Qt.colorSpaceToWorking(this,s),this}setHSL(t,n,i,s=Qt.workingColorSpace){if(t=ld(t,1),n=$t(n,0,1),i=$t(i,0,1),n===0)this.r=this.g=this.b=i;else{let r=i<=.5?i*(1+n):i+n-i*n,o=2*i-r;this.r=_u(o,r,t+1/3),this.g=_u(o,r,t),this.b=_u(o,r,t-1/3)}return Qt.colorSpaceToWorking(this,s),this}setStyle(t,n=ln){function i(r){r!==void 0&&parseFloat(r)<1&&Ot("Color: Alpha component of "+t+" will be ignored.")}let s;if(s=/^(\w+)\(([^\)]*)\)/.exec(t)){let r,o=s[1],a=s[2];switch(o){case"rgb":case"rgba":if(r=/^\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return i(r[4]),this.setRGB(Math.min(255,parseInt(r[1],10))/255,Math.min(255,parseInt(r[2],10))/255,Math.min(255,parseInt(r[3],10))/255,n);if(r=/^\s*(\d+)\%\s*,\s*(\d+)\%\s*,\s*(\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return i(r[4]),this.setRGB(Math.min(100,parseInt(r[1],10))/100,Math.min(100,parseInt(r[2],10))/100,Math.min(100,parseInt(r[3],10))/100,n);break;case"hsl":case"hsla":if(r=/^\s*(\d*\.?\d+)\s*,\s*(\d*\.?\d+)\%\s*,\s*(\d*\.?\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return i(r[4]),this.setHSL(parseFloat(r[1])/360,parseFloat(r[2])/100,parseFloat(r[3])/100,n);break;default:Ot("Color: Unknown color model "+t)}}else if(s=/^\#([A-Fa-f\d]+)$/.exec(t)){let r=s[1],o=r.length;if(o===3)return this.setRGB(parseInt(r.charAt(0),16)/15,parseInt(r.charAt(1),16)/15,parseInt(r.charAt(2),16)/15,n);if(o===6)return this.setHex(parseInt(r,16),n);Ot("Color: Invalid hex color "+t)}else if(t&&t.length>0)return this.setColorName(t,n);return this}setColorName(t,n=ln){let i=qm[t.toLowerCase()];return i!==void 0?this.setHex(i,n):Ot("Color: Unknown color "+t),this}clone(){return new this.constructor(this.r,this.g,this.b)}copy(t){return this.r=t.r,this.g=t.g,this.b=t.b,this}copySRGBToLinear(t){return this.r=ji(t.r),this.g=ji(t.g),this.b=ji(t.b),this}copyLinearToSRGB(t){return this.r=Xr(t.r),this.g=Xr(t.g),this.b=Xr(t.b),this}convertSRGBToLinear(){return this.copySRGBToLinear(this),this}convertLinearToSRGB(){return this.copyLinearToSRGB(this),this}getHex(t=ln){return Qt.workingToColorSpace(xn.copy(this),t),Math.round($t(xn.r*255,0,255))*65536+Math.round($t(xn.g*255,0,255))*256+Math.round($t(xn.b*255,0,255))}getHexString(t=ln){return("000000"+this.getHex(t).toString(16)).slice(-6)}getHSL(t,n=Qt.workingColorSpace){Qt.workingToColorSpace(xn.copy(this),n);let i=xn.r,s=xn.g,r=xn.b,o=Math.max(i,s,r),a=Math.min(i,s,r),c,l,h=(a+o)/2;if(a===o)c=0,l=0;else{let d=o-a;switch(l=h<=.5?d/(o+a):d/(2-o-a),o){case i:c=(s-r)/d+(s<r?6:0);break;case s:c=(r-i)/d+2;break;case r:c=(i-s)/d+4;break}c/=6}return t.h=c,t.s=l,t.l=h,t}getRGB(t,n=Qt.workingColorSpace){return Qt.workingToColorSpace(xn.copy(this),n),t.r=xn.r,t.g=xn.g,t.b=xn.b,t}getStyle(t=ln){Qt.workingToColorSpace(xn.copy(this),t);let n=xn.r,i=xn.g,s=xn.b;return t!==ln?`color(${t} ${n.toFixed(3)} ${i.toFixed(3)} ${s.toFixed(3)})`:`rgb(${Math.round(n*255)},${Math.round(i*255)},${Math.round(s*255)})`}offsetHSL(t,n,i){return this.getHSL(_s),this.setHSL(_s.h+t,_s.s+n,_s.l+i)}add(t){return this.r+=t.r,this.g+=t.g,this.b+=t.b,this}addColors(t,n){return this.r=t.r+n.r,this.g=t.g+n.g,this.b=t.b+n.b,this}addScalar(t){return this.r+=t,this.g+=t,this.b+=t,this}sub(t){return this.r=Math.max(0,this.r-t.r),this.g=Math.max(0,this.g-t.g),this.b=Math.max(0,this.b-t.b),this}multiply(t){return this.r*=t.r,this.g*=t.g,this.b*=t.b,this}multiplyScalar(t){return this.r*=t,this.g*=t,this.b*=t,this}lerp(t,n){return this.r+=(t.r-this.r)*n,this.g+=(t.g-this.g)*n,this.b+=(t.b-this.b)*n,this}lerpColors(t,n,i){return this.r=t.r+(n.r-t.r)*i,this.g=t.g+(n.g-t.g)*i,this.b=t.b+(n.b-t.b)*i,this}lerpHSL(t,n){this.getHSL(_s),t.getHSL(ec);let i=Xo(_s.h,ec.h,n),s=Xo(_s.s,ec.s,n),r=Xo(_s.l,ec.l,n);return this.setHSL(i,s,r),this}setFromVector3(t){return this.r=t.x,this.g=t.y,this.b=t.z,this}applyMatrix3(t){let n=this.r,i=this.g,s=this.b,r=t.elements;return this.r=r[0]*n+r[3]*i+r[6]*s,this.g=r[1]*n+r[4]*i+r[7]*s,this.b=r[2]*n+r[5]*i+r[8]*s,this}equals(t){return t.r===this.r&&t.g===this.g&&t.b===this.b}fromArray(t,n=0){return this.r=t[n],this.g=t[n+1],this.b=t[n+2],this}toArray(t=[],n=0){return t[n]=this.r,t[n+1]=this.g,t[n+2]=this.b,t}fromBufferAttribute(t,n){return this.r=t.getX(n),this.g=t.getY(n),this.b=t.getZ(n),this}toJSON(){return this.getHex()}*[Symbol.iterator](){yield this.r,yield this.g,yield this.b}},xn=new Ft;Ft.NAMES=qm;var Jo=class extends vn{constructor(){super(),this.isScene=!0,this.type="Scene",this.background=null,this.environment=null,this.fog=null,this.backgroundBlurriness=0,this.backgroundIntensity=1,this.backgroundRotation=new Ji,this.environmentIntensity=1,this.environmentRotation=new Ji,this.overrideMaterial=null,typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}copy(t,n){return super.copy(t,n),t.background!==null&&(this.background=t.background.clone()),t.environment!==null&&(this.environment=t.environment.clone()),t.fog!==null&&(this.fog=t.fog.clone()),this.backgroundBlurriness=t.backgroundBlurriness,this.backgroundIntensity=t.backgroundIntensity,this.backgroundRotation.copy(t.backgroundRotation),this.environmentIntensity=t.environmentIntensity,this.environmentRotation.copy(t.environmentRotation),t.overrideMaterial!==null&&(this.overrideMaterial=t.overrideMaterial.clone()),this.matrixAutoUpdate=t.matrixAutoUpdate,this}toJSON(t){let n=super.toJSON(t);return this.fog!==null&&(n.object.fog=this.fog.toJSON()),n.object.backgroundBlurriness=this.backgroundBlurriness,n.object.backgroundIntensity=this.backgroundIntensity,n.object.backgroundRotation=this.backgroundRotation.toArray(),n.object.environmentIntensity=this.environmentIntensity,n.object.environmentRotation=this.environmentRotation.toArray(),n}},fi=new k,$i=new k,xu=new k,qi=new k,Ur=new k,Fr=new k,tm=new k,yu=new k,vu=new k,Su=new k,Mu=new Pe,bu=new Pe,Eu=new Pe,Ss=class e{constructor(t=new k,n=new k,i=new k){this.a=t,this.b=n,this.c=i}static getNormal(t,n,i,s){s.subVectors(i,n),fi.subVectors(t,n),s.cross(fi);let r=s.lengthSq();return r>0?s.multiplyScalar(1/Math.sqrt(r)):s.set(0,0,0)}static getBarycoord(t,n,i,s,r){fi.subVectors(s,n),$i.subVectors(i,n),xu.subVectors(t,n);let o=fi.dot(fi),a=fi.dot($i),c=fi.dot(xu),l=$i.dot($i),h=$i.dot(xu),d=o*l-a*a;if(d===0)return r.set(0,0,0),null;let u=1/d,f=(l*c-a*h)*u,g=(o*h-a*c)*u;return r.set(1-f-g,g,f)}static containsPoint(t,n,i,s){return this.getBarycoord(t,n,i,s,qi)===null?!1:qi.x>=0&&qi.y>=0&&qi.x+qi.y<=1}static getInterpolation(t,n,i,s,r,o,a,c){return this.getBarycoord(t,n,i,s,qi)===null?(c.x=0,c.y=0,"z"in c&&(c.z=0),"w"in c&&(c.w=0),null):(c.setScalar(0),c.addScaledVector(r,qi.x),c.addScaledVector(o,qi.y),c.addScaledVector(a,qi.z),c)}static getInterpolatedAttribute(t,n,i,s,r,o){return Mu.setScalar(0),bu.setScalar(0),Eu.setScalar(0),Mu.fromBufferAttribute(t,n),bu.fromBufferAttribute(t,i),Eu.fromBufferAttribute(t,s),o.setScalar(0),o.addScaledVector(Mu,r.x),o.addScaledVector(bu,r.y),o.addScaledVector(Eu,r.z),o}static isFrontFacing(t,n,i,s){return fi.subVectors(i,n),$i.subVectors(t,n),fi.cross($i).dot(s)<0}set(t,n,i){return this.a.copy(t),this.b.copy(n),this.c.copy(i),this}setFromPointsAndIndices(t,n,i,s){return this.a.copy(t[n]),this.b.copy(t[i]),this.c.copy(t[s]),this}setFromAttributeAndIndices(t,n,i,s){return this.a.fromBufferAttribute(t,n),this.b.fromBufferAttribute(t,i),this.c.fromBufferAttribute(t,s),this}clone(){return new this.constructor().copy(this)}copy(t){return this.a.copy(t.a),this.b.copy(t.b),this.c.copy(t.c),this}getArea(){return fi.subVectors(this.c,this.b),$i.subVectors(this.a,this.b),fi.cross($i).length()*.5}getMidpoint(t){return t.addVectors(this.a,this.b).add(this.c).multiplyScalar(1/3)}getNormal(t){return e.getNormal(this.a,this.b,this.c,t)}getPlane(t){return t.setFromCoplanarPoints(this.a,this.b,this.c)}getBarycoord(t,n){return e.getBarycoord(t,this.a,this.b,this.c,n)}getInterpolation(t,n,i,s,r){return e.getInterpolation(t,this.a,this.b,this.c,n,i,s,r)}containsPoint(t){return e.containsPoint(t,this.a,this.b,this.c)}isFrontFacing(t){return e.isFrontFacing(this.a,this.b,this.c,t)}intersectsBox(t){return t.intersectsTriangle(this)}closestPointToPoint(t,n){let i=this.a,s=this.b,r=this.c,o,a;Ur.subVectors(s,i),Fr.subVectors(r,i),yu.subVectors(t,i);let c=Ur.dot(yu),l=Fr.dot(yu);if(c<=0&&l<=0)return n.copy(i);vu.subVectors(t,s);let h=Ur.dot(vu),d=Fr.dot(vu);if(h>=0&&d<=h)return n.copy(s);let u=c*d-h*l;if(u<=0&&c>=0&&h<=0)return o=c/(c-h),n.copy(i).addScaledVector(Ur,o);Su.subVectors(t,r);let f=Ur.dot(Su),g=Fr.dot(Su);if(g>=0&&f<=g)return n.copy(r);let _=f*l-c*g;if(_<=0&&l>=0&&g<=0)return a=l/(l-g),n.copy(i).addScaledVector(Fr,a);let p=h*g-f*d;if(p<=0&&d-h>=0&&f-g>=0)return tm.subVectors(r,s),a=(d-h)/(d-h+(f-g)),n.copy(s).addScaledVector(tm,a);let m=1/(p+_+u);return o=_*m,a=u*m,n.copy(i).addScaledVector(Ur,o).addScaledVector(Fr,a)}equals(t){return t.a.equals(this.a)&&t.b.equals(this.b)&&t.c.equals(this.c)}},Ms=class{constructor(t=new k(1/0,1/0,1/0),n=new k(-1/0,-1/0,-1/0)){this.isBox3=!0,this.min=t,this.max=n}set(t,n){return this.min.copy(t),this.max.copy(n),this}setFromArray(t){this.makeEmpty();for(let n=0,i=t.length;n<i;n+=3)this.expandByPoint(pi.fromArray(t,n));return this}setFromBufferAttribute(t){this.makeEmpty();for(let n=0,i=t.count;n<i;n++)this.expandByPoint(pi.fromBufferAttribute(t,n));return this}setFromPoints(t){this.makeEmpty();for(let n=0,i=t.length;n<i;n++)this.expandByPoint(t[n]);return this}setFromCenterAndSize(t,n){let i=pi.copy(n).multiplyScalar(.5);return this.min.copy(t).sub(i),this.max.copy(t).add(i),this}setFromObject(t,n=!1){return this.makeEmpty(),this.expandByObject(t,n)}clone(){return new this.constructor().copy(this)}copy(t){return this.min.copy(t.min),this.max.copy(t.max),this}makeEmpty(){return this.min.x=this.min.y=this.min.z=1/0,this.max.x=this.max.y=this.max.z=-1/0,this}isEmpty(){return this.max.x<this.min.x||this.max.y<this.min.y||this.max.z<this.min.z}getCenter(t){return this.isEmpty()?t.set(0,0,0):t.addVectors(this.min,this.max).multiplyScalar(.5)}getSize(t){return this.isEmpty()?t.set(0,0,0):t.subVectors(this.max,this.min)}expandByPoint(t){return this.min.min(t),this.max.max(t),this}expandByVector(t){return this.min.sub(t),this.max.add(t),this}expandByScalar(t){return this.min.addScalar(-t),this.max.addScalar(t),this}expandByObject(t,n=!1){t.updateWorldMatrix(!1,!1);let i=t.geometry;if(i!==void 0){let r=i.getAttribute("position");if(n===!0&&r!==void 0&&t.isInstancedMesh!==!0)for(let o=0,a=r.count;o<a;o++)t.isMesh===!0?t.getVertexPosition(o,pi):pi.fromBufferAttribute(r,o),pi.applyMatrix4(t.matrixWorld),this.expandByPoint(pi);else t.boundingBox!==void 0?(t.boundingBox===null&&t.computeBoundingBox(),nc.copy(t.boundingBox)):(i.boundingBox===null&&i.computeBoundingBox(),nc.copy(i.boundingBox)),nc.applyMatrix4(t.matrixWorld),this.union(nc)}let s=t.children;for(let r=0,o=s.length;r<o;r++)this.expandByObject(s[r],n);return this}containsPoint(t){return t.x>=this.min.x&&t.x<=this.max.x&&t.y>=this.min.y&&t.y<=this.max.y&&t.z>=this.min.z&&t.z<=this.max.z}containsBox(t){return this.min.x<=t.min.x&&t.max.x<=this.max.x&&this.min.y<=t.min.y&&t.max.y<=this.max.y&&this.min.z<=t.min.z&&t.max.z<=this.max.z}getParameter(t,n){return n.set((t.x-this.min.x)/(this.max.x-this.min.x),(t.y-this.min.y)/(this.max.y-this.min.y),(t.z-this.min.z)/(this.max.z-this.min.z))}intersectsBox(t){return t.max.x>=this.min.x&&t.min.x<=this.max.x&&t.max.y>=this.min.y&&t.min.y<=this.max.y&&t.max.z>=this.min.z&&t.min.z<=this.max.z}intersectsSphere(t){return this.clampPoint(t.center,pi),pi.distanceToSquared(t.center)<=t.radius*t.radius}intersectsPlane(t){let n,i;return t.normal.x>0?(n=t.normal.x*this.min.x,i=t.normal.x*this.max.x):(n=t.normal.x*this.max.x,i=t.normal.x*this.min.x),t.normal.y>0?(n+=t.normal.y*this.min.y,i+=t.normal.y*this.max.y):(n+=t.normal.y*this.max.y,i+=t.normal.y*this.min.y),t.normal.z>0?(n+=t.normal.z*this.min.z,i+=t.normal.z*this.max.z):(n+=t.normal.z*this.max.z,i+=t.normal.z*this.min.z),n<=-t.constant&&i>=-t.constant}intersectsTriangle(t){if(this.isEmpty())return!1;this.getCenter(Go),ic.subVectors(this.max,Go),Or.subVectors(t.a,Go),Br.subVectors(t.b,Go),kr.subVectors(t.c,Go),xs.subVectors(Br,Or),ys.subVectors(kr,Br),qs.subVectors(Or,kr);let n=[0,-xs.z,xs.y,0,-ys.z,ys.y,0,-qs.z,qs.y,xs.z,0,-xs.x,ys.z,0,-ys.x,qs.z,0,-qs.x,-xs.y,xs.x,0,-ys.y,ys.x,0,-qs.y,qs.x,0];return!Au(n,Or,Br,kr,ic)||(n=[1,0,0,0,1,0,0,0,1],!Au(n,Or,Br,kr,ic))?!1:(sc.crossVectors(xs,ys),n=[sc.x,sc.y,sc.z],Au(n,Or,Br,kr,ic))}clampPoint(t,n){return n.copy(t).clamp(this.min,this.max)}distanceToPoint(t){return this.clampPoint(t,pi).distanceTo(t)}getBoundingSphere(t){return this.isEmpty()?t.makeEmpty():(this.getCenter(t.center),t.radius=this.getSize(pi).length()*.5),t}intersect(t){return this.min.max(t.min),this.max.min(t.max),this.isEmpty()&&this.makeEmpty(),this}union(t){return this.min.min(t.min),this.max.max(t.max),this}applyMatrix4(t){return this.isEmpty()?this:(Ki[0].set(this.min.x,this.min.y,this.min.z).applyMatrix4(t),Ki[1].set(this.min.x,this.min.y,this.max.z).applyMatrix4(t),Ki[2].set(this.min.x,this.max.y,this.min.z).applyMatrix4(t),Ki[3].set(this.min.x,this.max.y,this.max.z).applyMatrix4(t),Ki[4].set(this.max.x,this.min.y,this.min.z).applyMatrix4(t),Ki[5].set(this.max.x,this.min.y,this.max.z).applyMatrix4(t),Ki[6].set(this.max.x,this.max.y,this.min.z).applyMatrix4(t),Ki[7].set(this.max.x,this.max.y,this.max.z).applyMatrix4(t),this.setFromPoints(Ki),this)}translate(t){return this.min.add(t),this.max.add(t),this}equals(t){return t.min.equals(this.min)&&t.max.equals(this.max)}toJSON(){return{min:this.min.toArray(),max:this.max.toArray()}}fromJSON(t){return this.min.fromArray(t.min),this.max.fromArray(t.max),this}},Ki=[new k,new k,new k,new k,new k,new k,new k,new k],pi=new k,nc=new Ms,Or=new k,Br=new k,kr=new k,xs=new k,ys=new k,qs=new k,Go=new k,ic=new k,sc=new k,Ks=new k;function Au(e,t,n,i,s){for(let r=0,o=e.length-3;r<=o;r+=3){Ks.fromArray(e,r);let a=s.x*Math.abs(Ks.x)+s.y*Math.abs(Ks.y)+s.z*Math.abs(Ks.z),c=t.dot(Ks),l=n.dot(Ks),h=i.dot(Ks);if(Math.max(-Math.max(c,l,h),Math.min(c,l,h))>a)return!1}return!0}var qe=new k,rc=new kt,wy=0,Ue=class extends gi{constructor(t,n,i=!1){if(super(),Array.isArray(t))throw new TypeError("THREE.BufferAttribute: array should be a Typed Array.");this.isBufferAttribute=!0,Object.defineProperty(this,"id",{value:wy++}),this.name="",this.array=t,this.itemSize=n,this.count=t!==void 0?t.length/n:0,this.normalized=i,this.usage=Hm,this.updateRanges=[],this.gpuType=yi,this.version=0}onUploadCallback(){}set needsUpdate(t){t===!0&&this.version++}setUsage(t){return this.usage=t,this}addUpdateRange(t,n){this.updateRanges.push({start:t,count:n})}clearUpdateRanges(){this.updateRanges.length=0}copy(t){return this.name=t.name,this.array=new t.array.constructor(t.array),this.itemSize=t.itemSize,this.count=t.count,this.normalized=t.normalized,this.usage=t.usage,this.gpuType=t.gpuType,this}copyAt(t,n,i){t*=this.itemSize,i*=n.itemSize;for(let s=0,r=this.itemSize;s<r;s++)this.array[t+s]=n.array[i+s];return this}copyArray(t){return this.array.set(t),this}applyMatrix3(t){if(this.itemSize===2)for(let n=0,i=this.count;n<i;n++)rc.fromBufferAttribute(this,n),rc.applyMatrix3(t),this.setXY(n,rc.x,rc.y);else if(this.itemSize===3)for(let n=0,i=this.count;n<i;n++)qe.fromBufferAttribute(this,n),qe.applyMatrix3(t),this.setXYZ(n,qe.x,qe.y,qe.z);return this}applyMatrix4(t){for(let n=0,i=this.count;n<i;n++)qe.fromBufferAttribute(this,n),qe.applyMatrix4(t),this.setXYZ(n,qe.x,qe.y,qe.z);return this}applyNormalMatrix(t){for(let n=0,i=this.count;n<i;n++)qe.fromBufferAttribute(this,n),qe.applyNormalMatrix(t),this.setXYZ(n,qe.x,qe.y,qe.z);return this}transformDirection(t){for(let n=0,i=this.count;n<i;n++)qe.fromBufferAttribute(this,n),qe.transformDirection(t),this.setXYZ(n,qe.x,qe.y,qe.z);return this}set(t,n=0){return this.array.set(t,n),this}getComponent(t,n){let i=this.array[t*this.itemSize+n];return this.normalized&&(i=Wr(i,this.array)),i}setComponent(t,n,i){return this.normalized&&(i=En(i,this.array)),this.array[t*this.itemSize+n]=i,this}getX(t){let n=this.array[t*this.itemSize];return this.normalized&&(n=Wr(n,this.array)),n}setX(t,n){return this.normalized&&(n=En(n,this.array)),this.array[t*this.itemSize]=n,this}getY(t){let n=this.array[t*this.itemSize+1];return this.normalized&&(n=Wr(n,this.array)),n}setY(t,n){return this.normalized&&(n=En(n,this.array)),this.array[t*this.itemSize+1]=n,this}getZ(t){let n=this.array[t*this.itemSize+2];return this.normalized&&(n=Wr(n,this.array)),n}setZ(t,n){return this.normalized&&(n=En(n,this.array)),this.array[t*this.itemSize+2]=n,this}getW(t){let n=this.array[t*this.itemSize+3];return this.normalized&&(n=Wr(n,this.array)),n}setW(t,n){return this.normalized&&(n=En(n,this.array)),this.array[t*this.itemSize+3]=n,this}setXY(t,n,i){return t*=this.itemSize,this.normalized&&(n=En(n,this.array),i=En(i,this.array)),this.array[t+0]=n,this.array[t+1]=i,this}setXYZ(t,n,i,s){return t*=this.itemSize,this.normalized&&(n=En(n,this.array),i=En(i,this.array),s=En(s,this.array)),this.array[t+0]=n,this.array[t+1]=i,this.array[t+2]=s,this}setXYZW(t,n,i,s,r){return t*=this.itemSize,this.normalized&&(n=En(n,this.array),i=En(i,this.array),s=En(s,this.array),r=En(r,this.array)),this.array[t+0]=n,this.array[t+1]=i,this.array[t+2]=s,this.array[t+3]=r,this}onUpload(t){return this.onUploadCallback=t,this}clone(){return new this.constructor(this.array,this.itemSize).copy(this)}toJSON(){let t={itemSize:this.itemSize,type:this.array.constructor.name,array:Array.from(this.array),normalized:this.normalized};return t.name=this.name,t.usage=this.usage,t.gpuType=this.gpuType,t}dispose(){this.dispatchEvent({type:"dispose"})}};var Qo=class extends Ue{constructor(t,n,i){super(new Uint16Array(t),n,i)}};var ta=class extends Ue{constructor(t,n,i){super(new Uint32Array(t),n,i)}};var Ie=class extends Ue{constructor(t,n,i){super(new Float32Array(t),n,i)}},Ry=new Ms,Vo=new k,Tu=new k,Jr=class{constructor(t=new k,n=-1){this.isSphere=!0,this.center=t,this.radius=n}set(t,n){return this.center.copy(t),this.radius=n,this}setFromPoints(t,n){let i=this.center;n!==void 0?i.copy(n):Ry.setFromPoints(t).getCenter(i);let s=0;for(let r=0,o=t.length;r<o;r++)s=Math.max(s,i.distanceToSquared(t[r]));return this.radius=Math.sqrt(s),this}copy(t){return this.center.copy(t.center),this.radius=t.radius,this}isEmpty(){return this.radius<0}makeEmpty(){return this.center.set(0,0,0),this.radius=-1,this}containsPoint(t){return t.distanceToSquared(this.center)<=this.radius*this.radius}distanceToPoint(t){return t.distanceTo(this.center)-this.radius}intersectsSphere(t){let n=this.radius+t.radius;return t.center.distanceToSquared(this.center)<=n*n}intersectsBox(t){return t.intersectsSphere(this)}intersectsPlane(t){return Math.abs(t.distanceToPoint(this.center))<=this.radius}clampPoint(t,n){let i=this.center.distanceToSquared(t);return n.copy(t),i>this.radius*this.radius&&(n.sub(this.center).normalize(),n.multiplyScalar(this.radius).add(this.center)),n}getBoundingBox(t){return this.isEmpty()?(t.makeEmpty(),t):(t.set(this.center,this.center),t.expandByScalar(this.radius),t)}applyMatrix4(t){return this.center.applyMatrix4(t),this.radius=this.radius*t.getMaxScaleOnAxis(),this}translate(t){return this.center.add(t),this}expandByPoint(t){if(this.isEmpty())return this.center.copy(t),this.radius=0,this;Vo.subVectors(t,this.center);let n=Vo.lengthSq();if(n>this.radius*this.radius){let i=Math.sqrt(n),s=(i-this.radius)*.5;this.center.addScaledVector(Vo,s/i),this.radius+=s}return this}union(t){return t.isEmpty()?this:this.isEmpty()?(this.copy(t),this):(this.center.equals(t.center)===!0?this.radius=Math.max(this.radius,t.radius):(Tu.subVectors(t.center,this.center).setLength(t.radius),this.expandByPoint(Vo.copy(t.center).add(Tu)),this.expandByPoint(Vo.copy(t.center).sub(Tu))),this)}equals(t){return t.center.equals(this.center)&&t.radius===this.radius}clone(){return new this.constructor().copy(this)}toJSON(){return{radius:this.radius,center:this.center.toArray()}}fromJSON(t){return this.radius=t.radius,this.center.fromArray(t.center),this}},Cy=0,ei=new Ne,wu=new vn,zr=new k,Gn=new Ms,Ho=new Ms,an=new k,Ke=class e extends gi{constructor(){super(),this.isBufferGeometry=!0,Object.defineProperty(this,"id",{value:Cy++}),this.uuid=co(),this.name="",this.type="BufferGeometry",this.index=null,this.indirect=null,this.indirectOffset=0,this.attributes={},this.morphAttributes={},this.morphTargetsRelative=!1,this.groups=[],this.boundingBox=null,this.boundingSphere=null,this.drawRange={start:0,count:1/0},this.userData={},this._transformed=!1}getIndex(){return this.index}setIndex(t){return Array.isArray(t)?this.index=new(Qx(t)?ta:Qo)(t,1):this.index=t,this}setIndirect(t,n=0){return this.indirect=t,this.indirectOffset=n,this}getIndirect(){return this.indirect}getAttribute(t){return this.attributes[t]}setAttribute(t,n){return this.attributes[t]=n,this}deleteAttribute(t){return delete this.attributes[t],this}hasAttribute(t){return this.attributes[t]!==void 0}addGroup(t,n,i=0){this.groups.push({start:t,count:n,materialIndex:i})}clearGroups(){this.groups=[]}setDrawRange(t,n){this.drawRange.start=t,this.drawRange.count=n}applyMatrix4(t){let n=this.attributes.position;n!==void 0&&(n.applyMatrix4(t),n.needsUpdate=!0);let i=this.attributes.normal;if(i!==void 0){let r=new zt().getNormalMatrix(t);i.applyNormalMatrix(r),i.needsUpdate=!0}let s=this.attributes.tangent;return s!==void 0&&(s.transformDirection(t),s.needsUpdate=!0),this.boundingBox!==null&&this.computeBoundingBox(),this.boundingSphere!==null&&this.computeBoundingSphere(),this._transformed=!0,this}applyQuaternion(t){return ei.makeRotationFromQuaternion(t),this.applyMatrix4(ei),this}rotateX(t){return ei.makeRotationX(t),this.applyMatrix4(ei),this}rotateY(t){return ei.makeRotationY(t),this.applyMatrix4(ei),this}rotateZ(t){return ei.makeRotationZ(t),this.applyMatrix4(ei),this}translate(t,n,i){return ei.makeTranslation(t,n,i),this.applyMatrix4(ei),this}scale(t,n,i){return ei.makeScale(t,n,i),this.applyMatrix4(ei),this}lookAt(t){return wu.lookAt(t),wu.updateMatrix(),this.applyMatrix4(wu.matrix),this}center(){return this.computeBoundingBox(),this.boundingBox.getCenter(zr).negate(),this.translate(zr.x,zr.y,zr.z),this}setFromPoints(t){let n=this.getAttribute("position");if(n===void 0){let i=[];for(let s=0,r=t.length;s<r;s++){let o=t[s];i.push(o.x,o.y,o.z||0)}this.setAttribute("position",new Ie(i,3))}else{let i=Math.min(t.length,n.count);for(let s=0;s<i;s++){let r=t[s];n.setXYZ(s,r.x,r.y,r.z||0)}t.length>n.count&&Ot("BufferGeometry: Buffer size too small for points data. Use .dispose() and create a new geometry."),n.needsUpdate=!0}return this}computeBoundingBox(){this.boundingBox===null&&(this.boundingBox=new Ms);let t=this.attributes.position,n=this.morphAttributes.position;if(t&&t.isGLBufferAttribute){Bt("BufferGeometry.computeBoundingBox(): GLBufferAttribute requires a manual bounding box.",this),this.boundingBox.set(new k(-1/0,-1/0,-1/0),new k(1/0,1/0,1/0));return}if(t!==void 0){if(this.boundingBox.setFromBufferAttribute(t),n)for(let i=0,s=n.length;i<s;i++){let r=n[i];Gn.setFromBufferAttribute(r),this.morphTargetsRelative?(an.addVectors(this.boundingBox.min,Gn.min),this.boundingBox.expandByPoint(an),an.addVectors(this.boundingBox.max,Gn.max),this.boundingBox.expandByPoint(an)):(this.boundingBox.expandByPoint(Gn.min),this.boundingBox.expandByPoint(Gn.max))}}else this.boundingBox.makeEmpty();(isNaN(this.boundingBox.min.x)||isNaN(this.boundingBox.min.y)||isNaN(this.boundingBox.min.z))&&Bt('BufferGeometry.computeBoundingBox(): Computed min/max have NaN values. The "position" attribute is likely to have NaN values.',this)}computeBoundingSphere(){this.boundingSphere===null&&(this.boundingSphere=new Jr);let t=this.attributes.position,n=this.morphAttributes.position;if(t&&t.isGLBufferAttribute){Bt("BufferGeometry.computeBoundingSphere(): GLBufferAttribute requires a manual bounding sphere.",this),this.boundingSphere.set(new k,1/0);return}if(t){let i=this.boundingSphere.center;if(Gn.setFromBufferAttribute(t),n)for(let r=0,o=n.length;r<o;r++){let a=n[r];Ho.setFromBufferAttribute(a),this.morphTargetsRelative?(an.addVectors(Gn.min,Ho.min),Gn.expandByPoint(an),an.addVectors(Gn.max,Ho.max),Gn.expandByPoint(an)):(Gn.expandByPoint(Ho.min),Gn.expandByPoint(Ho.max))}Gn.getCenter(i);let s=0;for(let r=0,o=t.count;r<o;r++)an.fromBufferAttribute(t,r),s=Math.max(s,i.distanceToSquared(an));if(n)for(let r=0,o=n.length;r<o;r++){let a=n[r],c=this.morphTargetsRelative;for(let l=0,h=a.count;l<h;l++)an.fromBufferAttribute(a,l),c&&(zr.fromBufferAttribute(t,l),an.add(zr)),s=Math.max(s,i.distanceToSquared(an))}this.boundingSphere.radius=Math.sqrt(s),isNaN(this.boundingSphere.radius)&&Bt('BufferGeometry.computeBoundingSphere(): Computed radius is NaN. The "position" attribute is likely to have NaN values.',this)}}computeTangents(){let t=this.index,n=this.attributes;if(t===null||n.position===void 0||n.normal===void 0||n.uv===void 0){Bt("BufferGeometry: .computeTangents() failed. Missing required attributes (index, position, normal or uv)");return}let i=n.position,s=n.normal,r=n.uv,o=this.getAttribute("tangent");(o===void 0||o.count!==i.count)&&(o=new Ue(new Float32Array(4*i.count),4),this.setAttribute("tangent",o));let a=[],c=[];for(let y=0;y<i.count;y++)a[y]=new k,c[y]=new k;let l=new k,h=new k,d=new k,u=new kt,f=new kt,g=new kt,_=new k,p=new k;function m(y,T,C){l.fromBufferAttribute(i,y),h.fromBufferAttribute(i,T),d.fromBufferAttribute(i,C),u.fromBufferAttribute(r,y),f.fromBufferAttribute(r,T),g.fromBufferAttribute(r,C),h.sub(l),d.sub(l),f.sub(u),g.sub(u);let P=1/(f.x*g.y-g.x*f.y);isFinite(P)&&(_.copy(h).multiplyScalar(g.y).addScaledVector(d,-f.y).multiplyScalar(P),p.copy(d).multiplyScalar(f.x).addScaledVector(h,-g.x).multiplyScalar(P),a[y].add(_),a[T].add(_),a[C].add(_),c[y].add(p),c[T].add(p),c[C].add(p))}let M=this.groups;M.length===0&&(M=[{start:0,count:t.count}]);for(let y=0,T=M.length;y<T;++y){let C=M[y],P=C.start,U=C.count;for(let O=P,I=P+U;O<I;O+=3)m(t.getX(O+0),t.getX(O+1),t.getX(O+2))}let A=new k,v=new k,E=new k,b=new k;function w(y){E.fromBufferAttribute(s,y),b.copy(E);let T=a[y];A.copy(T),A.sub(E.multiplyScalar(E.dot(T))).normalize(),v.crossVectors(b,T);let P=v.dot(c[y])<0?-1:1;o.setXYZW(y,A.x,A.y,A.z,P)}for(let y=0,T=M.length;y<T;++y){let C=M[y],P=C.start,U=C.count;for(let O=P,I=P+U;O<I;O+=3)w(t.getX(O+0)),w(t.getX(O+1)),w(t.getX(O+2))}this._transformed=!0}computeVertexNormals(){let t=this.index,n=this.getAttribute("position");if(n!==void 0){let i=this.getAttribute("normal");if(i===void 0||i.count!==n.count)i=new Ue(new Float32Array(n.count*3),3),this.setAttribute("normal",i);else for(let u=0,f=i.count;u<f;u++)i.setXYZ(u,0,0,0);let s=new k,r=new k,o=new k,a=new k,c=new k,l=new k,h=new k,d=new k;if(t)for(let u=0,f=t.count;u<f;u+=3){let g=t.getX(u+0),_=t.getX(u+1),p=t.getX(u+2);s.fromBufferAttribute(n,g),r.fromBufferAttribute(n,_),o.fromBufferAttribute(n,p),h.subVectors(o,r),d.subVectors(s,r),h.cross(d),a.fromBufferAttribute(i,g),c.fromBufferAttribute(i,_),l.fromBufferAttribute(i,p),a.add(h),c.add(h),l.add(h),i.setXYZ(g,a.x,a.y,a.z),i.setXYZ(_,c.x,c.y,c.z),i.setXYZ(p,l.x,l.y,l.z)}else for(let u=0,f=n.count;u<f;u+=3)s.fromBufferAttribute(n,u+0),r.fromBufferAttribute(n,u+1),o.fromBufferAttribute(n,u+2),h.subVectors(o,r),d.subVectors(s,r),h.cross(d),i.setXYZ(u+0,h.x,h.y,h.z),i.setXYZ(u+1,h.x,h.y,h.z),i.setXYZ(u+2,h.x,h.y,h.z);this.normalizeNormals(),i.needsUpdate=!0}}normalizeNormals(){let t=this.attributes.normal;for(let n=0,i=t.count;n<i;n++)an.fromBufferAttribute(t,n),an.normalize(),t.setXYZ(n,an.x,an.y,an.z)}toNonIndexed(){function t(a,c){let l=a.array,h=a.itemSize,d=a.normalized,u=new l.constructor(c.length*h),f=0,g=0;for(let _=0,p=c.length;_<p;_++){a.isInterleavedBufferAttribute?f=c[_]*a.data.stride+a.offset:f=c[_]*h;for(let m=0;m<h;m++)u[g++]=l[f++]}return new Ue(u,h,d)}if(this.index===null)return Ot("BufferGeometry.toNonIndexed(): BufferGeometry is already non-indexed."),this;let n=new e,i=this.index.array,s=this.attributes;for(let a in s){let c=s[a],l=t(c,i);n.setAttribute(a,l)}let r=this.morphAttributes;for(let a in r){let c=[],l=r[a];for(let h=0,d=l.length;h<d;h++){let u=l[h],f=t(u,i);c.push(f)}n.morphAttributes[a]=c}n.morphTargetsRelative=this.morphTargetsRelative;let o=this.groups;for(let a=0,c=o.length;a<c;a++){let l=o[a];n.addGroup(l.start,l.count,l.materialIndex)}return n}toJSON(){let t={metadata:{version:4.7,type:"BufferGeometry",generator:"BufferGeometry.toJSON"}};if(t.uuid=this.uuid,t.type=this.parameters!==void 0&&this._transformed===!0?"BufferGeometry":this.type,t.name=this.name,Object.keys(this.userData).length>0&&(t.userData=this.userData),this.parameters!==void 0&&this._transformed!==!0){let c=this.parameters;for(let l in c)c[l]!==void 0&&(t[l]=c[l]);return t}t.data={attributes:{}};let n=this.index;n!==null&&(t.data.index={type:n.array.constructor.name,array:Array.prototype.slice.call(n.array)});let i=this.attributes;for(let c in i){let l=i[c];t.data.attributes[c]=l.toJSON(t.data)}let s={},r=!1;for(let c in this.morphAttributes){let l=this.morphAttributes[c],h=[];for(let d=0,u=l.length;d<u;d++){let f=l[d];h.push(f.toJSON(t.data))}h.length>0&&(s[c]=h,r=!0)}r&&(t.data.morphAttributes=s,t.data.morphTargetsRelative=this.morphTargetsRelative);let o=this.groups;o.length>0&&(t.data.groups=JSON.parse(JSON.stringify(o)));let a=this.boundingSphere;return a!==null&&(t.data.boundingSphere=a.toJSON()),t}clone(){return new this.constructor().copy(this)}copy(t){this.index=null,this.attributes={},this.morphAttributes={},this.groups=[],this.boundingBox=null,this.boundingSphere=null;let n={};this.name=t.name;let i=t.index;i!==null&&this.setIndex(i.clone());let s=t.attributes;for(let l in s){let h=s[l];this.setAttribute(l,h.clone(n))}let r=t.morphAttributes;for(let l in r){let h=[],d=r[l];for(let u=0,f=d.length;u<f;u++)h.push(d[u].clone(n));this.morphAttributes[l]=h}this.morphTargetsRelative=t.morphTargetsRelative;let o=t.groups;for(let l=0,h=o.length;l<h;l++){let d=o[l];this.addGroup(d.start,d.count,d.materialIndex)}let a=t.boundingBox;a!==null&&(this.boundingBox=a.clone());let c=t.boundingSphere;return c!==null&&(this.boundingSphere=c.clone()),this.drawRange.start=t.drawRange.start,this.drawRange.count=t.drawRange.count,this.userData=t.userData,this._transformed=t._transformed,this}dispose(){this.dispatchEvent({type:"dispose"})}};var Ru=new k,Iy=new k,Py=new zt,Vn=class{constructor(t=new k(1,0,0),n=0){this.isPlane=!0,this.normal=t,this.constant=n}set(t,n){return this.normal.copy(t),this.constant=n,this}setComponents(t,n,i,s){return this.normal.set(t,n,i),this.constant=s,this}setFromNormalAndCoplanarPoint(t,n){return this.normal.copy(t),this.constant=-n.dot(this.normal),this}setFromCoplanarPoints(t,n,i){let s=Ru.subVectors(i,n).cross(Iy.subVectors(t,n)).normalize();return this.setFromNormalAndCoplanarPoint(s,t),this}copy(t){return this.normal.copy(t.normal),this.constant=t.constant,this}normalize(){let t=1/this.normal.length();return this.normal.multiplyScalar(t),this.constant*=t,this}negate(){return this.constant*=-1,this.normal.negate(),this}distanceToPoint(t){return this.normal.dot(t)+this.constant}distanceToSphere(t){return this.distanceToPoint(t.center)-t.radius}projectPoint(t,n){return n.copy(t).addScaledVector(this.normal,-this.distanceToPoint(t))}intersectLine(t,n,i=!0){let s=t.delta(Ru),r=this.normal.dot(s);if(r===0)return this.distanceToPoint(t.start)===0?n.copy(t.start):null;let o=-(t.start.dot(this.normal)+this.constant)/r;return i===!0&&(o<0||o>1)?null:n.copy(t.start).addScaledVector(s,o)}intersectsLine(t){let n=this.distanceToPoint(t.start),i=this.distanceToPoint(t.end);return n<0&&i>0||i<0&&n>0}intersectsBox(t){return t.intersectsPlane(this)}intersectsSphere(t){return t.intersectsPlane(this)}coplanarPoint(t){return t.copy(this.normal).multiplyScalar(-this.constant)}applyMatrix4(t,n){let i=n||Py.getNormalMatrix(t),s=this.coplanarPoint(Ru).applyMatrix4(t),r=this.normal.applyMatrix3(i).normalize();return this.constant=-s.dot(r),this}translate(t){return this.constant-=t.dot(this.normal),this}equals(t){return t.normal.equals(this.normal)&&t.constant===this.constant}clone(){return new this.constructor().copy(this)}toJSON(){return{normal:this.normal.toArray(),constant:this.constant}}fromJSON(t){return this.normal.fromArray(t.normal),this.constant=t.constant,this}},Ly=0,bs=class extends gi{constructor(){super(),this.isMaterial=!0,Object.defineProperty(this,"id",{value:Ly++}),this.uuid=co(),this.name="",this.type="Material",this.blending=ro,this.side=Is,this.vertexColors=!1,this.opacity=1,this.transparent=!1,this.alphaHash=!1,this.blendSrc=Wu,this.blendDst=Xu,this.blendEquation=sr,this.blendSrcAlpha=null,this.blendDstAlpha=null,this.blendEquationAlpha=null,this.blendColor=new Ft(0,0,0),this.blendAlpha=0,this.depthFunc=Yr,this.depthTest=!0,this.depthWrite=!0,this.stencilWriteMask=255,this.stencilFunc=Fm,this.stencilRef=0,this.stencilFuncMask=255,this.stencilFail=yc,this.stencilZFail=yc,this.stencilZPass=yc,this.stencilWrite=!1,this.clippingPlanes=null,this.clipIntersection=!1,this.clipShadows=!1,this.shadowSide=null,this.colorWrite=!0,this.precision=null,this.polygonOffset=!1,this.polygonOffsetFactor=0,this.polygonOffsetUnits=0,this.dithering=!1,this.alphaToCoverage=!1,this.premultipliedAlpha=!1,this.forceSinglePass=!1,this.allowOverride=!0,this.visible=!0,this.toneMapped=!0,this.userData={},this.version=0,this._alphaTest=0}get alphaTest(){return this._alphaTest}set alphaTest(t){this._alphaTest>0!=t>0&&this.version++,this._alphaTest=t}onBeforeRender(){}onBeforeCompile(){}customProgramCacheKey(){return this.onBeforeCompile.toString()}setValues(t){if(t!==void 0)for(let n in t){let i=t[n];if(i===void 0){Ot(`Material: parameter '${n}' has value of undefined.`);continue}let s=this[n];if(s===void 0){Ot(`Material: '${n}' is not a property of THREE.${this.type}.`);continue}s&&s.isColor?s.set(i):s&&s.isVector2&&i&&i.isVector2||s&&s.isEuler&&i&&i.isEuler||s&&s.isVector3&&i&&i.isVector3?s.copy(i):this[n]=i}}toJSON(t){let n=t===void 0||typeof t=="string";n&&(t={textures:{},images:{}});let i={metadata:{version:4.7,type:"Material",generator:"Material.toJSON"}};i.uuid=this.uuid,i.type=this.type,i.blending=this.blending,i.side=this.side,i.shadowSide=this.shadowSide,i.vertexColors=this.vertexColors,i.opacity=this.opacity,i.transparent=this.transparent,i.blendSrc=this.blendSrc,i.blendDst=this.blendDst,i.blendEquation=this.blendEquation,i.blendSrcAlpha=this.blendSrcAlpha,i.blendDstAlpha=this.blendDstAlpha,i.blendEquationAlpha=this.blendEquationAlpha,i.blendColor=this.blendColor.getHex(),i.blendAlpha=this.blendAlpha,i.depthFunc=this.depthFunc,i.depthTest=this.depthTest,i.depthWrite=this.depthWrite,i.colorWrite=this.colorWrite,i.clipIntersection=this.clipIntersection,i.clipShadows=this.clipShadows,i.stencilWriteMask=this.stencilWriteMask,i.stencilFunc=this.stencilFunc,i.stencilRef=this.stencilRef,i.stencilFuncMask=this.stencilFuncMask,i.stencilFail=this.stencilFail,i.stencilZFail=this.stencilZFail,i.stencilZPass=this.stencilZPass,i.stencilWrite=this.stencilWrite,i.polygonOffset=this.polygonOffset,i.polygonOffsetFactor=this.polygonOffsetFactor,i.polygonOffsetUnits=this.polygonOffsetUnits,i.dithering=this.dithering,i.alphaTest=this.alphaTest,i.alphaHash=this.alphaHash,i.alphaToCoverage=this.alphaToCoverage,i.premultipliedAlpha=this.premultipliedAlpha,i.forceSinglePass=this.forceSinglePass,i.allowOverride=this.allowOverride,i.visible=this.visible,i.toneMapped=this.toneMapped,i.name=this.name,this.color&&this.color.isColor&&(i.color=this.color.getHex()),this.roughness!==void 0&&(i.roughness=this.roughness),this.metalness!==void 0&&(i.metalness=this.metalness),this.sheen!==void 0&&(i.sheen=this.sheen),this.sheenColor&&this.sheenColor.isColor&&(i.sheenColor=this.sheenColor.getHex()),this.sheenRoughness!==void 0&&(i.sheenRoughness=this.sheenRoughness),this.emissive&&this.emissive.isColor&&(i.emissive=this.emissive.getHex()),this.emissiveIntensity!==void 0&&(i.emissiveIntensity=this.emissiveIntensity),this.specular&&this.specular.isColor&&(i.specular=this.specular.getHex()),this.specularIntensity!==void 0&&(i.specularIntensity=this.specularIntensity),this.specularColor&&this.specularColor.isColor&&(i.specularColor=this.specularColor.getHex()),this.shininess!==void 0&&(i.shininess=this.shininess),this.clearcoat!==void 0&&(i.clearcoat=this.clearcoat),this.clearcoatRoughness!==void 0&&(i.clearcoatRoughness=this.clearcoatRoughness),this.clearcoatMap&&this.clearcoatMap.isTexture&&(i.clearcoatMap=this.clearcoatMap.toJSON(t).uuid),this.clearcoatRoughnessMap&&this.clearcoatRoughnessMap.isTexture&&(i.clearcoatRoughnessMap=this.clearcoatRoughnessMap.toJSON(t).uuid),this.clearcoatNormalMap&&this.clearcoatNormalMap.isTexture&&(i.clearcoatNormalMap=this.clearcoatNormalMap.toJSON(t).uuid,i.clearcoatNormalScale=this.clearcoatNormalScale.toArray()),this.sheenColorMap&&this.sheenColorMap.isTexture&&(i.sheenColorMap=this.sheenColorMap.toJSON(t).uuid),this.sheenRoughnessMap&&this.sheenRoughnessMap.isTexture&&(i.sheenRoughnessMap=this.sheenRoughnessMap.toJSON(t).uuid),this.dispersion!==void 0&&(i.dispersion=this.dispersion),this.retroreflectivity!==void 0&&(i.retroreflectivity=this.retroreflectivity),this.iridescence!==void 0&&(i.iridescence=this.iridescence),this.iridescenceIOR!==void 0&&(i.iridescenceIOR=this.iridescenceIOR),this.iridescenceThicknessRange!==void 0&&(i.iridescenceThicknessRange=this.iridescenceThicknessRange),this.iridescenceMap&&this.iridescenceMap.isTexture&&(i.iridescenceMap=this.iridescenceMap.toJSON(t).uuid),this.iridescenceThicknessMap&&this.iridescenceThicknessMap.isTexture&&(i.iridescenceThicknessMap=this.iridescenceThicknessMap.toJSON(t).uuid),this.anisotropy!==void 0&&(i.anisotropy=this.anisotropy),this.anisotropyRotation!==void 0&&(i.anisotropyRotation=this.anisotropyRotation),this.anisotropyMap&&this.anisotropyMap.isTexture&&(i.anisotropyMap=this.anisotropyMap.toJSON(t).uuid),this.map&&this.map.isTexture&&(i.map=this.map.toJSON(t).uuid),this.matcap&&this.matcap.isTexture&&(i.matcap=this.matcap.toJSON(t).uuid),this.alphaMap&&this.alphaMap.isTexture&&(i.alphaMap=this.alphaMap.toJSON(t).uuid),this.lightMap&&this.lightMap.isTexture&&(i.lightMap=this.lightMap.toJSON(t).uuid,i.lightMapIntensity=this.lightMapIntensity),this.aoMap&&this.aoMap.isTexture&&(i.aoMap=this.aoMap.toJSON(t).uuid,i.aoMapIntensity=this.aoMapIntensity),this.bumpMap&&this.bumpMap.isTexture&&(i.bumpMap=this.bumpMap.toJSON(t).uuid,i.bumpScale=this.bumpScale),this.normalMap&&this.normalMap.isTexture&&(i.normalMap=this.normalMap.toJSON(t).uuid,i.normalMapType=this.normalMapType,i.normalScale=this.normalScale.toArray()),this.displacementMap&&this.displacementMap.isTexture&&(i.displacementMap=this.displacementMap.toJSON(t).uuid,i.displacementScale=this.displacementScale,i.displacementBias=this.displacementBias),this.roughnessMap&&this.roughnessMap.isTexture&&(i.roughnessMap=this.roughnessMap.toJSON(t).uuid),this.metalnessMap&&this.metalnessMap.isTexture&&(i.metalnessMap=this.metalnessMap.toJSON(t).uuid),this.emissiveMap&&this.emissiveMap.isTexture&&(i.emissiveMap=this.emissiveMap.toJSON(t).uuid),this.specularMap&&this.specularMap.isTexture&&(i.specularMap=this.specularMap.toJSON(t).uuid),this.specularIntensityMap&&this.specularIntensityMap.isTexture&&(i.specularIntensityMap=this.specularIntensityMap.toJSON(t).uuid),this.specularColorMap&&this.specularColorMap.isTexture&&(i.specularColorMap=this.specularColorMap.toJSON(t).uuid),this.envMap&&this.envMap.isTexture&&(i.envMap=this.envMap.toJSON(t).uuid,this.combine!==void 0&&(i.combine=this.combine)),this.envMapRotation!==void 0&&(i.envMapRotation=this.envMapRotation.toArray()),this.envMapIntensity!==void 0&&(i.envMapIntensity=this.envMapIntensity),this.reflectivity!==void 0&&(i.reflectivity=this.reflectivity),this.refractionRatio!==void 0&&(i.refractionRatio=this.refractionRatio),this.gradientMap&&this.gradientMap.isTexture&&(i.gradientMap=this.gradientMap.toJSON(t).uuid),this.transmission!==void 0&&(i.transmission=this.transmission),this.transmissionMap&&this.transmissionMap.isTexture&&(i.transmissionMap=this.transmissionMap.toJSON(t).uuid),this.thickness!==void 0&&(i.thickness=this.thickness),this.thicknessMap&&this.thicknessMap.isTexture&&(i.thicknessMap=this.thicknessMap.toJSON(t).uuid),this.attenuationDistance!==void 0&&(i.attenuationDistance=this.attenuationDistance),this.attenuationColor!==void 0&&(i.attenuationColor=this.attenuationColor.getHex()),this.size!==void 0&&(i.size=this.size),this.sizeAttenuation!==void 0&&(i.sizeAttenuation=this.sizeAttenuation),Array.isArray(this.clippingPlanes)&&this.clippingPlanes.length>0&&(i.clippingPlanes=this.clippingPlanes.map(r=>r.toJSON())),this.rotation!==void 0&&(i.rotation=this.rotation),this.depthPacking!==void 0&&(i.depthPacking=this.depthPacking),this.linewidth!==void 0&&(i.linewidth=this.linewidth),this.linecap!==void 0&&(i.linecap=this.linecap),this.linejoin!==void 0&&(i.linejoin=this.linejoin),this.dashSize!==void 0&&(i.dashSize=this.dashSize),this.gapSize!==void 0&&(i.gapSize=this.gapSize),this.scale!==void 0&&(i.scale=this.scale),this.wireframe!==void 0&&(i.wireframe=this.wireframe),this.wireframeLinewidth!==void 0&&(i.wireframeLinewidth=this.wireframeLinewidth),this.wireframeLinecap!==void 0&&(i.wireframeLinecap=this.wireframeLinecap),this.wireframeLinejoin!==void 0&&(i.wireframeLinejoin=this.wireframeLinejoin),this.flatShading!==void 0&&(i.flatShading=this.flatShading),this.fog!==void 0&&(i.fog=this.fog),Object.keys(this.userData).length>0&&(i.userData=this.userData);function s(r){let o=[];for(let a in r){let c=r[a];delete c.metadata,o.push(c)}return o}if(n){let r=s(t.textures),o=s(t.images);r.length>0&&(i.textures=r),o.length>0&&(i.images=o)}return i}fromJSON(t,n){if(t.uuid!==void 0&&(this.uuid=t.uuid),t.name!==void 0&&(this.name=t.name),t.color!==void 0&&this.color!==void 0&&this.color.setHex(t.color),t.roughness!==void 0&&(this.roughness=t.roughness),t.metalness!==void 0&&(this.metalness=t.metalness),t.sheen!==void 0&&(this.sheen=t.sheen),t.sheenColor!==void 0&&(this.sheenColor=new Ft().setHex(t.sheenColor)),t.sheenRoughness!==void 0&&(this.sheenRoughness=t.sheenRoughness),t.emissive!==void 0&&this.emissive!==void 0&&this.emissive.setHex(t.emissive),t.specular!==void 0&&this.specular!==void 0&&this.specular.setHex(t.specular),t.specularIntensity!==void 0&&(this.specularIntensity=t.specularIntensity),t.specularColor!==void 0&&this.specularColor!==void 0&&this.specularColor.setHex(t.specularColor),t.shininess!==void 0&&(this.shininess=t.shininess),t.clearcoat!==void 0&&(this.clearcoat=t.clearcoat),t.clearcoatRoughness!==void 0&&(this.clearcoatRoughness=t.clearcoatRoughness),t.dispersion!==void 0&&(this.dispersion=t.dispersion),t.retroreflectivity!==void 0&&(this.retroreflectivity=t.retroreflectivity),t.iridescence!==void 0&&(this.iridescence=t.iridescence),t.iridescenceIOR!==void 0&&(this.iridescenceIOR=t.iridescenceIOR),t.iridescenceThicknessRange!==void 0&&(this.iridescenceThicknessRange=t.iridescenceThicknessRange),t.transmission!==void 0&&(this.transmission=t.transmission),t.thickness!==void 0&&(this.thickness=t.thickness),t.attenuationDistance!==void 0&&(this.attenuationDistance=t.attenuationDistance),t.attenuationColor!==void 0&&this.attenuationColor!==void 0&&this.attenuationColor.setHex(t.attenuationColor),t.anisotropy!==void 0&&(this.anisotropy=t.anisotropy),t.anisotropyRotation!==void 0&&(this.anisotropyRotation=t.anisotropyRotation),t.fog!==void 0&&(this.fog=t.fog),t.flatShading!==void 0&&(this.flatShading=t.flatShading),t.blending!==void 0&&(this.blending=t.blending),t.combine!==void 0&&(this.combine=t.combine),t.side!==void 0&&(this.side=t.side),t.shadowSide!==void 0&&(this.shadowSide=t.shadowSide),t.opacity!==void 0&&(this.opacity=t.opacity),t.transparent!==void 0&&(this.transparent=t.transparent),t.alphaTest!==void 0&&(this.alphaTest=t.alphaTest),t.alphaHash!==void 0&&(this.alphaHash=t.alphaHash),t.depthFunc!==void 0&&(this.depthFunc=t.depthFunc),t.depthTest!==void 0&&(this.depthTest=t.depthTest),t.depthWrite!==void 0&&(this.depthWrite=t.depthWrite),t.colorWrite!==void 0&&(this.colorWrite=t.colorWrite),t.clippingPlanes!==void 0&&(this.clippingPlanes=t.clippingPlanes.map(i=>new Vn().fromJSON(i))),t.clipIntersection!==void 0&&(this.clipIntersection=t.clipIntersection),t.clipShadows!==void 0&&(this.clipShadows=t.clipShadows),t.depthPacking!==void 0&&(this.depthPacking=t.depthPacking),t.blendSrc!==void 0&&(this.blendSrc=t.blendSrc),t.blendDst!==void 0&&(this.blendDst=t.blendDst),t.blendEquation!==void 0&&(this.blendEquation=t.blendEquation),t.blendSrcAlpha!==void 0&&(this.blendSrcAlpha=t.blendSrcAlpha),t.blendDstAlpha!==void 0&&(this.blendDstAlpha=t.blendDstAlpha),t.blendEquationAlpha!==void 0&&(this.blendEquationAlpha=t.blendEquationAlpha),t.blendColor!==void 0&&this.blendColor!==void 0&&this.blendColor.setHex(t.blendColor),t.blendAlpha!==void 0&&(this.blendAlpha=t.blendAlpha),t.stencilWriteMask!==void 0&&(this.stencilWriteMask=t.stencilWriteMask),t.stencilFunc!==void 0&&(this.stencilFunc=t.stencilFunc),t.stencilRef!==void 0&&(this.stencilRef=t.stencilRef),t.stencilFuncMask!==void 0&&(this.stencilFuncMask=t.stencilFuncMask),t.stencilFail!==void 0&&(this.stencilFail=t.stencilFail),t.stencilZFail!==void 0&&(this.stencilZFail=t.stencilZFail),t.stencilZPass!==void 0&&(this.stencilZPass=t.stencilZPass),t.stencilWrite!==void 0&&(this.stencilWrite=t.stencilWrite),t.wireframe!==void 0&&(this.wireframe=t.wireframe),t.wireframeLinewidth!==void 0&&(this.wireframeLinewidth=t.wireframeLinewidth),t.wireframeLinecap!==void 0&&(this.wireframeLinecap=t.wireframeLinecap),t.wireframeLinejoin!==void 0&&(this.wireframeLinejoin=t.wireframeLinejoin),t.rotation!==void 0&&(this.rotation=t.rotation),t.linewidth!==void 0&&(this.linewidth=t.linewidth),t.linecap!==void 0&&(this.linecap=t.linecap),t.linejoin!==void 0&&(this.linejoin=t.linejoin),t.dashSize!==void 0&&(this.dashSize=t.dashSize),t.gapSize!==void 0&&(this.gapSize=t.gapSize),t.scale!==void 0&&(this.scale=t.scale),t.polygonOffset!==void 0&&(this.polygonOffset=t.polygonOffset),t.polygonOffsetFactor!==void 0&&(this.polygonOffsetFactor=t.polygonOffsetFactor),t.polygonOffsetUnits!==void 0&&(this.polygonOffsetUnits=t.polygonOffsetUnits),t.dithering!==void 0&&(this.dithering=t.dithering),t.alphaToCoverage!==void 0&&(this.alphaToCoverage=t.alphaToCoverage),t.premultipliedAlpha!==void 0&&(this.premultipliedAlpha=t.premultipliedAlpha),t.forceSinglePass!==void 0&&(this.forceSinglePass=t.forceSinglePass),t.allowOverride!==void 0&&(this.allowOverride=t.allowOverride),t.visible!==void 0&&(this.visible=t.visible),t.toneMapped!==void 0&&(this.toneMapped=t.toneMapped),t.userData!==void 0&&(this.userData=t.userData),t.vertexColors!==void 0&&(typeof t.vertexColors=="number"?this.vertexColors=t.vertexColors>0:this.vertexColors=t.vertexColors),t.size!==void 0&&(this.size=t.size),t.sizeAttenuation!==void 0&&(this.sizeAttenuation=t.sizeAttenuation),t.map!==void 0&&(this.map=n[t.map]||null),t.matcap!==void 0&&(this.matcap=n[t.matcap]||null),t.alphaMap!==void 0&&(this.alphaMap=n[t.alphaMap]||null),t.bumpMap!==void 0&&(this.bumpMap=n[t.bumpMap]||null),t.bumpScale!==void 0&&(this.bumpScale=t.bumpScale),t.normalMap!==void 0&&(this.normalMap=n[t.normalMap]||null),t.normalMapType!==void 0&&(this.normalMapType=t.normalMapType),t.normalScale!==void 0){let i=t.normalScale;Array.isArray(i)===!1&&(i=[i,i]),this.normalScale=new kt().fromArray(i)}return t.displacementMap!==void 0&&(this.displacementMap=n[t.displacementMap]||null),t.displacementScale!==void 0&&(this.displacementScale=t.displacementScale),t.displacementBias!==void 0&&(this.displacementBias=t.displacementBias),t.roughnessMap!==void 0&&(this.roughnessMap=n[t.roughnessMap]||null),t.metalnessMap!==void 0&&(this.metalnessMap=n[t.metalnessMap]||null),t.emissiveMap!==void 0&&(this.emissiveMap=n[t.emissiveMap]||null),t.emissiveIntensity!==void 0&&(this.emissiveIntensity=t.emissiveIntensity),t.specularMap!==void 0&&(this.specularMap=n[t.specularMap]||null),t.specularIntensityMap!==void 0&&(this.specularIntensityMap=n[t.specularIntensityMap]||null),t.specularColorMap!==void 0&&(this.specularColorMap=n[t.specularColorMap]||null),t.envMap!==void 0&&(this.envMap=n[t.envMap]||null),t.envMapRotation!==void 0&&this.envMapRotation.fromArray(t.envMapRotation),t.envMapIntensity!==void 0&&(this.envMapIntensity=t.envMapIntensity),t.reflectivity!==void 0&&(this.reflectivity=t.reflectivity),t.refractionRatio!==void 0&&(this.refractionRatio=t.refractionRatio),t.lightMap!==void 0&&(this.lightMap=n[t.lightMap]||null),t.lightMapIntensity!==void 0&&(this.lightMapIntensity=t.lightMapIntensity),t.aoMap!==void 0&&(this.aoMap=n[t.aoMap]||null),t.aoMapIntensity!==void 0&&(this.aoMapIntensity=t.aoMapIntensity),t.gradientMap!==void 0&&(this.gradientMap=n[t.gradientMap]||null),t.clearcoatMap!==void 0&&(this.clearcoatMap=n[t.clearcoatMap]||null),t.clearcoatRoughnessMap!==void 0&&(this.clearcoatRoughnessMap=n[t.clearcoatRoughnessMap]||null),t.clearcoatNormalMap!==void 0&&(this.clearcoatNormalMap=n[t.clearcoatNormalMap]||null),t.clearcoatNormalScale!==void 0&&(this.clearcoatNormalScale=new kt().fromArray(t.clearcoatNormalScale)),t.iridescenceMap!==void 0&&(this.iridescenceMap=n[t.iridescenceMap]||null),t.iridescenceThicknessMap!==void 0&&(this.iridescenceThicknessMap=n[t.iridescenceThicknessMap]||null),t.transmissionMap!==void 0&&(this.transmissionMap=n[t.transmissionMap]||null),t.thicknessMap!==void 0&&(this.thicknessMap=n[t.thicknessMap]||null),t.anisotropyMap!==void 0&&(this.anisotropyMap=n[t.anisotropyMap]||null),t.sheenColorMap!==void 0&&(this.sheenColorMap=n[t.sheenColorMap]||null),t.sheenRoughnessMap!==void 0&&(this.sheenRoughnessMap=n[t.sheenRoughnessMap]||null),this}clone(){return new this.constructor().copy(this)}copy(t){this.name=t.name,this.blending=t.blending,this.side=t.side,this.vertexColors=t.vertexColors,this.opacity=t.opacity,this.transparent=t.transparent,this.blendSrc=t.blendSrc,this.blendDst=t.blendDst,this.blendEquation=t.blendEquation,this.blendSrcAlpha=t.blendSrcAlpha,this.blendDstAlpha=t.blendDstAlpha,this.blendEquationAlpha=t.blendEquationAlpha,this.blendColor.copy(t.blendColor),this.blendAlpha=t.blendAlpha,this.depthFunc=t.depthFunc,this.depthTest=t.depthTest,this.depthWrite=t.depthWrite,this.stencilWriteMask=t.stencilWriteMask,this.stencilFunc=t.stencilFunc,this.stencilRef=t.stencilRef,this.stencilFuncMask=t.stencilFuncMask,this.stencilFail=t.stencilFail,this.stencilZFail=t.stencilZFail,this.stencilZPass=t.stencilZPass,this.stencilWrite=t.stencilWrite;let n=t.clippingPlanes,i=null;if(n!==null){let s=n.length;i=new Array(s);for(let r=0;r!==s;++r)i[r]=n[r].clone()}return this.clippingPlanes=i,this.clipIntersection=t.clipIntersection,this.clipShadows=t.clipShadows,this.shadowSide=t.shadowSide,this.colorWrite=t.colorWrite,this.precision=t.precision,this.polygonOffset=t.polygonOffset,this.polygonOffsetFactor=t.polygonOffsetFactor,this.polygonOffsetUnits=t.polygonOffsetUnits,this.dithering=t.dithering,this.alphaTest=t.alphaTest,this.alphaHash=t.alphaHash,this.alphaToCoverage=t.alphaToCoverage,this.premultipliedAlpha=t.premultipliedAlpha,this.forceSinglePass=t.forceSinglePass,this.allowOverride=t.allowOverride,this.visible=t.visible,this.toneMapped=t.toneMapped,this.userData=JSON.parse(JSON.stringify(t.userData)),this}dispose(){this.dispatchEvent({type:"dispose"})}set needsUpdate(t){t===!0&&this.version++}};var Zi=new k,Cu=new k,oc=new k,ac=new k,Qr=class{constructor(t=new k,n=new k(0,0,-1)){this.origin=t,this.direction=n}set(t,n){return this.origin.copy(t),this.direction.copy(n),this}copy(t){return this.origin.copy(t.origin),this.direction.copy(t.direction),this}at(t,n){return n.copy(this.origin).addScaledVector(this.direction,t)}lookAt(t){return this.direction.copy(t).sub(this.origin).normalize(),this}recast(t){return this.origin.copy(this.at(t,Zi)),this}closestPointToPoint(t,n){n.subVectors(t,this.origin);let i=n.dot(this.direction);return i<0?n.copy(this.origin):n.copy(this.origin).addScaledVector(this.direction,i)}distanceToPoint(t){return Math.sqrt(this.distanceSqToPoint(t))}distanceSqToPoint(t){let n=Zi.subVectors(t,this.origin).dot(this.direction);return n<0?this.origin.distanceToSquared(t):(Zi.copy(this.origin).addScaledVector(this.direction,n),Zi.distanceToSquared(t))}distanceSqToSegment(t,n,i,s){Cu.copy(t).add(n).multiplyScalar(.5),oc.copy(n).sub(t).normalize(),ac.copy(this.origin).sub(Cu);let r=t.distanceTo(n)*.5,o=-this.direction.dot(oc),a=ac.dot(this.direction),c=-ac.dot(oc),l=ac.lengthSq(),h=Math.abs(1-o*o),d,u,f,g;if(h>0)if(d=o*c-a,u=o*a-c,g=r*h,d>=0)if(u>=-g)if(u<=g){let _=1/h;d*=_,u*=_,f=d*(d+o*u+2*a)+u*(o*d+u+2*c)+l}else u=r,d=Math.max(0,-(o*u+a)),f=-d*d+u*(u+2*c)+l;else u=-r,d=Math.max(0,-(o*u+a)),f=-d*d+u*(u+2*c)+l;else u<=-g?(d=Math.max(0,-(-o*r+a)),u=d>0?-r:Math.min(Math.max(-r,-c),r),f=-d*d+u*(u+2*c)+l):u<=g?(d=0,u=Math.min(Math.max(-r,-c),r),f=u*(u+2*c)+l):(d=Math.max(0,-(o*r+a)),u=d>0?r:Math.min(Math.max(-r,-c),r),f=-d*d+u*(u+2*c)+l);else u=o>0?-r:r,d=Math.max(0,-(o*u+a)),f=-d*d+u*(u+2*c)+l;return i&&i.copy(this.origin).addScaledVector(this.direction,d),s&&s.copy(Cu).addScaledVector(oc,u),f}intersectSphere(t,n){if(t.radius<0)return null;Zi.subVectors(t.center,this.origin);let i=Zi.dot(this.direction),s=Zi.dot(Zi)-i*i,r=t.radius*t.radius;if(s>r)return null;let o=Math.sqrt(r-s),a=i-o,c=i+o;return c<0?null:a<0?this.at(c,n):this.at(a,n)}intersectsSphere(t){return t.radius<0?!1:this.distanceSqToPoint(t.center)<=t.radius*t.radius}distanceToPlane(t){let n=t.normal.dot(this.direction);if(n===0)return t.distanceToPoint(this.origin)===0?0:null;let i=-(this.origin.dot(t.normal)+t.constant)/n;return i>=0?i:null}intersectPlane(t,n){let i=this.distanceToPlane(t);return i===null?null:this.at(i,n)}intersectsPlane(t){let n=t.distanceToPoint(this.origin);return n===0||t.normal.dot(this.direction)*n<0}intersectBox(t,n){let i,s,r,o,a,c,l=1/this.direction.x,h=1/this.direction.y,d=1/this.direction.z,u=this.origin;return l>=0?(i=(t.min.x-u.x)*l,s=(t.max.x-u.x)*l):(i=(t.max.x-u.x)*l,s=(t.min.x-u.x)*l),h>=0?(r=(t.min.y-u.y)*h,o=(t.max.y-u.y)*h):(r=(t.max.y-u.y)*h,o=(t.min.y-u.y)*h),i>o||r>s||((r>i||isNaN(i))&&(i=r),(o<s||isNaN(s))&&(s=o),d>=0?(a=(t.min.z-u.z)*d,c=(t.max.z-u.z)*d):(a=(t.max.z-u.z)*d,c=(t.min.z-u.z)*d),i>c||a>s)||((a>i||i!==i)&&(i=a),(c<s||s!==s)&&(s=c),s<0)?null:this.at(i>=0?i:s,n)}intersectsBox(t){return this.intersectBox(t,Zi)!==null}intersectTriangle(t,n,i,s,r){let o=this.origin,a=this.direction,c=a.x,l=a.y,h=a.z,d=t.x-o.x,u=t.y-o.y,f=t.z-o.z,g=n.x-o.x,_=n.y-o.y,p=n.z-o.z,m=i.x-o.x,M=i.y-o.y,A=i.z-o.z,v=Math.abs(c),E=Math.abs(l),b=Math.abs(h),w,y,T,C,P,U,O,I,F,W,$,tt;if(v>=E&&v>=b?(T=c,U=d,F=g,tt=m,c>=0?(w=l,y=h,C=u,P=f,O=_,I=p,W=M,$=A):(w=h,y=l,C=f,P=u,O=p,I=_,W=A,$=M)):E>=b?(T=l,U=u,F=_,tt=M,l>=0?(w=h,y=c,C=f,P=d,O=p,I=g,W=A,$=m):(w=c,y=h,C=d,P=f,O=g,I=p,W=m,$=A)):(T=h,U=f,F=p,tt=A,h>=0?(w=c,y=l,C=d,P=u,O=g,I=_,W=m,$=M):(w=l,y=c,C=u,P=d,O=_,I=g,W=M,$=m)),T===0)return null;let X=w/T,j=y/T,Y=1/T,Mt=C-X*U,St=P-j*U,he=O-X*F,Kt=I-j*F,ue=W-X*tt,K=$-j*tt,et=ue*Kt-K*he,yt=Mt*K-St*ue,Gt=he*St-Kt*Mt;if(s){if(et<0||yt<0||Gt<0)return null}else if((et<0||yt<0||Gt<0)&&(et>0||yt>0||Gt>0))return null;let _t=et+yt+Gt;if(_t===0)return null;let qt=Y*(et*U+yt*F+Gt*tt);return(_t>0?qt<0:qt>0)?null:this.at(qt/_t,r)}applyMatrix4(t){return this.origin.applyMatrix4(t),this.direction.transformDirection(t),this}equals(t){return t.origin.equals(this.origin)&&t.direction.equals(this.direction)}clone(){return new this.constructor().copy(this)}},Qs=class extends bs{constructor(t){super(),this.isMeshBasicMaterial=!0,this.type="MeshBasicMaterial",this.color=new Ft(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new Ji,this.combine=Yu,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.fog=!0,this.setValues(t)}copy(t){return super.copy(t),this.color.copy(t.color),this.map=t.map,this.lightMap=t.lightMap,this.lightMapIntensity=t.lightMapIntensity,this.aoMap=t.aoMap,this.aoMapIntensity=t.aoMapIntensity,this.specularMap=t.specularMap,this.alphaMap=t.alphaMap,this.envMap=t.envMap,this.envMapRotation.copy(t.envMapRotation),this.combine=t.combine,this.reflectivity=t.reflectivity,this.refractionRatio=t.refractionRatio,this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this.wireframeLinecap=t.wireframeLinecap,this.wireframeLinejoin=t.wireframeLinejoin,this.fog=t.fog,this}},em=new Ne,Zs=new Qr,cc=new Jr,nm=new k,lc=new k,hc=new k,uc=new k,Iu=new k,dc=new k,im=new k,fc=new k,Fe=class extends vn{constructor(t=new Ke,n=new Qs){super(),this.isMesh=!0,this.type="Mesh",this.geometry=t,this.material=n,this.morphTargetDictionary=void 0,this.morphTargetInfluences=void 0,this.count=1,this.updateMorphTargets()}copy(t,n){return super.copy(t,n),t.morphTargetInfluences!==void 0&&(this.morphTargetInfluences=t.morphTargetInfluences.slice()),t.morphTargetDictionary!==void 0&&(this.morphTargetDictionary=Object.assign({},t.morphTargetDictionary)),this.material=Array.isArray(t.material)?t.material.slice():t.material,this.geometry=t.geometry,this}updateMorphTargets(){let n=this.geometry.morphAttributes,i=Object.keys(n);if(i.length>0){let s=n[i[0]];if(s!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let r=0,o=s.length;r<o;r++){let a=s[r].name||String(r);this.morphTargetInfluences.push(0),this.morphTargetDictionary[a]=r}}}}getVertexPosition(t,n){let i=this.geometry,s=i.attributes.position,r=i.morphAttributes.position,o=i.morphTargetsRelative;n.fromBufferAttribute(s,t);let a=this.morphTargetInfluences;if(r&&a){dc.set(0,0,0);for(let c=0,l=r.length;c<l;c++){let h=a[c],d=r[c];h!==0&&(Iu.fromBufferAttribute(d,t),o?dc.addScaledVector(Iu,h):dc.addScaledVector(Iu.sub(n),h))}n.add(dc)}return n}intersectsFrustum(t){return t.intersectsObject(this)}raycast(t,n){let i=this.geometry,s=this.material,r=this.matrixWorld;s!==void 0&&(i.boundingSphere===null&&i.computeBoundingSphere(),cc.copy(i.boundingSphere),cc.applyMatrix4(r),Zs.copy(t.ray).recast(t.near),!(cc.containsPoint(Zs.origin)===!1&&(Zs.intersectSphere(cc,nm)===null||Zs.origin.distanceToSquared(nm)>(t.far-t.near)**2))&&(em.copy(r).invert(),Zs.copy(t.ray).applyMatrix4(em),!(i.boundingBox!==null&&Zs.intersectsBox(i.boundingBox)===!1)&&this._computeIntersections(t,n,Zs)))}_computeIntersections(t,n,i){let s,r=this.geometry,o=this.material,a=r.index,c=r.attributes.position,l=r.attributes.uv,h=r.attributes.uv1,d=r.attributes.normal,u=r.groups,f=r.drawRange;if(a!==null)if(Array.isArray(o))for(let g=0,_=u.length;g<_;g++){let p=u[g],m=o[p.materialIndex],M=Math.max(p.start,f.start),A=Math.min(a.count,Math.min(p.start+p.count,f.start+f.count));for(let v=M,E=A;v<E;v+=3){let b=a.getX(v),w=a.getX(v+1),y=a.getX(v+2);s=pc(this,m,t,i,l,h,d,b,w,y),s&&(s.faceIndex=Math.floor(v/3),s.face.materialIndex=p.materialIndex,n.push(s))}}else{let g=Math.max(0,f.start),_=Math.min(a.count,f.start+f.count);for(let p=g,m=_;p<m;p+=3){let M=a.getX(p),A=a.getX(p+1),v=a.getX(p+2);s=pc(this,o,t,i,l,h,d,M,A,v),s&&(s.faceIndex=Math.floor(p/3),n.push(s))}}else if(c!==void 0)if(Array.isArray(o))for(let g=0,_=u.length;g<_;g++){let p=u[g],m=o[p.materialIndex],M=Math.max(p.start,f.start),A=Math.min(c.count,Math.min(p.start+p.count,f.start+f.count));for(let v=M,E=A;v<E;v+=3){let b=v,w=v+1,y=v+2;s=pc(this,m,t,i,l,h,d,b,w,y),s&&(s.faceIndex=Math.floor(v/3),s.face.materialIndex=p.materialIndex,n.push(s))}}else{let g=Math.max(0,f.start),_=Math.min(c.count,f.start+f.count);for(let p=g,m=_;p<m;p+=3){let M=p,A=p+1,v=p+2;s=pc(this,o,t,i,l,h,d,M,A,v),s&&(s.faceIndex=Math.floor(p/3),n.push(s))}}}};function Dy(e,t,n,i,s,r,o,a){let c;if(t.side===Tn?c=i.intersectTriangle(o,r,s,!0,a):c=i.intersectTriangle(s,r,o,t.side===Is,a),c===null)return null;fc.copy(a),fc.applyMatrix4(e.matrixWorld);let l=n.ray.origin.distanceTo(fc);return l<n.near||l>n.far?null:{distance:l,point:fc.clone(),object:e}}function pc(e,t,n,i,s,r,o,a,c,l){e.getVertexPosition(a,lc),e.getVertexPosition(c,hc),e.getVertexPosition(l,uc);let h=Dy(e,t,n,i,lc,hc,uc,im);if(h){let d=new k;Ss.getBarycoord(im,lc,hc,uc,d),s&&(h.uv=Ss.getInterpolatedAttribute(s,a,c,l,d,new kt)),r&&(h.uv1=Ss.getInterpolatedAttribute(r,a,c,l,d,new kt)),o&&(h.normal=Ss.getInterpolatedAttribute(o,a,c,l,d,new k),h.normal.dot(i.direction)>0&&h.normal.multiplyScalar(-1));let u={a,b:c,c:l,normal:new k,materialIndex:0};Ss.getNormal(lc,hc,uc,u.normal),h.face=u,h.barycoord=d}return h}var Dc=class extends An{constructor(t=null,n=1,i=1,s,r,o,a,c,l=cn,h=cn,d,u){super(null,o,a,c,l,h,s,r,d,u),this.isDataTexture=!0,this.image={data:t,width:n,height:i},this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}};var js=new Jr,Ny=new kt(.5,.5),mc=new k,to=class{constructor(t=new Vn,n=new Vn,i=new Vn,s=new Vn,r=new Vn,o=new Vn){this.planes=[t,n,i,s,r,o]}set(t,n,i,s,r,o){let a=this.planes;return a[0].copy(t),a[1].copy(n),a[2].copy(i),a[3].copy(s),a[4].copy(r),a[5].copy(o),this}copy(t){let n=this.planes;for(let i=0;i<6;i++)n[i].copy(t.planes[i]);return this}setFromProjectionMatrix(t,n=mi,i=!1){let s=this.planes,r=t.elements,o=r[0],a=r[1],c=r[2],l=r[3],h=r[4],d=r[5],u=r[6],f=r[7],g=r[8],_=r[9],p=r[10],m=r[11],M=r[12],A=r[13],v=r[14],E=r[15];if(s[0].setComponents(l-o,f-h,m-g,E-M).normalize(),s[1].setComponents(l+o,f+h,m+g,E+M).normalize(),s[2].setComponents(l+a,f+d,m+_,E+A).normalize(),s[3].setComponents(l-a,f-d,m-_,E-A).normalize(),i)s[4].setComponents(c,u,p,v).normalize(),s[5].setComponents(l-c,f-u,m-p,E-v).normalize();else if(s[4].setComponents(l-c,f-u,m-p,E-v).normalize(),n===mi)s[5].setComponents(l+c,f+u,m+p,E+v).normalize();else if(n===$r)s[5].setComponents(c,u,p,v).normalize();else throw new Error("THREE.Frustum.setFromProjectionMatrix(): Invalid coordinate system: "+n);return this}intersectsObject(t){if(t.boundingSphere!==void 0)t.boundingSphere===null&&t.computeBoundingSphere(),js.copy(t.boundingSphere).applyMatrix4(t.matrixWorld);else{let n=t.geometry;n.boundingSphere===null&&n.computeBoundingSphere(),js.copy(n.boundingSphere).applyMatrix4(t.matrixWorld)}return this.intersectsSphere(js)}intersectsSprite(t){js.center.set(0,0,0);let n=Ny.distanceTo(t.center);return js.radius=.7071067811865476+n,js.applyMatrix4(t.matrixWorld),this.intersectsSphere(js)}intersectsSphere(t){let n=this.planes,i=t.center,s=-t.radius;for(let r=0;r<6;r++)if(n[r].distanceToPoint(i)<s)return!1;return!0}intersectsBox(t){let n=this.planes;for(let i=0;i<6;i++){let s=n[i];if(mc.x=s.normal.x>0?t.max.x:t.min.x,mc.y=s.normal.y>0?t.max.y:t.min.y,mc.z=s.normal.z>0?t.max.z:t.min.z,s.distanceToPoint(mc)<0)return!1}return!0}containsPoint(t){let n=this.planes;for(let i=0;i<6;i++)if(n[i].distanceToPoint(t)<0)return!1;return!0}clone(){return new this.constructor().copy(this)}};var ea=class extends An{constructor(t=[],n=Ps,i,s,r,o,a,c,l,h){super(t,n,i,s,r,o,a,c,l,h),this.isCubeTexture=!0,this.flipY=!1}get images(){return this.image}set images(t){this.image=t}},tr=class extends An{constructor(t,n,i,s,r,o,a,c,l){super(t,n,i,s,r,o,a,c,l),this.isCanvasTexture=!0,this.needsUpdate=!0}};var Es=class extends An{constructor(t,n,i=xi,s,r,o,a=cn,c=cn,l,h=Ci,d=1){if(h!==Ci&&h!==Ls)throw new Error("THREE.DepthTexture: format must be either THREE.DepthFormat or THREE.DepthStencilFormat");let u={width:t,height:n,depth:d};super(u,s,r,o,a,c,h,i,l),this.isDepthTexture=!0,this.flipY=!1,this.generateMipmaps=!1,this.compareFunction=null}copy(t){return super.copy(t),this.source=new Zr(Object.assign({},t.image)),this.compareFunction=t.compareFunction,this}toJSON(t){let n=super.toJSON(t);return n.compareFunction=this.compareFunction,n}},Nc=class extends Es{constructor(t,n=xi,i=Ps,s,r,o=cn,a=cn,c,l=Ci){let h={width:t,height:t,depth:1},d=[h,h,h,h,h,h];super(t,t,n,i,s,r,o,a,c,l),this.image=d,this.isCubeDepthTexture=!0,this.isCubeTexture=!0}get images(){return this.image}set images(t){this.image=t}},na=class extends An{constructor(t=null){super(),this.sourceTexture=t,this.isExternalTexture=!0}copy(t){return super.copy(t),this.sourceTexture=t.sourceTexture,this}},eo=class e extends Ke{constructor(t=1,n=1,i=1,s=1,r=1,o=1){super(),this.type="BoxGeometry",this.parameters={width:t,height:n,depth:i,widthSegments:s,heightSegments:r,depthSegments:o};let a=this;s=Math.floor(s),r=Math.floor(r),o=Math.floor(o);let c=[],l=[],h=[],d=[],u=0,f=0;g("z","y","x",-1,-1,i,n,t,o,r,0),g("z","y","x",1,-1,i,n,-t,o,r,1),g("x","z","y",1,1,t,i,n,s,o,2),g("x","z","y",1,-1,t,i,-n,s,o,3),g("x","y","z",1,-1,t,n,i,s,r,4),g("x","y","z",-1,-1,t,n,-i,s,r,5),this.setIndex(c),this.setAttribute("position",new Ie(l,3)),this.setAttribute("normal",new Ie(h,3)),this.setAttribute("uv",new Ie(d,2));function g(_,p,m,M,A,v,E,b,w,y,T){let C=v/w,P=E/y,U=v/2,O=E/2,I=b/2,F=w+1,W=y+1,$=0,tt=0,X=new k;for(let j=0;j<W;j++){let Y=j*P-O;for(let Mt=0;Mt<F;Mt++){let St=Mt*C-U;X[_]=St*M,X[p]=Y*A,X[m]=I,l.push(X.x,X.y,X.z),X[_]=0,X[p]=0,X[m]=b>0?1:-1,h.push(X.x,X.y,X.z),d.push(Mt/w),d.push(1-j/y),$+=1}}for(let j=0;j<y;j++)for(let Y=0;Y<w;Y++){let Mt=u+Y+F*j,St=u+Y+F*(j+1),he=u+(Y+1)+F*(j+1),Kt=u+(Y+1)+F*j;c.push(Mt,St,Kt),c.push(St,he,Kt),tt+=6}a.addGroup(f,tt,T),f+=tt,u+=$}}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new e(t.width,t.height,t.depth,t.widthSegments,t.heightSegments,t.depthSegments)}};var er=class e extends Ke{constructor(t=1,n=1,i=1,s=1){super(),this.type="PlaneGeometry",this.parameters={width:t,height:n,widthSegments:i,heightSegments:s};let r=t/2,o=n/2,a=Math.floor(i),c=Math.floor(s),l=a+1,h=c+1,d=t/a,u=n/c,f=[],g=[],_=[],p=[];for(let m=0;m<h;m++){let M=m*u-o;for(let A=0;A<l;A++){let v=A*d-r;g.push(v,-M,0),_.push(0,0,1),p.push(A/a),p.push(1-m/c)}}for(let m=0;m<c;m++)for(let M=0;M<a;M++){let A=M+l*m,v=M+l*(m+1),E=M+1+l*(m+1),b=M+1+l*m;f.push(A,v,b),f.push(v,E,b)}this.setIndex(f),this.setAttribute("position",new Ie(g,3)),this.setAttribute("normal",new Ie(_,3)),this.setAttribute("uv",new Ie(p,2))}copy(t){return super.copy(t),this.parameters=Object.assign({},t.parameters),this}static fromJSON(t){return new e(t.width,t.height,t.widthSegments,t.heightSegments)}};function or(e){let t={};for(let n in e){t[n]={};for(let i in e[n]){let s=e[n][i];if(sm(s))s.isRenderTargetTexture?(Ot("UniformsUtils: Textures of render targets cannot be cloned via cloneUniforms() or mergeUniforms()."),t[n][i]=null):t[n][i]=s.clone();else if(Array.isArray(s))if(sm(s[0])){let r=[];for(let o=0,a=s.length;o<a;o++)r[o]=s[o].clone();t[n][i]=r}else t[n][i]=s.slice();else t[n][i]=s}}return t}function Sn(e){let t={};for(let n=0;n<e.length;n++){let i=or(e[n]);for(let s in i)t[s]=i[s]}return t}function sm(e){return e&&(e.isColor||e.isMatrix3||e.isMatrix4||e.isVector2||e.isVector3||e.isVector4||e.isTexture||e.isQuaternion)}function Uy(e){let t=[];for(let n=0;n<e.length;n++)t.push(e[n].clone());return t}function hd(e){let t=e.getRenderTarget();return t===null?e.outputColorSpace:t.isXRRenderTarget===!0?t.texture.colorSpace:Qt.workingColorSpace}var Km={clone:or,merge:Sn},Fy=`void main() {
	gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
}`,Oy=`void main() {
	gl_FragColor = vec4( 1.0, 0.0, 0.0, 1.0 );
}`,Xn=class extends bs{constructor(t){super(),this.isShaderMaterial=!0,this.type="ShaderMaterial",this.defines={},this.uniforms={},this.uniformsGroups=[],this.vertexShader=Fy,this.fragmentShader=Oy,this.linewidth=1,this.wireframe=!1,this.wireframeLinewidth=1,this.fog=!1,this.lights=!1,this.clipping=!1,this.forceSinglePass=!0,this.extensions={clipCullDistance:!1,multiDraw:!1},this.defaultAttributeValues={color:[1,1,1],uv:[0,0],uv1:[0,0]},this.index0AttributeName=void 0,this.uniformsNeedUpdate=!1,this.glslVersion=null,t!==void 0&&this.setValues(t)}copy(t){return super.copy(t),this.fragmentShader=t.fragmentShader,this.vertexShader=t.vertexShader,this.uniforms=or(t.uniforms),this.uniformsGroups=Uy(t.uniformsGroups),this.defines=Object.assign({},t.defines),this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this.fog=t.fog,this.lights=t.lights,this.clipping=t.clipping,this.extensions=Object.assign({},t.extensions),this.glslVersion=t.glslVersion,this.defaultAttributeValues=Object.assign({},t.defaultAttributeValues),this.index0AttributeName=t.index0AttributeName,this.uniformsNeedUpdate=t.uniformsNeedUpdate,this}toJSON(t){let n=super.toJSON(t);n.glslVersion=this.glslVersion,n.uniforms={};for(let s in this.uniforms){let o=this.uniforms[s].value;o&&o.isTexture?n.uniforms[s]={type:"t",value:o.toJSON(t).uuid}:o&&o.isColor?n.uniforms[s]={type:"c",value:o.getHex()}:o&&o.isVector2?n.uniforms[s]={type:"v2",value:o.toArray()}:o&&o.isVector3?n.uniforms[s]={type:"v3",value:o.toArray()}:o&&o.isVector4?n.uniforms[s]={type:"v4",value:o.toArray()}:o&&o.isMatrix3?n.uniforms[s]={type:"m3",value:o.toArray()}:o&&o.isMatrix4?n.uniforms[s]={type:"m4",value:o.toArray()}:n.uniforms[s]={value:o}}Object.keys(this.defines).length>0&&(n.defines=this.defines),n.vertexShader=this.vertexShader,n.fragmentShader=this.fragmentShader,n.lights=this.lights,n.clipping=this.clipping;let i={};for(let s in this.extensions)this.extensions[s]===!0&&(i[s]=!0);return Object.keys(i).length>0&&(n.extensions=i),n}fromJSON(t,n){if(super.fromJSON(t,n),t.uniforms!==void 0)for(let i in t.uniforms){let s=t.uniforms[i];switch(this.uniforms[i]={},s.type){case"t":this.uniforms[i].value=n[s.value]||null;break;case"c":this.uniforms[i].value=new Ft().setHex(s.value);break;case"v2":this.uniforms[i].value=new kt().fromArray(s.value);break;case"v3":this.uniforms[i].value=new k().fromArray(s.value);break;case"v4":this.uniforms[i].value=new Pe().fromArray(s.value);break;case"m3":this.uniforms[i].value=new zt().fromArray(s.value);break;case"m4":this.uniforms[i].value=new Ne().fromArray(s.value);break;default:this.uniforms[i].value=s.value}}if(t.defines!==void 0&&(this.defines=t.defines),t.vertexShader!==void 0&&(this.vertexShader=t.vertexShader),t.fragmentShader!==void 0&&(this.fragmentShader=t.fragmentShader),t.glslVersion!==void 0&&(this.glslVersion=t.glslVersion),t.extensions!==void 0)for(let i in t.extensions)this.extensions[i]=t.extensions[i];return t.lights!==void 0&&(this.lights=t.lights),t.clipping!==void 0&&(this.clipping=t.clipping),this}},Uc=class extends Xn{constructor(t){super(t),this.isRawShaderMaterial=!0,this.type="RawShaderMaterial"}},Fc=class extends bs{constructor(t){super(),this.isMeshStandardMaterial=!0,this.type="MeshStandardMaterial",this.defines={STANDARD:""},this.color=new Ft(16777215),this.roughness=1,this.metalness=0,this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new Ft(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=Bl,this.normalScale=new kt(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.roughnessMap=null,this.metalnessMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new Ji,this.envMapIntensity=1,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(t)}copy(t){return super.copy(t),this.defines={STANDARD:""},this.color.copy(t.color),this.roughness=t.roughness,this.metalness=t.metalness,this.map=t.map,this.lightMap=t.lightMap,this.lightMapIntensity=t.lightMapIntensity,this.aoMap=t.aoMap,this.aoMapIntensity=t.aoMapIntensity,this.emissive.copy(t.emissive),this.emissiveMap=t.emissiveMap,this.emissiveIntensity=t.emissiveIntensity,this.bumpMap=t.bumpMap,this.bumpScale=t.bumpScale,this.normalMap=t.normalMap,this.normalMapType=t.normalMapType,this.normalScale.copy(t.normalScale),this.displacementMap=t.displacementMap,this.displacementScale=t.displacementScale,this.displacementBias=t.displacementBias,this.roughnessMap=t.roughnessMap,this.metalnessMap=t.metalnessMap,this.alphaMap=t.alphaMap,this.envMap=t.envMap,this.envMapRotation.copy(t.envMapRotation),this.envMapIntensity=t.envMapIntensity,this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this.wireframeLinecap=t.wireframeLinecap,this.wireframeLinejoin=t.wireframeLinejoin,this.flatShading=t.flatShading,this.fog=t.fog,this}},nr=class extends Fc{constructor(t){super(),this.isMeshPhysicalMaterial=!0,this.defines={STANDARD:"",PHYSICAL:""},this.type="MeshPhysicalMaterial",this.anisotropyRotation=0,this.anisotropyMap=null,this.clearcoatMap=null,this.clearcoatRoughness=0,this.clearcoatRoughnessMap=null,this.clearcoatNormalScale=new kt(1,1),this.clearcoatNormalMap=null,this.ior=1.5,Object.defineProperty(this,"reflectivity",{get:function(){return $t(2.5*(this.ior-1)/(this.ior+1),0,1)},set:function(n){this.ior=(1+.4*n)/(1-.4*n)}}),this.iridescenceMap=null,this.iridescenceIOR=1.3,this.iridescenceThicknessRange=[100,400],this.iridescenceThicknessMap=null,this.sheenColor=new Ft(0),this.sheenColorMap=null,this.sheenRoughness=1,this.sheenRoughnessMap=null,this.transmissionMap=null,this.thickness=0,this.thicknessMap=null,this.attenuationDistance=1/0,this.attenuationColor=new Ft(1,1,1),this.specularIntensity=1,this.specularIntensityMap=null,this.specularColor=new Ft(1,1,1),this.specularColorMap=null,this._anisotropy=0,this._clearcoat=0,this._dispersion=0,this._iridescence=0,this._retroreflectivity=0,this._sheen=0,this._transmission=0,this.setValues(t)}get anisotropy(){return this._anisotropy}set anisotropy(t){this._anisotropy>0!=t>0&&this.version++,this._anisotropy=t}get clearcoat(){return this._clearcoat}set clearcoat(t){this._clearcoat>0!=t>0&&this.version++,this._clearcoat=t}get iridescence(){return this._iridescence}set iridescence(t){this._iridescence>0!=t>0&&this.version++,this._iridescence=t}get dispersion(){return this._dispersion}set dispersion(t){this._dispersion>0!=t>0&&this.version++,this._dispersion=t}get retroreflectivity(){return this._retroreflectivity}set retroreflectivity(t){this._retroreflectivity>0!=t>0&&this.version++,this._retroreflectivity=t}get sheen(){return this._sheen}set sheen(t){this._sheen>0!=t>0&&this.version++,this._sheen=t}get transmission(){return this._transmission}set transmission(t){this._transmission>0!=t>0&&this.version++,this._transmission=t}copy(t){return super.copy(t),this.defines={STANDARD:"",PHYSICAL:""},this.anisotropy=t.anisotropy,this.anisotropyRotation=t.anisotropyRotation,this.anisotropyMap=t.anisotropyMap,this.clearcoat=t.clearcoat,this.clearcoatMap=t.clearcoatMap,this.clearcoatRoughness=t.clearcoatRoughness,this.clearcoatRoughnessMap=t.clearcoatRoughnessMap,this.clearcoatNormalMap=t.clearcoatNormalMap,this.clearcoatNormalScale.copy(t.clearcoatNormalScale),this.dispersion=t.dispersion,this.ior=t.ior,this.iridescence=t.iridescence,this.iridescenceMap=t.iridescenceMap,this.iridescenceIOR=t.iridescenceIOR,this.iridescenceThicknessRange=[...t.iridescenceThicknessRange],this.iridescenceThicknessMap=t.iridescenceThicknessMap,this.retroreflectivity=t.retroreflectivity,this.sheen=t.sheen,this.sheenColor.copy(t.sheenColor),this.sheenColorMap=t.sheenColorMap,this.sheenRoughness=t.sheenRoughness,this.sheenRoughnessMap=t.sheenRoughnessMap,this.transmission=t.transmission,this.transmissionMap=t.transmissionMap,this.thickness=t.thickness,this.thicknessMap=t.thicknessMap,this.attenuationDistance=t.attenuationDistance,this.attenuationColor.copy(t.attenuationColor),this.specularIntensity=t.specularIntensity,this.specularIntensityMap=t.specularIntensityMap,this.specularColor.copy(t.specularColor),this.specularColorMap=t.specularColorMap,this}};var Oc=class extends bs{constructor(t){super(),this.isMeshDepthMaterial=!0,this.type="MeshDepthMaterial",this.depthPacking=Nm,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.wireframe=!1,this.wireframeLinewidth=1,this.setValues(t)}copy(t){return super.copy(t),this.depthPacking=t.depthPacking,this.map=t.map,this.alphaMap=t.alphaMap,this.displacementMap=t.displacementMap,this.displacementScale=t.displacementScale,this.displacementBias=t.displacementBias,this.wireframe=t.wireframe,this.wireframeLinewidth=t.wireframeLinewidth,this}},Bc=class extends bs{constructor(t){super(),this.isMeshDistanceMaterial=!0,this.type="MeshDistanceMaterial",this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.setValues(t)}copy(t){return super.copy(t),this.map=t.map,this.alphaMap=t.alphaMap,this.displacementMap=t.displacementMap,this.displacementScale=t.displacementScale,this.displacementBias=t.displacementBias,this}};function Gr(e,t){return!e||e.constructor===t?e:typeof t.BYTES_PER_ELEMENT=="number"?new t(e):Array.prototype.slice.call(e)}function Pu(e){return e!==void 0&&e.inTangents!==void 0&&e.outTangents!==void 0}var As=class{constructor(t,n,i,s){this.parameterPositions=t,this._cachedIndex=0,this.resultBuffer=s!==void 0?s:new n.constructor(i),this.sampleValues=n,this.valueSize=i,this.settings=null,this.DefaultSettings_={}}evaluate(t){let n=this.parameterPositions,i=this._cachedIndex,s=n[i],r=n[i-1];t:{e:{let o;n:{i:if(!(t<s)){for(let a=i+2;;){if(s===void 0){if(t<r)break i;return i=n.length,this._cachedIndex=i,this.copySampleValue_(i-1)}if(i===a)break;if(r=s,s=n[++i],t<s)break e}o=n.length;break n}if(!(t>=r)){let a=n[1];t<a&&(i=2,r=a);for(let c=i-2;;){if(r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(i===c)break;if(s=r,r=n[--i-1],t>=r)break e}o=i,i=0;break n}break t}for(;i<o;){let a=i+o>>>1;t<n[a]?o=a:i=a+1}if(s=n[i],r=n[i-1],r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(s===void 0)return i=n.length,this._cachedIndex=i,this.copySampleValue_(i-1)}this._cachedIndex=i,this.intervalChanged_(i,r,s)}return this.interpolate_(i,r,t,s)}getSettings_(){return this.settings||this.DefaultSettings_}copySampleValue_(t){let n=this.resultBuffer,i=this.sampleValues,s=this.valueSize,r=t*s;for(let o=0;o!==s;++o)n[o]=i[r+o];return n}interpolate_(){throw new Error("THREE.Interpolant: Call to abstract method.")}intervalChanged_(){}},kc=class extends As{constructor(t,n,i,s){super(t,n,i,s),this._weightPrev=-0,this._offsetPrev=-0,this._weightNext=-0,this._offsetNext=-0,this.DefaultSettings_={endingStart:Nu,endingEnd:Nu}}intervalChanged_(t,n,i){let s=this.parameterPositions,r=t-2,o=t+1,a=s[r],c=s[o];if(a===void 0)switch(this.getSettings_().endingStart){case Uu:r=t,a=2*n-i;break;case Fu:r=s.length-2,a=n+s[r]-s[r+1];break;default:r=t,a=i}if(c===void 0)switch(this.getSettings_().endingEnd){case Uu:o=t,c=2*i-n;break;case Fu:o=1,c=i+s[1]-s[0];break;default:o=t-1,c=n}let l=(i-n)*.5,h=this.valueSize;this._weightPrev=l/(n-a),this._weightNext=l/(c-i),this._offsetPrev=r*h,this._offsetNext=o*h}interpolate_(t,n,i,s){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,c=t*a,l=c-a,h=this._offsetPrev,d=this._offsetNext,u=this._weightPrev,f=this._weightNext,g=(i-n)/(s-n),_=g*g,p=_*g,m=-u*p+2*u*_-u*g,M=(1+u)*p+(-1.5-2*u)*_+(-.5+u)*g+1,A=(-1-f)*p+(1.5+f)*_+.5*g,v=f*p-f*_;for(let E=0;E!==a;++E)r[E]=m*o[h+E]+M*o[l+E]+A*o[c+E]+v*o[d+E];return r}},zc=class extends As{constructor(t,n,i,s){super(t,n,i,s)}interpolate_(t,n,i,s){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,c=t*a,l=c-a,h=(i-n)/(s-n),d=1-h;for(let u=0;u!==a;++u)r[u]=o[l+u]*d+o[c+u]*h;return r}},Gc=class extends As{constructor(t,n,i,s){super(t,n,i,s)}interpolate_(t){return this.copySampleValue_(t-1)}},Vc=class extends As{interpolate_(t,n,i,s){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,c=t*a,l=c-a,h=this.inTangents,d=this.outTangents;if(!h||!d){let g=(i-n)/(s-n),_=1-g;for(let p=0;p!==a;++p)r[p]=o[l+p]*_+o[c+p]*g;return r}let u=a*2,f=t-1;for(let g=0;g!==a;++g){let _=o[l+g],p=o[c+g],m=f*u+g*2,M=d[m],A=d[m+1],v=t*u+g*2,E=h[v],b=h[v+1],w=ky(i,n,M,E,s);r[g]=Zm(w,_,A,b,p)}return r}};function Zm(e,t,n,i,s){let r=1-e;return r*r*r*t+3*r*r*e*n+3*r*e*e*i+e*e*e*s}function By(e,t,n,i,s){let r=1-e;return 3*r*r*(n-t)+6*r*e*(i-n)+3*e*e*(s-i)}function ky(e,t,n,i,s){let r=(e-t)/(s-t);for(let o=0;o<8;o++){let a=Zm(r,t,n,i,s)-e;if(Math.abs(a)<1e-10)break;let c=By(r,t,n,i,s);if(Math.abs(c)<1e-10)break;r=Math.max(0,Math.min(1,r-a/c))}return r}var Yn=class{constructor(t,n,i,s){if(t===void 0)throw new Error("THREE.KeyframeTrack: track name is undefined");if(n===void 0||n.length===0)throw new Error("THREE.KeyframeTrack: no keyframes in track named "+t);this.name=t,this.times=Gr(n,this.TimeBufferType),this.values=Gr(i,this.ValueBufferType),this.setInterpolation(s||this.DefaultInterpolation)}static toJSON(t){let n=t.constructor,i;if(n.toJSON!==this.toJSON)i=n.toJSON(t);else{i={name:t.name,times:Gr(t.times,Array),values:Gr(t.values,Array)};let s=t.getInterpolation();s!==t.DefaultInterpolation&&(i.interpolation=s),Pu(t.settings)&&(i.settings={inTangents:Gr(t.settings.inTangents,Array),outTangents:Gr(t.settings.outTangents,Array)})}return i.type=t.ValueTypeName,i}InterpolantFactoryMethodDiscrete(t){return new Gc(this.times,this.values,this.getValueSize(),t)}InterpolantFactoryMethodLinear(t){return new zc(this.times,this.values,this.getValueSize(),t)}InterpolantFactoryMethodSmooth(t){return new kc(this.times,this.values,this.getValueSize(),t)}InterpolantFactoryMethodBezier(t){let n=new Vc(this.times,this.values,this.getValueSize(),t);return this.settings&&(n.inTangents=this.settings.inTangents,n.outTangents=this.settings.outTangents),n}setInterpolation(t){let n;switch(t){case Yo:n=this.InterpolantFactoryMethodDiscrete;break;case Cc:n=this.InterpolantFactoryMethodLinear;break;case xc:n=this.InterpolantFactoryMethodSmooth;break;case Du:n=this.InterpolantFactoryMethodBezier;break}if(n===void 0){let i="unsupported interpolation for "+this.ValueTypeName+" keyframe track named "+this.name;if(this.createInterpolant===void 0)if(t!==this.DefaultInterpolation)this.setInterpolation(this.DefaultInterpolation);else throw new Error(i);return Ot("KeyframeTrack:",i),this}return this.createInterpolant=n,this}getInterpolation(){switch(this.createInterpolant){case this.InterpolantFactoryMethodDiscrete:return Yo;case this.InterpolantFactoryMethodLinear:return Cc;case this.InterpolantFactoryMethodSmooth:return xc;case this.InterpolantFactoryMethodBezier:return Du}}getValueSize(){return this.values.length/this.times.length}shift(t){if(t!==0){let n=this.times;for(let i=0,s=n.length;i!==s;++i)n[i]+=t}return this}scale(t){if(t!==1){let n=this.times;for(let i=0,s=n.length;i!==s;++i)n[i]*=t;Pu(this.settings)&&(rm(this.settings.inTangents,t),rm(this.settings.outTangents,t))}return this}trim(t,n){let i=this.times,s=i.length,r=0,o=s-1;for(;r!==s&&i[r]<t;)++r;for(;o!==-1&&i[o]>n;)--o;if(++o,r!==0||o!==s){r>=o&&(o=Math.max(o,1),r=o-1);let a=this.getValueSize();this.times=i.slice(r,o),this.values=this.values.slice(r*a,o*a)}return this}validate(){let t=!0,n=this.getValueSize();n-Math.floor(n)!==0&&(Bt("KeyframeTrack: Invalid value size in track.",this),t=!1);let i=this.times,s=this.values,r=i.length;r===0&&(Bt("KeyframeTrack: Track is empty.",this),t=!1);let o=null;for(let a=0;a!==r;a++){let c=i[a];if(typeof c=="number"&&isNaN(c)){Bt("KeyframeTrack: Time is not a valid number.",this,a,c),t=!1;break}if(o!==null&&o>c){Bt("KeyframeTrack: Out of order keys.",this,a,c,o),t=!1;break}o=c}if(s!==void 0&&ty(s))for(let a=0,c=s.length;a!==c;++a){let l=s[a];if(isNaN(l)){Bt("KeyframeTrack: Value is not a valid number.",this,a,l),t=!1;break}}return t}optimize(){let t=this.times.slice(),n=this.values.slice(),i=this.getValueSize(),s=this.getInterpolation()===xc,r=t.length-1,o=1;for(let a=1;a<r;++a){let c=!1,l=t[a],h=t[a+1];if(l!==h&&(a!==1||l!==t[0]))if(s)c=!0;else{let d=a*i,u=d-i,f=d+i;for(let g=0;g!==i;++g){let _=n[d+g];if(_!==n[u+g]||_!==n[f+g]){c=!0;break}}}if(c){if(a!==o){t[o]=t[a];let d=a*i,u=o*i;for(let f=0;f!==i;++f)n[u+f]=n[d+f]}++o}}if(r>0){t[o]=t[r];for(let a=r*i,c=o*i,l=0;l!==i;++l)n[c+l]=n[a+l];++o}return o!==t.length?(this.times=t.slice(0,o),this.values=n.slice(0,o*i)):(this.times=t,this.values=n),this}clone(){let t=this.times.slice(),n=this.values.slice(),i=this.constructor,s=new i(this.name,t,n);return s.createInterpolant=this.createInterpolant,Pu(this.settings)&&(s.settings={inTangents:this.settings.inTangents.slice(),outTangents:this.settings.outTangents.slice()}),s}};function rm(e,t){for(let n=0,i=e.length;n!==i;n+=2)e[n]*=t}Yn.prototype.ValueTypeName="";Yn.prototype.TimeBufferType=Float32Array;Yn.prototype.ValueBufferType=Float32Array;Yn.prototype.DefaultInterpolation=Cc;var Ts=class extends Yn{constructor(t,n,i){super(t,n,i)}};Ts.prototype.ValueTypeName="bool";Ts.prototype.ValueBufferType=Array;Ts.prototype.DefaultInterpolation=Yo;Ts.prototype.InterpolantFactoryMethodLinear=void 0;Ts.prototype.InterpolantFactoryMethodSmooth=void 0;var Hc=class extends Yn{constructor(t,n,i,s){super(t,n,i,s)}};Hc.prototype.ValueTypeName="color";var Wc=class extends Yn{constructor(t,n,i,s){super(t,n,i,s)}};Wc.prototype.ValueTypeName="number";var Xc=class extends As{constructor(t,n,i,s){super(t,n,i,s)}interpolate_(t,n,i,s){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,c=(i-n)/(s-n),l=t*a;for(let h=l+a;l!==h;l+=4)Wn.slerpFlat(r,0,o,l-a,o,l,c);return r}},ia=class extends Yn{constructor(t,n,i,s){super(t,n,i,s)}InterpolantFactoryMethodLinear(t){return new Xc(this.times,this.values,this.getValueSize(),t)}};ia.prototype.ValueTypeName="quaternion";ia.prototype.InterpolantFactoryMethodSmooth=void 0;var ws=class extends Yn{constructor(t,n,i){super(t,n,i)}};ws.prototype.ValueTypeName="string";ws.prototype.ValueBufferType=Array;ws.prototype.DefaultInterpolation=Yo;ws.prototype.InterpolantFactoryMethodLinear=void 0;ws.prototype.InterpolantFactoryMethodSmooth=void 0;var Yc=class extends Yn{constructor(t,n,i,s){super(t,n,i,s)}};Yc.prototype.ValueTypeName="vector";var $c=class{constructor(t,n,i){let s=this,r=!1,o=0,a=0,c,l=[];this.onStart=void 0,this.onLoad=t,this.onProgress=n,this.onError=i,this._abortController=null,this.itemStart=function(h){a++,r===!1&&s.onStart!==void 0&&s.onStart(h,o,a),r=!0},this.itemEnd=function(h){o++,s.onProgress!==void 0&&s.onProgress(h,o,a),o===a&&(r=!1,s.onLoad!==void 0&&s.onLoad())},this.itemError=function(h){s.onError!==void 0&&s.onError(h)},this.resolveURL=function(h){return h=h.normalize("NFC"),c?c(h):h},this.setURLModifier=function(h){return c=h,this},this.addHandler=function(h,d){return l.push(h,d),this},this.removeHandler=function(h){let d=l.indexOf(h);return d!==-1&&l.splice(d,2),this},this.getHandler=function(h){for(let d=0,u=l.length;d<u;d+=2){let f=l[d],g=l[d+1];if(f.global&&(f.lastIndex=0),f.test(h))return g}return null},this.abort=function(){return this.abortController.abort(),this._abortController=null,this}}get abortController(){return this._abortController||(this._abortController=new AbortController),this._abortController}},jm=new $c,qc=class{constructor(t){this.manager=t!==void 0?t:jm,this.crossOrigin="anonymous",this.withCredentials=!1,this.path="",this.resourcePath="",this.requestHeader={},typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}load(){}loadAsync(t,n){let i=this;return new Promise(function(s,r){i.load(t,s,n,r)})}parse(){}setCrossOrigin(t){return this.crossOrigin=t,this}setWithCredentials(t){return this.withCredentials=t,this}setPath(t){return this.path=t,this}setResourcePath(t){return this.resourcePath=t,this}setRequestHeader(t){return this.requestHeader=t,this}abort(){return this}};qc.DEFAULT_MATERIAL_NAME="__DEFAULT";var sa=class extends vn{constructor(t,n=1){super(),this.isLight=!0,this.type="Light",this.color=new Ft(t),this.intensity=n}copy(t,n){return super.copy(t,n),this.color.copy(t.color),this.intensity=t.intensity,this}toJSON(t){let n=super.toJSON(t);return n.object.color=this.color.getHex(),n.object.intensity=this.intensity,n}},ra=class extends sa{constructor(t,n,i){super(t,i),this.isHemisphereLight=!0,this.type="HemisphereLight",this.position.copy(vn.DEFAULT_UP),this.updateMatrix(),this.groundColor=new Ft(n)}copy(t,n){return super.copy(t,n),this.groundColor.copy(t.groundColor),this}toJSON(t){let n=super.toJSON(t);return n.object.groundColor=this.groundColor.getHex(),n}},Lu=new Ne,om=new k,am=new k,Kc=class{constructor(t){this.camera=t,this.intensity=1,this.bias=0,this.biasNode=null,this.normalBias=0,this.radius=1,this.blurSamples=8,this.mapSize=new kt(512,512),this.mapType=Pn,this.map=null,this.mapPass=null,this.matrix=new Ne,this.autoUpdate=!0,this.needsUpdate=!1,this._frustum=new to,this._frameExtents=new kt(1,1),this._viewportCount=1,this._viewports=[new Pe(0,0,1,1)]}getViewportCount(){return this._viewportCount}getCamera(){return this.camera}getFrustum(){return this._frustum}updateMatrices(t){let n=this.camera;om.setFromMatrixPosition(t.matrixWorld),n.position.copy(om),am.setFromMatrixPosition(t.target.matrixWorld),n.lookAt(am),n.updateMatrixWorld(),this._updateMatrix(n,this.matrix,this._frustum)}_updateMatrix(t,n,i,s){Lu.multiplyMatrices(t.projectionMatrix,t.matrixWorldInverse),i.setFromProjectionMatrix(Lu,t.coordinateSystem,t.reversedDepth);let r=this._frameExtents,o=s?s.z/r.x:1,a=s?s.w/r.y:1,c=s?s.x/r.x:0,l=s?s.y/r.y:0;t.coordinateSystem===$r||t.reversedDepth?n.set(.5*o,0,0,.5*o+c,0,.5*a,0,.5*a+l,0,0,1,0,0,0,0,1):n.set(.5*o,0,0,.5*o+c,0,.5*a,0,.5*a+l,0,0,.5,.5,0,0,0,1),n.multiply(Lu)}getViewport(t){return this._viewports[t]}getFrameExtents(){return this._frameExtents}dispose(){this.map&&this.map.dispose(),this.mapPass&&this.mapPass.dispose()}copy(t){return this.camera=t.camera.clone(),this.intensity=t.intensity,this.bias=t.bias,this.radius=t.radius,this.autoUpdate=t.autoUpdate,this.needsUpdate=t.needsUpdate,this.normalBias=t.normalBias,this.blurSamples=t.blurSamples,this.mapSize.copy(t.mapSize),this.biasNode=t.biasNode,this}clone(){return new this.constructor().copy(this)}toJSON(){let t={};return t.intensity=this.intensity,t.bias=this.bias,t.normalBias=this.normalBias,t.radius=this.radius,t.blurSamples=this.blurSamples,t.mapSize=this.mapSize.toArray(),t.camera=this.camera.toJSON(!1).object,delete t.camera.matrix,t}},gc=new k,_c=new Wn,Ri=new k,oa=class extends vn{constructor(){super(),this.isCamera=!0,this.type="Camera",this.matrixWorldInverse=new Ne,this.projectionMatrix=new Ne,this.projectionMatrixInverse=new Ne,this.coordinateSystem=mi,this._reversedDepth=!1}get reversedDepth(){return this._reversedDepth}copy(t,n){return super.copy(t,n),this.matrixWorldInverse.copy(t.matrixWorldInverse),this.projectionMatrix.copy(t.projectionMatrix),this.projectionMatrixInverse.copy(t.projectionMatrixInverse),this.coordinateSystem=t.coordinateSystem,this}getWorldDirection(t){return super.getWorldDirection(t).negate()}updateMatrixWorld(t){super.updateMatrixWorld(t),this.matrixWorld.decompose(gc,_c,Ri),Ri.x===1&&Ri.y===1&&Ri.z===1?this.matrixWorldInverse.copy(this.matrixWorld).invert():this.matrixWorldInverse.compose(gc,_c,Ri.set(1,1,1)).invert()}updateWorldMatrix(t,n,i=!1){super.updateWorldMatrix(t,n,i),this.matrixWorld.decompose(gc,_c,Ri),Ri.x===1&&Ri.y===1&&Ri.z===1?this.matrixWorldInverse.copy(this.matrixWorld).invert():this.matrixWorldInverse.compose(gc,_c,Ri.set(1,1,1)).invert()}clone(){return new this.constructor().copy(this)}},vs=new k,cm=new kt,lm=new kt,yn=class extends oa{constructor(t=50,n=1,i=.1,s=2e3){super(),this.isPerspectiveCamera=!0,this.type="PerspectiveCamera",this.fov=t,this.zoom=1,this.near=i,this.far=s,this.focus=10,this.aspect=n,this.view=null,this.filmGauge=35,this.filmOffset=0,this.updateProjectionMatrix()}copy(t,n){return super.copy(t,n),this.fov=t.fov,this.zoom=t.zoom,this.near=t.near,this.far=t.far,this.focus=t.focus,this.aspect=t.aspect,this.view=t.view===null?null:Object.assign({},t.view),this.filmGauge=t.filmGauge,this.filmOffset=t.filmOffset,this}setFocalLength(t){let n=.5*this.getFilmHeight()/t;this.fov=Kr*2*Math.atan(n),this.updateProjectionMatrix()}getFocalLength(){let t=Math.tan(Wo*.5*this.fov);return .5*this.getFilmHeight()/t}getEffectiveFOV(){return Kr*2*Math.atan(Math.tan(Wo*.5*this.fov)/this.zoom)}getFilmWidth(){return this.filmGauge*Math.min(this.aspect,1)}getFilmHeight(){return this.filmGauge/Math.max(this.aspect,1)}getViewBounds(t,n,i){vs.set(-1,-1,.5).applyMatrix4(this.projectionMatrixInverse),n.set(vs.x,vs.y).multiplyScalar(-t/vs.z),vs.set(1,1,.5).applyMatrix4(this.projectionMatrixInverse),i.set(vs.x,vs.y).multiplyScalar(-t/vs.z)}getViewSize(t,n){return this.getViewBounds(t,cm,lm),n.subVectors(lm,cm)}setViewOffset(t,n,i,s,r,o){this.aspect=t/n,this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=t,this.view.fullHeight=n,this.view.offsetX=i,this.view.offsetY=s,this.view.width=r,this.view.height=o,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let t=this.near,n=t*Math.tan(Wo*.5*this.fov)/this.zoom,i=2*n,s=this.aspect*i,r=-.5*s,o=this.view;if(this.view!==null&&this.view.enabled){let c=o.fullWidth,l=o.fullHeight;r+=o.offsetX*s/c,n-=o.offsetY*i/l,s*=o.width/c,i*=o.height/l}let a=this.filmOffset;a!==0&&(r+=t*a/this.getFilmWidth()),this.projectionMatrix.makePerspective(r,r+s,n,n-i,t,this.far,this.coordinateSystem,this.reversedDepth),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(t){let n=super.toJSON(t);return n.object.fov=this.fov,n.object.zoom=this.zoom,n.object.near=this.near,n.object.far=this.far,n.object.focus=this.focus,n.object.aspect=this.aspect,this.view!==null&&(n.object.view=Object.assign({},this.view)),n.object.filmGauge=this.filmGauge,n.object.filmOffset=this.filmOffset,n}};var no=class extends oa{constructor(t=-1,n=1,i=1,s=-1,r=.1,o=2e3){super(),this.isOrthographicCamera=!0,this.type="OrthographicCamera",this.zoom=1,this.view=null,this.left=t,this.right=n,this.top=i,this.bottom=s,this.near=r,this.far=o,this.updateProjectionMatrix()}copy(t,n){return super.copy(t,n),this.left=t.left,this.right=t.right,this.top=t.top,this.bottom=t.bottom,this.near=t.near,this.far=t.far,this.zoom=t.zoom,this.view=t.view===null?null:Object.assign({},t.view),this}setViewOffset(t,n,i,s,r,o){this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=t,this.view.fullHeight=n,this.view.offsetX=i,this.view.offsetY=s,this.view.width=r,this.view.height=o,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let t=(this.right-this.left)/(2*this.zoom),n=(this.top-this.bottom)/(2*this.zoom),i=(this.right+this.left)/2,s=(this.top+this.bottom)/2,r=i-t,o=i+t,a=s+n,c=s-n;if(this.view!==null&&this.view.enabled){let l=(this.right-this.left)/this.view.fullWidth/this.zoom,h=(this.top-this.bottom)/this.view.fullHeight/this.zoom;r+=l*this.view.offsetX,o=r+l*this.view.width,a-=h*this.view.offsetY,c=a-h*this.view.height}this.projectionMatrix.makeOrthographic(r,o,a,c,this.near,this.far,this.coordinateSystem,this.reversedDepth),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(t){let n=super.toJSON(t);return n.object.zoom=this.zoom,n.object.left=this.left,n.object.right=this.right,n.object.top=this.top,n.object.bottom=this.bottom,n.object.near=this.near,n.object.far=this.far,this.view!==null&&(n.object.view=Object.assign({},this.view)),n}},Ou=class extends Kc{constructor(){super(new no(-5,5,5,-5,.5,500)),this.isDirectionalLightShadow=!0}},ir=class extends sa{constructor(t,n){super(t,n),this.isDirectionalLight=!0,this.type="DirectionalLight",this.position.copy(vn.DEFAULT_UP),this.updateMatrix(),this.target=new vn,this.shadow=new Ou}dispose(){super.dispose(),this.shadow.dispose()}copy(t){return super.copy(t),this.target=t.target.clone(),this.shadow=t.shadow.clone(),this}toJSON(t){let n=super.toJSON(t);return n.object.shadow=this.shadow.toJSON(),n.object.target=this.target.uuid,n}};var Vr=-90,Hr=1,Zc=class extends vn{constructor(t,n,i){super(),this.type="CubeCamera",this.renderTarget=i,this.coordinateSystem=null,this.activeMipmapLevel=0;let s=new yn(Vr,Hr,t,n);s.layers=this.layers,this.add(s);let r=new yn(Vr,Hr,t,n);r.layers=this.layers,this.add(r);let o=new yn(Vr,Hr,t,n);o.layers=this.layers,this.add(o);let a=new yn(Vr,Hr,t,n);a.layers=this.layers,this.add(a);let c=new yn(Vr,Hr,t,n);c.layers=this.layers,this.add(c);let l=new yn(Vr,Hr,t,n);l.layers=this.layers,this.add(l)}updateCoordinateSystem(){let t=this.coordinateSystem,n=this.children.concat(),[i,s,r,o,a,c]=n;for(let l of n)this.remove(l);if(t===mi)i.up.set(0,1,0),i.lookAt(1,0,0),s.up.set(0,1,0),s.lookAt(-1,0,0),r.up.set(0,0,-1),r.lookAt(0,1,0),o.up.set(0,0,1),o.lookAt(0,-1,0),a.up.set(0,1,0),a.lookAt(0,0,1),c.up.set(0,1,0),c.lookAt(0,0,-1);else if(t===$r)i.up.set(0,-1,0),i.lookAt(-1,0,0),s.up.set(0,-1,0),s.lookAt(1,0,0),r.up.set(0,0,1),r.lookAt(0,1,0),o.up.set(0,0,-1),o.lookAt(0,-1,0),a.up.set(0,-1,0),a.lookAt(0,0,1),c.up.set(0,-1,0),c.lookAt(0,0,-1);else throw new Error("THREE.CubeCamera.updateCoordinateSystem(): Invalid coordinate system: "+t);for(let l of n)this.add(l),l.updateMatrixWorld()}update(t,n){this.parent===null&&this.updateMatrixWorld();let{renderTarget:i,activeMipmapLevel:s}=this;this.coordinateSystem!==t.coordinateSystem&&(this.coordinateSystem=t.coordinateSystem,this.updateCoordinateSystem());let[r,o,a,c,l,h]=this.children,d=t.getRenderTarget(),u=t.getActiveCubeFace(),f=t.getActiveMipmapLevel(),g=t.xr.enabled;t.xr.enabled=!1;let _=i.texture.generateMipmaps;i.texture.generateMipmaps=!1;let p=!1;t.isWebGLRenderer===!0?p=t.state.buffers.depth.getReversed():p=t.reversedDepthBuffer,t.setRenderTarget(i,0,s),p&&t.autoClear===!1&&t.clearDepth(),t.render(n,r),t.setRenderTarget(i,1,s),p&&t.autoClear===!1&&t.clearDepth(),t.render(n,o),t.setRenderTarget(i,2,s),p&&t.autoClear===!1&&t.clearDepth(),t.render(n,a),t.setRenderTarget(i,3,s),p&&t.autoClear===!1&&t.clearDepth(),t.render(n,c),t.setRenderTarget(i,4,s),p&&t.autoClear===!1&&t.clearDepth(),t.render(n,l),i.texture.generateMipmaps=_,t.setRenderTarget(i,5,s),p&&t.autoClear===!1&&t.clearDepth(),t.render(n,h),t.setRenderTarget(d,u,f),t.xr.enabled=g,i.texture.needsPMREMUpdate=!0}},jc=class extends yn{constructor(t=[]){super(),this.isArrayCamera=!0,this.isMultiViewCamera=!1,this.cameras=t}};var ud="\\[\\]\\.:\\/",zy=new RegExp("["+ud+"]","g"),dd="[^"+ud+"]",Gy="[^"+ud.replace("\\.","")+"]",Vy=/((?:WC+[\/:])*)/.source.replace("WC",dd),Hy=/(WCOD+)?/.source.replace("WCOD",Gy),Wy=/(?:\.(WC+)(?:\[(.+)\])?)?/.source.replace("WC",dd),Xy=/\.(WC+)(?:\[(.+)\])?/.source.replace("WC",dd),Yy=new RegExp("^"+Vy+Hy+Wy+Xy+"$"),$y=["material","materials","bones","map"],Bu=class{constructor(t,n,i){let s=i||Te.parseTrackName(n);this._targetGroup=t,this._bindings=t.subscribe_(n,s)}getValue(t,n){this.bind();let i=this._targetGroup.nCachedObjects_,s=this._bindings[i];s!==void 0&&s.getValue(t,n)}setValue(t,n){let i=this._bindings;for(let s=this._targetGroup.nCachedObjects_,r=i.length;s!==r;++s)i[s].setValue(t,n)}bind(){let t=this._bindings;for(let n=this._targetGroup.nCachedObjects_,i=t.length;n!==i;++n)t[n].bind()}unbind(){let t=this._bindings;for(let n=this._targetGroup.nCachedObjects_,i=t.length;n!==i;++n)t[n].unbind()}},Te=class e{constructor(t,n,i){this.path=n,this.parsedPath=i||e.parseTrackName(n),this.node=e.findNode(t,this.parsedPath.nodeName),this.rootNode=t,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}static create(t,n,i){return t&&t.isAnimationObjectGroup?new e.Composite(t,n,i):new e(t,n,i)}static sanitizeNodeName(t){return t.replace(/\s/g,"_").replace(zy,"")}static parseTrackName(t){let n=Yy.exec(t);if(n===null)throw new Error("THREE.PropertyBinding: Cannot parse trackName: "+t);let i={nodeName:n[2],objectName:n[3],objectIndex:n[4],propertyName:n[5],propertyIndex:n[6]},s=i.nodeName&&i.nodeName.lastIndexOf(".");if(s!==void 0&&s!==-1){let r=i.nodeName.substring(s+1);$y.indexOf(r)!==-1&&(i.nodeName=i.nodeName.substring(0,s),i.objectName=r)}if(i.propertyName===null||i.propertyName.length===0)throw new Error("THREE.PropertyBinding: can not parse propertyName from trackName: "+t);return i}static findNode(t,n){if(n===void 0||n===""||n==="."||n===-1||n===t.name||n===t.uuid)return t;if(t.skeleton){let i=t.skeleton.getBoneByName(n);if(i!==void 0)return i}if(t.children){let i=function(r){for(let o=0;o<r.length;o++){let a=r[o];if(a.name===n||a.uuid===n)return a;let c=i(a.children);if(c)return c}return null},s=i(t.children);if(s)return s}return null}_getValue_unavailable(){}_setValue_unavailable(){}_getValue_direct(t,n){t[n]=this.targetObject[this.propertyName]}_getValue_array(t,n){let i=this.resolvedProperty;for(let s=0,r=i.length;s!==r;++s)t[n++]=i[s]}_getValue_arrayElement(t,n){t[n]=this.resolvedProperty[this.propertyIndex]}_getValue_toArray(t,n){this.resolvedProperty.toArray(t,n)}_setValue_direct(t,n){this.targetObject[this.propertyName]=t[n]}_setValue_direct_setNeedsUpdate(t,n){this.targetObject[this.propertyName]=t[n],this.targetObject.needsUpdate=!0}_setValue_direct_setMatrixWorldNeedsUpdate(t,n){this.targetObject[this.propertyName]=t[n],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_array(t,n){let i=this.resolvedProperty;for(let s=0,r=i.length;s!==r;++s)i[s]=t[n++]}_setValue_array_setNeedsUpdate(t,n){let i=this.resolvedProperty;for(let s=0,r=i.length;s!==r;++s)i[s]=t[n++];this.targetObject.needsUpdate=!0}_setValue_array_setMatrixWorldNeedsUpdate(t,n){let i=this.resolvedProperty;for(let s=0,r=i.length;s!==r;++s)i[s]=t[n++];this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_arrayElement(t,n){this.resolvedProperty[this.propertyIndex]=t[n]}_setValue_arrayElement_setNeedsUpdate(t,n){this.resolvedProperty[this.propertyIndex]=t[n],this.targetObject.needsUpdate=!0}_setValue_arrayElement_setMatrixWorldNeedsUpdate(t,n){this.resolvedProperty[this.propertyIndex]=t[n],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_fromArray(t,n){this.resolvedProperty.fromArray(t,n)}_setValue_fromArray_setNeedsUpdate(t,n){this.resolvedProperty.fromArray(t,n),this.targetObject.needsUpdate=!0}_setValue_fromArray_setMatrixWorldNeedsUpdate(t,n){this.resolvedProperty.fromArray(t,n),this.targetObject.matrixWorldNeedsUpdate=!0}_getValue_unbound(t,n){this.bind(),this.getValue(t,n)}_setValue_unbound(t,n){this.bind(),this.setValue(t,n)}bind(){let t=this.node,n=this.parsedPath,i=n.objectName,s=n.propertyName,r=n.propertyIndex;if(t||(t=e.findNode(this.rootNode,n.nodeName),this.node=t),this.getValue=this._getValue_unavailable,this.setValue=this._setValue_unavailable,!t){Ot("PropertyBinding: No target node found for track: "+this.path+".");return}if(i){let l=n.objectIndex;switch(i){case"materials":if(!t.material){Bt("PropertyBinding: Can not bind to material as node does not have a material.",this);return}if(!t.material.materials){Bt("PropertyBinding: Can not bind to material.materials as node.material does not have a materials array.",this);return}t=t.material.materials;break;case"bones":if(!t.skeleton){Bt("PropertyBinding: Can not bind to bones as node does not have a skeleton.",this);return}t=t.skeleton.bones;for(let h=0;h<t.length;h++)if(t[h].name===l){l=h;break}break;case"map":if("map"in t){t=t.map;break}if(!t.material){Bt("PropertyBinding: Can not bind to material as node does not have a material.",this);return}if(!t.material.map){Bt("PropertyBinding: Can not bind to material.map as node.material does not have a map.",this);return}t=t.material.map;break;default:if(t[i]===void 0){Bt("PropertyBinding: Can not bind to objectName of node undefined.",this);return}t=t[i]}if(l!==void 0){if(t[l]===void 0){Bt("PropertyBinding: Trying to bind to objectIndex of objectName, but is undefined.",this,t);return}t=t[l]}}let o=t[s];if(o===void 0){let l=n.nodeName;Bt("PropertyBinding: Trying to update property for track: "+l+"."+s+" but it wasn't found.",t);return}let a=this.Versioning.None;this.targetObject=t,t.isMaterial===!0?a=this.Versioning.NeedsUpdate:t.isObject3D===!0&&(a=this.Versioning.MatrixWorldNeedsUpdate);let c=this.BindingType.Direct;if(r!==void 0){if(s==="morphTargetInfluences"){if(!t.geometry){Bt("PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.",this);return}if(!t.geometry.morphAttributes){Bt("PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.morphAttributes.",this);return}t.morphTargetDictionary[r]!==void 0&&(r=t.morphTargetDictionary[r])}c=this.BindingType.ArrayElement,this.resolvedProperty=o,this.propertyIndex=r}else o.fromArray!==void 0&&o.toArray!==void 0?(c=this.BindingType.HasFromToArray,this.resolvedProperty=o):Array.isArray(o)?(c=this.BindingType.EntireArray,this.resolvedProperty=o):this.propertyName=s;this.getValue=this.GetterByBindingType[c],this.setValue=this.SetterByBindingTypeAndVersioning[c][a]}unbind(){this.node=null,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}};Te.Composite=Bu;Te.prototype.BindingType={Direct:0,EntireArray:1,ArrayElement:2,HasFromToArray:3};Te.prototype.Versioning={None:0,NeedsUpdate:1,MatrixWorldNeedsUpdate:2};Te.prototype.GetterByBindingType=[Te.prototype._getValue_direct,Te.prototype._getValue_array,Te.prototype._getValue_arrayElement,Te.prototype._getValue_toArray];Te.prototype.SetterByBindingTypeAndVersioning=[[Te.prototype._setValue_direct,Te.prototype._setValue_direct_setNeedsUpdate,Te.prototype._setValue_direct_setMatrixWorldNeedsUpdate],[Te.prototype._setValue_array,Te.prototype._setValue_array_setNeedsUpdate,Te.prototype._setValue_array_setMatrixWorldNeedsUpdate],[Te.prototype._setValue_arrayElement,Te.prototype._setValue_arrayElement_setNeedsUpdate,Te.prototype._setValue_arrayElement_setMatrixWorldNeedsUpdate],[Te.prototype._setValue_fromArray,Te.prototype._setValue_fromArray_setNeedsUpdate,Te.prototype._setValue_fromArray_setMatrixWorldNeedsUpdate]];var cT=new Float32Array(1);var io=class{constructor(t=1,n=0,i=0){this.radius=t,this.phi=n,this.theta=i}set(t,n,i){return this.radius=t,this.phi=n,this.theta=i,this}copy(t){return this.radius=t.radius,this.phi=t.phi,this.theta=t.theta,this}makeSafe(){return this.phi=$t(this.phi,1e-6,Math.PI-1e-6),this}setFromVector3(t){return this.setFromCartesianCoords(t.x,t.y,t.z)}setFromCartesianCoords(t,n,i){return this.radius=Math.sqrt(t*t+n*n+i*i),this.radius===0?(this.theta=0,this.phi=0):(this.theta=Math.atan2(t,i),this.phi=Math.acos($t(n/this.radius,-1,1))),this}clone(){return new this.constructor().copy(this)}};var xd=class xd{constructor(t,n,i,s){this.elements=[1,0,0,1],t!==void 0&&this.set(t,n,i,s)}identity(){return this.set(1,0,0,1),this}fromArray(t,n=0){for(let i=0;i<4;i++)this.elements[i]=t[i+n];return this}set(t,n,i,s){let r=this.elements;return r[0]=t,r[2]=n,r[1]=i,r[3]=s,this}};xd.prototype.isMatrix2=!0;var ku=xd;var aa=class extends gi{constructor(t,n=null){super(),this.object=t,this.domElement=n,this.enabled=!0,this.state=-1,this.keys={},this.mouseButtons={LEFT:null,MIDDLE:null,RIGHT:null},this.touches={ONE:null,TWO:null}}connect(t){this.domElement!==null&&this.disconnect(),this.domElement=t}disconnect(){}dispose(){}update(){}};function fd(e,t,n,i){let s=qy(i);switch(n){case sd:return e*t;case od:return e*t/s.components*s.byteLength;case rl:return e*t/s.components*s.byteLength;case Ds:return e*t*2/s.components*s.byteLength;case ol:return e*t*2/s.components*s.byteLength;case rd:return e*t*3/s.components*s.byteLength;case ii:return e*t*4/s.components*s.byteLength;case al:return e*t*4/s.components*s.byteLength;case da:case fa:return Math.floor((e+3)/4)*Math.floor((t+3)/4)*8;case pa:case ma:return Math.floor((e+3)/4)*Math.floor((t+3)/4)*16;case ll:case ul:return Math.max(e,16)*Math.max(t,8)/4;case cl:case hl:return Math.max(e,8)*Math.max(t,8)/2;case dl:case fl:case ml:case gl:return Math.floor((e+3)/4)*Math.floor((t+3)/4)*8;case pl:case ga:case _l:return Math.floor((e+3)/4)*Math.floor((t+3)/4)*16;case xl:return Math.floor((e+3)/4)*Math.floor((t+3)/4)*16;case yl:return Math.floor((e+4)/5)*Math.floor((t+3)/4)*16;case vl:return Math.floor((e+4)/5)*Math.floor((t+4)/5)*16;case Sl:return Math.floor((e+5)/6)*Math.floor((t+4)/5)*16;case Ml:return Math.floor((e+5)/6)*Math.floor((t+5)/6)*16;case bl:return Math.floor((e+7)/8)*Math.floor((t+4)/5)*16;case El:return Math.floor((e+7)/8)*Math.floor((t+5)/6)*16;case Al:return Math.floor((e+7)/8)*Math.floor((t+7)/8)*16;case Tl:return Math.floor((e+9)/10)*Math.floor((t+4)/5)*16;case wl:return Math.floor((e+9)/10)*Math.floor((t+5)/6)*16;case Rl:return Math.floor((e+9)/10)*Math.floor((t+7)/8)*16;case Cl:return Math.floor((e+9)/10)*Math.floor((t+9)/10)*16;case Il:return Math.floor((e+11)/12)*Math.floor((t+9)/10)*16;case Pl:return Math.floor((e+11)/12)*Math.floor((t+11)/12)*16;case Ll:case Dl:case Nl:return Math.ceil(e/4)*Math.ceil(t/4)*16;case Ul:case Fl:return Math.ceil(e/4)*Math.ceil(t/4)*8;case _a:case Ol:return Math.ceil(e/4)*Math.ceil(t/4)*16}throw new Error(`Unable to determine texture byte length for ${n} format.`)}function qy(e){switch(e){case Pn:case td:return{byteLength:1,components:1};case oo:case ed:case vi:return{byteLength:2,components:1};case il:case sl:return{byteLength:2,components:4};case xi:case nl:case yi:return{byteLength:4,components:1};case nd:case id:return{byteLength:4,components:3}}throw new Error(`THREE.TextureUtils: Unknown texture type ${e}.`)}typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("register",{detail:{revision:"186"}}));typeof window<"u"&&(window.__THREE__?Ot("WARNING: Multiple instances of Three.js being imported."):window.__THREE__="186");function y0(){let e=null,t=!1,n=null,i=null;function s(r,o){i=e.requestAnimationFrame(s),n(r,o)}return{start:function(){t!==!0&&n!==null&&e!==null&&(i=e.requestAnimationFrame(s),t=!0)},stop:function(){e!==null&&e.cancelAnimationFrame(i),t=!1},setAnimationLoop:function(r){n=r},setContext:function(r){e=r}}}function Zy(e){let t=new WeakMap;function n(a,c){let l=a.array,h=a.usage,d=l.byteLength,u=e.createBuffer();e.bindBuffer(c,u),e.bufferData(c,l,h),a.onUploadCallback();let f;if(l instanceof Float32Array)f=e.FLOAT;else if(typeof Float16Array<"u"&&l instanceof Float16Array)f=e.HALF_FLOAT;else if(l instanceof Uint16Array)a.isFloat16BufferAttribute?f=e.HALF_FLOAT:f=e.UNSIGNED_SHORT;else if(l instanceof Int16Array)f=e.SHORT;else if(l instanceof Uint32Array)f=e.UNSIGNED_INT;else if(l instanceof Int32Array)f=e.INT;else if(l instanceof Int8Array)f=e.BYTE;else if(l instanceof Uint8Array)f=e.UNSIGNED_BYTE;else if(l instanceof Uint8ClampedArray)f=e.UNSIGNED_BYTE;else throw new Error("THREE.WebGLAttributes: Unsupported buffer data format: "+l);return{buffer:u,type:f,bytesPerElement:l.BYTES_PER_ELEMENT,version:a.version,size:d}}function i(a,c,l){let h=c.array,d=c.updateRanges;if(e.bindBuffer(l,a),d.length===0)e.bufferSubData(l,0,h);else{d.sort((f,g)=>f.start-g.start);let u=0;for(let f=1;f<d.length;f++){let g=d[u],_=d[f];_.start<=g.start+g.count+1?g.count=Math.max(g.count,_.start+_.count-g.start):(++u,d[u]=_)}d.length=u+1;for(let f=0,g=d.length;f<g;f++){let _=d[f];e.bufferSubData(l,_.start*h.BYTES_PER_ELEMENT,h,_.start,_.count)}c.clearUpdateRanges()}c.onUploadCallback()}function s(a){return a.isInterleavedBufferAttribute&&(a=a.data),t.get(a)}function r(a){a.isInterleavedBufferAttribute&&(a=a.data);let c=t.get(a);c&&(e.deleteBuffer(c.buffer),t.delete(a))}function o(a,c){if(a.isInterleavedBufferAttribute&&(a=a.data),a.isGLBufferAttribute){let h=t.get(a);(!h||h.version<a.version)&&t.set(a,{buffer:a.buffer,type:a.type,bytesPerElement:a.elementSize,version:a.version});return}let l=t.get(a);if(l===void 0)t.set(a,n(a,c));else if(l.version<a.version){if(l.size!==a.array.byteLength)throw new Error("THREE.WebGLAttributes: The size of the buffer attribute's array buffer does not match the original size. Resizing buffer attributes is not supported.");i(l.buffer,a,c),l.version=a.version}}return{get:s,remove:r,update:o}}var jy=`#ifdef USE_ALPHAHASH
	if ( diffuseColor.a < getAlphaHashThreshold( vPosition ) ) discard;
#endif`,Jy=`#ifdef USE_ALPHAHASH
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
#endif`,Qy=`#ifdef USE_ALPHAMAP
	diffuseColor.a *= texture2D( alphaMap, vAlphaMapUv ).g;
#endif`,tv=`#ifdef USE_ALPHAMAP
	uniform sampler2D alphaMap;
#endif`,ev=`#ifdef USE_ALPHATEST
	#ifdef ALPHA_TO_COVERAGE
	diffuseColor.a = smoothstep( alphaTest, alphaTest + fwidth( diffuseColor.a ), diffuseColor.a );
	if ( diffuseColor.a == 0.0 ) discard;
	#else
	if ( diffuseColor.a < alphaTest ) discard;
	#endif
#endif`,nv=`#ifdef USE_ALPHATEST
	uniform float alphaTest;
#endif`,iv=`#ifdef USE_AOMAP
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
#endif`,sv=`#ifdef USE_AOMAP
	uniform sampler2D aoMap;
	uniform float aoMapIntensity;
#endif`,rv=`#ifdef USE_BATCHING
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
	vec4 getBatchingColor( const in float i ) {
		int size = textureSize( batchingColorTexture, 0 ).x;
		int j = int( i );
		int x = j % size;
		int y = j / size;
		return texelFetch( batchingColorTexture, ivec2( x, y ), 0 );
	}
#endif`,ov=`#ifdef USE_BATCHING
	mat4 batchingMatrix = getBatchingMatrix( getIndirectIndex( gl_DrawID ) );
#endif`,av=`vec3 transformed = vec3( position );
#ifdef USE_ALPHAHASH
	vPosition = vec3( position );
#endif`,cv=`vec3 objectNormal = vec3( normal );
#ifdef USE_TANGENT
	vec3 objectTangent = vec3( tangent.xyz );
#endif`,lv=`float G_BlinnPhong_Implicit( ) {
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
} // validated`,hv=`#ifdef USE_IRIDESCENCE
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
#endif`,uv=`#ifdef USE_BUMPMAP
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
#endif`,dv=`#if NUM_CLIPPING_PLANES > 0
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
#endif`,fv=`#if NUM_CLIPPING_PLANES > 0
	varying vec3 vClipPosition;
	uniform vec4 clippingPlanes[ NUM_CLIPPING_PLANES ];
#endif`,pv=`#if NUM_CLIPPING_PLANES > 0
	varying vec3 vClipPosition;
#endif`,mv=`#if NUM_CLIPPING_PLANES > 0
	vClipPosition = - mvPosition.xyz;
#endif`,gv=`#if defined( USE_COLOR ) || defined( USE_COLOR_ALPHA )
	diffuseColor *= vColor;
#endif`,_v=`#if defined( USE_COLOR ) || defined( USE_COLOR_ALPHA )
	varying vec4 vColor;
#endif`,xv=`#if defined( USE_COLOR ) || defined( USE_COLOR_ALPHA ) || defined( USE_INSTANCING_COLOR ) || defined( USE_BATCHING_COLOR )
	varying vec4 vColor;
#endif`,yv=`#if defined( USE_COLOR ) || defined( USE_COLOR_ALPHA ) || defined( USE_INSTANCING_COLOR ) || defined( USE_BATCHING_COLOR )
	vColor = vec4( 1.0 );
#endif
#ifdef USE_COLOR_ALPHA
	vColor *= color;
#elif defined( USE_COLOR )
	vColor.rgb *= color;
#endif
#ifdef USE_INSTANCING_COLOR
	vColor.rgb *= instanceColor.rgb;
#endif
#ifdef USE_BATCHING_COLOR
	vColor *= getBatchingColor( getIndirectIndex( gl_DrawID ) );
#endif`,vv=`#define PI 3.141592653589793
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
#define inverseTransformDirection transformDirectionByInverseViewMatrix
vec3 transformNormalByInverseViewMatrix( in vec3 normal, in mat4 viewMatrix ) {
	return normalize( ( vec4( normal, 0.0 ) * viewMatrix ).xyz );
}
vec3 transformDirectionByInverseViewMatrix( in vec3 dir, in mat4 viewMatrix ) {
	return normalize( ( vec4( dir, 0.0 ) * viewMatrix ).xyz );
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
} // validated`,Sv=`#ifdef ENVMAP_TYPE_CUBE_UV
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
#endif`,Mv=`vec3 transformedNormal = objectNormal;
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
#endif`,bv=`#ifdef USE_DISPLACEMENTMAP
	uniform sampler2D displacementMap;
	uniform float displacementScale;
	uniform float displacementBias;
#endif`,Ev=`#ifdef USE_DISPLACEMENTMAP
	transformed += normalize( objectNormal ) * ( texture2D( displacementMap, vDisplacementMapUv ).x * displacementScale + displacementBias );
#endif`,Av=`#ifdef USE_EMISSIVEMAP
	vec4 emissiveColor = texture2D( emissiveMap, vEmissiveMapUv );
	#ifdef DECODE_VIDEO_TEXTURE_EMISSIVE
		emissiveColor = sRGBTransferEOTF( emissiveColor );
	#endif
	totalEmissiveRadiance *= emissiveColor.rgb;
#endif`,Tv=`#ifdef USE_EMISSIVEMAP
	uniform sampler2D emissiveMap;
#endif`,wv="gl_FragColor = linearToOutputTexel( gl_FragColor );",Rv=`vec4 LinearTransferOETF( in vec4 value ) {
	return value;
}
vec4 sRGBTransferEOTF( in vec4 value ) {
	return vec4( mix( pow( value.rgb * 0.9478672986 + vec3( 0.0521327014 ), vec3( 2.4 ) ), value.rgb * 0.0773993808, vec3( lessThanEqual( value.rgb, vec3( 0.04045 ) ) ) ), value.a );
}
vec4 sRGBTransferOETF( in vec4 value ) {
	return vec4( mix( pow( value.rgb, vec3( 0.41666 ) ) * 1.055 - vec3( 0.055 ), value.rgb * 12.92, vec3( lessThanEqual( value.rgb, vec3( 0.0031308 ) ) ) ), value.a );
}`,Cv=`#ifdef USE_ENVMAP
	#ifdef ENV_WORLDPOS
		vec3 cameraToFrag;
		if ( isOrthographic ) {
			cameraToFrag = normalize( vec3( - viewMatrix[ 0 ][ 2 ], - viewMatrix[ 1 ][ 2 ], - viewMatrix[ 2 ][ 2 ] ) );
		} else {
			cameraToFrag = normalize( vWorldPosition - cameraPosition );
		}
		vec3 worldNormal = transformNormalByInverseViewMatrix( normal, viewMatrix );
		#ifdef ENVMAP_MODE_REFLECTION
			vec3 reflectVec = reflect( cameraToFrag, worldNormal );
		#else
			vec3 reflectVec = refract( cameraToFrag, worldNormal, refractionRatio );
		#endif
	#else
		vec3 reflectVec = vReflect;
	#endif
	#ifdef ENVMAP_TYPE_CUBE
		vec4 envColor = textureCube( envMap, envMapRotation * reflectVec );
		#ifdef ENVMAP_BLENDING_MULTIPLY
			outgoingLight = mix( outgoingLight, outgoingLight * envColor.xyz, specularStrength * reflectivity );
		#elif defined( ENVMAP_BLENDING_MIX )
			outgoingLight = mix( outgoingLight, envColor.xyz, specularStrength * reflectivity );
		#elif defined( ENVMAP_BLENDING_ADD )
			outgoingLight += envColor.xyz * specularStrength * reflectivity;
		#endif
	#endif
#endif`,Iv=`#ifdef USE_ENVMAP
	uniform float envMapIntensity;
	uniform mat3 envMapRotation;
	#ifdef ENVMAP_TYPE_CUBE
		uniform samplerCube envMap;
	#else
		uniform sampler2D envMap;
	#endif
#endif`,Pv=`#ifdef USE_ENVMAP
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
#endif`,Lv=`#ifdef USE_ENVMAP
	#if defined( USE_BUMPMAP ) || defined( USE_NORMALMAP ) || defined( PHONG ) || defined( LAMBERT )
		#define ENV_WORLDPOS
	#endif
	#ifdef ENV_WORLDPOS
		
		varying vec3 vWorldPosition;
	#else
		varying vec3 vReflect;
		uniform float refractionRatio;
	#endif
#endif`,Dv=`#ifdef USE_ENVMAP
	#ifdef ENV_WORLDPOS
		vWorldPosition = worldPosition.xyz;
	#else
		vec3 cameraToVertex;
		if ( isOrthographic ) {
			cameraToVertex = normalize( vec3( - viewMatrix[ 0 ][ 2 ], - viewMatrix[ 1 ][ 2 ], - viewMatrix[ 2 ][ 2 ] ) );
		} else {
			cameraToVertex = normalize( worldPosition.xyz - cameraPosition );
		}
		vec3 worldNormal = transformNormalByInverseViewMatrix( transformedNormal, viewMatrix );
		#ifdef ENVMAP_MODE_REFLECTION
			vReflect = reflect( cameraToVertex, worldNormal );
		#else
			vReflect = refract( cameraToVertex, worldNormal, refractionRatio );
		#endif
	#endif
#endif`,Nv=`#ifdef USE_FOG
	vFogDepth = - mvPosition.z;
#endif`,Uv=`#ifdef USE_FOG
	varying float vFogDepth;
#endif`,Fv=`#ifdef USE_FOG
	#ifdef FOG_EXP2
		float fogFactor = 1.0 - exp( - fogDensity * fogDensity * vFogDepth * vFogDepth );
	#else
		float fogFactor = smoothstep( fogNear, fogFar, vFogDepth );
	#endif
	gl_FragColor.rgb = mix( gl_FragColor.rgb, fogColor, fogFactor );
#endif`,Ov=`#ifdef USE_FOG
	uniform vec3 fogColor;
	varying float vFogDepth;
	#ifdef FOG_EXP2
		uniform float fogDensity;
	#else
		uniform float fogNear;
		uniform float fogFar;
	#endif
#endif`,Bv=`#ifdef USE_GRADIENTMAP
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
}`,kv=`#ifdef USE_LIGHTMAP
	uniform sampler2D lightMap;
	uniform float lightMapIntensity;
#endif`,zv=`LambertMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.specularStrength = specularStrength;`,Gv=`varying vec3 vViewPosition;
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
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Lambert`,Vv=`uniform bool receiveShadow;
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
	vec3 worldNormal = transformNormalByInverseViewMatrix( normal, viewMatrix );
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
#if NUM_SUN_LIGHTS > 0
	struct SunLight {
		vec3 direction;
		vec3 color;
	};
	uniform SunLight sunLights[ NUM_SUN_LIGHTS ];
	void getSunLightInfo( const in SunLight sunLight, out IncidentLight light ) {
		light.color = sunLight.color;
		light.direction = sunLight.direction;
		light.visible = true;
	}
#endif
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
#endif
#include <lightprobes_pars_fragment>`,Hv=`#ifdef USE_ENVMAP
	vec3 getIBLIrradiance( const in vec3 normal ) {
		#ifdef ENVMAP_TYPE_CUBE_UV
			vec3 worldNormal = transformNormalByInverseViewMatrix( normal, viewMatrix );
			vec4 envMapColor = textureCubeUV( envMap, envMapRotation * worldNormal, 1.0 );
			return PI * envMapColor.rgb * envMapIntensity;
		#else
			return vec3( 0.0 );
		#endif
	}
	vec3 getIBLRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness ) {
		#ifdef ENVMAP_TYPE_CUBE_UV
			vec3 reflectVec = reflect( - viewDir, normal );
			reflectVec = normalize( mix( reflectVec, normal, pow4( roughness ) ) );
			reflectVec = transformDirectionByInverseViewMatrix( reflectVec, viewMatrix );
			vec4 envMapColor = textureCubeUV( envMap, envMapRotation * reflectVec, roughness );
			return envMapColor.rgb * envMapIntensity;
		#else
			return vec3( 0.0 );
		#endif
	}
	#ifdef USE_RETROREFLECTION
		vec3 getIBLRetroRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness ) {
			#ifdef ENVMAP_TYPE_CUBE_UV
				vec3 retroVec = normalize( mix( viewDir, normal, pow4( roughness ) ) );
				retroVec = transformDirectionByInverseViewMatrix( retroVec, viewMatrix );
				vec4 envMapColor = textureCubeUV( envMap, envMapRotation * retroVec, roughness );
				return envMapColor.rgb * envMapIntensity;
			#else
				return vec3( 0.0 );
			#endif
		}
	#endif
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
		#ifdef USE_RETROREFLECTION
			vec3 getIBLAnisotropyRetroRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness, const in vec3 bitangent, const in float anisotropy ) {
				#ifdef ENVMAP_TYPE_CUBE_UV
					vec3 bentNormal = cross( bitangent, viewDir );
					bentNormal = normalize( cross( bentNormal, bitangent ) );
					bentNormal = normalize( mix( bentNormal, normal, pow2( pow2( 1.0 - anisotropy * ( 1.0 - roughness ) ) ) ) );
					return getIBLRetroRadiance( viewDir, bentNormal, roughness );
				#else
					return vec3( 0.0 );
				#endif
			}
		#endif
	#endif
#endif`,Wv=`ToonMaterial material;
material.diffuseColor = diffuseColor.rgb;`,Xv=`varying vec3 vViewPosition;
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
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Toon`,Yv=`BlinnPhongMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.specularColor = specular;
material.specularShininess = shininess;
material.specularStrength = specularStrength;`,$v=`varying vec3 vViewPosition;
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
#define RE_IndirectDiffuse		RE_IndirectDiffuse_BlinnPhong`,qv=`PhysicalMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.diffuseContribution = diffuseColor.rgb * ( 1.0 - metalnessFactor );
material.metalness = metalnessFactor;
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
	material.specularColor = min( pow2( ( material.ior - 1.0 ) / ( material.ior + 1.0 ) ) * specularColorFactor, vec3( 1.0 ) ) * specularIntensityFactor;
	material.specularColorBlended = mix( material.specularColor, diffuseColor.rgb, metalnessFactor );
#else
	material.specularColor = vec3( 0.04 );
	material.specularColorBlended = mix( material.specularColor, diffuseColor.rgb, metalnessFactor );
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
#ifdef USE_RETROREFLECTION
	material.retroreflectivity = retroreflectivity;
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
	material.sheenRoughness = clamp( sheenRoughness, 0.0001, 1.0 );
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
#endif`,Kv=`uniform sampler2D dfgLUT;
struct PhysicalMaterial {
	vec3 diffuseColor;
	vec3 diffuseContribution;
	vec3 specularColor;
	vec3 specularColorBlended;
	float roughness;
	float metalness;
	float specularF90;
	float dispersion;
	vec2 dfg;
	vec3 multiScatteringCompensation;
	#ifdef USE_RETROREFLECTION
		float retroreflectivity;
	#endif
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
		vec3 iridescenceF0Dielectric;
		vec3 iridescenceF0Metallic;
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
		return 0.5 / max( gv + gl, EPSILON );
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
	vec3 f0 = material.specularColorBlended;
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
	mat3 mat = mInv * transpose( mat3( T1, T2, N ) );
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
	float rInv = 1.0 / ( roughness + 0.1 );
	float a = -1.9362 + 1.0678 * roughness + 0.4573 * r2 - 0.8469 * rInv;
	float b = -0.6014 + 0.5538 * roughness - 0.4670 * r2 - 0.1255 * rInv;
	float DG = exp( a * dotNV + b );
	return saturate( DG );
}
vec3 EnvironmentBRDF( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float roughness ) {
	float dotNV = saturate( dot( normal, viewDir ) );
	vec2 fab = texture2D( dfgLUT, vec2( roughness, dotNV ) ).rg;
	return specularColor * fab.x + specularF90 * fab.y;
}
#ifdef USE_IRIDESCENCE
void computeMultiscatteringIridescence( const in vec2 fab, const in vec3 specularColor, const in float specularF90, const in float iridescence, const in vec3 iridescenceF0, inout vec3 singleScatter, inout vec3 multiScatter ) {
#else
void computeMultiscattering( const in vec2 fab, const in vec3 specularColor, const in float specularF90, inout vec3 singleScatter, inout vec3 multiScatter ) {
#endif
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
		vec3 fresnel = ( material.specularColorBlended * t2.x + ( material.specularF90 - material.specularColorBlended ) * t2.y );
		reflectedLight.directSpecular += lightColor * fresnel * LTC_Evaluate( normal, viewDir, position, mInv, rectCoords );
		reflectedLight.directDiffuse += lightColor * material.diffuseContribution * LTC_Evaluate( normal, viewDir, position, mat3( 1.0 ), rectCoords );
		#ifdef USE_CLEARCOAT
			vec3 Ncc = geometryClearcoatNormal;
			vec2 uvClearcoat = LTC_Uv( Ncc, viewDir, material.clearcoatRoughness );
			vec4 t1Clearcoat = texture2D( ltc_1, uvClearcoat );
			vec4 t2Clearcoat = texture2D( ltc_2, uvClearcoat );
			mat3 mInvClearcoat = mat3(
				vec3( t1Clearcoat.x, 0, t1Clearcoat.y ),
				vec3(             0, 1,             0 ),
				vec3( t1Clearcoat.z, 0, t1Clearcoat.w )
			);
			vec3 fresnelClearcoat = material.clearcoatF0 * t2Clearcoat.x + ( material.clearcoatF90 - material.clearcoatF0 ) * t2Clearcoat.y;
			clearcoatSpecularDirect += lightColor * fresnelClearcoat * LTC_Evaluate( Ncc, viewDir, position, mInvClearcoat, rectCoords );
		#endif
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
 
 		float sheenAlbedoV = IBLSheenBRDF( geometryNormal, geometryViewDir, material.sheenRoughness );
 		float sheenAlbedoL = IBLSheenBRDF( geometryNormal, directLight.direction, material.sheenRoughness );
 
 		float sheenEnergyComp = 1.0 - max3( material.sheenColor ) * max( sheenAlbedoV, sheenAlbedoL );
 
 		irradiance *= sheenEnergyComp;
 
 	#endif
	vec3 specularBRDF = BRDF_GGX( directLight.direction, geometryViewDir, geometryNormal, material );
	#ifdef USE_RETROREFLECTION
		vec3 retroViewDir = reflect( - geometryViewDir, geometryNormal );
		vec3 retroSpecularBRDF = BRDF_GGX( directLight.direction, retroViewDir, geometryNormal, material );
		specularBRDF = mix( specularBRDF, retroSpecularBRDF, saturate( material.retroreflectivity ) );
	#endif
	reflectedLight.directSpecular += irradiance * specularBRDF * material.multiScatteringCompensation;
	vec3 halfDir = normalize( directLight.direction + geometryViewDir );
	float dotVH = saturate( dot( geometryViewDir, halfDir ) );
	vec3 F = F_Schlick( material.specularColor, material.specularF90, dotVH );
	#ifdef USE_RETROREFLECTION
		vec3 retroHalfDir = normalize( directLight.direction + retroViewDir );
		float dotRetroVH = saturate( dot( retroViewDir, retroHalfDir ) );
		vec3 retroF = F_Schlick( material.specularColor, material.specularF90, dotRetroVH );
		F = mix( F, retroF, saturate( material.retroreflectivity ) );
	#endif
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseContribution ) * ( 1.0 - F );
}
void RE_IndirectDiffuse_Physical( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
	vec3 singleScattering = vec3( 0.0 );
	vec3 multiScattering = vec3( 0.0 );
	#ifdef USE_IRIDESCENCE
		computeMultiscatteringIridescence( material.dfg, material.specularColor, material.specularF90, material.iridescence, material.iridescenceF0Dielectric, singleScattering, multiScattering );
	#else
		computeMultiscattering( material.dfg, material.specularColor, material.specularF90, singleScattering, multiScattering );
	#endif
	vec3 diffuse = irradiance * BRDF_Lambert( material.diffuseContribution ) * ( 1.0 - singleScattering - multiScattering );
	#ifdef USE_SHEEN
		float sheenAlbedo = IBLSheenBRDF( geometryNormal, geometryViewDir, material.sheenRoughness );
		sheenSpecularIndirect += irradiance * material.sheenColor * sheenAlbedo * RECIPROCAL_PI;
		float sheenEnergyComp = 1.0 - max3( material.sheenColor ) * sheenAlbedo;
		diffuse *= sheenEnergyComp;
	#endif
	reflectedLight.indirectDiffuse += diffuse;
}
void RE_IndirectSpecular_Physical( const in vec3 radiance, const in vec3 irradiance, const in vec3 clearcoatRadiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight) {
	#ifdef USE_CLEARCOAT
		clearcoatSpecularIndirect += clearcoatRadiance * EnvironmentBRDF( geometryClearcoatNormal, geometryViewDir, material.clearcoatF0, material.clearcoatF90, material.clearcoatRoughness );
	#endif
	#ifdef USE_SHEEN
		sheenSpecularIndirect += irradiance * material.sheenColor * IBLSheenBRDF( geometryNormal, geometryViewDir, material.sheenRoughness ) * RECIPROCAL_PI;
 	#endif
	vec3 singleScatteringDielectric = vec3( 0.0 );
	vec3 multiScatteringDielectric = vec3( 0.0 );
	vec3 singleScatteringMetallic = vec3( 0.0 );
	vec3 multiScatteringMetallic = vec3( 0.0 );
	#ifdef USE_IRIDESCENCE
		computeMultiscatteringIridescence( material.dfg, material.specularColor, material.specularF90, material.iridescence, material.iridescenceF0Dielectric, singleScatteringDielectric, multiScatteringDielectric );
		computeMultiscatteringIridescence( material.dfg, material.diffuseColor, material.specularF90, material.iridescence, material.iridescenceF0Metallic, singleScatteringMetallic, multiScatteringMetallic );
	#else
		computeMultiscattering( material.dfg, material.specularColor, material.specularF90, singleScatteringDielectric, multiScatteringDielectric );
		computeMultiscattering( material.dfg, material.diffuseColor, material.specularF90, singleScatteringMetallic, multiScatteringMetallic );
	#endif
	vec3 singleScattering = mix( singleScatteringDielectric, singleScatteringMetallic, material.metalness );
	vec3 multiScattering = mix( multiScatteringDielectric, multiScatteringMetallic, material.metalness );
	vec3 totalScatteringDielectric = singleScatteringDielectric + multiScatteringDielectric;
	vec3 diffuse = material.diffuseContribution * ( 1.0 - totalScatteringDielectric );
	vec3 cosineWeightedIrradiance = irradiance * RECIPROCAL_PI;
	vec3 indirectSpecular = radiance * singleScattering;
	indirectSpecular += multiScattering * cosineWeightedIrradiance;
	vec3 indirectDiffuse = diffuse * cosineWeightedIrradiance;
	#ifdef USE_SHEEN
		float sheenAlbedo = IBLSheenBRDF( geometryNormal, geometryViewDir, material.sheenRoughness );
		float sheenEnergyComp = 1.0 - max3( material.sheenColor ) * sheenAlbedo;
		indirectSpecular *= sheenEnergyComp;
		indirectDiffuse *= sheenEnergyComp;
	#endif
	reflectedLight.indirectSpecular += indirectSpecular;
	reflectedLight.indirectDiffuse += indirectDiffuse;
}
#define RE_Direct				RE_Direct_Physical
#define RE_Direct_RectArea		RE_Direct_RectArea_Physical
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Physical
#define RE_IndirectSpecular		RE_IndirectSpecular_Physical
float computeSpecularOcclusion( const in float dotNV, const in float ambientOcclusion, const in float roughness ) {
	return saturate( pow( dotNV + ambientOcclusion, exp2( - 16.0 * roughness - 1.0 ) ) - 1.0 + ambientOcclusion );
}`,Zv=`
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
		vec3 iridescenceFresnelDielectric = evalIridescence( 1.0, material.iridescenceIOR, dotNVi, material.iridescenceThickness, material.specularColor );
		vec3 iridescenceFresnelMetallic = evalIridescence( 1.0, material.iridescenceIOR, dotNVi, material.iridescenceThickness, material.diffuseColor );
		material.iridescenceFresnel = mix( iridescenceFresnelDielectric, iridescenceFresnelMetallic, material.metalness );
		material.iridescenceF0Dielectric = Schlick_to_F0( iridescenceFresnelDielectric, 1.0, dotNVi );
		material.iridescenceF0Metallic = Schlick_to_F0( iridescenceFresnelMetallic, 1.0, dotNVi );
	}
#endif
#ifdef STANDARD
	float dotNVms = saturate( dot( geometryNormal, geometryViewDir ) );
	material.dfg = texture2D( dfgLUT, vec2( material.roughness, dotNVms ) ).rg;
	#if ( NUM_SUN_LIGHTS > 0 || NUM_DIR_LIGHTS > 0 || NUM_POINT_LIGHTS > 0 || NUM_SPOT_LIGHTS > 0 )
		float EssMs = material.dfg.x + material.dfg.y;
		material.multiScatteringCompensation = 1.0 + material.specularColorBlended * ( 1.0 / EssMs - 1.0 );
	#endif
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
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_POINT_LIGHT_SHADOWS ) && ( defined( SHADOWMAP_TYPE_PCF ) || defined( SHADOWMAP_TYPE_BASIC ) )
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
#if ( NUM_SUN_LIGHTS > 0 ) && defined( RE_Direct )
	SunLight sunLight;
	#if defined( USE_SHADOWMAP ) && NUM_SUN_LIGHT_SHADOWS > 0
	SunLightShadow sunLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SUN_LIGHTS; i ++ ) {
		sunLight = sunLights[ i ];
		getSunLightInfo( sunLight, directLight );
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_SUN_LIGHT_SHADOWS )
		sunLightShadow = sunLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getSunShadow( sunShadowMap[ i ], sunLightShadow, UNROLLED_LOOP_INDEX ) : 1.0;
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
	#ifdef USE_LIGHT_PROBES_GRID
		vec3 probeWorldPos = ( ( vec4( geometryPosition, 1.0 ) - viewMatrix[ 3 ] ) * viewMatrix ).xyz;
		vec3 probeWorldNormal = transformNormalByInverseViewMatrix( geometryNormal, viewMatrix );
		irradiance += getLightProbeGridIrradiance( probeWorldPos, probeWorldNormal );
	#endif
#endif
#if defined( RE_IndirectSpecular )
	vec3 radiance = vec3( 0.0 );
	vec3 clearcoatRadiance = vec3( 0.0 );
#endif`,jv=`#if defined( RE_IndirectDiffuse )
	#ifdef USE_LIGHTMAP
		vec4 lightMapTexel = texture2D( lightMap, vLightMapUv );
		vec3 lightMapIrradiance = lightMapTexel.rgb * lightMapIntensity;
		irradiance += lightMapIrradiance;
	#endif
	#if defined( USE_ENVMAP ) && defined( ENVMAP_TYPE_CUBE_UV )
		#if defined( STANDARD ) || defined( LAMBERT ) || defined( PHONG )
			iblIrradiance += getIBLIrradiance( geometryNormal );
		#endif
	#endif
#endif
#if defined( USE_ENVMAP ) && defined( RE_IndirectSpecular )
	#ifdef USE_ANISOTROPY
		vec3 iblRadiance = getIBLAnisotropyRadiance( geometryViewDir, geometryNormal, material.roughness, material.anisotropyB, material.anisotropy );
	#else
		vec3 iblRadiance = getIBLRadiance( geometryViewDir, geometryNormal, material.roughness );
	#endif
	#ifdef USE_RETROREFLECTION
		#ifdef USE_ANISOTROPY
			vec3 retroIBLRadiance = getIBLAnisotropyRetroRadiance( geometryViewDir, geometryNormal, material.roughness, material.anisotropyB, material.anisotropy );
		#else
			vec3 retroIBLRadiance = getIBLRetroRadiance( geometryViewDir, geometryNormal, material.roughness );
		#endif
		iblRadiance = mix( iblRadiance, retroIBLRadiance, saturate( material.retroreflectivity ) );
	#endif
	radiance += iblRadiance;
	#ifdef USE_CLEARCOAT
		clearcoatRadiance += getIBLRadiance( geometryViewDir, geometryClearcoatNormal, material.clearcoatRoughness );
	#endif
#endif`,Jv=`#if defined( RE_IndirectDiffuse )
	#if defined( LAMBERT ) || defined( PHONG )
		irradiance += iblIrradiance;
	#endif
	RE_IndirectDiffuse( irradiance, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
#endif
#if defined( RE_IndirectSpecular )
	RE_IndirectSpecular( radiance, iblIrradiance, clearcoatRadiance, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
#endif`,Qv=`#ifdef USE_LIGHT_PROBES_GRID
uniform highp sampler3D probesSH;
uniform vec3 probesMin;
uniform vec3 probesMax;
uniform vec3 probesResolution;
vec3 getLightProbeGridIrradiance( vec3 worldPos, vec3 worldNormal ) {
	vec3 res = probesResolution;
	vec3 gridRange = probesMax - probesMin;
	vec3 resMinusOne = res - 1.0;
	vec3 probeSpacing = gridRange / resMinusOne;
	vec3 samplePos = worldPos + worldNormal * probeSpacing * 0.5;
	vec3 uvw = clamp( ( samplePos - probesMin ) / gridRange, 0.0, 1.0 );
	uvw = uvw * resMinusOne / res + 0.5 / res;
	float nz          = res.z;
	float paddedSlices = nz + 2.0;
	float atlasDepth  = 7.0 * paddedSlices;
	float uvZBase     = uvw.z * nz + 1.0;
	vec4 s0 = texture( probesSH, vec3( uvw.xy, ( uvZBase                       ) / atlasDepth ) );
	vec4 s1 = texture( probesSH, vec3( uvw.xy, ( uvZBase +       paddedSlices   ) / atlasDepth ) );
	vec4 s2 = texture( probesSH, vec3( uvw.xy, ( uvZBase + 2.0 * paddedSlices   ) / atlasDepth ) );
	vec4 s3 = texture( probesSH, vec3( uvw.xy, ( uvZBase + 3.0 * paddedSlices   ) / atlasDepth ) );
	vec4 s4 = texture( probesSH, vec3( uvw.xy, ( uvZBase + 4.0 * paddedSlices   ) / atlasDepth ) );
	vec4 s5 = texture( probesSH, vec3( uvw.xy, ( uvZBase + 5.0 * paddedSlices   ) / atlasDepth ) );
	vec4 s6 = texture( probesSH, vec3( uvw.xy, ( uvZBase + 6.0 * paddedSlices   ) / atlasDepth ) );
	vec3 c0 = s0.xyz;
	vec3 c1 = vec3( s0.w, s1.xy );
	vec3 c2 = vec3( s1.zw, s2.x );
	vec3 c3 = s2.yzw;
	vec3 c4 = s3.xyz;
	vec3 c5 = vec3( s3.w, s4.xy );
	vec3 c6 = vec3( s4.zw, s5.x );
	vec3 c7 = s5.yzw;
	vec3 c8 = s6.xyz;
	float x = worldNormal.x, y = worldNormal.y, z = worldNormal.z;
	vec3 result = c0 * 0.886227;
	result += c1 * 2.0 * 0.511664 * y;
	result += c2 * 2.0 * 0.511664 * z;
	result += c3 * 2.0 * 0.511664 * x;
	result += c4 * 2.0 * 0.429043 * x * y;
	result += c5 * 2.0 * 0.429043 * y * z;
	result += c6 * ( 0.743125 * z * z - 0.247708 );
	result += c7 * 2.0 * 0.429043 * x * z;
	result += c8 * 0.429043 * ( x * x - y * y );
	return max( result, vec3( 0.0 ) );
}
#endif`,t2=`#if defined( USE_LOGARITHMIC_DEPTH_BUFFER )
	gl_FragDepth = vIsPerspective == 0.0 ? gl_FragCoord.z : log2( vFragDepth ) * logDepthBufFC * 0.5;
#endif`,e2=`#if defined( USE_LOGARITHMIC_DEPTH_BUFFER )
	uniform float logDepthBufFC;
	varying float vFragDepth;
	varying float vIsPerspective;
#endif`,n2=`#ifdef USE_LOGARITHMIC_DEPTH_BUFFER
	varying float vFragDepth;
	varying float vIsPerspective;
#endif`,i2=`#ifdef USE_LOGARITHMIC_DEPTH_BUFFER
	vFragDepth = 1.0 + gl_Position.w;
	vIsPerspective = float( isPerspectiveMatrix( projectionMatrix ) );
#endif`,s2=`#ifdef USE_MAP
	vec4 sampledDiffuseColor = texture2D( map, vMapUv );
	#ifdef DECODE_VIDEO_TEXTURE
		sampledDiffuseColor = sRGBTransferEOTF( sampledDiffuseColor );
	#endif
	diffuseColor *= sampledDiffuseColor;
#endif`,r2=`#ifdef USE_MAP
	uniform sampler2D map;
#endif`,o2=`#if defined( USE_MAP ) || defined( USE_ALPHAMAP )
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
#endif`,a2=`#if defined( USE_POINTS_UV )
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
#endif`,c2=`float metalnessFactor = metalness;
#ifdef USE_METALNESSMAP
	vec4 texelMetalness = texture2D( metalnessMap, vMetalnessMapUv );
	metalnessFactor *= texelMetalness.b;
#endif`,l2=`#ifdef USE_METALNESSMAP
	uniform sampler2D metalnessMap;
#endif`,h2=`#ifdef USE_INSTANCING_MORPH
	float morphTargetInfluences[ MORPHTARGETS_COUNT ];
	float morphTargetBaseInfluence = texelFetch( morphTexture, ivec2( 0, gl_InstanceID ), 0 ).r;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		morphTargetInfluences[i] =  texelFetch( morphTexture, ivec2( i + 1, gl_InstanceID ), 0 ).r;
	}
#endif`,u2=`#if defined( USE_MORPHCOLORS )
	vColor *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		#if defined( USE_COLOR_ALPHA )
			if ( morphTargetInfluences[ i ] != 0.0 ) vColor += getMorph( gl_VertexID, i, 2 ) * morphTargetInfluences[ i ];
		#elif defined( USE_COLOR )
			if ( morphTargetInfluences[ i ] != 0.0 ) vColor += getMorph( gl_VertexID, i, 2 ).rgb * morphTargetInfluences[ i ];
		#endif
	}
#endif`,d2=`#ifdef USE_MORPHNORMALS
	objectNormal *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		if ( morphTargetInfluences[ i ] != 0.0 ) objectNormal += getMorph( gl_VertexID, i, 1 ).xyz * morphTargetInfluences[ i ];
	}
#endif`,f2=`#ifdef USE_MORPHTARGETS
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
#endif`,p2=`#ifdef USE_MORPHTARGETS
	transformed *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		if ( morphTargetInfluences[ i ] != 0.0 ) transformed += getMorph( gl_VertexID, i, 0 ).xyz * morphTargetInfluences[ i ];
	}
#endif`,m2=`float faceDirection = gl_FrontFacing ? 1.0 : - 1.0;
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
	#ifdef DOUBLE_SIDED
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
	#ifdef DOUBLE_SIDED
		tbn2[0] *= faceDirection;
		tbn2[1] *= faceDirection;
	#endif
#endif
vec3 nonPerturbedNormal = normal;`,g2=`#ifdef USE_NORMALMAP_OBJECTSPACE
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
	#if defined( USE_PACKED_NORMALMAP )
		mapN = vec3( mapN.xy, sqrt( saturate( 1.0 - dot( mapN.xy, mapN.xy ) ) ) );
	#endif
	mapN.xy *= normalScale;
	normal = normalize( tbn * mapN );
#elif defined( USE_BUMPMAP )
	normal = perturbNormalArb( - vViewPosition, normal, dHdxy_fwd(), faceDirection );
#endif`,_2=`#ifndef FLAT_SHADED
	varying vec3 vNormal;
	#ifdef USE_TANGENT
		varying vec3 vTangent;
		varying vec3 vBitangent;
	#endif
#endif`,x2=`#ifndef FLAT_SHADED
	varying vec3 vNormal;
	#ifdef USE_TANGENT
		varying vec3 vTangent;
		varying vec3 vBitangent;
	#endif
#endif`,y2=`#ifndef FLAT_SHADED
	vNormal = normalize( transformedNormal );
	#ifdef USE_TANGENT
		vTangent = normalize( transformedTangent );
		vBitangent = normalize( cross( vNormal, vTangent ) * tangent.w );
		#ifdef FLIP_SIDED
			vBitangent = - vBitangent;
		#endif
	#endif
#endif`,v2=`#ifdef USE_NORMALMAP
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
#endif`,S2=`#ifdef USE_CLEARCOAT
	vec3 clearcoatNormal = nonPerturbedNormal;
#endif`,M2=`#ifdef USE_CLEARCOAT_NORMALMAP
	vec3 clearcoatMapN = texture2D( clearcoatNormalMap, vClearcoatNormalMapUv ).xyz * 2.0 - 1.0;
	clearcoatMapN.xy *= clearcoatNormalScale;
	clearcoatNormal = normalize( tbn2 * clearcoatMapN );
#endif`,b2=`#ifdef USE_CLEARCOATMAP
	uniform sampler2D clearcoatMap;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	uniform sampler2D clearcoatNormalMap;
	uniform vec2 clearcoatNormalScale;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	uniform sampler2D clearcoatRoughnessMap;
#endif`,E2=`#ifdef USE_IRIDESCENCEMAP
	uniform sampler2D iridescenceMap;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	uniform sampler2D iridescenceThicknessMap;
#endif`,A2=`#ifdef OPAQUE
diffuseColor.a = 1.0;
#endif
#ifdef USE_TRANSMISSION
diffuseColor.a *= material.transmissionAlpha;
#endif
gl_FragColor = vec4( outgoingLight, diffuseColor.a );`,T2=`vec3 packNormalToRGB( const in vec3 normal ) {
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
	#ifdef USE_REVERSED_DEPTH_BUFFER
	
		return depth * ( far - near ) - far;
	#else
		return depth * ( near - far ) - near;
	#endif
}
float viewZToPerspectiveDepth( const in float viewZ, const in float near, const in float far ) {
	return ( ( near + viewZ ) * far ) / ( ( far - near ) * viewZ );
}
float perspectiveDepthToViewZ( const in float depth, const in float near, const in float far ) {
	
	#ifdef USE_REVERSED_DEPTH_BUFFER
		return ( near * far ) / ( ( near - far ) * depth - near );
	#else
		return ( near * far ) / ( ( far - near ) * depth - far );
	#endif
}`,w2=`#ifdef PREMULTIPLIED_ALPHA
	gl_FragColor.rgb *= gl_FragColor.a;
#endif`,R2=`vec4 mvPosition = vec4( transformed, 1.0 );
#ifdef USE_BATCHING
	mvPosition = batchingMatrix * mvPosition;
#endif
#ifdef USE_INSTANCING
	mvPosition = instanceMatrix * mvPosition;
#endif
mvPosition = modelViewMatrix * mvPosition;
gl_Position = projectionMatrix * mvPosition;`,C2=`#ifdef DITHERING
	gl_FragColor.rgb = dithering( gl_FragColor.rgb );
#endif`,I2=`#ifdef DITHERING
	vec3 dithering( vec3 color ) {
		float grid_position = rand( gl_FragCoord.xy );
		vec3 dither_shift_RGB = vec3( 0.25 / 255.0, -0.25 / 255.0, 0.25 / 255.0 );
		dither_shift_RGB = mix( 2.0 * dither_shift_RGB, -2.0 * dither_shift_RGB, grid_position );
		return color + dither_shift_RGB;
	}
#endif`,P2=`float roughnessFactor = roughness;
#ifdef USE_ROUGHNESSMAP
	vec4 texelRoughness = texture2D( roughnessMap, vRoughnessMapUv );
	roughnessFactor *= texelRoughness.g;
#endif`,L2=`#ifdef USE_ROUGHNESSMAP
	uniform sampler2D roughnessMap;
#endif`,D2=`#if NUM_SPOT_LIGHT_COORDS > 0
	varying vec4 vSpotLightCoord[ NUM_SPOT_LIGHT_COORDS ];
#endif
#if NUM_SPOT_LIGHT_MAPS > 0
	uniform sampler2D spotLightMap[ NUM_SPOT_LIGHT_MAPS ];
#endif
#ifdef USE_SHADOWMAP
	#if NUM_SUN_LIGHT_SHADOWS > 0
		#define SUN_LIGHT_CASCADES 2
		#if defined( SHADOWMAP_TYPE_PCF )
			uniform sampler2DShadow sunShadowMap[ NUM_SUN_LIGHT_SHADOWS ];
		#else
			uniform sampler2D sunShadowMap[ NUM_SUN_LIGHT_SHADOWS ];
		#endif
		uniform mat4 sunShadowMatrix[ NUM_SUN_LIGHT_SHADOWS * SUN_LIGHT_CASCADES ];
		uniform vec4 sunShadowCascade[ NUM_SUN_LIGHT_SHADOWS * SUN_LIGHT_CASCADES ];
		varying vec4 vSunShadowWorldPosition;
		varying vec3 vSunShadowWorldNormal;
		struct SunLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform SunLightShadow sunLightShadows[ NUM_SUN_LIGHT_SHADOWS ];
	#endif
	#if NUM_DIR_LIGHT_SHADOWS > 0
		#if defined( SHADOWMAP_TYPE_PCF )
			uniform sampler2DShadow directionalShadowMap[ NUM_DIR_LIGHT_SHADOWS ];
		#else
			uniform sampler2D directionalShadowMap[ NUM_DIR_LIGHT_SHADOWS ];
		#endif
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
		#if defined( SHADOWMAP_TYPE_PCF )
			uniform sampler2DShadow spotShadowMap[ NUM_SPOT_LIGHT_SHADOWS ];
		#else
			uniform sampler2D spotShadowMap[ NUM_SPOT_LIGHT_SHADOWS ];
		#endif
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
		#if defined( SHADOWMAP_TYPE_PCF )
			uniform samplerCubeShadow pointShadowMap[ NUM_POINT_LIGHT_SHADOWS ];
		#elif defined( SHADOWMAP_TYPE_BASIC )
			uniform samplerCube pointShadowMap[ NUM_POINT_LIGHT_SHADOWS ];
		#endif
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
	#if defined( SHADOWMAP_TYPE_PCF )
		float interleavedGradientNoise( vec2 position ) {
			return fract( 52.9829189 * fract( dot( position, vec2( 0.06711056, 0.00583715 ) ) ) );
		}
		vec2 vogelDiskSample( int sampleIndex, int samplesCount, float phi ) {
			const float goldenAngle = 2.399963229728653;
			float r = sqrt( ( float( sampleIndex ) + 0.5 ) / float( samplesCount ) );
			float theta = float( sampleIndex ) * goldenAngle + phi;
			return vec2( cos( theta ), sin( theta ) ) * r;
		}
	#endif
	#if defined( SHADOWMAP_TYPE_PCF )
		float getShadow( sampler2DShadow shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord ) {
			float shadow = 1.0;
			shadowCoord.xyz /= shadowCoord.w;
			shadowCoord.z += shadowBias;
			bool inFrustum = shadowCoord.x >= 0.0 && shadowCoord.x <= 1.0 && shadowCoord.y >= 0.0 && shadowCoord.y <= 1.0;
			bool frustumTest = inFrustum && shadowCoord.z <= 1.0;
			if ( frustumTest ) {
				vec2 texelSize = vec2( 1.0 ) / shadowMapSize;
				float radius = shadowRadius * texelSize.x;
				float phi = interleavedGradientNoise( gl_FragCoord.xy ) * PI2;
				shadow = (
					texture( shadowMap, vec3( shadowCoord.xy + vogelDiskSample( 0, 5, phi ) * radius, shadowCoord.z ) ) +
					texture( shadowMap, vec3( shadowCoord.xy + vogelDiskSample( 1, 5, phi ) * radius, shadowCoord.z ) ) +
					texture( shadowMap, vec3( shadowCoord.xy + vogelDiskSample( 2, 5, phi ) * radius, shadowCoord.z ) ) +
					texture( shadowMap, vec3( shadowCoord.xy + vogelDiskSample( 3, 5, phi ) * radius, shadowCoord.z ) ) +
					texture( shadowMap, vec3( shadowCoord.xy + vogelDiskSample( 4, 5, phi ) * radius, shadowCoord.z ) )
				) * 0.2;
			}
			return mix( 1.0, shadow, shadowIntensity );
		}
	#elif defined( SHADOWMAP_TYPE_VSM )
		float getShadow( sampler2D shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord ) {
			float shadow = 1.0;
			shadowCoord.xyz /= shadowCoord.w;
			#ifdef USE_REVERSED_DEPTH_BUFFER
				shadowCoord.z -= shadowBias;
			#else
				shadowCoord.z += shadowBias;
			#endif
			bool inFrustum = shadowCoord.x >= 0.0 && shadowCoord.x <= 1.0 && shadowCoord.y >= 0.0 && shadowCoord.y <= 1.0;
			bool frustumTest = inFrustum && shadowCoord.z <= 1.0;
			if ( frustumTest ) {
				vec2 distribution = texture2D( shadowMap, shadowCoord.xy ).rg;
				float mean = distribution.x;
				float variance = distribution.y * distribution.y;
				#ifdef USE_REVERSED_DEPTH_BUFFER
					float hard_shadow = step( mean, shadowCoord.z );
				#else
					float hard_shadow = step( shadowCoord.z, mean );
				#endif
				
				if ( hard_shadow == 1.0 ) {
					shadow = 1.0;
				} else {
					variance = max( variance, 0.0000001 );
					float d = shadowCoord.z - mean;
					float p_max = variance / ( variance + d * d );
					p_max = clamp( ( p_max - 0.3 ) / 0.65, 0.0, 1.0 );
					shadow = max( hard_shadow, p_max );
				}
			}
			return mix( 1.0, shadow, shadowIntensity );
		}
	#else
		float getShadow( sampler2D shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord ) {
			float shadow = 1.0;
			shadowCoord.xyz /= shadowCoord.w;
			#ifdef USE_REVERSED_DEPTH_BUFFER
				shadowCoord.z -= shadowBias;
			#else
				shadowCoord.z += shadowBias;
			#endif
			bool inFrustum = shadowCoord.x >= 0.0 && shadowCoord.x <= 1.0 && shadowCoord.y >= 0.0 && shadowCoord.y <= 1.0;
			bool frustumTest = inFrustum && shadowCoord.z <= 1.0;
			if ( frustumTest ) {
				float depth = texture2D( shadowMap, shadowCoord.xy ).r;
				#ifdef USE_REVERSED_DEPTH_BUFFER
					shadow = step( depth, shadowCoord.z );
				#else
					shadow = step( shadowCoord.z, depth );
				#endif
			}
			return mix( 1.0, shadow, shadowIntensity );
		}
	#endif
	#if NUM_SUN_LIGHT_SHADOWS > 0
		float getSunShadow(
			#if defined( SHADOWMAP_TYPE_PCF )
				sampler2DShadow shadowMap,
			#else
				sampler2D shadowMap,
			#endif
			SunLightShadow sunLightShadow,
			int shadowIndex
		) {
			vec4 shadowWorldPosition = vec4( vSunShadowWorldPosition.xyz + vSunShadowWorldNormal * sunLightShadow.shadowNormalBias, 1.0 );
			float viewDepth = vSunShadowWorldPosition.w;
			int cascadeOffset = shadowIndex * SUN_LIGHT_CASCADES;
			float shadow = 1.0;
			for ( int i = SUN_LIGHT_CASCADES - 1; i >= 0; i -- ) {
				vec4 cascade = sunShadowCascade[ cascadeOffset + i ];
				if ( viewDepth >= cascade.x && viewDepth < cascade.y ) {
					float cascadeShadow = getShadow(
						shadowMap,
						sunLightShadow.shadowMapSize,
						sunLightShadow.shadowIntensity,
						sunLightShadow.shadowBias,
						sunLightShadow.shadowRadius,
						sunShadowMatrix[ cascadeOffset + i ] * shadowWorldPosition
					);
					shadow = mix( cascadeShadow, shadow, smoothstep( cascade.z, cascade.y, viewDepth ) );
				}
			}
			return shadow;
		}
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
	#if defined( SHADOWMAP_TYPE_PCF )
	float getPointShadow( samplerCubeShadow shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord, float shadowCameraNear, float shadowCameraFar ) {
		float shadow = 1.0;
		vec3 lightToPosition = shadowCoord.xyz;
		vec3 bd3D = normalize( lightToPosition );
		vec3 absVec = abs( lightToPosition );
		float viewSpaceZ = max( max( absVec.x, absVec.y ), absVec.z );
		if ( viewSpaceZ - shadowCameraFar <= 0.0 && viewSpaceZ - shadowCameraNear >= 0.0 ) {
			#ifdef USE_REVERSED_DEPTH_BUFFER
				float dp = ( shadowCameraNear * ( shadowCameraFar - viewSpaceZ ) ) / ( viewSpaceZ * ( shadowCameraFar - shadowCameraNear ) );
				dp -= shadowBias;
			#else
				float dp = ( shadowCameraFar * ( viewSpaceZ - shadowCameraNear ) ) / ( viewSpaceZ * ( shadowCameraFar - shadowCameraNear ) );
				dp += shadowBias;
			#endif
			float texelSize = shadowRadius / shadowMapSize.x;
			vec3 absDir = abs( bd3D );
			vec3 tangent = absDir.x > absDir.z ? vec3( 0.0, 1.0, 0.0 ) : vec3( 1.0, 0.0, 0.0 );
			tangent = normalize( cross( bd3D, tangent ) );
			vec3 bitangent = cross( bd3D, tangent );
			float phi = interleavedGradientNoise( gl_FragCoord.xy ) * PI2;
			vec2 sample0 = vogelDiskSample( 0, 5, phi );
			vec2 sample1 = vogelDiskSample( 1, 5, phi );
			vec2 sample2 = vogelDiskSample( 2, 5, phi );
			vec2 sample3 = vogelDiskSample( 3, 5, phi );
			vec2 sample4 = vogelDiskSample( 4, 5, phi );
			shadow = (
				texture( shadowMap, vec4( bd3D + ( tangent * sample0.x + bitangent * sample0.y ) * texelSize, dp ) ) +
				texture( shadowMap, vec4( bd3D + ( tangent * sample1.x + bitangent * sample1.y ) * texelSize, dp ) ) +
				texture( shadowMap, vec4( bd3D + ( tangent * sample2.x + bitangent * sample2.y ) * texelSize, dp ) ) +
				texture( shadowMap, vec4( bd3D + ( tangent * sample3.x + bitangent * sample3.y ) * texelSize, dp ) ) +
				texture( shadowMap, vec4( bd3D + ( tangent * sample4.x + bitangent * sample4.y ) * texelSize, dp ) )
			) * 0.2;
		}
		return mix( 1.0, shadow, shadowIntensity );
	}
	#elif defined( SHADOWMAP_TYPE_BASIC )
	float getPointShadow( samplerCube shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord, float shadowCameraNear, float shadowCameraFar ) {
		float shadow = 1.0;
		vec3 lightToPosition = shadowCoord.xyz;
		vec3 absVec = abs( lightToPosition );
		float viewSpaceZ = max( max( absVec.x, absVec.y ), absVec.z );
		if ( viewSpaceZ - shadowCameraFar <= 0.0 && viewSpaceZ - shadowCameraNear >= 0.0 ) {
			float dp = ( shadowCameraFar * ( viewSpaceZ - shadowCameraNear ) ) / ( viewSpaceZ * ( shadowCameraFar - shadowCameraNear ) );
			dp += shadowBias;
			vec3 bd3D = normalize( lightToPosition );
			float depth = textureCube( shadowMap, bd3D ).r;
			#ifdef USE_REVERSED_DEPTH_BUFFER
				depth = 1.0 - depth;
			#endif
			shadow = step( dp, depth );
		}
		return mix( 1.0, shadow, shadowIntensity );
	}
	#endif
	#endif
#endif`,N2=`#if NUM_SPOT_LIGHT_COORDS > 0
	uniform mat4 spotLightMatrix[ NUM_SPOT_LIGHT_COORDS ];
	varying vec4 vSpotLightCoord[ NUM_SPOT_LIGHT_COORDS ];
#endif
#ifdef USE_SHADOWMAP
	#if NUM_SUN_LIGHT_SHADOWS > 0
		varying vec4 vSunShadowWorldPosition;
		varying vec3 vSunShadowWorldNormal;
	#endif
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
#endif`,U2=`#if ( defined( USE_SHADOWMAP ) && ( NUM_DIR_LIGHT_SHADOWS > 0 || NUM_SUN_LIGHT_SHADOWS > 0 || NUM_POINT_LIGHT_SHADOWS > 0 ) ) || ( NUM_SPOT_LIGHT_COORDS > 0 )
	#ifdef HAS_NORMAL
		vec3 shadowWorldNormal = transformNormalByInverseViewMatrix( transformedNormal, viewMatrix );
	#else
		vec3 shadowWorldNormal = vec3( 0.0 );
	#endif
	vec4 shadowWorldPosition;
#endif
#if defined( USE_SHADOWMAP )
	#if NUM_SUN_LIGHT_SHADOWS > 0
		vSunShadowWorldPosition = vec4( worldPosition.xyz, - mvPosition.z );
		vSunShadowWorldNormal = shadowWorldNormal;
	#endif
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
#endif`,F2=`float getShadowMask() {
	float shadow = 1.0;
	#ifdef USE_SHADOWMAP
	#if NUM_SUN_LIGHT_SHADOWS > 0
	SunLightShadow sunLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SUN_LIGHT_SHADOWS; i ++ ) {
		sunLight = sunLightShadows[ i ];
		shadow *= receiveShadow ? getSunShadow( sunShadowMap[ i ], sunLight, UNROLLED_LOOP_INDEX ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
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
	#if NUM_POINT_LIGHT_SHADOWS > 0 && ( defined( SHADOWMAP_TYPE_PCF ) || defined( SHADOWMAP_TYPE_BASIC ) )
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
}`,O2=`#ifdef USE_SKINNING
	mat4 boneMatX = getBoneMatrix( skinIndex.x );
	mat4 boneMatY = getBoneMatrix( skinIndex.y );
	mat4 boneMatZ = getBoneMatrix( skinIndex.z );
	mat4 boneMatW = getBoneMatrix( skinIndex.w );
#endif`,B2=`#ifdef USE_SKINNING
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
#endif`,k2=`#ifdef USE_SKINNING
	vec4 skinVertex = bindMatrix * vec4( transformed, 1.0 );
	vec4 skinned = vec4( 0.0 );
	skinned += boneMatX * skinVertex * skinWeight.x;
	skinned += boneMatY * skinVertex * skinWeight.y;
	skinned += boneMatZ * skinVertex * skinWeight.z;
	skinned += boneMatW * skinVertex * skinWeight.w;
	transformed = ( bindMatrixInverse * skinned ).xyz;
#endif`,z2=`#ifdef USE_SKINNING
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
#endif`,G2=`float specularStrength;
#ifdef USE_SPECULARMAP
	vec4 texelSpecular = texture2D( specularMap, vSpecularMapUv );
	specularStrength = texelSpecular.r;
#else
	specularStrength = 1.0;
#endif`,V2=`#ifdef USE_SPECULARMAP
	uniform sampler2D specularMap;
#endif`,H2=`#if defined( TONE_MAPPING )
	gl_FragColor.rgb = toneMapping( gl_FragColor.rgb );
#endif`,W2=`#ifndef saturate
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
vec3 CustomToneMapping( vec3 color ) { return color; }`,X2=`#ifdef USE_TRANSMISSION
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
	vec3 n = transformNormalByInverseViewMatrix( normal, viewMatrix );
	vec4 transmitted = getIBLVolumeRefraction(
		n, v, material.roughness, material.diffuseContribution, material.specularColorBlended, material.specularF90,
		pos, modelMatrix, viewMatrix, projectionMatrix, material.dispersion, material.ior, material.thickness,
		material.attenuationColor, material.attenuationDistance );
	material.transmissionAlpha = mix( material.transmissionAlpha, transmitted.a, material.transmission );
	totalDiffuse = mix( totalDiffuse, transmitted.rgb, material.transmission );
#endif`,Y2=`#ifdef USE_TRANSMISSION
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
#endif`,$2=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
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
#endif`,q2=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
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
#endif`,K2=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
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
#endif`,Z2=`#if defined( USE_ENVMAP ) || defined( DISTANCE ) || defined ( USE_SHADOWMAP ) || defined ( USE_TRANSMISSION ) || NUM_SPOT_LIGHT_COORDS > 0
	vec4 worldPosition = vec4( transformed, 1.0 );
	#ifdef USE_BATCHING
		worldPosition = batchingMatrix * worldPosition;
	#endif
	#ifdef USE_INSTANCING
		worldPosition = instanceMatrix * worldPosition;
	#endif
	worldPosition = modelMatrix * worldPosition;
#endif`,j2=`varying vec2 vUv;
uniform mat3 uvTransform;
void main() {
	vUv = ( uvTransform * vec3( uv, 1 ) ).xy;
	gl_Position = vec4( position.xy, 1.0, 1.0 );
}`,J2=`uniform sampler2D t2D;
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
}`,Q2=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
	gl_Position.z = gl_Position.w;
}`,tS=`#ifdef ENVMAP_TYPE_CUBE
	uniform samplerCube envMap;
#elif defined( ENVMAP_TYPE_CUBE_UV )
	uniform sampler2D envMap;
#endif
uniform float backgroundBlurriness;
uniform float backgroundIntensity;
uniform mat3 backgroundRotation;
varying vec3 vWorldDirection;
#include <cube_uv_reflection_fragment>
void main() {
	#ifdef ENVMAP_TYPE_CUBE
		vec4 texColor = textureCube( envMap, backgroundRotation * vWorldDirection );
	#elif defined( ENVMAP_TYPE_CUBE_UV )
		vec4 texColor = textureCubeUV( envMap, backgroundRotation * vWorldDirection, backgroundBlurriness );
	#else
		vec4 texColor = vec4( 0.0, 0.0, 0.0, 1.0 );
	#endif
	texColor.rgb *= backgroundIntensity;
	gl_FragColor = texColor;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,eS=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
	gl_Position.z = gl_Position.w;
}`,nS=`uniform samplerCube tCube;
uniform float tFlip;
uniform float opacity;
varying vec3 vWorldDirection;
void main() {
	vec4 texColor = textureCube( tCube, vec3( tFlip * vWorldDirection.x, vWorldDirection.yz ) );
	gl_FragColor = texColor;
	gl_FragColor.a *= opacity;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,iS=`#include <common>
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
}`,sS=`#if DEPTH_PACKING == 3200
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
	#ifdef USE_REVERSED_DEPTH_BUFFER
		float fragCoordZ = vHighPrecisionZW[ 0 ] / vHighPrecisionZW[ 1 ];
	#else
		float fragCoordZ = 0.5 * vHighPrecisionZW[ 0 ] / vHighPrecisionZW[ 1 ] + 0.5;
	#endif
	#if DEPTH_PACKING == 3200
		gl_FragColor = vec4( vec3( 1.0 - fragCoordZ ), opacity );
	#elif DEPTH_PACKING == 3201
		gl_FragColor = packDepthToRGBA( fragCoordZ );
	#elif DEPTH_PACKING == 3202
		gl_FragColor = vec4( packDepthToRGB( fragCoordZ ), 1.0 );
	#elif DEPTH_PACKING == 3203
		gl_FragColor = vec4( packDepthToRG( fragCoordZ ), 0.0, 1.0 );
	#endif
}`,rS=`#define DISTANCE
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
}`,oS=`#define DISTANCE
uniform vec3 referencePosition;
uniform float nearDistance;
uniform float farDistance;
varying vec3 vWorldPosition;
#include <common>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( 1.0 );
	#include <clipping_planes_fragment>
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	float dist = length( vWorldPosition - referencePosition );
	dist = ( dist - nearDistance ) / ( farDistance - nearDistance );
	dist = saturate( dist );
	gl_FragColor = vec4( dist, 0.0, 0.0, 1.0 );
}`,aS=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
}`,cS=`uniform sampler2D tEquirect;
varying vec3 vWorldDirection;
#include <common>
void main() {
	vec3 direction = normalize( vWorldDirection );
	vec2 sampleUV = equirectUv( direction );
	gl_FragColor = texture2D( tEquirect, sampleUV );
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,lS=`uniform float scale;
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
}`,hS=`uniform vec3 diffuse;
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
}`,uS=`#include <common>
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
}`,dS=`uniform vec3 diffuse;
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
}`,fS=`#define LAMBERT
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
}`,pS=`#define LAMBERT
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float opacity;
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
#include <emissivemap_pars_fragment>
#include <cube_uv_reflection_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <envmap_physical_pars_fragment>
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
}`,mS=`#define MATCAP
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
}`,gS=`#define MATCAP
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
}`,_S=`#define NORMAL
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
}`,xS=`#define NORMAL
uniform float opacity;
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	varying vec3 vViewPosition;
#endif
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
	gl_FragColor = vec4( normalize( normal ) * 0.5 + 0.5, diffuseColor.a );
	#ifdef OPAQUE
		gl_FragColor.a = 1.0;
	#endif
}`,yS=`#define PHONG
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
}`,vS=`#define PHONG
uniform vec3 diffuse;
uniform vec3 emissive;
uniform vec3 specular;
uniform float shininess;
uniform float opacity;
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
#include <emissivemap_pars_fragment>
#include <cube_uv_reflection_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <envmap_physical_pars_fragment>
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
}`,SS=`#define STANDARD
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
}`,MS=`#define STANDARD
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
#ifdef USE_RETROREFLECTION
	uniform float retroreflectivity;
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
 
		outgoingLight = outgoingLight + sheenSpecularDirect + sheenSpecularIndirect;
 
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
}`,bS=`#define TOON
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
}`,ES=`#define TOON
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float opacity;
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
}`,AS=`uniform float size;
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
}`,TS=`uniform vec3 diffuse;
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
}`,wS=`#include <common>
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
}`,RS=`uniform vec3 color;
uniform float opacity;
#include <common>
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
	#include <premultiplied_alpha_fragment>
}`,CS=`uniform float rotation;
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
}`,IS=`uniform vec3 diffuse;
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
}`,Yt={alphahash_fragment:jy,alphahash_pars_fragment:Jy,alphamap_fragment:Qy,alphamap_pars_fragment:tv,alphatest_fragment:ev,alphatest_pars_fragment:nv,aomap_fragment:iv,aomap_pars_fragment:sv,batching_pars_vertex:rv,batching_vertex:ov,begin_vertex:av,beginnormal_vertex:cv,bsdfs:lv,iridescence_fragment:hv,bumpmap_pars_fragment:uv,clipping_planes_fragment:dv,clipping_planes_pars_fragment:fv,clipping_planes_pars_vertex:pv,clipping_planes_vertex:mv,color_fragment:gv,color_pars_fragment:_v,color_pars_vertex:xv,color_vertex:yv,common:vv,cube_uv_reflection_fragment:Sv,defaultnormal_vertex:Mv,displacementmap_pars_vertex:bv,displacementmap_vertex:Ev,emissivemap_fragment:Av,emissivemap_pars_fragment:Tv,colorspace_fragment:wv,colorspace_pars_fragment:Rv,envmap_fragment:Cv,envmap_common_pars_fragment:Iv,envmap_pars_fragment:Pv,envmap_pars_vertex:Lv,envmap_physical_pars_fragment:Hv,envmap_vertex:Dv,fog_vertex:Nv,fog_pars_vertex:Uv,fog_fragment:Fv,fog_pars_fragment:Ov,gradientmap_pars_fragment:Bv,lightmap_pars_fragment:kv,lights_lambert_fragment:zv,lights_lambert_pars_fragment:Gv,lights_pars_begin:Vv,lights_toon_fragment:Wv,lights_toon_pars_fragment:Xv,lights_phong_fragment:Yv,lights_phong_pars_fragment:$v,lights_physical_fragment:qv,lights_physical_pars_fragment:Kv,lights_fragment_begin:Zv,lights_fragment_maps:jv,lights_fragment_end:Jv,lightprobes_pars_fragment:Qv,logdepthbuf_fragment:t2,logdepthbuf_pars_fragment:e2,logdepthbuf_pars_vertex:n2,logdepthbuf_vertex:i2,map_fragment:s2,map_pars_fragment:r2,map_particle_fragment:o2,map_particle_pars_fragment:a2,metalnessmap_fragment:c2,metalnessmap_pars_fragment:l2,morphinstance_vertex:h2,morphcolor_vertex:u2,morphnormal_vertex:d2,morphtarget_pars_vertex:f2,morphtarget_vertex:p2,normal_fragment_begin:m2,normal_fragment_maps:g2,normal_pars_fragment:_2,normal_pars_vertex:x2,normal_vertex:y2,normalmap_pars_fragment:v2,clearcoat_normal_fragment_begin:S2,clearcoat_normal_fragment_maps:M2,clearcoat_pars_fragment:b2,iridescence_pars_fragment:E2,opaque_fragment:A2,packing:T2,premultiplied_alpha_fragment:w2,project_vertex:R2,dithering_fragment:C2,dithering_pars_fragment:I2,roughnessmap_fragment:P2,roughnessmap_pars_fragment:L2,shadowmap_pars_fragment:D2,shadowmap_pars_vertex:N2,shadowmap_vertex:U2,shadowmask_pars_fragment:F2,skinbase_vertex:O2,skinning_pars_vertex:B2,skinning_vertex:k2,skinnormal_vertex:z2,specularmap_fragment:G2,specularmap_pars_fragment:V2,tonemapping_fragment:H2,tonemapping_pars_fragment:W2,transmission_fragment:X2,transmission_pars_fragment:Y2,uv_pars_fragment:$2,uv_pars_vertex:q2,uv_vertex:K2,worldpos_vertex:Z2,background_vert:j2,background_frag:J2,backgroundCube_vert:Q2,backgroundCube_frag:tS,cube_vert:eS,cube_frag:nS,depth_vert:iS,depth_frag:sS,distance_vert:rS,distance_frag:oS,equirect_vert:aS,equirect_frag:cS,linedashed_vert:lS,linedashed_frag:hS,meshbasic_vert:uS,meshbasic_frag:dS,meshlambert_vert:fS,meshlambert_frag:pS,meshmatcap_vert:mS,meshmatcap_frag:gS,meshnormal_vert:_S,meshnormal_frag:xS,meshphong_vert:yS,meshphong_frag:vS,meshphysical_vert:SS,meshphysical_frag:MS,meshtoon_vert:bS,meshtoon_frag:ES,points_vert:AS,points_frag:TS,shadow_vert:wS,shadow_frag:RS,sprite_vert:CS,sprite_frag:IS},ut={common:{diffuse:{value:new Ft(16777215)},opacity:{value:1},map:{value:null},mapTransform:{value:new zt},alphaMap:{value:null},alphaMapTransform:{value:new zt},alphaTest:{value:0}},specularmap:{specularMap:{value:null},specularMapTransform:{value:new zt}},envmap:{envMap:{value:null},envMapRotation:{value:new zt},reflectivity:{value:1},ior:{value:1.5},refractionRatio:{value:.98},dfgLUT:{value:null}},aomap:{aoMap:{value:null},aoMapIntensity:{value:1},aoMapTransform:{value:new zt}},lightmap:{lightMap:{value:null},lightMapIntensity:{value:1},lightMapTransform:{value:new zt}},bumpmap:{bumpMap:{value:null},bumpMapTransform:{value:new zt},bumpScale:{value:1}},normalmap:{normalMap:{value:null},normalMapTransform:{value:new zt},normalScale:{value:new kt(1,1)}},displacementmap:{displacementMap:{value:null},displacementMapTransform:{value:new zt},displacementScale:{value:1},displacementBias:{value:0}},emissivemap:{emissiveMap:{value:null},emissiveMapTransform:{value:new zt}},metalnessmap:{metalnessMap:{value:null},metalnessMapTransform:{value:new zt}},roughnessmap:{roughnessMap:{value:null},roughnessMapTransform:{value:new zt}},gradientmap:{gradientMap:{value:null}},fog:{fogDensity:{value:25e-5},fogNear:{value:1},fogFar:{value:2e3},fogColor:{value:new Ft(16777215)}},lights:{ambientLightColor:{value:[]},lightProbe:{value:[]},sunLights:{value:[],properties:{direction:{},color:{}}},sunLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},sunShadowMatrix:{value:[]},sunShadowCascade:{value:[]},directionalLights:{value:[],properties:{direction:{},color:{}}},directionalLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},directionalShadowMatrix:{value:[]},spotLights:{value:[],properties:{color:{},position:{},direction:{},distance:{},coneCos:{},penumbraCos:{},decay:{}}},spotLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},spotLightMap:{value:[]},spotLightMatrix:{value:[]},pointLights:{value:[],properties:{color:{},position:{},decay:{},distance:{}}},pointLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{},shadowCameraNear:{},shadowCameraFar:{}}},pointShadowMatrix:{value:[]},hemisphereLights:{value:[],properties:{direction:{},skyColor:{},groundColor:{}}},rectAreaLights:{value:[],properties:{color:{},position:{},width:{},height:{}}},ltc_1:{value:null},ltc_2:{value:null},probesSH:{value:null},probesMin:{value:new k},probesMax:{value:new k},probesResolution:{value:new k}},points:{diffuse:{value:new Ft(16777215)},opacity:{value:1},size:{value:1},scale:{value:1},map:{value:null},alphaMap:{value:null},alphaMapTransform:{value:new zt},alphaTest:{value:0},uvTransform:{value:new zt}},sprite:{diffuse:{value:new Ft(16777215)},opacity:{value:1},center:{value:new kt(.5,.5)},rotation:{value:0},map:{value:null},mapTransform:{value:new zt},alphaMap:{value:null},alphaMapTransform:{value:new zt},alphaTest:{value:0}}},Di={basic:{uniforms:Sn([ut.common,ut.specularmap,ut.envmap,ut.aomap,ut.lightmap,ut.fog]),vertexShader:Yt.meshbasic_vert,fragmentShader:Yt.meshbasic_frag},lambert:{uniforms:Sn([ut.common,ut.specularmap,ut.envmap,ut.aomap,ut.lightmap,ut.emissivemap,ut.bumpmap,ut.normalmap,ut.displacementmap,ut.fog,ut.lights,{emissive:{value:new Ft(0)},envMapIntensity:{value:1}}]),vertexShader:Yt.meshlambert_vert,fragmentShader:Yt.meshlambert_frag},phong:{uniforms:Sn([ut.common,ut.specularmap,ut.envmap,ut.aomap,ut.lightmap,ut.emissivemap,ut.bumpmap,ut.normalmap,ut.displacementmap,ut.fog,ut.lights,{emissive:{value:new Ft(0)},specular:{value:new Ft(1118481)},shininess:{value:30},envMapIntensity:{value:1}}]),vertexShader:Yt.meshphong_vert,fragmentShader:Yt.meshphong_frag},standard:{uniforms:Sn([ut.common,ut.envmap,ut.aomap,ut.lightmap,ut.emissivemap,ut.bumpmap,ut.normalmap,ut.displacementmap,ut.roughnessmap,ut.metalnessmap,ut.fog,ut.lights,{emissive:{value:new Ft(0)},roughness:{value:1},metalness:{value:0},envMapIntensity:{value:1}}]),vertexShader:Yt.meshphysical_vert,fragmentShader:Yt.meshphysical_frag},toon:{uniforms:Sn([ut.common,ut.aomap,ut.lightmap,ut.emissivemap,ut.bumpmap,ut.normalmap,ut.displacementmap,ut.gradientmap,ut.fog,ut.lights,{emissive:{value:new Ft(0)}}]),vertexShader:Yt.meshtoon_vert,fragmentShader:Yt.meshtoon_frag},matcap:{uniforms:Sn([ut.common,ut.bumpmap,ut.normalmap,ut.displacementmap,ut.fog,{matcap:{value:null}}]),vertexShader:Yt.meshmatcap_vert,fragmentShader:Yt.meshmatcap_frag},points:{uniforms:Sn([ut.points,ut.fog]),vertexShader:Yt.points_vert,fragmentShader:Yt.points_frag},dashed:{uniforms:Sn([ut.common,ut.fog,{scale:{value:1},dashSize:{value:1},totalSize:{value:2}}]),vertexShader:Yt.linedashed_vert,fragmentShader:Yt.linedashed_frag},depth:{uniforms:Sn([ut.common,ut.displacementmap]),vertexShader:Yt.depth_vert,fragmentShader:Yt.depth_frag},normal:{uniforms:Sn([ut.common,ut.bumpmap,ut.normalmap,ut.displacementmap,{opacity:{value:1}}]),vertexShader:Yt.meshnormal_vert,fragmentShader:Yt.meshnormal_frag},sprite:{uniforms:Sn([ut.sprite,ut.fog]),vertexShader:Yt.sprite_vert,fragmentShader:Yt.sprite_frag},background:{uniforms:{uvTransform:{value:new zt},t2D:{value:null},backgroundIntensity:{value:1}},vertexShader:Yt.background_vert,fragmentShader:Yt.background_frag},backgroundCube:{uniforms:{envMap:{value:null},backgroundBlurriness:{value:0},backgroundIntensity:{value:1},backgroundRotation:{value:new zt}},vertexShader:Yt.backgroundCube_vert,fragmentShader:Yt.backgroundCube_frag},cube:{uniforms:{tCube:{value:null},tFlip:{value:-1},opacity:{value:1}},vertexShader:Yt.cube_vert,fragmentShader:Yt.cube_frag},equirect:{uniforms:{tEquirect:{value:null}},vertexShader:Yt.equirect_vert,fragmentShader:Yt.equirect_frag},distance:{uniforms:Sn([ut.common,ut.displacementmap,{referencePosition:{value:new k},nearDistance:{value:1},farDistance:{value:1e3}}]),vertexShader:Yt.distance_vert,fragmentShader:Yt.distance_frag},shadow:{uniforms:Sn([ut.lights,ut.fog,{color:{value:new Ft(0)},opacity:{value:1}}]),vertexShader:Yt.shadow_vert,fragmentShader:Yt.shadow_frag}};Di.physical={uniforms:Sn([Di.standard.uniforms,{clearcoat:{value:0},clearcoatMap:{value:null},clearcoatMapTransform:{value:new zt},clearcoatNormalMap:{value:null},clearcoatNormalMapTransform:{value:new zt},clearcoatNormalScale:{value:new kt(1,1)},clearcoatRoughness:{value:0},clearcoatRoughnessMap:{value:null},clearcoatRoughnessMapTransform:{value:new zt},dispersion:{value:0},retroreflectivity:{value:0},iridescence:{value:0},iridescenceMap:{value:null},iridescenceMapTransform:{value:new zt},iridescenceIOR:{value:1.3},iridescenceThicknessMinimum:{value:100},iridescenceThicknessMaximum:{value:400},iridescenceThicknessMap:{value:null},iridescenceThicknessMapTransform:{value:new zt},sheen:{value:0},sheenColor:{value:new Ft(0)},sheenColorMap:{value:null},sheenColorMapTransform:{value:new zt},sheenRoughness:{value:1},sheenRoughnessMap:{value:null},sheenRoughnessMapTransform:{value:new zt},transmission:{value:0},transmissionMap:{value:null},transmissionMapTransform:{value:new zt},transmissionSamplerSize:{value:new kt},transmissionSamplerMap:{value:null},thickness:{value:0},thicknessMap:{value:null},thicknessMapTransform:{value:new zt},attenuationDistance:{value:0},attenuationColor:{value:new Ft(0)},specularColor:{value:new Ft(1,1,1)},specularColorMap:{value:null},specularColorMapTransform:{value:new zt},specularIntensity:{value:1},specularIntensityMap:{value:null},specularIntensityMapTransform:{value:new zt},anisotropyVector:{value:new kt},anisotropyMap:{value:null},anisotropyMapTransform:{value:new zt}}]),vertexShader:Yt.meshphysical_vert,fragmentShader:Yt.meshphysical_frag};var Gl={r:0,b:0,g:0},PS=new Ne,v0=new zt;v0.set(-1,0,0,0,1,0,0,0,1);function LS(e,t,n,i,s,r){let o=new Ft(0),a=s===!0?0:1,c,l,h=null,d=0,u=null;function f(M){let A=M.isScene===!0?M.background:null;if(A&&A.isTexture){let v=M.backgroundBlurriness>0;A=t.get(A,v)}return A}function g(M){let A=!1,v=f(M);v===null?p(o,a):v&&v.isColor&&(p(v,1),A=!0);let E=e.xr.getEnvironmentBlendMode();E==="additive"?n.buffers.color.setClear(0,0,0,1,r):E==="alpha-blend"&&n.buffers.color.setClear(0,0,0,0,r),(e.autoClear||A)&&(n.buffers.depth.setTest(!0),n.buffers.depth.setMask(!0),n.buffers.color.setMask(!0),e.clear(e.autoClearColor,e.autoClearDepth,e.autoClearStencil))}function _(M,A){let v=f(A);v&&(v.isCubeTexture||v.mapping===ha)?(l===void 0&&(l=new Fe(new eo(1,1,1),new Xn({name:"BackgroundCubeMaterial",uniforms:or(Di.backgroundCube.uniforms),vertexShader:Di.backgroundCube.vertexShader,fragmentShader:Di.backgroundCube.fragmentShader,side:Tn,depthTest:!1,depthWrite:!1,fog:!1,allowOverride:!1})),l.geometry.deleteAttribute("normal"),l.geometry.deleteAttribute("uv"),l.onBeforeRender=function(E,b,w){this.matrixWorld.copyPosition(w.matrixWorld)},Object.defineProperty(l.material,"envMap",{get:function(){return this.uniforms.envMap.value}}),i.update(l)),l.material.uniforms.envMap.value=v,l.material.uniforms.backgroundBlurriness.value=A.backgroundBlurriness,l.material.uniforms.backgroundIntensity.value=A.backgroundIntensity,l.material.uniforms.backgroundRotation.value.setFromMatrix4(PS.makeRotationFromEuler(A.backgroundRotation)).transpose(),v.isCubeTexture&&v.isRenderTargetTexture===!1&&l.material.uniforms.backgroundRotation.value.premultiply(v0),l.material.toneMapped=Qt.getTransfer(v.colorSpace)!==me,(h!==v||d!==v.version||u!==e.toneMapping)&&(l.material.needsUpdate=!0,h=v,d=v.version,u=e.toneMapping),l.layers.enableAll(),M.unshift(l,l.geometry,l.material,0,0,null)):v&&v.isTexture&&(c===void 0&&(c=new Fe(new er(2,2),new Xn({name:"BackgroundMaterial",uniforms:or(Di.background.uniforms),vertexShader:Di.background.vertexShader,fragmentShader:Di.background.fragmentShader,side:Is,depthTest:!1,depthWrite:!1,fog:!1,allowOverride:!1})),c.geometry.deleteAttribute("normal"),Object.defineProperty(c.material,"map",{get:function(){return this.uniforms.t2D.value}}),i.update(c)),c.material.uniforms.t2D.value=v,c.material.uniforms.backgroundIntensity.value=A.backgroundIntensity,c.material.toneMapped=Qt.getTransfer(v.colorSpace)!==me,v.matrixAutoUpdate===!0&&v.updateMatrix(),c.material.uniforms.uvTransform.value.copy(v.matrix),(h!==v||d!==v.version||u!==e.toneMapping)&&(c.material.needsUpdate=!0,h=v,d=v.version,u=e.toneMapping),c.layers.enableAll(),M.unshift(c,c.geometry,c.material,0,0,null))}function p(M,A){M.getRGB(Gl,hd(e)),n.buffers.color.setClear(Gl.r,Gl.g,Gl.b,A,r)}function m(){l!==void 0&&(l.geometry.dispose(),l.material.dispose(),l=void 0),c!==void 0&&(c.geometry.dispose(),c.material.dispose(),c=void 0)}return{getClearColor:function(){return o},setClearColor:function(M,A=1){o.set(M),a=A,p(o,a)},getClearAlpha:function(){return a},setClearAlpha:function(M){a=M,p(o,a)},render:g,addToRenderList:_,dispose:m}}function DS(e,t){let n=e.getParameter(e.MAX_VERTEX_ATTRIBS),i={},s=u(null),r=s,o=!1;function a(P,U,O,I,F){let W=!1,$=d(P,I,O,U);r!==$&&(r=$,l(r.object)),W=f(P,I,O,F),W&&g(P,I,O,F),F!==null&&t.update(F,e.ELEMENT_ARRAY_BUFFER),(W||o)&&(o=!1,v(P,U,O,I),F!==null&&e.bindBuffer(e.ELEMENT_ARRAY_BUFFER,t.get(F).buffer))}function c(){return e.createVertexArray()}function l(P){return e.bindVertexArray(P)}function h(P){return e.deleteVertexArray(P)}function d(P,U,O,I){let F=I.wireframe===!0,W=i[U.id];W===void 0&&(W={},i[U.id]=W);let $=P.isInstancedMesh===!0?P.id:0,tt=W[$];tt===void 0&&(tt={},W[$]=tt);let X=tt[O.id];X===void 0&&(X={},tt[O.id]=X);let j=X[F];return j===void 0&&(j=u(c()),X[F]=j),j}function u(P){let U=[],O=[],I=[];for(let F=0;F<n;F++)U[F]=0,O[F]=0,I[F]=0;return{geometry:null,program:null,wireframe:!1,newAttributes:U,enabledAttributes:O,attributeDivisors:I,object:P,attributes:{},index:null}}function f(P,U,O,I){let F=r.attributes,W=U.attributes,$=0,tt=O.getAttributes();for(let X in tt)if(tt[X].location>=0){let Y=F[X],Mt=W[X];if(Mt===void 0&&(X==="instanceMatrix"&&P.instanceMatrix&&(Mt=P.instanceMatrix),X==="instanceColor"&&P.instanceColor&&(Mt=P.instanceColor)),Y===void 0||Y.attribute!==Mt||Mt&&Y.data!==Mt.data)return!0;$++}return r.attributesNum!==$||r.index!==I}function g(P,U,O,I){let F={},W=U.attributes,$=0,tt=O.getAttributes();for(let X in tt)if(tt[X].location>=0){let Y=W[X];Y===void 0&&(X==="instanceMatrix"&&P.instanceMatrix&&(Y=P.instanceMatrix),X==="instanceColor"&&P.instanceColor&&(Y=P.instanceColor));let Mt={};Mt.attribute=Y,Y&&Y.data&&(Mt.data=Y.data),F[X]=Mt,$++}r.attributes=F,r.attributesNum=$,r.index=I}function _(){let P=r.newAttributes;for(let U=0,O=P.length;U<O;U++)P[U]=0}function p(P){m(P,0)}function m(P,U){let O=r.newAttributes,I=r.enabledAttributes,F=r.attributeDivisors;O[P]=1,I[P]===0&&(e.enableVertexAttribArray(P),I[P]=1),F[P]!==U&&(e.vertexAttribDivisor(P,U),F[P]=U)}function M(){let P=r.newAttributes,U=r.enabledAttributes;for(let O=0,I=U.length;O<I;O++)U[O]!==P[O]&&(e.disableVertexAttribArray(O),U[O]=0)}function A(P,U,O,I,F,W,$){$===!0?e.vertexAttribIPointer(P,U,O,F,W):e.vertexAttribPointer(P,U,O,I,F,W)}function v(P,U,O,I){_();let F=I.attributes,W=O.getAttributes(),$=U.defaultAttributeValues;for(let tt in W){let X=W[tt];if(X.location>=0){let j=F[tt];if(j===void 0&&(tt==="instanceMatrix"&&P.instanceMatrix&&(j=P.instanceMatrix),tt==="instanceColor"&&P.instanceColor&&(j=P.instanceColor)),j!==void 0){let Y=j.normalized,Mt=j.itemSize,St=t.get(j);if(St===void 0)continue;let he=St.buffer,Kt=St.type,ue=St.bytesPerElement,K=Kt===e.INT||Kt===e.UNSIGNED_INT||j.gpuType===nl;if(j.isInterleavedBufferAttribute){let et=j.data,yt=et.stride,Gt=j.offset;if(et.isInstancedInterleavedBuffer){for(let _t=0;_t<X.locationSize;_t++)m(X.location+_t,et.meshPerAttribute);P.isInstancedMesh!==!0&&I._maxInstanceCount===void 0&&(I._maxInstanceCount=et.meshPerAttribute*et.count)}else for(let _t=0;_t<X.locationSize;_t++)p(X.location+_t);e.bindBuffer(e.ARRAY_BUFFER,he);for(let _t=0;_t<X.locationSize;_t++)A(X.location+_t,Mt/X.locationSize,Kt,Y,yt*ue,(Gt+Mt/X.locationSize*_t)*ue,K)}else{if(j.isInstancedBufferAttribute){for(let et=0;et<X.locationSize;et++)m(X.location+et,j.meshPerAttribute);P.isInstancedMesh!==!0&&I._maxInstanceCount===void 0&&(I._maxInstanceCount=j.meshPerAttribute*j.count)}else for(let et=0;et<X.locationSize;et++)p(X.location+et);e.bindBuffer(e.ARRAY_BUFFER,he);for(let et=0;et<X.locationSize;et++)A(X.location+et,Mt/X.locationSize,Kt,Y,Mt*ue,Mt/X.locationSize*et*ue,K)}}else if($!==void 0){let Y=$[tt];if(Y!==void 0)switch(Y.length){case 2:e.vertexAttrib2fv(X.location,Y);break;case 3:e.vertexAttrib3fv(X.location,Y);break;case 4:e.vertexAttrib4fv(X.location,Y);break;default:e.vertexAttrib1fv(X.location,Y)}}}}M()}function E(){T();for(let P in i){let U=i[P];for(let O in U){let I=U[O];for(let F in I){let W=I[F];for(let $ in W)h(W[$].object),delete W[$];delete I[F]}}delete i[P]}}function b(P){if(i[P.id]===void 0)return;let U=i[P.id];for(let O in U){let I=U[O];for(let F in I){let W=I[F];for(let $ in W)h(W[$].object),delete W[$];delete I[F]}}delete i[P.id]}function w(P){for(let U in i){let O=i[U];for(let I in O){let F=O[I];if(F[P.id]===void 0)continue;let W=F[P.id];for(let $ in W)h(W[$].object),delete W[$];delete F[P.id]}}}function y(P){for(let U in i){let O=i[U],I=P.isInstancedMesh===!0?P.id:0,F=O[I];if(F!==void 0){for(let W in F){let $=F[W];for(let tt in $)h($[tt].object),delete $[tt];delete F[W]}delete O[I],Object.keys(O).length===0&&delete i[U]}}}function T(){C(),o=!0,r!==s&&(r=s,l(r.object))}function C(){s.geometry=null,s.program=null,s.wireframe=!1}return{setup:a,reset:T,resetDefaultState:C,dispose:E,releaseStatesOfGeometry:b,releaseStatesOfObject:y,releaseStatesOfProgram:w,initAttributes:_,enableAttribute:p,disableUnusedAttributes:M}}function NS(e,t,n){let i;function s(c){i=c}function r(c,l){e.drawArrays(i,c,l),n.update(l,i,1)}function o(c,l,h){h!==0&&(e.drawArraysInstanced(i,c,l,h),n.update(l,i,h))}function a(c,l,h){if(h===0)return;t.get("WEBGL_multi_draw").multiDrawArraysWEBGL(i,c,0,l,0,h);let u=0;for(let f=0;f<h;f++)u+=l[f];n.update(u,i,1)}this.setMode=s,this.render=r,this.renderInstances=o,this.renderMultiDraw=a}function US(e,t,n,i){let s;function r(){if(s!==void 0)return s;if(t.has("EXT_texture_filter_anisotropic")===!0){let w=t.get("EXT_texture_filter_anisotropic");s=e.getParameter(w.MAX_TEXTURE_MAX_ANISOTROPY_EXT)}else s=0;return s}function o(w){return!(w!==ii&&i.convert(w)!==e.getParameter(e.IMPLEMENTATION_COLOR_READ_FORMAT))}function a(w){let y=w===vi&&(t.has("EXT_color_buffer_half_float")||t.has("EXT_color_buffer_float"));return!(w!==Pn&&w!==yi&&!y&&i.convert(w)!==e.getParameter(e.IMPLEMENTATION_COLOR_READ_TYPE))}function c(w){if(w==="highp"){if(e.getShaderPrecisionFormat(e.VERTEX_SHADER,e.HIGH_FLOAT).precision>0&&e.getShaderPrecisionFormat(e.FRAGMENT_SHADER,e.HIGH_FLOAT).precision>0)return"highp";w="mediump"}return w==="mediump"&&e.getShaderPrecisionFormat(e.VERTEX_SHADER,e.MEDIUM_FLOAT).precision>0&&e.getShaderPrecisionFormat(e.FRAGMENT_SHADER,e.MEDIUM_FLOAT).precision>0?"mediump":"lowp"}let l=n.precision!==void 0?n.precision:"highp",h=c(l);h!==l&&(Ot("WebGLRenderer:",l,"not supported, using",h,"instead."),l=h);let d=n.logarithmicDepthBuffer===!0,u=n.reversedDepthBuffer===!0&&t.has("EXT_clip_control");n.reversedDepthBuffer===!0&&u===!1&&Ot("WebGLRenderer: Unable to use reversed depth buffer due to missing EXT_clip_control extension. Fallback to default depth buffer.");let f=e.getParameter(e.MAX_TEXTURE_IMAGE_UNITS),g=e.getParameter(e.MAX_VERTEX_TEXTURE_IMAGE_UNITS),_=e.getParameter(e.MAX_TEXTURE_SIZE),p=e.getParameter(e.MAX_CUBE_MAP_TEXTURE_SIZE),m=e.getParameter(e.MAX_VERTEX_ATTRIBS),M=e.getParameter(e.MAX_VERTEX_UNIFORM_VECTORS),A=e.getParameter(e.MAX_VARYING_VECTORS),v=e.getParameter(e.MAX_FRAGMENT_UNIFORM_VECTORS),E=e.getParameter(e.MAX_SAMPLES),b=e.getParameter(e.SAMPLES);return{isWebGL2:!0,getMaxAnisotropy:r,getMaxPrecision:c,textureFormatReadable:o,textureTypeReadable:a,precision:l,logarithmicDepthBuffer:d,reversedDepthBuffer:u,maxTextures:f,maxVertexTextures:g,maxTextureSize:_,maxCubemapSize:p,maxAttributes:m,maxVertexUniforms:M,maxVaryings:A,maxFragmentUniforms:v,maxSamples:E,samples:b}}function FS(e){let t=this,n=null,i=0,s=!1,r=!1,o=new Vn,a=new zt,c={value:null,needsUpdate:!1};this.uniform=c,this.numPlanes=0,this.numIntersection=0,this.init=function(d,u){let f=d.length!==0||u||i!==0||s;return s=u,i=d.length,f},this.beginShadows=function(){r=!0,h(null)},this.endShadows=function(){r=!1},this.setGlobalState=function(d,u){n=h(d,u,0)},this.setState=function(d,u,f){let g=d.clippingPlanes,_=d.clipIntersection,p=d.clipShadows,m=e.get(d);if(!s||g===null||g.length===0||r&&!p)r?h(null):l();else{let M=r?0:i,A=M*4,v=m.clippingState||null;c.value=v,v=h(g,u,A,f);for(let E=0;E!==A;++E)v[E]=n[E];m.clippingState=v,this.numIntersection=_?this.numPlanes:0,this.numPlanes+=M}};function l(){c.value!==n&&(c.value=n,c.needsUpdate=i>0),t.numPlanes=i,t.numIntersection=0}function h(d,u,f,g){let _=d!==null?d.length:0,p=null;if(_!==0){if(p=c.value,g!==!0||p===null){let m=f+_*4,M=u.matrixWorldInverse;a.getNormalMatrix(M),(p===null||p.length<m)&&(p=new Float32Array(m));for(let A=0,v=f;A!==_;++A,v+=4)o.copy(d[A]).applyMatrix4(M,a),o.normal.toArray(p,v),p[v+3]=o.constant}c.value=p,c.needsUpdate=!0}return t.numPlanes=_,t.numIntersection=0,p}}var ho=4,OS=6,BS=20,kS=256,xa=new no,Jm=new Ft,yd=null,vd=0,Sd=0,Md=!1,zS=new k,ar=new k,Hl=class{constructor(t){this._renderer=t,this._pingPongRenderTarget=null,this._lodMax=0,this._cubeSize=0,this._sizeLods=[],this._lodMeshes=[],this._backgroundBox=null,this._cubemapMaterial=null,this._equirectMaterial=null,this._blurMaterial=null,this._ggxMaterial=null}fromScene(t,n=0,i=.1,s=100,r={}){let{size:o=256,position:a=zS}=r;yd=this._renderer.getRenderTarget(),vd=this._renderer.getActiveCubeFace(),Sd=this._renderer.getActiveMipmapLevel(),Md=this._renderer.xr.enabled,this._renderer.xr.enabled=!1,this._setSize(o);let c=this._allocateTargets();return c.depthBuffer=!0,this._sceneToCubeUV(t,i,s,c,a),n>0&&this._blur(c,0,0,n),this._applyPMREM(c),this._cleanup(c),c}fromEquirectangular(t,n=null){return this._fromTexture(t,n)}fromCubemap(t,n=null){return this._fromTexture(t,n)}compileCubemapShader(){this._cubemapMaterial===null&&(this._cubemapMaterial=e0(),this._compileMaterial(this._cubemapMaterial))}compileEquirectangularShader(){this._equirectMaterial===null&&(this._equirectMaterial=t0(),this._compileMaterial(this._equirectMaterial))}dispose(){this._dispose(),this._cubemapMaterial!==null&&this._cubemapMaterial.dispose(),this._equirectMaterial!==null&&this._equirectMaterial.dispose(),this._backgroundBox!==null&&(this._backgroundBox.geometry.dispose(),this._backgroundBox.material.dispose())}_setSize(t){this._lodMax=Math.floor(Math.log2(t)),this._cubeSize=Math.pow(2,this._lodMax)}_dispose(){this._blurMaterial!==null&&this._blurMaterial.dispose(),this._ggxMaterial!==null&&this._ggxMaterial.dispose(),this._pingPongRenderTarget!==null&&this._pingPongRenderTarget.dispose();for(let t=0;t<this._lodMeshes.length;t++)this._lodMeshes[t].geometry.dispose()}_cleanup(t){this._renderer.setRenderTarget(yd,vd,Sd),this._renderer.xr.enabled=Md,t.scissorTest=!1,lo(t,0,0,t.width,t.height)}_fromTexture(t,n){t.mapping===Ps||t.mapping===rr?this._setSize(t.image.length===0?16:t.image[0].width||t.image[0].image.width):this._setSize(t.image.width/4),yd=this._renderer.getRenderTarget(),vd=this._renderer.getActiveCubeFace(),Sd=this._renderer.getActiveMipmapLevel(),Md=this._renderer.xr.enabled,this._renderer.xr.enabled=!1;let i=n||this._allocateTargets();return this._textureToCubeUV(t,i),this._applyPMREM(i),this._cleanup(i),i}_allocateTargets(){let t=3*Math.max(this._cubeSize,112),n=4*this._cubeSize,i={magFilter:un,minFilter:un,generateMipmaps:!1,type:vi,format:ii,colorSpace:$o,depthBuffer:!1},s=Qm(t,n,i);if(this._pingPongRenderTarget===null||this._pingPongRenderTarget.width!==t||this._pingPongRenderTarget.height!==n){this._pingPongRenderTarget!==null&&this._dispose(),this._pingPongRenderTarget=Qm(t,n,i);let{_lodMax:r}=this;({lodMeshes:this._lodMeshes,sizeLods:this._sizeLods}=GS(r)),this._blurMaterial=HS(r,t,n),this._ggxMaterial=VS(r,t,n)}return s}_compileMaterial(t){let n=new Fe(new Ke,t);this._renderer.compile(n,xa)}_sceneToCubeUV(t,n,i,s,r){let c=new yn(90,1,n,i),l=[1,-1,1,1,1,1],h=[1,1,1,-1,-1,-1],d=this._renderer,u=d.autoClear,f=d.toneMapping;d.getClearColor(Jm),d.toneMapping=_i,d.autoClear=!1,d.state.buffers.depth.getReversed()&&(d.setRenderTarget(s),d.clearDepth(),d.setRenderTarget(null)),this._backgroundBox===null&&(this._backgroundBox=new Fe(new eo,new Qs({name:"PMREM.Background",side:Tn,depthWrite:!1,depthTest:!1})));let _=this._backgroundBox,p=_.material,m=!1,M=t.background;M?M.isColor&&(p.color.copy(M),t.background=null,m=!0):(p.color.copy(Jm),m=!0);for(let A=0;A<6;A++){let v=A%3;v===0?(c.up.set(0,l[A],0),c.position.set(r.x,r.y,r.z),c.lookAt(r.x+h[A],r.y,r.z)):v===1?(c.up.set(0,0,l[A]),c.position.set(r.x,r.y,r.z),c.lookAt(r.x,r.y+h[A],r.z)):(c.up.set(0,l[A],0),c.position.set(r.x,r.y,r.z),c.lookAt(r.x,r.y,r.z+h[A]));let E=this._cubeSize;lo(s,v*E,A>2?E:0,E,E),d.setRenderTarget(s),m&&d.render(_,c),d.render(t,c)}d.toneMapping=f,d.autoClear=u,t.background=M}_textureToCubeUV(t,n){let i=this._renderer,s=t.mapping===Ps||t.mapping===rr;s?(this._cubemapMaterial===null&&(this._cubemapMaterial=e0()),this._cubemapMaterial.uniforms.flipEnvMap.value=t.isRenderTargetTexture===!1?-1:1):this._equirectMaterial===null&&(this._equirectMaterial=t0());let r=s?this._cubemapMaterial:this._equirectMaterial,o=this._lodMeshes[0];o.material=r;let a=r.uniforms;a.envMap.value=t;let c=this._cubeSize;lo(n,0,0,3*c,2*c),i.setRenderTarget(n),i.render(o,xa)}_applyPMREM(t){let n=this._renderer,i=n.autoClear;n.autoClear=!1;let s=this._lodMeshes.length;for(let r=1;r<s;r++)this._applyGGXFilter(t,r-1,r);n.autoClear=i}_applyGGXFilter(t,n,i){let s=this._renderer,r=this._pingPongRenderTarget,o=this._ggxMaterial,a=this._lodMeshes[i];a.material=o;let c=o.uniforms,l=i/(this._lodMeshes.length-1),h=n/(this._lodMeshes.length-1),d=Math.sqrt(l*l-h*h),u=l*1.25,f=d*u,{_lodMax:g}=this,_=this._sizeLods[i],p=3*_*(i>g-ho?i-g+ho:0),m=4*(this._cubeSize-_);c.envMap.value=t.texture,c.roughness.value=f,c.mipInt.value=g-n,lo(r,p,m,3*_,2*_),s.setRenderTarget(r),s.render(a,xa),c.envMap.value=r.texture,c.roughness.value=0,c.mipInt.value=g-i,lo(t,p,m,3*_,2*_),s.setRenderTarget(t),s.render(a,xa)}_blur(t,n,i,s){let r=this._pingPongRenderTarget,o=Math.min(s,Math.PI)/Math.SQRT2;this._blurPass(t,r,n,i,o),this._blurPass(r,t,i,i,o)}_blurPass(t,n,i,s,r){let o=this._renderer,a=this._blurMaterial,c=this._lodMeshes[s];c.material=a;let l=a.uniforms;l.envMap.value=t.texture,l.sigma.value=r,l.mipInt.value=this._lodMax-i;let h=this._sizeLods[s],d=3*h*(s>this._lodMax-ho?s-this._lodMax+ho:0),u=4*(this._cubeSize-h);lo(n,d,u,3*h,2*h),o.setRenderTarget(n),o.render(c,xa)}};function GS(e){let t=[],n=[],i=e,s=e-ho+1+OS;for(let r=0;r<s;r++){let o=Math.pow(2,i);t.push(o);let a=1/(o-2),c=-a,l=1+a,h=[c,c,l,c,l,l,c,c,l,l,c,l],d=6,u=6,f=3,g=new Float32Array(f*u*d),_=new Float32Array(f*u*d);for(let m=0;m<d;m++){let M=m%3*2/3-1,A=m>2?0:-1,v=[M,A,0,M+2/3,A,0,M+2/3,A+1,0,M,A,0,M+2/3,A+1,0,M,A+1,0];g.set(v,f*u*m);for(let E=0;E<u;E++){let b=h[E*2]*2-1,w=h[E*2+1]*2-1;m===0?ar.set(1,w,b):m===1?ar.set(-b,1,-w):m===2?ar.set(-b,w,1):m===3?ar.set(-1,w,-b):m===4?ar.set(-b,-1,w):ar.set(b,w,-1),ar.toArray(_,(m*u+E)*f)}}let p=new Ke;p.setAttribute("position",new Ue(g,f)),p.setAttribute("outputDirection",new Ue(_,f)),n.push(new Fe(p,null)),i>ho&&i--}return{lodMeshes:n,sizeLods:t}}function Qm(e,t,n){let i=new In(e,t,n);return i.texture.mapping=ha,i.texture.name="PMREM.cubeUv",i.scissorTest=!0,i}function lo(e,t,n,i,s){e.viewport.set(t,n,i,s),e.scissor.set(t,n,i,s)}function VS(e,t,n){return new Xn({name:"PMREMGGXConvolution",defines:{GGX_SAMPLES:kS,CUBEUV_TEXEL_WIDTH:1/t,CUBEUV_TEXEL_HEIGHT:1/n,CUBEUV_MAX_MIP:`${e}.0`},uniforms:{envMap:{value:null},roughness:{value:0},mipInt:{value:0}},vertexShader:Yl(),fragmentShader:`

			precision highp float;
			precision highp int;

			varying vec3 vOutputDirection;

			uniform sampler2D envMap;
			uniform float roughness;
			uniform float mipInt;

			#define ENVMAP_TYPE_CUBE_UV
			#include <cube_uv_reflection_fragment>

			#define PI 3.14159265359

			// Van der Corput radical inverse
			float radicalInverse_VdC(uint bits) {
				bits = (bits << 16u) | (bits >> 16u);
				bits = ((bits & 0x55555555u) << 1u) | ((bits & 0xAAAAAAAAu) >> 1u);
				bits = ((bits & 0x33333333u) << 2u) | ((bits & 0xCCCCCCCCu) >> 2u);
				bits = ((bits & 0x0F0F0F0Fu) << 4u) | ((bits & 0xF0F0F0F0u) >> 4u);
				bits = ((bits & 0x00FF00FFu) << 8u) | ((bits & 0xFF00FF00u) >> 8u);
				return float(bits) * 2.3283064365386963e-10; // / 0x100000000
			}

			// Hammersley sequence
			vec2 hammersley(uint i, uint N) {
				return vec2(float(i) / float(N), radicalInverse_VdC(i));
			}

			// GGX VNDF importance sampling (Eric Heitz 2018)
			// "Sampling the GGX Distribution of Visible Normals"
			// https://jcgt.org/published/0007/04/01/
			vec3 importanceSampleGGX_VNDF(vec2 Xi, vec3 V, float roughness) {
				float alpha = roughness * roughness;

				// Section 4.1: Orthonormal basis
				vec3 T1 = vec3(1.0, 0.0, 0.0);
				vec3 T2 = cross(V, T1);

				// Section 4.2: Parameterization of projected area
				float r = sqrt(Xi.x);
				float phi = 2.0 * PI * Xi.y;
				float t1 = r * cos(phi);
				float t2 = r * sin(phi);
				float s = 0.5 * (1.0 + V.z);
				t2 = (1.0 - s) * sqrt(1.0 - t1 * t1) + s * t2;

				// Section 4.3: Reprojection onto hemisphere
				vec3 Nh = t1 * T1 + t2 * T2 + sqrt(max(0.0, 1.0 - t1 * t1 - t2 * t2)) * V;

				// Section 3.4: Transform back to ellipsoid configuration
				return normalize(vec3(alpha * Nh.x, alpha * Nh.y, max(0.0, Nh.z)));
			}

			void main() {
				vec3 N = normalize(vOutputDirection);
				vec3 V = N; // Assume view direction equals normal for pre-filtering

				vec3 prefilteredColor = vec3(0.0);
				float totalWeight = 0.0;

				// For very low roughness, just sample the environment directly
				if (roughness < 0.001) {
					gl_FragColor = vec4(bilinearCubeUV(envMap, N, mipInt), 1.0);
					return;
				}

				// Tangent space basis for VNDF sampling
				vec3 up = abs(N.z) < 0.999 ? vec3(0.0, 0.0, 1.0) : vec3(1.0, 0.0, 0.0);
				vec3 tangent = normalize(cross(up, N));
				vec3 bitangent = cross(N, tangent);

				for(uint i = 0u; i < uint(GGX_SAMPLES); i++) {
					vec2 Xi = hammersley(i, uint(GGX_SAMPLES));

					// For PMREM, V = N, so in tangent space V is always (0, 0, 1)
					vec3 H_tangent = importanceSampleGGX_VNDF(Xi, vec3(0.0, 0.0, 1.0), roughness);

					// Transform H back to world space
					vec3 H = normalize(tangent * H_tangent.x + bitangent * H_tangent.y + N * H_tangent.z);
					vec3 L = normalize(2.0 * dot(V, H) * H - V);

					float NdotL = max(dot(N, L), 0.0);

					if(NdotL > 0.0) {
						// Sample environment at fixed mip level
						// VNDF importance sampling handles the distribution filtering
						vec3 sampleColor = bilinearCubeUV(envMap, L, mipInt);

						// Weight by NdotL for the split-sum approximation
						// VNDF PDF naturally accounts for the visible microfacet distribution
						prefilteredColor += sampleColor * NdotL;
						totalWeight += NdotL;
					}
				}

				if (totalWeight > 0.0) {
					prefilteredColor = prefilteredColor / totalWeight;
				}

				gl_FragColor = vec4(prefilteredColor, 1.0);
			}
		`,blending:Ii,depthTest:!1,depthWrite:!1})}function HS(e,t,n){return new Xn({name:"SphericalGaussianBlur",defines:{SAMPLES:BS,CUBEUV_TEXEL_WIDTH:1/t,CUBEUV_TEXEL_HEIGHT:1/n,CUBEUV_MAX_MIP:`${e}.0`},uniforms:{envMap:{value:null},sigma:{value:0},mipInt:{value:0}},vertexShader:Yl(),fragmentShader:`

			precision highp float;
			precision highp int;

			varying vec3 vOutputDirection;

			uniform sampler2D envMap;
			uniform float sigma;
			uniform float mipInt;

			#define ENVMAP_TYPE_CUBE_UV
			#include <cube_uv_reflection_fragment>

			#define PI 3.14159265359
			#define GOLDEN_ANGLE 2.39996322973

			void main() {

				if ( sigma == 0.0 ) {

					gl_FragColor = vec4( bilinearCubeUV( envMap, vOutputDirection, mipInt ), 1.0 );
					return;

				}

				vec3 outputDirection = normalize( vOutputDirection );

				vec3 up = abs( outputDirection.z ) < 0.999 ? vec3( 0.0, 0.0, 1.0 ) : vec3( 1.0, 0.0, 0.0 );
				vec3 tangent = normalize( cross( up, outputDirection ) );
				vec3 bitangent = cross( outputDirection, tangent );

				// Truncate the kernel at three standard deviations or at the antipode.
				float thetaMax = min( 3.0 * sigma, PI );
				float truncation = 1.0 - exp( - 0.5 * thetaMax * thetaMax / ( sigma * sigma ) );

				vec3 accumColor = vec3( 0.0 );
				float accumWeight = 0.0;

				for ( int i = 0; i < SAMPLES; i ++ ) {

					// Stratified inverse-CDF sampling of the Gaussian, placed on a golden-angle spiral.
					float stratum = ( float( i ) + 0.5 ) / float( SAMPLES );
					float theta = sigma * sqrt( - 2.0 * log( 1.0 - stratum * truncation ) );
					float phi = float( i ) * GOLDEN_ANGLE;

					vec3 offset = cos( phi ) * tangent + sin( phi ) * bitangent;
					vec3 sampleDirection = cos( theta ) * outputDirection + sin( theta ) * offset;

					// Correct the planar sample density to solid angle.
					float weight = sin( theta ) / theta;

					accumColor += weight * bilinearCubeUV( envMap, sampleDirection, mipInt );
					accumWeight += weight;

				}

				gl_FragColor = vec4( accumColor / accumWeight, 1.0 );

			}
		`,blending:Ii,depthTest:!1,depthWrite:!1})}function t0(){return new Xn({name:"EquirectangularToCubeUV",uniforms:{envMap:{value:null}},vertexShader:Yl(),fragmentShader:`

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
		`,blending:Ii,depthTest:!1,depthWrite:!1})}function e0(){return new Xn({name:"CubemapToCubeUV",uniforms:{envMap:{value:null},flipEnvMap:{value:-1}},vertexShader:Yl(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			uniform float flipEnvMap;

			varying vec3 vOutputDirection;

			uniform samplerCube envMap;

			void main() {

				gl_FragColor = textureCube( envMap, vec3( flipEnvMap * vOutputDirection.x, vOutputDirection.yz ) );

			}
		`,blending:Ii,depthTest:!1,depthWrite:!1})}function Yl(){return`

		precision mediump float;
		precision mediump int;

		attribute vec3 outputDirection;

		varying vec3 vOutputDirection;

		void main() {

			vOutputDirection = outputDirection;
			gl_Position = vec4( position, 1.0 );

		}
	`}var Wl=class extends In{constructor(t=1,n={}){super(t,t,n),this.isWebGLCubeRenderTarget=!0;let i={width:t,height:t,depth:1},s=[i,i,i,i,i,i];this.texture=new ea(s),this._setTextureOptions(n),this.texture.isRenderTargetTexture=!0}fromEquirectangularTexture(t,n){this.texture.type=n.type,this.texture.colorSpace=n.colorSpace,this.texture.generateMipmaps=n.generateMipmaps,this.texture.minFilter=n.minFilter,this.texture.magFilter=n.magFilter;let i={uniforms:{tEquirect:{value:null}},vertexShader:`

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
			`},s=new eo(5,5,5),r=new Xn({name:"CubemapFromEquirect",uniforms:or(i.uniforms),vertexShader:i.vertexShader,fragmentShader:i.fragmentShader,side:Tn,blending:Ii});r.uniforms.tEquirect.value=n;let o=new Fe(s,r),a=n.minFilter;return n.minFilter===Pi&&(n.minFilter=un),new Zc(1,10,this).update(t,o),n.minFilter=a,o.geometry.dispose(),o.material.dispose(),this}clear(t,n=!0,i=!0,s=!0){let r=t.getRenderTarget();for(let o=0;o<6;o++)t.setRenderTarget(this,o),t.clear(n,i,s);t.setRenderTarget(r)}};function WS(e){let t=new WeakMap,n=new WeakMap,i=null;function s(u,f=!1){return u==null?null:f?o(u):r(u)}function r(u){if(u&&u.isTexture){let f=u.mapping;if(f===Qc||f===tl)if(t.has(u)){let g=t.get(u).texture;return a(g,u.mapping)}else{let g=u.image;if(g&&g.height>0){let _=new Wl(g.height);return _.fromEquirectangularTexture(e,u),t.set(u,_),u.addEventListener("dispose",l),a(_.texture,u.mapping)}else return null}}return u}function o(u){if(u&&u.isTexture){let f=u.mapping,g=f===Qc||f===tl,_=f===Ps||f===rr;if(g||_){let p=n.get(u),m=p!==void 0?p.texture.pmremVersion:0;if(u.isRenderTargetTexture&&u.pmremVersion!==m)return i===null&&(i=new Hl(e)),p=g?i.fromEquirectangular(u,p):i.fromCubemap(u,p),p.texture.pmremVersion=u.pmremVersion,n.set(u,p),p.texture;if(p!==void 0)return p.texture;{let M=u.image;return g&&M&&M.height>0||_&&M&&c(M)?(i===null&&(i=new Hl(e)),p=g?i.fromEquirectangular(u):i.fromCubemap(u),p.texture.pmremVersion=u.pmremVersion,n.set(u,p),u.addEventListener("dispose",h),p.texture):null}}}return u}function a(u,f){return f===Qc?u.mapping=Ps:f===tl&&(u.mapping=rr),u}function c(u){let f=0,g=6;for(let _=0;_<g;_++)u[_]!==void 0&&f++;return f===g}function l(u){let f=u.target;f.removeEventListener("dispose",l);let g=t.get(f);g!==void 0&&(t.delete(f),g.dispose())}function h(u){let f=u.target;f.removeEventListener("dispose",h);let g=n.get(f);g!==void 0&&(n.delete(f),g.dispose())}function d(){t=new WeakMap,n=new WeakMap,i!==null&&(i.dispose(),i=null)}return{get:s,dispose:d}}function XS(e){let t={};function n(i){if(t[i]!==void 0)return t[i];let s=e.getExtension(i);return t[i]=s,s}return{has:function(i){return n(i)!==null},init:function(){n("EXT_color_buffer_float"),n("WEBGL_clip_cull_distance"),n("OES_texture_float_linear"),n("EXT_color_buffer_half_float"),n("WEBGL_multisampled_render_to_texture"),n("WEBGL_render_shared_exponent")},get:function(i){let s=n(i);return s===null&&Js("WebGLRenderer: "+i+" extension not supported."),s}}}function YS(e,t,n,i){let s={},r=new WeakMap;function o(d){let u=d.target;u.index!==null&&t.remove(u.index);for(let g in u.attributes)t.remove(u.attributes[g]);u.removeEventListener("dispose",o),delete s[u.id];let f=r.get(u);f&&(t.remove(f),r.delete(u)),i.releaseStatesOfGeometry(u),u.isInstancedBufferGeometry===!0&&delete u._maxInstanceCount,n.memory.geometries--}function a(d,u){return s[u.id]===!0||(u.addEventListener("dispose",o),s[u.id]=!0,n.memory.geometries++),u}function c(d){let u=d.attributes;for(let f in u)t.update(u[f],e.ARRAY_BUFFER)}function l(d){let u=[],f=d.index,g=d.attributes.position,_=0;if(g===void 0)return;if(f!==null){let M=f.array;_=f.version;for(let A=0,v=M.length;A<v;A+=3){let E=M[A+0],b=M[A+1],w=M[A+2];u.push(E,b,b,w,w,E)}}else{let M=g.array;_=g.version;for(let A=0,v=M.length/3-1;A<v;A+=3){let E=A+0,b=A+1,w=A+2;u.push(E,b,b,w,w,E)}}let p=new(g.count>=65535?ta:Qo)(u,1);p.version=_;let m=r.get(d);m&&t.remove(m),r.set(d,p)}function h(d){let u=r.get(d);if(u){let f=d.index;f!==null&&u.version<f.version&&l(d)}else l(d);return r.get(d)}return{get:a,update:c,getWireframeAttribute:h}}function $S(e,t,n){let i;function s(d){i=d}let r,o;function a(d){r=d.type,o=d.bytesPerElement}function c(d,u){e.drawElements(i,u,r,d*o),n.update(u,i,1)}function l(d,u,f){f!==0&&(e.drawElementsInstanced(i,u,r,d*o,f),n.update(u,i,f))}function h(d,u,f){if(f===0)return;t.get("WEBGL_multi_draw").multiDrawElementsWEBGL(i,u,0,r,d,0,f);let _=0;for(let p=0;p<f;p++)_+=u[p];n.update(_,i,1)}this.setMode=s,this.setIndex=a,this.render=c,this.renderInstances=l,this.renderMultiDraw=h}function qS(e){let t={geometries:0,textures:0},n={frame:0,calls:0,triangles:0,points:0,lines:0};function i(r,o,a){switch(n.calls++,o){case e.TRIANGLES:n.triangles+=a*(r/3);break;case e.LINES:n.lines+=a*(r/2);break;case e.LINE_STRIP:n.lines+=a*(r-1);break;case e.LINE_LOOP:n.lines+=a*r;break;case e.POINTS:n.points+=a*r;break;default:Bt("WebGLInfo: Unknown draw mode:",o);break}}function s(){n.calls=0,n.triangles=0,n.points=0,n.lines=0}return{memory:t,render:n,programs:null,autoReset:!0,reset:s,update:i}}function KS(e,t,n){let i=new WeakMap,s=new Pe;function r(o,a,c){let l=o.morphTargetInfluences,h=a.morphAttributes.position||a.morphAttributes.normal||a.morphAttributes.color,d=h!==void 0?h.length:0,u=i.get(a);if(u===void 0||u.count!==d){let T=function(){w.dispose(),i.delete(a),a.removeEventListener("dispose",T)};u!==void 0&&u.texture.dispose();let f=a.morphAttributes.position!==void 0,g=a.morphAttributes.normal!==void 0,_=a.morphAttributes.color!==void 0,p=a.morphAttributes.position||[],m=a.morphAttributes.normal||[],M=a.morphAttributes.color||[],A=0;f===!0&&(A=1),g===!0&&(A=2),_===!0&&(A=3);let v=a.attributes.position.count*A,E=1;v>t.maxTextureSize&&(E=Math.ceil(v/t.maxTextureSize),v=t.maxTextureSize);let b=new Float32Array(v*E*4*d),w=new Zo(b,v,E,d);w.type=yi,w.needsUpdate=!0;let y=A*4;for(let C=0;C<d;C++){let P=p[C],U=m[C],O=M[C],I=v*E*4*C;for(let F=0;F<P.count;F++){let W=F*y;f===!0&&(s.fromBufferAttribute(P,F),b[I+W+0]=s.x,b[I+W+1]=s.y,b[I+W+2]=s.z,b[I+W+3]=0),g===!0&&(s.fromBufferAttribute(U,F),b[I+W+4]=s.x,b[I+W+5]=s.y,b[I+W+6]=s.z,b[I+W+7]=0),_===!0&&(s.fromBufferAttribute(O,F),b[I+W+8]=s.x,b[I+W+9]=s.y,b[I+W+10]=s.z,b[I+W+11]=O.itemSize===4?s.w:1)}}u={count:d,texture:w,size:new kt(v,E)},i.set(a,u),a.addEventListener("dispose",T)}if(o.isInstancedMesh===!0&&o.morphTexture!==null)c.getUniforms().setValue(e,"morphTexture",o.morphTexture,n);else{let f=0;for(let _=0;_<l.length;_++)f+=l[_];let g=a.morphTargetsRelative?1:1-f;c.getUniforms().setValue(e,"morphTargetBaseInfluence",g),c.getUniforms().setValue(e,"morphTargetInfluences",l)}c.getUniforms().setValue(e,"morphTargetsTexture",u.texture,n),c.getUniforms().setValue(e,"morphTargetsTextureSize",u.size)}return{update:r}}function ZS(e,t,n,i,s){let r=new WeakMap;function o(l){let h=s.render.frame,d=l.geometry,u=t.get(l,d);if(r.get(u)!==h&&(t.update(u),r.set(u,h)),l.isInstancedMesh&&(l.hasEventListener("dispose",c)===!1&&l.addEventListener("dispose",c),r.get(l)!==h&&(n.update(l.instanceMatrix,e.ARRAY_BUFFER),l.instanceColor!==null&&n.update(l.instanceColor,e.ARRAY_BUFFER),r.set(l,h))),l.isSkinnedMesh){let f=l.skeleton;r.get(f)!==h&&(f.update(),r.set(f,h))}return u}function a(){r=new WeakMap}function c(l){let h=l.target;h.removeEventListener("dispose",c),i.releaseStatesOfObject(h),n.remove(h.instanceMatrix),h.instanceColor!==null&&n.remove(h.instanceColor)}return{update:o,dispose:a}}var jS={[$u]:"LINEAR_TONE_MAPPING",[qu]:"REINHARD_TONE_MAPPING",[Ku]:"CINEON_TONE_MAPPING",[la]:"ACES_FILMIC_TONE_MAPPING",[ju]:"AGX_TONE_MAPPING",[Ju]:"NEUTRAL_TONE_MAPPING",[Zu]:"CUSTOM_TONE_MAPPING"};function JS(e,t,n,i,s,r){let o=new In(t,n,{type:e,depthBuffer:s,stencilBuffer:r,samples:i?4:0,storeMultisampledDepthBuffer:!1,storeMultisampledStencilBuffer:!1,resolveDepthBuffer:!1,resolveStencilBuffer:!1}),a=null,c=null,l=new Ke;l.setAttribute("position",new Ie([-1,3,0,-1,-1,0,3,-1,0],3)),l.setAttribute("uv",new Ie([0,2,0,0,2,0],2));let h=new Uc({uniforms:{tDiffuse:{value:null}},vertexShader:`
			precision highp float;

			uniform mat4 modelViewMatrix;
			uniform mat4 projectionMatrix;

			attribute vec3 position;
			attribute vec2 uv;

			varying vec2 vUv;

			void main() {
				vUv = uv;
				gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
			}`,fragmentShader:`
			precision highp float;

			uniform sampler2D tDiffuse;

			varying vec2 vUv;

			#include <tonemapping_pars_fragment>
			#include <colorspace_pars_fragment>

			void main() {
				gl_FragColor = texture2D( tDiffuse, vUv );

				#ifdef LINEAR_TONE_MAPPING
					gl_FragColor.rgb = LinearToneMapping( gl_FragColor.rgb );
				#elif defined( REINHARD_TONE_MAPPING )
					gl_FragColor.rgb = ReinhardToneMapping( gl_FragColor.rgb );
				#elif defined( CINEON_TONE_MAPPING )
					gl_FragColor.rgb = CineonToneMapping( gl_FragColor.rgb );
				#elif defined( ACES_FILMIC_TONE_MAPPING )
					gl_FragColor.rgb = ACESFilmicToneMapping( gl_FragColor.rgb );
				#elif defined( AGX_TONE_MAPPING )
					gl_FragColor.rgb = AgXToneMapping( gl_FragColor.rgb );
				#elif defined( NEUTRAL_TONE_MAPPING )
					gl_FragColor.rgb = NeutralToneMapping( gl_FragColor.rgb );
				#elif defined( CUSTOM_TONE_MAPPING )
					gl_FragColor.rgb = CustomToneMapping( gl_FragColor.rgb );
				#endif

				#ifdef SRGB_TRANSFER
					gl_FragColor = sRGBTransferOETF( gl_FragColor );
				#endif
			}`,depthTest:!1,depthWrite:!1}),d=new Fe(l,h),u=new no(-1,1,1,-1,0,1),f=null,g=null,_=!1,p,m=null,M=[],A=!1;this.setSize=function(v,E){o.setSize(v,E),a!==null&&a.setSize(v,E),c!==null&&c.setSize(v,E);for(let b=0;b<M.length;b++){let w=M[b];w.setSize&&w.setSize(v,E)}},this.setEffects=function(v){M=v,A=M.length>0&&M[0].isRenderPass===!0;let E=o.width,b=o.height;M.length>0&&a===null&&(a=new In(E,b,{type:vi,depthBuffer:!1,stencilBuffer:!1}),c=new In(E,b,{type:vi,depthBuffer:!1,stencilBuffer:!1}));for(let w=0;w<M.length;w++){let y=M[w];y.setSize&&y.setSize(E,b)}},this.begin=function(v,E){if(_||v.toneMapping===_i&&M.length===0)return!1;if(m=E,E!==null){let b=E.width,w=E.height;(o.width!==b||o.height!==w)&&this.setSize(b,w)}return A===!1&&v.setRenderTarget(o),p=v.toneMapping,v.toneMapping=_i,!0},this.hasRenderPass=function(){return A},this.end=function(v,E){v.toneMapping=p,_=!0;let b=o,w=a;for(let y=0;y<M.length;y++){let T=M[y];T.enabled!==!1&&(T.render(v,w,b,E),T.needsSwap!==!1&&(b=w,w=w===a?c:a))}if(f!==v.outputColorSpace||g!==v.toneMapping){f=v.outputColorSpace,g=v.toneMapping,h.defines={},Qt.getTransfer(f)===me&&(h.defines.SRGB_TRANSFER="");let y=jS[g];y&&(h.defines[y]=""),h.needsUpdate=!0}h.uniforms.tDiffuse.value=b.texture,v.setRenderTarget(m),v.render(d,u),m=null,_=!1},this.isCompositing=function(){return _},this.dispose=function(){o.dispose(),a!==null&&a.dispose(),c!==null&&c.dispose(),l.dispose(),h.dispose()}}var S0=new An,Ad=new Es(1,1),M0=new Zo,b0=new Lc,E0=new ea,n0=[],i0=[],s0=new Float32Array(16),r0=new Float32Array(9),o0=new Float32Array(4);function fo(e,t,n){let i=e[0];if(i<=0||i>0)return e;let s=t*n,r=n0[s];if(r===void 0&&(r=new Float32Array(s),n0[s]=r),t!==0){i.toArray(r,0);for(let o=1,a=0;o!==t;++o)a+=n,e[o].toArray(r,a)}return r}function tn(e,t){if(e.length!==t.length)return!1;for(let n=0,i=e.length;n<i;n++)if(e[n]!==t[n])return!1;return!0}function en(e,t){for(let n=0,i=t.length;n<i;n++)e[n]=t[n]}function $l(e,t){let n=i0[t];n===void 0&&(n=new Int32Array(t),i0[t]=n);for(let i=0;i!==t;++i)n[i]=e.allocateTextureUnit();return n}function QS(e,t){let n=this.cache;n[0]!==t&&(e.uniform1f(this.addr,t),n[0]=t)}function tM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y)&&(e.uniform2f(this.addr,t.x,t.y),n[0]=t.x,n[1]=t.y);else{if(tn(n,t))return;e.uniform2fv(this.addr,t),en(n,t)}}function eM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y||n[2]!==t.z)&&(e.uniform3f(this.addr,t.x,t.y,t.z),n[0]=t.x,n[1]=t.y,n[2]=t.z);else if(t.r!==void 0)(n[0]!==t.r||n[1]!==t.g||n[2]!==t.b)&&(e.uniform3f(this.addr,t.r,t.g,t.b),n[0]=t.r,n[1]=t.g,n[2]=t.b);else{if(tn(n,t))return;e.uniform3fv(this.addr,t),en(n,t)}}function nM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y||n[2]!==t.z||n[3]!==t.w)&&(e.uniform4f(this.addr,t.x,t.y,t.z,t.w),n[0]=t.x,n[1]=t.y,n[2]=t.z,n[3]=t.w);else{if(tn(n,t))return;e.uniform4fv(this.addr,t),en(n,t)}}function iM(e,t){let n=this.cache,i=t.elements;if(i===void 0){if(tn(n,t))return;e.uniformMatrix2fv(this.addr,!1,t),en(n,t)}else{if(tn(n,i))return;o0.set(i),e.uniformMatrix2fv(this.addr,!1,o0),en(n,i)}}function sM(e,t){let n=this.cache,i=t.elements;if(i===void 0){if(tn(n,t))return;e.uniformMatrix3fv(this.addr,!1,t),en(n,t)}else{if(tn(n,i))return;r0.set(i),e.uniformMatrix3fv(this.addr,!1,r0),en(n,i)}}function rM(e,t){let n=this.cache,i=t.elements;if(i===void 0){if(tn(n,t))return;e.uniformMatrix4fv(this.addr,!1,t),en(n,t)}else{if(tn(n,i))return;s0.set(i),e.uniformMatrix4fv(this.addr,!1,s0),en(n,i)}}function oM(e,t){let n=this.cache;n[0]!==t&&(e.uniform1i(this.addr,t),n[0]=t)}function aM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y)&&(e.uniform2i(this.addr,t.x,t.y),n[0]=t.x,n[1]=t.y);else{if(tn(n,t))return;e.uniform2iv(this.addr,t),en(n,t)}}function cM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y||n[2]!==t.z)&&(e.uniform3i(this.addr,t.x,t.y,t.z),n[0]=t.x,n[1]=t.y,n[2]=t.z);else{if(tn(n,t))return;e.uniform3iv(this.addr,t),en(n,t)}}function lM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y||n[2]!==t.z||n[3]!==t.w)&&(e.uniform4i(this.addr,t.x,t.y,t.z,t.w),n[0]=t.x,n[1]=t.y,n[2]=t.z,n[3]=t.w);else{if(tn(n,t))return;e.uniform4iv(this.addr,t),en(n,t)}}function hM(e,t){let n=this.cache;n[0]!==t&&(e.uniform1ui(this.addr,t),n[0]=t)}function uM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y)&&(e.uniform2ui(this.addr,t.x,t.y),n[0]=t.x,n[1]=t.y);else{if(tn(n,t))return;e.uniform2uiv(this.addr,t),en(n,t)}}function dM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y||n[2]!==t.z)&&(e.uniform3ui(this.addr,t.x,t.y,t.z),n[0]=t.x,n[1]=t.y,n[2]=t.z);else{if(tn(n,t))return;e.uniform3uiv(this.addr,t),en(n,t)}}function fM(e,t){let n=this.cache;if(t.x!==void 0)(n[0]!==t.x||n[1]!==t.y||n[2]!==t.z||n[3]!==t.w)&&(e.uniform4ui(this.addr,t.x,t.y,t.z,t.w),n[0]=t.x,n[1]=t.y,n[2]=t.z,n[3]=t.w);else{if(tn(n,t))return;e.uniform4uiv(this.addr,t),en(n,t)}}function pM(e,t,n){let i=this.cache,s=n.allocateTextureUnit();i[0]!==s&&(e.uniform1i(this.addr,s),i[0]=s);let r;this.type===e.SAMPLER_2D_SHADOW?(Ad.compareFunction=n.isReversedDepthBuffer()?zl:kl,r=Ad):r=S0,n.setTexture2D(t||r,s)}function mM(e,t,n){let i=this.cache,s=n.allocateTextureUnit();i[0]!==s&&(e.uniform1i(this.addr,s),i[0]=s),n.setTexture3D(t||b0,s)}function gM(e,t,n){let i=this.cache,s=n.allocateTextureUnit();i[0]!==s&&(e.uniform1i(this.addr,s),i[0]=s),n.setTextureCube(t||E0,s)}function _M(e,t,n){let i=this.cache,s=n.allocateTextureUnit();i[0]!==s&&(e.uniform1i(this.addr,s),i[0]=s),n.setTexture2DArray(t||M0,s)}function xM(e){switch(e){case 5126:return QS;case 35664:return tM;case 35665:return eM;case 35666:return nM;case 35674:return iM;case 35675:return sM;case 35676:return rM;case 5124:case 35670:return oM;case 35667:case 35671:return aM;case 35668:case 35672:return cM;case 35669:case 35673:return lM;case 5125:return hM;case 36294:return uM;case 36295:return dM;case 36296:return fM;case 35678:case 36198:case 36298:case 36306:case 35682:return pM;case 35679:case 36299:case 36307:return mM;case 35680:case 36300:case 36308:case 36293:return gM;case 36289:case 36303:case 36311:case 36292:return _M}}function yM(e,t){e.uniform1fv(this.addr,t)}function vM(e,t){let n=fo(t,this.size,2);e.uniform2fv(this.addr,n)}function SM(e,t){let n=fo(t,this.size,3);e.uniform3fv(this.addr,n)}function MM(e,t){let n=fo(t,this.size,4);e.uniform4fv(this.addr,n)}function bM(e,t){let n=fo(t,this.size,4);e.uniformMatrix2fv(this.addr,!1,n)}function EM(e,t){let n=fo(t,this.size,9);e.uniformMatrix3fv(this.addr,!1,n)}function AM(e,t){let n=fo(t,this.size,16);e.uniformMatrix4fv(this.addr,!1,n)}function TM(e,t){e.uniform1iv(this.addr,t)}function wM(e,t){e.uniform2iv(this.addr,t)}function RM(e,t){e.uniform3iv(this.addr,t)}function CM(e,t){e.uniform4iv(this.addr,t)}function IM(e,t){e.uniform1uiv(this.addr,t)}function PM(e,t){e.uniform2uiv(this.addr,t)}function LM(e,t){e.uniform3uiv(this.addr,t)}function DM(e,t){e.uniform4uiv(this.addr,t)}function NM(e,t,n){let i=this.cache,s=t.length,r=$l(n,s);tn(i,r)||(e.uniform1iv(this.addr,r),en(i,r));let o;this.type===e.SAMPLER_2D_SHADOW?o=Ad:o=S0;for(let a=0;a!==s;++a)n.setTexture2D(t[a]||o,r[a])}function UM(e,t,n){let i=this.cache,s=t.length,r=$l(n,s);tn(i,r)||(e.uniform1iv(this.addr,r),en(i,r));for(let o=0;o!==s;++o)n.setTexture3D(t[o]||b0,r[o])}function FM(e,t,n){let i=this.cache,s=t.length,r=$l(n,s);tn(i,r)||(e.uniform1iv(this.addr,r),en(i,r));for(let o=0;o!==s;++o)n.setTextureCube(t[o]||E0,r[o])}function OM(e,t,n){let i=this.cache,s=t.length,r=$l(n,s);tn(i,r)||(e.uniform1iv(this.addr,r),en(i,r));for(let o=0;o!==s;++o)n.setTexture2DArray(t[o]||M0,r[o])}function BM(e){switch(e){case 5126:return yM;case 35664:return vM;case 35665:return SM;case 35666:return MM;case 35674:return bM;case 35675:return EM;case 35676:return AM;case 5124:case 35670:return TM;case 35667:case 35671:return wM;case 35668:case 35672:return RM;case 35669:case 35673:return CM;case 5125:return IM;case 36294:return PM;case 36295:return LM;case 36296:return DM;case 35678:case 36198:case 36298:case 36306:case 35682:return NM;case 35679:case 36299:case 36307:return UM;case 35680:case 36300:case 36308:case 36293:return FM;case 36289:case 36303:case 36311:case 36292:return OM}}var Td=class{constructor(t,n,i){this.id=t,this.addr=i,this.cache=[],this.type=n.type,this.setValue=xM(n.type)}},wd=class{constructor(t,n,i){this.id=t,this.addr=i,this.cache=[],this.type=n.type,this.size=n.size,this.setValue=BM(n.type)}},Rd=class{constructor(t){this.id=t,this.seq=[],this.map={}}setValue(t,n,i){let s=this.seq;for(let r=0,o=s.length;r!==o;++r){let a=s[r];a.setValue(t,n[a.id],i)}}},bd=/(\w+)(\])?(\[|\.)?/g;function a0(e,t){e.seq.push(t),e.map[t.id]=t}function kM(e,t,n){let i=e.name,s=i.length;for(bd.lastIndex=0;;){let r=bd.exec(i),o=bd.lastIndex,a=r[1],c=r[2]==="]",l=r[3];if(c&&(a=a|0),l===void 0||l==="["&&o+2===s){a0(n,l===void 0?new Td(a,e,t):new wd(a,e,t));break}else{let d=n.map[a];d===void 0&&(d=new Rd(a),a0(n,d)),n=d}}}var uo=class{constructor(t,n){this.seq=[],this.map={};let i=t.getProgramParameter(n,t.ACTIVE_UNIFORMS);for(let o=0;o<i;++o){let a=t.getActiveUniform(n,o),c=t.getUniformLocation(n,a.name);kM(a,c,this)}let s=[],r=[];for(let o of this.seq)o.type===t.SAMPLER_2D_SHADOW||o.type===t.SAMPLER_CUBE_SHADOW||o.type===t.SAMPLER_2D_ARRAY_SHADOW?s.push(o):r.push(o);s.length>0&&(this.seq=s.concat(r))}setValue(t,n,i,s){let r=this.map[n];r!==void 0&&r.setValue(t,i,s)}setOptional(t,n,i){let s=n[i];s!==void 0&&this.setValue(t,i,s)}static upload(t,n,i,s){for(let r=0,o=n.length;r!==o;++r){let a=n[r],c=i[a.id];c.needsUpdate!==!1&&a.setValue(t,c.value,s)}}static seqWithValue(t,n){let i=[];for(let s=0,r=t.length;s!==r;++s){let o=t[s];o.id in n&&i.push(o)}return i}};function c0(e,t,n){let i=e.createShader(t);return e.shaderSource(i,n),e.compileShader(i),i}var zM=37297,GM=0;function VM(e,t){let n=e.split(`
`),i=[],s=Math.max(t-6,0),r=Math.min(t+6,n.length);for(let o=s;o<r;o++){let a=o+1;i.push(`${a===t?">":" "} ${a}: ${n[o]}`)}return i.join(`
`)}var l0=new zt;function HM(e){Qt._getMatrix(l0,Qt.workingColorSpace,e);let t=`mat3( ${l0.elements.map(n=>n.toFixed(4))} )`;switch(Qt.getTransfer(e)){case qo:return[t,"LinearTransferOETF"];case me:return[t,"sRGBTransferOETF"];default:return Ot("WebGLProgram: Unsupported color space: ",e),[t,"LinearTransferOETF"]}}function h0(e,t,n){let i=e.getShaderParameter(t,e.COMPILE_STATUS),r=(e.getShaderInfoLog(t)||"").trim();if(i&&r==="")return"";let o=/ERROR: 0:(\d+)/.exec(r);if(o){let a=parseInt(o[1]);return n.toUpperCase()+`

`+r+`

`+VM(e.getShaderSource(t),a)}else return r}function WM(e,t){let n=HM(t);return[`vec4 ${e}( vec4 value ) {`,`	return ${n[1]}( vec4( value.rgb * ${n[0]}, value.a ) );`,"}"].join(`
`)}var XM={[$u]:"Linear",[qu]:"Reinhard",[Ku]:"Cineon",[la]:"ACESFilmic",[ju]:"AgX",[Ju]:"Neutral",[Zu]:"Custom"};function YM(e,t){let n=XM[t];return n===void 0?(Ot("WebGLProgram: Unsupported toneMapping:",t),"vec3 "+e+"( vec3 color ) { return LinearToneMapping( color ); }"):"vec3 "+e+"( vec3 color ) { return "+n+"ToneMapping( color ); }"}var Vl=new k;function $M(){Qt.getLuminanceCoefficients(Vl);let e=Vl.x.toFixed(4),t=Vl.y.toFixed(4),n=Vl.z.toFixed(4);return["float luminance( const in vec3 rgb ) {",`	const vec3 weights = vec3( ${e}, ${t}, ${n} );`,"	return dot( weights, rgb );","}"].join(`
`)}function qM(e){return[e.extensionClipCullDistance?"#extension GL_ANGLE_clip_cull_distance : require":"",e.extensionMultiDraw?"#extension GL_ANGLE_multi_draw : require":""].filter(va).join(`
`)}function KM(e){let t=[];for(let n in e){let i=e[n];i!==!1&&t.push("#define "+n+" "+i)}return t.join(`
`)}function ZM(e,t){let n={},i=e.getProgramParameter(t,e.ACTIVE_ATTRIBUTES);for(let s=0;s<i;s++){let r=e.getActiveAttrib(t,s),o=r.name,a=1;r.type===e.FLOAT_MAT2&&(a=2),r.type===e.FLOAT_MAT3&&(a=3),r.type===e.FLOAT_MAT4&&(a=4),n[o]={type:r.type,location:e.getAttribLocation(t,o),locationSize:a}}return n}function va(e){return e!==""}function u0(e,t){let n=t.numSpotLightShadows+t.numSpotLightMaps-t.numSpotLightShadowsWithMaps;return e.replace(/NUM_SUN_LIGHTS/g,t.numSunLights).replace(/NUM_DIR_LIGHTS/g,t.numDirLights).replace(/NUM_SPOT_LIGHTS/g,t.numSpotLights).replace(/NUM_SPOT_LIGHT_MAPS/g,t.numSpotLightMaps).replace(/NUM_SPOT_LIGHT_COORDS/g,n).replace(/NUM_RECT_AREA_LIGHTS/g,t.numRectAreaLights).replace(/NUM_POINT_LIGHTS/g,t.numPointLights).replace(/NUM_HEMI_LIGHTS/g,t.numHemiLights).replace(/NUM_SUN_LIGHT_SHADOWS/g,t.numSunLightShadows).replace(/NUM_DIR_LIGHT_SHADOWS/g,t.numDirLightShadows).replace(/NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS/g,t.numSpotLightShadowsWithMaps).replace(/NUM_SPOT_LIGHT_SHADOWS/g,t.numSpotLightShadows).replace(/NUM_POINT_LIGHT_SHADOWS/g,t.numPointLightShadows)}function d0(e,t){return e.replace(/NUM_CLIPPING_PLANES/g,t.numClippingPlanes).replace(/UNION_CLIPPING_PLANES/g,t.numClippingPlanes-t.numClipIntersection)}var jM=/^[ \t]*#include +<([\w\d./]+)>/gm;function Cd(e){return e.replace(jM,QM)}var JM=new Map;function QM(e,t){let n=Yt[t];if(n===void 0){let i=JM.get(t);if(i!==void 0)n=Yt[i],Ot('WebGLRenderer: Shader chunk "%s" has been deprecated. Use "%s" instead.',t,i);else throw new Error("THREE.WebGLProgram: Can not resolve #include <"+t+">")}return Cd(n)}var tb=/#pragma unroll_loop_start\s+for\s*\(\s*int\s+i\s*=\s*(\d+)\s*;\s*i\s*<\s*(\d+)\s*;\s*i\s*\+\+\s*\)\s*{([\s\S]+?)}\s+#pragma unroll_loop_end/g;function f0(e){return e.replace(tb,eb)}function eb(e,t,n,i){let s="";for(let r=parseInt(t);r<parseInt(n);r++)s+=i.replace(/\[\s*i\s*\]/g,"[ "+r+" ]").replace(/UNROLLED_LOOP_INDEX/g,r);return s}function p0(e){let t=`precision ${e.precision} float;
	precision ${e.precision} int;
	precision ${e.precision} sampler2D;
	precision ${e.precision} samplerCube;
	precision ${e.precision} sampler3D;
	precision ${e.precision} sampler2DArray;
	precision ${e.precision} sampler2DShadow;
	precision ${e.precision} samplerCubeShadow;
	precision ${e.precision} sampler2DArrayShadow;
	precision ${e.precision} isampler2D;
	precision ${e.precision} isampler3D;
	precision ${e.precision} isamplerCube;
	precision ${e.precision} isampler2DArray;
	precision ${e.precision} usampler2D;
	precision ${e.precision} usampler3D;
	precision ${e.precision} usamplerCube;
	precision ${e.precision} usampler2DArray;
	`;return e.precision==="highp"?t+=`
#define HIGH_PRECISION`:e.precision==="mediump"?t+=`
#define MEDIUM_PRECISION`:e.precision==="lowp"&&(t+=`
#define LOW_PRECISION`),t}var nb={[ca]:"SHADOWMAP_TYPE_PCF",[so]:"SHADOWMAP_TYPE_VSM"};function ib(e){return nb[e.shadowMapType]||"SHADOWMAP_TYPE_BASIC"}var sb={[Ps]:"ENVMAP_TYPE_CUBE",[rr]:"ENVMAP_TYPE_CUBE",[ha]:"ENVMAP_TYPE_CUBE_UV"};function rb(e){return e.envMap===!1?"ENVMAP_TYPE_CUBE":sb[e.envMapMode]||"ENVMAP_TYPE_CUBE"}var ob={[rr]:"ENVMAP_MODE_REFRACTION"};function ab(e){return e.envMap===!1?"ENVMAP_MODE_REFLECTION":ob[e.envMapMode]||"ENVMAP_MODE_REFLECTION"}var cb={[Yu]:"ENVMAP_BLENDING_MULTIPLY",[Pm]:"ENVMAP_BLENDING_MIX",[Lm]:"ENVMAP_BLENDING_ADD"};function lb(e){return e.envMap===!1?"ENVMAP_BLENDING_NONE":cb[e.combine]||"ENVMAP_BLENDING_NONE"}function hb(e){let t=e.envMapCubeUVHeight;if(t===null)return null;let n=Math.log2(t)-2,i=1/t;return{texelWidth:1/(3*Math.max(Math.pow(2,n),112)),texelHeight:i,maxMip:n}}function ub(e,t,n,i){let s=e.getContext(),r=n.defines,o=n.vertexShader,a=n.fragmentShader,c=ib(n),l=rb(n),h=ab(n),d=lb(n),u=hb(n),f=qM(n),g=KM(r),_=s.createProgram(),p,m,M=n.glslVersion?"#version "+n.glslVersion+`
`:"";n.isRawShaderMaterial?(p=["#define SHADER_TYPE "+n.shaderType,"#define SHADER_NAME "+n.shaderName,g].filter(va).join(`
`),p.length>0&&(p+=`
`),m=["#define SHADER_TYPE "+n.shaderType,"#define SHADER_NAME "+n.shaderName,g].filter(va).join(`
`),m.length>0&&(m+=`
`)):(p=[p0(n),"#define SHADER_TYPE "+n.shaderType,"#define SHADER_NAME "+n.shaderName,g,n.extensionClipCullDistance?"#define USE_CLIP_DISTANCE":"",n.batching?"#define USE_BATCHING":"",n.batchingColor?"#define USE_BATCHING_COLOR":"",n.instancing?"#define USE_INSTANCING":"",n.instancingColor?"#define USE_INSTANCING_COLOR":"",n.instancingMorph?"#define USE_INSTANCING_MORPH":"",n.useFog&&n.fog?"#define USE_FOG":"",n.useFog&&n.fogExp2?"#define FOG_EXP2":"",n.map?"#define USE_MAP":"",n.envMap?"#define USE_ENVMAP":"",n.envMap?"#define "+h:"",n.lightMap?"#define USE_LIGHTMAP":"",n.aoMap?"#define USE_AOMAP":"",n.bumpMap?"#define USE_BUMPMAP":"",n.normalMap?"#define USE_NORMALMAP":"",n.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",n.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",n.displacementMap?"#define USE_DISPLACEMENTMAP":"",n.emissiveMap?"#define USE_EMISSIVEMAP":"",n.anisotropy?"#define USE_ANISOTROPY":"",n.anisotropyMap?"#define USE_ANISOTROPYMAP":"",n.clearcoatMap?"#define USE_CLEARCOATMAP":"",n.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",n.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",n.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",n.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",n.specularMap?"#define USE_SPECULARMAP":"",n.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",n.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",n.roughnessMap?"#define USE_ROUGHNESSMAP":"",n.metalnessMap?"#define USE_METALNESSMAP":"",n.alphaMap?"#define USE_ALPHAMAP":"",n.alphaHash?"#define USE_ALPHAHASH":"",n.transmission?"#define USE_TRANSMISSION":"",n.transmissionMap?"#define USE_TRANSMISSIONMAP":"",n.thicknessMap?"#define USE_THICKNESSMAP":"",n.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",n.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",n.mapUv?"#define MAP_UV "+n.mapUv:"",n.alphaMapUv?"#define ALPHAMAP_UV "+n.alphaMapUv:"",n.lightMapUv?"#define LIGHTMAP_UV "+n.lightMapUv:"",n.aoMapUv?"#define AOMAP_UV "+n.aoMapUv:"",n.emissiveMapUv?"#define EMISSIVEMAP_UV "+n.emissiveMapUv:"",n.bumpMapUv?"#define BUMPMAP_UV "+n.bumpMapUv:"",n.normalMapUv?"#define NORMALMAP_UV "+n.normalMapUv:"",n.displacementMapUv?"#define DISPLACEMENTMAP_UV "+n.displacementMapUv:"",n.metalnessMapUv?"#define METALNESSMAP_UV "+n.metalnessMapUv:"",n.roughnessMapUv?"#define ROUGHNESSMAP_UV "+n.roughnessMapUv:"",n.anisotropyMapUv?"#define ANISOTROPYMAP_UV "+n.anisotropyMapUv:"",n.clearcoatMapUv?"#define CLEARCOATMAP_UV "+n.clearcoatMapUv:"",n.clearcoatNormalMapUv?"#define CLEARCOAT_NORMALMAP_UV "+n.clearcoatNormalMapUv:"",n.clearcoatRoughnessMapUv?"#define CLEARCOAT_ROUGHNESSMAP_UV "+n.clearcoatRoughnessMapUv:"",n.iridescenceMapUv?"#define IRIDESCENCEMAP_UV "+n.iridescenceMapUv:"",n.iridescenceThicknessMapUv?"#define IRIDESCENCE_THICKNESSMAP_UV "+n.iridescenceThicknessMapUv:"",n.sheenColorMapUv?"#define SHEEN_COLORMAP_UV "+n.sheenColorMapUv:"",n.sheenRoughnessMapUv?"#define SHEEN_ROUGHNESSMAP_UV "+n.sheenRoughnessMapUv:"",n.specularMapUv?"#define SPECULARMAP_UV "+n.specularMapUv:"",n.specularColorMapUv?"#define SPECULAR_COLORMAP_UV "+n.specularColorMapUv:"",n.specularIntensityMapUv?"#define SPECULAR_INTENSITYMAP_UV "+n.specularIntensityMapUv:"",n.transmissionMapUv?"#define TRANSMISSIONMAP_UV "+n.transmissionMapUv:"",n.thicknessMapUv?"#define THICKNESSMAP_UV "+n.thicknessMapUv:"",n.vertexTangents&&n.flatShading===!1?"#define USE_TANGENT":"",n.vertexNormals?"#define HAS_NORMAL":"",n.vertexColors?"#define USE_COLOR":"",n.vertexAlphas?"#define USE_COLOR_ALPHA":"",n.vertexUv1s?"#define USE_UV1":"",n.vertexUv2s?"#define USE_UV2":"",n.vertexUv3s?"#define USE_UV3":"",n.pointsUvs?"#define USE_POINTS_UV":"",n.flatShading?"#define FLAT_SHADED":"",n.skinning?"#define USE_SKINNING":"",n.morphTargets?"#define USE_MORPHTARGETS":"",n.morphNormals&&n.flatShading===!1?"#define USE_MORPHNORMALS":"",n.morphColors?"#define USE_MORPHCOLORS":"",n.morphTargetsCount>0?"#define MORPHTARGETS_TEXTURE_STRIDE "+n.morphTextureStride:"",n.morphTargetsCount>0?"#define MORPHTARGETS_COUNT "+n.morphTargetsCount:"",n.doubleSided?"#define DOUBLE_SIDED":"",n.flipSided?"#define FLIP_SIDED":"",n.shadowMapEnabled?"#define USE_SHADOWMAP":"",n.shadowMapEnabled?"#define "+c:"",n.sizeAttenuation?"#define USE_SIZEATTENUATION":"",n.numLightProbes>0?"#define USE_LIGHT_PROBES":"",n.logarithmicDepthBuffer?"#define USE_LOGARITHMIC_DEPTH_BUFFER":"",n.reversedDepthBuffer?"#define USE_REVERSED_DEPTH_BUFFER":"","uniform mat4 modelMatrix;","uniform mat4 modelViewMatrix;","uniform mat4 projectionMatrix;","uniform mat4 viewMatrix;","uniform mat3 normalMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;","#ifdef USE_INSTANCING","	attribute mat4 instanceMatrix;","#endif","#ifdef USE_INSTANCING_COLOR","	attribute vec3 instanceColor;","#endif","#ifdef USE_INSTANCING_MORPH","	uniform sampler2D morphTexture;","#endif","attribute vec3 position;","attribute vec3 normal;","attribute vec2 uv;","#ifdef USE_UV1","	attribute vec2 uv1;","#endif","#ifdef USE_UV2","	attribute vec2 uv2;","#endif","#ifdef USE_UV3","	attribute vec2 uv3;","#endif","#ifdef USE_TANGENT","	attribute vec4 tangent;","#endif","#if defined( USE_COLOR_ALPHA )","	attribute vec4 color;","#elif defined( USE_COLOR )","	attribute vec3 color;","#endif","#ifdef USE_SKINNING","	attribute vec4 skinIndex;","	attribute vec4 skinWeight;","#endif",`
`].filter(va).join(`
`),m=[p0(n),"#define SHADER_TYPE "+n.shaderType,"#define SHADER_NAME "+n.shaderName,g,n.useFog&&n.fog?"#define USE_FOG":"",n.useFog&&n.fogExp2?"#define FOG_EXP2":"",n.alphaToCoverage?"#define ALPHA_TO_COVERAGE":"",n.map?"#define USE_MAP":"",n.matcap?"#define USE_MATCAP":"",n.envMap?"#define USE_ENVMAP":"",n.envMap?"#define "+l:"",n.envMap?"#define "+h:"",n.envMap?"#define "+d:"",u?"#define CUBEUV_TEXEL_WIDTH "+u.texelWidth:"",u?"#define CUBEUV_TEXEL_HEIGHT "+u.texelHeight:"",u?"#define CUBEUV_MAX_MIP "+u.maxMip+".0":"",n.lightMap?"#define USE_LIGHTMAP":"",n.aoMap?"#define USE_AOMAP":"",n.bumpMap?"#define USE_BUMPMAP":"",n.normalMap?"#define USE_NORMALMAP":"",n.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",n.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",n.packedNormalMap?"#define USE_PACKED_NORMALMAP":"",n.emissiveMap?"#define USE_EMISSIVEMAP":"",n.anisotropy?"#define USE_ANISOTROPY":"",n.anisotropyMap?"#define USE_ANISOTROPYMAP":"",n.clearcoat?"#define USE_CLEARCOAT":"",n.clearcoatMap?"#define USE_CLEARCOATMAP":"",n.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",n.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",n.dispersion?"#define USE_DISPERSION":"",n.retroreflection?"#define USE_RETROREFLECTION":"",n.iridescence?"#define USE_IRIDESCENCE":"",n.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",n.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",n.specularMap?"#define USE_SPECULARMAP":"",n.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",n.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",n.roughnessMap?"#define USE_ROUGHNESSMAP":"",n.metalnessMap?"#define USE_METALNESSMAP":"",n.alphaMap?"#define USE_ALPHAMAP":"",n.alphaTest?"#define USE_ALPHATEST":"",n.alphaHash?"#define USE_ALPHAHASH":"",n.sheen?"#define USE_SHEEN":"",n.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",n.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",n.transmission?"#define USE_TRANSMISSION":"",n.transmissionMap?"#define USE_TRANSMISSIONMAP":"",n.thicknessMap?"#define USE_THICKNESSMAP":"",n.vertexTangents&&n.flatShading===!1?"#define USE_TANGENT":"",n.vertexColors||n.instancingColor?"#define USE_COLOR":"",n.vertexAlphas||n.batchingColor?"#define USE_COLOR_ALPHA":"",n.vertexUv1s?"#define USE_UV1":"",n.vertexUv2s?"#define USE_UV2":"",n.vertexUv3s?"#define USE_UV3":"",n.pointsUvs?"#define USE_POINTS_UV":"",n.gradientMap?"#define USE_GRADIENTMAP":"",n.flatShading?"#define FLAT_SHADED":"",n.doubleSided?"#define DOUBLE_SIDED":"",n.flipSided?"#define FLIP_SIDED":"",n.shadowMapEnabled?"#define USE_SHADOWMAP":"",n.shadowMapEnabled?"#define "+c:"",n.premultipliedAlpha?"#define PREMULTIPLIED_ALPHA":"",n.numLightProbes>0?"#define USE_LIGHT_PROBES":"",n.numLightProbeGrids>0?"#define USE_LIGHT_PROBES_GRID":"",n.decodeVideoTexture?"#define DECODE_VIDEO_TEXTURE":"",n.decodeVideoTextureEmissive?"#define DECODE_VIDEO_TEXTURE_EMISSIVE":"",n.logarithmicDepthBuffer?"#define USE_LOGARITHMIC_DEPTH_BUFFER":"",n.reversedDepthBuffer?"#define USE_REVERSED_DEPTH_BUFFER":"","uniform mat4 viewMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;",n.toneMapping!==_i?"#define TONE_MAPPING":"",n.toneMapping!==_i?Yt.tonemapping_pars_fragment:"",n.toneMapping!==_i?YM("toneMapping",n.toneMapping):"",n.dithering?"#define DITHERING":"",n.opaque?"#define OPAQUE":"",Yt.colorspace_pars_fragment,WM("linearToOutputTexel",n.outputColorSpace),$M(),n.useDepthPacking?"#define DEPTH_PACKING "+n.depthPacking:"",`
`].filter(va).join(`
`)),o=Cd(o),o=u0(o,n),o=d0(o,n),a=Cd(a),a=u0(a,n),a=d0(a,n),o=f0(o),a=f0(a),n.isRawShaderMaterial!==!0&&(M=`#version 300 es
`,p=[f,"#define attribute in","#define varying out","#define texture2D texture"].join(`
`)+`
`+p,m=["#define varying in",n.glslVersion===ad?"":"layout(location = 0) out highp vec4 pc_fragColor;",n.glslVersion===ad?"":"#define gl_FragColor pc_fragColor","#define gl_FragDepthEXT gl_FragDepth","#define texture2D texture","#define textureCube texture","#define texture2DProj textureProj","#define texture2DLodEXT textureLod","#define texture2DProjLodEXT textureProjLod","#define textureCubeLodEXT textureLod","#define texture2DGradEXT textureGrad","#define texture2DProjGradEXT textureProjGrad","#define textureCubeGradEXT textureGrad"].join(`
`)+`
`+m);let A=M+p+o,v=M+m+a,E=c0(s,s.VERTEX_SHADER,A),b=c0(s,s.FRAGMENT_SHADER,v);s.attachShader(_,E),s.attachShader(_,b),n.index0AttributeName!==void 0?s.bindAttribLocation(_,0,n.index0AttributeName):n.hasPositionAttribute===!0&&s.bindAttribLocation(_,0,"position"),s.linkProgram(_);function w(P){if(e.debug.checkShaderErrors){let U=s.getProgramInfoLog(_)||"",O=s.getShaderInfoLog(E)||"",I=s.getShaderInfoLog(b)||"",F=U.trim(),W=O.trim(),$=I.trim(),tt=!0,X=!0;if(s.getProgramParameter(_,s.LINK_STATUS)===!1)if(tt=!1,typeof e.debug.onShaderError=="function")e.debug.onShaderError(s,_,E,b);else{let j=h0(s,E,"vertex"),Y=h0(s,b,"fragment");Bt("WebGLProgram: Shader Error "+s.getError()+" - VALIDATE_STATUS "+s.getProgramParameter(_,s.VALIDATE_STATUS)+`

Material Name: `+P.name+`
Material Type: `+P.type+`

Program Info Log: `+F+`
`+j+`
`+Y)}else F!==""?Ot("WebGLProgram: Program Info Log:",F):(W===""||$==="")&&(X=!1);X&&(P.diagnostics={runnable:tt,programLog:F,vertexShader:{log:W,prefix:p},fragmentShader:{log:$,prefix:m}})}s.deleteShader(E),s.deleteShader(b),y=new uo(s,_),T=ZM(s,_)}let y;this.getUniforms=function(){return y===void 0&&w(this),y};let T;this.getAttributes=function(){return T===void 0&&w(this),T};let C=n.rendererExtensionParallelShaderCompile===!1;return this.isReady=function(){return C===!1&&(C=s.getProgramParameter(_,zM)),C},this.destroy=function(){i.releaseStatesOfProgram(this),s.deleteProgram(_),this.program=void 0},this.type=n.shaderType,this.name=n.shaderName,this.id=GM++,this.cacheKey=t,this.usedTimes=1,this.program=_,this.vertexShader=E,this.fragmentShader=b,this}var db=0,Id=class{constructor(){this.shaderCache=new Map,this.materialCache=new Map}update(t,n,i){let s=this._getShaderCacheForMaterial(t);return s.has(n)===!1&&(s.add(n),n.usedTimes++),s.has(i)===!1&&(s.add(i),i.usedTimes++),this}remove(t){let n=this.materialCache.get(t);for(let i of n)i.usedTimes--,i.usedTimes===0&&this.shaderCache.delete(i.code);return this.materialCache.delete(t),this}getVertexShaderStage(t){return this._getShaderStage(t.vertexShader)}getFragmentShaderStage(t){return this._getShaderStage(t.fragmentShader)}dispose(){this.shaderCache.clear(),this.materialCache.clear()}_getShaderCacheForMaterial(t){let n=this.materialCache,i=n.get(t);return i===void 0&&(i=new Set,n.set(t,i)),i}_getShaderStage(t){let n=this.shaderCache,i=n.get(t);return i===void 0&&(i=new Pd(t),n.set(t,i)),i}},Pd=class{constructor(t){this.id=db++,this.code=t,this.usedTimes=0}};function fb(e){return e===Ds||e===ga||e===_a}function pb(e,t,n,i,s,r){let o=new jo,a=new Id,c=new Set,l=[],h=new Map,d=i.logarithmicDepthBuffer,u=i.precision,f={MeshDepthMaterial:"depth",MeshDistanceMaterial:"distance",MeshNormalMaterial:"normal",MeshBasicMaterial:"basic",MeshLambertMaterial:"lambert",MeshPhongMaterial:"phong",MeshToonMaterial:"toon",MeshStandardMaterial:"physical",MeshPhysicalMaterial:"physical",MeshMatcapMaterial:"matcap",LineBasicMaterial:"basic",LineDashedMaterial:"dashed",PointsMaterial:"points",ShadowMaterial:"shadow",SpriteMaterial:"sprite"};function g(y){return c.add(y),y===0?"uv":`uv${y}`}function _(y,T,C,P,U,O){let I=P.fog,F=U.geometry,W=y.isMeshStandardMaterial||y.isMeshLambertMaterial||y.isMeshPhongMaterial?P.environment:null,$=y.isMeshStandardMaterial||y.isMeshLambertMaterial&&!y.envMap||y.isMeshPhongMaterial&&!y.envMap,tt=t.get(y.envMap||W,$),X=tt&&tt.mapping===ha?tt.image.height:null,j=f[y.type];y.precision!==null&&(u=i.getMaxPrecision(y.precision),u!==y.precision&&Ot("WebGLProgram.getParameters:",y.precision,"not supported, using",u,"instead."));let Y=F.morphAttributes.position||F.morphAttributes.normal||F.morphAttributes.color,Mt=Y!==void 0?Y.length:0,St=0;F.morphAttributes.position!==void 0&&(St=1),F.morphAttributes.normal!==void 0&&(St=2),F.morphAttributes.color!==void 0&&(St=3);let he,Kt,ue,K;if(j){let Me=Di[j];he=Me.vertexShader,Kt=Me.fragmentShader}else{he=y.vertexShader,Kt=y.fragmentShader;let Me=a.getVertexShaderStage(y),fe=a.getFragmentShaderStage(y);a.update(y,Me,fe),ue=Me.id,K=fe.id}let et=e.getRenderTarget(),yt=e.state.buffers.depth.getReversed(),Gt=U.isInstancedMesh===!0,_t=U.isBatchedMesh===!0,qt=!!y.map,Qe=!!y.matcap,Zt=!!tt,ae=!!y.aoMap,Se=!!y.lightMap,Jt=!!y.bumpMap&&y.wireframe===!1,Ce=!!y.normalMap,on=!!y.displacementMap,Cn=!!y.emissiveMap,De=!!y.metalnessMap,Ye=!!y.roughnessMap,N=y.anisotropy>0,mn=y.clearcoat>0,ge=y.dispersion>0,R=y.retroreflectivity>0,x=y.iridescence>0,B=y.sheen>0,V=y.transmission>0,q=N&&!!y.anisotropyMap,it=mn&&!!y.clearcoatMap,rt=mn&&!!y.clearcoatNormalMap,Z=mn&&!!y.clearcoatRoughnessMap,Q=x&&!!y.iridescenceMap,ot=x&&!!y.iridescenceThicknessMap,Ct=B&&!!y.sheenColorMap,ht=B&&!!y.sheenRoughnessMap,at=!!y.specularMap,It=!!y.specularColorMap,Ut=!!y.specularIntensityMap,Ht=V&&!!y.transmissionMap,D=V&&!!y.thicknessMap,ct=!!y.gradientMap,J=!!y.alphaMap,lt=y.alphaTest>0,pt=!!y.alphaHash,nt=!!y.extensions,Lt=_i;y.toneMapped&&(et===null||et.isXRRenderTarget===!0)&&(Lt=e.toneMapping);let wt={shaderID:j,shaderType:y.type,shaderName:y.name,vertexShader:he,fragmentShader:Kt,defines:y.defines,customVertexShaderID:ue,customFragmentShaderID:K,isRawShaderMaterial:y.isRawShaderMaterial===!0,glslVersion:y.glslVersion,precision:u,batching:_t,batchingColor:_t&&U._colorsTexture!==null,instancing:Gt,instancingColor:Gt&&U.instanceColor!==null,instancingMorph:Gt&&U.morphTexture!==null,outputColorSpace:et===null?e.outputColorSpace:et.isXRRenderTarget===!0?et.texture.colorSpace:Qt.workingColorSpace,alphaToCoverage:!!y.alphaToCoverage,map:qt,matcap:Qe,envMap:Zt,envMapMode:Zt&&tt.mapping,envMapCubeUVHeight:X,aoMap:ae,lightMap:Se,bumpMap:Jt,normalMap:Ce,displacementMap:on,emissiveMap:Cn,normalMapObjectSpace:Ce&&y.normalMapType===Um,normalMapTangentSpace:Ce&&y.normalMapType===Bl,packedNormalMap:Ce&&y.normalMapType===Bl&&fb(y.normalMap.format),metalnessMap:De,roughnessMap:Ye,anisotropy:N,anisotropyMap:q,clearcoat:mn,clearcoatMap:it,clearcoatNormalMap:rt,clearcoatRoughnessMap:Z,dispersion:ge,retroreflection:R,iridescence:x,iridescenceMap:Q,iridescenceThicknessMap:ot,sheen:B,sheenColorMap:Ct,sheenRoughnessMap:ht,specularMap:at,specularColorMap:It,specularIntensityMap:Ut,transmission:V,transmissionMap:Ht,thicknessMap:D,gradientMap:ct,opaque:y.transparent===!1&&y.blending===ro&&y.alphaToCoverage===!1,alphaMap:J,alphaTest:lt,alphaHash:pt,combine:y.combine,mapUv:qt&&g(y.map.channel),aoMapUv:ae&&g(y.aoMap.channel),lightMapUv:Se&&g(y.lightMap.channel),bumpMapUv:Jt&&g(y.bumpMap.channel),normalMapUv:Ce&&g(y.normalMap.channel),displacementMapUv:on&&g(y.displacementMap.channel),emissiveMapUv:Cn&&g(y.emissiveMap.channel),metalnessMapUv:De&&g(y.metalnessMap.channel),roughnessMapUv:Ye&&g(y.roughnessMap.channel),anisotropyMapUv:q&&g(y.anisotropyMap.channel),clearcoatMapUv:it&&g(y.clearcoatMap.channel),clearcoatNormalMapUv:rt&&g(y.clearcoatNormalMap.channel),clearcoatRoughnessMapUv:Z&&g(y.clearcoatRoughnessMap.channel),iridescenceMapUv:Q&&g(y.iridescenceMap.channel),iridescenceThicknessMapUv:ot&&g(y.iridescenceThicknessMap.channel),sheenColorMapUv:Ct&&g(y.sheenColorMap.channel),sheenRoughnessMapUv:ht&&g(y.sheenRoughnessMap.channel),specularMapUv:at&&g(y.specularMap.channel),specularColorMapUv:It&&g(y.specularColorMap.channel),specularIntensityMapUv:Ut&&g(y.specularIntensityMap.channel),transmissionMapUv:Ht&&g(y.transmissionMap.channel),thicknessMapUv:D&&g(y.thicknessMap.channel),alphaMapUv:J&&g(y.alphaMap.channel),vertexTangents:!!F.attributes.tangent&&(Ce||N),vertexNormals:!!F.attributes.normal,vertexColors:y.vertexColors,vertexAlphas:y.vertexColors===!0&&!!F.attributes.color&&F.attributes.color.itemSize===4,pointsUvs:U.isPoints===!0&&!!F.attributes.uv&&(qt||J),fog:!!I,useFog:y.fog===!0,fogExp2:!!I&&I.isFogExp2,flatShading:y.wireframe===!1&&(y.flatShading===!0||F.attributes.normal===void 0&&Ce===!1&&(y.isMeshLambertMaterial||y.isMeshPhongMaterial||y.isMeshStandardMaterial||y.isMeshPhysicalMaterial)),sizeAttenuation:y.sizeAttenuation===!0,logarithmicDepthBuffer:d,reversedDepthBuffer:yt,skinning:U.isSkinnedMesh===!0,hasPositionAttribute:F.attributes.position!==void 0,morphTargets:F.morphAttributes.position!==void 0,morphNormals:F.morphAttributes.normal!==void 0,morphColors:F.morphAttributes.color!==void 0,morphTargetsCount:Mt,morphTextureStride:St,numSunLights:T.sun.length,numDirLights:T.directional.length,numPointLights:T.point.length,numSpotLights:T.spot.length,numSpotLightMaps:T.spotLightMap.length,numRectAreaLights:T.rectArea.length,numHemiLights:T.hemi.length,numSunLightShadows:T.sunShadowMap.length,numDirLightShadows:T.directionalShadowMap.length,numPointLightShadows:T.pointShadowMap.length,numSpotLightShadows:T.spotShadowMap.length,numSpotLightShadowsWithMaps:T.numSpotLightShadowsWithMaps,numLightProbes:T.numLightProbes,numLightProbeGrids:O.length,numClippingPlanes:r.numPlanes,numClipIntersection:r.numIntersection,dithering:y.dithering,shadowMapEnabled:e.shadowMap.enabled&&C.length>0,shadowMapType:e.shadowMap.type,toneMapping:Lt,decodeVideoTexture:qt&&y.map.isVideoTexture===!0&&Qt.getTransfer(y.map.colorSpace)===me,decodeVideoTextureEmissive:Cn&&y.emissiveMap.isVideoTexture===!0&&Qt.getTransfer(y.emissiveMap.colorSpace)===me,premultipliedAlpha:y.premultipliedAlpha,doubleSided:y.side===ni,flipSided:y.side===Tn,useDepthPacking:y.depthPacking>=0,depthPacking:y.depthPacking||0,index0AttributeName:y.index0AttributeName,extensionClipCullDistance:nt&&y.extensions.clipCullDistance===!0&&n.has("WEBGL_clip_cull_distance"),extensionMultiDraw:(nt&&y.extensions.multiDraw===!0||_t)&&n.has("WEBGL_multi_draw"),rendererExtensionParallelShaderCompile:n.has("KHR_parallel_shader_compile"),customProgramCacheKey:y.customProgramCacheKey()};return wt.vertexUv1s=c.has(1),wt.vertexUv2s=c.has(2),wt.vertexUv3s=c.has(3),c.clear(),wt}function p(y){let T=[];if(y.shaderID?T.push(y.shaderID):(T.push(y.customVertexShaderID),T.push(y.customFragmentShaderID)),y.defines!==void 0)for(let C in y.defines)T.push(C),T.push(y.defines[C]);return y.isRawShaderMaterial===!1&&(m(T,y),M(T,y),T.push(e.outputColorSpace)),T.push(y.customProgramCacheKey),T.join()}function m(y,T){y.push(T.precision),y.push(T.outputColorSpace),y.push(T.envMapMode),y.push(T.envMapCubeUVHeight),y.push(T.mapUv),y.push(T.alphaMapUv),y.push(T.lightMapUv),y.push(T.aoMapUv),y.push(T.bumpMapUv),y.push(T.normalMapUv),y.push(T.displacementMapUv),y.push(T.emissiveMapUv),y.push(T.metalnessMapUv),y.push(T.roughnessMapUv),y.push(T.anisotropyMapUv),y.push(T.clearcoatMapUv),y.push(T.clearcoatNormalMapUv),y.push(T.clearcoatRoughnessMapUv),y.push(T.iridescenceMapUv),y.push(T.iridescenceThicknessMapUv),y.push(T.sheenColorMapUv),y.push(T.sheenRoughnessMapUv),y.push(T.specularMapUv),y.push(T.specularColorMapUv),y.push(T.specularIntensityMapUv),y.push(T.transmissionMapUv),y.push(T.thicknessMapUv),y.push(T.combine),y.push(T.fogExp2),y.push(T.sizeAttenuation),y.push(T.morphTargetsCount),y.push(T.morphAttributeCount),y.push(T.numSunLights),y.push(T.numDirLights),y.push(T.numPointLights),y.push(T.numSpotLights),y.push(T.numSpotLightMaps),y.push(T.numHemiLights),y.push(T.numRectAreaLights),y.push(T.numSunLightShadows),y.push(T.numDirLightShadows),y.push(T.numPointLightShadows),y.push(T.numSpotLightShadows),y.push(T.numSpotLightShadowsWithMaps),y.push(T.numLightProbes),y.push(T.shadowMapType),y.push(T.toneMapping),y.push(T.numClippingPlanes),y.push(T.numClipIntersection),y.push(T.depthPacking)}function M(y,T){o.disableAll(),T.instancing&&o.enable(0),T.instancingColor&&o.enable(1),T.instancingMorph&&o.enable(2),T.matcap&&o.enable(3),T.envMap&&o.enable(4),T.normalMapObjectSpace&&o.enable(5),T.normalMapTangentSpace&&o.enable(6),T.clearcoat&&o.enable(7),T.iridescence&&o.enable(8),T.alphaTest&&o.enable(9),T.vertexColors&&o.enable(10),T.vertexAlphas&&o.enable(11),T.vertexUv1s&&o.enable(12),T.vertexUv2s&&o.enable(13),T.vertexUv3s&&o.enable(14),T.vertexTangents&&o.enable(15),T.anisotropy&&o.enable(16),T.alphaHash&&o.enable(17),T.batching&&o.enable(18),T.dispersion&&o.enable(19),T.retroreflection&&o.enable(24),T.batchingColor&&o.enable(20),T.gradientMap&&o.enable(21),T.packedNormalMap&&o.enable(22),T.vertexNormals&&o.enable(23),y.push(o.mask),o.disableAll(),T.fog&&o.enable(0),T.useFog&&o.enable(1),T.flatShading&&o.enable(2),T.logarithmicDepthBuffer&&o.enable(3),T.reversedDepthBuffer&&o.enable(4),T.skinning&&o.enable(5),T.morphTargets&&o.enable(6),T.morphNormals&&o.enable(7),T.morphColors&&o.enable(8),T.premultipliedAlpha&&o.enable(9),T.shadowMapEnabled&&o.enable(10),T.doubleSided&&o.enable(11),T.flipSided&&o.enable(12),T.useDepthPacking&&o.enable(13),T.dithering&&o.enable(14),T.transmission&&o.enable(15),T.sheen&&o.enable(16),T.opaque&&o.enable(17),T.pointsUvs&&o.enable(18),T.decodeVideoTexture&&o.enable(19),T.decodeVideoTextureEmissive&&o.enable(20),T.alphaToCoverage&&o.enable(21),T.numLightProbeGrids>0&&o.enable(22),T.hasPositionAttribute&&o.enable(23),y.push(o.mask)}function A(y){let T=f[y.type],C;if(T){let P=Di[T];C=Km.clone(P.uniforms)}else C=y.uniforms;return C}function v(y,T){let C=h.get(T);return C!==void 0?++C.usedTimes:(C=new ub(e,T,y,s),l.push(C),h.set(T,C)),C}function E(y){if(--y.usedTimes===0){let T=l.indexOf(y);l[T]=l[l.length-1],l.pop(),h.delete(y.cacheKey),y.destroy()}}function b(y){a.remove(y)}function w(){a.dispose()}return{getParameters:_,getProgramCacheKey:p,getUniforms:A,acquireProgram:v,releaseProgram:E,releaseShaderCache:b,programs:l,dispose:w}}function mb(){let e=new WeakMap;function t(o){return e.has(o)}function n(o){let a=e.get(o);return a===void 0&&(a={},e.set(o,a)),a}function i(o){e.delete(o)}function s(o,a,c){e.get(o)[a]=c}function r(){e=new WeakMap}return{has:t,get:n,remove:i,update:s,dispose:r}}function gb(e,t){return e.groupOrder!==t.groupOrder?e.groupOrder-t.groupOrder:e.renderOrder!==t.renderOrder?e.renderOrder-t.renderOrder:e.material.id!==t.material.id?e.material.id-t.material.id:e.materialVariant!==t.materialVariant?e.materialVariant-t.materialVariant:e.z!==t.z?e.z-t.z:e.id-t.id}function m0(e,t){return e.groupOrder!==t.groupOrder?e.groupOrder-t.groupOrder:e.renderOrder!==t.renderOrder?e.renderOrder-t.renderOrder:e.z!==t.z?t.z-e.z:e.id-t.id}function g0(){let e=[],t=0,n=[],i=[],s=[];function r(){t=0,n.length=0,i.length=0,s.length=0}function o(u){let f=0;return u.isInstancedMesh&&(f+=2),u.isSkinnedMesh&&(f+=1),f}function a(u,f,g,_,p,m){let M=e[t];return M===void 0?(M={id:u.id,object:u,geometry:f,material:g,materialVariant:o(u),groupOrder:_,renderOrder:u.renderOrder,z:p,group:m},e[t]=M):(M.id=u.id,M.object=u,M.geometry=f,M.material=g,M.materialVariant=o(u),M.groupOrder=_,M.renderOrder=u.renderOrder,M.z=p,M.group=m),t++,M}function c(u,f,g,_,p,m,M){M.reversedDepth===!0&&(p=-p);let A=a(u,f,g,_,p,m);g.transmission>0?i.push(A):g.transparent===!0?s.push(A):n.push(A)}function l(u,f,g,_,p,m){let M=a(u,f,g,_,p,m);g.transmission>0?i.unshift(M):g.transparent===!0?s.unshift(M):n.unshift(M)}function h(u,f){n.length>1&&n.sort(u||gb),i.length>1&&i.sort(f||m0),s.length>1&&s.sort(f||m0)}function d(){for(let u=t,f=e.length;u<f;u++){let g=e[u];if(g.id===null)break;g.id=null,g.object=null,g.geometry=null,g.material=null,g.group=null}}return{opaque:n,transmissive:i,transparent:s,init:r,push:c,unshift:l,finish:d,sort:h}}function _b(){let e=new WeakMap;function t(i,s){let r=e.get(i),o;return r===void 0?(o=new g0,e.set(i,[o])):s>=r.length?(o=new g0,r.push(o)):o=r[s],o}function n(){e=new WeakMap}return{get:t,dispose:n}}function xb(){let e={};return{get:function(t){if(e[t.id]!==void 0)return e[t.id];let n;switch(t.type){case"SunLight":case"DirectionalLight":n={direction:new k,color:new Ft};break;case"SpotLight":n={position:new k,direction:new k,color:new Ft,distance:0,coneCos:0,penumbraCos:0,decay:0};break;case"PointLight":n={position:new k,color:new Ft,distance:0,decay:0};break;case"HemisphereLight":n={direction:new k,skyColor:new Ft,groundColor:new Ft};break;case"RectAreaLight":n={color:new Ft,position:new k,halfWidth:new k,halfHeight:new k};break}return e[t.id]=n,n}}}function yb(){let e={};return{get:function(t){if(e[t.id]!==void 0)return e[t.id];let n;switch(t.type){case"SunLight":case"DirectionalLight":n={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new kt};break;case"SpotLight":n={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new kt};break;case"PointLight":n={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new kt,shadowCameraNear:1,shadowCameraFar:1e3};break}return e[t.id]=n,n}}}var vb=0;function Sb(e,t){return(t.castShadow?2:0)-(e.castShadow?2:0)+(t.map?1:0)-(e.map?1:0)}function Mb(e){let t=new xb,n=yb(),i={version:0,hash:{sunLength:-1,directionalLength:-1,pointLength:-1,spotLength:-1,rectAreaLength:-1,hemiLength:-1,numSunShadows:-1,numDirectionalShadows:-1,numPointShadows:-1,numSpotShadows:-1,numSpotMaps:-1,numLightProbes:-1},ambient:[0,0,0],probe:[],sun:[],sunShadow:[],sunShadowMap:[],sunShadowMatrix:[],sunShadowCascade:[],directional:[],directionalShadow:[],directionalShadowMap:[],directionalShadowMatrix:[],spot:[],spotLightMap:[],spotShadow:[],spotShadowMap:[],spotLightMatrix:[],rectArea:[],rectAreaLTC1:null,rectAreaLTC2:null,point:[],pointShadow:[],pointShadowMap:[],pointShadowMatrix:[],hemi:[],numSpotLightShadowsWithMaps:0,numLightProbes:0};for(let l=0;l<9;l++)i.probe.push(new k);let s=new k,r=new Ne,o=new Ne;function a(l){let h=0,d=0,u=0;for(let U=0;U<9;U++)i.probe[U].set(0,0,0);let f=0,g=0,_=0,p=0,m=0,M=0,A=0,v=0,E=0,b=0,w=0,y=0,T=0,C=0;l.sort(Sb);for(let U=0,O=l.length;U<O;U++){let I=l[U],F=I.color,W=I.intensity,$=I.distance,tt=null;if(I.shadow&&I.shadow.map&&(I.shadow.map.texture.format===Ds?tt=I.shadow.map.texture:tt=I.shadow.map.depthTexture||I.shadow.map.texture),I.isAmbientLight)h+=F.r*W,d+=F.g*W,u+=F.b*W;else if(I.isLightProbe){for(let X=0;X<9;X++)i.probe[X].addScaledVector(I.sh.coefficients[X],W);C++}else if(I.isSunLight){let X=t.get(I);if(X.color.copy(I.color).multiplyScalar(I.intensity),I.castShadow){let j=I.shadow,Y=n.get(I);Y.shadowIntensity=j.intensity,Y.shadowBias=j.bias,Y.shadowNormalBias=j.normalBias,Y.shadowRadius=j.radius,Y.shadowMapSize.copy(j.mapSize).multiply(j.getFrameExtents()),i.sunShadow[g]=Y,i.sunShadowMap[g]=tt;let Mt=j.getViewportCount();for(let St=0;St<Mt;St++)i.sunShadowMatrix[_+St]=j.getMatrix(St),i.sunShadowCascade[_+St]=j._cascadeData[St];_+=Mt,g++}i.sun[f]=X,f++}else if(I.isDirectionalLight){let X=t.get(I);if(X.color.copy(I.color).multiplyScalar(I.intensity),I.castShadow){let j=I.shadow,Y=n.get(I);Y.shadowIntensity=j.intensity,Y.shadowBias=j.bias,Y.shadowNormalBias=j.normalBias,Y.shadowRadius=j.radius,Y.shadowMapSize=j.mapSize,i.directionalShadow[p]=Y,i.directionalShadowMap[p]=tt,i.directionalShadowMatrix[p]=I.shadow.matrix,E++}i.directional[p]=X,p++}else if(I.isSpotLight){let X=t.get(I);X.position.setFromMatrixPosition(I.matrixWorld),X.color.copy(F).multiplyScalar(W),X.distance=$,X.coneCos=Math.cos(I.angle),X.penumbraCos=Math.cos(I.angle*(1-I.penumbra)),X.decay=I.decay,i.spot[M]=X;let j=I.shadow;if(I.map&&(i.spotLightMap[y]=I.map,y++,j.updateMatrices(I),I.castShadow&&T++),i.spotLightMatrix[M]=j.matrix,I.castShadow){let Y=n.get(I);Y.shadowIntensity=j.intensity,Y.shadowBias=j.bias,Y.shadowNormalBias=j.normalBias,Y.shadowRadius=j.radius,Y.shadowMapSize=j.mapSize,i.spotShadow[M]=Y,i.spotShadowMap[M]=tt,w++}M++}else if(I.isRectAreaLight){let X=t.get(I);X.color.copy(F).multiplyScalar(W),X.halfWidth.set(I.width*.5,0,0),X.halfHeight.set(0,I.height*.5,0),i.rectArea[A]=X,A++}else if(I.isPointLight){let X=t.get(I);if(X.color.copy(I.color).multiplyScalar(I.intensity),X.distance=I.distance,X.decay=I.decay,I.castShadow){let j=I.shadow,Y=n.get(I);Y.shadowIntensity=j.intensity,Y.shadowBias=j.bias,Y.shadowNormalBias=j.normalBias,Y.shadowRadius=j.radius,Y.shadowMapSize=j.mapSize,Y.shadowCameraNear=j.camera.near,Y.shadowCameraFar=j.camera.far,i.pointShadow[m]=Y,i.pointShadowMap[m]=tt,i.pointShadowMatrix[m]=I.shadow.matrix,b++}i.point[m]=X,m++}else if(I.isHemisphereLight){let X=t.get(I);X.skyColor.copy(I.color).multiplyScalar(W),X.groundColor.copy(I.groundColor).multiplyScalar(W),i.hemi[v]=X,v++}}A>0&&(e.has("OES_texture_float_linear")===!0?(i.rectAreaLTC1=ut.LTC_FLOAT_1,i.rectAreaLTC2=ut.LTC_FLOAT_2):(i.rectAreaLTC1=ut.LTC_HALF_1,i.rectAreaLTC2=ut.LTC_HALF_2)),i.ambient[0]=h,i.ambient[1]=d,i.ambient[2]=u;let P=i.hash;(P.sunLength!==f||P.directionalLength!==p||P.pointLength!==m||P.spotLength!==M||P.rectAreaLength!==A||P.hemiLength!==v||P.numSunShadows!==g||P.numDirectionalShadows!==E||P.numPointShadows!==b||P.numSpotShadows!==w||P.numSpotMaps!==y||P.numLightProbes!==C)&&(i.sun.length=f,i.directional.length=p,i.spot.length=M,i.rectArea.length=A,i.point.length=m,i.hemi.length=v,i.sunShadow.length=g,i.sunShadowMap.length=g,i.sunShadowMatrix.length=_,i.sunShadowCascade.length=_,i.directionalShadow.length=E,i.directionalShadowMap.length=E,i.directionalShadowMatrix.length=E,i.pointShadow.length=b,i.pointShadowMap.length=b,i.pointShadowMatrix.length=b,i.spotShadow.length=w,i.spotShadowMap.length=w,i.spotLightMatrix.length=w+y-T,i.spotLightMap.length=y,i.numSpotLightShadowsWithMaps=T,i.numLightProbes=C,P.sunLength=f,P.directionalLength=p,P.pointLength=m,P.spotLength=M,P.rectAreaLength=A,P.hemiLength=v,P.numSunShadows=g,P.numDirectionalShadows=E,P.numPointShadows=b,P.numSpotShadows=w,P.numSpotMaps=y,P.numLightProbes=C,i.version=vb++)}function c(l,h){let d=0,u=0,f=0,g=0,_=0,p=0,m=h.matrixWorldInverse;for(let M=0,A=l.length;M<A;M++){let v=l[M];if(v.isSunLight){let E=i.sun[d];E.direction.setFromMatrixPosition(v.matrixWorld),E.direction.transformDirection(m),d++}else if(v.isDirectionalLight){let E=i.directional[u];E.direction.setFromMatrixPosition(v.matrixWorld),s.setFromMatrixPosition(v.target.matrixWorld),E.direction.sub(s),E.direction.transformDirection(m),u++}else if(v.isSpotLight){let E=i.spot[g];E.position.setFromMatrixPosition(v.matrixWorld),E.position.applyMatrix4(m),E.direction.setFromMatrixPosition(v.matrixWorld),s.setFromMatrixPosition(v.target.matrixWorld),E.direction.sub(s),E.direction.transformDirection(m),g++}else if(v.isRectAreaLight){let E=i.rectArea[_];E.position.setFromMatrixPosition(v.matrixWorld),E.position.applyMatrix4(m),o.identity(),r.copy(v.matrixWorld),r.premultiply(m),o.extractRotation(r),E.halfWidth.set(v.width*.5,0,0),E.halfHeight.set(0,v.height*.5,0),E.halfWidth.applyMatrix4(o),E.halfHeight.applyMatrix4(o),_++}else if(v.isPointLight){let E=i.point[f];E.position.setFromMatrixPosition(v.matrixWorld),E.position.applyMatrix4(m),f++}else if(v.isHemisphereLight){let E=i.hemi[p];E.direction.setFromMatrixPosition(v.matrixWorld),E.direction.transformDirection(m),p++}}}return{setup:a,setupView:c,state:i}}function _0(e){let t=new Mb(e),n=[],i=[],s=[];function r(u){d.camera=u,n.length=0,i.length=0,s.length=0}function o(u){n.push(u)}function a(u){i.push(u)}function c(u){s.push(u)}function l(){t.setup(n)}function h(u){t.setupView(n,u)}let d={lightsArray:n,shadowsArray:i,lightProbeGridArray:s,camera:null,lights:t,transmissionRenderTarget:{},textureUnits:0};return{init:r,state:d,setupLights:l,setupLightsView:h,pushLight:o,pushShadow:a,pushLightProbeGrid:c}}function bb(e){let t=new WeakMap;function n(s,r=0){let o=t.get(s),a;return o===void 0?(a=new _0(e),t.set(s,[a])):r>=o.length?(a=new _0(e),o.push(a)):a=o[r],a}function i(){t=new WeakMap}return{get:n,dispose:i}}var Eb=`void main() {
	gl_Position = vec4( position, 1.0 );
}`,Ab=`uniform sampler2D shadow_pass;
uniform vec2 resolution;
uniform float radius;
void main() {
	const float samples = float( VSM_SAMPLES );
	float mean = 0.0;
	float squared_mean = 0.0;
	float uvStride = samples <= 1.0 ? 0.0 : 2.0 / ( samples - 1.0 );
	float uvStart = samples <= 1.0 ? 0.0 : - 1.0;
	for ( float i = 0.0; i < samples; i ++ ) {
		float uvOffset = uvStart + i * uvStride;
		#ifdef HORIZONTAL_PASS
			vec2 distribution = texture2D( shadow_pass, ( gl_FragCoord.xy + vec2( uvOffset, 0.0 ) * radius ) / resolution ).rg;
			mean += distribution.x;
			squared_mean += distribution.y * distribution.y + distribution.x * distribution.x;
		#else
			float depth = texture2D( shadow_pass, ( gl_FragCoord.xy + vec2( 0.0, uvOffset ) * radius ) / resolution ).r;
			mean += depth;
			squared_mean += depth * depth;
		#endif
	}
	mean = mean / samples;
	squared_mean = squared_mean / samples;
	float std_dev = sqrt( max( 0.0, squared_mean - mean * mean ) );
	gl_FragColor = vec4( mean, std_dev, 0.0, 1.0 );
}`,Tb=[new k(1,0,0),new k(-1,0,0),new k(0,1,0),new k(0,-1,0),new k(0,0,1),new k(0,0,-1)],wb=[new k(0,-1,0),new k(0,-1,0),new k(0,0,1),new k(0,0,-1),new k(0,-1,0),new k(0,-1,0)],x0=new Ne,ya=new k,Ed=new k;function Rb(e,t,n){let i=new to,s=new kt,r=new kt,o=new Pe,a=new Oc,c=new Bc,l={},h=n.maxTextureSize,d={[Is]:Tn,[Tn]:Is,[ni]:ni},u=new Xn({defines:{VSM_SAMPLES:8},uniforms:{shadow_pass:{value:null},resolution:{value:new kt},radius:{value:4}},vertexShader:Eb,fragmentShader:Ab}),f=u.clone();f.defines.HORIZONTAL_PASS=1;let g=new Ke;g.setAttribute("position",new Ue(new Float32Array([-1,-1,.5,3,-1,.5,-1,3,.5]),3));let _=new Fe(g,u),p=this;this.enabled=!1,this.autoUpdate=!0,this.needsUpdate=!1,this.type=ca;let m=this.type;this.render=function(b,w,y){if(p.enabled===!1||p.autoUpdate===!1&&p.needsUpdate===!1||b.length===0)return;this.type===dm&&(Ot("WebGLShadowMap: PCFSoftShadowMap has been removed. Using PCFShadowMap instead."),this.type=ca);let T=e.getRenderTarget(),C=e.getActiveCubeFace(),P=e.getActiveMipmapLevel(),U=e.state;U.setBlending(Ii),U.buffers.depth.getReversed()===!0?U.buffers.color.setClear(0,0,0,0):U.buffers.color.setClear(1,1,1,1),U.buffers.depth.setTest(!0),U.setScissorTest(!1);let O=m!==this.type;O&&w.traverse(function(I){I.material&&(Array.isArray(I.material)?I.material.forEach(F=>F.needsUpdate=!0):I.material.needsUpdate=!0)});for(let I=0,F=b.length;I<F;I++){let W=b[I],$=W.shadow;if($===void 0){Ot("WebGLShadowMap:",W,"has no shadow.");continue}if($.autoUpdate===!1&&$.needsUpdate===!1)continue;s.copy($.mapSize);let tt=$.getFrameExtents();s.multiply(tt),r.copy($.mapSize),(s.x>h||s.y>h)&&(s.x>h&&(r.x=Math.floor(h/tt.x),s.x=r.x*tt.x,$.mapSize.x=r.x),s.y>h&&(r.y=Math.floor(h/tt.y),s.y=r.y*tt.y,$.mapSize.y=r.y));let X=e.state.buffers.depth.getReversed();if($.camera._reversedDepth=X,$.map===null||O===!0){if($.map!==null&&($.map.depthTexture!==null&&($.map.depthTexture.dispose(),$.map.depthTexture=null),$.map.dispose()),this.type===so){if(W.isPointLight){Ot("WebGLShadowMap: VSM shadow maps are not supported for PointLights. Use PCF or BasicShadowMap instead.");continue}$.map=new In(s.x,s.y,{format:Ds,type:vi,minFilter:un,magFilter:un,generateMipmaps:!1}),$.map.texture.name=W.name+".shadowMap",$.map.depthTexture=new Es(s.x,s.y,yi),$.map.depthTexture.name=W.name+".shadowMapDepth",$.map.depthTexture.format=Ci,$.map.depthTexture.compareFunction=null,$.map.depthTexture.minFilter=cn,$.map.depthTexture.magFilter=cn}else W.isPointLight?($.map=new Wl(s.x),$.map.depthTexture=new Nc(s.x,xi)):($.map=new In(s.x,s.y),$.map.depthTexture=new Es(s.x,s.y,xi)),$.map.depthTexture.name=W.name+".shadowMap",$.map.depthTexture.format=Ci,this.type===ca?($.map.depthTexture.compareFunction=X?zl:kl,$.map.depthTexture.minFilter=un,$.map.depthTexture.magFilter=un):($.map.depthTexture.compareFunction=null,$.map.depthTexture.minFilter=cn,$.map.depthTexture.magFilter=cn);$.camera.updateProjectionMatrix()}$.map.isWebGLCubeRenderTarget!==!0&&($.map.width!==s.x||$.map.height!==s.y)&&$.map.setSize(s.x,s.y);let j=$.map.isWebGLCubeRenderTarget?6:$.getViewportCount();W.isPointLight!==!0&&$.updateMatrices(W,y);for(let Y=0;Y<j;Y++){let Mt=$.getCamera(Y);if(W.isPointLight){let St=$.camera,he=$.matrix,Kt=W.distance||St.far;Kt!==St.far&&(St.far=Kt,St.updateProjectionMatrix()),ya.setFromMatrixPosition(W.matrixWorld),St.position.copy(ya),Ed.copy(St.position),Ed.add(Tb[Y]),St.up.copy(wb[Y]),St.lookAt(Ed),St.updateMatrixWorld(),he.makeTranslation(-ya.x,-ya.y,-ya.z),x0.multiplyMatrices(St.projectionMatrix,St.matrixWorldInverse),$._frustum.setFromProjectionMatrix(x0,St.coordinateSystem,St.reversedDepth)}if($.map.isWebGLCubeRenderTarget)e.setRenderTarget($.map,Y),e.clear();else{Y===0&&(e.setRenderTarget($.map),e.clear());let St=$.getViewport(Y);o.set(r.x*St.x,r.y*St.y,r.x*St.z,r.y*St.w),U.viewport(o)}i=$.getFrustum(Y),v(w,y,Mt,W,this.type)}$.isPointLightShadow!==!0&&this.type===so&&M($,y),$.needsUpdate=!1}m=this.type,p.needsUpdate=!1,e.setRenderTarget(T,C,P)};function M(b,w){let y=t.update(_);u.defines.VSM_SAMPLES!==b.blurSamples&&(u.defines.VSM_SAMPLES=b.blurSamples,f.defines.VSM_SAMPLES=b.blurSamples,u.needsUpdate=!0,f.needsUpdate=!0),b.mapPass===null?b.mapPass=new In(s.x,s.y,{format:Ds,type:vi}):(b.mapPass.width!==b.map.width||b.mapPass.height!==b.map.height)&&b.mapPass.setSize(b.map.width,b.map.height),u.uniforms.shadow_pass.value=b.map.depthTexture,u.uniforms.resolution.value.set(b.map.width,b.map.height),u.uniforms.radius.value=b.radius,e.setRenderTarget(b.mapPass),e.clear(),e.renderBufferDirect(w,null,y,u,_,null),f.uniforms.shadow_pass.value=b.mapPass.texture,f.uniforms.resolution.value.set(b.map.width,b.map.height),f.uniforms.radius.value=b.radius,e.setRenderTarget(b.map),e.clear(),e.renderBufferDirect(w,null,y,f,_,null)}function A(b,w,y,T){let C=null,P=y.isPointLight===!0?b.customDistanceMaterial:b.customDepthMaterial;if(P!==void 0)C=P;else if(C=y.isPointLight===!0?c:a,e.localClippingEnabled&&w.clipShadows===!0&&Array.isArray(w.clippingPlanes)&&w.clippingPlanes.length!==0||w.displacementMap&&w.displacementScale!==0||w.alphaMap&&w.alphaTest>0||w.map&&w.alphaTest>0||w.alphaToCoverage===!0){let U=C.uuid,O=w.uuid,I=l[U];I===void 0&&(I={},l[U]=I);let F=I[O];F===void 0&&(F=C.clone(),I[O]=F,w.addEventListener("dispose",E)),C=F}if(C.visible=w.visible,C.wireframe=w.wireframe,T===so?C.side=w.shadowSide!==null?w.shadowSide:w.side:C.side=w.shadowSide!==null?w.shadowSide:d[w.side],C.alphaMap=w.alphaMap,C.alphaTest=w.alphaToCoverage===!0?.5:w.alphaTest,C.map=w.map,C.clipShadows=w.clipShadows,C.clippingPlanes=w.clippingPlanes,C.clipIntersection=w.clipIntersection,C.displacementMap=w.displacementMap,C.displacementScale=w.displacementScale,C.displacementBias=w.displacementBias,C.wireframeLinewidth=w.wireframeLinewidth,C.linewidth=w.linewidth,y.isPointLight===!0&&C.isMeshDistanceMaterial===!0){let U=e.properties.get(C);U.light=y}return C}function v(b,w,y,T,C){if(b.visible===!1)return;if(b.layers.test(w.layers)&&(b.isMesh||b.isLine||b.isPoints)&&(b.castShadow||b.receiveShadow&&C===so)&&(!b.frustumCulled||b.intersectsFrustum(i))){b.modelViewMatrix.multiplyMatrices(y.matrixWorldInverse,b.matrixWorld);let O=t.update(b),I=b.material;if(Array.isArray(I)){let F=O.groups;for(let W=0,$=F.length;W<$;W++){let tt=F[W],X=I[tt.materialIndex];if(X&&X.visible){let j=A(b,X,T,C);b.onBeforeShadow(e,b,w,y,O,j,tt),e.renderBufferDirect(y,null,O,j,b,tt),b.onAfterShadow(e,b,w,y,O,j,tt)}}}else if(I.visible){let F=A(b,I,T,C);b.onBeforeShadow(e,b,w,y,O,F,null),e.renderBufferDirect(y,null,O,F,b,null),b.onAfterShadow(e,b,w,y,O,F,null)}}let U=b.children;for(let O=0,I=U.length;O<I;O++)v(U[O],w,y,T,C)}function E(b){b.target.removeEventListener("dispose",E);for(let y in l){let T=l[y],C=b.target.uuid;C in T&&(T[C].dispose(),delete T[C])}}}function Cb(e,t){function n(){let D=!1,ct=new Pe,J=null,lt=new Pe(0,0,0,0);return{setMask:function(pt){J!==pt&&!D&&(e.colorMask(pt,pt,pt,pt),J=pt)},setLocked:function(pt){D=pt},setClear:function(pt,nt,Lt,wt,Me){Me===!0&&(pt*=wt,nt*=wt,Lt*=wt),ct.set(pt,nt,Lt,wt),lt.equals(ct)===!1&&(e.clearColor(pt,nt,Lt,wt),lt.copy(ct))},reset:function(){D=!1,J=null,lt.set(-1,0,0,0)}}}function i(){let D=!1,ct=!1,J=null,lt=null,pt=null;return{setReversed:function(nt){if(ct!==nt){let Lt=t.get("EXT_clip_control");nt?Lt.clipControlEXT(Lt.LOWER_LEFT_EXT,Lt.ZERO_TO_ONE_EXT):Lt.clipControlEXT(Lt.LOWER_LEFT_EXT,Lt.NEGATIVE_ONE_TO_ONE_EXT),ct=nt;let wt=pt;pt=null,this.setClear(wt)}},getReversed:function(){return ct},setTest:function(nt){nt?et(e.DEPTH_TEST):yt(e.DEPTH_TEST)},setMask:function(nt){J!==nt&&!D&&(e.depthMask(nt),J=nt)},setFunc:function(nt){if(ct&&(nt=$m[nt]),lt!==nt){switch(nt){case vc:e.depthFunc(e.NEVER);break;case Sc:e.depthFunc(e.ALWAYS);break;case Mc:e.depthFunc(e.LESS);break;case Yr:e.depthFunc(e.LEQUAL);break;case bc:e.depthFunc(e.EQUAL);break;case Ec:e.depthFunc(e.GEQUAL);break;case Ac:e.depthFunc(e.GREATER);break;case Tc:e.depthFunc(e.NOTEQUAL);break;default:e.depthFunc(e.LEQUAL)}lt=nt}},setLocked:function(nt){D=nt},setClear:function(nt){pt!==nt&&(pt=nt,ct&&(nt=1-nt),e.clearDepth(nt))},reset:function(){D=!1,J=null,lt=null,pt=null,ct=!1}}}function s(){let D=!1,ct=null,J=null,lt=null,pt=null,nt=null,Lt=null,wt=null,Me=null;return{setTest:function(fe){D||(fe?et(e.STENCIL_TEST):yt(e.STENCIL_TEST))},setMask:function(fe){ct!==fe&&!D&&(e.stencilMask(fe),ct=fe)},setFunc:function(fe,ui,Ti){(J!==fe||lt!==ui||pt!==Ti)&&(e.stencilFunc(fe,ui,Ti),J=fe,lt=ui,pt=Ti)},setOp:function(fe,ui,Ti){(nt!==fe||Lt!==ui||wt!==Ti)&&(e.stencilOp(fe,ui,Ti),nt=fe,Lt=ui,wt=Ti)},setLocked:function(fe){D=fe},setClear:function(fe){Me!==fe&&(e.clearStencil(fe),Me=fe)},reset:function(){D=!1,ct=null,J=null,lt=null,pt=null,nt=null,Lt=null,wt=null,Me=null}}}let r=new n,o=new i,a=new s,c=new WeakMap,l=new WeakMap,h={},d={},u={},f=new WeakMap,g=[],_=null,p=!1,m=null,M=null,A=null,v=null,E=null,b=null,w=null,y=new Ft(0,0,0),T=0,C=!1,P=null,U=null,O=null,I=null,F=null,W=e.getParameter(e.MAX_COMBINED_TEXTURE_IMAGE_UNITS),$=!1,tt=0,X=e.getParameter(e.VERSION);X.indexOf("WebGL")!==-1?(tt=parseFloat(/^WebGL (\d)/.exec(X)[1]),$=tt>=1):X.indexOf("OpenGL ES")!==-1&&(tt=parseFloat(/^OpenGL ES (\d)/.exec(X)[1]),$=tt>=2);let j=null,Y={},Mt=e.getParameter(e.SCISSOR_BOX),St=e.getParameter(e.VIEWPORT),he=new Pe().fromArray(Mt),Kt=new Pe().fromArray(St);function ue(D,ct,J,lt){let pt=new Uint8Array(4),nt=e.createTexture();e.bindTexture(D,nt),e.texParameteri(D,e.TEXTURE_MIN_FILTER,e.NEAREST),e.texParameteri(D,e.TEXTURE_MAG_FILTER,e.NEAREST);for(let Lt=0;Lt<J;Lt++)D===e.TEXTURE_3D||D===e.TEXTURE_2D_ARRAY?e.texImage3D(ct,0,e.RGBA,1,1,lt,0,e.RGBA,e.UNSIGNED_BYTE,pt):e.texImage2D(ct+Lt,0,e.RGBA,1,1,0,e.RGBA,e.UNSIGNED_BYTE,pt);return nt}let K={};K[e.TEXTURE_2D]=ue(e.TEXTURE_2D,e.TEXTURE_2D,1),K[e.TEXTURE_CUBE_MAP]=ue(e.TEXTURE_CUBE_MAP,e.TEXTURE_CUBE_MAP_POSITIVE_X,6),K[e.TEXTURE_2D_ARRAY]=ue(e.TEXTURE_2D_ARRAY,e.TEXTURE_2D_ARRAY,1,1),K[e.TEXTURE_3D]=ue(e.TEXTURE_3D,e.TEXTURE_3D,1,1),r.setClear(0,0,0,1),o.setClear(1),a.setClear(0),et(e.DEPTH_TEST),o.setFunc(Yr),Jt(!1),Ce(zu),et(e.CULL_FACE),ae(Ii);function et(D){h[D]!==!0&&(e.enable(D),h[D]=!0)}function yt(D){h[D]!==!1&&(e.disable(D),h[D]=!1)}function Gt(D,ct){return u[D]!==ct?(e.bindFramebuffer(D,ct),u[D]=ct,D===e.DRAW_FRAMEBUFFER&&(u[e.FRAMEBUFFER]=ct),D===e.FRAMEBUFFER&&(u[e.DRAW_FRAMEBUFFER]=ct),!0):!1}function _t(D,ct){let J=g,lt=!1;if(D){J=f.get(ct),J===void 0&&(J=[],f.set(ct,J));let pt=D.textures;if(J.length!==pt.length||J[0]!==e.COLOR_ATTACHMENT0){for(let nt=0,Lt=pt.length;nt<Lt;nt++)J[nt]=e.COLOR_ATTACHMENT0+nt;J.length=pt.length,lt=!0}}else J[0]!==e.BACK&&(J[0]=e.BACK,lt=!0);lt&&e.drawBuffers(J)}function qt(D){return _!==D?(e.useProgram(D),_=D,!0):!1}let Qe={[sr]:e.FUNC_ADD,[pm]:e.FUNC_SUBTRACT,[mm]:e.FUNC_REVERSE_SUBTRACT};Qe[gm]=e.MIN,Qe[_m]=e.MAX;let Zt={[xm]:e.ZERO,[ym]:e.ONE,[vm]:e.SRC_COLOR,[Wu]:e.SRC_ALPHA,[Tm]:e.SRC_ALPHA_SATURATE,[Em]:e.DST_COLOR,[Mm]:e.DST_ALPHA,[Sm]:e.ONE_MINUS_SRC_COLOR,[Xu]:e.ONE_MINUS_SRC_ALPHA,[Am]:e.ONE_MINUS_DST_COLOR,[bm]:e.ONE_MINUS_DST_ALPHA,[wm]:e.CONSTANT_COLOR,[Rm]:e.ONE_MINUS_CONSTANT_COLOR,[Cm]:e.CONSTANT_ALPHA,[Im]:e.ONE_MINUS_CONSTANT_ALPHA};function ae(D,ct,J,lt,pt,nt,Lt,wt,Me,fe){if(D===Ii){p===!0&&(yt(e.BLEND),p=!1);return}if(p===!1&&(et(e.BLEND),p=!0),D!==fm){if(D!==m||fe!==C){if((M!==sr||E!==sr)&&(e.blendEquation(e.FUNC_ADD),M=sr,E=sr),fe)switch(D){case ro:e.blendFuncSeparate(e.ONE,e.ONE_MINUS_SRC_ALPHA,e.ONE,e.ONE_MINUS_SRC_ALPHA);break;case Gu:e.blendFunc(e.ONE,e.ONE);break;case Vu:e.blendFuncSeparate(e.ZERO,e.ONE_MINUS_SRC_COLOR,e.ZERO,e.ONE);break;case Hu:e.blendFuncSeparate(e.DST_COLOR,e.ONE_MINUS_SRC_ALPHA,e.ZERO,e.ONE);break;default:Bt("WebGLState: Invalid blending: ",D);break}else switch(D){case ro:e.blendFuncSeparate(e.SRC_ALPHA,e.ONE_MINUS_SRC_ALPHA,e.ONE,e.ONE_MINUS_SRC_ALPHA);break;case Gu:e.blendFuncSeparate(e.SRC_ALPHA,e.ONE,e.ONE,e.ONE);break;case Vu:Bt("WebGLState: SubtractiveBlending requires material.premultipliedAlpha = true");break;case Hu:Bt("WebGLState: MultiplyBlending requires material.premultipliedAlpha = true");break;default:Bt("WebGLState: Invalid blending: ",D);break}A=null,v=null,b=null,w=null,y.set(0,0,0),T=0,m=D,C=fe}return}pt=pt||ct,nt=nt||J,Lt=Lt||lt,(ct!==M||pt!==E)&&(e.blendEquationSeparate(Qe[ct],Qe[pt]),M=ct,E=pt),(J!==A||lt!==v||nt!==b||Lt!==w)&&(e.blendFuncSeparate(Zt[J],Zt[lt],Zt[nt],Zt[Lt]),A=J,v=lt,b=nt,w=Lt),(wt.equals(y)===!1||Me!==T)&&(e.blendColor(wt.r,wt.g,wt.b,Me),y.copy(wt),T=Me),m=D,C=!1}function Se(D,ct){D.side===ni?yt(e.CULL_FACE):et(e.CULL_FACE);let J=D.side===Tn;ct&&(J=!J),Jt(J),D.blending===ro&&D.transparent===!1?ae(Ii):ae(D.blending,D.blendEquation,D.blendSrc,D.blendDst,D.blendEquationAlpha,D.blendSrcAlpha,D.blendDstAlpha,D.blendColor,D.blendAlpha,D.premultipliedAlpha),o.setFunc(D.depthFunc),o.setTest(D.depthTest),o.setMask(D.depthWrite),r.setMask(D.colorWrite);let lt=D.stencilWrite;a.setTest(lt),lt&&(a.setMask(D.stencilWriteMask),a.setFunc(D.stencilFunc,D.stencilRef,D.stencilFuncMask),a.setOp(D.stencilFail,D.stencilZFail,D.stencilZPass)),Cn(D.polygonOffset,D.polygonOffsetFactor,D.polygonOffsetUnits),D.alphaToCoverage===!0?et(e.SAMPLE_ALPHA_TO_COVERAGE):yt(e.SAMPLE_ALPHA_TO_COVERAGE)}function Jt(D){P!==D&&(D?e.frontFace(e.CW):e.frontFace(e.CCW),P=D)}function Ce(D){D!==hm?(et(e.CULL_FACE),D!==U&&(D===zu?e.cullFace(e.BACK):D===um?e.cullFace(e.FRONT):e.cullFace(e.FRONT_AND_BACK))):yt(e.CULL_FACE),U=D}function on(D){D!==O&&($&&e.lineWidth(D),O=D)}function Cn(D,ct,J){D?(et(e.POLYGON_OFFSET_FILL),(I!==ct||F!==J)&&(I=ct,F=J,o.getReversed()&&(ct=-ct),e.polygonOffset(ct,J))):yt(e.POLYGON_OFFSET_FILL)}function De(D){D?et(e.SCISSOR_TEST):yt(e.SCISSOR_TEST)}function Ye(D){D===void 0&&(D=e.TEXTURE0+W-1),j!==D&&(e.activeTexture(D),j=D)}function N(D,ct,J){J===void 0&&(j===null?J=e.TEXTURE0+W-1:J=j);let lt=Y[J];lt===void 0&&(lt={type:void 0,texture:void 0},Y[J]=lt),(lt.type!==D||lt.texture!==ct)&&(j!==J&&(e.activeTexture(J),j=J),e.bindTexture(D,ct||K[D]),lt.type=D,lt.texture=ct)}function mn(){let D=Y[j];D!==void 0&&D.type!==void 0&&(e.bindTexture(D.type,null),D.type=void 0,D.texture=void 0)}function ge(){try{e.compressedTexImage2D(...arguments)}catch(D){Bt("WebGLState:",D)}}function R(){try{e.compressedTexImage3D(...arguments)}catch(D){Bt("WebGLState:",D)}}function x(){try{e.texSubImage2D(...arguments)}catch(D){Bt("WebGLState:",D)}}function B(){try{e.texSubImage3D(...arguments)}catch(D){Bt("WebGLState:",D)}}function V(){try{e.compressedTexSubImage2D(...arguments)}catch(D){Bt("WebGLState:",D)}}function q(){try{e.compressedTexSubImage3D(...arguments)}catch(D){Bt("WebGLState:",D)}}function it(){try{e.texStorage2D(...arguments)}catch(D){Bt("WebGLState:",D)}}function rt(){try{e.texStorage3D(...arguments)}catch(D){Bt("WebGLState:",D)}}function Z(){try{e.texImage2D(...arguments)}catch(D){Bt("WebGLState:",D)}}function Q(){try{e.texImage3D(...arguments)}catch(D){Bt("WebGLState:",D)}}function ot(D){return d[D]!==void 0?d[D]:e.getParameter(D)}function Ct(D,ct){d[D]!==ct&&(e.pixelStorei(D,ct),d[D]=ct)}function ht(D){he.equals(D)===!1&&(e.scissor(D.x,D.y,D.z,D.w),he.copy(D))}function at(D){Kt.equals(D)===!1&&(e.viewport(D.x,D.y,D.z,D.w),Kt.copy(D))}function It(D,ct){let J=l.get(ct);J===void 0&&(J=new WeakMap,l.set(ct,J));let lt=J.get(D);lt===void 0&&(lt=e.getUniformBlockIndex(ct,D.name),J.set(D,lt))}function Ut(D,ct){let lt=l.get(ct).get(D);c.get(ct)!==lt&&(e.uniformBlockBinding(ct,lt,D.__bindingPointIndex),c.set(ct,lt))}function Ht(){e.disable(e.BLEND),e.disable(e.CULL_FACE),e.disable(e.DEPTH_TEST),e.disable(e.POLYGON_OFFSET_FILL),e.disable(e.SCISSOR_TEST),e.disable(e.STENCIL_TEST),e.disable(e.SAMPLE_ALPHA_TO_COVERAGE),e.blendEquation(e.FUNC_ADD),e.blendFunc(e.ONE,e.ZERO),e.blendFuncSeparate(e.ONE,e.ZERO,e.ONE,e.ZERO),e.blendColor(0,0,0,0),e.colorMask(!0,!0,!0,!0),e.clearColor(0,0,0,0),e.depthMask(!0),e.depthFunc(e.LESS),o.setReversed(!1),e.clearDepth(1),e.stencilMask(4294967295),e.stencilFunc(e.ALWAYS,0,4294967295),e.stencilOp(e.KEEP,e.KEEP,e.KEEP),e.clearStencil(0),e.cullFace(e.BACK),e.frontFace(e.CCW),e.polygonOffset(0,0),e.activeTexture(e.TEXTURE0),e.bindFramebuffer(e.FRAMEBUFFER,null),e.bindFramebuffer(e.DRAW_FRAMEBUFFER,null),e.bindFramebuffer(e.READ_FRAMEBUFFER,null),e.useProgram(null),e.lineWidth(1),e.scissor(0,0,e.canvas.width,e.canvas.height),e.viewport(0,0,e.canvas.width,e.canvas.height),e.pixelStorei(e.PACK_ALIGNMENT,4),e.pixelStorei(e.UNPACK_ALIGNMENT,4),e.pixelStorei(e.UNPACK_FLIP_Y_WEBGL,!1),e.pixelStorei(e.UNPACK_PREMULTIPLY_ALPHA_WEBGL,!1),e.pixelStorei(e.UNPACK_COLORSPACE_CONVERSION_WEBGL,e.BROWSER_DEFAULT_WEBGL),e.pixelStorei(e.PACK_ROW_LENGTH,0),e.pixelStorei(e.PACK_SKIP_PIXELS,0),e.pixelStorei(e.PACK_SKIP_ROWS,0),e.pixelStorei(e.UNPACK_ROW_LENGTH,0),e.pixelStorei(e.UNPACK_IMAGE_HEIGHT,0),e.pixelStorei(e.UNPACK_SKIP_PIXELS,0),e.pixelStorei(e.UNPACK_SKIP_ROWS,0),e.pixelStorei(e.UNPACK_SKIP_IMAGES,0),h={},d={},j=null,Y={},u={},f=new WeakMap,g=[],_=null,p=!1,m=null,M=null,A=null,v=null,E=null,b=null,w=null,y=new Ft(0,0,0),T=0,C=!1,P=null,U=null,O=null,I=null,F=null,he.set(0,0,e.canvas.width,e.canvas.height),Kt.set(0,0,e.canvas.width,e.canvas.height),r.reset(),o.reset(),a.reset()}return{buffers:{color:r,depth:o,stencil:a},enable:et,disable:yt,bindFramebuffer:Gt,drawBuffers:_t,useProgram:qt,setBlending:ae,setMaterial:Se,setFlipSided:Jt,setCullFace:Ce,setLineWidth:on,setPolygonOffset:Cn,setScissorTest:De,activeTexture:Ye,bindTexture:N,unbindTexture:mn,compressedTexImage2D:ge,compressedTexImage3D:R,texImage2D:Z,texImage3D:Q,pixelStorei:Ct,getParameter:ot,updateUBOMapping:It,uniformBlockBinding:Ut,texStorage2D:it,texStorage3D:rt,texSubImage2D:x,texSubImage3D:B,compressedTexSubImage2D:V,compressedTexSubImage3D:q,scissor:ht,viewport:at,reset:Ht}}function Ib(e,t,n,i,s,r,o){let a=t.has("WEBGL_multisampled_render_to_texture")?t.get("WEBGL_multisampled_render_to_texture"):null,c=typeof navigator>"u"?!1:/OculusBrowser/g.test(navigator.userAgent),l=new kt,h=new WeakMap,d=new Set,u,f=new WeakMap,g=!1;try{g=typeof OffscreenCanvas<"u"&&new OffscreenCanvas(1,1).getContext("2d")!==null}catch{}function _(R,x){return g?new OffscreenCanvas(R,x):Ko("canvas")}function p(R,x,B){let V=1,q=ge(R);if((q.width>B||q.height>B)&&(V=B/Math.max(q.width,q.height)),V<1)if(typeof HTMLImageElement<"u"&&R instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&R instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&R instanceof ImageBitmap||typeof VideoFrame<"u"&&R instanceof VideoFrame){let it=Math.floor(V*q.width),rt=Math.floor(V*q.height);u===void 0&&(u=_(it,rt));let Z=x?_(it,rt):u;return Z.width=it,Z.height=rt,Z.getContext("2d").drawImage(R,0,0,it,rt),Ot("WebGLRenderer: Texture has been resized from ("+q.width+"x"+q.height+") to ("+it+"x"+rt+")."),Z}else return"data"in R&&Ot("WebGLRenderer: Image in DataTexture is too big ("+q.width+"x"+q.height+")."),R;return R}function m(R){return R.generateMipmaps}function M(R){e.generateMipmap(R)}function A(R){return R.isWebGLCubeRenderTarget?e.TEXTURE_CUBE_MAP:R.isWebGL3DRenderTarget?e.TEXTURE_3D:R.isWebGLArrayRenderTarget||R.isCompressedArrayTexture?e.TEXTURE_2D_ARRAY:e.TEXTURE_2D}function v(R,x,B,V,q,it=!1){if(R!==null){if(e[R]!==void 0)return e[R];Ot("WebGLRenderer: Attempt to use non-existing WebGL internal format '"+R+"'")}let rt;V&&(rt=t.get("EXT_texture_norm16"),rt||Ot("WebGLRenderer: Unable to use normalized textures without EXT_texture_norm16 extension"));let Z=x;if(x===e.RED&&(B===e.FLOAT&&(Z=e.R32F),B===e.HALF_FLOAT&&(Z=e.R16F),B===e.UNSIGNED_BYTE&&(Z=e.R8),B===e.UNSIGNED_SHORT&&rt&&(Z=rt.R16_EXT),B===e.SHORT&&rt&&(Z=rt.R16_SNORM_EXT)),x===e.RED_INTEGER&&(B===e.UNSIGNED_BYTE&&(Z=e.R8UI),B===e.UNSIGNED_SHORT&&(Z=e.R16UI),B===e.UNSIGNED_INT&&(Z=e.R32UI),B===e.BYTE&&(Z=e.R8I),B===e.SHORT&&(Z=e.R16I),B===e.INT&&(Z=e.R32I)),x===e.RG&&(B===e.FLOAT&&(Z=e.RG32F),B===e.HALF_FLOAT&&(Z=e.RG16F),B===e.UNSIGNED_BYTE&&(Z=e.RG8),B===e.UNSIGNED_SHORT&&rt&&(Z=rt.RG16_EXT),B===e.SHORT&&rt&&(Z=rt.RG16_SNORM_EXT)),x===e.RG_INTEGER&&(B===e.UNSIGNED_BYTE&&(Z=e.RG8UI),B===e.UNSIGNED_SHORT&&(Z=e.RG16UI),B===e.UNSIGNED_INT&&(Z=e.RG32UI),B===e.BYTE&&(Z=e.RG8I),B===e.SHORT&&(Z=e.RG16I),B===e.INT&&(Z=e.RG32I)),x===e.RGB_INTEGER&&(B===e.UNSIGNED_BYTE&&(Z=e.RGB8UI),B===e.UNSIGNED_SHORT&&(Z=e.RGB16UI),B===e.UNSIGNED_INT&&(Z=e.RGB32UI),B===e.BYTE&&(Z=e.RGB8I),B===e.SHORT&&(Z=e.RGB16I),B===e.INT&&(Z=e.RGB32I)),x===e.RGBA_INTEGER&&(B===e.UNSIGNED_BYTE&&(Z=e.RGBA8UI),B===e.UNSIGNED_SHORT&&(Z=e.RGBA16UI),B===e.UNSIGNED_INT&&(Z=e.RGBA32UI),B===e.BYTE&&(Z=e.RGBA8I),B===e.SHORT&&(Z=e.RGBA16I),B===e.INT&&(Z=e.RGBA32I)),x===e.RGB&&(B===e.UNSIGNED_SHORT&&rt&&(Z=rt.RGB16_EXT),B===e.SHORT&&rt&&(Z=rt.RGB16_SNORM_EXT),B===e.UNSIGNED_INT_5_9_9_9_REV&&(Z=e.RGB9_E5),B===e.UNSIGNED_INT_10F_11F_11F_REV&&(Z=e.R11F_G11F_B10F)),x===e.RGBA){let Q=it?qo:Qt.getTransfer(q);B===e.FLOAT&&(Z=e.RGBA32F),B===e.HALF_FLOAT&&(Z=e.RGBA16F),B===e.UNSIGNED_BYTE&&(Z=Q===me?e.SRGB8_ALPHA8:e.RGBA8),B===e.UNSIGNED_SHORT&&rt&&(Z=rt.RGBA16_EXT),B===e.SHORT&&rt&&(Z=rt.RGBA16_SNORM_EXT),B===e.UNSIGNED_SHORT_4_4_4_4&&(Z=e.RGBA4),B===e.UNSIGNED_SHORT_5_5_5_1&&(Z=e.RGB5_A1)}return(Z===e.R16F||Z===e.R32F||Z===e.RG16F||Z===e.RG32F||Z===e.RGBA16F||Z===e.RGBA32F)&&t.get("EXT_color_buffer_float"),Z}function E(R,x){let B;return R?x===null||x===xi||x===ao?B=e.DEPTH24_STENCIL8:x===yi?B=e.DEPTH32F_STENCIL8:x===oo&&(B=e.DEPTH24_STENCIL8,Ot("DepthTexture: 16 bit depth attachment is not supported with stencil. Using 24-bit attachment.")):x===null||x===xi||x===ao?B=e.DEPTH_COMPONENT24:x===yi?B=e.DEPTH_COMPONENT32F:x===oo&&(B=e.DEPTH_COMPONENT16),B}function b(R,x){return m(R)===!0||R.isFramebufferTexture&&R.minFilter!==cn&&R.minFilter!==un?Math.log2(Math.max(x.width,x.height))+1:R.mipmaps!==void 0&&R.mipmaps.length>0?R.mipmaps.length:R.isCompressedTexture&&Array.isArray(R.image)?x.mipmaps.length:1}function w(R){let x=R.target;x.removeEventListener("dispose",w),T(x),x.isVideoTexture&&h.delete(x),x.isHTMLTexture&&d.delete(x)}function y(R){let x=R.target;x.removeEventListener("dispose",y),P(x)}function T(R){let x=i.get(R);if(x.__webglInit===void 0)return;let B=R.source,V=f.get(B);if(V){let q=V[x.__cacheKey];q.usedTimes--,q.usedTimes===0&&C(R),Object.keys(V).length===0&&f.delete(B)}i.remove(R)}function C(R){let x=i.get(R);e.deleteTexture(x.__webglTexture);let B=R.source,V=f.get(B);delete V[x.__cacheKey],o.memory.textures--}function P(R){let x=i.get(R);if(R.depthTexture&&(R.depthTexture.dispose(),i.remove(R.depthTexture)),R.isWebGLCubeRenderTarget)for(let V=0;V<6;V++){if(Array.isArray(x.__webglFramebuffer[V]))for(let q=0;q<x.__webglFramebuffer[V].length;q++)e.deleteFramebuffer(x.__webglFramebuffer[V][q]);else e.deleteFramebuffer(x.__webglFramebuffer[V]);x.__webglDepthbuffer&&e.deleteRenderbuffer(x.__webglDepthbuffer[V])}else{if(Array.isArray(x.__webglFramebuffer))for(let V=0;V<x.__webglFramebuffer.length;V++)e.deleteFramebuffer(x.__webglFramebuffer[V]);else e.deleteFramebuffer(x.__webglFramebuffer);if(x.__webglDepthbuffer&&e.deleteRenderbuffer(x.__webglDepthbuffer),x.__webglMultisampledFramebuffer&&e.deleteFramebuffer(x.__webglMultisampledFramebuffer),x.__webglColorRenderbuffer)for(let V=0;V<x.__webglColorRenderbuffer.length;V++)x.__webglColorRenderbuffer[V]&&e.deleteRenderbuffer(x.__webglColorRenderbuffer[V]);x.__webglDepthRenderbuffer&&e.deleteRenderbuffer(x.__webglDepthRenderbuffer)}let B=R.textures;for(let V=0,q=B.length;V<q;V++){let it=i.get(B[V]);it.__webglTexture&&(e.deleteTexture(it.__webglTexture),o.memory.textures--),i.remove(B[V])}i.remove(R)}let U=0;function O(){U=0}function I(){return U}function F(R){U=R}function W(){let R=U;return R>=s.maxTextures&&Ot("WebGLTextures: Trying to use "+(R+1)+" texture units while this GPU supports only "+s.maxTextures),U+=1,R}function $(R){let x=[];return x.push(R.wrapS),x.push(R.wrapT),x.push(R.wrapR||0),x.push(R.magFilter),x.push(R.minFilter),x.push(R.anisotropy),x.push(R.internalFormat),x.push(R.format),x.push(R.type),x.push(R.generateMipmaps),x.push(R.premultiplyAlpha),x.push(R.flipY),x.push(R.unpackAlignment),x.push(R.colorSpace),x.join()}function tt(R,x){let B=i.get(R);if(R.isVideoTexture&&N(R),R.isRenderTargetTexture===!1&&R.isExternalTexture!==!0&&R.version>0&&B.__version!==R.version){let V=R.image;if(V===null)Ot("WebGLRenderer: Texture marked for update but no image data found.");else if(V.complete===!1)Ot("WebGLRenderer: Texture marked for update but image is incomplete");else{yt(B,R,x);return}}else R.isExternalTexture&&(B.__webglTexture=R.sourceTexture?R.sourceTexture:null);n.bindTexture(e.TEXTURE_2D,B.__webglTexture,e.TEXTURE0+x)}function X(R,x){let B=i.get(R);if(R.isRenderTargetTexture===!1&&R.version>0&&B.__version!==R.version){yt(B,R,x);return}else R.isExternalTexture&&(B.__webglTexture=R.sourceTexture?R.sourceTexture:null);n.bindTexture(e.TEXTURE_2D_ARRAY,B.__webglTexture,e.TEXTURE0+x)}function j(R,x){let B=i.get(R);if(R.isRenderTargetTexture===!1&&R.version>0&&B.__version!==R.version){yt(B,R,x);return}n.bindTexture(e.TEXTURE_3D,B.__webglTexture,e.TEXTURE0+x)}function Y(R,x){let B=i.get(R);if(R.isCubeDepthTexture!==!0&&R.version>0&&B.__version!==R.version){Gt(B,R,x);return}n.bindTexture(e.TEXTURE_CUBE_MAP,B.__webglTexture,e.TEXTURE0+x)}let Mt={[wc]:e.REPEAT,[Hn]:e.CLAMP_TO_EDGE,[Rc]:e.MIRRORED_REPEAT},St={[cn]:e.NEAREST,[Dm]:e.NEAREST_MIPMAP_NEAREST,[ua]:e.NEAREST_MIPMAP_LINEAR,[un]:e.LINEAR,[el]:e.LINEAR_MIPMAP_NEAREST,[Pi]:e.LINEAR_MIPMAP_LINEAR},he={[Om]:e.NEVER,[Vm]:e.ALWAYS,[Bm]:e.LESS,[kl]:e.LEQUAL,[km]:e.EQUAL,[zl]:e.GEQUAL,[zm]:e.GREATER,[Gm]:e.NOTEQUAL};function Kt(R,x){if(x.type===yi&&t.has("OES_texture_float_linear")===!1&&(x.magFilter===un||x.magFilter===el||x.magFilter===ua||x.magFilter===Pi||x.minFilter===un||x.minFilter===el||x.minFilter===ua||x.minFilter===Pi)&&Ot("WebGLRenderer: Unable to use linear filtering with floating point textures. OES_texture_float_linear not supported on this device."),e.texParameteri(R,e.TEXTURE_WRAP_S,Mt[x.wrapS]),e.texParameteri(R,e.TEXTURE_WRAP_T,Mt[x.wrapT]),(R===e.TEXTURE_3D||R===e.TEXTURE_2D_ARRAY)&&e.texParameteri(R,e.TEXTURE_WRAP_R,Mt[x.wrapR]),e.texParameteri(R,e.TEXTURE_MAG_FILTER,St[x.magFilter]),e.texParameteri(R,e.TEXTURE_MIN_FILTER,St[x.minFilter]),x.compareFunction&&(e.texParameteri(R,e.TEXTURE_COMPARE_MODE,e.COMPARE_REF_TO_TEXTURE),e.texParameteri(R,e.TEXTURE_COMPARE_FUNC,he[x.compareFunction])),t.has("EXT_texture_filter_anisotropic")===!0){if(x.magFilter===cn||x.minFilter!==ua&&x.minFilter!==Pi||x.type===yi&&t.has("OES_texture_float_linear")===!1)return;if(x.anisotropy>1||i.get(x).__currentAnisotropy){let B=t.get("EXT_texture_filter_anisotropic");e.texParameterf(R,B.TEXTURE_MAX_ANISOTROPY_EXT,Math.min(x.anisotropy,s.getMaxAnisotropy())),i.get(x).__currentAnisotropy=x.anisotropy}}}function ue(R,x){let B=!1;R.__webglInit===void 0&&(R.__webglInit=!0,x.addEventListener("dispose",w));let V=x.source,q=f.get(V);q===void 0&&(q={},f.set(V,q));let it=$(x);if(it!==R.__cacheKey){q[it]===void 0&&(q[it]={texture:e.createTexture(),usedTimes:0},o.memory.textures++,B=!0),q[it].usedTimes++;let rt=q[R.__cacheKey];rt!==void 0&&(q[R.__cacheKey].usedTimes--,rt.usedTimes===0&&C(x)),R.__cacheKey=it,R.__webglTexture=q[it].texture}return B}function K(R,x,B){return Math.floor(Math.floor(R/B)/x)}function et(R,x,B,V){let it=R.updateRanges;if(it.length===0)n.texSubImage2D(e.TEXTURE_2D,0,0,0,x.width,x.height,B,V,x.data);else{it.sort((Ct,ht)=>Ct.start-ht.start);let rt=0;for(let Ct=1;Ct<it.length;Ct++){let ht=it[rt],at=it[Ct],It=ht.start+ht.count,Ut=K(at.start,x.width,4),Ht=K(ht.start,x.width,4);at.start<=It+1&&Ut===Ht&&K(at.start+at.count-1,x.width,4)===Ut?ht.count=Math.max(ht.count,at.start+at.count-ht.start):(++rt,it[rt]=at)}it.length=rt+1;let Z=n.getParameter(e.UNPACK_ROW_LENGTH),Q=n.getParameter(e.UNPACK_SKIP_PIXELS),ot=n.getParameter(e.UNPACK_SKIP_ROWS);n.pixelStorei(e.UNPACK_ROW_LENGTH,x.width);for(let Ct=0,ht=it.length;Ct<ht;Ct++){let at=it[Ct],It=Math.floor(at.start/4),Ut=Math.ceil(at.count/4),Ht=It%x.width,D=Math.floor(It/x.width),ct=Ut,J=1;n.pixelStorei(e.UNPACK_SKIP_PIXELS,Ht),n.pixelStorei(e.UNPACK_SKIP_ROWS,D),n.texSubImage2D(e.TEXTURE_2D,0,Ht,D,ct,J,B,V,x.data)}R.clearUpdateRanges(),n.pixelStorei(e.UNPACK_ROW_LENGTH,Z),n.pixelStorei(e.UNPACK_SKIP_PIXELS,Q),n.pixelStorei(e.UNPACK_SKIP_ROWS,ot)}}function yt(R,x,B){let V=e.TEXTURE_2D;(x.isDataArrayTexture||x.isCompressedArrayTexture)&&(V=e.TEXTURE_2D_ARRAY),x.isData3DTexture&&(V=e.TEXTURE_3D);let q=ue(R,x),it=x.source;n.bindTexture(V,R.__webglTexture,e.TEXTURE0+B);let rt=i.get(it);if(it.version!==rt.__version||q===!0){if(n.activeTexture(e.TEXTURE0+B),(typeof ImageBitmap<"u"&&x.image instanceof ImageBitmap)===!1){let J=Qt.getPrimaries(Qt.workingColorSpace),lt=x.colorSpace===Qi?null:Qt.getPrimaries(x.colorSpace),pt=x.colorSpace===Qi||J===lt?e.NONE:e.BROWSER_DEFAULT_WEBGL;n.pixelStorei(e.UNPACK_FLIP_Y_WEBGL,x.flipY),n.pixelStorei(e.UNPACK_PREMULTIPLY_ALPHA_WEBGL,x.premultiplyAlpha),n.pixelStorei(e.UNPACK_COLORSPACE_CONVERSION_WEBGL,pt)}n.pixelStorei(e.UNPACK_ALIGNMENT,x.unpackAlignment);let Q=p(x.image,!1,s.maxTextureSize);Q=mn(x,Q);let ot=r.convert(x.format,x.colorSpace),Ct=r.convert(x.type),ht=v(x.internalFormat,ot,Ct,x.normalized,x.colorSpace,x.isVideoTexture);Kt(V,x);let at,It=x.mipmaps,Ut=x.isVideoTexture!==!0,Ht=rt.__version===void 0||q===!0,D=it.dataReady,ct=b(x,Q);if(x.isDepthTexture)ht=E(x.format===Ls,x.type),Ht&&(Ut?n.texStorage2D(e.TEXTURE_2D,1,ht,Q.width,Q.height):n.texImage2D(e.TEXTURE_2D,0,ht,Q.width,Q.height,0,ot,Ct,null));else if(x.isDataTexture)if(It.length>0){Ut&&Ht&&n.texStorage2D(e.TEXTURE_2D,ct,ht,It[0].width,It[0].height);for(let J=0,lt=It.length;J<lt;J++)at=It[J],Ut?D&&n.texSubImage2D(e.TEXTURE_2D,J,0,0,at.width,at.height,ot,Ct,at.data):n.texImage2D(e.TEXTURE_2D,J,ht,at.width,at.height,0,ot,Ct,at.data);x.generateMipmaps=!1}else Ut?(Ht&&n.texStorage2D(e.TEXTURE_2D,ct,ht,Q.width,Q.height),D&&et(x,Q,ot,Ct)):n.texImage2D(e.TEXTURE_2D,0,ht,Q.width,Q.height,0,ot,Ct,Q.data);else if(x.isCompressedTexture)if(x.isCompressedArrayTexture){Ut&&Ht&&n.texStorage3D(e.TEXTURE_2D_ARRAY,ct,ht,It[0].width,It[0].height,Q.depth);for(let J=0,lt=It.length;J<lt;J++)if(at=It[J],x.format!==ii)if(ot!==null)if(Ut){if(D)if(x.layerUpdates.size>0){let pt=fd(at.width,at.height,x.format,x.type);for(let nt of x.layerUpdates){let Lt=at.data.subarray(nt*pt/at.data.BYTES_PER_ELEMENT,(nt+1)*pt/at.data.BYTES_PER_ELEMENT);n.compressedTexSubImage3D(e.TEXTURE_2D_ARRAY,J,0,0,nt,at.width,at.height,1,ot,Lt)}}else n.compressedTexSubImage3D(e.TEXTURE_2D_ARRAY,J,0,0,0,at.width,at.height,Q.depth,ot,at.data)}else n.compressedTexImage3D(e.TEXTURE_2D_ARRAY,J,ht,at.width,at.height,Q.depth,0,at.data,0,0);else Ot("WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()");else Ut?D&&n.texSubImage3D(e.TEXTURE_2D_ARRAY,J,0,0,0,at.width,at.height,Q.depth,ot,Ct,at.data):n.texImage3D(e.TEXTURE_2D_ARRAY,J,ht,at.width,at.height,Q.depth,0,ot,Ct,at.data);x.layerUpdates.size>0&&x.clearLayerUpdates()}else{Ut&&Ht&&n.texStorage2D(e.TEXTURE_2D,ct,ht,It[0].width,It[0].height);for(let J=0,lt=It.length;J<lt;J++)at=It[J],x.format!==ii?ot!==null?Ut?D&&n.compressedTexSubImage2D(e.TEXTURE_2D,J,0,0,at.width,at.height,ot,at.data):n.compressedTexImage2D(e.TEXTURE_2D,J,ht,at.width,at.height,0,at.data):Ot("WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()"):Ut?D&&n.texSubImage2D(e.TEXTURE_2D,J,0,0,at.width,at.height,ot,Ct,at.data):n.texImage2D(e.TEXTURE_2D,J,ht,at.width,at.height,0,ot,Ct,at.data)}else if(x.isDataArrayTexture)if(Ut){if(Ht&&n.texStorage3D(e.TEXTURE_2D_ARRAY,ct,ht,Q.width,Q.height,Q.depth),D)if(x.layerUpdates.size>0){let J=fd(Q.width,Q.height,x.format,x.type);for(let lt of x.layerUpdates){let pt=Q.data.subarray(lt*J/Q.data.BYTES_PER_ELEMENT,(lt+1)*J/Q.data.BYTES_PER_ELEMENT);n.texSubImage3D(e.TEXTURE_2D_ARRAY,0,0,0,lt,Q.width,Q.height,1,ot,Ct,pt)}x.clearLayerUpdates()}else n.texSubImage3D(e.TEXTURE_2D_ARRAY,0,0,0,0,Q.width,Q.height,Q.depth,ot,Ct,Q.data)}else n.texImage3D(e.TEXTURE_2D_ARRAY,0,ht,Q.width,Q.height,Q.depth,0,ot,Ct,Q.data);else if(x.isData3DTexture)Ut?(Ht&&n.texStorage3D(e.TEXTURE_3D,ct,ht,Q.width,Q.height,Q.depth),D&&n.texSubImage3D(e.TEXTURE_3D,0,0,0,0,Q.width,Q.height,Q.depth,ot,Ct,Q.data)):n.texImage3D(e.TEXTURE_3D,0,ht,Q.width,Q.height,Q.depth,0,ot,Ct,Q.data);else if(x.isFramebufferTexture){if(Ht)if(Ut)n.texStorage2D(e.TEXTURE_2D,ct,ht,Q.width,Q.height);else{let J=Q.width,lt=Q.height;for(let pt=0;pt<ct;pt++)n.texImage2D(e.TEXTURE_2D,pt,ht,J,lt,0,ot,Ct,null),J>>=1,lt>>=1}}else if(x.isHTMLTexture){if("texElementImage2D"in e){let J=e.canvas;if(J.hasAttribute("layoutsubtree")||J.setAttribute("layoutsubtree","true"),Q.parentNode!==J){J.appendChild(Q),d.add(x),J.onpaint=lt=>{let pt=lt.changedElements;for(let nt of d)pt.includes(nt.image)&&(nt.needsUpdate=!0)},J.requestPaint();return}if(e.texElementImage2D.length===3)e.texElementImage2D(e.TEXTURE_2D,e.RGBA8,Q);else{let pt=e.RGBA,nt=e.RGBA,Lt=e.UNSIGNED_BYTE;e.texElementImage2D(e.TEXTURE_2D,0,pt,nt,Lt,Q)}e.texParameteri(e.TEXTURE_2D,e.TEXTURE_MIN_FILTER,e.LINEAR),e.texParameteri(e.TEXTURE_2D,e.TEXTURE_WRAP_S,e.CLAMP_TO_EDGE),e.texParameteri(e.TEXTURE_2D,e.TEXTURE_WRAP_T,e.CLAMP_TO_EDGE)}}else if(It.length>0){if(Ut&&Ht){let J=ge(It[0]);n.texStorage2D(e.TEXTURE_2D,ct,ht,J.width,J.height)}for(let J=0,lt=It.length;J<lt;J++)at=It[J],Ut?D&&n.texSubImage2D(e.TEXTURE_2D,J,0,0,ot,Ct,at):n.texImage2D(e.TEXTURE_2D,J,ht,ot,Ct,at);x.generateMipmaps=!1}else if(Ut){if(Ht){let J=ge(Q);n.texStorage2D(e.TEXTURE_2D,ct,ht,J.width,J.height)}D&&n.texSubImage2D(e.TEXTURE_2D,0,0,0,ot,Ct,Q)}else n.texImage2D(e.TEXTURE_2D,0,ht,ot,Ct,Q);m(x)&&M(V),rt.__version=it.version,x.onUpdate&&x.onUpdate(x)}R.__version=x.version}function Gt(R,x,B){if(x.image.length!==6)return;let V=ue(R,x),q=x.source;n.bindTexture(e.TEXTURE_CUBE_MAP,R.__webglTexture,e.TEXTURE0+B);let it=i.get(q);if(q.version!==it.__version||V===!0){n.activeTexture(e.TEXTURE0+B);let rt=Qt.getPrimaries(Qt.workingColorSpace),Z=x.colorSpace===Qi?null:Qt.getPrimaries(x.colorSpace),Q=x.colorSpace===Qi||rt===Z?e.NONE:e.BROWSER_DEFAULT_WEBGL;n.pixelStorei(e.UNPACK_FLIP_Y_WEBGL,x.flipY),n.pixelStorei(e.UNPACK_PREMULTIPLY_ALPHA_WEBGL,x.premultiplyAlpha),n.pixelStorei(e.UNPACK_ALIGNMENT,x.unpackAlignment),n.pixelStorei(e.UNPACK_COLORSPACE_CONVERSION_WEBGL,Q);let ot=x.isCompressedTexture||x.image[0].isCompressedTexture,Ct=x.image[0]&&x.image[0].isDataTexture,ht=[];for(let nt=0;nt<6;nt++)!ot&&!Ct?ht[nt]=p(x.image[nt],!0,s.maxCubemapSize):ht[nt]=Ct?x.image[nt].image:x.image[nt],ht[nt]=mn(x,ht[nt]);let at=ht[0],It=r.convert(x.format,x.colorSpace),Ut=r.convert(x.type),Ht=v(x.internalFormat,It,Ut,x.normalized,x.colorSpace),D=x.isVideoTexture!==!0,ct=it.__version===void 0||V===!0,J=q.dataReady,lt=b(x,at);Kt(e.TEXTURE_CUBE_MAP,x);let pt;if(ot){D&&ct&&n.texStorage2D(e.TEXTURE_CUBE_MAP,lt,Ht,at.width,at.height);for(let nt=0;nt<6;nt++){pt=ht[nt].mipmaps;for(let Lt=0;Lt<pt.length;Lt++){let wt=pt[Lt];x.format!==ii?It!==null?D?J&&n.compressedTexSubImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,Lt,0,0,wt.width,wt.height,It,wt.data):n.compressedTexImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,Lt,Ht,wt.width,wt.height,0,wt.data):Ot("WebGLRenderer: Attempt to load unsupported compressed texture format in .setTextureCube()"):D?J&&n.texSubImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,Lt,0,0,wt.width,wt.height,It,Ut,wt.data):n.texImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,Lt,Ht,wt.width,wt.height,0,It,Ut,wt.data)}}}else{if(pt=x.mipmaps,D&&ct){pt.length>0&&lt++;let nt=ge(ht[0]);n.texStorage2D(e.TEXTURE_CUBE_MAP,lt,Ht,nt.width,nt.height)}for(let nt=0;nt<6;nt++)if(Ct){D?J&&n.texSubImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,0,0,0,ht[nt].width,ht[nt].height,It,Ut,ht[nt].data):n.texImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,0,Ht,ht[nt].width,ht[nt].height,0,It,Ut,ht[nt].data);for(let Lt=0;Lt<pt.length;Lt++){let Me=pt[Lt].image[nt].image;D?J&&n.texSubImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,Lt+1,0,0,Me.width,Me.height,It,Ut,Me.data):n.texImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,Lt+1,Ht,Me.width,Me.height,0,It,Ut,Me.data)}}else{D?J&&n.texSubImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,0,0,0,It,Ut,ht[nt]):n.texImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,0,Ht,It,Ut,ht[nt]);for(let Lt=0;Lt<pt.length;Lt++){let wt=pt[Lt];D?J&&n.texSubImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,Lt+1,0,0,It,Ut,wt.image[nt]):n.texImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+nt,Lt+1,Ht,It,Ut,wt.image[nt])}}}m(x)&&M(e.TEXTURE_CUBE_MAP),it.__version=q.version,x.onUpdate&&x.onUpdate(x)}R.__version=x.version}function _t(R,x,B,V,q,it){let rt=r.convert(B.format,B.colorSpace),Z=r.convert(B.type),Q=v(B.internalFormat,rt,Z,B.normalized,B.colorSpace),ot=i.get(x),Ct=i.get(B);if(Ct.__renderTarget=x,!ot.__hasExternalTextures){let ht=Math.max(1,x.width>>it),at=Math.max(1,x.height>>it);q===e.TEXTURE_3D||q===e.TEXTURE_2D_ARRAY?n.texImage3D(q,it,Q,ht,at,x.depth,0,rt,Z,null):n.texImage2D(q,it,Q,ht,at,0,rt,Z,null)}n.bindFramebuffer(e.FRAMEBUFFER,R),Ye(x)?a.framebufferTexture2DMultisampleEXT(e.FRAMEBUFFER,V,q,Ct.__webglTexture,0,De(x)):(q===e.TEXTURE_2D||q>=e.TEXTURE_CUBE_MAP_POSITIVE_X&&q<=e.TEXTURE_CUBE_MAP_NEGATIVE_Z)&&e.framebufferTexture2D(e.FRAMEBUFFER,V,q,Ct.__webglTexture,it),n.bindFramebuffer(e.FRAMEBUFFER,null)}function qt(R,x,B){if(e.bindRenderbuffer(e.RENDERBUFFER,R),x.depthBuffer){let V=x.depthTexture,q=V&&V.isDepthTexture?V.type:null,it=E(x.stencilBuffer,q),rt=x.stencilBuffer?e.DEPTH_STENCIL_ATTACHMENT:e.DEPTH_ATTACHMENT;Ye(x)?a.renderbufferStorageMultisampleEXT(e.RENDERBUFFER,De(x),it,x.width,x.height):B?e.renderbufferStorageMultisample(e.RENDERBUFFER,De(x),it,x.width,x.height):e.renderbufferStorage(e.RENDERBUFFER,it,x.width,x.height),e.framebufferRenderbuffer(e.FRAMEBUFFER,rt,e.RENDERBUFFER,R)}else{let V=x.textures;for(let q=0;q<V.length;q++){let it=V[q],rt=r.convert(it.format,it.colorSpace),Z=r.convert(it.type),Q=v(it.internalFormat,rt,Z,it.normalized,it.colorSpace);Ye(x)?a.renderbufferStorageMultisampleEXT(e.RENDERBUFFER,De(x),Q,x.width,x.height):B?e.renderbufferStorageMultisample(e.RENDERBUFFER,De(x),Q,x.width,x.height):e.renderbufferStorage(e.RENDERBUFFER,Q,x.width,x.height)}}e.bindRenderbuffer(e.RENDERBUFFER,null)}function Qe(R,x,B){let V=x.isWebGLCubeRenderTarget===!0;if(n.bindFramebuffer(e.FRAMEBUFFER,R),!(x.depthTexture&&x.depthTexture.isDepthTexture))throw new Error("THREE.WebGLTextures: renderTarget.depthTexture must be an instance of THREE.DepthTexture.");let q=i.get(x.depthTexture);if(q.__renderTarget=x,(!q.__webglTexture||x.depthTexture.image.width!==x.width||x.depthTexture.image.height!==x.height)&&(x.depthTexture.image.width=x.width,x.depthTexture.image.height=x.height,x.depthTexture.needsUpdate=!0),V){if(q.__webglInit===void 0&&(q.__webglInit=!0,x.depthTexture.addEventListener("dispose",w)),q.__webglTexture===void 0){q.__webglTexture=e.createTexture(),n.bindTexture(e.TEXTURE_CUBE_MAP,q.__webglTexture),Kt(e.TEXTURE_CUBE_MAP,x.depthTexture);let ot=r.convert(x.depthTexture.format),Ct=r.convert(x.depthTexture.type),ht;x.depthTexture.format===Ci?ht=e.DEPTH_COMPONENT24:x.depthTexture.format===Ls&&(ht=e.DEPTH24_STENCIL8);for(let at=0;at<6;at++)e.texImage2D(e.TEXTURE_CUBE_MAP_POSITIVE_X+at,0,ht,x.width,x.height,0,ot,Ct,null)}}else tt(x.depthTexture,0);let it=q.__webglTexture,rt=De(x),Z=V?e.TEXTURE_CUBE_MAP_POSITIVE_X+B:e.TEXTURE_2D,Q=x.depthTexture.format===Ls?e.DEPTH_STENCIL_ATTACHMENT:e.DEPTH_ATTACHMENT;if(x.depthTexture.format===Ci)Ye(x)?a.framebufferTexture2DMultisampleEXT(e.FRAMEBUFFER,Q,Z,it,0,rt):e.framebufferTexture2D(e.FRAMEBUFFER,Q,Z,it,0);else if(x.depthTexture.format===Ls)Ye(x)?a.framebufferTexture2DMultisampleEXT(e.FRAMEBUFFER,Q,Z,it,0,rt):e.framebufferTexture2D(e.FRAMEBUFFER,Q,Z,it,0);else throw new Error("THREE.WebGLTextures: Unknown depthTexture format.")}function Zt(R){let x=i.get(R),B=R.isWebGLCubeRenderTarget===!0;if(x.__boundDepthTexture!==R.depthTexture){let V=R.depthTexture;if(x.__depthDisposeCallback&&x.__depthDisposeCallback(),V){let q=()=>{delete x.__boundDepthTexture,delete x.__depthDisposeCallback,V.removeEventListener("dispose",q)};V.addEventListener("dispose",q),x.__depthDisposeCallback=q}x.__boundDepthTexture=V}if(R.depthTexture&&!x.__autoAllocateDepthBuffer)if(B)for(let V=0;V<6;V++)Qe(x.__webglFramebuffer[V],R,V);else{let V=R.texture.mipmaps;V&&V.length>0?Qe(x.__webglFramebuffer[0],R,0):Qe(x.__webglFramebuffer,R,0)}else if(B){x.__webglDepthbuffer=[];for(let V=0;V<6;V++)if(n.bindFramebuffer(e.FRAMEBUFFER,x.__webglFramebuffer[V]),x.__webglDepthbuffer[V]===void 0)x.__webglDepthbuffer[V]=e.createRenderbuffer(),qt(x.__webglDepthbuffer[V],R,!1);else{let q=R.stencilBuffer?e.DEPTH_STENCIL_ATTACHMENT:e.DEPTH_ATTACHMENT,it=x.__webglDepthbuffer[V];e.bindRenderbuffer(e.RENDERBUFFER,it),e.framebufferRenderbuffer(e.FRAMEBUFFER,q,e.RENDERBUFFER,it)}}else{let V=R.texture.mipmaps;if(V&&V.length>0?n.bindFramebuffer(e.FRAMEBUFFER,x.__webglFramebuffer[0]):n.bindFramebuffer(e.FRAMEBUFFER,x.__webglFramebuffer),x.__webglDepthbuffer===void 0)x.__webglDepthbuffer=e.createRenderbuffer(),qt(x.__webglDepthbuffer,R,!1);else{let q=R.stencilBuffer?e.DEPTH_STENCIL_ATTACHMENT:e.DEPTH_ATTACHMENT,it=x.__webglDepthbuffer;e.bindRenderbuffer(e.RENDERBUFFER,it),e.framebufferRenderbuffer(e.FRAMEBUFFER,q,e.RENDERBUFFER,it)}}n.bindFramebuffer(e.FRAMEBUFFER,null)}function ae(R,x,B){let V=i.get(R);x!==void 0&&_t(V.__webglFramebuffer,R,R.texture,e.COLOR_ATTACHMENT0,e.TEXTURE_2D,0),B!==void 0&&Zt(R)}function Se(R){let x=R.texture,B=i.get(R),V=i.get(x);R.addEventListener("dispose",y);let q=R.textures,it=R.isWebGLCubeRenderTarget===!0,rt=q.length>1;if(rt||(V.__webglTexture===void 0&&(V.__webglTexture=e.createTexture()),V.__version=x.version,o.memory.textures++),it){B.__webglFramebuffer=[];for(let Z=0;Z<6;Z++)if(x.mipmaps&&x.mipmaps.length>0){B.__webglFramebuffer[Z]=[];for(let Q=0;Q<x.mipmaps.length;Q++)B.__webglFramebuffer[Z][Q]=e.createFramebuffer()}else B.__webglFramebuffer[Z]=e.createFramebuffer()}else{if(x.mipmaps&&x.mipmaps.length>0){B.__webglFramebuffer=[];for(let Z=0;Z<x.mipmaps.length;Z++)B.__webglFramebuffer[Z]=e.createFramebuffer()}else B.__webglFramebuffer=e.createFramebuffer();if(rt)for(let Z=0,Q=q.length;Z<Q;Z++){let ot=i.get(q[Z]);ot.__webglTexture===void 0&&(ot.__webglTexture=e.createTexture(),o.memory.textures++)}if(R.samples>0&&Ye(R)===!1){B.__webglMultisampledFramebuffer=e.createFramebuffer(),B.__webglColorRenderbuffer=[],n.bindFramebuffer(e.FRAMEBUFFER,B.__webglMultisampledFramebuffer);for(let Z=0;Z<q.length;Z++){let Q=q[Z];B.__webglColorRenderbuffer[Z]=e.createRenderbuffer(),e.bindRenderbuffer(e.RENDERBUFFER,B.__webglColorRenderbuffer[Z]);let ot=r.convert(Q.format,Q.colorSpace),Ct=r.convert(Q.type),ht=v(Q.internalFormat,ot,Ct,Q.normalized,Q.colorSpace,R.isXRRenderTarget===!0),at=De(R);e.renderbufferStorageMultisample(e.RENDERBUFFER,at,ht,R.width,R.height),e.framebufferRenderbuffer(e.FRAMEBUFFER,e.COLOR_ATTACHMENT0+Z,e.RENDERBUFFER,B.__webglColorRenderbuffer[Z])}e.bindRenderbuffer(e.RENDERBUFFER,null),R.depthBuffer&&(B.__webglDepthRenderbuffer=e.createRenderbuffer(),qt(B.__webglDepthRenderbuffer,R,!0)),n.bindFramebuffer(e.FRAMEBUFFER,null)}}if(it){n.bindTexture(e.TEXTURE_CUBE_MAP,V.__webglTexture),Kt(e.TEXTURE_CUBE_MAP,x);for(let Z=0;Z<6;Z++)if(x.mipmaps&&x.mipmaps.length>0)for(let Q=0;Q<x.mipmaps.length;Q++)_t(B.__webglFramebuffer[Z][Q],R,x,e.COLOR_ATTACHMENT0,e.TEXTURE_CUBE_MAP_POSITIVE_X+Z,Q);else _t(B.__webglFramebuffer[Z],R,x,e.COLOR_ATTACHMENT0,e.TEXTURE_CUBE_MAP_POSITIVE_X+Z,0);m(x)&&M(e.TEXTURE_CUBE_MAP),n.unbindTexture()}else if(rt){for(let Z=0,Q=q.length;Z<Q;Z++){let ot=q[Z],Ct=i.get(ot),ht=e.TEXTURE_2D;(R.isWebGL3DRenderTarget||R.isWebGLArrayRenderTarget)&&(ht=R.isWebGL3DRenderTarget?e.TEXTURE_3D:e.TEXTURE_2D_ARRAY),n.bindTexture(ht,Ct.__webglTexture),Kt(ht,ot),_t(B.__webglFramebuffer,R,ot,e.COLOR_ATTACHMENT0+Z,ht,0),m(ot)&&M(ht)}n.unbindTexture()}else{let Z=e.TEXTURE_2D;if((R.isWebGL3DRenderTarget||R.isWebGLArrayRenderTarget)&&(Z=R.isWebGL3DRenderTarget?e.TEXTURE_3D:e.TEXTURE_2D_ARRAY),n.bindTexture(Z,V.__webglTexture),Kt(Z,x),x.mipmaps&&x.mipmaps.length>0)for(let Q=0;Q<x.mipmaps.length;Q++)_t(B.__webglFramebuffer[Q],R,x,e.COLOR_ATTACHMENT0,Z,Q);else _t(B.__webglFramebuffer,R,x,e.COLOR_ATTACHMENT0,Z,0);m(x)&&M(Z),n.unbindTexture()}R.depthBuffer&&Zt(R)}function Jt(R){let x=R.textures;for(let B=0,V=x.length;B<V;B++){let q=x[B];if(m(q)){let it=A(R),rt=i.get(q).__webglTexture;n.bindTexture(it,rt),M(it),n.unbindTexture()}}}let Ce=[],on=[];function Cn(R){if(R.samples>0){if(Ye(R)===!1){let x=R.textures,B=R.width,V=R.height,q=e.COLOR_BUFFER_BIT,it=R.stencilBuffer?e.DEPTH_STENCIL_ATTACHMENT:e.DEPTH_ATTACHMENT,rt=i.get(R),Z=x.length>1;if(Z)for(let ot=0;ot<x.length;ot++)n.bindFramebuffer(e.FRAMEBUFFER,rt.__webglMultisampledFramebuffer),e.framebufferRenderbuffer(e.FRAMEBUFFER,e.COLOR_ATTACHMENT0+ot,e.RENDERBUFFER,null),n.bindFramebuffer(e.FRAMEBUFFER,rt.__webglFramebuffer),e.framebufferTexture2D(e.DRAW_FRAMEBUFFER,e.COLOR_ATTACHMENT0+ot,e.TEXTURE_2D,null,0);n.bindFramebuffer(e.READ_FRAMEBUFFER,rt.__webglMultisampledFramebuffer);let Q=R.texture.mipmaps;Q&&Q.length>0?n.bindFramebuffer(e.DRAW_FRAMEBUFFER,rt.__webglFramebuffer[0]):n.bindFramebuffer(e.DRAW_FRAMEBUFFER,rt.__webglFramebuffer);for(let ot=0;ot<x.length;ot++){if(R.resolveDepthBuffer&&(R.depthBuffer&&(q|=e.DEPTH_BUFFER_BIT),R.stencilBuffer&&R.resolveStencilBuffer&&(q|=e.STENCIL_BUFFER_BIT)),Z){e.framebufferRenderbuffer(e.READ_FRAMEBUFFER,e.COLOR_ATTACHMENT0,e.RENDERBUFFER,rt.__webglColorRenderbuffer[ot]);let Ct=i.get(x[ot]).__webglTexture;e.framebufferTexture2D(e.DRAW_FRAMEBUFFER,e.COLOR_ATTACHMENT0,e.TEXTURE_2D,Ct,0)}e.blitFramebuffer(0,0,B,V,0,0,B,V,q,e.NEAREST),c===!0&&(Ce.length=0,on.length=0,Ce.push(e.COLOR_ATTACHMENT0+ot),R.depthBuffer&&R.storeMultisampledDepthBuffer===!1&&(Ce.push(it),on.push(it),e.invalidateFramebuffer(e.DRAW_FRAMEBUFFER,on)),e.invalidateFramebuffer(e.READ_FRAMEBUFFER,Ce))}if(n.bindFramebuffer(e.READ_FRAMEBUFFER,null),n.bindFramebuffer(e.DRAW_FRAMEBUFFER,null),Z)for(let ot=0;ot<x.length;ot++){n.bindFramebuffer(e.FRAMEBUFFER,rt.__webglMultisampledFramebuffer),e.framebufferRenderbuffer(e.FRAMEBUFFER,e.COLOR_ATTACHMENT0+ot,e.RENDERBUFFER,rt.__webglColorRenderbuffer[ot]);let Ct=i.get(x[ot]).__webglTexture;n.bindFramebuffer(e.FRAMEBUFFER,rt.__webglFramebuffer),e.framebufferTexture2D(e.DRAW_FRAMEBUFFER,e.COLOR_ATTACHMENT0+ot,e.TEXTURE_2D,Ct,0)}n.bindFramebuffer(e.DRAW_FRAMEBUFFER,rt.__webglMultisampledFramebuffer)}else if(R.depthBuffer&&R.storeMultisampledDepthBuffer===!1&&c){let x=R.stencilBuffer?e.DEPTH_STENCIL_ATTACHMENT:e.DEPTH_ATTACHMENT;e.invalidateFramebuffer(e.DRAW_FRAMEBUFFER,[x])}}}function De(R){return Math.min(s.maxSamples,R.samples)}function Ye(R){let x=i.get(R);return R.samples>0&&t.has("WEBGL_multisampled_render_to_texture")===!0&&x.__useRenderToTexture!==!1}function N(R){let x=o.render.frame;h.get(R)!==x&&(h.set(R,x),R.update())}function mn(R,x){let B=R.colorSpace,V=R.format,q=R.type;return R.isCompressedTexture===!0||R.isVideoTexture===!0||B!==$o&&B!==Qi&&(Qt.getTransfer(B)===me?(V!==ii||q!==Pn)&&Ot("WebGLTextures: sRGB encoded textures have to use RGBAFormat and UnsignedByteType."):Bt("WebGLTextures: Unsupported texture color space:",B)),x}function ge(R){return typeof HTMLImageElement<"u"&&R instanceof HTMLImageElement?(l.width=R.naturalWidth||R.width,l.height=R.naturalHeight||R.height):typeof VideoFrame<"u"&&R instanceof VideoFrame?(l.width=R.displayWidth,l.height=R.displayHeight):(l.width=R.width,l.height=R.height),l}this.allocateTextureUnit=W,this.resetTextureUnits=O,this.getTextureUnits=I,this.setTextureUnits=F,this.setTexture2D=tt,this.setTexture2DArray=X,this.setTexture3D=j,this.setTextureCube=Y,this.rebindTextures=ae,this.setupRenderTarget=Se,this.updateRenderTargetMipmap=Jt,this.updateMultisampleRenderTarget=Cn,this.setupDepthRenderbuffer=Zt,this.setupFrameBufferTexture=_t,this.useMultisampledRTT=Ye,this.isReversedDepthBuffer=function(){return n.buffers.depth.getReversed()}}function Pb(e,t){function n(i,s=Qi){let r,o=Qt.getTransfer(s);if(i===Pn)return e.UNSIGNED_BYTE;if(i===il)return e.UNSIGNED_SHORT_4_4_4_4;if(i===sl)return e.UNSIGNED_SHORT_5_5_5_1;if(i===nd)return e.UNSIGNED_INT_5_9_9_9_REV;if(i===id)return e.UNSIGNED_INT_10F_11F_11F_REV;if(i===td)return e.BYTE;if(i===ed)return e.SHORT;if(i===oo)return e.UNSIGNED_SHORT;if(i===nl)return e.INT;if(i===xi)return e.UNSIGNED_INT;if(i===yi)return e.FLOAT;if(i===vi)return e.HALF_FLOAT;if(i===sd)return e.ALPHA;if(i===rd)return e.RGB;if(i===ii)return e.RGBA;if(i===Ci)return e.DEPTH_COMPONENT;if(i===Ls)return e.DEPTH_STENCIL;if(i===od)return e.RED;if(i===rl)return e.RED_INTEGER;if(i===Ds)return e.RG;if(i===ol)return e.RG_INTEGER;if(i===al)return e.RGBA_INTEGER;if(i===da||i===fa||i===pa||i===ma)if(o===me)if(r=t.get("WEBGL_compressed_texture_s3tc_srgb"),r!==null){if(i===da)return r.COMPRESSED_SRGB_S3TC_DXT1_EXT;if(i===fa)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT1_EXT;if(i===pa)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT3_EXT;if(i===ma)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT5_EXT}else return null;else if(r=t.get("WEBGL_compressed_texture_s3tc"),r!==null){if(i===da)return r.COMPRESSED_RGB_S3TC_DXT1_EXT;if(i===fa)return r.COMPRESSED_RGBA_S3TC_DXT1_EXT;if(i===pa)return r.COMPRESSED_RGBA_S3TC_DXT3_EXT;if(i===ma)return r.COMPRESSED_RGBA_S3TC_DXT5_EXT}else return null;if(i===cl||i===ll||i===hl||i===ul)if(r=t.get("WEBGL_compressed_texture_pvrtc"),r!==null){if(i===cl)return r.COMPRESSED_RGB_PVRTC_4BPPV1_IMG;if(i===ll)return r.COMPRESSED_RGB_PVRTC_2BPPV1_IMG;if(i===hl)return r.COMPRESSED_RGBA_PVRTC_4BPPV1_IMG;if(i===ul)return r.COMPRESSED_RGBA_PVRTC_2BPPV1_IMG}else return null;if(i===dl||i===fl||i===pl||i===ml||i===gl||i===ga||i===_l)if(r=t.get("WEBGL_compressed_texture_etc"),r!==null){if(i===dl||i===fl)return o===me?r.COMPRESSED_SRGB8_ETC2:r.COMPRESSED_RGB8_ETC2;if(i===pl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ETC2_EAC:r.COMPRESSED_RGBA8_ETC2_EAC;if(i===ml)return r.COMPRESSED_R11_EAC;if(i===gl)return r.COMPRESSED_SIGNED_R11_EAC;if(i===ga)return r.COMPRESSED_RG11_EAC;if(i===_l)return r.COMPRESSED_SIGNED_RG11_EAC}else return null;if(i===xl||i===yl||i===vl||i===Sl||i===Ml||i===bl||i===El||i===Al||i===Tl||i===wl||i===Rl||i===Cl||i===Il||i===Pl)if(r=t.get("WEBGL_compressed_texture_astc"),r!==null){if(i===xl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_4x4_KHR:r.COMPRESSED_RGBA_ASTC_4x4_KHR;if(i===yl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_5x4_KHR:r.COMPRESSED_RGBA_ASTC_5x4_KHR;if(i===vl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_5x5_KHR:r.COMPRESSED_RGBA_ASTC_5x5_KHR;if(i===Sl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_6x5_KHR:r.COMPRESSED_RGBA_ASTC_6x5_KHR;if(i===Ml)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_6x6_KHR:r.COMPRESSED_RGBA_ASTC_6x6_KHR;if(i===bl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x5_KHR:r.COMPRESSED_RGBA_ASTC_8x5_KHR;if(i===El)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x6_KHR:r.COMPRESSED_RGBA_ASTC_8x6_KHR;if(i===Al)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x8_KHR:r.COMPRESSED_RGBA_ASTC_8x8_KHR;if(i===Tl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x5_KHR:r.COMPRESSED_RGBA_ASTC_10x5_KHR;if(i===wl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x6_KHR:r.COMPRESSED_RGBA_ASTC_10x6_KHR;if(i===Rl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x8_KHR:r.COMPRESSED_RGBA_ASTC_10x8_KHR;if(i===Cl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x10_KHR:r.COMPRESSED_RGBA_ASTC_10x10_KHR;if(i===Il)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_12x10_KHR:r.COMPRESSED_RGBA_ASTC_12x10_KHR;if(i===Pl)return o===me?r.COMPRESSED_SRGB8_ALPHA8_ASTC_12x12_KHR:r.COMPRESSED_RGBA_ASTC_12x12_KHR}else return null;if(i===Ll||i===Dl||i===Nl)if(r=t.get("EXT_texture_compression_bptc"),r!==null){if(i===Ll)return o===me?r.COMPRESSED_SRGB_ALPHA_BPTC_UNORM_EXT:r.COMPRESSED_RGBA_BPTC_UNORM_EXT;if(i===Dl)return r.COMPRESSED_RGB_BPTC_SIGNED_FLOAT_EXT;if(i===Nl)return r.COMPRESSED_RGB_BPTC_UNSIGNED_FLOAT_EXT}else return null;if(i===Ul||i===Fl||i===_a||i===Ol)if(r=t.get("EXT_texture_compression_rgtc"),r!==null){if(i===Ul)return r.COMPRESSED_RED_RGTC1_EXT;if(i===Fl)return r.COMPRESSED_SIGNED_RED_RGTC1_EXT;if(i===_a)return r.COMPRESSED_RED_GREEN_RGTC2_EXT;if(i===Ol)return r.COMPRESSED_SIGNED_RED_GREEN_RGTC2_EXT}else return null;return i===ao?e.UNSIGNED_INT_24_8:e[i]!==void 0?e[i]:null}return{convert:n}}var Lb=`
void main() {

	gl_Position = vec4( position, 1.0 );

}`,Db=`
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

}`,Ld=class{constructor(){this.texture=null,this.mesh=null,this.depthNear=0,this.depthFar=0}init(t,n){if(this.texture===null){let i=new na(t.texture);(t.depthNear!==n.depthNear||t.depthFar!==n.depthFar)&&(this.depthNear=t.depthNear,this.depthFar=t.depthFar),this.texture=i}}getMesh(t){if(this.texture!==null&&this.mesh===null){let n=t.cameras[0].viewport,i=new Xn({vertexShader:Lb,fragmentShader:Db,uniforms:{depthColor:{value:this.texture},depthWidth:{value:n.z},depthHeight:{value:n.w}}});this.mesh=new Fe(new er(20,20),i)}return this.mesh}reset(){this.texture=null,this.mesh=null}getDepthTexture(){return this.texture}},Dd=class extends gi{constructor(t,n){super();let i=this,s=null,r=1,o=null,a="local-floor",c=1,l=null,h=null,d=null,u=null,f=null,g=null,_=typeof XRWebGLBinding<"u",p=new Ld,m={},M=n.getContextAttributes(),A=null,v=null,E=[],b=[],w=new kt,y=null,T=null,C=new yn;C.viewport=new Pe;let P=new yn;P.viewport=new Pe;let U=[C,P],O=new jc,I=null,F=null;this.cameraAutoUpdate=!0,this.enabled=!1,this.isPresenting=!1,this.getController=function(K){let et=E[K];return et===void 0&&(et=new jr,E[K]=et),et.getTargetRaySpace()},this.getControllerGrip=function(K){let et=E[K];return et===void 0&&(et=new jr,E[K]=et),et.getGripSpace()},this.getHand=function(K){let et=E[K];return et===void 0&&(et=new jr,E[K]=et),et.getHandSpace()};function W(K){let et=b.indexOf(K.inputSource);if(et===-1)return;let yt=E[et];yt!==void 0&&(yt.update(K.inputSource,K.frame,l||o),yt.dispatchEvent({type:K.type,data:K.inputSource}))}function $(){s.removeEventListener("select",W),s.removeEventListener("selectstart",W),s.removeEventListener("selectend",W),s.removeEventListener("squeeze",W),s.removeEventListener("squeezestart",W),s.removeEventListener("squeezeend",W),s.removeEventListener("end",$),s.removeEventListener("inputsourceschange",tt);for(let K=0;K<E.length;K++){let et=b[K];et!==null&&(b[K]=null,E[K].disconnect(et))}I=null,F=null,p.reset();for(let K in m)delete m[K];if(t.setRenderTarget(A),f=null,u=null,d=null,s=null,v=null,ue.stop(),i.isPresenting=!1,t.setPixelRatio(y),t.setSize(w.width,w.height,!1),T!==null){let K=T.camera;K.fov=T.fov,K.zoom=T.zoom,K.updateProjectionMatrix(),T=null}i.dispatchEvent({type:"sessionend"})}this.setFramebufferScaleFactor=function(K){r=K,i.isPresenting===!0&&Ot("WebXRManager: Cannot change framebuffer scale while presenting.")},this.setReferenceSpaceType=function(K){a=K,i.isPresenting===!0&&Ot("WebXRManager: Cannot change reference space type while presenting.")},this.getReferenceSpace=function(){return l||o},this.setReferenceSpace=function(K){l=K},this.getBaseLayer=function(){return u!==null?u:f},this.getBinding=function(){return d===null&&_&&(d=new XRWebGLBinding(s,n)),d},this.getFrame=function(){return g},this.getSession=function(){return s},this.setSession=async function(K){if(s=K,s!==null){if(A=t.getRenderTarget(),s.addEventListener("select",W),s.addEventListener("selectstart",W),s.addEventListener("selectend",W),s.addEventListener("squeeze",W),s.addEventListener("squeezestart",W),s.addEventListener("squeezeend",W),s.addEventListener("end",$),s.addEventListener("inputsourceschange",tt),M.xrCompatible!==!0&&await n.makeXRCompatible(),y=t.getPixelRatio(),t.getSize(w),_&&"createProjectionLayer"in XRWebGLBinding.prototype){let yt=null,Gt=null,_t=null;M.depth&&(_t=M.stencil?n.DEPTH24_STENCIL8:n.DEPTH_COMPONENT24,yt=M.stencil?Ls:Ci,Gt=M.stencil?ao:xi);let qt={colorFormat:n.RGBA8,depthFormat:_t,scaleFactor:r};d=this.getBinding(),u=d.createProjectionLayer(qt),s.updateRenderState({layers:[u]}),t.setPixelRatio(1),t.setSize(u.textureWidth,u.textureHeight,!1),v=new In(u.textureWidth,u.textureHeight,{format:ii,type:Pn,depthTexture:new Es(u.textureWidth,u.textureHeight,Gt,void 0,void 0,void 0,void 0,void 0,void 0,yt),stencilBuffer:M.stencil,colorSpace:t.outputColorSpace,samples:M.antialias?4:0,resolveDepthBuffer:u.ignoreDepthValues===!1,resolveStencilBuffer:u.ignoreDepthValues===!1,storeMultisampledDepthBuffer:u.ignoreDepthValues===!1,storeMultisampledStencilBuffer:u.ignoreDepthValues===!1})}else{let yt={antialias:M.antialias,alpha:!0,depth:M.depth,stencil:M.stencil,framebufferScaleFactor:r};f=new XRWebGLLayer(s,n,yt),s.updateRenderState({baseLayer:f}),t.setPixelRatio(1),t.setSize(f.framebufferWidth,f.framebufferHeight,!1),v=new In(f.framebufferWidth,f.framebufferHeight,{format:ii,type:Pn,colorSpace:t.outputColorSpace,stencilBuffer:M.stencil,resolveDepthBuffer:f.ignoreDepthValues===!1,resolveStencilBuffer:f.ignoreDepthValues===!1,storeMultisampledDepthBuffer:f.ignoreDepthValues===!1,storeMultisampledStencilBuffer:f.ignoreDepthValues===!1})}v.isXRRenderTarget=!0,this.setFoveation(c),l=null,o=await s.requestReferenceSpace(a),ue.setContext(s),ue.start(),i.isPresenting=!0,i.dispatchEvent({type:"sessionstart"})}},this.getEnvironmentBlendMode=function(){if(s!==null)return s.environmentBlendMode},this.getDepthTexture=function(){return p.getDepthTexture()};function tt(K){for(let et=0;et<K.removed.length;et++){let yt=K.removed[et],Gt=b.indexOf(yt);Gt>=0&&(b[Gt]=null,E[Gt].disconnect(yt))}for(let et=0;et<K.added.length;et++){let yt=K.added[et],Gt=b.indexOf(yt);if(Gt===-1){for(let qt=0;qt<E.length;qt++)if(qt>=b.length){b.push(yt),Gt=qt;break}else if(b[qt]===null){b[qt]=yt,Gt=qt;break}if(Gt===-1)break}let _t=E[Gt];_t&&_t.connect(yt)}}let X=new k,j=new k;function Y(K,et,yt){X.setFromMatrixPosition(et.matrixWorld),j.setFromMatrixPosition(yt.matrixWorld);let Gt=X.distanceTo(j),_t=et.projectionMatrix.elements,qt=yt.projectionMatrix.elements,Qe=_t[14]/(_t[10]-1),Zt=_t[14]/(_t[10]+1),ae=(_t[9]+1)/_t[5],Se=(_t[9]-1)/_t[5],Jt=(_t[8]-1)/_t[0],Ce=(qt[8]+1)/qt[0],on=Qe*Jt,Cn=Qe*Ce,De=Gt/(-Jt+Ce),Ye=De*-Jt;if(et.matrixWorld.decompose(K.position,K.quaternion,K.scale),K.translateX(Ye),K.translateZ(De),K.matrixWorld.compose(K.position,K.quaternion,K.scale),K.matrixWorldInverse.copy(K.matrixWorld).invert(),_t[10]===-1)K.projectionMatrix.copy(et.projectionMatrix),K.projectionMatrixInverse.copy(et.projectionMatrixInverse);else{let N=Qe+De,mn=Zt+De,ge=on-Ye,R=Cn+(Gt-Ye),x=ae*Zt/mn*N,B=Se*Zt/mn*N;K.projectionMatrix.makePerspective(ge,R,x,B,N,mn),K.projectionMatrixInverse.copy(K.projectionMatrix).invert()}}function Mt(K,et){et===null?K.matrixWorld.copy(K.matrix):K.matrixWorld.multiplyMatrices(et.matrixWorld,K.matrix),K.matrixWorldInverse.copy(K.matrixWorld).invert()}this.updateCamera=function(K){if(s===null)return;let et=K.near,yt=K.far;p.texture!==null&&(p.depthNear>0&&(et=p.depthNear),p.depthFar>0&&(yt=p.depthFar)),O.near=P.near=C.near=et,O.far=P.far=C.far=yt,(I!==O.near||F!==O.far)&&(s.updateRenderState({depthNear:O.near,depthFar:O.far}),I=O.near,F=O.far),O.layers.mask=K.layers.mask|6,C.layers.mask=O.layers.mask&-5,P.layers.mask=O.layers.mask&-3;let Gt=K.parent,_t=O.cameras;Mt(O,Gt);for(let qt=0;qt<_t.length;qt++)Mt(_t[qt],Gt);_t.length===2?Y(O,C,P):O.projectionMatrix.copy(C.projectionMatrix),T===null&&K.isPerspectiveCamera&&(T={camera:K,fov:K.fov,zoom:K.zoom}),St(K,O,Gt)};function St(K,et,yt){yt===null?K.matrix.copy(et.matrixWorld):(K.matrix.copy(yt.matrixWorld),K.matrix.invert(),K.matrix.multiply(et.matrixWorld)),K.matrix.decompose(K.position,K.quaternion,K.scale),K.updateMatrixWorld(!0),K.projectionMatrix.copy(et.projectionMatrix),K.projectionMatrixInverse.copy(et.projectionMatrixInverse),K.isPerspectiveCamera&&(K.fov=Kr*2*Math.atan(1/K.projectionMatrix.elements[5]),K.zoom=1)}this.getCamera=function(){return O},this.getFoveation=function(){if(!(u===null&&f===null))return c},this.setFoveation=function(K){c=K,u!==null&&(u.fixedFoveation=K),f!==null&&f.fixedFoveation!==void 0&&(f.fixedFoveation=K)},this.hasDepthSensing=function(){return p.texture!==null},this.getDepthSensingMesh=function(){return p.getMesh(O)},this.getCameraTexture=function(K){return m[K]};let he=null;function Kt(K,et){if(h=et.getViewerPose(l||o),g=et,h!==null){let yt=h.views;f!==null&&(t.setRenderTargetFramebuffer(v,f.framebuffer),t.setRenderTarget(v));let Gt=!1;yt.length!==O.cameras.length&&(O.cameras.length=0,Gt=!0);for(let Zt=0;Zt<yt.length;Zt++){let ae=yt[Zt],Se=null;if(f!==null)Se=f.getViewport(ae);else{let Ce=d.getViewSubImage(u,ae);Se=Ce.viewport,Zt===0&&(t.setRenderTargetTextures(v,Ce.colorTexture,Ce.depthStencilTexture),t.setRenderTarget(v))}let Jt=U[Zt];Jt===void 0&&(Jt=new yn,Jt.layers.enable(Zt),Jt.viewport=new Pe,U[Zt]=Jt),Jt.matrix.fromArray(ae.transform.matrix),Jt.matrix.decompose(Jt.position,Jt.quaternion,Jt.scale),Jt.projectionMatrix.fromArray(ae.projectionMatrix),Jt.projectionMatrixInverse.copy(Jt.projectionMatrix).invert(),Jt.viewport.set(Se.x,Se.y,Se.width,Se.height),Zt===0&&(O.matrix.copy(Jt.matrix),O.matrix.decompose(O.position,O.quaternion,O.scale)),Gt===!0&&O.cameras.push(Jt)}let _t=s.enabledFeatures;if(_t&&_t.includes("depth-sensing")&&s.depthUsage=="gpu-optimized"&&_){d=i.getBinding();let Zt=d.getDepthInformation(yt[0]);Zt&&Zt.isValid&&Zt.texture&&p.init(Zt,s.renderState)}if(_t&&_t.includes("camera-access")&&_){t.state.unbindTexture(),d=i.getBinding();for(let Zt=0;Zt<yt.length;Zt++){let ae=yt[Zt].camera;if(ae){let Se=m[ae];Se||(Se=new na,m[ae]=Se);let Jt=d.getCameraImage(ae);Se.sourceTexture=Jt}}}}for(let yt=0;yt<E.length;yt++){let Gt=b[yt],_t=E[yt];Gt!==null&&_t!==void 0&&_t.update(Gt,et,l||o)}he&&he(K,et),et.detectedPlanes&&i.dispatchEvent({type:"planesdetected",data:et}),g=null}let ue=new y0;ue.setAnimationLoop(Kt),this.setAnimationLoop=function(K){he=K},this.dispose=function(){}}},Nb=new Ne,A0=new zt;A0.set(-1,0,0,0,1,0,0,0,1);function Ub(e,t){function n(p,m){p.matrixAutoUpdate===!0&&p.updateMatrix(),m.value.copy(p.matrix)}function i(p,m){m.color.getRGB(p.fogColor.value,hd(e)),m.isFog?(p.fogNear.value=m.near,p.fogFar.value=m.far):m.isFogExp2&&(p.fogDensity.value=m.density)}function s(p,m,M,A,v){m.isNodeMaterial?m.uniformsNeedUpdate=!1:m.isMeshBasicMaterial?r(p,m):m.isMeshLambertMaterial?(r(p,m),m.envMap&&(p.envMapIntensity.value=m.envMapIntensity)):m.isMeshToonMaterial?(r(p,m),d(p,m)):m.isMeshPhongMaterial?(r(p,m),h(p,m),m.envMap&&(p.envMapIntensity.value=m.envMapIntensity)):m.isMeshStandardMaterial?(r(p,m),u(p,m),m.isMeshPhysicalMaterial&&f(p,m,v)):m.isMeshMatcapMaterial?(r(p,m),g(p,m)):m.isMeshDepthMaterial?r(p,m):m.isMeshDistanceMaterial?(r(p,m),_(p,m)):m.isMeshNormalMaterial?r(p,m):m.isLineBasicMaterial?(o(p,m),m.isLineDashedMaterial&&a(p,m)):m.isPointsMaterial?c(p,m,M,A):m.isSpriteMaterial?l(p,m):m.isShadowMaterial?(p.color.value.copy(m.color),p.opacity.value=m.opacity):m.isShaderMaterial&&(m.uniformsNeedUpdate=!1)}function r(p,m){p.opacity.value=m.opacity,m.color&&p.diffuse.value.copy(m.color),m.emissive&&p.emissive.value.copy(m.emissive).multiplyScalar(m.emissiveIntensity),m.map&&(p.map.value=m.map,n(m.map,p.mapTransform)),m.alphaMap&&(p.alphaMap.value=m.alphaMap,n(m.alphaMap,p.alphaMapTransform)),m.bumpMap&&(p.bumpMap.value=m.bumpMap,n(m.bumpMap,p.bumpMapTransform),p.bumpScale.value=m.bumpScale,m.side===Tn&&(p.bumpScale.value*=-1)),m.normalMap&&(p.normalMap.value=m.normalMap,n(m.normalMap,p.normalMapTransform),p.normalScale.value.copy(m.normalScale),m.side===Tn&&p.normalScale.value.negate()),m.displacementMap&&(p.displacementMap.value=m.displacementMap,n(m.displacementMap,p.displacementMapTransform),p.displacementScale.value=m.displacementScale,p.displacementBias.value=m.displacementBias),m.emissiveMap&&(p.emissiveMap.value=m.emissiveMap,n(m.emissiveMap,p.emissiveMapTransform)),m.specularMap&&(p.specularMap.value=m.specularMap,n(m.specularMap,p.specularMapTransform)),m.alphaTest>0&&(p.alphaTest.value=m.alphaTest);let M=t.get(m),A=M.envMap,v=M.envMapRotation;A&&(p.envMap.value=A,p.envMapRotation.value.setFromMatrix4(Nb.makeRotationFromEuler(v)).transpose(),A.isCubeTexture&&A.isRenderTargetTexture===!1&&p.envMapRotation.value.premultiply(A0),p.reflectivity.value=m.reflectivity,p.ior.value=m.ior,p.refractionRatio.value=m.refractionRatio),m.lightMap&&(p.lightMap.value=m.lightMap,p.lightMapIntensity.value=m.lightMapIntensity,n(m.lightMap,p.lightMapTransform)),m.aoMap&&(p.aoMap.value=m.aoMap,p.aoMapIntensity.value=m.aoMapIntensity,n(m.aoMap,p.aoMapTransform))}function o(p,m){p.diffuse.value.copy(m.color),p.opacity.value=m.opacity,m.map&&(p.map.value=m.map,n(m.map,p.mapTransform))}function a(p,m){p.dashSize.value=m.dashSize,p.totalSize.value=m.dashSize+m.gapSize,p.scale.value=m.scale}function c(p,m,M,A){p.diffuse.value.copy(m.color),p.opacity.value=m.opacity,p.size.value=m.size*M,p.scale.value=A*.5,m.map&&(p.map.value=m.map,n(m.map,p.uvTransform)),m.alphaMap&&(p.alphaMap.value=m.alphaMap,n(m.alphaMap,p.alphaMapTransform)),m.alphaTest>0&&(p.alphaTest.value=m.alphaTest)}function l(p,m){p.diffuse.value.copy(m.color),p.opacity.value=m.opacity,p.rotation.value=m.rotation,m.map&&(p.map.value=m.map,n(m.map,p.mapTransform)),m.alphaMap&&(p.alphaMap.value=m.alphaMap,n(m.alphaMap,p.alphaMapTransform)),m.alphaTest>0&&(p.alphaTest.value=m.alphaTest)}function h(p,m){p.specular.value.copy(m.specular),p.shininess.value=Math.max(m.shininess,1e-4)}function d(p,m){m.gradientMap&&(p.gradientMap.value=m.gradientMap)}function u(p,m){p.metalness.value=m.metalness,m.metalnessMap&&(p.metalnessMap.value=m.metalnessMap,n(m.metalnessMap,p.metalnessMapTransform)),p.roughness.value=m.roughness,m.roughnessMap&&(p.roughnessMap.value=m.roughnessMap,n(m.roughnessMap,p.roughnessMapTransform)),m.envMap&&(p.envMapIntensity.value=m.envMapIntensity)}function f(p,m,M){p.ior.value=m.ior,m.sheen>0&&(p.sheenColor.value.copy(m.sheenColor).multiplyScalar(m.sheen),p.sheenRoughness.value=m.sheenRoughness,m.sheenColorMap&&(p.sheenColorMap.value=m.sheenColorMap,n(m.sheenColorMap,p.sheenColorMapTransform)),m.sheenRoughnessMap&&(p.sheenRoughnessMap.value=m.sheenRoughnessMap,n(m.sheenRoughnessMap,p.sheenRoughnessMapTransform))),m.clearcoat>0&&(p.clearcoat.value=m.clearcoat,p.clearcoatRoughness.value=m.clearcoatRoughness,m.clearcoatMap&&(p.clearcoatMap.value=m.clearcoatMap,n(m.clearcoatMap,p.clearcoatMapTransform)),m.clearcoatRoughnessMap&&(p.clearcoatRoughnessMap.value=m.clearcoatRoughnessMap,n(m.clearcoatRoughnessMap,p.clearcoatRoughnessMapTransform)),m.clearcoatNormalMap&&(p.clearcoatNormalMap.value=m.clearcoatNormalMap,n(m.clearcoatNormalMap,p.clearcoatNormalMapTransform),p.clearcoatNormalScale.value.copy(m.clearcoatNormalScale),m.side===Tn&&p.clearcoatNormalScale.value.negate())),m.dispersion>0&&(p.dispersion.value=m.dispersion),m.retroreflectivity>0&&(p.retroreflectivity.value=m.retroreflectivity),m.iridescence>0&&(p.iridescence.value=m.iridescence,p.iridescenceIOR.value=m.iridescenceIOR,p.iridescenceThicknessMinimum.value=m.iridescenceThicknessRange[0],p.iridescenceThicknessMaximum.value=m.iridescenceThicknessRange[1],m.iridescenceMap&&(p.iridescenceMap.value=m.iridescenceMap,n(m.iridescenceMap,p.iridescenceMapTransform)),m.iridescenceThicknessMap&&(p.iridescenceThicknessMap.value=m.iridescenceThicknessMap,n(m.iridescenceThicknessMap,p.iridescenceThicknessMapTransform))),m.transmission>0&&(p.transmission.value=m.transmission,p.transmissionSamplerMap.value=M.texture,p.transmissionSamplerSize.value.set(M.width,M.height),m.transmissionMap&&(p.transmissionMap.value=m.transmissionMap,n(m.transmissionMap,p.transmissionMapTransform)),p.thickness.value=m.thickness,m.thicknessMap&&(p.thicknessMap.value=m.thicknessMap,n(m.thicknessMap,p.thicknessMapTransform)),p.attenuationDistance.value=m.attenuationDistance,p.attenuationColor.value.copy(m.attenuationColor)),m.anisotropy>0&&(p.anisotropyVector.value.set(m.anisotropy*Math.cos(m.anisotropyRotation),m.anisotropy*Math.sin(m.anisotropyRotation)),m.anisotropyMap&&(p.anisotropyMap.value=m.anisotropyMap,n(m.anisotropyMap,p.anisotropyMapTransform))),p.specularIntensity.value=m.specularIntensity,p.specularColor.value.copy(m.specularColor),m.specularColorMap&&(p.specularColorMap.value=m.specularColorMap,n(m.specularColorMap,p.specularColorMapTransform)),m.specularIntensityMap&&(p.specularIntensityMap.value=m.specularIntensityMap,n(m.specularIntensityMap,p.specularIntensityMapTransform))}function g(p,m){m.matcap&&(p.matcap.value=m.matcap)}function _(p,m){let M=t.get(m).light;p.referencePosition.value.setFromMatrixPosition(M.matrixWorld),p.nearDistance.value=M.shadow.camera.near,p.farDistance.value=M.shadow.camera.far}return{refreshFogUniforms:i,refreshMaterialUniforms:s}}function Fb(e,t,n,i){let s={},r={},o=[],a=e.getParameter(e.MAX_UNIFORM_BUFFER_BINDINGS);function c(v,E){let b=E.program;i.uniformBlockBinding(v,b)}function l(v,E){let b=s[v.id];b===void 0&&(p(v),b=h(v),s[v.id]=b,v.addEventListener("dispose",M));let w=E.program;i.updateUBOMapping(v,w);let y=t.render.frame;r[v.id]!==y&&(u(v),r[v.id]=y)}function h(v){let E=d();v.__bindingPointIndex=E;let b=e.createBuffer(),w=v.__size,y=v.usage;return e.bindBuffer(e.UNIFORM_BUFFER,b),e.bufferData(e.UNIFORM_BUFFER,w,y),e.bindBuffer(e.UNIFORM_BUFFER,null),e.bindBufferBase(e.UNIFORM_BUFFER,E,b),b}function d(){for(let v=0;v<a;v++)if(o.indexOf(v)===-1)return o.push(v),v;return Bt("WebGLRenderer: Maximum number of simultaneously usable uniforms groups reached."),0}function u(v){let E=s[v.id],b=v.uniforms,w=v.__cache;e.bindBuffer(e.UNIFORM_BUFFER,E);for(let y=0,T=b.length;y<T;y++){let C=b[y];if(Array.isArray(C))for(let P=0,U=C.length;P<U;P++)f(C[P],y,P,w);else f(C,y,0,w)}e.bindBuffer(e.UNIFORM_BUFFER,null)}function f(v,E,b,w){if(_(v,E,b,w)===!0){let y=v.__offset,T=v.value;if(Array.isArray(T)){let C=0;for(let P=0;P<T.length;P++){let U=T[P],O=m(U);g(U,v.__data,C),typeof U!="number"&&typeof U!="boolean"&&!U.isMatrix3&&!ArrayBuffer.isView(U)&&(C+=O.storage/Float32Array.BYTES_PER_ELEMENT)}}else g(T,v.__data,0);e.bufferSubData(e.UNIFORM_BUFFER,y,v.__data)}}function g(v,E,b){typeof v=="number"||typeof v=="boolean"?E[0]=v:v.isMatrix3?(E[0]=v.elements[0],E[1]=v.elements[1],E[2]=v.elements[2],E[3]=0,E[4]=v.elements[3],E[5]=v.elements[4],E[6]=v.elements[5],E[7]=0,E[8]=v.elements[6],E[9]=v.elements[7],E[10]=v.elements[8],E[11]=0):ArrayBuffer.isView(v)?E.set(new v.constructor(v.buffer,v.byteOffset,E.length)):v.toArray(E,b)}function _(v,E,b,w){let y=v.value,T=E+"_"+b;if(w[T]===void 0)return typeof y=="number"||typeof y=="boolean"?w[T]=y:ArrayBuffer.isView(y)?w[T]=y.slice():w[T]=y.clone(),!0;{let C=w[T];if(typeof y=="number"||typeof y=="boolean"){if(C!==y)return w[T]=y,!0}else{if(ArrayBuffer.isView(y))return!0;if(C.equals(y)===!1)return C.copy(y),!0}}return!1}function p(v){let E=v.uniforms,b=0,w=16;for(let T=0,C=E.length;T<C;T++){let P=Array.isArray(E[T])?E[T]:[E[T]];for(let U=0,O=P.length;U<O;U++){let I=P[U],F=Array.isArray(I.value)?I.value:[I.value];for(let W=0,$=F.length;W<$;W++){let tt=F[W],X=m(tt),j=b%w,Y=j%X.boundary,Mt=j+Y;b+=Y,Mt!==0&&w-Mt<X.storage&&(b+=w-Mt),I.__data=new Float32Array(X.storage/Float32Array.BYTES_PER_ELEMENT),I.__offset=b,b+=X.storage}}}let y=b%w;return y>0&&(b+=w-y),v.__size=b,v.__cache={},this}function m(v){let E={boundary:0,storage:0};return typeof v=="number"||typeof v=="boolean"?(E.boundary=4,E.storage=4):v.isVector2?(E.boundary=8,E.storage=8):v.isVector3||v.isColor?(E.boundary=16,E.storage=12):v.isVector4?(E.boundary=16,E.storage=16):v.isMatrix3?(E.boundary=48,E.storage=48):v.isMatrix4?(E.boundary=64,E.storage=64):v.isTexture?Ot("WebGLRenderer: Texture samplers can not be part of an uniforms group."):ArrayBuffer.isView(v)?(E.boundary=16,E.storage=v.byteLength):Ot("WebGLRenderer: Unsupported uniform value type.",v),E}function M(v){let E=v.target;E.removeEventListener("dispose",M);let b=o.indexOf(E.__bindingPointIndex);o.splice(b,1),e.deleteBuffer(s[E.id]),delete s[E.id],delete r[E.id]}function A(){for(let v in s)e.deleteBuffer(s[v]);o=[],s={},r={}}return{bind:c,update:l,dispose:A}}var Ob=new Uint16Array([12469,15057,12620,14925,13266,14620,13807,14376,14323,13990,14545,13625,14713,13328,14840,12882,14931,12528,14996,12233,15039,11829,15066,11525,15080,11295,15085,10976,15082,10705,15073,10495,13880,14564,13898,14542,13977,14430,14158,14124,14393,13732,14556,13410,14702,12996,14814,12596,14891,12291,14937,11834,14957,11489,14958,11194,14943,10803,14921,10506,14893,10278,14858,9960,14484,14039,14487,14025,14499,13941,14524,13740,14574,13468,14654,13106,14743,12678,14818,12344,14867,11893,14889,11509,14893,11180,14881,10751,14852,10428,14812,10128,14765,9754,14712,9466,14764,13480,14764,13475,14766,13440,14766,13347,14769,13070,14786,12713,14816,12387,14844,11957,14860,11549,14868,11215,14855,10751,14825,10403,14782,10044,14729,9651,14666,9352,14599,9029,14967,12835,14966,12831,14963,12804,14954,12723,14936,12564,14917,12347,14900,11958,14886,11569,14878,11247,14859,10765,14828,10401,14784,10011,14727,9600,14660,9289,14586,8893,14508,8533,15111,12234,15110,12234,15104,12216,15092,12156,15067,12010,15028,11776,14981,11500,14942,11205,14902,10752,14861,10393,14812,9991,14752,9570,14682,9252,14603,8808,14519,8445,14431,8145,15209,11449,15208,11451,15202,11451,15190,11438,15163,11384,15117,11274,15055,10979,14994,10648,14932,10343,14871,9936,14803,9532,14729,9218,14645,8742,14556,8381,14461,8020,14365,7603,15273,10603,15272,10607,15267,10619,15256,10631,15231,10614,15182,10535,15118,10389,15042,10167,14963,9787,14883,9447,14800,9115,14710,8665,14615,8318,14514,7911,14411,7507,14279,7198,15314,9675,15313,9683,15309,9712,15298,9759,15277,9797,15229,9773,15166,9668,15084,9487,14995,9274,14898,8910,14800,8539,14697,8234,14590,7790,14479,7409,14367,7067,14178,6621,15337,8619,15337,8631,15333,8677,15325,8769,15305,8871,15264,8940,15202,8909,15119,8775,15022,8565,14916,8328,14804,8009,14688,7614,14569,7287,14448,6888,14321,6483,14088,6171,15350,7402,15350,7419,15347,7480,15340,7613,15322,7804,15287,7973,15229,8057,15148,8012,15046,7846,14933,7611,14810,7357,14682,7069,14552,6656,14421,6316,14251,5948,14007,5528,15356,5942,15356,5977,15353,6119,15348,6294,15332,6551,15302,6824,15249,7044,15171,7122,15070,7050,14949,6861,14818,6611,14679,6349,14538,6067,14398,5651,14189,5311,13935,4958,15359,4123,15359,4153,15356,4296,15353,4646,15338,5160,15311,5508,15263,5829,15188,6042,15088,6094,14966,6001,14826,5796,14678,5543,14527,5287,14377,4985,14133,4586,13869,4257,15360,1563,15360,1642,15358,2076,15354,2636,15341,3350,15317,4019,15273,4429,15203,4732,15105,4911,14981,4932,14836,4818,14679,4621,14517,4386,14359,4156,14083,3795,13808,3437,15360,122,15360,137,15358,285,15355,636,15344,1274,15322,2177,15281,2765,15215,3223,15120,3451,14995,3569,14846,3567,14681,3466,14511,3305,14344,3121,14037,2800,13753,2467,15360,0,15360,1,15359,21,15355,89,15346,253,15325,479,15287,796,15225,1148,15133,1492,15008,1749,14856,1882,14685,1886,14506,1783,14324,1608,13996,1398,13702,1183]),Li=null;function Bb(){return Li===null&&(Li=new Dc(Ob,16,16,Ds,vi),Li.name="DFG_LUT",Li.minFilter=un,Li.magFilter=un,Li.wrapS=Hn,Li.wrapT=Hn,Li.generateMipmaps=!1,Li.needsUpdate=!0),Li}var Xl=class{constructor(t={}){let{canvas:n=Wm(),context:i=null,depth:s=!0,stencil:r=!1,alpha:o=!1,antialias:a=!1,premultipliedAlpha:c=!0,preserveDrawingBuffer:l=!1,powerPreference:h="default",failIfMajorPerformanceCaveat:d=!1,reversedDepthBuffer:u=!1,outputBufferType:f=Pn}=t;this.isWebGLRenderer=!0;let g;if(i!==null){if(typeof WebGLRenderingContext<"u"&&i instanceof WebGLRenderingContext)throw new Error("THREE.WebGLRenderer: WebGL 1 is not supported since r163.");g=i.getContextAttributes().alpha}else g=o;let _=f,p=new Set([al,ol,rl]),m=new Set([Pn,xi,oo,ao,il,sl]),M=new Uint32Array(4),A=new Int32Array(4),v=new k,E=null,b=null,w=[],y=[],T=null;this.domElement=n,this.debug={checkShaderErrors:!0,diagnostics:{keywords:!1},onShaderError:null},this.autoClear=!0,this.autoClearColor=!0,this.autoClearDepth=!0,this.autoClearStencil=!0,this.sortObjects=!0,this.clippingPlanes=[],this.localClippingEnabled=!1,this.toneMapping=_i,this.toneMappingExposure=1,this.transmissionResolutionScale=1;let C=this,P=!1,U=null,O=null,I=null,F=null;this._outputColorSpace=ln;let W=0,$=0,tt=null,X=-1,j=null,Y=new Pe,Mt=new Pe,St=null,he=new Ft(0),Kt=0,ue=n.width,K=n.height,et=1,yt=null,Gt=null,_t=new Pe(0,0,ue,K),qt=new Pe(0,0,ue,K),Qe=!1,Zt=new to,ae=!1,Se=!1,Jt=new Ne,Ce=new k,on=new Pe,Cn={background:null,fog:null,environment:null,overrideMaterial:null,isScene:!0},De=!1;function Ye(){return tt===null?et:1}let N=i;function mn(S,L){return n.getContext(S,L)}let ge,R,x,B,V,q,it,rt,Z,Q,ot,Ct,ht,at,It,Ut,Ht,D,ct,J,lt,pt,nt;try{let S={alpha:!0,depth:s,stencil:r,antialias:a,premultipliedAlpha:c,preserveDrawingBuffer:l,powerPreference:h,failIfMajorPerformanceCaveat:d};if("setAttribute"in n&&n.setAttribute("data-engine",`three.js r${"186"}`),n.addEventListener("webglcontextlost",Me,!1),n.addEventListener("webglcontextrestored",fe,!1),n.addEventListener("webglcontextcreationerror",ui,!1),N===null){let L="webgl2";if(N=mn(L,S),N===null)throw mn(L)?new Error("THREE.WebGLRenderer: Error creating WebGL context with your selected attributes."):new Error("THREE.WebGLRenderer: Error creating WebGL context.")}Lt()}catch(S){throw n.removeEventListener("webglcontextlost",Me,!1),n.removeEventListener("webglcontextrestored",fe,!1),n.removeEventListener("webglcontextcreationerror",ui,!1),Bt("WebGLRenderer: "+S.message),S}function Lt(){ge=new XS(N),ge.init(),lt=new Pb(N,ge),R=new US(N,ge,t,lt),x=new Cb(N,ge),R.reversedDepthBuffer&&u&&x.buffers.depth.setReversed(!0),O=N.createFramebuffer(),I=N.createFramebuffer(),F=N.createFramebuffer(),B=new qS(N),V=new mb,q=new Ib(N,ge,x,V,R,lt,B),it=new WS(C),rt=new Zy(N),pt=new DS(N,rt),Z=new YS(N,rt,B,pt),Q=new ZS(N,Z,rt,pt,B),D=new KS(N,R,q),It=new FS(V),ot=new pb(C,it,ge,R,pt,It),Ct=new Ub(C,V),ht=new _b,at=new bb(ge),Ht=new LS(C,it,x,Q,g,c),Ut=new Rb(C,Q,R),nt=new Fb(N,B,R,x),ct=new NS(N,ge,B),J=new $S(N,ge,B),B.programs=ot.programs,C.capabilities=R,C.extensions=ge,C.properties=V,C.renderLists=ht,C.shadowMap=Ut,C.state=x,C.info=B}_!==Pn&&(T=new JS(_,n.width,n.height,a,s,r));let wt=new Dd(C,N);this.xr=wt,this.getContext=function(){return N},this.getContextAttributes=function(){return N.getContextAttributes()},this.forceContextLoss=function(){let S=ge.get("WEBGL_lose_context");S&&S.loseContext()},this.forceContextRestore=function(){let S=ge.get("WEBGL_lose_context");S&&S.restoreContext()},this.getPixelRatio=function(){return et},this.setPixelRatio=function(S){S!==void 0&&(et=S,this.setSize(ue,K,!1))},this.getSize=function(S){return S.set(ue,K)},this.setSize=function(S,L,H=!0){if(wt.isPresenting){Ot("WebGLRenderer: Can't change size while VR device is presenting.");return}ue=S,K=L,n.width=Math.floor(S*et),n.height=Math.floor(L*et),H===!0&&(n.style.width=S+"px",n.style.height=L+"px"),T!==null&&T.setSize(n.width,n.height),this.setViewport(0,0,S,L)},this.getDrawingBufferSize=function(S){return S.set(ue*et,K*et).floor()},this.setDrawingBufferSize=function(S,L,H){ue=S,K=L,et=H,n.width=Math.floor(S*H),n.height=Math.floor(L*H),this.setViewport(0,0,S,L)},this.setEffects=function(S){if(_===Pn){Bt("WebGLRenderer: setEffects() requires outputBufferType set to HalfFloatType or FloatType.");return}if(S){for(let L=0;L<S.length;L++)if(S[L].isOutputPass===!0){Ot("WebGLRenderer: OutputPass is not needed in setEffects(). Tone mapping and color space conversion are applied automatically.");break}}T.setEffects(S||[])},this.getCurrentViewport=function(S){return S.copy(Y)},this.getViewport=function(S){return S.copy(_t)},this.setViewport=function(S,L,H,z){S.isVector4?_t.set(S.x,S.y,S.z,S.w):_t.set(S,L,H,z),x.viewport(Y.copy(_t).multiplyScalar(et).round())},this.getScissor=function(S){return S.copy(qt)},this.setScissor=function(S,L,H,z){S.isVector4?qt.set(S.x,S.y,S.z,S.w):qt.set(S,L,H,z),x.scissor(Mt.copy(qt).multiplyScalar(et).round())},this.getScissorTest=function(){return Qe},this.setScissorTest=function(S){x.setScissorTest(Qe=S)},this.setOpaqueSort=function(S){yt=S},this.setTransparentSort=function(S){Gt=S},this.getClearColor=function(S){return S.copy(Ht.getClearColor())},this.setClearColor=function(){Ht.setClearColor(...arguments)},this.getClearAlpha=function(){return Ht.getClearAlpha()},this.setClearAlpha=function(){Ht.setClearAlpha(...arguments)},this.clear=function(S=!0,L=!0,H=!0){let z=0;if(S){let G=!1;if(tt!==null){let ft=tt.texture.format;G=p.has(ft)}if(G){let ft=tt.texture.type,xt=m.has(ft),dt=Ht.getClearColor(),bt=Ht.getClearAlpha(),Rt=dt.r,Xt=dt.g,jt=dt.b;xt?(M[0]=Rt,M[1]=Xt,M[2]=jt,M[3]=bt,N.clearBufferuiv(N.COLOR,0,M)):(A[0]=Rt,A[1]=Xt,A[2]=jt,A[3]=bt,N.clearBufferiv(N.COLOR,0,A))}else z|=N.COLOR_BUFFER_BIT}L&&(z|=N.DEPTH_BUFFER_BIT,this.state.buffers.depth.setMask(!0)),H&&(z|=N.STENCIL_BUFFER_BIT,this.state.buffers.stencil.setMask(4294967295)),z!==0&&N.clear(z)},this.clearColor=function(){this.clear(!0,!1,!1)},this.clearDepth=function(){this.clear(!1,!0,!1)},this.clearStencil=function(){this.clear(!1,!1,!0)},this.setNodesHandler=function(S){S.setRenderer(this),U=S},this.dispose=function(){n.removeEventListener("webglcontextlost",Me,!1),n.removeEventListener("webglcontextrestored",fe,!1),n.removeEventListener("webglcontextcreationerror",ui,!1),Ht.dispose(),ht.dispose(),at.dispose(),V.dispose(),it.dispose(),Q.dispose(),pt.dispose(),nt.dispose(),ot.dispose(),wt.dispose(),wt.removeEventListener("sessionstart",Dp),wt.removeEventListener("sessionend",Np),$s.stop()};function Me(S){S.preventDefault(),cd("WebGLRenderer: Context Lost."),P=!0}function fe(){cd("WebGLRenderer: Context Restored."),P=!1;let S=B.autoReset,L=Ut.enabled,H=Ut.autoUpdate,z=Ut.needsUpdate,G=Ut.type;Lt(),B.autoReset=S,Ut.enabled=L,Ut.autoUpdate=H,Ut.needsUpdate=z,Ut.type=G}function ui(S){Bt("WebGLRenderer: A WebGL context could not be created. Reason: ",S.statusMessage)}function Ti(S){let L=S.target;L.removeEventListener("dispose",Ti),Yx(L)}function Yx(S){$x(S),V.remove(S)}function $x(S){let L=V.get(S).programs;L!==void 0&&(L.forEach(function(H){ot.releaseProgram(H)}),S.isShaderMaterial&&ot.releaseShaderCache(S))}this.renderBufferDirect=function(S,L,H,z,G,ft){L===null&&(L=Cn);let xt=G.isMesh&&G.matrixWorld.determinantAffine()<0,dt=Zx(S,L,H,z,G);x.setMaterial(z,xt);let bt=H.index,Rt=1;if(z.wireframe===!0){if(bt=Z.getWireframeAttribute(H),bt===void 0)return;Rt=2}let Xt=H.drawRange,jt=H.attributes.position,Et=Xt.start*Rt,pe=(Xt.start+Xt.count)*Rt;ft!==null&&(Et=Math.max(Et,ft.start*Rt),pe=Math.min(pe,(ft.start+ft.count)*Rt)),bt!==null?(Et=Math.max(Et,0),pe=Math.min(pe,bt.count)):jt!=null&&(Et=Math.max(Et,0),pe=Math.min(pe,jt.count));let $e=pe-Et;if($e<0||$e===1/0)return;pt.setup(G,z,dt,H,bt);let Ae,ve=ct;if(bt!==null&&(Ae=rt.get(bt),ve=J,ve.setIndex(Ae)),G.isMesh)z.wireframe===!0?(x.setLineWidth(z.wireframeLinewidth*Ye()),ve.setMode(N.LINES)):ve.setMode(N.TRIANGLES);else if(G.isLine){let gn=z.linewidth;gn===void 0&&(gn=1),x.setLineWidth(gn*Ye()),G.isLineSegments?ve.setMode(N.LINES):G.isLineLoop?ve.setMode(N.LINE_LOOP):ve.setMode(N.LINE_STRIP)}else G.isPoints?ve.setMode(N.POINTS):G.isSprite&&ve.setMode(N.TRIANGLES);if(G.isBatchedMesh)if(ge.get("WEBGL_multi_draw"))ve.renderMultiDraw(G._multiDrawStarts,G._multiDrawCounts,G._multiDrawCount);else{let gn=G._multiDrawStarts,gt=G._multiDrawCounts,bn=G._multiDrawCount,se=bt?rt.get(bt).bytesPerElement:1,ti=V.get(z).currentProgram.getUniforms();for(let wi=0;wi<bn;wi++)ti.setValue(N,"_gl_DrawID",wi),ve.render(gn[wi]/se,gt[wi])}else if(G.isInstancedMesh)ve.renderInstances(Et,$e,G.count);else if(H.isInstancedBufferGeometry){let gn=H._maxInstanceCount!==void 0?H._maxInstanceCount:1/0,gt=Math.min(H.instanceCount,gn);ve.renderInstances(Et,$e,gt)}else ve.render(Et,$e)};function Lp(S,L,H,z){U!==null&&S.isNodeMaterial&&U.setObject(z,S),ae===!0&&It.setState(S,H,!1),S.transparent===!0&&S.side===ni&&S.forceSinglePass===!1?(S.side=Tn,S.needsUpdate=!0,Ja(S,L,z),S.side=Is,S.needsUpdate=!0,Ja(S,L,z),S.side=ni):Ja(S,L,z)}this.compile=function(S,L,H=null){H===null&&(H=S),U!==null&&U.renderStart(S,L,H),b=at.get(H),b.init(L),y.push(b),H.traverseVisible(function(G){G.isLight&&G.layers.test(L.layers)&&(b.pushLight(G),G.castShadow&&b.pushShadow(G))}),S!==H&&S.traverseVisible(function(G){G.isLight&&G.layers.test(L.layers)&&(b.pushLight(G),G.castShadow&&b.pushShadow(G))}),b.setupLights(),U!==null&&U.updateLights(b.state.lightsArray),Se=this.localClippingEnabled,ae=It.init(this.clippingPlanes,Se),ae===!0&&It.setGlobalState(this.clippingPlanes,L),U!==null&&Ut.render(b.state.shadowsArray,H,L);let z=new Set;return S.traverse(function(G){if(!(G.isMesh||G.isPoints||G.isLine||G.isSprite))return;let ft=G.material;if(ft)if(Array.isArray(ft))for(let xt=0;xt<ft.length;xt++){let dt=ft[xt];Lp(dt,H,L,G),z.add(dt)}else Lp(ft,H,L,G),z.add(ft)}),b=y.pop(),U!==null&&U.renderEnd(),z},this.compileAsync=function(S,L,H=null){let z=this.compile(S,L,H);return new Promise(G=>{function ft(){if(z.forEach(function(xt){let bt=V.get(xt).currentProgram;(bt===void 0||bt.isReady())&&z.delete(xt)}),z.size===0){G(S);return}setTimeout(ft,10)}ge.get("KHR_parallel_shader_compile")!==null?ft():setTimeout(ft,10)})};let hu=null;function qx(S){hu&&hu(S)}function Dp(){$s.stop()}function Np(){$s.start()}let $s=new y0;$s.setAnimationLoop(qx),typeof self<"u"&&$s.setContext(self),this.setAnimationLoop=function(S){hu=S,wt.setAnimationLoop(S),S===null?$s.stop():$s.start()},wt.addEventListener("sessionstart",Dp),wt.addEventListener("sessionend",Np),this.render=function(S,L){if(L!==void 0&&L.isCamera!==!0){Bt("WebGLRenderer.render: camera is not an instance of THREE.Camera.");return}if(P===!0)return;U!==null&&U.renderStart(S,L);let H=wt.enabled===!0&&wt.isPresenting===!0,z=T!==null&&(tt===null||H)&&T.begin(C,tt);if(S.matrixWorldAutoUpdate===!0&&S.updateMatrixWorld(),L.parent===null&&L.matrixWorldAutoUpdate===!0&&L.updateMatrixWorld(),wt.enabled===!0&&wt.isPresenting===!0&&(T===null||T.isCompositing()===!1)&&(wt.cameraAutoUpdate===!0&&wt.updateCamera(L),L=wt.getCamera()),S.isScene===!0&&S.onBeforeRender(C,S,L,tt),b=at.get(S,y.length),b.init(L),b.state.textureUnits=q.getTextureUnits(),y.push(b),Jt.multiplyMatrices(L.projectionMatrix,L.matrixWorldInverse),Zt.setFromProjectionMatrix(Jt,mi,L.reversedDepth),Se=this.localClippingEnabled,ae=It.init(this.clippingPlanes,Se),E=ht.get(S,w.length),E.init(),w.push(E),wt.enabled===!0&&wt.isPresenting===!0){let xt=C.xr.getDepthSensingMesh();xt!==null&&uu(xt,L,-1/0,C.sortObjects)}uu(S,L,0,C.sortObjects),E.finish(),U!==null&&U.updateLights(b.state.lightsArray),C.sortObjects===!0&&E.sort(yt,Gt),De=wt.enabled===!1||wt.isPresenting===!1||wt.hasDepthSensing()===!1,De&&Ht.addToRenderList(E,S),this.info.render.frame++,this.info.autoReset===!0&&this.info.reset(),ae===!0&&It.beginShadows();let G=b.state.shadowsArray;if(Ut.render(G,S,L),ae===!0&&It.endShadows(),(z&&T.hasRenderPass())===!1){let xt=E.opaque,dt=E.transmissive;if(b.setupLights(),L.isArrayCamera){let bt=L.cameras;if(dt.length>0)for(let Rt=0,Xt=bt.length;Rt<Xt;Rt++){let jt=bt[Rt];Fp(xt,dt,S,jt)}De&&Ht.render(S);for(let Rt=0,Xt=bt.length;Rt<Xt;Rt++){let jt=bt[Rt];Up(E,S,jt,jt.viewport)}}else dt.length>0&&Fp(xt,dt,S,L),De&&Ht.render(S),Up(E,S,L)}tt!==null&&$===0&&(q.updateMultisampleRenderTarget(tt),q.updateRenderTargetMipmap(tt)),z&&T.end(C),S.isScene===!0&&S.onAfterRender(C,S,L),pt.resetDefaultState(),X=-1,j=null,y.pop(),y.length>0?(b=y[y.length-1],q.setTextureUnits(b.state.textureUnits),ae===!0&&It.setGlobalState(C.clippingPlanes,b.state.camera)):b=null,w.pop(),w.length>0?E=w[w.length-1]:E=null,U!==null&&U.renderEnd()};function uu(S,L,H,z){if(S.visible===!1)return;if(S.layers.test(L.layers)){if(S.isGroup)H=S.renderOrder;else if(S.isLOD)S.autoUpdate===!0&&S.update(L);else if(S.isLightProbeGrid)b.pushLightProbeGrid(S);else if(S.isLight)b.pushLight(S),S.castShadow&&b.pushShadow(S);else if(S.isSprite){if(!S.frustumCulled||S.intersectsFrustum(Zt)){z&&on.setFromMatrixPosition(S.matrixWorld).applyMatrix4(Jt);let xt=Q.update(S),dt=S.material;dt.visible&&E.push(S,xt,dt,H,on.z,null,L)}}else if((S.isMesh||S.isLine||S.isPoints)&&(!S.frustumCulled||S.intersectsFrustum(Zt))){let xt=Q.update(S),dt=S.material;if(z&&(S.boundingSphere!==void 0?(S.boundingSphere===null&&S.computeBoundingSphere(),on.copy(S.boundingSphere.center)):(xt.boundingSphere===null&&xt.computeBoundingSphere(),on.copy(xt.boundingSphere.center)),on.applyMatrix4(S.matrixWorld).applyMatrix4(Jt)),Array.isArray(dt)){let bt=xt.groups;for(let Rt=0,Xt=bt.length;Rt<Xt;Rt++){let jt=bt[Rt],Et=dt[jt.materialIndex];Et&&Et.visible&&E.push(S,xt,Et,H,on.z,jt,L)}}else dt.visible&&E.push(S,xt,dt,H,on.z,null,L)}}let ft=S.children;for(let xt=0,dt=ft.length;xt<dt;xt++)uu(ft[xt],L,H,z)}function Up(S,L,H,z){let{opaque:G,transmissive:ft,transparent:xt}=S;b.setupLightsView(H),ae===!0&&It.setGlobalState(C.clippingPlanes,H),z&&x.viewport(Y.copy(z)),G.length>0&&ja(G,L,H),ft.length>0&&ja(ft,L,H),xt.length>0&&ja(xt,L,H),x.buffers.depth.setTest(!0),x.buffers.depth.setMask(!0),x.buffers.color.setMask(!0),x.setPolygonOffset(!1)}function Fp(S,L,H,z){if((H.isScene===!0?H.overrideMaterial:null)!==null)return;if(b.state.transmissionRenderTarget[z.id]===void 0){let Et=ge.has("EXT_color_buffer_half_float")||ge.has("EXT_color_buffer_float");b.state.transmissionRenderTarget[z.id]=new In(1,1,{generateMipmaps:!0,type:Et?vi:Pn,minFilter:Pi,samples:Math.max(4,R.samples),stencilBuffer:r,resolveDepthBuffer:!1,resolveStencilBuffer:!1,storeMultisampledDepthBuffer:!1,storeMultisampledStencilBuffer:!1,colorSpace:Qt.workingColorSpace})}let ft=b.state.transmissionRenderTarget[z.id],xt=z.viewport||Y;ft.setSize(xt.z*C.transmissionResolutionScale,xt.w*C.transmissionResolutionScale);let dt=C.getRenderTarget(),bt=C.getActiveCubeFace(),Rt=C.getActiveMipmapLevel();C.setRenderTarget(ft),C.getClearColor(he),Kt=C.getClearAlpha(),Kt<1&&C.setClearColor(16777215,.5),C.clear(),De&&Ht.render(H);let Xt=C.toneMapping;C.toneMapping=_i;let jt=z.viewport;if(z.viewport!==void 0&&(z.viewport=void 0),b.setupLightsView(z),ae===!0&&It.setGlobalState(C.clippingPlanes,z),ja(S,H,z),q.updateMultisampleRenderTarget(ft),q.updateRenderTargetMipmap(ft),ge.has("WEBGL_multisampled_render_to_texture")===!1){let Et=!1;for(let pe=0,$e=L.length;pe<$e;pe++){let Ae=L[pe],{object:ve,geometry:gn,material:gt,group:bn}=Ae;if(gt.side===ni&&ve.layers.test(z.layers)){let se=gt.side;gt.side=Tn,gt.needsUpdate=!0,Op(ve,H,z,gn,gt,bn),gt.side=se,gt.needsUpdate=!0,Et=!0}}Et===!0&&(q.updateMultisampleRenderTarget(ft),q.updateRenderTargetMipmap(ft))}C.setRenderTarget(dt,bt,Rt),C.setClearColor(he,Kt),jt!==void 0&&(z.viewport=jt),C.toneMapping=Xt}function ja(S,L,H){let z=L.isScene===!0?L.overrideMaterial:null;for(let G=0,ft=S.length;G<ft;G++){let xt=S[G],{object:dt,geometry:bt,group:Rt}=xt,Xt=xt.material;Xt.allowOverride===!0&&z!==null&&(Xt=z),dt.layers.test(H.layers)&&Op(dt,L,H,bt,Xt,Rt)}}function Op(S,L,H,z,G,ft){U!==null&&G.isNodeMaterial&&U.setObject(S,G),S.onBeforeRender(C,L,H,z,G,ft),S.modelViewMatrix.multiplyMatrices(H.matrixWorldInverse,S.matrixWorld),S.normalMatrix.getNormalMatrix(S.modelViewMatrix),G.onBeforeRender(C,L,H,z,S,ft),G.transparent===!0&&G.side===ni&&G.forceSinglePass===!1?(G.side=Tn,G.needsUpdate=!0,C.renderBufferDirect(H,L,z,G,S,ft),G.side=Is,G.needsUpdate=!0,C.renderBufferDirect(H,L,z,G,S,ft),G.side=ni):C.renderBufferDirect(H,L,z,G,S,ft),S.onAfterRender(C,L,H,z,G,ft)}function Ja(S,L,H){L.isScene!==!0&&(L=Cn);let z=V.get(S),G=b.state.lights,ft=b.state.shadowsArray,xt=G.state.version,dt=ot.getParameters(S,G.state,ft,L,H,b.state.lightProbeGridArray),bt=ot.getProgramCacheKey(dt),Rt=z.programs;z.environment=S.isMeshStandardMaterial||S.isMeshLambertMaterial||S.isMeshPhongMaterial?L.environment:null,z.fog=L.fog;let Xt=S.isMeshStandardMaterial||S.isMeshLambertMaterial&&!S.envMap||S.isMeshPhongMaterial&&!S.envMap;z.envMap=it.get(S.envMap||z.environment,Xt),z.envMapRotation=z.environment!==null&&S.envMap===null?L.environmentRotation:S.envMapRotation,Rt===void 0&&(S.addEventListener("dispose",Ti),Rt=new Map,z.programs=Rt);let jt=Rt.get(bt);if(jt!==void 0){if(z.currentProgram===jt&&z.lightsStateVersion===xt)return kp(S,dt),jt}else dt.uniforms=ot.getUniforms(S),U!==null&&S.isNodeMaterial&&U.build(S,H,dt),S.onBeforeCompile(dt,C),jt=ot.acquireProgram(dt,bt),Rt.set(bt,jt),z.uniforms=dt.uniforms;let Et=z.uniforms;return(!S.isShaderMaterial&&!S.isRawShaderMaterial||S.clipping===!0)&&(Et.clippingPlanes=It.uniform),kp(S,dt),z.needsLights=Jx(S),z.lightsStateVersion=xt,z.needsLights&&(Et.ambientLightColor.value=G.state.ambient,Et.lightProbe.value=G.state.probe,Et.sunLights.value=G.state.sun,Et.sunLightShadows.value=G.state.sunShadow,Et.directionalLights.value=G.state.directional,Et.directionalLightShadows.value=G.state.directionalShadow,Et.spotLights.value=G.state.spot,Et.spotLightShadows.value=G.state.spotShadow,Et.rectAreaLights.value=G.state.rectArea,Et.ltc_1.value=G.state.rectAreaLTC1,Et.ltc_2.value=G.state.rectAreaLTC2,Et.pointLights.value=G.state.point,Et.pointLightShadows.value=G.state.pointShadow,Et.hemisphereLights.value=G.state.hemi,Et.sunShadowMatrix.value=G.state.sunShadowMatrix,Et.sunShadowCascade.value=G.state.sunShadowCascade,Et.directionalShadowMatrix.value=G.state.directionalShadowMatrix,Et.spotLightMatrix.value=G.state.spotLightMatrix,Et.spotLightMap.value=G.state.spotLightMap,Et.pointShadowMatrix.value=G.state.pointShadowMatrix),z.lightProbeGrid=b.state.lightProbeGridArray.length>0,z.currentProgram=jt,z.uniformsList=null,jt}function Bp(S){if(S.uniformsList===null){let L=S.currentProgram.getUniforms();S.uniformsList=uo.seqWithValue(L.seq,S.uniforms)}return S.uniformsList}function kp(S,L){let H=V.get(S);H.outputColorSpace=L.outputColorSpace,H.batching=L.batching,H.batchingColor=L.batchingColor,H.instancing=L.instancing,H.instancingColor=L.instancingColor,H.instancingMorph=L.instancingMorph,H.skinning=L.skinning,H.morphTargets=L.morphTargets,H.morphNormals=L.morphNormals,H.morphColors=L.morphColors,H.morphTargetsCount=L.morphTargetsCount,H.numClippingPlanes=L.numClippingPlanes,H.numIntersection=L.numClipIntersection,H.vertexAlphas=L.vertexAlphas,H.vertexTangents=L.vertexTangents,H.toneMapping=L.toneMapping}function Kx(S,L){if(S.length===0)return null;if(S.length===1)return S[0].texture!==null?S[0]:null;v.setFromMatrixPosition(L.matrixWorld);for(let H=0,z=S.length;H<z;H++){let G=S[H];if(G.texture!==null&&G.boundingBox.containsPoint(v))return G}return null}function Zx(S,L,H,z,G){L.isScene!==!0&&(L=Cn),q.resetTextureUnits();let ft=L.fog,xt=z.isMeshStandardMaterial||z.isMeshLambertMaterial||z.isMeshPhongMaterial?L.environment:null,dt=tt===null?C.outputColorSpace:tt.isXRRenderTarget===!0?tt.texture.colorSpace:Qt.workingColorSpace,bt=z.isMeshStandardMaterial||z.isMeshLambertMaterial&&!z.envMap||z.isMeshPhongMaterial&&!z.envMap,Rt=it.get(z.envMap||xt,bt),Xt=z.vertexColors===!0&&!!H.attributes.color&&H.attributes.color.itemSize===4,jt=!!H.attributes.tangent&&(!!z.normalMap||z.anisotropy>0),Et=!!H.morphAttributes.position,pe=!!H.morphAttributes.normal,$e=!!H.morphAttributes.color,Ae=_i;z.toneMapped&&(tt===null||tt.isXRRenderTarget===!0)&&(Ae=C.toneMapping);let ve=H.morphAttributes.position||H.morphAttributes.normal||H.morphAttributes.color,gn=ve!==void 0?ve.length:0,gt=V.get(z),bn=b.state.lights;if(ae===!0&&(Se===!0||S!==j)){let be=S===j&&z.id===X;It.setState(z,S,be)}let se=!1;z.version===gt.__version?(gt.needsLights&&gt.lightsStateVersion!==bn.state.version||gt.outputColorSpace!==dt||G.isBatchedMesh&&gt.batching===!1||!G.isBatchedMesh&&gt.batching===!0||G.isBatchedMesh&&gt.batchingColor===!0&&G._colorsTexture===null||G.isBatchedMesh&&gt.batchingColor===!1&&G._colorsTexture!==null||G.isInstancedMesh&&gt.instancing===!1||!G.isInstancedMesh&&gt.instancing===!0||G.isSkinnedMesh&&gt.skinning===!1||!G.isSkinnedMesh&&gt.skinning===!0||G.isInstancedMesh&&gt.instancingColor===!0&&G.instanceColor===null||G.isInstancedMesh&&gt.instancingColor===!1&&G.instanceColor!==null||G.isInstancedMesh&&gt.instancingMorph===!0&&G.morphTexture===null||G.isInstancedMesh&&gt.instancingMorph===!1&&G.morphTexture!==null||gt.envMap!==Rt||z.fog===!0&&gt.fog!==ft||gt.numClippingPlanes!==void 0&&(gt.numClippingPlanes!==It.numPlanes||gt.numIntersection!==It.numIntersection)||gt.vertexAlphas!==Xt||gt.vertexTangents!==jt||gt.morphTargets!==Et||gt.morphNormals!==pe||gt.morphColors!==$e||gt.toneMapping!==Ae||gt.morphTargetsCount!==gn||!!gt.lightProbeGrid!=b.state.lightProbeGridArray.length>0)&&(se=!0):(se=!0,gt.__version=z.version);let ti=gt.currentProgram;se===!0&&(ti=Ja(z,L,G),U&&z.isNodeMaterial&&U.onUpdateProgram(z,ti,gt));let wi=!1,fs=!1,Cr=!1,ye=ti.getUniforms(),Ge=gt.uniforms;if(x.useProgram(ti.program)&&(wi=!0,fs=!0,Cr=!0),z.id!==X&&(X=z.id,fs=!0),gt.needsLights){let be=Kx(b.state.lightProbeGridArray,G);gt.lightProbeGrid!==be&&(gt.lightProbeGrid=be,fs=!0)}if(wi||j!==S){x.buffers.depth.getReversed()&&S.reversedDepth!==!0&&(S._reversedDepth=!0,S.updateProjectionMatrix()),ye.setValue(N,"projectionMatrix",S.projectionMatrix),ye.setValue(N,"viewMatrix",S.matrixWorldInverse);let ms=ye.map.cameraPosition;ms!==void 0&&ms.setValue(N,Ce.setFromMatrixPosition(S.matrixWorld)),R.logarithmicDepthBuffer&&ye.setValue(N,"logDepthBufFC",2/(Math.log(S.far+1)/Math.LN2)),(z.isMeshPhongMaterial||z.isMeshToonMaterial||z.isMeshLambertMaterial||z.isMeshBasicMaterial||z.isMeshStandardMaterial||z.isShaderMaterial)&&ye.setValue(N,"isOrthographic",S.isOrthographicCamera===!0),j!==S&&(j=S,fs=!0,Cr=!0)}if(gt.needsLights&&(bn.state.sunShadowMap.length>0&&ye.setValue(N,"sunShadowMap",bn.state.sunShadowMap,q),bn.state.directionalShadowMap.length>0&&ye.setValue(N,"directionalShadowMap",bn.state.directionalShadowMap,q),bn.state.spotShadowMap.length>0&&ye.setValue(N,"spotShadowMap",bn.state.spotShadowMap,q),bn.state.pointShadowMap.length>0&&ye.setValue(N,"pointShadowMap",bn.state.pointShadowMap,q)),G.isSkinnedMesh){ye.setOptional(N,G,"bindMatrix"),ye.setOptional(N,G,"bindMatrixInverse");let be=G.skeleton;be&&(be.boneTexture===null&&be.computeBoneTexture(),ye.setValue(N,"boneTexture",be.boneTexture,q))}G.isBatchedMesh&&(ye.setOptional(N,G,"batchingTexture"),ye.setValue(N,"batchingTexture",G._matricesTexture,q),ye.setOptional(N,G,"batchingIdTexture"),ye.setValue(N,"batchingIdTexture",G._indirectTexture,q),ye.setOptional(N,G,"batchingColorTexture"),G._colorsTexture!==null&&ye.setValue(N,"batchingColorTexture",G._colorsTexture,q));let ps=H.morphAttributes;if((ps.position!==void 0||ps.normal!==void 0||ps.color!==void 0)&&D.update(G,H,ti),(fs||gt.receiveShadow!==G.receiveShadow)&&(gt.receiveShadow=G.receiveShadow,ye.setValue(N,"receiveShadow",G.receiveShadow)),(z.isMeshStandardMaterial||z.isMeshLambertMaterial||z.isMeshPhongMaterial)&&z.envMap===null&&L.environment!==null&&(Ge.envMapIntensity.value=L.environmentIntensity),Ge.dfgLUT!==void 0&&(Ge.dfgLUT.value=Bb()),fs){if(ye.setValue(N,"toneMappingExposure",C.toneMappingExposure),gt.needsLights&&jx(Ge,Cr),ft&&z.fog===!0&&Ct.refreshFogUniforms(Ge,ft),Ct.refreshMaterialUniforms(Ge,z,et,K,b.state.transmissionRenderTarget[S.id]),gt.needsLights&&gt.lightProbeGrid){let be=gt.lightProbeGrid;Ge.probesSH.value=be.texture,Ge.probesMin.value.copy(be.boundingBox.min),Ge.probesMax.value.copy(be.boundingBox.max),Ge.probesResolution.value.copy(be.resolution)}uo.upload(N,Bp(gt),Ge,q)}if(z.isShaderMaterial&&z.uniformsNeedUpdate===!0&&(uo.upload(N,Bp(gt),Ge,q),z.uniformsNeedUpdate=!1),z.isSpriteMaterial&&ye.setValue(N,"center",G.center),ye.setValue(N,"modelViewMatrix",G.modelViewMatrix),ye.setValue(N,"normalMatrix",G.normalMatrix),ye.setValue(N,"modelMatrix",G.matrixWorld),z.uniformsGroups!==void 0){let be=z.uniformsGroups;for(let ms=0,Ir=be.length;ms<Ir;ms++){let Gp=be[ms];nt.update(Gp,ti),nt.bind(Gp,ti)}}return ti}function jx(S,L){S.ambientLightColor.needsUpdate=L,S.lightProbe.needsUpdate=L,S.sunLights.needsUpdate=L,S.sunLightShadows.needsUpdate=L,S.directionalLights.needsUpdate=L,S.directionalLightShadows.needsUpdate=L,S.pointLights.needsUpdate=L,S.pointLightShadows.needsUpdate=L,S.spotLights.needsUpdate=L,S.spotLightShadows.needsUpdate=L,S.rectAreaLights.needsUpdate=L,S.hemisphereLights.needsUpdate=L}function Jx(S){return S.isMeshLambertMaterial||S.isMeshToonMaterial||S.isMeshPhongMaterial||S.isMeshStandardMaterial||S.isShadowMaterial||S.isShaderMaterial&&S.lights===!0}this.getActiveCubeFace=function(){return W},this.getActiveMipmapLevel=function(){return $},this.getRenderTarget=function(){return tt},this.setRenderTargetTextures=function(S,L,H){let z=V.get(S);z.__autoAllocateDepthBuffer=S.resolveDepthBuffer===!1,z.__autoAllocateDepthBuffer===!1&&(z.__useRenderToTexture=!1),V.get(S.texture).__webglTexture=L,V.get(S.depthTexture).__webglTexture=z.__autoAllocateDepthBuffer?void 0:H,z.__hasExternalTextures=!0},this.setRenderTargetFramebuffer=function(S,L){let H=V.get(S);H.__webglFramebuffer=L,H.__useDefaultFramebuffer=L===void 0},this.setRenderTarget=function(S,L=0,H=0){tt=S,W=L,$=H;let z=null,G=!1,ft=!1;if(S){let dt=V.get(S);if(dt.__useDefaultFramebuffer!==void 0){x.bindFramebuffer(N.FRAMEBUFFER,dt.__webglFramebuffer),Y.copy(S.viewport),Mt.copy(S.scissor),St=S.scissorTest,x.viewport(Y),x.scissor(Mt),x.setScissorTest(St),X=-1;return}else if(dt.__webglFramebuffer===void 0)q.setupRenderTarget(S);else if(dt.__hasExternalTextures)q.rebindTextures(S,V.get(S.texture).__webglTexture,V.get(S.depthTexture).__webglTexture);else if(S.depthBuffer){let Xt=S.depthTexture;if(dt.__boundDepthTexture!==Xt){if(Xt!==null&&V.has(Xt)&&(S.width!==Xt.image.width||S.height!==Xt.image.height))throw new Error("THREE.WebGLRenderer: Attached DepthTexture is initialized to the incorrect size.");q.setupDepthRenderbuffer(S)}}let bt=S.texture;(bt.isData3DTexture||bt.isDataArrayTexture||bt.isCompressedArrayTexture)&&(ft=!0);let Rt=V.get(S).__webglFramebuffer;S.isWebGLCubeRenderTarget?(Array.isArray(Rt[L])?z=Rt[L][H]:z=Rt[L],G=!0):S.samples>0&&q.useMultisampledRTT(S)===!1?z=V.get(S).__webglMultisampledFramebuffer:Array.isArray(Rt)?z=Rt[H]:z=Rt,Y.copy(S.viewport),Mt.copy(S.scissor),St=S.scissorTest}else Y.copy(_t).multiplyScalar(et).floor(),Mt.copy(qt).multiplyScalar(et).floor(),St=Qe;if(H!==0&&(z=O),x.bindFramebuffer(N.FRAMEBUFFER,z)&&x.drawBuffers(S,z),x.viewport(Y),x.scissor(Mt),x.setScissorTest(St),G){let dt=V.get(S.texture);N.framebufferTexture2D(N.FRAMEBUFFER,N.COLOR_ATTACHMENT0,N.TEXTURE_CUBE_MAP_POSITIVE_X+L,dt.__webglTexture,H)}else if(ft){let dt=L;for(let bt=0;bt<S.textures.length;bt++){let Rt=V.get(S.textures[bt]);N.framebufferTextureLayer(N.FRAMEBUFFER,N.COLOR_ATTACHMENT0+bt,Rt.__webglTexture,H,dt)}}else if(S!==null&&H!==0){let dt=V.get(S.texture);N.framebufferTexture2D(N.FRAMEBUFFER,N.COLOR_ATTACHMENT0,N.TEXTURE_2D,dt.__webglTexture,H)}X=-1};function zp(S){let L=V.get(S);return(L.__readFormat!==S.format||L.__readType!==S.type)&&(L.__readFormat=S.format,L.__readType=S.type,L.__formatReadable=R.textureFormatReadable(S.format),L.__typeReadable=R.textureTypeReadable(S.type)),L}this.readRenderTargetPixels=function(S,L,H,z,G,ft,xt,dt=0){if(!(S&&S.isWebGLRenderTarget)){Bt("WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");return}let bt=V.get(S).__webglFramebuffer;if(S.isWebGLCubeRenderTarget&&xt!==void 0&&(bt=bt[xt]),bt){x.bindFramebuffer(N.FRAMEBUFFER,bt);try{let Rt=S.textures[dt],Xt=Rt.format,jt=Rt.type;S.textures.length>1&&N.readBuffer(N.COLOR_ATTACHMENT0+dt);let Et=zp(Rt);if(Et.__formatReadable===!1){Bt("WebGLRenderer.readRenderTargetPixels: renderTarget is not in RGBA or implementation defined format.");return}if(Et.__typeReadable===!1){Bt("WebGLRenderer.readRenderTargetPixels: renderTarget is not in UnsignedByteType or implementation defined type.");return}L>=0&&L<=S.width-z&&H>=0&&H<=S.height-G&&N.readPixels(L,H,z,G,lt.convert(Xt),lt.convert(jt),ft)}finally{let Rt=tt!==null?V.get(tt).__webglFramebuffer:null;x.bindFramebuffer(N.FRAMEBUFFER,Rt)}}},this.readRenderTargetPixelsAsync=async function(S,L,H,z,G,ft,xt,dt=0){if(!(S&&S.isWebGLRenderTarget))throw new Error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let bt=V.get(S).__webglFramebuffer;if(S.isWebGLCubeRenderTarget&&xt!==void 0&&(bt=bt[xt]),bt)if(L>=0&&L<=S.width-z&&H>=0&&H<=S.height-G){x.bindFramebuffer(N.FRAMEBUFFER,bt);let Rt=S.textures[dt],Xt=Rt.format,jt=Rt.type;S.textures.length>1&&N.readBuffer(N.COLOR_ATTACHMENT0+dt);let Et=zp(Rt);if(Et.__formatReadable===!1)throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in RGBA or implementation defined format.");if(Et.__typeReadable===!1)throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in UnsignedByteType or implementation defined type.");let pe=N.createBuffer();N.bindBuffer(N.PIXEL_PACK_BUFFER,pe),N.bufferData(N.PIXEL_PACK_BUFFER,ft.byteLength,N.STREAM_READ),N.readPixels(L,H,z,G,lt.convert(Xt),lt.convert(jt),0),N.bindBuffer(N.PIXEL_PACK_BUFFER,null);let $e=tt!==null?V.get(tt).__webglFramebuffer:null;x.bindFramebuffer(N.FRAMEBUFFER,$e);let Ae=N.fenceSync(N.SYNC_GPU_COMMANDS_COMPLETE,0);return N.flush(),await Ym(N,Ae,4),N.bindBuffer(N.PIXEL_PACK_BUFFER,pe),N.getBufferSubData(N.PIXEL_PACK_BUFFER,0,ft),N.bindBuffer(N.PIXEL_PACK_BUFFER,null),N.deleteBuffer(pe),N.deleteSync(Ae),ft}else throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: requested read bounds are out of range.")},this.copyFramebufferToTexture=function(S,L=null,H=0){let z=Math.pow(2,-H),G=Math.floor(S.image.width*z),ft=Math.floor(S.image.height*z),xt=L!==null?L.x:0,dt=L!==null?L.y:0;q.setTexture2D(S,0),N.copyTexSubImage2D(N.TEXTURE_2D,H,0,0,xt,dt,G,ft),x.unbindTexture()},this.copyTextureToTexture=function(S,L,H=null,z=null,G=0,ft=0){let xt,dt,bt,Rt,Xt,jt,Et,pe,$e,Ae=S.isCompressedTexture?S.mipmaps[ft]:S.image;if(H!==null)xt=H.max.x-H.min.x,dt=H.max.y-H.min.y,bt=H.isBox3?H.max.z-H.min.z:1,Rt=H.min.x,Xt=H.min.y,jt=H.isBox3?H.min.z:0;else{let Ge=Math.pow(2,-G);xt=Math.floor(Ae.width*Ge),dt=Math.floor(Ae.height*Ge),S.isDataArrayTexture?bt=Ae.depth:S.isData3DTexture?bt=Math.floor(Ae.depth*Ge):bt=1,Rt=0,Xt=0,jt=0}z!==null?(Et=z.x,pe=z.y,$e=z.z):(Et=0,pe=0,$e=0);let ve=lt.convert(L.format),gn=lt.convert(L.type),gt;L.isData3DTexture?(q.setTexture3D(L,0),gt=N.TEXTURE_3D):L.isDataArrayTexture||L.isCompressedArrayTexture?(q.setTexture2DArray(L,0),gt=N.TEXTURE_2D_ARRAY):(q.setTexture2D(L,0),gt=N.TEXTURE_2D),x.activeTexture(N.TEXTURE0),x.pixelStorei(N.UNPACK_FLIP_Y_WEBGL,L.flipY),x.pixelStorei(N.UNPACK_PREMULTIPLY_ALPHA_WEBGL,L.premultiplyAlpha),x.pixelStorei(N.UNPACK_ALIGNMENT,L.unpackAlignment);let bn=x.getParameter(N.UNPACK_ROW_LENGTH),se=x.getParameter(N.UNPACK_IMAGE_HEIGHT),ti=x.getParameter(N.UNPACK_SKIP_PIXELS),wi=x.getParameter(N.UNPACK_SKIP_ROWS),fs=x.getParameter(N.UNPACK_SKIP_IMAGES);x.pixelStorei(N.UNPACK_ROW_LENGTH,Ae.width),x.pixelStorei(N.UNPACK_IMAGE_HEIGHT,Ae.height),x.pixelStorei(N.UNPACK_SKIP_PIXELS,Rt),x.pixelStorei(N.UNPACK_SKIP_ROWS,Xt),x.pixelStorei(N.UNPACK_SKIP_IMAGES,jt);let Cr=S.isDataArrayTexture||S.isData3DTexture,ye=L.isDataArrayTexture||L.isData3DTexture;if(S.isDepthTexture){let Ge=V.get(S),ps=V.get(L),be=V.get(Ge.__renderTarget),ms=V.get(ps.__renderTarget);x.bindFramebuffer(N.READ_FRAMEBUFFER,be.__webglFramebuffer),x.bindFramebuffer(N.DRAW_FRAMEBUFFER,ms.__webglFramebuffer);for(let Ir=0;Ir<bt;Ir++)Cr&&(N.framebufferTextureLayer(N.READ_FRAMEBUFFER,N.COLOR_ATTACHMENT0,V.get(S).__webglTexture,G,jt+Ir),N.framebufferTextureLayer(N.DRAW_FRAMEBUFFER,N.COLOR_ATTACHMENT0,V.get(L).__webglTexture,ft,$e+Ir)),N.blitFramebuffer(Rt,Xt,xt,dt,Et,pe,xt,dt,N.DEPTH_BUFFER_BIT,N.NEAREST);x.bindFramebuffer(N.READ_FRAMEBUFFER,null),x.bindFramebuffer(N.DRAW_FRAMEBUFFER,null)}else if(G!==0||S.isRenderTargetTexture||V.has(S)){let Ge=V.get(S),ps=V.get(L);x.bindFramebuffer(N.READ_FRAMEBUFFER,I),x.bindFramebuffer(N.DRAW_FRAMEBUFFER,F);for(let be=0;be<bt;be++)Cr?N.framebufferTextureLayer(N.READ_FRAMEBUFFER,N.COLOR_ATTACHMENT0,Ge.__webglTexture,G,jt+be):N.framebufferTexture2D(N.READ_FRAMEBUFFER,N.COLOR_ATTACHMENT0,N.TEXTURE_2D,Ge.__webglTexture,G),ye?N.framebufferTextureLayer(N.DRAW_FRAMEBUFFER,N.COLOR_ATTACHMENT0,ps.__webglTexture,ft,$e+be):N.framebufferTexture2D(N.DRAW_FRAMEBUFFER,N.COLOR_ATTACHMENT0,N.TEXTURE_2D,ps.__webglTexture,ft),G!==0?N.blitFramebuffer(Rt,Xt,xt,dt,Et,pe,xt,dt,N.COLOR_BUFFER_BIT,N.NEAREST):ye?N.copyTexSubImage3D(gt,ft,Et,pe,$e+be,Rt,Xt,xt,dt):N.copyTexSubImage2D(gt,ft,Et,pe,Rt,Xt,xt,dt);x.bindFramebuffer(N.READ_FRAMEBUFFER,null),x.bindFramebuffer(N.DRAW_FRAMEBUFFER,null)}else ye?S.isDataTexture||S.isData3DTexture?N.texSubImage3D(gt,ft,Et,pe,$e,xt,dt,bt,ve,gn,Ae.data):L.isCompressedArrayTexture?N.compressedTexSubImage3D(gt,ft,Et,pe,$e,xt,dt,bt,ve,Ae.data):N.texSubImage3D(gt,ft,Et,pe,$e,xt,dt,bt,ve,gn,Ae):S.isDataTexture?N.texSubImage2D(N.TEXTURE_2D,ft,Et,pe,xt,dt,ve,gn,Ae.data):S.isCompressedTexture?N.compressedTexSubImage2D(N.TEXTURE_2D,ft,Et,pe,Ae.width,Ae.height,ve,Ae.data):N.texSubImage2D(N.TEXTURE_2D,ft,Et,pe,xt,dt,ve,gn,Ae);x.pixelStorei(N.UNPACK_ROW_LENGTH,bn),x.pixelStorei(N.UNPACK_IMAGE_HEIGHT,se),x.pixelStorei(N.UNPACK_SKIP_PIXELS,ti),x.pixelStorei(N.UNPACK_SKIP_ROWS,wi),x.pixelStorei(N.UNPACK_SKIP_IMAGES,fs),ft===0&&L.generateMipmaps&&N.generateMipmap(gt),x.unbindTexture()},this.initRenderTarget=function(S){V.get(S).__webglFramebuffer===void 0&&q.setupRenderTarget(S)},this.initTexture=function(S){S.isCubeTexture?q.setTextureCube(S,0):S.isData3DTexture?q.setTexture3D(S,0):S.isDataArrayTexture||S.isCompressedArrayTexture?q.setTexture2DArray(S,0):q.setTexture2D(S,0),x.unbindTexture()},this.resetState=function(){W=0,$=0,tt=null,x.reset(),pt.reset()},typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}get coordinateSystem(){return mi}get outputColorSpace(){return this._outputColorSpace}set outputColorSpace(t){this._outputColorSpace=t;let n=this.getContext();n.drawingBufferColorSpace=Qt._getDrawingBufferColorSpace(t),n.unpackColorSpace=Qt._getUnpackColorSpace()}};var T0={type:"change"},Ud={type:"start"},R0={type:"end"},ql=new Qr,w0=new Vn,kb=Math.cos(70*Ns.DEG2RAD),nn=new k,Ln=2*Math.PI,_e={NONE:-1,ROTATE:0,DOLLY:1,PAN:2,TOUCH_ROTATE:3,TOUCH_PAN:4,TOUCH_DOLLY_PAN:5,TOUCH_DOLLY_ROTATE:6},Nd=1e-6,Kl=class extends aa{constructor(t,n=null){super(t,n),this.state=_e.NONE,this.target=new k,this.cursor=new k,this.minDistance=0,this.maxDistance=1/0,this.minZoom=0,this.maxZoom=1/0,this.minTargetRadius=0,this.maxTargetRadius=1/0,this.minPolarAngle=0,this.maxPolarAngle=Math.PI,this.minAzimuthAngle=-1/0,this.maxAzimuthAngle=1/0,this.enableDamping=!1,this.dampingFactor=.05,this.enableZoom=!0,this.zoomSpeed=1,this.enableRotate=!0,this.rotateSpeed=1,this.keyRotateSpeed=1,this.enablePan=!0,this.panSpeed=1,this.screenSpacePanning=!0,this.keyPanSpeed=7,this.zoomToCursor=!1,this.autoRotate=!1,this.autoRotateSpeed=2,this.keys={LEFT:"ArrowLeft",UP:"ArrowUp",RIGHT:"ArrowRight",BOTTOM:"ArrowDown"},this.mouseButtons={LEFT:Rs.ROTATE,MIDDLE:Rs.DOLLY,RIGHT:Rs.PAN},this.touches={ONE:Cs.ROTATE,TWO:Cs.DOLLY_PAN},this.target0=this.target.clone(),this.position0=this.object.position.clone(),this.zoom0=this.object.zoom,this._cursorStyle="auto",this._domElementKeyEvents=null,this._lastPosition=new k,this._lastQuaternion=new Wn,this._lastTargetPosition=new k,this._quat=new Wn().setFromUnitVectors(t.up,new k(0,1,0)),this._quatInverse=this._quat.clone().invert(),this._spherical=new io,this._sphericalDelta=new io,this._scale=1,this._panOffset=new k,this._rotateStart=new kt,this._rotateEnd=new kt,this._rotateDelta=new kt,this._panStart=new kt,this._panEnd=new kt,this._panDelta=new kt,this._dollyStart=new kt,this._dollyEnd=new kt,this._dollyDelta=new kt,this._dollyDirection=new k,this._mouse=new kt,this._performCursorZoom=!1,this._pointers=[],this._pointerPositions={},this._controlActive=!1,this._onPointerMove=Gb.bind(this),this._onPointerDown=zb.bind(this),this._onPointerUp=Vb.bind(this),this._onContextMenu=Kb.bind(this),this._onMouseWheel=Xb.bind(this),this._onKeyDown=Yb.bind(this),this._onTouchStart=$b.bind(this),this._onTouchMove=qb.bind(this),this._onMouseDown=Hb.bind(this),this._onMouseMove=Wb.bind(this),this._interceptControlDown=Zb.bind(this),this._interceptControlUp=jb.bind(this),this.domElement!==null&&this.connect(this.domElement),this.update()}set cursorStyle(t){this._cursorStyle=t,t==="grab"?this.domElement.style.cursor="grab":this.domElement.style.cursor="auto"}get cursorStyle(){return this._cursorStyle}connect(t){super.connect(t),this.domElement.addEventListener("pointerdown",this._onPointerDown),this.domElement.addEventListener("pointercancel",this._onPointerUp),this.domElement.addEventListener("contextmenu",this._onContextMenu),this.domElement.addEventListener("wheel",this._onMouseWheel,{passive:!1}),this.domElement.getRootNode().addEventListener("keydown",this._interceptControlDown,{passive:!0,capture:!0}),this.domElement.style.touchAction="none"}disconnect(){this.state=_e.NONE,this.domElement.removeEventListener("pointerdown",this._onPointerDown),this.domElement.ownerDocument.removeEventListener("pointermove",this._onPointerMove),this.domElement.ownerDocument.removeEventListener("pointerup",this._onPointerUp),this.domElement.removeEventListener("pointercancel",this._onPointerUp),this.domElement.removeEventListener("wheel",this._onMouseWheel),this.domElement.removeEventListener("contextmenu",this._onContextMenu),this.stopListenToKeyEvents();let t=this.domElement.getRootNode();t.removeEventListener("keydown",this._interceptControlDown,{capture:!0}),t.removeEventListener("keyup",this._interceptControlUp,{capture:!0}),this._controlActive=!1,this._pointers.length=0,this._pointerPositions={},this.domElement.style.touchAction="",this.domElement.style.cursor="auto"}dispose(){this.disconnect()}getPolarAngle(){return this._spherical.phi}getAzimuthalAngle(){return this._spherical.theta}getDistance(){return this.object.position.distanceTo(this.target)}listenToKeyEvents(t){t.addEventListener("keydown",this._onKeyDown),this._domElementKeyEvents=t}stopListenToKeyEvents(){this._domElementKeyEvents!==null&&(this._domElementKeyEvents.removeEventListener("keydown",this._onKeyDown),this._domElementKeyEvents=null)}saveState(){this.target0.copy(this.target),this.position0.copy(this.object.position),this.zoom0=this.object.zoom}reset(){this.target.copy(this.target0),this.object.position.copy(this.position0),this.object.zoom=this.zoom0,this.object.updateProjectionMatrix(),this.dispatchEvent(T0),this.update(),this.state=_e.NONE}pan(t,n){this._pan(t,n),this.update()}dollyIn(t){this._dollyIn(t),this.update()}dollyOut(t){this._dollyOut(t),this.update()}rotateLeft(t){this._rotateLeft(t),this.update()}rotateUp(t){this._rotateUp(t),this.update()}update(t=null){let n=this.object.position;nn.copy(n).sub(this.target),nn.applyQuaternion(this._quat),this._spherical.setFromVector3(nn),this.autoRotate&&this.state===_e.NONE&&this._rotateLeft(this._getAutoRotationAngle(t)),this.enableDamping?(this._spherical.theta+=this._sphericalDelta.theta*this.dampingFactor,this._spherical.phi+=this._sphericalDelta.phi*this.dampingFactor):(this._spherical.theta+=this._sphericalDelta.theta,this._spherical.phi+=this._sphericalDelta.phi);let i=this.minAzimuthAngle,s=this.maxAzimuthAngle;isFinite(i)&&isFinite(s)&&(i<-Math.PI?i+=Ln:i>Math.PI&&(i-=Ln),s<-Math.PI?s+=Ln:s>Math.PI&&(s-=Ln),i<=s?this._spherical.theta=Math.max(i,Math.min(s,this._spherical.theta)):this._spherical.theta=this._spherical.theta>(i+s)/2?Math.max(i,this._spherical.theta):Math.min(s,this._spherical.theta)),this._spherical.phi=Math.max(this.minPolarAngle,Math.min(this.maxPolarAngle,this._spherical.phi)),this._spherical.makeSafe(),this.enableDamping===!0?this.target.addScaledVector(this._panOffset,this.dampingFactor):this.target.add(this._panOffset),this.target.sub(this.cursor),this.target.clampLength(this.minTargetRadius,this.maxTargetRadius),this.target.add(this.cursor);let r=!1;if(this.zoomToCursor&&this._performCursorZoom||this.object.isOrthographicCamera)this._spherical.radius=this._clampDistance(this._spherical.radius);else{let o=this._spherical.radius;this._spherical.radius=this._clampDistance(this._spherical.radius*this._scale),r=o!=this._spherical.radius}if(nn.setFromSpherical(this._spherical),nn.applyQuaternion(this._quatInverse),n.copy(this.target).add(nn),this.object.lookAt(this.target),this.enableDamping===!0?(this._sphericalDelta.theta*=1-this.dampingFactor,this._sphericalDelta.phi*=1-this.dampingFactor,this._panOffset.multiplyScalar(1-this.dampingFactor)):(this._sphericalDelta.set(0,0,0),this._panOffset.set(0,0,0)),this.zoomToCursor&&this._performCursorZoom){let o=null;if(this.object.isPerspectiveCamera){let a=nn.length();o=this._clampDistance(a*this._scale);let c=a-o;this.object.position.addScaledVector(this._dollyDirection,c),this.object.updateMatrixWorld(),r=!!c}else if(this.object.isOrthographicCamera){let a=new k(this._mouse.x,this._mouse.y,0);a.unproject(this.object);let c=this.object.zoom;this.object.zoom=Math.max(this.minZoom,Math.min(this.maxZoom,this.object.zoom/this._scale)),this.object.updateProjectionMatrix(),r=c!==this.object.zoom;let l=new k(this._mouse.x,this._mouse.y,0);l.unproject(this.object),this.object.position.sub(l).add(a),this.object.updateMatrixWorld(),o=nn.length()}else console.warn("WARNING: OrbitControls.js encountered an unknown camera type - zoom to cursor disabled."),this.zoomToCursor=!1;o!==null&&(this.screenSpacePanning?this.target.set(0,0,-1).transformDirection(this.object.matrix).multiplyScalar(o).add(this.object.position):(ql.origin.copy(this.object.position),ql.direction.set(0,0,-1).transformDirection(this.object.matrix),Math.abs(this.object.up.dot(ql.direction))<kb?this.object.lookAt(this.target):(w0.setFromNormalAndCoplanarPoint(this.object.up,this.target),ql.intersectPlane(w0,this.target))))}else if(this.object.isOrthographicCamera){let o=this.object.zoom;this.object.zoom=Math.max(this.minZoom,Math.min(this.maxZoom,this.object.zoom/this._scale)),o!==this.object.zoom&&(this.object.updateProjectionMatrix(),r=!0)}return this._scale=1,this._performCursorZoom=!1,r||this._lastPosition.distanceToSquared(this.object.position)>Nd||8*(1-this._lastQuaternion.dot(this.object.quaternion))>Nd||this._lastTargetPosition.distanceToSquared(this.target)>Nd?(this.dispatchEvent(T0),this._lastPosition.copy(this.object.position),this._lastQuaternion.copy(this.object.quaternion),this._lastTargetPosition.copy(this.target),!0):!1}_getAutoRotationAngle(t){return t!==null?Ln/60*this.autoRotateSpeed*t:Ln/60/60*this.autoRotateSpeed}_getZoomScale(t){let n=Math.abs(t*.01);return Math.pow(.95,this.zoomSpeed*n)}_rotateLeft(t){this._sphericalDelta.theta-=t}_rotateUp(t){this._sphericalDelta.phi-=t}_panLeft(t,n){nn.setFromMatrixColumn(n,0),nn.multiplyScalar(-t),this._panOffset.add(nn)}_panUp(t,n){this.screenSpacePanning===!0?nn.setFromMatrixColumn(n,1):(nn.setFromMatrixColumn(n,0),nn.crossVectors(this.object.up,nn)),nn.multiplyScalar(t),this._panOffset.add(nn)}_pan(t,n){let i=this.domElement;if(this.object.isPerspectiveCamera){let s=this.object.position;nn.copy(s).sub(this.target);let r=nn.length();r*=Math.tan(this.object.fov/2*Math.PI/180),this._panLeft(2*t*r/i.clientHeight,this.object.matrix),this._panUp(2*n*r/i.clientHeight,this.object.matrix)}else this.object.isOrthographicCamera?(this._panLeft(t*(this.object.right-this.object.left)/this.object.zoom/i.clientWidth,this.object.matrix),this._panUp(n*(this.object.top-this.object.bottom)/this.object.zoom/i.clientHeight,this.object.matrix)):(console.warn("WARNING: OrbitControls.js encountered an unknown camera type - pan disabled."),this.enablePan=!1)}_dollyOut(t){this.object.isPerspectiveCamera||this.object.isOrthographicCamera?this._scale/=t:(console.warn("WARNING: OrbitControls.js encountered an unknown camera type - dolly/zoom disabled."),this.enableZoom=!1)}_dollyIn(t){this.object.isPerspectiveCamera||this.object.isOrthographicCamera?this._scale*=t:(console.warn("WARNING: OrbitControls.js encountered an unknown camera type - dolly/zoom disabled."),this.enableZoom=!1)}_updateZoomParameters(t,n){if(!this.zoomToCursor)return;this._performCursorZoom=!0;let i=this.domElement.getBoundingClientRect(),s=t-i.left,r=n-i.top,o=i.width,a=i.height;this._mouse.x=s/o*2-1,this._mouse.y=-(r/a)*2+1,this._dollyDirection.set(this._mouse.x,this._mouse.y,1).unproject(this.object).sub(this.object.position).normalize()}_clampDistance(t){return Math.max(this.minDistance,Math.min(this.maxDistance,t))}_handleMouseDownRotate(t){this._rotateStart.set(t.clientX,t.clientY)}_handleMouseDownDolly(t){this._updateZoomParameters(t.clientX,t.clientX),this._dollyStart.set(t.clientX,t.clientY)}_handleMouseDownPan(t){this._panStart.set(t.clientX,t.clientY)}_handleMouseMoveRotate(t){this._rotateEnd.set(t.clientX,t.clientY),this._rotateDelta.subVectors(this._rotateEnd,this._rotateStart).multiplyScalar(this.rotateSpeed);let n=this.domElement;this._rotateLeft(Ln*this._rotateDelta.x/n.clientHeight),this._rotateUp(Ln*this._rotateDelta.y/n.clientHeight),this._rotateStart.copy(this._rotateEnd),this.update()}_handleMouseMoveDolly(t){this._dollyEnd.set(t.clientX,t.clientY),this._dollyDelta.subVectors(this._dollyEnd,this._dollyStart),this._dollyDelta.y>0?this._dollyOut(this._getZoomScale(this._dollyDelta.y)):this._dollyDelta.y<0&&this._dollyIn(this._getZoomScale(this._dollyDelta.y)),this._dollyStart.copy(this._dollyEnd),this.update()}_handleMouseMovePan(t){this._panEnd.set(t.clientX,t.clientY),this._panDelta.subVectors(this._panEnd,this._panStart).multiplyScalar(this.panSpeed),this._pan(this._panDelta.x,this._panDelta.y),this._panStart.copy(this._panEnd),this.update()}_handleMouseWheel(t){this._updateZoomParameters(t.clientX,t.clientY),t.deltaY<0?this._dollyIn(this._getZoomScale(t.deltaY)):t.deltaY>0&&this._dollyOut(this._getZoomScale(t.deltaY)),this.update()}_handleKeyDown(t){let n=!1;switch(t.code){case this.keys.UP:t.ctrlKey||t.metaKey||t.shiftKey?this.enableRotate&&this._rotateUp(Ln*this.keyRotateSpeed/this.domElement.clientHeight):this.enablePan&&this._pan(0,this.keyPanSpeed),n=!0;break;case this.keys.BOTTOM:t.ctrlKey||t.metaKey||t.shiftKey?this.enableRotate&&this._rotateUp(-Ln*this.keyRotateSpeed/this.domElement.clientHeight):this.enablePan&&this._pan(0,-this.keyPanSpeed),n=!0;break;case this.keys.LEFT:t.ctrlKey||t.metaKey||t.shiftKey?this.enableRotate&&this._rotateLeft(Ln*this.keyRotateSpeed/this.domElement.clientHeight):this.enablePan&&this._pan(this.keyPanSpeed,0),n=!0;break;case this.keys.RIGHT:t.ctrlKey||t.metaKey||t.shiftKey?this.enableRotate&&this._rotateLeft(-Ln*this.keyRotateSpeed/this.domElement.clientHeight):this.enablePan&&this._pan(-this.keyPanSpeed,0),n=!0;break}n&&(t.preventDefault(),this.update())}_handleTouchStartRotate(t){if(this._pointers.length===1)this._rotateStart.set(t.pageX,t.pageY);else{let n=this._getSecondPointerPosition(t),i=.5*(t.pageX+n.x),s=.5*(t.pageY+n.y);this._rotateStart.set(i,s)}}_handleTouchStartPan(t){if(this._pointers.length===1)this._panStart.set(t.pageX,t.pageY);else{let n=this._getSecondPointerPosition(t),i=.5*(t.pageX+n.x),s=.5*(t.pageY+n.y);this._panStart.set(i,s)}}_handleTouchStartDolly(t){let n=this._getSecondPointerPosition(t),i=t.pageX-n.x,s=t.pageY-n.y,r=Math.sqrt(i*i+s*s);this._dollyStart.set(0,r)}_handleTouchStartDollyPan(t){this.enableZoom&&this._handleTouchStartDolly(t),this.enablePan&&this._handleTouchStartPan(t)}_handleTouchStartDollyRotate(t){this.enableZoom&&this._handleTouchStartDolly(t),this.enableRotate&&this._handleTouchStartRotate(t)}_handleTouchMoveRotate(t){if(this._pointers.length==1)this._rotateEnd.set(t.pageX,t.pageY);else{let i=this._getSecondPointerPosition(t),s=.5*(t.pageX+i.x),r=.5*(t.pageY+i.y);this._rotateEnd.set(s,r)}this._rotateDelta.subVectors(this._rotateEnd,this._rotateStart).multiplyScalar(this.rotateSpeed);let n=this.domElement;this._rotateLeft(Ln*this._rotateDelta.x/n.clientHeight),this._rotateUp(Ln*this._rotateDelta.y/n.clientHeight),this._rotateStart.copy(this._rotateEnd)}_handleTouchMovePan(t){if(this._pointers.length===1)this._panEnd.set(t.pageX,t.pageY);else{let n=this._getSecondPointerPosition(t),i=.5*(t.pageX+n.x),s=.5*(t.pageY+n.y);this._panEnd.set(i,s)}this._panDelta.subVectors(this._panEnd,this._panStart).multiplyScalar(this.panSpeed),this._pan(this._panDelta.x,this._panDelta.y),this._panStart.copy(this._panEnd)}_handleTouchMoveDolly(t){let n=this._getSecondPointerPosition(t),i=t.pageX-n.x,s=t.pageY-n.y,r=Math.sqrt(i*i+s*s);this._dollyEnd.set(0,r),this._dollyDelta.set(0,Math.pow(this._dollyEnd.y/this._dollyStart.y,this.zoomSpeed)),this._dollyOut(this._dollyDelta.y),this._dollyStart.copy(this._dollyEnd);let o=(t.pageX+n.x)*.5,a=(t.pageY+n.y)*.5;this._updateZoomParameters(o,a)}_handleTouchMoveDollyPan(t){this.enableZoom&&this._handleTouchMoveDolly(t),this.enablePan&&this._handleTouchMovePan(t)}_handleTouchMoveDollyRotate(t){this.enableZoom&&this._handleTouchMoveDolly(t),this.enableRotate&&this._handleTouchMoveRotate(t)}_addPointer(t){this._pointers.push(t.pointerId)}_removePointer(t){delete this._pointerPositions[t.pointerId];for(let n=0;n<this._pointers.length;n++)if(this._pointers[n]==t.pointerId){this._pointers.splice(n,1);return}}_isTrackingPointer(t){for(let n=0;n<this._pointers.length;n++)if(this._pointers[n]==t.pointerId)return!0;return!1}_trackPointer(t){let n=this._pointerPositions[t.pointerId];n===void 0&&(n=new kt,this._pointerPositions[t.pointerId]=n),n.set(t.pageX,t.pageY)}_getSecondPointerPosition(t){let n=t.pointerId===this._pointers[0]?this._pointers[1]:this._pointers[0];return this._pointerPositions[n]}_customWheelEvent(t){let n=t.deltaMode,i={clientX:t.clientX,clientY:t.clientY,deltaY:t.deltaY};switch(n){case 1:i.deltaY*=16;break;case 2:i.deltaY*=100;break}return t.ctrlKey&&!this._controlActive&&(i.deltaY*=10),i}};function zb(e){this.enabled!==!1&&(this._pointers.length===0&&(this.domElement.setPointerCapture(e.pointerId),this.domElement.ownerDocument.addEventListener("pointermove",this._onPointerMove),this.domElement.ownerDocument.addEventListener("pointerup",this._onPointerUp)),!this._isTrackingPointer(e)&&(this._addPointer(e),e.pointerType==="touch"?this._onTouchStart(e):this._onMouseDown(e),this._cursorStyle==="grab"&&(this.domElement.style.cursor="grabbing")))}function Gb(e){this.enabled!==!1&&(e.pointerType==="touch"?this._onTouchMove(e):this._onMouseMove(e))}function Vb(e){switch(this._removePointer(e),this._pointers.length){case 0:this.domElement.releasePointerCapture(e.pointerId),this.domElement.ownerDocument.removeEventListener("pointermove",this._onPointerMove),this.domElement.ownerDocument.removeEventListener("pointerup",this._onPointerUp),this.dispatchEvent(R0),this.state=_e.NONE,this._cursorStyle==="grab"&&(this.domElement.style.cursor="grab");break;case 1:let t=this._pointers[0],n=this._pointerPositions[t];this._onTouchStart({pointerId:t,pageX:n.x,pageY:n.y});break}}function Hb(e){let t;switch(e.button){case 0:t=this.mouseButtons.LEFT;break;case 1:t=this.mouseButtons.MIDDLE;break;case 2:t=this.mouseButtons.RIGHT;break;default:t=-1}switch(t){case Rs.DOLLY:if(this.enableZoom===!1)return;this._handleMouseDownDolly(e),this.state=_e.DOLLY;break;case Rs.ROTATE:if(e.ctrlKey||e.metaKey||e.shiftKey){if(this.enablePan===!1)return;this._handleMouseDownPan(e),this.state=_e.PAN}else{if(this.enableRotate===!1)return;this._handleMouseDownRotate(e),this.state=_e.ROTATE}break;case Rs.PAN:if(e.ctrlKey||e.metaKey||e.shiftKey){if(this.enableRotate===!1)return;this._handleMouseDownRotate(e),this.state=_e.ROTATE}else{if(this.enablePan===!1)return;this._handleMouseDownPan(e),this.state=_e.PAN}break;default:this.state=_e.NONE}this.state!==_e.NONE&&this.dispatchEvent(Ud)}function Wb(e){switch(this.state){case _e.ROTATE:if(this.enableRotate===!1)return;this._handleMouseMoveRotate(e);break;case _e.DOLLY:if(this.enableZoom===!1)return;this._handleMouseMoveDolly(e);break;case _e.PAN:if(this.enablePan===!1)return;this._handleMouseMovePan(e);break}}function Xb(e){this.enabled===!1||this.enableZoom===!1||this.state!==_e.NONE||(e.preventDefault(),this.dispatchEvent(Ud),this._handleMouseWheel(this._customWheelEvent(e)),this.dispatchEvent(R0))}function Yb(e){this.enabled!==!1&&this._handleKeyDown(e)}function $b(e){switch(this._trackPointer(e),this._pointers.length){case 1:switch(this.touches.ONE){case Cs.ROTATE:if(this.enableRotate===!1)return;this._handleTouchStartRotate(e),this.state=_e.TOUCH_ROTATE;break;case Cs.PAN:if(this.enablePan===!1)return;this._handleTouchStartPan(e),this.state=_e.TOUCH_PAN;break;default:this.state=_e.NONE}break;case 2:switch(this.touches.TWO){case Cs.DOLLY_PAN:if(this.enableZoom===!1&&this.enablePan===!1)return;this._handleTouchStartDollyPan(e),this.state=_e.TOUCH_DOLLY_PAN;break;case Cs.DOLLY_ROTATE:if(this.enableZoom===!1&&this.enableRotate===!1)return;this._handleTouchStartDollyRotate(e),this.state=_e.TOUCH_DOLLY_ROTATE;break;default:this.state=_e.NONE}break;default:this.state=_e.NONE}this.state!==_e.NONE&&this.dispatchEvent(Ud)}function qb(e){switch(this._trackPointer(e),this.state){case _e.TOUCH_ROTATE:if(this.enableRotate===!1)return;this._handleTouchMoveRotate(e),this.update();break;case _e.TOUCH_PAN:if(this.enablePan===!1)return;this._handleTouchMovePan(e),this.update();break;case _e.TOUCH_DOLLY_PAN:if(this.enableZoom===!1&&this.enablePan===!1)return;this._handleTouchMoveDollyPan(e),this.update();break;case _e.TOUCH_DOLLY_ROTATE:if(this.enableZoom===!1&&this.enableRotate===!1)return;this._handleTouchMoveDollyRotate(e),this.update();break;default:this.state=_e.NONE}}function Kb(e){this.enabled!==!1&&e.preventDefault()}function Zb(e){e.key==="Control"&&(this._controlActive=!0,this.domElement.getRootNode().addEventListener("keyup",this._interceptControlUp,{passive:!0,capture:!0}))}function jb(e){e.key==="Control"&&(this._controlActive=!1,this.domElement.getRootNode().removeEventListener("keyup",this._interceptControlUp,{passive:!0,capture:!0}))}var ts={HEAD:0,NECK:1,TORSO:2,ARM_L_UP:3,ARM_L_LO:4,HAND_L:5,ARM_R_UP:6,ARM_R_LO:7,HAND_R:8,LEG_L_UP:9,LEG_L_LO:10,FOOT_L:11,LEG_R_UP:12,LEG_R_LO:13,FOOT_R:14};async function C0(e){let[t,n]=await Promise.all([fetch(`${e}/body.json`).then(i=>{if(!i.ok)throw new Error(`\u4EBA\u4F53\u6A21\u578B\u6E05\u5355\u52A0\u8F7D\u5931\u8D25\uFF08${i.status}\uFF09`);return i.json()}),fetch(`${e}/body.bin`).then(i=>{if(!i.ok)throw new Error(`\u4EBA\u4F53\u6A21\u578B\u6570\u636E\u52A0\u8F7D\u5931\u8D25\uFF08${i.status}\uFF09`);return i.arrayBuffer()})]);return Jb(t,n)}function Jb(e,t){let n=(c,l)=>{let h=e.buffers[c];return new l(t,h.byteOffset,h.byteLength/l.BYTES_PER_ELEMENT)},i=n("indices",Uint16Array),s={};for(let[c,l]of Object.entries(e.groups))s[c]=i.subarray(l.start,l.start+l.count);let r=n("targetIndices",Uint16Array),o=n("targetDeltas",Int16Array),a=new Map;for(let c of e.targets)a.set(c.name,{name:c.name,scale:c.scale,idx:r.subarray(c.offset,c.offset+c.count),delta:o.subarray(c.offset*3,(c.offset+c.count)*3)});return{vertexCount:e.vertexCount,positions:n("positions",Float32Array),groups:s,joints:e.joints,targets:a,part:n("part",Uint8Array),armL:n("armL",Uint8Array),armR:n("armR",Uint8Array),foreL:n("foreL",Uint8Array),foreR:n("foreR",Uint8Array),legL:n("legL",Uint8Array),legR:n("legR",Uint8Array),landmarks:e.landmarks}}var Qb=["minweight","averageweight","maxweight"],t3=["mincup","averagecup","maxcup"],e3=["minfirmness","averagefirmness","maxfirmness"];function Fd(e){if(e<=.5){let n=e/.5;return[1-n,n,0]}let t=(e-.5)/.5;return[0,1-t,t]}var WC=Object.freeze({gender:0,weight:.5,height:.5,cup:.5,firmness:.5,local:{}});function n3(e){let t=new Map,n=(l,h)=>{h!==0&&t.set(l,(t.get(l)||0)+h)},i=[["female",1-e.gender],["male",e.gender]],s=Fd(e.weight),r=e.height<.5?(.5-e.height)/.5:0,o=e.height>.5?(e.height-.5)/.5:0,a=Fd(e.cup??.5),c=Fd(e.firmness??.5);for(let[l,h]of i)h!==0&&(n(`race/${l}`,h),Qb.forEach((d,u)=>{let f=h*s[u];f!==0&&(n(`universal/${l}/${d}`,f),r&&n(`height/${l}/${d}/minheight`,f*r),o&&n(`height/${l}/${d}/maxheight`,f*o),l==="female"&&t3.forEach((g,_)=>{e3.forEach((p,m)=>{_===1&&m===1||n(`breast/${d}/${g}/${p}`,f*a[_]*c[m])})}))}));for(let[l,h]of Object.entries(e.local||{}))h>0?n(`measure/${l}/incr`,h):h<0&&n(`measure/${l}/decr`,-h);return t}var po=class{constructor(t){this.asset=t,this.positions=new Float32Array(t.positions),this.applied=new Map}update(t){let n=n3(t),i=new Set([...this.applied.keys(),...n.keys()]),s=this.positions;for(let r of i){let o=this.asset.targets.get(r);if(!o)continue;let a=(n.get(r)||0)-(this.applied.get(r)||0);if(Math.abs(a)<1e-9)continue;let c=a*o.scale,{idx:l,delta:h}=o;for(let d=0,u=l.length;d<u;d++){let f=l[d]*3;s[f]+=h[d*3]*c,s[f+1]+=h[d*3+1]*c,s[f+2]+=h[d*3+2]*c}}return this.applied=n,s}rebuild(t){return this.positions.set(this.asset.positions),this.applied=new Map,this.update(t)}};var i3=1.02,mo=class{constructor(t){this.asset=t,this.tris=t.groups.body;let n=new Uint8Array(t.vertexCount);for(let a=0;a<this.tris.length;a++)n[this.tris[a]]=1;let i=[];for(let a=0;a<n.length;a++)n[a]&&i.push(a);this.bodyVerts=Uint16Array.from(i);let{part:s}=t,r=a=>s[a]>=ts.ARM_L_UP&&s[a]<=ts.HAND_R,o=[];for(let a=0;a<this.tris.length;a+=3){let c=this.tris[a],l=this.tris[a+1],h=this.tris[a+2];!r(c)&&!r(l)&&!r(h)&&o.push(c,l,h)}this.sliceTris=Uint16Array.from(o),this.landmarkIds=t.landmarks}extent(t){let n=1/0,i=-1/0;for(let s of this.bodyVerts){let r=t[s*3+1];r<n&&(n=r),r>i&&(i=r)}return{floor:n,top:i,height:i-n}}volume(t){let n=this.tris,i=0;for(let s=0;s<n.length;s+=3){let r=n[s]*3,o=n[s+1]*3,a=n[s+2]*3,c=t[r],l=t[r+1],h=t[r+2],d=t[o],u=t[o+1],f=t[o+2],g=t[a],_=t[a+1],p=t[a+2];i+=c*(u*p-f*_)-l*(d*p-f*g)+h*(d*_-u*g)}return i/6*1e3}massKg(t,n=1){return this.volume(t)*n*n*n*i3}girthAt(t,n,i=this.sliceIndex(t)){let s=this.centralLoop(t,n,i);return s?r3(s):0}sliceIndex(t){let n=this.sliceTris,i=n.length/3,s=1/0,r=-1/0,o=new Float32Array(i),a=new Float32Array(i);for(let f=0;f<i;f++){let g=t[n[f*3]*3+1],_=t[n[f*3+1]*3+1],p=t[n[f*3+2]*3+1];o[f]=Math.min(g,_,p),a[f]=Math.max(g,_,p),o[f]<s&&(s=o[f]),a[f]>r&&(r=a[f])}let c=.01,l=Math.ceil((r-s)/c)+1,h=new Uint32Array(l+1);for(let f=0;f<i;f++)for(let g=Math.floor((o[f]-s)/c);g<=Math.floor((a[f]-s)/c);g++)h[g+1]++;for(let f=0;f<l;f++)h[f+1]+=h[f];let d=h.slice(0,l),u=new Uint32Array(h[l]);for(let f=0;f<i;f++)for(let g=Math.floor((o[f]-s)/c);g<=Math.floor((a[f]-s)/c);g++)u[d[g]++]=f;return{lo:s,bin:c,bins:l,starts:h,items:u}}centralLoop(t,n,i=this.sliceIndex(t)){let s=this.sliceTris,r=[],o=[],a=[],c=Math.floor((n-i.lo)/i.bin);if(c<0||c>=i.bins)return null;for(let m=i.starts[c],M=i.starts[c+1];m<M;m++){let A=i.items[m]*3,v=s[A],E=s[A+1],b=s[A+2],w=t[v*3+1]-n,y=t[E*3+1]-n,T=t[b*3+1]-n,C=w>0,P=y>0,U=T>0;if(C===P&&P===U)continue;let O=[],I=(F,W,$,tt)=>{let X=$/($-tt);r.push(t[F*3]+X*(t[W*3]-t[F*3])),o.push(t[F*3+2]+X*(t[W*3+2]-t[F*3+2])),O.push(F<W?F*65536+W:W*65536+F)};C!==P&&I(v,E,w,y),P!==U&&I(E,b,y,T),U!==C&&I(b,v,T,w),a.push(O[0],O[1])}let l=a.length/2;if(l===0)return null;let h=new Int32Array(l);for(let m=0;m<l;m++)h[m]=m;let d=m=>{for(;h[m]!==m;)h[m]=h[h[m]],m=h[m];return m},u=new Map;for(let m=0;m<l;m++)for(let M=0;M<2;M++){let A=a[m*2+M],v=u.get(A);if(v===void 0)u.set(A,m);else{let E=d(m),b=d(v);E!==b&&(h[E]=b)}}let f=new Map;for(let m=0;m<l;m++){let M=d(m),A=f.get(M);A||f.set(M,A=[]),A.push(m)}let g=null,_=-1;for(let m of f.values()){let M=1/0,A=-1/0,v=0;for(let w of m)for(let y of[w*2,w*2+1]){let T=r[y];v+=T,T<M&&(M=T),T>A&&(A=T)}let E=v/(m.length*2),b=A-M;Math.abs(E)<.03&&M<0&&A>0&&b>_&&(_=b,g=m)}if(!g)return null;let p=new Float64Array(g.length*4);return g.forEach((m,M)=>{p[M*4]=r[m*2],p[M*4+1]=o[m*2],p[M*4+2]=r[m*2+1],p[M*4+3]=o[m*2+1]}),p}joint(t,n){let i=this.asset.joints[n],s=0,r=0,o=0;for(let a of i)s+=t[a*3],r+=t[a*3+1],o+=t[a*3+2];return{x:s/i.length,y:r/i.length,z:o/i.length}}bustY(t){let{landmarkIds:n}=this;return(t[n["nipple-l"]*3+1]+t[n["nipple-r"]*3+1])/2}hipY(t){let{landmarkIds:n}=this;return(t[n["buttock-l"]*3+1]+t[n["buttock-r"]*3+1])/2}crotchY(t){return t[this.landmarkIds.crotch*3+1]}scan(t,n,i,s,r,o=this.sliceIndex(t)){let{floor:a,height:c}=n,l=y=>this.girthAt(t,a+y*c,o),h=8,d=i,u=r?-1/0:1/0;for(let y=0;y<=h;y++){let T=i+(s-i)*y/h,C=l(T);C<=0||(r?C>u:C<u)&&(u=C,d=T)}let f=Math.max(i,d-(s-i)/h),g=Math.min(s,d+(s-i)/h),_=r?-1:1,p=.381966,m=f+p*(g-f),M=g-p*(g-f),A=_*l(m),v=_*l(M);for(let y=0;y<5;y++)A<v?(g=M,M=m,v=A,m=f+p*(g-f),A=_*l(m)):(f=m,m=M,A=v,M=g-p*(g-f),v=_*l(M));let E=A<v?m:M,b=_*Math.min(A,v);return(r?b>u:b<u)?{y:a+E*c,girth:b}:{y:a+d*c,girth:u}}measure(t,n=1,i=null){let s=this.extent(t),r=c=>!i||i.includes(c),o={height:s.height*n},a=r("bust")||r("waist")||r("hip")?this.sliceIndex(t):null;return r("bust")&&(o.bust=this.girthAt(t,this.bustY(t),a)*n),r("waist")&&(o.waist=this.scan(t,s,.58,.7,!1,a).girth*n),r("hip")&&(o.hip=this.girthAt(t,this.hipY(t),a)*n),r("inseam")&&(o.inseam=(this.crotchY(t)-s.floor)*n),r("shoulder")&&(o.shoulder=this.shoulderWidth(t)*n),r("mass")&&(o.mass=this.massKg(t,n)),o}shoulderWidth(t){let n=this.joint(t,"l-shoulder"),i=this.joint(t,"r-shoulder");return Math.hypot(n.x-i.x,n.y-i.y,n.z-i.z)+s3}landmarks(t){let n=this.extent(t),i=this.sliceIndex(t),s=this.bustY(t),r=this.scan(t,n,.58,.7,!1,i).y,o=this.hipY(t),a=this.crotchY(t);return{...n,bust:s,waist:r,hip:o,crotch:a}}},s3=.08;function r3(e){let t=e.length/2,n=Array.from({length:t},(c,l)=>l);n.sort((c,l)=>e[c*2]-e[l*2]||e[c*2+1]-e[l*2+1]);let i=(c,l,h)=>(e[l*2]-e[c*2])*(e[h*2+1]-e[c*2+1])-(e[l*2+1]-e[c*2+1])*(e[h*2]-e[c*2]),s=[];for(let c of n){for(;s.length>=2&&i(s[s.length-2],s[s.length-1],c)<=0;)s.pop();s.push(c)}let r=[];for(let c=n.length-1;c>=0;c--){let l=n[c];for(;r.length>=2&&i(r[r.length-2],r[r.length-1],l)<=0;)r.pop();r.push(l)}let o=s.slice(0,-1).concat(r.slice(0,-1)),a=0;for(let c=0;c<o.length;c++){let l=o[c],h=o[(c+1)%o.length];a+=Math.hypot(e[l*2]-e[h*2],e[l*2+1]-e[h*2+1])}return a}var Sa=(e,t,n)=>Math.min(n,Math.max(t,e));function Od(e,t,n,i,s,r){let o=Sa(r,t,n),a=e(o)-i;if(Math.abs(a)<=s)return o;let c=t,l=n,h=NaN,d=NaN;a<0?(c=o,h=a):(l=o,d=a);let u=Sa(o+(a<0?1:-1)*(n-t)*.04,t,n);if(u===o)return o;let f=e(u)-i;for(let g=0;g<14;g++){if(Math.abs(f)<=s)return u;f<0?(c=u,h=f):(l=u,d=f);let _=(f-a)/(u-o),p=_>0&&Number.isFinite(_)?u-f/_:NaN,m=!Number.isNaN(h)&&!Number.isNaN(d);if(m?p>c&&p<l||(p=(c+l)/2):Number.isNaN(p)&&(p=f<0?n:t),p=Sa(p,t,n),p===u||(o=u,a=f,u=p,f=e(u)-i,m&&l-c<1e-4))return u}return u}var o3={"bust-circ":2,"waist-circ":2,"hips-circ":2,"upperleg-height":1,"shoulder-dist":1},Bd=e=>o3[e]??1.5;function a3(e,t,n){let i=e.map(([,a])=>a),s=e.map(([,,a])=>a/100),r=()=>{let a=n();return e.map(([c],l)=>a[c]-s[l])},o=.2;for(let a=0;a<4;a++){let c=i.map(u=>t.local[u]??0),l=r();if(Math.max(...l.map(Math.abs))<.0015)return;let h=i.map(()=>new Array(i.length).fill(0));for(let u=0;u<i.length;u++){let f=c[u]+o>Bd(i[u])?-o:o;t.local[i[u]]=c[u]+f;let g=r();for(let _=0;_<i.length;_++)h[_][u]=(g[_]-l[_])/f;t.local[i[u]]=c[u]}let d=c3(h,l.map(u=>-u));if(!d)return;i.forEach((u,f)=>{t.local[u]=Sa(c[f]+d[f],-Bd(u),Bd(u))})}}function c3(e,t){let n=t.length,i=e.map((s,r)=>[...s,t[r]]);for(let s=0;s<n;s++){let r=s;for(let o=s+1;o<n;o++)Math.abs(i[o][s])>Math.abs(i[r][s])&&(r=o);if(Math.abs(i[r][s])<1e-9)return null;[i[s],i[r]]=[i[r],i[s]];for(let o=0;o<n;o++){if(o===s)continue;let a=i[o][s]/i[s][s];for(let c=s;c<=n;c++)i[o][c]-=a*i[s][c]}}return i.map((s,r)=>s[n]/s[r])}function I0(e,t,n=new po(e),i=new mo(e)){let r={gender:t.gender==="MALE"?1:t.gender==="NEUTRAL"?.5:0,weight:.5,height:.5,cup:.5,firmness:.5,local:{}},o=Sa(t.heightCm||165,100,230)/100,a=()=>n.update(r),c=f=>o/i.extent(f).height,l=f=>{let g=a();return i.measure(g,c(g),[f])[f]},h=[["bust","bust-circ",t.bustCm],["waist","waist-circ",t.waistCm],["hip","hips-circ",t.hipCm],["inseam","upperleg-height",t.inseamCm],["shoulder","shoulder-dist",t.shoulderCm]].filter(([,,f])=>f>0);for(let f=0;f<3;f++){if(r.height=Od(g=>(r.height=g,i.extent(a()).height),0,1,o,.002,r.height),t.weightKg>0&&f===0&&(r.weight=Od(g=>(r.weight=g,l("mass")),-.3,1.4,t.weightKg,.15,r.weight)),t.weightKg>0&&f>0){let g=Od(_=>(r.local["thigh-circ"]=_,r.local["upperarm-circ"]=_,l("mass")),-1,1.5,t.weightKg,.2,r.local["thigh-circ"]??0);r.local["thigh-circ"]=g,r.local["upperarm-circ"]=g}h.length&&a3(h,r,()=>{let g=a();return i.measure(g,c(g),h.map(([_])=>_))})}let d=new Float32Array(n.rebuild(r)),u=c(d);return{params:JSON.parse(JSON.stringify(r)),scale:u,positions:d,measured:i.measure(d,u)}}var kd=Math.PI/180,P0=new Set([ts.TORSO,ts.LEG_L_UP,ts.LEG_R_UP,ts.LEG_L_LO,ts.LEG_R_LO]);function N0(e,t,n,{clearance:i=.012,minAngle:s=7*kd,elbowBend:r=14*kd}={}){let o=l3(e,t,n,r);t=new Float32Array(o);let a=p3(e,t),c=m3(e,t),l={};for(let h of["l","r"]){let d=h==="l"?1:-1,u=n(t,`${h}-shoulder`),f=n(t,`${h}-elbow`),g=n(t,`${h}-hand`),_=Math.atan2(d*(f.x-u.x),u.y-f.y),p=Math.hypot(g.x-f.x,g.y-f.y,g.z-f.z)||1,m={x:g.x+(g.x-f.x)/p*a*.1,y:g.y+(g.y-f.y)/p*a*.1,z:g.z},M=[[f,.042*a/1.65],[D0(f,g),.036*a/1.65],[g,.028*a/1.65],[D0(g,m),.022*a/1.65],[m,.012*a/1.65]],A=_;for(let y=s;y<_;y+=.5*kd){let T=d*(_-y);if(M.every(([P,U])=>{let O=f3(P,u,-T);return d*O.x-U>=c(O.y,d)+i})){A=y;break}}l[h]=A;let v=-d*(_-A);if(Math.abs(v)<1e-4)continue;let E=h==="l"?e.armL:e.armR,b=Math.cos(v),w=Math.sin(v);for(let y=0;y<e.vertexCount;y++){let T=E[y]/255;if(T===0)continue;let C=y*3,P=t[C]-u.x,U=t[C+1]-u.y,O=u.x+P*b-U*w,I=u.y+P*w+U*b;o[C]=t[C]+T*(O-t[C]),o[C+1]=t[C+1]+T*(I-t[C+1])}}return{positions:o,angles:l}}function l3(e,t,n,i){let s=new Float32Array(t);for(let r of["l","r"]){let o=n(t,`${r}-shoulder`),a=n(t,`${r}-elbow`),c=n(t,`${r}-hand`),l=zd(L0(a,o)),h=zd(L0(c,a)),d=Math.acos(Math.max(-1,Math.min(1,h3(l,h))));if(d<=i)continue;let u=zd(u3(h,l));if(!Number.isFinite(u.x))continue;let f=d3(u,d-i),g=r==="l"?e.foreL:e.foreR;for(let _=0;_<e.vertexCount;_++){let p=g[_]/255;if(p===0)continue;let m=_*3,M=t[m]-a.x,A=t[m+1]-a.y,v=t[m+2]-a.z,E=a.x+f[0]*M+f[1]*A+f[2]*v,b=a.y+f[3]*M+f[4]*A+f[5]*v,w=a.z+f[6]*M+f[7]*A+f[8]*v;s[m]+=p*(E-t[m]),s[m+1]+=p*(b-t[m+1]),s[m+2]+=p*(w-t[m+2])}}return s}var L0=(e,t)=>({x:e.x-t.x,y:e.y-t.y,z:e.z-t.z}),h3=(e,t)=>e.x*t.x+e.y*t.y+e.z*t.z,u3=(e,t)=>({x:e.y*t.z-e.z*t.y,y:e.z*t.x-e.x*t.z,z:e.x*t.y-e.y*t.x}),zd=e=>{let t=Math.hypot(e.x,e.y,e.z);return{x:e.x/t,y:e.y/t,z:e.z/t}};function d3(e,t){let n=Math.cos(t),i=Math.sin(t),s=1-n;return[s*e.x*e.x+n,s*e.x*e.y-i*e.z,s*e.x*e.z+i*e.y,s*e.x*e.y+i*e.z,s*e.y*e.y+n,s*e.y*e.z-i*e.x,s*e.x*e.z-i*e.y,s*e.y*e.z+i*e.x,s*e.z*e.z+n]}function D0(e,t){return{x:(e.x+t.x)/2,y:(e.y+t.y)/2,z:(e.z+t.z)/2}}function f3(e,t,n){let i=Math.cos(n),s=Math.sin(n),r=e.x-t.x,o=e.y-t.y;return{x:t.x+r*i-o*s,y:t.y+r*s+o*i,z:e.z}}function p3(e,t){let n=1/0,i=-1/0,s=e.groups.body;for(let r=0;r<s.length;r++){let o=t[s[r]*3+1];o<n&&(n=o),o>i&&(i=o)}return i-n}function m3(e,t){let n=1/0,i=-1/0;for(let c=0;c<e.vertexCount;c++){if(!P0.has(e.part[c]))continue;let l=t[c*3+1];l<n&&(n=l),l>i&&(i=l)}let s=.01,r=Math.ceil((i-n)/s)+1,o=new Float32Array(r),a=new Float32Array(r);for(let c=0;c<e.vertexCount;c++){if(!P0.has(e.part[c]))continue;let l=t[c*3],h=Math.round((t[c*3+1]-n)/s);l>0?o[h]=Math.max(o[h],l):a[h]=Math.max(a[h],-l)}return(c,l)=>{let h=Math.round((c-n)/s),d=l>0?o:a,u=0;for(let f=h-2;f<=h+2;f++)f>=0&&f<r&&(u=Math.max(u,d[f]));return u}}var g3=6,Zl=class e{static async load(t){return new e(await C0(t))}constructor(t){this.asset=t,this.model=new po(t),this.measurer=new mo(t),this.fitCache=new Map}fit(t){let n=JSON.stringify([t.gender,t.heightCm,t.weightKg,t.bustCm,t.waistCm,t.hipCm,t.inseamCm,t.shoulderCm]),i=this.fitCache.get(n);return i||(i=I0(this.asset,t,this.model,this.measurer),this.fitCache.set(n,i),this.fitCache.size>g3&&this.fitCache.delete(this.fitCache.keys().next().value)),i}create(t,{clearance:n=.012}={}){let i=this.fit(t),s=i.positions,r=this.measurer.extent(s),o=i.scale,a=new Float32Array(s.length);for(let h=0;h<s.length;h+=3)a[h]=s[h]*o,a[h+1]=(s[h+1]-r.floor)*o,a[h+2]=s[h+2]*o;let c=(h,d)=>this.measurer.joint(h,d),l=N0(this.asset,a,c,{clearance:n});return new Gd(this,i,a,l.positions)}},Gd=class{constructor(t,n,i,s){this.asset=t.asset,this.measurer=t.measurer,this.params=n.params,this.measured=n.measured,this.aPose=i,this.positions=s,this.levels=this.measurer.landmarks(i),this.height=this.levels.height,this.geometries=new Map,this.cache={}}joint(t){let n=this.measurer.joint(this.positions,t);return new k(n.x,n.y,n.z)}geometry(t){let n=this.geometries.get(t);return n||(n=new Ke,n.setAttribute("position",new Ue(this.positions,3)),n.setIndex(new Ue(this.asset.groups[t],1)),n.computeVertexNormals(),n.computeBoundingSphere(),this.geometries.set(t,n)),n}dispose(){this.geometries.forEach(t=>t.dispose()),this.geometries.clear()}};function Jl(e){if(e.cache.tights)return e.cache.tights;let{asset:t,positions:n}=e,i=t.groups.tights,s=new Map,r=[];for(let f of i)s.has(f)||(s.set(f,r.length),r.push(f));let o=[],a={armL:[],armR:[],legL:[],legR:[]};for(let f of r)o.push(n[f*3],n[f*3+1],n[f*3+2]),a.armL.push(t.armL[f]/255),a.armR.push(t.armR[f]/255),a.legL.push(t.legL[f]/255),a.legR.push(t.legR[f]/255);let c=new Map,l=(f,g)=>{let _=f<g?f*1e6+g:g*1e6+f,p=c.get(_);if(p===void 0){p=o.length/3;for(let m=0;m<3;m++)o.push((o[f*3+m]+o[g*3+m])/2);for(let m of Object.keys(a))a[m].push((a[m][f]+a[m][g])/2);c.set(_,p)}return p},h=[];for(let f=0;f<i.length;f+=3){let g=s.get(i[f]),_=s.get(i[f+1]),p=s.get(i[f+2]),m=l(g,_),M=l(_,p),A=l(p,g);h.push(g,m,A,m,_,M,A,M,p,m,M,A)}let d={armL:jl(e,["l-shoulder","l-elbow","l-hand"]),armR:jl(e,["r-shoulder","r-elbow","r-hand"]),legL:jl(e,["l-upper-leg","l-knee","l-ankle"]),legR:jl(e,["r-upper-leg","r-knee","r-ankle"])},u={count:o.length/3,pos:Float32Array.from(o),tris:Uint32Array.from(h),armL:Float32Array.from(a.armL),armR:Float32Array.from(a.armR),legL:Float32Array.from(a.legL),legR:Float32Array.from(a.legR),limbs:d};return e.cache.tights=u,u}function jl(e,t){let n=t.map(a=>e.joint(a)),i=[],s=0;for(let a=0;a<n.length-1;a++){let c=n[a].distanceTo(n[a+1]);i.push(c),s+=c}let r=new k,o=new k;return{points:n,length:s,project(a,c,l){let h=null,d=0;for(let f=0;f<n.length-1;f++){let g=n[f];o.subVectors(n[f+1],g);let _=o.lengthSq();r.set(a-g.x,c-g.y,l-g.z);let p=r.dot(o)/_;f>0&&(p=Math.max(0,p)),f<n.length-2&&(p=Math.min(1,p));let m=g.x+o.x*p,M=g.y+o.y*p,A=g.z+o.z*p,v=(a-m)**2+(c-M)**2+(l-A)**2;(!h||v<h.d2)&&(h={d2:v,cx:m,cy:M,cz:A,t:(d+p*i[f])/s}),d+=i[f]}let u=Math.sqrt(h.d2)||1e-6;return{t:h.t,cx:h.cx,cy:h.cy,cz:h.cz,dx:(a-h.cx)/u,dy:(c-h.cy)/u,dz:(l-h.cz)/u,r:u}}}}var Ql=class{constructor(t){let{measurer:n,positions:i}=t,s=n.sliceIndex(i),r=n.sliceTris;this.y0=.02,this.y1=t.joint("neck").y+.04,this.count=Math.floor((this.y1-this.y0)/.01)+1,this.radii=new Float32Array(this.count*72),this.centers=new Float32Array(this.count);for(let o=0;o<this.count;o++){let a=this.y0+o*.01,c=_3(i,r,s,a),l=x3(c),h=1/0,d=-1/0;for(let f=1;f<l.length;f+=2)h=Math.min(h,l[f]),d=Math.max(d,l[f]);let u=l.length?(h+d)/2:o>0?this.centers[o-1]:0;this.centers[o]=u;for(let f=0;f<72;f++){let g=f/72*Math.PI*2;this.radii[o*72+f]=l.length?y3(l,0,u,Math.sin(g),Math.cos(g)):0}}}level(t){let n=Math.min(this.count-1,Math.max(0,(t-this.y0)/.01)),i=Math.min(this.count-2,Math.floor(n));return{k:i,t:n-i}}center(t){let{k:n,t:i}=this.level(t);return this.centers[n]*(1-i)+this.centers[n+1]*i}radius(t,n,i=this.radii){let{k:s,t:r}=this.level(t),o=n/(Math.PI*2)*72;o=(o%72+72)%72;let a=Math.floor(o),c=o-a,l=(a+1)%72,h=i[s*72+a]*(1-c)+i[s*72+l]*c,d=i[(s+1)*72+a]*(1-c)+i[(s+1)*72+l]*c;return h*(1-r)+d*r}draped(t,n){let i=new Float32Array(this.radii);if(n<=0)return i;let s=Math.min(this.count-1,Math.max(0,Math.round((t-this.y0)/.01))),r=new Float32Array(72);for(let o=0;o<72;o++)r[o]=this.radii[s*72+o];for(let o=s-1;o>=0;o--)for(let a=0;a<72;a++){let c=this.radii[o*72+a];r[a]=Math.max(r[a],c),i[o*72+a]=c+n*(r[a]-c)}return i}};function U0(e,t,n){let i=Math.max(1,Math.round(n/.01)),s=new Float32Array(t.length),{count:r}=e;for(let o=0;o<72;o++)for(let a=0;a<r;a++){let c=0,l=0;for(let h=Math.max(0,a-i);h<=Math.min(r-1,a+i);h++)c+=t[h*72+o],l++;s[a*72+o]=Math.max(c/l,e.radii[a*72+o])}return s}function _3(e,t,n,i){let s=[],r=Math.floor((i-n.lo)/n.bin);if(r<0||r>=n.bins)return s;for(let o=n.starts[r],a=n.starts[r+1];o<a;o++){let c=n.items[o]*3,l=[t[c],t[c+1],t[c+2]];for(let h=0;h<3;h++){let d=l[h],u=l[(h+1)%3],f=e[d*3+1]-i,g=e[u*3+1]-i;if(f>0==g>0)continue;let _=f/(f-g);s.push(e[d*3]+_*(e[u*3]-e[d*3]),e[d*3+2]+_*(e[u*3+2]-e[d*3+2]))}}return s}function x3(e){let t=e.length/2;if(t<3)return[];let n=Array.from({length:t},(c,l)=>l).sort((c,l)=>e[c*2]-e[l*2]||e[c*2+1]-e[l*2+1]),i=(c,l,h)=>(e[l*2]-e[c*2])*(e[h*2+1]-e[c*2+1])-(e[l*2+1]-e[c*2+1])*(e[h*2]-e[c*2]),s=[];for(let c of n){for(;s.length>=2&&i(s[s.length-2],s[s.length-1],c)<=0;)s.pop();s.push(c)}let r=[];for(let c=t-1;c>=0;c--){let l=n[c];for(;r.length>=2&&i(r[r.length-2],r[r.length-1],l)<=0;)r.pop();r.push(l)}let o=s.slice(0,-1).concat(r.slice(0,-1)),a=[];for(let c of o)a.push(e[c*2],e[c*2+1]);return a}function y3(e,t,n,i,s){let r=0,o=e.length/2;for(let a=0;a<o;a++){let c=e[a*2]-t,l=e[a*2+1]-n,h=e[(a+1)%o*2]-t,d=e[(a+1)%o*2+1]-n,u=h-c,f=d-l,g=i*f-s*u;if(Math.abs(g)<1e-12)continue;let _=(c*f-l*u)/g,p=(c*s-l*i)/g;_>0&&p>=-1e-6&&p<=1+1e-6&&(r=Math.max(r,_))}return r}function v3(e){return e.onBeforeCompile=t=>{t.vertexShader=t.vertexShader.replace("#include <common>",`#include <common>
attribute float cut;
varying float vCut;`).replace("#include <begin_vertex>",`#include <begin_vertex>
vCut = cut;`),t.fragmentShader=t.fragmentShader.replace("#include <common>",`#include <common>
varying float vCut;`).replace("void main() {",`void main() {
  if (vCut < 0.0) discard;`)},e.customProgramCacheKey=()=>"garment-cut",e}function lr({map:e=null,color:t="#9aa3ad",vertexColors:n=!1,roughness:i=.88}={}){let s=new Ft(t),r=s.clone().lerp(new Ft("#ffffff"),.35);return v3(new nr({map:e,color:e?"#ffffff":s,vertexColors:n,roughness:i,metalness:0,sheen:.6,sheenRoughness:.75,sheenColor:r,side:ni}))}var th=.006,Si=(e,t,n)=>Math.min(n,Math.max(t,e)),$n=(e,t,n)=>e+(t-e)*n,eh=(e,t,n)=>{let i=Si((n-e)/(t-e),0,1);return i*i*(3-2*i)},S3=(e,t)=>e[0]+(e[1]-e[0])*Si(t,0,1),F0={sleeveR:[.03,.22],sleeveL:[.78,.97]},M3={NONE:0,SHORT:.3,ELBOW:.5,THREE_QUARTER:.75,LONG:1.02},Vd=.012;function B0(e,t){if(!e)return null;let n=Math.min(e.length-1,Math.max(0,Math.floor(Si(t,0,.9999)*e.length))),i=e[n];return i.length?i.map(([s,r])=>r-s>Vd*4?[s+Vd,r-Vd]:[s,r]):null}function Hd(e,t,n){let i=B0(e,t);if(!i)return Si(n,0,1);let s=i[0][0],r=i[i.length-1][1];return s+(r-s)*Si(n,0,1)}function b3(e){let t={center:.5,half:.3,sleeveR:F0.sleeveR,sleeveL:F0.sleeveL,sleeveV:[.45,1]};if(!e)return t;let n=[];for(let l=2;l<e.length*.5;l++){let h=e[l];h.length===1&&n.push(h[0])}if(n.length<3)return t;let i=l=>l.slice().sort((h,d)=>h-d)[l.length>>1],s=i(n.map(([l,h])=>(l+h)/2)),r=i(n.map(([l,h])=>(h-l)/2)),o=s-r,a=s+r,c=1;return e.forEach((l,h)=>{if(!l.length)return;let d=l[0][0],u=l[l.length-1][1];u-d>r*2*1.25&&(o=Math.min(o,d),a=Math.max(a,u),c=Math.min(c,h/e.length))}),c>=1?{...t,center:s,half:r}:{center:s,half:r,sleeveR:[o,s-r*.95],sleeveL:[s+r*.95,a],sleeveV:[c,1]}}function E3(e,t){let n=hr(e),i=Us(e),s=(e.joint("l-clavicle").y+e.joint("r-clavicle").y)/2,r=Math.min(n.neck+.03*n.s,i.y1-.005),o=i.center(r),a=n.neck-.01*n.s,c=s-.012*n.s,l=(t==="v"?.03:.022)*n.s,h=s-.15*n.s,d=.06*n.s;return(u,f,g)=>{let _=g-o,p=Math.atan2(u,_),m=((1+Math.cos(p))/2)**1.5,M=a+(c-a)*m,A=i.radius(r,p)+l,v=Math.max(Math.hypot(u,_)-A,M-f);if(t==="v"&&_>0&&f>h){let E=d*Si((f-h)/(c-h),0,1);v=Math.min(v,Math.abs(u)-E)}return v}}function Us(e){return e.cache.profile||(e.cache.profile=new Ql(e)),e.cache.profile}function hr(e){if(e.cache.levels)return e.cache.levels;let t=e.levels,n=(s,r)=>(e.joint(s).y+e.joint(r).y)/2,i={...t,H:t.height,s:t.height/1.65,knee:n("l-knee","r-knee"),ankle:n("l-ankle","r-ankle"),shoulder:n("l-shoulder","r-shoulder"),neck:e.joint("neck").y};return e.cache.levels=i,i}function k0(e){if(e.normals)return e.normals;let t=new Ke;return t.setAttribute("position",new Ue(e.pos,3)),t.setIndex(new Ue(e.tris,1)),t.computeVertexNormals(),e.normals=t.getAttribute("normal").array,t.dispose(),e.normals}function nh(e,t){let n=Jl(e),i=Us(e),s=k0(n),r=n.count,o=new Float32Array(r*3),a=new Float32Array(r),c=new Array(r),{limbs:l}=n;for(let _=0;_<r;_++){let p=n.pos[_*3],m=n.pos[_*3+1],M=n.pos[_*3+2],A=n.armL[_],v=n.armR[_],E=n.legL[_],b=n.legR[_],w=A+v,y=t.legsAsTorso?0:E+b;t.crotchBlend&&(y*=eh(t.crotchBlend+.04,t.crotchBlend+.005,m));let T=Math.max(0,1-w-y),C=0,P=0,U=0,O=0;if(T>0){let j=i.center(m),Y=Math.atan2(p,M-j),Mt=Math.hypot(p,M-j),St=i.radius(m,Y,t.torso.grid),he=t.torso.ease(m);if(Mt<St*.6)C+=T*(p+s[_*3]*he),P+=T*(m+s[_*3+1]*he),U+=T*(M+s[_*3+2]*he);else{let Kt=Math.max(St,Mt-th)+he;C+=T*Kt*Math.sin(Y),P+=T*m,U+=T*(j+Kt*Math.cos(Y))}O+=T}let I=0,F=0;if(w>0){let j=A>=v?1:-1,Y=(j>0?l.armL:l.armR).project(p,m,M);I=Y.t,F=Y.dx*j;let Mt=t.arm?t.arm.ease*(.45+.55*eh(0,.22,Y.t)):0,St=t.arm?Math.max(.01,Y.r-th)+Mt+t.arm.widen*Si(Y.t,0,1):Y.r;C+=w*(Y.cx+Y.dx*St),P+=w*(Y.cy+Y.dy*St),U+=w*(Y.cz+Y.dz*St),O+=w}let W=0,$=0,tt=E>=b?1:-1;if(y>0){let j=tt,Y=(j>0?l.legL:l.legR).project(p,m,M);W=Y.t,$=Y.dx;let Mt=t.leg?t.leg.radius(Math.max(.01,Y.r-th),Y.t,j):Y.r;C+=y*(Y.cx+Y.dx*Mt),P+=y*(Y.cy+Y.dy*Mt),U+=y*(Y.cz+Y.dz*Mt),O+=y}C/=O,P/=O,U/=O,o[_*3]=C,o[_*3+1]=P,o[_*3+2]=U;let X={x:C,y:P,z:U,x0:p,y0:m,z0:M,tArm:I,tLeg:W,wA:w,wL:y,lateral:F,legSide:tt,legDx:$,side:A>=v?1:-1};c[_]=X,a[_]=t.cut(X)}let h=new Ke;h.setAttribute("position",new Ue(o,3)),h.setIndex(new Ue(n.tris,1)),h.computeVertexNormals();let d=h.getAttribute("normal").array;h.dispose();let u={front:[],back:[],sleeveL:[],sleeveR:[]},f=n.tris;for(let _=0;_<f.length;_+=3){let p=f[_],m=f[_+1],M=f[_+2];if(a[p]<0&&a[m]<0&&a[M]<0)continue;let A=t.uv.sleeve&&(c[p].wA+c[m].wA+c[M].wA)/3>.5,v;if(A)v=o[p*3]+o[m*3]+o[M*3]>0?"sleeveL":"sleeveR";else{let E=(o[p*3+1]+o[m*3+1]+o[M*3+1])/3;v=(o[p*3+2]+o[m*3+2]+o[M*3+2])/3>=i.center(Math.min(Math.max(E,i.y0),i.y1-.01))?"front":"back"}u[v].push(p,m,M)}let g=new hn;for(let[_,p]of Object.entries(u)){if(!p.length)continue;let m=_.startsWith("sleeve"),M=A3(p,o,d,a,v=>{let E=c[v];return m?t.uv.sleeve(_==="sleeveL"?1:-1,E.tArm,E.lateral):t.uv.main(E.x,E.y,E.z,E)}),A=m?t.materials.sleeve:_==="back"&&t.materials.back||t.materials.main;g.add(new Fe(M,A))}return g}function A3(e,t,n,i,s){let r=new Map,o=[],a=[],c=[],l=[],h=[];for(let u of e){let f=r.get(u);if(f===void 0){f=r.size,r.set(u,f),o.push(t[u*3],t[u*3+1],t[u*3+2]),a.push(n[u*3],n[u*3+1],n[u*3+2]);let g=s(u);c.push(g[0],g[1]),l.push(i[u])}h.push(f)}let d=new Ke;return d.setAttribute("position",new Ie(o,3)),d.setAttribute("normal",new Ie(a,3)),d.setAttribute("uv",new Ie(c,2)),d.setAttribute("cut",new Ie(l,1)),d.setIndex(h),d.computeBoundingSphere(),d}function z0(e,{yTop:t,yBottom:n,radius:i,uv:s,material:r,backMaterial:o=null,segments:a=96}){let c=Us(e),l=Math.max(4,Math.ceil((t-n)/.012)),h=[],d=[],u=[],f=a+1;for(let M=0;M<=l;M++){let A=$n(t,n,M/l),v=c.center(Math.max(A,c.y0));for(let E=0;E<=a;E++){let b=E/a*Math.PI*2,w=i(A,b),y=w*Math.sin(b),T=v+w*Math.cos(b);h.push(y,A,T),d.push(...s(y,A,T))}}let g=[],_=[];for(let M=0;M<l;M++)for(let A=0;A<a;A++){let v=M*f+A,E=v+1,b=v+f,w=b+1;(Math.cos((A+.5)/a*Math.PI*2)>=0?g:_).push(v,b,E,E,b,w)}u.push(...g,..._);let p=new Ke;p.setAttribute("position",new Ie(h,3)),p.setAttribute("uv",new Ie(d,2)),p.setAttribute("cut",new Ie(new Array(h.length/3).fill(1),1)),p.setIndex(u),p.computeVertexNormals();let m=p.getAttribute("normal");for(let M=0;M<=l;M++){let A=M*f,v=A+a,E=m.getX(A)+m.getX(v),b=m.getY(A)+m.getY(v),w=m.getZ(A)+m.getZ(v),y=Math.hypot(E,b,w)||1;m.setXYZ(A,E/y,b/y,w/y),m.setXYZ(v,E/y,b/y,w/y)}return p.computeBoundingSphere(),o?(p.addGroup(0,g.length,0),p.addGroup(g.length,_.length,1),new Fe(p,[r,o])):new Fe(p,r)}function G0(e,{grid:t,flare:n,ease:i,yHip:s,yHem:r,folds:o=9}){let a=Us(e);return(c,l)=>{let h=a.radius(Math.max(c,a.y0),l,t);if(c<s){let d=eh(s,r,c);h*=1+n*d,h+=h*.035*n*d*Math.sin(l*o+.6)}return h+i}}var T3={TIGHT:.004,REGULAR:.011,LOOSE:.024},w3={TIGHT:0,REGULAR:.55,LOOSE:1},V0={TIGHT:.03,REGULAR:.22,LOOSE:.5};function R3(e,t,n){return n?t<=.5?$n(e.waist-.03,e.crotch-.03,t/.5):$n(e.crotch-.03,e.knee-.05,(t-.5)/.5):t<=.5?$n(e.waist+.05,e.hip-.02,t/.5):$n(e.hip-.02,e.crotch-.08,(t-.5)/.5)}function H0(e,t){return t<=.5?$n(e.crotch-.1,e.knee+.02,t/.5):$n(e.knee+.02,e.ankle+.07,(t-.5)/.5)}function W0(e,t,n,i){let s=hr(e),r=Us(e),o=i==="OUTERWEAR",a=i==="DRESS",c=t.fit||"REGULAR",l=T3[c]+(o?.01:0)+(n.layerEase||0),h=t.length??.5,d=a?H0(s,h):R3(s,h,o),u=a?s.waist:d<s.hip-.01?s.hip:null,f=u??d,g=s.bust+.03,_=r.draped(g,a?0:w3[c]),p=o?U0(r,_,.07*s.s):_,m=o&&(!t.sleeve||t.sleeve==="NONE")?"LONG":t.sleeve||(a?"NONE":"SHORT"),M=M3[m]??.3,A=s.neck,v=r.radius(s.bust,Math.PI/2)+l,E=n.materials,b=n.runs||null,w=b3(b),y=(I,F=p)=>Math.max(r.radius(I,Math.PI/2,F),r.radius(I,-Math.PI/2,F))+l,T=null,C=(I,F)=>{let W=(F-d)/(A-d);if(a){let tt=F<u&&T?T(F):y(F);return[Hd(b,W,.5+.5*I/tt),W]}let $=.5+.5*I/v;return[w.center+($-.5)*2*w.half,W]},P=Si(.25+M*.65,0,1)*(w.sleeveV[1]-w.sleeveV[0])/.55,U=E3(e,o?"v":"crew"),O=new hn;if(O.add(nh(e,{torso:{grid:p,ease:()=>l},arm:{ease:l*.7+.002,widen:c==="LOOSE"?.014:o?.008:.004},leg:null,legsAsTorso:!0,cut:I=>{let F=Math.min(I.y-f+(u?.004:0),U(I.x0,I.y0,I.z0));return F=Math.min(F,M>0?(M-I.tArm)*.6+(1-I.wA)*.25:.42-I.wA),F},uv:{main:C,sleeve:(I,F,W)=>[S3(I>0?w.sleeveL:w.sleeveR,.5+.5*W),$n(w.sleeveV[1],Math.max(0,w.sleeveV[1]-P),Si(F/Math.max(M,.05),0,1))]},materials:{main:E.main,back:E.back,sleeve:E.main}})),u){let I=a?V0[c]??.22:o&&c==="LOOSE"?.1:.03,F=G0(e,{grid:a?r.draped(s.hip,1):p,flare:I,ease:l+.001,yHip:s.hip,yHem:d});T=tt=>Math.max(F(tt,Math.PI/2),F(tt,-Math.PI/2));let W=n.innerShells||[],$=(tt,X)=>{let j=F(tt,X);for(let Y of W)tt<=Y.yTop&&tt>=Y.yBottom&&(j=Math.max(j,Y.radius(tt,X)+.007));return j};O.add(z0(e,{yTop:u+.004,yBottom:d,radius:$,uv:(tt,X)=>C(tt,X),material:E.main,backMaterial:E.back}))}return O}function X0(e,t,n){let i=hr(e),s=Us(e),r=t.fit||"REGULAR",o=.005+(n.layerEase||0),a=H0(i,t.length??.5),c=V0[r]??.22,l=G0(e,{grid:s.draped(i.hip,1),flare:c,ease:o,yHip:i.hip,yHem:a}),h=i.waist+.015,d=u=>Math.max(l(u,Math.PI/2),l(u,-Math.PI/2));return n.innerShells&&n.innerShells.push({yTop:h,yBottom:a,radius:l}),z0(e,{yTop:h,yBottom:a,radius:l,uv:(u,f)=>{let g=(f-a)/(h-a);return[Hd(n.runs,g,.5+.5*u/d(f)),g]},material:n.materials.main,backMaterial:n.materials.back})}function Y0(e,t,n){let i=hr(e),s=Us(e),r=Jl(e),o=t.type==="SHORTS",a=t.fit||"REGULAR",c=t.length??(o?.4:1),l=o?$n(.16,.5,c):$n(.72,1,c),h=(a==="TIGHT"?.003:a==="LOOSE"?.014:.007)+(n.layerEase||0),d=i.waist+.012,u=O0(r,"legL",.55),f=O0(r,"legL",.12),g=(E,b)=>a==="TIGHT"?E+h:a==="LOOSE"?Math.max(E,$n(f*.95,f*1.05,Si(b,0,1)))+h:(b>.5?Math.max(E,u*1.02):E)+h,_=i.ankle+(1-l)*(i.crotch-i.ankle),p=s.radius(i.hip,Math.PI/2)+h+.01,m=r.limbs.legL.length,M=n.runs||null,A=(i.crotch-_)/(d-_),v=(E,b)=>{let w=B0(M,E);return w&&w.length===2?b>0?w[1]:w[0]:!M&&E<A?b>0?[.53,.95]:[.05,.47]:null};return nh(e,{torso:{grid:s.radii,ease:E=>$n(.004,h,eh(d,i.hip,E))},arm:null,leg:{radius:g},crotchBlend:i.crotch,cut:E=>{let b=d-E.y;return E.wL>.3&&(b=Math.min(b,(l-E.tLeg)*m)),E.wA>.2&&(b=-.01),b},uv:{main:(E,b,w,y)=>{let T=(b-_)/(d-_),C=Hd(M,T,.5+.5*E/p),P=y&&y.wL>0?v(T,y.legSide):null;if(!P)return[C,T];let U=P[0]+(P[1]-P[0])*(.5+.5*y.legDx);return[$n(C,U,Si(y.wL,0,1)),T]}},materials:{main:n.materials.main,back:n.materials.back}})}function O0(e,t,n){let i=e.limbs[t],s=t==="legL"?e.legL:t==="legR"?e.legR:t==="armL"?e.armL:e.armR,r=0,o=0;for(let a=0;a<e.count;a++){if(s[a]<.9)continue;let c=i.project(e.pos[a*3],e.pos[a*3+1],e.pos[a*3+2]);Math.abs(c.t-n)<.03&&(r+=c.r,o++)}return o?r/o-th:.05}function $0(e,t,n){let i=hr(e),s=Jl(e),r=k0(s),o=s.count,a=i.ankle+.03*i.s,c=new Float32Array(o*3),l=new Float32Array(o*3),h=new Float32Array(o),d=new Ft(n.color||"#e8e8e8"),u=d.getHSL({h:0,s:0,l:0}).l>.55?new Ft("#3b3b3b"):new Ft("#f1f1f1");for(let p=0;p<o;p++){let M=.005+(s.pos[p*3+1]<.03?.002:0),A=s.pos[p*3]+r[p*3]*M,v=s.pos[p*3+1]+r[p*3+1]*M,E=s.pos[p*3+2]+r[p*3+2]*M;v=Math.max(.0015,v),c[p*3]=A,c[p*3+1]=v,c[p*3+2]=E;let b=v<.016*i.s?u:d;l[p*3]=b.r,l[p*3+1]=b.g,l[p*3+2]=b.b;let w=s.legL[p]+s.legR[p];h[p]=w>.5?a-v:-1}let f=[],g=s.tris;for(let p=0;p<g.length;p+=3)h[g[p]]<0&&h[g[p+1]]<0&&h[g[p+2]]<0||f.push(g[p],g[p+1],g[p+2]);let _=new Ke;return _.setAttribute("position",new Ue(c,3)),_.setAttribute("color",new Ue(l,3)),_.setAttribute("cut",new Ue(h,1)),_.setIndex(f),_.computeVertexNormals(),_.computeBoundingSphere(),new Fe(_,lr({vertexColors:!0,roughness:.7}))}function q0(e,t,n){let i=hr(e),{asset:s,positions:r}=e,o=e.geometry("body").getAttribute("normal").array,a=e.joint("head"),c=.011*i.s,l=A=>i.top-.088*i.s-.35*(a.z-A),h=s.groups.body,d=new Map,u=[],f=[],g=[],_=A=>{let v=d.get(A);if(v===void 0){v=d.size,d.set(A,v);let E=r[A*3]+o[A*3]*c,b=r[A*3+1]+o[A*3+1]*c,w=r[A*3+2]+o[A*3+2]*c;u.push(E,b,w),f.push(r[A*3+1]-l(r[A*3+2]))}return v};for(let A=0;A<h.length;A+=3){let v=h[A],E=h[A+1],b=h[A+2];if(s.part[v]!==0||s.part[E]!==0||s.part[b]!==0)continue;let w=[v,E,b].map(y=>r[y*3+1]-l(r[y*3+2]));Math.max(...w)<-.01||g.push(_(v),_(E),_(b))}let p=new Ke;p.setAttribute("position",new Ie(u,3)),p.setAttribute("cut",new Ie(f,1)),p.setIndex(g),p.computeVertexNormals();let m=new hn;m.add(new Fe(p,n.materials.plain));let M=null;for(let A=0;A<u.length;A+=3)Math.abs(f[A/3])<.008&&Math.abs(u[A])<.02&&(!M||u[A+2]>M.z)&&(M={y:u[A+1],z:u[A+2]});if(M){let A=Math.abs(M.z-a.z),v=1.25,E=40,b=4,w=[],y=[],T=[];for(let P=0;P<=b;P++){let U=P/b;for(let O=0;O<=E;O++){let I=-v+2*v*O/E,F=.068*i.s*Math.cos(I/v*Math.PI*.45),W=A*.97+F*U;w.push(W*Math.sin(I),M.y-.004-.016*i.s*U*U,a.z+W*Math.cos(I)),T.push(1)}}for(let P=0;P<b;P++)for(let U=0;U<E;U++){let O=P*(E+1)+U;y.push(O,O+1,O+E+1,O+1,O+E+2,O+E+1)}let C=new Ke;C.setAttribute("position",new Ie(w,3)),C.setAttribute("cut",new Ie(T,1)),C.setIndex(y),C.computeVertexNormals(),m.add(new Fe(C,n.materials.plain))}return m}function K0(e,{female:t,top:n,bottom:i},s){let r=hr(e),o=Us(e),a=new hn,c=r.s;if(t&&n){let l=r.bust-.07*c,h=r.bust+.05*c;a.add(nh(e,{torso:{grid:o.radii,ease:()=>.003},arm:null,leg:null,cut:d=>d.wA>.25||d.wL>.2?-1:Math.min(d.y-l,h-d.y),uv:{main:()=>[.5,.5]},materials:{main:s}}))}if(i){let l=r.hip+.035*c;a.add(nh(e,{torso:{grid:o.radii,ease:()=>.002},arm:null,leg:{radius:h=>h+.002},cut:h=>h.wA>.2?-1:Math.min(l-h.y,h.wL>.3?(.075-h.tLeg)*1:1),uv:{main:()=>[.5,.5]},materials:{main:s}}))}return a}var Z0={PANTS:1,SHORTS:1,SKIRT:1,SHOES:1,TOP:2,DRESS:2,OUTERWEAR:3,HAT:4},C3="#8f9aa6",I3="#d8d2cb";function j0(e){let t=.012;for(let n of e)n.type==="OUTERWEAR"?t=Math.max(t,n.fit==="LOOSE"?.05:.04):(n.type==="TOP"||n.type==="DRESS")&&n.sleeve&&n.sleeve!=="NONE"&&(t=Math.max(t,n.fit==="LOOSE"?.035:.022));return t}function J0(e,t,n){var h;let i=new hn,s=new Set(t.map(d=>d.type)),r=s.has("TOP")||s.has("DRESS")||s.has("OUTERWEAR"),o=s.has("PANTS")||s.has("SHORTS")||s.has("SKIRT")||s.has("DRESS"),a=(((h=e.params)==null?void 0:h.gender)??0)<.5;(!r||!o)&&i.add(K0(e,{female:a,top:!r,bottom:!o},lr({color:I3,roughness:.8})));let c=t.map((d,u)=>({g:d,tex:n[u]})).sort((d,u)=>Z0[d.g.type]-Z0[u.g.type]),l=[];for(let{g:d,tex:u}of c){let f=d.color||(u==null?void 0:u.color)||C3,g={color:f,materials:{main:lr({map:(u==null?void 0:u.texture)||null,color:f}),back:lr({map:(u==null?void 0:u.backTexture)||(u==null?void 0:u.texture)||null,color:f}),plain:lr({color:f})},layerEase:P3(d.type,s),innerShells:l,runs:(u==null?void 0:u.runs)||null},_={...d,length:typeof d.length=="number"?d.length:void 0},p=null;switch(d.type){case"TOP":case"OUTERWEAR":case"DRESS":p=W0(e,_,g,d.type);break;case"SKIRT":p=X0(e,_,g);break;case"PANTS":case"SHORTS":p=Y0(e,_,g);break;case"SHOES":p=$0(e,_,g);break;case"HAT":p=q0(e,_,g);break;default:break}p&&(p.name=d.id||d.type,i.add(p))}return i}function P3(e,t){return e==="TOP"&&(t.has("PANTS")||t.has("SHORTS")||t.has("SKIRT"))?.004:e==="OUTERWEAR"&&(t.has("TOP")||t.has("DRESS"))?.008:0}var yr=typeof self<"u"?self:{};function v_(e,t){t:{for(var n=["CLOSURE_FLAGS"],i=yr,s=0;s<n.length;s++)if((i=i[n[s]])==null){n=null;break t}n=i}return(e=n&&n[e])!=null?e:t}function Re(e,t){e=e.split(".");for(var n,i=yr;e.length&&(n=e.shift());)e.length||t===void 0?i=i[n]&&i[n]!==Object.prototype[n]?i[n]:i[n]={}:i[n]=t}function ur(){throw Error("Invalid UTF8")}function Q0(e,t){return t=String.fromCharCode.apply(null,t),e==null?t:e+t}var Wd,L3,ih=void 0,D3=typeof TextDecoder<"u",N3=typeof TextEncoder<"u";function S_(e){if(N3)e=(L3||(L3=new TextEncoder)).encode(e);else{let n=0,i=new Uint8Array(3*e.length);for(let s=0;s<e.length;s++){var t=e.charCodeAt(s);if(t<128)i[n++]=t;else{if(t<2048)i[n++]=t>>6|192;else{if(t>=55296&&t<=57343){if(t<=56319&&s<e.length){let r=e.charCodeAt(++s);if(r>=56320&&r<=57343){t=1024*(t-55296)+r-56320+65536,i[n++]=t>>18|240,i[n++]=t>>12&63|128,i[n++]=t>>6&63|128,i[n++]=63&t|128;continue}s--}t=65533}i[n++]=t>>12|224,i[n++]=t>>6&63|128}i[n++]=63&t|128}}e=n===i.length?i:i.subarray(0,n)}return e}function M_(e){yr.setTimeout(()=>{throw e},0)}var U3=v_(610401301,!1),tg=v_(748402147,!0);function eg(){var e=yr.navigator;return e&&(e=e.userAgent)?e:""}var tf,ng=yr.navigator;function Uh(e){return Uh[" "](e),e}tf=ng&&ng.userAgentData||null,Uh[" "]=function(){};var b_={},wa=null;function F3(e){var t=e.length,n=3*t/4;n%3?n=Math.floor(n):"=.".indexOf(e[t-1])!=-1&&(n="=.".indexOf(e[t-2])!=-1?n-2:n-1);var i=new Uint8Array(n),s=0;return(function(r,o){function a(l){for(;c<r.length;){let h=r.charAt(c++),d=wa[h];if(d!=null)return d;if(!/^[\s\xa0]*$/.test(h))throw Error("Unknown base64 encoding at char: "+h)}return l}E_();for(var c=0;;){let l=a(-1),h=a(0),d=a(64),u=a(64);if(u===64&&l===-1)break;o(l<<2|h>>4),d!=64&&(o(h<<4&240|d>>2),u!=64&&o(d<<6&192|u))}})(e,function(r){i[s++]=r}),s!==n?i.subarray(0,s):i}function E_(){if(!wa){wa={};var e="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".split(""),t=["+/=","+/","-_=","-_.","-_"];for(let n=0;n<5;n++){let i=e.concat(t[n].split(""));b_[n]=i;for(let s=0;s<i.length;s++){let r=i[s];wa[r]===void 0&&(wa[r]=s)}}}}var O3=typeof Uint8Array<"u",A_=!(!(U3&&tf&&tf.brands.length>0)&&(eg().indexOf("Trident")!=-1||eg().indexOf("MSIE")!=-1))&&typeof btoa=="function",ig=/[-_.]/g,B3={"-":"+",_:"/",".":"="};function k3(e){return B3[e]||""}function T_(e){if(!A_)return F3(e);e=ig.test(e)?e.replace(ig,k3):e,e=atob(e);var t=new Uint8Array(e.length);for(let n=0;n<e.length;n++)t[n]=e.charCodeAt(n);return t}function wf(e){return O3&&e!=null&&e instanceof Uint8Array}var So={};function vr(){return z3||(z3=new Oi(null,So))}function Rf(e){w_(So);var t=e.g;return(t=t==null||wf(t)?t:typeof t=="string"?T_(t):null)==null?t:e.g=t}var z3,Oi=class{h(){return new Uint8Array(Rf(this)||0)}constructor(e,t){if(w_(t),this.g=e,e!=null&&e.length===0)throw Error("ByteString should be constructed with non-empty values")}};function w_(e){if(e!==So)throw Error("illegal external caller")}function R_(e,t){e.__closure__error__context__984382||(e.__closure__error__context__984382={}),e.__closure__error__context__984382.severity=t}var G3=void 0;function La(e){return R_(e=Error(e),"warning"),e}function Mo(e,t){if(e!=null){var n=G3??(G3={}),i=n[e]||0;i>=t||(n[e]=i+1,R_(e=Error(),"incident"),M_(e))}}function Mr(){return typeof BigInt=="function"}var Lo=typeof Symbol=="function"&&typeof Symbol()=="symbol";function Vi(e,t,n=!1){return typeof Symbol=="function"&&typeof Symbol()=="symbol"?n&&Symbol.for&&e?Symbol.for(e):e!=null?Symbol(e):Symbol():t}var Hs,V3=Vi("jas",void 0,!0),sg=Vi(void 0,"0di"),Ma=Vi(void 0,"1oa"),Kn=Vi(void 0,Symbol()),H3=Vi(void 0,"0ub"),W3=Vi(void 0,"0ubs"),ef=Vi(void 0,"0ubsb"),X3=Vi(void 0,"0actk"),bo=Vi("m_m","kb",!0),rg=Vi(),C_={Va:{value:0,configurable:!0,writable:!0,enumerable:!1}},I_=Object.defineProperties,At=Lo?V3:"Va",og=[];function Ba(e,t){Lo||At in e||I_(e,C_),e[At]|=t}function Je(e,t){Lo||At in e||I_(e,C_),e[At]=t}function ka(e){return Ba(e,34),e}function Da(e){return Ba(e,8192),e}Je(og,7),Hs=Object.freeze(og);var Eo={};function Bn(e,t){return t===void 0?e.h!==Sr&&!!(2&e.A[At]):!!(2&t)&&e.h!==Sr}var Sr={};function Fh(e,t){if(e!=null){if(typeof e=="string")e=e?new Oi(e,So):vr();else if(e.constructor!==Oi)if(wf(e))e=e.length?new Oi(new Uint8Array(e),So):vr();else{if(!t)throw Error();e=void 0}}return e}var _h=class{constructor(t,n,i){this.g=t,this.h=n,this.j=i}next(){var t=this.g.next();return t.done||(t.value=this.h.call(this.j,t.value)),t}[Symbol.iterator](){return this}},Y3=Object.freeze({});function P_(e,t,n){var i,s=128&t?0:-1,r=e.length;(i=!!r)&&(i=(i=e[r-1])!=null&&typeof i=="object"&&i.constructor===Object);var o=r+(i?-1:0);for(t=128&t?1:0;t<o;t++)n(t-s,e[t]);if(i){e=e[r-1];for(let a in e)!isNaN(a)&&n(+a,e[a])}}var L_={};function Do(e){return 128&e?L_:void 0}function Oh(e){return e.ib=!0,e}var $3=Oh(e=>typeof e=="number"),ag=Oh(e=>typeof e=="string"),q3=Oh(e=>typeof e=="boolean"),Bh=typeof yr.BigInt=="function"&&typeof yr.BigInt(0)=="bigint";function je(e){var t=e;if(ag(t)){if(!/^\s*(?:-?[1-9]\d*|0)?\s*$/.test(t))throw Error(String(t))}else if($3(t)&&!Number.isSafeInteger(t))throw Error(String(t));return Bh?BigInt(e):e=q3(e)?e?"1":"0":ag(e)?e.trim()||"0":String(e)}var nf=Oh(e=>Bh?e>=Z3&&e<=J3:e[0]==="-"?cg(e,K3):cg(e,j3)),K3=Number.MIN_SAFE_INTEGER.toString(),Z3=Bh?BigInt(Number.MIN_SAFE_INTEGER):void 0,j3=Number.MAX_SAFE_INTEGER.toString(),J3=Bh?BigInt(Number.MAX_SAFE_INTEGER):void 0;function cg(e,t){if(e.length>t.length)return!1;if(e.length<t.length||e===t)return!0;for(let n=0;n<e.length;n++){let i=e[n],s=t[n];if(i>s)return!1;if(i<s)return!0}}var D_,Q3=typeof Uint8Array.prototype.slice=="function",re=0,xe=0;function sf(e){var t=e>>>0;re=t,xe=(e-t)/4294967296>>>0}function br(e){if(e<0){sf(-e);let[t,n]=Pf(re,xe);re=t>>>0,xe=n>>>0}else sf(e)}function Cf(e){var t=D_||(D_=new DataView(new ArrayBuffer(8)));t.setFloat32(0,+e,!0),xe=0,re=t.getUint32(0,!0)}function N_(e,t){var n=4294967296*t+(e>>>0);return Number.isSafeInteger(n)?n:Ao(e,t)}function tE(e,t){return je(Mr()?BigInt.asUintN(64,(BigInt(t>>>0)<<BigInt(32))+BigInt(e>>>0)):Ao(e,t))}function U_(e,t){return Mr()?je(BigInt.asIntN(64,(BigInt.asUintN(32,BigInt(t))<<BigInt(32))+BigInt.asUintN(32,BigInt(e)))):je(If(e,t))}function Ao(e,t){if(e>>>=0,(t>>>=0)<=2097151)var n=""+(4294967296*t+e);else Mr()?n=""+(BigInt(t)<<BigInt(32)|BigInt(e)):(e=(16777215&e)+6777216*(n=16777215&(e>>>24|t<<8))+6710656*(t=t>>16&65535),n+=8147497*t,t*=2,e>=1e7&&(n+=e/1e7>>>0,e%=1e7),n>=1e7&&(t+=n/1e7>>>0,n%=1e7),n=t+lg(n)+lg(e));return n}function lg(e){return e=String(e),"0000000".slice(e.length)+e}function If(e,t){if(2147483648&t)if(Mr())e=""+(BigInt(0|t)<<BigInt(32)|BigInt(e>>>0));else{let[n,i]=Pf(e,t);e="-"+Ao(n,i)}else e=Ao(e,t);return e}function za(e){if(e.length<16)br(Number(e));else if(Mr())e=BigInt(e),re=Number(e&BigInt(4294967295))>>>0,xe=Number(e>>BigInt(32)&BigInt(4294967295));else{let t=+(e[0]==="-");xe=re=0;let n=e.length;for(let i=t,s=(n-t)%6+t;s<=n;i=s,s+=6){let r=Number(e.slice(i,s));xe*=1e6,(re=1e6*re+r)>=4294967296&&(xe+=Math.trunc(re/4294967296),xe>>>=0,re>>>=0)}if(t){let[i,s]=Pf(re,xe);re=i,xe=s}}}function Pf(e,t){return t=~t,e?e=1+~e:t+=1,[e,t]}function ci(e){return Array.prototype.slice.call(e)}var mr=typeof BigInt=="function"?BigInt.asIntN:void 0,rf=typeof BigInt=="function"?BigInt.asUintN:void 0,Bi=Number.isSafeInteger,Ga=Number.isFinite,Gs=Math.trunc,eE=je(0);function F_(e){if(typeof e!="number")throw Error(`Value of float/double field must be a number, found ${typeof e}: ${e}`);return e}function Mi(e){return e==null||typeof e=="number"?e:e==="NaN"||e==="Infinity"||e==="-Infinity"?Number(e):void 0}function xh(e){if(typeof e!="boolean"){var t=typeof e;throw Error(`Expected boolean but got ${t!="object"?t:e?Array.isArray(e)?"array":t:"null"}: ${e}`)}return e}var nE=/^-?([1-9][0-9]*|0)(\.[0-9]+)?$/;function No(e){switch(typeof e){case"bigint":return!0;case"number":return Ga(e);case"string":return nE.test(e);default:return!1}}function rs(e){if(e!=null){if(!Ga(e))throw La("enum");e|=0}return e}function Er(e){if(e==null)return e;if(typeof e=="string"&&e)e=+e;else if(typeof e!="number")return;return Ga(e)?0|e:void 0}function O_(e){if(e==null)return e;if(typeof e=="string"&&e)e=+e;else if(typeof e!="number")return;return Ga(e)?e>>>0:void 0}function B_(e,t){if(t??(t=1024),!No(e))throw La("int64");var n=typeof e;switch(t){case 512:switch(n){case"string":return yh(e);case"bigint":return String(mr(64,e));default:return V_(e)}case 1024:switch(n){case"string":return H_(e);case"bigint":return je(mr(64,e));default:return W_(e)}case 0:switch(n){case"string":return yh(e);case"bigint":return je(mr(64,e));default:return kh(e)}default:return(function(i,s=`unexpected value ${i}!`){throw Error(s)})(t,"Unknown format requested type for int64")}}function k_(e){var t=e.length;return(e[0]==="-"?t<20||t===20&&e<="-9223372036854775808":t<19||t===19&&e<="9223372036854775807")?e:(za(e),If(re,xe))}function z_(e){if(e[0]==="-")var t=!1;else t=(t=e.length)<20||t===20&&e<="18446744073709551615";return t?e:(za(e),Ao(re,xe))}function kh(e){if(e=Gs(e),!Bi(e)){br(e);var t=re,n=xe;(e=2147483648&n)&&(n=~n>>>0,(t=1+~t>>>0)==0&&(n=n+1>>>0)),e=typeof(t=N_(t,n))=="number"?e?-t:t:e?"-"+t:t}return e}function G_(e){return(e=Gs(e))>=0&&Bi(e)||(br(e),e=N_(re,xe)),e}function V_(e){return e=Gs(e),Bi(e)?e=String(e):(br(e),e=If(re,xe)),e}function yh(e){var t=Gs(Number(e));return Bi(t)?String(t):((t=e.indexOf("."))!==-1&&(e=e.substring(0,t)),k_(e))}function H_(e){var t=Gs(Number(e));return Bi(t)?je(t):((t=e.indexOf("."))!==-1&&(e=e.substring(0,t)),Mr()?je(mr(64,BigInt(e))):je(k_(e)))}function W_(e){return Bi(e)?je(kh(e)):je(V_(e))}function vh(e){var t=typeof e;return e==null?e:t==="bigint"?je(mr(64,e)):No(e)?t==="string"?H_(e):W_(e):void 0}function Lf(e){if(e==null)return e;var t=typeof e;if(t==="bigint")return String(mr(64,e));if(No(e)){if(t==="string")return yh(e);if(t==="number")return kh(e)}}function X_(e){if(e==null||typeof e=="string"||e instanceof Oi)return e}function Y_(e){if(typeof e!="string")throw Error();return e}function ss(e){if(e!=null&&typeof e!="string")throw Error();return e}function pn(e){return e==null||typeof e=="string"?e:void 0}function Df(e,t,n,i){return e!=null&&e[bo]===Eo?e:Array.isArray(e)?((i=(n=0|e[At])|32&i|2&i)!==n&&Je(e,i),new t(e)):(n?2&i?((e=t[sg])||(ka((e=new t).A),e=t[sg]=e),t=e):t=new t:t=void 0,t)}function iE(e,t,n){return(e=t?B_(e,1024):vh(e))==null?n?eE:void 0:e}function sE(e){return e}var rE={},oE=(function(){try{return Uh(new class extends Map{constructor(){super()}}),!1}catch{return!0}})(),Ca=class{constructor(){this.g=new Map}get(t){return this.g.get(t)}set(t,n){return this.g.set(t,n),this.size=this.g.size,this}delete(t){return t=this.g.delete(t),this.size=this.g.size,t}clear(){this.g.clear(),this.size=this.g.size}has(t){return this.g.has(t)}entries(){return this.g.entries()}keys(){return this.g.keys()}values(){return this.g.values()}forEach(t,n){return this.g.forEach(t,n)}[Symbol.iterator](){return this.entries()}},aE=oE?(Object.setPrototypeOf(Ca.prototype,Map.prototype),Object.defineProperties(Ca.prototype,{size:{value:0,configurable:!0,enumerable:!0,writable:!0}}),Ca):class extends Map{constructor(){super()}};function hg(e){return e}function Xd(e){if(2&e.M)throw Error("Cannot mutate an immutable Map")}var cE,as=class extends aE{constructor(e,t,n=hg,i=hg){super(),this.M=0|e[At],this.N=t,this.ba=n,this.na=this.N?lE:i;for(let s=0;s<e.length;s++){let r=e[s],o=n(r[0],!1,!0),a=r[1];t?a===void 0&&(a=null):a=i(r[1],!1,!0,void 0,void 0,this.M),super.set(o,a)}}ea(e){return Da(Array.from(super.entries(),e))}clear(){Xd(this),super.clear()}delete(e){return Xd(this),super.delete(this.ba(e,!0,!1))}entries(){if(this.N){var e=super.keys();e=new _h(e,hE,this)}else e=super.entries();return e}values(){if(this.N){var e=super.keys();e=new _h(e,as.prototype.get,this)}else e=super.values();return e}forEach(e,t){this.N?super.forEach((n,i,s)=>{e.call(t,s.get(i),i,s)}):super.forEach(e,t)}set(e,t){return Xd(this),(e=this.ba(e,!0,!1))==null?this:t==null?(super.delete(e),this):super.set(e,this.na(t,!0,!0,this.N,!1,this.M))}gb(e){var t=this.ba(e[0],!1,!0);e=e[1],e=this.N?e===void 0?null:e:this.na(e,!1,!0,void 0,!1,this.M),super.set(t,e)}has(e){return super.has(this.ba(e,!1,!1))}get(e){e=this.ba(e,!1,!1);var t=super.get(e);if(t!==void 0){var n=this.N;return n?((n=this.na(t,!1,!0,n,this.Fa,this.M))!==t&&super.set(e,n),n):t}}[Symbol.iterator](){return this.entries()}};function lE(e,t,n,i,s,r){return e=Df(e,i,n,r),s&&(e=Uf(e)),e}function hE(e){return[e,this.get(e)]}function ug(){return cE||(cE=new as(ka([]),void 0,void 0,void 0,rE))}function zh(e){return Kn?e[Kn]:void 0}function Sh(e,t){for(let n in e)!isNaN(n)&&t(e,+n,e[n])}as.prototype.toJSON=void 0;var uE,dE,fE,of=class{},pE={cb:!0};function mE(e,t){t<100||Mo(W3,1)}function Gh(e,t,n,i){var s=i!==void 0;i=!!i;var r,o=Kn;!s&&Lo&&o&&(r=e[o])&&Sh(r,mE),o=[];var a=e.length;r=4294967295;var c=!1,l=!!(64&t),h=l?128&t?0:-1:void 0;if(!(1&t)){var d=a&&e[a-1];d!=null&&typeof d=="object"&&d.constructor===Object?r=--a:d=void 0,!l||128&t||s||(c=!0,r=(uE??sE)(r-h,h,e,d,void 0)+h)}t=void 0;for(var u=0;u<a;u++){let f=e[u];if(f!=null&&(f=n(f,i))!=null)if(l&&u>=r){let g=u-h;(t??(t={}))[g]=f}else o[u]=f}if(d)for(let f in d){if((a=d[f])==null||(a=n(a,i))==null)continue;let g;u=+f,l&&!Number.isNaN(u)&&(g=u+h)<r?o[g]=a:(t??(t={}))[f]=a}return t&&(c?o.push(t):o[r]=t),s&&Kn&&(e=zh(e))&&e instanceof of&&(o[Kn]=(function(f){var g=new of;return Sh(f,(_,p,m)=>{g[p]=ci(m)}),g.ka=f.ka,g})(e)),o}function gE(e){return e[0]=Na(e[0]),e[1]=Na(e[1]),e}function Na(e){switch(typeof e){case"number":return Number.isFinite(e)?e:""+e;case"bigint":return nf(e)?Number(e):""+e;case"boolean":return e?1:0;case"object":if(Array.isArray(e)){var t=0|e[At];return e.length===0&&1&t?void 0:Gh(e,t,Na)}if(e!=null&&e[bo]===Eo)return $_(e);if(e instanceof Oi){if((t=e.g)==null)e="";else if(typeof t=="string")e=t;else{if(A_){for(var n="",i=0,s=t.length-10240;i<s;)n+=String.fromCharCode.apply(null,t.subarray(i,i+=10240));n+=String.fromCharCode.apply(null,i?t.subarray(i):t),t=btoa(n)}else{n===void 0&&(n=0),E_(),n=b_[n],i=Array(Math.floor(t.length/3)),s=n[64]||"";let l=0,h=0;for(;l<t.length-2;l+=3){var r=t[l],o=t[l+1],a=t[l+2],c=n[r>>2];r=n[(3&r)<<4|o>>4],o=n[(15&o)<<2|a>>6],a=n[63&a],i[h++]=c+r+o+a}switch(c=0,a=s,t.length-l){case 2:a=n[(15&(c=t[l+1]))<<2]||s;case 1:t=t[l],i[h]=n[t>>2]+n[(3&t)<<4|c>>4]+a+s}t=i.join("")}e=e.g=t}return e}return e instanceof as?e=e.size!==0?e.ea(gE):void 0:void 0}return e}function $_(e){return Gh(e=e.A,0|e[At],Na)}function gr(e,t){return q_(e,t[0],t[1])}function q_(e,t,n,i=0){if(e==null){var s=32;n?(e=[n],s|=128):e=[],t&&(s=-16760833&s|(1023&t)<<14)}else{if(!Array.isArray(e))throw Error("narr");if(s=0|e[At],tg&&1&s)throw Error("rfarr");if(2048&s&&!(2&s)&&(function(){if(tg)throw Error("carr");Mo(X3,5)})(),256&s)throw Error("farr");if(64&s)return(s|i)!==s&&Je(e,s|i),e;if(n&&(s|=128,n!==e[0]))throw Error("mid");t:{s|=64;var r=(n=e).length;if(r){var o=r-1;let c=n[o];if(c!=null&&typeof c=="object"&&c.constructor===Object){if((o-=t=128&s?0:-1)>=1024)throw Error("pvtlmt");for(var a in c)(r=+a)<o&&(n[r+t]=c[a],delete c[a]);s=-16760833&s|(1023&o)<<14;break t}}if(t){if((a=Math.max(t,r-(128&s?0:-1)))>1024)throw Error("spvt");s=-16760833&s|(1023&a)<<14}}}return Je(e,64|s|i),e}function _E(e,t){if(typeof e!="object")return e;if(Array.isArray(e)){var n=0|e[At];return e.length===0&&1&n?void 0:dg(e,n,t)}if(e!=null&&e[bo]===Eo)return fg(e);if(e instanceof as){if(2&(t=e.M))return e;if(!e.size)return;if(n=ka(e.ea()),e.N)for(e=0;e<n.length;e++){let i=n[e],s=i[1];s=s==null||typeof s!="object"?void 0:s!=null&&s[bo]===Eo?fg(s):Array.isArray(s)?dg(s,0|s[At],!!(32&t)):void 0,i[1]=s}return n}return e instanceof Oi?e:void 0}function dg(e,t,n){return 2&t||(!n||4096&t||16&t?e=Uo(e,t,!1,n&&!(16&t)):(Ba(e,34),4&t&&Object.freeze(e))),e}function Nf(e,t,n){return e=new e.constructor(t),n&&(e.h=Sr),e.m=Sr,e}function fg(e){var t=e.A,n=0|t[At];return Bn(e,n)?e:Ff(e,t,n)?Nf(e,t):Uo(t,n)}function Uo(e,t,n,i){return i??(i=!!(34&t)),e=Gh(e,t,_E,i),i=32,n&&(i|=2),Je(e,t=16769217&t|i),e}function Uf(e){var t=e.A,n=0|t[At];return Bn(e,n)?Ff(e,t,n)?Nf(e,t,!0):new e.constructor(Uo(t,n,!1)):e}function Fo(e){if(e.h!==Sr)return!1;var t=e.A;return Ba(t=Uo(t,0|t[At]),2048),e.A=t,e.h=void 0,e.m=void 0,!0}function Ar(e){if(!Fo(e)&&Bn(e,0|e.A[At]))throw Error()}function Ws(e,t){t===void 0&&(t=0|e[At]),32&t&&!(4096&t)&&Je(e,4096|t)}function Ff(e,t,n){return!!(2&n)||!(!(32&n)||4096&n)&&(Je(t,2|n),e.h=Sr,!0)}var K_=je(0),Fs={};function ke(e,t,n,i){if((t=cs(e.A,t,void 0,i))!==null||n&&e.m!==Sr)return t}function cs(e,t,n,i){if(t===-1)return null;var s=t+(n?0:-1),r=e.length-1;if(!(r<1+(n?0:-1))){if(s>=r){var o=e[r];if(o!=null&&typeof o=="object"&&o.constructor===Object){n=o[t];var a=!0}else{if(s!==r)return;n=o}}else n=e[s];if(i&&n!=null){if((i=i(n))==null)return i;if(!Object.is(i,n))return a?o[t]=i:e[s]=i,i}return n}}function Vt(e,t,n,i){Ar(e);var s=e.A;return He(s,0|s[At],t,n,i),e}function He(e,t,n,i,s){var r=n+(s?0:-1),o=e.length-1;if(o>=1+(s?0:-1)&&r>=o){let a=e[o];if(a!=null&&typeof a=="object"&&a.constructor===Object)return a[n]=i,t}return r<=o?(e[r]=i,t):(i!==void 0&&(n>=(o=(t??(t=0|e[At]))>>14&1023||536870912)?i!=null&&(e[o+(s?0:-1)]={[n]:i}):e[r]=i),t)}function Z_(e,t,n,i){var s=e.A;return n1(s,0|s[At],t,e=t1(e,i)===n?n:-1)!==void 0}function dr(){return Y3===void 0?2:4}function fr(e,t,n,i,s){var r=e.A,o=0|r[At];i=Bn(e,o)?1:i,s=!!s||i===3,i===2&&Fo(e)&&(o=0|(r=e.A)[At]);var a=(e=Of(r,t))===Hs?7:0|e[At],c=Bf(a,o),l=!(4&c);if(l){4&c&&(e=ci(e),a=0,c=ks(c,o),o=He(r,o,t,e));let h=0,d=0;for(;h<e.length;h++){let u=n(e[h]);u!=null&&(e[d++]=u)}d<h&&(e.length=d),n=-513&c|4,c=n&=-1025,c&=-4097}return c!==a&&(Je(e,c),2&c&&Object.freeze(e)),j_(e,c,r,o,t,i,l,s)}function j_(e,t,n,i,s,r,o,a){var c=t;return r===1||r===4&&(2&t||!(16&t)&&32&i)?Bs(t)||((t|=!e.length||o&&!(4096&t)||32&i&&!(4096&t||16&t)?2:256)!==c&&Je(e,t),Object.freeze(e)):(r===2&&Bs(t)&&(e=ci(e),c=0,t=ks(t,i),i=He(n,i,s,e)),Bs(t)||(a||(t|=16),t!==c&&Je(e,t))),2&t||!(4096&t||16&t)||Ws(n,i),e}function Of(e,t,n){return e=cs(e,t,n),Array.isArray(e)?e:Hs}function Bf(e,t){return 2&t&&(e|=2),1|e}function Bs(e){return!!(2&e)&&!!(4&e)||!!(256&e)}function J_(e){return Fh(e,!0)}function Q_(e){e=ci(e);for(let t=0;t<e.length;t++){let n=e[t]=ci(e[t]);Array.isArray(n[1])&&(n[1]=ka(n[1]))}return Da(e)}function Va(e,t,n,i){Ar(e),He(e=e.A,0|e[At],t,(i==="0"?Number(n)===0:n===i)?void 0:n)}function Xs(e,t,n){if(2&t)throw Error();var i=Do(t),s=Of(e,n,i),r=s===Hs?7:0|s[At],o=Bf(r,t);return(2&o||Bs(o)||16&o)&&(o===r||Bs(o)||Je(s,o),s=ci(s),r=0,o=ks(o,t),He(e,t,n,s,i)),(o&=-13)!==r&&Je(s,o),s}function t1(e,t){return zf(kf(e=e.A),e,void 0,t)}function kf(e){if(Lo)return e[Ma]??(e[Ma]=new Map);if(Ma in e)return e[Ma];var t=new Map;return Object.defineProperty(e,Ma,{value:t}),t}function e1(e,t,n,i,s){var r=kf(e),o=zf(r,e,t,n,s);return o!==i&&(o&&(t=He(e,t,o,void 0,s)),r.set(n,i)),t}function zf(e,t,n,i,s){var r=e.get(i);if(r!=null)return r;r=0;for(let o=0;o<i.length;o++){let a=i[o];cs(t,a,s)!=null&&(r!==0&&(n=He(t,n,r,void 0,s)),r=a)}return e.set(i,r),r}function Gf(e,t,n){var i=0|e[At],s=Do(i),r=cs(e,n,s);if(r!=null&&r[bo]===Eo){if(!Bn(r))return Fo(r),r.A;var o=r.A}else Array.isArray(r)&&(o=r);if(o){let a=0|o[At];2&a&&(o=Uo(o,a))}return(o=gr(o,t))!==r&&He(e,i,n,o,s),o}function n1(e,t,n,i,s){var r=!1;if((i=cs(e,i,s,o=>{var a=Df(o,n,!1,t);return r=a!==o&&a!=null,a}))!=null)return r&&!Bn(i)&&Ws(e,t),i}function le(e,t,n,i){var s=e.A,r=0|s[At];if((t=n1(s,r,t,n,i))==null)return t;if(!Bn(e,r=0|s[At])){let o=Uf(t);o!==t&&(Fo(e)&&(r=0|(s=e.A)[At]),Ws(s,r=He(s,r,n,t=o,i)))}return t}function i1(e,t,n,i,s,r,o,a){var c=Bn(e,n);r=c?1:r,o=!!o||r===3,c=a&&!c,(r===2||c)&&Fo(e)&&(n=0|(t=e.A)[At]);var l=(e=Of(t,s))===Hs?7:0|e[At],h=Bf(l,n);if(a=!(4&h)){var d=e,u=n;let f=!!(2&h);f&&(u|=2);let g=!f,_=!0,p=0,m=0;for(;p<d.length;p++){let M=Df(d[p],i,!1,u);if(M instanceof i){if(!f){let A=Bn(M);g&&(g=!A),_&&(_=A)}d[m++]=M}}m<p&&(d.length=m),h|=4,h=_?-4097&h:4096|h,h=g?8|h:-9&h}if(h!==l&&(Je(e,h),2&h&&Object.freeze(e)),c&&!(8&h||!e.length&&(r===1||r===4&&(2&h||!(16&h)&&32&n)))){for(Bs(h)&&(e=ci(e),h=ks(h,n),n=He(t,n,s,e)),i=e,c=h,l=0;l<i.length;l++)(d=i[l])!==(h=Uf(d))&&(i[l]=h);c|=8,Je(e,h=c=i.length?4096|c:-4097&c)}return j_(e,h,t,n,s,r,a,o)}function ls(e,t,n){var i=e.A;return i1(e,i,0|i[At],t,n,dr(),!1,!0)}function s1(e){return e==null&&(e=void 0),e}function Nt(e,t,n,i,s){return Vt(e,n,i=s1(i),s),i&&!Bn(i)&&Ws(e.A),e}function ki(e,t,n,i){t:{var s=i=s1(i);Ar(e);let r=e.A,o=0|r[At];if(s==null){let a=kf(r);if(zf(a,r,o,n)!==t)break t;a.set(n,0)}else o=e1(r,o,n,t);He(r,o,t,s)}return i&&!Bn(i)&&Ws(e.A),e}function af(e,t,n){Ar(e);var i=e.A,s=0|i[At];if(n==null)return He(i,s,t),e;var r=n===Hs?7:0|n[At],o=r,a=Bs(r),c=a||Object.isFrozen(n),l=!0,h=!0;for(let u=0;u<n.length;u++){var d=n[u];a||(d=Bn(d),l&&(l=!d),h&&(h=d))}return a||(r=l?13:5,r=h?-4097&r:4096|r),c&&r===o||(n=ci(n),o=0,r=ks(r,s)),r!==o&&Je(n,r),s=He(i,s,t,n),2&r||!(4096&r||16&r)||Ws(i,s),e}function ks(e,t){return-273&(2&t?2|e:-3&e)}function Ua(e,t,n,i){var s=i;Ar(e),e=i1(e,i=e.A,0|i[At],n,t,2,!0),s=s??new n,e.push(s),t=n=e===Hs?7:0|e[At],(s=Bn(s))?(n&=-9,e.length===1&&(n&=-4097)):n|=4096,n!==t&&Je(e,n),s||Ws(i)}function ai(e,t,n){return Er(ke(e,t,n))}function Ve(e,t){return ke(e,t,void 0,Mi)??0}function pg(e,t,n){return le(e,t,n=t1(e,op)===n?n:-1,void 0)}function cf(e,t){Va(e,3,t==null?t:xh(t),!1)}function zi(e,t,n){if(n!=null){if(typeof n!="number"||!Ga(n))throw La("int32");n|=0}Vt(e,t,n)}function Yd(e,t,n){return Vt(e,t,n==null?n:B_(n))}function hh(e,t,n){return Vt(e,t,n==null?n:(function(i){if(!No(i))throw La("uint64");switch(typeof i){case"string":var s=Gs(Number(i));return Bi(s)&&s>=0?i=je(s):((s=i.indexOf("."))!==-1&&(i=i.substring(0,s)),i=Mr()?je(rf(64,BigInt(i))):je(z_(i))),i;case"bigint":return je(rf(64,i));default:return Bi(i)?i=je(G_(i)):((i=Gs(i))>=0&&Bi(i)?i=String(i):(br(i),i=Ao(re,xe)),i=je(i)),i}})(n))}function Dt(e,t,n){Vt(e,t,n==null?n:F_(n))}function xo(e,t,n){Va(e,t,n==null?n:F_(n),0)}function Zn(e,t,n){Va(e,t,ss(n),"")}function Mh(e,t,n){{Ar(e);let o=e.A,a=0|o[At];if(n==null)He(o,a,t);else{var i=e=n===Hs?7:0|n[At],s=Bs(e),r=s||Object.isFrozen(n);for(s||(e=0),r||(n=ci(n),i=0,e=ks(e,a),r=!1),e|=5,e|=(4&e?512&e?512:1024&e?1024:0:void 0)??1024,s=0;s<n.length;s++){let c=n[s],l=Y_(c);Object.is(c,l)||(r&&(n=ci(n),i=0,e=ks(e,a),r=!1),n[s]=l)}e!==i&&(r&&(n=ci(n),e=ks(e,a)),Je(n,e)),He(o,a,t,n)}}}function Vh(e,t,n){Ar(e),fr(e,t,pn,2,!0).push(Y_(n))}var go=class{constructor(e,t,n){if(this.buffer=e,n&&!t)throw Error();this.g=t}};function Hh(e,t){if(typeof e=="string")return new go(T_(e),t);if(Array.isArray(e))return new go(new Uint8Array(e),t);if(e.constructor===Uint8Array)return new go(e,!1);if(e.constructor===ArrayBuffer)return e=new Uint8Array(e),new go(e,!1);if(e.constructor===Oi)return t=Rf(e)||new Uint8Array(0),new go(t,!0,e);if(e instanceof Uint8Array)return e=e.constructor===Uint8Array?e:new Uint8Array(e.buffer,e.byteOffset,e.byteLength),new go(e,!1);throw Error()}function Vf(e,t){var n=0,i=0,s=0,r=e.h,o=e.g;do{var a=r[o++];n|=(127&a)<<s,s+=7}while(s<32&&128&a);if(s>32)for(i|=(127&a)>>4,s=3;s<32&&128&a;s+=7)i|=(127&(a=r[o++]))<<s;if(_r(e,o),!(128&a))return t(n>>>0,i>>>0);throw Error()}function Hf(e){for(var t=0,n=e.g,i=n+10,s=e.h;n<i;){let r=s[n++];if(t|=r,!(128&r))return _r(e,n),!!(127&t)}throw Error()}function hs(e){var t=e.h,n=e.g,i=t[n++],s=127&i;if(128&i&&(s|=(127&(i=t[n++]))<<7,128&i&&(s|=(127&(i=t[n++]))<<14,128&i&&(s|=(127&(i=t[n++]))<<21,128&i&&(s|=(i=t[n++])<<28,128&i&&128&t[n++]&&128&t[n++]&&128&t[n++]&&128&t[n++]&&128&t[n++])))))throw Error();return _r(e,n),s}function Gi(e){return hs(e)>>>0}function bh(e){return Vf(e,U_)}function lf(e){var t=e.h,n=e.g,i=t[n],s=t[n+1],r=t[n+2];return t=t[n+3],_r(e,e.g+4),(i|s<<8|r<<16|t<<24)>>>0}function Eh(e){var t=lf(e);e=2*(t>>31)+1;var n=t>>>23&255;return t&=8388607,n==255?t?NaN:e*(1/0):n==0?1401298464324817e-60*e*t:e*Math.pow(2,n-150)*(t+8388608)}function xE(e){return hs(e)}function _r(e,t){if(e.g=t,t>e.j)throw Error()}function r1(e,t){if(t<0)throw Error();var n=e.g;if((t=n+t)>e.j)throw Error();return e.g=t,n}function o1(e,t){if(t==0)return vr();var n=r1(e,t);return e.fa&&e.o?n=e.h.subarray(n,n+t):(e=e.h,n=n===(t=n+t)?new Uint8Array(0):Q3?e.slice(n,t):new Uint8Array(e.subarray(n,t))),n.length==0?vr():new Oi(n,So)}var yE=class{constructor(e,t,n,i){this.h=null,this.o=!1,this.g=this.j=this.m=0,this.init(e,t,n,i)}init(e,t,n,{fa:i=!1,ma:s=!1}={}){this.fa=i,this.ma=s,e&&(e=Hh(e,this.ma),this.h=e.buffer,this.o=e.g,this.m=t||0,this.j=n!==void 0?this.m+n:this.h.length,this.g=this.m)}clear(){this.h=null,this.o=!1,this.g=this.j=this.m=0,this.fa=!1}},mg=[],To=0;function a1(e,t,n,i){if(Ah.length){let s=Ah.pop();return s.v(i),s.g.init(e,t,n,i),s}return new vE(e,t,n,i)}function c1(e){e.g.clear(),e.j=-1,e.h=-1,Ah.length<100&&Ah.push(e)}function l1(e){var t=e.g;if(t.g==t.j)return!1;e.m=e.g.g;var n=Gi(e.g);if(t=n>>>3,!((n&=7)>=0&&n<=5)||t<1)throw Error();return e.j=t,e.h=n,!0}function uh(e){try{switch(e.h){case 0:e.h!=0?uh(e):Hf(e.g);break;case 1:var t=e.g;_r(t,t.g+8);break;case 2:if(e.h!=2)uh(e);else{var n=Gi(e.g),i=e.g;_r(i,i.g+n)}break;case 5:var s=e.g;_r(s,s.g+4);break;case 3:h1();let r=e.j;try{for(;;){if(!l1(e))throw Error();if(e.h==4){if(e.j!=r)throw Error();break}uh(e)}}catch(o){throw o instanceof RangeError?new SyntaxError:o}finally{To>0&&To--}break;default:throw Error()}}catch(r){throw r instanceof RangeError?new SyntaxError:r}}function h1(){if(To>=100)throw new SyntaxError;To++}function Ha(e,t,n){var i=e.g.j,s=Gi(e.g),r=(s=e.g.g+s)-i;if(r<=0&&(e.g.j=s,n(t,e,void 0,void 0,void 0),r=s-e.g.g),r)throw Error();return e.g.g=s,e.g.j=i,t}function Wf(e){var t=Gi(e.g),n=r1(e=e.g,t);if(e=e.h,D3){var i,s=e;(i=Wd)||(i=Wd=new TextDecoder("utf-8",{fatal:!0})),t=n+t,s=n===0&&t===s.length?s:s.subarray(n,t);try{var r=i.decode(s)}catch(a){if(ih===void 0){try{i.decode(new Uint8Array([128]))}catch{}try{i.decode(new Uint8Array([97])),ih=!0}catch{ih=!1}}throw!ih&&(Wd=void 0),a}}else{t=(r=n)+t,n=[];let a,c=null;for(;r<t;){var o=e[r++];o<128?n.push(o):o<224?r>=t?ur():(a=e[r++],o<194||(192&a)!=128?(r--,ur()):n.push((31&o)<<6|63&a)):o<240?r>=t-1?ur():(a=e[r++],(192&a)!=128||o===224&&a<160||o===237&&a>=160||(192&(i=e[r++]))!=128?(r--,ur()):n.push((15&o)<<12|(63&a)<<6|63&i)):o<=244?r>=t-2?ur():(a=e[r++],(192&a)!=128||a-144+(o<<28)>>30||(192&(i=e[r++]))!=128||(192&(s=e[r++]))!=128?(r--,ur()):(o=(7&o)<<18|(63&a)<<12|(63&i)<<6|63&s,o-=65536,n.push(55296+(o>>10&1023),56320+(1023&o)))):ur(),n.length>=8192&&(c=Q0(c,n),n.length=0)}r=Q0(c,n)}return r}function Xf(e){var t=Gi(e.g);return o1(e.g,t)}function Wa(e,t,n){var i=Gi(e.g);for(i=e.g.g+i;e.g.g<i;)n.push(t(e.g))}var vE=class{constructor(e,t,n,i){if(mg.length){let s=mg.pop();s.init(e,t,n,i),e=s}else e=new yE(e,t,n,i);this.g=e,this.m=this.g.g,this.h=this.j=-1,this.v(i)}v({ra:e=!1}={}){this.ra=e}},Ah=[];function SE(e){return new Th(4294967295&e,Math.floor(e/4294967296))}function gg(e){return e?/^\d+$/.test(e)?(za(e),new Th(re,xe)):null:ME||(ME=new Th(0,0))}var ME,Th=class{constructor(e,t){this.h=e>>>0,this.g=t>>>0}};function bE(e){return new wh(4294967295&e,Math.floor(e/4294967296))}function u1(e){return e?/^-?\d+$/.test(e)?(za(e),new wh(re,xe)):null:EE||(EE=new wh(0,0))}var EE,_g,xg,yg,$d,vg,ba,sh,wh=class{constructor(e,t){this.h=e>>>0,this.g=t>>>0}};function d1(e,t,n){return typeof BigInt64Array<"u"?(ba||(ba=new BigInt64Array(1),sh=new Uint32Array(ba.buffer),ba[0]=BigInt(1),vg=sh[0]===1),ba[0]=e,new t(sh[e=vg?0:1],sh[1-e])):($d||(_g=BigInt(Number.MIN_SAFE_INTEGER),xg=BigInt(Number.MAX_SAFE_INTEGER),yg=BigInt(4294967295),$d=BigInt(32)),e>=_g&&e<=xg?n(Number(e)):(e=BigInt.asUintN(64,e),new t(Number(e&yg),Number(e>>$d))))}function os(e,t,n){for(;n>0||t>127;)e.g.push(127&t|128),t=(t>>>7|n<<25)>>>0,n>>>=7;e.g.push(t)}function Oo(e,t){for(;t>127;)e.g.push(127&t|128),t>>>=7;e.g.push(t)}function Xa(e,t){if(t>=0)Oo(e,t);else{for(let n=0;n<9;n++)e.g.push(127&t|128),t>>=7;e.g.push(1)}}function AE(e,t){za(t),(function(n){var i=xe>>31;n(re<<1^i,(xe<<1|re>>>31)^i)})((n,i)=>{os(e,n>>>0,i>>>0)})}function Fa(e,t){e.g.push(t>>>0&255),e.g.push(t>>>8&255),e.g.push(t>>>16&255),e.g.push(t>>>24&255)}var TE=class{constructor(){this.g=[]}length(){return this.g.length}end(){var e=this.g;return this.g=[],e}};function wo(e,t){t.length!==0&&(e.j.push(t),e.h+=t.length)}function Rn(e,t,n){Oo(e.g,8*t+n)}function Yf(e,t){return Rn(e,t,2),t=e.g.end(),wo(e,t),t.push(e.h),t}function $f(e,t){var n=t.pop();for(n=e.h+e.g.length()-n;n>127;)t.push(127&n|128),n>>>=7,e.h++;t.push(n),e.h++}function f1(e,t,n){if(n!=null)switch(Rn(e,t,0),typeof n){case"number":e=e.g,br(n),os(e,re,xe);break;case"bigint":n=d1(n,wh,bE),os(e.g,n.h,n.g);break;default:n=u1(n),os(e.g,n.h,n.g)}}function Ya(e,t,n){Rn(e,t,2),Oo(e.g,n.length),wo(e,e.g.end()),wo(e,n)}function Rh(e,t,n,i){n!=null&&(t=Yf(e,t),i(n,e),$f(e,t))}var wE=class{constructor(){this.j=[],this.h=0,this.g=new TE}};function p1(e){typeof e=="string"&&u1(e)}function li(){var e=class{constructor(){throw Error()}};return Object.setPrototypeOf(e,e.prototype),e}var qf=li(),m1=li(),Kf=li(),Wh=li(),Zf=li(),Xh=li(),RE=li(),CE=li(),Yh=li(),IE=li(),$h=li(),jf=li();function Hi(e,t,n){var i=e.A;Kn&&Kn in i&&(i=i[Kn])&&delete i[t.g],t.h?t.o(e,t.h,t.g,n,t.j):t.o(e,t.g,n,t.j)}var mt=class{constructor(e,t){this.A=q_(e,t,void 0,2048)}toJSON(){return $_(this)}o(){var s;var e=mA,t=this.A,n=e.g,i=Kn;if(Lo&&i&&((s=t[i])==null?void 0:s[n])!=null&&Mo(H3,3),t=e.g,rg&&Kn&&rg===void 0&&(i=(n=this.A)[Kn])&&(i=i.ka))try{i(n,t,pE)}catch(r){M_(r)}return e.h?e.m(this,e.h,e.g,e.j):e.m(this,e.g,e.defaultValue,e.j)}clone(){var e=this.A,t=0|e[At];return Ff(this,e,t)?Nf(this,e,!0):new this.constructor(Uo(e,t,!1))}};mt.prototype[bo]=Eo,mt.prototype.toString=function(){return this.A.toString()};var Bo=class{constructor(e,t,n){this.g=e,this.h=t,e=qf,this.j=!!e&&n===e||!1}};function qh(e,t){return new Bo(e,t,qf)}function g1(e,t,n,i,s){Rh(e,n,v1(t,i),s)}var _1,x1,PE=qh(function(e,t,n,i,s){return e.h===2&&(Ha(e,Gf(t,i,n),s),!0)},g1),LE=qh(function(e,t,n,i,s){return e.h===2&&(Ha(e,Gf(t,i,n),s),!0)},g1),Kh=Symbol(),Zh=Symbol(),hf=Symbol(),Sg=Symbol(),Mg=Symbol();function Tr(e,t,n,i){var s=i[e];if(s)return s;(s={}).Ea=i,s.ca=(function(d){switch(typeof d){case"boolean":return dE||(dE=[0,void 0,!0]);case"number":return d>0?void 0:d===0?fE||(fE=[0,void 0]):[-d,void 0];case"string":return[0,d];case"object":return d}})(i[0]);var r=i[1],o=1;r&&r.constructor===Object&&(s.ia=r,typeof(r=i[++o])=="function"&&(s.wa=!0,_1??(_1=r),x1??(x1=i[o+1]),r=i[o+=2]));for(var a={};r&&Array.isArray(r)&&r.length&&typeof r[0]=="number"&&r[0]>0;){for(var c=0;c<r.length;c++)a[r[c]]=r;r=i[++o]}for(c=1;r!==void 0;){let d;typeof r=="number"&&(c+=r,r=i[++o]);var l=void 0;if(r instanceof Bo?d=r:(d=PE,o--),d==null?void 0:d.j){r=i[++o],l=i;var h=o;typeof r=="function"&&(r=r(),l[h]=r),l=r}for(h=c+1,typeof(r=i[++o])=="number"&&r<0&&(h-=r,r=i[++o]);c<h;c++){let u=a[c];l?n(s,c,d,l,u):t(s,c,d,u)}}return i[e]=s}function y1(e){return Array.isArray(e)?e[0]instanceof Bo?e:[LE,e]:[e,void 0]}function v1(e,t){return e instanceof mt?e.A:Array.isArray(e)?gr(e,t):void 0}function Jf(e,t,n,i){var s=n.g;e[t]=i?(r,o,a)=>s(r,o,a,i):s}function Qf(e,t,n,i,s){var r,o,a=n.g;e[t]=(c,l,h)=>a(c,l,h,o||(o=Tr(Zh,Jf,Qf,i).ca),r||(r=tp(i)),s)}function tp(e){var t=e[hf];if(t!=null)return t;var n=Tr(Zh,Jf,Qf,e);return t=n.wa?(i,s)=>_1(i,s,n):(i,s)=>{t:{h1();try{for(;l1(s)&&s.h!=4;){let u=s.j,f=n[u];if(f==null){let g=n.ia;if(g){let _=g[u];if(_){let p=NE(_);p!=null&&(f=n[u]=p)}}}if(f==null||!f(s,i,u)){var r=s;let g=r.m;if(uh(r),r.ra)var o=void 0;else{let _=r.g.g-g;r.g.g=g,o=o1(r.g,_)}r=void 0;var a=i,c=u,l=o;l&&((r=a[Kn]??(a[Kn]=new of))[c]??(r[c]=[])).push(l)}}let d=zh(i);d&&(d.ka=n.Ea[Mg]);var h=!0;break t}catch(d){throw d instanceof RangeError?new SyntaxError:d}finally{To>0&&To--}h=void 0}return h},e[hf]=t,e[Mg]=DE.bind(e),t}function DE(e,t,n,i){var s=this[Zh],r=this[hf],o=gr(void 0,s.ca),a=zh(e);if(a){var c=!1,l=s.ia;if(l){if(s=(h,d,u)=>{if(u.length!==0)if(l[d])for(let f of u){h=a1(f);try{c=!0,r(o,h)}finally{c1(h)}}else i==null||i(e,d,u)},t==null)Sh(a,s);else if(a!=null){let h=a[t];h&&s(a,t,h)}if(c){let h=0|e[At];if(2&h&&2048&h&&!(n!=null&&n.cb))throw Error();let d=Do(h),u=(f,g)=>{if(cs(e,f,d)!=null){if((n==null?void 0:n.lb)===1)return;throw Error()}g!=null&&(h=He(e,h,f,g,d)),delete a[f]};t==null?P_(o,0|o[At],(f,g)=>{u(f,g)}):u(t,cs(o,t,d))}}}}function NE(e){var t=(e=y1(e))[0].g;if(e=e[1]){let n=tp(e),i=Tr(Zh,Jf,Qf,e).ca;return(s,r,o)=>t(s,r,o,i,n)}return t}function jh(e,t,n){e[t]=n.h}function Jh(e,t,n,i){var s,r,o=n.h;e[t]=(a,c,l)=>o(a,c,l,r||(r=Tr(Kh,jh,Jh,i).ca),s||(s=S1(i)))}function S1(e){var t=e[Sg];if(!t){let n=Tr(Kh,jh,Jh,e);t=(i,s)=>M1(i,s,n),e[Sg]=t}return t}function M1(e,t,n){P_(e,0|e[At],(i,s)=>{if(s!=null){var r=(function(o,a){var c=o[a];if(c)return c;if((c=o.ia)&&(c=c[a])){var l=(c=y1(c))[0].h;if(c=c[1]){let h=S1(c),d=Tr(Kh,jh,Jh,c).ca;c=o.wa?x1(d,h):(u,f,g)=>l(u,f,g,d,h)}else c=l;return o[a]=c}})(n,i);r?r(t,s,i):i<500||Mo(ef,3)}}),(e=zh(e))&&Sh(e,(i,s,r)=>{for(wo(t,t.g.end()),i=0;i<r.length;i++)wo(t,Rf(r[i])||new Uint8Array(0))})}var UE=je(0);function us(e,t,n){if(Array.isArray(t)){var i=0|t[At];if(4&i)return t;for(var s=0,r=0;s<t.length;s++){let o=e(t[s]);o!=null&&(t[r++]=o)}return r<s&&(t.length=r),e=1|i,n&&(e=-1537&e|4),e!==i&&Je(t,e),n&&2&e&&Object.freeze(t),t}}var b1=(e,t)=>{var n=new wE;M1(e.A,n,Tr(Kh,jh,Jh,t)),wo(n,n.g.end()),e=new Uint8Array(n.h);var i=(t=n.j).length,s=0;for(let r=0;r<i;r++){let o=t[r];e.set(o,s),s+=o.length}return n.j=[e],e};function Xe(e,t,n){return new Bo(e,t,n)}function ds(e,t,n){return new Bo(e,t,n)}function rn(e,t,n){He(e,0|e[At],t,n,Do(0|e[At]))}var FE=qh(function(e,t,n,i,s){if(e.h!==2)return!1;if(e=ci(e=Ha(e,gr([void 0,void 0],i),s)),s=Do(i=0|t[At]),2&i)throw Error();var r=cs(t,n,s);if(r instanceof as)2&r.M?((r=r.ea()).push(e),He(t,i,n,r,s)):r.gb(e);else if(Array.isArray(r)){var o=0|r[At];8192&o||Je(r,o|=8192),2&o&&He(t,i,n,r=Q_(r),s),r.push(e)}else He(t,i,n,Da([e]),s);return!0},function(e,t,n,i,s){if(t instanceof as)t.forEach((r,o)=>{Rh(e,n,gr([o,r],i),s)});else if(Array.isArray(t)){for(let r=0;r<t.length;r++){let o=t[r];Array.isArray(o)&&Rh(e,n,gr(o,i),s)}Da(t)}});function E1(e,t,n){(t=Mi(t))!=null&&(Rn(e,n,5),e=e.g,Cf(t),Fa(e,re))}function ep(e,t,n){(t=Lf(t))!=null&&(p1(t),f1(e,n,t))}function A1(e,t,n){(t=Er(t))!=null&&t!=null&&(Rn(e,n,0),Xa(e.g,t))}function T1(e,t,n){(t=t==null||typeof t=="boolean"?t:typeof t=="number"?!!t:void 0)!=null&&(Rn(e,n,0),e.g.g.push(t?1:0))}function w1(e,t,n){(t=pn(t))!=null&&Ya(e,n,S_(t))}function R1(e,t,n,i,s){Rh(e,n,v1(t,i),s)}function np(e,t,n){(t=X_(t))!=null&&Ya(e,n,Hh(t,!0).buffer)}function C1(e,t,n){(t=O_(t))!=null&&t!=null&&(Rn(e,n,0),Oo(e.g,t))}function I1(e,t,n){(t=Er(t))!=null&&(t=parseInt(t,10),Rn(e,n,0),Xa(e.g,t))}function P1(e,t,n){return(e.h===5||e.h===2)&&(t=Xs(t,0|t[At],n),e.h==2?Wa(e,Eh,t):t.push(Eh(e.g)),!0)}function L1(e,t,n){return e.h===0&&(rn(t,n,bh(e.g)),!0)}function D1(e,t,n){return(e.h===0||e.h===2)&&(t=Xs(t,0|t[At],n),e.h==2?Wa(e,hs,t):t.push(hs(e.g)),!0)}function N1(e,t,n){return e.h===2&&(rn(t,n,(e=Xf(e))===vr()?void 0:e),!0)}var bg=Xe(function(e,t,n){if(e.h!==1)return!1;var i=e.g;e=lf(i);var s=lf(i);i=2*(s>>31)+1;var r=s>>>20&2047;return e=4294967296*(1048575&s)+e,rn(t,n,r==2047?e?NaN:i*(1/0):r==0?5e-324*i*e:i*Math.pow(2,r-1075)*(e+4503599627370496)),!0},function(e,t,n){(t=Mi(t))!=null&&(Rn(e,n,1),e=e.g,(n=D_||(D_=new DataView(new ArrayBuffer(8)))).setFloat64(0,+t,!0),re=n.getUint32(0,!0),xe=n.getUint32(4,!0),Fa(e,re),Fa(e,xe))},IE),ze=Xe(function(e,t,n){return e.h===5&&(rn(t,n,Eh(e.g)),!0)},E1,Yh),OE=ds(P1,function(e,t,n){if((t=us(Mi,t,!0))!=null)for(let o=0;o<t.length;o++){var i=e,s=n,r=t[o];r!=null&&(Rn(i,s,5),i=i.g,Cf(r),Fa(i,re))}},Yh),ip=ds(P1,function(e,t,n){if((t=us(Mi,t,!0))!=null&&t.length){Rn(e,n,2),Oo(e.g,4*t.length);for(let i=0;i<t.length;i++)n=e.g,Cf(t[i]),Fa(n,re)}},Yh),U1=Xe(function(e,t,n){return e.h===5&&(rn(t,n,(e=Eh(e.g))===0?void 0:e),!0)},E1,Yh),Ea=Xe(function(e,t,n){return L1(e,t,n)},ep,Xh),we=Xe(function(e,t,n){return L1(e,t,n)},ep,Xh),BE=ds(function(e,t,n){return e.h!==0&&e.h!==2?e=!1:(t=Xs(t,0|t[At],n),e.h==2?Wa(e,bh,t):t.push(bh(e.g)),e=!0),e},function(e,t,n){if((t=us(Lf,t,!1))!=null)for(let i=0;i<t.length;i++)f1(e,n,t[i])},Xh),dh=Xe(function(e,t,n){return e.h!==0?t=!1:(rn(t,n,(e=bh(e.g))===UE?void 0:e),t=!0),t},ep,Xh),Ch=Xe(function(e,t,n){return e.h!==0?e=!1:(rn(t,n,Vf(e.g,tE)),e=!0),e},function(e,t,n){if(t=(function(i){if(i==null)return i;var s=typeof i;if(s==="bigint")return String(rf(64,i));if(No(i)){if(s==="string")return s=Gs(Number(i)),Bi(s)&&s>=0?i=String(s):((s=i.indexOf("."))!==-1&&(i=i.substring(0,s)),i=z_(i)),i;if(s==="number")return G_(i)}})(t),t!=null&&(typeof t=="string"&&gg(t),t!=null))switch(Rn(e,n,0),typeof t){case"number":e=e.g,br(t),os(e,re,xe);break;case"bigint":n=d1(t,Th,SE),os(e.g,n.h,n.g);break;default:n=gg(t),os(e.g,n.h,n.g)}},RE),ne=Xe(function(e,t,n){return e.h===0&&(rn(t,n,hs(e.g)),!0)},A1,Wh),Eg=ds(D1,function(e,t,n){if((t=us(Er,t,!0))!=null)for(let o=0;o<t.length;o++){var i=e,s=n,r=t[o];r!=null&&(Rn(i,s,0),Xa(i.g,r))}},Wh),ko=ds(D1,function(e,t,n){if((t=us(Er,t,!0))!=null&&t.length){n=Yf(e,n);for(let i=0;i<t.length;i++)Xa(e.g,t[i]);$f(e,n)}},Wh),pr=Xe(function(e,t,n){return e.h===0&&(rn(t,n,(e=hs(e.g))===0?void 0:e),!0)},A1,Wh),Wt=Xe(function(e,t,n){return e.h===0&&(rn(t,n,Hf(e.g)),!0)},T1,m1),zs=Xe(function(e,t,n){return e.h===0&&(rn(t,n,(e=Hf(e.g))===!1?void 0:e),!0)},T1,m1),fn=ds(function(e,t,n){return e.h===2&&(e=Wf(e),Xs(t,0|t[At],n).push(e),!0)},function(e,t,n){if((t=us(pn,t,!0))!=null)for(let o=0;o<t.length;o++){var i=e,s=n,r=t[o];r!=null&&Ya(i,s,S_(r))}},Kf),ns=Xe(function(e,t,n){return e.h===2&&(rn(t,n,(e=Wf(e))===""?void 0:e),!0)},w1,Kf),st=Xe(function(e,t,n){return e.h===2&&(rn(t,n,Wf(e)),!0)},w1,Kf),Ee=(function(e,t,n=qf){return new Bo(e,t,n)})(function(e,t,n,i,s){return e.h===2&&(i=gr(void 0,i),Xs(t,0|t[At],n).push(i),Ha(e,i,s),!0)},function(e,t,n,i,s){if(Array.isArray(t)){for(let r=0;r<t.length;r++)R1(e,t[r],n,i,s);1&(e=0|t[At])||Je(t,1|e)}}),ee=qh(function(e,t,n,i,s,r){if(e.h!==2)return!1;var o=0|t[At];return e1(t,o,r,n,Do(o)),Ha(e,t=Gf(t,i,n),s),!0},R1),yo=Xe(function(e,t,n){return e.h===2&&(rn(t,n,Xf(e)),!0)},np,$h),F1=ds(function(e,t,n){return e.h===2&&(e=Xf(e),Xs(t,0|t[At],n).push(e),!0)},function(e,t,n){if((t=us(X_,t,!1))!=null)for(let o=0;o<t.length;o++){var i=e,s=n,r=t[o];r!=null&&Ya(i,s,Hh(r,!0).buffer)}},$h),O1=Xe(function(e,t,n){return e.h===0&&(rn(t,n,Gi(e.g)),!0)},C1,Zf),kE=ds(function(e,t,n){return(e.h===0||e.h===2)&&(t=Xs(t,0|t[At],n),e.h==2?Wa(e,Gi,t):t.push(Gi(e.g)),!0)},function(e,t,n){if((t=us(O_,t,!0))!=null)for(let o=0;o<t.length;o++){var i=e,s=n,r=t[o];r!=null&&(Rn(i,s,0),Oo(i.g,r))}},Zf),zE=Xe(function(e,t,n){return e.h===0&&(rn(t,n,(e=Gi(e.g))===0?void 0:e),!0)},C1,Zf),Tt=Xe(function(e,t,n){return e.h===0&&(rn(t,n,hs(e.g)),!0)},I1,jf),fh=Xe(function(e,t,n){return e.h===0&&(rn(t,n,(e=hs(e.g))===0?void 0:e),!0)},I1,jf),GE=Xe(function(e,t,n){return e.h!==0?e=!1:(rn(t,n,(function(i){return Vf(i,(s,r)=>{var o=-(1&s);return U_(s=(s>>>1|r<<31)^o,r>>>1^o)})})(e.g)),e=!0),e},function(e,t,n){if((t=Lf(t))!=null&&(p1(t),t!=null))switch(Rn(e,n,0),typeof t){case"number":e=e.g,t=(n=t)<0,sf(n=2*Math.abs(n)),n=re;let i=xe;t&&(n==0?i==0?i=n=4294967295:(i--,n=4294967295):n--),os(e,re=n,xe=i);break;case"bigint":e=e.g,t=t<<BigInt(1)^t>>BigInt(63),re=Number(BigInt.asUintN(32,t)),xe=Number(BigInt.asUintN(32,t>>BigInt(32))),os(e,re,xe);break;default:AE(e.g,t)}},CE),uf=class{constructor(t,n){var i=Jn;this.g=t,this.h=n,this.m=le,this.o=Nt,this.defaultValue=void 0,this.j=i.jb!=null?L_:void 0}register(){Uh(this)}};function Wi(e,t){return new uf(e,t)}function Ys(e,t){return(n,i)=>{t:{let r={ma:!0};i&&Object.assign(r,i),n=a1(n,void 0,void 0,r);try{let o=new e,a=o.A;tp(t)(a,n);var s=o;break t}catch(o){throw o instanceof RangeError?new SyntaxError:o}finally{c1(n)}s=void 0}return s}}function sp(e){return t=>b1(t,e)}function $a(e){return function(){return b1(this,e)}}var VE=[0,yo,F1,Wt,st],HE=[0,ns,[0,fh,[0,dh,pr],fh,-1,[0,Tt],fh,-1],Xe(N1,np,$h)],qd,Ag=class extends mt{constructor(e){super(e)}},Tg=[0,ns,Xe(N1,function(e,t,n){if(t!=null){if(t instanceof mt){let i=t.mb;return void(i?(t=i(t),t!=null&&Ya(e,n,Hh(t,!0).buffer)):Mo(ef,3))}if(Array.isArray(t))return void Mo(ef,3)}np(e,t,n)},$h)],WE=[0,1,[0,12,ne,10,Wt],[0,7,[0,ne,-1]]],wg=globalThis.trustedTypes,XE=class{constructor(e){this.g=e}toString(){return this.g+""}};function Rg(e){var t;return qd===void 0&&(qd=(function(){var n=null;if(!wg)return n;try{let i=s=>s;n=wg.createPolicy("goog#html",{createHTML:i,createScript:i,createScriptURL:i})}catch{}return n})()),e=(t=qd)?t.createScriptURL(e):e,new XE(e)}function rh(e,...t){if(t.length===0)return Rg(e[0]);var n=e[0];for(let i=0;i<t.length;i++)n+=encodeURIComponent(t[i])+e[i+1];return Rg(n)}var B1=[0,ne,Tt,Wt,-1,ko,Tt,-1,Wt,-1],k1=[0,Tt,-1,Wt],rp=class extends mt{constructor(e){super(e)}},z1=[0,Wt,st,Wt,Tt,-1,ds(function(e,t,n){return(e.h===0||e.h===2)&&(t=Xs(t,0|t[At],n),e.h==2?Wa(e,xE,t):t.push(hs(e.g)),!0)},function(e,t,n){if((t=us(Er,t,!0))!=null&&t.length){n=Yf(e,n);for(let i=0;i<t.length;i++)Xa(e.g,t[i]);$f(e,n)}},jf),st,-1,[0,Wt,-1],Tt,Wt,-1,k1],G1=[0,3,Wt,-1,2,[0,[2],ne,ee,[0,O1]],[0,Tt,Wt,Tt,Wt,Tt,4,[0,Wt,st,-1,Wt]],[0,[3,4],st,-1,ee,[0,ne],ee,[0,Tt,-1]],[0]],V1=[0,st,-2],Cg=class extends mt{constructor(e){super(e)}},H1=[0],YE=class extends mt{constructor(e){super(e)}},W1=[0,ne,Wt,1,Wt,-4],Jn=class extends mt{constructor(e){super(e,2)}},sn={};sn[336783863]=[0,st,Wt,-1,ne,[0,[1,2,3,4,5,6,7,8,9],ee,H1,ee,z1,ee,V1,ee,W1,ee,B1,ee,[0,st,-2],ee,[0,st,Tt],ee,G1,ee,k1],[0,st],Wt,[0,[1,3],[2,4],ee,[0,ko],-1,ee,[0,fn],-1,Ee,[0,st,-1]],st];var Ig=[0,dh,-1,zs,-3,dh,ko,ns,pr,dh,-1,zs,pr,zs,-2,ns];function Le(e,t){Vh(e,3,t)}function ie(e,t){Vh(e,4,t)}var kn=class extends mt{constructor(e){super(e,500)}v(e){return Nt(this,0,7,e)}},Ia=[-1,{}],Pg=[0,st,1,Ia],Lg=[0,st,fn,Ia];function hi(e,t){Ua(e,1,kn,t)}function Oe(e,t){Vh(e,10,t)}function de(e,t){Vh(e,15,t)}var Qn=class extends mt{constructor(e){super(e,500)}v(e){return Nt(this,0,1001,e)}},X1=[-500,Ee,[-500,ns,-1,fn,-3,[-2,sn,Wt],Ee,Tg,pr,-1,Pg,Lg,Ee,[0,ns,zs],ns,Ig,pr,fn,987,fn],4,Ee,[-500,st,-1,[-1,{}],998,st],Ee,[-500,st,fn,-1,[-2,{},Wt],997,fn,-1],pr,Ee,[-500,st,fn,Ia,998,fn],fn,pr,Pg,Lg,Ee,[0,ns,-1,Ia],fn,-2,Ig,ns,-1,zs,[0,zs,zE],978,Ia,Ee,Tg];Qn.prototype.g=$a(X1);var $E=Ys(Qn,X1),qE=class extends mt{constructor(e){super(e)}},Y1=class extends mt{constructor(e){super(e)}g(){return ls(this,qE,1)}},$1=[0,Ee,[0,ne,ze,st,-1]],Qh=Ys(Y1,$1),KE=class extends mt{constructor(e){super(e)}},ZE=class extends mt{constructor(e){super(e)}},Kd=class extends mt{constructor(e){super(e)}j(){return le(this,KE,2)}g(){return ls(this,ZE,5)}},q1=Ys(class extends mt{constructor(e){super(e)}},[0,fn,ko,ip,[0,Tt,[0,ne,-3],[0,ze,-3],[0,ne,-1,[0,Ee,[0,ne,-2]]],Ee,[0,ze,-1,st,ze]],st,-1,we,Ee,[0,ne,ze],fn,we]),K1=class extends mt{constructor(e){super(e)}},vo=Ys(class extends mt{constructor(e){super(e)}},[0,Ee,[0,ze,-4]]),Z1=class extends mt{constructor(e){super(e)}},qa=Ys(class extends mt{constructor(e){super(e)}},[0,Ee,[0,ze,-4]]),jE=class extends mt{constructor(e){super(e)}},JE=[0,ne,-1,ip,Tt],j1=class extends mt{constructor(e){super(e)}};j1.prototype.g=$a([0,ze,-4,we]);var QE=class extends mt{constructor(e){super(e)}},tA=Ys(class extends mt{constructor(e){super(e)}},[0,Ee,[0,1,ne,st,$1],we]),Dg=class extends mt{constructor(e){super(e)}},eA=class extends mt{constructor(e){super(e)}g(){var e=ke(this,1,void 0,J_);return e??vr()}},nA=class extends mt{constructor(e){super(e)}},op=[1,2],iA=Ys(class extends mt{constructor(e){super(e)}},[0,Ee,[0,op,ee,[0,ip],ee,[0,yo],ne,st],we]),ap=class extends mt{constructor(e){super(e)}},J1=[0,st,ne,ze,fn,-1],Ng=class extends mt{constructor(e){super(e)}},sA=[0,Wt,-1],Ih=class extends mt{constructor(e){super(e)}g(){return Z_(this,rp,2,xr)}},xr=[1,2,3,4,5,6],Ph=class extends mt{constructor(e){super(e)}g(){return ke(this,1,void 0,J_)!=null}j(){return pn(ke(this,2))!=null}},Be=class extends mt{constructor(e){super(e)}},Q1=[0,yo,st,[0,ne,we,-1],[0,Ch,we]],We=[0,Q1,Wt,[0,xr,ee,W1,ee,z1,ee,B1,ee,H1,ee,V1,ee,G1],Tt],rA=sp(We),tu=class extends mt{constructor(e){super(e)}},cp=[0,We,ze,-1,ne],oA=Wi(502141897,tu);sn[502141897]=cp;var aA=Ys(class extends mt{constructor(e){super(e)}},[0,[0,Tt,-1,OE,kE],JE]),tx=class extends mt{constructor(e){super(e)}},ex=class extends mt{constructor(e){super(e)}},df=[0,We,ze,[0,We],Wt],cA=Wi(508968150,ex);sn[508968150]=[0,We,cp,df,ze,[0,[0,Q1]]],sn[508968149]=df;var _o=class extends mt{constructor(e){super(e)}j(){return le(this,ap,2)}g(){Vt(this,2)}},nx=[0,We,J1];sn[478825465]=nx;var lA=class extends mt{constructor(e){super(e)}},ix=class extends mt{constructor(e){super(e)}},lp=class extends mt{constructor(e){super(e)}},hp=class extends mt{constructor(e){super(e)}},sx=class extends mt{constructor(e){super(e)}},Ug=[0,We,[0,We],nx,-1],rx=[0,We,ze,ne],up=[0,We,ze],ox=[0,We,rx,up,ze],hA=Wi(479097054,sx);sn[479097054]=[0,We,ox,Ug],sn[463370452]=Ug,sn[464864288]=rx;var uA=Wi(462713202,hp);sn[462713202]=ox,sn[474472470]=up;var dA=class extends mt{constructor(e){super(e)}},ax=class extends mt{constructor(e){super(e)}},cx=class extends mt{constructor(e){super(e)}},lx=class extends mt{constructor(e){super(e)}},dp=[0,We,ze,-1,ne],ff=[0,We,ze,Wt];lx.prototype.g=$a([0,We,up,[0,We],cp,df,dp,ff]);var hx=class extends mt{constructor(e){super(e)}},fA=Wi(456383383,hx);sn[456383383]=[0,We,J1];var ux=class extends mt{constructor(e){super(e)}},pA=Wi(476348187,ux);sn[476348187]=[0,We,sA];var dx=class extends mt{constructor(e){super(e)}},Fg=class extends mt{constructor(e){super(e)}},fx=[0,Tt,-1],mA=Wi(458105876,class extends mt{constructor(e){super(e)}g(){var e=this.A,t=0|e[At],n=Bn(this,t);return e=(function(i,s,r,o){var a=Fg;!o&&Fo(i)&&(r=0|(s=i.A)[At]);var c=cs(s,2);if(i=!1,c==null){if(o)return ug();c=[]}else if(c.constructor===as){if(!(2&c.M)||o)return c;c=c.ea()}else Array.isArray(c)?i=!!(2&c[At]):c=[];if(o){if(!c.length)return ug();i||(i=!0,ka(c))}else i&&(i=!1,Da(c),c=Q_(c));return!i&&32&r&&Ba(c,32),r=He(s,r,2,o=new as(c,a,iE,void 0)),i||Ws(s,r),o})(this,e,t,n),!n&&Fg&&(e.Fa=!0),e}});sn[458105876]=[0,fx,FE,[!0,we,[0,st,-1,fn]],[0,ko,Wt,Tt],Wt];var fp=class extends mt{constructor(e){super(e)}},px=Wi(458105758,fp);sn[458105758]=[0,We,st,fx];var gA=class extends mt{constructor(e){super(e)}},_A=class extends mt{constructor(e){super(e)}},xA=class extends mt{constructor(e){super(e)}},yA=sp([0,Ee,[0,fh,Ee,[0,U1,-1],zs]]),Zd=class extends mt{constructor(e){super(e)}},Og=[0,U1,-1,zs],vA=class extends mt{constructor(e){super(e)}},mx=class extends mt{constructor(e){super(e)}},pf=[1,2];mx.prototype.g=$a([0,pf,ee,Og,ee,[0,Ee,Og]]);var gx=class extends mt{constructor(e){super(e)}},SA=Wi(443442058,gx);sn[443442058]=[0,We,st,ne,ze,fn,-1,Wt,ze],sn[514774813]=dp;var _x=class extends mt{constructor(e){super(e)}},MA=Wi(516587230,_x);function mf(e,t){return t=t?t.clone():new ap,e.displayNamesLocale!==void 0?Vt(t,1,ss(e.displayNamesLocale)):e.displayNamesLocale===void 0&&Vt(t,1),e.maxResults!==void 0?zi(t,2,e.maxResults):"maxResults"in e&&Vt(t,2),e.scoreThreshold!==void 0?Dt(t,3,e.scoreThreshold):"scoreThreshold"in e&&Vt(t,3),e.categoryAllowlist!==void 0?Mh(t,4,e.categoryAllowlist):"categoryAllowlist"in e&&Vt(t,4),e.categoryDenylist!==void 0?Mh(t,5,e.categoryDenylist):"categoryDenylist"in e&&Vt(t,5),t}function xx(e){var t=Number(e);return Number.isSafeInteger(t)?t:String(e)}function pp(e,t=-1,n=""){return{categories:e.map(i=>({index:ai(i,1)??0??-1,score:Ve(i,2)??0,categoryName:pn(ke(i,3))??""??"",displayName:pn(ke(i,4))??""??""})),headIndex:t,headName:n}}function bA(e){var t={classifications:ls(e,QE,1).map(n=>{var i;return pp(((i=le(n,Y1,4))==null?void 0:i.g())??[],ai(n,2)??0,pn(ke(n,3))??"")})};return(function(n){return n==null?n:typeof n=="bigint"?(nf(n)?n=Number(n):(n=mr(64,n),n=nf(n)?Number(n):String(n)),n):No(n)?typeof n=="number"?kh(n):yh(n):void 0})(ke(e,2,void 0,vh))!=null&&(t.timestampMs=xx(ke(e,2,void 0,vh)??K_)),t}function yx(e){var o,a;var t=fr(e,3,Mi,dr()),n=fr(e,2,Er,dr()),i=fr(e,1,pn,dr()),s=fr(e,9,pn,dr()),r={categories:[],keypoints:[]};for(let c=0;c<t.length;c++)r.categories.push({score:t[c],index:n[c]??-1,categoryName:i[c]??"",displayName:s[c]??""});if((t=(o=le(e,Kd,4))==null?void 0:o.j())&&(r.boundingBox={originX:ai(t,1,Fs)??0,originY:ai(t,2,Fs)??0,width:ai(t,3,Fs)??0,height:ai(t,4,Fs)??0,angle:0}),(a=le(e,Kd,4))==null?void 0:a.g().length)for(let c of le(e,Kd,4).g())r.keypoints.push({x:ke(c,1,Fs,Mi)??0,y:ke(c,2,Fs,Mi)??0,score:ke(c,4,Fs,Mi)??0,label:pn(ke(c,3,Fs))??""});return r}function eu(e){var t=[];for(let n of ls(e,Z1,1))t.push({x:Ve(n,1)??0,y:Ve(n,2)??0,z:Ve(n,3)??0,visibility:Ve(n,4)??0});return t}function Pa(e){var t=[];for(let n of ls(e,K1,1))t.push({x:Ve(n,1)??0,y:Ve(n,2)??0,z:Ve(n,3)??0,visibility:Ve(n,4)??0});return t}function Bg(e){return Array.from(e,t=>t>127?t-256:t)}function kg(e,t){if(e.length!==t.length)throw Error(`Cannot compute cosine similarity between embeddings of different sizes (${e.length} vs. ${t.length}).`);var n=0,i=0,s=0;for(let r=0;r<e.length;r++)n+=e[r]*t[r],i+=e[r]*e[r],s+=t[r]*t[r];if(i<=0||s<=0)throw Error("Cannot compute cosine similarity on embedding with 0 norm.");return n/Math.sqrt(i*s)}sn[516587230]=[0,We,dp,ff,ze],sn[518928384]=ff;var oh,EA=new Uint8Array([0,97,115,109,1,0,0,0,1,5,1,96,0,1,123,3,2,1,0,10,10,1,8,0,65,0,253,15,253,98,11]);async function vx(e){if(e)return!0;if(oh===void 0)try{await WebAssembly.instantiate(EA),oh=!0}catch{oh=!1}return oh}async function ah(e,t,n){return{wasmLoaderPath:`${t}/${e}_${n=`wasm${n?"_module":""}${await vx(n)?"":"_nosimd"}_internal`}.js`,wasmBinaryPath:`${t}/${e}_${n}.wasm`}}var Aa=class{};function zg(e){return Vt(new gf,1,rs(e))}Aa.forVisionTasks=function(e,t=!1){return ah("vision",e??rh``,t)},Aa.forTextTasks=function(e,t=!1){return ah("text",e??rh``,t)},Aa.forGenAiTasks=function(e,t=!1){return ah("genai",e??rh``,t)},Aa.forAudioTasks=function(e,t=!1){return ah("audio",e??rh``,t)},Aa.isSimdSupported=function(e=!1){return vx(e)};var gf=class extends mt{constructor(e){super(e)}},AA=class extends mt{constructor(e){super(e)}},Gg=[0,Tt,2,Ch,-2,we,Ee,[0,Tt,we]],TA=class extends mt{constructor(e){super(e)}},wA=class extends mt{constructor(e){super(e)}};function _f(e,t){return Vt(e,1,rs(t))}function xf(e,t){return Vt(e,2,rs(t))}var yf=class extends mt{constructor(e){super(e)}},Lh=[3,4,5,6,7],RA=class extends mt{constructor(e){super(e)}},Sx=class extends mt{constructor(e){super(e)}};Sx.prototype.g=$a([0,[0,Tt,st,-3,Tt],[0,Lh,Tt,-1,ee,[0,Tt,st,Ch],ee,Gg,ee,[0,1,Gg],ee,[0,Tt],ee,[0,Tt,st,Ch]]]);var CA=class{constructor(){this.g=typeof AbortController<"u"}async send(e,t,n){var i=this.g?new AbortController:void 0,s=i&&e.la>0?setTimeout(()=>{i.abort()},e.la):void 0;try{let r=await fetch(e.url,{method:e.bb,headers:{...e.ab},...e.body&&{body:e.body},...e.withCredentials&&{credentials:"include"},signal:e.la&&i?i.signal:null});r.status===200?t==null||t(await r.text()):n==null||n(r.status)}catch(r){(r==null?void 0:r.name)==="AbortError"?n==null||n(408):n==null||n(400)}finally{clearTimeout(s)}}},IA=class extends mt{constructor(e){super(e,37)}},Vg=[-4,{},WE,Tt,HE],Hg=[0,st,Tt,1,st,-1,Tt,1,Tt,1,we],Wg=[0,Tt,st,-2],Xg=[0,st,Tt],Yg=[0,st,Tt],$g=[0,Wt,-3],qg=[0,Tt,st,-1,we,ne,-1,st,-5,Ee,[0,st,-4],-1,Wt,[0,Wt,-3],Tt],PA=class extends mt{constructor(e){super(e,19)}},LA=sp([-19,{},[0,Tt,1,[0,st,-6,we,ne,st,-1,we],1,[0,st,1,st,-5],st,-1,[0,Tt,st,-8],[0,st,-3],[0,st,Tt,st,-2],[0,st,-1,Tt,st,-1,Tt,st,-1,[0,Ee,[0,st,-1],Wt,st,-5],[0,Tt,Wt,ne,-2]],we,[0,st,-3,we,ne,st,-1],[0,Tt,st,-1],[0,st,-9],[0,st,-6,Tt,st,1,st,Wt,Tt,-1,Wt,st,-2,Tt,st,Tt,st,ne,-1],1,[0,Tt],1,[0,st,-4],1,Hg,[0,[1,2,3,4,5,6],ee,Hg,ee,Xg,ee,Yg,ee,[0,Tt],ee,qg,ee,Wg],Xg,Yg,qg,[0,[0,Tt,st,-1,we,ne,-1,st,-4,Ee,[0,st,-4],-1,1,$g],[0,Tt,st,-1,we,ne,-1,st,-4,$g]],Wg,[0,st,[0,ne,-3,Tt],Tt,-2,[0,ne,-1],Wt],4,[0,st,Tt,st,-1,we,Tt,st,-1,Tt,ne,-1]],Tt,Ee,[-37,{},Ea,st,Ee,[0,st,-1],yo,1,yo,[0,fn,-1,Eg,BE,-1],st,[0,ne,st,-1],Wt,ne,we,st,-1,GE,VE,Ea,yo,Tt,Eg,we,-1,[0,Tt,-1],st,Wt,st,ko,st,-1,bg,1,bg,Vg,Wt,[0,Tt,[0,ze,ne,-2],[0,ze]],[0,Tt,we]],Ea,F1,st,-1,Ea,Tt,-1,[0,Wt,-1,Tt,Wt],[0,we,-1,st],[0,Ea,Wt,we],we,1,O1,1,Vg]),DA=class{constructor(e){this.h=[],this.m=new CA,this.j=e??"",this.g=setInterval(()=>{this.flush()},6e4)}close(){this.g!==void 0&&(clearInterval(this.g),this.g=void 0),this.flush()}flush(e,t){if(this.error)t==null||t("net-send-failed");else if(this.h.length===0)e==null||e();else{var n=this.h;this.h=[],n=(function(i){var s=new PA;return af(s=Vt(s,2,rs(1786)),3,i)})(n),n=LA(n),this.m.send({url:"https://odml.pa.googleapis.com/v1/log",bb:"POST",la:1e4,body:n,hb:2,ab:{"Content-Type":"application/x-protobuf","x-goog-api-key":this.j},withCredentials:!1},()=>{e==null||e()},i=>{this.error=Error(`Logging failed with HTTP error: ${i}`),this.h=[],this.g!==void 0&&(clearInterval(this.g),this.g=void 0),t==null||t("net-send-failed",i)})}}},Dh=class{constructor(){this.aa=this.U=this.X=this.R=this.V=this.T=this.P=0}};function vf(e,t){var n=new Sx;n=Nt(n,0,1,e.B),n=Nt(n,0,2,t),t=Vt(t=new IA,6,Fh(n=n.g(),!1)),(e=e.l).error||e.h.push(t)}function Kg(e,t){var n={P:t.P-e.j.P,T:t.T-e.j.T,V:t.V-e.j.V,R:t.R-e.j.R,X:t.X-e.j.X,U:t.U,aa:t.aa},i=xf(_f(new yf,e.C),1);n=Mx(e,n),vf(e,i=ki(i,4,Lh,n)),e.j=t}function Mx(e,t){var n=new AA;return e=hh(e=Yd(e=Vt(n,1,rs(e.D)),7,t.R),5,t.U),e=hh(e,6,t.aa),t.V>0&&hh(e,4,t.X/t.V),t.P!==0&&(n=Yd(n=zg(3),2,t.P),Ua(e,8,gf,n)),t.T!==0&&(t=Yd(n=zg(4),2,t.T),Ua(e,8,gf,t)),e}var NA=class{constructor(e,t,n){this.u=performance.now(),this.m=performance.now(),this.h=new Map,this.o=0,this.g=new Dh,this.j=new Dh,this.l=new DA(n),this.C=(function(i){switch(i){case"AudioClassifier":return 4;case"AudioEmbedder":return 5;case"TextClassifier":return 6;case"TextEmbedder":return 7;case"GestureRecognizer":return 8;case"HandDetector":return 9;case"HandLandmarker":return 10;case"ImageClassifier":return 11;case"ImageEmbedder":return 12;case"ImageSegmenter":return 13;case"ObjectDetector":return 14;case"FaceDetector":return 15;case"FaceLandmarker":return 16;case"InteractiveSegmenter":case"InteractiveSegmenterLegacy":return 18;case"HolisticLandmarker":return 20;case"LlmInference":return 21;case"LanguageDetector":return 22;case"PoseLandmarker":return 23;default:return 0}})(e),this.D=(function(i){switch(i){case"IMAGE":return 11;case"VIDEO":return 12;case"LIVE_STREAM":return 13;case"AUDIO_CLIPS":return 14;case"AUDIO_STREAM":return 15;default:return 10}})(t),e=new RA,typeof window>"u"?t=0:(t=navigator.userAgent,t=/Android/i.test(t)?1:/iPhone|iPad|iPod/i.test(t)?2:/Windows/i.test(t)?5:/Macintosh/i.test(t)?4:/Linux/i.test(t)?3:0),e=Vt(e,1,rs(t)),e=Vt(e,2,ss("")),e=Vt(e,3,ss("")),e=Vt(e,4,ss("1.0.1")),e=Vt(e,5,ss("")),this.B=Vt(e,6,rs(4))}ya(){var e=new wA;e=hh(e=Vt(e,1,rs(this.D)),3,performance.now()-this.u),vf(this,e=ki(xf(_f(new yf,this.C),0),3,Lh,e)),this.m=performance.now()}za(e){var t=this.h.get(e);if(t!==void 0&&(this.h.delete(e),e=performance.now()-t,++this.g.V,this.g.X+=e,this.g.U=Math.max(this.g.U,e),this.o=Math.max(this.o,e),performance.now()>this.m+3e4)){for(let[n,i]of this.h.entries())e=n,i<t&&(this.g.R++,this.h.delete(e));t={...this.g,aa:performance.now()-this.m},this.g.U=0,this.m=performance.now(),Kg(this,t)}}xa(){var e={...this.g,R:this.g.R+this.h.size,U:this.o,aa:performance.now()-this.u};Kg(this,e);var t=new TA;t=Nt(t,0,2,e=Mx(this,e)),vf(this,t=ki(e=xf(_f(new yf,this.C),2),5,Lh,t))}close(){var e=this.l;typeof e.close=="function"?e.close():e.flush()}};function mp(){var e=navigator;return typeof OffscreenCanvas<"u"&&(!(function(t=navigator){return(t=t.userAgent).includes("Safari")&&!t.includes("Chrome")})(e)||!!((e=e.userAgent.match(/Version\/([\d]+).*Safari/))&&e.length>=1&&Number(e[1])>=17))}async function Zg(e){if(typeof importScripts!="function"){let t=document.createElement("script");return t.src=e.toString(),t.crossOrigin="anonymous",new Promise((n,i)=>{t.addEventListener("load",()=>{n()},!1),t.addEventListener("error",s=>{i(s)},!1),document.body.appendChild(t)})}try{importScripts(e.toString())}catch(t){if(!(t instanceof TypeError))throw t;{let n=self.import;n?await n(e.toString()):await import(e.toString())}}}function gp(e){return e.videoWidth!==void 0?[e.videoWidth,e.videoHeight]:e.naturalWidth!==void 0?[e.naturalWidth,e.naturalHeight]:e.displayWidth!==void 0?[e.displayWidth,e.displayHeight]:[e.width,e.height]}function Pt(e,t,n){e.m||console.error("No wasm multistream support detected: ensure dependency inclusion of :gl_graph_runner_internal_multi_input target"),n(t=e.i.stringToNewUTF8(t)),e.i._free(t)}function bx(e,t,n){if(!e.i.canvas)throw Error("No OpenGL canvas configured.");if(n?e.i._bindTextureToStream(n):e.i._bindTextureToCanvas(),!(n=e.i.canvas.getContext("webgl2")||e.i.canvas.getContext("webgl")))throw Error("Failed to obtain WebGL context from the provided canvas. `getContext()` should only be invoked with `webgl` or `webgl2`.");e.i.gpuOriginForWebTexturesIsBottomLeft&&n.pixelStorei(n.UNPACK_FLIP_Y_WEBGL,!0),n.texImage2D(n.TEXTURE_2D,0,n.RGBA,n.RGBA,n.UNSIGNED_BYTE,t),e.i.gpuOriginForWebTexturesIsBottomLeft&&n.pixelStorei(n.UNPACK_FLIP_Y_WEBGL,!1);var[i,s]=gp(t);return!e.j||i===e.i.canvas.width&&s===e.i.canvas.height||(e.i.canvas.width=i,e.i.canvas.height=s),[i,s]}function jg(e,t,n){e.m||console.error("No wasm multistream support detected: ensure dependency inclusion of :gl_graph_runner_internal_multi_input target");var i=new Uint32Array(t.length);for(let s=0;s<t.length;s++)i[s]=e.i.stringToNewUTF8(t[s]);t=e.i._malloc(4*i.length),e.i.HEAPU32.set(i,t>>2),n(t);for(let s of i)e.i._free(s);e.i._free(t)}function Ui(e,t,n){e.i.simpleListeners=e.i.simpleListeners||{},e.i.simpleListeners[t]=n}function Os(e,t,n){var i=[];e.i.simpleListeners=e.i.simpleListeners||{},e.i.simpleListeners[t]=(s,r,o)=>{r?(n(i,o),i=[]):i.push(s)}}var Ex=class{constructor(e,t){this.j=!0,this.i=e,this.g=null,this.h=0,this.m=typeof this.i._addIntToInputStream=="function",t!==void 0?this.i.canvas=t:mp()?this.i.canvas=new OffscreenCanvas(1,1):(console.warn("OffscreenCanvas not supported and GraphRunner constructor glCanvas parameter is undefined. Creating backup canvas."),this.i.canvas=document.createElement("canvas"))}async initializeGraph(e){var t=await(await fetch(e)).arrayBuffer();e=!(e.endsWith(".pbtxt")||e.endsWith(".textproto")),this.setGraph(new Uint8Array(t),e)}setGraphFromString(e){this.setGraph(new TextEncoder().encode(e),!1)}setGraph(e,t){var n=e.length,i=this.i._malloc(n);this.i.HEAPU8.set(e,i),t?this.i._changeBinaryGraph(n,i):this.i._changeTextGraph(n,i),this.i._free(i)}configureAudio(e,t,n,i,s){this.i._configureAudio||console.warn('Attempting to use configureAudio without support for input audio. Is build dep ":gl_graph_runner_audio" missing?'),Pt(this,i||"input_audio",r=>{Pt(this,s=s||"audio_header",o=>{this.i._configureAudio(r,o,e,t??0,n)})})}setAutoResizeCanvas(e){this.j=e}setAutoRenderToScreen(e){this.i._setAutoRenderToScreen(e)}setGpuBufferVerticalFlip(e){this.i.gpuOriginForWebTexturesIsBottomLeft=e}ja(e){Ui(this,"__graph_config__",t=>{e(t)}),Pt(this,"__graph_config__",t=>{this.i._getGraphConfig(t,void 0)}),delete this.i.simpleListeners.__graph_config__}attachErrorListener(e){this.i.errorListener=e}attachEmptyPacketListener(e,t){this.i.emptyPacketListeners=this.i.emptyPacketListeners||{},this.i.emptyPacketListeners[e]=t}addAudioToStream(e,t,n){this.addAudioToStreamWithShape(e,0,0,t,n)}addAudioToStreamWithShape(e,t,n,i,s){var r=4*e.length;this.h!==r&&(this.g&&this.i._free(this.g),this.g=this.i._malloc(r),this.h=r),this.i.HEAPF32.set(e,this.g/4),Pt(this,i,o=>{this.i._addAudioToInputStream(this.g,t,n,o,s)})}addGpuBufferToStream(e,t,n){Pt(this,t,i=>{var[s,r]=bx(this,e,i);this.i._addBoundTextureToStream(i,s,r,n)})}addBoolToStream(e,t,n){Pt(this,t,i=>{this.i._addBoolToInputStream(e,i,n)})}addDoubleToStream(e,t,n){Pt(this,t,i=>{this.i._addDoubleToInputStream(e,i,n)})}addFloatToStream(e,t,n){Pt(this,t,i=>{this.i._addFloatToInputStream(e,i,n)})}addIntToStream(e,t,n){Pt(this,t,i=>{this.i._addIntToInputStream(e,i,n)})}addUintToStream(e,t,n){Pt(this,t,i=>{this.i._addUintToInputStream(e,i,n)})}addStringToStream(e,t,n){Pt(this,t,i=>{Pt(this,e,s=>{this.i._addStringToInputStream(s,i,n)})})}addStringRecordToStream(e,t,n){Pt(this,t,i=>{jg(this,Object.keys(e),s=>{jg(this,Object.values(e),r=>{this.i._addFlatHashMapToInputStream(s,r,Object.keys(e).length,i,n)})})})}addProtoToStream(e,t,n,i){Pt(this,n,s=>{Pt(this,t,r=>{var o=this.i._malloc(e.length);this.i.HEAPU8.set(e,o),this.i._addProtoToInputStream(o,e.length,r,s,i),this.i._free(o)})})}addEmptyPacketToStream(e,t){Pt(this,e,n=>{this.i._addEmptyPacketToInputStream(n,t)})}addBoolVectorToStream(e,t,n){Pt(this,t,i=>{var s=this.i._allocateBoolVector(e.length);if(!s)throw Error("Unable to allocate new bool vector on heap.");for(let r of e)this.i._addBoolVectorEntry(s,r);this.i._addBoolVectorToInputStream(s,i,n)})}addDoubleVectorToStream(e,t,n){Pt(this,t,i=>{var s=this.i._allocateDoubleVector(e.length);if(!s)throw Error("Unable to allocate new double vector on heap.");for(let r of e)this.i._addDoubleVectorEntry(s,r);this.i._addDoubleVectorToInputStream(s,i,n)})}addFloatVectorToStream(e,t,n){Pt(this,t,i=>{var s=this.i._allocateFloatVector(e.length);if(!s)throw Error("Unable to allocate new float vector on heap.");for(let r of e)this.i._addFloatVectorEntry(s,r);this.i._addFloatVectorToInputStream(s,i,n)})}addIntVectorToStream(e,t,n){Pt(this,t,i=>{var s=this.i._allocateIntVector(e.length);if(!s)throw Error("Unable to allocate new int vector on heap.");for(let r of e)this.i._addIntVectorEntry(s,r);this.i._addIntVectorToInputStream(s,i,n)})}addUintVectorToStream(e,t,n){Pt(this,t,i=>{var s=this.i._allocateUintVector(e.length);if(!s)throw Error("Unable to allocate new unsigned int vector on heap.");for(let r of e)this.i._addUintVectorEntry(s,r);this.i._addUintVectorToInputStream(s,i,n)})}addStringVectorToStream(e,t,n){Pt(this,t,i=>{var s=this.i._allocateStringVector(e.length);if(!s)throw Error("Unable to allocate new string vector on heap.");for(let r of e)Pt(this,r,o=>{this.i._addStringVectorEntry(s,o)});this.i._addStringVectorToInputStream(s,i,n)})}addBoolToInputSidePacket(e,t){Pt(this,t,n=>{this.i._addBoolToInputSidePacket(e,n)})}addDoubleToInputSidePacket(e,t){Pt(this,t,n=>{this.i._addDoubleToInputSidePacket(e,n)})}addFloatToInputSidePacket(e,t){Pt(this,t,n=>{this.i._addFloatToInputSidePacket(e,n)})}addIntToInputSidePacket(e,t){Pt(this,t,n=>{this.i._addIntToInputSidePacket(e,n)})}addUintToInputSidePacket(e,t){Pt(this,t,n=>{this.i._addUintToInputSidePacket(e,n)})}addStringToInputSidePacket(e,t){Pt(this,t,n=>{Pt(this,e,i=>{this.i._addStringToInputSidePacket(i,n)})})}addProtoToInputSidePacket(e,t,n){Pt(this,n,i=>{Pt(this,t,s=>{var r=this.i._malloc(e.length);this.i.HEAPU8.set(e,r),this.i._addProtoToInputSidePacket(r,e.length,s,i),this.i._free(r)})})}addBoolVectorToInputSidePacket(e,t){Pt(this,t,n=>{var i=this.i._allocateBoolVector(e.length);if(!i)throw Error("Unable to allocate new bool vector on heap.");for(let s of e)this.i._addBoolVectorEntry(i,s);this.i._addBoolVectorToInputSidePacket(i,n)})}addDoubleVectorToInputSidePacket(e,t){Pt(this,t,n=>{var i=this.i._allocateDoubleVector(e.length);if(!i)throw Error("Unable to allocate new double vector on heap.");for(let s of e)this.i._addDoubleVectorEntry(i,s);this.i._addDoubleVectorToInputSidePacket(i,n)})}addFloatVectorToInputSidePacket(e,t){Pt(this,t,n=>{var i=this.i._allocateFloatVector(e.length);if(!i)throw Error("Unable to allocate new float vector on heap.");for(let s of e)this.i._addFloatVectorEntry(i,s);this.i._addFloatVectorToInputSidePacket(i,n)})}addIntVectorToInputSidePacket(e,t){Pt(this,t,n=>{var i=this.i._allocateIntVector(e.length);if(!i)throw Error("Unable to allocate new int vector on heap.");for(let s of e)this.i._addIntVectorEntry(i,s);this.i._addIntVectorToInputSidePacket(i,n)})}addUintVectorToInputSidePacket(e,t){Pt(this,t,n=>{var i=this.i._allocateUintVector(e.length);if(!i)throw Error("Unable to allocate new unsigned int vector on heap.");for(let s of e)this.i._addUintVectorEntry(i,s);this.i._addUintVectorToInputSidePacket(i,n)})}addStringVectorToInputSidePacket(e,t){Pt(this,t,n=>{var i=this.i._allocateStringVector(e.length);if(!i)throw Error("Unable to allocate new string vector on heap.");for(let s of e)Pt(this,s,r=>{this.i._addStringVectorEntry(i,r)});this.i._addStringVectorToInputSidePacket(i,n)})}attachBoolListener(e,t){Ui(this,e,t),Pt(this,e,n=>{this.i._attachBoolListener(n)})}attachBoolVectorListener(e,t){Os(this,e,t),Pt(this,e,n=>{this.i._attachBoolVectorListener(n)})}attachIntListener(e,t){Ui(this,e,t),Pt(this,e,n=>{this.i._attachIntListener(n)})}attachIntVectorListener(e,t){Os(this,e,t),Pt(this,e,n=>{this.i._attachIntVectorListener(n)})}attachUintListener(e,t){Ui(this,e,t),Pt(this,e,n=>{this.i._attachUintListener(n)})}attachUintVectorListener(e,t){Os(this,e,t),Pt(this,e,n=>{this.i._attachUintVectorListener(n)})}attachDoubleListener(e,t){Ui(this,e,t),Pt(this,e,n=>{this.i._attachDoubleListener(n)})}attachDoubleVectorListener(e,t){Os(this,e,t),Pt(this,e,n=>{this.i._attachDoubleVectorListener(n)})}attachFloatListener(e,t){Ui(this,e,t),Pt(this,e,n=>{this.i._attachFloatListener(n)})}attachFloatVectorListener(e,t){Os(this,e,t),Pt(this,e,n=>{this.i._attachFloatVectorListener(n)})}attachStringListener(e,t){Ui(this,e,t),Pt(this,e,n=>{this.i._attachStringListener(n)})}attachStringVectorListener(e,t){Os(this,e,t),Pt(this,e,n=>{this.i._attachStringVectorListener(n)})}attachProtoListener(e,t,n){Ui(this,e,t),Pt(this,e,i=>{this.i._attachProtoListener(i,n||!1)})}attachProtoVectorListener(e,t,n){Os(this,e,t),Pt(this,e,i=>{this.i._attachProtoVectorListener(i,n||!1)})}attachAudioListener(e,t,n){this.i._attachAudioListener||console.warn('Attempting to use attachAudioListener without support for output audio. Is build dep ":gl_graph_runner_audio_out" missing?'),Ui(this,e,(i,s)=>{i=new Float32Array(i.buffer,i.byteOffset,i.length/4),t(i,s)}),Pt(this,e,i=>{this.i._attachAudioListener(i,n||!1)})}finishProcessing(){this.i._waitUntilIdle()}closeGraph(){this.i._closeGraph(),this.i.simpleListeners=void 0,this.i.emptyPacketListeners=void 0}};function Ax(e){return class extends e{get pa(){return this.i}Sa(){if(typeof this.pa._mediapipeLoggerGetEncodedApiKey=="function"){let t=this.pa._mediapipeLoggerGetEncodedApiKey();return this.pa._decodeBase64(t)}}}}function Tx(e){return class extends e{Za(){this.i._registerModelResourcesGraphService()}}}var UA=Ax(Tx(Ex)),FA=class extends UA{};async function OA(e,t,n,i){return e=await(async(s,r,o,a,c)=>{if(r&&await Zg(r),!self.ModuleFactory||o&&(await Zg(o),!self.ModuleFactory))throw Error("ModuleFactory not set.");return self.Module&&c&&((r=self.Module).locateFile=c.locateFile,c.mainScriptUrlOrBlob&&(r.mainScriptUrlOrBlob=c.mainScriptUrlOrBlob)),c=await self.ModuleFactory(self.Module||c),self.ModuleFactory=self.Module=void 0,new s(c,a)})(e,n.wasmLoaderPath,n.assetLoaderPath,t,{locateFile:s=>s.endsWith(".wasm")?n.wasmBinaryPath.toString():n.assetBinaryPath&&s.endsWith(".data")?n.assetBinaryPath.toString():s}),(function(s,r){r=r.runningMode??"";var o=s.g.Sa();s.m=new NA(s.C(),r,o)})(e,i),await e.v(i),e}async function ph(e,t,n,i){return OA(e,t,n,i)}function jd(e,t){var n=le(e.baseOptions,Ph,1)||new Ph;typeof t=="string"?(Vt(n,2,ss(t)),Vt(n,1)):t instanceof Uint8Array&&(Vt(n,1,Fh(t,!1)),Vt(n,2)),Nt(e.baseOptions,0,1,n)}function Jg(e){try{let t=e.K.length;if(t===1)throw Error(e.K[0].message);if(t>1)throw Error("Encountered multiple errors: "+e.K.map(n=>n.message).join(", "))}finally{e.K=[]}}function vt(e,t){e.I=Math.max(e.I,t)}function nu(e,t){e.D=new kn,Zn(e.D,2,"PassThroughCalculator"),Le(e.D,"free_memory"),ie(e.D,"free_memory_unused_out"),Oe(t,"free_memory"),hi(t,e.D)}function Ro(e,t){Le(e.D,t),ie(e.D,t+"_unused_out")}function iu(e){e.g.addBoolToStream(!0,"free_memory",e.I)}var Nh=class{constructor(e){this.g=e,this.K=[],this.I=0,this.g.setAutoRenderToScreen(!1)}j(e,t=!0){var n,i,s,r,o,a;if(t){let c=e.baseOptions||{};if((n=e.baseOptions)!=null&&n.modelAssetBuffer&&((i=e.baseOptions)!=null&&i.modelAssetPath))throw Error("Cannot set both baseOptions.modelAssetPath and baseOptions.modelAssetBuffer");if(!((s=le(this.baseOptions,Ph,1))!=null&&s.g()||(r=le(this.baseOptions,Ph,1))!=null&&r.j()||(o=e.baseOptions)!=null&&o.modelAssetBuffer||(a=e.baseOptions)!=null&&a.modelAssetPath))throw Error("Either baseOptions.modelAssetPath or baseOptions.modelAssetBuffer must be set");if((function(l,h){var d=le(l.baseOptions,Ih,3);if(!d){var u=d=new Ih,f=new Cg;ki(u,4,xr,f)}"delegate"in h&&(h.delegate==="GPU"?(h=d,u=new rp,ki(h,2,xr,u)):(h=d,u=new Cg,ki(h,4,xr,u))),Nt(l.baseOptions,0,3,d)})(this,c),c.modelAssetPath)return fetch(c.modelAssetPath.toString()).then(l=>{if(l.ok)return l.arrayBuffer();throw Error(`Failed to fetch model: ${c.modelAssetPath} (${l.status})`)}).then(l=>{try{this.g.i.FS_unlink("/model.dat")}catch{}this.g.i.FS_createDataFile("/","model.dat",new Uint8Array(l),!0,!1,!1),jd(this,"/model.dat"),this.o(),this.L()});if(c.modelAssetBuffer instanceof Uint8Array)jd(this,c.modelAssetBuffer);else if(c.modelAssetBuffer)return(async function(l){for(var h=[],d=0;;){let{done:u,value:f}=await l.read();if(u)break;h.push(f),d+=f.length}if(h.length===0)return new Uint8Array(0);if(h.length===1)return h[0];l=new Uint8Array(d),d=0;for(let u of h)l.set(u,d),d+=u.length;return l})(c.modelAssetBuffer).then(l=>{jd(this,l),this.o(),this.L()})}return this.o(),this.L(),Promise.resolve()}L(){}ja(){var e;if(this.g.ja(t=>{e=$E(t)}),!e)throw Error("Failed to retrieve CalculatorGraphConfig");return e}setGraph(e,t){var n;this.g.attachErrorListener((i,s)=>{this.K.push(Error(s))}),this.g.Za(),this.g.setGraph(e,t),(n=this.m)==null||n.ya(),this.D=void 0,Jg(this)}finishProcessing(e){this.g.finishProcessing(),Jg(this),this.m&&e!==void 0&&this.m.za(e)}close(){var e,t;this.D=void 0,(e=this.m)==null||e.xa(),(t=this.m)==null||t.close(),this.g.closeGraph()}};function wn(e,t){if(!e)throw Error(`Unable to obtain required WebGL resource: ${t}`);return e}Nh.prototype.close=Nh.prototype.close;var Sf=class{constructor(t,n,i,s){this.g=t,this.h=n,this.m=i,this.j=s}bind(){this.g.bindVertexArray(this.h)}close(){this.g.deleteVertexArray(this.h),this.g.deleteBuffer(this.m),this.g.deleteBuffer(this.j)}};function Qg(e,t,n){var i=e.g;if(n=wn(i.createShader(n),"Failed to create WebGL shader"),i.shaderSource(n,t),i.compileShader(n),!i.getShaderParameter(n,i.COMPILE_STATUS))throw Error(`Could not compile WebGL shader: ${i.getShaderInfoLog(n)}`);return i.attachShader(e.h,n),n}function t_(e,t){var n=e.g,i=wn(n.createVertexArray(),"Failed to create vertex array");n.bindVertexArray(i);var s=wn(n.createBuffer(),"Failed to create buffer");n.bindBuffer(n.ARRAY_BUFFER,s),n.enableVertexAttribArray(e.F),n.vertexAttribPointer(e.F,2,n.FLOAT,!1,0,0),n.bufferData(n.ARRAY_BUFFER,new Float32Array([-1,-1,-1,1,1,1,1,-1]),n.STATIC_DRAW);var r=wn(n.createBuffer(),"Failed to create buffer");return n.bindBuffer(n.ARRAY_BUFFER,r),n.enableVertexAttribArray(e.K),n.vertexAttribPointer(e.K,2,n.FLOAT,!1,0,0),n.bufferData(n.ARRAY_BUFFER,new Float32Array(t?[0,1,0,0,1,0,1,1]:[0,0,0,1,1,1,1,0]),n.STATIC_DRAW),n.bindBuffer(n.ARRAY_BUFFER,null),n.bindVertexArray(null),new Sf(n,i,s,r)}function _p(e,t){if(e.g){if(t!==e.g)throw Error("Cannot change GL context once initialized")}else e.g=t}function Ka(e,t,n,i){return _p(e,t),e.h||(e.m(),e.I()),n?(e.l||(e.l=t_(e,!0)),n=e.l):(e.D||(e.D=t_(e,!1)),n=e.D),t.useProgram(e.h),n.bind(),e.j(),e=i(),n.g.bindVertexArray(null),e}function Vs(e,t,n){return _p(e,t),e=wn(t.createTexture(),"Failed to create texture"),t.bindTexture(t.TEXTURE_2D,e),t.texParameteri(t.TEXTURE_2D,t.TEXTURE_WRAP_S,t.CLAMP_TO_EDGE),t.texParameteri(t.TEXTURE_2D,t.TEXTURE_WRAP_T,t.CLAMP_TO_EDGE),t.texParameteri(t.TEXTURE_2D,t.TEXTURE_MIN_FILTER,n??t.LINEAR),t.texParameteri(t.TEXTURE_2D,t.TEXTURE_MAG_FILTER,n??t.LINEAR),t.bindTexture(t.TEXTURE_2D,null),e}function su(e,t,n){_p(e,t),e.C||(e.C=wn(t.createFramebuffer(),"Failed to create framebuffe.")),t.bindFramebuffer(t.FRAMEBUFFER,e.C),t.framebufferTexture2D(t.FRAMEBUFFER,t.COLOR_ATTACHMENT0,t.TEXTURE_2D,n,0)}function xp(e){var t;(t=e.g)==null||t.bindFramebuffer(e.g.FRAMEBUFFER,null)}var wr=class{B(){return`
  precision mediump float;
  varying vec2 vTex;
  uniform sampler2D inputTexture;
  void main() {
    gl_FragColor = texture2D(inputTexture, vTex);
  }
 `}m(){var e=this.g;if(this.h=wn(e.createProgram(),"Failed to create WebGL program"),this.da=Qg(this,`
  attribute vec2 aVertex;
  attribute vec2 aTex;
  varying vec2 vTex;
  void main(void) {
    gl_Position = vec4(aVertex, 0.0, 1.0);
    vTex = aTex;
  }`,e.VERTEX_SHADER),this.Z=Qg(this,this.B(),e.FRAGMENT_SHADER),e.linkProgram(this.h),!e.getProgramParameter(this.h,e.LINK_STATUS))throw Error(`Error during program linking: ${e.getProgramInfoLog(this.h)}`);this.F=e.getAttribLocation(this.h,"aVertex"),this.K=e.getAttribLocation(this.h,"aTex")}I(){}j(){}close(){if(this.h){let e=this.g;e.deleteProgram(this.h),e.deleteShader(this.da),e.deleteShader(this.Z)}this.C&&this.g.deleteFramebuffer(this.C),this.D&&this.D.close(),this.l&&this.l.close()}},BA=class extends wr{B(){return`
  precision mediump float;
  uniform sampler2D backgroundTexture;
  uniform sampler2D maskTexture;
  uniform sampler2D colorMappingTexture;
  varying vec2 vTex;
  void main() {
    vec4 backgroundColor = texture2D(backgroundTexture, vTex);
    float category = texture2D(maskTexture, vTex).r;
    vec4 categoryColor = texture2D(colorMappingTexture, vec2(category, 0.0));
    gl_FragColor = mix(backgroundColor, categoryColor, categoryColor.a);
  }
 `}I(){var e=this.g;e.activeTexture(e.TEXTURE1),this.u=Vs(this,e,e.LINEAR),e.activeTexture(e.TEXTURE2),this.o=Vs(this,e,e.NEAREST)}m(){super.m();var e=this.g;this.O=wn(e.getUniformLocation(this.h,"backgroundTexture"),"Uniform location"),this.Y=wn(e.getUniformLocation(this.h,"colorMappingTexture"),"Uniform location"),this.L=wn(e.getUniformLocation(this.h,"maskTexture"),"Uniform location")}j(){super.j();var e=this.g;e.uniform1i(this.L,0),e.uniform1i(this.O,1),e.uniform1i(this.Y,2)}close(){this.u&&this.g.deleteTexture(this.u),this.o&&this.g.deleteTexture(this.o),super.close()}},kA=class extends wr{B(){return`
  precision mediump float;
  uniform sampler2D maskTexture;
  uniform sampler2D defaultTexture;
  uniform sampler2D overlayTexture;
  varying vec2 vTex;
  void main() {
    float confidence = texture2D(maskTexture, vTex).r;
    vec4 defaultColor = texture2D(defaultTexture, vTex);
    vec4 overlayColor = texture2D(overlayTexture, vTex);
    // Apply the alpha from the overlay and merge in the default color
    overlayColor = mix(defaultColor, overlayColor, overlayColor.a);
    gl_FragColor = mix(defaultColor, overlayColor, confidence);
  }
 `}I(){var e=this.g;e.activeTexture(e.TEXTURE1),this.o=Vs(this,e),e.activeTexture(e.TEXTURE2),this.u=Vs(this,e)}m(){super.m();var e=this.g;this.L=wn(e.getUniformLocation(this.h,"defaultTexture"),"Uniform location"),this.O=wn(e.getUniformLocation(this.h,"overlayTexture"),"Uniform location"),this.J=wn(e.getUniformLocation(this.h,"maskTexture"),"Uniform location")}j(){super.j();var e=this.g;e.uniform1i(this.J,0),e.uniform1i(this.L,1),e.uniform1i(this.O,2)}close(){this.o&&this.g.deleteTexture(this.o),this.u&&this.g.deleteTexture(this.u),super.close()}};function is(e,t){switch(t){case 0:return e.g.find(n=>n instanceof Uint8Array);case 1:return e.g.find(n=>n instanceof Float32Array);case 2:return e.g.find(n=>typeof WebGLTexture<"u"&&n instanceof WebGLTexture);default:throw Error(`Type is not supported: ${t}`)}}function Mf(e){var t=is(e,1);if(!t){if(t=is(e,0))t=new Float32Array(t).map(i=>i/255);else{t=new Float32Array(e.width*e.height);let i=Co(e);var n=yp(e);if(su(n,i,wx(e)),"iPad Simulator;iPhone Simulator;iPod Simulator;iPad;iPhone;iPod".split(";").includes(navigator.platform)||navigator.userAgent.includes("Mac")&&"document"in self&&"ontouchend"in self.document){n=new Float32Array(e.width*e.height*4),i.readPixels(0,0,e.width,e.height,i.RGBA,i.FLOAT,n);for(let s=0,r=0;s<t.length;++s,r+=4)t[s]=n[r]}else i.readPixels(0,0,e.width,e.height,i.RED,i.FLOAT,t)}e.g.push(t)}return t}function wx(e){var t=is(e,2);if(!t){let n=Co(e);t=Cx(e);let i=Mf(e),s=Rx(e);n.texImage2D(n.TEXTURE_2D,0,s,e.width,e.height,0,n.RED,n.FLOAT,i),bf(e)}return t}function Co(e){if(!e.canvas)throw Error("Conversion to different image formats require that a canvas is passed when initializing the image.");return e.h||(e.h=wn(e.canvas.getContext("webgl2"),"You cannot use a canvas that is already bound to a different type of rendering context.")),e.h}function Rx(e){if(e=Co(e),!ch)if(e.getExtension("EXT_color_buffer_float")&&e.getExtension("OES_texture_float_linear")&&e.getExtension("EXT_float_blend"))ch=e.R32F;else{if(!e.getExtension("EXT_color_buffer_half_float"))throw Error("GPU does not fully support 4-channel float32 or float16 formats");ch=e.R16F}return ch}function yp(e){return e.j||(e.j=new wr),e.j}function Cx(e){var t=Co(e);t.viewport(0,0,e.width,e.height),t.activeTexture(t.TEXTURE0);var n=is(e,2);return n||(n=Vs(yp(e),t,e.m?t.LINEAR:t.NEAREST),e.g.push(n),e.o=!0),t.bindTexture(t.TEXTURE_2D,n),n}function bf(e){e.h.bindTexture(e.h.TEXTURE_2D,null)}var ch,Ze=class{constructor(e,t,n,i,s,r,o){this.g=e,this.m=t,this.o=n,this.canvas=i,this.j=s,this.width=r,this.height=o,this.o&&--e_===0&&console.error("You seem to be creating MPMask instances without invoking .close(). This leaks resources.")}Ua(){return!!is(this,0)}ua(){return!!is(this,1)}W(){return!!is(this,2)}ta(){return(t=is(e=this,0))||(t=Mf(e),t=new Uint8Array(t.map(n=>Math.round(255*n))),e.g.push(t)),t;var e,t}sa(){return Mf(this)}S(){return wx(this)}clone(){var e=[];for(let t of this.g){let n;if(t instanceof Uint8Array)n=new Uint8Array(t);else if(t instanceof Float32Array)n=new Float32Array(t);else{if(!(t instanceof WebGLTexture))throw Error(`Type is not supported: ${t}`);{let i=Co(this),s=yp(this);i.activeTexture(i.TEXTURE1),n=Vs(s,i,this.m?i.LINEAR:i.NEAREST),i.bindTexture(i.TEXTURE_2D,n);let r=Rx(this);i.texImage2D(i.TEXTURE_2D,0,r,this.width,this.height,0,i.RED,i.FLOAT,null),i.bindTexture(i.TEXTURE_2D,null),su(s,i,n),Ka(s,i,!1,()=>{Cx(this),i.clearColor(0,0,0,0),i.clear(i.COLOR_BUFFER_BIT),i.drawArrays(i.TRIANGLE_FAN,0,4),bf(this)}),xp(s),bf(this)}}e.push(n)}return new Ze(e,this.m,this.W(),this.canvas,this.j,this.width,this.height)}close(){this.o&&Co(this).deleteTexture(is(this,2)),e_=-1}};Ze.prototype.close=Ze.prototype.close,Ze.prototype.clone=Ze.prototype.clone,Ze.prototype.getAsWebGLTexture=Ze.prototype.S,Ze.prototype.getAsFloat32Array=Ze.prototype.sa,Ze.prototype.getAsUint8Array=Ze.prototype.ta,Ze.prototype.hasWebGLTexture=Ze.prototype.W,Ze.prototype.hasFloat32Array=Ze.prototype.ua,Ze.prototype.hasUint8Array=Ze.prototype.Ua;var e_=250,zA={color:"white",lineWidth:4,radius:6};function Jd(e){return{...zA,fillColor:(e=e||{}).color,...e}}function es(e,t){return e instanceof Function?e(t):e}function n_(e,t,n){return Math.max(Math.min(t,n),Math.min(Math.max(t,n),e))}function Ta(e){if(!e.j)throw Error("CPU rendering requested but CanvasRenderingContext2D not provided.");return e.j}function Oa(e){if(!e.o)throw Error("GPU rendering requested but WebGL2RenderingContext not provided.");return e.o}function i_(e,t,n){if(t.W())n(t.S());else{let i=t.ua()?t.sa():t.ta();e.m=e.m??new wr;let s=Oa(e);n((e=new Ze([i],t.m,!1,s.canvas,e.m,t.width,t.height)).S()),e.close()}}function s_(e,t,n,i){var s=(function(a){return a.g||(a.g=new BA),a.g})(e),r=Oa(e),o=Array.isArray(n)?new ImageData(new Uint8ClampedArray(n),1,1):n;Ka(s,r,!0,()=>{(function(c,l,h,d){var u=c.g;if(u.activeTexture(u.TEXTURE0),u.bindTexture(u.TEXTURE_2D,l),u.activeTexture(u.TEXTURE1),u.bindTexture(u.TEXTURE_2D,c.u),u.texImage2D(u.TEXTURE_2D,0,u.RGBA,u.RGBA,u.UNSIGNED_BYTE,h),c.J&&(function(f,g){if(f!==g)return!1;f=f.entries(),g=g.entries();for(let[_,p]of f){f=_;let m=p,M=g.next();if(M.done)return!1;let[A,v]=M.value;if(f!==A||m[0]!==v[0]||m[1]!==v[1]||m[2]!==v[2]||m[3]!==v[3])return!1}return!!g.next().done})(c.J,d))u.activeTexture(u.TEXTURE2),u.bindTexture(u.TEXTURE_2D,c.o);else{c.J=d;let f=Array(1024).fill(0);d.forEach((g,_)=>{if(g.length!==4)throw Error(`Color at index ${_} is not a four-channel value.`);f[4*_]=g[0],f[4*_+1]=g[1],f[4*_+2]=g[2],f[4*_+3]=g[3]}),u.activeTexture(u.TEXTURE2),u.bindTexture(u.TEXTURE_2D,c.o),u.texImage2D(u.TEXTURE_2D,0,u.RGBA,256,1,0,u.RGBA,u.UNSIGNED_BYTE,new Uint8Array(f))}})(s,t,o,i),r.clearColor(0,0,0,0),r.clear(r.COLOR_BUFFER_BIT),r.drawArrays(r.TRIANGLE_FAN,0,4);var a=s.g;a.activeTexture(a.TEXTURE0),a.bindTexture(a.TEXTURE_2D,null),a.activeTexture(a.TEXTURE1),a.bindTexture(a.TEXTURE_2D,null),a.activeTexture(a.TEXTURE2),a.bindTexture(a.TEXTURE_2D,null)})}function r_(e,t,n,i){var s=Oa(e),r=(function(c){return c.h||(c.h=new kA),c.h})(e),o=Array.isArray(n)?new ImageData(new Uint8ClampedArray(n),1,1):n,a=Array.isArray(i)?new ImageData(new Uint8ClampedArray(i),1,1):i;Ka(r,s,!0,()=>{var c=r.g;c.activeTexture(c.TEXTURE0),c.bindTexture(c.TEXTURE_2D,t),c.activeTexture(c.TEXTURE1),c.bindTexture(c.TEXTURE_2D,r.o),c.texImage2D(c.TEXTURE_2D,0,c.RGBA,c.RGBA,c.UNSIGNED_BYTE,o),c.activeTexture(c.TEXTURE2),c.bindTexture(c.TEXTURE_2D,r.u),c.texImage2D(c.TEXTURE_2D,0,c.RGBA,c.RGBA,c.UNSIGNED_BYTE,a),s.clearColor(0,0,0,0),s.clear(s.COLOR_BUFFER_BIT),s.drawArrays(s.TRIANGLE_FAN,0,4),s.bindTexture(s.TEXTURE_2D,null),(c=r.g).activeTexture(c.TEXTURE0),c.bindTexture(c.TEXTURE_2D,null),c.activeTexture(c.TEXTURE1),c.bindTexture(c.TEXTURE_2D,null),c.activeTexture(c.TEXTURE2),c.bindTexture(c.TEXTURE_2D,null)})}var Dn=class{constructor(e,t){typeof CanvasRenderingContext2D<"u"&&e instanceof CanvasRenderingContext2D||e instanceof OffscreenCanvasRenderingContext2D?(this.j=e,this.o=t):this.o=e}Ma(e,t){if(e){var n=Ta(this);t=Jd(t),n.save();var i=n.canvas,s=0;for(let r of e)n.fillStyle=es(t.fillColor,{index:s,from:r}),n.strokeStyle=es(t.color,{index:s,from:r}),n.lineWidth=es(t.lineWidth,{index:s,from:r}),(e=new Path2D).arc(r.x*i.width,r.y*i.height,es(t.radius,{index:s,from:r}),0,2*Math.PI),n.fill(e),n.stroke(e),++s;n.restore()}}La(e,t,n){if(e&&t){var i=Ta(this);n=Jd(n),i.save();var s=i.canvas,r=0;for(let o of t){i.beginPath(),t=e[o.start];let a=e[o.end];t&&a&&(i.strokeStyle=es(n.color,{index:r,from:t,to:a}),i.lineWidth=es(n.lineWidth,{index:r,from:t,to:a}),i.moveTo(t.x*s.width,t.y*s.height),i.lineTo(a.x*s.width,a.y*s.height)),++r,i.stroke()}i.restore()}}Ia(e,t){var n=Ta(this);t=Jd(t),n.save(),n.beginPath(),n.lineWidth=es(t.lineWidth,{}),n.strokeStyle=es(t.color,{}),n.fillStyle=es(t.fillColor,{}),n.moveTo(e.originX,e.originY),n.lineTo(e.originX+e.width,e.originY),n.lineTo(e.originX+e.width,e.originY+e.height),n.lineTo(e.originX,e.originY+e.height),n.lineTo(e.originX,e.originY),n.stroke(),n.fill(),n.restore()}Ja(e,t,n=[0,0,0,255]){this.j?(function(i,s,r,o){var a=Oa(i);i_(i,s,c=>{s_(i,c,r,o),(c=Ta(i)).drawImage(a.canvas,0,0,c.canvas.width,c.canvas.height)})})(this,e,n,t):s_(this,e.S(),n,t)}Ka(e,t,n){this.j?(function(i,s,r,o){var a=Oa(i);i_(i,s,c=>{r_(i,c,r,o),(c=Ta(i)).drawImage(a.canvas,0,0,c.canvas.width,c.canvas.height)})})(this,e,t,n):r_(this,e.S(),t,n)}close(){var e,t,n;(e=this.g)==null||e.close(),this.g=void 0,(t=this.h)==null||t.close(),this.h=void 0,(n=this.m)==null||n.close(),this.m=void 0}};function Fi(e,t){switch(t){case 0:return e.g.find(n=>n instanceof ImageData);case 1:return e.g.find(n=>typeof ImageBitmap<"u"&&n instanceof ImageBitmap);case 2:return e.g.find(n=>typeof WebGLTexture<"u"&&n instanceof WebGLTexture);default:throw Error(`Type is not supported: ${t}`)}}function Ix(e){var t=Fi(e,0);if(!t){t=Io(e);let n=ru(e),i=new Uint8Array(e.width*e.height*4);su(n,t,mh(e)),t.readPixels(0,0,e.width,e.height,t.RGBA,t.UNSIGNED_BYTE,i),xp(n),t=new ImageData(new Uint8ClampedArray(i.buffer),e.width,e.height),e.g.push(t)}return t}function mh(e){var t=Fi(e,2);if(!t){let n=Io(e);t=gh(e);let i=Fi(e,1)||Ix(e);n.texImage2D(n.TEXTURE_2D,0,n.RGBA,n.RGBA,n.UNSIGNED_BYTE,i),Ra(e)}return t}function Io(e){if(!e.canvas)throw Error("Conversion to different image formats require that a canvas is passed when initializing the image.");return e.h||(e.h=wn(e.canvas.getContext("webgl2"),"You cannot use a canvas that is already bound to a different type of rendering context.")),e.h}function ru(e){return e.j||(e.j=new wr),e.j}function gh(e){var t=Io(e);t.viewport(0,0,e.width,e.height),t.activeTexture(t.TEXTURE0);var n=Fi(e,2);return n||(n=Vs(ru(e),t),e.g.push(n),e.m=!0),t.bindTexture(t.TEXTURE_2D,n),n}function Ra(e){e.h.bindTexture(e.h.TEXTURE_2D,null)}function o_(e){var t=Io(e);return Ka(ru(e),t,!0,()=>(function(n,i){var s=n.canvas;if(s.width===n.width&&s.height===n.height)return i();var r=s.width,o=s.height;return s.width=n.width,s.height=n.height,n=i(),s.width=r,s.height=o,n})(e,()=>{if(t.bindFramebuffer(t.FRAMEBUFFER,null),t.clearColor(0,0,0,0),t.clear(t.COLOR_BUFFER_BIT),t.drawArrays(t.TRIANGLE_FAN,0,4),!(e.canvas instanceof OffscreenCanvas))throw Error("Conversion to ImageBitmap requires that the MediaPipe Tasks is initialized with an OffscreenCanvas");return e.canvas.transferToImageBitmap()}))}Dn.prototype.close=Dn.prototype.close,Dn.prototype.drawConfidenceMask=Dn.prototype.Ka,Dn.prototype.drawCategoryMask=Dn.prototype.Ja,Dn.prototype.drawBoundingBox=Dn.prototype.Ia,Dn.prototype.drawConnectors=Dn.prototype.La,Dn.prototype.drawLandmarks=Dn.prototype.Ma,Dn.lerp=function(e,t,n,i,s){return n_(i*(1-(e-t)/(n-t))+s*(1-(n-e)/(n-t)),i,s)},Dn.clamp=n_;var dn=class{constructor(e,t,n,i,s,r,o){this.g=e,this.o=t,this.m=n,this.canvas=i,this.j=s,this.width=r,this.height=o,(this.o||this.m)&&--a_===0&&console.error("You seem to be creating MPImage instances without invoking .close(). This leaks resources.")}Ta(){return!!Fi(this,0)}va(){return!!Fi(this,1)}W(){return!!Fi(this,2)}Qa(){return Ix(this)}Pa(){var e=Fi(this,1);return e||(mh(this),gh(this),e=o_(this),Ra(this),this.g.push(e),this.o=!0),e}S(){return mh(this)}clone(){var e=[];for(let t of this.g){let n;if(t instanceof ImageData)n=new ImageData(t.data,this.width,this.height);else if(t instanceof WebGLTexture){let i=Io(this),s=ru(this);i.activeTexture(i.TEXTURE1),n=Vs(s,i),i.bindTexture(i.TEXTURE_2D,n),i.texImage2D(i.TEXTURE_2D,0,i.RGBA,this.width,this.height,0,i.RGBA,i.UNSIGNED_BYTE,null),i.bindTexture(i.TEXTURE_2D,null),su(s,i,n),Ka(s,i,!1,()=>{gh(this),i.clearColor(0,0,0,0),i.clear(i.COLOR_BUFFER_BIT),i.drawArrays(i.TRIANGLE_FAN,0,4),Ra(this)}),xp(s),Ra(this)}else{if(!(t instanceof ImageBitmap))throw Error(`Type is not supported: ${t}`);mh(this),gh(this),n=o_(this),Ra(this)}e.push(n)}return new dn(e,this.va(),this.W(),this.canvas,this.j,this.width,this.height)}close(){this.o&&Fi(this,1).close(),this.m&&Io(this).deleteTexture(Fi(this,2)),a_=-1}};dn.prototype.close=dn.prototype.close,dn.prototype.clone=dn.prototype.clone,dn.prototype.getAsWebGLTexture=dn.prototype.S,dn.prototype.getAsImageBitmap=dn.prototype.Pa,dn.prototype.getAsImageData=dn.prototype.Qa,dn.prototype.hasWebGLTexture=dn.prototype.W,dn.prototype.hasImageBitmap=dn.prototype.va,dn.prototype.hasImageData=dn.prototype.Ta;var a_=250;function bi(...e){return e.map(([t,n])=>({start:t,end:n}))}var c_,GA=Tx((c_=Ax(Ex),class extends c_{get oa(){return this.i}Da(e,t,n){Pt(this,t,i=>{var[s,r]=bx(this,e,i);this.oa._addBoundTextureAsImageToStream(i,s,r,n)})}ga(e,t){Ui(this,e,t),Pt(this,e,n=>{this.oa._attachImageListener(n)})}ha(e,t){Os(this,e,t),Pt(this,e,n=>{this.oa._attachImageVectorListener(n)})}})),Ei=class extends GA{};async function oe(e,t,n){return ph(e,n.canvas??(mp()?void 0:document.createElement("canvas")),t,n)}function Px(e,t,n,i){var o;if(e.m&&i!==void 0)if((o=le(e.baseOptions,Ih,3))!=null&&o.g()){var s=e.m;++s.g.T,s.h.set(i,performance.now())}else++(s=e.m).g.P,s.h.set(i,performance.now());if(e.qa){if(s=new j1,n==null?void 0:n.regionOfInterest){if(!e.Ca)throw Error("This task doesn't support region-of-interest.");var r=n.regionOfInterest;if(r.left>=r.right||r.top>=r.bottom)throw Error("Expected RectF with left < right and top < bottom.");if(r.left<0||r.top<0||r.right>1||r.bottom>1)throw Error("Expected RectF values to be in [0,1].");Dt(s,1,(r.left+r.right)/2),Dt(s,2,(r.top+r.bottom)/2),Dt(s,4,r.right-r.left),Dt(s,3,r.bottom-r.top)}else Dt(s,1,.5),Dt(s,2,.5),Dt(s,4,1),Dt(s,3,1);if(n!=null&&n.rotationDegrees){if((n==null?void 0:n.rotationDegrees)%90!=0)throw Error("Expected rotation to be a multiple of 90\xB0.");if(Dt(s,5,-Math.PI*n.rotationDegrees/180),(n==null?void 0:n.rotationDegrees)%180!=0){let[a,c]=gp(t);n=Ve(s,3)*c/a,r=Ve(s,4)*a/c,Dt(s,4,n),Dt(s,3,r)}}e.g.addProtoToStream(s.g(),"mediapipe.NormalizedRect",e.qa,i)}e.g.Da(t,e.Ba,i??performance.now()),e.finishProcessing(i)}function Ai(e,t,n){if(e.J)throw Error("Task is not initialized with image mode. 'runningMode' must be set to 'IMAGE'.");Px(e,t,n,e.I+1)}function Xi(e,t,n,i){if(!e.J)throw Error("Task is not initialized with video mode. 'runningMode' must be set to 'VIDEO'.");Px(e,t,n,i)}function Po(e,t,n,i){var s=t.data,r=t.width,o=r*(t=t.height);if((s instanceof Uint8Array||s instanceof Float32Array)&&s.length!==o)throw Error("Unsupported channel count: "+s.length/o);return e=new Ze([s],n,!1,e.g.i.canvas,e.da,r,t),i?e.clone():e}var jn=class extends Nh{constructor(e,t,n,i){super(e),this.g=e,this.Ba=t,this.qa=n,this.Ca=i,this.da=new wr,this.J=!1}j(e,t=!0){if("runningMode"in e){var n=this.J=!!e.runningMode&&e.runningMode!=="IMAGE";Vt(this.baseOptions,2,n==null?n:xh(n))}if(e.canvas!==void 0&&this.g.i.canvas!==e.canvas)throw Error("You must create a new task to reset the canvas.");return super.j(e,t)}close(){this.da.close(),super.close()}};jn.prototype.close=jn.prototype.close;var si=class extends jn{constructor(e,t){super(new Ei(e,t),"image_in","norm_rect_in",!1),this.l={detections:[]},Nt(e=this.h=new tu,0,1,t=new Be),Dt(this.h,2,.5),Dt(this.h,3,.3)}C(){return"FaceDetector"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){return"minDetectionConfidence"in e&&Dt(this.h,2,e.minDetectionConfidence??.5),"minSuppressionThreshold"in e&&Dt(this.h,3,e.minSuppressionThreshold??.3),this.j(e)}G(e,t){return this.l={detections:[]},Ai(this,e,t),this.l}H(e,t,n){return this.l={detections:[]},Xi(this,e,n,t),this.l}o(){var e=new Qn;Oe(e,"image_in"),Oe(e,"norm_rect_in"),de(e,"detections");var t=new Jn;Hi(t,oA,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.face_detector.FaceDetectorGraph"),Le(n,"IMAGE:image_in"),Le(n,"NORM_RECT:norm_rect_in"),ie(n,"DETECTIONS:detections"),n.v(t),hi(e,n),this.g.attachProtoVectorListener("detections",(i,s)=>{for(let r of i)i=q1(r),this.l.detections.push(yx(i));vt(this,s)}),this.g.attachEmptyPacketListener("detections",i=>{vt(this,i)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};si.prototype.detectForVideo=si.prototype.H,si.prototype.detect=si.prototype.G,si.prototype.setOptions=si.prototype.v,si.createFromModelPath=async function(e,t){return oe(si,e,{baseOptions:{modelAssetPath:t}})},si.createFromModelBuffer=function(e,t){return oe(si,e,{baseOptions:{modelAssetBuffer:t}})},si.createFromOptions=function(e,t){return oe(si,e,t)};var vp=bi([61,146],[146,91],[91,181],[181,84],[84,17],[17,314],[314,405],[405,321],[321,375],[375,291],[61,185],[185,40],[40,39],[39,37],[37,0],[0,267],[267,269],[269,270],[270,409],[409,291],[78,95],[95,88],[88,178],[178,87],[87,14],[14,317],[317,402],[402,318],[318,324],[324,308],[78,191],[191,80],[80,81],[81,82],[82,13],[13,312],[312,311],[311,310],[310,415],[415,308]),Sp=bi([263,249],[249,390],[390,373],[373,374],[374,380],[380,381],[381,382],[382,362],[263,466],[466,388],[388,387],[387,386],[386,385],[385,384],[384,398],[398,362]),Mp=bi([276,283],[283,282],[282,295],[295,285],[300,293],[293,334],[334,296],[296,336]),Lx=bi([474,475],[475,476],[476,477],[477,474]),bp=bi([33,7],[7,163],[163,144],[144,145],[145,153],[153,154],[154,155],[155,133],[33,246],[246,161],[161,160],[160,159],[159,158],[158,157],[157,173],[173,133]),Ep=bi([46,53],[53,52],[52,65],[65,55],[70,63],[63,105],[105,66],[66,107]),Dx=bi([469,470],[470,471],[471,472],[472,469]),Ap=bi([10,338],[338,297],[297,332],[332,284],[284,251],[251,389],[389,356],[356,454],[454,323],[323,361],[361,288],[288,397],[397,365],[365,379],[379,378],[378,400],[400,377],[377,152],[152,148],[148,176],[176,149],[149,150],[150,136],[136,172],[172,58],[58,132],[132,93],[93,234],[234,127],[127,162],[162,21],[21,54],[54,103],[103,67],[67,109],[109,10]),Nx=[...vp,...Sp,...Mp,...bp,...Ep,...Ap],Ux=bi([127,34],[34,139],[139,127],[11,0],[0,37],[37,11],[232,231],[231,120],[120,232],[72,37],[37,39],[39,72],[128,121],[121,47],[47,128],[232,121],[121,128],[128,232],[104,69],[69,67],[67,104],[175,171],[171,148],[148,175],[118,50],[50,101],[101,118],[73,39],[39,40],[40,73],[9,151],[151,108],[108,9],[48,115],[115,131],[131,48],[194,204],[204,211],[211,194],[74,40],[40,185],[185,74],[80,42],[42,183],[183,80],[40,92],[92,186],[186,40],[230,229],[229,118],[118,230],[202,212],[212,214],[214,202],[83,18],[18,17],[17,83],[76,61],[61,146],[146,76],[160,29],[29,30],[30,160],[56,157],[157,173],[173,56],[106,204],[204,194],[194,106],[135,214],[214,192],[192,135],[203,165],[165,98],[98,203],[21,71],[71,68],[68,21],[51,45],[45,4],[4,51],[144,24],[24,23],[23,144],[77,146],[146,91],[91,77],[205,50],[50,187],[187,205],[201,200],[200,18],[18,201],[91,106],[106,182],[182,91],[90,91],[91,181],[181,90],[85,84],[84,17],[17,85],[206,203],[203,36],[36,206],[148,171],[171,140],[140,148],[92,40],[40,39],[39,92],[193,189],[189,244],[244,193],[159,158],[158,28],[28,159],[247,246],[246,161],[161,247],[236,3],[3,196],[196,236],[54,68],[68,104],[104,54],[193,168],[168,8],[8,193],[117,228],[228,31],[31,117],[189,193],[193,55],[55,189],[98,97],[97,99],[99,98],[126,47],[47,100],[100,126],[166,79],[79,218],[218,166],[155,154],[154,26],[26,155],[209,49],[49,131],[131,209],[135,136],[136,150],[150,135],[47,126],[126,217],[217,47],[223,52],[52,53],[53,223],[45,51],[51,134],[134,45],[211,170],[170,140],[140,211],[67,69],[69,108],[108,67],[43,106],[106,91],[91,43],[230,119],[119,120],[120,230],[226,130],[130,247],[247,226],[63,53],[53,52],[52,63],[238,20],[20,242],[242,238],[46,70],[70,156],[156,46],[78,62],[62,96],[96,78],[46,53],[53,63],[63,46],[143,34],[34,227],[227,143],[123,117],[117,111],[111,123],[44,125],[125,19],[19,44],[236,134],[134,51],[51,236],[216,206],[206,205],[205,216],[154,153],[153,22],[22,154],[39,37],[37,167],[167,39],[200,201],[201,208],[208,200],[36,142],[142,100],[100,36],[57,212],[212,202],[202,57],[20,60],[60,99],[99,20],[28,158],[158,157],[157,28],[35,226],[226,113],[113,35],[160,159],[159,27],[27,160],[204,202],[202,210],[210,204],[113,225],[225,46],[46,113],[43,202],[202,204],[204,43],[62,76],[76,77],[77,62],[137,123],[123,116],[116,137],[41,38],[38,72],[72,41],[203,129],[129,142],[142,203],[64,98],[98,240],[240,64],[49,102],[102,64],[64,49],[41,73],[73,74],[74,41],[212,216],[216,207],[207,212],[42,74],[74,184],[184,42],[169,170],[170,211],[211,169],[170,149],[149,176],[176,170],[105,66],[66,69],[69,105],[122,6],[6,168],[168,122],[123,147],[147,187],[187,123],[96,77],[77,90],[90,96],[65,55],[55,107],[107,65],[89,90],[90,180],[180,89],[101,100],[100,120],[120,101],[63,105],[105,104],[104,63],[93,137],[137,227],[227,93],[15,86],[86,85],[85,15],[129,102],[102,49],[49,129],[14,87],[87,86],[86,14],[55,8],[8,9],[9,55],[100,47],[47,121],[121,100],[145,23],[23,22],[22,145],[88,89],[89,179],[179,88],[6,122],[122,196],[196,6],[88,95],[95,96],[96,88],[138,172],[172,136],[136,138],[215,58],[58,172],[172,215],[115,48],[48,219],[219,115],[42,80],[80,81],[81,42],[195,3],[3,51],[51,195],[43,146],[146,61],[61,43],[171,175],[175,199],[199,171],[81,82],[82,38],[38,81],[53,46],[46,225],[225,53],[144,163],[163,110],[110,144],[52,65],[65,66],[66,52],[229,228],[228,117],[117,229],[34,127],[127,234],[234,34],[107,108],[108,69],[69,107],[109,108],[108,151],[151,109],[48,64],[64,235],[235,48],[62,78],[78,191],[191,62],[129,209],[209,126],[126,129],[111,35],[35,143],[143,111],[117,123],[123,50],[50,117],[222,65],[65,52],[52,222],[19,125],[125,141],[141,19],[221,55],[55,65],[65,221],[3,195],[195,197],[197,3],[25,7],[7,33],[33,25],[220,237],[237,44],[44,220],[70,71],[71,139],[139,70],[122,193],[193,245],[245,122],[247,130],[130,33],[33,247],[71,21],[21,162],[162,71],[170,169],[169,150],[150,170],[188,174],[174,196],[196,188],[216,186],[186,92],[92,216],[2,97],[97,167],[167,2],[141,125],[125,241],[241,141],[164,167],[167,37],[37,164],[72,38],[38,12],[12,72],[38,82],[82,13],[13,38],[63,68],[68,71],[71,63],[226,35],[35,111],[111,226],[101,50],[50,205],[205,101],[206,92],[92,165],[165,206],[209,198],[198,217],[217,209],[165,167],[167,97],[97,165],[220,115],[115,218],[218,220],[133,112],[112,243],[243,133],[239,238],[238,241],[241,239],[214,135],[135,169],[169,214],[190,173],[173,133],[133,190],[171,208],[208,32],[32,171],[125,44],[44,237],[237,125],[86,87],[87,178],[178,86],[85,86],[86,179],[179,85],[84,85],[85,180],[180,84],[83,84],[84,181],[181,83],[201,83],[83,182],[182,201],[137,93],[93,132],[132,137],[76,62],[62,183],[183,76],[61,76],[76,184],[184,61],[57,61],[61,185],[185,57],[212,57],[57,186],[186,212],[214,207],[207,187],[187,214],[34,143],[143,156],[156,34],[79,239],[239,237],[237,79],[123,137],[137,177],[177,123],[44,1],[1,4],[4,44],[201,194],[194,32],[32,201],[64,102],[102,129],[129,64],[213,215],[215,138],[138,213],[59,166],[166,219],[219,59],[242,99],[99,97],[97,242],[2,94],[94,141],[141,2],[75,59],[59,235],[235,75],[24,110],[110,228],[228,24],[25,130],[130,226],[226,25],[23,24],[24,229],[229,23],[22,23],[23,230],[230,22],[26,22],[22,231],[231,26],[112,26],[26,232],[232,112],[189,190],[190,243],[243,189],[221,56],[56,190],[190,221],[28,56],[56,221],[221,28],[27,28],[28,222],[222,27],[29,27],[27,223],[223,29],[30,29],[29,224],[224,30],[247,30],[30,225],[225,247],[238,79],[79,20],[20,238],[166,59],[59,75],[75,166],[60,75],[75,240],[240,60],[147,177],[177,215],[215,147],[20,79],[79,166],[166,20],[187,147],[147,213],[213,187],[112,233],[233,244],[244,112],[233,128],[128,245],[245,233],[128,114],[114,188],[188,128],[114,217],[217,174],[174,114],[131,115],[115,220],[220,131],[217,198],[198,236],[236,217],[198,131],[131,134],[134,198],[177,132],[132,58],[58,177],[143,35],[35,124],[124,143],[110,163],[163,7],[7,110],[228,110],[110,25],[25,228],[356,389],[389,368],[368,356],[11,302],[302,267],[267,11],[452,350],[350,349],[349,452],[302,303],[303,269],[269,302],[357,343],[343,277],[277,357],[452,453],[453,357],[357,452],[333,332],[332,297],[297,333],[175,152],[152,377],[377,175],[347,348],[348,330],[330,347],[303,304],[304,270],[270,303],[9,336],[336,337],[337,9],[278,279],[279,360],[360,278],[418,262],[262,431],[431,418],[304,408],[408,409],[409,304],[310,415],[415,407],[407,310],[270,409],[409,410],[410,270],[450,348],[348,347],[347,450],[422,430],[430,434],[434,422],[313,314],[314,17],[17,313],[306,307],[307,375],[375,306],[387,388],[388,260],[260,387],[286,414],[414,398],[398,286],[335,406],[406,418],[418,335],[364,367],[367,416],[416,364],[423,358],[358,327],[327,423],[251,284],[284,298],[298,251],[281,5],[5,4],[4,281],[373,374],[374,253],[253,373],[307,320],[320,321],[321,307],[425,427],[427,411],[411,425],[421,313],[313,18],[18,421],[321,405],[405,406],[406,321],[320,404],[404,405],[405,320],[315,16],[16,17],[17,315],[426,425],[425,266],[266,426],[377,400],[400,369],[369,377],[322,391],[391,269],[269,322],[417,465],[465,464],[464,417],[386,257],[257,258],[258,386],[466,260],[260,388],[388,466],[456,399],[399,419],[419,456],[284,332],[332,333],[333,284],[417,285],[285,8],[8,417],[346,340],[340,261],[261,346],[413,441],[441,285],[285,413],[327,460],[460,328],[328,327],[355,371],[371,329],[329,355],[392,439],[439,438],[438,392],[382,341],[341,256],[256,382],[429,420],[420,360],[360,429],[364,394],[394,379],[379,364],[277,343],[343,437],[437,277],[443,444],[444,283],[283,443],[275,440],[440,363],[363,275],[431,262],[262,369],[369,431],[297,338],[338,337],[337,297],[273,375],[375,321],[321,273],[450,451],[451,349],[349,450],[446,342],[342,467],[467,446],[293,334],[334,282],[282,293],[458,461],[461,462],[462,458],[276,353],[353,383],[383,276],[308,324],[324,325],[325,308],[276,300],[300,293],[293,276],[372,345],[345,447],[447,372],[352,345],[345,340],[340,352],[274,1],[1,19],[19,274],[456,248],[248,281],[281,456],[436,427],[427,425],[425,436],[381,256],[256,252],[252,381],[269,391],[391,393],[393,269],[200,199],[199,428],[428,200],[266,330],[330,329],[329,266],[287,273],[273,422],[422,287],[250,462],[462,328],[328,250],[258,286],[286,384],[384,258],[265,353],[353,342],[342,265],[387,259],[259,257],[257,387],[424,431],[431,430],[430,424],[342,353],[353,276],[276,342],[273,335],[335,424],[424,273],[292,325],[325,307],[307,292],[366,447],[447,345],[345,366],[271,303],[303,302],[302,271],[423,266],[266,371],[371,423],[294,455],[455,460],[460,294],[279,278],[278,294],[294,279],[271,272],[272,304],[304,271],[432,434],[434,427],[427,432],[272,407],[407,408],[408,272],[394,430],[430,431],[431,394],[395,369],[369,400],[400,395],[334,333],[333,299],[299,334],[351,417],[417,168],[168,351],[352,280],[280,411],[411,352],[325,319],[319,320],[320,325],[295,296],[296,336],[336,295],[319,403],[403,404],[404,319],[330,348],[348,349],[349,330],[293,298],[298,333],[333,293],[323,454],[454,447],[447,323],[15,16],[16,315],[315,15],[358,429],[429,279],[279,358],[14,15],[15,316],[316,14],[285,336],[336,9],[9,285],[329,349],[349,350],[350,329],[374,380],[380,252],[252,374],[318,402],[402,403],[403,318],[6,197],[197,419],[419,6],[318,319],[319,325],[325,318],[367,364],[364,365],[365,367],[435,367],[367,397],[397,435],[344,438],[438,439],[439,344],[272,271],[271,311],[311,272],[195,5],[5,281],[281,195],[273,287],[287,291],[291,273],[396,428],[428,199],[199,396],[311,271],[271,268],[268,311],[283,444],[444,445],[445,283],[373,254],[254,339],[339,373],[282,334],[334,296],[296,282],[449,347],[347,346],[346,449],[264,447],[447,454],[454,264],[336,296],[296,299],[299,336],[338,10],[10,151],[151,338],[278,439],[439,455],[455,278],[292,407],[407,415],[415,292],[358,371],[371,355],[355,358],[340,345],[345,372],[372,340],[346,347],[347,280],[280,346],[442,443],[443,282],[282,442],[19,94],[94,370],[370,19],[441,442],[442,295],[295,441],[248,419],[419,197],[197,248],[263,255],[255,359],[359,263],[440,275],[275,274],[274,440],[300,383],[383,368],[368,300],[351,412],[412,465],[465,351],[263,467],[467,466],[466,263],[301,368],[368,389],[389,301],[395,378],[378,379],[379,395],[412,351],[351,419],[419,412],[436,426],[426,322],[322,436],[2,164],[164,393],[393,2],[370,462],[462,461],[461,370],[164,0],[0,267],[267,164],[302,11],[11,12],[12,302],[268,12],[12,13],[13,268],[293,300],[300,301],[301,293],[446,261],[261,340],[340,446],[330,266],[266,425],[425,330],[426,423],[423,391],[391,426],[429,355],[355,437],[437,429],[391,327],[327,326],[326,391],[440,457],[457,438],[438,440],[341,382],[382,362],[362,341],[459,457],[457,461],[461,459],[434,430],[430,394],[394,434],[414,463],[463,362],[362,414],[396,369],[369,262],[262,396],[354,461],[461,457],[457,354],[316,403],[403,402],[402,316],[315,404],[404,403],[403,315],[314,405],[405,404],[404,314],[313,406],[406,405],[405,313],[421,418],[418,406],[406,421],[366,401],[401,361],[361,366],[306,408],[408,407],[407,306],[291,409],[409,408],[408,291],[287,410],[410,409],[409,287],[432,436],[436,410],[410,432],[434,416],[416,411],[411,434],[264,368],[368,383],[383,264],[309,438],[438,457],[457,309],[352,376],[376,401],[401,352],[274,275],[275,4],[4,274],[421,428],[428,262],[262,421],[294,327],[327,358],[358,294],[433,416],[416,367],[367,433],[289,455],[455,439],[439,289],[462,370],[370,326],[326,462],[2,326],[326,370],[370,2],[305,460],[460,455],[455,305],[254,449],[449,448],[448,254],[255,261],[261,446],[446,255],[253,450],[450,449],[449,253],[252,451],[451,450],[450,252],[256,452],[452,451],[451,256],[341,453],[453,452],[452,341],[413,464],[464,463],[463,413],[441,413],[413,414],[414,441],[258,442],[442,441],[441,258],[257,443],[443,442],[442,257],[259,444],[444,443],[443,259],[260,445],[445,444],[444,260],[467,342],[342,445],[445,467],[459,458],[458,250],[250,459],[289,392],[392,290],[290,289],[290,328],[328,460],[460,290],[376,433],[433,435],[435,376],[250,290],[290,392],[392,250],[411,416],[416,433],[433,411],[341,463],[463,464],[464,341],[453,464],[464,465],[465,453],[357,465],[465,412],[412,357],[343,412],[412,399],[399,343],[360,363],[363,440],[440,360],[437,399],[399,456],[456,437],[420,456],[456,363],[363,420],[401,435],[435,288],[288,401],[372,383],[383,353],[353,372],[339,255],[255,249],[249,339],[448,261],[261,255],[255,448],[133,243],[243,190],[190,133],[133,155],[155,112],[112,133],[33,246],[246,247],[247,33],[33,130],[130,25],[25,33],[398,384],[384,286],[286,398],[362,398],[398,414],[414,362],[362,463],[463,341],[341,362],[263,359],[359,467],[467,263],[263,249],[249,255],[255,263],[466,467],[467,260],[260,466],[75,60],[60,166],[166,75],[238,239],[239,79],[79,238],[162,127],[127,139],[139,162],[72,11],[11,37],[37,72],[121,232],[232,120],[120,121],[73,72],[72,39],[39,73],[114,128],[128,47],[47,114],[233,232],[232,128],[128,233],[103,104],[104,67],[67,103],[152,175],[175,148],[148,152],[119,118],[118,101],[101,119],[74,73],[73,40],[40,74],[107,9],[9,108],[108,107],[49,48],[48,131],[131,49],[32,194],[194,211],[211,32],[184,74],[74,185],[185,184],[191,80],[80,183],[183,191],[185,40],[40,186],[186,185],[119,230],[230,118],[118,119],[210,202],[202,214],[214,210],[84,83],[83,17],[17,84],[77,76],[76,146],[146,77],[161,160],[160,30],[30,161],[190,56],[56,173],[173,190],[182,106],[106,194],[194,182],[138,135],[135,192],[192,138],[129,203],[203,98],[98,129],[54,21],[21,68],[68,54],[5,51],[51,4],[4,5],[145,144],[144,23],[23,145],[90,77],[77,91],[91,90],[207,205],[205,187],[187,207],[83,201],[201,18],[18,83],[181,91],[91,182],[182,181],[180,90],[90,181],[181,180],[16,85],[85,17],[17,16],[205,206],[206,36],[36,205],[176,148],[148,140],[140,176],[165,92],[92,39],[39,165],[245,193],[193,244],[244,245],[27,159],[159,28],[28,27],[30,247],[247,161],[161,30],[174,236],[236,196],[196,174],[103,54],[54,104],[104,103],[55,193],[193,8],[8,55],[111,117],[117,31],[31,111],[221,189],[189,55],[55,221],[240,98],[98,99],[99,240],[142,126],[126,100],[100,142],[219,166],[166,218],[218,219],[112,155],[155,26],[26,112],[198,209],[209,131],[131,198],[169,135],[135,150],[150,169],[114,47],[47,217],[217,114],[224,223],[223,53],[53,224],[220,45],[45,134],[134,220],[32,211],[211,140],[140,32],[109,67],[67,108],[108,109],[146,43],[43,91],[91,146],[231,230],[230,120],[120,231],[113,226],[226,247],[247,113],[105,63],[63,52],[52,105],[241,238],[238,242],[242,241],[124,46],[46,156],[156,124],[95,78],[78,96],[96,95],[70,46],[46,63],[63,70],[116,143],[143,227],[227,116],[116,123],[123,111],[111,116],[1,44],[44,19],[19,1],[3,236],[236,51],[51,3],[207,216],[216,205],[205,207],[26,154],[154,22],[22,26],[165,39],[39,167],[167,165],[199,200],[200,208],[208,199],[101,36],[36,100],[100,101],[43,57],[57,202],[202,43],[242,20],[20,99],[99,242],[56,28],[28,157],[157,56],[124,35],[35,113],[113,124],[29,160],[160,27],[27,29],[211,204],[204,210],[210,211],[124,113],[113,46],[46,124],[106,43],[43,204],[204,106],[96,62],[62,77],[77,96],[227,137],[137,116],[116,227],[73,41],[41,72],[72,73],[36,203],[203,142],[142,36],[235,64],[64,240],[240,235],[48,49],[49,64],[64,48],[42,41],[41,74],[74,42],[214,212],[212,207],[207,214],[183,42],[42,184],[184,183],[210,169],[169,211],[211,210],[140,170],[170,176],[176,140],[104,105],[105,69],[69,104],[193,122],[122,168],[168,193],[50,123],[123,187],[187,50],[89,96],[96,90],[90,89],[66,65],[65,107],[107,66],[179,89],[89,180],[180,179],[119,101],[101,120],[120,119],[68,63],[63,104],[104,68],[234,93],[93,227],[227,234],[16,15],[15,85],[85,16],[209,129],[129,49],[49,209],[15,14],[14,86],[86,15],[107,55],[55,9],[9,107],[120,100],[100,121],[121,120],[153,145],[145,22],[22,153],[178,88],[88,179],[179,178],[197,6],[6,196],[196,197],[89,88],[88,96],[96,89],[135,138],[138,136],[136,135],[138,215],[215,172],[172,138],[218,115],[115,219],[219,218],[41,42],[42,81],[81,41],[5,195],[195,51],[51,5],[57,43],[43,61],[61,57],[208,171],[171,199],[199,208],[41,81],[81,38],[38,41],[224,53],[53,225],[225,224],[24,144],[144,110],[110,24],[105,52],[52,66],[66,105],[118,229],[229,117],[117,118],[227,34],[34,234],[234,227],[66,107],[107,69],[69,66],[10,109],[109,151],[151,10],[219,48],[48,235],[235,219],[183,62],[62,191],[191,183],[142,129],[129,126],[126,142],[116,111],[111,143],[143,116],[118,117],[117,50],[50,118],[223,222],[222,52],[52,223],[94,19],[19,141],[141,94],[222,221],[221,65],[65,222],[196,3],[3,197],[197,196],[45,220],[220,44],[44,45],[156,70],[70,139],[139,156],[188,122],[122,245],[245,188],[139,71],[71,162],[162,139],[149,170],[170,150],[150,149],[122,188],[188,196],[196,122],[206,216],[216,92],[92,206],[164,2],[2,167],[167,164],[242,141],[141,241],[241,242],[0,164],[164,37],[37,0],[11,72],[72,12],[12,11],[12,38],[38,13],[13,12],[70,63],[63,71],[71,70],[31,226],[226,111],[111,31],[36,101],[101,205],[205,36],[203,206],[206,165],[165,203],[126,209],[209,217],[217,126],[98,165],[165,97],[97,98],[237,220],[220,218],[218,237],[237,239],[239,241],[241,237],[210,214],[214,169],[169,210],[140,171],[171,32],[32,140],[241,125],[125,237],[237,241],[179,86],[86,178],[178,179],[180,85],[85,179],[179,180],[181,84],[84,180],[180,181],[182,83],[83,181],[181,182],[194,201],[201,182],[182,194],[177,137],[137,132],[132,177],[184,76],[76,183],[183,184],[185,61],[61,184],[184,185],[186,57],[57,185],[185,186],[216,212],[212,186],[186,216],[192,214],[214,187],[187,192],[139,34],[34,156],[156,139],[218,79],[79,237],[237,218],[147,123],[123,177],[177,147],[45,44],[44,4],[4,45],[208,201],[201,32],[32,208],[98,64],[64,129],[129,98],[192,213],[213,138],[138,192],[235,59],[59,219],[219,235],[141,242],[242,97],[97,141],[97,2],[2,141],[141,97],[240,75],[75,235],[235,240],[229,24],[24,228],[228,229],[31,25],[25,226],[226,31],[230,23],[23,229],[229,230],[231,22],[22,230],[230,231],[232,26],[26,231],[231,232],[233,112],[112,232],[232,233],[244,189],[189,243],[243,244],[189,221],[221,190],[190,189],[222,28],[28,221],[221,222],[223,27],[27,222],[222,223],[224,29],[29,223],[223,224],[225,30],[30,224],[224,225],[113,247],[247,225],[225,113],[99,60],[60,240],[240,99],[213,147],[147,215],[215,213],[60,20],[20,166],[166,60],[192,187],[187,213],[213,192],[243,112],[112,244],[244,243],[244,233],[233,245],[245,244],[245,128],[128,188],[188,245],[188,114],[114,174],[174,188],[134,131],[131,220],[220,134],[174,217],[217,236],[236,174],[236,198],[198,134],[134,236],[215,177],[177,58],[58,215],[156,143],[143,124],[124,156],[25,110],[110,7],[7,25],[31,228],[228,25],[25,31],[264,356],[356,368],[368,264],[0,11],[11,267],[267,0],[451,452],[452,349],[349,451],[267,302],[302,269],[269,267],[350,357],[357,277],[277,350],[350,452],[452,357],[357,350],[299,333],[333,297],[297,299],[396,175],[175,377],[377,396],[280,347],[347,330],[330,280],[269,303],[303,270],[270,269],[151,9],[9,337],[337,151],[344,278],[278,360],[360,344],[424,418],[418,431],[431,424],[270,304],[304,409],[409,270],[272,310],[310,407],[407,272],[322,270],[270,410],[410,322],[449,450],[450,347],[347,449],[432,422],[422,434],[434,432],[18,313],[313,17],[17,18],[291,306],[306,375],[375,291],[259,387],[387,260],[260,259],[424,335],[335,418],[418,424],[434,364],[364,416],[416,434],[391,423],[423,327],[327,391],[301,251],[251,298],[298,301],[275,281],[281,4],[4,275],[254,373],[373,253],[253,254],[375,307],[307,321],[321,375],[280,425],[425,411],[411,280],[200,421],[421,18],[18,200],[335,321],[321,406],[406,335],[321,320],[320,405],[405,321],[314,315],[315,17],[17,314],[423,426],[426,266],[266,423],[396,377],[377,369],[369,396],[270,322],[322,269],[269,270],[413,417],[417,464],[464,413],[385,386],[386,258],[258,385],[248,456],[456,419],[419,248],[298,284],[284,333],[333,298],[168,417],[417,8],[8,168],[448,346],[346,261],[261,448],[417,413],[413,285],[285,417],[326,327],[327,328],[328,326],[277,355],[355,329],[329,277],[309,392],[392,438],[438,309],[381,382],[382,256],[256,381],[279,429],[429,360],[360,279],[365,364],[364,379],[379,365],[355,277],[277,437],[437,355],[282,443],[443,283],[283,282],[281,275],[275,363],[363,281],[395,431],[431,369],[369,395],[299,297],[297,337],[337,299],[335,273],[273,321],[321,335],[348,450],[450,349],[349,348],[359,446],[446,467],[467,359],[283,293],[293,282],[282,283],[250,458],[458,462],[462,250],[300,276],[276,383],[383,300],[292,308],[308,325],[325,292],[283,276],[276,293],[293,283],[264,372],[372,447],[447,264],[346,352],[352,340],[340,346],[354,274],[274,19],[19,354],[363,456],[456,281],[281,363],[426,436],[436,425],[425,426],[380,381],[381,252],[252,380],[267,269],[269,393],[393,267],[421,200],[200,428],[428,421],[371,266],[266,329],[329,371],[432,287],[287,422],[422,432],[290,250],[250,328],[328,290],[385,258],[258,384],[384,385],[446,265],[265,342],[342,446],[386,387],[387,257],[257,386],[422,424],[424,430],[430,422],[445,342],[342,276],[276,445],[422,273],[273,424],[424,422],[306,292],[292,307],[307,306],[352,366],[366,345],[345,352],[268,271],[271,302],[302,268],[358,423],[423,371],[371,358],[327,294],[294,460],[460,327],[331,279],[279,294],[294,331],[303,271],[271,304],[304,303],[436,432],[432,427],[427,436],[304,272],[272,408],[408,304],[395,394],[394,431],[431,395],[378,395],[395,400],[400,378],[296,334],[334,299],[299,296],[6,351],[351,168],[168,6],[376,352],[352,411],[411,376],[307,325],[325,320],[320,307],[285,295],[295,336],[336,285],[320,319],[319,404],[404,320],[329,330],[330,349],[349,329],[334,293],[293,333],[333,334],[366,323],[323,447],[447,366],[316,15],[15,315],[315,316],[331,358],[358,279],[279,331],[317,14],[14,316],[316,317],[8,285],[285,9],[9,8],[277,329],[329,350],[350,277],[253,374],[374,252],[252,253],[319,318],[318,403],[403,319],[351,6],[6,419],[419,351],[324,318],[318,325],[325,324],[397,367],[367,365],[365,397],[288,435],[435,397],[397,288],[278,344],[344,439],[439,278],[310,272],[272,311],[311,310],[248,195],[195,281],[281,248],[375,273],[273,291],[291,375],[175,396],[396,199],[199,175],[312,311],[311,268],[268,312],[276,283],[283,445],[445,276],[390,373],[373,339],[339,390],[295,282],[282,296],[296,295],[448,449],[449,346],[346,448],[356,264],[264,454],[454,356],[337,336],[336,299],[299,337],[337,338],[338,151],[151,337],[294,278],[278,455],[455,294],[308,292],[292,415],[415,308],[429,358],[358,355],[355,429],[265,340],[340,372],[372,265],[352,346],[346,280],[280,352],[295,442],[442,282],[282,295],[354,19],[19,370],[370,354],[285,441],[441,295],[295,285],[195,248],[248,197],[197,195],[457,440],[440,274],[274,457],[301,300],[300,368],[368,301],[417,351],[351,465],[465,417],[251,301],[301,389],[389,251],[394,395],[395,379],[379,394],[399,412],[412,419],[419,399],[410,436],[436,322],[322,410],[326,2],[2,393],[393,326],[354,370],[370,461],[461,354],[393,164],[164,267],[267,393],[268,302],[302,12],[12,268],[312,268],[268,13],[13,312],[298,293],[293,301],[301,298],[265,446],[446,340],[340,265],[280,330],[330,425],[425,280],[322,426],[426,391],[391,322],[420,429],[429,437],[437,420],[393,391],[391,326],[326,393],[344,440],[440,438],[438,344],[458,459],[459,461],[461,458],[364,434],[434,394],[394,364],[428,396],[396,262],[262,428],[274,354],[354,457],[457,274],[317,316],[316,402],[402,317],[316,315],[315,403],[403,316],[315,314],[314,404],[404,315],[314,313],[313,405],[405,314],[313,421],[421,406],[406,313],[323,366],[366,361],[361,323],[292,306],[306,407],[407,292],[306,291],[291,408],[408,306],[291,287],[287,409],[409,291],[287,432],[432,410],[410,287],[427,434],[434,411],[411,427],[372,264],[264,383],[383,372],[459,309],[309,457],[457,459],[366,352],[352,401],[401,366],[1,274],[274,4],[4,1],[418,421],[421,262],[262,418],[331,294],[294,358],[358,331],[435,433],[433,367],[367,435],[392,289],[289,439],[439,392],[328,462],[462,326],[326,328],[94,2],[2,370],[370,94],[289,305],[305,455],[455,289],[339,254],[254,448],[448,339],[359,255],[255,446],[446,359],[254,253],[253,449],[449,254],[253,252],[252,450],[450,253],[252,256],[256,451],[451,252],[256,341],[341,452],[452,256],[414,413],[413,463],[463,414],[286,441],[441,414],[414,286],[286,258],[258,441],[441,286],[258,257],[257,442],[442,258],[257,259],[259,443],[443,257],[259,260],[260,444],[444,259],[260,467],[467,445],[445,260],[309,459],[459,250],[250,309],[305,289],[289,290],[290,305],[305,290],[290,460],[460,305],[401,376],[376,435],[435,401],[309,250],[250,392],[392,309],[376,411],[411,433],[433,376],[453,341],[341,464],[464,453],[357,453],[453,465],[465,357],[343,357],[357,412],[412,343],[437,343],[343,399],[399,437],[344,360],[360,440],[440,344],[420,437],[437,456],[456,420],[360,420],[420,363],[363,360],[361,401],[401,288],[288,361],[265,372],[372,353],[353,265],[390,339],[339,249],[249,390],[339,448],[448,255],[255,339]);function l_(e){e.l={faceLandmarks:[],faceBlendshapes:[],facialTransformationMatrixes:[]}}var ce=class extends jn{constructor(e,t){super(new Ei(e,t),"image_in","norm_rect",!1),this.l={faceLandmarks:[],faceBlendshapes:[],facialTransformationMatrixes:[]},this.outputFacialTransformationMatrixes=this.outputFaceBlendshapes=!1,Nt(e=this.h=new ex,0,1,t=new Be),this.B=new tx,Nt(this.h,0,3,this.B),this.u=new tu,Nt(this.h,0,2,this.u),zi(this.u,4,1),Dt(this.u,2,.5),Dt(this.B,2,.5),Dt(this.h,4,.5)}C(){return"FaceLandmarker"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){return"numFaces"in e&&zi(this.u,4,e.numFaces??1),"minFaceDetectionConfidence"in e&&Dt(this.u,2,e.minFaceDetectionConfidence??.5),"minTrackingConfidence"in e&&Dt(this.h,4,e.minTrackingConfidence??.5),"minFacePresenceConfidence"in e&&Dt(this.B,2,e.minFacePresenceConfidence??.5),"outputFaceBlendshapes"in e&&(this.outputFaceBlendshapes=!!e.outputFaceBlendshapes),"outputFacialTransformationMatrixes"in e&&(this.outputFacialTransformationMatrixes=!!e.outputFacialTransformationMatrixes),this.j(e)}G(e,t){return l_(this),Ai(this,e,t),this.l}H(e,t,n){return l_(this),Xi(this,e,n,t),this.l}o(){var e=new Qn;Oe(e,"image_in"),Oe(e,"norm_rect"),de(e,"face_landmarks");var t=new Jn;Hi(t,cA,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.face_landmarker.FaceLandmarkerGraph"),Le(n,"IMAGE:image_in"),Le(n,"NORM_RECT:norm_rect"),ie(n,"NORM_LANDMARKS:face_landmarks"),n.v(t),hi(e,n),this.g.attachProtoVectorListener("face_landmarks",(i,s)=>{for(let r of i)i=qa(r),this.l.faceLandmarks.push(eu(i));vt(this,s)}),this.g.attachEmptyPacketListener("face_landmarks",i=>{vt(this,i)}),this.outputFaceBlendshapes&&(de(e,"blendshapes"),ie(n,"BLENDSHAPES:blendshapes"),this.g.attachProtoVectorListener("blendshapes",(i,s)=>{if(this.outputFaceBlendshapes)for(let r of i)i=Qh(r),this.l.faceBlendshapes.push(pp(i.g()??[]));vt(this,s)}),this.g.attachEmptyPacketListener("blendshapes",i=>{vt(this,i)})),this.outputFacialTransformationMatrixes&&(de(e,"face_geometry"),ie(n,"FACE_GEOMETRY:face_geometry"),this.g.attachProtoVectorListener("face_geometry",(i,s)=>{if(this.outputFacialTransformationMatrixes)for(let r of i)(i=le(i=aA(r),jE,2))&&this.l.facialTransformationMatrixes.push({rows:ai(i,1)??0??0,columns:ai(i,2)??0??0,data:fr(i,3,Mi,dr()).slice()??[]});vt(this,s)}),this.g.attachEmptyPacketListener("face_geometry",i=>{vt(this,i)})),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};ce.prototype.detectForVideo=ce.prototype.H,ce.prototype.detect=ce.prototype.G,ce.prototype.setOptions=ce.prototype.v,ce.createFromModelPath=function(e,t){return oe(ce,e,{baseOptions:{modelAssetPath:t}})},ce.createFromModelBuffer=function(e,t){return oe(ce,e,{baseOptions:{modelAssetBuffer:t}})},ce.createFromOptions=function(e,t){return oe(ce,e,t)},ce.FACE_LANDMARKS_LIPS=vp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_LIPS",ce.FACE_LANDMARKS_LIPS),ce.FACE_LANDMARKS_LEFT_EYE=Sp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_LEFT_EYE",ce.FACE_LANDMARKS_LEFT_EYE),ce.FACE_LANDMARKS_LEFT_EYEBROW=Mp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_LEFT_EYEBROW",ce.FACE_LANDMARKS_LEFT_EYEBROW),ce.FACE_LANDMARKS_LEFT_IRIS=Lx,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_LEFT_IRIS",ce.FACE_LANDMARKS_LEFT_IRIS),ce.FACE_LANDMARKS_RIGHT_EYE=bp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_RIGHT_EYE",ce.FACE_LANDMARKS_RIGHT_EYE),ce.FACE_LANDMARKS_RIGHT_EYEBROW=Ep,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_RIGHT_EYEBROW",ce.FACE_LANDMARKS_RIGHT_EYEBROW),ce.FACE_LANDMARKS_RIGHT_IRIS=Dx,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_RIGHT_IRIS",ce.FACE_LANDMARKS_RIGHT_IRIS),ce.FACE_LANDMARKS_FACE_OVAL=Ap,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_FACE_OVAL",ce.FACE_LANDMARKS_FACE_OVAL),ce.FACE_LANDMARKS_CONTOURS=Nx,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_CONTOURS",ce.FACE_LANDMARKS_CONTOURS),ce.FACE_LANDMARKS_TESSELATION=Ux,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$face_landmarker$face_landmarker.FaceLandmarker.FACE_LANDMARKS_TESSELATION",ce.FACE_LANDMARKS_TESSELATION);var Tp=bi([0,1],[1,2],[2,3],[3,4],[0,5],[5,6],[6,7],[7,8],[5,9],[9,10],[10,11],[11,12],[9,13],[13,14],[14,15],[15,16],[13,17],[0,17],[17,18],[18,19],[19,20]);function h_(e){e.gestures=[],e.landmarks=[],e.worldLandmarks=[],e.handedness=[]}function u_(e){return e.gestures.length===0?{gestures:[],landmarks:[],worldLandmarks:[],handedness:[],handednesses:[]}:{gestures:e.gestures,landmarks:e.landmarks,worldLandmarks:e.worldLandmarks,handedness:e.handedness,handednesses:e.handedness}}function d_(e,t=!0){var n=[];for(let s of e){var i=Qh(s);e=[];for(let r of i.g())i=t&&ai(r,1)!=null?ai(r,1)??0:-1,e.push({score:Ve(r,2)??0,index:i,categoryName:pn(ke(r,3))??""??"",displayName:pn(ke(r,4))??""??""});n.push(e)}return n}var Nn=class extends jn{constructor(e,t){super(new Ei(e,t),"image_in","norm_rect",!1),this.gestures=[],this.landmarks=[],this.worldLandmarks=[],this.handedness=[],Nt(e=this.l=new sx,0,1,t=new Be),this.u=new hp,Nt(this.l,0,2,this.u),this.F=new lp,Nt(this.u,0,3,this.F),this.B=new ix,Nt(this.u,0,2,this.B),this.h=new lA,Nt(this.l,0,3,this.h),Dt(this.B,2,.5),Dt(this.u,4,.5),Dt(this.F,2,.5)}C(){return"GestureRecognizer"}get baseOptions(){return le(this.l,Be,1)}set baseOptions(e){Nt(this.l,0,1,e)}v(e){var s,r,o,a;if(zi(this.B,3,e.numHands??1),"minHandDetectionConfidence"in e&&Dt(this.B,2,e.minHandDetectionConfidence??.5),"minTrackingConfidence"in e&&Dt(this.u,4,e.minTrackingConfidence??.5),"minHandPresenceConfidence"in e&&Dt(this.F,2,e.minHandPresenceConfidence??.5),e.cannedGesturesClassifierOptions){var t=new _o,n=t,i=mf(e.cannedGesturesClassifierOptions,(s=le(this.h,_o,3))==null?void 0:s.j());Nt(n,0,2,i),Nt(this.h,0,3,t)}else e.cannedGesturesClassifierOptions===void 0&&((r=le(this.h,_o,3))==null||r.g());return e.customGesturesClassifierOptions?(Nt(n=t=new _o,0,2,i=mf(e.customGesturesClassifierOptions,(o=le(this.h,_o,4))==null?void 0:o.j())),Nt(this.h,0,4,t)):e.customGesturesClassifierOptions===void 0&&((a=le(this.h,_o,4))==null||a.g()),this.j(e)}Xa(e,t){return h_(this),Ai(this,e,t),u_(this)}Ya(e,t,n){return h_(this),Xi(this,e,n,t),u_(this)}o(){var e=new Qn;Oe(e,"image_in"),Oe(e,"norm_rect"),de(e,"hand_gestures"),de(e,"hand_landmarks"),de(e,"world_hand_landmarks"),de(e,"handedness");var t=new Jn;Hi(t,hA,this.l);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.gesture_recognizer.GestureRecognizerGraph"),Le(n,"IMAGE:image_in"),Le(n,"NORM_RECT:norm_rect"),ie(n,"HAND_GESTURES:hand_gestures"),ie(n,"LANDMARKS:hand_landmarks"),ie(n,"WORLD_LANDMARKS:world_hand_landmarks"),ie(n,"HANDEDNESS:handedness"),n.v(t),hi(e,n),this.g.attachProtoVectorListener("hand_landmarks",(i,s)=>{for(let r of i){i=qa(r);let o=[];for(let a of ls(i,Z1,1))o.push({x:Ve(a,1)??0,y:Ve(a,2)??0,z:Ve(a,3)??0,visibility:Ve(a,4)??0});this.landmarks.push(o)}vt(this,s)}),this.g.attachEmptyPacketListener("hand_landmarks",i=>{vt(this,i)}),this.g.attachProtoVectorListener("world_hand_landmarks",(i,s)=>{for(let r of i){i=vo(r);let o=[];for(let a of ls(i,K1,1))o.push({x:Ve(a,1)??0,y:Ve(a,2)??0,z:Ve(a,3)??0,visibility:Ve(a,4)??0});this.worldLandmarks.push(o)}vt(this,s)}),this.g.attachEmptyPacketListener("world_hand_landmarks",i=>{vt(this,i)}),this.g.attachProtoVectorListener("hand_gestures",(i,s)=>{this.gestures.push(...d_(i,!1)),vt(this,s)}),this.g.attachEmptyPacketListener("hand_gestures",i=>{vt(this,i)}),this.g.attachProtoVectorListener("handedness",(i,s)=>{this.handedness.push(...d_(i)),vt(this,s)}),this.g.attachEmptyPacketListener("handedness",i=>{vt(this,i)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};function f_(e){return{landmarks:e.landmarks,worldLandmarks:e.worldLandmarks,handednesses:e.handedness,handedness:e.handedness}}Nn.prototype.recognizeForVideo=Nn.prototype.Ya,Nn.prototype.recognize=Nn.prototype.Xa,Nn.prototype.setOptions=Nn.prototype.v,Nn.createFromModelPath=function(e,t){return oe(Nn,e,{baseOptions:{modelAssetPath:t}})},Nn.createFromModelBuffer=function(e,t){return oe(Nn,e,{baseOptions:{modelAssetBuffer:t}})},Nn.createFromOptions=function(e,t){return oe(Nn,e,t)},Nn.HAND_CONNECTIONS=Tp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$gesture_recognizer$gesture_recognizer.GestureRecognizer.HAND_CONNECTIONS",Nn.HAND_CONNECTIONS);var Un=class extends jn{constructor(e,t){super(new Ei(e,t),"image_in","norm_rect",!1),this.landmarks=[],this.worldLandmarks=[],this.handedness=[],Nt(e=this.h=new hp,0,1,t=new Be),this.u=new lp,Nt(this.h,0,3,this.u),this.l=new ix,Nt(this.h,0,2,this.l),zi(this.l,3,1),Dt(this.l,2,.5),Dt(this.u,2,.5),Dt(this.h,4,.5)}C(){return"HandLandmarker"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){return"numHands"in e&&zi(this.l,3,e.numHands??1),"minHandDetectionConfidence"in e&&Dt(this.l,2,e.minHandDetectionConfidence??.5),"minTrackingConfidence"in e&&Dt(this.h,4,e.minTrackingConfidence??.5),"minHandPresenceConfidence"in e&&Dt(this.u,2,e.minHandPresenceConfidence??.5),this.j(e)}G(e,t){return this.landmarks=[],this.worldLandmarks=[],this.handedness=[],Ai(this,e,t),f_(this)}H(e,t,n){return this.landmarks=[],this.worldLandmarks=[],this.handedness=[],Xi(this,e,n,t),f_(this)}o(){var e=new Qn;Oe(e,"image_in"),Oe(e,"norm_rect"),de(e,"hand_landmarks"),de(e,"world_hand_landmarks"),de(e,"handedness");var t=new Jn;Hi(t,uA,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.hand_landmarker.HandLandmarkerGraph"),Le(n,"IMAGE:image_in"),Le(n,"NORM_RECT:norm_rect"),ie(n,"LANDMARKS:hand_landmarks"),ie(n,"WORLD_LANDMARKS:world_hand_landmarks"),ie(n,"HANDEDNESS:handedness"),n.v(t),hi(e,n),this.g.attachProtoVectorListener("hand_landmarks",(i,s)=>{for(let r of i)i=qa(r),this.landmarks.push(eu(i));vt(this,s)}),this.g.attachEmptyPacketListener("hand_landmarks",i=>{vt(this,i)}),this.g.attachProtoVectorListener("world_hand_landmarks",(i,s)=>{for(let r of i)i=vo(r),this.worldLandmarks.push(Pa(i));vt(this,s)}),this.g.attachEmptyPacketListener("world_hand_landmarks",i=>{vt(this,i)}),this.g.attachProtoVectorListener("handedness",(i,s)=>{var r=this.handedness,o=r.push,a=[];for(let c of i){i=Qh(c);let l=[];for(let h of i.g())l.push({score:Ve(h,2)??0,index:ai(h,1)??0??-1,categoryName:pn(ke(h,3))??""??"",displayName:pn(ke(h,4))??""??""});a.push(l)}o.call(r,...a),vt(this,s)}),this.g.attachEmptyPacketListener("handedness",i=>{vt(this,i)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};Un.prototype.detectForVideo=Un.prototype.H,Un.prototype.detect=Un.prototype.G,Un.prototype.setOptions=Un.prototype.v,Un.createFromModelPath=function(e,t){return oe(Un,e,{baseOptions:{modelAssetPath:t}})},Un.createFromModelBuffer=function(e,t){return oe(Un,e,{baseOptions:{modelAssetBuffer:t}})},Un.createFromOptions=function(e,t){return oe(Un,e,t)},Un.HAND_CONNECTIONS=Tp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$hand_landmarker$hand_landmarker.HandLandmarker.HAND_CONNECTIONS",Un.HAND_CONNECTIONS);var Fx=bi([0,1],[1,2],[2,3],[3,7],[0,4],[4,5],[5,6],[6,8],[9,10],[11,12],[11,13],[13,15],[15,17],[15,19],[15,21],[17,19],[12,14],[14,16],[16,18],[16,20],[16,22],[18,20],[11,23],[12,24],[23,24],[23,25],[24,26],[25,27],[26,28],[27,29],[28,30],[29,31],[30,32],[27,31],[28,32]);function p_(e){e.h={faceLandmarks:[],faceBlendshapes:[],poseLandmarks:[],poseWorldLandmarks:[],poseSegmentationMasks:[],leftHandLandmarks:[],leftHandWorldLandmarks:[],rightHandLandmarks:[],rightHandWorldLandmarks:[]}}function m_(e){try{if(!e.F)return e.h;e.F(e.h)}finally{iu(e)}}function lh(e,t){e=qa(e),t.push(eu(e))}var te=class extends jn{constructor(e,t){super(new Ei(e,t),"input_frames_image",null,!1),this.h={faceLandmarks:[],faceBlendshapes:[],poseLandmarks:[],poseWorldLandmarks:[],poseSegmentationMasks:[],leftHandLandmarks:[],leftHandWorldLandmarks:[],rightHandLandmarks:[],rightHandWorldLandmarks:[]},this.outputPoseSegmentationMasks=this.outputFaceBlendshapes=!1,Nt(e=this.l=new lx,0,1,t=new Be),this.Y=new lp,Nt(this.l,0,2,this.Y),this.Aa=new dA,Nt(this.l,0,3,this.Aa),this.u=new tu,Nt(this.l,0,4,this.u),this.O=new tx,Nt(this.l,0,5,this.O),this.B=new ax,Nt(this.l,0,6,this.B),this.Z=new cx,Nt(this.l,0,7,this.Z),Dt(this.u,2,.5),Dt(this.u,3,.3),Dt(this.O,2,.5),Dt(this.B,2,.5),Dt(this.B,3,.3),Dt(this.Z,2,.5),Dt(this.Y,2,.5)}C(){return"HolisticLandmarker"}get baseOptions(){return le(this.l,Be,1)}set baseOptions(e){Nt(this.l,0,1,e)}v(e){return"minFaceDetectionConfidence"in e&&Dt(this.u,2,e.minFaceDetectionConfidence??.5),"minFaceSuppressionThreshold"in e&&Dt(this.u,3,e.minFaceSuppressionThreshold??.3),"minFacePresenceConfidence"in e&&Dt(this.O,2,e.minFacePresenceConfidence??.5),"outputFaceBlendshapes"in e&&(this.outputFaceBlendshapes=!!e.outputFaceBlendshapes),"minPoseDetectionConfidence"in e&&Dt(this.B,2,e.minPoseDetectionConfidence??.5),"minPoseSuppressionThreshold"in e&&Dt(this.B,3,e.minPoseSuppressionThreshold??.3),"minPosePresenceConfidence"in e&&Dt(this.Z,2,e.minPosePresenceConfidence??.5),"outputPoseSegmentationMasks"in e&&(this.outputPoseSegmentationMasks=!!e.outputPoseSegmentationMasks),"minHandLandmarksConfidence"in e&&Dt(this.Y,2,e.minHandLandmarksConfidence??.5),this.j(e)}G(e,t,n){var i=typeof t!="function"?t:{};return this.F=typeof t=="function"?t:n,p_(this),Ai(this,e,i),m_(this)}H(e,t,n,i){var s=typeof n!="function"?n:{};return this.F=typeof n=="function"?n:i,p_(this),Xi(this,e,s,t),m_(this)}o(){var e=new Qn;Oe(e,"input_frames_image"),de(e,"pose_landmarks"),de(e,"pose_world_landmarks"),de(e,"face_landmarks"),de(e,"left_hand_landmarks"),de(e,"left_hand_world_landmarks"),de(e,"right_hand_landmarks"),de(e,"right_hand_world_landmarks");var t=new Jn,n=new Ag;Zn(n,1,"type.googleapis.com/mediapipe.tasks.vision.holistic_landmarker.proto.HolisticLandmarkerGraphOptions"),(function(s,r){if(r!=null)if(Array.isArray(r))Vt(s,2,Gh(r,0,Na));else{if(!(typeof r=="string"||r instanceof Oi||wf(r)))throw Error("invalid value in Any.value field: "+r+" expected a ByteString, a base64 encoded string, a Uint8Array or a jspb array");Va(s,2,Fh(r,!1),vr())}})(n,this.l.g());var i=new kn;Zn(i,2,"mediapipe.tasks.vision.holistic_landmarker.HolisticLandmarkerGraph"),Ua(i,8,Ag,n),Le(i,"IMAGE:input_frames_image"),ie(i,"POSE_LANDMARKS:pose_landmarks"),ie(i,"POSE_WORLD_LANDMARKS:pose_world_landmarks"),ie(i,"FACE_LANDMARKS:face_landmarks"),ie(i,"LEFT_HAND_LANDMARKS:left_hand_landmarks"),ie(i,"LEFT_HAND_WORLD_LANDMARKS:left_hand_world_landmarks"),ie(i,"RIGHT_HAND_LANDMARKS:right_hand_landmarks"),ie(i,"RIGHT_HAND_WORLD_LANDMARKS:right_hand_world_landmarks"),i.v(t),hi(e,i),nu(this,e),this.g.attachProtoListener("pose_landmarks",(s,r)=>{lh(s,this.h.poseLandmarks),vt(this,r)}),this.g.attachEmptyPacketListener("pose_landmarks",s=>{vt(this,s)}),this.g.attachProtoListener("pose_world_landmarks",(s,r)=>{var o=this.h.poseWorldLandmarks;s=vo(s),o.push(Pa(s)),vt(this,r)}),this.g.attachEmptyPacketListener("pose_world_landmarks",s=>{vt(this,s)}),this.outputPoseSegmentationMasks&&(ie(i,"POSE_SEGMENTATION_MASK:pose_segmentation_mask"),Ro(this,"pose_segmentation_mask"),this.g.ga("pose_segmentation_mask",(s,r)=>{this.h.poseSegmentationMasks=[Po(this,s,!0,!this.F)],vt(this,r)}),this.g.attachEmptyPacketListener("pose_segmentation_mask",s=>{this.h.poseSegmentationMasks=[],vt(this,s)})),this.g.attachProtoListener("face_landmarks",(s,r)=>{lh(s,this.h.faceLandmarks),vt(this,r)}),this.g.attachEmptyPacketListener("face_landmarks",s=>{vt(this,s)}),this.outputFaceBlendshapes&&(de(e,"extra_blendshapes"),ie(i,"FACE_BLENDSHAPES:extra_blendshapes"),this.g.attachProtoListener("extra_blendshapes",(s,r)=>{var o=this.h.faceBlendshapes;this.outputFaceBlendshapes&&(s=Qh(s),o.push(pp(s.g()??[]))),vt(this,r)}),this.g.attachEmptyPacketListener("extra_blendshapes",s=>{vt(this,s)})),this.g.attachProtoListener("left_hand_landmarks",(s,r)=>{lh(s,this.h.leftHandLandmarks),vt(this,r)}),this.g.attachEmptyPacketListener("left_hand_landmarks",s=>{vt(this,s)}),this.g.attachProtoListener("left_hand_world_landmarks",(s,r)=>{var o=this.h.leftHandWorldLandmarks;s=vo(s),o.push(Pa(s)),vt(this,r)}),this.g.attachEmptyPacketListener("left_hand_world_landmarks",s=>{vt(this,s)}),this.g.attachProtoListener("right_hand_landmarks",(s,r)=>{lh(s,this.h.rightHandLandmarks),vt(this,r)}),this.g.attachEmptyPacketListener("right_hand_landmarks",s=>{vt(this,s)}),this.g.attachProtoListener("right_hand_world_landmarks",(s,r)=>{var o=this.h.rightHandWorldLandmarks;s=vo(s),o.push(Pa(s)),vt(this,r)}),this.g.attachEmptyPacketListener("right_hand_world_landmarks",s=>{vt(this,s)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};te.prototype.detectForVideo=te.prototype.H,te.prototype.detect=te.prototype.G,te.prototype.setOptions=te.prototype.v,te.createFromModelPath=function(e,t){return oe(te,e,{baseOptions:{modelAssetPath:t}})},te.createFromModelBuffer=function(e,t){return oe(te,e,{baseOptions:{modelAssetBuffer:t}})},te.createFromOptions=function(e,t){return oe(te,e,t)},te.HAND_CONNECTIONS=Tp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.HAND_CONNECTIONS",te.HAND_CONNECTIONS),te.POSE_CONNECTIONS=Fx,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.POSE_CONNECTIONS",te.POSE_CONNECTIONS),te.FACE_LANDMARKS_LIPS=vp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_LIPS",te.FACE_LANDMARKS_LIPS),te.FACE_LANDMARKS_LEFT_EYE=Sp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_LEFT_EYE",te.FACE_LANDMARKS_LEFT_EYE),te.FACE_LANDMARKS_LEFT_EYEBROW=Mp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_LEFT_EYEBROW",te.FACE_LANDMARKS_LEFT_EYEBROW),te.FACE_LANDMARKS_LEFT_IRIS=Lx,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_LEFT_IRIS",te.FACE_LANDMARKS_LEFT_IRIS),te.FACE_LANDMARKS_RIGHT_EYE=bp,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_RIGHT_EYE",te.FACE_LANDMARKS_RIGHT_EYE),te.FACE_LANDMARKS_RIGHT_EYEBROW=Ep,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_RIGHT_EYEBROW",te.FACE_LANDMARKS_RIGHT_EYEBROW),te.FACE_LANDMARKS_RIGHT_IRIS=Dx,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_RIGHT_IRIS",te.FACE_LANDMARKS_RIGHT_IRIS),te.FACE_LANDMARKS_FACE_OVAL=Ap,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_FACE_OVAL",te.FACE_LANDMARKS_FACE_OVAL),te.FACE_LANDMARKS_CONTOURS=Nx,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_CONTOURS",te.FACE_LANDMARKS_CONTOURS),te.FACE_LANDMARKS_TESSELATION=Ux,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$holistic_landmarker$holistic_landmarker.HolisticLandmarker.FACE_LANDMARKS_TESSELATION",te.FACE_LANDMARKS_TESSELATION);var ri=class extends jn{constructor(e,t){super(new Ei(e,t),"input_image","norm_rect",!0),this.l={classifications:[]},Nt(e=this.h=new hx,0,1,t=new Be)}C(){return"ImageClassifier"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){return Nt(this.h,0,2,mf(e,le(this.h,ap,2))),this.j(e)}Ga(e,t){return this.l={classifications:[]},Ai(this,e,t),this.l}Ha(e,t,n){return this.l={classifications:[]},Xi(this,e,n,t),this.l}o(){var e=new Qn;Oe(e,"input_image"),Oe(e,"norm_rect"),de(e,"classifications");var t=new Jn;Hi(t,fA,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.image_classifier.ImageClassifierGraph"),Le(n,"IMAGE:input_image"),Le(n,"NORM_RECT:norm_rect"),ie(n,"CLASSIFICATIONS:classifications"),n.v(t),hi(e,n),this.g.attachProtoListener("classifications",(i,s)=>{this.l=bA(tA(i)),vt(this,s)}),this.g.attachEmptyPacketListener("classifications",i=>{vt(this,i)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};ri.prototype.classifyForVideo=ri.prototype.Ha,ri.prototype.classify=ri.prototype.Ga,ri.prototype.setOptions=ri.prototype.v,ri.createFromModelPath=function(e,t){return oe(ri,e,{baseOptions:{modelAssetPath:t}})},ri.createFromModelBuffer=function(e,t){return oe(ri,e,{baseOptions:{modelAssetBuffer:t}})},ri.createFromOptions=function(e,t){return oe(ri,e,t)};var qn=class extends jn{constructor(e,t){super(new Ei(e,t),"image_in","norm_rect",!0),this.h=new ux,this.embeddings={embeddings:[]},Nt(e=this.h,0,1,t=new Be)}C(){return"ImageEmbedder"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){var t=this.h,n=le(this.h,Ng,2);if(n=n?n.clone():new Ng,e.l2Normalize!==void 0){var i=e.l2Normalize;Vt(n,1,i==null?i:xh(i))}else"l2Normalize"in e&&Vt(n,1);return e.quantize!==void 0?Vt(n,2,(i=e.quantize)==null?i:xh(i)):"quantize"in e&&Vt(n,2),Nt(t,0,2,n),this.j(e)}Na(e,t){return Ai(this,e,t),this.embeddings}Oa(e,t,n){return Xi(this,e,n,t),this.embeddings}o(){var e=new Qn;Oe(e,"image_in"),Oe(e,"norm_rect"),de(e,"embeddings_out");var t=new Jn;Hi(t,pA,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.image_embedder.ImageEmbedderGraph"),Le(n,"IMAGE:image_in"),Le(n,"NORM_RECT:norm_rect"),ie(n,"EMBEDDINGS:embeddings_out"),n.v(t),hi(e,n),this.g.attachProtoListener("embeddings_out",(i,s)=>{i=iA(i),this.embeddings=(function(r){return{embeddings:ls(r,nA,1).map(o=>{var c,l;var a={headIndex:ai(o,3)??0??-1,headName:pn(ke(o,4))??""??""};if(Z_(o,Dg,1,op))o=fr(o=pg(o,Dg,1),1,Mi,dr()),a.floatEmbedding=o.slice();else{let h=new Uint8Array(0);a.quantizedEmbedding=((l=(c=pg(o,eA,2))==null?void 0:c.g())==null?void 0:l.h())??h}return a}),timestampMs:xx(ke(r,2,void 0,vh)??K_)}})(i),vt(this,s)}),this.g.attachEmptyPacketListener("embeddings_out",i=>{vt(this,i)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};qn.cosineSimilarity=function(e,t){if(e.floatEmbedding&&t.floatEmbedding)e=kg(e.floatEmbedding,t.floatEmbedding);else{if(!e.quantizedEmbedding||!t.quantizedEmbedding)throw Error("Cannot compute cosine similarity between quantized and float embeddings.");e=kg(Bg(e.quantizedEmbedding),Bg(t.quantizedEmbedding))}return e},qn.prototype.embedForVideo=qn.prototype.Oa,qn.prototype.embed=qn.prototype.Na,qn.prototype.setOptions=qn.prototype.v,qn.createFromModelPath=function(e,t){return oe(qn,e,{baseOptions:{modelAssetPath:t}})},qn.createFromModelBuffer=function(e,t){return oe(qn,e,{baseOptions:{modelAssetBuffer:t}})},qn.createFromOptions=function(e,t){return oe(qn,e,t)};var Ef=class{constructor(e,t,n){this.confidenceMasks=e,this.categoryMask=t,this.qualityScores=n}close(){var e,t;(e=this.confidenceMasks)==null||e.forEach(n=>{n.close()}),(t=this.categoryMask)==null||t.close()}};function VA(e){var n,i;var t=(function(s){return ls(s,kn,1)})(e.ja()).filter(s=>(pn(ke(s,1))??"").includes("mediapipe.tasks.TensorsToSegmentationCalculator"));if(e.u=[],t.length>1)throw Error("The graph has more than one mediapipe.tasks.TensorsToSegmentationCalculator.");t.length===1&&(((i=(n=le(t[0],Jn,7))==null?void 0:n.o())==null?void 0:i.g())??new Map).forEach((s,r)=>{e.u[Number(r)]=pn(ke(s,1))??""})}function g_(e){e.categoryMask=void 0,e.confidenceMasks=void 0,e.qualityScores=void 0}function __(e){try{let t=new Ef(e.confidenceMasks,e.categoryMask,e.qualityScores);if(!e.l)return t;e.l(t)}finally{iu(e)}}Ef.prototype.close=Ef.prototype.close;var Mn=class extends jn{constructor(e,t){super(new Ei(e,t),"image_in","norm_rect",!1),this.u=[],this.outputCategoryMask=!1,this.outputConfidenceMasks=!0,this.h=new fp,this.B=new dx,Nt(this.h,0,3,this.B),Nt(e=this.h,0,1,t=new Be)}C(){return"ImageSegmenter"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){return e.displayNamesLocale!==void 0?Vt(this.h,2,ss(e.displayNamesLocale)):"displayNamesLocale"in e&&Vt(this.h,2),"outputCategoryMask"in e&&(this.outputCategoryMask=e.outputCategoryMask??!1),"outputConfidenceMasks"in e&&(this.outputConfidenceMasks=e.outputConfidenceMasks??!0),super.j(e)}L(){VA(this)}segment(e,t,n){var i=typeof t!="function"?t:{};return this.l=typeof t=="function"?t:n,g_(this),Ai(this,e,i),__(this)}eb(e,t,n,i){var s=typeof n!="function"?n:{};return this.l=typeof n=="function"?n:i,g_(this),Xi(this,e,s,t),__(this)}Ra(){return this.u}o(){var e=new Qn;Oe(e,"image_in"),Oe(e,"norm_rect");var t=new Jn;Hi(t,px,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.image_segmenter.ImageSegmenterGraph"),Le(n,"IMAGE:image_in"),Le(n,"NORM_RECT:norm_rect"),n.v(t),hi(e,n),nu(this,e),this.outputConfidenceMasks&&(de(e,"confidence_masks"),ie(n,"CONFIDENCE_MASKS:confidence_masks"),Ro(this,"confidence_masks"),this.g.ha("confidence_masks",(i,s)=>{this.confidenceMasks=i.map(r=>Po(this,r,!0,!this.l)),vt(this,s)}),this.g.attachEmptyPacketListener("confidence_masks",i=>{this.confidenceMasks=[],vt(this,i)})),this.outputCategoryMask&&(de(e,"category_mask"),ie(n,"CATEGORY_MASK:category_mask"),Ro(this,"category_mask"),this.g.ga("category_mask",(i,s)=>{this.categoryMask=Po(this,i,!1,!this.l),vt(this,s)}),this.g.attachEmptyPacketListener("category_mask",i=>{this.categoryMask=void 0,vt(this,i)})),de(e,"quality_scores"),ie(n,"QUALITY_SCORES:quality_scores"),this.g.attachFloatVectorListener("quality_scores",(i,s)=>{this.qualityScores=i,vt(this,s)}),this.g.attachEmptyPacketListener("quality_scores",i=>{this.categoryMask=void 0,vt(this,i)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};Mn.prototype.getLabels=Mn.prototype.Ra,Mn.prototype.segmentForVideo=Mn.prototype.eb,Mn.prototype.segment=Mn.prototype.segment,Mn.prototype.setOptions=Mn.prototype.v,Mn.createFromModelPath=function(e,t){return oe(Mn,e,{baseOptions:{modelAssetPath:t}})},Mn.createFromModelBuffer=function(e,t){return oe(Mn,e,{baseOptions:{modelAssetBuffer:t}})},Mn.createFromOptions=function(e,t){return oe(Mn,e,t)};var HA={0:0,1:1,2:2,3:3};function Qd(){return mp()?void 0:document.createElement("canvas")}var Fn=class extends Nh{constructor(e,t){super(new FA(e,t)),this.u=new wr,this.delegate="CPU",this.h=0,this.baseOptions=new Be,this.B=this.l=0}C(){return"InteractiveSegmenter"}get i(){return this.g.i}v(e){var t;return this.delegate=((t=e.baseOptions)==null?void 0:t.delegate)??"CPU",super.j(e)}fb(e){if(this.h===0)throw Error("Segmenter is not initialized.");var t;if(this.l!==0&&(this.i._free(this.l),this.l=0),!(t=typeof ImageData<"u"&&e instanceof ImageData))if(typeof e!="object"||e===null)t=!1;else{t=e.data;var n=e.width,i=e.height;t=Number.isInteger(n)&&n>0&&Number.isInteger(i)&&i>0&&(t instanceof Uint8ClampedArray||t instanceof Uint8Array)}if(t)t=e.width,n=e.height,e=e.data;else{if([t,n]=gp(e),typeof OffscreenCanvas<"u")i=new OffscreenCanvas(t,n);else{if(typeof document>"u")throw Error("Canvas is not supported in this environment.");i=document.createElement("canvas")}if(i.width=t,i.height=n,!(i=i.getContext("2d")))throw Error("Canvas 2D context is not supported in this environment.");i.drawImage(e,0,0),e=i.getImageData(0,0,t,n).data}if(!e)throw Error("Unsupported image source or failed to extract image pixels.");i=(function({Wa:r,width:o,height:a}){if(o<=0||a<=0)throw Error(`Invalid image dimensions: ${o}x${a}. Dimensions must be positive.`);if(r%(o*a)!==0)throw Error(`Invalid image dimensions or pixel data length. Pixel data length ${r} is not a multiple of the number of pixels (${o*a}).`);if((r/=o*a)!==4&&r!==3&&r!==1)throw Error(`Invalid image dimensions or pixel data length. Calculated channels: ${r}. Expected 1, 3, or 4.`);return r})({Wa:e.length,width:t,height:n});var s=this.i._malloc(e.length);if(this.i.HEAPU8.set(e,s),this.l=s,!this.i._interactive_segmenter_set_image(this.h,s,t,n,i))throw Error("Failed to set image on native engine.")}segment(e){var h;if(this.h===0)throw Error("Segmenter is not initialized.");var t=(function(d){d=d.map(({isCompleted:f,brushMode:g,point:_})=>{g=HA[g]??0,_=_.map(({x:m,y:M})=>{var A=new gA;return xo(A,1,m),xo(A,2,M),A});var p=new _A;return cf(p,f),Va(p,1,rs(g),0),af(p,2,_),p});var u=new xA;return af(u,1,d),yA(u)})(e);e=this.i._malloc(t.length),this.i.HEAPU8.set(t,e);var n=this.i._malloc(12),i=n+4,s=n+8,r=0,o=this.B++;try{if(this.m)if(this.delegate==="GPU"){var a=this.m;++a.g.T,a.h.set(o,performance.now())}else{var c=this.m;++c.g.P,c.h.set(o,performance.now())}if((r=this.i._interactive_segmenter_segment(this.h,e,t.length,n,i,s))===0)throw Error("Segmentation failed.");(h=this.m)==null||h.za(o);let d=this.i.HEAPU32[n/4],u=this.i.HEAPU32[i/4],f=new Float32Array(this.i.HEAPU8.buffer,r,this.i.HEAPU32[s/4]/4);var l=new Float32Array(f);if(a=d*u,(l instanceof Uint8Array||l instanceof Float32Array)&&l.length!==a)throw Error("Unsupported channel count: "+l.length/a);return new Ze([l],!0,!1,this.g.i.canvas??void 0,this.u,d,u)}finally{e!==0&&this.i._free(e),n!==0&&this.i._free(n),r!==0&&this.i._free(r)}}o(){var n,i;this.h!==0&&((n=this.m)==null||n.xa(),this.i._interactive_segmenter_close(this.h),this.h=0),this.l!==0&&(this.i._free(this.l),this.l=0);var e=new Ih;if(this.delegate==="GPU"){var t=new rp;ki(e,2,xr,t)}else zi(t=new YE,1,4),ki(e,1,xr,t);if(Nt(this.baseOptions,0,3,e),e=rA(this.baseOptions),t=this.i._malloc(e.length),this.i.HEAPU8.set(e,t),this.h=this.i._interactive_segmenter_create(t,e.length),this.i._free(t),this.h===0)throw Error("Failed to create native InteractiveSegmenter engine.");(i=this.m)==null||i.ya()}close(){this.h!==0&&(this.i._interactive_segmenter_close(this.h),this.h=0),this.l!==0&&(this.i._free(this.l),this.l=0),this.u.close(),super.close()}};Fn.prototype.close=Fn.prototype.close,Fn.prototype.segment=Fn.prototype.segment,Fn.prototype.setImage=Fn.prototype.fb,Fn.prototype.setOptions=Fn.prototype.v,Fn.createFromModelPath=function(e,t){return ph(Fn,Qd(),e,{baseOptions:{modelAssetPath:t}})},Fn.createFromModelBuffer=function(e,t){return ph(Fn,Qd(),e,{baseOptions:{modelAssetBuffer:t}})},Fn.createFromOptions=function(e,t){var n=t.canvas??Qd();return ph(Fn,n,e,t)};var Af=class{constructor(e,t,n){this.confidenceMasks=e,this.categoryMask=t,this.qualityScores=n}close(){var e,t;(e=this.confidenceMasks)==null||e.forEach(n=>{n.close()}),(t=this.categoryMask)==null||t.close()}};Af.prototype.close=Af.prototype.close;var Ni=class extends jn{constructor(e,t){super(new Ei(e,t),"image_in","norm_rect_in",!1),this.outputCategoryMask=!1,this.outputConfidenceMasks=!0,this.h=new fp,this.u=new dx,Nt(this.h,0,3,this.u),Nt(e=this.h,0,1,t=new Be)}C(){return"InteractiveSegmenterLegacy"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){return"outputCategoryMask"in e&&(this.outputCategoryMask=e.outputCategoryMask??!1),"outputConfidenceMasks"in e&&(this.outputConfidenceMasks=e.outputConfidenceMasks??!0),super.j(e)}segment(e,t,n,i){var s=typeof n!="function"?n:{};if(this.l=typeof n=="function"?n:i,this.qualityScores=this.categoryMask=this.confidenceMasks=void 0,n=this.I+1,i=new mx,t.keypoint&&t.scribble)throw Error("Cannot provide both keypoint and scribble.");if(t.keypoint){var r=new Zd;cf(r,!0),xo(r,1,t.keypoint.x),xo(r,2,t.keypoint.y),ki(i,1,pf,r)}else{if(!t.scribble)throw Error("Must provide either a keypoint or a scribble.");{let a=new vA;for(r of t.scribble)cf(t=new Zd,!0),xo(t,1,r.x),xo(t,2,r.y),Ua(a,1,Zd,t);ki(i,2,pf,a)}}this.g.addProtoToStream(i.g(),"mediapipe.tasks.vision.interactive_segmenter_legacy.proto.RegionOfInterest","roi_in",n),Ai(this,e,s);t:{try{let a=new Af(this.confidenceMasks,this.categoryMask,this.qualityScores);if(!this.l){var o=a;break t}this.l(a)}finally{iu(this)}o=void 0}return o}o(){var e=new Qn;Oe(e,"image_in"),Oe(e,"roi_in"),Oe(e,"norm_rect_in");var t=new Jn;Hi(t,px,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.interactive_segmenter_legacy.InteractiveSegmenterGraphV2"),Le(n,"IMAGE:image_in"),Le(n,"ROI:roi_in"),Le(n,"NORM_RECT:norm_rect_in"),n.v(t),hi(e,n),nu(this,e),this.outputConfidenceMasks&&(de(e,"confidence_masks"),ie(n,"CONFIDENCE_MASKS:confidence_masks"),Ro(this,"confidence_masks"),this.g.ha("confidence_masks",(i,s)=>{this.confidenceMasks=i.map(r=>Po(this,r,!0,!this.l)),vt(this,s)}),this.g.attachEmptyPacketListener("confidence_masks",i=>{this.confidenceMasks=[],vt(this,i)})),this.outputCategoryMask&&(de(e,"category_mask"),ie(n,"CATEGORY_MASK:category_mask"),Ro(this,"category_mask"),this.g.ga("category_mask",(i,s)=>{this.categoryMask=Po(this,i,!1,!this.l),vt(this,s)}),this.g.attachEmptyPacketListener("category_mask",i=>{this.categoryMask=void 0,vt(this,i)})),de(e,"quality_scores"),ie(n,"QUALITY_SCORES:quality_scores"),this.g.attachFloatVectorListener("quality_scores",(i,s)=>{this.qualityScores=i,vt(this,s)}),this.g.attachEmptyPacketListener("quality_scores",i=>{this.categoryMask=void 0,vt(this,i)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};Ni.prototype.segment=Ni.prototype.segment,Ni.prototype.setOptions=Ni.prototype.v,Ni.createFromModelPath=function(e,t){return oe(Ni,e,{baseOptions:{modelAssetPath:t}})},Ni.createFromModelBuffer=function(e,t){return oe(Ni,e,{baseOptions:{modelAssetBuffer:t}})},Ni.createFromOptions=function(e,t){return oe(Ni,e,t)};var oi=class extends jn{constructor(e,t){super(new Ei(e,t),"input_frame_gpu","norm_rect",!1),this.l={detections:[]},Nt(e=this.h=new gx,0,1,t=new Be)}C(){return"ObjectDetector"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){return e.displayNamesLocale!==void 0?Vt(this.h,2,ss(e.displayNamesLocale)):"displayNamesLocale"in e&&Vt(this.h,2),e.maxResults!==void 0?zi(this.h,3,e.maxResults):"maxResults"in e&&Vt(this.h,3),e.scoreThreshold!==void 0?Dt(this.h,4,e.scoreThreshold):"scoreThreshold"in e&&Vt(this.h,4),e.categoryAllowlist!==void 0?Mh(this.h,5,e.categoryAllowlist):"categoryAllowlist"in e&&Vt(this.h,5),e.categoryDenylist!==void 0?Mh(this.h,6,e.categoryDenylist):"categoryDenylist"in e&&Vt(this.h,6),this.j(e)}G(e,t){return this.l={detections:[]},Ai(this,e,t),this.l}H(e,t,n){return this.l={detections:[]},Xi(this,e,n,t),this.l}o(){var e=new Qn;Oe(e,"input_frame_gpu"),Oe(e,"norm_rect"),de(e,"detections");var t=new Jn;Hi(t,SA,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.ObjectDetectorGraph"),Le(n,"IMAGE:input_frame_gpu"),Le(n,"NORM_RECT:norm_rect"),ie(n,"DETECTIONS:detections"),n.v(t),hi(e,n),this.g.attachProtoVectorListener("detections",(i,s)=>{for(let r of i)i=q1(r),this.l.detections.push(yx(i));vt(this,s)}),this.g.attachEmptyPacketListener("detections",i=>{vt(this,i)}),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};oi.prototype.detectForVideo=oi.prototype.H,oi.prototype.detect=oi.prototype.G,oi.prototype.setOptions=oi.prototype.v,oi.createFromModelPath=async function(e,t){return oe(oi,e,{baseOptions:{modelAssetPath:t}})},oi.createFromModelBuffer=function(e,t){return oe(oi,e,{baseOptions:{modelAssetBuffer:t}})},oi.createFromOptions=function(e,t){return oe(oi,e,t)};var Tf=class{constructor(e,t,n){this.landmarks=e,this.worldLandmarks=t,this.segmentationMasks=n}close(){var e;(e=this.segmentationMasks)==null||e.forEach(t=>{t.close()})}};function x_(e){e.landmarks=[],e.worldLandmarks=[],e.segmentationMasks=void 0}function y_(e){try{let t=new Tf(e.landmarks,e.worldLandmarks,e.segmentationMasks);if(!e.u)return t;e.u(t)}finally{iu(e)}}Tf.prototype.close=Tf.prototype.close;var On=class extends jn{constructor(e,t){super(new Ei(e,t),"image_in","norm_rect",!1),this.landmarks=[],this.worldLandmarks=[],this.outputSegmentationMasks=!1,Nt(e=this.h=new _x,0,1,t=new Be),this.B=new cx,Nt(this.h,0,3,this.B),this.l=new ax,Nt(this.h,0,2,this.l),zi(this.l,4,1),Dt(this.l,2,.5),Dt(this.B,2,.5),Dt(this.h,4,.5)}C(){return"PoseLandmarker"}get baseOptions(){return le(this.h,Be,1)}set baseOptions(e){Nt(this.h,0,1,e)}v(e){return"numPoses"in e&&zi(this.l,4,e.numPoses??1),"minPoseDetectionConfidence"in e&&Dt(this.l,2,e.minPoseDetectionConfidence??.5),"minTrackingConfidence"in e&&Dt(this.h,4,e.minTrackingConfidence??.5),"minPosePresenceConfidence"in e&&Dt(this.B,2,e.minPosePresenceConfidence??.5),"outputSegmentationMasks"in e&&(this.outputSegmentationMasks=e.outputSegmentationMasks??!1),this.j(e)}G(e,t,n){var i=typeof t!="function"?t:{};return this.u=typeof t=="function"?t:n,x_(this),Ai(this,e,i),y_(this)}H(e,t,n,i){var s=typeof n!="function"?n:{};return this.u=typeof n=="function"?n:i,x_(this),Xi(this,e,s,t),y_(this)}o(){var e=new Qn;Oe(e,"image_in"),Oe(e,"norm_rect"),de(e,"normalized_landmarks"),de(e,"world_landmarks"),de(e,"segmentation_masks");var t=new Jn;Hi(t,MA,this.h);var n=new kn;Zn(n,2,"mediapipe.tasks.vision.pose_landmarker.PoseLandmarkerGraph"),Le(n,"IMAGE:image_in"),Le(n,"NORM_RECT:norm_rect"),ie(n,"NORM_LANDMARKS:normalized_landmarks"),ie(n,"WORLD_LANDMARKS:world_landmarks"),n.v(t),hi(e,n),nu(this,e),this.g.attachProtoVectorListener("normalized_landmarks",(i,s)=>{this.landmarks=[];for(let r of i)i=qa(r),this.landmarks.push(eu(i));vt(this,s)}),this.g.attachEmptyPacketListener("normalized_landmarks",i=>{this.landmarks=[],vt(this,i)}),this.g.attachProtoVectorListener("world_landmarks",(i,s)=>{this.worldLandmarks=[];for(let r of i)i=vo(r),this.worldLandmarks.push(Pa(i));vt(this,s)}),this.g.attachEmptyPacketListener("world_landmarks",i=>{this.worldLandmarks=[],vt(this,i)}),this.outputSegmentationMasks&&(ie(n,"SEGMENTATION_MASK:segmentation_masks"),Ro(this,"segmentation_masks"),this.g.ha("segmentation_masks",(i,s)=>{this.segmentationMasks=i.map(r=>Po(this,r,!0,!this.u)),vt(this,s)}),this.g.attachEmptyPacketListener("segmentation_masks",i=>{this.segmentationMasks=[],vt(this,i)})),e=e.g(),this.setGraph(new Uint8Array(e),!0)}};On.prototype.detectForVideo=On.prototype.H,On.prototype.detect=On.prototype.G,On.prototype.setOptions=On.prototype.v,On.createFromModelPath=function(e,t){return oe(On,e,{baseOptions:{modelAssetPath:t}})},On.createFromModelBuffer=function(e,t){return oe(On,e,{baseOptions:{modelAssetBuffer:t}})},On.createFromOptions=function(e,t){return oe(On,e,t)},On.POSE_CONNECTIONS=Fx,Re("module$exports$google3$third_party$mediapipe$tasks$web$vision$pose_landmarker$pose_landmarker.PoseLandmarker.POSE_CONNECTIONS",On.POSE_CONNECTIONS);var au={BACKGROUND:0,HAIR:1,BODY_SKIN:2,FACE_SKIN:3,CLOTHES:4,OTHERS:5},Za=null,ou=null,Ox=Promise.resolve();function Bx(e){Za=e.endsWith("/")?e:`${e}/`}function WA(){if(!ou){if(!Za)return Promise.reject(new Error("segmentation not configured"));ou=Mn.createFromOptions({wasmLoaderPath:`${Za}vision_wasm_internal.js`,wasmBinaryPath:`${Za}vision_wasm_internal.wasm`},{baseOptions:{modelAssetPath:`${Za}selfie_multiclass_256x256.tflite`,delegate:"CPU"},runningMode:"IMAGE",outputCategoryMask:!0,outputConfidenceMasks:!1}).catch(e=>{throw ou=null,e})}return ou}function kx(e){let t=Ox.then(async()=>{try{let i=(await WA()).segment(e);try{let s=i.categoryMask;return!s||s.width!==e.width||s.height!==e.height?null:s.getAsUint8Array().slice()}finally{i.close()}}catch(n){return console.warn("[tryon] segmentation unavailable:",n&&n.message),null}});return Ox=t.catch(()=>null),t}var XA=768,Cp=/[?&]demo/.test(typeof location>"u"?"":location.search),zx=48,cu=new Map;function Vx(e,t,{anisotropy:n=4,segment:i=!0}={}){let s=`${e}|${t?t.join(","):""}|${i?1:0}`;return cu.has(s)||cu.set(s,$A(e,t,i).then(r=>{let o=l=>{let h=new tr(l);return h.colorSpace=ln,h.anisotropy=n,h.wrapS=Hn,h.wrapT=Hn,h.generateMipmaps=!0,h.minFilter=Pi,h},a=r.canvas?o(r.canvas):null,c=r.canvas?o(iT(r.canvas)):null;return r.debug&&console.log("[tryon] texture",e,r.source,JSON.stringify(r.debug)),{texture:a,backTexture:c,color:r.color,runs:r.runs,source:r.source}}).catch(r=>{throw cu.delete(s),r})),cu.get(s)}function YA(e){return new Promise((t,n)=>{let i=new Image;i.decoding="async",i.onload=()=>t(i),i.onerror=()=>n(new Error(`\u56FE\u7247\u52A0\u8F7D\u5931\u8D25\uFF1A${e}`)),i.src=e})}async function $A(e,t,n){let i=await YA(e),s=Math.min(1,XA/Math.max(i.naturalWidth,i.naturalHeight)),r=Math.max(8,Math.round(i.naturalWidth*s)),o=Math.max(8,Math.round(i.naturalHeight*s)),a=document.createElement("canvas");a.width=r,a.height=o;let c=a.getContext("2d",{willReadFrequently:!0});c.drawImage(i,0,0,r,o);let l=c.getImageData(0,0,r,o),h=l.data,d=qA(t,r,o),u=null;if(n){let A=await kx(a);A&&(u=KA(A,r,o,d))}let f=Cp?{seg:u&&{ok:!!u.mask,person:u.person,stats:u.stats}}:null,g=null,_="color";if(u&&u.mask&&(Rp(u.mask,r,o),Rp(u.mask,r,o)),u&&u.mask&&u.person?(g=u.mask,_="segmentation"):(g=ZA(h,r,o,d),g?_="background":u&&u.mask&&(g=u.mask,_="segmentation")),!g)return{canvas:null,color:wp(Gx(h,r,o,d)),runs:null,source:_,debug:f};JA(g,r,o);let p=QA(g,r,o);if(!p)return{canvas:null,color:wp(Gx(h,r,o,d)),runs:null,source:"color"};let m=tT(h,g,r,o);eT(h,g,r,o,p),c.putImageData(l,0,0);let M=document.createElement("canvas");return M.width=p.w,M.height=p.h,M.getContext("2d").drawImage(a,p.x,p.y,p.w,p.h,0,0,p.w,p.h),{canvas:M,color:wp(m),runs:nT(g,r,p),source:_,debug:f}}function qA(e,t,n){if(Array.isArray(e)&&e.length===4&&e[2]-e[0]>.05&&e[3]-e[1]>.05){let s=Math.max(0,Math.floor((e[0]-.03)*t)),r=Math.max(0,Math.floor((e[1]-.03)*n)),o=Math.min(t,Math.ceil((e[2]+.03)*t)),a=Math.min(n,Math.ceil((e[3]+.03)*n));return{x0:s,y0:r,x1:o,y1:a,given:!0}}return{x0:0,y0:0,x1:t,y1:n,given:!1}}function KA(e,t,n,i){let s=0,r=0,o=new Uint8Array(t*n);for(let l=0;l<n;l++)for(let h=0;h<t;h++){let d=l*t+h,u=e[d];(u===au.BODY_SKIN||u===au.FACE_SKIN)&&s++,u===au.CLOTHES&&h>=i.x0&&h<i.x1&&l>=i.y0&&l<i.y1&&(o[d]=1,r++)}let a=(i.x1-i.x0)*(i.y1-i.y0);return{mask:r>=t*n*.02&&r>=a*.12?o:null,person:s>=t*n*.004,stats:{person:s/(t*n),clothes:r/(t*n)}}}function ZA(e,t,n,i){let{x0:s,y0:r,x1:o,y1:a}=i,c=o-s,l=a-r,h=[],d=(_,p)=>{let m=(p*t+_)*4;return[e[m],e[m+1],e[m+2]]};for(let _=s;_<o;_+=2)h.push(d(_,r),d(_,a-1));for(let _=r;_<a;_+=2)h.push(d(s,_),d(o-1,_));let u=Ip(h),f=Math.sqrt(h.reduce((_,p)=>_+sT(p,u),0)/h.length);if(Cp&&console.log("[tryon] plain background spread",f.toFixed(1),u.join(",")),f>=40)return null;let g=[Math.min(64,Math.max(26,20+f*1.4)),Math.max(12,8+f*2),Math.max(7,4+f*1.5)];for(let _ of g){let p=jA(e,t,n,i,u,_*_);if(p)return p}return null}function jA(e,t,n,i,s,r){let{x0:o,y0:a,x1:c,y1:l}=i,h=c-o,d=l-a,u=new Uint8Array(t*n),f=new Int32Array(h*d),g=0,_=0,p=(b,w)=>{let y=w*t+b;if(u[y])return;let T=y*4;(e[T]-s[0])**2+(e[T+1]-s[1])**2+(e[T+2]-s[2])**2<r&&(u[y]=1,f[_++]=y)};for(let b=o;b<c;b++)p(b,a),p(b,l-1);for(let b=a;b<l;b++)p(o,b),p(c-1,b);for(;g<_;){let b=f[g++],w=b%t,y=b/t|0;w>o&&p(w-1,y),w<c-1&&p(w+1,y),y>a&&p(w,y-1),y<l-1&&p(w,y+1)}let m=0,M=0;for(let b=a+Math.floor(d*.2);b<a+d*.8;b+=2)for(let w=o+Math.floor(h*.3);w<o+h*.7;w+=2)M++,u[b*t+w]&&m++;let A=new Uint8Array(t*n),v=0;for(let b=a;b<l;b++)for(let w=o;w<c;w++){let y=b*t+w;u[y]||(A[y]=1,v++)}let E=v/(h*d);return Cp&&console.log("[tryon] plain background tol",Math.sqrt(r).toFixed(0),"ratio",E.toFixed(2),"center",(m/Math.max(1,M)).toFixed(2)),M>0&&m/M>.2||E<.08||E>.97?null:(Rp(A,t,n),A)}function JA(e,t,n){let i=t*n,s=new Int32Array(i).fill(-1),r=[],o=new Int32Array(i),a=(d,u,f)=>{let g=0;o[g++]=d,s[d]=f;let _=0,p=!1,m=[];for(;g>0;){let M=o[--g];_++,m.push(M);let A=M%t,v=M/t|0;(A===0||v===0||A===t-1||v===n-1)&&(p=!0);let E=[A>0?M-1:-1,A<t-1?M+1:-1,v>0?M-t:-1,v<n-1?M+t:-1];for(let b of E)b>=0&&s[b]===-1&&e[b]===u&&(s[b]=f,o[g++]=b)}return{size:_,touchesBorder:p,members:m}},c=[];for(let d=0;d<i;d++)e[d]===1&&s[d]===-1&&c.push(a(d,1,c.length));if(!c.length)return;let l=Math.max(...c.map(d=>d.size)),h=0;for(let d of c)d.size<l*.08?d.members.forEach(u=>e[u]=0):h+=d.size,r.push(d.size);s.fill(-1);for(let d=0;d<i;d++)if(e[d]===0&&s[d]===-1){let u=a(d,0,0);!u.touchesBorder&&u.size<h*.03&&u.members.forEach(f=>e[f]=1)}}function QA(e,t,n){let i=t,s=n,r=-1,o=-1;for(let h=0;h<n;h++)for(let d=0;d<t;d++)e[h*t+d]&&(d<i&&(i=d),d>r&&(r=d),h<s&&(s=h),h>o&&(o=h));if(r<0||r-i<8||o-s<8)return null;let a=2,c=Math.max(0,i-a),l=Math.max(0,s-a);return{x:c,y:l,w:Math.min(t,r+a+1)-c,h:Math.min(n,o+a+1)-l}}function tT(e,t,n,i){let s=[],r=Math.max(1,Math.floor(Math.sqrt(n*i/2e4)));for(let o=0;o<i;o+=r)for(let a=0;a<n;a+=r){let c=o*n+a;t[c]&&s.push([e[c*4],e[c*4+1],e[c*4+2]])}return s.length?Ip(s):[150,150,150]}function Gx(e,t,n,i){let s=[],r=i.x1-i.x0,o=i.y1-i.y0;for(let a=i.y0+Math.floor(o*.3);a<i.y0+o*.7;a+=2)for(let c=i.x0+Math.floor(r*.3);c<i.x0+r*.7;c+=2){let l=(a*t+c)*4;s.push([e[l],e[l+1],e[l+2]])}return s.length?Ip(s):[150,150,150]}function eT(e,t,n,i,s){let{x:r,y:o,w:a,h:c}=s,l=new Uint8Array(n*i),h=new Int32Array(a*c),d=0,u=0;for(let g=o;g<o+c;g++)for(let _=r;_<r+a;_++){let p=g*n+_;t[p]&&(l[p]=1,h[u++]=p)}for(;d<u;){let g=h[d++],_=g%n,p=g/n|0,m=[_>r?g-1:-1,_<r+a-1?g+1:-1,p>o?g-n:-1,p<o+c-1?g+n:-1];for(let M of m)M<0||l[M]||(l[M]=1,e[M*4]=e[g*4],e[M*4+1]=e[g*4+1],e[M*4+2]=e[g*4+2],h[u++]=M)}let f=4;for(let g=0;g<2;g++){let _=e.slice();for(let p=o;p<o+c;p++)for(let m=r;m<r+a;m++){let M=p*n+m;if(t[M])continue;let A=0,v=0,E=0,b=0;for(let w=-f;w<=f;w++){let y=g===0?m+w:m,T=g===0?p:p+w;if(y<r||y>=r+a||T<o||T>=o+c)continue;let C=(T*n+y)*4;A+=_[C],v+=_[C+1],E+=_[C+2],b++}e[M*4]=A/b,e[M*4+1]=v/b,e[M*4+2]=E/b}}}function nT(e,t,n){let i=[],{x:s,y:r,w:o,h:a}=n,c=Math.max(2,Math.round(o*.04)),l=Math.max(1,Math.round(o*.02));for(let h=0;h<zx;h++){let d=r+Math.min(a-1,Math.round((1-(h+.5)/zx)*(a-1))),u=[],f=-1,g=0;for(let _=s;_<s+o;_++)if(e[d*t+_]===1)f<0&&(f=_),g=0;else if(f>=0&&(g++,g>l)){let m=_-g;m-f+1>=c&&u.push([f,m]),f=-1,g=0}f>=0&&u.push([f,s+o-1-g]),i.push(u.filter(([_,p])=>p-_+1>=c).sort((_,p)=>p[1]-p[0]-(_[1]-_[0])).slice(0,2).sort((_,p)=>_[0]-p[0]).map(([_,p])=>[(_-s)/o,(p-s+1)/o]))}return i}function iT(e){let t=e.width,n=e.height,i=document.createElement("canvas");i.width=t,i.height=n;let s=i.getContext("2d",{willReadFrequently:!0});s.drawImage(e,0,0);let r=s.getImageData(0,0,t,n),o=r.data,a=Math.max(2,Math.round(t*.12)),c=new Float32Array(t*3);for(let l=0;l<3;l++)for(let h=0;h<n;h++){for(let d=0;d<t;d++){let u=(h*t+d)*4;c[d*3]=o[u],c[d*3+1]=o[u+1],c[d*3+2]=o[u+2]}for(let d=0;d<t;d++){let u=0,f=0,g=0,_=0;for(let m=Math.max(0,d-a);m<=Math.min(t-1,d+a);m++)u+=c[m*3],f+=c[m*3+1],g+=c[m*3+2],_++;let p=(h*t+d)*4;o[p]=u/_,o[p+1]=f/_,o[p+2]=g/_}}return s.putImageData(r,0,0),i}function Rp(e,t,n){let i=e.slice();for(let s=0;s<n;s++)for(let r=0;r<t;r++){let o=s*t+r;i[o]&&(r>0&&!i[o-1]||r<t-1&&!i[o+1]||s>0&&!i[o-t]||s<n-1&&!i[o+t])&&(e[o]=0)}}function sT(e,t){return(e[0]-t[0])**2+(e[1]-t[1])**2+(e[2]-t[2])**2}function Ip(e){let t=n=>{let i=e.map(s=>s[n]).sort((s,r)=>s-r);return i[i.length>>1]??128};return[t(0),t(1),t(2)]}function wp([e,t,n]){return"#"+[e,t,n].map(i=>Math.round(i).toString(16).padStart(2,"0")).join("")}var lu=window.AndroidTryOn||null,Xx=document.currentScript&&document.currentScript.src||location.href,rT=new URL("body",Xx).href;Bx(new URL("mediapipe/",Xx).href);var oT=new Set(["SHOES","HAT"]);function Rr(e,t){try{if(lu&&typeof lu[e]=="function"){lu[e](t===void 0?"":typeof t=="string"?t:JSON.stringify(t));return}}catch{}e==="onError"?console.error("[tryon]",t):console.log("[tryon]",e,t??"")}var aT=new Set(["TOP","OUTERWEAR","DRESS","SKIRT","PANTS","SHORTS","SHOES","HAT"]),Pp=class{constructor(t,n){this.factory=n,this.container=t,this.renderer=new Xl({antialias:!0,preserveDrawingBuffer:!0,powerPreference:"high-performance"}),this.renderer.setPixelRatio(Math.min(window.devicePixelRatio||1,2)),this.renderer.outputColorSpace=ln,this.renderer.toneMapping=la,this.renderer.toneMappingExposure=1.05,t.appendChild(this.renderer.domElement),this.scene=new Jo,this.scene.background=new Ft("#f4efea"),this.camera=new yn(30,1,.05,30),this.controls=new Kl(this.camera,this.renderer.domElement),this.controls.enableDamping=!0,this.controls.dampingFactor=.08,this.controls.enablePan=!1,this.controls.minPolarAngle=Ns.degToRad(35),this.controls.maxPolarAngle=Ns.degToRad(100),this.controls.rotateSpeed=.8,this.controls.autoRotateSpeed=1.6,this.setupLights(),this.ground=this.createGround(),this.scene.add(this.ground),this.bodyGroup=new hn,this.garmentGroup=new hn,this.scene.add(this.bodyGroup,this.garmentGroup),this.skinMaterial=new nr({color:"#e9cdb8",roughness:.62,metalness:0,sheen:.25,sheenRoughness:.8,sheenColor:new Ft("#ffe6d6")}),this.body=null,this.bodyKey="",this.garmentKey="",this.version=0,this.dirty=!0,this.viewAnim=null,this.resize(),window.addEventListener("resize",()=>this.resize()),window.ResizeObserver&&new ResizeObserver(()=>this.resize()).observe(t),this.controls.addEventListener("change",()=>this.dirty=!0),this.renderer.setAnimationLoop(()=>this.tick())}setupLights(){let t=new ra("#ffffff","#c8bfb6",1.15),n=new ir("#ffffff",1.9);n.position.set(1.6,3.2,2.6);let i=new ir("#f3f6ff",.7);i.position.set(-2.4,1.6,1.2);let s=new ir("#ffffff",.9);s.position.set(0,2.4,-3),this.scene.add(t,n,i,s)}createGround(){let n=document.createElement("canvas");n.width=256,n.height=256;let i=n.getContext("2d"),s=i.createRadialGradient(256/2,256/2,0,256/2,256/2,256/2);s.addColorStop(0,"rgba(0,0,0,0.32)"),s.addColorStop(.45,"rgba(0,0,0,0.12)"),s.addColorStop(1,"rgba(0,0,0,0)"),i.fillStyle=s,i.fillRect(0,0,256,256);let r=new tr(n),o=new Fe(new er(1.2,1.2),new Qs({map:r,transparent:!0,depthWrite:!1}));return o.rotation.x=-Math.PI/2,o.position.y=.001,o.scale.set(1,.7,1),o}resize(){let t=this.container.clientWidth||window.innerWidth,n=this.container.clientHeight||window.innerHeight;!t||!n||(this.renderer.setSize(t,n,!1),this.camera.aspect=t/n,this.camera.updateProjectionMatrix(),this.dirty=!0)}tick(){let t=performance.now();if(this.viewAnim){let i=this.viewAnim,s=Math.min(1,(t-i.start)/i.duration),r=s<.5?2*s*s:1-(-2*s+2)**2/2,o=i.from+(i.to-i.from)*r;this.placeCamera(o,i.distance),s>=1&&(this.viewAnim=null),this.dirty=!0}(this.controls.update()||this.dirty||this.controls.autoRotate)&&(this.renderer.render(this.scene,this.camera),this.dirty=!1)}frameBody(t){let n=this.body?this.body.height:1.6;this.target=new k(0,n*.5,0);let i=Ns.degToRad(this.camera.fov),s=n*.55/Math.tan(i/2),r=n*.3/(Math.tan(i/2)*Math.max(this.camera.aspect,.3));this.distance=Math.max(s,r),this.controls.target.copy(this.target),this.controls.minDistance=this.distance*.35,this.controls.maxDistance=this.distance*1.6,t&&this.placeCamera(0,this.distance),this.dirty=!0}placeCamera(t,n){let i=Ns.degToRad(4);this.camera.position.set(this.target.x+n*Math.sin(t)*Math.cos(i),this.target.y+n*Math.sin(i),this.target.z+n*Math.cos(t)*Math.cos(i)),this.camera.lookAt(this.target)}setView(t){if(!this.target)return;let n={front:0,side:Math.PI/2,back:Math.PI,three:Math.PI/5}[t]??0,i=this.camera.position.clone().sub(this.target),s=Math.atan2(i.x,i.z);for(;n-s>Math.PI;)s+=Math.PI*2;for(;n-s<-Math.PI;)s-=Math.PI*2;this.viewAnim={from:s,to:n,start:performance.now(),duration:450,distance:Math.min(i.length(),this.distance)}}resetView(){this.frameBody(!0)}debugFocus(t,n){let i=this.body?this.body.height:1.6;this.target.set(0,i*t,0),this.controls.target.copy(this.target),this.controls.minDistance=.05,this.placeCamera(0,this.distance/n),this.dirty=!0}setAutoRotate(t){this.controls.autoRotate=!!t,this.dirty=!0}setTheme(t){t&&(t.background&&(this.scene.background=new Ft(t.background)),this.ground.material.opacity=t.dark?.55:1,this.dirty=!0)}async setState(t){let n=typeof t=="string"?JSON.parse(t):t||{},i=++this.version;this.setTheme(n.theme),n.autoRotate!==void 0&&this.setAutoRotate(n.autoRotate);let s=(n.garments||[]).filter(g=>g&&aT.has(g.type)),r=n.body||{},o=j0(s),a=JSON.stringify(r)+"|"+o.toFixed(3),c=JSON.stringify(s),l=a!==this.bodyKey;if(!l&&c===this.garmentKey){Rr("onRendered",{garments:this.garmentGroup.children.length});return}let h=this.renderer.capabilities.getMaxAnisotropy(),d=await Promise.all(s.map(g=>g.imageUrl?Vx(g.imageUrl,g.bbox,{anisotropy:h,segment:!oT.has(g.type)}).catch(_=>(Rr("onError",_.message),null)):Promise.resolve(null)));if(i!==this.version)return;let u=performance.now();if(l){this.bodyKey=a;let g=this.body;this.body=this.factory.create(r,{clearance:o}),this.skinMaterial.color.set(r.skinColor||"#e9cdb8"),Hx(this.bodyGroup,!1),this.bodyGroup.add(new Fe(this.body.geometry("body"),this.skinMaterial)),this.bodyGroup.add(new Fe(this.body.geometry("eyes"),this.skinMaterial)),g&&g.dispose(),this.frameBody(!this.target)}let f=performance.now();this.garmentKey=c,Hx(this.garmentGroup,!0),this.garmentGroup.add(J0(this.body,s,d)),this.dirty=!0,Rr("onRendered",{garments:s.length,bodyMs:Math.round(f-u),garmentMs:Math.round(performance.now()-f)})}snapshot(){this.renderer.render(this.scene,this.camera);let t=this.renderer.domElement.toDataURL("image/jpeg",.92);return Rr("onSnapshot",t),t}};function Hx(e,t){e.traverse(n=>{n.isMesh&&(n.geometry.dispose(),t&&(Array.isArray(n.material)?n.material:[n.material]).forEach(i=>i.dispose()))}),e.clear()}async function Wx(){let e=document.getElementById("app"),t;try{if(!document.createElement("canvas").getContext("webgl2"))throw new Error("webgl2-unavailable");let i=await Zl.load(rT);t=new Pp(e,i)}catch(n){let i=n.message==="webgl2-unavailable"?"\u5F53\u524D\u8BBE\u5907\u7684 WebView \u4E0D\u652F\u6301 WebGL 2\uFF0C\u65E0\u6CD5\u663E\u793A 3D \u8BD5\u7A7F":`3D \u573A\u666F\u521D\u59CB\u5316\u5931\u8D25\uFF1A${n.message}`;Rr("onError",i),e.innerHTML=`<p style="font:14px sans-serif;color:#888;text-align:center;margin-top:40vh">${i}</p>`;return}if(window.WardrobeTryOn={setState:n=>t.setState(n).catch(i=>Rr("onError",i.message||String(i))),setView:n=>t.setView(n),resetView:()=>t.resetView(),setAutoRotate:n=>t.setAutoRotate(n),snapshot:()=>t.snapshot()},Rr("onReady"),!lu&&/[?&]demo/.test(location.search)&&window.__TRYON_DEMO__){let n=new URLSearchParams(location.search);window.__scene=t,window.WardrobeTryOn.setState(window.__TRYON_DEMO__).then(()=>{let i=parseFloat(n.get("focus")),s=parseFloat(n.get("zoom"));i>0&&s>0&&t.debugFocus(i,s)})}}document.readyState==="loading"?document.addEventListener("DOMContentLoaded",Wx):Wx();})();
/*! Bundled license information:

three/build/three.core.js:
three/build/three.module.js:
  (**
   * @license
   * Copyright 2010-2026 Three.js Authors
   * SPDX-License-Identifier: MIT
   *)
*/
