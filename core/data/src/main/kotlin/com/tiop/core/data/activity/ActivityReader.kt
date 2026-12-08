package com.tiop.core.data.activity

import com.tiop.core.engine.activity.DayActivity
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Reads which activity from Samsung Health counts, and what it says of the user's sport days. */
interface ActivityReader {
    /**
     * The activity that counts for the needs of [date]: as read for a past day; today, as « Je mange » says (after the
     * sport, once a session has ended). `null` when the usual sport days apply. Again after each change.
     */
    fun activityFor(date: LocalDate): Flow<DayActivity?>

    /**
     * The days of the week the last four weeks of sessions show, when they differ from the usual sport days; `null`
     * when they agree or no session was seen. Again after each change.
     */
    val seenSportDays: Flow<Set<DayOfWeek>?>
}
