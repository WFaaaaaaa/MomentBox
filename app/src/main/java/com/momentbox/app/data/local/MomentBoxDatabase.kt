package com.momentbox.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.momentbox.app.data.local.dao.AttachmentDao
import com.momentbox.app.data.local.dao.CategoryDao
import com.momentbox.app.data.local.dao.MemoryDao
import com.momentbox.app.data.local.dao.TagDao
import com.momentbox.app.data.local.entity.AttachmentEntity
import com.momentbox.app.data.local.entity.CategoryEntity
import com.momentbox.app.data.local.entity.MemoryEntity
import com.momentbox.app.data.local.entity.MemoryTagCrossRef
import com.momentbox.app.data.local.entity.TagEntity

/**
 * 数据库版本 1。
 *
 * 迁移纪律（写在这里防止以后忘）：
 * - 只用 AutoMigration 处理纯加列/加表；
 * - 任何数据改写都必须写手写 Migration + 迁移测试；
 * - 永远不要 fallbackToDestructiveMigration，那会清空用户数据。
 */
@Database(
    entities = [
        MemoryEntity::class,
        CategoryEntity::class,
        TagEntity::class,
        MemoryTagCrossRef::class,
        AttachmentEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class MomentBoxDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
    abstract fun categoryDao(): CategoryDao
    abstract fun tagDao(): TagDao
    abstract fun attachmentDao(): AttachmentDao

    companion object {
        const val NAME = "momentbox.db"
    }
}
