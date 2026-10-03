// 人体工厂：加载资源 → 按用户尺寸拟合（缓存）→ 缩放、落地 → 放低手臂 → 生成网格。
import * as THREE from 'three';
import { loadBodyAsset } from './asset.js';
import { BodyModel } from './model.js';
import { BodyMeasurer } from './measure.js';
import { fitBody } from './fit.js';
import { lowerArms } from './pose.js';

const FIT_CACHE_SIZE = 6;

export class BodyFactory {
  static async load(baseUrl) {
    return new BodyFactory(await loadBodyAsset(baseUrl));
  }

  constructor(asset) {
    this.asset = asset;
    this.model = new BodyModel(asset);
    this.measurer = new BodyMeasurer(asset);
    this.fitCache = new Map();
  }

  fit(spec) {
    const key = JSON.stringify([spec.gender, spec.heightCm, spec.weightKg, spec.bustCm, spec.waistCm, spec.hipCm, spec.inseamCm, spec.shoulderCm]);
    let fit = this.fitCache.get(key);
    if (!fit) {
      fit = fitBody(this.asset, spec, this.model, this.measurer);
      this.fitCache.set(key, fit);
      if (this.fitCache.size > FIT_CACHE_SIZE) this.fitCache.delete(this.fitCache.keys().next().value);
    }
    return fit;
  }

  /**
   * @param spec    { gender, heightCm, weightKg, bustCm, waistCm, hipCm, inseamCm, shoulderCm }
   * @param options clearance：手臂与身体的间隙（米），穿厚外套时调大
   */
  create(spec, { clearance = 0.012 } = {}) {
    const fit = this.fit(spec);
    const src = fit.positions;
    const ext = this.measurer.extent(src);
    const s = fit.scale;
    const aPose = new Float32Array(src.length);
    for (let i = 0; i < src.length; i += 3) {
      aPose[i] = src[i] * s;
      aPose[i + 1] = (src[i + 1] - ext.floor) * s;
      aPose[i + 2] = src[i + 2] * s;
    }
    const joint = (p, name) => this.measurer.joint(p, name);
    const posed = lowerArms(this.asset, aPose, joint, { clearance });
    return new BodyInstance(this, fit, aPose, posed.positions);
  }
}

export class BodyInstance {
  constructor(factory, fit, aPose, positions) {
    this.asset = factory.asset;
    this.measurer = factory.measurer;
    this.params = fit.params;
    this.measured = fit.measured;
    this.aPose = aPose;
    this.positions = positions;
    // 躯干的关键高度不受手臂姿势影响，在 A 字姿势上测量
    this.levels = this.measurer.landmarks(aPose);
    this.height = this.levels.height;
    this.geometries = new Map();
    // 衣物生成过程中的派生数据（径向轮廓、tights 基础网格等）
    this.cache = {};
  }

  joint(name) {
    const j = this.measurer.joint(this.positions, name);
    return new THREE.Vector3(j.x, j.y, j.z);
  }

  /** 指定分组（body / eyes / tights / skirt）的网格，共享整套顶点坐标 */
  geometry(group) {
    let g = this.geometries.get(group);
    if (!g) {
      g = new THREE.BufferGeometry();
      g.setAttribute('position', new THREE.BufferAttribute(this.positions, 3));
      g.setIndex(new THREE.BufferAttribute(this.asset.groups[group], 1));
      g.computeVertexNormals();
      g.computeBoundingSphere();
      this.geometries.set(group, g);
    }
    return g;
  }

  dispose() {
    this.geometries.forEach((g) => g.dispose());
    this.geometries.clear();
  }
}
