package com.tiop.core.data.preferences

import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow

/** A [ReminderSettingsRepository] in memory, starting at 7:45 and a learned meal time, for other modules' tests. */
class FakeReminderSettingsRepository : ReminderSettingsRepository {
    override val morningTime = MutableStateFlow<LocalTime>(LocalTime.of(7, 45))

    override val mealTime = MutableStateFlow<LocalTime?>(null)

    override suspend fun setMorningTime(time: LocalTime) {
        morningTime.value = time
    }

    override suspend fun setMealTime(time: LocalTime?) {
        mealTime.value = time
    }
}
