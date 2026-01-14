package he2b.be.letterbox.ui.navigation

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import he2b.be.letterbox.R

/**
 * Bottom navigation bar composable.
 * Displays three main navigation tabs:
 * - Home (Search)
 * - Collection (User's books)
 * - Scan (Barcode scanner)
 * Automatically highlights current selected destination.
 */
@Composable
fun BottomNavBar(
    navController: NavHostController
) {
    val currentRoute = navController
        .currentBackStackEntryAsState()
        .value?.destination?.route
    
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    NavigationBar(
        modifier = if (isLandscape) {
            Modifier.height(56.dp)
        } else {
            Modifier
        }
    ) {
        NavigationBarItem(
            selected = currentRoute == Screen.Home.route,
            onClick = { navController.navigate(Screen.Home.route) },
            label = if (!isLandscape) {
                { Text(stringResource(R.string.nav_search)) }
            } else null,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.nav_search)
                )
            }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Collection.route,
            onClick = { navController.navigate(Screen.Collection.route) },
            label = if (!isLandscape) {
                { Text(stringResource(R.string.nav_collection)) }
            } else null,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.LibraryBooks,
                    contentDescription = stringResource(R.string.nav_collection)
                )
            }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Scan.route,
            onClick = { navController.navigate(Screen.Scan.route) },
            label = if (!isLandscape) {
                { Text(stringResource(R.string.nav_scan)) }
            } else null,
            icon = {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = stringResource(R.string.nav_scan)
                )
            }
        )
    }
}
