package com.tiop.core.data.shopping

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.cauri.FakeCauriLink
import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.data.pantry.FakePantryFinder
import com.tiop.core.data.pantry.FakePantryRepository
import com.tiop.core.data.plan.WeekPlanReader
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.meal.PortionRulesImpl
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.plan.PlanChoice
import com.tiop.core.engine.plan.PlanKind
import com.tiop.core.engine.plan.PlannedDay
import com.tiop.core.engine.shopping.Shop
import com.tiop.core.engine.shopping.ShoppingRulesImpl
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ShoppingReaderImplTest {
    private lateinit var database: TiopDatabase
    private val days = MutableStateFlow<List<PlannedDay>>(emptyList())
    private val dishes = FakeDishRepository()
    private val ingredients = FakeIngredientRepository()
    private val pantry = FakePantryRepository()
    private val cauri = FakeCauriLink()
    private lateinit var reader: ShoppingReaderImpl
    private val today = LocalDate.parse("2026-12-08")

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        reader = ShoppingReaderImpl(
            plan = object : WeekPlanReader {
                override fun plan(today: LocalDate): Flow<List<PlannedDay>> = days

                override suspend fun choose(date: LocalDate, choice: PlanChoice?) = Unit
            },
            stores = ShoppingStores(
                dishes = dishes,
                ingredients = ingredients,
                pantry = pantry,
                finder = FakePantryFinder(),
                dao = database.shoppingDao(),
                cauri = cauri,
            ),
            preferences = FakeUserPreferencesRepository(),
            portions = PortionRulesImpl(),
            rules = ShoppingRulesImpl(),
        )
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Items {
        @Test
        fun `should list the foods of the dishes to cook from today on, for the user's portion`() = runTest {
            // given
            saveFish()
            days.value = listOf(day(date = "2026-12-07"), day(date = "2026-12-09"))

            // when
            val items = reader.items(today).first()

            // then
            items.map { Triple(it.name, it.grams, it.shop) } shouldContainExactly
                listOf(Triple("Poisson", 300.0, Shop.Market))
        }
    }

    @Nested
    inner class Tick {
        @Test
        fun `should keep the item bought and put its food in the fridge`() = runTest {
            // given
            saveFish()
            days.value = listOf(day(date = "2026-12-09"))
            val item = reader.items(today).first().single()

            // when
            reader.tick(today = today, item = item, ticked = true)

            // then
            reader.items(today).first().single().ticked.shouldBeTrue()
            pantry.items.first().single().present shouldBe true
        }
    }

    /** Saves the dish « my-dish-id » of 200 g of fish per portion, and the fish. */
    private suspend fun saveFish() {
        ingredients.save(
            listOf(
                Ingredient(
                    id = "my-fish",
                    name = "Poisson",
                    category = IngredientCategory.Fish,
                    nutrients = emptyMap(),
                    sugars = null,
                    addedSugar = false,
                    densityGramsPerMl = null,
                    pieceGrams = null,
                    source = IngredientSource.Fao,
                    sourceCode = "my-code",
                ),
            ),
        )
        dishes.saveRecipe(
            Recipe(
                dish = Dish(
                    id = "my-dish-id",
                    name = "my-name",
                    servings = 1,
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
                    DishIngredient(
                        ingredientId = "my-fish",
                        gramsPerPortion = 200.0,
                        preparation = null,
                        text = "my-text",
                    ),
                ),
                steps = emptyList(),
                origins = emptyList(),
            ),
        )
    }

    /** Returns the day [date] cooking « my-dish-id » for one day. */
    private fun day(date: String) = PlannedDay(
        date = LocalDate.parse(date),
        kind = PlanKind.Cook,
        dishId = "my-dish-id",
        days = 1,
        minutes = null,
        buy = null,
        chosen = false,
    )
}
