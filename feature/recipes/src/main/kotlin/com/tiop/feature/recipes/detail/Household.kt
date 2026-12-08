package com.tiop.feature.recipes.detail

/**
 * Who the recipe is cooked for.
 *
 * @property mealsPerDay How many meals a day the user eats, which sizes their portion.
 * @property people How many people the quantities are for.
 */
internal data class Household(val mealsPerDay: Int, val people: Int)
