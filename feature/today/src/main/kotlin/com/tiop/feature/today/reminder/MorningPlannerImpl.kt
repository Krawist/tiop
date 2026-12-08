package com.tiop.feature.today.reminder

import com.tiop.core.data.meal.LeftoverRepository
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.data.meal.MorningAnswerRepository
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.engine.meal.ReminderRules
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Default implementation for [MorningPlanner]. */
@Singleton
internal class MorningPlannerImpl @Inject constructor(
    private val meals: MealRepository,
    private val answers: MorningAnswerRepository,
    private val leftovers: LeftoverRepository,
    private val review: WeekReview,
    private val rules: ReminderRules,
    private val clock: Clock,
) : MorningPlanner {
    override suspend fun shouldAsk(today: LocalDate): Boolean {
        val eaten = meals.mealsBetween(
            from = today.atStartOfDay(clock.zone).toInstant(),
            to = today.plusDays(1).atStartOfDay(clock.zone).toInstant(),
        ).first()
        // A leftover covers the day when a whole portion of it is still good today.
        val covered = leftovers.leftovers.first().any { !it.goodUntil.isBefore(today) && it.portions >= 1.0 }
        return rules.shouldAskMorning(
            mealsToday = eaten.size,
            answered = today in answers.answersBetween(from = today, to = today).first(),
            leftoverCovers = covered,
            rhythm = review.rhythm.first().firstOrNull { it.weekday == today.dayOfWeek },
        )
    }
}
