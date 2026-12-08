package com.tiop.core.sources.youtube

import com.tiop.core.engine.youtube.YouTubeVideo
import com.tiop.core.sources.http.HttpGetter
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class YouTubeFeedImplTest {
    private val pages = mutableMapOf<String, String>()
    private val asked = mutableListOf<String>()
    private val feed = YouTubeFeedImpl(
        object : HttpGetter {
            override suspend fun get(url: String): String {
                asked += url
                return pages.getValue(url)
            }
        },
    )

    @Nested
    inner class Videos {
        @Test
        fun `should read the videos of the feed`() = runTest {
            // given
            pages["https://www.youtube.com/feeds/videos.xml?channel_id=UCABJYRw_1sOwpxK-f4bI3zg"] = FEED

            // when
            val videos = feed.videos("UCABJYRw_1sOwpxK-f4bI3zg")

            // then
            videos.single() shouldBeEqualToComparingFields YouTubeVideo(
                id = "my-video-id",
                channelId = "UCABJYRw_1sOwpxK-f4bI3zg",
                title = "Ndolé & plantain",
                description = "La recette du ndolé",
                publishedAt = Instant.parse("2026-12-07T14:05:39Z"),
                thumbnailUrl = "https://i2.ytimg.com/vi/my-video-id/hqdefault.jpg",
            )
        }
    }

    @Nested
    inner class Find {
        @Test
        fun `should find a channel from its handle`() = runTest {
            // given
            pages["https://www.youtube.com/@CookingWithClaudy"] =
                """<link rel="canonical" href="https://www.youtube.com/channel/UCABJYRw_1sOwpxK-f4bI3zg">"""
            pages["https://www.youtube.com/feeds/videos.xml?channel_id=UCABJYRw_1sOwpxK-f4bI3zg"] = FEED

            // when
            val found = feed.find(" @CookingWithClaudy ")

            // then
            found.shouldNotBeNull() shouldBeEqualToComparingFields
                FoundChannel(id = "UCABJYRw_1sOwpxK-f4bI3zg", name = "Cooking With Claudy")
            asked shouldContainExactly listOf(
                "https://www.youtube.com/@CookingWithClaudy",
                "https://www.youtube.com/feeds/videos.xml?channel_id=UCABJYRw_1sOwpxK-f4bI3zg",
            )
        }

        @Test
        fun `should take a channel ID as it is`() = runTest {
            // given
            pages["https://www.youtube.com/feeds/videos.xml?channel_id=UCABJYRw_1sOwpxK-f4bI3zg"] = FEED

            // when
            val found = feed.find("https://www.youtube.com/channel/UCABJYRw_1sOwpxK-f4bI3zg")

            // then
            found.shouldNotBeNull().id shouldBe "UCABJYRw_1sOwpxK-f4bI3zg"
        }
    }

    private companion object {
        val FEED = """
            <feed>
             <title>Cooking With Claudy</title>
             <entry>
              <yt:videoId>my-video-id</yt:videoId>
              <title>Ndolé &amp; plantain</title>
              <published>2026-12-07T14:05:39+00:00</published>
              <media:group>
               <media:thumbnail url="https://i2.ytimg.com/vi/my-video-id/hqdefault.jpg" width="480" height="360"/>
               <media:description>La recette du ndolé</media:description>
              </media:group>
             </entry>
            </feed>
        """.trimIndent()
    }
}
