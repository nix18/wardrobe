# tryon-web：3D 试穿场景

试穿页是一个 three.js 网页，打包后放在 `app/src/main/assets/tryon/`，由 Android 端的 WebView
（`ui/tryon/TryOnWebView.kt`）通过 `WebViewAssetLoader` 加载。

## 目录

| 路径 | 说明 |
| --- | --- |
| `src/main.js` | 场景入口，对外暴露 `window.WardrobeTryOn`（`setState / setView / resetView / setAutoRotate / snapshot`），通过 `window.AndroidTryOn` 回调 Android |
| `src/body/` | 参数化人体：资源加载（`asset.js`）、MakeHuman 宏观参数合成（`model.js`）、软尺式测量（`measure.js`）、按身高/体重/三围/腿长/肩宽拟合（`fit.js`）、手臂放低为自然站姿（`pose.js`）、人体工厂与缓存（`index.js`） |
| `src/garments/` | 衣物生成：截面凸包径向轮廓（`profile.js`）、tights 基础网格（`tights.js`）、各类衣物构建（`build.js`）、带裁剪场的布料材质（`materials.js`） |
| `src/textures.js` | 商品照片预处理：按 bbox 裁剪、去纯色背景、提取主色、逐行统计衣物轮廓 |
| `tools/bake_body.py` | 把 MakeHuman 数据烘焙为 `assets/tryon/body/body.json + body.bin` |
| `test/` | Node 下运行的拟合精度测试与衣物生成冒烟测试（CI 会执行） |
| `demo/` | 桌面浏览器调试页与示例衣物图片 |

## 常用命令

```bash
npm ci
npm run build                  # 打包到 ../app/src/main/assets/tryon/（提交前务必执行，CI 会校验产物是否最新）
node test/fit.test.mjs         # 拟合精度：三围误差需 < 0.5cm
node test/garments.test.mjs    # 各体型 × 各类衣物的生成冒烟测试
# 调试页：在仓库根目录执行 python3 -m http.server 8000，然后打开
#   http://localhost:8000/tryon-web/demo/?demo&outfit=casual&body=female
#   可选参数：outfit=casual|dress|coat|summer|blouse|none，body=female|male|curvy，dark=1
```

## 人体模型数据与许可

人体使用 MakeHuman / MPFB2 的 hm08 基础网格、形体 target 与 game_engine 骨骼权重，均为 **CC0 1.0**（可商用、无需署名）。
NAVER 的 [anny](https://github.com/naver/anny)（Apache-2.0）在 PyPI 包中附带了这些 CC0 数据，烘焙时从中读取：

```bash
pip download anny==0.6.1 --no-deps -d /tmp/anny
unzip -q /tmp/anny/anny-0.6.1-py3-none-any.whl 'anny/data/mpfb2/*' -d /tmp/anny
python3 tools/bake_body.py /tmp/anny/anny/data/mpfb2 ../app/src/main/assets/tryon/body
```

烘焙结果只保留成年人、平均肌肉量的宏观 target（性别 × 体重 × 身高、胸部）以及胸/腰/臀围、肩宽、腿长、四肢围度等测量 target，约 3MB。

## 实现要点

- **拟合**：先用宏观参数匹配身高，再按体积（密度 1.02kg/L）匹配体重，最后用牛顿法联合求解胸、腰、臀围与腿长、肩宽的局部 target；
  三围优先，体重的差额分配到四肢围度。胸围在乳点高度、臀围在臀部最突出点高度测量（两者为烘焙时确定的固定标志点顶点），腰围取最细处。
- **姿势**：MakeHuman 默认是 A 字姿势且小臂前弯约 40°。先伸直肘部，再绕肩关节放低手臂；角度按“手与前臂不碰到髋部/大腿”自动选取，
  穿外套时留更大间隙。
- **衣物**：以 MakeHuman 的 helper-tights（覆盖全身的“紧身衣”，随体型与姿势变形）为基础网格，细分后按骨骼权重混合三种投影：
  躯干投影到“截面凸包 + 松量（+ 垂坠）”，手臂与腿沿肢体轴线径向外扩；再用每顶点的裁剪场在着色器中截出领口、袖长、衣长、裤长。
  裙摆、长外套下摆在凸包轮廓上逐圈放样。照片按正视角平面投影，并按照片中逐行的衣物轮廓映射，避免采到背景。
- **性能**：拟合约 0.1～0.2 秒、生成整套衣物约 0.1 秒（桌面 CPU 渲染测得），结果按人体尺寸缓存。
