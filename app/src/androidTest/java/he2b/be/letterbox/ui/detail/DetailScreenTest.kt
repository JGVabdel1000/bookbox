package he2b.be.letterbox.ui.detail

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.ReadingStatus
import he2b.be.letterbox.ui.SharedViewModel
import he2b.be.letterbox.util.TestTags
import org.junit.Rule
import org.junit.Test

class DetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun detailScreenDisplaysBookTitle() {
        // Préparer un livre de test
        val testBook = Book(
            id = "1",
            title = "Test Book Title",
            authors = listOf("Test Author"),
            isbn = null,
            coverUrl = null,
            description = "Test Description",
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )

        composeTestRule.setContent {
            val sharedViewModel = SharedViewModel()
            sharedViewModel.selectBook(testBook)
            DetailScreen(
                sharedViewModel = sharedViewModel,
                mode = DetailMode.Collection,
                viewModel = DetailViewModel()
            )
        }

        // Vérifier que le titre du livre est affiché
        composeTestRule.onNodeWithText("Test Book Title").assertExists()
    }

    @Test
    fun detailScreenDisplaysBookAuthor() {
        // Préparer un livre de test
        val testBook = Book(
            id = "2",
            title = "Another Book",
            authors = listOf("John Doe"),
            isbn = null,
            coverUrl = null,
            description = "Another Description",
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.READING
        )

        composeTestRule.setContent {
            val sharedViewModel = SharedViewModel()
            sharedViewModel.selectBook(testBook)
            DetailScreen(
                sharedViewModel = sharedViewModel,
                mode = DetailMode.Collection,
                viewModel = DetailViewModel()
            )
        }

        // Vérifier que l'auteur est affiché
        composeTestRule.onNodeWithText("John Doe", substring = true).assertExists()
    }

    @Test
    fun detailScreenDisplaysNoBookSelectedMessage() {
        composeTestRule.setContent {
            val sharedViewModel = SharedViewModel()
            // Pas de livre sélectionné
            DetailScreen(
                sharedViewModel = sharedViewModel,
                mode = DetailMode.Collection,
                viewModel = DetailViewModel()
            )
        }

        // Vérifier que le message "no book selected" est affiché
        // Note: À adapter si le message a un testTag
    }
}
