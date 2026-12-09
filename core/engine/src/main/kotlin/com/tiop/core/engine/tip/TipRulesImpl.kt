package com.tiop.core.engine.tip

import com.tiop.core.engine.week.WeekState
import javax.inject.Inject
import javax.inject.Singleton

// From the second day without green vegetables, the tips speak of them first, as the suggestion does.
private const val GREENS_DUE_DAYS = 2

private val GreenTips = listOf(NutritionTip.GreensIron, NutritionTip.GreensFibre)

/** Default implementation for [TipRules]. */
@Singleton
class TipRulesImpl @Inject constructor() : TipRules {
    override fun tipOf(week: WeekState, last: NutritionTip?): NutritionTip {
        val greensDue = week.daysSinceGreen?.let { it >= GREENS_DUE_DAYS } ?: true
        val ofTheWeek = GreenTips.takeIf { greensDue }.orEmpty() +
            listOf(NutritionTip.ProteinEachMeal).takeIf { week.mealsWithoutProtein > 0 }.orEmpty()
        return ofTheWeek.firstOrNull { it != last } ?: nextAfter(last)
    }

    /** Returns the tip that follows [last] in the list of tips, the first after the end; the first without [last]. */
    private fun nextAfter(last: NutritionTip?): NutritionTip {
        val tips = NutritionTip.entries
        return last?.let { tips[(it.ordinal + 1) % tips.size] } ?: tips.first()
    }
}
