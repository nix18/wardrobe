package io.github.nix18.wardrobe.data.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.AuthStyle
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.core.model.TryOnSpec
import io.github.nix18.wardrobe.core.model.WornGarment

/*
 * 数据库实体。约定：
 * - 主键为 UUID 字符串，便于多设备同步；
 * - updatedAt 每次修改刷新，deletedAt 为软删除墓碑（同步需要），查询时过滤；
 * - 复杂字段（标签、试穿参数、列表）以 JSON 文本存储，见 Converters。
 */

@Entity(
    tableName = "garments",
    indices = [Index("categoryId"), Index("locationId"), Index("updatedAt"), Index("deletedAt")],
)
data class GarmentEntity(
    @PrimaryKey val id: String,
    val name: String,
    /** 主类别（= categoryIds 的第一个），保留以兼容旧数据与查询 */
    val categoryId: String?,
    /** 全部类别（可多选，按选择顺序）；数据库版本 5 加入 */
    val categoryIds: List<String>,
    val styleIds: List<String>,
    val locationId: String?,
    val notes: String,
    val tags: GarmentTags,
    val tryOn: TryOnSpec,
    val brand: String,
    val size: String,
    val price: Double?,
    val favorite: Boolean,
    val aiStatus: AnalysisStatus,
    val aiError: String?,
    val analyzedBy: String?,
    val analyzedAt: Long?,
    /** 规范化后的可检索文本（名称、标签、备注），用于关键词匹配 */
    val searchText: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
)

@Entity(
    tableName = "garment_images",
    indices = [Index("garmentId"), Index("deletedAt")],
)
data class GarmentImageEntity(
    @PrimaryKey val id: String,
    val garmentId: String,
    val fileName: String,
    val thumbName: String,
    val width: Int,
    val height: Int,
    val sortOrder: Int,
    val dHash: Long?,
    /** 64 维颜色直方图（float32 小端序） */
    val colorHistogram: ByteArray?,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
) {
    // ByteArray 字段需要自定义 equals/hashCode，否则 data class 比较的是引用
    override fun equals(other: Any?): Boolean =
        other is GarmentImageEntity && other.id == id && other.updatedAt == updatedAt && other.deletedAt == deletedAt &&
            other.sortOrder == sortOrder && other.fileName == fileName

    override fun hashCode(): Int = id.hashCode() * 31 + updatedAt.hashCode()
}

data class GarmentWithImages(
    @Embedded val garment: GarmentEntity,
    @Relation(parentColumn = "id", entityColumn = "garmentId")
    val images: List<GarmentImageEntity>,
)

/** 列表投影（含封面缩略图） */
data class GarmentSummaryRow(
    val id: String,
    val name: String,
    val categoryId: String?,
    val categoryIds: List<String>,
    val locationId: String?,
    val favorite: Boolean,
    val tags: GarmentTags,
    val aiStatus: AnalysisStatus,
    val thumbName: String?,
    val createdAt: Long,
    val updatedAt: Long,
    /** 封面图原图尺寸（瀑布流占位用） */
    val coverWidth: Int? = null,
    val coverHeight: Int? = null,
    val tryOn: TryOnSpec = TryOnSpec(),
)

/** 识图任务列表的一行 */
data class AnalysisTaskRow(
    val id: String,
    val name: String,
    val tags: GarmentTags,
    val aiStatus: AnalysisStatus,
    val aiError: String?,
    val createdAt: Long,
    val thumbName: String?,
)

@Entity(
    tableName = "taxonomy",
    indices = [Index(value = ["kind", "sortOrder"]), Index("deletedAt")],
)
data class TaxonomyEntity(
    @PrimaryKey val id: String,
    val kind: TaxonomyKind,
    val name: String,
    val note: String,
    val garmentType: GarmentType,
    val parentId: String? = null,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
)

@Entity(tableName = "body_profiles")
data class BodyProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val gender: BodyGender,
    val heightCm: Float,
    val weightKg: Float,
    val bustCm: Float,
    val waistCm: Float,
    val hipCm: Float,
    val shoulderCm: Float,
    val inseamCm: Float,
    val skinColor: Long,
    val isDefault: Boolean,
    // 以下字段在数据库版本 2 加入（AI 试穿的模特底图）
    val appearance: String,
    val sourceImage: String?,
    val frontImage: String?,
    val sideImage: String?,
    val backImage: String?,
    /** 数据库版本 7 加入：头肩特写与默认外观（JSON） */
    val headImage: String?,
    val look: ModelLook,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
)

@Entity(tableName = "outfits")
data class OutfitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val bodyProfileId: String?,
    val garmentIds: List<String>,
    val note: String,
    // 以下字段在数据库版本 2 加入（AI 试穿生成的三视图）
    val frontImage: String?,
    val sideImage: String?,
    val backImage: String?,
    val generatedBy: String,
    /** 数据库版本 6 加入 */
    val poseId: String?,
    val backgroundId: String? = null,
    /** 只穿了照片中某几类的衣物：衣物 id → 试穿类别（数据库版本 8 加入） */
    val garmentParts: Map<String, List<GarmentType>>,
    @ColumnInfo(defaultValue = "'[]'") val garmentSelection: List<WornGarment> = emptyList(),
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
)

/** 用户从照片生成的动作模板；骨骼以 JSON 保存（数据库版本 6 加入） */
@Entity(tableName = "pose_templates")
data class PoseTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val skeleton: String,
    val sourceImage: String? = null,
    @ColumnInfo(defaultValue = "0") val sourceMirrored: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
)

/** AI 服务配置；参与同步，但 API Key 以 Android Keystore 加密后只保存在本机（不参与同步） */
@Entity(tableName = "ai_providers")
data class AiProviderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val apiFormat: ApiFormat,
    val baseUrl: String,
    val apiKeyEncrypted: String,
    val model: String,
    val family: ModelFamily?,
    val temperature: Double?,
    val maxTokens: Int?,
    val jsonMode: Boolean,
    val supportsVision: Boolean,
    val authStyle: AuthStyle,
    val extraHeaders: Map<String, String>,
    val extraBody: String,
    val timeoutSeconds: Int,
    val imageMaxSide: Int,
    // 以下字段在数据库版本 3 加入（并发与重试）
    val maxConcurrency: Int,
    val maxRetries: Int?,
    val retryOnTimeout: Boolean?,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long,
    /** 删除时间（墓碑，用于同步删除）；数据库版本 4 加入 */
    val deletedAt: Long? = null,
)

/** 用户修改过的提示词模板（按模型家族 × 任务）；恢复默认时标记删除，以便同步到其他设备 */
@Entity(tableName = "prompt_overrides", primaryKeys = ["family", "task"])
data class PromptOverrideEntity(
    val family: ModelFamily,
    val task: AiTask,
    val system: String,
    val user: String,
    val updatedAt: Long,
    /** 数据库版本 4 加入 */
    val deletedAt: Long? = null,
)

/** 衣物的标签向量（本地向量库的持久层） */
@Entity(tableName = "garment_vectors", indices = [Index("embedderId")])
data class GarmentVectorEntity(
    @PrimaryKey val garmentId: String,
    val embedderId: String,
    val dimension: Int,
    val data: ByteArray,
    val fingerprint: Long,
    val updatedAt: Long,
) {
    override fun equals(other: Any?): Boolean =
        other is GarmentVectorEntity && other.garmentId == garmentId && other.fingerprint == fingerprint && other.embedderId == embedderId

    override fun hashCode(): Int = garmentId.hashCode() * 31 + fingerprint.hashCode()
}
