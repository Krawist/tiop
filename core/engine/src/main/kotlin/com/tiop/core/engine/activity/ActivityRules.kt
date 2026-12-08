package com.tiop.core.engine.activity

import com.tiop.core.engine.model.SportTiming
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

/** Decides which activity read from Samsung Health counts, and what it says of the user's habits. */
interface ActivityRules {
    /**
     * Returns the activity that counts for the needs of [date], from what was [read]: a past day counts as it was.
     * Today, a user who eats after the sport ([timing]) counts it once a session has ended before [now]; one who eats
     * before counts the usual sport days only (`null`), until the day is over.
     */
    fun activityThatCounts(
        read: DayActivity?,
        date: LocalDate,
        today: LocalDate,
        now: Instant,
        timing: SportTiming,
    ): DayActivity?

    /**
     * Reads the [activities] of the last four weeks and returns the days of the week with a session in at least two of
     * them, when they differ from the [usual] sport days; `null` when they agree or no session was seen.
     */
    fun seenSportDays(activities: Collection<DayActivity>, usual: Set<DayOfWeek>): Set<DayOfWeek>?
}
