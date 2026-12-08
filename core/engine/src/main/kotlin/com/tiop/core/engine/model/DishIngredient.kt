package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/**
 * One ingredient line of a dish.
 *
 * @property ingredientId The ingredient it was matched to; `null` when the line could not be matched, which makes the
 *   nutrients it would bring unknown.
 * @property gramsPerPortion Grams of the ingredient in one portion; `null` when the quantity is unknown.
 * @property preparation Whether it is eaten raw or cooked; `null` when the recipe does not say.
 * @property text The line as the recipe wrote it, such as « 1 boîte de thon », shown to the cook.
 */
@Serializable
data class DishIngredient(
    val ingredientId: String?,
    val gramsPerPortion: Double?,
    val preparation: Preparation?,
    val text: String,
)
