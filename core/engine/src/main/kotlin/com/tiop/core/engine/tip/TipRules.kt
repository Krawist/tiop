package com.tiop.core.engine.tip

import com.tiop.core.engine.week.WeekState

/** Chooses the tip of « Le savais-tu ? ». */
interface TipRules {
    /**
     * Reads the [week] and returns the [NutritionTip] to show: first one about what the week misses, else a general
     * one; never the [last] one shown, so a tip is not shown twice in a row.
     */
    fun tipOf(week: WeekState, last: NutritionTip?): NutritionTip
}
