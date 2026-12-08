package com.tiop.core.data.meal

/**
 * A dish Tiop guesses the user is eating.
 *
 * @property dishId The dish.
 * @property name Its name.
 * @property leftover Whether it is a leftover still good, which comes first.
 */
data class MealGuess(val dishId: String, val name: String, val leftover: Boolean)
