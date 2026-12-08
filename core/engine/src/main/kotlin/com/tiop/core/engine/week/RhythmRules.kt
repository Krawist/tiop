package com.tiop.core.engine.week

import com.tiop.core.engine.meal.MorningAnswer
import java.time.LocalDate

/** Learns the user's rhythm: how they usually eat on each day of the week. */
interface RhythmRules {
    /**
     * Reads the [meals] and the morning [answers] of the [weeks] before [today] and creates one [RhythmStat] per day of
     * the week, Monday first. A day counts once: cooked if a meal was cooked, else leftovers, else bought; a day
     * without a main meal counts as its answer said (someone cooks, leftovers, bought), else out.
     */
    fun statsOf(
        meals: Collection<JudgedMeal>,
        answers: Map<LocalDate, MorningAnswer>,
        today: LocalDate,
        weeks: Int,
    ): List<RhythmStat>
}
