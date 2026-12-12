package com.momentbox.app.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentbox.app.core.time.Clock
import com.momentbox.app.core.time.TimeFormatter
import com.momentbox.app.domain.model.ExpiryOption
import com.momentbox.app.domain.repository.CategoryRepository
import com.momentbox.app.domain.repository.MemoryRepository
import com.momentbox.app.domain.repository.SettingsRepository
import com.momentbox.app.domain.usecase.ArchiveExpiredUseCase
import com.momentbox.app.domain.usecase.CreateMemoryUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val memoryRepository: MemoryRepository,
    private val categoryRepository: CategoryRepository,
    private val settingsRepository: SettingsRepository,
    private val createMemory: CreateMemoryUseCase,
    private val archiveExpired: ArchiveExpiredUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val selectedCategoryId = MutableStateFlow<String?>(null)

    /**
     * 30 秒一跳的心跳，只用于刷新"剩余时间"文案，不参与真假判断。
     * 页面退到后台 5 秒后停止（WhileSubscribed），不做无意义的后台唤醒。
     */
    private val ticker = flow {
        while (true) {
            emit(clock.now())
            delay(TICK_INTERVAL_MS)
        }
    }

    private val _events = MutableSharedFlow<HomeEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<HomeEvent> = _events

    val uiState: StateFlow<HomeUiState> = combine(
        memoryRepository.observeActive(),
        categoryRepository.observeAll(),
        settingsRepository.settings,
        selectedCategoryId,
        ticker,
    ) { rows, categories, settings, selected, now ->
        val active = rows.filter { it.isActiveAt(now) }
        val visible = if (selected == null) {
            active
        } else {
            active.filter { it.categoryId == selected }
        }
        HomeUiState(
            isLoading = false,
            items = visible,
            categories = categories,
            activeCount = active.size,
            selectedCategoryId = selected,
            now = now,
            greeting = TimeFormatter.greeting(now),
            todayLabel = TimeFormatter.todayLabel(now),
            defaultExpiry = settings.defaultExpiry,
            defaultCategoryId = settings.defaultCategoryId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    init {
        // 冷启动先归档一次；之后再靠数据流"看到过期就归档"，保证幂等。
        viewModelScope.launch { runCatching { archiveExpired() } }
        viewModelScope.launch {
            memoryRepository.observeActive().collect { rows ->
                if (rows.any { it.isExpiredAt(clock.now()) }) {
                    runCatching { archiveExpired() }
                }
            }
        }
    }

    fun selectCategory(categoryId: String?) {
        selectedCategoryId.value = categoryId
    }

    fun saveQuick(
        content: String,
        categoryId: String,
        expiry: ExpiryOption,
    ) {
        viewModelScope.launch {
            runCatching {
                createMemory(
                    content = content,
                    type = com.momentbox.app.domain.model.RecordType.TEXT,
                    categoryId = categoryId,
                    expiry = expiry,
                )
            }.onSuccess {
                val label = TimeFormatter.remaining(
                    expiresAt = if (expiry.millis != null) clock.now() + expiry.millis else null,
                    now = clock.now(),
                )
                _events.emit(HomeEvent.Saved(label))
            }.onFailure {
                _events.emit(HomeEvent.Error(it.message))
            }
        }
    }

    companion object {
        private const val TICK_INTERVAL_MS = 30_000L
    }
}

sealed interface HomeEvent {
    data class Saved(val remaining: com.momentbox.app.core.time.Remaining) : HomeEvent
    data class Error(val message: String?) : HomeEvent
}
