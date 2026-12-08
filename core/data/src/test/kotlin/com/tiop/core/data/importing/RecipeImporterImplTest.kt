package com.tiop.core.data.importing

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.discover.FakeRecipeDiscovery
import com.tiop.core.data.discover.VideoRecipeExtractor
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.youtube.YouTubeVideo
import com.tiop.core.sources.http.HttpGetter
import com.tiop.core.sources.importing.PageReaderImpl
import com.tiop.core.sources.importing.WebPage
import com.tiop.core.sources.youtube.FoundChannel
import com.tiop.core.sources.youtube.SharedVideo
import com.tiop.core.sources.youtube.YouTubeFeed
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.shouldBe
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class RecipeImporterImplTest {
    private val pages = mutableMapOf<String, String>()
    private val discovery = FakeRecipeDiscovery()
    private var claudeKey = false
    private var geminiKey = false
    private val steps = mutableListOf<ImportStep>()
    private val importer = RecipeImporterImpl(
        readers = ImportReaders(
            http = object : HttpGetter {
                override suspend fun get(url: String): String = pages[url] ?: throw IOException("offline")
            },
            pages = PageReaderImpl(),
            feed = object : YouTubeFeed {
                override suspend fun videos(channelId: String): List<YouTubeVideo> = emptyList()

                override suspend fun find(text: String): FoundChannel? = null

                override fun isVideoLink(link: String): Boolean = "youtu" in link

                override suspend fun shared(link: String): SharedVideo? = null
            },
        ),
        video = object : VideoRecipeExtractor {
            override suspend fun canRead(): Boolean = geminiKey

            override suspend fun extract(video: YouTubeVideo, channelName: String): RawRecipe? = null
        },
        claude = object : RecipeReader {
            override suspend fun canRead(): Boolean = claudeKey

            override suspend fun fromPage(page: WebPage): RawRecipe? = null

            override suspend fun fromPhoto(image: ByteArray, mediaType: String, externalId: String): RawRecipe? = null
        },
        discovery = discovery,
        dishes = FakeDishRepository(),
    )

    @Nested
    inner class ImportLink {
        @Test
        fun `should import the structured recipe of a page, step by step`() = runTest {
            // given
            pages["https://my-site.cm/ndole"] = """
                <script type="application/ld+json">
                {"@type": "Recipe", "name": "Ndolé", "recipeIngredient": ["500 g de feuilles de ndolé"]}
                </script>
            """.trimIndent()

            // when
            val outcome = importer.importLink(link = "https://my-site.cm/ndole", onStep = { steps += it })

            // then
            outcome shouldBeEqualToComparingFields ImportOutcome.Imported("dish-ndole")
            discovery.setAside.map { it.name } shouldContainExactly listOf("Ndolé")
            steps shouldContainExactly ImportStep.entries
        }

        @Test
        fun `should ask for a Claude key for a page without structured recipe`() = runTest {
            // given
            pages["https://my-site.cm/ndole"] = "<p>Le ndolé de ma grand-mère</p>"

            // when
            val outcome = importer.importLink(link = "https://my-site.cm/ndole", onStep = { steps += it })

            // then
            outcome shouldBeEqualToComparingFields ImportOutcome.NeedsKey(AiProvider.Claude)
        }

        @Test
        fun `should ask for a Gemini key for a video`() = runTest {
            // when
            val outcome = importer.importLink(link = "https://youtu.be/my-video-id", onStep = { steps += it })

            // then
            outcome shouldBeEqualToComparingFields ImportOutcome.NeedsKey(AiProvider.Gemini)
        }

        @Test
        fun `should say the page cannot be reached`() = runTest {
            // when
            val outcome = importer.importLink(link = "https://my-site.cm/ndole", onStep = { steps += it })

            // then
            outcome shouldBe ImportOutcome.Unreachable
        }
    }

    @Nested
    inner class ImportPhoto {
        @Test
        fun `should ask for a Claude key for a photo`() = runTest {
            // when
            val outcome = importer.importPhoto(image = byteArrayOf(1), mediaType = "image/jpeg", onStep = {
                steps += it
            })

            // then
            outcome shouldBeEqualToComparingFields ImportOutcome.NeedsKey(AiProvider.Claude)
        }
    }
}
