package com.momentbox.app.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.momentbox.app.R
import com.momentbox.app.di.ServiceLocator
import com.momentbox.app.di.viewModelFactoryFor
import com.momentbox.app.ui.screen.detail.DetailScreen
import com.momentbox.app.ui.screen.detail.DetailViewModel
import com.momentbox.app.ui.screen.home.HomeScreen
import com.momentbox.app.ui.screen.home.HomeViewModel
import com.momentbox.app.ui.screen.placeholder.PlaceholderTabScreen
import com.momentbox.app.ui.screen.profile.ProfileScreen
import com.momentbox.app.ui.screen.profile.ProfileViewModel

/** 页面转场：进入 260ms 右滑淡入，返回 200ms 反向。克制、只表达空间关系。 */
private const val TRANSITION_MS = 260
private const val POP_MS = 200

@Composable
fun MomentBoxNavHost(locator: ServiceLocator) {
    val navController = rememberNavController()

    val onSelectTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { full -> full / 8 },
                animationSpec = tween(TRANSITION_MS, easing = FastOutSlowInEasing),
            ) + fadeIn(tween(TRANSITION_MS))
        },
        exitTransition = { fadeOut(tween(POP_MS)) },
        popEnterTransition = { fadeIn(tween(POP_MS)) },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { full -> full / 8 },
                animationSpec = tween(POP_MS, easing = FastOutSlowInEasing),
            ) + fadeOut(tween(POP_MS))
        },
    ) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(
                factory = viewModelFactoryFor {
                    HomeViewModel(
                        memoryRepository = locator.memoryRepository,
                        categoryRepository = locator.categoryRepository,
                        settingsRepository = locator.settingsRepository,
                        createMemory = locator.createMemoryUseCase,
                        archiveExpired = locator.archiveExpiredUseCase,
                        clock = locator.clock,
                    )
                },
            )
            HomeScreen(
                viewModel = viewModel,
                onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                onOpenSettings = { onSelectTab(Routes.PROFILE) },
                onSelectTab = onSelectTab,
            )
        }

        composable(Routes.TIMELINE) {
            PlaceholderTabScreen(
                route = Routes.TIMELINE,
                title = stringResource(R.string.placeholder_timeline_title),
                description = stringResource(R.string.placeholder_timeline_desc),
                onSelectTab = onSelectTab,
            )
        }

        composable(Routes.SEARCH) {
            PlaceholderTabScreen(
                route = Routes.SEARCH,
                title = stringResource(R.string.placeholder_search_title),
                description = stringResource(R.string.placeholder_search_desc),
                onSelectTab = onSelectTab,
            )
        }

        composable(Routes.PROFILE) {
            val viewModel: ProfileViewModel = viewModel(
                factory = viewModelFactoryFor {
                    ProfileViewModel(
                        settingsRepository = locator.settingsRepository,
                        memoryRepository = locator.memoryRepository,
                        categoryRepository = locator.categoryRepository,
                        clock = locator.clock,
                    )
                },
            )
            ProfileScreen(viewModel = viewModel, onSelectTab = onSelectTab)
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_MEMORY_ID) { type = NavType.StringType }),
        ) { entry ->
            val memoryId = entry.arguments?.getString(Routes.ARG_MEMORY_ID).orEmpty()
            val viewModel: DetailViewModel = viewModel(
                factory = viewModelFactoryFor {
                    DetailViewModel(
                        memoryId = memoryId,
                        memoryRepository = locator.memoryRepository,
                        categoryRepository = locator.categoryRepository,
                        clock = locator.clock,
                    )
                },
            )
            DetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
