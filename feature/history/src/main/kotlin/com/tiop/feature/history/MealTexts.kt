package com.tiop.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.engine.meal.MealOrigin
import java.text.NumberFormat
import java.util.Locale

/** Returns the line under a meal: where it came from, and what is left of its dish when cooked at home. */
@Composable
internal fun mealMeta(row: MealRow): String {
    val origin = stringResource(
        when (row.meal.origin) {
            MealOrigin.Cooked -> R.string.history_cooked
            MealOrigin.Leftover -> R.string.history_leftover
            MealOrigin.Bought -> R.string.history_bought
            MealOrigin.Snack -> R.string.history_snack
        },
    )
    return row.leftoverPortions?.let { left ->
        val portions = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            maximumFractionDigits = 1
        }.format(left)
        // « 1 portion », « 1,5 portions »: the plural comes from 2 on in French and above 1 in English alike.
        val text = pluralStringResource(R.plurals.history_left, if (left <= 1.0) 1 else 2, portions)
        stringResource(R.string.history_meta, origin, text)
    } ?: origin
}
