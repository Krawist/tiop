package com.tiop.core.engine.meal

import com.tiop.core.engine.model.Dish
import java.time.LocalDate

/** How much to cook and eat, and what is left: the rules of the portions and the leftovers. */
interface PortionRules {
    /**
     * Returns the usual portion of the user for one meal, compared with a dish's standard portion: bigger when the user
     * eats fewer [mealsPerDay], and a quarter bigger on a [sportDay].
     */
    fun mealPortion(mealsPerDay: Int, sportDay: Boolean): Double

    /** Returns how many standard portions to cook to feed the [householdSize] for [days], one meal a day each. */
    fun portionsToCook(mealPortion: Double, householdSize: Int, days: Int): Double

    /**
     * Returns the [Leftover] of the [dish] cooked on [date]: the [cooked] portions not [eaten], at most what the
     * [eaten] portions would be for each day the dish keeps; `null` when nothing is left or it keeps no day.
     */
    fun leftoverAfterCooking(dish: Dish, cooked: Double, eaten: Double, date: LocalDate): Leftover?

    /** Returns the [leftover] once [portions] of it are eaten, or `null` when nothing is left. */
    fun eat(leftover: Leftover, portions: Double): Leftover?

    /** Returns the [leftovers] still good on [today]. */
    fun stillGood(leftovers: Collection<Leftover>, today: LocalDate): List<Leftover>
}
