package com.tiop.core.engine.normalize

/**
 * How one line of a recipe was matched, for the build report.
 *
 * @property text The line as the recipe wrote it.
 * @property ingredientId The ingredient matched; `null` when none was.
 * @property gramsPerPortion Grams of the ingredient in one portion; `null` when the quantity is unknown.
 * @property method How it was matched.
 * @property confidence How sure the match is, from 0 to 1.
 */
data class LineMatch(
    val text: String,
    val ingredientId: String?,
    val gramsPerPortion: Double?,
    val method: MatchMethod,
    val confidence: Double,
)
