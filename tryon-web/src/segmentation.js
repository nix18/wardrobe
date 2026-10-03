// 衣物分割：MediaPipe 多类别人像分割模型（selfie_multiclass_256x256，Apache-2.0），
// 逐像素分为 背景/头发/身体皮肤/脸部皮肤/衣服/其他配饰。只在需要时加载（首次处理带照片的衣物），
// 模型与 wasm 随应用打包在 assets/tryon/mediapipe/ 下，完全离线。
import { ImageSegmenter } from '@mediapipe/tasks-vision';

export const LABEL = { BACKGROUND: 0, HAIR: 1, BODY_SKIN: 2, FACE_SKIN: 3, CLOTHES: 4, OTHERS: 5 };

let baseUrl = null;
let segmenterPromise = null;
let queue = Promise.resolve();

/** 设置资源目录（main.js 根据脚本地址确定） */
export function configureSegmentation(url) {
  baseUrl = url.endsWith('/') ? url : `${url}/`;
}

function getSegmenter() {
  if (!segmenterPromise) {
    if (!baseUrl) return Promise.reject(new Error('segmentation not configured'));
    segmenterPromise = ImageSegmenter.createFromOptions(
      {
        wasmLoaderPath: `${baseUrl}vision_wasm_internal.js`,
        wasmBinaryPath: `${baseUrl}vision_wasm_internal.wasm`,
      },
      {
        baseOptions: { modelAssetPath: `${baseUrl}selfie_multiclass_256x256.tflite`, delegate: 'CPU' },
        runningMode: 'IMAGE',
        outputCategoryMask: true,
        outputConfidenceMasks: false,
      },
    ).catch((e) => {
      segmenterPromise = null; // 允许下次重试
      throw e;
    });
  }
  return segmenterPromise;
}

/**
 * 对画布做分割，返回与画布同尺寸的类别标签（Uint8Array，取值见 LABEL）；不可用时返回 null。
 * 调用串行执行（同一时刻只运行一个推理）。
 */
export function segmentLabels(canvas) {
  const run = queue.then(async () => {
    try {
      const segmenter = await getSegmenter();
      const result = segmenter.segment(canvas);
      try {
        const mask = result.categoryMask;
        if (!mask || mask.width !== canvas.width || mask.height !== canvas.height) return null;
        return mask.getAsUint8Array().slice();
      } finally {
        result.close();
      }
    } catch (e) {
      console.warn('[tryon] segmentation unavailable:', e && e.message);
      return null;
    }
  });
  queue = run.catch(() => null);
  return run;
}
