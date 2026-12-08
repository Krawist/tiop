package com.tiop.core.data.place

import com.tiop.core.engine.place.GeoPoint

/** A [LocationReader] that gives the position the test sets, for the tests of other modules. */
class FakeLocationReader : LocationReader {
    /** What [current] gives; `null` as when the user refused. */
    var position: GeoPoint? = null

    override suspend fun current(): GeoPoint? = position
}
