package com.tiop.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Sex
import java.text.NumberFormat
import java.time.DayOfWeek

private const val CENTIMETRES_PER_METRE = 100.0

/** Returns the name of the [goal], such as « Maintien ». */
@Composable
@ReadOnlyComposable
internal fun goalName(goal: NutritionGoal): String = stringResource(
    when (goal) {
        NutritionGoal.LoseFat -> R.string.goal_lose_fat
        NutritionGoal.Maintain -> R.string.goal_maintain
        NutritionGoal.GainMuscle -> R.string.goal_gain_muscle
        NutritionGoal.Custom -> R.string.goal_custom
    },
)

/** Returns what the [goal] does to the zones, such as « Énergie 10 % au-dessus, protéines 1,6 à 2,2 g/kg ». */
@Composable
@ReadOnlyComposable
internal fun goalEffect(goal: NutritionGoal): String = stringResource(
    when (goal) {
        NutritionGoal.LoseFat -> R.string.goal_lose_fat_effect
        NutritionGoal.Maintain -> R.string.goal_maintain_effect
        NutritionGoal.GainMuscle -> R.string.goal_gain_muscle_effect
        NutritionGoal.Custom -> R.string.goal_custom_effect
    },
)

/** Returns the name of the [sex], such as « Homme ». */
@Composable
@ReadOnlyComposable
internal fun sexName(sex: Sex): String = stringResource(
    when (sex) {
        Sex.Female -> R.string.sex_female
        Sex.Male -> R.string.sex_male
    },
)

/** Returns the full name of the [day], such as « Lundi ». */
@Composable
@ReadOnlyComposable
internal fun dayName(day: DayOfWeek): String = stringResource(
    when (day) {
        DayOfWeek.MONDAY -> R.string.day_monday
        DayOfWeek.TUESDAY -> R.string.day_tuesday
        DayOfWeek.WEDNESDAY -> R.string.day_wednesday
        DayOfWeek.THURSDAY -> R.string.day_thursday
        DayOfWeek.FRIDAY -> R.string.day_friday
        DayOfWeek.SATURDAY -> R.string.day_saturday
        DayOfWeek.SUNDAY -> R.string.day_sunday
    },
)

/** Returns the short name of the [day], such as « lun ». */
@Composable
@ReadOnlyComposable
private fun dayShortName(day: DayOfWeek): String = stringResource(
    when (day) {
        DayOfWeek.MONDAY -> R.string.day_monday_short
        DayOfWeek.TUESDAY -> R.string.day_tuesday_short
        DayOfWeek.WEDNESDAY -> R.string.day_wednesday_short
        DayOfWeek.THURSDAY -> R.string.day_thursday_short
        DayOfWeek.FRIDAY -> R.string.day_friday_short
        DayOfWeek.SATURDAY -> R.string.day_saturday_short
        DayOfWeek.SUNDAY -> R.string.day_sunday_short
    },
)

/** Returns the sport [days] in the order of the week, such as « Lun, mer, sam », or « Aucun » without any. */
@Composable
@ReadOnlyComposable
internal fun sportDaysText(days: Set<DayOfWeek>): String = if (days.isEmpty()) {
    stringResource(R.string.health_sport_none)
} else {
    days.sorted().map { dayShortName(it) }.joinToString(separator = ", ").replaceFirstChar { it.uppercase() }
}

/** Returns a number in the app's language with at most [decimals] decimals, such as « 1,55 ». */
@Composable
@ReadOnlyComposable
internal fun decimalText(value: Double, decimals: Int): String {
    val format = NumberFormat.getNumberInstance(LocalConfiguration.current.locales[0])
    format.maximumFractionDigits = decimals
    return format.format(value)
}

/** Returns the weight in [kg], such as « 72 kg ». */
@Composable
@ReadOnlyComposable
internal fun weightText(kg: Double): String =
    stringResource(R.string.health_weight_value, decimalText(kg, decimals = 1))

/** Returns the height in [cm] written in metres, such as « 1,74 m ». */
@Composable
@ReadOnlyComposable
internal fun heightText(cm: Double): String =
    stringResource(R.string.health_height_value, decimalText(cm / CENTIMETRES_PER_METRE, decimals = 2))

/** Returns the line of « Santé et nutrition » in Réglages: the weight and the goal, such as « 72 kg · Maintien ». */
@Composable
@ReadOnlyComposable
internal fun profileSummary(profile: NutritionProfile): String = profile.weightKg?.let {
    stringResource(R.string.settings_health_summary, weightText(it), goalName(profile.goal))
} ?: goalName(profile.goal)
