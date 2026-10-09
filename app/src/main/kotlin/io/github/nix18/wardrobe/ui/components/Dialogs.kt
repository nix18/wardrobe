package io.github.nix18.wardrobe.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R

/*
 * 弹窗与底部弹层：
 * - 对话框：圆角卡片，标题加粗居中，说明为灰色居中小字；底部是细线分隔的“取消 | 确定”两个按钮，
 *   确定为主色加粗（删除等危险操作为错误色）。只用于需要确认的操作（删除、覆盖等）。
 * - 底部弹层：大圆角顶部，标题居中、右侧关闭；选择类操作（主题、照片用途、选择模型）用操作列表，
 *   底部隔一条浅灰空隙放“取消”。
 */

/**
 * 确认对话框。[content] 用于输入框等自定义内容（左对齐）；[message] 为居中的说明文字。
 * [dismissText] 为 null 时只显示确定按钮。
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
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.widthIn(max = 320.dp),
    ) {
        Column {
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .padding(start = 22.dp, end = 22.dp, top = 24.dp, bottom = 20.dp),
            ) {
                if (title != null) {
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
                        modifier = Modifier.fillMaxWidth().padding(top = if (title != null) 10.dp else 0.dp),
                    )
                }
                if (content != null) {
                    Spacer(Modifier.height(if (title != null || message != null) 16.dp else 0.dp))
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

/** 对话框底部细线分隔的按钮行：取消（常规）| 确定（主色加粗，危险操作为错误色） */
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
            DialogButton(dismissText, MaterialTheme.colorScheme.onSurface, FontWeight.Normal, true, onDismiss, Modifier.weight(1f))
        }
        if (dismissText != null && confirmText != null) {
            VerticalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
        if (confirmText != null) {
            val color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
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
        modifier.fillMaxHeight().clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 16.sp,
            fontWeight = weight,
            color = if (enabled) color else MaterialTheme.colorScheme.outline,
        )
    }
}

/** 底部弹层的顶部圆角（与主题的 extraLarge 一致） */
private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * 底部弹层：大圆角顶部，无拖动条；有标题时顶部一行标题居中、右侧关闭按钮。
 */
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
                Spacer(Modifier.height(12.dp))
            }
            content()
        }
    }
}

/** 弹层标题行：标题居中，右侧关闭 */
@Composable
fun SheetTitle(title: String, onClose: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(54.dp)) {
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Center).semantics { heading() },
        )
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)) {
            AppIcon(R.drawable.ic_close, stringResource(R.string.action_close), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
        }
    }
}

/** 操作列表的一项 */
class SheetAction(
    val label: String,
    val onClick: () -> Unit,
    val description: String? = null,
    val selected: Boolean = false,
    val destructive: Boolean = false,
)

/**
 * 操作列表弹层：每项文字居中、细线分隔，选中项为主色、危险操作为错误色；
 * 底部隔一条浅灰空隙放“取消”。点任一项后自动关闭。
 */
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
    Column(Modifier.navigationBarsPadding()) {
        if (title != null) {
            Text(
                title,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
            )
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
        actions.forEachIndexed { index, action ->
            if (index > 0) HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable(role = Role.Button) { action.onClick(); onDismissRequest() }
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    action.label,
                    fontSize = 16.sp,
                    fontWeight = if (action.selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        action.destructive -> MaterialTheme.colorScheme.error
                        action.selected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    textAlign = TextAlign.Center,
                )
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
                .clickable(role = Role.Button, onClick = onDismissRequest),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.action_cancel), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/**
 * 列表页底部的主操作（替代悬浮按钮）：整行主色胶囊按钮。
 */
@Composable
fun BottomActionBar(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int? = R.drawable.ic_add,
    enabled: Boolean = true,
) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier) {
        Box(Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().height(46.dp),
            ) {
                if (icon != null) {
                    AppIcon(icon, null, size = 18.dp)
                    Spacer(Modifier.width(6.dp))
                }
                Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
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
