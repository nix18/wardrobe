// 把参数化人体拟合到用户的身高、体重、三围、腿长、肩宽。
// 顺序：身高（宏观参数）→ 体重（按体积）→ 胸/腰/臀围、腿长、肩宽（局部测量 target），整体迭代两轮。
// 最后用统一缩放精确对齐身高。
import { BodyModel } from './model.js';
import { BodyMeasurer } from './measure.js';

const clamp = (v, lo, hi) => Math.min(hi, Math.max(lo, v));

/**
 * 求单调递增函数 f 在 [lo, hi] 内使 f(x) = goal 的 x（割线法 + 区间保护）。
 * 目标超出可达范围时返回边界值。
 */
export function solveIncreasing(f, lo, hi, goal, tol, x0) {
  let x0c = clamp(x0, lo, hi);
  let f0 = f(x0c) - goal;
  if (Math.abs(f0) <= tol) return x0c;
  let a = lo;
  let b = hi;
  let fa = NaN;
  let fb = NaN;
  if (f0 < 0) {
    a = x0c;
    fa = f0;
  } else {
    b = x0c;
    fb = f0;
  }
  // 第二个点：朝目标方向走一小步
  let x1 = clamp(x0c + (f0 < 0 ? 1 : -1) * (hi - lo) * 0.04, lo, hi);
  if (x1 === x0c) return x0c;
  let f1 = f(x1) - goal;
  for (let it = 0; it < 14; it++) {
    if (Math.abs(f1) <= tol) return x1;
    if (f1 < 0) {
      a = x1;
      fa = f1;
    } else {
      b = x1;
      fb = f1;
    }
    const slope = (f1 - f0) / (x1 - x0c);
    let next = slope > 0 && Number.isFinite(slope) ? x1 - f1 / slope : NaN;
    const bracketed = !Number.isNaN(fa) && !Number.isNaN(fb);
    if (bracketed) {
      if (!(next > a && next < b)) next = (a + b) / 2;
    } else if (Number.isNaN(next)) {
      next = f1 < 0 ? hi : lo;
    }
    next = clamp(next, lo, hi);
    if (next === x1) return x1; // 已到边界
    x0c = x1;
    f0 = f1;
    x1 = next;
    f1 = f(x1) - goal;
    if (bracketed && b - a < 1e-4) return x1;
  }
  return x1;
}

// 各局部 target 的可用范围：围度类可以外推较多，长度/肩宽超出 ±1 后网格会出现折痕
const LOCAL_RANGE = {
  'bust-circ': 2,
  'waist-circ': 2,
  'hips-circ': 2,
  'upperleg-height': 1,
  'shoulder-dist': 1,
};
const rangeOf = (name) => LOCAL_RANGE[name] ?? 1.5;

/**
 * 多个局部测量 target 之间相互影响（例如收腰也会改变臀围），用牛顿法联合求解：
 * 有限差分求雅可比矩阵，解线性方程得到更新量，限制在 [-2.5, 2.5]。
 */
function solveLocals(goals, p, measureAll) {
  const names = goals.map(([, name]) => name);
  const target = goals.map(([, , cm]) => cm / 100);
  const residual = () => {
    const m = measureAll();
    return goals.map(([key], i) => m[key] - target[i]);
  };
  const h = 0.2;
  for (let it = 0; it < 4; it++) {
    const x = names.map((n) => p.local[n] ?? 0);
    const r = residual();
    if (Math.max(...r.map(Math.abs)) < 0.0015) return;
    const J = names.map(() => new Array(names.length).fill(0));
    for (let j = 0; j < names.length; j++) {
      const step = x[j] + h > rangeOf(names[j]) ? -h : h;
      p.local[names[j]] = x[j] + step;
      const rj = residual();
      for (let i = 0; i < names.length; i++) J[i][j] = (rj[i] - r[i]) / step;
      p.local[names[j]] = x[j];
    }
    const dx = solveLinear(J, r.map((v) => -v));
    if (!dx) return;
    names.forEach((n, j) => {
      p.local[n] = clamp(x[j] + dx[j], -rangeOf(n), rangeOf(n));
    });
  }
}

/** 高斯消元（部分主元）；矩阵奇异时返回 null */
function solveLinear(A, b) {
  const n = b.length;
  const M = A.map((row, i) => [...row, b[i]]);
  for (let c = 0; c < n; c++) {
    let piv = c;
    for (let r = c + 1; r < n; r++) if (Math.abs(M[r][c]) > Math.abs(M[piv][c])) piv = r;
    if (Math.abs(M[piv][c]) < 1e-9) return null;
    [M[c], M[piv]] = [M[piv], M[c]];
    for (let r = 0; r < n; r++) {
      if (r === c) continue;
      const f = M[r][c] / M[c][c];
      for (let k = c; k <= n; k++) M[r][k] -= f * M[c][k];
    }
  }
  return M.map((row, i) => row[n] / row[i]);
}

/**
 * @param spec { gender: 'FEMALE'|'MALE'|'NEUTRAL', heightCm, weightKg, bustCm, waistCm, hipCm, inseamCm?, shoulderCm? }
 * @returns { params, scale, positions, measured }  positions 为未缩放坐标（拷贝）
 */
export function fitBody(asset, spec, model = new BodyModel(asset), measurer = new BodyMeasurer(asset)) {
  const gender = spec.gender === 'MALE' ? 1 : spec.gender === 'NEUTRAL' ? 0.5 : 0;
  const p = { gender, weight: 0.5, height: 0.5, cup: 0.5, firmness: 0.5, local: {} };
  const H = clamp(spec.heightCm || 165, 100, 230) / 100;
  const pos = () => model.update(p);
  const scaleOf = (positions) => H / measurer.extent(positions).height;
  const measureOne = (key) => {
    const positions = pos();
    return measurer.measure(positions, scaleOf(positions), [key])[key];
  };
  const goals = [
    ['bust', 'bust-circ', spec.bustCm],
    ['waist', 'waist-circ', spec.waistCm],
    ['hip', 'hips-circ', spec.hipCm],
    ['inseam', 'upperleg-height', spec.inseamCm],
    ['shoulder', 'shoulder-dist', spec.shoulderCm],
  ].filter(([, , cm]) => cm > 0);

  // 体重只在第一轮用宏观参数匹配；之后三围优先，体重的差额放到四肢围度上（同样的三围，体重更大的人四肢更粗）
  for (let round = 0; round < 3; round++) {
    p.height = solveIncreasing(
      (v) => {
        p.height = v;
        return measurer.extent(pos()).height;
      },
      0,
      1,
      H,
      0.002,
      p.height,
    );
    if (spec.weightKg > 0 && round === 0) {
      p.weight = solveIncreasing(
        (v) => {
          p.weight = v;
          return measureOne('mass');
        },
        -0.3,
        1.4,
        spec.weightKg,
        0.15,
        p.weight,
      );
    }
    if (spec.weightKg > 0 && round > 0) {
      const limbs = solveIncreasing(
        (v) => {
          p.local['thigh-circ'] = v;
          p.local['upperarm-circ'] = v;
          return measureOne('mass');
        },
        -1,
        1.5,
        spec.weightKg,
        0.2,
        p.local['thigh-circ'] ?? 0,
      );
      p.local['thigh-circ'] = limbs;
      p.local['upperarm-circ'] = limbs;
    }
    if (goals.length) {
      solveLocals(goals, p, () => {
        const positions = pos();
        return measurer.measure(positions, scaleOf(positions), goals.map(([key]) => key));
      });
    }
  }
  const positions = new Float32Array(model.rebuild(p));
  const scale = scaleOf(positions);
  return { params: JSON.parse(JSON.stringify(p)), scale, positions, measured: measurer.measure(positions, scale) };
}
