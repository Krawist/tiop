package com.tiop.core.engine.meal

import com.tiop.core.engine.model.Dish
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

// A dish's standard portion is one of three meals a day; each meal less makes the user's portion a quarter bigger.
private const val STANDARD_MEALS_PER_DAY = 3
private const val PER_MISSING_MEAL = 0.25

// A sport day raises the portion by a quarter.
private const val SPORT_DAY_FACTOR = 1.25

/** Default implementation for [PortionRules]. */
@Singleton
class PortionRulesImpl @Inject constructor() : PortionRules {
    override fun mealPortion(mealsPerDay: Int, sportDay: Boolean): Double {
        val missingMeals = (STANDARD_MEALS_PER_DAY - mealsPerDay).coerceAtLeast(0)
        val portion = 1.0 + missingMeals * PER_MISSING_MEAL
        return if (sportDay) portion * SPORT_DAY_FACTOR else portion
    }

    override fun portionsToCook(mealPortion: Double, householdSize: Int, days: Int): Double =
        mealPortion * householdSize * days

    override fun leftoverAfterCooking(dish: Dish, cooked: Double, eaten: Double, date: LocalDate): Leftover? =
        (cooked - eaten).coerceAtMost(eaten * dish.keepsDays)
            .takeIf { it > 0.0 }
            ?.let { Leftover(dishId = dish.id, portions = it, goodUntil = date.plusDays(dish.keepsDays.toLong())) }

    override fun eat(leftover: Leftover, portions: Double): Leftover? =
        leftover.copy(portions = leftover.portions - portions).takeIf { it.portions > 0.0 }

    override fun stillGood(leftovers: Collection<Leftover>, today: LocalDate): List<Leftover> =
        leftovers.filterNot { it.goodUntil.isBefore(today) }
}
