package io.github.nix18.wardrobe.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.nix18.wardrobe.core.domain.DedupeSettings
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.SyncConfig
import io.github.nix18.wardrobe.data.AppJson
import io.github.nix18.wardrobe.data.security.SecretCipher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode(val label: String) { SYSTEM("跟随系统"), LIGHT("浅色"), DARK("深色") }

enum class EmbeddingMode(val label: String) {
    LOCAL("本地（离线，默认）"),
    REMOTE("远程 Embedding 接口"),
}

/** 向量化方式；远程模式复用某个 AI 服务的地址与密钥 */
@Serializable
data class EmbeddingSettings(
    val mode: EmbeddingMode = EmbeddingMode.LOCAL,
    val providerId: String? = null,
    val model: String = "",
    val dimension: Int = 1024,
    val sendDimensions: Boolean = true,
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    /** 默认 AI 服务（对话类任务） */
    val defaultProviderId: String? = null,
    /** 按任务指定的服务（覆盖默认）；图像任务未指定时使用第一个图像生成服务 */
    val taskProviders: Map<AiTask, String> = emptyMap(),
    /** 添加衣物时自动识别 */
    val autoAnalyze: Boolean = true,
    /** 保存新衣物前自动查重 */
    val checkDuplicateOnAdd: Boolean = true,
    val dedupe: DedupeSettings = DedupeSettings(),
    val embedding: EmbeddingSettings = EmbeddingSettings(),
    val sync: SyncConfig = SyncConfig(),
    val autoSync: Boolean = false,
    val lastSyncAt: Long? = null,
    val lastSyncMessage: String? = null,
    val defaultBodyProfileId: String? = null,
    val onboardingDone: Boolean = false,
) {
    fun providerFor(task: AiTask): String? = taskProviders[task] ?: defaultProviderId.takeUnless { task.generatesImage }
}

/**
 * 应用设置（DataStore Preferences）。复杂结构以 JSON 存储；同步密码加密保存。
 */
@Singleton
class SettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val cipher: SecretCipher,
) {
    private val store get() = context.settingsStore

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DEFAULT_PROVIDER = stringPreferencesKey("default_provider")
        val TASK_PROVIDERS = stringPreferencesKey("task_providers")
        val AUTO_ANALYZE = booleanPreferencesKey("auto_analyze")
        val CHECK_DUP_ON_ADD = booleanPreferencesKey("check_duplicate_on_add")
        val DEDUPE = stringPreferencesKey("dedupe_settings")
        val EMBEDDING = stringPreferencesKey("embedding_settings")
        val SYNC = stringPreferencesKey("sync_config")
        val SYNC_PASSWORD = stringPreferencesKey("sync_password_enc")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val LAST_SYNC_AT = longPreferencesKey("last_sync_at")
        val LAST_SYNC_MESSAGE = stringPreferencesKey("last_sync_message")
        val DEVICE_ID = stringPreferencesKey("device_id")
        val DEFAULT_BODY = stringPreferencesKey("default_body_profile")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    private val taskMapSerializer = MapSerializer(String.serializer(), String.serializer())

    val settings: Flow<AppSettings> = store.data.map { p ->
        AppSettings(
            themeMode = p[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            dynamicColor = p[Keys.DYNAMIC_COLOR] ?: true,
            defaultProviderId = p[Keys.DEFAULT_PROVIDER],
            taskProviders = p[Keys.TASK_PROVIDERS]?.let { raw ->
                decode(taskMapSerializer, raw, emptyMap())
                    .mapNotNull { (k, v) -> runCatching { AiTask.valueOf(k) }.getOrNull()?.let { it to v } }
                    .toMap()
            }.orEmpty(),
            autoAnalyze = p[Keys.AUTO_ANALYZE] ?: true,
            checkDuplicateOnAdd = p[Keys.CHECK_DUP_ON_ADD] ?: true,
            dedupe = p[Keys.DEDUPE]?.let { decode(DedupeSettings.serializer(), it, DedupeSettings()) } ?: DedupeSettings(),
            embedding = p[Keys.EMBEDDING]?.let { decode(EmbeddingSettings.serializer(), it, EmbeddingSettings()) }
                ?: EmbeddingSettings(),
            sync = (p[Keys.SYNC]?.let { decode(SyncConfig.serializer(), it, SyncConfig()) } ?: SyncConfig()).copy(
                password = p[Keys.SYNC_PASSWORD]?.let { cipher.decrypt(it) }.orEmpty(),
            ),
            autoSync = p[Keys.AUTO_SYNC] ?: false,
            lastSyncAt = p[Keys.LAST_SYNC_AT],
            lastSyncMessage = p[Keys.LAST_SYNC_MESSAGE],
            defaultBodyProfileId = p[Keys.DEFAULT_BODY],
            onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
        )
    }

    suspend fun current(): AppSettings = settings.first()

    /** 设备 id（同步时标识数据来源），首次读取时生成 */
    suspend fun deviceId(): String {
        store.data.first()[Keys.DEVICE_ID]?.let { return it }
        val id = Ids.newId()
        store.edit { it[Keys.DEVICE_ID] = id }
        return id
    }

    suspend fun setThemeMode(mode: ThemeMode) = store.edit { it[Keys.THEME] = mode.name }

    suspend fun setDynamicColor(enabled: Boolean) = store.edit { it[Keys.DYNAMIC_COLOR] = enabled }

    suspend fun setDefaultProvider(id: String?) = store.edit {
        if (id == null) it.remove(Keys.DEFAULT_PROVIDER) else it[Keys.DEFAULT_PROVIDER] = id
    }

    suspend fun setTaskProvider(task: AiTask, providerId: String?) = store.edit { prefs ->
        val current = prefs[Keys.TASK_PROVIDERS]?.let { decode(taskMapSerializer, it, emptyMap()) }.orEmpty().toMutableMap()
        if (providerId == null) current.remove(task.name) else current[task.name] = providerId
        prefs[Keys.TASK_PROVIDERS] = AppJson.encodeToString(taskMapSerializer, current)
    }

    /** 删除服务时清理引用 */
    suspend fun forgetProvider(providerId: String) = store.edit { prefs ->
        if (prefs[Keys.DEFAULT_PROVIDER] == providerId) prefs.remove(Keys.DEFAULT_PROVIDER)
        val current = prefs[Keys.TASK_PROVIDERS]?.let { decode(taskMapSerializer, it, emptyMap()) }.orEmpty()
        prefs[Keys.TASK_PROVIDERS] = AppJson.encodeToString(taskMapSerializer, current.filterValues { it != providerId })
    }

    suspend fun setAutoAnalyze(enabled: Boolean) = store.edit { it[Keys.AUTO_ANALYZE] = enabled }

    suspend fun setCheckDuplicateOnAdd(enabled: Boolean) = store.edit { it[Keys.CHECK_DUP_ON_ADD] = enabled }

    suspend fun setDedupe(settings: DedupeSettings) =
        store.edit { it[Keys.DEDUPE] = AppJson.encodeToString(DedupeSettings.serializer(), settings) }

    suspend fun setEmbedding(settings: EmbeddingSettings) =
        store.edit { it[Keys.EMBEDDING] = AppJson.encodeToString(EmbeddingSettings.serializer(), settings) }

    suspend fun setSync(config: SyncConfig, autoSync: Boolean) = store.edit {
        it[Keys.SYNC] = AppJson.encodeToString(SyncConfig.serializer(), config.copy(password = ""))
        it[Keys.SYNC_PASSWORD] = cipher.encrypt(config.password)
        it[Keys.AUTO_SYNC] = autoSync
    }

    suspend fun setLastSync(at: Long, message: String) = store.edit {
        it[Keys.LAST_SYNC_AT] = at
        it[Keys.LAST_SYNC_MESSAGE] = message
    }

    suspend fun setDefaultBodyProfile(id: String?) = store.edit {
        if (id == null) it.remove(Keys.DEFAULT_BODY) else it[Keys.DEFAULT_BODY] = id
    }

    suspend fun setOnboardingDone() = store.edit { it[Keys.ONBOARDING_DONE] = true }

    private fun <T> decode(serializer: KSerializer<T>, raw: String, fallback: T): T =
        runCatching { AppJson.decodeFromString(serializer, raw) }.getOrDefault(fallback)
}
