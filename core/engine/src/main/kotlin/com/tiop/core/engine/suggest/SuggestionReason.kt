package com.tiop.core.engine.suggest

/** Why a dish is suggested, which picks the sentence that presents it. */
enum class SuggestionReason {
    /** A leftover is still good. */
    Leftover,

    /** Green vegetables are due. */
    Greens,

    /** Protein was missing this week. */
    Protein,

    /** The day leaves little time, or rarely a meal cooked. */
    Quick,

    /** It changes from the last days, in a balanced week. */
    Variety,
}
