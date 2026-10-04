package io.github.nix18.wardrobe.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

    NavHost(navController = navController, startDestination = WardrobeRoute, modifier = modifier) {
        // ---- 顶级页面
        composable<WardrobeRoute> {
            WardrobeScreen(
                onOpenGarment = openGarment,
                onAddWithImages = { uris -> navController.navigate(GarmentEditRoute(imageUris = uris)) },
                onOpenSearch = { onNavigateTopLevel(TopLevelDestination.SEARCH) },
                onOpenAiSettings = openAiSettings,
                onOpenTasks = { openTasks(TaskCenterTab.ANALYSIS) },
                onOpenDrawer = onOpenDrawer,
            )
        }
        composable<SearchRoute> { entry ->
            SearchScreen(
                initialTab = entry.toRoute<SearchRoute>().tab,
                onOpenGarment = openGarment,
                onCreateFromImage = { uri, handoffKey ->
                    navController.navigate(GarmentEditRoute(imageUris = listOf(uri), handoffKey = handoffKey))
                },
                onOpenAiSettings = openAiSettings,
            )
        }
        composable<TryOnRoute> {
            TryOnScreen(
                onManageModels = { navController.navigate(BodyProfilesRoute) },
                onEditModel = { id -> navController.navigate(BodyProfileEditRoute(id)) },
                onOpenOutfit = { id -> navController.navigate(OutfitDetailRoute(id)) },
                onOpenWardrobe = { onNavigateTopLevel(TopLevelDestination.WARDROBE) },
                onOpenAiSettings = openAiSettings,
                onOpenTasks = { openTasks(TaskCenterTab.IMAGES) },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onNavigate = { route -> navController.navigate(route) },
                onOpenDrawer = onOpenDrawer,
                onOpenDedupe = onOpenDedupe,
                onOpenTryOn = { onNavigateTopLevel(TopLevelDestination.TRY_ON) },
            )
        }

        // ---- 衣物
        composable<GarmentDetailRoute> {
            GarmentDetailScreen(
                onBack = back,
                onEdit = { id -> navController.navigate(GarmentEditRoute(id = id)) },
                onTryOn = { id -> openTryOn(TryOnRoute(garmentId = id)) },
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
        composable<AboutRoute> { AboutScreen(onBack = back) }
    }
}
