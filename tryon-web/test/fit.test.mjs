// 人体拟合的离线测试：node test/fit.test.mjs
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';
import { parseBodyAsset } from '../src/body/asset.js';
import { fitBody } from '../src/body/fit.js';
import { BodyMeasurer } from '../src/body/measure.js';
import { lowerArms } from '../src/body/pose.js';

const here = dirname(fileURLToPath(import.meta.url));
const dir = join(here, '../../app/src/main/assets/tryon/body');
const manifest = JSON.parse(readFileSync(join(dir, 'body.json'), 'utf8'));
const bin = readFileSync(join(dir, 'body.bin'));
const asset = parseBodyAsset(manifest, bin.buffer.slice(bin.byteOffset, bin.byteOffset + bin.byteLength));
const measurer = new BodyMeasurer(asset);

const specs = [
  { gender: 'FEMALE', heightCm: 160, weightKg: 52, bustCm: 84, waistCm: 67, hipCm: 90, shoulderCm: 38.5, inseamCm: 74.6 },
  { gender: 'FEMALE', heightCm: 168, weightKg: 63, bustCm: 92, waistCm: 76, hipCm: 98, shoulderCm: 40, inseamCm: 78.3 },
  { gender: 'FEMALE', heightCm: 165, weightKg: 72, bustCm: 100, waistCm: 86, hipCm: 106, shoulderCm: 40, inseamCm: 76.9 },
  { gender: 'MALE', heightCm: 175, weightKg: 70, bustCm: 92, waistCm: 80, hipCm: 94, shoulderCm: 46, inseamCm: 82.6 },
  { gender: 'MALE', heightCm: 180, weightKg: 88, bustCm: 104, waistCm: 96, hipCm: 102, shoulderCm: 47, inseamCm: 85 },
  { gender: 'MALE', heightCm: 170, weightKg: 63, bustCm: 88, waistCm: 74, hipCm: 90, shoulderCm: 44, inseamCm: 80.2 },
];

let worst = 0;
for (const spec of specs) {
  const t0 = performance.now();
  const fit = fitBody(asset, spec);
  const t1 = performance.now();
  const m = fit.measured;
  const errs = {
    H: m.height * 100 - spec.heightCm,
    W: m.mass - spec.weightKg,
    B: m.bust * 100 - spec.bustCm,
    Wa: m.waist * 100 - spec.waistCm,
    Hi: m.hip * 100 - spec.hipCm,
    In: m.inseam * 100 - spec.inseamCm,
    Sh: m.shoulder * 100 - spec.shoulderCm,
  };
  const scaled = fit.positions.map((v) => v * fit.scale);
  const pose = lowerArms(asset, scaled, (p, n) => measurer.joint(p, n));
  const t2 = performance.now();
  worst = Math.max(worst, Math.abs(errs.B), Math.abs(errs.Wa), Math.abs(errs.Hi));
  console.log(
    `${spec.gender} ${spec.heightCm}/${spec.weightKg}: ${(t1 - t0).toFixed(0)}ms fit, ${(t2 - t1).toFixed(0)}ms pose; ` +
      Object.entries(errs).map(([k, v]) => `${k}${v >= 0 ? '+' : ''}${v.toFixed(1)}`).join(' ') +
      ` | w=${fit.params.weight.toFixed(2)} h=${fit.params.height.toFixed(2)} local=${JSON.stringify(Object.fromEntries(Object.entries(fit.params.local).map(([k, v]) => [k, +v.toFixed(2)])))}` +
      ` arms=${(pose.angles.l * 57.3).toFixed(0)}°/${(pose.angles.r * 57.3).toFixed(0)}°`,
  );
}
if (worst > 0.5) {
  console.error(`围度误差过大：${worst.toFixed(2)} cm`);
  process.exit(1);
}
