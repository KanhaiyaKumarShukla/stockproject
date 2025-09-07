package com.example.stockplatform.ui.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.stockplatform.ui.screens.dialog.AddToWatchlistDialog
import com.example.stockplatform.ui.screens.home.HomeScreen
import com.example.stockplatform.ui.screens.product.ProductScreen
import com.example.stockplatform.ui.screens.search.SearchScreen
import com.example.stockplatform.ui.screens.viewall.ViewAllScreen
import com.example.stockplatform.ui.screens.watchlist.WatchlistDetailScreen
import com.example.stockplatform.ui.screens.watchlist.WatchlistScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "main" // Changed from "home" to "main"
    ) {
        // Main screen with bottom navigation
        composable("main") {
            HomeScreen(navController = navController)
        }

        // Product detail screen
        composable(
            route = "product/{symbol}",
            arguments = listOf(navArgument("symbol") { type = NavType.StringType })
        ) { backStackEntry ->
            val symbol = backStackEntry.arguments?.getString("symbol") ?: ""
            ProductScreen(symbol = symbol, navController = navController)
        }

        // View All screen for different sections
        composable(
            route = "viewAll/{section}",
            arguments = listOf(navArgument("section") { type = NavType.StringType })
        ) { backStackEntry ->
            val section = backStackEntry.arguments?.getString("section") ?: ""
            ViewAllScreen(section = section, navController = navController)
        }


        composable("watchlist") {
            WatchlistScreen(navController = navController)
        }
        composable("watchlist/{watchlistId}") { backStackEntry ->
            val watchlistId = backStackEntry.arguments?.getString("watchlistId")?.toLongOrNull() ?: 0L
            WatchlistDetailScreen(watchlistId = watchlistId, navController = navController)
        }
        composable("search") {
            SearchScreen(navController = navController)
        }
    }
}