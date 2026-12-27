package io.github.nix18.wardrobe.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import io.github.nix18.wardrobe.ui.TopLevelDestination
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

/** 应用的全部导航目的地。页面与底栏 Tab 切换采用干脆的水平推入推出动效（无淡入淡出），完整保留预测性返回与底栏稳固。 */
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

    val tabSlideSpecs = remember { mutableStateMapOf<String, TabSlideSpec>() }
    val currentBackStackEntryState = navController.currentBackStackEntryAsState()
    val liveTopLevelState = remember(currentBackStackEntryState) {
        derivedStateOf { currentBackStackEntryState.value?.destination?.toTopLevelDestination() }
    }
    val motionAllowed = rememberMotionAllowed()

    fun AnimatedContentTransitionScope<NavBackStackEntry>.recordTabSpec(predictive: Boolean) {
        if (isTabSwitch()) {
            val spec = TabSlideSpec(tabSwitchDirection(), predictive)
            if (tabSlideSpecs[initialState.id] != spec) tabSlideSpecs[initialState.id] = spec
            if (tabSlideSpecs[targetState.id] != spec) tabSlideSpecs[targetState.id] = spec
        } else {
            if (initialState.destination.isTopLevel() && tabSlideSpecs[initialState.id] != TabSlideSpec.None) {
                tabSlideSpecs[initialState.id] = TabSlideSpec.None
            }
            if (targetState.destination.isTopLevel() && tabSlideSpecs[targetState.id] != TabSlideSpec.None) {
                tabSlideSpecs[targetState.id] = TabSlideSpec.None
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = WardrobeRoute,
        modifier = modifier,
        enterTransition = {
            recordTabSpec(predictive = false)
            if (isTabSwitch()) EnterTransition.None else if (motionAllowed) BreezePushEnter else EnterTransition.None
        },
        exitTransition = {
            recordTabSpec(predictive = false)
            if (isTabSwitch()) ExitTransition.KeepUntilTransitionsFinished else if (motionAllowed) BreezePushExit else ExitTransition.None
        },
        popEnterTransition = {
            recordTabSpec(predictive = false)
            if (isTabSwitch()) EnterTransition.None else if (motionAllowed) BreezePopEnter else EnterTransition.None
        },
        popExitTransition = {
            recordTabSpec(predictive = false)
            if (isTabSwitch()) ExitTransition.KeepUntilTransitionsFinished else if (motionAllowed) BreezePopExit else ExitTransition.None
        },
        predictivePopEnterTransition = {
            recordTabSpec(predictive = true)
            if (isTabSwitch()) EnterTransition.None else if (motionAllowed) GestureBreezePopEnter else EnterTransition.None
        },
        predictivePopExitTransition = {
            recordTabSpec(predictive = true)
            if (isTabSwitch()) ExitTransition.KeepUntilTransitionsFinished else if (motionAllowed) GestureBreezePopExit else ExitTransition.None
        },
    ) {
        // ---- 顶级页面（底栏不动，上方画布干脆水平推入推出）
        composable<WardrobeRoute> { entry ->
            TopLevelPage(entry.id, TopLevelDestination.WARDROBE, tabSlideSpecs, liveTopLevelState, bottomBar) {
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
            TopLevelPage(entry.id, TopLevelDestination.SEARCH, tabSlideSpecs, liveTopLevelState, bottomBar) {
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
        composable<TryOnRoute> { entry ->
            TopLevelPage(entry.id, TopLevelDestination.TRY_ON, tabSlideSpecs, liveTopLevelState, bottomBar) {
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
        composable<SettingsRoute> { entry ->
            TopLevelPage(entry.id, TopLevelDestination.SETTINGS, tabSlideSpecs, liveTopLevelState, bottomBar) {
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
                    onOpenBackup = { navController.navigate(SyncSettingsRoute) },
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

@Immutable
private data class TabSlideSpec(
    val dir: Int = 0,
    val predictive: Boolean = false,
) {
    companion object {
        val None = TabSlideSpec(0, false)
    }
}

@Composable
private fun BreezeSubPageShell(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        content()
    }
}

@Composable
private fun AnimatedVisibilityScope.TopLevelPage(
    entryId: String,
    destination: TopLevelDestination,
    tabSlideSpecs: SnapshotStateMap<String, TabSlideSpec>,
    liveTopLevelState: State<TopLevelDestination?>,
    bottomBar: @Composable (TopLevelDestination) -> Unit,
    content: @Composable () -> Unit,
) {
    val motionAllowed = rememberMotionAllowed()
    val spec = tabSlideSpecs[entryId] ?: TabSlideSpec.None
    val dir = spec.dir
    val breeze = LocalBreezePhysics.current

    DisposableEffect(entryId) {
        onDispose { tabSlideSpecs.remove(entryId) }
    }

    LaunchedEffect(destination) {
        if (motionAllowed && dir != 0) breeze.nudgeWind(0.85f)
    }

    val slideEasing = if (spec.predictive) LinearEasing else BreezePageEnterEasing
    val tabContentModifier = if (motionAllowed && dir != 0) {
        Modifier.animateEnterExit(
            enter = slideInHorizontally(tween(TAB_SLIDE_MS, easing = slideEasing)) { fullWidth -> fullWidth * dir },
            exit = slideOutHorizontally(tween(TAB_SLIDE_MS, easing = slideEasing)) { fullWidth -> -fullWidth * dir },
        )
    } else {
        Modifier
    }

    // 预测性返回拖动期间 liveTopLevelState 保持在当前顶层页，松手确认或点击切换时立即更新为目标页，底栏高亮全程顺滑无卡顿
    val barDestination = liveTopLevelState.value ?: destination

    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .weight(1f)
                .consumeWindowInsets(WindowInsets.navigationBars)
                .clipToBounds(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .then(tabContentModifier)
                    .background(MaterialTheme.colorScheme.background),
            ) {
                content()
            }
        }
        bottomBar(barDestination)
    }
}

private const val PAGE_PUSH_MS = 285
private const val PAGE_POP_MS = 275
private const val TAB_SLIDE_MS = 260

private val BreezePushEnter: EnterTransition =
    slideInHorizontally(tween(PAGE_PUSH_MS, easing = BreezePageEnterEasing)) { it }

private val BreezePushExit: ExitTransition =
    slideOutHorizontally(tween(PAGE_PUSH_MS, easing = BreezePageEnterEasing)) { -it }

private val BreezePopEnter: EnterTransition =
    slideInHorizontally(tween(PAGE_POP_MS, easing = BreezePageEnterEasing)) { -it }

private val BreezePopExit: ExitTransition =
    slideOutHorizontally(tween(PAGE_POP_MS, easing = BreezePageEnterEasing)) { it }

private val GestureBreezePopEnter: EnterTransition =
    slideInHorizontally(tween(PAGE_POP_MS, easing = LinearEasing)) { -it }

private val GestureBreezePopExit: ExitTransition =
    slideOutHorizontally(tween(PAGE_POP_MS, easing = LinearEasing)) { it }

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    initialState.destination.isTopLevel() && targetState.destination.isTopLevel()

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabSwitchDirection(): Int {
    val from = initialState.destination.topLevelOrdinal()
    val to = targetState.destination.topLevelOrdinal()
    return if (to >= from) 1 else -1
}

private fun NavDestination.toTopLevelDestination(): TopLevelDestination? =
    TopLevelDestination.entries.firstOrNull { top ->
        generateSequence(this) { it.parent }.any(top.matches)
    }

private fun NavDestination.topLevelOrdinal(): Int =
    toTopLevelDestination()?.ordinal ?: -1

private fun NavDestination.isTopLevel(): Boolean = topLevelOrdinal() >= 0
