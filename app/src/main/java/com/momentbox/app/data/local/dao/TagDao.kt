package com.momentbox.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.momentbox.app.data.local.entity.MemoryTagCrossRef
import com.momentbox.app.data.local.entity.TagEntity

/**
 * 用 abstract class 而不是 interface：@Transaction 的默认实现放在接口里
 * 在 Kotlin 默认的 jvm-default 模式下会编译成抽象方法，Room 无法处理。
 */
@Dao
abstract class TagDao {

    @Query("SELECT * FROM tag WHERE normalized = :normalized LIMIT 1")
    abstract suspend fun findByNormalized(normalized: String): TagEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insert(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun link(ref: MemoryTagCrossRef)

    @Query("UPDATE tag SET usageCount = usageCount + 1 WHERE id = :id")
    abstract suspend fun incrementUsage(id: String)

    @Transaction
    open suspend fun upsert(item: TagEntity): TagEntity {
        val existing = findByNormalized(item.normalized)
        if (existing != null) {
            incrementUsage(existing.id)
            return existing
        }
        insert(item)
        return findByNormalized(item.normalized) ?: item
    }
}
