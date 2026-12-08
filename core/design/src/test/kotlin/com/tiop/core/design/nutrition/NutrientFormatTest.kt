package com.tiop.core.design.nutrition

import com.tiop.core.engine.model.NutrientZone
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.util.Locale
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class NutrientFormatTest {
    @Nested
    inner class FormatAmount {
        @ParameterizedTest
        @CsvSource("6.2, '6,2'", "6.0, '6'", "9.96, '10'", "78.4, '78'", "10.6, '11'")
        fun `should keep one decimal below ten only`(amount: Double, expected: String) {
            // when
            val text = formatAmount(amount = amount, locale = Locale.FRENCH)

            // then
            text shouldBe expected
        }

        @Test
        fun `should group the thousands as the locale does`() {
            // when
            val text = formatAmount(amount = 2280.0, locale = Locale.FRENCH)

            // then
            text shouldBe "2 280"
        }
    }

    @Nested
    inner class BarFractionsOf {
        @Test
        fun `should end the bar past the maximum when the zone has both bounds`() {
            // when
            val fractions = barFractions(amount = 60.0, zone = NutrientZone(min = 30.0, max = 100.0), limit = false)

            // then
            fractions.shouldNotBeNull()
            fractions.zoneStart shouldBe 0.25f
            fractions.zoneEnd shouldBe (100f / 120f)
            fractions.fill shouldBe 0.5f
        }

        @Test
        fun `should end the bar past the minimum when the zone has no maximum`() {
            // when
            val fractions = barFractions(amount = 90.0, zone = NutrientZone(min = 100.0, max = null), limit = false)

            // then
            fractions.shouldNotBeNull()
            fractions.zoneStart shouldBe (100f / 180f)
            fractions.zoneEnd shouldBe 1f
            fractions.fill shouldBe 0.5f
        }

        @Test
        fun `should start the zone at zero for a nutrient to limit`() {
            // when
            val fractions = barFractions(amount = 3.0, zone = NutrientZone(min = 2.0, max = 5.0), limit = true)

            // then
            fractions.shouldNotBeNull().zoneStart shouldBe 0f
        }

        @Test
        fun `should fill the whole bar when the amount exceeds the scale`() {
            // when
            val fractions = barFractions(amount = 500.0, zone = NutrientZone(min = 30.0, max = 100.0), limit = false)

            // then
            fractions.shouldNotBeNull().fill shouldBe 1f
        }

        @Test
        fun `should leave the bar empty when the amount is unknown`() {
            // when
            val fractions = barFractions(amount = null, zone = NutrientZone(min = 30.0, max = 100.0), limit = false)

            // then
            fractions.shouldNotBeNull().fill shouldBe 0f
        }

        @Test
        fun `should draw no bar when the zone has no bound`() {
            // when
            val fractions = barFractions(amount = 60.0, zone = NutrientZone(min = null, max = null), limit = false)

            // then
            fractions.shouldBeNull()
        }
    }
}
