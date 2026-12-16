package io.github.nix18.wardrobe.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.github.nix18.wardrobe.ui.TopLevelDestination
import io.github.nix18.wardrobe.ui.garment.GarmentDetailScreen
import io.github.nix18.wardrobe.ui.garment.GarmentEditScreen
import io.github.nix18.wardrobe.ui.search.SearchScreen
import io.github.nix18.wardrobe.ui.settings.AboutScreen
import io.github.nix18.wardrobe.ui.settings.AiLogScreen
import io.github.nix18.wardrobe.ui.settings.LicensesScreen
import io.github.nix18.wardrobe.ui.settings.PrivacyPolicyScreen
import io.github.nix18.wardrobe.ui.settings.RecognitionSettingsScreen
import io.github.nix18.wardrobe.ui.settings.SettingsScreen
import io.github.nix18.wardrobe.ui.settings.SyncSettingsScreen
import io.github.nix18.wardrobe.ui.settings.TaxonomyScreen
import io.github.nix18.wardrobe.ui.settings.ai.AiProviderEditScreen
import io.github.nix18.wardrobe.ui.settings.ai.AiProvidersScreen
import io.github.nix18.wardrobe.ui.settings.prompt.PromptEditScreen
import io.github.nix18.wardrobe.ui.settings.prompt.PromptTemplatesScreen
import io.github.nix18.wardrobe.ui.tasks.TaskCenterScreen
import io.github.nix18.wardrobe.ui.tryon.BodyProfileEditScreen
import io.github.nix18.wardrobe.ui.tryon.BodyProfilesScreen
import io.github.nix18.wardrobe.ui.tryon.OutfitDetailScreen
import io.github.nix18.wardrobe.ui.tryon.TryOnScreen
import io.github.nix18.wardrobe.ui.wardrobe.WardrobeScreen

/** 应用的全部导航目的地。页面只通过回调声明“想去哪”，具体跳转方式集中在这里。 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenDedupe: () -> Unit,
    modifier: Modifier = Modifier,
    /** 顶级页面底部的底栏：放在各页面里，二级页面推入时整页盖住底栏（不再让底栏突然消失、内容区高度跳变） */
    bottomBar: @Composable (TopLevelDestination) -> Unit = {},
) {
    val back: () -> Unit = { navController.popBackStack() }
    val openGarment: (String) -> Unit = { navController.navigate(GarmentDetailRoute(it)) }
    val openAiSettings: () -> Unit = { navController.navigate(AiProvidersRoute) }
    val openTasks: (Int) -> Unit = { tab -> navController.navigate(TaskCenterRoute(tab)) { launchSingleTop = true } }
    // 切到“试穿”页并预选衣物；不恢复旧的试穿页状态，保证参数生效
    val openTryOn: (TryOnRoute) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = WardrobeRoute,
        modifier = modifier,
        // 底栏切换（顶级页面之间）不做动画；进入二级页面从右侧推入，返回时反向（支持预测性返回手势）
        enterTransition = { if (isTabSwitch()) EnterTransition.None else PushEnter },
        exitTransition = { if (isTabSwitch()) ExitTransition.None else PushExit },
        popEnterTransition = { if (isTabSwitch()) EnterTransition.None else PopEnter },
        popExitTransition = { if (isTabSwitch()) ExitTransition.None else PopExit },
        // 侧滑返回手势：导航库默认把页面缩小到 70% 并淡出，这里改成与点返回相同的推出，页面跟手向右滑走
        predictivePopEnterTransition = { if (isTabSwitch()) EnterTransition.None else GesturePopEnter },
        predictivePopExitTransition = { if (isTabSwitch()) ExitTransition.None else GesturePopExit },
    ) {
        // ---- 顶级页面
        composable<WardrobeRoute> {
            TopLevelPage(TopLevelDestination.WARDROBE, bottomBar) {
                WardrobeScreen(
                    onOpenGarment = openGarment,
                    onOpenPiece = { id, partId -> navController.navigate(GarmentDetailRoute(id, partId)) },
                    onAddWithImages = { uris -> navController.navigate(GarmentEditRoute(imageUris = uris)) },
                    onOpenSearch = { onNavigateTopLevel(TopLevelDestination.SEARCH) },
                    onOpenAiSettings = openAiSettings,
                    onOpenTasks = { openTasks(TaskCenterTab.ANALYSIS) },
                    onOpenDrawer = onOpenDrawer,
                    onOpenTryOn = { onNavigateTopLevel(TopLevelDestination.TRY_ON) },
                )
            }
        }
        composable<SearchRoute> { entry ->
            TopLevelPage(TopLevelDestination.SEARCH, bottomBar) {
                SearchScreen(
                    initialTab = entry.toRoute<SearchRoute>().tab,
                    onOpenPiece = { id, partId -> navController.navigate(GarmentDetailRoute(id, partId)) },
                    onOpenGarment = openGarment,
                    onCreateFromImage = { uri, handoffKey ->
                        navController.navigate(GarmentEditRoute(imageUris = listOf(uri), handoffKey = handoffKey))
                    },
                    onOpenAiSettings = openAiSettings,
                )
            }
        }
        composable<TryOnRoute> {
            TopLevelPage(TopLevelDestination.TRY_ON, bottomBar) {
                TryOnScreen(
                    onManageModels = { navController.navigate(BodyProfilesRoute) },
                    onEditModel = { id -> navController.navigate(BodyProfileEditRoute(id)) },
                    onOpenOutfit = { id -> navController.navigate(OutfitDetailRoute(id)) },
                    onOpenWardrobe = { onNavigateTopLevel(TopLevelDestination.WARDROBE) },
                    onOpenAiSettings = openAiSettings,
                    onOpenTasks = { openTasks(TaskCenterTab.IMAGES) },
                    onOpenGarment = openGarment,
                    onOpenPiece = { id, partId -> navController.navigate(GarmentDetailRoute(id, partId)) },
                )
            }
        }
        composable<SettingsRoute> {
            TopLevelPage(TopLevelDestination.SETTINGS, bottomBar) {
                SettingsScreen(
                    onNavigate = { route -> navController.navigate(route) },
                    onOpenDrawer = onOpenDrawer,
                    onOpenDedupe = onOpenDedupe,
                    onOpenTryOn = { onNavigateTopLevel(TopLevelDestination.TRY_ON) },
                    onOpenWardrobe = { onNavigateTopLevel(TopLevelDestination.WARDROBE) },
                )
            }
        }

        // ---- 衣物
        composable<GarmentDetailRoute> { entry ->
            val partId = entry.toRoute<GarmentDetailRoute>().partId
            GarmentDetailScreen(
                onBack = back,
                onEdit = { id -> navController.navigate(GarmentEditRoute(id = id)) },
                onTryOn = { id -> openTryOn(TryOnRoute(garmentId = id, partId = partId)) },
            )
        }
        composable<GarmentEditRoute> { entry ->
            val route = entry.toRoute<GarmentEditRoute>()
            GarmentEditScreen(
                onBack = back,
                onSaved = { id ->
                    if (route.id != null) {
                        // 编辑已有衣物：回到详情页（详情页会自动刷新）
                        navController.popBackStack()
                    } else {
                        // 新建：用详情页替换编辑页
                        navController.navigate(GarmentDetailRoute(id)) {
                            popUpTo<GarmentEditRoute> { inclusive = true }
                        }
                    }
                },
                onOpenGarment = openGarment,
                onOpenAiSettings = openAiSettings,
            )
        }

        // ---- 模特与试穿记录
        composable<BodyProfilesRoute> {
            BodyProfilesScreen(
                onBack = back,
                onEdit = { id -> navController.navigate(BodyProfileEditRoute(id)) },
            )
        }
        composable<BodyProfileEditRoute> {
            BodyProfileEditScreen(onBack = back, onOpenAiSettings = openAiSettings)
        }
        composable<OutfitDetailRoute> {
            OutfitDetailScreen(
                onBack = back,
                onOpenPiece = { id, partId -> navController.navigate(GarmentDetailRoute(id, partId)) },
                onOpenGarment = openGarment,
                onTryAgain = { id -> openTryOn(TryOnRoute(outfitId = id)) },
            )
        }

        // ---- 设置
        composable<AiProvidersRoute> {
            AiProvidersScreen(onBack = back, onEdit = { id -> navController.navigate(AiProviderEditRoute(id)) })
        }
        composable<AiProviderEditRoute> { AiProviderEditScreen(onBack = back) }
        composable<PromptTemplatesRoute> {
            PromptTemplatesScreen(
                onBack = back,
                onEdit = { family, task -> navController.navigate(PromptEditRoute(family.name, task.name)) },
            )
        }
        composable<PromptEditRoute> { PromptEditScreen(onBack = back) }
        composable<RecognitionSettingsRoute> { RecognitionSettingsScreen(onBack = back) }
        composable<TaxonomyRoute> { TaxonomyScreen(onBack = back) }
        composable<SyncSettingsRoute> { SyncSettingsScreen(onBack = back) }
        composable<AiLogRoute> { AiLogScreen(onBack = back) }
        composable<TaskCenterRoute> {
            TaskCenterScreen(
                onBack = back,
                onOpenGarment = openGarment,
                onOpenOutfit = { id -> navController.navigate(OutfitDetailRoute(id)) },
                onOpenModel = { id -> navController.navigate(BodyProfileEditRoute(id)) },
                onOpenAiSettings = openAiSettings,
            )
        }
        composable<AboutRoute> {
            AboutScreen(
                onBack = back,
                onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) },
                onOpenLicenses = { navController.navigate(LicensesRoute) },
            )
        }
        composable<PrivacyPolicyRoute> { PrivacyPolicyScreen(onBack = back) }
        composable<LicensesRoute> { LicensesScreen(onBack = back) }
    }
}

/** 顶级页面：内容在上，底栏在下；内容区不再处理导航栏边距（由底栏处理） */
@Composable
private fun TopLevelPage(
    destination: TopLevelDestination,
    bottomBar: @Composable (TopLevelDestination) -> Unit,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).consumeWindowInsets(WindowInsets.navigationBars)) { content() }
        bottomBar(destination)
    }
}

// ---------------------------------------------------------------------- 页面转场

/** 推入与返回的时长和缓动：减速曲线，前段快、收尾柔和 */
private val PageEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private const val PAGE_MS = 300

/** 新页面从右侧整页推入；下面的页面向左让出 1/4 并稍微变暗（淡出一点） */
private val PushEnter: EnterTransition = slideInHorizontally(tween(PAGE_MS, easing = PageEasing)) { it }
private val PushExit: ExitTransition =
    slideOutHorizontally(tween(PAGE_MS, easing = PageEasing)) { -it / 4 } + fadeOut(tween(PAGE_MS), targetAlpha = 0.6f)
private val PopEnter: EnterTransition =
    slideInHorizontally(tween(PAGE_MS, easing = PageEasing)) { -it / 4 } + fadeIn(tween(PAGE_MS), initialAlpha = 0.6f)
private val PopExit: ExitTransition = slideOutHorizontally(tween(PAGE_MS, easing = PageEasing)) { it }

/** 手势返回时进度由手指决定，用线性曲线让页面位置与手指同步 */
private val GesturePopEnter: EnterTransition =
    slideInHorizontally(tween(PAGE_MS, easing = LinearEasing)) { -it / 4 } + fadeIn(tween(PAGE_MS, easing = LinearEasing), initialAlpha = 0.6f)
private val GesturePopExit: ExitTransition = slideOutHorizontally(tween(PAGE_MS, easing = LinearEasing)) { it }

/** 两个顶级页面（底栏的四个页面）之间的切换 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    initialState.destination.isTopLevel() && targetState.destination.isTopLevel()

private fun NavDestination.isTopLevel(): Boolean =
    generateSequence(this) { it.parent }.any { d -> TopLevelDestination.entries.any { it.matches(d) } }
