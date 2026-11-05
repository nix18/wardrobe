package io.github.nix18.wardrobe.data.image

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.domain.AigcLabel
import io.github.nix18.wardrobe.core.domain.ImageSignatures
import io.github.nix18.wardrobe.core.domain.ReferenceCleaner
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.ImageSignature
import io.github.nix18.wardrobe.core.model.NormalizedRect
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

/** 图片无法导入，[message] 是可以直接展示给用户的原因 */
class ImageImportException(message: String, cause: Throwable? = null) : IOException(message, cause)

/** 导入失败时展示给用户的原因 */
fun Throwable.importErrorMessage(): String = when (this) {
    is ImageImportException -> message ?: "无法读取图片"
    is OutOfMemoryError -> "图片太大，内存不足"
    else -> message ?: javaClass.simpleName
}

/** 原图对应的缩略图路径（images/x.jpg → thumbs/x.jpg），由 [ImageStore] 保存时同时生成 */
fun thumbPathOf(fileName: String): String = "${ImageStore.THUMB_DIR}/" + fileName.substringAfterLast('/')

/** AI 生成图片的文件名前缀（images/ai_<id>.jpg），界面与导出据此加“AI生成”标识 */
const val AI_IMAGE_PREFIX = "ai_"

/** 是否为 AI 生成的图片（试穿结果、生成的模特形象；用户自己上传的照片不算） */
fun isAiGeneratedImage(path: String?): Boolean = path?.substringAfterLast('/')?.startsWith(AI_IMAGE_PREFIX) == true

/** 待解码的图片来源 */
internal sealed interface ImageSource {
    data class FromUri(val uri: Uri) : ImageSource
    data class FromFile(val file: File) : ImageSource
    class FromBytes(val bytes: ByteArray) : ImageSource
}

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
        saveBitmap(decode(ImageSource.FromUri(uri), MAX_SIDE))
    }

    /** 解码照片用于本地分析（如姿态检测），不保存 */
    suspend fun decodeUri(uri: Uri, maxSide: Int): Bitmap = withContext(Dispatchers.IO) {
        decode(ImageSource.FromUri(uri), maxSide)
    }

    /** 保存动作原图，复制后保存，保留创建弹窗仍在使用的 Bitmap。 */
    suspend fun savePosePhoto(photo: Bitmap): StoredImage = withContext(Dispatchers.IO) {
        saveBitmap(photo.copy(Bitmap.Config.ARGB_8888, false))
    }

    /** 动作照片只做缩放和用户选择的镜像，不重建姿态或补齐画外关节。 */
    suspend fun readPoseForAi(fileName: String, mirrored: Boolean): ImagePayload = withContext(Dispatchers.IO) {
        val photo = decode(ImageSource.FromFile(file(fileName)), 1280)
        val bitmap = if (mirrored) Bitmap.createBitmap(photo, 0, 0, photo.width, photo.height,
            Matrix().apply { setScale(-1f, 1f) }, true) else photo
        try {
            ImagePayload(compress(bitmap, REFERENCE_QUALITY), "image/jpeg", bitmap.width, bitmap.height)
        } finally {
            if (bitmap !== photo) bitmap.recycle()
            photo.recycle()
        }
    }

    /** 导入原始字节（同步下载、备份恢复时使用） */
    suspend fun importBytes(bytes: ByteArray): StoredImage = withContext(Dispatchers.IO) {
        saveBitmap(decode(ImageSource.FromBytes(bytes), MAX_SIDE))
    }

    /** 保存原图与缩略图；[aiGenerated] 时文件名带 [AI_IMAGE_PREFIX]，并写入 AI 生成的隐式标识 */
    private fun saveBitmap(bitmap: Bitmap, aiGenerated: Boolean = false): StoredImage {
        val id = Ids.newId()
        val name = if (aiGenerated) AI_IMAGE_PREFIX + id else id
        val fileName = "$IMAGE_DIR/$name.jpg"
        val thumbName = "$THUMB_DIR/$name.jpg"
        val label = if (aiGenerated) aigcXmp(id) else null
        // AI 生成的图片之后还会作为模特底图、试穿参考图再次交给图像模型：多轮编辑会放大压缩块和细碎纹理，存高质量
        writeJpeg(bitmap, file(fileName), if (aiGenerated) GENERATED_QUALITY else ORIGINAL_QUALITY, label)
        // AI 生成的图片用抗锯齿缩放，避免把残留的细格纹混叠成斜向格纹
        val thumb = if (aiGenerated) resizeSmooth(bitmap, THUMB_SIDE) else scaleDown(bitmap, THUMB_SIDE)
        writeJpeg(thumb, file(thumbName), THUMB_QUALITY, label)
        val signature = signatureOf(thumb)
        val result = StoredImage(id, fileName, thumbName, bitmap.width, bitmap.height, signature)
        if (thumb !== bitmap) thumb.recycle()
        bitmap.recycle()
        return result
    }

    /** 只清理一小时前、无活动记录引用的文件；草稿与正在生成的文件保留。 */
    suspend fun cleanupUnreferenced(originals: Collection<String>) = withContext(Dispatchers.IO) {
        val referenced = originals.flatMap { listOf(it, thumbOf(it)) }.toSet()
        val cutoff = System.currentTimeMillis() - 3_600_000L
        for (directory in listOf(IMAGE_DIR, THUMB_DIR)) {
            file(directory).listFiles().orEmpty()
                .filter { it.isFile && it.lastModified() < cutoff && "$directory/${it.name}" !in referenced }
                .forEach { it.delete() }
        }
    }

    /** 同步下载的原图写回后，补生成缩略图 */
    suspend fun ensureThumbnail(fileName: String, thumbName: String) = withContext(Dispatchers.IO) {
        if (exists(thumbName) || !exists(fileName)) return@withContext
        val bitmap = runCatching { decode(ImageSource.FromFile(file(fileName)), THUMB_SIDE) }.getOrNull() ?: return@withContext
        writeJpeg(bitmap, file(thumbName), THUMB_QUALITY)
        bitmap.recycle()
    }

    /**
     * 读取人物照片（模特形象、用户上传的照片）发送给图像模型，用高质量编码。
     * AI 生成的图片再轻度去颗粒：保存的图片保留模型画出的细节，只在交给模型再次编辑前平滑，
     * 避免细碎的颗粒被下一代生成放大成脸上的网格、斜纹。
     */
    suspend fun readForAi(fileName: String, maxSide: Int): ImagePayload = withContext(Dispatchers.IO) {
        if (!exists(fileName)) throw ImageImportException("图片不存在：$fileName")
        val bitmap = if (isAiGeneratedImage(fileName)) {
            // AI 生成的图片：按保存时的分辨率解码，去掉格纹（旧版本保存、没有清理过的图片也在这里补上）、去颗粒后抗锯齿缩放
            cleanForReference(decode(ImageSource.FromFile(file(fileName)), MAX_SIDE), maxSide, grain = true)
        } else {
            // 用户的照片：解码到两倍大小，再抗锯齿缩放
            val decoded = decode(ImageSource.FromFile(file(fileName)), maxSide * 2)
            resizeSmooth(decoded, maxSide).also { if (it !== decoded) decoded.recycle() }
        }
        val bytes = compress(bitmap, REFERENCE_QUALITY)
        ImagePayload(bytes, "image/jpeg", bitmap.width, bitmap.height).also { bitmap.recycle() }
    }

    /**
     * 几个视角一起生成试穿图时的底图：各视角的模特图按同样的高度 [height] 并排拼成一张横版图，每格 3:4
     * （不是 3:4 的照片居中放进格子，空出的部分用该图左上角的背景色填满）。AI 生成的图片与 [readForAi] 一样清理后再拼
     */
    suspend fun viewSheetForAi(fileNames: List<String>, height: Int): ImagePayload = withContext(Dispatchers.IO) {
        val cell = height * 3 / 4
        val sheet = Bitmap.createBitmap(cell * fileNames.size, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        fileNames.forEachIndexed { index, fileName ->
            if (!exists(fileName)) throw ImageImportException("图片不存在：$fileName")
            val bitmap = if (isAiGeneratedImage(fileName)) {
                cleanForReference(decode(ImageSource.FromFile(file(fileName)), MAX_SIDE), height, grain = true)
            } else {
                val decoded = decode(ImageSource.FromFile(file(fileName)), height * 2)
                resizeSmooth(decoded, height).also { if (it !== decoded) decoded.recycle() }
            }
            val scale = minOf(cell.toFloat() / bitmap.width, height.toFloat() / bitmap.height)
            val w = bitmap.width * scale
            val h = bitmap.height * scale
            val left = index * cell.toFloat()
            canvas.drawRect(RectF(left, 0f, left + cell, height.toFloat()), Paint().apply { color = bitmap.getPixel(0, 0) })
            canvas.drawBitmap(bitmap, null, RectF(left + (cell - w) / 2f, (height - h) / 2f, left + (cell + w) / 2f, (height + h) / 2f), paint)
            bitmap.recycle()
        }
        val bytes = compress(sheet, REFERENCE_QUALITY)
        ImagePayload(bytes, "image/jpeg", sheet.width, sheet.height).also { sheet.recycle() }
    }

    /** 按原分辨率（上限 [SHEET_SOURCE_SIDE]）解码模型返回的模特设定图，交给 ModelSheet 切开；不清理，切开后逐张清理 */
    suspend fun decodeSheet(bytes: ByteArray): ReferenceCleaner.Image = withContext(Dispatchers.IO) {
        val bitmap = decode(ImageSource.FromBytes(bytes), SHEET_SOURCE_SIDE)
        bitmap.toCleanerImage().also { bitmap.recycle() }
    }

    /** 像素图转为位图（交给本机姿态检测等），调用方负责回收 */
    fun bitmapOf(image: ReferenceCleaner.Image): Bitmap = image.toBitmap()

    /** 保存从设定图切出的一张：去格纹、抗锯齿缩放后保存（不去颗粒），返回原图相对路径 */
    suspend fun saveGenerated(image: ReferenceCleaner.Image): String = withContext(Dispatchers.IO) {
        saveBitmap(cleanForReference(image.toBitmap(), MAX_SIDE, grain = false), aiGenerated = true).fileName
    }

    /**
     * 保存 AI 生成的图片（PNG / WebP / JPEG 均可），返回原图相对路径；缩略图见 [thumbOf]。
     * 文件名以 [AI_IMAGE_PREFIX] 开头，并写入隐式标识（见 [AigcLabel]）。
     */
    suspend fun saveGenerated(bytes: ByteArray): String = withContext(Dispatchers.IO) {
        // 按原分辨率解码（上限 GENERATED_SOURCE_SIDE），去掉解码器留下的格纹后再缩放保存；不去颗粒，保留模型画出的细节
        val cleaned = cleanForReference(decode(ImageSource.FromBytes(bytes), GENERATED_SOURCE_SIDE), MAX_SIDE, grain = false)
        saveBitmap(cleaned, aiGenerated = true).fileName
    }

    /**
     * 读取衣物图片给 AI：有 [bbox]（AI 识别出的衣物位置）时外扩一圈后裁剪，
     * 去掉照片里无关的部分，让试穿模型更容易分辨要换上的是哪件衣物。
     */
    suspend fun readGarmentForAi(fileName: String, bbox: NormalizedRect?, maxSide: Int): ImagePayload = withContext(Dispatchers.IO) {
        payloadOf(loadCropped(fileName, bbox, maxSide))
    }

    /**
     * 把多件衣物拼成一张图（白底网格，按从左到右、从上到下排列），用于单次参考图数量受限的模型。
     */
    suspend fun garmentCollageForAi(items: List<Pair<String, NormalizedRect?>>, maxSide: Int): ImagePayload = withContext(Dispatchers.IO) {
        require(items.isNotEmpty())
        val cols = ceil(sqrt(items.size.toDouble())).toInt()
        val rows = ceil(items.size / cols.toDouble()).toInt()
        val cell = (maxSide / max(cols, rows)).coerceAtLeast(256)
        val gap = cell / 24
        val canvasBitmap = Bitmap.createBitmap(cols * cell, rows * cell, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(canvasBitmap)
        canvas.drawColor(Color.WHITE)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        items.forEachIndexed { index, (fileName, bbox) ->
            val bitmap = loadCropped(fileName, bbox, cell)
            val inner = cell - gap * 2
            val scale = minOf(inner.toFloat() / bitmap.width, inner.toFloat() / bitmap.height)
            val w = bitmap.width * scale
            val h = bitmap.height * scale
            val left = (index % cols) * cell + (cell - w) / 2f
            val top = (index / cols) * cell + (cell - h) / 2f
            canvas.drawBitmap(bitmap, null, RectF(left, top, left + w, top + h), paint)
            bitmap.recycle()
        }
        payloadOf(canvasBitmap)
    }

    /** 原图对应的缩略图路径（images/x.jpg → thumbs/x.jpg） */
    fun thumbOf(fileName: String): String = thumbPathOf(fileName)

    /** 删除原图及其缩略图 */
    suspend fun deleteWithThumbs(fileNames: Collection<String>) = delete(fileNames.flatMap { listOf(it, thumbOf(it)) })

    /** 复制到缓存目录并返回可分享的 content:// 地址；AI 生成的图片导出带标识的副本（见 [labelledCopy]） */
    suspend fun shareableUri(
        fileName: String,
        displayName: String,
        aiGenerated: Boolean = isAiGeneratedImage(fileName),
    ): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        dir.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 24 * 3600_000L }?.forEach { it.delete() }
        val target = File(dir, "$displayName.jpg")
        if (aiGenerated) target.writeBytes(labelledCopy(fileName)) else file(fileName).copyTo(target, overwrite = true)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target)
    }

    /**
     * 保存到系统相册（Pictures/小衣柜）；Android 10 以下需要存储权限，暂不支持，返回 false。
     * AI 生成的图片保存带标识的副本（见 [labelledCopy]）。
     */
    suspend fun saveToGallery(
        fileName: String,
        displayName: String,
        aiGenerated: Boolean = isAiGeneratedImage(fileName),
    ): Boolean = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext false
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$displayName.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/" + GALLERY_DIR)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext false
        try {
            val labelled = if (aiGenerated) labelledCopy(fileName) else null
            resolver.openOutputStream(uri)?.use { out ->
                if (labelled != null) out.write(labelled) else file(fileName).inputStream().use { it.copyTo(out) }
            } ?: throw IOException("无法写入相册")
            resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
            true
        } catch (e: IOException) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    private fun loadCropped(fileName: String, bbox: NormalizedRect?, maxSide: Int): Bitmap {
        if (!exists(fileName)) throw ImageImportException("图片不存在：$fileName")
        val full = decode(ImageSource.FromFile(file(fileName)), MAX_SIDE)
        val rect = bbox?.takeIf { it.isValid() } ?: return scaleDown(full, maxSide).also { if (it !== full) full.recycle() }
        // 外扩 6%，避免框得太紧切掉衣角
        val margin = 0.06f
        val left = ((rect.left - margin).coerceIn(0f, 1f) * full.width).roundToInt()
        val top = ((rect.top - margin).coerceIn(0f, 1f) * full.height).roundToInt()
        val right = ((rect.right + margin).coerceIn(0f, 1f) * full.width).roundToInt()
        val bottom = ((rect.bottom + margin).coerceIn(0f, 1f) * full.height).roundToInt()
        if (right - left < 16 || bottom - top < 16) return scaleDown(full, maxSide).also { if (it !== full) full.recycle() }
        val cropped = Bitmap.createBitmap(full, left, top, right - left, bottom - top)
        if (cropped !== full) full.recycle()
        return scaleDown(cropped, maxSide).also { if (it !== cropped) cropped.recycle() }
    }

    private fun payloadOf(bitmap: Bitmap): ImagePayload {
        val payload = ImagePayload(compress(bitmap, AI_QUALITY), "image/jpeg", bitmap.width, bitmap.height)
        bitmap.recycle()
        return payload
    }

    /** 直接从 Uri 读取给 AI（以图查重时无需先入库） */
    suspend fun readUriForAi(uri: Uri, maxSide: Int): Pair<ImagePayload, ImageSignature> = withContext(Dispatchers.IO) {
        val bitmap = decode(ImageSource.FromUri(uri), maxSide)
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
     * 解码为最长边不超过 [maxSide] 的 ARGB_8888 位图（已按 EXIF 方向摆正、透明部分铺白底）。
     *
     * Android 9+ 优先用 ImageDecoder：支持 HEIC/HEIF、AVIF、10 位 HDR 等格式，按文件描述符随机读取，
     * 解码时直接缩放到目标尺寸并自动应用 EXIF 方向。失败或旧系统上退回 BitmapFactory。
     * 失败时抛出 [ImageImportException]，消息可直接展示给用户。
     */
    private fun decode(source: ImageSource, maxSide: Int): Bitmap {
        var firstError: Throwable? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                return normalize(decodeWithImageDecoder(source, maxSide))
            } catch (e: OutOfMemoryError) {
                firstError = e
            } catch (e: Exception) {
                firstError = e
            }
        }
        val bitmap = try {
            decodeWithBitmapFactory(source, maxSide)
        } catch (e: OutOfMemoryError) {
            throw failure(source, e)
        } catch (e: Exception) {
            throw failure(source, firstError ?: e)
        }
        return bitmap?.let(::normalize) ?: throw failure(source, firstError)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun decodeWithImageDecoder(source: ImageSource, maxSide: Int): Bitmap {
        val src = when (source) {
            is ImageSource.FromUri -> ImageDecoder.createSource(context.contentResolver, source.uri)
            is ImageSource.FromFile -> ImageDecoder.createSource(source.file)
            is ImageSource.FromBytes -> ImageDecoder.createSource(ByteBuffer.wrap(source.bytes))
        }
        return ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
            // 软件位图：后续要读像素、压缩 JPEG（硬件位图不支持）
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
            val w = info.size.width
            val h = info.size.height
            val longest = max(w, h)
            if (longest > maxSide) {
                val scale = maxSide.toFloat() / longest
                decoder.setTargetSize((w * scale).roundToInt().coerceAtLeast(1), (h * scale).roundToInt().coerceAtLeast(1))
            }
        }
    }

    /** 先读尺寸算采样率，再解码，缩放后按 EXIF 方向旋转（先缩放再旋转，内存占用更小） */
    private fun decodeWithBitmapFactory(source: ImageSource, maxSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        decodeRaw(source, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = decodeRaw(source, options) ?: return null
        val scaled = scaleDown(decoded, maxSide).also { if (it !== decoded) decoded.recycle() }
        val orientation = runCatching {
            openStream(source)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL
        return applyOrientation(scaled, orientation)
    }

    /** 文件与 Uri 优先用文件描述符解码（可随机读取，部分格式从流中无法解码） */
    private fun decodeRaw(source: ImageSource, options: BitmapFactory.Options): Bitmap? = when (source) {
        is ImageSource.FromBytes -> BitmapFactory.decodeByteArray(source.bytes, 0, source.bytes.size, options)
        is ImageSource.FromFile -> BitmapFactory.decodeFile(source.file.path, options)
        is ImageSource.FromUri -> {
            val fd = runCatching { context.contentResolver.openFileDescriptor(source.uri, "r") }.getOrNull()
            if (fd != null) {
                fd.use { BitmapFactory.decodeFileDescriptor(it.fileDescriptor, null, options) }
            } else {
                openStream(source)?.use { BitmapFactory.decodeStream(it, null, options) }
            }
        }
    }

    private fun openStream(source: ImageSource): InputStream? = when (source) {
        is ImageSource.FromBytes -> source.bytes.inputStream()
        is ImageSource.FromFile -> source.file.inputStream()
        is ImageSource.FromUri -> context.contentResolver.openInputStream(source.uri)
    }

    /** 统一为不透明的 ARGB_8888：HDR/广色域解码结果转为 8 位，透明背景铺白（JPEG 不支持透明，否则会变黑） */
    private fun normalize(bitmap: Bitmap): Bitmap {
        val argb = if (bitmap.config == Bitmap.Config.ARGB_8888) {
            bitmap
        } else {
            bitmap.copy(Bitmap.Config.ARGB_8888, false).also { bitmap.recycle() }
                ?: throw ImageImportException("图片颜色格式无法转换")
        }
        if (!argb.hasAlpha()) return argb
        val opaque = Bitmap.createBitmap(argb.width, argb.height, Bitmap.Config.ARGB_8888)
        Canvas(opaque).apply {
            drawColor(Color.WHITE)
            drawBitmap(argb, 0f, 0f, null)
        }
        argb.recycle()
        return opaque
    }

    /** 把底层异常转换为用户能看懂的原因，并记录日志便于排查 */
    private fun failure(source: ImageSource, cause: Throwable?): ImageImportException {
        val mime = (source as? ImageSource.FromUri)?.let { runCatching { context.contentResolver.getType(it.uri) }.getOrNull() }
        val reason = when {
            cause is OutOfMemoryError -> "图片太大，内存不足"
            cause is FileNotFoundException || cause is SecurityException ->
                "无法打开图片文件（可能是云端照片尚未下载，或访问授权已失效，请重新选择）"
            mime != null && !mime.startsWith("image/") -> "不是图片文件（$mime）"
            mime != null && (mime.contains("heic") || mime.contains("heif")) && Build.VERSION.SDK_INT < Build.VERSION_CODES.P ->
                "当前系统不支持 HEIC 格式，请先在相册中转换为 JPG"
            mime != null -> "无法解码该图片（$mime）"
            else -> "无法解码该图片"
        }
        Log.w(TAG, "decode failed: $source, mime=$mime", cause)
        return ImageImportException(reason, cause)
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

    /**
     * AI 生成图片的清理（见 [ReferenceCleaner]）：去掉解码器留下的周期格纹，抗锯齿缩放到 [maxSide]，
     * [grain] 时再轻度去颗粒，避免这些伪影在之后的多轮编辑中被逐轮放大成脸上的网格、斜纹。会回收 [bitmap]。
     */
    private fun cleanForReference(bitmap: Bitmap, maxSide: Int, grain: Boolean): Bitmap {
        val result = try {
            ReferenceCleaner.clean(bitmap.toCleanerImage(), maxSide, grain)
        } catch (e: OutOfMemoryError) {
            // 清理需要几份整图大小的数组；内存不足时退回普通缩放，不影响生成
            Log.w(TAG, "清理图片时内存不足，跳过清理", e)
            return scaleDown(bitmap, maxSide).also { if (it !== bitmap) bitmap.recycle() }
        }
        bitmap.recycle()
        if (result.lattices.isNotEmpty()) Log.i(TAG, "去除格纹：${result.lattices}")
        return result.image.toBitmap()
    }

    /** Lanczos 抗锯齿缩放到最长边不超过 [maxSide]；不需要缩放时返回原位图 */
    private fun resizeSmooth(bitmap: Bitmap, maxSide: Int): Bitmap {
        if (max(bitmap.width, bitmap.height) <= maxSide) return bitmap
        return ReferenceCleaner.resize(bitmap.toCleanerImage(), maxSide).toBitmap()
    }

    private fun Bitmap.toCleanerImage(): ReferenceCleaner.Image {
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        return ReferenceCleaner.Image(pixels, width, height)
    }

    private fun ReferenceCleaner.Image.toBitmap(): Bitmap = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)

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

    /** 写 JPEG；[xmp] 不为空时插入该 XMP 段（AI 生成的隐式标识） */
    private fun writeJpeg(bitmap: Bitmap, target: File, quality: Int, xmp: String? = null) {
        target.parentFile?.mkdirs()
        if (xmp == null) {
            target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it) }
        } else {
            target.writeBytes(AigcLabel.inject(compress(bitmap, quality), xmp))
        }
    }

    /** 隐式标识：生成方为本应用（包名），内容编号为图片 id */
    private fun aigcXmp(produceId: String): String = AigcLabel.xmp(AigcLabel.json(context.packageName, produceId))

    /**
     * 导出 AI 生成图片用的副本：右下角加“AI生成”显式标识，并带隐式标识（XMP）。
     * 依据《人工智能生成合成内容标识办法》：提供下载、导出等功能时，文件中应含显式标识。
     */
    private fun labelledCopy(fileName: String): ByteArray {
        if (!exists(fileName)) throw ImageImportException("图片不存在：$fileName")
        val source = decode(ImageSource.FromFile(file(fileName)), MAX_SIDE)
        val marked = drawAiMark(source)
        if (marked !== source) source.recycle()
        val id = fileName.substringAfterLast('/').substringBeforeLast('.').removePrefix(AI_IMAGE_PREFIX)
        return AigcLabel.inject(compress(marked, GENERATED_QUALITY), aigcXmp(id)).also { marked.recycle() }
    }

    /**
     * 在右下角画“AI生成”标识，版式与应用内的玻璃胶囊一致（见 [AiMarkSpec]）：
     * 底下这块图缩小再放大得到磨砂效果，叠半透明的浅色或深色底与一圈高光，右下角偏亮时用深色字，否则用白字。
     */
    private fun drawAiMark(source: Bitmap): Bitmap {
        val bitmap = if (source.isMutable) source else source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(bitmap)
        val short = minOf(bitmap.width, bitmap.height).toFloat()
        val light = cornerLuminance(bitmap) > AiMarkSpec.LIGHT_THRESHOLD
        val text = context.getString(R.string.ai_generated_mark)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (light) Color.rgb(0x1F, 0x1F, 0x22) else Color.WHITE
            textSize = max(short * AiMarkSpec.TEXT, 16f)
            typeface = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Typeface.create(Typeface.DEFAULT, 600, false)
            } else {
                Typeface.DEFAULT_BOLD
            }
            if (!light) setShadowLayer(textSize * 0.06f, 0f, textSize * 0.02f, Color.argb(77, 0, 0, 0))
        }
        val metrics = paint.fontMetrics
        val width = paint.measureText(text) + paint.textSize * AiMarkSpec.PAD_H * 2
        val height = paint.textSize * (AiMarkSpec.LINE_HEIGHT + AiMarkSpec.PAD_V * 2)
        val margin = short * AiMarkSpec.MARGIN
        val rect = RectF(bitmap.width - margin - width, bitmap.height - margin - height, bitmap.width - margin, bitmap.height - margin)
        val radius = height / 2
        val capsule = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }

        // 磨砂：取标识下面的一块（四周多取一些，避免边缘发硬），缩小到 1/8 再放大回来
        val region = Rect(
            (rect.left - radius).toInt().coerceAtLeast(0),
            (rect.top - radius).toInt().coerceAtLeast(0),
            (rect.right + radius).toInt().coerceAtMost(bitmap.width),
            (rect.bottom + radius).toInt().coerceAtMost(bitmap.height),
        )
        val patch = Bitmap.createBitmap(bitmap, region.left, region.top, region.width(), region.height())
        val small = Bitmap.createScaledBitmap(patch, (patch.width / 8).coerceAtLeast(1), (patch.height / 8).coerceAtLeast(1), true)
        val frosted = Bitmap.createScaledBitmap(small, patch.width, patch.height, true)
        canvas.save()
        canvas.clipPath(capsule)
        canvas.drawBitmap(frosted, region.left.toFloat(), region.top.toFloat(), Paint(Paint.FILTER_BITMAP_FLAG))
        canvas.drawColor(if (light) Color.argb(110, 255, 255, 255) else Color.argb(64, 0, 0, 0))
        canvas.restore()
        listOf(patch, small, frosted).distinct().forEach { if (it !== bitmap) it.recycle() }

        // 边缘高光
        val stroke = max(short * 0.002f, 1f)
        val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = Color.argb(if (light) 150 else 90, 255, 255, 255)
        }
        val inset = RectF(rect).apply { inset(stroke / 2, stroke / 2) }
        canvas.drawRoundRect(inset, radius - stroke / 2, radius - stroke / 2, highlight)

        val baseline = rect.centerY() - (metrics.ascent + metrics.descent) / 2
        canvas.drawText(text, rect.left + paint.textSize * AiMarkSpec.PAD_H, baseline, paint)
        return bitmap
    }

    private fun compress(bitmap: Bitmap, quality: Int): ByteArray =
        ByteArrayOutputStream().use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it)
            it.toByteArray()
        }

    companion object {
        private const val TAG = "ImageStore"
        const val IMAGE_DIR = "images"
        const val THUMB_DIR = "thumbs"
        private const val MAX_SIDE = 2048
        private const val THUMB_SIDE = 480
        private const val SIGNATURE_SIDE = 64
        private const val ORIGINAL_QUALITY = 88
        private const val THUMB_QUALITY = 82
        private const val AI_QUALITY = 85

        /**
         * AI 生成的图片按原分辨率解码的上限：在原分辨率去格纹，再缩放到 [MAX_SIDE]。
         * 竖版试穿图最长约 2304，2560 足够容纳；更大的图先由解码器缩小，限制清理时的内存占用
         */
        private const val GENERATED_SOURCE_SIDE = 2560

        /** 模特设定图（横版四列，最宽约 3072）按原分辨率解码的上限：切开后每列再单独清理 */
        private const val SHEET_SOURCE_SIDE = 4096

        /** AI 生成图片的存储质量，与人物参考图的发送质量：见 [saveBitmap]、[readForAi] */
        private const val GENERATED_QUALITY = 95
        private const val REFERENCE_QUALITY = 95
        private const val GALLERY_DIR = "小衣柜"
    }
}
