package com.example.weblocklite.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weblocklite.ui.screens.HomeScreen
import com.example.weblocklite.ui.screens.SearchScreen
import com.example.weblocklite.ui.screens.SettingsScreen
import com.example.weblocklite.ui.screens.SiteDetailScreen
import com.example.weblocklite.ui.screens.SiteFormScreen
import com.example.weblocklite.ui.screens.StatsScreen

// Navigation = the screen flow diagram from Assignment 1
// - Bottom tab bar: Home, Search, Stats, Settings
// - Stack screens: Site Detail and Add/Edit Site
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Tap on a bottom tab
    val onTabClick: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val openDetail: (Int) -> Unit = { id -> navController.navigate(Routes.detail(id)) }
    val goBack: () -> Unit = { navController.popBackStack() }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,   // start screen
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onTabClick = onTabClick,
                onSiteClick = openDetail,                                   // tap a site card
                onAddClick = { navController.navigate(Routes.form(-1)) }    // tap + button
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onTabClick = onTabClick,
                onSiteClick = openDetail                                    // tap a result
            )
        }
        composable(Routes.STATS) {
            StatsScreen(onTabClick = onTabClick)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onTabClick = onTabClick)
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: -1
            SiteDetailScreen(
                siteId = id,
                onBack = goBack,                                            // tap Back / Delete
                onEdit = { navController.navigate(Routes.form(id)) }        // tap Edit
            )
        }
        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: -1
            SiteFormScreen(
                siteId = id,
                onBack = goBack                                             // tap Save / Back
            )
        }
    }
}
