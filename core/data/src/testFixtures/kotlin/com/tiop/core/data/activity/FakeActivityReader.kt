package com.tiop.core.data.activity

import com.tiop.core.engine.activity.DayActivity
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** An [ActivityReader] that gives what the test sets, whatever the day, for the tests of other modules. */
class FakeActivityReader : ActivityReader {
    /** What [activityFor] gives. */
    val activity = MutableStateFlow<DayActivity?>(null)

    override fun activityFor(date: LocalDate): Flow<DayActivity?> = activity

    override val seenSportDays = MutableStateFlow<Set<DayOfWeek>?>(null)
}
