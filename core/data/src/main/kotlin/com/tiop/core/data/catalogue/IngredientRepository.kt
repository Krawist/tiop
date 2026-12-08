package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientAlias

/** The ingredients and their other names, which dishes are made of. */
interface IngredientRepository {
    /** Adds the [ingredients] and updates those already saved; the dishes that use them stay linked. */
    suspend fun save(ingredients: Collection<Ingredient>)

    /** Adds the [aliases], other names of saved ingredients. */
    suspend fun saveAliases(aliases: Collection<IngredientAlias>)

    /** Returns the ingredient [id], or `null` when there is none. */
    suspend fun get(id: String): Ingredient?

    /** Returns the ingredients among [ids] that exist. */
    suspend fun getAll(ids: Collection<String>): Collection<Ingredient>

    /** Returns at most [limit] ingredients whose name or other name contains [text], by name. */
    suspend fun search(text: String, limit: Int): List<Ingredient>

    /** Returns the ingredients one of whose other names is exactly [name], whatever its case. */
    suspend fun findByAlias(name: String): Collection<Ingredient>
}
