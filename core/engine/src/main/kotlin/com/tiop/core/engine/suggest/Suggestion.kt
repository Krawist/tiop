package com.tiop.core.engine.suggest

/**
 * One dish suggested.
 *
 * @property dishId The dish.
 * @property kind What the user is asked to do.
 * @property reason Why it is suggested.
 * @property minutes Its total time; `null` when unknown or for a leftover.
 */
data class Suggestion(val dishId: String, val kind: SuggestionKind, val reason: SuggestionReason, val minutes: Int?)
