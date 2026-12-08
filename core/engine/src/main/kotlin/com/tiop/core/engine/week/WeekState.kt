package com.tiop.core.engine.week

import com.tiop.core.engine.model.Mood

/**
 * The state of the user's week, which gives the mood of the day and what Tiop suggests.
 *
 * @property daysSinceGreen Days since the last meal with green vegetables, 0 today; `null` when none was logged.
 * @property mealsWithoutProtein Main meals of the last seven days without protein.
 * @property recentDishes The dishes eaten in the last three days, which the suggestion leaves out.
 * @property mainMeals Main meals of the current week, Monday to today.
 * @property mealsWithGreen Of them, those with green vegetables.
 * @property mood The mood of the day it gives.
 * @property remark What Tiop says of it.
 */
data class WeekState(
    val daysSinceGreen: Int?,
    val mealsWithoutProtein: Int,
    val recentDishes: Set<String>,
    val mainMeals: Int,
    val mealsWithGreen: Int,
    val mood: Mood,
    val remark: WeekRemark,
)
