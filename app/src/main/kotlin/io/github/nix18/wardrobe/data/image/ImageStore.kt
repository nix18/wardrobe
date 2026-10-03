package io.github.nix18.wardrobe.data.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.domain.ImageSignatures
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.ImageSignature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.roundToInt

/** 已保存到应用私有目录的图片 */
data class StoredImage(
    val id: String,
    /** 相对路径，如 images/<id>.jpg */
    val fileName: String,
    val thumbName: String,
    val width: Int,
    val height: Int,
    val signature: ImageSignature,
)

/**
 * 图片存储：原图压缩到最长边 [MAX_SIDE] 后保存，同时生成缩略图与查重指纹。
 * 列表只加载缩略图，详情页加载原图，发送给 AI 前再按服务配置缩放，兼顾清晰度、存储与流量。
 */
@Singleton
class ImageStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val root: File get() = context.filesDir

    fun file(relativePath: String): File = File(root, relativePath)

    fun exists(relativePath: String): Boolean = file(relativePath).isFile

    /** 从相册 / 相机 / 分享的 Uri 导入 */
    suspend fun import(uri: Uri): StoredImage = withContext(Dispatchers.IO) {
        val bitmap = decodeOriented(MAX_SIDE) { context.contentResolver.openInputStream(uri) }
            ?: throw IOException("无法读取图片：$uri")
        saveBitmap(bitmap)
    }

    /** 导入原始字节（同步下载、备份恢复时使用） */
    suspend fun importBytes(bytes: ByteArray): StoredImage = withContext(Dispatchers.IO) {
        val bitmap = decodeOriented(MAX_SIDE) { bytes.inputStream() } ?: throw IOException("无法解码图片")
        saveBitmap(bitmap)
    }

    private fun saveBitmap(bitmap: Bitmap): StoredImage {
        val id = Ids.newId()
        val fileName = "$IMAGE_DIR/$id.jpg"
        val thumbName = "$THUMB_DIR/$id.jpg"
        writeJpeg(bitmap, file(fileName), ORIGINAL_QUALITY)
        val thumb = scaleDown(bitmap, THUMB_SIDE)
        writeJpeg(thumb, file(thumbName), THUMB_QUALITY)
        val signature = signatureOf(thumb)
        val result = StoredImage(id, fileName, thumbName, bitmap.width, bitmap.height, signature)
        if (thumb !== bitmap) thumb.recycle()
        bitmap.recycle()
        return result
    }

    /** 同步下载的原图写回后，补生成缩略图 */
    suspend fun ensureThumbnail(fileName: String, thumbName: String) = withContext(Dispatchers.IO) {
        if (exists(thumbName) || !exists(fileName)) return@withContext
        val bitmap = decodeOriented(THUMB_SIDE) { file(fileName).inputStream() } ?: return@withContext
        writeJpeg(bitmap, file(thumbName), THUMB_QUALITY)
        bitmap.recycle()
    }

    /** 读取并压缩为发送给 AI 的图片 */
    suspend fun readForAi(fileName: String, maxSide: Int): ImagePayload = withContext(Dispatchers.IO) {
        val bitmap = decodeOriented(maxSide) { file(fileName).inputStream() }
            ?: throw IOException("图片不存在：$fileName")
        val bytes = compress(bitmap, AI_QUALITY)
        ImagePayload(bytes, "image/jpeg", bitmap.width, bitmap.height).also { bitmap.recycle() }
    }

    /** 直接从 Uri 读取给 AI（以图查重时无需先入库） */
    suspend fun readUriForAi(uri: Uri, maxSide: Int): Pair<ImagePayload, ImageSignature> = withContext(Dispatchers.IO) {
        val bitmap = decodeOriented(maxSide) { context.contentResolver.openInputStream(uri) }
            ?: throw IOException("无法读取图片：$uri")
        val payload = ImagePayload(compress(bitmap, AI_QUALITY), "image/jpeg", bitmap.width, bitmap.height)
        val thumb = scaleDown(bitmap, THUMB_SIDE)
        val signature = signatureOf(thumb)
        if (thumb !== bitmap) thumb.recycle()
        bitmap.recycle()
        payload to signature
    }

    suspend fun delete(paths: Collection<String>) = withContext(Dispatchers.IO) {
        paths.forEach { runCatching { file(it).delete() } }
    }

    /** 列出原图（同步用）：返回相对路径 */
    suspend fun listOriginals(): List<String> = withContext(Dispatchers.IO) {
        File(root, IMAGE_DIR).listFiles().orEmpty().filter { it.isFile }.map { "$IMAGE_DIR/${it.name}" }
    }

    suspend fun readBytes(relativePath: String): ByteArray? = withContext(Dispatchers.IO) {
        file(relativePath).takeIf { it.isFile }?.readBytes()
    }

    suspend fun writeBytes(relativePath: String, bytes: ByteArray) = withContext(Dispatchers.IO) {
        val target = file(relativePath)
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.writeBytes(bytes)
        if (!tmp.renameTo(target)) {
            target.writeBytes(bytes)
            tmp.delete()
        }
    }

    /** 相机拍照的临时文件（通过 FileProvider 共享给系统相机） */
    fun newCameraFile(): File {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        dir.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 24 * 3600_000L }?.forEach { it.delete() }
        return File(dir, "capture_${System.currentTimeMillis()}.jpg")
    }

    // ------------------------------------------------------------------ 解码与压缩

    /**
     * 两次读取：先读尺寸计算采样率，再解码，最后根据 EXIF 旋转。
     */
    private fun decodeOriented(maxSide: Int, open: () -> InputStream?): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = open()?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val orientation = runCatching {
            open()?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL
        val rotated = applyOrientation(decoded, orientation)
        return scaleDown(rotated, maxSide).also { if (it !== rotated) rotated.recycle() }
    }

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.postRotate(90f); matrix.preScale(-1f, 1f) }
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.postRotate(270f); matrix.preScale(-1f, 1f) }
            else -> return bitmap
        }
        val result = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (result !== bitmap) bitmap.recycle()
        return result
    }

    private fun scaleDown(bitmap: Bitmap, maxSide: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxSide) return bitmap
        val scale = maxSide.toFloat() / longest
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).roundToInt().coerceAtLeast(1),
            (bitmap.height * scale).roundToInt().coerceAtLeast(1),
            true,
        )
    }

    private fun signatureOf(bitmap: Bitmap): ImageSignature {
        val small = Bitmap.createScaledBitmap(bitmap, SIGNATURE_SIDE, SIGNATURE_SIDE, true)
        val pixels = IntArray(SIGNATURE_SIDE * SIGNATURE_SIDE)
        small.getPixels(pixels, 0, SIGNATURE_SIDE, 0, 0, SIGNATURE_SIDE, SIGNATURE_SIDE)
        if (small !== bitmap) small.recycle()
        return ImageSignatures.compute(pixels, SIGNATURE_SIDE, SIGNATURE_SIDE)
    }

    private fun writeJpeg(bitmap: Bitmap, target: File, quality: Int) {
        target.parentFile?.mkdirs()
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it) }
    }

    private fun compress(bitmap: Bitmap, quality: Int): ByteArray =
        ByteArrayOutputStream().use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it)
            it.toByteArray()
        }

    companion object {
        const val IMAGE_DIR = "images"
        const val THUMB_DIR = "thumbs"
        private const val MAX_SIDE = 2048
        private const val THUMB_SIDE = 480
        private const val SIGNATURE_SIDE = 64
        private const val ORIGINAL_QUALITY = 88
        private const val THUMB_QUALITY = 82
        private const val AI_QUALITY = 85
    }
}
