package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** 一件衣物（领域模型），图片单独建表，这里聚合在 [images] 中，按 sortOrder 排序，第一张为封面。 */
@Serializable
data class Garment(
    override val id: String,
    val name: String = "",
    val categoryId: String? = null,
    val styleIds: List<String> = emptyList(),
    val locationId: String? = null,
    val notes: String = "",
    val tags: GarmentTags = GarmentTags(),
    val tryOn: TryOnSpec = TryOnSpec(),
    val brand: String = "",
    val size: String = "",
    val price: Double? = null,
    val favorite: Boolean = false,
    val images: List<GarmentImage> = emptyList(),
    /** 最近一次 AI 识别所用模型（便于追溯） */
    val analyzedBy: String? = null,
    val analyzedAt: Long? = null,
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
) : SyncEntity {
    val coverImage: GarmentImage? get() = images.minByOrNull { it.sortOrder }

    val displayName: String
        get() = name.ifBlank {
            tags[TagDimension.COLOR].firstOrNull().orEmpty() + tags[TagDimension.CATEGORY].firstOrNull().orEmpty()
        }.ifBlank { "未命名衣物" }
}

/**
 * 衣物图片。文件存放在应用私有目录，[fileName] / [thumbName] 是相对路径（如 images/xxx.jpg），
 * 同步时也作为远端 blob 名称使用，因此不能包含设备相关的绝对路径。
 */
@Serializable
data class GarmentImage(
    override val id: String,
    val garmentId: String,
    val fileName: String,
    val thumbName: String,
    val width: Int,
    val height: Int,
    val sortOrder: Int = 0,
    val signature: ImageSignature? = null,
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
) : SyncEntity

/**
 * 轻量的图像指纹：
 * - [dHash]：64 位差值哈希，判断“几乎同一张照片”；
 * - [colorHistogram]：中心区域 4x4x4 RGB 直方图（64 维，和为 1），粗略衡量颜色相似度。
 * 它们只是查重的辅助信号，最终一致性由多模态模型成对比对确定。
 */
@Serializable
data class ImageSignature(
    val dHash: Long,
    val colorHistogram: List<Float>,
)

/** 列表页使用的精简投影，避免加载全部字段 */
data class GarmentSummary(
    val id: String,
    val name: String,
    val categoryId: String?,
    val locationId: String?,
    val thumbName: String?,
    val favorite: Boolean,
    val primaryColor: String?,
    val createdAt: Long,
    val updatedAt: Long,
)
