package he2b.be.letterbox.ui.collection

import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.ReadingStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour CollectionViewModel
 * 
 * Ces tests vérifient toutes les méthodes du ViewModel et leurs effets sur l'état réel
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class CollectionViewModelTest {

    private lateinit var viewModel: CollectionViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CollectionViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Injecte un état dans le ViewModel en accédant au MutableStateFlow privé via réflexion.
     * Évite d'exposer _uiState côté production.
     */
    private fun setState(state: CollectionUiState) {
        val field = CollectionViewModel::class.java.getDeclaredField("_uiState")
        field.isAccessible = true
        val mutableState = field.get(viewModel) as kotlinx.coroutines.flow.MutableStateFlow<CollectionUiState>
        mutableState.value = state
    }

    // Helper pour créer des livres de test
    private fun createTestBook(
        id: String,
        title: String,
        authors: List<String>? = null,
        status: ReadingStatus = ReadingStatus.TO_READ,
        isbn: String? = null
    ): Book {
        return Book(
            id = id,
            title = title,
            authors = authors,
            isbn = isbn,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = status
        )
    }

    @Test
    fun `initial state is correct`() {
        val state = viewModel.uiState.value
        
        assertTrue(state.books.isEmpty())
        assertTrue(state.allBooks.isEmpty())
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("", state.searchQuery)
        assertNull(state.selectedStatusFilter)
    }

    @Test
    fun `updateSearchQuery updates search query and filters books`() = runTest {
        // Préparation: créer une liste de livres
        val books = listOf(
            createTestBook("1", "Harry Potter"),
            createTestBook("2", "Lord of the Rings"),
            createTestBook("3", "Harry Potter 2")
        )
        
        // Mettre en place l'état initial avec tous les livres
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books))
        
        val query = "Harry"
        viewModel.updateSearchQuery(query)
        
        assertEquals(query, viewModel.uiState.value.searchQuery)
        // Les livres filtrés devraient contenir seulement ceux avec "Harry"
        val filtered = viewModel.uiState.value.books
        assertEquals(2, filtered.size)
        assertTrue(filtered.all { it.title.contains("Harry", ignoreCase = true) })
    }

    @Test
    fun `updateSearchQuery with empty string returns all books`() = runTest {
        val books = listOf(
            createTestBook("1", "Book 1"),
            createTestBook("2", "Book 2"),
            createTestBook("3", "Book 3")
        )
        
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books, searchQuery = "test"))
        
        viewModel.updateSearchQuery("")
        
        assertEquals("", viewModel.uiState.value.searchQuery)
        assertEquals(3, viewModel.uiState.value.books.size)
    }

    @Test
    fun `setStatusFilter filters books by reading status`() = runTest {
        val books = listOf(
            createTestBook("1", "Book 1", status = ReadingStatus.TO_READ),
            createTestBook("2", "Book 2", status = ReadingStatus.READING),
            createTestBook("3", "Book 3", status = ReadingStatus.FINISHED),
            createTestBook("4", "Book 4", status = ReadingStatus.TO_READ)
        )
        
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books))
        
        viewModel.setStatusFilter(ReadingStatus.TO_READ)
        
        assertEquals(ReadingStatus.TO_READ, viewModel.uiState.value.selectedStatusFilter)
        val filtered = viewModel.uiState.value.books
        assertEquals(2, filtered.size)
        assertTrue(filtered.all { it.status == ReadingStatus.TO_READ })
    }

    @Test
    fun `setStatusFilter with null shows all books`() = runTest {
        val books = listOf(
            createTestBook("1", "Book 1", status = ReadingStatus.TO_READ),
            createTestBook("2", "Book 2", status = ReadingStatus.READING),
            createTestBook("3", "Book 3", status = ReadingStatus.FINISHED)
        )
        
        viewModel = CollectionViewModel()
        setState(
            viewModel.uiState.value.copy(
                allBooks = books,
                books = books.filter { it.status == ReadingStatus.READING },
                selectedStatusFilter = ReadingStatus.READING
            )
        )
        
        viewModel.setStatusFilter(null)
        
        assertNull(viewModel.uiState.value.selectedStatusFilter)
        assertEquals(3, viewModel.uiState.value.books.size)
    }

    @Test
    fun `combined filters work together - title and status`() = runTest {
        val books = listOf(
            createTestBook("1", "Harry Potter", status = ReadingStatus.READING),
            createTestBook("2", "Harry Potter 2", status = ReadingStatus.TO_READ),
            createTestBook("3", "Lord of the Rings", status = ReadingStatus.READING)
        )
        
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books))
        
        viewModel.setStatusFilter(ReadingStatus.READING)
        viewModel.updateSearchQuery("Harry")
        
        val filtered = viewModel.uiState.value.books
        assertEquals(1, filtered.size)
        assertEquals("Harry Potter", filtered[0].title)
        assertEquals(ReadingStatus.READING, filtered[0].status)
    }

    @Test
    fun `search filters by author case insensitive`() = runTest {
        val books = listOf(
            createTestBook("1", "Book 1", authors = listOf("J.K. Rowling")),
            createTestBook("2", "Book 2", authors = listOf("Tolkien")),
            createTestBook("3", "Book 3", authors = listOf("J.K. Rowling"))
        )
        
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books))
        
        viewModel.updateSearchQuery("rowling")
        
        val filtered = viewModel.uiState.value.books
        assertEquals(2, filtered.size)
        assertTrue(filtered.all { it.authors?.any { author -> author.lowercase().contains("rowling") } == true })
    }

    @Test
    fun `search filters by ISBN`() = runTest {
        val books = listOf(
            createTestBook("1", "Book 1", isbn = "1234567890"),
            createTestBook("2", "Book 2", isbn = "0987654321"),
            createTestBook("3", "Book 3", isbn = "1234567891")
        )
        
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books))
        
        viewModel.updateSearchQuery("123456")
        
        val filtered = viewModel.uiState.value.books
        assertEquals(2, filtered.size)
        assertTrue(filtered.all { it.isbn?.contains("123456") == true })
    }

    @Test
    fun `empty search returns all books`() = runTest {
        val books = listOf(
            createTestBook("1", "Book 1"),
            createTestBook("2", "Book 2"),
            createTestBook("3", "Book 3")
        )
        
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books))
        
        viewModel.updateSearchQuery("")
        
        val filtered = viewModel.uiState.value.books
        assertEquals(3, filtered.size)
    }

    @Test
    fun `search with no matches returns empty list`() = runTest {
        val books = listOf(
            createTestBook("1", "Book 1"),
            createTestBook("2", "Book 2")
        )
        
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books))
        
        viewModel.updateSearchQuery("nonexistent")
        
        val filtered = viewModel.uiState.value.books
        assertTrue(filtered.isEmpty())
    }

    @Test
    fun `filter by all reading statuses works`() = runTest {
        val books = listOf(
            createTestBook("1", "Book 1", status = ReadingStatus.TO_READ),
            createTestBook("2", "Book 2", status = ReadingStatus.READING),
            createTestBook("3", "Book 3", status = ReadingStatus.FINISHED)
        )
        
        viewModel = CollectionViewModel()
        setState(viewModel.uiState.value.copy(allBooks = books, books = books))
        
        ReadingStatus.values().forEach { status ->
            viewModel.setStatusFilter(status)
            val filtered = viewModel.uiState.value.books
            assertEquals(1, filtered.size)
            assertEquals(status, filtered[0].status)
        }
    }

    @Test
    fun `clearAllFilters shows all books`() = runTest {
        val books = listOf(
            createTestBook("1", "Harry Potter", status = ReadingStatus.READING),
            createTestBook("2", "Harry Potter 2", status = ReadingStatus.TO_READ),
            createTestBook("3", "Lord of the Rings", status = ReadingStatus.READING)
        )
        
        viewModel = CollectionViewModel()
        val filtered = books.filter {
            it.title.lowercase().contains("harry") && it.status == ReadingStatus.READING
        }
        setState(
            viewModel.uiState.value.copy(
                allBooks = books,
                books = filtered,
                searchQuery = "Harry",
                selectedStatusFilter = ReadingStatus.READING
            )
        )
        
        // Clearer les filtres
        viewModel.updateSearchQuery("")
        viewModel.setStatusFilter(null)
        
        assertEquals("", viewModel.uiState.value.searchQuery)
        assertNull(viewModel.uiState.value.selectedStatusFilter)
        assertEquals(3, viewModel.uiState.value.books.size)
    }
}

