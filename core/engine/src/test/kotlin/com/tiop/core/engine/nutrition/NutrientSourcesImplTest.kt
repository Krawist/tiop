package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class NutrientSourcesImplTest {
    private val sources = NutrientSourcesImpl()

    @Nested
    inner class TopSources {
        @Test
        fun `should rank the ingredients by what the portion of a dish usually holds`() {
            // given
            val ingredients = listOf(
                ingredient(name = "Thym, séché", nutrient = Nutrient.Iron to 120.0),
                ingredient(name = "Foie, cru", nutrient = Nutrient.Iron to 9.0),
            )
            val lines =
                listOf(line(ingredientId = "Thym, séché", grams = 1.0), line(ingredientId = "Foie, cru", grams = 100.0))

            // when
            val top = sources.topSources(nutrient = Nutrient.Iron, ingredients = ingredients, lines = lines, count = 5)

            // then
            top shouldContainExactly listOf(
                NutrientSource(name = "Foie, cru", amount = 9.0),
                NutrientSource(name = "Thym, séché", amount = 1.2),
            )
        }

        @Test
        fun `should take the middle of the grams the dishes give`() {
            // given
            val ingredients = listOf(ingredient(name = "Arachide", nutrient = Nutrient.Fat to 50.0))
            val lines = listOf(
                line(ingredientId = "Arachide", grams = 10.0),
                line(ingredientId = "Arachide", grams = 40.0),
                line(ingredientId = "Arachide", grams = 200.0),
            )

            // when
            val top = sources.topSources(nutrient = Nutrient.Fat, ingredients = ingredients, lines = lines, count = 5)

            // then
            top shouldContainExactly listOf(NutrientSource(name = "Arachide", amount = 20.0))
        }

        @Test
        fun `should keep one variant of a food, the richest`() {
            // given
            val ingredients = listOf(
                ingredient(name = "Haricot, niébé, cuit", nutrient = Nutrient.Iron to 2.0),
                ingredient(name = "Haricot, niébé, sec", nutrient = Nutrient.Iron to 6.0),
            )
            val lines = listOf(
                line(ingredientId = "Haricot, niébé, cuit", grams = 100.0),
                line(ingredientId = "Haricot, niébé, sec", grams = 100.0),
            )

            // when
            val top = sources.topSources(nutrient = Nutrient.Iron, ingredients = ingredients, lines = lines, count = 5)

            // then
            top shouldContainExactly listOf(NutrientSource(name = "Haricot, niébé", amount = 6.0))
        }

        @Test
        fun `should leave out the ingredients without the nutrient or without grams`() {
            // given
            val ingredients = listOf(
                ingredient(name = "Riz", nutrient = Nutrient.Energy to 360.0),
                ingredient(name = "Orange", nutrient = Nutrient.VitaminC to 50.0),
            )
            val lines = listOf(line(ingredientId = "Riz", grams = 80.0), line(ingredientId = "Orange", grams = null))

            // when
            val top = sources.topSources(
                nutrient = Nutrient.VitaminC,
                ingredients = ingredients,
                lines = lines,
                count = 5,
            )

            // then
            top.shouldBeEmpty()
        }

        @Test
        fun `should count the sugars of an added sugar as added sugars`() {
            // given
            val sugar = Ingredient(
                id = "my-id",
                name = "Sucre",
                category = IngredientCategory.Sweet,
                nutrients = emptyMap(),
                sugars = 100.0,
                addedSugar = true,
                densityGramsPerMl = null,
                pieceGrams = null,
                source = IngredientSource.Fao,
                sourceCode = null,
            )

            // when
            val top = sources.topSources(
                nutrient = Nutrient.AddedSugars,
                ingredients = listOf(sugar),
                lines = listOf(line(ingredientId = "my-id", grams = 20.0)),
                count = 5,
            )

            // then
            top shouldContainExactly listOf(NutrientSource(name = "Sucre", amount = 20.0))
        }

        @Test
        fun `should give at most the count asked`() {
            // given
            val ingredients = listOf(
                ingredient(name = "Foie", nutrient = Nutrient.Iron to 9.0),
                ingredient(name = "Boeuf", nutrient = Nutrient.Iron to 3.0),
            )
            val lines = listOf(line(ingredientId = "Foie", grams = 100.0), line(ingredientId = "Boeuf", grams = 100.0))

            // when
            val top = sources.topSources(nutrient = Nutrient.Iron, ingredients = ingredients, lines = lines, count = 1)

            // then
            top shouldContainExactly listOf(NutrientSource(name = "Foie", amount = 9.0))
        }
    }

    /** Returns an ingredient whose ID is its [name], with only the [nutrient] known, per 100 g. */
    private fun ingredient(name: String, nutrient: Pair<Nutrient, Double>) = Ingredient(
        id = name,
        name = name,
        category = IngredientCategory.Other,
        nutrients = mapOf(nutrient),
        sugars = null,
        addedSugar = false,
        densityGramsPerMl = null,
        pieceGrams = null,
        source = IngredientSource.Fao,
        sourceCode = null,
    )

    /** Returns a dish line of [grams] of the ingredient [ingredientId] per portion. */
    private fun line(ingredientId: String, grams: Double?) =
        DishIngredient(ingredientId = ingredientId, gramsPerPortion = grams, preparation = null, text = "my-text")
}
