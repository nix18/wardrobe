package io.github.nix18.wardrobe.core.ai.prompt

/** 场景只控制环境、相机与光照，人物和衣物仍各有独立的参考来源。 */
object ScenePrompts {
    fun role(english: Boolean) = if (english)
        "empty background reference: use this exact environment and composition, never use it as the person's identity, pose or clothing"
    else "空场景参考图：只取环境和构图，不作为人物长相、动作或衣物来源"

    fun rule(index: Int?, description: String, english: Boolean): String {
        if (index == null) return if (english)
            "Keep the neutral backdrop and framing of the model base; do not recolour the background."
        else "背景与构图保持模特底图的样子，不给背景调色。"
        val detail = description.trim().let { if (it.isEmpty()) "" else " $it" }
        return if (english) {
            "Scene: use the empty environment in Image $index.$detail " +
                "The CAMERA and BACKGROUND stay FIXED across all views: same landmarks, floor, horizon, lens, framing, light direction and colour temperature. " +
                "Only the model turns in place to front, side or back; do not orbit the camera or mirror/rebuild the room. " +
                "Place the feet naturally on the same floor plane with matching soft contact shadows. Keep the person at the same scale and location. " +
                "Match the environment's broad lighting with soft fill on the face; retain the selected makeup and skin finish, normal anatomy and garment colours. " +
                "No global colour filter, harsh stripes on skin, extra people, duplicate limbs, mannequins or props covering the outfit. " +
                "If the scene reference is a simplified studio layout, render its materials as a photoreal environment while keeping its geometry. " +
                "This selected scene replaces any generic plain-background instruction elsewhere."
        } else {
            "场景：采用图${index}的空背景。$detail 相机和背景在所有视角固定：地标、地面、地平线、镜头、构图、光源方向和色温一致。" +
                "只让模特在同一位置转成正面、侧面或背面，不绕人物移动相机，不镜像或重建场景。" +
                "脚自然落在同一地平面，接触阴影柔和可信，人物大小与位置一致。人物顺应场景的大方向光线，脸部柔和补光；保留所选妆容与皮肤质感、正常身体结构和衣物原色。" +
                "不对全图调色，不在皮肤上增加强烈条纹阴影，不增加其他人物、重复肢体、人台或遮挡衣物的道具。" +
                "若参考是简化影棚构图，将材质呈现为真实摄影环境，几何布局不变。此处选定场景优先于其他通用纯色背景要求。"
        }
    }

    fun extract(english: Boolean): String = if (english) {
        "Create ONE reusable empty background plate from Image 1. Remove all people, faces, hair, bodies, mannequins, clothing, bags and handheld foreground items, " +
            "and their cast shadows/reflections. Reconstruct only the areas they occluded. Preserve the existing architecture, vegetation, fixed furniture, " +
            "floor, camera position, horizon, perspective, textures, light direction and colour. Keep a clear central space and usable floor for a full-body model. " +
            "Do not add a person, alter the setting, beautify a face, apply a style filter, add text or a watermark. Return a single empty scene with no panels."
    } else {
        "从图1提取一张可重复使用的空背景。移除所有人物、脸、头发、身体、人台、衣物、包和手持前景物体，以及它们的投影和倒影，仅补全原来被遮挡的环境。" +
            "保留建筑、植被、固定家具、地面、相机位置、地平线、透视、材质、光源方向和颜色。中心留有完整人物可以站立的空间和地面。" +
            "不增加人物、不更换场景、不处理人脸、不加滤镜、文字或水印。只返回一张无分栏的空场景。"
    }
}
