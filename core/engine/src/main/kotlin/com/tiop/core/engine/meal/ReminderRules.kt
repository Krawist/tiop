package com.tiop.core.engine.meal

import com.tiop.core.engine.week.RhythmStat
import java.time.LocalTime

/** Decides when Tiop asks in the morning and when it suggests before the meal. */
interface ReminderRules {
    /**
     * Returns whether the morning question is worth asking today: nothing is known for the day yet ([mealsToday],
     * [answered]), no leftover covers it ([leftoverCovers]) and the [rhythm] of the weekday is not nearly certain.
     */
    fun shouldAskMorning(mealsToday: Int, answered: Boolean, leftoverCovers: Boolean, rhythm: RhythmStat?): Boolean

    /**
     * Returns when to suggest the meal: the time the user [set], or half an hour before the middle of the times the
     * main meals were [eatenAt], or 13:30 without either.
     */
    fun mealReminderTime(set: LocalTime?, eatenAt: Collection<LocalTime>): LocalTime
}
