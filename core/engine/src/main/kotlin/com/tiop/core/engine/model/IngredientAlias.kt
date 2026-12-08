package com.tiop.core.engine.model

/**
 * Another name of an ingredient, used to find it from a recipe line or a search.
 *
 * @property name The other name, in lower case, such as « bitter leaf ».
 * @property language Language of the name, such as « fr », « en » or « local ».
 * @property ingredientId The ingredient it names.
 */
data class IngredientAlias(val name: String, val language: String, val ingredientId: String)
