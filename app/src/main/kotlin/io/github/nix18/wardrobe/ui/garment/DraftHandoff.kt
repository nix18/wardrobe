package io.github.nix18.wardrobe.ui.garment

import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 页面间传递较大的对象（例如“以图查重”得到的识别结果带到新建页），避免塞进导航参数。
 * 只在内存中保存，取出即删除。
 */
@Singleton
class DraftHandoff @Inject constructor() {
    private val analyses = ConcurrentHashMap<String, GarmentAnalysis>()

    fun put(analysis: GarmentAnalysis): String = UUID.randomUUID().toString().also { analyses[it] = analysis }

    fun take(key: String): GarmentAnalysis? = analyses.remove(key)
}
