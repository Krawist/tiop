package com.tiop.core.data.catalogue

import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Preparation
import io.kotest.matchers.collections.shouldContainExactly
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ExclusionRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: ExclusionRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = ExclusionRepositoryImpl(database.exclusionDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Add {
        @Test
        fun `should give back the variants of a food under the group the user chose, by name`() = runTest {
            // given
            IngredientRepositoryImpl(database.ingredientDao()).save(
                listOf(
                    Ingredient(
                        id = "my-id-1",
                        name = "Piment, frais, cru",
                        category = IngredientCategory.Condiment,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-1",
                    ),
                    Ingredient(
                        id = "my-id-2",
                        name = "Piment rouge, séché",
                        category = IngredientCategory.Condiment,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-2",
                    ),
                ),
            )

            // when
            repository.add(ingredientIds = listOf("my-id-2", "my-id-1"), preparation = null, group = "Piment")

            // then
            repository.exclusions.first() shouldContainExactly listOf(
                Exclusion(
                    ingredientId = "my-id-2",
                    ingredientName = "Piment rouge, séché",
                    preparation = null,
                    group = "Piment",
                ),
                Exclusion(
                    ingredientId = "my-id-1",
                    ingredientName = "Piment, frais, cru",
                    preparation = null,
                    group = "Piment",
                ),
            )
        }
    }

    @Nested
    inner class Remove {
        @Test
        fun `should remove only the exclusions given`() = runTest {
            // given
            IngredientRepositoryImpl(database.ingredientDao()).save(
                listOf(
                    Ingredient(
                        id = "my-id",
                        name = "Oignon",
                        category = IngredientCategory.Vegetable,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code",
                    ),
                ),
            )
            repository.add(ingredientIds = listOf("my-id"), preparation = Preparation.Raw, group = "Oignon")
            repository.add(ingredientIds = listOf("my-id"), preparation = null, group = "Oignon")

            // when
            repository.remove(
                listOf(
                    Exclusion(
                        ingredientId = "my-id",
                        ingredientName = "Oignon",
                        preparation = Preparation.Raw,
                        group = "Oignon",
                    ),
                ),
            )

            // then
            repository.exclusions.first() shouldContainExactly listOf(
                Exclusion(ingredientId = "my-id", ingredientName = "Oignon", preparation = null, group = "Oignon"),
            )
        }
    }
}
