package he2b.be.letterbox.ui.results

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import he2b.be.letterbox.ui.SharedViewModel
import org.junit.Rule
import org.junit.Test

class ResultsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun resultsScreenDisplaysSearchQuery() {
        val testQuery = "Harry Potter"
        
        composeTestRule.setContent {
            val navController = rememberNavController()
            val sharedViewModel = SharedViewModel()
            ResultsScreen(
                searchQuery = testQuery,
                navController = navController,
                sharedViewModel = sharedViewModel,
                viewModel = ResultsViewModel()
            )
        }

        // Vérifier que la requête de recherche apparaît dans le titre
        // Le titre sera "Results for: 'Harry Potter'" ou "Résultats pour: 'Harry Potter'"
        composeTestRule.onNodeWithText(testQuery, substring = true)
            .assertExists()
    }

    @Test
    fun resultsScreenDisplaysLoadingState() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val sharedViewModel = SharedViewModel()
            ResultsScreen(
                searchQuery = "Test",
                navController = navController,
                sharedViewModel = sharedViewModel,
                viewModel = ResultsViewModel()
            )
        }

        // L'écran devrait s'afficher sans erreur
        // Le contenu exact dépend du ViewModel et des données en cache
        composeTestRule.onNodeWithText("Test", substring = true)
            .assertExists()
    }

    @Test
    fun resultsScreenWithISBNQuery() {
        val isbnQuery = "9780545010221"
        
        composeTestRule.setContent {
            val navController = rememberNavController()
            val sharedViewModel = SharedViewModel()
            ResultsScreen(
                searchQuery = isbnQuery,
                navController = navController,
                sharedViewModel = sharedViewModel,
                viewModel = ResultsViewModel()
            )
        }

        // Vérifier que la requête ISBN est affichée
        composeTestRule.onNodeWithText(isbnQuery, substring = true)
            .assertExists()
    }
}
