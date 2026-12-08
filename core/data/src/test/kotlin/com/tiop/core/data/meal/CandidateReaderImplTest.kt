package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.week.BalanceRulesImpl
import com.tiop.core.engine.week.MealBalance
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CandidateReaderImplTest {
    private val dishes = FakeDishRepository()
    private val ingredients = FakeIngredientRepository()

    @Nested
    inner class Candidates {
        @Test
        fun `should tell what each dish brings and whether its nutrition is known`() = runTest {
            // given
            ingredients.save(
                listOf(
                    Ingredient(
                        id = "my-ingredient-id",
                        name = "my-name",
                        category = IngredientCategory.Fish,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = null,
                    ),
                ),
            )
            dishes.saveRecipe(
                recipe(id = "my-dish-id-1").copy(
                    ingredients = listOf(
                        DishIngredient(
                            ingredientId = "my-ingredient-id",
                            gramsPerPortion = 150.0,
                            preparation = null,
                            text = "my-text-1",
                        ),
                        DishIngredient(
                            ingredientId = null,
                            gramsPerPortion = 0.0,
                            preparation = null,
                            text = "my-text-2",
                        ),
                    ),
                ),
            )
            dishes.saveRecipe(
                recipe(id = "my-dish-id-2").copy(
                    ingredients = listOf(
                        DishIngredient(
                            ingredientId = null,
                            gramsPerPortion = null,
                            preparation = null,
                            text = "my-text-3",
                        ),
                    ),
                ),
            )
            val reader = CandidateReaderImpl(dishes = dishes, ingredients = ingredients, balance = BalanceRulesImpl())

            // when
            val candidates = reader.candidates.first().associateBy { it.summary.dish.id }

            // then
            val fish = candidates.getValue("my-dish-id-1")
            fish.balance shouldBeEqualToComparingFields MealBalance(green = false, protein = true)
            fish.nutritionKnown.shouldBeTrue()
            candidates.getValue("my-dish-id-2").nutritionKnown.shouldBeFalse()
        }
    }
}
