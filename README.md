# 小衣柜

一个本地优先的 Android 衣物管理应用：拍照或导入衣物照片，用多模态大模型自动打上多维标签，按标签/自然语言检索，
上传照片查重；用图像生成模型让模特“穿上”衣柜里的衣物，生成正面、侧面、背面三视图。数据保存在本机，可通过谷歌云盘、WebDAV、FTP 同步。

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
  - 支持叠穿：上装、外套、下装等每一类都可以多选（一次最多 8 件），先选的穿在里层、后选的套在外面，
    提示词里按“第 1 层（最内）→ 第 n 层”标明层次；连衣裙也可以和上装、下装搭配叠穿。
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

## 界面设计

小衣柜自己的设计语言：浅灰画布上的白色圆角卡片，界面尽量克制，让衣物照片成为主角；
品牌主色陶土棕 #B85A35（深色模式为 #FFB59A）只用于选中状态、已收藏、主要按钮和底栏中间的添加按钮。

- 底栏为「衣柜 · 搜索 · ＋ · 试穿 · 我的」，图标加文字，选中为主色；中间的圆形按钮从任意页面添加衣物；
- 衣柜首页：左上角菜单打开侧边抽屉（批量导入、后台任务、类别 / 风格 / 存放位置、模特、AI 服务、云同步、以图查重），
  顶栏右侧是「只看收藏」和搜索，下面是类别胶囊与筛选按钮；衣物以双列瀑布流卡片展示，图片按原比例占位；
- 衣物详情：图片轮播、名称、描述与标签，品牌、尺码等信息，底部操作栏放收藏、编辑与「试穿这件」；
- 「我的」：衣橱概览（同步状态、衣物 / 收藏 / 试穿 / 模特数量、最近添加）、常用入口四宫格和设置分组；
  点数量分别进入衣柜（全部 / 只看收藏）、试穿记录与模特管理，点最近添加的衣物进入详情；
- 支持深色模式，也可以在设置中改用系统壁纸取色（整套界面一起变色）；
- 图标为自绘的线性图标，包括衣架、人台、衣柜和各类衣物等主题图标；
- 应用图标是陶土色底上的白色落地试衣镜与两颗闪光（代表 AI 试穿），矢量绘制，支持 Android 13 主题图标。

## 隐私与 AI 生成内容标识

- 首次打开时需同意隐私政策（`app/src/main/res/raw/privacy_policy.txt`，运营者与联系方式写在政策开头）；
  第一次把人物照片交给 AI（生成模特、试穿）前会单独征求同意；「关于」页可查看政策或撤回同意。
- AI 生成的图片（试穿图、生成的模特形象）在应用内显示「AI生成」标识；保存到相册或分享时，图片右下角画上「AI生成」字样
  （字高不低于图片短边的 5%），并在 JPEG 的 XMP 中写入 GB 45438-2025 的隐式标识（`TC260:AIGC`）。
- 「关于 › 开源许可」列出第三方组件及其许可，附 Apache License 2.0 全文。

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
./gradlew :app:assemblePreview        # 流畅版 APK（不可调试，日常使用）：app/build/outputs/apk/preview/
./gradlew :core:model:test :core:ai:test :core:vector:test :core:domain:test :core:sync:test
./gradlew :app:testDebugUnitTest -Pscreenshots   # 主要界面截图：app/build/screens/
```

GitHub Actions（`.github/workflows/ci.yml`）会运行全部单元测试并构建两个 APK（在运行记录的 Artifacts 中下载）：
`wardrobe-preview-apk` 为流畅版，日常安装用这个；`wardrobe-debug-apk` 为可调试的调试包，用于排查问题。
两者包名与签名相同，可以互相覆盖安装、数据保留。可调试的包不会使用 Compose 自带的基线配置文件，滑动与页面切换会明显更卡。

版本号：`versionCode` 取 git 提交数，每次提交自动增加；版本名平时为 `0.2.<提交数>`，发布时由标签指定（`-PappVersion=1.0.0`）。
调试包使用仓库内固定的 `app/debug.keystore` 签名，因此任意一次 CI 构建的调试包都可以直接覆盖安装之前的版本。

### 发布正式版

正式版（包名 `io.github.nix18.wardrobe`）开启 R8 压缩与混淆，用自己的发布密钥签名，与调试包、流畅版可以同时安装。

1. 一次性配置：在仓库 Settings → Secrets and variables → Actions 添加 `RELEASE_KEYSTORE_BASE64`（PKCS12 发布密钥库文件的 base64）
   与 `RELEASE_KEYSTORE_PASSWORD`（密码）；密钥别名默认 `wardrobe`，可用仓库变量 `RELEASE_KEY_ALIAS` 修改。
   **发布密钥务必另外妥善备份**：丢失后新版本无法覆盖安装旧版本。
2. 发布前可推送一个提交说明含 `[release-check]` 的提交：CI 会用调试签名构建发布版，在模拟器上跑冒烟测试（`.github/scripts/smoke_test.sh`）。
3. 写好发布说明 `docs/releases/v1.2.3.md`，推送标签 `v1.2.3`（或在 Actions → Release → Run workflow 对 main 手动运行并填写 `v1.2.3`，
   由工作流创建标签）：`.github/workflows/release.yml` 会构建、校验签名、在模拟器上冒烟测试，
   通过后创建 GitHub Release，附上 APK 与 R8 映射文件（`mapping.txt`，用来还原崩溃堆栈）。

本地构建发布版：设置环境变量 `RELEASE_STORE_FILE`、`RELEASE_STORE_PASSWORD`（可选 `RELEASE_KEY_ALIAS`、`RELEASE_KEY_PASSWORD`）后运行
`./gradlew :app:assembleRelease -PappVersion=1.2.3`；没有设置时退回调试签名，只能用于测试。

## 使用提示

1. 设置 → AI 服务：选择预设或自定义服务，填写 API Key 后点“测试连接”。识图与查重需要支持图片输入的对话模型；
   AI 试穿需要再添加一个“图像生成服务”（如豆包 Seedream、通义千问图像），可以点“生成测试图片”验证。
2. 底栏中间的「+」：拍照、从相册选择同一件衣物的多张照片，或批量导入（每张一件）；也可以从相册“分享”到本应用。
3. 搜索 → 以图查重：先查重再决定是否新建，识别结果会直接带入新建页面。
4. 试穿：先在“管理模特”里选用预置模特或上传自己的照片生成三视图形象；回到试穿页选择模特、按部位选衣物、勾选视角后点“生成试穿”。
   生成在后台进行（每张图通常 10～60 秒，按服务商价格计费），离开页面不会中断，结果保存在“试穿记录”。
   可以连续提交多个试穿，生图任务排队依次执行。
5. 后台任务：「我的」页右上角的“后台任务”按钮（角标为任务数），分“打标签”“生图”两个标签页查看排队情况，可以取消任务、重试失败的任务。
   成功的任务不保留记录。
6. 云同步：设置 → 云同步与备份 → 选择“谷歌云盘”→ 登录 Google 账号，之后自动同步。其他设备登录同一账号即可拿到全部数据，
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
   - 正式版：包名 `io.github.nix18.wardrobe` 与发布密钥的 SHA-1（`keytool -list -v -keystore 发布密钥库 -storetype PKCS12`）。

未配置时登录会提示“Google 登录尚未配置”，并显示当前安装包的包名与 SHA-1。设备需要有 Google Play 服务并能访问 Google；
没有的话可以改用 WebDAV（如坚果云）或 FTP。

## 许可

本项目以 GPL-3.0 发布；第三方组件见应用“关于”页面。
