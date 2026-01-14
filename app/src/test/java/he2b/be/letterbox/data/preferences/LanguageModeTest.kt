package he2b.be.letterbox.data.preferences

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour LanguageMode
 */
@RunWith(RobolectricTestRunner::class)
class LanguageModeTest {

    @Before
    fun setup() {
        // Pas d'initialisation nécessaire
    }

    @Test
    fun `test LanguageMode enum values`() {
        assertEquals(2, LanguageMode.values().size)
        assertTrue(LanguageMode.values().contains(LanguageMode.ENGLISH))
        assertTrue(LanguageMode.values().contains(LanguageMode.FRENCH))
    }

    @Test
    fun `test LanguageMode valueOf`() {
        assertEquals(LanguageMode.ENGLISH, LanguageMode.valueOf("ENGLISH"))
        assertEquals(LanguageMode.FRENCH, LanguageMode.valueOf("FRENCH"))
    }

    @Test
    fun `test LanguageMode name`() {
        assertEquals("ENGLISH", LanguageMode.ENGLISH.name)
        assertEquals("FRENCH", LanguageMode.FRENCH.name)
    }
}

