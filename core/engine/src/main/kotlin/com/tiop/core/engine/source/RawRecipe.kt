package com.tiop.core.engine.source

import kotlinx.serialization.Serializable

/**
 * A recipe as a source gives it, before normalization turns it into a [com.tiop.core.engine.model.Recipe].
 *
 * @property source Identifier of the source, such as « themealdb ».
 * @property externalId Its identifier in the source.
 * @property url Its page.
 * @property name Its name.
 * @property servings How many portions it makes; `null` when the source does not say.
 * @property totalMinutes How long it takes, in minutes; `null` when the source does not say.
 * @property ingredients Its ingredient lines, in order.
 * @property steps Its steps, in order.
 * @property area Cuisine of the dish, such as « Cameroonian »; `null` when unknown.
 * @property category Kind of dish, such as « Dessert »; `null` when unknown.
 * @property tags Free labels from the source.
 * @property photoUrl Photo of the dish; `null` for none.
 * @property videoUrl Video of the recipe; `null` for none.
 * @property licence Its licence, such as « CC BY-SA 4.0 »; `null` when none applies.
 * @property attribution The line that credits its authors.
 * @property revision Version of the page it was read from; `null` when the source has none.
 * @property language The language it is written in, as an ISO 639-1 code such as « en »; `null` when unknown.
 */
@Serializable
data class RawRecipe(
    val source: String,
    val externalId: String,
    val url: String,
    val name: String,
    val servings: Int?,
    val totalMinutes: Int?,
    val ingredients: List<RawIngredient>,
    val steps: List<String>,
    val area: String?,
    val category: String?,
    val tags: Set<String>,
    val photoUrl: String?,
    val videoUrl: String?,
    val licence: String?,
    val attribution: String,
    val revision: String?,
    val language: String? = null,
)
