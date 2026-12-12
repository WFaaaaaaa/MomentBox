package com.momentbox.app.ui.navigation

/**
 * 路由常量。
 *
 * 这里用字符串路由而不是 type-safe 路由：当前页面很少，字符串足够直观，
 * 也少一个序列化插件的构建面。等页面数量上来再迁移。
 */
object Routes {
    const val HOME = "home"
    const val TIMELINE = "timeline"
    const val SEARCH = "search"
    const val PROFILE = "profile"

    const val ARG_MEMORY_ID = "memoryId"
    const val DETAIL = "detail/{memoryId}"

    fun detail(memoryId: String): String = "detail/$memoryId"

    /** 四个一级页，用于决定是否显示底部导航。 */
    val TABS = listOf(HOME, TIMELINE, SEARCH, PROFILE)
}
