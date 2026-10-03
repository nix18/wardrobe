// 衣物生成入口：按穿着层次依次构建，并在未穿上装/下装时显示中性色内衣。
import * as THREE from 'three';
import { buildHat, buildPants, buildShoes, buildSkirt, buildUnderwear, buildUpper } from './build.js';
import { fabricMaterial } from './materials.js';

const ORDER = { PANTS: 1, SHORTS: 1, SKIRT: 1, SHOES: 1, TOP: 2, DRESS: 2, OUTERWEAR: 3, HAT: 4 };
const DEFAULT_COLOR = '#8f9aa6';
const UNDERWEAR_COLOR = '#d8d2cb';

/** 手臂与身体之间需要留出的间隙（米）：穿得越厚，手臂离身体越远 */
export function armClearance(garments) {
  let c = 0.012;
  for (const g of garments) {
    if (g.type === 'OUTERWEAR') c = Math.max(c, g.fit === 'LOOSE' ? 0.05 : 0.04);
    else if ((g.type === 'TOP' || g.type === 'DRESS') && g.sleeve && g.sleeve !== 'NONE') {
      c = Math.max(c, g.fit === 'LOOSE' ? 0.035 : 0.022);
    }
  }
  return c;
}

/**
 * @param body      BodyInstance
 * @param garments  [{ id, type, sleeve, fit, length, color? }]
 * @param textures  与 garments 一一对应：{ texture, color } 或 null
 */
export function buildOutfit(body, garments, textures) {
  const group = new THREE.Group();
  const types = new Set(garments.map((g) => g.type));
  const hasTop = types.has('TOP') || types.has('DRESS') || types.has('OUTERWEAR');
  const hasBottom = types.has('PANTS') || types.has('SHORTS') || types.has('SKIRT') || types.has('DRESS');
  const female = (body.params?.gender ?? 0) < 0.5;
  if (!hasTop || !hasBottom) {
    group.add(buildUnderwear(body, { female, top: !hasTop, bottom: !hasBottom }, fabricMaterial({ color: UNDERWEAR_COLOR, roughness: 0.8 })));
  }
  const items = garments.map((g, i) => ({ g, tex: textures[i] })).sort((a, b) => ORDER[a.g.type] - ORDER[b.g.type]);
  const innerShells = []; // 已生成的裙摆轮廓（内层），外层下摆据此避让
  for (const { g, tex } of items) {
    const color = g.color || tex?.color || DEFAULT_COLOR;
    const ctx = {
      color,
      materials: {
        main: fabricMaterial({ map: tex?.texture || null, color }),
        // 背面：正面照片的水平模糊版（保留横条纹，去掉拉链、口袋、印花等正面细节）
        back: fabricMaterial({ map: tex?.backTexture || tex?.texture || null, color }),
        plain: fabricMaterial({ color }),
      },
      layerEase: layerEase(g.type, types),
      innerShells,
      runs: tex?.runs || null,
    };
    const spec = { ...g, length: typeof g.length === 'number' ? g.length : undefined };
    let mesh = null;
    switch (g.type) {
      case 'TOP':
      case 'OUTERWEAR':
      case 'DRESS':
        mesh = buildUpper(body, spec, ctx, g.type);
        break;
      case 'SKIRT':
        mesh = buildSkirt(body, spec, ctx);
        break;
      case 'PANTS':
      case 'SHORTS':
        mesh = buildPants(body, spec, ctx);
        break;
      case 'SHOES':
        mesh = buildShoes(body, spec, ctx);
        break;
      case 'HAT':
        mesh = buildHat(body, spec, ctx);
        break;
      default:
        break;
    }
    if (mesh) {
      mesh.name = g.id || g.type;
      group.add(mesh);
    }
  }
  return group;
}

/** 叠穿时外层衣物额外的松量，避免与内层重叠闪烁 */
function layerEase(type, types) {
  if (type === 'TOP' && (types.has('PANTS') || types.has('SHORTS') || types.has('SKIRT'))) return 0.004;
  if (type === 'OUTERWEAR' && (types.has('TOP') || types.has('DRESS'))) return 0.008;
  return 0;
}
