package com.pharmaflow.ams.adjustment

import java.math.BigDecimal
import java.math.RoundingMode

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

/** 10.0 is shown as 10, and 2.5 stays 2.5. */
fun formatPercent(percent: Double): String =
    BigDecimal.valueOf(percent).stripTrailingZeros().toPlainString()
