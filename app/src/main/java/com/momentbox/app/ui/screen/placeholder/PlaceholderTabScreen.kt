package com.momentbox.app.ui.screen.placeholder

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.momentbox.app.ui.component.PlaceholderState
import com.momentbox.app.ui.navigation.MomentBottomBar
import com.momentbox.app.ui.theme.MomentTheme
import com.momentbox.app.ui.theme.Spacing

/**
 * 一级页占位。
 *
 * 时间线与搜索在第四阶段实现；这里保留真实的导航与空状态文案，
 * 不做"点了没反应"的假按钮。
 */
@Composable
fun PlaceholderTabScreen(
    route: String,
    title: String,
    description: String,
    onSelectTab: (String) -> Unit,
) {
    val colors = MomentTheme.colors
    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { MomentBottomBar(currentRoute = route, onSelect = onSelectTab) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.page),
        ) {
            Spacer(Modifier.height(Spacing.lg))
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary,
                modifier = Modifier.statusBarsPadding(),
            )
            Spacer(Modifier.height(Spacing.lg))
            PlaceholderState(title = title, description = description)
        }
    }
}
