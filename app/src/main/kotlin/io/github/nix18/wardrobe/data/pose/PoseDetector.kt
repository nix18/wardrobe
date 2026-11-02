package io.github.nix18.wardrobe.data.pose

import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import io.github.nix18.wardrobe.core.domain.PoseFitter
import io.github.nix18.wardrobe.core.model.PosePoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.util.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** 照片中没有检测到完整的人体 */
class PoseNotFoundException : Exception("照片中没有识别到清晰的人物动作，请换一张能看到上半身和髋部的照片")

/**
 * 从照片识别人体动作：ML Kit 姿态检测（精确模式，模型随应用打包，完全在本机离线运行，不需要 Google Play 服务），
 * 得到 33 个关键点（含深度）后转换成 OpenPose 18 点骨骼并居中到 3:4 画布。
 */
@Singleton
class PoseDetector @Inject constructor(private val imageStore: ImageStore) {

    /**
     * @param photo 用于预览的照片（已缩小、摆正）
     * @param onPhoto 叠加在照片上的骨骼（坐标相对照片）
     * @param skeleton 居中、缩放后的动作模板
     */
    class Detection(val photo: Bitmap, val onPhoto: PoseSkeleton, val skeleton: PoseSkeleton)

    suspend fun detect(uri: Uri): Detection {
        val photo = imageStore.decodeUri(uri, MAX_SIDE)
        val landmarks = landmarks(photo)
        val skeleton = PoseFitter.fromBlazePose(landmarks) ?: throw PoseNotFoundException()
        val w = photo.width.toFloat()
        val h = photo.height.toFloat()
        val onPhoto = PoseSkeleton.of(PoseFitter.mapBlazePose(landmarks).mapValues { (_, p) -> PosePoint(p.x / w, p.y / h) })
        return Detection(photo, onPhoto, skeleton)
    }

    /**
     * 检测 [bitmap] 中的人体关键点（像素坐标），按 BlazePose 下标排列（长度 33），没有检测到的为 null。
     * 也用于在生成的图片中定位头部（脸部修复）。
     */
    suspend fun landmarks(bitmap: Bitmap): List<PoseFitter.Landmark?> = withContext(Dispatchers.Default) {
        val options = AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.SINGLE_IMAGE_MODE)
            // 只用 CPU：单张照片识别一次，GPU 加速意义不大；允许 GPU 时 ML Kit 会另起进程跑加速基准测试，
            // 而这一版的原生库与 Java 类对不上（zzib 缺少 byte[] value 字段），该进程每次都会崩溃
            .setPreferredHardwareConfigs(AccuratePoseDetectorOptions.CPU)
            .build()
        val detector = PoseDetection.getClient(options)
        try {
            val pose = detector.process(InputImage.fromBitmap(bitmap, 0)).await()
            val list = MutableList<PoseFitter.Landmark?>(PoseFitter.BLAZEPOSE_LANDMARKS) { null }
            pose.allPoseLandmarks.forEach { l ->
                if (l.landmarkType in list.indices) {
                    // position3D.z：以两髋中点为原点的深度，与 x 同尺度，用于推算侧面、背面骨骼
                    list[l.landmarkType] = PoseFitter.Landmark(l.position.x, l.position.y, l.inFrameLikelihood, l.position3D.z)
                }
            }
            list
        } finally {
            detector.close()
        }
    }

    private companion object {
        /** 检测用的照片尺寸：足够准确，又不会太慢 */
        const val MAX_SIDE = 1280
    }
}
