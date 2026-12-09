package com.tiop.core.engine.tip

import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.week.WeekRemark
import com.tiop.core.engine.week.WeekState
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class TipRulesImplTest {
    private val rules = TipRulesImpl()

    @Nested
    inner class TipOf {
        @Test
        fun `should speak of green leaves after two days without`() {
            // given
            val week = week(daysSinceGreen = 2, mealsWithoutProtein = 0)

            // when
            val tip = rules.tipOf(week = week, last = null)

            // then
            tip shouldBe NutritionTip.GreensIron
        }

        @Test
        fun `should not show the last tip again`() {
            // given
            val week = week(daysSinceGreen = 2, mealsWithoutProtein = 0)

            // when
            val tip = rules.tipOf(week = week, last = NutritionTip.GreensIron)

            // then
            tip shouldBe NutritionTip.GreensFibre
        }

        @Test
        fun `should speak of protein when a meal missed it`() {
            // given
            val week = week(daysSinceGreen = 0, mealsWithoutProtein = 1)

            // when
            val tip = rules.tipOf(week = week, last = null)

            // then
            tip shouldBe NutritionTip.ProteinEachMeal
        }

        @Test
        fun `should give the tip after the last one in a balanced week`() {
            // given
            val week = week(daysSinceGreen = 0, mealsWithoutProtein = 0)

            // when
            val tip = rules.tipOf(week = week, last = NutritionTip.SaltCubes)

            // then
            tip shouldBe NutritionTip.CalciumSmallFish
        }

        @Test
        fun `should start again from the first tip after the last of the list`() {
            // given
            val week = week(daysSinceGreen = 0, mealsWithoutProtein = 0)

            // when
            val tip = rules.tipOf(week = week, last = NutritionTip.PotassiumPlantain)

            // then
            tip shouldBe NutritionTip.GreensIron
        }
    }

    /** Returns a week with green vegetables [daysSinceGreen] days ago and [mealsWithoutProtein]. */
    private fun week(daysSinceGreen: Int?, mealsWithoutProtein: Int) = WeekState(
        daysSinceGreen = daysSinceGreen,
        mealsWithoutProtein = mealsWithoutProtein,
        recentDishes = emptySet(),
        mainMeals = 0,
        mealsWithGreen = 0,
        mood = Mood.Neutral,
        remark = WeekRemark.Empty,
    )
}
