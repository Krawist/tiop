package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.DishTags
import com.tiop.core.engine.model.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [DishRepository] in memory, for the tests of other modules. */
class FakeDishRepository : DishRepository {
    /** The saved recipes, by dish identifier. */
    val recipes = MutableStateFlow<Map<String, Recipe>>(emptyMap())

    /** The dishes a meal or a leftover uses, which [retire] keeps. */
    val used = mutableSetOf<String>()

    override val dishes: Flow<List<Dish>> =
        recipes.map { saved -> saved.values.map { it.dish }.filterNot { it.userRemoved }.sortedBy { it.name } }

    private val allSummaries: Flow<List<DishSummary>> = recipes.map { saved ->
        saved.values.filterNot { it.dish.userRemoved }.sortedBy { it.dish.name }.map { recipe ->
            DishSummary(
                dish = recipe.dish,
                source = recipe.origins.firstOrNull()?.source,
                ingredients = recipe.ingredients,
            )
        }
    }

    override val summaries: Flow<List<DishSummary>> =
        allSummaries.map { all -> all.filterNot { DishTags.DISCOVERED in it.dish.tags } }

    override val discovered: Flow<List<DishSummary>> =
        allSummaries.map { all -> all.filter { DishTags.DISCOVERED in it.dish.tags } }

    override suspend fun getRecipe(id: String): Recipe? = recipes.value[id]

    override suspend fun saveRecipe(recipe: Recipe) {
        recipes.value += recipe.dish.id to recipe
    }

    override suspend fun keep(id: String) {
        getRecipe(id)?.takeIf { DishTags.DISCOVERED in it.dish.tags }?.let { recipe ->
            saveRecipe(recipe.copy(dish = recipe.dish.copy(tags = recipe.dish.tags - DishTags.DISCOVERED)))
        }
    }

    override suspend fun retire(ids: Collection<String>) {
        recipes.value -= ids.toSet() - used
    }

    override suspend fun remove(id: String) {
        recipes.value[id]?.let { recipes.value += id to it.copy(dish = it.dish.copy(userRemoved = true)) }
    }

    override suspend fun hasAllIngredients(id: String): Boolean =
        recipes.value[id]?.ingredients?.all { it.ingredientId != null } ?: true
}
