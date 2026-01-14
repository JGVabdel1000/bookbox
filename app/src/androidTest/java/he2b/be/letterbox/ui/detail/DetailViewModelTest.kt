package he2b.be.letterbox.ui.detail

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import he2b.be.letterbox.database.BookDatabase
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.BookRepository
import he2b.be.letterbox.model.Passage
import he2b.be.letterbox.model.ReadingStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

/**
 * Tests instrumentés pour DetailViewModel
 * 
 * Ces tests utilisent la vraie base de données Room
 * pour tester les interactions entre le ViewModel et le Repository
 */
@RunWith(AndroidJUnit4::class)
class DetailViewModelInstrumentedTest {

    private lateinit var viewModel: DetailViewModel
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
        
        viewModel = DetailViewModel()
    }

    @After
    fun tearDown() = runBlocking {
        // Nettoyer la base de données après chaque test
        clearDatabase()
    }
    
    private suspend fun clearDatabase() {
        // Supprimer tous les livres et passages de la base de données
        val allBooks = BookRepository.getAllBooks().first()
        allBooks.forEach { book ->
            val passages = BookRepository.getPassagesForBook(book.id).first()
            passages.forEach { passage ->
                BookRepository.deletePassage(passage)
            }
            BookRepository.deleteBook(book)
        }
    }

    private fun createTestBook(
        id: String = "/works/1",
        title: String = "Test Book",
        status: ReadingStatus = ReadingStatus.TO_READ,
        currentPage: Int? = null,
        totalPages: Int? = null,
        personalRating: Int? = null,
        isFavorite: Boolean = false
    ): Book {
        return Book(
            id = id,
            title = title,
            authors = listOf("Test Author"),
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = isFavorite,
            status = status,
            coverEditionKey = null,
            currentPage = currentPage,
            totalPages = totalPages,
            personalRating = personalRating
        )
    }

    @Test
    fun testToggleCollectionStatusAddsBookToCollection() = runBlocking {
        val book = createTestBook(isFavorite = false)
        
        viewModel.loadBookDetails(book)
        // Attendre que le chargement soit terminé
        var state = viewModel.uiState.first { !it.isLoading && it.book != null }
        assertEquals(false, state.book?.isFavorite)
        
        // Ajouter à la collection
        viewModel.toggleCollectionStatus()
        state = viewModel.uiState.first { it.book?.isFavorite == true }
        
        assertTrue(state.book?.isFavorite == true)
        assertTrue(BookRepository.isBookInCollection(book.id))
    }

    @Test
    fun testToggleCollectionStatusRemovesBookFromCollection() = runBlocking {
        val book = createTestBook(isFavorite = true)
        BookRepository.insertBook(book)
        
        viewModel.loadBookDetails(book)
        // Attendre que le livre soit chargé et marqué comme favori (recherché dans la DB)
        var state = viewModel.uiState.first { !it.isLoading && it.book?.isFavorite == true }
        assertTrue("Book should be in collection", state.book?.isFavorite == true)
        
        // Retirer de la collection
        viewModel.toggleCollectionStatus()
        state = viewModel.uiState.first { it.book?.isFavorite == false }
        
        assertFalse(state.book?.isFavorite == true)
        assertFalse(BookRepository.isBookInCollection(book.id))
    }

    @Test
    fun testUpdateReadingProgressUpdatesBookProgress() = runBlocking {
        val book = createTestBook(
            status = ReadingStatus.READING,
            currentPage = 50,
            totalPages = 300
        )
        BookRepository.insertBook(book)
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        // Mettre à jour la progression
        viewModel.updateReadingProgress(100, 300)
        val state = viewModel.uiState.first { 
            it.book?.currentPage == 100 && it.book?.totalPages == 300 
        }
        val loadedBook = requireNotNull(state.book)

        assertEquals(100, loadedBook.currentPage)
        assertEquals(300, loadedBook.totalPages)
        
        // Vérifier dans la base de données
        val bookFromDb = BookRepository.getBookById(book.id)
        assertEquals(100, bookFromDb?.currentPage)
        assertEquals(300, bookFromDb?.totalPages)
    }

    @Test
    fun testUpdateReadingProgressAutomaticallySetsStatusToFINISHEDWhenCurrentPageEqualsTotalPages() = runBlocking {
        val book = createTestBook(
            status = ReadingStatus.READING,
            currentPage = 100,
            totalPages = 300
        )
        BookRepository.insertBook(book)
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        // Mettre la page courante à la dernière page
        viewModel.updateReadingProgress(300, 300)
        val state = viewModel.uiState.first { 
            it.book?.status == ReadingStatus.FINISHED 
        }
        
        assertEquals(ReadingStatus.FINISHED, state.book?.status)
        assertEquals(300, state.book?.currentPage)
        assertEquals(300, state.book?.totalPages)
        
        // Vérifier dans la base de données
        val bookFromDb = BookRepository.getBookById(book.id)
        assertEquals(ReadingStatus.FINISHED, bookFromDb?.status)
    }

    @Test
    fun testUpdateReadingProgressAutomaticallySetsStatusToFINISHEDWhenCurrentPageExceedsTotalPages() = runBlocking {
        val book = createTestBook(
            status = ReadingStatus.READING,
            currentPage = 100,
            totalPages = 300
        )
        BookRepository.insertBook(book)
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        // Mettre la page courante au-delà de la dernière page
        viewModel.updateReadingProgress(301, 300)
        val state = viewModel.uiState.first { 
            it.book?.status == ReadingStatus.FINISHED 
        }
        
        assertEquals(ReadingStatus.FINISHED, state.book?.status)
        
        // Vérifier dans la base de données
        val bookFromDb = BookRepository.getBookById(book.id)
        assertEquals(ReadingStatus.FINISHED, bookFromDb?.status)
    }

    @Test
    fun testUpdateReadingStatusUpdatesBookStatus() = runBlocking {
        val book = createTestBook(status = ReadingStatus.TO_READ)
        BookRepository.insertBook(book)
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        // Changer le statut
        viewModel.updateReadingStatus(ReadingStatus.READING)
        val state = viewModel.uiState.first { 
            it.book?.status == ReadingStatus.READING 
        }
        
        assertEquals(ReadingStatus.READING, state.book?.status)
        
        // Vérifier dans la base de données
        val bookFromDb = BookRepository.getBookById(book.id)
        assertEquals(ReadingStatus.READING, bookFromDb?.status)
    }

    @Test
    fun testUpdatePersonalRatingUpdatesBookRating() = runBlocking {
        val book = createTestBook(
            status = ReadingStatus.FINISHED,
            personalRating = null
        )
        BookRepository.insertBook(book)
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        // Mettre à jour la note personnelle
        viewModel.updatePersonalRating(5)
        val state = viewModel.uiState.first { 
            it.book?.personalRating == 5 
        }
        
        assertEquals(5, state.book?.personalRating)
        
        // Vérifier dans la base de données
        val bookFromDb = BookRepository.getBookById(book.id)
        assertEquals(5, bookFromDb?.personalRating)
    }

    @Test
    fun testAddPassageAddsPassageToBook() = runBlocking {
        val book = createTestBook()
        BookRepository.insertBook(book)
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        // Charger les passages initiaux
        viewModel.loadPassagesForBook()
        
        // Ajouter un passage
        viewModel.addPassage(page = 42, excerpt = "Test excerpt", note = "Test note")
        
        // Attendre que le passage soit ajouté
        val state = viewModel.uiState.first { 
            it.passages.any { p -> p.excerpt == "Test excerpt" }
        }
        
        assertTrue(state.passages.isNotEmpty())
        val addedPassage = state.passages.firstOrNull { it.excerpt == "Test excerpt" }
        assertNotNull(addedPassage)
        assertEquals(42, addedPassage?.page)
        assertEquals("Test note", addedPassage?.note)
        
        // Vérifier dans la base de données
        val passagesFromDb = BookRepository.getPassagesForBook(book.id).first()
        assertTrue(passagesFromDb.any { it.excerpt == "Test excerpt" })
    }

    @Test
    fun testAddPassageWithNullPageAndNote() = runBlocking {
        val book = createTestBook()
        BookRepository.insertBook(book)
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        viewModel.loadPassagesForBook()
        
        // Ajouter un passage sans page ni note
        viewModel.addPassage(page = null, excerpt = "Test excerpt", note = null)
        
        // Attendre que le passage soit ajouté
        val state = viewModel.uiState.first { 
            it.passages.any { it.excerpt == "Test excerpt" }
        }
        
        val addedPassage = state.passages.firstOrNull { it.excerpt == "Test excerpt" }
        assertNotNull(addedPassage)
        assertNull(addedPassage?.page)
        assertNull(addedPassage?.note)
    }

    @Test
    fun testDeletePassageRemovesPassageFromBook() = runBlocking {
        val book = createTestBook()
        BookRepository.insertBook(book)
        
        // Ajouter un passage directement dans la base de données
        val passage = Passage(
            bookId = book.id,
            page = 42,
            excerpt = "Test excerpt",
            note = "Test note"
        )
        BookRepository.insertPassage(passage)
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        // Charger les passages
        viewModel.loadPassagesForBook()
        var state = viewModel.uiState.first { 
            it.passages.any { it.excerpt == "Test excerpt" }
        }
        
        val passageToDelete = state.passages.first { it.excerpt == "Test excerpt" }
        
        // Supprimer le passage
        viewModel.deletePassage(passageToDelete)
        
        // Attendre que le passage soit supprimé
        state = viewModel.uiState.first { 
            !it.passages.any { it.excerpt == "Test excerpt" }
        }
        
        assertFalse(state.passages.any { it.excerpt == "Test excerpt" })
        
        // Vérifier dans la base de données
        val passagesFromDb = BookRepository.getPassagesForBook(book.id).first()
        assertFalse(passagesFromDb.any { it.excerpt == "Test excerpt" })
    }

    @Test
    fun testLoadPassagesForBookLoadsAllPassages() = runBlocking {
        val book = createTestBook()
        BookRepository.insertBook(book)
        
        // Ajouter plusieurs passages
        BookRepository.insertPassage(Passage(bookId = book.id, page = 10, excerpt = "Excerpt 1", note = null))
        BookRepository.insertPassage(Passage(bookId = book.id, page = 20, excerpt = "Excerpt 2", note = null))
        BookRepository.insertPassage(Passage(bookId = book.id, page = 30, excerpt = "Excerpt 3", note = null))
        
        viewModel.loadBookDetails(book)
        viewModel.uiState.first { !it.isLoading && it.book != null }
        
        // Charger les passages
        viewModel.loadPassagesForBook()
        val state = viewModel.uiState.first { it.passages.size >= 3 }
        
        assertEquals(3, state.passages.size)
        assertTrue(state.passages.any { it.excerpt == "Excerpt 1" })
        assertTrue(state.passages.any { it.excerpt == "Excerpt 2" })
        assertTrue(state.passages.any { it.excerpt == "Excerpt 3" })
    }

    @Test
    fun testLoadBookDetailsLoadsBookFromDatabaseIfInCollection() = runBlocking {
        val book = createTestBook(
            status = ReadingStatus.READING,
            currentPage = 100,
            totalPages = 300,
            personalRating = 4,
            isFavorite = true
        )
        BookRepository.insertBook(book)
        
        // Charger les détails du livre. Le ViewModel doit le chercher en DB car il y est.
        viewModel.loadBookDetails(book)
        val state = viewModel.uiState.first { !it.isLoading && it.book?.isFavorite == true }
        
        // Le livre devrait être marqué comme favori et avoir les données de la DB
        assertEquals(true, state.book?.isFavorite)
        assertEquals(ReadingStatus.READING, state.book?.status)
        assertEquals(100, state.book?.currentPage)
        assertEquals(300, state.book?.totalPages)
        assertEquals(4, state.book?.personalRating)
    }

    @Test
    fun testInitialState() = runBlocking {
        val state = viewModel.uiState.first()
        
        assertNull(state.book)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertTrue(state.passages.isEmpty())
    }
}
