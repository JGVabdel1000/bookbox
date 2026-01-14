package he2b.be.letterbox.model

import android.content.Context
import androidx.room.Room
import he2b.be.letterbox.database.BookDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class BookRepositoryTest {

    private lateinit var context: Context
    private lateinit var database: BookDatabase

    @Before
    fun setup() {
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, BookDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        BookRepository.initDatabase(context)
    }

    @After
    fun tearDown() = runTest {
        // Nettoyer la base de données - supprimer tous les passages d'abord
        val allBooks = BookRepository.getAllBooks().first()
        allBooks.forEach { book ->
            val passages = BookRepository.getPassagesForBook(book.id).first()
            passages.forEach { passage ->
                BookRepository.deletePassage(passage)
            }
            BookRepository.deleteBook(book)
        }
        database.close()
    }

    @Test
    fun insertAndRetrieveSingleBook() = runTest {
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
    fun getBookByIdReturnsCorrectBook() = runTest {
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
    fun getBookByIdNonExistentReturnsNull() = runTest {
        val retrievedBook = BookRepository.getBookById("nonexistent")
        
        assertNull(retrievedBook)
    }

    @Test
    fun isBookInCollectionReturnsTrueForExistingBook() = runTest {
        val book = Book(
            id = "test1",
            title = "Test",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = true,
            status = ReadingStatus.TO_READ
        )

        BookRepository.insertBook(book)
        val isInCollection = BookRepository.isBookInCollection("test1")

        assertTrue(isInCollection)
    }

    @Test
    fun isBookInCollectionReturnsFalseForNonExistingBook() = runTest {
        val isInCollection = BookRepository.isBookInCollection("nonexistent")

        assertFalse(isInCollection)
    }

    @Test
    fun deleteBookRemovesBookFromDatabase() = runTest {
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
    fun updateReadingProgressUpdatesBook() = runTest {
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

    @Test
    fun updateReadingStatusUpdatesBook() = runTest {
        val book = Book(
            id = "book1",
            title = "Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ
        )

        BookRepository.insertBook(book)
        BookRepository.updateReadingStatus("book1", ReadingStatus.READING)

        val retrievedBook = BookRepository.getBookById("book1")
        assertEquals(ReadingStatus.READING, retrievedBook?.status)
    }

    @Test
    fun updatePersonalRatingUpdatesBook() = runTest {
        val book = Book(
            id = "book1",
            title = "Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.FINISHED,
            personalRating = null
        )

        BookRepository.insertBook(book)
        BookRepository.updatePersonalRating("book1", 5)

        val retrievedBook = BookRepository.getBookById("book1")
        assertEquals(5, retrievedBook?.personalRating)
    }

    @Test
    fun insertPassageAndRetrieve() = runTest {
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
    fun deletePassageRemovesPassage() = runTest {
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
    fun getPassagesForBookReturnsEmptyListForBookWithoutPassages() = runTest {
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

        val passages = BookRepository.getPassagesForBook("book1").first()

        assertEquals(0, passages.size)
    }

    @Test
    fun insertMultipleBooksAndRetrieveAll() = runTest {
        val books = listOf(
            Book("1", "Book 1", null, null, null, null, null, false, ReadingStatus.TO_READ),
            Book("2", "Book 2", null, null, null, null, null, false, ReadingStatus.READING),
            Book("3", "Book 3", null, null, null, null, null, false, ReadingStatus.FINISHED)
        )

        books.forEach { BookRepository.insertBook(it) }
        val allBooks = BookRepository.getAllBooks().first()

        assertEquals(3, allBooks.size)
        assertTrue(allBooks.any { it.title == "Book 1" })
        assertTrue(allBooks.any { it.title == "Book 2" })
        assertTrue(allBooks.any { it.title == "Book 3" })
    }
}
