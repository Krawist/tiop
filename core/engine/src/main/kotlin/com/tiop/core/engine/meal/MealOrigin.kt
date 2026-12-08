package com.tiop.core.engine.meal

/** Where a meal came from. */
enum class MealOrigin {
    /** Cooked for this meal, at home. */
    Cooked,

    /** A leftover of a dish cooked before. */
    Leftover,

    /** Bought ready to eat. */
    Bought,

    /** A snack between meals. */
    Snack,
}
