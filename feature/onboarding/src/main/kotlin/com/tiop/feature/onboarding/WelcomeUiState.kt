package com.tiop.feature.onboarding

/**
 * What the user filled in on « Bienvenue ».
 *
 * @property firstName The first name as typed; it may stay empty.
 * @property mealsPerDay How many meals the user eats a day, from 1 to 3.
 * @property householdSize How many people the user cooks for, themselves included.
 */
internal data class WelcomeUiState(val firstName: String, val mealsPerDay: Int, val householdSize: Int)
