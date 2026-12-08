package com.tiop.core.engine.shopping

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Recipe
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ShoppingRulesImplTest {
    private val rules = ShoppingRulesImpl()

    @Nested
    inner class NeedsOf {
        @Test
        fun `should sum the grams of each food over the dishes, without the fridge, the market first`() {
            // given
            val ingredients = listOf(
                ingredient(
                    id = "my-tomato",
                    name = "Tomate",
                    category = IngredientCategory.Vegetable,
                    pieceGrams = 120.0,
                ),
                ingredient(id = "my-oil", name = "Huile", category = IngredientCategory.Fat, pieceGrams = null),
                ingredient(id = "my-rice", name = "Riz", category = IngredientCategory.Starch, pieceGrams = null),
            ).associateBy { it.id }
            val recipes = listOf(
                recipe("my-dish-1", line("my-tomato", 60.0), line("my-oil", 10.0), line("my-rice", 80.0)) to 2.0,
                recipe("my-dish-2", line("my-tomato", 30.0), line(null, 50.0), line("my-salt", 0.0)) to 4.0,
            )

            // when
            val needs = rules.needsOf(recipes = recipes, ingredients = ingredients, inFridge = setOf("my-rice"))

            // then
            needs shouldContainExactly listOf(
                ShoppingNeed(
                    ingredientId = "my-tomato",
                    name = "Tomate",
                    grams = 240.0,
                    pieces = 2,
                    shop = Shop.Market,
                ),
                ShoppingNeed(
                    ingredientId = "my-oil",
                    name = "Huile",
                    grams = 20.0,
                    pieces = null,
                    shop = Shop.Supermarket,
                ),
            )
        }
    }

    /** Returns a line of the food [ingredientId], [grams] per portion. */
    private fun line(ingredientId: String?, grams: Double) =
        DishIngredient(ingredientId = ingredientId, gramsPerPortion = grams, preparation = null, text = "my-text")

    /** Returns the recipe of the dish [id] with the [lines]. */
    private fun recipe(id: String, vararg lines: DishIngredient) = Recipe(
        dish = Dish(
            id = id,
            name = "my-name",
            servings = 4,
            prepMinutes = null,
            keepsDays = 1,
            tags = emptySet(),
            area = null,
            category = null,
            bought = false,
            photoUrl = null,
            videoUrl = null,
            userEdited = false,
            userRemoved = false,
        ),
        ingredients = lines.toList(),
        steps = emptyList(),
        origins = emptyList(),
    )

    /** Returns the food [id] of [category], weighing [pieceGrams] a piece. */
    private fun ingredient(id: String, name: String, category: IngredientCategory, pieceGrams: Double?) = Ingredient(
        id = id,
        name = name,
        category = category,
        nutrients = emptyMap(),
        sugars = null,
        addedSugar = false,
        densityGramsPerMl = null,
        pieceGrams = pieceGrams,
        source = IngredientSource.Fao,
        sourceCode = "my-code",
    )
}
