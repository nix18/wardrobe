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
    @Query("SELECT * FROM ai_providers WHERE deletedAt IS NULL ORDER BY sortOrder, createdAt")
    fun observeAll(): Flow<List<AiProviderEntity>>

    @Query("SELECT * FROM ai_providers WHERE deletedAt IS NULL ORDER BY sortOrder, createdAt")
    suspend fun getAll(): List<AiProviderEntity>

    @Query("SELECT * FROM ai_providers")
    suspend fun getAllIncludingDeleted(): List<AiProviderEntity>

    @Query("SELECT * FROM ai_providers WHERE id = :id AND deletedAt IS NULL")
    suspend fun get(id: String): AiProviderEntity?

    @Query("SELECT * FROM ai_providers WHERE id = :id")
    suspend fun getIncludingDeleted(id: String): AiProviderEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM ai_providers WHERE deletedAt IS NULL")
    suspend fun maxSortOrder(): Int

    @Upsert
    suspend fun upsert(provider: AiProviderEntity)

    @Upsert
    suspend fun upsertAll(providers: List<AiProviderEntity>)

    /** 删除只做标记（同步到其他设备），同时清除本机保存的密钥 */
    @Query("UPDATE ai_providers SET deletedAt = :now, updatedAt = :now, apiKeyEncrypted = '' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}

@Dao
interface PromptOverrideDao {
    @Query("SELECT * FROM prompt_overrides WHERE deletedAt IS NULL")
    fun observeAll(): Flow<List<PromptOverrideEntity>>

    @Query("SELECT * FROM prompt_overrides WHERE deletedAt IS NULL")
    suspend fun getAll(): List<PromptOverrideEntity>

    @Query("SELECT * FROM prompt_overrides")
    suspend fun getAllIncludingDeleted(): List<PromptOverrideEntity>

    @Upsert
    suspend fun upsert(entity: PromptOverrideEntity)

    @Upsert
    suspend fun upsertAll(entities: List<PromptOverrideEntity>)

    @Query("UPDATE prompt_overrides SET deletedAt = :now, updatedAt = :now WHERE family = :family AND task = :task AND deletedAt IS NULL")
    suspend fun softDelete(family: ModelFamily, task: AiTask, now: Long)
}

@Dao
interface PoseTemplateDao {
    @Query("SELECT * FROM pose_templates WHERE deletedAt IS NULL ORDER BY createdAt")
    fun observeAll(): Flow<List<PoseTemplateEntity>>

    @Query("SELECT * FROM pose_templates WHERE id = :id AND deletedAt IS NULL")
    suspend fun get(id: String): PoseTemplateEntity?

    @Query("SELECT * FROM pose_templates")
    suspend fun getAllIncludingDeleted(): List<PoseTemplateEntity>

    @Upsert
    suspend fun upsert(entity: PoseTemplateEntity)

    @Upsert
    suspend fun upsertAll(entities: List<PoseTemplateEntity>)

    @Query("UPDATE pose_templates SET deletedAt = :now, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}

/** 一张表的变化指纹：行数与时间戳之和，任何新增、修改、删除都会改变它 */
data class TableStamp(val n: Int, val updatedSum: Long, val deletedSum: Long)

@Dao
interface SyncStampDao {
    /** 参与同步的各表的指纹；任一表变化时重新发出（用于检测本地改动、触发自动同步） */
    @Query(
        """
        SELECT COUNT(*) AS n, COALESCE(SUM(updatedAt), 0) AS updatedSum, COALESCE(SUM(deletedAt), 0) AS deletedSum FROM garments
        UNION ALL SELECT COUNT(*), COALESCE(SUM(updatedAt), 0), COALESCE(SUM(deletedAt), 0) FROM garment_images
        UNION ALL SELECT COUNT(*), COALESCE(SUM(updatedAt), 0), COALESCE(SUM(deletedAt), 0) FROM taxonomy
        UNION ALL SELECT COUNT(*), COALESCE(SUM(updatedAt), 0), COALESCE(SUM(deletedAt), 0) FROM body_profiles
        UNION ALL SELECT COUNT(*), COALESCE(SUM(updatedAt), 0), COALESCE(SUM(deletedAt), 0) FROM outfits
        UNION ALL SELECT COUNT(*), COALESCE(SUM(updatedAt), 0), COALESCE(SUM(deletedAt), 0) FROM ai_providers
        UNION ALL SELECT COUNT(*), COALESCE(SUM(updatedAt), 0), COALESCE(SUM(deletedAt), 0) FROM prompt_overrides
        UNION ALL SELECT COUNT(*), COALESCE(SUM(updatedAt), 0), COALESCE(SUM(deletedAt), 0) FROM pose_templates
        UNION ALL SELECT COUNT(*), COALESCE(SUM(updatedAt), 0), COALESCE(SUM(deletedAt), 0) FROM background_templates
        """,
    )
    fun observe(): Flow<List<TableStamp>>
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
