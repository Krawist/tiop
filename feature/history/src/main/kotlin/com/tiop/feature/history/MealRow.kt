package com.tiop.feature.history

import com.tiop.core.engine.meal.MealLog

/**
 * A meal as « Historique » lists it.
 *
 * @property meal The meal.
 * @property dishName The name of its dish; `null` when the dish is no longer there.
 * @property leftoverPortions The portions left of the dish, shown on its last meal cooked at home; `null` otherwise.
 */
internal data class MealRow(val meal: MealLog, val dishName: String?, val leftoverPortions: Double?)
