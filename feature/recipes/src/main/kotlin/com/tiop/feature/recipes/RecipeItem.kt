package com.tiop.feature.recipes

/**
 * A dish as the lists of « Recettes » show it.
 *
 * @property id The dish.
 * @property name Its name.
 * @property searchName Its name as the search compares it: without case nor accents.
 * @property minutes Its total time in minutes; `null` when unknown.
 * @property source The source of its recipe, such as « themealdb » or « user »; `null` when it has none.
 * @property category Its kind as the source names it, such as « Dessert »; `null` when unknown.
 * @property photoUrl Its photo; `null` for none.
 */
internal data class RecipeItem(
    val id: String,
    val name: String,
    val searchName: String,
    val minutes: Int?,
    val source: String?,
    val category: String?,
    val photoUrl: String?,
)
