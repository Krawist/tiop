package com.tiop.core.data.shopping

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.cauri.CauriLink
import com.tiop.core.data.database.dao.ShoppingDao
import com.tiop.core.data.pantry.PantryFinder
import com.tiop.core.data.pantry.PantryRepository
import javax.inject.Inject

/**
 * The stores the shopping list reads and changes, together.
 *
 * @property dishes The recipes of the dishes to cook.
 * @property ingredients The foods, for their names, categories and pieces.
 * @property pantry The fridge, which a bought food goes into.
 * @property finder Reads the food in an item added by hand.
 * @property dao What the user did with the items.
 * @property cauri The link with Cauri, which the bought items are sent through.
 */
internal class ShoppingStores @Inject constructor(
    val dishes: DishRepository,
    val ingredients: IngredientRepository,
    val pantry: PantryRepository,
    val finder: PantryFinder,
    val dao: ShoppingDao,
    val cauri: CauriLink,
)
