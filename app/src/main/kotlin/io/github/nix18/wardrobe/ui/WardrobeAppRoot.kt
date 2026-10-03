package io.github.nix18.wardrobe.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.nix18.wardrobe.MainViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.navigation.AppNavHost
import io.github.nix18.wardrobe.ui.navigation.GarmentEditRoute
import io.github.nix18.wardrobe.ui.navigation.SearchRoute
import io.github.nix18.wardrobe.ui.navigation.SettingsRoute
import io.github.nix18.wardrobe.ui.navigation.TryOnRoute
import io.github.nix18.wardrobe.ui.navigation.WardrobeRoute
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme

/** 底部导航的顶级页面 */
enum class TopLevelDestination(
    val route: Any,
    val matches: (NavDestination) -> Boolean,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val selectedIcon: Int,
) {
    WARDROBE(WardrobeRoute, { it.hasRoute<WardrobeRoute>() }, R.string.nav_wardrobe, R.drawable.ic_checkroom, R.drawable.ic_checkroom_fill),
    SEARCH(SearchRoute, { it.hasRoute<SearchRoute>() }, R.string.nav_search, R.drawable.ic_search, R.drawable.ic_search_fill),
    TRY_ON(TryOnRoute(), { it.hasRoute<TryOnRoute>() }, R.string.nav_try_on, R.drawable.ic_accessibility_new, R.drawable.ic_accessibility_new_fill),
    SETTINGS(SettingsRoute, { it.hasRoute<SettingsRoute>() }, R.string.nav_settings, R.drawable.ic_settings, R.drawable.ic_settings_fill),
}

@Composable
fun WardrobeAppRoot(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    WardrobeTheme(themeMode = settings.themeMode, dynamicColor = settings.dynamicColor) {
        val navController = rememberNavController()
        val shared by viewModel.sharedImages.collectAsStateWithLifecycle()
        LaunchedEffect(shared) {
            if (shared.isNotEmpty()) {
                navController.navigate(GarmentEditRoute(imageUris = shared.map { it.toString() }))
                viewModel.consumeSharedImages()
            }
        }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val destination = backStackEntry?.destination
        val current = TopLevelDestination.entries.firstOrNull { destination.isOn(it) }

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (current != null) {
                    NavigationBar {
                        TopLevelDestination.entries.forEach { item ->
                            val selected = item == current
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigateTopLevel(item) },
                                icon = { AppIcon(if (selected) item.selectedIcon else item.icon, null) },
                                label = { Text(stringResource(item.label)) },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            AppNavHost(
                navController = navController,
                onNavigateTopLevel = { navController.navigateTopLevel(it) },
                modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            )
        }
    }
}

private fun NavDestination?.isOn(top: TopLevelDestination): Boolean =
    this?.hierarchy()?.any(top.matches) == true

private fun NavDestination.hierarchy(): Sequence<NavDestination> = generateSequence(this) { it.parent }

fun NavHostController.navigateTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
