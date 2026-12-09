package com.tiop.core.engine.text

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeText
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class RecipeLanguageTest {
    @Nested
    inner class InLanguage {
        @Test
        fun `should show the recipe in the language asked`() {
            // given
            val recipe = recipe(language = "en", texts = listOf(french()))

            // when
            val shown = recipe.inLanguage("fr")

            // then
            shown shouldBeEqualToComparingFields Recipe(
                dish = dish(name = "Poulet DG", language = "fr"),
                ingredients = listOf(line("1 poulet")),
                steps = listOf(DishStep(text = "Fais dorer le poulet.", durationSeconds = 600)),
                origins = emptyList(),
                texts = listOf(
                    RecipeText(
                        language = "en",
                        name = "Chicken DG",
                        lines = listOf("1 chicken"),
                        steps = listOf("Brown the chicken."),
                    ),
                ),
            )
        }

        @Test
        fun `should give back the recipe as it was once shown in its own language again`() {
            // given
            val recipe = recipe(language = "en", texts = listOf(french()))

            // when
            val back = recipe.inLanguage("fr").inLanguage("en")

            // then
            back shouldBeEqualToComparingFields recipe
        }

        @Test
        fun `should keep a recipe already in the language asked`() {
            // given
            val recipe = recipe(language = "fr", texts = listOf(french()))

            // when
            val shown = recipe.inLanguage("fr")

            // then
            shown shouldBeEqualToComparingFields recipe
        }

        @Test
        fun `should keep a recipe whose own language is unknown`() {
            // given
            val recipe = recipe(language = null, texts = listOf(french()))

            // when
            val shown = recipe.inLanguage("fr")

            // then
            shown shouldBeEqualToComparingFields recipe
        }

        @Test
        fun `should keep a recipe whose text misses a line`() {
            // given
            val recipe = recipe(language = "en", texts = listOf(french().copy(lines = emptyList())))

            // when
            val shown = recipe.inLanguage("fr")

            // then
            shown shouldBeEqualToComparingFields recipe
        }
    }

    private fun recipe(language: String?, texts: List<RecipeText>) = Recipe(
        dish = dish(name = "Chicken DG", language = language),
        ingredients = listOf(line("1 chicken")),
        steps = listOf(DishStep(text = "Brown the chicken.", durationSeconds = 600)),
        origins = emptyList(),
        texts = texts,
    )

    private fun french() = RecipeText(
        language = "fr",
        name = "Poulet DG",
        lines = listOf("1 poulet"),
        steps = listOf("Fais dorer le poulet."),
    )

    private fun line(text: String) = DishIngredient(
        ingredientId = "my-ingredient-id",
        gramsPerPortion = 200.0,
        preparation = null,
        text = text,
    )

    private fun dish(name: String, language: String?) = Dish(
        id = "my-dish-id",
        name = name,
        servings = 4,
        prepMinutes = 60,
        keepsDays = 2,
        tags = emptySet(),
        area = null,
        category = null,
        bought = false,
        photoUrl = null,
        videoUrl = null,
        userEdited = false,
        userRemoved = false,
        language = language,
    )
}
