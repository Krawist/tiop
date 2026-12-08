package com.tiop.feature.today.reminder

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.data.meal.MorningAnswerRepository
import com.tiop.core.data.meal.Suggester
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.meal.MorningAnswer
import com.tiop.core.engine.meal.ReminderRules
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

// The meal time is learned from the main meals of the last four weeks.
private const val LEARNING_DAYS = 28L

/** Default implementation for [MealPlanner]. */
@Singleton
internal class MealPlannerImpl @Inject constructor(
    private val meals: MealRepository,
    private val answers: MorningAnswerRepository,
    private val suggester: Suggester,
    private val dishes: DishRepository,
    private val rules: ReminderRules,
    private val clock: Clock,
) : MealPlanner {
    override suspend fun suggestion(today: LocalDate): MealReminder? {
        val eaten = mainMealsBetween(from = today, to = today)
        val answer = answers.answersBetween(from = today, to = today).first()[today]
        val needed = eaten.isEmpty() && answer != MorningAnswer.SomeoneCooks && answer != MorningAnswer.Bought
        return if (needed) {
            suggester.suggestions(date = today, minutes = null, available = emptyList()).first()?.main?.let { main ->
                dishes.getRecipe(main.dishId)?.let {
                    MealReminder(dishId = main.dishId, name = it.dish.name, kind = main.kind, reason = main.reason)
                }
            }
        } else {
            null
        }
    }

    override suspend fun reminderTime(set: LocalTime?, today: LocalDate): LocalTime = rules.mealReminderTime(
        set = set,
        eatenAt = mainMealsBetween(from = today.minusDays(LEARNING_DAYS), to = today.minusDays(1))
            .map { it.eatenAt.atZone(clock.zone).toLocalTime() },
    )

    /** Returns the main meals logged from [from] to [to] included: every meal but the snacks. */
    private suspend fun mainMealsBetween(from: LocalDate, to: LocalDate) = meals.mealsBetween(
        from = from.atStartOfDay(clock.zone).toInstant(),
        to = to.plusDays(1).atStartOfDay(clock.zone).toInstant(),
    ).first().filter { it.origin != MealOrigin.Snack }
}
