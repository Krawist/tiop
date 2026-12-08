package com.tiop.core.engine.meal

import java.time.LocalDate

/**
 * What is left of a cooked dish.
 *
 * @property dishId The dish.
 * @property portions How many usual portions are left.
 * @property goodUntil The last day it can be eaten.
 */
data class Leftover(val dishId: String, val portions: Double, val goodUntil: LocalDate)
