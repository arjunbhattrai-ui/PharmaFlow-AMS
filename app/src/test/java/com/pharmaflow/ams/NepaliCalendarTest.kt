package com.pharmaflow.ams

import com.pharmaflow.ams.date.*
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class NepaliCalendarTest {

    @Test
    fun knownDates() {
        // Nepali New Year days, and one ordinary day
        mapOf(
            LocalDate.of(2013, 4, 14) to NepaliDate(2070, 1, 1),
            LocalDate.of(2023, 4, 14) to NepaliDate(2080, 1, 1),
            LocalDate.of(2024, 4, 13) to NepaliDate(2081, 1, 1),
            LocalDate.of(2025, 4, 14) to NepaliDate(2082, 1, 1),
            LocalDate.of(2026, 4, 14) to NepaliDate(2083, 1, 1),
            LocalDate.of(2026, 12, 30) to NepaliDate(2083, 9, 15)
        ).forEach { (ad, bs) ->
            assertEquals(bs, NepaliCalendar.fromAd(ad))
            assertEquals(ad, NepaliCalendar.toAd(bs))
        }
        assertEquals("15 Poush 2083", LocalDate.of(2026, 12, 30).formatBs())
    }

    @Test
    fun everyDayConvertsBothWaysInOrder() {
        var ad = NepaliCalendar.toAd(NepaliDate(NepaliCalendar.years.first, 1, 1))
        for (year in NepaliCalendar.years) {
            for (month in 1..12) {
                for (day in 1..NepaliCalendar.monthLength(year, month)) {
                    val bs = NepaliDate(year, month, day)
                    assertEquals(bs, NepaliCalendar.fromAd(ad))
                    assertEquals(ad, NepaliCalendar.toAd(bs))
                    ad = ad.plusDays(1)
                }
            }
        }
        assertNull(NepaliCalendar.fromAd(ad))
    }

    @Test
    fun datesOutsideTheTableShowTheInternationalDate() {
        assertNull(NepaliCalendar.fromAd(LocalDate.of(2013, 4, 13)))
        assertEquals(LocalDate.of(1970, 1, 1).formatAd(), LocalDate.of(1970, 1, 1).formatBs())
    }
}
