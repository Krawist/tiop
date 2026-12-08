package com.tiop.core.engine.pantry

/**
 * A food of « Ton frigo ». Tiop never counts quantities: a food is there or not.
 *
 * @property ingredientId The ingredient of the food table it is.
 * @property label How the user calls it, such as « Plantain mûr ».
 * @property present Whether it is in the fridge or the cupboard now.
 */
data class PantryItem(val ingredientId: String, val label: String, val present: Boolean)
