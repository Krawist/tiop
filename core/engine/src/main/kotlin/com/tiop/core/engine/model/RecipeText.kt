package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/**
 * The words of a recipe in one language: what the cook reads, the quantities and the timers staying those of the
 * recipe.
 *
 * @property language The language, as its ISO 639-1 code such as « fr » or « en ».
 * @property name The name of the dish.
 * @property lines The ingredient lines, one for each line of the recipe and in its order.
 * @property steps The steps, one for each step of the recipe and in its order.
 */
@Serializable
data class RecipeText(val language: String, val name: String, val lines: List<String>, val steps: List<String>)
