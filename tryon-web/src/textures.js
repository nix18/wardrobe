// 衣物贴图预处理：从商品照片 / 穿着照片中提取衣物本身，生成 three.js 贴图。
//
// 1. 找出衣物区域（掩码）：
//    - 照片里有人（检测到皮肤、头发）：用 MediaPipe 多类别分割的“衣服”类，再用 AI 识别给出的位置框挑出目标衣物；
//    - 纯色背景的商品图（平铺、挂拍）：从边缘泛洪去掉背景；
//    - 都不可靠时：不贴照片，只取衣物主色（避免把房间背景、人物贴到衣服上）。
// 2. 清理掩码：去掉零碎小块、填补小洞，裁剪到衣物范围。
// 3. 掩码以外的像素用最近的衣物像素颜色向外延展并模糊，贴图映射稍有偏差时也只会看到衣物的颜色。
// 4. 逐行统计衣物所占的横向区段（runs），供 3D 衣物按轮廓映射贴图。
import * as THREE from 'three';
import { LABEL, segmentLabels } from './segmentation.js';

const WORK_SIDE = 768; // 处理与贴图的最长边
const DEBUG = /[?&]demo/.test(typeof location === 'undefined' ? '' : location.search);
const RUN_ROWS = 48;
const cache = new Map();

/**
 * @param url     照片地址（与页面同源）
 * @param bbox    AI 给出的衣物位置 [x0, y0, x1, y1]（0..1），可为空
 * @param options { anisotropy, segment }  segment=false 时跳过人像分割（鞋、帽只需要颜色）
 * @returns Promise<{ texture: THREE.Texture|null, color: string, runs, source }>
 */
export function loadGarmentTexture(url, bbox, { anisotropy = 4, segment = true } = {}) {
  const key = `${url}|${bbox ? bbox.join(',') : ''}|${segment ? 1 : 0}`;
  if (!cache.has(key)) {
    cache.set(
      key,
      processImage(url, bbox, segment)
        .then((result) => {
          const toTexture = (canvas) => {
            const texture = new THREE.CanvasTexture(canvas);
            texture.colorSpace = THREE.SRGBColorSpace;
            texture.anisotropy = anisotropy;
            texture.wrapS = THREE.ClampToEdgeWrapping;
            texture.wrapT = THREE.ClampToEdgeWrapping;
            texture.generateMipmaps = true;
            texture.minFilter = THREE.LinearMipmapLinearFilter;
            return texture;
          };
          const texture = result.canvas ? toTexture(result.canvas) : null;
          const backTexture = result.canvas ? toTexture(horizontalBlur(result.canvas)) : null;
          if (result.debug) console.log('[tryon] texture', url, result.source, JSON.stringify(result.debug));
          return { texture, backTexture, color: result.color, runs: result.runs, source: result.source };
        })
        .catch((error) => {
          cache.delete(key);
          throw error;
        }),
    );
  }
  return cache.get(key);
}

export function clearTextureCache() {
  cache.forEach((p) =>
    p
      .then((r) => {
        if (r.texture) r.texture.dispose();
        if (r.backTexture) r.backTexture.dispose();
      })
      .catch(() => {}),
  );
  cache.clear();
}

function loadImage(url) {
  return new Promise((resolve, reject) => {
    const img = new Image();
    img.decoding = 'async';
    img.onload = () => resolve(img);
    img.onerror = () => reject(new Error(`图片加载失败：${url}`));
    img.src = url;
  });
}

async function processImage(url, bbox, segment) {
  const img = await loadImage(url);
  const scale = Math.min(1, WORK_SIDE / Math.max(img.naturalWidth, img.naturalHeight));
  const w = Math.max(8, Math.round(img.naturalWidth * scale));
  const h = Math.max(8, Math.round(img.naturalHeight * scale));
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  const ctx = canvas.getContext('2d', { willReadFrequently: true });
  ctx.drawImage(img, 0, 0, w, h);
  const image = ctx.getImageData(0, 0, w, h);
  const px = image.data;
  const region = regionOf(bbox, w, h);

  // ---- 1. 衣物掩码（1 = 衣物）
  //   有人（检测到皮肤）且分割出了衣服：用分割结果；否则先试纯色背景去除，再退回分割结果；都不行只用颜色
  let seg = null;
  if (segment) {
    const labels = await segmentLabels(canvas);
    if (labels) seg = clothesMask(labels, w, h, region);
  }
  const debug = DEBUG ? { seg: seg && { ok: !!seg.mask, person: seg.person, stats: seg.stats } } : null;
  let mask = null;
  let source = 'color';
  if (seg && seg.mask) {
    // 模型输出为 256×256 上采样，边缘会溢出到背景，收缩两圈
    erode(seg.mask, w, h);
    erode(seg.mask, w, h);
  }
  if (seg && seg.mask && seg.person) {
    mask = seg.mask;
    source = 'segmentation';
  } else {
    mask = plainBackgroundMask(px, w, h, region);
    if (mask) source = 'background';
    else if (seg && seg.mask) {
      mask = seg.mask;
      source = 'segmentation';
    }
  }
  if (!mask) {
    // 无法可靠地分离衣物：只用颜色（取衣物区域中心部分的中位色）
    return { canvas: null, color: toHex(centerColor(px, w, h, region)), runs: null, source, debug };
  }

  // ---- 2. 清理掩码，确定裁剪范围
  cleanMask(mask, w, h);
  const box = maskBounds(mask, w, h);
  if (!box) return { canvas: null, color: toHex(centerColor(px, w, h, region)), runs: null, source: 'color' };
  const color = maskMedian(px, mask, w, h);

  // ---- 3. 掩码以外用最近的衣物像素颜色填充并模糊
  extendColors(px, mask, w, h, box);
  ctx.putImageData(image, 0, 0);

  // ---- 4. 裁剪
  const out = document.createElement('canvas');
  out.width = box.w;
  out.height = box.h;
  out.getContext('2d').drawImage(canvas, box.x, box.y, box.w, box.h, 0, 0, box.w, box.h);
  return { canvas: out, color: toHex(color), runs: rowRuns(mask, w, box), source, debug };
}

/** AI 位置框（略微外扩）转为像素范围；没有位置框时为整张图 */
function regionOf(bbox, w, h) {
  if (Array.isArray(bbox) && bbox.length === 4 && bbox[2] - bbox[0] > 0.05 && bbox[3] - bbox[1] > 0.05) {
    const pad = 0.03;
    const x0 = Math.max(0, Math.floor((bbox[0] - pad) * w));
    const y0 = Math.max(0, Math.floor((bbox[1] - pad) * h));
    const x1 = Math.min(w, Math.ceil((bbox[2] + pad) * w));
    const y1 = Math.min(h, Math.ceil((bbox[3] + pad) * h));
    return { x0, y0, x1, y1, given: true };
  }
  return { x0: 0, y0: 0, x1: w, y1: h, given: false };
}

/** 分割结果 → 位置框内的“衣服”掩码；person 表示照片中有人（检测到皮肤；深色条纹等容易被误判为头发，不计入） */
function clothesMask(labels, w, h, region) {
  let person = 0;
  let clothes = 0;
  const mask = new Uint8Array(w * h);
  for (let y = 0; y < h; y++) {
    for (let x = 0; x < w; x++) {
      const i = y * w + x;
      const l = labels[i];
      if (l === LABEL.BODY_SKIN || l === LABEL.FACE_SKIN) person++;
      if (l === LABEL.CLOTHES && x >= region.x0 && x < region.x1 && y >= region.y0 && y < region.y1) {
        mask[i] = 1;
        clothes++;
      }
    }
  }
  const regionArea = (region.x1 - region.x0) * (region.y1 - region.y0);
  const ok = clothes >= w * h * 0.02 && clothes >= regionArea * 0.12;
  return { mask: ok ? mask : null, person: person >= w * h * 0.004, stats: { person: person / (w * h), clothes: clothes / (w * h) } };
}

/**
 * 纯色背景去除：在位置框范围内，从边缘泛洪去掉与背景色接近的像素。
 * 背景不是纯色、或泛洪“漏”进衣物中心时返回 null。
 */
function plainBackgroundMask(px, w, h, region) {
  const { x0, y0, x1, y1 } = region;
  const rw = x1 - x0;
  const rh = y1 - y0;
  const border = [];
  const at = (x, y) => {
    const i = (y * w + x) * 4;
    return [px[i], px[i + 1], px[i + 2]];
  };
  for (let x = x0; x < x1; x += 2) border.push(at(x, y0), at(x, y1 - 1));
  for (let y = y0; y < y1; y += 2) border.push(at(x0, y), at(x1 - 1, y));
  const bg = medianColor(border);
  const spread = Math.sqrt(border.reduce((s, c) => s + dist2(c, bg), 0) / border.length);
  if (DEBUG) console.log('[tryon] plain background spread', spread.toFixed(1), bg.join(','));
  if (spread >= 40) return null;
  // 先用常规容差；若“漏”进衣物（白衣服白背景、浅色条纹等），换更严格的容差重试
  const tolerances = [Math.min(64, Math.max(26, 20 + spread * 1.4)), Math.max(12, 8 + spread * 2), Math.max(7, 4 + spread * 1.5)];
  for (const tolerance of tolerances) {
    const mask = floodBackground(px, w, h, region, bg, tolerance * tolerance);
    if (mask) return mask;
  }
  return null;
}

function floodBackground(px, w, h, region, bg, tol2) {
  const { x0, y0, x1, y1 } = region;
  const rw = x1 - x0;
  const rh = y1 - y0;
  const background = new Uint8Array(w * h);
  const queue = new Int32Array(rw * rh);
  let head = 0;
  let tail = 0;
  const tryPush = (x, y) => {
    const idx = y * w + x;
    if (background[idx]) return;
    const i = idx * 4;
    const d = (px[i] - bg[0]) ** 2 + (px[i + 1] - bg[1]) ** 2 + (px[i + 2] - bg[2]) ** 2;
    if (d < tol2) {
      background[idx] = 1;
      queue[tail++] = idx;
    }
  };
  for (let x = x0; x < x1; x++) {
    tryPush(x, y0);
    tryPush(x, y1 - 1);
  }
  for (let y = y0; y < y1; y++) {
    tryPush(x0, y);
    tryPush(x1 - 1, y);
  }
  while (head < tail) {
    const idx = queue[head++];
    const x = idx % w;
    const y = (idx / w) | 0;
    if (x > x0) tryPush(x - 1, y);
    if (x < x1 - 1) tryPush(x + 1, y);
    if (y > y0) tryPush(x, y - 1);
    if (y < y1 - 1) tryPush(x, y + 1);
  }
  // 中心区域通常是衣物主体；中心也被大量判为背景说明泛洪“漏”进了衣服
  let centerBg = 0;
  let centerTotal = 0;
  for (let y = y0 + Math.floor(rh * 0.2); y < y0 + rh * 0.8; y += 2) {
    for (let x = x0 + Math.floor(rw * 0.3); x < x0 + rw * 0.7; x += 2) {
      centerTotal++;
      if (background[y * w + x]) centerBg++;
    }
  }
  const mask = new Uint8Array(w * h);
  let fg = 0;
  for (let y = y0; y < y1; y++) {
    for (let x = x0; x < x1; x++) {
      const i = y * w + x;
      if (!background[i]) {
        mask[i] = 1;
        fg++;
      }
    }
  }
  const ratio = fg / (rw * rh);
  if (DEBUG) console.log('[tryon] plain background tol', Math.sqrt(tol2).toFixed(0), 'ratio', ratio.toFixed(2), 'center', (centerBg / Math.max(1, centerTotal)).toFixed(2));
  if (centerTotal > 0 && centerBg / centerTotal > 0.2) return null;
  if (ratio < 0.08 || ratio > 0.97) return null;
  // 收缩一圈，去掉衣物边缘的抗锯齿“光晕”
  erode(mask, w, h);
  return mask;
}

/** 去掉零碎小块（小于最大连通块 8% 的块），填补完全被衣物包围的小洞 */
function cleanMask(mask, w, h) {
  const n = w * h;
  const comp = new Int32Array(n).fill(-1);
  const sizes = [];
  const stack = new Int32Array(n);
  const flood = (start, value, label) => {
    let sp = 0;
    stack[sp++] = start;
    comp[start] = label;
    let size = 0;
    let touchesBorder = false;
    const members = [];
    while (sp > 0) {
      const i = stack[--sp];
      size++;
      members.push(i);
      const x = i % w;
      const y = (i / w) | 0;
      if (x === 0 || y === 0 || x === w - 1 || y === h - 1) touchesBorder = true;
      const nb = [x > 0 ? i - 1 : -1, x < w - 1 ? i + 1 : -1, y > 0 ? i - w : -1, y < h - 1 ? i + w : -1];
      for (const j of nb) {
        if (j >= 0 && comp[j] === -1 && mask[j] === value) {
          comp[j] = label;
          stack[sp++] = j;
        }
      }
    }
    return { size, touchesBorder, members };
  };
  // 衣物连通块
  const blocks = [];
  for (let i = 0; i < n; i++) {
    if (mask[i] === 1 && comp[i] === -1) blocks.push(flood(i, 1, blocks.length));
  }
  if (!blocks.length) return;
  const largest = Math.max(...blocks.map((b) => b.size));
  let total = 0;
  for (const b of blocks) {
    if (b.size < largest * 0.08) b.members.forEach((i) => (mask[i] = 0));
    else total += b.size;
    sizes.push(b.size);
  }
  // 洞：不接触图像边缘、面积小于衣物 3% 的背景块
  comp.fill(-1);
  for (let i = 0; i < n; i++) {
    if (mask[i] === 0 && comp[i] === -1) {
      const hole = flood(i, 0, 0);
      if (!hole.touchesBorder && hole.size < total * 0.03) hole.members.forEach((k) => (mask[k] = 1));
    }
  }
}

function maskBounds(mask, w, h) {
  let minX = w;
  let minY = h;
  let maxX = -1;
  let maxY = -1;
  for (let y = 0; y < h; y++) {
    for (let x = 0; x < w; x++) {
      if (!mask[y * w + x]) continue;
      if (x < minX) minX = x;
      if (x > maxX) maxX = x;
      if (y < minY) minY = y;
      if (y > maxY) maxY = y;
    }
  }
  if (maxX < 0 || maxX - minX < 8 || maxY - minY < 8) return null;
  const margin = 2;
  const x = Math.max(0, minX - margin);
  const y = Math.max(0, minY - margin);
  return { x, y, w: Math.min(w, maxX + margin + 1) - x, h: Math.min(h, maxY + margin + 1) - y };
}

/** 掩码内像素的中位色 */
function maskMedian(px, mask, w, h) {
  const samples = [];
  const step = Math.max(1, Math.floor(Math.sqrt((w * h) / 20000)));
  for (let y = 0; y < h; y += step) {
    for (let x = 0; x < w; x += step) {
      const i = y * w + x;
      if (mask[i]) samples.push([px[i * 4], px[i * 4 + 1], px[i * 4 + 2]]);
    }
  }
  return samples.length ? medianColor(samples) : [150, 150, 150];
}

/** 位置框中心区域的中位色（无法分离衣物时使用） */
function centerColor(px, w, h, region) {
  const samples = [];
  const rw = region.x1 - region.x0;
  const rh = region.y1 - region.y0;
  for (let y = region.y0 + Math.floor(rh * 0.3); y < region.y0 + rh * 0.7; y += 2) {
    for (let x = region.x0 + Math.floor(rw * 0.3); x < region.x0 + rw * 0.7; x += 2) {
      const i = (y * w + x) * 4;
      samples.push([px[i], px[i + 1], px[i + 2]]);
    }
  }
  return samples.length ? medianColor(samples) : [150, 150, 150];
}

/**
 * 在裁剪范围内，把每个非衣物像素设为离它最近的衣物像素的颜色（多源广度优先），
 * 再对这些填充区域做两遍盒式模糊，得到柔和的延展。
 */
function extendColors(px, mask, w, h, box) {
  const { x: bx, y: by, w: bw, h: bh } = box;
  const filled = new Uint8Array(w * h);
  const queue = new Int32Array(bw * bh);
  let head = 0;
  let tail = 0;
  for (let y = by; y < by + bh; y++) {
    for (let x = bx; x < bx + bw; x++) {
      const i = y * w + x;
      if (mask[i]) {
        filled[i] = 1;
        queue[tail++] = i;
      }
    }
  }
  while (head < tail) {
    const i = queue[head++];
    const x = i % w;
    const y = (i / w) | 0;
    const nb = [x > bx ? i - 1 : -1, x < bx + bw - 1 ? i + 1 : -1, y > by ? i - w : -1, y < by + bh - 1 ? i + w : -1];
    for (const j of nb) {
      if (j < 0 || filled[j]) continue;
      filled[j] = 1;
      px[j * 4] = px[i * 4];
      px[j * 4 + 1] = px[i * 4 + 1];
      px[j * 4 + 2] = px[i * 4 + 2];
      queue[tail++] = j;
    }
  }
  // 只模糊非衣物像素
  const radius = 4;
  for (let pass = 0; pass < 2; pass++) {
    const copy = px.slice();
    for (let y = by; y < by + bh; y++) {
      for (let x = bx; x < bx + bw; x++) {
        const i = y * w + x;
        if (mask[i]) continue;
        let r = 0;
        let g = 0;
        let b = 0;
        let c = 0;
        for (let k = -radius; k <= radius; k++) {
          const xx = pass === 0 ? x + k : x;
          const yy = pass === 0 ? y : y + k;
          if (xx < bx || xx >= bx + bw || yy < by || yy >= by + bh) continue;
          const j = (yy * w + xx) * 4;
          r += copy[j];
          g += copy[j + 1];
          b += copy[j + 2];
          c++;
        }
        px[i * 4] = r / c;
        px[i * 4 + 1] = g / c;
        px[i * 4 + 2] = b / c;
      }
    }
  }
}

/**
 * 逐行统计衣物所占的横向区段（索引 0 为照片底部），每行最多两段 [u0, u1]（0..1，相对于裁剪范围），
 * 例如裤子在裆部以下是两段（两条裤腿）。
 */
function rowRuns(mask, w, box) {
  const rows = [];
  const { x: cx, y: cy, w: cw, h: ch } = box;
  const minRun = Math.max(2, Math.round(cw * 0.04));
  const maxGap = Math.max(1, Math.round(cw * 0.02));
  for (let r = 0; r < RUN_ROWS; r++) {
    const y = cy + Math.min(ch - 1, Math.round((1 - (r + 0.5) / RUN_ROWS) * (ch - 1)));
    const runs = [];
    let start = -1;
    let gap = 0;
    for (let x = cx; x < cx + cw; x++) {
      const fg = mask[y * w + x] === 1;
      if (fg) {
        if (start < 0) start = x;
        gap = 0;
      } else if (start >= 0) {
        gap++;
        if (gap > maxGap) {
          const end = x - gap;
          if (end - start + 1 >= minRun) runs.push([start, end]);
          start = -1;
          gap = 0;
        }
      }
    }
    if (start >= 0) runs.push([start, cx + cw - 1 - gap]);
    rows.push(
      runs
        .filter(([a, b]) => b - a + 1 >= minRun)
        .sort((p, q) => q[1] - q[0] - (p[1] - p[0]))
        .slice(0, 2)
        .sort((p, q) => p[0] - q[0])
        .map(([a, b]) => [(a - cx) / cw, (b - cx + 1) / cw]),
    );
  }
  return rows;
}

/** 背面贴图：水平方向大半径模糊（三遍盒式模糊，半径为宽度的 12%） */
function horizontalBlur(src) {
  const w = src.width;
  const h = src.height;
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  const ctx = canvas.getContext('2d', { willReadFrequently: true });
  ctx.drawImage(src, 0, 0);
  const image = ctx.getImageData(0, 0, w, h);
  const px = image.data;
  const r = Math.max(2, Math.round(w * 0.12));
  const line = new Float32Array(w * 3);
  for (let pass = 0; pass < 3; pass++) {
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        const i = (y * w + x) * 4;
        line[x * 3] = px[i];
        line[x * 3 + 1] = px[i + 1];
        line[x * 3 + 2] = px[i + 2];
      }
      for (let x = 0; x < w; x++) {
        let a = 0;
        let b = 0;
        let c = 0;
        let n = 0;
        for (let k = Math.max(0, x - r); k <= Math.min(w - 1, x + r); k++) {
          a += line[k * 3];
          b += line[k * 3 + 1];
          c += line[k * 3 + 2];
          n++;
        }
        const i = (y * w + x) * 4;
        px[i] = a / n;
        px[i + 1] = b / n;
        px[i + 2] = c / n;
      }
    }
  }
  ctx.putImageData(image, 0, 0);
  return canvas;
}

/** 4 邻域腐蚀（原地） */
function erode(mask, w, h) {
  const copy = mask.slice();
  for (let y = 0; y < h; y++) {
    for (let x = 0; x < w; x++) {
      const i = y * w + x;
      if (!copy[i]) continue;
      if ((x > 0 && !copy[i - 1]) || (x < w - 1 && !copy[i + 1]) || (y > 0 && !copy[i - w]) || (y < h - 1 && !copy[i + w])) {
        mask[i] = 0;
      }
    }
  }
}

function dist2(a, b) {
  return (a[0] - b[0]) ** 2 + (a[1] - b[1]) ** 2 + (a[2] - b[2]) ** 2;
}

function medianColor(list) {
  const channel = (k) => {
    const arr = list.map((c) => c[k]).sort((x, y) => x - y);
    return arr[arr.length >> 1] ?? 128;
  };
  return [channel(0), channel(1), channel(2)];
}

function toHex([r, g, b]) {
  return '#' + [r, g, b].map((v) => Math.round(v).toString(16).padStart(2, '0')).join('');
}
