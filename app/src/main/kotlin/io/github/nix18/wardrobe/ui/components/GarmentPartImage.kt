package io.github.nix18.wardrobe.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.nix18.wardrobe.core.model.NormalizedRect
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private const val PART_IMAGE_TAG = "GarmentPartImage"

private sealed interface PartImageLoadState {
    data object Loading : PartImageLoadState
    data class Loaded(val bitmap: Bitmap) : PartImageLoadState
    data object Missing : PartImageLoadState
}

/** 本地裁剪预览与试穿使用同一归一化范围；不生成分割图、不修改原照片；原图缺失或解码失败时记录告警并展示缺失占位。 */
@Composable
fun GarmentPartImage(path: String?, bbox: NormalizedRect?, name: String, modifier: Modifier = Modifier) {
    if (path == null || bbox == null || !bbox.isValid()) {
        LocalImage(path, name, modifier, contentScale = ContentScale.Fit)
        return
    }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var retryEpoch by remember(path, bbox) { mutableIntStateOf(0) }
    val loadState by produceState<PartImageLoadState>(PartImageLoadState.Loading, path, bbox, retryEpoch) {
        value = withContext(Dispatchers.IO) {
            val candidates = buildList {
                add(path)
                originalOfThumb(path)?.let { add(it) }
            }
            var foundExisting = false
            for (candidate in candidates) {
                val file = File(context.filesDir, candidate)
                if (!file.isFile) continue
                foundExisting = true
                val decoded = runCatching {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.path, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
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
                }.onFailure { err ->
                    Log.w(PART_IMAGE_TAG, "GarmentPartImage decode failed: $candidate (size=${file.length()})", err)
                }.getOrNull()
                if (decoded != null) {
                    return@withContext PartImageLoadState.Loaded(decoded)
                }
                Log.w(PART_IMAGE_TAG, "GarmentPartImage returned null bitmap: $candidate (size=${file.length()})")
            }
            if (!foundExisting) {
                Log.w(PART_IMAGE_TAG, "GarmentPartImage source file missing: $path (tried=${candidates.joinToString()})")
            }
            PartImageLoadState.Missing
        }
    }
    val latestState by rememberUpdatedState(loadState)
    DisposableEffect(lifecycleOwner, path, bbox) {
        val lifecycle = runCatching { lifecycleOwner.lifecycle }.getOrNull()
        var sawPause = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> sawPause = true
                Lifecycle.Event.ON_RESUME -> if (sawPause) {
                    sawPause = false
                    if (latestState is PartImageLoadState.Missing) retryEpoch++
                }
                else -> Unit
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }
    when (val state = loadState) {
        is PartImageLoadState.Loaded -> Image(
            bitmap = state.bitmap.asImageBitmap(),
            contentDescription = name,
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentScale = ContentScale.Fit,
        )
        PartImageLoadState.Missing -> MissingImagePlaceholder(modifier)
        PartImageLoadState.Loading -> Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest))
    }
}
