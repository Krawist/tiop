package com.tiop.core.sources.share

import com.tiop.core.engine.model.Recipe
import kotlinx.serialization.Serializable

/**
 * What a Tiop file holds: what a user shares with a friend. Nothing personal: no meals, no profile, no expenses.
 *
 * @property version The format of the file, raised when it changes.
 * @property recipes The recipes shared, with their origins.
 * @property collections The collections shared, each with the dishes of [recipes] it holds.
 * @property places The places to eat shared.
 */
@Serializable
data class SharedBundle(
    val version: Int,
    val recipes: List<Recipe>,
    val collections: List<SharedCollection>,
    val places: List<SharedPlace>,
)
