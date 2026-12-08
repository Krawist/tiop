package com.tiop.feature.settings

/** A sheet opened from « Réglages ». */
internal enum class SettingsSheet {
    /** The entry of the first name. */
    FirstName,

    /** The choice of the meals per day. */
    MealsPerDay,

    /** The entry of the household size. */
    Household,

    /** The choice of the base cuisine. */
    Cuisine,

    /** The choice of the display style. */
    Style,

    /** Claude: its key and its model. */
    Claude,

    /** Gemini: its key. */
    Gemini,

    /** The phone's own model. */
    PhoneAi,

    /** The search of a food to keep out of the dishes. */
    Exclusion,
}
