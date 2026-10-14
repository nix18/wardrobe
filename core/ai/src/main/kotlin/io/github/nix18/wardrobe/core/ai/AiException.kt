package io.github.nix18.wardrobe.core.ai

/** AI 调用失败。[kind] 用于 UI 给出可操作的提示，[responseBody] 保留原始返回便于排查。 */
class AiException(
    val kind: Kind,
    message: String,
    val httpStatus: Int? = null,
    val responseBody: String? = null,
    val retryAfterMs: Long? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {

    enum class Kind(val hint: String) {
        CONFIG("配置不完整"),
        AUTH("鉴权失败，请检查 API Key 与鉴权方式"),
        RATE_LIMIT("请求过于频繁或额度不足"),
        BAD_REQUEST("请求被拒绝，请检查模型名、接口格式与额外参数"),
        NOT_FOUND("接口地址或模型不存在，请检查 Base URL 与模型名"),
        SERVER("服务端异常，请稍后重试"),
        NETWORK("网络连接失败"),
        TIMEOUT("请求超时：本机等待时间已到，可在服务配置中调大超时时间"),
        /** 服务商或中转网关自己的超时（408 / 504 / 524 等），与本机的超时设置无关 */
        SERVER_TIMEOUT("服务端超时：服务商或中转网关在出结果前结束了请求，调大本机超时无效"),
        EMPTY_RESPONSE("模型没有返回内容"),
        PARSE("无法解析模型输出"),
        UNSUPPORTED("当前模型不支持该能力"),
    }

    val retryable: Boolean
        get() = kind == Kind.RATE_LIMIT || kind == Kind.SERVER || kind == Kind.NETWORK || kind == Kind.TIMEOUT ||
            kind == Kind.SERVER_TIMEOUT

    /** 面向用户的完整提示 */
    val userMessage: String
        get() = buildString {
            append(kind.hint)
            httpStatus?.let { append("（HTTP ").append(it).append('）') }
            val detail = message.orEmpty()
            if (detail.isNotBlank() && detail != kind.hint) append("：").append(detail.take(300))
        }

    companion object {
        /** @param elapsedSeconds 从发出请求到收到这个响应用了多久，服务端超时时附在说明里，便于判断是哪一层的限制 */
        fun fromHttp(status: Int, body: String, retryAfterHeader: String?, elapsedSeconds: Long? = null): AiException {
            val detail = ErrorMessages.extract(body)
            val kind = when (status) {
                401, 403 -> Kind.AUTH
                404 -> Kind.NOT_FOUND
                // 499 是 nginx 与中转（CLIProxyAPI、new-api 等）的“请求在出结果前被取消”：上游或中间链路断开，与 504 一样调大本机超时无效
                408, 499, 504, 524 -> Kind.SERVER_TIMEOUT
                429 -> Kind.RATE_LIMIT
                // 中转服务常把上游超时包装成 500 / 502
                in 500..599 -> if (mentionsTimeout(detail)) Kind.SERVER_TIMEOUT else Kind.SERVER
                else -> Kind.BAD_REQUEST
            }
            val message = if (kind == Kind.SERVER_TIMEOUT && elapsedSeconds != null) {
                "第 $elapsedSeconds 秒时" + (if (status == 499) "服务端中断了请求" else "服务端返回超时") + (if (detail.isNotBlank()) "：$detail" else "")
            } else {
                detail
            }
            val retryAfter = retryAfterHeader?.trim()?.toLongOrNull()?.let { it * 1000 }
            return AiException(kind, message, status, body.take(4000), retryAfter)
        }

        private val TIMEOUT_WORDS = Regex("timed?[ _-]?out|deadline|超时", RegexOption.IGNORE_CASE)

        /** 错误说明是否表示超时（如 upstream timeout、DEADLINE_EXCEEDED、Gateway Time-out、请求超时） */
        fun mentionsTimeout(text: String): Boolean = TIMEOUT_WORDS.containsMatchIn(text)
    }
}
