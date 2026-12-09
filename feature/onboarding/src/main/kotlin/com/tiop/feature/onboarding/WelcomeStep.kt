package com.tiop.feature.onboarding

/** The steps of « Bienvenue », in order. */
internal enum class WelcomeStep {
    /** Tiop says hello and asks the first name. */
    Name,

    /** The meals per day and the household. */
    Meals,

    /** The weight, the height, the age and the sex; the user may skip it. */
    Body,

    /** What Tiop now knows, then « C'est parti ». */
    Ready,
}
