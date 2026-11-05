package io.github.nix18.wardrobe.data.pose

import android.graphics.Bitmap
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.core.domain.PosePresets
import io.github.nix18.wardrobe.core.domain.toGuide
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.PoseGuide
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.PoseTemplate
import io.github.nix18.wardrobe.data.db.PoseTemplateDao
import io.github.nix18.wardrobe.data.db.toDomain
import io.github.nix18.wardrobe.data.db.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** 试穿动作：内置动作 + 用户从照片生成的模板（模板参与同步） */
@Singleton
class PoseRepository @Inject constructor(private val dao: PoseTemplateDao, private val imageStore: ImageStore) {

    val templates: Flow<List<PoseTemplate>> = dao.observeAll().map { list -> list.mapNotNull { it.toDomain() } }

    /** 可选的全部动作：内置在前，用户模板在后 */
    val guides: Flow<List<PoseGuide>> = templates.map { list -> PosePresets.all + list.map { it.toGuide() } }

    suspend fun guide(id: String?): PoseGuide? {
        if (id == null) return null
        return PosePresets.get(id) ?: dao.get(id)?.toDomain()?.toGuide()
    }

    suspend fun create(name: String, description: String, skeleton: PoseSkeleton, photo: Bitmap? = null, mirrored: Boolean = false): PoseTemplate {
        val source = photo?.let { imageStore.savePosePhoto(it).fileName }
        val now = System.currentTimeMillis()
        val template = PoseTemplate(
            id = Ids.newId(),
            name = name.trim().ifEmpty { "我的动作" },
            description = description.trim(),
            skeleton = skeleton,
            sourceImage = source,
            sourceMirrored = mirrored,
            createdAt = now,
            updatedAt = now,
        )
        try {
            dao.upsert(template.toEntity())
            return template
        } catch (e: Exception) {
            imageStore.deleteWithThumbs(listOfNotNull(source))
            throw e
        }
    }

    suspend fun update(id: String, name: String, description: String) {
        val current = dao.get(id)?.toDomain() ?: return
        dao.upsert(
            current.copy(
                name = name.trim().ifEmpty { current.name },
                description = description.trim(),
                updatedAt = System.currentTimeMillis(),
            ).toEntity(),
        )
    }

    /** 左右翻转模板（修正镜像照片生成的左右颠倒） */
    suspend fun mirror(id: String) {
        val current = dao.get(id)?.toDomain() ?: return
        dao.upsert(current.mirrored().copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun delete(id: String) {
        val source = dao.get(id)?.sourceImage
        dao.softDelete(id, System.currentTimeMillis())
        imageStore.deleteWithThumbs(listOfNotNull(source))
    }
}
