package com.tiop.core.ai

/** What a provider says of a key the user gave. */
enum class KeyCheck {
    /** The key works: it is saved. */
    Accepted,

    /** The key is refused: wrong, revoked, or not a key of this provider. */
    Refused,

    /** The provider could not be reached: nothing is saved, the user tries again. */
    Unreachable,
}
