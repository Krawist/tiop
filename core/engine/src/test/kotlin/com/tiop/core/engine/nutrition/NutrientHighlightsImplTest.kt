package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class NutrientHighlightsImplTest {
    private val highlights = NutrientHighlightsImpl()

    @Nested
    inner class HighlightsOf {
        @Test
        fun `should give what the dish brings well, then what it lacks`() {
            // given
            val nutrition = PortionNutrition(
                amounts = emptyMap(),
                zones = emptyMap(),
                statuses = mapOf(
                    Nutrient.Fibre to NutrientStatus.NotEnough,
                    Nutrient.Protein to NutrientStatus.Good,
                    Nutrient.Iron to NutrientStatus.Good,
                ),
            )

            // when
            val found = highlights.highlightsOf(nutrition)

            // then
            found shouldContainExactly listOf(
                NutrientHighlight(nutrient = Nutrient.Protein, status = NutrientStatus.Good),
                NutrientHighlight(nutrient = Nutrient.Fibre, status = NutrientStatus.NotEnough),
            )
        }

        @Test
        fun `should name an excess before a lack`() {
            // given
            val nutrition = PortionNutrition(
                amounts = emptyMap(),
                zones = emptyMap(),
                statuses = mapOf(Nutrient.Fibre to NutrientStatus.NotEnough, Nutrient.Salt to NutrientStatus.Excess),
            )

            // when
            val found = highlights.highlightsOf(nutrition)

            // then
            found shouldContainExactly
                listOf(NutrientHighlight(nutrient = Nutrient.Salt, status = NutrientStatus.Excess))
        }

        @Test
        fun `should give nothing when no status is known`() {
            // given
            val nutrition = PortionNutrition(
                amounts = emptyMap(),
                zones = emptyMap(),
                statuses = mapOf(Nutrient.Protein to null),
            )

            // when
            val found = highlights.highlightsOf(nutrition)

            // then
            found.shouldBeEmpty()
        }
    }
}
