package com.tiop.core.engine.suggest

import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.week.MealBalance

/**
 * A dish the suggestion may choose.
 *
 * @property summary The dish with its lines, which the exclusions are checked against.
 * @property balance What it brings to the week.
 * @property nutritionKnown Whether every line is matched with its grams, so its nutrition is complete.
 */
data class SuggestionCandidate(val summary: DishSummary, val balance: MealBalance, val nutritionKnown: Boolean)
