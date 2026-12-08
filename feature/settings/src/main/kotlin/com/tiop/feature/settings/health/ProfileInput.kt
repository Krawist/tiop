package com.tiop.feature.settings.health

import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.nutrition.DailyNeeds
import java.time.LocalDate

/** Reads a number the user wrote, with a comma or a point for decimals, such as « 72,5 »; `null` when it is not one. */
internal fun parseNumber(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

/** Reads a number the user wrote, as [parseNumber] does; `null` when it is not one or is out of [range]. */
internal fun parseNumber(text: String, range: ClosedFloatingPointRange<Double>): Double? =
    parseNumber(text)?.takeIf { it in range }

/** Reads one bound of a zone the user wrote: `null` when it is empty, a failure when it is not a positive number. */
internal fun parseBound(text: String): Result<Double?> = if (text.isBlank()) {
    Result.success(null)
} else {
    parseNumber(text)?.takeIf { it >= 0 }?.let { Result.success(it) } ?: Result.failure(NumberFormatException(text))
}

/**
 * Reads the [profile] and its [overrides], and creates the zones set by hand that keep its zones of [date] under
 * « Sur mesure »: one for each nutrient whose zone differs from the Maintain one, which « Sur mesure » uses for the
 * others.
 */
internal fun startingOverrides(
    needs: DailyNeeds,
    profile: NutritionProfile,
    date: LocalDate,
    overrides: Collection<NutrientZoneOverride>,
): Collection<NutrientZoneOverride> {
    // « Sur mesure » starts from the usual sport days, not from the activity of one day.
    val current = needs.zones(profile = profile, date = date, activity = null, overrides = overrides)
    val maintain = needs.zones(
        profile = profile.copy(goal = NutritionGoal.Maintain),
        date = date,
        activity = null,
        overrides = emptyList(),
    )
    return current.filter { (nutrient, zone) -> maintain[nutrient] != zone }
        .map { (nutrient, zone) -> NutrientZoneOverride(nutrient = nutrient, min = zone.min, max = zone.max) }
}
