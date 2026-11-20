package io.github.nix18.wardrobe.data.tasks

import io.github.nix18.wardrobe.R
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import android.net.Uri
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.image.StoredImage
import io.github.nix18.wardrobe.data.image.importErrorMessage
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.di.ApplicationScope
import io.github.nix18.wardrobe.work.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** 批量导入进度 */
data class ImportProgress(val done: Int, val total: Int)

/**
 * 批量导入：每张照片创建一件衣物，有 AI 服务且开启自动识别时排队后台识别。
 * 在应用级协程中运行，从任意页面（底栏中间的添加按钮）发起，离开页面也不会中断。
 */
@Singleton
class BatchImporter @Inject constructor(
    @ApplicationContext private val context: Context,
    @param:ApplicationScope private val scope: CoroutineScope,
    private val garments: GarmentRepository,
    private val imageStore: ImageStore,
    private val providers: AiProviderRepository,
    private val scheduler: WorkScheduler,
    private val settings: SettingsRepository,
) {
    private val _progress = MutableStateFlow<ImportProgress?>(null)
    val progress: StateFlow<ImportProgress?> = _progress.asStateFlow()

    private val _result = MutableStateFlow<String?>(null)

    /** 最近一次导入的结果说明，界面显示后调用 [consumeResult] 清除 */
    val result: StateFlow<String?> = _result.asStateFlow()

    /** 开始导入；已有导入进行中时忽略并返回 false */
    fun import(uris: List<Uri>): Boolean {
        if (uris.isEmpty() || _progress.value != null) return false
        _progress.value = ImportProgress(0, uris.size)
        scope.launch {
            val stored = mutableListOf<StoredImage>()
            val failures = mutableListOf<String>()
            try {
                uris.forEachIndexed { index, uri ->
                    _progress.value = ImportProgress(index, uris.size)
                    runCatching { imageStore.import(uri) }.onSuccess { stored += it }.onFailure { failures += it.importErrorMessage() }
                }
                val aiConfigured = providers.getAll().any { !it.apiFormat.generatesImages }
                val autoAnalyze = aiConfigured && settings.current().autoAnalyze
                garments.createFromImages(stored, pendingAnalysis = autoAnalyze)
                if (autoAnalyze) scheduler.enqueuePendingAnalysis()
                _result.value = buildString {
                    append(context.getString(R.string.import_result_count, stored.size))
                    if (failures.isNotEmpty()) append(context.getString(R.string.import_result_errors, failures.size, failures.distinct().joinToString("; ")))
                    if (autoAnalyze) append(context.getString(R.string.import_recognition_started))
                }
            } finally {
                _progress.value = null
            }
        }
        return true
    }

    fun consumeResult() {
        _result.value = null
    }
}
