package com.tiop.core.data.nutrition

import com.tiop.core.engine.nutrition.DailyNeedsImpl
import com.tiop.core.engine.nutrition.DayNeeds
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * A [NeedsReader] that computes the needs from the [profiles] with the real rules and no activity read, for the tests
 * of other modules; today is the day of [clock].
 */
class ProfileNeedsReader(private val profiles: NutritionProfileRepository, private val clock: Clock) : NeedsReader {
    private val needs = DailyNeedsImpl()

    override fun needsOn(date: LocalDate): Flow<DayNeeds> = combine(profiles.profile, profiles.overrides) {
            profile,
            overrides,
        ->
        needs.needsOf(profile = profile, date = date, activity = null, overrides = overrides)
    }

    override val needsToday: Flow<DayNeeds>
        get() = needsOn(LocalDate.now(clock))
}
