package com.tiop.core.data.activity

import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.engine.activity.ActivityRules
import com.tiop.core.engine.activity.DayActivity
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// The usual sport days are compared with four weeks of sessions.
private const val HABIT_DAYS = 27L

/** Default implementation for [ActivityReader]. */
@Singleton
internal class ActivityReaderImpl @Inject constructor(
    private val activities: ActivityRepository,
    private val profiles: NutritionProfileRepository,
    private val rules: ActivityRules,
    private val clock: Clock,
) : ActivityReader {
    override fun activityFor(date: LocalDate): Flow<DayActivity?> =
        combine(activities.activitiesBetween(from = date, to = date), profiles.profile) { read, profile ->
            rules.activityThatCounts(
                read = read.firstOrNull(),
                date = date,
                today = LocalDate.now(clock),
                now = clock.instant(),
                timing = profile.sportTiming,
            )
        }

    override val seenSportDays: Flow<Set<DayOfWeek>?>
        get() {
            val today = LocalDate.now(clock)
            return combine(
                activities.activitiesBetween(from = today.minusDays(HABIT_DAYS), to = today),
                profiles.profile,
            ) {
                    read,
                    profile,
                ->
                rules.seenSportDays(activities = read, usual = profile.sportDays)
            }
        }
}
