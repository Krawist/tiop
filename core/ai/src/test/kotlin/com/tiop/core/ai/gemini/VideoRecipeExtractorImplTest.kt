package com.tiop.core.ai.gemini

import com.tiop.core.ai.FakeAiKeyRepository
import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.youtube.YouTubeVideo
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.mockk.coEvery
import io.mockk.mockk
import java.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class VideoRecipeExtractorImplTest {
    private val gemini = mockk<GeminiClient>()
    private val extractor = VideoRecipeExtractorImpl(keys = FakeAiKeyRepository(), gemini = gemini)

    @Nested
    inner class Extract {
        @Test
        fun `should give the recipe the video shows, credited to its channel`() = runTest {
            // given
            coEvery { gemini.askAboutVideo(any(), any(), any()) } returns Json.parseToJsonElement(
                """
                {"isRecipe": true, "name": "Ndolé", "servings": 4, "totalMinutes": 0,
                 "ingredients": ["500 g de feuilles de ndolé", " "], "steps": ["Laver les feuilles."]}
                """,
            ).jsonObject

            // when
            val recipe = extractor.extract(video = video(), channelName = "my-channel-name")

            // then
            recipe.shouldNotBeNull() shouldBeEqualToComparingFields RawRecipe(
                source = "youtube",
                externalId = "my-video-id",
                url = "https://www.youtube.com/watch?v=my-video-id",
                name = "Ndolé",
                servings = 4,
                totalMinutes = null,
                ingredients = listOf(RawIngredient(text = "500 g de feuilles de ndolé", name = null, measure = null)),
                steps = listOf("Laver les feuilles."),
                area = null,
                category = null,
                tags = emptySet(),
                photoUrl = "my-thumbnail-url",
                videoUrl = "https://www.youtube.com/watch?v=my-video-id",
                licence = null,
                attribution = "my-channel-name",
                revision = null,
            )
        }

        @Test
        fun `should give nothing for a video that is not a recipe`() = runTest {
            // given
            coEvery { gemini.askAboutVideo(any(), any(), any()) } returns
                Json.parseToJsonElement("""{"isRecipe": false}""").jsonObject

            // when
            val recipe = extractor.extract(video = video(), channelName = "my-channel-name")

            // then
            recipe.shouldBeNull()
        }
    }

    /** Returns a video of « my-video-id ». */
    private fun video() = YouTubeVideo(
        id = "my-video-id",
        channelId = "my-channel-id",
        title = "my-title",
        description = "my-description",
        publishedAt = Instant.parse("2026-12-08T12:00:00Z"),
        thumbnailUrl = "my-thumbnail-url",
    )
}
