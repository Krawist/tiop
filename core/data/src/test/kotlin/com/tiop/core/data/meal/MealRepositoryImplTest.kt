package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.DishRepositoryImpl
import com.tiop.core.data.catalogue.FakeAppLanguage
import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class MealRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: MealRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = MealRepositoryImpl(database.mealDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Save {
        @Test
        fun `should give back the meal it saved`() = runTest {
            // given
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage()).saveRecipe(recipe(id = "my-dish-id"))
            val meal = MealLog(
                id = "my-id",
                dishId = "my-dish-id",
                eatenAt = Instant.parse("2026-12-08T15:00:00Z"),
                portions = 1.5,
                origin = MealOrigin.Bought,
                cookedBy = null,
                placeId = "my-place-id",
                priceFcfa = 1500,
                photoUri = null,
                healthRecordId = "my-health-record-id",
                healthSentAt = Instant.parse("2026-12-08T15:05:00Z"),
            )

            // when
            repository.save(meal)

            // then
            repository.getMeal("my-id").shouldNotBeNull() shouldBeEqualToComparingFields meal
        }
    }

    @Nested
    inner class MealsBetween {
        @Test
        fun `should give the meals of the range only, by time`() = runTest {
            // given
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage()).saveRecipe(recipe(id = "my-dish-id"))
            repository.save(meal(id = "my-id-1", eatenAt = "2026-12-08T18:00:00Z"))
            repository.save(meal(id = "my-id-2", eatenAt = "2026-12-08T12:00:00Z"))
            repository.save(meal(id = "my-id-3", eatenAt = "2026-12-09T00:00:00Z"))
            repository.save(meal(id = "my-id-4", eatenAt = "2026-12-07T23:59:00Z"))

            // when
            val meals = repository.mealsBetween(
                from = Instant.parse("2026-12-08T00:00:00Z"),
                to = Instant.parse("2026-12-09T00:00:00Z"),
            ).first()

            // then
            meals.map { it.id } shouldContainExactly listOf("my-id-2", "my-id-1")
        }
    }

    @Nested
    inner class Delete {
        @Test
        fun `should forget the meal`() = runTest {
            // given
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage()).saveRecipe(recipe(id = "my-dish-id"))
            repository.save(meal(id = "my-id", eatenAt = "2026-12-08T12:00:00Z"))

            // when
            repository.delete("my-id")

            // then
            repository.getMeal("my-id").shouldBeNull()
        }
    }

    /** Returns a meal of the dish « my-dish-id » cooked by the user, eaten at [eatenAt]. */
    private fun meal(id: String, eatenAt: String) = MealLog(
        id = id,
        dishId = "my-dish-id",
        eatenAt = Instant.parse(eatenAt),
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
