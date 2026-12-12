package com.momentbox.app.core.text

/** 纯文本处理的公共逻辑，纯函数，方便单测。 */
object TextUtils {

    const val SUMMARY_LIMIT = 120

    /** 列表摘要：折叠所有空白，超长截断并加省略号。 */
    fun summaryOf(content: String, limit: Int = SUMMARY_LIMIT): String {
        val collapsed = content.replace(Regex("\\s+"), " ").trim()
        return if (collapsed.length <= limit) collapsed else collapsed.take(limit - 1) + "…"
    }

    /**
     * 标题兜底：标题为空时用内容首行。
     * 卡片和详情页都依赖这个规则，避免出现"无标题卡片"。
     */
    fun displayTitle(title: String, content: String): String {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isNotEmpty()) return trimmedTitle
        val firstLine = content.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() }
        return firstLine?.take(40) ?: "未命名记忆"
    }

    /**
     * 搜索聚合列。中文用 LIKE 子串匹配，所以这里只做小写归一，
     * 顺便把标签和分类名拼进来，搜索结果才能覆盖标签与分类。
     */
    fun buildSearchText(vararg parts: String?): String =
        parts.asSequence()
            .filterNotNull()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .lowercase()

    fun isBlank(value: String?): Boolean = value == null || value.isBlank()
}
