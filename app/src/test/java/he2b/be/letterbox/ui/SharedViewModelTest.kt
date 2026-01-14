package he2b.be.letterbox.ui

import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.ReadingStatus
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour SharedViewModel
 */
@RunWith(RobolectricTestRunner::class)
class SharedViewModelTest {

    private lateinit var viewModel: SharedViewModel

    @Before
    fun setup() {
        viewModel = SharedViewModel()
    }

    private fun createTestBook(id: String = "1", title: String = "Test Book"): Book {
        return Book(
            id = id,
            title = title,
            authors = listOf("Test Author"),
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )
    }

    @Test
    fun `test initial selected book is null`() {
        val selectedBook = viewModel.selectedBook.value
        
        assertNull(selectedBook)
    }

    @Test
    fun `test selectBook sets selected book`() {
        val book = createTestBook("1", "Harry Potter")
        
        viewModel.selectBook(book)
        val selectedBook = viewModel.selectedBook.value
        
        assertNotNull(selectedBook)
        assertEquals("1", selectedBook?.id)
        assertEquals("Harry Potter", selectedBook?.title)
    }

    @Test
    fun `test selectBook replaces previous selection`() {
        val book1 = createTestBook("1", "Book 1")
        val book2 = createTestBook("2", "Book 2")
        
        viewModel.selectBook(book1)
        assertEquals("1", viewModel.selectedBook.value?.id)
        
        viewModel.selectBook(book2)
        assertEquals("2", viewModel.selectedBook.value?.id)
        assertEquals("Book 2", viewModel.selectedBook.value?.title)
    }

    @Test
    fun `test clearSelectedBook sets selected book to null`() {
        val book = createTestBook()
        
        viewModel.selectBook(book)
        assertNotNull(viewModel.selectedBook.value)
        
        viewModel.clearSelectedBook()
        assertNull(viewModel.selectedBook.value)
    }

    @Test
    fun `test clearSelectedBook when no book selected`() {
        viewModel.clearSelectedBook()
        assertNull(viewModel.selectedBook.value)
    }

    @Test
    fun `test selectBook with different book properties`() {
        val book = createTestBook(
            id = "123",
            title = "The Lord of the Rings"
        )
        
        viewModel.selectBook(book)
        val selectedBook = viewModel.selectedBook.value
        
        assertNotNull(selectedBook)
        assertEquals("123", selectedBook?.id)
        assertEquals("The Lord of the Rings", selectedBook?.title)
    }
}

