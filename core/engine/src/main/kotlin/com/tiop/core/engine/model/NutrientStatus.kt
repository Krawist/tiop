package com.tiop.core.engine.model

/**
 * Where a nutrient's value stands against its good zone (a minimum and a maximum). Computed when read, never stored,
 * so that a new goal recolours the history too.
 */
enum class NutrientStatus {
    /** Below the minimum. */
    NotEnough,

    /** Between the minimum and the maximum. */
    Good,

    /** Above the maximum. */
    Excess,
}
