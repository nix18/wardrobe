package io.github.nix18.wardrobe.ui.tryon

import androidx.compose.ui.res.stringResource
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.BackgroundTemplate
import io.github.nix18.wardrobe.data.background.BackgroundJob
import io.github.nix18.wardrobe.data.background.BackgroundRenderer
import io.github.nix18.wardrobe.ui.components.AppDialog
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppSwitch
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.TagPill
import java.io.File

@Composable
internal fun BackgroundImage(template: BackgroundTemplate, modifier: Modifier = Modifier) {
    if (template.isPreset) {
        val bitmap = remember(template.id) { BackgroundRenderer.bitmap(template, 384, 512) }
        Image(bitmap.asImageBitmap(), template.localizedName(), modifier, contentScale = ContentScale.Crop)
    } else AsyncImage(File(LocalContext.current.filesDir, template.image), template.localizedName(), modifier, contentScale = ContentScale.Crop)
}

@Composable
internal fun BackgroundSelectionRow(template: BackgroundTemplate?, selected: Boolean, jobs: Int, onClick: () -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, modifier = Modifier.padding(horizontal = 10.dp)) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(46.dp, 58.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                if (template != null) BackgroundImage(template, Modifier.fillMaxSize()) else AppIcon(R.drawable.ic_photo_library, null)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.background_optional), style = MaterialTheme.typography.titleSmall)
                Text(template?.localizedName() ?: if (selected) stringResource(R.string.background_missing) else stringResource(R.string.background_default),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (jobs > 0) Text(stringResource(R.string.background_task_count, jobs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            AppIcon(R.drawable.ic_chevron_right, stringResource(R.string.background_choose))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BackgroundPickerSheet(
    templates: List<BackgroundTemplate>, selectedId: String?, jobs: List<BackgroundJob>,
    onSelect: (String?) -> Unit, onImport: () -> Unit, onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit, onCancelJob: (String) -> Unit, onRetryJob: (String) -> Unit, onDismiss: () -> Unit,
) {
    var previewId by rememberSaveable { mutableStateOf<String?>(null) }
    templates.firstOrNull { it.id == previewId }?.let { template ->
        BackgroundPreviewDialog(template, onSelect = { onSelect(template.id) }, onRename = { onRename(template.id, it); previewId = null },
            onDelete = { onDelete(template.id); previewId = null }, onDismiss = { previewId = null })
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 680.dp), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text(stringResource(R.string.background_choose_tryon), style = MaterialTheme.typography.headlineSmall) }
            item { Text(stringResource(R.string.background_fixed_camera), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                TagPill(stringResource(R.string.background_default_short), selected = selectedId == null, onClick = { onSelect(null) })
                OutlinedButton(onClick = onImport, shape = androidx.compose.foundation.shape.CircleShape) { AppIcon(R.drawable.ic_add_photo_alternate, null, size = 18.dp); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.background_add_photo)) }
            } }
            items(jobs, key = { it.id }) { job ->
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(job.name, style = MaterialTheme.typography.titleSmall)
                        Text(job.error ?: if (job.queued) stringResource(R.string.background_queued) else if (job.extract) stringResource(R.string.background_extracting) else stringResource(R.string.background_saving), style = MaterialTheme.typography.bodySmall)
                        Row { if (job.error != null) TextButton(onClick = { onRetryJob(job.id) }) { Text(stringResource(R.string.action_retry)) }
                            TextButton(onClick = { onCancelJob(job.id) }) { Text(if (job.error == null) stringResource(R.string.action_cancel) else stringResource(R.string.action_close)) } }
                    }
                }
            }
            items(templates.chunked(2), key = { it.first().id }) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { template ->
                        val selected = selectedId == template.id
                        Column(Modifier.weight(1f)) {
                            BackgroundImage(template, Modifier.fillMaxWidth().aspectRatio(1.2f).clip(MaterialTheme.shapes.medium)
                                .border(if (selected) 2.dp else 0.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                                .clickable { onSelect(template.id) }.semantics { this.selected = selected })
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(template.localizedName(), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                                IconButton(onClick = { previewId = template.id }) { AppIcon(R.drawable.ic_more_horiz, stringResource(R.string.background_manage, template.localizedName()), size = 20.dp) }
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BackgroundPreviewDialog(template: BackgroundTemplate, onSelect: () -> Unit, onRename: (String) -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable(template.id) { mutableStateOf(template.name) }
    var deleting by remember { mutableStateOf(false) }
    AppDialog(onDismissRequest = onDismiss, title = stringResource(R.string.background_preview), confirmText = if (name != template.name) stringResource(R.string.background_save_name) else stringResource(R.string.background_use),
        onConfirm = { if (name != template.name) onRename(name) else onSelect() }, dismissText = stringResource(R.string.action_close), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BackgroundImage(template, Modifier.fillMaxWidth().height(260.dp).clip(MaterialTheme.shapes.medium))
            if (template.isPreset) Text(template.localizedName()) else {
                AppTextField(value = name, onValueChange = { name = it.take(30) }, label = { Text(stringResource(R.string.taxonomy_name)) }, singleLine = true)
                TextButton(onClick = { if (deleting) onDelete() else deleting = true }) { Text(if (deleting) stringResource(R.string.background_confirm_delete) else stringResource(R.string.background_delete)) }
            }
        }
    }
}

@Composable
internal fun BackgroundImportDialog(uri: Uri, onCreate: (String, Boolean) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable(uri.toString()) { mutableStateOf("") }
    var extract by rememberSaveable(uri.toString()) { mutableStateOf(true) }
    AppDialog(onDismissRequest = onDismiss, title = stringResource(R.string.background_import), confirmText = if (extract) stringResource(R.string.background_extract) else stringResource(R.string.background_save), onConfirm = { onCreate(name, extract) },
        dismissText = stringResource(R.string.action_cancel), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(uri, stringResource(R.string.background_source), Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Fit)
            AppTextField(value = name, onValueChange = { name = it.take(30) }, label = { Text(stringResource(R.string.taxonomy_name)) }, placeholder = { Text(stringResource(R.string.background_name_example)) }, singleLine = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(stringResource(R.string.background_remove_people), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.background_remove_off_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                AppSwitch(extract, onCheckedChange = { extract = it })
            }
            Text(if (extract) stringResource(R.string.background_extract_notice) else stringResource(R.string.background_keep_notice),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
