package com.tiop.core.engine.place

import com.tiop.core.engine.meal.MealLog
import java.time.LocalTime
import java.time.ZoneId

/** The rules of the places to eat: how far they are, whether they are open, and what they sell. */
interface PlaceRules {
    /** Returns how many minutes it takes to walk from [from] to [to], one at least. */
    fun walkingMinutes(from: GeoPoint, to: GeoPoint): Int

    /** Returns whether the [place] is open at [time]; `null` when its hours are unknown. */
    fun isOpen(place: Place, time: LocalTime): Boolean?

    /** Returns the place of [places] the user stands at, at [position]: the nearest within a few steps, if any. */
    fun placeAt(places: Collection<Place>, position: GeoPoint): Place?

    /**
     * Reads the [meals] bought at a place and returns the last price paid for each dish, the latest first; days are
     * those of [zone].
     */
    fun pricesOf(meals: Collection<MealLog>, zone: ZoneId): List<DishPrice>
}
