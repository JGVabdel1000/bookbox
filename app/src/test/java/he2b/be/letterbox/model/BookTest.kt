package he2b.be.letterbox.model

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour Book
 */
@RunWith(RobolectricTestRunner::class)
class BookTest {

    @Before
    fun setup() {
        // Pas d'initialisation nécessaire
    }

    private fun createTestBook(
        id: String = "1",
        title: String = "Test Book",
        authors: List<String>? = listOf("Test Author"),
        status: ReadingStatus = ReadingStatus.TO_READ,
        currentPage: Int? = null,
        totalPages: Int? = null,
        personalRating: Int? = null
    ): Book {
        return Book(
            id = id,
            title = title,
            authors = authors,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = false,
            status = status,
            coverEditionKey = null,
            currentPage = currentPage,
            totalPages = totalPages,
            personalRating = personalRating
        )
    }

    @Test
    fun `test Book creation with minimal fields`() {
        val book = createTestBook()

        assertEquals("1", book.id)
        assertEquals("Test Book", book.title)
        assertNotNull(book.authors)
        assertEquals(ReadingStatus.TO_READ, book.status)
        assertFalse(book.isFavorite)
    }

    @Test
    fun `test Book with all fields`() {
        val book = createTestBook(
            id = "123",
            title = "The Great Gatsby",
            authors = listOf("F. Scott Fitzgerald"),
            status = ReadingStatus.FINISHED,
            currentPage = 200,
            totalPages = 200,
            personalRating = 5
        )

        assertEquals("123", book.id)
        assertEquals("The Great Gatsby", book.title)
        assertEquals(listOf("F. Scott Fitzgerald"), book.authors)
        assertEquals(ReadingStatus.FINISHED, book.status)
        assertEquals(200, book.currentPage)
        assertEquals(200, book.totalPages)
        assertEquals(5, book.personalRating)
    }

    @Test
    fun `test Book with null authors`() {
        val book = createTestBook(authors = null)

        assertNull(book.authors)
    }

    @Test
    fun `test Book with multiple authors`() {
        val book = createTestBook(
            authors = listOf("Author 1", "Author 2", "Author 3")
        )

        assertEquals(3, book.authors?.size)
        assertTrue(book.authors?.contains("Author 1") == true)
    }

    @Test
    fun `test Book isFavorite flag`() {
        val book = Book(
            id = "1",
            title = "Test",
            authors = null,
            isbn = null,
            coverUrl = null,
            description = null,
            publishedDate = null,
            isFavorite = true,
            status = ReadingStatus.TO_READ
        )

        assertTrue(book.isFavorite)
    }

    @Test
    fun `test Book reading progress calculation`() {
        val book = createTestBook(
            currentPage = 150,
            totalPages = 300
        )

        assertNotNull(book.currentPage)
        assertNotNull(book.totalPages)
        val progress = (book.currentPage!!.toFloat() / book.totalPages!!.toFloat()) * 100
        assertEquals(50.0f, progress, 0.1f)
    }

    @Test
    fun `test Book is finished when currentPage equals totalPages`() {
        val book = createTestBook(
            currentPage = 300,
            totalPages = 300,
            status = ReadingStatus.READING
        )

        val isFinished = book.currentPage != null && 
                        book.totalPages != null && 
                        book.currentPage!! >= book.totalPages!!

        assertTrue(isFinished)
    }

    @Test
    fun `test Book is not finished when currentPage less than totalPages`() {
        val book = createTestBook(
            currentPage = 150,
            totalPages = 300
        )

        val isFinished = book.currentPage != null && 
                        book.totalPages != null && 
                        book.currentPage!! >= book.totalPages!!

        assertFalse(isFinished)
    }

    @Test
    fun `test Book personal rating range`() {
        for (rating in 1..5) {
            val book = createTestBook(personalRating = rating)
            assertEquals(rating, book.personalRating)
        }
    }

    @Test
    fun `test Book with null personal rating`() {
        val book = createTestBook(personalRating = null)

        assertNull(book.personalRating)
    }

    @Test
    fun `test Book copy method preserves fields`() {
        val original = createTestBook(
            id = "1",
            title = "Original",
            status = ReadingStatus.READING
        )

        val copied = original.copy(
            title = "Copied",
            status = ReadingStatus.FINISHED
        )

        assertEquals("1", copied.id) // Preserved
        assertEquals("Copied", copied.title) // Changed
        assertEquals(ReadingStatus.FINISHED, copied.status) // Changed
        assertEquals(original.authors, copied.authors) // Preserved
    }
}

