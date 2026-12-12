package com.momentbox.app.di

import android.content.Context
import androidx.room.Room
import com.momentbox.app.core.time.Clock
import com.momentbox.app.core.time.SystemClock
import com.momentbox.app.data.local.MomentBoxDatabase
import com.momentbox.app.data.prefs.SettingsDataStore
import com.momentbox.app.data.repository.CategoryRepositoryImpl
import com.momentbox.app.data.repository.MemoryRepositoryImpl
import com.momentbox.app.domain.repository.CategoryRepository
import com.momentbox.app.domain.repository.MemoryRepository
import com.momentbox.app.domain.repository.SettingsRepository
import com.momentbox.app.domain.usecase.ArchiveExpiredUseCase
import com.momentbox.app.domain.usecase.CreateMemoryUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 手写依赖容器。
 *
 * 为什么不用 Hilt：单模块 + 单人项目，Hilt 带来的 KSP 增量编译开销、
 * CI 首次构建时间和晦涩报错都不划算。这里用 lazy 保证单例语义足够。
 */
class ServiceLocator(context: Context) {

    private val appContext: Context = context.applicationContext

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val clock: Clock = SystemClock()

    private val database: MomentBoxDatabase by lazy {
        Room.databaseBuilder(appContext, MomentBoxDatabase::class.java, MomentBoxDatabase.NAME)
            .build()
    }

    val settingsRepository: SettingsRepository by lazy { SettingsDataStore(appContext) }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepositoryImpl(database.categoryDao(), clock)
    }

    val memoryRepository: MemoryRepository by lazy {
        MemoryRepositoryImpl(database, clock)
    }

    val archiveExpiredUseCase: ArchiveExpiredUseCase by lazy {
        ArchiveExpiredUseCase(memoryRepository, clock)
    }

    val createMemoryUseCase: CreateMemoryUseCase by lazy {
        CreateMemoryUseCase(memoryRepository, settingsRepository, clock)
    }

    /**
     * 冷启动预热：写入系统分类种子 + 归档一次过期记录。
     * 放在 IO 线程，任何异常都不应该让 App 起不来。
     */
    fun warmUp() {
        applicationScope.launch {
            runCatching { categoryRepository.ensureSeeded() }
            runCatching { archiveExpiredUseCase() }
        }
    }
}
