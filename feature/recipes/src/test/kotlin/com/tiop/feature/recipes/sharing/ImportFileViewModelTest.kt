package com.tiop.feature.recipes.sharing

import androidx.lifecycle.SavedStateHandle
import com.tiop.core.data.share.SharedFiles
import com.tiop.core.sources.share.SharedBundle
import com.tiop.core.sources.share.SharedCollection
import com.tiop.core.sources.share.SharedPlace
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class ImportFileViewModelTest {
    private val imports = mutableListOf<Triple<Set<String>, Set<String>, Set<String>>>()
    private var bundle: SharedBundle? = null
    private val files = object : SharedFiles {
        override suspend fun ofRecipe(dishId: String): String? = null

        override suspend fun ofCollection(collectionId: String): String? = null

        override suspend fun ofPlaces(): String = ""

        override fun read(text: String): SharedBundle? = bundle

        override suspend fun import(
            bundle: SharedBundle,
            dishIds: Set<String>,
            collections: Set<String>,
            places: Set<String>,
        ): Int {
            imports += Triple(dishIds, collections, places)
            return collections.size + places.size
        }
    }
    private val reader = object : SharedFileReader {
        override suspend fun read(uri: String): String? = "my-text"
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
        fun `should keep everything the file holds at first`() = runTest {
            // given
            bundle = SharedBundle(
                version = 1,
                recipes = emptyList(),
                collections = listOf(SharedCollection(name = "my-name-1", dishIds = emptyList())),
                places = listOf(
                    SharedPlace(
                        name = "my-name-2",
                        latitude = 3.87,
                        longitude = 11.52,
                        opensAt = null,
                        closesAt = null,
                    ),
                ),
            )

            // when
            val viewModel = ImportFileViewModel(
                savedStateHandle = SavedStateHandle(mapOf("uri" to "my-uri")),
                files = files,
                reader = reader,
            )

            // then
            viewModel.uiState.value.loading shouldBe false
            viewModel.uiState.value.chosen shouldContainExactlyInAnyOrder listOf(
                "collection:my-name-1",
                "place:my-name-2",
            )
        }

        @Test
        fun `should have nothing to show for a file that is not a Tiop file`() = runTest {
            // when
            val viewModel = ImportFileViewModel(
                savedStateHandle = SavedStateHandle(mapOf("uri" to "my-uri")),
                files = files,
                reader = reader,
            )

            // then
            viewModel.uiState.value.bundle.shouldBeNull()
        }
    }

    @Nested
    inner class OnImport {
        @Test
        fun `should import only what the user kept`() = runTest {
            // given
            bundle = SharedBundle(
                version = 1,
                recipes = emptyList(),
                collections = listOf(SharedCollection(name = "my-name-1", dishIds = emptyList())),
                places = listOf(
                    SharedPlace(
                        name = "my-name-2",
                        latitude = 3.87,
                        longitude = 11.52,
                        opensAt = null,
                        closesAt = null,
                    ),
                ),
            )
            val viewModel = ImportFileViewModel(
                savedStateHandle = SavedStateHandle(mapOf("uri" to "my-uri")),
                files = files,
                reader = reader,
            )
            viewModel.onToggle("place:my-name-2")

            // when
            viewModel.onImport()

            // then
            viewModel.uiState.value.added shouldBe 1
            imports shouldContainExactly listOf(Triple(emptySet(), setOf("my-name-1"), emptySet()))
        }
    }
}
