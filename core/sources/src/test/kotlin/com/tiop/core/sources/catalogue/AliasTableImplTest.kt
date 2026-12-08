package com.tiop.core.sources.catalogue

import com.tiop.core.engine.normalize.AliasEntry
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class AliasTableImplTest {
    private val table = AliasTableImpl()

    @Nested
    inner class Load {
        @Test
        fun `should read every food of the table`() {
            // when
            val aliases = table.load()

            // then
            aliases.shouldNotBeEmpty()
        }

        @Test
        fun `should name a food by its Tiop identifier`() {
            // when
            val onion = table.load().firstOrNull { "onion" in it.names }.shouldNotBeNull()

            // then
            onion shouldBeEqualToComparingFields AliasEntry(
                ingredientId = "fao-04_018",
                names = onion.names,
                densityGramsPerMl = null,
                pieceGrams = 150.0,
                canGrams = null,
            )
        }

        @Test
        fun `should keep water as a line that brings no nutrient`() {
            // when
            val aliases = table.load()

            // then
            aliases.filter { it.ingredientId == null }.flatMap { it.names } shouldContain "water"
        }
    }
}
