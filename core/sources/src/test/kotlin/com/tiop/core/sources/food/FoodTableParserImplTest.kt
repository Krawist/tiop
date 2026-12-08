package com.tiop.core.sources.food

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class FoodTableParserImplTest {
    private val parser = FoodTableParserImpl()

    @Nested
    inner class Parse {
        @Test
        fun `should name a food after its table and keep its weights`() {
            // given
            val text = """{"version":1,"id":"usda","source":"my-source","foods":[""" +
                """{"code":"169251","name":"Mushrooms, white, raw","englishName":"Mushrooms, white, raw",""" +
                """"category":"Vegetable","energyKcal":22.0,"density":0.296,"pieceGrams":18.0}]}"""

            // when
            val table = parser.parse(text)

            // then
            table.ingredients.single() shouldBeEqualToComparingFields Ingredient(
                id = "usda-169251",
                name = "Mushrooms, white, raw",
                category = IngredientCategory.Vegetable,
                nutrients = mapOf(Nutrient.Energy to 22.0),
                sugars = null,
                addedSugar = false,
                densityGramsPerMl = 0.296,
                pieceGrams = 18.0,
                source = IngredientSource.Usda,
                sourceCode = "169251",
            )
        }
    }
}
