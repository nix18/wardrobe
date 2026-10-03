package io.github.nix18.wardrobe.ui.settings.ai

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.EndpointResolver
import io.github.nix18.wardrobe.core.ai.LenientJson
import io.github.nix18.wardrobe.core.ai.ProviderPreset
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.AuthStyle
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.ui.navigation.AiProviderEditRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import java.net.URI
import javax.inject.Inject

/** 表单状态：数字字段用字符串保存，便于输入过程中的中间状态 */
data class ProviderForm(
    val id: String = "",
    val name: String = "",
    val format: ApiFormat = ApiFormat.CHAT_COMPLETIONS,
    val baseUrl: String = "",
    val apiKey: String = "",
    val model: String = "",
    val family: ModelFamily? = null,
    val temperature: String = "",
    val maxTokens: String = "",
    val jsonMode: Boolean = true,
    val supportsVision: Boolean = true,
    val authStyle: AuthStyle = AuthStyle.AUTO,
    val extraHeaders: String = "",
    val extraBody: String = "",
    val timeoutSeconds: String = "120",
    val imageMaxSide: Int = 1024,
    val maxConcurrency: Int = AiProviderConfig.DEFAULT_CONCURRENCY,
    /** null 表示按服务类型取默认值 */
    val maxRetries: Int? = null,
    val retryOnTimeout: Boolean? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = 0,
) {
    fun toConfig() = AiProviderConfig(
        id = id,
        name = name.trim(),
        apiFormat = format,
        baseUrl = baseUrl.trim(),
        apiKey = apiKey.trim(),
        model = model.trim(),
        family = family,
        temperature = temperature.trim().toDoubleOrNull(),
        maxTokens = maxTokens.trim().toIntOrNull(),
        jsonMode = jsonMode,
        supportsVision = supportsVision,
        authStyle = authStyle,
        extraHeaders = parseHeaders(extraHeaders),
        extraBody = extraBody.trim(),
        timeoutSeconds = timeoutSeconds.trim().toIntOrNull()?.coerceIn(10, 600) ?: 120,
        imageMaxSide = imageMaxSide,
        maxConcurrency = maxConcurrency,
        maxRetries = maxRetries,
        retryOnTimeout = retryOnTimeout,
        sortOrder = sortOrder,
        createdAt = createdAt,
    )

    companion object {
        fun from(config: AiProviderConfig) = ProviderForm(
            id = config.id,
            name = config.name,
            format = config.apiFormat,
            baseUrl = config.baseUrl,
            apiKey = config.apiKey,
            model = config.model,
            family = config.family,
            temperature = config.temperature?.toString().orEmpty(),
            maxTokens = config.maxTokens?.toString().orEmpty(),
            jsonMode = config.jsonMode,
            supportsVision = config.supportsVision,
            authStyle = config.authStyle,
            extraHeaders = config.extraHeaders.entries.joinToString("\n") { "${it.key}: ${it.value}" },
            extraBody = config.extraBody,
            timeoutSeconds = config.timeoutSeconds.toString(),
            imageMaxSide = config.imageMaxSide,
            maxConcurrency = config.maxConcurrency,
            maxRetries = config.maxRetries,
            retryOnTimeout = config.retryOnTimeout,
            sortOrder = config.sortOrder,
            createdAt = config.createdAt,
        )

        /** “Key: Value” 每行一个 */
        fun parseHeaders(text: String): Map<String, String> = text.lines()
            .mapNotNull { line ->
                val i = line.indexOf(':')
                if (i <= 0) null else line.substring(0, i).trim() to line.substring(i + 1).trim()
            }
            .filter { it.first.isNotEmpty() }
            .toMap()
    }
}

sealed interface TestResult {
    data class Success(val reply: String, val latencyMs: Long, val model: String?) : TestResult
    /** 图像服务的测试结果：生成的图片 */
    class ImageSuccess(val image: ByteArray, val latencyMs: Long) : TestResult
    data class Failure(val message: String) : TestResult
}

data class AiProviderEditUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val form: ProviderForm = ProviderForm(),
    val presetNote: String? = null,
    val testing: Boolean = false,
    val testResult: TestResult? = null,
    val fetchingModels: Boolean = false,
    val models: List<String>? = null,
    val modelsError: String? = null,
    val saving: Boolean = false,
    val message: String? = null,
) {
    val detectedFamily: ModelFamily get() = ModelFamily.detect(form.model, form.baseUrl)
    val urlError: String? get() = if (form.baseUrl.isBlank()) null else EndpointResolver.validate(form.baseUrl)
    val endpointPreview: String?
        get() = if (form.baseUrl.isBlank() || urlError != null) null else EndpointResolver.endpoint(form.baseUrl, form.format, form.model)

    /** http 明文且不是局域网地址时提醒 */
    val insecureUrl: Boolean
        get() {
            val uri = runCatching { URI(form.baseUrl.trim().removeSuffix("#")) }.getOrNull() ?: return false
            if (uri.scheme != "http") return false
            val host = uri.host.orEmpty()
            return !(host == "localhost" || host.startsWith("127.") || host.startsWith("10.") ||
                host.startsWith("192.168.") || host.matches(Regex("^172\\.(1[6-9]|2\\d|3[01])\\..*")) || host.endsWith(".local"))
        }

    val extraBodyError: String?
        get() {
            val text = form.extraBody.trim()
            if (text.isEmpty()) return null
            return if (runCatching { LenientJson.parseToJsonElement(text) as? JsonObject }.getOrNull() == null) "不是合法的 JSON 对象" else null
        }

    val canSave: Boolean
        get() = form.baseUrl.isNotBlank() && urlError == null && form.model.isNotBlank() && extraBodyError == null
}

sealed interface ProviderEditEvent {
    data object Saved : ProviderEditEvent
}

@HiltViewModel
class AiProviderEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AiProviderRepository,
    private val ai: AiService,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<AiProviderEditRoute>()
    private val _state = MutableStateFlow(AiProviderEditUiState(isNew = route.id == null))
    val state: StateFlow<AiProviderEditUiState> = _state.asStateFlow()
    private val _events = Channel<ProviderEditEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val existing = route.id?.let { repository.get(it) }
            _state.update { it.copy(loading = false, form = existing?.let(ProviderForm::from) ?: ProviderForm()) }
        }
    }

    fun update(transform: (ProviderForm) -> ProviderForm) =
        _state.update { it.copy(form = transform(it.form), testResult = null) }

    /** 切换“对话 / 图像生成”：格式改为该类的第一个，并清空模型列表 */
    fun setImageKind(image: Boolean) {
        if (_state.value.form.format.generatesImages == image) return
        val format = if (image) ApiFormat.imageFormats.first() else ApiFormat.chatFormats.first()
        _state.update { it.copy(form = it.form.copy(format = format), models = null, testResult = null, presetNote = null) }
    }

    fun applyPreset(preset: ProviderPreset) = _state.update {
        it.copy(
            form = it.form.copy(
                name = if (it.form.name.isBlank() || it.isNew) preset.name else it.form.name,
                // “自定义”只清空地址，保留当前选择的服务类型与格式
                format = if (preset.id == "custom") it.form.format else preset.format,
                baseUrl = preset.baseUrl,
                model = preset.defaultModel.ifBlank { it.form.model },
                supportsVision = preset.supportsVision,
                jsonMode = preset.jsonMode,
                authStyle = preset.authStyle,
            ),
            presetNote = preset.note.ifBlank { null },
            models = preset.exampleModels.takeIf { list -> list.isNotEmpty() },
            testResult = null,
        )
    }

    fun test() {
        val config = _state.value.form.toConfig()
        viewModelScope.launch {
            _state.update { it.copy(testing = true, testResult = null) }
            val result = try {
                if (config.apiFormat.generatesImages) {
                    val r = ai.testImageProvider(config)
                    TestResult.ImageSuccess(r.image.bytes, r.latencyMs)
                } else {
                    val r = ai.testConnection(config)
                    TestResult.Success(r.reply, r.latencyMs, r.model)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AiException) {
                TestResult.Failure(e.userMessage)
            } catch (e: Exception) {
                TestResult.Failure(e.message ?: e.javaClass.simpleName)
            }
            _state.update { it.copy(testing = false, testResult = result) }
        }
    }

    fun fetchModels() {
        val config = _state.value.form.toConfig()
        viewModelScope.launch {
            _state.update { it.copy(fetchingModels = true, modelsError = null) }
            try {
                val models = ai.listModels(config)
                _state.update { it.copy(fetchingModels = false, models = models, modelsError = if (models.isEmpty()) "没有返回模型" else null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = (e as? AiException)?.userMessage ?: e.message ?: "获取失败"
                _state.update { it.copy(fetchingModels = false, modelsError = message) }
            }
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null, modelsError = null) }

    fun save() {
        val current = _state.value
        if (!current.canSave || current.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            runCatching { repository.save(current.form.toConfig()) }
                .onSuccess { _events.send(ProviderEditEvent.Saved) }
                .onFailure { e -> _state.update { it.copy(saving = false, message = "保存失败：${e.message}") } }
        }
    }
}
