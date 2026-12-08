package com.tiop.core.data.plan

import com.tiop.core.engine.plan.PlanChoice
import com.tiop.core.engine.plan.PlannedDay
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** The plan of the week, re-planned after each meal logged and each choice of the user. */
interface WeekPlanReader {
    /** The plan of the week of [today], Monday to Sunday, again after each change of what it depends on. */
    fun plan(today: LocalDate): Flow<List<PlannedDay>>

    /** Keeps the [choice] of the user for [date], or forgets it when `null`, so that the proposal comes back. */
    suspend fun choose(date: LocalDate, choice: PlanChoice?)
}
