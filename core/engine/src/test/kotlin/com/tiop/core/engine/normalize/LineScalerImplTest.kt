package com.tiop.core.engine.normalize

import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class LineScalerImplTest {
    private val scaler = LineScalerImpl()

    @Nested
    inner class Scale {
        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            value = [
                "2 pounds cocoyam leaves => 0.25 => ½ pound",
                "2 cans tuna => 0.5 => 1 can",
                "1 cup rice => 3 => 3 cups",
                "1 pinch salt => 4 => 4 pinches",
                "2 cuillères à soupe d'huile => 0.5 => 1 cuillère à soupe",
                "2 onions, chopped => 0.25 => ½",
                "1 can tuna => 1 => 1 can",
                "3 tablespoons palm oil => 0.5 => 1 ½ tablespoons",
                "1 cup rice => 0.33 => ⅓ cup",
                "40 carrots => 0.5 => 20",
                "1 pinch salt => 0.1 => ¼ pinch",
            ],
        )
        fun `should give the quantity in the recipe's unit, as a cook reads it`(
            text: String,
            factor: Double,
            amount: String,
        ) {
            // when
            val line = scaler.scale(text = text, factor = factor)

            // then
            line.amount shouldBe amount
        }

        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            value = ["500 g rice => 0.25 => 125 g", "800 g beef => 0.3 => 240 g", "30 g butter => 0.25 => 8 g"],
        )
        fun `should round grams to 5, or to 1 below 20 g`(text: String, factor: Double, amount: String) {
            // when
            val line = scaler.scale(text = text, factor = factor)

            // then
            line.amount shouldBe amount
        }

        @Test
        fun `should keep the words after the ingredient and start with a capital`() {
            // when
            val line = scaler.scale(text = "2 onions, finely chopped", factor = 1.0)

            // then
            line shouldBeEqualToComparingFields ScaledLine(name = "Onions, finely chopped", amount = "2")
        }

        @Test
        fun `should give no amount to a line without quantity`() {
            // when
            val line = scaler.scale(text = "Salt to taste", factor = 2.0)

            // then
            line.amount.shouldBeNull()
        }
    }
}
