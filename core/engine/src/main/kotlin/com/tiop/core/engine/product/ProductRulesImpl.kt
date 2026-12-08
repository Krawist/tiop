package com.tiop.core.engine.product

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import javax.inject.Inject
import javax.inject.Singleton

// The categories of Open Food Facts whose sugars are added: biscuits, cakes, sweet drinks, desserts and sweets.
private val SweetCategories = listOf(
    "biscuits", "cakes", "pastries", "sweetened-beverages", "sodas", "desserts", "confectioneries", "candies",
    "chocolates", "sweet-spreads", "ice-creams", "sweet-snacks", "jams",
)
private val DairyCategories = listOf("dairies", "yogurts", "milks", "cheeses")
private val DrinkCategories = listOf("beverages", "waters")
private val StarchCategories = listOf("breads", "cereals-and-potatoes", "pastas", "rices", "breakfast-cereals")
private val MeatCategories = listOf("meats", "sausages")
private val FishCategories = listOf("fishes", "seafood", "canned-fishes")

/** Default implementation for [ProductRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class ProductRulesImpl @Inject constructor() : ProductRules {
    override fun ingredientOf(product: PackagedProduct): Ingredient {
        val sweet = product.inAny(SweetCategories)
        return Ingredient(
            id = idOf(product.barcode),
            name = product.name,
            category = categoryOf(product = product, sweet = sweet),
            nutrients = product.per100g,
            // A label that tells the added sugars is believed; otherwise the sugars of a sweet product are added.
            sugars = product.addedSugars ?: product.sugars,
            addedSugar = product.addedSugars?.let { it > 0.0 } ?: sweet,
            densityGramsPerMl = null,
            pieceGrams = product.servingGrams,
            source = IngredientSource.OpenFoodFacts,
            sourceCode = product.barcode,
        )
    }

    /** Returns the kind of food the [product] is, a [sweet] one first. */
    private fun categoryOf(product: PackagedProduct, sweet: Boolean): IngredientCategory = when {
        sweet -> IngredientCategory.Sweet
        product.inAny(DairyCategories) -> IngredientCategory.Dairy
        product.inAny(DrinkCategories) -> IngredientCategory.Drink
        product.inAny(FishCategories) -> IngredientCategory.Fish
        product.inAny(MeatCategories) -> IngredientCategory.Meat
        product.inAny(StarchCategories) -> IngredientCategory.Starch
        else -> IngredientCategory.Other
    }

    /** Returns whether one of the categories of this product ends with one of [names], whatever its language. */
    private fun PackagedProduct.inAny(names: List<String>): Boolean =
        categories.any { tag -> names.any { tag.substringAfter(':') == it } }

    companion object {
        /** Returns the identifier of the ingredient of the product of [barcode]. */
        fun idOf(barcode: String): String = "off-$barcode"
    }
}
