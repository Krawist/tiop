package com.tiop.core.engine.suggest

/**
 * What Tiop suggests for today.
 *
 * @property main The suggestion.
 * @property alternatives Up to three others, for « Autre chose ».
 */
data class Suggestions(val main: Suggestion, val alternatives: List<Suggestion>)
