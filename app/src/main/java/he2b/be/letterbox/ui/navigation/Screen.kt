package he2b.be.letterbox.ui.navigation

/**
 * Sealed class defining all navigation routes in the application.
 * Each subclass represents a unique screen/destination.
 * Routes: home, results, collection, settings, detail, scan
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Results : Screen("results")
    object Collection : Screen("collection")
    object Settings : Screen("settings")
    object Detail : Screen("detail")
    object Scan : Screen("scan")
}

