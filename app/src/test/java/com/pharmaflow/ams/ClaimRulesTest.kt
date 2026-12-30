package com.pharmaflow.ams

import com.pharmaflow.ams.adjustment.*
import org.junit.Assert.*
import org.junit.Test

class ClaimRulesTest {

    @Test
    fun adjustmentQty() {
        assertEquals(10, calculateAdjustmentQty(100, 10.0))
        assertEquals(1, calculateAdjustmentQty(19, 10.0))
        assertEquals(69, calculateAdjustmentQty(375, 18.4))
    }

    @Test
    fun salesQtyMustBeAPositiveWholeNumber() {
        assertEquals(10, parseSalesQty(" 10 "))
        listOf("", "10.5", "1,000", "abc", "0", "-5", "99999999999").forEach {
            assertNull(it, parseSalesQty(it))
        }
    }

    @Test
    fun percentMustBeAboveZeroAndUpTo100() {
        assertEquals(2.5, parseAdjustmentPercent("2.5")!!, 0.0)
        assertEquals(100.0, parseAdjustmentPercent("100")!!, 0.0)
        listOf("", "0", "-1", "500", "abc", "NaN").forEach {
            assertNull(it, parseAdjustmentPercent(it))
        }
    }

    @Test
    fun dateMustExist() {
        assertTrue(isValidDate("29", "2", "2028"))
        assertFalse(isValidDate("31", "2", "2026"))
        assertFalse(isValidDate("", "2", "2026"))
        assertFalse(isValidDate("1", "2", "26"))
    }
}
