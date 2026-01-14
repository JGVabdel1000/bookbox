package he2b.be.letterbox.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Results : Screen("results")
    object Collection : Screen("collection")
    object Settings : Screen("settings")
    object Detail : Screen("detail")
    object Scan : Screen("scan")
}

