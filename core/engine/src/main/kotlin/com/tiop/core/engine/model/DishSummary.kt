package com.tiop.core.engine.model

/**
 * A dish as the lists show and filter it, without its steps.
 *
 * @property dish The dish.
 * @property source The source of its primary origin, such as « themealdb » or « user »; `null` when it has none.
 * @property ingredients Its ingredient lines, which the exclusions are checked against.
 * @property otherNames Its name in the other languages it has, which the search also finds.
 */
data class DishSummary(
    val dish: Dish,
    val source: String?,
    val ingredients: List<DishIngredient>,
    val otherNames: Collection<String> = emptyList(),
)
