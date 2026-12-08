package com.tiop.core.engine.plan

import com.tiop.core.engine.catalogue.ExclusionRulesImpl
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.suggest.SuggestionCandidate
import com.tiop.core.engine.suggest.SuggestionEngineImpl
import com.tiop.core.engine.suggest.SuggestionInput
import com.tiop.core.engine.week.MealBalance
import com.tiop.core.engine.week.RhythmStat
import com.tiop.core.engine.week.WeekRemark
import com.tiop.core.engine.week.WeekState
import io.kotest.matchers.collections.shouldContainExactly
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class WeekPlannerImplTest {
    private val planner = WeekPlannerImpl(SuggestionEngineImpl(ExclusionRulesImpl()))

    @Nested
    inner class Plan {
        @Test
        fun `should cook a dish that keeps for two days before a day the user rarely cooks`() {
            // given
            val input = input(
                candidates = listOf(candidate(id = "my-dish-id", keepsDays = 3)),
                rhythm = listOf(stat(DayOfWeek.TUESDAY, cooked = 0.1, out = 0.0)),
            )

            // when
            val plan = planner.plan(input)

            // then
            plan.map { Triple(it.kind, it.dishId, it.days) } shouldContainExactly listOf(
                Triple(PlanKind.Cook, "my-dish-id", 2),
                Triple(PlanKind.Leftover, "my-dish-id", 1),
            )
        }

        @Test
        fun `should show what was eaten and what the user chose`() {
            // given
            val input = input(
                candidates = listOf(candidate(id = "my-dish-id", keepsDays = 1)),
                eaten = mapOf(LocalDate.parse("2026-12-07") to "my-eaten-id"),
                choices = mapOf(
                    LocalDate.parse("2026-12-08") to PlanChoice(kind = PlanKind.SomeoneCooks, dishId = null),
                ),
            )

            // when
            val plan = planner.plan(input)

            // then
            plan.map { Triple(it.kind, it.dishId, it.chosen) } shouldContainExactly listOf(
                Triple(PlanKind.Eaten, "my-eaten-id", false),
                Triple(PlanKind.SomeoneCooks, null, true),
            )
        }
    }

    /** Returns the input of Monday 2026-12-07 and Tuesday 2026-12-08, in a balanced week. */
    private fun input(
        candidates: List<SuggestionCandidate>,
        rhythm: List<RhythmStat> = emptyList(),
        eaten: Map<LocalDate, String> = emptyMap(),
        choices: Map<LocalDate, PlanChoice> = emptyMap(),
    ) = PlanInput(
        suggestion = SuggestionInput(
            date = LocalDate.parse("2026-12-07"),
            candidates = candidates,
            leftovers = emptyList(),
            exclusions = emptyList(),
            week = WeekState(
                daysSinceGreen = 0,
                mealsWithoutProtein = 0,
                recentDishes = emptySet(),
                mainMeals = 0,
                mealsWithGreen = 0,
                mood = Mood.Neutral,
                remark = WeekRemark.Balanced,
            ),
            rhythm = null,
            minutes = null,
            cuisine = null,
        ),
        days = listOf(LocalDate.parse("2026-12-07"), LocalDate.parse("2026-12-08")),
        rhythm = rhythm,
        eaten = eaten,
        choices = choices,
    )

    /** Returns how the user eats on [weekday], from eight weeks. */
    private fun stat(weekday: DayOfWeek, cooked: Double, out: Double) =
        RhythmStat(weekday = weekday, cooked = cooked, leftovers = 0.0, bought = 0.0, out = out, days = 8)

    /** Returns a dish [id] to cook that keeps [keepsDays] days. */
    private fun candidate(id: String, keepsDays: Int) = SuggestionCandidate(
        summary = DishSummary(
            dish = Dish(
                id = id,
                name = "my-name",
                servings = 4,
                prepMinutes = 30,
                keepsDays = keepsDays,
                tags = emptySet(),
                area = null,
                category = null,
                bought = false,
                photoUrl = null,
                videoUrl = null,
                userEdited = false,
                userRemoved = false,
            ),
            source = null,
            ingredients = emptyList(),
        ),
        balance = MealBalance(green = true, protein = true),
        nutritionKnown = true,
    )
}
