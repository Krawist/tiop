package com.tiop.core.data.recognize

import com.tiop.core.data.meal.FakeMealLogger
import com.tiop.core.data.meal.MealGuess
import com.tiop.core.engine.recognize.GuessConfidence
import com.tiop.core.engine.recognize.PhotoGuess
import com.tiop.core.engine.recognize.PhotoRulesImpl
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class MealRecognizerImplTest {
    private val asked = mutableListOf<Map<String, String>>()
    private var key = true
    private val logger = FakeMealLogger()
    private val recognizer = MealRecognizerImpl(
        photos = object : MealPhotos {
            override suspend fun save(photo: ByteArray): String = "my-photo"

            override suspend fun examples(): List<Pair<String, Long>> = listOf("my-dish-id-1" to 0b1010L)

            override fun hashOf(photo: ByteArray): Long = photo.first().toLong()
        },
        rules = PhotoRulesImpl(),
        picker = object : DishPicker {
            override suspend fun canPick(): Boolean = key

            override suspend fun pick(
                photo: ByteArray,
                candidates: Map<String, String>,
                recent: List<String>,
            ): PhotoGuess {
                asked += candidates
                return PhotoGuess(dishId = "my-dish-id-2", confidence = GuessConfidence.Medium, alternativeId = null)
            }
        },
        logger = logger,
    )

    @Nested
    inner class Recognize {
        @Test
        fun `should take the dish of the user's own photo first, without the model`() = runTest {
            // when
            val guess = recognizer.recognize(byteArrayOf(0b1010))

            // then
            guess shouldBeEqualToComparingFields
                PhotoGuess(dishId = "my-dish-id-1", confidence = GuessConfidence.High, alternativeId = null)
            asked.shouldBeEmpty()
        }

        @Test
        fun `should ask the model among the likely dishes otherwise`() = runTest {
            // given
            logger.guessed = listOf(MealGuess(dishId = "my-dish-id-2", name = "Eru", leftover = false))

            // when
            val guess = recognizer.recognize(byteArrayOf(-1))

            // then
            guess shouldBeEqualToComparingFields
                PhotoGuess(dishId = "my-dish-id-2", confidence = GuessConfidence.Medium, alternativeId = null)
            asked shouldContainExactly listOf(mapOf("my-dish-id-2" to "Eru"))
        }
    }
}
