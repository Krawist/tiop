package com.tiop.core.data.pantry

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeExclusionRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.meal.recipe
import com.tiop.core.engine.catalogue.ExclusionRulesImpl
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.pantry.PantryItem
import com.tiop.core.engine.pantry.PantryRulesImpl
import io.kotest.matchers.collections.shouldContainExactly
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class QuickDishReaderImplTest {
    private val dishes = FakeDishRepository()
    private val exclusions = FakeExclusionRepository()
    private val pantry = FakePantryRepository()
    private val reader = QuickDishReaderImpl(
        dishes = dishes,
        exclusions = exclusions,
        ingredients = FakeIngredientRepository(),
        pantry = pantry,
        rules = QuickDishRules(exclusions = ExclusionRulesImpl(), pantry = PantryRulesImpl()),
    )

    @Nested
    inner class Quick {
        @Test
        fun `should give the dishes made in time, the quickest first`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1").let { it.copy(dish = it.dish.copy(prepMinutes = 20)) })
            dishes.saveRecipe(recipe(id = "my-dish-id-2").let { it.copy(dish = it.dish.copy(prepMinutes = 45)) })
            dishes.saveRecipe(recipe(id = "my-dish-id-3").let { it.copy(dish = it.dish.copy(prepMinutes = 10)) })

            // when
            val found = reader.quick(maxMinutes = 20, count = 4).first()

            // then
            found.map { it.summary.dish.id } shouldContainExactly listOf("my-dish-id-3", "my-dish-id-1")
        }

        @Test
        fun `should give first the dish with the fewest ingredients missing from the fridge`() = runTest {
            // given
            dishes.saveRecipe(
                recipe(id = "my-dish-id-1").let {
                    it.copy(dish = it.dish.copy(prepMinutes = 10), ingredients = lines("rice", "tuna"))
                },
            )
            dishes.saveRecipe(
                recipe(id = "my-dish-id-2").let {
                    it.copy(dish = it.dish.copy(prepMinutes = 15), ingredients = lines("egg"))
                },
            )
            pantry.save(listOf(PantryItem(ingredientId = "egg", label = "my-label", present = true)))

            // when
            val found = reader.quick(maxMinutes = 20, count = 4).first()

            // then
            found.map { it.summary.dish.id to it.missing } shouldContainExactly
                listOf("my-dish-id-2" to 0, "my-dish-id-1" to 2)
        }

        @Test
        fun `should leave out a dish that holds a food the user never wants`() = runTest {
            // given
            dishes.saveRecipe(
                recipe(id = "my-dish-id").let {
                    it.copy(dish = it.dish.copy(prepMinutes = 10), ingredients = lines("pork"))
                },
            )
            exclusions.exclusions.value = listOf(
                Exclusion(
                    ingredientId = "pork",
                    ingredientName = "my-ingredient-name",
                    preparation = null,
                    group = "my-group",
                ),
            )

            // when
            val found = reader.quick(maxMinutes = 20, count = 4).first()

            // then
            found.map { it.summary.dish.id } shouldContainExactly emptyList()
        }
    }

    /** Returns one line of 100 g a portion per ingredient of [ingredientIds]. */
    private fun lines(vararg ingredientIds: String) = ingredientIds.map {
        DishIngredient(ingredientId = it, gramsPerPortion = 100.0, preparation = null, text = "my-text")
    }
}
