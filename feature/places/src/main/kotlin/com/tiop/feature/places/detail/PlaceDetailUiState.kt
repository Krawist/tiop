package com.tiop.feature.places.detail

import com.tiop.core.data.place.PlaceSummary
import com.tiop.core.engine.place.GeoPoint

/** What « Fiche d'un lieu » shows. */
internal sealed interface PlaceDetailUiState {
    /**
     * The place.
     *
     * @property summary The place with its dishes, prices and visits.
     * @property me Where the user is; `null` when unknown.
     * @property minutes How many minutes away it is on foot; `null` when the user's position is unknown.
     * @property open Whether it is open now; `null` when its hours are unknown.
     * @property visitsThisMonth How many meals were bought there this month.
     */
    data class Shown(
        val summary: PlaceSummary,
        val me: GeoPoint?,
        val minutes: Int?,
        val open: Boolean?,
        val visitsThisMonth: Int,
    ) : PlaceDetailUiState

    /** The place is no longer there. */
    data object Missing : PlaceDetailUiState
}
