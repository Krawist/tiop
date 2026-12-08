package com.tiop.core.ai.gemini

import com.tiop.core.ai.FakeAiKeyRepository
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.string.shouldContain
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerifySequence
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class GeminiClientImplTest {
    private val keys = FakeAiKeyRepository()
    private val api = mockk<GeminiApi>()
    private val client = GeminiClientImpl(keys = keys, api = api)

    @Nested
    inner class AskAboutVideo {
        @Test
        fun `should ask the Flash model of the highest version`() = runTest {
            // given
            keys.savedGeminiKey.value = "AIza-my-key"
            coEvery { api.models(any()) } returns listOf(
                "models/gemini-3.9-flash",
                "models/gemini-3.10-flash",
                "models/gemini-3.10-flash-lite",
                "models/gemini-3.10-pro",
            )
            val request = slot<JsonObject>()
            coEvery { api.generate(any(), any(), capture(request)) } returns """{"isRecipe": false}"""

            // when
            client.askAboutVideo(videoUrl = "my-url", instructions = "my-instructions", schema = JsonObject(emptyMap()))

            // then
            request.captured.toString() shouldContain """{"fileData":{"fileUri":"my-url"}}"""
            coVerifySequence {
                api.models("AIza-my-key")
                api.generate(key = "AIza-my-key", model = "models/gemini-3.10-flash", request = request.captured)
            }
        }

        @Test
        fun `should give no answer without a key`() = runTest {
            // when
            val answer =
                client.askAboutVideo(
                    videoUrl = "my-url",
                    instructions = "my-instructions",
                    schema = JsonObject(emptyMap()),
                )

            // then
            answer.shouldBeNull()
            verify { api wasNot Called }
        }
    }
}
