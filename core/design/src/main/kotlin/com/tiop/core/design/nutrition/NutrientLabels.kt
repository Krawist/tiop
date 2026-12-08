package com.tiop.core.design.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutritionGoal

/** Returns the unit the [nutrient] is shown in: kilocalories for energy, milligrams for minerals and vitamins. */
fun unitOf(nutrient: Nutrient): NutrientUnit = when (nutrient) {
    Nutrient.Energy -> NutrientUnit.Kilocalorie
    Nutrient.Iron, Nutrient.Calcium, Nutrient.VitaminC, Nutrient.Potassium -> NutrientUnit.Milligram
    Nutrient.Protein, Nutrient.Carbohydrates, Nutrient.Fat, Nutrient.Fibre, Nutrient.Salt, Nutrient.AddedSugars ->
        NutrientUnit.Gram
}

/** Returns the name of the [nutrient], such as « Protéines ». */
@Composable
@ReadOnlyComposable
fun nutrientName(nutrient: Nutrient): String = stringResource(
    when (nutrient) {
        Nutrient.Energy -> R.string.nutrient_name_energy
        Nutrient.Protein -> R.string.nutrient_name_protein
        Nutrient.Carbohydrates -> R.string.nutrient_name_carbohydrates
        Nutrient.Fat -> R.string.nutrient_name_fat
        Nutrient.Fibre -> R.string.nutrient_name_fibre
        Nutrient.Salt -> R.string.nutrient_name_salt
        Nutrient.AddedSugars -> R.string.nutrient_name_added_sugars
        Nutrient.Iron -> R.string.nutrient_name_iron
        Nutrient.Calcium -> R.string.nutrient_name_calcium
        Nutrient.VitaminC -> R.string.nutrient_name_vitamin_c
        Nutrient.Potassium -> R.string.nutrient_name_potassium
    },
)

/** Returns the name of the [goal], such as « Maintien ». */
@Composable
@ReadOnlyComposable
fun goalName(goal: NutritionGoal): String = stringResource(
    when (goal) {
        NutritionGoal.LoseFat -> R.string.goal_lose_fat
        NutritionGoal.Maintain -> R.string.goal_maintain
        NutritionGoal.GainMuscle -> R.string.goal_gain_muscle
        NutritionGoal.Custom -> R.string.goal_custom
    },
)
