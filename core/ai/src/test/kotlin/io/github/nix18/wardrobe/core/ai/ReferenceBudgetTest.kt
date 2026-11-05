package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.image.ReferenceBudget
import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import org.junit.Test
import kotlin.test.*

class ReferenceBudgetTest {
    @Test fun keepsPoseAndSceneInsteadOfSilentlyDroppingThem() {
        assertNull(ReferenceBudget.plan(3, 1, true, true, 1, true))
        val plan = assertNotNull(ReferenceBudget.plan(5, 1, true, true, 8, true))
        assertEquals(2, plan.garmentImages)
        assertFalse(plan.identity)
        val groups = TryOnAiService.groupGarments(8, plan.garmentImages)
        assertEquals((0 until 8).toList(), groups.flatten())
    }
    @Test fun imageSetBudgetIncludesAllBasesAndLeavesIdentityWhenPossible() {
        assertNull(ReferenceBudget.plan(5, 3, true, true, 1, false))
        val plan = assertNotNull(ReferenceBudget.plan(10, 3, true, true, 3, true))
        assertEquals(3, plan.garmentImages); assertTrue(plan.identity)
    }
}
