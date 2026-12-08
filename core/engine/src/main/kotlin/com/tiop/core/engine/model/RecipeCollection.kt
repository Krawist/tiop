package com.tiop.core.engine.model

/**
 * A collection of recipes the user named, such as « Desserts du dimanche ».
 *
 * @property id Its identifier.
 * @property name Its name.
 * @property dishIds The dishes it holds.
 */
data class RecipeCollection(val id: String, val name: String, val dishIds: Set<String>)
