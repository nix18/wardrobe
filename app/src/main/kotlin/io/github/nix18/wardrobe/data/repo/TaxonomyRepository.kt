package io.github.nix18.wardrobe.data.repo

import androidx.room.withTransaction
import io.github.nix18.wardrobe.core.model.CategoryCatalog
import io.github.nix18.wardrobe.core.model.DefaultTaxonomy
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.TaxonomyItem
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.db.GarmentDao
import io.github.nix18.wardrobe.data.db.TaxonomyDao
import io.github.nix18.wardrobe.data.db.allCategoryIds
import io.github.nix18.wardrobe.data.db.toDomain
import io.github.nix18.wardrobe.data.db.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** 名称查找表，方便界面与检索把 id 转成名称 */
data class TaxonomySnapshot(val items: List<TaxonomyItem>) {
    private val byId = items.associateBy { it.id }

    fun of(kind: TaxonomyKind): List<TaxonomyItem> = items.filter { it.kind == kind }.sortedBy { it.sortOrder }
    fun name(id: String?): String? = id?.let { byId[it]?.name }
    fun item(id: String?): TaxonomyItem? = id?.let { byId[it] }
    fun names(ids: List<String>): List<String> = ids.mapNotNull { byId[it]?.name }
    fun findByName(kind: TaxonomyKind, name: String?): TaxonomyItem? =
        name?.let { n -> of(kind).firstOrNull { it.name == n.trim() } }

    /** 多个类别中第一个指定了试穿版型的（如“上衣 + 衬衫”都是上装，取先选的那个） */
    fun garmentTypeOf(categoryIds: List<String>): GarmentType? =
        categoryIds.mapNotNull { item(it)?.garmentType }.firstOrNull { it != GarmentType.NONE }

    /** 各类别对应的试穿类别（按类别顺序、去重，不含“不参与试穿”）；一张照片里有几类衣物时有多个 */
    fun garmentTypesOf(categoryIds: List<String>): List<GarmentType> =
        categoryIds.mapNotNull { item(it)?.garmentType }.filter { it != GarmentType.NONE }.distinct()

    val catalog: CategoryCatalog = CategoryCatalog(items)

    val categories: List<TaxonomyItem> get() = of(TaxonomyKind.CATEGORY)
    val styles: List<TaxonomyItem> get() = of(TaxonomyKind.STYLE)
    val locations: List<TaxonomyItem> get() = of(TaxonomyKind.LOCATION)

    /**
     * 提取衣物的直接生效分类（剔除因父子层级自动展开的冗余祖先分类，并忽略多单品照片中已停用的背景件）：
     * - 有单品清单时，优先取启用单品（全部未启用时取全部单品，兼容“内衣家居”及单独停用件）的当前有效分类；
     * - 无单品清单时，从 [fallbackCategoryIds] 中剔除已被同列表子分类覆盖的祖先分类。
     */
    fun directCategoryIds(parts: List<TryOnPart>, fallbackCategoryIds: List<String>): List<String> {
        if (parts.isNotEmpty()) {
            val effectiveParts = parts.filter { it.enabled }.ifEmpty { parts }
            val fromParts = effectiveParts.mapNotNull { part ->
                val activeDirect = part.categoryId?.takeIf { catalog.get(it) != null }
                activeDirect
                    ?: catalog.classify(part.copy(categoryId = null), fallbackCategoryIds)
                        .categoryId
                        ?.takeIf { catalog.get(it) != null }
            }.distinct()
            if (fromParts.isNotEmpty()) return fromParts
        }
        val known = fallbackCategoryIds.filter { catalog.get(it) != null }.distinct()
        if (known.isEmpty()) return fallbackCategoryIds.distinct()
        if (known.size == 1) return known
        val redundant = known.flatMap { id -> catalog.lineage(id).drop(1).map { it.id } }.toSet()
        return known.filterNot { it in redundant }.ifEmpty { listOf(known.first()) }
    }

    fun directCategoryIds(summary: GarmentSummary): List<String> =
        directCategoryIds(summary.parts, summary.categoryIds)

    fun directCategoryIds(garment: Garment): List<String> =
        directCategoryIds(garment.tryOn.identifiedParts, garment.categoryIds)

    /** 判断衣物是否命中当前选中的分类标签（支持直接分类与有效父分类层级，忽略多件照片中的已停用单品） */
    fun matchesCategory(summary: GarmentSummary, selectedCategoryId: String?): Boolean {
        if (selectedCategoryId == null) return true
        val direct = directCategoryIds(summary)
        return direct.any { id -> id == selectedCategoryId || catalog.matches(id, setOf(selectedCategoryId)) }
    }
}

@Singleton
class TaxonomyRepository @Inject constructor(
    private val db: AppDatabase,
    private val dao: TaxonomyDao,
    private val garmentDao: GarmentDao,
) {
    val snapshot: Flow<TaxonomySnapshot> = dao.observeAll().map { list -> TaxonomySnapshot(list.map { it.toDomain() }) }

    private val _changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** 名称变化/删除后发出，用于触发向量索引的增量更新 */
    val changes: SharedFlow<Unit> = _changes

    suspend fun current(): TaxonomySnapshot = TaxonomySnapshot(dao.getAll().map { it.toDomain() })

    suspend fun add(kind: TaxonomyKind, name: String, garmentType: GarmentType = GarmentType.NONE, note: String = "", parentId: String? = null): TaxonomyItem {
        val now = System.currentTimeMillis()
        val item = TaxonomyItem(
            id = Ids.newId(),
            kind = kind,
            name = name.trim(),
            note = note.trim(),
            garmentType = garmentType,
            parentId = parentId,
            sortOrder = dao.maxSortOrder(kind) + 1,
            createdAt = now,
            updatedAt = now,
        )
        dao.upsert(item.toEntity())
        return item
    }

    suspend fun update(item: TaxonomyItem) {
        dao.upsert(item.copy(name = item.name.trim(), note = item.note.trim(), updatedAt = System.currentTimeMillis()).toEntity())
        _changes.tryEmit(Unit)
    }

    /** 软删除，并清除衣物上的引用 */
    suspend fun delete(item: TaxonomyItem) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.softDelete(item.id, now)
            when (item.kind) {
                TaxonomyKind.CATEGORY -> {
                    val affected = garmentDao.withCategory(item.id).filter { item.id in it.allCategoryIds }
                    garmentDao.upsertAll(
                        affected.map {
                            val remaining = it.allCategoryIds - item.id
                            it.copy(categoryId = remaining.firstOrNull(), categoryIds = remaining, updatedAt = now)
                        },
                    )
                }
                TaxonomyKind.LOCATION -> garmentDao.clearLocation(item.id, now)
                TaxonomyKind.STYLE -> {
                    val affected = garmentDao.withStyle(item.id).filter { item.id in it.styleIds }
                    garmentDao.upsertAll(affected.map { it.copy(styleIds = it.styleIds - item.id, updatedAt = now) })
                }
            }
        }
        _changes.tryEmit(Unit)
    }

    /** 上移 / 下移（与相邻项交换顺序） */
    suspend fun move(item: TaxonomyItem, offset: Int) {
        val list = current().of(item.kind)
        val index = list.indexOfFirst { it.id == item.id }
        val target = index + offset
        if (index < 0 || target !in list.indices) return
        val now = System.currentTimeMillis()
        val reordered = list.toMutableList().apply { add(target, removeAt(index)) }
        db.withTransaction {
            reordered.forEachIndexed { i, it ->
                if (it.sortOrder != i) dao.upsert(it.copy(sortOrder = i, updatedAt = now).toEntity())
            }
        }
    }

    suspend fun seedDefaultsIfEmpty() {
        if (dao.countAll() == 0) {
            dao.upsertAll(DefaultTaxonomy.all(System.currentTimeMillis()).map { it.toEntity() })
            return
        }
        // 已有数据：补上后续版本新增的默认项（用户删过或已有同名项的不补）
        val active = dao.getAll()
        val missing = DefaultTaxonomy.addedLater(System.currentTimeMillis()).filter { item ->
            dao.get(item.id) == null && active.none { it.kind == item.kind && it.name == item.name }
        }
        if (missing.isEmpty()) return
        val next = missing.groupBy { it.kind }.flatMap { (kind, items) ->
            val start = dao.maxSortOrder(kind) + 1
            items.mapIndexed { i, item -> item.copy(sortOrder = start + i) }
        }
        dao.upsertAll(next.map { it.toEntity() })
    }
}
