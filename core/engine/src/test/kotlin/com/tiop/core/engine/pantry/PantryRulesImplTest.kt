package com.tiop.core.engine.pantry

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.IngredientCategory
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class PantryRulesImplTest {
    private val rules = PantryRulesImpl()

    @Nested
    inner class GroupOf {
        @ParameterizedTest
        @CsvSource("Fish,Protein", "Legume,Protein", "Starch,Starch", "LeafyGreen,Vegetable", "Condiment,Other")
        fun `should put each kind of food in its group`(category: IngredientCategory, group: PantryGroup) {
            // when
            val found = rules.groupOf(category)

            // then
            found shouldBe group
        }
    }

    @Nested
    inner class Cookable {
        @Test
        fun `should give the dishes whose main ingredients are there, the most complete first`() {
            // given
            val dishes = listOf(
                dish(id = "my-dish-id-1", "rice", "tuna", "tomato"),
                dish(id = "my-dish-id-2", "rice", "tuna"),
            )

            // when
            val found = rules.cookable(
                dishes = dishes,
                present = setOf("rice", "tuna"),
                categories = emptyMap(),
                count = 4,
            )

            // then
            found.map { it.dish.id } shouldContainExactly listOf("my-dish-id-2", "my-dish-id-1")
        }

        @Test
        fun `should not count the oil and the salt every kitchen has`() {
            // given
            val dishes = listOf(dish(id = "my-dish-id", "rice", "tuna", "oil", "salt"))

            // when
            val found = rules.cookable(
                dishes = dishes,
                present = setOf("rice", "tuna"),
                categories = mapOf("oil" to IngredientCategory.Fat, "salt" to IngredientCategory.Condiment),
                count = 4,
            )

            // then
            found.map { it.dish.id } shouldContainExactly listOf("my-dish-id")
        }

        @Test
        fun `should leave out a dish with one main ingredient there`() {
            // given
            val dishes = listOf(dish(id = "my-dish-id", "rice", "tuna", "tomato"))

            // when
            val found = rules.cookable(dishes = dishes, present = setOf("rice"), categories = emptyMap(), count = 4)

            // then
            found.shouldBeEmpty()
        }
    }

    @Nested
    inner class MissingCount {
        @Test
        fun `should count the main ingredients the fridge lacks`() {
            // given
            val dish = dish(id = "my-dish-id", "rice", "tuna", "tomato")

            // when
            val missing = rules.missingCount(dish = dish, present = setOf("rice"), categories = emptyMap())

            // then
            missing shouldBe 2
        }

        @Test
        fun `should not count the oil every kitchen has`() {
            // given
            val dish = dish(id = "my-dish-id", "rice", "oil")

            // when
            val missing = rules.missingCount(
                dish = dish,
                present = setOf("rice"),
                categories = mapOf("oil" to IngredientCategory.Fat),
            )

            // then
            missing shouldBe 0
        }
    }

    /** Returns the dish [id] of one line of 100 g per ingredient of [ingredientIds]. */
    private fun dish(id: String, vararg ingredientIds: String) = DishSummary(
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
        source = null,
        ingredients = ingredientIds.map {
            DishIngredient(ingredientId = it, gramsPerPortion = 100.0, preparation = null, text = "my-text")
        },
    )
}
