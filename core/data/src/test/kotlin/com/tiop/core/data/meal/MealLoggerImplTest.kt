package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.cauri.FakeCauriExpenses
import com.tiop.core.data.health.FakeMealSender
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.meal.Leftover
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.meal.PortionRulesImpl
import com.tiop.core.engine.meal.PortionSize
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class MealLoggerImplTest {
    private val meals = FakeMealRepository()
    private val leftovers = FakeLeftoverRepository()
    private val dishes = FakeDishRepository()
    private val preferences = FakeUserPreferencesRepository()
    private val sender = FakeMealSender()
    private val expenses = FakeCauriExpenses()
    private val logger = MealLoggerImpl(
        stores = MealStores(meals = meals, leftovers = leftovers, dishes = dishes),
        preferences = preferences,
        rules = PortionRulesImpl(),
        sender = sender,
        expenses = expenses,
        clock = Clock.fixed(Instant.parse("2026-12-08T15:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class Guesses {
        @Test
        fun `should guess the leftovers first, then the dishes eaten most often`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Eru"))
            dishes.saveRecipe(recipe(id = "my-dish-id-3", name = "Koki"))
            leftovers.save(Leftover(dishId = "my-dish-id-1", portions = 1.0, goodUntil = LocalDate.parse("2026-12-09")))
            meals.save(meal(id = "my-id-1", dishId = "my-dish-id-3"))
            meals.save(meal(id = "my-id-2", dishId = "my-dish-id-2"))
            meals.save(meal(id = "my-id-3", dishId = "my-dish-id-2"))

            // when
            val guesses = logger.guesses(limit = 2)

            // then
            guesses shouldContainExactly listOf(
                MealGuess(dishId = "my-dish-id-1", name = "Ndolé", leftover = true),
                MealGuess(dishId = "my-dish-id-2", name = "Eru", leftover = false),
            )
        }
    }

    @Nested
    inner class CreateDish {
        @Test
        fun `should create a dish of the user without ingredients`() = runTest {
            // when
            val id = logger.createDish(name = "  Poulet DG ")

            // then
            val recipe = dishes.getRecipe(id).shouldNotBeNull()
            recipe.dish.name shouldBe "Poulet DG"
            recipe.ingredients.size shouldBe 0
            recipe.origins.single().source shouldBe "user"
        }
    }

    @Nested
    inner class Log {
        @Test
        fun `should record a bought meal with its price`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Poisson braisé"))

            // when
            val meal = logger.log(
                MealEntry(
                    dishId = "my-dish-id",
                    size = PortionSize.Large,
                    bought = true,
                    priceFcfa = 2_500,
                    placeId = null,
                    cookedPortions = null,
                    expenseId = null,
                    photoUri = null,
                ),
            )

            // then
            meals.meals.value[meal.id].shouldNotBeNull() shouldBeEqualToComparingFields MealLog(
                id = meal.id,
                dishId = "my-dish-id",
                eatenAt = Instant.parse("2026-12-08T15:00:00Z"),
                portions = 1.5,
                origin = MealOrigin.Bought,
                cookedBy = null,
                placeId = null,
                priceFcfa = 2_500,
                photoUri = null,
                healthRecordId = "tiop-meal-${meal.id}",
                healthSentAt = null,
            )
        }

        @Test
        fun `should link the meal to the expense of Cauri it answers`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Poisson braisé"))

            // when
            val meal = logger.log(
                MealEntry(
                    dishId = "my-dish-id",
                    size = PortionSize.Normal,
                    bought = true,
                    priceFcfa = 2_500,
                    placeId = null,
                    cookedPortions = null,
                    expenseId = "my-expense-id",
                    photoUri = null,
                ),
            )

            // then
            expenses.answered shouldContainExactly listOf("my-expense-id" to meal.id)
        }

        @Test
        fun `should eat from the leftover of the dish`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            leftovers.save(Leftover(dishId = "my-dish-id", portions = 2.0, goodUntil = LocalDate.parse("2026-12-09")))

            // when
            val meal = logger.log(
                MealEntry(
                    dishId = "my-dish-id",
                    size = PortionSize.Normal,
                    bought = false,
                    priceFcfa = null,
                    placeId = null,
                    cookedPortions = null,
                    expenseId = null,
                    photoUri = null,
                ),
            )

            // then
            meal.origin shouldBe MealOrigin.Leftover
            leftovers.saved.value["my-dish-id"].shouldNotBeNull().portions shouldBe 1.0
        }

        @Test
        fun `should keep what the household did not eat of a dish cooked for more`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            preferences.householdSize.value = 2

            // when
            logger.log(
                MealEntry(
                    dishId = "my-dish-id",
                    size = PortionSize.Normal,
                    bought = false,
                    priceFcfa = null,
                    placeId = null,
                    cookedPortions = 4,
                    expenseId = null,
                    photoUri = null,
                ),
            )

            // then
            leftovers.saved.value["my-dish-id"].shouldNotBeNull() shouldBeEqualToComparingFields Leftover(
                dishId = "my-dish-id",
                portions = 2.0,
                goodUntil = LocalDate.parse("2026-12-10"),
            )
        }

        @Test
        fun `should leave no leftover of a dish cooked for the household only`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))

            // when
            logger.log(
                MealEntry(
                    dishId = "my-dish-id",
                    size = PortionSize.Normal,
                    bought = false,
                    priceFcfa = null,
                    placeId = null,
                    cookedPortions = 1,
                    expenseId = null,
                    photoUri = null,
                ),
            )

            // then
            leftovers.saved.value.shouldBeEmpty()
        }
    }

    @Nested
    inner class Delete {
        @Test
        fun `should give the portions of a leftover meal back`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            leftovers.save(Leftover(dishId = "my-dish-id", portions = 0.5, goodUntil = LocalDate.parse("2026-12-09")))
            val meal = meal(id = "my-id", dishId = "my-dish-id").copy(origin = MealOrigin.Leftover, portions = 1.5)
            meals.save(meal)

            // when
            logger.delete(meal)

            // then
            meals.meals.value.shouldBeEmpty()
            leftovers.saved.value["my-dish-id"].shouldNotBeNull().portions shouldBe 2.0
        }

        @Test
        fun `should bring back a leftover eaten to the end, good while the dish keeps`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            val meal = meal(id = "my-id", dishId = "my-dish-id").copy(origin = MealOrigin.Leftover)
            meals.save(meal)

            // when
            logger.delete(meal)

            // then
            leftovers.saved.value["my-dish-id"].shouldNotBeNull() shouldBeEqualToComparingFields Leftover(
                dishId = "my-dish-id",
                portions = 1.0,
                goodUntil = LocalDate.parse("2026-12-09"),
            )
        }
    }

    @Nested
    inner class SendToHealthConnect {
        @Test
        fun `should send a meal once logged`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))

            // when
            val meal = logger.log(
                MealEntry(
                    dishId = "my-dish-id",
                    size = PortionSize.Normal,
                    bought = false,
                    priceFcfa = null,
                    placeId = null,
                    cookedPortions = null,
                    expenseId = null,
                    photoUri = null,
                ),
            )

            // then
            sender.sent shouldContainExactly listOf(meal.id)
        }

        @Test
        fun `should send a meal again once resized`() = runTest {
            // given
            val meal = meal(id = "my-id", dishId = "my-dish-id")
            meals.save(meal)

            // when
            logger.resize(meal = meal, size = PortionSize.Small)

            // then
            sender.sent shouldContainExactly listOf("my-id")
        }

        @Test
        fun `should delete a meal sent before`() = runTest {
            // given
            val meal = meal(
                id = "my-id",
                dishId = "my-dish-id",
            ).copy(healthSentAt = Instant.parse("2026-12-07T16:00:00Z"))
            meals.save(meal)

            // when
            logger.delete(meal)

            // then
            sender.deleted shouldContainExactly listOf("my-health-record-id-my-id")
        }

        @Test
        fun `should not delete a meal never sent`() = runTest {
            // given
            val meal = meal(id = "my-id", dishId = "my-dish-id")
            meals.save(meal)

            // when
            logger.delete(meal)

            // then
            sender.deleted.shouldBeEmpty()
        }
    }

    @Nested
    inner class Resize {
        @Test
        fun `should take a bigger portion of a leftover meal from the leftover`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            leftovers.save(Leftover(dishId = "my-dish-id", portions = 1.0, goodUntil = LocalDate.parse("2026-12-09")))
            val meal = meal(id = "my-id", dishId = "my-dish-id").copy(origin = MealOrigin.Leftover)
            meals.save(meal)

            // when
            logger.resize(meal = meal, size = PortionSize.Large)

            // then
            meals.meals.value["my-id"].shouldNotBeNull().portions shouldBe 1.5
            leftovers.saved.value["my-dish-id"].shouldNotBeNull().portions shouldBe 0.5
        }
    }

    /** Returns a meal of the dish [dishId], cooked at home yesterday. */
    private fun meal(id: String, dishId: String) = MealLog(
        id = id,
        dishId = dishId,
        eatenAt = Instant.parse("2026-12-07T15:00:00Z"),
        portions = 1.0,
        origin = MealOrigin.Cooked,
        cookedBy = null,
        placeId = null,
        priceFcfa = null,
        photoUri = null,
        healthRecordId = "my-health-record-id-$id",
        healthSentAt = null,
    )
}
