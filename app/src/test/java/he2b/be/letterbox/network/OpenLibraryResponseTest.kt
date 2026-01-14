package he2b.be.letterbox.network

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour les data classes OpenLibrary
 */
@RunWith(RobolectricTestRunner::class)
class OpenLibraryResponseTest {

    @Before
    fun setup() {
        // Pas d'initialisation nécessaire
    }

    @Test
    fun `test OpenLibraryResponse creation`() {
        val book = OpenLibraryBook(
            key = "/works/OL123W",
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
            cover_edition_key = "OL123M",
            publish_year = null
        )

        val response = OpenLibraryResponse(
            docs = listOf(book)
        )

        assertEquals(1, response.docs?.size)
        assertEquals("Test Book", response.docs?.get(0)?.title)
    }

    @Test
    fun `test OpenLibraryBook with minimal data`() {
        val book = OpenLibraryBook(
            key = "/works/OL123W",
            title = "Test",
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

        assertEquals("/works/OL123W", book.key)
        assertEquals("Test", book.title)
        assertNull(book.author_name)
        assertNull(book.cover_i)
    }

    @Test
    fun `test OpenLibraryBook with full data`() {
        val book = OpenLibraryBook(
            key = "/works/OL123W",
            title = "Harry Potter",
            author_name = listOf("J.K. Rowling"),
            cover_i = 12345,
            isbn = listOf("9780545010221"),
            first_publish_year = 1997,
            edition_count = 50,
            language = listOf("eng", "fre"),
            publisher = listOf("Bloomsbury"),
            has_fulltext = true,
            ebook_access = "public",
            cover_edition_key = "OL123M",
            publish_year = listOf(1997, 1998)
        )

        assertEquals("Harry Potter", book.title)
        assertEquals(listOf("J.K. Rowling"), book.author_name)
        assertEquals(12345, book.cover_i)
        assertEquals(listOf("9780545010221"), book.isbn)
        assertEquals(1997, book.first_publish_year)
        assertEquals(50, book.edition_count)
        assertEquals(2, book.language?.size)
        assertEquals("Bloomsbury", book.publisher?.get(0))
        assertTrue(book.has_fulltext!!)
        assertEquals("public", book.ebook_access)
    }

    @Test
    fun `test OpenLibraryWorkResponse creation`() {
        val authorRef = AuthorRef(key = "/authors/OL123A")
        val workAuthor = WorkAuthor(author = authorRef)
        val workResponse = OpenLibraryWorkResponse(
            title = "Test Work",
            description = "Test Description",
            subjects = listOf("Fiction", "Adventure"),
            subject_people = null,
            subject_places = null,
            covers = null,
            authors = listOf(workAuthor),
            first_publish_date = "1997",
            excerpts = null
        )

        assertEquals("Test Work", workResponse.title)
        assertEquals("Test Description", workResponse.description)
        assertEquals(2, workResponse.subjects?.size)
        assertEquals("/authors/OL123A", workResponse.authors?.get(0)?.author?.key)
        assertEquals("1997", workResponse.first_publish_date)
    }

    @Test
    fun `test OpenLibraryEditionResponse creation`() {
        val authorRef = AuthorRef(key = "/authors/OL123A")
        val languageRef = LanguageRef(key = "/languages/eng")
        val editionResponse = OpenLibraryEditionResponse(
            title = "Test Edition",
            authors = listOf(authorRef),
            publishers = listOf("Test Publisher"),
            publish_date = "January 1997",
            isbn_13 = listOf("9780545010221"),
            isbn_10 = listOf("0545010225"),
            number_of_pages = 300,
            covers = listOf(12345),
            languages = listOf(languageRef),
            description = "Test description"
        )

        assertEquals("Test Edition", editionResponse.title)
        assertEquals("Test Publisher", editionResponse.publishers?.get(0))
        assertEquals("January 1997", editionResponse.publish_date)
        assertEquals(300, editionResponse.number_of_pages)
        assertEquals("/languages/eng", editionResponse.languages?.get(0)?.key)
        assertEquals(12345, editionResponse.covers?.get(0))
    }

    @Test
    fun `test OpenLibraryAuthorResponse creation`() {
        val authorResponse = OpenLibraryAuthorResponse(
            name = "Test Author",
            bio = "Test bio",
            photos = listOf(12345)
        )

        assertEquals("Test Author", authorResponse.name)
        assertEquals("Test bio", authorResponse.bio)
        assertEquals(12345, authorResponse.photos?.get(0))
    }

    @Test
    fun `test RatingSummary creation`() {
        val rating = RatingSummary(
            average = 4.5,
            count = 1000
        )

        assertEquals(4.5, rating.average!!, 0.01)
        assertEquals(1000, rating.count)
    }

    @Test
    fun `test OpenLibraryRatingsResponse creation`() {
        val summary = RatingSummary(average = 4.2, count = 500)
        val ratingsResponse = OpenLibraryRatingsResponse(
            summary = summary
        )

        assertEquals(4.2, ratingsResponse.summary?.average!!, 0.01)
        assertEquals(500, ratingsResponse.summary?.count)
    }

    @Test
    fun `test ExcerptInfo creation`() {
        val excerpt = ExcerptInfo(
            excerpt = "This is a test excerpt",
            comment = "First sentence"
        )

        assertEquals("This is a test excerpt", excerpt.excerpt)
        assertEquals("First sentence", excerpt.comment)
    }

    @Test
    fun `test OpenLibraryExcerptsResponse creation`() {
        val excerpt = ExcerptInfo(
            excerpt = "Test excerpt",
            comment = null
        )
        val excerptsResponse = OpenLibraryExcerptsResponse(
            excerpts = listOf(excerpt)
        )

        assertEquals(1, excerptsResponse.excerpts?.size)
        assertEquals("Test excerpt", excerptsResponse.excerpts?.get(0)?.excerpt)
    }

    @Test
    fun `test AuthorRef creation`() {
        val authorRef = AuthorRef(key = "/authors/OL123A")
        
        assertEquals("/authors/OL123A", authorRef.key)
    }

    @Test
    fun `test LanguageRef creation`() {
        val languageRef = LanguageRef(key = "/languages/eng")
        
        assertEquals("/languages/eng", languageRef.key)
    }

    @Test
    fun `test empty OpenLibraryResponse`() {
        val response = OpenLibraryResponse(
            docs = emptyList()
        )

        assertTrue(response.docs?.isEmpty()!!)
    }
}
