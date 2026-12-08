package com.tiop.core.data.place

import com.tiop.core.engine.place.Place
import kotlinx.coroutines.flow.Flow

/** The places where the user buys meals. */
interface PlaceRepository {
    /** The places, by name, again after each change. */
    val places: Flow<List<Place>>

    /** Saves the [place], replacing the one of the same identifier. */
    suspend fun save(place: Place)
}
