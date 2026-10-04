package io.github.nix18.wardrobe.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
) : ViewModel() {

    private val taskCounts = combine(analysisTasks.tasks, tryOn.jobs, models.jobs) { analysis, tryOnJobs, modelJobs ->
        analysis.size to tryOnJobs.size + modelJobs.size
    }

    val state: StateFlow<SettingsOverview> = combine(
        settingsRepository.settings,
        providers.providers,
        taxonomy.snapshot,
        bodies.profiles,
        taskCounts,
    ) { settings, providerList, snapshot, bodyList, (analysisCount, imageCount) ->
        SettingsOverview(
            settings = settings,
            providerCount = providerList.size,
            defaultProviderName = providerList.firstOrNull { it.id == settings.defaultProviderId }?.name
                ?: providerList.firstOrNull()?.name,
            categoryCount = snapshot.categories.size,
            styleCount = snapshot.styles.size,
            locationCount = snapshot.locations.size,
            bodyCount = bodyList.size,
            analysisTasks = analysisCount,
            imageTasks = imageCount,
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_settings)) },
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
                    subtitle = state.settings.themeMode.label,
                    icon = R.drawable.ic_dark_mode,
                    onClick = { themeDialog = true },
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    GroupDivider()
                    SettingsItem(
                        title = stringResource(R.string.settings_dynamic_color),
                        subtitle = stringResource(R.string.settings_dynamic_color_summary),
                        icon = R.drawable.ic_palette,
                        onClick = { viewModel.setDynamicColor(!state.settings.dynamicColor) },
                        trailing = {
                            Switch(checked = state.settings.dynamicColor, onCheckedChange = viewModel::setDynamicColor)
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
