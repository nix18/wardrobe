package io.github.nix18.wardrobe.data.repo

import androidx.room.withTransaction
import io.github.nix18.wardrobe.core.domain.SearchRanker
import io.github.nix18.wardrobe.core.domain.GarmentClassification
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.core.model.GarmentImage
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.core.model.TryOnSpec
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.db.GarmentDao
import io.github.nix18.wardrobe.data.db.toDomain
import io.github.nix18.wardrobe.data.db.allCategoryIds
import io.github.nix18.wardrobe.data.db.toEntity
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.image.StoredImage
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** 编辑页中的一张图片：已入库的，或刚导入尚未保存的 */
sealed interface DraftImage {
    val key: String
    val fileName: String
    val thumbName: String

    data class Existing(val image: GarmentImage) : DraftImage {
        override val key get() = image.id
        override val fileName get() = image.fileName
        override val thumbName get() = image.thumbName
    }

    data class New(val stored: StoredImage) : DraftImage {
        override val key get() = stored.id
        override val fileName get() = stored.fileName
        override val thumbName get() = stored.thumbName
    }
}

/** 编辑中的衣物（界面状态），保存时写入数据库 */
data class GarmentDraft(
    val id: String? = null,
    val name: String = "",
    /** 可多选，按选择顺序，第一个为主类别 */
    val categoryIds: List<String> = emptyList(),
    val styleIds: List<String> = emptyList(),
    val locationId: String? = null,
    val notes: String = "",
    val tags: GarmentTags = GarmentTags(),
    val tryOn: TryOnSpec = TryOnSpec(),
    val brand: String = "",
    val size: String = "",
    val price: Double? = null,
    val favorite: Boolean = false,
    val images: List<DraftImage> = emptyList(),
    val aiStatus: AnalysisStatus = AnalysisStatus.NONE,
    val analyzedBy: String? = null,
    val analyzedAt: Long? = null,
    val createdAt: Long? = null,
) {
    companion object {
        fun from(garment: Garment) = GarmentDraft(
            id = garment.id,
            name = garment.name,
            categoryIds = garment.categoryIds,
            styleIds = garment.styleIds,
            locationId = garment.locationId,
            notes = garment.notes,
            tags = garment.tags,
            tryOn = garment.tryOn,
            brand = garment.brand,
            size = garment.size,
            price = garment.price,
            favorite = garment.favorite,
            images = garment.images.map { DraftImage.Existing(it) },
            aiStatus = garment.aiStatus,
            analyzedBy = garment.analyzedBy,
            analyzedAt = garment.analyzedAt,
            createdAt = garment.createdAt,
        )
    }
}

/**
 * 把 AI 识别结果合并进草稿。
 * [overwrite] 为 false 时只填充空字段（不覆盖用户已填写的内容）；为 true 时以识别结果为准（用户主动“重新识别”）。
 */
object AnalysisMerger {
    fun apply(
        draft: GarmentDraft,
        analysis: GarmentAnalysis,
        taxonomy: TaxonomySnapshot,
        overwrite: Boolean,
        sourceImageId: String? = draft.images.firstOrNull()?.key,
    ): GarmentDraft {
        val categories = analysis.categories.mapNotNull { taxonomy.findByName(TaxonomyKind.CATEGORY, it)?.id }.distinct()
        val styles = analysis.styles.mapNotNull { taxonomy.findByName(TaxonomyKind.STYLE, it)?.id }
        val previous = draft.tryOn.identifiedParts
        val unused = previous.toMutableList()
        val recognized = analysis.parts.map { part ->
            val classified = taxonomy.catalog.classify(part, categories)
            val match = unused.firstOrNull { it.type == classified.type && it.name == classified.name }
            if (match != null) unused.remove(match)
            classified.copy(id = match?.id ?: part.id.ifBlank { Ids.newId() }, imageId = sourceImageId)
        }
        val keepParts = draft.tryOn.partsEdited && !overwrite
        return draft.copy(
            name = if (overwrite || draft.name.isBlank()) analysis.name.ifBlank { draft.name } else draft.name,
            categoryIds = if (overwrite || draft.categoryIds.isEmpty()) categories.ifEmpty { draft.categoryIds } else draft.categoryIds,
            styleIds = if (overwrite || draft.styleIds.isEmpty()) styles.ifEmpty { draft.styleIds } else draft.styleIds,
            tags = if (overwrite || draft.tags.isEmpty()) analysis.tags else draft.tags.mergedWith(
                // 不覆盖时只补充用户没有的维度
                GarmentTags(analysis.tags.values.filterKeys { it !in draft.tags.values }, analysis.tags.description),
            ),
            tryOn = if (keepParts) draft.tryOn else draft.tryOn.copy(
                bbox = analysis.bbox ?: draft.tryOn.bbox,
                detected = recognized.ifEmpty { draft.tryOn.identifiedParts },
                partsEdited = false,
            ),
            aiStatus = AnalysisStatus.DONE,
            analyzedBy = analysis.model,
            analyzedAt = System.currentTimeMillis(),
        )
    }
}

@Singleton
class GarmentRepository @Inject constructor(
    private val db: AppDatabase,
    private val dao: GarmentDao,
    private val imageStore: ImageStore,
    private val taxonomy: TaxonomyRepository,
    private val vectorIndex: VectorIndexManager,
) {
    val summaries: Flow<List<GarmentSummary>> = dao.observeSummaries().map { rows -> rows.map { it.toDomain() } }

    val count: Flow<Int> = dao.observeCount()

    /** 等待/正在进行 AI 识别的数量（批量导入时显示进度） */
    val pendingAnalysisCount: Flow<Int> =
        dao.observeCountWithStatus(listOf(AnalysisStatus.PENDING, AnalysisStatus.RUNNING))

    /** AI 识别失败的数量 */
    val failedAnalysisCount: Flow<Int> = dao.observeCountWithStatus(listOf(AnalysisStatus.FAILED))

    val allTags: Flow<List<GarmentTags>> = dao.observeAllActive().map { list -> list.map { it.tags } }

    fun observe(id: String): Flow<Garment?> = dao.observe(id).map { it?.takeIf { g -> g.garment.deletedAt == null }?.toDomain() }

    suspend fun get(id: String): Garment? = dao.get(id)?.takeIf { it.garment.deletedAt == null }?.toDomain()

    suspend fun getMany(ids: List<String>): List<Garment> {
        if (ids.isEmpty()) return emptyList()
        val byId = dao.getMany(ids).associate { it.garment.id to it.toDomain() }
        return ids.mapNotNull { byId[it] }
    }

    suspend fun getAll(): List<Garment> = dao.getAllActive().map { it.toDomain() }

    /** 保存草稿（新建或更新），返回保存后的衣物 */
    suspend fun save(draft: GarmentDraft): Garment {
        val now = System.currentTimeMillis()
        val id = draft.id ?: Ids.newId()
        val existingImages = dao.imagesOf(id).filter { it.deletedAt == null }

        val images = draft.images.mapIndexed { index, image ->
            when (image) {
                is DraftImage.Existing ->
                    if (image.image.sortOrder == index) image.image else image.image.copy(sortOrder = index, updatedAt = now)
                is DraftImage.New -> GarmentImage(
                    id = image.stored.id,
                    garmentId = id,
                    fileName = image.stored.fileName,
                    thumbName = image.stored.thumbName,
                    width = image.stored.width,
                    height = image.stored.height,
                    sortOrder = index,
                    signature = image.stored.signature,
                    createdAt = now,
                    updatedAt = now,
                )
            }
        }
        val keptIds = images.map { it.id }.toSet()
        val removed = existingImages.filter { it.id !in keptIds }.map { it.copy(deletedAt = now, updatedAt = now) }

        val snapshot = taxonomy.current()
        val garment = GarmentClassification.normalize(Garment(
            id = id,
            name = draft.name.trim(),
            categoryIds = draft.categoryIds.distinct(),
            styleIds = draft.styleIds,
            locationId = draft.locationId,
            notes = draft.notes.trim(),
            tags = draft.tags.normalized(),
            tryOn = draft.tryOn,
            brand = draft.brand.trim(),
            size = draft.size.trim(),
            price = draft.price,
            favorite = draft.favorite,
            images = images,
            aiStatus = draft.aiStatus,
            analyzedBy = draft.analyzedBy,
            analyzedAt = draft.analyzedAt,
            createdAt = draft.createdAt ?: now,
            updatedAt = now,
        ), snapshot.catalog)
        db.withTransaction {
            dao.upsert(garment.toEntity(searchTextOf(garment, snapshot)))
            dao.upsertImages(images.map { it.toEntity() } + removed)
        }
        val referenced = db.imageReferenceDao().all().toSet()
        imageStore.delete(removed.flatMap { listOf(it.fileName, it.thumbName) }.filterNot { it in referenced })
        vectorIndex.index(garment, snapshot)
        return garment
    }

    /** 批量导入：每张图片创建一件衣物，标记为待识别 */
    suspend fun createFromImages(images: List<StoredImage>, pendingAnalysis: Boolean): List<Garment> =
        images.map { stored ->
            save(
                GarmentDraft(
                    images = listOf(DraftImage.New(stored)),
                    aiStatus = if (pendingAnalysis) AnalysisStatus.PENDING else AnalysisStatus.NONE,
                ),
            )
        }

    suspend fun applyAnalysis(id: String, analysis: GarmentAnalysis, overwrite: Boolean, sourceImageId: String? = null): Garment? {
        val garment = get(id) ?: return null
        check(sourceImageId == null || garment.images.any { it.id == sourceImageId }) { "识别来源照片已移除，请重新识别当前照片" }
        val merged = AnalysisMerger.apply(GarmentDraft.from(garment), analysis, taxonomy.current(), overwrite, sourceImageId ?: garment.coverImage?.id)
        return save(merged)
    }

    suspend fun setAiStatus(id: String, status: AnalysisStatus, error: String? = null) = dao.setAiStatus(id, status, error)

    suspend fun pendingAnalysisIds(): List<String> = dao.idsWithStatus(AnalysisStatus.PENDING)

    /** 把识别失败的衣物重新排队，返回数量 */
    suspend fun requeueFailed(): Int {
        val ids = dao.idsWithStatus(AnalysisStatus.FAILED)
        ids.forEach { dao.setAiStatus(it, AnalysisStatus.PENDING, null) }
        return ids.size
    }

    /** 把尚未识别过或识别失败的衣物一并加入后台自动贴标签队列 */
    suspend fun enqueueUnanalyzed(): Int {
        val ids = (dao.idsWithStatus(AnalysisStatus.NONE) + dao.idsWithStatus(AnalysisStatus.FAILED)).distinct()
        ids.forEach { dao.setAiStatus(it, AnalysisStatus.PENDING, null) }
        return ids.size
    }

    /** 用户取消了识别中的衣物：恢复为“未识别”（已经识别完成的不受影响） */
    suspend fun abandonAnalysis(id: String) {
        dao.changeAiStatus(id, AnalysisStatus.RUNNING, AnalysisStatus.NONE)
    }

    /** 应用被杀时可能残留 RUNNING 状态，重新排队 */
    suspend fun requeueInterrupted() {
        dao.idsWithStatus(AnalysisStatus.RUNNING).forEach { dao.setAiStatus(it, AnalysisStatus.PENDING, null) }
    }

    suspend fun setFavorite(id: String, favorite: Boolean) = dao.setFavorite(id, favorite, System.currentTimeMillis())

    suspend fun moveToLocation(ids: List<String>, locationId: String?) =
        dao.moveToLocation(ids, locationId, System.currentTimeMillis())

    suspend fun delete(id: String) {
        val now = System.currentTimeMillis()
        val images = dao.imagesOf(id).filter { it.deletedAt == null }
        db.withTransaction {
            dao.softDelete(id, now)
            dao.softDeleteImagesOf(id, now)
        }
        val referenced = db.imageReferenceDao().all().toSet()
        imageStore.delete(images.flatMap { listOf(it.fileName, it.thumbName) }.filterNot { it in referenced })
        vectorIndex.remove(id)
    }

    /** 重新计算所有衣物的检索文本（分类改名后调用） */
    suspend fun refreshSearchText() {
        val snapshot = taxonomy.current()
        val all = dao.getAllActive()
        db.withTransaction {
            all.forEach { row ->
                val garment = GarmentClassification.normalize(row.toDomain(), snapshot.catalog)
                val text = searchTextOf(garment, snapshot)
                if (text != row.garment.searchText || garment.categoryIds != row.garment.allCategoryIds || garment.tryOn != row.garment.tryOn) dao.upsert(garment.toEntity(text))
            }
        }
    }

    companion object {
        fun searchTextOf(garment: Garment, taxonomy: TaxonomySnapshot): String = SearchRanker.searchText(
            garment.name,
            garment.notes,
            garment.brand,
            garment.size,
            *garment.tryOn.identifiedParts.flatMap { listOf(it.name, it.type.label, it.description) }.toTypedArray(),
            *taxonomy.names(garment.categoryIds).toTypedArray(),
            taxonomy.name(garment.locationId),
            *taxonomy.names(garment.styleIds).toTypedArray(),
            tags = garment.tags,
        )
    }
}
