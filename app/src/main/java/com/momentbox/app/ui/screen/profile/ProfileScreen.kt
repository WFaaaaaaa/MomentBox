package com.momentbox.app.ui.screen.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentbox.app.BuildConfig
import com.momentbox.app.R
import com.momentbox.app.domain.model.ThemeMode
import com.momentbox.app.ui.component.CategoryChip
import com.momentbox.app.ui.component.SectionHeader
import com.momentbox.app.ui.navigation.MomentBottomBar
import com.momentbox.app.ui.navigation.Routes
import com.momentbox.app.ui.theme.MomentTheme
import com.momentbox.app.ui.theme.Radius
import com.momentbox.app.ui.theme.Spacing

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onSelectTab: (String) -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val colors = MomentTheme.colors
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            val text = when (message) {
                ProfileMessage.Seeded -> context.getString(R.string.profile_seed_done)
                ProfileMessage.Cleared -> context.getString(R.string.profile_seed_cleared)
                ProfileMessage.Failed -> context.getString(R.string.quick_add_failed)
            }
            snackbarHostState.showSnackbar(text)
        }
    }

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { MomentBottomBar(currentRoute = Routes.PROFILE, onSelect = onSelectTab) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.page),
        ) {
            Spacer(Modifier.height(Spacing.lg))
            Column(modifier = Modifier.statusBarsPadding()) {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.textPrimary,
                )
            }

            Spacer(Modifier.height(Spacing.section))
            SectionHeader(title = stringResource(R.string.profile_section_appearance))
            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryChip(
                    text = stringResource(R.string.profile_theme_system),
                    selected = settings.themeMode == ThemeMode.SYSTEM,
                    onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                )
                CategoryChip(
                    text = stringResource(R.string.profile_theme_light),
                    selected = settings.themeMode == ThemeMode.LIGHT,
                    onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                )
                CategoryChip(
                    text = stringResource(R.string.profile_theme_dark),
                    selected = settings.themeMode == ThemeMode.DARK,
                    onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                )
            }

            Spacer(Modifier.height(Spacing.section))
            SectionHeader(title = stringResource(R.string.profile_section_about))
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = stringResource(R.string.profile_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.profile_local_only),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textTertiary,
            )

            if (BuildConfig.DEBUG) {
                Spacer(Modifier.height(Spacing.section))
                HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                Spacer(Modifier.height(Spacing.lg))
                SectionHeader(title = stringResource(R.string.profile_section_debug))
                Spacer(Modifier.height(Spacing.md))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = viewModel::seedDemoData,
                        shape = RoundedCornerShape(Radius.button),
                    ) {
                        Text(
                            text = stringResource(R.string.profile_seed_demo),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                        )
                    }
                    OutlinedButton(
                        onClick = viewModel::clearAll,
                        shape = RoundedCornerShape(Radius.button),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.dangerText,
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.profile_clear_all),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}
