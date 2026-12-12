package com.momentbox.app.ui.screen.home

import com.momentbox.app.core.time.Greeting
import com.momentbox.app.domain.model.Category
import com.momentbox.app.domain.model.ExpiryOption
import com.momentbox.app.domain.model.Memory

/**
 * 首页状态。
 *
 * [items] 已经过滤掉过期记录：既靠数据库的 status，也靠 [Memory.isActiveAt]，
 * 双保险的意义就在于这里不会因为后台任务没跑而露馅。
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val items: List<Memory> = emptyList(),
    val categories: List<Category> = emptyList(),
    val activeCount: Int = 0,
    val selectedCategoryId: String? = null,
    val now: Long = 0L,
    val greeting: Greeting = Greeting.MORNING,
    val todayLabel: String = "",
    val defaultExpiry: ExpiryOption = ExpiryOption.DEFAULT,
    val defaultCategoryId: String = Category.FALLBACK_ID,
) {
    val isFiltering: Boolean get() = selectedCategoryId != null
    val isEmpty: Boolean get() = !isLoading && items.isEmpty()
}
