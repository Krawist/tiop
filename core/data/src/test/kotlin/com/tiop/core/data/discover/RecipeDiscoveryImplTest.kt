package com.tiop.core.data.discover

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.translate.RecipeTranslator
import com.tiop.core.engine.model.DishTags
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeText
import com.tiop.core.engine.normalize.AliasEntry
import com.tiop.core.engine.normalize.RecipeNormalizerImpl
import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.source.RecipeSource
import com.tiop.core.sources.catalogue.AliasTable
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class RecipeDiscoveryImplTest {
    private val source = TestSource()
    private val dishes = FakeDishRepository()
    private val discovery = RecipeDiscoveryImpl(
        sources = object : DiscoverySources {
            override suspend fun active(): List<RecipeSource> = listOf(source)
        },
        normalizer = RecipeNormalizerImpl(),
        aliasTable = object : AliasTable {
            override fun load(): List<AliasEntry> = emptyList()
        },
        models = DiscoveryModels(
            picker = object : LinePicker {
                override suspend fun picks(names: Collection<String>): Map<String, String> = emptyMap()
            },
            // Translates every recipe into a French text of the same name, as Claude would with a key.
            translator = object : RecipeTranslator {
                override suspend fun translated(recipe: Recipe): Recipe = recipe.copy(
                    texts = listOf(
                        RecipeText(
                            language = "fr",
                            name = recipe.dish.name,
                            lines = recipe.ingredients.map { it.text },
                            steps = recipe.steps.map { it.text },
                        ),
                    ),
                )
            },
        ),
        ingredients = FakeIngredientRepository(),
        dishes = dishes,
    )

    @Nested
    inner class Search {
        @Test
        fun `should keep the recipes found aside, out of the catalogue`() = runTest {
            // given
            source.recipes = listOf(raw(externalId = "52772", name = "Teriyaki Chicken"))

            // when
            val result = discovery.search("chicken")

            // then
            val found = result.shouldBeInstanceOf<DiscoveryResult.Found>()
            found.dishIds.single().let { id ->
                dishes.getRecipe(id).shouldNotBeNull().dish.tags.contains(DishTags.DISCOVERED) shouldBe
                    true
            }
            dishes.summaries.first().shouldBeEmpty()
            dishes.discovered.first().map { it.dish.name } shouldContainExactly listOf("Teriyaki Chicken")
        }

        @Test
        fun `should keep the recipes found with their translation`() = runTest {
            // given
            source.recipes = listOf(raw(externalId = "52772", name = "Teriyaki Chicken"))

            // when
            val result = discovery.search("chicken")

            // then
            val id = result.shouldBeInstanceOf<DiscoveryResult.Found>().dishIds.single()
            dishes.getRecipe(id).shouldNotBeNull().texts.map { it.language } shouldContainExactly listOf("fr")
        }

        @Test
        fun `should say the sources cannot be reached`() = runTest {
            // given
            source.offline = true

            // when
            val result = discovery.search("chicken")

            // then
            result shouldBe DiscoveryResult.Offline
        }

        @Test
        fun `should leave a dish the phone already has as it is`() = runTest {
            // given
            source.recipes = listOf(raw(externalId = "52772", name = "Teriyaki Chicken"))
            val id = (discovery.search("chicken") as DiscoveryResult.Found).dishIds.single()
            dishes.keep(id)

            // when
            discovery.search("chicken")

            // then
            dishes.getRecipe(id).shouldNotBeNull().dish.tags.contains(DishTags.DISCOVERED).shouldBeFalse()
        }
    }

    /** Returns a recipe of TheMealDB of one line. */
    private fun raw(externalId: String, name: String) = RawRecipe(
        source = "themealdb",
        externalId = externalId,
        url = "https://www.themealdb.com/meal/$externalId",
        name = name,
        servings = null,
        totalMinutes = null,
        ingredients = listOf(RawIngredient(text = "1 cup rice", name = "rice", measure = "1 cup")),
        steps = listOf("Cook."),
        area = null,
        category = null,
        tags = emptySet(),
        photoUrl = null,
        videoUrl = null,
        licence = null,
        attribution = "TheMealDB",
        revision = null,
    )

    /** A [RecipeSource] that answers [recipes], or throws as unreachable when [offline]. */
    private class TestSource : RecipeSource {
        var recipes: List<RawRecipe> = emptyList()
        var offline = false
        override val id: String = "themealdb"

        override fun crawl(): Flow<RawRecipe> = emptyFlow()

        override suspend fun search(text: String): List<RawRecipe> = answer()

        override suspend fun fetch(externalId: String): RawRecipe? = answer().firstOrNull()

        override suspend fun random(): RawRecipe? = answer().firstOrNull()

        /** Returns the [recipes], or throws when [offline]. */
        private fun answer(): List<RawRecipe> = if (offline) throw IOException("offline") else recipes
    }
}
