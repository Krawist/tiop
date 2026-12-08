package com.tiop.feature.recipes.adapt

import androidx.lifecycle.SavedStateHandle
import com.tiop.core.data.adapt.AdaptOutcome
import com.tiop.core.data.adapt.RecipeAdaptation
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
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
internal class AdaptViewModelTest {
    private val asked = mutableListOf<Pair<String, String>>()
    private val viewModel by lazy {
        AdaptViewModel(
            savedStateHandle = SavedStateHandle(mapOf("dishId" to "my-dish-id")),
            adaptation = object : RecipeAdaptation {
                override suspend fun propose(dishId: String, wish: String): AdaptOutcome {
                    asked += dishId to wish
                    return AdaptOutcome.Proposed(dishId = "my-adapted-id", changes = listOf("my-change"))
                }
            },
        )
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
    inner class OnAdapt {
        @Test
        fun `should adapt the recipe for the wish chosen`() = runTest {
            // when
            viewModel.onAdapt("Sans piment")

            // then
            viewModel.uiState.value.running.shouldBeFalse()
            viewModel.uiState.value.outcome.shouldNotBeNull() shouldBeEqualToComparingFields
                AdaptOutcome.Proposed(dishId = "my-adapted-id", changes = listOf("my-change"))
            asked shouldContainExactly listOf("my-dish-id" to "Sans piment")
        }

        @Test
        fun `should not adapt for an empty wish`() = runTest {
            // when
            viewModel.onAdapt()

            // then
            asked.shouldBeEmpty()
        }
    }
}
