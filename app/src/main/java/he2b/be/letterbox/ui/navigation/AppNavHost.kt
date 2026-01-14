package he2b.be.letterbox.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import he2b.be.letterbox.ui.SharedViewModel
import he2b.be.letterbox.ui.collection.CollectionScreen
import he2b.be.letterbox.ui.detail.DetailMode
import he2b.be.letterbox.ui.detail.DetailScreen
import he2b.be.letterbox.ui.home.HomeScreen
import he2b.be.letterbox.ui.results.ResultsScreen
import he2b.be.letterbox.ui.scan.ScanScreen
import he2b.be.letterbox.ui.settings.SettingsScreen

/**
 * Main navigation graph for the application.
 * Manages all screen transitions and navigation routes.
 * Uses Jetpack Navigation Compose for type-safe route handling.
 * 
 * Routes:
 * - Home: Search screen
 * - Results: Search results
 * - Collection: User's book collection
 * - Detail: Book details (can come from Results or Collection)
 * - Scan: Barcode scanner
 * - Settings: App preferences
 */
@Composable
fun AppNavHost(navController: NavHostController) {

    val sharedViewModel: SharedViewModel = viewModel()
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)

        }
        composable(
            route = "results/{searchQuery}",
            arguments = listOf(
                navArgument("searchQuery") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val searchQuery = backStackEntry.arguments?.getString("searchQuery") ?: ""
            ResultsScreen(searchQuery = searchQuery,navController = navController,sharedViewModel = sharedViewModel)
        }
        composable(Screen.Collection.route) {
            CollectionScreen(navController = navController, sharedViewModel = sharedViewModel)
        }
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
        composable(
            route = "detail/{source}",
            arguments = listOf(
                navArgument("source") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val source = backStackEntry.arguments?.getString("source") ?: "results"
            val mode = if (source == "collection") DetailMode.Collection else DetailMode.Results
            DetailScreen(sharedViewModel = sharedViewModel, mode = mode)
        }
        composable(Screen.Scan.route) {
            ScanScreen(navController = navController)
        }
    }
}
