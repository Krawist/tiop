package com.tiop.core.data.meal

import com.tiop.core.engine.meal.PortionSize

/**
 * What the user says of a meal in « Enregistrer un repas ».
 *
 * @property dishId The dish eaten.
 * @property size How big the portion was.
 * @property bought Whether it was bought rather than made at home.
 * @property priceFcfa What it cost, in CFA francs; `null` when not bought or not given.
 * @property placeId The place it was bought at; `null` when not bought or not given.
 * @property cookedPortions The usual portions cooked just now, from the cooking mode; `null` when the meal was not
 *   cooked in Tiop, such as a leftover or a dish logged afterwards.
 * @property expenseId The expense of Cauri this meal answers « C'était quoi ? » for; `null` for none.
 * @property photoUri Where the photo of the plate is kept; `null` when the user took none.
 */
data class MealEntry(
    val dishId: String,
    val size: PortionSize,
    val bought: Boolean,
    val priceFcfa: Int?,
    val placeId: String?,
    val cookedPortions: Int?,
    val expenseId: String?,
    val photoUri: String?,
)
