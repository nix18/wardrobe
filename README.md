# 衣橱管家

一个本地优先的 Android 衣物管理应用：拍照或导入衣物照片，用多模态大模型自动打上多维标签，按标签/自然语言检索，
上传照片查重；用图像生成模型让模特“穿上”衣橱里的衣物，生成正面、侧面、背面三视图。数据保存在本机，可通过 WebDAV / FTP 同步。

## 功能

- **衣物管理**：照片、类别、风格、备注、存放位置、品牌、尺码、价格、收藏；类别、风格、位置都可以自定义。
- **AI 识图打标**：支持 OpenAI Chat Completions、OpenAI Responses、Anthropic Messages 三种接口格式，可自定义 Base URL、API Key、额外请求头与请求体。
  内置 OpenAI、Anthropic、DeepSeek、通义千问、智谱、豆包、Kimi、Gemini、硅基流动、OpenRouter、Ollama 等预设。
  提示词按模型家族（GPT / Claude / Gemini / DeepSeek / Qwen / GLM / 豆包 / Kimi / 开源模型）自动匹配模板，用户可以逐个修改。
  识图、查重比对、搜索理解三类任务可以分别指定服务商。批量导入时在后台排队识别。
- **检索**：本地向量索引（离线哈希向量，可选远程 Embedding）与关键词混合排序；支持按标签筛选和自然语言描述。
- **以图查重**：先识别标签 → 向量召回候选 → 结合图像指纹（dHash、颜色直方图）排序 → 把候选与新照片成对交给多模态模型判断是否同一件，命中即停止。
- **AI 试穿（三视图）**：以模特的正面/侧面/背面全身照为底图，把选中的衣物照片作为参考图交给多图编辑模型，
  先生成正面，再参考正面结果生成侧面与背面，保证三张图中衣物细节一致；结果保存为试穿记录，可全屏查看、分享、存入相册。
  - 模特：预置 6 种身材与外貌，由 AI 文生图生成三视图形象；也可上传自己的照片，由 AI 预处理为干净的标准站姿全身像（或直接使用），再生成侧面与背面。
    身高、体重、三围可按国标号型 GB/T 1335 一键推荐，并写入生成提示词。
  - 图像服务：火山方舟 Seedream、阿里云百炼（通义千问图像 / 万相）、Gemini 原生接口（Nano Banana）、OpenAI Images（gpt-image）、
    以及在 Chat Completions 中输出图片的平台（OpenRouter 等）。参考图超过模型上限时自动把衣物拼成一张图。
  - 试穿、生成模特、照片预处理、生成侧/背面四类任务都有按模型家族区分的提示词模板，可以在应用里修改。
- **同步与备份**：WebDAV（坚果云、Nextcloud、群晖等）、FTP / FTPS；记录级“最后写入者胜”合并、删除墓碑；也可以导出/导入 zip 备份。新增其他云存储只需实现一个 `RemoteStorage` 接口。

## 项目结构

| 模块 | 说明 |
| --- | --- |
| `core/model` | 纯 Kotlin 数据模型（衣物、标签、分类、人体、AI 与同步配置），可序列化、带同步字段 |
| `core/ai` | 三种对话接口与五种图像生成接口的客户端、端点解析、JSON 容错解析、提示词模板与渲染、服务商预设、远程 Embedding |
| `core/vector` | 离线哈希向量（中文字/双字、英文词/三元组、同义词与颜色族扩展）与内存余弦索引 |
| `core/domain` | 人体尺寸推荐、预置模特、图像指纹、查重流程、检索排序、标签词表、试穿类别推断 |
| `core/sync` | 远端存储抽象（WebDAV / FTP / 本地目录）、快照格式与合并 |
| `app` | Android 应用：Room、DataStore、WorkManager、Hilt、Jetpack Compose（Material 3）界面、试穿与模特形象生成任务 |

更多设计说明见 [docs/architecture.md](docs/architecture.md)。

## 构建

需要 JDK 21 与 Android SDK（compileSdk 37）。

```bash
./gradlew :app:assembleDebug          # 调试 APK：app/build/outputs/apk/debug/
./gradlew :core:model:test :core:ai:test :core:vector:test :core:domain:test :core:sync:test
```

GitHub Actions（`.github/workflows/ci.yml`）会运行全部单元测试并构建调试 APK（可在运行记录的 Artifacts 中下载）。

版本号：`versionCode` 取 git 提交数（版本名 `0.2.<提交数>`），每次提交自动增加；调试包使用仓库内固定的 `app/debug.keystore` 签名，
因此任意一次 CI 构建的调试包都可以直接覆盖安装之前的版本。发布版请另行配置自己的签名。

## 使用提示

1. 设置 → AI 服务：选择预设或自定义服务，填写 API Key 后点“测试连接”。识图与查重需要支持图片输入的对话模型；
   AI 试穿需要再添加一个“图像生成服务”（如豆包 Seedream、通义千问图像），可以点“生成测试图片”验证。
2. 衣橱 → 右下角添加：拍照或多选相册图片；也可以从相册“分享”到本应用。
3. 搜索 → 以图查重：先查重再决定是否新建，识别结果会直接带入新建页面。
4. 试穿：先在“管理模特”里选用预置模特或上传自己的照片生成三视图形象；回到试穿页选择模特、按部位选衣物、勾选视角后点“生成试穿”。
   生成在后台进行（每张图通常 10～60 秒，按服务商价格计费），离开页面不会中断，结果保存在“试穿记录”。

## 许可

本项目以 GPL-3.0 发布；第三方组件见应用“关于”页面。
