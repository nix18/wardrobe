// 参数化人体：基础网格 + Σ 权重 × target 增量（MakeHuman 的宏观参数语义）。
//
// 参数（均为无量纲）：
//   gender   0 = 女，1 = 男（0.5 为中性）
//   weight   0 = 偏瘦，0.5 = 平均，1 = 偏胖（允许少量外推）
//   height   0 = 矮，0.5 = 平均，1 = 高
//   cup / firmness  0..1，仅女性
//   local    { 'bust-circ': -2..2, 'waist-circ': ..., ... } 局部测量 target（正值 incr，负值 decr）
//
// 权重变化时只把差值累加到坐标上（增量更新），拟合时反复调参也很快。

const WEIGHT_KEYS = ['minweight', 'averageweight', 'maxweight'];
const CUP_KEYS = ['mincup', 'averagecup', 'maxcup'];
const FIRM_KEYS = ['minfirmness', 'averagefirmness', 'maxfirmness'];

/** 三档（min/avg/max，锚点 0/0.5/1）的分段线性插值，越界时线性外推 */
function threeWay(v) {
  if (v <= 0.5) {
    const t = v / 0.5;
    return [1 - t, t, 0];
  }
  const t = (v - 0.5) / 0.5;
  return [0, 1 - t, t];
}

export const DEFAULT_PARAMS = Object.freeze({
  gender: 0,
  weight: 0.5,
  height: 0.5,
  cup: 0.5,
  firmness: 0.5,
  local: {},
});

/** 参数 → { targetName: weight } */
export function targetWeights(p) {
  const out = new Map();
  const add = (name, w) => {
    if (w !== 0) out.set(name, (out.get(name) || 0) + w);
  };
  const genders = [
    ['female', 1 - p.gender],
    ['male', p.gender],
  ];
  const w = threeWay(p.weight);
  const hMin = p.height < 0.5 ? (0.5 - p.height) / 0.5 : 0;
  const hMax = p.height > 0.5 ? (p.height - 0.5) / 0.5 : 0;
  const cup = threeWay(p.cup ?? 0.5);
  const firm = threeWay(p.firmness ?? 0.5);
  for (const [g, gw] of genders) {
    if (gw === 0) continue;
    add(`race/${g}`, gw);
    WEIGHT_KEYS.forEach((wk, i) => {
      const base = gw * w[i];
      if (base === 0) return;
      add(`universal/${g}/${wk}`, base);
      if (hMin) add(`height/${g}/${wk}/minheight`, base * hMin);
      if (hMax) add(`height/${g}/${wk}/maxheight`, base * hMax);
      if (g === 'female') {
        CUP_KEYS.forEach((ck, ci) => {
          FIRM_KEYS.forEach((fk, fi) => {
            if (ci === 1 && fi === 1) return;
            add(`breast/${wk}/${ck}/${fk}`, base * cup[ci] * firm[fi]);
          });
        });
      }
    });
  }
  for (const [name, v] of Object.entries(p.local || {})) {
    if (v > 0) add(`measure/${name}/incr`, v);
    else if (v < 0) add(`measure/${name}/decr`, -v);
  }
  return out;
}

export class BodyModel {
  constructor(asset) {
    this.asset = asset;
    this.positions = new Float32Array(asset.positions);
    this.applied = new Map(); // targetName → 已累加的权重
  }

  /** 把坐标更新到参数 p 对应的形体，返回内部坐标数组（调用方不要修改） */
  update(p) {
    const next = targetWeights(p);
    const names = new Set([...this.applied.keys(), ...next.keys()]);
    const pos = this.positions;
    for (const name of names) {
      const target = this.asset.targets.get(name);
      if (!target) continue;
      const dw = (next.get(name) || 0) - (this.applied.get(name) || 0);
      if (Math.abs(dw) < 1e-9) continue;
      const s = dw * target.scale;
      const { idx, delta } = target;
      for (let k = 0, n = idx.length; k < n; k++) {
        const v = idx[k] * 3;
        pos[v] += delta[k * 3] * s;
        pos[v + 1] += delta[k * 3 + 1] * s;
        pos[v + 2] += delta[k * 3 + 2] * s;
      }
    }
    this.applied = next;
    return pos;
  }

  /** 浮点累加误差积累后可调用此方法从基础网格重算 */
  rebuild(p) {
    this.positions.set(this.asset.positions);
    this.applied = new Map();
    return this.update(p);
  }
}
