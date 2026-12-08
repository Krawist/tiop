package com.tiop.core.engine.meal

/** What the user answered to « Il y a quelque chose à manger aujourd'hui ? ». */
enum class MorningAnswer {
    /** Leftovers are there for the day. */
    Leftovers,

    /** Someone else cooks today. */
    SomeoneCooks,

    /** The meal of the day is already bought. */
    Bought,

    /** Something is there, without saying what. */
    Something,

    /** Nothing is there: the day needs a dish. */
    Nothing,
}
