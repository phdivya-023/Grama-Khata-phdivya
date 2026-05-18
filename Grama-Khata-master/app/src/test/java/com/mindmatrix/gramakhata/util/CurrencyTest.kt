package com.mindmatrix.gramakhata.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyTest {
    @Test
    fun parsesWholeRupeesToPaise() {
        assertEquals(12500L, "125".toPaiseOrNull())
    }

    @Test
    fun parsesDecimalRupeesToPaise() {
        assertEquals(12550L, "125.50".toPaiseOrNull())
    }

    @Test
    fun rejectsBlankOrZeroAmounts() {
        assertNull("".toPaiseOrNull())
        assertNull("0".toPaiseOrNull())
    }
}
