package io.github.nix18.wardrobe.data.repo

import io.github.nix18.wardrobe.core.domain.BodyEstimator
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.data.db.BodyProfileDao
import io.github.nix18.wardrobe.data.db.OutfitDao
import io.github.nix18.wardrobe.data.db.toDomain
import io.github.nix18.wardrobe.data.db.toEntity
import io.github.nix18.wardrobe.data.image.ImageStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** 模特（身材数据 + AI 试穿底图） */
@Singleton
class BodyProfileRepository @Inject constructor(
    private val dao: BodyProfileDao,
    private val imageStore: ImageStore,
) {
    /** 串行化“读取-修改-写回”，避免同时生成多个视角时互相覆盖 */
    private val mutex = Mutex()

    val profiles: Flow<List<BodyProfile>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observe(id: String): Flow<BodyProfile?> = dao.observe(id).map { it?.takeIf { e -> e.deletedAt == null }?.toDomain() }

    suspend fun get(id: String): BodyProfile? = dao.get(id)?.takeIf { it.deletedAt == null }?.toDomain()

    /** 保存表单字段；图片字段以数据库中的为准（图片只通过 [update] 修改） */
    suspend fun save(profile: BodyProfile): BodyProfile = mutex.withLock {
        val now = System.currentTimeMillis()
        val existing = profile.id.takeIf { it.isNotEmpty() }?.let { dao.get(it)?.toDomain() }
        val saved = profile.copy(
            id = profile.id.ifEmpty { Ids.newId() },
            name = profile.name.trim().ifEmpty { "我的模特" },
            appearance = profile.appearance.trim(),
            sourceImage = existing?.sourceImage ?: profile.sourceImage,
            frontImage = existing?.frontImage ?: profile.frontImage,
            sideImage = existing?.sideImage ?: profile.sideImage,
            backImage = existing?.backImage ?: profile.backImage,
            headImage = existing?.headImage ?: profile.headImage,
            createdAt = if (profile.createdAt == 0L) now else profile.createdAt,
            updatedAt = now,
        )
        dao.upsert(saved.toEntity())
        if (saved.isDefault) dao.setDefault(saved.id, now)
        saved
    }

    /** 修改模特（通常是替换某个视角的图片）；被替换掉的图片文件随之删除 */
    suspend fun update(id: String, transform: (BodyProfile) -> BodyProfile): BodyProfile? {
        val (updated, removed) = mutex.withLock {
            val current = get(id) ?: return null
            val next = transform(current).copy(id = id, updatedAt = System.currentTimeMillis())
            dao.upsert(next.toEntity())
            next to (current.imageFiles - next.imageFiles.toSet())
        }
        imageStore.deleteWithThumbs(removed)
        return updated
    }

    suspend fun setDefault(id: String) = dao.setDefault(id, System.currentTimeMillis())

    /** 所有未删除模特引用的图片（清理孤立文件时保留） */
    suspend fun allImageFiles(): List<String> =
        dao.getAllIncludingDeleted().filter { it.deletedAt == null }.flatMap { it.toDomain().imageFiles }

    suspend fun delete(id: String) {
        val files = mutex.withLock {
            val current = get(id) ?: return
            dao.softDelete(id, System.currentTimeMillis())
            current.imageFiles
        }
        imageStore.deleteWithThumbs(files)
    }

    /** 首次启动写入两个推荐的标准体（国标 160/84A 女、170/88A 男），形象图由用户在使用时生成 */
    suspend fun seedDefaultsIfEmpty() {
        if (dao.countAll() > 0) return
        val now = System.currentTimeMillis()
        val seeds = listOf(
            Triple("body-default-female", "标准女性 160/84A", BodyGender.FEMALE) to (160f to 52f),
            Triple("body-default-male", "标准男性 170/88A", BodyGender.MALE) to (170f to 63f),
        )
        dao.upsertAll(
            seeds.mapIndexed { index, (meta, hw) ->
                val (id, name, gender) = meta
                val m = BodyEstimator.recommend(gender, hw.first, hw.second).measurements
                BodyProfile(
                    id = id,
                    name = name,
                    gender = gender,
                    heightCm = m.heightCm,
                    weightKg = m.weightKg,
                    bustCm = m.bustCm,
                    waistCm = m.waistCm,
                    hipCm = m.hipCm,
                    shoulderCm = m.shoulderCm,
                    inseamCm = m.inseamCm,
                    isDefault = index == 0,
                    createdAt = now,
                    updatedAt = now,
                ).toEntity()
            },
        )
    }
}

/** 搭配与 AI 试穿记录 */
@Singleton
class OutfitRepository @Inject constructor(
    private val dao: OutfitDao,
    private val imageStore: ImageStore,
) {
    private val mutex = Mutex()

    val outfits: Flow<List<Outfit>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observe(id: String): Flow<Outfit?> = dao.observe(id).map { it?.takeIf { e -> e.deletedAt == null }?.toDomain() }

    suspend fun get(id: String): Outfit? = dao.get(id)?.takeIf { it.deletedAt == null }?.toDomain()

    /** 所有未删除搭配引用的图片（清理孤立文件时保留） */
    suspend fun allImageFiles(): List<String> =
        dao.getAllIncludingDeleted().filter { it.deletedAt == null }.flatMap { it.toDomain().imageFiles }

    suspend fun save(outfit: Outfit): Outfit = mutex.withLock {
        val now = System.currentTimeMillis()
        val saved = outfit.copy(
            id = outfit.id.ifEmpty { Ids.newId() },
            name = outfit.name.trim().ifEmpty { "未命名搭配" },
            createdAt = if (outfit.createdAt == 0L) now else outfit.createdAt,
            updatedAt = now,
        )
        dao.upsert(saved.toEntity())
        saved
    }

    /** 读取-修改-写回；被替换掉的图片文件随之删除 */
    suspend fun update(id: String, transform: (Outfit) -> Outfit): Outfit? {
        val (updated, removed) = mutex.withLock {
            val current = get(id) ?: return null
            val next = transform(current).copy(id = id, updatedAt = System.currentTimeMillis())
            dao.upsert(next.toEntity())
            next to (current.imageFiles - next.imageFiles.toSet())
        }
        imageStore.deleteWithThumbs(removed)
        return updated
    }

    suspend fun delete(id: String) {
        val files = mutex.withLock {
            val current = get(id) ?: return
            dao.softDelete(id, System.currentTimeMillis())
            current.imageFiles
        }
        imageStore.deleteWithThumbs(files)
    }
}
