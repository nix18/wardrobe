// 人体资源（tools/bake_body.py 生成的 body.json + body.bin）的加载与解析。
// 数据来自 MakeHuman / MPFB2（CC0 1.0）。坐标单位为米，y 向上，z 指向人体正前方，+x 为人体左侧。

/** 每个顶点的部位标签（与 bake_body.py 中的 PARTS 一致） */
export const PART = {
  HEAD: 0,
  NECK: 1,
  TORSO: 2,
  ARM_L_UP: 3,
  ARM_L_LO: 4,
  HAND_L: 5,
  ARM_R_UP: 6,
  ARM_R_LO: 7,
  HAND_R: 8,
  LEG_L_UP: 9,
  LEG_L_LO: 10,
  FOOT_L: 11,
  LEG_R_UP: 12,
  LEG_R_LO: 13,
  FOOT_R: 14,
};

export async function loadBodyAsset(baseUrl) {
  const [manifest, buffer] = await Promise.all([
    fetch(`${baseUrl}/body.json`).then((r) => {
      if (!r.ok) throw new Error(`人体模型清单加载失败（${r.status}）`);
      return r.json();
    }),
    fetch(`${baseUrl}/body.bin`).then((r) => {
      if (!r.ok) throw new Error(`人体模型数据加载失败（${r.status}）`);
      return r.arrayBuffer();
    }),
  ]);
  return parseBodyAsset(manifest, buffer);
}

export function parseBodyAsset(manifest, buffer) {
  const view = (name, Type) => {
    const b = manifest.buffers[name];
    return new Type(buffer, b.byteOffset, b.byteLength / Type.BYTES_PER_ELEMENT);
  };
  const indices = view('indices', Uint16Array);
  const groups = {};
  for (const [name, g] of Object.entries(manifest.groups)) {
    groups[name] = indices.subarray(g.start, g.start + g.count);
  }
  const targetIndices = view('targetIndices', Uint16Array);
  const targetDeltas = view('targetDeltas', Int16Array);
  const targets = new Map();
  for (const t of manifest.targets) {
    targets.set(t.name, {
      name: t.name,
      scale: t.scale,
      idx: targetIndices.subarray(t.offset, t.offset + t.count),
      delta: targetDeltas.subarray(t.offset * 3, (t.offset + t.count) * 3),
    });
  }
  return {
    vertexCount: manifest.vertexCount,
    positions: view('positions', Float32Array),
    groups,
    joints: manifest.joints,
    targets,
    part: view('part', Uint8Array),
    armL: view('armL', Uint8Array),
    armR: view('armR', Uint8Array),
    foreL: view('foreL', Uint8Array),
    foreR: view('foreR', Uint8Array),
    legL: view('legL', Uint8Array),
    legR: view('legR', Uint8Array),
    landmarks: manifest.landmarks,
  };
}
