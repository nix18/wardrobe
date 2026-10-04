package io.github.nix18.wardrobe.ui.tasks

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.data.tasks.AnalysisTask
import io.github.nix18.wardrobe.data.tryon.StepState
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.BackButton
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SectionHeader
import io.github.nix18.wardrobe.ui.components.TextTabs
import io.github.nix18.wardrobe.ui.navigation.TaskCenterTab
import io.github.nix18.wardrobe.ui.tryon.GeneratedImage
import io.github.nix18.wardrobe.ui.tryon.ViewProgressRows

/**
 * 后台任务：打标签与生图分两个二级标签页，按“进行中 → 排队中 → 失败”分组。
 * 成功的任务不在这里保留，结果直接体现在衣物标签、试穿记录与模特形象上。
 */
@Composable
fun TaskCenterScreen(
    onBack: () -> Unit,
    onOpenGarment: (String) -> Unit,
    onOpenOutfit: (String) -> Unit,
    onOpenModel: (String) -> Unit,
    onOpenAiSettings: () -> Unit,
    viewModel: TaskCenterViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tab by viewModel.tab.collectAsStateWithLifecycle()
    val title = stringResource(R.string.tasks_title)
    Scaffold(
        topBar = {
            // 与同类应用“群聊”页一致：返回箭头 + 居中的二级标签页，不另设标题行
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BackButton(onBack)
                    TextTabs(
                        titles = listOf(
                            tabLabel(R.string.tasks_tab_analysis, state.analysis.size),
                            tabLabel(R.string.tasks_tab_images, state.images.size),
                        ),
                        selected = tab,
                        onSelect = viewModel::selectTab,
                        fontSize = 16,
                        modifier = Modifier.weight(1f).semantics { paneTitle = title },
                    )
                    Spacer(Modifier.width(48.dp))
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                state.loading -> LoadingBox()
                tab == TaskCenterTab.ANALYSIS -> AnalysisTaskList(state, viewModel, onOpenGarment, onOpenAiSettings)
                else -> ImageTaskList(state, viewModel, onOpenOutfit, onOpenModel)
            }
        }
    }
}

@Composable
private fun tabLabel(@StringRes label: Int, count: Int): String {
    val text = stringResource(label)
    return if (count > 0) stringResource(R.string.tasks_tab_count, text, count) else text
}

// ---------------------------------------------------------------------- 识图打标

@Composable
private fun AnalysisTaskList(
    state: TaskCenterUiState,
    viewModel: TaskCenterViewModel,
    onOpenGarment: (String) -> Unit,
    onOpenAiSettings: () -> Unit,
) {
    if (state.analysis.isEmpty()) {
        EmptyState(
            icon = R.drawable.ic_checklist,
            title = stringResource(R.string.tasks_analysis_empty_title),
            message = stringResource(R.string.tasks_analysis_empty_message),
        )
        return
    }
    val running = state.analysis.filter { it.status == AnalysisStatus.RUNNING }
    val queued = state.analysis.filter { it.status == AnalysisStatus.PENDING }
    val failed = state.analysis.filter { it.status == AnalysisStatus.FAILED }
    val runningTitle = stringResource(R.string.tasks_section_running)
    val queuedTitle = stringResource(R.string.tasks_section_queued, queued.size)
    val failedTitle = stringResource(R.string.tasks_section_failed, failed.size)

    LazyColumn(contentPadding = PaddingValues(bottom = 32.dp), modifier = Modifier.fillMaxSize()) {
        if (!state.aiConfigured && queued.isNotEmpty()) {
            item(key = "no_ai") {
                NoticeCard(
                    text = stringResource(R.string.tasks_no_ai),
                    icon = R.drawable.ic_warning,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    action = { TextButton(onClick = onOpenAiSettings) { Text(stringResource(R.string.tasks_setup_ai)) } },
                )
            }
        }
        if (state.analysisStalled) {
            item(key = "stalled") {
                NoticeCard(
                    text = stringResource(R.string.tasks_stalled),
                    icon = R.drawable.ic_warning,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    action = { TextButton(onClick = viewModel::resumeAnalysis) { Text(stringResource(R.string.tasks_resume)) } },
                )
            }
        }

        analysisSection("running", runningTitle, running, onOpenGarment) { task ->
            IconButton(onClick = { viewModel.cancelAnalysis(task.garmentId) }) {
                AppIcon(R.drawable.ic_close, stringResource(R.string.tasks_cancel))
            }
        }
        analysisSection(
            key = "queued",
            title = queuedTitle,
            tasks = queued,
            onOpen = onOpenGarment,
            headerAction = { TextButton(onClick = viewModel::cancelAllQueuedAnalysis) { Text(stringResource(R.string.tasks_cancel_all)) } },
        ) { task ->
            IconButton(onClick = { viewModel.cancelAnalysis(task.garmentId) }) {
                AppIcon(R.drawable.ic_close, stringResource(R.string.tasks_cancel))
            }
        }
        analysisSection(
            key = "failed",
            title = failedTitle,
            tasks = failed,
            onOpen = onOpenGarment,
            headerAction = {
                Row {
                    TextButton(onClick = viewModel::dismissAllFailedAnalysis) { Text(stringResource(R.string.tasks_dismiss_all)) }
                    TextButton(onClick = viewModel::retryAllAnalysis) { Text(stringResource(R.string.tasks_retry_all)) }
                }
            },
        ) { task ->
            IconButton(onClick = { viewModel.retryAnalysis(task.garmentId) }) {
                AppIcon(R.drawable.ic_refresh, stringResource(R.string.action_retry))
            }
            IconButton(onClick = { viewModel.dismissAnalysis(task.garmentId) }) {
                AppIcon(R.drawable.ic_close, stringResource(R.string.tasks_dismiss))
            }
        }

        item(key = "footer") { Footer(R.string.tasks_analysis_footer) }
    }
}

private fun LazyListScope.analysisSection(
    key: String,
    title: String,
    tasks: List<AnalysisTask>,
    onOpen: (String) -> Unit,
    headerAction: @Composable () -> Unit = {},
    actions: @Composable RowScope.(AnalysisTask) -> Unit,
) {
    if (tasks.isEmpty()) return
    item(key = "${key}_header") { SectionHeader(title, action = headerAction) }
    items(tasks, key = { "${key}_${it.garmentId}" }) { task ->
        AnalysisTaskRow(task, onClick = { onOpen(task.garmentId) }, actions = { actions(task) })
    }
}

@Composable
private fun AnalysisTaskRow(task: AnalysisTask, onClick: () -> Unit, actions: @Composable RowScope.() -> Unit) {
    ListItem(
        headlineContent = { Text(task.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            when (task.status) {
                AnalysisStatus.RUNNING -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 1.5.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.tasks_analyzing))
                }
                AnalysisStatus.PENDING -> Text(
                    task.position?.let { stringResource(R.string.tasks_position, it) } ?: stringResource(R.string.tasks_waiting),
                )
                else -> Text(
                    task.error ?: stringResource(R.string.tasks_failed_unknown),
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        leadingContent = {
            LocalImage(task.thumbName, task.name, Modifier.size(48.dp).clip(MaterialTheme.shapes.small))
        },
        trailingContent = { Row(verticalAlignment = Alignment.CenterVertically, content = actions) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

// ---------------------------------------------------------------------- 生图

@Composable
private fun ImageTaskList(
    state: TaskCenterUiState,
    viewModel: TaskCenterViewModel,
    onOpenOutfit: (String) -> Unit,
    onOpenModel: (String) -> Unit,
) {
    if (state.images.isEmpty()) {
        EmptyState(
            icon = R.drawable.ic_checklist,
            title = stringResource(R.string.tasks_images_empty_title),
            message = stringResource(R.string.tasks_images_empty_message),
        )
        return
    }
    val running = state.images.filter { it.state == ImageTaskItem.State.RUNNING }
    val queued = state.images.filter { it.state == ImageTaskItem.State.QUEUED }
    val failed = state.images.filter { it.state == ImageTaskItem.State.FAILED }
    val runningTitle = stringResource(R.string.tasks_section_running)
    val queuedTitle = stringResource(R.string.tasks_section_queued, queued.size)
    val failedTitle = stringResource(R.string.tasks_section_failed, failed.size)
    val open: (ImageTaskItem) -> Unit = { item ->
        when (item.kind) {
            ImageTaskItem.Kind.TRY_ON -> item.outfitId?.let(onOpenOutfit)
            ImageTaskItem.Kind.MODEL -> onOpenModel(item.modelId)
        }
    }

    LazyColumn(contentPadding = PaddingValues(bottom = 32.dp), modifier = Modifier.fillMaxSize()) {
        imageSection("running", runningTitle, running, viewModel, open)
        imageSection(
            key = "queued",
            title = queuedTitle,
            tasks = queued,
            viewModel = viewModel,
            onOpen = open,
            headerAction = { TextButton(onClick = viewModel::cancelAllQueuedImages) { Text(stringResource(R.string.tasks_cancel_all)) } },
        )
        imageSection(
            key = "failed",
            title = failedTitle,
            tasks = failed,
            viewModel = viewModel,
            onOpen = open,
            headerAction = {
                Row {
                    TextButton(onClick = viewModel::dismissAllFailedImages) { Text(stringResource(R.string.tasks_dismiss_all)) }
                    TextButton(onClick = viewModel::retryAllFailedImages) { Text(stringResource(R.string.tasks_retry_all)) }
                }
            },
        )
        item(key = "footer") { Footer(R.string.tasks_images_footer) }
    }
}

private fun LazyListScope.imageSection(
    key: String,
    title: String,
    tasks: List<ImageTaskItem>,
    viewModel: TaskCenterViewModel,
    onOpen: (ImageTaskItem) -> Unit,
    headerAction: @Composable () -> Unit = {},
) {
    if (tasks.isEmpty()) return
    item(key = "${key}_header") { SectionHeader(title, action = headerAction) }
    items(tasks, key = { "${key}_${it.key}" }) { item ->
        ImageTaskCard(
            item = item,
            onOpen = { onOpen(item) },
            onCancel = { viewModel.cancelImage(item) },
            onRetry = { viewModel.retryImage(item) },
            onDismiss = { viewModel.dismissImage(item) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun ImageTaskCard(
    item: ImageTaskItem,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = item.progress
    val status = when (item.state) {
        ImageTaskItem.State.QUEUED ->
            item.position?.let { stringResource(R.string.tasks_position, it) } ?: stringResource(R.string.tasks_waiting)
        ImageTaskItem.State.RUNNING -> stringResource(R.string.tryon_step_running)
        ImageTaskItem.State.FAILED ->
            if (progress.error != null || progress.views.values.none { it == StepState.Done }) stringResource(R.string.tryon_progress_failed)
            else stringResource(R.string.tryon_progress_partial)
    }
    val canOpen = item.kind == ImageTaskItem.Kind.MODEL || item.outfitId != null
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clip(MaterialTheme.shapes.small).clickable(enabled = canOpen, onClick = onOpen),
            ) {
                Thumb(item.thumbPath)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        stringResource(if (item.kind == ImageTaskItem.Kind.TRY_ON) R.string.tasks_kind_tryon else R.string.tasks_kind_model),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        when (item.state) {
                            ImageTaskItem.State.RUNNING -> {
                                CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                Spacer(Modifier.width(6.dp))
                            }
                            ImageTaskItem.State.QUEUED -> {
                                AppIcon(R.drawable.ic_hourglass, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 14.dp)
                                Spacer(Modifier.width(6.dp))
                            }
                            ImageTaskItem.State.FAILED -> Unit
                        }
                        Text(
                            status,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.state == ImageTaskItem.State.FAILED) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (item.state != ImageTaskItem.State.QUEUED) ViewProgressRows(progress)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.align(Alignment.End)) {
                if (item.state == ImageTaskItem.State.FAILED) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.tasks_dismiss)) }
                    if (item.kind == ImageTaskItem.Kind.TRY_ON && item.outfitId != null) {
                        TextButton(onClick = onOpen) { Text(stringResource(R.string.tasks_view_partial)) }
                    }
                    val retryable = progress.retryableViews.size
                    if (retryable > 0) {
                        FilledTonalButton(onClick = onRetry) { Text(stringResource(R.string.tasks_retry_views, retryable)) }
                    }
                } else {
                    TextButton(onClick = onCancel) { Text(stringResource(R.string.tasks_cancel)) }
                }
            }
        }
    }
}

/** 模特形象缩略图（3:4） */
@Composable
private fun Thumb(path: String?) {
    val modifier = Modifier.size(width = 48.dp, height = 64.dp).clip(MaterialTheme.shapes.small)
    if (path != null) {
        GeneratedImage(path, modifier)
    } else {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
            AppIcon(R.drawable.ic_person, null, tint = MaterialTheme.colorScheme.outline, size = 24.dp)
        }
    }
}

@Composable
private fun Footer(@StringRes text: Int) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
    )
}
