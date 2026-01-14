package he2b.be.letterbox.ui.collection

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import he2b.be.letterbox.database.BookDatabase
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.BookRepository
import he2b.be.letterbox.model.ReadingStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import java.util.concurrent.TimeUnit

/**
 * Tests instrumentés pour CollectionViewModel
 * 
 * Ces tests utilisent la vraie base de données Room
 * pour tester les interactions entre le ViewModel et le Repository
 */
@RunWith(AndroidJUnit4::class)
class CollectionViewModelInstrumentedTest {

    private lateinit var viewModel: CollectionViewModel
    private lateinit var context: Context
    private lateinit var database: BookDatabase

    @Before
    fun setup() = runBlocking {
        context = ApplicationProvider.getApplicationContext()
        
        // Initialiser le Repository avec le contexte de test
        BookRepository.initDatabase(context)
        
        // Obtenir la référence à la base de données pour le nettoyage
        database = BookDatabase.getInstance(context)
        
        // Nettoyer la base de données avant chaque test
        clearDatabase()
        
        viewModel = CollectionViewModel()
    }

    @After
    fun tearDown() = runBlocking {
        // Nettoyer la base de données après chaque test
        clearDatabase()
    }
    
    private suspend fun clearDatabase() {
        // Supprimer tous les livres de la base de données
        val allBooks = BookRepository.getAllBooks().first()
        allBooks.forEach { book ->
            BookRepository.deleteBook(book)
        }
    }

    private suspend fun createTestBook(
        id: String,
        title: String,
        status: ReadingStatus = ReadingStatus.TO_READ,
        authors: List<String>? = listOf("Test Author")
    ): Book {
        val book = Book(
            id = id,
            title = title,
            authors = authors,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = status
        )
        // Insérer le livre directement (on est déjà dans un contexte coroutine)
        BookRepository.insertBook(book)
        
        // Attendre que le livre soit vraiment écrit en base
        // Bloquer jusqu'à ce que getAllBooks() retourne un livre avec cet ID
        delay(100) // Petit délai initial pour laisser le temps à Room d'écrire
        withTimeoutOrNull(5000) {
            BookRepository.getAllBooks().first { books ->
                books.any { it.id == id }
            }
        } ?: error("Timeout: Livre avec ID $id n'a pas été trouvé en base après insertion")
        
        return book
    }

    @Test
    fun testLoadCollectionLoadsBooksFromRepository() = runBlocking {
        // Préparer des données de test dans la base de données
        createTestBook("1", "Harry Potter", ReadingStatus.TO_READ)
        createTestBook("2", "Lord of the Rings", ReadingStatus.READING)
        delay(500)
        
        // Vérifier que les livres sont bien en base AVANT de charger
        val booksInDb = BookRepository.getAllBooks().first()
        assertEquals("Books not saved: ${booksInDb.size}", 2, booksInDb.size)
        
        // Charger la collection
        viewModel.loadCollection()
        
        // Attendre que le chargement soit terminé
        val state = viewModel.uiState.first { !it.isLoading && it.books.size == 2 }
        
        // Vérifier que les livres sont chargés
        assertEquals(2, state.allBooks.size)
        assertEquals(2, state.books.size)
        assertTrue(state.allBooks.any { it.id == "1" && it.title == "Harry Potter" })
        assertTrue(state.allBooks.any { it.id == "2" && it.title == "Lord of the Rings" })
        assertNull(state.errorMessage)
    }

    @Test
    fun testLoadCollectionWithEmptyDatabase() = runBlocking {
        viewModel.loadCollection()
        
        val state = viewModel.uiState.first { !it.isLoading }
        
        assertTrue(state.allBooks.isEmpty())
        assertTrue(state.books.isEmpty())
        assertNull(state.errorMessage)
    }

    @Test
    fun testFilterByStatusToRead() = runBlocking {
        // Préparer des données
        createTestBook("1", "Book 1", ReadingStatus.TO_READ)
        createTestBook("2", "Book 2", ReadingStatus.READING)
        createTestBook("3", "Book 3", ReadingStatus.TO_READ)
        delay(500)  // Attendre que Room persiste les données
        
        // Vérifier que les livres sont en base
        val booksInDb = BookRepository.getAllBooks().first()
        assertEquals("Books not saved: ${booksInDb.size}", 3, booksInDb.size)
        
        viewModel.loadCollection()
        val initialState = viewModel.uiState.first { !it.isLoading && it.books.size == 3 }
        assertEquals(3, initialState.books.size)
        
        // Filtrer par TO_READ
        viewModel.setStatusFilter(ReadingStatus.TO_READ)
        val filteredState = viewModel.uiState.first { it.selectedStatusFilter == ReadingStatus.TO_READ }
        
        assertEquals(2, filteredState.books.size)
        assertTrue(filteredState.books.all { it.status == ReadingStatus.TO_READ })
    }

    @Test
    fun testFilterByStatusReading() = runBlocking {
        createTestBook("1", "Book 1", ReadingStatus.TO_READ)
        createTestBook("2", "Book 2", ReadingStatus.READING)
        createTestBook("3", "Book 3", ReadingStatus.FINISHED)
        delay(500)
        
        // Vérifier que les livres sont en base
        val booksInDb = BookRepository.getAllBooks().first()
        assertEquals("Books not saved: ${booksInDb.size}", 3, booksInDb.size)
        
        viewModel.loadCollection()
        viewModel.uiState.first { !it.isLoading && it.books.size == 3 }
        
        viewModel.setStatusFilter(ReadingStatus.READING)
        val state = viewModel.uiState.first { it.selectedStatusFilter == ReadingStatus.READING }
        
        assertEquals(1, state.books.size)
        assertEquals("Book 2", state.books.first().title)
        assertEquals(ReadingStatus.READING, state.books.first().status)
    }

    @Test
    fun testFilterByStatusFinished() = runBlocking {
        createTestBook("1", "Book 1", ReadingStatus.TO_READ)
        createTestBook("2", "Book 2", ReadingStatus.FINISHED)
        createTestBook("3", "Book 3", ReadingStatus.FINISHED)
        delay(500)
        
        // Vérifier que les livres sont en base
        val booksInDb = BookRepository.getAllBooks().first()
        assertEquals("Books not saved: ${booksInDb.size}", 3, booksInDb.size)
        
        viewModel.loadCollection()
        viewModel.uiState.first { !it.isLoading && it.books.size == 3 }
        
        viewModel.setStatusFilter(ReadingStatus.FINISHED)
        val state = viewModel.uiState.first { it.selectedStatusFilter == ReadingStatus.FINISHED }
        
        assertEquals(2, state.books.size)
        assertTrue(state.books.all { it.status == ReadingStatus.FINISHED })
    }

    @Test
    fun testClearStatusFilterShowsAllBooks() = runBlocking {
        createTestBook("1", "Book 1", ReadingStatus.TO_READ)
        createTestBook("2", "Book 2", ReadingStatus.READING)
        delay(500)
        
        // Vérifier que les livres sont en base
        val booksInDb = BookRepository.getAllBooks().first()
        assertEquals("Books not saved: ${booksInDb.size}", 2, booksInDb.size)
        
        viewModel.loadCollection()
        viewModel.uiState.first { !it.isLoading && it.books.size == 2 }
        
        viewModel.setStatusFilter(ReadingStatus.TO_READ)
        var state = withTimeoutOrNull(5000) {
            viewModel.uiState.first { it.selectedStatusFilter == ReadingStatus.TO_READ }
        } ?: error("Timeout: selectedStatusFilter n'a pas changé à TO_READ")
        assertEquals(1, state.books.size)
        
        viewModel.setStatusFilter(null)
        state = withTimeoutOrNull(5000) {
            viewModel.uiState.first { it.selectedStatusFilter == null }
        } ?: error("Timeout: selectedStatusFilter n'a pas changé à null")
        assertEquals(2, state.books.size)
    }

    @Test
    fun testSearchByTitle() = runBlocking {
        createTestBook("1", "Harry Potter")
        createTestBook("2", "Lord of the Rings")
        createTestBook("3", "Harry Potter 2")
        delay(500)
        
        viewModel.loadCollection()
        viewModel.uiState.first { !it.isLoading && it.books.size == 3 }
        
        viewModel.updateSearchQuery("harry")
        val state = viewModel.uiState.first { it.searchQuery == "harry" }
        
        assertEquals(2, state.books.size)
        assertTrue(state.books.all { it.title.contains("Harry", ignoreCase = true) })
    }

    @Test
    fun testSearchByAuthor() = runBlocking {
        createTestBook("1", "Book 1", authors = listOf("J.K. Rowling"))
        createTestBook("2", "Book 2", authors = listOf("Tolkien"))
        createTestBook("3", "Book 3", authors = listOf("J.K. Rowling"))
        delay(500)
        
        // Vérifier que les livres sont en base
        val booksInDb = BookRepository.getAllBooks().first()
        assertEquals("Books not saved: ${booksInDb.size}", 3, booksInDb.size)
        
        viewModel.loadCollection()
        viewModel.uiState.first { !it.isLoading && it.books.size == 3 }
        
        viewModel.updateSearchQuery("rowling")
        val state = viewModel.uiState.first { it.searchQuery == "rowling" }
        
        assertEquals(2, state.books.size)
        assertTrue(state.books.all { it.authors?.any { auth -> auth.contains("Rowling", ignoreCase = true) } == true })
    }

    @Test
    fun testSearchCaseInsensitive() = runBlocking {
        createTestBook("1", "Harry Potter")
        createTestBook("2", "HARRY POTTER")
        delay(500)
        
        viewModel.loadCollection()
        viewModel.uiState.first { !it.isLoading && it.books.size == 2 }
        
        viewModel.updateSearchQuery("HARRY")
        val state = viewModel.uiState.first { it.searchQuery == "HARRY" }
        
        assertEquals(2, state.books.size)
    }

    @Test
    fun testSearchClearsWhenEmpty() = runBlocking {
        createTestBook("1", "Harry Potter")
        createTestBook("2", "Lord of the Rings")
        delay(500)
        
        viewModel.loadCollection()
        viewModel.uiState.first { !it.isLoading && it.books.size == 2 }
        
        viewModel.updateSearchQuery("harry")
        var state = viewModel.uiState.first { it.searchQuery == "harry" }
        assertEquals(1, state.books.size)
        
        viewModel.updateSearchQuery("")
        state = viewModel.uiState.first { it.searchQuery.isEmpty() }
        assertEquals(2, state.books.size)
    }

    @Test
    fun testCombinedFilterStatusAndSearch() = runBlocking {
        createTestBook("1", "Harry Potter 1", ReadingStatus.TO_READ)
        createTestBook("2", "Harry Potter 2", ReadingStatus.READING)
        createTestBook("3", "Lord of the Rings", ReadingStatus.TO_READ)
        createTestBook("4", "Harry Potter 3", ReadingStatus.TO_READ)
        delay(500)
        
        // Vérifier que les livres sont en base
        val booksInDb = BookRepository.getAllBooks().first()
        assertEquals("Books not saved: ${booksInDb.size}", 4, booksInDb.size)
        
        viewModel.loadCollection()
        viewModel.uiState.first { !it.isLoading && it.books.size == 4 }
        
        // Filtrer par TO_READ
        viewModel.setStatusFilter(ReadingStatus.TO_READ)
        viewModel.uiState.first { it.selectedStatusFilter == ReadingStatus.TO_READ }
        
        // Puis chercher "harry"
        viewModel.updateSearchQuery("harry")
        val state = viewModel.uiState.first { 
            it.selectedStatusFilter == ReadingStatus.TO_READ && it.searchQuery == "harry"
        }
        
        assertEquals(2, state.books.size)
        assertTrue(state.books.all { 
            it.status == ReadingStatus.TO_READ && 
            it.title.contains("Harry", ignoreCase = true)
        })
    }

    @Test
    fun testInitialState() = runBlocking {
        val state = viewModel.uiState.first()
        
        assertTrue(state.books.isEmpty())
        assertTrue(state.allBooks.isEmpty())
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("", state.searchQuery)
        assertNull(state.selectedStatusFilter)
    }
}
