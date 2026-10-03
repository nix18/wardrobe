// 衣物生成的冒烟测试：node test/garments.test.mjs
// 为几种体型生成全部类型的衣物，检查网格非空、坐标有限、衣物不低于地面。
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';
import { parseBodyAsset } from '../src/body/asset.js';
import { BodyFactory } from '../src/body/index.js';
import { armClearance, buildOutfit } from '../src/garments/index.js';

const here = dirname(fileURLToPath(import.meta.url));
const dir = join(here, '../../app/src/main/assets/tryon/body');
const manifest = JSON.parse(readFileSync(join(dir, 'body.json'), 'utf8'));
const bin = readFileSync(join(dir, 'body.bin'));
const factory = new BodyFactory(parseBodyAsset(manifest, bin.buffer.slice(bin.byteOffset, bin.byteOffset + bin.byteLength)));

const bodies = [
  { gender: 'FEMALE', heightCm: 160, weightKg: 52, bustCm: 84, waistCm: 67, hipCm: 90, shoulderCm: 38.5, inseamCm: 74.6 },
  { gender: 'FEMALE', heightCm: 165, weightKg: 72, bustCm: 100, waistCm: 86, hipCm: 106, shoulderCm: 40, inseamCm: 76.9 },
  { gender: 'MALE', heightCm: 180, weightKg: 88, bustCm: 104, waistCm: 96, hipCm: 102, shoulderCm: 47, inseamCm: 85 },
];
const outfits = [
  [],
  [
    { id: 'top', type: 'TOP', sleeve: 'SHORT', fit: 'REGULAR', length: 0.5 },
    { id: 'pants', type: 'PANTS', fit: 'REGULAR', length: 1 },
    { id: 'shoes', type: 'SHOES', color: '#ffffff' },
  ],
  [
    { id: 'tank', type: 'TOP', sleeve: 'NONE', fit: 'TIGHT', length: 0.2 },
    { id: 'shorts', type: 'SHORTS', fit: 'LOOSE', length: 0.6 },
    { id: 'hat', type: 'HAT', color: '#333333' },
  ],
  [{ id: 'dress', type: 'DRESS', sleeve: 'ELBOW', fit: 'LOOSE', length: 0.9 }],
  [
    { id: 'blouse', type: 'TOP', sleeve: 'LONG', fit: 'LOOSE', length: 1 },
    { id: 'skirt', type: 'SKIRT', fit: 'TIGHT', length: 0.1 },
    { id: 'coat', type: 'OUTERWEAR', sleeve: 'LONG', fit: 'LOOSE', length: 1 },
  ],
];

let failures = 0;
for (const spec of bodies) {
  for (const garments of outfits) {
    const t0 = performance.now();
    const body = factory.create(spec, { clearance: armClearance(garments) });
    const group = buildOutfit(body, garments, garments.map(() => null));
    const ms = performance.now() - t0;
    let meshes = 0;
    let triangles = 0;
    group.traverse((obj) => {
      if (!obj.isMesh) return;
      meshes++;
      const pos = obj.geometry.getAttribute('position').array;
      const idx = obj.geometry.index;
      triangles += idx ? idx.count / 3 : pos.length / 9;
      for (let i = 0; i < pos.length; i++) {
        if (!Number.isFinite(pos[i])) {
          console.error(`非有限坐标：${obj.name || obj.parent?.name}`);
          failures++;
          break;
        }
      }
      for (let i = 1; i < pos.length; i += 3) {
        if (pos[i] < -0.01) {
          console.error(`低于地面：${pos[i].toFixed(3)}`);
          failures++;
          break;
        }
      }
    });
    const expected = garments.length + 1;
    if (meshes === 0 || triangles < 100) {
      console.error(`生成的网格过少：${meshes} meshes / ${triangles} triangles`);
      failures++;
    }
    console.log(`${spec.gender} ${spec.heightCm}/${spec.weightKg} [${garments.map((g) => g.type).join(',') || '内衣'}]: ${meshes} meshes, ${Math.round(triangles)} tris, ${ms.toFixed(0)}ms`);
    void expected;
  }
}
if (failures) {
  console.error(`失败 ${failures} 项`);
  process.exit(1);
}
