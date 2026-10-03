package io.github.nix18.wardrobe.data.sync

import androidx.room.withTransaction
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentImage
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.SyncEntity
import io.github.nix18.wardrobe.core.model.TaxonomyItem
import io.github.nix18.wardrobe.core.sync.SyncLocalSource
import io.github.nix18.wardrobe.core.sync.SyncRecord
import io.github.nix18.wardrobe.data.AppJson
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.db.BodyProfileDao
import io.github.nix18.wardrobe.data.db.GarmentDao
import io.github.nix18.wardrobe.data.db.OutfitDao
import io.github.nix18.wardrobe.data.db.TaxonomyDao
import io.github.nix18.wardrobe.data.db.toDomain
import io.github.nix18.wardrobe.data.db.toEntity
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 把数据库实体与同步记录互相转换。参与同步的数据：分类、衣物、图片、模特（含三视图底图）、搭配（含试穿图）。
 * AI 服务配置与提示词含密钥/个人偏好，不参与同步。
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
) : SyncLocalSource {

    override suspend fun exportRecords(): List<SyncRecord> = buildList {
        taxonomyDao.getAllIncludingDeleted().forEach { add(record(TYPE_TAXONOMY, it.toDomain(), TaxonomyItem.serializer())) }
        garmentDao.getAllIncludingDeleted().forEach { add(record(TYPE_GARMENT, it.toDomain(), Garment.serializer())) }
        garmentDao.getAllImagesIncludingDeleted().forEach { add(record(TYPE_IMAGE, it.toDomain(), GarmentImage.serializer())) }
        bodyDao.getAllIncludingDeleted().forEach { add(record(TYPE_BODY, it.toDomain(), BodyProfile.serializer())) }
        outfitDao.getAllIncludingDeleted().forEach { add(record(TYPE_OUTFIT, it.toDomain(), Outfit.serializer())) }
    }

    override suspend fun applyRecords(records: List<SyncRecord>) {
        val byType = records.groupBy { it.type }
        val taxonomyItems = byType[TYPE_TAXONOMY].decodeAll(TaxonomyItem.serializer())
        val images = byType[TYPE_IMAGE].decodeAll(GarmentImage.serializer())
        val bodies = byType[TYPE_BODY].decodeAll(BodyProfile.serializer())
        val outfits = byType[TYPE_OUTFIT].decodeAll(Outfit.serializer())
        val garments = byType[TYPE_GARMENT].decodeAll(Garment.serializer())

        // 模特、搭配被其他设备修改或删除后，本地不再引用的图片文件
        val staleFiles = bodies.flatMap { incoming ->
            val local = bodyDao.get(incoming.id)?.toDomain() ?: return@flatMap emptyList()
            local.imageFiles - if (incoming.deletedAt == null) incoming.imageFiles.toSet() else emptySet()
        } + outfits.flatMap { incoming ->
            val local = outfitDao.get(incoming.id)?.toDomain() ?: return@flatMap emptyList()
            local.imageFiles - if (incoming.deletedAt == null) incoming.imageFiles.toSet() else emptySet()
        }

        db.withTransaction {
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
                    garments.map { g -> g.copy(images = emptyList()).toEntity(GarmentRepository.searchTextOf(g, snapshot)) },
                )
            }
        }
        // 其他设备删除的图片，本地文件也一并清理
        imageStore.delete(images.filter { it.deletedAt != null }.flatMap { listOf(it.fileName, it.thumbName) })
        imageStore.deleteWithThumbs(staleFiles)
    }

    override suspend fun localBlobNames(): Set<String> =
        imageStore.listOriginals().map { it.substringAfterLast('/') }.toSet()

    override fun referencedBlobNames(records: List<SyncRecord>): Set<String> = records
        .filter { it.deletedAt == null }
        .flatMap { record ->
            val fields = when (record.type) {
                TYPE_IMAGE -> listOf("fileName")
                TYPE_BODY -> listOf("sourceImage", "frontImage", "sideImage", "backImage")
                TYPE_OUTFIT -> listOf("frontImage", "sideImage", "backImage")
                else -> emptyList()
            }
            val payload = record.payload as? JsonObject ?: return@flatMap emptyList()
            fields.mapNotNull { payload[it]?.jsonPrimitive?.contentOrNull }
        }
        .map { it.substringAfterLast('/') }
        .toSet()

    override suspend fun readBlob(name: String): ByteArray? = imageStore.readBytes(blobPath(name))

    override suspend fun writeBlob(name: String, bytes: ByteArray) = imageStore.writeBytes(blobPath(name), bytes)

    /** 同步或恢复后补齐缩略图 */
    suspend fun ensureThumbnails() {
        garmentDao.getAllImagesIncludingDeleted()
            .filter { it.deletedAt == null }
            .forEach { imageStore.ensureThumbnail(it.fileName, it.thumbName) }
        val generated = bodyDao.getAllIncludingDeleted().filter { it.deletedAt == null }.flatMap { it.toDomain().imageFiles } +
            outfitDao.getAllIncludingDeleted().filter { it.deletedAt == null }.flatMap { it.toDomain().imageFiles }
        generated.forEach { imageStore.ensureThumbnail(it, imageStore.thumbOf(it)) }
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
        const val TYPE_TAXONOMY = "taxonomy"
        const val TYPE_GARMENT = "garment"
        const val TYPE_IMAGE = "garment_image"
        const val TYPE_BODY = "body_profile"
        const val TYPE_OUTFIT = "outfit"
    }
}
