package io.github.nix18.wardrobe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.theme.extraColors

/**
 * 输入框（同类应用表单样式）：标签在上方为灰色小字，输入区为浅灰圆角填充、无边框；
 * 参数与 Material 的 OutlinedTextField 一致，便于替换。
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
) {
    val interaction = remember { MutableInteractionSource() }
    val colors = TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
        focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.outline,
        focusedSupportingTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unfocusedSupportingTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val textColor = when {
        !enabled -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.onSurface
    }
    val style = textStyle.merge(TextStyle(fontSize = 15.sp, lineHeight = 22.sp, color = textColor))
    if (LocalInFormCard.current) {
        FormTextRow(
            value, onValueChange, modifier, enabled, readOnly, style, label, placeholder, trailingIcon, suffix,
            supportingText, isError, visualTransformation, keyboardOptions, keyboardActions, singleLine, maxLines, minLines,
        )
        return
    }
    Column(modifier) {
        if (label != null) {
            CompositionLocalProvider(
                LocalContentColor provides if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                LocalTextStyle provides TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
            ) {
                Box(Modifier.padding(start = 2.dp, bottom = 6.dp)) { label() }
            }
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = style,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interaction,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            decorationBox = { inner ->
                TextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = inner,
                    enabled = enabled,
                    singleLine = singleLine,
                    visualTransformation = visualTransformation,
                    interactionSource = interaction,
                    isError = isError,
                    placeholder = placeholder,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    suffix = suffix,
                    supportingText = supportingText,
                    shape = MaterialTheme.shapes.extraSmall,
                    colors = colors,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    container = {
                        TextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interaction,
                            colors = colors,
                            shape = MaterialTheme.shapes.extraSmall,
                        )
                    },
                )
            },
        )
    }
}

/**
 * [TextFieldValue] 版本的输入框（需要控制光标，如在光标处插入变量）。
 * 在 [FormCard] 里显示为“标签在上、输入区在下”的多行块，否则为浅灰填充的输入框。
 */
@Composable
fun AppTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
) {
    val inCard = LocalInFormCard.current
    val style = textStyle.merge(TextStyle(fontSize = 15.sp, lineHeight = 22.sp, color = MaterialTheme.colorScheme.onSurface))
    Column(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().then(if (inCard) Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp) else Modifier)) {
            if (label != null) {
                val color = if (inCard) MaterialTheme.extraColors.formLabel else MaterialTheme.colorScheme.onSurfaceVariant
                CompositionLocalProvider(
                    LocalContentColor provides color,
                    LocalTextStyle provides TextStyle(fontSize = if (inCard) 15.sp else 13.sp, lineHeight = 20.sp, color = color),
                ) { Box(Modifier.padding(start = if (inCard) 0.dp else 2.dp, bottom = if (inCard) 8.dp else 6.dp)) { label() } }
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                textStyle = style,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                minLines = minLines,
                maxLines = maxLines,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (inCard) {
                            Modifier
                        } else {
                            Modifier
                                .clip(MaterialTheme.shapes.extraSmall)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        },
                    ),
                decorationBox = { inner ->
                    Box {
                        if (value.text.isEmpty() && placeholder != null) {
                            CompositionLocalProvider(
                                LocalContentColor provides MaterialTheme.extraColors.hint,
                                LocalTextStyle provides style.copy(color = MaterialTheme.extraColors.hint),
                            ) { placeholder() }
                        }
                        inner()
                    }
                },
            )
        }
        if (inCard) FormDivider()
    }
}

/**
 * 卡片里的输入行（同类应用“编辑资料”样式）：单行时左侧灰色标签、右侧无边框输入；
 * 多行时标签在上、输入区在下。行底部有分隔线。
 */
@Composable
private fun FormTextRow(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    style: TextStyle,
    label: (@Composable () -> Unit)?,
    placeholder: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    suffix: (@Composable () -> Unit)?,
    supportingText: (@Composable () -> Unit)?,
    isError: Boolean,
    visualTransformation: VisualTransformation,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    singleLine: Boolean,
    maxLines: Int,
    minLines: Int,
) {
    val multiline = !singleLine && (minLines > 1 || maxLines > 1)
    val labelColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.extraColors.formLabel
    val field: @Composable (Modifier) -> Unit = { fieldModifier ->
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = fieldModifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = style,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty() && placeholder != null) {
                        CompositionLocalProvider(
                            LocalContentColor provides MaterialTheme.extraColors.hint,
                            LocalTextStyle provides style.copy(color = MaterialTheme.extraColors.hint),
                        ) { placeholder() }
                    }
                    inner()
                }
            },
        )
    }
    val labelSlot: @Composable (Modifier) -> Unit = { labelModifier ->
        if (label != null) {
            CompositionLocalProvider(
                LocalContentColor provides labelColor,
                LocalTextStyle provides TextStyle(fontSize = 15.sp, lineHeight = 20.sp, color = labelColor),
            ) { Box(labelModifier) { label() } }
        }
    }
    Column(modifier.fillMaxWidth()) {
        if (multiline) {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)) {
                labelSlot(Modifier.padding(bottom = 8.dp))
                field(Modifier.fillMaxWidth())
            }
        } else {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(start = 16.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (label != null) labelSlot(Modifier.width(FormLabelWidth))
                field(Modifier.weight(1f).padding(vertical = 14.dp))
                if (suffix != null) {
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                        Box(Modifier.padding(start = 6.dp)) { suffix() }
                    }
                }
                if (trailingIcon != null) {
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) { trailingIcon() }
                }
            }
        }
        if (supportingText != null) {
            CompositionLocalProvider(
                LocalContentColor provides if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                LocalTextStyle provides TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
            ) {
                Box(Modifier.padding(start = if (multiline) 16.dp else 16.dp + FormLabelWidth, end = 16.dp, bottom = 12.dp)) {
                    supportingText()
                }
            }
        }
        FormDivider()
    }
}

/**
 * 下拉选择框（只读输入框外观 + DropdownMenu）。
 * 在 [FormCard] 里显示为“标签 + 当前值 + 箭头”的行，点按后从底部弹出选项列表。
 * 不使用 ExposedDropdownMenuBox，避免其锚点 API 在 Material3 版本间变化。
 */
@Composable
fun <T> SelectField(
    label: String,
    value: T,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    if (LocalInFormCard.current) {
        FormValueRow(
            label = label,
            value = optionLabel(value),
            onClick = { expanded = true },
            enabled = enabled,
            supporting = supportingText,
            modifier = modifier,
        )
        if (expanded) {
            ActionSheet(
                onDismissRequest = { expanded = false },
                title = label,
                actions = options.map { option -> SheetAction(optionLabel(option), { onSelect(option) }, selected = option == value) },
            )
        }
        return
    }
    Box(modifier) {
        AppTextField(
            value = optionLabel(value),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            supportingText = supportingText?.let { { Text(it) } },
            trailingIcon = { AppIcon(R.drawable.ic_expand_more, null, size = 20.dp) },
            modifier = Modifier.fillMaxWidth(),
        )
        // 覆盖一层可点击区域，避免只读输入框吞掉点击
        Box(
            Modifier
                .matchParentSize()
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { expanded = true },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            options.forEach { option ->
                val selected = option == value
                DropdownMenuItem(
                    text = {
                        Text(
                            optionLabel(option),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                    trailingIcon = { if (selected) AppIcon(R.drawable.ic_check, null, tint = MaterialTheme.colorScheme.primary, size = 18.dp) },
                )
            }
        }
    }
}

/**
 * 分段选择：浅灰轨道上的选项，选中项是凸起的白块并加粗（同类应用里的“综合 / 最新”等切换）。
 */
@Composable
fun <T> SegmentedChoice(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (LocalInFormCard.current) {
        // 卡片里：留出行边距，底部画分隔线
        Column(modifier.fillMaxWidth()) {
            CompositionLocalProvider(LocalInFormCard provides false) {
                SegmentedChoice(options, selected, label, onSelect, Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
            }
            FormDivider()
        }
        return
    }
    Row(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
    ) {
        options.forEach { option ->
            val on = option == selected
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (on) MaterialTheme.extraColors.raised else Color.Transparent)
                    .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(option) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label(option),
                    fontSize = 14.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
        }
    }
}

/** 开关（同类应用 / iOS 样式）：开为品牌红轨道，关为浅灰轨道，滑块始终是白色大圆 */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        // 有 thumbContent 时关闭状态的滑块也是大圆
        thumbContent = { Box(Modifier.size(SwitchDefaults.IconSize)) },
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = MaterialTheme.extraColors.brand,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = MaterialTheme.extraColors.trackOff,
            uncheckedBorderColor = Color.Transparent,
            disabledCheckedTrackColor = MaterialTheme.extraColors.brand.copy(alpha = 0.4f),
            disabledUncheckedTrackColor = MaterialTheme.extraColors.trackOff.copy(alpha = 0.6f),
            disabledUncheckedBorderColor = Color.Transparent,
        ),
    )
}
