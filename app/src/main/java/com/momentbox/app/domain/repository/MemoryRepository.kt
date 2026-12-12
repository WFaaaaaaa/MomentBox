package com.momentbox.app.domain.repository

import com.momentbox.app.domain.model.Memory
import com.momentbox.app.domain.model.NewMemory
import kotlinx.coroutines.flow.Flow

/**
 * 记忆仓库。
 *
 * 约定：
 * - 所有"有效列表"由调用方结合 now 过滤，仓库只负责按状态查询；
 * - 归档是幂等 UPDATE，重复执行不改变 archivedAt；
 * - 删除永不物理删除（除回收站清理），过期只改状态。
 */
interface MemoryRepository {

    /** 所有 status = ACTIVE 的记录（含刚刚过期但尚未归档的），按置顶 + 创建时间排序。 */
    fun observeActive(): Flow<List<Memory>>

    fun observeById(id: String): Flow<Memory?>

    suspend fun countActive(now: Long): Int

    /** 写入一条新记忆，返回其 id。 */
    suspend fun create(new: NewMemory): String

    suspend fun update(memory: Memory)

    /** 把已到期的 ACTIVE 记录改成 ARCHIVED，返回受影响条数。 */
    suspend fun archiveExpired(now: Long): Int

    suspend fun trash(id: String, now: Long)

    suspend fun restore(id: String)

    suspend fun deletePermanently(id: String)

    suspend fun setPinned(id: String, pinned: Boolean)

    suspend fun extendExpiry(id: String, newExpiresAt: Long?, now: Long)

    /** 仅调试版使用：清空全部本地数据。 */
    suspend fun clearAllForDebug()
}
