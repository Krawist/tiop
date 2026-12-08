package com.tiop.core.design.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.nutrition.PortionNutrition

/** Returns the figure of the [nutrient] in the [nutrition] of a portion or of a day: its amount, zone and status. */
@Composable
@ReadOnlyComposable
fun nutrientFigure(nutrient: Nutrient, nutrition: PortionNutrition): NutrientFigure = NutrientFigure(
    name = nutrientName(nutrient),
    amount = nutrition.amounts[nutrient],
    unit = unitOf(nutrient),
    zone = nutrition.zones[nutrient],
    status = nutrition.statuses[nutrient],
)
