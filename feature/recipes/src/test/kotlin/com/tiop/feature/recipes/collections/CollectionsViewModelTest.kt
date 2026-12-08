package com.tiop.feature.recipes.collections

import com.tiop.core.data.collection.FakeCollectionRepository
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldContainExactly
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

@OptIn(ExperimentalCoroutinesApi::class)
internal class CollectionsViewModelTest {
    private val repository = FakeCollectionRepository()
    private val viewModel by lazy { CollectionsViewModel(repository) }

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class Create {
        @Test
        fun `should create the collection holding the dish`() = runTest {
            // when
            viewModel.create(name = "Rapide", dishId = "my-dish-id")

            // then
            repository.collections.value.map { it.name to it.dishIds } shouldContainExactly
                listOf("Rapide" to setOf("my-dish-id"))
        }

        @Test
        fun `should refuse an empty name`() = runTest {
            // when
            val created = viewModel.create(name = " ", dishId = "my-dish-id")

            // then
            created.shouldBeFalse()
        }
    }

    @Nested
    inner class OnSelect {
        @Test
        fun `should choose a collection, then none when chosen again`() = runTest {
            // given
            val id = repository.create("Rapide")
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
            viewModel.onSelect(id)
            viewModel.uiState.value.selected?.name shouldBe "Rapide"

            // when
            viewModel.onSelect(id)

            // then
            viewModel.uiState.value.selected.shouldBeNull()
        }
    }
}
