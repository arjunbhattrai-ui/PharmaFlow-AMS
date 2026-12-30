package com.pharmaflow.ams.date

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** A Bikram Sambat date. Month is 1 (Baishakh) to 12 (Chaitra). */
data class NepaliDate(val year: Int, val month: Int, val day: Int) {

    override fun toString() = "$day ${NepaliCalendar.monthName(month)} $year"
}

/**
 * Converts between Bikram Sambat and the international calendar, for BS 2070 to 2090.
 *
 * BS month lengths follow no formula; they are published for each year. Up to 2083 these match
 * all seven published calendars they were checked against. From 2084 the sources start to
 * differ, so compare those rows with the official calendar when it comes out.
 */
object NepaliCalendar {

    private const val FIRST_YEAR = 2070

    private val firstDay = LocalDate.of(2013, 4, 14) // 1 Baishakh 2070

    private val monthNames = listOf(
        "Baishakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
        "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )

    private val monthLengths = arrayOf(
        intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30), // 2070
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30), // 2071
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30), // 2072
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31), // 2073
        intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30), // 2074
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30), // 2075
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30), // 2076
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31), // 2077
        intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30), // 2078
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30), // 2079
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30), // 2080
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31), // 2081
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30), // 2082
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30), // 2083
        intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 30, 30), // 2084
        intArrayOf(31, 32, 31, 32, 30, 31, 30, 30, 29, 30, 30, 30), // 2085
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30), // 2086
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 30, 29, 30, 30, 30), // 2087
        intArrayOf(30, 31, 32, 32, 30, 31, 30, 30, 29, 30, 30, 30), // 2088
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30), // 2089
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30) // 2090
    )

    val years = FIRST_YEAR until FIRST_YEAR + monthLengths.size

    private val lastDay = firstDay.plusDays(monthLengths.sumOf { it.sum() } - 1L)

    fun monthName(month: Int): String = monthNames[month - 1]

    fun monthLength(year: Int, month: Int): Int = monthLengths[year - FIRST_YEAR][month - 1]

    /** Null when the date is outside the supported years. */
    fun fromAd(date: LocalDate): NepaliDate? {
        if (date < firstDay || date > lastDay) return null

        var days = (date.toEpochDay() - firstDay.toEpochDay()).toInt()
        for (year in years) {
            for (month in 1..12) {
                val length = monthLength(year, month)
                if (days < length) return NepaliDate(year, month, days + 1)
                days -= length
            }
        }
        return null
    }

    fun toAd(date: NepaliDate): LocalDate {
        var days = date.day - 1L
        for (year in FIRST_YEAR until date.year) days += monthLengths[year - FIRST_YEAR].sum()
        for (month in 1 until date.month) days += monthLength(date.year, month)
        return firstDay.plusDays(days)
    }
}

private val adFormat = DateTimeFormatter.ofPattern("dd MMM yyyy")

/** 30 Dec 2026 */
fun LocalDate.formatAd(): String = format(adFormat)

/** 15 Poush 2083, or the international date when it is outside the supported years. */
fun LocalDate.formatBs(): String = NepaliCalendar.fromAd(this)?.toString() ?: formatAd()
