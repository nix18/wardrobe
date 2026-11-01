package io.github.nix18.wardrobe.data.tasks

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import dagger.hilt.android.AndroidEntryPoint
import io.github.nix18.wardrobe.MainActivity
import io.github.nix18.wardrobe.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 生图期间的前台服务。生成一张图要一到几分钟，切到后台后系统（尤其是国产系统的省电策略）会限制应用联网、冻结进程，
 * 请求中途断开。有生图任务排队或运行时以前台服务运行（通知栏显示进度），并持有唤醒锁，息屏也不中断；队列清空后自动停止。
 * 由 [GenerationKeeper] 在队列从空变为非空时启动。
 */
@AndroidEntryPoint
class GenerationService : Service() {

    @Inject
    lateinit var runner: ImageTaskRunner

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var watching: Job? = null
    private var lastStartId = 0
    private var runningTask: String? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        lastStartId = startId
        // startForegroundService 之后必须尽快进入前台，否则系统会结束应用
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification(runner.waiting.value.size), FOREGROUND_TYPE)
        } catch (e: Exception) {
            // 例如系统不允许此时启动前台服务：生成照常进行，只是没有保活
            Log.w(TAG, "无法进入前台", e)
            stopSelf(startId)
            return START_NOT_STICKY
        }
        if (watching == null) watching = scope.launch { watch() }
        return START_NOT_STICKY
    }

    private suspend fun watch() {
        combine(runner.current, runner.waiting) { current, waiting -> current to waiting.size }.collect { (current, waiting) ->
            if (current == null && waiting == 0) {
                // 队列清空：期间又提交了任务（有更新的启动请求）时不停止
                stopSelfResult(lastStartId)
                return@collect
            }
            if (current != runningTask) {
                runningTask = current
                // 每开始一个任务续一次唤醒锁：单个任务不会超过超时时间，排队再长也不会一直持有
                holdWakeLock()
            }
            NotificationManagerCompat.from(this).takeIf { it.areNotificationsEnabled() }
                ?.notify(NOTIFICATION_ID, notification(waiting))
        }
    }

    private fun holdWakeLock() {
        val lock = wakeLock ?: (getSystemService(POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Wardrobe:generation")
            .apply { setReferenceCounted(false) }
            .also { wakeLock = it }
        lock.acquire(WAKE_LOCK_TIMEOUT_MS)
    }

    private fun notification(waiting: Int) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_sparkle)
        .setContentTitle(getString(R.string.generation_notification_title))
        .setContentText(
            if (waiting > 0) getString(R.string.generation_notification_queue, waiting) else getString(R.string.generation_notification_text),
        )
        .setProgress(0, 0, true)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setSilent(true)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .setContentIntent(
            PendingIntent.getActivity(
                this, 0,
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            ),
        )
        .build()

    /** Android 15 起数据同步类前台服务每天最多运行 6 小时，到时系统会要求停止 */
    override fun onTimeout(startId: Int, fgsType: Int) {
        Log.w(TAG, "前台服务运行时间已到上限，停止保活")
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        wakeLock?.takeIf { it.isHeld }?.release()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    companion object {
        private const val TAG = "GenerationService"
        private const val CHANNEL_ID = "generation"
        private const val NOTIFICATION_ID = 1001

        /** 单个生图任务（含多个视角与脸部处理）的耗时上限 */
        private const val WAKE_LOCK_TIMEOUT_MS = 30 * 60 * 1000L

        private val FOREGROUND_TYPE = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0

        /** 通知渠道（生成进度，低重要性：不响铃、不弹出） */
        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.generation_channel), NotificationManager.IMPORTANCE_LOW)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
