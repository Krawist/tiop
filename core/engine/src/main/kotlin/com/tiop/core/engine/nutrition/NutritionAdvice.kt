package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient

/** What Tiop says of a portion or of a day, the most pressing first: a pattern and the nutrient it names. */
sealed interface NutritionAdvice {
    /** Nothing is known, or no zone: Tiop says nothing. */
    data object Unknown : NutritionAdvice

    /**
     * A nutrient goes above its zone.
     *
     * @property nutrient The one most above.
     */
    data class Excess(val nutrient: Nutrient) : NutritionAdvice

    /**
     * One of the essentials (energy, protein, carbohydrates, fat) is below its zone.
     *
     * @property nutrient The first one missing.
     */
    data class MissingEssential(val nutrient: Nutrient) : NutritionAdvice

    /**
     * The essentials are good, but fibre, a vitamin or a mineral is low.
     *
     * @property nutrient The first one low.
     */
    data class LowDetail(val nutrient: Nutrient) : NutritionAdvice

    /** Everything known is good. */
    data object Good : NutritionAdvice
}
