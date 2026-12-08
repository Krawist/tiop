package com.tiop.core.data.nutrition

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [NutritionReader] that gives what the test sets and remembers what it was asked, for other modules' tests. */
class FakeNutritionReader : NutritionReader {
    /** What [dish] gives, whatever the dish. */
    val dishReport = MutableStateFlow<DishReport?>(null)

    /** What [day] gives, whatever the day; `null` gives no report. */
    val dayReport = MutableStateFlow<DayReport?>(null)

    /** The portions asked last, for a dish. */
    var askedPortions: Double? = null

    override fun dish(dishId: String, userPortions: Double, date: LocalDate): Flow<DishReport?> = dishReport.map {
        askedPortions = userPortions
        it
    }

    override fun day(date: LocalDate): Flow<DayReport> = dayReport.map { checkNotNull(it) { "No day report set" } }
}
