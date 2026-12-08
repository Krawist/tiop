package com.tiop.core.data.nutrition

import com.tiop.core.engine.nutrition.DayNeeds
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** A [NeedsReader] that gives what the test sets, whatever the day, for the tests of other modules. */
class FakeNeedsReader : NeedsReader {
    /** What [needsOn] gives: no zone and no basis, a rest day, until the test sets them. */
    val needs = MutableStateFlow(DayNeeds(zones = emptyMap(), basis = null, sportDay = false))

    override fun needsOn(date: LocalDate): Flow<DayNeeds> = needs

    override val needsToday: Flow<DayNeeds> = needs
}
