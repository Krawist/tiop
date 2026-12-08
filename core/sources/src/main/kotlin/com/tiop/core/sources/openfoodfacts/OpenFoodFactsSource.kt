package com.tiop.core.sources.openfoodfacts

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.product.PackagedProduct
import com.tiop.core.sources.http.HttpGetter
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject

// API v0 answers « status 0 » for a product it does not know, where v2 answers an HTTP error.
private const val PRODUCT_URL = "https://world.openfoodfacts.org/api/v0/product/"
private const val FIELDS = "product_name,product_name_fr,product_name_en,serving_quantity,categories_tags,nutriments"
private const val MILLIGRAMS_PER_GRAM = 1_000.0

// Open Food Facts gives every nutrient per 100 g in grams, and the energy in kilocalories.
private val NutrientFields = mapOf(
    Nutrient.Energy to ("energy-kcal_100g" to 1.0),
    Nutrient.Protein to ("proteins_100g" to 1.0),
    Nutrient.Carbohydrates to ("carbohydrates_100g" to 1.0),
    Nutrient.Fat to ("fat_100g" to 1.0),
    Nutrient.Fibre to ("fiber_100g" to 1.0),
    Nutrient.Salt to ("salt_100g" to 1.0),
    Nutrient.Iron to ("iron_100g" to MILLIGRAMS_PER_GRAM),
    Nutrient.Calcium to ("calcium_100g" to MILLIGRAMS_PER_GRAM),
    Nutrient.VitaminC to ("vitamin-c_100g" to MILLIGRAMS_PER_GRAM),
    Nutrient.Potassium to ("potassium_100g" to MILLIGRAMS_PER_GRAM),
)

/** [ProductSource] of Open Food Facts, the open database of packaged foods. */
@Singleton
class OpenFoodFactsSource @Inject constructor(private val http: HttpGetter) : ProductSource {
    override suspend fun product(barcode: String): PackagedProduct? {
        val answer = Json.parseToJsonElement(http.get("$PRODUCT_URL$barcode.json?fields=$FIELDS")).jsonObject
        val found = (answer["status"] as? JsonPrimitive)?.intOrNull == 1
        return answer["product"]?.jsonObject?.takeIf { found }?.let { productOf(barcode = barcode, product = it) }
    }

    /** Reads the [product] Open Food Facts answers for [barcode] and creates its [PackagedProduct]. */
    private fun productOf(barcode: String, product: JsonObject): PackagedProduct? {
        val nutriments = product["nutriments"] as? JsonObject
        val name = listOf("product_name_fr", "product_name", "product_name_en").firstNotNullOfOrNull {
            product.text(it)
        }
        return name?.let {
            PackagedProduct(
                barcode = barcode,
                name = it,
                per100g = NutrientFields.mapNotNull { (nutrient, field) ->
                    nutriments?.number(field.first)?.let { value -> nutrient to value * field.second }
                }.toMap(),
                sugars = nutriments?.number("sugars_100g"),
                addedSugars = nutriments?.number("added-sugars_100g"),
                servingGrams = product.number("serving_quantity")?.takeIf { grams -> grams > 0.0 },
                categories = (product["categories_tags"] as? JsonArray).orEmpty()
                    .mapNotNull { (it as? JsonPrimitive)?.contentOrNull },
            )
        }
    }

    /** Returns the text of [field], or `null` when it is missing or blank. */
    private fun JsonObject.text(field: String): String? =
        (this[field] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

    /** Returns the number of [field], written as a number or as a text, or `null` when it is missing. */
    private fun JsonObject.number(field: String): Double? = (this[field] as? JsonPrimitive)?.let {
        it.doubleOrNull ?: it.contentOrNull?.toDoubleOrNull()
    }
}
