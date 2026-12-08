package com.tiop.core.data.catalogue

import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.sources.catalogue.Catalogue
import com.tiop.core.sources.catalogue.CatalogueCodecImpl
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CatalogueImporterImplTest {
    private val codec = CatalogueCodecImpl()
    private val dishes = FakeDishRepository()
    private val preferences = FakeUserPreferencesRepository()

    @Nested
    inner class ImportIfNeeded {
        @Test
        fun `should save the recipes of a new catalogue and remember its version`() = runTest {
            // given
            val importer = importerOf(Catalogue(version = 2, recipes = listOf(recipe(id = "my-id", name = "my-name"))))

            // when
            val imported = importer.importIfNeeded()

            // then
            imported.shouldBeTrue()
            dishes.recipes.value.keys shouldContainExactly setOf("my-id")
            preferences.catalogueVersion.value shouldBe 2
        }

        @Test
        fun `should not import a version already imported`() = runTest {
            // given
            preferences.catalogueVersion.value = 2
            val importer = importerOf(Catalogue(version = 2, recipes = listOf(recipe(id = "my-id", name = "my-name"))))

            // when
            val imported = importer.importIfNeeded()

            // then
            imported.shouldBeFalse()
            dishes.recipes.value.shouldBeEmpty()
        }

        @Test
        fun `should correct a dish the user did not touch`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-id", name = "my-name-1"))
            val importer =
                importerOf(Catalogue(version = 1, recipes = listOf(recipe(id = "my-id", name = "my-name-2"))))

            // when
            importer.importIfNeeded()

            // then
            dishes.recipes.value["my-id"].shouldNotBeNull().dish.name shouldBe "my-name-2"
        }

        @Test
        fun `should keep a dish the user edited`() = runTest {
            // given
            val edited = recipe(id = "my-id", name = "my-name-1")
            dishes.saveRecipe(edited.copy(dish = edited.dish.copy(userEdited = true)))
            val importer =
                importerOf(Catalogue(version = 1, recipes = listOf(recipe(id = "my-id", name = "my-name-2"))))

            // when
            importer.importIfNeeded()

            // then
            dishes.recipes.value["my-id"].shouldNotBeNull().dish.name shouldBe "my-name-1"
        }

        @Test
        fun `should not bring back a dish the user removed`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-id", name = "my-name"))
            dishes.remove("my-id")
            val importer = importerOf(Catalogue(version = 1, recipes = listOf(recipe(id = "my-id", name = "my-name"))))

            // when
            importer.importIfNeeded()

            // then
            dishes.recipes.value["my-id"].shouldNotBeNull().dish.userRemoved.shouldBeTrue()
        }

        @Test
        fun `should retire the dishes of its sources it no longer holds, but those a meal uses`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-id-1", name = "my-name-1", source = "themealdb"))
            dishes.saveRecipe(recipe(id = "my-id-2", name = "my-name-2", source = "themealdb"))
            dishes.saveRecipe(recipe(id = "my-id-3", name = "my-name-3", source = "user"))
            dishes.used += "my-id-2"
            val importer = importerOf(
                Catalogue(
                    version = 1,
                    recipes = listOf(recipe(id = "my-id-4", name = "my-name-4", source = "themealdb")),
                ),
            )

            // when
            importer.importIfNeeded()

            // then
            dishes.recipes.value.keys shouldContainExactly setOf("my-id-2", "my-id-3", "my-id-4")
        }

        @Test
        fun `should import nothing when the app ships no catalogue`() = runTest {
            // given
            val importer = CatalogueImporterImpl(
                reader = FakeCatalogueReader(text = null),
                codec = codec,
                dishes = dishes,
                preferences = preferences,
            )

            // when
            val imported = importer.importIfNeeded()

            // then
            imported.shouldBeFalse()
        }

        /** Returns an importer reading the [catalogue]. */
        private fun importerOf(catalogue: Catalogue) = CatalogueImporterImpl(
            reader = FakeCatalogueReader(text = codec.write(catalogue)),
            codec = codec,
            dishes = dishes,
            preferences = preferences,
        )

        /** Returns a recipe of the dish [id] and [name], without lines, from the [source] when one is given. */
        private fun recipe(id: String, name: String, source: String? = null) = Recipe(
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
            ingredients = emptyList(),
            steps = emptyList(),
            origins = listOfNotNull(
                source?.let {
                    RecipeOrigin(
                        source = it,
                        externalId = "my-external-id",
                        url = "my-url",
                        licence = null,
                        attribution = "my-attribution",
                        revision = null,
                    )
                },
            ),
        )
    }
}
