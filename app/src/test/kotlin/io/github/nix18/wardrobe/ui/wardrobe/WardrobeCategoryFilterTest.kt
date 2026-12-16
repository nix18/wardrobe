package io.github.nix18.wardrobe.ui.wardrobe

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.DefaultTaxonomy
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.components.atelier.LookbookWardrobeView
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "zh-rCN-w390dp-h844dp-xhdpi", application = Application::class)
class WardrobeCategoryFilterTest {

    @get:Rule
    val compose = createComposeRule()

    private val snapshot = TaxonomySnapshot(DefaultTaxonomy.all(0L))

    @Test
    fun `directCategoryIds strips redundant parent lineage and ignores disabled background parts`() {
        val singleBag = GarmentSummary(
            id = "bag1",
            name = "山茶花菱格包",
            categoryIds = listOf("cat-bag", "cat-accessory"),
            locationId = null,
            thumbName = null,
            favorite = false,
            primaryColor = "黑色",
            aiStatus = AnalysisStatus.DONE,
            createdAt = 1L,
            updatedAt = 1L,
            parts = listOf(TryOnPart(GarmentType.ACCESSORY, name = "山茶花菱格包", id = "p1", categoryId = "cat-bag")),
        )
        assertEquals(listOf("cat-bag"), snapshot.directCategoryIds(singleBag))
        assertTrue(snapshot.matchesCategory(singleBag, "cat-bag"))
        assertTrue(snapshot.matchesCategory(singleBag, "cat-accessory"))
        assertFalse(snapshot.matchesCategory(singleBag, "cat-shoes"))

        val skirtWithDisabledBgShirt = GarmentSummary(
            id = "skirt1",
            name = "高腰百褶裙",
            categoryIds = listOf("cat-shirt", "cat-top", "cat-skirt"),
            locationId = null,
            thumbName = null,
            favorite = false,
            primaryColor = "灰色",
            aiStatus = AnalysisStatus.DONE,
            createdAt = 2L,
            updatedAt = 2L,
            parts = listOf(
                TryOnPart(GarmentType.TOP, name = "背景白衬衫", id = "bg", enabled = false, categoryId = "cat-shirt"),
                TryOnPart(GarmentType.SKIRT, name = "高腰百褶裙", id = "sk", enabled = true, categoryId = "cat-skirt"),
            ),
        )
        assertEquals(listOf("cat-skirt"), snapshot.directCategoryIds(skirtWithDisabledBgShirt))
        assertTrue(snapshot.matchesCategory(skirtWithDisabledBgShirt, "cat-skirt"))
        assertFalse(snapshot.matchesCategory(skirtWithDisabledBgShirt, "cat-shirt"))
        assertFalse(snapshot.matchesCategory(skirtWithDisabledBgShirt, "cat-top"))
    }

    @Test
    fun `lookbook groups multi-category garments under currently filtered category instead of first categoryId`() {
        val outfitSummary = GarmentSummary(
            id = "ootd1",
            name = "法式春日穿搭",
            categoryIds = listOf("cat-shirt", "cat-top", "cat-skirt"),
            locationId = null,
            thumbName = null,
            favorite = false,
            primaryColor = "白色",
            aiStatus = AnalysisStatus.DONE,
            createdAt = 10L,
            updatedAt = 10L,
            parts = listOf(
                TryOnPart(GarmentType.TOP, name = "白色飘带衬衫", id = "p_shirt", enabled = true, categoryId = "cat-shirt"),
                TryOnPart(GarmentType.SKIRT, name = "黑色百褶半身裙", id = "p_skirt", enabled = true, categoryId = "cat-skirt"),
            ),
        )

        compose.setContent {
            WardrobeTheme {
                LookbookWardrobeView(
                    garments = listOf(outfitSummary),
                    taxonomy = snapshot,
                    selectedCategoryId = "cat-skirt",
                    onOpenGarment = {},
                    onToggleFavorite = {},
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText("🌸 半身裙 · 1").assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithText("🌸 衬衫 · 1").fetchSemanticsNodes().size)
        compose.onNodeWithText("半身裙/衬衫").assertIsDisplayed()
    }

    @Test
    fun `lookbook parent category filter groups layered outfit under selected parent chapter and leads caption with parent`() {
        val layered = GarmentSummary(
            id = "ootd2",
            name = "风衣叠穿条纹衫",
            categoryIds = listOf("cat-outer", "cat-shirt", "cat-top"),
            locationId = null,
            thumbName = null,
            favorite = false,
            primaryColor = "卡其色",
            aiStatus = AnalysisStatus.DONE,
            createdAt = 11L,
            updatedAt = 11L,
            parts = listOf(
                TryOnPart(GarmentType.OUTERWEAR, name = "卡其色风衣", id = "p_coat", enabled = true, categoryId = "cat-outer"),
                TryOnPart(GarmentType.TOP, name = "蓝白条纹衬衫", id = "p_shirt", enabled = true, categoryId = "cat-shirt"),
            ),
        )

        compose.setContent {
            WardrobeTheme {
                LookbookWardrobeView(
                    garments = listOf(layered),
                    taxonomy = snapshot,
                    selectedCategoryId = "cat-top",
                    onOpenGarment = {},
                    onToggleFavorite = {},
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText("🌸 上衣 · 1").assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithText("🌸 外套 · 1").fetchSemanticsNodes().size)
        compose.onNodeWithText("上衣 · 衬衫/外套").assertIsDisplayed()
    }
}
