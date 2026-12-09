package com.tiop.feature.today

import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.suggest.SuggestionReason

/**
 * A suggestion as « Aujourd'hui » shows it.
 *
 * @property dishId The dish.
 * @property name Its name.
 * @property kind What the user is asked to do.
 * @property reason Why it is suggested.
 * @property minutes Its total time; `null` when unknown, for a leftover or a dish to buy.
 * @property buy Where to buy it; `null` unless it is a dish to buy.
 * @property photoUrl Its photo, or the picture of its video; `null` when it has none.
 */
internal data class SuggestedDish(
    val dishId: String,
    val name: String,
    val kind: SuggestionKind,
    val reason: SuggestionReason,
    val minutes: Int?,
    val buy: BuyPlace?,
    val photoUrl: String?,
)
