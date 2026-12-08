package com.tiop.core.engine.plan

/** Proposes the plan of the week, re-planned every day from what the user logged. */
interface WeekPlanner {
    /**
     * Reads the [input] and returns one [PlannedDay] per day: what was eaten on a day logged, what the user chose, or
     * else the leftovers still good, or the suggestion of the day, a dish that keeps cooked for two days when the next
     * day the user rarely cooks.
     */
    fun plan(input: PlanInput): List<PlannedDay>
}
