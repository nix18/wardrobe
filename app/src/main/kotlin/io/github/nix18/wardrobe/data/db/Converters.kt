package io.github.nix18.wardrobe.data.db

import androidx.room.TypeConverter
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.core.model.TryOnSpec
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.AppJson
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer

/** 复杂字段与 JSON 文本之间的转换；解析失败时回退为默认值，避免单条脏数据导致崩溃 */
class Converters {

    private val stringList = ListSerializer(String.serializer())
    private val stringMap = MapSerializer(String.serializer(), String.serializer())
    private val stringListMap = MapSerializer(String.serializer(), ListSerializer(String.serializer()))

    @TypeConverter
    fun fromStringList(value: List<String>): String = AppJson.encodeToString(stringList, value)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        runCatching { AppJson.decodeFromString(stringList, value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromStringMap(value: Map<String, String>): String = AppJson.encodeToString(stringMap, value)

    @TypeConverter
    fun toStringMap(value: String): Map<String, String> =
        runCatching { AppJson.decodeFromString(stringMap, value) }.getOrDefault(emptyMap())

    @TypeConverter
    fun fromGarmentParts(value: Map<String, List<GarmentType>>): String =
        AppJson.encodeToString(stringListMap, value.mapValues { (_, types) -> types.map { it.name } })

    /** 不认识的试穿类别（新版本加的）跳过 */
    @TypeConverter
    fun toGarmentParts(value: String): Map<String, List<GarmentType>> =
        runCatching { AppJson.decodeFromString(stringListMap, value) }.getOrDefault(emptyMap())
            .mapValues { (_, names) -> names.mapNotNull { name -> GarmentType.entries.firstOrNull { it.name == name } } }
            .filterValues { it.isNotEmpty() }

    @TypeConverter
    fun fromGarmentSelection(value: List<WornGarment>): String =
        AppJson.encodeToString(ListSerializer(WornGarment.serializer()), value)

    @TypeConverter
    fun toGarmentSelection(value: String): List<WornGarment> =
        runCatching { AppJson.decodeFromString(ListSerializer(WornGarment.serializer()), value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromTags(value: GarmentTags): String = AppJson.encodeToString(GarmentTags.serializer(), value)

    @TypeConverter
    fun toTags(value: String): GarmentTags =
        runCatching { AppJson.decodeFromString(GarmentTags.serializer(), value) }.getOrDefault(GarmentTags())

    @TypeConverter
    fun fromLook(value: ModelLook): String = AppJson.encodeToString(ModelLook.serializer(), value)

    /** 不认识的取值（新版本加的选项）按默认值处理 */
    @TypeConverter
    fun toLook(value: String): ModelLook =
        runCatching { AppJson.decodeFromString(ModelLook.serializer(), value) }.getOrDefault(ModelLook())

    @TypeConverter
    fun fromTryOn(value: TryOnSpec): String = AppJson.encodeToString(TryOnSpec.serializer(), value)

    @TypeConverter
    fun toTryOn(value: String): TryOnSpec =
        runCatching { AppJson.decodeFromString(TryOnSpec.serializer(), value) }.getOrDefault(TryOnSpec())
}
