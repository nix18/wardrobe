package io.github.nix18.wardrobe.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.AuthStyle
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodySide
import io.github.nix18.wardrobe.core.model.CategoryCatalog
import io.github.nix18.wardrobe.core.model.DefaultTaxonomy
import io.github.nix18.wardrobe.core.model.Expression
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.Makeup
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PhotoStyle
import io.github.nix18.wardrobe.core.model.Retouch
import io.github.nix18.wardrobe.core.model.SyncBackendType
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TaxonomyItem
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.settings.ThemeMode
import io.github.nix18.wardrobe.ui.wardrobe.WardrobeSort

@Composable
fun TryOnSlot.localizedLabel(): String = stringResource(when (this) {
    TryOnSlot.TOP -> R.string.tryon_slot_top
    TryOnSlot.OUTER -> R.string.tryon_slot_outer
    TryOnSlot.BOTTOM -> R.string.tryon_slot_bottom
    TryOnSlot.DRESS -> R.string.tryon_slot_dress
    TryOnSlot.SHOES -> R.string.tryon_slot_shoes
    TryOnSlot.HAT -> R.string.tryon_slot_hat
    TryOnSlot.ACCESSORY -> R.string.tryon_slot_accessory
    TryOnSlot.NONE -> R.string.tryon_slot_none
})

@Composable
fun GarmentType.localizedLabel(): String = stringResource(when (this) {
    GarmentType.AUTO -> R.string.garment_type_auto
    GarmentType.TOP -> R.string.garment_type_top
    GarmentType.OUTERWEAR -> R.string.garment_type_outerwear
    GarmentType.DRESS -> R.string.garment_type_dress
    GarmentType.SKIRT -> R.string.garment_type_skirt
    GarmentType.PANTS -> R.string.garment_type_pants
    GarmentType.SHORTS -> R.string.garment_type_shorts
    GarmentType.SHOES -> R.string.garment_type_shoes
    GarmentType.HAT -> R.string.garment_type_hat
    GarmentType.ACCESSORY -> R.string.garment_type_accessory
    GarmentType.NONE -> R.string.garment_type_none
})

@Composable
fun AnalysisStatus.localizedLabel(): String = stringResource(when (this) {
    AnalysisStatus.NONE -> R.string.analysis_status_none
    AnalysisStatus.PENDING -> R.string.analysis_status_pending
    AnalysisStatus.RUNNING -> R.string.analysis_status_running
    AnalysisStatus.DONE -> R.string.analysis_status_done
    AnalysisStatus.FAILED -> R.string.analysis_status_failed
})

@Composable
fun BodyGender.localizedLabel(): String = stringResource(when (this) {
    BodyGender.FEMALE -> R.string.body_gender_female
    BodyGender.MALE -> R.string.body_gender_male
    BodyGender.NEUTRAL -> R.string.body_gender_neutral
})

@Composable
fun BodySide.localizedLabel(): String = stringResource(when (this) {
    BodySide.UNKNOWN -> R.string.body_side_unknown
    BodySide.CENTER -> R.string.body_side_center
    BodySide.LEFT -> R.string.body_side_left
    BodySide.RIGHT -> R.string.body_side_right
    BodySide.BOTH -> R.string.body_side_both
})

@Composable
fun TaxonomyKind.localizedLabel(): String = stringResource(when (this) {
    TaxonomyKind.CATEGORY -> R.string.taxonomy_kind_category
    TaxonomyKind.STYLE -> R.string.taxonomy_kind_style
    TaxonomyKind.LOCATION -> R.string.taxonomy_kind_location
})

@Composable
fun TagDimension.localizedLabel(): String = stringResource(when (this) {
    TagDimension.CATEGORY -> R.string.tag_dimension_category
    TagDimension.COLOR -> R.string.tag_dimension_color
    TagDimension.PATTERN -> R.string.tag_dimension_pattern
    TagDimension.MATERIAL -> R.string.tag_dimension_material
    TagDimension.STYLE -> R.string.tag_dimension_style
    TagDimension.SEASON -> R.string.tag_dimension_season
    TagDimension.OCCASION -> R.string.tag_dimension_occasion
    TagDimension.FIT -> R.string.tag_dimension_fit
    TagDimension.LENGTH -> R.string.tag_dimension_length
    TagDimension.NECKLINE -> R.string.tag_dimension_neckline
    TagDimension.SLEEVE -> R.string.tag_dimension_sleeve
    TagDimension.THICKNESS -> R.string.tag_dimension_thickness
    TagDimension.DETAILS -> R.string.tag_dimension_details
    TagDimension.BRAND -> R.string.tag_dimension_brand
    TagDimension.KEYWORDS -> R.string.tag_dimension_keywords
})

@Composable
fun Makeup.localizedLabel(): String = stringResource(when (this) {
    Makeup.SWEET -> R.string.look_makeup_option_sweet
    Makeup.BARE -> R.string.look_makeup_option_bare
    Makeup.NATURAL -> R.string.look_makeup_option_natural
    Makeup.REFINED -> R.string.look_makeup_option_refined
    Makeup.GLOW -> R.string.look_makeup_option_glow
    Makeup.SOFT -> R.string.look_makeup_option_soft
})

@Composable
fun Retouch.localizedLabel(): String = stringResource(when (this) {
    Retouch.NONE -> R.string.look_retouch_option_none
    Retouch.LIGHT -> R.string.look_retouch_option_light
    Retouch.STRONG -> R.string.look_retouch_option_strong
})

@Composable
fun Expression.localizedLabel(): String = stringResource(when (this) {
    Expression.RELAXED -> R.string.look_expression_option_relaxed
    Expression.SMILE -> R.string.look_expression_option_smile
    Expression.SWEET -> R.string.look_expression_option_sweet
    Expression.COOL -> R.string.look_expression_option_cool
    Expression.PLAYFUL -> R.string.look_expression_option_playful
})

@Composable
fun PhotoStyle.localizedLabel(): String = stringResource(when (this) {
    PhotoStyle.DREAMY -> R.string.look_style_option_dreamy
    PhotoStyle.CATALOG -> R.string.look_style_option_catalog
    PhotoStyle.EDITORIAL -> R.string.look_style_option_editorial
    PhotoStyle.FRESH -> R.string.look_style_option_fresh
    PhotoStyle.KOREAN -> R.string.look_style_option_korean
})

@Composable
fun SyncBackendType.localizedLabel(): String = stringResource(when (this) {
    SyncBackendType.NONE -> R.string.sync_backend_none
    SyncBackendType.WEBDAV -> R.string.sync_backend_webdav
    SyncBackendType.FTP -> R.string.sync_backend_ftp
    SyncBackendType.GOOGLE_DRIVE -> R.string.sync_backend_google_drive
})

@Composable
fun AiTask.localizedLabel(): String = stringResource(when (this) {
    AiTask.ANALYZE -> R.string.ai_task_analyze
    AiTask.COMPARE -> R.string.ai_task_compare
    AiTask.PARSE_QUERY -> R.string.ai_task_parse_query
    AiTask.TRY_ON -> R.string.ai_task_try_on
    AiTask.MODEL_CREATE -> R.string.ai_task_model_create
    AiTask.MODEL_CLEANUP -> R.string.ai_task_model_cleanup
})

@Composable
fun ModelFamily.localizedLabel(): String = stringResource(when (this) {
    ModelFamily.GPT -> R.string.model_family_gpt
    ModelFamily.CLAUDE -> R.string.model_family_claude
    ModelFamily.GEMINI -> R.string.model_family_gemini
    ModelFamily.DEEPSEEK -> R.string.model_family_deepseek
    ModelFamily.QWEN -> R.string.model_family_qwen
    ModelFamily.GLM -> R.string.model_family_glm
    ModelFamily.DOUBAO -> R.string.model_family_doubao
    ModelFamily.KIMI -> R.string.model_family_kimi
    ModelFamily.OPEN_SOURCE -> R.string.model_family_open_source
    ModelFamily.GENERIC -> R.string.model_family_generic
})

@Composable
fun AuthStyle.localizedLabel(): String = stringResource(when (this) {
    AuthStyle.AUTO -> R.string.auth_style_auto
    AuthStyle.BEARER -> R.string.auth_style_bearer
    AuthStyle.X_API_KEY -> R.string.auth_style_x_api_key
    AuthStyle.API_KEY_HEADER -> R.string.auth_style_api_key_header
    AuthStyle.NONE -> R.string.auth_style_none
})

@Composable
fun WardrobeSort.localizedLabel(): String = stringResource(when (this) {
    WardrobeSort.NEWEST -> R.string.wardrobe_sort_option_newest
    WardrobeSort.OLDEST -> R.string.wardrobe_sort_option_oldest
    WardrobeSort.RECENTLY_EDITED -> R.string.wardrobe_sort_option_recently_edited
    WardrobeSort.NAME -> R.string.wardrobe_sort_option_name
})

@Composable
fun ThemeMode.localizedLabel(): String = stringResource(when (this) {
    ThemeMode.SYSTEM -> R.string.theme_mode_system
    ThemeMode.LIGHT -> R.string.theme_mode_light
    ThemeMode.DARK -> R.string.theme_mode_dark
})

// The stable IDs are shared by sync and search. User-renamed items keep their saved names.
private val defaultNames = DefaultTaxonomy.all(0).associate { it.id to it.name }

@Composable
fun TaxonomyItem.localizedName(): String {
    if (name != defaultNames[id]) return name
    val label = when (id) {
        "cat-top" -> R.string.builtin_cat_top
        "cat-shirt" -> R.string.builtin_cat_shirt
        "cat-knit" -> R.string.builtin_cat_knit
        "cat-hoodie" -> R.string.builtin_cat_hoodie
        "cat-outer" -> R.string.builtin_cat_outer
        "cat-pants" -> R.string.builtin_cat_pants
        "cat-shorts" -> R.string.builtin_cat_shorts
        "cat-skirt" -> R.string.builtin_cat_skirt
        "cat-dress" -> R.string.builtin_cat_dress
        "cat-shoes" -> R.string.builtin_cat_shoes
        "cat-hat" -> R.string.builtin_cat_hat
        "cat-bag" -> R.string.builtin_cat_bag
        "cat-accessory" -> R.string.builtin_cat_accessory
        "cat-home" -> R.string.builtin_cat_home
        "style-avantgarde" -> R.string.builtin_style_avantgarde
        "style-dark" -> R.string.builtin_style_dark
        "style-techwear" -> R.string.builtin_style_techwear
        "style-neutral" -> R.string.builtin_style_neutral
        "style-japanese" -> R.string.builtin_style_japanese
        "style-french" -> R.string.builtin_style_french
        "cat-headband" -> R.string.builtin_cat_headband
        "cat-hairclip" -> R.string.builtin_cat_hairclip
        "cat-hairtie" -> R.string.builtin_cat_hairtie
        "cat-hair" -> R.string.builtin_cat_hair
        "cat-socks" -> R.string.builtin_cat_socks
        "cat-legwarmers" -> R.string.builtin_cat_legwarmers
        "cat-necklace" -> R.string.builtin_cat_necklace
        "cat-earrings" -> R.string.builtin_cat_earrings
        "cat-bracelet" -> R.string.builtin_cat_bracelet
        "cat-belt" -> R.string.builtin_cat_belt
        "cat-scarf" -> R.string.builtin_cat_scarf
        "cat-unclassified" -> R.string.builtin_cat_unclassified
        "style-casual" -> R.string.builtin_style_casual
        "style-commute" -> R.string.builtin_style_commute
        "style-minimal" -> R.string.builtin_style_minimal
        "style-sport" -> R.string.builtin_style_sport
        "style-street" -> R.string.builtin_style_street
        "style-vintage" -> R.string.builtin_style_vintage
        "style-elegant" -> R.string.builtin_style_elegant
        "style-sweet" -> R.string.builtin_style_sweet
        "style-preppy" -> R.string.builtin_style_preppy
        "style-business" -> R.string.builtin_style_business
        "style-outdoor" -> R.string.builtin_style_outdoor
        "style-vacation" -> R.string.builtin_style_vacation
        "loc-wardrobe-hang" -> R.string.builtin_loc_wardrobe_hang
        "loc-wardrobe-drawer" -> R.string.builtin_loc_wardrobe_drawer
        "loc-shoe-cabinet" -> R.string.builtin_loc_shoe_cabinet
        "loc-storage-box" -> R.string.builtin_loc_storage_box
        "loc-off-season" -> R.string.builtin_loc_off_season
        else -> return name
    }
    return stringResource(label)
}

@Composable
fun TaxonomySnapshot.localizedName(id: String?): String? = item(id)?.localizedName()

@Composable
fun TaxonomySnapshot.localizedNames(ids: List<String>): List<String> =
    ids.mapNotNull { localizedName(it) }

/**
 * 生成卡片/列表展示的分类文案：
 * - 未筛选分类时：仅展示直接生效分类（不重复堆叠“包袋/配饰”等冗余父级）；
 * - 筛选某分类时：始终以当前筛选分类领衔（如多分类穿搭筛选“半身裙”时显示“半身裙/衬衫”，父类“上衣”命中“衬衫”时显示“上衣 · 衬衫”）。
 */
@Composable
fun TaxonomySnapshot.localizedCategorySummary(
    summary: io.github.nix18.wardrobe.core.model.GarmentSummary,
    selectedCategoryId: String? = null,
): String? {
    val direct = directCategoryIds(summary)
    if (direct.isEmpty()) return null
    if (selectedCategoryId == null) {
        return localizedNames(direct).joinToString("/").ifEmpty { null }
    }
    if (selectedCategoryId in direct) {
        val ordered = listOf(selectedCategoryId) + direct.filterNot { it == selectedCategoryId }
        return localizedNames(ordered).joinToString("/").ifEmpty { null }
    }
    val matchingLeaves = direct.filter { catalog.matches(it, setOf(selectedCategoryId)) }
    val otherLeaves = direct.filterNot { it in matchingLeaves }
    val selectedLabel = localizedName(selectedCategoryId)
    val leafLabels = localizedNames(matchingLeaves + otherLeaves).joinToString("/")
    return when {
        selectedLabel != null && leafLabels.isNotEmpty() -> "$selectedLabel · $leafLabels"
        selectedLabel != null -> selectedLabel
        else -> leafLabels.ifEmpty { null }
    }
}

@Composable
fun CategoryCatalog.localizedName(id: String?): String =
    get(id)?.localizedName() ?: stringResource(R.string.builtin_cat_unclassified)
