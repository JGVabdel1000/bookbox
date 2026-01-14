package he2b.be.letterbox.model

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import he2b.be.letterbox.database.BookDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

/**
 * Tests instrumentés pour BookRepository
 * 
 * Ces tests utilisent la vraie base de données Room
 * pour tester les opérations du Repository
 */
@RunWith(AndroidJUnit4::class)
class BookRepositoryTest {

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
    }

    @After
    fun tearDown() = runBlocking {
        // Nettoyer la base de données après chaque test
        clearDatabase()
    }

    private suspend fun clearDatabase() {
        // Supprimer tous les livres en récupérant tous les livres et les supprimant un par un
        BookRepository.getAllBooks().first().forEach { book ->
            BookRepository.deleteBook(book)
        }
    }

    @Test
    fun insertAndRetrieveBook() = runBlocking {
        val book = Book(
            id = "test1",
            title = "Test Book",
            authors = listOf("Test Author"),
            isbn = "1234567890",
            coverUrl = null,
            description = "Test description",
            publishedDate = "2020",
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )

        BookRepository.insertBook(book)
        val books = BookRepository.getAllBooks().first()

        assertEquals(1, books.size)
        assertEquals("Test Book", books[0].title)
        assertEquals("Test Author", books[0].authors?.get(0))
    }

    @Test
    fun updateBook() = runBlocking {
        val book = Book(
            id = "test1",
            title = "Original Title",
            authors = listOf("Author"),
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )

        BookRepository.insertBook(book)
        
        val updatedBook = book.copy(
            title = "Updated Title",
            status = ReadingStatus.READING
        )
        BookRepository.insertBook(updatedBook)

        val books = BookRepository.getAllBooks().first()
        assertEquals(1, books.size)
        assertEquals("Updated Title", books[0].title)
        assertEquals(ReadingStatus.READING, books[0].status)
    }

    @Test
    fun deleteBook() = runBlocking {
        val book = Book(
            id = "test1",
            title = "Book to Delete",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )

        BookRepository.insertBook(book)
        val booksBeforeDelete = BookRepository.getAllBooks().first()
        assertEquals(1, booksBeforeDelete.size)

        BookRepository.deleteBook(book)
        val booksAfterDelete = BookRepository.getAllBooks().first()
        assertEquals(0, booksAfterDelete.size)
    }

    @Test
    fun getAllBooksByStatus() = runBlocking {
        val book1 = Book(
            id = "1",
            title = "To Read Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )

        val book2 = Book(
            id = "2",
            title = "Reading Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.READING
        )

        val book3 = Book(
            id = "3",
            title = "Finished Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.FINISHED
        )

        BookRepository.insertBook(book1)
        BookRepository.insertBook(book2)
        BookRepository.insertBook(book3)

        val allBooks = BookRepository.getAllBooks().first()
        val toReadBooks = allBooks.filter { it.status == ReadingStatus.TO_READ }
        val readingBooks = allBooks.filter { it.status == ReadingStatus.READING }
        val finishedBooks = allBooks.filter { it.status == ReadingStatus.FINISHED }

        assertEquals(1, toReadBooks.size)
        assertEquals("To Read Book", toReadBooks[0].title)
        
        assertEquals(1, readingBooks.size)
        assertEquals("Reading Book", readingBooks[0].title)
        
        assertEquals(1, finishedBooks.size)
        assertEquals("Finished Book", finishedBooks[0].title)
    }

    @Test
    fun getBookById() = runBlocking {
        val book = Book(
            id = "specific123",
            title = "Specific Book",
            authors = listOf("Specific Author"),
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )

        BookRepository.insertBook(book)
        val retrievedBook = BookRepository.getBookById("specific123")

        assertNotNull(retrievedBook)
        assertEquals("Specific Book", retrievedBook?.title)
        assertEquals("Specific Author", retrievedBook?.authors?.get(0))
    }

    @Test
    fun getBookByIdNonExistent() = runBlocking {
        val retrievedBook = BookRepository.getBookById("nonexistent")
        
        assertNull(retrievedBook)
    }

    @Test
    fun toggleFavorite() = runBlocking {
        val book = Book(
            id = "fav1",
            title = "Favorite Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )

        BookRepository.insertBook(book)
        
        val updatedBook = book.copy(isFavorite = true)
        BookRepository.insertBook(updatedBook)

        val retrievedBook = BookRepository.getBookById("fav1")
        assertTrue(retrievedBook?.isFavorite ?: false)
    }

    @Test
    fun insertMultipleBooksAndRetrieve() = runBlocking {
        val books = listOf(
            Book("1", "Book 1", null, null, null, null, null, false, ReadingStatus.TO_READ),
            Book("2", "Book 2", null, null, null, null, null, false, ReadingStatus.TO_READ),
            Book("3", "Book 3", null, null, null, null, null, false, ReadingStatus.READING)
        )

        books.forEach { BookRepository.insertBook(it) }
        val allBooks = BookRepository.getAllBooks().first()

        assertEquals(3, allBooks.size)
    }

    @Test
    fun searchBooksByTitle() = runBlocking {
        val book1 = Book("1", "Harry Potter", null, null, null, null, null, false, ReadingStatus.TO_READ)
        val book2 = Book("2", "Lord of the Rings", null, null, null, null, null, false, ReadingStatus.TO_READ)
        val book3 = Book("3", "Harry Potter 2", null, null, null, null, null, false, ReadingStatus.TO_READ)

        BookRepository.insertBook(book1)
        BookRepository.insertBook(book2)
        BookRepository.insertBook(book3)

        val allBooks = BookRepository.getAllBooks().first()
        val harryPotterBooks = allBooks.filter { 
            it.title.contains("Harry Potter", ignoreCase = true) 
        }

        assertEquals(2, harryPotterBooks.size)
        assertTrue(harryPotterBooks.all { it.title.contains("Harry Potter") })
    }

    @Test
    fun insertPassageAndRetrieve() = runBlocking {
        val book = Book(
            id = "book1",
            title = "Book with Passage",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.READING
        )
        BookRepository.insertBook(book)

        val passage = Passage(
            bookId = "book1",
            page = 42,
            excerpt = "Test excerpt",
            note = "Test note",
            createdAt = System.currentTimeMillis()
        )

        BookRepository.insertPassage(passage)
        val passages = BookRepository.getPassagesForBook("book1").first()

        assertEquals(1, passages.size)
        assertEquals("Test excerpt", passages[0].excerpt)
        assertEquals(42, passages[0].page)
    }

    @Test
    fun deletePassage() = runBlocking {
        val book = Book(
            id = "book1",
            title = "Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.READING
        )
        BookRepository.insertBook(book)

        val passage = Passage(
            id = 1,
            bookId = "book1",
            page = 42,
            excerpt = "To delete",
            note = null,
            createdAt = System.currentTimeMillis()
        )

        BookRepository.insertPassage(passage)
        val passagesBeforeDelete = BookRepository.getPassagesForBook("book1").first()
        assertEquals(1, passagesBeforeDelete.size)

        BookRepository.deletePassage(passagesBeforeDelete[0])
        val passagesAfterDelete = BookRepository.getPassagesForBook("book1").first()
        assertEquals(0, passagesAfterDelete.size)
    }

    @Test
    fun updateBookProgress() = runBlocking {
        val book = Book(
            id = "book1",
            title = "Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.READING,
            currentPage = 50,
            totalPages = 300
        )

        BookRepository.insertBook(book)
        
        BookRepository.updateReadingProgress("book1", 150, 300)

        val retrievedBook = BookRepository.getBookById("book1")
        assertEquals(150, retrievedBook?.currentPage)
        assertEquals(300, retrievedBook?.totalPages)
    }
}
