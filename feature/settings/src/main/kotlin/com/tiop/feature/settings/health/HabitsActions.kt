package com.tiop.feature.settings.health

import com.tiop.core.engine.model.SportTiming

/** What the user changes of their habits in « Santé et nutrition ». */
internal interface HabitsActions {
    /** Saves the time of the main meal the user wrote, such as « 14:00 - 17:00 »; returns whether it is a range. */
    fun saveMealWindow(text: String): Boolean

    /** Saves whether the user eats before or after the sport. */
    fun onSportTimingSelected(timing: SportTiming)

    /** Takes the days of the sessions read as the usual sport days. */
    fun onUseSeenSportDays()
}
