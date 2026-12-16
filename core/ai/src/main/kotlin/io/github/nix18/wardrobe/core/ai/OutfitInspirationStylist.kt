package io.github.nix18.wardrobe.core.ai

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * 提供给 AI 穿搭灵感师的单件衣橱摘要（紧凑文本结构，省 Token 且保留色彩/季节/材质/槽位信息）。
 */
data class ClosetStylistItem(
    val id: String,
    val name: String,
    val slot: String,
    val categories: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val seasons: List<String> = emptyList(),
    val styles: List<String> = emptyList(),
    val materials: List<String> = emptyList(),
    val occasions: List<String> = emptyList(),
    val description: String = "",
    val favorite: Boolean = false,
)

/**
 * AI 穿搭灵感师推荐的一套完整穿搭组合。
 * 用户可在界面切换不同推荐套系，并自由勾选或取消组合中的任意单品后再送入 AI 试穿。
 */
data class AiOutfitProposal(
    val title: String,
    val vibe: String,
    val reason: String,
    val garmentIds: List<String>,
)

object OutfitInspirationStylist {

    private const val MAX_CATALOG_ITEMS = 60
    private const val MAX_OUTFITS = 3
    private const val MAX_ITEMS_PER_OUTFIT = 6
    private val CJK_RUN_REGEX = Regex("[\\p{IsHan}\\p{IsHiragana}\\p{IsKatakana}]{2,}")

    internal fun extractWishTokens(wish: String): List<String> {
        val lower = wish.lowercase()
        val wordTokens = lower.split(Regex("[\\s,，。、/·!！?？~～]+")).filter { it.length >= 2 }
        val cjkBigrams = CJK_RUN_REGEX.findAll(lower)
            .flatMap { m -> m.value.windowed(size = 2, step = 1).asSequence() }
            .toList()
        return (wordTokens + cjkBigrams).distinct()
    }

    fun selectCatalogForPrompt(
        allItems: List<ClosetStylistItem>,
        wish: String,
        pinnedIds: Set<String> = emptySet(),
    ): List<ClosetStylistItem> {
        if (allItems.size <= MAX_CATALOG_ITEMS) return allItems
        val wishTokens = extractWishTokens(wish)
        return allItems
            .sortedWith(
                compareByDescending<ClosetStylistItem> { it.id in pinnedIds }
                    .thenByDescending { item ->
                        if (wishTokens.isEmpty()) 0 else {
                            val hay = buildString {
                                append(item.name).append(' ')
                                append(item.categories.joinToString(" ")).append(' ')
                                append(item.colors.joinToString(" ")).append(' ')
                                append(item.seasons.joinToString(" ")).append(' ')
                                append(item.styles.joinToString(" ")).append(' ')
                                append(item.materials.joinToString(" ")).append(' ')
                                append(item.occasions.joinToString(" "))
                            }.lowercase()
                            wishTokens.count { hay.contains(it) }
                        }
                    }
                    .thenByDescending { it.favorite },
            )
            .take(MAX_CATALOG_ITEMS)
    }

    fun buildSystemPrompt(languageTag: String): String = """
You are a warm, tasteful personal wardrobe stylist for a fashion-loving woman.
Your job is to curate 2 to 3 wearable, flattering outfit combinations strictly from the user's actual closet catalog.

Rules:
1. ONLY use exact garment `id` values provided in the closet catalog. Never invent IDs or outside clothes.
2. Each outfit MUST contain 2 to 5 pieces that form a coherent look:
   - Either (TOP + BOTTOM) or (DRESS), optionally layered with OUTER (cardigan/blazer/coat), SHOES, HAT, or ACCESSORY/bag.
   - Order `garment_ids` from inner layer to outer layer (e.g. inner top -> shirt/cardigan -> coat, followed by bottoms, shoes, accessories) so virtual AI try-on layers them naturally.
   - Avoid putting two incompatible one-piece dresses in the same outfit.
3. If `pinned_ids` are provided, EVERY proposed outfit should include those pinned pieces as the centerpiece and style harmoniously around them.
4. Make the 2-3 outfits genuinely distinct in silhouette, color mood, or layering idea.
5. Write `title`, `vibe`, and `reason` in the language matching `$languageTag` (use warm, encouraging fashion-journal phrasing; if `zh` or `zh-CN`, use Simplified Chinese; if `zh-TW`/`zh-Hant`, use Traditional Chinese).
6. Output ONLY a valid JSON object matching this exact schema:
{
  "outfits": [
    {
      "title": "Short poetic outfit title (max 16 chars/words)",
      "vibe": "2-4 word color/style mood tag",
      "reason": "1-2 warm sentences explaining color harmony, proportions, and why this suits the occasion",
      "garment_ids": ["id1", "id2", "id3"]
    }
  ]
}
""".trimIndent()

    fun buildUserPrompt(
        catalog: List<ClosetStylistItem>,
        wish: String,
        pinnedIds: List<String>,
    ): String {
        val cleanWish = wish.trim().ifEmpty { "日常好看、配色舒服协调的穿搭灵感" }
        val lines = catalog.joinToString("\n") { item ->
            val attrs = buildList {
                add("slot=${item.slot}")
                if (item.categories.isNotEmpty()) add("cat=${item.categories.joinToString("/")}")
                if (item.colors.isNotEmpty()) add("color=${item.colors.joinToString("/")}")
                if (item.seasons.isNotEmpty()) add("season=${item.seasons.joinToString("/")}")
                if (item.styles.isNotEmpty()) add("style=${item.styles.joinToString("/")}")
                if (item.materials.isNotEmpty()) add("mat=${item.materials.joinToString("/")}")
                if (item.occasions.isNotEmpty()) add("occ=${item.occasions.joinToString("/")}")
                if (item.favorite) add("fav=yes")
                if (item.description.isNotBlank()) add("desc=${item.description.take(48)}")
            }.joinToString(", ")
            "- id=\"${item.id}\" | name=\"${item.name.ifBlank { "未命名单品" }}\" | $attrs"
        }
        val pinBlock = if (pinnedIds.isNotEmpty()) {
            "\nMust-include pinned garment IDs (pinned_ids): ${pinnedIds.joinToString(", ")}"
        } else {
            ""
        }
        return """
Styling wish / occasion: $cleanWish$pinBlock

Closet catalog (${catalog.size} items):
$lines

Return JSON with 2 to 3 outfit proposals now.
""".trimIndent()
    }

    fun parseProposals(root: JsonObject, validIds: Set<String>): List<AiOutfitProposal> {
        val arr = (root["outfits"] ?: root["proposals"] ?: root["recommendations"] ?: root["looks"]) as? JsonArray
            ?: return emptyList()

        val proposals = mutableListOf<AiOutfitProposal>()
        val seenSets = mutableSetOf<Set<String>>()

        for (elem in arr) {
            val obj = elem as? JsonObject ?: continue
            val rawIds = extractStringList(obj["garment_ids"] ?: obj["garmentIds"] ?: obj["ids"] ?: obj["items"])
            val filteredIds = rawIds
                .map { it.trim() }
                .filter { it in validIds }
                .distinct()
                .take(MAX_ITEMS_PER_OUTFIT)

            if (filteredIds.isEmpty()) continue
            val idSet = filteredIds.toSet()
            if (!seenSets.add(idSet)) continue

            val title = obj.str("title")
                ?: obj.str("name")
                ?: "灵感穿搭 ${proposals.size + 1}"
            val vibe = obj.str("vibe")
                ?: obj.str("mood")
                ?: obj.str("style")
                ?: ""
            val reason = obj.str("reason")
                ?: obj.str("comment")
                ?: obj.str("description")
                ?: ""

            proposals += AiOutfitProposal(
                title = title.trim(),
                vibe = vibe.trim(),
                reason = reason.trim(),
                garmentIds = filteredIds,
            )
            if (proposals.size >= MAX_OUTFITS) break
        }
        return proposals
    }

    private fun JsonObject.str(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }

    private fun extractStringList(element: JsonElement?): List<String> = when (element) {
        is JsonArray -> element.mapNotNull { item ->
            when (item) {
                is JsonPrimitive -> item.contentOrNull
                is JsonObject -> item.str("id") ?: item.str("garment_id")
                else -> null
            }
        }
        is JsonPrimitive -> element.contentOrNull
            ?.split(Regex("[,，\\s]+"))
            ?.filter { it.isNotBlank() }
            .orEmpty()
        else -> emptyList()
    }
}
