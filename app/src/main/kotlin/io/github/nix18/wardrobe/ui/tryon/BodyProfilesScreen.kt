package io.github.nix18.wardrobe.ui.tryon

import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.stringResource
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
import io.github.nix18.wardrobe.core.domain.ModelPresets
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.tryon.ModelImageGenerator
import io.github.nix18.wardrobe.data.tryon.ModelJob
import io.github.nix18.wardrobe.ui.components.ActionSheet
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.BottomActionBar
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.ImageLabel
import io.github.nix18.wardrobe.ui.components.SheetAction
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.atelier.BreezePreset
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.breezeCard
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.tactilePress
import io.github.nix18.wardrobe.ui.theme.FeedCardShape
import io.github.nix18.wardrobe.ui.theme.extraColors
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BodyProfilesUiState(
    val loading: Boolean = true,
    val profiles: List<BodyProfile> = emptyList(),
    val jobs: Map<String, ModelJob> = emptyMap(),
    val hasImageProvider: Boolean = false,
)

@HiltViewModel
class BodyProfilesViewModel @Inject constructor(
    private val repository: BodyProfileRepository,
    private val generator: ModelImageGenerator,
    providers: AiProviderRepository,
) : ViewModel() {

    val state: StateFlow<BodyProfilesUiState> = combine(repository.profiles, generator.jobs, providers.providers) { list, jobs, p ->
        BodyProfilesUiState(loading = false, profiles = list, jobs = jobs, hasImageProvider = p.any { it.apiFormat.generatesImages })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BodyProfilesUiState())

    /** 新建的模特 id（跳转到编辑页查看生成进度） */
    private val _created = Channel<String>(Channel.BUFFERED)
    val created = _created.receiveAsFlow()

    fun setDefault(id: String) {
        viewModelScope.launch { repository.setDefault(id) }
    }

    fun delete(id: String) {
        generator.cancel(id)
        viewModelScope.launch { repository.delete(id) }
    }

    /** 按预置创建模特；已配置图像服务时立即开始生成三视图 */
    fun addPreset(preset: ModelPresets.Preset) {
        viewModelScope.launch {
            val saved = repository.save(ModelPresets.toProfile(preset))
            if (state.value.hasImageProvider) generator.generate(saved.id)
            _created.send(saved.id)
        }
    }
}

@Composable
fun BodyProfilesScreen(
    onBack: () -> Unit,
    onEdit: (String?) -> Unit,
    viewModel: BodyProfilesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf<BodyProfile?>(null) }
    var adding by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { viewModel.created.collect { onEdit(it) } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { SubPageTopBar(stringResource(R.string.body_list_title), onBack) },
        bottomBar = { BottomActionBar(stringResource(R.string.body_add), onClick = { adding = true }, icon = R.drawable.ic_person_add) },
    ) { padding ->
        if (!state.loading && state.profiles.isEmpty()) {
            EmptyState(
                icon = R.drawable.ic_pose,
                title = stringResource(R.string.body_empty_title),
                message = stringResource(R.string.body_empty_message),
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            items(state.profiles, key = { it.id }) { profile ->
                ModelCard(
                    profile = profile,
                    generating = state.jobs[profile.id]?.running == true,
                    onClick = { onEdit(profile.id) },
                    onSetDefault = { viewModel.setDefault(profile.id) },
                    onDelete = { deleting = profile },
                )
            }
        }
    }

    if (adding) {
        AddModelSheet(
            onPreset = { preset ->
                adding = false
                viewModel.addPreset(preset)
            },
            onCustom = {
                adding = false
                onEdit(null)
            },
            onDismiss = { adding = false },
        )
    }

    deleting?.let { profile ->
        ConfirmDialog(
            title = stringResource(R.string.body_delete_title, profile.name),
            message = stringResource(R.string.body_delete_message),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = { viewModel.delete(profile.id) },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun ModelCard(
    profile: BodyProfile,
    generating: Boolean,
    onClick: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val cardInteraction = remember { MutableInteractionSource() }
    val moreInteraction = remember { MutableInteractionSource() }
    // 与衣柜信息流一致的卡片：4dp 圆角，图片在上，名称与尺寸在下，带微风与触感回弹
    Card(
        onClick = onClick,
        interactionSource = cardInteraction,
        shape = FeedCardShape,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.extraColors.card),
        modifier = Modifier.breezeCard(
            phaseKey = profile.id,
            interactionSource = cardInteraction,
            preset = BreezePreset.GalleryPolaroid,
        ),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(3f / 4f)) {
            ModelImageOrPlaceholder(profile.frontImage, Modifier.fillMaxSize())
            if (generating) GeneratingOverlay()
            if (profile.isDefault) {
                ImageLabel(stringResource(R.string.body_default), Modifier.align(Alignment.TopStart).padding(6.dp))
            }
        }
        Row(Modifier.padding(start = 12.dp, top = 8.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(profile.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    stringResource(R.string.body_summary, profile.gender.localizedLabel(), profile.heightCm.format(), profile.weightKg.format()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            IconButton(
                onClick = { menu = true },
                interactionSource = moreInteraction,
                modifier = Modifier.tactilePress(moreInteraction, TactilePreset.RoundButton),
            ) {
                AppIcon(R.drawable.ic_more_horiz, stringResource(R.string.action_more), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
            }
            if (menu) {
                ActionSheet(
                    onDismissRequest = { menu = false },
                    title = profile.name,
                    actions = listOfNotNull(
                        if (!profile.isDefault) SheetAction(stringResource(R.string.body_set_default), onSetDefault) else null,
                        SheetAction(stringResource(R.string.action_edit), onClick),
                        SheetAction(stringResource(R.string.action_delete), onDelete, destructive = true),
                    ),
                )
            }
        }
    }
}

@Composable
private fun AddModelSheet(
    onPreset: (ModelPresets.Preset) -> Unit,
    onCustom: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.body_add)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
            SheetOption(
                icon = R.drawable.ic_add_photo_alternate,
                title = stringResource(R.string.body_add_custom),
                subtitle = stringResource(R.string.body_add_custom_desc),
                onClick = onCustom,
            )
            Spacer(Modifier.fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.background))
            Text(
                stringResource(R.string.body_add_presets),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(start = 20.dp, top = 14.dp),
            )
            Text(
                stringResource(R.string.body_add_presets_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            ModelPresets.all.forEach { builtIn ->
                val preset = builtIn.localized()
                SheetOption(
                    icon = R.drawable.ic_mannequin,
                    title = preset.name,
                    subtitle = "${preset.gender.localizedLabel()} · ${preset.heightCm.format()}cm · ${preset.weightKg.format()}kg\n${preset.appearance}",
                    onClick = { onPreset(preset) },
                )
            }
        }
    }
}

/** 弹层里的选项行：圆形图标 + 标题 + 两行说明 */
@Composable
private fun SheetOption(icon: Int, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .tactileClickable(preset = TactilePreset.ListRow, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(icon, null, tint = MaterialTheme.extraColors.brand, size = 21.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 保留一位小数并去掉多余的 “.0” */
internal fun Float.format(): String {
    val rounded = kotlin.math.round(this * 10f) / 10f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else rounded.toString()
}
