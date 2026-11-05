package io.github.nix18.wardrobe.data.pose

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RectF
import io.github.nix18.wardrobe.core.domain.PoseViews
import io.github.nix18.wardrobe.core.model.TryOnView
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import java.io.ByteArrayOutputStream

/**
 * 按 OpenPose 的风格画动作骨骼：彩色连线 + 关节圆点。
 * 界面预览与发送给图像模型的骨骼图共用同一套画法；只是发给模型的图不画脸部连线（见 [renderForAi]）。
 */
object PoseRenderer {

    /** 发送给图像模型的骨骼图尺寸（竖版 3:4，与试穿结果的构图一致） */
    const val AI_WIDTH = 768
    const val AI_HEIGHT = 1024

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val jointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    /**
     * 在 [canvas] 的 (left, top, width, height) 区域内画骨骼；骨骼坐标是相对该区域的 0~1。
     * 线宽与圆点大小按区域宽度缩放。[far] 中的关节（远离镜头一侧）先画，并且更暗、更细，被近侧肢体压在下面。
     * [faceLines] 为 false 时不画颈—鼻—眼—耳的连线，脸部关节只画小圆点（仍能看出头的朝向）。
     */
    fun draw(
        canvas: Canvas,
        skeleton: PoseSkeleton,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        far: Set<PoseJoint> = emptySet(),
        faceLines: Boolean = true,
    ) {
        synchronized(this) {
            val lineWidth = (width * LINE_RATIO).coerceAtLeast(1.5f)
            val radius = (width * JOINT_RATIO).coerceAtLeast(1.5f)
            // 先画远侧，再画近侧
            for (farPass in listOf(true, false)) {
                linePaint.strokeWidth = if (farPass) lineWidth * FAR_SCALE else lineWidth
                PoseSkeleton.LIMBS.forEachIndexed { i, (a, b) ->
                    val p = skeleton[a] ?: return@forEachIndexed
                    val q = skeleton[b] ?: return@forEachIndexed
                    // 一端在远侧（如颈部到右肩）就算远侧肢体
                    if ((a in far || b in far) != farPass) return@forEachIndexed
                    if (!faceLines && (a in FACE || b in FACE)) return@forEachIndexed
                    linePaint.color = color(i, if (farPass) FAR_LINE_ALPHA else LINE_ALPHA)
                    canvas.drawLine(left + p.x * width, top + p.y * height, left + q.x * width, top + q.y * height, linePaint)
                }
                skeleton.points.forEachIndexed { i, p ->
                    if (p == null || (PoseJoint.entries[i] in far) != farPass) return@forEachIndexed
                    jointPaint.color = color(i, if (farPass) FAR_JOINT_ALPHA else 255)
                    val r = (if (farPass) radius * FAR_SCALE else radius) * if (!faceLines && PoseJoint.entries[i] in FACE) FACE_SCALE else 1f
                    canvas.drawCircle(left + p.x * width, top + p.y * height, r, jointPaint)
                }
            }
        }
    }

    /** 原照片 + 已转身的背面几何，共用一个参考图名额；不能把关节身份与画面镜像混为一谈。 */
    fun photoGuideForAi(photo: ImagePayload, skeleton: PoseSkeleton): ImagePayload {
        val source = requireNotNull(BitmapFactory.decodeByteArray(photo.bytes, 0, photo.bytes.size))
        val sheet = Bitmap.createBitmap(AI_WIDTH * 2, AI_HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(sheet)
            canvas.drawColor(Color.BLACK)
            val scale = minOf(AI_WIDTH.toFloat() / source.width, AI_HEIGHT.toFloat() / source.height)
            val w = source.width * scale
            val h = source.height * scale
            val x = (AI_WIDTH - w) / 2
            val y = (AI_HEIGHT - h) / 2
            canvas.drawBitmap(source, null, RectF(x, y, x + w, y + h), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            val back = requireNotNull(PoseViews.project(skeleton, TryOnView.BACK))
            draw(canvas, back, AI_WIDTH.toFloat(), 0f, AI_WIDTH.toFloat(), AI_HEIGHT.toFloat(), faceLines = false)
            val bytes = ByteArrayOutputStream()
            sheet.compress(Bitmap.CompressFormat.PNG, 100, bytes)
            return ImagePayload(bytes.toByteArray(), "image/png", sheet.width, sheet.height)
        } finally {
            source.recycle()
            sheet.recycle()
        }
    }

    /**
     * 黑色背景的骨骼图（PNG），作为试穿的动作参考图。
     * 不画脸部连线：粗的斜线横穿脸部区域，图像模型会把它们“画”成脸上斜向的阴影或网格状纹理。
     */
    fun renderForAi(skeleton: PoseSkeleton, far: Set<PoseJoint> = emptySet()): ImagePayload {
        val bitmap = Bitmap.createBitmap(AI_WIDTH, AI_HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.BLACK)
            draw(canvas, skeleton, 0f, 0f, AI_WIDTH.toFloat(), AI_HEIGHT.toFloat(), far, faceLines = false)
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            return ImagePayload(out.toByteArray(), "image/png", AI_WIDTH, AI_HEIGHT)
        } finally {
            bitmap.recycle()
        }
    }

    /**
     * 几个视角的骨骼并排画成一张（几个视角一起生成试穿图时用），从左到右与 [skeletons] 的顺序相同；
     * 每个视角的远侧关节（[Pair.second]）画得暗一些
     */
    fun renderSheetForAi(skeletons: List<Pair<PoseSkeleton, Set<PoseJoint>>>): ImagePayload {
        val width = AI_WIDTH * skeletons.size
        val bitmap = Bitmap.createBitmap(width, AI_HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.BLACK)
            skeletons.forEachIndexed { i, (skeleton, far) ->
                draw(canvas, skeleton, i * AI_WIDTH.toFloat(), 0f, AI_WIDTH.toFloat(), AI_HEIGHT.toFloat(), far, faceLines = false)
            }
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            return ImagePayload(out.toByteArray(), "image/png", width, AI_HEIGHT)
        } finally {
            bitmap.recycle()
        }
    }

    private fun color(index: Int, alpha: Int): Int {
        val rgb = PoseSkeleton.COLORS[index % PoseSkeleton.COLORS.size]
        return (alpha shl 24) or rgb
    }

    /** 768 宽时线宽约 12px、圆点半径约 8px，比 OpenPose 原图略粗，图像模型更容易看清 */
    private const val LINE_RATIO = 0.016f
    private const val JOINT_RATIO = 0.0105f
    private const val LINE_ALPHA = 0xC0
    private const val FAR_LINE_ALPHA = 0x55
    private const val FAR_JOINT_ALPHA = 0x80
    private const val FAR_SCALE = 0.65f

    /** 脸部关节：发给模型的骨骼图中只画小圆点，不画连线 */
    private val FACE = setOf(PoseJoint.NOSE, PoseJoint.RIGHT_EYE, PoseJoint.LEFT_EYE, PoseJoint.RIGHT_EAR, PoseJoint.LEFT_EAR)
    private const val FACE_SCALE = 0.6f
}
