package com.tiop.core.design.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R
import com.tiop.core.engine.model.NutrientZone

/**
 * Returns the good zone of the [figure] with what is missing or exceeding, such as « Bon entre 86 et 158 g · il manque
 * 8 g au minimum »; the zone of a nutrient to [limit] starts at zero. Says why when the amount or the zone is unknown.
 */
@Composable
@ReadOnlyComposable
fun zoneDetail(figure: NutrientFigure, limit: Boolean): String {
    val zone = figure.zone
    val amount = figure.amount
    return when {
        zone == null -> stringResource(R.string.nutrient_zone_unknown)
        amount == null -> stringResource(R.string.nutrient_amount_unknown)
        else -> listOfNotNull(
            zoneSentence(zone = zone, unit = figure.unit, limit = limit),
            zoneGap(amount = amount, zone = zone, unit = figure.unit, limit = limit),
        ).joinToString(" · ")
    }
}

/** Returns how far the [amount] is outside its [zone], such as « il manque 8 g au minimum »; `null` inside it. */
@Composable
@ReadOnlyComposable
private fun zoneGap(amount: Double, zone: NutrientZone, unit: NutrientUnit, limit: Boolean): String? {
    val min = zone.min?.takeUnless { limit }
    val max = zone.max
    return when {
        min != null && amount < min -> stringResource(R.string.nutrient_gap_missing, amountText(min - amount, unit))
        max != null && amount > max -> stringResource(R.string.nutrient_gap_excess, amountText(amount - max, unit))
        else -> null
    }
}
