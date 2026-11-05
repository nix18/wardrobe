package io.github.nix18.wardrobe.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface GarmentDao {

    @Query(
        """
        SELECT g.id, g.name, g.categoryId, g.categoryIds, g.locationId, g.favorite, g.tags, g.tryOn, g.aiStatus, g.createdAt, g.updatedAt,
            (SELECT i.thumbName FROM garment_images i
             WHERE i.garmentId = g.id AND i.deletedAt IS NULL
             ORDER BY i.sortOrder LIMIT 1) AS thumbName,
            (SELECT i.width FROM garment_images i
             WHERE i.garmentId = g.id AND i.deletedAt IS NULL
             ORDER BY i.sortOrder LIMIT 1) AS coverWidth,
            (SELECT i.height FROM garment_images i
             WHERE i.garmentId = g.id AND i.deletedAt IS NULL
             ORDER BY i.sortOrder LIMIT 1) AS coverHeight
        FROM garments g
        WHERE g.deletedAt IS NULL
        ORDER BY g.createdAt DESC
        """,
    )
    fun observeSummaries(): Flow<List<GarmentSummaryRow>>

    @Transaction
    @Query("SELECT * FROM garments WHERE id = :id")
    fun observe(id: String): Flow<GarmentWithImages?>

    @Transaction
    @Query("SELECT * FROM garments WHERE id = :id")
    suspend fun get(id: String): GarmentWithImages?

    @Transaction
    @Query("SELECT * FROM garments WHERE id IN (:ids) AND deletedAt IS NULL")
    suspend fun getMany(ids: List<String>): List<GarmentWithImages>

    @Transaction
    @Query("SELECT * FROM garments WHERE deletedAt IS NULL")
    suspend fun getAllActive(): List<GarmentWithImages>

    @Query("SELECT * FROM garments WHERE deletedAt IS NULL")
    fun observeAllActive(): Flow<List<GarmentEntity>>

    /** 同步导出需要包含墓碑 */
    @Query("SELECT * FROM garments")
    suspend fun getAllIncludingDeleted(): List<GarmentEntity>

    @Query("SELECT * FROM garment_images")
    suspend fun getAllImagesIncludingDeleted(): List<GarmentImageEntity>

    @Query("SELECT id FROM garments WHERE deletedAt IS NULL AND aiStatus = :status ORDER BY createdAt")
    suspend fun idsWithStatus(status: AnalysisStatus): List<String>

    @Query("SELECT COUNT(*) FROM garments WHERE deletedAt IS NULL AND aiStatus IN (:statuses)")
    fun observeCountWithStatus(statuses: List<AnalysisStatus>): Flow<Int>

    @Query("UPDATE garments SET aiStatus = :status, aiError = :error WHERE id = :id")
    suspend fun setAiStatus(id: String, status: AnalysisStatus, error: String?)

    /** 仅当当前状态为 [from] 时修改（避免与后台识别同时修改时互相覆盖） */
    @Query("UPDATE garments SET aiStatus = :to, aiError = NULL WHERE id = :id AND aiStatus = :from")
    suspend fun changeAiStatus(id: String, from: AnalysisStatus, to: AnalysisStatus): Int

    /** 识图任务列表：排队中、识别中与失败的衣物，按排队顺序（与后台识别领取的顺序一致） */
    @Query(
        """
        SELECT g.id, g.name, g.tags, g.aiStatus, g.aiError, g.createdAt,
            (SELECT i.thumbName FROM garment_images i
             WHERE i.garmentId = g.id AND i.deletedAt IS NULL
             ORDER BY i.sortOrder LIMIT 1) AS thumbName
        FROM garments g
        WHERE g.deletedAt IS NULL AND g.aiStatus IN (:statuses)
        ORDER BY g.createdAt
        """,
    )
    fun observeAnalysisTasks(statuses: List<AnalysisStatus>): Flow<List<AnalysisTaskRow>>

    @Query("SELECT COUNT(*) FROM garments WHERE deletedAt IS NULL")
    fun observeCount(): Flow<Int>

    @Upsert
    suspend fun upsert(garment: GarmentEntity)

    @Upsert
    suspend fun upsertAll(garments: List<GarmentEntity>)

    @Upsert
    suspend fun upsertImages(images: List<GarmentImageEntity>)

    @Query("SELECT * FROM garment_images WHERE garmentId = :garmentId")
    suspend fun imagesOf(garmentId: String): List<GarmentImageEntity>

    @Query("UPDATE garments SET deletedAt = :now, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)

    @Query("UPDATE garment_images SET deletedAt = :now, updatedAt = :now WHERE garmentId = :garmentId AND deletedAt IS NULL")
    suspend fun softDeleteImagesOf(garmentId: String, now: Long)

    @Query("UPDATE garments SET favorite = :favorite, updatedAt = :now WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean, now: Long)

    @Query("UPDATE garments SET locationId = :locationId, updatedAt = :now WHERE id IN (:ids)")
    suspend fun moveToLocation(ids: List<String>, locationId: String?, now: Long)

    /** 可能属于某类别的衣物（LIKE 粗筛，调用方再精确判断） */
    @Query("SELECT * FROM garments WHERE deletedAt IS NULL AND (categoryId = :categoryId OR categoryIds LIKE '%' || :categoryId || '%')")
    suspend fun withCategory(categoryId: String): List<GarmentEntity>

    @Query("UPDATE garments SET locationId = NULL, updatedAt = :now WHERE locationId = :locationId")
    suspend fun clearLocation(locationId: String, now: Long)

    @Query("SELECT * FROM garments WHERE deletedAt IS NULL AND styleIds LIKE '%' || :styleId || '%'")
    suspend fun withStyle(styleId: String): List<GarmentEntity>
}
