package io.github.nix18.wardrobe.ui.settings

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import io.github.nix18.wardrobe.data.tasks.AnalysisTaskRepository
import io.github.nix18.wardrobe.data.tryon.ModelImageGenerator
import io.github.nix18.wardrobe.data.tryon.TryOnGenerator
import io.github.nix18.wardrobe.ui.CountBadge
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.GroupDivider
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.SectionHeader
import io.github.nix18.wardrobe.ui.components.SettingsGroup
import io.github.nix18.wardrobe.ui.components.SettingsItem
import io.github.nix18.wardrobe.ui.navigation.AboutRoute
import io.github.nix18.wardrobe.ui.navigation.AiLogRoute
import io.github.nix18.wardrobe.ui.navigation.AiProvidersRoute
import io.github.nix18.wardrobe.ui.navigation.BodyProfilesRoute
import io.github.nix18.wardrobe.ui.navigation.PromptTemplatesRoute
import io.github.nix18.wardrobe.ui.navigation.RecognitionSettingsRoute
import io.github.nix18.wardrobe.ui.navigation.SyncSettingsRoute
import io.github.nix18.wardrobe.ui.navigation.TaskCenterRoute
import io.github.nix18.wardrobe.ui.navigation.TaxonomyRoute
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
    /** 最近添加的几件衣物封面，“我的”页顶部背景用 */
    val recentCovers: List<String> = emptyList(),
)

private data class Extras(
    val analysisTasks: Int,
    val imageTasks: Int,
    val garments: Int,
    val favorites: Int,
    val outfits: Int,
    val covers: List<String>,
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
    garments: GarmentRepository,
    outfits: OutfitRepository,
) : ViewModel() {

    private val extras = combine(
        analysisTasks.tasks,
        tryOn.jobs,
        models.jobs,
        garments.summaries,
        outfits.outfits,
    ) { analysis, tryOnJobs, modelJobs, garmentList, outfitList ->
        Extras(
            analysisTasks = analysis.size,
            imageTasks = tryOnJobs.size + modelJobs.size,
            garments = garmentList.size,
            favorites = garmentList.count { it.favorite },
            outfits = outfitList.size,
            covers = garmentList.sortedByDescending { it.createdAt }.mapNotNull { it.thumbName }.take(3),
        )
    }

    val state: StateFlow<SettingsOverview> = combine(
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
            recentCovers = extra.covers,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsOverview())

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }
    }
}

@Composable
fun SettingsScreen(
    onNavigate: (Any) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenDedupe: () -> Unit,
    onOpenTryOn: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var themeDialog by remember { mutableStateOf(false) }

    MeContent(
        state = state,
        actions = MeActions(
            onNavigate = onNavigate,
            onOpenDrawer = onOpenDrawer,
            onOpenDedupe = onOpenDedupe,
            onOpenTryOn = onOpenTryOn,
            onTheme = { themeDialog = true },
            onDynamicColor = viewModel::setDynamicColor,
        ),
    )

    if (themeDialog) {
        AlertDialog(
            onDismissRequest = { themeDialog = false },
            title = { Text(stringResource(R.string.settings_theme)) },
            text = {
                Column {
                    ThemeMode.entries.forEach { mode ->
                        ListItem(
                            headlineContent = { Text(mode.label) },
                            leadingContent = {
                                RadioButton(
                                    selected = state.settings.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode); themeDialog = false },
                                )
                            },
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { themeDialog = false }) { Text(stringResource(R.string.action_close)) } },
        )
    }
}

/** “我的”页的操作；默认空实现便于截图测试 */
internal class MeActions(
    val onNavigate: (Any) -> Unit = {},
    val onOpenDrawer: () -> Unit = {},
    val onOpenDedupe: () -> Unit = {},
    val onOpenTryOn: () -> Unit = {},
    val onTheme: () -> Unit = {},
    val onDynamicColor: (Boolean) -> Unit = {},
)

/**
 * “我的”页面（参考同类应用个人主页）：顶部是压暗的衣物封面拼贴，上面放头像、名称、数量统计、
 * 标签与三个快捷卡片；下面是设置分组。与 ViewModel 分离，便于截图测试。
 */
@Composable
internal fun MeContent(state: SettingsOverview, actions: MeActions) {
    val onNavigate = actions.onNavigate
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            ProfileHeader(state, actions)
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
                        else -> state.settings.sync.type.label + when {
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
                    value = state.settings.themeMode.label,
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
                            Switch(checked = state.settings.dynamicColor, onCheckedChange = actions.onDynamicColor)
                        },
                    )
                }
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

/** 顶部始终是深色背景上的白字（与同类应用个人主页一致，浅色主题下也一样） */
private val HeaderText = Color.White
private val HeaderSubtle = Color.White.copy(alpha = 0.62f)
private val HeaderChip = Color.White.copy(alpha = 0.14f)

@Composable
private fun ProfileHeader(state: SettingsOverview, actions: MeActions) {
    val tasks = state.analysisTasks + state.imageTasks
    Box(Modifier.fillMaxWidth()) {
        HeaderBackdrop(state.recentCovers, Modifier.matchParentSize())
        Column(Modifier.fillMaxWidth().statusBarsPadding().padding(bottom = 18.dp)) {
            Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = actions.onOpenDrawer) {
                    AppIcon(R.drawable.ic_menu, stringResource(R.string.nav_menu), tint = HeaderText)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = actions.onOpenDedupe) {
                    AppIcon(R.drawable.ic_scan, stringResource(R.string.search_tab_image), tint = HeaderText)
                }
                IconButton(onClick = { actions.onNavigate(TaskCenterRoute()) }) {
                    Box {
                        AppIcon(R.drawable.ic_checklist, stringResource(R.string.tasks_title), tint = HeaderText)
                        if (tasks > 0) CountBadge(tasks, Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-6).dp))
                    }
                }
            }
            Row(Modifier.padding(start = 18.dp, end = 18.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_logo),
                    contentDescription = null,
                    modifier = Modifier.size(76.dp).clip(CircleShape),
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.app_name), color = HeaderText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    val sync = state.settings.sync
                    Row(
                        Modifier.clip(MaterialTheme.shapes.extraSmall).clickable { actions.onNavigate(SyncSettingsRoute) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            when {
                                sync.type == SyncBackendType.NONE -> stringResource(R.string.me_sync_off)
                                !sync.isReady -> sync.type.label + " · " + stringResource(R.string.settings_sync_not_signed_in)
                                else -> sync.type.label + (state.settings.lastSyncMessage?.let { " · $it" }.orEmpty())
                            },
                            color = HeaderSubtle,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        AppIcon(R.drawable.ic_chevron_right, null, tint = HeaderSubtle, size = 14.dp)
                    }
                }
            }
            Row(
                Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Stat(state.garmentCount, stringResource(R.string.me_stat_garments))
                Stat(state.favoriteCount, stringResource(R.string.me_stat_favorites))
                Stat(state.outfitCount, stringResource(R.string.me_stat_outfits))
                Stat(state.bodyCount, stringResource(R.string.me_stat_models))
            }
            Row(Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeaderPill(
                    icon = R.drawable.ic_ai,
                    text = state.defaultProviderName?.let { stringResource(R.string.me_tag_ai, it) } ?: stringResource(R.string.me_tag_ai_none),
                    onClick = { actions.onNavigate(AiProvidersRoute) },
                )
                HeaderPill(
                    icon = R.drawable.ic_dark_mode,
                    text = stringResource(R.string.me_tag_theme, state.settings.themeMode.label),
                    onClick = actions.onTheme,
                )
            }
            Row(Modifier.padding(start = 14.dp, end = 14.dp, top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickCard(
                    icon = R.drawable.ic_checklist,
                    title = stringResource(R.string.tasks_title),
                    subtitle = if (tasks > 0) stringResource(R.string.me_quick_tasks_running, tasks) else stringResource(R.string.me_quick_tasks_none),
                    onClick = { actions.onNavigate(TaskCenterRoute()) },
                    modifier = Modifier.weight(1f),
                )
                QuickCard(
                    icon = R.drawable.ic_mannequin,
                    title = stringResource(R.string.settings_bodies),
                    subtitle = if (state.bodyCount > 0) stringResource(R.string.me_quick_models, state.bodyCount) else stringResource(R.string.me_quick_models_none),
                    onClick = { actions.onNavigate(BodyProfilesRoute) },
                    modifier = Modifier.weight(1f),
                )
                QuickCard(
                    icon = R.drawable.ic_hanger,
                    title = stringResource(R.string.tryon_history),
                    subtitle = if (state.outfitCount > 0) stringResource(R.string.me_quick_outfits, state.outfitCount) else stringResource(R.string.me_quick_outfits_none),
                    onClick = actions.onOpenTryOn,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** 顶部背景：最近几件衣物的封面并排铺满，模糊（Android 12+）后压暗；没有衣物时为深灰 */
@Composable
private fun HeaderBackdrop(covers: List<String>, modifier: Modifier = Modifier) {
    val blurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Box(modifier.background(Color(0xFF2A292E))) {
        if (covers.isNotEmpty()) {
            Row(Modifier.matchParentSize().blur(28.dp)) {
                covers.forEach { LocalImage(it, null, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
        // 不支持模糊时压得更暗，保证白字清晰
        val top = if (blurSupported) 0.42f else 0.6f
        Box(
            Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = top), Color.Black.copy(alpha = top + 0.25f)))),
        )
    }
}

@Composable
private fun Stat(value: Int, label: String) {
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(value.toString(), color = HeaderText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Text(label, color = HeaderSubtle, fontSize = 13.sp, modifier = Modifier.padding(bottom = 1.dp))
    }
}

@Composable
private fun HeaderPill(@DrawableRes icon: Int, text: String, onClick: () -> Unit) {
    Row(
        Modifier
            .heightIn(min = 30.dp)
            .clip(CircleShape)
            .background(HeaderChip)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(icon, null, tint = HeaderText.copy(alpha = 0.85f), size = 14.dp)
        Spacer(Modifier.width(4.dp))
        Text(text, color = HeaderText.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 1)
    }
}

/** 顶部的快捷卡片（对应同类应用主页的“浏览记录 / 群聊 / 钱包”） */
@Composable
private fun QuickCard(@DrawableRes icon: Int, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(HeaderChip)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(icon, null, tint = HeaderText, size = 16.dp)
            Spacer(Modifier.width(5.dp))
            Text(title, color = HeaderText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = HeaderSubtle, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
