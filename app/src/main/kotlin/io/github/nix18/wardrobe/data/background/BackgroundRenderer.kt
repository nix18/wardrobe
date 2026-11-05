package io.github.nix18.wardrobe.data.background

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.model.BackgroundTemplate
import java.io.ByteArrayOutputStream

/** 参数固定的影棚构图参考；界面与发给模型的图片使用同一画法。 */
object BackgroundRenderer {
    fun bitmap(template: BackgroundTemplate, width: Int = 768, height: Int = 1024): Bitmap {
        val key = template.image.substringAfter("builtin:")
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bitmap); c.scale(width / 768f, height / 1024f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val (wall, floor) = when (key) {
            "stone" -> 0xFFE1E0DD.toInt() to 0xFFCFCECA.toInt()
            "arch" -> 0xFFF0E7DA.toInt() to 0xFFE0D3C1.toInt()
            "window" -> 0xFFF2F1EB.toInt() to 0xFFDBCCB5.toInt()
            else -> 0xFFF5F1E9.toInt() to 0xFFE6E0D5.toInt()
        }
        p.shader = LinearGradient(0f, 0f, 768f, 780f, intArrayOf(Color.WHITE, wall), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, 768f, 1024f, p)
        p.shader = LinearGradient(0f, 730f, 0f, 1024f, wall, floor, Shader.TileMode.CLAMP)
        c.drawRect(0f, 730f, 768f, 1024f, p); p.shader = null
        if (key == "arch") {
            p.color = 0xFFDDD0BC.toInt(); c.drawRoundRect(-70f, 100f, 240f, 760f, 155f, 155f, p)
            p.color = 0xFFE8DDCC.toInt(); c.drawRoundRect(-48f, 125f, 215f, 780f, 133f, 133f, p)
            c.drawRect(-48f, 390f, 215f, 780f, p)
        }
        if (key == "window") {
            p.color = 0xFFD7DDD7.toInt(); c.drawRect(35f, 100f, 205f, 690f, p)
            p.color = 0xFFFAFCF8.toInt(); c.drawRect(46f, 111f, 194f, 679f, p)
            p.color = 0xFFE3E5DD.toInt(); c.drawRect(115f, 111f, 122f, 679f, p); c.drawRect(46f, 378f, 194f, 385f, p)
        }
        return bitmap
    }
    fun forAi(template: BackgroundTemplate): ImagePayload {
        val b = bitmap(template)
        return try { val out = ByteArrayOutputStream(); b.compress(Bitmap.CompressFormat.PNG, 100, out)
            ImagePayload(out.toByteArray(), "image/png", b.width, b.height)
        } finally { b.recycle() }
    }
}
