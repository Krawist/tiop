package com.tiop.core.engine.week

import java.time.LocalDate

/** Learns the user's rhythm: how they usually eat on each day of the week. */
interface RhythmRules {
    /**
     * Reads the [meals] of the [weeks] before [today] and creates one [RhythmStat] per day of the week, Monday first.
     * A day counts once: cooked if a meal was cooked, else leftovers, else bought, else out.
     */
    fun statsOf(meals: Collection<JudgedMeal>, today: LocalDate, weeks: Int): List<RhythmStat>
}
