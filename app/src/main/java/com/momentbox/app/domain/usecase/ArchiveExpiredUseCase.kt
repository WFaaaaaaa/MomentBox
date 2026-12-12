package com.momentbox.app.domain.usecase

import com.momentbox.app.core.time.Clock
import com.momentbox.app.domain.repository.MemoryRepository

/**
 * 把已到期但状态还是 ACTIVE 的记录改成 ARCHIVED。
 *
 * 这是"写时归档"，和查询时的读时过滤互为双保险：
 * 即使这个 UseCase 因为任何原因没跑（长期关机、后台被杀），
 * 首页也不会出现已过期的记录。
 */
class ArchiveExpiredUseCase(
    private val memoryRepository: MemoryRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(): Int = memoryRepository.archiveExpired(clock.now())
}
