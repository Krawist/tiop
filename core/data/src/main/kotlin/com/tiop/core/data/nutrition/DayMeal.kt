package com.tiop.core.data.nutrition

/**
 * A meal of the day, in « Ton bilan du jour ».
 *
 * @property dishId Its dish.
 * @property name The name of the dish; `null` when the dish is no longer there.
 * @property portions The usual portions of the user eaten.
 */
data class DayMeal(val dishId: String, val name: String?, val portions: Double)
