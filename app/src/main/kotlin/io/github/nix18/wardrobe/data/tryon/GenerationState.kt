package io.github.nix18.wardrobe.data.tryon

import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.model.TryOnView

/** 一个视角的生成状态 */
sealed interface StepState {
    data object Pending : StepState
    data object Running : StepState
    data object Done : StepState
    data class Failed(val message: String) : StepState

    val finished: Boolean get() = this is Done || this is Failed
}

/** 一次生成任务（模特形象或试穿）中各视角的进度 */
interface ViewsProgress {
    val views: Map<TryOnView, StepState>
    val error: String?

    val running: Boolean get() = error == null && views.values.any { !it.finished }
    val failedCount: Int get() = views.values.count { it is StepState.Failed }

    /** 结束后可以重试的视角：整体失败时为全部视角，否则为失败的视角 */
    val retryableViews: Set<TryOnView>
        get() = when {
            running -> emptySet()
            error != null -> views.keys
            else -> views.filterValues { it is StepState.Failed }.keys
        }
}

/** 面向用户的失败原因 */
internal fun Throwable.toUserMessage(): String = when (this) {
    is AiException -> userMessage
    is OutOfMemoryError -> "内存不足，请关闭其他应用后重试"
    else -> message ?: javaClass.simpleName
}
