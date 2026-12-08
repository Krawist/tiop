package com.tiop.core.engine.model

/** What the user wants from their meals; it sets the good zone of each nutrient. */
enum class NutritionGoal {
    LoseFat,
    Maintain,
    GainMuscle,

    /** Zones the user set by hand, nutrient by nutrient. */
    Custom,
}
