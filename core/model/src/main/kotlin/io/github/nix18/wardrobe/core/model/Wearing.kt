package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class BodySide(val label: String) { UNKNOWN("按原图"), CENTER("居中"), LEFT("人物左侧"), RIGHT("人物右侧"), BOTH("两侧") }

/** 只保存该单品的佩戴细节，身体部位由分类目录决定。左右以人物自身为准。 */
@Serializable
data class Wearing(
    val side: BodySide = BodySide.UNKNOWN,
    val quantity: Int? = null,
    val position: String = "",
    val coverage: String = "",
)

/** 任务和真实接口实验共用同一份单品说明。 */
fun TryOnPart.referenceDescription(categoryName: String): String = listOfNotNull(
    name, "分类：$categoryName", description,
    wearing.quantity?.let { "数量 $it" },
    wearing.side.takeIf { it != BodySide.UNKNOWN }?.let { "身体侧：${it.label}" },
    wearing.position, wearing.coverage,
).filter { it.isNotBlank() }.joinToString("；")
