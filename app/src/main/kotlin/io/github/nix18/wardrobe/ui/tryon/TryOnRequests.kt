package io.github.nix18.wardrobe.ui.tryon

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 跨页面向试穿页发起请求：
 * 1. 滚到试穿记录（如“我的”页点“试穿”数字或“试穿记录”入口）；
 * 2. 从衣柜首页「摇一套」灵感拉杆机把摇出的整套单品一键预填进魔法试衣镜。
 */
@Singleton
class TryOnRequests @Inject constructor() {
    private val _showHistory = MutableStateFlow(false)
    val showHistory: StateFlow<Boolean> = _showHistory.asStateFlow()

    private val _prefillGarmentIds = MutableStateFlow<List<String>>(emptyList())
    val prefillGarmentIds: StateFlow<List<String>> = _prefillGarmentIds.asStateFlow()

    fun showHistory() {
        _showHistory.value = true
    }

    fun consume() {
        _showHistory.value = false
    }

    fun prefillGarments(ids: List<String>) {
        _prefillGarmentIds.value = ids.distinct()
    }

    fun consumePrefill() {
        _prefillGarmentIds.value = emptyList()
    }
}
