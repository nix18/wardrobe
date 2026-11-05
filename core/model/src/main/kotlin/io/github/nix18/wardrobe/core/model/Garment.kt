package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** 一件衣物（领域模型），图片单独建表，这里聚合在 [images] 中，按 sortOrder 排序，第一张为封面。 */
@Serializable
data class Garment(
    override val id: String,
    val name: String = "",
    /** 所属类别，可多选（如同时是“上衣”和“衬衫”）；按选择顺序，第一个为主类别 */
    val categoryIds: List<String> = emptyList(),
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
    /** AI 识别状态（批量导入时为 PENDING，由后台任务依次处理） */
    val aiStatus: AnalysisStatus = AnalysisStatus.NONE,
    val aiError: String? = null,
    /** 最近一次 AI 识别所用模型（便于追溯） */
    val analyzedBy: String? = null,
    val analyzedAt: Long? = null,
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
) : SyncEntity {
    val coverImage: GarmentImage? get() = images.minByOrNull { it.sortOrder }

    fun imageFor(part: TryOnPart): GarmentImage? =
        if (part.imageId == null) coverImage else images.firstOrNull { it.id == part.imageId }

    val primaryCategoryId: String? get() = categoryIds.firstOrNull()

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

enum class AnalysisStatus(val label: String) {
    NONE("未识别"),
    PENDING("等待识别"),
    RUNNING("识别中"),
    DONE("已识别"),
    FAILED("识别失败"),
}

/**
 * 一套搭配：所用模特、衣物，以及 AI 试穿生成的三视图（应用私有目录下的相对路径）。
 * [generatedBy] 记录生成所用的服务与模型，便于追溯。
 */
@Serializable
data class Outfit(
    override val id: String,
    val name: String,
    val bodyProfileId: String? = null,
    val garmentIds: List<String> = emptyList(),
    val note: String = "",
    val frontImage: String? = null,
    val sideImage: String? = null,
    val backImage: String? = null,
    val generatedBy: String = "",
    /** 生成时使用的动作（内置动作或用户模板的 id）；null 表示默认姿势 */
    val poseId: String? = null,
    val backgroundId: String? = null,
    /** 只穿了照片中某几类的衣物：衣物 id → 穿的试穿类别（照片里有几类衣物时）；其余衣物整件穿上 */
    val garmentParts: Map<String, List<GarmentType>> = emptyMap(),
    /** 精确选件，保留跨照片的叠穿顺序；空列表表示沿用旧版 garmentParts。 */
    val garmentSelection: List<WornGarment> = emptyList(),
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
) : SyncEntity {
    /** 试穿时穿上的衣物（按记录的顺序） */
    val worn: List<WornGarment>
        get() = garmentSelection.ifEmpty {
            garmentIds.flatMap { id -> garmentParts[id]?.map { WornGarment(id, it) } ?: listOf(WornGarment(id)) }
        }

    fun image(view: TryOnView): String? = when (view) {
        TryOnView.FRONT -> frontImage
        TryOnView.SIDE -> sideImage
        TryOnView.BACK -> backImage
    }

    fun withImage(view: TryOnView, path: String?): Outfit = when (view) {
        TryOnView.FRONT -> copy(frontImage = path)
        TryOnView.SIDE -> copy(sideImage = path)
        TryOnView.BACK -> copy(backImage = path)
    }

    /** 已生成的视图（按正、侧、背顺序） */
    val views: List<TryOnView> get() = TryOnView.entries.filter { image(it) != null }

    val imageFiles: List<String> get() = listOfNotNull(frontImage, sideImage, backImage)
}

/** 列表页使用的精简投影，避免加载全部字段 */
data class GarmentSummary(
    val id: String,
    val name: String,
    val categoryIds: List<String>,
    val locationId: String?,
    val thumbName: String?,
    val favorite: Boolean,
    val primaryColor: String?,
    val aiStatus: AnalysisStatus,
    val createdAt: Long,
    val updatedAt: Long,
    /** 封面图宽高比（宽 / 高），用于瀑布流按比例占位；未知时为 null */
    val coverAspect: Float? = null,
    /** 照片包含的各件衣物，列表明确显示多件而不是把整套当成一件。 */
    val parts: List<TryOnPart> = emptyList(),
)
