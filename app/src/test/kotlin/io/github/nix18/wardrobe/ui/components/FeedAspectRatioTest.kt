package io.github.nix18.wardrobe.ui.components

import io.github.nix18.wardrobe.data.db.aspectOf
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FeedAspectRatioTest {

    @Test
    fun aspectNeedsBothPositiveSides() {
        assertEquals(0.5f, aspectOf(400, 800))
        assertNull(aspectOf(null, 800))
        assertNull(aspectOf(400, null))
        assertNull(aspectOf(0, 800))
        assertNull(aspectOf(400, 0))
    }

    @Test
    fun feedCardsStayBetweenThreeFourAndFourThree() {
        // 尺寸未知时按 3:4 竖图占位
        assertEquals(0.75f, feedAspectRatio(null))
        assertEquals(1f, feedAspectRatio(1f))
        // 过长的竖图、过宽的横图都收在 3:4～4:3 之间，避免信息流里出现特别高或特别扁的卡片
        assertEquals(0.75f, feedAspectRatio(0.4f))
        assertEquals(4f / 3f, feedAspectRatio(2.5f))
    }
}
