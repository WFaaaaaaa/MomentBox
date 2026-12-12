package com.momentbox.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.momentbox.app.R
import com.momentbox.app.ui.theme.MomentTheme

private data class TabItem(
    val route: String,
    val icon: ImageVector,
    val labelRes: Int,
)

private val tabs = listOf(
    TabItem(Routes.HOME, Icons.Filled.Home, R.string.nav_home),
    TabItem(Routes.TIMELINE, Icons.Filled.DateRange, R.string.nav_timeline),
    TabItem(Routes.SEARCH, Icons.Filled.Search, R.string.nav_search),
    TabItem(Routes.PROFILE, Icons.Filled.Person, R.string.nav_profile),
)

/**
 * 底部导航。
 *
 * 选中态用极浅的品牌色胶囊做指示器（M3 默认），底色与页面同色，
 * 顶部加一条 1dp 发丝线代替阴影 —— 避免"浮起来的黑边"。
 */
@Composable
fun MomentBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit,
) {
    val colors = MomentTheme.colors
    Column {
        HorizontalDivider(thickness = 1.dp, color = colors.hairline)
        NavigationBar(
            containerColor = colors.surface,
            tonalElevation = 0.dp,
        ) {
            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = currentRoute == tab.route,
                    onClick = { if (currentRoute != tab.route) onSelect(tab.route) },
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.onPrimaryContainer,
                        selectedTextColor = colors.onPrimaryContainer,
                        indicatorColor = colors.primaryContainer,
                        unselectedIconColor = colors.textTertiary,
                        unselectedTextColor = colors.textTertiary,
                    ),
                )
            }
        }
    }
}
