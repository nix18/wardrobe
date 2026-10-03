// 在人体网格上测量身高、围度、腿长与体重（体积），用于把参数化人体拟合到用户输入的尺寸。
// 围度按软尺的量法：水平截面取躯干那一圈，计算其凸包周长（软尺会跨过凹陷处）。
import { PART } from './asset.js';

const BODY_DENSITY = 1.02; // kg/L，人体平均密度

export class BodyMeasurer {
  constructor(asset) {
    this.asset = asset;
    this.tris = asset.groups.body;
    const used = new Uint8Array(asset.vertexCount);
    for (let i = 0; i < this.tris.length; i++) used[this.tris[i]] = 1;
    const verts = [];
    for (let i = 0; i < used.length; i++) if (used[i]) verts.push(i);
    this.bodyVerts = Uint16Array.from(verts);
    const { part } = asset;
    // 截面只用躯干与腿：手臂贴近身体（偏胖体型、放低手臂后）时不会被算进围度
    const isArm = (v) => part[v] >= PART.ARM_L_UP && part[v] <= PART.HAND_R;
    const slice = [];
    for (let i = 0; i < this.tris.length; i += 3) {
      const a = this.tris[i], b = this.tris[i + 1], c = this.tris[i + 2];
      if (!isArm(a) && !isArm(b) && !isArm(c)) slice.push(a, b, c);
    }
    this.sliceTris = Uint16Array.from(slice);
    this.landmarkIds = asset.landmarks;
  }

  extent(pos) {
    let lo = Infinity;
    let hi = -Infinity;
    for (const v of this.bodyVerts) {
      const y = pos[v * 3 + 1];
      if (y < lo) lo = y;
      if (y > hi) hi = y;
    }
    return { floor: lo, top: hi, height: hi - lo };
  }

  /** 体积（升），网格基本闭合，按散度定理求和 */
  volume(pos) {
    const t = this.tris;
    let sum = 0;
    for (let i = 0; i < t.length; i += 3) {
      const a = t[i] * 3;
      const b = t[i + 1] * 3;
      const c = t[i + 2] * 3;
      const ax = pos[a], ay = pos[a + 1], az = pos[a + 2];
      const bx = pos[b], by = pos[b + 1], bz = pos[b + 2];
      const cx = pos[c], cy = pos[c + 1], cz = pos[c + 2];
      sum += ax * (by * cz - bz * cy) - ay * (bx * cz - bz * cx) + az * (bx * cy - by * cx);
    }
    return (sum / 6) * 1000;
  }

  massKg(pos, scale = 1) {
    return this.volume(pos) * scale * scale * scale * BODY_DENSITY;
  }

  /**
   * 高度 y 处的水平截面中，包围中线（x≈0）的那一圈的凸包周长（米）。
   * 截到手臂、双腿时它们是独立的圈，会被排除。
   */
  girthAt(pos, y, index = this.sliceIndex(pos)) {
    const loop = this.centralLoop(pos, y, index);
    return loop ? hullPerimeter(loop) : 0;
  }

  /** 按高度把截面三角形分桶（1cm），一次截面只需检查所在桶内的三角形 */
  sliceIndex(pos) {
    const t = this.sliceTris;
    const n = t.length / 3;
    let lo = Infinity;
    let hi = -Infinity;
    const ymin = new Float32Array(n);
    const ymax = new Float32Array(n);
    for (let k = 0; k < n; k++) {
      const ya = pos[t[k * 3] * 3 + 1], yb = pos[t[k * 3 + 1] * 3 + 1], yc = pos[t[k * 3 + 2] * 3 + 1];
      ymin[k] = Math.min(ya, yb, yc);
      ymax[k] = Math.max(ya, yb, yc);
      if (ymin[k] < lo) lo = ymin[k];
      if (ymax[k] > hi) hi = ymax[k];
    }
    const bin = 0.01;
    const bins = Math.ceil((hi - lo) / bin) + 1;
    const counts = new Uint32Array(bins + 1);
    for (let k = 0; k < n; k++) {
      for (let b = Math.floor((ymin[k] - lo) / bin); b <= Math.floor((ymax[k] - lo) / bin); b++) counts[b + 1]++;
    }
    for (let b = 0; b < bins; b++) counts[b + 1] += counts[b];
    const fill = counts.slice(0, bins);
    const items = new Uint32Array(counts[bins]);
    for (let k = 0; k < n; k++) {
      for (let b = Math.floor((ymin[k] - lo) / bin); b <= Math.floor((ymax[k] - lo) / bin); b++) items[fill[b]++] = k;
    }
    return { lo, bin, bins, starts: counts, items };
  }

  centralLoop(pos, y, index = this.sliceIndex(pos)) {
    const t = this.sliceTris;
    const xs = [];
    const zs = [];
    const segEdges = [];
    const b = Math.floor((y - index.lo) / index.bin);
    if (b < 0 || b >= index.bins) return null;
    for (let q = index.starts[b], qe = index.starts[b + 1]; q < qe; q++) {
      const i = index.items[q] * 3;
      const a = t[i], b = t[i + 1], c = t[i + 2];
      const sa = pos[a * 3 + 1] - y, sb = pos[b * 3 + 1] - y, sc = pos[c * 3 + 1] - y;
      const pa = sa > 0, pb = sb > 0, pc = sc > 0;
      if (pa === pb && pb === pc) continue;
      const edges = [];
      const cross = (u, v, su, sv) => {
        const k = su / (su - sv);
        xs.push(pos[u * 3] + k * (pos[v * 3] - pos[u * 3]));
        zs.push(pos[u * 3 + 2] + k * (pos[v * 3 + 2] - pos[u * 3 + 2]));
        edges.push(u < v ? u * 65536 + v : v * 65536 + u);
      };
      if (pa !== pb) cross(a, b, sa, sb);
      if (pb !== pc) cross(b, c, sb, sc);
      if (pc !== pa) cross(c, a, sc, sa);
      segEdges.push(edges[0], edges[1]);
    }
    const n = segEdges.length / 2;
    if (n === 0) return null;
    // 并查集：共享网格边的线段属于同一圈
    const parent = new Int32Array(n);
    for (let i = 0; i < n; i++) parent[i] = i;
    const find = (i) => {
      while (parent[i] !== i) {
        parent[i] = parent[parent[i]];
        i = parent[i];
      }
      return i;
    };
    const seen = new Map();
    for (let s = 0; s < n; s++) {
      for (let e = 0; e < 2; e++) {
        const key = segEdges[s * 2 + e];
        const other = seen.get(key);
        if (other === undefined) seen.set(key, s);
        else {
          const ra = find(s);
          const rb = find(other);
          if (ra !== rb) parent[ra] = rb;
        }
      }
    }
    const groups = new Map();
    for (let s = 0; s < n; s++) {
      const r = find(s);
      let g = groups.get(r);
      if (!g) groups.set(r, (g = []));
      g.push(s);
    }
    let best = null;
    let bestWidth = -1;
    for (const segs of groups.values()) {
      let minX = Infinity;
      let maxX = -Infinity;
      let sumX = 0;
      for (const s of segs) {
        for (const p of [s * 2, s * 2 + 1]) {
          const x = xs[p];
          sumX += x;
          if (x < minX) minX = x;
          if (x > maxX) maxX = x;
        }
      }
      const cx = sumX / (segs.length * 2);
      const width = maxX - minX;
      if (Math.abs(cx) < 0.03 && minX < 0 && maxX > 0 && width > bestWidth) {
        bestWidth = width;
        best = segs;
      }
    }
    if (!best) return null;
    const pts = new Float64Array(best.length * 4);
    best.forEach((s, i) => {
      pts[i * 4] = xs[s * 2];
      pts[i * 4 + 1] = zs[s * 2];
      pts[i * 4 + 2] = xs[s * 2 + 1];
      pts[i * 4 + 3] = zs[s * 2 + 1];
    });
    return pts;
  }

  /** 关节中心 = 关节立方体顶点的平均值 */
  joint(pos, name) {
    const ids = this.asset.joints[name];
    let x = 0, y = 0, z = 0;
    for (const v of ids) {
      x += pos[v * 3];
      y += pos[v * 3 + 1];
      z += pos[v * 3 + 2];
    }
    return { x: x / ids.length, y: y / ids.length, z: z / ids.length };
  }

  /** 胸高：两侧乳点（固定的解剖标志点顶点）的平均高度 */
  bustY(pos) {
    const { landmarkIds: l } = this;
    return (pos[l['nipple-l'] * 3 + 1] + pos[l['nipple-r'] * 3 + 1]) / 2;
  }

  /** 臀高：两侧臀部最突出点（固定标志点）的平均高度 */
  hipY(pos) {
    const { landmarkIds: l } = this;
    return (pos[l['buttock-l'] * 3 + 1] + pos[l['buttock-r'] * 3 + 1]) / 2;
  }

  /** 裆部高度（会阴点） */
  crotchY(pos) {
    return pos[this.landmarkIds.crotch * 3 + 1];
  }

  /** 在 [lo, hi]（相对身高）内扫描围度，取最小/最大值，再在附近细化 */
  scan(pos, ext, lo, hi, findMax, index = this.sliceIndex(pos)) {
    const { floor, height } = ext;
    const sample = (f) => this.girthAt(pos, floor + f * height, index);
    const n = 8;
    let bestF = lo;
    let bestG = findMax ? -Infinity : Infinity;
    for (let i = 0; i <= n; i++) {
      const f = lo + ((hi - lo) * i) / n;
      const g = sample(f);
      if (g <= 0) continue;
      if (findMax ? g > bestG : g < bestG) {
        bestG = g;
        bestF = f;
      }
    }
    // 黄金分割细化
    let a = Math.max(lo, bestF - (hi - lo) / n);
    let b = Math.min(hi, bestF + (hi - lo) / n);
    const sign = findMax ? -1 : 1;
    const phi = 0.381966;
    let c = a + phi * (b - a);
    let d = b - phi * (b - a);
    let fc = sign * sample(c);
    let fd = sign * sample(d);
    for (let k = 0; k < 5; k++) {
      if (fc < fd) {
        b = d;
        d = c;
        fd = fc;
        c = a + phi * (b - a);
        fc = sign * sample(c);
      } else {
        a = c;
        c = d;
        fc = fd;
        d = b - phi * (b - a);
        fd = sign * sample(d);
      }
    }
    const refinedF = fc < fd ? c : d;
    const refinedG = sign * Math.min(fc, fd);
    const useRefined = findMax ? refinedG > bestG : refinedG < bestG;
    return useRefined ? { y: floor + refinedF * height, girth: refinedG } : { y: floor + bestF * height, girth: bestG };
  }

  /** 全部测量（米 / 千克），scale 为最终统一缩放系数 */
  measure(pos, scale = 1, only = null) {
    const ext = this.extent(pos);
    const want = (k) => !only || only.includes(k);
    const out = { height: ext.height * scale };
    const index = want('bust') || want('waist') || want('hip') ? this.sliceIndex(pos) : null;
    if (want('bust')) out.bust = this.girthAt(pos, this.bustY(pos), index) * scale;
    if (want('waist')) out.waist = this.scan(pos, ext, 0.58, 0.7, false, index).girth * scale;
    if (want('hip')) out.hip = this.girthAt(pos, this.hipY(pos), index) * scale;
    if (want('inseam')) out.inseam = (this.crotchY(pos) - ext.floor) * scale;
    if (want('shoulder')) out.shoulder = this.shoulderWidth(pos) * scale;
    if (want('mass')) out.mass = this.massKg(pos, scale);
    return out;
  }

  /** 肩宽（近似总肩宽）：两侧肩关节中心距离加上肩峰到关节中心的外侧余量 */
  shoulderWidth(pos) {
    const l = this.joint(pos, 'l-shoulder');
    const r = this.joint(pos, 'r-shoulder');
    return Math.hypot(l.x - r.x, l.y - r.y, l.z - r.z) + SHOULDER_EXTRA;
  }

  /** 关键高度（米），供衣物生成使用 */
  landmarks(pos) {
    const ext = this.extent(pos);
    const index = this.sliceIndex(pos);
    const bust = this.bustY(pos);
    const waist = this.scan(pos, ext, 0.58, 0.7, false, index).y;
    const hip = this.hipY(pos);
    const crotch = this.crotchY(pos);
    return { ...ext, bust, waist, hip, crotch };
  }
}

// 肩宽：关节中心距离 + 两侧肩峰外缘与绕过后背的余量（米）。
// 标定：默认女性/男性体型的关节中心距约 30.7/37.3cm，对照 GB/T 1335 中 160/84A、170/88A 的总肩宽 39.4/43.6cm。
export const SHOULDER_EXTRA = 0.08;

/** 线段端点组成的点集的凸包周长（x,z 平面） */
export function hullPerimeter(pts) {
  const n = pts.length / 2;
  const idx = Array.from({ length: n }, (_, i) => i);
  idx.sort((i, j) => pts[i * 2] - pts[j * 2] || pts[i * 2 + 1] - pts[j * 2 + 1]);
  const cross = (o, a, b) =>
    (pts[a * 2] - pts[o * 2]) * (pts[b * 2 + 1] - pts[o * 2 + 1]) - (pts[a * 2 + 1] - pts[o * 2 + 1]) * (pts[b * 2] - pts[o * 2]);
  const lower = [];
  for (const i of idx) {
    while (lower.length >= 2 && cross(lower[lower.length - 2], lower[lower.length - 1], i) <= 0) lower.pop();
    lower.push(i);
  }
  const upper = [];
  for (let k = idx.length - 1; k >= 0; k--) {
    const i = idx[k];
    while (upper.length >= 2 && cross(upper[upper.length - 2], upper[upper.length - 1], i) <= 0) upper.pop();
    upper.push(i);
  }
  const hull = lower.slice(0, -1).concat(upper.slice(0, -1));
  let per = 0;
  for (let k = 0; k < hull.length; k++) {
    const a = hull[k];
    const b = hull[(k + 1) % hull.length];
    per += Math.hypot(pts[a * 2] - pts[b * 2], pts[a * 2 + 1] - pts[b * 2 + 1]);
  }
  return per;
}
