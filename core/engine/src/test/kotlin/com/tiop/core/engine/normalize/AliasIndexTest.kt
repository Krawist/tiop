package com.tiop.core.engine.normalize

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class AliasIndexTest {
    private val index = AliasIndex(
        listOf(
            AliasEntry(
                ingredientId = "my-id-1",
                names = listOf("onion", "red onion", "oignon"),
                densityGramsPerMl = null,
                pieceGrams = 150.0,
                canGrams = null,
            ),
            AliasEntry(
                ingredientId = "my-id-2",
                names = listOf("bitter leaf", "ndolé"),
                densityGramsPerMl = null,
                pieceGrams = null,
                canGrams = null,
            ),
        ),
    )

    @Nested
    inner class Find {
        @ParameterizedTest
        @CsvSource(
            "onions, my-id-1, 1.0",
            "Red Onion, my-id-1, 1.0",
            "large red onions, my-id-1, 0.7",
            "Ndole, my-id-2, 1.0",
            "bitter leaf, my-id-2, 1.0",
        )
        fun `should find an ingredient whatever its case, accents, plural or extra words`(
            name: String,
            id: String,
            confidence: Double,
        ) {
            // when
            val found = index.find(name).shouldNotBeNull()

            // then
            found.first.ingredientId shouldBe id
            found.second shouldBe confidence
        }

        @Test
        fun `should find nothing for an unknown ingredient`() {
            // when
            val found = index.find("dragon fruit")

            // then
            found.shouldBeNull()
        }
    }
}
