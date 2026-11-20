package io.github.nix18.wardrobe.ui.tryon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import java.io.File
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.domain.PoseViews
import io.github.nix18.wardrobe.core.model.PoseGuide
import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.pose.PoseRenderer
import io.github.nix18.wardrobe.ui.components.AppDialog
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.NoticeCard

/** 骨骼预览的深色底，与发给模型的黑底骨骼图接近，彩色线条更清楚 */
private val SkeletonBackground = Color(0xFF14161B)

/** 按 OpenPose 风格画出动作骨骼（与发送给图像模型的骨骼图同一画法） */
@Composable
fun PoseSkeletonView(
    skeleton: PoseSkeleton,
    modifier: Modifier = Modifier,
    background: Color = SkeletonBackground,
    far: Set<PoseJoint> = emptySet(),
) {
    Canvas(modifier.background(background)) {
        drawIntoCanvas { PoseRenderer.draw(it.nativeCanvas, skeleton, 0f, 0f, size.width, size.height, far) }
    }
}

/**
 * 动作选择栏：默认（保持模特底图的姿势）+ 内置动作 + 用户模板 + 从照片生成。
 * 点按选择，长按预览（自定义模板可在预览中改名、删除）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PoseRow(
    poses: List<PoseGuide>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    onPreview: (PoseGuide) -> Unit,
    onCreate: () -> Unit,
) {
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item(key = "default") {
            PoseTileFrame(stringResource(R.string.pose_default), selected = selectedId == null, onClick = { onSelect(null) }) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                    AppIcon(R.drawable.ic_pose, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(poses, key = { it.id }) { pose ->
            PoseTileFrame(
                label = pose.localizedName(),
                selected = pose.id == selectedId,
                onClick = { onSelect(pose.id) },
                onLongClick = { onPreview(pose) },
            ) {
                PoseSkeletonView(pose.skeleton, Modifier.fillMaxSize())
                if (!pose.isPreset) {
                    AppIcon(
                        R.drawable.ic_person,
                        null,
                        size = 14.dp,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                    )
                }
            }
        }
        item(key = "create") {
            PoseTileFrame(stringResource(R.string.pose_from_photo), selected = false, onClick = onCreate) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                    AppIcon(R.drawable.ic_add_photo_alternate, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PoseTileFrame(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(68.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(PoseSkeleton.ASPECT)
                .clip(MaterialTheme.shapes.medium)
                .border(selectionBorder(selected), MaterialTheme.shapes.medium)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick),
            content = content,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** 动作预览：大图骨骼与说明；自定义模板可改名、补充说明或删除 */
@Composable
fun PosePreviewDialog(
    pose: PoseGuide,
    selected: Boolean,
    onUse: () -> Unit,
    onSave: (name: String, description: String) -> Unit,
    onMirror: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable(pose.id) { mutableStateOf(pose.name) }
    var description by rememberSaveable(pose.id) { mutableStateOf(pose.description) }
    var confirmDelete by remember { mutableStateOf(false) }
    val edited = !pose.isPreset && (name.trim() != pose.name || description.trim() != pose.description)
    val canDelete = !pose.isPreset && !confirmDelete
    AppDialog(
        onDismissRequest = onDismiss,
        title = if (pose.isPreset) pose.localizedName() else stringResource(R.string.pose_custom_title),
        confirmText = stringResource(
            when {
                edited -> R.string.action_save
                !selected -> R.string.pose_use
                else -> R.string.action_close
            },
        ),
        onConfirm = {
            when {
                edited -> onSave(name, description)
                !selected -> onUse()
                else -> onDismiss()
            }
        },
        dismissText = when {
            canDelete -> stringResource(R.string.action_delete)
            edited || !selected -> stringResource(R.string.action_cancel)
            else -> null
        },
        onDismiss = { if (canDelete) confirmDelete = true else onDismiss() },
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (pose.sourceImage != null) {
                AsyncImage(
                    model = File(LocalContext.current.filesDir, requireNotNull(pose.sourceImage)),
                    contentDescription = stringResource(R.string.pose_source_photo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(220.dp).graphicsLayer { scaleX = if (pose.sourceMirrored) -1f else 1f },
                )
                val back = PoseViews.project(pose.skeleton, TryOnView.BACK)
                if (back != null) {
                    Text(stringResource(R.string.pose_rear_turn), style = MaterialTheme.typography.labelMedium)
                    PoseSkeletonView(back, Modifier.height(150.dp).aspectRatio(PoseSkeleton.ASPECT).align(Alignment.CenterHorizontally))
                    Text(stringResource(R.string.pose_rear_turn_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(stringResource(R.string.pose_photo_reference_hint), style = MaterialTheme.typography.bodySmall)
            } else {
                PoseViewsPreview(pose.skeleton)
                if (!pose.isPreset) Text(stringResource(R.string.pose_legacy_hint), style = MaterialTheme.typography.bodySmall)
            }
            if (!pose.isPreset) MirrorRow(onMirror)
            if (pose.isPreset) {
                Text(pose.localizedDescription(), style = MaterialTheme.typography.bodyMedium)
            } else {
                AppTextField(
                    value = name,
                    onValueChange = { name = it.take(20) },
                    label = { Text(stringResource(R.string.pose_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                AppTextField(
                    value = description,
                    onValueChange = { description = it.take(80) },
                    label = { Text(stringResource(R.string.pose_description)) },
                    placeholder = { Text(stringResource(R.string.pose_description_hint)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (confirmDelete) {
                    NoticeCard(
                        text = stringResource(R.string.pose_delete_confirm),
                        isError = true,
                        icon = R.drawable.ic_delete,
                        action = { TextButton(onClick = onDelete) { Text(stringResource(R.string.action_delete)) } },
                    )
                }
            }
        }
    }
}

/** 从照片生成动作：识别中 → 照片叠加骨骼 + 居中后的模板预览 → 命名保存 */
@Composable
fun PoseCreateDialog(
    creation: PoseCreation,
    onEdit: (name: String, description: String) -> Unit,
    onMirror: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val saving = creation is PoseCreation.Ready && creation.saving
    AppDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = stringResource(R.string.pose_create_title),
        confirmText = if (creation is PoseCreation.Ready) stringResource(R.string.pose_save) else null,
        confirmEnabled = !saving,
        onConfirm = onSave,
        dismissText = stringResource(if (creation is PoseCreation.Failed) R.string.action_close else R.string.action_cancel),
        onDismiss = { if (!saving) onDismiss() },
    ) {
        when (creation) {
            PoseCreation.Detecting -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.pose_detecting))
            }
            is PoseCreation.Failed -> Text(creation.message)
            is PoseCreation.Ready -> Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    val photo = remember(creation.photo) { creation.photo.asImageBitmap() }
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(creation.photo.width.toFloat() / creation.photo.height)
                            .clip(MaterialTheme.shapes.small),
                    ) {
                        Image(photo, null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = if (creation.mirrored) -1f else 1f })
                        PoseSkeletonView(if (creation.mirrored) creation.onPhoto.mirrored() else creation.onPhoto, Modifier.fillMaxSize(), background = Color.Transparent)
                    }
                    PoseSkeletonView(
                        creation.skeleton,
                        Modifier.weight(1f).aspectRatio(PoseSkeleton.ASPECT).clip(MaterialTheme.shapes.small),
                    )
                }
                MirrorRow(onMirror)
                Text(
                    stringResource(R.string.pose_create_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AppTextField(
                    value = creation.name,
                    onValueChange = { onEdit(it, creation.description) },
                    label = { Text(stringResource(R.string.pose_name)) },
                    placeholder = { Text(stringResource(R.string.pose_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                AppTextField(
                    value = creation.description,
                    onValueChange = { onEdit(creation.name, it) },
                    label = { Text(stringResource(R.string.pose_description)) },
                    placeholder = { Text(stringResource(R.string.pose_description_hint)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** 左右翻转：镜子自拍、部分前置摄像头拍出的照片左右是反的 */
@Composable
private fun MirrorRow(onMirror: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.pose_mirror_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onMirror) {
            AppIcon(R.drawable.ic_swap_horiz, null, size = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.pose_mirror))
        }
    }
}

/** 正面、侧面、背面三个视角的骨骼（侧面、背面由深度推算，与生成时发送给模型的一致）；没有深度时只显示正面 */
@Composable
fun PoseViewsPreview(skeleton: PoseSkeleton) {
    val views = remember(skeleton) { TryOnView.entries.mapNotNull { v -> PoseViews.project(skeleton, v)?.let { v to it } } }
    if (views.size == 1) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PoseSkeletonView(skeleton, Modifier.fillMaxWidth(0.6f).aspectRatio(PoseSkeleton.ASPECT).clip(MaterialTheme.shapes.medium))
        }
        return
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        views.forEach { (view, projected) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                PoseSkeletonView(
                    projected,
                    Modifier.fillMaxWidth().aspectRatio(PoseSkeleton.ASPECT).clip(MaterialTheme.shapes.small),
                    far = PoseViews.farJoints(view),
                )
                Text(stringResource(view.labelRes()), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
fun PoseHint(pose: PoseGuide?) {
    Text(
        if (pose == null) stringResource(R.string.pose_hint_default) else stringResource(R.string.pose_hint_selected, pose.localizedName()),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp),
    )
    Spacer(Modifier.height(2.dp))
}
