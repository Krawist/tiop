package com.tiop.core.ai

import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class AiRouterImplTest {
    private val keys = FakeAiKeyRepository()
    private val router = AiRouterImpl(keys)

    @Nested
    inner class RouteFor {
        @ParameterizedTest
        @CsvSource("true, false, Claude", "false, true, None", "false, false, None", "true, true, Claude")
        fun `should send text and images to claude only`(claude: Boolean, gemini: Boolean, expected: AiRoute) =
            runTest {
                // given
                keys.hasClaudeKey.value = claude
                keys.hasGeminiKey.value = gemini

                // when
                val route = router.routeFor(AiCapability.TextAndImages).first()

                // then
                route shouldBe expected
            }

        @ParameterizedTest
        @CsvSource("true, true, Gemini", "false, true, Gemini", "true, false, Claude", "false, false, None")
        fun `should send a video to gemini first, else to claude`(claude: Boolean, gemini: Boolean, expected: AiRoute) =
            runTest {
                // given
                keys.hasClaudeKey.value = claude
                keys.hasGeminiKey.value = gemini

                // when
                val route = router.routeFor(AiCapability.YouTubeVideo).first()

                // then
                route shouldBe expected
            }
    }
}
