package com.tiop.core.sources.catalogue

import com.tiop.core.engine.model.Recipe
import kotlinx.serialization.Serializable

/**
 * The base catalogue the app ships, built by the catalogue tool (`tools/catalogue`).
 *
 * @property version Raised each time the catalogue is built again, so the app imports it again.
 * @property recipes Every recipe, its lines in grams per portion.
 */
@Serializable
data class Catalogue(val version: Int, val recipes: List<Recipe>)
