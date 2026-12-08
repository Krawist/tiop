package com.tiop.feature.history.scan

import com.tiop.core.data.product.FakePackagedFoods
import com.tiop.core.engine.model.Nutrient
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class ScanViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val foods = FakePackagedFoods()
    private lateinit var viewModel: ScanViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = ScanViewModel(foods)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class OnScanned {
        @Test
        fun `should give the dish of a known product back`() = runTest(dispatcher) {
            // given
            foods.dishes = mapOf("my-barcode" to "my-dish-id")

            // when
            viewModel.onScanned("my-barcode")
            advanceUntilIdle()

            // then
            viewModel.uiState.value shouldBeEqualToComparingFields ScanUiState.Found(dishId = "my-dish-id")
        }

        @Test
        fun `should ask to describe a product Open Food Facts does not know`() = runTest(dispatcher) {
            // when
            viewModel.onScanned("my-barcode")
            advanceUntilIdle()

            // then
            viewModel.uiState.value shouldBeEqualToComparingFields ScanUiState.Unknown(barcode = "my-barcode")
        }
    }

    @Nested
    inner class OnSaveDescribed {
        @Test
        fun `should keep the product described with its figures per 100 g`() = runTest(dispatcher) {
            // given
            viewModel.onScanned("my-barcode")
            advanceUntilIdle()
            viewModel.onFormChange(ProductForm(name = "my-name", energy = "480", salt = "0,5", sweet = true))

            // when
            viewModel.onSaveDescribed()
            advanceUntilIdle()

            // then
            val product = foods.described.single()
            product.per100g.shouldNotBeNull().keys shouldContainExactly setOf(Nutrient.Energy, Nutrient.Salt)
            product.per100g.getValue(Nutrient.Salt) shouldBe 0.5
            product.categories shouldContainExactly listOf("en:sweet-snacks")
        }

        @Test
        fun `should refuse a product without a name`() = runTest(dispatcher) {
            // given
            viewModel.onScanned("my-barcode")
            advanceUntilIdle()

            // when
            val saved = viewModel.onSaveDescribed()

            // then
            saved.shouldBeFalse()
        }
    }
}
