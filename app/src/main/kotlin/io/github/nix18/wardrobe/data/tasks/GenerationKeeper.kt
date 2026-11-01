package io.github.nix18.wardrobe.data.tasks

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.nix18.wardrobe.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** 生图队列从空变为非空时启动 [GenerationService]（此时用户刚点了生成，应用在前台，允许启动前台服务） */
@Singleton
class GenerationKeeper @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val runner: ImageTaskRunner,
    @param:ApplicationScope private val scope: CoroutineScope,
) {
    /** 是否有生图任务在排队或运行 */
    val busy: Flow<Boolean> = combine(runner.current, runner.waiting) { current, waiting -> current != null || waiting.isNotEmpty() }
        .distinctUntilChanged()

    fun start() {
        GenerationService.createChannel(context)
        scope.launch {
            busy.collect { if (it) launchService() }
        }
    }

    private fun launchService() {
        try {
            ContextCompat.startForegroundService(context, Intent(context, GenerationService::class.java))
        } catch (e: Exception) {
            // Android 12 起应用在后台时不能启动前台服务：生成照常进行，只是切到后台后可能被系统中断
            Log.w("GenerationKeeper", "无法启动生图前台服务", e)
        }
    }
}
