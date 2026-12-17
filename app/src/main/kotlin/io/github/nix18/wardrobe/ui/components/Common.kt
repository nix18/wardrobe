package io.github.nix18.wardrobe.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.tactilePress
import io.github.nix18.wardrobe.ui.theme.extraColors

/** 资源图标的简写 */
@Composable
fun AppIcon(
    @DrawableRes id: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    size: Dp = 24.dp,
) {
    Icon(painterResource(id), contentDescription, modifier.size(size), tint = tint)
}

/** 法式山茶花奶油圆扣返回按钮（通用于所有二、三级与更深层页面） */
@Composable
fun BackButton(onBack: () -> Unit) {
    val extra = MaterialTheme.extraColors
    val interactionSource = remember { MutableInteractionSource() }
    IconButton(
        onClick = onBack,
        interactionSource = interactionSource,
        modifier = Modifier.tactilePress(interactionSource, TactilePreset.RoundButton),
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(extra.card)
                .border(0.85.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(
                R.drawable.ic_chevron_left,
                stringResource(R.string.action_back),
                tint = extra.brand,
                size = 21.dp,
            )
        }
    }
}

/** 二/三级页面顶栏右侧的胶囊小按钮（如“保存”） */
@Composable
fun TopBarPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val extra = MaterialTheme.extraColors
    val bg = if (enabled) extra.brand else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
    Surface(
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        modifier = modifier
            .padding(end = 8.dp)
            .tactileClickable(
                preset = TactilePreset.PetalPill,
                enabled = enabled,
                role = Role.Button,
                clipShape = CircleShape,
                onClick = onClick,
            ),
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
        )
    }
}

/** 二/三级页面通用顶栏：奶油圆扣返回 + 山茶花点缀居中标题 */
@Composable
fun SubPageTopBar(
    title: String,
    onBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    containerColor: Color = MaterialTheme.extraColors.subPageBar,
    actions: @Composable () -> Unit = {},
) {
    val extra = MaterialTheme.extraColors
    Column {
        CenterAlignedTopAppBar(
            title = {
                if (title.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        AppIcon(
                            R.drawable.ic_camellia_blossom,
                            null,
                            tint = extra.brand.copy(alpha = 0.72f),
                            size = 14.dp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            navigationIcon = { BackButton(onBack) },
            actions = { actions() },
            scrollBehavior = scrollBehavior,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = containerColor,
                scrolledContainerColor = containerColor,
            ),
        )
        if (title.isNotBlank()) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
            )
        }
    }
}

@DrawableRes
private fun defaultIllustrationFor(@DrawableRes icon: Int): Int? = when (icon) {
    R.drawable.ic_hanger,
    R.drawable.ic_favorite,
    R.drawable.ic_filter,
    -> R.drawable.ill_empty_wardrobe
    R.drawable.ic_pose,
    R.drawable.ic_mannequin,
    R.drawable.ic_history,
    -> R.drawable.ill_camellia_mannequin
    R.drawable.ic_checklist,
    R.drawable.ic_image_search,
    R.drawable.ic_search,
    R.drawable.ic_description,
    -> R.drawable.ill_atelier_basket
    R.drawable.ic_ai,
    R.drawable.ic_key_vintage,
    -> R.drawable.ill_camellia_key
    else -> null
}

@Composable
fun EmptyState(
    @DrawableRes icon: Int,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    @DrawableRes illustration: Int? = defaultIllustrationFor(icon),
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    val extra = MaterialTheme.extraColors
    Column(
        modifier = modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (illustration != null) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = extra.card,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.atelierFrame(
                    color = extra.starAmber.copy(alpha = 0.34f),
                    inset = 4.5.dp,
                    cornerRadius = 21.dp,
                ),
            ) {
                Image(
                    painter = painterResource(illustration),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(7.dp)
                        .size(144.dp)
                        .clip(RoundedCornerShape(19.dp)),
                )
            }
        } else {
            Box(
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                    .border(0.9.dp, extra.brand.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(icon, null, tint = extra.brand, size = 32.dp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (message.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(18.dp))
        actions()
    }
}

/** 分组标题：山茶花小花朵点缀 + 加粗深色文字，右侧可放操作 */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) {
    val extra = MaterialTheme.extraColors
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 40.dp).padding(start = 16.dp, end = 8.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(
            R.drawable.ic_camellia_blossom,
            null,
            tint = extra.brand.copy(alpha = 0.8f),
            size = 14.dp,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        action()
    }
}

/**
 * 设置列表项：带柔和山茶花粉底圆角图标托与精致右箭头。
 */
@Composable
fun SettingsItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    @DrawableRes icon: Int? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val extra = MaterialTheme.extraColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(
                if (onClick != null) {
                    Modifier.tactileClickable(preset = TactilePreset.ListRow, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(icon, null, tint = extra.brand, size = 18.dp)
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp))
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!value.isNullOrBlank()) {
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        when {
            trailing != null -> trailing()
            onClick != null -> AppIcon(R.drawable.ic_chevron_right, null, tint = MaterialTheme.colorScheme.outline, size = 19.dp)
        }
    }
}

/** 确认对话框（见 [AppDialog]）；[destructive] 为删除等操作，确认按钮为错误色 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = title,
        message = message,
        confirmText = confirmText,
        onConfirm = { onConfirm(); onDismiss() },
        destructive = destructive,
    )
}

/** 单行文本输入对话框（新增/重命名） */
@Composable
fun TextInputDialog(
    title: String,
    initial: String,
    label: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    extraContent: @Composable ColumnScope.() -> Unit = {},
) {
    var text by remember { mutableStateOf(initial) }
    AppDialog(
        onDismissRequest = onDismiss,
        title = title,
        confirmText = stringResource(R.string.action_ok),
        confirmEnabled = text.isNotBlank(),
        onConfirm = { onConfirm(text.trim()); onDismiss() },
    ) {
        AppTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(label) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        extraContent()
    }
}

/** 卡片式分组容器：温润棉浆画布上的法式柔白圆角卡片 + 细玫瑰灰描边 */
@Composable
fun SettingsGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.extraColors.card,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(content = content)
    }
}

@Composable
fun GroupDivider() = HorizontalDivider(
    modifier = Modifier.padding(start = 60.dp),
    thickness = 0.5.dp,
    color = MaterialTheme.colorScheme.outlineVariant,
)

@Composable
fun LoadingBox(modifier: Modifier = Modifier, message: String? = null) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = MaterialTheme.extraColors.brand)
        if (message != null) {
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 键值信息行（详情页使用） */
@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(88.dp),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

/** 法式便签提示条（信息/警告/错误）：细描边圆角便签卡，山茶花色图标点缀 */
@Composable
fun NoticeCard(
    text: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.ic_info,
    isError: Boolean = false,
    onCanvas: Boolean = false,
    action: (@Composable () -> Unit)? = null,
) {
    val extra = MaterialTheme.extraColors
    val container = when {
        isError -> MaterialTheme.colorScheme.errorContainer
        onCanvas -> extra.card
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    }
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error.copy(alpha = 0.32f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val content = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
    val iconTint = if (isError) MaterialTheme.colorScheme.error else extra.brand
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content,
        border = BorderStroke(0.8.dp, borderColor),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIcon(icon, null, tint = iconTint, size = 18.dp)
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            action?.invoke()
        }
    }
}

val ScreenContentPadding = PaddingValues(bottom = 96.dp)
