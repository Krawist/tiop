package com.tiop.tools.catalogue

import com.tiop.core.engine.merge.RecipeMergerImpl
import com.tiop.core.engine.normalize.RecipeNormalizerImpl
import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.source.RecipeSource
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CatalogueBuilderImplTest {
    private val builder = CatalogueBuilderImpl(
        normalizer = RecipeNormalizerImpl(),
        merger = RecipeMergerImpl(),
        log = {},
    )

    @Nested
    inner class Build {
        @Test
        fun `should keep once a recipe a source lists twice`() = runTest {
            // given
            val recipe = rawRecipe(lines = emptyList())
            val source = mockk<RecipeSource> {
                every { id } returns "my-source"
                every { crawl() } returns flowOf(recipe, recipe)
            }

            // when
            val result = builder.build(
                version = 3,
                sources = listOf(source),
                inputs = BuildInputs(
                    aliases = emptyList(),
                    ingredients = emptyList(),
                    picks = emptyMap(),
                    refused = emptyList(),
                    dropped = emptySet(),
                    areas = setOf("Cameroonian"),
                ),
                skippedPages = { emptyList() },
            )

            // then
            result.catalogue.version shouldBe 3
            result.catalogue.recipes.map { it.dish.id } shouldContainExactly listOf("my-source-my-external-id")
            result.report.cameroonian.toList() shouldContainExactly listOf("my-source-my-external-id" to "my-name")
        }

        @Test
        fun `should report the lines it could not match and the skipped pages`() = runTest {
            // given
            val source = mockk<RecipeSource> {
                every { id } returns "my-source"
                every { crawl() } returns flowOf(rawRecipe(lines = listOf("1 dragon fruit")))
            }

            // when
            val result = builder.build(
                version = 1,
                sources = listOf(source),
                inputs = BuildInputs(
                    aliases = emptyList(),
                    ingredients = emptyList(),
                    picks = emptyMap(),
                    refused = emptyList(),
                    dropped = emptySet(),
                    areas = setOf("Cameroonian"),
                ),
                skippedPages = { listOf("my-page") },
            )

            // then
            result.report.unmatched.map { it.name } shouldContainExactly listOf("dragon fruit")
            result.report.completeIds.size shouldBe 0
            result.report.skippedPages shouldContainExactly listOf("my-page")
        }

        @Test
        fun `should leave out the recipes of an area not kept`() = runTest {
            // given
            val source = mockk<RecipeSource> {
                every { id } returns "my-source"
                every { crawl() } returns flowOf(
                    rawRecipe(lines = emptyList(), externalId = "my-external-id-1"),
                    rawRecipe(lines = emptyList(), externalId = "my-external-id-2", area = "British"),
                    rawRecipe(lines = emptyList(), externalId = "my-external-id-3", area = null),
                )
            }

            // when
            val result = builder.build(
                version = 1,
                sources = listOf(source),
                inputs = BuildInputs(
                    aliases = emptyList(),
                    ingredients = emptyList(),
                    picks = emptyMap(),
                    refused = emptyList(),
                    dropped = emptySet(),
                    areas = setOf("Cameroonian"),
                ),
                skippedPages = { emptyList() },
            )

            // then
            result.catalogue.recipes.map { it.dish.id } shouldContainExactly listOf("my-source-my-external-id-1")
            result.report.leftOut shouldBe 2
        }

        @Test
        fun `should leave out the recipes to drop`() = runTest {
            // given
            val source = mockk<RecipeSource> {
                every { id } returns "my-source"
                every { crawl() } returns flowOf(
                    rawRecipe(lines = emptyList(), externalId = "my-external-id-1"),
                    rawRecipe(lines = emptyList(), externalId = "my-external-id-2"),
                )
            }

            // when
            val result = builder.build(
                version = 1,
                sources = listOf(source),
                inputs = BuildInputs(
                    aliases = emptyList(),
                    ingredients = emptyList(),
                    picks = emptyMap(),
                    refused = emptyList(),
                    dropped = setOf("my-source-my-external-id-2"),
                    areas = setOf("Cameroonian"),
                ),
                skippedPages = { emptyList() },
            )

            // then
            result.catalogue.recipes.map { it.dish.id } shouldContainExactly listOf("my-source-my-external-id-1")
            result.report.leftOut shouldBe 1
        }

        /** Returns a recipe of the [area], Cameroonian by default, with one ingredient per line of [lines]. */
        private fun rawRecipe(
            lines: List<String>,
            externalId: String = "my-external-id",
            area: String? = "Cameroonian",
        ) = RawRecipe(
            source = "my-source",
            externalId = externalId,
            url = "my-url",
            name = "my-name",
            servings = 2,
            totalMinutes = null,
            ingredients = lines.map { RawIngredient(text = it, name = null, measure = null) },
            steps = emptyList(),
            area = area,
            category = null,
            tags = emptySet(),
            photoUrl = null,
            videoUrl = null,
            licence = null,
            attribution = "my-attribution",
            revision = null,
        )
    }
}
