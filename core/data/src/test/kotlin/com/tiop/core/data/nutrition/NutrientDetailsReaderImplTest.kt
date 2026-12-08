package com.tiop.core.data.nutrition

import com.tiop.core.data.activity.FakeActivityReader
import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.nutrition.DailyNeedsImpl
import com.tiop.core.engine.nutrition.NutrientSource
import com.tiop.core.engine.nutrition.NutrientSourcesImpl
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class NutrientDetailsReaderImplTest {
    private val dishes = FakeDishRepository()
    private val ingredients = FakeIngredientRepository()
    private val profiles = FakeNutritionProfileRepository()
    private val reader = NutrientDetailsReaderImpl(
        dishes = dishes,
        ingredients = ingredients,
        profiles = profiles,
        needs = NeedsReaderImpl(
            profiles = profiles,
            activity = FakeActivityReader(),
            needs = DailyNeedsImpl(),
            clock = Clock.fixed(Instant.parse("2026-12-08T18:00:00Z"), ZoneOffset.UTC),
        ),
        sources = NutrientSourcesImpl(),
    )

    @Nested
    inner class Details {
        @Test
        fun `should list the ingredients of the catalogue richest in the nutrient`() = runTest {
            // given
            ingredients.save(listOf(liver(id = "my-ingredient-id-1"), liver(id = "my-ingredient-id-2")))
            dishes.saveRecipe(recipe(ingredientId = "my-ingredient-id-1"))

            // when
            val details = reader.details(nutrient = Nutrient.Iron, date = LocalDate.parse("2026-12-08")).first()

            // then
            details.sources shouldContainExactly listOf(
                NutrientSource(name = "my-ingredient-id-1", amount = 9.0),
            )
        }

        @Test
        fun `should have no basis while the profile is partial`() = runTest {
            // when
            val details = reader.details(nutrient = Nutrient.Iron, date = LocalDate.parse("2026-12-08")).first()

            // then
            details.basis.shouldBeNull()
        }

        @Test
        fun `should say a zone set by hand under the custom goal is adjusted`() = runTest {
            // given
            profiles.saveProfile(profiles.profile.value.copy(goal = NutritionGoal.Custom))
            profiles.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Iron, min = 10.0, max = 40.0))

            // when
            val details = reader.details(nutrient = Nutrient.Iron, date = LocalDate.parse("2026-12-08")).first()

            // then
            details.adjusted.shouldBeTrue()
        }

        @Test
        fun `should not say a zone is adjusted under another goal`() = runTest {
            // given
            profiles.saveProfile(profiles.profile.value.copy(goal = NutritionGoal.Maintain))
            profiles.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Iron, min = 10.0, max = 40.0))

            // when
            val details = reader.details(nutrient = Nutrient.Iron, date = LocalDate.parse("2026-12-08")).first()

            // then
            details.adjusted.shouldBeFalse()
        }
    }

    /** Returns a meat named after its [id], with 9 mg of iron per 100 g. */
    private fun liver(id: String) = Ingredient(
        id = id,
        name = id,
        category = IngredientCategory.Meat,
        nutrients = mapOf(Nutrient.Iron to 9.0),
        sugars = null,
        addedSugar = false,
        densityGramsPerMl = null,
        pieceGrams = null,
        source = IngredientSource.Fao,
        sourceCode = null,
    )

    /** Returns the dish « my-dish-id » of one line of the ingredient [ingredientId]. */
    private fun recipe(ingredientId: String) = Recipe(
        dish = Dish(
            id = "my-dish-id",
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
        ingredients = listOf(
            DishIngredient(ingredientId = ingredientId, gramsPerPortion = 100.0, preparation = null, text = "my-text"),
        ),
        steps = emptyList(),
        origins = emptyList(),
    )
}
