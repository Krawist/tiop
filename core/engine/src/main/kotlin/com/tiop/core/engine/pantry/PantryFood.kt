package com.tiop.core.engine.pantry

/**
 * A food found in what the user said.
 *
 * @property ingredientId The ingredient of the food table it is.
 * @property label How the user said it, such as « Plantains mûrs ».
 */
data class PantryFood(val ingredientId: String, val label: String)
