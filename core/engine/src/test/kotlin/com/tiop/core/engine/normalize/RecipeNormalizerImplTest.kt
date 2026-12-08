package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class RecipeNormalizerImplTest {
    private val normalizer = RecipeNormalizerImpl()

    @Nested
    inner class Normalize {
        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            value = [
                "800 g onions => 200",
                "2 onions => 75",
                "1 cup onions => 60",
                "1 can onions => 100",
            ],
        )
        fun `should give the grams of one portion`(text: String, grams: Double) {
            // given
            val raw = rawRecipe(servings = 4, lines = listOf(text))

            // when
            val normalized = normalizer.normalize(
                raw = raw,
                aliases = listOf(
                    AliasEntry(
                        ingredientId = "my-ingredient-id",
                        names = listOf("onion"),
                        densityGramsPerMl = 1.0,
                        pieceGrams = 150.0,
                        canGrams = null,
                    ),
                ),
                ingredients = mapOf("my-ingredient-id" to ingredient(id = "my-ingredient-id")),
            )

            // then
            normalized.recipe.ingredients.single().gramsPerPortion shouldBe grams
            normalized.lines.single().method shouldBe MatchMethod.Alias
        }

        @Test
        fun `should assume 4 servings when the recipe gives none`() {
            // given
            val raw = rawRecipe(servings = null, lines = emptyList())

            // when
            val normalized = normalizer.normalize(raw = raw, aliases = emptyList(), ingredients = emptyMap())

            // then
            normalized.recipe.dish.servings shouldBe 4
            normalized.servingsAssumed.shouldBeTrue()
        }

        @Test
        fun `should keep the servings the recipe gives`() {
            // given
            val raw = rawRecipe(servings = 6, lines = emptyList())

            // when
            val normalized = normalizer.normalize(raw = raw, aliases = emptyList(), ingredients = emptyMap())

            // then
            normalized.recipe.dish.servings shouldBe 6
            normalized.servingsAssumed.shouldBeFalse()
        }

        @Test
        fun `should count no grams for an ignored ingredient such as water`() {
            // given
            val raw = rawRecipe(servings = 4, lines = listOf("2 cups water"))

            // when
            val normalized = normalizer.normalize(
                raw = raw,
                aliases = listOf(
                    AliasEntry(
                        ingredientId = null,
                        names = listOf("water"),
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        canGrams = null,
                    ),
                ),
                ingredients = emptyMap(),
            )

            // then
            normalized.recipe.ingredients.single().gramsPerPortion shouldBe 0.0
            normalized.lines.single().method shouldBe MatchMethod.Ignored
        }

        @Test
        fun `should keep the text of a line it cannot match`() {
            // given
            val raw = rawRecipe(servings = 4, lines = listOf("1 dragon fruit"))

            // when
            val normalized = normalizer.normalize(raw = raw, aliases = emptyList(), ingredients = emptyMap())

            // then
            val line = normalized.recipe.ingredients.single()
            line.ingredientId.shouldBeNull()
            line.gramsPerPortion.shouldBeNull()
            line.text shouldBe "1 dragon fruit"
            normalized.lines.single().method shouldBe MatchMethod.None
        }

        @Test
        fun `should match a line through the model's pick when no alias knows it`() {
            // given
            val raw = rawRecipe(servings = 2, lines = listOf("2 dragon fruits"))

            // when
            val normalized = normalizer.normalize(
                raw = raw,
                aliases = emptyList(),
                ingredients = mapOf(
                    "my-ingredient-id" to ingredient(id = "my-ingredient-id").copy(pieceGrams = 300.0),
                ),
                picks = mapOf("dragon fruits" to "my-ingredient-id"),
            )

            // then
            val line = normalized.lines.single()
            line.ingredientId shouldBe "my-ingredient-id"
            line.gramsPerPortion shouldBe 300.0
            line.method shouldBe MatchMethod.Model
        }

        @Test
        fun `should count a gram for a seasoning to taste`() {
            // given
            val raw = rawRecipe(servings = 1, lines = listOf("Salt to taste"))

            // when
            val normalized = normalizer.normalize(
                raw = raw,
                aliases = listOf(
                    AliasEntry(
                        ingredientId = "my-ingredient-id",
                        names = listOf("salt"),
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        canGrams = null,
                    ),
                ),
                ingredients = mapOf(
                    "my-ingredient-id" to ingredient(id = "my-ingredient-id").copy(
                        category = IngredientCategory.Condiment,
                    ),
                ),
            )

            // then
            normalized.recipe.ingredients.single().gramsPerPortion shouldBe 1.0
        }

        @Test
        fun `should leave out a line without a letter`() {
            // given
            val raw = rawRecipe(servings = 4, lines = listOf("–"))

            // when
            val normalized = normalizer.normalize(raw = raw, aliases = emptyList(), ingredients = emptyMap())

            // then
            normalized.recipe.ingredients.shouldBeEmpty()
        }

        @Test
        fun `should count two spoons of oil for frying`() {
            // given
            val raw = rawRecipe(servings = 2, lines = listOf("Oil, for frying"))

            // when
            val normalized = normalizer.normalize(
                raw = raw,
                aliases = listOf(
                    AliasEntry(
                        ingredientId = "my-ingredient-id",
                        names = listOf("oil"),
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        canGrams = null,
                    ),
                ),
                ingredients = mapOf("my-ingredient-id" to ingredient(id = "my-ingredient-id")),
            )

            // then
            normalized.recipe.ingredients.single().gramsPerPortion shouldBe 15.0
        }

        @Test
        fun `should give a timer to a step that names a duration`() {
            // given
            val raw = rawRecipe(servings = 4, lines = emptyList())
                .copy(steps = listOf("Simmer for 10 minutes.", "Serve."))

            // when
            val normalized = normalizer.normalize(raw = raw, aliases = emptyList(), ingredients = emptyMap())

            // then
            normalized.recipe.steps.map { it.durationSeconds } shouldContainExactly listOf(600, null)
        }

        /** Returns a recipe of [servings] with one ingredient per line of [lines]. */
        private fun rawRecipe(servings: Int?, lines: List<String>) = RawRecipe(
            source = "my-source",
            externalId = "my-external-id",
            url = "my-url",
            name = "my-name",
            servings = servings,
            totalMinutes = null,
            ingredients = lines.map { RawIngredient(text = it, name = null, measure = null) },
            steps = emptyList(),
            area = null,
            category = null,
            tags = emptySet(),
            photoUrl = null,
            videoUrl = null,
            licence = null,
            attribution = "my-attribution",
            revision = null,
        )

        /** Returns a vegetable known by its [id], without nutrients. */
        private fun ingredient(id: String) = Ingredient(
            id = id,
            name = "my-name",
            category = IngredientCategory.Vegetable,
            nutrients = emptyMap(),
            sugars = null,
            addedSugar = false,
            densityGramsPerMl = null,
            pieceGrams = null,
            source = IngredientSource.Fao,
            sourceCode = null,
        )
    }

    @Nested
    inner class UnmatchedNames {
        @Test
        fun `should list the names no alias knows`() {
            // given
            val raw = RawRecipe(
                source = "my-source",
                externalId = "my-external-id",
                url = "my-url",
                name = "my-name",
                servings = null,
                totalMinutes = null,
                ingredients = listOf(
                    RawIngredient(text = "2 onions", name = null, measure = null),
                    RawIngredient(text = "1 dragon fruit, sliced", name = null, measure = null),
                ),
                steps = emptyList(),
                area = null,
                category = null,
                tags = emptySet(),
                photoUrl = null,
                videoUrl = null,
                licence = null,
                attribution = "my-attribution",
                revision = null,
            )

            // when
            val names = normalizer.unmatchedNames(
                raw = raw,
                aliases = listOf(
                    AliasEntry(
                        ingredientId = "my-ingredient-id",
                        names = listOf("onion"),
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        canGrams = null,
                    ),
                ),
            )

            // then
            names shouldContainExactly setOf("dragon fruit")
        }
    }

    @Nested
    inner class DishId {
        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            value = [
                "themealdb => 52772 => themealdb-52772",
                "wikibooks-cookbook => Cookbook:Ndolé (Cameroon) => wikibooks-cookbook-cookbook-ndole-cameroon",
            ],
        )
        fun `should make an identifier of the source and the recipe`(source: String, externalId: String, id: String) {
            // when
            val dishId = dishId(source = source, externalId = externalId)

            // then
            dishId shouldBe id
        }
    }
}
