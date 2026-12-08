package com.tiop.core.engine.model

/**
 * A food the user never wants in a dish.
 *
 * @property ingredientId The excluded ingredient.
 * @property ingredientName Its name, shown in « Jamais dans mes plats ».
 * @property preparation The only preparation excluded, such as raw for « no raw onion »; `null` excludes it in every
 *   form, as « no chili » does.
 * @property group The food the user chose, such as « Piment », which gathers its variants (fresh, dried, ground).
 */
data class Exclusion(
    val ingredientId: String,
    val ingredientName: String,
    val preparation: Preparation?,
    val group: String,
)
