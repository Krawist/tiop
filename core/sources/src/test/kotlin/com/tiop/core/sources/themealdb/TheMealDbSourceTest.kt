package com.tiop.core.sources.themealdb

import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.sources.http.FakeHttpGetter
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class TheMealDbSourceTest {
    @Nested
    inner class Fetch {
        @Test
        fun `should read a meal as a recipe`() = runTest {
            // given
            val http = FakeHttpGetter(
                mapOf(
                    "https://www.themealdb.com/api/json/v1/1/lookup.php?i=52772" to """
                        {"meals":[{"idMeal":"52772","strMeal":"Teriyaki Chicken Casserole","strCategory":"Chicken",
                        "strArea":"Japanese","strInstructions":"STEP 1\r\nPreheat oven to 350.\r\n\r\nSTEP 2\r\nCombine soy sauce.",
                        "strMealThumb":"https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg","strTags":"Meat,Casserole",
                        "strYoutube":"https://www.youtube.com/watch?v=4aZr5hZXP_s","strIngredient1":"soy sauce","strMeasure1":"3/4 cup",
                        "strIngredient2":"water","strMeasure2":"1/2 cup","strIngredient3":"","strMeasure3":" ","strIngredient4":null,
                        "strMeasure4":null,"strSource":null}]}
                    """.trimIndent(),
                ),
            )
            val source = TheMealDbSource(http)

            // when
            val recipe = source.fetch("52772")

            // then
            recipe.shouldNotBeNull() shouldBeEqualToComparingFields RawRecipe(
                source = "themealdb",
                externalId = "52772",
                url = "https://www.themealdb.com/meal/52772",
                name = "Teriyaki Chicken Casserole",
                servings = null,
                totalMinutes = null,
                ingredients = listOf(
                    RawIngredient(text = "3/4 cup soy sauce", name = "soy sauce", measure = "3/4 cup"),
                    RawIngredient(text = "1/2 cup water", name = "water", measure = "1/2 cup"),
                ),
                steps = listOf("Preheat oven to 350.", "Combine soy sauce."),
                area = "Japanese",
                category = "Chicken",
                tags = setOf("Meat", "Casserole"),
                photoUrl = "https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg",
                videoUrl = "https://www.youtube.com/watch?v=4aZr5hZXP_s",
                licence = null,
                attribution = "TheMealDB",
                revision = null,
                language = "en",
            )
        }

        @Test
        fun `should give nothing for an unknown meal`() = runTest {
            // given
            val http = FakeHttpGetter(
                mapOf(
                    "https://www.themealdb.com/api/json/v1/1/lookup.php?i=1" to """{"meals":null}""",
                ),
            )
            val source = TheMealDbSource(http)

            // when
            val recipe = source.fetch("1")

            // then
            recipe.shouldBeNull()
        }

        @Test
        fun `should keep the source address when the meal has one`() = runTest {
            // given
            val http = FakeHttpGetter(
                mapOf(
                    "https://www.themealdb.com/api/json/v1/1/lookup.php?i=2" to
                        """{"meals":[{"idMeal":"2","strMeal":"Jollof","strSource":"https://example.com/jollof"}]}""",
                ),
            )
            val source = TheMealDbSource(http)

            // when
            val recipe = source.fetch("2")

            // then
            recipe.shouldNotBeNull().url shouldBe "https://example.com/jollof"
        }
    }

    @Nested
    inner class Crawl {
        @Test
        fun `should read every letter and skip the ones that fail`() = runTest {
            // given
            val http = FakeHttpGetter(
                ('a'..'z').filter { it != 'c' }.associate { letter ->
                    "https://www.themealdb.com/api/json/v1/1/search.php?f=$letter" to
                        if (letter ==
                            'b'
                        ) {
                            """{"meals":[{"idMeal":"3","strMeal":"Beef Stew"}]}"""
                        } else {
                            """{"meals":null}"""
                        }
                },
            )
            val source = TheMealDbSource(http)

            // when
            val recipes = source.crawl().toList()

            // then
            recipes.map { it.name } shouldContainExactly listOf("Beef Stew")
            http.requested.size shouldBe 26
        }
    }

    @Nested
    inner class Search {
        @Test
        fun `should search the name with its spaces encoded`() = runTest {
            // given
            val http = FakeHttpGetter(
                mapOf(
                    "https://www.themealdb.com/api/json/v1/1/search.php?s=fried+rice" to """{"meals":null}""",
                ),
            )
            val source = TheMealDbSource(http)

            // when
            val recipes = source.search(" fried rice ")

            // then
            recipes.shouldBeEmpty()
        }
    }
}
