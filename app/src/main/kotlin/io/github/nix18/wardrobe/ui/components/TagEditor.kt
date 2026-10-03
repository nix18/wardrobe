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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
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

/**
 * 多维标签编辑：每个维度一行，已选值为可删除的 InputChip，末尾“+”打开添加对话框（带输入建议）。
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
                    dimension.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(56.dp).padding(top = 14.dp),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    tags[dimension].forEach { value ->
                        InputChip(
                            selected = false,
                            onClick = { onRemove(dimension, value) },
                            label = { Text(value) },
                            trailingIcon = { AppIcon(R.drawable.ic_close, stringResource(R.string.action_delete), size = 16.dp) },
                        )
                    }
                    AssistChip(
                        onClick = { adding = dimension },
                        label = { Text(stringResource(R.string.tag_add)) },
                        leadingIcon = { AppIcon(R.drawable.ic_add, null, size = 16.dp) },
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tag_add_title, dimension.label)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.tag_custom_value)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                val remaining = suggestions.filter { it !in existing }
                if (remaining.isNotEmpty()) {
                    Text(
                        stringResource(R.string.tag_suggestions),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        remaining.forEach { s ->
                            SuggestionChip(onClick = { onAdd(s); onDismiss() }, label = { Text(s) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = text.isNotBlank(), onClick = { onAdd(text.trim()); onDismiss() }) {
                Text(stringResource(R.string.action_add))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
