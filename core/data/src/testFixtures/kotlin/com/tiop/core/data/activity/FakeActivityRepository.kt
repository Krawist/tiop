package com.tiop.core.data.activity

import com.tiop.core.engine.activity.DayActivity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** An [ActivityRepository] in memory, for the tests of other modules. */
class FakeActivityRepository : ActivityRepository {
    /** The days saved, by date. */
    val saved = MutableStateFlow<Map<LocalDate, DayActivity>>(emptyMap())

    override fun activitiesBetween(from: LocalDate, to: LocalDate): Flow<List<DayActivity>> =
        saved.map { days -> days.values.filter { it.date in from..to }.sortedBy { it.date } }

    override suspend fun save(days: Collection<DayActivity>) {
        saved.value += days.associateBy { it.date }
    }
}
