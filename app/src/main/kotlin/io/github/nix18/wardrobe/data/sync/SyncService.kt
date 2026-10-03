package io.github.nix18.wardrobe.data.sync

import io.github.nix18.wardrobe.core.model.SyncBackendType
import io.github.nix18.wardrobe.core.model.SyncConfig
import io.github.nix18.wardrobe.core.sync.RemoteStorageFactory
import io.github.nix18.wardrobe.core.sync.SyncEngine
import io.github.nix18.wardrobe.core.sync.SyncProgress
import io.github.nix18.wardrobe.core.sync.SyncReport
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SyncState {
    data object Idle : SyncState
    data class Running(val message: String) : SyncState
    data class Succeeded(val report: SyncReport) : SyncState
    data class Failed(val message: String) : SyncState
}

/**
 * 云同步入口。具体的远端（WebDAV/FTP/…）由 [RemoteStorageFactory] 根据配置创建，
 * 合并逻辑在 core:sync 的 [SyncEngine] 中，与 Android 无关、可单元测试。
 */
@Singleton
class SyncService @Inject constructor(
    private val settings: SettingsRepository,
    private val source: RoomSyncSource,
    private val http: OkHttpClient,
    private val vectorIndex: VectorIndexManager,
) {
    private val mutex = Mutex()
    private val _state = MutableStateFlow<SyncState>(SyncState.Idle)
    val state: StateFlow<SyncState> = _state.asStateFlow()

    suspend fun testConnection(config: SyncConfig): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            RemoteStorageFactory.create(config, http).use { it.testConnection() }
        }
    }

    suspend fun syncNow(): Result<SyncReport> = mutex.withLock {
        val config = settings.current().sync
        if (config.type == SyncBackendType.NONE) {
            return Result.failure(IllegalStateException("尚未配置云同步"))
        }
        _state.value = SyncState.Running("正在连接…")
        val result = withContext(Dispatchers.IO) {
            try {
                val report = RemoteStorageFactory.create(config, http).use { storage ->
                    SyncEngine(storage, source, settings.deviceId()).sync { progress ->
                        _state.value = SyncState.Running(progress.describe())
                    }
                }
                source.ensureThumbnails()
                vectorIndex.reconcile()
                Result.success(report)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
        val now = System.currentTimeMillis()
        result.onSuccess { report ->
            _state.value = SyncState.Succeeded(report)
            settings.setLastSync(now, "成功：共 ${report.totalRecords} 条记录，拉取 ${report.pulledRecords}，上传图片 ${report.uploadedBlobs}，下载图片 ${report.downloadedBlobs}")
        }.onFailure { e ->
            val message = e.message ?: e.javaClass.simpleName
            _state.value = SyncState.Failed(message)
            settings.setLastSync(now, "失败：$message")
        }
        result
    }

    private fun SyncProgress.describe(): String = when (this) {
        SyncProgress.Connecting -> "正在连接…"
        SyncProgress.Merging -> "正在合并数据…"
        is SyncProgress.TransferringBlobs -> "正在传输图片 $done/$total"
        SyncProgress.Uploading -> "正在上传…"
    }
}
