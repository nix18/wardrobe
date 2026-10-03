// 把 MakeHuman 默认的 A 字姿势（手臂外展约 40°）放低为自然站姿：
// 绕肩关节在冠状面内旋转手臂，按骨骼权重做线性蒙皮混合，肩部过渡自然。
// 旋转角按“手/前臂不与髋部、大腿相交”自动选取：体型越宽，手臂离身体越远。
import { PART } from './asset.js';

const DEG = Math.PI / 180;
const BODY_PARTS = new Set([PART.TORSO, PART.LEG_L_UP, PART.LEG_R_UP, PART.LEG_L_LO, PART.LEG_R_LO]);

/**
 * @param positions  已缩放到米的坐标（会被拷贝，不修改原数组）
 * @param options    clearance：手臂与身体之间至少留出的间隙（米），穿外套时应更大
 * @returns { positions, angles: {l, r}（与竖直方向夹角，弧度） }
 */
export function lowerArms(asset, positions, joint, { clearance = 0.012, minAngle = 7 * DEG, elbowBend = 14 * DEG } = {}) {
  // 先伸直肘部：默认姿势小臂向前弯约 40°，手伸在大腿前方，不像自然站立
  const out = straightenElbows(asset, positions, joint, elbowBend);
  positions = new Float32Array(out);
  const H = heightOf(asset, positions);
  const halfWidth = halfWidthProfile(asset, positions);
  const angles = {};
  for (const side of ['l', 'r']) {
    const sx = side === 'l' ? 1 : -1;
    const S = joint(positions, `${side}-shoulder`);
    const E = joint(positions, `${side}-elbow`);
    const W = joint(positions, `${side}-hand`);
    const current = Math.atan2(sx * (E.x - S.x), S.y - E.y);
    // 手的末端（指尖）沿前臂方向延伸约 0.1 倍身高
    const fl = Math.hypot(W.x - E.x, W.y - E.y, W.z - E.z) || 1;
    const F = { x: W.x + ((W.x - E.x) / fl) * H * 0.1, y: W.y + ((W.y - E.y) / fl) * H * 0.1, z: W.z };
    const probes = [
      [E, 0.042 * H / 1.65],
      [mid(E, W), 0.036 * H / 1.65],
      [W, 0.028 * H / 1.65],
      [mid(W, F), 0.022 * H / 1.65],
      [F, 0.012 * H / 1.65],
    ];
    let target = current;
    for (let a = minAngle; a < current; a += 0.5 * DEG) {
      const phi = sx * (current - a);
      const ok = probes.every(([P, r]) => {
        const q = rotateZ(P, S, -phi);
        return sx * q.x - r >= halfWidth(q.y, sx) + clearance;
      });
      if (ok) {
        target = a;
        break;
      }
    }
    angles[side] = target;
    const phi = -sx * (current - target);
    if (Math.abs(phi) < 1e-4) continue;
    const weights = side === 'l' ? asset.armL : asset.armR;
    const c = Math.cos(phi);
    const s = Math.sin(phi);
    for (let v = 0; v < asset.vertexCount; v++) {
      const w = weights[v] / 255;
      if (w === 0) continue;
      const i = v * 3;
      const dx = positions[i] - S.x;
      const dy = positions[i + 1] - S.y;
      const rx = S.x + dx * c - dy * s;
      const ry = S.y + dx * s + dy * c;
      out[i] = positions[i] + w * (rx - positions[i]);
      out[i + 1] = positions[i + 1] + w * (ry - positions[i + 1]);
    }
  }
  return { positions: out, angles };
}

/** 绕肘关节、在上臂与小臂所在平面内转动小臂，使屈肘角减小到 bend */
function straightenElbows(asset, positions, joint, bend) {
  const out = new Float32Array(positions);
  for (const side of ['l', 'r']) {
    const S = joint(positions, `${side}-shoulder`);
    const E = joint(positions, `${side}-elbow`);
    const W = joint(positions, `${side}-hand`);
    const u = norm(sub(E, S));
    const f = norm(sub(W, E));
    const current = Math.acos(Math.max(-1, Math.min(1, dot(u, f))));
    if (current <= bend) continue;
    const axis = norm(cross(f, u));
    if (!Number.isFinite(axis.x)) continue;
    const R = axisAngle(axis, current - bend);
    const weights = side === 'l' ? asset.foreL : asset.foreR;
    for (let v = 0; v < asset.vertexCount; v++) {
      const w = weights[v] / 255;
      if (w === 0) continue;
      const i = v * 3;
      const dx = positions[i] - E.x;
      const dy = positions[i + 1] - E.y;
      const dz = positions[i + 2] - E.z;
      const rx = E.x + R[0] * dx + R[1] * dy + R[2] * dz;
      const ry = E.y + R[3] * dx + R[4] * dy + R[5] * dz;
      const rz = E.z + R[6] * dx + R[7] * dy + R[8] * dz;
      out[i] += w * (rx - positions[i]);
      out[i + 1] += w * (ry - positions[i + 1]);
      out[i + 2] += w * (rz - positions[i + 2]);
    }
  }
  return out;
}

const sub = (a, b) => ({ x: a.x - b.x, y: a.y - b.y, z: a.z - b.z });
const dot = (a, b) => a.x * b.x + a.y * b.y + a.z * b.z;
const cross = (a, b) => ({ x: a.y * b.z - a.z * b.y, y: a.z * b.x - a.x * b.z, z: a.x * b.y - a.y * b.x });
const norm = (a) => {
  const l = Math.hypot(a.x, a.y, a.z);
  return { x: a.x / l, y: a.y / l, z: a.z / l };
};

/** 罗德里格斯旋转矩阵（行优先 3x3） */
function axisAngle(k, angle) {
  const c = Math.cos(angle);
  const s = Math.sin(angle);
  const t = 1 - c;
  return [
    t * k.x * k.x + c, t * k.x * k.y - s * k.z, t * k.x * k.z + s * k.y,
    t * k.x * k.y + s * k.z, t * k.y * k.y + c, t * k.y * k.z - s * k.x,
    t * k.x * k.z - s * k.y, t * k.y * k.z + s * k.x, t * k.z * k.z + c,
  ];
}

function mid(a, b) {
  return { x: (a.x + b.x) / 2, y: (a.y + b.y) / 2, z: (a.z + b.z) / 2 };
}

/** 绕过点 C、平行于 z 轴的轴旋转 */
function rotateZ(P, C, phi) {
  const c = Math.cos(phi);
  const s = Math.sin(phi);
  const dx = P.x - C.x;
  const dy = P.y - C.y;
  return { x: C.x + dx * c - dy * s, y: C.y + dx * s + dy * c, z: P.z };
}

function heightOf(asset, positions) {
  let lo = Infinity;
  let hi = -Infinity;
  const t = asset.groups.body;
  for (let k = 0; k < t.length; k++) {
    const y = positions[t[k] * 3 + 1];
    if (y < lo) lo = y;
    if (y > hi) hi = y;
  }
  return hi - lo;
}

/** 躯干与腿在各高度、左右两侧的最大横向半宽（1cm 分箱） */
function halfWidthProfile(asset, positions) {
  let lo = Infinity;
  let hi = -Infinity;
  for (let v = 0; v < asset.vertexCount; v++) {
    if (!BODY_PARTS.has(asset.part[v])) continue;
    const y = positions[v * 3 + 1];
    if (y < lo) lo = y;
    if (y > hi) hi = y;
  }
  const bin = 0.01;
  const n = Math.ceil((hi - lo) / bin) + 1;
  const left = new Float32Array(n);
  const right = new Float32Array(n);
  for (let v = 0; v < asset.vertexCount; v++) {
    if (!BODY_PARTS.has(asset.part[v])) continue;
    const x = positions[v * 3];
    const b = Math.round((positions[v * 3 + 1] - lo) / bin);
    if (x > 0) left[b] = Math.max(left[b], x);
    else right[b] = Math.max(right[b], -x);
  }
  return (y, sx) => {
    const b = Math.round((y - lo) / bin);
    const arr = sx > 0 ? left : right;
    let m = 0;
    for (let k = b - 2; k <= b + 2; k++) if (k >= 0 && k < n) m = Math.max(m, arr[k]);
    return m;
  };
}
