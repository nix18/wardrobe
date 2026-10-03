package io.github.nix18.wardrobe.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import kotlinx.coroutines.flow.Flow

@Dao
interface TaxonomyDao {
    @Query("SELECT * FROM taxonomy WHERE deletedAt IS NULL ORDER BY kind, sortOrder, createdAt")
    fun observeAll(): Flow<List<TaxonomyEntity>>

    @Query("SELECT * FROM taxonomy WHERE deletedAt IS NULL ORDER BY kind, sortOrder, createdAt")
    suspend fun getAll(): List<TaxonomyEntity>

    @Query("SELECT * FROM taxonomy")
    suspend fun getAllIncludingDeleted(): List<TaxonomyEntity>

    @Query("SELECT * FROM taxonomy WHERE id = :id")
    suspend fun get(id: String): TaxonomyEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM taxonomy WHERE kind = :kind AND deletedAt IS NULL")
    suspend fun maxSortOrder(kind: TaxonomyKind): Int

    @Query("SELECT COUNT(*) FROM taxonomy")
    suspend fun countAll(): Int

    @Upsert
    suspend fun upsert(item: TaxonomyEntity)

    @Upsert
    suspend fun upsertAll(items: List<TaxonomyEntity>)

    @Query("UPDATE taxonomy SET deletedAt = :now, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}

@Dao
interface BodyProfileDao {
    @Query("SELECT * FROM body_profiles WHERE deletedAt IS NULL ORDER BY isDefault DESC, createdAt")
    fun observeAll(): Flow<List<BodyProfileEntity>>

    @Query("SELECT * FROM body_profiles")
    suspend fun getAllIncludingDeleted(): List<BodyProfileEntity>

    @Query("SELECT * FROM body_profiles WHERE id = :id")
    suspend fun get(id: String): BodyProfileEntity?

    @Query("SELECT * FROM body_profiles WHERE id = :id")
    fun observe(id: String): Flow<BodyProfileEntity?>

    @Query("SELECT COUNT(*) FROM body_profiles")
    suspend fun countAll(): Int

    @Upsert
    suspend fun upsert(profile: BodyProfileEntity)

    @Upsert
    suspend fun upsertAll(profiles: List<BodyProfileEntity>)

    @Query("UPDATE body_profiles SET isDefault = (id = :id), updatedAt = :now WHERE deletedAt IS NULL")
    suspend fun setDefault(id: String, now: Long)

    @Query("UPDATE body_profiles SET deletedAt = :now, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}

@Dao
interface OutfitDao {
    @Query("SELECT * FROM outfits WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<OutfitEntity>>

    @Query("SELECT * FROM outfits WHERE id = :id")
    fun observe(id: String): Flow<OutfitEntity?>

    @Query("SELECT * FROM outfits WHERE id = :id")
    suspend fun get(id: String): OutfitEntity?

    @Query("SELECT * FROM outfits")
    suspend fun getAllIncludingDeleted(): List<OutfitEntity>

    @Upsert
    suspend fun upsert(outfit: OutfitEntity)

    @Upsert
    suspend fun upsertAll(outfits: List<OutfitEntity>)

    @Query("UPDATE outfits SET deletedAt = :now, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}

@Dao
interface AiProviderDao {
    @Query("SELECT * FROM ai_providers ORDER BY sortOrder, createdAt")
    fun observeAll(): Flow<List<AiProviderEntity>>

    @Query("SELECT * FROM ai_providers ORDER BY sortOrder, createdAt")
    suspend fun getAll(): List<AiProviderEntity>

    @Query("SELECT * FROM ai_providers WHERE id = :id")
    suspend fun get(id: String): AiProviderEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM ai_providers")
    suspend fun maxSortOrder(): Int

    @Upsert
    suspend fun upsert(provider: AiProviderEntity)

    @Query("DELETE FROM ai_providers WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface PromptOverrideDao {
    @Query("SELECT * FROM prompt_overrides")
    fun observeAll(): Flow<List<PromptOverrideEntity>>

    @Query("SELECT * FROM prompt_overrides")
    suspend fun getAll(): List<PromptOverrideEntity>

    @Upsert
    suspend fun upsert(entity: PromptOverrideEntity)

    @Query("DELETE FROM prompt_overrides WHERE family = :family AND task = :task")
    suspend fun delete(family: ModelFamily, task: AiTask)
}

@Dao
interface VectorDao {
    @Query("SELECT * FROM garment_vectors WHERE embedderId = :embedderId")
    suspend fun loadAll(embedderId: String): List<GarmentVectorEntity>

    @Upsert
    suspend fun upsert(entity: GarmentVectorEntity)

    @Query("DELETE FROM garment_vectors WHERE garmentId = :garmentId")
    suspend fun delete(garmentId: String)

    @Query("DELETE FROM garment_vectors WHERE embedderId != :embedderId")
    suspend fun deleteOtherEmbedders(embedderId: String)

    @Query("SELECT COUNT(*) FROM garment_vectors WHERE embedderId = :embedderId")
    suspend fun count(embedderId: String): Int
}
