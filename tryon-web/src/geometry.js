// 几何工具：把“截面环”放样（loft）成网格，以及沿路径生成变径管（四肢、袖子、裤腿）。
import * as THREE from 'three';

export const clamp = (v, lo, hi) => Math.min(hi, Math.max(lo, v));
export const lerp = (a, b, t) => a + (b - a) * t;
export const smoothstep = (e0, e1, x) => {
  const t = clamp((x - e0) / (e1 - e0), 0, 1);
  return t * t * (3 - 2 * t);
};

/** 由周长与“深/宽”比求椭圆半轴（Ramanujan 近似） */
export function ellipseFromCircumference(circumference, ratio) {
  const k = ratio;
  const h = ((1 - k) / (1 + k)) ** 2;
  const factor = Math.PI * (1 + k) * (1 + (3 * h) / (10 + Math.sqrt(4 - 3 * h)));
  const a = circumference / factor;
  return { a, b: a * k };
}

/**
 * 单调三次插值（Fritsch–Carlson），用于沿身高方向平滑插值截面参数，避免过冲。
 * xs 递增；返回 f(x)。
 */
export function monotoneCubic(xs, ys) {
  const n = xs.length;
  const d = new Array(n - 1);
  const m = new Array(n);
  for (let i = 0; i < n - 1; i++) d[i] = (ys[i + 1] - ys[i]) / (xs[i + 1] - xs[i]);
  m[0] = d[0];
  m[n - 1] = d[n - 2];
  for (let i = 1; i < n - 1; i++) m[i] = d[i - 1] * d[i] <= 0 ? 0 : (d[i - 1] + d[i]) / 2;
  for (let i = 0; i < n - 1; i++) {
    if (d[i] === 0) {
      m[i] = 0;
      m[i + 1] = 0;
      continue;
    }
    const a = m[i] / d[i];
    const b = m[i + 1] / d[i];
    const s = a * a + b * b;
    if (s > 9) {
      const t = 3 / Math.sqrt(s);
      m[i] = t * a * d[i];
      m[i + 1] = t * b * d[i];
    }
  }
  return (x) => {
    if (x <= xs[0]) return ys[0];
    if (x >= xs[n - 1]) return ys[n - 1];
    let i = 0;
    while (i < n - 2 && x > xs[i + 1]) i++;
    const h = xs[i + 1] - xs[i];
    const t = (x - xs[i]) / h;
    const t2 = t * t;
    const t3 = t2 * t;
    return (
      (2 * t3 - 3 * t2 + 1) * ys[i] +
      (t3 - 2 * t2 + t) * h * m[i] +
      (-2 * t3 + 3 * t2) * ys[i + 1] +
      (t3 - t2) * h * m[i + 1]
    );
  };
}

/**
 * 放样：rings 为由下到上的截面环，每个环点数相同（首尾不重复）。
 * uv(ringIndex, j, point, theta) -> [u, v]，j ∈ [0, N]（第 N 个为接缝处的重复点）。
 * 生成的接缝处法线会做平均，避免出现明暗接缝。
 */
export function loftGeometry(rings, { uv = null, capBottom = false, capTop = false, closed = true } = {}) {
  const ringCount = rings.length;
  const n = rings[0].length;
  // 闭合环在末尾重复首点以承载接缝 UV；开放条带（如衣物前片）不重复
  const stride = closed ? n + 1 : n;
  const positions = [];
  const uvs = [];
  const indices = [];

  for (let r = 0; r < ringCount; r++) {
    for (let j = 0; j < stride; j++) {
      const p = rings[r][j % n];
      positions.push(p.x, p.y, p.z);
      const theta = (j / n) * Math.PI * 2;
      const t = uv ? uv(r, j, p, theta) : [j / n, r / (ringCount - 1)];
      uvs.push(t[0], t[1]);
    }
  }
  const quads = closed ? n : n - 1;
  for (let r = 0; r < ringCount - 1; r++) {
    for (let j = 0; j < quads; j++) {
      const a = r * stride + j;
      const b = a + 1;
      const c = a + stride;
      const d = c + 1;
      // 逆时针（从外部看）：环按 theta 递增排列
      indices.push(a, b, d, a, d, c);
    }
  }
  const addCap = (ringIndex, flip) => {
    const ring = rings[ringIndex];
    const center = new THREE.Vector3();
    ring.forEach((p) => center.add(p));
    center.divideScalar(ring.length);
    const centerIndex = positions.length / 3;
    positions.push(center.x, center.y, center.z);
    uvs.push(0.5, ringIndex === 0 ? 0 : 1);
    for (let j = 0; j < quads; j++) {
      const a = ringIndex * stride + j;
      const b = a + 1;
      if (flip) indices.push(centerIndex, b, a);
      else indices.push(centerIndex, a, b);
    }
  };
  if (capBottom) addCap(0, true);
  if (capTop) addCap(ringCount - 1, false);

  const geometry = new THREE.BufferGeometry();
  geometry.setAttribute('position', new THREE.Float32BufferAttribute(positions, 3));
  geometry.setAttribute('uv', new THREE.Float32BufferAttribute(uvs, 2));
  geometry.setIndex(indices);
  geometry.computeVertexNormals();
  if (closed) fixSeamNormals(geometry, ringCount, stride);
  return geometry;
}

function fixSeamNormals(geometry, ringCount, stride) {
  const normal = geometry.getAttribute('normal');
  for (let r = 0; r < ringCount; r++) {
    const a = r * stride;
    const b = a + stride - 1;
    const x = normal.getX(a) + normal.getX(b);
    const y = normal.getY(a) + normal.getY(b);
    const z = normal.getZ(a) + normal.getZ(b);
    const len = Math.hypot(x, y, z) || 1;
    normal.setXYZ(a, x / len, y / len, z / len);
    normal.setXYZ(b, x / len, y / len, z / len);
  }
  normal.needsUpdate = true;
}

/**
 * 在水平面上生成一个“超椭圆”截面环（θ=0 指向 +Z 正前方，θ 增大转向 +X）。
 * exponent=2 为椭圆，越大越接近圆角矩形。bump(θ, x, z) 可返回 [dx, dz] 用于胸部/臀部等局部隆起。
 */
export function superellipseRing(cx, y, cz, a, b, segments, exponent = 2.4, bump = null) {
  const ring = [];
  const e = 2 / exponent;
  for (let j = 0; j < segments; j++) {
    const theta = (j / segments) * Math.PI * 2;
    const s = Math.sin(theta);
    const c = Math.cos(theta);
    let x = a * Math.sign(s) * Math.abs(s) ** e;
    let z = b * Math.sign(c) * Math.abs(c) ** e;
    if (bump) {
      const [dx, dz] = bump(theta, x, z);
      x += dx;
      z += dz;
    }
    ring.push(new THREE.Vector3(cx + x, y, cz + z));
  }
  return ring;
}

/** 超椭圆的一段弧（θ0 → θ1，含两端），用于衣物的前片/后片 */
export function superellipseArc(cx, y, cz, a, b, theta0, theta1, count, exponent = 2.4, bump = null) {
  const ring = [];
  const e = 2 / exponent;
  for (let j = 0; j <= count; j++) {
    const theta = theta0 + ((theta1 - theta0) * j) / count;
    const s = Math.sin(theta);
    const c = Math.cos(theta);
    let x = a * Math.sign(s) * Math.abs(s) ** e;
    let z = b * Math.sign(c) * Math.abs(c) ** e;
    if (bump) {
      const [dx, dz] = bump(theta, x, z);
      x += dx;
      z += dz;
    }
    const v = new THREE.Vector3(cx + x, y, cz + z);
    v.userData = { xn: a > 0 ? x / a : 0, theta };
    ring.push(v);
  }
  return ring;
}

/**
 * 沿路径生成变径管。path 为点数组（自上而下），radius(t) 给出 t∈[0,1] 处的半径 [rx, rz]（截面可为椭圆）。
 * 使用平行移动标架，避免截面扭转。
 */
export function tubeRings(path, radius, samples, segments, ref = new THREE.Vector3(0, 0, 1)) {
  const curve = new THREE.CatmullRomCurve3(path, false, 'centripetal');
  const rings = [];
  let normal = null;
  for (let i = 0; i <= samples; i++) {
    const t = i / samples;
    const p = curve.getPointAt(t);
    const tangent = curve.getTangentAt(t).normalize();
    if (!normal) {
      normal = ref.clone().sub(tangent.clone().multiplyScalar(ref.dot(tangent))).normalize();
    } else {
      // 平行移动：把上一帧法线投影到新切线的法平面
      normal.sub(tangent.clone().multiplyScalar(normal.dot(tangent))).normalize();
    }
    const binormal = new THREE.Vector3().crossVectors(tangent, normal).normalize();
    const [rx, rz] = radius(t);
    const ring = [];
    for (let j = 0; j < segments; j++) {
      const phi = (j / segments) * Math.PI * 2;
      // phi=0 指向 normal（前方），与躯干环 θ 的约定一致
      const off = normal.clone().multiplyScalar(Math.cos(phi) * rz).add(binormal.clone().multiplyScalar(Math.sin(phi) * rx));
      ring.push(p.clone().add(off));
    }
    rings.push(ring);
  }
  return rings;
}

/** 椭球（头、手、脚） */
export function ellipsoidGeometry(rx, ry, rz, widthSegments = 32, heightSegments = 20) {
  const g = new THREE.SphereGeometry(1, widthSegments, heightSegments);
  g.scale(rx, ry, rz);
  return g;
}
