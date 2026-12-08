package com.tiop.core.data.place

import kotlinx.coroutines.flow.Flow

/** Reads the places to eat with what the user bought there. */
interface PlaceReader {
    /** Every [PlaceSummary], by name, again after each change of a place or a meal. */
    val summaries: Flow<List<PlaceSummary>>
}
