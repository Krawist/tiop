package com.tiop.core.engine.week

import com.tiop.core.engine.meal.MealOrigin
import java.time.LocalDate

/**
 * A meal as the week is judged on it.
 *
 * @property date The day it was eaten.
 * @property dishId Its dish.
 * @property origin Where it came from; a snack is not a main meal.
 * @property balance What its dish brings.
 */
data class JudgedMeal(val date: LocalDate, val dishId: String, val origin: MealOrigin, val balance: MealBalance)
