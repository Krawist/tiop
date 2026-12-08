package com.tiop.core.sources.wikibooks

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class WikitextRecipeParserTest {
    @Nested
    inner class ParseWikitextRecipe {
        @Test
        fun `should read the infobox of the ndole page`() {
            // given
            val wikitext = checkNotNull(javaClass.getResource("/wikibooks/ndole.wikitext")).readText()

            // when
            val recipe = parseWikitextRecipe(wikitext).shouldNotBeNull()

            // then
            recipe.servings shouldBe 5
            recipe.totalMinutes shouldBe 70
            recipe.imageFile shouldBe "Plat de Ndolè avec Plantains Tapés Frits +Poisson Frit.jpg"
        }

        @Test
        fun `should read the ingredient lines without their links`() {
            // given
            val wikitext = checkNotNull(javaClass.getResource("/wikibooks/ndole.wikitext")).readText()

            // when
            val recipe = parseWikitextRecipe(wikitext).shouldNotBeNull()

            // then
            recipe.ingredients.take(3) shouldContainExactly listOf(
                "½ pound stew beef, diced",
                "Salt",
                "2 tablespoons maggi (stock cube)",
            )
        }

        @Test
        fun `should read the steps without their references`() {
            // given
            val wikitext = checkNotNull(javaClass.getResource("/wikibooks/ndole.wikitext")).readText()

            // when
            val recipe = parseWikitextRecipe(wikitext).shouldNotBeNull()

            // then
            recipe.steps.last() shouldBe "Serve hot."
        }

        @Test
        fun `should keep only the first method of a procedure that gives several`() {
            // given
            val wikitext = checkNotNull(javaClass.getResource("/wikibooks/eru.wikitext")).readText()

            // when
            val recipe = parseWikitextRecipe(wikitext).shouldNotBeNull()

            // then
            recipe.steps.take(4) shouldContainExactly listOf(
                "Wash the meat and fish. Combine in a pot with 1 maggi cube and a pinch of salt, " +
                    "then steam for about 30 minutes.",
                "Add water leaf to the pot and cook for 3 minutes.",
                "Add eru, and stir until the mixture is soft.",
                "Serve with water fufu.",
            )
            recipe.steps.none { it.startsWith("Soak the eru leaves") } shouldBe true
        }

        @Test
        fun `should read an ingredient table with the most precise quantity of each row`() {
            // given
            val wikitext = listOf(
                "== Ingredients ==",
                "{| class=\"wikitable\"",
                "! Ingredient !! Count !! Volume !! Weight",
                "|-",
                "| [[https://en.wikibooks.org/wiki/Cookbook:Rice Rice]] || – || 4 cups || 800 g",
                "|-",
                "| [[Cookbook:Onion|Onions]] || 2 || – || –",
                "|}",
                "== Procedure ==",
                "# Cook.",
            ).joinToString("\n")

            // when
            val recipe = parseWikitextRecipe(wikitext).shouldNotBeNull()

            // then
            recipe.ingredients shouldContainExactly listOf("800 g Rice", "2 Onions")
        }

        @Test
        fun `should skip a page without procedure`() {
            // given
            val wikitext = "== Ingredients ==\n* 1 onion\n== Notes ==\nGood."

            // when
            val recipe = parseWikitextRecipe(wikitext)

            // then
            recipe.shouldBeNull()
        }
    }

    @Nested
    inner class Clean {
        @ParameterizedTest
        @CsvSource(
            delimiterString = "=>",
            quoteCharacter = '"',
            value = [
                "[[Cookbook:Beef|beef]], [[Cookbook:Dice|diced]] => beef, diced",
                "'''Ndole''' is good => Ndole is good",
                "Serve hot.<ref>{{Cite web |title=X}}</ref> => Serve hot.",
                "[[Cookbook:Salt]] => Cookbook:Salt",
            ],
        )
        fun `should take the wiki markup out`(wikitext: String, expected: String) {
            // when
            val text = clean(wikitext)

            // then
            text shouldBe expected
        }
    }
}
