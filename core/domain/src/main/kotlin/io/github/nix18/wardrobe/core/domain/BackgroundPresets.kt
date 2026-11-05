package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.BackgroundTemplate

/** 固定构图的内置影棚；参考图在本机绘制，不产生额外 AI 调用。 */
object BackgroundPresets {
    val all = listOf(
        preset("ivory", "暖白影棚", "Warm ivory seamless photography studio, smooth matte floor, soft light from camera left, empty central standing area."),
        preset("stone", "柔灰墙面", "Light stone-grey plaster wall and matte concrete floor, soft neutral diffuse light, empty central standing area."),
        preset("arch", "奶油拱廊", "Minimal cream architectural arch on the left, warm beige plaster wall and floor, soft diffuse daylight, empty central standing area."),
        preset("window", "日光窗边", "Airy off-white studio with a tall window on the left, pale wood floor, diffused daylight, no hard window-grid shadows on the face, empty central standing area."),
    )
    fun get(id: String?): BackgroundTemplate? = all.firstOrNull { it.id == id }
    private fun preset(key: String, name: String, description: String) =
        BackgroundTemplate("background-$key", name, "builtin:$key", description, createdAt = 0, updatedAt = 0)
}
