package io.github.nix18.wardrobe.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.nix18.wardrobe.MainViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import io.github.nix18.wardrobe.ui.navigation.AboutRoute
import io.github.nix18.wardrobe.ui.navigation.AiProvidersRoute
import io.github.nix18.wardrobe.ui.navigation.AppNavHost
import io.github.nix18.wardrobe.ui.navigation.BodyProfilesRoute
import io.github.nix18.wardrobe.ui.navigation.GarmentEditRoute
import io.github.nix18.wardrobe.ui.navigation.SearchRoute
import io.github.nix18.wardrobe.ui.navigation.SettingsRoute
import io.github.nix18.wardrobe.ui.navigation.SyncSettingsRoute
import io.github.nix18.wardrobe.ui.navigation.TaskCenterRoute
import io.github.nix18.wardrobe.ui.navigation.TaxonomyRoute
import io.github.nix18.wardrobe.ui.navigation.TryOnRoute
import io.github.nix18.wardrobe.ui.navigation.WardrobeRoute
import io.github.nix18.wardrobe.ui.theme.Tile
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlinx.coroutines.launch

/** 底部导航的顶级页面（底栏左右各两个，中间是添加按钮） */
enum class TopLevelDestination(
    val route: Any,
    val matches: (NavDestination) -> Boolean,
    @StringRes val label: Int,
) {
    WARDROBE(WardrobeRoute, { it.hasRoute<WardrobeRoute>() }, R.string.nav_wardrobe),
    SEARCH(SearchRoute(), { it.hasRoute<SearchRoute>() }, R.string.nav_search),
    TRY_ON(TryOnRoute(), { it.hasRoute<TryOnRoute>() }, R.string.nav_try_on),
    SETTINGS(SettingsRoute, { it.hasRoute<SettingsRoute>() }, R.string.nav_me),
}

@Composable
fun WardrobeAppRoot(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    WardrobeTheme(themeMode = settings.themeMode, dynamicColor = settings.dynamicColor) {
        val navController = rememberNavController()
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val shared by viewModel.sharedImages.collectAsStateWithLifecycle()
        val taskCount by viewModel.taskCount.collectAsStateWithLifecycle()
        LaunchedEffect(shared) {
            if (shared.isNotEmpty()) {
                navController.navigate(GarmentEditRoute(imageUris = shared.map { it.toString() }))
                viewModel.consumeSharedImages()
            }
        }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val destination = backStackEntry?.destination
        val current = TopLevelDestination.entries.firstOrNull { destination.isOn(it) }

        // 底栏中间的添加按钮：拍照 / 相册（同一件衣物）/ 批量导入（每张一件）
        var showAddSheet by remember { mutableStateOf(false) }
        val singlePickers = rememberImagePickers { uris ->
            navController.navigate(GarmentEditRoute(imageUris = uris.map { it.toString() }))
        }
        val busyText = stringResource(R.string.wardrobe_import_busy)
        val batchPickers = rememberImagePickers(maxItems = 50) { uris ->
            if (viewModel.batchImport(uris)) {
                navController.navigateTopLevel(TopLevelDestination.WARDROBE)
            } else {
                Toast.makeText(context, busyText, Toast.LENGTH_SHORT).show()
            }
        }

        // 左侧抽屉（衣柜页与“我的”页左上角的菜单），盖住底栏，与同类应用一致；只在打开后允许手势关闭
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val openDedupe: () -> Unit = {
            navController.navigate(SearchRoute(tab = 1)) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
            }
        }
        val onDrawerItem: (DrawerEntry) -> Unit = { entry ->
            scope.launch { drawerState.close() }
            when (entry) {
                DrawerEntry.IMPORT -> batchPickers.pickMultiple()
                DrawerEntry.TASKS -> navController.navigate(TaskCenterRoute()) { launchSingleTop = true }
                DrawerEntry.CATEGORIES -> navController.navigate(TaxonomyRoute(TaxonomyKind.CATEGORY.name))
                DrawerEntry.STYLES -> navController.navigate(TaxonomyRoute(TaxonomyKind.STYLE.name))
                DrawerEntry.LOCATIONS -> navController.navigate(TaxonomyRoute(TaxonomyKind.LOCATION.name))
                DrawerEntry.MODELS -> navController.navigate(BodyProfilesRoute)
                DrawerEntry.AI -> navController.navigate(AiProvidersRoute)
                DrawerEntry.SYNC -> navController.navigate(SyncSettingsRoute)
                DrawerEntry.DEDUPE -> openDedupe()
                DrawerEntry.ABOUT -> navController.navigate(AboutRoute)
                DrawerEntry.SETTINGS -> navController.navigateTopLevel(TopLevelDestination.SETTINGS)
            }
        }

        BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

        // 状态栏图标颜色跟随应用主题（而非系统主题）；“我的”页顶部是深色背景，用浅色图标
        val lightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
        SystemBarIcons(
            darkStatusBar = lightTheme && !(current == TopLevelDestination.SETTINGS && drawerState.targetValue == DrawerValue.Closed),
            darkNavigationBar = lightTheme,
        )

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerState.isOpen,
            drawerContent = { AppDrawer(taskCount = taskCount, onEntry = onDrawerItem) },
        ) {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (current != null) {
                        BottomBar(
                            current = current,
                            onSelect = { navController.navigateTopLevel(it) },
                            onAdd = { showAddSheet = true },
                            badges = mapOf(TopLevelDestination.SETTINGS to taskCount),
                        )
                    }
                },
            ) { padding ->
                AppNavHost(
                    navController = navController,
                    onNavigateTopLevel = { navController.navigateTopLevel(it) },
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onOpenDedupe = openDedupe,
                    modifier = Modifier.padding(padding).consumeWindowInsets(padding),
                )
            }
        }

        if (showAddSheet) {
            AddGarmentSheet(
                onDismiss = { showAddSheet = false },
                onCamera = { showAddSheet = false; singlePickers.takePhoto() },
                onGallery = { showAddSheet = false; singlePickers.pickMultiple() },
                onBatch = { showAddSheet = false; batchPickers.pickMultiple() },
            )
        }
    }
}

/** 系统栏图标颜色：参数为 true 时用深色图标（浅色背景） */
@Composable
private fun SystemBarIcons(darkStatusBar: Boolean, darkNavigationBar: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    LaunchedEffect(darkStatusBar, darkNavigationBar) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = darkStatusBar
        controller.isAppearanceLightNavigationBars = darkNavigationBar
    }
}

/**
 * 同类应用式底栏：纯文字标签（都是半粗体，选中变深），中间是品牌红圆角矩形的添加按钮；
 * 尺寸按截图量取。[badges] 为标签右上角的红色数字角标。
 */
@Composable
internal fun BottomBar(
    current: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
    onAdd: () -> Unit,
    badges: Map<TopLevelDestination, Int> = emptyMap(),
) {
    Surface(color = MaterialTheme.extraColors.navBar) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.extraColors.navDivider)
            Row(
                Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val items = TopLevelDestination.entries
                items.take(2).forEach { NavItem(it, it == current, badges[it] ?: 0, onSelect, Modifier.weight(1f)) }
                AddButton(onAdd, Modifier.weight(1f))
                items.drop(2).forEach { NavItem(it, it == current, badges[it] ?: 0, onSelect, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun NavItem(
    item: TopLevelDestination,
    selected: Boolean,
    badge: Int,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxHeight()
            .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(item) }),
        contentAlignment = Alignment.Center,
    ) {
        Box {
            Text(
                stringResource(item.label),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.extraColors.navInactive,
            )
            if (badge > 0) {
                CountBadge(badge, Modifier.align(Alignment.TopEnd).offset(x = 14.dp, y = (-8).dp))
            }
        }
    }
}

/** 红底白字的数字角标（超过 99 显示 99+） */
@Composable
internal fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .heightIn(min = 17.dp)
            .widthIn(min = 17.dp)
            .clip(CircleShape)
            .background(MaterialTheme.extraColors.brand)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (count > 99) "99+" else count.toString(),
            color = Color.White,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxHeight()
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 50.dp, height = 38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.extraColors.brand),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(R.drawable.ic_plus_bold, stringResource(R.string.nav_add), tint = Color.White, size = 22.dp)
        }
    }
}

/** 添加衣物的底部弹层：三个彩色图标块（参考同类应用消息页顶部的“赞和收藏 / 新增关注 / 评论和@”）+ 取消 */
@Composable
private fun AddGarmentSheet(
    onDismiss: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onBatch: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        AddGarmentOptions(onCamera, onGallery, onBatch, onDismiss)
    }
}

@Composable
internal fun AddGarmentOptions(
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onBatch: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
        Text(
            stringResource(R.string.wardrobe_add_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            val colors = MaterialTheme.extraColors
            AddOption(R.drawable.ic_photo_camera, colors.tileRed, R.string.wardrobe_add_camera_short, R.string.wardrobe_add_camera_hint, onCamera, Modifier.weight(1f))
            AddOption(R.drawable.ic_photo_library, colors.tileBlue, R.string.wardrobe_add_gallery_short, R.string.wardrobe_add_gallery_hint, onGallery, Modifier.weight(1f))
            AddOption(R.drawable.ic_add_photo_alternate, colors.tileGreen, R.string.wardrobe_batch_import, R.string.wardrobe_batch_hint, onBatch, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        FilledTonalButton(
            onClick = onDismiss,
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
        ) {
            Text(stringResource(R.string.action_cancel), fontSize = 15.sp)
        }
    }
}

@Composable
private fun AddOption(
    @DrawableRes icon: Int,
    tile: Tile,
    @StringRes title: Int,
    @StringRes hint: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(tile.container),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(icon, null, tint = tile.content, size = 28.dp)
        }
        Spacer(Modifier.height(10.dp))
        Text(stringResource(title), style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp))
        Spacer(Modifier.height(2.dp))
        Text(
            stringResource(hint),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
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
