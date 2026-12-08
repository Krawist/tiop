package com.tiop.feature.places

import com.tiop.core.engine.place.GeoPoint

/**
 * What « Carte » shows.
 *
 * @property loading Whether the places are still being read.
 * @property me Where the user is; `null` when unknown.
 * @property places The places kept by the [filters], the nearest first, numbered in that order.
 * @property hasPlaces Whether the user has any place, filtered out or not.
 * @property filters The active filter chips.
 */
internal data class PlacesUiState(
    val loading: Boolean,
    val me: GeoPoint?,
    val places: List<ShownPlace>,
    val hasPlaces: Boolean,
    val filters: Set<PlaceFilter>,
)
