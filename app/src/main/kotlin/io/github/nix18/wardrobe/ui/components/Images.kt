package io.github.nix18.wardrobe.ui.components

import android.content.ActivityNotFoundException
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.data.image.ImageStore
import java.io.File

private const val LOCAL_IMAGE_TAG = "LocalImage"

/** 应用私有目录下的图片（相对路径，如 thumbs/xxx.jpg）；文件缺失或解码失败时记录告警并展示明确占位提示 */
@Composable
fun LocalImage(
    relativePath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    if (relativePath == null) {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
            AppIcon(R.drawable.ic_hanger, null, tint = MaterialTheme.colorScheme.outline, size = 32.dp)
        }
        return
    }
    // 缩略图缺失（如恢复备份时还没生成完）时改用原图，缩略图由启动时的维护任务补齐；原图也缺失时展示明确占位而非静默白块
    var path by remember(relativePath) { mutableStateOf(relativePath) }
    var loadFailed by remember(relativePath) { mutableStateOf(false) }
    var retryEpoch by remember(relativePath) { mutableIntStateOf(0) }
    val latestFailed by rememberUpdatedState(loadFailed)
    val lifecycleOwner = LocalLifecycleOwner.current
    // 仅在真正经历 ON_PAUSE → ON_RESUME 返回页面时（例如从备份恢复或编辑补图返回）自动重试缺失图片，
    // 避免 addObserver 同步补发 ON_RESUME 触发无限重试循环
    DisposableEffect(lifecycleOwner, relativePath) {
        val lifecycle = runCatching { lifecycleOwner.lifecycle }.getOrNull()
        var sawPause = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> sawPause = true
                Lifecycle.Event.ON_RESUME -> if (sawPause) {
                    sawPause = false
                    if (latestFailed) {
                        path = relativePath
                        loadFailed = false
                        retryEpoch++
                    }
                }
                else -> Unit
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }
    val file = remember(path) { File(context.filesDir, path) }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
        if (loadFailed) {
            MissingImagePlaceholder(Modifier.fillMaxSize())
        } else {
            key(retryEpoch, path) {
                AsyncImage(
                    model = file,
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize(),
                    onSuccess = { loadFailed = false },
                    onError = { error ->
                        val fallback = if (path == relativePath) originalOfThumb(relativePath) else null
                        if (fallback != null) {
                            Log.w(
                                LOCAL_IMAGE_TAG,
                                "LocalImage thumb load failed, falling back to original: $relativePath -> $fallback",
                                error.result.throwable,
                            )
                            path = fallback
                        } else {
                            Log.w(
                                LOCAL_IMAGE_TAG,
                                "LocalImage load failed (missing or unreadable): $path",
                                error.result.throwable,
                            )
                            loadFailed = true
                        }
                    },
                )
            }
        }
    }
}

/** 图片文件缺失或解码失败时的统一占位视图：按容器尺寸自适应图标与短文案，避免静默空白块 */
@Composable
internal fun MissingImagePlaceholder(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        val compact = maxWidth < 84.dp || maxHeight < 72.dp
        val iconSize = if (compact) 18.dp else 26.dp
        Column(
            modifier = Modifier.padding(horizontal = if (compact) 4.dp else 10.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            AppIcon(
                id = R.drawable.ic_warning,
                contentDescription = stringResource(R.string.v2_image_missing_short),
                tint = MaterialTheme.colorScheme.outline,
                size = iconSize,
            )
            if (!compact) {
                Text(
                    text = stringResource(R.string.v2_image_missing_short),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 缩略图对应的原图（thumbs/x.jpg → images/x.jpg）；不是缩略图时返回 null */
internal fun originalOfThumb(path: String): String? =
    path.takeIf { it.startsWith("${ImageStore.THUMB_DIR}/") }?.let { "${ImageStore.IMAGE_DIR}/" + it.substringAfter('/') }

/** 系统相册（Photo Picker）与系统相机的启动器 */
class ImagePickers(
    val pickMultiple: () -> Unit,
    val pickSingle: () -> Unit,
    val takePhoto: () -> Unit,
)

/**
 * @param onPicked 选择/拍摄完成后回调（Uri 列表）
 * @param maxItems 多选上限
 */
@Composable
fun rememberImagePickers(maxItems: Int = 20, onPicked: (List<Uri>) -> Unit): ImagePickers {
    val context = LocalContext.current
    val noCamera = stringResource(R.string.camera_unavailable)
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    val multiple = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems.coerceAtLeast(2)),
    ) { uris -> if (uris.isNotEmpty()) onPicked(uris) }

    val single = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPicked(listOf(uri))
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null) onPicked(listOf(Uri.parse(uri)))
    }

    val imageOnly = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    return remember(multiple, single, camera) {
        ImagePickers(
            pickMultiple = { multiple.launch(imageOnly) },
            pickSingle = { single.launch(imageOnly) },
            takePhoto = {
                val dir = File(context.cacheDir, "camera").apply { mkdirs() }
                val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                pendingCameraUri = uri.toString()
                try {
                    camera.launch(uri)
                } catch (e: ActivityNotFoundException) {
                    pendingCameraUri = null
                    Toast.makeText(context, noCamera, Toast.LENGTH_SHORT).show()
                }
            },
        )
    }
}
