package com.tiop.core.engine.week

import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Mood
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class WeekJudgeImplTest {
    private val judge = WeekJudgeImpl()

    // 2026-12-13 is a Sunday.
    private val sunday = LocalDate.parse("2026-12-13")

    @Nested
    inner class StateOf {
        @Test
        fun `should find a balanced week balanced`() {
            // given
            val meals = (0L..5L).map { daysBefore ->
                meal(daysBefore = daysBefore, dishId = "my-dish-id-$daysBefore", green = true, protein = true)
            }

            // when
            val state = judge.stateOf(meals = meals, today = sunday)

            // then
            state.remark shouldBe WeekRemark.Balanced
            state.mood shouldBe Mood.Balanced
            state.mainMeals shouldBe 6
            state.mealsWithGreen shouldBe 6
        }

        @Test
        fun `should be on alert after five days without vegetables`() {
            // given
            val meals = listOf(meal(daysBefore = 5, dishId = "my-dish-id-1", green = true, protein = true)) +
                (0L..4L).map { meal(daysBefore = it, dishId = "my-dish-id-$it", green = false, protein = true) }

            // when
            val state = judge.stateOf(meals = meals, today = sunday)

            // then
            state.daysSinceGreen shouldBe 5
            state.remark shouldBe WeekRemark.NoGreen(5)
            state.mood shouldBe Mood.Alert
        }

        @Test
        fun `should not count a Sunday of snacks as main meals`() {
            // given
            val meals = listOf(
                meal(daysBefore = 1, dishId = "my-dish-id-1", green = true, protein = true),
                meal(
                    daysBefore = 0,
                    dishId = "my-dish-id-2",
                    green = false,
                    protein = false,
                ).copy(origin = MealOrigin.Snack),
                meal(
                    daysBefore = 0,
                    dishId = "my-dish-id-3",
                    green = false,
                    protein = false,
                ).copy(origin = MealOrigin.Snack),
            )

            // when
            val state = judge.stateOf(meals = meals, today = sunday)

            // then
            state.mealsWithoutProtein shouldBe 0
            state.mainMeals shouldBe 1
            state.daysSinceGreen shouldBe 1
        }

        @Test
        fun `should say nothing of an empty history`() {
            // when
            val state = judge.stateOf(meals = emptyList(), today = sunday)

            // then
            state.remark shouldBe WeekRemark.Empty
            state.mood shouldBe Mood.Neutral
            state.daysSinceGreen.shouldBeNull()
        }

        @Test
        fun `should name a dish eaten twice in three days`() {
            // given
            val meals = listOf(
                meal(daysBefore = 2, dishId = "my-dish-id", green = true, protein = true),
                meal(daysBefore = 0, dishId = "my-dish-id", green = true, protein = true),
            )

            // when
            val state = judge.stateOf(meals = meals, today = sunday)

            // then
            state.remark.shouldBeInstanceOf<WeekRemark.RepeatedDish>().dishId shouldBe "my-dish-id"
            state.recentDishes shouldContainExactlyInAnyOrder setOf("my-dish-id")
        }

        @Test
        fun `should count the main meals without protein`() {
            // given
            val meals = listOf(
                meal(daysBefore = 1, dishId = "my-dish-id-1", green = true, protein = false),
                meal(daysBefore = 0, dishId = "my-dish-id-2", green = true, protein = true),
            )

            // when
            val state = judge.stateOf(meals = meals, today = sunday)

            // then
            state.remark shouldBe WeekRemark.MissingProtein(1)
            state.mood shouldBe Mood.Suggestion
        }
    }

    @Nested
    inner class BalanceOf {
        @Test
        fun `should find a day balanced with one meal of green vegetables and protein`() {
            // given
            val meals = listOf(meal(daysBefore = 0, dishId = "my-dish-id", green = true, protein = true))

            // when
            val balance = judge.balanceOf(meals = meals, day = sunday)

            // then
            balance shouldBe DayBalance.Balanced
        }

        @Test
        fun `should find a day partial when its meals brought only green vegetables`() {
            // given
            val meals = listOf(meal(daysBefore = 0, dishId = "my-dish-id", green = true, protein = false))

            // when
            val balance = judge.balanceOf(meals = meals, day = sunday)

            // then
            balance shouldBe DayBalance.Partial
        }

        @Test
        fun `should find a day unbalanced when its meals brought neither`() {
            // given
            val meals = listOf(meal(daysBefore = 0, dishId = "my-dish-id", green = false, protein = false))

            // when
            val balance = judge.balanceOf(meals = meals, day = sunday)

            // then
            balance shouldBe DayBalance.Unbalanced
        }

        @Test
        fun `should find a day empty with only a snack`() {
            // given
            val meals = listOf(
                JudgedMeal(
                    date = sunday,
                    dishId = "my-dish-id",
                    origin = MealOrigin.Snack,
                    balance = MealBalance(green = true, protein = true),
                ),
            )

            // when
            val balance = judge.balanceOf(meals = meals, day = sunday)

            // then
            balance shouldBe DayBalance.Empty
        }
    }

    /** Returns a meal cooked at home [daysBefore] the Sunday, of the dish [dishId]. */
    private fun meal(daysBefore: Long, dishId: String, green: Boolean, protein: Boolean) = JudgedMeal(
        date = sunday.minusDays(daysBefore),
        dishId = dishId,
        origin = MealOrigin.Cooked,
        balance = MealBalance(green = green, protein = protein),
    )
}
