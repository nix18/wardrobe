package io.github.nix18.wardrobe.ui.tryon

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.LocalImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun TryOnScreen(
    onManageBodies: () -> Unit,
    onEditBody: (String) -> Unit,
    onOpenWardrobe: () -> Unit,
    viewModel: TryOnViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val controller = remember { TryOnController() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snapshotFailed = stringResource(R.string.tryon_snapshot_failed)
    val shareTitle = stringResource(R.string.tryon_share_title)

    DisposableEffect(controller) {
        controller.onSnapshot = { dataUrl ->
            scope.launch {
                val ok = runCatching { shareSnapshot(context, dataUrl, shareTitle) }.getOrDefault(false)
                if (!ok) Toast.makeText(context, snapshotFailed, Toast.LENGTH_SHORT).show()
            }
        }
        onDispose { controller.onSnapshot = null }
    }

    // 人体或衣物变化时同步给网页（网页端会缓存已拟合的人体与已生成的衣物，只重建变化部分）
    val background = MaterialTheme.colorScheme.surfaceContainerLowest.toArgb()
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val profile = state.profile
    val worn = state.worn
    LaunchedEffect(profile, worn, background, dark) {
        if (profile != null) {
            controller.setState(TryOnSceneJson.build(profile, worn, background, dark, state.autoRotate))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    BodySelector(
                        state = state,
                        onSelect = viewModel::selectProfile,
                        onManage = onManageBodies,
                    )
                },
                actions = {
                    IconToggleButton(
                        checked = state.autoRotate,
                        onCheckedChange = { on ->
                            viewModel.setAutoRotate(on)
                            controller.setAutoRotate(on)
                        },
                    ) {
                        AppIcon(R.drawable.ic_3d_rotation, stringResource(R.string.tryon_auto_rotate))
                    }
                    IconButton(onClick = controller::snapshot, enabled = controller.status == TryOnStatus.Ready) {
                        AppIcon(R.drawable.ic_photo_camera, stringResource(R.string.tryon_snapshot))
                    }
                    OverflowMenu(
                        canEditBody = profile != null,
                        canTakeOff = worn.isNotEmpty(),
                        onManage = onManageBodies,
                        onEditBody = { profile?.let { onEditBody(it.id) } },
                        onTakeOffAll = viewModel::takeOffAll,
                    )
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
            ) {
                TryOnWebView(controller, Modifier.fillMaxSize())
                SceneOverlay(controller, wornCount = worn.size, onView = controller::setView)
            }
            HorizontalDivider()
            GarmentPicker(
                state = state,
                onSlot = viewModel::selectSlot,
                onToggle = viewModel::toggle,
                onTakeOff = viewModel::takeOff,
                onOpenWardrobe = onOpenWardrobe,
            )
        }
    }
}

@Composable
private fun BodySelector(state: TryOnUiState, onSelect: (String) -> Unit, onManage: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val profile = state.profile
    Box {
        TextButton(onClick = { expanded = true }) {
            Column {
                Text(
                    profile?.name ?: stringResource(R.string.tryon_title),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (profile != null) {
                    Text(
                        stringResource(R.string.body_summary, profile.gender.label, profile.heightCm.format(), profile.weightKg.format()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            AppIcon(R.drawable.ic_expand_more, stringResource(R.string.tryon_body), size = 20.dp)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.profiles.forEach { p ->
                DropdownMenuItem(
                    text = { Text(p.name) },
                    onClick = {
                        expanded = false
                        onSelect(p.id)
                    },
                    trailingIcon = { if (p.id == profile?.id) AppIcon(R.drawable.ic_check, null) },
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tryon_manage_bodies)) },
                leadingIcon = { AppIcon(R.drawable.ic_tune, null) },
                onClick = {
                    expanded = false
                    onManage()
                },
            )
        }
    }
}

@Composable
private fun OverflowMenu(
    canEditBody: Boolean,
    canTakeOff: Boolean,
    onManage: () -> Unit,
    onEditBody: () -> Unit,
    onTakeOffAll: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    IconButton(onClick = { expanded = true }) {
        AppIcon(R.drawable.ic_more_vert, stringResource(R.string.action_more))
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tryon_edit_body)) },
                enabled = canEditBody,
                onClick = { expanded = false; onEditBody() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tryon_manage_bodies)) },
                onClick = { expanded = false; onManage() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tryon_take_off_all)) },
                enabled = canTakeOff,
                onClick = { expanded = false; onTakeOffAll() },
            )
        }
    }
}

@Composable
private fun SceneOverlay(controller: TryOnController, wornCount: Int, onView: (String) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        when (val status = controller.status) {
            TryOnStatus.Loading -> Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.tryon_loading), style = MaterialTheme.typography.bodyMedium)
            }
            is TryOnStatus.Error -> Text(
                stringResource(R.string.tryon_webgl_error, status.message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
            )
            TryOnStatus.Ready -> if (controller.busy) {
                CircularProgressIndicator(
                    Modifier.align(Alignment.TopEnd).padding(16.dp).size(24.dp),
                    strokeWidth = 2.dp,
                )
            }
        }
        if (controller.status == TryOnStatus.Ready) {
            Row(
                Modifier.align(Alignment.BottomStart).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(
                    "front" to R.string.tryon_view_front,
                    "side" to R.string.tryon_view_side,
                    "back" to R.string.tryon_view_back,
                ).forEach { (view, label) ->
                    Surface(
                        onClick = { onView(view) },
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
                    ) {
                        Text(
                            stringResource(label),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
            if (wornCount > 0) {
                Text(
                    stringResource(R.string.tryon_wearing, wornCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun GarmentPicker(
    state: TryOnUiState,
    onSlot: (TryOnSlot) -> Unit,
    onToggle: (WearableGarment) -> Unit,
    onTakeOff: (TryOnSlot) -> Unit,
    onOpenWardrobe: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            if (!state.loading && state.garments.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(stringResource(R.string.tryon_no_garments_title), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.tryon_no_garments_message),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = onOpenWardrobe) { Text(stringResource(R.string.tryon_go_wardrobe)) }
                }
                return@Column
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(TryOnUiState.SLOTS, key = { it.name }) { slot ->
                    val count = state.garmentsFor(slot).size
                    FilterChip(
                        selected = slot == state.slot,
                        onClick = { onSlot(slot) },
                        label = { Text(if (count > 0) "${slot.label} $count" else slot.label) },
                        leadingIcon = if (state.selection.containsKey(slot)) {
                            { AppIcon(R.drawable.ic_check, null, size = 18.dp) }
                        } else {
                            null
                        },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val items = state.garmentsFor(state.slot)
            if (items.isEmpty()) {
                Text(
                    stringResource(R.string.tryon_slot_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 30.dp),
                )
            } else {
                val selectedId = state.selection[state.slot]
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item(key = "none") {
                        TakeOffTile(selected = selectedId == null, onClick = { onTakeOff(state.slot) })
                    }
                    items(items, key = { it.id }) { garment ->
                        GarmentTile(garment, selected = garment.id == selectedId, onClick = { onToggle(garment) })
                    }
                }
            }
        }
    }
}

private val TileSize = 76.dp

@Composable
private fun TakeOffTile(selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(TileSize)) {
        Box(
            Modifier
                .size(TileSize)
                .clip(MaterialTheme.shapes.medium)
                .border(selectionBorder(selected), MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(R.drawable.ic_close, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            stringResource(R.string.tryon_take_off),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun GarmentTile(garment: WearableGarment, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(TileSize)) {
        LocalImage(
            relativePath = garment.thumbName,
            contentDescription = garment.name,
            modifier = Modifier
                .size(TileSize)
                .clip(MaterialTheme.shapes.medium)
                .border(selectionBorder(selected), MaterialTheme.shapes.medium)
                .clickable(onClick = onClick),
        )
        Text(
            garment.name,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun selectionBorder(selected: Boolean) = if (selected) {
    BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
} else {
    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
}

/** 保存截图到缓存目录并调起系统分享 */
private suspend fun shareSnapshot(context: Context, dataUrl: String, title: String): Boolean {
    val file = withContext(Dispatchers.IO) {
        val base64 = dataUrl.substringAfter("base64,", missingDelimiterValue = "")
        if (base64.isEmpty()) return@withContext null
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        File(dir, "tryon_${System.currentTimeMillis()}.jpg").apply { writeBytes(bytes) }
    } ?: return false
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/jpeg"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return try {
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
