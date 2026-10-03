package io.github.nix18.wardrobe.data.sync

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.di.ApplicationScope
import io.github.nix18.wardrobe.work.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 无感自动同步（开启“自动同步”且同步方式已配置好时）：
 * - 本地数据或设置有改动（指纹与上次同步成功时不同）→ 稍等片刻后在后台同步，连续修改只同步一次；
 * - 应用回到前台且距上次同步较久 → 同步一次，获取其他设备的更改。
 * 同步本身写入的数据会计入同步后的指纹，不会再次触发。实际同步由 WorkManager 执行（需要联网，失败自动退避重试）。
 */
@Singleton
class AutoSyncTrigger @Inject constructor(
    private val fingerprint: LocalChangeFingerprint,
    private val settings: SettingsRepository,
    private val sync: SyncService,
    private val scheduler: WorkScheduler,
    @param:ApplicationScope private val scope: CoroutineScope,
) {
    private val enabled = settings.settings.map { it.autoSync && it.sync.isReady }.distinctUntilChanged()

    /** 需在主线程调用（注册应用前后台监听） */
    @OptIn(FlowPreview::class)
    fun start() {
        scope.launch {
            combine(
                enabled,
                fingerprint.changes,
                settings.syncedFingerprint,
                sync.state.map { it is SyncState.Running }.distinctUntilChanged(),
            ) { on, current, synced, running -> on && !running && current != synced }
                .distinctUntilChanged()
                .debounce(DEBOUNCE_MS)
                .collect { pending -> if (pending) scheduler.requestSync(UPLOAD_DELAY_SECONDS) }
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) = pullIfStale()
            },
        )
    }

    private fun pullIfStale() {
        scope.launch {
            val s = settings.current()
            val sinceLast = System.currentTimeMillis() - (s.lastSyncAt ?: 0)
            if (s.autoSync && s.sync.isReady && sinceLast > PULL_INTERVAL_MS) scheduler.requestSync(0)
        }
    }

    private companion object {
        const val DEBOUNCE_MS = 3_000L

        /** 改动后等待一会儿再上传，把连续的修改合并为一次同步 */
        const val UPLOAD_DELAY_SECONDS = 30L

        /** 回到前台时，距上次同步超过该时间才拉取 */
        const val PULL_INTERVAL_MS = 10 * 60 * 1000L
    }
}
