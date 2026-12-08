package com.tiop.core.engine.place

import com.tiop.core.engine.meal.MealLog
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.asin
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val EARTH_RADIUS_METRES = 6_371_000.0

// Streets are not straight lines: a walk is about a third longer than the distance as the crow flies. People walk
// about 80 m a minute (4.8 km/h).
private const val DETOUR = 1.3
private const val METRES_PER_MINUTE = 80.0

// Within 150 m, the user stands at the place: a GPS fix in a town is often 50 to 100 m off.
private const val PLACE_RADIUS_METRES = 150.0

/** Default implementation for [PlaceRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class PlaceRulesImpl @Inject constructor() : PlaceRules {
    override fun walkingMinutes(from: GeoPoint, to: GeoPoint): Int =
        ceil(metresBetween(from, to) * DETOUR / METRES_PER_MINUTE).toInt().coerceAtLeast(1)

    override fun isOpen(place: Place, time: LocalTime): Boolean? {
        val opens = place.opensAt
        val closes = place.closesAt
        return if (opens != null && closes != null) {
            // A place that closes before it opens, such as 18:00 to 02:00, stays open past midnight.
            if (opens <= closes) time >= opens && time < closes else time >= opens || time < closes
        } else {
            null
        }
    }

    override fun placeAt(places: Collection<Place>, position: GeoPoint): Place? = places
        .map { it to metresBetween(it.position, position) }
        .filter { it.second <= PLACE_RADIUS_METRES }
        .minByOrNull { it.second }
        ?.first

    override fun pricesOf(meals: Collection<MealLog>, zone: ZoneId): List<DishPrice> = meals
        .filter { it.priceFcfa != null }
        .sortedByDescending { it.eatenAt }
        .distinctBy { it.dishId }
        .mapNotNull { meal ->
            meal.priceFcfa?.let {
                DishPrice(dishId = meal.dishId, priceFcfa = it, date = meal.eatenAt.atZone(zone).toLocalDate())
            }
        }

    /** Returns the distance between [from] and [to] on the ground, in metres (haversine). */
    private fun metresBetween(from: GeoPoint, to: GeoPoint): Double {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(to.longitude - from.longitude)
        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return 2 * EARTH_RADIUS_METRES * asin(sqrt(a))
    }
}
