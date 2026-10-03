// 各类衣物的几何构建。
//
// 上装、裤装：在 tights 基础网格上，每个顶点按骨骼权重混合三种投影——
//   躯干：投影到“凸包轮廓 + 松量（+ 垂坠）”的径向距离上；
//   手臂、腿：沿肢体轴线径向外扩（袖子、裤腿可以随长度变宽）。
// 再用裁剪场（cut，见 materials.js）截出衣长、袖长、裤长。
// 裙摆、长外套下摆：在凸包轮廓上逐圈放样（低于裆部时凸包包住双腿），向下外扩并加少量褶皱。
// 照片贴图：正面按平面投影（与商品图的正视角度一致），背面镜像；袖子映射到照片两侧的袖子区域。
import * as THREE from 'three';
import { tightsBase } from './tights.js';
import { RadialProfile, smoothVertical } from './profile.js';
import { fabricMaterial } from './materials.js';

const TIGHTS_GAP = 0.006; // tights 与皮肤的平均间距
const clamp = (v, lo, hi) => Math.min(hi, Math.max(lo, v));
const lerp = (a, b, t) => a + (b - a) * t;
const smoothstep = (e0, e1, x) => {
  const t = clamp((x - e0) / (e1 - e0), 0, 1);
  return t * t * (3 - 2 * t);
};
const mapTo = (range, t) => range[0] + (range[1] - range[0]) * clamp(t, 0, 1);

/** 照片中袖子的默认区域（u0,u1），无法从照片轮廓推断时使用；照片左侧是穿着者的右袖 */
const PHOTO = {
  sleeveR: [0.03, 0.22],
  sleeveL: [0.78, 0.97],
};

const SLEEVE_T = { NONE: 0, SHORT: 0.3, ELBOW: 0.5, THREE_QUARTER: 0.75, LONG: 1.02 };

// ------------------------------------------------------------------ 照片轮廓映射
// textures.js 给出照片中逐行的衣物区段 runs（0=底部），据此把 3D 衣物的横向位置映射到照片里衣物的实际范围，
// 避免采样到背景（例如两条裤腿之间的空隙、裙摆两侧）。

const RUN_INSET = 0.012; // 区段两端略向内收，避免采到照片中衣物边缘的抗锯齿杂边

function photoRow(runs, v) {
  if (!runs) return null;
  const r = Math.min(runs.length - 1, Math.max(0, Math.floor(clamp(v, 0, 0.9999) * runs.length)));
  const row = runs[r];
  if (!row.length) return null;
  return row.map(([a, b]) => (b - a > RUN_INSET * 4 ? [a + RUN_INSET, b - RUN_INSET] : [a, b]));
}

/** t∈[0,1] 为 3D 衣物该高度上从右到左（照片从左到右）的相对位置 */
function silhouetteU(runs, v, t) {
  const row = photoRow(runs, v);
  if (!row) return clamp(t, 0, 1);
  const a = row[0][0];
  const b = row[row.length - 1][1];
  return a + (b - a) * clamp(t, 0, 1);
}

/** 上衣：从照片下半部（无袖子的行）估计衣身中心与半宽，以及两侧袖子的区域 */
function topLayout(runs) {
  const fallback = { center: 0.5, half: 0.3, sleeveR: PHOTO.sleeveR, sleeveL: PHOTO.sleeveL, sleeveV: [0.45, 1] };
  if (!runs) return fallback;
  const lower = [];
  for (let r = 2; r < runs.length * 0.5; r++) {
    const row = runs[r];
    if (row.length === 1) lower.push(row[0]);
  }
  if (lower.length < 3) return fallback;
  const med = (arr) => arr.slice().sort((p, q) => p - q)[arr.length >> 1];
  const center = med(lower.map(([a, b]) => (a + b) / 2));
  const half = med(lower.map(([a, b]) => (b - a) / 2));
  // 明显宽于衣身的行视为袖子所在行
  let left = center - half;
  let right = center + half;
  let vBottom = 1;
  runs.forEach((row, r) => {
    if (!row.length) return;
    const a = row[0][0];
    const b = row[row.length - 1][1];
    if (b - a > half * 2 * 1.25) {
      left = Math.min(left, a);
      right = Math.max(right, b);
      vBottom = Math.min(vBottom, r / runs.length);
    }
  });
  if (vBottom >= 1) return { ...fallback, center, half };
  return { center, half, sleeveR: [left, center - half * 0.95], sleeveL: [center + half * 0.95, right], sleeveV: [vBottom, 1] };
}

/**
 * 领口裁剪场（>0 保留）。
 * 圆领：以脖子为轴的“圆柱”——离脖子足够远（肩、胸）或低于领口最低点的部分保留；
 * V 领：在胸前再挖出一个楔形（外套敞开的前襟）。
 */
function neckline(body, style) {
  const L = levelsOf(body);
  const prof = profileOf(body);
  const clav = (body.joint('l-clavicle').y + body.joint('r-clavicle').y) / 2;
  // 在脖子中段测量半径（更低处的截面会切到斜方肌）
  const neckY = Math.min(L.neck + 0.03 * L.s, prof.y1 - 0.005);
  const ncz = prof.center(neckY);
  const back = L.neck - 0.01 * L.s;
  const front = clav - 0.012 * L.s;
  const extra = (style === 'v' ? 0.03 : 0.022) * L.s;
  const vBottom = clav - 0.15 * L.s;
  const vHalf = 0.06 * L.s;
  return (x, y, z) => {
    const dz = z - ncz;
    const phi = Math.atan2(x, dz);
    const f = ((1 + Math.cos(phi)) / 2) ** 1.5; // 1 = 正前方，0 = 正后方
    const yn = back + (front - back) * f;
    const rn = prof.radius(neckY, phi) + extra;
    let c = Math.max(Math.hypot(x, dz) - rn, yn - y);
    if (style === 'v' && dz > 0 && y > vBottom) {
      const half = vHalf * clamp((y - vBottom) / (front - vBottom), 0, 1);
      c = Math.min(c, Math.abs(x) - half);
    }
    return c;
  };
}

// ------------------------------------------------------------------ 公共数据

export function profileOf(body) {
  if (!body.cache.profile) body.cache.profile = new RadialProfile(body);
  return body.cache.profile;
}

/** 关键高度与尺度（米） */
export function levelsOf(body) {
  if (body.cache.levels) return body.cache.levels;
  const L = body.levels;
  const avgY = (a, b) => (body.joint(a).y + body.joint(b).y) / 2;
  const levels = {
    ...L,
    H: L.height,
    s: L.height / 1.65, // 相对标准身高的比例，用于固定尺寸（如帽檐）
    knee: avgY('l-knee', 'r-knee'),
    ankle: avgY('l-ankle', 'r-ankle'),
    shoulder: avgY('l-shoulder', 'r-shoulder'),
    neck: body.joint('neck').y,
  };
  body.cache.levels = levels;
  return levels;
}

/** tights 基础网格的顶点法线（用于沿法线外扩的鞋子） */
function tightsNormals(base) {
  if (base.normals) return base.normals;
  const g = new THREE.BufferGeometry();
  g.setAttribute('position', new THREE.BufferAttribute(base.pos, 3));
  g.setIndex(new THREE.BufferAttribute(base.tris, 1));
  g.computeVertexNormals();
  base.normals = g.getAttribute('normal').array;
  g.dispose();
  return base.normals;
}

// ------------------------------------------------------------------ tights 衍生衣物

/**
 * @param o.torso   { grid, ease(y) }            躯干半径网格（profile.draped 的结果）与松量
 * @param o.arm     { ease, widen } | null        袖子：外扩量、向袖口变宽的量
 * @param o.leg     { radius(r, t, side) } | null 裤腿：由 tights 半径与沿腿参数 t 得到新半径
 * @param o.cut     (v) => number                 裁剪场（>0 保留），v = { x, y, z, tArm, tLeg, wA, wL }
 * @param o.legsAsTorso  腿部顶点按躯干处理（上装）
 * @param o.crotchBlend  裤装：此高度（裆部）以上腿部权重逐渐归零
 * @param o.uv      { main(x, y, z), sleeve(side, t, lateral) }
 * @param o.materials { main, sleeve }
 */
function tightsGarment(body, o) {
  const base = tightsBase(body);
  const prof = profileOf(body);
  const nrm = tightsNormals(base);
  const n = base.count;
  const pos = new Float32Array(n * 3);
  const cut = new Float32Array(n);
  const info = new Array(n);
  const { limbs } = base;
  for (let i = 0; i < n; i++) {
    const x = base.pos[i * 3];
    const y = base.pos[i * 3 + 1];
    const z = base.pos[i * 3 + 2];
    const wAL = base.armL[i];
    const wAR = base.armR[i];
    const wLL = base.legL[i];
    const wLR = base.legR[i];
    const wA = wAL + wAR;
    // 上装不区分双腿：腿部权重并入躯干（长款下摆像裙子一样包住双腿）；
    // 裤装在裆部以上逐渐交给躯干轮廓，避免两条裤腿在裆部撕开
    let wL = o.legsAsTorso ? 0 : wLL + wLR;
    if (o.crotchBlend) wL *= smoothstep(o.crotchBlend + 0.04, o.crotchBlend + 0.005, y);
    const wT = Math.max(0, 1 - wA - wL);
    let px = 0;
    let py = 0;
    let pz = 0;
    let wsum = 0;
    // 躯干：凸包轮廓 + 松量
    if (wT > 0) {
      const cz = prof.center(y);
      const phi = Math.atan2(x, z - cz);
      const r0 = Math.hypot(x, z - cz);
      const hull = prof.radius(y, phi, o.torso.grid);
      const e = o.torso.ease(y);
      if (r0 < hull * 0.6) {
        // 离躯干轴线很近（裆底、两腿之间）：径向方向不可靠，改为沿法线外扩
        px += wT * (x + nrm[i * 3] * e);
        py += wT * (y + nrm[i * 3 + 1] * e);
        pz += wT * (z + nrm[i * 3 + 2] * e);
      } else {
        // 不比 tights 更靠里：肩头（三角肌）等处的截面不含手臂，单用凸包会陷进身体
        const R = Math.max(hull, r0 - TIGHTS_GAP) + e;
        px += wT * R * Math.sin(phi);
        py += wT * y;
        pz += wT * (cz + R * Math.cos(phi));
      }
      wsum += wT;
    }
    // 手臂
    let tArm = 0;
    let lateral = 0;
    if (wA > 0) {
      const side = wAL >= wAR ? 1 : -1;
      const pr = (side > 0 ? limbs.armL : limbs.armR).project(x, y, z);
      tArm = pr.t;
      lateral = pr.dx * side;
      const easeT = o.arm ? o.arm.ease * (0.45 + 0.55 * smoothstep(0, 0.22, pr.t)) : 0;
      const r = o.arm ? Math.max(0.01, pr.r - TIGHTS_GAP) + easeT + o.arm.widen * clamp(pr.t, 0, 1) : pr.r;
      px += wA * (pr.cx + pr.dx * r);
      py += wA * (pr.cy + pr.dy * r);
      pz += wA * (pr.cz + pr.dz * r);
      wsum += wA;
    }
    // 腿
    let tLeg = 0;
    let legDx = 0;
    const legSide = wLL >= wLR ? 1 : -1;
    if (wL > 0) {
      const side = legSide;
      const pr = (side > 0 ? limbs.legL : limbs.legR).project(x, y, z);
      tLeg = pr.t;
      legDx = pr.dx;
      const r = o.leg ? o.leg.radius(Math.max(0.01, pr.r - TIGHTS_GAP), pr.t, side) : pr.r;
      px += wL * (pr.cx + pr.dx * r);
      py += wL * (pr.cy + pr.dy * r);
      pz += wL * (pr.cz + pr.dz * r);
      wsum += wL;
    }
    px /= wsum;
    py /= wsum;
    pz /= wsum;
    pos[i * 3] = px;
    pos[i * 3 + 1] = py;
    pos[i * 3 + 2] = pz;
    const v = { x: px, y: py, z: pz, x0: x, y0: y, z0: z, tArm, tLeg, wA, wL, lateral, legSide, legDx, side: wAL >= wAR ? 1 : -1 };
    info[i] = v;
    cut[i] = o.cut(v);
  }
  // 在完整网格上计算法线，拆分面板后各自沿用，接缝处没有明暗断层
  const full = new THREE.BufferGeometry();
  full.setAttribute('position', new THREE.BufferAttribute(pos, 3));
  full.setIndex(new THREE.BufferAttribute(base.tris, 1));
  full.computeVertexNormals();
  const normals = full.getAttribute('normal').array;
  full.dispose();

  const panels = { front: [], back: [], sleeveL: [], sleeveR: [] };
  const t = base.tris;
  for (let k = 0; k < t.length; k += 3) {
    const a = t[k], b = t[k + 1], c = t[k + 2];
    if (cut[a] < 0 && cut[b] < 0 && cut[c] < 0) continue;
    const sleeve = o.uv.sleeve && (info[a].wA + info[b].wA + info[c].wA) / 3 > 0.5;
    let key;
    if (sleeve) key = pos[a * 3] + pos[b * 3] + pos[c * 3] > 0 ? 'sleeveL' : 'sleeveR';
    else {
      const cy = (pos[a * 3 + 1] + pos[b * 3 + 1] + pos[c * 3 + 1]) / 3;
      const cz = (pos[a * 3 + 2] + pos[b * 3 + 2] + pos[c * 3 + 2]) / 3;
      key = cz >= prof.center(Math.min(Math.max(cy, prof.y0), prof.y1 - 0.01)) ? 'front' : 'back';
    }
    panels[key].push(a, b, c);
  }
  const group = new THREE.Group();
  for (const [key, idx] of Object.entries(panels)) {
    if (!idx.length) continue;
    const isSleeve = key.startsWith('sleeve');
    const geometry = panelGeometry(idx, pos, normals, cut, (i) => {
      const v = info[i];
      return isSleeve ? o.uv.sleeve(key === 'sleeveL' ? 1 : -1, v.tArm, v.lateral) : o.uv.main(v.x, v.y, v.z, v);
    });
    const material = isSleeve ? o.materials.sleeve : key === 'back' ? o.materials.back || o.materials.main : o.materials.main;
    group.add(new THREE.Mesh(geometry, material));
  }
  return group;
}

/** 按索引子集生成独立的几何体（重新编号顶点） */
function panelGeometry(idx, pos, normals, cut, uvOf) {
  const remap = new Map();
  const P = [];
  const N = [];
  const U = [];
  const C = [];
  const I = [];
  for (const i of idx) {
    let j = remap.get(i);
    if (j === undefined) {
      j = remap.size;
      remap.set(i, j);
      P.push(pos[i * 3], pos[i * 3 + 1], pos[i * 3 + 2]);
      N.push(normals[i * 3], normals[i * 3 + 1], normals[i * 3 + 2]);
      const uv = uvOf(i);
      U.push(uv[0], uv[1]);
      C.push(cut[i]);
    }
    I.push(j);
  }
  const g = new THREE.BufferGeometry();
  g.setAttribute('position', new THREE.Float32BufferAttribute(P, 3));
  g.setAttribute('normal', new THREE.Float32BufferAttribute(N, 3));
  g.setAttribute('uv', new THREE.Float32BufferAttribute(U, 2));
  g.setAttribute('cut', new THREE.Float32BufferAttribute(C, 1));
  g.setIndex(I);
  g.computeBoundingSphere();
  return g;
}

// ------------------------------------------------------------------ 放样的裙摆

/**
 * 从 yTop 到 yBottom 逐圈放样。radius(y, phi) 给出半径，uv(x, y, z) 给出贴图坐标。
 */
function ringShell(body, { yTop, yBottom, radius, uv, material, backMaterial = null, segments = 96 }) {
  const prof = profileOf(body);
  const rings = Math.max(4, Math.ceil((yTop - yBottom) / 0.012));
  const P = [];
  const U = [];
  const I = [];
  const stride = segments + 1;
  for (let k = 0; k <= rings; k++) {
    const y = lerp(yTop, yBottom, k / rings);
    const cz = prof.center(Math.max(y, prof.y0));
    for (let j = 0; j <= segments; j++) {
      const phi = (j / segments) * Math.PI * 2;
      const r = radius(y, phi);
      const x = r * Math.sin(phi);
      const z = cz + r * Math.cos(phi);
      P.push(x, y, z);
      U.push(...uv(x, y, z));
    }
  }
  // 先放正面（cos φ ≥ 0）的四边形，再放背面，分成两个材质组
  const front = [];
  const back = [];
  for (let k = 0; k < rings; k++) {
    for (let j = 0; j < segments; j++) {
      const a = k * stride + j;
      const b = a + 1;
      const c = a + stride;
      const d = c + 1;
      (Math.cos(((j + 0.5) / segments) * Math.PI * 2) >= 0 ? front : back).push(a, c, b, b, c, d);
    }
  }
  I.push(...front, ...back);
  const g = new THREE.BufferGeometry();
  g.setAttribute('position', new THREE.Float32BufferAttribute(P, 3));
  g.setAttribute('uv', new THREE.Float32BufferAttribute(U, 2));
  g.setAttribute('cut', new THREE.Float32BufferAttribute(new Array(P.length / 3).fill(1), 1));
  g.setIndex(I);
  g.computeVertexNormals();
  // 接缝（j=0 与 j=segments 重合）处法线取平均
  const nrm = g.getAttribute('normal');
  for (let k = 0; k <= rings; k++) {
    const a = k * stride;
    const b = a + segments;
    const nx = nrm.getX(a) + nrm.getX(b);
    const ny = nrm.getY(a) + nrm.getY(b);
    const nz = nrm.getZ(a) + nrm.getZ(b);
    const l = Math.hypot(nx, ny, nz) || 1;
    nrm.setXYZ(a, nx / l, ny / l, nz / l);
    nrm.setXYZ(b, nx / l, ny / l, nz / l);
  }
  g.computeBoundingSphere();
  if (!backMaterial) return new THREE.Mesh(g, material);
  g.addGroup(0, front.length, 0);
  g.addGroup(front.length, back.length, 1);
  return new THREE.Mesh(g, [material, backMaterial]);
}

/**
 * 裙摆半径：grid 为基础半径网格（已按需要做过垂坠），臀部以下再外扩并加少量褶皱。
 */
function skirtRadius(body, { grid, flare, ease, yHip, yHem, folds = 9 }) {
  const prof = profileOf(body);
  return (y, phi) => {
    let r = prof.radius(Math.max(y, prof.y0), phi, grid);
    if (y < yHip) {
      const t = smoothstep(yHip, yHem, y);
      r *= 1 + flare * t;
      r += r * 0.035 * flare * t * Math.sin(phi * folds + 0.6);
    }
    return r + ease;
  };
}

// ------------------------------------------------------------------ 各类衣物

const EASE = { TIGHT: 0.004, REGULAR: 0.011, LOOSE: 0.024 };
const DRAPE = { TIGHT: 0, REGULAR: 0.55, LOOSE: 1 };
const FLARE = { TIGHT: 0.03, REGULAR: 0.22, LOOSE: 0.5 };

function hemOfUpper(L, length, outer) {
  if (outer) {
    // 外套：0 短款（腰下）… 0.5 及臀 … 1 长款（膝下）
    return length <= 0.5 ? lerp(L.waist - 0.03, L.crotch - 0.03, length / 0.5) : lerp(L.crotch - 0.03, L.knee - 0.05, (length - 0.5) / 0.5);
  }
  // 上衣：0 露脐 … 0.5 常规（臀围线附近）… 1 长款
  return length <= 0.5 ? lerp(L.waist + 0.05, L.hip - 0.02, length / 0.5) : lerp(L.hip - 0.02, L.crotch - 0.08, (length - 0.5) / 0.5);
}

function hemOfSkirt(L, length) {
  // 0 超短（大腿中上）… 0.5 及膝 … 1 及踝
  return length <= 0.5 ? lerp(L.crotch - 0.1, L.knee + 0.02, length / 0.5) : lerp(L.knee + 0.02, L.ankle + 0.07, (length - 0.5) / 0.5);
}

/**
 * 上装 / 外套 / 连衣裙上身。
 * ctx: { tex, layerEase }  layerEase 为叠穿时外层额外的松量
 */
export function buildUpper(body, spec, ctx, kind) {
  const L = levelsOf(body);
  const prof = profileOf(body);
  const outer = kind === 'OUTERWEAR';
  const dress = kind === 'DRESS';
  const fit = spec.fit || 'REGULAR';
  const ease = EASE[fit] + (outer ? 0.01 : 0) + (ctx.layerEase || 0);
  const length = spec.length ?? 0.5;
  const hem = dress ? hemOfSkirt(L, length) : hemOfUpper(L, length, outer);
  // 下摆低于臀部时，臀部以下改用放样的“裙摆”（不跟随双腿）
  const junction = dress ? L.waist : hem < L.hip - 0.01 ? L.hip : null;
  const torsoBottom = junction ?? hem;
  const drapeTop = L.bust + 0.03;
  const draped = prof.draped(drapeTop, dress ? 0 : DRAPE[fit]);
  // 外套面料较挺：竖向平滑，不贴出胸、腹的起伏
  const grid = outer ? smoothVertical(prof, draped, 0.07 * L.s) : draped;
  const sleeve = outer && (!spec.sleeve || spec.sleeve === 'NONE') ? 'LONG' : spec.sleeve || (dress ? 'NONE' : 'SHORT');
  const sleeveT = SLEEVE_T[sleeve] ?? 0.3;
  const top = L.neck;
  const W = prof.radius(L.bust, Math.PI / 2) + ease; // 胸部半宽，用于平面贴图
  const mats = ctx.materials;

  const runs = ctx.runs || null;
  const layout = topLayout(runs);
  // 衣身在某高度的半宽（取左右两侧较大者）
  const halfAt = (y, g = grid) => Math.max(prof.radius(y, Math.PI / 2, g), prof.radius(y, -Math.PI / 2, g)) + ease;
  let skirtHalf = null; // 下摆部分的半宽函数（放样后设置）
  const uvMain = (x, y) => {
    const v = (y - hem) / (top - hem);
    if (dress) {
      const half = y < junction && skirtHalf ? skirtHalf(y) : halfAt(y);
      return [silhouetteU(runs, v, 0.5 + (0.5 * x) / half), v];
    }
    const t = 0.5 + (0.5 * x) / W;
    return [layout.center + (t - 0.5) * 2 * layout.half, v];
  };
  const sleeveSpan = clamp(0.25 + sleeveT * 0.65, 0, 1) * (layout.sleeveV[1] - layout.sleeveV[0]) / 0.55;
  const neck = neckline(body, outer ? 'v' : 'crew');
  const group = new THREE.Group();
  group.add(
    tightsGarment(body, {
      torso: { grid, ease: () => ease },
      arm: { ease: ease * 0.7 + 0.002, widen: fit === 'LOOSE' ? 0.014 : outer ? 0.008 : 0.004 },
      leg: null,
      legsAsTorso: true,
      cut: (v) => {
        let c = Math.min(v.y - torsoBottom + (junction ? 0.004 : 0), neck(v.x0, v.y0, v.z0));
        // 袖长：手臂上按沿臂参数裁剪，向躯干方向平滑放宽；无袖则沿手臂权重的等值线裁出袖窿
        c = Math.min(c, sleeveT > 0 ? (sleeveT - v.tArm) * 0.6 + (1 - v.wA) * 0.25 : 0.42 - v.wA);
        return c;
      },
      uv: {
        main: uvMain,
        sleeve: (side, t, lateral) => [
          mapTo(side > 0 ? layout.sleeveL : layout.sleeveR, 0.5 + 0.5 * lateral),
          lerp(layout.sleeveV[1], Math.max(0, layout.sleeveV[1] - sleeveSpan), clamp(t / Math.max(sleeveT, 0.05), 0, 1)),
        ],
      },
      materials: { main: mats.main, back: mats.back, sleeve: mats.main },
    }),
  );
  if (junction) {
    // 连衣裙：裙摆从臀部垂落；外套/长上衣：下摆沿用上身的垂坠网格，从胸部直落
    const flare = dress ? FLARE[fit] ?? 0.22 : outer ? (fit === 'LOOSE' ? 0.1 : 0.03) : 0.03;
    const radius = skirtRadius(body, {
      grid: dress ? prof.draped(L.hip, 1) : grid,
      flare,
      ease: ease + 0.001,
      yHip: L.hip,
      yHem: hem,
    });
    skirtHalf = (y) => Math.max(radius(y, Math.PI / 2), radius(y, -Math.PI / 2));
    const inner = ctx.innerShells || [];
    const covered = (y, phi) => {
      let r = radius(y, phi);
      for (const sh of inner) if (y <= sh.yTop && y >= sh.yBottom) r = Math.max(r, sh.radius(y, phi) + 0.007);
      return r;
    };
    group.add(
      ringShell(body, {
        // 从接缝稍上方开始，盖住与上身的交界
        yTop: junction + 0.004,
        yBottom: hem,
        radius: covered,
        uv: (x, y) => uvMain(x, y),
        material: mats.main,
        backMaterial: mats.back,
      }),
    );
  }
  return group;
}

export function buildSkirt(body, spec, ctx) {
  const L = levelsOf(body);
  const prof = profileOf(body);
  const fit = spec.fit || 'REGULAR';
  const ease = 0.005 + (ctx.layerEase || 0);
  const hem = hemOfSkirt(L, spec.length ?? 0.5);
  const flare = FLARE[fit] ?? 0.22;
  const radius = skirtRadius(body, { grid: prof.draped(L.hip, 1), flare, ease, yHip: L.hip, yHem: hem });
  const top = L.waist + 0.015;
  const halfAt = (y) => Math.max(radius(y, Math.PI / 2), radius(y, -Math.PI / 2));
  // 记录裙摆轮廓，外层外套的下摆据此避让
  if (ctx.innerShells) ctx.innerShells.push({ yTop: top, yBottom: hem, radius });
  return ringShell(body, {
    yTop: top,
    yBottom: hem,
    radius,
    uv: (x, y) => {
      const v = (y - hem) / (top - hem);
      return [silhouetteU(ctx.runs, v, 0.5 + (0.5 * x) / halfAt(y)), v];
    },
    material: ctx.materials.main,
    backMaterial: ctx.materials.back,
  });
}

export function buildPants(body, spec, ctx) {
  const L = levelsOf(body);
  const prof = profileOf(body);
  const base = tightsBase(body);
  const shorts = spec.type === 'SHORTS';
  const fit = spec.fit || 'REGULAR';
  const length = spec.length ?? (shorts ? 0.4 : 1);
  const lengthT = shorts ? lerp(0.16, 0.5, length) : lerp(0.72, 1.0, length);
  const ease = (fit === 'TIGHT' ? 0.003 : fit === 'LOOSE' ? 0.014 : 0.007) + (ctx.layerEase || 0);
  const waistTop = L.waist + 0.012;
  // 膝盖处的平均半径，直筒裤膝下不再收窄
  const kneeR = limbRadiusAt(base, 'legL', 0.55);
  const thighR = limbRadiusAt(base, 'legL', 0.12);
  const radius = (r, t) => {
    if (fit === 'TIGHT') return r + ease;
    if (fit === 'LOOSE') return Math.max(r, lerp(thighR * 0.95, thighR * 1.05, clamp(t, 0, 1))) + ease;
    return (t > 0.5 ? Math.max(r, kneeR * 1.02) : r) + ease;
  };
  const hemY = L.ankle + (1 - lengthT) * (L.crotch - L.ankle);
  const W = prof.radius(L.hip, Math.PI / 2) + ease + 0.01;
  const legLen = base.limbs.legL.length;
  const runs = ctx.runs || null;
  const crotchV = (L.crotch - hemY) / (waistTop - hemY);
  const legRuns = (v, side) => {
    const row = photoRow(runs, v);
    // 照片中穿着者的左腿在右侧
    if (row && row.length === 2) return side > 0 ? row[1] : row[0];
    if (!runs && v < crotchV) return side > 0 ? [0.53, 0.95] : [0.05, 0.47];
    return null;
  };
  return tightsGarment(body, {
    torso: { grid: prof.radii, ease: (y) => lerp(0.004, ease, smoothstep(waistTop, L.hip, y)) },
    arm: null,
    leg: { radius },
    crotchBlend: L.crotch,
    cut: (v) => {
      let c = waistTop - v.y;
      if (v.wL > 0.3) c = Math.min(c, (lengthT - v.tLeg) * legLen);
      if (v.wA > 0.2) c = -0.01;
      return c;
    },
    uv: {
      main: (x, y, z, v) => {
        const vv = (y - hemY) / (waistTop - hemY);
        const planar = silhouetteU(runs, vv, 0.5 + (0.5 * x) / W);
        const leg = v && v.wL > 0 ? legRuns(vv, v.legSide) : null;
        if (!leg) return [planar, vv];
        const u = leg[0] + (leg[1] - leg[0]) * (0.5 + 0.5 * v.legDx);
        return [lerp(planar, u, clamp(v.wL, 0, 1)), vv];
      },
    },
    materials: { main: ctx.materials.main, back: ctx.materials.back },
  });
}

/** 某肢体在参数 t 附近的平均 tights 半径 */
function limbRadiusAt(base, limb, t0) {
  const axis = base.limbs[limb];
  const w = limb === 'legL' ? base.legL : limb === 'legR' ? base.legR : limb === 'armL' ? base.armL : base.armR;
  let sum = 0;
  let n = 0;
  for (let i = 0; i < base.count; i++) {
    if (w[i] < 0.9) continue;
    const pr = axis.project(base.pos[i * 3], base.pos[i * 3 + 1], base.pos[i * 3 + 2]);
    if (Math.abs(pr.t - t0) < 0.03) {
      sum += pr.r;
      n++;
    }
  }
  return n ? sum / n - TIGHTS_GAP : 0.05;
}

export function buildShoes(body, spec, ctx) {
  const L = levelsOf(body);
  const base = tightsBase(body);
  const normals = tightsNormals(base);
  const n = base.count;
  const top = L.ankle + 0.03 * L.s;
  const pos = new Float32Array(n * 3);
  const col = new Float32Array(n * 3);
  const cut = new Float32Array(n);
  const upper = new THREE.Color(ctx.color || '#e8e8e8');
  const sole = upper.getHSL({ h: 0, s: 0, l: 0 }).l > 0.55 ? new THREE.Color('#3b3b3b') : new THREE.Color('#f1f1f1');
  for (let i = 0; i < n; i++) {
    const y = base.pos[i * 3 + 1];
    const off = 0.005 + (y < 0.03 ? 0.002 : 0);
    let px = base.pos[i * 3] + normals[i * 3] * off;
    let py = base.pos[i * 3 + 1] + normals[i * 3 + 1] * off;
    let pz = base.pos[i * 3 + 2] + normals[i * 3 + 2] * off;
    py = Math.max(0.0015, py);
    pos[i * 3] = px;
    pos[i * 3 + 1] = py;
    pos[i * 3 + 2] = pz;
    const c = py < 0.016 * L.s ? sole : upper;
    col[i * 3] = c.r;
    col[i * 3 + 1] = c.g;
    col[i * 3 + 2] = c.b;
    const wL = base.legL[i] + base.legR[i];
    cut[i] = wL > 0.5 ? top - py : -1;
  }
  const idx = [];
  const t = base.tris;
  for (let k = 0; k < t.length; k += 3) {
    if (cut[t[k]] < 0 && cut[t[k + 1]] < 0 && cut[t[k + 2]] < 0) continue;
    idx.push(t[k], t[k + 1], t[k + 2]);
  }
  const g = new THREE.BufferGeometry();
  g.setAttribute('position', new THREE.BufferAttribute(pos, 3));
  g.setAttribute('color', new THREE.BufferAttribute(col, 3));
  g.setAttribute('cut', new THREE.BufferAttribute(cut, 1));
  g.setIndex(idx);
  g.computeVertexNormals();
  g.computeBoundingSphere();
  return new THREE.Mesh(g, fabricMaterial({ vertexColors: true, roughness: 0.7 }));
}

export function buildHat(body, spec, ctx) {
  const L = levelsOf(body);
  const { asset, positions } = body;
  const normals = body.geometry('body').getAttribute('normal').array;
  const head = body.joint('head');
  const off = 0.011 * L.s;
  // 帽口：前高后低的斜面
  const edge = (z) => L.top - 0.088 * L.s - 0.35 * (head.z - z);
  const tris = asset.groups.body;
  const used = new Map();
  const P = [];
  const C = [];
  const I = [];
  const add = (v) => {
    let j = used.get(v);
    if (j === undefined) {
      j = used.size;
      used.set(v, j);
      const x = positions[v * 3] + normals[v * 3] * off;
      const y = positions[v * 3 + 1] + normals[v * 3 + 1] * off;
      const z = positions[v * 3 + 2] + normals[v * 3 + 2] * off;
      P.push(x, y, z);
      C.push(positions[v * 3 + 1] - edge(positions[v * 3 + 2]));
    }
    return j;
  };
  for (let k = 0; k < tris.length; k += 3) {
    const a = tris[k], b = tris[k + 1], c = tris[k + 2];
    if (asset.part[a] !== 0 || asset.part[b] !== 0 || asset.part[c] !== 0) continue;
    const ys = [a, b, c].map((v) => positions[v * 3 + 1] - edge(positions[v * 3 + 2]));
    if (Math.max(...ys) < -0.01) continue;
    I.push(add(a), add(b), add(c));
  }
  const crown = new THREE.BufferGeometry();
  crown.setAttribute('position', new THREE.Float32BufferAttribute(P, 3));
  crown.setAttribute('cut', new THREE.Float32BufferAttribute(C, 1));
  crown.setIndex(I);
  crown.computeVertexNormals();
  const group = new THREE.Group();
  group.add(new THREE.Mesh(crown, ctx.materials.plain));

  // 前檐：沿帽口前缘向前伸出的弧形板，略向下弯
  let front = null;
  for (let k = 0; k < P.length; k += 3) {
    if (Math.abs(C[k / 3]) < 0.008 && Math.abs(P[k]) < 0.02 && (!front || P[k + 2] > front.z)) front = { y: P[k + 1], z: P[k + 2] };
  }
  if (front) {
    const R = Math.abs(front.z - head.z);
    const span = 1.25; // 半角（弧度）
    const seg = 40;
    const rows = 4;
    const BP = [];
    const BI = [];
    const BC = [];
    for (let i = 0; i <= rows; i++) {
      const t = i / rows;
      for (let j = 0; j <= seg; j++) {
        const phi = -span + (2 * span * j) / seg;
        const len = 0.068 * L.s * Math.cos((phi / span) * Math.PI * 0.45);
        const r = R * 0.97 + len * t;
        BP.push(r * Math.sin(phi), front.y - 0.004 - 0.016 * L.s * t * t, head.z + r * Math.cos(phi));
        BC.push(1);
      }
    }
    for (let i = 0; i < rows; i++) {
      for (let j = 0; j < seg; j++) {
        const a = i * (seg + 1) + j;
        BI.push(a, a + 1, a + seg + 1, a + 1, a + seg + 2, a + seg + 1);
      }
    }
    const visor = new THREE.BufferGeometry();
    visor.setAttribute('position', new THREE.Float32BufferAttribute(BP, 3));
    visor.setAttribute('cut', new THREE.Float32BufferAttribute(BC, 1));
    visor.setIndex(BI);
    visor.computeVertexNormals();
    group.add(new THREE.Mesh(visor, ctx.materials.plain));
  }
  return group;
}

/** 默认内衣（未穿对应衣物时显示），中性色 */
export function buildUnderwear(body, { female, top, bottom }, material) {
  const L = levelsOf(body);
  const prof = profileOf(body);
  const group = new THREE.Group();
  const s = L.s;
  if (female && top) {
    const lo = L.bust - 0.07 * s;
    const hi = L.bust + 0.05 * s;
    group.add(
      tightsGarment(body, {
        torso: { grid: prof.radii, ease: () => 0.003 },
        arm: null,
        leg: null,
        cut: (v) => (v.wA > 0.25 || v.wL > 0.2 ? -1 : Math.min(v.y - lo, hi - v.y)),
        uv: { main: () => [0.5, 0.5] },
        materials: { main: material },
      }),
    );
  }
  if (bottom) {
    const hi = L.hip + 0.035 * s;
    group.add(
      tightsGarment(body, {
        torso: { grid: prof.radii, ease: () => 0.002 },
        arm: null,
        leg: { radius: (r) => r + 0.002 },
        cut: (v) => (v.wA > 0.2 ? -1 : Math.min(hi - v.y, v.wL > 0.3 ? (0.075 - v.tLeg) * 1 : 1)),
        uv: { main: () => [0.5, 0.5] },
        materials: { main: material },
      }),
    );
  }
  return group;
}
