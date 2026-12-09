package com.tiop.feature.onboarding

import com.tiop.core.engine.model.Sex

/** What the user does on « Bienvenue ». */
internal interface WelcomeActions {
    /** Keeps the first name as the user types it. */
    fun onFirstNameChange(firstName: String)

    /** Keeps how many meals the user eats a day. */
    fun onMealsPerDaySelected(mealsPerDay: Int)

    /** Keeps how many people the user cooks for. */
    fun onHouseholdSizeSelected(householdSize: Int)

    /** Keeps the household typed after « Plus »; returns `false` when it is not a valid number. */
    fun onLargeHouseholdEntered(text: String): Boolean

    /** Keeps one figure of the body as the user types it. */
    fun onBodyChange(field: BodyField, text: String)

    /** Keeps the sex chosen. */
    fun onSexSelected(sex: Sex)

    /** Goes to the next step, without the figures of the body when the user [skip]s them. */
    fun onNext(skip: Boolean = false)

    /** Goes back to the step before. */
    fun onBack()
}
