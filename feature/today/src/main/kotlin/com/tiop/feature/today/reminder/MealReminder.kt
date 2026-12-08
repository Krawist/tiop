package com.tiop.feature.today.reminder

import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.suggest.SuggestionReason

/**
 * The dish suggested before the meal.
 *
 * @property dishId The dish.
 * @property name Its name.
 * @property kind Whether it is to cook or a leftover to eat.
 * @property reason Why it is suggested.
 */
internal data class MealReminder(
    val dishId: String,
    val name: String,
    val kind: SuggestionKind,
    val reason: SuggestionReason,
)
