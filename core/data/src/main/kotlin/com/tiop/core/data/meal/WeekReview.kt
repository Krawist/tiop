package com.tiop.core.data.meal

import com.tiop.core.engine.week.JudgedMeal
import com.tiop.core.engine.week.RhythmStat
import com.tiop.core.engine.week.WeekState
import kotlinx.coroutines.flow.Flow

/** The meals of the last weeks judged against the balance rules, and what they say of the week and of the rhythm. */
interface WeekReview {
    /** The meals of the last [days] days with what their dish brings, again after each change. */
    fun judgedMeals(days: Long): Flow<List<JudgedMeal>>

    /** The state of the week today, again after each change. */
    val state: Flow<WeekState>

    /** How the user usually eats on each day of the week, from the last eight weeks, Monday first. */
    val rhythm: Flow<List<RhythmStat>>
}
