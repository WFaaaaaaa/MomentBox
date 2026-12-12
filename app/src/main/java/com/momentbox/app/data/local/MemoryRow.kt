package com.momentbox.app.data.local

import androidx.room.Embedded
import com.momentbox.app.data.local.entity.MemoryEntity

/**
 * 列表查询的行模型：记忆本体 + 第一张图片的封面路径。
 * 用子查询一次取出封面，避免每张卡片再查一次附件表（N+1）。
 */
data class MemoryRow(
    @Embedded val memory: MemoryEntity,
    val coverPath: String?,
)
