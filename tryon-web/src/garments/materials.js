// 衣物材质：带“裁剪场”的布料材质。每个顶点有一个 cut 值，片元着色器丢弃 cut<0 的部分，
// 这样同一张基础网格可以按任意袖长、衣长、裤长裁出干净的边缘，而不需要重新剖分网格。
import * as THREE from 'three';

function withCut(material) {
  material.onBeforeCompile = (shader) => {
    shader.vertexShader = shader.vertexShader
      .replace('#include <common>', '#include <common>\nattribute float cut;\nvarying float vCut;')
      .replace('#include <begin_vertex>', '#include <begin_vertex>\nvCut = cut;');
    shader.fragmentShader = shader.fragmentShader
      .replace('#include <common>', '#include <common>\nvarying float vCut;')
      .replace('void main() {', 'void main() {\n  if (vCut < 0.0) discard;');
  };
  material.customProgramCacheKey = () => 'garment-cut';
  return material;
}

/** 布料：粗糙、带一点绒感（sheen），双面渲染以便从领口、袖口看到内侧 */
export function fabricMaterial({ map = null, color = '#9aa3ad', vertexColors = false, roughness = 0.88 } = {}) {
  const base = new THREE.Color(color);
  const sheenColor = base.clone().lerp(new THREE.Color('#ffffff'), 0.35);
  return withCut(
    new THREE.MeshPhysicalMaterial({
      map,
      color: map ? '#ffffff' : base,
      vertexColors,
      roughness,
      metalness: 0,
      sheen: 0.6,
      sheenRoughness: 0.75,
      sheenColor,
      side: THREE.DoubleSide,
    }),
  );
}
