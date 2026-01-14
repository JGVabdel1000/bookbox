package he2b.be.letterbox.ui.home

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import he2b.be.letterbox.util.TestTags
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun enteringSearchText_updatesSearchField() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            HomeScreen(navController = navController, viewModel = HomeViewModel())
        }

        composeTestRule.onNodeWithTag(TestTags.HOME_SEARCH_FIELD)
            .performTextInput("Harry Potter")

        composeTestRule.onNodeWithTag(TestTags.HOME_SEARCH_FIELD)
            .assert(hasText("Harry Potter", substring = true))
    }

    @Test
    fun emptySearchField_initiallyClear() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            HomeScreen(navController = navController, viewModel = HomeViewModel())
        }

        composeTestRule.onNodeWithTag(TestTags.HOME_SEARCH_FIELD)
            .assert(hasText("", substring = true))
    }
}
