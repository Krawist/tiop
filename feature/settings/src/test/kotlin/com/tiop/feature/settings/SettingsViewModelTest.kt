package com.tiop.feature.settings

import com.tiop.core.ai.FakeAiKeyRepository
import com.tiop.core.ai.KeyCheck
import com.tiop.core.data.catalogue.FakeExclusionRepository
import com.tiop.core.data.cauri.CauriStatus
import com.tiop.core.data.cauri.FakeCauriLink
import com.tiop.core.data.nutrition.FakeNutritionProfileRepository
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.data.youtube.FakeChannelRepository
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.youtube.ChannelRole
import com.tiop.core.engine.youtube.YouTubeChannel
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.ValueSource

@OptIn(ExperimentalCoroutinesApi::class)
internal class SettingsViewModelTest {
    private val preferences = FakeUserPreferencesRepository()
    private val profiles = FakeNutritionProfileRepository()
    private val keys = FakeAiKeyRepository()
    private val exclusions = FakeExclusionRepository()
    private val cauri = FakeCauriLink()
    private val channels = FakeChannelRepository()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class UiState {
        @ParameterizedTest
        @EnumSource(TiopStyle::class)
        fun `should show the saved style`(style: TiopStyle) = runTest {
            // given
            preferences.style.value = style
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            viewModel.uiState.value.style shouldBe style
        }

        @Test
        fun `should count the channels followed`() = runTest {
            // given
            channels.saved.value = mapOf(
                "my-id-1" to YouTubeChannel(
                    id = "my-id-1",
                    name = "my-name-1",
                    role = ChannelRole.Meals,
                    isDefault = false,
                    removed = false,
                ),
                "my-id-2" to YouTubeChannel(
                    id = "my-id-2",
                    name = "my-name-2",
                    role = ChannelRole.Desserts,
                    isDefault = false,
                    removed = false,
                ),
                "my-id-3" to YouTubeChannel(
                    id = "my-id-3",
                    name = "my-name-3",
                    role = ChannelRole.Meals,
                    isDefault = false,
                    removed = true,
                ),
            )
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            viewModel.uiState.value.channelCount shouldBe 2
        }
    }

    @Nested
    inner class OnStyleSelected {
        @Test
        fun `should save the chosen style`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            viewModel.onStyleSelected(TiopStyle.Glass)

            // then
            preferences.style.value shouldBe TiopStyle.Glass
        }
    }

    @Nested
    inner class SaveHouseholdSize {
        @Test
        fun `should save a number of people`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            val saved = viewModel.saveHouseholdSize("3")

            // then
            saved.shouldBeTrue()
            preferences.householdSize.value shouldBe 3
        }

        @ParameterizedTest
        @ValueSource(strings = ["0", "21", "deux"])
        fun `should refuse what is not a number of people`(text: String) = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            val saved = viewModel.saveHouseholdSize(text)

            // then
            saved.shouldBeFalse()
            preferences.householdSize.value shouldBe 1
        }
    }

    @Nested
    inner class SaveFirstName {
        @Test
        fun `should save the first name without its spaces`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            viewModel.saveFirstName(" Krawist ")

            // then
            preferences.firstName.value shouldBe "Krawist"
        }
    }

    @Nested
    inner class OnBaseCuisineSelected {
        @Test
        fun `should save the base cuisine`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            viewModel.onBaseCuisineSelected(Cuisine.WestAfrican)

            // then
            preferences.baseCuisine.value shouldBe Cuisine.WestAfrican
        }
    }

    @Nested
    inner class OnClaudeModelSelected {
        @Test
        fun `should save the chosen model`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            viewModel.onClaudeModelSelected("claude-sonnet-5-5")

            // then
            preferences.claudeModel.value shouldBe "claude-sonnet-5-5"
        }
    }

    @Nested
    inner class ClearClaudeKey {
        @Test
        fun `should forget the key`() = runTest {
            // given
            keys.saveClaudeKey("sk-ant-my-key")
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            viewModel.clearClaudeKey()

            // then
            keys.savedClaudeKey.value.shouldBeNull()
        }
    }

    @Nested
    inner class SaveClaudeKey {
        @Test
        fun `should give back what anthropic says of the key`() = runTest {
            // given
            keys.check = KeyCheck.Refused
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )

            // when
            val check = viewModel.saveClaudeKey("sk-ant-my-key")

            // then
            check shouldBe KeyCheck.Refused
        }
    }

    @Nested
    inner class OnCauriLinked {
        @Test
        fun `should turn the link with Cauri off`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                exclusions = exclusions,
                cauri = cauri,
                channels = channels,
            )
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // when
            viewModel.onCauriLinked(false)

            // then
            viewModel.uiState.value.cauri shouldBe CauriStatus.Off
        }
    }
}
