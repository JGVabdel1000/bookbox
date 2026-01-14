package he2b.be.letterbox.model

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour Passage
 */
@RunWith(RobolectricTestRunner::class)
class PassageTest {

    @Before
    fun setup() {
        // Pas d'initialisation nécessaire
    }

    @Test
    fun `test Passage creation with all fields`() {
        val passage = Passage(
            id = 1,
            bookId = "book123",
            page = 42,
            excerpt = "This is a test excerpt",
            note = "This is a note",
            createdAt = 1234567890L
        )

        assertEquals(1, passage.id)
        assertEquals("book123", passage.bookId)
        assertEquals(42, passage.page)
        assertEquals("This is a test excerpt", passage.excerpt)
        assertEquals("This is a note", passage.note)
        assertEquals(1234567890L, passage.createdAt)
    }

    @Test
    fun `test Passage creation with minimal fields`() {
        val passage = Passage(
            bookId = "book123",
            page = null,
            excerpt = "Test excerpt",
            note = null
        )

        assertEquals(0, passage.id)
        assertEquals("book123", passage.bookId)
        assertNull(passage.page)
        assertEquals("Test excerpt", passage.excerpt)
        assertNull(passage.note)
        assertTrue(passage.createdAt > 0) // Should be current timestamp
    }

    @Test
    fun `test Passage with null page`() {
        val passage = Passage(
            bookId = "book123",
            page = null,
            excerpt = "Test excerpt",
            note = null
        )

        assertNull(passage.page)
    }

    @Test
    fun `test Passage with null note`() {
        val passage = Passage(
            bookId = "book123",
            page = null,
            excerpt = "Test excerpt",
            note = null
        )

        assertNull(passage.note)
    }

    @Test
    fun `test Passage with empty excerpt`() {
        val passage = Passage(
            bookId = "book123",
            page = null,
            excerpt = "",
            note = null
        )

        assertEquals("", passage.excerpt)
    }

    @Test
    fun `test Passage with long excerpt`() {
        val longExcerpt = "A".repeat(1000)
        val passage = Passage(
            bookId = "book123",
            page = null,
            excerpt = longExcerpt,
            note = null
        )

        assertEquals(1000, passage.excerpt.length)
    }
}

