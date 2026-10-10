package io.github.nix18.wardrobe.ui.tryon

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 其他页面要求试穿页滚到试穿记录（如“我的”页点“试穿”数字或“试穿记录”入口）：
 * 发出请求后切到试穿页，试穿页滚动完成后清掉请求。
 */
@Singleton
class TryOnRequests @Inject constructor() {
    private val _showHistory = MutableStateFlow(false)

    /** 是否有待处理的“滚到试穿记录”请求 */
    val showHistory: StateFlow<Boolean> = _showHistory.asStateFlow()

    fun showHistory() {
        _showHistory.value = true
    }

    fun consume() {
        _showHistory.value = false
    }
}
