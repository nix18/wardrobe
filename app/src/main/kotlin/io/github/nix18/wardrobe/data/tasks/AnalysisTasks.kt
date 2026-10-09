package io.github.nix18.wardrobe.data.tasks

import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.data.db.AnalysisTaskRow
import io.github.nix18.wardrobe.data.db.GarmentDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** 一件等待、正在或识别失败的衣物（识别成功的不在列表中） */
data class AnalysisTask(
    val garmentId: String,
    val name: String,
    val thumbName: String?,
    val status: AnalysisStatus,
    val error: String?,
    /** 排队位置（1 起）；只有排队中的有 */
    val position: Int?,
)

/**
 * 识图打标任务：排队与失败状态就是衣物上的 aiStatus（PENDING / RUNNING / FAILED），
 * 由 AnalyzeWorker 按排队顺序处理。这里提供列表与重试、取消、移除操作。
 */
@Singleton
class AnalysisTaskRepository @Inject constructor(
    private val dao: GarmentDao,
    private val tracker: AnalysisTracker,
) {
    val tasks: Flow<List<AnalysisTask>> =
        dao.observeAnalysisTasks(listOf(AnalysisStatus.PENDING, AnalysisStatus.RUNNING, AnalysisStatus.FAILED)).map { rows ->
            var position = 0
            rows.map { row -> row.toTask(if (row.aiStatus == AnalysisStatus.PENDING) ++position else null) }
        }

    /** 失败的重新排队（调用方随后启动后台识别） */
    suspend fun retry(garmentId: String): Boolean {
        tracker.consumeCancelled(garmentId)
        return dao.changeAiStatus(garmentId, AnalysisStatus.FAILED, AnalysisStatus.PENDING) > 0
    }

    suspend fun retryAllFailed(): Int = dao.idsWithStatus(AnalysisStatus.FAILED).count { retry(it) }

    /** 取消：排队中的直接移出队列；识别中的中断识别，衣物保持“未识别” */
    suspend fun cancel(garmentId: String) {
        if (dao.changeAiStatus(garmentId, AnalysisStatus.PENDING, AnalysisStatus.NONE) > 0) return
        tracker.cancel(garmentId)
        // 立即显示为“未识别”；后台任务已被系统结束时也能清除残留的识别中状态
        dao.changeAiStatus(garmentId, AnalysisStatus.RUNNING, AnalysisStatus.NONE)
    }

    /** 清空排队（正在识别的不受影响） */
    suspend fun cancelAllQueued() {
        dao.idsWithStatus(AnalysisStatus.PENDING).forEach { dao.changeAiStatus(it, AnalysisStatus.PENDING, AnalysisStatus.NONE) }
    }

    /** 不再重试：从列表中移除失败的任务（衣物保持“未识别”，之后仍可在编辑页手动识别） */
    suspend fun dismiss(garmentId: String) {
        dao.changeAiStatus(garmentId, AnalysisStatus.FAILED, AnalysisStatus.NONE)
    }

    suspend fun dismissAllFailed() {
        dao.idsWithStatus(AnalysisStatus.FAILED).forEach { dismiss(it) }
    }

    private fun AnalysisTaskRow.toTask(position: Int?) = AnalysisTask(
        garmentId = id,
        name = name.ifBlank {
            (tags[TagDimension.COLOR].firstOrNull().orEmpty() + tags[TagDimension.CATEGORY].firstOrNull().orEmpty()).ifBlank { "未命名衣物" }
        },
        thumbName = thumbName,
        status = aiStatus,
        error = aiError,
        position = position,
    )
}
