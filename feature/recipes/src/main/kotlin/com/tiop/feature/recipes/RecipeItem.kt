package com.tiop.feature.recipes

import com.tiop.core.engine.recipe.RecipeHighlight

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
 * @property area Where the dish comes from, such as « Cameroonian »; `null` when unknown.
 * @property missing How many of its main ingredients the fridge lacks; `null` while the fridge is empty.
 * @property highlight What stands out in one portion of the user; `null` when nothing does.
 * @property otherSearchNames Its names in its other languages, as the search compares them.
 */
internal data class RecipeItem(
    val id: String,
    val name: String,
    val searchName: String,
    val minutes: Int?,
    val source: String?,
    val category: String?,
    val photoUrl: String?,
    val area: String?,
    val missing: Int?,
    val highlight: RecipeHighlight?,
    val otherSearchNames: Collection<String> = emptyList(),
)
