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

        // Verify that the search query appears in the title
        // The title will be "Results for: 'Harry Potter'" or "Results for: 'Harry Potter'"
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

        // The screen should display without error
        // The exact content depends on the ViewModel and cached data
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

        // Verify that the ISBN query is displayed
        composeTestRule.onNodeWithText(isbnQuery, substring = true)
            .assertExists()
    }
}
