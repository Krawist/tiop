package com.tiop.core.sources.openfoodfacts

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.product.PackagedProduct
import com.tiop.core.sources.http.HttpGetter
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class OpenFoodFactsSourceTest {
    @Nested
    inner class Product {
        @Test
        fun `should read the product, its nutrients per 100 g in their units`() = runTest {
            // given
            val source = OpenFoodFactsSource(
                answering(
                    """
                    {"status": 1, "product": {
                      "product_name": "Biscuits", "product_name_fr": "Biscuits au chocolat", "serving_quantity": "25",
                      "categories_tags": ["en:snacks", "en:biscuits"],
                      "nutriments": {"energy-kcal_100g": 480, "proteins_100g": 6.5, "sugars_100g": 30,
                        "salt_100g": "0.5", "iron_100g": 0.0021}
                    }}
                    """,
                ),
            )

            // when
            val product = source.product("3017620422003")

            // then
            product.shouldNotBeNull() shouldBeEqualToComparingFields PackagedProduct(
                barcode = "3017620422003",
                name = "Biscuits au chocolat",
                per100g = mapOf(
                    Nutrient.Energy to 480.0,
                    Nutrient.Protein to 6.5,
                    Nutrient.Salt to 0.5,
                    Nutrient.Iron to 2.1,
                ),
                sugars = 30.0,
                addedSugars = null,
                servingGrams = 25.0,
                categories = listOf("en:snacks", "en:biscuits"),
            )
        }

        @Test
        fun `should not know a product Open Food Facts does not know`() = runTest {
            // given
            val source =
                OpenFoodFactsSource(
                    answering("""{"code": "000", "status": 0, "status_verbose": "product not found"}"""),
                )

            // when
            val product = source.product("000")

            // then
            product.shouldBeNull()
        }
    }

    /** Returns an [HttpGetter] that answers [body] to any request. */
    private fun answering(body: String) = object : HttpGetter {
        override suspend fun get(url: String): String = body
    }
}
