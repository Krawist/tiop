package com.tiop.core.data.health

import com.tiop.core.engine.activity.DayActivity
import java.time.LocalDate

/** Reads what Samsung Health knows of the user's body and effort, through Health Connect. */
interface HealthReader {
    /**
     * Returns the activity of each day from [from] to [to] included: active calories, sessions and steps, each
     * `null` when the user did not allow it or Samsung Health shared nothing of it that day. Throws when Health
     * Connect cannot be reached.
     */
    suspend fun activities(from: LocalDate, to: LocalDate): List<DayActivity>

    /**
     * Returns the last weight recorded since [from]; `null` when there is none or the user did not allow it. Throws
     * when Health Connect cannot be reached.
     */
    suspend fun latestWeight(from: LocalDate): MeasuredWeight?
}
