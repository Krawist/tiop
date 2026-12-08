package com.tiop.feature.recipes.importing

import androidx.lifecycle.SavedStateHandle
import com.tiop.core.data.importing.ImportOutcome
import com.tiop.core.data.importing.ImportStep
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
internal class ImportViewModelTest {
    private val started = mutableListOf<ImportRequest>()
    private val progress = MutableStateFlow<ImportProgress?>(null)
    private var startedId: String? = "my-work-id"
    private val runner = object : ImportRunner {
        override suspend fun start(request: ImportRequest): String? {
            started += request
            return startedId
        }

        override fun progressOf(id: String): Flow<ImportProgress?> = progress
    }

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
        @Test
        fun `should start the import of the link once and follow its steps`() = runTest {
            // given
            val viewModel = ImportViewModel(
                savedStateHandle = SavedStateHandle(mapOf("link" to "https://youtu.be/my-video-id")),
                runner = runner,
            )
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // when
            progress.value = ImportProgress(reached = listOf(ImportStep.Found), outcome = null)

            // then
            viewModel.uiState.value shouldBeEqualToComparingFields ImportUiState(
                kind = ImportKind.Video,
                origin = "youtu.be",
                reached = listOf(ImportStep.Found),
                outcome = null,
            )
            started shouldContainExactly listOf(ImportRequest(link = "https://youtu.be/my-video-id", imageUri = null))
        }

        @Test
        fun `should not start again a screen created again`() = runTest {
            // when
            ImportViewModel(
                savedStateHandle = SavedStateHandle(mapOf("link" to "my-link", "workId" to "my-work-id")),
                runner = runner,
            )

            // then
            started.shouldBeEmpty()
        }

        @Test
        fun `should say there is no recipe when the photo cannot be read`() = runTest {
            // given
            startedId = null
            val viewModel = ImportViewModel(
                savedStateHandle = SavedStateHandle(mapOf("imageUri" to "my-image-uri")),
                runner = runner,
            )
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            viewModel.uiState.value.outcome shouldBe ImportOutcome.NotARecipe
        }
    }
}
