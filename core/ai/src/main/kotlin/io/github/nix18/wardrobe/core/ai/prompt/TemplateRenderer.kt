package io.github.nix18.wardrobe.core.ai.prompt

/**
 * 极简模板渲染：把 `{{name}}` 替换为变量值，未知变量替换为空字符串，并压缩多余空行。
 * 不引入模板引擎，方便用户在 App 里直接编辑。
 */
object TemplateRenderer {

    private val placeholder = Regex("\\{\\{\\s*([A-Za-z0-9_]+)\\s*\\}\\}")
    private val extraBlankLines = Regex("\n[ \t]*\n([ \t]*\n)+")

    fun render(template: String, variables: Map<String, String>): String {
        val replaced = placeholder.replace(template) { match ->
            variables[match.groupValues[1]].orEmpty()
        }
        return replaced.replace(extraBlankLines, "\n\n").trim()
    }

    /** 模板中用到的变量名，供编辑页提示“未知变量” */
    fun placeholders(template: String): Set<String> =
        placeholder.findAll(template).map { it.groupValues[1] }.toSet()
}
