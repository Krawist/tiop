package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutritionFacts
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class DishNutritionImplTest {
    private val nutrition = DishNutritionImpl()

    @Nested
    inner class FactsOf {
        @ParameterizedTest
        @CsvSource("0.5, 160.0", "1, 320.0", "2, 640.0")
        fun `should scale the amounts with the portions`(portions: Double, energy: Double) {
            // given
            val rice = Ingredient(
                id = "my-id",
                name = "Riz",
                category = IngredientCategory.Starch,
                nutrients = mapOf(Nutrient.Energy to 128.0),
                sugars = null,
                addedSugar = false,
                densityGramsPerMl = null,
                pieceGrams = null,
                source = IngredientSource.Fao,
                sourceCode = "my-source-code",
            )

            // when
            val facts = nutrition.factsOf(
                lines = listOf(
                    DishIngredient(
                        ingredientId = "my-id",
                        gramsPerPortion = 250.0,
                        preparation = null,
                        text = "my-text",
                    ),
                ),
                ingredients = mapOf("my-id" to rice),
                portions = portions,
            )

            // then
            facts.shouldNotBeNull().amounts[Nutrient.Energy].shouldNotBeNull() shouldBe (energy plusOrMinus 0.001)
        }

        @Test
        fun `should add up the lines of the dish`() {
            // given
            val ingredients = mapOf(
                "my-id-1" to Ingredient(
                    id = "my-id-1",
                    name = "Poisson",
                    category = IngredientCategory.Fish,
                    nutrients = mapOf(Nutrient.Protein to 20.0),
                    sugars = null,
                    addedSugar = false,
                    densityGramsPerMl = null,
                    pieceGrams = null,
                    source = IngredientSource.Fao,
                    sourceCode = "my-source-code-1",
                ),
                "my-id-2" to Ingredient(
                    id = "my-id-2",
                    name = "Haricots",
                    category = IngredientCategory.Legume,
                    nutrients = mapOf(Nutrient.Protein to 8.0),
                    sugars = null,
                    addedSugar = false,
                    densityGramsPerMl = null,
                    pieceGrams = null,
                    source = IngredientSource.Fao,
                    sourceCode = "my-source-code-2",
                ),
            )

            // when
            val facts = nutrition.factsOf(
                lines = listOf(
                    DishIngredient(
                        ingredientId = "my-id-1",
                        gramsPerPortion = 150.0,
                        preparation = null,
                        text = "my-text-1",
                    ),
                    DishIngredient(
                        ingredientId = "my-id-2",
                        gramsPerPortion = 100.0,
                        preparation = null,
                        text = "my-text-2",
                    ),
                ),
                ingredients = ingredients,
                portions = 1.0,
            )

            // then
            facts.shouldNotBeNull().amounts[Nutrient.Protein].shouldNotBeNull() shouldBe (38.0 plusOrMinus 0.001)
        }

        @Test
        fun `should leave unknown a nutrient an ingredient lacks, and keep the others`() {
            // given
            val fish = Ingredient(
                id = "my-id",
                name = "Poisson",
                category = IngredientCategory.Fish,
                nutrients = mapOf(Nutrient.Protein to 20.0),
                sugars = null,
                addedSugar = false,
                densityGramsPerMl = null,
                pieceGrams = null,
                source = IngredientSource.Fao,
                sourceCode = "my-source-code",
            )

            // when
            val facts = nutrition.factsOf(
                lines = listOf(
                    DishIngredient(
                        ingredientId = "my-id",
                        gramsPerPortion = 100.0,
                        preparation = null,
                        text = "my-text",
                    ),
                ),
                ingredients = mapOf("my-id" to fish),
                portions = 1.0,
            ).shouldNotBeNull()

            // then
            facts.amounts[Nutrient.Protein] shouldBe 20.0
            facts.amounts[Nutrient.VitaminC].shouldBeNull()
        }

        @Test
        fun `should leave every nutrient unknown when a line is not matched`() {
            // when
            val facts = nutrition.factsOf(
                lines = listOf(
                    DishIngredient(ingredientId = null, gramsPerPortion = null, preparation = null, text = "my-text"),
                ),
                ingredients = emptyMap(),
                portions = 1.0,
            ).shouldNotBeNull()

            // then
            facts.amounts[Nutrient.Energy].shouldBeNull()
        }

        @Test
        fun `should count nothing for a line of 0 g, even not matched`() {
            // when
            val facts = nutrition.factsOf(
                lines = listOf(
                    DishIngredient(ingredientId = null, gramsPerPortion = 0.0, preparation = null, text = "my-text"),
                ),
                ingredients = emptyMap(),
                portions = 1.0,
            ).shouldNotBeNull()

            // then
            facts.amounts[Nutrient.Energy] shouldBe 0.0
        }

        @Test
        fun `should count the sugars of an added sugar as added sugars`() {
            // given
            val sugar = Ingredient(
                id = "my-id",
                name = "Sucre",
                category = IngredientCategory.Sweet,
                nutrients = mapOf(Nutrient.Carbohydrates to 99.8),
                sugars = 99.8,
                addedSugar = true,
                densityGramsPerMl = null,
                pieceGrams = null,
                source = IngredientSource.Fao,
                sourceCode = "my-source-code",
            )

            // when
            val facts = nutrition.factsOf(
                lines = listOf(
                    DishIngredient(
                        ingredientId = "my-id",
                        gramsPerPortion = 10.0,
                        preparation = null,
                        text = "my-text",
                    ),
                ),
                ingredients = mapOf("my-id" to sugar),
                portions = 1.0,
            )

            // then
            facts.shouldNotBeNull().amounts[Nutrient.AddedSugars].shouldNotBeNull() shouldBe (9.98 plusOrMinus 0.001)
        }

        @Test
        fun `should count no added sugars for an ingredient that is not one`() {
            // given
            val mango = Ingredient(
                id = "my-id",
                name = "Mangue",
                category = IngredientCategory.Fruit,
                nutrients = mapOf(Nutrient.Carbohydrates to 14.0),
                sugars = null,
                addedSugar = false,
                densityGramsPerMl = null,
                pieceGrams = null,
                source = IngredientSource.Fao,
                sourceCode = "my-source-code",
            )

            // when
            val facts = nutrition.factsOf(
                lines = listOf(
                    DishIngredient(
                        ingredientId = "my-id",
                        gramsPerPortion = 150.0,
                        preparation = null,
                        text = "my-text",
                    ),
                ),
                ingredients = mapOf("my-id" to mango),
                portions = 1.0,
            )

            // then
            facts.shouldNotBeNull().amounts[Nutrient.AddedSugars] shouldBe 0.0
        }

        @Test
        fun `should give no facts for a dish without ingredients`() {
            // when
            val facts = nutrition.factsOf(lines = emptyList(), ingredients = emptyMap(), portions = 1.0)

            // then
            facts.shouldBeNull()
        }
    }

    @Nested
    inner class Sum {
        @Test
        fun `should add up the meals of the day`() {
            // given
            val lunch = NutritionFacts(Nutrient.entries.associateWith { 10.0 })
            val dinner = NutritionFacts(Nutrient.entries.associateWith { 5.0 })

            // when
            val day = nutrition.sum(listOf(lunch, dinner))

            // then
            day.shouldNotBeNull().amounts[Nutrient.Fibre] shouldBe 15.0
        }

        @Test
        fun `should leave unknown a nutrient unknown in one meal`() {
            // given
            val lunch = NutritionFacts(Nutrient.entries.associateWith { 10.0 })
            val dinner = NutritionFacts(Nutrient.entries.associateWith { if (it == Nutrient.Iron) null else 5.0 })

            // when
            val day = nutrition.sum(listOf(lunch, dinner))

            // then
            day.shouldNotBeNull().amounts[Nutrient.Iron].shouldBeNull()
        }

        @Test
        fun `should give no facts for a day without meals`() {
            // when
            val day = nutrition.sum(emptyList())

            // then
            day.shouldBeNull()
        }
    }
}
