package com.tiop.core.design.nutrition

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/** Returns the word of [status], such as « Pas assez ». */
@Composable
@ReadOnlyComposable
internal fun statusWord(status: NutrientStatus): String = when (status) {
    NutrientStatus.NotEnough -> stringResource(R.string.nutrient_status_not_enough)
    NutrientStatus.Good -> stringResource(R.string.nutrient_status_good)
    NutrientStatus.Excess -> stringResource(R.string.nutrient_status_excess)
}

/** Returns the icon of [status]: an arrow down, a check or an arrow up. */
@DrawableRes
internal fun statusIcon(status: NutrientStatus): Int = when (status) {
    NutrientStatus.NotEnough -> R.drawable.ic_status_not_enough
    NutrientStatus.Good -> R.drawable.ic_status_good
    NutrientStatus.Excess -> R.drawable.ic_status_excess
}

/** Returns a number in the app's language with at most [decimals] decimals, such as « 1,55 ». */
@Composable
@ReadOnlyComposable
fun decimalText(value: Double, decimals: Int): String {
    val format = NumberFormat.getNumberInstance(amountLocale())
    format.maximumFractionDigits = decimals
    return format.format(value)
}

/** Returns the locale the amounts are written in, the app's. */
@Composable
@ReadOnlyComposable
private fun amountLocale(): Locale = LocalConfiguration.current.locales[0]

/** Returns the [amount] alone, such as « 2 280 », or « — » when it is unknown. */
@Composable
@ReadOnlyComposable
fun amountNumber(amount: Double?): String =
    amount?.let { formatAmount(amount = it, locale = amountLocale()) } ?: stringResource(R.string.nutrient_unknown)

/** Returns the [amount] with its [unit], such as « 520 mg », or « — » when it is unknown. */
@Composable
@ReadOnlyComposable
fun amountText(amount: Double?, unit: NutrientUnit): String = amount?.let {
    stringResource(
        R.string.nutrient_amount,
        formatAmount(amount = it, locale = amountLocale()),
        stringResource(unit.symbol),
    )
} ?: stringResource(R.string.nutrient_unknown)

/** Returns the [amount] as TalkBack reads it, such as « 78 grammes ». */
@Composable
internal fun spokenAmount(amount: Double?, unit: NutrientUnit): String = amount?.let {
    pluralStringResource(unit.spoken, it.roundToInt(), formatAmount(amount = it, locale = amountLocale()))
} ?: stringResource(R.string.nutrient_unknown_spoken)

/**
 * Returns the sentence of a good [zone], such as « Bon entre 1 000 et 2 500 mg », « Bon dès 90 mg » or « Bon jusqu'à
 * 5 g »; the zone of a nutrient to [limit] always starts at zero. [withUnit] `false` leaves the unit out, as TalkBack
 * reads it.
 */
@Composable
@ReadOnlyComposable
internal fun zoneSentence(zone: NutrientZone, unit: NutrientUnit, limit: Boolean, withUnit: Boolean = true): String {
    val min = zone.min?.takeUnless { limit }
    val max = zone.max
    return when {
        min != null && max != null ->
            stringResource(R.string.nutrient_zone_between, amountNumber(min), boundText(max, unit, withUnit))
        min != null -> stringResource(R.string.nutrient_zone_from, boundText(min, unit, withUnit))
        max != null -> stringResource(R.string.nutrient_zone_up_to, boundText(max, unit, withUnit))
        else -> ""
    }
}

/** Returns the range of a good [zone], such as « 86–158 g », « dès 90 mg » or « jusqu'à 5 g ». */
@Composable
@ReadOnlyComposable
fun zoneRange(zone: NutrientZone, unit: NutrientUnit): String {
    val min = zone.min
    val max = zone.max
    return when {
        min != null && max != null ->
            stringResource(R.string.nutrient_range_between, amountNumber(min), amountText(max, unit))
        min != null -> stringResource(R.string.nutrient_range_from, amountText(min, unit))
        max != null -> stringResource(R.string.nutrient_range_up_to, amountText(max, unit))
        else -> ""
    }
}

/** Returns [amount] with its [unit] when [withUnit], alone otherwise. */
@Composable
@ReadOnlyComposable
private fun boundText(amount: Double, unit: NutrientUnit, withUnit: Boolean): String =
    if (withUnit) amountText(amount, unit) else amountNumber(amount)
