package io.github.nix18.wardrobe.ui.components

import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.data.image.ImageStore
import java.io.File

/** 应用私有目录下的图片（相对路径，如 thumbs/xxx.jpg） */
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
    // 缩略图缺失（如恢复备份时还没生成完）时改用原图，缩略图由启动时的维护任务补齐
    var path by remember(relativePath) { mutableStateOf(relativePath) }
    val file = remember(path) { File(context.filesDir, path) }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
        AsyncImage(
            model = file,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize(),
            onError = { if (path == relativePath) originalOfThumb(relativePath)?.let { path = it } },
        )
    }
}

/** 缩略图对应的原图（thumbs/x.jpg → images/x.jpg）；不是缩略图时返回 null */
private fun originalOfThumb(path: String): String? =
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
