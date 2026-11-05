package io.github.nix18.wardrobe.ui.tryon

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
import io.github.nix18.wardrobe.ui.components.AppTextField
import java.io.File

@Composable
internal fun BackgroundImage(template: BackgroundTemplate, modifier: Modifier = Modifier) {
    if (template.isPreset) {
        val bitmap = remember(template.id) { BackgroundRenderer.bitmap(template, 384, 512) }
        Image(bitmap.asImageBitmap(), template.name, modifier, contentScale = ContentScale.Crop)
    } else AsyncImage(File(LocalContext.current.filesDir, template.image), template.name, modifier, contentScale = ContentScale.Crop)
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
                Text("试穿背景 · 可选", style = MaterialTheme.typography.titleSmall)
                Text(template?.name ?: if (selected) "背景已删除或尚未同步，请重新选择" else "默认浅灰背景",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (jobs > 0) Text("$jobs 个背景任务，可查看进度", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            AppIcon(R.drawable.ic_chevron_right, "选择背景")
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
            item { Text("选择试穿背景", style = MaterialTheme.typography.headlineSmall) }
            item { Text("三个视角使用同一背景，相机固定，人物原地转身。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selectedId == null, onClick = { onSelect(null) }, label = { Text("默认浅灰") })
                OutlinedButton(onClick = onImport) { AppIcon(R.drawable.ic_add_photo_alternate, null, size = 18.dp); Spacer(Modifier.width(6.dp)); Text("从照片添加") }
            } }
            items(jobs, key = { it.id }) { job ->
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(job.name, style = MaterialTheme.typography.titleSmall)
                        Text(job.error ?: if (job.queued) "排队中…" else if (job.extract) "正在提取空背景，可离开此页面" else "正在保存背景…", style = MaterialTheme.typography.bodySmall)
                        Row { if (job.error != null) TextButton(onClick = { onRetryJob(job.id) }) { Text("重试") }
                            TextButton(onClick = { onCancelJob(job.id) }) { Text(if (job.error == null) "取消" else "关闭") } }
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
                                Text(template.name, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                                IconButton(onClick = { previewId = template.id }) { AppIcon(R.drawable.ic_more_horiz, "预览或管理 ${template.name}", size = 20.dp) }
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
    AppDialog(onDismissRequest = onDismiss, title = "背景预览", confirmText = if (name != template.name) "保存名称" else "使用背景",
        onConfirm = { if (name != template.name) onRename(name) else onSelect() }, dismissText = "关闭", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BackgroundImage(template, Modifier.fillMaxWidth().height(260.dp).clip(MaterialTheme.shapes.medium))
            if (template.isPreset) Text(template.name) else {
                AppTextField(value = name, onValueChange = { name = it.take(30) }, label = { Text("名称") }, singleLine = true)
                TextButton(onClick = { if (deleting) onDelete() else deleting = true }) { Text(if (deleting) "确认删除背景" else "删除背景") }
            }
        }
    }
}

@Composable
internal fun BackgroundImportDialog(uri: Uri, onCreate: (String, Boolean) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable(uri.toString()) { mutableStateOf("") }
    var extract by rememberSaveable(uri.toString()) { mutableStateOf(true) }
    AppDialog(onDismissRequest = onDismiss, title = "从照片添加背景", confirmText = if (extract) "提取背景" else "保存背景", onConfirm = { onCreate(name, extract) },
        dismissText = "取消", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(uri, "背景来源照片", Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Fit)
            AppTextField(value = name, onValueChange = { name = it.take(30) }, label = { Text("名称") }, placeholder = { Text("例如：公园小路") }, singleLine = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("移除照片中的人物", style = MaterialTheme.typography.titleSmall)
                    Text("照片已经是空场景时可关闭", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Switch(extract, onCheckedChange = { extract = it })
            }
            Text(if (extract) "将照片发给试穿所用的 AI 服务，生成一次空背景。保存后重复使用，不额外修改试穿成品。" else "直接保存原图；使用此背景试穿时，才发送给你配置的 AI 服务。",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
