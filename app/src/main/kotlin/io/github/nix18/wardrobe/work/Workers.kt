package io.github.nix18.wardrobe.work

import android.content.Context
import androidx.hilt.work.HiltWorker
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
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.sync.SyncService
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 后台识别：依次处理状态为 PENDING 的衣物（批量导入时使用）。
 * 遇到鉴权/配置类错误时停止整批，剩余衣物保持 PENDING，等用户修好配置后重新开始。
 */
@HiltWorker
class AnalyzeWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val garments: GarmentRepository,
    private val ai: AiService,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!ai.isConfigured()) return Result.success()
        var processed = 0
        while (true) {
            val id = garments.pendingAnalysisIds().firstOrNull() ?: break
            garments.setAiStatus(id, AnalysisStatus.RUNNING)
            val cover = garments.get(id)?.coverImage
            if (cover == null) {
                garments.setAiStatus(id, AnalysisStatus.NONE)
                continue
            }
            try {
                val analysis = ai.analyzeFile(cover.fileName)
                garments.applyAnalysis(id, analysis, overwrite = false)
            } catch (e: CancellationException) {
                garments.setAiStatus(id, AnalysisStatus.PENDING)
                throw e
            } catch (e: AiException) {
                garments.setAiStatus(id, AnalysisStatus.FAILED, e.userMessage)
                if (e.kind in STOP_KINDS) return Result.success(workDataOf(KEY_ERROR to e.userMessage))
            } catch (e: Exception) {
                garments.setAiStatus(id, AnalysisStatus.FAILED, e.message ?: e.javaClass.simpleName)
            }
            processed++
            setProgress(workDataOf(KEY_PROCESSED to processed))
        }
        return Result.success(workDataOf(KEY_PROCESSED to processed))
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

/** 定时云同步 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sync: SyncService,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result =
        if (sync.syncNow().isSuccess) Result.success() else Result.retry()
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

    fun enqueueReindex() {
        workManager.enqueueUniqueWork(
            REINDEX,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<ReindexWorker>().build(),
        )
    }

    fun observeReindex(): Flow<WorkInfo?> =
        workManager.getWorkInfosForUniqueWorkFlow(REINDEX).map { it.lastOrNull() }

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
    }
}
