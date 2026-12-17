package io.github.nix18.wardrobe.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.github.nix18.wardrobe.ui.TopLevelDestination
import io.github.nix18.wardrobe.ui.components.atelier.BreezePageBlowOutEasing
import io.github.nix18.wardrobe.ui.components.atelier.BreezePageEnterEasing
import io.github.nix18.wardrobe.ui.components.atelier.LocalBreezePhysics
import io.github.nix18.wardrobe.ui.components.atelier.rememberMotionAllowed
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

/** 应用的全部导航目的地。页面转场采用「微风掀页」轻盈飘离动效，同时完整保留预测性返回手势与底栏稳固。 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenDedupe: () -> Unit,
    modifier: Modifier = Modifier,
    bottomBar: @Composable (TopLevelDestination) -> Unit = {},
) {
    val back: () -> Unit = { navController.popBackStack() }
    val openGarment: (String) -> Unit = { navController.navigate(GarmentDetailRoute(it)) }
    val openAiSettings: () -> Unit = { navController.navigate(AiProvidersRoute) }
    val openTasks: (Int) -> Unit = { tab -> navController.navigate(TaskCenterRoute(tab)) { launchSingleTop = true } }
    val openTryOn: (TryOnRoute) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
        }
    }

    var lastTabSwitchDir by remember { mutableIntStateOf(0) }
    val motionAllowed = rememberMotionAllowed()

    NavHost(
        navController = navController,
        startDestination = WardrobeRoute,
        modifier = modifier,
        enterTransition = {
            if (isTabSwitch()) {
                lastTabSwitchDir = tabSwitchDirection()
                EnterTransition.None
            } else {
                lastTabSwitchDir = 0
                if (motionAllowed) BreezePushEnter else EnterTransition.None
            }
        },
        exitTransition = {
            if (isTabSwitch()) {
                lastTabSwitchDir = tabSwitchDirection()
                ExitTransition.KeepUntilTransitionsFinished
            } else {
                lastTabSwitchDir = 0
                if (motionAllowed) BreezePushExit else ExitTransition.None
            }
        },
        popEnterTransition = {
            if (isTabSwitch()) {
                lastTabSwitchDir = tabSwitchDirection()
                EnterTransition.None
            } else {
                lastTabSwitchDir = 0
                if (motionAllowed) BreezePopEnter else EnterTransition.None
            }
        },
        popExitTransition = {
            if (isTabSwitch()) {
                lastTabSwitchDir = tabSwitchDirection()
                ExitTransition.KeepUntilTransitionsFinished
            } else {
                lastTabSwitchDir = 0
                if (motionAllowed) BreezePopExit else ExitTransition.None
            }
        },
        predictivePopEnterTransition = {
            if (isTabSwitch()) {
                lastTabSwitchDir = tabSwitchDirection()
                EnterTransition.None
            } else {
                lastTabSwitchDir = 0
                if (motionAllowed) GestureBreezePopEnter else EnterTransition.None
            }
        },
        predictivePopExitTransition = {
            if (isTabSwitch()) {
                lastTabSwitchDir = tabSwitchDirection()
                ExitTransition.KeepUntilTransitionsFinished
            } else {
                lastTabSwitchDir = 0
                if (motionAllowed) GestureBreezePopExit else ExitTransition.None
            }
        },
    ) {
        // ---- 顶级页面（底栏不动，上方画布如微风拂页轻盈切换）
        composable<WardrobeRoute> {
            TopLevelPage(TopLevelDestination.WARDROBE, { lastTabSwitchDir }, bottomBar) {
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
            TopLevelPage(TopLevelDestination.SEARCH, { lastTabSwitchDir }, bottomBar) {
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
            TopLevelPage(TopLevelDestination.TRY_ON, { lastTabSwitchDir }, bottomBar) {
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
            TopLevelPage(TopLevelDestination.SETTINGS, { lastTabSwitchDir }, bottomBar) {
                SettingsScreen(
                    onNavigate = { route -> navController.navigate(route) },
                    onOpenDrawer = onOpenDrawer,
                    onOpenDedupe = onOpenDedupe,
                    onOpenTryOn = { onNavigateTopLevel(TopLevelDestination.TRY_ON) },
                    onOpenWardrobe = { onNavigateTopLevel(TopLevelDestination.WARDROBE) },
                )
            }
        }

        // ---- 二级与更深层页面（进入轻盈托入，退出如微风吹走书页）
        composable<GarmentDetailRoute> { entry ->
            val partId = entry.toRoute<GarmentDetailRoute>().partId
            BreezeSubPageShell {
                GarmentDetailScreen(
                    onBack = back,
                    onEdit = { id -> navController.navigate(GarmentEditRoute(id = id)) },
                    onTryOn = { id -> openTryOn(TryOnRoute(garmentId = id, partId = partId)) },
                )
            }
        }
        composable<GarmentEditRoute> { entry ->
            val route = entry.toRoute<GarmentEditRoute>()
            BreezeSubPageShell {
                GarmentEditScreen(
                    onBack = back,
                    onSaved = { id ->
                        if (route.id != null) {
                            navController.popBackStack()
                        } else {
                            navController.navigate(GarmentDetailRoute(id)) {
                                popUpTo<GarmentEditRoute> { inclusive = true }
                            }
                        }
                    },
                    onOpenGarment = openGarment,
                    onOpenAiSettings = openAiSettings,
                )
            }
        }

        composable<BodyProfilesRoute> {
            BreezeSubPageShell {
                BodyProfilesScreen(
                    onBack = back,
                    onEdit = { id -> navController.navigate(BodyProfileEditRoute(id)) },
                )
            }
        }
        composable<BodyProfileEditRoute> {
            BreezeSubPageShell {
                BodyProfileEditScreen(onBack = back, onOpenAiSettings = openAiSettings)
            }
        }
        composable<OutfitDetailRoute> {
            BreezeSubPageShell {
                OutfitDetailScreen(
                    onBack = back,
                    onOpenPiece = { id, partId -> navController.navigate(GarmentDetailRoute(id, partId)) },
                    onOpenGarment = openGarment,
                    onTryAgain = { id -> openTryOn(TryOnRoute(outfitId = id)) },
                )
            }
        }

        composable<AiProvidersRoute> {
            BreezeSubPageShell {
                AiProvidersScreen(onBack = back, onEdit = { id -> navController.navigate(AiProviderEditRoute(id)) })
            }
        }
        composable<AiProviderEditRoute> { BreezeSubPageShell { AiProviderEditScreen(onBack = back) } }
        composable<PromptTemplatesRoute> {
            BreezeSubPageShell {
                PromptTemplatesScreen(
                    onBack = back,
                    onEdit = { family, task -> navController.navigate(PromptEditRoute(family.name, task.name)) },
                )
            }
        }
        composable<PromptEditRoute> { BreezeSubPageShell { PromptEditScreen(onBack = back) } }
        composable<RecognitionSettingsRoute> { BreezeSubPageShell { RecognitionSettingsScreen(onBack = back) } }
        composable<TaxonomyRoute> { BreezeSubPageShell { TaxonomyScreen(onBack = back) } }
        composable<SyncSettingsRoute> { BreezeSubPageShell { SyncSettingsScreen(onBack = back) } }
        composable<AiLogRoute> { BreezeSubPageShell { AiLogScreen(onBack = back) } }
        composable<TaskCenterRoute> {
            BreezeSubPageShell {
                TaskCenterScreen(
                    onBack = back,
                    onOpenGarment = openGarment,
                    onOpenOutfit = { id -> navController.navigate(OutfitDetailRoute(id)) },
                    onOpenModel = { id -> navController.navigate(BodyProfileEditRoute(id)) },
                    onOpenAiSettings = openAiSettings,
                )
            }
        }
        composable<AboutRoute> {
            BreezeSubPageShell {
                AboutScreen(
                    onBack = back,
                    onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) },
                    onOpenLicenses = { navController.navigate(LicensesRoute) },
                )
            }
        }
        composable<PrivacyPolicyRoute> { BreezeSubPageShell { PrivacyPolicyScreen(onBack = back) } }
        composable<LicensesRoute> { BreezeSubPageShell { LicensesScreen(onBack = back) } }
    }
}

@Composable
private fun AnimatedVisibilityScope.BreezeSubPageShell(content: @Composable () -> Unit) {
    val motionAllowed = rememberMotionAllowed()
    val tiltDeg by transition.animateFloat(
        transitionSpec = { tween(PAGE_POP_MS, easing = LinearEasing) },
        label = "subpage-breeze-tilt",
    ) { state ->
        if (!motionAllowed) {
            0f
        } else {
            when (state) {
                EnterExitState.PreEnter -> 1.4f
                EnterExitState.Visible -> 0f
                EnterExitState.PostExit -> 2.6f
            }
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                if (tiltDeg != 0f) {
                    transformOrigin = TransformOrigin(0.5f, 0.85f)
                    rotationZ = tiltDeg
                }
            },
    ) {
        content()
    }
}

@Composable
private fun AnimatedVisibilityScope.TopLevelPage(
    destination: TopLevelDestination,
    tabDirProvider: () -> Int,
    bottomBar: @Composable (TopLevelDestination) -> Unit,
    content: @Composable () -> Unit,
) {
    val motionAllowed = rememberMotionAllowed()
    val dir = tabDirProvider()
    val breeze = LocalBreezePhysics.current

    LaunchedEffect(destination) {
        if (motionAllowed && dir != 0) breeze.nudgeWind(0.9f)
    }

    val tabContentModifier = if (motionAllowed && dir != 0) {
        val tilt by transition.animateFloat(
            transitionSpec = { tween(TAB_BREEZE_MS, easing = BreezePageEnterEasing) },
            label = "tab-breeze-tilt",
        ) { state ->
            when (state) {
                EnterExitState.PreEnter -> dir * 1.15f
                EnterExitState.Visible -> 0f
                EnterExitState.PostExit -> -dir * 1.45f
            }
        }
        Modifier
            .animateEnterExit(
                enter = slideInHorizontally(tween(TAB_BREEZE_MS, easing = BreezePageEnterEasing)) { (it * 0.14f * dir).toInt() } +
                    slideInVertically(tween(TAB_BREEZE_MS, easing = BreezePageEnterEasing)) { (it * 0.015f).toInt() } +
                    scaleIn(tween(TAB_BREEZE_MS, easing = BreezePageEnterEasing), initialScale = 0.974f) +
                    fadeIn(tween(200, delayMillis = 20)),
                exit = slideOutHorizontally(tween(195, easing = BreezePageBlowOutEasing)) { (-it * 0.13f * dir).toInt() } +
                    slideOutVertically(tween(195, easing = BreezePageBlowOutEasing)) { -(it * 0.02f).toInt() } +
                    scaleOut(tween(195, easing = BreezePageBlowOutEasing), targetScale = 0.968f) +
                    fadeOut(tween(165)),
            )
            .graphicsLayer { rotationZ = tilt }
    } else {
        Modifier
    }

    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .weight(1f)
                .consumeWindowInsets(WindowInsets.navigationBars)
                .then(tabContentModifier),
        ) {
            content()
        }
        bottomBar(destination)
    }
}

private const val PAGE_PUSH_MS = 335
private const val PAGE_POP_MS = 315
private const val TAB_BREEZE_MS = 250

private val BreezePushEnter: EnterTransition =
    slideInHorizontally(tween(PAGE_PUSH_MS, easing = BreezePageEnterEasing)) { (it * 0.88f).toInt() } +
        scaleIn(tween(PAGE_PUSH_MS, easing = BreezePageEnterEasing), initialScale = 0.965f) +
        fadeIn(tween(220))

private val BreezePushExit: ExitTransition =
    slideOutHorizontally(tween(PAGE_PUSH_MS, easing = BreezePageEnterEasing)) { -it / 5 } +
        scaleOut(tween(PAGE_PUSH_MS, easing = BreezePageEnterEasing), targetScale = 0.955f) +
        fadeOut(tween(PAGE_PUSH_MS), targetAlpha = 0.72f)

private val BreezePopEnter: EnterTransition =
    slideInHorizontally(tween(PAGE_POP_MS, easing = BreezePageEnterEasing)) { -it / 5 } +
        scaleIn(tween(PAGE_POP_MS, easing = BreezePageEnterEasing), initialScale = 0.955f) +
        fadeIn(tween(PAGE_POP_MS), initialAlpha = 0.72f)

/** 返回退出：「风吹走这一页」——向右上方微仰飘离 + 轻柔缩小淡出 */
private val BreezePopExit: ExitTransition =
    slideOutHorizontally(tween(PAGE_POP_MS, easing = BreezePageBlowOutEasing)) { (it * 0.94f).toInt() } +
        slideOutVertically(tween(PAGE_POP_MS, easing = BreezePageBlowOutEasing)) { -(it * 0.038f).toInt() } +
        scaleOut(
            tween(PAGE_POP_MS, easing = BreezePageBlowOutEasing),
            targetScale = 0.928f,
            transformOrigin = TransformOrigin(0.2f, 0.15f),
        ) +
        fadeOut(tween(250))

private val GestureBreezePopEnter: EnterTransition =
    slideInHorizontally(tween(PAGE_POP_MS, easing = LinearEasing)) { -it / 5 } +
        scaleIn(tween(PAGE_POP_MS, easing = LinearEasing), initialScale = 0.955f) +
        fadeIn(tween(PAGE_POP_MS, easing = LinearEasing), initialAlpha = 0.72f)

private val GestureBreezePopExit: ExitTransition =
    slideOutHorizontally(tween(PAGE_POP_MS, easing = LinearEasing)) { (it * 0.94f).toInt() } +
        slideOutVertically(tween(PAGE_POP_MS, easing = LinearEasing)) { -(it * 0.026f).toInt() } +
        scaleOut(
            tween(PAGE_POP_MS, easing = LinearEasing),
            targetScale = 0.925f,
            transformOrigin = TransformOrigin(0.2f, 0.2f),
        ) +
        fadeOut(tween(PAGE_POP_MS, easing = LinearEasing), targetAlpha = 0.35f)

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    initialState.destination.isTopLevel() && targetState.destination.isTopLevel()

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabSwitchDirection(): Int {
    val from = initialState.destination.topLevelOrdinal()
    val to = targetState.destination.topLevelOrdinal()
    return if (to >= from) 1 else -1
}

private fun NavDestination.topLevelOrdinal(): Int =
    TopLevelDestination.entries.indexOfFirst { top ->
        generateSequence(this) { it.parent }.any(top.matches)
    }

private fun NavDestination.isTopLevel(): Boolean = topLevelOrdinal() >= 0
