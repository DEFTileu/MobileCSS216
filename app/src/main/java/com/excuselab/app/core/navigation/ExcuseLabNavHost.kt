package com.excuselab.app.core.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.excuselab.app.feature.camera.CameraScreen
import com.excuselab.app.feature.category.CategoryScreen
import com.excuselab.app.feature.favorites.FavoritesScreen
import com.excuselab.app.feature.generator.GeneratorScreen
import com.excuselab.app.feature.history.ExcuseDetailScreen
import com.excuselab.app.feature.history.HistoryScreen
import com.excuselab.app.feature.home.HomeScreen
import com.excuselab.app.feature.settings.SettingsScreen


@Composable
fun ExcuseLabNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val back: () -> Unit = {
        if (navController.currentBackStackEntry?.lifecycle?.currentState?.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED) == true) {
            navController.popBackStack()
        }
    }
    val goHome: () -> Unit = { navController.popBackStack(Destinations.HOME, inclusive = false) }

    NavHost(
        navController = navController,
        startDestination = Destinations.HOME,
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        composable(Destinations.HOME) {
            HomeScreen(
                onCategoryClick = { navController.navigate(Destinations.category(it.id)) },
                onSurprise = { category, tone, absurdity ->
                    navController.navigate(Destinations.generator(category.id, tone, absurdity))
                },
                onExcuseClick = { navController.navigate(Destinations.excuseDetail(it)) },
                onFavoritesClick = { navController.navigate(Destinations.FAVORITES) { launchSingleTop = true } },
                onHistoryClick = { navController.navigate(Destinations.HISTORY) { launchSingleTop = true } },
                onSettingsClick = { navController.navigate(Destinations.SETTINGS) { launchSingleTop = true } },
                onCameraClick = { navController.navigate(Destinations.CAMERA) { launchSingleTop = true } },
            )
        }
        composable(
            Destinations.CATEGORY,
            arguments = listOf(navArgument(Destinations.ARG_CATEGORY_ID) { type = NavType.StringType }),
        ) {
            CategoryScreen(onBack = back, onGenerate = { route -> navController.navigate(route) })
        }
        composable(
            Destinations.GENERATOR,
            arguments = listOf(
                navArgument(Destinations.ARG_CATEGORY_ID) { type = NavType.StringType },
                navArgument(Destinations.ARG_TONE) { type = NavType.StringType },
                navArgument(Destinations.ARG_ABSURDITY) { type = NavType.IntType },
            ),
        ) {
            GeneratorScreen(onBack = back)
        }
        composable(Destinations.FAVORITES) {
            FavoritesScreen(
                onBack = back,
                onOpenExcuse = { navController.navigate(Destinations.excuseDetail(it)) },
                onStartGenerating = goHome,
            )
        }
        composable(Destinations.HISTORY) {
            HistoryScreen(
                onBack = back,
                onOpenExcuse = { navController.navigate(Destinations.excuseDetail(it)) },
                onStartGenerating = goHome,
            )
        }
        composable(
            Destinations.EXCUSE_DETAIL,
            arguments = listOf(navArgument(Destinations.ARG_EXCUSE_ID) { type = NavType.LongType }),
        ) {
            ExcuseDetailScreen(
                onBack = back,
                onOpenCategory = { navController.navigate(Destinations.category(it)) },
            )
        }
        composable(Destinations.SETTINGS) {
            SettingsScreen(onBack = back)
        }
        composable(Destinations.CAMERA) {
            CameraScreen(onBack = back)
        }
    }
}
