package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.PoseGuide
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.PoseTemplate

/**
 * 内置的试穿动作。骨骼按约 170cm 的人体比例由关节角度推算（鼻尖约在画面 14% 高度、脚踝约在 93%），
 * 与试穿结果“头顶到鞋底完整入画”的竖版 3:4 构图一致。每个关节带深度（负值朝向镜头），用于推算侧面、背面骨骼。
 * 说明文字用“画面左侧/右侧”指明是哪只手、哪条腿：只写“右手”时图像模型常按观看者的左右理解，与骨骼矛盾，动作就会左右颠倒。
 */
object PosePresets {

    val all: List<PoseGuide> = listOf(
        preset(
            "pose-stand", "自然站立",
            "面向镜头自然站立，双臂自然下垂，双脚与肩同宽",
            "standing naturally facing the camera, arms relaxed at the sides, feet shoulder-width apart",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.322f, 0.392f, 0.008f, 0.297f, 0.527f, -0.006f, 0.634f, 0.237f, 0.004f, 0.678f, 0.392f, 0.008f, 0.703f, 0.527f, -0.006f, 0.440f, 0.509f, 0.000f, 0.420f, 0.724f, -0.006f, 0.410f, 0.930f, 0.004f, 0.560f, 0.509f, 0.000f, 0.580f, 0.724f, -0.006f, 0.590f, 0.930f, 0.004f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-hand-hip", "单手叉腰",
            "画面左侧那只手（人物的右手）叉腰、手肘向外，画面右侧的手臂自然下垂，重心落在画面左侧的腿上",
            "the hand on the left side of the image (the model's right hand) rests on the hip with the elbow pointing out; the arm on the right side of the image hangs relaxed; weight on the leg on the left side of the image",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.230f, 0.358f, 0.029f, 0.388f, 0.427f, -0.020f, 0.634f, 0.237f, 0.004f, 0.671f, 0.393f, 0.008f, 0.690f, 0.529f, -0.006f, 0.440f, 0.509f, 0.000f, 0.430f, 0.724f, -0.006f, 0.425f, 0.931f, 0.004f, 0.560f, 0.509f, 0.000f, 0.605f, 0.722f, -0.006f, 0.624f, 0.928f, 0.004f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-hands-hips", "双手叉腰",
            "双手叉腰、手肘向外，双脚分开站立，自信大方",
            "both hands on the hips with elbows out, feet apart, confident stance",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.230f, 0.358f, 0.029f, 0.388f, 0.427f, -0.020f, 0.634f, 0.237f, 0.004f, 0.770f, 0.358f, 0.029f, 0.612f, 0.427f, -0.020f, 0.440f, 0.509f, 0.000f, 0.410f, 0.723f, -0.006f, 0.396f, 0.929f, 0.004f, 0.560f, 0.509f, 0.000f, 0.590f, 0.723f, -0.006f, 0.604f, 0.929f, 0.004f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-pockets", "双手插兜",
            "双手插在裤兜里，肩膀放松，随意站立",
            "both hands in the trouser pockets, shoulders relaxed, casual stance",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.329f, 0.393f, 0.015f, 0.380f, 0.525f, -0.044f, 0.634f, 0.237f, 0.004f, 0.671f, 0.393f, 0.015f, 0.620f, 0.525f, -0.044f, 0.440f, 0.509f, 0.000f, 0.420f, 0.724f, -0.006f, 0.410f, 0.930f, 0.004f, 0.560f, 0.509f, 0.000f, 0.580f, 0.724f, -0.006f, 0.590f, 0.930f, 0.004f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-one-pocket", "单手插兜",
            "画面左侧那只手（人物的右手）插兜，画面右侧的手臂自然下垂；画面右侧的膝盖微屈，重心在画面左侧的腿上",
            "the hand on the left side of the image (the model's right hand) is in the pocket; the arm on the right side of the image hangs relaxed; the knee on the right side of the image is slightly bent, with the weight on the leg on the left side of the image",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.329f, 0.393f, 0.015f, 0.380f, 0.525f, -0.044f, 0.634f, 0.237f, 0.004f, 0.671f, 0.393f, 0.008f, 0.690f, 0.529f, -0.006f, 0.440f, 0.509f, 0.000f, 0.430f, 0.724f, -0.006f, 0.425f, 0.931f, 0.004f, 0.560f, 0.509f, 0.000f, 0.545f, 0.724f, -0.029f, 0.583f, 0.928f, 0.004f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-walk", "行走",
            "朝镜头迈步行走：画面左侧的腿（人物的右腿）在前，画面右侧的腿在后、膝盖微屈，双臂与腿交替自然摆动",
            "walking towards the camera mid-stride: the leg on the left side of the image (the model's right leg) is forward, the leg on the right side of the image is behind with the knee slightly bent, arms swinging opposite to the legs",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.329f, 0.393f, 0.044f, 0.317f, 0.529f, 0.078f, 0.634f, 0.237f, 0.004f, 0.663f, 0.394f, -0.044f, 0.646f, 0.516f, -0.093f, 0.440f, 0.509f, 0.000f, 0.450f, 0.724f, -0.068f, 0.440f, 0.941f, -0.059f, 0.560f, 0.509f, 0.000f, 0.579f, 0.713f, 0.029f, 0.604f, 0.894f, 0.107f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-arms-crossed", "双臂交叉",
            "双臂交叉抱在胸前，双脚与肩同宽",
            "arms crossed over the chest, feet shoulder-width apart",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.329f, 0.393f, -0.034f, 0.508f, 0.365f, -0.073f, 0.634f, 0.237f, 0.004f, 0.671f, 0.393f, -0.034f, 0.492f, 0.365f, -0.073f, 0.440f, 0.509f, 0.000f, 0.420f, 0.724f, -0.006f, 0.410f, 0.930f, 0.004f, 0.560f, 0.509f, 0.000f, 0.580f, 0.724f, -0.006f, 0.590f, 0.930f, 0.004f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-wave", "挥手",
            "画面左侧那只手（人物的右手）举过头顶向镜头挥手，画面右侧的手臂自然下垂",
            "the hand on the left side of the image (the model's right hand) is raised above the head, waving at the camera; the arm on the right side of the image hangs relaxed",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.158f, 0.210f, -0.010f, 0.111f, 0.078f, -0.034f, 0.634f, 0.237f, 0.004f, 0.678f, 0.392f, 0.008f, 0.703f, 0.527f, -0.006f, 0.440f, 0.509f, 0.000f, 0.420f, 0.724f, -0.006f, 0.410f, 0.930f, 0.004f, 0.560f, 0.509f, 0.000f, 0.580f, 0.724f, -0.006f, 0.590f, 0.930f, 0.004f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-cross-legs", "交叉腿站立",
            "双腿在脚踝处交叉站立，画面左侧那只手（人物的右手）叉腰，画面右侧的手臂自然下垂",
            "standing with the legs crossed at the ankles; the hand on the left side of the image (the model's right hand) rests on the hip; the arm on the right side of the image hangs relaxed",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.230f, 0.358f, 0.029f, 0.388f, 0.427f, -0.020f, 0.634f, 0.237f, 0.004f, 0.671f, 0.393f, 0.008f, 0.690f, 0.529f, -0.006f, 0.440f, 0.509f, 0.000f, 0.470f, 0.723f, -0.006f, 0.518f, 0.926f, -0.012f, 0.560f, 0.509f, 0.000f, 0.530f, 0.723f, -0.006f, 0.473f, 0.925f, 0.012f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-hand-head", "单手扶头",
            "画面右侧那只手（人物的左手）抬起轻扶头侧（像在整理头发），画面左侧的手臂自然下垂",
            "the hand on the right side of the image (the model's left hand) is raised to touch the side of the head as if fixing the hair; the arm on the left side of the image hangs relaxed",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.322f, 0.392f, 0.008f, 0.297f, 0.527f, -0.006f, 0.634f, 0.237f, 0.004f, 0.783f, 0.125f, 0.029f, 0.602f, 0.114f, -0.010f, 0.440f, 0.509f, 0.000f, 0.420f, 0.724f, -0.006f, 0.410f, 0.930f, 0.004f, 0.560f, 0.509f, 0.000f, 0.580f, 0.724f, -0.006f, 0.590f, 0.930f, 0.004f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
        preset(
            "pose-sit", "坐姿",
            "面向镜头坐在高凳上，大腿朝向镜头，小腿自然垂下，双手放在大腿上",
            "sitting on a stool facing the camera, thighs pointing towards the camera, lower legs hanging naturally, hands resting on the thighs",
            0.500f, 0.140f, -0.029f, 0.500f, 0.232f, -0.004f, 0.366f, 0.237f, 0.004f, 0.337f, 0.394f, -0.015f, 0.374f, 0.528f, -0.107f, 0.634f, 0.237f, 0.004f, 0.663f, 0.394f, -0.015f, 0.626f, 0.528f, -0.107f, 0.440f, 0.509f, 0.000f, 0.407f, 0.603f, -0.192f, 0.397f, 0.809f, -0.192f, 0.560f, 0.509f, 0.000f, 0.593f, 0.603f, -0.192f, 0.603f, 0.809f, -0.192f, 0.479f, 0.126f, -0.023f, 0.521f, 0.126f, -0.023f, 0.456f, 0.134f, 0.006f, 0.544f, 0.134f, 0.006f,
        ),
    )

    private val byId = all.associateBy { it.id }

    fun get(id: String?): PoseGuide? = id?.let { byId[it] }

    private fun preset(id: String, name: String, description: String, descriptionEn: String, vararg xyz: Float) =
        PoseGuide(id, name, description, descriptionEn, PoseSkeleton.of3(*xyz), isPreset = true)
}

/**
 * 用户模板（照片生成的动作）作为试穿动作使用：
 * - 骨骼的深度按骨头长度重建（[PoseDepth]），侧面、背面骨骼才与正面对得上；
 * - 有来源照片时直接参考照片；旧模板无用户说明时，只描述可见二维位置，不猜测动作类别。
 * [PoseGuide.description] 仍是用户写的说明（编辑页显示、修改的就是它）
 */
fun PoseTemplate.toGuide(): PoseGuide {
    val rebuilt = if (sourceImage == null) PoseDepth.rebuild(skeleton) else skeleton
    val own = description.trim()
    val auto = if (sourceImage == null && own.isEmpty()) PoseDescriber.describePhoto(skeleton) else null
    val zh = listOfNotNull(own.ifEmpty { null }, auto?.zh).joinToString("；")
    val en = when {
        auto == null -> ""
        own.isEmpty() -> auto.en
        else -> "${auto.en} (the user's note: $own)"
    }
    return PoseGuide(id, name, description, descriptionEn = "", skeleton = rebuilt, isPreset = false, promptText = zh, promptTextEn = en, sourceImage = sourceImage, sourceMirrored = sourceMirrored)
}
