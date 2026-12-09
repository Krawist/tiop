package com.tiop.feature.onboarding

import com.tiop.core.engine.model.NutritionProfile

// The figures « Bienvenue » accepts; anything else is left out, as a figure not given.
private val WeightRange = 30.0..300.0
private val HeightRange = 100.0..250.0
private val AgeRange = 15..110

/** Returns the [profile] with the figures of the body the user typed on « Bienvenue » in [state], when valid. */
internal fun profileWithBody(profile: NutritionProfile, state: WelcomeUiState): NutritionProfile = profile.copy(
    weightKg = state.weight.toFigure()?.takeIf { it in WeightRange } ?: profile.weightKg,
    heightCm = state.height.toFigure()?.takeIf { it in HeightRange } ?: profile.heightCm,
    ageYears = state.age.trim().toIntOrNull()?.takeIf { it in AgeRange } ?: profile.ageYears,
    sex = state.sex ?: profile.sex,
)

/** Reads a figure as typed, with a comma or a point for the decimals; `null` when it is not one. */
private fun String.toFigure(): Double? = trim().replace(',', '.').toDoubleOrNull()
