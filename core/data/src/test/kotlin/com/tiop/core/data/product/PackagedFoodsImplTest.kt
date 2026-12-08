package com.tiop.core.data.product

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.product.PackagedProduct
import com.tiop.core.engine.product.ProductRulesImpl
import com.tiop.core.sources.openfoodfacts.ProductSource
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class PackagedFoodsImplTest {
    private val ingredients = FakeIngredientRepository()
    private val dishes = FakeDishRepository()
    private val source = CountingSource()
    private val foods = PackagedFoodsImpl(
        ingredients = ingredients,
        dishes = dishes,
        source = source,
        rules = ProductRulesImpl(),
    )

    @Nested
    inner class DishOf {
        @Test
        fun `should make a bought dish of one serving of the product`() = runTest {
            // given
            source.product = product()

            // when
            val dishId = foods.dishOf("my-barcode")

            // then
            val recipe = dishes.getRecipe(dishId.shouldNotBeNull()).shouldNotBeNull()
            recipe.dish.bought shouldBe true
            recipe.ingredients.single().gramsPerPortion.shouldNotBeNull() shouldBe 25.0
        }

        @Test
        fun `should take 100 g when the serving is the whole package`() = runTest {
            // given
            source.product = product().copy(servingGrams = 1000.0)

            // when
            val dishId = foods.dishOf("my-barcode")

            // then
            dishes.getRecipe(dishId.shouldNotBeNull()).shouldNotBeNull()
                .ingredients.single().gramsPerPortion.shouldNotBeNull() shouldBe 100.0
        }

        @Test
        fun `should not fetch a product scanned before`() = runTest {
            // given
            source.product = product()
            foods.dishOf("my-barcode")

            // when
            foods.dishOf("my-barcode")

            // then
            source.calls shouldBe 1
        }

        @Test
        fun `should give no dish for a product Open Food Facts does not know`() = runTest {
            // when
            val dishId = foods.dishOf("my-barcode")

            // then
            dishId.shouldBeNull()
        }
    }

    @Nested
    inner class SaveDescribed {
        @Test
        fun `should keep the product the user described as their own`() = runTest {
            // when
            foods.saveDescribed(product())

            // then
            ingredients.get("off-my-barcode").shouldNotBeNull().source shouldBe IngredientSource.Manual
        }
    }

    /** Returns biscuits of 480 kcal per 100 g, a serving of 25 g. */
    private fun product() = PackagedProduct(
        barcode = "my-barcode",
        name = "my-name",
        per100g = mapOf(Nutrient.Energy to 480.0),
        sugars = 30.0,
        addedSugars = null,
        servingGrams = 25.0,
        categories = listOf("en:biscuits"),
    )

    /** A [ProductSource] that gives [product] and counts its calls. */
    private class CountingSource : ProductSource {
        var product: PackagedProduct? = null
        var calls = 0

        override suspend fun product(barcode: String): PackagedProduct? {
            calls++
            return product
        }
    }
}
