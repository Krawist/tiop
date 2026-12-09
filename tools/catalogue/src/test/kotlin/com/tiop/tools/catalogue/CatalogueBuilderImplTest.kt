package com.tiop.tools.catalogue

import com.tiop.core.engine.merge.RecipeMergerImpl
import com.tiop.core.engine.model.PhotoCredit
import com.tiop.core.engine.model.RecipeText
import com.tiop.core.engine.normalize.RecipeNormalizerImpl
import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.source.RecipeSource
import com.tiop.core.sources.commons.FoundPhoto
import com.tiop.core.sources.commons.PhotoFinder
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerifySequence
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CatalogueBuilderImplTest {
    private val photos = mockk<PhotoFinder>()

    private val builder = CatalogueBuilderImpl(
        normalizer = RecipeNormalizerImpl(),
        merger = RecipeMergerImpl(),
        photos = photos,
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
                    photoNames = emptyMap(),
                ),
                skippedPages = { emptyList() },
            )

            // then
            result.catalogue.version shouldBe 3
            result.catalogue.recipes.map { it.dish.id } shouldContainExactly listOf("my-source-my-external-id")
            result.report.cameroonian.toList() shouldContainExactly listOf("my-source-my-external-id" to "my-name")
        }

        @Test
        fun `should add the translation of a recipe`() = runTest {
            // given
            val source = mockk<RecipeSource> {
                every { id } returns "my-source"
                every { crawl() } returns flowOf(rawRecipe(lines = emptyList()))
            }
            val text = RecipeText(language = "fr", name = "my-name", lines = emptyList(), steps = emptyList())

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
                    photoNames = emptyMap(),
                    translations = mapOf("my-source-my-external-id" to text),
                ),
                skippedPages = { emptyList() },
            )

            // then
            result.catalogue.recipes.single().texts shouldContainExactly listOf(text)
            result.report.untranslated.shouldBeEmpty()
        }

        @Test
        fun `should report a recipe whose translation misses a step`() = runTest {
            // given
            val source = mockk<RecipeSource> {
                every { id } returns "my-source"
                every { crawl() } returns flowOf(rawRecipe(lines = emptyList()))
            }
            val text = RecipeText(language = "fr", name = "my-name", lines = emptyList(), steps = listOf("my-step"))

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
                    photoNames = emptyMap(),
                    translations = mapOf("my-source-my-external-id" to text),
                ),
                skippedPages = { emptyList() },
            )

            // then
            result.catalogue.recipes.single().texts.shouldBeEmpty()
            result.report.untranslated.map { it.id } shouldContainExactly listOf("my-source-my-external-id")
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
                    photoNames = emptyMap(),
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
                    photoNames = emptyMap(),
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
                    photoNames = emptyMap(),
                ),
                skippedPages = { emptyList() },
            )

            // then
            result.catalogue.recipes.map { it.dish.id } shouldContainExactly listOf("my-source-my-external-id-1")
            result.report.leftOut shouldBe 1
        }

        @Test
        fun `should give a recipe without photo the photo found with its credit`() = runTest {
            // given
            val source = mockk<RecipeSource> {
                every { id } returns "my-source"
                every { crawl() } returns flowOf(rawRecipe(lines = emptyList(), photoUrl = null))
            }
            val credit = PhotoCredit(author = "my-author", licence = "CC BY-SA 4.0", url = "my-url")
            coEvery { photos.find(any()) } returns FoundPhoto(url = "my-photo-url", credit = credit)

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
                    photoNames = mapOf("my-source-my-external-id" to listOf("my-photo-name")),
                ),
                skippedPages = { emptyList() },
            )

            // then
            val dish = result.catalogue.recipes.single().dish
            dish.photoUrl shouldBe "my-photo-url"
            dish.photoCredit.shouldNotBeNull() shouldBeEqualToComparingFields credit
            result.report.photosFound shouldBe 1
            coVerifySequence { photos.find(listOf("my-name", "my-photo-name")) }
        }

        @Test
        fun `should leave out a recipe whose photo is not found and report it`() = runTest {
            // given
            val source = mockk<RecipeSource> {
                every { id } returns "my-source"
                every { crawl() } returns flowOf(rawRecipe(lines = emptyList(), photoUrl = null))
            }
            coEvery { photos.find(any()) } returns null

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
                    photoNames = emptyMap(),
                ),
                skippedPages = { emptyList() },
            )

            // then
            result.catalogue.recipes.shouldBeEmpty()
            result.report.total shouldBe 0
            result.report.withoutPhoto shouldContainExactly listOf(
                NoPhotoRecipe(id = "my-source-my-external-id", name = "my-name", source = "my-source"),
            )
            coVerifySequence { photos.find(listOf("my-name")) }
        }

        /**
         * Returns a recipe of the [area], Cameroonian by default, with one ingredient per line of [lines] and the
         * [photoUrl].
         */
        private fun rawRecipe(
            lines: List<String>,
            externalId: String = "my-external-id",
            area: String? = "Cameroonian",
            photoUrl: String? = "my-photo-url",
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
            photoUrl = photoUrl,
            videoUrl = null,
            licence = null,
            attribution = "my-attribution",
            revision = null,
        )
    }
}
