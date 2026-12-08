package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.week.BalanceRulesImpl
import com.tiop.core.engine.week.MealBalance
import com.tiop.core.engine.week.RhythmRulesImpl
import com.tiop.core.engine.week.WeekJudgeImpl
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class WeekReviewImplTest {
    private val meals = FakeMealRepository()
    private val dishes = FakeDishRepository()
    private val ingredients = FakeIngredientRepository()
    private val review = WeekReviewImpl(
        meals = meals,
        dishes = dishes,
        ingredients = ingredients,
        answers = FakeMorningAnswerRepository(),
        judges = WeekJudges(balance = BalanceRulesImpl(), week = WeekJudgeImpl(), rhythm = RhythmRulesImpl()),
        clock = Clock.fixed(Instant.parse("2026-12-08T18:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class JudgedMeals {
        @Test
        fun `should judge each meal from the ingredients of its dish`() = runTest {
            // given
            ingredients.save(
                listOf(
                    Ingredient(
                        id = "my-ingredient-id",
                        name = "my-name",
                        category = IngredientCategory.LeafyGreen,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = null,
                    ),
                ),
            )
            dishes.saveRecipe(
                recipe(id = "my-dish-id").copy(
                    ingredients = listOf(
                        DishIngredient(
                            ingredientId = "my-ingredient-id",
                            gramsPerPortion = 100.0,
                            preparation = null,
                            text = "my-text",
                        ),
                    ),
                ),
            )
            meals.save(
                MealLog(
                    id = "my-id",
                    dishId = "my-dish-id",
                    eatenAt = Instant.parse("2026-12-08T13:00:00Z"),
                    portions = 1.0,
                    origin = MealOrigin.Cooked,
                    cookedBy = null,
                    placeId = null,
                    priceFcfa = null,
                    photoUri = null,
                    healthRecordId = "my-health-record-id",
                    healthSentAt = null,
                ),
            )

            // when
            val judged = review.judgedMeals(days = 7).first()

            // then
            judged.map { it.balance } shouldContainExactly listOf(MealBalance(green = true, protein = false))
            review.state.first().daysSinceGreen shouldBe 0
        }
    }
}
