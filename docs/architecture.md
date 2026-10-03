# 架构与设计说明

## 分层

```
app（Android：Compose 界面、Room、DataStore、WorkManager、Hilt、试穿 WebView）
 ├─ core:domain   业务规则（查重流程、检索排序、人体尺寸推荐、试穿参数推断）
 ├─ core:ai       大模型接入（三种接口格式、提示词模板、JSON 容错）
 ├─ core:vector   本地向量（离线哈希向量 + 余弦索引）
 ├─ core:sync     同步（远端存储抽象、快照与合并）
 └─ core:model    数据模型（可序列化、带同步字段）
tryon-web（three.js 试穿场景，打包为 app 的 assets）
```

`core:*` 都是纯 Kotlin/JVM 模块，不依赖 Android，可以在电脑上直接跑单元测试；平台相关的实现（数据库、文件、网络安全配置、后台任务）集中在 `app`。

## 数据与存储

- **Room 表**：`garments`、`garment_images`、`taxonomy`（类别/风格/位置）、`body_profiles`、`outfits`、`ai_providers`、`prompt_overrides`、`garment_vectors`。
  Schema 导出到 `app/schemas/`，升级时编写 Migration。
- **同步字段**：所有可同步实体使用 UUID 主键，并带 `updatedAt` 与 `deletedAt`（软删除墓碑），不依赖设备自增 id，多设备合并不会冲突。
- **图片**：应用私有目录 `images/`（原图，最长边 2048）与 `thumbs/`（缩略图）；数据库只存相对路径，同步时直接作为远端 blob 名。
  导入时按 EXIF 方向校正，并计算 dHash 与颜色直方图指纹供查重使用。
- **密钥**：API Key 与同步密码用 Android Keystore 中的 AES-GCM 密钥加密后再落盘（EncryptedSharedPreferences 已停止维护，未采用）。
- **设置**：DataStore（主题、默认服务商、各任务使用的服务商、查重阈值、Embedding、同步配置等）。

## AI 接入（core:ai）

- `AiClient` 用同一套请求模型适配三种接口：OpenAI Chat Completions、OpenAI Responses、Anthropic Messages；
  `EndpointResolver` 根据 Base URL 自动补全路径（也允许填写完整端点）。
- 鉴权头可自动或手动选择（Bearer / x-api-key / Azure api-key / 无）；支持额外请求头和额外请求体（深度合并，值为 null 表示删除字段），
  方便适配各家私有参数（如关闭思考、指定区域）。
- 优先请求 JSON 输出，服务端不支持时自动降级；`JsonExtractor` 从代码块、前后多余文字中容错提取 JSON；失败按指数退避重试。
- **提示词模板**：按模型家族（GPT、Claude、Gemini、DeepSeek、Qwen、GLM、豆包、Kimi、开源/本地、通用）提供默认模板，
  根据所选模型名与 Base URL 自动识别家族；用户在“提示词模板”中修改后保存为覆盖项（`prompt_overrides`），可随时恢复默认。
  模板变量（如类别列表、已有标签词表）在渲染时注入，让模型尽量复用已有标签。
- **任务路由**：识图打标、查重比对、搜索理解三类任务可以分别指定服务商（例如识图用视觉模型，搜索理解用便宜的文本模型）。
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

- `RemoteStorage` 接口只包含列目录、读写文件、删除、创建目录等基本操作；已实现 WebDAV（OkHttp，支持 ETag 条件写入）与 FTP/FTPS（Apache Commons Net），
  另有本地目录实现用于测试。新增其他云存储只需实现该接口并在 `RemoteStorageFactory` 中注册。
- 远端布局：`snapshot.json`（全部记录的快照）+ `blobs/`（图片）。
- 合并：按记录 id 做“最后写入者胜”（比较 `updatedAt`），删除以墓碑形式参与合并，墓碑保留 90 天后清理；图片按需上传/下载。
- 触发：手动同步，或由 WorkManager 周期执行（仅在联网时）。zip 备份使用同一快照格式，可以在设备间迁移。

## 3D 试穿

### 方案选择

调研了现成方案后的结论：没有可以直接拿来、把单张商品照片变成 3D 衣服并贴合到人体上的成熟开源方案；
生成式 2D 试穿（OutfitAnyone、可灵等）效果写实，但需要联网付费和全身照，且不是 3D；SMPL 系人体模型和多数开源试穿模型不允许商用。
因此采用 **MakeHuman 人体（CC0）+ 随体型变形的模板化衣物 + 照片贴图**，完全离线、免费、可商用。

### 数据流

```
TryOnViewModel（人体模型 + 各槽位衣物）
  → TryOnSceneJson（body 尺寸、garments 版型参数与照片 URL）
  → WebView: window.WardrobeTryOn.setState(json)
      → BodyFactory.create：拟合（缓存）→ 缩放落地 → 放低手臂
      → buildOutfit：按层次生成衣物（内衣 → 下装/鞋 → 上装/连衣裙 → 外套 → 帽子）
  ← AndroidTryOn.onRendered / onError / onSnapshot
```

- 网页与衣物照片都通过 `WebViewAssetLoader` 以 `https://appassets.androidplatform.net/` 同源加载，canvas 读取照片像素不会被跨域限制。
- 版型参数（类型、袖长、松紧、长度）优先取用户在衣物编辑页的设置，其次取类别默认版型，最后取 AI 标签（`TryOnResolver`）。
- 人体拟合约 0.1～0.2 秒、生成整套衣物约 0.1 秒；同一人体尺寸的拟合结果会缓存。
- 详细实现见 [tryon-web/README.md](../tryon-web/README.md)。

## 扩展指南

| 需求 | 改动位置 |
| --- | --- |
| 新增 AI 服务商预设 | `core/ai/.../ProviderPresets.kt` |
| 新增/调整默认提示词 | `core/ai/.../prompt/DefaultPrompts.kt`（用户修改的版本存数据库，不受影响） |
| 新增模型家族识别规则 | `core/model/.../AiConfig.kt` 中 `ModelFamily` 的规则 |
| 新增同步后端 | 实现 `core/sync` 的 `RemoteStorage`，在 `SyncBackendType` 与 `RemoteStorageFactory` 中注册，补充设置界面 |
| 新增衣物版型 | `core/model/.../TryOn.kt` 的 `GarmentType`，以及 `tryon-web/src/garments/` 中对应的构建函数 |
| 更新人体数据 | 重新运行 `tryon-web/tools/bake_body.py` 并 `npm run build` |
