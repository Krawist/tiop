package com.tiop.core.data.place

import com.tiop.core.engine.place.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [PlaceRepository] in memory, for the tests of other modules. */
class FakePlaceRepository : PlaceRepository {
    /** The saved places, by identifier. */
    val saved = MutableStateFlow<Map<String, Place>>(emptyMap())

    override val places: Flow<List<Place>> = saved.map { it.values.sortedBy { place -> place.name } }

    override suspend fun save(place: Place) {
        saved.value += place.id to place
    }
}
