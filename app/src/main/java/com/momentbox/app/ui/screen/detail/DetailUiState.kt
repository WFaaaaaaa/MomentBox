package com.momentbox.app.ui.screen.detail

import com.momentbox.app.domain.model.Memory

data class DetailUiState(
    val memory: Memory? = null,
    val categoryName: String? = null,
    val now: Long = 0L,
    val loaded: Boolean = false,
    val deleted: Boolean = false,
    val notFound: Boolean = false,
)
