package io.github.nix18.wardrobe.pose

import android.app.Instrumentation
import android.graphics.BitmapFactory
import android.os.Bundle
import io.github.nix18.wardrobe.core.domain.PoseFitter
import io.github.nix18.wardrobe.core.domain.toGuide
import io.github.nix18.wardrobe.core.model.PoseTemplate
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.pose.PoseDetector
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Opt-in device probe: am instrument -w -e photo <app-readable path> <test package>/.pose.PoseProbe */
class PoseProbe : Instrumentation() {
    private lateinit var args: Bundle
    override fun onCreate(arguments: Bundle) { super.onCreate(arguments); args = arguments; start() }
    override fun onStart() {
        val result = Bundle()
        try {
            val bitmap = requireNotNull(BitmapFactory.decodeFile(requireNotNull(args.getString("photo"))))
            val raw = runBlocking { PoseDetector(ImageStore(targetContext)).landmarks(bitmap) }
            val skeleton = requireNotNull(PoseFitter.fromBlazePose(raw))
            val guide = PoseTemplate("probe", "photo", "", skeleton, 0, 0).toGuide()
            val json = JSONObject().put("width", bitmap.width).put("height", bitmap.height)
                .put("landmarks", JSONArray(raw.map { l -> l?.let {
                    JSONObject().put("x", it.x).put("y", it.y).put("z", it.z).put("confidence", it.confidence)
                } ?: JSONObject.NULL }))
                .put("description", guide.promptText).put("descriptionEn", guide.promptTextEn)
            val output = File(targetContext.cacheDir, "pose-probe.json")
            output.writeText(json.toString(2))
            bitmap.recycle()
            result.putString("stream", "Pose probe passed: ${output.path}\n${guide.promptText}\n")
            finish(-1, result)
        } catch (e: Exception) {
            result.putString("stream", e.stackTraceToString()); finish(0, result)
        }
    }
}
