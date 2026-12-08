package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class NutrientStatusesImplTest {
    private val statuses = NutrientStatusesImpl()

    @Nested
    inner class StatusOf {
        @ParameterizedTest
        @CsvSource(
            "78, NotEnough",
            "86, Good",
            "120, Good",
            "158, Good",
            "170, Excess",
        )
        fun `should compare the amount with both bounds of the zone`(amount: Double, expected: NutrientStatus) {
            // when
            val status = statuses.statusOf(
                nutrient = Nutrient.Protein,
                amount = amount,
                zone = NutrientZone(min = 86.0, max = 158.0),
            )

            // then
            status shouldBe expected
        }

        @ParameterizedTest
        @CsvSource("0, Good", "5, Good", "6.2, Excess")
        fun `should never find too little of a nutrient to limit`(amount: Double, expected: NutrientStatus) {
            // when
            val status = statuses.statusOf(
                nutrient = Nutrient.Salt,
                amount = amount,
                zone = NutrientZone(min = 2.0, max = 5.0),
            )

            // then
            status shouldBe expected
        }

        @Test
        fun `should find any amount above the minimum good when there is no maximum`() {
            // when
            val status = statuses.statusOf(
                nutrient = Nutrient.Potassium,
                amount = 9_000.0,
                zone = NutrientZone(min = 3_400.0, max = null),
            )

            // then
            status shouldBe NutrientStatus.Good
        }

        @Test
        fun `should give no status to an unknown amount`() {
            // when
            val status = statuses.statusOf(
                nutrient = Nutrient.Protein,
                amount = null,
                zone = NutrientZone(min = 86.0, max = 158.0),
            )

            // then
            status.shouldBeNull()
        }

        @Test
        fun `should give no status without a zone`() {
            // when
            val status = statuses.statusOf(nutrient = Nutrient.Protein, amount = 78.0, zone = null)

            // then
            status.shouldBeNull()
        }
    }
}
