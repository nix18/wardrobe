package io.github.nix18.wardrobe.core.ai.prompt

import io.github.nix18.wardrobe.core.model.TagDimension

/**
 * 风格判断参考：常见风格的一句话定义与同义词。
 *
 * 风格是最主观、最容易被模型张冠李戴的维度（例如把不对称、解构的前卫设计判成“复古”）。
 * 识图时把定义写进提示词，让模型依据可见的设计特征判断；解析结果时用同义词把模型的说法对应到用户的风格。
 */
object StyleGuide {

    private class Entry(val definition: String, val synonyms: List<String> = emptyList())

    private val entries: Map<String, Entry> = linkedMapOf(
        "休闲" to Entry("日常随意、穿着舒适的基础款", listOf("日常", "休闲风")),
        "简约" to Entry("线条干净、装饰少、配色克制", listOf("极简", "简洁", "基础款", "minimal")),
        "通勤" to Entry("适合上班的得体利落款式，比商务更放松", listOf("职场", "office")),
        "商务" to Entry("正式职场着装：西装、衬衫、西裤等挺括正装", listOf("正装", "商务正装", "business")),
        "运动" to Entry("运动功能或运动品牌风格：速干面料、运动剪裁、运动品牌标志", listOf("运动风", "sporty", "athleisure")),
        "街头" to Entry("潮牌与街头文化：大 Logo、涂鸦或大面积印花、宽松卫衣", listOf("潮牌", "潮流", "streetwear")),
        "复古" to Entry(
            "明显借鉴过去年代的设计：60~90 年代的廓形、复古印花与配色、做旧水洗、老式剪裁或面料。" +
                "颜色深、款式少见或设计夸张都不等于复古",
            listOf("vintage", "怀旧", "年代感", "港风", "retro"),
        ),
        "前卫" to Entry(
            "先锋、实验性的设计：不对称、解构、夸张或不规则廓形、异质拼接、非常规材料或结构。重点是“新奇”，不是“怀旧”",
            listOf("先锋", "解构", "实验性", "设计感", "设计师款", "avant-garde", "avant garde"),
        ),
        "暗黑" to Entry("以黑色为主，带哥特、不规则剪裁或破坏感的阴郁风格", listOf("暗黑风", "哥特", "gothic", "dark")),
        "机能" to Entry("功能性面料与结构：扣具、织带、多口袋、防风防水，多为黑灰色", listOf("机能风", "techwear")),
        "工装" to Entry("工装元素：多口袋、耐磨面料、大地色、宽松版型", listOf("工装风", "workwear", "cargo")),
        "朋克" to Entry("铆钉、皮革、苏格兰格纹、破洞、别针等叛逆元素", listOf("punk", "摇滚")),
        "嘻哈" to Entry("超大廓形、球衣、大印花与配饰的 Hip-hop 风格", listOf("hiphop", "hip-hop")),
        "优雅" to Entry("精致有质感：垂坠面料、合体剪裁、低饱和配色", listOf("气质", "名媛", "elegant")),
        "甜美" to Entry("可爱柔和：粉嫩色、蝴蝶结、荷叶边、蕾丝、碎花", listOf("可爱", "少女", "sweet")),
        "学院" to Entry("校园与英伦学院元素：针织背心、百褶裙、格纹、POLO 领、制服感", listOf("学院风", "preppy", "英伦")),
        "中性" to Entry("不强调性别特征的剪裁与配色", listOf("无性别", "unisex")),
        "日系" to Entry("日式穿搭：宽松层次、自然色、棉麻、文艺感", listOf("日式", "森系")),
        "韩系" to Entry("韩式穿搭：干净柔和、修饰身形的简洁款", listOf("韩式", "韩风")),
        "法式" to Entry("法式慵懒浪漫：碎花、方领、条纹、随性的高级感", listOf("法式风", "french")),
        "户外" to Entry("户外活动功能：冲锋衣、抓绒、防水防风面料", listOf("outdoor", "山系")),
        "度假" to Entry("海边旅行：亮色或热带印花、轻薄飘逸、草编", listOf("度假风", "海边")),
    )

    /**
     * 写进提示词的风格说明：用户的风格与常用风格词，有定义的附上定义（用户自定义的风格只列名称）。
     */
    fun promptBlock(userStyles: List<String>): String {
        val names = (userStyles + TagDimension.STYLE.examples + entries.keys).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        return names.joinToString("\n") { name ->
            val definition = canonical(name)?.let { entries.getValue(it).definition }
            if (definition != null) "   - $name：$definition" else "   - $name"
        }
    }

    /**
     * 把模型给出的一个风格词对应到用户的风格（可能对应多个）：完全相同、互相包含、或属于同一个标准风格（含同义词）。
     */
    fun match(value: String, userStyles: List<String>): List<String> {
        val v = value.trim()
        if (v.isEmpty()) return emptyList()
        userStyles.firstOrNull { it.equals(v, ignoreCase = true) }?.let { return listOf(it) }
        val groups = groupsOf(v)
        return userStyles.filter { option ->
            option.isNotBlank() && (
                v.contains(option, ignoreCase = true) ||
                    option.contains(v, ignoreCase = true) ||
                    canonical(option)?.let { it in groups } == true
                )
        }
    }

    /** 风格词涉及的标准风格：等于或包含标准风格名、同义词（如“先锋设计”→ 前卫） */
    private fun groupsOf(term: String): Set<String> = entries.filter { (name, e) ->
        (listOf(name) + e.synonyms).any { term.contains(it, ignoreCase = true) }
    }.keys

    /** 风格词所属的标准风格（自身或同义词）；未知时返回 null */
    private fun canonical(term: String): String? {
        val t = term.trim()
        if (t.isEmpty()) return null
        entries.keys.firstOrNull { it.equals(t, ignoreCase = true) }?.let { return it }
        return entries.entries.firstOrNull { (_, e) -> e.synonyms.any { it.equals(t, ignoreCase = true) } }?.key
    }
}
