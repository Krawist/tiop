package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [DishRepository] in memory, for the tests of other modules. */
class FakeDishRepository : DishRepository {
    /** The saved recipes, by dish identifier. */
    val recipes = MutableStateFlow<Map<String, Recipe>>(emptyMap())

    override val dishes: Flow<List<Dish>> =
        recipes.map { saved -> saved.values.map { it.dish }.filterNot { it.userRemoved }.sortedBy { it.name } }

    override val summaries: Flow<List<DishSummary>> = recipes.map { saved ->
        saved.values.filterNot { it.dish.userRemoved }.sortedBy { it.dish.name }.map { recipe ->
            DishSummary(
                dish = recipe.dish,
                source = recipe.origins.firstOrNull()?.source,
                ingredients = recipe.ingredients,
            )
        }
    }

    override suspend fun getRecipe(id: String): Recipe? = recipes.value[id]

    override suspend fun saveRecipe(recipe: Recipe) {
        recipes.value += recipe.dish.id to recipe
    }

    override suspend fun remove(id: String) {
        recipes.value[id]?.let { recipes.value += id to it.copy(dish = it.dish.copy(userRemoved = true)) }
    }

    override suspend fun hasAllIngredients(id: String): Boolean =
        recipes.value[id]?.ingredients?.all { it.ingredientId != null } ?: true
}
