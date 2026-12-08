package com.tiop.core.data.nutrition

import com.tiop.core.engine.nutrition.DayNeeds
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Reads the needs of a day, from the profile, the zones set by hand and the activity that counts. */
interface NeedsReader {
    /** The [DayNeeds] of [date], again after each change of the profile or of the activity read. */
    fun needsOn(date: LocalDate): Flow<DayNeeds>

    /** The [DayNeeds] of today, again after each change. */
    val needsToday: Flow<DayNeeds>
}
