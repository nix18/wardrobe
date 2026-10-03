#!/usr/bin/env python3
"""
把 MakeHuman（MPFB2）的 hm08 基础网格与形变 target 烘焙成试穿页使用的紧凑二进制资源。

数据来源：MakeHuman / MPFB2 的基础网格、target 与骨骼权重（CC0 1.0，可商用、无需署名）。
最方便的获取方式是 NAVER 的 anny 包（Apache-2.0，内置了 MPFB2 的 CC0 数据）：

    pip download anny==0.6.1 --no-deps -d /tmp/anny
    unzip -q /tmp/anny/anny-0.6.1-py3-none-any.whl 'anny/data/mpfb2/*' -d /tmp/anny
    python3 tools/bake_body.py /tmp/anny/anny/data/mpfb2 ../app/src/main/assets/tryon/body

输出：
    body.json  清单（顶点数、分组、关节、target 列表、各缓冲区在 body.bin 中的位置）
    body.bin   小端二进制：顶点坐标(float32, 米) / 三角形索引(uint16) / target 稀疏增量(uint16 索引 + int16 量化增量)
               / 每顶点部位标签(uint8) / 手臂、小臂、腿的骨骼权重(uint8, 0..255)

只保留成年人（young）、平均肌肉量的宏观 target，以及胸/腰/臀等测量 target，控制资源体积。
"""
import gzip
import json
import os
import sys

import numpy as np

DM_TO_M = 0.1

# 人体以外需要的辅助几何
HELPER_GROUPS = ['helper-l-eye', 'helper-r-eye', 'helper-tights', 'helper-skirt']

# 运行时需要的关节（关节位置 = 关节立方体 8 个顶点的平均值，随体型变形）
JOINTS = [
    'joint-neck', 'joint-head', 'joint-pelvis', 'joint-spine-1', 'joint-spine-2', 'joint-spine-3', 'joint-spine-4',
    *[f'joint-{s}-{j}' for s in ('l', 'r') for j in ('clavicle', 'shoulder', 'elbow', 'hand', 'upper-leg', 'knee', 'ankle')],
]

WEIGHTS = ('minweight', 'averageweight', 'maxweight')
CUPS = ('mincup', 'averagecup', 'maxcup')
FIRMS = ('minfirmness', 'averagefirmness', 'maxfirmness')
RACES = ('african', 'asian', 'caucasian')

MEASURES = [
    'torso/measure-bust-circ', 'torso/measure-underbust-circ', 'torso/measure-waist-circ', 'torso/measure-hips-circ',
    'torso/measure-shoulder-dist', 'neck/measure-neck-circ', 'arms/measure-upperarm-circ',
    'legs/measure-thigh-circ', 'legs/measure-upperleg-height', 'legs/measure-lowerleg-height',
]

# 部位标签（与 tryon-web/src/body/asset.js 中的 PART 保持一致）
PARTS = {
    'HEAD': 0, 'NECK': 1, 'TORSO': 2,
    'ARM_L_UP': 3, 'ARM_L_LO': 4, 'HAND_L': 5, 'ARM_R_UP': 6, 'ARM_R_LO': 7, 'HAND_R': 8,
    'LEG_L_UP': 9, 'LEG_L_LO': 10, 'FOOT_L': 11, 'LEG_R_UP': 12, 'LEG_R_LO': 13, 'FOOT_R': 14,
}


def bone_part(bone):
    side = 'L' if bone.endswith('_l') else 'R' if bone.endswith('_r') else ''
    base = bone[:-2] if side else bone
    if base in ('head',):
        return 'HEAD'
    if base in ('neck_01',):
        return 'NECK'
    if base in ('spine_01', 'spine_02', 'spine_03', 'pelvis', 'clavicle', 'Root'):
        return 'TORSO'
    if base == 'upperarm':
        return f'ARM_{side}_UP'
    if base == 'lowerarm':
        return f'ARM_{side}_LO'
    if base == 'hand' or base.startswith(('thumb', 'index', 'middle', 'ring', 'pinky')):
        return f'HAND_{side}'
    if base == 'thigh':
        return f'LEG_{side}_UP'
    if base == 'calf':
        return f'LEG_{side}_LO'
    if base in ('foot', 'ball'):
        return f'FOOT_{side}'
    raise ValueError(f'unknown bone {bone}')


def load_obj(path):
    verts, faces = [], []
    group = None
    with open(path) as f:
        for line in f:
            if line.startswith('v '):
                verts.append([float(t) for t in line.split()[1:4]])
            elif line.startswith('g '):
                group = line.split()[1]
            elif line.startswith('f '):
                faces.append((group, [int(p.split('/')[0]) - 1 for p in line.split()[1:]]))
    return np.array(verts, dtype=np.float64), faces


def load_target(root, rel):
    path = os.path.join(root, 'targets', rel + '.target.gz')
    idx, delta = [], []
    with gzip.open(path, 'rt') as f:
        for line in f:
            p = line.split()
            if len(p) == 4:
                idx.append(int(p[0]))
                delta.append([float(p[1]), float(p[2]), float(p[3])])
    return np.array(idx, dtype=np.int64), np.array(delta, dtype=np.float64).reshape(-1, 3)


def dense(root, rel, n):
    out = np.zeros((n, 3))
    idx, d = load_target(root, rel)
    if len(idx):
        out[idx] = d
    return out


def build_targets(root, n):
    """返回 [(name, dense_delta_dm)]，name 为运行时使用的规范名"""
    targets = []
    for g in ('female', 'male'):
        # 三个种族 target 等权平均（MakeHuman 默认），烘焙成单一的性别形体
        avg = sum(dense(root, f'macrodetails/{r}-{g}-young', n) for r in RACES) / 3.0
        targets.append((f'race/{g}', avg))
        for w in WEIGHTS:
            targets.append((f'universal/{g}/{w}', dense(root, f'macrodetails/universal-{g}-young-averagemuscle-{w}', n)))
            for h in ('minheight', 'maxheight'):
                targets.append((f'height/{g}/{w}/{h}', dense(root, f'macrodetails/height/{g}-young-averagemuscle-{w}-{h}', n)))
    for w in WEIGHTS:
        for c in CUPS:
            for fm in FIRMS:
                if c == 'averagecup' and fm == 'averagefirmness':
                    continue
                targets.append((f'breast/{w}/{c}/{fm}', dense(root, f'breast/female-young-averagemuscle-{w}-{c}-{fm}', n)))
    for m in MEASURES:
        name = m.split('/')[1].replace('measure-', '')
        for direction in ('incr', 'decr'):
            targets.append((f'measure/{name}/{direction}', dense(root, f'{m}-{direction}', n)))
    return targets


def find_landmarks(src, verts, part, body_faces):
    """在默认女性形体上用几何规则找出固定的解剖标志点顶点（拓扑不变，所有体型通用）"""
    body = sorted({i for f in body_faces for i in f})
    female = verts + dense(src, 'macrodetails/caucasian-female-young', len(verts)) / 3 \
        + dense(src, 'macrodetails/asian-female-young', len(verts)) / 3 \
        + dense(src, 'macrodetails/african-female-young', len(verts)) / 3
    y = female[body, 1]
    y0, h = y.min(), y.max() - y.min()
    torso = [i for i in body if part[i] == PARTS['TORSO']]
    out = {}
    for name, sign in (('nipple-l', 1), ('nipple-r', -1)):
        cand = [i for i in torso if 0.3 < sign * female[i, 0] < 1.4 and 0.66 < (female[i, 1] - y0) / h < 0.78]
        out[name] = max(cand, key=lambda i: female[i, 2])
    mid = [i for i in torso if abs(female[i, 0]) < 0.12 and (female[i, 1] - y0) / h < 0.55]
    out['crotch'] = min(mid, key=lambda i: female[i, 1])
    # 臀部最突出点（最靠后），臀围在此高度测量
    for name, sign in (('buttock-l', 1), ('buttock-r', -1)):
        cand = [i for i in torso if 0.3 < sign * female[i, 0] < 1.2 and 0.44 < (female[i, 1] - y0) / h < 0.56]
        out[name] = min(cand, key=lambda i: female[i, 2])
    return out


def main(src, out_dir):
    verts, faces = load_obj(os.path.join(src, '3dobjs', 'base.obj'))
    n_all = len(verts)

    def faces_of(group):
        return [f for g, f in faces if g == group]

    body_faces = faces_of('body')
    helper_faces = {g: faces_of(g) for g in HELPER_GROUPS}
    joint_faces = {j: faces_of(j) for j in JOINTS}
    for j, fs in joint_faces.items():
        if not fs:
            raise SystemExit(f'missing joint group {j}')

    # ---- 顶点子集（保持原始顺序，便于调试）
    used = set()
    for fs in [body_faces, *helper_faces.values(), *joint_faces.values()]:
        for f in fs:
            used.update(f)
    subset = np.array(sorted(used), dtype=np.int64)
    if len(subset) >= 65536:
        raise SystemExit('too many vertices for uint16 indices')
    remap = -np.ones(n_all, dtype=np.int64)
    remap[subset] = np.arange(len(subset))

    def triangles(fs):
        tris = []
        for f in fs:
            for k in range(1, len(f) - 1):
                tris.append((f[0], f[k], f[k + 1]))
        return remap[np.array(tris, dtype=np.int64)].reshape(-1)

    groups = {'body': triangles(body_faces)}
    groups['eyes'] = np.concatenate([triangles(helper_faces['helper-l-eye']), triangles(helper_faces['helper-r-eye'])])
    groups['tights'] = triangles(helper_faces['helper-tights'])
    groups['skirt'] = triangles(helper_faces['helper-skirt'])
    joints = {}
    for j, fs in joint_faces.items():
        ids = sorted({i for f in fs for i in f})
        joints[j.replace('joint-', '')] = [int(remap[i]) for i in ids]

    # ---- target：只保留子集内的非零增量，按 target 单独量化为 int16
    t_names, t_offsets, t_counts, t_scales = [], [], [], []
    all_idx, all_delta = [], []
    offset = 0
    for name, d in build_targets(src, n_all):
        d = d[subset] * DM_TO_M
        nz = np.where(np.abs(d).max(axis=1) > 1e-7)[0]
        if len(nz) == 0:
            continue  # 例如 universal-*-averageweight：基础网格本身
        vals = d[nz]
        scale = float(np.abs(vals).max()) / 32767.0
        q = np.round(vals / scale).astype(np.int16)
        t_names.append(name)
        t_offsets.append(offset)
        t_counts.append(len(nz))
        t_scales.append(scale)
        all_idx.append(nz.astype(np.uint16))
        all_delta.append(q.reshape(-1))
        offset += len(nz)

    # ---- 骨骼权重：部位标签 + 手臂蒙皮权重
    weights = json.load(open(os.path.join(src, 'rigs', 'standard', 'weights.game_engine.json')))['weights']
    part_w = np.zeros((n_all, len(PARTS)))
    total = np.zeros(n_all)
    arm = {'L': np.zeros(n_all), 'R': np.zeros(n_all)}
    fore = {'L': np.zeros(n_all), 'R': np.zeros(n_all)}
    leg = {'L': np.zeros(n_all), 'R': np.zeros(n_all)}
    for bone, entries in weights.items():
        if not entries:
            continue
        part = bone_part(bone)
        for i, w in entries:
            part_w[i, PARTS[part]] += w
            total[i] += w
            if part.startswith(('ARM_', 'HAND_')):
                side = part.split('_')[1]
                arm[side][i] += w
                if not part.endswith('_UP'):
                    fore[side][i] += w
            if part.startswith(('LEG_', 'FOOT_')):
                leg[part.split('_')[1]][i] += w
    part = part_w.argmax(axis=1).astype(np.uint8)
    safe = np.where(total > 0, total, 1)

    def to_u8(a):
        return np.clip(np.round(a / safe * 255), 0, 255).astype(np.uint8)

    landmarks = find_landmarks(src, verts, part, body_faces)

    positions = (verts[subset] * DM_TO_M).astype(np.float32)

    # ---- 写出
    os.makedirs(out_dir, exist_ok=True)
    blobs = []
    layout = {}
    cursor = 0

    def add(name, arr):
        nonlocal cursor
        data = arr.tobytes()
        layout[name] = {'byteOffset': cursor, 'byteLength': len(data)}
        blobs.append(data)
        cursor += len(data)
        pad = (-cursor) % 4
        if pad:
            blobs.append(b'\0' * pad)
            cursor += pad

    add('positions', positions.reshape(-1))
    index_groups = {}
    index_all = []
    start = 0
    for g, tris in groups.items():
        index_groups[g] = {'start': start, 'count': int(len(tris))}
        index_all.append(tris.astype(np.uint16))
        start += len(tris)
    add('indices', np.concatenate(index_all))
    add('targetIndices', np.concatenate(all_idx))
    add('targetDeltas', np.concatenate(all_delta))
    add('part', part[subset])
    add('armL', to_u8(arm['L'])[subset])
    add('armR', to_u8(arm['R'])[subset])
    add('foreL', to_u8(fore['L'])[subset])
    add('foreR', to_u8(fore['R'])[subset])
    add('legL', to_u8(leg['L'])[subset])
    add('legR', to_u8(leg['R'])[subset])

    manifest = {
        'version': 1,
        'source': 'MakeHuman/MPFB2 hm08 basemesh, targets and game_engine rig weights (CC0 1.0)',
        'unit': 'm',
        'axes': 'y up, z forward (face), +x = character left',
        'vertexCount': int(len(subset)),
        'groups': index_groups,
        'joints': joints,
        'parts': PARTS,
        'landmarks': {k: int(remap[v]) for k, v in landmarks.items()},
        'targets': [
            {'name': n, 'offset': int(o), 'count': int(c), 'scale': s}
            for n, o, c, s in zip(t_names, t_offsets, t_counts, t_scales)
        ],
        'buffers': layout,
    }
    with open(os.path.join(out_dir, 'body.bin'), 'wb') as f:
        for b in blobs:
            f.write(b)
    with open(os.path.join(out_dir, 'body.json'), 'w') as f:
        json.dump(manifest, f, ensure_ascii=False, separators=(',', ':'))
    print(f'vertices {len(subset)}, targets {len(t_names)}, nonzero deltas {offset}, bin {cursor / 1e6:.2f} MB')


if __name__ == '__main__':
    if len(sys.argv) != 3:
        raise SystemExit(__doc__)
    main(sys.argv[1], sys.argv[2])
