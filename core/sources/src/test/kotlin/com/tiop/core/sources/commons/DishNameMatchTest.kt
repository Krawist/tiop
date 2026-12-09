package com.tiop.core.sources.commons

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class DishNameMatchTest {
    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "File:Jollof_rice_with_chicken.jpg|Jollof Rice",
            "File:Ndole camerounais.jpg|Ndolé Camerounais",
            "File:Sauce arachide poulet.jpg|Sauce d'arachide au poulet",
            "File:Fried plantains.jpg|Fried Plantain",
            "File:Achu and Yellow Soup.jpg|Achu yellow soup",
        ],
    )
    fun `should find the words of the name in the title, without case, accents nor small words`(
        title: String,
        name: String,
    ) {
        // when
        val shows = showsDish(title = title, description = "", name = name)

        // then
        shows.shouldBeTrue()
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "File:Jollof rice.jpg|Liberian Jollof Rice",
            "File:Salmon with sweet potato pancake and greens.jpg|Potato Greens",
            "File:Sauce.jpg|Sauce d'arachide au poulet",
            "File:Anything.jpg|de la",
        ],
    )
    fun `should not take a title missing a word of the name or holding them apart`(title: String, name: String) {
        // when
        val shows = showsDish(title = title, description = "", name = name)

        // then
        shows.shouldBeFalse()
    }

    @Test
    fun `should find the words of the name in the description`() {
        // when
        val shows = showsDish(title = "File:IMG_0042.jpg", description = "A plate of jollof rice", name = "Jollof Rice")

        // then
        shows.shouldBeTrue()
    }

    @Test
    fun `should take a name of one word when the photo shows food`() {
        // when
        val shows = showsDish(title = "File:Water fufu and Eru.jpg", description = "", name = "Eru")

        // then
        shows.shouldBeTrue()
    }

    @Test
    fun `should not take a name of one word when nothing says the photo shows food`() {
        // when
        val shows = showsDish(title = "File:Kyoto Sanga shorts.png", description = "Kit of the team", name = "Sanga")

        // then
        shows.shouldBeFalse()
    }
}
