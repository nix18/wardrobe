package io.github.nix18.wardrobe.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import io.github.nix18.wardrobe.ui.components.atelier.LocalBreezePhysics
import io.github.nix18.wardrobe.ui.components.atelier.LocalRongrongWhisper
import io.github.nix18.wardrobe.ui.components.atelier.RongrongScene
import io.github.nix18.wardrobe.ui.components.atelier.RongrongWhisperController
import io.github.nix18.wardrobe.ui.components.atelier.RongrongWhisperHost
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.rememberBreezePhysicsState
import io.github.nix18.wardrobe.ui.components.atelier.rememberMotionAllowed
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.tactileSelectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.nix18.wardrobe.MainViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import io.github.nix18.wardrobe.data.tasks.BackgroundLimits
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppDialog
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
import io.github.nix18.wardrobe.ui.settings.AppUpdateBottomSheet
import io.github.nix18.wardrobe.ui.settings.PrivacyConsentDialog
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import io.github.nix18.wardrobe.ui.theme.extraColors
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 底部导航的顶级页面（底栏左右各两个，中间是添加按钮） */
enum class TopLevelDestination(
    val route: Any,
    val matches: (NavDestination) -> Boolean,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
) {
    WARDROBE(WardrobeRoute, { it.hasRoute<WardrobeRoute>() }, R.string.nav_wardrobe, R.drawable.ic_hanger),
    SEARCH(SearchRoute(), { it.hasRoute<SearchRoute>() }, R.string.nav_search, R.drawable.ic_search),
    TRY_ON(TryOnRoute(), { it.hasRoute<TryOnRoute>() }, R.string.nav_try_on, R.drawable.ic_sparkle),
    SETTINGS(SettingsRoute, { it.hasRoute<SettingsRoute>() }, R.string.nav_me, R.drawable.ic_person),
}

@Composable
fun WardrobeAppRoot(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    WardrobeTheme(themeMode = settings.themeMode, dynamicColor = settings.dynamicColor) {
        val breezePhysics = rememberBreezePhysicsState()
        val whisperController = remember { RongrongWhisperController() }
        CompositionLocalProvider(
            LocalBreezePhysics provides breezePhysics,
            LocalRongrongWhisper provides whisperController,
        ) {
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
        LaunchedEffect(current) {
            when (current) {
                TopLevelDestination.WARDROBE -> whisperController.onTopLevelChanged(RongrongScene.WARDROBE)
                TopLevelDestination.SEARCH -> whisperController.onTopLevelChanged(RongrongScene.SEARCH)
                TopLevelDestination.TRY_ON -> whisperController.onTopLevelChanged(RongrongScene.TRY_ON)
                TopLevelDestination.SETTINGS -> whisperController.onTopLevelChanged(RongrongScene.ME)
                null -> whisperController.onLeaveTopLevel()
            }
        }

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

        // 左侧抽屉（衣柜页与“我的”页左上角的菜单），盖住底栏；只在打开后允许手势关闭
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

        // 状态栏、导航栏图标颜色跟随应用主题（而非系统主题）
        val lightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
        SystemBarIcons(darkStatusBar = lightTheme, darkNavigationBar = lightTheme)

        val drawerVisible = drawerState.isOpen || drawerState.isAnimationRunning || drawerState.targetValue == DrawerValue.Open
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerState.isOpen,
            drawerContent = { AppDrawer(taskCount = taskCount, onEntry = onDrawerItem, visible = drawerVisible) },
        ) {
            RongrongWhisperHost(
                controller = whisperController,
                modifier = Modifier.fillMaxSize(),
            ) {
                // 底栏由各顶级页面自己放在底部（见 AppNavHost 的 TopLevelPage），二级页面推入时整页覆盖
                AppNavHost(
                    navController = navController,
                    onNavigateTopLevel = { navController.navigateTopLevel(it) },
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onOpenDedupe = openDedupe,
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    bottomBar = { destination ->
                        BottomBar(
                            current = destination,
                            onSelect = { if (it != destination) navController.navigateTopLevel(it) },
                            onAdd = { showAddSheet = true },
                            badges = mapOf(TopLevelDestination.SETTINGS to taskCount),
                        )
                    },
                )
            }
        }

        // 首次打开或隐私政策更新后：同意才能使用，不同意则退出
        val privacyAccepted by viewModel.privacyAccepted.collectAsStateWithLifecycle()
        if (privacyAccepted == false) {
            val activity = LocalActivity.current
            PrivacyConsentDialog(onAgree = viewModel::acceptPrivacy, onDisagree = { activity?.finishAffinity() })
        }

        // 仅在同意隐私政策且开启自动检查更新时，冷启动稳定后与每次暖启动回到前台时按频率静默检查更新
        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(privacyAccepted, settings.updateCheckInterval, lifecycleOwner) {
            if (privacyAccepted == true && settings.updateCheckInterval != UpdateCheckInterval.OFF) {
                val lifecycle = runCatching { lifecycleOwner.lifecycle }.getOrNull()
                if (lifecycle != null) {
                    lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        delay(2_500L)
                        val tag = context.resources.configuration.locales[0]?.toLanguageTag() ?: Locale.getDefault().toLanguageTag()
                        viewModel.checkUpdatesIfDue(tag)
                    }
                } else {
                    delay(2_500L)
                    val tag = context.resources.configuration.locales[0]?.toLanguageTag() ?: Locale.getDefault().toLanguageTag()
                    viewModel.checkUpdatesIfDue(tag)
                }
            }
        }

        val updatePromptVisible by viewModel.updatePromptVisible.collectAsStateWithLifecycle()
        val updateState by viewModel.updateState.collectAsStateWithLifecycle()
        val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
        if (updatePromptVisible && privacyAccepted == true) {
            AppUpdateBottomSheet(
                state = updateState,
                availableUpdate = availableUpdate,
                onStartDownload = viewModel::startUpdateDownload,
                onCancelDownload = viewModel::cancelUpdateDownload,
                onSkipVersion = viewModel::skipUpdateVersion,
                onDismiss = viewModel::dismissUpdatePrompt,
                onVerifyReadyApk = viewModel::verifyReadyApkOrReset,
            )
        }

        val backgroundTip by viewModel.backgroundTip.collectAsStateWithLifecycle()
        if (backgroundTip) {
            AppDialog(
                onDismissRequest = viewModel::dismissBackgroundTip,
                title = stringResource(R.string.generation_background_title),
                message = stringResource(R.string.generation_background_message),
                confirmText = stringResource(R.string.generation_background_settings),
                onConfirm = {
                    viewModel.dismissBackgroundTip()
                    BackgroundLimits.openAppSettings(context)
                },
                dismissText = stringResource(R.string.generation_background_later),
            )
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
 * 悬浮纸雕胶囊底栏（Floating Pill Dock）：
 * 圆润暖白胶囊底座，选中标签带柔和杏粉底晕，中央为带缝线装饰圈的火漆印章主按钮。
 */
@Composable
internal fun BottomBar(
    current: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
    onAdd: () -> Unit,
    badges: Map<TopLevelDestination, Int> = emptyMap(),
) {
    val extra = MaterialTheme.extraColors
    Box(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = extra.navBar,
            border = BorderStroke(0.9.dp, extra.navDivider),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 6.dp),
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
    val color by animateColorAsState(
        if (selected) MaterialTheme.extraColors.brand else MaterialTheme.extraColors.navInactive,
        label = "nav",
    )
    val pillBg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f) else MaterialTheme.extraColors.navBar.copy(alpha = 0f),
        label = "nav-pill",
    )
    val motionAllowed = rememberMotionAllowed()
    val jingle = remember { Animatable(0f) }
    LaunchedEffect(selected) {
        if (selected && motionAllowed) {
            jingle.snapTo(-7f)
            jingle.animateTo(0f, spring(dampingRatio = 0.36f, stiffness = 420f))
        }
    }
    Column(
        modifier
            .fillMaxHeight()
            .tactileSelectable(
                selected = selected,
                preset = TactilePreset.PetalPill,
                role = Role.Tab,
                clipShape = RoundedCornerShape(22.dp),
                onClick = { onSelect(item) },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .clip(CircleShape)
                .background(pillBg)
                .padding(horizontal = 12.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(
                item.icon,
                null,
                tint = color,
                size = 22.dp,
                modifier = Modifier.graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0.15f)
                    rotationZ = jingle.value
                },
            )
            if (badge > 0) {
                CountBadge(badge, Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-4).dp))
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            stringResource(item.label),
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = color,
        )
    }
}

/** 数字角标（超过 99 显示 99+），用错误色以便在任何主题色下都醒目 */
@Composable
internal fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .heightIn(min = 16.dp)
            .widthIn(min = 16.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.error)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (count > 99) "99+" else count.toString(),
            color = MaterialTheme.colorScheme.onError,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val extra = MaterialTheme.extraColors
    val motionAllowed = rememberMotionAllowed()
    val scope = rememberCoroutineScope()
    val spinAnim = remember { Animatable(0f) }
    Box(modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(46.dp)
                .tactileClickable(
                    preset = TactilePreset.WaxSealFab,
                    role = Role.Button,
                    clipShape = CircleShape,
                    onClick = {
                        if (motionAllowed) {
                            scope.launch {
                                spinAnim.snapTo(0f)
                                spinAnim.animateTo(90f, spring(dampingRatio = 0.45f, stiffness = 380f))
                            }
                        }
                        onClick()
                    },
                )
                .background(extra.brand)
                .atelierFrame(
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.42f),
                    inset = 3.5.dp,
                    cornerRadius = 20.dp,
                    strokeWidth = 0.9.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(
                R.drawable.ic_plus_bold,
                stringResource(R.string.nav_add),
                tint = MaterialTheme.colorScheme.onPrimary,
                size = 21.dp,
                modifier = Modifier.graphicsLayer { rotationZ = spinAnim.value },
            )
        }
    }
}

/** 添加衣物的底部弹层：拍照、相册、批量导入三行 */
@Composable
private fun AddGarmentSheet(
    onDismiss: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onBatch: () -> Unit,
) {
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.wardrobe_add_title)) {
        AddGarmentOptions(onCamera, onGallery, onBatch)
    }
}

@Composable
internal fun AddGarmentOptions(
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onBatch: () -> Unit,
) {
    Column(
        Modifier.padding(start = 14.dp, end = 14.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AddOption(
            icon = R.drawable.ic_photo_camera,
            badgeBg = MaterialTheme.colorScheme.primaryContainer,
            badgeFg = MaterialTheme.colorScheme.onPrimaryContainer,
            title = R.string.wardrobe_add_camera,
            description = R.string.wardrobe_add_camera_desc,
            onClick = onCamera,
        )
        AddOption(
            icon = R.drawable.ic_photo_library,
            badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
            badgeFg = MaterialTheme.colorScheme.onTertiaryContainer,
            title = R.string.wardrobe_add_gallery,
            description = R.string.wardrobe_add_gallery_desc,
            onClick = onGallery,
        )
        AddOption(
            icon = R.drawable.ic_add_photo_alternate,
            badgeBg = MaterialTheme.extraColors.starAmberSoft,
            badgeFg = MaterialTheme.extraColors.brand,
            title = R.string.wardrobe_batch_import,
            description = R.string.wardrobe_batch_import_desc,
            onClick = onBatch,
        )
    }
}

@Composable
private fun AddOption(
    @DrawableRes icon: Int,
    badgeBg: androidx.compose.ui.graphics.Color,
    badgeFg: androidx.compose.ui.graphics.Color,
    @StringRes title: Int,
    @StringRes description: Int,
    onClick: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .tactileClickable(
                preset = TactilePreset.SoftCard,
                role = Role.Button,
                clipShape = MaterialTheme.shapes.medium,
                onClick = onClick,
            ),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(icon, null, tint = badgeFg, size = 22.dp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp))
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AppIcon(R.drawable.ic_chevron_right, null, tint = MaterialTheme.colorScheme.outline, size = 18.dp)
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
