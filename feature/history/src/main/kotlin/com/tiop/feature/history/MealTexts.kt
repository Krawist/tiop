package com.tiop.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.week.WeekRemark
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

/** Returns what Tiop says of the week: its [remark], with the name of the [repeatedDish] it may name. */
@Composable
internal fun remarkText(remark: WeekRemark, repeatedDish: String?): String = when (remark) {
    WeekRemark.Empty -> stringResource(R.string.history_remark_empty)
    is WeekRemark.NoGreen -> remark.days?.let { stringResource(R.string.history_remark_no_green, it) }
        ?: stringResource(R.string.history_remark_no_green_yet)
    is WeekRemark.MissingProtein -> pluralStringResource(R.plurals.history_remark_protein, remark.meals, remark.meals)
    is WeekRemark.RepeatedDish -> stringResource(
        R.string.history_remark_repeated,
        repeatedDish ?: stringResource(R.string.history_removed_dish),
    )
    WeekRemark.Balanced -> stringResource(R.string.history_remark_balanced)
}
