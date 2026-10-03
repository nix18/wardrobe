# 衣橱管家

一个本地优先的 Android 衣物管理应用：拍照或导入衣物照片，用多模态大模型自动打上多维标签，按标签/自然语言检索，
上传照片查重；按身高、体重、三围生成真实比例的 3D 人体并进行试穿。数据保存在本机，可通过 WebDAV / FTP 同步。

## 功能

- **衣物管理**：照片、类别、风格、备注、存放位置、品牌、尺码、价格、收藏；类别、风格、位置都可以自定义。
- **AI 识图打标**：支持 OpenAI Chat Completions、OpenAI Responses、Anthropic Messages 三种接口格式，可自定义 Base URL、API Key、额外请求头与请求体。
  内置 OpenAI、Anthropic、DeepSeek、通义千问、智谱、豆包、Kimi、Gemini、硅基流动、OpenRouter、Ollama 等预设。
  提示词按模型家族（GPT / Claude / Gemini / DeepSeek / Qwen / GLM / 豆包 / Kimi / 开源模型）自动匹配模板，用户可以逐个修改。
  识图、查重比对、搜索理解三类任务可以分别指定服务商。批量导入时在后台排队识别。
- **检索**：本地向量索引（离线哈希向量，可选远程 Embedding）与关键词混合排序；支持按标签筛选和自然语言描述。
- **以图查重**：先识别标签 → 向量召回候选 → 结合图像指纹（dHash、颜色直方图）排序 → 把候选与新照片成对交给多模态模型判断是否同一件，命中即停止。
- **3D 试穿**：MakeHuman（CC0）参数化人体，按身高、体重、胸腰臀围、腿长、肩宽自动拟合（三围误差 < 0.5cm），
  可保存多个人体模型（支持按国标号型 GB/T 1335 一键推荐尺寸）；上装、外套、连衣裙、半身裙、裤装、鞋、帽按版型（袖长、衣长、松紧）生成并贴上商品照片。
- **同步与备份**：WebDAV（坚果云、Nextcloud、群晖等）、FTP / FTPS；记录级“最后写入者胜”合并、删除墓碑；也可以导出/导入 zip 备份。新增其他云存储只需实现一个 `RemoteStorage` 接口。

## 项目结构

| 模块 | 说明 |
| --- | --- |
| `core/model` | 纯 Kotlin 数据模型（衣物、标签、分类、人体、AI 与同步配置），可序列化、带同步字段 |
| `core/ai` | 三种接口格式的统一客户端、端点解析、JSON 容错解析、提示词模板与渲染、服务商预设、远程 Embedding |
| `core/vector` | 离线哈希向量（中文字/双字、英文词/三元组、同义词与颜色族扩展）与内存余弦索引 |
| `core/domain` | 人体尺寸推荐、图像指纹、查重流程、检索排序、标签词表、试穿参数推断 |
| `core/sync` | 远端存储抽象（WebDAV / FTP / 本地目录）、快照格式与合并 |
| `app` | Android 应用：Room、DataStore、WorkManager、Hilt、Jetpack Compose（Material 3）界面、试穿 WebView 宿主 |
| `tryon-web` | 3D 试穿场景（three.js），打包进 `app/src/main/assets/tryon/`，详见 [tryon-web/README.md](tryon-web/README.md) |

更多设计说明见 [docs/architecture.md](docs/architecture.md)。

## 构建

需要 JDK 21 与 Android SDK（compileSdk 37）。

```bash
./gradlew :app:assembleDebug          # 调试 APK：app/build/outputs/apk/debug/
./gradlew :core:model:test :core:ai:test :core:vector:test :core:domain:test :core:sync:test
```

修改 `tryon-web/` 后需要重新打包（Node 22）：

```bash
cd tryon-web && npm ci && npm run build && node test/fit.test.mjs && node test/garments.test.mjs
```

GitHub Actions（`.github/workflows/ci.yml`）会运行全部单元测试、构建调试 APK（可在运行记录的 Artifacts 中下载），
并校验试穿场景的打包产物与源码一致。

## 使用提示

1. 设置 → AI 服务：选择预设或自定义服务，填写 API Key 后点“测试连接”。识图与查重需要支持图片输入的模型。
2. 衣橱 → 右下角添加：拍照或多选相册图片；也可以从相册“分享”到本应用。
3. 搜索 → 以图查重：先查重再决定是否新建，识别结果会直接带入新建页面。
4. 试穿：右上角切换或管理人体模型；底部按部位选择衣物，可旋转、切换正/侧/背面、截图分享。

## 许可

本项目以 GPL-3.0 发布。3D 人体数据来自 MakeHuman / MPFB2（CC0 1.0）；第三方组件见应用“关于”页面。
