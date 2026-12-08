package com.tiop.core.engine.health

/** When in the day a meal was eaten, as Health Connect files it. */
enum class MealType {
    /** Before 11:00. */
    Breakfast,

    /** From 11:00 to 15:59. */
    Lunch,

    /** From 16:00 to 21:59. */
    Dinner,

    /** A snack, or a meal eaten late at night. */
    Snack,
}
