package com.tiop.core.engine.recognize

/** How sure Tiop is of the dish it sees in a photo. */
enum class GuessConfidence {
    /** Sure: one tap confirms it. */
    High,

    /** Not sure: two dishes are offered. */
    Medium,

    /** No dish matches: the user names it. */
    None,
}
