package com.tiop.feature.recipes.pantry

/**
 * What « Ton frigo » shows.
 *
 * @property loading Whether the foods are still being read.
 * @property shelves The foods by group, in the order of [com.tiop.core.engine.pantry.PantryGroup]; empty groups are
 *   left out.
 * @property ask What the user types, before it is read.
 * @property heard What the user said last, as Tiop read it; `null` before anything is said.
 * @property found How many foods Tiop found in what was [heard].
 */
internal data class PantryUiState(
    val loading: Boolean,
    val shelves: List<PantryShelf>,
    val ask: String,
    val heard: String?,
    val found: Int,
)
