package com.tiop.core.data.activity

import com.tiop.core.engine.activity.DayActivity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** What Samsung Health knew of the user's effort, as last read, day by day. */
interface ActivityRepository {
    /** The days read from [from] to [to] included, by date, again after each change. */
    fun activitiesBetween(from: LocalDate, to: LocalDate): Flow<List<DayActivity>>

    /** Saves the [days] read, replacing what was read before for the same days. */
    suspend fun save(days: Collection<DayActivity>)
}
