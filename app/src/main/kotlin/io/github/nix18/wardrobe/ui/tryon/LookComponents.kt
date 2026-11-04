package io.github.nix18.wardrobe.ui.tryon

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.Expression
import io.github.nix18.wardrobe.core.model.HemStyle
import io.github.nix18.wardrobe.core.model.LookOverride
import io.github.nix18.wardrobe.core.model.Makeup
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.core.model.OuterStyle
import io.github.nix18.wardrobe.core.model.PhotoStyle
import io.github.nix18.wardrobe.core.model.Retouch
import io.github.nix18.wardrobe.core.model.Styling
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.FormValueRow
import io.github.nix18.wardrobe.ui.components.SelectField
import io.github.nix18.wardrobe.ui.components.TagPill

/** 模特的外观风格：妆容、美颜、表情、画面风格各一行下拉选择 */
@Composable
internal fun ModelLookCard(look: ModelLook, onChange: (ModelLook) -> Unit) {
    FormCard(title = stringResource(R.string.body_section_look), footer = stringResource(R.string.body_look_hint)) {
        SelectField(
            label = stringResource(R.string.look_makeup),
            value = look.makeup,
            options = Makeup.entries,
            optionLabel = { it.label },
            onSelect = { onChange(look.copy(makeup = it)) },
            modifier = Modifier.fillMaxWidth(),
        )
        SelectField(
            label = stringResource(R.string.look_retouch),
            value = look.retouch,
            options = Retouch.entries,
            optionLabel = { it.label },
            onSelect = { onChange(look.copy(retouch = it)) },
            modifier = Modifier.fillMaxWidth(),
        )
        SelectField(
            label = stringResource(R.string.look_expression),
            value = look.expression,
            options = Expression.entries,
            optionLabel = { it.label },
            onSelect = { onChange(look.copy(expression = it)) },
            modifier = Modifier.fillMaxWidth(),
        )
        SelectField(
            label = stringResource(R.string.look_style),
            value = look.style,
            options = PhotoStyle.entries,
            optionLabel = { it.label },
            onSelect = { onChange(look.copy(style = it)) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** 头肩特写：圆形头像 + 说明（模特编辑页的“模特形象”卡片里） */
@Composable
internal fun HeadReferenceRow(path: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        GeneratedImage(
            path = path,
            aiGenerated = false,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.body_head_title), style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(R.string.body_head_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 试穿页的“妆容与表情”行：没有调整时显示“跟随模特”，否则列出与模特（[base]）不同的项 */
@Composable
internal fun LookOverrideRow(base: ModelLook, override: LookOverride, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val changed = listOfNotNull(
        override.makeup?.takeIf { it != base.makeup }?.label,
        override.retouch?.takeIf { it != base.retouch }?.label,
        override.expression?.takeIf { it != base.expression }?.label,
        override.style?.takeIf { it != base.style }?.label,
    )
    FormValueRow(
        label = stringResource(R.string.tryon_look),
        value = if (changed.isEmpty()) stringResource(R.string.tryon_look_follow) else changed.joinToString(" · "),
        onClick = onClick,
        modifier = modifier,
    )
}

/**
 * 临时调整这次试穿的外观（不修改模特）：每组第一个选项是“跟随模特”，并注明模特当前的设置。
 * [base] 为模特的外观风格。
 */
@Composable
internal fun LookOverrideSheet(
    base: ModelLook,
    override: LookOverride,
    onChange: (LookOverride) -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.tryon_look)) {
        LookOverrideContent(base, override, onChange, onDismiss)
    }
}

/** [LookOverrideSheet] 的内容（截图测试直接渲染） */
@Composable
internal fun LookOverrideContent(
    base: ModelLook,
    override: LookOverride,
    onChange: (LookOverride) -> Unit,
    onDone: () -> Unit,
) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        Text(
            stringResource(R.string.tryon_look_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LookGroup(R.string.look_makeup, base.makeup, override.makeup, Makeup.entries, { it.label }) { onChange(override.copy(makeup = it)) }
        LookGroup(R.string.look_retouch, base.retouch, override.retouch, Retouch.entries, { it.label }) { onChange(override.copy(retouch = it)) }
        LookGroup(R.string.look_expression, base.expression, override.expression, Expression.entries, { it.label }) {
            onChange(override.copy(expression = it))
        }
        LookGroup(R.string.look_style, base.style, override.style, PhotoStyle.entries, { it.label }) { onChange(override.copy(style = it)) }
        Row(
            Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { onChange(LookOverride()) }, enabled = !override.isEmpty) {
                Text(stringResource(R.string.tryon_look_reset))
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = onDone, modifier = Modifier.heightIn(min = 44.dp)) { Text(stringResource(R.string.action_done)) }
        }
    }
}

/** 试穿页的“穿法”行：列出对选中衣物生效的穿法（外套、上衣下摆）；[slots] 为选中衣物的位置 */
@Composable
internal fun StylingRow(styling: Styling, slots: Set<TryOnSlot>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val parts = listOfNotNull(
        stringResource(R.string.tryon_styling_outer_value, styling.outer.label).takeIf { Styling.appliesToOuter(slots) },
        stringResource(R.string.tryon_styling_hem_value, styling.hem.label).takeIf { Styling.appliesToHem(slots) },
    )
    FormValueRow(label = stringResource(R.string.tryon_styling), value = parts.joinToString(" · "), onClick = onClick, modifier = modifier)
}

/** 选择这次试穿的穿法：只列出对选中衣物生效的组 */
@Composable
internal fun StylingSheet(styling: Styling, slots: Set<TryOnSlot>, onChange: (Styling) -> Unit, onDismiss: () -> Unit) {
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.tryon_styling)) {
        StylingContent(styling, slots, onChange, onDismiss)
    }
}

/** [StylingSheet] 的内容（截图测试直接渲染） */
@Composable
internal fun StylingContent(styling: Styling, slots: Set<TryOnSlot>, onChange: (Styling) -> Unit, onDone: () -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        Text(
            stringResource(R.string.tryon_styling_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (Styling.appliesToOuter(slots)) {
            OptionGroup(R.string.tryon_styling_outer, styling.outer, OuterStyle.entries, { it.label }) { onChange(styling.copy(outer = it)) }
        }
        if (Styling.appliesToHem(slots)) {
            OptionGroup(R.string.tryon_styling_hem, styling.hem, HemStyle.entries, { it.label }) { onChange(styling.copy(hem = it)) }
        }
        Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp), horizontalArrangement = Arrangement.End) {
            Button(onClick = onDone, modifier = Modifier.heightIn(min = 44.dp)) { Text(stringResource(R.string.action_done)) }
        }
    }
}

/** 一组单选项：标题 + 可换行的标签 */
@Composable
private fun <T> OptionGroup(title: Int, selected: T, options: List<T>, label: (T) -> String, onSelect: (T) -> Unit) {
    Text(
        stringResource(title),
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option -> TagPill(text = label(option), selected = option == selected, onClick = { onSelect(option) }) }
    }
}

/** 一组选项：标题 + 可换行的标签；[selected] 为 null 表示跟随模特 */
@Composable
private fun <T> LookGroup(
    title: Int,
    base: T,
    selected: T?,
    options: List<T>,
    label: (T) -> String,
    onSelect: (T?) -> Unit,
) {
    Text(
        stringResource(title),
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TagPill(
            text = stringResource(R.string.tryon_look_follow_value, label(base)),
            // 与模特相同的选择也等于跟随模特（切换了模特，或模特的外观之后改过）
            selected = selected == null || selected == base,
            onClick = { onSelect(null) },
        )
        options.filter { it != base }.forEach { option ->
            TagPill(text = label(option), selected = option == selected, onClick = { onSelect(option) })
        }
    }
    Spacer(Modifier.height(2.dp))
}
