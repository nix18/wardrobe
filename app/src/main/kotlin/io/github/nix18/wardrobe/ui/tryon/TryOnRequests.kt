package io.github.nix18.wardrobe.ui.tryon

import io.github.nix18.wardrobe.core.model.WornGarment
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 跨页面向试穿页发起请求：
 * 1. 滚到试穿记录（如“我的”页点“试穿”数字或“试穿记录”入口）；
 * 2. 从衣柜首页「AI 灵感搭配 / 随心翻牌」把挑中的单品组合（保留逐件 [WornGarment] 身份）预填进试衣镜。
 */
@Singleton
class TryOnRequests @Inject constructor() {
    private val _showHistory = MutableStateFlow(false)
    val showHistory: StateFlow<Boolean> = _showHistory.asStateFlow()

    private val _prefillGarments = MutableStateFlow<List<WornGarment>>(emptyList())
    val prefillGarments: StateFlow<List<WornGarment>> = _prefillGarments.asStateFlow()

    fun showHistory() {
        _showHistory.value = true
    }

    fun consume() {
        _showHistory.value = false
    }

    fun prefillGarments(items: List<WornGarment>) {
        _prefillGarments.value = items.distinctBy { it.key }
    }

    fun consumePrefill() {
        _prefillGarments.value = emptyList()
    }
}
