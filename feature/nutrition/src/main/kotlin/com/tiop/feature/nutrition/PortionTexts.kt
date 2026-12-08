package com.tiop.feature.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import java.text.NumberFormat

private const val PORTION_DIGITS = 2

/** Returns how many usual portions of the user are shown, such as « Pour 1,5 portion ». */
@Composable
internal fun portionsText(portions: Double): String {
    val format = NumberFormat.getNumberInstance(LocalConfiguration.current.locales[0])
    format.maximumFractionDigits = PORTION_DIGITS
    // French keeps the singular below two (« 1,5 portion »); the plural rules only take whole numbers.
    return pluralStringResource(R.plurals.nutrition_portions, portions.toInt(), format.format(portions))
}
