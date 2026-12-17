package io.github.nix18.wardrobe.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.theme.extraColors

/*
 * 二级页面的表单：浅灰画布上的白色圆角分组卡片，
 * 每行左侧是灰色标签、右侧是内容，行间细线从标签处开始；可点击的行末尾有箭头。
 * 卡片内的 AppTextField / SelectField 会自动改用这种行样式（见 [LocalInFormCard]）。
 */

/** 当前是否在 [FormCard] 内：输入框、选择框据此切换为行样式 */
val LocalInFormCard = staticCompositionLocalOf { false }

/** 表单行左侧标签的宽度，保证同一卡片里的内容左对齐 */
val FormLabelWidth = 96.dp

/** 分组卡片。[title] 为卡片上方的灰色小标题，[footer] 为卡片下方的说明 */
@Composable
fun FormCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        if (title != null) {
            Row(
                Modifier.padding(start = 4.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(
                    R.drawable.ic_camellia_blossom,
                    null,
                    tint = MaterialTheme.extraColors.brand.copy(alpha = 0.75f),
                    size = 13.dp,
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    title,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        val card = MaterialTheme.extraColors.card
        Surface(
            shape = MaterialTheme.shapes.large,
            color = card,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            CompositionLocalProvider(LocalInFormCard provides true) {
                Column(
                    // 每行在底部画分隔线；这里盖住最后一行的那条，卡片底部就没有多余的线
                    Modifier.drawWithContent {
                        drawContent()
                        val h = 1.dp.toPx()
                        drawRect(card, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
                    },
                    content = content,
                )
            }
        }
        if (footer != null) {
            Text(
                footer,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp),
            )
        }
    }
}

/** 行间分隔线：从标签处开始，到卡片右边缘 */
@Composable
fun FormDivider() = HorizontalDivider(
    modifier = Modifier.padding(start = 16.dp),
    thickness = 0.5.dp,
    color = MaterialTheme.colorScheme.outlineVariant,
)

/** 行左侧的灰色标签 */
@Composable
fun FormLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = MaterialTheme.extraColors.formLabel,
        maxLines = 2,
        modifier = modifier,
    )
}

/**
 * 显示值的行（点击进入下一级或弹出选择）：标签 + 值 + 箭头；没有值时显示灰色的 [placeholder]。
 */
@Composable
fun FormValueRow(
    label: String,
    value: String?,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    supporting: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.then(
            if (onClick != null) {
                Modifier.tactileClickable(preset = TactilePreset.ListRow, enabled = enabled, role = Role.Button, onClick = onClick)
            } else {
                Modifier
            },
        ),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(start = 16.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FormLabel(label, Modifier.width(FormLabelWidth))
            Text(
                value?.takeIf { it.isNotBlank() } ?: placeholder.orEmpty(),
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = when {
                    !enabled -> MaterialTheme.extraColors.hint
                    value.isNullOrBlank() -> MaterialTheme.extraColors.hint
                    else -> MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(vertical = 14.dp),
            )
            when {
                trailing != null -> trailing()
                onClick != null -> AppIcon(R.drawable.ic_chevron_right, null, tint = MaterialTheme.colorScheme.outline, size = 18.dp)
            }
        }
        if (supporting != null) FormSupporting(supporting)
        FormDivider()
    }
}

/** 带开关的行 */
@Composable
fun FormSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
) {
    Column(
        modifier.tactileClickable(preset = TactilePreset.ListRow, enabled = enabled, role = Role.Switch) {
            onCheckedChange(!checked)
        },
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, fontSize = 15.sp, lineHeight = 21.sp, color = MaterialTheme.colorScheme.onSurface)
                if (description != null) {
                    Text(
                        description,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            AppSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
        FormDivider()
    }
}

/**
 * 卡片里的自由内容块（图片、标签、分段选择等）：可选的标签在上方，下面是内容，底部分隔线。
 */
@Composable
fun FormBlock(
    modifier: Modifier = Modifier,
    label: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            if (label != null) {
                FormLabel(label)
                Spacer(Modifier.height(10.dp))
            }
            // 块里的输入框保持独立的浅灰填充样式
            CompositionLocalProvider(LocalInFormCard provides false) { content() }
        }
        FormDivider()
    }
}

/** 行下方的说明文字（与内容列对齐） */
@Composable
internal fun FormSupporting(text: String, isError: Boolean = false) {
    Text(
        text,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp + FormLabelWidth, end = 16.dp, bottom = 12.dp),
    )
}

/**
 * 列表项拼成一张分组卡片（LazyColumn 里每项单独绘制）：首项上方圆角、末项下方圆角，项间细线。
 */
@Composable
fun Modifier.cardGroupItem(index: Int, count: Int): Modifier {
    // 与 FormCard / SettingsGroup 的圆角（shapes.large）一致
    val r = 20.dp
    val shape = RoundedCornerShape(
        topStart = if (index == 0) r else 0.dp,
        topEnd = if (index == 0) r else 0.dp,
        bottomStart = if (index == count - 1) r else 0.dp,
        bottomEnd = if (index == count - 1) r else 0.dp,
    )
    return this
        .padding(horizontal = 12.dp)
        .clip(shape)
        .background(MaterialTheme.extraColors.card)
}

/** 卡片之间的间距 */
@Composable
fun FormGap() = Spacer(Modifier.height(12.dp))
