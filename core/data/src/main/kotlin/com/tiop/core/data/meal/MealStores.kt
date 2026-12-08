package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.DishRepository
import javax.inject.Inject

/**
 * The stores a logged meal changes, together.
 *
 * @property meals The meals.
 * @property leftovers What is left of the dishes cooked.
 * @property dishes The dishes of the catalogue.
 */
internal class MealStores @Inject constructor(
    val meals: MealRepository,
    val leftovers: LeftoverRepository,
    val dishes: DishRepository,
)
