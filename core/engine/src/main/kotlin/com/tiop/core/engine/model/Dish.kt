package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/**
 * A dish of the catalogue: a recipe to cook or a dish to buy.
 *
 * @property id Stable identifier.
 * @property name Name shown to the user, such as « Ndolé ».
 * @property servings How many portions the recipe makes as written.
 * @property prepMinutes Total time to make it, in minutes; `null` when unknown or bought.
 * @property keepsDays How many days a leftover stays good; 0 when it must be eaten the same day.
 * @property tags Free labels, such as « Rapide » or « Sucré ».
 * @property area Cuisine of the dish, such as « Cameroonian »; `null` when unknown.
 * @property category Kind of dish, such as « Dessert »; `null` when unknown.
 * @property bought Whether it is bought rather than cooked.
 * @property photoUrl Photo of the dish; `null` for none.
 * @property videoUrl Video of the recipe; `null` for none.
 * @property userEdited Whether the user changed it: a catalogue update then never overwrites it.
 * @property userRemoved Whether the user removed it: it is hidden, and a catalogue update never brings it back.
 * @property photoCredit Who took the [photoUrl] and its licence, when it does not come from the recipe's source;
 *   `null` otherwise.
 * @property language The language its name, lines and steps are written in, as an ISO 639-1 code such as « fr »;
 *   `null` when unknown.
 */
@Serializable
data class Dish(
    val id: String,
    val name: String,
    val servings: Int,
    val prepMinutes: Int?,
    val keepsDays: Int,
    val tags: Set<String>,
    val area: String?,
    val category: String?,
    val bought: Boolean,
    val photoUrl: String?,
    val videoUrl: String?,
    val userEdited: Boolean,
    val userRemoved: Boolean,
    val photoCredit: PhotoCredit? = null,
    val language: String? = null,
)
