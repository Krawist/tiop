package com.tiop.tools.catalogue

import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Path
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

internal class TiopKitchenSourceTest {
    @TempDir
    lateinit var directory: Path

    @Nested
    inner class Crawl {
        @Test
        fun `should give each recipe as a Cameroonian dish credited to Tiop`() = runTest {
            // given
            val file = File(directory.toFile(), "recipes.json").apply {
                writeText(
                    """
                    [{"id": "my-id", "name": "my-name", "servings": 4, "minutes": 60, "category": "my-category",
                      "ingredients": ["500 g d'eru"], "steps": ["my-step"]}]
                    """.trimIndent(),
                )
            }

            // when
            val recipes = TiopKitchenSource(file).crawl().toList()

            // then
            recipes.single().shouldBeEqualToComparingFields(
                RawRecipe(
                    source = "tiop",
                    externalId = "my-id",
                    url = "",
                    name = "my-name",
                    servings = 4,
                    totalMinutes = 60,
                    ingredients = listOf(RawIngredient(text = "500 g d'eru", name = null, measure = null)),
                    steps = listOf("my-step"),
                    area = "Cameroonian",
                    category = "my-category",
                    tags = emptySet(),
                    photoUrl = null,
                    videoUrl = null,
                    licence = null,
                    attribution = "Tiop",
                    revision = null,
                    language = "fr",
                ),
            )
        }
    }

    @Nested
    inner class Search {
        @Test
        fun `should find a recipe by part of its name whatever its case`() = runTest {
            // given
            val file = File(directory.toFile(), "recipes.json").apply {
                writeText(
                    """
                    [{"id": "my-id-1", "name": "Poulet DG", "servings": 4, "minutes": 60, "category": "Chicken",
                      "ingredients": [], "steps": []},
                     {"id": "my-id-2", "name": "Eru", "servings": 4, "minutes": 60, "category": "Beef",
                      "ingredients": [], "steps": []}]
                    """.trimIndent(),
                )
            }

            // when
            val found = TiopKitchenSource(file).search(" poulet ")

            // then
            found.map { it.externalId } shouldContainExactly listOf("my-id-1")
        }
    }

    @Nested
    inner class Fetch {
        @Test
        fun `should give the recipe of the identifier`() = runTest {
            // given
            val file = File(directory.toFile(), "recipes.json").apply {
                writeText(
                    """
                    [{"id": "my-id", "name": "my-name", "servings": 4, "minutes": 60, "category": "Beef",
                      "ingredients": [], "steps": []}]
                    """.trimIndent(),
                )
            }

            // when
            val recipe = TiopKitchenSource(file).fetch("my-id")

            // then
            recipe.shouldNotBeNull().name shouldBe "my-name"
        }
    }
}
