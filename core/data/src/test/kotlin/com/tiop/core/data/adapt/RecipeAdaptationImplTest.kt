package com.tiop.core.data.adapt

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeExclusionRepository
import com.tiop.core.data.discover.FakeRecipeDiscovery
import com.tiop.core.data.pantry.FakePantryRepository
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.pantry.PantryItem
import com.tiop.core.engine.source.RawRecipe
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class RecipeAdaptationImplTest {
    private val dishes = FakeDishRepository()
    private val exclusions = FakeExclusionRepository()
    private val pantry = FakePantryRepository()
    private val discovery = FakeRecipeDiscovery()
    private var key = true
    private val asked = mutableListOf<Triple<String, Collection<String>, Collection<String>>>()
    private val adaptation = RecipeAdaptationImpl(
        adapter = object : RecipeAdapter {
            override suspend fun canAdapt(): Boolean = key

            override suspend fun adapt(
                recipe: Recipe,
                wish: String,
                keptOut: Collection<String>,
                fridge: Collection<String>,
                externalId: String,
            ): AdaptedRecipe {
                asked += Triple(wish, keptOut, fridge)
                return AdaptedRecipe(
                    recipe = RawRecipe(
                        source = "adapted",
                        externalId = externalId,
                        url = "",
                        name = "my-name",
                        servings = 4,
                        totalMinutes = null,
                        ingredients = emptyList(),
                        steps = emptyList(),
                        area = null,
                        category = null,
                        tags = emptySet(),
                        photoUrl = null,
                        videoUrl = null,
                        licence = null,
                        attribution = "my-attribution",
                        revision = null,
                    ),
                    changes = listOf("my-change"),
                )
            }
        },
        dishes = dishes,
        exclusions = exclusions,
        pantry = pantry,
        discovery = discovery,
    )

    @Nested
    inner class Propose {
        @Test
        fun `should keep aside the recipe adapted with the exclusions and the fridge`() = runTest {
            // given
            dishes.saveRecipe(recipe())
            exclusions.add(ingredientIds = listOf("my-ingredient-id"), preparation = null, group = "Piment")
            pantry.save(
                listOf(
                    PantryItem(ingredientId = "my-ingredient-id-1", label = "Thon", present = true),
                    PantryItem(ingredientId = "my-ingredient-id-2", label = "Riz", present = false),
                ),
            )

            // when
            val outcome = adaptation.propose(dishId = "my-dish-id", wish = " sans piment ")

            // then
            outcome shouldBeEqualToComparingFields
                AdaptOutcome.Proposed(
                    dishId = "dish-my-dish-id-${"sans piment".hashCode().toUInt()}",
                    changes = listOf("my-change"),
                )
            asked shouldContainExactly listOf(Triple("sans piment", listOf("Piment"), listOf("Thon")))
        }

        @Test
        fun `should ask for a key without one`() = runTest {
            // given
            key = false

            // when
            val outcome = adaptation.propose(dishId = "my-dish-id", wish = "sans piment")

            // then
            outcome shouldBe AdaptOutcome.NeedsKey
        }
    }

    /** Returns the recipe « my-dish-id » without lines. */
    private fun recipe() = Recipe(
        dish = Dish(
            id = "my-dish-id",
            name = "Ndolé",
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
        origins = emptyList(),
    )
}
