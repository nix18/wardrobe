// 衣物的基础网格：MakeHuman 的 helper-tights（覆盖躯干、手臂、腿脚的“紧身衣”，离皮肤约 7mm，
// 随所有体型 target 与手臂姿势一起变形）。细分一次后，每件衣服在此基础上按松量重新投影、裁剪。
import * as THREE from 'three';

/**
 * @returns {{
 *   count: number, pos: Float32Array, tris: Uint32Array,
 *   armL: Float32Array, armR: Float32Array, legL: Float32Array, legR: Float32Array,
 *   limbs: { armL, armR, legL, legR }  // 肢体轴线
 * }}
 */
export function tightsBase(body) {
  if (body.cache.tights) return body.cache.tights;
  const { asset, positions } = body;
  const src = asset.groups.tights;
  const local = new Map();
  const ids = [];
  for (const g of src) {
    if (!local.has(g)) {
      local.set(g, ids.length);
      ids.push(g);
    }
  }
  // 细分前的属性
  const n0 = ids.length;
  const P = [];
  const W = { armL: [], armR: [], legL: [], legR: [] };
  for (const g of ids) {
    P.push(positions[g * 3], positions[g * 3 + 1], positions[g * 3 + 2]);
    W.armL.push(asset.armL[g] / 255);
    W.armR.push(asset.armR[g] / 255);
    W.legL.push(asset.legL[g] / 255);
    W.legR.push(asset.legR[g] / 255);
  }
  // 中点细分：每个三角形一分为四，共享边上的中点只建一次
  const edgeMid = new Map();
  const midpoint = (a, b) => {
    const key = a < b ? a * 1e6 + b : b * 1e6 + a;
    let m = edgeMid.get(key);
    if (m === undefined) {
      m = P.length / 3;
      for (let c = 0; c < 3; c++) P.push((P[a * 3 + c] + P[b * 3 + c]) / 2);
      for (const k of Object.keys(W)) W[k].push((W[k][a] + W[k][b]) / 2);
      edgeMid.set(key, m);
    }
    return m;
  };
  const tris = [];
  for (let i = 0; i < src.length; i += 3) {
    const a = local.get(src[i]);
    const b = local.get(src[i + 1]);
    const c = local.get(src[i + 2]);
    const ab = midpoint(a, b);
    const bc = midpoint(b, c);
    const ca = midpoint(c, a);
    tris.push(a, ab, ca, ab, b, bc, ca, bc, c, ab, bc, ca);
  }
  void n0;
  const limbs = {
    armL: limbAxis(body, ['l-shoulder', 'l-elbow', 'l-hand']),
    armR: limbAxis(body, ['r-shoulder', 'r-elbow', 'r-hand']),
    legL: limbAxis(body, ['l-upper-leg', 'l-knee', 'l-ankle']),
    legR: limbAxis(body, ['r-upper-leg', 'r-knee', 'r-ankle']),
  };
  const base = {
    count: P.length / 3,
    pos: Float32Array.from(P),
    tris: Uint32Array.from(tris),
    armL: Float32Array.from(W.armL),
    armR: Float32Array.from(W.armR),
    legL: Float32Array.from(W.legL),
    legR: Float32Array.from(W.legR),
    limbs,
  };
  body.cache.tights = base;
  return base;
}

/** 肢体轴线（关节折线），提供最近点查询：参数 t（0=近端关节，1=远端关节，可超出）与径向方向 */
function limbAxis(body, names) {
  const pts = names.map((n) => body.joint(n));
  const lens = [];
  let total = 0;
  for (let i = 0; i < pts.length - 1; i++) {
    const l = pts[i].distanceTo(pts[i + 1]);
    lens.push(l);
    total += l;
  }
  const tmp = new THREE.Vector3();
  const seg = new THREE.Vector3();
  return {
    points: pts,
    length: total,
    /** 返回 { t, cx, cy, cz, dx, dy, dz, r }：最近点、单位径向方向、到轴距离 */
    project(x, y, z) {
      let best = null;
      let acc = 0;
      for (let i = 0; i < pts.length - 1; i++) {
        const a = pts[i];
        seg.subVectors(pts[i + 1], a);
        const L2 = seg.lengthSq();
        tmp.set(x - a.x, y - a.y, z - a.z);
        let s = tmp.dot(seg) / L2;
        // 首段允许向近端外延，末段允许向远端外延（手、脚）
        if (i > 0) s = Math.max(0, s);
        if (i < pts.length - 2) s = Math.min(1, s);
        const cx = a.x + seg.x * s;
        const cy = a.y + seg.y * s;
        const cz = a.z + seg.z * s;
        const d2 = (x - cx) ** 2 + (y - cy) ** 2 + (z - cz) ** 2;
        if (!best || d2 < best.d2) best = { d2, cx, cy, cz, t: (acc + s * lens[i]) / total };
        acc += lens[i];
      }
      const r = Math.sqrt(best.d2) || 1e-6;
      return { t: best.t, cx: best.cx, cy: best.cy, cz: best.cz, dx: (x - best.cx) / r, dy: (y - best.cy) / r, dz: (z - best.cz) / r, r };
    },
  };
}
