package com.tiop.core.engine.week

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import javax.inject.Inject
import javax.inject.Singleton

private val Greens = setOf(IngredientCategory.LeafyGreen, IngredientCategory.Vegetable)
private val Proteins = setOf(
    IngredientCategory.Meat,
    IngredientCategory.Fish,
    IngredientCategory.Egg,
    IngredientCategory.Legume,
    IngredientCategory.Dairy,
)

// A line counts from this weight a portion: a pinch of parsley is not a vegetable, a spoon of milk is not protein.
private const val MIN_GRAMS = 30.0

/** Default implementation for [BalanceRules]. */
@Singleton
class BalanceRulesImpl @Inject constructor() : BalanceRules {
    override fun balanceOf(lines: Collection<DishIngredient>, ingredients: Map<String, Ingredient>): MealBalance {
        val categories = lines
            // A line of unknown weight counts: the cook put it in the dish.
            .filter { (it.gramsPerPortion ?: MIN_GRAMS) >= MIN_GRAMS }
            .mapNotNull { line -> line.ingredientId?.let(ingredients::get)?.category }
            .toSet()
        return MealBalance(green = categories.any { it in Greens }, protein = categories.any { it in Proteins })
    }
}
