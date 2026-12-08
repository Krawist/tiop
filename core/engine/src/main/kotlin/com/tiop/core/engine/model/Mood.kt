package com.tiop.core.engine.model

/** State of the user's week, shown by the mascot: the accent colour of the screens follows it. */
enum class Mood {
    /** No state applies: the mascot is terracotta, the identity colour. */
    Neutral,

    /** The week is on track: leaf. */
    Balanced,

    /** Today's proposal, the default: plantain. */
    Suggestion,

    /** Vegetables or protein are missing: tomato. */
    Alert,

    /** Sunday, evening, nothing to do: indigo. */
    Rest,
}
