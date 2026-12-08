package com.tiop.core.engine.place

/**
 * A point on the map.
 *
 * @property latitude Degrees north of the equator, negative south.
 * @property longitude Degrees east of Greenwich, negative west.
 */
data class GeoPoint(val latitude: Double, val longitude: Double)
