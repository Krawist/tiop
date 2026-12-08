package com.tiop.core.design.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.nutrition.NeedBasis

/**
 * Returns the sentences that explain the need of the [nutrient] from the day's [basis] under the [goal], such as
 * « 1,2 à 2,2 g par kilo de poids, pour 72 kg. ». A reference amount quotes its [zone]; a zone the user set
 * ([adjusted]) says so.
 */
@Composable
@ReadOnlyComposable
fun needExplanation(
    nutrient: Nutrient,
    basis: NeedBasis,
    goal: NutritionGoal,
    zone: NutrientZone?,
    adjusted: Boolean,
): String = if (adjusted) {
    stringResource(R.string.need_adjusted)
} else {
    when (nutrient) {
        Nutrient.Energy -> energyExplanation(basis, goal)
        Nutrient.Protein -> stringResource(
            R.string.need_protein,
            decimalText(basis.proteinPerKgMin, decimals = 1),
            decimalText(basis.proteinPerKgMax, decimals = 1),
            decimalText(basis.weightKg, decimals = 1),
        )
        Nutrient.Carbohydrates -> stringResource(R.string.need_carbohydrates, amountNumber(basis.targetEnergy))
        Nutrient.Fat -> stringResource(R.string.need_fat, amountNumber(basis.targetEnergy))
        Nutrient.Fibre -> stringResource(R.string.need_fibre)
        Nutrient.Salt -> stringResource(R.string.need_salt)
        Nutrient.AddedSugars -> stringResource(R.string.need_added_sugars, amountNumber(basis.targetEnergy))
        Nutrient.Iron, Nutrient.Calcium, Nutrient.VitaminC, Nutrient.Potassium ->
            zone?.let { stringResource(R.string.need_reference, zoneRange(zone = it, unit = unitOf(nutrient))) }
                .orEmpty()
    }
}

/**
 * Returns how the energy is computed: the resting energy, the day's activity (or daily life plus the active calories
 * read), then what the [goal] aims at.
 */
@Composable
@ReadOnlyComposable
private fun energyExplanation(basis: NeedBasis, goal: NutritionGoal): String {
    val active = basis.activeCalories
    val maintenance = if (active != null) {
        stringResource(
            R.string.need_energy_active,
            amountNumber(basis.restingEnergy),
            decimalText(basis.activityFactor, decimals = 2),
            amountNumber(active),
            amountNumber(basis.maintenanceEnergy),
        )
    } else {
        stringResource(
            if (basis.sportDay) R.string.need_energy_sport_day else R.string.need_energy_rest_day,
            amountNumber(basis.restingEnergy),
            decimalText(basis.activityFactor, decimals = 2),
            amountNumber(basis.maintenanceEnergy),
        )
    }
    val aim = when (goal) {
        NutritionGoal.LoseFat -> stringResource(R.string.need_energy_lose_fat, amountNumber(basis.targetEnergy))
        NutritionGoal.GainMuscle -> stringResource(R.string.need_energy_gain_muscle, amountNumber(basis.targetEnergy))
        NutritionGoal.Maintain, NutritionGoal.Custom -> stringResource(R.string.need_energy_maintain)
    }
    return "$maintenance $aim"
}
