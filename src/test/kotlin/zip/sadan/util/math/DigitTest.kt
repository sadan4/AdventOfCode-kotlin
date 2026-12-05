package zip.sadan.util.math

import kotlin.test.Test;
import kotlin.test.assertEquals

class DigitTest {
    @Test
    fun `maps digits correctly`() {
        assertEquals(234L, 123L.mapDigits {
            it + 1
        })
    }

    @Test
    fun `handles 0 in mapped digits`() {
        assertEquals(515L, 404L.mapDigits {
            it + 1
        })
        assertEquals(444L, 404L.mapDigits {
            if (it == 0L) {
                4L
            } else {
                it
            }
        })
    }

    @Test
    fun `leftFoldDigits with radix`() {
        ArrayList<Int>().apply {
            173.leftFoldDigits(init = Unit, radix = 8) { _, d ->
                add(d)
            }
            assertEquals(listOf(2, 5, 5), this);
        }
        ArrayList<Int>().apply {
            999.leftFoldDigits(init = Unit, radix = 8) { _, d ->
                add(d)
            }
            assertEquals(listOf(1, 7, 4, 7), this);
        }
    }

    @Test
    fun `counts digits`() {
        assertEquals(3, countDigits(123L))
        assertEquals(3, countDigits(123))
    }

    @Test
    fun `0 is one digit long`() {
        assertEquals(1, countDigits(0))
        assertEquals(1, countDigits(0L))
    }
}