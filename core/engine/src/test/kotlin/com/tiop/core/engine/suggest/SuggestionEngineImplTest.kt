package com.tiop.core.engine.suggest

import com.tiop.core.engine.catalogue.ExclusionRulesImpl
import com.tiop.core.engine.meal.Leftover
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.week.MealBalance
import com.tiop.core.engine.week.WeekRemark
import com.tiop.core.engine.week.WeekState
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class SuggestionEngineImplTest {
    private val engine = SuggestionEngineImpl(ExclusionRulesImpl())

    @Nested
    inner class Suggest {
        @Test
        fun `should suggest a leftover still good first`() {
            // given
            val input = input(
                candidates = listOf(candidate(id = "my-dish-id-1", green = true, protein = true)),
                leftovers = listOf(
                    Leftover(dishId = "my-dish-id-2", portions = 1.0, goodUntil = LocalDate.parse("2026-12-09")),
                ),
            )

            // when
            val suggestions = engine.suggest(input).shouldNotBeNull()

            // then
            suggestions.main shouldBeEqualToComparingFields Suggestion(
                dishId = "my-dish-id-2",
                kind = SuggestionKind.Leftover,
                reason = SuggestionReason.Leftover,
                minutes = null,
            )
            suggestions.alternatives.map { it.dishId } shouldContainExactly listOf("my-dish-id-1")
        }

        @Test
        fun `should leave out a dish that breaks an exclusion`() {
            // given
            val input = input(
                candidates = listOf(candidate(id = "my-dish-id", green = true, protein = true)),
                exclusions = listOf(
                    Exclusion(
                        ingredientId = "my-ingredient-id",
                        ingredientName = "my-name",
                        preparation = null,
                        group = "my-group",
                    ),
                ),
            )

            // when
            val suggestions = engine.suggest(input)

            // then
            suggestions.shouldBeNull()
        }

        @Test
        fun `should leave out a dish eaten in the last three days`() {
            // given
            val input = input(
                candidates = listOf(
                    candidate(id = "my-dish-id-1", green = true, protein = true),
                    candidate(id = "my-dish-id-2", green = true, protein = true),
                ),
                week = week(daysSinceGreen = 0, mealsWithoutProtein = 0, recent = setOf("my-dish-id-1")),
            )

            // when
            val suggestions = engine.suggest(input).shouldNotBeNull()

            // then
            suggestions.main.dishId shouldBe "my-dish-id-2"
            suggestions.alternatives.map { it.dishId } shouldNotContain "my-dish-id-1"
        }

        @Test
        fun `should prefer green vegetables when they are due`() {
            // given
            val input = input(
                candidates = listOf(
                    candidate(id = "my-dish-id-1", green = false, protein = true),
                    candidate(id = "my-dish-id-2", green = true, protein = true),
                ),
                week = week(daysSinceGreen = 3, mealsWithoutProtein = 0, recent = emptySet()),
            )

            // when
            val suggestions = engine.suggest(input).shouldNotBeNull()

            // then
            suggestions.main.dishId shouldBe "my-dish-id-2"
            suggestions.main.reason shouldBe SuggestionReason.Greens
        }

        @Test
        fun `should prefer protein when it was missing`() {
            // given
            val input = input(
                candidates = listOf(
                    candidate(id = "my-dish-id-1", green = true, protein = false),
                    candidate(id = "my-dish-id-2", green = true, protein = true),
                ),
                week = week(daysSinceGreen = 0, mealsWithoutProtein = 2, recent = emptySet()),
            )

            // when
            val suggestions = engine.suggest(input).shouldNotBeNull()

            // then
            suggestions.main.dishId shouldBe "my-dish-id-2"
            suggestions.main.reason shouldBe SuggestionReason.Protein
        }

        @Test
        fun `should leave out a dish longer than the time the user has`() {
            // given
            val input = input(
                candidates = listOf(
                    candidate(id = "my-dish-id-1", green = true, protein = true, minutes = 90),
                    candidate(id = "my-dish-id-2", green = false, protein = false, minutes = 15),
                ),
            ).copy(minutes = 20)

            // when
            val suggestions = engine.suggest(input).shouldNotBeNull()

            // then
            suggestions.main.dishId shouldBe "my-dish-id-2"
            suggestions.main.reason shouldBe SuggestionReason.Quick
        }

        @Test
        fun `should prefer a dish that uses the foods the user has`() {
            // given
            val withTuna = candidate(id = "my-dish-id-2", green = false, protein = false)
            val input = input(
                candidates = listOf(
                    candidate(id = "my-dish-id-1", green = false, protein = false),
                    withTuna.copy(
                        summary = withTuna.summary.copy(
                            ingredients = listOf(
                                DishIngredient(
                                    ingredientId = null,
                                    gramsPerPortion = null,
                                    preparation = null,
                                    text = "1 can Tuna",
                                ),
                            ),
                        ),
                    ),
                ),
            ).copy(available = listOf("thon", "tuna"))

            // when
            val suggestions = engine.suggest(input).shouldNotBeNull()

            // then
            suggestions.main.dishId shouldBe "my-dish-id-2"
        }

        @Test
        fun `should give the same suggestion for the same input`() {
            // given
            val input =
                input(candidates = (1..20).map { candidate(id = "my-dish-id-$it", green = true, protein = true) })

            // when
            val first = engine.suggest(input)
            val second = engine.suggest(input)

            // then
            second.shouldNotBeNull() shouldBeEqualToComparingFields first.shouldNotBeNull()
        }
    }

    @Nested
    inner class SuggestToBuy {
        @Test
        fun `should suggest a dish to buy first when the user has little time`() {
            // given
            val input = input(
                candidates = listOf(
                    candidate(id = "my-dish-id-1", green = false, protein = true, minutes = 20),
                    candidate(id = "my-dish-id-2", green = false, protein = true, bought = true),
                ),
                minutes = 20,
                buyOptions = listOf(BuyOption(dishId = "my-dish-id-2", placeId = "my-place-id", priceFcfa = 1500)),
            )

            // when
            val suggestions = engine.suggest(input).shouldNotBeNull()

            // then
            suggestions.main shouldBeEqualToComparingFields Suggestion(
                dishId = "my-dish-id-2",
                kind = SuggestionKind.Buy,
                reason = SuggestionReason.Quick,
                minutes = null,
                buy = BuyOption(dishId = "my-dish-id-2", placeId = "my-place-id", priceFcfa = 1500),
            )
        }

        @Test
        fun `should suggest cooking first when the user has time`() {
            // given
            val input = input(
                candidates = listOf(
                    candidate(id = "my-dish-id-1", green = false, protein = true),
                    candidate(id = "my-dish-id-2", green = false, protein = true, bought = true),
                ),
                buyOptions = listOf(BuyOption(dishId = "my-dish-id-2", placeId = "my-place-id", priceFcfa = 1500)),
            )

            // when
            val suggestions = engine.suggest(input).shouldNotBeNull()

            // then
            suggestions.main.dishId shouldBe "my-dish-id-1"
            suggestions.alternatives.map { it.kind } shouldContainExactly listOf(SuggestionKind.Buy)
        }

        @Test
        fun `should never suggest cooking a dish that is bought`() {
            // given
            val input =
                input(candidates = listOf(candidate(id = "my-dish-id", green = true, protein = true, bought = true)))

            // when
            val suggestions = engine.suggest(input)

            // then
            suggestions.shouldBeNull()
        }
    }

    /** Returns the input of 2026-12-08 for the [candidates], in a balanced week. */
    private fun input(
        candidates: List<SuggestionCandidate>,
        leftovers: List<Leftover> = emptyList(),
        exclusions: List<Exclusion> = emptyList(),
        week: WeekState = week(daysSinceGreen = 0, mealsWithoutProtein = 0, recent = emptySet()),
        minutes: Int? = null,
        buyOptions: List<BuyOption> = emptyList(),
    ) = SuggestionInput(
        date = LocalDate.parse("2026-12-08"),
        candidates = candidates,
        leftovers = leftovers,
        exclusions = exclusions,
        week = week,
        rhythm = null,
        minutes = minutes,
        cuisine = null,
        buyOptions = buyOptions,
    )

    /** Returns a week with green vegetables [daysSinceGreen] days ago and the [recent] dishes. */
    private fun week(daysSinceGreen: Int?, mealsWithoutProtein: Int, recent: Set<String>) = WeekState(
        daysSinceGreen = daysSinceGreen,
        mealsWithoutProtein = mealsWithoutProtein,
        recentDishes = recent,
        mainMeals = 0,
        mealsWithGreen = 0,
        mood = Mood.Neutral,
        remark = WeekRemark.Balanced,
    )

    /** Returns a dish [id] to cook, or [bought], of one line of « my-ingredient-id ». */
    private fun candidate(
        id: String,
        green: Boolean,
        protein: Boolean,
        minutes: Int? = null,
        bought: Boolean = false,
    ) = SuggestionCandidate(
        summary = DishSummary(
            dish = Dish(
                id = id,
                name = "my-name",
                servings = 4,
                prepMinutes = minutes,
                keepsDays = 1,
                tags = emptySet(),
                area = null,
                category = null,
                bought = bought,
                photoUrl = null,
                videoUrl = null,
                userEdited = false,
                userRemoved = false,
            ),
            source = null,
            ingredients = listOf(
                DishIngredient(
                    ingredientId = "my-ingredient-id",
                    gramsPerPortion = 100.0,
                    preparation = null,
                    text = "my-text",
                ),
            ),
        ),
        balance = MealBalance(green = green, protein = protein),
        nutritionKnown = true,
    )
}
