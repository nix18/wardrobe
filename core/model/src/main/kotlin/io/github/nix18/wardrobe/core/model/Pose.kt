package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/**
 * 人体关键点，顺序与 OpenPose BODY-18 一致（图像模型与 ControlNet 生态最熟悉的骨骼格式）。
 * “左/右”指人物自身的左右：面向镜头时，人物的右手在画面左侧。
 */
enum class PoseJoint(val label: String) {
    NOSE("鼻尖"),
    NECK("颈部"),
    RIGHT_SHOULDER("右肩"),
    RIGHT_ELBOW("右肘"),
    RIGHT_WRIST("右手腕"),
    LEFT_SHOULDER("左肩"),
    LEFT_ELBOW("左肘"),
    LEFT_WRIST("左手腕"),
    RIGHT_HIP("右髋"),
    RIGHT_KNEE("右膝"),
    RIGHT_ANKLE("右脚踝"),
    LEFT_HIP("左髋"),
    LEFT_KNEE("左膝"),
    LEFT_ANKLE("左脚踝"),
    RIGHT_EYE("右眼"),
    LEFT_EYE("左眼"),
    RIGHT_EAR("右耳"),
    LEFT_EAR("左耳"),
}

/**
 * 归一化坐标：x 相对画布宽度、y 相对画布高度，取值 0~1，原点在左上角。
 * [z] 为深度（以画布高度为单位，原点在两髋中点，负值朝向镜头），用于推算侧面、背面的骨骼；没有深度信息时为 null。
 */
@Serializable
data class PosePoint(val x: Float, val y: Float, val z: Float? = null)

/**
 * 一个动作骨骼：[points] 按 [PoseJoint] 顺序排列，看不到的关节为 null。
 * 坐标归一化到宽高比为 [ASPECT] 的竖版画布，与试穿结果的构图一致。
 */
@Serializable
data class PoseSkeleton(val points: List<PosePoint?>) {

    operator fun get(joint: PoseJoint): PosePoint? = points.getOrNull(joint.ordinal)

    val visibleJoints: Int get() = points.count { it != null }

    /**
     * 左右翻转：画面水平镜像，同时交换左右关节，得到“另一只手/脚”做同样动作的骨骼。
     * 用于修正镜子自拍等左右颠倒的照片生成的模板。
     */
    fun mirrored(): PoseSkeleton = PoseSkeleton(
        PoseJoint.entries.map { joint ->
            get(MIRROR[joint] ?: joint)?.let { p -> PosePoint(1f - p.x, p.y, p.z) }
        },
    )

    /** 所有关节都有深度信息时，可以推算侧面、背面的骨骼 */
    val hasDepth: Boolean get() = points.any { it != null } && points.all { it == null || it.z != null }

    /** 是否有足够的关节构成可用的动作参考（至少要看到躯干与一侧手臂或腿） */
    val isUsable: Boolean
        get() = visibleJoints >= MIN_JOINTS &&
            (get(PoseJoint.RIGHT_SHOULDER) != null || get(PoseJoint.LEFT_SHOULDER) != null) &&
            (get(PoseJoint.RIGHT_HIP) != null || get(PoseJoint.LEFT_HIP) != null)

    companion object {
        /** 人物右侧的关节（面向镜头时在画面左侧） */
        val RIGHT_SIDE: Set<PoseJoint> = setOf(
            PoseJoint.RIGHT_SHOULDER, PoseJoint.RIGHT_ELBOW, PoseJoint.RIGHT_WRIST,
            PoseJoint.RIGHT_HIP, PoseJoint.RIGHT_KNEE, PoseJoint.RIGHT_ANKLE, PoseJoint.RIGHT_EYE, PoseJoint.RIGHT_EAR,
        )

        /** 左右对应的关节 */
        private val MIRROR: Map<PoseJoint, PoseJoint> = listOf(
            PoseJoint.RIGHT_SHOULDER to PoseJoint.LEFT_SHOULDER,
            PoseJoint.RIGHT_ELBOW to PoseJoint.LEFT_ELBOW,
            PoseJoint.RIGHT_WRIST to PoseJoint.LEFT_WRIST,
            PoseJoint.RIGHT_HIP to PoseJoint.LEFT_HIP,
            PoseJoint.RIGHT_KNEE to PoseJoint.LEFT_KNEE,
            PoseJoint.RIGHT_ANKLE to PoseJoint.LEFT_ANKLE,
            PoseJoint.RIGHT_EYE to PoseJoint.LEFT_EYE,
            PoseJoint.RIGHT_EAR to PoseJoint.LEFT_EAR,
        ).flatMap { (r, l) -> listOf(r to l, l to r) }.toMap()

        /** 画布宽高比（宽 / 高），即竖版 3:4 */
        const val ASPECT = 3f / 4f

        const val MIN_JOINTS = 6

        /** 骨骼连线（OpenPose 的 limbSeq），下标与 [COLORS] 一一对应 */
        val LIMBS: List<Pair<PoseJoint, PoseJoint>> = listOf(
            PoseJoint.NECK to PoseJoint.RIGHT_SHOULDER,
            PoseJoint.NECK to PoseJoint.LEFT_SHOULDER,
            PoseJoint.RIGHT_SHOULDER to PoseJoint.RIGHT_ELBOW,
            PoseJoint.RIGHT_ELBOW to PoseJoint.RIGHT_WRIST,
            PoseJoint.LEFT_SHOULDER to PoseJoint.LEFT_ELBOW,
            PoseJoint.LEFT_ELBOW to PoseJoint.LEFT_WRIST,
            PoseJoint.NECK to PoseJoint.RIGHT_HIP,
            PoseJoint.RIGHT_HIP to PoseJoint.RIGHT_KNEE,
            PoseJoint.RIGHT_KNEE to PoseJoint.RIGHT_ANKLE,
            PoseJoint.NECK to PoseJoint.LEFT_HIP,
            PoseJoint.LEFT_HIP to PoseJoint.LEFT_KNEE,
            PoseJoint.LEFT_KNEE to PoseJoint.LEFT_ANKLE,
            PoseJoint.NECK to PoseJoint.NOSE,
            PoseJoint.NOSE to PoseJoint.RIGHT_EYE,
            PoseJoint.RIGHT_EYE to PoseJoint.RIGHT_EAR,
            PoseJoint.NOSE to PoseJoint.LEFT_EYE,
            PoseJoint.LEFT_EYE to PoseJoint.LEFT_EAR,
        )

        /** OpenPose 的标准配色（RGB），关节 i 与连线 i 使用第 i 个颜色 */
        val COLORS: List<Int> = listOf(
            0xFF0000, 0xFF5500, 0xFFAA00, 0xFFFF00, 0xAAFF00, 0x55FF00, 0x00FF00, 0x00FF55, 0x00FFAA,
            0x00FFFF, 0x00AAFF, 0x0055FF, 0x0000FF, 0x5500FF, 0xAA00FF, 0xFF00FF, 0xFF00AA, 0xFF0055,
        )

        fun of(points: Map<PoseJoint, PosePoint>): PoseSkeleton = PoseSkeleton(PoseJoint.entries.map { points[it] })

        /** 由 18 组 (x, y, z) 构造，NaN 表示缺失 */
        fun of3(vararg xyz: Float): PoseSkeleton {
            require(xyz.size == PoseJoint.entries.size * 3) { "需要 ${PoseJoint.entries.size} 组坐标" }
            return PoseSkeleton(
                PoseJoint.entries.indices.map { i ->
                    val x = xyz[i * 3]
                    val y = xyz[i * 3 + 1]
                    val z = xyz[i * 3 + 2]
                    if (x.isNaN() || y.isNaN()) null else PosePoint(x, y, z.takeUnless { it.isNaN() })
                },
            )
        }

        /** 由 18 对坐标构造，NaN 表示缺失 */
        fun of(vararg xy: Float): PoseSkeleton {
            require(xy.size == PoseJoint.entries.size * 2) { "需要 ${PoseJoint.entries.size} 对坐标" }
            return PoseSkeleton(
                PoseJoint.entries.indices.map { i ->
                    val x = xy[i * 2]
                    val y = xy[i * 2 + 1]
                    if (x.isNaN() || y.isNaN()) null else PosePoint(x, y)
                },
            )
        }
    }
}

/** 用户从照片生成的动作模板（参与同步） */
@Serializable
data class PoseTemplate(
    override val id: String,
    val name: String,
    /** 动作的文字说明，图像模型参考图数量不够时只发送文字 */
    val description: String = "",
    val skeleton: PoseSkeleton,
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    /** 动作来源照片；试穿时只参考姿势，不作为长相或衣物来源。旧模板为 null。 */
    val sourceImage: String? = null,
    val sourceMirrored: Boolean = false,
) : SyncEntity {
    fun mirrored(): PoseTemplate = copy(skeleton = skeleton.mirrored(), sourceMirrored = !sourceMirrored)

    /** 旧设备改名或翻转后同步回来时，不丢弃它不认识的动作原图字段。 */
    fun fromLegacyDevice(local: PoseTemplate?): PoseTemplate = when {
        local == null || local.sourceImage == null -> this
        skeleton == local.skeleton -> copy(sourceImage = local.sourceImage, sourceMirrored = local.sourceMirrored)
        skeleton == local.skeleton.mirrored() -> copy(sourceImage = local.sourceImage, sourceMirrored = !local.sourceMirrored)
        else -> this
    }
}

/**
 * 试穿时使用的动作：内置预设或用户模板。
 * [descriptionEn] 用于英文提示词（GPT / Gemini 等），用户模板没有英文说明时为空。
 * [promptText]、[promptTextEn] 是发给图像模型的说明：内置动作就是 [description]、[descriptionEn]；
 * 用户模板在用户写的说明之外，补上按骨骼写出的说明（见 core:domain 的 PoseDescriber）。
 */
data class PoseGuide(
    val id: String,
    val name: String,
    val description: String,
    val descriptionEn: String,
    val skeleton: PoseSkeleton,
    val isPreset: Boolean,
    val promptText: String = description,
    val promptTextEn: String = descriptionEn,
    val sourceImage: String? = null,
    val sourceMirrored: Boolean = false,
)
