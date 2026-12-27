package io.github.nix18.wardrobe.data.sync

import androidx.room.withTransaction
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import android.util.Log
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentImage
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.BackgroundTemplate
import io.github.nix18.wardrobe.data.db.BackgroundDao
import io.github.nix18.wardrobe.core.model.PoseTemplate
import io.github.nix18.wardrobe.core.model.SyncEntity
import io.github.nix18.wardrobe.core.model.TaxonomyItem
import io.github.nix18.wardrobe.core.sync.SyncLocalSource
import io.github.nix18.wardrobe.core.sync.SyncRecord
import io.github.nix18.wardrobe.data.AppJson
import io.github.nix18.wardrobe.data.db.AiProviderDao
import io.github.nix18.wardrobe.data.db.AiProviderEntity
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.db.BodyProfileDao
import io.github.nix18.wardrobe.data.db.GarmentDao
import io.github.nix18.wardrobe.data.db.OutfitDao
import io.github.nix18.wardrobe.data.db.PoseTemplateDao
import io.github.nix18.wardrobe.data.db.PromptOverrideDao
import io.github.nix18.wardrobe.data.db.PromptOverrideEntity
import io.github.nix18.wardrobe.data.db.TaxonomyDao
import io.github.nix18.wardrobe.data.db.toDomain
import io.github.nix18.wardrobe.data.db.toEntity
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.settings.SyncedSetting
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 把数据库实体与同步记录互相转换。参与同步的数据：分类、衣物、图片、模特（含三视图底图）、搭配（含试穿图）、
 * 动作模板、AI 服务配置、提示词模板与应用设置。
 *
 * API Key 不参与同步：上传的服务配置中密钥为空，鉴权类的自定义请求头（Authorization、X-Api-Key 等）也会去掉；
 * 写入本地时保留本机已填写的密钥与这些请求头，新设备上需要重新填写密钥。
 * 图片原图作为 blob 传输（名称为 `<图片id>.jpg`），缩略图在本地重新生成。
 */
@Singleton
class RoomSyncSource @Inject constructor(
    private val db: AppDatabase,
    private val garmentDao: GarmentDao,
    private val taxonomyDao: TaxonomyDao,
    private val bodyDao: BodyProfileDao,
    private val outfitDao: OutfitDao,
    private val imageStore: ImageStore,
    private val taxonomy: TaxonomyRepository,
    private val providerDao: AiProviderDao,
    private val promptDao: PromptOverrideDao,
    private val poseDao: PoseTemplateDao,
    private val backgroundDao: BackgroundDao,
    private val settings: SettingsRepository,
    private val fingerprint: LocalChangeFingerprint,
) : SyncLocalSource {

    /**
     * 最近一次导出或写入后本地数据的指纹（导出前、写入后计算）。
     * 同步成功后保存下来，之后指纹变化才说明有新的本地改动；同步写入的数据不会再次触发同步。
     */
    @Volatile
    var mergedFingerprint: String? = null
        private set

    override suspend fun exportRecords(): List<SyncRecord> = buildList {
        mergedFingerprint = fingerprint.current()
        taxonomyDao.getAllIncludingDeleted().forEach { add(record(TYPE_TAXONOMY, it.toDomain(), TaxonomyItem.serializer())) }
        garmentDao.getAllIncludingDeleted().forEach { add(record(TYPE_GARMENT, it.toDomain(), GarmentSyncSerializer)) }
        garmentDao.getAllImagesIncludingDeleted().forEach { add(record(TYPE_IMAGE, it.toDomain(), GarmentImage.serializer())) }
        bodyDao.getAllIncludingDeleted().forEach { add(record(TYPE_BODY, it.toDomain(), BodyProfile.serializer())) }
        outfitDao.getAllIncludingDeleted().forEach { add(record(TYPE_OUTFIT, it.toDomain(), Outfit.serializer())) }
        providerDao.getAllIncludingDeleted().forEach { e ->
            add(SyncRecord(TYPE_PROVIDER, e.id, e.updatedAt, e.deletedAt, AppJson.encodeToJsonElement(AiProviderConfig.serializer(), e.toSynced())))
        }
        promptDao.getAllIncludingDeleted().forEach { e ->
            val payload = PromptPayload(e.family, e.task, e.system, e.user)
            add(SyncRecord(TYPE_PROMPT, "${e.family.name}:${e.task.name}", e.updatedAt, e.deletedAt, AppJson.encodeToJsonElement(PromptPayload.serializer(), payload)))
        }
        poseDao.getAllIncludingDeleted().mapNotNull { it.toDomain() }.forEach { add(record(TYPE_POSE, it, PoseTemplate.serializer())) }
        backgroundDao.getAllIncludingDeleted().forEach { add(record(TYPE_BACKGROUND, it.toDomain(), BackgroundTemplate.serializer())) }
        settings.exportSyncedSettings().forEach { setting ->
            add(SyncRecord(TYPE_SETTING, setting.key, setting.updatedAt, null, buildJsonObject { put("value", setting.value) }))
        }
    }

    override suspend fun applyRecords(records: List<SyncRecord>) {
        val byType = records.groupBy { it.type }
        val taxonomyItems = byType[TYPE_TAXONOMY].decodeAll(TaxonomyItem.serializer())
        val images = byType[TYPE_IMAGE].decodeAll(GarmentImage.serializer())
        // 新版本总会写出 look；没有这个键的是旧版本上传的记录
        val legacyBodies = byType[TYPE_BODY].orEmpty().filter { (it.payload as? JsonObject)?.containsKey("look") == false }.mapTo(HashSet()) { it.id }
        val bodies = byType[TYPE_BODY].decodeAll(BodyProfile.serializer()).map { incoming ->
            if (incoming.id in legacyBodies) incoming.fromLegacyDevice(bodyDao.get(incoming.id)?.toDomain()) else incoming
        }
        val legacyOutfits = byType[TYPE_OUTFIT].orEmpty().filter { (it.payload as? JsonObject)?.containsKey("backgroundId") == false }.mapTo(HashSet()) { it.id }
        val legacySelections = byType[TYPE_OUTFIT].orEmpty().filter { (it.payload as? JsonObject)?.containsKey("garmentSelection") == false }.mapTo(HashSet()) { it.id }
        val outfits = byType[TYPE_OUTFIT].decodeAll(Outfit.serializer()).map { incoming ->
            val local = if (incoming.id in legacyOutfits || incoming.id in legacySelections) outfitDao.get(incoming.id)?.toDomain() else null
            val oldSelections = (byType[TYPE_OUTFIT].orEmpty().firstOrNull { it.id == incoming.id }?.payload as? JsonObject)?.get("garmentSelection") as? JsonArray
            val needsSnapshots = oldSelections?.any { (it as? JsonObject)?.containsKey("snapshot") == false } == true
            val savedSelection = if (needsSnapshots) outfitDao.get(incoming.id)?.garmentSelection.orEmpty().associateBy { it.key } else emptyMap()
            incoming.copy(
                backgroundId = if (incoming.id in legacyOutfits) local?.backgroundId else incoming.backgroundId,
                garmentSelection = if (incoming.id in legacySelections && local?.garmentIds == incoming.garmentIds && local.garmentParts == incoming.garmentParts)
                    local.garmentSelection else incoming.garmentSelection.map { selection ->
                        val saved = savedSelection[selection.key]
                        if (selection.snapshot == null && saved?.snapshot != null) selection.copy(snapshot = saved.snapshot, sourceFile = saved.sourceFile) else selection
                    },
            )
        }
        val backgrounds = byType[TYPE_BACKGROUND].decodeAll(BackgroundTemplate.serializer())
        val legacyPoses = byType[TYPE_POSE].orEmpty()
            .filter { (it.payload as? JsonObject)?.containsKey("sourceImage") == false }.mapTo(HashSet()) { it.id }
        val poses = byType[TYPE_POSE].decodeAll(PoseTemplate.serializer()).map { incoming ->
            if (incoming.id in legacyPoses) incoming.fromLegacyDevice(poseDao.get(incoming.id)?.toDomain()) else incoming
        }
        val rawGarments = byType[TYPE_GARMENT].orEmpty().associate { it.id to (it.payload as? JsonObject) }
        val garments = byType[TYPE_GARMENT].decodeAll(GarmentSyncSerializer).map { incoming ->
            val rawParts = ((rawGarments[incoming.id]?.get("tryOn") as? JsonObject)?.get("detected") as? JsonArray).orEmpty()
            val oldParts = rawParts.mapNotNull { it as? JsonObject }.filter { "categoryId" !in it }.mapNotNull { it["id"]?.jsonPrimitive?.contentOrNull }.toSet()
            if (oldParts.isEmpty()) incoming else {
                val local = garmentDao.get(incoming.id)?.toDomain()?.tryOn?.identifiedParts.orEmpty().associateBy { it.id }
                incoming.copy(tryOn = incoming.tryOn.copy(detected = incoming.tryOn.identifiedParts.map { part ->
                    val saved = local[part.id]
                    if (part.id in oldParts && saved != null && part.type == saved.type)
                        part.copy(categoryId = saved.categoryId, tags = saved.tags, wearing = saved.wearing) else part
                }))
            }
        }

        // 模特、搭配被其他设备修改或删除后，本地不再引用的图片文件
        val staleFiles = bodies.flatMap { incoming ->
            val local = bodyDao.get(incoming.id)?.toDomain() ?: return@flatMap emptyList()
            local.imageFiles - if (incoming.deletedAt == null) incoming.imageFiles.toSet() else emptySet()
        } + outfits.flatMap { incoming ->
            val local = outfitDao.get(incoming.id)?.toDomain() ?: return@flatMap emptyList()
            local.imageFiles - if (incoming.deletedAt == null) incoming.imageFiles.toSet() else emptySet()
        }

        val stalePoseFiles = poses.mapNotNull { incoming ->
            val local = poseDao.get(incoming.id)?.sourceImage
            local?.takeIf { incoming.deletedAt != null || incoming.sourceImage != it }
        }
        val staleBackgroundFiles = backgrounds.flatMap { incoming ->
            val local = backgroundDao.get(incoming.id)?.toDomain() ?: return@flatMap emptyList()
            local.imageFiles - if (incoming.deletedAt == null) incoming.imageFiles.toSet() else emptySet()
        }
        db.withTransaction {
            if (backgrounds.isNotEmpty()) backgroundDao.upsertAll(backgrounds.map { it.toEntity() })
            if (poses.isNotEmpty()) poseDao.upsertAll(poses.map { it.toEntity() })
            if (taxonomyItems.isNotEmpty()) taxonomyDao.upsertAll(taxonomyItems.map { it.toEntity() })
            if (bodies.isNotEmpty()) bodyDao.upsertAll(bodies.map { it.toEntity() })
            if (outfits.isNotEmpty()) outfitDao.upsertAll(outfits.map { it.toEntity() })
            if (images.isNotEmpty()) garmentDao.upsertImages(images.map { it.toEntity() })
        }
        if (garments.isNotEmpty()) {
            // 检索文本依赖分类名称，需在分类写入之后计算
            val snapshot = taxonomy.current()
            db.withTransaction {
                garmentDao.upsertAll(
                    garments.map { g -> io.github.nix18.wardrobe.core.domain.GarmentClassification.normalize(g.copy(images = emptyList()), snapshot.catalog).let { it.toEntity(GarmentRepository.searchTextOf(it, snapshot)) } },
                )
            }
        }
        // 其他设备删除的图片，本地文件也一并清理
        imageStore.delete(images.filter { it.deletedAt != null }.flatMap { listOf(it.fileName, it.thumbName) })
        imageStore.deleteWithThumbs(staleFiles)

        imageStore.deleteWithThumbs(stalePoseFiles + staleBackgroundFiles)
        applyProviders(byType[TYPE_PROVIDER].orEmpty())
        applyPrompts(byType[TYPE_PROMPT].orEmpty())
        settings.applySyncedSettings(
            byType[TYPE_SETTING].orEmpty().mapNotNull { r -> (r.payload as? JsonObject)?.get("value")?.let { SyncedSetting(r.id, r.updatedAt, it) } },
        )
        mergedFingerprint = fingerprint.current()
    }

    /** 写入其他设备的服务配置：保留本机的密钥与鉴权请求头 */
    private suspend fun applyProviders(records: List<SyncRecord>) {
        val entities = records.mapNotNull { r ->
            val incoming = runCatching { StrictJson.decodeFromJsonElement(AiProviderConfig.serializer(), r.payload) }.getOrNull()
                ?: return@mapNotNull null
            val local = providerDao.getIncludingDeleted(r.id)
            val deleted = r.deletedAt != null
            val localSecrets = if (deleted) emptyMap<String, String>() else local?.extraHeaders.orEmpty().filterKeys { isSecretHeader(it) }
            AiProviderEntity(
                id = r.id,
                name = incoming.name,
                apiFormat = incoming.apiFormat,
                baseUrl = incoming.baseUrl,
                apiKeyEncrypted = if (deleted) "" else local?.apiKeyEncrypted.orEmpty(),
                model = incoming.model,
                family = incoming.family,
                temperature = incoming.temperature,
                maxTokens = incoming.maxTokens,
                jsonMode = incoming.jsonMode,
                supportsVision = incoming.supportsVision,
                authStyle = incoming.authStyle,
                extraHeaders = incoming.extraHeaders.filterKeys { !isSecretHeader(it) } + localSecrets,
                extraBody = incoming.extraBody,
                timeoutSeconds = incoming.timeoutSeconds,
                imageMaxSide = incoming.imageMaxSide,
                maxConcurrency = incoming.maxConcurrency,
                maxRetries = incoming.maxRetries,
                retryOnTimeout = incoming.retryOnTimeout,
                sortOrder = incoming.sortOrder,
                createdAt = incoming.createdAt,
                updatedAt = r.updatedAt,
                deletedAt = r.deletedAt,
            )
        }
        if (entities.isNotEmpty()) providerDao.upsertAll(entities)
    }

    private suspend fun applyPrompts(records: List<SyncRecord>) {
        val entities = records.mapNotNull { r ->
            val p = runCatching { StrictJson.decodeFromJsonElement(PromptPayload.serializer(), r.payload) }.getOrNull()
                ?: return@mapNotNull null
            PromptOverrideEntity(p.family, p.task, p.system, p.user, r.updatedAt, r.deletedAt)
        }
        if (entities.isNotEmpty()) promptDao.upsertAll(entities)
    }

    /** 上传的服务配置：不含密钥与鉴权类请求头 */
    private fun AiProviderEntity.toSynced() = AiProviderConfig(
        id = id,
        name = name,
        apiFormat = apiFormat,
        baseUrl = baseUrl,
        apiKey = "",
        model = model,
        family = family,
        temperature = temperature,
        maxTokens = maxTokens,
        jsonMode = jsonMode,
        supportsVision = supportsVision,
        authStyle = authStyle,
        extraHeaders = extraHeaders.filterKeys { !isSecretHeader(it) },
        extraBody = extraBody,
        timeoutSeconds = timeoutSeconds,
        imageMaxSide = imageMaxSide,
        maxConcurrency = maxConcurrency,
        maxRetries = maxRetries,
        retryOnTimeout = retryOnTimeout,
        sortOrder = sortOrder,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    /**
     * 衣物记录的同步格式：除了 categoryIds 还写入 categoryId（主类别），未升级的设备仍能读到主类别；
     * 读取旧版本写入的记录（只有 categoryId）时转换为 categoryIds。
     */
    private object GarmentSyncSerializer : JsonTransformingSerializer<Garment>(Garment.serializer()) {
        override fun transformSerialize(element: JsonElement): JsonElement {
            val obj = element as? JsonObject ?: return element
            val primary = (obj["categoryIds"] as? JsonArray)?.firstOrNull() ?: return obj
            return JsonObject(obj + (LEGACY_CATEGORY to primary))
        }

        override fun transformDeserialize(element: JsonElement): JsonElement {
            val obj = element as? JsonObject ?: return element
            if (obj["categoryIds"] is JsonArray) return JsonObject(obj - LEGACY_CATEGORY)
            val legacy = (obj[LEGACY_CATEGORY] as? JsonPrimitive)?.takeIf { it.isString }
            return JsonObject(obj - LEGACY_CATEGORY + ("categoryIds" to JsonArray(listOfNotNull(legacy))))
        }

        private const val LEGACY_CATEGORY = "categoryId"
    }

    @Serializable
    private data class PromptPayload(val family: ModelFamily, val task: AiTask, val system: String, val user: String)

    override suspend fun localBlobNames(): Set<String> =
        imageStore.listOriginals().map { it.substringAfterLast('/') }.toSet()

    override fun referencedBlobNames(records: List<SyncRecord>): Set<String> = records
        .filter { it.deletedAt == null }
        .flatMap { record ->
            val fields = when (record.type) {
                TYPE_IMAGE -> listOf("fileName")
                TYPE_BODY -> listOf("sourceImage", "frontImage", "sideImage", "backImage", "headImage")
                TYPE_OUTFIT -> listOf("frontImage", "sideImage", "backImage")
                TYPE_POSE -> listOf("sourceImage")
                TYPE_BACKGROUND -> listOf("image", "sourceImage")
                else -> emptyList()
            }
            val payload = record.payload as? JsonObject ?: return@flatMap emptyList()
            fields.mapNotNull { payload[it]?.jsonPrimitive?.contentOrNull } +
                if (record.type == TYPE_OUTFIT) (payload["garmentSelection"] as? JsonArray).orEmpty()
                    .mapNotNull { (it as? JsonObject)?.get("sourceFile")?.jsonPrimitive?.contentOrNull } else emptyList()
        }
        .map { it.substringAfterLast('/') }
        .toSet()

    override suspend fun readBlob(name: String): ByteArray? = imageStore.readBytes(blobPath(name))

    override suspend fun writeBlob(name: String, bytes: ByteArray) = imageStore.writeBytes(blobPath(name), bytes)

    /** 缩略图巡检结果：新补齐的缩略图数量与本地缺失的原图路径列表 */
    data class ThumbnailAudit(val generated: Int, val missingOriginals: List<String>)

    /** 同步、恢复或启动巡检时检查原图文件是否存在（File.isFile）并补齐缩略图 */
    suspend fun ensureThumbnails(): ThumbnailAudit {
        val pairs = LinkedHashMap<String, String>()
        garmentDao.getAllImagesIncludingDeleted()
            .filter { it.deletedAt == null }
            .forEach { pairs.putIfAbsent(it.fileName, it.thumbName) }
        val generated = bodyDao.getAllIncludingDeleted().filter { it.deletedAt == null }.flatMap { it.toDomain().imageFiles } +
            outfitDao.getAllIncludingDeleted().filter { it.deletedAt == null }.flatMap { it.toDomain().let { o -> o.imageFiles + o.garmentSelection.mapNotNull { w -> w.sourceFile } } }
        val posePhotos = poseDao.getAllIncludingDeleted().filter { it.deletedAt == null }.mapNotNull { it.sourceImage }
        val backgroundPhotos = backgroundDao.getAllIncludingDeleted().filter { it.deletedAt == null }.flatMap { it.toDomain().imageFiles }
        (generated + posePhotos + backgroundPhotos).forEach { fileName ->
            pairs.putIfAbsent(fileName, imageStore.thumbOf(fileName))
        }
        var created = 0
        val missingOriginals = mutableListOf<String>()
        pairs.forEach { (fileName, thumbName) ->
            if (!imageStore.exists(fileName)) {
                missingOriginals += fileName
            } else if (imageStore.ensureThumbnail(fileName, thumbName)) {
                created++
            }
        }
        if (missingOriginals.isNotEmpty()) {
            Log.w(TAG, "ensureThumbnails found ${missingOriginals.size} missing original files: ${missingOriginals.take(10).joinToString()}")
        }
        return ThumbnailAudit(generated = created, missingOriginals = missingOriginals)
    }

    private fun blobPath(name: String): String {
        require('/' !in name && '\\' !in name && name != ".." ) { "非法的文件名：$name" }
        return "${ImageStore.IMAGE_DIR}/$name"
    }

    private fun <T : SyncEntity> record(type: String, entity: T, serializer: KSerializer<T>) = SyncRecord(
        type = type,
        id = entity.id,
        updatedAt = entity.updatedAt,
        deletedAt = entity.deletedAt,
        payload = AppJson.encodeToJsonElement(serializer, entity),
    )

    private fun <T> List<SyncRecord>?.decodeAll(serializer: KSerializer<T>): List<T> =
        orEmpty().mapNotNull { runCatching { AppJson.decodeFromJsonElement(serializer, it.payload) }.getOrNull() }

    companion object {
        private const val TAG = "RoomSyncSource"
        const val TYPE_TAXONOMY = "taxonomy"
        const val TYPE_GARMENT = "garment"
        const val TYPE_IMAGE = "garment_image"
        const val TYPE_BODY = "body_profile"
        const val TYPE_OUTFIT = "outfit"
        const val TYPE_PROVIDER = "ai_provider"
        const val TYPE_PROMPT = "prompt_override"
        const val TYPE_SETTING = "setting"
        const val TYPE_POSE = "pose_template"
        const val TYPE_BACKGROUND = "background_template"

        /** 解析服务配置与提示词时不把未知的枚举值（更新版本的应用新增的）强制转成默认值，而是跳过该记录 */
        private val StrictJson = Json(AppJson) { coerceInputValues = false }

        private val SECRET_HEADER = Regex("authorization|api[-_]?key|token|secret|password|cookie|signature", RegexOption.IGNORE_CASE)

        /** 可能携带密钥的请求头（不上传） */
        fun isSecretHeader(name: String): Boolean = SECRET_HEADER.containsMatchIn(name)
    }
}
