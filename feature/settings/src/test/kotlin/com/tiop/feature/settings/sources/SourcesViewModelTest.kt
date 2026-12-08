package com.tiop.feature.settings.sources

import com.tiop.core.data.youtube.FakeChannelRepository
import com.tiop.core.data.youtube.FakeSourceSettings
import com.tiop.core.data.youtube.YouTubeDiscovery
import com.tiop.core.engine.youtube.ChannelRole
import com.tiop.core.engine.youtube.YouTubeChannel
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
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

@OptIn(ExperimentalCoroutinesApi::class)
internal class SourcesViewModelTest {
    private val channels = FakeChannelRepository()
    private val settings = FakeSourceSettings()
    private lateinit var viewModel: SourcesViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = SourcesViewModel(
            channels = channels,
            settings = settings,
            youTube = object : YouTubeDiscovery {
                override suspend fun refresh() = Unit

                override suspend fun addDefaultChannels() = Unit

                override suspend fun addChannel(text: String): YouTubeChannel? = null
            },
            clock = Clock.fixed(Instant.parse("2026-12-08T12:00:00Z"), ZoneOffset.UTC),
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class OnSourceToggled {
        @Test
        fun `should turn TheMealDB off`() = runTest {
            // given
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // when
            viewModel.onSourceToggled(SourceSwitch.TheMealDb, false)

            // then
            viewModel.uiState.value.shouldNotBeNull().theMealDb shouldBe false
            settings.off.value shouldContainExactly setOf("themealdb")
        }
    }

    @Nested
    inner class OnRoleSelected {
        @Test
        fun `should give the channel its new role`() = runTest {
            // given
            channels.save(
                YouTubeChannel(
                    id = "my-id",
                    name = "my-name",
                    role = ChannelRole.Meals,
                    isDefault = false,
                    removed = false,
                ),
            )

            // when
            viewModel.onRoleSelected(channelId = "my-id", role = ChannelRole.Desserts)

            // then
            channels.saved.value.getValue("my-id").role shouldBe ChannelRole.Desserts
        }
    }
}
