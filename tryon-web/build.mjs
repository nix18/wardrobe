// 打包 3D 试穿前端到 Android assets 目录：
//   npm run build        一次性构建（压缩）
//   npm run dev          监听源码变化自动构建
// 同时把衣物分割所需的 MediaPipe wasm 与模型放到 assets/tryon/mediapipe/（模型缺失时自动下载并校验）。
import { build, context } from 'esbuild';
import { createHash } from 'node:crypto';
import { copyFileSync, existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';

const outDir = '../app/src/main/assets/tryon';
const mpDir = `${outDir}/mediapipe`;
mkdirSync(mpDir, { recursive: true });
copyFileSync('index.html', `${outDir}/index.html`);

// MediaPipe Tasks Vision（Apache-2.0）：只打包支持 SIMD 的 wasm（WebView 91+）
for (const f of ['vision_wasm_internal.js', 'vision_wasm_internal.wasm']) {
  copyFileSync(`node_modules/@mediapipe/tasks-vision/wasm/${f}`, `${mpDir}/${f}`);
}

// 多类别人像分割模型（Apache-2.0，模型卡：https://storage.googleapis.com/mediapipe-assets/Model%20Card%20Multiclass%20Segmentation.pdf）
const MODEL = {
  file: `${mpDir}/selfie_multiclass_256x256.tflite`,
  url: 'https://storage.googleapis.com/mediapipe-models/image_segmenter/selfie_multiclass_256x256/float32/latest/selfie_multiclass_256x256.tflite',
  sha256: 'c6748b1253a99067ef71f7e26ca71096cd449baefa8f101900ea23016507e0e0',
};
const sha256 = (buf) => createHash('sha256').update(buf).digest('hex');
if (!existsSync(MODEL.file) || sha256(readFileSync(MODEL.file)) !== MODEL.sha256) {
  console.log(`downloading ${MODEL.url}`);
  const res = await fetch(MODEL.url);
  if (!res.ok) throw new Error(`model download failed: ${res.status}`);
  const buf = Buffer.from(await res.arrayBuffer());
  if (sha256(buf) !== MODEL.sha256) throw new Error('model checksum mismatch');
  writeFileSync(MODEL.file, buf);
}

const options = {
  entryPoints: ['src/main.js'],
  bundle: true,
  format: 'iife',
  minify: true,
  target: ['chrome80'],
  outfile: `${outDir}/tryon.js`,
  legalComments: 'eof',
  logLevel: 'info',
};

if (process.argv.includes('--watch')) {
  const ctx = await context({ ...options, minify: false, sourcemap: 'inline' });
  await ctx.watch();
} else {
  await build(options);
}
