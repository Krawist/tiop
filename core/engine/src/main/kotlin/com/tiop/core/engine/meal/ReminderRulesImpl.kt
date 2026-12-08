package com.tiop.core.engine.meal

import com.tiop.core.engine.week.RhythmStat
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

// A weekday is nearly certain when at least four of them went the same way nine times out of ten. Days without a
// meal logged say nothing of the user's habits, so « out » never makes a weekday certain.
private const val CERTAIN_SHARE = 0.9
private const val CERTAIN_DAYS = 4

private const val MINUTES_BEFORE_MEAL = 30L

// Too few meals say nothing of the user's habits: the default time stays until a week of them.
private const val LEARNED_MEALS = 7
private val DEFAULT_MEAL_REMINDER: LocalTime = LocalTime.of(13, 30)

/** Default implementation for [ReminderRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class ReminderRulesImpl @Inject constructor() : ReminderRules {
    override fun shouldAskMorning(
        mealsToday: Int,
        answered: Boolean,
        leftoverCovers: Boolean,
        rhythm: RhythmStat?,
    ): Boolean = mealsToday == 0 && !answered && !leftoverCovers && rhythm?.let { !isNearlyCertain(it) } ?: true

    override fun mealReminderTime(set: LocalTime?, eatenAt: Collection<LocalTime>): LocalTime = set
        ?: eatenAt.takeIf { it.size >= LEARNED_MEALS }
            ?.sorted()
            ?.let { it[it.size / 2].minusMinutes(MINUTES_BEFORE_MEAL) }
        ?: DEFAULT_MEAL_REMINDER

    /** Returns whether the days of the [rhythm] were almost always cooked, leftovers or bought the same way. */
    private fun isNearlyCertain(rhythm: RhythmStat): Boolean =
        rhythm.days >= CERTAIN_DAYS && listOf(rhythm.cooked, rhythm.leftovers, rhythm.bought).max() >= CERTAIN_SHARE
}
