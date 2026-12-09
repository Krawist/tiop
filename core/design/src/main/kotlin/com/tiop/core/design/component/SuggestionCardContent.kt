package com.tiop.core.design.component

/**
 * What a [TiopSuggestionCard] says.
 *
 * @property label The label on the photo, such as « Suggestion du jour ».
 * @property title The dish.
 * @property meta The short line on the photo, such as « 20 min »; `null` for none.
 * @property sentence Why Tiop suggests it, in one or two sentences; `null` for none.
 * @property photoUrl The photo of the dish, or the picture of its video; `null` when it has none.
 */
data class SuggestionCardContent(
    val label: String,
    val title: String,
    val meta: String?,
    val sentence: String?,
    val photoUrl: String?,
)
