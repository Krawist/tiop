package com.tiop.core.engine.week

/** How balanced the main meals of one day were. */
enum class DayBalance {
    /** A main meal brought green vegetables and protein. */
    Balanced,

    /** The main meals brought green vegetables or protein, not both in one meal. */
    Partial,

    /** The main meals brought neither green vegetables nor protein. */
    Unbalanced,

    /** No main meal was logged that day. */
    Empty,
}
