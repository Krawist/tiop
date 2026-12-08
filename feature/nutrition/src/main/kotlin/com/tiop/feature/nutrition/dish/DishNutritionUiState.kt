package com.tiop.feature.nutrition.dish

import com.tiop.core.data.nutrition.DishReport
import com.tiop.core.engine.nutrition.NutritionAdvice

/** What the nutrition page of a dish shows. */
internal sealed interface DishNutritionUiState {
    /**
     * The nutrition of the dish.
     *
     * @property report The dish and what the portions bring.
     * @property portions The usual portions of the user shown.
     * @property advice What Tiop says of these portions.
     * @property canLower Whether the portions can go down a step.
     * @property canRaise Whether the portions can go up a step.
     */
    data class Shown(
        val report: DishReport,
        val portions: Double,
        val advice: NutritionAdvice,
        val canLower: Boolean,
        val canRaise: Boolean,
    ) : DishNutritionUiState

    /** The dish is no longer in the catalogue. */
    data object Missing : DishNutritionUiState
}
