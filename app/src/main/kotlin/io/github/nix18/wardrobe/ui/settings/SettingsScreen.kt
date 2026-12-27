package io.github.nix18.wardrobe.ui.settings

import io.github.nix18.wardrobe.ui.components.localizedLabel
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import io.github.nix18.wardrobe.ui.components.atelier.AtelierBackdrop
import io.github.nix18.wardrobe.ui.components.atelier.InteractiveRongrong
import io.github.nix18.wardrobe.ui.components.atelier.MiniLookbookStrip
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import io.github.nix18.wardrobe.ui.components.atelier.RongrongScene
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.SyncBackendType
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.OutfitRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.settings.AppSettings
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.settings.ThemeMode
import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import io.github.nix18.wardrobe.data.tasks.AnalysisTaskRepository
import io.github.nix18.wardrobe.data.background.BackgroundGenerator
import io.github.nix18.wardrobe.data.tryon.ModelImageGenerator
import io.github.nix18.wardrobe.data.tryon.TryOnGenerator
import io.github.nix18.wardrobe.data.update.AppUpdateManager
import io.github.nix18.wardrobe.data.update.ReleaseUpdateInfo
import io.github.nix18.wardrobe.data.update.UpdateState
import io.github.nix18.wardrobe.ui.components.ActionSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppSwitch
import io.github.nix18.wardrobe.ui.components.GroupDivider
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.SectionHeader
import io.github.nix18.wardrobe.ui.components.SettingsGroup
import io.github.nix18.wardrobe.ui.components.SettingsItem
import io.github.nix18.wardrobe.ui.components.SheetAction
import io.github.nix18.wardrobe.ui.navigation.AboutRoute
import io.github.nix18.wardrobe.ui.navigation.AiLogRoute
import io.github.nix18.wardrobe.ui.navigation.AiProvidersRoute
import io.github.nix18.wardrobe.ui.navigation.BodyProfilesRoute
import io.github.nix18.wardrobe.ui.navigation.GarmentDetailRoute
import io.github.nix18.wardrobe.ui.navigation.PromptTemplatesRoute
import io.github.nix18.wardrobe.ui.navigation.RecognitionSettingsRoute
import io.github.nix18.wardrobe.ui.navigation.SyncSettingsRoute
import io.github.nix18.wardrobe.ui.navigation.TaskCenterRoute
import io.github.nix18.wardrobe.ui.navigation.TaxonomyRoute
import io.github.nix18.wardrobe.ui.theme.extraColors
import io.github.nix18.wardrobe.ui.tryon.TryOnRequests
import io.github.nix18.wardrobe.ui.wardrobe.WardrobeRequests
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsOverview(
    val settings: AppSettings = AppSettings(),
    val providerCount: Int = 0,
    val defaultProviderName: String? = null,
    val categoryCount: Int = 0,
    val styleCount: Int = 0,
    val locationCount: Int = 0,
    val bodyCount: Int = 0,
    /** 后台任务数量（排队、进行中与失败的） */
    val analysisTasks: Int = 0,
    val imageTasks: Int = 0,
    /** “我的”页顶部的统计 */
    val garmentCount: Int = 0,
    val favoriteCount: Int = 0,
    val outfitCount: Int = 0,
    /** 最近添加的几件衣物（“我的”页的衣橱概览，点击进入详情） */
    val recent: List<RecentGarment> = emptyList(),
    /** 发现的新版本（无新版本时为 null） */
    val availableUpdateVersion: String? = null,
)

/** 最近添加的一件衣物：id、名称与封面缩略图 */
data class RecentGarment(val id: String, val name: String, val thumbName: String)

private data class Extras(
    val analysisTasks: Int,
    val imageTasks: Int,
    val garments: Int,
    val favorites: Int,
    val outfits: Int,
    val recent: List<RecentGarment>,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    providers: AiProviderRepository,
    taxonomy: TaxonomyRepository,
    bodies: BodyProfileRepository,
    analysisTasks: AnalysisTaskRepository,
    tryOn: TryOnGenerator,
    models: ModelImageGenerator,
    backgrounds: BackgroundGenerator,
    garments: GarmentRepository,
    outfits: OutfitRepository,
    private val wardrobeRequests: WardrobeRequests,
    private val tryOnRequests: TryOnRequests,
    private val updateManager: AppUpdateManager,
) : ViewModel() {

    val updateState: StateFlow<UpdateState> = updateManager.state
    val availableUpdate: StateFlow<ReleaseUpdateInfo?> = updateManager.availableUpdate
    val updatePromptVisible: StateFlow<Boolean> = updateManager.promptVisible

    private val allImageCounts = combine(tryOn.jobs, models.jobs, backgrounds.jobs) { a, b, c -> a.size + b.size + c.size }
    private val extras = combine(
        analysisTasks.tasks,
        allImageCounts,
        garments.summaries,
        outfits.outfits,
    ) { analysis, imageCount, garmentList, outfitList ->
        Extras(
            analysisTasks = analysis.size,
            imageTasks = imageCount,
            garments = garmentList.size,
            favorites = garmentList.count { it.favorite },
            outfits = outfitList.size,
            recent = garmentList.sortedByDescending { it.createdAt }
                .mapNotNull { g -> g.thumbName?.let { RecentGarment(g.id, g.name, it) } }
                .take(4),
        )
    }

    private val baseState = combine(
        settingsRepository.settings,
        providers.providers,
        taxonomy.snapshot,
        bodies.profiles,
        extras,
    ) { settings, providerList, snapshot, bodyList, extra ->
        SettingsOverview(
            settings = settings,
            providerCount = providerList.size,
            defaultProviderName = providerList.firstOrNull { it.id == settings.defaultProviderId }?.name
                ?: providerList.firstOrNull()?.name,
            categoryCount = snapshot.categories.size,
            styleCount = snapshot.styles.size,
            locationCount = snapshot.locations.size,
            bodyCount = bodyList.size,
            analysisTasks = extra.analysisTasks,
            imageTasks = extra.imageTasks,
            garmentCount = extra.garments,
            favoriteCount = extra.favorites,
            outfitCount = extra.outfits,
            recent = extra.recent,
        )
    }

    val state: StateFlow<SettingsOverview> = combine(baseState, updateManager.availableUpdate) { overview, update ->
        overview.copy(availableUpdateVersion = update?.version)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsOverview())

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }
    }

    fun setUpdateInterval(interval: UpdateCheckInterval) = updateManager.setInterval(interval)

    fun checkUpdateNow(languageTag: String) = updateManager.checkNow(languageTag)

    fun openUpdatePrompt() = updateManager.openPrompt()

    /** 让衣柜页显示全部或只看收藏（随后切到衣柜页） */
    fun showWardrobe(favoritesOnly: Boolean) = wardrobeRequests.show(favoritesOnly)

    /** 让试穿页滚到试穿记录（随后切到试穿页） */
    fun showTryOnHistory() = tryOnRequests.showHistory()
}

@Composable
fun SettingsScreen(
    onNavigate: (Any) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenDedupe: () -> Unit,
    onOpenTryOn: () -> Unit,
    onOpenWardrobe: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val updatePromptVisible by viewModel.updatePromptVisible.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var themeDialog by remember { mutableStateOf(false) }
    var languageDialog by remember { mutableStateOf(false) }
    var updateSheet by remember { mutableStateOf(false) }
    var language by remember(LocalConfiguration.current) { mutableStateOf(AppLanguage.current()) }

    // 发现新版并由根层弹出更新弹层时自动收起频率设置弹层，避免双层 BottomSheet 叠加
    LaunchedEffect(updatePromptVisible, updateSheet, availableUpdate) {
        if (updatePromptVisible && updateSheet && availableUpdate != null) updateSheet = false
    }

    MeContent(
        state = state,
        language = language,
        actions = MeActions(
            onNavigate = onNavigate,
            onOpenDrawer = onOpenDrawer,
            onOpenDedupe = onOpenDedupe,
            onOpenWardrobe = { favoritesOnly ->
                viewModel.showWardrobe(favoritesOnly)
                onOpenWardrobe()
            },
            onOpenTryOnHistory = {
                viewModel.showTryOnHistory()
                onOpenTryOn()
            },
            onTheme = { themeDialog = true },
            onDynamicColor = viewModel::setDynamicColor,
            onLanguage = { languageDialog = true },
            onUpdateSettings = { updateSheet = true },
        ),
    )

    if (updateSheet) {
        AutoUpdateSettingsSheet(
            interval = state.settings.updateCheckInterval,
            lastCheckAt = state.settings.lastUpdateCheckAt,
            updateState = updateState,
            availableUpdate = availableUpdate,
            onSelectInterval = viewModel::setUpdateInterval,
            onCheckNow = {
                val tag = context.resources.configuration.locales[0]?.toLanguageTag() ?: Locale.getDefault().toLanguageTag()
                viewModel.checkUpdateNow(tag)
            },
            onOpenUpdateSheet = viewModel::openUpdatePrompt,
            onDismiss = { updateSheet = false },
        )
    }

    if (languageDialog) {
        ActionSheet(
            onDismissRequest = { languageDialog = false },
            title = stringResource(R.string.settings_language),
            actions = AppLanguage.entries.map { option ->
                SheetAction(option.label(), {
                    language = option
                    option.apply()
                }, selected = language == option)
            },
        )
    }

    if (themeDialog) {
        ActionSheet(
            onDismissRequest = { themeDialog = false },
            title = stringResource(R.string.settings_theme),
            actions = ThemeMode.entries.map { mode ->
                SheetAction(mode.localizedLabel(), { viewModel.setThemeMode(mode) }, selected = state.settings.themeMode == mode)
            },
        )
    }
}

/** “我的”页的操作；默认空实现便于截图测试 */
internal class MeActions(
    val onNavigate: (Any) -> Unit = {},
    val onOpenDrawer: () -> Unit = {},
    val onOpenDedupe: () -> Unit = {},
    /** 打开衣柜页；参数为是否只看收藏 */
    val onOpenWardrobe: (Boolean) -> Unit = {},
    /** 打开试穿页并滚到试穿记录 */
    val onOpenTryOnHistory: () -> Unit = {},
    val onTheme: () -> Unit = {},
    val onDynamicColor: (Boolean) -> Unit = {},
    val onLanguage: () -> Unit = {},
    val onUpdateSettings: () -> Unit = {},
)

/**
 * “我的”页面：顶栏是菜单与标题；下面是衣橱概览卡片（名称与同步状态、数量统计、最近添加）、
 * 常用入口四宫格，再往下是设置分组。与 ViewModel 分离，便于截图测试。
 */
@Composable
internal fun MeContent(state: SettingsOverview, actions: MeActions, language: AppLanguage = AppLanguage.SYSTEM) {
    val onNavigate = actions.onNavigate
    var geekAiExpanded by remember { mutableStateOf(false) }
    val busyTasks = state.analysisTasks + state.imageTasks

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { MeTopBar(actions.onOpenDrawer, busyTasks > 0) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            OverviewCard(state, actions)
            Spacer(Modifier.height(12.dp))
            Shortcuts(state, actions)
            Spacer(Modifier.height(12.dp))
            SettingsGroup {
                SettingsItem(
                    title = stringResource(R.string.settings_language),
                    value = language.label(),
                    icon = R.drawable.ic_language,
                    onClick = actions.onLanguage,
                )
            }
            SectionHeader(stringResource(R.string.settings_section_ai))
            SettingsGroup {
                SettingsItem(
                    title = stringResource(R.string.settings_ai_providers),
                    subtitle = if (state.providerCount == 0) stringResource(R.string.settings_ai_providers_empty)
                    else stringResource(R.string.settings_ai_providers_summary, state.providerCount, state.defaultProviderName ?: ""),
                    icon = R.drawable.ic_ai,
                    onClick = { onNavigate(AiProvidersRoute) },
                )
                GroupDivider()
                SettingsItem(
                    title = stringResource(R.string.v2_settings_geek_ai_toggle),
                    icon = R.drawable.ic_tune,
                    onClick = { geekAiExpanded = !geekAiExpanded },
                    trailing = {
                        AppIcon(
                            if (geekAiExpanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more,
                            null,
                            tint = MaterialTheme.colorScheme.outline,
                            size = 19.dp,
                        )
                    },
                )
                AnimatedVisibility(geekAiExpanded) {
                    Column {
                        GroupDivider()
                        SettingsItem(
                            title = stringResource(R.string.settings_prompts),
                            subtitle = stringResource(R.string.settings_prompts_summary),
                            icon = R.drawable.ic_edit_note,
                            onClick = { onNavigate(PromptTemplatesRoute) },
                        )
                        GroupDivider()
                        SettingsItem(
                            title = stringResource(R.string.settings_recognition),
                            subtitle = stringResource(R.string.settings_recognition_summary),
                            icon = R.drawable.ic_tune,
                            onClick = { onNavigate(RecognitionSettingsRoute) },
                        )
                        GroupDivider()
                        SettingsItem(
                            title = stringResource(R.string.settings_ai_log),
                            subtitle = stringResource(R.string.settings_ai_log_summary),
                            icon = R.drawable.ic_description,
                            onClick = { onNavigate(AiLogRoute) },
                        )
                    }
                }
            }

            SectionHeader(stringResource(R.string.settings_section_wardrobe))
            SettingsGroup {
                SettingsItem(
                    title = stringResource(R.string.settings_categories),
                    subtitle = stringResource(R.string.settings_count, state.categoryCount),
                    icon = R.drawable.ic_cat_top,
                    onClick = { onNavigate(TaxonomyRoute(TaxonomyKind.CATEGORY.name)) },
                )
                GroupDivider()
                SettingsItem(
                    title = stringResource(R.string.settings_styles),
                    subtitle = stringResource(R.string.settings_count, state.styleCount),
                    icon = R.drawable.ic_palette,
                    onClick = { onNavigate(TaxonomyRoute(TaxonomyKind.STYLE.name)) },
                )
                GroupDivider()
                SettingsItem(
                    title = stringResource(R.string.settings_locations),
                    subtitle = stringResource(R.string.settings_count, state.locationCount),
                    icon = R.drawable.ic_wardrobe,
                    onClick = { onNavigate(TaxonomyRoute(TaxonomyKind.LOCATION.name)) },
                )
                GroupDivider()
                SettingsItem(
                    title = stringResource(R.string.settings_bodies),
                    subtitle = stringResource(R.string.settings_count, state.bodyCount),
                    icon = R.drawable.ic_mannequin,
                    onClick = { onNavigate(BodyProfilesRoute) },
                )
            }

            SectionHeader(stringResource(R.string.settings_section_data))
            SettingsGroup {
                SettingsItem(
                    title = stringResource(R.string.settings_sync),
                    subtitle = when (state.settings.sync.type) {
                        SyncBackendType.NONE -> stringResource(R.string.settings_sync_off)
                        else -> state.settings.sync.type.localizedLabel() + when {
                            !state.settings.sync.isReady -> " · " + stringResource(R.string.settings_sync_not_signed_in)
                            else -> state.settings.lastSyncMessage?.let { " · $it" }.orEmpty()
                        }
                    },
                    icon = R.drawable.ic_cloud,
                    onClick = { onNavigate(SyncSettingsRoute) },
                )
            }

            SectionHeader(stringResource(R.string.settings_section_appearance))
            SettingsGroup {
                SettingsItem(
                    title = stringResource(R.string.settings_theme),
                    value = state.settings.themeMode.localizedLabel(),
                    icon = R.drawable.ic_dark_mode,
                    onClick = actions.onTheme,
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    GroupDivider()
                    SettingsItem(
                        title = stringResource(R.string.settings_dynamic_color),
                        subtitle = stringResource(R.string.settings_dynamic_color_summary),
                        icon = R.drawable.ic_palette,
                        onClick = { actions.onDynamicColor(!state.settings.dynamicColor) },
                        trailing = {
                            AppSwitch(checked = state.settings.dynamicColor, onCheckedChange = actions.onDynamicColor)
                        },
                    )
                }
                GroupDivider()
                SettingsItem(
                    title = stringResource(R.string.v2_update_settings_item),
                    subtitle = if (state.availableUpdateVersion != null) {
                        stringResource(R.string.v2_update_status_available, state.availableUpdateVersion)
                    } else {
                        state.settings.updateCheckInterval.descriptiveLabel()
                    },
                    value = state.availableUpdateVersion?.let { "v$it" } ?: state.settings.updateCheckInterval.shortLabel(),
                    icon = if (state.availableUpdateVersion != null) R.drawable.ic_sparkle else R.drawable.ic_refresh,
                    onClick = actions.onUpdateSettings,
                )
                GroupDivider()
                SettingsItem(
                    title = stringResource(R.string.settings_about),
                    icon = R.drawable.ic_info,
                    onClick = { onNavigate(AboutRoute) },
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun MeTopBar(onOpenDrawer: () -> Unit, tailorBusy: Boolean) {
    AtelierBackdrop(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onOpenDrawer) {
                AppIcon(R.drawable.ic_menu, stringResource(R.string.nav_menu))
            }
            Column(Modifier.weight(1f).padding(start = 4.dp)) {
                Text(
                    stringResource(R.string.nav_me),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    stringResource(R.string.v2_me_motto),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            InteractiveRongrong(
                mood = if (tailorBusy) RongrongMood.STYLING else null,
                scene = RongrongScene.ME,
                spriteSize = 44.dp,
            )
        }
    }
}

/**
 * 私人衣帽间手帐名片卡：
 * 展示标志、名称与安心隐私徽章、四格缝线统计贴纸，以及挂在麻绳木夹上的最近 4 件美衣拍立得。
 */
@Composable
private fun OverviewCard(state: SettingsOverview, actions: MeActions) {
    val extra = MaterialTheme.extraColors
    Surface(
        shape = MaterialTheme.shapes.large,
        color = extra.card,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .atelierFrame(color = extra.starAmber.copy(alpha = 0.30f), inset = 5.dp, cornerRadius = 17.dp),
    ) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .tactileClickable(preset = TactilePreset.ListRow, role = Role.Button, onClick = { actions.onNavigate(SyncSettingsRoute) })
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_logo),
                    contentDescription = null,
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)),
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    val sync = state.settings.sync
                    val syncOff = sync.type == SyncBackendType.NONE
                    val pillText = when {
                        syncOff -> stringResource(R.string.me_sync_off)
                        !sync.isReady -> sync.type.localizedLabel() + " · " + stringResource(R.string.settings_sync_not_signed_in)
                        else -> "☁️ " + sync.type.localizedLabel() + (state.settings.lastSyncMessage?.let { " · $it" }.orEmpty())
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (syncOff) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                        },
                        contentColor = if (syncOff) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        },
                    ) {
                        Text(
                            pillText,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }
                AppIcon(R.drawable.ic_chevron_right, null, tint = MaterialTheme.colorScheme.outline, size = 20.dp)
            }
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)) {
                Stat(state.garmentCount, stringResource(R.string.me_stat_garments), { actions.onOpenWardrobe(false) }, Modifier.weight(1f))
                Stat(state.favoriteCount, stringResource(R.string.me_stat_favorites), { actions.onOpenWardrobe(true) }, Modifier.weight(1f))
                Stat(state.outfitCount, stringResource(R.string.me_stat_outfits), actions.onOpenTryOnHistory, Modifier.weight(1f))
                Stat(state.bodyCount, stringResource(R.string.me_stat_models), { actions.onNavigate(BodyProfilesRoute) }, Modifier.weight(1f))
            }
            if (state.recent.isNotEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .tactileClickable(preset = TactilePreset.ListRow, role = Role.Button, onClick = { actions.onOpenWardrobe(false) })
                        .padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.me_recent),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        stringResource(R.string.me_recent_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AppIcon(R.drawable.ic_chevron_right, null, tint = MaterialTheme.colorScheme.outline, size = 16.dp)
                }
                val itemFallback = stringResource(R.string.me_recent)
                MiniLookbookStrip(
                    recent = state.recent,
                    fallbackLabel = { idx -> "$itemFallback $idx" },
                    onOpenGarment = { id -> actions.onNavigate(GarmentDetailRoute(id)) },
                )
            }
        }
    }
}

@Composable
private fun Stat(value: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .tactileClickable(
                preset = TactilePreset.PetalPill,
                role = Role.Button,
                clipShape = MaterialTheme.shapes.medium,
                onClick = onClick,
            )
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** 常用入口四宫格：后台任务、模特、试穿记录、以图查重 */
@Composable
private fun Shortcuts(state: SettingsOverview, actions: MeActions) {
    val tasks = state.analysisTasks + state.imageTasks
    val extra = MaterialTheme.extraColors
    Surface(
        shape = MaterialTheme.shapes.large,
        color = extra.card,
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp)) {
            Shortcut(
                icon = R.drawable.ic_checklist,
                badgeBg = MaterialTheme.colorScheme.primaryContainer,
                badgeFg = MaterialTheme.colorScheme.onPrimaryContainer,
                title = stringResource(R.string.tasks_title),
                subtitle = if (tasks > 0) stringResource(R.string.me_quick_tasks_running, tasks) else stringResource(R.string.me_quick_tasks_none),
                onClick = { actions.onNavigate(TaskCenterRoute()) },
                modifier = Modifier.weight(1f),
            )
            Shortcut(
                icon = R.drawable.ic_mannequin,
                badgeBg = extra.starAmberSoft,
                badgeFg = extra.brand,
                title = stringResource(R.string.settings_bodies),
                subtitle = if (state.bodyCount > 0) stringResource(R.string.me_quick_models, state.bodyCount) else stringResource(R.string.me_quick_models_none),
                onClick = { actions.onNavigate(BodyProfilesRoute) },
                modifier = Modifier.weight(1f),
            )
            Shortcut(
                icon = R.drawable.ic_sparkle,
                badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
                badgeFg = MaterialTheme.colorScheme.onTertiaryContainer,
                title = stringResource(R.string.tryon_history),
                subtitle = if (state.outfitCount > 0) stringResource(R.string.me_quick_outfits, state.outfitCount) else stringResource(R.string.me_quick_outfits_none),
                onClick = actions.onOpenTryOnHistory,
                modifier = Modifier.weight(1f),
            )
            Shortcut(
                icon = R.drawable.ic_scan,
                badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                badgeFg = MaterialTheme.colorScheme.onSecondaryContainer,
                title = stringResource(R.string.search_tab_image),
                subtitle = stringResource(R.string.me_quick_dedupe),
                onClick = actions.onOpenDedupe,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Shortcut(
    @DrawableRes icon: Int,
    badgeBg: androidx.compose.ui.graphics.Color,
    badgeFg: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .tactileClickable(
                preset = TactilePreset.PetalPill,
                role = Role.Button,
                clipShape = MaterialTheme.shapes.medium,
                onClick = onClick,
            )
            .padding(horizontal = 2.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(badgeBg),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(icon, null, tint = badgeFg, size = 21.dp)
        }
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(1.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
