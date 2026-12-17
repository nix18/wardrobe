package io.github.nix18.wardrobe.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.tactilePress
import io.github.nix18.wardrobe.ui.theme.extraColors

/*
 * 法式山茶花弹窗与底部弹层：
 * - 对话框：温润棉纸圆角卡片 + 内嵌金色暗线框 + 丝带蝴蝶结/山茶花点缀，底部细线分隔“取消 | 确定”。
 * - 底部弹层：大圆角顶部 + 柔和拖拽短横条 + 奶油圆扣关闭钮。
 */

@Composable
fun AppDialog(
    onDismissRequest: () -> Unit,
    title: String? = null,
    message: String? = null,
    confirmText: String? = null,
    onConfirm: () -> Unit = {},
    confirmEnabled: Boolean = true,
    dismissText: String? = stringResource(R.string.action_cancel),
    onDismiss: () -> Unit = onDismissRequest,
    destructive: Boolean = false,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AppDialogContent(title, message, confirmText, onConfirm, confirmEnabled, dismissText, onDismiss, content, destructive)
    }
}

/** [AppDialog] 的卡片内容（单独拿出来便于截图测试） */
@Composable
fun AppDialogContent(
    title: String?,
    message: String?,
    confirmText: String?,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean,
    dismissText: String?,
    onDismiss: () -> Unit,
    content: (@Composable ColumnScope.() -> Unit)?,
    destructive: Boolean = false,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        shape = MaterialTheme.shapes.large,
        color = extra.card,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.widthIn(max = 320.dp),
    ) {
        Column(
            Modifier.atelierFrame(
                color = extra.starAmber.copy(alpha = 0.28f),
                inset = 4.5.dp,
                cornerRadius = 17.dp,
            ),
        ) {
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 20.dp),
            ) {
                if (title != null) {
                    AppIcon(
                        if (destructive) R.drawable.ic_camellia_blossom else R.drawable.ic_ribbon_bow,
                        null,
                        tint = if (destructive) MaterialTheme.colorScheme.error.copy(alpha = 0.78f) else extra.brand.copy(alpha = 0.8f),
                        size = 18.dp,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 6.dp),
                    )
                    Text(
                        title,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().semantics { heading() },
                    )
                }
                if (message != null) {
                    Text(
                        message,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(top = if (title != null) 8.dp else 0.dp),
                    )
                }
                if (content != null) {
                    Spacer(Modifier.height(if (title != null || message != null) 14.dp else 0.dp))
                    content()
                }
            }
            if (confirmText != null || dismissText != null) {
                DialogButtons(
                    confirmText = confirmText,
                    onConfirm = onConfirm,
                    confirmEnabled = confirmEnabled,
                    dismissText = dismissText,
                    onDismiss = onDismiss,
                    destructive = destructive,
                )
            }
        }
    }
}

@Composable
fun DialogButtons(
    confirmText: String?,
    onConfirm: () -> Unit,
    dismissText: String?,
    onDismiss: () -> Unit,
    confirmEnabled: Boolean = true,
    destructive: Boolean = false,
) {
    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    Row(Modifier.fillMaxWidth().height(50.dp)) {
        if (dismissText != null) {
            DialogButton(dismissText, MaterialTheme.colorScheme.onSurfaceVariant, FontWeight.Normal, true, onDismiss, Modifier.weight(1f))
        }
        if (dismissText != null && confirmText != null) {
            VerticalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
        if (confirmText != null) {
            val color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.extraColors.brand
            DialogButton(confirmText, color, FontWeight.SemiBold, confirmEnabled, onConfirm, Modifier.weight(1f))
        }
    }
}

@Composable
private fun DialogButton(
    text: String,
    color: Color,
    weight: FontWeight,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxHeight()
            .tactileClickable(preset = TactilePreset.PrimaryButton, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 15.5.sp,
            fontWeight = weight,
            color = if (enabled) color else MaterialTheme.colorScheme.outline,
        )
    }
}

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

@Composable
fun AppBottomSheet(
    onDismissRequest: () -> Unit,
    title: String? = null,
    skipPartiallyExpanded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded),
        shape = SheetShape,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null,
    ) {
        Column(Modifier.navigationBarsPadding()) {
            if (title != null) {
                SheetTitle(title, onDismissRequest)
            } else {
                Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                }
            }
            content()
        }
    }
}

/** 弹层标题行：顶部细巧珍珠指示条 + 山茶花点缀标题 + 奶油圆扣关闭 */
@Composable
fun SheetTitle(title: String, onClose: () -> Unit) {
    val extra = MaterialTheme.extraColors
    Column {
        Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(width = 34.dp, height = 3.5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
        }
        Box(Modifier.fillMaxWidth().height(50.dp)) {
            Row(
                Modifier.align(Alignment.Center).padding(horizontal = 48.dp),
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
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.semantics { heading() },
                )
            }
            val closeInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onClose,
                interactionSource = closeInteraction,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
                    .tactilePress(closeInteraction, TactilePreset.RoundButton),
            ) {
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(
                        R.drawable.ic_close,
                        stringResource(R.string.action_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 17.dp,
                    )
                }
            }
        }
    }
}

class SheetAction(
    val label: String,
    val onClick: () -> Unit,
    val description: String? = null,
    val selected: Boolean = false,
    val destructive: Boolean = false,
)

@Composable
fun ActionSheet(
    onDismissRequest: () -> Unit,
    actions: List<SheetAction>,
    title: String? = null,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null,
    ) {
        ActionSheetContent(actions, title, onDismissRequest)
    }
}

@Composable
fun ActionSheetContent(actions: List<SheetAction>, title: String?, onDismissRequest: () -> Unit) {
    val extra = MaterialTheme.extraColors
    Column(Modifier.navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(width = 34.dp, height = 3.5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
        }
        if (title != null) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(R.drawable.ic_camellia_blossom, null, tint = extra.brand.copy(alpha = 0.7f), size = 13.dp)
                Spacer(Modifier.width(5.dp))
                Text(
                    title,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            actions.forEachIndexed { index, action ->
                if (index > 0) HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .background(if (action.selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f) else Color.Transparent)
                        .tactileClickable(preset = TactilePreset.ListRow, role = Role.Button) { action.onClick(); onDismissRequest() }
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (action.selected) {
                            AppIcon(R.drawable.ic_camellia_blossom, null, tint = extra.brand, size = 14.dp)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            action.label,
                            fontSize = 16.sp,
                            fontWeight = if (action.selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                action.destructive -> MaterialTheme.colorScheme.error
                                action.selected -> extra.brand
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (action.description != null) {
                        Text(
                            action.description,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.background))
        Box(
            Modifier
                .fillMaxWidth()
                .height(54.dp)
                .tactileClickable(preset = TactilePreset.ListRow, role = Role.Button, onClick = onDismissRequest),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.action_cancel), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * 二/三级列表页底部主操作：法式山茶花丝线内框胶囊主按钮。
 */
@Composable
fun BottomActionBar(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int? = R.drawable.ic_add,
    enabled: Boolean = true,
) {
    val extra = MaterialTheme.extraColors
    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            val btnInteraction = remember { MutableInteractionSource() }
            Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Button(
                    onClick = onClick,
                    enabled = enabled,
                    interactionSource = btnInteraction,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .tactilePress(btnInteraction, TactilePreset.PrimaryButton, enabled = enabled)
                        .then(
                            if (enabled) {
                                Modifier.atelierFrame(
                                    color = Color.White.copy(alpha = 0.30f),
                                    inset = 3.5.dp,
                                    cornerRadius = 21.dp,
                                )
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    if (icon != null) {
                        AppIcon(icon, null, size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** 弹层、页面里的分组小标题（灰色小字） */
@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}
