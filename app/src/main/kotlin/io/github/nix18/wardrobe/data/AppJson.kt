package io.github.nix18.wardrobe.data

import kotlinx.serialization.json.Json

/** 应用内统一的 JSON 配置（数据库字段、设置、同步载荷） */
val AppJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
    coerceInputValues = true
}
