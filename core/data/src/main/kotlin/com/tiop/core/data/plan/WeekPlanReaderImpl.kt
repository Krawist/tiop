package com.tiop.core.data.plan

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.PlanDao
import com.tiop.core.data.database.entity.PlanChoiceEntity
import com.tiop.core.data.meal.Suggester
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.plan.PlanChoice
import com.tiop.core.engine.plan.PlanInput
import com.tiop.core.engine.plan.PlannedDay
import com.tiop.core.engine.plan.WeekPlanner
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

private const val DAYS_PER_WEEK = 7L

/** Default implementation for [WeekPlanReader]. */
@Singleton
internal class WeekPlanReaderImpl @Inject constructor(
    private val suggester: Suggester,
    private val review: WeekReview,
    private val planner: WeekPlanner,
    private val dao: PlanDao,
) : WeekPlanReader {
    override fun plan(today: LocalDate): Flow<List<PlannedDay>> {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val days = (0 until DAYS_PER_WEEK).map { monday.plusDays(it) }
        return combine(
            suggester.input(today),
            review.rhythm,
            review.judgedMeals(DAYS_PER_WEEK),
            dao.observeFrom(userId = LOCAL_USER_ID, from = monday),
        ) { input, rhythm, meals, choices ->
            planner.plan(
                PlanInput(
                    suggestion = input,
                    // The days gone without a meal logged are not planned again: only today and the days to come.
                    days = days.filter { day -> !day.isBefore(today) || meals.any { it.date == day } },
                    rhythm = rhythm,
                    eaten = meals.filter { it.origin != MealOrigin.Snack && !it.date.isBefore(monday) }
                        .associate { it.date to it.dishId },
                    choices = choices.associate { it.date to PlanChoice(kind = it.kind, dishId = it.dishId) },
                ),
            )
        }
    }

    override suspend fun choose(date: LocalDate, choice: PlanChoice?) {
        choice?.let {
            dao.save(PlanChoiceEntity(userId = LOCAL_USER_ID, date = date, kind = it.kind, dishId = it.dishId))
        } ?: dao.delete(userId = LOCAL_USER_ID, date = date)
    }
}
