package com.tiop.core.design.component

/**
 * What a [TiopSuggestionCard] says.
 *
 * @property label The small title above, such as « Suggestion du jour ».
 * @property title The dish.
 * @property meta The line under it, such as « 20 min · À cuisiner · 1 portion ».
 * @property sentence Why Tiop suggests it, in one or two sentences; `null` for none.
 */
data class SuggestionCardContent(val label: String, val title: String, val meta: String, val sentence: String?)
