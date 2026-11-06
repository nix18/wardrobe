package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.ComparisonVerdict
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.Wearing
import io.github.nix18.wardrobe.core.model.BodySide
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.QueryInterpretation
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnPart
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

/**
 * 把模型输出的 JSON 宽松地映射为领域模型。
 * 模型的输出并不总是严格遵守约定：键名可能是中文、值可能是字符串而非数组、坐标可能是 0~1000 等，这里统一兜底。
 */
object AnalysisParser {

    fun parseAnalysis(obj: JsonObject, imageWidth: Int? = null, imageHeight: Int? = null): GarmentAnalysis {
        val tagsObj = obj.firstOf("tags", "标签", "attributes").asObjectOrNull()
        val tags = parseTags(tagsObj ?: obj)
        val description = obj.firstOf("description", "desc", "描述", "summary").asStringOrNull()
            ?: tagsObj?.firstOf("description", "描述").asStringOrNull()
            ?: ""

        val styles = obj.firstOf("styles", "风格列表").asStringList()
            .ifEmpty { if (tagsObj != null) obj.firstOf("style", "风格").asStringList() else emptyList() }

        // categories（数组）；兼容旧模板的单个 category（字符串或数组）
        val categories = obj.firstOf("categories", "类别列表").asStringList()
            .ifEmpty { obj.firstOf("category", "类别").let { el -> el.asStringOrNull()?.let(::listOf) ?: el.asStringList() } }
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals("null", true) }
            .distinct()

        return GarmentAnalysis(
            name = obj.firstOf("name", "名称", "title").asStringOrNull()?.trim().orEmpty(),
            categories = categories,
            styles = styles,
            garmentType = GarmentType.parse(obj.firstOf("garment_type", "garmentType", "type", "试穿版型").asStringOrNull()),
            tags = tags.copy(description = description.trim()).normalized(),
            bbox = parseBox(obj.firstOf("bbox", "box", "bounding_box", "位置"), imageWidth, imageHeight),
            parts = parseParts(obj.firstOf("parts", "items", "garments", "各件衣物"), imageWidth, imageHeight),
        )
    }

    /** 照片里的各件衣物：每项要有能识别的试穿类别；同一类允许多件叠穿；只删除完全相同的重复结果，不参与试穿的去掉 */
    private fun parseParts(element: kotlinx.serialization.json.JsonElement?, imageWidth: Int?, imageHeight: Int?): List<TryOnPart> =
        (element as? JsonArray).orEmpty().mapNotNull { item ->
            val obj = item.asObjectOrNull() ?: return@mapNotNull null
            val type = GarmentType.parse(obj.firstOf("garment_type", "garmentType", "type", "试穿类别").asStringOrNull())
                ?.takeIf { it.wearable } ?: return@mapNotNull null
            TryOnPart(
                type = type,
                bbox = parseBox(obj.firstOf("bbox", "box", "bounding_box", "位置"), imageWidth, imageHeight),
                name = obj.firstOf("name", "名称", "title").asStringOrNull()?.trim().orEmpty(),
                description = obj.firstOf("description", "details", "描述", "细节").asStringOrNull()?.trim().orEmpty(),
                tags = obj["tags"].asObjectOrNull()?.let(::parseTags) ?: GarmentTags(),
                wearing = obj["wearing"].asObjectOrNull()?.let { w -> Wearing(
                    side = BodySide.entries.firstOrNull { it.name.equals(w["side"].asStringOrNull(), true) } ?: BodySide.UNKNOWN,
                    quantity = w["quantity"].asDoubleOrNull()?.toInt()?.takeIf { it in 1..20 },
                    position = w["position"].asStringOrNull().orEmpty(),
                    coverage = w["coverage"].asStringOrNull().orEmpty(),
                ) } ?: Wearing(),
            )
        }.distinct().map { it.copy(id = Ids.newId()) }

    fun parseTags(source: JsonObject): GarmentTags {
        val values = mutableMapOf<String, List<String>>()
        source.forEach { (key, value) ->
            val dimension = TagDimension.fromKeyOrLabel(key) ?: return@forEach
            val list = value.asStringList()
            if (list.isNotEmpty()) values[dimension.key] = list
        }
        return GarmentTags(values).normalized()
    }

    fun parseVerdict(obj: JsonObject): ComparisonVerdict {
        val same = obj.firstOf("same", "is_same", "isSame", "match", "same_item", "一致", "是否同一件").asBooleanOrNull()
            ?: false
        var confidence = obj.firstOf("confidence", "score", "probability", "置信度").asDoubleOrNull() ?: 0.5
        if (confidence > 1.0) confidence /= 100.0
        return ComparisonVerdict(
            same = same,
            confidence = confidence.coerceIn(0.0, 1.0).toFloat(),
            reason = obj.firstOf("reason", "explanation", "理由", "原因", "依据").asStringOrNull()?.trim().orEmpty(),
            differences = obj.firstOf("differences", "diffs", "差异").asStringList(),
        )
    }

    fun parseQuery(obj: JsonObject): QueryInterpretation {
        val tagsObj = obj.firstOf("tags", "标签").asObjectOrNull()
        val tags = parseTags(tagsObj ?: obj)
        return QueryInterpretation(
            tags = tags,
            category = obj.firstOf("category", "类别").let { it.asStringOrNull() ?: it.asStringList().firstOrNull() }
                ?.takeIf { it.isNotBlank() && !it.equals("null", true) },
            styles = obj.firstOf("styles", "风格列表").asStringList(),
            keywords = obj.firstOf("keywords", "关键词").asStringList(),
        )
    }

    /**
     * 解析 [x_min, y_min, x_max, y_max]。兼容 0~1、0~1000（Qwen/Gemini 常见）与像素坐标；非法则返回 null。
     */
    internal fun parseBox(element: kotlinx.serialization.json.JsonElement?, imageWidth: Int?, imageHeight: Int?): NormalizedRect? {
        val numbers: List<Double> = when (element) {
            is JsonArray -> element.mapNotNull { it.asDoubleOrNull() }
            is JsonObject -> listOfNotNull(
                element.firstOf("x_min", "xmin", "left", "x1").asDoubleOrNull(),
                element.firstOf("y_min", "ymin", "top", "y1").asDoubleOrNull(),
                element.firstOf("x_max", "xmax", "right", "x2").asDoubleOrNull(),
                element.firstOf("y_max", "ymax", "bottom", "y2").asDoubleOrNull(),
            )
            else -> emptyList()
        }
        if (numbers.size != 4) return null
        val max = numbers.max()
        val scaled = when {
            max <= 1.0001 -> numbers
            imageWidth != null && imageHeight != null && max > 1000.5 ->
                listOf(numbers[0] / imageWidth, numbers[1] / imageHeight, numbers[2] / imageWidth, numbers[3] / imageHeight)
            max <= 1000.5 -> numbers.map { it / 1000.0 }
            else -> return null
        }
        val rect = NormalizedRect(
            scaled[0].toFloat().coerceIn(0f, 1f),
            scaled[1].toFloat().coerceIn(0f, 1f),
            scaled[2].toFloat().coerceIn(0f, 1f),
            scaled[3].toFloat().coerceIn(0f, 1f),
        )
        return rect.takeIf { it.isValid() }
    }
}
