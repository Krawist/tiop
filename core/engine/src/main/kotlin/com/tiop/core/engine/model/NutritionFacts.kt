package com.tiop.core.engine.model

/**
 * What a dish, a meal or a day brings, nutrient by nutrient. Computed when read, never stored, so correcting an
 * ingredient corrects every past meal.
 *
 * @property amounts Amount of each [Nutrient], in its unit; `null` when it is unknown, because an ingredient of the
 *   dish lacks it or a line could not be matched. Every nutrient has an entry.
 */
data class NutritionFacts(val amounts: Map<Nutrient, Double?>)
