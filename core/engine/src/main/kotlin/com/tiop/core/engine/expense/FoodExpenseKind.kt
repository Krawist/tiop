package com.tiop.core.engine.expense

/** Where a food expense of Cauri was made. */
enum class FoodExpenseKind {
    /** A restaurant, a street stall or a place to eat: likely a meal. */
    Restaurant,

    /** A supermarket or a market: shopping, not a meal. */
    Groceries,
}
