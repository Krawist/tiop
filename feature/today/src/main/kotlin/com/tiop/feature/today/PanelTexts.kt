package com.tiop.feature.today

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.data.pantry.QuickDish
import com.tiop.core.design.component.priceText
import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.tip.NutritionTip
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Returns the short line on the photo of a suggested [dish]: its time to cook, that it is a leftover, or its price;
 * `null` when there is nothing to say.
 */
@Composable
internal fun suggestionChip(dish: SuggestedDish): String? = when (dish.kind) {
    SuggestionKind.Leftover -> stringResource(R.string.today_tag_leftover)
    SuggestionKind.Cook -> dish.minutes?.let { stringResource(R.string.today_minutes, it) }
    SuggestionKind.Buy -> dish.buy?.let { priceText(it.priceFcfa) }
}

/** Returns until when a leftover good until [goodUntil] must be eaten, seen on [today]: « À finir d'ici jeudi ». */
@Composable
internal fun leftoverDeadline(goodUntil: LocalDate, today: LocalDate): String = when (goodUntil) {
    today -> stringResource(R.string.today_leftover_today)
    today.plusDays(1) -> stringResource(R.string.today_leftover_tomorrow)
    else -> stringResource(
        R.string.today_leftover_until,
        goodUntil.format(DateTimeFormatter.ofPattern("EEEE", LocalConfiguration.current.locales[0])),
    )
}

/**
 * Returns the line under a quick [dish]: its time, then whether « Ton frigo » has everything, how many ingredients
 * are missing, or its source when the fridge is empty.
 */
@Composable
internal fun quickMeta(dish: QuickDish): String {
    val minutes = stringResource(R.string.today_minutes, dish.summary.dish.prepMinutes ?: 0)
    val detail = when (val missing = dish.missing) {
        null -> dish.summary.source
        0 -> stringResource(R.string.today_quick_ready)
        else -> pluralStringResource(R.plurals.today_quick_missing, missing, missing)
    }
    return detail?.let { stringResource(R.string.today_meta_join, minutes, it) } ?: minutes
}

/** Returns the line under a [dish] to buy nearby: its place, then how far on foot or until when it is open. */
@Composable
internal fun nearbySubtitle(dish: NearbyDish): String {
    val closesAt = dish.closesAt
    return when {
        dish.minutes != null -> stringResource(R.string.today_nearby_walk, dish.placeName, dish.minutes)
        closesAt != null -> stringResource(
            R.string.today_nearby_until,
            dish.placeName,
            closesAt.format(DateTimeFormatter.ofPattern("HH:mm", LocalConfiguration.current.locales[0])),
        )
        else -> dish.placeName
    }
}

/** Returns what the [meals] logged today brought, such as « 1 repas noté aujourd'hui · 850 kcal ». */
@Composable
internal fun glanceText(meals: Int, energy: Double?): String {
    val logged = pluralStringResource(R.plurals.today_glance_meals, meals, meals)
    return energy?.let {
        val kilocalories = NumberFormat.getIntegerInstance(LocalConfiguration.current.locales[0]).format(it.toLong())
        stringResource(R.string.today_glance_energy, logged, kilocalories)
    } ?: logged
}

/** Returns the text of the [tip] of « Le savais-tu ? ». */
@StringRes
internal fun tipText(tip: NutritionTip): Int = when (tip) {
    NutritionTip.GreensIron -> R.string.today_tip_iron
    NutritionTip.GreensFibre -> R.string.today_tip_fibre
    NutritionTip.ProteinEachMeal -> R.string.today_tip_protein_each
    NutritionTip.ProteinFewMeals -> R.string.today_tip_protein_few
    NutritionTip.VitaminCWithLeaves -> R.string.today_tip_vitamin_c
    NutritionTip.SaltCubes -> R.string.today_tip_salt
    NutritionTip.CalciumSmallFish -> R.string.today_tip_calcium
    NutritionTip.PotassiumPlantain -> R.string.today_tip_potassium
}
