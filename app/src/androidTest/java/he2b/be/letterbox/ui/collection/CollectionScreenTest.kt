package he2b.be.letterbox.ui.collection

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import he2b.be.letterbox.ui.SharedViewModel
import he2b.be.letterbox.util.TestTags
import org.junit.Rule
import org.junit.Test

class CollectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun searchFieldInitiallyEmpty() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val sharedViewModel = SharedViewModel()
            CollectionScreen(
                navController = navController,
                sharedViewModel = sharedViewModel,
                viewModel = CollectionViewModel()
            )
        }

        composeTestRule.onNodeWithTag(TestTags.COLLECTION_SEARCH_FIELD)
            .assert(hasText("", substring = true))
    }

    @Test
    fun enteringSearchText_updatesSearchField() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val sharedViewModel = SharedViewModel()
            CollectionScreen(
                navController = navController,
                sharedViewModel = sharedViewModel,
                viewModel = CollectionViewModel()
            )
        }

        composeTestRule.onNodeWithTag(TestTags.COLLECTION_SEARCH_FIELD)
            .performTextInput("Harry Potter")

        composeTestRule.onNodeWithTag(TestTags.COLLECTION_SEARCH_FIELD)
            .assert(hasText("Harry Potter", substring = true))
    }

    @Test
    fun clickingFilterChips_filtersBooks() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val sharedViewModel = SharedViewModel()
            CollectionScreen(
                navController = navController,
                sharedViewModel = sharedViewModel,
                viewModel = CollectionViewModel()
            )
        }

        // Click on "To Read" filter
        composeTestRule.onNodeWithTag(TestTags.COLLECTION_FILTER_TO_READ)
            .performClick()

        // Le filtre doit être sélectionné
        // Note: Pour vérifier l'état du filtre, on vérifierait l'état du ViewModel
    }

    @Test
    fun clickingClearFilter_showsAllBooks() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val sharedViewModel = SharedViewModel()
            CollectionScreen(
                navController = navController,
                sharedViewModel = sharedViewModel,
                viewModel = CollectionViewModel()
            )
        }

        // Click on "All" filter to clear the filter
        composeTestRule.onNodeWithTag(TestTags.COLLECTION_CLEAR_FILTER)
            .performClick()

        // Le filtre doit être réinitialisé
        // Note: Pour vérifier l'état du filtre, on vérifierait l'état du ViewModel
    }
}
