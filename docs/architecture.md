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

- **Room 表**：`garments`、`garment_images`、`taxonomy`（类别/风格/位置）、`body_profiles`、`outfits`、`ai_providers`、`prompt_overrides`、`garment_vectors`、`pose_templates`、`background_templates`。
  Schema 导出到 `app/schemas/`，升级时编写 Migration。
- **同步字段**：所有可同步实体使用 UUID 主键，并带 `updatedAt` 与 `deletedAt`（软删除墓碑），不依赖设备自增 id，多设备合并不会冲突。
- **图片**：应用私有目录 `images/`（原图，最长边 2048）与 `thumbs/`（缩略图）；数据库只存相对路径，同步时直接作为远端 blob 名。
  导入时按 EXIF 方向校正，并计算 dHash 与颜色直方图指纹供查重使用。模特底图与 AI 试穿结果也保存在这里，随模特、搭配记录一起同步；
  记录被修改或删除时，不再引用的图片文件同时删除（其他设备在同步时清理）。
- **数据库迁移**：`Migrations.kt` 手写迁移，只做加列等向后兼容的变更（版本 2 为模特与搭配增加了三视图图片字段；
  版本 7 为模特增加头肩特写 `headImage` 与外观风格 `look`（JSON 文本，读取失败时用默认值））。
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
  或错误说明里带 timeout、deadline、超时）以及中转的 499（请求在出结果前被取消，CLIProxyAPI、nginx 等的写法）归为 `SERVER_TIMEOUT`，
  提示“调大本机超时无效”，并附上第几秒返回，与本机超时按同一设置决定是否重试。
  连不上服务器（20 秒建连超时、拒绝连接、找不到主机）时请求还没有发出，归为网络错误并注明“与超时设置无关”——
  建连超时也是 SocketTimeoutException，之前被误报成“本机等待时间已到”。
  调用日志记录每次请求使用的超时，以及每一次失败的完整原因（含重试前的失败）。
  鉴权、参数错误不重试。重试后仍失败的识图、试穿视角、模特视角可以在界面上一键重试。
- **提示词模板**：按模型家族（GPT、Claude、Gemini、DeepSeek、Qwen、GLM、豆包、Kimi、开源/本地、通用）提供默认模板，
  根据所选模型名与 Base URL 自动识别家族；用户在“提示词模板”中修改后保存为覆盖项（`prompt_overrides`），可随时恢复默认。
- **风格判断**：风格最主观、最容易张冠李戴（如把不对称、解构的前卫设计判成“复古”）。识图提示词附带风格说明
  （`StyleGuide`：用户的风格与常用风格词各一句定义，特别区分“复古”与“前卫”），要求先在 `tags.style` 里按可见的设计特征自由判断，
  再从用户的风格列表中挑出与之一致的项，没有合适的就留空；解析时去掉与 `tags.style` 矛盾的选择，并按同义词（如 先锋/解构 → 前卫）对应。
  模板变量（如类别列表、已有标签词表）在渲染时注入，让模型尽量复用已有标签。
- **任务路由**：识图打标、查重比对、搜索理解三类对话任务，以及 AI 试穿、生成模特、照片生成模特三类图像任务，
  都可以分别指定服务商（对话任务只能选对话服务，图像任务只能选图像生成服务）。v1.0.12 去掉了“生成侧/背面”“脸部修复”两个任务，
  数据库 7 版迁移时删除它们的自定义提示词（Room 读到不认识的枚举名会直接抛异常）。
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
- `SearchRanker` 把向量相似度与关键词命中、标签筛选混合排序；“搜索理解”仅在用户主动点击时调用一次 AI，解析为结构化条件。取消查询会传播 CancellationException，旧查询不回写新界面；向量失败可退回关键词。
- 向量更新使用修订号拦截过期请求，慢响应不能覆盖新标签或复活已删除衣物；持久化成功后更新内存，读写受同一把锁保护。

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
- 记录类型：分类、衣物、图片、模特、搭配、动作、背景模板，以及 AI 服务配置、提示词覆盖、应用设置。
  - 衣物类别可多选（数据库版本 5 增加 `categoryIds`，`categoryId` 保留为主类别）。同步记录同时写 `categoryIds` 与主类别 `categoryId`，
    未升级的设备仍能读到主类别；读取旧记录时把 `categoryId` 转为 `categoryIds`。
  - 模特记录总会写出 `look`（外观风格），头肩特写 `headImage` 与其他形象图一样作为 blob 同步。未升级的设备编辑模特后上传的记录没有这两个字段：
    正面形象没变时保留本机的特写与外观（`BodyProfile.fromLegacyDevice`），正面换了则特写不再是同一个人，随之清除。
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

### 生成次数与参考来源

| 阶段 | 输入与处理 | 人物生成代数 |
| --- | --- | --- |
| 模特形象 | 身材/外貌或本人照片 → 一张头肩特写、正面、侧面、背面设定图 → 本机切分 | 1 |
| 背景模板（可选） | 内置构图本机绘制；空场景直接保存；含人物照片只在创建时提取一次空背景 | 不处理试穿人物 |
| 试穿 | 模特底图 + 动作原图/骨骼 + 空场景 + 衣物 + 可选头肩特写，同一次生成完成换装和场景 | 2 |
| 保存/分享 | 本地解码、必要的去格纹与缩放、标识，无生成模型调用 | 不增加 |

所有视角从模特底图出发，不以前一张试穿结果为输入。没有额外换背景、修脸、贴脸、身体修复步骤。
背景提取只创建可复用模板，之后选用它不再提取。背景与具体决策见 [背景设计](backgrounds.md)。

### 三种输出模式

- **分别生成（默认）**：各视角独立请求、按服务并发配置执行，单独选择侧面或背面也可运行。
- **关联组图**：Seedream 4.0 / 4.5 / 5.0-lite 的 ARK 接口使用 `sequential_image_generation=auto`；输入图与输出图合计 ≤ 15。
  Seedream 5.0 Pro/Flash 不支持关联组图。返回数量不足时保留已完成结果并提示重试缺少视角。
- **一张图同时生成**：用户开启后，一次请求画等宽多列，按列切开。共享上下文有利于一致性，但单列像素少于独立生成；
  部分中转不遵守尺寸参数，不能把一次返回多个独立采样当成关联组图。

`ModelSheet` 对纯色模特设定图寻找空隙并统一人物比例；有场景的试穿拼图按明确的等宽约定切分，保留全部背景像素，
不再用灰底差异分割或延伸边缘，否则树木、建筑会被当成人物。有场景时检查画幅比例，明显不符则失败，不静默裁坏。

### 一致性约束

- 参考图顺序：模特底图、可选动作、可选空场景、衣物、可选头肩特写。`ImagePrompts` 与实际图片列表使用同一顺序。
- `ReferenceBudget` 统一计算名额：保留用户选择的动作与背景；衣物本地拼图；有剩余才附特写。关联组图不满足最低输入数时回退独立生成；
  独立生成仍放不下时给出明确提示，不丢弃选择。常见 3 图模型不能同时容纳模特、衣物、动作和背景。
- `stylingRule` 在各视角使用相同的穿衣层次、内搭与发型约束，下摆与外套开合遵循原图及逐件说明；用户补充要求优先。
- 场景相机、布局、地面、光源与色温固定，仅人物原地转身。人物顺应环境的大方向光线并柔和补光。
- 妆容与美颜只作用于皮肤、脸、头发；衣物原色与纹理、场景几何及颜色保持。选场景时不再注入浅灰背景或固定影棚光位。
- 照片动作附原照片与本地背面几何，保留关节身份；背面投影交换正面画面左右，不能再次镜像，胸前的手转身后仍在胸前并允许被遮挡。
  不为了展示手势把手移到背后。单张照片不可见的部位仍由模型补全，不能保证像素或三维精确一致。
- 旧自定义模板缺少 `{{scene}}`、`{{pose_rule}}`、`{{look}}` 等关键变量时追加规则；没有选择动作时不额外追加默认动作规则。

### 动作

内置 11 个动作使用带深度的 OpenPose BODY-18；照片检测使用随包部署的 ML Kit accurate CPU 单张模式。
新照片模板保存原图及镜像状态，试穿直接参考照片以保留手势与透视；旧模板只剩关节时保守描述可见位置，不能恢复手指细节。
`PoseDepth` 只用于旧模板的估算投影，ML Kit 的实验性 z 不能当成真实三维真值。新模板预览显示实际来源照片。

ML Kit `ComponentRegistrar` 依赖反射创建，R8 必须保留其无参构造函数；发布冒烟先通过 `check_registrars.py` 验证。
CPU 模式避开当前库 GPU 加速基准的 Java/native 不匹配。动作回归包含真实照片检测出的 33 点，原人物照片不提交到仓库。

### 衣物识别与叠穿

一次多模态请求返回标签、分类、主体摘要和 `parts`（每件衣物的类别、名称、可见细节、bbox）。同类别可以有多件，单品不是类别标签。
`TryOnResolver` 返回逐件清单；衣柜卡片标明多件穿搭，详情可查看清单，编辑可逐件改名、改部位、调整来源/取图范围、添加/移除/停用与排序。
`partsEdited` 保护用户校正，后台补标签不覆盖。`WornGarment.partId` 和 `Outfit.garmentSelection` 保留具体选件及叠穿顺序，旧历史兼容。

同源叠穿优先发送完整原图并标明单品范围，避免重叠裁剪误导模型；单选时裁剪。衣物清单、层次和可见结构在各视角保持一致，仍是每张人物一次试穿。
照片动作附本地背面几何：转身保留关节身份，只改变投影；不能把“人物转身”与“镜像动作”混为一谈。详见 [按件识别与三视角](garment-parts.md)。

### 任务、保存与图像质量

- `TryOnGenerator`、`ModelImageGenerator`、`BackgroundGenerator` 在应用级协程中运行，使用 `ImageTaskRunner` 的公平队列。
  队列内多视角可并行；离开页面不会取消。进程被系统结束后未完成请求需重试，已保存图片保留。
- 图片只做本地处理。AI 图片保存时去掉解码器周期格纹、抗锯齿缩放，JPEG 95；不在保存时模糊皮肤细节。
  再次作为人物参考时才轻度去颗粒，避免已有纹理在下一代放大。动作图不画脸部连线，减少线条转成脸部阴影。
- `GenerationKeeper/Service` 在队列非空时启动前台服务、通知及有限时长唤醒锁，清空后停止。
  ColorOS 等可能仍冻结进程，首次生图提示用户允许后台行为；应用不能自行改这项设置。
- `ActiveClock` 按实际运行时间计时，避免应用冻结后立刻把已完成请求误判超时。网络或服务商超时按原有错误类别明确提示。
- 第一张试穿图完成即创建记录，之后写入同一记录；已选动作或背景丢失时明确报错。
- `ImageReferenceDao` 集中列举衣物、模特、试穿、动作来源、背景来源与空背景文件，启动清理只删除无引用且超过一小时的文件。
  新增图片类型必须同时更新此清单和同步 blob 引用，防止原图被误删。

### 后台任务页

「我的」页右上角的“后台任务”按钮（角标为任务数；衣柜页的识别提示、试穿页的进度卡片也有入口）进入，分“打标签”“生图”两个二级标签页，
按进行中、排队中、失败分组，
可以取消单个任务、清空排队、重试或移除失败的任务；成功的任务不保留记录。

- 打标签：任务就是衣物上的 `aiStatus`（PENDING 排队 / RUNNING 识别中 / FAILED 失败），`AnalyzeWorker` 按添加顺序领取。
  `AnalysisTracker` 让每件衣物在独立的子协程中识别，取消一件只中断这一件，衣物保持“未识别”；后台识别遇到需要停止整批的错误
  （鉴权、配置、限流等）后剩余衣物仍在排队，任务页提示并可以重新开始。
- 生图：`TryOnGenerator.jobs`、`ModelImageGenerator.jobs` 与 `BackgroundGenerator.jobs` 中只保留排队中、进行中与失败的任务，全部成功的任务结束后移出。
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
  每个 PR 的同一个 CI 构建中运行截图检查，图片上传为 Artifacts，不再重复启动独立构建。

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
| 调整试穿/模特提示词 | `core/ai/.../prompt/ImagePrompts.kt`；光线、妆容、表情在 `LookPrompts.kt`（用户修改的版本存数据库，不受影响） |
| 调整各接口请求的图片尺寸 | `core/ai/.../image/ImageSizes.kt` |
| 新增试穿位置 | `core/model/.../TryOn.kt` 的 `GarmentType` / `TryOnSlot`，以及 `TryOnUiState.SLOTS` |
| 新增预置模特 | `core/domain/.../ModelPresets.kt` |
| 新增背景模板 | `BackgroundPresets` / `BackgroundRenderer`；图片生命周期见 `ImageReferenceDao` |

## 验证与发布

见 [发布与验证](releasing.md)。当前数据库为 12；旧版本逐级迁移，不删除用户数据。

修订1统一分类、单品检索和历史选件快照见 [单品与叠穿](garment-parts.md#修订1统一分类与单品检索)。
