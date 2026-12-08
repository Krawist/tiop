package com.tiop.feature.settings.health

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.nutrition.amountNumber
import com.tiop.core.design.nutrition.nutrientName
import com.tiop.core.design.nutrition.unitOf
import com.tiop.core.design.nutrition.zoneRange
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.nutrition.NeedBasis
import com.tiop.feature.settings.R
import com.tiop.feature.settings.decimalText

/** A sheet that explains how today's need of a [nutrient] is computed from the day's [basis], under the [goal]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NeedSheet(
    nutrient: Nutrient,
    zone: NutrientZone?,
    basis: NeedBasis,
    goal: NutritionGoal,
    onDismiss: () -> Unit,
) {
    TiopBottomSheet(
        title = nutrientName(nutrient),
        subtitle = zone?.let { zoneRange(zone = it, unit = unitOf(nutrient)) },
        onDismiss = onDismiss,
    ) {
        Text(text = needExplanation(nutrient, basis, goal), style = TiopTheme.type.body, color = TiopTheme.palette.ink)
    }
}

/** Returns the sentences that explain the need of [nutrient] from the day's [basis], under the [goal]. */
@Composable
private fun needExplanation(nutrient: Nutrient, basis: NeedBasis, goal: NutritionGoal): String = when (nutrient) {
    Nutrient.Energy -> energyExplanation(basis, goal)
    Nutrient.Protein -> stringResource(
        R.string.health_need_protein,
        decimalText(basis.proteinPerKgMin, decimals = 1),
        decimalText(basis.proteinPerKgMax, decimals = 1),
        decimalText(basis.weightKg, decimals = 1),
    )
    Nutrient.Carbohydrates -> stringResource(R.string.health_need_carbohydrates, amountNumber(basis.targetEnergy))
    Nutrient.Fat -> stringResource(R.string.health_need_fat, amountNumber(basis.targetEnergy))
    else -> ""
}

/** Returns how the energy is computed: the resting energy, the day's activity, then what the [goal] aims at. */
@Composable
private fun energyExplanation(basis: NeedBasis, goal: NutritionGoal): String {
    val maintenance = stringResource(
        if (basis.sportDay) R.string.health_need_energy_sport_day else R.string.health_need_energy_rest_day,
        amountNumber(basis.restingEnergy),
        decimalText(basis.activityFactor, decimals = 2),
        amountNumber(basis.maintenanceEnergy),
    )
    val aim = when (goal) {
        NutritionGoal.LoseFat -> stringResource(R.string.health_need_energy_lose_fat, amountNumber(basis.targetEnergy))
        NutritionGoal.GainMuscle ->
            stringResource(R.string.health_need_energy_gain_muscle, amountNumber(basis.targetEnergy))
        NutritionGoal.Maintain, NutritionGoal.Custom -> stringResource(R.string.health_need_energy_maintain)
    }
    return "$maintenance $aim"
}
