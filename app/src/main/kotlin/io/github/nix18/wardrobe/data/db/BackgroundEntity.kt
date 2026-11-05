package io.github.nix18.wardrobe.data.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import io.github.nix18.wardrobe.core.model.BackgroundTemplate
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "background_templates")
data class BackgroundEntity(
    @PrimaryKey val id: String,
    val name: String,
    val image: String,
    val description: String,
    val sourceImage: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
)
fun BackgroundEntity.toDomain() = BackgroundTemplate(id, name, image, description, sourceImage, createdAt, updatedAt, deletedAt)
fun BackgroundTemplate.toEntity() = BackgroundEntity(id, name, image, description, sourceImage, createdAt, updatedAt, deletedAt)

@Dao
interface BackgroundDao {
    @Query("SELECT * FROM background_templates WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BackgroundEntity>>
    @Query("SELECT * FROM background_templates WHERE id = :id AND deletedAt IS NULL")
    suspend fun get(id: String): BackgroundEntity?
    @Query("SELECT * FROM background_templates")
    suspend fun getAllIncludingDeleted(): List<BackgroundEntity>
    @Upsert suspend fun upsert(entity: BackgroundEntity)
    @Upsert suspend fun upsertAll(entities: List<BackgroundEntity>)
    @Query("UPDATE background_templates SET deletedAt = :now, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}
