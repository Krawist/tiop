package com.tiop.feature.nutrition

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.nutrition.nutrientName
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.nutrition.NutritionAdvice

/**
 * Returns what Tiop says of the [advice], naming the nutrient and a fix, such as « Sel au-dessus de ta zone : sale
 * moins et évite les cubes. »; `null` when Tiop says nothing.
 */
@Composable
@ReadOnlyComposable
internal fun adviceSentence(advice: NutritionAdvice): String? = when (advice) {
    NutritionAdvice.Unknown -> null
    NutritionAdvice.Good -> stringResource(R.string.advice_good)
    is NutritionAdvice.Excess ->
        stringResource(
            R.string.advice_excess,
            nutrientName(advice.nutrient),
            stringResource(excessFix(advice.nutrient)),
        )
    is NutritionAdvice.MissingEssential ->
        stringResource(
            R.string.advice_missing,
            nutrientName(advice.nutrient),
            stringResource(missingFix(advice.nutrient)),
        )
    is NutritionAdvice.LowDetail ->
        stringResource(
            R.string.advice_low_detail,
            nutrientName(advice.nutrient),
            stringResource(missingFix(advice.nutrient)),
        )
}

/** Returns the mood of the mascot saying the [advice]: tomato for too much, plantain for too little, leaf when good. */
internal fun adviceMood(advice: NutritionAdvice): Mood = when (advice) {
    NutritionAdvice.Unknown -> Mood.Neutral
    NutritionAdvice.Good -> Mood.Balanced
    is NutritionAdvice.Excess -> Mood.Alert
    is NutritionAdvice.MissingEssential, is NutritionAdvice.LowDetail -> Mood.Suggestion
}

/** Returns how to bring more of the [nutrient], such as « ajoute du poisson, des œufs ou des haricots ». */
@StringRes
private fun missingFix(nutrient: Nutrient): Int = when (nutrient) {
    Nutrient.Energy -> R.string.advice_missing_energy
    Nutrient.Protein -> R.string.advice_missing_protein
    Nutrient.Carbohydrates -> R.string.advice_missing_carbohydrates
    Nutrient.Fat -> R.string.advice_missing_fat
    Nutrient.Fibre -> R.string.advice_missing_fibre
    Nutrient.Iron -> R.string.advice_missing_iron
    Nutrient.Calcium -> R.string.advice_missing_calcium
    Nutrient.VitaminC -> R.string.advice_missing_vitamin_c
    Nutrient.Potassium -> R.string.advice_missing_potassium
    // A nutrient to limit is never missing: its zone starts at zero.
    Nutrient.Salt, Nutrient.AddedSugars -> R.string.advice_missing_energy
}

/** Returns how to bring less of the [nutrient], such as « sale moins et évite les cubes ». */
@StringRes
private fun excessFix(nutrient: Nutrient): Int = when (nutrient) {
    Nutrient.Energy -> R.string.advice_excess_energy
    Nutrient.Protein -> R.string.advice_excess_protein
    Nutrient.Carbohydrates -> R.string.advice_excess_carbohydrates
    Nutrient.Fat -> R.string.advice_excess_fat
    Nutrient.Fibre -> R.string.advice_excess_fibre
    Nutrient.Salt -> R.string.advice_excess_salt
    Nutrient.AddedSugars -> R.string.advice_excess_added_sugars
    Nutrient.Iron, Nutrient.Calcium, Nutrient.VitaminC, Nutrient.Potassium -> R.string.advice_excess_mineral
}
