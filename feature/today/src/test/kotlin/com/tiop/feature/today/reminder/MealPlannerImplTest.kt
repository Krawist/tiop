package com.tiop.feature.today.reminder

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.meal.FakeMealRepository
import com.tiop.core.data.meal.FakeMorningAnswerRepository
import com.tiop.core.data.meal.FakeSuggester
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.meal.MorningAnswer
import com.tiop.core.engine.meal.ReminderRulesImpl
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.suggest.Suggestion
import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.suggest.SuggestionReason
import com.tiop.core.engine.suggest.Suggestions
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class MealPlannerImplTest {
    private val meals = FakeMealRepository()
    private val answers = FakeMorningAnswerRepository()
    private val suggester = FakeSuggester()
    private val dishes = FakeDishRepository()
    private val planner = MealPlannerImpl(
        meals = meals,
        answers = answers,
        suggester = suggester,
        dishes = dishes,
        rules = ReminderRulesImpl(),
        clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class SuggestionOf {
        @Test
        fun `should suggest the dish of the day when nothing is eaten yet`() = runTest {
            // given
            dishes.saveRecipe(recipe())
            suggester.suggested.value = Suggestions(main = suggestion(), alternatives = emptyList())

            // when
            val meal = planner.suggestion(LocalDate.parse("2026-12-08"))

            // then
            meal.shouldNotBeNull() shouldBeEqualToComparingFields MealReminder(
                dishId = "my-dish-id",
                name = "my-name",
                kind = SuggestionKind.Cook,
                reason = SuggestionReason.Greens,
            )
        }

        @Test
        fun `should not suggest once a main meal is logged`() = runTest {
            // given
            dishes.saveRecipe(recipe())
            suggester.suggested.value = Suggestions(main = suggestion(), alternatives = emptyList())
            meals.save(meal(eatenAt = "2026-12-08T09:00:00Z", origin = MealOrigin.Cooked))

            // when
            val meal = planner.suggestion(LocalDate.parse("2026-12-08"))

            // then
            meal.shouldBeNull()
        }

        @Test
        fun `should not suggest when the morning answer says someone cooks`() = runTest {
            // given
            dishes.saveRecipe(recipe())
            suggester.suggested.value = Suggestions(main = suggestion(), alternatives = emptyList())
            answers.save(date = LocalDate.parse("2026-12-08"), answer = MorningAnswer.SomeoneCooks)

            // when
            val meal = planner.suggestion(LocalDate.parse("2026-12-08"))

            // then
            meal.shouldBeNull()
        }
    }

    @Nested
    inner class ReminderTime {
        @Test
        fun `should learn the time from the main meals before today`() = runTest {
            // given
            (1..7).forEach {
                meals.save(meal(id = "my-id-$it", eatenAt = "2026-12-0${it}T19:00:00Z", origin = MealOrigin.Cooked))
            }

            // when
            val time = planner.reminderTime(set = null, today = LocalDate.parse("2026-12-08"))

            // then
            time.toString() shouldBe "18:30"
        }
    }

    /** Returns a meal of [origin] eaten at [eatenAt]. */
    private fun meal(id: String = "my-id", eatenAt: String, origin: MealOrigin) = MealLog(
        id = id,
        dishId = "my-dish-id",
        eatenAt = Instant.parse(eatenAt),
        portions = 1.0,
        origin = origin,
        cookedBy = null,
        placeId = null,
        priceFcfa = null,
        photoUri = null,
        healthRecordId = "my-health-record-id",
        healthSentAt = null,
    )

    /** Returns the suggestion to cook « my-dish-id » for its green vegetables. */
    private fun suggestion() = Suggestion(
        dishId = "my-dish-id",
        kind = SuggestionKind.Cook,
        reason = SuggestionReason.Greens,
        minutes = 20,
    )

    /** Returns the dish « my-dish-id » without lines. */
    private fun recipe() = Recipe(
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
        ingredients = emptyList(),
        steps = emptyList(),
        origins = emptyList(),
    )
}
