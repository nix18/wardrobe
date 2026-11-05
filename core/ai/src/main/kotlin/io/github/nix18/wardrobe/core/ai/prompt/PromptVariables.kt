package io.github.nix18.wardrobe.core.ai.prompt

import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TagDimension

/** 提示词里可用的上下文：用户自定义的类别、风格（模型会被要求从中挑选） */
data class TaxonomyContext(
    val categories: List<String>,
    val styles: List<String>,
)

/** 提示词变量的生成与说明 */
object PromptVariables {

    const val CATEGORIES = "categories"
    const val STYLES = "styles"
    const val STYLE_GUIDE = "style_guide"
    const val DIMENSIONS = "dimensions"
    const val GARMENT_TYPES = "garment_types"
    const val JSON_EXAMPLE = "json_example"
    const val HINT = "hint"
    const val ITEM_A = "item_a"
    const val ITEM_B = "item_b"
    const val QUERY = "query"

    /** 每种任务可用的变量及说明（展示在模板编辑页） */
    val documentation: Map<AiTask, List<Pair<String, String>>> = mapOf(
        AiTask.ANALYZE to listOf(
            CATEGORIES to "用户的衣物类别列表（顿号分隔）",
            STYLES to "用户的风格列表",
            STYLE_GUIDE to "风格说明：用户的风格与常用风格词及其定义（多行）",
            DIMENSIONS to "标签维度及常用词（多行）",
            GARMENT_TYPES to "试穿类别可选值",
            JSON_EXAMPLE to "输出 JSON 示例",
            HINT to "用户补充说明（可能为空）",
        ),
        AiTask.COMPARE to listOf(
            ITEM_A to "待查重衣物的识别信息",
            ITEM_B to "衣橱中候选衣物的记录信息",
        ),
        AiTask.PARSE_QUERY to listOf(
            QUERY to "用户输入的搜索语句",
            CATEGORIES to "用户的衣物类别列表",
            STYLES to "用户的风格列表",
            DIMENSIONS to "标签维度及常用词",
        ),
    ) + ImagePrompts.documentation

    fun forAnalyze(context: TaxonomyContext, hint: String?): Map<String, String> = mapOf(
        CATEGORIES to context.categories.joinOrNone(),
        STYLES to context.styles.joinOrNone(),
        STYLE_GUIDE to StyleGuide.promptBlock(context.styles),
        DIMENSIONS to dimensionsBlock(),
        GARMENT_TYPES to garmentTypes(),
        JSON_EXAMPLE to JSON_EXAMPLE_TEXT,
        HINT to hint?.trim()?.takeIf { it.isNotEmpty() }?.let { "\n【用户补充说明 / User hint】$it\n" }.orEmpty(),
    )

    fun forCompare(itemA: String, itemB: String): Map<String, String> = mapOf(
        ITEM_A to itemA,
        ITEM_B to itemB,
    )

    fun forQuery(query: String, context: TaxonomyContext): Map<String, String> = mapOf(
        QUERY to query.trim(),
        CATEGORIES to context.categories.joinOrNone(),
        STYLES to context.styles.joinOrNone(),
        DIMENSIONS to dimensionsBlock(),
    )

    fun dimensionsBlock(): String = TagDimension.entries.joinToString("\n") { d ->
        val examples = if (d.examples.isEmpty()) "（自由填写）" else "：" + d.examples.joinToString(" / ")
        "   - ${d.key}（${d.label}）$examples"
    }

    fun garmentTypes(): String = GarmentType.entries
        .filter { it != GarmentType.AUTO }
        .joinToString("，") { "${it.name}（${it.label}）" }

    /** 把一件衣物的已知信息压缩成一行，作为比对提示词的上下文 */
    fun describe(name: String?, categories: List<String>, styles: List<String>, tags: GarmentTags): String {
        val parts = mutableListOf<String>()
        name?.takeIf { it.isNotBlank() }?.let { parts += "名称：$it" }
        if (categories.isNotEmpty()) parts += "类别：" + categories.joinToString("、")
        if (styles.isNotEmpty()) parts += "风格：" + styles.joinToString("、")
        TagDimension.entries.forEach { d ->
            val values = tags[d]
            if (values.isNotEmpty()) parts += "${d.label}：" + values.joinToString("、")
        }
        if (tags.description.isNotBlank()) parts += "描述：" + tags.description
        return if (parts.isEmpty()) "（无）" else parts.joinToString("；")
    }

    private fun List<String>.joinOrNone(): String = if (isEmpty()) "（无）" else joinToString("、")

    val JSON_EXAMPLE_TEXT: String = """
        {
          "name": "白色纯棉圆领短袖T恤",
          "categories": ["上衣"],
          "garment_type": "TOP",
          "tags": {
            "category": ["T恤"],
            "color": ["白色"],
            "pattern": ["纯色"],
            "material": ["棉"],
            "style": ["休闲", "简约"],
            "season": ["春", "夏"],
            "occasion": ["日常"],
            "fit": ["常规"],
            "length": ["常规"],
            "neckline": ["圆领"],
            "sleeve": ["短袖"],
            "thickness": ["轻薄"],
            "details": [],
            "brand": [],
            "keywords": ["基础款"]
          },
          "description": "纯白色短袖圆领T恤，胸前无图案，下摆平直，领口为罗纹包边。",
          "styles": ["休闲", "简约"],
          "bbox": [0.12, 0.08, 0.88, 0.95],
          "parts": [
            {"garment_type": "TOP", "name": "白色纯棉圆领短袖T恤", "description": "纯白短袖、无印花、罗纹圆领、平直下摆", "bbox": [0.12, 0.08, 0.88, 0.95]}
          ]
        }
    """.trimIndent()
}
