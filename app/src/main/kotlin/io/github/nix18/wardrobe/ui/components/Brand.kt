package io.github.nix18.wardrobe.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.ui.theme.extraColors

/*
 * 同类应用式的基础组件：文字标签页（选中加粗 + 品牌红短指示条）、频道栏、胶囊标签、分区卡片、胶囊搜索框。
 */

/**
 * 文字标签页：未选中为灰色，选中为加粗深色并在下方显示品牌红短指示条。
 * @param centered 居中排列（顶栏中间的“全部 / 收藏”）；否则从左排列
 */
@Composable
fun TextTabs(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    centered: Boolean = true,
    fontSize: Int = 17,
) {
    // 间距、指示条尺寸按同类应用首页“发现 / 南通”量取：两个标签相隔约 40dp，指示条约 28 × 2.5dp
    Row(
        modifier = modifier,
        horizontalArrangement = if (centered) Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally) else Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        titles.forEachIndexed { index, title ->
            val on = index == selected
            val color by animateColorAsState(
                if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.extraColors.tabInactive,
                label = "tab",
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(MaterialTheme.shapes.small)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 6.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    title,
                    color = color,
                    fontSize = fontSize.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier
                        .size(width = 28.dp, height = 2.5.dp)
                        .clip(CircleShape)
                        .background(if (on) MaterialTheme.extraColors.brand else Color.Transparent),
                )
            }
        }
    }
}

/** 频道栏：横向滚动的文字分类，选中项加粗、稍大并变深（同类应用“推荐 / 穿搭 / 运动…”） */
@Composable
fun ChannelTabs(
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // 选中项滚动到可见范围
    LaunchedEffect(selected) {
        if (selected >= 0 && listState.layoutInfo.visibleItemsInfo.none { it.index == selected }) {
            listState.animateScrollToItem(selected.coerceAtLeast(0))
        }
    }
    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(items) { index, item ->
            val on = index == selected
            Box(
                Modifier
                    .heightIn(min = 40.dp)
                    .clip(MaterialTheme.shapes.small)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    item,
                    fontSize = if (on) 16.sp else 15.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.extraColors.tabInactive,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * 胶囊标签：浅灰底；选中时为浅红底、品牌色文字。
 * @param onCanvas 放在浅灰画布上时未选中为白底
 */
@Composable
fun TagPill(
    text: String,
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onCanvas: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val container = when {
        selected -> MaterialTheme.colorScheme.primaryContainer
        onCanvas -> MaterialTheme.extraColors.card
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val content = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = CircleShape,
        color = container,
        contentColor = content,
        modifier = modifier
            .heightIn(min = 32.dp)
            .clip(CircleShape)
            .then(
                if (onClick != null) Modifier.selectable(selected = selected, role = Role.Checkbox, onClick = onClick) else Modifier,
            ),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (trailing != null) {
                Spacer(Modifier.width(4.dp))
                trailing()
            }
        }
    }
}

/**
 * 分区卡片：浅灰画布上的白色圆角卡片，标题加粗，右侧可放“管理 ›”之类的操作。
 * 内容自带左右边距（16dp），与标题对齐。
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    action: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.extraColors.card,
    ) {
        Column(Modifier.padding(bottom = 14.dp)) {
            if (title != null) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(start = 16.dp, end = 4.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    action()
                }
            } else {
                Spacer(Modifier.height(14.dp))
            }
            content()
        }
    }
}

/** 分区卡片标题右侧的灰色文字操作（如“管理 ›”） */
@Composable
fun CardAction(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .heightIn(min = 44.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("$text ›", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** 胶囊搜索框（浅灰底，左侧图标，右侧可放清除等按钮） */
@Composable
fun PillSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier,
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leading()
                Spacer(Modifier.width(6.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                }
                trailing()
            }
        },
    )
}
