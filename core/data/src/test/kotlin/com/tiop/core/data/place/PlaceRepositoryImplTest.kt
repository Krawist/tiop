package com.tiop.core.data.place

import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.Place
import io.kotest.matchers.collections.shouldContainExactly
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class PlaceRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: PlaceRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = PlaceRepositoryImpl(database.placeDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Save {
        @Test
        fun `should keep the place with its hours`() = runTest {
            // given
            val place = Place(
                id = "my-id",
                name = "my-name",
                position = GeoPoint(latitude = 3.848, longitude = 11.502),
                opensAt = LocalTime.of(18, 0),
                closesAt = LocalTime.of(2, 30),
                toTry = false,
            )

            // when
            repository.save(place)

            // then
            repository.places.first() shouldContainExactly listOf(place)
        }

        @Test
        fun `should replace the place of the same identifier`() = runTest {
            // given
            val place = Place(
                id = "my-id",
                name = "my-name-1",
                position = GeoPoint(latitude = 3.848, longitude = 11.502),
                opensAt = null,
                closesAt = null,
                toTry = false,
            )
            repository.save(place)

            // when
            repository.save(place.copy(name = "my-name-2"))

            // then
            repository.places.first().map { it.name } shouldContainExactly listOf("my-name-2")
        }
    }
}
