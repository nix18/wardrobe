package io.github.nix18.wardrobe.ui.garment

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.core.domain.GarmentCrop
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.ui.components.LocalImage
import kotlin.math.hypot

@Composable
internal fun PartCropEditor(source: PartImageSource, box: NormalizedRect, onChange: (NormalizedRect) -> Unit) {
    val current by rememberUpdatedState(box)
    val change by rememberUpdatedState(onChange)
    val accent = MaterialTheme.colorScheme.primary
    var precise by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val height = (maxWidth / source.aspect.coerceAtLeast(0.1f)).coerceAtMost(280.dp)
        val width = height * source.aspect.coerceAtLeast(0.1f)
        Box(Modifier.size(width, height)) {
            LocalImage(source.path, "衣物来源照片", Modifier.fillMaxSize(), ContentScale.FillBounds)
            Canvas(Modifier.fillMaxSize().pointerInput(source.id) {
                var selectedCorner = -1
                var working = current
                detectDragGestures(onDragStart = { point ->
                    working = current
                    val corners = listOf(Offset(working.left, working.top), Offset(working.right, working.top), Offset(working.right, working.bottom), Offset(working.left, working.bottom))
                    selectedCorner = corners.indices.minByOrNull { i -> hypot(corners[i].x * size.width - point.x, corners[i].y * size.height - point.y) } ?: -1
                    if (selectedCorner >= 0 && hypot(corners[selectedCorner].x * size.width - point.x, corners[selectedCorner].y * size.height - point.y) > 30.dp.toPx()) selectedCorner = -1
                }) { event, delta ->
                    event.consume()
                    working = if (selectedCorner < 0) GarmentCrop.move(working, delta.x / size.width, delta.y / size.height)
                    else GarmentCrop.corner(working, selectedCorner, event.position.x / size.width, event.position.y / size.height)
                    change(working)
                }
            }) {
                val x = box.left * size.width; val y = box.top * size.height
                val right = box.right * size.width; val bottom = box.bottom * size.height
                val shade = Color.Black.copy(alpha = 0.45f)
                drawRect(shade, Offset.Zero, Size(size.width, y))
                drawRect(shade, Offset(0f, bottom), Size(size.width, size.height - bottom))
                drawRect(shade, Offset(0f, y), Size(x, bottom - y))
                drawRect(shade, Offset(right, y), Size(size.width - right, bottom - y))
                drawRect(accent, Offset(x, y), Size(right - x, bottom - y), style = Stroke(2.dp.toPx()))
                listOf(Offset(x,y), Offset(right,y), Offset(right,bottom), Offset(x,bottom)).forEach {
                    drawCircle(Color.White, 6.dp.toPx(), it); drawCircle(accent, 4.dp.toPx(), it)
                }
            }
        }
    }
    TextButton(onClick = { precise = !precise }) { Text(if (precise) "收起精确调整" else "精确调整范围") }
    if (precise) {
        listOf("左边界" to box.left, "上边界" to box.top, "右边界" to box.right, "下边界" to box.bottom).forEachIndexed { i, (label, value) ->
            Column {
                Text("$label ${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                Slider(value, { v -> change(when (i) {
                    0 -> GarmentCrop.corner(box, 0, v, box.top)
                    1 -> GarmentCrop.corner(box, 0, box.left, v)
                    2 -> GarmentCrop.corner(box, 2, v, box.bottom)
                    else -> GarmentCrop.corner(box, 2, box.right, v)
                }) })
            }
        }
    }
}
