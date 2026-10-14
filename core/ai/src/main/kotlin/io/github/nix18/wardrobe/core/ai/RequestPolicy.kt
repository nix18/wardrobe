package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.AiProviderConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

/**
 * 按服务限制并发：同一服务（按 id）的所有请求共用一个信号量，上限取 [AiProviderConfig.effectiveConcurrency]。
 * 修改上限后换用新的信号量，已经在进行的请求不受影响。
 * 默认使用进程内共享的 [Shared]，这样识图、试穿、向量化等不同任务调用同一服务时也会一起计数。
 */
class RequestLimiter {
    private class Slot(val permits: Int, val semaphore: Semaphore)

    private val slots = ConcurrentHashMap<String, Slot>()

    suspend fun <T> withPermit(config: AiProviderConfig, block: suspend () -> T): T {
        val permits = config.effectiveConcurrency
        val key = config.id.ifEmpty { "${config.baseUrl}|${config.model}" }
        val slot = slots.compute(key) { _, old -> if (old != null && old.permits == permits) old else Slot(permits, Semaphore(permits)) }!!
        return slot.semaphore.withPermit { block() }
    }

    companion object {
        val Shared = RequestLimiter()
    }
}

/**
 * 失败重试策略：
 * - 限流（429）、服务端错误（5xx）、网络错误会重试；
 * - 超时（本机或服务端）按 [AiProviderConfig.effectiveRetryOnTimeout]（图像服务默认不重试：服务端可能已经生成并计费）；
 * - 鉴权、参数错误等重试也不会成功，直接失败。
 */
object RetryPolicy {

    fun shouldRetry(e: AiException, config: AiProviderConfig): Boolean = when (e.kind) {
        AiException.Kind.RATE_LIMIT, AiException.Kind.SERVER, AiException.Kind.NETWORK -> true
        // 服务端超时时服务商可能仍在生成并计费，与本机超时一样按设置决定
        AiException.Kind.TIMEOUT, AiException.Kind.SERVER_TIMEOUT -> config.effectiveRetryOnTimeout
        else -> false
    }

    /**
     * 第 [attempt]（从 1 开始）次重试前的等待：1、2、4、8… 秒，加 ±20% 抖动避免多个请求同时重试，上限 30 秒；
     * 服务端给出 Retry-After 时以它为准（上限 60 秒）。
     */
    fun delayMs(attempt: Int, e: AiException, random: Random = Random.Default): Long {
        e.retryAfterMs?.let { return it.coerceIn(0, 60_000) }
        val base = (1000L shl (attempt - 1).coerceIn(0, 5)).coerceAtMost(30_000)
        return (base * random.nextDouble(0.8, 1.2)).toLong()
    }
}

/** 按服务的重试设置执行 [block]，可重试的错误按 [RetryPolicy] 等待后重来 */
internal suspend fun <T> AiProviderConfig.withRetries(logger: AiLogger, block: suspend () -> T): T {
    val maxRetries = effectiveMaxRetries
    var attempt = 0
    while (true) {
        try {
            return block()
        } catch (e: AiException) {
            if (attempt >= maxRetries || !RetryPolicy.shouldRetry(e, this)) {
                logger.log("失败：${e.userMessage}")
                throw e
            }
            attempt++
            val wait = RetryPolicy.delayMs(attempt, e)
            // 记下完整原因（含已等待的秒数）：只有最后一次失败会单独记录，之前每次失败的原因只在这里
            logger.log("第 $attempt/$maxRetries 次重试（${e.userMessage}），${wait}ms 后开始")
            delay(wait)
        }
    }
}
