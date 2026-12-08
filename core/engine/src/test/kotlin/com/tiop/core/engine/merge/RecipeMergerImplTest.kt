package com.tiop.core.engine.merge

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class RecipeMergerImplTest {
    private val merger = RecipeMergerImpl()

    @Nested
    inner class Merge {
        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            value = [
                "Ndolé => Easy ndole recipe",
                "Jollof rice => Jolof Rice",
                "Rice and beans => Beans and rice",
            ],
        )
        fun `should merge recipes of close names and the same main ingredients`(name1: String, name2: String) {
            // given
            val recipes = listOf(
                recipe(id = "my-id-1", name = name1, source = "my-source-1", ingredientIds = listOf("a", "b", "c")),
                recipe(id = "my-id-2", name = name2, source = "my-source-2", ingredientIds = listOf("a", "b", "d")),
            )

            // when
            val merged = merger.merge(recipes = recipes, refused = emptyList())

            // then
            merged.recipes.map { it.dish.id } shouldContainExactly listOf("my-id-1")
            merged.recipes.single().origins.map { it.source } shouldContainExactly listOf("my-source-1", "my-source-2")
            merged.merges.single() shouldBeEqualToComparingFields RecipeMerge(
                primaryId = "my-id-1",
                mergedIds = listOf("my-id-2"),
            )
        }

        @Test
        fun `should keep the most complete recipe as primary`() {
            // given
            val recipes = listOf(
                recipe(id = "my-id-1", name = "Ndolé", source = "my-source-1", ingredientIds = listOf("a", "b")),
                recipe(id = "my-id-2", name = "Ndolé", source = "my-source-2", ingredientIds = listOf("a", "b", "c")),
            )

            // when
            val merged = merger.merge(recipes = recipes, refused = emptyList())

            // then
            merged.recipes.map { it.dish.id } shouldContainExactly listOf("my-id-2")
            merged.recipes.single().origins.map { it.source } shouldContainExactly listOf("my-source-2", "my-source-1")
        }

        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            value = ["Ndolé => Eru", "Soup => Soya"],
        )
        fun `should not merge recipes whose names are not close`(name1: String, name2: String) {
            // given
            val recipes = listOf(
                recipe(id = "my-id-1", name = name1, source = "my-source-1", ingredientIds = listOf("a", "b")),
                recipe(id = "my-id-2", name = name2, source = "my-source-2", ingredientIds = listOf("a", "b")),
            )

            // when
            val merged = merger.merge(recipes = recipes, refused = emptyList())

            // then
            merged.recipes.map { it.dish.id } shouldContainExactly listOf("my-id-1", "my-id-2")
            merged.merges.shouldBeEmpty()
        }

        @Test
        fun `should not merge recipes that share few main ingredients`() {
            // given
            val recipes = listOf(
                recipe(id = "my-id-1", name = "Ndolé", source = "my-source-1", ingredientIds = listOf("a", "b", "c")),
                recipe(id = "my-id-2", name = "Ndolé", source = "my-source-2", ingredientIds = listOf("a", "d", "e")),
            )

            // when
            val merged = merger.merge(recipes = recipes, refused = emptyList())

            // then
            merged.merges.shouldBeEmpty()
        }

        @Test
        fun `should not merge a pair the report refused`() {
            // given
            val recipes = listOf(
                recipe(id = "my-id-1", name = "Ndolé", source = "my-source-1", ingredientIds = listOf("a", "b")),
                recipe(id = "my-id-2", name = "Ndolé", source = "my-source-2", ingredientIds = listOf("a", "b")),
            )

            // when
            val merged = merger.merge(recipes = recipes, refused = listOf(setOf("my-id-2", "my-id-1")))

            // then
            merged.merges.shouldBeEmpty()
        }

        @Test
        fun `should never merge a recipe of the user`() {
            // given
            val recipes = listOf(
                recipe(id = "my-id-1", name = "Ndolé", source = RecipeMerger.USER_SOURCE, ingredientIds = listOf("a")),
                recipe(id = "my-id-2", name = "Ndolé", source = "my-source", ingredientIds = listOf("a")),
            )

            // when
            val merged = merger.merge(recipes = recipes, refused = emptyList())

            // then
            merged.merges.shouldBeEmpty()
        }

        /** Returns a recipe of one [source] whose lines are 100 g of each of the [ingredientIds], without steps. */
        private fun recipe(id: String, name: String, source: String, ingredientIds: List<String>) = Recipe(
            dish = Dish(
                id = id,
                name = name,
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
            ingredients = ingredientIds.map {
                DishIngredient(ingredientId = it, gramsPerPortion = 100.0, preparation = null, text = it)
            },
            steps = emptyList(),
            origins = listOf(
                RecipeOrigin(
                    source = source,
                    externalId = id,
                    url = "my-url",
                    licence = null,
                    attribution = "my-attribution",
                    revision = null,
                ),
            ),
        )
    }
}
