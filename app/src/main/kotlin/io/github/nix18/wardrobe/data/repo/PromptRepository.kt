package io.github.nix18.wardrobe.data.repo

import io.github.nix18.wardrobe.core.ai.prompt.DefaultPrompts
import io.github.nix18.wardrobe.core.ai.prompt.PromptOverrides
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PromptTemplate
import io.github.nix18.wardrobe.data.db.PromptOverrideDao
import io.github.nix18.wardrobe.data.db.PromptOverrideEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** 提示词模板：内置默认 + 用户覆盖 */
@Singleton
class PromptRepository @Inject constructor(
    private val dao: PromptOverrideDao,
) {
    /** (家族, 任务) -> 用户覆盖的模板 */
    val overrides: Flow<Map<Pair<ModelFamily, AiTask>, PromptTemplate>> = dao.observeAll().map { list ->
        list.associate { (it.family to it.task) to PromptTemplate(it.system, it.user) }
    }

    /** 读取最新覆盖并构造解析器（每次 AI 调用前获取，保证编辑后立即生效） */
    suspend fun resolver(): PromptResolver {
        val map = dao.getAll().associate { (it.family to it.task) to PromptTemplate(it.system, it.user) }
        return PromptResolver(PromptOverrides { family, task -> map[family to task] })
    }

    fun default(family: ModelFamily, task: AiTask): PromptTemplate = DefaultPrompts.get(family, task)

    suspend fun save(family: ModelFamily, task: AiTask, template: PromptTemplate) {
        if (template == DefaultPrompts.get(family, task)) {
            reset(family, task)
        } else {
            dao.upsert(PromptOverrideEntity(family, task, template.system, template.user, System.currentTimeMillis()))
        }
    }

    /** 恢复默认：标记删除用户的覆盖，以便同步到其他设备 */
    suspend fun reset(family: ModelFamily, task: AiTask) = dao.softDelete(family, task, System.currentTimeMillis())
}
