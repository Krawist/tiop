package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.Recipe
import kotlinx.coroutines.flow.Flow

/** The dishes of the user's catalogue, with what is needed to cook and credit them. */
interface DishRepository {
    /** The dishes the user did not remove, by name, again after each change. */
    val dishes: Flow<List<Dish>>

    /**
     * The [DishSummary] of each dish of the catalogue the user did not remove, by name, again after each change; the
     * recipes discovered and not kept yet are left out.
     */
    val summaries: Flow<List<DishSummary>>

    /** The [DishSummary] of each recipe discovered on the sources and not kept yet, again after each change. */
    val discovered: Flow<List<DishSummary>>

    /** Returns the recipe of the dish [id], or `null` when there is none. */
    suspend fun getRecipe(id: String): Recipe?

    /** Saves the [recipe], replacing the ingredients, steps and origins its dish had. */
    suspend fun saveRecipe(recipe: Recipe)

    /** Makes the recipe [id] discovered a dish of the catalogue, once the user keeps it or cooks it. */
    suspend fun keep(id: String)

    /**
     * Deletes the dishes [ids] with their lines, steps and origins, once a catalogue no longer holds them; a dish
     * that a meal or a leftover uses stays.
     */
    suspend fun retire(ids: Collection<String>)

    /** Hides the dish [id]: it leaves the catalogue, and a catalogue update never brings it back. */
    suspend fun remove(id: String)

    /**
     * Returns whether every ingredient line of the dish [id] is matched to an ingredient, which its nutrition needs to
     * be complete.
     */
    suspend fun hasAllIngredients(id: String): Boolean
}
