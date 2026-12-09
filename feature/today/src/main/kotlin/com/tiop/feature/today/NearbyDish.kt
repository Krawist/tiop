package com.tiop.feature.today

import java.time.LocalTime

/**
 * A dish to buy at a place of the user's map, as « À acheter près de toi » lists it.
 *
 * @property placeName The place.
 * @property dishName The dish bought there last.
 * @property priceFcfa Its last price, in CFA francs.
 * @property minutes How many minutes away on foot; `null` when the position is unknown.
 * @property closesAt When the place closes; `null` when its hours are unknown.
 */
internal data class NearbyDish(
    val placeName: String,
    val dishName: String,
    val priceFcfa: Int,
    val minutes: Int?,
    val closesAt: LocalTime?,
)
