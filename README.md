# 衣橱管家

一个本地优先的 Android 衣物管理应用：拍照或导入衣物照片，用多模态大模型自动打上多维标签，按标签/自然语言检索，
上传照片查重；用图像生成模型让模特“穿上”衣橱里的衣物，生成正面、侧面、背面三视图。数据保存在本机，可通过谷歌云盘、WebDAV、FTP 同步。

## 功能

- **衣物管理**：照片、类别、风格、备注、存放位置、品牌、尺码、价格、收藏；类别、风格、位置都可以自定义。
  类别可以多选（例如一件衣服既是“上衣”又是“衬衫”），AI 识图也会选出所有适用的类别。
- **AI 识图打标**：支持 OpenAI Chat Completions、OpenAI Responses、Anthropic Messages 三种接口格式，可自定义 Base URL、API Key、额外请求头与请求体。
  内置 OpenAI、Anthropic、DeepSeek、通义千问、智谱、豆包、Kimi、Gemini、硅基流动、OpenRouter、Ollama 等预设。
  提示词按模型家族（GPT / Claude / Gemini / DeepSeek / Qwen / GLM / 豆包 / Kimi / 开源模型）自动匹配模板，用户可以逐个修改。
  识图、查重比对、搜索理解三类任务可以分别指定服务商。批量导入时在后台按并发上限同时识别。
  每个服务可以设置最大并发数、失败重试次数、超时是否重试；识别失败的衣物可以一键重试。
- **检索**：本地向量索引（离线哈希向量，可选远程 Embedding）与关键词混合排序；支持按标签筛选和自然语言描述。
- **以图查重**：先识别标签 → 向量召回候选 → 结合图像指纹（dHash、颜色直方图）排序 → 把候选与新照片成对交给多模态模型判断是否同一件，命中即停止。
- **AI 试穿（三视图）**：以模特的正面/侧面/背面全身照为底图，把选中的衣物照片作为参考图交给多图编辑模型，
  先生成正面，再参考正面结果生成侧面与背面，保证三张图中衣物细节一致；结果保存为试穿记录，可全屏查看、分享、存入相册。
  - 模特：预置 6 种身材与外貌，由 AI 文生图生成三视图形象；也可上传自己的照片，由 AI 预处理为干净的标准站姿全身像（或直接使用），再生成侧面与背面。
    身高、体重、三围可按国标号型 GB/T 1335 一键推荐，并写入生成提示词。
  - 图像服务：火山方舟 Seedream、阿里云百炼（通义千问图像 / 万相）、Gemini 原生接口（Nano Banana）、OpenAI Images（gpt-image）、
    以及在 Chat Completions 中输出图片的平台（OpenRouter 等）。参考图超过模型上限时自动把衣物拼成一张图。
  - 动作（可选）：不选时保持模特形象图的站姿；可以选 11 个内置动作（叉腰、插兜、行走、双臂交叉、挥手、坐姿等，带骨骼预览），
    也可以用任意照片生成自己的动作模板（ML Kit 在本机离线识别人体关键点，转成 OpenPose 风格骨骼）。骨骼图作为参考图发给图像模型，
    正面按骨骼摆姿势，侧面、背面跟随正面结果的动作；参考图数量受限的模型只发送动作的文字说明。
  - 试穿、生成模特、照片预处理、生成侧/背面四类任务都有按模型家族区分的提示词模板，可以在应用里修改。
- **同步与备份**：谷歌云盘（登录 Google 账号授权，数据放在云盘中应用专属的隐藏文件夹）、WebDAV（坚果云、Nextcloud、群晖等）、FTP / FTPS；
  记录级“最后写入者胜”合并、删除墓碑；也可以导出/导入 zip 备份。新增其他云存储只需实现一个 `RemoteStorage` 接口。
  - 同步范围：衣物、照片、分类、模特、试穿记录，以及 AI 服务配置、提示词模板和应用设置（外观、识别与查重、向量化、默认服务等）。
    **API Key 只保存在本机，不会上传**（服务配置中的密钥与 Authorization、X-Api-Key 等鉴权请求头会被去掉），新设备上填写一次即可。
  - 无感同步：开启“自动同步”后，数据或设置有改动时约半分钟后在后台同步，打开应用时获取其他设备的更改，另外每 6 小时在 Wi-Fi 下同步一次。

## 项目结构

| 模块 | 说明 |
| --- | --- |
| `core/model` | 纯 Kotlin 数据模型（衣物、标签、分类、人体、AI 与同步配置），可序列化、带同步字段 |
| `core/ai` | 三种对话接口与五种图像生成接口的客户端、端点解析、JSON 容错解析、提示词模板与渲染、服务商预设、远程 Embedding |
| `core/vector` | 离线哈希向量（中文字/双字、英文词/三元组、同义词与颜色族扩展）与内存余弦索引 |
| `core/domain` | 人体尺寸推荐、预置模特、图像指纹、查重流程、检索排序、标签词表、试穿类别推断 |
| `core/sync` | 远端存储抽象（谷歌云盘 / WebDAV / FTP / 本地目录）、快照格式与合并 |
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
5. 云同步：设置 → 云同步与备份 → 选择“谷歌云盘”→ 登录 Google 账号，之后自动同步。其他设备登录同一账号即可拿到全部数据，
   只需在 AI 服务里重新填写 API Key。

## 谷歌云盘同步的一次性配置

Android 上调用 Google 授权需要在 Google Cloud 项目中登记应用的包名与签名证书（应用本身不需要内置任何密钥）：

1. 打开 [Google Cloud 控制台](https://console.cloud.google.com/)，新建或选择一个项目，在“API 和服务 → 库”中启用 **Google Drive API**。
2. “Google Auth Platform / OAuth 同意屏幕”：填写应用名称与联系邮箱，用户类型选“外部”；数据访问中添加范围
   `https://www.googleapis.com/auth/drive.appdata`（属于非敏感范围，不需要 Google 审核）。
   测试阶段需把自己的 Google 账号加入“测试用户”；建议发布为“正式版”，否则授权会定期失效。
3. “客户端 → 创建客户端 → Android”，填写包名与 SHA-1：
   - 调试包（CI 构建的 APK）：包名 `io.github.nix18.wardrobe.debug`，SHA-1 `94:B8:C6:1D:57:6C:0F:FA:37:C7:C9:B4:0E:97:D3:68:3D:F1:7C:90`
     （即仓库内 `app/debug.keystore`，可用 `keytool -list -v -keystore app/debug.keystore -storepass android` 查看）；
   - 发布版：包名 `io.github.nix18.wardrobe` 与你自己的发布签名的 SHA-1。

未配置时登录会提示“Google 登录尚未配置”，并显示当前安装包的包名与 SHA-1。设备需要有 Google Play 服务并能访问 Google；
没有的话可以改用 WebDAV（如坚果云）或 FTP。

## 许可

本项目以 GPL-3.0 发布；第三方组件见应用“关于”页面。
