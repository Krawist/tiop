package com.tiop.core.ai

import com.tiop.core.ai.claude.ClaudeApi
import com.tiop.core.ai.claude.ClaudeApiFactory
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.data.security.FakeSecretCipher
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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class AiKeyRepositoryImplTest {
    private val preferences = FakeUserPreferencesRepository()
    private val apis = mockk<ClaudeApiFactory>()
    private val repository = AiKeyRepositoryImpl(preferences = preferences, cipher = FakeSecretCipher(), claude = apis)

    @Nested
    inner class SaveClaudeKey {
        @Test
        fun `should save the key encrypted once Anthropic accepts it`() = runTest {
            // given
            val api = mockk<ClaudeApi>()
            every { apis.create(any()) } returns api
            coEvery { api.check(any()) } returns KeyCheck.Accepted

            // when
            val check = repository.saveClaudeKey(" sk-ant-my-key ")

            // then
            check shouldBe KeyCheck.Accepted
            preferences.claudeKey.value shouldBe "encrypted(sk-ant-my-key)"
            coVerifySequence {
                apis.create("sk-ant-my-key")
                api.check("claude-fable-5-2")
            }
        }

        @ParameterizedTest
        @EnumSource(KeyCheck::class, names = ["Accepted"], mode = EnumSource.Mode.EXCLUDE)
        fun `should save nothing when the key is not accepted`(answer: KeyCheck) = runTest {
            // given
            val api = mockk<ClaudeApi>()
            every { apis.create(any()) } returns api
            coEvery { api.check(any()) } returns answer

            // when
            val check = repository.saveClaudeKey("sk-ant-my-key")

            // then
            check shouldBe answer
            preferences.claudeKey.value.shouldBeNull()
            coVerifySequence {
                apis.create("sk-ant-my-key")
                api.check("claude-fable-5-2")
            }
        }

        @Test
        fun `should refuse a text that is not an anthropic key without sending it`() = runTest {
            // when
            val check = repository.saveClaudeKey("my-key")

            // then
            check shouldBe KeyCheck.Refused
            verify { apis wasNot Called }
        }
    }

    @Nested
    inner class ClaudeKey {
        @Test
        fun `should give back the saved key in clear`() = runTest {
            // given
            preferences.claudeKey.value = "encrypted(sk-ant-my-key)"

            // when
            val key = repository.claudeKey()

            // then
            key shouldBe "sk-ant-my-key"
        }
    }

    @Nested
    inner class SaveGeminiKey {
        @Test
        fun `should save a google key encrypted`() = runTest {
            // when
            val check = repository.saveGeminiKey("AIza-my-key")

            // then
            check shouldBe KeyCheck.Accepted
            preferences.geminiKey.value shouldBe "encrypted(AIza-my-key)"
        }

        @Test
        fun `should refuse a text that is not a google key`() = runTest {
            // when
            val check = repository.saveGeminiKey("my-key")

            // then
            check shouldBe KeyCheck.Refused
            preferences.geminiKey.value.shouldBeNull()
        }
    }
}
