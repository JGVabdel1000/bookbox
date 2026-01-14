package he2b.be.letterbox.data.preferences

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour ThemeMode
 */
@RunWith(RobolectricTestRunner::class)
class ThemeModeTest {

    @Before
    fun setup() {
        // Pas d'initialisation nécessaire
    }

    @Test
    fun `test ThemeMode enum values`() {
        assertEquals(3, ThemeMode.values().size)
        assertTrue(ThemeMode.values().contains(ThemeMode.SYSTEM))
        assertTrue(ThemeMode.values().contains(ThemeMode.LIGHT))
        assertTrue(ThemeMode.values().contains(ThemeMode.DARK))
    }

    @Test
    fun `test ThemeMode valueOf`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.valueOf("SYSTEM"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.valueOf("LIGHT"))
        assertEquals(ThemeMode.DARK, ThemeMode.valueOf("DARK"))
    }

    @Test
    fun `test ThemeMode name`() {
        assertEquals("SYSTEM", ThemeMode.SYSTEM.name)
        assertEquals("LIGHT", ThemeMode.LIGHT.name)
        assertEquals("DARK", ThemeMode.DARK.name)
    }
}

