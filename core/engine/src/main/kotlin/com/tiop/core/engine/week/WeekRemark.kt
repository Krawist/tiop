package com.tiop.core.engine.week

/** What Tiop says of the week, the most pressing first. */
sealed interface WeekRemark {
    /** No meal logged in the last days. */
    data object Empty : WeekRemark

    /**
     * Green vegetables are late.
     *
     * @property days Days since the last meal with green vegetables; `null` when none was logged in the last weeks.
     */
    data class NoGreen(val days: Int?) : WeekRemark

    /**
     * Main meals lacked protein.
     *
     * @property meals How many, over the last seven days.
     */
    data class MissingProtein(val meals: Int) : WeekRemark

    /**
     * A dish came back too soon.
     *
     * @property dishId The dish eaten twice in three days.
     */
    data class RepeatedDish(val dishId: String) : WeekRemark

    /** The rules are kept. */
    data object Balanced : WeekRemark
}
