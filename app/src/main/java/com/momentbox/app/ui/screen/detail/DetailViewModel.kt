package com.momentbox.app.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentbox.app.core.time.Clock
import com.momentbox.app.domain.repository.CategoryRepository
import com.momentbox.app.domain.repository.MemoryRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(
    private val memoryId: String,
    private val memoryRepository: MemoryRepository,
    private val categoryRepository: CategoryRepository,
    private val clock: Clock,
) : ViewModel() {

    private val deleted = MutableStateFlow(false)

    private val ticker = flow {
        while (true) {
            emit(clock.now())
            delay(30_000L)
        }
    }

    val uiState: StateFlow<DetailUiState> = combine(
        memoryRepository.observeById(memoryId),
        categoryRepository.observeAll(),
        deleted,
        ticker,
    ) { memory, categories, isDeleted, now ->
        DetailUiState(
            memory = memory,
            categoryName = memory?.let { m -> categories.firstOrNull { it.id == m.categoryId }?.name },
            now = now,
            loaded = true,
            deleted = isDeleted,
            notFound = memory == null && !isDeleted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailUiState(),
    )

    fun togglePin() {
        val memory = uiState.value.memory ?: return
        viewModelScope.launch {
            memoryRepository.setPinned(memory.id, !memory.isPinned)
        }
    }

    fun delete() {
        viewModelScope.launch {
            memoryRepository.trash(memoryId, clock.now())
            deleted.value = true
        }
    }
}
