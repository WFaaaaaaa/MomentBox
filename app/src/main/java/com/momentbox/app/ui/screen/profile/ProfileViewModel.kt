package com.momentbox.app.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentbox.app.core.time.Clock
import com.momentbox.app.domain.model.AppSettings
import com.momentbox.app.domain.model.ExpiryOption
import com.momentbox.app.domain.model.NewMemory
import com.momentbox.app.domain.model.RecordType
import com.momentbox.app.domain.model.ThemeMode
import com.momentbox.app.domain.repository.CategoryRepository
import com.momentbox.app.domain.repository.MemoryRepository
import com.momentbox.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val settingsRepository: SettingsRepository,
    private val memoryRepository: MemoryRepository,
    private val categoryRepository: CategoryRepository,
    private val clock: Clock,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings(),
    )

    private val _messages = MutableSharedFlow<ProfileMessage>(extraBufferCapacity = 4)
    val messages: SharedFlow<ProfileMessage> = _messages

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    /** 调试版专用：插几条示例数据，方便在正式编辑器上线前验证卡片与归档。 */
    fun seedDemoData() {
        viewModelScope.launch {
            runCatching {
                val now = clock.now()
                demoItems().forEach { item ->
                    memoryRepository.create(
                        NewMemory(
                            title = item.title,
                            content = item.content,
                            recordType = RecordType.TEXT,
                            categoryId = item.categoryId,
                            expiresAt = now + item.durationMs,
                        ),
                    )
                }
            }.onSuccess {
                _messages.emit(ProfileMessage.Seeded)
            }.onFailure {
                _messages.emit(ProfileMessage.Failed)
            }
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            runCatching {
                memoryRepository.clearAllForDebug()
                categoryRepository.ensureSeeded()
            }.onSuccess {
                _messages.emit(ProfileMessage.Cleared)
            }.onFailure {
                _messages.emit(ProfileMessage.Failed)
            }
        }
    }

    private data class DemoItem(
        val title: String,
        val content: String,
        val categoryId: String,
        val durationMs: Long,
    )

    private fun demoItems(): List<DemoItem> = listOf(
        DemoItem(
            title = "停车位 B2-108",
            content = "负二层 B 区 108 号，电梯口左手第三排，记一下免得找不到。",
            categoryId = "travel",
            durationMs = ExpiryOption.HOUR_6.millis!!,
        ),
        DemoItem(
            title = "丰巢取件码 8823",
            content = "小区东门 3 号柜，今天 21 点前取走，超时会退回。",
            categoryId = "express",
            durationMs = ExpiryOption.DAY_1.millis!!,
        ),
        DemoItem(
            title = "酒店房间 1208",
            content = "Wi-Fi: hotel-guest，密码在房卡套背面。退房时间中午 12 点。",
            categoryId = "life",
            durationMs = ExpiryOption.DAY_3.millis!!,
        ),
    )
}

sealed interface ProfileMessage {
    data object Seeded : ProfileMessage
    data object Cleared : ProfileMessage
    data object Failed : ProfileMessage
}
