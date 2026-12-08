package com.tiop.core.engine.meal

import com.tiop.core.engine.model.Dish
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class PortionRulesImplTest {
    private val rules = PortionRulesImpl()

    @Nested
    inner class MealPortion {
        @ParameterizedTest
        @CsvSource(
            "1, false, 1.5",
            "2, false, 1.25",
            "3, false, 1.0",
            "4, false, 1.0",
            "1, true, 1.875",
            "3, true, 1.25",
        )
        fun `should make the portion bigger with fewer meals and on a sport day`(
            mealsPerDay: Int,
            sportDay: Boolean,
            portion: Double,
        ) {
            // when
            val mealPortion = rules.mealPortion(mealsPerDay = mealsPerDay, sportDay = sportDay)

            // then
            mealPortion shouldBe portion
        }
    }

    @Nested
    inner class PortionsToCook {
        @Test
        fun `should feed the household for every day`() {
            // when
            val portions = rules.portionsToCook(mealPortion = 1.5, householdSize = 2, days = 3)

            // then
            portions shouldBe 9.0
        }
    }

    @Nested
    inner class LeftoverAfterCooking {
        @Test
        fun `should keep the portions not eaten until the dish no longer keeps`() {
            // given
            val dish = mockk<Dish> {
                every { id } returns "my-dish-id"
                every { keepsDays } returns 2
            }

            // when
            val leftover = rules.leftoverAfterCooking(
                dish = dish,
                cooked = 3.0,
                eaten = 1.5,
                date = LocalDate.parse("2026-12-08"),
            ).shouldNotBeNull()

            // then
            leftover shouldBeEqualToComparingFields Leftover(
                dishId = "my-dish-id",
                portions = 1.5,
                goodUntil = LocalDate.parse("2026-12-10"),
            )
        }

        @Test
        fun `should keep no more than what is eaten each day the dish keeps`() {
            // given
            val dish = mockk<Dish> {
                every { id } returns "my-dish-id"
                every { keepsDays } returns 1
            }

            // when
            val leftover = rules.leftoverAfterCooking(
                dish = dish,
                cooked = 6.0,
                eaten = 1.0,
                date = LocalDate.parse("2026-12-08"),
            ).shouldNotBeNull()

            // then
            leftover.portions shouldBe 1.0
        }

        @Test
        fun `should leave nothing of a dish that keeps no day`() {
            // given
            val dish = mockk<Dish> {
                every { id } returns "my-dish-id"
                every { keepsDays } returns 0
            }

            // when
            val leftover = rules.leftoverAfterCooking(
                dish = dish,
                cooked = 3.0,
                eaten = 1.0,
                date = LocalDate.parse("2026-12-08"),
            )

            // then
            leftover.shouldBeNull()
        }
    }

    @Nested
    inner class Eat {
        @Test
        fun `should take the portions eaten from the leftover`() {
            // given
            val leftover = Leftover(dishId = "my-dish-id", portions = 2.0, goodUntil = LocalDate.parse("2026-12-10"))

            // when
            val left = rules.eat(leftover = leftover, portions = 1.5).shouldNotBeNull()

            // then
            left.portions shouldBe 0.5
        }

        @Test
        fun `should leave nothing once the last portion is eaten`() {
            // given
            val leftover = Leftover(dishId = "my-dish-id", portions = 1.0, goodUntil = LocalDate.parse("2026-12-10"))

            // when
            val left = rules.eat(leftover = leftover, portions = 1.5)

            // then
            left.shouldBeNull()
        }
    }

    @Nested
    inner class StillGood {
        @Test
        fun `should drop the leftovers past their keeping time`() {
            // given
            val leftovers = listOf(
                Leftover(dishId = "my-dish-id-1", portions = 1.0, goodUntil = LocalDate.parse("2026-12-07")),
                Leftover(dishId = "my-dish-id-2", portions = 1.0, goodUntil = LocalDate.parse("2026-12-08")),
            )

            // when
            val good = rules.stillGood(leftovers = leftovers, today = LocalDate.parse("2026-12-08"))

            // then
            good.map { it.dishId } shouldContainExactly listOf("my-dish-id-2")
        }
    }
}
