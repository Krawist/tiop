package com.tiop.tools.catalogue

import kotlinx.serialization.Serializable

/**
 * A recipe written for Tiop, as `tiop-recipes.json` holds it.
 *
 * @property id Its identifier, such as « eru ».
 * @property name The name of the dish.
 * @property servings How many portions it makes.
 * @property minutes How long it takes, in minutes, waiting included but not soaking overnight.
 * @property category Kind of dish, with the words of TheMealDB, such as « Chicken ».
 * @property ingredients Its ingredient lines, in French, such as « 500 g d'eru ».
 * @property steps Its steps, in French, in order.
 */
@Serializable
internal data class TiopRecipe(
    val id: String,
    val name: String,
    val servings: Int,
    val minutes: Int,
    val category: String,
    val ingredients: List<String>,
    val steps: List<String>,
)
