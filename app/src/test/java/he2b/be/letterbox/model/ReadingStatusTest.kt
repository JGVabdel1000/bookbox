
package he2b.be.letterbox.model

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour ReadingStatus
 */
@RunWith(RobolectricTestRunner::class)
class ReadingStatusTest {

    @Before
    fun setup() {
        // Pas d'initialisation nécessaire
    }
    fun `test ReadingStatus enum values`() {
        assertEquals(3, ReadingStatus.values().size)
        assertTrue(ReadingStatus.values().contains(ReadingStatus.TO_READ))
        assertTrue(ReadingStatus.values().contains(ReadingStatus.READING))
        assertTrue(ReadingStatus.values().contains(ReadingStatus.FINISHED))
    }

    @Test
    fun `test ReadingStatus valueOf`() {
        assertEquals(ReadingStatus.TO_READ, ReadingStatus.valueOf("TO_READ"))
        assertEquals(ReadingStatus.READING, ReadingStatus.valueOf("READING"))
        assertEquals(ReadingStatus.FINISHED, ReadingStatus.valueOf("FINISHED"))
    }
}

