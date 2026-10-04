package io.github.nix18.wardrobe.ui.settings

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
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
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.GroupDivider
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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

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
)

private data class Extras(
    val analysisTasks: Int,
    val imageTasks: Int,
    val garments: Int,
    val favorites: Int,
    val outfits: Int,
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
fun SettingsScreen(onNavigate: (Any) -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var themeDialog by remember { mutableStateOf(false) }

    MeContent(
        state = state,
        onNavigate = onNavigate,
        onTheme = { themeDialog = true },
        onDynamicColor = viewModel::setDynamicColor,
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

/** “我的”页面内容（与 ViewModel 分离，便于截图测试） */
@Composable
internal fun MeContent(
    state: SettingsOverview,
    onNavigate: (Any) -> Unit,
    onTheme: () -> Unit,
    onDynamicColor: (Boolean) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.nav_me)) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                actions = {
                    val tasks = state.analysisTasks + state.imageTasks
                    IconButton(onClick = { onNavigate(TaskCenterRoute()) }) {
                        BadgedBox(badge = { if (tasks > 0) Badge { Text(tasks.toString()) } }) {
                            AppIcon(R.drawable.ic_checklist, stringResource(R.string.tasks_title))
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            ProfileHeader(state, onSync = { onNavigate(SyncSettingsRoute) })
            SectionHeader(stringResource(R.string.settings_section_ai))
            SettingsGroup {
                SettingsItem(
                    title = stringResource(R.string.settings_ai_providers),
                    subtitle = if (state.providerCount == 0) stringResource(R.string.settings_ai_providers_empty)
                    else stringResource(R.string.settings_ai_providers_summary, state.providerCount, state.defaultProviderName ?: ""),
                    icon = R.drawable.ic_smart_toy,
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
                    icon = R.drawable.ic_category,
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
                    icon = R.drawable.ic_location_on,
                    onClick = { onNavigate(TaxonomyRoute(TaxonomyKind.LOCATION.name)) },
                )
                GroupDivider()
                SettingsItem(
                    title = stringResource(R.string.settings_bodies),
                    subtitle = stringResource(R.string.settings_count, state.bodyCount),
                    icon = R.drawable.ic_straighten,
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
                    icon = R.drawable.ic_cloud_sync,
                    onClick = { onNavigate(SyncSettingsRoute) },
                )
            }

            SectionHeader(stringResource(R.string.settings_section_appearance))
            SettingsGroup {
                SettingsItem(
                    title = stringResource(R.string.settings_theme),
                    value = state.settings.themeMode.label,
                    icon = R.drawable.ic_dark_mode,
                    onClick = onTheme,
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    GroupDivider()
                    SettingsItem(
                        title = stringResource(R.string.settings_dynamic_color),
                        subtitle = stringResource(R.string.settings_dynamic_color_summary),
                        icon = R.drawable.ic_palette,
                        onClick = { onDynamicColor(!state.settings.dynamicColor) },
                        trailing = {
                            Switch(checked = state.settings.dynamicColor, onCheckedChange = onDynamicColor)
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

/** “我的”页顶部：应用标志与名称、同步状态，以及衣物 / 收藏 / 试穿 / 模特数量 */
@Composable
private fun ProfileHeader(state: SettingsOverview, onSync: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = null,
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                val sync = state.settings.sync
                Text(
                    when {
                        sync.type == SyncBackendType.NONE -> stringResource(R.string.me_sync_off)
                        !sync.isReady -> sync.type.label + " · " + stringResource(R.string.settings_sync_not_signed_in)
                        else -> sync.type.label + (state.settings.lastSyncMessage?.let { " · $it" }.orEmpty())
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onSync),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            Stat(state.garmentCount, stringResource(R.string.me_stat_garments))
            Stat(state.favoriteCount, stringResource(R.string.me_stat_favorites))
            Stat(state.outfitCount, stringResource(R.string.me_stat_outfits))
            Stat(state.bodyCount, stringResource(R.string.me_stat_models))
        }
    }
}

@Composable
private fun Stat(value: Int, label: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(value.toString(), style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

