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
        fun `should give back the exclusions with the names of their ingredients, by name`() = runTest {
            // given
            IngredientRepositoryImpl(database.ingredientDao()).save(
                listOf(
                    Ingredient(
                        id = "my-id-1",
                        name = "Piment",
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
                        name = "Oignon",
                        category = IngredientCategory.Vegetable,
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
            repository.add(ingredientId = "my-id-1", preparation = null)
            repository.add(ingredientId = "my-id-2", preparation = Preparation.Raw)

            // then
            repository.exclusions.first() shouldContainExactly listOf(
                Exclusion(ingredientId = "my-id-2", ingredientName = "Oignon", preparation = Preparation.Raw),
                Exclusion(ingredientId = "my-id-1", ingredientName = "Piment", preparation = null),
            )
        }
    }

    @Nested
    inner class Remove {
        @Test
        fun `should remove only the exclusion of that preparation`() = runTest {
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
            repository.add(ingredientId = "my-id", preparation = Preparation.Raw)
            repository.add(ingredientId = "my-id", preparation = null)

            // when
            repository.remove(ingredientId = "my-id", preparation = Preparation.Raw)

            // then
            repository.exclusions.first() shouldContainExactly listOf(
                Exclusion(ingredientId = "my-id", ingredientName = "Oignon", preparation = null),
            )
        }
    }
}
