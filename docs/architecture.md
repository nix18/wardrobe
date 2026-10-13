# 架构与设计说明

## 分层

```
app（Android：Compose 界面、Room、DataStore、WorkManager、Hilt、试穿与模特形象生成任务）
 ├─ core:domain   业务规则（查重流程、检索排序、人体尺寸推荐、预置模特、试穿类别推断）
 ├─ core:ai       大模型接入（三种对话接口、五种图像生成接口、提示词模板、JSON 容错）
 ├─ core:vector   本地向量（离线哈希向量 + 余弦索引）
 ├─ core:sync     同步（远端存储抽象、快照与合并）
 └─ core:model    数据模型（可序列化、带同步字段）
```

`core:*` 都是纯 Kotlin/JVM 模块，不依赖 Android，可以在电脑上直接跑单元测试；平台相关的实现（数据库、文件、网络安全配置、后台任务）集中在 `app`。

## 数据与存储

- **Room 表**：`garments`、`garment_images`、`taxonomy`（类别/风格/位置）、`body_profiles`、`outfits`、`ai_providers`、`prompt_overrides`、`garment_vectors`。
  Schema 导出到 `app/schemas/`，升级时编写 Migration。
- **同步字段**：所有可同步实体使用 UUID 主键，并带 `updatedAt` 与 `deletedAt`（软删除墓碑），不依赖设备自增 id，多设备合并不会冲突。
- **图片**：应用私有目录 `images/`（原图，最长边 2048）与 `thumbs/`（缩略图）；数据库只存相对路径，同步时直接作为远端 blob 名。
  导入时按 EXIF 方向校正，并计算 dHash 与颜色直方图指纹供查重使用。模特底图与 AI 试穿结果也保存在这里，随模特、搭配记录一起同步；
  记录被修改或删除时，不再引用的图片文件同时删除（其他设备在同步时清理）。
- **数据库迁移**：`Migrations.kt` 手写迁移，只做加列等向后兼容的变更（版本 2 为模特与搭配增加了三视图图片字段）。
- **密钥**：API Key 与同步密码用 Android Keystore 中的 AES-GCM 密钥加密后再落盘（EncryptedSharedPreferences 已停止维护，未采用），
  只保存在本机，不参与同步与备份。
- **设置**：DataStore（主题、默认服务商、各任务使用的服务商、查重阈值、Embedding、同步配置等），除同步配置外都参与同步。

## AI 接入（core:ai）

- `AiClient` 用同一套请求模型适配三种接口：OpenAI Chat Completions、OpenAI Responses、Anthropic Messages；
  `EndpointResolver` 根据 Base URL 自动补全路径（也允许填写完整端点）。
- 鉴权头可自动或手动选择（Bearer / x-api-key / Azure api-key / 无）；支持额外请求头和额外请求体（深度合并，值为 null 表示删除字段），
  方便适配各家私有参数（如关闭思考、指定区域）。
- 优先请求 JSON 输出，服务端不支持时自动降级；`JsonExtractor` 从代码块、前后多余文字中容错提取 JSON。
- **并发与重试**（每个服务单独设置，`RequestPolicy.kt`）：同一服务的所有请求共用一个信号量，上限为“最大并发数”（默认 2），
  批量识别、试穿的多个视角按此并行；限流（429）、5xx、网络错误按“失败重试次数”重试（默认对话 2 次、图像 1 次），
  等待 1、2、4… 秒并加随机抖动，服务端给出 Retry-After 时以其为准；超时是否重试可选（图像服务默认不重试，避免重复计费）。
  等待响应头与读取响应体时的超时都算超时（不少服务和网关先返回响应头、生成完才写响应体），统一由 `fetchText` 转换为 `AiException`。
  “超时（秒）”是本机等待响应的上限（读超时，生图至少 180 秒）；服务商或中转网关自己的超时（408 / 504 / 524，
  或错误说明里带 timeout、deadline、超时）归为 `SERVER_TIMEOUT`，提示“调大本机超时无效”，并附上第几秒返回，与本机超时按同一设置决定是否重试。
  调用日志记录每次请求使用的超时与失败原因。
  鉴权、参数错误不重试。重试后仍失败的识图、试穿视角、模特视角可以在界面上一键重试。
- **提示词模板**：按模型家族（GPT、Claude、Gemini、DeepSeek、Qwen、GLM、豆包、Kimi、开源/本地、通用）提供默认模板，
  根据所选模型名与 Base URL 自动识别家族；用户在“提示词模板”中修改后保存为覆盖项（`prompt_overrides`），可随时恢复默认。
- **风格判断**：风格最主观、最容易张冠李戴（如把不对称、解构的前卫设计判成“复古”）。识图提示词附带风格说明
  （`StyleGuide`：用户的风格与常用风格词各一句定义，特别区分“复古”与“前卫”），要求先在 `tags.style` 里按可见的设计特征自由判断，
  再从用户的风格列表中挑出与之一致的项，没有合适的就留空；解析时去掉与 `tags.style` 矛盾的选择，并按同义词（如 先锋/解构 → 前卫）对应。
  模板变量（如类别列表、已有标签词表）在渲染时注入，让模型尽量复用已有标签。
- **任务路由**：识图打标、查重比对、搜索理解三类对话任务，以及 AI 试穿、生成模特、照片预处理、生成侧/背面四类图像任务，
  都可以分别指定服务商（对话任务只能选对话服务，图像任务只能选图像生成服务）。
- **图像生成**（`core:ai/image`）：`ImageGenClient` 用同一个请求模型（提示词 + 按顺序编号的参考图 + 画面比例）适配五种接口，
  结果统一下载/解码为字节：

  | 接口格式 | 请求 | 典型服务 |
  | --- | --- | --- |
  | Seedream | `POST /images/generations`，`image` 为 data URI（单张字符串、多张数组），`response_format=b64_json` | 火山方舟 Seedream 4.x |
  | OpenAI Images | 有参考图 `POST /images/edits`（multipart，多张用 `image[]`），否则 `/images/generations` | gpt-image 系列 |
  | Gemini | `POST /v1beta/models/{model}:generateContent`，图片为 `inlineData`，`responseModalities=[TEXT, IMAGE]` | gemini-*-image |
  | 百炼 | `POST /api/v1/services/aigc/multimodal-generation/generation`，`messages` 中 `{image}` + `{text}` | qwen-image 系列、万相 |
  | Chat 输出图片 | `/chat/completions` + `modalities=[image, text]`，从 `message.images`、内容片段或 Markdown 中取图 | OpenRouter 等 |
- 调用记录保存在内存日志（设置 → AI 调用日志），便于排查。

## 标签与检索（core:vector + core:domain）

- 每件衣物的标签、名称、备注拼成 `TagDocument`，由 `HashingEmbedder` 生成 1024 维向量：中文按单字与双字、英文按词与字符三元组，
  加上同义词与颜色族扩展，经 MurmurHash3 映射并 L2 归一化。完全离线、零依赖，几百到几千件衣物时精确计算余弦相似度足够快。
- 向量持久化在 `garment_vectors`，按文档指纹增量重建；可在设置中切换为远程 Embedding 接口（同样走 AI 服务配置）。
- `SearchRanker` 把向量相似度与关键词命中、标签筛选混合排序；“搜索理解”任务可把自然语言描述解析为结构化条件。

## 以图查重

`DuplicateFinder` 的流程（逐步上报进度，可随时取消）：

1. 用多模态模型识别新照片的标签；
2. 用标签向量召回候选（Top-K + 最低相似度）；
3. 结合图像指纹（dHash、颜色直方图）对候选重新排序；
4. 把新照片与候选逐对交给多模态模型判断“是否同一件衣物”，遇到高置信度的“相同”即停止，降低调用次数与费用。

识别结果可以直接带入“新建衣物”页面，避免重复识别。

## 同步（core:sync）

- `RemoteStorage` 接口只包含列目录、读写文件、删除、创建目录等基本操作；已实现 WebDAV（OkHttp，支持 ETag 条件写入）、FTP/FTPS（Apache Commons Net）
  与谷歌云盘，另有本地目录实现用于测试。新增其他云存储只需实现该接口并在 `RemoteStorageFactory` 中注册。
- 谷歌云盘（`GoogleDriveStorage`）：Drive REST v3，只申请 `drive.appdata` 权限，数据放在应用专属的隐藏文件夹 appDataFolder
  （用户在云盘中看不到，也不会读取用户的其他文件）。云盘按文件 id 寻址，这里把相对路径作为文件名（如 `wardrobe/blobs/x.jpg`），
  用文件的 `version` 做乐观锁，超过 4MB 的文件用可续传上传；令牌过期（401）时刷新一次重试。
  授权在应用层（`GoogleDriveAuth`）用 Google Identity Services 的 Authorization API：首次登录弹出系统的账号选择与授权界面，
  之后按已登录的账号静默获取访问令牌，后台同步同样可用；授权被撤销时提示用户重新登录。
- 远端布局：`snapshot.json`（全部记录的快照）+ `blobs/`（图片）。
- 记录类型：分类、衣物、图片、模特、搭配，以及 AI 服务配置、提示词覆盖、应用设置。
  - 衣物类别可多选（数据库版本 5 增加 `categoryIds`，`categoryId` 保留为主类别）。同步记录同时写 `categoryIds` 与主类别 `categoryId`，
    未升级的设备仍能读到主类别；读取旧记录时把 `categoryId` 转为 `categoryIds`。
  - AI 服务配置上传前清空 API Key、去掉鉴权类请求头（名称含 authorization / api-key / token / secret 等），写入本地时保留本机的密钥与这些请求头；
    删除改为墓碑（数据库版本 4 为 `ai_providers`、`prompt_overrides` 增加 `deletedAt`）。
  - 设置每项一条记录（id 为偏好键名），时间戳是用户最后一次修改该项的时间；从未修改过的设置不导出，因此新设备的默认值不会覆盖其他设备的选择。
    自动选择（如第一个服务自动设为默认）不算修改。同步方式与账号、设备 id 等与设备相关的设置不同步。
- 合并：按记录 id 做“最后写入者胜”（比较 `updatedAt`），删除以墓碑形式参与合并，墓碑保留 90 天后清理；图片按需上传/下载。
- 触发：手动同步；WorkManager 周期同步（6 小时，Wi-Fi）；开启自动同步后还有“无感同步”（`AutoSyncTrigger`）：
  - 本地数据指纹（参与同步的各表的行数与 `updatedAt`/`deletedAt` 之和 + 各设置项的修改时间，由 Room 查询 Flow 实时计算）
    与上次同步成功时保存的指纹不同 → 30 秒后在后台同步（WorkManager 唯一任务，期间的修改合并为一次）；
  - 同步写入的数据计入同步后的指纹，不会再次触发；同步期间又有修改时，任务结束前再同步一轮；
  - 应用回到前台且距上次同步超过 10 分钟 → 同步一次，获取其他设备的更改。
- zip 备份使用同一快照格式（同样不含 API Key），可以在设备间迁移。

## AI 试穿

### 动作指导（可选）

- 骨骼格式：OpenPose BODY-18 关键点与标准配色（`core/model/Pose.kt`），坐标归一化到竖版 3:4 画布。这是 ControlNet、
  Qwen-Image-Edit（原生支持关键点图）以及 Nano Banana 等多图编辑模型做姿势迁移时最常用的条件图。
- 内置动作（`core/domain/PosePresets.kt`）：按约 170cm 的人体比例由关节角度推算，鼻尖约在 14% 高度、脚踝约在 93%。
- 从照片生成：ML Kit 姿态检测（精确模式，模型随应用打包、离线运行，不依赖 Google Play 服务）输出 33 个 BlazePose 关键点，
  `PoseFitter` 映射为 OpenPose 18 点（颈部取两肩中点），丢弃低可信度的点，再等比例缩放、居中到画布
  （颈部与内置动作对齐，按躯干长度定比例，半身照不会被放大）。模板存 `pose_templates` 表（数据库版本 6）并参与同步。
- 侧面/背面骨骼：每个关节带深度（相对两髋中点，负值朝向镜头；内置动作手工给定，照片模板取 ML Kit 的 3D 坐标），
  `PoseViews` 绕竖直轴旋转后正交投影：侧面与模特侧面形象一致，向右转 90 度、面朝画面左侧，隐藏右眼右耳；背面左右镜像，隐藏五官只留耳朵。
- 生成：`PoseRenderer` 把骨骼画成 768×1024 黑底 PNG（不画脸部连线，鼻、眼、耳只画小圆点）。正面：模特底图 + 正面骨骼（图2）+ 衣物，提示词用 `{{pose_rule}}` 要求按骨骼摆姿势、
  不要画出骨骼线条。侧面/背面：**以正面结果为图1**（人物、衣物、动作都以它为准）只转换视角，并附带推算出的该视角骨骼——
  若仍以模特的侧面/背面站姿底图为图1，编辑模型会尽量保持图1的构图，动作就会退回站姿。没有正面结果（只生成侧面/背面）时
  在该视角底图上按该视角骨骼摆姿势；骨骼没有深度时退回正面骨骼。参考图上限不足 3 张时只发送文字说明。
- 左右：骨骼数据统一为“人物的右侧在正面画面的左侧”。图像模型容易把动作做反，原因多是文字与骨骼矛盾（“右手”被理解成观看者的右边）
  或侧面两条手臂重叠、背面左右翻转说不清。对策：内置动作的说明写明“画面左侧那只手（人物的右手）”；正面要求按骨骼在画面中的位置摆放、
  不要镜像；侧面骨骼把远离镜头一侧（人物右侧）的肢体画得更暗更细；背面说明左右在画面中与正面相反；照片模板可以“左右翻转”（镜子自拍）。
  未选择动作时 `{{pose_rule}}` 为“姿势与图1保持一致，只更换衣物”，与之前的行为相同；用户自定义的旧模板没有该变量时，动作要求追加在末尾。

### 方案选择

用户希望不依赖 3D 模型、直接得到逼真的试穿照片。调研后的结论：

- 专用试衣模型（阿里云 OutfitAnyone / aitryon、可灵 Kolors 试衣、FASHN 等）效果好，但只输出单张正面图，
  需要公网图片地址或专属接口，且不能控制视角；
- 2025 年以来的多图参考编辑模型（Seedream 4.x、Gemini 2.5/3 Image、Qwen-Image-Edit、gpt-image）可以同时参考
  “模特图 + 若干衣物图”生成换装结果，并能按提示词控制视角，各家都以虚拟试穿作为典型用例，接口也较统一。

因此采用**通用多图编辑模型 + 模特底图**的方案：用户自选服务（国内可用 Seedream、通义千问图像），无需服务端。

### 流程

```
模特（BodyProfile）：身材数据 + 外貌描述 + 正/侧/背三张底图
  预置模特 → [生成模特] 文生图得到正面 → [生成侧/背面] 以正面为参考生成侧面、背面
  用户照片 → [照片预处理] 处理成标准站姿、基础衣着、纯色背景的正面全身照（也可直接使用）→ 同上生成侧面、背面

试穿（TryOnGenerator）：
  正面：图1=模特正面底图，图2…=衣物照片（按 AI 识别的 bbox 裁剪）→ 正面试穿图
  侧面 / 背面（并行）：图1=对应视角底图（缺失时用正面并要求转身），衣物照片，最后一张=正面试穿结果（保持细节一致）
  → 保存为搭配（Outfit）的三视图，第一张图生成后即入库，失败的视角单独提示
```

光线：四个图像任务（生成模特、照片预处理、生成侧/背面、试穿）共用同一段光线要求，放在“要求”列表之前（Seedream 等模型更看重靠前的内容）：
柔和均匀的漫射光（明亮阴天的自然光，或大面积柔光箱从正前方略高处照射并补光），整张脸受光均匀、明亮干净、明暗过渡平缓。
脸部只做正面描述：图像模型不擅长理解否定，“眼窝、鼻翼、下巴下方不要有阴影”反而会在脸的中下部画出斜向的网格状阴影，
“真实的皮肤质感”也会让模型在脸上加细碎纹理，所以只写“皮肤干净细腻”。不写“摄影棚”（容易被理解成反差强烈的硬光）。
试穿时无论模特底图光线如何，都要求按这段光线呈现。

减少多轮编辑的伪影：模特形象是 AI 生成的，试穿再编辑一次，侧/背面又参考正面结果，图像在模型之间来回多轮。
多轮参考编辑会把上一轮留下的细微伪影逐轮放大（FreqEdit，arXiv 2512.01755：多轮后高频信息崩坏；Banana100，arXiv 2604.03400：
噪声逐轮累积；Mi-Ripple，arXiv 2609.11317：网格、蜂窝状格纹，用只改亮度的陷波去除格纹、再用清理过的参考图重新生成）。
因此 AI 生成的图片在保存时、以及再次发给模型前都经过 `ReferenceCleaner`（core/domain，纯 Kotlin，有单元测试）：
1. 去周期格纹：相位锁定地测量 2px（VAE 末级上采样，见 ComfyUI-DeGrid）、8px（VAE 下采样倍数、JPEG 分块）、16px（DiT patch）周期的格纹，
   全图形状取各块逐相位的中位数、各块只调整强弱，只处理显著、全图一致且幅度很小的格纹（衣物条纹、强边缘不会被误伤），只改亮度；
2. Lanczos-3 抗锯齿缩放：原来的双线性缩小没有低通，会把 2px 棋盘格混叠成约 3px 的斜向格纹（测试中峰峰值 6 的棋盘格缩到 0.75 倍，
   双线性残留 0.73，Lanczos 0.05，先去格纹再缩放为 0）；
3. 自引导滤波轻度去颗粒（只在保存时做一次）。
另外 AI 生成的图片以 JPEG 95 保存，人物参考图（模特底图、正面结果、用户照片）以 JPEG 95 发送（衣物参考图仍为 85）；
发给模型的动作骨骼图不画颈—鼻—眼—耳的连线（粗斜线横穿脸部会被画成脸上的斜向阴影），脸部关节只画小圆点。

- 参考图数量按模型上限保守取值（通义千问图像编辑、万相、Gemini 2.5 Flash Image 为 3 张，Seedream 与 gpt-image 为 10 张），
  超出时把多出来的衣物拼成一张网格图，提示词中按“从左到右、从上到下”逐件说明。
- 生成任务运行在应用级协程中（`ModelImageGenerator`、`TryOnGenerator`），离开页面不会中断已经付费的请求；超时时间至少 180 秒，
  并发与失败重试按图像服务的设置执行（见“AI 接入”）；失败的视角可以一键重试，结果写入同一条试穿记录。
- 生图队列（`ImageTaskRunner`）：试穿与模特形象任务共用一个公平互斥锁，按提交顺序依次执行，可以随时提交新任务、取消排队中的任务。
  队列只在内存中，应用进程被系统结束后排队的任务需要重新提交（已生成的图片已入库，不受影响）。

### 后台任务页

「我的」页右上角的“后台任务”按钮（角标为任务数；衣柜页的识别提示、试穿页的进度卡片也有入口）进入，分“打标签”“生图”两个二级标签页，
按进行中、排队中、失败分组，
可以取消单个任务、清空排队、重试或移除失败的任务；成功的任务不保留记录。

- 打标签：任务就是衣物上的 `aiStatus`（PENDING 排队 / RUNNING 识别中 / FAILED 失败），`AnalyzeWorker` 按添加顺序领取。
  `AnalysisTracker` 让每件衣物在独立的子协程中识别，取消一件只中断这一件，衣物保持“未识别”；后台识别遇到需要停止整批的错误
  （鉴权、配置、限流等）后剩余衣物仍在排队，任务页提示并可以重新开始。
- 生图：`TryOnGenerator.jobs` 与 `ModelImageGenerator.jobs` 中只保留排队中、进行中与失败的任务，全部成功的任务结束后移出。
- 提示词：图像任务没有 system 角色，模板只用 user 段；GPT / Gemini / 开源模型用英文，国产模型用中文，参考图按“图1、图2…”编号说明用途。

## 界面与主题

- 动态取色（设置里开启，Android 12+）时，`ExtraColors` 也从壁纸配色推导（品牌色 = 主色，卡片 / 画布 / 底栏按同样的层次取自
  surfaceContainer 系列），整套界面一起变色；关闭时为固定的陶土色配色（主色 #B85A35，深色模式为同色相的浅色 #FFB59A，
  按钮文字为深色）；中性色带一点主色的暖色调。应用标志与启动图标是落地试衣镜加两颗闪光（`ic_logo` / `ic_launcher_foreground`）。
- 设计令牌集中在 `ui/theme`：`Color.kt` 为浅色 / 深色配色（Material 3 配色 + `ExtraColors` 品牌色、图片标签底色、卡片色等），
  `Theme.kt` 为字号与圆角（菜单 8dp、输入框与缩略图 12dp、提示条 16dp、分组卡片与对话框 20dp、底部弹层 28dp，瀑布流卡片 12dp）。
  页面不写死颜色，全部取自 `MaterialTheme.colorScheme` 与 `MaterialTheme.extraColors`；删除等危险操作与数字角标用错误色。
- 画布（`background`）为浅灰，卡片、弹层为白色；`surfaceVariant` 是白色表面上的浅灰填充（输入框、标签、图片占位）。
  信息流、试穿、「我的」等分区页面用浅灰画布 + 白色卡片，详情页整页白色。
- 基础组件在 `ui/components/Brand.kt`：胶囊标签页 `TextTabs`（选中项为浅主色底）、类别筛选条 `CategoryTabs`、标签 `TagPill`、
  分区卡片、胶囊搜索框；瀑布流卡片在 `GarmentCard.kt`，封面比例来自图片宽高（限制在 3:4 到 4:3 之间），加载前即按比例占位，不会跳动。
- 底栏（图标 + 文字，中间圆形添加按钮）、添加衣物弹层与左侧抽屉在 `WardrobeAppRoot.kt` / `AppDrawer.kt`；
  批量导入由应用级的 `BatchImporter` 执行，离开页面也不会中断。底栏“我的”与抽屉“后台任务”上的角标来自 `MainViewModel.taskCount`。
- 图标全部是本项目绘制的线性图标（24 网格、描边 1.7、圆头圆角），包括衣架、人台、衣柜等主题图标和
  每种试穿版型的类别图标（`categoryIcon()`：先看类别的试穿版型，再按名称关键字猜）。
- 页面切换：底栏四个页面之间直接切换、不做动画；进入二级页面从右侧整页推入（下层页面左移 1/4 并略变暗），返回时反向，
  侧滑返回手势用同样的推出动画（覆盖导航库默认的缩小淡出，`predictivePopExitTransition`），点返回与侧滑表现一致（`AppNavHost` 的转场）。
  底栏放在各顶级页面内部（`TopLevelPage`），二级页面推入时直接盖住底栏，避免底栏突然消失导致内容区高度跳变、两页在动画中重新排版。
- 二级页面统一为浅灰画布 + 白色圆角分组卡片，顶栏与画布同色（深色模式为卡片色）：
  `components/Form.kt` 的 `FormCard` 里，`AppTextField` / `SelectField` / `SegmentedChoice` 自动改为“灰色标签 + 内容”的行样式，
  另有 `FormValueRow`（值 + 箭头）、`FormSwitchRow`、`FormBlock`（自由内容）；列表页用 `Modifier.cardGroupItem` 把各项拼成一张卡片，
  主操作放在底部的整行胶囊按钮（`BottomActionBar`），不用悬浮按钮。
- 弹窗（`components/Dialogs.kt`）：确认类用 `AppDialog`（标题居中、细线分隔的“取消 | 确定”，危险操作为错误色）；选择类与“更多”菜单用底部的
  `ActionSheet`（选项居中、选中项为主色、底部隔开的“取消”）；表单类弹层用 `AppBottomSheet`（标题居中、右上角关闭）。
- “我的”页：衣橱概览卡片（标志、同步状态、数量统计、最近添加）+ 常用入口四宫格 + 设置分组。
- 界面截图：`app/src/test/.../ui/screenshots/ScreenshotTest.kt` 用 Robolectric 以示例数据渲染衣柜（浅色 / 深色）、详情、搜索、试穿、「我的」，
  运行 `./gradlew :app:testDebugUnitTest -Pscreenshots` 输出到 `app/build/screens`。为此衣柜、搜索、试穿页把界面拆成
  “状态 + 操作”的无状态部分（`WardrobeContent`、`TagSearchBody`、`TryOnContent`），ViewModel 只在外层页面里接线。
  CI 中提交说明含 `[screenshots]` 时运行截图任务，图片上传为 Artifacts。

## 隐私与 AI 生成内容标识

- 隐私政策正文在 `res/raw/privacy_policy.txt`（`PrivacyPolicyContent` 按 `#` / `##` / `-` 简单排版），版本号为 `PrivacyPolicy.VERSION`；
  内容有实质变化时加一，用户下次打开时重新同意。同意状态（`privacyAcceptedVersion`）与人物照片的单独同意（`portraitConsent`）
  保存在 DataStore，属于设备相关设置，不参与同步。首次打开由 `WardrobeAppRoot` 弹出 `PrivacyConsentDialog`，不同意则退出；
  `rememberPortraitConsent()` 包装模特生成、换照片、试穿生成等操作，第一次使用前弹出说明。「关于」页可查看政策、撤回同意（撤回后退出应用）。
- AI 生成内容标识（《人工智能生成合成内容标识办法》、GB 45438-2025）：
  - 生成的图片由 `ImageStore.saveGenerated` 保存，文件名以 `ai_` 开头（`isAiGeneratedImage`），用户上传的照片不带前缀；
  - 隐式标识：`core/domain` 的 `AigcLabel` 在 JPEG 的 APP1 段写入 XMP，`TC260:AIGC`（命名空间 `http://www.tc260.org.cn/ns/AIGC/1.0/`）
    的值为七个字段的 JSON（`Label` 为 "1"，生成方为应用包名，内容编号为图片 id），原图与缩略图都写入；
  - 显式标识：`AiLabelledImage` 按图片宽高比把图片放进容器，`AiGeneratedMark` 贴在图片本身的右下角（不是容器的角），
    缩放、拖动时随图片一起变换；样式为流体玻璃胶囊（`io.github.kyant0:backdrop`：背景模糊、饱和度增强，Android 13 起有边缘折射与高光），
    按右下角平均亮度选浅色或深色玻璃，Android 12 以下改用更不透明的底。保存到相册或分享时，`ImageStore.labelledCopy`
    按同样版式把“AI生成”画进导出的副本（缩放取得磨砂底），并带上隐式标识。版式比例集中在 `AiMarkSpec`：
    字号为图片短边的 6%（汉字字面高度约 5.3%，不低于短边的 5%），边距 2.5%。试穿结果一律视为 AI 生成。
- 开源许可：「关于 › 开源许可」（`LicensesScreen`）列出第三方组件、版权方与许可（含 Apache Commons Net 的 NOTICE），附 Apache License 2.0 全文
  （`res/raw/license_apache_2_0.txt`）；Google Play 服务与 ML Kit 依据 Google 的服务条款使用。

## 扩展指南

| 需求 | 改动位置 |
| --- | --- |
| 新增 AI 服务商预设 | `core/ai/.../ProviderPresets.kt` |
| 新增/调整默认提示词 | `core/ai/.../prompt/DefaultPrompts.kt`（用户修改的版本存数据库，不受影响） |
| 新增模型家族识别规则 | `core/model/.../AiConfig.kt` 中 `ModelFamily` 的规则 |
| 新增同步后端 | 实现 `core/sync` 的 `RemoteStorage`，在 `SyncBackendType` 与 `RemoteStorageFactory` 中注册，补充设置界面 |
| 新增图像生成接口 | `ApiFormat` 增加格式，`core/ai/.../image/ImageFormatAdapters.kt` 实现适配器，`EndpointResolver.imageEndpoint` 补充地址规则 |
| 调整试穿/模特提示词 | `core/ai/.../prompt/ImagePrompts.kt`（用户修改的版本存数据库，不受影响） |
| 新增试穿位置 | `core/model/.../TryOn.kt` 的 `GarmentType` / `TryOnSlot`，以及 `TryOnUiState.SLOTS` |
| 新增预置模特 | `core/domain/.../ModelPresets.kt` |
