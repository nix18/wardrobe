package io.github.nix18.wardrobe.core.ai

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OutfitInspirationStylistTest {

    @Test
    fun `parses valid closet garment combinations and filters unknown ids`() {
        val raw = """
            {
              "outfits": [
                {
                  "title": "山茶暖杏 · 秋日看展叠穿",
                  "vibe": "温柔松弛",
                  "reason": "白衬衫打底提亮肤色，外搭驼色羊毛大衣与焦糖包呼应暖秋色调。",
                  "garment_ids": ["g_shirt", "g_coat", "g_jeans", "ghost_999", "g_bag"]
                },
                {
                  "title": "碎花茶歇 · 浪漫约会",
                  "vibe": "法式轻盈",
                  "reason": "酒红碎花吊带裙外披驼色大衣，冷暖平衡又有层次感。",
                  "garment_ids": ["g_dress", "g_coat"]
                }
              ]
            }
        """.trimIndent()

        val validIds = setOf("g_shirt", "g_coat", "g_jeans", "g_bag", "g_dress")
        val proposals = OutfitInspirationStylist.parseProposals(Json.parseToJsonElement(raw).jsonObject, validIds)

        assertEquals(2, proposals.size)
        assertEquals("山茶暖杏 · 秋日看展叠穿", proposals[0].title)
        assertEquals("温柔松弛", proposals[0].vibe)
        assertEquals(listOf("g_shirt", "g_coat", "g_jeans", "g_bag"), proposals[0].garmentIds)
        assertEquals(listOf("g_dress", "g_coat"), proposals[1].garmentIds)
    }

    @Test
    fun `deduplicates identical combinations and supports object item fallback`() {
        val raw = """
            {
              "proposals": [
                {
                  "name": "组合 A",
                  "mood": "日常",
                  "comment": "干净利落",
                  "items": [{"id": "g1"}, {"id": "g2"}, {"id": "g1"}]
                },
                {
                  "name": "重复组合",
                  "items": ["g2", "g1"]
                }
              ]
            }
        """.trimIndent()

        val proposals = OutfitInspirationStylist.parseProposals(
            Json.parseToJsonElement(raw).jsonObject,
            setOf("g1", "g2", "g3"),
        )
        assertEquals(1, proposals.size)
        assertEquals(listOf("g1", "g2"), proposals[0].garmentIds)
    }

    @Test
    fun `prioritizes pinned and wish-matching garments when closet exceeds prompt limit`() {
        val items = (1..75).map { idx ->
            ClosetStylistItem(
                id = "g$idx",
                name = if (idx == 72) "温柔羊毛大衣" else "普通单品 $idx",
                slot = "TOP",
                occasions = if (idx == 72) listOf("看展", "通勤") else emptyList(),
            )
        }
        val selected = OutfitInspirationStylist.selectCatalogForPrompt(
            allItems = items,
            wish = "看展穿的羊毛大衣",
            pinnedIds = setOf("g75"),
        )
        assertEquals(60, selected.size)
        assertTrue(selected.any { it.id == "g75" })
        assertTrue(selected.any { it.id == "g72" })
    }
}
