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
        TIMEOUT("请求超时，可在服务配置中调大超时时间"),
        EMPTY_RESPONSE("模型没有返回内容"),
        PARSE("无法解析模型输出"),
        UNSUPPORTED("当前模型不支持该能力"),
    }

    val retryable: Boolean
        get() = kind == Kind.RATE_LIMIT || kind == Kind.SERVER || kind == Kind.NETWORK || kind == Kind.TIMEOUT

    /** 面向用户的完整提示 */
    val userMessage: String
        get() = buildString {
            append(kind.hint)
            httpStatus?.let { append("（HTTP ").append(it).append('）') }
            val detail = message.orEmpty()
            if (detail.isNotBlank() && detail != kind.hint) append("：").append(detail.take(300))
        }

    companion object {
        fun fromHttp(status: Int, body: String, retryAfterHeader: String?): AiException {
            val kind = when (status) {
                401, 403 -> Kind.AUTH
                404 -> Kind.NOT_FOUND
                408 -> Kind.TIMEOUT
                429 -> Kind.RATE_LIMIT
                in 500..599 -> Kind.SERVER
                else -> Kind.BAD_REQUEST
            }
            val retryAfter = retryAfterHeader?.trim()?.toLongOrNull()?.let { it * 1000 }
            return AiException(kind, ErrorMessages.extract(body), status, body.take(4000), retryAfter)
        }
    }
}
