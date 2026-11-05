package io.github.nix18.wardrobe.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.sync.SyncService
import io.github.nix18.wardrobe.data.tasks.AnalysisTracker
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 后台识别：处理状态为 PENDING 的衣物（批量导入时使用），按识图服务的“最大并发数”同时识别多件。
 * 单件失败会按服务设置自动重试；仍失败时标记为 FAILED，可在衣橱页一键重试。
 * 遇到鉴权/配置类错误时停止整批，剩余衣物保持 PENDING，等用户修好配置后重新开始。
 */
@HiltWorker
class AnalyzeWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val garments: GarmentRepository,
    private val ai: AiService,
    private val tracker: AnalysisTracker,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!ai.isConfigured()) return Result.success()
        val parallelism = runCatching { ai.providerFor(AiTask.ANALYZE).effectiveConcurrency }.getOrDefault(1)
        val claimLock = Mutex()
        val processed = AtomicInteger()
        val stopError = AtomicReference<String?>(null)

        /** 取下一件待识别的衣物并标记为识别中；需要停止时返回 null */
        suspend fun claim(): String? = claimLock.withLock {
            if (stopError.get() != null) return@withLock null
            val id = garments.pendingAnalysisIds().firstOrNull() ?: return@withLock null
            // 清除之前残留的取消标记（例如取消时后台任务已被系统结束），之后的取消才对这次识别生效
            tracker.consumeCancelled(id)
            garments.setAiStatus(id, AnalysisStatus.RUNNING)
            id
        }

        coroutineScope {
            repeat(parallelism) {
                launch {
                    while (true) {
                        val id = claim() ?: break
                        // 每件衣物在独立的子任务中识别，用户可以在任务页单独取消
                        tracker.track(id) { analyze(id) }?.let { stopError.compareAndSet(null, it) }
                        // 用户取消的（包括还没开始就被取消的）不再排队
                        if (tracker.consumeCancelled(id)) garments.abandonAnalysis(id)
                        setProgress(workDataOf(KEY_PROCESSED to processed.incrementAndGet()))
                    }
                }
            }
        }
        val error = stopError.get()
        return Result.success(
            if (error != null) workDataOf(KEY_PROCESSED to processed.get(), KEY_ERROR to error) else workDataOf(KEY_PROCESSED to processed.get()),
        )
    }

    /** 识别一件衣物；遇到需要停止整批的错误时返回错误信息 */
    private suspend fun analyze(id: String): String? {
        try {
            val cover = garments.get(id)?.coverImage
            if (cover == null) {
                garments.setAiStatus(id, AnalysisStatus.NONE)
                return null
            }
            val analysis = ai.analyzeFile(cover.fileName)
            garments.applyAnalysis(id, analysis, overwrite = false, sourceImageId = cover.id)
        } catch (e: CancellationException) {
            // 用户取消的不再排队（由调用方处理）；整批被系统中止的重新排队。已取消的协程里要用 NonCancellable 才能写库
            if (!tracker.isCancelled(id)) withContext(NonCancellable) { garments.setAiStatus(id, AnalysisStatus.PENDING) }
            throw e
        } catch (e: AiException) {
            garments.setAiStatus(id, AnalysisStatus.FAILED, e.userMessage)
            if (e.kind in STOP_KINDS) return e.userMessage
        } catch (e: Exception) {
            garments.setAiStatus(id, AnalysisStatus.FAILED, e.message ?: e.javaClass.simpleName)
        }
        return null
    }

    companion object {
        const val KEY_PROCESSED = "processed"
        const val KEY_ERROR = "error"
        private val STOP_KINDS = setOf(
            AiException.Kind.AUTH,
            AiException.Kind.CONFIG,
            AiException.Kind.UNSUPPORTED,
            AiException.Kind.NOT_FOUND,
            AiException.Kind.RATE_LIMIT,
        )
    }
}

/** 重建向量索引（切换向量化方式后） */
@HiltWorker
class ReindexWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val vectorIndex: VectorIndexManager,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        vectorIndex.reconcile { done, total -> setProgressAsync(workDataOf(KEY_DONE to done, KEY_TOTAL to total)) }
        Result.success()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(workDataOf(KEY_ERROR to (e.message ?: e.javaClass.simpleName)))
    }

    companion object {
        const val KEY_DONE = "done"
        const val KEY_TOTAL = "total"
        const val KEY_ERROR = "error"
    }
}

/** 云同步（定时同步，以及数据改动、回到前台后的自动同步） */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sync: SyncService,
    private val settings: SettingsRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val s = settings.current()
        // 排队后用户关闭了自动同步或退出了账号
        if (!s.autoSync || !s.sync.isReady) return Result.success()
        repeat(MAX_ROUNDS) {
            if (sync.syncNow().isFailure) return if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
            // 同步期间又有新的改动，接着再同步一次
            if (!sync.hasUnsyncedChanges()) return Result.success()
        }
        return Result.success()
    }

    private companion object {
        const val MAX_ROUNDS = 3
        const val MAX_ATTEMPTS = 6
    }
}

@Singleton
class WorkScheduler @Inject constructor(
    private val workManager: WorkManager,
) {
    private val network = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    /** 排队识别所有 PENDING 衣物；正在运行时追加到其后 */
    fun enqueuePendingAnalysis() {
        workManager.enqueueUniqueWork(
            ANALYZE,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            OneTimeWorkRequestBuilder<AnalyzeWorker>().setConstraints(network).build(),
        )
    }

    /** 后台识别是否在运行或等待运行（例如等待网络） */
    fun observeAnalysisActive(): Flow<Boolean> =
        workManager.getWorkInfosForUniqueWorkFlow(ANALYZE).map { infos -> infos.any { !it.state.isFinished } }

    fun enqueueReindex() {
        workManager.enqueueUniqueWork(
            REINDEX,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<ReindexWorker>().build(),
        )
    }

    fun observeReindex(): Flow<WorkInfo?> =
        workManager.getWorkInfosForUniqueWorkFlow(REINDEX).map { it.lastOrNull() }

    /** 请求一次后台同步；已有排队中的请求时不重复排队 */
    fun requestSync(delaySeconds: Long) {
        workManager.enqueueUniqueWork(
            SYNC_SOON,
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(network)
                .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
                .build(),
        )
    }

    fun schedulePeriodicSync(enabled: Boolean) {
        if (!enabled) {
            workManager.cancelUniqueWork(PERIODIC_SYNC)
            return
        }
        workManager.enqueueUniquePeriodicWork(
            PERIODIC_SYNC,
            ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build())
                .build(),
        )
    }

    private companion object {
        const val ANALYZE = "analyze-pending"
        const val REINDEX = "vector-reindex"
        const val PERIODIC_SYNC = "periodic-sync"
        const val SYNC_SOON = "sync-soon"
    }
}
