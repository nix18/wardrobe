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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BodyProfileRepository @Inject constructor(
    private val dao: BodyProfileDao,
) {
    val profiles: Flow<List<BodyProfile>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun get(id: String): BodyProfile? = dao.get(id)?.takeIf { it.deletedAt == null }?.toDomain()

    suspend fun save(profile: BodyProfile): BodyProfile {
        val now = System.currentTimeMillis()
        val saved = profile.copy(
            id = profile.id.ifEmpty { Ids.newId() },
            name = profile.name.trim().ifEmpty { "我的身材" },
            createdAt = if (profile.createdAt == 0L) now else profile.createdAt,
            updatedAt = now,
        )
        dao.upsert(saved.toEntity())
        if (saved.isDefault) dao.setDefault(saved.id, now)
        return saved
    }

    suspend fun setDefault(id: String) = dao.setDefault(id, System.currentTimeMillis())

    suspend fun delete(id: String) = dao.softDelete(id, System.currentTimeMillis())

    /** 首次启动写入两个推荐的标准体（国标 160/84A 女、170/88A 男） */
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

@Singleton
class OutfitRepository @Inject constructor(
    private val dao: OutfitDao,
) {
    val outfits: Flow<List<Outfit>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun save(outfit: Outfit): Outfit {
        val now = System.currentTimeMillis()
        val saved = outfit.copy(
            id = outfit.id.ifEmpty { Ids.newId() },
            name = outfit.name.trim().ifEmpty { "未命名搭配" },
            createdAt = if (outfit.createdAt == 0L) now else outfit.createdAt,
            updatedAt = now,
        )
        dao.upsert(saved.toEntity())
        return saved
    }

    suspend fun delete(id: String) = dao.softDelete(id, System.currentTimeMillis())
}
