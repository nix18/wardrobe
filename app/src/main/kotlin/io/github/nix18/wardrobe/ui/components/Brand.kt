package io.github.nix18.wardrobe.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.graphicsLayer
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.tactileSelectable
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
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.theme.extraColors

/*
 * 法式山茶花基础组件：花瓣胶囊标签页、类别筛选条、花瓣标签胶囊、水彩分区卡片、胶囊搜索框。
 */

/**
 * 标签页：一排花瓣胶囊按钮，选中项为淡山茶粉底 + 玫瑰描边 + 加粗文字。
 */
@Composable
fun TextTabs(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    centered: Boolean = true,
    fontSize: Int = 15,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = if (centered) Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally) else Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        titles.forEachIndexed { index, title ->
            PillTab(title, index == selected, { onSelect(index) }, fontSize)
        }
    }
}

/** 类别筛选条：横向滚动的花瓣胶囊，选中项样式与 [TextTabs] 相同 */
@Composable
fun CategoryTabs(
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selected) {
        if (selected >= 0 && listState.layoutInfo.visibleItemsInfo.none { it.index == selected }) {
            listState.animateScrollToItem(selected.coerceAtLeast(0))
        }
    }
    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(items) { index, item ->
            PillTab(item, index == selected, { onSelect(index) }, fontSize = 14)
        }
    }
}

@Composable
private fun PillTab(text: String, selected: Boolean, onClick: () -> Unit, fontSize: Int) {
    val extra = MaterialTheme.extraColors
    val container by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "tab-container",
    )
    val content by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer else extra.tabInactive,
        label = "tab-content",
    )
    Box(
        Modifier
            .heightIn(min = 34.dp)
            .tactileSelectable(
                selected = selected,
                preset = TactilePreset.PetalPill,
                role = Role.Tab,
                clipShape = CircleShape,
                onClick = onClick,
            )
            .background(container)
            .then(
                if (selected) Modifier.border(0.9.dp, extra.brand.copy(alpha = 0.42f), CircleShape) else Modifier,
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = content,
            fontSize = fontSize.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

/**
 * 法式花瓣胶囊标签：
 * 未选中为温润奶油棉纸细描边；选中为淡山茶粉底 + 山茶玫瑰描边 + 精致小花蕊圆点。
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
    val extra = MaterialTheme.extraColors
    val container = when {
        selected -> MaterialTheme.colorScheme.primaryContainer
        onCanvas -> extra.card
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    }
    val border = when {
        selected -> BorderStroke(1.dp, extra.brand.copy(alpha = 0.52f))
        else -> BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    val content = if (selected) extra.brand else MaterialTheme.colorScheme.onSurfaceVariant
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "tag-dot-scale",
    )
    Surface(
        shape = CircleShape,
        color = container,
        contentColor = content,
        border = border,
        modifier = modifier
            .heightIn(min = 32.dp)
            .then(
                if (onClick != null) {
                    Modifier.tactileSelectable(
                        selected = selected,
                        preset = TactilePreset.PetalPill,
                        role = Role.Checkbox,
                        clipShape = CircleShape,
                        onClick = onClick,
                    )
                } else {
                    Modifier.clip(CircleShape)
                },
            ),
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(4.dp))
            } else if (selected && onClick != null && trailing == null) {
                Box(
                    Modifier
                        .size(5.dp)
                        .graphicsLayer {
                            scaleX = dotScale
                            scaleY = dotScale
                        }
                        .clip(CircleShape)
                        .background(extra.brand),
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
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
 * 分区卡片：温润棉纸圆角卡片 + 细玫瑰灰描边 + 山茶花标题小点缀。
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    action: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp),
        shape = MaterialTheme.shapes.large,
        color = extra.card,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(bottom = 14.dp)) {
            if (title != null) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(start = 15.dp, end = 8.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(
                        R.drawable.ic_camellia_blossom,
                        null,
                        tint = extra.brand.copy(alpha = 0.78f),
                        size = 14.dp,
                    )
                    Spacer(Modifier.width(6.dp))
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

/** 分区卡片标题右侧的柔和山茶花小胶囊操作（如“管理模特 ›”） */
@Composable
fun CardAction(text: String, onClick: () -> Unit) {
    val extra = MaterialTheme.extraColors
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
        contentColor = extra.brand,
        modifier = Modifier
            .padding(vertical = 4.dp)
            .tactileClickable(
                preset = TactilePreset.PetalPill,
                role = Role.Button,
                clipShape = CircleShape,
                onClick = onClick,
            ),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Spacer(Modifier.width(2.dp))
            AppIcon(R.drawable.ic_chevron_right, null, tint = extra.brand, size = 14.dp)
        }
    }
}

/** 法式棉纸胶囊搜索框（柔和描边 + 山茶花光标） */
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
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp, color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier,
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.68f))
                    .border(0.85.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                    .padding(start = 13.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leading()
                Spacer(Modifier.width(7.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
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
