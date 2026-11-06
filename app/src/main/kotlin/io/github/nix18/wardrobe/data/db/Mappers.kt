package io.github.nix18.wardrobe.data.db

import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentImage
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.ImageSignature
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.PoseTemplate
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TaxonomyItem
import io.github.nix18.wardrobe.core.vector.VectorCodec
import io.github.nix18.wardrobe.data.AppJson

fun GarmentWithImages.toDomain(): Garment = garment.toDomain(
    images.filter { it.deletedAt == null }.sortedBy { it.sortOrder }.map { it.toDomain() },
)

/** 全部类别；旧数据只有 categoryId 时以它为准 */
val GarmentEntity.allCategoryIds: List<String> get() = categoryIds.ifEmpty { listOfNotNull(categoryId) }

fun GarmentEntity.toDomain(images: List<GarmentImage> = emptyList()) = Garment(
    id = id,
    name = name,
    categoryIds = allCategoryIds,
    styleIds = styleIds,
    locationId = locationId,
    notes = notes,
    tags = tags,
    tryOn = tryOn,
    brand = brand,
    size = size,
    price = price,
    favorite = favorite,
    images = images,
    aiStatus = aiStatus,
    aiError = aiError,
    analyzedBy = analyzedBy,
    analyzedAt = analyzedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun Garment.toEntity(searchText: String) = GarmentEntity(
    id = id,
    name = name,
    categoryId = primaryCategoryId,
    categoryIds = categoryIds,
    styleIds = styleIds,
    locationId = locationId,
    notes = notes,
    tags = tags,
    tryOn = tryOn,
    brand = brand,
    size = size,
    price = price,
    favorite = favorite,
    aiStatus = aiStatus,
    aiError = aiError,
    analyzedBy = analyzedBy,
    analyzedAt = analyzedAt,
    searchText = searchText,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun GarmentImageEntity.toDomain() = GarmentImage(
    id = id,
    garmentId = garmentId,
    fileName = fileName,
    thumbName = thumbName,
    width = width,
    height = height,
    sortOrder = sortOrder,
    signature = if (dHash != null && colorHistogram != null) {
        ImageSignature(dHash, VectorCodec.decode(colorHistogram).toList())
    } else {
        null
    },
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun GarmentImage.toEntity() = GarmentImageEntity(
    id = id,
    garmentId = garmentId,
    fileName = fileName,
    thumbName = thumbName,
    width = width,
    height = height,
    sortOrder = sortOrder,
    dHash = signature?.dHash,
    colorHistogram = signature?.colorHistogram?.let { VectorCodec.encode(it.toFloatArray()) },
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun GarmentSummaryRow.toDomain() = GarmentSummary(
    id = id,
    name = name.ifBlank {
        (tags[TagDimension.COLOR].firstOrNull().orEmpty() + tags[TagDimension.CATEGORY].firstOrNull().orEmpty())
            .ifBlank { "未命名衣物" }
    },
    categoryIds = categoryIds.ifEmpty { listOfNotNull(categoryId) },
    locationId = locationId,
    thumbName = thumbName,
    favorite = favorite,
    primaryColor = tags[TagDimension.COLOR].firstOrNull(),
    aiStatus = aiStatus,
    createdAt = createdAt,
    updatedAt = updatedAt,
    coverAspect = aspectOf(coverWidth, coverHeight),
    parts = tryOn.identifiedParts,
)

/** 宽高比（宽 / 高）；尺寸未知时为 null */
fun aspectOf(width: Int?, height: Int?): Float? =
    if (width != null && height != null && width > 0 && height > 0) width.toFloat() / height else null

fun TaxonomyEntity.toDomain() = TaxonomyItem(
    id = id,
    kind = kind,
    name = name,
    note = note,
    garmentType = garmentType,
    parentId = parentId,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun TaxonomyItem.toEntity() = TaxonomyEntity(
    id = id,
    kind = kind,
    name = name,
    note = note,
    garmentType = garmentType,
    parentId = parentId,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun BodyProfileEntity.toDomain() = BodyProfile(
    id = id,
    name = name,
    gender = gender,
    heightCm = heightCm,
    weightKg = weightKg,
    bustCm = bustCm,
    waistCm = waistCm,
    hipCm = hipCm,
    shoulderCm = shoulderCm,
    inseamCm = inseamCm,
    skinColor = skinColor,
    isDefault = isDefault,
    appearance = appearance,
    sourceImage = sourceImage,
    frontImage = frontImage,
    sideImage = sideImage,
    backImage = backImage,
    headImage = headImage,
    look = look,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun BodyProfile.toEntity() = BodyProfileEntity(
    id = id,
    name = name,
    gender = gender,
    heightCm = heightCm,
    weightKg = weightKg,
    bustCm = bustCm,
    waistCm = waistCm,
    hipCm = hipCm,
    shoulderCm = shoulderCm,
    inseamCm = inseamCm,
    skinColor = skinColor,
    isDefault = isDefault,
    appearance = appearance,
    sourceImage = sourceImage,
    frontImage = frontImage,
    sideImage = sideImage,
    backImage = backImage,
    headImage = headImage,
    look = look,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun OutfitEntity.toDomain() = Outfit(
    id = id,
    name = name,
    bodyProfileId = bodyProfileId,
    garmentIds = garmentIds,
    note = note,
    frontImage = frontImage,
    sideImage = sideImage,
    backImage = backImage,
    generatedBy = generatedBy,
    poseId = poseId,
    backgroundId = backgroundId,
    garmentParts = garmentParts,
    garmentSelection = garmentSelection,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun Outfit.toEntity() = OutfitEntity(
    id = id,
    name = name,
    bodyProfileId = bodyProfileId,
    garmentIds = garmentIds,
    note = note,
    frontImage = frontImage,
    sideImage = sideImage,
    backImage = backImage,
    generatedBy = generatedBy,
    poseId = poseId,
    backgroundId = backgroundId,
    garmentParts = garmentParts,
    garmentSelection = garmentSelection,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

/** 骨骼数据无法解析（如更新版本写入的格式）时返回 null */
fun PoseTemplateEntity.toDomain(): PoseTemplate? = runCatching {
    PoseTemplate(
        id = id,
        name = name,
        description = description,
        skeleton = AppJson.decodeFromString(PoseSkeleton.serializer(), skeleton),
        sourceImage = sourceImage,
        sourceMirrored = sourceMirrored,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )
}.getOrNull()

fun PoseTemplate.toEntity() = PoseTemplateEntity(
    id = id,
    name = name,
    description = description,
    skeleton = AppJson.encodeToString(PoseSkeleton.serializer(), skeleton),
    sourceImage = sourceImage,
    sourceMirrored = sourceMirrored,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)
