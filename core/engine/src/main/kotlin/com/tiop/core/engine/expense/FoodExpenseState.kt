package com.tiop.core.engine.expense

/** Where Tiop stands with a food expense of Cauri. */
enum class FoodExpenseState {
    /** Not answered yet: « C'était quoi ? » may be asked. */
    Pending,

    /** Linked to a meal the user logged. */
    Answered,

    /** The user said it was not a meal, or it is shopping. */
    Dismissed,
}
