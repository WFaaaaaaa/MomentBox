package com.momentbox.app.ui.screen.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentbox.app.R
import com.momentbox.app.core.text.TextUtils
import com.momentbox.app.core.time.TimeFormatter
import com.momentbox.app.domain.model.MemoryStatus
import com.momentbox.app.ui.component.ExpiryPill
import com.momentbox.app.ui.component.MemoryTypeIconLarge
import com.momentbox.app.ui.component.PlaceholderState
import com.momentbox.app.ui.theme.MomentTheme
import com.momentbox.app.ui.theme.Radius
import com.momentbox.app.ui.theme.Spacing

@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MomentTheme.colors
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.deleted) {
        if (state.deleted) onBack()
    }

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = colors.textSecondary,
                    )
                }
                Text(
                    text = stringResource(R.string.detail_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                val memory = state.memory
                if (memory != null) {
                    IconButton(onClick = viewModel::togglePin) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = stringResource(
                                if (memory.isPinned) R.string.detail_unpin else R.string.detail_pin,
                            ),
                            tint = if (memory.isPinned) colors.primary else colors.textTertiary,
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = colors.textTertiary,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val memory = state.memory
        when {
            state.notFound -> {
                PlaceholderState(
                    title = stringResource(R.string.detail_not_found),
                    description = "",
                    modifier = Modifier.padding(innerPadding),
                )
            }

            memory == null -> Unit

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.page),
                ) {
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = TextUtils.displayTitle(memory.title, memory.content),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )

                    Spacer(Modifier.height(Spacing.md))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MemoryTypeIconLarge(memory.recordType)
                        state.categoryName?.let { name ->
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                            )
                        }
                        ExpiryPill(
                            remaining = TimeFormatter.remaining(
                                expiresAt = memory.expiresAt,
                                now = state.now,
                                archived = memory.status != MemoryStatus.ACTIVE,
                            ),
                        )
                    }

                    if (memory.status == MemoryStatus.ARCHIVED) {
                        Spacer(Modifier.height(Spacing.md))
                        ArchivedBanner()
                    }

                    if (memory.content.isNotBlank()) {
                        Spacer(Modifier.height(Spacing.section))
                        Text(
                            text = memory.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                        )
                    }

                    Spacer(Modifier.height(Spacing.section))
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    Spacer(Modifier.height(Spacing.lg))

                    MetaLine(
                        label = stringResource(R.string.detail_created_label),
                        value = TimeFormatter.dateTime(memory.createdAt),
                    )
                    memory.expiresAt?.let { expiresAt ->
                        Spacer(Modifier.height(10.dp))
                        MetaLine(
                            label = stringResource(R.string.detail_expires_label),
                            value = TimeFormatter.dateTime(expiresAt),
                        )
                    }

                    Spacer(Modifier.height(48.dp))
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = colors.surface,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(Radius.dialog),
            title = {
                Text(
                    text = stringResource(R.string.delete_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.delete_dialog_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = colors.dangerText,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
        )
    }
}

@Composable
private fun ArchivedBanner() {
    val colors = MomentTheme.colors
    Surface(
        color = colors.surfaceAlt,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(Radius.button),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.detail_archived_banner),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    val colors = MomentTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label.trim(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textTertiary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
        )
    }
}
