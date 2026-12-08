package com.tiop.feature.settings.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.nutrition.amountNumber
import com.tiop.core.design.nutrition.nutrientName
import com.tiop.core.design.nutrition.unitOf
import com.tiop.core.design.nutrition.zoneRange
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.nutrition.NeedBasis
import com.tiop.feature.settings.R
import com.tiop.feature.settings.decimalText
import kotlinx.coroutines.launch

/**
 * A sheet that explains how today's need of a [nutrient] is computed from the day's [basis], under the goal of the
 * screen's [uiState]. Under the Custom goal, it also lets the user set the zone with [actions]: « Ajusté » once set,
 * until « Revenir à Auto ».
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NeedSheet(
    nutrient: Nutrient,
    basis: NeedBasis,
    uiState: HealthUiState,
    actions: HealthActions,
    onDismiss: () -> Unit,
) {
    val zone = uiState.zones[nutrient]
    val goal = uiState.profile.goal
    val adjusted = nutrient in uiState.adjusted
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close = {
        scope.launch {
            sheetState.hide()
            onDismiss()
        }
    }
    TiopBottomSheet(
        title = nutrientName(nutrient),
        subtitle = zone?.let { zoneRange(zone = it, unit = unitOf(nutrient)) },
        onDismiss = onDismiss,
        sheetState = sheetState,
    ) {
        val explanation = if (adjusted) {
            stringResource(R.string.health_need_adjusted)
        } else {
            needExplanation(nutrient, basis, goal)
        }
        Text(text = explanation, style = TiopTheme.type.body, color = TiopTheme.palette.ink)
        if (goal == NutritionGoal.Custom) {
            ZoneFields(
                nutrient = nutrient,
                zone = zone,
                onSave = { min, max -> actions.saveZone(nutrient, min, max).also { if (it == null) close() } },
            )
            if (adjusted) {
                TiopSecondaryButton(
                    text = stringResource(R.string.health_zone_reset),
                    onClick = {
                        actions.resetZone(nutrient)
                        close()
                    },
                )
            }
        }
    }
}

/**
 * Draws the minimum and maximum of a [nutrient]'s zone, starting from [zone], and « Enregistrer », which gives them to
 * [onSave] and shows why they are refused.
 */
@Composable
private fun ZoneFields(nutrient: Nutrient, zone: NutrientZone?, onSave: (String, String) -> ZoneError?) {
    val unit = stringResource(unitOf(nutrient).symbol)
    val initialMin = zone?.min?.let { decimalText(it, decimals = 0) }.orEmpty()
    val initialMax = zone?.max?.let { decimalText(it, decimals = 0) }.orEmpty()
    var min by remember { mutableStateOf(initialMin) }
    var max by remember { mutableStateOf(initialMax) }
    var error by remember { mutableStateOf<ZoneError?>(null) }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
        TiopTextField(
            value = min,
            onValueChange = {
                min = it
                error = null
            },
            label = stringResource(R.string.health_zone_min),
            modifier = Modifier.weight(1f),
            suffix = unit,
            keyboardType = KeyboardType.Decimal,
        )
        TiopTextField(
            value = max,
            onValueChange = {
                max = it
                error = null
            },
            label = stringResource(R.string.health_zone_max),
            modifier = Modifier.weight(1f),
            suffix = unit,
            keyboardType = KeyboardType.Decimal,
        )
    }
    error?.let {
        Text(text = zoneErrorText(it), style = TiopTheme.type.caption, color = TiopTheme.palette.tomatoInk)
    }
    TiopPrimaryButton(text = stringResource(R.string.health_save), onClick = { error = onSave(min, max) })
}

/** Returns why a zone is refused, in words. */
@Composable
private fun zoneErrorText(error: ZoneError): String = stringResource(
    when (error) {
        ZoneError.NotANumber -> R.string.health_zone_error_number
        ZoneError.Empty -> R.string.health_zone_error_empty
        ZoneError.MinAboveMax -> R.string.health_zone_error_order
    },
)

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
