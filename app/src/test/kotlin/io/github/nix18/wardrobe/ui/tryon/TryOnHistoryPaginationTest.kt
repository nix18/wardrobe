package io.github.nix18.wardrobe.ui.tryon

import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.WornGarment
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class TryOnHistoryPaginationTest {

    @Test
    fun `filterHistory matches outfit title, note, worn garment name, model name and date`() {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(2026, Calendar.DECEMBER, 16, 15, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tsDec16 = cal.timeInMillis
        cal.set(2026, Calendar.OCTOBER, 5, 10, 0, 0)
        val tsOct05 = cal.timeInMillis

        val modelMe = BodyProfile(
            id = "m_me",
            name = "法式模特薇薇",
            heightCm = 165f,
            weightKg = 50f,
            bustCm = 84f,
            waistCm = 64f,
            hipCm = 88f,
            shoulderCm = 38f,
            inseamCm = 76f,
            createdAt = 1L,
            updatedAt = 1L,
        )
        val coat = WearableGarment(
            id = "g_coat",
            name = "山茶花粗花呢外套",
            thumbName = "coat.jpg",
            slot = TryOnSlot.OUTER,
        )
        val skirt = WearableGarment(
            id = "g_skirt#part:p1",
            name = "奶白色百褶长裙",
            thumbName = "skirt.jpg",
            slot = TryOnSlot.BOTTOM,
            garmentId = "g_skirt",
            partId = "p1",
        )

        val o1 = Outfit(
            id = "o1",
            name = "周末下午茶穿搭",
            bodyProfileId = "m_me",
            garmentSelection = listOf(
                WornGarment("g_coat"),
                WornGarment("g_skirt", partId = "p1"),
            ),
            note = "外套敞开穿",
            createdAt = tsDec16,
            updatedAt = tsDec16,
        )
        val o2 = Outfit(
            id = "o2",
            name = "极简白衬衫通勤",
            garmentSelection = listOf(
                WornGarment(
                    garmentId = "g_old",
                    snapshot = TryOnPart(type = GarmentType.TOP, name = "真丝飘带衬衫", id = "s1"),
                ),
            ),
            note = "塞进西装裤",
            createdAt = tsOct05,
            updatedAt = tsOct05,
        )

        val base = TryOnUiState(
            loading = false,
            models = listOf(modelMe),
            garments = listOf(coat, skirt),
            history = listOf(o1, o2),
        )

        assertEquals(listOf("o1", "o2"), base.filterHistory().map { it.id })
        assertEquals(listOf("o1"), base.copy(historyQuery = "山茶花").filterHistory().map { it.id })
        assertEquals(listOf("o1"), base.copy(historyQuery = "百褶长裙 薇薇").filterHistory().map { it.id })
        assertEquals(listOf("o2"), base.copy(historyQuery = "飘带衬衫").filterHistory().map { it.id })
        assertEquals(listOf("o2"), base.copy(historyQuery = "塞进西装裤").filterHistory().map { it.id })
        assertEquals(listOf("o1"), base.copy(historyQuery = "2026-12-16").filterHistory().map { it.id })
        assertEquals(emptyList<String>(), base.copy(historyQuery = "不存在的羽绒服").filterHistory().map { it.id })
    }

    @Test
    fun `history page size splits 14 outfits into 3 pages of 6, 6, 2`() {
        val outfits = (1..14).map { idx ->
            Outfit(id = "o$idx", name = "穿搭 $idx", createdAt = idx.toLong(), updatedAt = idx.toLong())
        }
        val state = TryOnUiState(loading = false, history = outfits)
        val filtered = state.filterHistory()
        val pageCount = (filtered.size + TryOnUiState.HISTORY_PAGE_SIZE - 1) / TryOnUiState.HISTORY_PAGE_SIZE
        assertEquals(3, pageCount)
        assertEquals(6, filtered.drop(0 * TryOnUiState.HISTORY_PAGE_SIZE).take(TryOnUiState.HISTORY_PAGE_SIZE).size)
        assertEquals(6, filtered.drop(1 * TryOnUiState.HISTORY_PAGE_SIZE).take(TryOnUiState.HISTORY_PAGE_SIZE).size)
        assertEquals(2, filtered.drop(2 * TryOnUiState.HISTORY_PAGE_SIZE).take(TryOnUiState.HISTORY_PAGE_SIZE).size)
    }
}
