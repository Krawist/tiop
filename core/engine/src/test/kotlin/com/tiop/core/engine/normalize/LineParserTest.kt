package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Preparation
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class LineParserTest {
    @Nested
    inner class ParseLine {
        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            quoteCharacter = '"',
            value = [
                "200 g rice => 200 => g => rice",
                "1 ½ cups rice, washed => 1.5 => cup => rice",
                "1½ cup flour => 1.5 => cup => flour",
                "3/4 cup soy sauce => 0.75 => cup => soy sauce",
                "1 1/2 tbsp sugar => 1.5 => tablespoon => sugar",
                "2–3 tomatoes => 2.5 => => tomatoes",
                "2 to 4 cloves garlic => 3 => clove => garlic",
                "1,5 kg de poulet => 1.5 => kg => poulet",
                "2 cuillères à soupe d'huile => 2 => tablespoon => huile",
                "1 can tuna => 1 => can => tuna",
                "3 large onions, sliced => 3 => => large onions",
                "½ pound stew beef, diced => 0.5 => lb => stew beef",
                "handful parsley => 1 => handful => parsley",
                "2 tblsp olive oil => 2 => tablespoon => olive oil",
                "3 sprigs thyme => 3 => sprig => thyme",
                "juice of 1/2 lemon => 0.5 => => lemon juice",
                "zest of 1 lime => 1 => => lime zest",
                "Une pincée de poivre => 1 => pinch => poivre",
                "Environ 2 tasses d'eau tiède => 2 => cup => eau tiède",
                "a pinch of salt => 1 => pinch => salt",
            ],
        )
        fun `should read the quantity, the unit and the ingredient`(
            text: String,
            quantity: Double,
            unit: String?,
            name: String,
        ) {
            // when
            val line = parseLine(text)

            // then
            line.quantity.shouldNotBeNull() shouldBe (quantity plusOrMinus 0.001)
            line.unit?.names?.first() shouldBe unit
            line.name shouldBe name
        }

        @Test
        fun `should read no quantity for a seasoning to taste`() {
            // when
            val line = parseLine("Salt to taste")

            // then
            line.quantity.shouldBeNull()
            line.optional.shouldBeTrue()
        }

        @Test
        fun `should read an optional ingredient from its note`() {
            // when
            val line = parseLine("½ pound stockfish (optional)")

            // then
            line.optional.shouldBeTrue()
            line.name shouldBe "stockfish"
        }

        @Test
        fun `should read oil for frying, whatever the place of the words`() {
            // when
            val line = parseLine("for frying vegetable oil")

            // then
            line.forFrying.shouldBeTrue()
            line.name shouldBe "vegetable oil"
        }

        @Test
        fun `should read what is only to serve as optional`() {
            // when
            val line = parseLine("to serve rice")

            // then
            line.optional.shouldBeTrue()
            line.name shouldBe "rice"
        }

        @Test
        fun `should not take an elided article for a litre`() {
            // when
            val line = parseLine("l'huile de palme")

            // then
            line.unit.shouldBeNull()
            line.quantity.shouldBeNull()
        }

        @Test
        fun `should not take the first letter of an ingredient for a unit`() {
            // when
            val line = parseLine("2 large eggs")

            // then
            line.unit.shouldBeNull()
            line.optional.shouldBeFalse()
        }

        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            value = ["1 onion, chopped raw => Raw", "200 g chicken, cooked => Cooked", "1 tomate crue => Raw"],
        )
        fun `should read the preparation`(text: String, preparation: Preparation) {
            // when
            val line = parseLine(text)

            // then
            line.preparation shouldBe preparation
        }
    }
}
