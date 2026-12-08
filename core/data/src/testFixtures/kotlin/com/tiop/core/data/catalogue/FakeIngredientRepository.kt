package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientAlias

/** An [IngredientRepository] in memory, for the tests of other modules. */
class FakeIngredientRepository : IngredientRepository {
    /** The saved ingredients, by identifier. */
    val ingredients = mutableMapOf<String, Ingredient>()

    /** The saved other names. */
    val aliases = mutableListOf<IngredientAlias>()

    override suspend fun save(ingredients: Collection<Ingredient>) {
        ingredients.forEach { this.ingredients[it.id] = it }
    }

    override suspend fun saveAliases(aliases: Collection<IngredientAlias>) {
        this.aliases += aliases
    }

    override suspend fun get(id: String): Ingredient? = ingredients[id]

    override suspend fun getAll(ids: Collection<String>): Collection<Ingredient> = ids.mapNotNull { ingredients[it] }

    override suspend fun search(text: String, limit: Int): List<Ingredient> {
        val aliased = aliases.filter { it.name.contains(text, ignoreCase = true) }.map { it.ingredientId }.toSet()
        return ingredients.values
            .filter { it.name.contains(text, ignoreCase = true) || it.id in aliased }
            .sortedBy { it.name }
            .take(limit)
    }

    override suspend fun findByAlias(name: String): Collection<Ingredient> =
        aliases.filter { it.name.equals(name.trim(), ignoreCase = true) }.mapNotNull { ingredients[it.ingredientId] }
}
