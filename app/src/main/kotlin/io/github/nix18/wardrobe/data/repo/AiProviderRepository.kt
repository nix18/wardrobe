package io.github.nix18.wardrobe.data.repo

import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.data.db.AiProviderDao
import io.github.nix18.wardrobe.data.db.AiProviderEntity
import io.github.nix18.wardrobe.data.security.SecretCipher
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiProviderRepository @Inject constructor(
    private val dao: AiProviderDao,
    private val cipher: SecretCipher,
    private val settings: SettingsRepository,
) {
    val providers: Flow<List<AiProviderConfig>> = dao.observeAll().map { list -> list.map { it.toConfig() } }

    suspend fun getAll(): List<AiProviderConfig> = dao.getAll().map { it.toConfig() }

    suspend fun get(id: String): AiProviderConfig? = dao.get(id)?.toConfig()

    /** 保存（新建时 id 为空）。第一个服务自动设为默认 */
    suspend fun save(config: AiProviderConfig): AiProviderConfig {
        val now = System.currentTimeMillis()
        val existing = config.id.takeIf { it.isNotEmpty() }?.let { dao.get(it) }
        val saved = config.copy(
            id = config.id.ifEmpty { Ids.newId() },
            name = config.name.trim().ifEmpty { config.model },
            baseUrl = config.baseUrl.trim(),
            model = config.model.trim(),
            sortOrder = existing?.sortOrder ?: (dao.maxSortOrder() + 1),
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
        )
        dao.upsert(saved.toEntity())
        if (settings.current().defaultProviderId == null) settings.setDefaultProvider(saved.id)
        return saved
    }

    suspend fun delete(id: String) {
        dao.delete(id)
        settings.forgetProvider(id)
        if (settings.current().defaultProviderId == null) {
            dao.getAll().firstOrNull()?.let { settings.setDefaultProvider(it.id) }
        }
    }

    /** 某任务实际使用的服务：任务指定 > 默认 > 第一个 */
    suspend fun resolveFor(task: AiTask): AiProviderConfig? {
        val id = settings.current().providerFor(task)
        return id?.let { get(it) } ?: dao.getAll().firstOrNull()?.toConfig()
    }

    private fun AiProviderEntity.toConfig() = AiProviderConfig(
        id = id,
        name = name,
        apiFormat = apiFormat,
        baseUrl = baseUrl,
        apiKey = cipher.decrypt(apiKeyEncrypted).orEmpty(),
        model = model,
        family = family,
        temperature = temperature,
        maxTokens = maxTokens,
        jsonMode = jsonMode,
        supportsVision = supportsVision,
        authStyle = authStyle,
        extraHeaders = extraHeaders,
        extraBody = extraBody,
        timeoutSeconds = timeoutSeconds,
        imageMaxSide = imageMaxSide,
        sortOrder = sortOrder,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun AiProviderConfig.toEntity() = AiProviderEntity(
        id = id,
        name = name,
        apiFormat = apiFormat,
        baseUrl = baseUrl,
        apiKeyEncrypted = cipher.encrypt(apiKey.trim()),
        model = model,
        family = family,
        temperature = temperature,
        maxTokens = maxTokens,
        jsonMode = jsonMode,
        supportsVision = supportsVision,
        authStyle = authStyle,
        extraHeaders = extraHeaders,
        extraBody = extraBody,
        timeoutSeconds = timeoutSeconds,
        imageMaxSide = imageMaxSide,
        sortOrder = sortOrder,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}
