package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/**
 * Where a recipe comes from, shown as « Voir la source » with the attribution its licence requires.
 *
 * @property source The source, such as « themealdb » or « wikibooks ».
 * @property externalId Its identifier in the source.
 * @property url Its page.
 * @property licence Its licence, such as « CC BY-SA 4.0 »; `null` when none applies.
 * @property attribution The line that credits its authors, such as « Wikibooks Cookbook contributors ».
 * @property revision Version of the page it was read from; `null` when the source has none.
 */
@Serializable
data class RecipeOrigin(
    val source: String,
    val externalId: String,
    val url: String,
    val licence: String?,
    val attribution: String,
    val revision: String?,
)
