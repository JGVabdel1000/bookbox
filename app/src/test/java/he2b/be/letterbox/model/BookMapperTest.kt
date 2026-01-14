package he2b.be.letterbox.model

import he2b.be.letterbox.network.OpenLibraryBook
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour BookMapper
 */
@RunWith(RobolectricTestRunner::class)
class BookMapperTest {

    @Before
    fun setup() {
        // Pas d'initialisation nécessaire pour les tests de mapper
    }

    @Test
    fun `test toBook with minimal data`() {
        val openLibraryBook = OpenLibraryBook(
            key = "/works/OL123456W",
            title = "Test Book",
            author_name = listOf("Test Author"),
            cover_i = 12345,
            isbn = listOf("1234567890"),
            first_publish_year = 2020,
            edition_count = 1,
            language = listOf("eng"),
            publisher = listOf("Test Publisher"),
            has_fulltext = false,
            ebook_access = "no_ebook",
            cover_edition_key = "OL123456M",
            publish_year = null
        )

        val book = openLibraryBook.toBook()

        assertEquals("OL123456W", book.id)
        assertEquals("Test Book", book.title)
        assertEquals(listOf("Test Author"), book.authors)
        assertEquals("1234567890", book.isbn)
        assertEquals("https://covers.openlibrary.org/b/id/12345-M.jpg", book.coverUrl)
        assertEquals("2020", book.publishedDate)
        assertEquals(1, book.editionCount)
        assertEquals(listOf("eng"), book.languages)
        assertEquals("Test Publisher", book.publisher)
        assertEquals(false, book.hasFulltext)
        assertEquals("no_ebook", book.ebookAccess)
        assertEquals("OL123456M", book.coverEditionKey)
        assertEquals(ReadingStatus.TO_READ, book.status)
        assertEquals(false, book.isFavorite)
    }

    @Test
    fun `test toBook with null title uses default`() {
        val openLibraryBook = OpenLibraryBook(
            key = "/works/OL123456W",
            title = null,
            author_name = null,
            cover_i = null,
            isbn = null,
            first_publish_year = null,
            edition_count = null,
            language = null,
            publisher = null,
            has_fulltext = null,
            ebook_access = null,
            cover_edition_key = null,
            publish_year = null
        )

        val book = openLibraryBook.toBook()

        assertEquals("Titre inconnu", book.title)
    }

    @Test
    fun `test toBook with multiple authors`() {
        val openLibraryBook = OpenLibraryBook(
            key = "/works/OL123456W",
            title = "Test Book",
            author_name = listOf("Author 1", "Author 2", "Author 3"),
            cover_i = null,
            isbn = null,
            first_publish_year = null,
            edition_count = null,
            language = null,
            publisher = null,
            has_fulltext = null,
            ebook_access = null,
            cover_edition_key = null,
            publish_year = null
        )

        val book = openLibraryBook.toBook()

        assertEquals(3, book.authors?.size)
        assertTrue(book.authors?.contains("Author 1") == true)
        assertTrue(book.authors?.contains("Author 2") == true)
        assertTrue(book.authors?.contains("Author 3") == true)
    }

    @Test
    fun `test toBook with multiple ISBNs takes first`() {
        val openLibraryBook = OpenLibraryBook(
            key = "/works/OL123456W",
            title = "Test Book",
            author_name = null,
            cover_i = null,
            isbn = listOf("1234567890", "0987654321", "1122334455"),
            first_publish_year = null,
            edition_count = null,
            language = null,
            publisher = null,
            has_fulltext = null,
            ebook_access = null,
            cover_edition_key = null,
            publish_year = null
        )

        val book = openLibraryBook.toBook()

        assertEquals("1234567890", book.isbn)
    }

    @Test
    fun `test toBook with work key without prefix`() {
        val openLibraryBook = OpenLibraryBook(
            key = "OL123456W",
            title = "Test Book",
            author_name = null,
            cover_i = null,
            isbn = null,
            first_publish_year = null,
            edition_count = null,
            language = null,
            publisher = null,
            has_fulltext = null,
            ebook_access = null,
            cover_edition_key = null,
            publish_year = null
        )

        val book = openLibraryBook.toBook()

        assertEquals("OL123456W", book.id)
    }

    @Test
    fun `test toBook with null key uses unknown_id`() {
        val openLibraryBook = OpenLibraryBook(
            key = null,
            title = "Test Book",
            author_name = null,
            cover_i = null,
            isbn = null,
            first_publish_year = null,
            edition_count = null,
            language = null,
            publisher = null,
            has_fulltext = null,
            ebook_access = null,
            cover_edition_key = null,
            publish_year = null
        )

        val book = openLibraryBook.toBook()

        assertEquals("unknown_id", book.id)
    }

    @Test
    fun `test toBook cover URL generation`() {
        val openLibraryBook = OpenLibraryBook(
            key = "/works/OL123456W",
            title = "Test Book",
            author_name = null,
            cover_i = 98765,
            isbn = null,
            first_publish_year = null,
            edition_count = null,
            language = null,
            publisher = null,
            has_fulltext = null,
            ebook_access = null,
            cover_edition_key = null,
            publish_year = null
        )

        val book = openLibraryBook.toBook()

        assertEquals("https://covers.openlibrary.org/b/id/98765-M.jpg", book.coverUrl)
    }

    @Test
    fun `test toBook with null cover_i has null coverUrl`() {
        val openLibraryBook = OpenLibraryBook(
            key = "/works/OL123456W",
            title = "Test Book",
            author_name = null,
            cover_i = null,
            isbn = null,
            first_publish_year = null,
            edition_count = null,
            language = null,
            publisher = null,
            has_fulltext = null,
            ebook_access = null,
            cover_edition_key = null,
            publish_year = null
        )

        val book = openLibraryBook.toBook()

        assertNull(book.coverUrl)
    }
}

