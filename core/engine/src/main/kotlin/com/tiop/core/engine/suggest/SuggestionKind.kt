package com.tiop.core.engine.suggest

/** What the user is asked to do. */
enum class SuggestionKind {
    /** Eat a leftover still good: nothing to cook. */
    Leftover,

    /** Cook a recipe. */
    Cook,

    /** Buy the dish at a place where the user bought it before. */
    Buy,
}
