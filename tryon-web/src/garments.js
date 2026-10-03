// 衣物外壳：复用人台的截面函数整体外扩（放松量），按版型截取高度范围生成“布料壳”，
// 再把衣物照片按区域映射到前片/后片/袖子/裤腿上。这是一种轻量的“模拟试穿”，不做布料物理仿真。
import * as THREE from 'three';
import { TORSO_EXPONENT } from './body.js';
import { clamp, lerp, loftGeometry, smoothstep, superellipseArc, tubeRings } from './geometry.js';

/** 放松量（米，半径方向） */
const EASE = { TIGHT: 0.005, REGULAR: 0.013, LOOSE: 0.028 };
const OUTER_EXTRA = 0.016;
const SEG = 40; // 半圈的分段数

/** 不同版型在照片中的取样区域（u0,u1,v0,v1，v=1 为照片顶部） */
const REGIONS = {
  TOP: { torso: [0.2, 0.8, 0.0, 1.0], sleeveL: [0.03, 0.22], sleeveR: [0.78, 0.97] },
  OUTERWEAR: { torso: [0.2, 0.8, 0.0, 1.0], sleeveL: [0.03, 0.22], sleeveR: [0.78, 0.97] },
  DRESS: { torso: [0.1, 0.9, 0.0, 1.0], sleeveL: [0.0, 0.15], sleeveR: [0.85, 1.0] },
  SKIRT: { torso: [0.0, 1.0, 0.0, 1.0] },
  PANTS: { pelvis: [0.0, 1.0, 0.72, 1.0], legL: [0.0, 0.5, 0.0, 0.76], legR: [0.5, 1.0, 0.0, 0.76] },
  SHORTS: { pelvis: [0.0, 1.0, 0.55, 1.0], legL: [0.0, 0.5, 0.0, 0.6], legR: [0.5, 1.0, 0.0, 0.6] },
};

const SLEEVE_T = { NONE: 0, SHORT: 0.33, ELBOW: 0.52, THREE_QUARTER: 0.74, LONG: 1.0 };

/**
 * @param shape   createBodyShape 的结果
 * @param spec    { type, sleeve, fit, length(0..1), backMode('texture'|'color'), layer(0|1) }
 * @param tex     { texture, color }（textures.js 生成；texture 可为空则使用纯色）
 */
export function buildGarment(shape, spec, tex) {
  const mats = makeMaterials(tex, spec);
  switch (spec.type) {
    case 'TOP':
      return buildUpper(shape, spec, mats, false);
    case 'OUTERWEAR':
      return buildUpper(shape, spec, mats, true);
    case 'DRESS':
      return buildDress(shape, spec, mats);
    case 'SKIRT':
      return buildSkirt(shape, spec, mats);
    case 'PANTS':
    case 'SHORTS':
      return buildPants(shape, spec, mats);
    case 'SHOES':
      return buildShoes(shape, spec, mats);
    case 'HAT':
      return buildHat(shape, spec, mats);
    default:
      return null;
  }
}

function makeMaterials(tex, spec) {
  const color = new THREE.Color(tex?.color || '#9aa3ad');
  const common = { roughness: 0.88, metalness: 0.0, side: THREE.DoubleSide };
  const front = tex?.texture
    ? new THREE.MeshStandardMaterial({ ...common, map: tex.texture })
    : new THREE.MeshStandardMaterial({ ...common, color });
  const plain = new THREE.MeshStandardMaterial({ ...common, color });
  const back = spec.backMode === 'color' ? plain : front;
  return { front, back, plain, color };
}

const easeOf = (spec, outer) => (EASE[spec.fit] ?? EASE.REGULAR) + (outer ? OUTER_EXTRA : 0) + (spec.layer || 0) * 0.006;

// ------------------------------------------------------------------ 截面

/**
 * 衣物在高度 yy 处的截面（已含放松量）。低于裆部时，截面包住双腿（裙装/长外套）。
 * flare：下摆外扩系数；flareFrom：从该高度开始外扩。
 */
function shellSection(shape, yy, ease, { flare = 0, flareFrom = null, hem = null, drape = false } = {}) {
  const { y } = shape;
  const yc = Math.max(yy, y.crotch + 0.03);
  const sec = shape.torsoAt(yc);
  let a = sec.a + ease;
  let b = sec.b + ease;
  if (yy < y.crotch + 0.06) {
    // 低于裆部：包住双腿
    const l = shape.legAt(1, Math.max(yy, y.ankle));
    a = Math.max(a * 0.92, l.cx + l.r + ease);
    b = Math.max(b * 0.95, l.r * 1.3 + ease);
  }
  const draped = drape && yy < y.hip;
  if (draped) {
    // 裙摆/长外套从臀部自然垂下，不随腿部内收
    const h = shape.torsoAt(y.hip);
    a = Math.max(a, h.a + ease);
    b = Math.max(b, h.b + ease);
  }
  if (flare > 0 && flareFrom != null && hem != null && yy < flareFrom) {
    const t = smoothstep(flareFrom, hem, yy);
    a *= 1 + flare * t;
    b *= 1 + flare * 0.75 * t;
  }
  const bump = yy > y.crotch && !draped ? shape.bumpFor({ ...sec, a, b }) : null;
  return { a, b, cz: sec.cz, bump };
}

/**
 * 前后两片外壳。uvFn(yy, xn, isBack) → [u, v]；xn∈[-1,1] 为截面内的横向位置。
 */
function shellMeshes(shape, yBottom, yTop, steps, sectionAt, mats, uvFn) {
  const group = new THREE.Group();
  const halves = [
    { from: -Math.PI / 2, to: Math.PI / 2, back: false },
    { from: Math.PI / 2, to: (Math.PI * 3) / 2, back: true },
  ];
  for (const half of halves) {
    const rings = [];
    for (let i = 0; i <= steps; i++) {
      const yy = lerp(yBottom, yTop, i / steps);
      const s = sectionAt(yy);
      rings.push(superellipseArc(0, yy, s.cz, s.a, s.b, half.from, half.to, SEG, TORSO_EXPONENT, s.bump));
    }
    const geometry = loftGeometry(rings, {
      closed: false,
      uv: (r, j, p) => uvFn(p.y, p.userData?.xn ?? 0, half.back),
    });
    group.add(new THREE.Mesh(geometry, half.back ? mats.back : mats.front));
  }
  return group;
}

/** 把 t∈[0,1] 映射到区域 [a,b] */
const mapTo = (range, t) => range[0] + (range[1] - range[0]) * clamp(t, 0, 1);

/** 横向坐标：前片从左到右；后片镜像，使从背后看时图案方向正确 */
const uFrom = (xn, isBack) => (isBack ? 0.5 - 0.5 * xn : 0.5 + 0.5 * xn);

// ------------------------------------------------------------------ 上装 / 外套

function hemOfUpper(shape, length, outer) {
  const { y } = shape;
  if (outer) {
    // 外套：0 短款（腰下）… 0.5 及臀 … 1 长款（膝下）
    return length <= 0.5 ? lerp(y.waist - 0.02, y.crotch - 0.02, length / 0.5) : lerp(y.crotch - 0.02, y.knee - 0.04, (length - 0.5) / 0.5);
  }
  // 上衣：0 露脐 … 0.5 常规（臀部上沿）… 1 长款
  return length <= 0.5 ? lerp(y.waist + 0.04, y.hip - 0.01, length / 0.5) : lerp(y.hip - 0.01, y.crotch - 0.07, (length - 0.5) / 0.5);
}

function buildUpper(shape, spec, mats, outer) {
  const { y } = shape;
  const group = new THREE.Group();
  const ease = easeOf(spec, outer);
  const length = spec.length ?? (outer ? 0.5 : 0.5);
  const yTop = y.neckBase - (outer ? 0.012 : 0.006);
  const yBottom = hemOfUpper(shape, length, outer);
  const regions = REGIONS[outer ? 'OUTERWEAR' : 'TOP'];
  const loose = spec.fit === 'LOOSE';

  const sectionAt = (yy) => {
    // 宽松款腰部不收：用胸围与臀围中较大者
    const s = shellSection(shape, yy, ease, {
      flare: outer && length > 0.5 ? 0.12 : 0,
      flareFrom: y.hip,
      hem: yBottom,
      drape: outer || loose,
    });
    if (loose && yy < y.bust && yy > y.crotch) {
      const chest = shape.torsoAt(y.bust);
      s.a = Math.max(s.a, chest.a + ease * 0.9);
      s.b = Math.max(s.b, chest.b + ease * 0.6);
    }
    return s;
  };
  group.add(
    shellMeshes(shape, yBottom, yTop, 44, sectionAt, mats, (yy, xn, isBack) => {
      const t = (yy - yBottom) / (yTop - yBottom);
      return [mapTo(regions.torso, uFrom(xn, isBack)), mapTo([regions.torso[2], regions.torso[3]], t)];
    }),
  );

  const sleeve = outer && (!spec.sleeve || spec.sleeve === 'NONE') ? 'LONG' : spec.sleeve || 'SHORT';
  const sleeveT = SLEEVE_T[sleeve] ?? 0.33;
  if (sleeveT > 0) {
    for (const side of [-1, 1]) {
      group.add(buildSleeve(shape, side, sleeveT, ease, loose, mats, side < 0 ? regions.sleeveL : regions.sleeveR));
    }
  }
  return group;
}

function buildSleeve(shape, side, sleeveT, ease, loose, mats, range) {
  const path = shape.armPath(side);
  const curve = new THREE.CatmullRomCurve3(path, false, 'centripetal');
  const pts = [];
  const n = 6;
  for (let i = 0; i <= n; i++) pts.push(curve.getPointAt(clamp((sleeveT * i) / n, 0, 1)));
  // 起点略微伸入肩部，盖住衣身与袖子的交界
  pts[0] = pts[0].clone().add(new THREE.Vector3(-side * 0.012, 0.012, 0));
  const extra = ease * 1.6 + (loose ? 0.012 : 0.004);
  const rings = tubeRings(
    pts,
    (t) => {
      const at = clamp(t * sleeveT, 0, 1);
      const r = shape.armR(at) + extra + (loose ? 0.01 * t : 0);
      return [r, r * 0.96];
    },
    18,
    28,
  );
  const vTop = 1.0;
  const vBottom = 1.0 - clamp(0.25 + sleeveT * 0.7, 0, 1);
  const geometry = loftGeometry(rings, {
    uv: (r, j, p, phi) => [mapTo(range, 0.5 - 0.5 * Math.sin(phi)), lerp(vTop, vBottom, r / (rings.length - 1))],
  });
  return new THREE.Mesh(geometry, mats.front);
}

// ------------------------------------------------------------------ 连衣裙 / 半身裙

function hemOfSkirt(shape, length) {
  const { y } = shape;
  // 0 超短（大腿中上）… 0.5 及膝 … 1 及踝
  return length <= 0.5 ? lerp(y.crotch - 0.1, y.knee + 0.02, length / 0.5) : lerp(y.knee + 0.02, y.ankle + 0.06, (length - 0.5) / 0.5);
}

const FLARE = { TIGHT: 0.04, REGULAR: 0.28, LOOSE: 0.6 };

function buildDress(shape, spec, mats) {
  const { y } = shape;
  const group = new THREE.Group();
  const ease = easeOf(spec, false);
  const length = spec.length ?? 0.5;
  const yTop = y.neckBase - 0.03;
  const yBottom = hemOfSkirt(shape, length);
  const flare = FLARE[spec.fit] ?? FLARE.REGULAR;
  const sectionAt = (yy) => {
    // 上身合体，腰线以下按 A 字外扩
    const e = yy > y.waist ? ease * 0.7 : ease;
    return shellSection(shape, yy, e, { flare, flareFrom: y.hip, hem: yBottom, drape: true });
  };
  group.add(
    shellMeshes(shape, yBottom, yTop, 64, sectionAt, mats, (yy, xn, isBack) => {
      const t = (yy - yBottom) / (yTop - yBottom);
      return [mapTo(REGIONS.DRESS.torso, uFrom(xn, isBack)), t];
    }),
  );
  const sleeveT = SLEEVE_T[spec.sleeve || 'NONE'] ?? 0;
  if (sleeveT > 0) {
    for (const side of [-1, 1]) {
      group.add(buildSleeve(shape, side, sleeveT, ease, false, mats, side < 0 ? REGIONS.DRESS.sleeveL : REGIONS.DRESS.sleeveR));
    }
  }
  return group;
}

function buildSkirt(shape, spec, mats) {
  const { y } = shape;
  const ease = easeOf(spec, false);
  const length = spec.length ?? 0.5;
  const yTop = y.waist + 0.015;
  const yBottom = hemOfSkirt(shape, length);
  const flare = FLARE[spec.fit] ?? FLARE.REGULAR;
  const sectionAt = (yy) => {
    // 腰头贴合
    const e = lerp(0.004, ease, smoothstep(yTop, y.hip, yy));
    return shellSection(shape, yy, e, { flare, flareFrom: y.hip, hem: yBottom, drape: true });
  };
  return shellMeshes(shape, yBottom, yTop, 40, sectionAt, mats, (yy, xn, isBack) => {
    const t = (yy - yBottom) / (yTop - yBottom);
    return [mapTo(REGIONS.SKIRT.torso, uFrom(xn, isBack)), t];
  });
}

// ------------------------------------------------------------------ 裤装

function buildPants(shape, spec, mats) {
  const { y } = shape;
  const group = new THREE.Group();
  const shorts = spec.type === 'SHORTS';
  const regions = REGIONS[shorts ? 'SHORTS' : 'PANTS'];
  const ease = easeOf(spec, false) * 0.7;
  const length = spec.length ?? (shorts ? 0.4 : 1);
  const yTop = y.waist + 0.012;
  const yCrotch = y.crotch + 0.012;
  const hem = shorts ? lerp(y.crotch - 0.05, y.knee + 0.04, length) : lerp(y.calf + 0.02, y.ankle - 0.004, length);

  // 裆部以上：贴合腰臀的“裤腰”外壳
  const pelvisSection = (yy) => {
    const e = lerp(0.004, ease, smoothstep(yTop, y.hip, yy));
    return shellSection(shape, Math.max(yy, y.crotch + 0.031), e);
  };
  group.add(
    shellMeshes(shape, yCrotch, yTop, 18, pelvisSection, mats, (yy, xn, isBack) => {
      const t = (yy - yCrotch) / (yTop - yCrotch);
      return [mapTo(regions.pelvis, uFrom(xn, isBack)), mapTo([regions.pelvis[2], regions.pelvis[3]], t)];
    }),
  );

  // 裤腿
  const kneeR = shape.legAt(1, y.knee).r;
  const thighR = shape.legAt(1, y.crotch - 0.02).r;
  const legRadius = (yy) => {
    const r = shape.legAt(1, yy).r;
    if (spec.fit === 'TIGHT') return r + 0.004;
    if (spec.fit === 'LOOSE') return Math.max(r, thighR * 0.92) + ease + 0.012;
    // 直筒：膝盖以下保持膝围
    return (yy < y.knee ? Math.max(r, kneeR * 1.04) : r) + ease;
  };
  const yLegTop = y.crotch + 0.07;
  for (const side of [-1, 1]) {
    const path = [];
    for (let i = 0; i <= 6; i++) {
      const yy = lerp(yLegTop, hem, i / 6);
      const l = shape.legAt(side, yy);
      // 宽松裤腿中心略向外
      const dx = spec.fit === 'LOOSE' ? side * 0.008 * (i / 6) : 0;
      path.push(new THREE.Vector3(l.cx + dx, yy, l.cz));
    }
    const rings = tubeRings(path, (t) => {
      const r = legRadius(lerp(yLegTop, hem, t));
      return [r, r * 1.05];
    }, 30, 30);
    const range = side < 0 ? regions.legL : regions.legR;
    const geometry = loftGeometry(rings, {
      uv: (r, j, p, phi) => [
        mapTo([range[0], range[1]], 0.5 - 0.5 * Math.sin(phi)),
        mapTo([range[2], range[3]], 1 - r / (rings.length - 1)),
      ],
    });
    group.add(new THREE.Mesh(geometry, mats.front));
  }
  return group;
}

// ------------------------------------------------------------------ 鞋 / 帽

function buildShoes(shape, spec, mats) {
  const { y } = shape;
  const group = new THREE.Group();
  const soleMat = new THREE.MeshStandardMaterial({
    color: mats.color.getHSL({ h: 0, s: 0, l: 0 }).l > 0.5 ? '#3a3a3a' : '#f2f2f2',
    roughness: 0.7,
  });
  for (const side of [-1, 1]) {
    const ankle = shape.legAt(side, y.ankle);
    const cx = ankle.cx * 1.04;
    const len = shape.footLen * 1.08;
    const upper = new THREE.Mesh(new THREE.SphereGeometry(1, 36, 18, 0, Math.PI * 2, 0, Math.PI / 2), mats.plain);
    upper.scale.set(shape.footLen * 0.235, y.ankle * 1.25, len * 0.52);
    upper.position.set(cx, 0.012, shape.footLen * 0.27);
    group.add(upper);
    const sole = new THREE.Mesh(new THREE.CylinderGeometry(1, 1, 0.014, 36), soleMat);
    sole.scale.set(shape.footLen * 0.24, 1, len * 0.53);
    sole.position.set(cx, 0.007, shape.footLen * 0.27);
    group.add(sole);
    // 鞋口
    const collar = new THREE.Mesh(new THREE.CylinderGeometry(ankle.r + 0.009, ankle.r + 0.012, 0.05, 28, 1, true), mats.plain);
    collar.position.set(ankle.cx, y.ankle + 0.005, 0.004);
    group.add(collar);
  }
  return group;
}

function buildHat(shape, spec, mats) {
  const { y } = shape;
  const group = new THREE.Group();
  const r = shape.headH * 0.4;
  const top = y.chin + shape.headH * 0.47;
  const crown = new THREE.Mesh(new THREE.SphereGeometry(r * 1.06, 36, 16, 0, Math.PI * 2, 0, Math.PI / 2), mats.plain);
  crown.scale.set(0.98, 0.9, 1.08);
  crown.position.set(0, top + shape.headH * 0.12, 0.012);
  group.add(crown);
  const brim = new THREE.Mesh(new THREE.CylinderGeometry(r * 1.5, r * 1.5, 0.006, 40), mats.plain);
  brim.scale.set(1, 1, 1.1);
  brim.position.set(0, top + shape.headH * 0.12, 0.03);
  group.add(brim);
  return group;
}
