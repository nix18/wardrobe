package io.github.nix18.wardrobe.data.background

import io.github.nix18.wardrobe.core.domain.BackgroundPresets
import io.github.nix18.wardrobe.core.model.BackgroundTemplate
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.data.db.BackgroundDao
import io.github.nix18.wardrobe.data.db.toDomain
import io.github.nix18.wardrobe.data.db.toEntity
import io.github.nix18.wardrobe.data.image.ImageStore
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackgroundRepository @Inject constructor(private val dao: BackgroundDao, private val images: ImageStore) {
    val templates = dao.observeAll().map { BackgroundPresets.all + it.map { row -> row.toDomain() } }
    suspend fun get(id: String?): BackgroundTemplate? = BackgroundPresets.get(id) ?: id?.let { dao.get(it)?.toDomain() }
    suspend fun create(name: String, image: String, sourceImage: String?): BackgroundTemplate {
        val now = System.currentTimeMillis()
        return BackgroundTemplate(Ids.newId(), name.trim().take(30).ifBlank { "我的背景" }, image,
            sourceImage = sourceImage, createdAt = now, updatedAt = now).also { dao.upsert(it.toEntity()) }
    }
    suspend fun rename(id: String, name: String) {
        val current = dao.get(id)?.toDomain() ?: return
        dao.upsert(current.copy(name = name.trim().take(30).ifBlank { current.name }, updatedAt = System.currentTimeMillis()).toEntity())
    }
    suspend fun delete(id: String) {
        val current = dao.get(id)?.toDomain() ?: return
        dao.softDelete(id, System.currentTimeMillis())
        images.deleteWithThumbs(current.imageFiles)
    }
}
