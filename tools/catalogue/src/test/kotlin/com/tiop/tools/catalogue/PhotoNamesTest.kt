package com.tiop.tools.catalogue

import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Test

internal class PhotoNamesTest {
    @Test
    fun `should search the name without what is in parentheses, then the other names`() {
        // when
        val names = photoNamesOf(
            name = "Tamina (Semolina Honey Dessert)",
            others = listOf("my-other-name"),
            areas = setOf("Algerian"),
        )

        // then
        names shouldContainExactly listOf("Tamina", "my-other-name")
    }

    @Test
    fun `should search the name without its area when two words are left`() {
        // when
        val names = photoNamesOf(
            name = "Liberian Jollof Rice",
            others = emptyList(),
            areas = setOf("Liberian", "South African"),
        )

        // then
        names shouldContainExactly listOf("Liberian Jollof Rice", "Jollof Rice")
    }

    @Test
    fun `should not search a single word left once the area is taken out`() {
        // when
        val names = photoNamesOf(name = "Chadian Salad", others = emptyList(), areas = setOf("Chadian"))

        // then
        names shouldContainExactly listOf("Chadian Salad")
    }
}
