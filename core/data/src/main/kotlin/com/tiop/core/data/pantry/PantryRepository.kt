package com.tiop.core.data.pantry

import com.tiop.core.engine.pantry.PantryItem
import kotlinx.coroutines.flow.Flow

/** The foods of « Ton frigo », each there or not. */
interface PantryRepository {
    /** The foods, by label, again after each change. */
    val items: Flow<List<PantryItem>>

    /** Saves the [items], replacing those of the same ingredients. */
    suspend fun save(items: Collection<PantryItem>)

    /** Marks the foods of [ingredientIds] there or not, as [present] says; a food not in the pantry is left out. */
    suspend fun setPresent(ingredientIds: Collection<String>, present: Boolean)

    /** Marks gone every food the dish [dishId] uses, once it is cooked: Tiop never guesses what is left of it. */
    suspend fun useUp(dishId: String)
}
