package com.pharmaflow.ams.adjustment

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DateTimeException
import java.time.LocalDate

/** Whole number above zero, or null if the text is not a valid sales quantity. */
fun parseSalesQty(text: String): Int? =
    text.trim().toIntOrNull()?.takeIf { it > 0 }

/** Percentage above 0 and up to 100, or null if the text is not valid. */
fun parseAdjustmentPercent(text: String): Double? =
    text.trim().toDoubleOrNull()?.takeIf { it > 0.0 && it <= 100.0 }

/** Part units are dropped (19 at 10% = 1). BigDecimal avoids 375 at 18.4% giving 68 instead of 69. */
fun calculateAdjustmentQty(salesQty: Int, percent: Double): Int =
    BigDecimal(salesQty)
        .multiply(BigDecimal.valueOf(percent))
        .divide(BigDecimal(100), 0, RoundingMode.DOWN)
        .toInt()

fun isValidDate(day: String, month: String, year: String): Boolean {
    val d = day.trim().toIntOrNull() ?: return false
    val m = month.trim().toIntOrNull() ?: return false
    val y = year.trim().toIntOrNull()?.takeIf { it in 2000..2100 } ?: return false
    return try {
        LocalDate.of(y, m, d)
        true
    } catch (e: DateTimeException) {
        false
    }
}
