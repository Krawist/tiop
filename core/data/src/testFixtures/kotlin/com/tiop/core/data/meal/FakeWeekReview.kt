package com.tiop.core.data.meal

import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.week.JudgedMeal
import com.tiop.core.engine.week.RhythmStat
import com.tiop.core.engine.week.WeekRemark
import com.tiop.core.engine.week.WeekState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** A [WeekReview] that gives what the test sets, for the tests of other modules. */
class FakeWeekReview : WeekReview {
    /** The meals [judgedMeals] gives, whatever the days asked. */
    val meals = MutableStateFlow<List<JudgedMeal>>(emptyList())

    override fun judgedMeals(days: Long): Flow<List<JudgedMeal>> = meals

    override val state = MutableStateFlow(
        WeekState(
            daysSinceGreen = null,
            mealsWithoutProtein = 0,
            recentDishes = emptySet(),
            mainMeals = 0,
            mealsWithGreen = 0,
            mood = Mood.Neutral,
            remark = WeekRemark.Empty,
        ),
    )

    override val rhythm = MutableStateFlow<List<RhythmStat>>(emptyList())
}
