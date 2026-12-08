package com.tiop.core.engine.activity

import com.tiop.core.engine.model.SportTiming
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

// A day of the week is a habit when a session was seen on it in two weeks of four at least.
private const val HABIT_WEEKS = 2

/** Default implementation for [ActivityRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class ActivityRulesImpl @Inject constructor() : ActivityRules {
    override fun activityThatCounts(
        read: DayActivity?,
        date: LocalDate,
        today: LocalDate,
        now: Instant,
        timing: SportTiming,
    ): DayActivity? = when {
        date.isBefore(today) -> read
        timing == SportTiming.AfterSport -> read?.takeIf { activity ->
            activity.sessionEnds.orEmpty().any { it <= now }
        }
        else -> null
    }

    override fun seenSportDays(activities: Collection<DayActivity>, usual: Set<DayOfWeek>): Set<DayOfWeek>? {
        val seen = activities
            .filter { it.sessionEnds.orEmpty().isNotEmpty() }
            .groupingBy { it.date.dayOfWeek }
            .eachCount()
            .filterValues { it >= HABIT_WEEKS }
            .keys
        // No session at all is no habit to offer: Samsung Health may simply not record the sport.
        return seen.takeIf { it.isNotEmpty() && it != usual }
    }
}
