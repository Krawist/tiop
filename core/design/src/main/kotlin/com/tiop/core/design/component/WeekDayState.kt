package com.tiop.core.design.component

/** How a day shows in a [TiopWeekStrip]. */
enum class WeekDayState {
    /** A balanced day: leaf, filled. */
    Balanced,

    /** A past day that was not balanced, or without meals. */
    Past,

    /** Today: circled in terracotta. */
    Today,

    /** A day to come. */
    Coming,
}
