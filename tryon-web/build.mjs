// 打包 3D 试穿前端到 Android assets 目录：
//   npm run build        一次性构建（压缩）
//   npm run dev          监听源码变化自动构建；可在 ../app/src/main/assets/tryon/ 下用任意静态服务器预览 demo.html
import { build, context } from 'esbuild';
import { copyFileSync, mkdirSync } from 'node:fs';

const outDir = '../app/src/main/assets/tryon';
mkdirSync(outDir, { recursive: true });
copyFileSync('index.html', `${outDir}/index.html`);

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
