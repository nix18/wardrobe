package io.github.nix18.wardrobe.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import io.github.nix18.wardrobe.core.model.NormalizedRect
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** 本地裁剪预览与试穿使用同一归一化范围；不生成分割图、不修改原照片。 */
@Composable
fun GarmentPartImage(path: String?, bbox: NormalizedRect?, name: String, modifier: Modifier = Modifier) {
    if (path == null || bbox == null || !bbox.isValid()) {
        LocalImage(path, name, modifier, contentScale = ContentScale.Fit)
        return
    }
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(null, path, bbox) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(context.filesDir, path)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.path, bounds)
                val options = BitmapFactory.Options().apply {
                    var sample = 1
                    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1024) sample *= 2
                    inSampleSize = sample
                }
                val full = BitmapFactory.decodeFile(file.path, options) ?: return@runCatching null
                val padded = bbox.padded()
                val left = (padded.left * full.width).roundToInt().coerceIn(0, full.width - 1)
                val top = (padded.top * full.height).roundToInt().coerceIn(0, full.height - 1)
                val right = (padded.right * full.width).roundToInt().coerceIn(left + 1, full.width)
                val bottom = (padded.bottom * full.height).roundToInt().coerceIn(top + 1, full.height)
                Bitmap.createBitmap(full, left, top, right - left, bottom - top).also { if (it !== full) full.recycle() }
            }.getOrNull()
        }
    }
    val image = bitmap
    if (image != null) Image(image.asImageBitmap(), name, modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest), contentScale = ContentScale.Fit)
    else Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest))
}
