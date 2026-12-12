package com.momentbox.app.data.local.seed

import com.momentbox.app.data.local.entity.CategoryEntity

/**
 * 系统分类种子数据。
 *
 * sortOrder 留出间隔（10/20/30...），以后插入自定义分类可以直接取中间值，
 * 不必全表重排。
 */
object CategorySeeder {

    fun defaults(now: Long): List<CategoryEntity> = listOf(
        CategoryEntity("life", "生活", "life", "green", 10, true, now),
        CategoryEntity("travel", "出行", "travel", "blue", 20, true, now),
        CategoryEntity("express", "快递", "express", "amber", 30, true, now),
        CategoryEntity("shopping", "购物", "shopping", "pink", 40, true, now),
        CategoryEntity("work", "工作", "work", "indigo", 50, true, now),
        CategoryEntity("other", "其他", "other", "gray", 90, true, now),
    )
}
