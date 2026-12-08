package com.tiop.core.engine.health

import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Nutrient
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.shouldBe
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class MealRecordRulesImplTest {
    private val rules = MealRecordRulesImpl()

    @Nested
    inner class RecordOf {
        @Test
        fun `should send the known nutrients only, at the meal's time`() {
            // given
            // Yaoundé is one hour ahead of UTC.
            val meal = meal(eatenAt = "2026-12-08T12:30:00Z", origin = MealOrigin.Cooked)

            // when
            val record = rules.recordOf(
                meal = meal,
                name = "Ndolè",
                amounts = mapOf(Nutrient.Energy to 780.0, Nutrient.Iron to null),
                zone = ZoneId.of("Africa/Douala"),
                version = 42,
            )

            // then
            record shouldBeEqualToComparingFields MealRecord(
                clientRecordId = "my-health-record-id",
                version = 42,
                name = "Ndolè",
                eatenAt = Instant.parse("2026-12-08T12:30:00Z"),
                offset = ZoneOffset.ofHours(1),
                mealType = MealType.Lunch,
                amounts = mapOf(Nutrient.Energy to 780.0),
            )
        }

        @ParameterizedTest
        @CsvSource(
            "2026-12-08T07:00:00Z,Breakfast",
            "2026-12-08T14:00:00Z,Lunch",
            "2026-12-08T19:00:00Z,Dinner",
            "2026-12-08T23:00:00Z,Snack",
        )
        fun `should file the meal by the time it was eaten`(eatenAt: String, type: MealType) {
            // when
            val record = rules.recordOf(
                meal = meal(eatenAt = eatenAt, origin = MealOrigin.Cooked),
                name = "my-name",
                amounts = emptyMap(),
                zone = ZoneOffset.UTC,
                version = 1,
            )

            // then
            record.mealType shouldBe type
        }

        @Test
        fun `should file a snack as a snack, whatever the time`() {
            // when
            val record = rules.recordOf(
                meal = meal(eatenAt = "2026-12-08T13:00:00Z", origin = MealOrigin.Snack),
                name = "my-name",
                amounts = emptyMap(),
                zone = ZoneOffset.UTC,
                version = 1,
            )

            // then
            record.mealType shouldBe MealType.Snack
        }
    }

    /** Returns a meal of [origin] eaten at [eatenAt]. */
    private fun meal(eatenAt: String, origin: MealOrigin) = MealLog(
        id = "my-id",
        dishId = "my-dish-id",
        eatenAt = Instant.parse(eatenAt),
        portions = 1.0,
        origin = origin,
        cookedBy = null,
        placeId = null,
        priceFcfa = null,
        photoUri = null,
        healthRecordId = "my-health-record-id",
        healthSentAt = null,
    )
}
