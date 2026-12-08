package com.tiop.core.data.place

import com.tiop.core.engine.place.Place
import java.time.Instant

/**
 * A place with what the user bought there.
 *
 * @property place The place.
 * @property dishes The dishes bought there with their last price, the latest first.
 * @property visits When meals were bought there, the latest first.
 */
data class PlaceSummary(val place: Place, val dishes: List<PricedDish>, val visits: List<Instant>)
