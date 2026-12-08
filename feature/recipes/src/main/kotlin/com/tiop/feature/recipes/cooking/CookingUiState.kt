package com.tiop.feature.recipes.cooking

/** What the cooking mode shows. */
internal sealed interface CookingUiState {
    /**
     * One step of the recipe.
     *
     * @property name The name of the dish.
     * @property stepCount How many steps the recipe has.
     * @property step The position of the step shown, from 0.
     * @property text What to do.
     * @property ingredients The ingredients the step uses, with their quantities, such as « 1 can tuna ».
     * @property timer The timer of the step; `null` when it names no duration.
     */
    data class Step(
        val name: String,
        val stepCount: Int,
        val step: Int,
        val text: String,
        val ingredients: List<String>,
        val timer: TimerUi?,
    ) : CookingUiState

    /** The dish is no longer there, or its recipe has no step. */
    data object Missing : CookingUiState
}
