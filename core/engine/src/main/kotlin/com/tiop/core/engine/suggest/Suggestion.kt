package com.tiop.core.engine.suggest

/**
 * One dish suggested.
 *
 * @property dishId The dish.
 * @property kind What the user is asked to do.
 * @property reason Why it is suggested.
 * @property minutes Its total time; `null` when unknown, for a leftover or a dish to buy.
 * @property buy Where to buy it and for how much; `null` unless [kind] is [SuggestionKind.Buy].
 */
data class Suggestion(
    val dishId: String,
    val kind: SuggestionKind,
    val reason: SuggestionReason,
    val minutes: Int?,
    val buy: BuyOption? = null,
)
