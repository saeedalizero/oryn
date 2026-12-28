package com.saeedalizero.oryn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockFaceCatalogTest {
    @Test fun catalogContains114Faces() {
        assertEquals(114, ClockFaceCatalog.WATCH_FACE_COUNT)
        assertEquals(108, ClockFaceCatalog.DIGITAL_FACE_COUNT)
    }

    @Test fun sixDigitalFontStylesHaveEighteenFacesEach() {
        val counts = IntArray(6)
        for (page in 0 until ClockFaceCatalog.DIGITAL_FACE_COUNT) {
            counts[ClockFaceCatalog.styleIndex(page)]++
        }
        for (count in counts) assertEquals(18, count)
    }

    @Test fun finalSixPagesAreAnalogFaces() {
        for (page in 0 until 108) assertFalse(ClockFaceCatalog.isAnalog(page))
        for (page in 108 until 114) assertTrue(ClockFaceCatalog.isAnalog(page))
    }
}
