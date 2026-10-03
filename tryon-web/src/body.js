// 参数化人台：根据身高、体重、三围、肩宽、腿长生成程序化的 3D 人体（单位：米，Y 轴向上，面向 +Z）。
//
// 思路：躯干由一系列水平截面（超椭圆）放样而成，截面尺寸由三围换算（周长 → 椭圆半轴），
// 胸部/臀部用高斯隆起微调轮廓；四肢是沿骨架路径的变径管；头、手、脚为椭球。
// 所有尺寸都通过 BodyShape 对外暴露，衣物外壳复用同一套截面函数并整体外扩，从而贴合身形。
import * as THREE from 'three';
import {
  clamp,
  ellipseFromCircumference,
  ellipsoidGeometry,
  lerp,
  loftGeometry,
  monotoneCubic,
  superellipseRing,
  tubeRings,
} from './geometry.js';

const cm = (v) => v / 100;

/** 标准化输入参数（缺省值为国标 160/84A 女性） */
export function normalizeBody(p = {}) {
  const heightCm = clamp(Number(p.heightCm) || 160, 100, 230);
  return {
    gender: p.gender || 'FEMALE',
    heightCm,
    weightKg: clamp(Number(p.weightKg) || 52, 25, 250),
    bustCm: clamp(Number(p.bustCm) || 84, 50, 180),
    waistCm: clamp(Number(p.waistCm) || 67, 40, 180),
    hipCm: clamp(Number(p.hipCm) || 90, 55, 190),
    shoulderCm: clamp(Number(p.shoulderCm) || heightCm * 0.24, 25, 65),
    inseamCm: clamp(Number(p.inseamCm) || heightCm * 0.45, heightCm * 0.35, heightCm * 0.55),
    skinColor: p.skinColor || '#e9cdb8',
  };
}

/**
 * 身体形状描述：提供躯干、腿、手臂在任意高度/位置的截面，供人台与衣物共同使用。
 */
export function createBodyShape(input) {
  const p = normalizeBody(input);
  const H = cm(p.heightCm);
  const g = p.gender === 'MALE' ? 1 : p.gender === 'NEUTRAL' ? 0.5 : 0; // 0 女 → 1 男
  const bmi = p.weightKg / (cm(p.heightCm) ** 2);
  const soft = clamp((bmi - 21) / 10, -0.4, 1); // 体脂“柔软度”，影响腹部与四肢

  // ---------------------------------------------------------------- 关键高度
  const y = {
    top: H,
    chin: H * 0.868,
    neckBase: H * lerp(0.84, 0.834, g),
    shoulder: H * lerp(0.812, 0.816, g),
    armpit: H * lerp(0.748, 0.742, g),
    bust: H * lerp(0.718, 0.728, g),
    underbust: H * lerp(0.684, 0.70, g),
    waist: H * lerp(0.618, 0.602, g),
    abdomen: H * lerp(0.568, 0.556, g),
    hip: H * lerp(0.515, 0.505, g),
    crotch: Math.min(cm(p.inseamCm), H * 0.49),
    knee: H * 0.285,
    calf: H * 0.215,
    ankle: H * 0.048,
  };

  // ---------------------------------------------------------------- 围度 → 截面半轴
  const bust = ellipseFromCircumference(cm(p.bustCm) * lerp(0.95, 1.0, g), lerp(0.74, 0.66, g));
  const underC = lerp(cm(p.bustCm) - cm(12), cm(p.bustCm) * 0.97, g);
  const under = ellipseFromCircumference(underC, lerp(0.72, 0.68, g));
  const waist = ellipseFromCircumference(cm(p.waistCm), lerp(0.74, 0.8, g) + soft * 0.06);
  const abdomenC = lerp(cm(p.waistCm), cm(p.hipCm), 0.55) + soft * cm(2);
  const abdomen = ellipseFromCircumference(abdomenC, lerp(0.72, 0.78, g) + soft * 0.05);
  const hip = ellipseFromCircumference(cm(p.hipCm) * 0.97, lerp(0.7, 0.74, g));
  const armpit = ellipseFromCircumference(cm(p.bustCm) * lerp(0.94, 1.0, g), 0.62);
  const shoulderHalf = cm(p.shoulderCm) / 2;
  const neckC = cm(lerp(0.2 * p.heightCm + 1, 0.22 * p.heightCm + 1.5, g)) * (1 + soft * 0.08);
  const neckR = neckC / (2 * Math.PI);

  // 胸部/臀部隆起（米）
  const bustProj = g < 1 ? Math.max(0, cm(p.bustCm) - underC) * 0.18 * (1 - g) : 0;
  const buttProj = cm(lerp(1.6, 0.8, g)) + soft * cm(0.8);

  // 躯干控制截面（自下而上）
  const controls = [
    // 裆部收成圆润的底部，两侧由大腿覆盖
    { y: y.crotch - 0.014, a: hip.a * 0.3, b: hip.b * 0.4, bust: 0, butt: 0 },
    { y: y.crotch + 0.012, a: hip.a * 0.74, b: hip.b * 0.74, bust: 0, butt: buttProj * 0.2 },
    { y: y.crotch + 0.04, a: hip.a * 0.95, b: hip.b * 0.9, bust: 0, butt: buttProj * 0.55 },
    { y: y.hip, a: hip.a, b: hip.b, bust: 0, butt: buttProj },
    { y: y.abdomen, a: abdomen.a, b: abdomen.b, bust: 0, butt: buttProj * 0.3 },
    { y: y.waist, a: waist.a, b: waist.b, bust: 0, butt: 0 },
    { y: y.underbust, a: under.a, b: under.b, bust: bustProj * 0.25, butt: 0 },
    { y: y.bust, a: bust.a, b: bust.b, bust: bustProj, butt: 0 },
    { y: y.armpit, a: Math.max(armpit.a, bust.a * 0.98), b: armpit.b, bust: bustProj * 0.35, butt: 0 },
    { y: y.shoulder - 0.012, a: shoulderHalf * 0.86, b: bust.b * 0.72, bust: 0, butt: 0 },
    { y: y.shoulder + 0.018, a: shoulderHalf * 0.56, b: Math.max(neckR * 1.5, bust.b * 0.55), bust: 0, butt: 0 },
    { y: y.neckBase - 0.012, a: neckR * 1.5, b: neckR * 1.3, bust: 0, butt: 0 },
    { y: y.neckBase, a: neckR * 1.04, b: neckR * 1.0, bust: 0, butt: 0 },
  ];
  const ys = controls.map((c) => c.y);
  const fa = monotoneCubic(ys, controls.map((c) => c.a));
  const fb = monotoneCubic(ys, controls.map((c) => c.b));
  const fBust = monotoneCubic(ys, controls.map((c) => c.bust));
  const fButt = monotoneCubic(ys, controls.map((c) => c.butt));
  // 躯干略微前倾的中心线：胸部稍前、臀部稍后
  const fCz = monotoneCubic(ys, controls.map((c) => (c.y > y.waist ? cm(0.6) : c.y > y.hip - 0.05 ? -cm(0.6) : 0)));

  /** 躯干在高度 yy 处的截面 */
  function torsoAt(yy) {
    return { a: fa(yy), b: fb(yy), cz: fCz(yy), bust: fBust(yy), butt: fButt(yy) };
  }

  /** 截面隆起函数（胸部在前方两侧，臀部在后方两侧） */
  function bumpFor(sec) {
    if (sec.bust <= 0 && sec.butt <= 0) return null;
    return (theta, x, z) => {
      let dz = 0;
      if (z > 0 && sec.bust > 0) {
        const s = sec.a * 0.24;
        const k = Math.exp(-((Math.abs(x) - sec.a * 0.42) ** 2) / (2 * s * s));
        dz += sec.bust * k * Math.cos(theta) ** 0.5;
      }
      if (z < 0 && sec.butt > 0) {
        const s = sec.a * 0.3;
        const k = Math.exp(-((Math.abs(x) - sec.a * 0.36) ** 2) / (2 * s * s));
        dz -= sec.butt * k * (-Math.cos(theta)) ** 0.5;
      }
      return [0, dz];
    };
  }

  // ---------------------------------------------------------------- 腿
  const thighC = cm(p.hipCm) * lerp(0.58, 0.56, g) * (1 + soft * 0.04);
  const kneeC = cm(p.hipCm) * 0.4;
  const calfC = cm(p.hipCm) * lerp(0.38, 0.4, g);
  const ankleC = cm(p.hipCm) * 0.235;
  const legControls = [
    { y: y.crotch + 0.06, r: thighC / (2 * Math.PI) * 1.02 },
    { y: y.crotch - 0.02, r: thighC / (2 * Math.PI) },
    { y: lerp(y.crotch, y.knee, 0.5), r: lerp(thighC, kneeC, 0.45) / (2 * Math.PI) },
    { y: y.knee + 0.02, r: kneeC / (2 * Math.PI) },
    { y: y.calf + 0.04, r: calfC / (2 * Math.PI) },
    { y: lerp(y.calf, y.ankle, 0.5), r: lerp(calfC, ankleC, 0.6) / (2 * Math.PI) },
    { y: y.ankle, r: ankleC / (2 * Math.PI) },
  ].reverse(); // 递增
  const legR = monotoneCubic(legControls.map((c) => c.y), legControls.map((c) => c.r));
  const hipJointX = hip.a * 0.48;
  const legX = monotoneCubic([y.ankle, y.knee, y.crotch + 0.06], [hipJointX * 0.78, hipJointX * 0.86, hipJointX]);

  function legAt(side, yy) {
    return { cx: side * legX(yy), cz: 0, r: legR(yy) };
  }

  // ---------------------------------------------------------------- 手臂
  const upperArmC = cm(p.bustCm) * lerp(0.31, 0.33, g) * (1 + soft * 0.05);
  const armLen = H * 0.335;
  const armAngle = THREE.MathUtils.degToRad(11); // A 字站姿
  const armR = (t) => {
    // t: 0 肩 → 1 腕
    const c = monotoneCubic(
      [0, 0.12, 0.45, 0.55, 0.75, 1],
      [upperArmC * 1.12, upperArmC, upperArmC * 0.86, upperArmC * 0.84, upperArmC * 0.86, upperArmC * 0.56],
    )(t);
    return c / (2 * Math.PI);
  };
  function armPath(side) {
    const start = new THREE.Vector3(side * (shoulderHalf - armR(0.05) * 1.05), y.shoulder - armR(0) * 0.62, 0);
    const dir = new THREE.Vector3(side * Math.sin(armAngle), -Math.cos(armAngle), 0);
    const elbow = start.clone().add(dir.clone().multiplyScalar(armLen * 0.55)).add(new THREE.Vector3(0, 0, -0.008));
    const wrist = start.clone().add(dir.clone().multiplyScalar(armLen)).add(new THREE.Vector3(0, 0, 0.01));
    return [start, start.clone().lerp(elbow, 0.5), elbow, elbow.clone().lerp(wrist, 0.5), wrist];
  }

  const headH = H * 0.13;
  const footLen = H * 0.152;

  return {
    params: p,
    H,
    y,
    soft,
    neckR,
    shoulderHalf,
    hipJointX,
    headH,
    footLen,
    torsoAt,
    bumpFor,
    legAt,
    armR,
    armPath,
    hipA: hip.a,
    hipB: hip.b,
  };
}

export const TORSO_EXPONENT = 2.15;

/** 生成人台网格 */
export function buildMannequin(shape, material) {
  const group = new THREE.Group();
  group.name = 'mannequin';
  const { y } = shape;
  const SEG = 48;

  // 躯干
  const rings = [];
  const steps = 56;
  for (let i = 0; i <= steps; i++) {
    const yy = THREE.MathUtils.lerp(y.crotch - 0.014, y.neckBase, i / steps);
    const sec = shape.torsoAt(yy);
    rings.push(superellipseRing(0, yy, sec.cz, sec.a, sec.b, SEG, TORSO_EXPONENT, shape.bumpFor(sec)));
  }
  group.add(new THREE.Mesh(loftGeometry(rings, { capBottom: true, capTop: true }), material));

  // 颈部
  const neckRings = tubeRings(
    [new THREE.Vector3(0, y.neckBase - 0.02, 0.0), new THREE.Vector3(0, (y.neckBase + y.chin) / 2, 0.004), new THREE.Vector3(0, y.chin + 0.02, 0.01)],
    (t) => {
      const r = shape.neckR * (1.12 - 0.12 * Math.min(1, t * 2));
      return [r, r * 0.95];
    },
    8,
    32,
  );
  group.add(new THREE.Mesh(loftGeometry(neckRings), material));

  // 头部（无五官的人台头）
  const head = new THREE.Mesh(ellipsoidGeometry(shape.headH * 0.36, shape.headH * 0.52, shape.headH * 0.44), material);
  head.position.set(0, y.chin + shape.headH * 0.47, 0.012);
  group.add(head);

  // 腿与脚
  for (const side of [-1, 1]) {
    const legPath = [];
    const yTop = y.crotch + 0.08;
    for (let i = 0; i <= 6; i++) {
      const yy = THREE.MathUtils.lerp(yTop, y.ankle, i / 6);
      const l = shape.legAt(side, yy);
      legPath.push(new THREE.Vector3(l.cx, yy, l.cz));
    }
    const legRings = tubeRings(legPath, (t) => {
      const yy = THREE.MathUtils.lerp(yTop, y.ankle, t);
      const r = shape.legAt(side, yy).r;
      return [r, r * 1.04];
    }, 40, 28);
    group.add(new THREE.Mesh(loftGeometry(legRings), material));

    const ankle = shape.legAt(side, y.ankle);
    const foot = new THREE.Mesh(ellipsoidGeometry(shape.footLen * 0.2, y.ankle * 0.62, shape.footLen * 0.5), material);
    foot.position.set(ankle.cx * 1.04, y.ankle * 0.58, shape.footLen * 0.28);
    group.add(foot);
  }

  // 手臂与手（肩关节用球体圆滑过渡，盖住手臂顶端）
  for (const side of [-1, 1]) {
    const path = shape.armPath(side);
    const joint = new THREE.Mesh(ellipsoidGeometry(shape.armR(0) * 1.08, shape.armR(0) * 1.1, shape.armR(0) * 1.0, 28, 18), material);
    joint.position.copy(path[0]).add(new THREE.Vector3(0, shape.armR(0) * 0.12, 0));
    group.add(joint);
    const armRings = tubeRings(path, (t) => [shape.armR(t), shape.armR(t) * 0.94], 36, 24);
    group.add(new THREE.Mesh(loftGeometry(armRings), material));
    const wrist = path[path.length - 1];
    const handLen = shape.H * 0.105;
    const hand = new THREE.Mesh(ellipsoidGeometry(shape.armR(1) * 1.25, handLen * 0.5, shape.armR(1) * 0.55), material);
    hand.position.copy(wrist).add(new THREE.Vector3(side * 0.008, -handLen * 0.45, 0));
    hand.rotation.z = side * THREE.MathUtils.degToRad(6);
    group.add(hand);
  }
  return group;
}
