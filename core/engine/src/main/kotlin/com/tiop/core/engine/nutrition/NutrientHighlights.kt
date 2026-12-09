package com.tiop.core.engine.nutrition

/** Chooses the nutrients to show beside a suggested dish: what it brings well, and what it misses. */
interface NutrientHighlights {
    /**
     * Reads the statuses of the [nutrition] of a portion and returns up to two [NutrientHighlight]s: first a nutrient
     * it brings well, then one it has too much or not enough of. Empty when no status is known.
     */
    fun highlightsOf(nutrition: PortionNutrition): List<NutrientHighlight>
}
