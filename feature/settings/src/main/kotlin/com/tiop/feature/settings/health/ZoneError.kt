package com.tiop.feature.settings.health

/** Why a zone the user wrote is refused. */
internal enum class ZoneError {
    /** A bound is not a number. */
    NotANumber,

    /** Both bounds are empty. */
    Empty,

    /** The minimum is above the maximum. */
    MinAboveMax,
}
