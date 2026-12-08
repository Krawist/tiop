package com.tiop.core.engine.shopping

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.Recipe
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil

// The fresh food of the market; the rest is packaged, on the shelves of a supermarket.
private val MarketCategories = setOf(
    IngredientCategory.LeafyGreen,
    IngredientCategory.Vegetable,
    IngredientCategory.Fruit,
    IngredientCategory.Starch,
    IngredientCategory.Legume,
    IngredientCategory.Meat,
    IngredientCategory.Fish,
    IngredientCategory.Egg,
)

/** Default implementation for [ShoppingRules]. */
@Singleton
class ShoppingRulesImpl @Inject constructor() : ShoppingRules {
    override fun needsOf(
        recipes: Collection<Pair<Recipe, Double>>,
        ingredients: Map<String, Ingredient>,
        inFridge: Set<String>,
    ): List<ShoppingNeed> = recipes
        .flatMap { (recipe, portions) ->
            recipe.ingredients.mapNotNull { line ->
                val grams = line.gramsPerPortion
                line.ingredientId?.takeIf { grams != null && grams > 0 && it !in inFridge }
                    ?.let { it to (grams ?: 0.0) * portions }
            }
        }
        .groupBy({ it.first }, { it.second })
        .mapNotNull { (id, amounts) ->
            ingredients[id]?.let { food ->
                val grams = amounts.sum()
                ShoppingNeed(
                    ingredientId = id,
                    name = food.name,
                    grams = grams,
                    // A food counted by the piece is bought whole: 250 g of 120 g tomatoes are 3 tomatoes.
                    pieces = food.pieceGrams?.takeIf { it > 0 }?.let { ceil(grams / it).toInt() },
                    shop = shopOf(food.category),
                )
            }
        }
        .sortedWith(compareBy<ShoppingNeed> { it.shop }.thenBy { it.name })

    override fun shopOf(category: IngredientCategory): Shop =
        if (category in MarketCategories) Shop.Market else Shop.Supermarket
}
