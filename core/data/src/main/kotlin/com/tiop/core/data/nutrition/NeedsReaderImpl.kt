package com.tiop.core.data.nutrition

import com.tiop.core.data.activity.ActivityReader
import com.tiop.core.engine.nutrition.DailyNeeds
import com.tiop.core.engine.nutrition.DayNeeds
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Default implementation for [NeedsReader]. */
@Singleton
internal class NeedsReaderImpl @Inject constructor(
    private val profiles: NutritionProfileRepository,
    private val activity: ActivityReader,
    private val needs: DailyNeeds,
    private val clock: Clock,
) : NeedsReader {
    override fun needsOn(date: LocalDate): Flow<DayNeeds> =
        combine(profiles.profile, profiles.overrides, activity.activityFor(date)) { profile, overrides, counted ->
            needs.needsOf(profile = profile, date = date, activity = counted, overrides = overrides)
        }

    override val needsToday: Flow<DayNeeds>
        get() = needsOn(LocalDate.now(clock))
}
