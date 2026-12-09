package com.tiop.feature.history.done

/**
 * What « Bien joué » says of the meal just logged.
 *
 * @property firstName The user's first name; `null` when they gave none.
 * @property dishName The dish eaten; `null` while it loads.
 * @property green Whether the dish brings green vegetables.
 * @property protein Whether the dish brings protein.
 * @property weekGreen How many main meals of the week brought green vegetables, this one included.
 */
internal data class MealDoneUiState(
    val firstName: String? = null,
    val dishName: String? = null,
    val green: Boolean = false,
    val protein: Boolean = false,
    val weekGreen: Int = 0,
)
