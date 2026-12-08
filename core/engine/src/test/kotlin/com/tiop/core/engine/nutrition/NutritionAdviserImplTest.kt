package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class NutritionAdviserImplTest {
    private val adviser = NutritionAdviserImpl()

    @Nested
    inner class AdviceOf {
        @Test
        fun `should name first the nutrient the most above its zone`() {
            // given
            val nutrition = PortionNutrition(
                amounts = mapOf(Nutrient.Salt to 10.0, Nutrient.Fat to 110.0),
                zones = mapOf(
                    Nutrient.Salt to NutrientZone(min = null, max = 5.0),
                    Nutrient.Fat to NutrientZone(min = 56.0, max = 97.0),
                ),
                statuses = mapOf(
                    Nutrient.Salt to NutrientStatus.Excess,
                    Nutrient.Fat to NutrientStatus.Excess,
                    Nutrient.Protein to NutrientStatus.NotEnough,
                ),
            )

            // when
            val advice = adviser.adviceOf(nutrition)

            // then
            advice shouldBe NutritionAdvice.Excess(Nutrient.Salt)
        }

        @Test
        fun `should name a missing essential before a low mineral`() {
            // given
            val nutrition = PortionNutrition(
                amounts = emptyMap(),
                zones = emptyMap(),
                statuses = mapOf(
                    Nutrient.Iron to NutrientStatus.NotEnough,
                    Nutrient.Protein to NutrientStatus.NotEnough,
                ),
            )

            // when
            val advice = adviser.adviceOf(nutrition)

            // then
            advice shouldBe NutritionAdvice.MissingEssential(Nutrient.Protein)
        }

        @Test
        fun `should name a low mineral when the essentials are good`() {
            // given
            val nutrition = PortionNutrition(
                amounts = emptyMap(),
                zones = emptyMap(),
                statuses = mapOf(Nutrient.Energy to NutrientStatus.Good, Nutrient.Calcium to NutrientStatus.NotEnough),
            )

            // when
            val advice = adviser.adviceOf(nutrition)

            // then
            advice shouldBe NutritionAdvice.LowDetail(Nutrient.Calcium)
        }

        @Test
        fun `should say nothing without any status`() {
            // when
            val advice = adviser.adviceOf(
                PortionNutrition(amounts = emptyMap(), zones = emptyMap(), statuses = emptyMap()),
            )

            // then
            advice shouldBe NutritionAdvice.Unknown
        }
    }
}
