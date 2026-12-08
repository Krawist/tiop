package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.week.JudgedMeal
import com.tiop.core.engine.week.MealBalance
import com.tiop.core.engine.week.RhythmStat
import com.tiop.core.engine.week.WeekState
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

// The week is judged on four weeks of meals (the last green vegetables may be older than a week); the rhythm on eight.
private const val STATE_DAYS = 28L
private const val RHYTHM_WEEKS = 8

/** Default implementation for [WeekReview]. */
@Singleton
internal class WeekReviewImpl @Inject constructor(
    private val meals: MealRepository,
    private val dishes: DishRepository,
    private val ingredients: IngredientRepository,
    private val answers: MorningAnswerRepository,
    private val judges: WeekJudges,
    private val clock: Clock,
) : WeekReview {
    override fun judgedMeals(days: Long): Flow<List<JudgedMeal>> {
        val today = LocalDate.now(clock)
        return meals.mealsBetween(
            from = today.minusDays(days - 1).atStartOfDay(clock.zone).toInstant(),
            to = today.plusDays(1).atStartOfDay(clock.zone).toInstant(),
        ).map { logged ->
            val balances = logged.map { it.dishId }.distinct().associateWith { balanceOf(it) }
            logged.map { meal ->
                JudgedMeal(
                    date = meal.eatenAt.atZone(clock.zone).toLocalDate(),
                    dishId = meal.dishId,
                    origin = meal.origin,
                    balance = balances.getValue(meal.dishId),
                )
            }
        }
    }

    /** Returns what the dish [dishId] brings, from its lines; nothing for a dish without lines or gone. */
    private suspend fun balanceOf(dishId: String): MealBalance {
        val recipe = dishes.getRecipe(dishId)
        val lines = recipe?.ingredients.orEmpty()
        val known = ingredients.getAll(lines.mapNotNull { it.ingredientId }).associateBy { it.id }
        return judges.balance.balanceOf(lines = lines, ingredients = known)
    }

    override val state: Flow<WeekState>
        get() = judgedMeals(STATE_DAYS).map { judges.week.stateOf(meals = it, today = LocalDate.now(clock)) }

    override val rhythm: Flow<List<RhythmStat>>
        get() {
            val today = LocalDate.now(clock)
            val answered = answers.answersBetween(from = today.minusDays(RHYTHM_WEEKS * DAYS_PER_WEEK), to = today)
            return combine(judgedMeals(RHYTHM_WEEKS * DAYS_PER_WEEK + 1), answered) { judged, said ->
                judges.rhythm.statsOf(meals = judged, answers = said, today = today, weeks = RHYTHM_WEEKS)
            }
        }

    private companion object {
        const val DAYS_PER_WEEK = 7L
    }
}
