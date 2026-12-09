package com.tiop.feature.onboarding

import com.tiop.core.engine.model.Sex

/**
 * What the user filled in on « Bienvenue », and where they are.
 *
 * @property step The step shown.
 * @property firstName The first name as typed; it may stay empty.
 * @property mealsPerDay How many meals the user eats a day, from 1 to 3.
 * @property householdSize How many people the user cooks for, themselves included.
 * @property weight The weight as typed, in kilograms; empty when not given.
 * @property height The height as typed, in centimetres; empty when not given.
 * @property age The age as typed, in years; empty when not given.
 * @property sex The sex chosen; `null` when not given.
 * @property energy The energy the user needs on a sport day, in kilocalories, shown at the end; `null` while the body
 *   is not fully given.
 */
internal data class WelcomeUiState(
    val step: WelcomeStep = WelcomeStep.Name,
    val firstName: String = "",
    val mealsPerDay: Int = 1,
    val householdSize: Int = 1,
    val weight: String = "",
    val height: String = "",
    val age: String = "",
    val sex: Sex? = null,
    val energy: Int? = null,
)
