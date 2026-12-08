package com.tiop.core.ai

import com.tiop.core.ai.claude.ClaudeApi
import com.tiop.core.ai.claude.ClaudeApiFactory
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerifySequence
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ClaudeClientImplTest {
    private val keys = FakeAiKeyRepository()
    private val preferences = FakeUserPreferencesRepository()
    private val apis = mockk<ClaudeApiFactory>()
    private val client = ClaudeClientImpl(keys = keys, preferences = preferences, apis = apis)

    @Nested
    inner class Ask {
        @Test
        fun `should ask the saved model with the saved key`() = runTest {
            // given
            keys.savedClaudeKey.value = "sk-ant-my-key"
            preferences.claudeModel.value = "my-model"
            val api = mockk<ClaudeApi>()
            every { apis.create(any()) } returns api
            coEvery { api.ask<String>(any(), any(), any(), any()) } returns "my-answer"

            // when
            val answer = client.ask(
                instructions = "my-instructions",
                prompt = "my-prompt",
                answerType = String::class.java,
            )

            // then
            answer shouldBe "my-answer"
            coVerifySequence {
                apis.create("sk-ant-my-key")
                api.ask(
                    model = "my-model",
                    instructions = "my-instructions",
                    prompt = "my-prompt",
                    answerType = String::class.java,
                )
            }
        }

        @Test
        fun `should give no answer without a key`() = runTest {
            // when
            val answer = client.ask(
                instructions = "my-instructions",
                prompt = "my-prompt",
                answerType = String::class.java,
            )

            // then
            answer.shouldBeNull()
            verify { apis wasNot Called }
        }
    }
}
