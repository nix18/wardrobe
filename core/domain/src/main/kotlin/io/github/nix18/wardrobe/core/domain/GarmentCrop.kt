package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.NormalizedRect

object GarmentCrop {
    const val MIN = 0.06f
    fun move(box: NormalizedRect, dx: Float, dy: Float): NormalizedRect {
        val x = (box.left + dx).coerceIn(0f, 1f - box.width)
        val y = (box.top + dy).coerceIn(0f, 1f - box.height)
        return NormalizedRect(x, y, x + box.width, y + box.height)
    }
    fun corner(box: NormalizedRect, corner: Int, x: Float, y: Float): NormalizedRect = NormalizedRect(
        if (corner == 0 || corner == 3) x.coerceIn(0f, box.right - minOf(MIN, box.width)) else box.left,
        if (corner == 0 || corner == 1) y.coerceIn(0f, box.bottom - minOf(MIN, box.height)) else box.top,
        if (corner == 1 || corner == 2) x.coerceIn(box.left + minOf(MIN, box.width), 1f) else box.right,
        if (corner == 2 || corner == 3) y.coerceIn(box.top + minOf(MIN, box.height), 1f) else box.bottom,
    )
}
