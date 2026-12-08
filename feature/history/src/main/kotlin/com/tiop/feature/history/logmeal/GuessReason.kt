package com.tiop.feature.history.logmeal

/** Why Tiop guesses a dish. */
internal enum class GuessReason {
    /** The user just cooked it in the cooking mode. */
    Cooked,

    /** It is a leftover still good. */
    Leftover,

    /** The user eats it often. */
    Frequent,

    /** Tiop sees it in the photo of the plate. */
    Photo,
}
