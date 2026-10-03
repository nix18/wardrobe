package io.github.nix18.wardrobe.core.ai.prompt

import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PromptTemplate

/** 用户覆盖的模板来源（由应用层从数据库提供） */
fun interface PromptOverrides {
    fun find(family: ModelFamily, task: AiTask): PromptTemplate?

    companion object {
        val NONE = PromptOverrides { _, _ -> null }
    }
}

/** 模板解析：优先使用用户覆盖，否则使用内置模板 */
class PromptResolver(private val overrides: PromptOverrides = PromptOverrides.NONE) {

    fun resolve(family: ModelFamily, task: AiTask): PromptTemplate =
        overrides.find(family, task) ?: DefaultPrompts.get(family, task)

    fun isOverridden(family: ModelFamily, task: AiTask): Boolean = overrides.find(family, task) != null
}
