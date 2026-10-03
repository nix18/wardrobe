// 人体“径向轮廓”：在每个高度把身体（不含手臂）水平切开，取截面的凸包，
// 记录从躯干中心出发、各个方向到凸包的距离。衣服不会贴进凹陷处（乳沟、脊柱沟、腰窝），
// 用凸包作为布料的下限正好模拟了这一点；低于裆部时凸包包住双腿，用于裙摆。

const STEP = 0.01; // 高度间隔（米）
export const ANGLES = 72; // 每圈采样方向数（5°）

export class RadialProfile {
  constructor(body) {
    const { measurer, positions } = body;
    const index = measurer.sliceIndex(positions);
    const tris = measurer.sliceTris;
    this.y0 = 0.02;
    this.y1 = body.joint('neck').y + 0.04;
    this.count = Math.floor((this.y1 - this.y0) / STEP) + 1;
    this.radii = new Float32Array(this.count * ANGLES);
    this.centers = new Float32Array(this.count);
    for (let k = 0; k < this.count; k++) {
      const y = this.y0 + k * STEP;
      const pts = slicePoints(positions, tris, index, y);
      const hull = convexHull(pts);
      let zmin = Infinity;
      let zmax = -Infinity;
      for (let i = 1; i < hull.length; i += 2) {
        zmin = Math.min(zmin, hull[i]);
        zmax = Math.max(zmax, hull[i]);
      }
      const cz = hull.length ? (zmin + zmax) / 2 : k > 0 ? this.centers[k - 1] : 0;
      this.centers[k] = cz;
      for (let j = 0; j < ANGLES; j++) {
        const phi = (j / ANGLES) * Math.PI * 2;
        this.radii[k * ANGLES + j] = hull.length ? rayHull(hull, 0, cz, Math.sin(phi), Math.cos(phi)) : 0;
      }
    }
  }

  level(y) {
    const f = Math.min(this.count - 1, Math.max(0, (y - this.y0) / STEP));
    const k = Math.min(this.count - 2, Math.floor(f));
    return { k, t: f - k };
  }

  center(y) {
    const { k, t } = this.level(y);
    return this.centers[k] * (1 - t) + this.centers[k + 1] * t;
  }

  /** 网格上的半径（双线性插值），grid 默认为原始凸包半径 */
  radius(y, phi, grid = this.radii) {
    const { k, t } = this.level(y);
    let a = (phi / (Math.PI * 2)) * ANGLES;
    a = ((a % ANGLES) + ANGLES) % ANGLES;
    const j = Math.floor(a);
    const u = a - j;
    const j1 = (j + 1) % ANGLES;
    const r0 = grid[k * ANGLES + j] * (1 - u) + grid[k * ANGLES + j1] * u;
    const r1 = grid[(k + 1) * ANGLES + j] * (1 - u) + grid[(k + 1) * ANGLES + j1] * u;
    return r0 * (1 - t) + r1 * t;
  }

  /**
   * 垂坠：布料从 yTop 处（胸部/肩胛）向下自然垂落而不随腰部内收。
   * 返回新网格：低于 yTop 的半径 = 原半径 + amount × (上方到 yTop 之间的最大半径 − 原半径)
   */
  draped(yTop, amount) {
    const grid = new Float32Array(this.radii);
    if (amount <= 0) return grid;
    const kTop = Math.min(this.count - 1, Math.max(0, Math.round((yTop - this.y0) / STEP)));
    const run = new Float32Array(ANGLES);
    for (let j = 0; j < ANGLES; j++) run[j] = this.radii[kTop * ANGLES + j];
    for (let k = kTop - 1; k >= 0; k--) {
      for (let j = 0; j < ANGLES; j++) {
        const r = this.radii[k * ANGLES + j];
        run[j] = Math.max(run[j], r);
        grid[k * ANGLES + j] = r + amount * (run[j] - r);
      }
    }
    return grid;
  }
}

/**
 * 竖向平滑（外套等较挺括的面料不会贴出胸、腹的起伏），结果不小于原始凸包。
 */
export function smoothVertical(profile, grid, window) {
  const n = Math.max(1, Math.round(window / STEP));
  const out = new Float32Array(grid.length);
  const { count } = profile;
  for (let j = 0; j < ANGLES; j++) {
    for (let k = 0; k < count; k++) {
      let sum = 0;
      let cnt = 0;
      for (let q = Math.max(0, k - n); q <= Math.min(count - 1, k + n); q++) {
        sum += grid[q * ANGLES + j];
        cnt++;
      }
      out[k * ANGLES + j] = Math.max(sum / cnt, profile.radii[k * ANGLES + j]);
    }
  }
  return out;
}

/** 水平截面与三角形的全部交点（x,z 交替） */
function slicePoints(pos, tris, index, y) {
  const out = [];
  const b = Math.floor((y - index.lo) / index.bin);
  if (b < 0 || b >= index.bins) return out;
  for (let q = index.starts[b], qe = index.starts[b + 1]; q < qe; q++) {
    const i = index.items[q] * 3;
    const v = [tris[i], tris[i + 1], tris[i + 2]];
    for (let e = 0; e < 3; e++) {
      const a = v[e];
      const c = v[(e + 1) % 3];
      const sa = pos[a * 3 + 1] - y;
      const sc = pos[c * 3 + 1] - y;
      if (sa > 0 === sc > 0) continue;
      const k = sa / (sa - sc);
      out.push(pos[a * 3] + k * (pos[c * 3] - pos[a * 3]), pos[a * 3 + 2] + k * (pos[c * 3 + 2] - pos[a * 3 + 2]));
    }
  }
  return out;
}

/** 单调链凸包，返回逆时针顶点（x,z 交替） */
export function convexHull(pts) {
  const n = pts.length / 2;
  if (n < 3) return [];
  const idx = Array.from({ length: n }, (_, i) => i).sort((i, j) => pts[i * 2] - pts[j * 2] || pts[i * 2 + 1] - pts[j * 2 + 1]);
  const cross = (o, a, b) =>
    (pts[a * 2] - pts[o * 2]) * (pts[b * 2 + 1] - pts[o * 2 + 1]) - (pts[a * 2 + 1] - pts[o * 2 + 1]) * (pts[b * 2] - pts[o * 2]);
  const lower = [];
  for (const i of idx) {
    while (lower.length >= 2 && cross(lower[lower.length - 2], lower[lower.length - 1], i) <= 0) lower.pop();
    lower.push(i);
  }
  const upper = [];
  for (let k = n - 1; k >= 0; k--) {
    const i = idx[k];
    while (upper.length >= 2 && cross(upper[upper.length - 2], upper[upper.length - 1], i) <= 0) upper.pop();
    upper.push(i);
  }
  const hull = lower.slice(0, -1).concat(upper.slice(0, -1));
  const out = [];
  for (const i of hull) out.push(pts[i * 2], pts[i * 2 + 1]);
  return out;
}

/** 从 (cx,cz) 沿方向 (dx,dz) 的射线与凸多边形的交点距离 */
function rayHull(hull, cx, cz, dx, dz) {
  let best = 0;
  const m = hull.length / 2;
  for (let i = 0; i < m; i++) {
    const ax = hull[i * 2] - cx;
    const az = hull[i * 2 + 1] - cz;
    const bx = hull[((i + 1) % m) * 2] - cx;
    const bz = hull[((i + 1) % m) * 2 + 1] - cz;
    const ex = bx - ax;
    const ez = bz - az;
    const den = dx * ez - dz * ex;
    if (Math.abs(den) < 1e-12) continue;
    const t = (ax * ez - az * ex) / den;
    const s = (ax * dz - az * dx) / den;
    if (t > 0 && s >= -1e-6 && s <= 1 + 1e-6) best = Math.max(best, t);
  }
  return best;
}
