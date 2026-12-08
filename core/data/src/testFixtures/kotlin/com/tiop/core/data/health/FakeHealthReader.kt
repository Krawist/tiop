package com.tiop.core.data.health

import com.tiop.core.engine.activity.DayActivity
import java.time.LocalDate

/** A [HealthReader] that gives what the test sets, for the tests of other modules. */
class FakeHealthReader : HealthReader {
    /** What [activities] gives, whatever the days. */
    var days: List<DayActivity> = emptyList()

    /** What [latestWeight] gives. */
    var weight: MeasuredWeight? = null

    override suspend fun activities(from: LocalDate, to: LocalDate): List<DayActivity> = days

    override suspend fun latestWeight(from: LocalDate): MeasuredWeight? = weight
}
