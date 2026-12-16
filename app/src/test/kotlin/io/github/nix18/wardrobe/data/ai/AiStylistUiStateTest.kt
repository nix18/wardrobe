package io.github.nix18.wardrobe.data.ai

import io.github.nix18.wardrobe.core.ai.AiOutfitProposal
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentImage
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.TaxonomyItem
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnSpec
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiStylistUiStateTest {

    private val taxonomy = TaxonomySnapshot(
        listOf(
            TaxonomyItem(id = "cat_top", kind = TaxonomyKind.CATEGORY, name = "衬衫", garmentType = GarmentType.TOP, createdAt = 0, updatedAt = 0),
            TaxonomyItem(id = "cat_bottom", kind = TaxonomyKind.CATEGORY, name = "半裙", garmentType = GarmentType.SKIRT, createdAt = 0, updatedAt = 0),
            TaxonomyItem(id = "cat_other", kind = TaxonomyKind.CATEGORY, name = "收纳袋", garmentType = GarmentType.NONE, createdAt = 0, updatedAt = 0),
        ),
    )

    private fun testImage(id: String, garmentId: String, thumb: String) = GarmentImage(
        id = id,
        garmentId = garmentId,
        fileName = "images/$id.jpg",
        thumbName = thumb,
        width = 800,
        height = 1000,
        createdAt = 0,
        updatedAt = 0,
    )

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

    @Test
    fun toStylistDeckPiecesPreservesDistinctPartKeysAndFiltersDisabledItems() {
        val topBox = NormalizedRect(0.1f, 0.05f, 0.9f, 0.48f)
        val skirtBox = NormalizedRect(0.12f, 0.45f, 0.88f, 0.92f)
        val multiPiece = Garment(
            id = "look_photo_1",
            name = "春日整套穿搭",
            categoryIds = listOf("cat_top", "cat_bottom"),
            images = listOf(testImage("img1", "look_photo_1", "thumbs/look1.jpg")),
            tryOn = TryOnSpec(
                type = GarmentType.AUTO,
                detected = listOf(
                    TryOnPart(id = "p_shirt", type = GarmentType.TOP, name = "奶油白衬衫", bbox = topBox, enabled = true),
                    TryOnPart(id = "p_skirt", type = GarmentType.SKIRT, name = "A字百褶裙", bbox = skirtBox, enabled = true),
                    TryOnPart(id = "p_bag_disabled", type = GarmentType.ACCESSORY, name = "草编包", enabled = false),
                ),
            ),
            createdAt = 0,
            updatedAt = 0,
        )

        val disabledGarment = Garment(
            id = "disabled_coat",
            name = "不参与试穿的旧外套",
            categoryIds = listOf("cat_top"),
            images = listOf(testImage("img2", "disabled_coat", "thumbs/c.jpg")),
            tryOn = TryOnSpec(type = GarmentType.NONE),
            createdAt = 0,
            updatedAt = 0,
        )

        val nonWearable = Garment(
            id = "dust_bag",
            name = "防尘收纳袋",
            categoryIds = listOf("cat_other"),
            images = listOf(testImage("img3", "dust_bag", "thumbs/o.jpg")),
            createdAt = 0,
            updatedAt = 0,
        )

        val pieces = listOf(multiPiece, disabledGarment, nonWearable).flatMap { it.toStylistDeckPieces(taxonomy) }

        assertEquals(2, pieces.size)
        assertEquals("look_photo_1#part:p_shirt", pieces[0].key)
        assertEquals("p_shirt", pieces[0].worn.partId)
        assertEquals(TryOnSlot.TOP, pieces[0].slot)
        assertEquals(topBox, pieces[0].bbox)

        assertEquals("look_photo_1#part:p_skirt", pieces[1].key)
        assertEquals("p_skirt", pieces[1].worn.partId)
        assertEquals(TryOnSlot.BOTTOM, pieces[1].slot)
        assertEquals(skirtBox, pieces[1].bbox)
    }

    @Test
    fun fallbackSummaryPiecesRespectPartEnabledFlagAndExcludeNonWearable() {
        val summaryWithDisabledAllParts = GarmentSummary(
            id = "g_disabled_parts",
            name = "禁用单品汇总",
            categoryIds = listOf("cat_top"),
            locationId = null,
            thumbName = "thumbs/look1.jpg",
            favorite = false,
            primaryColor = null,
            aiStatus = AnalysisStatus.DONE,
            createdAt = 0,
            updatedAt = 0,
            parts = listOf(
                TryOnPart(id = "p1", type = GarmentType.TOP, name = "上衣", enabled = false),
            ),
        )
        assertTrue(summaryWithDisabledAllParts.toFallbackDeckPieces(taxonomy).isEmpty())
    }
}
