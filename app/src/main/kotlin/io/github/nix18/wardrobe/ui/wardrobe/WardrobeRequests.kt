package io.github.nix18.wardrobe.ui.wardrobe

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 其他页面要求衣柜页切换显示范围（如“我的”页点“衣物”“收藏”数字）：
 * 发出请求后切到衣柜页，[WardrobeViewModel] 应用请求并清掉类别、位置筛选。
 */
@Singleton
class WardrobeRequests @Inject constructor() {
    private val _favoritesOnly = MutableStateFlow<Boolean?>(null)

    /** 待应用的“只看收藏”请求；null 表示没有 */
    val favoritesOnly: StateFlow<Boolean?> = _favoritesOnly.asStateFlow()

    fun show(favoritesOnly: Boolean) {
        _favoritesOnly.value = favoritesOnly
    }

    fun consume() {
        _favoritesOnly.value = null
    }
}
