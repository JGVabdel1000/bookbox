package he2b.be.letterbox.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import he2b.be.letterbox.model.ReadingStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import java.io.IOException

/**
 * Tests instrumentés pour la base de données Room
 * 
 * Ces tests nécessitent un appareil Android ou un émulateur
 */
@RunWith(AndroidJUnit4::class)
class BookDatabaseTest {

    private lateinit var bookDao: BookDao
    private lateinit var passageDao: PassageDao
    private lateinit var database: BookDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context, BookDatabase::class.java
        ).allowMainThreadQueries().build()
        bookDao = database.bookDao()
        passageDao = database.passageDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    @Throws(Exception::class)
    fun insertAndGetBook() = runBlocking {
        val book = BookEntity(
            id = "1",
            title = "Test Book",
            authors = listOf("Test Author"),
            isbn = "1234567890",
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ,
            coverEditionKey = null,
            currentPage = null,
            totalPages = null,
            editionCount = null,
            languages = null,
            numberOfPages = null,
            publisher = null,
            subjects = null,
            hasFulltext = false,
            ebookAccess = null,
            averageRating = null,
            ratingsCount = null,
            characters = null,
            places = null,
            authorBio = null,
            authorPhotoUrl = null,
            firstSentence = null,
            personalRating = null
        )

        bookDao.insertBook(book)
        val retrieved = bookDao.getBookById("1")

        assertNotNull(retrieved)
        assertEquals("Test Book", retrieved?.title)
        assertEquals(ReadingStatus.TO_READ, retrieved?.status)
    }

    @Test
    @Throws(Exception::class)
    fun updateReadingProgress() = runBlocking {
        val book = BookEntity(
            id = "1",
            title = "Test Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.READING,
            coverEditionKey = null,
            currentPage = null,
            totalPages = null,
            editionCount = null,
            languages = null,
            numberOfPages = null,
            publisher = null,
            subjects = null,
            hasFulltext = false,
            ebookAccess = null,
            averageRating = null,
            ratingsCount = null,
            characters = null,
            places = null,
            authorBio = null,
            authorPhotoUrl = null,
            firstSentence = null,
            personalRating = null
        )

        bookDao.insertBook(book)
        bookDao.updateReadingProgress("1", 150, 300)
        val updated = bookDao.getBookById("1")

        assertNotNull(updated)
        assertEquals(150, updated?.currentPage)
        assertEquals(300, updated?.totalPages)
    }

    @Test
    @Throws(Exception::class)
    fun updateReadingStatus() = runBlocking {
        val book = BookEntity(
            id = "1",
            title = "Test Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ,
            coverEditionKey = null,
            currentPage = null,
            totalPages = null,
            editionCount = null,
            languages = null,
            numberOfPages = null,
            publisher = null,
            subjects = null,
            hasFulltext = false,
            ebookAccess = null,
            averageRating = null,
            ratingsCount = null,
            characters = null,
            places = null,
            authorBio = null,
            authorPhotoUrl = null,
            firstSentence = null,
            personalRating = null
        )

        bookDao.insertBook(book)
        bookDao.updateReadingStatus("1", ReadingStatus.FINISHED)
        val updated = bookDao.getBookById("1")

        assertNotNull(updated)
        assertEquals(ReadingStatus.FINISHED, updated?.status)
    }

    @Test
    @Throws(Exception::class)
    fun updatePersonalRating() = runBlocking {
        val book = BookEntity(
            id = "1",
            title = "Test Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.FINISHED,
            coverEditionKey = null,
            currentPage = null,
            totalPages = null,
            editionCount = null,
            languages = null,
            numberOfPages = null,
            publisher = null,
            subjects = null,
            hasFulltext = false,
            ebookAccess = null,
            averageRating = null,
            ratingsCount = null,
            characters = null,
            places = null,
            authorBio = null,
            authorPhotoUrl = null,
            firstSentence = null,
            personalRating = null
        )

        bookDao.insertBook(book)
        bookDao.updatePersonalRating("1", 5)
        val updated = bookDao.getBookById("1")

        assertNotNull(updated)
        assertEquals(5, updated?.personalRating)
    }

    @Test
    @Throws(Exception::class)
    fun getAllBooks() = runBlocking {
        val book1 = BookEntity(
            id = "1",
            title = "Book 1",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ,
            coverEditionKey = null,
            currentPage = null,
            totalPages = null,
            editionCount = null,
            languages = null,
            numberOfPages = null,
            publisher = null,
            subjects = null,
            hasFulltext = false,
            ebookAccess = null,
            averageRating = null,
            ratingsCount = null,
            characters = null,
            places = null,
            authorBio = null,
            authorPhotoUrl = null,
            firstSentence = null,
            personalRating = null
        )

        val book2 = BookEntity(
            id = "2",
            title = "Book 2",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.READING,
            coverEditionKey = null,
            currentPage = null,
            totalPages = null,
            editionCount = null,
            languages = null,
            numberOfPages = null,
            publisher = null,
            subjects = null,
            hasFulltext = false,
            ebookAccess = null,
            averageRating = null,
            ratingsCount = null,
            characters = null,
            places = null,
            authorBio = null,
            authorPhotoUrl = null,
            firstSentence = null,
            personalRating = null
        )

        bookDao.insertBook(book1)
        bookDao.insertBook(book2)
        val allBooks = bookDao.getAllBooks().first()

        assertEquals(2, allBooks.size)
    }

    @Test
    @Throws(Exception::class)
    fun deleteBook() = runBlocking {
        val book = BookEntity(
            id = "1",
            title = "Test Book",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = ReadingStatus.TO_READ,
            coverEditionKey = null,
            currentPage = null,
            totalPages = null,
            editionCount = null,
            languages = null,
            numberOfPages = null,
            publisher = null,
            subjects = null,
            hasFulltext = false,
            ebookAccess = null,
            averageRating = null,
            ratingsCount = null,
            characters = null,
            places = null,
            authorBio = null,
            authorPhotoUrl = null,
            firstSentence = null,
            personalRating = null
        )

        bookDao.insertBook(book)
        bookDao.deleteBook(book)
        val retrieved = bookDao.getBookById("1")

        assertNull(retrieved)
    }

    // ========== Tests pour PassageDao ==========

    @Test
    @Throws(Exception::class)
    fun insertAndGetPassage() = runBlocking {
        val passage = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 42,
            excerpt = "Test excerpt",
            note = "Test note",
            createdAt = System.currentTimeMillis()
        )

        passageDao.insertPassage(passage)
        val passages = passageDao.getPassagesForBook("book1").first()

        assertEquals(1, passages.size)
        assertEquals("Test excerpt", passages[0].excerpt)
        assertEquals("Test note", passages[0].note)
        assertEquals(42, passages[0].page)
        assertEquals("book1", passages[0].bookId)
    }

    @Test
    @Throws(Exception::class)
    fun insertPassageWithNullPageAndNote() = runBlocking {
        val passage = PassageEntity(
            id = 0,
            bookId = "book1",
            page = null,
            excerpt = "Test excerpt",
            note = null,
            createdAt = System.currentTimeMillis()
        )

        passageDao.insertPassage(passage)
        val passages = passageDao.getPassagesForBook("book1").first()

        assertEquals(1, passages.size)
        assertEquals("Test excerpt", passages[0].excerpt)
        assertNull(passages[0].page)
        assertNull(passages[0].note)
    }

    @Test
    @Throws(Exception::class)
    fun getPassagesForBookReturnsOnlyPassagesForThatBook() = runBlocking {
        val passage1 = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 10,
            excerpt = "Excerpt 1",
            note = null,
            createdAt = System.currentTimeMillis()
        )
        val passage2 = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 20,
            excerpt = "Excerpt 2",
            note = null,
            createdAt = System.currentTimeMillis() + 1000
        )
        val passage3 = PassageEntity(
            id = 0,
            bookId = "book2",
            page = 15,
            excerpt = "Excerpt 3",
            note = null,
            createdAt = System.currentTimeMillis() + 2000
        )

        passageDao.insertPassage(passage1)
        passageDao.insertPassage(passage2)
        passageDao.insertPassage(passage3)

        val passagesBook1 = passageDao.getPassagesForBook("book1").first()
        val passagesBook2 = passageDao.getPassagesForBook("book2").first()

        assertEquals(2, passagesBook1.size)
        assertTrue(passagesBook1.any { it.excerpt == "Excerpt 1" })
        assertTrue(passagesBook1.any { it.excerpt == "Excerpt 2" })
        assertFalse(passagesBook1.any { it.excerpt == "Excerpt 3" })

        assertEquals(1, passagesBook2.size)
        assertEquals("Excerpt 3", passagesBook2[0].excerpt)
    }

    @Test
    @Throws(Exception::class)
    fun getPassagesForBookReturnsPassagesOrderedByCreatedAtDesc() = runBlocking {
        val now = System.currentTimeMillis()
        val passage1 = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 10,
            excerpt = "Excerpt 1",
            note = null,
            createdAt = now
        )
        val passage2 = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 20,
            excerpt = "Excerpt 2",
            note = null,
            createdAt = now + 1000
        )
        val passage3 = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 30,
            excerpt = "Excerpt 3",
            note = null,
            createdAt = now + 2000
        )

        passageDao.insertPassage(passage1)
        passageDao.insertPassage(passage2)
        passageDao.insertPassage(passage3)

        val passages = passageDao.getPassagesForBook("book1").first()

        assertEquals(3, passages.size)
        // Devrait être trié par createdAt DESC (plus récent en premier)
        assertEquals("Excerpt 3", passages[0].excerpt)
        assertEquals("Excerpt 2", passages[1].excerpt)
        assertEquals("Excerpt 1", passages[2].excerpt)
    }

    @Test
    @Throws(Exception::class)
    fun deletePassage() = runBlocking {
        val passage = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 42,
            excerpt = "Test excerpt",
            note = "Test note",
            createdAt = System.currentTimeMillis()
        )

        passageDao.insertPassage(passage)
        var passages = passageDao.getPassagesForBook("book1").first()
        assertEquals(1, passages.size)

        passageDao.deletePassage(passages[0])
        passages = passageDao.getPassagesForBook("book1").first()

        assertEquals(0, passages.size)
    }

    @Test
    @Throws(Exception::class)
    fun getAllPassages() = runBlocking {
        val passage1 = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 10,
            excerpt = "Excerpt 1",
            note = null,
            createdAt = System.currentTimeMillis()
        )
        val passage2 = PassageEntity(
            id = 0,
            bookId = "book2",
            page = 20,
            excerpt = "Excerpt 2",
            note = null,
            createdAt = System.currentTimeMillis() + 1000
        )
        val passage3 = PassageEntity(
            id = 0,
            bookId = "book1",
            page = 30,
            excerpt = "Excerpt 3",
            note = null,
            createdAt = System.currentTimeMillis() + 2000
        )

        passageDao.insertPassage(passage1)
        passageDao.insertPassage(passage2)
        passageDao.insertPassage(passage3)

        val allPassages = passageDao.getAllPassages().first()

        assertEquals(3, allPassages.size)
        assertTrue(allPassages.any { it.excerpt == "Excerpt 1" })
        assertTrue(allPassages.any { it.excerpt == "Excerpt 2" })
        assertTrue(allPassages.any { it.excerpt == "Excerpt 3" })
    }

    @Test
    @Throws(Exception::class)
    fun insertPassageWithReplaceOnConflict() = runBlocking {
        val passage1 = PassageEntity(
            id = 1,
            bookId = "book1",
            page = 10,
            excerpt = "Original excerpt",
            note = "Original note",
            createdAt = System.currentTimeMillis()
        )
        val passage2 = PassageEntity(
            id = 1, // Même ID
            bookId = "book1",
            page = 20,
            excerpt = "Updated excerpt",
            note = "Updated note",
            createdAt = System.currentTimeMillis() + 1000
        )

        passageDao.insertPassage(passage1)
        passageDao.insertPassage(passage2) // Devrait remplacer passage1

        val passages = passageDao.getPassagesForBook("book1").first()

        assertEquals(1, passages.size)
        assertEquals("Updated excerpt", passages[0].excerpt)
        assertEquals("Updated note", passages[0].note)
        assertEquals(20, passages[0].page)
    }
}
