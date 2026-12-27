package io.github.nix18.wardrobe.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode(val label: String) { SYSTEM("跟随系统"), LIGHT("浅色"), DARK("深色") }

/** 自动检查更新频率（本地设备偏好，不参与云同步） */
enum class UpdateCheckInterval(val intervalMs: Long) {
    OFF(0L),
    HOURS_12(12L * 3_600_000L),
    HOURS_24(24L * 3_600_000L),
    DAYS_3(3L * 24L * 3_600_000L),
    DAYS_7(7L * 24L * 3_600_000L),
}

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
    val dynamicColor: Boolean = false,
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
    /** 已同意的隐私政策版本（0 为未同意）；与设备相关，不同步 */
    val privacyAcceptedVersion: Int = 0,
    /** 已同意使用人物照片（发送给 AI 生成模特与试穿图前的单独同意）；与设备相关，不同步 */
    val portraitConsent: Boolean = false,
    /** 试穿的几个视角并排画在一张图里一起生成（穿法更一致、只调用一次，每个视角的清晰度降低）；支持组图的服务不看这一项 */
    val tryOnTogether: Boolean = false,
    /** 自动检查更新频率（关闭 / 12h / 24h / 3d / 7d）；与设备相关，不同步 */
    val updateCheckInterval: UpdateCheckInterval = UpdateCheckInterval.HOURS_24,
    /** 上次完成更新检查的时间戳（毫秒，0 表示尚未检查）；与设备相关，不同步 */
    val lastUpdateCheckAt: Long = 0L,
    /** 用户选择“忽略此版本”的版本号；与设备相关，不同步 */
    val skippedUpdateVersion: String? = null,
) {
    fun providerFor(task: AiTask): String? = taskProviders[task] ?: defaultProviderId.takeUnless { task.generatesImage }
}

/** 一项参与同步的设置：[key] 为偏好键名，[updatedAt] 为用户最后一次修改它的时间 */
data class SyncedSetting(val key: String, val updatedAt: Long, val value: JsonElement)

/**
 * 应用设置（DataStore Preferences）。复杂结构以 JSON 存储；同步密码加密保存。
 *
 * 外观、识别、查重、向量化、默认服务等设置参与云同步：每项单独记录用户最后修改的时间，
 * 合并时按项“最后修改优先”，所以从未改过的设置不会覆盖其他设备上的选择。
 * 同步方式与账号、设备 id、引导状态等与设备相关的设置不同步。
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
        val PRIVACY_VERSION = intPreferencesKey("privacy_accepted_version")
        val PORTRAIT_CONSENT = booleanPreferencesKey("portrait_consent")
        val TRY_ON_TOGETHER = booleanPreferencesKey("try_on_together")
        val UPDATE_CHECK_INTERVAL = stringPreferencesKey("update_check_interval")
        val LAST_UPDATE_CHECK_AT = longPreferencesKey("last_update_check_at")
        val SKIPPED_UPDATE_VERSION = stringPreferencesKey("skipped_update_version")

        /** 参与同步的设置项 → 用户最后修改时间 */
        val SYNC_STAMPS = stringPreferencesKey("sync_setting_stamps")

        /** 上次同步成功时本地数据的指纹，用于判断之后是否有新改动 */
        val SYNCED_FINGERPRINT = stringPreferencesKey("synced_fingerprint")
    }

    /** 参与同步的设置项（同步记录 id 为偏好键名） */
    private val syncedStringKeys = listOf(Keys.THEME, Keys.DEFAULT_PROVIDER, Keys.TASK_PROVIDERS, Keys.DEDUPE, Keys.EMBEDDING, Keys.DEFAULT_BODY)
    private val syncedBooleanKeys = listOf(Keys.DYNAMIC_COLOR, Keys.AUTO_ANALYZE, Keys.CHECK_DUP_ON_ADD, Keys.TRY_ON_TOGETHER)

    private val stampsSerializer = MapSerializer(String.serializer(), Long.serializer())

    private val taskMapSerializer = MapSerializer(String.serializer(), String.serializer())

    val settings: Flow<AppSettings> = store.data.map { p ->
        AppSettings(
            themeMode = p[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            dynamicColor = p[Keys.DYNAMIC_COLOR] ?: false,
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
            privacyAcceptedVersion = p[Keys.PRIVACY_VERSION] ?: 0,
            portraitConsent = p[Keys.PORTRAIT_CONSENT] ?: false,
            tryOnTogether = p[Keys.TRY_ON_TOGETHER] ?: false,
            updateCheckInterval = p[Keys.UPDATE_CHECK_INTERVAL]
                ?.let { runCatching { UpdateCheckInterval.valueOf(it) }.getOrNull() }
                ?: UpdateCheckInterval.HOURS_24,
            lastUpdateCheckAt = p[Keys.LAST_UPDATE_CHECK_AT] ?: 0L,
            skippedUpdateVersion = p[Keys.SKIPPED_UPDATE_VERSION],
        )
    }

    suspend fun current(): AppSettings = settings.first()

    /** 各同步设置项的修改时间（变化时发出，用于检测本地改动） */
    val syncStamps: Flow<Map<String, Long>> = store.data.map { stamps(it) }.distinctUntilChanged()

    val syncedFingerprint: Flow<String?> = store.data.map { it[Keys.SYNCED_FINGERPRINT] }.distinctUntilChanged()

    suspend fun setSyncedFingerprint(value: String) = store.edit { it[Keys.SYNCED_FINGERPRINT] = value }

    /** 导出用户修改过的同步设置项 */
    suspend fun exportSyncedSettings(): List<SyncedSetting> {
        val prefs = store.data.first()
        val values = syncedValues(prefs)
        return stamps(prefs).mapNotNull { (key, at) -> values[key]?.let { SyncedSetting(key, at, it) } }
    }

    /** 写入其他设备同步过来的设置项（未知的键忽略，兼容新版本增加的设置） */
    suspend fun applySyncedSettings(items: List<SyncedSetting>) {
        if (items.isEmpty()) return
        store.edit { prefs ->
            val stamps = stamps(prefs).toMutableMap()
            items.forEach { item -> if (prefs.setSynced(item.key, item.value)) stamps[item.key] = item.updatedAt }
            prefs[Keys.SYNC_STAMPS] = AppJson.encodeToString(stampsSerializer, stamps)
        }
    }

    /** 设备 id（同步时标识数据来源），首次读取时生成 */
    suspend fun deviceId(): String {
        store.data.first()[Keys.DEVICE_ID]?.let { return it }
        val id = Ids.newId()
        store.edit { it[Keys.DEVICE_ID] = id }
        return id
    }

    /** 同意第 [version] 版隐私政策；传 0 表示撤回同意（同时撤回人物照片的同意） */
    suspend fun setPrivacyAccepted(version: Int) = store.edit {
        if (version > 0) {
            it[Keys.PRIVACY_VERSION] = version
        } else {
            it.remove(Keys.PRIVACY_VERSION)
            it.remove(Keys.PORTRAIT_CONSENT)
        }
    }

    suspend fun setPortraitConsent(granted: Boolean) = store.edit { it[Keys.PORTRAIT_CONSENT] = granted }

    suspend fun setThemeMode(mode: ThemeMode) = editSynced { it[Keys.THEME] = mode.name }

    suspend fun setDynamicColor(enabled: Boolean) = editSynced { it[Keys.DYNAMIC_COLOR] = enabled }

    /** @param userChange 为 false 表示自动选择（如第一个服务自动设为默认），不参与同步合并 */
    suspend fun setDefaultProvider(id: String?, userChange: Boolean = true) = editSynced(userChange) {
        if (id == null) it.remove(Keys.DEFAULT_PROVIDER) else it[Keys.DEFAULT_PROVIDER] = id
    }

    suspend fun setTaskProvider(task: AiTask, providerId: String?) = editSynced { prefs ->
        val current = prefs[Keys.TASK_PROVIDERS]?.let { decode(taskMapSerializer, it, emptyMap()) }.orEmpty().toMutableMap()
        if (providerId == null) current.remove(task.name) else current[task.name] = providerId
        prefs[Keys.TASK_PROVIDERS] = AppJson.encodeToString(taskMapSerializer, current)
    }

    /** 删除服务时清理引用 */
    suspend fun forgetProvider(providerId: String) = editSynced { prefs ->
        if (prefs[Keys.DEFAULT_PROVIDER] == providerId) prefs.remove(Keys.DEFAULT_PROVIDER)
        val current = prefs[Keys.TASK_PROVIDERS]?.let { decode(taskMapSerializer, it, emptyMap()) }.orEmpty()
        prefs[Keys.TASK_PROVIDERS] = AppJson.encodeToString(taskMapSerializer, current.filterValues { it != providerId })
    }

    suspend fun setAutoAnalyze(enabled: Boolean) = editSynced { it[Keys.AUTO_ANALYZE] = enabled }

    suspend fun setCheckDuplicateOnAdd(enabled: Boolean) = editSynced { it[Keys.CHECK_DUP_ON_ADD] = enabled }

    suspend fun setTryOnTogether(enabled: Boolean) = editSynced { it[Keys.TRY_ON_TOGETHER] = enabled }


    suspend fun setDedupe(settings: DedupeSettings) =
        editSynced { it[Keys.DEDUPE] = AppJson.encodeToString(DedupeSettings.serializer(), settings) }

    suspend fun setEmbedding(settings: EmbeddingSettings) =
        editSynced { it[Keys.EMBEDDING] = AppJson.encodeToString(EmbeddingSettings.serializer(), settings) }

    suspend fun setSync(config: SyncConfig, autoSync: Boolean) = store.edit {
        it[Keys.SYNC] = AppJson.encodeToString(SyncConfig.serializer(), config.copy(password = ""))
        it[Keys.SYNC_PASSWORD] = cipher.encrypt(config.password)
        it[Keys.AUTO_SYNC] = autoSync
    }

    suspend fun setLastSync(at: Long, message: String) = store.edit {
        it[Keys.LAST_SYNC_AT] = at
        it[Keys.LAST_SYNC_MESSAGE] = message
    }

    suspend fun setDefaultBodyProfile(id: String?) = editSynced {
        if (id == null) it.remove(Keys.DEFAULT_BODY) else it[Keys.DEFAULT_BODY] = id
    }

    suspend fun setOnboardingDone() = store.edit { it[Keys.ONBOARDING_DONE] = true }

    suspend fun setUpdateCheckInterval(interval: UpdateCheckInterval) = store.edit {
        it[Keys.UPDATE_CHECK_INTERVAL] = interval.name
    }

    suspend fun setLastUpdateCheckAt(timestampMs: Long) = store.edit {
        it[Keys.LAST_UPDATE_CHECK_AT] = timestampMs
    }

    suspend fun setSkippedUpdateVersion(version: String?) = store.edit {
        if (version.isNullOrBlank()) it.remove(Keys.SKIPPED_UPDATE_VERSION) else it[Keys.SKIPPED_UPDATE_VERSION] = version
    }

    /** 修改设置，并记录其中同步设置项的修改时间 */
    private suspend fun editSynced(userChange: Boolean = true, transform: suspend (MutablePreferences) -> Unit) = store.edit { prefs ->
        val before = syncedValues(prefs)
        transform(prefs)
        if (!userChange) return@edit
        val changed = syncedValues(prefs).filter { (key, value) -> before[key] != value }.keys
        if (changed.isEmpty()) return@edit
        val now = System.currentTimeMillis()
        val stamps = stamps(prefs).toMutableMap()
        // 本机的修改总是比已知的版本新（避免其他设备时钟偏快时本机修改被旧值覆盖）
        changed.forEach { key -> stamps[key] = maxOf(now, (stamps[key] ?: 0) + 1) }
        prefs[Keys.SYNC_STAMPS] = AppJson.encodeToString(stampsSerializer, stamps)
    }

    private fun stamps(prefs: Preferences): Map<String, Long> =
        prefs[Keys.SYNC_STAMPS]?.let { decode(stampsSerializer, it, emptyMap()) }.orEmpty()

    private fun syncedValues(prefs: Preferences): Map<String, JsonElement> =
        syncedStringKeys.associate { key -> key.name to (prefs[key]?.let { JsonPrimitive(it) } ?: JsonNull) } +
            syncedBooleanKeys.associate { key -> key.name to (prefs[key]?.let { JsonPrimitive(it) } ?: JsonNull) }

    /** 写入一项同步设置；键未知或值类型不符时返回 false */
    private fun MutablePreferences.setSynced(name: String, value: JsonElement): Boolean {
        syncedStringKeys.firstOrNull { it.name == name }?.let { key ->
            when {
                value is JsonNull -> remove(key)
                value is JsonPrimitive && value.isString -> this[key] = value.content
                else -> return false
            }
            return true
        }
        syncedBooleanKeys.firstOrNull { it.name == name }?.let { key ->
            val flag = (value as? JsonPrimitive)?.takeIf { value !is JsonNull }?.booleanOrNull
            when {
                value is JsonNull -> remove(key)
                flag != null -> this[key] = flag
                else -> return false
            }
            return true
        }
        return false
    }

    private fun <T> decode(serializer: KSerializer<T>, raw: String, fallback: T): T =
        runCatching { AppJson.decodeFromString(serializer, raw) }.getOrDefault(fallback)
}
