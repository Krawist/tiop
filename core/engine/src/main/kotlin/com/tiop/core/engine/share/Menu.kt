package com.tiop.core.engine.share

import com.tiop.core.engine.normalize.ScaledLine

/**
 * What to tell the person who cooks a dish: what to buy, how much, and how.
 *
 * @property dishName The dish.
 * @property people How many people it is cooked for.
 * @property days How many days it covers.
 * @property lines The ingredient lines, scaled for the people and the days.
 * @property steps The steps, in order.
 * @property link The page or the video of the recipe; `null` when it has none.
 */
data class Menu(
    val dishName: String,
    val people: Int,
    val days: Int,
    val lines: List<ScaledLine>,
    val steps: List<String>,
    val link: String?,
)
