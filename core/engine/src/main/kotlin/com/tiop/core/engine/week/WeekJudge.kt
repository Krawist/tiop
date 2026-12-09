package com.tiop.core.engine.week

import java.time.LocalDate

/** Judges the week against the balance rules: green vegetables every three days, protein each main meal, variety. */
interface WeekJudge {
    /** Reads the [meals] of the last weeks and creates the [WeekState] of [today]. */
    fun stateOf(meals: Collection<JudgedMeal>, today: LocalDate): WeekState

    /** Reads the [meals] and returns how balanced the main meals of the [day] were. */
    fun balanceOf(meals: Collection<JudgedMeal>, day: LocalDate): DayBalance
}
