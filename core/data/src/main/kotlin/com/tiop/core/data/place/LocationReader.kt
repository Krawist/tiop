package com.tiop.core.data.place

import com.tiop.core.engine.place.GeoPoint

/** Reads where the phone is. */
interface LocationReader {
    /** Returns where the phone is now; `null` when the user did not allow it or no position could be read. */
    suspend fun current(): GeoPoint?
}
