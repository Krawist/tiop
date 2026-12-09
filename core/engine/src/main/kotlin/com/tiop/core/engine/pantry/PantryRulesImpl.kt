package com.tiop.core.engine.pantry

import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.IngredientCategory
import javax.inject.Inject
import javax.inject.Singleton

// A dish is cookable when at least two of its main ingredients, and at least two thirds of them, are there.
private const val MIN_PRESENT = 2
private const val MIN_SHARE = 2.0 / 3

// What every kitchen has, so it never makes a dish more or less cookable.
private val Staples = setOf(
    IngredientCategory.Condiment,
    IngredientCategory.Fat,
    IngredientCategory.Sweet,
    IngredientCategory.Drink,
)

/** Default implementation for [PantryRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class PantryRulesImpl @Inject constructor() : PantryRules {
    override fun groupOf(category: IngredientCategory): PantryGroup = when (category) {
        IngredientCategory.Meat, IngredientCategory.Fish, IngredientCategory.Egg, IngredientCategory.Legume,
        IngredientCategory.Dairy,
        -> PantryGroup.Protein
        IngredientCategory.Starch -> PantryGroup.Starch
        IngredientCategory.LeafyGreen, IngredientCategory.Vegetable, IngredientCategory.Fruit -> PantryGroup.Vegetable
        IngredientCategory.Fat, IngredientCategory.Sweet, IngredientCategory.Condiment, IngredientCategory.Drink,
        IngredientCategory.Other,
        -> PantryGroup.Other
    }

    override fun cookable(
        dishes: Collection<DishSummary>,
        present: Set<String>,
        categories: Map<String, IngredientCategory>,
        count: Int,
    ): List<DishSummary> = dishes
        .mapNotNull { dish ->
            val main = mainIngredients(dish = dish, categories = categories)
            val have = main.count { it in present }
            dish.takeIf { have >= MIN_PRESENT && have >= main.size * MIN_SHARE }?.let {
                it to
                    have.toDouble() / main.size
            }
        }
        .sortedByDescending { it.second }
        .take(count)
        .map { it.first }

    override fun missingCount(
        dish: DishSummary,
        present: Set<String>,
        categories: Map<String, IngredientCategory>,
    ): Int = mainIngredients(dish = dish, categories = categories).count { it !in present }

    /**
     * Returns the ingredients of the [dish] that make it, without the staples of every kitchen and the water (a line
     * of 0 g); an unmatched line counts as missing.
     */
    private fun mainIngredients(dish: DishSummary, categories: Map<String, IngredientCategory>): List<String?> =
        dish.ingredients
            .filter { it.gramsPerPortion != 0.0 }
            .filterNot { line -> line.ingredientId?.let { categories[it] } in Staples }
            .map { it.ingredientId }
            .distinct()
}
