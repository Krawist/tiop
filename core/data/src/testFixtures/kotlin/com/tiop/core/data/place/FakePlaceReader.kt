package com.tiop.core.data.place

import kotlinx.coroutines.flow.MutableStateFlow

/** A [PlaceReader] that gives what the test sets, for the tests of other modules. */
class FakePlaceReader : PlaceReader {
    override val summaries = MutableStateFlow<List<PlaceSummary>>(emptyList())
}
