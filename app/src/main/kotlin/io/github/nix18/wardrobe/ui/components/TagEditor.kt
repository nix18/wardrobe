package io.github.nix18.wardrobe.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.ui.theme.extraColors

/**
 * 多维标签编辑：每个维度一行，已选值为浅红胶囊（点按删除），末尾“+ 添加”打开添加对话框（带输入建议）。
 * [compact] 为 true 时只显示有值的维度 + “添加其他维度”。
 */
@Composable
fun TagEditor(
    tags: GarmentTags,
    suggestions: (TagDimension) -> List<String>,
    onAdd: (TagDimension, String) -> Unit,
    onRemove: (TagDimension, String) -> Unit,
    modifier: Modifier = Modifier,
    dimensions: List<TagDimension> = TagDimension.entries,
) {
    var adding by remember { mutableStateOf<TagDimension?>(null) }
    var showAll by remember { mutableStateOf(false) }
    val visible = if (showAll) dimensions else dimensions.filter { tags[it].isNotEmpty() || it in PRIMARY }

    Column(modifier) {
        visible.forEach { dimension ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                Text(
                    dimension.localizedLabel(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.extraColors.formLabel,
                    modifier = Modifier.width(56.dp).padding(top = 10.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                ) {
                    // 已有的值为柔和主色胶囊，点按删除；颜色与季节维度未满 2 项时直接内联展示 4 个高频快捷候选，免去每次弹窗
                    val currentValues = tags[dimension]
                    currentValues.forEach { value ->
                        TagPill(
                            text = value,
                            selected = true,
                            onClick = { onRemove(dimension, value) },
                            trailing = { AppIcon(R.drawable.ic_close, stringResource(R.string.action_delete), size = 12.dp) },
                        )
                    }
                    if (currentValues.isEmpty() && (dimension == TagDimension.COLOR || dimension == TagDimension.SEASON)) {
                        suggestions(dimension)
                            .filter { it !in currentValues }
                            .take(2)
                            .forEach { quick ->
                                TagPill(
                                    text = "+ $quick",
                                    selected = false,
                                    onClick = { onAdd(dimension, quick) },
                                )
                            }
                    }
                    TagPill(
                        text = stringResource(R.string.tag_add),
                        selected = false,
                        onClick = { adding = dimension },
                        leading = { AppIcon(R.drawable.ic_add, null, size = 13.dp) },
                    )
                }
            }
        }
        if (!showAll && visible.size < dimensions.size) {
            TextButton(onClick = { showAll = true }) { Text(stringResource(R.string.tag_show_all_dimensions)) }
        }
    }

    adding?.let { dimension ->
        AddTagDialog(
            dimension = dimension,
            existing = tags[dimension],
            suggestions = suggestions(dimension),
            onAdd = { onAdd(dimension, it) },
            onDismiss = { adding = null },
        )
    }
}

private val PRIMARY = setOf(TagDimension.CATEGORY, TagDimension.COLOR, TagDimension.SEASON, TagDimension.MATERIAL)

@Composable
fun AddTagDialog(
    dimension: TagDimension,
    existing: List<String>,
    suggestions: List<String>,
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf("") }
    AppDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.tag_add_title, dimension.localizedLabel()),
        confirmText = stringResource(R.string.action_add),
        confirmEnabled = text.isNotBlank(),
        onConfirm = { onAdd(text.trim()); onDismiss() },
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            AppTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.tag_custom_value)) },
                modifier = Modifier.fillMaxWidth(),
            )
            val remaining = suggestions.filter { it !in existing }
            if (remaining.isNotEmpty()) {
                Text(
                    stringResource(R.string.tag_suggestions),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    remaining.forEach { s ->
                        TagPill(text = s, selected = false, onClick = { onAdd(s); onDismiss() })
                    }
                }
            }
        }
    }
}
