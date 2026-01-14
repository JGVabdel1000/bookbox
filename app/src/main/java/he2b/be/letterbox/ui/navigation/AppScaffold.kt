package he2b.be.letterbox.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun AppScaffold(navController: NavHostController) {

    val currentRoute = navController
        .currentBackStackEntryAsState()
        .value?.destination?.route

    val bottomBarRoutes = listOf(
        Screen.Home.route,
        Screen.Collection.route,
        Screen.Scan.route
    )

    // On n'affiche la flèche retour que si on n'est pas sur un onglet racine
    val canNavigateBack = currentRoute !in bottomBarRoutes && navController.previousBackStackEntry != null

    Scaffold(
        topBar = {
            TopBar(
                navController = navController,
                canNavigateBack = canNavigateBack,
                onNavigateUp = { navController.navigateUp() }
            )
        },
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                BottomNavBar(navController)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            AppNavHost(navController)
        }
    }
}
