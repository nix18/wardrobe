package io.github.nix18.wardrobe.data.pose

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import java.io.ByteArrayOutputStream

/**
 * 按 OpenPose 的风格画动作骨骼：彩色连线 + 关节圆点。
 * 界面预览与发送给图像模型的骨骼图共用同一套画法，所见即所发。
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
     * 线宽与圆点大小按区域宽度缩放。
     */
    fun draw(canvas: Canvas, skeleton: PoseSkeleton, left: Float, top: Float, width: Float, height: Float) {
        synchronized(this) {
            linePaint.strokeWidth = (width * LINE_RATIO).coerceAtLeast(1.5f)
            val radius = (width * JOINT_RATIO).coerceAtLeast(1.5f)
            PoseSkeleton.LIMBS.forEachIndexed { i, (a, b) ->
                val p = skeleton[a] ?: return@forEachIndexed
                val q = skeleton[b] ?: return@forEachIndexed
                linePaint.color = color(i, LINE_ALPHA)
                canvas.drawLine(left + p.x * width, top + p.y * height, left + q.x * width, top + q.y * height, linePaint)
            }
            skeleton.points.forEachIndexed { i, p ->
                if (p == null) return@forEachIndexed
                jointPaint.color = color(i, 255)
                canvas.drawCircle(left + p.x * width, top + p.y * height, radius, jointPaint)
            }
        }
    }

    /** 黑色背景的骨骼图（PNG），作为试穿的动作参考图 */
    fun renderForAi(skeleton: PoseSkeleton): ImagePayload {
        val bitmap = Bitmap.createBitmap(AI_WIDTH, AI_HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.BLACK)
            draw(canvas, skeleton, 0f, 0f, AI_WIDTH.toFloat(), AI_HEIGHT.toFloat())
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            return ImagePayload(out.toByteArray(), "image/png", AI_WIDTH, AI_HEIGHT)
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
}
