package com.tiop.core.engine.nutrition

/**
 * An ingredient that brings a nutrient, as « Où en trouver » lists it.
 *
 * @property name The ingredient, such as « Feuilles de manioc, fraîches ».
 * @property amount How much of the nutrient the portion of a dish usually holds, in the nutrient's unit.
 */
data class NutrientSource(val name: String, val amount: Double)
