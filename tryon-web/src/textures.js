// 衣物贴图预处理：
// 1. 按 AI 给出的 bbox 裁剪；
// 2. 以边框像素估计背景色，从边缘泛洪填充去除纯色背景（平铺/挂拍照片常见）；
// 3. 统计衣物主色，用主色填充背景区域，避免背景色被贴到衣服上；
// 4. 进一步裁剪到衣物轮廓，生成 three.js 贴图。
import * as THREE from 'three';

const MAX_SIDE = 768;
const cache = new Map();

export function loadGarmentTexture(url, bbox, anisotropy = 4) {
  const key = `${url}|${bbox ? bbox.join(',') : ''}`;
  if (!cache.has(key)) {
    cache.set(
      key,
      processImage(url, bbox).then((result) => {
        const texture = new THREE.CanvasTexture(result.canvas);
        texture.colorSpace = THREE.SRGBColorSpace;
        texture.anisotropy = anisotropy;
        texture.wrapS = THREE.ClampToEdgeWrapping;
        texture.wrapT = THREE.ClampToEdgeWrapping;
        texture.generateMipmaps = true;
        texture.minFilter = THREE.LinearMipmapLinearFilter;
        return { texture, color: result.color, removedBackground: result.removedBackground, runs: result.runs };
      }).catch((error) => {
        cache.delete(key);
        throw error;
      }),
    );
  }
  return cache.get(key);
}

export function clearTextureCache() {
  cache.forEach((p) => p.then((r) => r.texture.dispose()).catch(() => {}));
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

async function processImage(url, bbox) {
  const img = await loadImage(url);
  const W = img.naturalWidth;
  const H = img.naturalHeight;
  let sx = 0;
  let sy = 0;
  let sw = W;
  let sh = H;
  if (Array.isArray(bbox) && bbox.length === 4 && bbox[2] - bbox[0] > 0.1 && bbox[3] - bbox[1] > 0.1) {
    const pad = 0.02;
    sx = Math.max(0, (bbox[0] - pad) * W);
    sy = Math.max(0, (bbox[1] - pad) * H);
    sw = Math.min(W, (bbox[2] + pad) * W) - sx;
    sh = Math.min(H, (bbox[3] + pad) * H) - sy;
  }
  const scale = Math.min(1, MAX_SIDE / Math.max(sw, sh));
  const w = Math.max(8, Math.round(sw * scale));
  const h = Math.max(8, Math.round(sh * scale));
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  const ctx = canvas.getContext('2d', { willReadFrequently: true });
  ctx.drawImage(img, sx, sy, sw, sh, 0, 0, w, h);
  const image = ctx.getImageData(0, 0, w, h);
  const px = image.data;

  // ---- 背景估计（边框像素中位数）
  const border = [];
  const pushPixel = (x, y) => {
    const i = (y * w + x) * 4;
    border.push([px[i], px[i + 1], px[i + 2]]);
  };
  for (let x = 0; x < w; x += 2) {
    pushPixel(x, 0);
    pushPixel(x, h - 1);
  }
  for (let y = 0; y < h; y += 2) {
    pushPixel(0, y);
    pushPixel(w - 1, y);
  }
  const bg = medianColor(border);
  const spread = Math.sqrt(border.reduce((s, c) => s + dist2(c, bg), 0) / border.length);
  const tolerance = Math.min(64, Math.max(26, 20 + spread * 1.4));
  const tol2 = tolerance * tolerance;

  // ---- 从边缘泛洪
  const mask = new Uint8Array(w * h); // 1 = 背景
  let removedBackground = false;
  if (spread < 48) {
    const queue = new Int32Array(w * h);
    let head = 0;
    let tail = 0;
    const tryPush = (x, y) => {
      const idx = y * w + x;
      if (mask[idx]) return;
      const i = idx * 4;
      const d = (px[i] - bg[0]) ** 2 + (px[i + 1] - bg[1]) ** 2 + (px[i + 2] - bg[2]) ** 2;
      if (d < tol2) {
        mask[idx] = 1;
        queue[tail++] = idx;
      }
    };
    for (let x = 0; x < w; x++) {
      tryPush(x, 0);
      tryPush(x, h - 1);
    }
    for (let y = 0; y < h; y++) {
      tryPush(0, y);
      tryPush(w - 1, y);
    }
    while (head < tail) {
      const idx = queue[head++];
      const x = idx % w;
      const y = (idx / w) | 0;
      if (x > 0) tryPush(x - 1, y);
      if (x < w - 1) tryPush(x + 1, y);
      if (y > 0) tryPush(x, y - 1);
      if (y < h - 1) tryPush(x, y + 1);
    }
    const fg = mask.reduce((s, v) => s + (v ? 0 : 1), 0) / (w * h);
    // 中心区域通常是衣物主体；若中心也被大量判为背景，说明衣物与背景颜色太接近（如白衣服放在白床单上），泛洪“漏”进了衣服
    let centerBg = 0;
    let centerTotal = 0;
    for (let y = Math.floor(h * 0.2); y < h * 0.8; y += 2) {
      for (let x = Math.floor(w * 0.3); x < w * 0.7; x += 2) {
        centerTotal++;
        if (mask[y * w + x]) centerBg++;
      }
    }
    const leaked = centerTotal > 0 && centerBg / centerTotal > 0.2;
    // 前景过少/过多或发生泄漏时放弃去背景（仍然保留 bbox 裁剪）
    removedBackground = !leaked && fg > 0.08 && fg < 0.97;
    if (removedBackground) {
      // 膨胀两次背景掩码，去掉衣物边缘的抗锯齿“光晕”
      dilate(mask, w, h);
      dilate(mask, w, h);
    } else {
      mask.fill(0);
    }
  }

  // ---- 衣物主色（前景像素中位数）
  const samples = [];
  let minX = w;
  let minY = h;
  let maxX = 0;
  let maxY = 0;
  for (let y = 0; y < h; y++) {
    for (let x = 0; x < w; x++) {
      const idx = y * w + x;
      if (mask[idx]) continue;
      if (x < minX) minX = x;
      if (x > maxX) maxX = x;
      if (y < minY) minY = y;
      if (y > maxY) maxY = y;
      if ((x + y) % 3 === 0) {
        const i = idx * 4;
        samples.push([px[i], px[i + 1], px[i + 2]]);
      }
    }
  }
  const color = samples.length ? medianColor(samples) : bg;

  // ---- 背景填充主色（边缘轻微羽化）
  if (removedBackground) {
    for (let idx = 0; idx < w * h; idx++) {
      if (!mask[idx]) continue;
      const i = idx * 4;
      px[i] = color[0];
      px[i + 1] = color[1];
      px[i + 2] = color[2];
    }
    ctx.putImageData(image, 0, 0);
    // 裁剪到衣物轮廓
    const margin = 2;
    const cx = Math.max(0, minX - margin);
    const cy = Math.max(0, minY - margin);
    const cw = Math.min(w, maxX + margin + 1) - cx;
    const ch = Math.min(h, maxY + margin + 1) - cy;
    const runs = rowRuns(mask, w, h, cx, cy, cw, ch);
    if (cw > 16 && ch > 16 && (cw < w * 0.97 || ch < h * 0.97)) {
      const cropped = document.createElement('canvas');
      cropped.width = cw;
      cropped.height = ch;
      cropped.getContext('2d').drawImage(canvas, cx, cy, cw, ch, 0, 0, cw, ch);
      return { canvas: cropped, color: toHex(color), removedBackground, runs };
    }
    return { canvas, color: toHex(color), removedBackground, runs: rowRuns(mask, w, h, 0, 0, w, h) };
  }
  // 去背景失败时，至少裁掉与背景色明显不同的像素范围之外的部分
  const content = contentBox(px, w, h, bg, tol2 * 1.6);
  if (content && (content.w < w * 0.95 || content.h < h * 0.95)) {
    const cropped = document.createElement('canvas');
    cropped.width = content.w;
    cropped.height = content.h;
    cropped.getContext('2d').drawImage(canvas, content.x, content.y, content.w, content.h, 0, 0, content.w, content.h);
    return { canvas: cropped, color: toHex(color), removedBackground };
  }
  return { canvas, color: toHex(color), removedBackground };
}

const RUN_ROWS = 48;

/**
 * 逐行统计衣物（前景）所占的横向区段，用于把照片按衣物轮廓贴到 3D 衣物上。
 * 返回 RUN_ROWS 行（索引 0 为照片底部），每行最多两段 [u0, u1]（0..1，相对于裁剪后的画布），
 * 例如裤子在裆部以下是两段（两条裤腿）。
 */
function rowRuns(mask, w, h, cx, cy, cw, ch) {
  const rows = [];
  const minRun = Math.max(2, Math.round(cw * 0.04));
  const maxGap = Math.max(1, Math.round(cw * 0.02));
  for (let r = 0; r < RUN_ROWS; r++) {
    const y = cy + Math.min(ch - 1, Math.round((1 - (r + 0.5) / RUN_ROWS) * (ch - 1)));
    const runs = [];
    let start = -1;
    let gap = 0;
    for (let x = cx; x < cx + cw; x++) {
      const fg = !mask[y * w + x];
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
    const best = runs
      .filter(([a, b]) => b - a + 1 >= minRun)
      .sort((p, q) => q[1] - q[0] - (p[1] - p[0]))
      .slice(0, 2)
      .sort((p, q) => p[0] - q[0])
      .map(([a, b]) => [(a - cx) / cw, (b - cx + 1) / cw]);
    rows.push(best);
  }
  return rows;
}

/** 与背景色差异明显的像素的外接矩形 */
function contentBox(px, w, h, bg, threshold2) {
  let minX = w;
  let minY = h;
  let maxX = -1;
  let maxY = -1;
  for (let y = 0; y < h; y++) {
    for (let x = 0; x < w; x++) {
      const i = (y * w + x) * 4;
      const d = (px[i] - bg[0]) ** 2 + (px[i + 1] - bg[1]) ** 2 + (px[i + 2] - bg[2]) ** 2;
      if (d > threshold2) {
        if (x < minX) minX = x;
        if (x > maxX) maxX = x;
        if (y < minY) minY = y;
        if (y > maxY) maxY = y;
      }
    }
  }
  if (maxX < 0) return null;
  const bw = maxX - minX + 1;
  const bh = maxY - minY + 1;
  if (bw < w * 0.3 || bh < h * 0.3) return null;
  return { x: minX, y: minY, w: bw, h: bh };
}

/** 4 邻域膨胀（原地） */
function dilate(mask, w, h) {
  const copy = mask.slice();
  for (let y = 0; y < h; y++) {
    for (let x = 0; x < w; x++) {
      const idx = y * w + x;
      if (copy[idx]) continue;
      if ((x > 0 && copy[idx - 1]) || (x < w - 1 && copy[idx + 1]) || (y > 0 && copy[idx - w]) || (y < h - 1 && copy[idx + w])) {
        mask[idx] = 1;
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
