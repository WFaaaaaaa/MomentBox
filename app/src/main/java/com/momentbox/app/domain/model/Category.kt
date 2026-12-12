package com.momentbox.app.domain.model

/**
 * 分类。
 *
 * 系统分类（isSystem = true）不可删除、不可改名；
 * 自定义分类删除时，其下记录会被迁移到「其他」，不会丢数据。
 */
data class Category(
    val id: String,
    val name: String,
    val iconKey: String,
    val colorKey: String,
    val sortOrder: Int,
    val isSystem: Boolean,
) {
    companion object {
        const val ID_LIFE = "life"
        const val ID_TRAVEL = "travel"
        const val ID_EXPRESS = "express"
        const val ID_SHOPPING = "shopping"
        const val ID_WORK = "work"
        const val ID_OTHER = "other"

        const val FALLBACK_ID = ID_OTHER
    }
}
