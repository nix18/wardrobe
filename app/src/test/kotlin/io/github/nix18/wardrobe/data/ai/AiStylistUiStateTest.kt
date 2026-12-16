package io.github.nix18.wardrobe.data.ai

import io.github.nix18.wardrobe.core.ai.AiOutfitProposal
import org.junit.Assert.assertEquals
import org.junit.Test

class AiStylistUiStateTest {

    @Test
    fun activeCheckedIdsPreservesProposalLayeringOrderWhenTogglingPieces() {
        val proposal0 = AiOutfitProposal(
            title = "温柔通勤叠穿",
            vibe = "奶油知性",
            reason = "白T打底配浅蓝衬衫与阔腿裤，层次清爽。",
            garmentIds = listOf("inner_tee", "outer_shirt", "wide_jeans", "canvas_shoes"),
        )
        val proposal1 = AiOutfitProposal(
            title = "法式茶歇裙装",
            vibe = "浪漫看展",
            reason = "碎花连衣裙搭配针织开衫，温柔出片。",
            garmentIds = listOf("floral_dress", "knit_cardigan"),
        )

        val initial = AiStylistUiState(
            proposals = listOf(proposal0, proposal1),
            activeIndex = 0,
            checkedIdsByProposal = mapOf(
                0 to setOf("canvas_shoes", "inner_tee", "wide_jeans"), // 用户取消了 outer_shirt
                1 to proposal1.garmentIds.toSet(),
            ),
        )

        // 即使 Set 无序，activeCheckedIds 依然严格保持 proposal.garmentIds 由内到外的试穿叠穿顺序
        assertEquals(listOf("inner_tee", "wide_jeans", "canvas_shoes"), initial.activeCheckedIds)

        val switched = initial.copy(activeIndex = 1)
        assertEquals(listOf("floral_dress", "knit_cardigan"), switched.activeCheckedIds)
    }
}
