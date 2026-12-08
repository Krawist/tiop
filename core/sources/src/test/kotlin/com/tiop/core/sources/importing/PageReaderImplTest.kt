package com.tiop.core.sources.importing

import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class PageReaderImplTest {
    private val reader = PageReaderImpl()

    @Nested
    inner class PageOf {
        @Test
        fun `should read the title and the visible text, without the code`() {
            // when
            val page = reader.pageOf(
                url = "https://my-site.cm/ndole",
                html = "<html><head><title>Le ndolé &amp; ses secrets</title><style>p{}</style></head>" +
                    "<body><nav>Menu</nav><p>Lave les feuilles.</p><script>var a=1;</script></body></html>",
            )

            // then
            page.title shouldBe "Le ndolé & ses secrets"
            page.text shouldBe "Le ndolé & ses secrets Lave les feuilles."
            page.recipeJson.shouldBeEmpty()
        }
    }

    @Nested
    inner class RecipeOf {
        @Test
        fun `should read the recipe of a graph, with sections of steps`() {
            // given
            val page = reader.pageOf(
                url = "https://www.my-site.cm/recettes/ndole/",
                html = """
                    <script type="application/ld+json">
                    {"@context": "https://schema.org", "@graph": [
                      {"@type": "WebPage", "name": "my-page"},
                      {"@type": ["Recipe", "NewsArticle"], "name": "Ndolé", "recipeYield": ["6", "6 personnes"],
                       "totalTime": "PT1H30M", "image": {"@type": "ImageObject", "url": "my-photo-url"},
                       "author": {"@type": "Person", "name": "my-author"},
                       "recipeIngredient": ["500 g de feuilles de ndolé", "200 g d'arachides"],
                       "recipeInstructions": [{"@type": "HowToSection", "name": "Sauce", "itemListElement": [
                         {"@type": "HowToStep", "text": "Lave les feuilles."},
                         {"@type": "HowToStep", "text": "Écrase les arachides."}]}]}
                    ]}
                    </script>
                """.trimIndent(),
            )

            // when
            val recipe = reader.recipeOf(page)

            // then
            recipe.shouldNotBeNull() shouldBeEqualToComparingFields RawRecipe(
                source = "my-site.cm",
                externalId = "recettes/ndole",
                url = "https://www.my-site.cm/recettes/ndole/",
                name = "Ndolé",
                servings = 6,
                totalMinutes = 90,
                ingredients = listOf(
                    RawIngredient(text = "500 g de feuilles de ndolé", name = null, measure = null),
                    RawIngredient(text = "200 g d'arachides", name = null, measure = null),
                ),
                steps = listOf("Lave les feuilles.", "Écrase les arachides."),
                area = null,
                category = null,
                tags = emptySet(),
                photoUrl = "my-photo-url",
                videoUrl = null,
                licence = null,
                attribution = "my-author",
                revision = null,
            )
        }

        @Test
        fun `should give nothing for a page without a recipe`() {
            // given
            val page = reader.pageOf(url = "https://my-site.cm/", html = "<p>Bonjour</p>")

            // when
            val recipe = reader.recipeOf(page)

            // then
            recipe.shouldBeNull()
        }
    }
}
