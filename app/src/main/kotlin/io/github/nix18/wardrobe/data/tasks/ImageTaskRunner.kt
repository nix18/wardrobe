package io.github.nix18.wardrobe.data.tasks

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 生图任务（试穿、模特形象）的排队执行器：同一时间只运行一个任务，其余按提交顺序等待。
 * 生图按次计费、耗时较长，一个接一个地跑既能看清排队位置，也避免同时向服务商发出大量请求
 * （单个任务内部的多个视角仍按服务的并发设置并行）。
 */
@Singleton
class ImageTaskRunner @Inject constructor() {

    // kotlinx 的 Mutex 是公平锁：按申请顺序获得
    private val mutex = Mutex()
    private val _waiting = MutableStateFlow<List<String>>(emptyList())
    private val _current = MutableStateFlow<String?>(null)

    /** 正在排队的任务 id（按顺序） */
    val waiting: StateFlow<List<String>> = _waiting.asStateFlow()

    /** 正在运行的任务 id */
    val current: StateFlow<String?> = _current.asStateFlow()

    /** 排在第几位（1 表示下一个运行）；不在队列中返回 null */
    fun position(taskId: String): Int? = _waiting.value.indexOf(taskId).takeIf { it >= 0 }?.plus(1)

    /**
     * 排队执行 [block]；[onStart] 在轮到该任务、开始运行前调用。
     * 等待期间被取消时直接离开队列。
     */
    suspend fun <T> run(taskId: String, onStart: () -> Unit = {}, block: suspend () -> T): T {
        _waiting.update { it + taskId }
        try {
            return mutex.withLock {
                _waiting.update { it - taskId }
                _current.value = taskId
                try {
                    onStart()
                    block()
                } finally {
                    _current.update { if (it == taskId) null else it }
                }
            }
        } finally {
            _waiting.update { it - taskId }
        }
    }
}
