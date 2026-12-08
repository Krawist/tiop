package com.tiop.feature.places.map

import com.tiop.core.engine.place.GeoPoint

/**
 * A pin of the map.
 *
 * @property number The number of the place, as in the list.
 * @property position Where the place is.
 * @property toTry Whether the user wants to try the place, which colours the pin indigo.
 */
internal data class MapPin(val number: Int, val position: GeoPoint, val toTry: Boolean)
