package com.pharmaflow.ams.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.pharmaflow.ams.R

@OptIn(ExperimentalTextApi::class)
private fun figtree(weight: FontWeight) = Font(
    resId = R.font.figtree,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

private val Figtree = FontFamily(
    figtree(FontWeight.Normal),
    figtree(FontWeight.Medium),
    figtree(FontWeight.SemiBold),
    figtree(FontWeight.Bold)
)

private val base = Typography()

private fun TextStyle.figtree(weight: FontWeight? = null) =
    copy(fontFamily = Figtree, fontWeight = weight ?: fontWeight)

val Typography = Typography(
    displayLarge = base.displayLarge.figtree(),
    displayMedium = base.displayMedium.figtree(),
    displaySmall = base.displaySmall.figtree(),
    headlineLarge = base.headlineLarge.figtree(FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.figtree(FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.figtree(FontWeight.SemiBold),
    titleLarge = base.titleLarge.figtree(FontWeight.SemiBold),
    titleMedium = base.titleMedium.figtree(FontWeight.SemiBold),
    titleSmall = base.titleSmall.figtree(FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.figtree(),
    bodyMedium = base.bodyMedium.figtree(),
    bodySmall = base.bodySmall.figtree(),
    labelLarge = base.labelLarge.figtree(FontWeight.SemiBold),
    labelMedium = base.labelMedium.figtree(),
    labelSmall = base.labelSmall.figtree()
)
