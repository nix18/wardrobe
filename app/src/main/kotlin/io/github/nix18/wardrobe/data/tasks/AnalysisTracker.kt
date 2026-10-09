package io.github.nix18.wardrobe.data.tasks

import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 记录后台识图中正在识别的衣物，让用户可以单独取消某一件（不影响同批的其他衣物）。
 * 识别本身由 AnalyzeWorker 执行；取消的衣物状态改为“未识别”，不会再自动排队。
 */
@Singleton
class AnalysisTracker @Inject constructor() {

    private val running = ConcurrentHashMap<String, Job>()
    private val cancelled: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /**
     * 在独立的子任务中识别一件衣物，期间可被 [cancel] 单独取消；被取消时返回 null。
     * 只取消这一件时调用方继续运行，整个后台任务被取消时照常抛出 CancellationException。
     */
    suspend fun <T> track(garmentId: String, block: suspend () -> T): T? = coroutineScope {
        var result: T? = null
        val job = launch { result = block() }
        running[garmentId] = job
        // 在登记前就被取消（刚领取还没开始）
        if (garmentId in cancelled) job.cancel()
        job.join()
        running.remove(garmentId)
        result
    }

    /** 取消一件衣物的识别；正在识别的立即中断 */
    fun cancel(garmentId: String) {
        cancelled += garmentId
        running[garmentId]?.cancel()
    }

    fun isCancelled(garmentId: String): Boolean = garmentId in cancelled

    /** 是否被用户取消（读取后清除标记） */
    fun consumeCancelled(garmentId: String): Boolean = cancelled.remove(garmentId)
}
