<p align="center">
  <img src="docs/images/icon.png" width="84" alt="">
</p>

<h1 align="center">小衣柜</h1>

<p align="center"><a href="README.md">English</a> · 简体中文</p>

<p align="center">拍照收衣服，AI 补标签，一句话找出来，挑几件让模特穿给你看。</p>

<p align="center">
  <a href="https://nix18.github.io/wardrobe-website/zh/download/"><img src="https://img.shields.io/github/v/release/nix18/wardrobe-website?label=%E4%B8%8B%E8%BD%BD&color=B85D6F" alt="下载"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/license-GPL--3.0-6B5E53" alt="GPL-3.0">
</p>

<p align="center">
  <a href="https://nix18.github.io/wardrobe-website/zh/">网站</a> ·
  <a href="https://nix18.github.io/wardrobe-website/zh/changelog/">更新日志</a> ·
  <a href="docs/architecture.md">设计文档</a>
</p>

![衣柜、衣物详情、AI 试穿、搜索和「我的」](docs/images/banner.png)

应用默认跟随手机语言。打开应用内的 **我的 → 语言**，可以选择英文、简体中文、繁體中文、法语、葡萄牙语、西班牙语、德语或日语。选择 **跟随系统** 可恢复使用手机语言。其他语言回退到英文。

## 整理

拍照或从相册导入，多模态模型认出类别、颜色、季节、材质和风格，顺手写一句描述。一件衣服可以同时算“上衣”和“衬衫”；类别、风格、存放位置都能自己加。批量导入时在后台并发识别，失败的点一下重试。

## 查找

搜“秋冬通勤穿的外套”，这句话会被拆成季节、场合等条件，再用本机的向量索引排序；没网时照样能按标签和关键词搜。买新衣服前可以拍一张查重：先找出长得像的，再让模型一件件比对是不是同一件。

## 试穿

选模特、挑衣服，正面、侧面、背面一起出图。模特的几个视角是一次画出来的，同一个人、同一身打扮；每张试穿图只在模特形象基础上生成一次，避免反复编辑放大脸部和身体缺陷。

![衣物加模特，生成正面、侧面、背面](docs/images/tryon.png)

- **AI 灵感搭配**：在衣柜首页或试穿页输入场合与天气心愿，AI 从你的真实衣柜搭出 2～3 套有穿搭解说的灵感方案，支持自由勾选/取消任意单品或锁定必穿主角，挑好组合一键送入 AI 试穿
- 每个部位都能多选，一次最多 8 件，先选的穿在里面
- 6 个预置模特，也可以用自己的照片；身高三围可以按国标号型推荐
- 11 个内置动作，或从照片创建动作，试穿直接参考原图的手势与透视
- 可选背景：4 个内置影棚，或从照片提取空场景；背景与换装一次完成
- 模特带一张头肩特写，试穿时当长相参考，脸清楚、像本人
- 妆容、美颜、表情、画面风格可选，试穿时还能临时换个妆
- 生成在后台排队，离开页面不会中断

## 同步

谷歌云盘、WebDAV（坚果云、Nextcloud、群晖）、FTP/FTPS 都行。开了自动同步，改动约半分钟后上传，打开应用时拉取别的设备的改动；也能导出 zip。API Key 只留在本机，同步时会去掉，换手机后重填一次。

## 界面

![侧边栏、添加衣物、深色模式、壁纸取色](docs/images/more.png)

温润棉浆水彩纸底色、轻盈随风轻晃的衣卡与四款手作质感拼贴画册卡，豆沙玫瑰粉 `#B85D6F` 点亮选中、收藏与加号按钮；小衣柜猫咪「绒绒」在顶栏零遮挡悬浮气泡中主动问候与陪伴整理，支持「画廊 ↔ 拼贴画册」微风拂页切换、「AI 灵感搭配 & 3D 随心翻牌」穿搭搭配台（自由勾选灵感单品组合一键 AI 试穿）、丝带放大镜以图查重寻宝台与 30 秒图文 AI 点亮向导。夜间切换柔和梳妆台夜灯散景，支持壁纸动态取色与 Android 13 主题图标。

## 接哪些 AI

| 用来做什么 | 可以接 |
| --- | --- |
| 识图、查重、理解搜索 | OpenAI Chat Completions / Responses、Anthropic Messages 三种接口；内置 OpenAI、Claude、Gemini、DeepSeek、通义千问、智谱、豆包、Kimi、硅基流动、OpenRouter、Ollama |
| 生成模特、试穿 | 豆包 Seedream、通义千问图像、通义万相、Gemini（Nano Banana）、OpenAI gpt-image，以及在 Chat Completions 里出图的平台 |

每类任务可以用不同的服务，并发数、重试次数分别设。提示词按模型家族套模板，都能在应用里改。

## 隐私

- 没有自己的服务器。照片只在你用 AI 功能时发给你配的服务商。
- 首次打开要同意[隐私政策](app/src/main/res/raw-zh/privacy_policy.txt)；第一次把人物照片交给 AI 前会再问一次，可以在「关于」里撤回。
- AI 生成的图带「AI生成」角标；保存或分享时图上画同样的标识，并按 GB 45438-2025 在 XMP 里写入隐式标识。

## 开发

JDK 21，Android SDK（compileSdk 37）。

```bash
./gradlew :app:assemblePreview                   # 平时装这个
./gradlew :app:assembleDebug                     # 可调试，但滑动会明显卡
./gradlew :core:model:test :core:ai:test :core:vector:test :core:domain:test :core:sync:test
./gradlew :app:testDebugUnitTest -Pscreenshots   # 界面截图 → app/build/screens/
```

| 模块 | 放了什么 |
| --- | --- |
| `core/model` | 衣物、标签、分类、人体、AI 与同步配置 |
| `core/ai` | 对话与图像接口、提示词模板、服务商预设 |
| `core/vector` | 离线哈希向量和余弦索引 |
| `core/domain` | 尺码推荐、查重、检索排序、图片清理、模特设定图切分 |
| `core/sync` | 谷歌云盘 / WebDAV / FTP 存储与合并 |
| `app` | Compose 界面、Room、DataStore、WorkManager、Hilt |

除了 `app`，其余模块都是纯 Kotlin，测试直接跑在 JVM 上。算法和取舍写在 [docs/architecture.md](docs/architecture.md)。

CI 跑全部单元测试，产出调试包和流畅版。两者用仓库里的 `app/debug.keystore` 签名，包名相同，能互相覆盖。`versionCode` 是提交数，版本名平时是 `0.2.<提交数>`，发布时由标签决定。

### 发布

正式版包名 `io.github.nix18.wardrobe`，开 R8，用发布密钥签名，能和调试包装在同一台手机上。所有包都同时带 v1（JAR）和 v2 签名：只有 v2 时，部分手机的安装器会报“安装包内没有签名文件”，冒烟测试会检查这一点。

1. 在仓库 Secrets 里配 `RELEASE_KEYSTORE_BASE64` 和 `RELEASE_KEYSTORE_PASSWORD`；别名默认 `wardrobe`，可以用变量 `RELEASE_KEY_ALIAS` 改。**密钥另外备份**，丢了之后新版本没法覆盖安装。
2. PR CI 一次完成构建、测试与截图。需要提前验 R8 时手动触发 CI 并勾选 `release_check`。
3. 写好 `docs/releases/v1.2.3.md`，推标签 `v1.2.3`。`release.yml` 构建、校验签名、跑冒烟测试，然后建 Release，附 R8 映射文件。
4. 这个仓库是私有的，外人下不到这里的安装包。到 [wardrobe-website](https://github.com/nix18/wardrobe-website) 运行带 `--source-repo` 的 `npm run release`，提交并推送更新说明，网站自动检查、构建和部署。完整步骤见 [发布与验证](docs/releasing.md)。

在本机打正式包：设好 `RELEASE_STORE_FILE`、`RELEASE_STORE_PASSWORD`（可选 `RELEASE_KEY_ALIAS`、`RELEASE_KEY_PASSWORD`），运行 `./gradlew :app:assembleRelease -PappVersion=1.2.3`。没设的话会退回调试签名，只能自己测。

### 谷歌云盘

Google 授权要在 Cloud 项目里登记包名和签名证书，应用里不放任何密钥。

1. 在 [Google Cloud 控制台](https://console.cloud.google.com/)启用 Google Drive API。
2. OAuth 同意屏幕选“外部”，加范围 `https://www.googleapis.com/auth/drive.appdata`（非敏感范围，不用审核）。测试阶段把自己的账号加进测试用户；最好发布成正式版，不然授权会隔段时间失效。
3. 建 Android 客户端：
   - 调试包 `io.github.nix18.wardrobe.debug`，SHA-1 `94:B8:C6:1D:57:6C:0F:FA:37:C7:C9:B4:0E:97:D3:68:3D:F1:7C:90`
   - 正式版 `io.github.nix18.wardrobe`，SHA-1 用 `keytool -list -v -keystore <发布密钥库> -storetype PKCS12` 查

没配好时登录会提示“Google 登录尚未配置”，并显示当前的包名和 SHA-1。手机上没有 Google Play 服务的话，换 WebDAV 或 FTP。

## 许可

[GPL-3.0](LICENSE)。第三方组件见应用里的「关于 › 开源许可」。

按件识别、叠穿编辑与三视角坐标约定见 [单品与叠穿](docs/garment-parts.md)。
