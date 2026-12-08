package com.tiop.core.data.share

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.meal.PortionRulesImpl
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.engine.normalize.LineScalerImpl
import com.tiop.core.engine.normalize.ScaledLine
import com.tiop.core.engine.share.Menu
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class MenuReaderImplTest {
    private val dishes = FakeDishRepository()
    private val preferences = FakeUserPreferencesRepository()
    private val reader = MenuReaderImpl(
        dishes = dishes,
        preferences = preferences,
        portions = PortionRulesImpl(),
        scaler = LineScalerImpl(),
    )

    @Nested
    inner class MenuOf {
        @Test
        fun `should scale the lines for the household and the days`() = runTest {
            // given
            preferences.householdSize.value = 2
            preferences.mealsPerDay.value = 3
            dishes.saveRecipe(
                Recipe(
                    dish = Dish(
                        id = "my-dish-id",
                        name = "Ndolé",
                        servings = 4,
                        prepMinutes = null,
                        keepsDays = 2,
                        tags = emptySet(),
                        area = null,
                        category = null,
                        bought = false,
                        photoUrl = null,
                        videoUrl = null,
                        userEdited = false,
                        userRemoved = false,
                    ),
                    ingredients = listOf(
                        DishIngredient(
                            ingredientId = null,
                            gramsPerPortion = null,
                            preparation = null,
                            text = "400 g de bœuf",
                        ),
                    ),
                    steps = listOf(DishStep(text = "Cuire le bœuf.", durationSeconds = null)),
                    origins = listOf(
                        RecipeOrigin(
                            source = "my-source",
                            externalId = "my-external-id",
                            url = "my-url",
                            licence = null,
                            attribution = "my-attribution",
                            revision = null,
                        ),
                    ),
                ),
            )

            // when
            val menu = reader.menuOf(dishId = "my-dish-id", days = 2)

            // then
            menu.shouldNotBeNull() shouldBeEqualToComparingFields Menu(
                dishName = "Ndolé",
                people = 2,
                days = 2,
                lines = listOf(ScaledLine(name = "Bœuf", amount = "400 g")),
                steps = listOf("Cuire le bœuf."),
                link = "my-url",
            )
        }
    }
}
