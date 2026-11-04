package io.github.nix18.wardrobe.core.model

/** 外套的穿法 */
enum class OuterStyle(val label: String) {
    OPEN("敞开"),
    CLOSED("扣上"),
}

/** 上衣下摆 */
enum class HemStyle(val label: String) {
    OUT("放在外面"),
    TUCKED("塞进下装"),
}

/**
 * 试穿的穿法：衣物参考图看不出来、各视角容易各画各的部分，由应用定好后原样写进每个视角的提示词。
 * 只对选中的衣物生效：选了外套才看 [outer]，选了上装（且没有连衣裙）才看 [hem]。
 */
data class Styling(
    val outer: OuterStyle = OuterStyle.OPEN,
    val hem: HemStyle = HemStyle.OUT,
) {
    companion object {
        fun appliesToOuter(slots: Set<TryOnSlot>): Boolean = TryOnSlot.OUTER in slots

        fun appliesToHem(slots: Set<TryOnSlot>): Boolean = TryOnSlot.TOP in slots && TryOnSlot.DRESS !in slots
    }
}
