package com.tiop.core.data.youtube

import com.tiop.core.data.discover.FakeRecipeDiscovery
import com.tiop.core.data.discover.VideoRecipeExtractor
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.youtube.ChannelRole
import com.tiop.core.engine.youtube.VideoRulesImpl
import com.tiop.core.engine.youtube.YouTubeChannel
import com.tiop.core.engine.youtube.YouTubeVideo
import com.tiop.core.sources.youtube.FoundChannel
import com.tiop.core.sources.youtube.SharedVideo
import com.tiop.core.sources.youtube.YouTubeFeed
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.maps.shouldContainExactly
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class YouTubeDiscoveryImplTest {
    private val videos = mutableMapOf<String, List<YouTubeVideo>>()
    private val channels = FakeChannelRepository()
    private val discovery = FakeRecipeDiscovery()
    private var geminiKey = false
    private val youTube = YouTubeDiscoveryImpl(
        feed = object : YouTubeFeed {
            override suspend fun videos(channelId: String): List<YouTubeVideo> = videos[channelId].orEmpty()

            override suspend fun find(text: String): FoundChannel? =
                FoundChannel(id = "my-channel-id", name = "my-name").takeIf { text == "@my-handle" }

            override fun isVideoLink(link: String): Boolean = false

            override suspend fun shared(link: String): SharedVideo? = null
        },
        channels = channels,
        rules = VideoRulesImpl(),
        extractor = object : VideoRecipeExtractor {
            override suspend fun canRead(): Boolean = geminiKey

            override suspend fun extract(video: YouTubeVideo, channelName: String): RawRecipe? = null
        },
        discovery = discovery,
        clock = Clock.fixed(Instant.parse("2026-12-08T12:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class Refresh {
        @Test
        fun `should add the default channels, but one the user removed`() = runTest {
            // given
            channels.saved.value =
                mapOf("UCM88mgLrv1kzNaClJ0b9PnQ" to channel("UCM88mgLrv1kzNaClJ0b9PnQ").copy(removed = true))

            // when
            youTube.refresh()

            // then
            channels.channels.first().map { it.name } shouldContainExactly
                listOf("Cooking With Claudy", "Il était une fois la pâtisserie", "Noelia's Cooking")
        }

        @Test
        fun `should keep aside the likely recipes, as desserts for a channel of desserts`() = runTest {
            // given
            channels.saved.value = mapOf("my-channel-id" to channel("my-channel-id").copy(role = ChannelRole.Desserts))
            channels.seen["my-channel-id"] = mapOf("my-old-id" to null)
            videos["my-channel-id"] = listOf(
                video(id = "my-video-id-1", title = "Recette du gâteau au yaourt"),
                video(id = "my-video-id-2", title = "Mon vlog de la semaine"),
                video(id = "my-old-id", title = "Recette du flan"),
            )

            // when
            youTube.refresh()

            // then
            discovery.setAside.map { it.externalId to it.category } shouldContainExactly
                listOf("my-video-id-1" to "Dessert")
            channels.seen.getValue("my-channel-id") shouldContainExactly mapOf(
                "my-old-id" to null,
                "my-video-id-1" to "dish-my-video-id-1",
                "my-video-id-2" to null,
            )
        }

        @Test
        fun `should read only the newest videos of a channel read for the first time`() = runTest {
            // given
            channels.saved.value = mapOf("my-channel-id" to channel("my-channel-id"))
            videos["my-channel-id"] = (1..5).map { video(id = "my-video-id-$it", title = "Recette $it") }

            // when
            youTube.refresh()

            // then
            discovery.setAside.map { it.externalId } shouldContainExactly
                listOf("my-video-id-1", "my-video-id-2", "my-video-id-3")
        }

        @Test
        fun `should leave out a video Gemini does not take for a recipe`() = runTest {
            // given
            geminiKey = true
            channels.saved.value = mapOf("my-channel-id" to channel("my-channel-id"))
            channels.seen["my-channel-id"] = mapOf("my-old-id" to null)
            videos["my-channel-id"] = listOf(video(id = "my-video-id", title = "Recette du ndolé"))

            // when
            youTube.refresh()

            // then
            discovery.setAside.shouldBeEmpty()
        }
    }

    @Nested
    inner class AddChannel {
        @Test
        fun `should follow the channel found as a channel of meals`() = runTest {
            // when
            youTube.addChannel("@my-handle")

            // then
            channels.channels.first() shouldContainExactly listOf(
                YouTubeChannel(
                    id = "my-channel-id",
                    name = "my-name",
                    role = ChannelRole.Meals,
                    isDefault = false,
                    removed = false,
                ),
            )
        }
    }

    /** Returns the channel [id] of meals the user added. */
    private fun channel(id: String) =
        YouTubeChannel(id = id, name = "my-name", role = ChannelRole.Meals, isDefault = false, removed = false)

    /** Returns the video [id] of [title]. */
    private fun video(id: String, title: String) = YouTubeVideo(
        id = id,
        channelId = "my-channel-id",
        title = title,
        description = "",
        publishedAt = Instant.parse("2026-12-08T10:00:00Z"),
        thumbnailUrl = null,
    )
}
