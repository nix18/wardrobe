package io.github.nix18.wardrobe.core.ai.prompt

import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PromptTemplate

/**
 * 内置提示词模板。按“模型家族 × 任务”组织，用户在 App 中修改后会覆盖对应条目，可随时恢复默认。
 *
 * 设计取舍：
 * - 国产模型（DeepSeek / 通义 / 智谱 / 豆包 / Kimi）用中文提示词，中文指令遵循更稳定；
 *   其中 DeepSeek 与通义的 JSON 模式要求提示词里出现 “json” 字样，模板中已包含。
 * - GPT / Gemini 用英文指令 + 要求中文取值，英文指令在这些模型上更精确；
 * - Claude 用 XML 标签分段，这是其官方推荐的提示词组织方式；
 * - 开源/本地小模型（Ollama 上的 Qwen2.5-VL、LLaVA、MiniCPM-V 等）用短提示词，减少格式出错。
 */
object DefaultPrompts {

    fun get(family: ModelFamily, task: AiTask): PromptTemplate = when (task) {
        AiTask.ANALYZE -> analyze(family)
        AiTask.COMPARE -> compare(family)
        AiTask.PARSE_QUERY -> query(family)
        AiTask.TRY_ON, AiTask.MODEL_CREATE, AiTask.MODEL_CLEANUP -> ImagePrompts.template(family, task)
    }

    private fun style(family: ModelFamily): Style = when (family) {
        ModelFamily.GPT, ModelFamily.GEMINI -> Style.ENGLISH
        ModelFamily.CLAUDE -> Style.XML
        ModelFamily.OPEN_SOURCE -> Style.SIMPLE
        ModelFamily.DEEPSEEK, ModelFamily.QWEN, ModelFamily.GLM, ModelFamily.DOUBAO,
        ModelFamily.KIMI, ModelFamily.GENERIC -> Style.CHINESE
    }

    private enum class Style { CHINESE, ENGLISH, XML, SIMPLE }

    // ---------------------------------------------------------------- 识图打标

    private fun analyze(family: ModelFamily): PromptTemplate = when (style(family)) {
        Style.CHINESE -> PromptTemplate(ZH_ANALYZE_SYSTEM, ZH_ANALYZE_USER + familyTail(family))
        Style.ENGLISH -> PromptTemplate(EN_ANALYZE_SYSTEM, EN_ANALYZE_USER)
        Style.XML -> PromptTemplate(XML_ANALYZE_SYSTEM, XML_ANALYZE_USER)
        Style.SIMPLE -> PromptTemplate(SIMPLE_SYSTEM, SIMPLE_ANALYZE_USER)
    }

    /** 个别家族的补充说明 */
    private fun familyTail(family: ModelFamily): String = when (family) {
        ModelFamily.QWEN -> "\n注意：bbox 请使用 0~1 的相对坐标，不要输出像素坐标或 0~1000 坐标。"
        ModelFamily.DEEPSEEK -> "\n请确保输出是可以被直接解析的 json。"
        else -> ""
    }

    private const val ZH_ANALYZE_SYSTEM = """你是一名资深服装买手兼衣橱整理师，擅长从照片中准确识别衣物的品类、颜色、材质、版型和细节。
你的输出会被程序直接解析：只输出一个合法的 json 对象（JSON），不要输出解释、Markdown 代码块或任何多余文字。"""

    private const val ZH_ANALYZE_USER = """请识别图片中的衣物，并按要求输出 JSON：name、garment_type、tags、description、styles、bbox 描述主要的那件
（如有多件，取最显眼、占画面面积最大的一件）；照片展示的是几件衣物时，categories 和 parts 涵盖其中每一件（见第 8 条）。

【用户的衣物类别】{{categories}}
【用户的风格列表】{{styles}}
【试穿类别可选值】{{garment_types}}
【风格说明】
{{style_guide}}

字段要求：
1. name：10~20 字的简短名称，包含颜色、材质或显著特征与品类，例如“藏青色羊毛双排扣大衣”。
2. categories：从【用户的衣物类别】中选出所有适用的项并原样输出（数组）。一件衣物可以同时属于大类和细类，例如既是“上衣”又是“衬衫”，每件通常 1~2 项；
   照片展示的是几件衣物时，每一件的类别都要选上，例如“上衣”“裤装”“鞋履”；都不合适时输出 []。
3. garment_type：从【试穿类别可选值】中选一个英文值。
4. tags：多维标签对象，键为下列英文维度名，值为字符串数组；优先使用列出的常用词；看不出来的维度输出空数组 []；不要臆测品牌：
{{dimensions}}
   其中 style（风格）只根据图中可见的设计特征判断（剪裁廓形、结构、图案、细节、面料），对照【风格说明】填 1~3 个最贴切的词；
   不要只凭颜色深浅、照片滤镜或背景下结论；常用词都不贴切时，可以用其他准确的风格词。
5. description：一句话描述能区分相似单品的关键特征（颜色深浅、图案内容与位置、Logo、纽扣数量、特殊工艺等）。
6. styles：从【用户的风格列表】中挑出与 tags.style 一致（同一个词或同义）的项并原样输出，最多 3 项；
   只选明确符合的，没有就输出 []，不要为了凑数选不贴切的风格。
7. bbox：衣物在图中的位置 [x_min, y_min, x_max, y_max]，取 0~1 之间的小数（相对图片宽、高）。
8. parts：照片要展示的每一件衣物（包括上面分析的那件），每项包含 garment_type（同第 3 条）、name（同第 1 条的写法）、description（可见的结构细节、穿法和不对称位置）和 bbox（同第 7 条），同一类可以有多件，按由内到外的顺序逐件列出。
   整套穿搭、套装、几件衣服放在一起拍时，列出每一件能单独穿上的衣物（例如上衣、裤子、鞋）；
   照片只是展示一件衣物、其他衣服只是陪衬（例如商品图里模特身上搭配的衣服）时，只列这一件，categories 也只选这一件的。
{{hint}}
输出示例（仅示意格式，请根据图片填写真实内容）：
{{json_example}}"""

    private const val EN_ANALYZE_SYSTEM = """You are a senior fashion merchandiser and wardrobe organizer who identifies garments in photos precisely (category, colour, material, fit and details).
Your reply is parsed by a program: output exactly one valid JSON object, with no explanation, no Markdown code fence and no extra text."""

    private const val EN_ANALYZE_USER = """Identify the garments in the image and return JSON. name, garment_type, tags, description, styles and bbox describe the main garment
(the most prominent one if several are visible); when the photo presents several garments, categories and parts cover every one of them (see 8).

User categories: {{categories}}
User styles: {{styles}}
Try-on garment types: {{garment_types}}
Style guide (Chinese style terms and what they mean):
{{style_guide}}

Field requirements:
1. name: a short name in Simplified Chinese (10-20 characters) combining colour, material/feature and garment kind, e.g. "藏青色羊毛双排扣大衣".
2. categories: an array of every item from "User categories" that applies, copied exactly. A garment can belong to both a broad and a specific category (e.g. both "上衣" and "衬衫"), usually 1-2 items per garment; when the photo presents several garments, include the categories of every one (e.g. "上衣", "裤装", "鞋履"); [] if none fits.
3. garment_type: one English value from "Try-on garment types".
4. tags: an object whose keys are the dimension keys below and whose values are arrays of short Simplified Chinese terms. Prefer the listed vocabulary, use [] when a dimension cannot be determined, and never guess a brand:
{{dimensions}}
   For tags.style, judge only from visible design features (cut and silhouette, construction, print, details, fabric) using the style guide, and give 1-3 terms that fit best. Do not decide from how dark the colours are, a photo filter or the background. If no listed term fits, use another precise style term.
5. description: one Simplified Chinese sentence with the details that distinguish this item from similar ones (shade, print content and position, logo, number of buttons, special craftsmanship...).
6. styles: copy at most 3 items from "User styles" that agree with tags.style (same term or a synonym). Only include clear matches; output [] if none fits rather than picking a loosely related style.
7. bbox: the garment's bounding box [x_min, y_min, x_max, y_max] as decimals between 0 and 1, relative to image width and height.
8. parts: every garment the photo presents (including the one analyzed above), each with garment_type (as in 3), name (as in 1) description (visible construction, layering and asymmetric details), and bbox (as in 7); multiple items of the same garment type are allowed; list layers separately from inside to outside.
   For a full outfit, a set, or several garments photographed together, list each garment that can be worn on its own (e.g. the top, trousers and shoes).
   When the photo shows off one garment and the other clothes are only styling (e.g. what the model wears in a product shot), list only that garment and choose only its categories.
{{hint}}
Format example (fill in real values from the image):
{{json_example}}"""

    private const val XML_ANALYZE_SYSTEM = """You are a senior fashion merchandiser and wardrobe organizer who identifies garments in photos with precision.
Respond with exactly one JSON object and nothing else: no preamble, no Markdown fences."""

    private const val XML_ANALYZE_USER = """<task>
Identify the garments in the image and describe them as one JSON object. name, garment_type, tags, description, styles and bbox describe the main garment (the most prominent one if several are visible); when the photo presents several garments, categories and parts cover every one of them.
</task>

<user_categories>{{categories}}</user_categories>
<user_styles>{{styles}}</user_styles>
<garment_types>{{garment_types}}</garment_types>

<style_guide>
{{style_guide}}
</style_guide>

<tag_dimensions>
{{dimensions}}
</tag_dimensions>

<rules>
- Write every text value in Simplified Chinese; garment_type stays in English.
- name: 10-20 characters, colour + material/feature + kind, e.g. "藏青色羊毛双排扣大衣".
- categories: an array of every entry from user_categories that applies, copied exactly; a garment can be in both a broad and a specific category (e.g. "上衣" and "衬衫"), usually 1-2 per garment; when the photo presents several garments, include the categories of every one (e.g. "上衣", "裤装", "鞋履"); [] if none fits.
- tags: an object keyed by the dimension keys above; each value is an array of short terms that prefers the listed vocabulary; [] when unknown; never guess a brand.
- tags.style: judge only from visible design features (cut and silhouette, construction, print, details, fabric) against style_guide; 1-3 best-fitting terms. Never decide from dark colours, a photo filter or the background. If no listed term fits, use another precise style term.
- description: one sentence with the details that distinguish this item from similar ones.
- styles: at most 3 entries copied from user_styles that agree with tags.style (same term or a synonym). Only clear matches; [] if none fits rather than a loosely related style.
- bbox: [x_min, y_min, x_max, y_max] as decimals in 0-1 relative to the image size.
- parts: every garment the photo presents (including the main one), each with garment_type, name, description and bbox as above; multiple items of the same garment type are allowed; list layers separately from inside to outside. For a full outfit, a set, or several garments photographed together, list each garment that can be worn on its own (e.g. the top, trousers and shoes); when the photo shows off one garment and the other clothes are only styling (e.g. what the model wears in a product shot), list only that garment and choose only its categories.
</rules>
{{hint}}
<example_output>
{{json_example}}
</example_output>"""

    private const val SIMPLE_SYSTEM = """你是衣物识别助手。只输出 JSON 对象，不要输出任何其他文字。"""

    private const val SIMPLE_ANALYZE_USER = """看图识别最主要的那件衣物，输出 json。
可选类别（categories 是数组，选出所有适用的，如既是“上衣”又是“衬衫”就都选；照片展示的是整套穿搭或几件衣物时，每一件的类别都选上）：{{categories}}
可选版型（garment_type 选一个）：{{garment_types}}
parts 列出照片要展示的每一件衣物（每项 garment_type、name、description、bbox，同一类可以有多件，按由内到外的顺序逐件列出）：整套穿搭、几件衣服一起拍时列出每一件；只展示一件、其他衣服只是陪衬时只列这一件
tags 的每个维度都是字符串数组，不确定就写 []：
{{dimensions}}
风格说明（tags.style 只看款式设计判断，不看颜色深浅和滤镜）：
{{style_guide}}
可选风格（styles 只能从这里选，必须和 tags.style 一致，最多 3 个，没有合适的就写 []）：{{styles}}
{{hint}}
格式示例：
{{json_example}}"""

    // ---------------------------------------------------------------- 查重比对

    private fun compare(family: ModelFamily): PromptTemplate = when (style(family)) {
        Style.CHINESE, Style.SIMPLE -> PromptTemplate(ZH_COMPARE_SYSTEM, ZH_COMPARE_USER)
        Style.ENGLISH -> PromptTemplate(EN_COMPARE_SYSTEM, EN_COMPARE_USER)
        Style.XML -> PromptTemplate(XML_COMPARE_SYSTEM, XML_COMPARE_USER)
    }

    private const val ZH_COMPARE_SYSTEM = """你是一名严谨的衣物鉴别专家，负责判断两张照片中的衣物是否为同一件（同一件实物，或同款同色的同一商品）。
只输出一个合法的 json 对象（JSON），不要输出其他文字。"""

    private const val ZH_COMPARE_USER = """请判断“图A”和“图B”中的主要衣物是否为同一件。图A 是用户新拍摄、待查重的照片；图B 是衣橱中已经记录的衣物。

请逐项比较：品类、颜色及深浅、图案或印花的内容与位置、材质纹理、领口/袖口/下摆、纽扣/拉链/口袋等细节、Logo、版型与长度。
判断原则：
- 拍摄角度、光线、背景、折叠或悬挂方式、是否穿在身上的不同，不代表不是同一件；
- 颜色、图案、关键细节存在明确差异时，判定为不是同一件；
- 信息不足时给出更可能的结论，并降低 confidence。

图A 的识别信息：{{item_a}}
图B 的记录信息：{{item_b}}

输出格式：
{"same": true 或 false, "confidence": 0~1 之间的小数, "reason": "一句话说明判断依据", "differences": ["发现的差异，没有则为空数组"]}"""

    private const val EN_COMPARE_SYSTEM = """You are a meticulous garment authentication expert. Decide whether two photos show the same garment (the same physical item, or at least the same product in the same colour).
Output exactly one valid JSON object and nothing else."""

    private const val EN_COMPARE_USER = """Decide whether the main garment in "Image A" and "Image B" is the same item. Image A is a new photo the user wants to check; Image B is an item already recorded in the wardrobe.

Compare carefully: garment kind, colour and shade, print/pattern content and position, material texture, collar/cuffs/hem, buttons/zips/pockets, logos, fit and length.
Rules:
- Different camera angle, lighting, background, folding/hanging, or being worn does NOT make them different.
- A clear difference in colour, pattern or key details means they are different.
- If information is insufficient, give the more likely answer with a lower confidence.

Known info for Image A: {{item_a}}
Recorded info for Image B: {{item_b}}

Output format (write reason and differences in Simplified Chinese):
{"same": true or false, "confidence": decimal between 0 and 1, "reason": "one sentence explaining the decision", "differences": ["differences found, or an empty array"]}"""

    private const val XML_COMPARE_SYSTEM = """You are a meticulous garment authentication expert. Respond with exactly one JSON object and nothing else."""

    private const val XML_COMPARE_USER = """<task>
Decide whether the main garment in Image A and Image B is the same item (the same physical piece, or the same product in the same colour).
Image A is a new photo to check; Image B is an item already in the wardrobe.
</task>

<checklist>garment kind, colour and shade, print/pattern content and position, material texture, collar/cuffs/hem, buttons/zips/pockets, logos, fit and length</checklist>

<rules>
- Camera angle, lighting, background, folding/hanging, or being worn do not make items different.
- A clear difference in colour, pattern or key details means different items.
- If unsure, give the more likely answer with lower confidence.
- Write reason and differences in Simplified Chinese.
</rules>

<image_a_info>{{item_a}}</image_a_info>
<image_b_info>{{item_b}}</image_b_info>

<output_format>
{"same": true or false, "confidence": 0-1 decimal, "reason": "one sentence", "differences": ["..."]}
</output_format>"""

    // ---------------------------------------------------------------- 搜索理解

    private fun query(family: ModelFamily): PromptTemplate = when (style(family)) {
        Style.CHINESE, Style.SIMPLE -> PromptTemplate(ZH_QUERY_SYSTEM, ZH_QUERY_USER)
        Style.ENGLISH, Style.XML -> PromptTemplate(EN_QUERY_SYSTEM, EN_QUERY_USER)
    }

    private const val ZH_QUERY_SYSTEM = """你是衣橱搜索助手，负责把用户的自然语言需求转换成结构化检索条件。只输出一个合法的 json 对象（JSON）。"""

    private const val ZH_QUERY_USER = """用户的搜索需求：「{{query}}」

【用户的衣物类别】{{categories}}
【用户的风格列表】{{styles}}
可用的标签维度与常用词：
{{dimensions}}

请把需求拆解为：
{"category": "类别列表中的一项，或 null", "styles": ["风格列表中的项"], "tags": {"维度英文key": ["取值"]}, "keywords": ["无法归入维度的其他关键词"]}
规则：
- tags 只包含需求中明确提到或强烈暗示的维度，键使用上面列出的英文维度名；
- 合理推断隐含条件，例如“夏天约会穿的”→ season:["夏"], occasion:["约会"]；“保暖的”→ thickness:["厚实"], season:["冬"]；
- 不要编造需求中没有的条件。"""

    private const val EN_QUERY_SYSTEM = """You are a wardrobe search assistant that converts a natural-language request into structured search filters. Output exactly one valid JSON object."""

    private const val EN_QUERY_USER = """User request: "{{query}}"

User categories: {{categories}}
User styles: {{styles}}
Tag dimensions and common vocabulary:
{{dimensions}}

Return:
{"category": "one item from the categories, or null", "styles": ["items from the styles"], "tags": {"dimension_key": ["values in Simplified Chinese"]}, "keywords": ["other keywords that fit no dimension"]}
Rules:
- Include only dimensions that the request states or strongly implies, keyed by the English dimension keys above.
- Infer implicit conditions sensibly, e.g. "for a summer date" -> season:["夏"], occasion:["约会"]; "warm" -> thickness:["厚实"], season:["冬"].
- Do not invent conditions that are not in the request."""
}
