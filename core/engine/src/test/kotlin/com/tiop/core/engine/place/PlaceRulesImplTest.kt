package com.tiop.core.engine.place

import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class PlaceRulesImplTest {
    private val rules = PlaceRulesImpl()

    @Nested
    inner class WalkingMinutes {
        @Test
        fun `should give the walk of 400 m as the crow flies`() {
            // given
            // 0.0036 degrees of latitude are about 400 m.
            val from = GeoPoint(latitude = 3.8480, longitude = 11.5021)
            val to = GeoPoint(latitude = 3.8516, longitude = 11.5021)

            // when
            val minutes = rules.walkingMinutes(from = from, to = to)

            // then
            minutes shouldBe 7
        }

        @Test
        fun `should give one minute at least`() {
            // given
            val point = GeoPoint(latitude = 3.8480, longitude = 11.5021)

            // when
            val minutes = rules.walkingMinutes(from = point, to = point)

            // then
            minutes shouldBe 1
        }
    }

    @Nested
    inner class IsOpen {
        @ParameterizedTest
        @CsvSource(
            "07:00,22:00,12:00,true",
            "07:00,22:00,23:00,false",
            "18:00,02:00,01:00,true",
            "18:00,02:00,12:00,false",
        )
        fun `should say whether the place is open`(opens: String, closes: String, time: String, open: Boolean) {
            // given
            val place = place(opensAt = LocalTime.parse(opens), closesAt = LocalTime.parse(closes))

            // when
            val found = rules.isOpen(place = place, time = LocalTime.parse(time))

            // then
            found.shouldNotBeNull() shouldBe open
        }

        @Test
        fun `should not know without hours`() {
            // when
            val found = rules.isOpen(place = place(opensAt = null, closesAt = null), time = LocalTime.NOON)

            // then
            found.shouldBeNull()
        }
    }

    @Nested
    inner class PlaceAt {
        @Test
        fun `should find the place a few steps away`() {
            // given
            val place = place(opensAt = null, closesAt = null)

            // when
            val found = rules.placeAt(
                places = listOf(place),
                position = GeoPoint(latitude = 3.8485, longitude = 11.5021),
            )

            // then
            (found?.id == "my-id").shouldBeTrue()
        }

        @Test
        fun `should find no place a street further`() {
            // given
            val place = place(opensAt = null, closesAt = null)

            // when
            val found = rules.placeAt(
                places = listOf(place),
                position = GeoPoint(latitude = 3.8520, longitude = 11.5021),
            )

            // then
            (found == null).shouldBeTrue()
        }
    }

    @Nested
    inner class PricesOf {
        @Test
        fun `should keep the last price of each dish, the latest first`() {
            // given
            val meals = listOf(
                meal(dishId = "my-dish-id-1", eatenAt = "2026-12-01T12:00:00Z", price = 1500),
                meal(dishId = "my-dish-id-1", eatenAt = "2026-12-05T12:00:00Z", price = 2000),
                meal(dishId = "my-dish-id-2", eatenAt = "2026-12-03T12:00:00Z", price = 500),
                meal(dishId = "my-dish-id-3", eatenAt = "2026-12-04T12:00:00Z", price = null),
            )

            // when
            val prices = rules.pricesOf(meals = meals, zone = ZoneOffset.UTC)

            // then
            prices shouldContainExactly listOf(
                DishPrice(dishId = "my-dish-id-1", priceFcfa = 2000, date = LocalDate.parse("2026-12-05")),
                DishPrice(dishId = "my-dish-id-2", priceFcfa = 500, date = LocalDate.parse("2026-12-03")),
            )
            prices.any { it.dishId == "my-dish-id-3" }.shouldBeFalse()
        }
    }

    /** Returns the place « my-id » in Yaoundé, open from [opensAt] to [closesAt]. */
    private fun place(opensAt: LocalTime?, closesAt: LocalTime?) = Place(
        id = "my-id",
        name = "my-name",
        position = GeoPoint(latitude = 3.8480, longitude = 11.5021),
        opensAt = opensAt,
        closesAt = closesAt,
        toTry = false,
    )

    /** Returns the dish [dishId] bought at [eatenAt] for [price]. */
    private fun meal(dishId: String, eatenAt: String, price: Int?) = MealLog(
        id = "my-id-$eatenAt",
        dishId = dishId,
        eatenAt = Instant.parse(eatenAt),
        portions = 1.0,
        origin = MealOrigin.Bought,
        cookedBy = null,
        placeId = "my-place-id",
        priceFcfa = price,
        photoUri = null,
        healthRecordId = "my-health-record-id",
        healthSentAt = null,
    )
}
