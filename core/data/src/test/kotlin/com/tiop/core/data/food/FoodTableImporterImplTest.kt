package com.tiop.core.data.food

import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientAlias
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.sources.food.FoodTableParserImpl
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class FoodTableImporterImplTest {
    private val ingredients = FakeIngredientRepository()
    private val preferences = FakeUserPreferencesRepository()

    @Nested
    inner class ImportIfNeeded {
        @Test
        fun `should import each food with its known amounts and its english name as alias`() = runTest {
            // given
            val importer = FoodTableImporterImpl(
                reader = FakeFoodTableReader(
                    """{"code":"04_057","name":"Épinard, feuilles, fraîches, crues",""" +
                        """"englishName":"Spinach, leaves, fresh, raw","category":"LeafyGreen",""" +
                        """"energyKcal":23.0,"protein":2.9,"iron":2.7,"salt":0.2}""",
                ),
                parser = FoodTableParserImpl(),
                ingredients = ingredients,
                preferences = preferences,
            )

            // when
            val imported = importer.importIfNeeded()

            // then
            imported.shouldBeTrue()
            ingredients.ingredients["fao-04_057"].shouldNotBeNull() shouldBeEqualToComparingFields Ingredient(
                id = "fao-04_057",
                name = "Épinard, feuilles, fraîches, crues",
                category = IngredientCategory.LeafyGreen,
                nutrients = mapOf(
                    Nutrient.Energy to 23.0,
                    Nutrient.Protein to 2.9,
                    Nutrient.Iron to 2.7,
                    Nutrient.Salt to 0.2,
                ),
                sugars = null,
                addedSugar = false,
                densityGramsPerMl = null,
                pieceGrams = null,
                source = IngredientSource.Fao,
                sourceCode = "04_057",
            )
            ingredients.aliases shouldContainExactly listOf(
                IngredientAlias(name = "Spinach, leaves, fresh, raw", language = "en", ingredientId = "fao-04_057"),
            )
        }

        @Test
        fun `should remember the imported version`() = runTest {
            // given
            val importer = FoodTableImporterImpl(
                reader = FakeFoodTableReader(
                    """{"code":"13_001","name":"Sucre, blanc","englishName":"Sugar, white","category":"Sweet"}""",
                ),
                parser = FoodTableParserImpl(),
                ingredients = ingredients,
                preferences = preferences,
            )

            // when
            importer.importIfNeeded()

            // then
            preferences.foodTableVersions.value["fao"] shouldBe 1
        }

        @Test
        fun `should not import a version already imported`() = runTest {
            // given
            preferences.foodTableVersions.value = mapOf("fao" to 1)
            val importer = FoodTableImporterImpl(
                reader = FakeFoodTableReader(
                    """{"code":"13_001","name":"Sucre, blanc","englishName":"Sugar, white","category":"Sweet"}""",
                ),
                parser = FoodTableParserImpl(),
                ingredients = ingredients,
                preferences = preferences,
            )

            // when
            val imported = importer.importIfNeeded()

            // then
            imported.shouldBeFalse()
            ingredients.ingredients.shouldBeEmpty()
        }

        @Test
        fun `should put a food of an unknown category in the other ones`() = runTest {
            // given
            val importer = FoodTableImporterImpl(
                reader = FakeFoodTableReader(
                    """{"code":"14_001","name":"Sauce","englishName":"Sauce","category":"my-category"}""",
                ),
                parser = FoodTableParserImpl(),
                ingredients = ingredients,
                preferences = preferences,
            )

            // when
            importer.importIfNeeded()

            // then
            ingredients.ingredients["fao-14_001"].shouldNotBeNull().category shouldBe IngredientCategory.Other
        }
    }
}
