package com.tiop.feature.today

import com.tiop.core.data.nutrition.NutritionReader
import com.tiop.core.data.pantry.QuickDishReader
import com.tiop.core.data.place.LocationReader
import javax.inject.Inject

/**
 * The readers of the parts of « Aujourd'hui » below the week, together.
 *
 * @property nutrition The nutrition of the dish of the day and of the day itself.
 * @property quick The dishes made quickly that fit « Ton frigo » and the exclusions.
 * @property location Where the phone is, to find the nearest places.
 */
internal class TodayReaders @Inject constructor(
    val nutrition: NutritionReader,
    val quick: QuickDishReader,
    val location: LocationReader,
)
