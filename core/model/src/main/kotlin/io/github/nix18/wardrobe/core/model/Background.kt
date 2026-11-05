package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** 可复用的空场景。内置模板不写入数据库，用户模板与图片一起同步。 */
@Serializable
data class BackgroundTemplate(
    override val id: String,
    val name: String,
    val image: String,
    val description: String = "",
    val sourceImage: String? = null,
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
) : SyncEntity {
    val isPreset: Boolean get() = id.startsWith("background-")
    val imageFiles: List<String> get() = if (isPreset) emptyList() else listOfNotNull(image, sourceImage).distinct()
}
