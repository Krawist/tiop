package com.tiop.core.data.product

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.engine.product.PackagedProduct
import com.tiop.core.engine.product.ProductRules
import com.tiop.core.engine.product.ProductRulesImpl
import com.tiop.core.sources.openfoodfacts.ProductSource
import javax.inject.Inject
import javax.inject.Singleton

// One serving when the label tells none: 100 g, as the figures of the label. A « serving » above 500 g is the whole
// package, which Open Food Facts sometimes gives as the serving: 100 g then too.
private const val DEFAULT_SERVING_GRAMS = 100.0
private const val MAX_SERVING_GRAMS = 500.0
private const val SOURCE = "openfoodfacts"
private const val PRODUCT_URL = "https://world.openfoodfacts.org/product/"
private const val LICENCE = "ODbL"
private const val ATTRIBUTION = "Open Food Facts"

/** Default implementation for [PackagedFoods]. */
@Singleton
internal class PackagedFoodsImpl @Inject constructor(
    private val ingredients: IngredientRepository,
    private val dishes: DishRepository,
    private val source: ProductSource,
    private val rules: ProductRules,
) : PackagedFoods {
    override suspend fun dishOf(barcode: String): String? {
        // A product scanned before is not fetched again.
        val kept = ingredients.get(ProductRulesImpl.idOf(barcode))
        val ingredient = kept ?: source.product(barcode)?.let { product ->
            rules.ingredientOf(product).also { ingredients.save(listOf(it)) }
        }
        return ingredient?.let { dishFor(it) }
    }

    override suspend fun saveDescribed(product: PackagedProduct): String {
        val ingredient = rules.ingredientOf(product).copy(source = IngredientSource.Manual)
        ingredients.save(listOf(ingredient))
        return dishFor(ingredient)
    }

    /**
     * Returns the dish of the product [ingredient]: one serving of it, bought, which the recipes and the suggestions
     * leave out. It is made again at each scan, so that it follows the rules of the serving.
     */
    private suspend fun dishFor(ingredient: Ingredient): String {
        val id = "dish-${ingredient.id}"
        val barcode = ingredient.sourceCode.orEmpty()
        dishes.saveRecipe(
            Recipe(
                dish = Dish(
                    id = id,
                    name = ingredient.name,
                    servings = 1,
                    prepMinutes = null,
                    keepsDays = 0,
                    tags = emptySet(),
                    area = null,
                    category = null,
                    bought = true,
                    photoUrl = null,
                    videoUrl = null,
                    userEdited = false,
                    userRemoved = false,
                ),
                ingredients = listOf(
                    DishIngredient(
                        ingredientId = ingredient.id,
                        gramsPerPortion = ingredient.pieceGrams?.takeIf { it <= MAX_SERVING_GRAMS }
                            ?: DEFAULT_SERVING_GRAMS,
                        preparation = null,
                        text = ingredient.name,
                    ),
                ),
                steps = emptyList(),
                origins = listOfNotNull(
                    RecipeOrigin(
                        source = SOURCE,
                        externalId = barcode,
                        url = "$PRODUCT_URL$barcode",
                        licence = LICENCE,
                        attribution = ATTRIBUTION,
                        revision = null,
                    ).takeIf { ingredient.source == IngredientSource.OpenFoodFacts },
                ),
            ),
        )
        return id
    }
}
