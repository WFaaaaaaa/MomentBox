package com.momentbox.app.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentbox.app.R
import com.momentbox.app.core.time.Greeting
import com.momentbox.app.domain.model.Category
import com.momentbox.app.domain.model.ExpiryOption
import com.momentbox.app.ui.component.CategoryChip
import com.momentbox.app.ui.component.EmptyState
import com.momentbox.app.ui.component.MemoryCard
import com.momentbox.app.ui.component.SectionHeader
import com.momentbox.app.ui.component.remainingLabel
import com.momentbox.app.ui.navigation.MomentBottomBar
import com.momentbox.app.ui.navigation.Routes
import com.momentbox.app.ui.theme.MomentTheme
import com.momentbox.app.ui.theme.Radius
import com.momentbox.app.ui.theme.Spacing

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenDetail: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onSelectTab: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MomentTheme.colors
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showQuickAdd by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val message = when (event) {
                is HomeEvent.Saved -> context.getString(
                    R.string.quick_add_saved,
                    remainingLabel(context, event.remaining),
                )
                is HomeEvent.Error -> context.getString(R.string.quick_add_failed)
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val categoryNames = remember(state.categories) {
        state.categories.associate { it.id to it.name }
    }
    val filesDir = context.filesDir.absolutePath

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { MomentBottomBar(currentRoute = Routes.HOME, onSelect = onSelectTab) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            item(key = "header") {
                HomeHeader(
                    greeting = state.greeting,
                    todayLabel = state.todayLabel,
                    activeCount = state.activeCount,
                    onOpenSettings = onOpenSettings,
                )
            }

            item(key = "capture") {
                QuickCaptureButton(onClick = { showQuickAdd = true })
            }

            item(key = "categories") {
                CategoryFilterRow(
                    categories = state.categories,
                    selectedCategoryId = state.selectedCategoryId,
                    onSelect = viewModel::selectCategory,
                )
            }

            item(key = "section") {
                SectionHeader(
                    title = stringResource(R.string.home_section_active),
                    modifier = Modifier.padding(
                        start = Spacing.page,
                        end = Spacing.page,
                        top = Spacing.section,
                        bottom = Spacing.md,
                    ),
                )
            }

            if (state.items.isEmpty()) {
                item(key = "empty") {
                    HomeEmpty(
                        filtering = state.isFiltering,
                        onCreate = { showQuickAdd = true },
                    )
                }
            } else {
                items(items = state.items, key = { it.id }) { memory ->
                    MemoryCard(
                        memory = memory,
                        now = state.now,
                        categoryName = categoryNames[memory.categoryId],
                        onClick = { onOpenDetail(memory.id) },
                        filesDirPath = filesDir,
                        modifier = Modifier.padding(
                            start = Spacing.page,
                            end = Spacing.page,
                            bottom = Spacing.item,
                        ),
                    )
                }
            }
        }
    }

    if (showQuickAdd) {
        QuickAddSheet(
            categories = state.categories,
            initialCategoryId = state.defaultCategoryId,
            initialExpiry = state.defaultExpiry,
            onDismiss = { showQuickAdd = false },
            onSave = { content, categoryId, expiry ->
                showQuickAdd = false
                viewModel.saveQuick(content, categoryId, expiry)
            },
        )
    }
}

@Composable
private fun HomeHeader(
    greeting: Greeting,
    todayLabel: String,
    activeCount: Int,
    onOpenSettings: () -> Unit,
) {
    val colors = MomentTheme.colors
    val greetingText = when (greeting) {
        Greeting.MORNING -> stringResource(R.string.greeting_morning)
        Greeting.NOON -> stringResource(R.string.greeting_noon)
        Greeting.AFTERNOON -> stringResource(R.string.greeting_afternoon)
        Greeting.EVENING -> stringResource(R.string.greeting_evening)
    }
    val countText = if (activeCount == 0) {
        stringResource(R.string.home_active_count_empty)
    } else {
        stringResource(R.string.home_active_count, activeCount)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = Spacing.page),
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.brand_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$greetingText · $todayLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.home_settings),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = countText,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textTertiary,
        )
    }
}

@Composable
private fun QuickCaptureButton(onClick: () -> Unit) {
    val colors = MomentTheme.colors
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.page)
            .padding(top = Spacing.lg)
            .height(56.dp),
        shape = RoundedCornerShape(Radius.field),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.home_quick_add),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun CategoryFilterRow(
    categories: List<Category>,
    selectedCategoryId: String?,
    onSelect: (String?) -> Unit,
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.lg),
        contentPadding = PaddingValues(horizontal = Spacing.page),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            CategoryChip(
                text = stringResource(R.string.home_category_all),
                selected = selectedCategoryId == null,
                onClick = { onSelect(null) },
            )
        }
        items(items = categories, key = { it.id }) { category ->
            CategoryChip(
                text = category.name,
                selected = selectedCategoryId == category.id,
                onClick = { onSelect(category.id) },
            )
        }
    }
}

@Composable
private fun HomeEmpty(filtering: Boolean, onCreate: () -> Unit) {
    if (filtering) {
        EmptyState(
            title = stringResource(R.string.home_filter_empty_title),
            description = stringResource(R.string.home_filter_empty_desc),
            modifier = Modifier.padding(vertical = 56.dp),
        )
    } else {
        EmptyState(
            title = stringResource(R.string.home_empty_title),
            description = stringResource(R.string.home_empty_desc),
            actionLabel = stringResource(R.string.home_empty_action),
            onAction = onCreate,
            modifier = Modifier.padding(vertical = 48.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAddSheet(
    categories: List<Category>,
    initialCategoryId: String,
    initialExpiry: ExpiryOption,
    onDismiss: () -> Unit,
    onSave: (content: String, categoryId: String, expiry: ExpiryOption) -> Unit,
) {
    val colors = MomentTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var content by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable {
        mutableStateOf(
            if (categories.any { it.id == initialCategoryId }) {
                initialCategoryId
            } else {
                Category.FALLBACK_ID
            },
        )
    }
    var expiry by rememberSaveable { mutableStateOf(initialExpiry) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.page)
                .navigationBarsPadding(),
        ) {
            Text(
                text = stringResource(R.string.quick_add_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 112.dp),
                placeholder = {
                    Text(
                        text = stringResource(R.string.quick_add_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textTertiary,
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = RoundedCornerShape(Radius.field),
            )

            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.quick_add_category),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = categories, key = { it.id }) { category ->
                    CategoryChip(
                        text = category.name,
                        selected = categoryId == category.id,
                        onClick = { categoryId = category.id },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.quick_add_expiry),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = ExpiryOption.PRESETS, key = { it.name }) { option ->
                    CategoryChip(
                        text = expiryLabel(option),
                        selected = expiry == option,
                        onClick = { expiry = option },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { onSave(content.trim(), categoryId, expiry) },
                enabled = content.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(Radius.button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
            ) {
                Text(
                    text = stringResource(R.string.quick_add_save),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun expiryLabel(option: ExpiryOption): String = when (option) {
    ExpiryOption.HOUR_1 -> stringResource(R.string.expiry_h1)
    ExpiryOption.HOUR_6 -> stringResource(R.string.expiry_h6)
    ExpiryOption.HOUR_12 -> stringResource(R.string.expiry_h12)
    ExpiryOption.DAY_1 -> stringResource(R.string.expiry_d1)
    ExpiryOption.DAY_3 -> stringResource(R.string.expiry_d3)
    ExpiryOption.DAY_7 -> stringResource(R.string.expiry_d7)
    ExpiryOption.DAY_30 -> stringResource(R.string.expiry_d30)
    ExpiryOption.FOREVER -> stringResource(R.string.expiry_forever)
    ExpiryOption.CUSTOM -> stringResource(R.string.expiry_custom)
}
