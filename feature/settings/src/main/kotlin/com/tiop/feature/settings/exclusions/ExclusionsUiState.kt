package com.tiop.feature.settings.exclusions

import com.tiop.core.engine.model.Ingredient

/**
 * What « Jamais dans mes plats » shows.
 *
 * @property groups The foods kept out, by name; `null` while they load.
 * @property query What the user searches, as typed.
 * @property results The ingredients that match [query], every variant of the food.
 * @property selected Identifiers of the [results] the user ticked.
 * @property rawOnly Whether the ticked foods are kept out only raw.
 */
internal data class ExclusionsUiState(
    val groups: List<ExclusionGroup>?,
    val query: String,
    val results: List<Ingredient>,
    val selected: Set<String>,
    val rawOnly: Boolean,
)
