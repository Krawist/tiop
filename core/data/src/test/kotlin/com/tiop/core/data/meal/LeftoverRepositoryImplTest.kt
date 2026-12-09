package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.DishRepositoryImpl
import com.tiop.core.data.catalogue.FakeAppLanguage
import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.meal.Leftover
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class LeftoverRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: LeftoverRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = LeftoverRepositoryImpl(database.leftoverDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Leftovers {
        @Test
        fun `should list the first to spoil first`() = runTest {
            // given
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage()).saveRecipe(recipe(id = "my-dish-id-1"))
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage()).saveRecipe(recipe(id = "my-dish-id-2"))
            repository.save(
                Leftover(dishId = "my-dish-id-1", portions = 1.0, goodUntil = LocalDate.parse("2026-12-10")),
            )
            repository.save(
                Leftover(dishId = "my-dish-id-2", portions = 2.0, goodUntil = LocalDate.parse("2026-12-09")),
            )

            // when
            val leftovers = repository.leftovers.first()

            // then
            leftovers.map { it.dishId } shouldContainExactly listOf("my-dish-id-2", "my-dish-id-1")
        }
    }

    @Nested
    inner class Save {
        @Test
        fun `should replace the leftover of the same dish`() = runTest {
            // given
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage()).saveRecipe(recipe(id = "my-dish-id"))
            repository.save(Leftover(dishId = "my-dish-id", portions = 2.0, goodUntil = LocalDate.parse("2026-12-10")))

            // when
            repository.save(Leftover(dishId = "my-dish-id", portions = 0.5, goodUntil = LocalDate.parse("2026-12-10")))

            // then
            repository.getLeftover("my-dish-id").shouldNotBeNull().portions shouldBe 0.5
        }
    }

    @Nested
    inner class Remove {
        @Test
        fun `should forget the leftover of the dish`() = runTest {
            // given
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage()).saveRecipe(recipe(id = "my-dish-id"))
            repository.save(Leftover(dishId = "my-dish-id", portions = 2.0, goodUntil = LocalDate.parse("2026-12-10")))

            // when
            repository.remove("my-dish-id")

            // then
            repository.getLeftover("my-dish-id").shouldBeNull()
        }
    }
}
