package com.tiop.tools.catalogue

import kotlinx.serialization.Serializable

/**
 * A recipe left out of the catalogue because no photo of it was found, as `no-photo-recipes.json` lists it.
 *
 * @property id The dish ID.
 * @property name The name of the dish.
 * @property source The source of the recipe, such as « wikibooks ».
 */
@Serializable
internal data class NoPhotoRecipe(val id: String, val name: String, val source: String)
