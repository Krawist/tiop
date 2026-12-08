package com.tiop.core.sources.wikibooks

import com.tiop.core.sources.http.FakeHttpGetter
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class WikibooksCookbookSourceTest {
    private val api = "https://en.wikibooks.org/w/api.php?action=query&format=json&formatversion=2&"

    @Nested
    inner class Fetch {
        @Test
        fun `should read a page as a recipe credited to the wikibooks contributors`() = runTest {
            // given
            val wikitext = checkNotNull(javaClass.getResource("/wikibooks/ndole.wikitext")).readText()
            val http = FakeHttpGetter(
                mapOf(
                    api + "prop=revisions&rvprop=content%7Cids&rvslots=main&titles=Cookbook%3ANdole" to
                        """{"query":{"pages":[{"title":"Cookbook:Ndole","revisions":[{"revid":4518463,""" +
                        """"slots":{"main":{"content":${Json.encodeToString(JsonPrimitive(wikitext))}}}}]}]}}""",
                ),
            )
            val source = WikibooksCookbookSource(http)

            // when
            val recipe = source.fetch("Cookbook:Ndole").shouldNotBeNull()

            // then
            recipe.name shouldBe "Ndole"
            recipe.url shouldBe "https://en.wikibooks.org/wiki/Cookbook:Ndole"
            recipe.revision shouldBe "4518463"
            recipe.licence shouldBe "CC BY-SA 4.0"
            recipe.attribution shouldBe "Wikibooks Cookbook contributors"
            recipe.photoUrl shouldBe
                "https://en.wikibooks.org/wiki/Special:FilePath/" +
                "Plat_de_Ndolè_avec_Plantains_Tapés_Frits_+Poisson_Frit.jpg"
        }

        @Test
        fun `should report and leave out a page that is not a recipe`() = runTest {
            // given
            val http = FakeHttpGetter(
                mapOf(
                    api + "prop=revisions&rvprop=content%7Cids&rvslots=main&titles=Cookbook%3AOnion" to
                        """{"query":{"pages":[{"title":"Cookbook:Onion","revisions":[{"revid":1,""" +
                        """"slots":{"main":{"content":"Onions are bulbs."}}}]}]}}""",
                ),
            )
            val skipped = mutableListOf<String>()
            val source = WikibooksCookbookSource(http = http, onSkip = { title, _ -> skipped += title })

            // when
            val recipe = source.fetch("Cookbook:Onion")

            // then
            recipe.shouldBeNull()
            skipped shouldContainExactly listOf("Cookbook:Onion")
        }
    }

    @Nested
    inner class Crawl {
        @Test
        fun `should give the recipes of a country category the area of that country`() = runTest {
            // given
            val wikitext = "== Ingredients ==\n* 1 onion\n== Procedure ==\n# Cook."
            val page = """{"query":{"pages":[{"title":"Cookbook:Koki","revisions":[{"revid":2,""" +
                """"slots":{"main":{"content":${Json.encodeToString(JsonPrimitive(wikitext))}}}}]}]}}"""
            val http = FakeHttpGetter(
                mapOf(
                    api + "list=categorymembers&cmtitle=Category%3AAfrican+recipes&cmnamespace=14&cmlimit=max" to
                        """{"query":{"categorymembers":[{"title":"Category:Cameroonian recipes"}]}}""",
                    api + "list=categorymembers&cmtitle=Category%3ACameroonian+recipes&cmnamespace=102&cmlimit=max" to
                        """{"query":{"categorymembers":[{"title":"Cookbook:Koki"}]}}""",
                    api + "list=categorymembers&cmtitle=Category%3AAfrican+recipes&cmnamespace=102&cmlimit=max" to
                        """{"query":{"categorymembers":[{"title":"Cookbook:Koki"}]}}""",
                    api +
                        "list=categorymembers&cmtitle=Category%3ARecipes+with+metric+units" +
                        "&cmnamespace=102&cmlimit=max" to
                        """{"query":{"categorymembers":[]}}""",
                    api + "prop=revisions&rvprop=content%7Cids&rvslots=main&titles=Cookbook%3AKoki" to page,
                ),
            )
            val source = WikibooksCookbookSource(http)

            // when
            val recipes = source.crawl().toList()

            // then
            recipes.map { it.name to it.area } shouldContainExactly listOf("Koki" to "Cameroonian")
        }
    }
}
