package io.github.nix18.wardrobe.ui.navigation

import kotlinx.serialization.Serializable

/*
 * 类型安全的导航路由（Navigation Compose 2.8+）。
 * 参数尽量只传 id，具体数据由目标页的 ViewModel 从仓库读取。
 */

// 底部导航的四个顶级页面
@Serializable data object WardrobeRoute

/** 搜索页；[tab] 为 1 时直接打开“以图查重”（抽屉、“我的”页的入口） */
@Serializable data class SearchRoute(val tab: Int = 0)

/**
 * AI 试穿。
 * @param garmentId 从衣物详情进入时预选的衣物
 * @param outfitId 从试穿记录“重新试穿”时，预选该记录的模特与衣物
 */
@Serializable data class TryOnRoute(val garmentId: String? = null, val outfitId: String? = null, val partId: String? = null)

@Serializable data object SettingsRoute

// 衣物
@Serializable data class GarmentDetailRoute(val id: String, val partId: String? = null)

/**
 * 新建/编辑衣物。
 * @param imageUris 新建时预先选择的图片（相册/相机/分享）
 * @param handoffKey 从“以图查重”带过来的识别结果（见 DraftHandoff）
 */
@Serializable data class GarmentEditRoute(
    val id: String? = null,
    val imageUris: List<String> = emptyList(),
    val handoffKey: String? = null,
)

// 模特与试穿记录
@Serializable data object BodyProfilesRoute

@Serializable data class BodyProfileEditRoute(val id: String? = null)

@Serializable data class OutfitDetailRoute(val id: String)

// 设置
@Serializable data object AiProvidersRoute

@Serializable data class AiProviderEditRoute(val id: String? = null)

@Serializable data object PromptTemplatesRoute

@Serializable data class PromptEditRoute(val family: String, val task: String)

@Serializable data object RecognitionSettingsRoute

@Serializable data class TaxonomyRoute(val kind: String)

@Serializable data object SyncSettingsRoute

@Serializable data object AiLogRoute

/**
 * 后台任务（识图打标、生图）。
 * @param tab 初始标签页，见 [TaskCenterTab]
 */
@Serializable data class TaskCenterRoute(val tab: Int = TaskCenterTab.ANALYSIS)

object TaskCenterTab {
    const val ANALYSIS = 0
    const val IMAGES = 1
}

@Serializable data object AboutRoute

@Serializable data object PrivacyPolicyRoute

@Serializable data object LicensesRoute
