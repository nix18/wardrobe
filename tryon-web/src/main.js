// 3D 试穿场景入口。对外暴露 window.WardrobeTryOn：
//   setState(state)  更新人体与衣物（JSON 对象或字符串）
//   setView(name)    'front' | 'side' | 'back'
//   resetView()
//   setAutoRotate(on)
//   snapshot()       通过桥接回调 onSnapshot(dataUrl)
// 与 Android 的通信使用 JavascriptInterface（window.AndroidTryOn），桌面浏览器中会退化为 console 日志。
import * as THREE from 'three';
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js';
import { buildMannequin, createBodyShape } from './body.js';
import { buildGarment } from './garments.js';
import { loadGarmentTexture } from './textures.js';

const bridge = window.AndroidTryOn || null;

function notify(method, payload) {
  try {
    if (bridge && typeof bridge[method] === 'function') {
      bridge[method](payload === undefined ? '' : typeof payload === 'string' ? payload : JSON.stringify(payload));
      return;
    }
  } catch (e) {
    // ignore
  }
  if (method === 'onError') console.error('[tryon]', payload);
  else console.log('[tryon]', method, payload ?? '');
}

/** 衣物绘制顺序：内层 → 外层 */
const LAYER_ORDER = { PANTS: 0, SHORTS: 0, SKIRT: 0, SHOES: 0, TOP: 1, DRESS: 1, HAT: 2, OUTERWEAR: 3 };

class TryOnScene {
  constructor(container) {
    this.container = container;
    this.renderer = new THREE.WebGLRenderer({ antialias: true, preserveDrawingBuffer: true, powerPreference: 'high-performance' });
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    this.renderer.outputColorSpace = THREE.SRGBColorSpace;
    this.renderer.toneMapping = THREE.ACESFilmicToneMapping;
    this.renderer.toneMappingExposure = 1.05;
    container.appendChild(this.renderer.domElement);

    this.scene = new THREE.Scene();
    this.scene.background = new THREE.Color('#f4efea');
    this.camera = new THREE.PerspectiveCamera(30, 1, 0.05, 30);
    this.controls = new OrbitControls(this.camera, this.renderer.domElement);
    this.controls.enableDamping = true;
    this.controls.dampingFactor = 0.08;
    this.controls.enablePan = false;
    this.controls.minPolarAngle = THREE.MathUtils.degToRad(35);
    this.controls.maxPolarAngle = THREE.MathUtils.degToRad(100);
    this.controls.rotateSpeed = 0.8;
    this.controls.autoRotateSpeed = 1.6;

    this.setupLights();
    this.ground = this.createGround();
    this.scene.add(this.ground);

    this.bodyGroup = new THREE.Group();
    this.garmentGroup = new THREE.Group();
    this.scene.add(this.bodyGroup, this.garmentGroup);

    this.skinMaterial = new THREE.MeshStandardMaterial({ color: '#e9cdb8', roughness: 0.55, metalness: 0 });
    this.shape = null;
    this.bodyKey = '';
    this.garmentKey = '';
    this.version = 0;
    this.dirty = true;
    this.viewAnim = null;

    this.resize();
    window.addEventListener('resize', () => this.resize());
    if (window.ResizeObserver) new ResizeObserver(() => this.resize()).observe(container);
    this.controls.addEventListener('change', () => (this.dirty = true));
    this.renderer.setAnimationLoop(() => this.tick());
  }

  setupLights() {
    const hemi = new THREE.HemisphereLight('#ffffff', '#c8bfb6', 1.15);
    const key = new THREE.DirectionalLight('#ffffff', 1.9);
    key.position.set(1.6, 3.2, 2.6);
    const fill = new THREE.DirectionalLight('#f3f6ff', 0.7);
    fill.position.set(-2.4, 1.6, 1.2);
    const rim = new THREE.DirectionalLight('#ffffff', 0.9);
    rim.position.set(0, 2.4, -3);
    this.scene.add(hemi, key, fill, rim);
  }

  /** 地面柔和阴影（径向渐变贴图，代替实时阴影以节省性能） */
  createGround() {
    const size = 256;
    const canvas = document.createElement('canvas');
    canvas.width = size;
    canvas.height = size;
    const ctx = canvas.getContext('2d');
    const gradient = ctx.createRadialGradient(size / 2, size / 2, 0, size / 2, size / 2, size / 2);
    gradient.addColorStop(0, 'rgba(0,0,0,0.32)');
    gradient.addColorStop(0.45, 'rgba(0,0,0,0.12)');
    gradient.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = gradient;
    ctx.fillRect(0, 0, size, size);
    const texture = new THREE.CanvasTexture(canvas);
    const mesh = new THREE.Mesh(
      new THREE.PlaneGeometry(1.2, 1.2),
      new THREE.MeshBasicMaterial({ map: texture, transparent: true, depthWrite: false }),
    );
    mesh.rotation.x = -Math.PI / 2;
    mesh.position.y = 0.001;
    mesh.scale.set(1, 0.7, 1);
    return mesh;
  }

  resize() {
    const w = this.container.clientWidth || window.innerWidth;
    const h = this.container.clientHeight || window.innerHeight;
    if (!w || !h) return;
    this.renderer.setSize(w, h, false);
    this.camera.aspect = w / h;
    this.camera.updateProjectionMatrix();
    this.dirty = true;
  }

  tick() {
    const now = performance.now();
    if (this.viewAnim) {
      const a = this.viewAnim;
      const t = Math.min(1, (now - a.start) / a.duration);
      const e = t < 0.5 ? 2 * t * t : 1 - (-2 * t + 2) ** 2 / 2;
      const azimuth = a.from + (a.to - a.from) * e;
      this.placeCamera(azimuth, a.distance);
      if (t >= 1) this.viewAnim = null;
      this.dirty = true;
    }
    const changed = this.controls.update();
    if (changed || this.dirty || this.controls.autoRotate) {
      this.renderer.render(this.scene, this.camera);
      this.dirty = false;
    }
  }

  frameBody(resetAngle) {
    const H = this.shape ? this.shape.H : 1.6;
    this.target = new THREE.Vector3(0, H * 0.5, 0);
    const fov = THREE.MathUtils.degToRad(this.camera.fov);
    // 同时考虑竖直与水平方向的可视范围
    const vertical = (H * 0.58) / Math.tan(fov / 2);
    const horizontal = (H * 0.42) / (Math.tan(fov / 2) * Math.max(this.camera.aspect, 0.3));
    this.distance = Math.max(vertical, horizontal);
    this.controls.target.copy(this.target);
    this.controls.minDistance = this.distance * 0.35;
    this.controls.maxDistance = this.distance * 1.6;
    if (resetAngle) this.placeCamera(0, this.distance);
    this.dirty = true;
  }

  placeCamera(azimuth, distance) {
    const elevation = THREE.MathUtils.degToRad(4);
    this.camera.position.set(
      this.target.x + distance * Math.sin(azimuth) * Math.cos(elevation),
      this.target.y + distance * Math.sin(elevation),
      this.target.z + distance * Math.cos(azimuth) * Math.cos(elevation),
    );
    this.camera.lookAt(this.target);
  }

  setView(name) {
    if (!this.target) return;
    const to = { front: 0, side: Math.PI / 2, back: Math.PI }[name] ?? 0;
    const offset = this.camera.position.clone().sub(this.target);
    let from = Math.atan2(offset.x, offset.z);
    // 选择最短旋转方向
    while (to - from > Math.PI) from += Math.PI * 2;
    while (to - from < -Math.PI) from -= Math.PI * 2;
    this.viewAnim = { from, to, start: performance.now(), duration: 450, distance: Math.min(offset.length(), this.distance) };
  }

  resetView() {
    this.frameBody(true);
  }

  setAutoRotate(on) {
    this.controls.autoRotate = !!on;
    this.dirty = true;
  }

  setTheme(theme) {
    if (!theme) return;
    if (theme.background) this.scene.background = new THREE.Color(theme.background);
    this.ground.material.opacity = theme.dark ? 0.55 : 1;
    this.dirty = true;
  }

  async setState(input) {
    const state = typeof input === 'string' ? JSON.parse(input) : input || {};
    const version = ++this.version;
    this.setTheme(state.theme);
    if (state.autoRotate !== undefined) this.setAutoRotate(state.autoRotate);

    const body = state.body || {};
    const bodyKey = JSON.stringify(body);
    const bodyChanged = bodyKey !== this.bodyKey;
    if (bodyChanged) {
      this.bodyKey = bodyKey;
      this.shape = createBodyShape(body);
      this.skinMaterial.color.set(this.shape.params.skinColor);
      disposeGroup(this.bodyGroup, false); // 皮肤材质共享，不释放
      this.bodyGroup.add(buildMannequin(this.shape, this.skinMaterial));
      this.frameBody(!this.target);
    }

    const garments = (state.garments || []).filter((g) => g && g.type && LAYER_ORDER[g.type] !== undefined);
    const garmentKey = JSON.stringify(garments);
    if (!bodyChanged && garmentKey === this.garmentKey) return;
    this.garmentKey = garmentKey;

    // 并行加载贴图
    const anisotropy = this.renderer.capabilities.getMaxAnisotropy();
    const textures = await Promise.all(
      garments.map((g) =>
        g.imageUrl
          ? loadGarmentTexture(g.imageUrl, g.bbox, anisotropy).catch((e) => {
              notify('onError', e.message);
              return null;
            })
          : Promise.resolve(null),
      ),
    );
    if (version !== this.version) return; // 已有更新的状态

    disposeGroup(this.garmentGroup, true);
    garments
      .map((g, i) => ({ g, tex: textures[i] }))
      .sort((a, b) => LAYER_ORDER[a.g.type] - LAYER_ORDER[b.g.type])
      .forEach(({ g, tex }) => {
        const spec = {
          type: g.type,
          sleeve: g.sleeve,
          fit: g.fit,
          length: typeof g.length === 'number' ? g.length : undefined,
          backMode: g.backMode || 'texture',
          layer: 0,
        };
        const texInfo = tex ? { texture: tex.texture, color: g.color || tex.color } : { texture: null, color: g.color };
        const mesh = buildGarment(this.shape, spec, texInfo);
        if (mesh) {
          mesh.name = g.id || g.type;
          this.garmentGroup.add(mesh);
        }
      });
    this.dirty = true;
    notify('onRendered', { garments: this.garmentGroup.children.length });
  }

  snapshot() {
    this.renderer.render(this.scene, this.camera);
    const data = this.renderer.domElement.toDataURL('image/jpeg', 0.92);
    notify('onSnapshot', data);
    return data;
  }
}

/** 释放网格资源；贴图由缓存管理，不在此释放 */
function disposeGroup(group, disposeMaterials) {
  group.traverse((obj) => {
    if (!obj.isMesh) return;
    obj.geometry.dispose();
    if (disposeMaterials) {
      (Array.isArray(obj.material) ? obj.material : [obj.material]).forEach((m) => m.dispose());
    }
  });
  group.clear();
}

function start() {
  const container = document.getElementById('app');
  let scene;
  try {
    const probe = document.createElement('canvas');
    if (!probe.getContext('webgl2')) throw new Error('webgl2-unavailable');
    scene = new TryOnScene(container);
  } catch (e) {
    notify('onError', `WebGL 初始化失败：${e.message}`);
    container.innerHTML = '<p style="font:14px sans-serif;color:#888;text-align:center;margin-top:40vh">当前设备的 WebView 不支持 WebGL 2，无法显示 3D 试穿</p>';
    return;
  }
  window.WardrobeTryOn = {
    setState: (s) => scene.setState(s).catch((e) => notify('onError', e.message)),
    setView: (v) => scene.setView(v),
    resetView: () => scene.resetView(),
    setAutoRotate: (on) => scene.setAutoRotate(on),
    snapshot: () => scene.snapshot(),
  };
  notify('onReady');

  // 桌面浏览器调试：?demo 加载示例
  if (!bridge && /[?&]demo/.test(location.search) && window.__TRYON_DEMO__) {
    window.WardrobeTryOn.setState(window.__TRYON_DEMO__);
  }
}

if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', start);
else start();
