package io.github.nix18.wardrobe

import android.app.Application
import android.os.StrictMode
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import io.github.nix18.wardrobe.data.AppInitializer
import javax.inject.Inject

@HiltAndroidApp
class WardrobeApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var initializer: AppInitializer

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        if (BuildConfig.DEBUG) enableStrictMode()
        super.onCreate()
        initializer.start()
    }

    /**
     * 调试包开启 StrictMode：主线程上的磁盘读写、网络访问和慢调用会在 logcat（标签 StrictMode）中输出调用栈，
     * 便于发现可能导致卡顿/ANR 的代码。磁盘与慢调用只记录日志；主线程联网与发布版一样直接抛异常。
     */
    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
                .detectCustomSlowCalls()
                .penaltyLog()
                // 自定义策略会覆盖系统默认值，保留“主线程联网直接抛异常”的默认行为
                .penaltyDeathOnNetwork()
                .build(),
        )
    }
}
