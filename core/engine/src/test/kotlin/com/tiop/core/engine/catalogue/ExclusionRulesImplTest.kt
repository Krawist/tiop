package com.tiop.core.engine.catalogue

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import com.tiop.core.engine.model.Recipe
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class ExclusionRulesImplTest {
    private val rules = ExclusionRulesImpl()

    @Nested
    inner class BrokenBy {
        @ParameterizedTest
        @CsvSource("Raw, Raw, true", "Cooked, Raw, false", ", Raw, false", "Raw, , true", "Cooked, , true", ", , true")
        fun `should exclude a food in the preparation the exclusion names, or in every form`(
            line: Preparation?,
            excluded: Preparation?,
            broken: Boolean,
        ) {
            // given
            val recipe = Recipe(
                dish = Dish(
                    id = "my-dish-id",
                    name = "Salade",
                    servings = 1,
                    prepMinutes = 10,
                    keepsDays = 0,
                    tags = emptySet(),
                    area = null,
                    category = null,
                    bought = false,
                    photoUrl = null,
                    videoUrl = null,
                    userEdited = false,
                    userRemoved = false,
                ),
                ingredients = listOf(
                    DishIngredient(
                        ingredientId = "my-ingredient-id",
                        gramsPerPortion = 30.0,
                        preparation = line,
                        text = "my-text",
                    ),
                ),
                steps = emptyList(),
                origins = emptyList(),
            )
            val exclusion = Exclusion(
                ingredientId = "my-ingredient-id",
                ingredientName = "Oignon",
                preparation = excluded,
                group = "Oignon",
            )

            // when
            val brokenBy = rules.brokenBy(recipe = recipe, exclusions = listOf(exclusion))

            // then
            brokenBy shouldContainExactly if (broken) listOf(exclusion) else emptyList()
        }

        @Test
        fun `should keep a recipe without the excluded food`() {
            // given
            val recipe = Recipe(
                dish = Dish(
                    id = "my-dish-id",
                    name = "Omelette",
                    servings = 1,
                    prepMinutes = 10,
                    keepsDays = 0,
                    tags = emptySet(),
                    area = null,
                    category = null,
                    bought = false,
                    photoUrl = null,
                    videoUrl = null,
                    userEdited = false,
                    userRemoved = false,
                ),
                ingredients = listOf(
                    DishIngredient(
                        ingredientId = "my-ingredient-id-1",
                        gramsPerPortion = 100.0,
                        preparation = null,
                        text = "my-text",
                    ),
                ),
                steps = emptyList(),
                origins = emptyList(),
            )

            // when
            val brokenBy = rules.brokenBy(
                recipe = recipe,
                exclusions = listOf(
                    Exclusion(
                        ingredientId = "my-ingredient-id-2",
                        ingredientName = "Piment",
                        preparation = null,
                        group = "Piment",
                    ),
                ),
            )

            // then
            brokenBy.shouldBeEmpty()
        }
    }
}
